package com.onecall.core.ivr.internal.web;

import com.onecall.core.ivr.internal.callevent.IvrCallEventSemantics;
import com.onecall.core.ivr.internal.callevent.IvrCallEventService.Command;
import com.onecall.core.ivr.internal.inboundresolve.IvrInboundResolveException;
import com.onecall.core.ivr.internal.inboundresolve.IvrInboundResolveException.Code;
import java.nio.ByteBuffer;
import java.nio.charset.CodingErrorAction;
import java.nio.charset.StandardCharsets;
import java.util.Set;
import java.util.TreeMap;
import tools.jackson.core.StreamReadFeature;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

public final class IvrCallEventJsonBinder {
    private final JsonMapper mapper = JsonMapper.builder().enable(StreamReadFeature.STRICT_DUPLICATE_DETECTION).build();
    public Command bind(byte[] body) {
        JsonNode root;
        try {
            if (body == null || body.length > 8192) throw new IllegalArgumentException();
            String text = StandardCharsets.UTF_8.newDecoder().onMalformedInput(CodingErrorAction.REPORT)
                    .onUnmappableCharacter(CodingErrorAction.REPORT).decode(ByteBuffer.wrap(body)).toString();
            try (var parser = mapper.createParser(text)) {
                root = mapper.readTree(parser);
                if (root == null || !root.isObject() || parser.nextToken() != null) throw new IllegalArgumentException();
            }
        } catch (Exception failure) { throw invalid(); }
        if (!root.has("eventId")) throw invalid();
        if (!root.get("eventId").isString()) throw IvrCallEventSemantics.argument();
        String eventId = root.get("eventId").asString();
        IvrCallEventSemantics.text(eventId, 128);
        var keys = Set.of("eventId", "eventType", "legId", "sequenceNo", "occurredAt", "payload");
        for (var entry : root.properties()) if (!keys.contains(entry.getKey())) throw invalid();
        if (!root.has("eventType") || !root.get("eventType").isString()
                || !root.has("occurredAt") || !root.get("occurredAt").isString()
                || !root.has("payload") || root.get("payload").isNull()) throw invalid();
        String eventType = root.get("eventType").asString();
        if (eventType.isBlank() || eventType.codePointCount(0, eventType.length()) > 64) throw invalid();
        String legId = null;
        if (root.has("legId")) {
            if (!root.get("legId").isString()) throw invalid();
            legId = root.get("legId").asString(); IvrCallEventSemantics.text(legId, 64);
        }
        Integer sequence = null;
        if (root.has("sequenceNo")) {
            var value = root.get("sequenceNo");
            if (!value.isIntegralNumber() || !value.canConvertToInt() || value.intValue() < 1) throw invalid();
            sequence = value.intValue();
        }
        if (!root.get("payload").isObject()) throw IvrCallEventSemantics.argument();
        var payload = new TreeMap<String, Object>();
        for (var entry : root.get("payload").properties()) {
            var value = entry.getValue();
            if (value.isString()) payload.put(entry.getKey(), value.asString());
            else if (value.isIntegralNumber() && value.canConvertToInt()) payload.put(entry.getKey(), value.intValue());
            else throw IvrCallEventSemantics.argument();
        }
        var command = new Command(eventId, eventType, legId, sequence,
                IvrCallEventSemantics.instant(root.get("occurredAt").asString()), payload);
        return IvrCallEventSemantics.validate(command);
    }
    private static IvrInboundResolveException invalid() { return new IvrInboundResolveException(Code.VALIDATION_FAILED); }
}
