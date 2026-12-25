package com.onecall.archtests;

import static org.assertj.core.api.Assertions.*;
import com.onecall.core.ivr.internal.inboundresolve.*;
import com.onecall.core.subject_number.internal.ivrinbound.IvrSubjectIdentityConfiguration;
import com.onecall.core.entitlement_metering.internal.ivrreservation.IvrCallUsageReservationConfiguration;
import java.nio.file.*;
import java.util.*;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;

class IvrInboundResolveConfigurationTests {
    private String source()throws Exception{return Files.readString(Path.of("src/main/java/com/onecall/core/ivr/internal/inboundresolve/IvrInboundPersistenceConfiguration.java"));}
    @Test void keepsDefaultBootstrapNonWebAndPoolFree(){new ApplicationContextRunner().withUserConfiguration(IvrInboundPersistenceConfiguration.class,IvrSubjectIdentityConfiguration.class,IvrCallUsageReservationConfiguration.class).run(context->{assertThat(context).hasNotFailed();assertThat(context).doesNotHaveBean(javax.sql.DataSource.class);assertThat(context).doesNotHaveBean(IvrInboundResolveService.class);});}
    @Test void requiresExplicitPersistenceAndExternalCredentials(){for(var properties:List.of(new IvrInboundPersistenceProperties(null,null,null),new IvrInboundPersistenceProperties("jdbc:h2:mem:test","login","password"),new IvrInboundPersistenceProperties("jdbc:postgresql://localhost/db","login",""))){assertThatThrownBy(properties::validate).isInstanceOf(IvrInboundResolveException.class);assertThat(properties.toString()).doesNotContain("password","localhost");}new IvrInboundPersistenceProperties("jdbc:postgresql://localhost/db","login","secret").validate();}
    @Test void rejectsMissingAmbiguousAndUnavailableProviders(){new ApplicationContextRunner().withUserConfiguration(IvrInboundUnavailableProviders.class).run(context->{assertThatThrownBy(()->IvrInboundProviders.required(context.getBean(IvrInboundProviders.ApprovedInputs.class).current())).isInstanceOf(IvrInboundResolveException.class);});}
    @Test void admitsOnlyExactRuntimeRoleClosure()throws Exception{String sql=Files.readString(Path.of("src/main/java/com/onecall/core/ivr/internal/inboundresolve/JooqIvrInboundResolveRepository.java"));assertThat(sql).contains("Set.of(\"ivr_role\", \"subject_number_role\", \"entitlement_metering_role\", \"activation_consent_role\")","rolinherit","admin_option","rolsuper","rolbypassrls","pg_catalog.aclexplode","pg_catalog.pg_auth_members");assertThat(sql).doesNotContain("GRANT ","CREATE ROLE ");}
    @Test void rejectsWrongManagerConnectionAndTransactionSettings()throws Exception {
        assertThat(source()).contains("manager.getDataSource() != source","!manager.isRollbackOnCommitFailure()","transaction.getTimeout() != 5","PROPAGATION_REQUIRES_NEW","ISOLATION_READ_COMMITTED","write.isReadOnly() || !read.isReadOnly()","write.getTransactionManager() != read.getTransactionManager()");
        for(String fault:List.of("connection","rollback","timeout","propagation","isolation","write-readonly","read-write","different-manager")) {
            var source=org.mockito.Mockito.mock(javax.sql.DataSource.class);var dsl=org.mockito.Mockito.mock(org.jooq.DSLContext.class);
            var manager=new org.springframework.jdbc.datasource.DataSourceTransactionManager(fault.equals("connection")?org.mockito.Mockito.mock(javax.sql.DataSource.class):source);
            manager.setRollbackOnCommitFailure(!fault.equals("rollback"));
            var write=new org.springframework.transaction.support.TransactionTemplate(manager);var read=new org.springframework.transaction.support.TransactionTemplate(manager);
            for(var transaction:List.of(write,read)){transaction.setTimeout(5);transaction.setPropagationBehavior(org.springframework.transaction.TransactionDefinition.PROPAGATION_REQUIRES_NEW);transaction.setIsolationLevel(org.springframework.transaction.TransactionDefinition.ISOLATION_READ_COMMITTED);}
            read.setReadOnly(true);
            switch(fault) {
                case "timeout" -> write.setTimeout(4);
                case "propagation" -> write.setPropagationBehavior(org.springframework.transaction.TransactionDefinition.PROPAGATION_REQUIRED);
                case "isolation" -> read.setIsolationLevel(org.springframework.transaction.TransactionDefinition.ISOLATION_SERIALIZABLE);
                case "write-readonly" -> write.setReadOnly(true);
                case "read-write" -> read.setReadOnly(false);
                case "different-manager" -> {var other=new org.springframework.jdbc.datasource.DataSourceTransactionManager(source);other.setRollbackOnCommitFailure(true);read.setTransactionManager(other);}
            }
            assertThatThrownBy(()->org.springframework.test.util.ReflectionTestUtils.invokeMethod(new IvrInboundPersistenceConfiguration(),"ivrInboundResolveService",source,dsl,write,read,
                    new IvrInboundPersistenceProperties("jdbc:postgresql://localhost/db","login","disposable"),null,null,null,null,null,null))
                .as(fault).isInstanceOf(IvrInboundResolveException.class);
            org.mockito.Mockito.verifyNoInteractions(source,dsl);
        }
    }
    @Test void bindsBothOwnersToOneInboundTransaction()throws Exception{for(String owner:List.of("subject_number/internal/ivrinbound/IvrSubjectIdentityConfiguration.java","entitlement_metering/internal/ivrreservation/IvrCallUsageReservationConfiguration.java")){String source=Files.readString(Path.of("src/main/java/com/onecall/core/"+owner));assertThat(source).contains("@Qualifier(\"ivrInboundDataSource\")","@Qualifier(\"ivrInboundDsl\")","onecall.ivr-inbound.enabled","Profile(\"persistence\")");}assertThat(source()).contains("new TransactionAwareDataSourceProxy(source)","withExecuteLogging(false)","StatementType.PREPARED_STATEMENT");}
}
