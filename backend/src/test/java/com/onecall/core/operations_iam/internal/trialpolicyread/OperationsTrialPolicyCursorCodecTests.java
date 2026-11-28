package com.onecall.core.operations_iam.internal.trialpolicyread;

import static org.assertj.core.api.Assertions.*;
import static com.onecall.archtests.operations.OperationsTrialPolicyReadTestProviders.*;
import com.onecall.core.operations_iam.internal.subjectread.OperationsSubjectReadProperties;
import com.onecall.core.operations_iam.subjectread.OperationsTrialPolicyReadPorts.Anchor;
import com.onecall.core.operations_iam.subjectread.OperationsSubjectReadService.Code;
import com.onecall.core.operations_iam.subjectread.OperationsSubjectReadService.Failure;
import java.util.*;
import org.junit.jupiter.api.Test;

class OperationsTrialPolicyCursorCodecTests {
    private final OperationsTrialPolicyCursorCodec codec = new OperationsTrialPolicyCursorCodec(properties());
    private void fails(String cursor, byte[] expected, Code code) {
        assertThatThrownBy(() -> codec.decode(cursor, expected)).isInstanceOfSatisfying(Failure.class,
                failure -> assertThat(failure.code()).isEqualTo(code));
    }
    @Test void authenticatedRoundTripIsRandomizedOpaqueAndLimitIndependent() {
        var anchor = new Anchor(3, POLICY);
        String cursor = codec.encode(anchor, OperationsTrialPolicyReadRequest.emptyFilterDigest());
        assertThat(cursor).hasSizeLessThanOrEqualTo(512).doesNotContain(POLICY.toString());
        assertThat(codec.encode(anchor, OperationsTrialPolicyReadRequest.emptyFilterDigest())).isNotEqualTo(cursor);
        assertThat(codec.decode(cursor, OperationsTrialPolicyReadRequest.emptyFilterDigest())).isEqualTo(anchor);
        byte[] callerCopy = OperationsTrialPolicyReadRequest.emptyFilterDigest();
        String isolated = codec.encode(anchor, callerCopy);
        Arrays.fill(callerCopy, (byte) 0);
        assertThat(codec.decode(isolated, OperationsTrialPolicyReadRequest.emptyFilterDigest())).isEqualTo(anchor);
        assertThat(OperationsTrialPolicyReadRequest.emptyFilterDigest()).isNotEqualTo(new byte[32]);
    }
    @Test void digestMismatchSeamIsFilterMismatchOnlyAfterAuthentication() {
        byte[] other = new byte[32];
        Arrays.fill(other, (byte) 7);
        String cursor = codec.encode(new Anchor(3, POLICY), other);
        fails(cursor, OperationsTrialPolicyReadRequest.emptyFilterDigest(), Code.CURSOR_FILTER_MISMATCH);
        byte[] bytes = Base64.getUrlDecoder().decode(cursor);
        for (int offset : List.of(0, 2, 10, 22, bytes.length - 1)) {
            byte[] mutant = bytes.clone(); mutant[offset] ^= 1;
            fails(Base64.getUrlEncoder().withoutPadding().encodeToString(mutant),
                    OperationsTrialPolicyReadRequest.emptyFilterDigest(), Code.CURSOR_INVALID);
        }
    }
    @Test void structuralDigestGuardsRejectNullAndWrongLengthAtTheSeam() {
        var anchor = new Anchor(3, POLICY);
        for (byte[] bad : Arrays.asList(null, new byte[31], new byte[33])) {
            assertThatThrownBy(() -> codec.encode(anchor, bad)).isInstanceOfSatisfying(Failure.class,
                    failure -> assertThat(failure.code()).isEqualTo(Code.SERVICE_UNAVAILABLE));
        }
        String cursor = codec.encode(anchor, OperationsTrialPolicyReadRequest.emptyFilterDigest());
        for (byte[] bad : Arrays.asList(null, new byte[31], new byte[33])) {
            assertThatThrownBy(() -> codec.decode(cursor, bad)).isInstanceOfSatisfying(Failure.class,
                    failure -> assertThat(failure.code()).isEqualTo(Code.SERVICE_UNAVAILABLE));
        }
    }
    @Test void canonicalFrameAndAnchorValidationAreStrict() {
        for (String value : List.of("", " ", "1", "offset=10", "A".repeat(513), "YWJj=", "!"))
            fails(value, OperationsTrialPolicyReadRequest.emptyFilterDigest(), Code.CURSOR_INVALID);
        assertThatThrownBy(() -> codec.encode(new Anchor(0, POLICY), OperationsTrialPolicyReadRequest.emptyFilterDigest()))
                .isInstanceOfSatisfying(Failure.class, failure -> assertThat(failure.code()).isEqualTo(Code.SERVICE_UNAVAILABLE));
        assertThatThrownBy(() -> codec.encode(new Anchor(1, null), OperationsTrialPolicyReadRequest.emptyFilterDigest()))
                .isInstanceOfSatisfying(Failure.class, failure -> assertThat(failure.code()).isEqualTo(Code.SERVICE_UNAVAILABLE));
        assertThatThrownBy(() -> codec.encode(null, OperationsTrialPolicyReadRequest.emptyFilterDigest()))
                .isInstanceOfSatisfying(Failure.class, failure -> assertThat(failure.code()).isEqualTo(Code.SERVICE_UNAVAILABLE));
    }
    @Test void uuidSignBoundaryAnchorsRoundTripWithUnsignedOrdering() {
        var high = new Anchor(5, new UUID(-1L, -1L));
        var low = new Anchor(5, new UUID(0L, 1L));
        for (Anchor anchor : List.of(high, low, new Anchor(1, new UUID(Long.MIN_VALUE, Long.MAX_VALUE)))) {
            String cursor = codec.encode(anchor, OperationsTrialPolicyReadRequest.emptyFilterDigest());
            assertThat(codec.decode(cursor, OperationsTrialPolicyReadRequest.emptyFilterDigest())).isEqualTo(anchor);
        }
        assertThat(Long.compareUnsigned(high.policyVersionId().getMostSignificantBits(), low.policyVersionId().getMostSignificantBits())).isPositive();
    }
    @Test void rotationRetainsOnlyExplicitKeysAndConfigurationFailsClosed() {
        var old = properties().cursor().keys().getFirst();
        byte[] key = new byte[32]; Arrays.fill(key, (byte) 44);
        var active = new OperationsSubjectReadProperties.KeyEntry("rotated", Base64.getUrlEncoder().withoutPadding().encodeToString(key));
        var rotated = new OperationsTrialPolicyCursorCodec(new OperationsSubjectReadProperties(true, null,
                new OperationsSubjectReadProperties.Cursor(active.id(), List.of(active, old))));
        String cursor = codec.encode(new Anchor(3, POLICY), OperationsTrialPolicyReadRequest.emptyFilterDigest());
        assertThat(rotated.decode(cursor, OperationsTrialPolicyReadRequest.emptyFilterDigest()).policyVersionId()).isEqualTo(POLICY);
        fails(rotated.encode(new Anchor(3, POLICY), OperationsTrialPolicyReadRequest.emptyFilterDigest()),
                OperationsTrialPolicyReadRequest.emptyFilterDigest(), Code.CURSOR_INVALID);
        assertThatThrownBy(() -> new OperationsTrialPolicyCursorCodec(null)).isInstanceOfSatisfying(Failure.class,
                failure -> assertThat(failure.code()).isEqualTo(Code.SERVICE_UNAVAILABLE));
        assertThat(codec.toString()).contains("REDACTED").doesNotContain(old.material());
    }
}
