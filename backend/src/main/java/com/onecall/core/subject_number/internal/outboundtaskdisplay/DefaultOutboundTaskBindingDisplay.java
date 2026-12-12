package com.onecall.core.subject_number.internal.outboundtaskdisplay;

import com.onecall.core.subject_number.outboundtaskdisplay.OutboundTaskBindingDisplay;
import java.sql.Connection;
import java.util.Optional;
import java.util.UUID;
import javax.sql.DataSource;
import org.jooq.DSLContext;
import org.springframework.jdbc.datasource.ConnectionHolder;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronizationManager;

public class DefaultOutboundTaskBindingDisplay implements OutboundTaskBindingDisplay {
    private final DataSource source;
    private final DSLContext dsl;
    public DefaultOutboundTaskBindingDisplay(DataSource source, DSLContext dsl) { this.source = source; this.dsl = dsl; }
    @Override
    @Transactional(transactionManager = "outboundTaskTransactionManager", propagation = Propagation.MANDATORY)
    public Optional<Display> read(UUID bindingId, UUID subjectId, UUID ownerAccountId, UUID ownerOrganizationId, Witness witness) {
        Connection connection = connection();
        verify(connection, witness, "ivr_role");
        try {
            dsl.execute("SET LOCAL ROLE subject_number_role");
            verify(connection, witness, "subject_number_role");
            var rows = dsl.fetch("SELECT binding.id AS binding_id,binding.subject_id,binding.number_masked FROM subject_number.caller_number_binding binding JOIN subject_number.business_subject subject ON subject.id=binding.subject_id WHERE binding.id=? AND binding.subject_id=? AND subject.owner_account_id IS NOT DISTINCT FROM ?::uuid AND subject.owner_organization_id IS NOT DISTINCT FROM ?::uuid", bindingId, subjectId, ownerAccountId, ownerOrganizationId);
            if (rows.size() > 1) throw unavailable();
            if (rows.isEmpty()) return Optional.empty();
            var row = rows.getFirst();
            String mask = row.get("number_masked", String.class);
            if (mask == null || mask.length() > 64 || !mask.matches("[0-9+*() -]+") || !mask.contains("*")
                    || java.util.regex.Pattern.compile("[0-9]{6}").matcher(mask).find()) throw unavailable();
            return Optional.of(new Display(row.get("binding_id", UUID.class), row.get("subject_id", UUID.class), mask));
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
    private static IllegalStateException unavailable() { return new IllegalStateException("Outbound task binding display unavailable"); }
}
