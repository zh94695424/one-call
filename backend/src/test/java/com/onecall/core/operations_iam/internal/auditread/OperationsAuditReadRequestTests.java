package com.onecall.core.operations_iam.internal.auditread;

import static org.assertj.core.api.Assertions.*;
import static com.onecall.archtests.operations.OperationsAuditReadTestProviders.*;
import com.onecall.core.operations_iam.subjectread.OperationsAuditReadService.*;
import com.onecall.core.operations_iam.subjectread.OperationsAuditReadPorts.Anchor;
import com.onecall.core.operations_iam.subjectread.OperationsSubjectReadService.Code;
import com.onecall.core.operations_iam.subjectread.OperationsSubjectReadService.Failure;
import java.nio.ByteBuffer;
import java.security.MessageDigest;
import java.util.*;
import org.junit.jupiter.api.Test;

class OperationsAuditReadRequestTests {
    private void invalid(Map<String, List<String>> query, Code code) {
        assertThatThrownBy(() -> OperationsAuditReadRequest.parse(raw(query))).isInstanceOfSatisfying(Failure.class,
                failure -> assertThat(failure.code()).isEqualTo(code));
    }
    @Test void defaultsBoundsAndCardinalityAreExact() {
        assertThat(OperationsAuditReadRequest.parse(raw(Map.of())).limit()).isEqualTo(20);
        for (var entry : Map.of("1", 1, "001", 1, "020", 20, "100", 100).entrySet())
            assertThat(OperationsAuditReadRequest.parse(raw(Map.of("limit", List.of(entry.getKey())))).limit()).isEqualTo(entry.getValue());
        for (String limit : List.of("", "0", "101", "-1", "+1", "1.0", "1e1", " 1", "999999999999999"))
            invalid(Map.of("limit", List.of(limit)), Code.VALIDATION_FAILED);
        invalid(Map.of("limit", List.of("5", "6")), Code.VALIDATION_FAILED);
        invalid(Map.of("actorType", List.of("SYSTEM")), Code.VALIDATION_FAILED);
        invalid(Map.of("actionCode", List.of("ORDER_CREATED")), Code.VALIDATION_FAILED);
        invalid(Map.of("subjectId", List.of(AUDIT.toString())), Code.VALIDATION_FAILED);
        invalid(Map.of("limit", List.of()), Code.VALIDATION_FAILED);
    }
    @Test void emptyFilterDigestIsFixedThirtyTwoBytesAndIndependentOfLimitAndCursor() throws Exception {
        String pinned = "2ce47f64b12b4e9b7568a56fa0f1b52deef1af31405025bc34ef513552e3712f";
        assertThat(OperationsAuditReadRequest.emptyFilterDigest()).hasSize(32);
        assertThat(OperationsAuditReadRequest.emptyFilterDigest()).isNotEqualTo(new byte[32]);
        assertThat(HexFormat.of().formatHex(OperationsAuditReadRequest.emptyFilterDigest())).isEqualTo(pinned);
        byte[] domainSeparated = ByteBuffer.allocate(4 + "filters".length() + 4)
                .put(OperationsAuditReadRequest.lp("filters")).putInt(0).array();
        assertThat(HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(domainSeparated))).isEqualTo(pinned);
        byte[] first = OperationsAuditReadRequest.emptyFilterDigest();
        assertThat(first).isNotSameAs(OperationsAuditReadRequest.emptyFilterDigest());
        Arrays.fill(first, (byte) 0);
        assertThat(OperationsAuditReadRequest.parse(raw(Map.of("limit", List.of("100")))).limit()).isEqualTo(100);
        assertThat(HexFormat.of().formatHex(OperationsAuditReadRequest.emptyFilterDigest())).isEqualTo(pinned);
        String cursor = new OperationsAuditCursorCodec(properties()).encode(new Anchor(TIME, AUDIT), OperationsAuditReadRequest.emptyFilterDigest());
        assertThat(OperationsAuditReadRequest.parse(raw(Map.of("cursor", List.of(cursor)))).cursor()).isEqualTo(cursor);
        assertThat(HexFormat.of().formatHex(OperationsAuditReadRequest.emptyFilterDigest())).isEqualTo(pinned);
    }
    @Test void malformedLimitBeatsCursorAndUnknownKeysAreNotFilters() {
        invalid(Map.of("limit", List.of("0"), "cursor", List.of("!")), Code.VALIDATION_FAILED);
        invalid(Map.of("unknown", List.of("x"), "cursor", List.of("!")), Code.VALIDATION_FAILED);
        invalid(Map.of("cursor", List.of("!")), Code.CURSOR_INVALID);
        assertThat(OperationsAuditReadRequest.parse(raw(Map.of())).cursor()).isNull();
    }
    @Test void acceptSpecificityAndRedactionRemainFrozen() {
        for (String header : List.of("application/json", "application/*", "*/*", "application/json;charset=UTF-8"))
            assertThat(OperationsAuditReadRequest.parse(new RawListRequest(Map.of(), List.of(header)))).isNotNull();
        for (String header : List.of("text/html", "application/json;q=0,*/*;q=1", "application/json;charset=ISO-8859-1", "application/json;foo=bar", ""))
            assertThatThrownBy(() -> OperationsAuditReadRequest.parse(new RawListRequest(Map.of(), List.of(header)))).isInstanceOf(Failure.class);
        assertThat(raw(Map.of("cursor", List.of("PRIVATE"))).toString()).doesNotContain("PRIVATE");
        assertThat(OperationsAuditReadRequest.parse(raw(Map.of())).toString()).contains("REDACTED");
    }
}
