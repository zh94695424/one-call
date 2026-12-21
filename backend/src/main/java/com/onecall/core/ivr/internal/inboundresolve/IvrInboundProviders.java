package com.onecall.core.ivr.internal.inboundresolve;

import jakarta.servlet.http.HttpServletRequest;
import java.util.UUID;
import com.onecall.core.entitlement_metering.ivrreservation.IvrCallUsageReservation.ApprovedInput;

public final class IvrInboundProviders {
    private IvrInboundProviders() { }
    public sealed interface Result<Value> permits Available, Denied, Unavailable { }
    public record Available<Value>(Value value) implements Result<Value> {
        @Override public String toString() { return "Available[redacted]"; }
    }
    public record Denied<Value>(IvrInboundResolveException.Code code) implements Result<Value> { }
    public record Unavailable<Value>() implements Result<Value> { }
    public enum CallerObservation { TRUSTED, VERIFIED_CALLERLESS }
    public record VerifiedFacts(CallerObservation observation, String canonicalCaller, String numberType,
            String canonicalAccessNumber, String nodeId, String entryMode, UUID serviceId,
            String callId, String protocolVersion, String promptVersion) {
        @Override public String toString() { return "VerifiedFacts[redacted]"; }
    }
    public interface TrustedIngressVerifier {
        Result<VerifiedFacts> verify(HttpServletRequest transport, byte[] completeBody);
    }
    public interface NumberIndex { Result<String> hmac(String canonicalNumber); }
    public record ApprovedConfiguration(String promptVersion, String policyCode, String policyVersion,
            String consentChannel, ApprovedInput authorization) {
        @Override public String toString() { return "ApprovedConfiguration[redacted]"; }
    }
    public interface ApprovedInputs { Result<ApprovedConfiguration> current(); }
    public enum Purpose { IVR_DECISION }
    public enum DataClass { D08 }
    public record Envelope(String ciphertext, int keyVersion) {
        @Override public String toString() { return "Envelope[redacted]"; }
    }
    public interface DecisionCipher {
        Result<Envelope> seal(byte[] plaintext, Purpose purpose, DataClass dataClass);
        Result<byte[]> open(Envelope envelope, Purpose purpose, DataClass dataClass);
    }
    public static <Value> Value required(Result<Value> result) {
        if (result instanceof Available<Value> available && available.value() != null) return available.value();
        throw IvrInboundResolveException.unavailable();
    }
}
