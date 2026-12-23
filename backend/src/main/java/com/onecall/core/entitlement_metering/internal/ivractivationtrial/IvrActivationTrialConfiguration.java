package com.onecall.core.entitlement_metering.internal.ivractivationtrial;

import com.onecall.core.entitlement_metering.ivractivationtrial.IvrActivationTrial;
import javax.sql.DataSource;
import org.jooq.DSLContext;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;

@Configuration(proxyBeanMethods = false)
@Profile("persistence")
@ConditionalOnProperty(name = "onecall.ivr-inbound.enabled", havingValue = "true")
public class IvrActivationTrialConfiguration {
    @Bean IvrActivationTrial ivrActivationTrial(@Qualifier("ivrInboundDataSource") DataSource source,
            @Qualifier("ivrInboundDsl") DSLContext dsl) { return new DefaultIvrActivationTrial(source, dsl); }
}
