package com.onecall.core.ivr.internal.activationconfirm;

import com.onecall.archtests.support.TrustedIvrTestProviders;
import com.onecall.core.ivr.internal.inboundresolve.*;
import com.onecall.core.ivr.internal.inboundresolve.IvrInboundResolveService.*;
import java.time.Instant;
import java.util.*;
import org.junit.jupiter.api.Test;
import static org.assertj.core.api.Assertions.*;

class IvrActivationConfirmCodecTests {
    private final TrustedIvrTestProviders providers = new TrustedIvrTestProviders();
    private final IvrInboundDecisionCodec codec = new IvrInboundDecisionCodec(providers.decisions());
    private final UUID session = UUID.randomUUID(), subject = UUID.randomUUID(), binding = UUID.randomUUID(), service = UUID.randomUUID();
    private final Instant at = Instant.parse("2026-12-22T00:00:00Z");
    private IvrInboundDecisionCodec.ConfirmationIdentity identity() { return new IvrInboundDecisionCodec.ConfirmationIdentity(session, "a".repeat(64), subject, binding, "INBOUND", "node", "v1", service, subject); }
    private Decision decision() { return new Decision(UUID.randomUUID(), "call", "ACTIVATION_NEXT_ACTION", Action.ENTER_CALLEE, CallerState.ACTIVE, TaskMatch.NONE, "NO_VALID_TASK", 100, at, null, null, null, at, null); }
    @Test void freezesExactConfirmationDecisionAndIdentityProjection() {
        var decision = decision(); var stored = codec.sealConfirmation(decision, identity(), "b".repeat(64));
        assertThat(codec.openConfirmation(stored, identity())).isEqualTo(decision);
        assertThat(IvrInboundDecisionCodec.projection(decision, true)).hasSize(14).containsEntry("purpose", "ACTIVATION_NEXT_ACTION");
        assertThat(stored.snapshot()).doesNotContain("serviceId", "confirmedSubjectId", "accessNumberHmac", "callerNumberHmac");
    }
    @Test void preservesResolveEnvelopeAndPurposeIsolation() {
        var identity = new IvrInboundDecisionCodec.Identity(session, "a".repeat(64), subject, binding, "INBOUND", "node", "v1");
        var resolve = new Decision(UUID.randomUUID(), "call", Action.ENTER_CALLEE, CallerState.ACTIVE, TaskMatch.NONE, "NO_VALID_TASK", 100, at, null, null, null, at, null);
        var stored = codec.seal(resolve, identity, "b".repeat(64));
        assertThat(codec.open(stored, identity)).isEqualTo(resolve);
        assertThatThrownBy(() -> codec.sealConfirmation(resolve, identity(), "b".repeat(64))).isInstanceOf(IvrInboundResolveException.class);
        assertThatThrownBy(() -> codec.seal(decision(), identity, "b".repeat(64))).isInstanceOf(IvrInboundResolveException.class);
        assertThatThrownBy(() -> codec.openConfirmation(stored, identity())).isInstanceOf(IvrInboundResolveException.class);
    }
    @Test void confinesFullCalleeToEncryptedDialPayload() {
        var decision = new Decision(UUID.randomUUID(), "call", "ACTIVATION_NEXT_ACTION", Action.DIAL_TASK_CALLEE, CallerState.ACTIVE, TaskMatch.CLAIMED, "TASK_CLAIMED", 100, at,
                UUID.randomUUID(), 30, at.plusSeconds(20), at, new Task("task", "EVIDENCE_CALL", "123***45", "12345645"));
        var stored = codec.sealConfirmation(decision, identity(), "b".repeat(64));
        assertThat(stored.snapshot()).doesNotContain("12345645", "calleeNumber");
        assertThat(codec.openConfirmation(stored, identity()).task().calleeNumber()).isEqualTo("12345645");
        assertThat(stored.toString()).isEqualTo("Stored[redacted]");
    }
    @Test void rejectsCorruptRowSnapshotHashAndCipherEnvelope() {
        var stored = codec.sealConfirmation(decision(), identity(), "b".repeat(64));
        for (String snapshot : List.of("{}", stored.snapshot().replace("ACTIVATION_NEXT_ACTION", "INBOUND_RESOLVE"), stored.snapshot() + "{}")) {
            var changed = new IvrInboundDecisionCodec.Stored(stored.id(), stored.callId(), stored.sessionId(), stored.fingerprint(), stored.action(), stored.reason(), snapshot, stored.ciphertext(), stored.sha256(), stored.keyVersion(), stored.reservationId(), stored.decidedAt());
            assertThatThrownBy(() -> codec.openConfirmation(changed, identity())).isInstanceOf(IvrInboundResolveException.class);
        }
    }
    @Test void conflictsChangedTrustedIdentityBeforeDisclosure() {
        var stored = codec.sealConfirmation(decision(), identity(), "b".repeat(64));
        for (var changed : List.of(new IvrInboundDecisionCodec.ConfirmationIdentity(session, "a".repeat(64), subject, binding, "INBOUND", "node", "v1", UUID.randomUUID(), subject),
                new IvrInboundDecisionCodec.ConfirmationIdentity(session, "a".repeat(64), subject, binding, "OTHER", "node", "v1", service, subject)))
            assertThatThrownBy(() -> codec.openConfirmation(stored, changed)).isInstanceOfSatisfying(IvrInboundResolveException.class, failure -> assertThat(failure.code()).isEqualTo(IvrInboundResolveException.Code.SESSION_IDENTITY_MISMATCH));
    }
    @Test void replaysOriginalCutoffAndClearsSensitiveBuffers() {
        var buffers = new ArrayList<byte[]>(); var delegate = providers.decisions();
        var observed = new IvrInboundDecisionCodec(new IvrInboundProviders.DecisionCipher() {
            public IvrInboundProviders.Result<IvrInboundProviders.Envelope> seal(byte[] bytes, IvrInboundProviders.Purpose purpose, IvrInboundProviders.DataClass dataClass) { buffers.add(bytes); return delegate.seal(bytes, purpose, dataClass); }
            public IvrInboundProviders.Result<byte[]> open(IvrInboundProviders.Envelope envelope, IvrInboundProviders.Purpose purpose, IvrInboundProviders.DataClass dataClass) {
                var result = delegate.open(envelope, purpose, dataClass); buffers.add(IvrInboundProviders.required(result)); return result;
            }
        });
        var decision = decision(); var stored = observed.sealConfirmation(decision, identity(), "b".repeat(64));
        assertThat(observed.openConfirmation(stored, identity())).isEqualTo(decision);
        for (byte[] buffer : buffers) assertThat(buffer).containsOnly((byte) 0);
    }
}
