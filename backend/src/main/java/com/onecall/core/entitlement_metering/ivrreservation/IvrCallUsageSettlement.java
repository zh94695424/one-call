package com.onecall.core.entitlement_metering.ivrreservation;

import java.time.Instant;
import java.util.UUID;

public interface IvrCallUsageSettlement {
    record Witness(String login, int pid, long transactionId) {
        @Override public String toString() { return "Witness[redacted]"; }
    }
    record Observation(UUID reservationId, String callId, UUID subjectId, UUID balanceId, long authorizedUnits,
            String status, Instant expiresAt, long settledUnits, String authoritySource, long revision) {
        @Override public String toString() { return "Observation[redacted]"; }
    }
    record ValidatedTerminal(String callId, UUID reservationId, UUID subjectId, String domain, String eventId,
            long units, Instant occurredAt, Instant backendReceivedAt, UUID serviceId, UUID traceId) {
        @Override public String toString() { return "ValidatedTerminal[redacted]"; }
    }
    record Publication(Observation reservation, ValidatedTerminal terminal, String reason) {
        @Override public String toString() { return "Publication[redacted]"; }
    }
    record Outcome(String status, long units, Publication publication) {
        public Outcome(String status, long units) { this(status, units, null); }
    }
    Observation observe(String callId, UUID expectedSubjectId, Witness witness);
    Outcome settle(ValidatedTerminal terminal, Witness witness);
    Outcome observeUnknown(String callId, UUID reservationId, UUID subjectId, Instant backendReceivedAt,
            UUID serviceId, UUID traceId, Witness witness);
    void publishOutbox(Outcome outcome, Witness witness);
    void publishAudit(Outcome outcome, Witness witness);
}
