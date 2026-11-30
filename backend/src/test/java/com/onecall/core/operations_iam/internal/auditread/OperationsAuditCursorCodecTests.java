package com.onecall.core.operations_iam.internal.auditread;

import static org.assertj.core.api.Assertions.*;
import static com.onecall.archtests.operations.OperationsAuditReadTestProviders.*;
import com.onecall.core.operations_iam.internal.subjectread.OperationsSubjectReadProperties;
import com.onecall.core.operations_iam.subjectread.OperationsAuditReadPorts.Anchor;
import com.onecall.core.operations_iam.subjectread.OperationsSubjectReadService.Code;
import com.onecall.core.operations_iam.subjectread.OperationsSubjectReadService.Failure;
import java.time.Instant;
import java.util.*;
import org.junit.jupiter.api.Test;

class OperationsAuditCursorCodecTests {
    private final OperationsAuditCursorCodec codec = new OperationsAuditCursorCodec(properties());
    private void fails(String cursor, byte[] expected, Code code) {
        assertThatThrownBy(() -> codec.decode(cursor, expected)).isInstanceOfSatisfying(Failure.class,
                failure -> assertThat(failure.code()).isEqualTo(code));
    }
    @Test void authenticatedRoundTripIsRandomizedOpaqueAndLimitIndependent() {
        var anchor = new Anchor(TIME, AUDIT);
        String cursor = codec.encode(anchor, OperationsAuditReadRequest.emptyFilterDigest());
        assertThat(cursor).hasSizeLessThanOrEqualTo(512).doesNotContain(AUDIT.toString());
        assertThat(codec.encode(anchor, OperationsAuditReadRequest.emptyFilterDigest())).isNotEqualTo(cursor);
        assertThat(codec.decode(cursor, OperationsAuditReadRequest.emptyFilterDigest())).isEqualTo(anchor);
        byte[] callerCopy = OperationsAuditReadRequest.emptyFilterDigest();
        String isolated = codec.encode(anchor, callerCopy);
        Arrays.fill(callerCopy, (byte) 0);
        assertThat(codec.decode(isolated, OperationsAuditReadRequest.emptyFilterDigest())).isEqualTo(anchor);
        assertThat(OperationsAuditReadRequest.emptyFilterDigest()).isNotEqualTo(new byte[32]);
        var wholeSecond = new Anchor(Instant.parse("2026-11-30T00:00:00Z"), AUDIT);
        assertThat(codec.decode(codec.encode(wholeSecond, OperationsAuditReadRequest.emptyFilterDigest()),
                OperationsAuditReadRequest.emptyFilterDigest())).isEqualTo(wholeSecond);
    }
    @Test void digestMismatchSeamIsFilterMismatchOnlyAfterAuthentication() {
        byte[] other = new byte[32];
        Arrays.fill(other, (byte) 7);
        String cursor = codec.encode(new Anchor(TIME, AUDIT), other);
        fails(cursor, OperationsAuditReadRequest.emptyFilterDigest(), Code.CURSOR_FILTER_MISMATCH);
        byte[] bytes = Base64.getUrlDecoder().decode(cursor);
        for (int offset : List.of(0, 2, 10, 22, bytes.length - 1)) {
            byte[] mutant = bytes.clone(); mutant[offset] ^= 1;
            fails(Base64.getUrlEncoder().withoutPadding().encodeToString(mutant),
                    OperationsAuditReadRequest.emptyFilterDigest(), Code.CURSOR_INVALID);
        }
    }
    @Test void structuralDigestGuardsRejectNullAndWrongLengthAtTheSeam() {
        var anchor = new Anchor(TIME, AUDIT);
        for (byte[] bad : Arrays.asList(null, new byte[31], new byte[33])) {
            assertThatThrownBy(() -> codec.encode(anchor, bad)).isInstanceOfSatisfying(Failure.class,
                    failure -> assertThat(failure.code()).isEqualTo(Code.SERVICE_UNAVAILABLE));
        }
        String cursor = codec.encode(anchor, OperationsAuditReadRequest.emptyFilterDigest());
        for (byte[] bad : Arrays.asList(null, new byte[31], new byte[33])) {
            assertThatThrownBy(() -> codec.decode(cursor, bad)).isInstanceOfSatisfying(Failure.class,
                    failure -> assertThat(failure.code()).isEqualTo(Code.SERVICE_UNAVAILABLE));
        }
    }
    @Test void canonicalFrameAndAnchorValidationAreStrict() {
        for (String value : List.of("", " ", "1", "offset=10", "A".repeat(513), "YWJj=", "!"))
            fails(value, OperationsAuditReadRequest.emptyFilterDigest(), Code.CURSOR_INVALID);
        assertThatThrownBy(() -> codec.encode(new Anchor(null, AUDIT), OperationsAuditReadRequest.emptyFilterDigest()))
                .isInstanceOfSatisfying(Failure.class, failure -> assertThat(failure.code()).isEqualTo(Code.SERVICE_UNAVAILABLE));
        assertThatThrownBy(() -> codec.encode(new Anchor(TIME, null), OperationsAuditReadRequest.emptyFilterDigest()))
                .isInstanceOfSatisfying(Failure.class, failure -> assertThat(failure.code()).isEqualTo(Code.SERVICE_UNAVAILABLE));
        assertThatThrownBy(() -> codec.encode(null, OperationsAuditReadRequest.emptyFilterDigest()))
                .isInstanceOfSatisfying(Failure.class, failure -> assertThat(failure.code()).isEqualTo(Code.SERVICE_UNAVAILABLE));
        String cursor = codec.encode(new Anchor(TIME, AUDIT), OperationsAuditReadRequest.emptyFilterDigest());
        byte[] bytes = Base64.getUrlDecoder().decode(cursor);
        fails(Base64.getUrlEncoder().encodeToString(bytes), OperationsAuditReadRequest.emptyFilterDigest(), Code.CURSOR_INVALID);
        fails(Base64.getUrlEncoder().withoutPadding().encodeToString(Arrays.copyOf(bytes, bytes.length - 1)),
                OperationsAuditReadRequest.emptyFilterDigest(), Code.CURSOR_INVALID);
    }
    @Test void uuidSignBoundaryAnchorsRoundTripWithUnsignedOrdering() {
        var high = new Anchor(TIME, new UUID(-1L, -1L));
        var low = new Anchor(TIME, new UUID(0L, 1L));
        for (Anchor anchor : List.of(high, low, new Anchor(TIME, new UUID(Long.MIN_VALUE, Long.MAX_VALUE)),
                new Anchor(Instant.parse("0001-01-01T00:00:00Z"), AUDIT),
                new Anchor(Instant.parse("9999-12-31T23:59:59.999999Z"), AUDIT))) {
            String cursor = codec.encode(anchor, OperationsAuditReadRequest.emptyFilterDigest());
            assertThat(codec.decode(cursor, OperationsAuditReadRequest.emptyFilterDigest())).isEqualTo(anchor);
        }
        assertThat(Long.compareUnsigned(high.auditId().getMostSignificantBits(), low.auditId().getMostSignificantBits())).isPositive();
    }
    @Test void rotationRetainsOnlyExplicitKeysAndConfigurationFailsClosed() {
        var old = properties().cursor().keys().getFirst();
        byte[] key = new byte[32]; Arrays.fill(key, (byte) 45);
        var active = new OperationsSubjectReadProperties.KeyEntry("rotated", Base64.getUrlEncoder().withoutPadding().encodeToString(key));
        var rotated = new OperationsAuditCursorCodec(new OperationsSubjectReadProperties(true, null,
                new OperationsSubjectReadProperties.Cursor(active.id(), List.of(active, old))));
        String cursor = codec.encode(new Anchor(TIME, AUDIT), OperationsAuditReadRequest.emptyFilterDigest());
        assertThat(rotated.decode(cursor, OperationsAuditReadRequest.emptyFilterDigest()).auditId()).isEqualTo(AUDIT);
        fails(rotated.encode(new Anchor(TIME, AUDIT), OperationsAuditReadRequest.emptyFilterDigest()),
                OperationsAuditReadRequest.emptyFilterDigest(), Code.CURSOR_INVALID);
        assertThatThrownBy(() -> new OperationsAuditCursorCodec(null)).isInstanceOfSatisfying(Failure.class,
                failure -> assertThat(failure.code()).isEqualTo(Code.SERVICE_UNAVAILABLE));
        assertThat(codec.toString()).contains("REDACTED").doesNotContain(old.material());
    }
}
