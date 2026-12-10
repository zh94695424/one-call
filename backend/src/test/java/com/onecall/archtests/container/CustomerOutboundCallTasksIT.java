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
        // V005 accepts these stored IDs; transport admission must never address or rewrite them.
        for (String storedId : List.of("legacy task", "legacy;task", "legacy%task", "旧任务", ".", "..")) {
            fixture.reset();
            fixture.insertLegacy(storedId, "PENDING", Instant.now().plusSeconds(30));
            try (var connection = fixture.admin()) {
                assertThat(one(connection, "SELECT task_id FROM ivr.outbound_call_task")).isEqualTo(storedId);
            }
            String storedBefore = fixture.snapshot();
            var requests = new LinkedHashSet<>(List.of(storedId, "legacy-task-id", "legacytask", "legacy_task", "absent",
                    storedId.replace(" ", "%20").replace(";", "%3B"),
                    storedId.replace("%", "%25"),
                    java.net.URLEncoder.encode(storedId, java.nio.charset.StandardCharsets.UTF_8)));
            for (String request : requests) {
                assertThatThrownBy(() -> fixture.service.get(request, fixture.caller()))
                        .as("stored ID %s requested as %s", storedId, request).hasMessage("NOT_FOUND");
                assertThat(fixture.snapshot()).as("task and Outbox unchanged for %s", request).isEqualTo(storedBefore);
            }
            assertThat(fixture.count("ivr.outbound_call_task")).isEqualTo(1);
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
}
