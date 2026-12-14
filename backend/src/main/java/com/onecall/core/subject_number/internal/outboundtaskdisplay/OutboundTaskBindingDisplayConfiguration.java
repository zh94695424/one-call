package com.onecall.core.subject_number.internal.outboundtaskdisplay;

import com.onecall.core.subject_number.outboundtaskdisplay.OutboundTaskBindingDisplay;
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
public class OutboundTaskBindingDisplayConfiguration {
    @Bean
    OutboundTaskBindingDisplay outboundTaskBindingDisplay(@Qualifier("outboundTaskDataSource") DataSource source,
            @Qualifier("outboundTaskDsl") DSLContext dsl,
            @Qualifier("outboundTaskTransactionManager") DataSourceTransactionManager manager) {
        if (manager.getDataSource() != source) throw new IllegalStateException("Outbound task owner configuration unavailable");
        return new DefaultOutboundTaskBindingDisplay(source, dsl);
    }
}
