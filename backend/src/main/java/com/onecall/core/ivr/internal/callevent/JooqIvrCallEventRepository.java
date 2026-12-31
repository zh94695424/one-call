package com.onecall.core.ivr.internal.callevent;

import com.onecall.core.ivr.internal.callevent.IvrCallEventSemantics.*;
import com.onecall.core.ivr.internal.customeroutboundtask.OutboundCallTaskSemantics;
import com.onecall.core.ivr.internal.inboundresolve.IvrInboundResolveException;
import com.onecall.core.ivr.internal.inboundresolve.IvrInboundResolveRepository.Witness;
import java.sql.Connection;
import java.time.Instant;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.*;
import javax.sql.DataSource;
import org.jooq.DSLContext;
import org.jooq.Record;
import org.springframework.jdbc.datasource.ConnectionHolder;
import org.springframework.transaction.support.TransactionSynchronizationManager;

public final class JooqIvrCallEventRepository implements IvrCallEventRepository {
    private final DataSource source;
    private final DSLContext dsl;
    public JooqIvrCallEventRepository(DataSource source, DSLContext dsl) { this.source = source; this.dsl = dsl; }
    private static OffsetDateTime time(Instant value) { return value == null ? null : value.atOffset(ZoneOffset.UTC); }
    private static Instant instant(Record row, String key) { var value = row.get(key, OffsetDateTime.class); return value == null ? null : value.toInstant(); }
    private void verify(Witness witness, boolean write) {
        if (!TransactionSynchronizationManager.isActualTransactionActive() || witness == null
                || !(TransactionSynchronizationManager.getResource(source) instanceof ConnectionHolder holder) || holder.isRollbackOnly()
                || write && TransactionSynchronizationManager.isCurrentTransactionReadOnly()) throw IvrInboundResolveException.unavailable();
        try {
            Connection connection = holder.getConnection();
            if (connection.getAutoCommit() || connection.getTransactionIsolation() != Connection.TRANSACTION_READ_COMMITTED
                    || connection.isReadOnly() != TransactionSynchronizationManager.isCurrentTransactionReadOnly()) throw IvrInboundResolveException.unavailable();
            var identity = dsl.fetchSingle("SELECT session_user AS login,current_user AS role,pg_backend_pid() AS pid,txid_current() AS transaction_id");
            if (!witness.login().equals(identity.get("login", String.class)) || !"ivr_role".equals(identity.get("role", String.class))
                    || witness.pid() != identity.get("pid", Integer.class) || witness.transactionId() != identity.get("transaction_id", Long.class))
                throw IvrInboundResolveException.unavailable();
        } catch (java.sql.SQLException failure) { throw IvrInboundResolveException.unavailable(); }
    }
    @Override public Optional<Event> event(String eventId, Witness witness) {
        verify(witness, false);
        return dsl.fetch("SELECT *,payload_redacted::text AS source FROM ivr.call_event WHERE event_domain='IVR_EVENT' AND event_id=?", eventId)
                .stream().findFirst().map(row -> new Event(row.get("id", UUID.class), row.get("call_id", String.class), row.get("event_id", String.class),
                        row.get("event_type", String.class), row.get("sequence_no", Integer.class), instant(row, "occurred_at"), instant(row, "received_at"),
                        row.get("payload_ciphertext", String.class), row.get("source", String.class), row.get("payload_sha256", String.class),
                        row.get("processing_status", String.class), row.get("reason_code", String.class), row.get("revision", Long.class)));
    }
    @Override public State state(String callId, Witness witness) {
        verify(witness, false);
        var row = dsl.fetchSingle("SELECT * FROM ivr.call_record WHERE call_id=?", callId);
        var legs = dsl.fetch("SELECT * FROM ivr.call_leg WHERE call_id=? ORDER BY leg_id", callId).map(leg ->
                new Leg(leg.get("id", UUID.class), leg.get("leg_id", String.class), leg.get("leg_type", String.class), leg.get("state", String.class),
                        instant(leg, "started_at"), instant(leg, "answered_at"), instant(leg, "ended_at"), leg.get("end_reason", String.class), leg.get("revision", Long.class)));
        return new State(row.get("status", String.class), instant(row, "started_at"), instant(row, "bridged_at"), instant(row, "recording_started_at"),
                instant(row, "recording_ended_at"), instant(row, "ended_at"), row.get("authoritative_seconds", Integer.class), row.get("end_reason", String.class),
                row.get("revision", Long.class), legs);
    }
    @Override public boolean sequenceExists(String callId, int sequenceNo, Witness witness) {
        verify(witness, false);
        return !dsl.fetch("SELECT id FROM ivr.call_event WHERE call_id=? AND sequence_no=?", callId, sequenceNo).isEmpty();
    }
    @Override public void lockTask(UUID taskId, String callId, Witness witness) {
        verify(witness, true);
        var rows = dsl.fetch("SELECT status,claimed_call_id FROM ivr.outbound_call_task WHERE id=? FOR UPDATE", taskId);
        if (rows.size() != 1 || !"CLAIMED".equals(rows.getFirst().get("status", String.class))
                || !callId.equals(rows.getFirst().get("claimed_call_id", String.class))) throw IvrInboundResolveException.unavailable();
    }
    @Override public void insert(Event event, Witness witness) {
        verify(witness, true);
        changed(dsl.execute("INSERT INTO ivr.call_event(id,call_id,event_domain,event_id,sequence_no,event_type,occurred_at,received_at,payload_ciphertext,payload_redacted,payload_sha256) VALUES (?,?,'IVR_EVENT',?,?,?,?::timestamptz,?::timestamptz,?,?::jsonb,?)",
                event.id(), event.callId(), event.eventId(), event.sequenceNo(), event.eventType(), time(event.occurredAt()), time(event.receivedAt()), event.ciphertext(), event.source(), event.payloadSha256()));
    }
    @Override public void apply(String callId, UUID taskId, State before, Proposal proposal, Instant receivedAt, Witness witness) {
        verify(witness, true); State after = proposal.state();
        if (after == null) return;
        for (Leg leg : after.legs()) {
            Leg old = before.legs().stream().filter(candidate -> candidate.id().equals(leg.id())).findFirst().orElse(null);
            if (old == null) {
                changed(dsl.execute("INSERT INTO ivr.call_leg(id,call_id,leg_id,leg_type,direction,state,started_at,answered_at,ended_at,end_reason) VALUES (?,?,?,?,?,?,?::timestamptz,?::timestamptz,?::timestamptz,?)",
                        leg.id(), callId, leg.legId(), leg.role(), leg.role().equals("CALLER") ? "INBOUND" : "OUTBOUND", leg.state(),
                        time(leg.startedAt()), time(leg.answeredAt()), time(leg.endedAt()), leg.endReason()));
            } else if (!old.equals(leg)) {
                changed(dsl.execute("UPDATE ivr.call_leg SET state=?,answered_at=?::timestamptz,ended_at=?::timestamptz,end_reason=?,revision=revision+1 WHERE id=? AND revision=?",
                        leg.state(), time(leg.answeredAt()), time(leg.endedAt()), leg.endReason(), leg.id(), old.revision()));
            }
        }
        if (after.revision() != before.revision()) changed(dsl.execute("UPDATE ivr.call_record SET status=?,bridged_at=?::timestamptz,recording_started_at=?::timestamptz,recording_ended_at=?::timestamptz,ended_at=?::timestamptz,authoritative_seconds=?,end_reason=?,revision=revision+1 WHERE call_id=? AND revision=?",
                after.status(), time(after.bridgedAt()), time(after.recordingStartedAt()), time(after.recordingEndedAt()), time(after.endedAt()), after.seconds(), after.endReason(), callId, before.revision()));
        if (proposal.terminal() && taskId != null) {
            long taskRevision = dsl.fetchSingle("SELECT revision FROM ivr.outbound_call_task WHERE id=? AND status='CLAIMED' AND claimed_call_id=?", taskId, callId).get("revision", Long.class);
            changed(dsl.execute("UPDATE ivr.outbound_call_task SET status=?,reason_code=?,terminal_at=?::timestamptz,updated_at=?::timestamptz,revision=revision+1 WHERE id=? AND status='CLAIMED' AND claimed_call_id=? AND revision=?",
                    after.status().equals("ENDED") ? "COMPLETED" : "FAILED", after.endReason(), time(receivedAt), time(receivedAt), taskId, callId, taskRevision));
        }
    }
    @Override public void finish(Event event, Proposal proposal, UUID callRecordId, UUID serviceId, UUID traceId, Witness witness) {
        verify(witness, true);
        changed(dsl.execute("UPDATE ivr.call_event SET processing_status=?,reason_code=?,revision=revision+1 WHERE id=? AND processing_status='RECEIVED' AND revision=1", proposal.status(), proposal.reason(), event.id()));
        if (proposal.status().equals("APPLIED")) {
            var command = JsonSource.command(event);
            var payload = new TreeMap<String, Object>(); payload.put("callEventId", event.id()); payload.put("callId", event.callId());
            payload.put("eventId", event.eventId()); payload.put("eventType", event.eventType()); payload.put("sequenceNo", command.sequenceNo());
            payload.put("occurredAt", event.occurredAt().toString()); payload.put("authoritativeSeconds", proposal.terminal() ? proposal.state().seconds() : null);
            String canonical = OutboundCallTaskSemantics.canonical(payload);
            dsl.fetchSingle("SELECT platform.outbox_append('IVR_EVENT',?,'CALL_RECORD',?,'CALL_EVENT_APPLIED',?::jsonb,NULL,?)",
                    "call_event:" + event.eventId(), callRecordId, canonical, OutboundCallTaskSemantics.sha256(canonical));
        }
        verify(witness, true);
    }
    @Override public void audit(Event event, Proposal proposal, UUID callRecordId, UUID serviceId, UUID traceId, Witness witness) {
        verify(witness, true);
        var audit = new TreeMap<String, Object>(); audit.put("eventId", event.eventId()); audit.put("eventType", event.eventType());
        audit.put("processingStatus", proposal.status()); audit.put("reasonCode", proposal.reason());
        dsl.fetchSingle("SELECT audit.append_fact(?::timestamptz,'SERVICE',?,'IVR_CALL_EVENT','CALL_RECORD',?,?,NULL,?::jsonb,?,?)",
                time(event.receivedAt()), serviceId, callRecordId, proposal.reason(), OutboundCallTaskSemantics.canonical(audit), traceId.toString(), traceId.toString());
        verify(witness, true);
    }
    private static void changed(int rows) { if (rows != 1) throw IvrInboundResolveException.unavailable(); }
    private static final class JsonSource {
        static IvrCallEventService.Command command(Event event) {
            var finalized = new Event(event.id(), event.callId(), event.eventId(), event.eventType(), event.sequenceNo(), event.occurredAt(),
                    event.receivedAt(), event.ciphertext(), event.source(), event.payloadSha256(), "APPLIED", event.sequenceNo() == null
                    && !tools.jackson.databind.json.JsonMapper.builder().build().readTree(event.source()).get("source").get("sequenceNo").isNull() ? "SEQUENCE_CONFLICT" : null, 2);
            return new IvrCallEventCodec(null).verify(finalized);
        }
    }
}
