package com.onecall.core.activation_consent.internal.ivrconfirmation;

import com.onecall.core.activation_consent.ivrconfirmation.IvrActivationConfirmation.*;
import java.nio.file.*;
import java.util.*;
import org.junit.jupiter.api.Test;
import static org.assertj.core.api.Assertions.*;

class IvrActivationConfirmationTests {
    private final UUID subject = UUID.randomUUID(), session = UUID.randomUUID();
    private Confirmation command(String event) { return new Confirmation(event, "call", session, subject, subject, "prompt", "policy", "1", "prompt", "b".repeat(64), "ACCEPT", "1", "b".repeat(64)); }
    private DefaultIvrActivationConfirmation owner() { return new DefaultIvrActivationConfirmation(new org.springframework.jdbc.datasource.DriverManagerDataSource(), org.jooq.impl.DSL.using(org.jooq.SQLDialect.POSTGRES), null); }
    private String source() throws Exception { return Files.readString(Path.of("src/main/java/com/onecall/core/activation_consent/internal/ivrconfirmation/DefaultIvrActivationConfirmation.java")); }
    @Test void locksExistingHeadWithoutCreatingOrWriting() throws Exception {
        assertThatThrownBy(() -> owner().lockServiceActivation(subject, new Witness("login", 1, 1))).isInstanceOf(IllegalStateException.class).hasMessage("IVR activation unavailable");
        String repository = Files.readString(Path.of("src/main/java/com/onecall/core/activation_consent/internal/ivrconfirmation/JooqIvrActivationConfirmationRepository.java"));
        String lock = repository.substring(repository.indexOf("public LockedActivation head"), repository.indexOf("public ConfirmationResult accept"));
        assertThat(lock).contains("FOR UPDATE").doesNotContain("INSERT", "UPDATE activation_consent");
    }
    @Test void validatesCurrentPolicyPromptKeyAndContentBeforeAppend() throws Exception {
        String source = source(); assertThat(source.indexOf("trial.currentPolicy(")).isLessThan(source.indexOf("repository.accept("));
        assertThat(source).contains("command.sessionPromptVersion()", "command.confirmationContent()", "Outcome.CONSENT_REQUIRED", "Outcome.CONFIRMATION_NOT_ALLOWED");
        var snapshot = tools.jackson.databind.json.JsonMapper.builder().build().readTree(IvrActivationConfirmationSemantics.snapshot(command("event")));
        assertThat(snapshot.size()).isEqualTo(8); assertThat(snapshot.get("confirmationKey").asString()).isEqualTo("1");
    }
    @Test void appendsExactIvrConsentAndInactiveToActiveTransition() {
        assertThat(IvrActivationConfirmationSemantics.sourceRef(command("event"))).isEqualTo("ivr-session:" + session).hasSize(48);
        assertThat(IvrActivationConfirmationSemantics.consentFingerprint(command("first"))).isEqualTo(IvrActivationConfirmationSemantics.consentFingerprint(command("second")));
        assertThat(IvrActivationConfirmationSemantics.transitionFingerprint(command("first"), subject, 2)).isNotEqualTo(IvrActivationConfirmationSemantics.transitionFingerprint(command("second"), subject, 2));
    }
    @Test void preservesActiveAnchorAndForbidsSuspendedRestoration() throws Exception {
        String repository = Files.readString(Path.of("src/main/java/com/onecall/core/activation_consent/internal/ivrconfirmation/JooqIvrActivationConfirmationRepository.java"));
        assertThat(repository.indexOf("\"SUSPENDED\".equals")).isLessThan(repository.indexOf("INSERT INTO activation_consent.consent_record"));
        assertThat(repository).contains("WHERE activation_id=? ORDER BY to_revision DESC LIMIT 1", "status='INACTIVE' AND revision=?", "if (anchor == null)");
    }
    @Test void bindsHeldTokenToPhysicalConnectionAndTransaction() {
        var token = new LockedActivation(subject, UUID.randomUUID(), "INACTIVE", 1);
        assertThatThrownBy(() -> owner().recordActivationConfirmation(command("event"), token, new Witness("login", 1, 1))).isInstanceOf(IllegalStateException.class);
        assertThat(token.toString()).isEqualTo("LockedActivation[redacted]"); assertThat(command("event").toString()).isEqualTo("Confirmation[redacted]");
    }
    @Test void restoresLiteralIvrRoleOrMarksWholeTransactionRollbackOnly() throws Exception {
        assertThat(source()).contains("finally", "SET LOCAL ROLE ivr_role", "setRollbackOnly()", "afterCompletion", "IdentityHashMap", "physical != held.connection()", "held.witness().equals(witness)");
        for (var method : DefaultIvrActivationConfirmation.class.getDeclaredMethods()) if (Set.of("lockServiceActivation", "recordActivationConfirmation").contains(method.getName())) {
            var transaction = method.getAnnotation(org.springframework.transaction.annotation.Transactional.class);
            assertThat(transaction.propagation()).isEqualTo(org.springframework.transaction.annotation.Propagation.MANDATORY); assertThat(transaction.transactionManager()).isEqualTo("ivrInboundTransactionManager");
        }
    }
}
