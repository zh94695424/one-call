package com.onecall.archtests.container;

import static org.assertj.core.api.Assertions.*;
import static com.onecall.archtests.container.CustomerBusinessNumbersFixture.execute;
import static com.onecall.archtests.container.CustomerBusinessNumbersFixture.one;
import com.onecall.core.ivr.customeroutboundtask.CustomerOutboundCallTaskService.*;
import com.onecall.core.ivr.internal.customeroutboundtask.OutboundCallTaskSemantics;
import java.time.Instant;
import java.util.*;
import java.util.concurrent.*;
import org.junit.jupiter.api.*;
import tools.jackson.databind.json.JsonMapper;

@TestInstance(TestInstance.Lifecycle.PER_CLASS)
class CustomerOutboundCallTaskCancellationIT {
    final CustomerOutboundCallTaskFixture fixture = new CustomerOutboundCallTaskFixture();
    @BeforeAll void start() throws Exception { fixture.start(); }
    @AfterAll void stop() { fixture.close(); }
    @BeforeEach void reset() throws Exception { fixture.reset(); }
    private TaskView cancel(String taskId, String reference, String key) {
        return fixture.service.cancel(new CancelCommand(taskId, reference, key), fixture.caller());
    }
    private String taskColumn(String column) throws Exception {
        try (var connection = fixture.admin()) { return one(connection, "SELECT " + column + " FROM ivr.outbound_call_task ORDER BY created_at LIMIT 1"); }
    }
    @Test void cancelsPendingWithOneDurablePairAndExactCancelledFact() throws Exception {
        var created = fixture.create("create-key", "123456").task();
        String forbidden = fixture.nonTaskSnapshot();
        var cancelled = cancel(created.taskId(), "PRIVATE_REFERENCE", "PRIVATE_KEY");
        assertThat(cancelled.status()).isEqualTo("CANCELLED"); assertThat(cancelled.reasonCode()).isEqualTo("TASK_CANCELLED");
        assertThat(cancelled.expiresAt()).isEqualTo(created.expiresAt()); assertThat(cancelled.ttlSeconds()).isEqualTo(30);
        assertThat(taskColumn("cancel_idempotency_key")).isEqualTo("PRIVATE_KEY");
        assertThat(taskColumn("cancel_request_fingerprint")).isEqualTo(OutboundCallTaskSemantics.cancellationFingerprint(new CancelCommand(created.taskId(), "PRIVATE_REFERENCE", "PRIVATE_KEY"), fixture.caller()));
        assertThat(taskColumn("revision")).isEqualTo("2");
        try (var connection = fixture.admin()) {
            assertThat(one(connection, "SELECT count(*) FROM platform.outbox_event WHERE event_type='TASK_CANCELLED'")).isEqualTo("1");
            assertThat(one(connection, "SELECT event_domain||'|'||dedupe_key||'|'||aggregate_type||'|'||aggregate_id FROM platform.outbox_event WHERE event_type='TASK_CANCELLED'"))
                    .isEqualTo("IVR_EVENT|outbound_task:" + created.taskId() + ":cancelled|OUTBOUND_CALL_TASK|" + taskColumn("id"));
            var mapper = JsonMapper.builder().build();
            var payload = mapper.readTree(one(connection, "SELECT payload_redacted::text FROM platform.outbox_event WHERE event_type='TASK_CANCELLED'"));
            assertThat(payload.propertyNames()).containsExactlyInAnyOrder("taskId", "subjectId", "ownerAccountId", "ownerOrganizationId", "reasonCode", "terminalAt");
            assertThat(payload.get("taskId").asText()).isEqualTo(created.taskId());
            assertThat(payload.get("subjectId").asText()).isEqualTo(fixture.subject.toString());
            assertThat(payload.get("ownerAccountId").asText()).isEqualTo(fixture.account.toString()); assertThat(payload.get("ownerOrganizationId").isNull()).isTrue();
            assertThat(payload.get("reasonCode").asText()).isEqualTo("TASK_CANCELLED");
            assertThat(one(connection, "SELECT ((event.payload_redacted->>'terminalAt')::timestamptz=task.terminal_at)::text FROM platform.outbox_event event JOIN ivr.outbound_call_task task ON task.id=event.aggregate_id WHERE event.event_type='TASK_CANCELLED'")).isEqualTo("true");
            var expected = new TreeMap<String, Object>();
            expected.put("taskId", created.taskId()); expected.put("subjectId", fixture.subject.toString()); expected.put("ownerAccountId", fixture.account.toString());
            expected.put("ownerOrganizationId", null); expected.put("reasonCode", "TASK_CANCELLED"); expected.put("terminalAt", payload.get("terminalAt").asText());
            assertThat(one(connection, "SELECT payload_sha256 FROM platform.outbox_event WHERE event_type='TASK_CANCELLED'"))
                    .isEqualTo(OutboundCallTaskSemantics.sha256(OutboundCallTaskSemantics.canonical(expected)));
            assertThat(one(connection, "SELECT count(*) FROM platform.outbox_event WHERE event_type='TASK_CANCELLED' AND payload_ciphertext IS NULL")).isEqualTo("1");
            assertThat(payload.toString()).doesNotContain("PRIVATE_KEY", "PRIVATE_REFERENCE", "123456", "ciphertext", "fingerprint", "hmac");
        }
        assertThat(fixture.nonTaskSnapshot()).isEqualTo(forbidden);
        assertThat(fixture.cipher.seals).hasValue(1); assertThat(fixture.cipher.opens).hasValue(1);
        fixture.reset();
        String inactiveTask = fixture.create("create-inactive", "123456").task().taskId();
        try (var connection = fixture.admin()) {
            execute(connection, "UPDATE activation_consent.service_activation SET status='INACTIVE',revision=revision+1 WHERE subject_id=?", fixture.subject);
            execute(connection, "UPDATE subject_number.caller_number_binding SET status='RETIRED',revision=revision+1 WHERE id=?", fixture.binding);
        }
        assertThat(cancel(inactiveTask, null, "cancel-inactive").status()).isEqualTo("CANCELLED");
    }
    @Test void replaysMatchingCancelAfterRestartWithoutWriteOrDuplicateFact() throws Exception {
        String taskId = fixture.create("create", "123456").task().taskId();
        var first = cancel(taskId, "ref", "cancel"); String before = fixture.snapshot();
        fixture.restart();
        var replay = cancel(taskId, "ref", "cancel");
        assertThat(replay.taskId()).isEqualTo(first.taskId()); assertThat(replay.status()).isEqualTo(first.status());
        assertThat(replay.expiresAt()).isEqualTo(first.expiresAt()); assertThat(replay.reasonCode()).isEqualTo(first.reasonCode());
        assertThat(replay).usingRecursiveComparison().ignoringFields("serverTime").isEqualTo(first);
        assertThat(fixture.snapshot()).isEqualTo(before); assertThat(fixture.cipher.seals).hasValue(0); assertThat(fixture.cipher.opens).hasValue(0);
        assertThat(fixture.create("create", "123-456").replayed()).isTrue(); assertThat(fixture.snapshot()).isEqualTo(before);
        fixture.reset();
        assertThatThrownBy(() -> fixture.responseLossService().create(fixture.command("lost-create", "123456"), fixture.caller())).hasMessage("SERVICE_UNAVAILABLE");
        String committedCreate = fixture.snapshot(); fixture.restart();
        var recovered = fixture.create("lost-create", "123-456"); assertThat(recovered.replayed()).isTrue(); assertThat(fixture.snapshot()).isEqualTo(committedCreate);
        assertThatThrownBy(() -> fixture.responseLossService().cancel(new CancelCommand(recovered.task().taskId(), "lost-reference", "lost-cancel"), fixture.caller())).hasMessage("SERVICE_UNAVAILABLE");
        String committedCancel = fixture.snapshot(); fixture.restart();
        assertThat(cancel(recovered.task().taskId(), "lost-reference", "lost-cancel").status()).isEqualTo("CANCELLED");
        assertThat(fixture.snapshot()).isEqualTo(committedCancel); assertThat(fixture.cipher.seals).hasValue(0); assertThat(fixture.cipher.opens).hasValue(0);
    }
    @Test void rejectsSameKeyChangedReferenceBeforeTerminalStateClassification() throws Exception {
        String taskId = fixture.create("create", "123456").task().taskId(); cancel(taskId, null, "cancel");
        String before = fixture.snapshot();
        for (String reference : List.of("ref", " ref ")) assertThatThrownBy(() -> cancel(taskId, reference, "cancel")).hasMessage("OUTBOUND_TASK_CONFLICT");
        assertThat(fixture.snapshot()).isEqualTo(before);
    }
    @Test void rejectsDifferentKeyOnAlreadyAssociatedCancellation() throws Exception {
        String taskId = fixture.create("create", "123456").task().taskId(); cancel(taskId, "ref", "cancel"); String before = fixture.snapshot();
        assertThatThrownBy(() -> cancel(taskId, "ref", "different")).hasMessage("OUTBOUND_TASK_CONFLICT"); assertThat(fixture.snapshot()).isEqualTo(before);
    }
    @Test void rejectsCancelKeyAssociatedWithAnotherOwnedTask() throws Exception {
        String first = fixture.create("first", "123456").task().taskId(); cancel(first, null, "cancel");
        String second = fixture.create("second", "654321").task().taskId(); String before = fixture.snapshot();
        assertThatThrownBy(() -> cancel(second, null, "cancel")).hasMessage("OUTBOUND_TASK_CONFLICT"); assertThat(fixture.snapshot()).isEqualTo(before);
    }
    @Test void concealsMissingForeignAndOtherWorkspaceTasksBeforeKeyLookup() throws Exception {
        String taskId = fixture.create("create", "123456").task().taskId(); cancel(taskId, null, "cancel"); String before = fixture.snapshot();
        for (Caller caller : List.of(new Caller(fixture.other, "WEB", "PERSONAL", null), fixture.organizationCaller()))
            assertThatThrownBy(() -> fixture.service.cancel(new CancelCommand(taskId, null, "cancel"), caller)).hasMessage("NOT_FOUND");
        assertThatThrownBy(() -> cancel("missing", null, "cancel")).hasMessage("NOT_FOUND");
        for (String invalid : List.of(".", "..", "legacy%task", "legacy;task", "旧任务", "a/b"))
            assertThatThrownBy(() -> cancel(invalid, null, " ")).hasMessage("NOT_FOUND");
        assertThat(fixture.snapshot()).isEqualTo(before);
        for (String stored : List.of("legacy task", "legacy;task", "legacy%task", "旧任务", ".", "..")) {
            fixture.reset(); fixture.insertLegacy(stored, "PENDING", Instant.now().plusSeconds(30)); String original = fixture.snapshot();
            assertThatThrownBy(() -> cancel(stored, null, "key")).hasMessage("NOT_FOUND"); assertThat(fixture.snapshot()).isEqualTo(original);
        }
    }
    @Test void rejectsClaimedReplacedCompletedFailedAndLegacyNullCancelledTasks() throws Exception {
        for (String state : List.of("CLAIMED", "REPLACED", "COMPLETED", "FAILED", "EXPIRED", "CANCELLED", "REJECTED")) {
            fixture.reset(); fixture.insertLegacy("legacy-task-id", state, Instant.now().plusSeconds(30)); String before = fixture.snapshot();
            assertThatThrownBy(() -> cancel("legacy-task-id", null, "cancel")).hasMessage("OUTBOUND_TASK_NOT_CANCELLABLE");
            assertThat(fixture.snapshot()).isEqualTo(before); assertThat(fixture.cipher.opens).hasValue(0); assertThat(fixture.cipher.seals).hasValue(0);
        }
    }
    @Test void expiresOverduePendingWithoutStoringCancelAssociation() throws Exception {
        fixture.insertLegacy("legacy-task-id", "PENDING", Instant.now().minusSeconds(1));
        assertThatThrownBy(() -> cancel("legacy-task-id", null, "cancel")).hasMessage("OUTBOUND_TASK_NOT_CANCELLABLE");
        assertThat(taskColumn("status")).isEqualTo("EXPIRED"); assertThat(taskColumn("reason_code")).isEqualTo("TASK_EXPIRED");
        assertThat(taskColumn("revision")).isEqualTo("2"); assertThat(taskColumn("cancel_idempotency_key IS NULL AND cancel_request_fingerprint IS NULL")).isEqualTo("t");
        assertThat(fixture.count("platform.outbox_event")).isZero();
        String before = fixture.snapshot(); assertThatThrownBy(() -> cancel("legacy-task-id", null, "cancel")).hasMessage("OUTBOUND_TASK_NOT_CANCELLABLE"); assertThat(fixture.snapshot()).isEqualTo(before);
    }
    @Test void serializesSameAndDifferentIdentityConcurrentCancellations() throws Exception {
        for (boolean same : List.of(true, false)) {
            fixture.reset(); String taskId = fixture.create("create", "123456").task().taskId();
            try (var blocker = fixture.admin(); var executor = Executors.newVirtualThreadPerTaskExecutor()) {
                blocker.setAutoCommit(false);
                execute(blocker, "SELECT pg_advisory_xact_lock(pg_catalog.hashtextextended(?,0))", "ivr.caller:" + fixture.hmac);
                var ready = new CountDownLatch(2); var gate = new CountDownLatch(1);
                var futures = new ArrayList<Future<String>>();
                try {
                    for (String key : List.of("cancel", same ? "cancel" : "different")) futures.add(executor.submit(() -> {
                        ready.countDown(); if (!gate.await(2, TimeUnit.SECONDS)) throw new AssertionError("gate timeout");
                        try { return cancel(taskId, null, key).status(); }
                        catch (com.onecall.core.ivr.customeroutboundtask.OutboundCallTaskException failure) { return failure.code().name(); }
                    }));
                    assertThat(ready.await(2, TimeUnit.SECONDS)).isTrue(); gate.countDown(); fixture.awaitBlocked(); blocker.commit();
                    var results = new ArrayList<String>(); for (var future : futures) results.add(future.get(5, TimeUnit.SECONDS));
                    assertThat(results).containsExactlyInAnyOrder("CANCELLED", same ? "CANCELLED" : "OUTBOUND_TASK_CONFLICT");
                } finally { gate.countDown(); blocker.rollback(); for (var future : futures) future.cancel(true); }
            }
            assertThat(taskColumn("revision")).isEqualTo("2"); assertThat(fixture.count("platform.outbox_event")).isEqualTo(2);
        }
        crossTaskUniqueRace();
        cancelAgainstOtherWriter(false); cancelAgainstOtherWriter(true);
    }
    private void crossTaskUniqueRace() throws Exception {
        fixture.reset(); String first = fixture.create("first", "123456").task().taskId();
        UUID binding = fixture.secondBinding();
        String second = fixture.service.create(new CreateCommand(binding, "654321", null, null, "second"), fixture.caller()).task().taskId();
        String untouched = fixture.nonTaskSnapshot();
        try (var blocker = fixture.admin(); var executor = Executors.newVirtualThreadPerTaskExecutor()) {
            execute(blocker, "CREATE FUNCTION public.pa50_cancel_gate() RETURNS trigger LANGUAGE plpgsql AS $f$ BEGIN PERFORM pg_advisory_xact_lock(pg_catalog.hashtextextended('pa50.cancel.publish',0)); RETURN NEW; END $f$");
            execute(blocker, "CREATE TRIGGER pa50_cancel_gate BEFORE INSERT ON platform.outbox_event FOR EACH ROW WHEN (NEW.event_type='TASK_CANCELLED') EXECUTE FUNCTION public.pa50_cancel_gate()");
            blocker.setAutoCommit(false); execute(blocker, "SELECT pg_advisory_xact_lock(pg_catalog.hashtextextended('pa50.cancel.publish',0))");
            var winner = executor.submit(() -> cancel(first, null, "shared-cancel"));
            Future<?> loser = null;
            try {
                fixture.awaitBlocked();
                loser = executor.submit(() -> assertThatThrownBy(() -> cancel(second, null, "shared-cancel")).hasMessage("OUTBOUND_TASK_CONFLICT"));
                long deadline = System.nanoTime() + TimeUnit.SECONDS.toNanos(2);
                while (!one(blocker, "SELECT count(*) FROM pg_stat_activity WHERE usename='" + fixture.login + "' AND wait_event_type='Lock'").equals("2")) assertThat(System.nanoTime()).isLessThan(deadline);
                assertThat(one(blocker, "SELECT count(*) FROM pg_stat_activity activity WHERE usename='" + fixture.login + "' AND wait_event_type='Lock' AND cardinality(pg_blocking_pids(activity.pid)) > 0")).isEqualTo("2");
                blocker.commit(); assertThat(winner.get(5, TimeUnit.SECONDS).status()).isEqualTo("CANCELLED"); loser.get(5, TimeUnit.SECONDS);
            } finally {
                blocker.rollback(); winner.cancel(true); if (loser != null) loser.cancel(true);
                blocker.setAutoCommit(true); execute(blocker, "DROP TRIGGER pa50_cancel_gate ON platform.outbox_event"); execute(blocker, "DROP FUNCTION public.pa50_cancel_gate()");
            }
        }
        assertThat(fixture.nonTaskSnapshot()).isEqualTo(untouched);
        try (var connection = fixture.admin()) {
            assertThat(one(connection, "SELECT count(*) FROM ivr.outbound_call_task WHERE status='CANCELLED' AND revision=2 AND cancel_idempotency_key='shared-cancel'")).isEqualTo("1");
            assertThat(one(connection, "SELECT count(*) FROM ivr.outbound_call_task WHERE status='PENDING' AND revision=1 AND cancel_idempotency_key IS NULL AND cancel_request_fingerprint IS NULL")).isEqualTo("1");
            assertThat(one(connection, "SELECT count(*) FROM platform.outbox_event WHERE event_type='TASK_CANCELLED'")).isEqualTo("1");
        }
    }
    private void cancelAgainstOtherWriter(boolean claim) throws Exception {
        fixture.reset(); String taskId = fixture.create("create", "123456").task().taskId();
        if (claim) fixture.call("ENDED", true);
        String untouched = fixture.nonTaskSnapshot();
        try (var blocker = fixture.admin(); var executor = Executors.newVirtualThreadPerTaskExecutor()) {
            blocker.setAutoCommit(false); execute(blocker, "SELECT pg_advisory_xact_lock(pg_catalog.hashtextextended(?,0))", "ivr.caller:" + fixture.hmac);
            var cancellation = executor.submit(() -> {
                try { return cancel(taskId, null, "cancel").status(); }
                catch (com.onecall.core.ivr.customeroutboundtask.OutboundCallTaskException failure) { return failure.code().name(); }
            });
            var writer = executor.submit(() -> {
                if (!claim) return fixture.create("replacement", "654321").task().status();
                try (var connection = fixture.runtime()) {
                    connection.setAutoCommit(false);
                    try {
                        execute(connection, "SET LOCAL ROLE ivr_role");
                        for (String lock : List.of("ivr.caller:" + fixture.hmac, "subject_number.number:" + fixture.hmac, "subject_number.subject:" + fixture.subject))
                            execute(connection, "SELECT pg_advisory_xact_lock(pg_catalog.hashtextextended(?,0))", lock);
                        execute(connection, "SET LOCAL ROLE activation_consent_role"); execute(connection, "SELECT id FROM activation_consent.service_activation WHERE subject_id=? FOR UPDATE", fixture.subject);
                        execute(connection, "SET LOCAL ROLE ivr_role");
                        execute(connection, "UPDATE ivr.outbound_call_task SET status='CLAIMED',claimed_call_id=(SELECT call_id FROM ivr.call_record LIMIT 1),claimed_at=clock_timestamp(),updated_at=clock_timestamp(),revision=revision+1 WHERE task_id=? AND status='PENDING' AND expires_at>clock_timestamp()", taskId);
                        connection.commit(); return "CLAIMED";
                    } catch (Exception failure) { connection.rollback(); throw failure; }
                }
            });
            try {
                fixture.awaitBlocked(); blocker.commit();
                String result = cancellation.get(5, TimeUnit.SECONDS); assertThat(writer.get(5, TimeUnit.SECONDS)).isEqualTo(claim ? "CLAIMED" : "PENDING");
                assertThat(result).isIn("CANCELLED", "OUTBOUND_TASK_NOT_CANCELLABLE");
                try (var connection = fixture.admin()) {
                    assertThat(one(connection, "SELECT status FROM ivr.outbound_call_task WHERE task_id='" + taskId + "'"))
                            .isEqualTo(result.equals("CANCELLED") ? "CANCELLED" : claim ? "CLAIMED" : "REPLACED");
                    assertThat(one(connection, "SELECT count(*) FROM platform.outbox_event WHERE event_type='TASK_CANCELLED'"))
                            .isEqualTo(result.equals("CANCELLED") ? "1" : "0");
                }
            } finally { blocker.rollback(); cancellation.cancel(true); writer.cancel(true); }
        }
        assertThat(fixture.nonTaskSnapshot()).isEqualTo(untouched);
    }
    @Test void rollsBackCancellationPairStatusAndFactOnOutboxOrPostUpdateFault() throws Exception {
        for (String point : List.of("update", "outbox", "after-outbox", "dedupe", "permission")) {
            fixture.reset(); String taskId = fixture.create("create", "123456").task().taskId(); String before = fixture.snapshot();
            String table = point.equals("update") ? "ivr.outbound_call_task" : "platform.outbox_event";
            String operation = point.equals("update") ? "UPDATE" : "INSERT";
            String timing = point.equals("outbox") ? "BEFORE" : "AFTER";
            try (var connection = fixture.admin()) {
                execute(connection, "CREATE FUNCTION public.pa50_cancel_fault() RETURNS trigger LANGUAGE plpgsql AS $f$ BEGIN RAISE EXCEPTION '" + (point.equals("dedupe") ? "OUTBOX_DEDUPE_CONFLICT" : "TEST_CANCEL_FAULT") + "' USING ERRCODE='" + (point.equals("permission") ? "42501" : "P0001") + "'; END $f$");
                execute(connection, "CREATE TRIGGER pa50_cancel_fault " + timing + " " + operation + " ON " + table + " FOR EACH ROW EXECUTE FUNCTION public.pa50_cancel_fault()");
            }
            try {
                assertThatThrownBy(() -> cancel(taskId, null, "cancel")).hasMessage(point.equals("dedupe") ? "OUTBOUND_TASK_CONFLICT" : "SERVICE_UNAVAILABLE");
                assertThat(fixture.snapshot()).isEqualTo(before);
            } finally {
                try (var connection = fixture.admin()) { execute(connection, "DROP TRIGGER pa50_cancel_fault ON " + table); execute(connection, "DROP FUNCTION public.pa50_cancel_fault()"); }
            }
            assertThat(cancel(taskId, null, "cancel").status()).isEqualTo("CANCELLED");
        }
    }
    @Test void doesNotCancelAtExactDeadlineOrAfterLockWaitCrossesDeadline() throws Exception {
        fixture.insertLegacy("legacy-task-id", "PENDING", Instant.now().plusSeconds(30));
        try (var connection = fixture.admin()) {
            assertThat(one(connection, "WITH decision AS (SELECT expires_at AS at FROM ivr.outbound_call_task WHERE task_id='legacy-task-id'), changed AS (UPDATE ivr.outbound_call_task task SET status='CANCELLED',reason_code='TASK_CANCELLED',terminal_at=decision.at,updated_at=decision.at,revision=task.revision+1,cancel_idempotency_key='cancel',cancel_request_fingerprint=repeat('a',64) FROM decision WHERE task.task_id='legacy-task-id' AND task.status='PENDING' AND task.expires_at>decision.at AND task.cancel_idempotency_key IS NULL AND task.cancel_request_fingerprint IS NULL RETURNING task.id) SELECT count(*) FROM changed")).isEqualTo("0");
            assertThat(one(connection, "WITH decision AS (SELECT expires_at AS at FROM ivr.outbound_call_task WHERE task_id='legacy-task-id'), changed AS (UPDATE ivr.outbound_call_task task SET status='EXPIRED',reason_code='TASK_EXPIRED',terminal_at=decision.at,updated_at=decision.at,revision=task.revision+1 FROM decision WHERE task.task_id='legacy-task-id' AND task.status='PENDING' AND task.expires_at<=decision.at RETURNING task.id) SELECT count(*) FROM changed")).isEqualTo("1");
        }
        fixture.reset();
        try (var blocker = fixture.admin(); var executor = Executors.newVirtualThreadPerTaskExecutor()) {
            blocker.setAutoCommit(false); execute(blocker, "SELECT pg_advisory_xact_lock(pg_catalog.hashtextextended(?,0))", "ivr.caller:" + fixture.hmac);
            fixture.insertLegacy("legacy-task-id", "PENDING", Instant.now().plusMillis(100));
            var future = executor.submit(() -> { assertThatThrownBy(() -> cancel("legacy-task-id", null, "cancel")).hasMessage("OUTBOUND_TASK_NOT_CANCELLABLE"); });
            try {
                fixture.awaitBlocked();
                long deadline = System.nanoTime() + TimeUnit.SECONDS.toNanos(2);
                while (one(blocker, "SELECT (clock_timestamp()>=expires_at)::text FROM ivr.outbound_call_task").equals("false")) assertThat(System.nanoTime()).isLessThan(deadline);
                blocker.commit(); future.get(5, TimeUnit.SECONDS);
            } finally { blocker.rollback(); future.cancel(true); }
        }
        assertThat(taskColumn("status")).isEqualTo("EXPIRED"); assertThat(fixture.count("platform.outbox_event")).isZero();
    }
    @Test void keepsCreateAndCancelNamespacesSeparateAndPreservesFrozenProjection() throws Exception {
        fixture.insertLegacy("legacy-task-id", "PENDING", Instant.now().plusSeconds(30), "same-key");
        String internal = taskColumn("id"), expiry = taskColumn("expires_at"), fingerprint = taskColumn("request_fingerprint");
        var first = cancel("legacy-task-id", null, "same-key"); String before = fixture.snapshot(); fixture.restart();
        assertThat(cancel("legacy-task-id", null, "same-key").status()).isEqualTo("CANCELLED");
        assertThat(fixture.create("same-key", "123-456").task().status()).isEqualTo("CANCELLED");
        assertThat(fixture.snapshot()).isEqualTo(before); assertThat(taskColumn("request_fingerprint")).isEqualTo(fingerprint); assertThat(taskColumn("expires_at")).isEqualTo(expiry);
        assertThat(first.taskId()).isEqualTo("legacy-task-id"); assertThat(internal).isNotEqualTo("legacy-task-id");
        try (var connection = fixture.admin()) { assertThat(one(connection, "SELECT aggregate_id::text FROM platform.outbox_event WHERE event_type='TASK_CANCELLED'")).isEqualTo(internal); }
        assertThat(fixture.cipher.opens).hasValue(0); assertThat(fixture.cipher.seals).hasValue(0);
    }
}
