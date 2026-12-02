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

public interface OperationsAuditReadService {
    AuditFactPage list(Caller caller, RawListRequest request, UUID traceId);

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
    record RedactedAuditSnapshot(@JsonInclude(JsonInclude.Include.NON_NULL) String status,
            @JsonInclude(JsonInclude.Include.NON_NULL) Integer revision,
            @JsonInclude(JsonInclude.Include.NON_NULL) String reasonCode) { }
    record AuditFact(UUID auditId, Instant occurredAt, String actorType,
            @JsonInclude(JsonInclude.Include.ALWAYS) UUID actorId, String actionCode, String objectType,
            @JsonInclude(JsonInclude.Include.ALWAYS) UUID objectId,
            @JsonInclude(JsonInclude.Include.ALWAYS) String reasonCode,
            @JsonInclude(JsonInclude.Include.ALWAYS) RedactedAuditSnapshot beforeSnapshot,
            @JsonInclude(JsonInclude.Include.ALWAYS) RedactedAuditSnapshot afterSnapshot,
            @JsonInclude(JsonInclude.Include.ALWAYS) String traceId) { }
    record AuditFactPage(List<AuditFact> items,
            @JsonInclude(JsonInclude.Include.ALWAYS) String nextCursor, boolean hasMore) {
        public AuditFactPage { items = List.copyOf(items); }
    }
}
