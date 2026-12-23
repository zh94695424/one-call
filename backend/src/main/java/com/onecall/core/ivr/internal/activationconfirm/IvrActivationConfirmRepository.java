package com.onecall.core.ivr.internal.activationconfirm;

import com.onecall.core.ivr.internal.inboundresolve.IvrInboundDecisionCodec.Stored;
import com.onecall.core.ivr.internal.inboundresolve.IvrInboundResolveRepository.Witness;
import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

public interface IvrActivationConfirmRepository {
    record SessionState(UUID confirmedSubjectId, Instant confirmedAt, long revision, String guidanceStatus) {
        @Override public String toString() { return "SessionState[redacted]"; }
    }
    record Frozen(Stored stored, String sourceEventId) {
        @Override public String toString() { return "Frozen[redacted]"; }
    }
    record Receipt(UUID id, long revision, String outcome, String resultType, UUID resultId, String snapshot, String sha256) {
        @Override public String toString() { return "Receipt[redacted]"; }
    }
    boolean hasOpenCurrentBindingRisk(UUID bindingId, Witness witness);
    SessionState sessionState(UUID sessionId);
    Optional<Frozen> decision(String callId);
    Receipt begin(String eventId, String fingerprint);
    void complete(Receipt receipt, Stored stored);
    void confirm(UUID sessionId, UUID subjectId, long revision);
    void guide(UUID sessionId, long revision);
    void freeze(Stored stored, String eventId, UUID serviceId, UUID traceId);
}
