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
        var callerless = new IvrInboundDecisionCodec.ConfirmationIdentity(session, null, null, null, "INBOUND", "node", "v1", service, null);
        var callerlessStored = codec.sealConfirmation(decision, callerless, "b".repeat(64));
        assertThat(codec.openConfirmation(callerlessStored, callerless)).isEqualTo(decision);
    }
    @Test void preservesResolveEnvelopeAndPurposeIsolation() {
        var identity = new IvrInboundDecisionCodec.Identity(UUID.fromString("00000000-0000-0000-0000-000000000001"), "a".repeat(64), UUID.fromString("00000000-0000-0000-0000-000000000002"), UUID.fromString("00000000-0000-0000-0000-000000000003"), "INBOUND", "node", "v1");
        var resolve = new Decision(UUID.fromString("00000000-0000-0000-0000-000000000004"), "call", Action.ENTER_CALLEE, CallerState.ACTIVE, TaskMatch.NONE, "NO_VALID_TASK", 100, at, null, null, null, at, null);
        var stored = codec.seal(resolve, identity, "b".repeat(64));
        assertThat(codec.open(stored, identity)).isEqualTo(resolve);
        String snapshot = "{\"action\":\"ENTER_CALLEE\",\"authorizationExpiresAt\":null,\"authorizedRecordingSeconds\":null,\"availableRecordingSeconds\":100,\"balanceAsOf\":\"2026-12-22T00:00:00Z\",\"callId\":\"call\",\"callerState\":\"ACTIVE\",\"decisionAt\":\"2026-12-22T00:00:00Z\",\"decisionId\":\"00000000-0000-0000-0000-000000000004\",\"purpose\":\"INBOUND_RESOLVE\",\"reasonCode\":\"NO_VALID_TASK\",\"reservationId\":null,\"task\":null,\"taskMatch\":\"NONE\"}";
        String storedIdentity = "{\"callerBindingId\":\"00000000-0000-0000-0000-000000000003\",\"callerNumberHmac\":\"aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa\",\"entryMode\":\"INBOUND\",\"nodeId\":\"node\",\"protocolVersion\":\"v1\",\"sessionId\":\"00000000-0000-0000-0000-000000000001\",\"subjectId\":\"00000000-0000-0000-0000-000000000002\"}";
        assertThat(stored.snapshot()).isEqualTo(snapshot);
        byte[] plaintext = IvrInboundProviders.required(providers.decisions().open(new IvrInboundProviders.Envelope(stored.ciphertext(), stored.keyVersion()), IvrInboundProviders.Purpose.IVR_DECISION, IvrInboundProviders.DataClass.D08));
        try { assertThat(plaintext).isEqualTo(("{\"decision\":" + snapshot + ",\"identity\":" + storedIdentity + "}").getBytes(java.nio.charset.StandardCharsets.UTF_8)); }
        finally { Arrays.fill(plaintext, (byte) 0); }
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
        var delegate = providers.decisions();
        for (String mutation : List.of("missing", "empty", "null", "array", "boolean", "number", "object", "uuid", "extra",
                "callerNumberHmac", "subjectId", "callerBindingId", "confirmedSubjectId")) {
            var malformed = new IvrInboundDecisionCodec(new IvrInboundProviders.DecisionCipher() {
                public IvrInboundProviders.Result<IvrInboundProviders.Envelope> seal(byte[] bytes, IvrInboundProviders.Purpose purpose, IvrInboundProviders.DataClass dataClass) { return delegate.seal(bytes, purpose, dataClass); }
                public IvrInboundProviders.Result<byte[]> open(IvrInboundProviders.Envelope envelope, IvrInboundProviders.Purpose purpose, IvrInboundProviders.DataClass dataClass) {
                    var opened = IvrInboundProviders.required(delegate.open(envelope, purpose, dataClass));
                    String json = new String(opened, java.nio.charset.StandardCharsets.UTF_8);
                    json = switch (mutation) {
                        case "missing" -> json.replace("\"nodeId\":\"node\",", "");
                        case "empty" -> json.replaceAll("\"identity\":\\{[^}]+}", "\"identity\":{}");
                        case "null" -> json.replaceAll("\"identity\":\\{[^}]+}", "\"identity\":null");
                        case "array" -> json.replace("\"nodeId\":\"node\"", "\"nodeId\":[]");
                        case "boolean" -> json.replace("\"nodeId\":\"node\"", "\"nodeId\":true");
                        case "number" -> json.replace("\"nodeId\":\"node\"", "\"nodeId\":1");
                        case "object" -> json.replace("\"nodeId\":\"node\"", "\"nodeId\":{}");
                        case "uuid" -> json.replace(identity().serviceId().toString(), "not-a-uuid");
                        case "callerNumberHmac", "subjectId", "callerBindingId", "confirmedSubjectId" -> json.replaceAll("\"" + mutation + "\":\"[^\"]+\"", "\"" + mutation + "\":null");
                        default -> json.replace("\"nodeId\":\"node\",", "\"nodeId\":\"node\",\"extra\":\"x\",");
                    };
                    Arrays.fill(opened, (byte) 0);
                    return new IvrInboundProviders.Available<>(json.getBytes(java.nio.charset.StandardCharsets.UTF_8));
                }
            });
            var malformedStored = codec.sealConfirmation(decision(), identity(), "b".repeat(64));
            assertThatThrownBy(() -> malformed.openConfirmation(malformedStored, identity())).isInstanceOfSatisfying(IvrInboundResolveException.class,
                    failure -> {
                        assertThat(failure.code()).isEqualTo(IvrInboundResolveException.Code.SERVICE_UNAVAILABLE);
                        assertThat(failure.code().status()).isEqualTo(503);
                    });
        }
    }
    @Test void conflictsChangedTrustedIdentityBeforeDisclosure() {
        var stored = codec.sealConfirmation(decision(), identity(), "b".repeat(64));
        for (var changed : List.of(new IvrInboundDecisionCodec.ConfirmationIdentity(session, "a".repeat(64), subject, binding, "INBOUND", "node", "v1", UUID.randomUUID(), subject),
                new IvrInboundDecisionCodec.ConfirmationIdentity(session, "a".repeat(64), subject, binding, "OTHER", "node", "v1", service, subject)))
            assertThatThrownBy(() -> codec.openConfirmation(stored, changed)).isInstanceOfSatisfying(IvrInboundResolveException.class, failure -> {
                assertThat(failure.code()).isEqualTo(IvrInboundResolveException.Code.SESSION_IDENTITY_MISMATCH);
                assertThat(failure.code().status()).isEqualTo(409);
            });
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
