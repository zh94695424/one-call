package com.onecall.core.ivr.internal.activationconfirm;

import java.nio.file.*;
import java.util.*;
import org.junit.jupiter.api.Test;
import static org.assertj.core.api.Assertions.*;

class JooqIvrActivationConfirmRepositoryTests {
    private String source() throws Exception { return Files.readString(Path.of("src/main/java/com/onecall/core/ivr/internal/activationconfirm/JooqIvrActivationConfirmRepository.java")); }
    private String service() throws Exception { return Files.readString(Path.of("src/main/java/com/onecall/core/ivr/internal/activationconfirm/DefaultIvrActivationConfirmService.java")); }
    @Test void usesOnlyPreparedOwnedSqlAndPublicFunctions() throws Exception {
        assertThat(source()).contains("caller_number_binding_id=? AND state='OPEN'", "platform.idempotency_begin('IVR_CONFIRM',?,?)", "platform.idempotency_complete(?,?,'ACTIVATION_CONFIRMATION'")
                .doesNotContain("SELECT *", "INSERT INTO platform.", "UPDATE platform.", "INSERT INTO activation_consent", "UPDATE subject_number");
        var repository = new JooqIvrActivationConfirmRepository(new org.springframework.jdbc.datasource.DriverManagerDataSource(), org.jooq.impl.DSL.using(org.jooq.SQLDialect.POSTGRES));
        assertThatThrownBy(() -> repository.hasOpenCurrentBindingRisk(UUID.randomUUID(), new com.onecall.core.ivr.internal.inboundresolve.IvrInboundResolveRepository.Witness("login", 1, 1))).isInstanceOf(com.onecall.core.ivr.internal.inboundresolve.IvrInboundResolveException.class);
    }
    @Test void ordersAdvisoryParentOwnerAccessAndIdempotencyLocks() throws Exception {
        String service = service(); var tokens = List.of("inbound.lock(\"ivr.caller:", "inbound.lock(\"subject_number.number:", "inbound.lock(\"subject_number.subject:", "inbound.session(", "activations.lockServiceActivation(", "verifyParents(", "repository.hasOpenCurrentBindingRisk(", "lockAccess(discovered", "repository.begin(");
        int previous = -1; for (String token : tokens) { int offset = service.indexOf(token); assertThat(offset).as(token).isGreaterThan(previous); previous = offset; }
    }
    @Test void freezesPurposeSourceAndRedactedCompletionExactly() throws Exception {
        assertThat(source()).contains("'ACTIVATION_NEXT_ACTION','IVR_CONFIRM'", "platform.outbox_append('IVR_CONFIRM',?,'IVR_DECISION',?,'IVR_CONFIRMATION_DECIDED'", "\"ivr_decision:\" + stored.id()", "'ACTIVATION_CONFIRMATION'", "'IVR_CONFIRMATION_DECIDED'", "IVR_ACTIVATION_CONFIRM").doesNotContain("payload.put(\"decidedAt\"");
        String payload = source().substring(source().indexOf("var payload ="), source().indexOf("String canonical ="));
        var keys = java.util.regex.Pattern.compile("payload.put\\(\"([^\"]+)\"").matcher(payload).results().map(match -> match.group(1)).toList();
        assertThat(keys).containsExactlyInAnyOrder("decisionId", "callId", "purpose", "action", "reasonCode", "reservationId", "taskId", "authorizedRecordingSeconds", "authorizationExpiresAt");
    }
    @Test void confirmsSessionWithRevisionAndDatabaseTime() throws Exception {
        assertThat(source()).contains("status='CONFIRMED',confirmed_subject_id=subject_id,confirmed_at=clock_timestamp()", "revision=revision+1 WHERE id=? AND revision=? AND status='RECEIVED' AND trusted_caller", "confirmed_subject_id IS NULL AND confirmed_at IS NULL");
        assertThat(source()).doesNotContain("UPDATE ivr.ivr_decision", "Instant.now(");
    }
    @Test void claimsLinksAndReservesOnlyOneOriginalTask() throws Exception {
        String selector = Files.readString(Path.of("src/main/java/com/onecall/core/ivr/internal/inboundresolve/IvrCallActionSelector.java"));
        assertThat(selector).contains("context.claimAndLink().test(candidate, call)", "usage.reserve(", "observed.id().equals(candidate.id())", "rollbackToSavepoint(savepoint)", "releaseSavepoint(savepoint)");
        assertThat(service()).contains("status.createSavepoint()", "repository.confirm(", "inbound.appendClaim(");
    }
    @Test void failsClosedOnWitnessSqlAndRestorationFaults() throws Exception {
        assertThat(source()).contains("verify(physical, witness)", "physical.isReadOnly() != TransactionSynchronizationManager.isCurrentTransactionReadOnly()", "Connection.TRANSACTION_READ_COMMITTED", "catch (RuntimeException failure) { poison();", "setRollbackOnly()");
        assertThat(service()).contains("finally { inbound.restore(witness); }");
        var transaction = JooqIvrActivationConfirmRepository.class.getMethod("hasOpenCurrentBindingRisk", UUID.class, com.onecall.core.ivr.internal.inboundresolve.IvrInboundResolveRepository.Witness.class).getAnnotation(org.springframework.transaction.annotation.Transactional.class);
        assertThat(transaction.propagation()).isEqualTo(org.springframework.transaction.annotation.Propagation.MANDATORY);
    }
}
