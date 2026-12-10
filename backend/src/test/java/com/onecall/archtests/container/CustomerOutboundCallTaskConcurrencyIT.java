package com.onecall.archtests.container;

import static org.assertj.core.api.Assertions.*;
import static com.onecall.archtests.container.CustomerBusinessNumbersFixture.execute;
import static com.onecall.archtests.container.CustomerBusinessNumbersFixture.one;
import java.util.*;
import java.util.concurrent.*;
import org.junit.jupiter.api.*;

@TestInstance(TestInstance.Lifecycle.PER_CLASS)
class CustomerOutboundCallTaskConcurrencyIT {
    final CustomerOutboundCallTaskFixture fixture = new CustomerOutboundCallTaskFixture();
    @BeforeAll void start() throws Exception { fixture.start(); }
    @AfterAll void stop() { fixture.close(); }
    @BeforeEach void reset() throws Exception { fixture.reset(); }
    @Test void serializesSameKeySameFingerprintCreatesToOneTaskAndFact() throws Exception {
        var outcomes = race("123456", "123-456");
        assertThat(outcomes).containsExactlyInAnyOrder("created", "replayed");
        assertThat(fixture.count("ivr.outbound_call_task")).isEqualTo(1); assertThat(fixture.count("platform.outbox_event")).isEqualTo(1);
    }
    @Test void rejectsSameKeyChangedFingerprintConcurrentCreate() throws Exception {
        assertThat(race("123456", "654321")).containsExactlyInAnyOrder("created", "OUTBOUND_TASK_CONFLICT");
        assertThat(fixture.count("ivr.outbound_call_task")).isEqualTo(1); assertThat(fixture.count("platform.outbox_event")).isEqualTo(1);
    }
    @Test void excludesLiveCallerAcrossAccountsAndWorkspaces() throws Exception {
        fixture.create("first", "123456"); String before = fixture.snapshot();
        var other = new com.onecall.core.ivr.customeroutboundtask.CustomerOutboundCallTaskService.Caller(fixture.other, "WEB", "PERSONAL", null);
        assertThatThrownBy(() -> fixture.service.create(fixture.command("other", "654321"), other)).hasMessage("FORBIDDEN");
        assertThatThrownBy(() -> fixture.service.create(fixture.command("org", "654321"), fixture.organizationCaller())).hasMessage("FORBIDDEN");
        assertThatThrownBy(() -> fixture.create("new-key", "123-456")).hasMessage("OUTBOUND_TASK_CONFLICT"); assertThat(fixture.snapshot()).isEqualTo(before);
    }
    @Test void serializesCreateAgainstActivationAndWorkspaceRevocation() throws Exception {
        for (boolean activation : List.of(true, false)) {
            fixture.reset();
            try (var blocker = fixture.admin(); var executor = Executors.newVirtualThreadPerTaskExecutor()) {
                blocker.setAutoCommit(false);
                if (activation) execute(blocker, "SELECT id FROM activation_consent.service_activation WHERE subject_id=? FOR UPDATE", fixture.subject);
                else execute(blocker, "SELECT pg_advisory_xact_lock(pg_catalog.hashtextextended(?,0))", "customer_iam.account:" + fixture.account);
                var future = executor.submit(() -> outcome("123456"));
                try {
                    fixture.awaitBlocked();
                    if (activation) execute(blocker, "UPDATE activation_consent.service_activation SET status='INACTIVE' WHERE subject_id=?", fixture.subject);
                    else execute(blocker, "UPDATE customer_iam.customer_account SET status='DISABLED' WHERE id=?", fixture.account);
                    blocker.commit();
                    assertThat(future.get(5, TimeUnit.SECONDS)).isEqualTo(activation ? "ACTIVATION_NOT_ACTIVE" : "FORBIDDEN");
                } finally { blocker.rollback(); }
            }
            assertThat(fixture.count("ivr.outbound_call_task")).isZero(); assertThat(fixture.count("platform.outbox_event")).isZero();
        }
    }
    @Test void excludesLiveSubjectAcrossDistinctCallerBindings() throws Exception {
        UUID secondBinding = UUID.randomUUID(); String secondHmac = "b".repeat(64);
        try (var connection = fixture.admin()) {
            execute(connection, "INSERT INTO subject_number.caller_number_binding(id,subject_id,number_type,number_ciphertext,number_hmac,number_masked,status,verified_at) VALUES (?,?,'MOBILE','v1.fixture.AAAA',?,'123***45','ACTIVE',clock_timestamp())", secondBinding, fixture.subject, secondHmac);
        }
        var second = new com.onecall.core.ivr.customeroutboundtask.CustomerOutboundCallTaskService.CreateCommand(secondBinding, "654321", "EVIDENCE_CALL", null, "second-binding");
        try (var executor = Executors.newVirtualThreadPerTaskExecutor(); var blocker = fixture.admin()) {
            blocker.setAutoCommit(false);
            execute(blocker, "SELECT pg_advisory_xact_lock(pg_catalog.hashtextextended(?,0))", "subject_number.subject:" + fixture.subject);
            var left = executor.submit(() -> result("first-binding", "123456"));
            var right = executor.submit(() -> {
                try { fixture.service.create(second, fixture.caller()); return "created"; }
                catch (com.onecall.core.ivr.customeroutboundtask.OutboundCallTaskException failure) { return failure.code().name(); }
            });
            fixture.awaitBlocked(); blocker.commit();
            assertThat(List.of(left.get(5, TimeUnit.SECONDS), right.get(5, TimeUnit.SECONDS))).containsExactlyInAnyOrder("created", "OUTBOUND_TASK_CONFLICT");
        }
        assertThat(fixture.count("ivr.outbound_call_task")).isEqualTo(1);
        assertThat(fixture.count("platform.outbox_event")).isEqualTo(1);
    }
    @Test void serializesTwoReplacementsWithoutTwoLiveSlotsOrLostFacts() throws Exception {
        fixture.create("original", "123456");
        try (var executor = Executors.newVirtualThreadPerTaskExecutor(); var blocker = fixture.admin()) {
            blocker.setAutoCommit(false);
            execute(blocker, "SELECT pg_advisory_xact_lock(pg_catalog.hashtextextended(?,0))", "ivr.caller:" + fixture.hmac);
            var left = executor.submit(() -> result("replacement-left", "654321"));
            var right = executor.submit(() -> result("replacement-right", "987654"));
            fixture.awaitBlocked(); blocker.commit();
            assertThat(List.of(left.get(5, TimeUnit.SECONDS), right.get(5, TimeUnit.SECONDS))).containsOnly("created");
        }
        try (var connection = fixture.admin()) {
            assertThat(one(connection, "SELECT count(*) FROM ivr.outbound_call_task WHERE status='PENDING'")).isEqualTo("1");
            assertThat(one(connection, "SELECT count(*) FROM ivr.outbound_call_task WHERE status='REPLACED' AND revision=2 AND reason_code='TASK_REPLACED'")).isEqualTo("2");
            assertThat(one(connection, "SELECT count(*) FROM platform.outbox_event WHERE event_type='TASK_REPLACED'")).isEqualTo("2");
            assertThat(one(connection, "SELECT count(*) FROM platform.outbox_event e JOIN ivr.outbound_call_task old ON old.id=e.aggregate_id JOIN ivr.outbound_call_task next ON next.task_id=e.payload_redacted->>'newTaskId' WHERE e.event_type='TASK_REPLACED' AND old.terminal_at=next.created_at AND next.expires_at=next.created_at+interval '30 seconds'")).isEqualTo("2");
        }
        assertThat(fixture.count("ivr.outbound_call_task")).isEqualTo(3);
        assertThat(fixture.count("platform.outbox_event")).isEqualTo(5);
    }
    @Test void serializesCreateAgainstActiveAndUnknownCallWriters() throws Exception {
        for (String status : List.of("ACTIVE", "UNKNOWN")) for (boolean sameCaller : List.of(true, false)) {
            fixture.reset();
            try (var writer = fixture.admin(); var executor = Executors.newVirtualThreadPerTaskExecutor()) {
                writer.setAutoCommit(false);
                execute(writer, "SELECT pg_advisory_xact_lock(pg_catalog.hashtextextended(?,0))", "ivr.caller:" + fixture.hmac);
                execute(writer, "SELECT pg_advisory_xact_lock(pg_catalog.hashtextextended(?,0))", "subject_number.subject:" + fixture.subject);
                fixture.call(writer, status, sameCaller);
                var request = executor.submit(() -> result("call-race", "123456"));
                fixture.awaitBlocked(); writer.commit();
                assertThat(request.get(5, TimeUnit.SECONDS)).isEqualTo("OUTBOUND_CALL_IN_PROGRESS");
            }
            assertThat(fixture.count("ivr.outbound_call_task")).isZero();
            assertThat(fixture.count("platform.outbox_event")).isZero();
        }
    }
    @Test void resamplesDeadlineAfterCallerAndTaskLockWaits() throws Exception {
        for (boolean callerLock : List.of(true, false)) {
            fixture.reset();
            // Set the deadline from PostgreSQL, leaving a short, bounded real lock wait.
            try (var blocker = fixture.admin(); var executor = Executors.newVirtualThreadPerTaskExecutor()) {
                var deadline = java.time.OffsetDateTime.parse(one(blocker, "SELECT (clock_timestamp()+interval '180 milliseconds')::text").replace(' ', 'T')).toInstant();
                fixture.insertLegacy("deadline-old", "PENDING", deadline);
                blocker.setAutoCommit(false);
                if (callerLock) execute(blocker, "SELECT pg_advisory_xact_lock(pg_catalog.hashtextextended(?,0))", "ivr.caller:" + fixture.hmac);
                else execute(blocker, "SELECT id FROM ivr.outbound_call_task WHERE task_id='deadline-old' FOR UPDATE");
                var request = executor.submit(() -> result("deadline-new", "654321"));
                fixture.awaitBlocked();
                execute(blocker, "SELECT pg_sleep(greatest(extract(epoch FROM (SELECT expires_at FROM ivr.outbound_call_task WHERE task_id='deadline-old')-clock_timestamp()),0)+0.005)");
                blocker.commit(); assertThat(request.get(5, TimeUnit.SECONDS)).isEqualTo("created");
            }
            try (var connection = fixture.admin()) {
                assertThat(one(connection, "SELECT status||':'||reason_code||':'||revision FROM ivr.outbound_call_task WHERE task_id='deadline-old'")).isEqualTo("EXPIRED:TASK_EXPIRED:2");
                assertThat(one(connection, "SELECT count(*) FROM platform.outbox_event WHERE event_type<>'TASK_CREATED'")).isEqualTo("0");
            }
            assertThat(fixture.count("platform.outbox_event")).isEqualTo(1);
        }
    }
    @Test void restoresRoleWitnessAndPoolConnectionAfterFaultTimeoutOrPermissionDenial() throws Exception {
        String login = fixture.login;
        List<String[]> changes = List.of(
            new String[]{"REVOKE activation_consent_role FROM " + login, "GRANT activation_consent_role TO " + login + " WITH ADMIN FALSE, INHERIT FALSE, SET TRUE"},
            new String[]{"GRANT audit_reader_role TO " + login + " WITH ADMIN FALSE, INHERIT FALSE, SET TRUE", "REVOKE audit_reader_role FROM " + login},
            new String[]{"GRANT audit_reader_role TO activation_consent_role WITH ADMIN FALSE, INHERIT FALSE, SET TRUE", "REVOKE audit_reader_role FROM activation_consent_role"},
            new String[]{"GRANT subject_number_owner TO " + login + " WITH ADMIN FALSE, INHERIT FALSE, SET FALSE", "REVOKE subject_number_owner FROM " + login},
            new String[]{"GRANT subject_number_owner TO activation_consent_role WITH ADMIN FALSE, INHERIT FALSE, SET FALSE", "REVOKE subject_number_owner FROM activation_consent_role"},
            new String[]{"ALTER ROLE " + login + " CREATEDB", "ALTER ROLE " + login + " NOCREATEDB"},
            new String[]{"GRANT operations_iam_role,entitlement_metering_role,evidence_role,catalog_order_role,audit_reader_role TO " + login + " WITH ADMIN FALSE, INHERIT FALSE, SET TRUE", "REVOKE operations_iam_role,entitlement_metering_role,evidence_role,catalog_order_role,audit_reader_role FROM " + login},
            new String[]{"REVOKE SELECT ON ivr.outbound_call_task FROM ivr_role", "GRANT SELECT ON ivr.outbound_call_task TO ivr_role"});
        for (String[] change : changes) {
            String before = fixture.snapshot();
            try (var admin = fixture.admin()) {
                execute(admin, change[0]);
                try { assertThat(result("denied", "123456")).isEqualTo("SERVICE_UNAVAILABLE"); }
                finally { execute(admin, change[1]); }
            }
            assertThat(fixture.snapshot()).isEqualTo(before); assertThat(fixture.cipher.seals.get()).isZero();
            assertCleanPool();
        }
        String before = fixture.snapshot();
        try (var blocker = fixture.admin(); var executor = Executors.newVirtualThreadPerTaskExecutor()) {
            blocker.setAutoCommit(false);
            execute(blocker, "SELECT pg_advisory_xact_lock(pg_catalog.hashtextextended(?,0))", "ivr.caller:" + fixture.hmac);
            var request = executor.submit(() -> result("timeout", "123456"));
            fixture.awaitBlocked(); assertThat(request.get(5, TimeUnit.SECONDS)).isEqualTo("SERVICE_UNAVAILABLE"); blocker.rollback();
        }
        assertThat(fixture.snapshot()).isEqualTo(before); assertCleanPool();
        try (var admin = fixture.admin()) {
            execute(admin, "CREATE FUNCTION public.pa50_pool_fault() RETURNS trigger LANGUAGE plpgsql AS $$ BEGIN RAISE EXCEPTION 'PA50_TEST_FAULT'; END $$");
            execute(admin, "CREATE TRIGGER pa50_pool_fault AFTER INSERT ON platform.outbox_event FOR EACH ROW EXECUTE FUNCTION public.pa50_pool_fault()");
            try { assertThat(result("fault", "123456")).isEqualTo("SERVICE_UNAVAILABLE"); }
            finally { execute(admin, "DROP TRIGGER pa50_pool_fault ON platform.outbox_event"); execute(admin, "DROP FUNCTION public.pa50_pool_fault()"); }
        }
        assertThat(fixture.snapshot()).isEqualTo(before); assertCleanPool();
        assertThat(result("recovered", "123456")).isEqualTo("created"); assertCleanPool();
    }
    private void assertCleanPool() throws Exception {
        var pool = fixture.context.getBean("outboundTaskDataSource", com.zaxxer.hikari.HikariDataSource.class);
        try (var first = pool.getConnection(); var second = pool.getConnection()) {
            for (var connection : List.of(first, second)) {
                assertThat(one(connection, "SELECT session_user||':'||current_user")).isEqualTo(fixture.login + ":" + fixture.login);
                assertThat(connection.getAutoCommit()).isTrue(); assertThat(connection.isReadOnly()).isFalse();
                assertThat(one(connection, "SELECT count(*) FROM pg_locks WHERE pid=pg_backend_pid() AND locktype='advisory'")).isEqualTo("0");
            }
        }
    }
    private String result(String key, String callee) {
        try { return fixture.create(key, callee).replayed() ? "replayed" : "created"; }
        catch (com.onecall.core.ivr.customeroutboundtask.OutboundCallTaskException failure) { return failure.code().name(); }
    }
    private List<String> race(String first, String second) throws Exception {
        try (var executor = Executors.newVirtualThreadPerTaskExecutor(); var blocker = fixture.admin()) {
            blocker.setAutoCommit(false); execute(blocker, "SELECT pg_advisory_xact_lock(pg_catalog.hashtextextended(?,0))", "ivr.caller:" + fixture.hmac);
            var start = new CountDownLatch(1);
            var left = executor.submit(() -> { start.await(); return outcome(first); });
            var right = executor.submit(() -> { start.await(); return outcome(second); });
            try { start.countDown(); fixture.awaitBlocked(); blocker.commit(); return List.of(left.get(5, TimeUnit.SECONDS), right.get(5, TimeUnit.SECONDS)); }
            finally { start.countDown(); blocker.rollback(); }
        }
    }
    private String outcome(String callee) {
        try { return fixture.create("same-key", callee).replayed() ? "replayed" : "created"; }
        catch (com.onecall.core.ivr.customeroutboundtask.OutboundCallTaskException failure) { return failure.code().name(); }
    }
}
