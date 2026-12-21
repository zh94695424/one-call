package com.onecall.core.ivr.internal.inboundresolve;

import com.onecall.core.entitlement_metering.ivrreservation.IvrCallUsageReservation;
import com.onecall.core.ivr.internal.customeroutboundtask.OutboundTaskPhoneCipher;
import com.onecall.core.subject_number.ivrinbound.IvrSubjectIdentity;
import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;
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
@ConditionalOnProperty(prefix = "onecall.ivr-inbound", name = "enabled", havingValue = "true")
@EnableConfigurationProperties(IvrInboundPersistenceProperties.class)
@Import(IvrInboundPersistenceConfiguration.UnavailableProvidersImport.class)
public class IvrInboundPersistenceConfiguration {
    static class UnavailableProvidersImport implements DeferredImportSelector {
        public String[] selectImports(AnnotationMetadata metadata) { return new String[] {IvrInboundUnavailableProviders.class.getName()}; }
    }
    @Bean(destroyMethod = "close")
    HikariDataSource ivrInboundDataSource(IvrInboundPersistenceProperties properties) {
        properties.validate();
        var config = new HikariConfig();
        config.setJdbcUrl(properties.url()); config.setUsername(properties.username()); config.setPassword(properties.password());
        config.setMaximumPoolSize(2); config.setMinimumIdle(0); config.setConnectionTimeout(2000); config.setPoolName("ivr-inbound");
        try { return new HikariDataSource(config); }
        catch (RuntimeException failure) { throw IvrInboundResolveException.unavailable(); }
    }
    @Bean DataSourceTransactionManager ivrInboundTransactionManager(@Qualifier("ivrInboundDataSource") DataSource source) {
        var manager = new DataSourceTransactionManager(source); manager.setRollbackOnCommitFailure(true); return manager;
    }
    @Bean TransactionTemplate ivrInboundWriteTransaction(@Qualifier("ivrInboundTransactionManager") DataSourceTransactionManager manager) { return template(manager, false); }
    @Bean TransactionTemplate ivrInboundReadTransaction(@Qualifier("ivrInboundTransactionManager") DataSourceTransactionManager manager) { return template(manager, true); }
    private static TransactionTemplate template(DataSourceTransactionManager manager, boolean readOnly) {
        var template = new TransactionTemplate(manager); template.setReadOnly(readOnly); template.setTimeout(5);
        template.setPropagationBehavior(TransactionDefinition.PROPAGATION_REQUIRES_NEW);
        template.setIsolationLevel(TransactionDefinition.ISOLATION_READ_COMMITTED); return template;
    }
    @Bean DSLContext ivrInboundDsl(@Qualifier("ivrInboundDataSource") DataSource source) {
        var config = new DefaultConfiguration(); config.set(SQLDialect.POSTGRES);
        config.set(new Settings().withExecuteLogging(false).withParamType(ParamType.INDEXED).withStatementType(StatementType.PREPARED_STATEMENT));
        config.set(new DataSourceConnectionProvider(new TransactionAwareDataSourceProxy(source))); return DSL.using(config);
    }
    @Bean IvrInboundResolveService ivrInboundResolveService(@Qualifier("ivrInboundDataSource") DataSource source,
            @Qualifier("ivrInboundDsl") DSLContext dsl, @Qualifier("ivrInboundWriteTransaction") TransactionTemplate write,
            @Qualifier("ivrInboundReadTransaction") TransactionTemplate read, IvrInboundPersistenceProperties properties,
            ObjectProvider<IvrSubjectIdentity> identities, ObjectProvider<IvrCallUsageReservation> reservations,
            ObjectProvider<OutboundTaskPhoneCipher> phones, ObjectProvider<IvrInboundProviders.NumberIndex> numbers,
            ObjectProvider<IvrInboundProviders.ApprovedInputs> inputs, ObjectProvider<IvrInboundProviders.DecisionCipher> ciphers) {
        for (var transaction : java.util.List.of(write, read))
            if (!(transaction.getTransactionManager() instanceof DataSourceTransactionManager manager) || manager.getDataSource() != source
                    || !manager.isRollbackOnCommitFailure() || transaction.getTimeout() != 5
                    || transaction.getPropagationBehavior() != TransactionDefinition.PROPAGATION_REQUIRES_NEW
                    || transaction.getIsolationLevel() != TransactionDefinition.ISOLATION_READ_COMMITTED) throw IvrInboundResolveException.unavailable();
        if (write.isReadOnly() || !read.isReadOnly() || write.getTransactionManager() != read.getTransactionManager()) throw IvrInboundResolveException.unavailable();
        var repository = new JooqIvrInboundResolveRepository(source, dsl, properties.username());
        repository.validateStartup();
        return new DefaultIvrInboundResolveService(write, read, repository, unique(identities), unique(reservations),
                unique(phones), unique(numbers), unique(inputs), new IvrInboundDecisionCodec(unique(ciphers)));
    }
    private static <T> T unique(ObjectProvider<T> candidates) {
        if (candidates.stream().count() != 1) throw IvrInboundResolveException.unavailable();
        return candidates.getObject();
    }
}
