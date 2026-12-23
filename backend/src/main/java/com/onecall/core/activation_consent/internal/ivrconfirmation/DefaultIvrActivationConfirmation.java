package com.onecall.core.activation_consent.internal.ivrconfirmation;

import com.onecall.core.activation_consent.ivrconfirmation.IvrActivationConfirmation;
import com.onecall.core.entitlement_metering.ivractivationtrial.IvrActivationTrial;
import java.sql.Connection;
import java.util.IdentityHashMap;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;
import java.util.function.Supplier;
import javax.sql.DataSource;
import org.jooq.DSLContext;
import org.springframework.jdbc.datasource.ConnectionHolder;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

public class DefaultIvrActivationConfirmation implements IvrActivationConfirmation {
    private final DataSource source;
    private final DSLContext dsl;
    private final IvrActivationTrial trial;
    private final JooqIvrActivationConfirmationRepository repository;
    private final Object tokenKey = new Object();
    private record Held(Connection connection, Witness witness) {
        @Override public String toString() { return "Held[redacted]"; }
    }
    public DefaultIvrActivationConfirmation(DataSource source, DSLContext dsl, IvrActivationTrial trial) {
        this.source = source; this.dsl = dsl; this.trial = trial;
        this.repository = new JooqIvrActivationConfirmationRepository(dsl);
    }
    @Override
    @Transactional(transactionManager = "ivrInboundTransactionManager", propagation = Propagation.MANDATORY)
    public LockedActivation lockServiceActivation(UUID subjectId, Witness witness) {
        if (subjectId == null) throw unavailable();
        return owner(witness, () -> {
            LockedActivation head = repository.head(subjectId, true);
            tokens().put(head, new Held(connection(), witness));
            return head;
        });
    }
    @Override
    @Transactional(transactionManager = "ivrInboundTransactionManager", propagation = Propagation.MANDATORY)
    public ConfirmationResult recordActivationConfirmation(Confirmation command, LockedActivation locked, Witness witness) {
        try {
            Connection physical = connection();
            verify(physical, witness, "ivr_role");
            Held held = tokens().get(locked);
            if (held == null || physical != held.connection() || !held.witness().equals(witness)
                    || command == null || !locked.subjectId().equals(command.subjectId())
                    || !command.subjectId().equals(command.confirmedSubjectId()) || command.sessionId() == null
                    || command.eventId() == null || command.eventId().isBlank() || command.eventId().codePointCount(0, command.eventId().length()) > 128
                    || command.callId() == null || command.callId().isBlank()) throw unavailable();
            if (!"1".equals(command.confirmationKey())) return new ConfirmationResult(Outcome.CONFIRMATION_NOT_ALLOWED, null, null, locked.status(), locked.revision(), null);
            var result = trial.currentPolicy(new IvrActivationTrial.Witness(witness.login(), witness.pid(), witness.transactionId()));
            if (result == null) throw unavailable();
            var policy = result.policy();
            if (policy == null || !Objects.equals(policy.policyCode(), command.policyCode())
                    || !Objects.equals(policy.policyVersion(), command.policyVersion()) || !Objects.equals(policy.promptVersion(), command.promptVersion())
                    || !Objects.equals(command.sessionPromptVersion(), command.promptVersion())
                    || !Objects.equals(policy.contentSha256(), command.contentSha256()) || !"ACCEPT".equals(command.decision())
                    || !Objects.equals(command.contentSha256(), command.confirmationContent()))
                return new ConfirmationResult(Outcome.CONSENT_REQUIRED, null, null, locked.status(), locked.revision(), null);
            return owner(witness, () -> repository.accept(command, locked, policy.id()));
        } catch (RuntimeException failure) { poison(); var sanitized = unavailable(); sanitized.initCause(failure); throw sanitized; }
    }
    @SuppressWarnings("unchecked")
    private Map<LockedActivation, Held> tokens() {
        if (!TransactionSynchronizationManager.isSynchronizationActive()) throw unavailable();
        var tokens = (Map<LockedActivation, Held>) TransactionSynchronizationManager.getResource(tokenKey);
        if (tokens == null) {
            tokens = new IdentityHashMap<>();
            TransactionSynchronizationManager.bindResource(tokenKey, tokens);
            TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
                @Override public void afterCompletion(int status) { TransactionSynchronizationManager.unbindResourceIfPossible(tokenKey); }
            });
        }
        return tokens;
    }
    private <Value> Value owner(Witness witness, Supplier<Value> operation) {
        Connection physical = connection();
        java.sql.Savepoint savepoint;
        try { savepoint = physical.setSavepoint(); }
        catch (java.sql.SQLException failure) { poison(); throw unavailable(); }
        try {
            verify(physical, witness, "ivr_role");
            dsl.execute("SET LOCAL ROLE activation_consent_role");
            verify(physical, witness, "activation_consent_role");
            Value value = operation.get();
            physical.releaseSavepoint(savepoint);
            return value;
        } catch (RuntimeException failure) { poison();
            if (namedUnique(failure)) {
                try { physical.rollback(savepoint); physical.releaseSavepoint(savepoint); }
                catch (java.sql.SQLException restoration) { throw unavailable(); }
            }
            var sanitized = unavailable(); sanitized.initCause(failure); throw sanitized;
        } catch (java.sql.SQLException failure) { poison(); throw unavailable(); }
        finally {
            try { dsl.execute("SET LOCAL ROLE ivr_role"); verify(physical, witness, "ivr_role"); }
            catch (RuntimeException failure) { poison(); throw unavailable(); }
        }
    }
    private boolean namedUnique(Throwable failure) {
        for (Throwable cause = failure; cause != null; cause = cause.getCause()) {
            if (cause instanceof java.sql.SQLException sql && "23505".equals(sql.getSQLState())) {
                try {
                    Object server = cause.getClass().getMethod("getServerErrorMessage").invoke(cause);
                    return java.util.Set.of("uq_service_activation_subject", "uq_consent_event", "uq_activation_transition_action", "uq_activation_transition_revision")
                            .contains(server.getClass().getMethod("getConstraint").invoke(server));
                } catch (ReflectiveOperationException unavailable) { return false; }
            }
        }
        return false;
    }
    private Connection connection() {
        if (!TransactionSynchronizationManager.isActualTransactionActive() || TransactionSynchronizationManager.isCurrentTransactionReadOnly()
                || !(TransactionSynchronizationManager.getResource(source) instanceof ConnectionHolder holder)) throw unavailable();
        try {
            Connection physical = holder.getConnection();
            if (physical.getAutoCommit() || physical.isReadOnly() || physical.getTransactionIsolation() != Connection.TRANSACTION_READ_COMMITTED) throw unavailable();
            return physical;
        } catch (java.sql.SQLException failure) { poison(); throw unavailable(); }
    }
    private void verify(Connection expected, Witness witness, String role) {
        if (expected != connection() || witness == null) throw unavailable();
        var row = dsl.fetchSingle("SELECT session_user AS login,current_user AS role,pg_backend_pid() AS pid,txid_current() AS transaction_id");
        if (!Objects.equals(witness.login(), row.get("login", String.class)) || !role.equals(row.get("role", String.class))
                || witness.pid() != row.get("pid", Integer.class) || witness.transactionId() != row.get("transaction_id", Long.class)) throw unavailable();
    }
    private void poison() { if (TransactionSynchronizationManager.getResource(source) instanceof ConnectionHolder holder) holder.setRollbackOnly(); }
    private static IllegalStateException unavailable() { return new IllegalStateException("IVR activation unavailable"); }
}
