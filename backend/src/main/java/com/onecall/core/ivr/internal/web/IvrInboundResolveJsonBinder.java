package com.onecall.core.ivr.internal.web;

import tools.jackson.core.StreamReadFeature;
import tools.jackson.databind.json.JsonMapper;
import com.onecall.core.ivr.internal.inboundresolve.IvrInboundResolveException;
import com.onecall.core.ivr.internal.inboundresolve.IvrInboundResolveSemantics;
import com.onecall.core.ivr.internal.inboundresolve.IvrInboundResolveService.Command;
import java.nio.ByteBuffer;
import java.nio.charset.CodingErrorAction;
import java.nio.charset.StandardCharsets;
import java.util.Set;

public final class IvrInboundResolveJsonBinder {
    private final JsonMapper mapper = JsonMapper.builder().enable(StreamReadFeature.STRICT_DUPLICATE_DETECTION).build();
    public Command bind(byte[] body) {
        Command command;
        try {
            if (body == null || body.length > 8192) throw new IllegalArgumentException();
            String text = StandardCharsets.UTF_8.newDecoder().onMalformedInput(CodingErrorAction.REPORT)
                    .onUnmappableCharacter(CodingErrorAction.REPORT).decode(ByteBuffer.wrap(body)).toString();
            try (var parser = mapper.createParser(text)) {
                var node = mapper.readTree(parser);
                if (node == null || !node.isObject() || parser.nextToken() != null) throw new IllegalArgumentException();
                var allowed = Set.of("callId", "purpose", "protocolVersion", "promptVersion");
                for (var entry : node.properties()) if (!allowed.contains(entry.getKey()) || !entry.getValue().isString()) throw new IllegalArgumentException();
                for (String key : Set.of("callId", "purpose", "protocolVersion")) if (!node.has(key)) throw new IllegalArgumentException();
                command = new Command(node.get("callId").asString(), node.get("purpose").asString(), node.get("protocolVersion").asString(), node.has("promptVersion") ? node.get("promptVersion").asString() : null);
            }
        } catch (Exception invalid) { throw new IvrInboundResolveException(IvrInboundResolveException.Code.VALIDATION_FAILED); }
        IvrInboundResolveSemantics.text(command.callId(), 128); IvrInboundResolveSemantics.text(command.protocolVersion(), 32);
        if (command.promptVersion() != null) IvrInboundResolveSemantics.text(command.promptVersion(), 64);
        if (!"INBOUND_RESOLVE".equals(command.purpose())) throw new IvrInboundResolveException(IvrInboundResolveException.Code.IVR_ARGUMENT_INVALID);
        return command;
    }
}
