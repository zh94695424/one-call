package com.onecall.archtests;

import com.onecall.core.ivr.internal.directauthorization.*;
import com.onecall.core.ivr.internal.inboundresolve.*;
import com.onecall.core.ivr.internal.inboundresolve.IvrInboundResolveService.*;
import com.onecall.core.ivr.internal.web.*;
import com.onecall.core.customer_iam.internal.security.*;
import com.onecall.core.customer_iam.internal.web.*;
import jakarta.servlet.*;
import jakarta.servlet.http.HttpServletRequest;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.*;
import java.util.concurrent.atomic.*;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.support.DefaultListableBeanFactory;
import org.springframework.mock.web.*;
import static org.assertj.core.api.Assertions.*;

class IvrDirectAuthorizationWebTests {
    private static final String PATH = "/api/v1/ivr/calls/call/outbound-authorizations";
    private static final String BODY = "{\"eventId\":\"event\",\"callee\":\"12345645\",\"promptVersion\":\"prompt\",\"confirmationKey\":\"accept\",\"confirmationContent\":\"confirmed\"}";
    private static final class Harness {
        final DefaultListableBeanFactory beans = new DefaultListableBeanFactory();
        final AtomicInteger calls = new AtomicInteger();
        final AtomicReference<byte[]> observed = new AtomicReference<>();
        final UUID session = UUID.randomUUID();
        IvrInboundProviders.Result<IvrDirectAuthorizationProviders.VerifiedDirectAuthorization> result;
        Decision decision;
        RuntimeException failure;
        Harness() {
            var line = new IvrInboundProviders.VerifiedFacts(IvrInboundProviders.CallerObservation.TRUSTED, "12345678", "MOBILE", "87654321", "node", "INBOUND", UUID.randomUUID(), "call", "v1", "prompt");
            result = new IvrInboundProviders.Available<>(new IvrDirectAuthorizationProviders.VerifiedDirectAuthorization(line, session, "12345645", "accept", "confirmed", true));
            var now = Instant.now();
            decision = new Decision(UUID.randomUUID(), "call", "DIRECT_AUTHORIZATION", null, CallerState.ACTIVE, TaskMatch.NONE, "DIRECT_AUTHORIZED", 100, now, UUID.randomUUID(), 30, now.plusSeconds(20), now, null, new Authorization("12345645"));
            beans.registerSingleton("directVerifier", (IvrDirectAuthorizationProviders.TrustedDirectAuthorizationVerifier) (request, body) -> { observed.set(body); return result; });
            beans.registerSingleton("directService", (IvrDirectAuthorizationService) invocation -> { calls.incrementAndGet(); if (failure != null) throw failure; return decision; });
        }
        MockHttpServletRequest request(String method, String path, String body) {
            var request = new MockHttpServletRequest(method, path); request.setServletPath(path); request.setContent(body.getBytes(StandardCharsets.UTF_8));
            request.addHeader("X-ONECALL-SIGNATURE", "signature"); request.addHeader("X-ONECALL-TIMESTAMP", "timestamp"); request.addHeader("X-ONECALL-NONCE", "nonce");
            return request;
        }
        CustomerBoundaryFilter customer() { return new CustomerBoundaryFilter(new CustomerBearerAuthenticator(beans.getBeanProvider(CustomerSessionVerifier.class)), new CustomerProblemWriter()); }
        MockHttpServletResponse run(MockHttpServletRequest request) throws Exception {
            var response = new MockHttpServletResponse();
            var filter = new IvrBoundaryFilter(beans.getBeanProvider(IvrInboundProviders.TrustedIngressVerifier.class),
                    beans.getBeanProvider(com.onecall.core.ivr.internal.activationconfirm.IvrActivationConfirmProviders.TrustedConfirmationVerifier.class),
                    beans.getBeanProvider(IvrDirectAuthorizationProviders.TrustedDirectAuthorizationVerifier.class), beans.getBeanProvider(com.onecall.core.ivr.internal.callevent.IvrCallEventProviders.TrustedEventVerifier.class), new IvrProblemWriter(), "/custom-error");
            var controller = new IvrDirectAuthorizationController(beans.getBeanProvider(IvrDirectAuthorizationService.class));
            filter.doFilter(request, response, (incoming, outgoing) -> customer().doFilter(incoming, outgoing, (trusted, output) -> {
                var payload = controller.authorizeIvrDirectOutbound((HttpServletRequest) trusted);
                output.getWriter().write(tools.jackson.databind.json.JsonMapper.builder().build().writeValueAsString(payload));
            }));
            return response;
        }
    }
    @Test void admitsOnlyExactDirectPostAndCanonicalCallId() throws Exception {
        var harness = new Harness(); assertThat(harness.run(harness.request("POST", PATH, BODY)).getStatus()).isEqualTo(200); assertThat(harness.calls).hasValue(1);
        for (String method : List.of("GET", "PUT", "PATCH", "DELETE", "HEAD", "OPTIONS")) assertThat(harness.run(harness.request(method, PATH, BODY)).getStatus()).isEqualTo(404);
        for (String path : List.of(PATH + "/", PATH + ";x", PATH.replace("/call/", "/%63all/"), PATH.replace("/call/", "/a%2Fb/"), PATH.replace("/call/", "/../"))) {
            assertThat(harness.run(harness.request("POST", path, BODY)).getStatus()).isEqualTo(404);
            var response = new MockHttpServletResponse(); var reached = new AtomicBoolean();
            harness.customer().doFilter(harness.request("POST", path, BODY), response, (request, result) -> reached.set(true));
            assertThat(reached).isFalse();
        }
        for (String query : List.of("", "x=y")) { var request = harness.request("POST", PATH, BODY); request.setQueryString(query); assertThat(harness.run(request).getStatus()).isEqualTo(404); }
        assertThat(harness.calls).hasValue(1);
        for (String context : List.of("", "/gateway", "/gateway/nested")) {
            var canonical = harness.request("POST", context + PATH, BODY);
            canonical.setContextPath(context); canonical.setServletPath(PATH);
            assertThat(harness.run(canonical).getStatus()).isEqualTo(200);
            var response = new MockHttpServletResponse(); var reached = new AtomicBoolean();
            harness.customer().doFilter(canonical, response, (request, result) -> reached.set(true));
            assertThat(reached).isTrue();
            var unicode = harness.request("POST", context + PATH.replace("/call/", "/%E4%B8%AD/"), BODY);
            unicode.setContextPath(context); unicode.setServletPath(PATH.replace("/call/", "/中/"));
            var verified = ((IvrInboundProviders.Available<IvrDirectAuthorizationProviders.VerifiedDirectAuthorization>) harness.result).value();
            var line = verified.line();
            harness.result = new IvrInboundProviders.Available<>(new IvrDirectAuthorizationProviders.VerifiedDirectAuthorization(
                    new IvrInboundProviders.VerifiedFacts(line.observation(), line.canonicalCaller(), line.numberType(), line.canonicalAccessNumber(),
                            line.nodeId(), line.entryMode(), line.serviceId(), "中", line.protocolVersion(), line.promptVersion()),
                    verified.sessionId(), verified.canonicalCallee(), verified.confirmationKey(), verified.confirmationContent(), verified.confirmationAccepted()));
            assertThat(harness.run(unicode).getStatus()).isEqualTo(200);
            reached.set(false); harness.customer().doFilter(unicode, response, (request, result) -> reached.set(true)); assertThat(reached).isTrue();
            harness.result = new IvrInboundProviders.Available<>(verified);
        }
        int admitted = harness.calls.get();
        for (String segment : List.of("", ".", "..", "%2F", "%5C", "%", "%2", "%GG", "%C0%AF", "%E4%B8", "%e4%b8%ad", "%252F", "a;b", "call/extra")) {
            var invalid = harness.request("POST", PATH.replace("/call/", "/" + segment + "/"), BODY);
            assertThat(harness.run(invalid).getStatus()).isEqualTo(404);
            var response = new MockHttpServletResponse(); var reached = new AtomicBoolean();
            harness.customer().doFilter(invalid, response, (request, result) -> reached.set(true)); assertThat(reached).isFalse();
        }
        for (String method : List.of("GET", "PUT", "PATCH", "DELETE", "HEAD", "OPTIONS")) {
            var response = new MockHttpServletResponse(); var reached = new AtomicBoolean();
            harness.customer().doFilter(harness.request(method, PATH, BODY), response, (request, result) -> reached.set(true)); assertThat(reached).isFalse();
        }
        for (String query : List.of("", "x=y")) {
            var invalid = harness.request("POST", PATH, BODY); invalid.setQueryString(query);
            var response = new MockHttpServletResponse(); var reached = new AtomicBoolean();
            harness.customer().doFilter(invalid, response, (request, result) -> reached.set(true)); assertThat(reached).isFalse();
        }
        var wrongContext = harness.request("POST", PATH, BODY); wrongContext.setContextPath("/gateway");
        assertThat(harness.run(wrongContext).getStatus()).isEqualTo(404);
        var contextResponse = new MockHttpServletResponse(); var contextReached = new AtomicBoolean();
        harness.customer().doFilter(wrongContext, contextResponse, (request, result) -> contextReached.set(true)); assertThat(contextReached).isFalse();
        assertThat(harness.calls).hasValue(admitted);
    }
    @Test void authenticatesCompleteBodyBeforeBinding() throws Exception {
        var harness = new Harness(); harness.result = new IvrInboundProviders.Denied<>(IvrInboundResolveException.Code.UNAUTHENTICATED);
        assertThat(harness.run(harness.request("POST", PATH, "not json")).getStatus()).isEqualTo(401);
        assertThat(harness.observed.get()).containsOnly((byte) 0);
        assertThat(harness.run(harness.request("POST", PATH, "x".repeat(8193))).getStatus()).isEqualTo(401);
        assertThat(harness.observed.get()).isNull(); assertThat(harness.calls).hasValue(0);
        var available = new Harness();
        assertThat(available.run(available.request("POST", PATH, "not-json")).getStatus()).isEqualTo(422);
        assertThat(available.observed.get()).containsOnly((byte) 0);
        assertThat(available.run(available.request("POST", PATH, "x".repeat(8193))).getStatus()).isEqualTo(422);
        assertThat(available.observed.get()).isNull(); assertThat(available.calls).hasValue(0);
        assertThat(available.run(available.request("POST", PATH, BODY + " ".repeat(8192 - BODY.length()))).getStatus()).isEqualTo(200);
        assertThat(available.observed.get()).hasSize(8192).containsOnly((byte) 0);
    }
    @Test void rejectsClosedSchemaViolationsAndTaskIdentity() throws Exception {
        var harness = new Harness();
        for (String extra : List.of("null", "\"\"", "\"task\"")) {
            assertThat(harness.run(harness.request("POST", PATH, BODY.replace("}", ",\"taskId\":" + extra + "}"))).getStatus()).isEqualTo(422);
        }
        for (String body : List.of("{}", BODY + "{}", BODY.replace("\"event\"", "null"), BODY.replace("\"callee\":", "\"callee\":\"duplicate\",\"callee\":")))
            assertThat(harness.run(harness.request("POST", PATH, body)).getStatus()).isEqualTo(422);
        assertThat(harness.calls).hasValue(0);
        var mapper = tools.jackson.databind.json.JsonMapper.builder().build();
        for (String field : List.of("eventId", "callee", "promptVersion", "confirmationKey", "confirmationContent")) {
            int maximum = field.equals("promptVersion") || field.equals("confirmationKey") ? 64 : 128;
            for (String invalid : List.of("null", "true", "1", "[]", "{}", "\"\\ud800\"", "\"" + "中".repeat(maximum + 1) + "\"")) {
                String malformed = BODY.replaceFirst("\"" + field + "\":\"[^\"]*\"", java.util.regex.Matcher.quoteReplacement("\"" + field + "\":" + invalid));
                assertThat(harness.run(harness.request("POST", PATH, malformed)).getStatus()).as(field + "/" + invalid).isEqualTo(field.equals("eventId") && invalid.startsWith("\"") ? 400 : 422);
            }
        }
        var invalidUtf8 = harness.request("POST", PATH, BODY); invalidUtf8.setContent(new byte[] {(byte) 0xc0, (byte) 0xaf});
        assertThat(harness.run(invalidUtf8).getStatus()).isEqualTo(422);
        for (String extra : List.of("fallback", "task", "taskID")) assertThat(harness.run(harness.request("POST", PATH, BODY.replace("}", ",\"" + extra + "\":null}"))).getStatus()).isEqualTo(422);
        assertThat(harness.calls).hasValue(0);
    }
    @Test void requiresSingleHeadersAndTrustedDirectWrapper() throws Exception {
        var harness = new Harness(); var request = harness.request("POST", PATH, BODY); request.addHeader("X-ONECALL-NONCE", "duplicate");
        assertThat(harness.run(request).getStatus()).isEqualTo(400);
        var controller = new IvrDirectAuthorizationController(harness.beans.getBeanProvider(IvrDirectAuthorizationService.class));
        request.setAttribute("invocation", new Object());
        assertThatThrownBy(() -> controller.authorizeIvrDirectOutbound(request)).isInstanceOfSatisfying(IvrInboundResolveException.class,
                failure -> assertThat(failure.code()).isEqualTo(IvrInboundResolveException.Code.UNAUTHENTICATED));
        for (String header : List.of("X-ONECALL-SIGNATURE", "X-ONECALL-TIMESTAMP", "X-ONECALL-NONCE")) {
            for (String mode : List.of("missing", "duplicate", "empty", "blank", "nul", "overlong")) {
                if (mode.equals("overlong") && header.endsWith("SIGNATURE")) continue;
                var malformed = harness.request("POST", PATH, BODY); malformed.removeHeader(header);
                if (!mode.equals("missing")) malformed.addHeader(header, mode.equals("empty") ? "" : mode.equals("blank") ? " " : mode.equals("nul") ? "\0" : mode.equals("overlong") ? "a".repeat(header.endsWith("NONCE") ? 129 : 65) : "one");
                if (mode.equals("duplicate")) malformed.addHeader(header, "two");
                assertThat(harness.run(malformed).getStatus()).as(header + "/" + mode).isEqualTo(400);
            }
        }
        for (String header : List.of("Authorization", "X-Workspace-Id", "X-Customer-Id")) {
            var forged = harness.request("POST", PATH, BODY); forged.addHeader(header, "Bearer forged"); forged.setAttribute("directInvocation", new Object());
            assertThatThrownBy(() -> controller.authorizeIvrDirectOutbound(new jakarta.servlet.http.HttpServletRequestWrapper(forged))).isInstanceOf(IvrInboundResolveException.class);
        }
        assertThat(harness.calls).hasValue(0);
    }
    @Test void mapsDirectSuccessAndEveryNormalNoDialOutcome() throws Exception {
        var harness = new Harness(); var response = harness.run(harness.request("POST", PATH, BODY));
        assertThat(response.getContentAsString()).contains("\"action\":null", "\"task\":null", "\"calleeNumber\":\"12345645\"");
        var now = Instant.now();
        for (var pair : Map.of("CONFIRMATION_NOT_ALLOWED", Action.REJECT, "ACTIVATION_REQUIRED", Action.REJECT,
                "CONSENT_REQUIRED", Action.REJECT, "NO_AVAILABLE_ENTITLEMENT", Action.GUIDE_PURCHASE, "CALL_IN_PROGRESS", Action.REJECT_CALL_IN_PROGRESS).entrySet()) {
            harness.decision = new Decision(UUID.randomUUID(), "call", "DIRECT_AUTHORIZATION", pair.getValue(), CallerState.ACTIVE, TaskMatch.NONE, pair.getKey(), 0, now, null, null, null, now, null);
            var refusal = harness.run(harness.request("POST", PATH, BODY)); assertThat(refusal.getStatus()).isEqualTo(200); assertThat(refusal.getContentAsString()).doesNotContain("authorization\"", "12345645");
        }
        for (String reason : List.of("CALLER_UNTRUSTED", "CALL_STATE_UNRESOLVED", "ACTIVATION_SUSPENDED", "ORGANIZATION_INACTIVE", "ACCOUNT_DISABLED", "DATA_INTEGRITY")) {
            harness.decision = new Decision(UUID.randomUUID(), "call", "DIRECT_AUTHORIZATION", reason.equals("ACTIVATION_SUSPENDED") ? Action.REJECT_SUSPENDED : Action.REJECT,
                    reason.equals("ACTIVATION_SUSPENDED") ? CallerState.SUSPENDED : reason.equals("CALLER_UNTRUSTED") ? CallerState.UNREGISTERED : CallerState.ACTIVE,
                    TaskMatch.NONE, reason, 0, now, null, null, null, now, null);
            var refusal = harness.run(harness.request("POST", PATH, BODY)); assertThat(refusal.getStatus()).isEqualTo(200);
            var wire = tools.jackson.databind.json.JsonMapper.builder().build().readTree(refusal.getContentAsString());
            assertThat(wire.size()).isEqualTo(14); assertThat(wire.get("reasonCode").asString()).isEqualTo(reason); assertThat(wire.get("task").isNull()).isTrue();
            assertThat(wire.has("authorization")).isFalse();
        }
    }
    @Test void mapsOnlyFrozenProblemsWithoutSecretLeakage() throws Exception {
        var harness = new Harness();
        for (var code : List.of(IvrInboundResolveException.Code.UNAUTHENTICATED, IvrInboundResolveException.Code.FORBIDDEN, IvrInboundResolveException.Code.RATE_LIMITED)) {
            harness.result = new IvrInboundProviders.Denied<>(code); var response = harness.run(harness.request("POST", PATH, BODY));
            assertThat(response.getStatus()).isEqualTo(code.status()); assertThat(response.getContentType()).startsWith("application/problem+json");
            assertThat(response.getHeader("Cache-Control")).contains("no-store"); assertThat(response.getContentAsString()).doesNotContain("12345645", "confirmed", "signature");
        }
        var available = new Harness();
        var traces = new HashSet<String>();
        for (var code : java.util.Arrays.stream(IvrInboundResolveException.Code.values()).filter(code -> code != IvrInboundResolveException.Code.CALL_UNKNOWN && code != IvrInboundResolveException.Code.EVENT_ID_CONFLICT).toList()) {
            available.failure = new IvrInboundResolveException(code);
            var response = available.run(available.request("POST", PATH, BODY));
            assertThat(response.getStatus()).isEqualTo(code.status());
            var problem = tools.jackson.databind.json.JsonMapper.builder().build().readTree(response.getContentAsString());
            assertThat(problem.get("code").asString()).isEqualTo(code.name());
            assertThat(problem.size()).isEqualTo(5); assertThat(traces.add(problem.get("traceId").asString())).isTrue();
            assertThat(response.getHeader("Set-Cookie")).isNull();
            assertThat(response.getHeader("X-Content-Type-Options")).isEqualTo("nosniff"); assertThat(response.getHeader("WWW-Authenticate")).isNull();
            assertThat(response.getContentAsString()).doesNotContain("12345645", "CALL_UNKNOWN", "EVENT_ID_CONFLICT");
        }
        harness.result = new IvrInboundProviders.Denied<>(IvrInboundResolveException.Code.IVR_ARGUMENT_INVALID);
        assertThat(harness.run(harness.request("POST", PATH, BODY)).getStatus()).isEqualTo(503);
    }
    @Test void shieldsDefaultAndConfiguredErrorDispatch() throws Exception {
        var harness = new Harness();
        for (String path : List.of("/error", "/custom-error")) {
            var request = harness.request("GET", path, ""); request.setDispatcherType(DispatcherType.ERROR); request.setAttribute(RequestDispatcher.ERROR_REQUEST_URI, PATH);
            var response = harness.run(request); assertThat(response.getStatus()).isEqualTo(500); assertThat(response.getContentAsString()).doesNotContain("12345645");
        }
        assertThat(harness.calls).hasValue(0);
        harness.failure = new IllegalStateException("private-wrapper", new ServletException(IvrInboundResolveException.unavailable()));
        var nested = harness.run(harness.request("POST", PATH, BODY));
        assertThat(nested.getStatus()).isEqualTo(503); assertThat(nested.getContentAsString()).doesNotContain("private-wrapper", "12345645");
    }
    @Test void keepsResolveActivationAndOtherAudiencesIsolated() throws Exception {
        var harness = new Harness(); harness.beans.destroySingleton("directVerifier");
        assertThat(harness.run(harness.request("POST", PATH, BODY)).getStatus()).isEqualTo(503);
        assertThat(harness.run(harness.request("POST", "/api/v1/ivr/inbound/resolve", "{}")).getStatus()).isEqualTo(503);
        assertThat(harness.run(harness.request("POST", "/api/v1/ivr/calls/call/activation-confirmations", "{}")).getStatus()).isEqualTo(503);
        assertThat(harness.calls).hasValue(0);
        for (String mode : List.of("missing-service", "duplicate-service", "duplicate-verifier", "throwing-verifier", "unavailable-verifier", "null-denial")) {
            var scenario = new Harness();
            switch (mode) {
                case "missing-service" -> scenario.beans.destroySingleton("directService");
                case "duplicate-service" -> scenario.beans.registerSingleton("otherService", (IvrDirectAuthorizationService) invocation -> scenario.decision);
                case "duplicate-verifier" -> scenario.beans.registerSingleton("otherVerifier", (IvrDirectAuthorizationProviders.TrustedDirectAuthorizationVerifier) (request, body) -> scenario.result);
                case "throwing-verifier" -> {
                    scenario.beans.destroySingleton("directVerifier");
                    scenario.beans.registerSingleton("throwingVerifier", (IvrDirectAuthorizationProviders.TrustedDirectAuthorizationVerifier) (request, body) -> { throw new IllegalStateException("private-verifier-detail"); });
                }
                case "unavailable-verifier" -> scenario.result = new IvrInboundProviders.Unavailable<>();
                case "null-denial" -> scenario.result = new IvrInboundProviders.Denied<>(null);
                default -> throw new AssertionError(mode);
            }
            var response = scenario.run(scenario.request("POST", PATH, BODY));
            assertThat(response.getStatus()).as(mode).isEqualTo(503);
            assertThat(response.getContentAsString()).doesNotContain("private-verifier-detail", "12345645");
            assertThat(scenario.calls).hasValue(0);
        }
    }
}
