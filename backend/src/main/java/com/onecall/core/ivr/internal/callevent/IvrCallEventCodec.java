package com.onecall.core.ivr.internal.callevent;

import com.onecall.core.ivr.internal.callevent.IvrCallEventRepository.Event;
import com.onecall.core.ivr.internal.callevent.IvrCallEventService.*;
import com.onecall.core.ivr.internal.customeroutboundtask.OutboundCallTaskSemantics;
import com.onecall.core.ivr.internal.inboundresolve.IvrInboundProviders;
import com.onecall.core.ivr.internal.inboundresolve.IvrInboundResolveException;
import com.onecall.core.ivr.internal.web.IvrCallEventJsonBinder;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.*;
import tools.jackson.databind.json.JsonMapper;

public final class IvrCallEventCodec {
    private final IvrCallEventProviders.EventPayloadCipher cipher;
    public IvrCallEventCodec(IvrCallEventProviders.EventPayloadCipher cipher) { this.cipher = cipher; }
    public static String payloadSha256(Command command) { return OutboundCallTaskSemantics.sha256(OutboundCallTaskSemantics.canonical(command.payload())); }
    public static String fingerprint(String callId, Command command) {
        var fields = new TreeMap<String, Object>();
        fields.put("callId", callId); fields.put("eventId", command.eventId()); fields.put("eventType", command.eventType());
        fields.put("legId", command.legId()); fields.put("sequenceNo", command.sequenceNo()); fields.put("payloadSha256", payloadSha256(command));
        return OutboundCallTaskSemantics.sha256(OutboundCallTaskSemantics.canonical(fields));
    }
    public static String source(String callId, Command command) {
        var source = new TreeMap<String, Object>(); source.put("eventType", command.eventType()); source.put("legId", command.legId());
        source.put("sequenceNo", command.sequenceNo()); source.put("payload", command.payload());
        return OutboundCallTaskSemantics.canonical(Map.of("source", source, "receipt",
                Map.of("payloadSha256", payloadSha256(command), "eventFingerprint", fingerprint(callId, command))));
    }
    public Event seal(Invocation invocation, Integer indexedSequence, Instant receivedAt) {
        byte[] body = invocation.originalBody();
        try {
            String sealed = IvrInboundProviders.required(cipher.seal(body, new IvrCallEventProviders.AuthenticatedContext("IVR_EVENT", "D10",
                    invocation.callId(), invocation.command().eventId(), invocation.command().eventType(), invocation.command().occurredAt(), payloadSha256(invocation.command()))));
            if (!sealed.matches("v1\\.[A-Za-z0-9._:/-]+\\..+")) throw IvrInboundResolveException.unavailable();
            return new Event(UUID.randomUUID(), invocation.callId(), invocation.command().eventId(), invocation.command().eventType(), indexedSequence,
                    invocation.command().occurredAt(), receivedAt, sealed, source(invocation.callId(), invocation.command()),
                    payloadSha256(invocation.command()), "RECEIVED", null, 1);
        } catch (RuntimeException failure) { throw IvrInboundResolveException.unavailable(); }
        finally { Arrays.fill(body, (byte) 0); }
    }
    public Command verify(Event event) {
        byte[] bytes = null;
        try {
            if (event.id() == null || event.receivedAt() == null || event.occurredAt() == null || event.revision() != 2
                    || !Set.of("APPLIED", "IGNORED", "QUARANTINED").contains(event.status())
                    || !validOutcome(event.status(), event.reason())
                    || event.ciphertext() == null || !event.ciphertext().matches("v1\\.[A-Za-z0-9._:/-]+\\..+")) throw IvrInboundResolveException.unavailable();
            var mapper = JsonMapper.builder().build(); var root = mapper.readTree(event.source());
            if (!root.isObject() || root.size() != 2 || !root.has("source") || !root.has("receipt")
                    || root.get("source").size() != 4 || root.get("receipt").size() != 2) throw IvrInboundResolveException.unavailable();
            var source = root.get("source");
            var envelope = new TreeMap<String, Object>(); envelope.put("eventId", event.eventId());
            envelope.put("eventType", source.get("eventType")); envelope.put("occurredAt", event.occurredAt().toString());
            envelope.put("payload", source.get("payload"));
            if (!source.get("legId").isNull()) envelope.put("legId", source.get("legId"));
            if (!source.get("sequenceNo").isNull()) envelope.put("sequenceNo", source.get("sequenceNo"));
            bytes = mapper.writeValueAsBytes(envelope); Command command = new IvrCallEventJsonBinder().bind(bytes);
            if (!command.eventType().equals(event.eventType()) || !payloadSha256(command).equals(event.payloadSha256())
                    || !mapper.readTree(source(event.callId(), command)).equals(root)
                    || ("SEQUENCE_CONFLICT".equals(event.reason())
                        ? event.sequenceNo() != null || command.sequenceNo() == null
                        : !Objects.equals(event.sequenceNo(), command.sequenceNo())))
                throw IvrInboundResolveException.unavailable();
            return command;
        } catch (RuntimeException failure) { throw IvrInboundResolveException.unavailable(); }
        finally { if (bytes != null) Arrays.fill(bytes, (byte) 0); }
    }
    private static boolean validOutcome(String status, String reason) {
        return switch (status) {
            case "APPLIED" -> reason == null;
            case "IGNORED" -> reason == null || Set.of("ALREADY_TERMINAL", "HEARTBEAT_IGNORED").contains(reason);
            case "QUARANTINED" -> reason != null && IvrCallEventSemantics.PROCESSING_REASONS.contains(reason)
                    && !Set.of("ALREADY_TERMINAL", "HEARTBEAT_IGNORED").contains(reason);
            default -> false;
        };
    }
    public Receipt receipt(Event event) { verify(event); return new Receipt(event.callId(), event.eventId(), event.status(), event.receivedAt(), event.reason()); }
}
