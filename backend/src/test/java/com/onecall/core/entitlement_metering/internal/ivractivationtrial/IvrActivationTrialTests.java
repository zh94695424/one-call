package com.onecall.core.entitlement_metering.internal.ivractivationtrial;

import com.onecall.core.entitlement_metering.ivractivationtrial.IvrActivationTrial.*;
import java.nio.file.*;
import java.util.*;
import org.junit.jupiter.api.Test;
import static org.mockito.Mockito.*;
import static org.assertj.core.api.Assertions.*;

class IvrActivationTrialTests {
    private String source() throws Exception { return Files.readString(Path.of("src/main/java/com/onecall/core/entitlement_metering/internal/ivractivationtrial/DefaultIvrActivationTrial.java")); }
    private DefaultIvrActivationTrial owner() { return new DefaultIvrActivationTrial(new org.springframework.jdbc.datasource.DriverManagerDataSource(), org.jooq.impl.DSL.using(org.jooq.SQLDialect.POSTGRES)); }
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
        UUID subject = UUID.randomUUID(), policy = UUID.randomUUID(), originalPolicy = scenario.equals("ALREADY_GRANTED") ? UUID.randomUUID() : policy;
        UUID trialId = UUID.randomUUID(), grantId = UUID.randomUUID(), balanceId = UUID.randomUUID();
        var at = java.time.OffsetDateTime.parse("2026-01-01T00:00:00Z");
        String descriptor = com.onecall.core.ivr.internal.customeroutboundtask.OutboundCallTaskSemantics.canonical(Map.of(
                "campaign_key", "FIRST-TRIAL", "version_no", 1, "granted_seconds", 100, "valid_days", 7,
                "policyCode", "policy", "promptVersion", "prompt", "contentSha256", "b".repeat(64)));
        if (scenario.equals("duplicate")) descriptor = descriptor.replace("\"policyCode\":", "\"policyCode\":\"first\",\"policyCode\":");
        if (scenario.equals("trailing")) descriptor += " {}";
        if (scenario.equals("nonobject")) descriptor = "[]";
        if (scenario.equals("type")) descriptor = descriptor.replace("\"policy\"", "42");
        if (scenario.equals("version")) descriptor = descriptor.replace("{", "{\"policyVersion\":\"2\",");
        if (scenario.equals("content")) descriptor = descriptor.replace("b".repeat(64), "bad");
        var policyRow = new HashMap<String, Object>(Map.of("id", policy, "version_no", 1, "granted_seconds", 100, "valid_days", 7,
                "snapshot", descriptor, "snapshot_sha256", scenario.equals("hash") ? "c".repeat(64)
                        : com.onecall.core.ivr.internal.customeroutboundtask.OutboundCallTaskSemantics.sha256(descriptor)));
        var result = new HashMap<String, Object>(Map.of("trial_grant_id", trialId, "entitlement_grant_id", grantId,
                "entitlement_balance_id", balanceId, "outcome", Set.of("REPLAY", "ALREADY_GRANTED").contains(scenario) ? scenario : "GRANTED", "first_granted_at", at));
        var original = new HashMap<String, Object>(Map.of("id", trialId, "subject_id", subject, "campaign_key", "FIRST-TRIAL",
                "trial_policy_version_id", originalPolicy, "entitlement_grant_id", grantId,
                "source_action_domain", "IVR_CONFIRM", "source_action_event_id", scenario.equals("ALREADY_GRANTED") ? "prior" : "event",
                "request_fingerprint", "a".repeat(64), "granted_at", at, "expires_at", at.plusDays(7)));
        var grant = new HashMap<String, Object>(Map.of("id", grantId, "subject_id", subject, "source_type", "TRIAL", "source_ref_id", originalPolicy,
                "entitlement_type", "RECORDING_SECONDS", "granted_units", 100L, "valid_from", at, "granted_at", at, "expires_at", at.plusDays(7)));
        var balance = new HashMap<String, Object>(Map.of("id", balanceId, "grant_id", grantId, "granted_units", 100L));
        if (scenario.equals("bad-source")) grant.put("source_ref_id", trialId);
        if (scenario.equals("bad-balance")) balance.put("granted_units", 99L);
        if (scenario.equals("bad-time")) original.put("expires_at", at);
        if (scenario.equals("bad-action")) original.put("request_fingerprint", "c".repeat(64));
        if (scenario.equals("bad-outcome")) result.put("outcome", "UNKNOWN");
        if (scenario.equals("bad-replay")) result.put("outcome", "ALREADY_GRANTED");
        var role = new java.util.concurrent.atomic.AtomicReference<>("ivr_role");
        var source = mock(javax.sql.DataSource.class);
        var connection = mock(java.sql.Connection.class);
        var savepoint = mock(java.sql.Savepoint.class);
        when(connection.getTransactionIsolation()).thenReturn(java.sql.Connection.TRANSACTION_READ_COMMITTED);
        when(connection.setSavepoint()).thenReturn(savepoint);
        var holder = new org.springframework.jdbc.datasource.ConnectionHolder(connection);
        var sql = new ArrayList<String>();
        var dsl = mock(org.jooq.DSLContext.class, invocation -> {
            String query = invocation.getArgument(0); sql.add(query);
            if (query.startsWith("SET LOCAL ROLE")) {
                if (scenario.equals("restore") && query.endsWith("ivr_role")) throw new org.jooq.exception.DataAccessException("private-role");
                role.set(query.substring("SET LOCAL ROLE ".length())); return 0;
            }
            if (query.startsWith("SELECT session_user")) return row(Map.of("login", "login", "role", role.get(), "pid", 1, "transaction_id", 1L));
            if (query.contains("issue_first_trial")) {
                if (scenario.startsWith("TRIAL_")) throw new org.jooq.exception.DataAccessException("private-function",
                        new org.postgresql.util.PSQLException(new org.postgresql.util.ServerErrorMessage("SERROR\0CP0001\0M" + scenario + "\0\0")));
                return rows(result);
            }
            if (query.contains("FROM entitlement_metering.trial_grant")) return rows(original);
            if (query.contains("FROM entitlement_metering.entitlement_grant")) return rows(grant);
            if (query.contains("FROM entitlement_metering.entitlement_balance")) return rows(balance);
            if (query.contains("FROM entitlement_metering.trial_policy_version")) return rows(scenario.equals("missing") ? null : policyRow);
            throw new AssertionError(query);
        });
        org.springframework.transaction.support.TransactionSynchronizationManager.bindResource(source, holder);
        org.springframework.transaction.support.TransactionSynchronizationManager.setActualTransactionActive(true);
        try {
            var owner = new DefaultIvrActivationTrial(source, dsl);
            var witness = new Witness("login", 1, 1);
            if (Set.of("valid", "missing", "hash", "duplicate", "trailing", "nonobject", "type", "version", "content", "restore").contains(scenario)) {
                if (scenario.equals("restore")) {
                    assertThatThrownBy(() -> owner.currentPolicy(witness)).hasMessage("IVR trial unavailable");
                    assertThat(holder.isRollbackOnly()).isTrue();
                } else {
                    var observed = owner.currentPolicy(witness).policy();
                    if (scenario.equals("valid")) { assertThat(observed.id()).isEqualTo(policy); assertThat(observed.contentSha256()).isEqualTo("b".repeat(64)); }
                    else assertThat(observed).as(scenario).isNull();
                    assertThat(holder.isRollbackOnly()).isFalse();
                }
            } else if (scenario.startsWith("bad-") || scenario.startsWith("TRIAL_")) {
                var failure = catchThrowable(() -> owner.issueFirstTrial(new TrialCommand(subject, policy, "event", "a".repeat(64)), witness));
                assertThat(failure).isInstanceOf(IllegalStateException.class).hasMessage("IVR trial unavailable");
                if (scenario.startsWith("TRIAL_")) {
                    var server = (org.postgresql.util.PSQLException) failure.getCause().getCause();
                    assertThat(server.getSQLState()).isEqualTo("P0001");
                    assertThat(server.getServerErrorMessage().getMessage()).isEqualTo(scenario);
                    verify(connection, never()).rollback(savepoint);
                }
                assertThat(holder.isRollbackOnly()).isTrue();
            } else {
                var observed = owner.issueFirstTrial(new TrialCommand(subject, policy, "event", "a".repeat(64)), witness);
                assertThat(observed.outcome()).isEqualTo(scenario);
                assertThat(observed.originalPolicyVersionId()).isEqualTo(originalPolicy);
                assertThat(observed.firstGrantedAt()).isEqualTo(at.toInstant());
                assertThat(observed.entitlementBalanceId()).isEqualTo(balanceId);
                assertThat(sql).noneMatch(query -> query.contains("FROM entitlement_metering.trial_policy_version"));
            }
            assertThat(sql).contains("SET LOCAL ROLE entitlement_metering_role", "SET LOCAL ROLE ivr_role");
            assertThat(role.get()).isEqualTo(scenario.equals("restore") ? "entitlement_metering_role" : "ivr_role");
            if (!scenario.equals("restore") && !scenario.startsWith("bad-") && !scenario.startsWith("TRIAL_")) verify(connection).releaseSavepoint(savepoint);
        } finally {
            org.springframework.transaction.support.TransactionSynchronizationManager.unbindResource(source);
            org.springframework.transaction.support.TransactionSynchronizationManager.clear();
        }
    }
    @Test void readsOnlyCurrentPublishedValidatedPolicyDescriptor() throws Exception {
        for (String scenario : List.of("valid", "missing", "hash", "duplicate", "trailing", "nonobject", "type", "version", "content")) executesOwner(scenario);
        assertThatThrownBy(() -> owner().currentPolicy(new Witness("login", 1, 1))).isInstanceOf(IllegalStateException.class).hasMessage("IVR trial unavailable");
        assertThat(source()).contains("campaign_key='FIRST-TRIAL' AND enabled AND published_at IS NOT NULL", "STRICT_DUPLICATE_DETECTION", "parser.nextToken()", "ActivationTrialPolicySnapshot.parse", "canonical(root)").doesNotContain("ORDER BY version_no", "SELECT *");
        var id = UUID.randomUUID(); String content = "b".repeat(64);
        String descriptor = com.onecall.core.ivr.internal.customeroutboundtask.OutboundCallTaskSemantics.canonical(Map.of(
                "campaign_key", "FIRST-TRIAL", "version_no", 1, "granted_seconds", 100, "valid_days", 7,
                "policyCode", "FIRST-TRIAL", "promptVersion", "prompt", "contentSha256", content));
        String hash = com.onecall.core.ivr.internal.customeroutboundtask.OutboundCallTaskSemantics.sha256(descriptor);
        var parsed = com.onecall.core.entitlement_metering.internal.activation.ActivationTrialPolicySnapshot.parse(id, 1, descriptor, hash).policy();
        assertThat(parsed).isNotNull();
        assertThat(parsed.id()).isEqualTo(id);
        assertThat(parsed.versionNo()).isEqualTo(1);
        assertThat(parsed.policyCode()).isEqualTo("FIRST-TRIAL");
        assertThat(parsed.promptVersion()).isEqualTo("prompt");
        assertThat(parsed.contentSha256()).isEqualTo(content);
        for (String invalid : List.of("[]", "null", "{\"policyCode\":\"FIRST-TRIAL\",\"promptVersion\":\"prompt\",\"contentSha256\":\"bad\"}"))
            assertThat(com.onecall.core.entitlement_metering.internal.activation.ActivationTrialPolicySnapshot.parse(id, 1, invalid, hash).policy()).isNull();
        String versionMismatch = descriptor.replace("\"version_no\":1", "\"version_no\":1,\"policyVersion\":\"2\"");
        assertThat(com.onecall.core.entitlement_metering.internal.activation.ActivationTrialPolicySnapshot.parse(id, 1, versionMismatch,
                com.onecall.core.ivr.internal.customeroutboundtask.OutboundCallTaskSemantics.sha256(versionMismatch)).policy()).isNull();
        var strict = tools.jackson.databind.json.JsonMapper.builder().enable(tools.jackson.core.StreamReadFeature.STRICT_DUPLICATE_DETECTION).build();
        assertThatThrownBy(() -> strict.readTree("{\"policyCode\":\"one\",\"policyCode\":\"two\"}")).isInstanceOf(RuntimeException.class);
        assertThatThrownBy(() -> strict.readTree("{} {} ")).isInstanceOf(RuntimeException.class);
    }
    @Test void invokesExistingFunctionWithIvrConfirmAction() throws Exception {
        executesOwner("GRANTED");
        assertThat(source()).contains("SELECT trial_grant_id,entitlement_grant_id,entitlement_balance_id,outcome,first_granted_at FROM entitlement_metering.issue_first_trial(?,'FIRST-TRIAL',?,'IVR_CONFIRM',?,?)");
        assertThat(source()).doesNotContain("INSERT INTO entitlement_metering", "UPDATE entitlement_metering");
        assertThatThrownBy(() -> owner().issueFirstTrial(new TrialCommand(UUID.randomUUID(), UUID.randomUUID(), "event", "a".repeat(64)), new Witness("login", 1, 1))).isInstanceOf(IllegalStateException.class);
    }
    @Test void validatesGrantedReplayAndAlreadyGrantedOriginals() throws Exception {
        for (String scenario : List.of("GRANTED", "REPLAY", "ALREADY_GRANTED", "bad-source", "bad-balance", "bad-time", "bad-action", "bad-outcome", "bad-replay")) executesOwner(scenario);
        assertThat(source()).contains("\"GRANTED\", \"REPLAY\", \"ALREADY_GRANTED\"", "original.get(\"trial_policy_version_id\"", "sameAction", "balance.get(\"grant_id\"", "grant.get(\"expires_at\"");
        assertThat(source()).contains("Objects.equals(original.get(\"trial_policy_version_id\", UUID.class), grant.get(\"source_ref_id\", UUID.class))")
                .doesNotContain("Objects.equals(original.get(\"id\", UUID.class), grant.get(\"source_ref_id\", UUID.class))");
        var result = new TrialResult("ALREADY_GRANTED", UUID.randomUUID(), UUID.randomUUID(), UUID.randomUUID(), UUID.randomUUID(), java.time.Instant.EPOCH);
        assertThat(result.toString()).isEqualTo("TrialResult[redacted]");
    }
    @Test void neverRechecksEnabledOrRenewsExistingTrial() throws Exception {
        executesOwner("ALREADY_GRANTED");
        String issue = source().substring(source().indexOf("public TrialResult issueFirstTrial"));
        assertThat(issue).doesNotContain(" AND enabled", "SET expires_at", "SET granted_units", "outbox_append");
        assertThat(issue).contains("original.get(\"granted_at\"", "original.get(\"expires_at\"", "first_granted_at");
    }
    @Test void rejectsPolicyActionAndPriorDataIntegrityFaults() throws Exception {
        for (String scenario : List.of("TRIAL_POLICY_NOT_FOUND", "TRIAL_ACTION_CONFLICT", "TRIAL_DATA_INTEGRITY")) executesOwner(scenario);
        for (String event : List.of("", " ", "e".repeat(129))) assertThatThrownBy(() -> owner().issueFirstTrial(new TrialCommand(UUID.randomUUID(), UUID.randomUUID(), event, "a".repeat(64)), new Witness("login", 1, 1))).isInstanceOf(IllegalStateException.class);
        for (String fingerprint : List.of("", "A".repeat(64), "g".repeat(64))) assertThatThrownBy(() -> owner().issueFirstTrial(new TrialCommand(UUID.randomUUID(), UUID.randomUUID(), "event", fingerprint), new Witness("login", 1, 1))).isInstanceOf(IllegalStateException.class);
    }
    @Test void restoresLiteralIvrRoleOnEveryExit() throws Exception {
        executesOwner("restore");
        assertThat(source()).contains("SET LOCAL ROLE entitlement_metering_role", "SET LOCAL ROLE ivr_role", "setRollbackOnly()", "finally", "Connection.TRANSACTION_READ_COMMITTED");
        for (var method : DefaultIvrActivationTrial.class.getDeclaredMethods()) if (Set.of("currentPolicy", "issueFirstTrial").contains(method.getName())) {
            var transaction = method.getAnnotation(org.springframework.transaction.annotation.Transactional.class);
            assertThat(transaction.propagation()).isEqualTo(org.springframework.transaction.annotation.Propagation.MANDATORY); assertThat(transaction.transactionManager()).isEqualTo("ivrInboundTransactionManager");
        }
    }
}
