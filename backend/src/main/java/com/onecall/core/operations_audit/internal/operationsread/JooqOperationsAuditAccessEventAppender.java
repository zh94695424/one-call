package com.onecall.core.operations_audit.internal.operationsread;

import com.onecall.core.operations_iam.subjectread.OperationsAuditAccessEventPort;
import com.onecall.core.operations_iam.subjectread.OperationsSubjectReadService.Code;
import com.onecall.core.operations_iam.subjectread.OperationsSubjectReadService.Failure;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.sql.Connection;
import java.sql.SQLException;
import java.sql.SQLTransientConnectionException;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.Collections;
import java.util.HexFormat;
import java.util.IdentityHashMap;
import java.util.Set;
import java.util.UUID;
import javax.sql.DataSource;
import org.jooq.DSLContext;
import org.jooq.Record;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Lazy;
import org.springframework.context.annotation.Profile;
import org.springframework.jdbc.datasource.ConnectionHolder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.TransactionDefinition;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import org.springframework.transaction.support.TransactionTemplate;

@Component("operationsAuditAccessEventAppender")
@Profile("persistence")
@ConditionalOnProperty(prefix = "onecall.operations-subject-read", name = "enabled", havingValue = "true")
@Lazy
public final class JooqOperationsAuditAccessEventAppender implements OperationsAuditAccessEventPort {
    private static final Logger LOG = LoggerFactory.getLogger(JooqOperationsAuditAccessEventAppender.class);
    private final TransactionTemplate transaction;
    private final DataSource dataSource;
    private final DSLContext dsl;

    public JooqOperationsAuditAccessEventAppender(
            @Qualifier("operationsSubjectReadAuditAccessEventTransactionTemplate") TransactionTemplate transaction,
            @Qualifier("operationsSubjectReadDataSource") DataSource dataSource,
            @Qualifier("operationsSubjectReadDsl") DSLContext dsl) {
        if (transaction.isReadOnly() || transaction.getPropagationBehavior() != TransactionDefinition.PROPAGATION_REQUIRES_NEW
                || transaction.getIsolationLevel() != TransactionDefinition.ISOLATION_READ_COMMITTED || transaction.getTimeout() != 5)
            throw new IllegalStateException("Audit access append unavailable");
        this.transaction = transaction; this.dataSource = dataSource; this.dsl = dsl;
    }

    @Override public UUID append(AccessEvent event) {
        try {
            String fingerprint = fingerprint(event);
            UUID result = transaction.execute(status -> {
                Connection connection = connection();
                Record witness = identity();
                assertIdentity(connection, witness, "pa36_operations");
                RuntimeException primary = null;
                try {
                    dsl.execute("SET LOCAL statement_timeout = '2000ms'");
                    dsl.execute("SET LOCAL lock_timeout = '250ms'");
                    dsl.execute("SET LOCAL idle_in_transaction_session_timeout = '5000ms'");
                    var limits = dsl.fetchSingle("SELECT current_setting('statement_timeout') AS statement, current_setting('lock_timeout') AS lock, current_setting('idle_in_transaction_session_timeout') AS idle");
                    if (!"2s".equals(limits.get("statement", String.class)) || !"250ms".equals(limits.get("lock", String.class))
                            || !"5s".equals(limits.get("idle", String.class))) throw unavailable();
                    dsl.execute("SET LOCAL ROLE operations_iam_role");
                    assertIdentity(connection, witness, "operations_iam_role");
                    var row = dsl.fetchSingle("SELECT audit.append_access_event(?::uuid, ?::timestamptz, ?::text, ?::text, ?::uuid, ?::text, ?::text) AS id",
                            event.traceId(), OffsetDateTime.ofInstant(event.occurredAt().truncatedTo(ChronoUnit.MICROS), ZoneOffset.UTC),
                            event.actionCode(), event.actorType(), event.actorId(), event.reasonCode(), fingerprint);
                    assertIdentity(connection, witness, "operations_iam_role");
                    UUID identifier = row.get("id", UUID.class);
                    if (identifier == null) throw unavailable();
                    return identifier;
                } catch (RuntimeException failure) {
                    primary = failure;
                    throw failure;
                } finally {
                    try {
                        dsl.execute("SET LOCAL ROLE NONE");
                        assertIdentity(connection, witness, "pa36_operations");
                    } catch (RuntimeException cleanup) {
                        if (primary == null) throw cleanup;
                        primary.addSuppressed(cleanup);
                    }
                }
            });
            if (result == null) throw unavailable();
            return result;
        } catch (RuntimeException failure) {
            signal(failure);
            throw unavailable();
        }
    }

    static String canonical(AccessEvent event) {
        return "onecall:operations-audit-access-event:v1\n"
                + "action=" + event.actionCode() + "\n"
                + "actor_type=" + event.actorType() + "\n"
                + "actor_id=" + (event.actorId() == null ? "-" : event.actorId()) + "\n"
                + "object_type=AUDIT\n"
                + "reason=" + (event.reasonCode() == null ? "-" : event.reasonCode()) + "\n"
                + "occurred_at=" + DateTimeFormatter.ISO_INSTANT.format(event.occurredAt().truncatedTo(ChronoUnit.MICROS)) + "\n"
                + "trace=" + event.traceId();
    }

    static String fingerprint(AccessEvent event) {
        try { return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(canonical(event).getBytes(StandardCharsets.UTF_8))); }
        catch (NoSuchAlgorithmException unavailable) { throw new IllegalStateException("Audit digest unavailable"); }
    }

    private Connection connection() {
        if (!TransactionSynchronizationManager.isActualTransactionActive() || TransactionSynchronizationManager.isCurrentTransactionReadOnly()
                || !(TransactionSynchronizationManager.getResource(dataSource) instanceof ConnectionHolder holder)) throw unavailable();
        Connection connection = holder.getConnection();
        try {
            if (connection.getAutoCommit() || connection.isReadOnly() || connection.getTransactionIsolation() != Connection.TRANSACTION_READ_COMMITTED)
                throw unavailable();
        } catch (SQLException failure) { throw unavailable(); }
        return connection;
    }

    private Record identity() {
        return dsl.fetchSingle("SELECT session_user AS login, current_user AS role, pg_backend_pid() AS backend, txid_current() AS transaction, current_setting('transaction_read_only') AS readonly");
    }

    private void assertIdentity(Connection expected, Record witness, String role) {
        if (connection() != expected) throw unavailable();
        var current = identity();
        if (!"pa36_operations".equals(witness.get("login", String.class))
                || !"pa36_operations".equals(current.get("login", String.class)) || !role.equals(current.get("role", String.class))
                || witness.get("backend", Integer.class) == null || witness.get("transaction", Long.class) == null
                || !witness.get("backend", Integer.class).equals(current.get("backend", Integer.class))
                || !witness.get("transaction", Long.class).equals(current.get("transaction", Long.class))
                || !"off".equals(current.get("readonly", String.class))) throw unavailable();
    }

    private static void signal(RuntimeException failure) {
        try {
            String classification = "SQL_FAILURE";
            Set<Throwable> visited = Collections.newSetFromMap(new IdentityHashMap<>());
            for (Throwable cause = failure; cause != null && visited.add(cause); cause = cause.getCause()) {
                if (cause instanceof SQLException sql && "P0001".equals(sql.getSQLState())) {
                    String message = sql.getMessage();
                    if (message != null && message.contains("AUDIT_ACCESS_EVENT_CONFLICT")) { classification = "CONFLICT"; break; }
                    if (message != null && message.contains("AUDIT_ACCESS_ARGUMENT_INVALID")) { classification = "ARGUMENT_INVALID"; break; }
                }
                if (cause instanceof SQLTransientConnectionException) classification = "POOL_TIMEOUT";
            }
            LOG.warn("OPERATIONS_AUDIT_ACCESS_APPEND_FAILED {}", classification);
        } catch (RuntimeException ignored) { }
    }

    private static Failure unavailable() { return new Failure(Code.SERVICE_UNAVAILABLE); }
}
