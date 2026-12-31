package com.onecall.core.ivr.internal.callevent;

import com.onecall.core.entitlement_metering.ivrreservation.IvrCallUsageSettlement;
import com.onecall.core.ivr.internal.inboundresolve.*;
import javax.sql.DataSource;
import org.jooq.DSLContext;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.*;
import org.springframework.core.type.AnnotationMetadata;
import org.springframework.jdbc.datasource.DataSourceTransactionManager;
import org.springframework.transaction.TransactionDefinition;
import org.springframework.transaction.support.TransactionTemplate;

@Configuration(proxyBeanMethods = false)
@Profile("persistence")
@ConditionalOnProperty(name = "onecall.ivr-inbound.enabled", havingValue = "true")
@Import(IvrCallEventConfiguration.UnavailableProvidersImport.class)
public class IvrCallEventConfiguration {
    static class UnavailableProvidersImport implements DeferredImportSelector {
        @Override public String[] selectImports(AnnotationMetadata metadata) { return new String[] { IvrCallEventUnavailableProviders.class.getName() }; }
    }
    @Bean IvrCallEventRepository ivrCallEventRepository(@Qualifier("ivrInboundDataSource") DataSource source,
            @Qualifier("ivrInboundDsl") DSLContext dsl) { return new JooqIvrCallEventRepository(source, dsl); }
    @Bean IvrCallEventService ivrCallEventService(@Qualifier("ivrInboundDataSource") DataSource source,
            @Qualifier("ivrInboundDsl") DSLContext dsl, IvrInboundPersistenceProperties properties,
            @Qualifier("ivrInboundWriteTransaction") TransactionTemplate write, @Qualifier("ivrInboundReadTransaction") TransactionTemplate read,
            IvrCallEventRepository repository, IvrCallUsageSettlement usage, ObjectProvider<IvrCallEventProviders.EventPayloadCipher> ciphers) {
        for (var transaction : java.util.List.of(write, read)) {
            if (!(transaction.getTransactionManager() instanceof DataSourceTransactionManager manager) || manager.getDataSource() != source
                    || !manager.isRollbackOnCommitFailure() || transaction.getTimeout() != 5
                    || transaction.getPropagationBehavior() != TransactionDefinition.PROPAGATION_REQUIRES_NEW
                    || transaction.getIsolationLevel() != TransactionDefinition.ISOLATION_READ_COMMITTED) throw IvrInboundResolveException.unavailable();
        }
        if (write.isReadOnly() || !read.isReadOnly() || write.getTransactionManager() != read.getTransactionManager()
                || ciphers.stream().count() != 1) throw IvrInboundResolveException.unavailable();
        var inbound = new JooqIvrInboundResolveRepository(source, dsl, properties.username()); inbound.validateStartup();
        return new DefaultIvrCallEventService(write, read, inbound, repository, usage, new IvrCallEventCodec(ciphers.getObject()));
    }
}
