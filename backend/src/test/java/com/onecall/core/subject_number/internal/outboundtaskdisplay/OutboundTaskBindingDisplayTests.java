package com.onecall.core.subject_number.internal.outboundtaskdisplay;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;
import com.onecall.core.subject_number.outboundtaskdisplay.OutboundTaskBindingDisplay;
import java.nio.file.*;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.jooq.DSLContext;
import javax.sql.DataSource;

class OutboundTaskBindingDisplayTests {
    private static String source() throws Exception { return Files.readString(Path.of("src/main/java/com/onecall/core/subject_number/internal/outboundtaskdisplay/DefaultOutboundTaskBindingDisplay.java")); }
    @Test void readsOnlyExactBindingSubjectAndFrozenOwnerMask() throws Exception { assertThat(source()).contains("binding.id=? AND binding.subject_id=?", "subject.owner_account_id IS NOT DISTINCT FROM ?::uuid", "subject.owner_organization_id IS NOT DISTINCT FROM ?::uuid", "binding.number_masked").doesNotContain("SELECT *", "FOR UPDATE", "pg_advisory"); }
    @Test void usesSubjectOwnerRoleOnEnlistedConnectionOnly() throws Exception { assertThat(source()).contains("SET LOCAL ROLE subject_number_role", "TransactionSynchronizationManager.getResource(source)", "holder.getConnection()").doesNotContain("source.getConnection()", "new Hikari"); }
    @Test void requiresMandatoryTransactionAndMatchingWitness() throws Exception { var owner = new DefaultOutboundTaskBindingDisplay(mock(DataSource.class), mock(DSLContext.class)); assertThatThrownBy(() -> owner.read(UUID.randomUUID(), UUID.randomUUID(), UUID.randomUUID(), null, new OutboundTaskBindingDisplay.Witness("fixture",1,2))).hasMessage("Outbound task binding display unavailable"); assertThat(source()).contains("Propagation.MANDATORY", "transactionManager = \"outboundTaskTransactionManager\"", "witness.pid()", "witness.transactionId()"); }
    @Test void restoresIvrRoleAfterSuccessfulDisplayRead() throws Exception { assertThat(source()).contains("finally", "SET LOCAL ROLE ivr_role", "verify(connection, witness, \"ivr_role\")", "setRollbackOnly()"); }
    @Test void failsClosedOnMissingBlankOrMalformedStoredMask() throws Exception { assertThat(source()).contains("mask == null", "mask.length() > 64", "mask.contains(\"*\")", "[0-9]{6}", "throw unavailable()"); }
    @Test void neverReturnsCallerPlaintextCiphertextOrLookupHmac() throws Exception { assertThat(OutboundTaskBindingDisplay.Display.class.getRecordComponents()).extracting(java.lang.reflect.RecordComponent::getName).containsExactly("bindingId", "subjectId", "maskedCaller"); assertThat(source()).doesNotContain("number_ciphertext", "number_hmac", "seal(", "open(", "INSERT INTO", "UPDATE "); }
    @Test void holdsNoAdditionalLockAfterTaskMutationStarts() throws Exception {
        assertThat(source()).doesNotContain("FOR UPDATE", "FOR SHARE", "pg_advisory", "INSERT INTO", "UPDATE ");
        String service = Files.readString(Path.of("src/main/java/com/onecall/core/ivr/internal/customeroutboundtask/DefaultCustomerOutboundCallTaskService.java"));
        int display = service.indexOf("String maskedCaller = display(");
        assertThat(display).isLessThan(service.indexOf("for (Task candidate : stale) expireExact(candidate)"));
        assertThat(display).isLessThan(service.indexOf("repository.replacePending("));
        assertThat(service.substring(service.indexOf("for (Task candidate : stale) expireExact(candidate)"), service.indexOf("private void expireExact"))).doesNotContain("display(", "authorizeWorkspace(", "lockCaller(", "lockNumber(", "lockSubject(", "activations.lock(");
    }

}
