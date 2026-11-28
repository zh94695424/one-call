package com.onecall.archtests;

import static org.assertj.core.api.Assertions.*;
import static com.onecall.archtests.operations.OperationsTrialPolicyReadTestProviders.*;
import com.onecall.archtests.operations.OperationsTrialPolicyReadTestProviders;
import com.onecall.core.operations_iam.internal.trialpolicyread.OperationsTrialPolicyReadConfiguration;
import com.onecall.core.operations_iam.subjectread.OperationsTrialPolicyReadService;
import com.onecall.core.operations_iam.subjectread.OperationsTrialPolicyReadPorts.PolicyReader;
import com.onecall.core.operations_iam.subjectread.OperationsReadContext.Role;
import com.onecall.core.entitlement_metering.internal.operationsread.JooqOperationsTrialPolicyReader;
import static org.mockito.Mockito.*;
import static org.mockito.ArgumentMatchers.*;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.jooq.SQLDialect;
import org.jooq.impl.DSL;
import org.junit.jupiter.api.Test;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;
import org.springframework.core.env.MapPropertySource;

class OperationsTrialPolicyReadConfigurationTests {
    @Test void persistenceConfigurationIsLazyConditionalAndReusesExistingResources() {
        for (boolean enabled : List.of(false, true)) try (var context = new AnnotationConfigApplicationContext()) {
            context.getEnvironment().setActiveProfiles("persistence");
            context.getEnvironment().getPropertySources().addFirst(new MapPropertySource("test",
                    Map.of("onecall.operations-subject-read.enabled", Boolean.toString(enabled))));
            context.register(OperationsTrialPolicyReadConfiguration.class);
            context.refresh();
            assertThat(context.getBeanNamesForType(OperationsTrialPolicyReadService.class)).hasSize(enabled ? 1 : 0);
            assertThat(context.getBeanFactory().getSingletonNames()).doesNotContain("operationsTrialPolicyReadService");
            assertThat(context.getBeanNamesForType(com.onecall.core.catalog_order.customerorder.CustomerOrderSnapshotReader.class)).isEmpty();
        }
    }
    @Test void listWithoutWebOrPurchaseGraphUsesOnlyTrialScope() throws Exception {
        var graph = new OperationsTrialPolicyReadTestProviders();
        when(graph.dsl.fetch(anyString(), any(Object[].class)))
                .thenReturn(DSL.using(SQLDialect.POSTGRES).newResult());
        when(graph.scope.scoped(eq(Role.TRIAL), any())).thenAnswer(call -> ((java.util.function.Supplier<?>) call.getArgument(1)).get());
        try (var context = new AnnotationConfigApplicationContext()) {
            context.getEnvironment().setActiveProfiles("persistence");
            context.getEnvironment().getPropertySources().addFirst(new MapPropertySource("test", Map.of("onecall.operations-subject-read.enabled", "true")));
            var beans = context.getBeanFactory();
            beans.registerSingleton("operationsSubjectReadTransactionTemplate", graph.transaction);
            beans.registerSingleton("operationsSubjectReadDsl", graph.dsl);
            beans.registerSingleton("operationsSubjectReadContext", graph.scope);
            beans.registerSingleton("operationsSubjectReadProperties", properties());
            context.register(OperationsTrialPolicyReadConfiguration.class, JooqOperationsTrialPolicyReader.class);
            context.refresh();
            var service = context.getBean(OperationsTrialPolicyReadService.class);
            var page = service.list(graph.caller, raw(Map.of()));
            assertThat(page.items()).isEmpty();
            assertThat(page.nextCursor()).isNull();
            assertThat(page.hasMore()).isFalse();
            assertThat(context.getBeanNamesForType(com.onecall.core.catalog_order.customerorder.CustomerOrderSnapshotReader.class)).isEmpty();
            assertThat(context.getBeanNamesForType(PolicyReader.class)).hasSize(1);
            verify(graph.scope).scoped(eq(Role.TRIAL), any());
            when(graph.dsl.fetch(anyString(), any(Object[].class))).thenThrow(new org.jooq.exception.DataAccessException("PRIVATE"));
            assertThatThrownBy(() -> service.list(graph.caller, raw(Map.of())))
                    .isInstanceOfSatisfying(com.onecall.core.operations_iam.subjectread.OperationsSubjectReadService.Failure.class,
                            failure -> assertThat(failure.code()).isEqualTo(com.onecall.core.operations_iam.subjectread.OperationsSubjectReadService.Code.SERVICE_UNAVAILABLE));
        }
        assertThat(graph.transaction.isReadOnly()).isTrue();
        assertThat(graph.transaction.getIsolationLevel()).isEqualTo(org.springframework.transaction.TransactionDefinition.ISOLATION_REPEATABLE_READ);
        assertThat(graph.transaction.getPropagationBehavior()).isEqualTo(org.springframework.transaction.TransactionDefinition.PROPAGATION_REQUIRES_NEW);
    }
}
