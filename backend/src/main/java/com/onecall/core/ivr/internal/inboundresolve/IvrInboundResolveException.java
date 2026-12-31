package com.onecall.core.ivr.internal.inboundresolve;

public final class IvrInboundResolveException extends RuntimeException {
    public enum Code {
        VALIDATION_FAILED(422), IVR_ARGUMENT_INVALID(400), UNAUTHENTICATED(401), FORBIDDEN(403),
        SESSION_IDENTITY_MISMATCH(409), RATE_LIMITED(429), SERVICE_UNAVAILABLE(503), INTERNAL(500), CALL_UNKNOWN(404), EVENT_ID_CONFLICT(409);
        private final int status;
        Code(int status) { this.status = status; }
        public int status() { return status; }
    }
    private final Code code;
    public IvrInboundResolveException(Code code) { super(code.name()); this.code = code; }
    public Code code() { return code; }
    public static IvrInboundResolveException unavailable() { return new IvrInboundResolveException(Code.SERVICE_UNAVAILABLE); }
    public static IvrInboundResolveException conflict() { return new IvrInboundResolveException(Code.SESSION_IDENTITY_MISMATCH); }
}
