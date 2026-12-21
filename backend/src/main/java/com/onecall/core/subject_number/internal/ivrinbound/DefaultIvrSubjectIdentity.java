package com.onecall.core.subject_number.internal.ivrinbound;

import com.onecall.core.subject_number.ivrinbound.IvrSubjectIdentity;
import java.sql.Connection;
import java.util.UUID;
import javax.sql.DataSource;
import org.jooq.DSLContext;
import org.springframework.jdbc.datasource.ConnectionHolder;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronizationManager;

public class DefaultIvrSubjectIdentity implements IvrSubjectIdentity {
    private final DataSource source;
    private final DSLContext dsl;
    public DefaultIvrSubjectIdentity(DataSource source, DSLContext dsl) { this.source = source; this.dsl = dsl; }
    @Override
    @Transactional(transactionManager = "ivrInboundTransactionManager", propagation = Propagation.MANDATORY)
    public Identity discover(String hmac, Witness witness) { return execute(null, hmac, witness); }
    @Override
    @Transactional(transactionManager = "ivrInboundTransactionManager", propagation = Propagation.MANDATORY)
    public Identity findOrCreate(ObservedNumber number, Witness witness) {
        if (number == null) throw unavailable();
        return execute(number, number.hmac(), witness);
    }
    private Identity execute(ObservedNumber number, String hmac, Witness witness) {
        Connection connection = connection();
        verify(connection, witness, "ivr_role");
        if (hmac == null || !hmac.matches("[0-9a-f]{64}")) throw unavailable();
        RuntimeException originalFailure = null;
        try {
            dsl.execute("SET LOCAL ROLE subject_number_role");
            verify(connection, witness, "subject_number_role");
            if (number != null) dsl.fetch("SELECT pg_advisory_xact_lock(pg_catalog.hashtextextended(?,0))", "subject_number.number:" + hmac);
            var rows = dsl.fetch("SELECT binding.id,binding.subject_id,binding.status,subject.owner_account_id,subject.owner_organization_id FROM subject_number.caller_number_binding binding JOIN subject_number.business_subject subject ON subject.id=binding.subject_id WHERE binding.number_hmac=? AND binding.status IN ('ACTIVE','DISABLED') ORDER BY binding.id LIMIT 3", hmac);
            var active = rows.stream().filter(row -> "ACTIVE".equals(row.get("status", String.class))).toList();
            if (active.size() > 1) return new Identity(Status.CONFLICT, null, null, null, null);
            if (active.size() == 1) {
                var row = active.getFirst();
                return new Identity(Status.ACTIVE, row.get("subject_id", UUID.class), row.get("id", UUID.class), row.get("owner_account_id", UUID.class), row.get("owner_organization_id", UUID.class));
            }
            if (!rows.isEmpty()) {
                var row = rows.getFirst();
                return new Identity(Status.IVR_NUMBER_BINDING_DISABLED, row.get("subject_id", UUID.class), row.get("id", UUID.class), row.get("owner_account_id", UUID.class), row.get("owner_organization_id", UUID.class));
            }
            if (number == null) return new Identity(Status.ABSENT, null, null, null, null);
            if (!java.util.Set.of("MOBILE", "LANDLINE").contains(number.numberType()) || number.ciphertext() == null
                    || !number.ciphertext().matches("v1\\.[A-Za-z0-9._:/-]+\\..+") || number.masked() == null || number.masked().isBlank()) throw unavailable();
            UUID subject = UUID.randomUUID();
            UUID binding = UUID.randomUUID();
            dsl.execute("INSERT INTO subject_number.business_subject(id,source) VALUES (?,'IVR')", subject);
            dsl.execute("INSERT INTO subject_number.caller_number_binding(id,subject_id,number_type,number_ciphertext,number_hmac,number_masked,status,verified_at) VALUES (?,?,?,?,?,?,'ACTIVE',clock_timestamp())", binding, subject, number.numberType(), number.ciphertext(), hmac, number.masked());
            return new Identity(Status.ACTIVE, subject, binding, null, null);
        } catch (RuntimeException failure) {
            originalFailure = failure;
            throw failure;
        } finally {
            try { dsl.execute("SET LOCAL ROLE ivr_role"); verify(connection, witness, "ivr_role"); }
            catch (RuntimeException failure) {
                ((ConnectionHolder) TransactionSynchronizationManager.getResource(source)).setRollbackOnly();
                var unavailable = unavailable(); unavailable.initCause(originalFailure == null ? failure : originalFailure); throw unavailable;
            }
        }
    }
    private Connection connection() {
        if (!TransactionSynchronizationManager.isActualTransactionActive()
                || !(TransactionSynchronizationManager.getResource(source) instanceof ConnectionHolder holder)) throw unavailable();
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
    private static IllegalStateException unavailable() { return new IllegalStateException("IVR subject identity unavailable"); }
}
