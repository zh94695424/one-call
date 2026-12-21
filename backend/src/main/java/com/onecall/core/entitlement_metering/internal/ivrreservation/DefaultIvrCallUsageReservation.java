package com.onecall.core.entitlement_metering.internal.ivrreservation;

import com.onecall.core.entitlement_metering.ivrreservation.IvrCallUsageReservation;
import java.sql.Connection;
import java.time.Instant;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;
import java.util.function.Supplier;
import javax.sql.DataSource;
import org.jooq.DSLContext;
import org.springframework.jdbc.datasource.ConnectionHolder;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronizationManager;

public class DefaultIvrCallUsageReservation implements IvrCallUsageReservation {
    private final DataSource source;
    private final DSLContext dsl;
    public DefaultIvrCallUsageReservation(DataSource source, DSLContext dsl) { this.source = source; this.dsl = dsl; }
    @Override
    @Transactional(transactionManager = "ivrInboundTransactionManager", propagation = Propagation.MANDATORY)
    public Preview preview(UUID subject, ApprovedInput input, Witness witness) {
        return owner(witness, () -> IvrBalanceSelection.select(subject, input, balances(subject, false), time()));
    }
    @Override
    @Transactional(transactionManager = "ivrInboundTransactionManager", propagation = Propagation.MANDATORY)
    public Reservation reserve(String callId, UUID subject, ApprovedInput input, Preview preview, Witness witness) {
        return owner(witness, () -> {
            if (preview == null || preview.denial() != Denial.NONE || preview.balanceId() == null) return denied(Denial.DATA_INTEGRITY, time());
            var selectedRows = dsl.fetch("SELECT id FROM entitlement_metering.entitlement_balance WHERE id=? FOR UPDATE", preview.balanceId());
            if (selectedRows.size() != 1) return denied(Denial.DATA_INTEGRITY, time());
            Instant time = time();
            var existing = dsl.fetch("SELECT id,balance_id,subject_id,authorized_units,authorization_expires_at,status,created_at FROM entitlement_metering.usage_reservation WHERE call_id=? FOR UPDATE", callId);
            if (!existing.isEmpty()) {
                if (existing.size() != 1 || !IvrBalanceSelection.approved(input)) return denied(Denial.DATA_INTEGRITY, time);
                var row = existing.getFirst();
                Instant original = row.get("created_at", OffsetDateTime.class).toInstant();
                Instant frozenCutoff = row.get("authorization_expires_at", OffsetDateTime.class).toInstant();
                int expectedUnits = IvrBalanceSelection.units(input, preview.availableUnits());
                if (!subject.equals(row.get("subject_id", UUID.class)) || !preview.balanceId().equals(row.get("balance_id", UUID.class))
                        || expectedUnits != row.get("authorized_units", Long.class) || !"HELD".equals(row.get("status", String.class))
                        || !original.plus(input.authorizationWindow()).equals(frozenCutoff)) return denied(Denial.DATA_INTEGRITY, time);
                return new Reservation(Denial.NONE, row.get("id", UUID.class), preview.balanceId(), preview.availableUnits(), expectedUnits, original, frozenCutoff);
            }
            List<IvrBalanceSelection.Balance> balances = balances(subject, false);
            Preview current = IvrBalanceSelection.select(subject, input, balances, time);
            if (current.denial() != Denial.NONE || !preview.balanceId().equals(current.balanceId())) return denied(current.denial() == Denial.NONE ? Denial.DATA_INTEGRITY : current.denial(), time);
            var balance = balances.stream().filter(candidate -> candidate.id().equals(current.balanceId())).findFirst().orElseThrow();
            int units = IvrBalanceSelection.units(input, current.availableUnits());
            if (units <= 0) return denied(Denial.DATA_INTEGRITY, time);
            Instant cutoff = time.plus(input.authorizationWindow());
            int changed = dsl.execute("UPDATE entitlement_metering.entitlement_balance SET reserved_units=reserved_units+?,revision=revision+1,updated_at=?::timestamptz WHERE id=? AND revision=? AND status='AVAILABLE' AND granted_units=? AND granted_units-reserved_units-consumed_units>=?", units, OffsetDateTime.ofInstant(time, java.time.ZoneOffset.UTC), balance.id(), balance.revision(), balance.grantUnits(), units);
            if (changed != 1) return denied(Denial.DATA_INTEGRITY, time);
            UUID reservation = UUID.randomUUID();
            dsl.execute("INSERT INTO entitlement_metering.usage_reservation(id,call_id,balance_id,subject_id,authorized_units,status,authorization_expires_at,created_at) VALUES (?,?,?,?,?,'HELD',?::timestamptz,?::timestamptz)", reservation, callId, balance.id(), subject, units, OffsetDateTime.ofInstant(cutoff, java.time.ZoneOffset.UTC), OffsetDateTime.ofInstant(time, java.time.ZoneOffset.UTC));
            return new Reservation(Denial.NONE, reservation, balance.id(), current.availableUnits(), units, time, cutoff);
        });
    }
    private List<IvrBalanceSelection.Balance> balances(UUID subject, boolean lock) {
        if (lock) throw unavailable();
        return dsl.fetch("SELECT balance.id,grant_row.subject_id,balance.granted_units,grant_row.granted_units AS grant_units,balance.reserved_units,balance.consumed_units,balance.status,grant_row.entitlement_type,grant_row.valid_from,grant_row.expires_at,balance.revision FROM entitlement_metering.entitlement_balance balance JOIN entitlement_metering.entitlement_grant grant_row ON grant_row.id=balance.grant_id WHERE grant_row.subject_id=? ORDER BY balance.id", subject).map(row -> new IvrBalanceSelection.Balance(row.get("id", UUID.class), row.get("subject_id", UUID.class), row.get("granted_units", Long.class), row.get("grant_units", Long.class), row.get("reserved_units", Long.class), row.get("consumed_units", Long.class), row.get("status", String.class), row.get("entitlement_type", String.class), row.get("valid_from", OffsetDateTime.class).toInstant(), row.get("expires_at", OffsetDateTime.class).toInstant(), row.get("revision", Long.class)));
    }
    private Instant time() { return dsl.fetchSingle("SELECT clock_timestamp() AS at").get("at", OffsetDateTime.class).toInstant(); }
    private static Reservation denied(Denial denial, Instant time) { return new Reservation(denial, null, null, 0, null, time, null); }
    private <Value> Value owner(Witness witness, Supplier<Value> action) {
        Connection connection = connection();
        verify(connection, witness, "ivr_role");
        try {
            dsl.execute("SET LOCAL ROLE entitlement_metering_role");
            verify(connection, witness, "entitlement_metering_role");
            return action.get();
        } finally {
            try { dsl.execute("SET LOCAL ROLE ivr_role"); verify(connection, witness, "ivr_role"); }
            catch (RuntimeException failure) { ((ConnectionHolder) TransactionSynchronizationManager.getResource(source)).setRollbackOnly(); throw unavailable(); }
        }
    }
    private Connection connection() {
        if (!TransactionSynchronizationManager.isActualTransactionActive()
                || !(TransactionSynchronizationManager.getResource(source) instanceof ConnectionHolder holder)) throw unavailable();
        try {
            var connection = holder.getConnection();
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
    private static IllegalStateException unavailable() { return new IllegalStateException("IVR reservation unavailable"); }
}
