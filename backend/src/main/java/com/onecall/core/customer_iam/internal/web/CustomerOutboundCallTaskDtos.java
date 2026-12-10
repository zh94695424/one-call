package com.onecall.core.customer_iam.internal.web;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.onecall.core.ivr.customeroutboundtask.CustomerOutboundCallTaskService.TaskView;
import java.time.Instant;
import java.util.UUID;

public final class CustomerOutboundCallTaskDtos {
    private CustomerOutboundCallTaskDtos() { }
    public record CreateRequest(UUID callerBindingId, String callee, String businessType, String clientReference) {
        @Override public String toString() { return "CreateRequest[redacted]"; }
    }
    public record CancelRequest(String clientReference) {
        @Override public String toString() { return "CancelRequest[redacted]"; }
    }
    @JsonInclude(JsonInclude.Include.NON_NULL)
    public record Task(String taskId, String status, String maskedCaller, String maskedCallee,
            String accessNumberMasked, int ttlSeconds, Instant serverTime, Instant expiresAt, String reasonCode) {
        static Task from(TaskView task) { return new Task(task.taskId(), task.status(), task.maskedCaller(), task.maskedCallee(), task.accessNumberMasked(), task.ttlSeconds(), task.serverTime(), task.expiresAt(), task.reasonCode()); }
    }
}
