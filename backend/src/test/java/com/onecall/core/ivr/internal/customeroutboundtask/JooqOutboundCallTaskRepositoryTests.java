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
        assertThat(JooqOutboundCallTaskRepository.TASK_COLUMNS.split(",")).hasSize(25);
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

    @Test void conditionsCancellationOnScopeRevisionDeadlineAndNullPair() {
        var statements = new ArrayList<MockExecuteContext>();
        var connection = new MockConnection(context -> {
            statements.add(context);
            return new MockResult[] {new MockResult(0, DSL.using(SQLDialect.POSTGRES).newResult(DSL.field("id", UUID.class)))};
        });
        var repository = new JooqOutboundCallTaskRepository(mock(javax.sql.DataSource.class), DSL.using(connection, SQLDialect.POSTGRES), "fixture");
        UUID account = UUID.randomUUID(), subject = UUID.randomUUID();
        var task = new OutboundCallTaskRepository.Task(UUID.randomUUID(), "legacy-task-id", UUID.randomUUID(), subject, account, null, account,
                "a".repeat(64), "123*56", "EVIDENCE_CALL", "PENDING", null, 30, java.time.Instant.EPOCH.plusSeconds(30), "create-key", "b".repeat(64), java.time.Instant.EPOCH, 7, null);
        for (UUID organization : java.util.Arrays.asList(null, UUID.randomUUID())) {
            var caller = new com.onecall.core.ivr.customeroutboundtask.CustomerOutboundCallTaskService.Caller(account, "WEB", organization == null ? "PERSONAL" : "ORGANIZATION", organization);
            assertThat(repository.cancelPending(task, caller, "cancel-key", "c".repeat(64))).isEmpty();
            var statement = statements.getLast();
            assertThat(statement.sql()).contains("WITH decision AS MATERIALIZED (SELECT clock_timestamp() AS at)", "status='CANCELLED',reason_code='TASK_CANCELLED'",
                    "terminal_at=decision.at,updated_at=decision.at,revision=task.revision+1", "task.id=? AND task.task_id=? AND task.created_by_account_id=?",
                    "task.caller_number_hmac=? AND task.subject_id=?", "task.status='PENDING' AND task.expires_at>decision.at AND task.revision=?",
                    "task.cancel_idempotency_key IS NULL AND task.cancel_request_fingerprint IS NULL");
            assertThat(statement.sql()).contains(organization == null ? "task.owner_account_id=? AND task.owner_organization_id IS NULL" : "task.owner_account_id IS NULL AND task.owner_organization_id=?");
            assertThat(statement.bindings()).containsExactly("cancel-key", "c".repeat(64), task.id(), task.taskId(), account, organization == null ? account : organization, task.hmac(), subject, 7L);
            assertThat(repository.expirePending(task, caller)).isEmpty();
            assertThat(statements.getLast().sql()).contains("task.expires_at<=decision.at", "task.revision=?").doesNotContain("cancel_idempotency_key=?");
        }
        var dsl = mock(DSLContext.class);
        var cancelled = new OutboundCallTaskRepository.Task(task.id(), task.taskId(), task.bindingId(), subject, account, null, account, task.hmac(), task.mask(), task.businessType(), "CANCELLED", "TASK_CANCELLED", 30,
                task.expiresAt(), task.key(), task.fingerprint(), task.createdAt(), 8, java.time.Instant.EPOCH, "cancel-key", "c".repeat(64));
        new JooqOutboundCallTaskRepository(mock(javax.sql.DataSource.class), dsl, "fixture").appendCancelled(cancelled);
        String payload = "{\"ownerAccountId\":\"" + account + "\",\"ownerOrganizationId\":null,\"reasonCode\":\"TASK_CANCELLED\",\"subjectId\":\"" + subject + "\",\"taskId\":\"legacy-task-id\",\"terminalAt\":\"1970-01-01T00:00:00Z\"}";
        verify(dsl).fetchSingle("SELECT platform.outbox_append('IVR_EVENT',?,'OUTBOUND_CALL_TASK',?,?,?::jsonb,NULL,?)", "outbound_task:legacy-task-id:cancelled", task.id(), "TASK_CANCELLED", payload, OutboundCallTaskSemantics.sha256(payload));
    }
    @Test void mapsCancelUniqueRaceWithoutContinuingAbortedTransaction() {
        var repository = mock(OutboundCallTaskRepository.class);
        var manager = mock(org.springframework.transaction.PlatformTransactionManager.class);
        var status = new org.springframework.transaction.support.SimpleTransactionStatus();
        when(manager.getTransaction(any())).thenReturn(status);
        UUID account = UUID.randomUUID(), subject = UUID.randomUUID(), binding = UUID.randomUUID();
        var caller = new com.onecall.core.ivr.customeroutboundtask.CustomerOutboundCallTaskService.Caller(account, "WEB", "PERSONAL", null);
        var task = new OutboundCallTaskRepository.Task(UUID.randomUUID(), "legacy-task-id", binding, subject, account, null, account, "a".repeat(64), "123*56", "EVIDENCE_CALL", "PENDING", null, 30, java.time.Instant.EPOCH.plusSeconds(30), "create", "b".repeat(64), java.time.Instant.EPOCH);
        var activation = mock(com.onecall.core.activation_consent.outboundtasklock.OutboundTaskActivationLock.class);
        var display = mock(com.onecall.core.subject_number.outboundtaskdisplay.OutboundTaskBindingDisplay.class);
        when(repository.begin(false)).thenReturn(new OutboundCallTaskRepository.Witness("fixture", 1, 2));
        when(repository.discoverTask(task.taskId(), caller)).thenReturn(java.util.Optional.of(task));
        when(repository.lockTask(task, caller)).thenReturn(java.util.Optional.of(task));
        when(repository.readSubject(subject)).thenReturn(java.util.Optional.of(new OutboundCallTaskRepository.Subject(subject, account, null)));
        when(repository.readBinding(binding)).thenReturn(java.util.Optional.of(new OutboundCallTaskRepository.Binding(binding, subject, task.hmac(), "ACTIVE", true)));
        when(repository.databaseTime()).thenReturn(java.time.Instant.EPOCH);
        when(display.read(eq(binding), eq(subject), eq(account), isNull(), any())).thenReturn(java.util.Optional.of(new com.onecall.core.subject_number.outboundtaskdisplay.OutboundTaskBindingDisplay.Display(binding, subject, "123***45")));
        var unique = new CustomerOutboundCallTaskServiceTests.CreateUniqueFailure("uq_outbound_task_cancel_idempotency", () -> {
            verify(manager).rollback(status); verify(repository).restore(any());
        });
        when(repository.cancelPending(eq(task), eq(caller), anyString(), anyString())).thenThrow(new IllegalStateException(unique));
        var template = new org.springframework.transaction.support.TransactionTemplate(manager);
        var cipher = mock(OutboundTaskPhoneCipher.class);
        var service = new DefaultCustomerOutboundCallTaskService(template, template, repository, display, activation, cipher, new OutboundTaskDisplaySettings("400***12"));
        assertThatThrownBy(() -> service.cancel(new com.onecall.core.ivr.customeroutboundtask.CustomerOutboundCallTaskService.CancelCommand(task.taskId(), null, "cancel"), caller)).hasMessage("OUTBOUND_TASK_CONFLICT");
        verify(repository, times(1)).begin(false); verify(repository, times(1)).findCancelIdentity(caller, "cancel");
        verify(repository, never()).appendCancelled(any()); verify(manager, never()).commit(any()); verifyNoInteractions(cipher, activation);
    }
}
