package com.onecall.core.ivr.internal.callevent;

import java.nio.file.*;
import java.util.*;
import org.jooq.Field;
import org.jooq.SQLDialect;
import org.jooq.impl.DSL;
import org.jooq.tools.jdbc.*;
import org.springframework.jdbc.datasource.ConnectionHolder;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import com.onecall.core.ivr.internal.inboundresolve.IvrInboundResolveRepository.Witness;
import static com.onecall.core.ivr.internal.callevent.IvrCallEventSemanticsTests.*;
import org.junit.jupiter.api.Test;
import static org.assertj.core.api.Assertions.*;

class JooqIvrCallEventRepositoryTests {
    private static final class Fixture implements AutoCloseable {
        final javax.sql.DataSource source = org.mockito.Mockito.mock(javax.sql.DataSource.class);
        final Witness witness = new Witness("login", 42, 100);
        final List<String> statements = new ArrayList<>();
        final List<List<Object>> bindings = new ArrayList<>();
        int affected = 1;
        String role = "ivr_role";
        final MockConnection connection;
        final JooqIvrCallEventRepository repository;
        Fixture() {
            connection = new MockConnection(context -> {
                String sql = context.sql(); statements.add(sql); bindings.add(Arrays.asList(context.bindings()));
                if (sql.contains("session_user AS login")) return rows(Map.of("login", "login", "role", role, "pid", 42, "transaction_id", 100L));
                if (sql.startsWith("SELECT status,claimed_call_id")) return rows(Map.of("status", "CLAIMED", "claimed_call_id", "call"));
                if (sql.startsWith("SELECT revision")) return rows(Map.of("revision", 7L));
                if (sql.startsWith("SELECT *,payload_redacted")) {
                    var event = event(1);
                    var values = new LinkedHashMap<String, Object>();
                    values.put("id", event.id()); values.put("call_id", "call"); values.put("event_id", "event");
                    values.put("event_type", event.eventType()); values.put("sequence_no", 1);
                    values.put("occurred_at", TIME.atOffset(java.time.ZoneOffset.UTC)); values.put("received_at", TIME.atOffset(java.time.ZoneOffset.UTC));
                    values.put("payload_ciphertext", event.ciphertext()); values.put("source", event.source()); values.put("payload_sha256", event.payloadSha256());
                    values.put("processing_status", "IGNORED"); values.put("reason_code", "HEARTBEAT_IGNORED"); values.put("revision", 2L);
                    return rows(values);
                }
                if (sql.startsWith("SELECT ")) return rows(Map.of("id", UUID.randomUUID()));
                return new MockResult[]{new MockResult(affected)};
            }) {
                @Override public boolean getAutoCommit() { return false; }
                @Override public int getTransactionIsolation() { return java.sql.Connection.TRANSACTION_READ_COMMITTED; }
                @Override public boolean isReadOnly() { return TransactionSynchronizationManager.isCurrentTransactionReadOnly(); }
            };
            TransactionSynchronizationManager.bindResource(source, new ConnectionHolder(connection));
            TransactionSynchronizationManager.setActualTransactionActive(true);
            repository = new JooqIvrCallEventRepository(source, DSL.using(connection, SQLDialect.POSTGRES));
        }
        static MockResult[] rows(Map<String, Object> values) {
            Field<?>[] fields = values.entrySet().stream().map(entry -> DSL.field(entry.getKey(), entry.getValue().getClass())).toArray(Field<?>[]::new);
            var context = DSL.using(SQLDialect.POSTGRES); var result = context.newResult(fields); var record = context.newRecord(fields);
            record.fromArray(values.values().toArray()); result.add(record); return new MockResult[]{new MockResult(1, result)};
        }
        IvrCallEventRepository.Event event(Integer indexed) {
            return new IvrCallEventCodec((body, context) -> new com.onecall.core.ivr.internal.inboundresolve.IvrInboundProviders.Available<>("v1.key.body"))
                    .seal(invocation(command("CALL_HEARTBEAT", null, 0, Map.of())), indexed, TIME);
        }
        @Override public void close() throws Exception {
            TransactionSynchronizationManager.unbindResource(source); TransactionSynchronizationManager.clear(); connection.close();
        }
    }
    private String source() throws Exception { return Files.readString(Path.of("src/main/java/com/onecall/core/ivr/internal/callevent/JooqIvrCallEventRepository.java")); }
    @Test void usesGlobalEventIdentityAndImmutableSource() throws Exception {
        assertThat(source()).contains("WHERE event_domain='IVR_EVENT' AND event_id=?", "payload_redacted::text AS source");
        assertThat(source()).doesNotContain("UPDATE ivr.call_event SET payload", "UPDATE ivr.call_event SET event_id");
        try (var fixture = new Fixture()) {
            var event = fixture.repository.event("event", fixture.witness).orElseThrow();
            assertThat(new IvrCallEventCodec(null).verify(event).eventId()).isEqualTo("event");
            assertThat(fixture.bindings.getLast()).containsExactly("event");
            assertThat(fixture.repository.sequenceExists("call", 1, fixture.witness)).isTrue();
        }
    }
    @Test void locksSessionBeforeCallAndTask() throws Exception {
        String service = Files.readString(Path.of("src/main/java/com/onecall/core/ivr/internal/callevent/DefaultIvrCallEventService.java"));
        assertThat(service.indexOf("inbound.session(invocation.callId(), true)")).isLessThan(service.indexOf("inbound.call(invocation.callId(), true)"));
        assertThat(service.indexOf("codec.seal(invocation")).isLessThan(service.indexOf("repository.lockTask("));
        assertThat(source()).contains("status,claimed_call_id", "FOR UPDATE");
        try (var fixture = new Fixture()) {
            fixture.repository.lockTask(UUID.randomUUID(), "call", fixture.witness);
            assertThatThrownBy(() -> fixture.repository.lockTask(UUID.randomUUID(), "other", fixture.witness)).isInstanceOf(RuntimeException.class);
        }
    }
    @Test void insertsConflictingSequenceAsNull() throws Exception {
        assertThat(source()).contains("event.sequenceNo()", "payload_redacted,payload_sha256");
        String service = Files.readString(Path.of("src/main/java/com/onecall/core/ivr/internal/callevent/DefaultIvrCallEventService.java"));
        assertThat(service).contains("collision ? null : command.sequenceNo()", "quarantine(\"SEQUENCE_CONFLICT\")");
        try (var fixture = new Fixture()) {
            fixture.repository.insert(fixture.event(null), fixture.witness);
            assertThat(fixture.bindings.getLast().get(3)).isNull();
            assertThat(fixture.bindings.getLast().get(8).toString()).contains("\"sequenceNo\":1");
        }
    }
    @Test void writesOnlyForwardOwnedFacts() throws Exception {
        assertThat(source()).contains("if (after.revision() != before.revision())", "WHERE id=? AND revision=?", "WHERE call_id=? AND revision=?");
        assertThat(source()).contains("claimed_call_id=? AND revision=?", "taskRevision");
        assertThat(source()).doesNotContain("SET started_at=", "UPDATE entitlement_metering.", "DELETE FROM");
        try (var fixture = new Fixture()) {
            var proposal = IvrCallEventSemantics.propose(command("CALLER_LEG_ANSWERED", "caller", 0, Map.of()), state(), TIME, TIME, true);
            fixture.repository.apply("call", null, state(), proposal, TIME, fixture.witness);
            assertThat(fixture.statements.stream().filter(sql -> sql.startsWith("INSERT INTO ivr.call_leg"))).hasSize(1);
            assertThat(fixture.statements).noneMatch(sql -> sql.startsWith("UPDATE ivr.call_record"));
            fixture.statements.clear();
            var terminal = IvrCallEventSemantics.propose(command("CALL_TERMINATED", null, 10, terminal()), state(), TIME, TIME, true);
            fixture.repository.apply("call", UUID.randomUUID(), state(), terminal, TIME, fixture.witness);
            assertThat(fixture.statements.stream().filter(sql -> sql.startsWith("UPDATE ivr."))).hasSize(2);
            assertThat(fixture.bindings.getLast()).contains("FAILED", "CALLER_HANGUP_BEFORE_BRIDGE", 7L);
        }
    }
    @Test void finalizesReceiptOnceWithRevisionGuard() throws Exception {
        assertThat(source()).contains("processing_status='RECEIVED' AND revision=1", "processing_status=?,reason_code=?,revision=revision+1");
        try (var fixture = new Fixture()) {
            for (int count : List.of(0, 2)) {
                fixture.affected = count;
                assertThatThrownBy(() -> fixture.repository.finish(fixture.event(1), IvrCallEventSemantics.ignore("HEARTBEAT_IGNORED"), UUID.randomUUID(), UUID.randomUUID(), UUID.randomUUID(), fixture.witness)).isInstanceOf(RuntimeException.class);
            }
        }
    }
    @Test void publishesExactEventOutboxAndSafeAudit() throws Exception {
        assertThat(source()).contains("'IVR_EVENT'", "'CALL_RECORD'", "'CALL_EVENT_APPLIED'", "\"call_event:\"", "audit.append_fact", "\"authoritativeSeconds\"");
        assertThat(source()).doesNotContain("INSERT INTO platform.outbox", "INSERT INTO audit.", "payload.put(\"ciphertext\"");
        try (var fixture = new Fixture()) {
            for (var proposal : List.of(IvrCallEventSemantics.ignore("HEARTBEAT_IGNORED"), IvrCallEventSemantics.quarantine("LEG_UNKNOWN"),
                    new IvrCallEventSemantics.Proposal("APPLIED", null, state(), false, false))) {
                fixture.statements.clear(); fixture.bindings.clear();
                fixture.repository.finish(fixture.event(1), proposal, UUID.randomUUID(), UUID.randomUUID(), UUID.randomUUID(), fixture.witness);
                fixture.repository.audit(fixture.event(1), proposal, UUID.randomUUID(), UUID.randomUUID(), UUID.randomUUID(), fixture.witness);
                assertThat(fixture.statements.stream().filter(sql -> sql.contains("outbox_append"))).hasSize(proposal.status().equals("APPLIED") ? 1 : 0);
                assertThat(fixture.statements.stream().filter(sql -> sql.contains("audit.append_fact"))).hasSize(1);
                assertThat(fixture.bindings.toString()).doesNotContain("v1.key.body", "verified body", "callerNumber");
            }
        }
    }
    @Test void usesInsertSavepointForNamedRaces() throws Exception {
        String service = Files.readString(Path.of("src/main/java/com/onecall/core/ivr/internal/callevent/DefaultIvrCallEventService.java"));
        assertThat(service).contains("transaction.createSavepoint()", "transaction.rollbackToSavepoint(savepoint)", "transaction.releaseSavepoint(savepoint)", "uq_call_event_domain_id", "uq_call_event_sequence");
        assertThat(service.indexOf("repository.insert(event")).isLessThan(service.indexOf("repository.apply("));
        var fixture = new IvrCallEventServiceTests.Fixture();
        fixture.service.ingestIvrCallEvent(fixture.invocation);
        var ordered = org.mockito.Mockito.inOrder(fixture.transaction, fixture.repository);
        ordered.verify(fixture.transaction).createSavepoint();
        ordered.verify(fixture.repository).insert(org.mockito.ArgumentMatchers.any(), org.mockito.ArgumentMatchers.eq(fixture.witness));
        ordered.verify(fixture.transaction).releaseSavepoint(org.mockito.ArgumentMatchers.any());
        ordered.verify(fixture.repository).apply(org.mockito.ArgumentMatchers.any(), org.mockito.ArgumentMatchers.any(), org.mockito.ArgumentMatchers.any(),
                org.mockito.ArgumentMatchers.any(), org.mockito.ArgumentMatchers.any(), org.mockito.ArgumentMatchers.any());
    }
    @Test void rejectsWrongWitnessAndAffectedRowCounts() throws Exception {
        var repository = new JooqIvrCallEventRepository(org.mockito.Mockito.mock(javax.sql.DataSource.class), org.mockito.Mockito.mock(org.jooq.DSLContext.class));
        assertThatThrownBy(() -> repository.event("event", null)).isInstanceOf(com.onecall.core.ivr.internal.inboundresolve.IvrInboundResolveException.class);
        assertThatThrownBy(() -> repository.state("call", new com.onecall.core.ivr.internal.inboundresolve.IvrInboundResolveRepository.Witness("forged", 1, 2))).isInstanceOf(com.onecall.core.ivr.internal.inboundresolve.IvrInboundResolveException.class);
        try (var fixture = new Fixture()) {
            for (int count : List.of(0, 2)) {
                fixture.affected = count;
                assertThatThrownBy(() -> fixture.repository.insert(fixture.event(1), fixture.witness)).isInstanceOf(RuntimeException.class);
            }
            fixture.role = "entitlement_metering_role";
            assertThatThrownBy(() -> fixture.repository.event("event", fixture.witness)).isInstanceOf(RuntimeException.class);
            fixture.role = "ivr_role"; TransactionSynchronizationManager.setCurrentTransactionReadOnly(true);
            assertThatThrownBy(() -> fixture.repository.insert(fixture.event(1), fixture.witness)).isInstanceOf(RuntimeException.class);
        }
    }
}
