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
        return new Event(event.id(), event.callId(), event.eventId(), event.eventType(), sequence, event.occurredAt(), event.receivedAt(), event.ciphertext(), event.source(), event.payloadSha256(), "IGNORED", reason, 2);
    }
    @Test void sealsD10PayloadWithAuthenticatedContext() {
        var event = stored(1, "HEARTBEAT_IGNORED"); assertThat(event.ciphertext()).isEqualTo("v1.key-version.body"); assertThat(calls).hasValue(1);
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
