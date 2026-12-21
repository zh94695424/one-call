package com.onecall.core.ivr.internal.inboundresolve;

import java.time.Instant;
import java.util.UUID;

public interface IvrInboundResolveService {
    record Command(String callId, String purpose, String protocolVersion, String promptVersion) {
        @Override public String toString() { return "Command[redacted]"; }
    }
    record Invocation(Command command, IvrInboundProviders.VerifiedFacts facts, UUID traceId) {
        @Override public String toString() { return "Invocation[redacted]"; }
    }
    enum Action { GUIDE_ACTIVATION, DIAL_TASK_CALLEE, ENTER_CALLEE, GUIDE_PURCHASE, REJECT, REJECT_SUSPENDED, REJECT_CALL_IN_PROGRESS }
    enum CallerState { UNREGISTERED, INACTIVE, ACTIVE, SUSPENDED }
    enum TaskMatch { NONE, CLAIMED, EXPIRED, REJECTED, CONFLICT }
    record Task(String taskId, String businessType, String calleeMasked, String calleeNumber) {
        @Override public String toString() { return "Task[redacted]"; }
    }
    record Decision(UUID decisionId, String callId, Action action, CallerState callerState, TaskMatch taskMatch,
            String reasonCode, int availableRecordingSeconds, Instant balanceAsOf, UUID reservationId,
            Integer authorizedRecordingSeconds, Instant authorizationExpiresAt, Instant decisionAt, Task task) {
        public String purpose() { return "INBOUND_RESOLVE"; }
        @Override public String toString() { return "Decision[redacted]"; }
    }
    Decision resolve(Invocation invocation);
}
