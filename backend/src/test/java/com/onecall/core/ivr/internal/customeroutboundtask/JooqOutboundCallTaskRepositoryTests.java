package com.onecall.core.ivr.internal.customeroutboundtask;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;
import java.nio.file.*;
import java.util.*;
import org.junit.jupiter.api.Test;
import org.jooq.DSLContext;
import org.jooq.SQLDialect;
import org.jooq.impl.DSL;
import org.jooq.tools.jdbc.*;

class JooqOutboundCallTaskRepositoryTests {
    @Test void usesPreparedExactScopeQueriesAndNoCallerSuppliedSql() throws Exception {
        var statements = new ArrayList<MockExecuteContext>();
        var connection = new MockConnection(context -> {
            statements.add(context); return new MockResult[] {new MockResult(0, DSL.using(SQLDialect.POSTGRES).newResult(DSL.field("id", UUID.class)))};
        });
        var repository = new JooqOutboundCallTaskRepository(mock(javax.sql.DataSource.class), DSL.using(connection, SQLDialect.POSTGRES), "fixture");
        var caller = new com.onecall.core.ivr.customeroutboundtask.CustomerOutboundCallTaskService.Caller(UUID.randomUUID(), "WEB", "PERSONAL", null);
        repository.discoverTask("legacy-task-id", caller);
        assertThat(statements).hasSize(1); assertThat(statements.getFirst().sql()).contains("task_id=?", "created_by_account_id=?", "owner_account_id=?", "owner_organization_id IS NULL").doesNotContain("legacy-task-id");
        assertThat(statements.getFirst().bindings()).containsExactly("legacy-task-id", caller.accountId(), caller.accountId());
        assertThat(source()).doesNotContain("SELECT *", "subject_risk_state", "calleeNumberNormalized");
    }
    @Test void takesFrozenCallerNumberSubjectAccessTaskOutboxLockOrder() throws Exception {
        var statements = new ArrayList<MockExecuteContext>();
        var connection = new MockConnection(context -> {
            statements.add(context);
            var result = DSL.using(SQLDialect.POSTGRES).newResult(DSL.field("lock", String.class));
            result.add(DSL.using(SQLDialect.POSTGRES).newRecord(DSL.field("lock", String.class)).values("locked"));
            return new MockResult[] {new MockResult(1, result)};
        });
        var repository = new JooqOutboundCallTaskRepository(mock(javax.sql.DataSource.class), DSL.using(connection, SQLDialect.POSTGRES), "fixture");
        UUID subject = UUID.randomUUID(); repository.lockCaller("a".repeat(64)); repository.lockNumber("a".repeat(64)); repository.lockSubject(subject);
        assertThat(statements.stream().map(context -> context.bindings()[0])).containsExactly("ivr.caller:" + "a".repeat(64), "subject_number.number:" + "a".repeat(64), "subject_number.subject:" + subject);
        assertThat(statements).allSatisfy(context -> assertThat(context.sql()).isEqualTo("SELECT pg_advisory_xact_lock(pg_catalog.hashtextextended(?,0))"));
    }
    @Test void verifiesSameConnectionPidTransactionAndLiteralRoleRestoration() throws Exception {
        var repository = new JooqOutboundCallTaskRepository(mock(javax.sql.DataSource.class), mock(DSLContext.class), "fixture");
        assertThatThrownBy(() -> repository.begin(false)).hasMessage("SERVICE_UNAVAILABLE");
        assertThat(source()).contains("SET LOCAL ROLE ivr_role", "SET LOCAL ROLE NONE", "enlisted.get() != connection", "pg_backend_pid() AS pid,txid_current() AS transaction_id", "afterCompletion", "setRollbackOnly()", "pg_catalog.pg_auth_members", "admin_option", "pg_has_role(session_user,oid,'SET')", "Set.of(\"ivr_role\", \"subject_number_role\", \"activation_consent_role\")").doesNotContain("CREATE ROLE", "GRANT ", "operationsSubjectReadDataSource");
    }
    @Test void usesPostLockPostgresTimeAndFrozenThirtySecondInsert() throws Exception {
        String source = source();
        assertThat(source).contains("clock_timestamp()", "decision.at+interval '30 seconds'", "'PENDING',NULL,30", "UUID.randomUUID()", "identity.toString()", "RETURNING ", "platform.outbox_append('IVR_EVENT',?,'OUTBOUND_CALL_TASK',?,?,?::jsonb,NULL,?)").doesNotContain("Instant.now(", "SELECT now()", "DELETE FROM");
        assertThat(JooqOutboundCallTaskRepository.TASK_COLUMNS.split(",")).hasSize(23);
    }
    private static String source() throws Exception { return Files.readString(Path.of("src/main/java/com/onecall/core/ivr/internal/customeroutboundtask/JooqOutboundCallTaskRepository.java")); }
    @Test void requiresExactlyOneUnexpiredRevisionMatchedReplacementRow() throws Exception {
        var statements = new ArrayList<MockExecuteContext>();
        var connection = new MockConnection(context -> { statements.add(context); return new MockResult[] {new MockResult(0, DSL.using(SQLDialect.POSTGRES).newResult(DSL.field("id", UUID.class)))}; });
        var repository = new JooqOutboundCallTaskRepository(mock(javax.sql.DataSource.class), DSL.using(connection, SQLDialect.POSTGRES), "fixture");
        UUID account = UUID.randomUUID(), binding = UUID.randomUUID(), subject = UUID.randomUUID();
        var caller = new com.onecall.core.ivr.customeroutboundtask.CustomerOutboundCallTaskService.Caller(account, "WEB", "PERSONAL", null);
        var task = new OutboundCallTaskRepository.Task(UUID.randomUUID(), "old-opaque", binding, subject, account, null, account, "a".repeat(64), "123*56", "EVIDENCE_CALL", "PENDING", null, 30, java.time.Instant.EPOCH.plusSeconds(30), "old", "b".repeat(64), java.time.Instant.EPOCH, 7, null);
        assertThat(repository.replacePending(task, caller)).isEmpty();
        assertThat(statements.getFirst().sql()).contains("WITH decision AS MATERIALIZED (SELECT clock_timestamp() AS at)", "task.id=? AND task.task_id=?", "task.created_by_account_id=?", "task.owner_account_id=? AND task.owner_organization_id IS NULL", "task.caller_binding_id=? AND task.subject_id=?", "task.caller_number_hmac=?", "task.status='PENDING' AND task.expires_at>decision.at AND task.revision=?", "revision=task.revision+1", "RETURNING ");
        assertThat(statements.getFirst().bindings()).containsExactly(task.id(), task.taskId(), account, account, binding, subject, task.hmac(), 7L);
        assertThat(repository.expirePending(task)).isEmpty();
        assertThat(statements.get(1).sql()).contains("task.expires_at<=decision.at", "task.revision=?").doesNotContain("created_by_account_id=?", "owner_account_id=?");
        assertThat(statements.get(1).bindings()).containsExactly(task.id(), task.taskId(), task.hmac(), subject, 7L);
        var two = mock(DSLContext.class);
        var rows = DSL.using(SQLDialect.POSTGRES).newResult(DSL.field("id", UUID.class));
        rows.add(DSL.using(SQLDialect.POSTGRES).newRecord(DSL.field("id", UUID.class)).values(UUID.randomUUID()));
        rows.add(DSL.using(SQLDialect.POSTGRES).newRecord(DSL.field("id", UUID.class)).values(UUID.randomUUID()));
        doReturn(rows).when(two).fetch(anyString(), any(Object[].class));
        assertThatThrownBy(() -> new JooqOutboundCallTaskRepository(mock(javax.sql.DataSource.class), two, "fixture").replacePending(task, caller)).hasMessage("SERVICE_UNAVAILABLE");
    }
    @Test void rollsBackBeforeClassifyingUniqueConstraintFailure() throws Exception {
        String service = Files.readString(Path.of("src/main/java/com/onecall/core/ivr/internal/customeroutboundtask/DefaultCustomerOutboundCallTaskService.java"));
        assertThat(service).contains("knownCreateUnique(failure)", "createDecision(command, caller, witness, false)", "uq_outbound_task_idempotency", "uq_outbound_task_live_caller", "getServerErrorMessage", "getConstraint", "if (!insert) throw error(Code.OUTBOUND_TASK_CONFLICT)");
        // Classification is outside the first TransactionTemplate.execute boundary, so an aborted SQL transaction cannot be reused.
        assertThat(service.indexOf("catch (RuntimeException failure)")).isGreaterThan(service.indexOf("transaction(write, false, witness -> createDecision(command, caller, witness, true))"));
        assertThat(source()).doesNotContain("ON CONFLICT", "SAVEPOINT", "ROLLBACK TO");
    }

}
