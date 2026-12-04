package com.onecall.core.operations_iam.internal.web;

import static com.onecall.core.operations_iam.trialpolicycommand.OperationsTrialPolicyCommand.*;
import tools.jackson.core.StreamReadFeature;
import java.nio.ByteBuffer;
import java.nio.charset.CodingErrorAction;
import java.nio.charset.StandardCharsets;
import java.util.Set;
import java.util.UUID;
import tools.jackson.databind.DeserializationFeature;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

final class TrialPolicyWriteRequestBinder {
    private final JsonMapper mapper = JsonMapper.builder().enable(StreamReadFeature.STRICT_DUPLICATE_DETECTION)
            .enable(DeserializationFeature.FAIL_ON_TRAILING_TOKENS).build();
    CreateCommand create(byte[] body, Caller caller) {
        JsonNode root = object(body, Set.of("versionNo", "grantedSeconds", "validDays", "promptVersion", "contentSha256"));
        return new CreateCommand(positive(root.get("versionNo")), positive(root.get("grantedSeconds")), positive(root.get("validDays")), prompt(root.get("promptVersion")), content(root.get("contentSha256")), caller);
    }
    ReplaceCommand replace(String id, byte[] body, Caller caller) {
        UUID identity = uuid(id);
        JsonNode root = object(body, Set.of("expectedRevision", "grantedSeconds", "validDays", "promptVersion", "contentSha256"));
        return new ReplaceCommand(identity, positive(root.get("expectedRevision")), positive(root.get("grantedSeconds")), positive(root.get("validDays")), prompt(root.get("promptVersion")), content(root.get("contentSha256")), caller);
    }
    PublishCommand publish(String id, byte[] body, Caller caller) {
        UUID identity = uuid(id);
        JsonNode root = object(body, Set.of("expectedRevision", "expectedEnabledPolicyVersionId"));
        JsonNode current = root.get("expectedEnabledPolicyVersionId");
        if (!current.isNull() && !current.isString()) throw invalid();
        return new PublishCommand(identity, current.isNull() ? null : uuid(current.asString()), positive(root.get("expectedRevision")), caller);
    }
    DisableCommand disable(String id, byte[] body, Caller caller) {
        UUID identity = uuid(id);
        JsonNode root = object(body, Set.of("expectedRevision"));
        return new DisableCommand(identity, positive(root.get("expectedRevision")), caller);
    }
    private JsonNode object(byte[] body, Set<String> fields) {
        try {
            if (body == null || body.length == 0 || body.length > 8192 || body[0] == (byte) 0xef) throw invalid();
            StandardCharsets.UTF_8.newDecoder().onMalformedInput(CodingErrorAction.REPORT)
                    .onUnmappableCharacter(CodingErrorAction.REPORT).decode(ByteBuffer.wrap(body));
            JsonNode root = mapper.readTree(body);
            if (root == null || !root.isObject() || root.size() != fields.size()) throw invalid();
            for (String field : fields) if (!root.has(field)) throw invalid();
            return root;
        } catch (Exception invalid) { throw invalid(); }
    }
    private static int positive(JsonNode value) {
        if (value == null || !value.isIntegralNumber() || !value.canConvertToInt() || value.intValue() < 1) throw invalid();
        return value.intValue();
    }
    private static String prompt(JsonNode value) {
        if (value == null || !value.isString()) throw invalid();
        String text = value.asString();
        if (text.isBlank() || text.indexOf('\0') >= 0 || text.codePointCount(0, text.length()) > 64
                || !StandardCharsets.UTF_8.newEncoder().canEncode(text)) throw invalid();
        return text;
    }
    private static String content(JsonNode value) {
        if (value == null || !value.isString() || !value.asString().matches("[0-9a-f]{64}")) throw invalid();
        return value.asString();
    }
    private static UUID uuid(String value) {
        try { UUID result = UUID.fromString(value); if (!result.toString().equals(value)) throw invalid(); return result; }
        catch (RuntimeException invalid) { throw invalid(); }
    }
    private static Failure invalid() { return new Failure(Code.VALIDATION_FAILED); }
}
