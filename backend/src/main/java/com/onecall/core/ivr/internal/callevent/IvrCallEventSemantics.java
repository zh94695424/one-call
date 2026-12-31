package com.onecall.core.ivr.internal.callevent;

import com.onecall.core.ivr.internal.activationconfirm.IvrActivationConfirmSemantics;
import com.onecall.core.ivr.internal.inboundresolve.IvrInboundResolveException;
import com.onecall.core.ivr.internal.inboundresolve.IvrInboundResolveException.Code;
import com.onecall.core.ivr.internal.inboundresolve.IvrInboundResolveSemantics;
import com.onecall.core.ivr.internal.callevent.IvrCallEventService.*;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.time.Instant;
import java.time.OffsetDateTime;
import java.util.*;

public final class IvrCallEventSemantics {
    private IvrCallEventSemantics() { }
    public static final List<String> EVENTS = List.of("CALLER_LEG_ANSWERED", "CALLEE_LEG_RINGING", "CALLEE_LEG_ANSWERED",
            "BRIDGE_STARTED", "RECORDING_STARTED", "RECORDING_ENDED", "CALL_TERMINATED", "CALL_TERMINATION_UNKNOWN",
            "CALL_TERMINAL_RECONCILED", "OUTBOUND_NOT_STARTED", "CALL_HEARTBEAT");
    public static final List<String> END_REASONS = List.of("CALLER_HANGUP_AFTER_BRIDGE", "CALLEE_HANGUP_AFTER_BRIDGE",
            "RECORDING_LIMIT_REACHED", "CALLER_HANGUP_BEFORE_BRIDGE", "CALLEE_BUSY", "CALLEE_NO_ANSWER", "CALLEE_REJECTED",
            "B_LEG_FAILED", "BRIDGE_FAILED");
    public static final Set<String> PROCESSING_REASONS = Set.of("LEG_UNKNOWN", "SEQUENCE_CONFLICT", "CONTRADICTORY_FACT",
            "CALL_TERMINAL", "ALREADY_TERMINAL", "AUTHORIZATION_NOT_EXPIRED", "OUTBOUND_ALREADY_STARTED",
            "USE_RECONCILIATION_EVENT", "NOT_UNKNOWN", "HEARTBEAT_IGNORED");
    private static final Set<String> TERMINAL_FIELDS = Set.of("authoritativeRecordingSeconds", "bridgedAt", "calleeLegAnsweredAt",
            "calleeLegId", "calleeLegOutcome", "calleeLegStartedAt", "callerLegAnsweredAt", "callerLegId", "callerLegOutcome",
            "endReason", "recordingEndedAt", "recordingStartedAt");
    private static final Set<String> TIMES = Set.of("bridgedAt", "calleeLegAnsweredAt", "calleeLegStartedAt",
            "callerLegAnsweredAt", "recordingEndedAt", "recordingStartedAt");
    public record Leg(UUID id, String legId, String role, String state, Instant startedAt, Instant answeredAt,
            Instant endedAt, String endReason, long revision) {
        @Override public String toString() { return "Leg[redacted]"; }
    }
    public record State(String status, Instant startedAt, Instant bridgedAt, Instant recordingStartedAt,
            Instant recordingEndedAt, Instant endedAt, Integer seconds, String endReason, long revision, List<Leg> legs) {
        public State { legs = List.copyOf(legs); }
        @Override public String toString() { return "State[redacted]"; }
    }
    public record Proposal(String status, String reason, State state, boolean terminal, boolean unknown) {
        @Override public String toString() { return "Proposal[redacted]"; }
    }
    public static IvrInboundResolveException argument() { return new IvrInboundResolveException(Code.IVR_ARGUMENT_INVALID); }
    public static void text(String value, int maximum) { IvrInboundResolveSemantics.text(value, maximum); }
    public static Instant instant(String value) {
        try {
            if (value == null || !value.matches("[0-9]{4}-[0-9]{2}-[0-9]{2}T[0-9]{2}:[0-9]{2}:[0-9]{2}(?:\\.[0-9]{1,9})?(?:Z|\\+00:00)"))
                throw new IllegalArgumentException();
            var parsed = OffsetDateTime.parse(value);
            if (parsed.getYear() < 1 || parsed.getNano() % 1000 != 0) throw new IllegalArgumentException();
            return parsed.toInstant();
        } catch (RuntimeException failure) { throw new IvrInboundResolveException(Code.VALIDATION_FAILED); }
    }
    public static String route(String context, String uri, String servletPath) {
        String suffix = "/events";
        if (uri == null || servletPath == null || !uri.endsWith(suffix) || !servletPath.endsWith(suffix)) return null;
        return IvrActivationConfirmSemantics.route(context,
                uri.substring(0, uri.length() - suffix.length()) + IvrActivationConfirmSemantics.SUFFIX,
                servletPath.substring(0, servletPath.length() - suffix.length()) + IvrActivationConfirmSemantics.SUFFIX);
    }
    public static Command validate(Command command) {
        if (command == null) throw argument();
        text(command.eventId(), 128);
        if (!EVENTS.contains(command.eventType())) throw argument();
        boolean legEvent = EVENTS.indexOf(command.eventType()) < 3;
        if (legEvent != (command.legId() != null)) throw argument();
        if (command.legId() != null) text(command.legId(), 64);
        if (command.sequenceNo() != null && command.sequenceNo() < 1) throw new IvrInboundResolveException(Code.VALIDATION_FAILED);
        if (command.occurredAt() == null || command.occurredAt().getNano() % 1000 != 0) throw new IvrInboundResolveException(Code.VALIDATION_FAILED);
        var payload = new TreeMap<String, Object>(command.payload());
        Set<String> allowed;
        Set<String> required;
        switch (command.eventType()) {
            case "BRIDGE_STARTED" -> { allowed = Set.of("calleeLegId", "callerLegId"); required = allowed; }
            case "CALL_TERMINATED", "CALL_TERMINAL_RECONCILED" -> {
                allowed = new HashSet<>(TERMINAL_FIELDS);
                required = new HashSet<>(Set.of("authoritativeRecordingSeconds", "callerLegId", "callerLegOutcome", "endReason"));
                if (command.eventType().equals("CALL_TERMINAL_RECONCILED")) {
                    allowed.add("resolvesUnknownEventId"); required.add("resolvesUnknownEventId");
                }
            }
            case "CALL_TERMINATION_UNKNOWN" -> { allowed = Set.of("reasonCode"); required = allowed; }
            case "OUTBOUND_NOT_STARTED" -> { allowed = Set.of("reasonCode", "reservationId"); required = Set.of("reasonCode"); }
            default -> { allowed = Set.of(); required = Set.of(); }
        }
        if (!allowed.containsAll(payload.keySet()) || !payload.keySet().containsAll(required)) throw argument();
        for (var entry : payload.entrySet()) {
            String key = entry.getKey(); Object value = entry.getValue();
            if (key.equals("authoritativeRecordingSeconds")) {
                if (!(value instanceof Integer units) || units < 0) throw argument();
            } else {
                if (!(value instanceof String string)) throw argument();
                if (TIMES.contains(key)) payload.put(key, instant(string).toString());
                else {
                    text(string, key.equals("resolvesUnknownEventId") ? 128 : 64);
                    if (key.equals("reservationId")) {
                        try { if (!UUID.fromString(string).toString().equals(string)) throw argument(); }
                        catch (IllegalArgumentException failure) { throw argument(); }
                    }
                    if (key.endsWith("Outcome") && !Set.of("ENDED", "FAILED").contains(string)) throw argument();
                    if (key.equals("endReason") && !END_REASONS.contains(string)) throw argument();
                }
            }
        }
        if (payload.containsKey("callerLegId") && Objects.equals(payload.get("callerLegId"), payload.get("calleeLegId"))) throw argument();
        if (command.eventType().equals("CALL_TERMINATION_UNKNOWN") && !"LINE_OUTCOME_UNKNOWN".equals(payload.get("reasonCode"))) throw argument();
        if (command.eventType().equals("OUTBOUND_NOT_STARTED") && !"AUTHORIZATION_EXPIRED".equals(payload.get("reasonCode"))) throw argument();
        if (command.eventType().equals("CALL_TERMINATED") || command.eventType().equals("CALL_TERMINAL_RECONCILED")) {
            if (!payload.containsKey("calleeLegId") && payload.keySet().stream().anyMatch(key -> key.startsWith("calleeLeg"))) throw argument();
            if (payload.containsKey("calleeLegId") != payload.containsKey("calleeLegOutcome")) throw argument();
        }
        return new Command(command.eventId(), command.eventType(), command.legId(), command.sequenceNo(), command.occurredAt(), payload);
    }
    public static void validate(Invocation invocation) {
        if (invocation == null || invocation.traceId() == null || invocation.verified() == null) throw IvrInboundResolveException.unavailable();
        validate(invocation.command()); text(invocation.callId(), 128);
        var verified = invocation.verified();
        if (verified.serviceId() == null || verified.sessionId() == null || verified.attestation() == null) throw IvrInboundResolveException.unavailable();
        try { text(verified.callId(), 128); text(verified.nodeId(), 64); text(verified.protocolVersion(), 32); }
        catch (RuntimeException failure) { throw IvrInboundResolveException.unavailable(); }
        if (!invocation.callId().equals(verified.callId())) throw new IvrInboundResolveException(Code.FORBIDDEN);
        if (invocation.command().eventType().equals("OUTBOUND_NOT_STARTED")) {
            if (!(verified.attestation() instanceof IvrCallEventProviders.NoLineRequestProven proof)) throw new IvrInboundResolveException(Code.FORBIDDEN);
            byte[] bytes = invocation.originalBody();
            try {
                if (!Objects.equals(proof.serviceId(), verified.serviceId()) || !Objects.equals(proof.callId(), verified.callId())
                        || !Objects.equals(proof.sessionId(), verified.sessionId()) || !Objects.equals(proof.nodeId(), verified.nodeId())
                        || !Objects.equals(proof.protocolVersion(), verified.protocolVersion()) || !Objects.equals(proof.eventId(), invocation.command().eventId())
                        || !Objects.equals(proof.eventType(), invocation.command().eventType()) || !Objects.equals(proof.bodySha256(), digest(bytes)))
                    throw new IvrInboundResolveException(Code.FORBIDDEN);
            } finally { Arrays.fill(bytes, (byte) 0); }
        }
    }
    public static String digest(byte[] bytes) {
        try { return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(bytes)); }
        catch (java.security.NoSuchAlgorithmException failure) { throw IvrInboundResolveException.unavailable(); }
    }
    public static Proposal quarantine(String reason) { return new Proposal("QUARANTINED", reason, null, false, false); }
    public static Proposal ignore(String reason) { return new Proposal("IGNORED", reason, null, false, false); }
    private static Proposal apply(State state, boolean terminal, boolean unknown) { return new Proposal("APPLIED", null, state, terminal, unknown); }
    private static Instant payloadTime(Command command, String key) { return command.payload().containsKey(key) ? Instant.parse((String) command.payload().get(key)) : null; }
    private static boolean before(Instant first, Instant second) { return first != null && second != null && first.isAfter(second); }
    private static boolean terminal(State state) { return Set.of("ENDED", "FAILED", "REJECTED").contains(state.status()); }
    public static Proposal propose(Command command, State state, Instant receivedAt, Instant expiry, boolean reservationPresent) {
        if (command.eventType().equals("CALL_HEARTBEAT")) return ignore("HEARTBEAT_IGNORED");
        if (command.eventType().equals("CALL_TERMINAL_RECONCILED") && !state.status().equals("UNKNOWN")) return quarantine("NOT_UNKNOWN");
        if (command.eventType().equals("CALL_TERMINATION_UNKNOWN")) {
            if (!state.status().equals("ACTIVE")) return terminal(state) ? quarantine("CALL_TERMINAL") : ignore("ALREADY_TERMINAL");
            return apply(new State("UNKNOWN", state.startedAt(), state.bridgedAt(), state.recordingStartedAt(), state.recordingEndedAt(),
                    null, null, "LINE_OUTCOME_UNKNOWN", state.revision() + 1, state.legs()), false, true);
        }
        if (command.eventType().equals("OUTBOUND_NOT_STARTED")) {
            if (terminal(state)) return "AUTHORIZATION_EXPIRED".equals(state.endReason()) && command.occurredAt().equals(state.endedAt())
                    ? ignore("ALREADY_TERMINAL") : quarantine("CALL_TERMINAL");
            if (state.status().equals("UNKNOWN")) return quarantine("USE_RECONCILIATION_EVENT");
            if (!reservationPresent) throw argument();
            if (state.startedAt() != null || state.bridgedAt() != null || state.recordingStartedAt() != null
                    || state.recordingEndedAt() != null || state.legs().stream().anyMatch(leg -> leg.role().equals("CALLEE"))) return quarantine("OUTBOUND_ALREADY_STARTED");
            if (receivedAt == null || expiry == null) throw IvrInboundResolveException.unavailable();
            if (receivedAt.isBefore(expiry)) return quarantine("AUTHORIZATION_NOT_EXPIRED");
            return apply(new State("FAILED", state.startedAt(), null, null, null, command.occurredAt(), 0,
                    "AUTHORIZATION_EXPIRED", state.revision() + 1, state.legs()), true, false);
        }
        if (command.eventType().equals("CALL_TERMINATED") || command.eventType().equals("CALL_TERMINAL_RECONCILED")) {
            if (state.status().equals("UNKNOWN") && command.eventType().equals("CALL_TERMINATED")) return quarantine("USE_RECONCILIATION_EVENT");
            return terminalBundle(command, state, reservationPresent);
        }
        Proposal active = progress(command, state);
        if (terminal(state)) {
            return active.status().equals("IGNORED") ? ignore("ALREADY_TERMINAL") : quarantine("CALL_TERMINAL");
        }
        return active;
    }
    private static Proposal progress(Command command, State state) {
        String type = command.eventType(); Instant at = command.occurredAt();
        var legs = new ArrayList<>(state.legs());
        if (EVENTS.indexOf(type) < 3) {
            String role = type.startsWith("CALLER") ? "CALLER" : "CALLEE";
            Leg found = legs.stream().filter(leg -> leg.legId().equals(command.legId())).findFirst().orElse(null);
            if (legs.stream().anyMatch(leg -> leg.role().equals(role) && !leg.legId().equals(command.legId()))
                    || found != null && !found.role().equals(role)) return quarantine("CONTRADICTORY_FACT");
            boolean ringing = type.equals("CALLEE_LEG_RINGING");
            if (found == null) {
                if (terminal(state)) return quarantine("CALL_TERMINAL");
                legs.add(new Leg(UUID.randomUUID(), command.legId(), role, ringing ? "RINGING" : "ANSWERED", at,
                        ringing ? null : at, null, null, 1));
            } else {
                if (ringing && (at.equals(found.startedAt()) || found.answeredAt() != null && !at.isAfter(found.answeredAt()))) return ignore(null);
                if (!ringing && at.equals(found.answeredAt())) return ignore(null);
                if (ringing || !found.state().equals("RINGING") || at.isBefore(found.startedAt())) return quarantine("CONTRADICTORY_FACT");
                legs.set(legs.indexOf(found), new Leg(found.id(), found.legId(), found.role(), "ANSWERED", found.startedAt(), at, null, null, found.revision() + 1));
            }
            return apply(new State(state.status(), state.startedAt(), state.bridgedAt(), state.recordingStartedAt(), state.recordingEndedAt(),
                    state.endedAt(), state.seconds(), state.endReason(), state.revision(), legs), false, false);
        }
        Instant bridge = state.bridgedAt(), start = state.recordingStartedAt(), end = state.recordingEndedAt(), previous;
        if (type.equals("BRIDGE_STARTED")) {
            var caller = legs.stream().filter(leg -> leg.legId().equals(command.payload().get("callerLegId"))).findFirst().orElse(null);
            var callee = legs.stream().filter(leg -> leg.legId().equals(command.payload().get("calleeLegId"))).findFirst().orElse(null);
            if (caller == null || callee == null) return quarantine("LEG_UNKNOWN");
            if (!caller.role().equals("CALLER") || !callee.role().equals("CALLEE") || caller.answeredAt() == null || callee.answeredAt() == null
                    || before(caller.answeredAt(), at) || before(callee.answeredAt(), at)) return quarantine("CONTRADICTORY_FACT");
            previous = bridge; bridge = at;
        } else if (type.equals("RECORDING_STARTED")) {
            if (bridge == null || before(bridge, at)) return quarantine("CONTRADICTORY_FACT");
            previous = start; start = at;
        } else {
            if (start == null || before(start, at)) return quarantine("CONTRADICTORY_FACT");
            previous = end; end = at;
        }
        if (at.equals(previous)) return ignore(null);
        if (previous != null || state.status().equals("UNKNOWN")) return quarantine("CONTRADICTORY_FACT");
        return apply(new State(state.status(), state.startedAt(), bridge, start, end, state.endedAt(), state.seconds(), state.endReason(),
                state.revision() + 1, legs), false, false);
    }
    private static Instant merge(Instant stored, Instant supplied) {
        if (stored != null && supplied != null && !stored.equals(supplied)) throw new IllegalArgumentException();
        return supplied == null ? stored : supplied;
    }
    private static Proposal terminalBundle(Command command, State state, boolean reservationPresent) {
        try {
            var payload = command.payload(); String reason = (String) payload.get("endReason");
            boolean completed = END_REASONS.indexOf(reason) < 3;
            String target = completed ? "ENDED" : "FAILED";
            String callerOutcome = "ENDED";
            String calleeOutcome = completed || reason.equals("BRIDGE_FAILED") ? "ENDED" : "FAILED";
            if (!callerOutcome.equals(payload.get("callerLegOutcome")) || payload.containsKey("calleeLegId") && !calleeOutcome.equals(payload.get("calleeLegOutcome")))
                throw new IllegalArgumentException();
            int seconds = (Integer) payload.get("authoritativeRecordingSeconds");
            if (seconds > 0 && !reservationPresent) throw new IllegalArgumentException();
            Instant bridge = merge(state.bridgedAt(), payloadTime(command, "bridgedAt"));
            Instant start = merge(state.recordingStartedAt(), payloadTime(command, "recordingStartedAt"));
            Instant end = merge(state.recordingEndedAt(), payloadTime(command, "recordingEndedAt"));
            if (completed != (bridge != null) || start != null && bridge == null || end != null && start == null || seconds > 0 && start == null
                    || before(bridge, start) || before(start, end) || before(bridge, command.occurredAt())
                    || before(start, command.occurredAt()) || before(end, command.occurredAt())) throw new IllegalArgumentException();
            var legs = new ArrayList<Leg>();
            for (String role : List.of("CALLER", "CALLEE")) {
                String prefix = role.equals("CALLER") ? "callerLeg" : "calleeLeg";
                String identity = (String) payload.get(prefix + "Id");
                Leg existing = state.legs().stream().filter(leg -> leg.role().equals(role)).findFirst().orElse(null);
                if (identity == null) { if (existing != null || bridge != null) throw new IllegalArgumentException(); else continue; }
                if (existing != null && !existing.legId().equals(identity)) throw new IllegalArgumentException();
                Instant answer = merge(existing == null ? null : existing.answeredAt(), payloadTime(command, prefix + "AnsweredAt"));
                Instant legStart = role.equals("CALLER") ? existing == null ? answer : existing.startedAt()
                        : merge(existing == null ? null : existing.startedAt(), payloadTime(command, "calleeLegStartedAt"));
                if (legStart == null) legStart = answer;
                if (legStart == null || before(legStart, answer) || before(legStart, command.occurredAt()) || before(answer, command.occurredAt())
                        || bridge != null && (answer == null || before(answer, bridge))) throw new IllegalArgumentException();
                if (role.equals("CALLEE") && Set.of("CALLEE_BUSY", "CALLEE_NO_ANSWER", "CALLEE_REJECTED", "B_LEG_FAILED").contains(reason) && answer != null)
                    throw new IllegalArgumentException();
                String outcome = role.equals("CALLER") ? callerOutcome : calleeOutcome;
                legs.add(new Leg(existing == null ? UUID.randomUUID() : existing.id(), identity, role, outcome, legStart, answer,
                        command.occurredAt(), reason, existing == null ? 1 : existing.revision() + 1));
            }
            if (terminal(state)) {
                if (!target.equals(state.status()) || !reason.equals(state.endReason()) || !Objects.equals(seconds, state.seconds())
                        || !command.occurredAt().equals(state.endedAt()) || !Objects.equals(bridge, state.bridgedAt())
                        || !Objects.equals(start, state.recordingStartedAt()) || !Objects.equals(end, state.recordingEndedAt())
                        || legs.size() != state.legs().size()) return quarantine("CALL_TERMINAL");
                for (Leg leg : legs) {
                    Leg stored = state.legs().stream().filter(candidate -> candidate.legId().equals(leg.legId())).findFirst().orElseThrow();
                    if (!stored.state().equals(leg.state()) || !Objects.equals(stored.answeredAt(), leg.answeredAt())
                            || !Objects.equals(stored.endedAt(), leg.endedAt()) || !Objects.equals(stored.endReason(), leg.endReason())) return quarantine("CALL_TERMINAL");
                }
                return ignore("ALREADY_TERMINAL");
            }
            return apply(new State(target, state.startedAt(), bridge, start, end, command.occurredAt(), seconds, reason,
                    state.revision() + 1, legs), true, false);
        } catch (IllegalArgumentException | NoSuchElementException failure) {
            return quarantine(terminal(state) ? "CALL_TERMINAL" : "CONTRADICTORY_FACT");
        }
    }
}
