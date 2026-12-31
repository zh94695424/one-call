package com.onecall.core.ivr.internal.callevent;

import com.onecall.core.ivr.internal.callevent.IvrCallEventService.*;
import com.onecall.core.ivr.internal.callevent.IvrCallEventSemantics.*;
import com.onecall.core.ivr.internal.inboundresolve.IvrInboundResolveException;
import com.onecall.core.ivr.internal.web.IvrCallEventJsonBinder;
import java.time.Instant;
import java.util.*;
import org.junit.jupiter.api.Test;
import static org.assertj.core.api.Assertions.*;
import static com.onecall.core.ivr.internal.callevent.IvrCallEventSemantics.*;

public class IvrCallEventSemanticsTests {
    public static final Instant TIME = Instant.parse("2026-12-30T00:00:00.123456Z");
    public static Command command(String type, String leg, long seconds, Map<String, Object> payload) {
        return IvrCallEventSemantics.validate(new Command("event", type, leg, 1, TIME.plusSeconds(seconds), payload));
    }
    public static State state() { return new State("ACTIVE", null, null, null, null, null, null, null, 1, List.of()); }
    public static Invocation invocation(Command command) {
        byte[] body = "verified body".getBytes(java.nio.charset.StandardCharsets.UTF_8);
        return new Invocation("call", command, new IvrCallEventProviders.VerifiedEvent(UUID.fromString("10000000-0000-0000-0000-000000000001"),
                "call", UUID.fromString("20000000-0000-0000-0000-000000000001"), "node", "v1", new IvrCallEventProviders.EnvelopeAuthenticated()), UUID.randomUUID(), body);
    }
    public static Map<String, Object> terminal() {
        return Map.of("callerLegId", "caller", "callerLegOutcome", "ENDED", "callerLegAnsweredAt", TIME.toString(),
                "endReason", "CALLER_HANGUP_BEFORE_BRIDGE", "authoritativeRecordingSeconds", 0);
    }
    private Proposal propose(Command command, State state) { return IvrCallEventSemantics.propose(command, state, TIME.plusSeconds(100), TIME.plusSeconds(50), true); }
    @Test void matchesFrozenElevenEventRegistry() {
        assertThat(EVENTS).containsExactly("CALLER_LEG_ANSWERED", "CALLEE_LEG_RINGING", "CALLEE_LEG_ANSWERED", "BRIDGE_STARTED", "RECORDING_STARTED", "RECORDING_ENDED",
                "CALL_TERMINATED", "CALL_TERMINATION_UNKNOWN", "CALL_TERMINAL_RECONCILED", "OUTBOUND_NOT_STARTED", "CALL_HEARTBEAT");
        assertThat(END_REASONS).hasSize(9); assertThat(PROCESSING_REASONS).hasSize(10);
        assertThat(propose(command("CALL_HEARTBEAT", null, 0, Map.of()), state()).reason()).isEqualTo("HEARTBEAT_IGNORED");
    }
    @Test void validatesClosedPayloadTypesAndBounds() {
        for (Map<String, Object> payload : List.<Map<String, Object>>of(Map.of("proof", true), Map.of("callerNumber", "12345678")))
            assertThatThrownBy(() -> command("CALL_HEARTBEAT", null, 0, payload)).isInstanceOf(IvrInboundResolveException.class);
        assertThatThrownBy(() -> command("CALLER_LEG_ANSWERED", null, 0, Map.of())).isInstanceOf(IvrInboundResolveException.class);
        assertThatThrownBy(() -> command("CALL_HEARTBEAT", "leg", 0, Map.of())).isInstanceOf(IvrInboundResolveException.class);
        assertThatThrownBy(() -> command("UNKNOWN", null, 0, Map.of())).isInstanceOf(IvrInboundResolveException.class);
        assertThatThrownBy(() -> command("CALL_TERMINATED", null, 10, Map.of("callerLegId", "caller", "callerLegOutcome", "ENDED", "endReason", "other", "authoritativeRecordingSeconds", -1))).isInstanceOf(IvrInboundResolveException.class);
    }
    @Test void normalizesInstantsWithoutPrecisionLoss() {
        for (String spelling : List.of("2026-12-30T00:00:00.123456Z", "2026-12-30T00:00:00.123456000Z", "2026-12-30T00:00:00.123456+00:00"))
            assertThat(IvrCallEventSemantics.instant(spelling)).isEqualTo(TIME);
        for (String invalid : List.of("2026-12-30T00:00:00.123456001Z", "2026-12-30T01:00:00+01:00", "2026-12-30T00:00:00-00:00", "2026-02-30T00:00:00Z", "infinity"))
            assertThatThrownBy(() -> IvrCallEventSemantics.instant(invalid)).isInstanceOf(IvrInboundResolveException.class);
    }
    @Test void fingerprintsOriginalSequenceAndDetectsTimeChanges() {
        var original = command("CALL_HEARTBEAT", null, 0, Map.of());
        assertThat(IvrCallEventCodec.fingerprint("call", original)).isEqualTo("2db39ef2e53f530fb4b28f274ffa287688fded557e749cf1c9647ed355aae820");
        var changedTime = new Command(original.eventId(), original.eventType(), null, 1, TIME.plusNanos(1000), Map.of());
        assertThat(IvrCallEventCodec.fingerprint("call", changedTime)).isEqualTo(IvrCallEventCodec.fingerprint("call", original));
        assertThat(changedTime.occurredAt()).isNotEqualTo(original.occurredAt());
        assertThat(IvrCallEventCodec.fingerprint("other", original)).isNotEqualTo(IvrCallEventCodec.fingerprint("call", original));
        assertThat(IvrCallEventCodec.source("call", original)).contains("\"sequenceNo\":1");
    }
    @Test void appliesForwardAndLateLegFacts() {
        var ring = propose(command("CALLEE_LEG_RINGING", "callee", 1, Map.of()), state());
        var answer = propose(command("CALLEE_LEG_ANSWERED", "callee", 2, Map.of()), ring.state());
        assertThat(answer.status()).isEqualTo("APPLIED"); assertThat(answer.state().legs().getFirst().startedAt()).isEqualTo(TIME.plusSeconds(1));
        assertThat(propose(command("CALLEE_LEG_RINGING", "callee", 0, Map.of()), answer.state()).status()).isEqualTo("IGNORED");
        assertThat(propose(command("CALLEE_LEG_ANSWERED", "callee", 3, Map.of()), answer.state()).reason()).isEqualTo("CONTRADICTORY_FACT");
        assertThat(propose(command("BRIDGE_STARTED", null, 3, Map.of("callerLegId", "caller", "calleeLegId", "callee")), answer.state()).reason()).isEqualTo("LEG_UNKNOWN");
    }
    @Test void validatesCompleteTerminalBundles() {
        for (String type : List.of("CALL_TERMINATED", "CALL_TERMINAL_RECONCILED")) {
            var payload = new TreeMap<String, Object>(terminal());
            payload.put("endReason", "CALLER_HANGUP_AFTER_BRIDGE"); payload.put("bridgedAt", TIME.plusSeconds(3).toString());
            if (type.equals("CALL_TERMINAL_RECONCILED")) payload.put("resolvesUnknownEventId", "unknown");
            var initial = type.equals("CALL_TERMINAL_RECONCILED")
                    ? propose(command("CALL_TERMINATION_UNKNOWN", null, 1, Map.of("reasonCode", "LINE_OUTCOME_UNKNOWN")), state()).state() : state();
            assertThat(propose(command(type, null, 10, payload), initial).reason()).isEqualTo("CONTRADICTORY_FACT");
            payload.put("calleeLegId", "callee"); payload.put("calleeLegOutcome", "ENDED");
            payload.put("calleeLegStartedAt", TIME.plusSeconds(1).toString());
            assertThat(propose(command(type, null, 10, payload), initial).reason()).isEqualTo("CONTRADICTORY_FACT");
            payload.put("calleeLegAnsweredAt", TIME.plusSeconds(4).toString());
            assertThat(propose(command(type, null, 10, payload), initial).reason()).isEqualTo("CONTRADICTORY_FACT");
            payload.put("calleeLegAnsweredAt", TIME.plusSeconds(2).toString());
            var accepted = propose(command(type, null, 10, payload), initial);
            assertThat(accepted.status()).isEqualTo("APPLIED"); assertThat(accepted.terminal()).isTrue();
            assertThat(accepted.state().legs()).hasSize(2);
            var answered = propose(command("CALLEE_LEG_ANSWERED", "callee", 2, Map.of()), initial).state();
            payload.remove("calleeLegAnsweredAt"); payload.remove("calleeLegStartedAt");
            assertThat(propose(command(type, null, 10, payload), answered).status()).isEqualTo("APPLIED");
            payload.put("calleeLegAnsweredAt", TIME.plusSeconds(1).toString());
            assertThat(propose(command(type, null, 10, payload), answered).reason()).isEqualTo("CONTRADICTORY_FACT");
        }
        var terminal = propose(command("CALL_TERMINATED", null, 10, terminal()), state());
        assertThat(terminal.terminal()).isTrue(); assertThat(terminal.state().status()).isEqualTo("FAILED");
        assertThat(terminal.state().legs().getFirst().state()).isEqualTo("ENDED");
        var noEvidence = new TreeMap<>(terminal()); noEvidence.remove("callerLegAnsweredAt");
        assertThat(propose(command("CALL_TERMINATED", null, 10, noEvidence), state()).reason()).isEqualTo("CONTRADICTORY_FACT");
    }
    @Test void absorbsTerminalAndPreservesUnknown() {
        var finished = propose(command("CALL_TERMINATED", null, 10, terminal()), state()).state();
        assertThat(propose(command("CALL_TERMINATED", null, 10, terminal()), finished).reason()).isEqualTo("ALREADY_TERMINAL");
        var unknown = propose(command("CALL_TERMINATION_UNKNOWN", null, 0, Map.of("reasonCode", "LINE_OUTCOME_UNKNOWN")), state()).state();
        var progressed = propose(command("CALLEE_LEG_ANSWERED", "callee", 2, Map.of()), unknown);
        assertThat(progressed.status()).isEqualTo("APPLIED"); assertThat(progressed.state().revision()).isEqualTo(unknown.revision());
        assertThat(progressed.state().status()).isEqualTo("UNKNOWN");
        assertThat(propose(command("CALL_TERMINATED", null, 10, terminal()), unknown).reason()).isEqualTo("USE_RECONCILIATION_EVENT");
        assertThat(propose(command("RECORDING_STARTED", null, 4, Map.of()), unknown).status()).isEqualTo("QUARANTINED");
    }
    @Test void requiresBackendExpiryAndSameCallReconciliation() {
        var base = invocation(command("CALL_HEARTBEAT", null, 0, Map.of()));
        for (String callId : Arrays.asList(null, "", " ")) {
            var verified = base.verified();
            var malformed = new Invocation(base.callId(), base.command(), new IvrCallEventProviders.VerifiedEvent(verified.serviceId(), callId,
                    verified.sessionId(), verified.nodeId(), verified.protocolVersion(), verified.attestation()), base.traceId(), base.originalBody());
            assertThatThrownBy(() -> IvrCallEventSemantics.validate(malformed)).isInstanceOfSatisfying(IvrInboundResolveException.class,
                    failure -> assertThat(failure.code()).isEqualTo(IvrInboundResolveException.Code.SERVICE_UNAVAILABLE));
        }
        var notStarted = command("OUTBOUND_NOT_STARTED", null, -1000, Map.of("reasonCode", "AUTHORIZATION_EXPIRED"));
        assertThatThrownBy(() -> IvrCallEventSemantics.validate(invocation(notStarted))).isInstanceOfSatisfying(IvrInboundResolveException.class,
                failure -> assertThat(failure.code()).isEqualTo(IvrInboundResolveException.Code.FORBIDDEN));
        assertThat(IvrCallEventSemantics.propose(notStarted, state(), TIME, TIME.plusSeconds(1), true).reason()).isEqualTo("AUTHORIZATION_NOT_EXPIRED");
        assertThat(IvrCallEventSemantics.propose(notStarted, state(), TIME, TIME, true).terminal()).isTrue();
    }
}
