package com.onecall.core.ivr.internal.inboundresolve;

import static org.assertj.core.api.Assertions.*;
import com.onecall.archtests.support.TrustedIvrTestProviders;
import com.onecall.core.ivr.internal.inboundresolve.IvrInboundResolveService.*;
import com.onecall.core.ivr.internal.inboundresolve.IvrInboundDecisionCodec.*;
import java.time.Instant;
import java.util.*;
import org.junit.jupiter.api.Test;

class IvrInboundDecisionCodecTests {
    private final TrustedIvrTestProviders providers = new TrustedIvrTestProviders();
    private final IvrInboundProviders.DecisionCipher cipher = providers.decisions();
    private final IvrInboundDecisionCodec codec = new IvrInboundDecisionCodec(cipher);
    private final Identity identity = new Identity(UUID.randomUUID(),null,null,null,"INBOUND","node","v1");
    private final Instant at = Instant.parse("2026-12-18T00:00:00.123456Z");
    private Decision rejection() { return new Decision(UUID.randomUUID(),"call",Action.REJECT,CallerState.UNREGISTERED,TaskMatch.NONE,"CALLER_UNTRUSTED",0,at,null,null,null,at,null); }
    private Decision dial() { return new Decision(UUID.randomUUID(),"call",Action.DIAL_TASK_CALLEE,CallerState.ACTIVE,TaskMatch.CLAIMED,"TASK_CLAIMED",100,at,UUID.randomUUID(),30,at.plusSeconds(20),at,new Task("task","EVIDENCE_CALL","123***45","12345645")); }
    @Test void sealsAndVerifiesExactCanonicalFrozenProjection() {
        var decision=rejection();var stored=codec.seal(decision,identity,"a".repeat(64));assertThat(codec.open(stored,identity)).isEqualTo(decision);
        assertThat(stored.snapshot()).contains("\"reservationId\":null","\"purpose\":\"INBOUND_RESOLVE\"").doesNotContain("accessNumberHmac","calleeNumber");
        assertThat(stored.ciphertext()).doesNotContain("CALLER_UNTRUSTED");
    }
    @Test void limitsFullCalleeToEncryptedDialTaskPayload() {
        var decision=dial();var stored=codec.seal(decision,identity,"a".repeat(64));
        assertThat(stored.snapshot()).doesNotContain("12345645","calleeNumber");assertThat(stored.ciphertext()).doesNotContain("12345645");
        assertThat(codec.open(stored,identity).task().calleeNumber()).isEqualTo("12345645");
        var invalid=new Decision(UUID.randomUUID(),"call",Action.REJECT,CallerState.ACTIVE,TaskMatch.REJECTED,"TASK_UNAVAILABLE",0,at,null,null,null,at,decision.task());
        assertThatThrownBy(()->codec.seal(invalid,identity,"a".repeat(64))).isInstanceOf(IvrInboundResolveException.class);
    }
    @Test void rejectsWrongPurposeEnvelopeKeyVersionAndCipherFailure() {
        var stored=codec.seal(rejection(),identity,"a".repeat(64));
        assertThatThrownBy(()->codec.open(change(stored,stored.snapshot(),stored.sha256(),0,stored.ciphertext()),identity)).isInstanceOf(IvrInboundResolveException.class);
        assertThatThrownBy(()->codec.open(change(stored,stored.snapshot(),stored.sha256(),1,"plaintext"),identity)).isInstanceOf(IvrInboundResolveException.class);
        assertThatThrownBy(()->new IvrInboundDecisionCodec(new TrustedIvrTestProviders().decisions()).open(stored,identity)).isInstanceOf(IvrInboundResolveException.class);
        var opened=IvrInboundProviders.required(cipher.open(new IvrInboundProviders.Envelope(stored.ciphertext(),1),IvrInboundProviders.Purpose.IVR_DECISION,IvrInboundProviders.DataClass.D08));
        try { assertThat(opened).isNotEmpty(); } finally {Arrays.fill(opened,(byte)0);}
    }
    @Test void rejectsSnapshotHashRowAndPayloadMismatch() {
        var stored=codec.seal(rejection(),identity,"a".repeat(64));
        assertThatThrownBy(()->codec.open(change(stored,"{}",stored.sha256(),1,stored.ciphertext()),identity)).isInstanceOf(IvrInboundResolveException.class);
        assertThatThrownBy(()->codec.open(change(stored,stored.snapshot(),"b".repeat(64),1,stored.ciphertext()),identity)).isInstanceOf(IvrInboundResolveException.class);
        assertThatThrownBy(()->codec.open(stored,new Identity(UUID.randomUUID(),null,null,null,"INBOUND","node","v1"))).isInstanceOf(IvrInboundResolveException.class);
        byte[] plaintext=IvrInboundProviders.required(cipher.open(new IvrInboundProviders.Envelope(stored.ciphertext(),1),IvrInboundProviders.Purpose.IVR_DECISION,IvrInboundProviders.DataClass.D08));
        try {
            String document=new String(plaintext,java.nio.charset.StandardCharsets.UTF_8);
            for(String altered:List.of(document+" {}",document.replace("\"purpose\":\"INBOUND_RESOLVE\"","\"purpose\":\"DIRECT_DTMF\""),
                    document.replace("\"availableRecordingSeconds\":0","\"availableRecordingSeconds\":\"0\""),
                    document.replace("\"action\":\"REJECT\"","\"action\":\"GUIDE_PURCHASE\""),
                    document.replace("\"taskMatch\":\"NONE\"","\"taskMatch\":\"CLAIMED\""),
                    document.replace("\"reservationId\":null","\"reservationId\":\""+UUID.randomUUID()+"\""),
                    document.replace("\"decision\":{","\"decision\":{\"unknown\":true,"),
                    document.replace("\"callId\":\"call\"","\"callId\":\"call\",\"callId\":\"call\""),
                    " ".repeat(16385)+document)) {
                byte[] bytes=altered.getBytes(java.nio.charset.StandardCharsets.UTF_8);
                try {var envelope=IvrInboundProviders.required(cipher.seal(bytes,IvrInboundProviders.Purpose.IVR_DECISION,IvrInboundProviders.DataClass.D08));
                    assertThatThrownBy(()->codec.open(change(stored,stored.snapshot(),stored.sha256(),envelope.keyVersion(),envelope.ciphertext()),identity)).isInstanceOf(IvrInboundResolveException.class);
                } finally {Arrays.fill(bytes,(byte)0);}
            }
        } finally {Arrays.fill(plaintext,(byte)0);}

    }
    @Test void replaysStoredPayloadWithoutRenewalOrResealing() {
        var decision=dial();var stored=codec.seal(decision,identity,"a".repeat(64));
        for(int i=0;i<3;i++){var replay=new IvrInboundDecisionCodec(cipher).open(stored,identity);assertThat(replay).isEqualTo(decision);assertThat(replay.authorizationExpiresAt()).isEqualTo(at.plusSeconds(20));}
    }
    @Test void clearsTemporaryBytesAndRedactsSensitiveStrings() {
        List<byte[]> buffers=new ArrayList<>();
        var tracking=new IvrInboundProviders.DecisionCipher(){
            public IvrInboundProviders.Result<IvrInboundProviders.Envelope> seal(byte[] value,IvrInboundProviders.Purpose p,IvrInboundProviders.DataClass d){buffers.add(value);return cipher.seal(value,p,d);}
            public IvrInboundProviders.Result<byte[]> open(IvrInboundProviders.Envelope e,IvrInboundProviders.Purpose p,IvrInboundProviders.DataClass d){var result=cipher.open(e,p,d);if(result instanceof IvrInboundProviders.Available<byte[]> available)buffers.add(available.value());return result;}
        };
        var local=new IvrInboundDecisionCodec(tracking);var decision=dial();var stored=local.seal(decision,identity,"a".repeat(64));local.open(stored,identity);
        assertThat(buffers).hasSize(3);for(byte[] buffer:buffers)assertThat(buffer).containsOnly((byte)0);
        assertThat(decision.toString()+decision.task()+stored+identity).doesNotContain("12345645",stored.ciphertext());
    }
    private Stored change(Stored s,String snapshot,String hash,int version,String ciphertext){return new Stored(s.id(),s.callId(),s.sessionId(),s.fingerprint(),s.action(),s.reason(),snapshot,ciphertext,hash,version,s.reservationId(),s.decidedAt());}
}
