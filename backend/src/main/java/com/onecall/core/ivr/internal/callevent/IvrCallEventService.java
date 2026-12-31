package com.onecall.core.ivr.internal.callevent;

import java.time.Instant;
import java.util.Map;
import java.util.UUID;

public interface IvrCallEventService {
    record Command(String eventId, String eventType, String legId, Integer sequenceNo, Instant occurredAt,
            Map<String, Object> payload) {
        public Command { payload = java.util.Collections.unmodifiableMap(new java.util.TreeMap<>(payload)); }
        @Override public String toString() { return "Command[redacted]"; }
    }
    record Invocation(String callId, Command command, IvrCallEventProviders.VerifiedEvent verified,
            UUID traceId, byte[] originalBody) {
        public Invocation { originalBody = originalBody.clone(); }
        @Override public byte[] originalBody() { return originalBody.clone(); }
        public void erase() { java.util.Arrays.fill(originalBody, (byte) 0); }
        @Override public String toString() { return "Invocation[redacted]"; }
    }
    record Receipt(String callId, String eventId, String processingStatus, Instant receivedAt, String reasonCode) {
        @Override public String toString() { return "Receipt[redacted]"; }
    }
    Receipt ingestIvrCallEvent(Invocation invocation);
}
