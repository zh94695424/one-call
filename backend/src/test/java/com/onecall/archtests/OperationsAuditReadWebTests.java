package com.onecall.archtests;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import static com.onecall.archtests.operations.OperationsAuditReadTestProviders.*;
import com.onecall.archtests.operations.OperationsAuditReadTestProviders;
import com.onecall.core.customer_iam.internal.security.*;
import com.onecall.core.customer_iam.internal.web.*;
import com.onecall.core.operations_iam.internal.security.*;
import com.onecall.core.operations_iam.internal.web.*;
import com.onecall.core.operations_iam.subjectread.OperationsSubjectReadService.Code;
import com.onecall.core.operations_iam.subjectread.OperationsSubjectReadService.Failure;
import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.support.DefaultListableBeanFactory;
import org.springframework.mock.web.*;
import tools.jackson.databind.json.JsonMapper;

class OperationsAuditReadWebTests {
    @Test void credentialDenialsUseOneServiceEventWithProblemTrace() throws Exception {
        var graph = new OperationsAuditReadTestProviders();
        for (String token : java.util.Arrays.asList(null, "unknown", "wrong")) {
            clearInvocations(graph.accessEvents);
            var request = get(BASE).servletPath(BASE);
            if (token != null) request.header("Authorization", "Bearer " + token);
            var response = graph.mvc.perform(request).andExpect(status().isUnauthorized()).andReturn().getResponse();
            var trace = java.util.UUID.fromString(JsonMapper.builder().build().readTree(response.getContentAsString()).get("traceId").asString());
            verify(graph.accessEvents).append(argThat(event -> event.traceId().equals(trace)
                    && event.actionCode().equals("AUDIT_READ_DENIED") && event.actorType().equals("SERVICE")
                    && event.actorId() == null && event.reasonCode().equals("UNAUTHENTICATED")));
            verifyNoMoreInteractions(graph.accessEvents); verifyNoInteractions(graph.facts, graph.dsl);
        }
    }
    @Test void missingOrFailingAppenderSuppressesCredential401() throws Exception {
        var graph = new OperationsAuditReadTestProviders();
        when(graph.accessEvents.append(any())).thenThrow(new IllegalStateException("PRIVATE"));
        graph.mvc.perform(get(BASE).servletPath(BASE)).andExpect(status().isServiceUnavailable());
        graph.beans.destroySingleton("accessEvents");
        graph.mvc.perform(get(BASE).servletPath(BASE)).andExpect(status().isServiceUnavailable());
        verifyNoInteractions(graph.facts, graph.dsl);
    }
    @Test void wrongRouteAndMethodNeverAppendCredentialEvents() throws Exception {
        var graph = new OperationsAuditReadTestProviders();
        graph.mvc.perform(get(BASE + "/wrong").servletPath(BASE + "/wrong")).andExpect(status().isNotFound());
        graph.mvc.perform(request(org.springframework.http.HttpMethod.POST, BASE).servletPath(BASE)).andExpect(status().isNotFound());
        verifyNoInteractions(graph.accessEvents, graph.facts, graph.dsl);
    }

    @Test void exactFrozenPageAndFactKeysPassThroughRealFilterChain() throws Exception {
        var graph = new OperationsAuditReadTestProviders();
        for (String role : List.of("ADMIN", "OPS")) {
            when(graph.employee.get("role", String.class)).thenReturn(role);
            var page = graph.mvc.perform(get(BASE).servletPath(BASE).header("Authorization", "Bearer valid"))
                    .andExpect(status().isOk()).andExpect(header().string("Cache-Control", "no-store")).andReturn().getResponse();
            var mapper = JsonMapper.builder().build();
            var json = mapper.readTree(page.getContentAsString());
            assertThat(json.propertyNames()).containsExactlyInAnyOrder("items", "nextCursor", "hasMore");
            var fact = json.get("items").get(0);
            assertThat(fact.propertyNames()).containsExactlyInAnyOrder("auditId", "occurredAt", "actorType", "actorId",
                    "actionCode", "objectType", "objectId", "reasonCode", "beforeSnapshot", "afterSnapshot", "traceId");
            assertThat(fact.get("beforeSnapshot").propertyNames()).containsExactlyInAnyOrder("status", "revision", "reasonCode");
        }
        when(graph.facts.fetchFacts(any(), anyInt())).thenReturn(List.of(row(new UUID(2, 2), TIME, null, null)));
        var nulls = graph.mvc.perform(get(BASE).servletPath(BASE).header("Authorization", "Bearer valid"))
                .andExpect(status().isOk()).andReturn().getResponse();
        var fact = JsonMapper.builder().build().readTree(nulls.getContentAsString()).get("items").get(0);
        assertThat(fact.get("actorId").isNull()).isTrue();
        assertThat(fact.get("objectId").isNull()).isTrue();
        assertThat(fact.get("reasonCode").isNull()).isTrue();
        assertThat(fact.get("beforeSnapshot").isNull()).isTrue();
        assertThat(fact.get("afterSnapshot").isNull()).isTrue();
        assertThat(fact.has("traceId")).isTrue();
    }
    @Test void rejectedRoutesAndMethodsNeverAuthenticateOrResolveAuditPorts() throws Exception {
        var graph = new OperationsAuditReadTestProviders();
        for (String path : List.of(BASE + "/", BASE + "//x", BASE + "/x/y", BASE + "/x;y", BASE + "/x%25", BASE + "/x/", BASE + "/00000000-0000-0000-0000-000000000001"))
            for (String method : List.of("GET", "POST", "HEAD", "OPTIONS", "TRACE", "PUT", "DELETE", "PATCH"))
                graph.mvc.perform(request(org.springframework.http.HttpMethod.valueOf(method), path).with(incoming -> { incoming.setServletPath(path); return incoming; }))
                        .andExpect(status().isNotFound());
        for (String method : List.of("POST", "HEAD", "OPTIONS", "TRACE", "PUT", "DELETE", "PATCH"))
            graph.mvc.perform(request(org.springframework.http.HttpMethod.valueOf(method), BASE).servletPath(BASE))
                    .andExpect(status().isNotFound());
        verifyNoInteractions(graph.facts, graph.dsl);
    }
    @Test void authenticationAuthorityAndValidationPrecedenceHaveExactMappings() throws Exception {
        var graph = new OperationsAuditReadTestProviders();
        for (String token : List.of("wrong", "unknown"))
            graph.mvc.perform(get(BASE).servletPath(BASE).header("Authorization", "Bearer " + token))
                    .andExpect(status().isUnauthorized()).andExpect(header().string("WWW-Authenticate", "Bearer"));
        graph.mvc.perform(get(BASE).servletPath(BASE)).andExpect(status().isUnauthorized());
        verifyNoInteractions(graph.facts);
        when(graph.employee.get("status", String.class)).thenReturn("DISABLED");
        graph.mvc.perform(get(BASE).servletPath(BASE).param("unknown", "!").header("Authorization", "Bearer valid")).andExpect(status().isForbidden());
        when(graph.employee.get("role", String.class)).thenReturn("INVALID");
        graph.mvc.perform(get(BASE).servletPath(BASE).header("Authorization", "Bearer valid")).andExpect(status().isServiceUnavailable());
        when(graph.employee.get("status", String.class)).thenReturn("ACTIVE");
        when(graph.employee.get("role", String.class)).thenReturn("ADMIN");
        graph.mvc.perform(get(BASE).servletPath(BASE).param("limit", "0").param("cursor", "!").header("Authorization", "Bearer valid"))
                .andExpect(status().isUnprocessableContent());
        graph.mvc.perform(get(BASE).servletPath(BASE).param("cursor", "!").header("Authorization", "Bearer valid")).andExpect(status().isBadRequest());
        graph.mvc.perform(get(BASE).servletPath(BASE).param("limit", "5", "6").header("Authorization", "Bearer valid"))
                .andExpect(status().isUnprocessableContent());
    }
    @Test void customerPassThroughPreservesIdentityAndSentinelsAndNeverVerifiesCustomer() throws Exception {
        var beans = new DefaultListableBeanFactory();
        var verifier = mock(CustomerSessionVerifier.class);
        beans.registerSingleton("customer", verifier);
        var filter = new CustomerBoundaryFilter(new CustomerBearerAuthenticator(beans.getBeanProvider(CustomerSessionVerifier.class)), new CustomerProblemWriter());
        for (String context : List.of("", "/test")) {
            var request = new MockHttpServletRequest("GET", context + BASE);
            request.setContextPath(context); request.setServletPath(BASE);
            var principal = new OperationsRequestPrincipal(new com.onecall.core.operations_iam.subjectlifecycle.OperationsSubjectLifecycleService.Caller(EMPLOYEE, EmployeeBearerAuthenticator.AUDIENCE));
            request.setUserPrincipal(principal); request.setAttribute("sentinel", "unchanged");
            var response = new MockHttpServletResponse(); response.setStatus(202); response.setHeader("X-Sentinel", "same");
            response.getWriter().write("sentinel");
            var calls = new AtomicInteger();
            filter.doFilter(request, response, (incoming, outgoing) -> {
                assertThat(incoming).isSameAs(request); assertThat(outgoing).isSameAs(response);
                assertThat(((jakarta.servlet.http.HttpServletRequest) incoming).getUserPrincipal()).isSameAs(principal);
                calls.incrementAndGet();
            });
            assertThat(calls.get()).isEqualTo(1); assertThat(response.getStatus()).isEqualTo(202);
            assertThat(response.getContentAsString()).isEqualTo("sentinel");
            assertThat(response.getHeaderNames()).containsExactly("X-Sentinel");
            assertThat(Collections.list(request.getAttributeNames())).containsExactly("sentinel");
        }
        verifyNoInteractions(verifier);
    }
    @Test void occurredAtSerializesAsIsoUtcStringAndDependencyResponsesAreSanitized() throws Exception {
        var graph = new OperationsAuditReadTestProviders();
        var page = graph.mvc.perform(get(BASE).servletPath(BASE).header("Authorization", "Bearer valid"))
                .andExpect(status().isOk()).andReturn().getResponse();
        var json = JsonMapper.builder().build().readTree(page.getContentAsString());
        var occurred = json.get("items").get(0).get("occurredAt");
        assertThat(occurred.isTextual()).isTrue();
        assertThat(occurred.asString()).isEqualTo("2026-11-30T00:00:00.123456Z").endsWith("Z");
        graph.mvc.perform(get(BASE).servletPath(BASE).header("Authorization", "Bearer valid").header("Idempotency-Key", "one", "two"))
                .andExpect(status().isOk());
        when(graph.facts.fetchFacts(any(), anyInt())).thenThrow(new org.jooq.exception.DataAccessException("PRIVATE SQLSTATE"));
        var response = graph.mvc.perform(get(BASE).servletPath(BASE).header("Authorization", "Bearer valid"))
                .andExpect(status().isServiceUnavailable()).andExpect(header().string("Pragma", "no-cache"))
                .andExpect(header().string("X-Content-Type-Options", "nosniff")).andReturn().getResponse();
        assertThat(response.getContentAsString()).doesNotContain("PRIVATE", "SQLSTATE", EMPLOYEE.toString()).contains("SERVICE_UNAVAILABLE");
        doThrow(new Failure(Code.RATE_LIMITED)).when(graph.facts).fetchFacts(any(), anyInt());
        graph.mvc.perform(get(BASE).servletPath(BASE).header("Authorization", "Bearer valid")).andExpect(status().isTooManyRequests());
    }
    @Test void errorDispatchPreservesExistingBehaviorAndNeverConcealsCanonicalGetFailures() throws Exception {
        var beans = new DefaultListableBeanFactory();
        var verifier = mock(EmployeeSessionVerifier.class);
        beans.registerSingleton("verifier", verifier);
        var problems = new OperationsProblemWriter();
        var filter = new OperationsBoundaryFilter(new EmployeeBearerAuthenticator(beans.getBeanProvider(EmployeeSessionVerifier.class)), problems, new org.springframework.beans.factory.support.DefaultListableBeanFactory().getBeanProvider(com.onecall.core.operations_iam.subjectread.OperationsAuditAccessEventPort.class));
        var mapper = JsonMapper.builder().build();
        for (String context : List.of("", "/mounted")) {
            for (Integer status : List.of(500, 503)) {
                var canonical = errorRequest(context, "GET", BASE, status);
                var canonicalResponse = new MockHttpServletResponse();
                var canonicalChained = new AtomicInteger();
                filter.doFilter(canonical, canonicalResponse, (incoming, outgoing) -> canonicalChained.incrementAndGet());
                assertThat(canonicalChained.get()).as("canonical GET failure chained").isEqualTo(1);
                assertThat(canonicalResponse.getStatus()).isNotEqualTo(404);
            }
            for (String uri : List.of(BASE, BASE + "/", BASE + "/x;y")) {
                var audit = errorRequest(context, "TRACE", uri, 405);
                var auditResponse = new MockHttpServletResponse();
                var auditChained = new AtomicInteger();
                filter.doFilter(audit, auditResponse, (incoming, outgoing) -> auditChained.incrementAndGet());
                assertThat(auditChained.get()).as("audit ERROR dispatch retains pre-existing chaining (R1) " + uri).isEqualTo(1);
            }
            var order = errorRequest(context, "TRACE", "/api/v1/operations/orders", 405);
            var orderResponse = new MockHttpServletResponse();
            var orderChained = new AtomicInteger();
            filter.doFilter(order, orderResponse, (incoming, outgoing) -> orderChained.incrementAndGet());
            assertThat(orderResponse.getStatus()).isEqualTo(404);
            assertThat(orderChained.get()).isZero();
            assertThat(mapper.readTree(orderResponse.getContentAsString()).get("code").asString()).isEqualTo("NOT_FOUND");
            var activations = errorRequest(context, "TRACE", "/api/v1/operations/activations", 405);
            var activationsResponse = new MockHttpServletResponse();
            filter.doFilter(activations, activationsResponse, (incoming, outgoing) -> { });
            assertThat(activationsResponse.getStatus()).isEqualTo(404);
        }
        verifyNoInteractions(verifier);
    }
    private static MockHttpServletRequest errorRequest(String context, Object method, String uri, Integer status) {
        var request = new MockHttpServletRequest(method instanceof String text ? text : "GET", context + uri);
        request.setContextPath(context);
        request.setDispatcherType(jakarta.servlet.DispatcherType.ERROR);
        if (method != null) request.setAttribute(jakarta.servlet.RequestDispatcher.ERROR_METHOD, method);
        request.setAttribute(jakarta.servlet.RequestDispatcher.ERROR_REQUEST_URI, context + uri);
        if (status != null) request.setAttribute(jakarta.servlet.RequestDispatcher.ERROR_STATUS_CODE, status);
        return request;
    }
}
