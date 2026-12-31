package com.onecall.core.ivr.internal.callevent;

import com.onecall.core.ivr.internal.inboundresolve.IvrInboundProviders;
import jakarta.servlet.http.HttpServletRequest;
import java.time.Instant;
import java.util.UUID;

public final class IvrCallEventProviders {
    private IvrCallEventProviders() { }
    public interface TrustedEventVerifier {
        IvrInboundProviders.Result<VerifiedEvent> verify(HttpServletRequest request, byte[] completeBody);
    }
    public sealed interface ExecutionAttestation permits EnvelopeAuthenticated, NoLineRequestProven { }
    public record EnvelopeAuthenticated() implements ExecutionAttestation { }
    public record NoLineRequestProven(UUID serviceId, String callId, UUID sessionId, String nodeId,
            String protocolVersion, String eventId, String eventType, String bodySha256) implements ExecutionAttestation {
        @Override public String toString() { return "NoLineRequestProven[redacted]"; }
    }
    public record VerifiedEvent(UUID serviceId, String callId, UUID sessionId, String nodeId,
            String protocolVersion, ExecutionAttestation attestation) {
        @Override public String toString() { return "VerifiedEvent[redacted]"; }
    }
    public record AuthenticatedContext(String domain, String classification, String callId, String eventId,
            String eventType, Instant occurredAt, String payloadSha256) {
        @Override public String toString() { return "AuthenticatedContext[redacted]"; }
    }
    public interface EventPayloadCipher {
        IvrInboundProviders.Result<String> seal(byte[] originalBody, AuthenticatedContext context);
    }
}
