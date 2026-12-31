package com.onecall.archtests.container;

import com.onecall.core.ivr.internal.callevent.*;
import com.onecall.core.ivr.internal.inboundresolve.*;
import java.util.*;
import org.junit.jupiter.api.Test;
import static org.assertj.core.api.Assertions.*;

class IvrCallEventIT {
    private String history(IvrCallEventFixture fixture) throws Exception {
        return fixture.state() + fixture.sql("SELECT coalesce(jsonb_agg(to_jsonb(row) ORDER BY id)::text,'[]') FROM ivr.call_event row")
                + fixture.sql("SELECT count(*) FROM platform.outbox_event") + fixture.sql("SELECT count(*) FROM audit.audit_fact");
    }
    @Test void appliesAllElevenFrozenEventTypes() throws Exception {
        try (var fixture = new IvrCallEventFixture()) {
            fixture.start();
            assertThat(fixture.http(fixture.event("http-heartbeat", "CALL_HEARTBEAT", null, 0, Map.of()), 200)
                    .get("processingStatus").asString()).isEqualTo("IGNORED");
            for (var event : List.of(List.of("caller", "CALLER_LEG_ANSWERED", "caller"), List.of("ring", "CALLEE_LEG_RINGING", "callee"), List.of("answer", "CALLEE_LEG_ANSWERED", "callee")))
                assertThat(fixture.ingest(event.get(0), event.get(1), event.get(2), event.get(0).equals("caller") ? 0 : event.get(0).equals("ring") ? 1 : 2, Map.of()).processingStatus()).isEqualTo("APPLIED");
            assertThat(fixture.ingest("bridge", "BRIDGE_STARTED", null, 3, Map.of("callerLegId", "caller", "calleeLegId", "callee")).processingStatus()).isEqualTo("APPLIED");
            fixture.ingest("start", "RECORDING_STARTED", null, 4, Map.of()); fixture.ingest("end", "RECORDING_ENDED", null, 8, Map.of());
            fixture.ingest("heartbeat", "CALL_HEARTBEAT", null, 8, Map.of()); fixture.ingest("unknown", "CALL_TERMINATION_UNKNOWN", null, 9, Map.of("reasonCode", "LINE_OUTCOME_UNKNOWN"));
            var payload = new TreeMap<>(fixture.terminal(2, "CALLER_HANGUP_AFTER_BRIDGE")); payload.put("resolvesUnknownEventId", "unknown");
            assertThat(fixture.ingest("reconciled", "CALL_TERMINAL_RECONCILED", null, 10, payload).processingStatus()).isEqualTo("APPLIED");
            assertThat(fixture.ingest("terminal", "CALL_TERMINATED", null, 10, fixture.terminal(2, "CALLER_HANGUP_AFTER_BRIDGE")).processingStatus()).isEqualTo("IGNORED");
            assertThat(fixture.ingest("not-started", "OUTBOUND_NOT_STARTED", null, 11, Map.of("reasonCode", "AUTHORIZATION_EXPIRED")).processingStatus()).isEqualTo("QUARANTINED");
            assertThat(fixture.sql("SELECT count(DISTINCT event_type) FROM ivr.call_event")).isEqualTo("11");
        }
    }
    @Test void replaysAllOutcomesAndConflictsAllSemanticFields() throws Exception {
        try (var fixture = new IvrCallEventFixture()) {
            fixture.start();
            var requests = List.of(fixture.event("applied", "CALLER_LEG_ANSWERED", "caller", 0, Map.of()),
                    fixture.event("ignored", "CALL_HEARTBEAT", null, 0, Map.of()), fixture.event("quarantined", "RECORDING_ENDED", null, 0, Map.of()));
            for (var request : requests) {
                var receipt = fixture.service().ingestIvrCallEvent(request); String state = fixture.state(); String unchanged = history(fixture); int seals = fixture.seals.get();
                byte[] equivalentBody = new String(request.originalBody(), java.nio.charset.StandardCharsets.UTF_8)
                        .replace(".123456Z", ".123456000+00:00").getBytes(java.nio.charset.StandardCharsets.UTF_8);
                var equivalent = new IvrCallEventService.Invocation(request.callId(), new com.onecall.core.ivr.internal.web.IvrCallEventJsonBinder().bind(equivalentBody),
                        request.verified(), request.traceId(), equivalentBody);
                assertThat(fixture.service().ingestIvrCallEvent(equivalent)).isEqualTo(receipt);
                assertThat(fixture.seals).hasValue(seals); assertThat(history(fixture)).isEqualTo(unchanged);
                var unavailable = fixture.service(fixture.repository(), fixture.owner(), (body, context) -> new IvrInboundProviders.Unavailable<>(), fixture.direct.activation.write());
                assertThat(unavailable.ingestIvrCallEvent(request)).isEqualTo(receipt); assertThat(fixture.seals).hasValue(seals); fixture.unchanged(state);
                var throwing = fixture.service(fixture.repository(), fixture.owner(), (body, context) -> { throw new AssertionError("replay must not seal"); }, fixture.direct.activation.write());
                assertThat(throwing.ingestIvrCallEvent(request)).isEqualTo(receipt); assertThat(history(fixture)).isEqualTo(unchanged);
                var changed = fixture.event(request.command().eventId(), request.command().eventType(), request.command().legId(), null, request.command().occurredAt().plusNanos(1000), request.command().payload());
                fixture.error(unavailable, changed, IvrInboundResolveException.Code.EVENT_ID_CONFLICT); fixture.unchanged(state);
                var original = request.command();
                var variants = new ArrayList<IvrCallEventService.Invocation>();
                variants.add(fixture.event(original.eventId(), original.eventType(), original.legId(), 17, original.occurredAt(), original.payload()));
                if (original.legId() != null) variants.add(fixture.event(original.eventId(), original.eventType(), "other-leg", null, original.occurredAt(), original.payload()));
                variants.add(fixture.event(original.eventId(), original.eventType().equals("CALL_HEARTBEAT") ? "RECORDING_STARTED" : "CALL_HEARTBEAT", null, null, original.occurredAt(), Map.of()));
                variants.add(fixture.event(original.eventId(), "CALL_TERMINATION_UNKNOWN", null, null, original.occurredAt(), Map.of("reasonCode", "LINE_OUTCOME_UNKNOWN")));
                for (var variant : variants) {
                    fixture.error(unavailable, variant, IvrInboundResolveException.Code.EVENT_ID_CONFLICT);
                    assertThat(fixture.seals).hasValue(seals); fixture.unchanged(state);
                }
                assertThat(history(fixture)).isEqualTo(unchanged);
            }
            assertThat(fixture.sql("SELECT bool_and(date_part('microseconds',occurred_at)::bigint%1000000=123456) FROM ivr.call_event")).isEqualTo("t");
        }
    }
    @Test void quarantinesDuplicateSequenceWithoutLosingOriginal() throws Exception {
        try (var fixture = new IvrCallEventFixture()) {
            fixture.start(); var first = fixture.event("first", "CALLER_LEG_ANSWERED", "caller", 7, fixture.time, Map.of());
            var second = fixture.event("second", "CALL_HEARTBEAT", null, 7, fixture.time, Map.of());
            fixture.service().ingestIvrCallEvent(first); String before = fixture.state(); var receipt = fixture.service().ingestIvrCallEvent(second);
            assertThat(receipt.reasonCode()).isEqualTo("SEQUENCE_CONFLICT"); fixture.unchanged(before);
            assertThat(fixture.sql("SELECT sequence_no IS NULL AND payload_redacted->'source'->>'sequenceNo'='7' FROM ivr.call_event WHERE event_id='second'")).isEqualTo("t");
            assertThat(fixture.service().ingestIvrCallEvent(second)).isEqualTo(receipt);
        }
    }
    @Test void convergesOutOfOrderLegBridgeAndRecordingFacts() throws Exception {
        try (var fixture = new IvrCallEventFixture()) {
            fixture.start(); fixture.ingest("answer", "CALLEE_LEG_ANSWERED", "callee", 2, Map.of());
            assertThat(fixture.ingest("late-ring", "CALLEE_LEG_RINGING", "callee", 1, Map.of()).processingStatus()).isEqualTo("IGNORED");
            assertThat(fixture.sql("SELECT started_at=answered_at FROM ivr.call_leg WHERE leg_id='callee'")).isEqualTo("t");
            fixture.ingest("caller", "CALLER_LEG_ANSWERED", "caller", 0, Map.of());
            fixture.ingest("bridge", "BRIDGE_STARTED", null, 3, Map.of("callerLegId", "caller", "calleeLegId", "callee"));
            fixture.ingest("start", "RECORDING_STARTED", null, 4, Map.of()); fixture.ingest("end", "RECORDING_ENDED", null, 8, Map.of());
            assertThat(fixture.sql("SELECT started_at IS NULL AND recording_ended_at IS NOT NULL FROM ivr.call_record")).isEqualTo("t");
        }
    }
    @Test void terminalBundleCreatesMissingLegsAndMapsNineReasons() throws Exception {
        for (String type : List.of("CALL_TERMINATED", "CALL_TERMINAL_RECONCILED")) try (var fixture = new IvrCallEventFixture()) {
            fixture.startTask();
            if (type.equals("CALL_TERMINAL_RECONCILED")) fixture.ingest("unknown", "CALL_TERMINATION_UNKNOWN", null, 1, Map.of("reasonCode", "LINE_OUTCOME_UNKNOWN"));
            var payload = new TreeMap<>(fixture.terminal(2, "CALLER_HANGUP_AFTER_BRIDGE"));
            if (type.equals("CALL_TERMINAL_RECONCILED")) payload.put("resolvesUnknownEventId", "unknown");
            var missing = new TreeMap<>(payload); missing.keySet().removeIf(key -> key.startsWith("calleeLeg"));
            var unanswered = new TreeMap<>(payload); unanswered.remove("calleeLegAnsweredAt");
            var late = new TreeMap<>(payload); late.put("calleeLegAnsweredAt", fixture.time.plusSeconds(4).toString());
            int index = 0;
            for (var invalid : List.of(missing, unanswered, late)) {
                String before = fixture.state(); String publications = fixture.sql("SELECT count(*) FROM platform.outbox_event");
                var receipt = fixture.ingest("invalid-" + index++, type, null, 10, invalid);
                assertThat(receipt.processingStatus()).isEqualTo("QUARANTINED"); assertThat(receipt.reasonCode()).isEqualTo("CONTRADICTORY_FACT");
                fixture.unchanged(before); assertThat(fixture.sql("SELECT count(*) FROM platform.outbox_event")).isEqualTo(publications);
                assertThat(fixture.sql("SELECT count(*) FROM entitlement_metering.usage_fact")).isEqualTo("0");
            }
            assertThat(fixture.ingest("valid", type, null, 10, payload).processingStatus()).isEqualTo("APPLIED");
            assertThat(fixture.sql("SELECT count(*) FROM ivr.call_leg WHERE answered_at IS NOT NULL AND state='ENDED'")).isEqualTo("2");
            assertThat(fixture.sql("SELECT status FROM ivr.outbound_call_task")).isEqualTo("COMPLETED");
            assertThat(fixture.sql("SELECT status FROM entitlement_metering.usage_reservation")).isEqualTo("SETTLED");
        }
        for (String reason : IvrCallEventSemantics.END_REASONS) try (var fixture = new IvrCallEventFixture()) {
            fixture.start(); var payload = fixture.terminal(0, reason);
            assertThat(fixture.ingest("terminal", "CALL_TERMINATED", null, 10, payload).processingStatus()).as(reason).isEqualTo("APPLIED");
            assertThat(fixture.sql("SELECT status FROM ivr.call_record")).isEqualTo(reason.endsWith("AFTER_BRIDGE") || reason.equals("RECORDING_LIMIT_REACHED") ? "ENDED" : "FAILED");
            assertThat(fixture.sql("SELECT status FROM entitlement_metering.usage_reservation")).isEqualTo("RELEASED");
        }
    }
    @Test void absorbsLateConsistentAndContradictoryTerminalFacts() throws Exception {
        try (var fixture = new IvrCallEventFixture()) {
            fixture.start(); var payload = fixture.terminal(2, "CALLER_HANGUP_AFTER_BRIDGE"); fixture.ingest("first", "CALL_TERMINATED", null, 10, payload);
            String before = fixture.state(); assertThat(fixture.ingest("same", "CALL_TERMINATED", null, 10, payload).reasonCode()).isEqualTo("ALREADY_TERMINAL");
            assertThat(fixture.ingest("different", "CALL_TERMINATED", null, 11, payload).reasonCode()).isEqualTo("CALL_TERMINAL"); fixture.unchanged(before);
            assertThat(fixture.sql("SELECT count(*) FROM entitlement_metering.usage_fact")).isEqualTo("1");
        }
    }
    @Test void unknownOccupiesUntilReferencedReconciliation() throws Exception {
        try (var fixture = new IvrCallEventFixture()) {
            fixture.start();
            var request = fixture.event("unknown-held", "CALL_TERMINATION_UNKNOWN", null, 0, Map.of("reasonCode", "LINE_OUTCOME_UNKNOWN"));
            var receipt = fixture.service().ingestIvrCallEvent(request);
            assertThat(receipt.processingStatus()).isEqualTo("APPLIED");
            assertThat(fixture.sql("SELECT status||'|'||reconciliation_attempt_count FROM entitlement_metering.usage_reservation")).isEqualTo("HELD|0");
            String before = history(fixture); assertThat(fixture.service().ingestIvrCallEvent(request)).isEqualTo(receipt);
            assertThat(history(fixture)).isEqualTo(before);
            assertThat(fixture.sql("SELECT reserved_units FROM entitlement_metering.entitlement_balance")).isEqualTo("30");
        }
        try (var fixture = new IvrCallEventFixture()) {
            fixture.start(true); fixture.ingest("caller", "CALLER_LEG_ANSWERED", "caller", 0, Map.of()); fixture.ingest("ring", "CALLEE_LEG_RINGING", "callee", 1, Map.of());
            fixture.ingest("unknown", "CALL_TERMINATION_UNKNOWN", null, 2, Map.of("reasonCode", "LINE_OUTCOME_UNKNOWN"));
            String parent = fixture.sql("SELECT to_jsonb(row)::text FROM ivr.call_record row");
            String owner = fixture.sql("SELECT to_jsonb(row)::text FROM entitlement_metering.usage_reservation row")
                    + fixture.sql("SELECT to_jsonb(row)::text FROM entitlement_metering.entitlement_balance row");
            assertThat(fixture.sql("SELECT status||'|'||reconciliation_attempt_count FROM entitlement_metering.usage_reservation")).isEqualTo("RECONCILING|1");
            assertThat(fixture.ingest("later-unknown", "CALL_TERMINATION_UNKNOWN", null, 2, Map.of("reasonCode", "LINE_OUTCOME_UNKNOWN")).processingStatus()).isEqualTo("IGNORED");
            assertThat(fixture.ingest("heartbeat", "CALL_HEARTBEAT", null, 2, Map.of()).processingStatus()).isEqualTo("IGNORED");
            assertThat(fixture.sql("SELECT to_jsonb(row)::text FROM entitlement_metering.usage_reservation row")
                    + fixture.sql("SELECT to_jsonb(row)::text FROM entitlement_metering.entitlement_balance row")).isEqualTo(owner);
            var answer = fixture.event("answer", "CALLEE_LEG_ANSWERED", "callee", 3, Map.of());
            var answerReceipt = fixture.service().ingestIvrCallEvent(answer);
            assertThat(answerReceipt.processingStatus()).isEqualTo("APPLIED");
            assertThat(fixture.sql("SELECT to_jsonb(row)::text FROM ivr.call_record row")).isEqualTo(parent);
            assertThat(fixture.sql("SELECT to_jsonb(row)::text FROM entitlement_metering.usage_reservation row")
                    + fixture.sql("SELECT to_jsonb(row)::text FROM entitlement_metering.entitlement_balance row")).isEqualTo(owner);
            String afterAnswer = history(fixture);
            assertThat(fixture.service().ingestIvrCallEvent(answer)).isEqualTo(answerReceipt);
            assertThat(history(fixture)).isEqualTo(afterAnswer);
            assertThat(fixture.ingest("late-ring", "CALLEE_LEG_RINGING", "callee", 1, Map.of()).processingStatus()).isEqualTo("IGNORED");
            assertThat(fixture.ingest("changed-answer", "CALLEE_LEG_ANSWERED", "callee", 4, Map.of()).reasonCode()).isEqualTo("CONTRADICTORY_FACT");
            assertThat(fixture.ingest("forbidden-bridge", "BRIDGE_STARTED", null, 4, Map.of("callerLegId", "caller", "calleeLegId", "callee")).processingStatus()).isEqualTo("QUARANTINED");
            assertThat(fixture.ingest("forbidden-recording", "RECORDING_STARTED", null, 4, Map.of()).processingStatus()).isEqualTo("QUARANTINED");
            var payload = new TreeMap<>(fixture.terminal(0, "CALLER_HANGUP_BEFORE_BRIDGE")); payload.remove("callerLegAnsweredAt");
            payload.put("calleeLegId", "callee"); payload.put("calleeLegOutcome", "FAILED"); payload.put("resolvesUnknownEventId", "unknown");
            var reconciliation = fixture.event("reconciled", "CALL_TERMINAL_RECONCILED", null, 5, payload);
            var receipt = fixture.service().ingestIvrCallEvent(reconciliation);
            assertThat(receipt.processingStatus()).isEqualTo("APPLIED");
            assertThat(fixture.sql("SELECT status FROM entitlement_metering.usage_reservation")).isEqualTo("RELEASED"); assertThat(fixture.sql("SELECT count(*) FROM entitlement_metering.usage_fact")).isEqualTo("0");
            String terminal = history(fixture);
            assertThat(fixture.service().ingestIvrCallEvent(reconciliation)).isEqualTo(receipt);
            assertThat(history(fixture)).isEqualTo(terminal);
        }
    }
    @Test void expiresNotStartedOnlyFromBackendReceiveTime() throws Exception {
        for (boolean expired : List.of(false, true)) try (var fixture = new IvrCallEventFixture()) {
            fixture.start(expired); var request = fixture.event("expired", "OUTBOUND_NOT_STARTED", null, -100000, Map.of("reasonCode", "AUTHORIZATION_EXPIRED"));
            var verified = request.verified();
            var ordinary = new IvrCallEventProviders.VerifiedEvent(verified.serviceId(), verified.callId(), verified.sessionId(), verified.nodeId(), verified.protocolVersion(), new IvrCallEventProviders.EnvelopeAuthenticated());
            assertThat(fixture.http(new IvrCallEventService.Invocation(request.callId(), request.command(), ordinary, request.traceId(), request.originalBody()), 403).get("code").asString()).isEqualTo("FORBIDDEN");
            var mismatched = new IvrCallEventProviders.NoLineRequestProven(verified.serviceId(), verified.callId(), verified.sessionId(), verified.nodeId(), verified.protocolVersion(), "other-event", request.command().eventType(), IvrCallEventSemantics.digest(request.originalBody()));
            assertThat(fixture.http(new IvrCallEventService.Invocation(request.callId(), request.command(), new IvrCallEventProviders.VerifiedEvent(verified.serviceId(), verified.callId(), verified.sessionId(), verified.nodeId(), verified.protocolVersion(), mismatched), request.traceId(), request.originalBody()), 403).get("code").asString()).isEqualTo("FORBIDDEN");
            assertThat(fixture.seals).hasValue(0); assertThat(fixture.sql("SELECT count(*) FROM ivr.call_event")).isEqualTo("0");
            String before = history(fixture);
            fixture.error(fixture.service(), fixture.event("wrong-reservation", "OUTBOUND_NOT_STARTED", null, 0,
                    Map.of("reasonCode", "AUTHORIZATION_EXPIRED", "reservationId", UUID.randomUUID().toString())), IvrInboundResolveException.Code.IVR_ARGUMENT_INVALID);
            assertThat(history(fixture)).isEqualTo(before);
            assertThat(fixture.http(request, 200).get("processingStatus").asString()).isEqualTo(expired ? "APPLIED" : "QUARANTINED");
            var receipt = fixture.service().ingestIvrCallEvent(request);
            assertThat(receipt.processingStatus()).isEqualTo(expired ? "APPLIED" : "QUARANTINED");
            assertThat(fixture.sql("SELECT status FROM entitlement_metering.usage_reservation")).isEqualTo(expired ? "RELEASED" : "HELD");
            assertThat(fixture.service().ingestIvrCallEvent(request)).isEqualTo(receipt);
        }
        try (var fixture = new IvrCallEventFixture()) {
            fixture.start(); fixture.ingest("ring", "CALLEE_LEG_RINGING", "callee", 1, Map.of());
            String before = fixture.state();
            assertThat(fixture.ingest("started", "OUTBOUND_NOT_STARTED", null, 0, Map.of("reasonCode", "AUTHORIZATION_EXPIRED")).reasonCode()).isEqualTo("OUTBOUND_ALREADY_STARTED");
            fixture.unchanged(before);
        }
        try (var fixture = new IvrCallEventFixture()) {
            fixture.direct.start(true); var request = fixture.direct.initial(fixture.callId);
            fixture.session = request.confirmation().sessionId(); fixture.node = request.confirmation().line().nodeId(); fixture.protocol = request.confirmation().line().protocolVersion();
            String before = history(fixture);
            fixture.error(fixture.service(), fixture.event("no-reservation", "OUTBOUND_NOT_STARTED", null, 0, Map.of("reasonCode", "AUTHORIZATION_EXPIRED")), IvrInboundResolveException.Code.IVR_ARGUMENT_INVALID);
            assertThat(history(fixture)).isEqualTo(before);
        }
    }
    @Test void settlesPositiveZeroAndExcessDurationExactly() throws Exception {
        for (int units : List.of(0, 2, 31)) try (var fixture = new IvrCallEventFixture()) {
            fixture.start(); String reason = units == 0 ? "CALLER_HANGUP_BEFORE_BRIDGE" : "CALLER_HANGUP_AFTER_BRIDGE";
            assertThat(fixture.ingest("terminal", "CALL_TERMINATED", null, 10, fixture.terminal(units, reason)).processingStatus()).isEqualTo("APPLIED");
            assertThat(fixture.sql("SELECT status FROM entitlement_metering.usage_reservation")).isEqualTo(units == 0 ? "RELEASED" : units > 30 ? "RECONCILING" : "SETTLED");
            assertThat(fixture.sql("SELECT count(*) FROM entitlement_metering.usage_fact")).isEqualTo(units == 2 ? "1" : "0");
            assertThat(fixture.sql("SELECT reserved_units FROM entitlement_metering.entitlement_balance")).isEqualTo(units > 30 ? "30" : "0");
            assertThat(fixture.sql("SELECT consumed_units FROM entitlement_metering.entitlement_balance")).isEqualTo(units == 2 ? "2" : "0");
            assertThat(fixture.sql("SELECT count(*) FROM platform.outbox_event WHERE event_type='CALL_EVENT_APPLIED'")).isEqualTo("1");
            assertThat(fixture.sql("SELECT count(*) FROM platform.outbox_event WHERE event_type IN ('USAGE_SETTLED','USAGE_RELEASED')")).isEqualTo(units > 30 ? "0" : "1");
            assertThat(fixture.sql("SELECT count(*) FROM audit.audit_fact WHERE action_code='IVR_USAGE_SETTLEMENT'")).isEqualTo("1");
            if (units > 30) {
                assertThat(fixture.sql("SELECT last_error_code||'|'||reconciliation_attempt_count FROM entitlement_metering.usage_reservation")).isEqualTo("DURATION_EXCEEDS_AUTHORIZED|1");
                assertThat(fixture.sql("SELECT reconciliation_due_at=last_reconciled_at FROM entitlement_metering.usage_reservation")).isEqualTo("t");
                assertThat(fixture.sql("SELECT status||'|'||authoritative_seconds FROM ivr.call_record")).isEqualTo("ENDED|31");
            } else {
                String before = fixture.state();
                fixture.direct.activation.write().execute(transaction -> {
                    var inbound = new JooqIvrInboundResolveRepository(fixture.direct.activation.source(), fixture.direct.activation.dsl(), fixture.direct.inbound.login);
                    var witness = inbound.begin(false);
                    try {
                        var ownerWitness = new com.onecall.core.entitlement_metering.ivrreservation.IvrCallUsageSettlement.Witness(witness.login(), witness.pid(), witness.transactionId());
                        var reservation = fixture.owner().observe(fixture.callId, fixture.direct.inbound.subject, ownerWitness);
                        var terminal = new com.onecall.core.entitlement_metering.ivrreservation.IvrCallUsageSettlement.ValidatedTerminal(fixture.callId,
                                reservation.reservationId(), fixture.direct.inbound.subject, "IVR_EVENT", "terminal", units, fixture.time.plusSeconds(10),
                                fixture.time.plusSeconds(20), fixture.direct.inbound.serviceId, UUID.randomUUID());
                        var absorbed = fixture.owner().settle(terminal, ownerWitness);
                        assertThat(absorbed.publication()).isNull(); assertThat(absorbed.units()).isEqualTo(units);
                        return null;
                    } finally { inbound.restore(witness); }
                });
                fixture.unchanged(before);
            }
        }
    }
    @Test void unknownParentAndCallerlessTerminalNeverCreatePlaceholders() throws Exception {
        try (var fixture = new IvrCallEventFixture()) {
            fixture.start(); var original = fixture.event("global", "CALL_HEARTBEAT", null, 0, Map.of()); fixture.service().ingestIvrCallEvent(original);
            var unknown = new IvrCallEventService.Invocation("missing", original.command(), new IvrCallEventProviders.VerifiedEvent(
                    original.verified().serviceId(), "missing", UUID.randomUUID(), fixture.node, fixture.protocol, new IvrCallEventProviders.EnvelopeAuthenticated()), UUID.randomUUID(), original.originalBody());
            fixture.error(fixture.service(), unknown, IvrInboundResolveException.Code.EVENT_ID_CONFLICT);
            var fresh = new IvrCallEventService.Command("fresh", original.command().eventType(), null, null, original.command().occurredAt(), Map.of());
            fixture.error(fixture.service(), new IvrCallEventService.Invocation("missing", fresh, unknown.verified(), UUID.randomUUID(), original.originalBody()), IvrInboundResolveException.Code.CALL_UNKNOWN);
            var winner = fixture.event("appearing", "CALL_HEARTBEAT", null, 0, Map.of());
            var count = new java.util.concurrent.atomic.AtomicInteger();
            var delegate = fixture.repository();
            var appearing = (IvrCallEventRepository) java.lang.reflect.Proxy.newProxyInstance(getClass().getClassLoader(), new Class<?>[]{IvrCallEventRepository.class}, (proxy, method, arguments) -> {
                if (method.getName().equals("event") && count.incrementAndGet() == 2) fixture.service().ingestIvrCallEvent(winner);
                try { return method.invoke(delegate, arguments); }
                catch (java.lang.reflect.InvocationTargetException failure) { throw failure.getCause(); }
            });
            fixture.error(fixture.service(appearing, fixture.owner(), fixture.cipher(), fixture.direct.activation.write()),
                    new IvrCallEventService.Invocation("missing", winner.command(), unknown.verified(), UUID.randomUUID(), winner.originalBody()), IvrInboundResolveException.Code.EVENT_ID_CONFLICT);
            assertThat(count).hasValue(2);
            assertThat(fixture.sql("SELECT count(*) FROM ivr.call_event WHERE event_id='appearing'")).isEqualTo("1");
            assertThat(fixture.sql("SELECT count(*) FROM ivr.call_record")).isEqualTo("1");
        }
        try (var fixture = new IvrCallEventFixture()) {
            fixture.direct.start(false);
            var request = fixture.direct.inbound.invocation(fixture.callId, false);
            fixture.direct.inbound.service().resolve(request);
            fixture.session = UUID.fromString(fixture.sql("SELECT id FROM ivr.inbound_session"));
            fixture.node = request.facts().nodeId(); fixture.protocol = request.facts().protocolVersion();
            String before = fixture.state();
            assertThat(fixture.ingest("callerless-heartbeat", "CALL_HEARTBEAT", null, 0, Map.of()).processingStatus()).isEqualTo("IGNORED");
            fixture.unchanged(before);
            assertThat(fixture.ingest("callerless-terminal", "CALL_TERMINATED", null, 10,
                    fixture.terminal(0, "CALLER_HANGUP_BEFORE_BRIDGE")).processingStatus()).isEqualTo("QUARANTINED");
            fixture.unchanged(before);
        }
    }
}
