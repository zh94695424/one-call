package com.onecall.core.ivr.internal.web;

import com.onecall.core.ivr.internal.activationconfirm.IvrActivationConfirmService;
import com.onecall.core.ivr.internal.inboundresolve.IvrInboundResolveException;
import jakarta.servlet.http.HttpServletRequest;
import java.util.Map;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.context.annotation.Profile;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@Profile("web")
public final class IvrActivationConfirmController {
    private final ObjectProvider<IvrActivationConfirmService> services;
    public IvrActivationConfirmController(ObjectProvider<IvrActivationConfirmService> services) { this.services = services; }
    @PostMapping(path = "/api/v1/ivr/calls/{callId}/activation-confirmations", produces = "application/json")
    public Map<String, Object> confirmIvrActivation(HttpServletRequest request) {
        var invocation = IvrBoundaryFilter.confirmationInvocation(request);
        if (services.stream().count() != 1) throw IvrInboundResolveException.unavailable();
        return IvrDecisionDtos.internal(services.getObject().confirmIvrActivation(invocation));
    }
}
