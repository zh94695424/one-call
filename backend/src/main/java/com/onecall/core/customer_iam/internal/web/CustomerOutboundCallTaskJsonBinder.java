package com.onecall.core.customer_iam.internal.web;

import java.nio.ByteBuffer;
import java.nio.charset.CodingErrorAction;
import java.nio.charset.StandardCharsets;
import java.util.Set;
import java.util.UUID;
import tools.jackson.core.StreamReadFeature;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

public final class CustomerOutboundCallTaskJsonBinder {
    private static final Set<String> KEYS = Set.of("callerBindingId", "callee", "businessType", "clientReference");
    private final JsonMapper mapper = JsonMapper.builder().enable(StreamReadFeature.STRICT_DUPLICATE_DETECTION)
            .enable(tools.jackson.databind.DeserializationFeature.FAIL_ON_TRAILING_TOKENS).build();
    public CustomerOutboundCallTaskDtos.CreateRequest bind(byte[] body) {
        try {
            if (body == null || body.length > 8192) throw invalid();
            StandardCharsets.UTF_8.newDecoder().onMalformedInput(CodingErrorAction.REPORT).onUnmappableCharacter(CodingErrorAction.REPORT).decode(ByteBuffer.wrap(body));
            JsonNode root = mapper.readTree(body);
            if (root == null || !root.isObject() || root.size() < 2 || root.size() > 4
                    || root.properties().stream().anyMatch(entry -> !KEYS.contains(entry.getKey()))) throw invalid();
            String binding = text(root, "callerBindingId", 36);
            UUID identity = UUID.fromString(binding);
            if (!identity.toString().equals(binding)) throw invalid();
            String business = root.has("businessType") ? text(root, "businessType", 64) : "EVIDENCE_CALL";
            if (!"EVIDENCE_CALL".equals(business)) throw invalid();
            String callee = text(root, "callee", 128);
            String normalized = callee.replace(" ", "").replace("-", "").replace("(", "").replace(")", "");
            if (!normalized.matches("(?:\\+[1-9][0-9]{5,14}|[1-9][0-9]{5,14}|0[1-9][0-9]{4,13})")) throw invalid();
            return new CustomerOutboundCallTaskDtos.CreateRequest(identity, callee, business, root.has("clientReference") ? text(root, "clientReference", 128) : null);
        } catch (Exception failure) { throw invalid(); }
    }
    public CustomerOutboundCallTaskDtos.CancelRequest bindCancellation(byte[] body) {
        try {
            if (body == null || body.length > 8192) throw invalid();
            StandardCharsets.UTF_8.newDecoder().onMalformedInput(CodingErrorAction.REPORT).onUnmappableCharacter(CodingErrorAction.REPORT).decode(ByteBuffer.wrap(body));
            JsonNode root = mapper.readTree(body);
            if (root == null || !root.isObject() || root.size() > 1
                    || root.properties().stream().anyMatch(entry -> !"clientReference".equals(entry.getKey()))) throw invalid();
            return new CustomerOutboundCallTaskDtos.CancelRequest(root.has("clientReference") ? text(root, "clientReference", 128) : null);
        } catch (Exception failure) { throw invalid(); }
    }
    private static String text(JsonNode root, String key, int maximum) {
        var node = root.get(key);
        if (node == null || !node.isString()) throw invalid();
        String value = node.asString();
        if (value.isBlank() || value.codePointCount(0, value.length()) > maximum || value.indexOf('\0') >= 0
                || !StandardCharsets.UTF_8.newEncoder().canEncode(value)) throw invalid();
        return value;
    }
    private static IllegalArgumentException invalid() { return new IllegalArgumentException("Invalid outbound task body"); }
}
