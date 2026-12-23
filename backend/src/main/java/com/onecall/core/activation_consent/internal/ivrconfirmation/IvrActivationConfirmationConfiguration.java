package com.onecall.core.activation_consent.internal.ivrconfirmation;

import com.onecall.core.activation_consent.ivrconfirmation.IvrActivationConfirmation;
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
public class IvrActivationConfirmationConfiguration {
    @Bean IvrActivationConfirmation ivrActivationConfirmation(@Qualifier("ivrInboundDataSource") DataSource source,
            @Qualifier("ivrInboundDsl") DSLContext dsl, IvrActivationTrial trial) {
        return new DefaultIvrActivationConfirmation(source, dsl, trial);
    }
}
