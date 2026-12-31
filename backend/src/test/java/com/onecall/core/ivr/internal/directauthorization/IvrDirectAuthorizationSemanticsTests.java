package com.onecall.core.ivr.internal.directauthorization;

import com.onecall.core.ivr.internal.inboundresolve.*;
import com.onecall.core.ivr.internal.web.IvrDirectAuthorizationJsonBinder;
import java.nio.charset.StandardCharsets;
import java.util.*;
import org.junit.jupiter.api.Test;
import static org.assertj.core.api.Assertions.*;

class IvrDirectAuthorizationSemanticsTests {
    private final UUID session = UUID.fromString("00000000-0000-0000-0000-000000000001");
    private IvrDirectAuthorizationService.Invocation invocation(String event, String callee, String key, String content, boolean accepted) {
        var line = new IvrInboundProviders.VerifiedFacts(IvrInboundProviders.CallerObservation.TRUSTED, "1234567890", "MOBILE",
                "18005550100", "node", "PRIMARY", UUID.fromString("00000000-0000-0000-0000-000000000002"), "call", "1", "prompt");
        return new IvrDirectAuthorizationService.Invocation("call", new IvrDirectAuthorizationService.Command(event, callee, "prompt", key, content),
                new IvrDirectAuthorizationProviders.VerifiedDirectAuthorization(line, session, IvrDirectAuthorizationSemantics.normalizeCallee(callee), key, content, accepted), UUID.randomUUID());
    }
    private String fingerprint(IvrDirectAuthorizationService.Invocation invocation) {
        return IvrDirectAuthorizationSemantics.fingerprint(invocation, "a".repeat(64), "b".repeat(64), "c".repeat(64));
    }
    private byte[] body(String event) {
        return ("{\"eventId\":" + event + ",\"callee\":\"1234567890\",\"promptVersion\":\"prompt\",\"confirmationKey\":\"yes\",\"confirmationContent\":\"accepted\"}").getBytes(StandardCharsets.UTF_8);
    }
    @Test void admitsOnlyCanonicalDirectAuthorizationRoutes() {
        String prefix = "/api/v1/ivr/calls/", suffix = "/outbound-authorizations";
        assertThat(IvrDirectAuthorizationSemantics.route("", prefix + "call" + suffix, prefix + "call" + suffix)).isEqualTo("call");
        assertThat(IvrDirectAuthorizationSemantics.route("/tenant", "/tenant" + prefix + "%E4%B8%AD" + suffix, prefix + "中" + suffix)).isEqualTo("中");
        for (String segment : List.of("%2f", "%2F", "%252F", ".", "..", "a;b", "a/b", "%00", "%41", "%FF", "a\\b"))
            assertThat(IvrDirectAuthorizationSemantics.route("", prefix + segment + suffix, prefix + segment + suffix)).as(segment).isNull();
        assertThat(IvrDirectAuthorizationSemantics.route("", prefix + "call" + suffix + "/", prefix + "call" + suffix + "/")).isNull();
        assertThat(IvrDirectAuthorizationSemantics.route("", prefix + "a".repeat(128) + suffix, prefix + "a".repeat(128) + suffix)).hasSize(128);
        assertThat(IvrDirectAuthorizationSemantics.route("", prefix + "a".repeat(129) + suffix, prefix + "a".repeat(129) + suffix)).isNull();
        for (String method : List.of("GET", "PUT", "PATCH", "DELETE", "HEAD", "OPTIONS", "POST")) {
            var beans = new org.springframework.beans.factory.support.DefaultListableBeanFactory();
            var filter = new com.onecall.core.ivr.internal.web.IvrBoundaryFilter(beans.getBeanProvider(IvrInboundProviders.TrustedIngressVerifier.class),
                    beans.getBeanProvider(com.onecall.core.ivr.internal.activationconfirm.IvrActivationConfirmProviders.TrustedConfirmationVerifier.class),
                    beans.getBeanProvider(IvrDirectAuthorizationProviders.TrustedDirectAuthorizationVerifier.class), beans.getBeanProvider(com.onecall.core.ivr.internal.callevent.IvrCallEventProviders.TrustedEventVerifier.class), new com.onecall.core.ivr.internal.web.IvrProblemWriter(), "/error");
            var request = new org.springframework.mock.web.MockHttpServletRequest(method, prefix + "call" + suffix); request.setServletPath(request.getRequestURI());
            if (method.equals("POST")) request.setQueryString("");
            var response = new org.springframework.mock.web.MockHttpServletResponse();
            assertThatCode(() -> filter.doFilter(request, response, (incoming, outgoing) -> { throw new AssertionError("concealed route reached controller"); })).doesNotThrowAnyException();
            assertThat(response.getStatus()).isEqualTo(404);
        }
    }
    @Test void enforcesClosedDirectRequestAndExactBounds() {
        var binder = new IvrDirectAuthorizationJsonBinder();
        assertThat(binder.bind(body("\"event\"")).eventId()).isEqualTo("event");
        String bounded = "{\"eventId\":\"" + "中".repeat(128) + "\",\"callee\":\"" + "1".repeat(128)
                + "\",\"promptVersion\":\"" + "中".repeat(64) + "\",\"confirmationKey\":\"" + "中".repeat(64)
                + "\",\"confirmationContent\":\"" + "中".repeat(128) + "\"}";
        assertThat(binder.bind(bounded.getBytes(StandardCharsets.UTF_8)).eventId()).isEqualTo("中".repeat(128));

        String valid = new String(body("\"event\""), StandardCharsets.UTF_8);
        for (String invalid : List.of(valid + "{}", valid.replace("\"callee\":", "\"extra\":null,\"callee\":"), valid.replace("\"callee\":", "\"taskId\":null,\"callee\":"),
                valid.replace("\"callee\":\"1234567890\"", "\"callee\":3"), valid.replace("\"eventId\":", "\"eventId\":\"duplicate\",\"eventId\":"),
                valid.replace("\"prompt\"", "\"" + "p".repeat(65) + "\""), valid.replace("accepted", "\\ud800")))
            assertThatThrownBy(() -> binder.bind(invalid.getBytes(StandardCharsets.UTF_8))).isInstanceOf(IvrInboundResolveException.class);
        assertThatThrownBy(() -> binder.bind(new byte[8193])).isInstanceOf(IvrInboundResolveException.class);
        assertThatThrownBy(() -> binder.bind(new byte[] {(byte) 0xc0, (byte) 0xaf})).isInstanceOf(IvrInboundResolveException.class);
        var mapper = tools.jackson.databind.json.JsonMapper.builder().build();
        for (String field : List.of("eventId", "callee", "promptVersion", "confirmationKey", "confirmationContent")) {
            int limit = field.equals("promptVersion") || field.equals("confirmationKey") ? 64 : 128;
            for (String replacement : List.of("null", "3", "true", "[]", "{}", "\"\"", "\" \"", "\"\\u0000\"", "\"" + "中".repeat(limit + 1) + "\"")) {
                var node = mapper.readTree(valid); ((tools.jackson.databind.node.ObjectNode) node).set(field, mapper.readTree(replacement));
                assertThatThrownBy(() -> binder.bind(mapper.writeValueAsBytes(node))).as(field + "/" + replacement).isInstanceOf(IvrInboundResolveException.class);
            }
            var missing = mapper.readTree(valid); ((tools.jackson.databind.node.ObjectNode) missing).remove(field);
            assertThatThrownBy(() -> binder.bind(mapper.writeValueAsBytes(missing))).as("missing " + field).isInstanceOf(IvrInboundResolveException.class);
            String duplicate = valid.replace("\"" + field + "\":", "\"" + field + "\":\"duplicate\",\"" + field + "\":");
            assertThatThrownBy(() -> binder.bind(duplicate.getBytes(StandardCharsets.UTF_8))).as("duplicate " + field).isInstanceOf(IvrInboundResolveException.class);
        }
        byte[] exact = (valid + " ".repeat(8192 - valid.length())).getBytes(StandardCharsets.UTF_8);
        assertThat(binder.bind(exact).eventId()).isEqualTo("event");
    }
    @Test void validatesEventIdentityBeforeAnyReadOrEffect() {
        var binder = new IvrDirectAuthorizationJsonBinder();
        for (String event : List.of("\"\"", "\" \"", "\"\\u0000\"", "\"" + "a".repeat(129) + "\"")) {
            assertThatThrownBy(() -> binder.bind(body(event))).isInstanceOfSatisfying(IvrInboundResolveException.class,
                    failure -> assertThat(failure.code()).isEqualTo(IvrInboundResolveException.Code.IVR_ARGUMENT_INVALID));
        }
        for (String event : List.of("null", "1", "{}"))
            assertThatThrownBy(() -> binder.bind(body(event))).isInstanceOfSatisfying(IvrInboundResolveException.class,
                    failure -> assertThat(failure.code()).isEqualTo(IvrInboundResolveException.Code.VALIDATION_FAILED));
        var write = org.mockito.Mockito.mock(org.springframework.transaction.support.TransactionTemplate.class);
        var repository = org.mockito.Mockito.mock(IvrDirectAuthorizationRepository.class);
        var numbers = org.mockito.Mockito.mock(IvrInboundProviders.NumberIndex.class);
        var cipher = org.mockito.Mockito.mock(IvrInboundProviders.DecisionCipher.class);
        var usage = org.mockito.Mockito.mock(com.onecall.core.entitlement_metering.ivrreservation.IvrCallUsageReservation.class);
        var service = new DefaultIvrDirectAuthorizationService(write, write, null, null, repository, null, usage, numbers, null, new IvrInboundDecisionCodec(cipher));
        for (String event : List.of("", " ", "\0", "a".repeat(129)))
            assertThatThrownBy(() -> service.authorizeIvrDirectOutbound(invocation(event, "1234567890", "yes", "accepted", true)))
                    .isInstanceOfSatisfying(IvrInboundResolveException.class, failure -> assertThat(failure.code()).isEqualTo(IvrInboundResolveException.Code.IVR_ARGUMENT_INVALID));
        org.mockito.Mockito.verifyNoInteractions(write, repository, numbers, cipher, usage);
    }
    @Test void normalizesCalleeUsingExistingBusinessNumberRules() {
        assertThat(IvrDirectAuthorizationSemantics.normalizeCallee("1234567890")).isEqualTo("1234567890");
        for (String invalid : List.of("", "not-a-number", "123/456", "1".repeat(129)))
            assertThatThrownBy(() -> IvrDirectAuthorizationSemantics.normalizeCallee(invalid)).isInstanceOfSatisfying(IvrInboundResolveException.class,
                    failure -> assertThat(failure.code()).isEqualTo(IvrInboundResolveException.Code.IVR_ARGUMENT_INVALID));
        assertThat(IvrDirectAuthorizationSemantics.normalizeCallee(" +1 (234) 567-890 ")).isEqualTo("+1234567890");
        assertThat(IvrDirectAuthorizationSemantics.normalizeCallee("1".repeat(15))).hasSize(15).hasSizeLessThanOrEqualTo(64);
        assertThatThrownBy(() -> IvrDirectAuthorizationSemantics.normalizeCallee("1".repeat(16))).isInstanceOf(IvrInboundResolveException.class);
        assertThatThrownBy(() -> IvrDirectAuthorizationSemantics.normalizeCallee("1".repeat(65))).isInstanceOf(IvrInboundResolveException.class);
        var indexed = new ArrayList<String>(); var write = org.mockito.Mockito.mock(org.springframework.transaction.support.TransactionTemplate.class);
        org.mockito.Mockito.when(write.execute(org.mockito.ArgumentMatchers.any())).thenThrow(IvrInboundResolveException.unavailable());
        var service = new DefaultIvrDirectAuthorizationService(write, write, null, null, null, null, null,
                canonical -> { indexed.add(canonical); return new IvrInboundProviders.Available<>("a".repeat(64)); }, null, null);
        var original = invocation("event", "1234567890", "yes", "accepted", true);
        var formatted = new IvrDirectAuthorizationService.Invocation(original.callId(), new IvrDirectAuthorizationService.Command("event", "123 456-7890", "prompt", "yes", "accepted"), original.confirmation(), original.traceId());
        assertThatThrownBy(() -> service.authorizeIvrDirectOutbound(formatted)).isInstanceOf(IvrInboundResolveException.class);
        assertThat(indexed).containsExactly(original.confirmation().line().canonicalCaller(), original.confirmation().line().canonicalAccessNumber(), "1234567890").doesNotContain("123 456-7890");
    }
    @Test void fingerprintUsesExactlyFrozenTenSemanticFields() throws Exception {
        String golden = "{\"accessNumberHmac\":\"" + "b".repeat(64) + "\",\"callId\":\"call\",\"callerNumberHmac\":\"" + "a".repeat(64)
                + "\",\"confirmationContent\":\"accepted\",\"confirmationKey\":\"yes\",\"enteredCalleeHmac\":\"" + "c".repeat(64)
                + "\",\"promptVersion\":\"prompt\",\"protocolVersion\":\"1\",\"purpose\":\"DIRECT_AUTHORIZATION\",\"sessionId\":\"" + session + "\"}";
        assertThat(fingerprint(invocation("event", "1234567890", "yes", "accepted", true)))
                .isEqualTo(HexFormat.of().formatHex(java.security.MessageDigest.getInstance("SHA-256").digest(golden.getBytes(StandardCharsets.UTF_8))));
    }
    @Test void newEventReplaysButChangedSemanticFieldsConflict() {
        String original = fingerprint(invocation("event", "1234567890", "yes", "accepted", true));
        assertThat(fingerprint(invocation("another", "1234567890", "yes", "accepted", false))).isEqualTo(original);
        assertThat(fingerprint(invocation("event", "1234567890", "no", "accepted", true))).isNotEqualTo(original);
        assertThat(fingerprint(invocation("event", "1234567890", "yes", "changed", true))).isNotEqualTo(original);
        var request = invocation("event", "1234567890", "yes", "accepted", true);
        var line = request.confirmation().line();
        for (String field : List.of("protocol", "call", "session", "prompt", "callerHmac", "accessHmac", "calleeHmac")) {
            var changedLine = new IvrInboundProviders.VerifiedFacts(line.observation(), line.canonicalCaller(), line.numberType(), line.canonicalAccessNumber(),
                    line.nodeId(), line.entryMode(), line.serviceId(), line.callId(), field.equals("protocol") ? "2" : line.protocolVersion(), line.promptVersion());
            var changed = new IvrDirectAuthorizationService.Invocation(field.equals("call") ? "another" : request.callId(),
                    new IvrDirectAuthorizationService.Command("another-event", request.command().callee(), field.equals("prompt") ? "other" : request.command().promptVersion(), "yes", "accepted"),
                    new IvrDirectAuthorizationProviders.VerifiedDirectAuthorization(changedLine, field.equals("session") ? UUID.randomUUID() : session, "1234567890", "yes", "accepted", true), UUID.randomUUID());
            assertThat(IvrDirectAuthorizationSemantics.fingerprint(changed, field.equals("callerHmac") ? "d".repeat(64) : "a".repeat(64),
                    field.equals("accessHmac") ? "d".repeat(64) : "b".repeat(64), field.equals("calleeHmac") ? "d".repeat(64) : "c".repeat(64))).as(field).isNotEqualTo(original);
        }
        assertThat(fingerprint(new IvrDirectAuthorizationService.Invocation(request.callId(), request.command(), request.confirmation(), UUID.randomUUID()))).isEqualTo(original);
    }
    @Test void accessMaskCollisionNeverBecomesReplayIdentity() {
        var request = invocation("event", "1234567890", "yes", "accepted", true);
        assertThat(IvrDirectAuthorizationSemantics.fingerprint(request, "a".repeat(64), "d".repeat(64), "c".repeat(64))).isNotEqualTo(fingerprint(request));
        assertThat(IvrInboundResolveSemantics.mask("18005550100")).isEqualTo(IvrInboundResolveSemantics.mask("18099990100"));
        for (String malformed : List.of("", "A".repeat(64), "g".repeat(64), "a".repeat(63), "a".repeat(65))) {
            var write = org.mockito.Mockito.mock(org.springframework.transaction.support.TransactionTemplate.class);
            var service = new DefaultIvrDirectAuthorizationService(write, write, null, null, null, null, null,
                    canonical -> new IvrInboundProviders.Available<>(malformed), null, null);
            assertThatThrownBy(() -> service.authorizeIvrDirectOutbound(request)).isInstanceOfSatisfying(IvrInboundResolveException.class,
                    failure -> assertThat(failure.code()).isEqualTo(IvrInboundResolveException.Code.SERVICE_UNAVAILABLE));
            org.mockito.Mockito.verifyNoInteractions(write);
        }
        var write = org.mockito.Mockito.mock(org.springframework.transaction.support.TransactionTemplate.class);
        var unavailable = new DefaultIvrDirectAuthorizationService(write, write, null, null, null, null, null,
                canonical -> new IvrInboundProviders.Unavailable<>(), null, null);
        assertThatThrownBy(() -> unavailable.authorizeIvrDirectOutbound(request)).isInstanceOf(IvrInboundResolveException.class);
        org.mockito.Mockito.verifyNoInteractions(write);
    }
    @Test void confirmationEvidenceIsAuthenticatedWithoutInventedKeyPolicy() {
        IvrDirectAuthorizationSemantics.validate(invocation("event", "1234567890", "yes", "accepted", true));
        IvrDirectAuthorizationSemantics.validate(invocation("event", "1234567890", "not-one", "declined", false));
        var request = invocation("event", "1234567890", "yes", "accepted", true);
        var changed = new IvrDirectAuthorizationService.Invocation(request.callId(), request.command(),
                new IvrDirectAuthorizationProviders.VerifiedDirectAuthorization(request.confirmation().line(), session, "1234567891", "yes", "accepted", true), request.traceId());
        assertThatThrownBy(() -> IvrDirectAuthorizationSemantics.validate(changed)).isInstanceOf(IvrInboundResolveException.class);
        assertThat(request.toString()).doesNotContain("1234567890", "accepted");
        for (String field : List.of("key", "content", "prompt")) {
            var command = request.command(); var line = request.confirmation().line();
            var mismatched = new IvrDirectAuthorizationService.Invocation(request.callId(),
                    new IvrDirectAuthorizationService.Command(command.eventId(), command.callee(), field.equals("prompt") ? "different" : command.promptVersion(), command.confirmationKey(), command.confirmationContent()),
                    new IvrDirectAuthorizationProviders.VerifiedDirectAuthorization(line, session, "1234567890", field.equals("key") ? "different" : "yes", field.equals("content") ? "different" : "accepted", true), request.traceId());
            assertThatThrownBy(() -> IvrDirectAuthorizationSemantics.validate(mismatched)).as(field).isInstanceOf(IvrInboundResolveException.class);
        }
    }
}
