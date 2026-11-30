package com.onecall.core.operations_iam.internal.auditread;

import com.onecall.core.operations_iam.internal.subjectread.OperationsSubjectReadProperties;
import com.onecall.core.operations_iam.subjectlifecycle.OperationsSubjectLifecycleService.Caller;
import com.onecall.core.operations_iam.subjectread.OperationsAuditReadPorts.*;
import com.onecall.core.operations_iam.subjectread.OperationsAuditReadService;
import com.onecall.core.operations_iam.subjectread.OperationsAuditReadService.*;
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
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.cfg.DateTimeFeature;
import tools.jackson.databind.json.JsonMapper;

public final class DefaultOperationsAuditReadService implements OperationsAuditReadService {
    private static final Set<String> EMPLOYEE_ROLES = Set.of("ADMIN", "OPS");
    private static final Set<String> ACTOR_TYPES = Set.of("ACCOUNT", "EMPLOYEE", "SERVICE", "SYSTEM");
    private static final JsonMapper SNAPSHOTS = JsonMapper.builder().disable(DateTimeFeature.WRITE_DATES_AS_TIMESTAMPS).build();
    private final TransactionTemplate transaction;
    private final DSLContext dsl;
    private final OperationsReadContext context;
    private final ObjectProvider<OperationsSubjectReadProperties> properties;
    private final ObjectProvider<AuditReader> facts;
    private final LongSupplier nanoTime;

    public DefaultOperationsAuditReadService(TransactionTemplate transaction, DSLContext dsl, OperationsReadContext context,
            ObjectProvider<OperationsSubjectReadProperties> properties, ObjectProvider<AuditReader> facts) {
        this(transaction, dsl, context, properties, facts, System::nanoTime);
    }
    DefaultOperationsAuditReadService(TransactionTemplate transaction, DSLContext dsl, OperationsReadContext context,
            ObjectProvider<OperationsSubjectReadProperties> properties, ObjectProvider<AuditReader> facts, LongSupplier nanoTime) {
        this.transaction = transaction; this.dsl = dsl; this.context = context; this.properties = properties;
        this.facts = facts; this.nanoTime = nanoTime;
    }
    @Override public AuditFactPage list(Caller caller, RawListRequest raw) {
        return execute(caller, deadline -> {
            var request = OperationsAuditReadRequest.parse(raw);
            budget(deadline);
            var codec = new OperationsAuditCursorCodec(one(properties));
            Optional<Anchor> anchor = request.cursor() == null ? Optional.empty()
                    : Optional.of(codec.decode(request.cursor(), OperationsAuditReadRequest.emptyFilterDigest()));
            var reader = one(facts);
            budget(deadline);
            var roots = reader.fetchFacts(anchor, request.limit() + 1);
            budget(deadline);
            require(roots != null && roots.size() <= request.limit() + 1, Code.INTERNAL);
            var identities = new HashSet<UUID>();
            Anchor previous = anchor.orElse(null);
            for (var root : roots) {
                require(root != null && root.auditId() != null && root.occurredAt() != null, Code.INTERNAL);
                var current = new Anchor(root.occurredAt(), root.auditId());
                require(identities.add(root.auditId()) && (previous == null || compare(previous, current) > 0), Code.INTERNAL);
                previous = current;
            }
            boolean more = roots.size() > request.limit();
            var emitted = roots.subList(0, Math.min(roots.size(), request.limit()));
            if (emitted.isEmpty()) return new AuditFactPage(List.of(), null, false);
            emitted.forEach(root -> validate(root, Code.INTERNAL));
            var items = emitted.stream().map(DefaultOperationsAuditReadService::fact).toList();
            String next = null;
            if (more) {
                var last = emitted.getLast();
                next = codec.encode(new Anchor(last.occurredAt(), last.auditId()), OperationsAuditReadRequest.emptyFilterDigest());
            }
            budget(deadline);
            return new AuditFactPage(items, next, more);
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
    private static void validate(AuditFacts root, Code invalid) {
        require(root != null && root.auditId() != null && root.occurredAt() != null && occurredAt(root.occurredAt())
                && root.actorType() != null && ACTOR_TYPES.contains(root.actorType())
                && (root.actorId() != null || "SYSTEM".equals(root.actorType()))
                && root.actionCode() != null && root.actionCode().matches("^[A-Z][A-Z0-9_]{1,127}$")
                && root.objectType() != null && root.objectType().length() >= 1 && root.objectType().length() <= 64
                && !root.objectType().isBlank()
                && (root.objectId() != null || "SYSTEM".equals(root.objectType()))
                && (root.reasonCode() == null || root.reasonCode().length() >= 1 && root.reasonCode().length() <= 128)
                && (root.traceId() == null || root.traceId().length() >= 1 && root.traceId().length() <= 128), invalid);
    }
    private static boolean occurredAt(Instant value) {
        return value.getNano() % 1000 == 0
                && !value.isBefore(Instant.parse("0001-01-01T00:00:00Z"))
                && !value.isAfter(Instant.parse("9999-12-31T23:59:59.999999Z"));
    }
    private static AuditFact fact(AuditFacts root) {
        return new AuditFact(root.auditId(), root.occurredAt(), root.actorType(), root.actorId(), root.actionCode(),
                root.objectType(), root.objectId(), root.reasonCode(), project(root.beforeSnapshot()),
                project(root.afterSnapshot()), root.traceId());
    }
    private static RedactedAuditSnapshot project(String raw) {
        if (raw == null) return null;
        JsonNode node;
        try { node = SNAPSHOTS.readTree(raw); }
        catch (RuntimeException unparseable) { return null; }
        if (node == null || !node.isObject()) return null;
        String status = null;
        Integer revision = null;
        String reasonCode = null;
        if (node.has("status")) {
            var value = node.get("status");
            if (!value.isTextual() || value.asString().length() < 1 || value.asString().length() > 64) return null;
            status = value.asString();
        }
        if (node.has("revision")) {
            var value = node.get("revision");
            if (!value.isIntegralNumber() || !value.canConvertToInt()) return null;
            int bounded = value.intValue();
            if (bounded < 0) return null;
            revision = bounded;
        }
        if (node.has("reasonCode")) {
            var value = node.get("reasonCode");
            if (!value.isTextual() || value.asString().length() < 1 || value.asString().length() > 64) return null;
            reasonCode = value.asString();
        }
        if (status == null && revision == null && reasonCode == null) return null;
        return new RedactedAuditSnapshot(status, revision, reasonCode);
    }
    private static int compare(Anchor left, Anchor right) {
        int time = left.occurredAt().compareTo(right.occurredAt());
        if (time != 0) return time;
        int most = Long.compareUnsigned(left.auditId().getMostSignificantBits(), right.auditId().getMostSignificantBits());
        return most == 0 ? Long.compareUnsigned(left.auditId().getLeastSignificantBits(), right.auditId().getLeastSignificantBits()) : most;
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
