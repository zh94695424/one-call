package com.onecall.archtests;

import static org.assertj.core.api.Assertions.*;
import static com.onecall.archtests.operations.OperationsAuditReadTestProviders.*;
import com.onecall.archtests.operations.OperationsAuditReadTestProviders;
import com.onecall.core.operations_iam.internal.auditread.OperationsAuditReadConfiguration;
import com.onecall.core.operations_iam.subjectread.OperationsAuditReadService;
import com.onecall.core.operations_iam.subjectread.OperationsAuditReadPorts.AuditReader;
import com.onecall.core.operations_iam.subjectread.OperationsReadContext.Role;
import com.onecall.core.operations_audit.internal.operationsread.JooqOperationsAuditReader;
import static org.mockito.Mockito.*;
import static org.mockito.ArgumentMatchers.*;
import java.util.List;
import java.util.Map;
import org.jooq.SQLDialect;
import org.jooq.impl.DSL;
import org.junit.jupiter.api.Test;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;
import org.springframework.core.env.MapPropertySource;

class OperationsAuditReadConfigurationTests {
    @Test void persistenceConfigurationIsLazyConditionalAndReusesExistingResources() {
        for (boolean enabled : List.of(false, true)) try (var context = new AnnotationConfigApplicationContext()) {
            context.getEnvironment().setActiveProfiles("persistence");
            context.getEnvironment().getPropertySources().addFirst(new MapPropertySource("test",
                    Map.of("onecall.operations-subject-read.enabled", Boolean.toString(enabled))));
            context.register(OperationsAuditReadConfiguration.class);
            context.refresh();
            assertThat(context.getBeanNamesForType(OperationsAuditReadService.class)).hasSize(enabled ? 1 : 0);
            assertThat(context.getBeanFactory().getSingletonNames()).doesNotContain("operationsAuditReadService");
            assertThat(context.getBeanNamesForType(com.onecall.core.catalog_order.customerorder.CustomerOrderSnapshotReader.class)).isEmpty();
        }
    }
    @Test void missingAccessEventPortFailsClosedWithoutPage() throws Exception {
        var graph = new OperationsAuditReadTestProviders();
        try (var context = new AnnotationConfigApplicationContext()) {
            context.getEnvironment().setActiveProfiles("persistence");
            context.getEnvironment().getPropertySources().addFirst(new MapPropertySource("test", Map.of("onecall.operations-subject-read.enabled", "true")));
            var beans = context.getBeanFactory();
            beans.registerSingleton("operationsSubjectReadTransactionTemplate", graph.transaction);
            beans.registerSingleton("operationsSubjectReadDsl", graph.dsl);
            beans.registerSingleton("operationsSubjectReadContext", graph.scope);
            beans.registerSingleton("properties", properties());
            beans.registerSingleton("facts", graph.facts);
            context.register(OperationsAuditReadConfiguration.class); context.refresh();
            var service = context.getBean(OperationsAuditReadService.class);
            assertThatThrownBy(() -> service.list(graph.caller, raw(Map.of()), new java.util.UUID(46, 203)))
                    .isInstanceOfSatisfying(com.onecall.core.operations_iam.subjectread.OperationsSubjectReadService.Failure.class,
                            failure -> assertThat(failure.code()).isEqualTo(com.onecall.core.operations_iam.subjectread.OperationsSubjectReadService.Code.SERVICE_UNAVAILABLE));
            verifyNoInteractions(graph.accessEvents);
        }
    }
    @Test void listWithoutWebOrPurchaseGraphUsesOnlyAuditScope() throws Exception {
        var graph = new OperationsAuditReadTestProviders();
        when(graph.dsl.fetch(anyString(), any(Object[].class)))
                .thenReturn(DSL.using(SQLDialect.POSTGRES).newResult());
        when(graph.scope.scoped(eq(Role.AUDIT), any())).thenAnswer(call -> ((java.util.function.Supplier<?>) call.getArgument(1)).get());
        try (var context = new AnnotationConfigApplicationContext()) {
            context.getEnvironment().setActiveProfiles("persistence");
            context.getEnvironment().getPropertySources().addFirst(new MapPropertySource("test", Map.of("onecall.operations-subject-read.enabled", "true")));
            var beans = context.getBeanFactory();
            beans.registerSingleton("operationsSubjectReadTransactionTemplate", graph.transaction);
            beans.registerSingleton("operationsSubjectReadDsl", graph.dsl);
            beans.registerSingleton("operationsSubjectReadContext", graph.scope);
            beans.registerSingleton("operationsSubjectReadProperties", properties());
            beans.registerSingleton("accessEvents", graph.accessEvents);
            context.register(OperationsAuditReadConfiguration.class, JooqOperationsAuditReader.class);
            context.refresh();
            var service = context.getBean(OperationsAuditReadService.class);
            var successTrace = new java.util.UUID(46, 201);
            var page = service.list(graph.caller, raw(Map.of()), successTrace);
            assertThat(page.items()).isEmpty();
            assertThat(page.nextCursor()).isNull();
            assertThat(page.hasMore()).isFalse();
            assertThat(context.getBeanNamesForType(com.onecall.core.catalog_order.customerorder.CustomerOrderSnapshotReader.class)).isEmpty();
            assertThat(context.getBeanNamesForType(AuditReader.class)).hasSize(1);
            verify(graph.scope).scoped(eq(Role.AUDIT), any());
            verify(graph.accessEvents).append(argThat(event -> event.traceId().equals(successTrace)));
            clearInvocations(graph.accessEvents);
            when(graph.dsl.fetch(anyString(), any(Object[].class))).thenThrow(new org.jooq.exception.DataAccessException("PRIVATE"));
            assertThatThrownBy(() -> service.list(graph.caller, raw(Map.of()), new java.util.UUID(46, 202)))
                    .isInstanceOfSatisfying(com.onecall.core.operations_iam.subjectread.OperationsSubjectReadService.Failure.class,
                            failure -> assertThat(failure.code()).isEqualTo(com.onecall.core.operations_iam.subjectread.OperationsSubjectReadService.Code.SERVICE_UNAVAILABLE));
            verifyNoInteractions(graph.accessEvents);
        }
        assertThat(graph.transaction.isReadOnly()).isTrue();
        assertThat(graph.transaction.getIsolationLevel()).isEqualTo(org.springframework.transaction.TransactionDefinition.ISOLATION_REPEATABLE_READ);
        assertThat(graph.transaction.getPropagationBehavior()).isEqualTo(org.springframework.transaction.TransactionDefinition.PROPAGATION_REQUIRES_NEW);
    }
}
