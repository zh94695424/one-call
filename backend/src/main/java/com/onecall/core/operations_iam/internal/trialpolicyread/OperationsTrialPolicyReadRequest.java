package com.onecall.core.operations_iam.internal.trialpolicyread;

import com.onecall.core.operations_iam.subjectread.OperationsTrialPolicyReadService.RawListRequest;
import com.onecall.core.operations_iam.subjectread.OperationsSubjectReadService.Code;
import com.onecall.core.operations_iam.subjectread.OperationsSubjectReadService.Failure;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.List;
import java.util.Map;
import java.util.Set;
import org.springframework.http.MediaType;

public record OperationsTrialPolicyReadRequest(int limit, String cursor) {
    static final String PURPOSE = "onecall:operations-trial-policy-list:cursor:v1";
    static final String ENDPOINT = "GET /api/v1/operations/trial-policies";
    static final String SORT = "versionNo desc, policyVersionId desc";
    private static final byte[] EMPTY_FILTER_DIGEST = computeEmptyFilterDigest();

    public static byte[] emptyFilterDigest() { return EMPTY_FILTER_DIGEST.clone(); }

    public static OperationsTrialPolicyReadRequest parse(RawListRequest raw) {
        if (raw == null) throw invalid();
        shape(raw.query(), Set.of("cursor", "limit"));
        int limit = 20;
        String limitText = value(raw.query(), "limit");
        if (limitText != null) {
            if (!limitText.matches("[0-9]{1,3}")) throw invalid();
            limit = Integer.parseInt(limitText);
            if (limit < 1 || limit > 100) throw invalid();
        }
        accept(raw.accept());
        String cursor = value(raw.query(), "cursor");
        if (cursor != null) OperationsTrialPolicyCursorCodec.frame(cursor);
        return new OperationsTrialPolicyReadRequest(limit, cursor);
    }
    private static byte[] computeEmptyFilterDigest() {
        var bytes = ByteBuffer.allocate(4 + "filters".length() + 4);
        bytes.put(lp("filters")).putInt(0);
        try { return MessageDigest.getInstance("SHA-256").digest(bytes.array()); }
        catch (NoSuchAlgorithmException impossible) { throw new Failure(Code.INTERNAL); }
    }
    private static void shape(Map<String, List<String>> query, Set<String> allowed) {
        if (query == null) throw invalid();
        query.forEach((key, values) -> {
            if (key == null || !allowed.contains(key) || values == null || values.size() != 1 || values.getFirst() == null)
                throw invalid();
        });
    }
    private static String value(Map<String, List<String>> query, String key) {
        return query.containsKey(key) ? query.get(key).getFirst() : null;
    }
    static byte[] lp(String value) {
        byte[] bytes = value.getBytes(StandardCharsets.US_ASCII);
        return ByteBuffer.allocate(4 + bytes.length).putInt(bytes.length).put(bytes).array();
    }
    private static void accept(List<String> headers) {
        if (headers == null) throw invalid();
        if (headers.isEmpty()) return;
        try {
            if (headers.stream().anyMatch(header -> header == null || header.isBlank())) throw invalid();
            var accepted = MediaType.parseMediaTypes(headers).stream()
                    .filter(media -> media.isCompatibleWith(MediaType.APPLICATION_JSON)
                            && media.getParameters().keySet().stream().allMatch(key -> "q".equalsIgnoreCase(key)
                            || "charset".equalsIgnoreCase(key) && "UTF-8".equalsIgnoreCase(media.getParameter(key))))
                    .sorted((left, right) -> {
                        int leftRank = (left.isWildcardType() ? 0 : 1) + (left.isWildcardSubtype() ? 0 : 1);
                        int rightRank = (right.isWildcardType() ? 0 : 1) + (right.isWildcardSubtype() ? 0 : 1);
                        int rank = Integer.compare(rightRank, leftRank);
                        return rank != 0 ? rank : Double.compare(right.getQualityValue(), left.getQualityValue());
                    }).findFirst();
            if (accepted.isEmpty() || accepted.get().getQualityValue() == 0) throw invalid();
        } catch (IllegalArgumentException malformed) { throw invalid(); }
    }
    private static Failure invalid() { return new Failure(Code.VALIDATION_FAILED); }
    @Override public String toString() { return "OperationsTrialPolicyReadRequest[REDACTED]"; }
}
