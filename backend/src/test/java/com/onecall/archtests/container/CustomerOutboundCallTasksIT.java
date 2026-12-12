package com.onecall.archtests.container;

import static org.assertj.core.api.Assertions.*;
import static com.onecall.archtests.container.CustomerBusinessNumbersFixture.execute;
import static com.onecall.archtests.container.CustomerBusinessNumbersFixture.one;
import java.time.Instant;
import java.util.*;
import org.junit.jupiter.api.*;

@TestInstance(TestInstance.Lifecycle.PER_CLASS)
class CustomerOutboundCallTasksIT {
    final CustomerOutboundCallTaskFixture fixture = new CustomerOutboundCallTaskFixture();
    @BeforeAll void start() throws Exception { fixture.start(); }
    @AfterAll void stop() { fixture.close(); }
    @BeforeEach void reset() throws Exception { fixture.reset(); }
    @Test void createsPersonalTaskWithExactFrozenTtlAndCreatedOutbox() throws Exception {
        var result = fixture.create("key", "+12345678901"); assertThat(result.replayed()).isFalse();
        assertThat(UUID.fromString(result.task().taskId()).version()).isEqualTo(4); assertThat(result.task().ttlSeconds()).isEqualTo(30);
        assertThat(result.task().maskedCallee()).isEqualTo("+123******01"); assertThat(fixture.count("ivr.outbound_call_task")).isEqualTo(1); assertThat(fixture.count("platform.outbox_event")).isEqualTo(1);
        try (var connection = fixture.admin()) {
            assertThat(one(connection, "SELECT extract(epoch FROM expires_at-created_at)::int FROM ivr.outbound_call_task")).isEqualTo("30");
            assertThat(one(connection, "SELECT event_type||'|'||aggregate_type||'|'||dedupe_key FROM platform.outbox_event")).isEqualTo("TASK_CREATED|OUTBOUND_CALL_TASK|outbound_task:" + result.task().taskId() + ":created");
            String payload = one(connection, "SELECT payload_redacted::text FROM platform.outbox_event");
            assertThat(payload).doesNotContain("callee", "key", "hmac", "masked", "fingerprint");
            var node = tools.jackson.databind.json.JsonMapper.builder().build().readTree(payload);
            assertThat(node.properties().stream().map(Map.Entry::getKey)).containsExactlyInAnyOrder("taskId", "callerBindingId", "subjectId", "ownerAccountId", "ownerOrganizationId", "createdByAccountId", "businessType", "expiresAt", "createdAt");
        }
    }
    @Test void createsOrganizationTaskOnlyWithCurrentMemberAndOwnedBinding() throws Exception {
        fixture.organizationBinding();
        var result = fixture.service.create(fixture.command("org", "123456"), fixture.organizationCaller()); assertThat(result.replayed()).isFalse();
        assertThatThrownBy(() -> fixture.service.get(result.task().taskId(), fixture.caller())).hasMessage("NOT_FOUND");
        try (var connection = fixture.admin()) { execute(connection, "UPDATE organization_access.organization_membership SET status='REVOKED' WHERE organization_id=?", fixture.organization); }
        assertThatThrownBy(() -> fixture.service.create(fixture.command("org", "123456"), fixture.organizationCaller())).hasMessage("FORBIDDEN");
    }
    @Test void rejectsRevokedBindingAndInactiveActivationButAllowsOpenRiskBeforeReplay() throws Exception {
        try (var connection = fixture.admin()) { execute(connection, "UPDATE subject_number.caller_number_binding SET status='RETIRED' WHERE id=?", fixture.binding); }
        assertThatThrownBy(() -> fixture.create("key", "123456")).hasMessage("FORBIDDEN");
        try (var connection = fixture.admin()) { execute(connection, "UPDATE subject_number.caller_number_binding SET status='ACTIVE' WHERE id=?", fixture.binding); execute(connection, "UPDATE activation_consent.service_activation SET status='INACTIVE' WHERE subject_id=?", fixture.subject); }
        assertThatThrownBy(() -> fixture.create("key", "123456")).hasMessage("ACTIVATION_NOT_ACTIVE");
        try (var connection = fixture.admin()) {
            execute(connection, "UPDATE activation_consent.service_activation SET status='ACTIVE' WHERE subject_id=?", fixture.subject);
            execute(connection, "INSERT INTO subject_number.subject_risk_state(id,caller_number_binding_id,risk_type,state,source) VALUES (?,?,'MANUAL_REVIEW','OPEN','OPERATIONS')", UUID.randomUUID(), fixture.binding);
        }
        assertThat(fixture.create("key", "123456").replayed()).isFalse(); assertThat(fixture.create("key", "123-456").replayed()).isTrue();
    }
    @Test void rejectsActiveAndUnknownCallForCallerOrSubjectBeforeReplay() throws Exception {
        for (String status : List.of("ACTIVE", "UNKNOWN")) for (boolean sameCaller : List.of(true, false)) {
            fixture.reset(); fixture.create("key", "123456"); fixture.call(status, sameCaller);
            String before = fixture.snapshot(); assertThatThrownBy(() -> fixture.create("key", "123456")).hasMessage("OUTBOUND_CALL_IN_PROGRESS"); assertThat(fixture.snapshot()).isEqualTo(before);
        }
    }
    @Test void replaysSameKeyAfterRestartWithNoTaskOrOutboxMutation() throws Exception {
        var first = fixture.create("key", "123456"); String before = fixture.snapshot(); fixture.restart();
        var replay = fixture.create("key", "123-456"); assertThat(replay.replayed()).isTrue(); assertThat(replay.task().taskId()).isEqualTo(first.task().taskId()); assertThat(replay.task().expiresAt()).isEqualTo(first.task().expiresAt());
        assertThat(fixture.snapshot()).isEqualTo(before); assertThat(fixture.cipher.seals).hasValue(0); assertThat(fixture.cipher.opens).hasValue(0);
    }
    @Test void rejectsChangedFingerprintAndConcealsOtherWorkspaceCreateIdentity() throws Exception {
        fixture.create("key", "123456"); String before = fixture.snapshot();
        assertThatThrownBy(() -> fixture.create("key", "654321")).hasMessage("OUTBOUND_TASK_CONFLICT");
        assertThatThrownBy(() -> fixture.create("fresh", "123456")).hasMessage("OUTBOUND_TASK_CONFLICT");
        assertThatThrownBy(() -> fixture.service.create(fixture.command("key", "123456"), fixture.organizationCaller())).hasMessage("FORBIDDEN");
        assertThat(fixture.snapshot()).isEqualTo(before);
    }
    @Test void readsOnlyExplicitCreatorWorkspaceTaskIncludingLegacyOpaqueId() throws Exception {
        fixture.insertLegacy("legacy-task-id", "PENDING", Instant.now().plusSeconds(30));
        String before = fixture.snapshot();
        assertThat(fixture.service.get("legacy-task-id", fixture.caller()).taskId()).isEqualTo("legacy-task-id");
        assertThat(fixture.snapshot()).isEqualTo(before);
        var foreign = new com.onecall.core.ivr.customeroutboundtask.CustomerOutboundCallTaskService.Caller(fixture.other, "WEB", "PERSONAL", null);
        assertThatThrownBy(() -> fixture.service.get("legacy-task-id", foreign)).hasMessage("NOT_FOUND");
        assertThatThrownBy(() -> fixture.service.get("absent", fixture.caller())).hasMessage("NOT_FOUND");
        for (String taskId : List.of(".", "..", "legacy%2Dtask-id", "legacy-task-id;x=1", "旧任务")) {
            assertThatThrownBy(() -> fixture.service.get(taskId, fixture.caller())).hasMessage("NOT_FOUND");
            assertThat(fixture.snapshot()).isEqualTo(before);
        }
        assertThat(fixture.snapshot()).isEqualTo(before);
        assertThat(fixture.cipher.opens).hasValue(0); assertThat(fixture.count("platform.outbox_event")).isZero();
        // V005 accepts these stored IDs; transport admission must never address, rewrite or alias them to a readable task.
        for (String storedId : List.of("legacy task", "legacy;task", "legacy%task", "旧任务", ".", "..")) {
            fixture.reset();
            // Terminal status avoids the live-caller unique index; the creator's keys must also differ.
            fixture.insertLegacy("legacy-task-id", "CANCELLED", Instant.now().minusSeconds(1), "safe-legacy-key");
            fixture.insertLegacy(storedId, "PENDING", Instant.now().plusSeconds(30));
            String storedIdHex = java.util.HexFormat.of().formatHex(storedId.getBytes(java.nio.charset.StandardCharsets.UTF_8));
            try (var connection = fixture.admin()) {
                assertThat(one(connection, "SELECT encode(convert_to(task_id,'UTF8'),'hex') FROM ivr.outbound_call_task WHERE idempotency_key='legacy-key'"))
                        .isEqualTo(storedIdHex);
            }
            String storedBefore = fixture.snapshot();
            var safeTask = fixture.service.get("legacy-task-id", fixture.caller());
            assertThat(safeTask.taskId()).isEqualTo("legacy-task-id");
            assertThat(safeTask.status()).isEqualTo("CANCELLED");
            assertThat(fixture.snapshot()).isEqualTo(storedBefore);
            assertThat(fixture.count("ivr.outbound_call_task")).isEqualTo(2);
            assertThat(fixture.count("platform.outbox_event")).isZero();
            assertThat(fixture.cipher.opens).hasValue(0);
            var requests = new LinkedHashSet<>(List.of(storedId, "legacytask", "legacy_task", "legacy%2Dtask-id", "absent",
                    storedId.replace(" ", "%20").replace(";", "%3B"),
                    storedId.replace("%", "%25"),
                    storedId.replace(".", "%2E"),
                    java.net.URLEncoder.encode(storedId, java.nio.charset.StandardCharsets.UTF_8)));
            for (String request : requests) {
                String requestBefore = fixture.snapshot();
                assertThat(requestBefore).isEqualTo(storedBefore);
                assertThatThrownBy(() -> fixture.service.get(request, fixture.caller()))
                        .as("stored ID %s requested as %s must not return safe task %s", storedId, request, safeTask.taskId())
                        .hasMessage("NOT_FOUND");
                assertThat(fixture.snapshot()).as("both full rows, revisions and Outbox unchanged for %s", request).isEqualTo(requestBefore);
                try (var connection = fixture.admin()) {
                    assertThat(one(connection, "SELECT encode(convert_to(task_id,'UTF8'),'hex') FROM ivr.outbound_call_task WHERE idempotency_key='legacy-key'"))
                            .isEqualTo(storedIdHex);
                }
                String safeReadBefore = fixture.snapshot();
                assertThat(safeReadBefore).isEqualTo(storedBefore);
                var repeatedSafeTask = fixture.service.get("legacy-task-id", fixture.caller());
                assertThat(repeatedSafeTask.taskId()).isEqualTo(safeTask.taskId());
                assertThat(repeatedSafeTask.status()).isEqualTo(safeTask.status());
                assertThat(repeatedSafeTask.maskedCaller()).isEqualTo(safeTask.maskedCaller());
                assertThat(repeatedSafeTask.maskedCallee()).isEqualTo(safeTask.maskedCallee());
                assertThat(repeatedSafeTask.accessNumberMasked()).isEqualTo(safeTask.accessNumberMasked());
                assertThat(repeatedSafeTask.ttlSeconds()).isEqualTo(safeTask.ttlSeconds());
                assertThat(repeatedSafeTask.expiresAt()).isEqualTo(safeTask.expiresAt());
                assertThat(repeatedSafeTask.reasonCode()).isEqualTo(safeTask.reasonCode());
                assertThat(fixture.snapshot()).isEqualTo(safeReadBefore);
                assertThat(fixture.count("ivr.outbound_call_task")).isEqualTo(2);
                assertThat(fixture.count("platform.outbox_event")).isZero();
                assertThat(fixture.cipher.opens).hasValue(0);
            }
            assertThat(fixture.count("ivr.outbound_call_task")).isEqualTo(2);
            assertThat(fixture.count("platform.outbox_event")).isZero();
            assertThat(fixture.cipher.opens).hasValue(0);
        }
    }
    @Test void projectsOverduePendingAtEqualityWithoutWriteOrClaimedExpiry() throws Exception {
        fixture.insertLegacy("legacy-task-id", "PENDING", Instant.now().minusSeconds(1)); String before = fixture.snapshot();
        var expired = fixture.service.get("legacy-task-id", fixture.caller()); assertThat(expired.status()).isEqualTo("EXPIRED"); assertThat(expired.reasonCode()).isEqualTo("TASK_EXPIRED"); assertThat(fixture.snapshot()).isEqualTo(before);
        fixture.reset(); fixture.insertLegacy("legacy-task-id", "CLAIMED", Instant.now().minusSeconds(1));
        assertThat(fixture.service.get("legacy-task-id", fixture.caller()).status()).isEqualTo("CLAIMED");
    }

    @Test void replacesChangedCalleeWithExactOldAndNewOutboxPayloads() throws Exception {
        fixture.insertLegacy("legacy.old~opaque", "PENDING", Instant.now().plusSeconds(30));
        var result = fixture.create("replacement", "129956");
        assertThat(result.replayed()).isFalse(); assertThat(result.task().taskId()).isNotEqualTo("legacy.old~opaque");
        assertThat(fixture.cipher.opens).hasValue(1); // fresh envelope validation only; legacy envelope cannot open
        try (var c = fixture.admin()) {
            assertThat(one(c, "SELECT count(*) FROM ivr.outbound_call_task WHERE status='PENDING'")).isEqualTo("1");
            assertThat(one(c, "SELECT status||'|'||reason_code||'|'||revision FROM ivr.outbound_call_task WHERE task_id='legacy.old~opaque'")).isEqualTo("REPLACED|TASK_REPLACED|2");
            assertThat(one(c, "SELECT (old.terminal_at=new.created_at AND new.updated_at=new.created_at AND new.expires_at=new.created_at+interval '30 seconds' AND old.id<>new.id)::text FROM ivr.outbound_call_task old CROSS JOIN ivr.outbound_call_task new WHERE old.status='REPLACED' AND new.status='PENDING'")).isEqualTo("true");
            assertThat(one(c, "SELECT count(*) FROM platform.outbox_event e JOIN ivr.outbound_call_task t ON e.aggregate_id=t.id WHERE (t.status='REPLACED' AND e.event_type='TASK_REPLACED') OR (t.status='PENDING' AND e.event_type='TASK_CREATED')")).isEqualTo("2");
            var mapper = tools.jackson.databind.json.JsonMapper.builder().build();
            var old = mapper.readTree(one(c, "SELECT payload_redacted::text FROM platform.outbox_event WHERE event_type='TASK_REPLACED'"));
            assertThat(old.properties().stream().map(Map.Entry::getKey)).containsExactlyInAnyOrder("taskId", "newTaskId", "subjectId", "ownerAccountId", "ownerOrganizationId", "reasonCode", "terminalAt");
            assertThat(old.get("taskId").asText()).isEqualTo("legacy.old~opaque");
            assertThat(old.get("newTaskId").asText()).isEqualTo(result.task().taskId());
            assertThat(old.get("subjectId").asText()).isEqualTo(fixture.subject.toString());
            assertThat(old.get("ownerAccountId").asText()).isEqualTo(fixture.account.toString());
            assertThat(old.get("ownerOrganizationId").isNull()).isTrue();
            assertThat(old.get("reasonCode").asText()).isEqualTo("TASK_REPLACED");
            assertThat(Instant.parse(old.get("terminalAt").asText())).isEqualTo(Instant.parse(one(c, "SELECT to_char(terminal_at AT TIME ZONE 'UTC','YYYY-MM-DD\"T\"HH24:MI:SS.US\"Z\"') FROM ivr.outbound_call_task WHERE status='REPLACED'")));
            assertThat(one(c, "SELECT dedupe_key FROM platform.outbox_event WHERE event_type='TASK_REPLACED'")).isEqualTo("outbound_task:legacy.old~opaque:replaced:" + result.task().taskId());
            var created = mapper.readTree(one(c, "SELECT payload_redacted::text FROM platform.outbox_event WHERE event_type='TASK_CREATED'"));
            assertThat(created.properties().stream().map(Map.Entry::getKey)).containsExactlyInAnyOrder("taskId", "callerBindingId", "subjectId", "ownerAccountId", "ownerOrganizationId", "createdByAccountId", "businessType", "expiresAt", "createdAt");
            assertThat(created.get("taskId").asText()).isEqualTo(result.task().taskId());
            assertThat(created.get("callerBindingId").asText()).isEqualTo(fixture.binding.toString());
            assertThat(created.get("subjectId").asText()).isEqualTo(fixture.subject.toString());
            assertThat(created.get("ownerAccountId").asText()).isEqualTo(fixture.account.toString());
            assertThat(created.get("ownerOrganizationId").isNull()).isTrue();
            assertThat(created.get("createdByAccountId").asText()).isEqualTo(fixture.account.toString());
            assertThat(created.get("businessType").asText()).isEqualTo("EVIDENCE_CALL");
            assertThat(Instant.parse(created.get("expiresAt").asText())).isEqualTo(result.task().expiresAt());
            assertThat(created.get("createdAt").asText()).isEqualTo(old.get("terminalAt").asText());
            assertThat(one(c, "SELECT dedupe_key FROM platform.outbox_event WHERE event_type='TASK_CREATED'")).isEqualTo("outbound_task:" + result.task().taskId() + ":created");
        }
    }
    @Test void rejectsEquivalentFreshKeyAndForeignOrClaimedReplacement() throws Exception {
        for (String variant : List.of("equivalent", "metadata", "claimed", "creator", "workspace", "binding", "subject")) {
            fixture.reset();
            var creator = variant.equals("creator") ? new com.onecall.core.ivr.customeroutboundtask.CustomerOutboundCallTaskService.Caller(fixture.other, "WEB", "PERSONAL", null)
                    : variant.equals("workspace") ? fixture.organizationCaller() : fixture.caller();
            UUID oldBinding = fixture.binding, oldSubject = fixture.subject;
            if (Set.of("binding", "subject").contains(variant)) {
                oldBinding = UUID.randomUUID(); oldSubject = variant.equals("subject") ? UUID.randomUUID() : fixture.subject;
                try (var c = fixture.admin()) {
                    if (variant.equals("subject")) execute(c, "INSERT INTO subject_number.business_subject(id,owner_account_id,source) VALUES (?,?,'WEB')", oldSubject, fixture.account);
                    execute(c, "INSERT INTO subject_number.caller_number_binding(id,subject_id,number_type,number_ciphertext,number_hmac,number_masked,status) VALUES (?,?,'MOBILE','v1.fixture.AAAA',?,'123***45','RETIRED')", oldBinding, oldSubject, variant.equals("binding") ? "b".repeat(64) : fixture.hmac);
                }
            }
            fixture.insertLegacy("old", variant.equals("claimed") ? "CLAIMED" : "PENDING", Instant.now().plusSeconds(30), "old", oldBinding, oldSubject, fixture.hmac, creator);
            String before = fixture.snapshot();
            var command = new com.onecall.core.ivr.customeroutboundtask.CustomerOutboundCallTaskService.CreateCommand(fixture.binding, Set.of("equivalent", "metadata").contains(variant) ? "123-456" : "654321", "EVIDENCE_CALL", variant.equals("metadata") ? "changed" : null, "fresh");
            assertThatThrownBy(() -> fixture.service.create(command, fixture.caller())).hasMessage("OUTBOUND_TASK_CONFLICT");
            assertThat(fixture.snapshot()).isEqualTo(before); assertThat(fixture.cipher.opens).hasValue(0); assertThat(fixture.cipher.seals).hasValue(0);
        }
    }
    @Test void expiresStalePendingInsideFreshCreateWithoutExpiryEvent() throws Exception {
        for (boolean foreign : List.of(false, true)) {
            fixture.reset();
            var creator = foreign ? new com.onecall.core.ivr.customeroutboundtask.CustomerOutboundCallTaskService.Caller(fixture.other, "WEB", "ORGANIZATION", fixture.organization) : fixture.caller();
            UUID secondBinding = UUID.randomUUID(), secondSubject = UUID.randomUUID(), thirdBinding = UUID.randomUUID();
            try (var c = fixture.admin()) {
                execute(c, "INSERT INTO subject_number.business_subject(id,owner_account_id,source) VALUES (?,?,'WEB')", secondSubject, fixture.account);
                execute(c, "INSERT INTO subject_number.caller_number_binding(id,subject_id,number_type,number_ciphertext,number_hmac,number_masked,status) VALUES (?,?,'MOBILE','v1.fixture.AAAA',?,'123***45','RETIRED'),(?,?,'MOBILE','v1.fixture.AAAA',?,'123***45','RETIRED')", secondBinding, secondSubject, fixture.hmac, thirdBinding, fixture.subject, "b".repeat(64));
            }
            fixture.insertLegacy("stale-caller", "PENDING", Instant.now().minusSeconds(1), "stale1", secondBinding, secondSubject, fixture.hmac, creator);
            fixture.insertLegacy("stale-subject", "PENDING", Instant.now().minusSeconds(1), "stale2", thirdBinding, fixture.subject, "b".repeat(64), creator);
            var result = fixture.create("fresh", "654321");
            assertThat(result.task().status()).isEqualTo("PENDING"); assertThat(fixture.cipher.opens).hasValue(1);
            try (var c = fixture.admin()) {
                assertThat(one(c, "SELECT count(*) FROM ivr.outbound_call_task WHERE status='EXPIRED' AND reason_code='TASK_EXPIRED' AND terminal_at=updated_at AND revision=2")).isEqualTo("2");
                assertThat(one(c, "SELECT count(*) FROM platform.outbox_event WHERE event_type='TASK_CREATED'")).isEqualTo("1");
                assertThat(one(c, "SELECT count(*) FROM platform.outbox_event WHERE event_type<>'TASK_CREATED'")).isEqualTo("0");
            }
            if (foreign) assertThatThrownBy(() -> fixture.service.get("stale-caller", fixture.caller())).hasMessage("NOT_FOUND");
        }
    }
    @Test void rollsBackOldTerminationNewInsertAndEitherReplacementFactOnFault() throws Exception {
        for (String point : List.of("termination", "insert", "replaced", "created", "dedupe")) {
            fixture.reset(); fixture.insertLegacy("old", "PENDING", Instant.now().plusSeconds(30));
            String before = fixture.snapshot();
            String table = Set.of("termination", "insert").contains(point) ? "ivr.outbound_call_task" : "platform.outbox_event";
            String operation = point.equals("termination") ? "UPDATE" : "INSERT";
            String condition = point.equals("replaced") ? "NEW.event_type='TASK_REPLACED'" : Set.of("created", "dedupe").contains(point) ? "NEW.event_type='TASK_CREATED'" : "true";
            try (var c = fixture.admin()) {
                execute(c, "CREATE FUNCTION public.pa50_fault() RETURNS trigger LANGUAGE plpgsql AS $f$ BEGIN IF " + condition + " THEN RAISE EXCEPTION '" + (point.equals("dedupe") ? "OUTBOX_DEDUPE_CONFLICT" : "PA50_TEST_FAULT") + "' USING ERRCODE='P0001'; END IF; RETURN NEW; END $f$");
                execute(c, "CREATE TRIGGER pa50_fault AFTER " + operation + " ON " + table + " FOR EACH ROW EXECUTE FUNCTION public.pa50_fault()");
            }
            try {
                assertThatThrownBy(() -> fixture.create("replacement", "654321")).hasMessage(point.equals("dedupe") ? "OUTBOUND_TASK_CONFLICT" : "SERVICE_UNAVAILABLE");
                assertThat(fixture.snapshot()).isEqualTo(before);
            } finally { try (var c = fixture.admin()) { execute(c, "DROP TRIGGER pa50_fault ON " + table); execute(c, "DROP FUNCTION public.pa50_fault()"); } }
            assertThat(fixture.create("replacement", "654321").replayed()).isFalse();
            assertThat(fixture.count("platform.outbox_event")).isEqualTo(2);
        }
    }
}
