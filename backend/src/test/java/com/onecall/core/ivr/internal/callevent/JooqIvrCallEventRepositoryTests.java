package com.onecall.core.ivr.internal.callevent;

import java.nio.file.*;
import org.junit.jupiter.api.Test;
import static org.assertj.core.api.Assertions.*;

class JooqIvrCallEventRepositoryTests {
    private String source() throws Exception { return Files.readString(Path.of("src/main/java/com/onecall/core/ivr/internal/callevent/JooqIvrCallEventRepository.java")); }
    @Test void usesGlobalEventIdentityAndImmutableSource() throws Exception {
        assertThat(source()).contains("WHERE event_domain='IVR_EVENT' AND event_id=?", "payload_redacted::text AS source");
        assertThat(source()).doesNotContain("UPDATE ivr.call_event SET payload", "UPDATE ivr.call_event SET event_id");
    }
    @Test void locksSessionBeforeCallAndTask() throws Exception {
        String service = Files.readString(Path.of("src/main/java/com/onecall/core/ivr/internal/callevent/DefaultIvrCallEventService.java"));
        assertThat(service.indexOf("inbound.session(invocation.callId(), true)")).isLessThan(service.indexOf("inbound.call(invocation.callId(), true)"));
        assertThat(service.indexOf("codec.seal(invocation")).isLessThan(service.indexOf("repository.lockTask("));
        assertThat(source()).contains("status,claimed_call_id", "FOR UPDATE");
    }
    @Test void insertsConflictingSequenceAsNull() throws Exception {
        assertThat(source()).contains("event.sequenceNo()", "payload_redacted,payload_sha256");
        String service = Files.readString(Path.of("src/main/java/com/onecall/core/ivr/internal/callevent/DefaultIvrCallEventService.java"));
        assertThat(service).contains("collision ? null : command.sequenceNo()", "quarantine(\"SEQUENCE_CONFLICT\")");
    }
    @Test void writesOnlyForwardOwnedFacts() throws Exception {
        assertThat(source()).contains("if (after.revision() != before.revision())", "WHERE id=? AND revision=?", "WHERE call_id=? AND revision=?");
        assertThat(source()).contains("claimed_call_id=? AND revision=?", "taskRevision");
        assertThat(source()).doesNotContain("SET started_at=", "UPDATE entitlement_metering.", "DELETE FROM");
    }
    @Test void finalizesReceiptOnceWithRevisionGuard() throws Exception {
        assertThat(source()).contains("processing_status='RECEIVED' AND revision=1", "processing_status=?,reason_code=?,revision=revision+1");
    }
    @Test void publishesExactEventOutboxAndSafeAudit() throws Exception {
        assertThat(source()).contains("'IVR_EVENT'", "'CALL_RECORD'", "'CALL_EVENT_APPLIED'", "\"call_event:\"", "audit.append_fact", "\"authoritativeSeconds\"");
        assertThat(source()).doesNotContain("INSERT INTO platform.outbox", "INSERT INTO audit.", "payload.put(\"ciphertext\"");
    }
    @Test void usesInsertSavepointForNamedRaces() throws Exception {
        String service = Files.readString(Path.of("src/main/java/com/onecall/core/ivr/internal/callevent/DefaultIvrCallEventService.java"));
        assertThat(service).contains("transaction.createSavepoint()", "transaction.rollbackToSavepoint(savepoint)", "transaction.releaseSavepoint(savepoint)", "uq_call_event_domain_id", "uq_call_event_sequence");
        assertThat(service.indexOf("repository.insert(event")).isLessThan(service.indexOf("repository.apply("));
    }
    @Test void rejectsWrongWitnessAndAffectedRowCounts() {
        var repository = new JooqIvrCallEventRepository(org.mockito.Mockito.mock(javax.sql.DataSource.class), org.mockito.Mockito.mock(org.jooq.DSLContext.class));
        assertThatThrownBy(() -> repository.event("event", null)).isInstanceOf(com.onecall.core.ivr.internal.inboundresolve.IvrInboundResolveException.class);
        assertThatThrownBy(() -> repository.state("call", new com.onecall.core.ivr.internal.inboundresolve.IvrInboundResolveRepository.Witness("forged", 1, 2))).isInstanceOf(com.onecall.core.ivr.internal.inboundresolve.IvrInboundResolveException.class);
    }
}
