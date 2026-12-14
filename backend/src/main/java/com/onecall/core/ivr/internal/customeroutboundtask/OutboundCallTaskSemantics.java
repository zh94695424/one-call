package com.onecall.core.ivr.internal.customeroutboundtask;

import com.onecall.core.ivr.customeroutboundtask.CustomerOutboundCallTaskService.*;
import com.onecall.core.ivr.customeroutboundtask.OutboundCallTaskException;
import com.onecall.core.ivr.customeroutboundtask.OutboundCallTaskException.Code;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.Arrays;
import java.util.Base64;
import java.util.HexFormat;
import java.util.Map;
import java.util.TreeMap;
import java.util.UUID;
import tools.jackson.databind.json.JsonMapper;

public final class OutboundCallTaskSemantics {
    private OutboundCallTaskSemantics() { }
    public static String text(String value, int maximum) {
        if (value == null || value.isBlank() || value.codePointCount(0, value.length()) > maximum
                || value.indexOf('\0') >= 0 || !StandardCharsets.UTF_8.newEncoder().canEncode(value))
            throw new OutboundCallTaskException(Code.VALIDATION_FAILED);
        return value;
    }
    public static String normalize(String value) {
        text(value, 128);
        String normalized = value.replace(" ", "").replace("-", "").replace("(", "").replace(")", "");
        if (!normalized.matches("(?:\\+[1-9][0-9]{5,14}|[1-9][0-9]{5,14}|0[1-9][0-9]{4,13})"))
            throw new OutboundCallTaskException(Code.VALIDATION_FAILED);
        return normalized;
    }
    public static String mask(String normalized) {
        int prefix = normalized.startsWith("+") ? 4 : 3;
        return normalized.substring(0, prefix) + "*".repeat(normalized.length() - prefix - 2)
                + normalized.substring(normalized.length() - 2);
    }
    public static void validate(CreateCommand command) {
        if (command == null || command.callerBindingId() == null) throw new OutboundCallTaskException(Code.VALIDATION_FAILED);
        normalize(command.callee());
        text(command.idempotencyKey(), 512);
        if (command.businessType() != null && !"EVIDENCE_CALL".equals(command.businessType()))
            throw new OutboundCallTaskException(Code.VALIDATION_FAILED);
        if (command.clientReference() != null) text(command.clientReference(), 128);
    }
    public static String canonical(Map<String, ?> fields) {
        try { return JsonMapper.builder().build().writeValueAsString(new TreeMap<>(fields)); }
        catch (Exception failure) { throw new OutboundCallTaskException(Code.INTERNAL); }
    }
    public static void validate(CancelCommand command) {
        if (command == null) throw new OutboundCallTaskException(Code.VALIDATION_FAILED);
        if (command.taskId() == null || !command.taskId().matches("[A-Za-z0-9._~-]{1,64}")
                || command.taskId().equals(".") || command.taskId().equals("..")) throw new OutboundCallTaskException(Code.NOT_FOUND);
        text(command.idempotencyKey(), 512);
        if (command.clientReference() != null) text(command.clientReference(), 128);
    }
    public static String cancellationFingerprint(CancelCommand command, Caller caller) {
        var fields = new TreeMap<String, Object>();
        fields.put("action", "CANCEL"); fields.put("taskId", command.taskId());
        fields.put("createdByAccountId", caller.accountId().toString());
        fields.put("ownerAccountId", caller.organizationId() == null ? caller.accountId().toString() : null);
        fields.put("ownerOrganizationId", caller.organizationId() == null ? null : caller.organizationId().toString());
        fields.put("clientReference", command.clientReference());
        return sha256(canonical(fields));
    }
    public static String sha256(String value) {
        try { return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(value.getBytes(StandardCharsets.UTF_8))); }
        catch (java.security.NoSuchAlgorithmException failure) { throw new IllegalStateException("SHA-256 unavailable"); }
    }
    public static String fingerprint(CreateCommand command, Caller caller, UUID subject, String hmac) {
        var fields = new TreeMap<String, Object>();
        fields.put("businessType", "EVIDENCE_CALL");
        fields.put("calleeNumberNormalized", normalize(command.callee()));
        fields.put("callerBindingId", command.callerBindingId().toString());
        fields.put("callerNumberHmac", hmac);
        fields.put("createdByAccountId", caller.accountId().toString());
        fields.put("ownerAccountId", caller.organizationId() == null ? caller.accountId().toString() : null);
        fields.put("ownerOrganizationId", caller.organizationId() == null ? null : caller.organizationId().toString());
        fields.put("subjectId", subject.toString());
        return sha256(canonical(fields));
    }
    public static boolean replacementCompatible(OutboundCallTaskRepository.Task task, CreateCommand command,
            Caller caller, UUID subject, String hmac) {
        return command.callerBindingId().equals(task.bindingId()) && subject.equals(task.subjectId())
                && hmac.equals(task.hmac()) && "EVIDENCE_CALL".equals(task.businessType())
                && caller.accountId().equals(task.creator())
                && java.util.Objects.equals(caller.organizationId(), task.ownerOrganizationId())
                && java.util.Objects.equals(caller.organizationId() == null ? caller.accountId() : null, task.ownerAccountId());
    }
    public static String seal(String normalized, OutboundTaskPhoneCipher cipher) {
        byte[] input = normalized.getBytes(StandardCharsets.UTF_8);
        byte[] opened = null;
        try {
            if (cipher == null) throw new IllegalArgumentException();
            var sealed = cipher.seal(input, OutboundTaskPhoneCipher.Purpose.PHONE_NUMBER, OutboundTaskPhoneCipher.DataClass.D06);
            if (!(sealed instanceof OutboundTaskProviderResult.Available<OutboundTaskPhoneCipher.SealedPhone> available)
                    || available.value() == null) throw new IllegalArgumentException();
            String envelope = available.value().envelope();
            if (envelope == null || !envelope.matches("v1\\.[A-Za-z0-9._:/-]+\\.[A-Za-z0-9_-]+")) throw new IllegalArgumentException();
            String encoded = envelope.substring(envelope.lastIndexOf('.') + 1);
            byte[] body = Base64.getUrlDecoder().decode(encoded);
            try {
                if (body.length < 29 || !Base64.getUrlEncoder().withoutPadding().encodeToString(body).equals(encoded))
                    throw new IllegalArgumentException();
            } finally { Arrays.fill(body, (byte) 0); }
            var result = cipher.open(available.value(), OutboundTaskPhoneCipher.Purpose.PHONE_NUMBER, OutboundTaskPhoneCipher.DataClass.D06);
            if (!(result instanceof OutboundTaskProviderResult.Available<byte[]> roundtrip) || roundtrip.value() == null)
                throw new IllegalArgumentException();
            opened = roundtrip.value();
            if (!MessageDigest.isEqual(normalized.getBytes(StandardCharsets.UTF_8), opened)) throw new IllegalArgumentException();
            return envelope;
        } catch (Exception failure) { throw new OutboundCallTaskException(Code.SERVICE_UNAVAILABLE); }
        finally { Arrays.fill(input, (byte) 0); if (opened != null) Arrays.fill(opened, (byte) 0); }
    }
}
