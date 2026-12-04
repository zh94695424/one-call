package com.onecall.core.entitlement_metering.internal.operationspolicy;

import static com.onecall.core.operations_iam.trialpolicycommand.OperationsTrialPolicyCommand.*;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.time.Instant;
import java.time.format.DateTimeFormatterBuilder;
import java.util.HexFormat;
import java.util.Map;
import java.util.TreeMap;
import java.util.UUID;
import tools.jackson.databind.json.JsonMapper;

final class TrialPolicyWriteSemantics {
    private static final JsonMapper JSON = JsonMapper.builder().build();
    private TrialPolicyWriteSemantics() { }
    static void positive(int... values) {
        for (int value : values) if (value < 1) throw new Failure(Code.VALIDATION_FAILED);
    }
    static int next(int revision) {
        if (revision < 1 || revision == Integer.MAX_VALUE) throw unavailable();
        return revision + 1;
    }
    static void metadata(String prompt, String content) {
        if (prompt == null || prompt.isBlank() || prompt.indexOf('\0') >= 0 || prompt.codePointCount(0, prompt.length()) > 64
                || !StandardCharsets.UTF_8.newEncoder().canEncode(prompt) || content == null || !content.matches("[0-9a-f]{64}"))
            throw new Failure(Code.VALIDATION_FAILED);
    }
    static String snapshot(int version, int seconds, int days, String prompt, String content) {
        positive(version, seconds, days);
        metadata(prompt, content);
        return json(Map.of("campaign_key", "FIRST-TRIAL", "version_no", version, "granted_seconds", seconds, "valid_days", days,
                "policyCode", "FIRST-TRIAL", "promptVersion", prompt, "contentSha256", content));
    }
    static String json(Map<String, ?> values) { return JSON.writeValueAsString(new TreeMap<>(values)); }
    static String replay(int version, int seconds, int days, String prompt, String content) {
        String canonical = snapshot(version, seconds, days, prompt, content);
        var values = new TreeMap<String, Object>();
        JSON.readTree(canonical).properties().forEach(entry -> values.put(entry.getKey(), entry.getValue()));
        values.put("snapshot_sha256", hash(canonical));
        return json(values);
    }
    static String hash(String value) {
        try { return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(value.getBytes(StandardCharsets.UTF_8))); }
        catch (java.security.NoSuchAlgorithmException failure) { throw unavailable(); }
    }
    static void stateIntegrity(StoredPolicy row) {
        if (row == null || row.id() == null || !"FIRST-TRIAL".equals(row.campaign()) || row.version() < 1 || row.seconds() < 1
                || row.days() < 1 || row.revision() < 1 || row.hash() == null || !row.hash().matches("[0-9a-f]{64}")) throw unavailable();
        if (row.publishedAt() != null && row.publisher() == null) throw unavailable();
    }
    static void integrity(StoredPolicy row) {
        stateIntegrity(row);
        if (row.publishedAt() == null && (row.enabled() || row.publisher() != null)) return;
        try {
            var actual = JSON.readTree(row.snapshot());
            if (actual == null || !actual.isObject() || actual.size() != 7 || !actual.path("promptVersion").isString()
                    || !actual.path("contentSha256").isString()) throw unavailable();
            String expected = snapshot(row.version(), row.seconds(), row.days(), actual.path("promptVersion").asString(), actual.path("contentSha256").asString());
            if (!JSON.readTree(expected).equals(actual) || !hash(expected).equals(row.hash())) throw unavailable();
        } catch (RuntimeException invalid) { throw unavailable(); }
    }
    static boolean draft(StoredPolicy row) { return row.publishedAt() == null && !row.enabled() && row.publisher() == null; }
    static boolean same(StoredPolicy row, int seconds, int days, String prompt, String content) {
        integrity(row);
        var actual = JSON.readTree(row.snapshot());
        return replay(row.version(), row.seconds(), row.days(), actual.path("promptVersion").asString(), actual.path("contentSha256").asString())
                .equals(replay(row.version(), seconds, days, prompt, content));
    }
    static TrialPolicyDraft draftResponse(StoredPolicy row) {
        integrity(row);
        if (!draft(row)) throw new Failure(Code.TRIAL_POLICY_DRAFT_CONFLICT);
        return new TrialPolicyDraft(row.id(), row.campaign(), row.version(), row.seconds(), row.days(), false, null, row.revision(), row.hash());
    }
    static TrialPolicyState state(StoredPolicy row, UUID current) {
        return new TrialPolicyState(row.id(), row.campaign(), row.version(), row.seconds(), row.days(), row.enabled(), row.revision(), row.publishedAt(), current);
    }
    static String time(Instant time) { return time == null ? null : new DateTimeFormatterBuilder().appendInstant(6).toFormatter().format(time); }
    static String audit(StoredPolicy row) {
        integrity(row);
        if (row.publishedAt() == null && !draft(row)) throw unavailable();
        var values = new TreeMap<String, Object>();
        values.put("campaignKey", row.campaign()); values.put("enabled", row.enabled()); values.put("grantedSeconds", row.seconds());
        values.put("policyVersionId", row.id().toString()); values.put("publishedAt", time(row.publishedAt()));
        values.put("publishedByEmployeeId", row.publisher() == null ? null : row.publisher().toString()); values.put("revision", row.revision());
        values.put("snapshotSha256", row.hash()); values.put("status", row.publishedAt() == null ? "DRAFT" : row.enabled() ? "PUBLISHED_ENABLED" : "PUBLISHED_DISABLED");
        values.put("validDays", row.days()); values.put("versionNo", row.version());
        return json(values);
    }
    static String payload(StoredPolicy row) {
        return json(Map.of("trialPolicyVersionId", row.id().toString(), "campaignKey", row.campaign(), "versionNo", row.version(),
                "grantedSeconds", row.seconds(), "validDays", row.days(), "enabled", row.enabled(), "publishedAt", time(row.publishedAt()), "snapshotSha256", row.hash()));
    }
    static Failure unavailable() { return new Failure(Code.SERVICE_UNAVAILABLE); }
    record StoredPolicy(UUID id, String campaign, int version, int seconds, int days, boolean enabled, String snapshot,
            String hash, UUID publisher, Instant publishedAt, int revision) { }
}
