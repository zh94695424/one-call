package com.onecall.core.ivr.customeroutboundtask;

public final class OutboundCallTaskException extends RuntimeException {
    public enum Code {
        UNAUTHENTICATED, FORBIDDEN, ACTIVATION_NOT_ACTIVE, NOT_FOUND,
        OUTBOUND_CALL_IN_PROGRESS, OUTBOUND_TASK_CONFLICT, OUTBOUND_TASK_NOT_CANCELLABLE,
        VALIDATION_FAILED, RATE_LIMITED, SERVICE_UNAVAILABLE, INTERNAL
    }
    private final Code code;
    public OutboundCallTaskException(Code code) { super(code.name(), null, false, false); this.code = code; }
    public Code code() { return code; }
}
