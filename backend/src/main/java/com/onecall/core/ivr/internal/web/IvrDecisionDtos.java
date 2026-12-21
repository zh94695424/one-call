package com.onecall.core.ivr.internal.web;

import com.onecall.core.ivr.internal.inboundresolve.IvrInboundDecisionCodec;
import com.onecall.core.ivr.internal.inboundresolve.IvrInboundResolveService.Decision;
import java.util.Map;

public final class IvrDecisionDtos {
    private IvrDecisionDtos() { }
    public static Map<String, Object> internal(Decision decision) { return IvrInboundDecisionCodec.projection(decision, true); }
}
