package com.onecall.core.ivr.internal.web;

import com.onecall.core.ivr.internal.directauthorization.IvrDirectAuthorizationService.Command;
import com.onecall.core.ivr.internal.inboundresolve.IvrInboundResolveException;
import com.onecall.core.ivr.internal.inboundresolve.IvrInboundResolveException.Code;
import com.onecall.core.ivr.internal.inboundresolve.IvrInboundResolveSemantics;
import java.nio.ByteBuffer;
import java.nio.charset.CodingErrorAction;
import java.nio.charset.StandardCharsets;
import java.util.Set;
import tools.jackson.core.StreamReadFeature;
import tools.jackson.databind.json.JsonMapper;

public final class IvrDirectAuthorizationJsonBinder {
    private final JsonMapper mapper = JsonMapper.builder().enable(StreamReadFeature.STRICT_DUPLICATE_DETECTION).build();
    public Command bind(byte[] body) {
        Command command;
        try {
            if (body == null || body.length > 8192) throw new IllegalArgumentException();
            String text = StandardCharsets.UTF_8.newDecoder().onMalformedInput(CodingErrorAction.REPORT)
                    .onUnmappableCharacter(CodingErrorAction.REPORT).decode(ByteBuffer.wrap(body)).toString();
            try (var parser = mapper.createParser(text)) {
                var root = mapper.readTree(parser);
                var keys = Set.of("eventId", "callee", "promptVersion", "confirmationKey", "confirmationContent");
                if (root == null || !root.isObject() || root.size() != keys.size() || parser.nextToken() != null) throw new IllegalArgumentException();
                for (var entry : root.properties()) {
                    if (!keys.contains(entry.getKey()) || !entry.getValue().isString()) throw new IllegalArgumentException();
                    if (!"eventId".equals(entry.getKey()) && !StandardCharsets.UTF_8.newEncoder().canEncode(entry.getValue().asString())) throw new IllegalArgumentException();
                }
                command = new Command(root.get("eventId").asString(), root.get("callee").asString(), root.get("promptVersion").asString(),
                        root.get("confirmationKey").asString(), root.get("confirmationContent").asString());
            }
        } catch (Exception invalid) { throw new IvrInboundResolveException(Code.VALIDATION_FAILED); }
        IvrInboundResolveSemantics.text(command.eventId(), 128);
        try {
            IvrInboundResolveSemantics.text(command.callee(), 128);
            IvrInboundResolveSemantics.text(command.promptVersion(), 64);
            IvrInboundResolveSemantics.text(command.confirmationKey(), 64);
            IvrInboundResolveSemantics.text(command.confirmationContent(), 128);
        } catch (RuntimeException invalid) { throw new IvrInboundResolveException(Code.VALIDATION_FAILED); }
        return command;
    }
}
