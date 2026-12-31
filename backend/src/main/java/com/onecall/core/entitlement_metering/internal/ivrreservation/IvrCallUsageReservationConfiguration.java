package com.onecall.core.entitlement_metering.internal.ivrreservation;

import com.onecall.core.entitlement_metering.ivrreservation.IvrCallUsageReservation;
import javax.sql.DataSource;
import org.jooq.DSLContext;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration(proxyBeanMethods = false)
@org.springframework.context.annotation.Profile("persistence")
@ConditionalOnProperty(name = "onecall.ivr-inbound.enabled", havingValue = "true")
public class IvrCallUsageReservationConfiguration {
    @Bean com.onecall.core.entitlement_metering.ivrreservation.IvrCallUsageSettlement ivrCallUsageSettlement(
            @Qualifier("ivrInboundDataSource") DataSource source, @Qualifier("ivrInboundDsl") DSLContext dsl) {
        return new DefaultIvrCallUsageSettlement(source, dsl);
    }
    @Bean IvrCallUsageReservation ivrCallUsageReservation(@Qualifier("ivrInboundDataSource") DataSource source,
            @Qualifier("ivrInboundDsl") DSLContext dsl) { return new DefaultIvrCallUsageReservation(source, dsl); }
}
