package com.onecall.core.operations_iam.trialpolicycommand;

import java.time.Instant;
import java.util.UUID;

public interface OperationsTrialPolicyCommand {
    CreateResult create(CreateCommand command);
    TrialPolicyDraft replace(ReplaceCommand command);
    TrialPolicyState publish(PublishCommand command);
    TrialPolicyState disable(DisableCommand command);

    record Caller(UUID employeeId, UUID traceId) { }
    record CreateCommand(int versionNo, int grantedSeconds, int validDays, String promptVersion, String contentSha256, Caller caller) { }
    record ReplaceCommand(UUID policyVersionId, int expectedRevision, int grantedSeconds, int validDays, String promptVersion, String contentSha256, Caller caller) { }
    record PublishCommand(UUID policyVersionId, UUID expectedEnabledPolicyVersionId, int expectedRevision, Caller caller) { }
    record DisableCommand(UUID policyVersionId, int expectedRevision, Caller caller) { }
    record CreateResult(TrialPolicyDraft draft, boolean created) { }
    record TrialPolicyDraft(UUID policyVersionId, String campaignKey, int versionNo, int grantedSeconds, int validDays,
            boolean enabled, Instant publishedAt, int revision, String snapshotSha256) { }
    record TrialPolicyState(UUID policyVersionId, String campaignKey, int versionNo, int grantedSeconds, int validDays,
            boolean enabled, int revision, Instant publishedAt, UUID currentEnabledPolicyVersionId) { }
    enum Code {
        UNAUTHENTICATED, FORBIDDEN, NOT_FOUND, VALIDATION_FAILED, RATE_LIMITED, SERVICE_UNAVAILABLE, INTERNAL,
        TRIAL_POLICY_DRAFT_CONFLICT, TRIAL_POLICY_DRAFT_STALE_VIEW, TRIAL_POLICY_PUBLICATION_CONFLICT, TRIAL_POLICY_STALE_VIEW
    }
    final class Failure extends RuntimeException {
        private final Code code;
        public Failure(Code code) { super("Trial policy command failed", null, false, false); this.code = code; }
        public Code code() { return code; }
    }
}
