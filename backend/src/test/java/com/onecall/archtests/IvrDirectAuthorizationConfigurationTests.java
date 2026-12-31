package com.onecall.archtests;

import com.onecall.core.ivr.internal.directauthorization.*;
import com.onecall.core.ivr.internal.inboundresolve.*;
import com.onecall.core.ivr.internal.inboundresolve.IvrInboundResolveService.*;
import com.onecall.core.ivr.internal.web.*;
import java.nio.file.*;
import java.time.Instant;
import java.util.*;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.support.DefaultListableBeanFactory;
import static org.assertj.core.api.Assertions.*;

class IvrDirectAuthorizationConfigurationTests {
    private String source() throws Exception { return Files.readString(Path.of("src/main/java/com/onecall/core/ivr/internal/directauthorization/IvrDirectAuthorizationConfiguration.java")); }
    @Test void keepsDefaultBootstrapNonWebPoolFreeAndUnavailable() {
        try (var context = new org.springframework.context.annotation.AnnotationConfigApplicationContext(IvrDirectAuthorizationUnavailableProviders.class)) {
            var verifier = context.getBean(IvrDirectAuthorizationProviders.TrustedDirectAuthorizationVerifier.class);
            assertThat(verifier.verify(new org.springframework.mock.web.MockHttpServletRequest(), null)).isInstanceOf(IvrInboundProviders.Unavailable.class);
            assertThat(context.getBeansOfType(javax.sql.DataSource.class)).isEmpty();
        }
        try (var context = new org.springframework.context.annotation.AnnotationConfigApplicationContext(IvrDirectAuthorizationConfiguration.class)) {
            assertThat(context.getBeansOfType(javax.sql.DataSource.class)).isEmpty(); assertThat(context.getBeansOfType(IvrDirectAuthorizationService.class)).isEmpty();
            assertThat(context.getBeansOfType(org.springframework.boot.web.server.servlet.context.ServletWebServerApplicationContext.class)).isEmpty();
        }
    }
    @Test void reusesExactInboundDataSourceManagerAndOwnerBeans() throws Exception {
        assertThat(source()).contains("@Qualifier(\"ivrInboundDataSource\")", "@Qualifier(\"ivrInboundDsl\")", "IvrSubjectIdentity subjects", "IvrCallUsageReservation usage")
                .doesNotContain("HikariConfig", "new DataSourceTransactionManager", "IvrActivationConfirmation", "IvrActivationTrial");
    }
    @Test void requiresExactTransactionAndFourRoleCredentialContract() throws Exception {
        assertThat(source()).contains("isRollbackOnCommitFailure()", "getTimeout() != 5", "PROPAGATION_REQUIRES_NEW", "ISOLATION_READ_COMMITTED", "write.isReadOnly()", "!read.isReadOnly()", "inbound.validateStartup()");
        String owner = Files.readString(Path.of("src/main/java/com/onecall/core/ivr/internal/inboundresolve/JooqIvrInboundResolveRepository.java"));
        assertThat(owner).contains("setRoles.equals(Set.of(\"ivr_role\", \"subject_number_role\", \"entitlement_metering_role\", \"activation_consent_role\"))");
        for (String fault : List.of("manager", "source", "rollback", "timeout", "propagation", "isolation", "write-readonly", "read-write", "different-manager", "startup")) {
            var source = org.mockito.Mockito.mock(javax.sql.DataSource.class); var dsl = org.mockito.Mockito.mock(org.jooq.DSLContext.class);
            var manager = new org.springframework.jdbc.datasource.DataSourceTransactionManager(fault.equals("source") ? org.mockito.Mockito.mock(javax.sql.DataSource.class) : source);
            manager.setRollbackOnCommitFailure(!fault.equals("rollback"));
            var write = new org.springframework.transaction.support.TransactionTemplate(manager); var read = new org.springframework.transaction.support.TransactionTemplate(manager);
            for (var transaction : List.of(write, read)) { transaction.setTimeout(5); transaction.setPropagationBehavior(3); transaction.setIsolationLevel(2); } read.setReadOnly(true);
            switch (fault) {
                case "manager" -> write.setTransactionManager(org.mockito.Mockito.mock(org.springframework.transaction.PlatformTransactionManager.class));
                case "timeout" -> read.setTimeout(4);
                case "propagation" -> write.setPropagationBehavior(0);
                case "isolation" -> read.setIsolationLevel(8);
                case "write-readonly" -> write.setReadOnly(true);
                case "read-write" -> read.setReadOnly(false);
                case "different-manager" -> { var other = new org.springframework.jdbc.datasource.DataSourceTransactionManager(source); other.setRollbackOnCommitFailure(true); read.setTransactionManager(other); }
            }
            var beans = new DefaultListableBeanFactory();
            assertThatThrownBy(() -> org.springframework.test.util.ReflectionTestUtils.invokeMethod(new IvrDirectAuthorizationConfiguration(), "ivrDirectAuthorizationService", source, dsl,
                    new IvrInboundPersistenceProperties("jdbc:postgresql:unused", "login", "secret"), write, read,
                    org.mockito.Mockito.mock(IvrDirectAuthorizationRepository.class), org.mockito.Mockito.mock(com.onecall.core.ivr.internal.activationconfirm.IvrActivationConfirmRepository.class),
                    org.mockito.Mockito.mock(com.onecall.core.subject_number.ivrinbound.IvrSubjectIdentity.class), org.mockito.Mockito.mock(com.onecall.core.entitlement_metering.ivrreservation.IvrCallUsageReservation.class),
                    beans.getBeanProvider(IvrInboundProviders.NumberIndex.class), beans.getBeanProvider(IvrInboundProviders.ApprovedInputs.class), beans.getBeanProvider(IvrInboundProviders.DecisionCipher.class)))
                    .as(fault).isInstanceOf(IvrInboundResolveException.class);
            if (fault.equals("startup")) org.mockito.Mockito.verify(source).getConnection(); else org.mockito.Mockito.verifyNoInteractions(source, dsl);
        }
    }
    @Test void rejectsMissingAmbiguousThrowingAndUnavailableProviders() throws Exception {
        var beans = new DefaultListableBeanFactory();
        var controller = new IvrDirectAuthorizationController(beans.getBeanProvider(IvrDirectAuthorizationService.class));
        assertThatThrownBy(() -> controller.authorizeIvrDirectOutbound(new org.springframework.mock.web.MockHttpServletRequest())).isInstanceOf(IvrInboundResolveException.class);
        beans.registerSingleton("one", (IvrDirectAuthorizationService) invocation -> { throw IvrInboundResolveException.unavailable(); });
        beans.registerSingleton("two", (IvrDirectAuthorizationService) invocation -> { throw IvrInboundResolveException.unavailable(); });
        assertThat(beans.getBeanProvider(IvrDirectAuthorizationService.class).stream().count()).isEqualTo(2);
        var providers = new com.onecall.archtests.support.TrustedIvrTestProviders();
        providerClosure(IvrInboundProviders.NumberIndex.class, providers.numbers(),
                () -> number -> new IvrInboundProviders.Unavailable<>(),
                value -> IvrInboundProviders.required(value.hmac("12345678")));
        providerClosure(IvrInboundProviders.ApprovedInputs.class,
                () -> new IvrInboundProviders.Available<>(new IvrInboundProviders.ApprovedConfiguration("prompt", "policy", "1", "IVR",
                        new com.onecall.core.entitlement_metering.ivrreservation.IvrCallUsageReservation.ApprovedInput("SOLE_ELIGIBLE", "1", 30L, null, java.time.Duration.ofSeconds(20), null))),
                () -> () -> new IvrInboundProviders.Unavailable<>(),
                value -> IvrInboundProviders.required(value.current()));
        providerClosure(IvrInboundProviders.DecisionCipher.class, providers.decisions(),
                () -> new IvrInboundProviders.DecisionCipher() {
                    public IvrInboundProviders.Result<IvrInboundProviders.Envelope> seal(byte[] bytes, IvrInboundProviders.Purpose purpose, IvrInboundProviders.DataClass dataClass) { return new IvrInboundProviders.Unavailable<>(); }
                    public IvrInboundProviders.Result<byte[]> open(IvrInboundProviders.Envelope envelope, IvrInboundProviders.Purpose purpose, IvrInboundProviders.DataClass dataClass) { return new IvrInboundProviders.Unavailable<>(); }
                }, value -> IvrInboundProviders.required(value.seal(new byte[] {1}, IvrInboundProviders.Purpose.IVR_DECISION, IvrInboundProviders.DataClass.D08)));
        var envelope = IvrInboundProviders.required(providers.decisions().seal(new byte[] {1}, IvrInboundProviders.Purpose.IVR_DECISION, IvrInboundProviders.DataClass.D08));
        providerClosure(IvrInboundProviders.DecisionCipher.class, providers.decisions(), () -> new IvrInboundProviders.DecisionCipher() {
            public IvrInboundProviders.Result<IvrInboundProviders.Envelope> seal(byte[] bytes, IvrInboundProviders.Purpose purpose, IvrInboundProviders.DataClass dataClass) { return new IvrInboundProviders.Unavailable<>(); }
            public IvrInboundProviders.Result<byte[]> open(IvrInboundProviders.Envelope value, IvrInboundProviders.Purpose purpose, IvrInboundProviders.DataClass dataClass) { return new IvrInboundProviders.Unavailable<>(); }
        }, value -> IvrInboundProviders.required(value.open(envelope, IvrInboundProviders.Purpose.IVR_DECISION, IvrInboundProviders.DataClass.D08)));
        for (Class<?> type : List.of(IvrDirectAuthorizationProviders.TrustedDirectAuthorizationVerifier.class, IvrDirectAuthorizationService.class)) {
            for (String mode : List.of("missing", "ambiguous", "throwing", "unavailable")) {
                var scenario = new DefaultListableBeanFactory();
                var calls = new java.util.concurrent.atomic.AtomicInteger();
                var line = new IvrInboundProviders.VerifiedFacts(IvrInboundProviders.CallerObservation.TRUSTED, "12345678", "MOBILE", "87654321", "node", "INBOUND", UUID.randomUUID(), "call", "v1", "prompt");
                var facts = new IvrDirectAuthorizationProviders.VerifiedDirectAuthorization(line, UUID.randomUUID(), "12345645", "accept", "confirmed", true);
                IvrDirectAuthorizationProviders.TrustedDirectAuthorizationVerifier verifier = (request, body) -> new IvrInboundProviders.Available<>(facts);
                IvrDirectAuthorizationService service = invocation -> { calls.incrementAndGet(); throw new AssertionError("fallback service invoked"); };
                if (type == IvrDirectAuthorizationProviders.TrustedDirectAuthorizationVerifier.class) {
                    scenario.registerSingleton("service", service);
                    if (!mode.equals("missing")) scenario.registerSingleton("verifier", (IvrDirectAuthorizationProviders.TrustedDirectAuthorizationVerifier) (request, body) -> {
                        if (mode.equals("throwing")) throw new IllegalStateException("private-provider-canary");
                        return new IvrInboundProviders.Unavailable<>();
                    });
                    if (mode.equals("ambiguous")) scenario.registerSingleton("otherVerifier", verifier);
                } else {
                    scenario.registerSingleton("verifier", verifier);
                    if (!mode.equals("missing")) scenario.registerSingleton("service", (IvrDirectAuthorizationService) invocation -> {
                        if (mode.equals("throwing")) throw new IllegalStateException("private-provider-canary");
                        throw IvrInboundResolveException.unavailable();
                    });
                    if (mode.equals("ambiguous")) scenario.registerSingleton("otherService", service);
                }
                var request = new org.springframework.mock.web.MockHttpServletRequest("POST", "/api/v1/ivr/calls/call/outbound-authorizations");
                request.setServletPath(request.getRequestURI()); request.setContentType("application/json");
                request.setContent("{\"eventId\":\"event\",\"callee\":\"12345645\",\"promptVersion\":\"prompt\",\"confirmationKey\":\"accept\",\"confirmationContent\":\"confirmed\"}".getBytes(java.nio.charset.StandardCharsets.UTF_8));
                for (String header : List.of("SIGNATURE", "TIMESTAMP", "NONCE")) request.addHeader("X-ONECALL-" + header, "trusted");
                var response = new org.springframework.mock.web.MockHttpServletResponse();
                var filter = new IvrBoundaryFilter(scenario.getBeanProvider(IvrInboundProviders.TrustedIngressVerifier.class),
                        scenario.getBeanProvider(com.onecall.core.ivr.internal.activationconfirm.IvrActivationConfirmProviders.TrustedConfirmationVerifier.class),
                        scenario.getBeanProvider(IvrDirectAuthorizationProviders.TrustedDirectAuthorizationVerifier.class), scenario.getBeanProvider(com.onecall.core.ivr.internal.callevent.IvrCallEventProviders.TrustedEventVerifier.class), new IvrProblemWriter(), "/error");
                filter.doFilter(request, response, (incoming, outgoing) -> new IvrDirectAuthorizationController(scenario.getBeanProvider(IvrDirectAuthorizationService.class))
                        .authorizeIvrDirectOutbound((jakarta.servlet.http.HttpServletRequest) incoming));
                assertThat(response.getStatus()).as(type.getSimpleName() + "/" + mode).isEqualTo(type == IvrDirectAuthorizationService.class && mode.equals("throwing") ? 500 : 503);
                assertThat(response.getContentAsString()).doesNotContain("private-provider-canary", "12345645", "confirmed");
                assertThat(calls).hasValue(0);
            }
        }
    }
    private <Value> void providerClosure(Class<Value> type, Value available, java.util.function.Supplier<Value> unavailable,
            java.util.function.Consumer<Value> operation) {
        var calls = new java.util.concurrent.atomic.AtomicInteger();
        var empty = new DefaultListableBeanFactory();
        assertThatThrownBy(() -> unique(empty, type)).isInstanceOf(IvrInboundResolveException.class);
        empty.registerSingleton("one", available); empty.registerSingleton("two", unavailable.get());
        assertThatThrownBy(() -> unique(empty, type)).isInstanceOf(IvrInboundResolveException.class);
        var throwing = new DefaultListableBeanFactory();
        var definition = new org.springframework.beans.factory.support.RootBeanDefinition(type);
        definition.setInstanceSupplier(() -> { calls.incrementAndGet(); throw new IllegalStateException("private-provider-canary"); });
        throwing.registerBeanDefinition("throwing", definition);
        assertThatThrownBy(() -> unique(throwing, type)).isInstanceOf(RuntimeException.class);
        assertThat(calls).hasValue(1);
        var methodThrows = new DefaultListableBeanFactory();
        methodThrows.registerSingleton("throwing-operation", java.lang.reflect.Proxy.newProxyInstance(type.getClassLoader(), new Class<?>[] {type}, (proxy, method, arguments) -> {
            if (method.getDeclaringClass() == Object.class) return "provider[redacted]";
            calls.incrementAndGet(); throw new IllegalStateException("private-provider-canary");
        }));
        assertThatThrownBy(() -> operation.accept(unique(methodThrows, type))).isInstanceOf(RuntimeException.class);
        assertThat(calls).hasValue(2);
        var closed = new DefaultListableBeanFactory(); closed.registerSingleton("unavailable", unavailable.get());
        assertThatThrownBy(() -> operation.accept(unique(closed, type))).isInstanceOf(IvrInboundResolveException.class);
        var positive = new DefaultListableBeanFactory(); positive.registerSingleton("available", available);
        assertThat(unique(positive, type)).isSameAs(available); operation.accept(unique(positive, type));
    }
    private <Value> Value unique(DefaultListableBeanFactory beans, Class<Value> type) {
        var providers = new com.onecall.archtests.support.TrustedIvrTestProviders();
        if (type != IvrInboundProviders.NumberIndex.class) beans.registerSingleton("numberIndex", providers.numbers());
        if (type != IvrInboundProviders.DecisionCipher.class) beans.registerSingleton("decisionCipher", providers.decisions());
        if (type != IvrInboundProviders.ApprovedInputs.class) beans.registerSingleton("approvedInputs", (IvrInboundProviders.ApprovedInputs) () -> new IvrInboundProviders.Unavailable<>());
        var source = org.mockito.Mockito.mock(javax.sql.DataSource.class); var dsl = org.mockito.Mockito.mock(org.jooq.DSLContext.class);
        var manager = new org.springframework.jdbc.datasource.DataSourceTransactionManager(source); manager.setRollbackOnCommitFailure(true);
        var write = new org.springframework.transaction.support.TransactionTemplate(manager); var read = new org.springframework.transaction.support.TransactionTemplate(manager);
        for (var template : List.of(write, read)) { template.setTimeout(5); template.setPropagationBehavior(3); template.setIsolationLevel(2); }
        read.setReadOnly(true);
        try (var construction = org.mockito.Mockito.mockConstruction(JooqIvrInboundResolveRepository.class)) {
            IvrDirectAuthorizationService service = org.springframework.test.util.ReflectionTestUtils.invokeMethod(new IvrDirectAuthorizationConfiguration(), "ivrDirectAuthorizationService",
                    source, dsl, new IvrInboundPersistenceProperties("jdbc:postgresql:unused", "login", "secret"), write, read,
                    org.mockito.Mockito.mock(IvrDirectAuthorizationRepository.class), org.mockito.Mockito.mock(com.onecall.core.ivr.internal.activationconfirm.IvrActivationConfirmRepository.class),
                    org.mockito.Mockito.mock(com.onecall.core.subject_number.ivrinbound.IvrSubjectIdentity.class), org.mockito.Mockito.mock(com.onecall.core.entitlement_metering.ivrreservation.IvrCallUsageReservation.class),
                    beans.getBeanProvider(IvrInboundProviders.NumberIndex.class), beans.getBeanProvider(IvrInboundProviders.ApprovedInputs.class), beans.getBeanProvider(IvrInboundProviders.DecisionCipher.class));
            org.mockito.Mockito.verify(construction.constructed().getFirst()).validateStartup(); org.mockito.Mockito.verifyNoInteractions(source, dsl);
            Object selected = type == IvrInboundProviders.DecisionCipher.class
                    ? org.springframework.test.util.ReflectionTestUtils.getField(org.springframework.test.util.ReflectionTestUtils.getField(service, "codec"), "cipher")
                    : org.springframework.test.util.ReflectionTestUtils.getField(service, type == IvrInboundProviders.NumberIndex.class ? "numbers" : "inputs");
            return type.cast(selected);
        } finally {
            for (String name : List.of("numberIndex", "decisionCipher", "approvedInputs")) if (beans.containsSingleton(name)) beans.destroySingleton(name);
        }
    }
    @Test void preservesExistingDecisionConstructorsAndOwnerConfiguration() {
        Instant at = Instant.now();
        var legacy = new Decision(UUID.randomUUID(), "call", Action.ENTER_CALLEE, CallerState.ACTIVE, TaskMatch.NONE, "NO_VALID_TASK", 100, at, null, null, null, at, null);
        var confirmation = new Decision(UUID.randomUUID(), "call", "ACTIVATION_NEXT_ACTION", Action.ENTER_CALLEE, CallerState.ACTIVE, TaskMatch.NONE, "NO_VALID_TASK", 100, at, null, null, null, at, null);
        assertThat(legacy.authorization()).isNull(); assertThat(confirmation.authorization()).isNull();
        assertThat(IvrInboundDecisionCodec.projection(legacy, true)).hasSize(14);
        assertThat(IvrInboundDecisionCodec.projection(confirmation, true)).hasSize(14);
    }
    @Test void registersOneHighestPrecedenceBoundaryForRequestAndError() {
        var beans = new DefaultListableBeanFactory();
        var registration = org.springframework.test.util.ReflectionTestUtils.invokeMethod(new IvrWebConfiguration(), "ivrBoundaryFilterRegistration",
                beans.getBeanProvider(IvrInboundProviders.TrustedIngressVerifier.class),
                beans.getBeanProvider(com.onecall.core.ivr.internal.activationconfirm.IvrActivationConfirmProviders.TrustedConfirmationVerifier.class),
                beans.getBeanProvider(IvrDirectAuthorizationProviders.TrustedDirectAuthorizationVerifier.class), beans.getBeanProvider(com.onecall.core.ivr.internal.callevent.IvrCallEventProviders.TrustedEventVerifier.class), new IvrProblemWriter(), "/custom-error");
        assertThat(registration).isInstanceOf(org.springframework.boot.web.servlet.FilterRegistrationBean.class);
        assertThat(((org.springframework.boot.web.servlet.FilterRegistrationBean<?>) registration).getOrder()).isEqualTo(org.springframework.core.Ordered.HIGHEST_PRECEDENCE);
        var filter = (org.springframework.boot.web.servlet.FilterRegistrationBean<?>) registration;
        assertThat(filter.getUrlPatterns()).containsExactly("/*");
        assertThat((java.util.EnumSet<jakarta.servlet.DispatcherType>) org.springframework.test.util.ReflectionTestUtils.invokeMethod(filter, "determineDispatcherTypes"))
                .containsExactlyInAnyOrder(jakarta.servlet.DispatcherType.REQUEST, jakarta.servlet.DispatcherType.ERROR);
        assertThat(filter.getFilter()).isInstanceOf(IvrBoundaryFilter.class);
        var wrappers = java.util.Arrays.stream(IvrBoundaryFilter.class.getDeclaredClasses()).filter(type -> type.getSimpleName().equals("VerifiedDirectRequest")).toList();
        assertThat(wrappers).hasSize(1); assertThat(java.lang.reflect.Modifier.isPrivate(wrappers.getFirst().getModifiers())).isTrue();
    }
}
