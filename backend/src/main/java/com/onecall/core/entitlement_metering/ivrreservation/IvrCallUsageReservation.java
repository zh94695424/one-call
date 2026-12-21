package com.onecall.core.entitlement_metering.ivrreservation;

import java.time.Instant;
import java.time.Duration;
import java.util.UUID;

public interface IvrCallUsageReservation {
    record Witness(String login, int pid, long transactionId) { @Override public String toString() { return "Witness[redacted]"; } }
    record ApprovedInput(String policyCode, String policyVersion, Long requestedUnits, Long perCallCapUnits,
            Duration authorizationWindow, UUID selectedBalanceId) {
        @Override public String toString() { return "ApprovedInput[redacted]"; }
    }
    enum Denial { NONE, NO_AVAILABLE_ENTITLEMENT, DATA_INTEGRITY }
    record Preview(Denial denial, UUID balanceId, int availableUnits, Instant balanceAsOf) { }
    record Reservation(Denial denial, UUID reservationId, UUID balanceId, int availableUnits,
            Integer authorizedUnits, Instant balanceAsOf, Instant authorizationExpiresAt) { }
    Preview preview(UUID subjectId, ApprovedInput input, Witness witness);
    Reservation reserve(String callId, UUID subjectId, ApprovedInput input, Preview preview, Witness witness);
}
