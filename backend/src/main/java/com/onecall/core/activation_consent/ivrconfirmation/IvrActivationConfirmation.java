package com.onecall.core.activation_consent.ivrconfirmation;

import java.util.UUID;

public interface IvrActivationConfirmation {
    record Witness(String login, int pid, long transactionId) {
        @Override public String toString() { return "Witness[redacted]"; }
    }
    record LockedActivation(UUID subjectId, UUID activationId, String status, Integer revision) {
        @Override public String toString() { return "LockedActivation[redacted]"; }
    }
    record Confirmation(String eventId, String callId, UUID sessionId, UUID subjectId,
            UUID confirmedSubjectId, String sessionPromptVersion, String policyCode, String policyVersion,
            String promptVersion, String contentSha256, String decision, String confirmationKey, String confirmationContent) {
        @Override public String toString() { return "Confirmation[redacted]"; }
    }
    enum Outcome { ACCEPTED, CONSENT_REQUIRED, CONFIRMATION_NOT_ALLOWED }
    record ConfirmationResult(Outcome outcome, UUID consentRecordId, UUID confirmationAnchorId,
            String activationStatus, Integer activationRevision, UUID trialPolicyVersionId) {
        @Override public String toString() { return "ConfirmationResult[redacted]"; }
    }
    LockedActivation lockServiceActivation(UUID subjectId, Witness witness);
    ConfirmationResult recordActivationConfirmation(Confirmation command, LockedActivation locked, Witness witness);
}
