package com.onecall.archtests.support;

import com.onecall.core.ivr.internal.inboundresolve.IvrInboundProviders;
import com.onecall.core.ivr.internal.customeroutboundtask.OutboundTaskPhoneCipher;
import com.onecall.core.ivr.internal.customeroutboundtask.OutboundTaskProviderResult;
import java.nio.charset.StandardCharsets;
import java.security.SecureRandom;
import java.util.*;
import javax.crypto.Cipher;
import javax.crypto.KeyGenerator;
import javax.crypto.Mac;
import javax.crypto.SecretKey;
import javax.crypto.spec.GCMParameterSpec;

/** Disposable cryptographic adapters for tests; never a production enrollment. */
public final class TrustedIvrTestProviders {
    private final SecretKey key;
    private final SecretKey indexKey;
    private final SecureRandom random = new SecureRandom();
    public TrustedIvrTestProviders() {
        try { var keys = KeyGenerator.getInstance("AES"); keys.init(256); key = keys.generateKey();
            indexKey = KeyGenerator.getInstance("HmacSHA256").generateKey(); }
        catch (Exception failure) { throw new IllegalStateException(failure); }
    }
    private byte[] crypt(int mode, byte[] value, String purpose) throws Exception {
        var cipher = Cipher.getInstance("AES/GCM/NoPadding");
        byte[] nonce = new byte[12];
        if (mode == Cipher.ENCRYPT_MODE) random.nextBytes(nonce); else System.arraycopy(value, 0, nonce, 0, nonce.length);
        cipher.init(mode, key, new GCMParameterSpec(128, nonce)); cipher.updateAAD(purpose.getBytes(StandardCharsets.UTF_8));
        if (mode == Cipher.DECRYPT_MODE) return cipher.doFinal(value, 12, value.length - 12);
        byte[] encrypted = cipher.doFinal(value); byte[] result = Arrays.copyOf(nonce, nonce.length + encrypted.length);
        System.arraycopy(encrypted, 0, result, 12, encrypted.length); return result;
    }
    private String seal(byte[] plain, String purpose) throws Exception { return "v1.fixture." + Base64.getUrlEncoder().withoutPadding().encodeToString(crypt(Cipher.ENCRYPT_MODE, plain, purpose)); }
    private byte[] open(String envelope, String purpose) throws Exception { return crypt(Cipher.DECRYPT_MODE, Base64.getUrlDecoder().decode(envelope.substring("v1.fixture.".length())), purpose); }
    public IvrInboundProviders.NumberIndex numbers() { return number -> {
        try { var mac = Mac.getInstance("HmacSHA256"); mac.init(indexKey); return new IvrInboundProviders.Available<>(HexFormat.of().formatHex(mac.doFinal(("canonical-number:" + number).getBytes(StandardCharsets.UTF_8)))); }
        catch (Exception failure) { return new IvrInboundProviders.Unavailable<>(); }
    }; }
    public IvrInboundProviders.DecisionCipher decisions() { return new IvrInboundProviders.DecisionCipher() {
        public IvrInboundProviders.Result<IvrInboundProviders.Envelope> seal(byte[] bytes, IvrInboundProviders.Purpose purpose, IvrInboundProviders.DataClass dataClass) {
            try { return new IvrInboundProviders.Available<>(new IvrInboundProviders.Envelope(TrustedIvrTestProviders.this.seal(bytes, purpose + ":" + dataClass), 1)); }
            catch (Exception failure) { return new IvrInboundProviders.Unavailable<>(); }
        }
        public IvrInboundProviders.Result<byte[]> open(IvrInboundProviders.Envelope envelope, IvrInboundProviders.Purpose purpose, IvrInboundProviders.DataClass dataClass) {
            try { if (envelope.keyVersion() != 1) return new IvrInboundProviders.Unavailable<>(); return new IvrInboundProviders.Available<>(TrustedIvrTestProviders.this.open(envelope.ciphertext(), purpose + ":" + dataClass)); }
            catch (Exception failure) { return new IvrInboundProviders.Unavailable<>(); }
        }
    }; }
    public OutboundTaskPhoneCipher phones() { return new OutboundTaskPhoneCipher() {
        public OutboundTaskProviderResult<SealedPhone> seal(byte[] bytes, Purpose purpose, DataClass dataClass) {
            try { return new OutboundTaskProviderResult.Available<>(new SealedPhone(TrustedIvrTestProviders.this.seal(bytes, purpose + ":" + dataClass))); }
            catch (Exception failure) { return new OutboundTaskProviderResult.Unavailable<>(); }
        }
        public OutboundTaskProviderResult<byte[]> open(SealedPhone envelope, Purpose purpose, DataClass dataClass) {
            try { return new OutboundTaskProviderResult.Available<>(TrustedIvrTestProviders.this.open(envelope.envelope(), purpose + ":" + dataClass)); }
            catch (Exception failure) { return new OutboundTaskProviderResult.Unavailable<>(); }
        }
    }; }
}
