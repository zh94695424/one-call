package com.onecall.core.ivr.internal.inboundresolve;

import tools.jackson.core.StreamReadFeature;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;
import com.onecall.core.ivr.internal.customeroutboundtask.OutboundCallTaskSemantics;
import com.onecall.core.ivr.internal.inboundresolve.IvrInboundResolveService.*;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.time.Instant;
import java.util.Arrays;
import java.util.Map;
import java.util.TreeMap;
import java.util.UUID;

public final class IvrInboundDecisionCodec {
    public record Identity(UUID sessionId, String callerHmac, UUID subjectId, UUID bindingId, String entryMode, String nodeId, String protocolVersion) {
        @Override public String toString() { return "Identity[redacted]"; }
    }
    public record ConfirmationIdentity(UUID sessionId, String callerHmac, UUID subjectId, UUID bindingId,
            String entryMode, String nodeId, String protocolVersion, UUID serviceId, UUID confirmedSubjectId) {
        @Override public String toString() { return "ConfirmationIdentity[redacted]"; }
    }
    public record DirectIdentity(UUID sessionId, String callerHmac, UUID subjectId, UUID bindingId,
            String entryMode, String nodeId, String protocolVersion, UUID serviceId) {
        @Override public String toString() { return "DirectIdentity[redacted]"; }
    }
    public record Stored(UUID id, String callId, UUID sessionId, String fingerprint, String action, String reason,
            String snapshot, String ciphertext, String sha256, int keyVersion, UUID reservationId, Instant decidedAt) {
        @Override public String toString() { return "Stored[redacted]"; }
    }
    private final IvrInboundProviders.DecisionCipher cipher;
    private final JsonMapper mapper = JsonMapper.builder().enable(StreamReadFeature.STRICT_DUPLICATE_DETECTION).build();
    public IvrInboundDecisionCodec(IvrInboundProviders.DecisionCipher cipher) { this.cipher = cipher; }
    public static Map<String, Object> projection(Decision decision, boolean internal) {
        if (decision == null || !java.util.Set.of("INBOUND_RESOLVE", "ACTIVATION_NEXT_ACTION", "DIRECT_AUTHORIZATION").contains(decision.purpose()))
            throw IvrInboundResolveException.unavailable();
        var result = new TreeMap<String, Object>();
        result.put("decisionId", decision.decisionId().toString()); result.put("callId", decision.callId()); result.put("purpose", decision.purpose());
        result.put("action", decision.action() == null ? null : decision.action().name()); result.put("callerState", decision.callerState().name()); result.put("taskMatch", decision.taskMatch().name());
        result.put("reasonCode", decision.reasonCode()); result.put("availableRecordingSeconds", decision.availableRecordingSeconds());
        result.put("balanceAsOf", decision.balanceAsOf().toString()); result.put("reservationId", decision.reservationId() == null ? null : decision.reservationId().toString());
        result.put("authorizedRecordingSeconds", decision.authorizedRecordingSeconds()); result.put("authorizationExpiresAt", decision.authorizationExpiresAt() == null ? null : decision.authorizationExpiresAt().toString());
        result.put("decisionAt", decision.decisionAt().toString());
        Map<String, Object> task = null;
        if (decision.task() != null) {
            task = new TreeMap<>(); task.put("taskId", decision.task().taskId()); task.put("businessType", decision.task().businessType()); task.put("calleeMasked", decision.task().calleeMasked());
            if (internal && decision.action() == Action.DIAL_TASK_CALLEE) task.put("calleeNumber", decision.task().calleeNumber());
        }
        result.put("task", task);
        if (internal && decision.authorization() != null) result.put("authorization", Map.of("calleeNumber", decision.authorization().calleeNumber()));
        return result;
    }
    private static Map<String, Object> identity(Identity identity) {
        var result = new TreeMap<String, Object>();
        result.put("sessionId", identity.sessionId()); result.put("callerNumberHmac", identity.callerHmac()); result.put("subjectId", identity.subjectId());
        result.put("callerBindingId", identity.bindingId()); result.put("entryMode", identity.entryMode()); result.put("nodeId", identity.nodeId()); result.put("protocolVersion", identity.protocolVersion());
        return result;
    }
    public Stored seal(Decision decision, Identity identity, String fingerprint) {
        return seal(decision, identity.sessionId(), identity(identity), fingerprint, "INBOUND_RESOLVE");
    }
    public Stored sealConfirmation(Decision decision, ConfirmationIdentity identity, String fingerprint) {
        return seal(decision, identity.sessionId(), identity(identity), fingerprint, "ACTIVATION_NEXT_ACTION");
    }
    public Stored sealDirect(Decision decision, DirectIdentity identity, String fingerprint) {
        return seal(decision, identity.sessionId(), identity(identity), fingerprint, "DIRECT_AUTHORIZATION");
    }
    private static Map<String, Object> identity(DirectIdentity identity) {
        var result = identity(new Identity(identity.sessionId(), identity.callerHmac(), identity.subjectId(),
                identity.bindingId(), identity.entryMode(), identity.nodeId(), identity.protocolVersion()));
        result.put("serviceId", identity.serviceId());
        return result;
    }
    private static Map<String, Object> identity(ConfirmationIdentity identity) {
        var result = identity(new Identity(identity.sessionId(), identity.callerHmac(), identity.subjectId(),
                identity.bindingId(), identity.entryMode(), identity.nodeId(), identity.protocolVersion()));
        result.put("serviceId", identity.serviceId()); result.put("confirmedSubjectId", identity.confirmedSubjectId());
        return result;
    }
    private Stored seal(Decision decision, UUID sessionId, Map<String, Object> identity, String fingerprint, String purpose) {
        validate(decision, purpose);
        String snapshot = OutboundCallTaskSemantics.canonical(projection(decision, false));
        byte[] plaintext = OutboundCallTaskSemantics.canonical(Map.of("identity", identity, "decision", projection(decision, true))).getBytes(StandardCharsets.UTF_8);
        byte[] opened = null;
        try {
            if (plaintext.length > 16384) throw IvrInboundResolveException.unavailable();
            var envelope = IvrInboundProviders.required(cipher.seal(plaintext, IvrInboundProviders.Purpose.IVR_DECISION, IvrInboundProviders.DataClass.D08));
            envelope(envelope);
            opened = IvrInboundProviders.required(cipher.open(envelope, IvrInboundProviders.Purpose.IVR_DECISION, IvrInboundProviders.DataClass.D08));
            if (!MessageDigest.isEqual(plaintext, opened)) throw IvrInboundResolveException.unavailable();
            return new Stored(decision.decisionId(), decision.callId(), sessionId, fingerprint, decision.action() == null ? null : decision.action().name(), decision.reasonCode(), snapshot, envelope.ciphertext(), OutboundCallTaskSemantics.sha256(snapshot), envelope.keyVersion(), decision.reservationId(), decision.decisionAt());
        } catch (RuntimeException failure) { throw IvrInboundResolveException.unavailable(); }
        finally { Arrays.fill(plaintext, (byte) 0); if (opened != null) Arrays.fill(opened, (byte) 0); }
    }
    public Decision open(Stored stored, Identity identity) {
        return open(stored, identity.sessionId(), identity(identity), "INBOUND_RESOLVE");
    }
    public Decision openConfirmation(Stored stored, ConfirmationIdentity identity) {
        return open(stored, identity.sessionId(), identity(identity), "ACTIVATION_NEXT_ACTION");
    }
    public Decision openDirect(Stored stored, DirectIdentity identity) {
        return open(stored, identity.sessionId(), identity(identity), "DIRECT_AUTHORIZATION");
    }
    private Decision open(Stored stored, UUID sessionId, Map<String, Object> identity, String purpose) {
        byte[] opened = null;
        try {
            var envelope = new IvrInboundProviders.Envelope(stored.ciphertext(), stored.keyVersion());
            envelope(envelope);
            opened = IvrInboundProviders.required(cipher.open(envelope, IvrInboundProviders.Purpose.IVR_DECISION, IvrInboundProviders.DataClass.D08));
            if (opened.length > 16384) throw IvrInboundResolveException.unavailable();
            JsonNode document;
            try (var parser = mapper.createParser(opened)) {
                document = mapper.readTree(parser);
                if (parser.nextToken() != null) throw IvrInboundResolveException.unavailable();
            }
            if (document.size() != 2 || document.get("identity") == null || !document.get("identity").isObject()) throw IvrInboundResolveException.unavailable();
            JsonNode storedIdentity = document.get("identity");
            JsonNode expectedIdentity = mapper.valueToTree(identity);
            if (!"INBOUND_RESOLVE".equals(purpose) && !sameShape(storedIdentity, expectedIdentity)) throw IvrInboundResolveException.unavailable();
            if (!expectedIdentity.equals(storedIdentity)) {
                if (!"INBOUND_RESOLVE".equals(purpose)) throw IvrInboundResolveException.conflict();
                throw IvrInboundResolveException.unavailable();
            }
            JsonNode wire = document.get("decision");
            if (wire == null || !wire.isObject()) throw IvrInboundResolveException.unavailable();
            if (!wire.has("purpose") || !wire.get("purpose").isString() || !purpose.equals(wire.get("purpose").asString()))
                throw IvrInboundResolveException.unavailable();
            JsonNode task = wire.get("task");
            Task decodedTask = task == null || task.isNull() ? null : new Task(task.get("taskId").asString(), task.get("businessType").asString(), task.get("calleeMasked").asString(), task.has("calleeNumber") ? task.get("calleeNumber").asString() : null);
            Authorization authorization = wire.has("authorization") ? new Authorization(wire.get("authorization").get("calleeNumber").asString()) : null;
            Decision decision = new Decision(UUID.fromString(wire.get("decisionId").asString()), wire.get("callId").asString(), purpose, wire.get("action").isNull() ? null : Action.valueOf(wire.get("action").asString()), CallerState.valueOf(wire.get("callerState").asString()), TaskMatch.valueOf(wire.get("taskMatch").asString()), wire.get("reasonCode").asString(), wire.get("availableRecordingSeconds").asInt(), Instant.parse(wire.get("balanceAsOf").asString()), nullableUuid(wire.get("reservationId")), wire.get("authorizedRecordingSeconds").isNull() ? null : wire.get("authorizedRecordingSeconds").asInt(), nullableInstant(wire.get("authorizationExpiresAt")), Instant.parse(wire.get("decisionAt").asString()), decodedTask, authorization);
            validate(decision, purpose);
            String snapshot = OutboundCallTaskSemantics.canonical(projection(decision, false));
            if (!mapper.valueToTree(projection(decision, true)).equals(wire) || !mapper.readTree(snapshot).equals(mapper.readTree(stored.snapshot()))
                    || !OutboundCallTaskSemantics.sha256(snapshot).equals(stored.sha256()) || !decision.decisionId().equals(stored.id())
                    || !decision.callId().equals(stored.callId()) || !sessionId.equals(stored.sessionId())
                    || !java.util.Objects.equals(decision.action() == null ? null : decision.action().name(), stored.action()) || !decision.reasonCode().equals(stored.reason())
                    || !java.util.Objects.equals(decision.reservationId(), stored.reservationId()) || !decision.decisionAt().equals(stored.decidedAt())) throw IvrInboundResolveException.unavailable();
            return decision;
        } catch (IvrInboundResolveException failure) {
            if (!"INBOUND_RESOLVE".equals(purpose) && failure.code() == IvrInboundResolveException.Code.SESSION_IDENTITY_MISMATCH) throw failure;
            throw IvrInboundResolveException.unavailable();
        } catch (Exception failure) { throw IvrInboundResolveException.unavailable(); }
        finally { if (opened != null) Arrays.fill(opened, (byte) 0); }
    }
    private static UUID nullableUuid(JsonNode value) { return value.isNull() ? null : UUID.fromString(value.asString()); }
    private static Instant nullableInstant(JsonNode value) { return value.isNull() ? null : Instant.parse(value.asString()); }
    private static void envelope(IvrInboundProviders.Envelope envelope) {
        if (envelope.keyVersion() < 1 || envelope.ciphertext() == null || !envelope.ciphertext().matches("v1\\.[A-Za-z0-9._:/-]+\\.[A-Za-z0-9_-]+")) throw IvrInboundResolveException.unavailable();
    }
    private static boolean sameShape(JsonNode actual, JsonNode expected) {
        if (!actual.isObject() || actual.size() != expected.size()) return false;
        for (var entry : expected.properties()) {
            String name = entry.getKey();
            JsonNode actualValue = actual.get(name);
            JsonNode expectedValue = entry.getValue();
            if (actualValue == null || !(expectedValue.isNull() ? actualValue.isNull() : expectedValue.isString() && actualValue.isString())) return false;
            if (actualValue.isString() && java.util.Set.of("sessionId", "subjectId", "callerBindingId", "serviceId", "confirmedSubjectId").contains(name)) {
                try { if (!UUID.fromString(actualValue.asString()).toString().equals(actualValue.asString())) return false; }
                catch (IllegalArgumentException malformed) { return false; }
            }
        }
        return actual.properties().stream().allMatch(entry -> expected.has(entry.getKey()));
    }
    private static void validate(Decision decision, String purpose) {
        if ("DIRECT_AUTHORIZATION".equals(purpose)) { validateDirect(decision); return; }
        if (decision == null || decision.decisionId() == null || decision.action() == null || decision.callerState() == null || decision.taskMatch() == null
                || decision.authorization() != null || !purpose.equals(decision.purpose()) || decision.reasonCode() == null || decision.balanceAsOf() == null || decision.decisionAt() == null || decision.availableRecordingSeconds() < 0) throw IvrInboundResolveException.unavailable();
        IvrInboundResolveSemantics.text(decision.callId(), 128);
        var reasons = switch (decision.action()) {
            case GUIDE_ACTIVATION -> java.util.Set.of("ACTIVATION_REQUIRED", "CONSENT_REQUIRED");
            case DIAL_TASK_CALLEE -> java.util.Set.of("TASK_CLAIMED");
            case ENTER_CALLEE -> java.util.Set.of("NO_VALID_TASK", "TASK_EXPIRED");
            case GUIDE_PURCHASE -> java.util.Set.of("NO_AVAILABLE_ENTITLEMENT");
            case REJECT_SUSPENDED -> java.util.Set.of("ACTIVATION_SUSPENDED");
            case REJECT_CALL_IN_PROGRESS -> java.util.Set.of("CALL_IN_PROGRESS");
            case REJECT -> java.util.Set.of("CALLER_UNTRUSTED", "CALL_STATE_UNRESOLVED", "CALLER_BINDING_REVOKED",
                    "TASK_ACCESS_REVOKED", "ORGANIZATION_INACTIVE", "WORKSPACE_ACCESS_REVOKED", "ACCOUNT_DISABLED",
                    "TASK_CONFLICT", "TASK_UNAVAILABLE", "DATA_INTEGRITY");
        };
        if (!reasons.contains(decision.reasonCode()) && !("ACTIVATION_NEXT_ACTION".equals(purpose)
                && decision.action() == Action.REJECT && "CONFIRMATION_NOT_ALLOWED".equals(decision.reasonCode())))
            throw IvrInboundResolveException.unavailable();
        if (decision.action() == Action.REJECT_SUSPENDED && decision.callerState() != CallerState.SUSPENDED
                || decision.action() == Action.REJECT_CALL_IN_PROGRESS && decision.taskMatch() != TaskMatch.NONE
                || decision.action() == Action.GUIDE_ACTIVATION && decision.taskMatch() != TaskMatch.NONE
                || "CALLER_UNTRUSTED".equals(decision.reasonCode()) && (decision.callerState() != CallerState.UNREGISTERED
                    || decision.taskMatch() != TaskMatch.NONE || decision.task() != null || decision.availableRecordingSeconds() != 0)
                || "TASK_CONFLICT".equals(decision.reasonCode()) && decision.taskMatch() != TaskMatch.CONFLICT
                || "TASK_EXPIRED".equals(decision.reasonCode()) && decision.taskMatch() != TaskMatch.EXPIRED)
            throw IvrInboundResolveException.unavailable();
        if (decision.task() != null) {
            IvrInboundResolveSemantics.text(decision.task().taskId(),128);
            IvrInboundResolveSemantics.text(decision.task().businessType(),64);
            IvrInboundResolveSemantics.text(decision.task().calleeMasked(),64);
        }
        boolean dial = decision.action() == Action.DIAL_TASK_CALLEE;
        if (dial) {
            if (decision.callerState() != CallerState.ACTIVE || decision.taskMatch() != TaskMatch.CLAIMED
                    || decision.availableRecordingSeconds() <= 0 || decision.reservationId() == null || decision.authorizedRecordingSeconds() == null || decision.authorizedRecordingSeconds() <= 0
                    || decision.authorizedRecordingSeconds() > decision.availableRecordingSeconds()
                    || decision.authorizationExpiresAt() == null || !decision.authorizationExpiresAt().isAfter(decision.balanceAsOf()) || decision.task() == null || decision.task().calleeNumber() == null
                    || !normalizeCallee(decision.task().calleeNumber())) throw IvrInboundResolveException.unavailable();
        } else if (decision.reservationId() != null || decision.authorizedRecordingSeconds() != null || decision.authorizationExpiresAt() != null
                || decision.task() != null && decision.task().calleeNumber() != null) throw IvrInboundResolveException.unavailable();
    }
    private static void validateDirect(Decision decision) {
        if (decision == null || !"DIRECT_AUTHORIZATION".equals(decision.purpose()) || decision.decisionId() == null
                || decision.callerState() == null || decision.taskMatch() != TaskMatch.NONE || decision.task() != null
                || decision.balanceAsOf() == null || decision.decisionAt() == null || decision.availableRecordingSeconds() < 0)
            throw IvrInboundResolveException.unavailable();
        IvrInboundResolveSemantics.text(decision.callId(), 128);
        if (decision.action() == null) {
            if (!"DIRECT_AUTHORIZED".equals(decision.reasonCode()) || decision.callerState() != CallerState.ACTIVE
                    || decision.authorization() == null || decision.authorization().calleeNumber() == null
                    || !normalizeCallee(decision.authorization().calleeNumber()) || decision.authorization().calleeNumber().length() > 64
                    || decision.reservationId() == null || decision.authorizedRecordingSeconds() == null
                    || decision.authorizedRecordingSeconds() <= 0 || decision.authorizedRecordingSeconds() > decision.availableRecordingSeconds()
                    || decision.authorizationExpiresAt() == null || !decision.authorizationExpiresAt().isAfter(decision.balanceAsOf()))
                throw IvrInboundResolveException.unavailable();
            return;
        }
        var reasons = switch (decision.action()) {
            case REJECT -> java.util.Set.of("CONFIRMATION_NOT_ALLOWED", "CALLER_UNTRUSTED", "CALL_STATE_UNRESOLVED", "ACTIVATION_REQUIRED", "CONSENT_REQUIRED", "ORGANIZATION_INACTIVE", "ACCOUNT_DISABLED", "DATA_INTEGRITY");
            case REJECT_SUSPENDED -> java.util.Set.of("ACTIVATION_SUSPENDED");
            case REJECT_CALL_IN_PROGRESS -> java.util.Set.of("CALL_IN_PROGRESS");
            case GUIDE_PURCHASE -> java.util.Set.of("NO_AVAILABLE_ENTITLEMENT");
            default -> java.util.Set.<String>of();
        };
        if (!reasons.contains(decision.reasonCode()) || decision.authorization() != null || decision.reservationId() != null
                || decision.authorizedRecordingSeconds() != null || decision.authorizationExpiresAt() != null
                || decision.action() == Action.REJECT_SUSPENDED && decision.callerState() != CallerState.SUSPENDED
                || "CALLER_UNTRUSTED".equals(decision.reasonCode()) && (decision.callerState() != CallerState.UNREGISTERED || decision.availableRecordingSeconds() != 0))
            throw IvrInboundResolveException.unavailable();
    }
    private static boolean normalizeCallee(String value) { return value.equals(IvrInboundResolveSemantics.normalize(value)); }
}
