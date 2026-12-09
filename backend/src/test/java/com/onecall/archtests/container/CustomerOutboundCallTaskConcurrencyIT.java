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
        assertThatThrownBy(() -> fixture.create("new-key", "654321")).hasMessage("OUTBOUND_TASK_CONFLICT"); assertThat(fixture.snapshot()).isEqualTo(before);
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
