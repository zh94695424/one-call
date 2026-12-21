package com.onecall.core.subject_number.internal.ivrinbound;

import com.onecall.core.subject_number.ivrinbound.IvrSubjectIdentity;
import javax.sql.DataSource;
import org.jooq.DSLContext;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration(proxyBeanMethods = false)
@org.springframework.context.annotation.Profile("persistence")
@ConditionalOnProperty(name = "onecall.ivr-inbound.enabled", havingValue = "true")
public class IvrSubjectIdentityConfiguration {
    @Bean IvrSubjectIdentity ivrSubjectIdentity(@Qualifier("ivrInboundDataSource") DataSource source,
            @Qualifier("ivrInboundDsl") DSLContext dsl) { return new DefaultIvrSubjectIdentity(source, dsl); }
}
