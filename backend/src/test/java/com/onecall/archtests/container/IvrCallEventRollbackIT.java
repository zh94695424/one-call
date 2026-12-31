package com.onecall.archtests.container;

import com.onecall.core.entitlement_metering.ivrreservation.IvrCallUsageSettlement;
import com.onecall.core.ivr.internal.callevent.*;
import com.onecall.core.ivr.internal.inboundresolve.*;
import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;
import org.junit.jupiter.api.Test;
import static org.assertj.core.api.Assertions.*;

class IvrCallEventRollbackIT {
    private <Value> Value after(Class<Value> type, Value delegate, String method, Runnable action) {
        return type.cast(java.lang.reflect.Proxy.newProxyInstance(type.getClassLoader(), new Class<?>[]{type}, (proxy, invoked, arguments) -> {
            Object value;
            try { value = invoked.invoke(delegate, arguments); }
            catch (java.lang.reflect.InvocationTargetException failure) { throw failure.getCause(); }
            if (invoked.getName().equals(method)) action.run(); return value;
        }));
    }
    private void failsAfter(String seam) throws Exception {
        try (var fixture = new IvrCallEventFixture()) {
            fixture.start(); String before = fixture.state(), outbox = fixture.sql("SELECT count(*) FROM platform.outbox_event"), audit = fixture.sql("SELECT count(*) FROM audit.audit_fact");
            var repository = after(IvrCallEventRepository.class, fixture.repository(), seam, () -> { throw new IllegalStateException("injected private failure"); });
            var service = fixture.service(repository, fixture.owner(), fixture.cipher(), fixture.direct.activation.write());
            fixture.error(service, fixture.event("terminal", "CALL_TERMINATED", null, 10, fixture.terminal(2, "CALLER_HANGUP_AFTER_BRIDGE")), IvrInboundResolveException.Code.SERVICE_UNAVAILABLE);
            fixture.unchanged(before); assertThat(fixture.sql("SELECT count(*) FROM ivr.call_event")).isEqualTo("0");
            assertThat(fixture.sql("SELECT count(*) FROM platform.outbox_event")).isEqualTo(outbox); assertThat(fixture.sql("SELECT count(*) FROM audit.audit_fact")).isEqualTo(audit);
        }
    }
    @Test void cipherFailureWritesNoEventOrBusinessFacts() throws Exception {
        try (var fixture = new IvrCallEventFixture()) {
            fixture.start(); String before = fixture.state();
            for (int mode = 0; mode < 4; mode++) {
                int selected = mode;
                IvrCallEventProviders.EventPayloadCipher cipher = (body, context) -> {
                    if (selected == 0) return new IvrInboundProviders.Unavailable<>();
                    if (selected == 1) throw new IllegalStateException("private cipher");
                    if (selected == 2) return null; return new IvrInboundProviders.Available<>("not-encrypted");
                };
                fixture.error(fixture.service(fixture.repository(), fixture.owner(), cipher, fixture.direct.activation.write()),
                        fixture.event("event", "CALLER_LEG_ANSWERED", "caller", 0, Map.of()), IvrInboundResolveException.Code.SERVICE_UNAVAILABLE);
                fixture.unchanged(before); assertThat(fixture.sql("SELECT count(*) FROM ivr.call_event")).isEqualTo("0");
            }
        }
    }
    @Test void legOrTaskWriteFailureRollsBackWholeProposal() throws Exception { failsAfter("apply"); }
    @Test void balanceOrReservationFailureRollsBackCallAndEvent() throws Exception {
        try (var fixture = new IvrCallEventFixture()) {
            fixture.start(); String before = fixture.state();
            var owner = after(IvrCallUsageSettlement.class, fixture.owner(), "settle", () -> { throw new IllegalStateException("after owner write"); });
            fixture.error(fixture.service(fixture.repository(), owner, fixture.cipher(), fixture.direct.activation.write()), fixture.event("terminal", "CALL_TERMINATED", null, 10, fixture.terminal(2, "CALLER_HANGUP_AFTER_BRIDGE")), IvrInboundResolveException.Code.SERVICE_UNAVAILABLE);
            fixture.unchanged(before); assertThat(fixture.sql("SELECT count(*) FROM ivr.call_event")).isEqualTo("0");
        }
    }
    @Test void usageInsertFailureNeverDoubleDebits() throws Exception {
        try (var fixture = new IvrCallEventFixture()) {
            fixture.start(); String before = fixture.state();
            var owner = after(IvrCallUsageSettlement.class, fixture.owner(), "settle", () -> {
                fixture.direct.activation.dsl().execute("SET LOCAL ROLE entitlement_metering_role");
                fixture.direct.activation.dsl().execute("INSERT INTO entitlement_metering.usage_fact SELECT * FROM entitlement_metering.usage_fact");
            });
            fixture.error(fixture.service(fixture.repository(), owner, fixture.cipher(), fixture.direct.activation.write()), fixture.event("terminal", "CALL_TERMINATED", null, 10, fixture.terminal(2, "CALLER_HANGUP_AFTER_BRIDGE")), IvrInboundResolveException.Code.SERVICE_UNAVAILABLE);
            fixture.unchanged(before);
            fixture.ingest("terminal", "CALL_TERMINATED", null, 10, fixture.terminal(2, "CALLER_HANGUP_AFTER_BRIDGE"));
            assertThat(fixture.sql("SELECT consumed_units FROM entitlement_metering.entitlement_balance")).isEqualTo("2");
        }
    }
    @Test void eventAndOwnerOutboxFailureRollBackTogether() throws Exception {
        failsAfter("finish");
        try (var fixture = new IvrCallEventFixture()) {
            fixture.start(); String before = fixture.state();
            String outbox = fixture.sql("SELECT count(*) FROM platform.outbox_event"), audit = fixture.sql("SELECT count(*) FROM audit.audit_fact");
            var owner = after(IvrCallUsageSettlement.class, fixture.owner(), "publishOutbox", () -> { throw new IllegalStateException("after owner outbox"); });
            fixture.error(fixture.service(fixture.repository(), owner, fixture.cipher(), fixture.direct.activation.write()),
                    fixture.event("terminal", "CALL_TERMINATED", null, 10, fixture.terminal(2, "CALLER_HANGUP_AFTER_BRIDGE")), IvrInboundResolveException.Code.SERVICE_UNAVAILABLE);
            fixture.unchanged(before); assertThat(fixture.sql("SELECT count(*) FROM ivr.call_event")).isEqualTo("0");
            assertThat(fixture.sql("SELECT count(*) FROM platform.outbox_event")).isEqualTo(outbox);
            assertThat(fixture.sql("SELECT count(*) FROM audit.audit_fact")).isEqualTo(audit);
        }
    }
    @Test void auditFailureRollsBackEveryOwner() throws Exception {
        try (var fixture = new IvrCallEventFixture()) {
            fixture.start(); String before = fixture.state();
            var repository = after(IvrCallEventRepository.class, fixture.repository(), "audit", () -> fixture.direct.activation.dsl().execute(
                    "SELECT audit.append_fact(clock_timestamp(),'SERVICE',NULL,'bad','CALL_RECORD',NULL,NULL,NULL,NULL,NULL,NULL)"));
            fixture.error(fixture.service(repository, fixture.owner(), fixture.cipher(), fixture.direct.activation.write()),
                    fixture.event("terminal", "CALL_TERMINATED", null, 10, fixture.terminal(2, "CALLER_HANGUP_AFTER_BRIDGE")), IvrInboundResolveException.Code.SERVICE_UNAVAILABLE);
            fixture.unchanged(before);
        }
    }
    @Test void namedEventUniqueRaceRetriesOnlyAfterFullRollback() throws Exception {
        try (var fixture = new IvrCallEventFixture()) {
            fixture.start(); var request = fixture.event("global-race", "CALL_HEARTBEAT", null, 0, Map.of()); var other = fixture.otherCall(request);
            var calls = new AtomicInteger(); IvrCallEventRepository delegate = fixture.repository();
            var repository = (IvrCallEventRepository) java.lang.reflect.Proxy.newProxyInstance(getClass().getClassLoader(), new Class<?>[]{IvrCallEventRepository.class}, (proxy, method, arguments) -> {
                if (method.getName().equals("insert") && calls.getAndIncrement() == 0) fixture.service().ingestIvrCallEvent(other);
                try { return method.invoke(delegate, arguments); } catch (java.lang.reflect.InvocationTargetException failure) { throw failure.getCause(); }
            });
            fixture.error(fixture.service(repository, fixture.owner(), fixture.cipher(), fixture.direct.activation.write()), request, IvrInboundResolveException.Code.EVENT_ID_CONFLICT);
            assertThat(calls).hasValue(1); assertThat(fixture.sql("SELECT call_id FROM ivr.call_event WHERE event_id='global-race'")).isEqualTo("other-call");
            assertThat(fixture.sql("SELECT count(*) FROM ivr.call_event")).isEqualTo("1");
            assertThat(fixture.seals).hasValue(2);
            String before = fixture.state();
            var winner = fixture.event("late-visible", "CALL_HEARTBEAT", null, 0, Map.of());
            var reads = new AtomicInteger();
            var lateVisible = (IvrCallEventRepository) java.lang.reflect.Proxy.newProxyInstance(getClass().getClassLoader(), new Class<?>[]{IvrCallEventRepository.class}, (proxy, method, arguments) -> {
                if (method.getName().equals("event") && reads.getAndIncrement() == 0) {
                    fixture.service().ingestIvrCallEvent(winner); return Optional.empty();
                }
                try { return method.invoke(delegate, arguments); } catch (java.lang.reflect.InvocationTargetException failure) { throw failure.getCause(); }
            });
            assertThat(fixture.service(lateVisible, fixture.owner(), (body, context) -> { throw new AssertionError("winner must not seal"); }, fixture.direct.activation.write())
                    .ingestIvrCallEvent(winner).processingStatus()).isEqualTo("IGNORED");
            fixture.unchanged(before); assertThat(fixture.seals).hasValue(3);
        }
    }
    @Test void unknownUniqueAndMaskedOwnerFailureNeverRetry() throws Exception {
        try (var fixture = new IvrCallEventFixture()) {
            fixture.start(); String before = fixture.state(); var calls = new AtomicInteger();
            var repository = (IvrCallEventRepository) java.lang.reflect.Proxy.newProxyInstance(getClass().getClassLoader(), new Class<?>[]{IvrCallEventRepository.class}, (proxy, method, arguments) -> {
                try {
                    Object result = method.invoke(fixture.repository(), arguments);
                    if (method.getName().equals("insert")) {
                        calls.incrementAndGet(); var event = (IvrCallEventRepository.Event) arguments[0];
                        try {
                            fixture.direct.activation.dsl().execute("INSERT INTO ivr.call_event(id,call_id,event_domain,event_id,event_type,occurred_at,received_at,payload_ciphertext,payload_redacted,payload_sha256) VALUES (?,?,'IVR_EVENT',?,?,?::timestamptz,?::timestamptz,?,?::jsonb,?)",
                                    event.id(), event.callId(), "unknown-constraint", event.eventType(), event.occurredAt().atOffset(java.time.ZoneOffset.UTC),
                                    event.receivedAt().atOffset(java.time.ZoneOffset.UTC), event.ciphertext(), event.source(), event.payloadSha256());
                            throw new AssertionError("primary-key collision expected");
                        } catch (org.jooq.exception.DataAccessException failure) {
                            Throwable cause = failure;
                            while (cause != null && !(cause instanceof org.postgresql.util.PSQLException)) cause = cause.getCause();
                            assertThat(cause).isInstanceOf(org.postgresql.util.PSQLException.class);
                            var sql = (org.postgresql.util.PSQLException) cause;
                            assertThat(sql.getSQLState()).isEqualTo("23505");
                            assertThat(sql.getServerErrorMessage().getConstraint()).isNotIn("uq_call_event_domain_id", "uq_call_event_sequence");
                            throw failure;
                        }
                    }
                    return result;
                } catch (java.lang.reflect.InvocationTargetException failure) { throw failure.getCause(); }
            });
            fixture.error(fixture.service(repository, fixture.owner(), fixture.cipher(), fixture.direct.activation.write()),
                    fixture.event("unknown-unique", "CALL_HEARTBEAT", null, 0, Map.of()), IvrInboundResolveException.Code.SERVICE_UNAVAILABLE);
            assertThat(calls).hasValue(1); assertThat(fixture.seals).hasValue(1); fixture.unchanged(before);
            assertThat(fixture.sql("SELECT count(*) FROM ivr.call_event")).isEqualTo("0");
        }
        try (var fixture = new IvrCallEventFixture()) {
            fixture.start(); var calls = new AtomicInteger();
            var owner = after(IvrCallUsageSettlement.class, fixture.owner(), "settle", () -> { calls.incrementAndGet();
                fixture.direct.activation.dsl().execute("SET LOCAL ROLE entitlement_metering_role"); fixture.direct.activation.dsl().fetch("SELECT * FROM ivr.call_record"); });
            fixture.error(fixture.service(fixture.repository(), owner, fixture.cipher(), fixture.direct.activation.write()), fixture.event("terminal", "CALL_TERMINATED", null, 10, fixture.terminal(2, "CALLER_HANGUP_AFTER_BRIDGE")), IvrInboundResolveException.Code.SERVICE_UNAVAILABLE);
            assertThat(calls).hasValue(1); assertThat(fixture.sql("SELECT count(*) FROM ivr.call_event")).isEqualTo("0");
        }
    }
    @Test void roleRestorationFailurePoisonsTransactionAndConnection() throws Exception {
        try (var fixture = new IvrCallEventFixture()) {
            fixture.start(); String before = fixture.state();
            var repository = after(IvrCallEventRepository.class, fixture.repository(), "finish", () -> fixture.direct.activation.dsl().execute("SET LOCAL ROLE entitlement_metering_role"));
            fixture.error(fixture.service(repository, fixture.owner(), fixture.cipher(), fixture.direct.activation.write()), fixture.event("caller", "CALLER_LEG_ANSWERED", "caller", 0, Map.of()), IvrInboundResolveException.Code.SERVICE_UNAVAILABLE);
            fixture.unchanged(before);
            try (var connection = fixture.direct.activation.source().getConnection(); var statement = connection.createStatement(); var rows = statement.executeQuery("SELECT session_user=current_user")) {
                assertThat(rows.next()).isTrue(); assertThat(rows.getBoolean(1)).isTrue();
            }
        }
    }
    @Test void lostCommitAcknowledgementReturnsOnlyProvenReceipt() throws Exception {
        try (var fixture = new IvrCallEventFixture()) {
            fixture.start();
            var manager = new org.springframework.jdbc.datasource.DataSourceTransactionManager(fixture.direct.activation.source()) {
                @Override protected void doCommit(org.springframework.transaction.support.DefaultTransactionStatus status) {
                    super.doCommit(status); throw new org.springframework.transaction.TransactionSystemException("commit acknowledgement lost");
                }
            };
            manager.setRollbackOnCommitFailure(true); var write = new org.springframework.transaction.support.TransactionTemplate(manager);
            write.setPropagationBehavior(3); write.setIsolationLevel(2); write.setTimeout(5);
            var request = fixture.event("heartbeat", "CALL_HEARTBEAT", null, 0, Map.of());
            var receipt = fixture.service(fixture.repository(), fixture.owner(), fixture.cipher(), write).ingestIvrCallEvent(request);
            assertThat(fixture.service().ingestIvrCallEvent(request)).isEqualTo(receipt); assertThat(fixture.sql("SELECT count(*) FROM ivr.call_event")).isEqualTo("1");
            assertThat(fixture.seals).hasValue(1);
        }
    }
}
