package com.onecall.core.ivr.internal.callevent;

import com.onecall.core.ivr.internal.callevent.IvrCallEventSemantics.*;
import com.onecall.core.ivr.internal.inboundresolve.IvrInboundResolveRepository.Witness;
import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

public interface IvrCallEventRepository {
    record Event(UUID id, String callId, String eventId, String eventType, Integer sequenceNo, Instant occurredAt,
            Instant receivedAt, String ciphertext, String source, String payloadSha256, String status, String reason, long revision) {
        @Override public String toString() { return "Event[redacted]"; }
    }
    Optional<Event> event(String eventId, Witness witness);
    State state(String callId, Witness witness);
    boolean sequenceExists(String callId, int sequenceNo, Witness witness);
    void lockTask(UUID taskId, String callId, Witness witness);
    void insert(Event event, Witness witness);
    void apply(String callId, UUID taskId, State before, Proposal proposal, Instant receivedAt, Witness witness);
    void finish(Event event, Proposal proposal, UUID callRecordId, UUID serviceId, UUID traceId, Witness witness);
    void audit(Event event, Proposal proposal, UUID callRecordId, UUID serviceId, UUID traceId, Witness witness);
}
