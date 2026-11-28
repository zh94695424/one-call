package com.onecall.core.operations_iam.subjectread;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface OperationsTrialPolicyReadPorts {
    final class ContractRejectionException extends IllegalArgumentException {
        public ContractRejectionException(String message) { super(message); }
    }
    interface PolicyReader {
        List<PolicyFacts> fetchPolicies(Optional<Anchor> anchor, int fetchLimit);
    }
    record Anchor(int versionNo, UUID policyVersionId) { }
    record PolicyFacts(UUID policyVersionId, String campaignKey, Integer versionNo, Integer grantedSeconds,
            Integer validDays, Boolean enabled, Instant publishedAt, Integer revision) { }
}
