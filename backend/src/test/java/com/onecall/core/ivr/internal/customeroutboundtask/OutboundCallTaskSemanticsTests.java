package com.onecall.core.ivr.internal.customeroutboundtask;

import static org.assertj.core.api.Assertions.*;
import com.onecall.core.ivr.customeroutboundtask.CustomerOutboundCallTaskService.*;
import com.onecall.core.ivr.internal.customeroutboundtask.OutboundCallTaskRepository.Task;
import java.time.Instant;
import java.util.*;
import org.junit.jupiter.api.Test;

class OutboundCallTaskSemanticsTests {
    @Test void cancellationFingerprintDistinguishesReferenceAndOmitsMutableState() {
        var account = new UUID(0, 1);
        var personal = new com.onecall.core.ivr.customeroutboundtask.CustomerOutboundCallTaskService.Caller(account, "WEB", "PERSONAL", null);
        var command = new com.onecall.core.ivr.customeroutboundtask.CustomerOutboundCallTaskService.CancelCommand("legacy-task-id", null, "key");
        String golden = "{\"action\":\"CANCEL\",\"clientReference\":null,\"createdByAccountId\":\"00000000-0000-0000-0000-000000000001\",\"ownerAccountId\":\"00000000-0000-0000-0000-000000000001\",\"ownerOrganizationId\":null,\"taskId\":\"legacy-task-id\"}";
        assertThat(OutboundCallTaskSemantics.sha256(golden)).isEqualTo("07e9b66995136d3fae4edef4d5c0ce58d717dd1f106498e5b5aaef37e7bfb9ef");
        assertThat(OutboundCallTaskSemantics.cancellationFingerprint(command, personal)).isEqualTo(OutboundCallTaskSemantics.sha256(golden));
        assertThat(OutboundCallTaskSemantics.cancellationFingerprint(new com.onecall.core.ivr.customeroutboundtask.CustomerOutboundCallTaskService.CancelCommand("legacy-task-id", null, "different"), personal))
                .isEqualTo(OutboundCallTaskSemantics.cancellationFingerprint(command, personal));
        for (String reference : java.util.List.of("x", " x ", "𐐀"))
            assertThat(OutboundCallTaskSemantics.cancellationFingerprint(new com.onecall.core.ivr.customeroutboundtask.CustomerOutboundCallTaskService.CancelCommand("legacy-task-id", reference, "key"), personal))
                    .isNotEqualTo(OutboundCallTaskSemantics.cancellationFingerprint(command, personal));
        var organization = new com.onecall.core.ivr.customeroutboundtask.CustomerOutboundCallTaskService.Caller(account, "MINIAPP", "ORGANIZATION", new UUID(0, 2));
        String organizationGolden = golden.replace("\"ownerAccountId\":\"00000000-0000-0000-0000-000000000001\"", "\"ownerAccountId\":null")
                .replace("\"ownerOrganizationId\":null", "\"ownerOrganizationId\":\"00000000-0000-0000-0000-000000000002\"");
        assertThat(OutboundCallTaskSemantics.sha256(organizationGolden)).isEqualTo("58180242688ac152c0721a7ab923753729ef6882bea92d02ebaa4197ed6014d3");
        assertThat(OutboundCallTaskSemantics.cancellationFingerprint(command, organization)).isEqualTo(OutboundCallTaskSemantics.sha256(organizationGolden));
        var binder = new com.onecall.core.customer_iam.internal.web.CustomerOutboundCallTaskJsonBinder();
        assertThat(binder.bindCancellation("{}".getBytes(java.nio.charset.StandardCharsets.UTF_8)).clientReference()).isNull();
        assertThatThrownBy(() -> binder.bindCancellation("{\"clientReference\":null}".getBytes(java.nio.charset.StandardCharsets.UTF_8))).isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> OutboundCallTaskSemantics.canonical(null)).hasMessage("INTERNAL").hasNoCause();
    }
    @Test void normalizesOnlyApprovedAsciiSeparatorsWithoutCountryInference() {
        assertThat(OutboundCallTaskSemantics.normalize("+1 (234)-567 8901")).isEqualTo("+12345678901");
        for (String number : List.of("123456", "123456789012345", "+123456", "012345", "01012345678"))
            assertThat(OutboundCallTaskSemantics.normalize(number)).isEqualTo(number);
        assertThat(OutboundCallTaskSemantics.normalize("123456")).isNotEqualTo(OutboundCallTaskSemantics.normalize("+123456"));
    }
    @Test void rejectsUndialableSyntaxUnicodeControlsAndOverlongCallee() {
        for (String number : List.of("", " ", "12345", "1234567890123456", "00123456", "01234", "000000", "1\t23456", "1\n23456", "１２３４５６", "123456x1", "123456#", "123456*", "+012345", "++123456", "123,456", "123\0"))
            assertThatThrownBy(() -> OutboundCallTaskSemantics.normalize(number)).isInstanceOf(com.onecall.core.ivr.customeroutboundtask.OutboundCallTaskException.class).hasMessage("VALIDATION_FAILED").hasNoCause();
        assertThatThrownBy(() -> OutboundCallTaskSemantics.normalize(" ".repeat(129))).hasMessage("VALIDATION_FAILED");
    }
    @Test void masksEveryMiddleDigitWithoutUsingMaskAsIdentity() {
        assertThat(OutboundCallTaskSemantics.mask("+12345678901")).isEqualTo("+123******01");
        assertThat(OutboundCallTaskSemantics.mask("123456")).isEqualTo("123*56");
        assertThat(OutboundCallTaskSemantics.mask("12345678901")).isEqualTo(OutboundCallTaskSemantics.mask("12300000001"));
    }
    @Test void creationFingerprintHasExactlyFrozenSemanticFields() {
        UUID account = new UUID(0, 1), binding = new UUID(0, 2), subject = new UUID(0, 3);
        var caller = new Caller(account, "WEB", "PERSONAL", null);
        var command = new CreateCommand(binding, "123456", null, "first", "key");
        String json = "{\"businessType\":\"EVIDENCE_CALL\",\"calleeNumberNormalized\":\"123456\",\"callerBindingId\":\"00000000-0000-0000-0000-000000000002\",\"callerNumberHmac\":\"" + "a".repeat(64) + "\",\"createdByAccountId\":\"00000000-0000-0000-0000-000000000001\",\"ownerAccountId\":\"00000000-0000-0000-0000-000000000001\",\"ownerOrganizationId\":null,\"subjectId\":\"00000000-0000-0000-0000-000000000003\"}";
        assertThat(OutboundCallTaskSemantics.fingerprint(command, caller, subject, "a".repeat(64))).isEqualTo(OutboundCallTaskSemantics.sha256(json));
        assertThat(OutboundCallTaskSemantics.fingerprint(new CreateCommand(binding, "123-456", "EVIDENCE_CALL", "changed", "other"), caller, subject, "a".repeat(64))).isEqualTo(OutboundCallTaskSemantics.sha256(json));
        assertThat(command.toString()).doesNotContain("123456", "first", "key");
    }
    @Test void rejectsMalformedWrongPurposeAndNonRoundtrippingCipherResults() {
        for (String envelope : List.of("plain", "v2.k.AAAA", "v1.k.AA==", "v1..AAAA", "v1.k.____", "v1.k." + Base64.getUrlEncoder().withoutPadding().encodeToString(new byte[28])))
            assertThatThrownBy(() -> OutboundCallTaskSemantics.seal("123456", cipher(envelope, "123456"))).hasMessage("SERVICE_UNAVAILABLE").hasNoCause();
        String envelope = "v1.k05.ref:/1." + Base64.getUrlEncoder().withoutPadding().encodeToString(new byte[34]);
        assertThat(OutboundCallTaskSemantics.seal("123456", cipher(envelope, "123456"))).isEqualTo(envelope);
        assertThatThrownBy(() -> OutboundCallTaskSemantics.seal("123456", cipher(envelope, "654321"))).hasMessage("SERVICE_UNAVAILABLE");
        assertThatThrownBy(() -> OutboundCallTaskSemantics.seal("123456", null)).hasMessage("SERVICE_UNAVAILABLE");
        assertThatThrownBy(() -> OutboundCallTaskSemantics.seal("123456", new OutboundTaskUnavailableProviders.UnavailableCipher())).hasMessage("SERVICE_UNAVAILABLE");
    }
    @Test void projectsEffectiveExpiryAtEqualityButNeverExpiresClaimed() {
        Instant deadline = Instant.parse("2026-12-08T00:00:30Z");
        var pending = task("PENDING", deadline);
        assertThat(DefaultCustomerOutboundCallTaskService.view(pending, "123***45", deadline.minusNanos(1), "400***12").status()).isEqualTo("PENDING");
        var expired = DefaultCustomerOutboundCallTaskService.view(pending, "123***45", deadline, "400***12");
        assertThat(expired.status()).isEqualTo("EXPIRED"); assertThat(expired.reasonCode()).isEqualTo("TASK_EXPIRED");
        assertThat(expired.expiresAt()).isEqualTo(deadline);
        assertThat(DefaultCustomerOutboundCallTaskService.view(task("CLAIMED", deadline), "123***45", deadline.plusSeconds(1), "400***12").status()).isEqualTo("CLAIMED");
    }
    private static Task task(String status, Instant expiry) {
        return new Task(UUID.randomUUID(), "legacy-task-id", UUID.randomUUID(), UUID.randomUUID(), UUID.randomUUID(), null, UUID.randomUUID(), "a".repeat(64), "123***45", "EVIDENCE_CALL", status, null, 30, expiry, "key", "b".repeat(64), expiry.minusSeconds(30));
    }
    static OutboundTaskPhoneCipher cipher(String envelope, String opened) {
        return new OutboundTaskPhoneCipher() {
            public OutboundTaskProviderResult<SealedPhone> seal(byte[] input, Purpose purpose, DataClass dataClass) {
                assertThat(purpose).isEqualTo(Purpose.PHONE_NUMBER); assertThat(dataClass).isEqualTo(DataClass.D06);
                return new OutboundTaskProviderResult.Available<>(new SealedPhone(envelope));
            }
            public OutboundTaskProviderResult<byte[]> open(SealedPhone phone, Purpose purpose, DataClass dataClass) {
                assertThat(purpose).isEqualTo(Purpose.PHONE_NUMBER); assertThat(dataClass).isEqualTo(DataClass.D06);
                return new OutboundTaskProviderResult.Available<>(opened.getBytes(java.nio.charset.StandardCharsets.UTF_8));
            }
        };
    }
    @Test void changedCalleeButNotChangedMetadataExpressesReplacement() {
        UUID account = UUID.randomUUID(), binding = UUID.randomUUID(), subject = UUID.randomUUID();
        var caller = new Caller(account, "WEB", "PERSONAL", null);
        var first = new CreateCommand(binding, "123456", null, "first", "first-key");
        String fingerprint = OutboundCallTaskSemantics.fingerprint(first, caller, subject, "a".repeat(64));
        var task = new Task(UUID.randomUUID(), "opaque-old", binding, subject, account, null, account, "a".repeat(64), "123*56", "EVIDENCE_CALL", "PENDING", null, 30, Instant.EPOCH.plusSeconds(30), "first-key", fingerprint, Instant.EPOCH);
        var metadata = new CreateCommand(binding, "123-456", "EVIDENCE_CALL", "different", "fresh-key");
        var changed = new CreateCommand(binding, "123956", "EVIDENCE_CALL", "different", "fresh-key");
        assertThat(OutboundCallTaskSemantics.replacementCompatible(task, changed, caller, subject, task.hmac())).isTrue();
        assertThat(OutboundCallTaskSemantics.fingerprint(metadata, caller, subject, task.hmac())).isEqualTo(fingerprint);
        assertThat(OutboundCallTaskSemantics.fingerprint(changed, caller, subject, task.hmac())).isNotEqualTo(fingerprint);
        assertThat(OutboundCallTaskSemantics.mask(changed.callee())).isEqualTo(task.mask());
        assertThat(OutboundCallTaskSemantics.replacementCompatible(task, changed, caller, UUID.randomUUID(), task.hmac())).isFalse();
        assertThat(OutboundCallTaskSemantics.replacementCompatible(task, changed, new Caller(UUID.randomUUID(), "WEB", "PERSONAL", null), subject, task.hmac())).isFalse();
        assertThat(OutboundCallTaskSemantics.replacementCompatible(task, new CreateCommand(UUID.randomUUID(), changed.callee(), null, null, "fresh"), caller, subject, task.hmac())).isFalse();
    }

}
