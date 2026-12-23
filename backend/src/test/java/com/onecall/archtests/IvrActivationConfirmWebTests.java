package com.onecall.archtests;

import com.onecall.core.ivr.internal.activationconfirm.*;
import com.onecall.core.ivr.internal.inboundresolve.*;
import com.onecall.core.ivr.internal.web.*;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.support.DefaultListableBeanFactory;
import org.springframework.mock.web.*;
import static org.assertj.core.api.Assertions.*;

class IvrActivationConfirmWebTests {
    private static final String ROUTE = "/api/v1/ivr/calls/call/activation-confirmations";
    private final String body = "{\"eventId\":\"event\",\"policyCode\":\"policy\",\"policyVersion\":\"1\",\"promptVersion\":\"prompt\",\"contentSha256\":\"" + "b".repeat(64) + "\",\"decision\":\"ACCEPT\"}";
    private IvrActivationConfirmProviders.VerifiedConfirmation facts() {
        return new IvrActivationConfirmProviders.VerifiedConfirmation(new IvrInboundProviders.VerifiedFacts(IvrInboundProviders.CallerObservation.TRUSTED,
                "12345678", "MOBILE", "87654321", "node", "INBOUND", UUID.randomUUID(), "call", "v1", null), UUID.randomUUID(), UUID.randomUUID(), "1", "b".repeat(64));
    }
    private MockHttpServletRequest request(String method, String uri) {
        var request = new MockHttpServletRequest(method, uri); request.setServletPath(uri); request.setContent(body.getBytes(StandardCharsets.UTF_8));
        request.addHeader("X-ONECALL-SIGNATURE", "signature-sentinel"); request.addHeader("X-ONECALL-TIMESTAMP", "timestamp"); request.addHeader("X-ONECALL-NONCE", "nonce-sentinel");
        return request;
    }
    private MockHttpServletResponse filter(MockHttpServletRequest request, IvrActivationConfirmProviders.TrustedConfirmationVerifier verifier, jakarta.servlet.FilterChain chain) throws Exception {
        var beans = new DefaultListableBeanFactory(); beans.registerSingleton("confirmation", verifier);
        var response = new MockHttpServletResponse();
        new IvrBoundaryFilter(beans.getBeanProvider(IvrInboundProviders.TrustedIngressVerifier.class), beans.getBeanProvider(IvrActivationConfirmProviders.TrustedConfirmationVerifier.class), new IvrProblemWriter(), "/custom-error").doFilter(request, response, chain);
        return response;
    }
    @Test void admitsOnlyExactConfirmationRouteAndMethod() throws Exception {
        for (String context : List.of("", "/gateway")) {
            var customerBeans = new DefaultListableBeanFactory(); var customerCalls = new AtomicInteger();
            customerBeans.registerSingleton("customerVerifier", (com.onecall.core.customer_iam.internal.security.CustomerSessionVerifier) (bearer, audience) -> {
                customerCalls.incrementAndGet(); throw new AssertionError("IVR route reached customer authentication");
            });
            var customer = new com.onecall.core.customer_iam.internal.web.CustomerBoundaryFilter(
                    new com.onecall.core.customer_iam.internal.security.CustomerBearerAuthenticator(customerBeans.getBeanProvider(com.onecall.core.customer_iam.internal.security.CustomerSessionVerifier.class)),
                    new com.onecall.core.customer_iam.internal.web.CustomerProblemWriter());
            var invocationFacts = facts(); var controllers = new DefaultListableBeanFactory(); var controllerCalls = new AtomicInteger();
            controllers.registerSingleton("confirmationService", (IvrActivationConfirmService) invocation -> {
                controllerCalls.incrementAndGet(); assertThat(invocation.callId()).isEqualTo("call");
                return new IvrInboundResolveService.Decision(UUID.randomUUID(), "call", "ACTIVATION_NEXT_ACTION", IvrInboundResolveService.Action.GUIDE_ACTIVATION,
                        IvrInboundResolveService.CallerState.UNREGISTERED, IvrInboundResolveService.TaskMatch.NONE, "CONSENT_REQUIRED", 0,
                        java.time.Instant.EPOCH, null, null, null, java.time.Instant.EPOCH, null);
            });
            var controller = new IvrActivationConfirmController(controllers.getBeanProvider(IvrActivationConfirmService.class));
            var request = request("POST", context + ROUTE); request.setContextPath(context); request.setServletPath(ROUTE);
            var admitted = filter(request, (transport, complete) -> new IvrInboundProviders.Available<>(invocationFacts),
                    (incoming, outgoing) -> customer.doFilter(incoming, outgoing, (trusted, response) -> {
                        assertThat(controller.confirmIvrActivation((jakarta.servlet.http.HttpServletRequest) trusted)).containsEntry("purpose", "ACTIVATION_NEXT_ACTION");
                    }));
            assertThat(admitted.getStatus()).isEqualTo(200); assertThat(controllerCalls.get()).isEqualTo(1); assertThat(customerCalls.get()).isZero();
        }
        var hits = new AtomicInteger();
        var response = filter(request("POST", ROUTE), (request, complete) -> new IvrInboundProviders.Available<>(facts()), (request, outgoing) -> hits.incrementAndGet());
        assertThat(response.getStatus()).isEqualTo(200); assertThat(hits.get()).isEqualTo(1);
        for (String uri : List.of(ROUTE + "/", ROUTE.replace("/call/", "/./"), ROUTE.replace("/call/", "/%63all/"), ROUTE.replace("/call/", "/%2f/"), ROUTE.replace("/call/", "/a;b/"), ROUTE.replace("/call/", "/%C0%AF/"))) {
            assertThat(filter(request("POST", uri), (request, complete) -> { throw new AssertionError("invalid route verified"); }, (request, outgoing) -> { throw new AssertionError("invalid route admitted"); }).getStatus()).isEqualTo(404);
        }
        assertThat(filter(request("GET", ROUTE), (request, complete) -> { throw new AssertionError(); }, (request, outgoing) -> { throw new AssertionError(); }).getStatus()).isEqualTo(404);
        assertThat(IvrActivationConfirmSemantics.route("", "/api/v1/ivr/calls/%E4%B8%AD/activation-confirmations", "/api/v1/ivr/calls/中/activation-confirmations")).isEqualTo("中");
    }
    @Test void authenticatesCompleteBodyBeforeClosedBinding() throws Exception {
        for (byte[] bytes : List.of("{".getBytes(StandardCharsets.UTF_8), new byte[8193])) {
            var request = request("POST", ROUTE); request.setContent(bytes); var calls = new AtomicInteger();
            var response = filter(request, (transport, complete) -> {
                calls.incrementAndGet(); if (bytes.length > 8192) assertThat(complete).isNull(); else assertThat(complete).isEqualTo(bytes);
                return new IvrInboundProviders.Denied<>(IvrInboundResolveException.Code.UNAUTHENTICATED);
            }, (incoming, outgoing) -> { throw new AssertionError(); });
            assertThat(response.getStatus()).isEqualTo(401); assertThat(calls.get()).isEqualTo(1);
        }
        var malformed = request("POST", ROUTE); malformed.setContent("{".getBytes(StandardCharsets.UTF_8));
        assertThat(filter(malformed, (request, complete) -> new IvrInboundProviders.Available<>(facts()), (request, outgoing) -> { throw new AssertionError(); }).getStatus()).isEqualTo(422);
    }
    @Test void rejectsNoncanonicalArgumentsAndHeaders() throws Exception {
        for (String event : List.of("", " ", "e".repeat(129))) {
            var request = request("POST", ROUTE); request.setContent(body.replace("\"event\"", "\"" + event + "\"").getBytes(StandardCharsets.UTF_8));
            assertThat(filter(request, (transport, complete) -> new IvrInboundProviders.Available<>(facts()), (incoming, outgoing) -> { throw new AssertionError(); }).getStatus()).isEqualTo(400);
        }
        for (String invalid : List.of(body.replace("ACCEPT", "DECLINE"), body.replace("\"policy\"", "null"), body.replace("\"policy\"", "\"" + "p".repeat(65) + "\""), body.replace("\"eventId\":", "\"unknown\":1,\"eventId\":"), body + "{}")) {
            var request = request("POST", ROUTE); request.setContent(invalid.getBytes(StandardCharsets.UTF_8));
            assertThat(filter(request, (transport, complete) -> new IvrInboundProviders.Available<>(facts()), (incoming, outgoing) -> { throw new AssertionError(); }).getStatus()).isEqualTo(422);
        }
        var duplicate = request("POST", ROUTE); duplicate.addHeader("X-ONECALL-NONCE", "second");
        assertThat(filter(duplicate, (transport, complete) -> new IvrInboundProviders.Available<>(facts()), (incoming, outgoing) -> { throw new AssertionError(); }).getStatus()).isEqualTo(400);
    }
    @Test void mapsEveryNormalDecisionAndFrozenProblem() throws Exception {
        for (var code : IvrInboundResolveException.Code.values()) {
            var response = filter(request("POST", ROUTE), (request, complete) -> new IvrInboundProviders.Available<>(facts()), (request, outgoing) -> { throw new IvrInboundResolveException(code); });
            assertThat(response.getStatus()).isEqualTo(code.status());
            var json = tools.jackson.databind.json.JsonMapper.builder().build().readTree(response.getContentAsString());
            assertThat(json.size()).isEqualTo(5); assertThat(json.get("code").asString()).isEqualTo(code.name()); assertThat(response.getContentType()).isEqualTo("application/problem+json");
        }
        for (var code : List.of(IvrInboundResolveException.Code.SERVICE_UNAVAILABLE, IvrInboundResolveException.Code.SESSION_IDENTITY_MISMATCH)) {
            var response = filter(request("POST", ROUTE), (request, complete) -> new IvrInboundProviders.Available<>(facts()),
                    (request, outgoing) -> { throw new jakarta.servlet.ServletException("sensitive wrapper", new IvrInboundResolveException(code)); });
            assertThat(response.getStatus()).isEqualTo(code.status()); assertThat(response.getContentAsString()).doesNotContain("sensitive wrapper");
        }
    }
    @Test void rejectsForgedIdentityWithoutAudienceFallback() throws Exception {
        var beans = new DefaultListableBeanFactory();
        var controller = new IvrActivationConfirmController(beans.getBeanProvider(IvrActivationConfirmService.class));
        var request = request("POST", ROUTE); request.addHeader("Authorization", "Bearer customer-sentinel"); request.setAttribute("verifiedConfirmation", facts());
        assertThatThrownBy(() -> controller.confirmIvrActivation(request)).isInstanceOfSatisfying(IvrInboundResolveException.class, failure -> assertThat(failure.code()).isEqualTo(IvrInboundResolveException.Code.UNAUTHENTICATED));
        assertThat(filter(request, (transport, complete) -> new IvrInboundProviders.Unavailable<>(), (incoming, outgoing) -> { throw new AssertionError(); }).getStatus()).isEqualTo(503);
    }
    @Test void redactsErrorsResponsesAndBothErrorDispatchPaths() throws Exception {
        for (String path : List.of("/error", "/custom-error")) {
            var request = request("POST", path); request.setDispatcherType(jakarta.servlet.DispatcherType.ERROR); request.setAttribute(jakarta.servlet.RequestDispatcher.ERROR_REQUEST_URI, ROUTE);
            var response = filter(request, (transport, complete) -> { throw new AssertionError(); }, (incoming, outgoing) -> { throw new AssertionError(); });
            assertThat(response.getStatus()).isEqualTo(500); assertThat(response.getContentAsString()).doesNotContain("signature-sentinel", "nonce-sentinel", "12345678");
            assertThat(response.getHeader("Cache-Control")).contains("no-store"); assertThat(response.getHeader("X-Content-Type-Options")).isEqualTo("nosniff");
        }
        var response = filter(request("POST", ROUTE), (transport, complete) -> new IvrInboundProviders.Available<>(facts()), (incoming, outgoing) -> { throw new IllegalStateException("sensitive SQL sentinel"); });
        assertThat(response.getStatus()).isEqualTo(500); assertThat(response.getContentAsString()).doesNotContain("sensitive", "SQL", "sentinel");
    }
}
