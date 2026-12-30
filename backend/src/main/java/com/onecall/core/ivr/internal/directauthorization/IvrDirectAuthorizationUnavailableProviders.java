package com.onecall.core.ivr.internal.directauthorization;

import com.onecall.core.ivr.internal.inboundresolve.IvrInboundProviders;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration(proxyBeanMethods = false)
public class IvrDirectAuthorizationUnavailableProviders {
    @Bean @ConditionalOnMissingBean(IvrDirectAuthorizationProviders.TrustedDirectAuthorizationVerifier.class)
    IvrDirectAuthorizationProviders.TrustedDirectAuthorizationVerifier ivrTrustedDirectAuthorizationVerifier() {
        return new IvrDirectAuthorizationProviders.TrustedDirectAuthorizationVerifier() {
            @Override public IvrInboundProviders.Result<IvrDirectAuthorizationProviders.VerifiedDirectAuthorization> verify(
                    jakarta.servlet.http.HttpServletRequest request, byte[] completeBody) {
                return new IvrInboundProviders.Unavailable<>();
            }
        };
    }
}
