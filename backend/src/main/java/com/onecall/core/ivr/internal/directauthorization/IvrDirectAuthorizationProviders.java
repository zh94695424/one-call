package com.onecall.core.ivr.internal.directauthorization;

import com.onecall.core.ivr.internal.inboundresolve.IvrInboundProviders;
import jakarta.servlet.http.HttpServletRequest;
import java.util.UUID;

public final class IvrDirectAuthorizationProviders {
    private IvrDirectAuthorizationProviders() { }
    public interface TrustedDirectAuthorizationVerifier {
        IvrInboundProviders.Result<VerifiedDirectAuthorization> verify(HttpServletRequest request, byte[] completeBody);
    }
    public record VerifiedDirectAuthorization(IvrInboundProviders.VerifiedFacts line, UUID sessionId,
            String canonicalCallee, String confirmationKey, String confirmationContent, boolean confirmationAccepted) {
        @Override public String toString() { return "VerifiedDirectAuthorization[redacted]"; }
    }
}
