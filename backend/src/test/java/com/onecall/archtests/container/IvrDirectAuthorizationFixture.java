package com.onecall.archtests.container;

import com.onecall.core.ivr.internal.activationconfirm.IvrActivationConfirmRepository;
import com.onecall.core.ivr.internal.directauthorization.*;
import com.onecall.core.ivr.internal.inboundresolve.*;
import com.onecall.core.entitlement_metering.ivrreservation.IvrCallUsageReservation;
import com.onecall.core.subject_number.ivrinbound.IvrSubjectIdentity;
import java.util.UUID;
import static org.assertj.core.api.Assertions.*;

final class IvrDirectAuthorizationFixture implements AutoCloseable {
    final IvrActivationConfirmFixture activation = new IvrActivationConfirmFixture();
    final IvrInboundResolveFixture inbound = activation.inbound;
    private org.springframework.context.annotation.AnnotationConfigApplicationContext tasks;
    void start(boolean owned) throws Exception {
        activation.start(owned);
    }
    IvrDirectAuthorizationService service() {
        return customized(java.util.function.UnaryOperator.identity(), inbound.providers.decisions(), activation.write());
    }
    IvrDirectAuthorizationService customized(java.util.function.UnaryOperator<IvrCallUsageReservation> usages,
            IvrInboundProviders.DecisionCipher cipher, org.springframework.transaction.support.TransactionTemplate write) {
        if (inbound.context.getBeanNamesForType(IvrDirectAuthorizationRepository.class).length == 0)
            inbound.context.registerBean(IvrDirectAuthorizationRepository.class,
                    () -> new JooqIvrDirectAuthorizationRepository(activation.source(), activation.dsl()));
        return new DefaultIvrDirectAuthorizationService(write,
                inbound.context.getBean("ivrInboundReadTransaction", org.springframework.transaction.support.TransactionTemplate.class),
                new JooqIvrInboundResolveRepository(activation.source(), activation.dsl(), inbound.login),
                inbound.context.getBean(IvrActivationConfirmRepository.class),
                inbound.context.getBean(IvrDirectAuthorizationRepository.class),
                inbound.context.getBean(IvrSubjectIdentity.class), usages.apply(inbound.context.getBean(IvrCallUsageReservation.class)),
                inbound.providers.numbers(), () -> new IvrInboundProviders.Available<>(inbound.approved), new IvrInboundDecisionCodec(cipher));
    }
    IvrDirectAuthorizationService.Invocation initial(String callId) throws Exception {
        inbound.activate("ACTIVE", true); inbound.entitlement();
        var resolve = inbound.invocation(callId, true);
        assertThat(inbound.service().resolve(resolve).action()).isEqualTo(IvrInboundResolveService.Action.ENTER_CALLEE);
        return request(callId, resolve.facts());
    }
    IvrDirectAuthorizationService.Invocation postActivation(String callId) throws Exception {
        var confirmation = activation.original(callId);
        assertThat(activation.service().confirmIvrActivation(confirmation).action()).isEqualTo(IvrInboundResolveService.Action.ENTER_CALLEE);
        var prior = inbound.approved;
        inbound.approved = new IvrInboundProviders.ApprovedConfiguration("prompt", "policy", "1", "IVR", prior.authorization());
        return request(callId, confirmation.confirmation().line());
    }
    IvrDirectAuthorizationService.Invocation request(String callId, IvrInboundProviders.VerifiedFacts facts) throws Exception {
        UUID session = UUID.fromString(inbound.scalar("SELECT id FROM ivr.inbound_session WHERE call_id='" + callId + "'"));
        var line = new IvrInboundProviders.VerifiedFacts(facts.observation(), facts.canonicalCaller(), facts.numberType(), facts.canonicalAccessNumber(),
                facts.nodeId(), facts.entryMode(), facts.serviceId(), facts.callId(), facts.protocolVersion(), "prompt");
        return new IvrDirectAuthorizationService.Invocation(callId, new IvrDirectAuthorizationService.Command(UUID.randomUUID().toString(), "12345645", "prompt", "accepted", "callee-confirmed"),
                new IvrDirectAuthorizationProviders.VerifiedDirectAuthorization(line, session, "12345645", "accepted", "callee-confirmed", true), UUID.randomUUID());
    }
    IvrDirectAuthorizationService.Invocation change(IvrDirectAuthorizationService.Invocation request, String event, String callee) {
        var facts = request.confirmation();
        return new IvrDirectAuthorizationService.Invocation(request.callId(), new IvrDirectAuthorizationService.Command(event, callee, "prompt", "accepted", "callee-confirmed"),
                new IvrDirectAuthorizationProviders.VerifiedDirectAuthorization(facts.line(), facts.sessionId(), callee, "accepted", "callee-confirmed", facts.confirmationAccepted()), UUID.randomUUID());
    }
    IvrDirectAuthorizationService.Invocation changedField(IvrDirectAuthorizationService.Invocation request, String field, String event) {
        var prior = request.confirmation(); var line = prior.line(); var command = request.command();
        String call = field.equals("call") ? "different-call" : request.callId();
        String callee = field.equals("callee") ? "12345646" : prior.canonicalCallee();
        String prompt = field.equals("prompt") ? "changed-prompt" : command.promptVersion();
        String key = field.equals("key") ? "changed-key" : command.confirmationKey();
        String content = field.equals("content") ? "changed-content" : command.confirmationContent();
        var changedLine = new IvrInboundProviders.VerifiedFacts(line.observation(), field.equals("caller") ? "12345679" : line.canonicalCaller(),
                line.numberType(), field.equals("access") ? "87699921" : line.canonicalAccessNumber(),
                field.equals("node") ? "different-node" : line.nodeId(), line.entryMode(), field.equals("service") ? UUID.randomUUID() : line.serviceId(),
                call, field.equals("protocol") ? "v2" : line.protocolVersion(), prompt);
        return new IvrDirectAuthorizationService.Invocation(call, new IvrDirectAuthorizationService.Command(event, callee, prompt, key, content),
                new IvrDirectAuthorizationProviders.VerifiedDirectAuthorization(changedLine, field.equals("session") ? UUID.randomUUID() : prior.sessionId(),
                        callee, key, content, prior.confirmationAccepted()), UUID.randomUUID());
    }
    com.onecall.core.ivr.customeroutboundtask.CustomerOutboundCallTaskService taskService() throws Exception {
        if (tasks != null) return tasks.getBean(com.onecall.core.ivr.customeroutboundtask.CustomerOutboundCallTaskService.class);
        String login = "pa57_task_writer";
        execute("CREATE ROLE " + login + " LOGIN NOINHERIT NOSUPERUSER NOCREATEDB NOCREATEROLE NOREPLICATION NOBYPASSRLS PASSWORD '" + inbound.password + "'");
        for (String role : java.util.List.of("ivr_role", "subject_number_role", "activation_consent_role"))
            execute("GRANT " + role + " TO " + login + " WITH ADMIN FALSE, INHERIT FALSE, SET TRUE");
        tasks = new org.springframework.context.annotation.AnnotationConfigApplicationContext(); tasks.getEnvironment().setActiveProfiles("persistence");
        tasks.getEnvironment().getPropertySources().addFirst(new org.springframework.core.env.MapPropertySource("pa57-task", java.util.Map.of(
                "onecall.outbound-task.enabled", "true", "onecall.outbound-task.datasource.url", inbound.database.url,
                "onecall.outbound-task.datasource.username", login, "onecall.outbound-task.datasource.password", inbound.password,
                "onecall.outbound-task.access-number-masked", "400***12")));
        tasks.registerBean("outboundTaskPhoneCipher", com.onecall.core.ivr.internal.customeroutboundtask.OutboundTaskPhoneCipher.class, inbound.providers::phones);
        tasks.register(com.onecall.core.ivr.internal.customeroutboundtask.OutboundTaskPersistenceConfiguration.class,
                com.onecall.core.subject_number.internal.outboundtaskdisplay.OutboundTaskBindingDisplayConfiguration.class,
                com.onecall.core.activation_consent.internal.outboundtasklock.OutboundTaskActivationLockConfiguration.class);
        tasks.refresh(); return tasks.getBean(com.onecall.core.ivr.customeroutboundtask.CustomerOutboundCallTaskService.class);
    }
    void createTask() throws Exception {
        var service = taskService();
        service.create(new com.onecall.core.ivr.customeroutboundtask.CustomerOutboundCallTaskService.CreateCommand(inbound.binding, "12345645", "EVIDENCE_CALL", null, UUID.randomUUID().toString()),
                new com.onecall.core.ivr.customeroutboundtask.CustomerOutboundCallTaskService.Caller(inbound.account, "WEB", "PERSONAL", null));
    }
    String sql(String query) throws Exception { return inbound.scalar(query); }
    String protectedFacts() throws Exception {
        var facts = new java.util.TreeMap<String, String>();
        for (String table : java.util.List.of("ivr.outbound_call_task", "activation_consent.service_activation", "activation_consent.service_activation_transition",
                "activation_consent.consent_record", "entitlement_metering.trial_grant", "entitlement_metering.entitlement_grant", "platform.idempotency_record"))
            facts.put(table, sql("SELECT coalesce(jsonb_agg(to_jsonb(row) ORDER BY id),'[]'::jsonb)::text FROM " + table + " row"));
        return facts.toString();
    }
    String parents() throws Exception {
        return sql("SELECT jsonb_build_object('calls',(SELECT jsonb_agg(to_jsonb(row) ORDER BY id) FROM ivr.call_record row),'sessions',(SELECT jsonb_agg(to_jsonb(row) ORDER BY id) FROM ivr.inbound_session row))::text");
    }
    void laterRefusal(IvrDirectAuthorizationService.Invocation request) throws Exception {
        var line = request.confirmation().line();
        var at = java.time.Instant.now();
        var decision = new IvrInboundResolveService.Decision(UUID.randomUUID(), request.callId(), "ACTIVATION_NEXT_ACTION", IvrInboundResolveService.Action.REJECT,
                IvrInboundResolveService.CallerState.ACTIVE, IvrInboundResolveService.TaskMatch.NONE, "CONFIRMATION_NOT_ALLOWED", 0, at, null, null, null, at, null);
        var identity = new IvrInboundDecisionCodec.ConfirmationIdentity(request.confirmation().sessionId(), inbound.hmac(inbound.caller), inbound.subject, inbound.binding,
                line.entryMode(), line.nodeId(), line.protocolVersion(), line.serviceId(), inbound.subject);
        var stored = new IvrInboundDecisionCodec(inbound.providers.decisions()).sealConfirmation(decision, identity, "a".repeat(64));
        execute("INSERT INTO ivr.ivr_decision(id,session_id,call_id,purpose,source_event_domain,source_event_id,request_fingerprint,action,reason_code,response_snapshot,response_payload_ciphertext,response_sha256,key_version,reservation_id,decided_at) VALUES (?,?,?,'ACTIVATION_NEXT_ACTION','IVR_CONFIRM','later-refusal',?,?,?,?::jsonb,?,?,?,NULL,?::timestamptz)",
                stored.id(), stored.sessionId(), stored.callId(), stored.fingerprint(), stored.action(), stored.reason(), stored.snapshot(), stored.ciphertext(), stored.sha256(), stored.keyVersion(), stored.decidedAt().atOffset(java.time.ZoneOffset.UTC));
    }
    void execute(String sql, Object... arguments) throws Exception {
        try (var connection = inbound.database.admin()) { CustomerBusinessNumbersFixture.execute(connection, sql, arguments); }
    }
    @Override public void close() { if (tasks != null) tasks.close(); activation.close(); }
}
