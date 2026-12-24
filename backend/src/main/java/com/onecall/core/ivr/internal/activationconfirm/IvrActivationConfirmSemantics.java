package com.onecall.core.ivr.internal.activationconfirm;

import com.onecall.core.ivr.internal.customeroutboundtask.OutboundCallTaskSemantics;
import com.onecall.core.ivr.internal.inboundresolve.IvrInboundProviders;
import com.onecall.core.ivr.internal.inboundresolve.IvrInboundResolveException;
import com.onecall.core.ivr.internal.inboundresolve.IvrInboundResolveSemantics;
import com.onecall.core.ivr.internal.inboundresolve.IvrInboundResolveService;
import java.io.ByteArrayOutputStream;
import java.nio.ByteBuffer;
import java.nio.charset.CodingErrorAction;
import java.nio.charset.StandardCharsets;
import java.util.Objects;
import java.util.Set;
import java.util.TreeMap;
import java.util.UUID;

public final class IvrActivationConfirmSemantics {
    public static final String PURPOSE = "ACTIVATION_NEXT_ACTION";
    public static final String PREFIX = "/api/v1/ivr/calls/";
    public static final String SUFFIX = "/activation-confirmations";
    private IvrActivationConfirmSemantics() { }
    public static String route(String context, String uri, String servletPath) {
        try {
            String segmentPattern = "(?:[A-Za-z0-9._~-]|%[0-9A-F]{2})+";
            if (context == null || !context.matches("(?:/" + segmentPattern + ")*") || uri == null
                    || !uri.startsWith(context + PREFIX) || !uri.endsWith(SUFFIX)) return null;
            int start = context.length() + PREFIX.length();
            int end = uri.length() - SUFFIX.length();
            if (end <= start) return null;
            String raw = uri.substring(start, end);
            if (!raw.matches(segmentPattern)) return null;
            String callId = null;
            for (String segment : (context + "/" + raw).substring(1).split("/", -1)) {
                var bytes = new ByteArrayOutputStream();
                for (int offset = 0; offset < segment.length(); offset++) {
                    if (segment.charAt(offset) == '%') {
                        bytes.write(Integer.parseInt(segment.substring(offset + 1, offset + 3), 16));
                        offset += 2;
                    } else bytes.write(segment.charAt(offset));
                }
                String decoded = StandardCharsets.UTF_8.newDecoder().onMalformedInput(CodingErrorAction.REPORT)
                        .onUnmappableCharacter(CodingErrorAction.REPORT).decode(ByteBuffer.wrap(bytes.toByteArray())).toString();
                String encoded = java.net.URLEncoder.encode(decoded, StandardCharsets.UTF_8)
                        .replace("+", "%20").replace("*", "%2A").replace("%7E", "~");
                if (!encoded.equals(segment) || decoded.isBlank() || decoded.indexOf('\0') >= 0
                        || decoded.indexOf('/') >= 0 || decoded.indexOf('\\') >= 0 || decoded.indexOf(';') >= 0
                        || decoded.equals(".") || decoded.equals("..")) return null;
                callId = decoded;
            }
            return callId != null && callId.codePointCount(0, callId.length()) <= 128
                    && (PREFIX + callId + SUFFIX).equals(servletPath) ? callId : null;
        } catch (java.nio.charset.CharacterCodingException | IllegalArgumentException invalid) { return null; }
    }
    public static void validate(IvrActivationConfirmService.Invocation invocation) {
        if (invocation == null || invocation.command() == null || invocation.confirmation() == null
                || invocation.traceId() == null) throw IvrInboundResolveException.unavailable();
        var verified = invocation.confirmation();
        var line = verified.line();
        if (line == null || verified.sessionId() == null || verified.confirmationKey() == null
                || verified.confirmationContent() == null || verified.confirmationKey().isEmpty()
                || verified.confirmationKey().length() > 128) throw IvrInboundResolveException.unavailable();
        validateProviderFacts(line, invocation.callId());
        var command = invocation.command();
        IvrInboundResolveSemantics.validate(new IvrInboundResolveService.Invocation(
                new IvrInboundResolveService.Command(invocation.callId(), "INBOUND_RESOLVE", line.protocolVersion(), line.promptVersion()), line, invocation.traceId()));
        if (!Objects.equals(command.contentSha256(), verified.confirmationContent())
                || line.observation() == IvrInboundProviders.CallerObservation.TRUSTED && verified.confirmedSubjectId() == null
                || line.observation() != IvrInboundProviders.CallerObservation.TRUSTED && verified.confirmedSubjectId() != null)
            throw IvrInboundResolveException.unavailable();
    }
    private static void validateProviderFacts(IvrInboundProviders.VerifiedFacts facts, String callId) {
        try {
            if (facts.observation() == null || facts.serviceId() == null || !Objects.equals(callId, facts.callId())) throw IvrInboundResolveException.unavailable();
            IvrInboundResolveSemantics.text(facts.nodeId(), 64);
            IvrInboundResolveSemantics.text(facts.entryMode(), 64);
            IvrInboundResolveSemantics.text(facts.protocolVersion(), 32);
            if (facts.promptVersion() != null) IvrInboundResolveSemantics.text(facts.promptVersion(), 64);
            if (!Objects.equals(facts.canonicalAccessNumber(), IvrInboundResolveSemantics.normalize(facts.canonicalAccessNumber()))) throw IvrInboundResolveException.unavailable();
            if (facts.observation() == IvrInboundProviders.CallerObservation.TRUSTED) {
                if (!Objects.equals(facts.canonicalCaller(), IvrInboundResolveSemantics.normalize(facts.canonicalCaller()))
                        || !Set.of("MOBILE", "LANDLINE").contains(facts.numberType())) throw IvrInboundResolveException.unavailable();
            } else if (facts.canonicalCaller() != null || facts.numberType() != null) throw IvrInboundResolveException.unavailable();
        } catch (RuntimeException failure) { throw IvrInboundResolveException.unavailable(); }
    }
    public static String fingerprint(IvrActivationConfirmService.Invocation invocation, UUID subjectId, UUID bindingId,
            String callerHmac, String accessHmac) {
        var body = invocation.command();
        var verified = invocation.confirmation();
        var fields = new TreeMap<String, Object>();
        fields.put("accessNumberHmac", accessHmac); fields.put("callId", invocation.callId());
        fields.put("callerBindingId", bindingId); fields.put("callerNumberHmac", callerHmac);
        fields.put("confirmationContent", verified.confirmationContent()); fields.put("confirmationKey", verified.confirmationKey());
        fields.put("confirmedSubjectId", verified.confirmedSubjectId()); fields.put("nodeId", verified.line().nodeId());
        fields.put("policyCode", body.policyCode()); fields.put("policyVersion", body.policyVersion());
        fields.put("promptVersion", body.promptVersion()); fields.put("protocolVersion", verified.line().protocolVersion());
        fields.put("purpose", PURPOSE); fields.put("sessionId", verified.sessionId()); fields.put("subjectId", subjectId);
        return OutboundCallTaskSemantics.sha256(OutboundCallTaskSemantics.canonical(fields));
    }
}
