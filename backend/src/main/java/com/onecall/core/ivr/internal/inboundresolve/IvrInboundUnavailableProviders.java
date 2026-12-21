package com.onecall.core.ivr.internal.inboundresolve;

import com.onecall.core.ivr.internal.customeroutboundtask.OutboundTaskPhoneCipher;
import com.onecall.core.ivr.internal.customeroutboundtask.OutboundTaskProviderResult;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration(proxyBeanMethods = false)
public class IvrInboundUnavailableProviders {
    @Bean @ConditionalOnMissingBean(IvrInboundProviders.TrustedIngressVerifier.class)
    IvrInboundProviders.TrustedIngressVerifier ivrInboundTrustedIngressVerifier() { return (transport, body) -> new IvrInboundProviders.Unavailable<>(); }
    @Bean @ConditionalOnMissingBean(IvrInboundProviders.NumberIndex.class)
    IvrInboundProviders.NumberIndex ivrInboundNumberIndex() { return number -> new IvrInboundProviders.Unavailable<>(); }
    @Bean @ConditionalOnMissingBean(IvrInboundProviders.ApprovedInputs.class)
    IvrInboundProviders.ApprovedInputs ivrInboundApprovedInputs() { return () -> new IvrInboundProviders.Unavailable<>(); }
    @Bean @ConditionalOnMissingBean(IvrInboundProviders.DecisionCipher.class)
    IvrInboundProviders.DecisionCipher ivrInboundDecisionCipher() {
        return new IvrInboundProviders.DecisionCipher() {
            public IvrInboundProviders.Result<IvrInboundProviders.Envelope> seal(byte[] bytes, IvrInboundProviders.Purpose purpose, IvrInboundProviders.DataClass dataClass) { return new IvrInboundProviders.Unavailable<>(); }
            public IvrInboundProviders.Result<byte[]> open(IvrInboundProviders.Envelope envelope, IvrInboundProviders.Purpose purpose, IvrInboundProviders.DataClass dataClass) { return new IvrInboundProviders.Unavailable<>(); }
        };
    }
    @Bean @ConditionalOnMissingBean(OutboundTaskPhoneCipher.class)
    OutboundTaskPhoneCipher ivrInboundPhoneCipher() {
        return new OutboundTaskPhoneCipher() {
            public OutboundTaskProviderResult<SealedPhone> seal(byte[] bytes, Purpose purpose, DataClass dataClass) { return new OutboundTaskProviderResult.Unavailable<>(); }
            public OutboundTaskProviderResult<byte[]> open(SealedPhone envelope, Purpose purpose, DataClass dataClass) { return new OutboundTaskProviderResult.Unavailable<>(); }
        };
    }
}
