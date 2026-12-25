package com.onecall.core.ivr.internal.web;

import com.onecall.core.ivr.internal.activationconfirm.IvrActivationConfirmService.Command;
import com.onecall.core.ivr.internal.inboundresolve.IvrInboundResolveException;
import com.onecall.core.ivr.internal.inboundresolve.IvrInboundResolveException.Code;
import com.onecall.core.ivr.internal.inboundresolve.IvrInboundResolveSemantics;
import java.nio.ByteBuffer;
import java.nio.charset.CodingErrorAction;
import java.nio.charset.StandardCharsets;
import java.util.Set;
import tools.jackson.core.StreamReadFeature;
import tools.jackson.databind.json.JsonMapper;

public final class IvrActivationConfirmJsonBinder {
    private final JsonMapper mapper = JsonMapper.builder().enable(StreamReadFeature.STRICT_DUPLICATE_DETECTION).build();
    public Command bind(byte[] body) {
        Command command;
        try {
            if (body == null || body.length > 8192) throw new IllegalArgumentException();
            String text = StandardCharsets.UTF_8.newDecoder().onMalformedInput(CodingErrorAction.REPORT)
                    .onUnmappableCharacter(CodingErrorAction.REPORT).decode(ByteBuffer.wrap(body)).toString();
            try (var parser = mapper.createParser(text)) {
                var root = mapper.readTree(parser);
                var keys = Set.of("eventId", "policyCode", "policyVersion", "promptVersion", "contentSha256", "decision");
                if (root == null || !root.isObject() || root.size() != keys.size() || parser.nextToken() != null)
                    throw new IllegalArgumentException();
                for (var entry : root.properties()) {
                    if (!keys.contains(entry.getKey()) || !entry.getValue().isString()) throw new IllegalArgumentException();
                    String value = entry.getValue().asString();
                    if (!StandardCharsets.UTF_8.newEncoder().canEncode(value)) throw new IllegalArgumentException();
                }
                command = new Command(root.get("eventId").asString(), root.get("policyCode").asString(),
                        root.get("policyVersion").asString(), root.get("promptVersion").asString(),
                        root.get("contentSha256").asString(), root.get("decision").asString());
            }
        } catch (Exception invalid) { throw new IvrInboundResolveException(Code.VALIDATION_FAILED); }
        if (command.eventId().isBlank() || command.eventId().codePointCount(0, command.eventId().length()) > 128)
            throw new IvrInboundResolveException(Code.IVR_ARGUMENT_INVALID);
        try {
            if (command.eventId().indexOf('\0') >= 0) throw new IllegalArgumentException();
            for (String value : java.util.List.of(command.policyCode(), command.policyVersion(), command.promptVersion())) {
                int length = value.codePointCount(0, value.length());
                if (length < 1 || length > 64 || value.indexOf('\0') >= 0) throw new IllegalArgumentException();
            }
            if (!command.contentSha256().matches("[0-9a-f]{64}") || !"ACCEPT".equals(command.decision())) throw new IllegalArgumentException();
        } catch (RuntimeException invalid) { throw new IvrInboundResolveException(Code.VALIDATION_FAILED); }
        return command;
    }
}
