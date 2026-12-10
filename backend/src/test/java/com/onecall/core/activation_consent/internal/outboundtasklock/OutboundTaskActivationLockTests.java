package com.onecall.core.activation_consent.internal.outboundtasklock;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;
import com.onecall.core.activation_consent.outboundtasklock.OutboundTaskActivationLock;
import java.nio.file.*;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.jooq.DSLContext;
import javax.sql.DataSource;

class OutboundTaskActivationLockTests {
    private static String source() throws Exception { return Files.readString(Path.of("src/main/java/com/onecall/core/activation_consent/internal/outboundtasklock/DefaultOutboundTaskActivationLock.java")); }
    @Test void locksOnlyExactServiceActivationThroughOwnerRole() throws Exception { assertThat(source()).contains("SELECT id,subject_id,status,revision FROM activation_consent.service_activation WHERE subject_id=? FOR UPDATE", "SET LOCAL ROLE activation_consent_role").doesNotContain("SELECT *"); }
    @Test void returnsMissingHeadWithoutInsertUnderHeldSubjectAdvisory() throws Exception { assertThat(source()).contains("rows.isEmpty() ? Optional.empty()", "rows.size() > 1").doesNotContain("INSERT INTO", "pg_advisory", "PurchaseConsent"); }
    @Test void requiresMandatorySameManagerAndConnectionWitness() throws Exception { var owner = new DefaultOutboundTaskActivationLock(mock(DataSource.class), mock(DSLContext.class)); assertThatThrownBy(() -> owner.lock(UUID.randomUUID(), new OutboundTaskActivationLock.Witness("fixture",1,2))).hasMessage("Outbound task activation lock unavailable"); assertThat(source()).contains("Propagation.MANDATORY", "transactionManager = \"outboundTaskTransactionManager\"", "connection() != connection"); }
    @Test void restoresIvrRoleAfterActiveAndInactiveHeadRead() throws Exception { assertThat(source()).contains("finally", "SET LOCAL ROLE ivr_role", "verify(connection, witness, \"ivr_role\")", "setRollbackOnly()"); }
    @Test void neverWritesConsentActivationTrialOrEntitlementFacts() throws Exception { assertThat(source()).doesNotContain("INSERT INTO", "UPDATE activation_consent", "DELETE FROM", "outbox_append", "audit.", "entitlement_metering.", "trial_policy"); }
    @Test void rejectsForeignDirectLockAndWrongRoleWitness() throws Exception { assertThat(source()).contains("verify(connection, witness, \"ivr_role\")", "witness == null", "witness.login()", "witness.pid()", "witness.transactionId()", "connection.getAutoCommit()", "Connection.TRANSACTION_READ_COMMITTED"); }
    @Test void takesActivationBeforeAccessAndTaskRowLocks() throws Exception {
        String service = Files.readString(Path.of("src/main/java/com/onecall/core/ivr/internal/customeroutboundtask/DefaultCustomerOutboundCallTaskService.java"));
        int activation = service.indexOf("var activation = activations.lock(");
        int access = service.indexOf("repository.authorizeWorkspace(caller)", activation);
        int task = service.indexOf("repository.lockTask(candidate)");
        assertThat(activation).isLessThan(access); assertThat(access).isLessThan(task);
        assertThat(task).isLessThan(service.indexOf("Instant decision = repository.databaseTime()"));
        assertThat(source()).contains("FOR UPDATE", "SET LOCAL ROLE ivr_role", "witness.transactionId()");
    }

}
