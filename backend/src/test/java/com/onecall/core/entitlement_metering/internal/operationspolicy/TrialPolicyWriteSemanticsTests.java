package com.onecall.core.entitlement_metering.internal.operationspolicy;

import static org.assertj.core.api.Assertions.*;
import static com.onecall.core.entitlement_metering.internal.operationspolicy.TrialPolicyWriteSemantics.*;
import static com.onecall.core.operations_iam.trialpolicycommand.OperationsTrialPolicyCommand.*;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.time.Instant;
import java.util.*;
import org.junit.jupiter.api.Test;
import tools.jackson.databind.json.JsonMapper;

class TrialPolicyWriteSemanticsTests {
    private static final String CONTENT = "a".repeat(64);
    private static final String GOLDEN = "{\"campaign_key\":\"FIRST-TRIAL\",\"contentSha256\":\"" + CONTENT + "\",\"granted_seconds\":60,\"policyCode\":\"FIRST-TRIAL\",\"promptVersion\":\"prompt-α-😀\",\"valid_days\":1,\"version_no\":1}";
    private static final String HASH = "c5e766550c71f515390de789bfa000e6fdf8f633b072498e82ef087690f81307";
    private static final UUID POLICY = new UUID(49, 1), EMPLOYEE = new UUID(49, 2);
    private static final JsonMapper JSON = JsonMapper.builder().build();
    private StoredPolicy row(String snapshot, String hash) { return new StoredPolicy(POLICY, "FIRST-TRIAL", 1, 60, 1, false, snapshot, hash, null, null, 1); }
    private StoredPolicy published() { return new StoredPolicy(POLICY, "FIRST-TRIAL", 1, 60, 1, true, GOLDEN, HASH, EMPLOYEE, Instant.parse("2026-12-04T00:00:00.123456Z"), 2); }
    private void fails(Runnable action, Code code) { assertThatThrownBy(action::run).isInstanceOfSatisfying(Failure.class, failure -> assertThat(failure.code()).isEqualTo(code)); }
    @Test void canonicalSnapshotHasSevenSortedKeysAndExactUtf8Golden() { assertThat(snapshot(1,60,1,"prompt-α-😀",CONTENT)).isEqualTo(GOLDEN); assertThat(JSON.readTree(GOLDEN).size()).isEqualTo(7); assertThat(GOLDEN).doesNotContain("snapshot_sha256", "publisher", "revision", "policyVersion"); }
    @Test void snapshotHashMatchesIndependentGoldenDigest() throws Exception { assertThat(hash(GOLDEN)).isEqualTo(HASH).isNotEqualTo(CONTENT); assertThat(HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(GOLDEN.getBytes(StandardCharsets.UTF_8)))).isEqualTo(HASH); }
    @Test void exactMetadataChangesIdentityWithoutUnicodeNormalization() { assertThat(hash(snapshot(1,60,1,"prompt-β-😀",CONTENT))).isEqualTo("8282e4965b719ffeab74831dddf0b6691444ae69795e68bbde871129035a0a50"); assertThat(hash(snapshot(1,60,1,"prompt-α-😀","b".repeat(64)))).isEqualTo("45058983d14bc7922945b97b8d341c2c0b897e921e748b53833972fe8566647d"); assertThat(hash(snapshot(1,60,1,"é",CONTENT))).isEqualTo("a188e07a7104047b299f18adb1e15e918e1ff0caaf7d5a9d05064ee9e03e4a1c"); assertThat(hash(snapshot(1,60,1,"e\u0301",CONTENT))).isEqualTo("6f8c4ea7e403efda3378751a4e36fefe6e3f05df8193e57e434b12998765a4ee"); }
    @Test void integersArePositiveAndRevisionOverflowFailsClosed() { positive(1,Integer.MAX_VALUE); for (int value : List.of(0,-1,Integer.MIN_VALUE)) fails(() -> positive(value),Code.VALIDATION_FAILED); assertThat(next(Integer.MAX_VALUE-1)).isEqualTo(Integer.MAX_VALUE); for (int value : List.of(0,-1,Integer.MAX_VALUE)) fails(() -> next(value),Code.SERVICE_UNAVAILABLE); }
    @Test void metadataBoundsCountCodePointsWithoutTrimming() { for (String prompt : List.of("x", "😀".repeat(64), "  x  ", "\u00a0", "é", "e\u0301")) metadata(prompt,CONTENT); for (String prompt : List.of("", " \t\n", "\u0000", "x".repeat(65), "😀".repeat(65), "\ud800", "\udc00")) fails(() -> metadata(prompt,CONTENT),Code.VALIDATION_FAILED); fails(() -> metadata(null,CONTENT),Code.VALIDATION_FAILED); }
    @Test void contentIdentityRequiresLowercaseSixtyFourHexCharacters() { for (String content : List.of("", "a".repeat(63), "a".repeat(65), "A".repeat(64), "g".repeat(64), CONTENT+"\n")) fails(() -> metadata("prompt",content),Code.VALIDATION_FAILED); fails(() -> metadata("prompt",null),Code.VALIDATION_FAILED); }
    @Test void integrityRequiresExactSnapshotHashAndClosedTypedObject() { integrity(row(GOLDEN,HASH)); for (String bad : List.of("{}", "[]", "null", GOLDEN.replace("prompt-α-😀","other"), GOLDEN.replace("\"version_no\":1","\"version_no\":2"), GOLDEN.replace("\"valid_days\":1","\"valid_days\":1.0"), GOLDEN.replace("\"policyCode\":\"FIRST-TRIAL\"","\"policyCode\":\"OTHER\""), GOLDEN.replace("{","{\"extra\":null,"))) fails(() -> integrity(row(bad,HASH)),Code.SERVICE_UNAVAILABLE); fails(() -> integrity(row(GOLDEN,CONTENT)),Code.SERVICE_UNAVAILABLE); }
    @Test void replayIdentityIncludesBothConsentMetadataMembers() { var projection = JSON.readTree(replay(1,60,1,"prompt-α-😀",CONTENT)); assertThat(projection.size()).isEqualTo(8); assertThat(projection.path("snapshot_sha256").asString()).isEqualTo(HASH); var stored = row(GOLDEN,HASH); integrity(stored); assertThat(same(stored,60,1,"prompt-α-😀",CONTENT)).isTrue(); assertThat(same(stored,60,1,"prompt-β-😀",CONTENT)).isFalse(); assertThat(same(stored,60,1,"prompt-α-😀","b".repeat(64))).isFalse(); assertThat(same(stored,61,1,"prompt-α-😀",CONTENT)).isFalse(); }
    @Test void draftResponsePreservesExactNineKeysFalseAndNull() { var response = draftResponse(row(GOLDEN,HASH)); var encoded = JSON.valueToTree(response); assertThat(encoded.size()).isEqualTo(9); assertThat(encoded.path("enabled").asBoolean()).isFalse(); assertThat(encoded.path("publishedAt").isNull()).isTrue(); assertThat(encoded.path("snapshotSha256").asString()).isEqualTo(HASH); assertThat(encoded.has("promptVersion")).isFalse(); fails(() -> draftResponse(published()),Code.TRIAL_POLICY_DRAFT_CONFLICT); }
    @Test void stateResponsePreservesNineKeysAndCurrentIdentity() { var encoded = JSON.valueToTree(state(published(),POLICY)); assertThat(encoded.size()).isEqualTo(9); assertThat(encoded.path("currentEnabledPolicyVersionId").asString()).isEqualTo(POLICY.toString()); assertThat(encoded.has("snapshotSha256")).isFalse(); assertThat(encoded.has("publishedByEmployeeId")).isFalse();
        for (boolean enabled : List.of(true,false)) {
            var legacy = new StoredPolicy(POLICY,"FIRST-TRIAL",1,60,1,enabled,"{}",CONTENT,EMPLOYEE,Instant.EPOCH,1);
            stateIntegrity(legacy);
            assertThat(state(legacy,POLICY).enabled()).isEqualTo(enabled);
            fails(() -> integrity(legacy),Code.SERVICE_UNAVAILABLE);
            fails(() -> audit(legacy),Code.SERVICE_UNAVAILABLE);
        }
    }
    @Test void auditSnapshotsAreExactRedactedElevenKeyObjects() { var encoded = JSON.readTree(audit(published())); assertThat(encoded.size()).isEqualTo(11); assertThat(encoded.path("publishedAt").asString()).isEqualTo("2026-12-04T00:00:00.123456Z"); assertThat(encoded.path("publishedByEmployeeId").asString()).isEqualTo(EMPLOYEE.toString()); assertThat(encoded.path("status").asString()).isEqualTo("PUBLISHED_ENABLED"); assertThat(audit(published())).doesNotContain("promptVersion", "contentSha256", "snapshot\""); assertThat(JSON.readTree(audit(row(GOLDEN,HASH))).path("publishedByEmployeeId").isNull()).isTrue(); }
    @Test void outboxPayloadIsExactEightKeyProjectionWithIndependentHash() throws Exception { String payload = payload(published()); var encoded = JSON.readTree(payload); assertThat(encoded.size()).isEqualTo(8); assertThat(encoded.path("trialPolicyVersionId").asString()).isEqualTo(POLICY.toString()); assertThat(encoded.path("snapshotSha256").asString()).isEqualTo(HASH); assertThat(payload).doesNotContain("publisher", "promptVersion", "contentSha256", "revision"); assertThat(hash(payload)).isEqualTo(HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(payload.getBytes(StandardCharsets.UTF_8)))); }
}
