package com.onecall.core.operations_iam.subjectread;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface OperationsAuditReadPorts {
    final class ContractRejectionException extends IllegalArgumentException {
        public ContractRejectionException(String message) { super(message); }
    }
    interface AuditReader {
        List<AuditFacts> fetchFacts(Optional<Anchor> anchor, int fetchLimit);
    }
    record Anchor(Instant occurredAt, UUID auditId) { }
    record AuditFacts(UUID auditId, Instant occurredAt, String actorType, UUID actorId, String actionCode,
            String objectType, UUID objectId, String reasonCode, String beforeSnapshot, String afterSnapshot,
            String traceId) { }
}
