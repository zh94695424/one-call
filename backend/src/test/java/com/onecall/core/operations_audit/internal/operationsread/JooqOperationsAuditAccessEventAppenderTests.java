package com.onecall.core.operations_audit.internal.operationsread;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

import com.onecall.core.operations_iam.subjectread.OperationsAuditAccessEventPort.AccessEvent;
import com.onecall.core.operations_iam.subjectread.OperationsSubjectReadService.Code;
import com.onecall.core.operations_iam.subjectread.OperationsSubjectReadService.Failure;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.SQLException;
import java.time.Instant;
import java.time.OffsetDateTime;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicReference;
import javax.sql.DataSource;
import org.jooq.DSLContext;
import org.jooq.Record;
import org.jooq.exception.DataAccessException;
import org.junit.jupiter.api.Test;
import org.springframework.jdbc.datasource.DataSourceTransactionManager;
import org.springframework.transaction.TransactionDefinition;
import org.springframework.transaction.support.TransactionTemplate;

class JooqOperationsAuditAccessEventAppenderTests {
    private static final UUID TRACE = UUID.fromString("00000000-0000-0000-0000-000000000001");
    private static final UUID ACTOR = UUID.fromString("00000000-0000-0000-0000-000000000002");
    private static final Instant TIME = Instant.parse("2026-11-30T00:00:00.123456789Z");
    private static AccessEvent event() { return new AccessEvent(TRACE, TIME, "AUDIT_READ", "EMPLOYEE", ACTOR, null); }
    private static void unavailable(Runnable action) {
        assertThatThrownBy(action::run).isInstanceOfSatisfying(Failure.class,
                failure -> assertThat(failure.code()).isEqualTo(Code.SERVICE_UNAVAILABLE));
    }
    private static final class Graph {
        final DataSource source = mock(DataSource.class);
        final Connection connection = mock(Connection.class);
        final DSLContext dsl = mock(DSLContext.class);
        final TransactionTemplate transaction = new TransactionTemplate(new DataSourceTransactionManager(source));
        final AtomicReference<String> role = new AtomicReference<>("pa36_operations");
        final UUID identifier = UUID.randomUUID();
        final JooqOperationsAuditAccessEventAppender appender;
        Graph() throws Exception {
            when(source.getConnection()).thenReturn(connection);
            var autoCommit = new AtomicBoolean(true);
            when(connection.getAutoCommit()).thenAnswer(call -> autoCommit.get());
            doAnswer(call -> { autoCommit.set(call.getArgument(0)); return null; }).when(connection).setAutoCommit(anyBoolean());
            when(connection.getTransactionIsolation()).thenReturn(Connection.TRANSACTION_READ_COMMITTED);
            transaction.setPropagationBehavior(TransactionDefinition.PROPAGATION_REQUIRES_NEW);
            transaction.setIsolationLevel(TransactionDefinition.ISOLATION_READ_COMMITTED);
            transaction.setTimeout(5);
            when(dsl.execute(anyString())).thenAnswer(call -> {
                String sql = call.getArgument(0);
                if (sql.equals("SET LOCAL ROLE operations_iam_role")) role.set("operations_iam_role");
                if (sql.equals("SET LOCAL ROLE NONE")) role.set("pa36_operations");
                return 0;
            });
            when(dsl.fetchSingle(anyString())).thenAnswer(call -> {
                String sql = call.getArgument(0);
                if (sql.contains("current_setting('statement_timeout')"))
                    return row(Map.of("statement", "2s", "lock", "250ms", "idle", "5s"));
                return row(Map.of("login", "pa36_operations", "role", role.get(), "backend", 21,
                        "transaction", 46L, "readonly", "off"));
            });
            when(dsl.fetchSingle(startsWith("SELECT audit.append_access_event"), any(Object[].class)))
                    .thenAnswer(call -> row(Map.of("id", identifier)));
            appender = new JooqOperationsAuditAccessEventAppender(transaction, source, dsl);
        }
        private Record row(Map<String, Object> values) {
            var result = mock(Record.class);
            when(result.get(anyString(), any(Class.class))).thenAnswer(call -> values.get(call.getArgument(0)));
            return result;
        }
    }
    @Test void canonicalFingerprintPinsExactUtf8BytesAndNoTrailingNewline() {
        String expected = "onecall:operations-audit-access-event:v1\naction=AUDIT_READ\nactor_type=EMPLOYEE\n"
                + "actor_id=00000000-0000-0000-0000-000000000002\nobject_type=AUDIT\nreason=-\n"
                + "occurred_at=2026-11-30T00:00:00.123456Z\ntrace=00000000-0000-0000-0000-000000000001";
        assertThat(JooqOperationsAuditAccessEventAppender.canonical(event()).getBytes(StandardCharsets.UTF_8))
                .isEqualTo(expected.getBytes(StandardCharsets.UTF_8));
        assertThat(JooqOperationsAuditAccessEventAppender.fingerprint(event()))
                .isEqualTo("57456756fad6d996f633ded61a3a651687c550382a2002a010c7c49b5302fd15");
    }
    @Test void nullActorAndReasonHaveUnambiguousCanonicalSentinels() {
        var denial = new AccessEvent(TRACE, TIME, "AUDIT_READ_DENIED", "SERVICE", null, "UNAUTHENTICATED");
        assertThat(JooqOperationsAuditAccessEventAppender.canonical(denial))
                .contains("actor_id=-\n", "reason=UNAUTHENTICATED\n").doesNotEndWith("\n");
        assertThat(event().toString()).isEqualTo("AccessEvent[REDACTED]");
        for (String[] expected : new String[][] {
                {"UNAUTHENTICATED", "33ac48024e4be3868592644955921bd05120d154bea99b9872b34c16dd305f36"},
                {"FORBIDDEN", "60b2581af5c6a557ef6838f036eb3bd774241e06ec6f21e1cae5581c9771dbb9"},
                {"VALIDATION_FAILED", "9ecc6757fa6e3994e731b9014f40fa5d06b6336951e08538c4a979f788870dfe"},
                {"CURSOR_INVALID", "824ac60de8fe1e48b7618f680814274437584689ab01f8a0da392244dad449b4"},
                {"CURSOR_FILTER_MISMATCH", "81c42d9f4edd72a5c0ecd5ad2df7689f338e976bb27f3f1baffbda51fe0f3fcd"} }) {
            boolean unauthenticated = expected[0].equals("UNAUTHENTICATED");
            var classified = new AccessEvent(TRACE, TIME, "AUDIT_READ_DENIED", unauthenticated ? "SERVICE" : "EMPLOYEE", unauthenticated ? null : ACTOR, expected[0]);
            String bytes = "onecall:operations-audit-access-event:v1\naction=AUDIT_READ_DENIED\nactor_type="
                    + (unauthenticated ? "SERVICE" : "EMPLOYEE") + "\nactor_id=" + (unauthenticated ? "-" : ACTOR)
                    + "\nobject_type=AUDIT\nreason=" + expected[0] + "\noccurred_at=2026-11-30T00:00:00.123456Z\ntrace=" + TRACE;
            assertThat(JooqOperationsAuditAccessEventAppender.canonical(classified).getBytes(StandardCharsets.UTF_8)).isEqualTo(bytes.getBytes(StandardCharsets.UTF_8));
            assertThat(JooqOperationsAuditAccessEventAppender.fingerprint(classified)).isEqualTo(expected[1]);
        }

    }
    @Test void microsecondTruncationMatchesBoundTimestampAndFingerprint() throws Exception {
        var graph = new Graph();
        assertThat(graph.appender.append(event())).isEqualTo(graph.identifier);
        var arguments = org.mockito.ArgumentCaptor.forClass(Object[].class);
        verify(graph.dsl).fetchSingle(startsWith("SELECT audit.append_access_event"), arguments.capture());
        assertThat(arguments.getValue()[1]).isEqualTo(OffsetDateTime.parse("2026-11-30T00:00:00.123456Z"));
        assertThat(arguments.getValue()[6]).isEqualTo(JooqOperationsAuditAccessEventAppender.fingerprint(event()));
        assertThat(JooqOperationsAuditAccessEventAppender.fingerprint(event())).isEqualTo(
                JooqOperationsAuditAccessEventAppender.fingerprint(new AccessEvent(TRACE, TIME.truncatedTo(java.time.temporal.ChronoUnit.MICROS), "AUDIT_READ", "EMPLOYEE", ACTOR, null)));
    }
    @Test void replayReturnsSameIdentifierAndRestoresLogin() throws Exception {
        var graph = new Graph();
        assertThat(graph.appender.append(event())).isEqualTo(graph.appender.append(event()));
        assertThat(graph.role.get()).isEqualTo("pa36_operations");
        verify(graph.connection, times(2)).commit();
    }
    @Test void conflictMapsToSanitizedFailureAndStableLogMarker() throws Exception {
        loggedFailure("AUDIT_ACCESS_EVENT_CONFLICT PRIVATE", "CONFLICT");
    }
    @Test void invalidArgumentMapsToSanitizedFailureAndStableLogMarker() throws Exception {
        loggedFailure("AUDIT_ACCESS_ARGUMENT_INVALID PRIVATE", "ARGUMENT_INVALID");
    }
    private void loggedFailure(String message, String classification) throws Exception {
        var graph = new Graph();
        when(graph.dsl.fetchSingle(startsWith("SELECT audit.append_access_event"), any(Object[].class)))
                .thenThrow(new DataAccessException("PRIVATE", new SQLException(message, "P0001")));
        var logger = (ch.qos.logback.classic.Logger) org.slf4j.LoggerFactory.getLogger(JooqOperationsAuditAccessEventAppender.class);
        var capture = new ch.qos.logback.core.read.ListAppender<ch.qos.logback.classic.spi.ILoggingEvent>();
        capture.start(); logger.addAppender(capture);
        try {
            unavailable(() -> graph.appender.append(event()));
            assertThat(capture.list).hasSize(1);
            assertThat(capture.list.getFirst().getFormattedMessage()).isEqualTo("OPERATIONS_AUDIT_ACCESS_APPEND_FAILED " + classification);
            assertThat(capture.list.getFirst().getThrowableProxy()).isNull();
            verify(graph.connection).rollback();
            assertThat(graph.role.get()).isEqualTo("pa36_operations");
        } finally { logger.detachAppender(capture); capture.stop(); }
    }
    @Test void templateRejectsEveryUnsafeSetting() throws Exception {
        var graph = new Graph();
        graph.transaction.setReadOnly(true);
        assertThatThrownBy(() -> new JooqOperationsAuditAccessEventAppender(graph.transaction, graph.source, graph.dsl)).isInstanceOf(IllegalStateException.class);
        graph.transaction.setReadOnly(false); graph.transaction.setTimeout(4);
        assertThatThrownBy(() -> new JooqOperationsAuditAccessEventAppender(graph.transaction, graph.source, graph.dsl)).isInstanceOf(IllegalStateException.class);
        graph.transaction.setTimeout(5); graph.transaction.setIsolationLevel(TransactionDefinition.ISOLATION_REPEATABLE_READ);
        assertThatThrownBy(() -> new JooqOperationsAuditAccessEventAppender(graph.transaction, graph.source, graph.dsl)).isInstanceOf(IllegalStateException.class);
        graph.transaction.setIsolationLevel(TransactionDefinition.ISOLATION_READ_COMMITTED); graph.transaction.setPropagationBehavior(TransactionDefinition.PROPAGATION_REQUIRED);
        assertThatThrownBy(() -> new JooqOperationsAuditAccessEventAppender(graph.transaction, graph.source, graph.dsl)).isInstanceOf(IllegalStateException.class);
    }
    @Test void roleWitnessRejectsWrongLoginWithoutCallingFunction() throws Exception {
        var graph = new Graph();
        when(graph.dsl.fetchSingle(contains("session_user AS login"))).thenAnswer(call -> graph.row(Map.of("login", "owner")));
        unavailable(() -> graph.appender.append(event()));
        verify(graph.dsl, never()).fetchSingle(startsWith("SELECT audit.append_access_event"), any(Object[].class));
    }
    @Test void roleWitnessRejectsBackendAndTransactionDrift() throws Exception {
        for (String changed : java.util.List.of("backend", "transaction", "readonly", "role")) {
            var graph = new Graph();
            var witness = graph.row(Map.of("login", "pa36_operations", "role", "pa36_operations", "backend", 21, "transaction", 46L, "readonly", "off"));
            var values = new java.util.HashMap<String, Object>(Map.of("login", "pa36_operations", "role", "pa36_operations", "backend", 21, "transaction", 46L, "readonly", "off"));
            values.put(changed, switch (changed) { case "backend" -> 22; case "transaction" -> 47L; default -> "PRIVATE"; });
            var changedRow = graph.row(values);
            when(graph.dsl.fetchSingle(contains("session_user AS login"))).thenReturn(witness, changedRow);
            unavailable(() -> graph.appender.append(event()));
            verify(graph.dsl, never()).fetchSingle(startsWith("SELECT audit.append_access_event"), any(Object[].class));
        }
    }
    @Test void nullResultAndCommitFailureNeverReturnFalseSuccess() throws Exception {
        var empty = new Graph();
        when(empty.dsl.fetchSingle(startsWith("SELECT audit.append_access_event"), any(Object[].class))).thenAnswer(call -> empty.row(Map.of()));
        unavailable(() -> empty.appender.append(event()));
        var graph = new Graph();
        doThrow(new SQLException("PRIVATE")).when(graph.connection).commit();
        var failing = graph;
        unavailable(() -> failing.appender.append(event()));
    }
    @Test void timeoutSettingsMustBeObservedBeforeRoleElevation() throws Exception {
        var graph = new Graph();
        when(graph.dsl.fetchSingle(contains("current_setting('statement_timeout')"))).thenAnswer(call -> graph.row(Map.of("statement", "0", "lock", "250ms", "idle", "5s")));
        unavailable(() -> graph.appender.append(event()));
        verify(graph.dsl, never()).execute("SET LOCAL ROLE operations_iam_role");
    }
}
