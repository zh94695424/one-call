package com.onecall.core.ivr.internal.directauthorization;

import com.onecall.core.entitlement_metering.ivrreservation.IvrCallUsageReservation;
import com.onecall.core.ivr.internal.activationconfirm.IvrActivationConfirmRepository;
import com.onecall.core.ivr.internal.inboundresolve.*;
import com.onecall.core.subject_number.ivrinbound.IvrSubjectIdentity;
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
@Import(IvrDirectAuthorizationConfiguration.UnavailableProvidersImport.class)
public class IvrDirectAuthorizationConfiguration {
    static class UnavailableProvidersImport implements DeferredImportSelector {
        @Override public String[] selectImports(AnnotationMetadata metadata) {
            return new String[] {IvrDirectAuthorizationUnavailableProviders.class.getName()};
        }
    }
    @Bean IvrDirectAuthorizationRepository ivrDirectAuthorizationRepository(@Qualifier("ivrInboundDataSource") DataSource source,
            @Qualifier("ivrInboundDsl") DSLContext dsl) { return new JooqIvrDirectAuthorizationRepository(source, dsl); }
    @Bean IvrDirectAuthorizationService ivrDirectAuthorizationService(@Qualifier("ivrInboundDataSource") DataSource source,
            @Qualifier("ivrInboundDsl") DSLContext dsl, IvrInboundPersistenceProperties properties,
            @Qualifier("ivrInboundWriteTransaction") TransactionTemplate write, @Qualifier("ivrInboundReadTransaction") TransactionTemplate read,
            IvrDirectAuthorizationRepository repository, IvrActivationConfirmRepository confirmations,
            IvrSubjectIdentity subjects, IvrCallUsageReservation usage, ObjectProvider<IvrInboundProviders.NumberIndex> numbers,
            ObjectProvider<IvrInboundProviders.ApprovedInputs> inputs, ObjectProvider<IvrInboundProviders.DecisionCipher> ciphers) {
        for (var transaction : java.util.List.of(write, read)) {
            if (!(transaction.getTransactionManager() instanceof DataSourceTransactionManager manager) || manager.getDataSource() != source
                    || !manager.isRollbackOnCommitFailure() || transaction.getTimeout() != 5
                    || transaction.getPropagationBehavior() != TransactionDefinition.PROPAGATION_REQUIRES_NEW
                    || transaction.getIsolationLevel() != TransactionDefinition.ISOLATION_READ_COMMITTED) throw IvrInboundResolveException.unavailable();
        }
        if (write.isReadOnly() || !read.isReadOnly() || write.getTransactionManager() != read.getTransactionManager()) throw IvrInboundResolveException.unavailable();
        var inbound = new JooqIvrInboundResolveRepository(source, dsl, properties.username());
        inbound.validateStartup();
        return new DefaultIvrDirectAuthorizationService(write, read, inbound, confirmations, repository, subjects, usage,
                unique(numbers), unique(inputs), new IvrInboundDecisionCodec(unique(ciphers)));
    }
    private static <Value> Value unique(ObjectProvider<Value> providers) {
        if (providers.stream().count() != 1) throw IvrInboundResolveException.unavailable();
        return providers.getObject();
    }
}
