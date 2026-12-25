package com.onecall.core.ivr.internal.activationconfirm;

import com.onecall.core.ivr.internal.inboundresolve.IvrInboundResolveService.Decision;
import java.util.UUID;

public interface IvrActivationConfirmService {
    record Command(String eventId, String policyCode, String policyVersion, String promptVersion,
            String contentSha256, String decision) {
        @Override public String toString() { return "Command[redacted]"; }
    }
    record Invocation(String callId, Command command, IvrActivationConfirmProviders.VerifiedConfirmation confirmation, UUID traceId) {
        @Override public String toString() { return "Invocation[redacted]"; }
    }
    Decision confirmIvrActivation(Invocation invocation);
}
