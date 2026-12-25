package com.onecall.core.ivr.internal.activationconfirm;

import com.onecall.core.ivr.internal.inboundresolve.*;
import com.onecall.core.ivr.internal.inboundresolve.IvrInboundResolveService.*;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.*;
import org.junit.jupiter.api.Test;
import static org.assertj.core.api.Assertions.*;

class IvrActivationConfirmSemanticsTests {
    private final UUID subject = UUID.randomUUID(), binding = UUID.randomUUID(), session = UUID.randomUUID(), service = UUID.randomUUID();
    private IvrActivationConfirmService.Invocation invocation(String event) {
        return new IvrActivationConfirmService.Invocation("call", new IvrActivationConfirmService.Command(event, "policy", "1", "prompt", "b".repeat(64), "ACCEPT"),
                new IvrActivationConfirmProviders.VerifiedConfirmation(new IvrInboundProviders.VerifiedFacts(IvrInboundProviders.CallerObservation.TRUSTED,
                        "12345678", "MOBILE", "87654321", "node", "INBOUND", service, "call", "v1", "prompt"), session, subject, "1", "b".repeat(64)), UUID.randomUUID());
    }
    private String fingerprint(IvrActivationConfirmService.Invocation request) { return IvrActivationConfirmSemantics.fingerprint(request, subject, binding, "a".repeat(64), "c".repeat(64)); }
    @Test void fingerprintsExactlyFifteenCanonicalConfirmationFields() {
        var request = invocation("event");
        var fields = new TreeMap<String, Object>();
        fields.put("accessNumberHmac", "c".repeat(64)); fields.put("callId", "call"); fields.put("callerBindingId", binding); fields.put("callerNumberHmac", "a".repeat(64));
        fields.put("confirmationContent", "b".repeat(64)); fields.put("confirmationKey", "1"); fields.put("confirmedSubjectId", subject); fields.put("nodeId", "node");
        fields.put("policyCode", "policy"); fields.put("policyVersion", "1"); fields.put("promptVersion", "prompt"); fields.put("protocolVersion", "v1");
        fields.put("purpose", "ACTIVATION_NEXT_ACTION"); fields.put("sessionId", session); fields.put("subjectId", subject);
        assertThat(fields).hasSize(15);
        assertThat(fingerprint(request)).isEqualTo(com.onecall.core.ivr.internal.customeroutboundtask.OutboundCallTaskSemantics.sha256(
                com.onecall.core.ivr.internal.customeroutboundtask.OutboundCallTaskSemantics.canonical(fields)));
    }
    @Test void excludesEventAndMutableResultsButBindsCurrentIdentity() {
        assertThat(fingerprint(invocation("first"))).isEqualTo(fingerprint(invocation("second")));
        assertThat(fingerprint(invocation("first"))).isNotEqualTo(IvrActivationConfirmSemantics.fingerprint(invocation("first"), subject, UUID.randomUUID(), "a".repeat(64), "c".repeat(64)));
        assertThat(fingerprint(invocation("first"))).isNotEqualTo(IvrActivationConfirmSemantics.fingerprint(invocation("first"), subject, binding, "a".repeat(64), "d".repeat(64)));
    }
    @Test void fingerprintsConsentTransitionAndTrialExactScopes() {
        var first = new com.onecall.core.activation_consent.ivrconfirmation.IvrActivationConfirmation.Confirmation("event", "call", session, subject, subject, "prompt", "policy", "1", "prompt", "b".repeat(64), "ACCEPT", "1", "b".repeat(64));
        var second = new com.onecall.core.activation_consent.ivrconfirmation.IvrActivationConfirmation.Confirmation("other", "call", session, subject, subject, "prompt", "policy", "1", "prompt", "b".repeat(64), "ACCEPT", "1", "b".repeat(64));
        assertThat(com.onecall.core.activation_consent.internal.ivrconfirmation.IvrActivationConfirmationSemantics.sourceRef(first)).hasSize(48);
        assertThat(com.onecall.core.activation_consent.internal.ivrconfirmation.IvrActivationConfirmationSemantics.consentFingerprint(first))
                .isEqualTo(com.onecall.core.activation_consent.internal.ivrconfirmation.IvrActivationConfirmationSemantics.consentFingerprint(second));
        assertThat(com.onecall.core.activation_consent.internal.ivrconfirmation.IvrActivationConfirmationSemantics.transitionFingerprint(first, subject, 2))
                .isNotEqualTo(com.onecall.core.activation_consent.internal.ivrconfirmation.IvrActivationConfirmationSemantics.transitionFingerprint(second, subject, 2));
    }
    @Test void validatesExplicitTrustedKeyAndClosedText() {
        IvrActivationConfirmSemantics.validate(invocation("event"));
        var binder = new com.onecall.core.ivr.internal.web.IvrActivationConfirmJsonBinder();
        String body = "{\"eventId\":\"event\",\"policyCode\":\"policy\",\"policyVersion\":\"1\",\"promptVersion\":\"prompt\",\"contentSha256\":\"" + "b".repeat(64) + "\",\"decision\":\"ACCEPT\"}";
        assertThat(binder.bind(body.getBytes(StandardCharsets.UTF_8)).decision()).isEqualTo("ACCEPT");
        for (String invalid : List.of(body + "{}", body.replace("ACCEPT", "accept"), body.replace("\"event\"", "null"), body.replace("\"eventId\":", "\"extra\":1,\"eventId\":")))
            assertThatThrownBy(() -> binder.bind(invalid.getBytes(StandardCharsets.UTF_8))).isInstanceOf(IvrInboundResolveException.class);
        for (String field : List.of("node", "entry", "protocol", "prompt", "long-prompt", "null-prompt", "different-prompt")) {
            var current = invocation("event"); var attestation = current.confirmation(); var line = attestation.line();
            var malformed = new IvrInboundProviders.VerifiedFacts(line.observation(), line.canonicalCaller(), line.numberType(), line.canonicalAccessNumber(),
                    field.equals("node") ? "" : line.nodeId(), field.equals("entry") ? "" : line.entryMode(), line.serviceId(), line.callId(),
                    field.equals("protocol") ? "" : line.protocolVersion(), field.equals("prompt") ? " " : field.equals("long-prompt") ? "p".repeat(65)
                            : field.equals("null-prompt") ? null : field.equals("different-prompt") ? "other-prompt" : line.promptVersion());
            var changed = new IvrActivationConfirmService.Invocation(current.callId(), current.command(), new IvrActivationConfirmProviders.VerifiedConfirmation(malformed,
                    attestation.sessionId(), attestation.confirmedSubjectId(), attestation.confirmationKey(), attestation.confirmationContent()), current.traceId());
            assertThatThrownBy(() -> IvrActivationConfirmSemantics.validate(changed)).isInstanceOfSatisfying(IvrInboundResolveException.class,
                    failure -> assertThat(failure.code()).isEqualTo(IvrInboundResolveException.Code.SERVICE_UNAVAILABLE));
        }
    }
    @Test void ordersOriginSuspensionConsentAndPostActivationPredicates() {
        var suspended = new IvrInboundResolveSemantics.Predicates(true, false, false, "SUSPENDED", false, false, true, null, false, null, false, null, true);
        assertThat(IvrInboundResolveSemantics.select(suspended).action()).isEqualTo(Action.REJECT_SUSPENDED);
        var competing = new IvrInboundResolveSemantics.Predicates(true, true, false, "SUSPENDED", false, false, true, null, false, null, false, null, true);
        assertThat(IvrInboundResolveSemantics.select(competing).action()).isEqualTo(Action.REJECT_CALL_IN_PROGRESS);
        for (boolean positive : List.of(true, false)) {
            var facts = new IvrInboundResolveSemantics.Predicates(true, false, false, "ACTIVE", false, true, true, null, false, null, false,
                    positive ? null : "NO_AVAILABLE_ENTITLEMENT", positive);
            assertThat(IvrInboundResolveSemantics.select(facts).action()).isEqualTo(positive ? Action.ENTER_CALLEE : Action.GUIDE_PURCHASE);
        }
    }
    @Test void projectsEveryActionWithoutUnbackedReservation() {
        Instant at = Instant.parse("2026-12-22T00:00:00Z");
        for (Action action : Action.values()) {
            if (action == Action.DIAL_TASK_CALLEE) continue;
            var decision = new Decision(UUID.randomUUID(), "call", "ACTIVATION_NEXT_ACTION", action, CallerState.ACTIVE, TaskMatch.NONE, "reason", 0, at, null, null, null, at, null);
            assertThat(IvrInboundDecisionCodec.projection(decision, true)).containsEntry("purpose", "ACTIVATION_NEXT_ACTION").containsEntry("reservationId", null).containsEntry("task", null);
            assertThat(decision.toString()).isEqualTo("Decision[redacted]");
        }
        assertThatThrownBy(() -> new Decision(UUID.randomUUID(), "call", "other", Action.REJECT, CallerState.ACTIVE, TaskMatch.NONE, "reason", 0, at, null, null, null, at, null)).isInstanceOf(IllegalArgumentException.class);
    }
}
