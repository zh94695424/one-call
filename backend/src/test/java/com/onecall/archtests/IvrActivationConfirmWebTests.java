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
                "12345678", "MOBILE", "87654321", "node", "INBOUND", UUID.randomUUID(), "call", "v1", "prompt"), UUID.randomUUID(), UUID.randomUUID(), "1", "b".repeat(64));
    }
    private MockHttpServletRequest request(String method, String uri) {
        var request = new MockHttpServletRequest(method, uri); request.setServletPath(uri); request.setContent(body.getBytes(StandardCharsets.UTF_8));
        request.addHeader("X-ONECALL-SIGNATURE", "signature-sentinel"); request.addHeader("X-ONECALL-TIMESTAMP", "timestamp"); request.addHeader("X-ONECALL-NONCE", "nonce-sentinel");
        return request;
    }
    private MockHttpServletResponse filter(MockHttpServletRequest request, IvrActivationConfirmProviders.TrustedConfirmationVerifier verifier, jakarta.servlet.FilterChain chain) throws Exception {
        var beans = new DefaultListableBeanFactory(); beans.registerSingleton("confirmation", verifier);
        var response = new MockHttpServletResponse();
        new IvrBoundaryFilter(beans.getBeanProvider(IvrInboundProviders.TrustedIngressVerifier.class), beans.getBeanProvider(IvrActivationConfirmProviders.TrustedConfirmationVerifier.class),beans.getBeanProvider(com.onecall.core.ivr.internal.directauthorization.IvrDirectAuthorizationProviders.TrustedDirectAuthorizationVerifier.class), beans.getBeanProvider(com.onecall.core.ivr.internal.callevent.IvrCallEventProviders.TrustedEventVerifier.class), new IvrProblemWriter(), "/custom-error").doFilter(request, response, chain);
        return response;
    }
    @Test void admitsOnlyExactConfirmationRouteAndMethod() throws Exception {
        for (String context : List.of("", "/gateway")) {
            var customerBeans = new DefaultListableBeanFactory(); var customerCalls = new AtomicInteger();
            customerBeans.registerSingleton("customerVerifier", (com.onecall.core.customer_iam.internal.security.CustomerSessionVerifier) (bearer, audience) -> {
                customerCalls.incrementAndGet(); throw new AssertionError("IVR route reached customer authentication");
            });
            org.springframework.boot.web.servlet.FilterRegistrationBean<?> customer = org.springframework.test.util.ReflectionTestUtils.invokeMethod(
                    new com.onecall.core.customer_iam.internal.web.CustomerWebConfiguration(), "customerBoundaryFilterRegistration",
                    customerBeans.getBeanProvider(com.onecall.core.customer_iam.internal.security.CustomerSessionVerifier.class), new com.onecall.core.customer_iam.internal.web.CustomerProblemWriter());
            assertThat(customer.getOrder()).isEqualTo(org.springframework.core.Ordered.HIGHEST_PRECEDENCE + 1);
            assertThat(customer.getUrlPatterns()).containsExactly("/*");
            var invocationFacts = facts(); var controllers = new DefaultListableBeanFactory(); var controllerCalls = new AtomicInteger();
            controllers.registerSingleton("confirmationService", (IvrActivationConfirmService) invocation -> {
                controllerCalls.incrementAndGet(); assertThat(invocation.callId()).isEqualTo("call");
                return new IvrInboundResolveService.Decision(UUID.randomUUID(), "call", "ACTIVATION_NEXT_ACTION", IvrInboundResolveService.Action.GUIDE_ACTIVATION,
                        IvrInboundResolveService.CallerState.UNREGISTERED, IvrInboundResolveService.TaskMatch.NONE, "CONSENT_REQUIRED", 0,
                        java.time.Instant.EPOCH, null, null, null, java.time.Instant.EPOCH, null);
            });
            var controller = new IvrActivationConfirmController(controllers.getBeanProvider(IvrActivationConfirmService.class));
            customerBeans.registerSingleton("confirmation", (IvrActivationConfirmProviders.TrustedConfirmationVerifier) (transport, complete) -> new IvrInboundProviders.Available<>(invocationFacts));
            org.springframework.boot.web.servlet.FilterRegistrationBean<?> ivr = org.springframework.test.util.ReflectionTestUtils.invokeMethod(new IvrWebConfiguration(), "ivrBoundaryFilterRegistration",
                    customerBeans.getBeanProvider(IvrInboundProviders.TrustedIngressVerifier.class), customerBeans.getBeanProvider(IvrActivationConfirmProviders.TrustedConfirmationVerifier.class),customerBeans.getBeanProvider(com.onecall.core.ivr.internal.directauthorization.IvrDirectAuthorizationProviders.TrustedDirectAuthorizationVerifier.class), customerBeans.getBeanProvider(com.onecall.core.ivr.internal.callevent.IvrCallEventProviders.TrustedEventVerifier.class), new IvrProblemWriter(), "/custom-error");
            assertThat(ivr.getOrder()).isEqualTo(org.springframework.core.Ordered.HIGHEST_PRECEDENCE);
            assertThat(ivr.getUrlPatterns()).containsExactly("/*");
            var request = request("POST", context + ROUTE); request.setContextPath(context); request.setServletPath(ROUTE);
            var admitted = new MockHttpServletResponse();
            ivr.getFilter().doFilter(request, admitted,
                    (incoming, outgoing) -> customer.getFilter().doFilter(incoming, outgoing, (trusted, response) -> {
                        assertThat(controller.confirmIvrActivation((jakarta.servlet.http.HttpServletRequest) trusted)).containsEntry("purpose", "ACTIVATION_NEXT_ACTION");
                    }));
            assertThat(admitted.getStatus()).isEqualTo(200); assertThat(controllerCalls.get()).isEqualTo(1); assertThat(customerCalls.get()).isZero();
            var resolveCalls = new AtomicInteger();
            controllers.registerSingleton("resolve", (IvrInboundResolveService) invocation -> {
                resolveCalls.incrementAndGet(); return new IvrInboundResolveService.Decision(UUID.randomUUID(), "call", IvrInboundResolveService.Action.GUIDE_ACTIVATION,
                        IvrInboundResolveService.CallerState.UNREGISTERED, IvrInboundResolveService.TaskMatch.NONE, "ACTIVATION_REQUIRED", 0, java.time.Instant.EPOCH, null, null, null, java.time.Instant.EPOCH, null);
            });
            var resolveLine = invocationFacts.line();
            var resolveFacts = new IvrInboundProviders.VerifiedFacts(resolveLine.observation(), resolveLine.canonicalCaller(), resolveLine.numberType(),
                    resolveLine.canonicalAccessNumber(), resolveLine.nodeId(), resolveLine.entryMode(), resolveLine.serviceId(), resolveLine.callId(), resolveLine.protocolVersion(), null);
            customerBeans.registerSingleton("ingress", (IvrInboundProviders.TrustedIngressVerifier) (transport, complete) -> new IvrInboundProviders.Available<>(resolveFacts));
            var resolve = request("POST", context + "/api/v1/ivr/inbound/resolve"); resolve.setContextPath(context); resolve.setServletPath("/api/v1/ivr/inbound/resolve");
            resolve.setContent("{\"callId\":\"call\",\"purpose\":\"INBOUND_RESOLVE\",\"protocolVersion\":\"v1\"}".getBytes(StandardCharsets.UTF_8));
            var resolved = new MockHttpServletResponse();
            ivr.getFilter().doFilter(resolve, resolved, (incoming, outgoing) -> customer.getFilter().doFilter(incoming, outgoing,
                    (trusted, response) -> assertThat(new IvrInboundResolveController(controllers.getBeanProvider(IvrInboundResolveService.class)).resolve((jakarta.servlet.http.HttpServletRequest) trusted)).containsEntry("purpose", "INBOUND_RESOLVE")));
            assertThat(resolved.getStatus()).isEqualTo(200); assertThat(resolveCalls.get()).isEqualTo(1); assertThat(customerCalls.get()).isZero();
            var unicodeFacts = new IvrActivationConfirmProviders.VerifiedConfirmation(new IvrInboundProviders.VerifiedFacts(invocationFacts.line().observation(), invocationFacts.line().canonicalCaller(),
                    invocationFacts.line().numberType(), invocationFacts.line().canonicalAccessNumber(), "node", "INBOUND", invocationFacts.line().serviceId(), "中", "v1", "prompt"),
                    invocationFacts.sessionId(), invocationFacts.confirmedSubjectId(), "1", "b".repeat(64));
            customerBeans.destroySingleton("confirmation"); customerBeans.registerSingleton("confirmation", (IvrActivationConfirmProviders.TrustedConfirmationVerifier) (transport, complete) -> new IvrInboundProviders.Available<>(unicodeFacts));
            controllers.destroySingleton("confirmationService"); controllers.registerSingleton("confirmationService", (IvrActivationConfirmService) invocation -> {
                assertThat(invocation.callId()).isEqualTo("中"); return new IvrInboundResolveService.Decision(UUID.randomUUID(), "中", "ACTIVATION_NEXT_ACTION", IvrInboundResolveService.Action.GUIDE_ACTIVATION,
                        IvrInboundResolveService.CallerState.UNREGISTERED, IvrInboundResolveService.TaskMatch.NONE, "CONSENT_REQUIRED", 0, java.time.Instant.EPOCH, null, null, null, java.time.Instant.EPOCH, null);
            });
            var unicode = request("POST", context + ROUTE.replace("/call/", "/%E4%B8%AD/")); unicode.setContextPath(context); unicode.setServletPath(ROUTE.replace("/call/", "/中/"));
            var unicodeResponse = new MockHttpServletResponse();
            ivr.getFilter().doFilter(unicode, unicodeResponse, (incoming, outgoing) -> customer.getFilter().doFilter(incoming, outgoing,
                    (trusted, outgoingResponse) -> assertThat(controller.confirmIvrActivation((jakarta.servlet.http.HttpServletRequest) trusted)).containsEntry("callId", "中")));
            assertThat(unicodeResponse.getStatus()).isEqualTo(200); assertThat(customerCalls.get()).isZero();
        }
        var hits = new AtomicInteger();
        var response = filter(request("POST", ROUTE), (request, complete) -> new IvrInboundProviders.Available<>(facts()), (request, outgoing) -> hits.incrementAndGet());
        assertThat(response.getStatus()).isEqualTo(200); assertThat(hits.get()).isEqualTo(1);
        for (String uri : List.of(ROUTE + "/", ROUTE.replace("/call/", "/"), ROUTE.replace("/call/", "/call/extra/"), ROUTE.replace("/call/", "//call/"), ROUTE.replace("/call/", "/./"), ROUTE.replace("/call/", "/%63all/"), ROUTE.replace("/call/", "/%2f/"), ROUTE.replace("/call/", "/a\\b/"), ROUTE.replace("/call/", "/a;b/"), ROUTE.replace("/call/", "/%C0%AF/"))) {
            assertThat(filter(request("POST", uri), (request, complete) -> { throw new AssertionError("invalid route verified"); }, (request, outgoing) -> { throw new AssertionError("invalid route admitted"); }).getStatus()).isEqualTo(404);
        }
        assertThat(IvrActivationConfirmSemantics.route("", ROUTE + "?x=1", ROUTE + "?x=1")).isNull();
        assertThat(IvrActivationConfirmSemantics.route("/gateway", ROUTE, ROUTE)).isNull();
        assertThat(IvrActivationConfirmSemantics.route("", ROUTE, ROUTE + "/extra")).isNull();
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
        var customerBeans = new DefaultListableBeanFactory();
        var customer = new com.onecall.core.customer_iam.internal.web.CustomerBoundaryFilter(new com.onecall.core.customer_iam.internal.security.CustomerBearerAuthenticator(
                customerBeans.getBeanProvider(com.onecall.core.customer_iam.internal.security.CustomerSessionVerifier.class)), new com.onecall.core.customer_iam.internal.web.CustomerProblemWriter());
        var invalidRequests = new ArrayList<MockHttpServletRequest>();
        for (String segment : List.of("", "call/extra", "/call", ".", "..", "%2F", "%5C", "a\\b", "%", "%2", "%GG", "%C0%AF", "%E4%B8", "%e4%b8%ad", "%63all", "%252F", "a;b"))
            invalidRequests.add(request("POST", ROUTE.replace("/call/", "/" + segment + "/")));
        for (String suffix : List.of("/", "/extra")) invalidRequests.add(request("POST", ROUTE + suffix));
        for (String method : List.of("GET", "PUT", "PATCH", "DELETE", "OPTIONS", "HEAD")) invalidRequests.add(request(method, ROUTE));
        for (String query : List.of("", "x=1")) { var candidate = request("POST", ROUTE); candidate.setQueryString(query); invalidRequests.add(candidate); }
        var wrongContext = request("POST", ROUTE); wrongContext.setContextPath("/gateway"); invalidRequests.add(wrongContext);
        var wrongServlet = request("POST", ROUTE); wrongServlet.setServletPath(ROUTE.replace("/call/", "/other/")); invalidRequests.add(wrongServlet);
        var wrongUri = request("POST", "/gateway" + ROUTE); wrongUri.setServletPath(ROUTE); invalidRequests.add(wrongUri);
        for (var candidate : invalidRequests) {
            var full = filter(candidate, (transport, complete) -> { throw new AssertionError("invalid route verified"); },
                    (incoming, outgoing) -> customer.doFilter(incoming, outgoing, (trusted, response) -> { throw new AssertionError("invalid route admitted"); }));
            assertThat(full.getStatus()).as(candidate.getRequestURI()).isEqualTo(404);
            var direct = new MockHttpServletResponse(); customer.doFilter(candidate, direct, (incoming, outgoing) -> { throw new AssertionError("independent customer path gate bypassed"); });
            assertThat(direct.getStatus()).as(candidate.getRequestURI()).isEqualTo(404);
        }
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
        for (String field : List.of("node", "entry", "protocol", "prompt", "long-prompt", "null-prompt", "different-prompt")) {
            var malformedFacts = new IvrActivationConfirmProviders.VerifiedConfirmation(new IvrInboundProviders.VerifiedFacts(IvrInboundProviders.CallerObservation.TRUSTED,
                    "12345678", "MOBILE", "87654321", field.equals("node") ? "" : "node", field.equals("entry") ? "" : "INBOUND", UUID.randomUUID(), "call", field.equals("protocol") ? "" : "v1",
                    field.equals("prompt") ? " " : field.equals("long-prompt") ? "p".repeat(65) : field.equals("null-prompt") ? null
                            : field.equals("different-prompt") ? "other-prompt" : "prompt"), UUID.randomUUID(), UUID.randomUUID(), "1", "b".repeat(64));
            var problem = filter(request("POST", ROUTE), (transport, complete) -> new IvrInboundProviders.Available<>(malformedFacts), (incoming, outgoing) -> { throw new AssertionError(); });
            assertThat(problem.getStatus()).isEqualTo(503); assertThat(problem.getContentAsString()).contains("SERVICE_UNAVAILABLE").doesNotContain("87654321", "12345678", "signature-sentinel", "nonce-sentinel");
            var malformedBody = request("POST", ROUTE); malformedBody.setContent("{".getBytes(StandardCharsets.UTF_8));
            assertThat(filter(malformedBody, (transport, complete) -> new IvrInboundProviders.Available<>(malformedFacts), (incoming, outgoing) -> { throw new AssertionError(); }).getStatus()).isEqualTo(422);
            var malformedHeader = request("POST", ROUTE); malformedHeader.addHeader("X-ONECALL-NONCE", "duplicate");
            assertThat(filter(malformedHeader, (transport, complete) -> new IvrInboundProviders.Available<>(malformedFacts), (incoming, outgoing) -> { throw new AssertionError(); }).getStatus()).isEqualTo(400);
        }
    }
    @Test void mapsEveryNormalDecisionAndFrozenProblem() throws Exception {
        for (var code : java.util.Arrays.stream(IvrInboundResolveException.Code.values()).filter(code -> code != IvrInboundResolveException.Code.CALL_UNKNOWN && code != IvrInboundResolveException.Code.EVENT_ID_CONFLICT).toList()) {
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
