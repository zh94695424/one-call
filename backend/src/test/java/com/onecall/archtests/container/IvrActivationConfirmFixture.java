package com.onecall.archtests.container;

import com.onecall.archtests.support.TrustedIvrActivationConfirmTestProviders;
import com.onecall.core.activation_consent.internal.ivrconfirmation.IvrActivationConfirmationConfiguration;
import com.onecall.core.entitlement_metering.internal.ivractivationtrial.IvrActivationTrialConfiguration;
import com.onecall.core.ivr.internal.activationconfirm.*;
import com.onecall.core.ivr.internal.inboundresolve.*;
import java.net.URI;
import java.net.http.*;
import java.time.Instant;
import java.util.*;
import tools.jackson.databind.json.JsonMapper;
import static com.onecall.archtests.container.CustomerBusinessNumbersFixture.execute;
import static org.assertj.core.api.Assertions.*;

final class IvrActivationConfirmFixture implements AutoCloseable {
    final IvrInboundResolveFixture inbound = new IvrInboundResolveFixture();
    final UUID policy = UUID.randomUUID();
    final String digest = "b".repeat(64);
    final JsonMapper mapper = JsonMapper.builder().build();
    final java.util.concurrent.atomic.AtomicReference<Throwable> failure = new java.util.concurrent.atomic.AtomicReference<>();
    void start(boolean owned) throws Exception {
        start(owned, false);
    }
    void start(boolean owned, boolean workspace) throws Exception {
        inbound.start();
        if (workspace) inbound.seedWorkspace(); else inbound.seedSubject(owned);
        inbound.context.registerBean("ivrActivationTrial", com.onecall.core.entitlement_metering.ivractivationtrial.IvrActivationTrial.class,
                () -> proxy(com.onecall.core.entitlement_metering.ivractivationtrial.IvrActivationTrial.class,
                        new com.onecall.core.entitlement_metering.internal.ivractivationtrial.DefaultIvrActivationTrial(source(), dsl())));
        inbound.context.registerBean("ivrActivationConfirmation", com.onecall.core.activation_consent.ivrconfirmation.IvrActivationConfirmation.class,
                () -> proxy(com.onecall.core.activation_consent.ivrconfirmation.IvrActivationConfirmation.class,
                        new com.onecall.core.activation_consent.internal.ivrconfirmation.DefaultIvrActivationConfirmation(source(), dsl(),
                                inbound.context.getBean(com.onecall.core.entitlement_metering.ivractivationtrial.IvrActivationTrial.class))));
        inbound.context.registerBean("ivrActivationConfirmRepository", IvrActivationConfirmRepository.class,
                () -> proxy(IvrActivationConfirmRepository.class, new JooqIvrActivationConfirmRepository(source(), dsl())));
        seedPolicy();
    }
    private <Value> Value proxy(Class<Value> type, Value target) {
        var factory = new org.springframework.aop.framework.ProxyFactory(target);
        var interceptor = new org.springframework.transaction.interceptor.TransactionInterceptor(
                inbound.context.getBean("ivrInboundTransactionManager", org.springframework.transaction.PlatformTransactionManager.class),
                new org.springframework.transaction.annotation.AnnotationTransactionAttributeSource());
        interceptor.setBeanFactory(inbound.context.getBeanFactory());
        factory.addAdvice(interceptor);
        return type.cast(factory.getProxy());
    }
    javax.sql.DataSource source() { return inbound.context.getBean("ivrInboundDataSource", javax.sql.DataSource.class); }
    org.jooq.DSLContext dsl() { return inbound.context.getBean("ivrInboundDsl", org.jooq.DSLContext.class); }
    IvrActivationConfirmService service() {
        return customized(java.util.function.UnaryOperator.identity(), java.util.function.UnaryOperator.identity(),
                java.util.function.UnaryOperator.identity(), inbound.providers.decisions(),
                inbound.context.getBean("ivrInboundWriteTransaction", org.springframework.transaction.support.TransactionTemplate.class));
    }
    IvrActivationConfirmService customized(java.util.function.UnaryOperator<IvrInboundResolveRepository> repositories,
            java.util.function.UnaryOperator<IvrActivationConfirmRepository> confirmations,
            java.util.function.UnaryOperator<com.onecall.core.entitlement_metering.ivrreservation.IvrCallUsageReservation> usages,
            IvrInboundProviders.DecisionCipher cipher, org.springframework.transaction.support.TransactionTemplate write) {
        return customized(repositories, confirmations, java.util.function.UnaryOperator.identity(), usages, cipher, write);
    }
    IvrActivationConfirmService customized(java.util.function.UnaryOperator<IvrInboundResolveRepository> repositories,
            java.util.function.UnaryOperator<IvrActivationConfirmRepository> confirmations,
            java.util.function.UnaryOperator<com.onecall.core.entitlement_metering.ivractivationtrial.IvrActivationTrial> trials,
            java.util.function.UnaryOperator<com.onecall.core.entitlement_metering.ivrreservation.IvrCallUsageReservation> usages,
            IvrInboundProviders.DecisionCipher cipher, org.springframework.transaction.support.TransactionTemplate write) {
        return new DefaultIvrActivationConfirmService(write,
                inbound.context.getBean("ivrInboundReadTransaction", org.springframework.transaction.support.TransactionTemplate.class),
                repositories.apply(new JooqIvrInboundResolveRepository(source(), dsl(), inbound.login)), confirmations.apply(inbound.context.getBean(IvrActivationConfirmRepository.class)),
                inbound.context.getBean(com.onecall.core.subject_number.ivrinbound.IvrSubjectIdentity.class),
                inbound.context.getBean(com.onecall.core.activation_consent.ivrconfirmation.IvrActivationConfirmation.class),
                trials.apply(inbound.context.getBean(com.onecall.core.entitlement_metering.ivractivationtrial.IvrActivationTrial.class)),
                usages.apply(inbound.context.getBean(com.onecall.core.entitlement_metering.ivrreservation.IvrCallUsageReservation.class)),
                inbound.providers.phones(), inbound.providers.numbers(), () -> new IvrInboundProviders.Available<>(inbound.approved), new IvrInboundDecisionCodec(cipher));
    }
    org.springframework.transaction.support.TransactionTemplate write() { return inbound.context.getBean("ivrInboundWriteTransaction", org.springframework.transaction.support.TransactionTemplate.class); }
    static <Value> Value intercept(Class<Value> type, Value delegate, java.util.function.BiFunction<java.lang.reflect.Method, Object[], Object> interception) {
        return type.cast(java.lang.reflect.Proxy.newProxyInstance(type.getClassLoader(), new Class<?>[]{type}, (proxy, method, arguments) -> {
            Object value = interception.apply(method, arguments);
            if (value != IvrInboundResolveFixture.PASS) return value;
            try { return method.invoke(delegate, arguments); }
            catch (java.lang.reflect.InvocationTargetException failure) { throw failure.getCause(); }
        }));
    }
    void risk(String type, boolean open) throws Exception {
        try (var connection = inbound.database.admin()) {
            if (open) execute(connection, "INSERT INTO subject_number.subject_risk_state(id,caller_number_binding_id,risk_type,state,source,observed_at) VALUES (?,?,?,'OPEN','OPERATIONS',clock_timestamp()) ON CONFLICT (caller_number_binding_id,risk_type) DO UPDATE SET state='OPEN',cleared_at=NULL,observed_at=clock_timestamp(),revision=subject_risk_state.revision+1", UUID.randomUUID(), inbound.binding, type);
            else execute(connection, "UPDATE subject_number.subject_risk_state SET state='CLEARED',cleared_at=clock_timestamp(),revision=revision+1 WHERE caller_number_binding_id=? AND risk_type=? AND state='OPEN'", inbound.binding, type);
        }
    }
    void seedPolicy() throws Exception {
        String snapshot = com.onecall.core.ivr.internal.customeroutboundtask.OutboundCallTaskSemantics.canonical(Map.of(
                "campaign_key", "FIRST-TRIAL", "version_no", 1, "granted_seconds", 100, "valid_days", 7,
                "policyCode", "policy", "promptVersion", "prompt", "contentSha256", digest));
        try (var connection = inbound.database.admin()) {
            UUID employee = UUID.randomUUID();
            execute(connection, "INSERT INTO operations_iam.employee_account(id,login_name_hmac,login_name_masked,auth_issuer,auth_subject_hmac,display_name,role) VALUES (?,repeat('e',64),'fixture','fixture',repeat('f',64),'PA52 fixture','ADMIN')", employee);
            execute(connection, "INSERT INTO entitlement_metering.trial_policy_version(id,campaign_key,version_no,granted_seconds,valid_days,enabled,published_by_employee_id,published_at,snapshot,snapshot_sha256) VALUES (?,'FIRST-TRIAL',1,100,7,true,?,clock_timestamp(),?::jsonb,?)",
                    policy, employee, snapshot, com.onecall.core.ivr.internal.customeroutboundtask.OutboundCallTaskSemantics.sha256(snapshot));
        }
    }
    IvrActivationConfirmService.Invocation original(String callId) throws Exception {
        return captured(callId, true);
    }
    IvrActivationConfirmService.Invocation captured(String callId, boolean requireGuidance) throws Exception {
        var resolve = inbound.invocation(callId, true);
        var decision = inbound.service().resolve(resolve);
        if (requireGuidance) assertThat(decision.action()).isEqualTo(IvrInboundResolveService.Action.GUIDE_ACTIVATION);
        else assertThat(decision.action()).isIn(IvrInboundResolveService.Action.GUIDE_ACTIVATION, IvrInboundResolveService.Action.REJECT_CALL_IN_PROGRESS);
        UUID session = UUID.fromString(inbound.scalar("SELECT id FROM ivr.inbound_session WHERE call_id='" + callId + "'"));
        var facts = resolve.facts();
        var line = new IvrInboundProviders.VerifiedFacts(facts.observation(), facts.canonicalCaller(), facts.numberType(), facts.canonicalAccessNumber(),
                facts.nodeId(), facts.entryMode(), facts.serviceId(), facts.callId(), facts.protocolVersion(), "prompt");
        return new IvrActivationConfirmService.Invocation(callId, new IvrActivationConfirmService.Command(UUID.randomUUID().toString(), "policy", "1", "prompt", digest, "ACCEPT"),
                new IvrActivationConfirmProviders.VerifiedConfirmation(line, session, inbound.subject, "1", digest), UUID.randomUUID());
    }
    IvrActivationConfirmService.Invocation event(IvrActivationConfirmService.Invocation request, String event) {
        var command = request.command();
        return new IvrActivationConfirmService.Invocation(request.callId(), new IvrActivationConfirmService.Command(event, command.policyCode(), command.policyVersion(), command.promptVersion(), command.contentSha256(), command.decision()), request.confirmation(), UUID.randomUUID());
    }
    IvrActivationConfirmService.Invocation prompt(IvrActivationConfirmService.Invocation request, String attested, String body) {
        var command = request.command(); var verified = request.confirmation(); var line = verified.line();
        return new IvrActivationConfirmService.Invocation(request.callId(),
                new IvrActivationConfirmService.Command(command.eventId(), command.policyCode(), command.policyVersion(), body, command.contentSha256(), command.decision()),
                new IvrActivationConfirmProviders.VerifiedConfirmation(new IvrInboundProviders.VerifiedFacts(line.observation(), line.canonicalCaller(), line.numberType(),
                        line.canonicalAccessNumber(), line.nodeId(), line.entryMode(), line.serviceId(), line.callId(), line.protocolVersion(), attested),
                        verified.sessionId(), verified.confirmedSubjectId(), verified.confirmationKey(), verified.confirmationContent()), request.traceId());
    }
    @org.springframework.context.annotation.Configuration(proxyBeanMethods = false)
    @org.springframework.boot.autoconfigure.EnableAutoConfiguration
    @org.springframework.context.annotation.Import({com.onecall.core.ivr.internal.web.IvrWebConfiguration.class,
            com.onecall.core.ivr.internal.web.IvrInboundResolveController.class, com.onecall.core.ivr.internal.web.IvrActivationConfirmController.class,
            com.onecall.core.customer_iam.internal.web.CustomerWebConfiguration.class})
    static class HttpApplication { }
    HttpResponse<String> http(IvrActivationConfirmService.Invocation request, boolean trusted) throws Exception {
        return http(request, trusted, service());
    }
    HttpResponse<String> http(IvrActivationConfirmService.Invocation request, boolean trusted, IvrActivationConfirmService confirmationService) throws Exception {
        try (var application = new org.springframework.boot.builder.SpringApplicationBuilder(HttpApplication.class)
                .web(org.springframework.boot.WebApplicationType.SERVLET).profiles("web").properties("server.port=0", "spring.main.banner-mode=off")
                .initializers(applicationContext -> {
                    var beans = (org.springframework.context.support.GenericApplicationContext) applicationContext;
                    beans.registerBean(IvrActivationConfirmService.class, () -> invocation -> {
                        try { return confirmationService.confirmIvrActivation(invocation); }
                        catch (RuntimeException problem) { failure.set(problem); throw problem; }
                    });
                    beans.registerBean(IvrInboundResolveService.class, inbound::service);
                    beans.registerBean(IvrActivationConfirmProviders.TrustedConfirmationVerifier.class,
                            () -> trusted ? new TrustedIvrActivationConfirmTestProviders(request).verifier()
                                    : (transport, body) -> new IvrInboundProviders.Denied<>(IvrInboundResolveException.Code.UNAUTHENTICATED));
                }).run()) {
            int port = ((org.springframework.boot.web.server.context.WebServerApplicationContext) application).getWebServer().getPort();
            String body = mapper.writeValueAsString(request.command());
            var wire = HttpRequest.newBuilder(URI.create("http://127.0.0.1:" + port + "/api/v1/ivr/calls/" + request.callId() + "/activation-confirmations"))
                    .header("Content-Type", "application/json").header("X-ONECALL-SIGNATURE", "fixture-signature")
                    .header("X-ONECALL-TIMESTAMP", Instant.now().toString()).header("X-ONECALL-NONCE", UUID.randomUUID().toString())
                    .POST(HttpRequest.BodyPublishers.ofString(body)).build();
            return HttpClient.newHttpClient().send(wire, HttpResponse.BodyHandlers.ofString());
        }
    }
    String snapshot() throws Exception {
        return inbound.snapshot() + inbound.scalar("SELECT jsonb_build_object('consents',(SELECT jsonb_agg(to_jsonb(row) ORDER BY id) FROM activation_consent.consent_record row),'heads',(SELECT jsonb_agg(to_jsonb(row) ORDER BY id) FROM activation_consent.service_activation row),'transitions',(SELECT jsonb_agg(to_jsonb(row) ORDER BY id) FROM activation_consent.service_activation_transition row),'trial',(SELECT jsonb_agg(to_jsonb(row) ORDER BY id) FROM entitlement_metering.trial_grant row),'grants',(SELECT jsonb_agg(to_jsonb(row) ORDER BY id) FROM entitlement_metering.entitlement_grant row),'receipts',(SELECT jsonb_agg(to_jsonb(row) ORDER BY id) FROM platform.idempotency_record row))::text");
    }
    String callFacts() throws Exception {
        return inbound.scalar("SELECT jsonb_build_object('decisions',(SELECT jsonb_agg(to_jsonb(row) ORDER BY id) FROM ivr.ivr_decision row),'consents',(SELECT jsonb_agg(to_jsonb(row) ORDER BY id) FROM activation_consent.consent_record row),'transitions',(SELECT jsonb_agg(to_jsonb(row) ORDER BY id) FROM activation_consent.service_activation_transition row),'trials',(SELECT jsonb_agg(to_jsonb(row) ORDER BY id) FROM entitlement_metering.trial_grant row),'balances',(SELECT jsonb_agg(to_jsonb(row) ORDER BY id) FROM entitlement_metering.entitlement_balance row),'reservations',(SELECT jsonb_agg(to_jsonb(row) ORDER BY id) FROM entitlement_metering.usage_reservation row),'outbox',(SELECT jsonb_agg(to_jsonb(row) ORDER BY id) FROM platform.outbox_event row),'audit',(SELECT jsonb_agg(to_jsonb(row) ORDER BY id) FROM audit.audit_fact row))::text");
    }
    void assertAccepted() throws Exception {
        for (String table : List.of("activation_consent.consent_record", "activation_consent.service_activation", "activation_consent.service_activation_transition", "entitlement_metering.trial_grant", "entitlement_metering.entitlement_grant", "entitlement_metering.entitlement_balance"))
            assertThat(inbound.scalar("SELECT count(*) FROM " + table)).as(table).isEqualTo("1");
        assertThat(inbound.scalar("SELECT status||':'||revision FROM activation_consent.service_activation")).isEqualTo("ACTIVE:2");
        assertThat(inbound.scalar("SELECT result_type FROM platform.idempotency_record WHERE scope='IVR_CONFIRM'")).isEqualTo("ACTIVATION_CONFIRMATION");
    }
    @Override public void close() { inbound.close(); }
}
