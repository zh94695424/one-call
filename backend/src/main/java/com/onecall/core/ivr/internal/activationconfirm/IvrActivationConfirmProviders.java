package com.onecall.core.ivr.internal.activationconfirm;

import com.onecall.core.ivr.internal.inboundresolve.IvrInboundProviders;
import jakarta.servlet.http.HttpServletRequest;
import java.util.UUID;

public final class IvrActivationConfirmProviders {
    private IvrActivationConfirmProviders() { }
    public interface TrustedConfirmationVerifier {
        IvrInboundProviders.Result<VerifiedConfirmation> verify(HttpServletRequest request, byte[] completeBody);
    }
    public record VerifiedConfirmation(IvrInboundProviders.VerifiedFacts line, UUID sessionId, UUID confirmedSubjectId,
            String confirmationKey, String confirmationContent) {
        @Override public String toString() { return "VerifiedConfirmation[redacted]"; }
    }
}
