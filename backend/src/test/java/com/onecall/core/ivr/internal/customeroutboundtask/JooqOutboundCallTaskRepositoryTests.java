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
        assertThat(source).contains("clock_timestamp()", "decision.at+interval '30 seconds'", "'PENDING',NULL,30", "UUID.randomUUID()", "identity.toString()", "RETURNING ", "platform.outbox_append('IVR_EVENT',?,'OUTBOUND_CALL_TASK',?,?,?::jsonb,NULL,?)").doesNotContain("Instant.now(", "SELECT now()", "UPDATE ivr.outbound_call_task", "DELETE FROM");
        assertThat(JooqOutboundCallTaskRepository.TASK_COLUMNS.split(",")).hasSize(23);
    }
    private static String source() throws Exception { return Files.readString(Path.of("src/main/java/com/onecall/core/ivr/internal/customeroutboundtask/JooqOutboundCallTaskRepository.java")); }
}
