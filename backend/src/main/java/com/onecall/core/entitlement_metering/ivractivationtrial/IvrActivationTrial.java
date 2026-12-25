package com.onecall.core.entitlement_metering.ivractivationtrial;

import java.time.Instant;
import java.util.UUID;

public interface IvrActivationTrial {
    record Witness(String login, int pid, long transactionId) {
        @Override public String toString() { return "Witness[redacted]"; }
    }
    record CurrentPolicy(UUID id, int versionNo, String policyCode, String policyVersion, String promptVersion,
            String contentSha256, String snapshotSha256) {
        @Override public String toString() { return "CurrentPolicy[redacted]"; }
    }
    record PolicyResult(CurrentPolicy policy) { @Override public String toString() { return "PolicyResult[redacted]"; } }
    record TrialCommand(UUID subjectId, UUID policyVersionId, String eventId, String requestFingerprint) {
        @Override public String toString() { return "TrialCommand[redacted]"; }
    }
    record TrialResult(String outcome, UUID trialGrantId, UUID entitlementGrantId, UUID entitlementBalanceId,
            UUID originalPolicyVersionId, Instant firstGrantedAt) {
        @Override public String toString() { return "TrialResult[redacted]"; }
    }
    PolicyResult currentPolicy(Witness witness);
    TrialResult issueFirstTrial(TrialCommand command, Witness witness);
}
