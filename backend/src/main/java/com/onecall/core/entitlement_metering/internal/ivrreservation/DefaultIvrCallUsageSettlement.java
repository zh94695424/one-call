package com.onecall.core.entitlement_metering.internal.ivrreservation;

import com.onecall.core.entitlement_metering.ivrreservation.IvrCallUsageSettlement;
import java.sql.Connection;
import java.time.Instant;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.*;
import java.util.function.Supplier;
import javax.sql.DataSource;
import org.jooq.DSLContext;
import org.jooq.Record;
import org.springframework.jdbc.datasource.ConnectionHolder;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import tools.jackson.databind.json.JsonMapper;

@Transactional(transactionManager = "ivrInboundTransactionManager", propagation = Propagation.MANDATORY)
public class DefaultIvrCallUsageSettlement implements IvrCallUsageSettlement {
    private final DataSource source;
    private final DSLContext dsl;
    public DefaultIvrCallUsageSettlement(DataSource source, DSLContext dsl) { this.source = source; this.dsl = dsl; }
    @Override public Observation observe(String callId, UUID expectedSubjectId, Witness witness) {
        return owner(witness, () -> observation(callId, expectedSubjectId, false));
    }
    private Observation observation(String callId, UUID subjectId, boolean lock) {
        var rows = dsl.fetch("SELECT * FROM entitlement_metering.usage_reservation WHERE call_id=?" + (lock ? " FOR UPDATE" : ""), callId);
        if (rows.isEmpty()) return null;
        if (rows.size() != 1) throw unavailable();
        var row = rows.getFirst();
        if (!Objects.equals(subjectId, row.get("subject_id", UUID.class))) throw unavailable();
        return new Observation(row.get("id", UUID.class), callId, subjectId, row.get("balance_id", UUID.class),
                row.get("authorized_units", Long.class), row.get("status", String.class), row.get("authorization_expires_at", OffsetDateTime.class).toInstant(),
                row.get("settled_units", Long.class), row.get("authority_source", String.class), row.get("revision", Long.class));
    }
    private Record lockBalance(Observation observation) {
        if (observation == null) throw unavailable();
        var rows = dsl.fetch("SELECT balance.*,grant_row.subject_id FROM entitlement_metering.entitlement_balance balance JOIN entitlement_metering.entitlement_grant grant_row ON grant_row.id=balance.grant_id WHERE balance.id=? FOR UPDATE OF balance", observation.balanceId());
        if (rows.size() != 1 || !observation.subjectId().equals(rows.getFirst().get("subject_id", UUID.class))) throw unavailable();
        return rows.getFirst();
    }
    @Override public Outcome settle(ValidatedTerminal terminal, Witness witness) {
        if (terminal == null || !"IVR_EVENT".equals(terminal.domain()) || terminal.units() < 0 || terminal.occurredAt() == null
                || terminal.backendReceivedAt() == null || terminal.serviceId() == null || terminal.traceId() == null) throw unavailable();
        return owner(witness, () -> {
            var initial = observation(terminal.callId(), terminal.subjectId(), false);
            Record balance = lockBalance(initial);
            var reservation = observation(terminal.callId(), terminal.subjectId(), true);
            if (!Objects.equals(initial, reservation) || !reservation.reservationId().equals(terminal.reservationId())) throw unavailable();
            if (Set.of("SETTLED", "RELEASED").contains(reservation.status())) {
                if (!"IVR".equals(reservation.authoritySource()) || reservation.settledUnits() != terminal.units()) throw unavailable();
                var facts = dsl.fetch("SELECT source_event_domain,source_event_id,units FROM entitlement_metering.usage_fact WHERE reservation_id=? AND usage_type='RECORDING_SECONDS'", reservation.reservationId());
                if (terminal.units() == 0 && !facts.isEmpty() || terminal.units() > 0 && (facts.size() != 1
                        || !terminal.domain().equals(facts.getFirst().get("source_event_domain", String.class))
                        || !terminal.eventId().equals(facts.getFirst().get("source_event_id", String.class))
                        || terminal.units() != facts.getFirst().get("units", Long.class))) throw unavailable();
                return new Outcome(reservation.status(), reservation.settledUnits());
            }
            if (!Set.of("HELD", "RECONCILING").contains(reservation.status())) throw unavailable();
            if (terminal.units() > reservation.authorizedUnits()) {
                reconcile(reservation, terminal.backendReceivedAt(), "DURATION_EXCEEDS_AUTHORIZED");
                return new Outcome("RECONCILING", 0, new Publication(reservation, terminal, "DURATION_EXCEEDS_AUTHORIZED"));
            }
            long reserved = balance.get("reserved_units", Long.class), consumed = balance.get("consumed_units", Long.class), granted = balance.get("granted_units", Long.class);
            if (reserved < reservation.authorizedUnits() || consumed < 0 || reserved + consumed > granted) throw unavailable();
            long nextConsumed = Math.addExact(consumed, terminal.units());
            String balanceStatus = nextConsumed == granted ? "EXHAUSTED" : balance.get("status", String.class);
            changed(dsl.execute("UPDATE entitlement_metering.entitlement_balance SET reserved_units=reserved_units-?,consumed_units=?,status=?,updated_at=?::timestamptz,revision=revision+1 WHERE id=? AND revision=?",
                    reservation.authorizedUnits(), nextConsumed, balanceStatus, time(terminal.backendReceivedAt()), reservation.balanceId(), balance.get("revision", Long.class)));
            String status = terminal.units() == 0 ? "RELEASED" : "SETTLED";
            changed(dsl.execute("UPDATE entitlement_metering.usage_reservation SET status=?,settled_units=?,authority_source='IVR',terminal_at=?::timestamptz,revision=revision+1 WHERE id=? AND status=? AND revision=?",
                    status, terminal.units(), time(terminal.backendReceivedAt()), reservation.reservationId(), reservation.status(), reservation.revision()));
            if (terminal.units() > 0) {
                var snapshot = new TreeMap<String, Object>(); snapshot.put("callId", terminal.callId()); snapshot.put("reservationId", terminal.reservationId().toString());
                snapshot.put("sourceEventDomain", terminal.domain()); snapshot.put("sourceEventId", terminal.eventId()); snapshot.put("units", terminal.units()); snapshot.put("usageType", "RECORDING_SECONDS");
                String canonical = canonical(snapshot);
                changed(dsl.execute("INSERT INTO entitlement_metering.usage_fact(id,reservation_id,balance_id,call_id,usage_type,units,source_event_domain,source_event_id,occurred_at,created_at,snapshot,snapshot_sha256) VALUES (?,?,?,?,'RECORDING_SECONDS',?,'IVR_EVENT',?,?::timestamptz,?::timestamptz,?::jsonb,?)",
                        UUID.randomUUID(), reservation.reservationId(), reservation.balanceId(), terminal.callId(), terminal.units(), terminal.eventId(),
                        time(terminal.occurredAt()), time(terminal.backendReceivedAt()), canonical, hash(canonical)));
            }
            return new Outcome(status, terminal.units(), new Publication(reservation, terminal, null));
        });
    }
    @Override public void publishOutbox(Outcome outcome, Witness witness) {
        if (outcome == null || outcome.publication() == null || outcome.status().equals("RECONCILING")) return;
        owner(witness, () -> {
            var reservation = outcome.publication().reservation(); var terminal = outcome.publication().terminal();
            String status = outcome.status();
            var payload = new TreeMap<String, Object>(); payload.put("reservationId", reservation.reservationId()); payload.put("callId", reservation.callId());
            payload.put("balanceId", reservation.balanceId()); payload.put("subjectId", reservation.subjectId()); payload.put("authorizedUnits", reservation.authorizedUnits());
            payload.put("settledUnits", terminal.units()); payload.put("sourceEventDomain", terminal.domain()); payload.put("sourceEventId", terminal.eventId());
            payload.put("terminalStatus", status); payload.put("terminalAt", terminal.backendReceivedAt().toString()); String canonical = canonical(payload);
            dsl.fetchSingle("SELECT platform.outbox_append('IVR_EVENT',?,'USAGE_RESERVATION',?,?,?::jsonb,NULL,?)",
                    "usage_reservation:" + reservation.reservationId() + (terminal.units() == 0 ? ":released" : ":settled"), reservation.reservationId(),
                    terminal.units() == 0 ? "USAGE_RELEASED" : "USAGE_SETTLED", canonical, hash(canonical));
            return null;
        });
    }
    @Override public void publishAudit(Outcome outcome, Witness witness) {
        if (outcome == null || outcome.publication() == null) return;
        owner(witness, () -> {
            var publication = outcome.publication(); var terminal = publication.terminal();
            audit(publication.reservation(), outcome.status(), publication.reason(), terminal.backendReceivedAt(), terminal.serviceId(), terminal.traceId());
            return null;
        });
    }
    @Override public Outcome observeUnknown(String callId, UUID reservationId, UUID subjectId, Instant backendReceivedAt, UUID serviceId, UUID traceId, Witness witness) {
        return owner(witness, () -> {
            var initial = observation(callId, subjectId, false); lockBalance(initial);
            var reservation = observation(callId, subjectId, true);
            if (!Objects.equals(initial, reservation) || !reservation.reservationId().equals(reservationId) || backendReceivedAt == null) throw unavailable();
            if (reservation.status().equals("HELD") && !backendReceivedAt.isBefore(reservation.expiresAt())) {
                reconcile(reservation, backendReceivedAt, "LINE_OUTCOME_UNKNOWN");
                var terminal = new ValidatedTerminal(callId, reservationId, subjectId, "IVR_EVENT", null, 0,
                        backendReceivedAt, backendReceivedAt, serviceId, traceId);
                return new Outcome("RECONCILING", 0, new Publication(reservation, terminal, "LINE_OUTCOME_UNKNOWN"));
            }
            return null;
        });
    }
    private void reconcile(Observation reservation, Instant at, String reason) {
        changed(dsl.execute("UPDATE entitlement_metering.usage_reservation SET status='RECONCILING',reconciliation_due_at=?::timestamptz,reconciliation_attempt_count=reconciliation_attempt_count+1,last_reconciled_at=?::timestamptz,last_error_code=?,revision=revision+1 WHERE id=? AND status=? AND revision=?",
                time(at), time(at), reason, reservation.reservationId(), reservation.status(), reservation.revision()));
    }
    private void audit(Observation reservation, String status, String reason, Instant at, UUID serviceId, UUID traceId) {
        var snapshot = new TreeMap<String, Object>(); snapshot.put("reservationId", reservation.reservationId()); snapshot.put("status", status); snapshot.put("reasonCode", reason);
        dsl.fetchSingle("SELECT audit.append_fact(?::timestamptz,'SERVICE',?,'IVR_USAGE_SETTLEMENT','USAGE_RESERVATION',?,?,NULL,?::jsonb,?,?)",
                time(at), serviceId, reservation.reservationId(), reason, canonical(snapshot), traceId.toString(), traceId.toString());
    }
    private static OffsetDateTime time(Instant at) { return at.atOffset(ZoneOffset.UTC); }
    private static String canonical(Map<String, Object> value) { return JsonMapper.builder().build().writeValueAsString(new TreeMap<>(value)); }
    private static String hash(String value) {
        try { return HexFormat.of().formatHex(java.security.MessageDigest.getInstance("SHA-256").digest(value.getBytes(java.nio.charset.StandardCharsets.UTF_8))); }
        catch (java.security.NoSuchAlgorithmException failure) { throw unavailable(); }
    }
    private <Value> Value owner(Witness witness, Supplier<Value> action) {
        Connection connection = connection(); verify(connection, witness, "ivr_role");
        try { dsl.execute("SET LOCAL ROLE entitlement_metering_role"); verify(connection, witness, "entitlement_metering_role"); return action.get(); }
        finally {
            try { dsl.execute("SET LOCAL ROLE ivr_role"); verify(connection, witness, "ivr_role"); }
            catch (RuntimeException failure) { ((ConnectionHolder) TransactionSynchronizationManager.getResource(source)).setRollbackOnly(); throw unavailable(); }
        }
    }
    private Connection connection() {
        if (!TransactionSynchronizationManager.isActualTransactionActive() || TransactionSynchronizationManager.isCurrentTransactionReadOnly()
                || !(TransactionSynchronizationManager.getResource(source) instanceof ConnectionHolder holder) || holder.isRollbackOnly()) throw unavailable();
        try {
            Connection connection = holder.getConnection();
            if (connection.getAutoCommit() || connection.getTransactionIsolation() != Connection.TRANSACTION_READ_COMMITTED) throw unavailable();
            return connection;
        } catch (java.sql.SQLException failure) { throw unavailable(); }
    }
    private void verify(Connection connection, Witness witness, String role) {
        if (connection() != connection || witness == null) throw unavailable();
        var row = dsl.fetchSingle("SELECT session_user AS login,current_user AS role,pg_backend_pid() AS pid,txid_current() AS transaction_id");
        if (!witness.login().equals(row.get("login", String.class)) || !role.equals(row.get("role", String.class))
                || witness.pid() != row.get("pid", Integer.class) || witness.transactionId() != row.get("transaction_id", Long.class)) throw unavailable();
    }
    private static void changed(int count) { if (count != 1) throw unavailable(); }
    private static IllegalStateException unavailable() { return new IllegalStateException("IVR settlement unavailable"); }
}
