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

    @Test void marksRollbackOnRestorationOrConnectionWitnessFailure() throws Exception {
        for (boolean drift : java.util.List.of(false, true)) {
            var source = mock(DataSource.class); var dsl = mock(DSLContext.class); var connection = mock(java.sql.Connection.class);
            when(connection.getTransactionIsolation()).thenReturn(java.sql.Connection.TRANSACTION_READ_COMMITTED);
            var holder = new org.springframework.jdbc.datasource.ConnectionHolder(connection);
            org.springframework.transaction.support.TransactionSynchronizationManager.bindResource(source, holder);
            org.springframework.transaction.support.TransactionSynchronizationManager.setActualTransactionActive(true);
            try {
                var valid = org.jooq.impl.DSL.using(org.jooq.SQLDialect.POSTGRES).newRecord(org.jooq.impl.DSL.field("login", String.class), org.jooq.impl.DSL.field("role", String.class), org.jooq.impl.DSL.field("pid", Integer.class), org.jooq.impl.DSL.field("transaction_id", Long.class));
                valid.values("fixture", "ivr_role", 1, 2L);
                var owner = org.jooq.impl.DSL.using(org.jooq.SQLDialect.POSTGRES).newRecord(valid.fields()); owner.fromArray("fixture", "subject_number_role", 1, 2L);
                var wrong = org.jooq.impl.DSL.using(org.jooq.SQLDialect.POSTGRES).newRecord(valid.fields()); wrong.fromArray("fixture", "ivr_role", 99, 2L);
                doReturn(valid, owner, drift ? wrong : valid).when(dsl).fetchSingle(anyString());
                doReturn(org.jooq.impl.DSL.using(org.jooq.SQLDialect.POSTGRES).newResult(org.jooq.impl.DSL.field("binding_id", UUID.class))).when(dsl).fetch(anyString(), any(Object[].class));
                if (!drift) doThrow(new org.jooq.exception.DataAccessException("denied")).when(dsl).execute("SET LOCAL ROLE ivr_role");
                assertThatThrownBy(() -> new DefaultOutboundTaskBindingDisplay(source, dsl).read(UUID.randomUUID(), UUID.randomUUID(), UUID.randomUUID(), null, new OutboundTaskBindingDisplay.Witness("fixture", 1, 2)))
                        .hasMessage("Outbound task binding display unavailable");
                assertThat(holder.isRollbackOnly()).isTrue(); verify(dsl).execute("SET LOCAL ROLE ivr_role");
            } finally {
                org.springframework.transaction.support.TransactionSynchronizationManager.unbindResource(source);
                org.springframework.transaction.support.TransactionSynchronizationManager.clear();
            }
        }
    }
}
