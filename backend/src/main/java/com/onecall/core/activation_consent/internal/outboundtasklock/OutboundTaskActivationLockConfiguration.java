package com.onecall.core.activation_consent.internal.outboundtasklock;

import com.onecall.core.activation_consent.outboundtasklock.OutboundTaskActivationLock;
import javax.sql.DataSource;
import org.jooq.DSLContext;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.*;
import org.springframework.jdbc.datasource.DataSourceTransactionManager;

@Configuration(proxyBeanMethods = false)
@Profile("persistence")
@ConditionalOnProperty(prefix = "onecall.outbound-task", name = "enabled", havingValue = "true")
@org.springframework.transaction.annotation.EnableTransactionManagement
public class OutboundTaskActivationLockConfiguration {
    @Bean
    OutboundTaskActivationLock outboundTaskActivationLock(@Qualifier("outboundTaskDataSource") DataSource source,
            @Qualifier("outboundTaskDsl") DSLContext dsl,
            @Qualifier("outboundTaskTransactionManager") DataSourceTransactionManager manager) {
        if (manager.getDataSource() != source) throw new IllegalStateException("Outbound task owner configuration unavailable");
        return new DefaultOutboundTaskActivationLock(source, dsl);
    }
}
