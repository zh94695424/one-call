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
    }
}
