package com.onecall.core.ivr.internal.directauthorization;

import com.onecall.core.ivr.internal.activationconfirm.IvrActivationConfirmSemantics;
import com.onecall.core.ivr.internal.customeroutboundtask.OutboundCallTaskSemantics;
import com.onecall.core.ivr.internal.inboundresolve.*;
import java.util.Objects;
import java.util.TreeMap;

public final class IvrDirectAuthorizationSemantics {
    public static final String PURPOSE = "DIRECT_AUTHORIZATION";
    public static final String PREFIX = "/api/v1/ivr/calls/";
    public static final String SUFFIX = "/outbound-authorizations";
    private IvrDirectAuthorizationSemantics() { }
    public static String route(String context, String uri, String servletPath) {
        if (uri == null || servletPath == null || !uri.endsWith(SUFFIX) || !servletPath.endsWith(SUFFIX)) return null;
        return IvrActivationConfirmSemantics.route(context,
                uri.substring(0, uri.length() - SUFFIX.length()) + IvrActivationConfirmSemantics.SUFFIX,
                servletPath.substring(0, servletPath.length() - SUFFIX.length()) + IvrActivationConfirmSemantics.SUFFIX);
    }
    public static String normalizeCallee(String number) {
        try {
            String normalized = OutboundCallTaskSemantics.normalize(number);
            IvrInboundResolveSemantics.text(normalized, 64);
            return normalized;
        } catch (RuntimeException invalid) { throw new IvrInboundResolveException(IvrInboundResolveException.Code.IVR_ARGUMENT_INVALID); }
    }
    public static void validate(IvrDirectAuthorizationService.Invocation invocation) {
        if (invocation == null || invocation.command() == null || invocation.confirmation() == null || invocation.traceId() == null)
            throw IvrInboundResolveException.unavailable();
        var command = invocation.command();
        IvrInboundResolveSemantics.text(command.eventId(), 128);
        IvrInboundResolveSemantics.text(command.callee(), 128);
        IvrInboundResolveSemantics.text(command.promptVersion(), 64);
        IvrInboundResolveSemantics.text(command.confirmationKey(), 64);
        IvrInboundResolveSemantics.text(command.confirmationContent(), 128);
        String callee = normalizeCallee(command.callee());
        var verified = invocation.confirmation();
        try {
            if (verified.line() == null || verified.sessionId() == null
                    || !Objects.equals(callee, verified.canonicalCallee())
                    || !Objects.equals(command.confirmationKey(), verified.confirmationKey())
                    || !Objects.equals(command.confirmationContent(), verified.confirmationContent())) throw IvrInboundResolveException.unavailable();
            IvrInboundResolveSemantics.validate(new IvrInboundResolveService.Invocation(
                    new IvrInboundResolveService.Command(invocation.callId(), "INBOUND_RESOLVE", verified.line().protocolVersion(), command.promptVersion()),
                    verified.line(), invocation.traceId()));
        } catch (RuntimeException invalid) { throw IvrInboundResolveException.unavailable(); }
    }
    public static String fingerprint(IvrDirectAuthorizationService.Invocation invocation, String callerHmac, String accessHmac, String calleeHmac) {
        var fields = new TreeMap<String, Object>();
        fields.put("purpose", PURPOSE); fields.put("protocolVersion", invocation.confirmation().line().protocolVersion());
        fields.put("callId", invocation.callId()); fields.put("sessionId", invocation.confirmation().sessionId());
        fields.put("callerNumberHmac", callerHmac); fields.put("accessNumberHmac", accessHmac);
        fields.put("promptVersion", invocation.command().promptVersion()); fields.put("enteredCalleeHmac", calleeHmac);
        fields.put("confirmationKey", invocation.command().confirmationKey()); fields.put("confirmationContent", invocation.command().confirmationContent());
        return OutboundCallTaskSemantics.sha256(OutboundCallTaskSemantics.canonical(fields));
    }
}
