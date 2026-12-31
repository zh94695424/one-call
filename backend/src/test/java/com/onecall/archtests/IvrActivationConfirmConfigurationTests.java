package com.onecall.archtests;

import com.onecall.core.ivr.internal.activationconfirm.*;
import java.nio.file.*;
import java.util.*;
import org.junit.jupiter.api.Test;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;
import static org.assertj.core.api.Assertions.*;

class IvrActivationConfirmConfigurationTests {
    @Test void keepsDefaultBootstrapPoolFreeAndUnavailable() {
        try (var context = new AnnotationConfigApplicationContext()) {
            context.register(IvrActivationConfirmConfiguration.class,
                    com.onecall.core.activation_consent.internal.ivrconfirmation.IvrActivationConfirmationConfiguration.class,
                    com.onecall.core.entitlement_metering.internal.ivractivationtrial.IvrActivationTrialConfiguration.class);
            context.refresh(); assertThat(context.getBeansOfType(javax.sql.DataSource.class)).isEmpty(); assertThat(context.getBeansOfType(IvrActivationConfirmService.class)).isEmpty();
        }
    }
    @Test void bindsOwnersToExistingInboundSourceAndManager() throws Exception {
        for (String path : List.of("ivr/internal/activationconfirm/IvrActivationConfirmConfiguration.java", "activation_consent/internal/ivrconfirmation/IvrActivationConfirmationConfiguration.java", "entitlement_metering/internal/ivractivationtrial/IvrActivationTrialConfiguration.java")) {
            String source = Files.readString(Path.of("src/main/java/com/onecall/core/" + path)); assertThat(source).contains("ivrInboundDataSource", "ivrInboundDsl", "onecall.ivr-inbound", "persistence").doesNotContain("new Hikari", "customerActivation");
        }
    }
    @Test void rejectsMissingAmbiguousAndUnavailableProviders() {
        try (var context = new AnnotationConfigApplicationContext(IvrActivationConfirmUnavailableProviders.class)) {
            assertThat(context.getBean(IvrActivationConfirmProviders.TrustedConfirmationVerifier.class).verify(new org.springframework.mock.web.MockHttpServletRequest(), null))
                    .isInstanceOf(com.onecall.core.ivr.internal.inboundresolve.IvrInboundProviders.Unavailable.class);
        }
        var beans = new org.springframework.beans.factory.support.DefaultListableBeanFactory();
        assertThat(beans.getBeanProvider(IvrActivationConfirmProviders.TrustedConfirmationVerifier.class).stream().count()).isZero();
        for (String name : List.of("first", "second")) beans.registerSingleton(name, (IvrActivationConfirmProviders.TrustedConfirmationVerifier) (request, body) -> new com.onecall.core.ivr.internal.inboundresolve.IvrInboundProviders.Unavailable<>());
        assertThat(beans.getBeanProvider(IvrActivationConfirmProviders.TrustedConfirmationVerifier.class).stream().count()).isEqualTo(2);
    }
    @Test void requiresMandatoryWritableWitnessedOwnerTransactions() throws Exception {
        for (Class<?> owner : List.of(com.onecall.core.activation_consent.internal.ivrconfirmation.DefaultIvrActivationConfirmation.class,
                com.onecall.core.entitlement_metering.internal.ivractivationtrial.DefaultIvrActivationTrial.class)) {
            int admitted = 0;
            for (var method : owner.getDeclaredMethods()) {
                var transaction = method.getAnnotation(org.springframework.transaction.annotation.Transactional.class);
                if (transaction != null) { admitted++; assertThat(transaction.transactionManager()).isEqualTo("ivrInboundTransactionManager"); assertThat(transaction.propagation()).isEqualTo(org.springframework.transaction.annotation.Propagation.MANDATORY); }
            }
            assertThat(admitted).isEqualTo(2);
        }
        String source = Files.readString(Path.of("src/main/java/com/onecall/core/ivr/internal/activationconfirm/IvrActivationConfirmConfiguration.java"));
        assertThat(source).contains("isRollbackOnCommitFailure()", "getTimeout() != 5", "PROPAGATION_REQUIRES_NEW", "ISOLATION_READ_COMMITTED", "write.isReadOnly()", "read.isReadOnly()", "write.getTransactionManager() != read.getTransactionManager()", "inbound.validateStartup()");
        for (String fault : List.of("manager", "source", "rollback", "timeout", "propagation", "isolation", "write-readonly", "read-write", "different-manager", "startup")) {
            var dataSource = org.mockito.Mockito.mock(javax.sql.DataSource.class); var dsl = org.mockito.Mockito.mock(org.jooq.DSLContext.class);
            var manager = new org.springframework.jdbc.datasource.DataSourceTransactionManager(fault.equals("source") ? org.mockito.Mockito.mock(javax.sql.DataSource.class) : dataSource);
            manager.setRollbackOnCommitFailure(!fault.equals("rollback"));
            var write = new org.springframework.transaction.support.TransactionTemplate(manager); var read = new org.springframework.transaction.support.TransactionTemplate(manager);
            for (var transaction : List.of(write, read)) { transaction.setTimeout(5); transaction.setPropagationBehavior(3); transaction.setIsolationLevel(2); }
            read.setReadOnly(true);
            switch (fault) {
                case "manager" -> write.setTransactionManager(org.mockito.Mockito.mock(org.springframework.transaction.PlatformTransactionManager.class));
                case "timeout" -> read.setTimeout(4);
                case "propagation" -> write.setPropagationBehavior(0);
                case "isolation" -> read.setIsolationLevel(8);
                case "write-readonly" -> write.setReadOnly(true);
                case "read-write" -> read.setReadOnly(false);
                case "different-manager" -> { var other = new org.springframework.jdbc.datasource.DataSourceTransactionManager(dataSource); other.setRollbackOnCommitFailure(true); read.setTransactionManager(other); }
            }
            var beans = new org.springframework.beans.factory.support.DefaultListableBeanFactory();
            for (Class<?> type : List.of(com.onecall.core.ivr.internal.customeroutboundtask.OutboundTaskPhoneCipher.class,
                    com.onecall.core.ivr.internal.inboundresolve.IvrInboundProviders.NumberIndex.class,
                    com.onecall.core.ivr.internal.inboundresolve.IvrInboundProviders.ApprovedInputs.class,
                    com.onecall.core.ivr.internal.inboundresolve.IvrInboundProviders.DecisionCipher.class)) beans.registerSingleton(type.getSimpleName(), org.mockito.Mockito.mock(type));
            assertThatThrownBy(() -> org.springframework.test.util.ReflectionTestUtils.invokeMethod(new IvrActivationConfirmConfiguration(), "ivrActivationConfirmService", dataSource, dsl,
                    new com.onecall.core.ivr.internal.inboundresolve.IvrInboundPersistenceProperties("jdbc:postgresql://localhost/db", "login", "disposable"), write, read, null, null, null, null, null,
                    beans.getBeanProvider(com.onecall.core.ivr.internal.customeroutboundtask.OutboundTaskPhoneCipher.class), beans.getBeanProvider(com.onecall.core.ivr.internal.inboundresolve.IvrInboundProviders.NumberIndex.class),
                    beans.getBeanProvider(com.onecall.core.ivr.internal.inboundresolve.IvrInboundProviders.ApprovedInputs.class), beans.getBeanProvider(com.onecall.core.ivr.internal.inboundresolve.IvrInboundProviders.DecisionCipher.class)))
                    .as(fault).isInstanceOf(com.onecall.core.ivr.internal.inboundresolve.IvrInboundResolveException.class);
            if (fault.equals("startup")) org.mockito.Mockito.verify(dataSource).getConnection(); else org.mockito.Mockito.verifyNoInteractions(dataSource, dsl);
        }
    }
    @Test void requiresExactFourRoleCredentialWithoutSubsetFallback() throws Exception {
        String source = Files.readString(Path.of("src/main/java/com/onecall/core/ivr/internal/inboundresolve/JooqIvrInboundResolveRepository.java"));
        assertThat(source).contains("setRoles.equals(Set.of(\"ivr_role\", \"subject_number_role\", \"entitlement_metering_role\", \"activation_consent_role\"))", "directRoles.equals(setRoles)", "pg_default_acl", "pg_db_role_setting").doesNotContain("setRoles.containsAll", "GRANT ", "CREATE ROLE ");
    }
    @Test void preservesCustomerTrialAndResolveConfiguration() throws Exception {
        String web = Files.readString(Path.of("src/main/java/com/onecall/core/ivr/internal/web/IvrWebConfiguration.java"));
        assertThat(web).contains("Ordered.HIGHEST_PRECEDENCE", "DispatcherType.REQUEST, DispatcherType.ERROR", "confirmationVerifiers");
        String customer = Files.readString(Path.of("src/main/java/com/onecall/core/customer_iam/internal/web/CustomerBoundaryFilter.java"));
        assertThat(customer).contains("/api/v1/ivr/inbound/resolve", "/activation-confirmations", "request.getDispatcherType() == jakarta.servlet.DispatcherType.REQUEST", "canonicalRoute");
        assertThat(customer).doesNotContain("core.ivr.internal", "/api/v1/ivr/**");
        var beans = new org.springframework.beans.factory.support.DefaultListableBeanFactory();
        beans.registerSingleton("customer", (com.onecall.core.customer_iam.internal.security.CustomerSessionVerifier) (bearer, audience) ->
                new com.onecall.core.customer_iam.internal.security.VerifiedCustomerSession(UUID.randomUUID(), com.onecall.core.customer_iam.internal.application.TrustedCustomerCaller.Channel.WEB, audience,
                        new com.onecall.core.customer_iam.internal.application.SelectedCustomerWorkspace(com.onecall.core.customer_iam.internal.application.CustomerContext.WorkspaceType.PERSONAL, null)));
        var customerFilter = new com.onecall.core.customer_iam.internal.web.CustomerBoundaryFilter(new com.onecall.core.customer_iam.internal.security.CustomerBearerAuthenticator(
                beans.getBeanProvider(com.onecall.core.customer_iam.internal.security.CustomerSessionVerifier.class)), new com.onecall.core.customer_iam.internal.web.CustomerProblemWriter());
        var ivr = new com.onecall.core.ivr.internal.web.IvrBoundaryFilter(beans.getBeanProvider(com.onecall.core.ivr.internal.inboundresolve.IvrInboundProviders.TrustedIngressVerifier.class),
                beans.getBeanProvider(IvrActivationConfirmProviders.TrustedConfirmationVerifier.class),beans.getBeanProvider(com.onecall.core.ivr.internal.directauthorization.IvrDirectAuthorizationProviders.TrustedDirectAuthorizationVerifier.class), beans.getBeanProvider(com.onecall.core.ivr.internal.callevent.IvrCallEventProviders.TrustedEventVerifier.class), new com.onecall.core.ivr.internal.web.IvrProblemWriter(), "/error");
        for (String path : List.of("/api/v1/public/shares/code", "/api/v1/operations/subjects", "/api/v1/customer/me", "/api/v1/ivr/other")) {
            for (boolean authorized : List.of(false, true)) {
                var request = new org.springframework.mock.web.MockHttpServletRequest("GET", path); request.setServletPath(path);
                if (authorized && path.contains("/customer/")) request.addHeader("Authorization", "Bearer opaque-session");
                var response = new org.springframework.mock.web.MockHttpServletResponse(); var calls = new java.util.concurrent.atomic.AtomicInteger();
                ivr.doFilter(request, response, (incoming, outgoing) -> customerFilter.doFilter(incoming, outgoing, (trusted, result) -> {
                    calls.incrementAndGet(); if (path.contains("/customer/")) assertThat(((jakarta.servlet.http.HttpServletRequest) trusted).getUserPrincipal()).isNotNull();
                }));
                int expected = path.contains("/ivr/") ? 404 : path.contains("/customer/") && !authorized ? 401 : 200;
                assertThat(response.getStatus()).as(path).isEqualTo(expected); assertThat(calls.get()).isEqualTo(expected == 200 ? 1 : 0);
            }
        }
    }
}
