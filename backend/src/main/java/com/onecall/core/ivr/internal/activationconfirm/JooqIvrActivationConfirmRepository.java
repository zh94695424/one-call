package com.onecall.core.ivr.internal.activationconfirm;

import com.onecall.core.ivr.internal.customeroutboundtask.OutboundCallTaskSemantics;
import com.onecall.core.ivr.internal.inboundresolve.IvrInboundDecisionCodec.Stored;
import com.onecall.core.ivr.internal.inboundresolve.IvrInboundResolveException;
import com.onecall.core.ivr.internal.inboundresolve.IvrInboundResolveRepository.Witness;
import java.sql.Connection;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.Objects;
import java.util.Optional;
import java.util.TreeMap;
import java.util.UUID;
import javax.sql.DataSource;
import org.jooq.DSLContext;
import org.springframework.jdbc.datasource.ConnectionHolder;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronizationManager;

public class JooqIvrActivationConfirmRepository implements IvrActivationConfirmRepository {
    private final DataSource source;
    private final DSLContext dsl;
    public JooqIvrActivationConfirmRepository(DataSource source, DSLContext dsl) { this.source = source; this.dsl = dsl; }
    @Override
    @Transactional(transactionManager = "ivrInboundTransactionManager", propagation = Propagation.MANDATORY)
    public boolean hasOpenCurrentBindingRisk(UUID bindingId, Witness witness) {
        try {
            Connection physical = connection();
            if (bindingId == null) throw IvrInboundResolveException.unavailable();
            verify(physical, witness);
            var rows = dsl.fetch("SELECT EXISTS (SELECT 1 FROM subject_number.subject_risk_state WHERE caller_number_binding_id=? AND state='OPEN') AS risk_open", bindingId);
            if (rows.size() != 1) throw IvrInboundResolveException.unavailable();
            Boolean open = rows.getFirst().get("risk_open", Boolean.class);
            if (open == null) throw IvrInboundResolveException.unavailable();
            verify(physical, witness);
            return open;
        } catch (RuntimeException failure) { poison(); throw IvrInboundResolveException.unavailable(); }
    }
    @Override public SessionState sessionState(UUID sessionId) {
        var row = dsl.fetchSingle("SELECT confirmed_subject_id,confirmed_at,revision,guidance_status FROM ivr.inbound_session WHERE id=?", sessionId);
        var confirmed = row.get("confirmed_at", OffsetDateTime.class);
        return new SessionState(row.get("confirmed_subject_id", UUID.class), confirmed == null ? null : confirmed.toInstant(), row.get("revision", Long.class), row.get("guidance_status", String.class));
    }
    @Override public Optional<Frozen> decision(String callId) {
        var rows = dsl.fetch("SELECT id,call_id,session_id,purpose,source_event_domain,source_event_id,request_fingerprint,action,reason_code,response_snapshot::text,response_payload_ciphertext,response_sha256,key_version,reservation_id,decided_at FROM ivr.ivr_decision WHERE call_id=? AND purpose='ACTIVATION_NEXT_ACTION'", callId);
        if (rows.size() > 1) throw IvrInboundResolveException.unavailable();
        return rows.stream().findFirst().map(row -> {
            String eventId = row.get("source_event_id", String.class);
            if (!"ACTIVATION_NEXT_ACTION".equals(row.get("purpose", String.class)) || !"IVR_CONFIRM".equals(row.get("source_event_domain", String.class)) || eventId == null || eventId.isBlank()) throw IvrInboundResolveException.unavailable();
            return new Frozen(new Stored(row.get("id", UUID.class), row.get("call_id", String.class), row.get("session_id", UUID.class), row.get("request_fingerprint", String.class), row.get("action", String.class), row.get("reason_code", String.class), row.get("response_snapshot", String.class), row.get("response_payload_ciphertext", String.class), row.get("response_sha256", String.class), row.get("key_version", Integer.class), row.get("reservation_id", UUID.class), row.get("decided_at", OffsetDateTime.class).toInstant()), eventId);
        });
    }
    @Override public Receipt begin(String eventId, String fingerprint) {
        Connection physical = connection();
        java.sql.Savepoint savepoint;
        try { savepoint = physical.setSavepoint(); }
        catch (java.sql.SQLException failure) { poison(); throw IvrInboundResolveException.unavailable(); }
        try {
            var row = dsl.fetchSingle("SELECT record_id,revision,outcome,result_type,result_id,result_snapshot,result_sha256 FROM platform.idempotency_begin('IVR_CONFIRM',?,?)", eventId, fingerprint);
            physical.releaseSavepoint(savepoint);
            if ("CONFLICT".equals(row.get("outcome", String.class))) throw IvrInboundResolveException.conflict();
            return new Receipt(row.get("record_id", UUID.class), row.get("revision", Long.class), row.get("outcome", String.class), row.get("result_type", String.class), row.get("result_id", UUID.class), row.get("result_snapshot", String.class), row.get("result_sha256", String.class));
        } catch (org.jooq.exception.DataAccessException failure) {
            for (Throwable cause = failure; cause != null; cause = cause.getCause()) {
                if (cause instanceof java.sql.SQLException sql && "P0001".equals(sql.getSQLState())) {
                    try {
                        Object server = cause.getClass().getMethod("getServerErrorMessage").invoke(cause);
                        if ("IDEMPOTENCY_INCOMPLETE".equals(server.getClass().getMethod("getMessage").invoke(server))) {
                            physical.rollback(savepoint); physical.releaseSavepoint(savepoint);
                            throw IvrInboundResolveException.conflict();
                        }
                    } catch (java.sql.SQLException unavailable) { poison(); throw IvrInboundResolveException.unavailable();
                    } catch (ReflectiveOperationException unavailable) { throw IvrInboundResolveException.unavailable(); }
                }
            }
            throw IvrInboundResolveException.unavailable();
        } catch (java.sql.SQLException failure) { poison(); throw IvrInboundResolveException.unavailable(); }
    }
    @Override public void complete(Receipt receipt, Stored stored) {
        var row = dsl.fetchSingle("SELECT platform.idempotency_complete(?,?,'ACTIVATION_CONFIRMATION',?,?::jsonb,?) AS completed", receipt.id(), Math.toIntExact(receipt.revision()), stored.id(), stored.snapshot(), stored.sha256());
        if (!"COMPLETED".equals(row.get("completed", String.class))) throw IvrInboundResolveException.unavailable();
    }
    @Override public void confirm(UUID sessionId, UUID subjectId, long revision) {
        if (dsl.execute("UPDATE ivr.inbound_session SET status='CONFIRMED',confirmed_subject_id=subject_id,confirmed_at=clock_timestamp(),guidance_status=NULL,revision=revision+1 WHERE id=? AND revision=? AND status='RECEIVED' AND trusted_caller AND subject_id=? AND confirmed_subject_id IS NULL AND confirmed_at IS NULL", sessionId, revision, subjectId) != 1) throw IvrInboundResolveException.unavailable();
    }
    @Override public void guide(UUID sessionId, long revision) {
        if (dsl.execute("UPDATE ivr.inbound_session SET guidance_status='CONSENT_REQUIRED',revision=revision+1 WHERE id=? AND revision=? AND status='RECEIVED' AND confirmed_subject_id IS NULL AND confirmed_at IS NULL", sessionId, revision) != 1) throw IvrInboundResolveException.unavailable();
    }
    @Override public void freeze(Stored stored, String eventId, UUID serviceId, UUID traceId) {
        if (dsl.execute("INSERT INTO ivr.ivr_decision (id,session_id,call_id,purpose,source_event_domain,source_event_id,request_fingerprint,action,reason_code,response_snapshot,response_payload_ciphertext,response_sha256,key_version,reservation_id,decided_at) VALUES (?,?,?,'ACTIVATION_NEXT_ACTION','IVR_CONFIRM',?,?,?,?,?::jsonb,?,?,?,?,?::timestamptz)", stored.id(), stored.sessionId(), stored.callId(), eventId, stored.fingerprint(), stored.action(), stored.reason(), stored.snapshot(), stored.ciphertext(), stored.sha256(), stored.keyVersion(), stored.reservationId(), stored.decidedAt().atOffset(ZoneOffset.UTC)) != 1) throw IvrInboundResolveException.unavailable();
        var snapshot = tools.jackson.databind.json.JsonMapper.builder().build().readTree(stored.snapshot());
        var payload = new TreeMap<String, Object>();
        payload.put("decisionId", stored.id()); payload.put("callId", stored.callId()); payload.put("purpose", "ACTIVATION_NEXT_ACTION");
        payload.put("action", stored.action()); payload.put("reasonCode", stored.reason()); payload.put("reservationId", stored.reservationId());
        payload.put("taskId", snapshot.get("task").isNull() ? null : snapshot.get("task").get("taskId").asString());
        payload.put("authorizedRecordingSeconds", snapshot.get("authorizedRecordingSeconds").isNull() ? null : snapshot.get("authorizedRecordingSeconds").asInt());
        payload.put("authorizationExpiresAt", snapshot.get("authorizationExpiresAt").isNull() ? null : snapshot.get("authorizationExpiresAt").asString());
        String canonical = OutboundCallTaskSemantics.canonical(payload);
        dsl.fetchSingle("SELECT platform.outbox_append('IVR_CONFIRM',?,'IVR_DECISION',?,'IVR_CONFIRMATION_DECIDED',?::jsonb,NULL,?)", "ivr_decision:" + stored.id(), stored.id(), canonical, OutboundCallTaskSemantics.sha256(canonical));
        dsl.fetchSingle("SELECT audit.append_fact(?::timestamptz,'SERVICE',?,'IVR_ACTIVATION_CONFIRM','IVR_DECISION',?,?,NULL,?::jsonb,?,?)", stored.decidedAt().atOffset(ZoneOffset.UTC), serviceId, stored.id(), stored.reason(), stored.snapshot(), traceId.toString(), traceId.toString());
    }
    private Connection connection() {
        if (!TransactionSynchronizationManager.isActualTransactionActive() || !(TransactionSynchronizationManager.getResource(source) instanceof ConnectionHolder holder)) throw IvrInboundResolveException.unavailable();
        try {
            var physical = holder.getConnection();
            if (physical.getAutoCommit() || physical.isReadOnly() != TransactionSynchronizationManager.isCurrentTransactionReadOnly()
                    || physical.getTransactionIsolation() != Connection.TRANSACTION_READ_COMMITTED) throw IvrInboundResolveException.unavailable();
            return physical;
        } catch (java.sql.SQLException failure) { throw IvrInboundResolveException.unavailable(); }
    }
    private void verify(Connection expected, Witness witness) {
        if (connection() != expected || witness == null) throw IvrInboundResolveException.unavailable();
        var row = dsl.fetchSingle("SELECT session_user AS login,current_user AS role,pg_backend_pid() AS pid,txid_current() AS transaction_id");
        if (!Objects.equals(witness.login(), row.get("login", String.class)) || !"ivr_role".equals(row.get("role", String.class))
                || witness.pid() != row.get("pid", Integer.class) || witness.transactionId() != row.get("transaction_id", Long.class)) throw IvrInboundResolveException.unavailable();
    }
    private void poison() { if (TransactionSynchronizationManager.getResource(source) instanceof ConnectionHolder holder) holder.setRollbackOnly(); }
}
