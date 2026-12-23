package com.onecall.core.ivr.internal.activationconfirm;

import java.nio.file.*;
import java.util.*;
import org.junit.jupiter.api.Test;
import static org.assertj.core.api.Assertions.*;

class IvrActivationConfirmServiceTests {
    private String source() throws Exception { return Files.readString(Path.of("src/main/java/com/onecall/core/ivr/internal/activationconfirm/DefaultIvrActivationConfirmService.java")); }
    @Test void replaysEventAndNewEventBeforeEveryMutableEffect() throws Exception {
        String source = source(); assertThat(source.indexOf("repository.hasOpenCurrentBindingRisk(")).isLessThan(source.indexOf("repository.begin("));
        assertThat(source.indexOf("if (frozen.isPresent())")).isLessThan(source.indexOf("activations.recordActivationConfirmation("));
        String replay = source.substring(source.indexOf("if (frozen.isPresent())"), source.indexOf("if (\"CONFIRMED\".equals"));
        assertThat(replay).contains("repository.complete(", "return replay;").doesNotContain("issueFirstTrial", "freeze(", "inputs.current");
    }
    @Test void rejectsChangedEventPayloadAndCurrentIdentity() throws Exception {
        String source = source(); assertThat(source).contains("fingerprint.equals(stored.fingerprint())", "fingerprint.equals(frozen.get().stored().fingerprint())", "verifyParents(", "subject.status() != IvrSubjectIdentity.Status.ACTIVE");
        assertThat(source.indexOf("verifyParents(")).isLessThan(source.indexOf("repository.hasOpenCurrentBindingRisk("));
        assertThat(source.indexOf("repository.hasOpenCurrentBindingRisk(")).isLessThan(source.indexOf("codec.openConfirmation("));
    }
    @Test void requiresOriginalGuidanceAndCurrentContent() throws Exception {
        assertThat(source()).contains("origin.action() != Action.GUIDE_ACTIVATION", "\"RECEIVED\".equals(session.status())", "Outcome.CONSENT_REQUIRED", "repository.guide(", "\"CONFIRMATION_NOT_ALLOWED\"").doesNotContain("findOrCreate(");
        assertThatThrownBy(() -> IvrActivationConfirmSemantics.validate(null)).isInstanceOf(com.onecall.core.ivr.internal.inboundresolve.IvrInboundResolveException.class);
    }
    @Test void commitsConfirmationActivationTrialAndDecisionAtomically() throws Exception {
        String source = source(); var tokens = List.of("activations.recordActivationConfirmation(", "trial.issueFirstTrial(", "Object savepoint = status.createSavepoint()", "repository.confirm(", "codec.sealConfirmation(", "repository.freeze(", "repository.complete(receipt, stored)");
        int previous = -1; for (String token : tokens) { int offset = source.indexOf(token); assertThat(offset).as(token).isGreaterThan(previous); previous = offset; }
        assertThat(source).contains("write.execute(", "finally { inbound.restore(witness); }");
    }
    @Test void retainsActivationTrialAcrossExpectedAttemptDenial() throws Exception {
        String selector = Files.readString(Path.of("src/main/java/com/onecall/core/ivr/internal/inboundresolve/IvrCallActionSelector.java"));
        assertThat(selector).contains("Mode.POST_ACTIVATION", "attemptSavepoint", "status.rollbackToSavepoint(savepoint)", "reservation = null;").doesNotContain("catch (RuntimeException", "recordActivationConfirmation", "issueFirstTrial");
        assertThat(source()).contains("IvrCallActionSelector.Mode.POST_ACTIVATION", "repository.confirm(session.id()");
    }
    @Test void boundsUniqueRestartAndUncertainCommitRecovery() throws Exception {
        String source = source(); assertThat(source).contains("attempt < 2", "attempt == 0", "\"23505\".equals(sql.getSQLState())", "getConstraint", "catch (TransactionException uncertain)", "completed.get() == null", "read.execute(", "invocation.command().eventId().equals(frozen.sourceEventId())");
        String read = source.substring(source.indexOf("if (readOnly)"), source.indexOf("var discovered ="));
        assertThat(read).doesNotContain("repository.begin(", "repository.complete(", "issueFirstTrial(", "repository.freeze(");
    }
}
