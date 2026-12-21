package com.onecall.core.ivr.internal.web;

import com.onecall.core.ivr.internal.inboundresolve.IvrInboundResolveException;
import com.onecall.core.ivr.internal.inboundresolve.IvrInboundResolveService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.context.annotation.Profile;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RestController;
import java.util.Map;

@RestController
@Profile("web")
public final class IvrInboundResolveController {
    private final ObjectProvider<IvrInboundResolveService> services;
    public IvrInboundResolveController(ObjectProvider<IvrInboundResolveService> services) { this.services = services; }
    @PostMapping(path = "/api/v1/ivr/inbound/resolve", produces = "application/json")
    public Map<String, Object> resolve(HttpServletRequest request) {
        var invocation = IvrBoundaryFilter.invocation(request);
        if (services.stream().count() != 1) throw IvrInboundResolveException.unavailable();
        return IvrDecisionDtos.internal(services.getObject().resolve(invocation));
    }
}
