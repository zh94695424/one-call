package com.onecall.core.ivr.internal.activationconfirm;

import com.onecall.core.activation_consent.ivrconfirmation.IvrActivationConfirmation;
import com.onecall.core.entitlement_metering.ivractivationtrial.IvrActivationTrial;
import com.onecall.core.entitlement_metering.ivrreservation.IvrCallUsageReservation;
import com.onecall.core.ivr.internal.customeroutboundtask.OutboundTaskPhoneCipher;
import com.onecall.core.ivr.internal.inboundresolve.*;
import com.onecall.core.subject_number.ivrinbound.IvrSubjectIdentity;
import javax.sql.DataSource;
import org.jooq.DSLContext;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.*;
import org.springframework.core.type.AnnotationMetadata;
import org.springframework.transaction.support.TransactionTemplate;
import org.springframework.transaction.TransactionDefinition;

@Configuration(proxyBeanMethods = false)
@Profile("persistence")
@ConditionalOnProperty(name = "onecall.ivr-inbound.enabled", havingValue = "true")
@Import(IvrActivationConfirmConfiguration.UnavailableProvidersImport.class)
public class IvrActivationConfirmConfiguration {
    static class UnavailableProvidersImport implements DeferredImportSelector {
        @Override public String[] selectImports(AnnotationMetadata metadata) { return new String[] {IvrActivationConfirmUnavailableProviders.class.getName()}; }
    }
    @Bean IvrActivationConfirmRepository ivrActivationConfirmRepository(@Qualifier("ivrInboundDataSource") DataSource source,
            @Qualifier("ivrInboundDsl") DSLContext dsl) { return new JooqIvrActivationConfirmRepository(source, dsl); }
    @Bean IvrActivationConfirmService ivrActivationConfirmService(@Qualifier("ivrInboundDataSource") DataSource source,
            @Qualifier("ivrInboundDsl") DSLContext dsl, IvrInboundPersistenceProperties properties,
            @Qualifier("ivrInboundWriteTransaction") TransactionTemplate write, @Qualifier("ivrInboundReadTransaction") TransactionTemplate read,
            IvrActivationConfirmRepository repository, IvrSubjectIdentity subjects, IvrActivationConfirmation activations,
            IvrActivationTrial trial, IvrCallUsageReservation usage, ObjectProvider<OutboundTaskPhoneCipher> phones,
            ObjectProvider<IvrInboundProviders.NumberIndex> numbers, ObjectProvider<IvrInboundProviders.ApprovedInputs> inputs,
            ObjectProvider<IvrInboundProviders.DecisionCipher> ciphers) {
        for (var transaction : java.util.List.of(write, read))
            if (!(transaction.getTransactionManager() instanceof org.springframework.jdbc.datasource.DataSourceTransactionManager manager) || manager.getDataSource() != source
                    || !manager.isRollbackOnCommitFailure() || transaction.getTimeout() != 5
                    || transaction.getPropagationBehavior() != TransactionDefinition.PROPAGATION_REQUIRES_NEW
                    || transaction.getIsolationLevel() != TransactionDefinition.ISOLATION_READ_COMMITTED) throw IvrInboundResolveException.unavailable();
        if (write.isReadOnly() || !read.isReadOnly() || write.getTransactionManager() != read.getTransactionManager()
                || phones.stream().count() != 1 || numbers.stream().count() != 1 || inputs.stream().count() != 1 || ciphers.stream().count() != 1) throw IvrInboundResolveException.unavailable();
        var inbound = new JooqIvrInboundResolveRepository(source, dsl, properties.username());
        inbound.validateStartup();
        return new DefaultIvrActivationConfirmService(write, read, inbound,
                repository, subjects, activations, trial, usage, phones.getObject(), numbers.getObject(), inputs.getObject(), new IvrInboundDecisionCodec(ciphers.getObject()));
    }
}
