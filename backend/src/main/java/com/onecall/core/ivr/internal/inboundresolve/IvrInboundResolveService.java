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
    record Authorization(String calleeNumber) {
        @Override public String toString() { return "Authorization[redacted]"; }
    }
    record Decision(UUID decisionId, String callId, String purpose, Action action, CallerState callerState, TaskMatch taskMatch,
            String reasonCode, int availableRecordingSeconds, Instant balanceAsOf, UUID reservationId,
            Integer authorizedRecordingSeconds, Instant authorizationExpiresAt, Instant decisionAt, Task task, Authorization authorization) {
        public Decision {
            if (!"INBOUND_RESOLVE".equals(purpose) && !"ACTIVATION_NEXT_ACTION".equals(purpose) && !"DIRECT_AUTHORIZATION".equals(purpose)) {
                throw new IllegalArgumentException("invalid decision purpose");
            }
        }
        public Decision(UUID decisionId, String callId, String purpose, Action action, CallerState callerState, TaskMatch taskMatch,
                String reasonCode, int availableRecordingSeconds, Instant balanceAsOf, UUID reservationId,
                Integer authorizedRecordingSeconds, Instant authorizationExpiresAt, Instant decisionAt, Task task) {
            this(decisionId, callId, purpose, action, callerState, taskMatch, reasonCode, availableRecordingSeconds,
                    balanceAsOf, reservationId, authorizedRecordingSeconds, authorizationExpiresAt, decisionAt, task, null);
        }
        public Decision(UUID decisionId, String callId, Action action, CallerState callerState, TaskMatch taskMatch,
                String reasonCode, int availableRecordingSeconds, Instant balanceAsOf, UUID reservationId,
                Integer authorizedRecordingSeconds, Instant authorizationExpiresAt, Instant decisionAt, Task task) {
            this(decisionId, callId, "INBOUND_RESOLVE", action, callerState, taskMatch, reasonCode,
                    availableRecordingSeconds, balanceAsOf, reservationId, authorizedRecordingSeconds,
                    authorizationExpiresAt, decisionAt, task);
        }
        @Override public String toString() { return "Decision[redacted]"; }
    }
    Decision resolve(Invocation invocation);
}
