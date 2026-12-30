package com.onecall.core.ivr.internal.directauthorization;

import com.onecall.core.ivr.internal.inboundresolve.IvrInboundResolveService.Decision;
import java.util.UUID;

public interface IvrDirectAuthorizationService {
    record Command(String eventId, String callee, String promptVersion, String confirmationKey, String confirmationContent) {
        @Override public String toString() { return "Command[redacted]"; }
    }
    record Invocation(String callId, Command command, IvrDirectAuthorizationProviders.VerifiedDirectAuthorization confirmation, UUID traceId) {
        @Override public String toString() { return "Invocation[redacted]"; }
    }
    Decision authorizeIvrDirectOutbound(Invocation invocation);
}
