package com.onecall.core.operations_iam.internal.auditread;

import com.onecall.core.operations_iam.internal.subjectread.OperationsSubjectReadProperties;
import com.onecall.core.operations_iam.subjectread.OperationsAuditReadPorts.AuditReader;
import com.onecall.core.operations_iam.subjectread.OperationsAuditReadService;
import com.onecall.core.operations_iam.subjectread.OperationsAuditAccessEventPort;
import com.onecall.core.operations_iam.subjectread.OperationsReadContext;
import org.jooq.DSLContext;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Lazy;
import org.springframework.context.annotation.Profile;
import org.springframework.transaction.support.TransactionTemplate;

@Configuration(proxyBeanMethods = false)
@Profile("persistence")
@ConditionalOnProperty(prefix = "onecall.operations-subject-read", name = "enabled", havingValue = "true")
@Lazy
public class OperationsAuditReadConfiguration {
    @Bean
    @Lazy
    OperationsAuditReadService operationsAuditReadService(
            @Qualifier("operationsSubjectReadTransactionTemplate") TransactionTemplate transaction,
            @Qualifier("operationsSubjectReadDsl") DSLContext dsl,
            @Qualifier("operationsSubjectReadContext") OperationsReadContext context,
            ObjectProvider<OperationsSubjectReadProperties> properties, ObjectProvider<AuditReader> facts,
            ObjectProvider<OperationsAuditAccessEventPort> accessEvents) {
        return new DefaultOperationsAuditReadService(transaction, dsl, context, properties, facts, accessEvents);
    }
}
