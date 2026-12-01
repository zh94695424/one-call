package com.onecall.archtests.container;

import static org.assertj.core.api.Assertions.*;
import static com.onecall.archtests.container.OperationsAuditReadFixture.BASE;
import static com.onecall.archtests.container.OperationsIvrSessionReadFixture.problem;
import com.onecall.core.operations_iam.subjectread.OperationsAuditReadService.*;
import com.onecall.core.operations_iam.subjectlifecycle.OperationsSubjectLifecycleService.Caller;
import com.onecall.core.operations_iam.internal.security.EmployeeBearerAuthenticator;
import java.time.Instant;
import java.util.*;
import org.jooq.impl.DefaultExecuteListener;
import org.junit.jupiter.api.*;
import tools.jackson.databind.JsonNode;

class OperationsAuditFactsReadIT {
    static final OperationsAuditReadFixture fixture = new OperationsAuditReadFixture();
    @BeforeAll static void start() throws Exception { fixture.start(); }
    @AfterAll static void stop() { fixture.close(); }
    @BeforeEach void reset() throws Exception { fixture.reset(); }
    @AfterEach void clean() throws Exception { fixture.dsl.configuration().set(new org.jooq.ExecuteListenerProvider[0]); fixture.clean(); }

    private JsonNode success(String path, String token) throws Exception {
        var before = fixture.tableDigests();
        var traceBefore = fixture.accessEventTraces();
        var response = fixture.request("GET", path, token);
        assertThat(response.statusCode()).as(response.body()).isEqualTo(200);
        assertThat(response.headers().firstValue("Cache-Control")).contains("no-store");
        assertThat(OperationsAuditReadFixture.changedTables(before, fixture.tableDigests())).isEqualTo(Set.of("audit.audit_access_event"));
        assertSuccessEvents(traceBefore, 1);
        return fixture.mapper.readTree(response.body());
    }
    private void assertSuccessEvents(Set<UUID> before, int count) throws Exception {
        var traces = new TreeSet<>(fixture.accessEventTraces()); traces.removeAll(before); assertThat(traces).hasSize(count);
        for (UUID trace : traces) {
            var events = fixture.accessEvents(trace); assertThat(events).hasSize(1);
            assertThat(events.getFirst().get("action_code")).isEqualTo("AUDIT_READ");
            assertThat(events.getFirst().get("actor_type")).isEqualTo("EMPLOYEE");
            assertThat(events.getFirst().get("reason_code")).isNull();
            assertThat(events.getFirst().toString()).doesNotContain(fixture.canary, "PA45-REQ-CANARY");
        }
    }
    private void denial(java.net.http.HttpResponse<String> response, int status, String code) throws Exception {
        problem(response, status, code);
        UUID trace = UUID.fromString(fixture.mapper.readTree(response.body()).get("traceId").asString());
        var events = fixture.accessEvents(trace); assertThat(events).hasSize(1);
        var event = events.getFirst();
        assertThat(event.get("action_code")).isEqualTo("AUDIT_READ_DENIED");
        assertThat(event.get("reason_code")).isEqualTo(code);
        assertThat(event.get("actor_type")).isEqualTo(code.equals("UNAUTHENTICATED") ? "SERVICE" : "EMPLOYEE");
        assertThat(event.get("actor_id")).isEqualTo(code.equals("UNAUTHENTICATED") ? null : code.equals("FORBIDDEN") ? fixture.disabled.toString() : fixture.employee.toString());
    }
    private void denialRequest(String path, String token, int status, String code) throws Exception {
        var before = fixture.tableDigests();
        denial(fixture.request("GET", path, token), status, code);
        assertThat(OperationsAuditReadFixture.changedTables(before, fixture.tableDigests())).isEqualTo(Set.of("audit.audit_access_event"));
    }
    private static void assertFactKeys(JsonNode fact) {
        assertThat(fact.propertyNames()).containsExactlyInAnyOrder("auditId", "occurredAt", "actorType", "actorId",
                "actionCode", "objectType", "objectId", "reasonCode", "beforeSnapshot", "afterSnapshot", "traceId");
        assertThat(fact.get("occurredAt").isTextual()).isTrue();
        assertThat(fact.get("occurredAt").asString()).endsWith("Z");
        for (String snapshot : List.of("beforeSnapshot", "afterSnapshot")) {
            var node = fact.get(snapshot);
            if (!node.isNull()) {
                assertThat(node.propertyNames()).isNotEmpty();
                assertThat(node.propertyNames()).isSubsetOf(List.of("status", "revision", "reasonCode"));
            }
        }
    }
    private static JsonNode byAction(JsonNode items, String actionCode) {
        for (var item : items) if (item.get("actionCode").asString().equals(actionCode)) return item;
        throw new AssertionError("missing action " + actionCode);
    }
    private static int compareUnsigned(UUID left, UUID right) {
        int most = Long.compareUnsigned(left.getMostSignificantBits(), right.getMostSignificantBits());
        return most == 0 ? Long.compareUnsigned(left.getLeastSignificantBits(), right.getLeastSignificantBits()) : most;
    }
    @Test void bothEmployeeRolesReadExactProjectionAndCurrentAuthority() throws Exception {
        fixture.seedValid();
        for (String token : List.of("admin", "ops")) {
            var json = success(BASE + "?limit=100", token);
            assertThat(json.propertyNames()).containsExactlyInAnyOrder("items", "nextCursor", "hasMore");
            assertThat(json.get("hasMore").asBoolean()).isFalse();
            assertThat(json.get("nextCursor").isNull()).isTrue();
            var items = json.get("items");
            assertThat(items.size()).isEqualTo(16);
            for (var fact : items) assertFactKeys(fact);
            assertThat(items.get(0).get("actionCode").asString()).isEqualTo("ORDER_CREATED");
            var order = byAction(items, "ORDER_CREATED");
            assertThat(order.get("actorType").asString()).isEqualTo("ACCOUNT");
            assertThat(order.get("actorId").asString()).isEqualTo(fixture.account.toString());
            assertThat(order.get("objectType").asString()).isEqualTo("CUSTOMER_ORDER");
            assertThat(order.get("objectId").asString()).isEqualTo(fixture.order.toString());
            assertThat(order.get("reasonCode").isNull()).isTrue();
            assertThat(order.get("beforeSnapshot").isNull()).isTrue();
            assertThat(order.get("afterSnapshot").isNull()).isTrue();
            assertThat(byAction(items, "SUBJECT_CLAIM_DECIDED").get("afterSnapshot").isNull()).isTrue();
            assertThat(byAction(items, "PURCHASE_CONSENT_RECORDED").get("afterSnapshot").isNull()).isTrue();
            var suspend = byAction(items, "SUBJECT_SUSPEND");
            assertThat(suspend.get("beforeSnapshot").propertyNames()).containsExactlyInAnyOrder("status", "revision", "reasonCode");
            assertThat(suspend.get("beforeSnapshot").get("status").asString()).isEqualTo("ACTIVE");
            assertThat(suspend.get("beforeSnapshot").get("revision").asInt()).isEqualTo(3);
            assertThat(suspend.get("afterSnapshot").get("status").asString()).isEqualTo("SUSPENDED");
            assertThat(suspend.get("afterSnapshot").get("revision").asInt()).isEqualTo(4);
            assertThat(suspend.get("reasonCode").asString()).isEqualTo("ABUSE_REPORT");
            var draft = byAction(items, "CATALOG_DRAFT_CREATE");
            assertThat(draft.get("afterSnapshot").propertyNames()).containsExactly("revision");
            assertThat(draft.get("afterSnapshot").get("revision").asInt()).isEqualTo(1);
            var publish = byAction(items, "CATALOG_VERSION_PUBLISH");
            assertThat(publish.get("beforeSnapshot").propertyNames()).containsExactlyInAnyOrder("status", "revision");
            assertThat(publish.get("afterSnapshot").propertyNames()).containsExactlyInAnyOrder("status", "revision");
            var share = byAction(items, "SHARE_GRANT_CREATE");
            assertThat(share.get("afterSnapshot").get("status").asString()).isEqualTo("ACTIVE");
            assertThat(share.get("afterSnapshot").get("revision").asInt()).isEqualTo(1);
            var absent = byAction(items, "SEED_SYSTEM_ABSENT");
            assertThat(absent.get("actorType").asString()).isEqualTo("SYSTEM");
            assertThat(absent.get("actorId").isNull()).isTrue();
            assertThat(absent.get("objectId").isNull()).isTrue();
            assertThat(absent.get("beforeSnapshot").isNull()).isTrue();
            assertThat(absent.get("afterSnapshot").isNull()).isTrue();
            var identified = byAction(items, "SEED_SYSTEM_IDENTIFIED");
            assertThat(identified.get("actorType").asString()).isEqualTo("SYSTEM");
            assertThat(identified.get("actorId").asString()).isEqualTo(fixture.system.toString());
            assertThat(identified.get("objectId").asString()).isEqualTo(fixture.system.toString());
            assertThat(identified.get("beforeSnapshot").get("revision").asInt()).isZero();
            assertThat(identified.get("afterSnapshot").isNull()).isTrue();
            var envelope = byAction(items, "SEED_ENVELOPE_REDACTION");
            assertThat(envelope.get("actorType").asString()).isEqualTo("SERVICE");
            assertThat(envelope.get("beforeSnapshot").propertyNames()).containsExactly("status");
            assertThat(envelope.get("afterSnapshot").propertyNames()).containsExactlyInAnyOrder("revision", "reasonCode");
            assertThat(envelope.get("traceId").isNull()).isTrue();
            var maximum = byAction(items, "SEED_REVISION_MAX");
            assertThat(maximum.get("afterSnapshot").get("revision").asInt()).isEqualTo(2147483647);
            Instant previous = null;
            for (var fact : items) {
                Instant current = Instant.parse(fact.get("occurredAt").asString());
                if (previous != null) assertThat(previous).isAfterOrEqualTo(current);
                previous = current;
            }
        }
        denialRequest(BASE, "disabled", 403, "FORBIDDEN");
        denialRequest(BASE, "missing", 401, "UNAUTHENTICATED");
        denialRequest(BASE, "wrong", 401, "UNAUTHENTICATED");
        denialRequest(BASE, null, 401, "UNAUTHENTICATED");
    }
    @Test void tailMatrixAndProjectionClassesAreExactOnPostgres16() throws Exception {
        var empty = success(BASE + "?limit=3", "admin");
        assertThat(empty.get("items").size()).isZero();
        assertThat(empty.get("nextCursor").isNull()).isTrue();
        assertThat(empty.get("hasMore").asBoolean()).isFalse();
        fixture.append(fixture.time, "SYSTEM", null, "SEED_TAIL_ONE", "SYSTEM", null, null, null, "{\"status\":\"ACTIVE\",\"revision\":1}", null, null);
        fixture.append(fixture.time.minusSeconds(10), "SYSTEM", null, "SEED_TAIL_TWO", "SYSTEM", null, null, null, null, null, null);
        fixture.append(fixture.time.minusSeconds(20), "ACCOUNT", fixture.account, "ORDER_CREATED", "CUSTOMER_ORDER", fixture.order, null, null, fixture.orderShape(), null, null);
        fixture.assertCount(3);
        var below = success(BASE + "?limit=5", "admin");
        assertThat(below.get("items").size()).isEqualTo(3);
        assertThat(below.get("nextCursor").isNull()).isTrue();
        assertThat(below.get("hasMore").asBoolean()).isFalse();
        assertThat(below.get("items").get(0).get("afterSnapshot").get("revision").asInt()).isEqualTo(1);
        assertThat(below.get("items").get(1).get("afterSnapshot").isNull()).isTrue();
        assertThat(below.get("items").get(2).get("afterSnapshot").isNull()).isTrue();
        var equal = success(BASE + "?limit=3", "admin");
        assertThat(equal.get("items").size()).isEqualTo(3);
        assertThat(equal.get("nextCursor").isNull()).isTrue();
        assertThat(equal.get("hasMore").asBoolean()).isFalse();
        fixture.append(fixture.time.minusSeconds(30), "SYSTEM", null, "SEED_TAIL_FOUR", "SYSTEM", null, null, null, "{\"status\":\"ACTIVE\"}", null, null);
        fixture.assertCount(4);
        var above = success(BASE + "?limit=3", "admin");
        assertThat(above.get("items").size()).isEqualTo(3);
        assertThat(above.get("hasMore").asBoolean()).isTrue();
        assertThat(above.get("nextCursor").isTextual()).isTrue();
        var tail = success(BASE + "?limit=3&cursor=" + above.get("nextCursor").asString(), "admin");
        assertThat(tail.get("items").size()).isEqualTo(1);
        assertThat(tail.get("nextCursor").isNull()).isTrue();
        assertThat(tail.get("hasMore").asBoolean()).isFalse();
        assertThat(tail.get("items").get(0).get("actionCode").asString()).isEqualTo("SEED_TAIL_FOUR");
    }
    @Test void cursorPagingRemainsStableAcrossLimitAndEmployeeChanges() throws Exception {
        fixture.seedValid();
        var seen = new ArrayList<UUID>();
        var times = new ArrayList<Instant>();
        String cursor = null;
        int page = 0;
        do {
            int limit = List.of(7, 5, 3).get(page % 3);
            String token = page % 2 == 0 ? "admin" : "ops";
            String path = BASE + "?limit=" + limit + (cursor == null ? "" : "&cursor=" + cursor);
            var json = success(path, token);
            var items = json.get("items");
            assertThat(items.size()).isLessThanOrEqualTo(limit);
            for (var fact : items) {
                seen.add(UUID.fromString(fact.get("auditId").asString()));
                times.add(Instant.parse(fact.get("occurredAt").asString()));
            }
            cursor = json.get("nextCursor").isNull() ? null : json.get("nextCursor").asString();
            assertThat(json.get("hasMore").asBoolean()).isEqualTo(cursor != null);
            page++;
        } while (cursor != null && page < 20);
        assertThat(seen).hasSize(16).doesNotHaveDuplicates();
        for (int index = 1; index < seen.size(); index++) {
            int time = times.get(index - 1).compareTo(times.get(index));
            assertThat(time).isGreaterThanOrEqualTo(0);
            if (time == 0) assertThat(compareUnsigned(seen.get(index - 1), seen.get(index))).isPositive();
        }
        var last = success(BASE + "?limit=100", "admin").get("items");
        var expected = new ArrayList<UUID>();
        for (var fact : last) expected.add(UUID.fromString(fact.get("auditId").asString()));
        assertThat(seen).containsExactlyElementsOf(expected);
        String tampered = cursorOf(BASE + "?limit=5");
        byte[] bytes = Base64.getUrlDecoder().decode(tampered);
        bytes[bytes.length - 1] ^= 1;
        denialRequest(BASE + "?cursor=" + Base64.getUrlEncoder().withoutPadding().encodeToString(bytes), "admin", 400, "CURSOR_INVALID");
        denialRequest(BASE + "?cursor=offset=10", "admin", 400, "CURSOR_INVALID");
        denialRequest(BASE + "?cursor=12345", "admin", 400, "CURSOR_INVALID");
        var trialProperties = com.onecall.archtests.operations.OperationsTrialPolicyReadTestProviders.properties();
        var trialCodec = new com.onecall.core.operations_iam.internal.trialpolicyread.OperationsTrialPolicyCursorCodec(trialProperties);
        String crossEndpoint = trialCodec.encode(new com.onecall.core.operations_iam.subjectread.OperationsTrialPolicyReadPorts.Anchor(3, new UUID(1, 1)),
                com.onecall.core.operations_iam.internal.trialpolicyread.OperationsTrialPolicyReadRequest.emptyFilterDigest());
        denialRequest(BASE + "?cursor=" + crossEndpoint, "admin", 400, "CURSOR_INVALID");
    }
    private String cursorOf(String path) throws Exception {
        var json = success(path, "admin");
        assertThat(json.get("nextCursor").isTextual()).isTrue();
        return json.get("nextCursor").asString();
    }
    @Test void authorityValidationAndDependencyFailuresWriteOnlyFrozenDenialEvents() throws Exception {
        fixture.seedValid();
        var before = fixture.tableDigests();
        var traceBefore = fixture.accessEventTraces();
        denial(fixture.request("GET", BASE + "?role=ADMIN", "admin"), 422, "VALIDATION_FAILED");
        denial(fixture.request("GET", BASE + "?actionCode=ORDER_CREATED", "admin"), 422, "VALIDATION_FAILED");
        denial(fixture.request("GET", BASE + "?employeeId=" + fixture.employee, "admin"), 422, "VALIDATION_FAILED");
        denial(fixture.request("GET", BASE + "?limit=0", "admin"), 422, "VALIDATION_FAILED");
        denial(fixture.request("GET", BASE + "?limit=5&limit=6", "admin"), 422, "VALIDATION_FAILED");
        assertThat(OperationsAuditReadFixture.changedTables(before, fixture.tableDigests())).isEqualTo(Set.of("audit.audit_access_event"));
        var newTraces = new TreeSet<>(fixture.accessEventTraces()); newTraces.removeAll(traceBefore); assertThat(newTraces).hasSize(5);
        fixture.dsl.configuration().set(new DefaultExecuteListener() {
            @Override public void executeStart(org.jooq.ExecuteContext context) {
                if (context.sql().contains("FROM audit.audit_fact"))
                    throw new org.jooq.exception.DataAccessException("PRIVATE SQLSTATE");
            }
        });
        String failedBefore = fixture.inventory();
        var response = fixture.request("GET", BASE, "admin");
        assertThat(response.statusCode()).isEqualTo(503);
        assertThat(response.body()).doesNotContain("PRIVATE", "SQLSTATE").contains("SERVICE_UNAVAILABLE");
        assertThat(fixture.inventory()).isEqualTo(failedBefore);
    }
    @Test void rejectedRoutesAndMethodsReturnGeneric404WithoutBusinessPorts() throws Exception {
        fixture.witness.drain();
        var business = new java.util.concurrent.atomic.AtomicInteger();
        fixture.dsl.configuration().set(new DefaultExecuteListener() {
            @Override public void executeStart(org.jooq.ExecuteContext context) { business.incrementAndGet(); }
        });
        for (String path : List.of(BASE, BASE + "/", BASE + "//x", BASE + "/x;y", BASE + "/%2fx", BASE + "/first/second"))
            for (String method : List.of("POST", "PUT", "PATCH", "DELETE")) {
                var response = fixture.request(method, path, null);
                assertThat(response.statusCode()).as(method + " " + path).isEqualTo(404);
                assertThat(response.headers().firstValue("Content-Type").orElse("")).startsWith("application/problem+json");
                problem(response, 404, "NOT_FOUND");
                assertThat(fixture.witness.drain()).as("REQUEST-dispatch rejection never ERROR-dispatches " + method + " " + path).isEmpty();
            }
        for (String path : List.of(BASE + "/", BASE + "//x", BASE + "/x;y", BASE + "/%2fx", BASE + "/first/second", BASE + "/00000000-0000-0000-0000-000000000001"))
            for (String token : java.util.Arrays.asList("admin", "wrong", null)) {
                var response = fixture.request("GET", path, token);
                assertThat(response.statusCode()).as("alias GET rejected before auth " + path).isEqualTo(404);
                assertThat(fixture.witness.drain()).isEmpty();
            }
        assertThat(business.get()).as("zero business/employee SQL on rejected routes").isZero();
    }
    @Test void explainsActualPreparedQueryWithAuditScopedReadOnlyTransaction() throws Exception {
        fixture.bulk(200);
        record Query(String sql, List<Object> parameters) { }
        var queries = new ArrayList<Query>();
        fixture.dsl.configuration().set(new DefaultExecuteListener() {
            @Override public void executeStart(org.jooq.ExecuteContext context) {
                if (context.sql().contains("FROM audit.audit_fact"))
                    queries.add(new Query(context.sql(), new ArrayList<>(context.query().getBindValues())));
            }
        });
        var caller = new Caller(fixture.employee, EmployeeBearerAuthenticator.AUDIENCE);
        UUID pageOneTrace = new UUID(46, 101), pageTwoTrace = new UUID(46, 102);
        var pageBefore = fixture.tableDigests();
        var tracesBefore = fixture.accessEventTraces();
        var page = fixture.auditService.list(caller, new RawListRequest(Map.of("limit", List.of("100")), List.of()), pageOneTrace);
        assertThat(page.items()).hasSize(100);
        fixture.auditService.list(caller, new RawListRequest(Map.of("limit", List.of("100"), "cursor", List.of(page.nextCursor())), List.of()), pageTwoTrace);
        assertThat(fixture.accessEvents(pageOneTrace)).hasSize(1);
        assertThat(fixture.accessEvents(pageTwoTrace)).hasSize(1);
        assertSuccessEvents(tracesBefore, 2);
        assertThat(OperationsAuditReadFixture.changedTables(pageBefore, fixture.tableDigests())).isEqualTo(Set.of("audit.audit_access_event"));
        fixture.dsl.configuration().set(new org.jooq.ExecuteListenerProvider[0]);
        assertThat(queries).isNotEmpty();
        String before = fixture.inventory();
        for (var query : queries) fixture.transaction.execute(status -> {
            fixture.scope.enter();
            try {
                return fixture.scope.scoped(com.onecall.core.operations_iam.subjectread.OperationsReadContext.Role.AUDIT, () -> {
                    var plan = fixture.dsl.fetch("EXPLAIN (ANALYZE, BUFFERS, FORMAT JSON) " + query.sql(), query.parameters().toArray());
                    assertThat(plan).hasSize(1);
                    System.out.println("PA45 EXPLAIN role=AUDIT preparedSQL=" + query.sql() + " binds=" + query.parameters() + " plan=" + plan.getFirst().get(0));
                    return null;
                });
            } finally { fixture.scope.exit(); }
        });
        assertThat(fixture.inventory()).isEqualTo(before);
    }
    @Test void equalOccurredAtGroupCrossesPageBoundaryWithUnsignedUuidTieBreak() throws Exception {
        var seeded = fixture.seedTieGroup();
        fixture.assertCount(5);
        var seen = new ArrayList<UUID>();
        var firstPage = success(BASE + "?limit=3", "admin");
        assertThat(firstPage.get("items").size()).isEqualTo(3);
        assertThat(firstPage.get("hasMore").asBoolean()).isTrue();
        for (var fact : firstPage.get("items")) {
            assertThat(fact.get("occurredAt").asString()).isEqualTo(fixture.time.minusSeconds(660).toString());
            seen.add(UUID.fromString(fact.get("auditId").asString()));
        }
        var secondPage = success(BASE + "?limit=3&cursor=" + firstPage.get("nextCursor").asString(), "ops");
        assertThat(secondPage.get("items").size()).isEqualTo(2);
        assertThat(secondPage.get("hasMore").asBoolean()).isFalse();
        assertThat(secondPage.get("nextCursor").isNull()).isTrue();
        for (var fact : secondPage.get("items")) {
            assertThat(fact.get("occurredAt").asString()).isEqualTo(fixture.time.minusSeconds(660).toString());
            seen.add(UUID.fromString(fact.get("auditId").asString()));
        }
        assertThat(seen).hasSize(5).doesNotHaveDuplicates().containsExactlyInAnyOrderElementsOf(seeded);
        for (int index = 1; index < seen.size(); index++)
            assertThat(compareUnsigned(seen.get(index - 1), seen.get(index))).as("observed unsigned UUID tie-break order").isPositive();
    }
    @Test void requestIdCanaryNeverAppearsAndRawSnapshotsAreNeverReturned() throws Exception {
        fixture.seedValid();
        var before = fixture.tableDigests();
        var traceBefore = fixture.accessEventTraces();
        var response = fixture.request("GET", BASE + "?limit=100", "admin");
        assertThat(response.statusCode()).as(response.body()).isEqualTo(200);
        assertThat(response.body()).doesNotContain(fixture.canary, "PA45-REQ-CANARY", "request_id",
                "\"orderId\"", "\"orderNo\"", "\"riskEvaluation\"", "\"consentId\"", "\"enc\"", "v1.aaa.bbb", "v1.ccc.ddd",
                "\"versionToken\"", "\"snapshotSha256\"", "\"createdAt\"", "\"acceptedAt\"", "\"policyCode\"", "\"outcome\"");
        var json = fixture.mapper.readTree(response.body());
        for (var fact : json.get("items")) assertFactKeys(fact);
        assertThat(OperationsAuditReadFixture.changedTables(before, fixture.tableDigests())).isEqualTo(Set.of("audit.audit_access_event"));
        assertSuccessEvents(traceBefore, 1);
        try (var connection = fixture.admin()) {
            assertThat(OperationsIvrSessionReadFixture.one(connection, "SELECT count(*) FROM audit.audit_fact WHERE request_id IS NOT NULL")).isEqualTo("1");
            assertThat(OperationsIvrSessionReadFixture.one(connection, "SELECT request_id FROM audit.audit_fact WHERE request_id IS NOT NULL")).isEqualTo(fixture.canary);
        }
    }
    @Test void productionShapedNonProjectableSnapshotsProjectNullWithNoLeakOrWrite() throws Exception {
        fixture.seedNonProjectable();
        var before = fixture.tableDigests();
        var traceBefore = fixture.accessEventTraces();
        var seen = new ArrayList<String>();
        var bodies = new StringBuilder();
        String cursor = null;
        int page = 0;
        boolean more = true;
        String lastCursor = null;
        while (more && page < 10) {
            String path = BASE + "?limit=6" + (cursor == null ? "" : "&cursor=" + cursor);
            var response = fixture.request("GET", path, "admin");
            assertThat(response.statusCode()).as(response.body()).isEqualTo(200);
            bodies.append(response.body());
            var json = fixture.mapper.readTree(response.body());
            for (var fact : json.get("items")) {
                assertFactKeys(fact);
                seen.add(fact.get("actionCode").asString());
                String action = fact.get("actionCode").asString();
                if (List.of("ORDER_CREATED", "SUBJECT_CLAIM_DECIDED", "PURCHASE_CONSENT_RECORDED", "SEED_NULL_ARRAY",
                        "SEED_NULL_ENVELOPE", "SEED_NULL_WRONG_TYPE", "SEED_NULL_REVISION_RANGE", "SHARE_GRANT_REVOKE").contains(action)) {
                    if (action.equals("SEED_NULL_ARRAY") || action.equals("SEED_NULL_WRONG_TYPE") || action.equals("SEED_NULL_REVISION_RANGE"))
                        assertThat(fact.get("beforeSnapshot").isNull()).as(action + " before").isTrue();
                    if (action.equals("SHARE_GRANT_REVOKE"))
                        assertThat(fact.get("beforeSnapshot").propertyNames()).containsExactlyInAnyOrder("status", "revision");
                    if (!action.equals("SEED_NULL_ARRAY"))
                        assertThat(fact.get("afterSnapshot").isNull()).as(action + " after").isTrue();
                }
            }
            more = json.get("hasMore").asBoolean();
            cursor = json.get("nextCursor").isNull() ? null : json.get("nextCursor").asString();
            if (more) lastCursor = cursor;
            page++;
            if (seen.size() == 12) break;
        }
        assertThat(page).isEqualTo(2);
        assertThat(seen).hasSize(12).doesNotHaveDuplicates().containsExactlyInAnyOrder("SEED_VALID_HEAD_A", "SEED_VALID_HEAD_B",
                "ORDER_CREATED", "SUBJECT_CLAIM_DECIDED", "PURCHASE_CONSENT_RECORDED", "SEED_NULL_ARRAY", "SEED_NULL_ENVELOPE",
                "SEED_NULL_WRONG_TYPE", "SEED_NULL_REVISION_RANGE", "SHARE_GRANT_REVOKE", "SEED_VALID_TAIL_A", "SEED_VALID_TAIL_B");
        assertThat(more).as("out-of-API-range occurred_at row remains a sentinel-only row").isTrue();
        assertThat(lastCursor).isNotBlank();
        assertThat(bodies.toString()).doesNotContain("PA45-REQ-CANARY", "request_id", "\"orderId\"", "\"orderNo\"",
                "\"riskEvaluation\"", "\"consentId\"", "\"enc\"", "v1.aaa.bbb", "\"outcome\"", "REVOKED", "5000000000", "705032704");
        assertThat(OperationsAuditReadFixture.changedTables(before, fixture.tableDigests())).isEqualTo(Set.of("audit.audit_access_event"));
        assertSuccessEvents(traceBefore, 2);
        String scalarBefore = fixture.inventory();
        var scalar = fixture.request("GET", BASE + "?limit=6&cursor=" + lastCursor, "admin");
        assertThat(scalar.statusCode()).as("storage-legal out-of-API-range occurred_at is the scalar 500 class, never A2").isEqualTo(500);
        assertThat(scalar.body()).contains("INTERNAL").doesNotContain("PRIVATE", "SQLSTATE", "0001-01-01");
        assertThat(fixture.inventory()).isEqualTo(scalarBefore);
        fixture.assertCount(13);
    }
}
