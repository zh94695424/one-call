package com.onecall.archtests.container;

import static org.assertj.core.api.Assertions.*;
import static com.onecall.archtests.container.OperationsAuditReadFixture.BASE;
import static com.onecall.archtests.container.OperationsAuditReadFixture.changedTables;
import static com.onecall.archtests.container.OperationsIvrSessionReadFixture.problem;

import java.net.http.HttpResponse;
import java.sql.Connection;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.CyclicBarrier;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import org.jooq.impl.DefaultExecuteListener;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class OperationsAuditAccessEventsIT {
    private OperationsAuditReadFixture fixture;
    private final List<UUID> traces = Collections.synchronizedList(new ArrayList<>());
    @BeforeEach void start() throws Exception {
        fixture = new OperationsAuditReadFixture(); fixture.start(); fixture.reset();
        fixture.dsl.configuration().set(new DefaultExecuteListener() {
            @Override public void executeStart(org.jooq.ExecuteContext context) {
                if (context.sql().contains("SELECT audit.append_access_event"))
                    traces.add((UUID) context.query().getBindValues().getFirst());
            }
        });
    }
    @AfterEach void stop() throws Exception {
        if (fixture != null) try { if (fixture.pool != null) fixture.clean(); } finally { fixture.close(); }
    }
    private Map<String, String> event(UUID trace, String action, String actor, UUID actorId, String reason) throws Exception {
        var rows = fixture.accessEvents(trace);
        assertThat(rows).hasSize(1);
        var row = rows.getFirst();
        assertThat(row.get("trace_id")).isEqualTo(trace.toString());
        assertThat(row.get("action_code")).isEqualTo(action);
        assertThat(row.get("actor_type")).isEqualTo(actor);
        assertThat(row.get("actor_id")).isEqualTo(actorId == null ? null : actorId.toString());
        assertThat(row.get("object_type")).isEqualTo("AUDIT");
        assertThat(row.get("reason_code")).isEqualTo(reason);
        assertThat(row.get("request_fingerprint")).matches("[0-9a-f]{64}");
        assertThat(row.toString()).doesNotContain(fixture.canary);
        return row;
    }
    private HttpResponse<String> read(String token, String suffix) throws Exception {
        int count = traces.size(); var before = fixture.tableDigests();
        var response = fixture.request("GET", BASE + suffix, token);
        assertThat(response.statusCode()).as(response.body()).isEqualTo(200);
        assertThat(traces).hasSize(count + 1);
        event(traces.getLast(), "AUDIT_READ", "EMPLOYEE", token.equals("ops") ? fixture.ops : fixture.employee, null);
        assertThat(changedTables(before, fixture.tableDigests())).isEqualTo(Set.of("audit.audit_access_event"));
        return response;
    }
    private void denial(String token, String suffix, int status, String code, String actor, UUID actorId) throws Exception {
        var before = fixture.tableDigests(); int count = traces.size();
        var response = fixture.request("GET", BASE + suffix, token); problem(response, status, code);
        UUID trace = UUID.fromString(fixture.mapper.readTree(response.body()).get("traceId").asString());
        assertThat(traces).hasSize(count + 1).contains(trace);
        event(trace, "AUDIT_READ_DENIED", actor, actorId, code);
        assertThat(changedTables(before, fixture.tableDigests())).isEqualTo(Set.of("audit.audit_access_event"));
    }
    @Test void adminAndOpsReadsPersistExactlyOneSuccessEach() throws Exception {
        fixture.seedValid(); read("admin", ""); read("ops", "");
        assertThat(traces).hasSize(2).doesNotHaveDuplicates();
    }
    @Test void emptyPageStillPersistsOneSuccess() throws Exception {
        var response = read("admin", "");
        assertThat(fixture.mapper.readTree(response.body()).get("items").size()).isZero();
    }
    @Test void cursorTraversalUsesDistinctTracesAndNeverReadsAccessEvents() throws Exception {
        fixture.seedValid(); String cursor = null; int count = 0;
        do {
            var response = read(count % 2 == 0 ? "admin" : "ops", "?limit=3" + (cursor == null ? "" : "&cursor=" + cursor));
            var page = fixture.mapper.readTree(response.body()); count++;
            cursor = page.get("nextCursor").isNull() ? null : page.get("nextCursor").asString();
            assertThat(response.body()).doesNotContain("AUDIT_READ_DENIED", "\"actionCode\":\"AUDIT_READ\"");
        } while (cursor != null && count < 20);
        assertThat(cursor).isNull(); assertThat(count).isGreaterThan(1);
        assertThat(traces).hasSize(count).doesNotHaveDuplicates();
    }
    @Test void missingEmployeeHasServiceUnauthenticatedDenial() throws Exception {
        denial("missing", "", 401, "UNAUTHENTICATED", "SERVICE", null);
    }
    @Test void disabledEmployeeHasForbiddenDenialBeforeValidation() throws Exception {
        denial("disabled", "?limit=0", 403, "FORBIDDEN", "EMPLOYEE", fixture.disabled);
    }
    @Test void invalidQueryAndLimitHaveFrozenValidationDenials() throws Exception {
        for (String suffix : List.of("?limit=0", "?role=ADMIN", "?limit=5&limit=6"))
            denial("admin", suffix, 422, "VALIDATION_FAILED", "EMPLOYEE", fixture.employee);
    }
    @Test void invalidCursorHasFrozenCursorDenial() throws Exception {
        denial("admin", "?cursor=not-a-cursor", 400, "CURSOR_INVALID", "EMPLOYEE", fixture.employee);
        var codec = new com.onecall.core.operations_iam.internal.auditread.OperationsAuditCursorCodec(
                com.onecall.archtests.operations.OperationsAuditReadTestProviders.properties());
        byte[] otherDigest = new byte[32]; java.util.Arrays.fill(otherDigest, (byte) 7);
        String mismatch = codec.encode(new com.onecall.core.operations_iam.subjectread.OperationsAuditReadPorts.Anchor(fixture.time, new UUID(46, 301)), otherDigest);
        denial("admin", "?cursor=" + mismatch, 400, "CURSOR_FILTER_MISMATCH", "EMPLOYEE", fixture.employee);
    }
    @Test void exactRouteCredentialProbesPersistServiceDenials() throws Exception {
        for (String token : java.util.Arrays.asList(null, "invalid", "expired", "wrong"))
            denial(token, "", 401, "UNAUTHENTICATED", "SERVICE", null);
        assertThat(traces).hasSize(4).doesNotHaveDuplicates();
    }
    @Test void wrongRouteAndMethodNeverAppendOrExecuteBusinessSql() throws Exception {
        var before = fixture.inventory();
        fixture.dsl.configuration().set(new DefaultExecuteListener() {
            @Override public void executeStart(org.jooq.ExecuteContext context) { throw new AssertionError("unexpected business SQL: " + context.sql()); }
        });
        problem(fixture.request("POST", BASE, null), 404, "NOT_FOUND");
        problem(fixture.request("GET", BASE + "/wrong", null), 404, "NOT_FOUND");
        assertThat(fixture.inventory()).isEqualTo(before);
        fixture.dsl.configuration().set(new org.jooq.ExecuteListenerProvider[0]);
        fixture.sessions.failure = new IllegalStateException("PRIVATE");
        try {
            problem(fixture.request("GET", BASE, "admin"), 503, "SERVICE_UNAVAILABLE");
            assertThat(fixture.inventory()).isEqualTo(before);
        } finally { fixture.sessions.failure = null; }
        try (var disabled = new OperationsAuditReadFixture()) {
            disabled.start(false); String disabledBefore = disabled.inventory();
            problem(disabled.request("GET", BASE, null), 503, "SERVICE_UNAVAILABLE");
            assertThat(disabled.inventory()).isEqualTo(disabledBefore);
        }
    }
    @Test void unexpectedWritesAreDetectedAcrossAllTables() throws Exception {
        assertThat(changedTables(Collections.singletonMap("added.table", null), Map.of())).isEqualTo(Set.of("added.table"));
        assertThat(changedTables(Map.of(), Collections.singletonMap("added.table", null))).isEqualTo(Set.of("added.table"));
        fixture.seedValid();
        var before = fixture.tableDigests();
        var response = fixture.request("GET", BASE, "admin");
        assertThat(response.statusCode()).as(response.body()).isEqualTo(200);
        assertThat(traces).hasSize(1);
        event(traces.getFirst(), "AUDIT_READ", "EMPLOYEE", fixture.employee, null);
        assertThat(changedTables(before, fixture.tableDigests())).isEqualTo(Set.of("audit.audit_access_event"));
        fixture.dsl.configuration().set(new DefaultExecuteListener() {
            @Override public void executeStart(org.jooq.ExecuteContext context) {
                if (context.sql().contains("FROM audit.audit_fact")) throw new org.jooq.exception.DataAccessException("PRIVATE");
            }
        });
        String failedBefore = fixture.inventory();
        problem(fixture.request("GET", BASE, "admin"), 503, "SERVICE_UNAVAILABLE");
        assertThat(fixture.inventory()).isEqualTo(failedBefore);
        fixture.dsl.configuration().set(new org.jooq.ExecuteListenerProvider[0]);
        fixture.appendAt("0001-01-01 00:00:00+00 BC", "SYSTEM", null, "SEED_BAD_TIME", "SYSTEM", null, null, null, null, null, null);
        String malformedBefore = fixture.inventory();
        problem(fixture.request("GET", BASE + "?limit=100", "admin"), 500, "INTERNAL");
        assertThat(fixture.inventory()).isEqualTo(malformedBefore);
    }
    @Test void failedAppendOverridesSuccessWithoutPartialEvent() throws Exception { appendFailure("admin", ""); }
    @Test void failedAppendOverridesDenialWithoutFalse401Or403() throws Exception { appendFailure("disabled", ""); }
    private void appendFailure(String token, String suffix) throws Exception {
        fixture.dsl.configuration().set(new DefaultExecuteListener() {
            @Override public void executeStart(org.jooq.ExecuteContext context) {
                if (context.sql().contains("SELECT audit.append_access_event")) throw new org.jooq.exception.DataAccessException("PRIVATE");
            }
        });
        String before = fixture.inventory();
        var response = fixture.request("GET", BASE + suffix, token); problem(response, 503, "SERVICE_UNAVAILABLE");
        assertThat(response.body()).doesNotContain("items", "PRIVATE", "FORBIDDEN");
        assertThat(fixture.inventory()).isEqualTo(before); fixture.clean();
    }
    @Test void a2NonProjectableSnapshotsStayNullWithoutRawLeak() throws Exception {
        fixture.seedNonProjectable(); var response = read("admin", "?limit=6");
        var items = fixture.mapper.readTree(response.body()).get("items");
        assertThat(response.body()).doesNotContain(fixture.canary, "amountCents", "promptVersion", "riskEvaluation", "v1.aaa.bbb");
        boolean found = false;
        for (var item : items) if (item.get("actionCode").asString().equals("ORDER_CREATED")) {
            found = true; assertThat(item.get("afterSnapshot").isNull()).isTrue();
        }
        assertThat(found).isTrue();
    }
    private List<HttpResponse<String>> concurrent(List<String> tokens) throws Exception {
        var barrier = new CyclicBarrier(tokens.size() + 1);
        try (var executor = Executors.newVirtualThreadPerTaskExecutor()) {
            var futures = tokens.stream().map(token -> executor.submit(() -> {
                barrier.await(10, TimeUnit.SECONDS); return fixture.request("GET", BASE, token);
            })).toList();
            long start = System.nanoTime(); barrier.await(10, TimeUnit.SECONDS);
            var responses = new ArrayList<HttpResponse<String>>();
            for (var future : futures) responses.add(future.get(10, TimeUnit.SECONDS));
            assertThat(System.nanoTime() - start).isLessThan(TimeUnit.SECONDS.toNanos(10));
            return responses;
        }
    }
    @Test void fourConcurrentReadsEachHaveOneSuccessAndCleanPool() throws Exception {
        var before = fixture.tableDigests();
        assertThat(concurrent(List.of("admin", "ops", "admin", "ops"))).allSatisfy(response -> assertThat(response.statusCode()).isEqualTo(200));
        assertThat(traces).hasSize(4).doesNotHaveDuplicates();
        assertThat(changedTables(before, fixture.tableDigests())).isEqualTo(Set.of("audit.audit_access_event"));
        for (UUID trace : traces) assertThat(fixture.accessEvents(trace)).hasSize(1);
        fixture.clean();
    }
    @Test void invalidTokenProbesConcurrentWithAdminAndOpsReadsHaveExactEventsAndBoundedAvailability() throws Exception {
        read("admin", ""); traces.clear();
        var tokens = new ArrayList<>(Collections.nCopies(8, "invalid")); tokens.add("admin"); tokens.add("ops");
        var before = fixture.tableDigests(); var responses = concurrent(tokens);
        for (int index = 0; index < responses.size(); index++) assertThat(responses.get(index).statusCode()).isEqualTo(index < 8 ? 401 : 200);
        assertThat(traces).hasSize(10).doesNotHaveDuplicates();
        int successCount = 0;
        for (UUID trace : traces) {
            var rows = fixture.accessEvents(trace); assertThat(rows).hasSize(1);
            if (rows.getFirst().get("action_code").equals("AUDIT_READ")) {
                successCount++;
                assertThat(rows.getFirst().get("actor_id")).isIn(fixture.employee.toString(), fixture.ops.toString());
                assertThat(rows.getFirst().get("reason_code")).isNull();
            }
        }
        assertThat(successCount).isEqualTo(2);
        for (int index = 0; index < 8; index++) {
            UUID trace = UUID.fromString(fixture.mapper.readTree(responses.get(index).body()).get("traceId").asString());
            event(trace, "AUDIT_READ_DENIED", "SERVICE", null, "UNAUTHENTICATED");
        }
        assertThat(changedTables(before, fixture.tableDigests())).isEqualTo(Set.of("audit.audit_access_event"));
        var holders = new ArrayList<Connection>();
        try {
            for (int index = 0; index < 4; index++) holders.add(fixture.pool.getConnection());
            String saturatedBefore = fixture.inventory(); traces.clear();
            for (var response : concurrent(tokens)) {
                problem(response, 503, "SERVICE_UNAVAILABLE"); assertThat(response.body()).doesNotContain("items");
            }
            assertThat(traces).isEmpty(); assertThat(fixture.inventory()).isEqualTo(saturatedBefore);
        } finally { for (var holder : holders) holder.close(); }
        fixture.clean(); read("admin", "");
    }
    @Test void appendPoolBorrowTimeoutFailsClosedWithoutAnEvent() throws Exception {
        var holders = new ArrayList<Connection>();
        try {
            for (int index = 0; index < 4; index++) holders.add(fixture.pool.getConnection());
            String before = fixture.inventory();
            problem(fixture.request("GET", BASE, "invalid"), 503, "SERVICE_UNAVAILABLE");
            assertThat(fixture.inventory()).isEqualTo(before); assertThat(traces).isEmpty();
        } finally { for (var holder : holders) holder.close(); }
        fixture.clean(); read("admin", "");
    }
}
