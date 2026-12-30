package com.onecall.core.ivr.internal.directauthorization;

import com.onecall.core.ivr.internal.customeroutboundtask.OutboundCallTaskSemantics;
import com.onecall.core.ivr.internal.inboundresolve.IvrInboundDecisionCodec.Stored;
import com.onecall.core.ivr.internal.inboundresolve.IvrInboundResolveException;
import com.onecall.core.ivr.internal.inboundresolve.IvrInboundResolveRepository.Witness;
import com.onecall.core.ivr.internal.inboundresolve.IvrInboundResolveSemantics;
import com.onecall.core.subject_number.ivrinbound.IvrSubjectIdentity.Identity;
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

@Transactional(transactionManager = "ivrInboundTransactionManager", propagation = Propagation.MANDATORY)
public class JooqIvrDirectAuthorizationRepository implements IvrDirectAuthorizationRepository {
    private final DataSource source;
    private final DSLContext dsl;
    public JooqIvrDirectAuthorizationRepository(DataSource source, DSLContext dsl) { this.source = source; this.dsl = dsl; }
    @Override public Optional<Frozen> decision(String callId, Witness witness) {
        verify(witness, false);
        var rows = dsl.fetch("SELECT id,call_id,session_id,source_event_domain,source_event_id,request_fingerprint,action,reason_code,response_snapshot::text,response_payload_ciphertext,response_sha256,key_version,reservation_id,decided_at FROM ivr.ivr_decision WHERE call_id=? AND purpose='DIRECT_AUTHORIZATION'", callId);
        if (rows.size() > 1) throw IvrInboundResolveException.unavailable();
        return rows.stream().findFirst().map(row -> {
            if (!"IVR_DIRECT_AUTH".equals(row.get("source_event_domain", String.class))) throw IvrInboundResolveException.unavailable();
            String event = row.get("source_event_id", String.class);
            try { IvrInboundResolveSemantics.text(event, 128); }
            catch (RuntimeException failure) { throw IvrInboundResolveException.unavailable(); }
            return new Frozen(new Stored(row.get("id", UUID.class), row.get("call_id", String.class), row.get("session_id", UUID.class),
                    row.get("request_fingerprint", String.class), row.get("action", String.class), row.get("reason_code", String.class),
                    row.get("response_snapshot", String.class), row.get("response_payload_ciphertext", String.class),
                    row.get("response_sha256", String.class), row.get("key_version", Integer.class), row.get("reservation_id", UUID.class),
                    row.get("decided_at", OffsetDateTime.class).toInstant()), event);
        });
    }
    @Override public boolean hasTask(String callerHmac, String callId, Witness witness) {
        verify(witness, false);
        return Boolean.TRUE.equals(dsl.fetchSingle("SELECT EXISTS (SELECT 1 FROM ivr.outbound_call_task WHERE (caller_number_hmac=? AND status IN ('PENDING','CLAIMED')) OR claimed_call_id=?) AS present", callerHmac, callId).get("present", Boolean.class));
    }
    @Override public String ownerDenial(Identity subject, Witness witness) {
        verify(witness, false);
        if (subject == null) return null;
        if (subject.ownerOrganizationId() != null) {
            var rows = dsl.fetch("SELECT id,status FROM organization_access.organization WHERE id=?", subject.ownerOrganizationId());
            if (rows.size() != 1 || !"ACTIVE".equals(rows.getFirst().get("status", String.class))) return "ORGANIZATION_INACTIVE";
        }
        if (subject.ownerAccountId() != null) {
            var rows = dsl.fetch("SELECT id,status FROM customer_iam.customer_account WHERE id=?", subject.ownerAccountId());
            if (rows.size() != 1 || !"ACTIVE".equals(rows.getFirst().get("status", String.class))) return "ACCOUNT_DISABLED";
        }
        return null;
    }
    @Override public void freeze(Stored stored, String eventId, UUID serviceId, UUID traceId, Witness witness) {
        verify(witness, true);
        if (dsl.execute("INSERT INTO ivr.ivr_decision (id,session_id,call_id,purpose,source_event_domain,source_event_id,request_fingerprint,action,reason_code,response_snapshot,response_payload_ciphertext,response_sha256,key_version,reservation_id,decided_at) VALUES (?,?,?,'DIRECT_AUTHORIZATION','IVR_DIRECT_AUTH',?,?,?,?,?::jsonb,?,?,?,?,?::timestamptz)",
                stored.id(), stored.sessionId(), stored.callId(), eventId, stored.fingerprint(), stored.action(), stored.reason(), stored.snapshot(), stored.ciphertext(), stored.sha256(), stored.keyVersion(), stored.reservationId(), stored.decidedAt().atOffset(ZoneOffset.UTC)) != 1)
            throw IvrInboundResolveException.unavailable();
        var snapshot = tools.jackson.databind.json.JsonMapper.builder().build().readTree(stored.snapshot());
        var payload = new TreeMap<String, Object>();
        payload.put("decisionId", stored.id()); payload.put("callId", stored.callId()); payload.put("action", stored.action());
        payload.put("reasonCode", stored.reason()); payload.put("reservationId", stored.reservationId());
        payload.put("authorizedRecordingSeconds", snapshot.get("authorizedRecordingSeconds").isNull() ? null : snapshot.get("authorizedRecordingSeconds").asInt());
        payload.put("authorizationExpiresAt", snapshot.get("authorizationExpiresAt").isNull() ? null : snapshot.get("authorizationExpiresAt").asString());
        String canonical = OutboundCallTaskSemantics.canonical(payload);
        dsl.fetchSingle("SELECT platform.outbox_append('IVR_DIRECT_AUTH',?,'IVR_DECISION',?,'IVR_DIRECT_AUTHORIZATION_DECIDED',?::jsonb,NULL,?)", "ivr_decision:" + stored.id(), stored.id(), canonical, OutboundCallTaskSemantics.sha256(canonical));
        dsl.fetchSingle("SELECT audit.append_fact(?::timestamptz,'SERVICE',?,'IVR_DIRECT_AUTHORIZATION','IVR_DECISION',?,?,NULL,?::jsonb,?,?)", stored.decidedAt().atOffset(ZoneOffset.UTC), serviceId, stored.id(), stored.reason(), stored.snapshot(), traceId.toString(), traceId.toString());
        verify(witness, true);
    }
    private void verify(Witness witness, boolean write) {
        if (!TransactionSynchronizationManager.isActualTransactionActive()
                || !(TransactionSynchronizationManager.getResource(source) instanceof ConnectionHolder holder)
                || holder.isRollbackOnly() || witness == null || write && TransactionSynchronizationManager.isCurrentTransactionReadOnly())
            throw IvrInboundResolveException.unavailable();
        try {
            Connection connection = holder.getConnection();
            if (connection.getAutoCommit() || connection.getTransactionIsolation() != Connection.TRANSACTION_READ_COMMITTED
                    || connection.isReadOnly() != TransactionSynchronizationManager.isCurrentTransactionReadOnly()) throw IvrInboundResolveException.unavailable();
            var row = dsl.fetchSingle("SELECT session_user AS login,current_user AS role,pg_backend_pid() AS pid,txid_current() AS transaction_id");
            if (!Objects.equals(witness.login(), row.get("login", String.class)) || !"ivr_role".equals(row.get("role", String.class))
                    || witness.pid() != row.get("pid", Integer.class) || witness.transactionId() != row.get("transaction_id", Long.class))
                throw IvrInboundResolveException.unavailable();
        } catch (java.sql.SQLException failure) { throw IvrInboundResolveException.unavailable(); }
    }
}
