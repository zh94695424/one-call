package com.onecall.archtests.container;

import com.onecall.core.ivr.internal.callevent.*;
import com.onecall.core.ivr.internal.inboundresolve.*;
import java.util.*;
import java.util.concurrent.*;
import org.junit.jupiter.api.Test;
import static org.assertj.core.api.Assertions.*;

class IvrCallEventConcurrencyIT {
    private List<Object> race(IvrCallEventFixture fixture, Callable<?> first, Callable<?> second) throws Exception {
        var executor = Executors.newFixedThreadPool(2); var barrier = new CyclicBarrier(3);
        try (var connection = java.sql.DriverManager.getConnection(fixture.direct.inbound.database.url, fixture.direct.inbound.login, fixture.direct.inbound.password)) {
            connection.setAutoCommit(false);
            try (var statement = connection.createStatement()) {
                statement.execute("SET LOCAL ROLE ivr_role");
                statement.execute("SELECT pg_advisory_xact_lock(hashtextextended('ivr.caller:" + fixture.direct.inbound.hmac(fixture.direct.inbound.caller) + "',0))");
            }
            var futures = new ArrayList<Future<Object>>();
            for (Callable<?> action : List.of(first, second)) futures.add(executor.submit(() -> { barrier.await(5, TimeUnit.SECONDS); try { return action.call(); } catch (RuntimeException failure) { return failure; } }));
            barrier.await(5, TimeUnit.SECONDS);
            boolean waited = false; long deadline = System.nanoTime() + TimeUnit.SECONDS.toNanos(3);
            while (System.nanoTime() < deadline) {
                if (!fixture.sql("SELECT count(*) FROM pg_stat_activity WHERE wait_event_type='Lock' AND usename='" + fixture.direct.inbound.login + "'").equals("0")) { waited = true; break; }
                Thread.sleep(2);
            }
            connection.commit(); assertThat(waited).as("real PostgreSQL caller-lock wait").isTrue();
            return List.of(futures.get(0).get(10, TimeUnit.SECONDS), futures.get(1).get(10, TimeUnit.SECONDS));
        } finally { executor.shutdownNow(); assertThat(executor.awaitTermination(5, TimeUnit.SECONDS)).isTrue(); }
    }
    @Test void sameEventSameCallHasOneReceiptAndMutation() throws Exception {
        try (var fixture = new IvrCallEventFixture()) {
            fixture.start(); var request = fixture.event("same", "CALLER_LEG_ANSWERED", "caller", 0, Map.of()); var service = fixture.service();
            var results = race(fixture, () -> service.ingestIvrCallEvent(request), () -> service.ingestIvrCallEvent(request));
            assertThat(results.get(0)).isEqualTo(results.get(1)); assertThat(fixture.sql("SELECT count(*) FROM ivr.call_event")).isEqualTo("1");
            assertThat(fixture.sql("SELECT revision FROM ivr.call_leg")).isEqualTo("1");
        }
    }
    @Test void sameEventDifferentCallsHasOneGlobalWinner() throws Exception {
        try (var fixture = new IvrCallEventFixture()) {
            fixture.start(); var first = fixture.event("same", "CALL_HEARTBEAT", null, 0, Map.of()); var other = fixture.otherCall(first); var service = fixture.service();
            var results = race(fixture, () -> service.ingestIvrCallEvent(first), () -> service.ingestIvrCallEvent(other));
            assertThat(results.stream().filter(IvrCallEventService.Receipt.class::isInstance)).hasSize(1);
            assertThat(results.stream().filter(IvrInboundResolveException.class::isInstance).map(IvrInboundResolveException.class::cast).map(IvrInboundResolveException::code)).containsExactly(IvrInboundResolveException.Code.EVENT_ID_CONFLICT);
            assertThat(fixture.sql("SELECT count(*) FROM ivr.call_event")).isEqualTo("1");
        }
    }
    @Test void changedPayloadAndTimeConflictWithConcurrentWinner() throws Exception {
        try (var fixture = new IvrCallEventFixture()) {
            fixture.start(); var service = fixture.service();
            var results = race(fixture, () -> service.ingestIvrCallEvent(fixture.event("same", "CALLER_LEG_ANSWERED", "caller", 0, Map.of())),
                    () -> service.ingestIvrCallEvent(fixture.event("same", "CALLER_LEG_ANSWERED", "other", 1, Map.of())));
            assertThat(results.stream().filter(IvrCallEventService.Receipt.class::isInstance)).hasSize(1); assertThat(fixture.sql("SELECT count(*) FROM ivr.call_leg")).isEqualTo("1");
        }
    }
    @Test void sameSequenceDifferentEventsQuarantinesOne() throws Exception {
        try (var fixture = new IvrCallEventFixture()) {
            fixture.start(); var service = fixture.service();
            var results = race(fixture, () -> service.ingestIvrCallEvent(fixture.event("first", "CALL_HEARTBEAT", null, 1, fixture.time, Map.of())),
                    () -> service.ingestIvrCallEvent(fixture.event("second", "CALL_HEARTBEAT", null, 1, fixture.time, Map.of())));
            assertThat(results).allMatch(IvrCallEventService.Receipt.class::isInstance); assertThat(fixture.sql("SELECT count(*) FROM ivr.call_event WHERE reason_code='SEQUENCE_CONFLICT' AND sequence_no IS NULL")).isEqualTo("1");
        }
    }
    @Test void concurrentTerminalsSettleOnlyFirstWinner() throws Exception {
        try (var fixture = new IvrCallEventFixture()) {
            fixture.start(); var service = fixture.service(); var payload = fixture.terminal(2, "CALLER_HANGUP_AFTER_BRIDGE");
            race(fixture, () -> service.ingestIvrCallEvent(fixture.event("first", "CALL_TERMINATED", null, 10, payload)),
                    () -> service.ingestIvrCallEvent(fixture.event("second", "CALL_TERMINATED", null, 11, payload)));
            assertThat(fixture.sql("SELECT count(*) FROM entitlement_metering.usage_fact")).isEqualTo("1");
            assertThat(fixture.sql("SELECT consumed_units FROM entitlement_metering.entitlement_balance")).isEqualTo("2");
        }
    }
    @Test void terminalAndUnknownSerializeWithoutRelease() throws Exception {
        try (var fixture = new IvrCallEventFixture()) {
            fixture.start(); var service = fixture.service();
            race(fixture, () -> service.ingestIvrCallEvent(fixture.event("terminal", "CALL_TERMINATED", null, 10, fixture.terminal(2, "CALLER_HANGUP_AFTER_BRIDGE"))),
                    () -> service.ingestIvrCallEvent(fixture.event("unknown", "CALL_TERMINATION_UNKNOWN", null, 9, Map.of("reasonCode", "LINE_OUTCOME_UNKNOWN"))));
            assertThat(fixture.sql("SELECT status FROM entitlement_metering.usage_reservation")).isIn("HELD", "SETTLED");
            assertThat(fixture.sql("SELECT count(*) FROM entitlement_metering.usage_fact")).isIn("0", "1");
        }
    }
    @Test void reconciliationAndLateTerminalCannotDoubleSettle() throws Exception {
        try (var fixture = new IvrCallEventFixture()) {
            fixture.start(); fixture.ingest("unknown", "CALL_TERMINATION_UNKNOWN", null, 9, Map.of("reasonCode", "LINE_OUTCOME_UNKNOWN"));
            var payload = new TreeMap<>(fixture.terminal(2, "CALLER_HANGUP_AFTER_BRIDGE")); payload.put("resolvesUnknownEventId", "unknown"); var service = fixture.service();
            race(fixture, () -> service.ingestIvrCallEvent(fixture.event("reconcile", "CALL_TERMINAL_RECONCILED", null, 10, payload)),
                    () -> service.ingestIvrCallEvent(fixture.event("terminal", "CALL_TERMINATED", null, 10, fixture.terminal(2, "CALLER_HANGUP_AFTER_BRIDGE"))));
            assertThat(fixture.sql("SELECT count(*) FROM entitlement_metering.usage_fact")).isEqualTo("1");
        }
    }
    @Test void expiryAndOutboundFactHaveOneSafeWinner() throws Exception {
        try (var fixture = new IvrCallEventFixture()) {
            fixture.start(true); var service = fixture.service();
            race(fixture, () -> service.ingestIvrCallEvent(fixture.event("expiry", "OUTBOUND_NOT_STARTED", null, 10, Map.of("reasonCode", "AUTHORIZATION_EXPIRED"))),
                    () -> service.ingestIvrCallEvent(fixture.event("ring", "CALLEE_LEG_RINGING", "callee", 1, Map.of())));
            String status = fixture.sql("SELECT status FROM entitlement_metering.usage_reservation");
            if (status.equals("RELEASED")) assertThat(fixture.sql("SELECT count(*) FROM ivr.call_leg")).isEqualTo("0");
            else { assertThat(status).isEqualTo("HELD"); assertThat(fixture.sql("SELECT count(*) FROM ivr.call_leg")).isEqualTo("1"); }
        }
    }
    @Test void settlementAndNewAuthorizationUseCallerBalanceOrder() throws Exception {
        try (var fixture = new IvrCallEventFixture()) {
            fixture.start();
            race(fixture, () -> fixture.ingest("terminal", "CALL_TERMINATED", null, 10, fixture.terminal(0, "CALLER_HANGUP_BEFORE_BRIDGE")),
                    () -> fixture.direct.inbound.service().resolve(fixture.direct.inbound.invocation("new-call", true)));
            assertThat(fixture.sql("SELECT reserved_units FROM entitlement_metering.entitlement_balance")).isEqualTo("0");
            assertThat(fixture.sql("SELECT count(*) FROM ivr.call_record WHERE status IN ('ACTIVE','UNKNOWN')")).isIn("0", "1");
        }
    }
    @Test void taskCancellationAndEventPreserveClaimedTerminalLinkage() throws Exception {
        try (var fixture = new IvrCallEventFixture()) {
            fixture.startTask(); var tasks = fixture.direct.taskService(); String taskId = fixture.sql("SELECT task_id FROM ivr.outbound_call_task");
            race(fixture, () -> fixture.ingest("terminal", "CALL_TERMINATED", null, 10, fixture.terminal(0, "CALLER_HANGUP_BEFORE_BRIDGE")),
                    () -> tasks.cancel(new com.onecall.core.ivr.customeroutboundtask.CustomerOutboundCallTaskService.CancelCommand(taskId, null, "cancel"),
                            new com.onecall.core.ivr.customeroutboundtask.CustomerOutboundCallTaskService.Caller(fixture.direct.inbound.account, "WEB", "PERSONAL", null)));
            assertThat(fixture.sql("SELECT status||'|'||claimed_call_id FROM ivr.outbound_call_task")).isEqualTo("FAILED|" + fixture.callId);
        }
    }
}
