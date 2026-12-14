package com.onecall.core.ivr.internal.customeroutboundtask;

import org.springframework.context.annotation.Bean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;

public class OutboundTaskUnavailableProviders {
    @Bean
    @ConditionalOnMissingBean(OutboundTaskPhoneCipher.class)
    OutboundTaskPhoneCipher outboundTaskPhoneCipher() { return new UnavailableCipher(); }
    static final class UnavailableCipher implements OutboundTaskPhoneCipher {
        @Override public OutboundTaskProviderResult<SealedPhone> seal(byte[] input, Purpose purpose, DataClass dataClass) { return new OutboundTaskProviderResult.Unavailable<>(); }
        @Override public OutboundTaskProviderResult<byte[]> open(SealedPhone phone, Purpose purpose, DataClass dataClass) { return new OutboundTaskProviderResult.Unavailable<>(); }
    }
}
