package com.onecall.core.entitlement_metering.internal.operationspolicy;

import static com.onecall.core.operations_iam.trialpolicycommand.OperationsTrialPolicyCommand.*;
import static com.onecall.core.entitlement_metering.internal.operationspolicy.TrialPolicyWriteSemantics.*;
import com.onecall.core.operations_iam.employeeauthority.EmployeeAuthorityReadPort;
import com.onecall.core.operations_iam.trialpolicycommand.OperationsTrialPolicyCommand;
import java.util.Set;
import java.util.function.Function;
import org.springframework.transaction.support.TransactionTemplate;

final class DefaultOperationsTrialPolicyCommand implements OperationsTrialPolicyCommand {
    private final TransactionTemplate transaction;
    private final EmployeeAuthorityReadPort authority;
    private final TrialPolicyWriteRepository repository;

    DefaultOperationsTrialPolicyCommand(TransactionTemplate transaction, EmployeeAuthorityReadPort authority, TrialPolicyWriteRepository repository) {
        this.transaction = transaction; this.authority = authority; this.repository = repository;
    }
    @Override public CreateResult create(CreateCommand command) {
        positive(command.versionNo(), command.grantedSeconds(), command.validDays());
        metadata(command.promptVersion(), command.contentSha256());
        return execute(command.caller(), Code.TRIAL_POLICY_DRAFT_CONFLICT, recovery -> repository.create(command, recovery));
    }
    @Override public TrialPolicyDraft replace(ReplaceCommand command) {
        positive(command.expectedRevision(), command.grantedSeconds(), command.validDays());
        metadata(command.promptVersion(), command.contentSha256());
        return execute(command.caller(), Code.TRIAL_POLICY_DRAFT_CONFLICT, recovery -> repository.replace(command, recovery));
    }
    @Override public TrialPolicyState publish(PublishCommand command) {
        positive(command.expectedRevision());
        return execute(command.caller(), Code.TRIAL_POLICY_PUBLICATION_CONFLICT, recovery -> repository.publish(command, recovery));
    }
    @Override public TrialPolicyState disable(DisableCommand command) {
        positive(command.expectedRevision());
        return execute(command.caller(), Code.TRIAL_POLICY_PUBLICATION_CONFLICT, recovery -> repository.disable(command, recovery));
    }
    private <Result> Result execute(Caller caller, Code lockConflict, Function<Boolean, Result> operation) {
        if (caller == null || caller.employeeId() == null || caller.traceId() == null) throw new Failure(Code.UNAUTHENTICATED);
        try { return attempt(caller, () -> operation.apply(false)); }
        catch (RuntimeException failure) {
            if (failure instanceof Failure known) throw known;
            if (authorityFailure(failure)) throw unavailable();
            if (Set.of("55P02", "55P03").contains(sqlState(failure))) throw new Failure(lockConflict);
            if (!recoverable(failure)) throw mapped(failure);
            if (!Set.of("23505", "40001").contains(sqlState(failure))) repository.quarantine();
            try { return attempt(caller, () -> operation.apply(true)); }
            catch (RuntimeException recoveryFailure) {
                if (recoveryFailure instanceof Failure known) throw known;
                throw mapped(recoveryFailure);
            }
        }
    }
    private <Result> Result attempt(Caller caller, java.util.function.Supplier<Result> action) {
        return transaction.execute(status -> {
            var witness = repository.begin();
            try {
                requireAdmin(caller, authority.read(caller.employeeId(), witness));
                repository.entitlementRole(witness);
                repository.lockCampaign(witness);
                repository.returnToLogin(witness);
                requireAdmin(caller, authority.read(caller.employeeId(), witness));
                repository.entitlementRole(witness);
                Result result = action.get();
                repository.restore(witness);
                return result;
            } catch (RuntimeException failure) {
                status.setRollbackOnly();
                if (!sqlRelated(failure)) repository.restore(witness);
                throw failure;
            }
        });
    }
    private static void requireAdmin(Caller caller, EmployeeAuthorityReadPort.EmployeeAuthoritySnapshot snapshot) {
        if (snapshot == null || !caller.employeeId().equals(snapshot.employeeId()) || snapshot.revision() < 1
                || snapshot.status() == null || !Set.of("ACTIVE", "DISABLED").contains(snapshot.status())
                || snapshot.role() == null || !Set.of("ADMIN", "OPS").contains(snapshot.role())) throw unavailable();
        if (!"ACTIVE".equals(snapshot.status()) || !"ADMIN".equals(snapshot.role())) throw new Failure(Code.FORBIDDEN);
    }
    private static boolean authorityFailure(Throwable failure) {
        for (Throwable cause = failure; cause != null; cause = cause.getCause()) if (cause instanceof EmployeeAuthorityReadPort.Failure) return true;
        return false;
    }
    private static String sqlState(Throwable failure) {
        for (Throwable cause = failure; cause != null; cause = cause.getCause()) {
            String state = cause instanceof java.sql.SQLException sql ? sql.getSQLState()
                    : cause instanceof org.jooq.exception.DataAccessException data ? data.sqlState() : null;
            if (state != null && !state.isBlank() && !"00000".equals(state)) return state;
        }
        return "";
    }
    private static boolean sqlRelated(Throwable failure) {
        for (Throwable cause = failure; cause != null; cause = cause.getCause())
            if (cause instanceof java.sql.SQLException || cause instanceof org.jooq.exception.DataAccessException
                    || cause instanceof org.springframework.transaction.TransactionException) return true;
        return false;
    }
    private static boolean recoverable(Throwable failure) {
        String state = sqlState(failure);
        return state.startsWith("08") || Set.of("23505", "40001", "57P01", "57P02", "57P03").contains(state)
                || failure instanceof org.springframework.transaction.TransactionSystemException;
    }
    private static Failure mapped(Throwable failure) { return new Failure(sqlRelated(failure) || authorityFailure(failure) ? Code.SERVICE_UNAVAILABLE : Code.INTERNAL); }
}
