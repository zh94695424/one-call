package com.onecall.archtests;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;
import static org.mockito.ArgumentMatchers.*;
import com.onecall.core.customer_iam.internal.application.*;
import com.onecall.core.customer_iam.internal.security.*;
import com.onecall.core.customer_iam.internal.web.*;
import com.onecall.core.ivr.customeroutboundtask.CustomerOutboundCallTaskService;
import com.onecall.core.ivr.customeroutboundtask.CustomerOutboundCallTaskService.*;
import java.net.URI;
import java.net.http.*;
import java.time.Instant;
import java.util.*;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.support.DefaultListableBeanFactory;
import org.springframework.boot.autoconfigure.EnableAutoConfiguration;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.context.annotation.*;
import org.springframework.mock.web.*;
import org.springframework.test.context.ActiveProfiles;

@SpringBootTest(classes = CustomerOutboundCallTasksWebTests.Application.class, webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles("web")
class CustomerOutboundCallTasksWebTests {
    private static final String PATH = "/api/v1/customer/outbound-call-tasks";
    private static final UUID ACCOUNT = new UUID(0, 1), BINDING = new UUID(0, 2);
    @LocalServerPort int port;
    @Autowired CustomerOutboundCallTaskService owner;
    @Configuration(proxyBeanMethods = false)
    @EnableAutoConfiguration
    @Import({CustomerWebConfiguration.class, CustomerOutboundCallTasksController.class, CustomerApiErrorController.class})
    static class Application {
        @Bean CustomerOutboundCallTaskService customerOutboundCallTaskService() { return mock(CustomerOutboundCallTaskService.class); }
        @Bean CustomerSessionVerifier customerSessionVerifier() { return verifier(); }
    }
    static CustomerSessionVerifier verifier() {
        return (bearer, audience) -> {
            if ("bad".equals(bearer.value())) throw new CustomerSessionVerificationException(CustomerSessionVerificationException.Code.UNAUTHENTICATED);
            if ("outage".equals(bearer.value())) throw new IllegalStateException("SECRET_CANARY");
            return new VerifiedCustomerSession(ACCOUNT, TrustedCustomerCaller.Channel.WEB, audience, new SelectedCustomerWorkspace(CustomerContext.WorkspaceType.PERSONAL, null));
        };
    }
    @BeforeEach void prepare() {
        reset(owner);
        Instant time = Instant.parse("2026-12-08T00:00:00Z");
        var task = new TaskView("legacy-task-id", "PENDING", "123***45", "234***56", "400***12", 30, time, time.plusSeconds(30), null);
        when(owner.create(any(), any())).thenReturn(new CreateResult(task, false)); when(owner.get(any(), any())).thenReturn(task);
    }
    @Test void exposesOnlyExactCreateAndExplicitGetRoutes() throws Exception {
        assertThat(request("POST", PATH, "ok", body(), "Idempotency-Key", "key").statusCode()).isEqualTo(201);
        assertThat(request("GET", PATH + "/legacy-task-id", "ok", "").statusCode()).isEqualTo(200);
        for (String segment : List.of("A", "a".repeat(64), "-", "_", "~", ".a", "a.", "...", "a..b", "Az09._~-", UUID.randomUUID().toString()))
            assertThat(direct("GET", PATH + "/" + segment, PATH + "/" + segment, "ok", null, null)).isEqualTo(204);
        for (String segment : invalidSegments()) for (String token : Arrays.asList(null, "bad", "ok", "outage"))
            assertThat(direct("GET", PATH + "/" + segment, PATH + "/" + segment, token, "x=1", null)).as(segment).isEqualTo(404);
        for (int character = 1; character < 128; character++) if (!String.valueOf((char) character).matches("[A-Za-z0-9._~-]")) {
            String path = PATH + "/a" + (char) character + "b";
            assertThat(direct("GET", path, path, "ok", null, null)).isEqualTo(404);
        }
        for (String method : List.of("POST", "PUT", "DELETE", "HEAD", "OPTIONS", "TRACE"))
            assertThat(direct(method, PATH + "/legacy-task-id", PATH + "/legacy-task-id", null, null, null)).isEqualTo(404);
        assertThat(direct("GET", PATH + "/legacy-task-id", PATH + "/%6cegacy-task-id", "ok", null, null)).isEqualTo(404);
        assertThat(direct("GET", PATH + "/safe", PATH + "/legacy/../safe", "ok", null, null)).isEqualTo(404);
        for (String suffix : List.of("/a%2Fb", "/a%3Bb", "/%2e", "/%2e%2e", "//safe", "/safe/extra", "/safe/", "/safe;x=1"))
            assertThat(request("GET", PATH + suffix, "bad", "").statusCode()).as(suffix).isEqualTo(404);
        assertThat(request("TRACE", PATH + "/safe", null, "").statusCode()).isEqualTo(500);
    }
    @Test void authenticatesBeforeBindingAndRejectsSpoofedAuthority() throws Exception {
        assertThat(request("POST", PATH, null, "bad").statusCode()).isEqualTo(401);
        assertThat(request("POST", PATH, "bad", "bad").statusCode()).isEqualTo(401);
        assertThat(request("POST", PATH, "outage", "bad").statusCode()).isEqualTo(503);
        assertThat(request("GET", PATH + "/safe?ownerAccountId=x", "bad", "").statusCode()).isEqualTo(401);
        assertThat(request("GET", PATH + "/safe?ownerAccountId=x", "ok", "").statusCode()).isEqualTo(422);
        assertThat(request("POST", PATH, "ok", body().replace("}", ",\"accountId\":\"spoof\"}"), "Idempotency-Key", "key").statusCode()).isEqualTo(422);
        verifyNoInteractions(owner);
        assertThat(request("POST", PATH, "ok", body(), "Idempotency-Key", "key").statusCode()).isEqualTo(201);
        verify(owner).create(any(), eq(new Caller(ACCOUNT, "WEB", "PERSONAL", null)));
    }
    @Test void enforcesClosedTaskDtosAndNonNullableOptionalMetadata() throws Exception {
        for (String json : List.of("", "null", "[]", "{}", body() + "{}", body().replace("}", ",\"callee\":\"123456\"}"),
                body().replace("}", ",\"clientReference\":null}"), body().replace("}", ",\"businessType\":null}"),
                body().replace("}", ",\"replacePending\":true}"), body().replace("}", ",\"clientReference\":\" \"}"),
                body().replace("}", ",\"businessType\":\"OTHER\"}"), body().replace("123456", "１２３４５６")))
            assertThat(request("POST", PATH, "ok", json, "Idempotency-Key", "key").statusCode()).as(json).isEqualTo(422);
        for (String reference : List.of("x", " x ", "𐐀".repeat(128)))
            assertThat(request("POST", PATH, "ok", body().replace("}", ",\"clientReference\":\"" + reference + "\"}"), "Idempotency-Key", "key").statusCode()).isEqualTo(201);
        assertThat(request("POST", PATH + "?x=1", "ok", body(), "Idempotency-Key", "key").statusCode()).isEqualTo(422);
    }
    @Test void acceptsOneToFiveHundredTwelveCharacterTaskKeysOnly() throws Exception {
        for (String key : List.of("k", "a".repeat(512))) assertThat(request("POST", PATH, "ok", body(), "Idempotency-Key", key).statusCode()).isEqualTo(201);
        for (String key : List.of("", " ", "a".repeat(513))) assertThat(request("POST", PATH, "ok", body(), "Idempotency-Key", key).statusCode()).isEqualTo(422);
        assertThat(request("POST", PATH, "ok", body(), "Idempotency-Key", "same", "Idempotency-Key", "same").statusCode()).isEqualTo(422);
        assertThat(request("POST", PATH, "ok", body()).statusCode()).isEqualTo(422);
        for (String key : List.of("x\0", "\ud800", "𐐀".repeat(513))) assertThat(direct("POST", PATH, PATH, "ok", null, key)).isEqualTo(422);
        assertThat(direct("POST", PATH, PATH, "ok", null, "𐐀".repeat(512))).isEqualTo(204);
    }
    private static List<String> invalidSegments() { return List.of("", "a".repeat(65), ".", "..", "legacy%task", "legacy%", "%ZZ", "%6cegacy-task-id", "legacy%20task", "legacy%2Ftask", "legacy%2ftask", "legacy%252Ftask", "legacy;task", "legacy%3Btask", "legacy%3btask", "safe;x=1", "safe;jsessionid=x", "legacy task", "legacy+task", "legacy%2Btask", "legacy\\task", "legacy%5Ctask", "legacy:task", "legacy@task", "legacy!task", "旧任务", "%E6%97%A7", "/safe", "safe/", "safe/extra", "legacy/../safe"); }
    private static String body() { return "{\"callerBindingId\":\"" + BINDING + "\",\"callee\":\"123456\"}"; }
    private HttpResponse<String> request(String method, String path, String token, String body, String... headers) throws Exception {
        var builder = HttpRequest.newBuilder(URI.create("http://localhost:" + port + path)).header("Content-Type", "application/json");
        if (token != null) builder.header("Authorization", "Bearer " + token);
        for (int index = 0; index < headers.length; index += 2) builder.header(headers[index], headers[index + 1]);
        try (var client = HttpClient.newHttpClient()) { return client.send(builder.method(method, HttpRequest.BodyPublishers.ofString(body)).build(), HttpResponse.BodyHandlers.ofString()); }
    }
    private static int direct(String method, String servlet, String uri, String token, String query, String key) throws Exception {
        var beans = new DefaultListableBeanFactory(); var verifier = mock(CustomerSessionVerifier.class);
        when(verifier.verify(any(), anyString())).thenAnswer(invocation -> verifier().verify(invocation.getArgument(0), invocation.getArgument(1)));
        beans.registerSingleton("verifier", verifier);
        var filter = new CustomerBoundaryFilter(new CustomerBearerAuthenticator(beans.getBeanProvider(CustomerSessionVerifier.class)), new CustomerProblemWriter());
        var request = new MockHttpServletRequest(method, uri); request.setServletPath(servlet); request.setQueryString(query);
        if (token != null) request.addHeader("Authorization", "Bearer " + token);
        if (key != null) request.addHeader("Idempotency-Key", key); request.addHeader("Content-Type", "application/json");
        var response = new MockHttpServletResponse();
        filter.doFilter(request, response, (incoming, outgoing) -> ((jakarta.servlet.http.HttpServletResponse) outgoing).setStatus(204));
        if (response.getStatus() == 404) { verifyNoInteractions(verifier); assertThat(response.getHeader("WWW-Authenticate")).isNull(); }
        assertThat(response.getHeader("Cache-Control")).isEqualTo("no-store"); return response.getStatus();
    }
    @Test void returnsReplacement201AndEquivalentFreshKey409() throws Exception {
        var created = request("POST", PATH, "ok", body().replace("123456", "654321"), "Idempotency-Key", "replacement");
        assertThat(created.statusCode()).isEqualTo(201); assertThat(created.headers().firstValue("Cache-Control")).contains("no-store");
        assertThat(created.body()).contains("legacy-task-id", "PENDING").doesNotContain("654321", "fingerprint", "ciphertext");
        when(owner.create(any(), any())).thenThrow(new com.onecall.core.ivr.customeroutboundtask.OutboundCallTaskException(com.onecall.core.ivr.customeroutboundtask.OutboundCallTaskException.Code.OUTBOUND_TASK_CONFLICT));
        var conflict = request("POST", PATH, "ok", body(), "Idempotency-Key", "equivalent-fresh");
        assertThat(conflict.statusCode()).isEqualTo(409); assertThat(conflict.body()).contains("OUTBOUND_TASK_CONFLICT").doesNotContain("legacy-task-id", "123456");
    }

}
