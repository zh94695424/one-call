package com.onecall.core.ivr.internal.directauthorization;

import com.onecall.core.ivr.internal.inboundresolve.IvrInboundDecisionCodec;
import com.onecall.core.ivr.internal.inboundresolve.IvrInboundResolveException;
import com.onecall.core.ivr.internal.inboundresolve.IvrInboundResolveRepository.Witness;
import java.nio.file.*;
import java.sql.Connection;
import java.time.*;
import java.util.*;
import javax.sql.DataSource;
import org.jooq.DSLContext;
import org.jooq.Result;
import org.junit.jupiter.api.Test;
import org.springframework.jdbc.datasource.ConnectionHolder;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

class JooqIvrDirectAuthorizationRepositoryTests {
    private String source() throws Exception { return Files.readString(Path.of("src/main/java/com/onecall/core/ivr/internal/directauthorization/JooqIvrDirectAuthorizationRepository.java")); }
    private org.jooq.Record row(Map<String, Object> values) {
        return mock(org.jooq.Record.class, invocation -> invocation.getMethod().getName().equals("get") ? values.get(invocation.getArgument(0)) : RETURNS_DEFAULTS.answer(invocation));
    }
    @SuppressWarnings("unchecked")
    private Result<org.jooq.Record> rows(Map<String, Object> values) {
        return mock(Result.class, invocation -> switch (invocation.getMethod().getName()) {
            case "size" -> values == null ? 0 : 1;
            case "getFirst" -> row(values);
            case "stream" -> values == null ? java.util.stream.Stream.empty() : java.util.stream.Stream.of(row(values));
            default -> RETURNS_DEFAULTS.answer(invocation);
        });
    }
    private void exercise(String scenario) throws Exception {
        var source = mock(DataSource.class); var connection = mock(Connection.class); var sql = new ArrayList<String>();
        when(connection.getTransactionIsolation()).thenReturn(scenario.equals("isolation") ? Connection.TRANSACTION_SERIALIZABLE : Connection.TRANSACTION_READ_COMMITTED);
        when(connection.getAutoCommit()).thenReturn(scenario.equals("autocommit"));
        when(connection.isReadOnly()).thenReturn(scenario.equals("connection-readonly") || scenario.equals("readonly-write"));
        var serviceId = UUID.randomUUID(); var trace = UUID.randomUUID();
        var stored = new IvrInboundDecisionCodec.Stored(UUID.randomUUID(), "call", UUID.randomUUID(), "a".repeat(64), null, "DIRECT_AUTHORIZED",
                "{\"authorizedRecordingSeconds\":30,\"authorizationExpiresAt\":\"2026-12-30T00:00:20Z\"}", "cipher", "b".repeat(64), 1, UUID.randomUUID(), Instant.parse("2026-12-30T00:00:00Z"));
        var values = new HashMap<String, Object>();
        values.putAll(Map.of("id", stored.id(), "call_id", "call", "session_id", stored.sessionId(), "source_event_domain", "IVR_DIRECT_AUTH", "source_event_id", "event", "request_fingerprint", stored.fingerprint(), "reason_code", stored.reason(), "response_snapshot", stored.snapshot()));
        values.putAll(Map.of("response_payload_ciphertext", "cipher", "response_sha256", stored.sha256(), "key_version", 1, "reservation_id", stored.reservationId(), "decided_at", stored.decidedAt().atOffset(ZoneOffset.UTC)));
        if (scenario.equals("domain")) values.put("source_event_domain", "IVR_CONFIRM");
        if (scenario.startsWith("event:")) values.put("source_event_id", scenario.substring(6));
        var dsl = mock(DSLContext.class, invocation -> {
            String query = invocation.getArgument(0); sql.add(query);
            if (query.startsWith("SELECT session_user")) return row(Map.of("login", scenario.equals("login") ? "other" : "login", "role", scenario.equals("wrong-role") ? "activation_consent_role" : "ivr_role", "pid", scenario.equals("pid") ? 3 : 1, "transaction_id", scenario.equals("txid") ? 3L : 2L));
            if (query.contains("FROM ivr.ivr_decision")) {
                if (scenario.equals("multiple")) return mock(Result.class, answer -> answer.getMethod().getName().equals("size") ? 2 : RETURNS_DEFAULTS.answer(answer));
                return rows(scenario.equals("absent") ? null : values);
            }
            if (query.contains("AS present")) {
                assertThat(invocation.getArgument(1, Object.class)).isEqualTo("a".repeat(64)); assertThat(invocation.getArgument(2, Object.class)).isEqualTo("call");
                return row(Map.of("present", scenario.equals("task")));
            }
            if (query.contains("organization_access.organization") || query.contains("customer_iam.customer_account"))
                return rows(scenario.equals("owner-absent") ? null : Map.of("id", UUID.randomUUID(), "status", scenario.equals("owner-disabled") ? "DISABLED" : "ACTIVE"));
            if (query.startsWith("INSERT")) {
                if (scenario.equals("insert-failure")) throw new org.jooq.exception.DataAccessException("private-insert");
                assertThat(query).contains("'DIRECT_AUTHORIZATION','IVR_DIRECT_AUTH'");
                assertThat(invocation.getArgument(1, Object.class)).isEqualTo(stored.id()); assertThat(invocation.getArgument(4, Object.class)).isEqualTo("event");
                assertThat(invocation.getArgument(6, Object.class)).isNull(); return scenario.equals("insert-count") ? 0 : 1;
            }
            if (query.contains("outbox_append")) {
                if (scenario.equals("outbox-failure")) throw new org.jooq.exception.DataAccessException("private-sql");
                Object[] arguments = invocation.getArguments();
                var json = tools.jackson.databind.json.JsonMapper.builder().build().readTree((String) arguments[3]);
                assertThat(json.size()).isEqualTo(7); assertThat(json.has("purpose")).isFalse(); assertThat(json.has("taskId")).isFalse();
                assertThat(json.propertyNames()).containsExactlyInAnyOrder("decisionId", "callId", "action", "reasonCode", "reservationId", "authorizedRecordingSeconds", "authorizationExpiresAt");
                assertThat(json.get("action").isNull()).isTrue(); assertThat(json.get("decisionId").asString()).isEqualTo(stored.id().toString());
                assertThat(arguments[1]).isEqualTo("ivr_decision:" + stored.id()); assertThat(arguments[2]).isEqualTo(stored.id());
                assertThat(arguments[4]).isEqualTo(com.onecall.core.ivr.internal.customeroutboundtask.OutboundCallTaskSemantics.sha256((String) arguments[3]));
                return row(Map.of());
            }
            if (query.contains("audit.append_fact")) {
                if (scenario.equals("audit-failure")) throw new org.jooq.exception.DataAccessException("private-audit");
                assertThat(invocation.getArgument(2, Object.class)).isEqualTo(serviceId); assertThat(invocation.getArgument(3, Object.class)).isEqualTo(stored.id());
                assertThat(invocation.getArgument(5, Object.class)).isEqualTo(stored.snapshot()); assertThat(invocation.getArgument(6, Object.class)).isEqualTo(trace.toString());
                assertThat(invocation.getArgument(7, Object.class)).isEqualTo(trace.toString()); return row(Map.of());
            }
            throw new AssertionError(query);
        });
        var holder = new ConnectionHolder(connection); if (scenario.equals("rollback-only")) holder.setRollbackOnly();
        TransactionSynchronizationManager.bindResource(source, holder);
        TransactionSynchronizationManager.setActualTransactionActive(!scenario.equals("inactive"));
        TransactionSynchronizationManager.setCurrentTransactionReadOnly(scenario.equals("readonly-write"));
        try {
            var repository = new JooqIvrDirectAuthorizationRepository(source, dsl); var witness = new Witness("login", 1, 2);
            if (List.of("wrong-role", "login", "pid", "txid", "autocommit", "isolation", "connection-readonly", "rollback-only", "inactive").contains(scenario)) {
                assertThatThrownBy(() -> repository.decision("call", witness)).isInstanceOf(IvrInboundResolveException.class); return;
            }
            if (scenario.equals("read")) { var result = repository.decision("call", witness).orElseThrow(); assertThat(result.stored()).isEqualTo(stored); assertThat(result.sourceEventId()).isEqualTo("event"); }
            else if (scenario.equals("absent")) assertThat(repository.decision("call", witness)).isEmpty();
            else if (scenario.equals("domain") || scenario.equals("multiple") || scenario.startsWith("event:")) assertThatThrownBy(() -> repository.decision("call", witness)).isInstanceOf(IvrInboundResolveException.class);
            else if (scenario.equals("task") || scenario.equals("no-task")) assertThat(repository.hasTask("a".repeat(64), "call", witness)).isEqualTo(scenario.equals("task"));
            else if (scenario.startsWith("owner-")) {
                var subject = new com.onecall.core.subject_number.ivrinbound.IvrSubjectIdentity.Identity(com.onecall.core.subject_number.ivrinbound.IvrSubjectIdentity.Status.ACTIVE, UUID.randomUUID(), UUID.randomUUID(), UUID.randomUUID(), UUID.randomUUID());
                assertThat(repository.ownerDenial(subject, witness)).isEqualTo(scenario.equals("owner-active") ? null : "ORGANIZATION_INACTIVE");
                assertThat(repository.ownerDenial(null, witness)).isNull();
            } else if (scenario.endsWith("failure")) {
                assertThatThrownBy(() -> repository.freeze(stored, "event", serviceId, trace, witness)).isInstanceOf(org.jooq.exception.DataAccessException.class);
                if (!scenario.equals("audit-failure")) assertThat(sql).noneMatch(query -> query.contains("audit.append_fact"));
                if (scenario.equals("insert-failure")) assertThat(sql).noneMatch(query -> query.contains("outbox_append"));
            } else if (scenario.equals("insert-count") || scenario.equals("readonly-write")) assertThatThrownBy(() -> repository.freeze(stored, "event", serviceId, trace, witness)).isInstanceOf(IvrInboundResolveException.class);
            else repository.freeze(stored, "event", serviceId, trace, witness);
            assertThat(sql).noneMatch(query -> query.contains("idempotency_") || query.contains("UPDATE ivr.outbound_call_task"));
        } finally { TransactionSynchronizationManager.unbindResource(source); TransactionSynchronizationManager.clear(); }
    }
    @Test void readsOnlyTheDirectPurposeAndOriginalSourceIdentity() throws Exception {
        exercise("read"); assertThat(source()).contains("purpose='DIRECT_AUTHORIZATION'", "IVR_DIRECT_AUTH", "source_event_id", "rows.size() > 1");
        for (String scenario : List.of("absent", "multiple", "domain", "event:", "event: ", "event:\0", "event:" + "a".repeat(129))) exercise(scenario);
    }
    @Test void provesNoTaskWithoutClaimCleanupOrFallback() throws Exception {
        exercise("task"); assertThat(source()).contains("status IN ('PENDING','CLAIMED')", "claimed_call_id=?").doesNotContain("UPDATE ivr.outbound_call_task", "FOR UPDATE");
        exercise("no-task");
    }
    @Test void readsCurrentOwnerFactsUnderExistingAdvisories() throws Exception {
        assertThat(source()).contains("SELECT id,status FROM organization_access.organization", "SELECT id,status FROM customer_iam.customer_account").doesNotContain("organization_membership", "FOR SHARE");
        for (String scenario : List.of("owner-active", "owner-disabled", "owner-absent")) exercise(scenario);
    }
    @Test void freezesExactDecisionAndSevenFieldOutboxAtomically() throws Exception {
        exercise("freeze"); assertThat(source()).contains("IVR_DIRECT_AUTHORIZATION_DECIDED", "ivr_decision:", "audit.append_fact").doesNotContain("idempotency_begin", "idempotency_complete");
    }
    @Test void rejectsWrongConnectionRoleWitnessAndTransaction() throws Exception {
        exercise("wrong-role");
        var repository = new JooqIvrDirectAuthorizationRepository(mock(DataSource.class), mock(DSLContext.class));
        assertThatThrownBy(() -> repository.decision("call", new Witness("login", 1, 2))).isInstanceOf(IvrInboundResolveException.class);
        for (String scenario : List.of("login", "pid", "txid", "autocommit", "isolation", "connection-readonly", "rollback-only", "inactive", "readonly-write")) exercise(scenario);
    }
    @Test void propagatesTechnicalFailureWithoutPartialCompletion() throws Exception {
        for (String scenario : List.of("insert-failure", "outbox-failure", "audit-failure", "insert-count")) exercise(scenario);
    }
}
