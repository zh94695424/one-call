package com.onecall.core.operations_iam.subjectread;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.onecall.core.operations_iam.subjectlifecycle.OperationsSubjectLifecycleService.Caller;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public interface OperationsTrialPolicyReadService {
    TrialPolicyPage list(Caller caller, RawListRequest request);

    record RawListRequest(Map<String, List<String>> query, List<String> accept) {
        public RawListRequest { query = copyQuery(query); accept = copyValues(accept); }
        @Override public String toString() { return "RawListRequest[REDACTED]"; }
    }
    private static Map<String, List<String>> copyQuery(Map<String, List<String>> query) {
        if (query == null) return null;
        var result = new LinkedHashMap<String, List<String>>();
        query.forEach((key, values) -> result.put(key, copyValues(values)));
        return Collections.unmodifiableMap(result);
    }
    private static List<String> copyValues(List<String> values) {
        return values == null ? null : Collections.unmodifiableList(new ArrayList<>(values));
    }
    record TrialPolicySummary(UUID policyVersionId, String campaignKey, int versionNo, int grantedSeconds, int validDays,
            boolean enabled, @JsonInclude(JsonInclude.Include.ALWAYS) Instant publishedAt, int revision) { }
    record TrialPolicyPage(List<TrialPolicySummary> items,
            @JsonInclude(JsonInclude.Include.ALWAYS) String nextCursor, boolean hasMore) {
        public TrialPolicyPage { items = List.copyOf(items); }
    }
}
