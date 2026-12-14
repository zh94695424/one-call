package com.onecall.core.ivr.internal.customeroutboundtask;

import com.onecall.core.ivr.customeroutboundtask.CustomerOutboundCallTaskService;
import com.onecall.core.subject_number.outboundtaskdisplay.OutboundTaskBindingDisplay;
import com.onecall.core.activation_consent.outboundtasklock.OutboundTaskActivationLock;
import com.zaxxer.hikari.*;
import javax.sql.DataSource;
import org.jooq.DSLContext;
import org.jooq.SQLDialect;
import org.jooq.conf.*;
import org.jooq.impl.*;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.*;
import org.springframework.core.type.AnnotationMetadata;
import org.springframework.jdbc.datasource.*;
import org.springframework.transaction.TransactionDefinition;
import org.springframework.transaction.support.TransactionTemplate;

@Configuration(proxyBeanMethods = false)
@Profile("persistence")
@ConditionalOnProperty(prefix = "onecall.outbound-task", name = "enabled", havingValue = "true")
@EnableConfigurationProperties({OutboundTaskPersistenceProperties.class, OutboundTaskDisplaySettings.class})
@Import(OutboundTaskPersistenceConfiguration.UnavailableProvidersImport.class)
public class OutboundTaskPersistenceConfiguration {
    static class UnavailableProvidersImport implements DeferredImportSelector {
        @Override public String[] selectImports(AnnotationMetadata metadata) { return new String[] {OutboundTaskUnavailableProviders.class.getName()}; }
    }
    @Bean(destroyMethod = "close")
    HikariDataSource outboundTaskDataSource(OutboundTaskPersistenceProperties properties) {
        properties.validate();
        var configuration = new HikariConfig();
        configuration.setJdbcUrl(properties.url()); configuration.setUsername(properties.username()); configuration.setPassword(properties.password());
        configuration.setMaximumPoolSize(2); configuration.setMinimumIdle(0); configuration.setConnectionTimeout(2000);
        configuration.setPoolName("outbound-task");
        try { return new HikariDataSource(configuration); }
        catch (RuntimeException failure) { throw new IllegalStateException("Outbound task pool unavailable"); }
    }
    @Bean DataSourceTransactionManager outboundTaskTransactionManager(@Qualifier("outboundTaskDataSource") DataSource source) {
        var manager = new DataSourceTransactionManager(source); manager.setRollbackOnCommitFailure(true); return manager;
    }
    @Bean TransactionTemplate outboundTaskWriteTransaction(@Qualifier("outboundTaskTransactionManager") DataSourceTransactionManager manager) { return template(manager, false); }
    @Bean TransactionTemplate outboundTaskReadTransaction(@Qualifier("outboundTaskTransactionManager") DataSourceTransactionManager manager) { return template(manager, true); }
    private static TransactionTemplate template(DataSourceTransactionManager manager, boolean readOnly) {
        var template = new TransactionTemplate(manager); template.setReadOnly(readOnly);
        template.setPropagationBehavior(TransactionDefinition.PROPAGATION_REQUIRES_NEW);
        template.setIsolationLevel(TransactionDefinition.ISOLATION_READ_COMMITTED); template.setTimeout(5); return template;
    }
    @Bean DSLContext outboundTaskDsl(@Qualifier("outboundTaskDataSource") DataSource source) {
        var configuration = new DefaultConfiguration(); configuration.set(SQLDialect.POSTGRES);
        configuration.set(new Settings().withExecuteLogging(false).withParamType(ParamType.INDEXED).withStatementType(StatementType.PREPARED_STATEMENT));
        configuration.set(new DataSourceConnectionProvider(new TransactionAwareDataSourceProxy(source))); return DSL.using(configuration);
    }
    @Bean CustomerOutboundCallTaskService customerOutboundCallTaskService(@Qualifier("outboundTaskDataSource") DataSource source,
            @Qualifier("outboundTaskDsl") DSLContext dsl, @Qualifier("outboundTaskWriteTransaction") TransactionTemplate write,
            @Qualifier("outboundTaskReadTransaction") TransactionTemplate read, OutboundTaskPersistenceProperties properties,
            @Qualifier("outboundTaskBindingDisplay") OutboundTaskBindingDisplay displays,
            @Qualifier("outboundTaskActivationLock") OutboundTaskActivationLock activations,
            @Qualifier("outboundTaskPhoneCipher") OutboundTaskPhoneCipher cipher, OutboundTaskDisplaySettings settings,
            ObjectProvider<OutboundTaskPhoneCipher> ciphers, ObjectProvider<OutboundTaskBindingDisplay> displayCandidates,
            ObjectProvider<OutboundTaskActivationLock> activationCandidates) {
        if (ciphers.stream().count() != 1 || ciphers.getObject() != cipher || displayCandidates.stream().count() != 1
                || displayCandidates.getObject() != displays || activationCandidates.stream().count() != 1 || activationCandidates.getObject() != activations)
            throw new IllegalStateException("Outbound task providers ambiguous");
        for (var transaction : java.util.List.of(write, read))
            if (!(transaction.getTransactionManager() instanceof DataSourceTransactionManager manager) || manager.getDataSource() != source
                    || !manager.isRollbackOnCommitFailure() || transaction.getTimeout() != 5
                    || transaction.getPropagationBehavior() != TransactionDefinition.PROPAGATION_REQUIRES_NEW
                    || transaction.getIsolationLevel() != TransactionDefinition.ISOLATION_READ_COMMITTED) throw new IllegalStateException("Outbound task transaction configuration unavailable");
        if (write.isReadOnly() || !read.isReadOnly() || write.getTransactionManager() != read.getTransactionManager()) throw new IllegalStateException("Outbound task transaction configuration unavailable");
        var repository = new JooqOutboundCallTaskRepository(source, dsl, properties.username());
        repository.validateStartup();
        return new DefaultCustomerOutboundCallTaskService(write, read, repository, displays, activations, cipher, settings);
    }
}
