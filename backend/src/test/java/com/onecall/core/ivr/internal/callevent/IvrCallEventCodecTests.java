package com.onecall.core.ivr.internal.callevent;

import com.onecall.core.ivr.internal.callevent.IvrCallEventRepository.Event;
import com.onecall.core.ivr.internal.inboundresolve.*;
import java.util.*;
import org.junit.jupiter.api.Test;
import static org.assertj.core.api.Assertions.*;
import static com.onecall.core.ivr.internal.callevent.IvrCallEventSemanticsTests.*;

class IvrCallEventCodecTests {
    private final java.util.concurrent.atomic.AtomicInteger calls = new java.util.concurrent.atomic.AtomicInteger();
    private final IvrCallEventCodec codec = new IvrCallEventCodec((body, context) -> { calls.incrementAndGet();
        assertThat(context.classification()).isEqualTo("D10"); assertThat(context.domain()).isEqualTo("IVR_EVENT"); return new IvrInboundProviders.Available<>("v1.key-version.body"); });
    private Event stored(Integer sequence, String reason) {
        var event = codec.seal(invocation(command("CALL_HEARTBEAT", null, 0, Map.of())), sequence, TIME);
        return new Event(event.id(), event.callId(), event.eventId(), event.eventType(), sequence, event.occurredAt(), event.receivedAt(), event.ciphertext(), event.source(), event.payloadSha256(), "SEQUENCE_CONFLICT".equals(reason) ? "QUARANTINED" : "IGNORED", reason, 2);
    }
    @Test void sealsD10PayloadWithAuthenticatedContext() {
        var event = stored(1, "HEARTBEAT_IGNORED"); assertThat(event.ciphertext()).isEqualTo("v1.key-version.body"); assertThat(calls).hasValue(1);
        var request = invocation(command("CALL_HEARTBEAT", null, 0, Map.of()));
        var bound = new IvrCallEventCodec((body, context) -> {
            assertThat(body).isEqualTo(request.originalBody());
            assertThat(context.callId()).isEqualTo("call"); assertThat(context.eventId()).isEqualTo("event");
            assertThat(context.eventType()).isEqualTo("CALL_HEARTBEAT"); assertThat(context.occurredAt()).isEqualTo(TIME);
            assertThat(context.payloadSha256()).isEqualTo(IvrCallEventCodec.payloadSha256(request.command()));
            assertThat(context.classification()).isEqualTo("D10"); assertThat(context.domain()).isEqualTo("IVR_EVENT");
            return new IvrInboundProviders.Available<>("v1.bound.body");
        });
        assertThat(bound.seal(request, 1, TIME).ciphertext()).isEqualTo("v1.bound.body");
        for (var result : List.<IvrInboundProviders.Result<String>>of(new IvrInboundProviders.Unavailable<>(), new IvrInboundProviders.Available<>("invalid"))) {
            byte[][] temporary = new byte[1][];
            var rejected = new IvrCallEventCodec((body, context) -> { temporary[0] = body; return result; });
            assertThatThrownBy(() -> rejected.seal(request, 1, TIME)).isInstanceOf(IvrInboundResolveException.class);
            assertThat(temporary[0]).containsOnly((byte) 0);
        }
    }
    @Test void storesExactSourceAndReceiptProjection() {
        var root = tools.jackson.databind.json.JsonMapper.builder().build().readTree(stored(1, "HEARTBEAT_IGNORED").source());
        assertThat(root.size()).isEqualTo(2); assertThat(root.get("source").size()).isEqualTo(4); assertThat(root.get("receipt").size()).isEqualTo(2);
    }
    @Test void canonicalizesPayloadIndependentOfKeyOrder() {
        var first = new LinkedHashMap<String, Object>(terminal()); var second = new TreeMap<>(first);
        assertThat(IvrCallEventCodec.source("call", command("CALL_TERMINATED", null, 10, first))).isEqualTo(IvrCallEventCodec.source("call", command("CALL_TERMINATED", null, 10, second)));
    }
    @Test void recomputesStoredFingerprintAndOccurrence() {
        var event = stored(1, "HEARTBEAT_IGNORED"); assertThat(codec.verify(event).occurredAt()).isEqualTo(TIME);
        var changed = new Event(event.id(), "other", event.eventId(), event.eventType(), 1, TIME, TIME, event.ciphertext(), event.source(), event.payloadSha256(), event.status(), event.reason(), 2);
        assertThatThrownBy(() -> codec.verify(changed)).isInstanceOf(IvrInboundResolveException.class);
    }
    @Test void preservesOriginalConflictingSequence() {
        var event = stored(null, "SEQUENCE_CONFLICT"); assertThat(codec.verify(event).sequenceNo()).isEqualTo(1); assertThat(event.sequenceNo()).isNull();
    }
    @Test void rejectsCorruptOrIncompleteStoredRows() {
        var event = stored(1, "HEARTBEAT_IGNORED");
        for (String status : List.of("APPLIED", "IGNORED", "QUARANTINED")) {
            var reasons = new ArrayList<String>(IvrCallEventSemantics.PROCESSING_REASONS); reasons.add(null); reasons.add("CORRUPT");
            for (String reason : reasons) {
                boolean valid = status.equals("APPLIED") ? reason == null : status.equals("IGNORED")
                        ? reason == null || Set.of("ALREADY_TERMINAL", "HEARTBEAT_IGNORED").contains(reason)
                        : reason != null && IvrCallEventSemantics.PROCESSING_REASONS.contains(reason)
                            && !Set.of("ALREADY_TERMINAL", "HEARTBEAT_IGNORED", "SEQUENCE_CONFLICT").contains(reason);
                var candidate = new Event(event.id(), event.callId(), event.eventId(), event.eventType(), 1, TIME, TIME,
                        event.ciphertext(), event.source(), event.payloadSha256(), status, reason, 2);
                if (valid) assertThat(codec.verify(candidate).sequenceNo()).isEqualTo(1);
                else assertThatThrownBy(() -> codec.verify(candidate)).isInstanceOfSatisfying(IvrInboundResolveException.class,
                        failure -> assertThat(failure.code()).isEqualTo(IvrInboundResolveException.Code.SERVICE_UNAVAILABLE));
            }
        }
        for (Integer indexed : Arrays.asList(null, 1)) {
            var unsequenced = invocation(new IvrCallEventService.Command("event", "CALL_HEARTBEAT", null, null, TIME, Map.of()));
            var sealed = codec.seal(unsequenced, indexed, TIME);
            var corrupt = new Event(sealed.id(), "call", "event", "CALL_HEARTBEAT", indexed, TIME, TIME,
                    sealed.ciphertext(), sealed.source(), sealed.payloadSha256(), "QUARANTINED", "SEQUENCE_CONFLICT", 2);
            assertThatThrownBy(() -> codec.verify(corrupt)).isInstanceOf(IvrInboundResolveException.class);
        }
        for (String source : List.of("{}", event.source().replace(event.payloadSha256(), "a".repeat(64)))) {
            var bad = new Event(event.id(), event.callId(), event.eventId(), event.eventType(), 1, TIME, TIME, event.ciphertext(), source, event.payloadSha256(), event.status(), event.reason(), 2);
            assertThatThrownBy(() -> codec.verify(bad)).isInstanceOf(IvrInboundResolveException.class);
        }
    }
    @Test void redactsSecretsAndErasesTemporaryBuffers() {
        byte[][] captured = new byte[1][];
        var local = new IvrCallEventCodec((body, context) -> { captured[0] = body; return new IvrInboundProviders.Available<>("v1.key.body"); });
        var input = invocation(command("CALL_HEARTBEAT", null, 0, Map.of())); local.seal(input, 1, TIME);
        assertThat(captured[0]).containsOnly((byte) 0); assertThat(input.toString()).isEqualTo("Invocation[redacted]"); input.erase(); assertThat(input.originalBody()).containsOnly((byte) 0);
    }
    @Test void replaysWithoutReencryptionOrNewReceiveTime() {
        var event = stored(1, "HEARTBEAT_IGNORED"); var unavailable = new IvrCallEventCodec((body, context) -> { throw new AssertionError("replay cipher"); });
        assertThat(unavailable.receipt(event)).isEqualTo(codec.receipt(event)); assertThat(calls).hasValue(1); assertThat(unavailable.receipt(event).receivedAt()).isEqualTo(TIME);
    }
}
