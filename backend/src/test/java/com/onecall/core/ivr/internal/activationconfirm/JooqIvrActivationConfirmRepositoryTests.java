package com.onecall.core.ivr.internal.activationconfirm;

import java.nio.file.*;
import java.util.*;
import org.junit.jupiter.api.Test;
import static org.mockito.Mockito.*;
import static org.assertj.core.api.Assertions.*;

class JooqIvrActivationConfirmRepositoryTests {
    private String source() throws Exception { return Files.readString(Path.of("src/main/java/com/onecall/core/ivr/internal/activationconfirm/JooqIvrActivationConfirmRepository.java")); }
    private String service() throws Exception { return Files.readString(Path.of("src/main/java/com/onecall/core/ivr/internal/activationconfirm/DefaultIvrActivationConfirmService.java")); }
    private org.jooq.Record row(Map<String, Object> values) {
        return mock(org.jooq.Record.class, invocation -> invocation.getMethod().getName().equals("get")
                ? values.get(invocation.getArgument(0)) : RETURNS_DEFAULTS.answer(invocation));
    }
    @SuppressWarnings("unchecked")
    private org.jooq.Result<org.jooq.Record> rows(Map<String, Object> values) {
        return mock(org.jooq.Result.class, invocation -> switch (invocation.getMethod().getName()) {
            case "size" -> values == null ? 0 : 1;
            case "isEmpty" -> values == null;
            case "getFirst" -> row(values);
            case "stream" -> values == null ? java.util.stream.Stream.empty() : java.util.stream.Stream.of(row(values));
            default -> RETURNS_DEFAULTS.answer(invocation);
        });
    }
    private void executesRepository(String scenario) throws Exception {
        var source = mock(javax.sql.DataSource.class); var connection = mock(java.sql.Connection.class);
        var holder = new org.springframework.jdbc.datasource.ConnectionHolder(connection);
        var savepoint = mock(java.sql.Savepoint.class);
        when(connection.getTransactionIsolation()).thenReturn(java.sql.Connection.TRANSACTION_READ_COMMITTED);
        when(connection.setSavepoint()).thenReturn(savepoint);
        UUID binding = UUID.randomUUID(), session = UUID.randomUUID(), subject = UUID.randomUUID(), decision = UUID.randomUUID();
        var at = java.time.OffsetDateTime.parse("2026-01-01T00:00:00Z");
        String snapshot = "{\"task\":null,\"authorizedRecordingSeconds\":null,\"authorizationExpiresAt\":null}";
        var stored = new com.onecall.core.ivr.internal.inboundresolve.IvrInboundDecisionCodec.Stored(decision, "call", session, "a".repeat(64),
                "GUIDE_PURCHASE", "NO_AVAILABLE_ENTITLEMENT", snapshot, "cipher", "b".repeat(64), 1, null, at.toInstant());
        var values = new HashMap<String, Object>();
        values.putAll(Map.of("id", decision, "call_id", "call", "session_id", session, "purpose", scenario.equals("bad-purpose") ? "INBOUND_RESOLVE" : "ACTIVATION_NEXT_ACTION",
                "source_event_domain", "IVR_CONFIRM", "source_event_id", "event", "request_fingerprint", stored.fingerprint(),
                "action", stored.action(), "reason_code", stored.reason(), "response_snapshot", snapshot));
        values.putAll(Map.of("response_payload_ciphertext", "cipher", "response_sha256", stored.sha256(), "key_version", 1, "decided_at", at));
        var sql = new ArrayList<String>(); var arguments = new ArrayList<List<Object>>();
        var witnesses = new java.util.concurrent.atomic.AtomicInteger();
        var dsl = mock(org.jooq.DSLContext.class, invocation -> {
            String query = invocation.getArgument(0); sql.add(query);
            arguments.add(Arrays.asList(invocation.getArguments()).subList(1, invocation.getArguments().length));
            if (query.startsWith("SELECT session_user")) {
                witnesses.incrementAndGet();
                return row(Map.of("login", "login", "role", scenario.equals("role") ? "activation_consent_role" : "ivr_role", "pid", 1, "transaction_id", 1L));
            }
            if (query.contains("AS risk_open")) {
                if (scenario.equals("sql")) throw new org.jooq.exception.DataAccessException("private-sql");
                return rows(scenario.equals("missing-risk") ? null : scenario.equals("null-risk") ? Map.of() : Map.of("risk_open", scenario.equals("open")));
            }
            if (query.contains("idempotency_begin")) {
                if (scenario.equals("incomplete")) throw new org.jooq.exception.DataAccessException("private-idempotency",
                        new org.postgresql.util.PSQLException(new org.postgresql.util.ServerErrorMessage("SERROR\0CP0001\0MIDEMPOTENCY_INCOMPLETE\0\0")));
                if (scenario.equals("conflict")) return row(Map.of("outcome", "CONFLICT"));
                return row(Map.of("record_id", decision, "revision", 2L, "outcome", "NEW"));
            }
            if (query.contains("idempotency_complete")) return row(Map.of("completed", scenario.equals("bad-complete") ? "UNKNOWN" : "COMPLETED"));
            if (query.startsWith("UPDATE ivr.inbound_session")) return scenario.equals("bad-update") ? 0 : 1;
            if (query.startsWith("INSERT INTO ivr.ivr_decision")) return 1;
            if (query.contains("FROM ivr.ivr_decision")) return rows(scenario.equals("absent") ? null : values);
            if (query.contains("FROM ivr.inbound_session")) return row(Map.of("confirmed_subject_id", subject, "confirmed_at", at, "revision", 2L));
            if (query.contains("outbox_append") || query.contains("audit.append_fact")) return row(Map.of());
            throw new AssertionError(query);
        });
        org.springframework.transaction.support.TransactionSynchronizationManager.bindResource(source, holder);
        org.springframework.transaction.support.TransactionSynchronizationManager.setActualTransactionActive(true);
        try {
            var repository = new JooqIvrActivationConfirmRepository(source, dsl);
            var witness = new com.onecall.core.ivr.internal.inboundresolve.IvrInboundResolveRepository.Witness("login", 1, 1);
            if (Set.of("open", "clear", "role", "sql", "missing-risk", "null-risk").contains(scenario)) {
                if (Set.of("open", "clear").contains(scenario)) {
                    assertThat(repository.hasOpenCurrentBindingRisk(binding, witness)).isEqualTo(scenario.equals("open"));
                    assertThat(witnesses.get()).isEqualTo(2);
                    assertThat(arguments.get(1)).containsExactly(binding);
                } else {
                    assertThatThrownBy(() -> repository.hasOpenCurrentBindingRisk(binding, witness)).hasMessage("SERVICE_UNAVAILABLE");
                    assertThat(holder.isRollbackOnly()).isTrue();
                }
            } else if (scenario.equals("incomplete")) {
                assertThatThrownBy(() -> repository.begin("event", stored.fingerprint())).isInstanceOfSatisfying(
                        com.onecall.core.ivr.internal.inboundresolve.IvrInboundResolveException.class,
                        failure -> assertThat(failure.code()).isEqualTo(com.onecall.core.ivr.internal.inboundresolve.IvrInboundResolveException.Code.SESSION_IDENTITY_MISMATCH));
                verify(connection).rollback(savepoint); verify(connection).releaseSavepoint(savepoint);
            } else if (scenario.equals("conflict")) {
                assertThatThrownBy(() -> repository.begin("event", stored.fingerprint())).isInstanceOfSatisfying(
                        com.onecall.core.ivr.internal.inboundresolve.IvrInboundResolveException.class,
                        failure -> assertThat(failure.code()).isEqualTo(com.onecall.core.ivr.internal.inboundresolve.IvrInboundResolveException.Code.SESSION_IDENTITY_MISMATCH));
                verify(connection).releaseSavepoint(savepoint); verify(connection, never()).rollback(savepoint);
            } else if (scenario.equals("begin")) {
                var receipt = repository.begin("event", stored.fingerprint()); assertThat(receipt.id()).isEqualTo(decision); assertThat(receipt.revision()).isEqualTo(2);
                assertThat(arguments.getFirst()).containsExactly("event", stored.fingerprint()); verify(connection).releaseSavepoint(savepoint);
            } else if (scenario.equals("bad-complete")) {
                assertThatThrownBy(() -> repository.complete(new IvrActivationConfirmRepository.Receipt(decision, 2, "NEW", null, null, null, null), stored))
                        .isInstanceOf(com.onecall.core.ivr.internal.inboundresolve.IvrInboundResolveException.class);
            } else if (scenario.equals("bad-update")) {
                assertThatThrownBy(() -> repository.confirm(session, subject, 2)).isInstanceOf(com.onecall.core.ivr.internal.inboundresolve.IvrInboundResolveException.class);
                assertThatThrownBy(() -> repository.guide(session, 2)).isInstanceOf(com.onecall.core.ivr.internal.inboundresolve.IvrInboundResolveException.class);
            } else if (Set.of("decision", "bad-purpose", "absent").contains(scenario)) {
                if (scenario.equals("bad-purpose")) assertThatThrownBy(() -> repository.decision("call")).isInstanceOf(com.onecall.core.ivr.internal.inboundresolve.IvrInboundResolveException.class);
                else if (scenario.equals("absent")) assertThat(repository.decision("call")).isEmpty();
                else { var observed = repository.decision("call").orElseThrow(); assertThat(observed.stored()).isEqualTo(stored); assertThat(observed.sourceEventId()).isEqualTo("event"); }
            } else {
                repository.confirm(session, subject, 2); repository.guide(session, 3);
                assertThat(arguments.get(0)).containsExactly(session, 2L, subject); assertThat(arguments.get(1)).containsExactly(session, 3L);
                var state = repository.sessionState(session); assertThat(state.confirmedSubjectId()).isEqualTo(subject); assertThat(state.confirmedAt()).isEqualTo(at.toInstant());
                repository.freeze(stored, "event", subject, binding);
                repository.complete(new IvrActivationConfirmRepository.Receipt(decision, 2, "NEW", null, null, null, null), stored);
                assertThat(sql).anyMatch(query -> query.contains("'ACTIVATION_NEXT_ACTION','IVR_CONFIRM'"));
                assertThat(sql).anyMatch(query -> query.contains("outbox_append('IVR_CONFIRM'"));
                assertThat(sql).anyMatch(query -> query.contains("audit.append_fact"));
                assertThat(arguments.getLast()).containsExactly(decision, 2, decision, snapshot, stored.sha256());
            }
        } finally {
            org.springframework.transaction.support.TransactionSynchronizationManager.unbindResource(source);
            org.springframework.transaction.support.TransactionSynchronizationManager.clear();
        }
    }
    @Test void usesOnlyPreparedOwnedSqlAndPublicFunctions() throws Exception {
        for (String scenario : List.of("open", "clear", "begin", "conflict")) executesRepository(scenario);
        assertThat(source()).contains("caller_number_binding_id=? AND state='OPEN'", "platform.idempotency_begin('IVR_CONFIRM',?,?)", "platform.idempotency_complete(?,?,'ACTIVATION_CONFIRMATION'")
                .doesNotContain("SELECT *", "INSERT INTO platform.", "UPDATE platform.", "INSERT INTO activation_consent", "UPDATE subject_number");
        var repository = new JooqIvrActivationConfirmRepository(new org.springframework.jdbc.datasource.DriverManagerDataSource(), org.jooq.impl.DSL.using(org.jooq.SQLDialect.POSTGRES));
        assertThatThrownBy(() -> repository.hasOpenCurrentBindingRisk(UUID.randomUUID(), new com.onecall.core.ivr.internal.inboundresolve.IvrInboundResolveRepository.Witness("login", 1, 1))).isInstanceOf(com.onecall.core.ivr.internal.inboundresolve.IvrInboundResolveException.class);
    }
    @Test void ordersAdvisoryParentOwnerAccessAndIdempotencyLocks() throws Exception {
        executesRepository("incomplete");
        String service = service(); var tokens = List.of("inbound.lock(\"ivr.caller:", "inbound.lock(\"subject_number.number:", "inbound.lock(\"subject_number.subject:", "inbound.session(", "activations.lockServiceActivation(", "verifyParents(", "repository.hasOpenCurrentBindingRisk(", "lockAccess(discovered", "repository.begin(");
        int previous = -1; for (String token : tokens) { int offset = service.indexOf(token); assertThat(offset).as(token).isGreaterThan(previous); previous = offset; }
    }
    @Test void freezesPurposeSourceAndRedactedCompletionExactly() throws Exception {
        for (String scenario : List.of("writes", "decision", "bad-purpose", "absent", "bad-complete")) executesRepository(scenario);
        assertThat(source()).contains("'ACTIVATION_NEXT_ACTION','IVR_CONFIRM'", "platform.outbox_append('IVR_CONFIRM',?,'IVR_DECISION',?,'IVR_CONFIRMATION_DECIDED'", "\"ivr_decision:\" + stored.id()", "'ACTIVATION_CONFIRMATION'", "'IVR_CONFIRMATION_DECIDED'", "IVR_ACTIVATION_CONFIRM").doesNotContain("payload.put(\"decidedAt\"");
        String payload = source().substring(source().indexOf("var payload ="), source().indexOf("String canonical ="));
        var keys = java.util.regex.Pattern.compile("payload.put\\(\"([^\"]+)\"").matcher(payload).results().map(match -> match.group(1)).toList();
        assertThat(keys).containsExactlyInAnyOrder("decisionId", "callId", "purpose", "action", "reasonCode", "reservationId", "taskId", "authorizedRecordingSeconds", "authorizationExpiresAt");
    }
    @Test void confirmsSessionWithRevisionAndDatabaseTime() throws Exception {
        executesRepository("writes"); executesRepository("bad-update");
        assertThat(source()).contains("status='CONFIRMED',confirmed_subject_id=subject_id,confirmed_at=clock_timestamp()", "revision=revision+1 WHERE id=? AND revision=? AND status='RECEIVED' AND trusted_caller", "confirmed_subject_id IS NULL AND confirmed_at IS NULL");
        assertThat(source()).doesNotContain("UPDATE ivr.ivr_decision", "Instant.now(");
    }
    @Test void claimsLinksAndReservesOnlyOneOriginalTask() throws Exception {
        executesRepository("writes");
        String selector = Files.readString(Path.of("src/main/java/com/onecall/core/ivr/internal/inboundresolve/IvrCallActionSelector.java"));
        assertThat(selector).contains("context.claimAndLink().test(candidate, call)", "usage.reserve(", "observed.id().equals(candidate.id())", "rollbackToSavepoint(savepoint)", "releaseSavepoint(savepoint)");
        assertThat(service()).contains("status.createSavepoint()", "repository.confirm(", "inbound.appendClaim(");
    }
    @Test void failsClosedOnWitnessSqlAndRestorationFaults() throws Exception {
        for (String scenario : List.of("role", "sql", "missing-risk", "null-risk")) executesRepository(scenario);
        assertThat(source()).contains("verify(physical, witness)", "physical.isReadOnly() != TransactionSynchronizationManager.isCurrentTransactionReadOnly()", "Connection.TRANSACTION_READ_COMMITTED", "catch (RuntimeException failure) { poison();", "setRollbackOnly()");
        assertThat(service()).contains("finally { inbound.restore(witness); }");
        var transaction = JooqIvrActivationConfirmRepository.class.getMethod("hasOpenCurrentBindingRisk", UUID.class, com.onecall.core.ivr.internal.inboundresolve.IvrInboundResolveRepository.Witness.class).getAnnotation(org.springframework.transaction.annotation.Transactional.class);
        assertThat(transaction.propagation()).isEqualTo(org.springframework.transaction.annotation.Propagation.MANDATORY);
    }
}
