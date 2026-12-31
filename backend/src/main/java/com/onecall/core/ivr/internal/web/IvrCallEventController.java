package com.onecall.core.ivr.internal.web;

import com.onecall.core.ivr.internal.callevent.IvrCallEventService;
import com.onecall.core.ivr.internal.inboundresolve.IvrInboundResolveException;
import jakarta.servlet.http.HttpServletRequest;
import java.util.LinkedHashMap;
import java.util.Map;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.context.annotation.Profile;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@Profile("web")
public final class IvrCallEventController {
    private final ObjectProvider<IvrCallEventService> services;
    public IvrCallEventController(ObjectProvider<IvrCallEventService> services) { this.services = services; }
    @PostMapping(path = "/api/v1/ivr/calls/{callId}/events", produces = "application/json")
    public Map<String, Object> ingestIvrCallEvent(HttpServletRequest request) {
        var invocation = IvrBoundaryFilter.eventInvocation(request);
        try {
            if (services.stream().count() != 1) throw IvrInboundResolveException.unavailable();
            var receipt = services.getObject().ingestIvrCallEvent(invocation);
            var response = new LinkedHashMap<String, Object>();
            response.put("callId", receipt.callId()); response.put("eventId", receipt.eventId());
            response.put("processingStatus", receipt.processingStatus()); response.put("receivedAt", receipt.receivedAt().toString());
            if (receipt.reasonCode() != null) response.put("reasonCode", receipt.reasonCode());
            return response;
        } finally { invocation.erase(); }
    }
}
