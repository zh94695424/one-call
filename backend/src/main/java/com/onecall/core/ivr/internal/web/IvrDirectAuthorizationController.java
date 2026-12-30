package com.onecall.core.ivr.internal.web;

import com.onecall.core.ivr.internal.directauthorization.IvrDirectAuthorizationService;
import com.onecall.core.ivr.internal.inboundresolve.IvrInboundResolveException;
import jakarta.servlet.http.HttpServletRequest;
import java.util.Map;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.context.annotation.Profile;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@Profile("web")
public final class IvrDirectAuthorizationController {
    private final ObjectProvider<IvrDirectAuthorizationService> services;
    public IvrDirectAuthorizationController(ObjectProvider<IvrDirectAuthorizationService> services) { this.services = services; }
    @PostMapping(path = "/api/v1/ivr/calls/{callId}/outbound-authorizations", produces = "application/json")
    public Map<String, Object> authorizeIvrDirectOutbound(HttpServletRequest request) {
        var invocation = IvrBoundaryFilter.directInvocation(request);
        if (services.stream().count() != 1) throw IvrInboundResolveException.unavailable();
        return IvrDecisionDtos.internal(services.getObject().authorizeIvrDirectOutbound(invocation));
    }
}
