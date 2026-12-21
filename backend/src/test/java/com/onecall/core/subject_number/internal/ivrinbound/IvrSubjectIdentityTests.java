package com.onecall.core.subject_number.internal.ivrinbound;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;
import com.onecall.core.subject_number.ivrinbound.IvrSubjectIdentity;
import java.nio.file.*;
import java.util.UUID;
import javax.sql.DataSource;
import org.jooq.DSLContext;
import org.junit.jupiter.api.Test;

class IvrSubjectIdentityTests {
    private String source()throws Exception{return Files.readString(Path.of("src/main/java/com/onecall/core/subject_number/internal/ivrinbound/DefaultIvrSubjectIdentity.java"));}
    @Test void reusesExactlyOneActiveBindingWithoutWrites()throws Exception{String source=source();assertThat(source.indexOf("if (active.size() == 1)")).isLessThan(source.indexOf("INSERT INTO"));assertThat(source).contains("active.size() > 1","Status.CONFLICT","Status.ACTIVE","subject.owner_account_id,subject.owner_organization_id");}
    @Test void createsOnlyUnownedUnverifiedIvrSubjectAndBinding()throws Exception{assertThat(source()).contains("business_subject(id,source) VALUES (?,'IVR')","'ACTIVE',clock_timestamp()","number.numberType(), number.ciphertext(), hmac, number.masked()").doesNotContain("INSERT INTO customer_iam","INSERT INTO activation_consent","INSERT INTO entitlement_metering");assertThat(new IvrSubjectIdentity.ObservedNumber("MOBILE","v1.key.cipher","a".repeat(64),"123***45").toString()).isEqualTo("ObservedNumber[redacted]");}
    @Test void refusesDisabledAndAllowsRetiredHistory()throws Exception{assertThat(source()).contains("binding.status IN ('ACTIVE','DISABLED')","IVR_NUMBER_BINDING_DISABLED","if (number == null) return new Identity(Status.ABSENT").doesNotContain("UPDATE subject_number.caller_number_binding");}
    @Test void classifiesUniqueLoserOnlyAfterWholeRollback()throws Exception{assertThat(source()).doesNotContain("catch (org.jooq","23505","createSavepoint","commit(","rollback(");String service=Files.readString(Path.of("src/main/java/com/onecall/core/ivr/internal/inboundresolve/DefaultIvrInboundResolveService.java"));assertThat(service).contains("attempt < 2","uniqueRace(failure)","uq_binding_active_number");}
    @Test void requiresMandatorySameConnectionAndNumberLockOrder()throws Exception{var owner=new DefaultIvrSubjectIdentity(mock(DataSource.class),mock(DSLContext.class));assertThatThrownBy(()->owner.discover("a".repeat(64),new IvrSubjectIdentity.Witness("login",1,2))).isInstanceOf(IllegalStateException.class);assertThat(source()).contains("Propagation.MANDATORY","ivrInboundTransactionManager","TransactionSynchronizationManager.getResource(source)","subject_number.number:","witness.transactionId()","witness.pid()").doesNotContain("source.getConnection()");}
    @Test void restoresOwnerRoleAndPropagatesTechnicalFailure()throws Exception{
        var source=mock(DataSource.class);var dsl=mock(DSLContext.class);var connection=mock(java.sql.Connection.class);when(connection.getTransactionIsolation()).thenReturn(java.sql.Connection.TRANSACTION_READ_COMMITTED);
        var holder=new org.springframework.jdbc.datasource.ConnectionHolder(connection);var sync=org.springframework.transaction.support.TransactionSynchronizationManager.class;
        org.springframework.transaction.support.TransactionSynchronizationManager.bindResource(source,holder);org.springframework.transaction.support.TransactionSynchronizationManager.setActualTransactionActive(true);
        try{
            var factory=org.jooq.impl.DSL.using(org.jooq.SQLDialect.POSTGRES);var valid=factory.newRecord(org.jooq.impl.DSL.field("login",String.class),org.jooq.impl.DSL.field("role",String.class),org.jooq.impl.DSL.field("pid",Integer.class),org.jooq.impl.DSL.field("transaction_id",Long.class));valid.values("login","ivr_role",1,2L);
            var owner=factory.newRecord(valid.fields());owner.fromArray("login","subject_number_role",1,2L);doReturn(valid,owner).when(dsl).fetchSingle(anyString());doThrow(new org.jooq.exception.DataAccessException("fault")).when(dsl).fetch(anyString(),any(Object[].class));doThrow(new org.jooq.exception.DataAccessException("restore fault")).when(dsl).execute("SET LOCAL ROLE ivr_role");
            assertThatThrownBy(()->new DefaultIvrSubjectIdentity(source,dsl).discover("a".repeat(64),new IvrSubjectIdentity.Witness("login",1,2))).isInstanceOf(IllegalStateException.class);assertThat(holder.isRollbackOnly()).isTrue();verify(dsl).execute("SET LOCAL ROLE ivr_role");
        }finally{org.springframework.transaction.support.TransactionSynchronizationManager.unbindResource(source);org.springframework.transaction.support.TransactionSynchronizationManager.clear();}
    }
}
