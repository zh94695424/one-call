package com.onecall.core.operations_iam.subjectread;

import java.time.Instant;
import java.util.UUID;

public interface OperationsAuditAccessEventPort {
    record AccessEvent(UUID traceId, Instant occurredAt, String actionCode,
            String actorType, UUID actorId, String reasonCode) {
        @Override public String toString() { return "AccessEvent[REDACTED]"; }
    }
    UUID append(AccessEvent event);
}
