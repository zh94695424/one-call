package com.onecall.archtests.support;

import com.onecall.core.ivr.internal.activationconfirm.*;
import com.onecall.core.ivr.internal.inboundresolve.*;
import com.onecall.core.ivr.internal.web.IvrActivationConfirmJsonBinder;
import java.util.Arrays;
import java.util.Objects;

public final class TrustedIvrActivationConfirmTestProviders {
    private final IvrActivationConfirmService.Invocation expected;
    public TrustedIvrActivationConfirmTestProviders(IvrActivationConfirmService.Invocation expected) { this.expected = expected; }
    public IvrActivationConfirmProviders.TrustedConfirmationVerifier verifier() {
        return (request, body) -> {
            if (body == null || !Objects.equals(expected.callId(), IvrActivationConfirmSemantics.route(request.getContextPath(), request.getRequestURI(), request.getServletPath())))
                return new IvrInboundProviders.Denied<>(IvrInboundResolveException.Code.UNAUTHENTICATED);
            try {
                if (!expected.command().equals(new IvrActivationConfirmJsonBinder().bind(Arrays.copyOf(body, body.length))))
                    return new IvrInboundProviders.Denied<>(IvrInboundResolveException.Code.UNAUTHENTICATED);
                return new IvrInboundProviders.Available<>(expected.confirmation());
            } catch (RuntimeException failure) { return new IvrInboundProviders.Denied<>(IvrInboundResolveException.Code.UNAUTHENTICATED); }
        };
    }
}
