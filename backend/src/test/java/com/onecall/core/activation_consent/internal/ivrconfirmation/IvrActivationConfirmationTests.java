package com.onecall.core.activation_consent.internal.ivrconfirmation;

import com.onecall.core.activation_consent.ivrconfirmation.IvrActivationConfirmation.*;
import java.nio.file.*;
import java.util.*;
import org.junit.jupiter.api.Test;
import static org.mockito.Mockito.*;
import static org.assertj.core.api.Assertions.*;

class IvrActivationConfirmationTests {
    private final UUID subject = UUID.randomUUID(), session = UUID.randomUUID();
    private Confirmation command(String event) { return new Confirmation(event, "call", session, subject, subject, "prompt", "policy", "1", "prompt", "b".repeat(64), "ACCEPT", "1", "b".repeat(64)); }
    private DefaultIvrActivationConfirmation owner() { return new DefaultIvrActivationConfirmation(new org.springframework.jdbc.datasource.DriverManagerDataSource(), org.jooq.impl.DSL.using(org.jooq.SQLDialect.POSTGRES), null); }
    private String source() throws Exception { return Files.readString(Path.of("src/main/java/com/onecall/core/activation_consent/internal/ivrconfirmation/DefaultIvrActivationConfirmation.java")); }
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
            default -> RETURNS_DEFAULTS.answer(invocation);
        });
    }
    private void executesOwner(String scenario) throws Exception {
        var source = mock(javax.sql.DataSource.class); var connection = mock(java.sql.Connection.class);
        var holder = new org.springframework.jdbc.datasource.ConnectionHolder(connection);
        when(connection.getTransactionIsolation()).thenReturn(java.sql.Connection.TRANSACTION_READ_COMMITTED);
        var savepoint = mock(java.sql.Savepoint.class); when(connection.setSavepoint()).thenReturn(savepoint);
        UUID activation = UUID.randomUUID(), anchor = UUID.randomUUID(), policyId = UUID.randomUUID();
        var at = java.time.OffsetDateTime.parse("2026-01-01T00:00:00Z");
        var role = new java.util.concurrent.atomic.AtomicReference<>("ivr_role");
        var sql = new ArrayList<String>(); var bindings = new ArrayList<List<Object>>();
        String status = scenario.equals("active") || scenario.equals("bad-anchor") ? "ACTIVE" : scenario.equals("suspended") ? "SUSPENDED" : "INACTIVE";
        var dsl = mock(org.jooq.DSLContext.class, invocation -> {
            String query = invocation.getArgument(0); sql.add(query);
            bindings.add(Arrays.asList(invocation.getArguments()).subList(1, invocation.getArguments().length));
            if (query.startsWith("SET LOCAL ROLE")) {
                if (scenario.equals("restore") && query.endsWith("ivr_role")) throw new org.jooq.exception.DataAccessException("private-role");
                role.set(query.substring("SET LOCAL ROLE ".length())); return 0;
            }
            if (query.startsWith("SELECT session_user")) return row(Map.of("login", "login", "role", role.get(), "pid", 1, "transaction_id", 1L));
            if (query.contains("FROM activation_consent.service_activation WHERE")) return rows(scenario.equals("absent") ? null
                    : Map.of("id", activation, "subject_id", subject, "status", status, "revision", 1));
            if (query.contains("WHERE activation_id=? ORDER BY")) return rows(scenario.equals("bad-anchor") ? null
                    : Map.of("id", anchor, "activation_id", activation, "subject_id", subject, "to_status", "ACTIVE", "to_revision", 1));
            if (query.startsWith("SELECT id,request_fingerprint")) return rows(null);
            if (query.startsWith("SELECT clock_timestamp")) return row(Map.of("occurred_at", at));
            if (query.startsWith("INSERT INTO") || query.startsWith("UPDATE activation_consent")) return scenario.equals("update-zero") && query.startsWith("UPDATE") ? 0 : 1;
            if (query.contains("outbox_append")) return row(Map.of());
            throw new AssertionError(query);
        });
        var trial = mock(com.onecall.core.entitlement_metering.ivractivationtrial.IvrActivationTrial.class);
        when(trial.currentPolicy(any())).thenAnswer(ignored -> {
            assertThat(role.get()).isEqualTo("ivr_role");
            if (scenario.equals("policy-fault")) throw new IllegalStateException("private-policy");
            return new com.onecall.core.entitlement_metering.ivractivationtrial.IvrActivationTrial.PolicyResult(scenario.equals("missing") ? null
                    : new com.onecall.core.entitlement_metering.ivractivationtrial.IvrActivationTrial.CurrentPolicy(policyId, 1, "policy", "1", "prompt", "b".repeat(64), "c".repeat(64)));
        });
        org.springframework.transaction.support.TransactionSynchronizationManager.bindResource(source, holder);
        org.springframework.transaction.support.TransactionSynchronizationManager.setActualTransactionActive(true);
        org.springframework.transaction.support.TransactionSynchronizationManager.initSynchronization();
        try {
            var owner = new DefaultIvrActivationConfirmation(source, dsl, trial); var witness = new Witness("login", 1, 1);
            if (scenario.equals("restore")) {
                assertThatThrownBy(() -> owner.lockServiceActivation(subject, witness)).hasMessage("IVR activation unavailable");
                assertThat(holder.isRollbackOnly()).isTrue(); return;
            }
            var held = owner.lockServiceActivation(subject, witness);
            assertThat(role.get()).isEqualTo("ivr_role");
            assertThat(sql).noneMatch(query -> query.startsWith("INSERT") || query.startsWith("UPDATE"));
            if (scenario.equals("lock")) { verifyNoInteractions(trial); return; }
            var original = command("event");
            var command = new Confirmation(original.eventId(), original.callId(), original.sessionId(), subject, subject, "prompt",
                    scenario.equals("stale") ? "stale" : "policy", "1", "prompt", "b".repeat(64), "ACCEPT",
                    scenario.equals("key") ? "2" : "1", scenario.equals("content") ? "c".repeat(64) : "b".repeat(64));
            var token = scenario.equals("forged") ? new LockedActivation(held.subjectId(), held.activationId(), held.status(), held.revision()) : held;
            if (scenario.equals("connection")) {
                var other = mock(java.sql.Connection.class); when(other.getTransactionIsolation()).thenReturn(java.sql.Connection.TRANSACTION_READ_COMMITTED);
                org.springframework.transaction.support.TransactionSynchronizationManager.unbindResource(source);
                org.springframework.transaction.support.TransactionSynchronizationManager.bindResource(source, new org.springframework.jdbc.datasource.ConnectionHolder(other));
            }
            if (Set.of("forged", "connection", "bad-anchor", "update-zero", "policy-fault").contains(scenario)) {
                assertThatThrownBy(() -> owner.recordActivationConfirmation(command, token, witness)).hasMessage("IVR activation unavailable");
                assertThat(((org.springframework.jdbc.datasource.ConnectionHolder) org.springframework.transaction.support.TransactionSynchronizationManager.getResource(source)).isRollbackOnly()).isTrue();
                if (Set.of("forged", "connection").contains(scenario)) verifyNoInteractions(trial);
            } else {
                var observed = owner.recordActivationConfirmation(command, token, witness);
                if (Set.of("missing", "stale", "content", "key", "suspended").contains(scenario)) {
                    assertThat(observed.outcome()).isEqualTo(Set.of("key", "suspended").contains(scenario) ? Outcome.CONFIRMATION_NOT_ALLOWED : Outcome.CONSENT_REQUIRED);
                    assertThat(sql).noneMatch(query -> query.startsWith("INSERT") || query.startsWith("UPDATE"));
                } else {
                    assertThat(observed.outcome()).isEqualTo(Outcome.ACCEPTED); assertThat(observed.trialPolicyVersionId()).isEqualTo(policyId);
                    int consentIndex = java.util.stream.IntStream.range(0, sql.size()).filter(index -> sql.get(index).startsWith("INSERT INTO activation_consent.consent_record")).findFirst().orElseThrow();
                    assertThat(bindings.get(consentIndex)).contains(subject, "policy", "1", "prompt", "ivr-session:" + session, session, "event", at);
                    assertThat(sql.get(consentIndex)).contains("'SERVICE_ACTIVATION','IVR','IVR_CONFIRM'", "'ACCEPT','IVR_SESSION'", "NULL,NULL");
                    if (scenario.equals("active")) {
                        assertThat(observed.confirmationAnchorId()).isEqualTo(anchor); assertThat(observed.activationRevision()).isEqualTo(1);
                        assertThat(sql).noneMatch(query -> query.startsWith("UPDATE") || query.contains("outbox_append") || query.startsWith("INSERT INTO activation_consent.service_activation"));
                    } else {
                        assertThat(observed.activationRevision()).isEqualTo(2);
                        assertThat(sql).anyMatch(query -> query.contains("'INACTIVE','ACTIVE'") && query.contains("'IVR_CONFIRM'"));
                        assertThat(sql).anyMatch(query -> query.contains("outbox_append('ACTIVATION_STATUS'"));
                    }
                }
            }
            assertThat(sql.stream().filter(query -> query.endsWith("FOR UPDATE")).count()).isEqualTo(1);
            assertThat(role.get()).isEqualTo("ivr_role");
            if (scenario.equals("key")) verifyNoInteractions(trial);
        } finally {
            for (var synchronization : org.springframework.transaction.support.TransactionSynchronizationManager.getSynchronizations()) synchronization.afterCompletion(0);
            org.springframework.transaction.support.TransactionSynchronizationManager.unbindResource(source);
            org.springframework.transaction.support.TransactionSynchronizationManager.clear();
        }
    }
    @Test void locksExistingHeadWithoutCreatingOrWriting() throws Exception {
        executesOwner("lock");
        assertThatThrownBy(() -> owner().lockServiceActivation(subject, new Witness("login", 1, 1))).isInstanceOf(IllegalStateException.class).hasMessage("IVR activation unavailable");
        String repository = Files.readString(Path.of("src/main/java/com/onecall/core/activation_consent/internal/ivrconfirmation/JooqIvrActivationConfirmationRepository.java"));
        String lock = repository.substring(repository.indexOf("public LockedActivation head"), repository.indexOf("public ConfirmationResult accept"));
        assertThat(lock).contains("FOR UPDATE").doesNotContain("INSERT", "UPDATE activation_consent");
    }
    @Test void validatesCurrentPolicyPromptKeyAndContentBeforeAppend() throws Exception {
        for (String scenario : List.of("missing", "stale", "content", "key", "policy-fault")) executesOwner(scenario);
        String source = source(); assertThat(source.indexOf("trial.currentPolicy(")).isLessThan(source.indexOf("repository.accept("));
        assertThat(source).contains("command.sessionPromptVersion()", "command.confirmationContent()", "Outcome.CONSENT_REQUIRED", "Outcome.CONFIRMATION_NOT_ALLOWED");
        var snapshot = tools.jackson.databind.json.JsonMapper.builder().build().readTree(IvrActivationConfirmationSemantics.snapshot(command("event")));
        assertThat(snapshot.size()).isEqualTo(8); assertThat(snapshot.get("confirmationKey").asString()).isEqualTo("1");
    }
    @Test void appendsExactIvrConsentAndInactiveToActiveTransition() throws Exception {
        executesOwner("inactive"); executesOwner("absent");
        assertThat(IvrActivationConfirmationSemantics.sourceRef(command("event"))).isEqualTo("ivr-session:" + session).hasSize(48);
        assertThat(IvrActivationConfirmationSemantics.consentFingerprint(command("first"))).isEqualTo(IvrActivationConfirmationSemantics.consentFingerprint(command("second")));
        assertThat(IvrActivationConfirmationSemantics.transitionFingerprint(command("first"), subject, 2)).isNotEqualTo(IvrActivationConfirmationSemantics.transitionFingerprint(command("second"), subject, 2));
    }
    @Test void preservesActiveAnchorAndForbidsSuspendedRestoration() throws Exception {
        for (String scenario : List.of("active", "suspended", "bad-anchor", "update-zero")) executesOwner(scenario);
        String repository = Files.readString(Path.of("src/main/java/com/onecall/core/activation_consent/internal/ivrconfirmation/JooqIvrActivationConfirmationRepository.java"));
        assertThat(repository.indexOf("\"SUSPENDED\".equals")).isLessThan(repository.indexOf("INSERT INTO activation_consent.consent_record"));
        assertThat(repository).contains("WHERE activation_id=? ORDER BY to_revision DESC LIMIT 1", "status='INACTIVE' AND revision=?", "if (anchor == null)");
    }
    @Test void bindsHeldTokenToPhysicalConnectionAndTransaction() throws Exception {
        executesOwner("forged"); executesOwner("connection");
        var token = new LockedActivation(subject, UUID.randomUUID(), "INACTIVE", 1);
        assertThatThrownBy(() -> owner().recordActivationConfirmation(command("event"), token, new Witness("login", 1, 1))).isInstanceOf(IllegalStateException.class);
        assertThat(token.toString()).isEqualTo("LockedActivation[redacted]"); assertThat(command("event").toString()).isEqualTo("Confirmation[redacted]");
    }
    @Test void restoresLiteralIvrRoleOrMarksWholeTransactionRollbackOnly() throws Exception {
        executesOwner("restore");
        assertThat(source()).contains("finally", "SET LOCAL ROLE ivr_role", "setRollbackOnly()", "afterCompletion", "IdentityHashMap", "physical != held.connection()", "held.witness().equals(witness)");
        for (var method : DefaultIvrActivationConfirmation.class.getDeclaredMethods()) if (Set.of("lockServiceActivation", "recordActivationConfirmation").contains(method.getName())) {
            var transaction = method.getAnnotation(org.springframework.transaction.annotation.Transactional.class);
            assertThat(transaction.propagation()).isEqualTo(org.springframework.transaction.annotation.Propagation.MANDATORY); assertThat(transaction.transactionManager()).isEqualTo("ivrInboundTransactionManager");
        }
    }
}
