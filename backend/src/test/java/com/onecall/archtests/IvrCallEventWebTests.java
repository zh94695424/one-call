package com.onecall.archtests;

import com.onecall.core.ivr.internal.callevent.*;
import com.onecall.core.ivr.internal.inboundresolve.*;
import com.onecall.core.ivr.internal.web.*;
import com.onecall.core.customer_iam.internal.web.*;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.*;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.support.DefaultListableBeanFactory;
import org.springframework.mock.web.*;
import static org.assertj.core.api.Assertions.*;

class IvrCallEventWebTests {
    static final String ROUTE = "/api/v1/ivr/calls/call/events";
    static final String BODY = "{\"eventId\":\"event\",\"eventType\":\"CALL_HEARTBEAT\",\"occurredAt\":\"2026-12-30T00:00:00.123456Z\",\"payload\":{}}";
    static final UUID SERVICE = UUID.randomUUID(), SESSION = UUID.randomUUID();
    static IvrCallEventProviders.VerifiedEvent verified() { return new IvrCallEventProviders.VerifiedEvent(SERVICE, "call", SESSION, "node", "v1", new IvrCallEventProviders.EnvelopeAuthenticated()); }
    static MockHttpServletRequest request(String route, String body) {
        var request = new MockHttpServletRequest("POST", route); request.setServletPath(route); request.setContent(body.getBytes(StandardCharsets.UTF_8));
        for (String header : List.of("SIGNATURE", "TIMESTAMP", "NONCE")) request.addHeader("X-ONECALL-" + header, "trusted"); return request;
    }
    static MockHttpServletResponse dispatch(MockHttpServletRequest request, IvrCallEventProviders.TrustedEventVerifier verifier, IvrCallEventService service) throws Exception {
        var beans = new DefaultListableBeanFactory(); if (verifier != null) beans.registerSingleton("verifier", verifier);
        if (service != null) beans.registerSingleton("service", service);
        var filter = new IvrBoundaryFilter(beans.getBeanProvider(IvrInboundProviders.TrustedIngressVerifier.class),
                beans.getBeanProvider(com.onecall.core.ivr.internal.activationconfirm.IvrActivationConfirmProviders.TrustedConfirmationVerifier.class),
                beans.getBeanProvider(com.onecall.core.ivr.internal.directauthorization.IvrDirectAuthorizationProviders.TrustedDirectAuthorizationVerifier.class),
                beans.getBeanProvider(IvrCallEventProviders.TrustedEventVerifier.class), new IvrProblemWriter(), "/custom-error");
        var customer = new CustomerBoundaryFilter(org.mockito.Mockito.mock(com.onecall.core.customer_iam.internal.security.CustomerBearerAuthenticator.class), new CustomerProblemWriter());
        var response = new MockHttpServletResponse();
        filter.doFilter(request, response, (incoming, outgoing) -> customer.doFilter(incoming, outgoing, (trusted, result) -> {
            var value = new IvrCallEventController(beans.getBeanProvider(IvrCallEventService.class)).ingestIvrCallEvent((jakarta.servlet.http.HttpServletRequest) trusted);
            result.getWriter().write(tools.jackson.databind.json.JsonMapper.builder().build().writeValueAsString(value));
        }));
        return response;
    }
    static IvrCallEventService service(String status, String reason) { return invocation -> new IvrCallEventService.Receipt("call", "event", status, Instant.EPOCH, reason); }
    @Test void admitsOnlyCanonicalEventRouteThroughBothFilters() throws Exception {
        for (String route : List.of(ROUTE + "/", ROUTE + ";x", ROUTE + "/extra", "/api/v1/ivr/calls/%63all/events", "/api/v1/ivr/calls/a%2Fb/events"))
            assertThat(dispatch(request(route, BODY), (transport, body) -> { throw new AssertionError("inadmissible verifier"); }, service("IGNORED", null)).getStatus()).as(route).isEqualTo(404);
        assertThat(dispatch(request(ROUTE, BODY), (transport, body) -> new IvrInboundProviders.Available<>(verified()), service("IGNORED", "HEARTBEAT_IGNORED")).getStatus()).isEqualTo(200);
        var query = request(ROUTE, BODY); query.setQueryString("unexpected=true"); assertThat(dispatch(query, null, null).getStatus()).isEqualTo(404);
    }
    @Test void verifiesCompleteBoundedBodyBeforeBinding() throws Exception {
        byte[][] seen = new byte[1][];
        var response = dispatch(request(ROUTE, BODY), (transport, body) -> { assertThat(new String(body, StandardCharsets.UTF_8)).isEqualTo(BODY); seen[0] = body; return new IvrInboundProviders.Available<>(verified()); }, service("IGNORED", null));
        assertThat(response.getStatus()).isEqualTo(200); assertThat(seen[0]).containsOnly((byte) 0);
        assertThat(dispatch(request(ROUTE, "x".repeat(8193)), (transport, body) -> { assertThat(body).isNull(); return new IvrInboundProviders.Denied<>(IvrInboundResolveException.Code.FORBIDDEN); }, null).getStatus()).isEqualTo(403);
        assertThat(dispatch(request(ROUTE, "not-json"), (transport, body) -> new IvrInboundProviders.Denied<>(IvrInboundResolveException.Code.UNAUTHENTICATED), null).getStatus()).isEqualTo(401);
    }
    @Test void rejectsForgedWrappersHeadersAndAttestation() throws Exception {
        var beans = new DefaultListableBeanFactory(); var controller = new IvrCallEventController(beans.getBeanProvider(IvrCallEventService.class));
        var forged = request(ROUTE, BODY); forged.setAttribute("verified", verified());
        assertThatThrownBy(() -> controller.ingestIvrCallEvent(new jakarta.servlet.http.HttpServletRequestWrapper(forged))).isInstanceOf(IvrInboundResolveException.class);
        var duplicate = request(ROUTE, BODY); duplicate.addHeader("X-ONECALL-NONCE", "second");
        assertThat(dispatch(duplicate, (transport, body) -> new IvrInboundProviders.Available<>(verified()), null).getStatus()).isEqualTo(400);
        String noStart = BODY.replace("CALL_HEARTBEAT", "OUTBOUND_NOT_STARTED").replace("\"payload\":{}", "\"payload\":{\"reasonCode\":\"AUTHORIZATION_EXPIRED\"}");
        assertThat(dispatch(request(ROUTE, noStart), (transport, body) -> new IvrInboundProviders.Available<>(verified()), service("APPLIED", null)).getStatus()).isEqualTo(403);
        for (int field = 0; field < 7; field++) {
            var proof = new IvrCallEventProviders.NoLineRequestProven(field == 0 ? UUID.randomUUID() : SERVICE,
                    field == 1 ? "other" : "call", field == 2 ? UUID.randomUUID() : SESSION, field == 3 ? "other" : "node",
                    field == 4 ? "other" : "v1", field == 5 ? "other" : "event", "OUTBOUND_NOT_STARTED",
                    field == 6 ? "a".repeat(64) : IvrCallEventSemantics.digest(noStart.getBytes(StandardCharsets.UTF_8)));
            var bound = new IvrCallEventProviders.VerifiedEvent(SERVICE, "call", SESSION, "node", "v1", proof);
            assertThat(dispatch(request(ROUTE, noStart), (transport, body) -> new IvrInboundProviders.Available<>(bound), service("APPLIED", null)).getStatus()).isEqualTo(403);
        }
    }
    @Test void rejectsMalformedEnvelopeAndClosedPayloads() throws Exception {
        for (String invalid : List.of("{}", BODY + " {}", BODY.replace("\"event\"", "null"), BODY.replace("\"event\"", "\" \""), BODY.replace("\"event\"", "42"), BODY.replace("\"event\"", "\"" + "x".repeat(129) + "\""))) {
            int expected = invalid.equals("{}") || invalid.endsWith(" {}") ? 422 : 400;
            assertThat(dispatch(request(ROUTE, invalid), (transport, body) -> new IvrInboundProviders.Available<>(verified()), null).getStatus()).as(invalid).isEqualTo(expected);
        }
        assertThat(dispatch(request(ROUTE, BODY.replace("\"payload\":{}", "\"payload\":{\"proof\":\"forged\"}")), (transport, body) -> new IvrInboundProviders.Available<>(verified()), null).getStatus()).isEqualTo(400);
        assertThat(dispatch(request(ROUTE, BODY.replace(".123456Z", ".123456001Z")), (transport, body) -> new IvrInboundProviders.Available<>(verified()), null).getStatus()).isEqualTo(422);
        for (String invalid : List.of(BODY.replace("{\"eventId\"", "{\"unknown\":true,\"eventId\""),
                BODY.replace("\"payload\":{}", "\"legId\":null,\"payload\":{}"),
                BODY.replace("\"payload\":{}", "\"sequenceNo\":null,\"payload\":{}"),
                BODY.replace("\"payload\":{}", "\"sequenceNo\":\"1\",\"payload\":{}"),
                BODY.replace("\"payload\":{}", "\"sequenceNo\":2147483648,\"payload\":{}"),
                BODY.replace(".123456Z", ".123456-00:00"), BODY.replace("\"eventType\"", "\"eventId\":\"other\",\"eventType\""))) {
            assertThat(dispatch(request(ROUTE, invalid), (transport, body) -> new IvrInboundProviders.Available<>(verified()), null).getStatus()).as(invalid).isEqualTo(422);
        }
        for (String invalidId : List.of("null", "false", "[]", "{}", "\"\"", "\" \"")) {
            String invalid = BODY.replace("\"eventId\":\"event\"", "\"eventId\":" + invalidId).replace(".123456Z", ".123456001Z");
            assertThat(dispatch(request(ROUTE, invalid), (transport, body) -> new IvrInboundProviders.Available<>(verified()), null).getStatus()).as(invalid).isEqualTo(400);
        }
        for (String spelling : List.of(".123456000Z", ".123456+00:00")) {
            assertThat(dispatch(request(ROUTE, BODY.replace(".123456Z", spelling)), (transport, body) -> new IvrInboundProviders.Available<>(verified()), service("IGNORED", "HEARTBEAT_IGNORED")).getStatus()).isEqualTo(200);
        }
    }
    @Test void returnsExactReceiptForAllThreeOutcomes() throws Exception {
        var mapper = tools.jackson.databind.json.JsonMapper.builder().build();
        for (String status : List.of("APPLIED", "IGNORED", "QUARANTINED")) {
            var response = dispatch(request(ROUTE, BODY), (transport, body) -> new IvrInboundProviders.Available<>(verified()), service(status, null));
            var json = mapper.readTree(response.getContentAsString()); assertThat(json.size()).isEqualTo(4); assertThat(json.get("processingStatus").asString()).isEqualTo(status);
            assertThat(response.getHeader("Cache-Control")).isEqualTo("no-store"); assertThat(response.getHeader("X-Content-Type-Options")).isEqualTo("nosniff");
        }
    }
    @Test void mapsOnlyFrozenProblemsWithoutPrivateDetails() throws Exception {
        for (var code : IvrInboundResolveException.Code.values()) {
            if (code == IvrInboundResolveException.Code.SESSION_IDENTITY_MISMATCH) continue;
            var response = dispatch(request(ROUTE, BODY), (transport, body) -> new IvrInboundProviders.Available<>(verified()), invocation -> { throw new IvrInboundResolveException(code); });
            assertThat(response.getStatus()).isEqualTo(code.status()); assertThat(response.getContentAsString()).doesNotContain("payload", "ciphertext", "private-provider");
            assertThat(tools.jackson.databind.json.JsonMapper.builder().build().readTree(response.getContentAsString()).size()).isEqualTo(5);
        }
    }
    @Test void handlesErrorDispatchAndUnavailableProviders() throws Exception {
        assertThat(dispatch(request(ROUTE, BODY), null, null).getStatus()).isEqualTo(503);
        assertThat(dispatch(request(ROUTE, BODY), (transport, body) -> { throw new IllegalStateException("private-provider"); }, null).getStatus()).isEqualTo(503);
        var error = request("/custom-error", BODY); error.setDispatcherType(jakarta.servlet.DispatcherType.ERROR); error.setAttribute(jakarta.servlet.RequestDispatcher.ERROR_REQUEST_URI, ROUTE);
        assertThat(dispatch(error, null, null).getStatus()).isEqualTo(500);
        for (String callId : Arrays.asList(null, "", " ")) {
            var malformed = new IvrCallEventProviders.VerifiedEvent(SERVICE, callId, SESSION, "node", "v1", new IvrCallEventProviders.EnvelopeAuthenticated());
            assertThat(dispatch(request(ROUTE, BODY), (transport, body) -> new IvrInboundProviders.Available<>(malformed), service("IGNORED", null)).getStatus()).isEqualTo(503);
        }
        assertThat(dispatch(request(ROUTE, BODY), (transport, body) -> null, null).getStatus()).isEqualTo(503);
    }
    @Test void keepsOldRoutesAndCustomerAuthenticationIntact() throws Exception {
        for (String route : List.of("/api/v1/ivr/inbound/resolve", "/api/v1/ivr/calls/call/activation-confirmations", "/api/v1/ivr/calls/call/outbound-authorizations"))
            assertThat(dispatch(request(route, "not-json"), null, null).getStatus()).isEqualTo(503);
    }
}
