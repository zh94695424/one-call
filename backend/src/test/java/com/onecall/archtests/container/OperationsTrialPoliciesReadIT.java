package com.onecall.archtests.container;

import static org.assertj.core.api.Assertions.*;
import static com.onecall.archtests.container.OperationsTrialPolicyReadFixture.BASE;
import static com.onecall.archtests.container.CustomerBusinessNumbersFixture.execute;
import static com.onecall.archtests.container.OperationsIvrSessionReadFixture.problem;
import com.onecall.core.operations_iam.subjectread.OperationsTrialPolicyReadService.*;
import com.onecall.core.operations_iam.subjectlifecycle.OperationsSubjectLifecycleService.Caller;
import com.onecall.core.operations_iam.internal.security.EmployeeBearerAuthenticator;
import java.util.*;
import org.jooq.impl.DefaultExecuteListener;
import org.junit.jupiter.api.*;
import tools.jackson.databind.JsonNode;

class OperationsTrialPoliciesReadIT {
    static final OperationsTrialPolicyReadFixture fixture = new OperationsTrialPolicyReadFixture();
    @BeforeAll static void start() throws Exception { fixture.start(); }
    @AfterAll static void stop() { fixture.close(); }
    @BeforeEach void reset() throws Exception { fixture.reset(); }
    @AfterEach void clean() throws Exception { fixture.dsl.configuration().set(new org.jooq.ExecuteListenerProvider[0]); fixture.clean(); }

    private JsonNode success(String path, String token) throws Exception {
        String before = fixture.inventory();
        var response = fixture.request("GET", path, token);
        assertThat(response.statusCode()).as(response.body()).isEqualTo(200);
        assertThat(response.headers().firstValue("Cache-Control")).contains("no-store");
        assertThat(fixture.inventory()).isEqualTo(before);
        return fixture.mapper.readTree(response.body());
    }
    @Test void bothEmployeeRolesReadExactProjectionAndCurrentAuthority() throws Exception {
        fixture.seedProjectionClasses();
        for (String token : List.of("admin", "ops")) {
            var json = success(BASE, token);
            assertThat(json.propertyNames()).containsExactlyInAnyOrder("items", "nextCursor", "hasMore");
            assertThat(json.get("hasMore").asBoolean()).isFalse();
            assertThat(json.get("nextCursor").isNull()).isTrue();
            var items = json.get("items");
            assertThat(items.size()).isEqualTo(4);
            var versions = new ArrayList<Integer>();
            for (var item : items) {
                assertThat(item.propertyNames()).containsExactlyInAnyOrder("policyVersionId", "campaignKey", "versionNo",
                        "grantedSeconds", "validDays", "enabled", "publishedAt", "revision");
                assertThat(item.get("campaignKey").asString()).isEqualTo("FIRST-TRIAL");
                versions.add(item.get("versionNo").asInt());
            }
            assertThat(versions).containsExactly(4, 3, 2, 1);
            assertThat(items.get(0).get("enabled").asBoolean()).isTrue();
            assertThat(items.get(0).get("publishedAt").isNull()).isTrue();
            assertThat(items.get(1).get("enabled").asBoolean()).isFalse();
            assertThat(items.get(1).get("publishedAt").isTextual()).isTrue();
            assertThat(items.get(1).get("publishedAt").asString()).endsWith("Z");
            assertThat(items.get(2).get("enabled").asBoolean()).isTrue();
            assertThat(items.get(2).get("publishedAt").isTextual()).isTrue();
            assertThat(items.get(3).get("enabled").asBoolean()).isFalse();
            assertThat(items.get(3).get("publishedAt").isNull()).isTrue();
        }
        problem(fixture.request("GET", BASE, "disabled"), 403, "FORBIDDEN");
        problem(fixture.request("GET", BASE, "missing"), 401, "UNAUTHENTICATED");
        problem(fixture.request("GET", BASE, "wrong"), 401, "UNAUTHENTICATED");
        problem(fixture.request("GET", BASE, null), 401, "UNAUTHENTICATED");
    }
    @Test void tailMatrixAndProjectionClassesAreExactOnPostgres16() throws Exception {
        var empty = success(BASE + "?limit=3", "admin");
        assertThat(empty.get("items").size()).isZero();
        assertThat(empty.get("nextCursor").isNull()).isTrue();
        assertThat(empty.get("hasMore").asBoolean()).isFalse();
        fixture.policy(1, false, null);
        fixture.policy(2, false, null);
        fixture.policy(3, false, null);
        var below = success(BASE + "?limit=5", "admin");
        assertThat(below.get("items").size()).isEqualTo(3);
        assertThat(below.get("nextCursor").isNull()).isTrue();
        assertThat(below.get("hasMore").asBoolean()).isFalse();
        var equal = success(BASE + "?limit=3", "admin");
        assertThat(equal.get("items").size()).isEqualTo(3);
        assertThat(equal.get("nextCursor").isNull()).isTrue();
        assertThat(equal.get("hasMore").asBoolean()).isFalse();
        fixture.policy(4, false, null);
        var above = success(BASE + "?limit=3", "admin");
        assertThat(above.get("items").size()).isEqualTo(3);
        assertThat(above.get("hasMore").asBoolean()).isTrue();
        assertThat(above.get("nextCursor").isTextual()).isTrue();
        var tail = success(BASE + "?limit=3&cursor=" + above.get("nextCursor").asString(), "admin");
        assertThat(tail.get("items").size()).isEqualTo(1);
        assertThat(tail.get("nextCursor").isNull()).isTrue();
        assertThat(tail.get("hasMore").asBoolean()).isFalse();
        assertThat(tail.get("items").get(0).get("versionNo").asInt()).isEqualTo(1);
    }
    @Test void cursorPagingRemainsStableAcrossLimitAndEmployeeChanges() throws Exception {
        fixture.bulk(25);
        var seen = new ArrayList<Integer>();
        String cursor = null;
        int limit = 7;
        String token = "admin";
        do {
            String path = BASE + "?limit=" + limit + (cursor == null ? "" : "&cursor=" + cursor);
            var json = success(path, token);
            for (var item : json.get("items")) seen.add(item.get("versionNo").asInt());
            cursor = json.get("nextCursor").isNull() ? null : json.get("nextCursor").asString();
            assertThat(json.get("hasMore").asBoolean()).isEqualTo(cursor != null);
            limit = limit == 7 ? 10 : 7;
            token = token.equals("admin") ? "ops" : "admin";
        } while (cursor != null);
        assertThat(seen).hasSize(25).doesNotHaveDuplicates();
        var expected = new ArrayList<Integer>();
        for (int version = 25; version >= 1; version--) expected.add(version);
        assertThat(seen).containsExactlyElementsOf(expected);
        var first = success(BASE + "?limit=5", "admin");
        String valid = first.get("nextCursor").asString();
        byte[] bytes = Base64.getUrlDecoder().decode(valid);
        bytes[bytes.length - 1] ^= 1;
        String tampered = Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
        problem(fixture.request("GET", BASE + "?cursor=" + tampered, "admin"), 400, "CURSOR_INVALID");
        problem(fixture.request("GET", BASE + "?cursor=offset=10", "admin"), 400, "CURSOR_INVALID");
        problem(fixture.request("GET", BASE + "?cursor=12345", "admin"), 400, "CURSOR_INVALID");
        var orderProperties = com.onecall.archtests.operations.OperationsTrialPolicyReadTestProviders.properties();
        var orderCodec = new com.onecall.core.operations_iam.internal.orderread.OperationsOrderCursorCodec(orderProperties);
        var orderRequest = com.onecall.core.operations_iam.internal.orderread.OperationsOrderReadRequest.parse(
                new com.onecall.core.operations_iam.subjectread.OperationsOrderReadService.RawListRequest(Map.of(), List.of()));
        String crossEndpoint = orderCodec.encode(new com.onecall.core.operations_iam.subjectread.OperationsOrderReadPorts.Anchor(
                fixture.time, new UUID(1, 1)), orderRequest);
        problem(fixture.request("GET", BASE + "?cursor=" + crossEndpoint, "admin"), 400, "CURSOR_INVALID");
    }
    @Test void authorityValidationAndDependencyFailuresAreSanitizedAndWriteNothing() throws Exception {
        fixture.seedProjectionClasses();
        String before = fixture.inventory();
        problem(fixture.request("GET", BASE + "?role=ADMIN", "admin"), 422, "VALIDATION_FAILED");
        problem(fixture.request("GET", BASE + "?employeeId=" + fixture.employee, "admin"), 422, "VALIDATION_FAILED");
        problem(fixture.request("GET", BASE + "?limit=0", "admin"), 422, "VALIDATION_FAILED");
        problem(fixture.request("GET", BASE + "?limit=5&limit=6", "admin"), 422, "VALIDATION_FAILED");
        assertThat(fixture.inventory()).isEqualTo(before);
        fixture.dsl.configuration().set(new DefaultExecuteListener() {
            @Override public void executeStart(org.jooq.ExecuteContext context) {
                if (context.sql().contains("FROM entitlement_metering.trial_policy_version"))
                    throw new org.jooq.exception.DataAccessException("PRIVATE SQLSTATE");
            }
        });
        var response = fixture.request("GET", BASE, "admin");
        assertThat(response.statusCode()).isEqualTo(503);
        assertThat(response.body()).doesNotContain("PRIVATE", "SQLSTATE").contains("SERVICE_UNAVAILABLE");
        assertThat(fixture.inventory()).isEqualTo(before);
    }
    @Test void rejectedRoutesAndMethodsReturnGeneric404WithoutBusinessPorts() throws Exception {
        fixture.witness.drain();
        var business = new java.util.concurrent.atomic.AtomicInteger();
        fixture.dsl.configuration().set(new DefaultExecuteListener() {
            @Override public void executeStart(org.jooq.ExecuteContext context) { business.incrementAndGet(); }
        });
        for (String path : List.of(BASE, BASE + "/", BASE + "//x", BASE + "/x;y", BASE + "/%2fx", BASE + "/first/second"))
            for (String method : path.equals(BASE) ? List.of("PUT", "PATCH", "DELETE") : List.of("POST", "PUT", "PATCH", "DELETE")) {
                var response = fixture.request(method, path, null);
                assertThat(response.statusCode()).as(method + " " + path).isEqualTo(404);
                assertThat(response.headers().firstValue("Content-Type").orElse("")).startsWith("application/problem+json");
                problem(response, 404, "NOT_FOUND");
                assertThat(fixture.witness.drain()).as("REQUEST-dispatch rejection never ERROR-dispatches " + method + " " + path).isEmpty();
            }
        for (String path : List.of(BASE + "/", BASE + "//x", BASE + "/x;y", BASE + "/%2fx", BASE + "/first/second"))
            for (String token : java.util.Arrays.asList("admin", "wrong", null)) {
                var response = fixture.request("GET", path, token);
                assertThat(response.statusCode()).as("alias GET rejected before auth " + path).isEqualTo(404);
                assertThat(fixture.witness.drain()).isEmpty();
            }
        var response = fixture.request("POST", BASE, null);
        problem(response, 401, "UNAUTHENTICATED");
        assertThat(response.headers().firstValue("WWW-Authenticate")).contains("Bearer");
        assertThat(fixture.witness.drain()).as("unauthenticated canonical POST never ERROR-dispatches").isEmpty();
        assertThat(business.get()).as("zero business/employee SQL on rejected routes and unauthenticated canonical POST").isZero();
    }
    @Test void explainsActualPreparedQueryWithTrialScopedReadOnlyTransaction() throws Exception {
        fixture.bulk(200);
        record Query(String sql, List<Object> parameters) { }
        var queries = new ArrayList<Query>();
        fixture.dsl.configuration().set(new DefaultExecuteListener() {
            @Override public void executeStart(org.jooq.ExecuteContext context) {
                if (context.sql().contains("FROM entitlement_metering.trial_policy_version"))
                    queries.add(new Query(context.sql(), new ArrayList<>(context.query().getBindValues())));
            }
        });
        var caller = new Caller(fixture.employee, EmployeeBearerAuthenticator.AUDIENCE);
        var page = fixture.service.list(caller, new RawListRequest(Map.of("limit", List.of("100")), List.of()));
        assertThat(page.items()).hasSize(100);
        fixture.service.list(caller, new RawListRequest(Map.of("limit", List.of("100"), "cursor", List.of(page.nextCursor())), List.of()));
        fixture.dsl.configuration().set(new org.jooq.ExecuteListenerProvider[0]);
        assertThat(queries).isNotEmpty();
        String before = fixture.inventory();
        for (var query : queries) fixture.transaction.execute(status -> {
            fixture.scope.enter();
            try {
                return fixture.scope.scoped(com.onecall.core.operations_iam.subjectread.OperationsReadContext.Role.TRIAL, () -> {
                    var plan = fixture.dsl.fetch("EXPLAIN (ANALYZE, BUFFERS, FORMAT JSON) " + query.sql(), query.parameters().toArray());
                    assertThat(plan).hasSize(1);
                    System.out.println("PA44 EXPLAIN role=TRIAL preparedSQL=" + query.sql() + " binds=" + query.parameters() + " plan=" + plan.getFirst().get(0));
                    return null;
                });
            } finally { fixture.scope.exit(); }
        });
        assertThat(fixture.inventory()).isEqualTo(before);
    }
}
