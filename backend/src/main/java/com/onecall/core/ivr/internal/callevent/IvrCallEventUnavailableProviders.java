package com.onecall.core.ivr.internal.callevent;

import com.onecall.core.ivr.internal.inboundresolve.IvrInboundProviders;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration(proxyBeanMethods = false)
public class IvrCallEventUnavailableProviders {
    @Bean @ConditionalOnMissingBean(IvrCallEventProviders.TrustedEventVerifier.class)
    IvrCallEventProviders.TrustedEventVerifier ivrTrustedEventVerifier() {
        return new IvrCallEventProviders.TrustedEventVerifier() {
            @Override public IvrInboundProviders.Result<IvrCallEventProviders.VerifiedEvent> verify(
                    jakarta.servlet.http.HttpServletRequest request, byte[] completeBody) {
                return new IvrInboundProviders.Unavailable<>();
            }
        };
    }
    @Bean @ConditionalOnMissingBean(IvrCallEventProviders.EventPayloadCipher.class)
    IvrCallEventProviders.EventPayloadCipher ivrEventPayloadCipher() {
        return new IvrCallEventProviders.EventPayloadCipher() {
            @Override public IvrInboundProviders.Result<String> seal(byte[] originalBody,
                    IvrCallEventProviders.AuthenticatedContext context) {
                return new IvrInboundProviders.Unavailable<>();
            }
        };
    }
}
