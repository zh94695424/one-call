package com.onecall.archtests.container;

import com.onecall.core.entitlement_metering.ivrreservation.IvrCallUsageSettlement;
import com.onecall.core.entitlement_metering.internal.ivrreservation.DefaultIvrCallUsageSettlement;
import com.onecall.core.ivr.internal.callevent.*;
import com.onecall.core.ivr.internal.inboundresolve.*;
import com.onecall.core.ivr.internal.web.IvrCallEventJsonBinder;
import java.time.*;
import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;
import org.springframework.transaction.support.TransactionTemplate;
import static org.assertj.core.api.Assertions.*;

final class IvrCallEventFixture implements AutoCloseable {
    final IvrDirectAuthorizationFixture direct = new IvrDirectAuthorizationFixture();
    final AtomicInteger seals = new AtomicInteger();
    final String callId = "pa58-call";
    final Instant time = Instant.parse("2026-12-30T00:00:00.123456Z");
    UUID session;
    String node, protocol;
    void start() throws Exception { start(false); }
    void startTask() throws Exception {
        direct.start(true); direct.inbound.activate("ACTIVE", true); direct.inbound.entitlement(); direct.inbound.task(false);
        var request = direct.inbound.invocation(callId, true);
        assertThat(direct.inbound.service().resolve(request).action()).isEqualTo(IvrInboundResolveService.Action.DIAL_TASK_CALLEE);
        session = UUID.fromString(sql("SELECT id FROM ivr.inbound_session WHERE call_id='" + callId + "'"));
        node = request.facts().nodeId(); protocol = request.facts().protocolVersion();
    }
    IvrCallEventService.Invocation otherCall(IvrCallEventService.Invocation original) throws Exception {
        var request = direct.inbound.invocation("other-call", false); direct.inbound.service().resolve(request);
        UUID otherSession = UUID.fromString(sql("SELECT id FROM ivr.inbound_session WHERE call_id='other-call'"));
        return new IvrCallEventService.Invocation("other-call", original.command(), new IvrCallEventProviders.VerifiedEvent(
                direct.inbound.serviceId, "other-call", otherSession, request.facts().nodeId(), request.facts().protocolVersion(), new IvrCallEventProviders.EnvelopeAuthenticated()),
                UUID.randomUUID(), original.originalBody());
    }
    void start(boolean expired) throws Exception {
        direct.start(true); var request = direct.initial(callId);
        if (expired) {
            var previous = direct.inbound.approved; var input = previous.authorization();
            direct.inbound.approved = new IvrInboundProviders.ApprovedConfiguration(previous.promptVersion(), previous.policyCode(), previous.policyVersion(), previous.consentChannel(),
                    new com.onecall.core.entitlement_metering.ivrreservation.IvrCallUsageReservation.ApprovedInput(input.policyCode(), input.policyVersion(), input.requestedUnits(), input.perCallCapUnits(), Duration.ofMillis(1), input.selectedBalanceId()));
        }
        assertThat(direct.service().authorizeIvrDirectOutbound(request).action()).isNull();
        session = request.confirmation().sessionId(); node = request.confirmation().line().nodeId(); protocol = request.confirmation().line().protocolVersion();
        assertThat(sql("SHOW server_version_num")).startsWith("16");
        System.out.println("PA58 PostgreSQL server_version_num=" + sql("SHOW server_version_num"));
    }
    IvrCallEventProviders.EventPayloadCipher cipher() {
        return (body, context) -> { seals.incrementAndGet(); assertThat(context.domain()).isEqualTo("IVR_EVENT");
            assertThat(context.classification()).isEqualTo("D10"); return new IvrInboundProviders.Available<>("v1.fixture." + IvrCallEventSemantics.digest(body)); };
    }
    IvrCallEventRepository repository() {
        var repository = new JooqIvrCallEventRepository(direct.activation.source(), direct.activation.dsl());
        return (IvrCallEventRepository) java.lang.reflect.Proxy.newProxyInstance(getClass().getClassLoader(),
                new Class<?>[]{IvrCallEventRepository.class}, (proxy, method, arguments) -> {
                    try { return method.invoke(repository, arguments); }
                    catch (java.lang.reflect.InvocationTargetException failure) {
                        System.err.println("PA58 repository failure at " + method.getName());
                        failure.getCause().printStackTrace();
                        throw failure.getCause();
                    }
                });
    }
    IvrCallUsageSettlement owner() { return direct.inbound.context.getBean(IvrCallUsageSettlement.class); }
    IvrCallEventService service() { return service(repository(), owner(), cipher(), direct.activation.write()); }
    IvrCallEventService service(IvrCallEventRepository repository, IvrCallUsageSettlement owner, IvrCallEventProviders.EventPayloadCipher cipher, TransactionTemplate write) {
        return new DefaultIvrCallEventService(write, direct.inbound.context.getBean("ivrInboundReadTransaction", TransactionTemplate.class),
                new JooqIvrInboundResolveRepository(direct.activation.source(), direct.activation.dsl(), direct.inbound.login), repository, owner, new IvrCallEventCodec(cipher));
    }
    IvrCallEventService.Invocation event(String eventId, String type, String leg, Integer sequence, Instant at, Map<String, Object> payload) {
        var wire = new TreeMap<String, Object>(); wire.put("eventId", eventId); wire.put("eventType", type); wire.put("occurredAt", at.toString()); wire.put("payload", payload);
        if (leg != null) wire.put("legId", leg); if (sequence != null) wire.put("sequenceNo", sequence);
        byte[] body = tools.jackson.databind.json.JsonMapper.builder().build().writeValueAsBytes(wire);
        IvrCallEventProviders.ExecutionAttestation proof = type.equals("OUTBOUND_NOT_STARTED")
                ? new IvrCallEventProviders.NoLineRequestProven(direct.inbound.serviceId, callId, session, node, protocol, eventId, type, IvrCallEventSemantics.digest(body))
                : new IvrCallEventProviders.EnvelopeAuthenticated();
        return new IvrCallEventService.Invocation(callId, new IvrCallEventJsonBinder().bind(body),
                new IvrCallEventProviders.VerifiedEvent(direct.inbound.serviceId, callId, session, node, protocol, proof), UUID.randomUUID(), body);
    }
    IvrCallEventService.Invocation event(String id, String type, String leg, long seconds, Map<String, Object> payload) {
        return event(id, type, leg, null, time.plusSeconds(seconds), payload);
    }
    IvrCallEventService.Receipt ingest(String id, String type, String leg, long seconds, Map<String, Object> payload) {
        return service().ingestIvrCallEvent(event(id, type, leg, seconds, payload));
    }
    Map<String, Object> terminal(int units, String reason) {
        var payload = new TreeMap<String, Object>(); payload.put("callerLegId", "caller"); payload.put("callerLegOutcome", "ENDED");
        payload.put("callerLegAnsweredAt", time.toString()); payload.put("authoritativeRecordingSeconds", units); payload.put("endReason", reason);
        if (units > 0 || reason.endsWith("AFTER_BRIDGE") || reason.equals("RECORDING_LIMIT_REACHED")) {
            payload.put("calleeLegId", "callee"); payload.put("calleeLegOutcome", "ENDED"); payload.put("calleeLegStartedAt", time.plusSeconds(1).toString());
            payload.put("calleeLegAnsweredAt", time.plusSeconds(2).toString()); payload.put("bridgedAt", time.plusSeconds(3).toString());
            payload.put("recordingStartedAt", time.plusSeconds(4).toString()); payload.put("recordingEndedAt", time.plusSeconds(8).toString());
        }
        return payload;
    }
    String sql(String query) throws Exception { return direct.sql(query); }
    String state() throws Exception {
        StringBuilder value = new StringBuilder();
        for (String table : List.of("ivr.call_record", "ivr.call_leg", "ivr.outbound_call_task", "entitlement_metering.entitlement_balance", "entitlement_metering.usage_reservation", "entitlement_metering.usage_fact"))
            value.append(sql("SELECT coalesce(jsonb_agg(to_jsonb(row) ORDER BY id)::text,'[]') FROM " + table + " row"));
        return value.toString();
    }
    void unchanged(String before) throws Exception { assertThat(state()).isEqualTo(before); }
    void error(IvrCallEventService service, IvrCallEventService.Invocation event, IvrInboundResolveException.Code code) {
        assertThatThrownBy(() -> service.ingestIvrCallEvent(event)).isInstanceOfSatisfying(IvrInboundResolveException.class, failure -> assertThat(failure.code()).isEqualTo(code));
    }
    @org.springframework.context.annotation.Configuration(proxyBeanMethods = false)
    @org.springframework.boot.autoconfigure.EnableAutoConfiguration
    @org.springframework.context.annotation.Import({com.onecall.core.ivr.internal.web.IvrWebConfiguration.class,
            com.onecall.core.ivr.internal.web.IvrCallEventController.class,
            com.onecall.core.customer_iam.internal.web.CustomerWebConfiguration.class})
    static class HttpApplication { }
    tools.jackson.databind.JsonNode http(IvrCallEventService.Invocation event, int expectedStatus) throws Exception {
        try (var web = new org.springframework.boot.builder.SpringApplicationBuilder(HttpApplication.class)
                .web(org.springframework.boot.WebApplicationType.SERVLET).profiles("web")
                .properties("server.port=0", "spring.main.banner-mode=off")
                .initializers(application -> {
                    var beans = (org.springframework.context.support.GenericApplicationContext) application;
                    beans.registerBean(IvrCallEventService.class, this::service);
                    beans.registerBean(IvrCallEventProviders.TrustedEventVerifier.class, () -> (request, body) -> {
                        if (!Arrays.equals(body, event.originalBody())) return new IvrInboundProviders.Denied<>(IvrInboundResolveException.Code.UNAUTHENTICATED);
                        return new IvrInboundProviders.Available<>(event.verified());
                    });
                }).run()) {
            int port = ((org.springframework.boot.web.server.context.WebServerApplicationContext) web).getWebServer().getPort();
            var request = java.net.http.HttpRequest.newBuilder(java.net.URI.create("http://127.0.0.1:" + port + "/api/v1/ivr/calls/" + event.callId() + "/events"))
                    .header("Content-Type", "application/json").header("X-ONECALL-SIGNATURE", "fixture")
                    .header("X-ONECALL-TIMESTAMP", "fixture").header("X-ONECALL-NONCE", UUID.randomUUID().toString())
                    .POST(java.net.http.HttpRequest.BodyPublishers.ofByteArray(event.originalBody())).build();
            var response = java.net.http.HttpClient.newHttpClient().send(request, java.net.http.HttpResponse.BodyHandlers.ofString());
            assertThat(response.statusCode()).as(response.body()).isEqualTo(expectedStatus);
            return tools.jackson.databind.json.JsonMapper.builder().build().readTree(response.body());
        }
    }
    @Override public void close() { direct.close(); }
}
