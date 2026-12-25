package com.onecall.core.ivr.internal.activationconfirm;

import com.onecall.core.ivr.internal.inboundresolve.IvrInboundProviders;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration(proxyBeanMethods = false)
public class IvrActivationConfirmUnavailableProviders {
    @Bean @ConditionalOnMissingBean(IvrActivationConfirmProviders.TrustedConfirmationVerifier.class)
    IvrActivationConfirmProviders.TrustedConfirmationVerifier ivrTrustedConfirmationVerifier() {
        return new IvrActivationConfirmProviders.TrustedConfirmationVerifier() {
            @Override public IvrInboundProviders.Result<IvrActivationConfirmProviders.VerifiedConfirmation> verify(jakarta.servlet.http.HttpServletRequest request, byte[] body) {
                return new IvrInboundProviders.Unavailable<>();
            }
        };
    }
}
