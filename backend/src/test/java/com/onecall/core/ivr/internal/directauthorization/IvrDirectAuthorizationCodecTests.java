package com.onecall.core.ivr.internal.directauthorization;

import com.onecall.archtests.support.TrustedIvrTestProviders;
import com.onecall.core.ivr.internal.inboundresolve.*;
import com.onecall.core.ivr.internal.inboundresolve.IvrInboundResolveService.*;
import java.time.Instant;
import java.util.*;
import org.junit.jupiter.api.Test;
import static org.assertj.core.api.Assertions.*;

class IvrDirectAuthorizationCodecTests {
    private final TrustedIvrTestProviders providers = new TrustedIvrTestProviders();
    private final IvrInboundDecisionCodec codec = new IvrInboundDecisionCodec(providers.decisions());
    private final UUID session = UUID.randomUUID(), subject = UUID.randomUUID(), binding = UUID.randomUUID(), service = UUID.randomUUID();
    private final Instant at = Instant.parse("2026-12-30T00:00:00Z");
    private IvrInboundDecisionCodec.DirectIdentity identity() { return new IvrInboundDecisionCodec.DirectIdentity(session, "a".repeat(64), subject, binding, "PRIMARY", "node", "1", service); }
    private Decision success() { return new Decision(UUID.randomUUID(), "call", "DIRECT_AUTHORIZATION", null, CallerState.ACTIVE, TaskMatch.NONE,
            "DIRECT_AUTHORIZED", 100, at, UUID.randomUUID(), 30, at.plusSeconds(20), at, null, new Authorization("1234567890")); }
    @Test void roundTripsNullActionDirectSuccessInExistingCipherEnvelope() {
        var decision = success(); var stored = codec.sealDirect(decision, identity(), "b".repeat(64));
        assertThat(codec.openDirect(stored, identity())).isEqualTo(decision);
        assertThat(stored.action()).isNull();
        assertThat(IvrInboundDecisionCodec.projection(decision, true)).containsEntry("authorization", Map.of("calleeNumber", "1234567890")).containsEntry("action", null);
    }
    @Test void redactedProjectionOmitsAuthorizationAndAllTaskFields() {
        var decision = success();
        assertThat(IvrInboundDecisionCodec.projection(decision, false)).doesNotContainKey("authorization").containsEntry("task", null);
        assertThat(codec.sealDirect(decision, identity(), "b".repeat(64)).snapshot()).doesNotContain("1234567890", "calleeNumber", "callerNumberHmac");
    }
    @Test void roundTripsEveryPermittedNoDialDecision() {
        var pairs = new LinkedHashMap<String, Action>();
        for (String reason : List.of("CONFIRMATION_NOT_ALLOWED", "CALLER_UNTRUSTED", "CALL_STATE_UNRESOLVED", "ACTIVATION_REQUIRED", "CONSENT_REQUIRED", "ORGANIZATION_INACTIVE", "ACCOUNT_DISABLED", "DATA_INTEGRITY")) pairs.put(reason, Action.REJECT);
        pairs.put("ACTIVATION_SUSPENDED", Action.REJECT_SUSPENDED); pairs.put("CALL_IN_PROGRESS", Action.REJECT_CALL_IN_PROGRESS); pairs.put("NO_AVAILABLE_ENTITLEMENT", Action.GUIDE_PURCHASE);
        pairs.forEach((reason, action) -> {
            var state = action == Action.REJECT_SUSPENDED ? CallerState.SUSPENDED : reason.equals("CALLER_UNTRUSTED") ? CallerState.UNREGISTERED : CallerState.ACTIVE;
            var decision = new Decision(UUID.randomUUID(), "call", "DIRECT_AUTHORIZATION", action, state, TaskMatch.NONE, reason, 0, at, null, null, null, at, null);
            assertThat(codec.openDirect(codec.sealDirect(decision, identity(), "b".repeat(64)), identity())).isEqualTo(decision);
            assertThat(IvrInboundDecisionCodec.projection(decision, true)).doesNotContainKey("authorization");
        });
    }
    @Test void rejectsCrossPurposeAndInvalidDirectShapes() {
        var valid = success();
        for (var action : Action.values()) {
            var invalid = new Decision(valid.decisionId(), "call", "DIRECT_AUTHORIZATION", action, valid.callerState(), TaskMatch.NONE,
                    "DIRECT_AUTHORIZED", 100, at, valid.reservationId(), 30, valid.authorizationExpiresAt(), at, null, valid.authorization());
            assertThatThrownBy(() -> codec.sealDirect(invalid, identity(), "b".repeat(64))).isInstanceOf(IvrInboundResolveException.class);
        }
        var wrong = new Decision(valid.decisionId(), "call", "INBOUND_RESOLVE", null, CallerState.ACTIVE, TaskMatch.NONE, "DIRECT_AUTHORIZED", 100, at, valid.reservationId(), 30, valid.authorizationExpiresAt(), at, null, valid.authorization());
        assertThatThrownBy(() -> codec.seal(wrong, new IvrInboundDecisionCodec.Identity(session, "a".repeat(64), subject, binding, "PRIMARY", "node", "1"), "b".repeat(64))).isInstanceOf(IvrInboundResolveException.class);
        for (String field : List.of("task", "match", "reason", "reservation", "seconds-null", "seconds-zero", "seconds-over", "cutoff-null", "cutoff-equal", "callee", "authorization", "state")) {
            var invalid = new Decision(valid.decisionId(), valid.callId(), valid.purpose(), null, field.equals("state") ? CallerState.INACTIVE : valid.callerState(),
                    field.equals("match") ? TaskMatch.CLAIMED : TaskMatch.NONE, field.equals("reason") ? "NO_VALID_TASK" : valid.reasonCode(), valid.availableRecordingSeconds(), at,
                    field.equals("reservation") ? null : valid.reservationId(), field.equals("seconds-null") ? null : field.equals("seconds-zero") ? 0 : field.equals("seconds-over") ? 101 : 30,
                    field.equals("cutoff-null") ? null : field.equals("cutoff-equal") ? at : valid.authorizationExpiresAt(), at,
                    field.equals("task") ? new Task("task", "EVIDENCE_CALL", "123***90", "1234567890") : null,
                    field.equals("authorization") ? null : field.equals("callee") ? new Authorization("123 4567890") : valid.authorization());
            assertThatThrownBy(() -> codec.sealDirect(invalid, identity(), "b".repeat(64))).as(field).isInstanceOf(IvrInboundResolveException.class);
        }
    }
    @Test void rejectsCipherSnapshotColumnAndIdentityTampering() {
        var stored = codec.sealDirect(success(), identity(), "b".repeat(64));
        var broken = new IvrInboundDecisionCodec.Stored(stored.id(), stored.callId(), stored.sessionId(), stored.fingerprint(), stored.action(), stored.reason(), "{}", stored.ciphertext(), stored.sha256(), stored.keyVersion(), stored.reservationId(), stored.decidedAt());
        assertThatThrownBy(() -> codec.openDirect(broken, identity())).isInstanceOfSatisfying(IvrInboundResolveException.class,
                failure -> assertThat(failure.code()).isEqualTo(IvrInboundResolveException.Code.SERVICE_UNAVAILABLE));
        for (int column = 0; column < 10; column++) {
            var altered = new IvrInboundDecisionCodec.Stored(column == 0 ? UUID.randomUUID() : stored.id(), column == 1 ? "another" : stored.callId(),
                    column == 2 ? UUID.randomUUID() : stored.sessionId(), stored.fingerprint(), column == 3 ? "REJECT" : stored.action(),
                    column == 4 ? "CONFIRMATION_NOT_ALLOWED" : stored.reason(), stored.snapshot(), column == 5 ? stored.ciphertext() + "A" : stored.ciphertext(),
                    column == 6 ? "0".repeat(64) : stored.sha256(), column == 7 ? 0 : stored.keyVersion(),
                    column == 8 ? UUID.randomUUID() : stored.reservationId(), column == 9 ? stored.decidedAt().plusSeconds(1) : stored.decidedAt());
            assertThatThrownBy(() -> codec.openDirect(altered, identity())).isInstanceOfSatisfying(IvrInboundResolveException.class,
                    failure -> assertThat(failure.code()).isEqualTo(IvrInboundResolveException.Code.SERVICE_UNAVAILABLE));
        }
        for (int field = 0; field < 8; field++) {
            var altered = new IvrInboundDecisionCodec.DirectIdentity(field == 0 ? UUID.randomUUID() : session, field == 1 ? "f".repeat(64) : "a".repeat(64),
                    field == 2 ? UUID.randomUUID() : subject, field == 3 ? UUID.randomUUID() : binding, field == 4 ? "OTHER" : "PRIMARY",
                    field == 5 ? "other" : "node", field == 6 ? "2" : "1", field == 7 ? UUID.randomUUID() : service);
            assertThatThrownBy(() -> codec.openDirect(stored, altered)).isInstanceOfSatisfying(IvrInboundResolveException.class,
                    failure -> assertThat(failure.code()).isEqualTo(IvrInboundResolveException.Code.SESSION_IDENTITY_MISMATCH));
        }
        byte[] plaintext = IvrInboundProviders.required(providers.decisions().open(new IvrInboundProviders.Envelope(stored.ciphertext(), stored.keyVersion()), IvrInboundProviders.Purpose.IVR_DECISION, IvrInboundProviders.DataClass.D08));
        try {
            String original = new String(plaintext, java.nio.charset.StandardCharsets.UTF_8);
            for (String invalid : List.of(original + "{}",
                    original.replace("\"decisionId\":", "\"decisionId\":\"" + stored.id() + "\",\"decisionId\":"),
                    original.replace("\"sessionId\":", "\"sessionId\":\"" + session + "\",\"sessionId\":")))
                assertCorrupt(stored, invalid.getBytes(java.nio.charset.StandardCharsets.UTF_8));
            var mapper = tools.jackson.databind.json.JsonMapper.builder().build();
            for (String location : List.of("root", "identity", "decision", "authorization")) {
                var document = mapper.readTree(plaintext);
                var target = location.equals("root") ? document : location.equals("authorization") ? document.get("decision").get("authorization") : document.get(location);
                ((tools.jackson.databind.node.ObjectNode) target).put("unexpectedProtectedField", "fixture-private");
                byte[] alteredPlaintext = mapper.writeValueAsBytes(document);
                try {
                    var envelope = IvrInboundProviders.required(providers.decisions().seal(alteredPlaintext, IvrInboundProviders.Purpose.IVR_DECISION, IvrInboundProviders.DataClass.D08));
                    var altered = new IvrInboundDecisionCodec.Stored(stored.id(), stored.callId(), stored.sessionId(), stored.fingerprint(), stored.action(), stored.reason(),
                            stored.snapshot(), envelope.ciphertext(), stored.sha256(), envelope.keyVersion(), stored.reservationId(), stored.decidedAt());
                    assertThatThrownBy(() -> codec.openDirect(altered, identity())).isInstanceOfSatisfying(IvrInboundResolveException.class,
                            failure -> assertThat(failure.code()).isEqualTo(IvrInboundResolveException.Code.SERVICE_UNAVAILABLE));
                } finally { Arrays.fill(alteredPlaintext, (byte) 0); }
            }
        } finally { Arrays.fill(plaintext, (byte) 0); }
        for (String field : List.of("decisionId", "reservationId", "authorizedRecordingSeconds", "availableRecordingSeconds", "action", "taskMatch", "authorization")) {
            for (String replacement : field.equals("action") ? List.of("[]", "{}", "true", "\"unexpected\"", "1.5") : List.of("null", "[]", "{}", "true", "\"unexpected\"", "1.5")) {
                byte[] original = IvrInboundProviders.required(providers.decisions().open(new IvrInboundProviders.Envelope(stored.ciphertext(), stored.keyVersion()), IvrInboundProviders.Purpose.IVR_DECISION, IvrInboundProviders.DataClass.D08));
                try {
                    var mapper = tools.jackson.databind.json.JsonMapper.builder().build(); var document = mapper.readTree(original);
                    ((tools.jackson.databind.node.ObjectNode) document.get("decision")).set(field, mapper.readTree(replacement));
                    assertCorrupt(stored, mapper.writeValueAsBytes(document));
                } finally { Arrays.fill(original, (byte) 0); }
            }
        }
        var changed = new IvrInboundDecisionCodec.DirectIdentity(session, "a".repeat(64), subject, binding, "PRIMARY", "node", "1", UUID.randomUUID());
        assertThatThrownBy(() -> codec.openDirect(stored, changed)).isInstanceOfSatisfying(IvrInboundResolveException.class,
                failure -> assertThat(failure.code()).isEqualTo(IvrInboundResolveException.Code.SESSION_IDENTITY_MISMATCH));
    }
    @Test void freezesOriginalPayloadAndCutoffAcrossReplay() {
        var decision = success(); var stored = codec.sealDirect(decision, identity(), "b".repeat(64));
        for (int attempt = 0; attempt < 3; attempt++) assertThat(codec.openDirect(stored, identity())).isEqualTo(decision);
        assertThat(codec.openDirect(stored, identity()).authorizationExpiresAt()).isEqualTo(at.plusSeconds(20));
        var cipher = org.mockito.Mockito.spy(providers.decisions()); var observed = new IvrInboundDecisionCodec(cipher);
        var frozen = observed.sealDirect(decision, identity(), "b".repeat(64)); org.mockito.Mockito.clearInvocations(cipher);
        for (int attempt = 0; attempt < 3; attempt++) assertThat(observed.openDirect(frozen, identity())).isEqualTo(decision);
        org.mockito.Mockito.verify(cipher, org.mockito.Mockito.never()).seal(org.mockito.ArgumentMatchers.any(), org.mockito.ArgumentMatchers.any(), org.mockito.ArgumentMatchers.any());
    }
    @Test void preservesResolveAndActivationProjectionCompatibility() {
        for (String purpose : List.of("INBOUND_RESOLVE", "ACTIVATION_NEXT_ACTION")) {
            var old = new Decision(UUID.randomUUID(), "call", purpose, Action.ENTER_CALLEE, CallerState.ACTIVE, TaskMatch.NONE, "NO_VALID_TASK", 100, at, null, null, null, at, null);
            assertThat(old.authorization()).isNull();
            assertThat(IvrInboundDecisionCodec.projection(old, true)).hasSize(14).doesNotContainKey("authorization");
        }
    }
    @Test void redactsRepresentationsAndClearsTransientPlaintext() {
        var buffers = new ArrayList<byte[]>(); var delegate = providers.decisions();
        var observed = new IvrInboundDecisionCodec(new IvrInboundProviders.DecisionCipher() {
            public IvrInboundProviders.Result<IvrInboundProviders.Envelope> seal(byte[] bytes, IvrInboundProviders.Purpose purpose, IvrInboundProviders.DataClass dataClass) { buffers.add(bytes); return delegate.seal(bytes, purpose, dataClass); }
            public IvrInboundProviders.Result<byte[]> open(IvrInboundProviders.Envelope envelope, IvrInboundProviders.Purpose purpose, IvrInboundProviders.DataClass dataClass) {
                var result = delegate.open(envelope, purpose, dataClass); buffers.add(IvrInboundProviders.required(result)); return result;
            }
        });
        var decision = success(); var stored = observed.sealDirect(decision, identity(), "b".repeat(64));
        assertThat(observed.openDirect(stored, identity())).isEqualTo(decision);
        buffers.forEach(buffer -> assertThat(buffer).containsOnly((byte) 0));
        var malformed = new IvrInboundDecisionCodec.Stored(stored.id(), stored.callId(), stored.sessionId(), stored.fingerprint(), stored.action(), stored.reason(), "{}", stored.ciphertext(), stored.sha256(), stored.keyVersion(), stored.reservationId(), stored.decidedAt());
        assertThatThrownBy(() -> observed.openDirect(malformed, identity())).isInstanceOf(IvrInboundResolveException.class);
        buffers.forEach(buffer -> assertThat(buffer).containsOnly((byte) 0));
        assertThat(List.of(decision.toString(), decision.authorization().toString(), stored.toString(), identity().toString()).toString()).doesNotContain("1234567890");
        var captured = new java.util.concurrent.atomic.AtomicReference<byte[]>();
        var failureCodec = new IvrInboundDecisionCodec(new IvrInboundProviders.DecisionCipher() {
            public IvrInboundProviders.Result<IvrInboundProviders.Envelope> seal(byte[] bytes, IvrInboundProviders.Purpose purpose, IvrInboundProviders.DataClass dataClass) {
                captured.set(bytes); assertThat(purpose).isEqualTo(IvrInboundProviders.Purpose.IVR_DECISION); assertThat(dataClass).isEqualTo(IvrInboundProviders.DataClass.D08);
                throw new IllegalStateException("1234567890-private-cipher");
            }
            public IvrInboundProviders.Result<byte[]> open(IvrInboundProviders.Envelope envelope, IvrInboundProviders.Purpose purpose, IvrInboundProviders.DataClass dataClass) { throw new AssertionError("open after failed seal"); }
        });
        assertThatThrownBy(() -> failureCodec.sealDirect(decision, identity(), "b".repeat(64))).isInstanceOfSatisfying(IvrInboundResolveException.class,
                failure -> assertThat(failure.toString()).doesNotContain("1234567890", "private-cipher"));
        assertThat(captured.get()).isNotEmpty().containsOnly((byte) 0);
    }
    private void assertCorrupt(IvrInboundDecisionCodec.Stored stored, byte[] plaintext) {
        try {
            var envelope = IvrInboundProviders.required(providers.decisions().seal(plaintext, IvrInboundProviders.Purpose.IVR_DECISION, IvrInboundProviders.DataClass.D08));
            var altered = new IvrInboundDecisionCodec.Stored(stored.id(), stored.callId(), stored.sessionId(), stored.fingerprint(), stored.action(), stored.reason(), stored.snapshot(), envelope.ciphertext(), stored.sha256(), envelope.keyVersion(), stored.reservationId(), stored.decidedAt());
            assertThatThrownBy(() -> codec.openDirect(altered, identity())).isInstanceOfSatisfying(IvrInboundResolveException.class,
                    failure -> assertThat(failure.code()).isEqualTo(IvrInboundResolveException.Code.SERVICE_UNAVAILABLE));
        } finally { Arrays.fill(plaintext, (byte) 0); }
    }
}
