package com.onecall.core.activation_consent.internal.outboundtasklock;

import com.onecall.core.activation_consent.outboundtasklock.OutboundTaskActivationLock;
import java.sql.Connection;
import java.util.Optional;
import java.util.UUID;
import javax.sql.DataSource;
import org.jooq.DSLContext;
import org.springframework.jdbc.datasource.ConnectionHolder;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronizationManager;

public class DefaultOutboundTaskActivationLock implements OutboundTaskActivationLock {
    private final DataSource source;
    private final DSLContext dsl;
    public DefaultOutboundTaskActivationLock(DataSource source, DSLContext dsl) { this.source = source; this.dsl = dsl; }
    @Override
    @Transactional(transactionManager = "outboundTaskTransactionManager", propagation = Propagation.MANDATORY)
    public Optional<Activation> lock(UUID subjectId, Witness witness) {
        Connection connection = connection();
        verify(connection, witness, "ivr_role");
        try {
            dsl.execute("SET LOCAL ROLE activation_consent_role");
            verify(connection, witness, "activation_consent_role");
            var rows = dsl.fetch("SELECT id,subject_id,status,revision FROM activation_consent.service_activation WHERE subject_id=? FOR UPDATE", subjectId);
            if (rows.size() > 1) throw unavailable();
            return rows.isEmpty() ? Optional.empty() : Optional.of(new Activation(rows.getFirst().get("subject_id", UUID.class), rows.getFirst().get("id", UUID.class), rows.getFirst().get("status", String.class), rows.getFirst().get("revision", Long.class)));
        } finally {
            try { dsl.execute("SET LOCAL ROLE ivr_role"); verify(connection, witness, "ivr_role"); }
            catch (RuntimeException failure) { ((ConnectionHolder) TransactionSynchronizationManager.getResource(source)).setRollbackOnly(); throw unavailable(); }
        }
    }
    private Connection connection() {
        if (!TransactionSynchronizationManager.isActualTransactionActive() || TransactionSynchronizationManager.isCurrentTransactionReadOnly()
                || !(TransactionSynchronizationManager.getResource(source) instanceof ConnectionHolder holder)) throw unavailable();
        try {
            var connection = holder.getConnection();
            if (connection.getAutoCommit() || connection.isReadOnly() || connection.getTransactionIsolation() != Connection.TRANSACTION_READ_COMMITTED) throw unavailable();
            return connection;
        } catch (java.sql.SQLException failure) { throw unavailable(); }
    }
    private void verify(Connection connection, Witness witness, String role) {
        if (connection() != connection || witness == null) throw unavailable();
        var row = dsl.fetchSingle("SELECT session_user AS login,current_user AS role,pg_backend_pid() AS pid,txid_current() AS transaction_id");
        if (!witness.login().equals(row.get("login", String.class)) || !role.equals(row.get("role", String.class))
                || witness.pid() != row.get("pid", Integer.class) || witness.transactionId() != row.get("transaction_id", Long.class)) throw unavailable();
    }
    private static IllegalStateException unavailable() { return new IllegalStateException("Outbound task activation lock unavailable"); }
}
