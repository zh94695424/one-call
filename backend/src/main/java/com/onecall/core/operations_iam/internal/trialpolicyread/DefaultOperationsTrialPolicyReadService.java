package com.onecall.core.operations_iam.internal.trialpolicyread;

import com.onecall.core.operations_iam.internal.subjectread.OperationsSubjectReadProperties;
import com.onecall.core.operations_iam.subjectlifecycle.OperationsSubjectLifecycleService.Caller;
import com.onecall.core.operations_iam.subjectread.OperationsTrialPolicyReadPorts.*;
import com.onecall.core.operations_iam.subjectread.OperationsTrialPolicyReadService;
import com.onecall.core.operations_iam.subjectread.OperationsTrialPolicyReadService.*;
import com.onecall.core.operations_iam.subjectread.OperationsReadContext;
import com.onecall.core.operations_iam.subjectread.OperationsSubjectReadService.Code;
import com.onecall.core.operations_iam.subjectread.OperationsSubjectReadService.Failure;
import java.time.Instant;
import java.util.Collections;
import java.util.HashSet;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.function.LongFunction;
import java.util.function.LongSupplier;
import org.jooq.DSLContext;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.transaction.support.TransactionTemplate;

public final class DefaultOperationsTrialPolicyReadService implements OperationsTrialPolicyReadService {
    private static final Set<String> EMPLOYEE_ROLES = Set.of("ADMIN", "OPS");
    private final TransactionTemplate transaction;
    private final DSLContext dsl;
    private final OperationsReadContext context;
    private final ObjectProvider<OperationsSubjectReadProperties> properties;
    private final ObjectProvider<PolicyReader> policies;
    private final LongSupplier nanoTime;

    public DefaultOperationsTrialPolicyReadService(TransactionTemplate transaction, DSLContext dsl, OperationsReadContext context,
            ObjectProvider<OperationsSubjectReadProperties> properties, ObjectProvider<PolicyReader> policies) {
        this(transaction, dsl, context, properties, policies, System::nanoTime);
    }
    DefaultOperationsTrialPolicyReadService(TransactionTemplate transaction, DSLContext dsl, OperationsReadContext context,
            ObjectProvider<OperationsSubjectReadProperties> properties, ObjectProvider<PolicyReader> policies, LongSupplier nanoTime) {
        this.transaction = transaction; this.dsl = dsl; this.context = context; this.properties = properties;
        this.policies = policies; this.nanoTime = nanoTime;
    }
    @Override public TrialPolicyPage list(Caller caller, RawListRequest raw) {
        return execute(caller, deadline -> {
            var request = OperationsTrialPolicyReadRequest.parse(raw);
            budget(deadline);
            var codec = new OperationsTrialPolicyCursorCodec(one(properties));
            Optional<Anchor> anchor = request.cursor() == null ? Optional.empty()
                    : Optional.of(codec.decode(request.cursor(), OperationsTrialPolicyReadRequest.emptyFilterDigest()));
            var reader = one(policies);
            budget(deadline);
            var roots = reader.fetchPolicies(anchor, request.limit() + 1);
            budget(deadline);
            require(roots != null && roots.size() <= request.limit() + 1, Code.INTERNAL);
            var identities = new HashSet<UUID>();
            Anchor previous = anchor.orElse(null);
            for (var root : roots) {
                require(root != null && root.policyVersionId() != null && root.versionNo() != null && root.versionNo() >= 1, Code.INTERNAL);
                var current = new Anchor(root.versionNo(), root.policyVersionId());
                require(identities.add(root.policyVersionId()) && (previous == null || compare(previous, current) > 0), Code.INTERNAL);
                previous = current;
            }
            boolean more = roots.size() > request.limit();
            var emitted = roots.subList(0, Math.min(roots.size(), request.limit()));
            if (emitted.isEmpty()) return new TrialPolicyPage(List.of(), null, false);
            emitted.forEach(root -> validate(root, Code.INTERNAL));
            var items = emitted.stream().map(DefaultOperationsTrialPolicyReadService::summary).toList();
            String next = null;
            if (more) {
                var last = emitted.getLast();
                next = codec.encode(new Anchor(last.versionNo(), last.policyVersionId()), OperationsTrialPolicyReadRequest.emptyFilterDigest());
            }
            budget(deadline);
            return new TrialPolicyPage(items, next, more);
        });
    }
    private <Result> Result execute(Caller caller, LongFunction<Result> operation) {
        long deadline = nanoTime.getAsLong() + 5_000_000_000L;
        try {
            var result = transaction.execute(status -> {
                try {
                    context.enter();
                    budget(deadline);
                    authority(caller);
                    budget(deadline);
                    return operation.apply(deadline);
                } finally { context.exit(); }
            });
            require(result != null, Code.INTERNAL);
            budget(deadline);
            return result;
        } catch (RuntimeException failure) {
            Set<Throwable> visited = Collections.newSetFromMap(new IdentityHashMap<>());
            for (Throwable cause = failure; cause != null && visited.add(cause); cause = cause.getCause()) {
                if (cause instanceof java.sql.SQLException || cause instanceof org.jooq.exception.DataAccessException
                        || cause instanceof org.springframework.dao.DataAccessException
                        || cause instanceof org.springframework.transaction.TransactionException
                        || cause instanceof org.springframework.beans.BeansException
                        || cause instanceof ContractRejectionException)
                    throw new Failure(Code.SERVICE_UNAVAILABLE);
            }
            if (failure instanceof Failure known) throw known;
            throw new Failure(Code.INTERNAL);
        }
    }
    private void authority(Caller caller) {
        require(caller != null && caller.employeeId() != null && caller.audience() != null && !caller.audience().isBlank(), Code.SERVICE_UNAVAILABLE);
        require("onecall:employee-session:v1".equals(caller.audience()), Code.UNAUTHENTICATED);
        var row = dsl.fetchOne("SELECT id, status, role, revision FROM operations_iam.employee_account WHERE id = CAST(? AS uuid)", caller.employeeId());
        require(row != null, Code.UNAUTHENTICATED);
        try {
            String status = row.get("status", String.class);
            String role = row.get("role", String.class);
            Integer revision = row.get("revision", Integer.class);
            require(caller.employeeId().equals(row.get("id", UUID.class)) && status != null && Set.of("ACTIVE", "DISABLED").contains(status)
                    && role != null && EMPLOYEE_ROLES.contains(role) && revision != null && revision >= 1, Code.SERVICE_UNAVAILABLE);
            require(!"DISABLED".equals(status), Code.FORBIDDEN);
        } catch (Failure known) { throw known; }
        catch (RuntimeException malformed) { throw new Failure(Code.SERVICE_UNAVAILABLE); }
    }
    private static void validate(PolicyFacts root, Code invalid) {
        require(root != null && root.policyVersionId() != null && "FIRST-TRIAL".equals(root.campaignKey())
                && root.versionNo() != null && root.versionNo() >= 1
                && root.grantedSeconds() != null && root.grantedSeconds() >= 1
                && root.validDays() != null && root.validDays() >= 1
                && root.enabled() != null && (root.publishedAt() == null || publishedAt(root.publishedAt()))
                && root.revision() != null && root.revision() >= 1, invalid);
    }
    private static boolean publishedAt(Instant value) {
        return value.getNano() % 1000 == 0
                && !value.isBefore(Instant.parse("0001-01-01T00:00:00Z"))
                && !value.isAfter(Instant.parse("9999-12-31T23:59:59.999999Z"));
    }
    private static TrialPolicySummary summary(PolicyFacts root) {
        return new TrialPolicySummary(root.policyVersionId(), root.campaignKey(), root.versionNo(), root.grantedSeconds(),
                root.validDays(), root.enabled(), root.publishedAt(), root.revision());
    }
    private static int compare(Anchor left, Anchor right) {
        int version = Integer.compare(left.versionNo(), right.versionNo());
        if (version != 0) return version;
        int most = Long.compareUnsigned(left.policyVersionId().getMostSignificantBits(), right.policyVersionId().getMostSignificantBits());
        return most == 0 ? Long.compareUnsigned(left.policyVersionId().getLeastSignificantBits(), right.policyVersionId().getLeastSignificantBits()) : most;
    }
    private void budget(long deadline) { require(deadline - nanoTime.getAsLong() > 0, Code.SERVICE_UNAVAILABLE); }
    private static <Port> Port one(ObjectProvider<Port> provider) {
        try {
            var found = provider.stream().limit(2).toList();
            require(found.size() == 1 && found.getFirst() != null, Code.SERVICE_UNAVAILABLE);
            return found.getFirst();
        } catch (RuntimeException failure) { throw new Failure(Code.SERVICE_UNAVAILABLE); }
    }
    private static void require(boolean valid, Code code) { if (!valid) throw new Failure(code); }
}
