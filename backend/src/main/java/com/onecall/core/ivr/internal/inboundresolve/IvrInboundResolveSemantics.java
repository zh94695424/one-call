package com.onecall.core.ivr.internal.inboundresolve;

import com.onecall.core.ivr.internal.inboundresolve.IvrInboundResolveService.*;
import com.onecall.core.ivr.internal.customeroutboundtask.OutboundCallTaskSemantics;
import java.util.Objects;
import java.util.TreeMap;
import java.util.UUID;

public final class IvrInboundResolveSemantics {
    private IvrInboundResolveSemantics() { }
    public record Predicates(boolean trustedCaller, boolean competingCall, boolean unresolvedCall, String activation,
            boolean owned, boolean consent, boolean bindingActive, String accessDenial, boolean taskConflict,
            String taskStatus, boolean expired, String balanceDenial, boolean positiveEntitlement) { }
    public record Selection(Action action, String reason, CallerState callerState, TaskMatch taskMatch) { }
    public static Selection select(Predicates facts) {
        CallerState caller = "SUSPENDED".equals(facts.activation()) ? CallerState.SUSPENDED
                : "ACTIVE".equals(facts.activation()) ? CallerState.ACTIVE : facts.owned() ? CallerState.INACTIVE : CallerState.UNREGISTERED;
        if (!facts.trustedCaller()) return result(Action.REJECT, "CALLER_UNTRUSTED", CallerState.UNREGISTERED, TaskMatch.NONE);
        if (facts.competingCall()) return result(Action.REJECT_CALL_IN_PROGRESS, "CALL_IN_PROGRESS", caller, TaskMatch.NONE);
        if (facts.unresolvedCall()) return result(Action.REJECT, "CALL_STATE_UNRESOLVED", caller, TaskMatch.NONE);
        if (caller == CallerState.SUSPENDED) return result(Action.REJECT_SUSPENDED, "ACTIVATION_SUSPENDED", caller, TaskMatch.NONE);
        if (!"ACTIVE".equals(facts.activation())) return result(Action.GUIDE_ACTIVATION, "ACTIVATION_REQUIRED", caller, TaskMatch.NONE);
        if (!facts.consent()) return result(Action.GUIDE_ACTIVATION, "CONSENT_REQUIRED", caller, TaskMatch.NONE);
        if (!facts.bindingActive()) return result(Action.REJECT, "CALLER_BINDING_REVOKED", caller, TaskMatch.REJECTED);
        if (facts.accessDenial() != null) return result(Action.REJECT, facts.accessDenial(), caller, TaskMatch.REJECTED);
        if (facts.taskConflict()) return result(Action.REJECT, "TASK_CONFLICT", caller, TaskMatch.CONFLICT);
        if (facts.taskStatus() != null && !"PENDING".equals(facts.taskStatus())) return result(Action.REJECT, "TASK_UNAVAILABLE", caller, TaskMatch.REJECTED);
        TaskMatch match = facts.expired() ? TaskMatch.EXPIRED : TaskMatch.NONE;
        if ("NO_AVAILABLE_ENTITLEMENT".equals(facts.balanceDenial())) return result(Action.GUIDE_PURCHASE, "NO_AVAILABLE_ENTITLEMENT", caller, match);
        if (facts.balanceDenial() != null || !facts.positiveEntitlement()) return result(Action.REJECT, "DATA_INTEGRITY", caller, facts.taskStatus() == null ? TaskMatch.NONE : TaskMatch.REJECTED);
        if ("PENDING".equals(facts.taskStatus())) return result(Action.DIAL_TASK_CALLEE, "TASK_CLAIMED", caller, TaskMatch.CLAIMED);
        return result(Action.ENTER_CALLEE, facts.expired() ? "TASK_EXPIRED" : "NO_VALID_TASK", caller, match);
    }
    private static Selection result(Action action, String reason, CallerState caller, TaskMatch match) { return new Selection(action, reason, caller, match); }
    public static void text(String value, int maximum) {
        if (value == null || value.isBlank() || value.codePointCount(0, value.length()) > maximum || value.indexOf(0) >= 0) invalid();
        for (int index = 0; index < value.length(); index++) {
            char character = value.charAt(index);
            if (Character.isHighSurrogate(character)) {
                if (++index >= value.length() || !Character.isLowSurrogate(value.charAt(index))) invalid();
            } else if (Character.isLowSurrogate(character)) invalid();
        }
    }
    public static void validate(Invocation invocation) {
        if (invocation == null || invocation.command() == null || invocation.facts() == null || invocation.traceId() == null) invalid();
        Command command = invocation.command();
        var facts = invocation.facts();
        text(command.callId(), 128); text(command.protocolVersion(), 32);
        if (!"INBOUND_RESOLVE".equals(command.purpose())) invalid();
        if (command.promptVersion() != null) text(command.promptVersion(), 64);
        if (!Objects.equals(command.callId(), facts.callId()) || !Objects.equals(command.protocolVersion(), facts.protocolVersion())
                || !Objects.equals(command.promptVersion(), facts.promptVersion())) throw IvrInboundResolveException.unavailable();
        if (facts.observation() == null || facts.serviceId() == null) throw IvrInboundResolveException.unavailable();
        text(facts.nodeId(), 64); text(facts.entryMode(), 64);
        if (!Objects.equals(facts.canonicalAccessNumber(), normalize(facts.canonicalAccessNumber()))) throw IvrInboundResolveException.unavailable();
        if (facts.observation() == IvrInboundProviders.CallerObservation.TRUSTED) {
            if (!Objects.equals(facts.canonicalCaller(), normalize(facts.canonicalCaller()))) throw IvrInboundResolveException.unavailable();
            if (!java.util.Set.of("MOBILE", "LANDLINE").contains(facts.numberType())) throw IvrInboundResolveException.unavailable();
        } else if (facts.canonicalCaller() != null || facts.numberType() != null) throw IvrInboundResolveException.unavailable();
    }
    public static String normalize(String number) {
        try { return OutboundCallTaskSemantics.normalize(number); }
        catch (RuntimeException failure) { throw IvrInboundResolveException.unavailable(); }
    }
    public static String mask(String number) { return OutboundCallTaskSemantics.mask(normalize(number)); }
    public static String fingerprint(Command command, UUID sessionId, String callerHmac, String accessHmac, UUID subject, UUID binding, String entryMode, String nodeId) {
        var fields = new TreeMap<String, Object>();
        fields.put("purpose", "INBOUND_RESOLVE"); fields.put("protocolVersion", command.protocolVersion());
        fields.put("callId", command.callId()); fields.put("sessionId", sessionId);
        fields.put("callerNumberHmac", callerHmac); fields.put("accessNumberHmac", accessHmac);
        fields.put("subjectId", subject); fields.put("callerBindingId", binding);
        fields.put("entryMode", entryMode); fields.put("nodeId", nodeId);
        return OutboundCallTaskSemantics.sha256(OutboundCallTaskSemantics.canonical(fields));
    }
    private static void invalid() { throw new IvrInboundResolveException(IvrInboundResolveException.Code.IVR_ARGUMENT_INVALID); }
}
