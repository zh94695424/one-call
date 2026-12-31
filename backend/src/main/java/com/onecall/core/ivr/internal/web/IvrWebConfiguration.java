package com.onecall.core.ivr.internal.web;

import com.onecall.core.ivr.internal.inboundresolve.IvrInboundProviders;
import com.onecall.core.ivr.internal.activationconfirm.IvrActivationConfirmProviders;
import com.onecall.core.ivr.internal.directauthorization.IvrDirectAuthorizationProviders;
import jakarta.servlet.DispatcherType;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnWebApplication;
import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.core.Ordered;

@Configuration(proxyBeanMethods = false)
@Profile("web")
@ConditionalOnWebApplication(type = ConditionalOnWebApplication.Type.SERVLET)
public class IvrWebConfiguration {
    @Bean IvrProblemWriter ivrProblemWriter() { return new IvrProblemWriter(); }
    @Bean FilterRegistrationBean<IvrBoundaryFilter> ivrBoundaryFilterRegistration(ObjectProvider<IvrInboundProviders.TrustedIngressVerifier> verifiers,
            ObjectProvider<IvrActivationConfirmProviders.TrustedConfirmationVerifier> confirmationVerifiers,
            ObjectProvider<IvrDirectAuthorizationProviders.TrustedDirectAuthorizationVerifier> directVerifiers,
            ObjectProvider<com.onecall.core.ivr.internal.callevent.IvrCallEventProviders.TrustedEventVerifier> eventVerifiers,
            IvrProblemWriter problems, @Value("${server.error.path:/error}") String errorPath) {
        var registration = new FilterRegistrationBean<>(new IvrBoundaryFilter(verifiers, confirmationVerifiers, directVerifiers, eventVerifiers, problems, errorPath));
        registration.addUrlPatterns("/*"); registration.setDispatcherTypes(DispatcherType.REQUEST, DispatcherType.ERROR);
        registration.setOrder(Ordered.HIGHEST_PRECEDENCE); return registration;
    }
}
