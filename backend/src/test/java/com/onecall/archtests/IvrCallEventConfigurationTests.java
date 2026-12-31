package com.onecall.archtests;

import com.onecall.core.ivr.internal.callevent.*;
import com.onecall.core.ivr.internal.inboundresolve.*;
import java.nio.file.*;
import java.util.*;
import org.junit.jupiter.api.Test;
import static org.assertj.core.api.Assertions.*;

class IvrCallEventConfigurationTests {
    private String source() throws Exception { return Files.readString(Path.of("src/main/java/com/onecall/core/ivr/internal/callevent/IvrCallEventConfiguration.java")); }
    @Test void keepsDefaultBootPoolFree() {
        try (var context = new org.springframework.context.annotation.AnnotationConfigApplicationContext(IvrCallEventConfiguration.class, IvrCallEventUnavailableProviders.class)) {
            assertThat(context.getBeansOfType(javax.sql.DataSource.class)).isEmpty(); assertThat(context.getBeansOfType(IvrCallEventService.class)).isEmpty();
        }
    }
    @Test void keepsWebOnlyEventRouteUnavailable() throws Exception {
        assertThat(IvrCallEventWebTests.dispatch(IvrCallEventWebTests.request(IvrCallEventWebTests.ROUTE, IvrCallEventWebTests.BODY), null, null).getStatus()).isEqualTo(503);
    }
    @Test void requiresExactlyOneTrustedEventVerifier() throws Exception {
        try (var context = new org.springframework.context.annotation.AnnotationConfigApplicationContext(IvrCallEventUnavailableProviders.class)) {
            assertThat(context.getBean(IvrCallEventProviders.TrustedEventVerifier.class).verify(null, null)).isInstanceOf(IvrInboundProviders.Unavailable.class);
        }
        String filter = Files.readString(Path.of("src/main/java/com/onecall/core/ivr/internal/web/IvrBoundaryFilter.java"));
        assertThat(filter).contains("eventVerifiers.stream().count() != 1");
        var beans = new org.springframework.beans.factory.support.DefaultListableBeanFactory();
        IvrCallEventProviders.TrustedEventVerifier forbidden = (request, body) -> { throw new AssertionError("ambiguous verifier invoked"); };
        beans.registerSingleton("first", forbidden); beans.registerSingleton("second", forbidden);
        var boundary = new com.onecall.core.ivr.internal.web.IvrBoundaryFilter(
                beans.getBeanProvider(IvrInboundProviders.TrustedIngressVerifier.class),
                beans.getBeanProvider(com.onecall.core.ivr.internal.activationconfirm.IvrActivationConfirmProviders.TrustedConfirmationVerifier.class),
                beans.getBeanProvider(com.onecall.core.ivr.internal.directauthorization.IvrDirectAuthorizationProviders.TrustedDirectAuthorizationVerifier.class),
                beans.getBeanProvider(IvrCallEventProviders.TrustedEventVerifier.class), new com.onecall.core.ivr.internal.web.IvrProblemWriter(), "/error");
        var response = new org.springframework.mock.web.MockHttpServletResponse();
        boundary.doFilter(IvrCallEventWebTests.request(IvrCallEventWebTests.ROUTE, IvrCallEventWebTests.BODY), response,
                (request, result) -> { throw new AssertionError("ambiguous verifier admitted"); });
        assertThat(response.getStatus()).isEqualTo(503);
    }
    @Test void requiresExactlyOneD10Cipher() throws Exception {
        try (var context = new org.springframework.context.annotation.AnnotationConfigApplicationContext(IvrCallEventUnavailableProviders.class)) {
            assertThat(context.getBean(IvrCallEventProviders.EventPayloadCipher.class).seal(null, null)).isInstanceOf(IvrInboundProviders.Unavailable.class);
        }
        assertThat(source()).contains("ciphers.stream().count() != 1");
        for (int count : List.of(0, 2)) {
            var dataSource = org.mockito.Mockito.mock(javax.sql.DataSource.class);
            var manager = new org.springframework.jdbc.datasource.DataSourceTransactionManager(dataSource); manager.setRollbackOnCommitFailure(true);
            var write = new org.springframework.transaction.support.TransactionTemplate(manager);
            write.setPropagationBehavior(3); write.setIsolationLevel(2); write.setTimeout(5);
            var read = new org.springframework.transaction.support.TransactionTemplate(manager);
            read.setPropagationBehavior(3); read.setIsolationLevel(2); read.setTimeout(5); read.setReadOnly(true);
            var beans = new org.springframework.beans.factory.support.DefaultListableBeanFactory();
            for (int index = 0; index < count; index++) beans.registerSingleton("cipher" + index,
                    (IvrCallEventProviders.EventPayloadCipher) (body, context) -> { throw new AssertionError("ambiguous cipher invoked"); });
            assertThatThrownBy(() -> org.springframework.test.util.ReflectionTestUtils.invokeMethod(new IvrCallEventConfiguration(), "ivrCallEventService",
                    dataSource, org.mockito.Mockito.mock(org.jooq.DSLContext.class), new IvrInboundPersistenceProperties(null, null, null), write, read,
                    org.mockito.Mockito.mock(IvrCallEventRepository.class), org.mockito.Mockito.mock(com.onecall.core.entitlement_metering.ivrreservation.IvrCallUsageSettlement.class),
                    beans.getBeanProvider(IvrCallEventProviders.EventPayloadCipher.class))).isInstanceOf(IvrInboundResolveException.class);
            org.mockito.Mockito.verifyNoInteractions(dataSource);
        }
    }
    @Test void reusesQualifiedIvrTransactionInfrastructure() throws Exception {
        assertThat(source()).contains("@Qualifier(\"ivrInboundDataSource\")", "@Qualifier(\"ivrInboundDsl\")", "ivrInboundWriteTransaction", "ivrInboundReadTransaction")
                .doesNotContain("new Hikari", "new DataSourceTransactionManager");
    }
    @Test void rejectsWrongTemplatesIsolationAndConnection() throws Exception {
        assertThat(source()).contains("manager.getDataSource() != source", "isRollbackOnCommitFailure()", "getTimeout() != 5", "PROPAGATION_REQUIRES_NEW", "ISOLATION_READ_COMMITTED", "write.isReadOnly()", "!read.isReadOnly()");
        for (int invalid = 0; invalid < 7; invalid++) {
            var source = org.mockito.Mockito.mock(javax.sql.DataSource.class);
            var manager = new org.springframework.jdbc.datasource.DataSourceTransactionManager(source);
            manager.setRollbackOnCommitFailure(invalid != 0);
            var write = new org.springframework.transaction.support.TransactionTemplate(manager);
            write.setPropagationBehavior(invalid == 1 ? 0 : 3); write.setIsolationLevel(invalid == 2 ? 4 : 2);
            write.setTimeout(invalid == 3 ? 4 : 5); write.setReadOnly(invalid == 4);
            var read = new org.springframework.transaction.support.TransactionTemplate(manager);
            read.setPropagationBehavior(3); read.setIsolationLevel(2); read.setTimeout(5); read.setReadOnly(invalid != 5);
            var ciphers = new org.springframework.beans.factory.support.DefaultListableBeanFactory();
            IvrCallEventProviders.EventPayloadCipher cipher = (body, context) -> new IvrInboundProviders.Unavailable<>();
            ciphers.registerSingleton("cipher", cipher);
            if (invalid == 6) ciphers.registerSingleton("secondCipher", cipher);
            assertThatThrownBy(() -> org.springframework.test.util.ReflectionTestUtils.invokeMethod(new IvrCallEventConfiguration(), "ivrCallEventService",
                    source, org.mockito.Mockito.mock(org.jooq.DSLContext.class), new IvrInboundPersistenceProperties(null, null, null), write, read,
                    org.mockito.Mockito.mock(IvrCallEventRepository.class), org.mockito.Mockito.mock(com.onecall.core.entitlement_metering.ivrreservation.IvrCallUsageSettlement.class),
                    ciphers.getBeanProvider(IvrCallEventProviders.EventPayloadCipher.class))).isInstanceOf(IvrInboundResolveException.class);
            org.mockito.Mockito.verifyNoInteractions(source);
        }
    }
    @Test void wiresSettlementInsideExistingNamedInterface() throws Exception {
        assertThat(Files.readString(Path.of("src/main/java/com/onecall/core/entitlement_metering/internal/ivrreservation/IvrCallUsageReservationConfiguration.java"))).contains("ivrCallUsageSettlement", "DefaultIvrCallUsageSettlement");
        assertThat(Files.readString(Path.of("src/main/java/com/onecall/core/entitlement_metering/ivrreservation/package-info.java"))).contains("ivr-call-usage-reservation");
    }
    @Test void registersOnlyExistingFilterAndOperation() throws Exception {
        assertThat(Files.readString(Path.of("src/main/java/com/onecall/core/ivr/internal/web/IvrWebConfiguration.java"))).contains("eventVerifiers", "Ordered.HIGHEST_PRECEDENCE");
        assertThat(Files.readString(Path.of("src/main/java/com/onecall/core/ivr/internal/web/IvrCallEventController.java"))).contains("/api/v1/ivr/calls/{callId}/events");
        assertThat(IvrCallEventProviders.ExecutionAttestation.class.isSealed()).isTrue(); assertThat(IvrCallEventProviders.ExecutionAttestation.class.getPermittedSubclasses()).hasSize(2);
    }
}
