package com.onecall.core.ivr.customeroutboundtask;

import java.time.Instant;
import java.util.UUID;

public interface CustomerOutboundCallTaskService {
    CreateResult create(CreateCommand command, Caller caller);
    TaskView get(String taskId, Caller caller);
    TaskView cancel(CancelCommand command, Caller caller);

    record Caller(UUID accountId, String channel, String workspaceType, UUID organizationId) { }
    record CreateCommand(UUID callerBindingId, String callee, String businessType,
            String clientReference, String idempotencyKey) {
        @Override public String toString() { return "CreateCommand[redacted]"; }
    }
    record CancelCommand(String taskId, String clientReference, String idempotencyKey) {
        @Override public String toString() { return "CancelCommand[redacted]"; }
    }
    record CreateResult(TaskView task, boolean replayed) { }
    record TaskView(String taskId, String status, String maskedCaller, String maskedCallee,
            String accessNumberMasked, int ttlSeconds, Instant serverTime, Instant expiresAt,
            String reasonCode) { }
}
