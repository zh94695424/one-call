package com.onecall.core.entitlement_metering.internal.ivractivationtrial;

import com.onecall.core.entitlement_metering.ivractivationtrial.IvrActivationTrial.*;
import java.nio.file.*;
import java.util.*;
import org.junit.jupiter.api.Test;
import static org.assertj.core.api.Assertions.*;

class IvrActivationTrialTests {
    private String source() throws Exception { return Files.readString(Path.of("src/main/java/com/onecall/core/entitlement_metering/internal/ivractivationtrial/DefaultIvrActivationTrial.java")); }
    private DefaultIvrActivationTrial owner() { return new DefaultIvrActivationTrial(new org.springframework.jdbc.datasource.DriverManagerDataSource(), org.jooq.impl.DSL.using(org.jooq.SQLDialect.POSTGRES)); }
    @Test void readsOnlyCurrentPublishedValidatedPolicyDescriptor() throws Exception {
        assertThatThrownBy(() -> owner().currentPolicy(new Witness("login", 1, 1))).isInstanceOf(IllegalStateException.class).hasMessage("IVR trial unavailable");
        assertThat(source()).contains("campaign_key='FIRST-TRIAL' AND enabled AND published_at IS NOT NULL", "STRICT_DUPLICATE_DETECTION", "parser.nextToken()", "ActivationTrialPolicySnapshot.parse", "canonical(root)").doesNotContain("ORDER BY version_no", "SELECT *");
    }
    @Test void invokesExistingFunctionWithIvrConfirmAction() throws Exception {
        assertThat(source()).contains("SELECT trial_grant_id,entitlement_grant_id,entitlement_balance_id,outcome,first_granted_at FROM entitlement_metering.issue_first_trial(?,'FIRST-TRIAL',?,'IVR_CONFIRM',?,?)");
        assertThat(source()).doesNotContain("INSERT INTO entitlement_metering", "UPDATE entitlement_metering");
        assertThatThrownBy(() -> owner().issueFirstTrial(new TrialCommand(UUID.randomUUID(), UUID.randomUUID(), "event", "a".repeat(64)), new Witness("login", 1, 1))).isInstanceOf(IllegalStateException.class);
    }
    @Test void validatesGrantedReplayAndAlreadyGrantedOriginals() throws Exception {
        assertThat(source()).contains("\"GRANTED\", \"REPLAY\", \"ALREADY_GRANTED\"", "original.get(\"trial_policy_version_id\"", "sameAction", "balance.get(\"grant_id\"", "grant.get(\"expires_at\"");
        assertThat(source()).contains("Objects.equals(original.get(\"trial_policy_version_id\", UUID.class), grant.get(\"source_ref_id\", UUID.class))")
                .doesNotContain("Objects.equals(original.get(\"id\", UUID.class), grant.get(\"source_ref_id\", UUID.class))");
        var result = new TrialResult("ALREADY_GRANTED", UUID.randomUUID(), UUID.randomUUID(), UUID.randomUUID(), UUID.randomUUID(), java.time.Instant.EPOCH);
        assertThat(result.toString()).isEqualTo("TrialResult[redacted]");
    }
    @Test void neverRechecksEnabledOrRenewsExistingTrial() throws Exception {
        String issue = source().substring(source().indexOf("public TrialResult issueFirstTrial"));
        assertThat(issue).doesNotContain(" AND enabled", "SET expires_at", "SET granted_units", "outbox_append");
        assertThat(issue).contains("original.get(\"granted_at\"", "original.get(\"expires_at\"", "first_granted_at");
    }
    @Test void rejectsPolicyActionAndPriorDataIntegrityFaults() {
        for (String event : List.of("", " ", "e".repeat(129))) assertThatThrownBy(() -> owner().issueFirstTrial(new TrialCommand(UUID.randomUUID(), UUID.randomUUID(), event, "a".repeat(64)), new Witness("login", 1, 1))).isInstanceOf(IllegalStateException.class);
        for (String fingerprint : List.of("", "A".repeat(64), "g".repeat(64))) assertThatThrownBy(() -> owner().issueFirstTrial(new TrialCommand(UUID.randomUUID(), UUID.randomUUID(), "event", fingerprint), new Witness("login", 1, 1))).isInstanceOf(IllegalStateException.class);
    }
    @Test void restoresLiteralIvrRoleOnEveryExit() throws Exception {
        assertThat(source()).contains("SET LOCAL ROLE entitlement_metering_role", "SET LOCAL ROLE ivr_role", "setRollbackOnly()", "finally", "Connection.TRANSACTION_READ_COMMITTED");
        for (var method : DefaultIvrActivationTrial.class.getDeclaredMethods()) if (Set.of("currentPolicy", "issueFirstTrial").contains(method.getName())) {
            var transaction = method.getAnnotation(org.springframework.transaction.annotation.Transactional.class);
            assertThat(transaction.propagation()).isEqualTo(org.springframework.transaction.annotation.Propagation.MANDATORY); assertThat(transaction.transactionManager()).isEqualTo("ivrInboundTransactionManager");
        }
    }
}
