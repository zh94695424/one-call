package com.onecall.core.ivr.internal.directauthorization;

import com.onecall.core.ivr.internal.inboundresolve.IvrInboundDecisionCodec.Stored;
import com.onecall.core.ivr.internal.inboundresolve.IvrInboundResolveRepository.Witness;
import com.onecall.core.subject_number.ivrinbound.IvrSubjectIdentity.Identity;
import java.util.Optional;
import java.util.UUID;

public interface IvrDirectAuthorizationRepository {
    record Frozen(Stored stored, String sourceEventId) {
        @Override public String toString() { return "Frozen[redacted]"; }
    }
    Optional<Frozen> decision(String callId, Witness witness);
    boolean hasTask(String callerHmac, String callId, Witness witness);
    String ownerDenial(Identity subject, Witness witness);
    void freeze(Stored stored, String eventId, UUID serviceId, UUID traceId, Witness witness);
}
