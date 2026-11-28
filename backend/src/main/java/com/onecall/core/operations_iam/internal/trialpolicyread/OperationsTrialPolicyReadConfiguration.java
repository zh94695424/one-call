package com.onecall.core.operations_iam.internal.trialpolicyread;

import com.onecall.core.operations_iam.internal.subjectread.OperationsSubjectReadProperties;
import com.onecall.core.operations_iam.subjectread.OperationsTrialPolicyReadPorts.PolicyReader;
import com.onecall.core.operations_iam.subjectread.OperationsTrialPolicyReadService;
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
public class OperationsTrialPolicyReadConfiguration {
    @Bean
    @Lazy
    OperationsTrialPolicyReadService operationsTrialPolicyReadService(
            @Qualifier("operationsSubjectReadTransactionTemplate") TransactionTemplate transaction,
            @Qualifier("operationsSubjectReadDsl") DSLContext dsl,
            @Qualifier("operationsSubjectReadContext") OperationsReadContext context,
            ObjectProvider<OperationsSubjectReadProperties> properties, ObjectProvider<PolicyReader> policies) {
        return new DefaultOperationsTrialPolicyReadService(transaction, dsl, context, properties, policies);
    }
}
