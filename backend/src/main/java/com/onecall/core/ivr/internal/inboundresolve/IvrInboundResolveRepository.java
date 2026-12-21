package com.onecall.core.ivr.internal.inboundresolve;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import com.onecall.core.ivr.internal.inboundresolve.IvrInboundDecisionCodec.Stored;

public interface IvrInboundResolveRepository {
    record Witness(String login, int pid, long transactionId) { @Override public String toString() { return "Witness[redacted]"; } }
    record Session(UUID id, String callId, UUID subjectId, boolean trusted, String callerHmac,
            String accessMask, String nodeId, String protocolVersion, String promptVersion, String status, boolean callerlessShape) { @Override public String toString() { return "Session[redacted]"; } }
    record Call(UUID id, String callId, UUID sessionId, UUID subjectId, String callerHmac, String accessMask,
            String nodeId, String protocolVersion, String status, UUID taskId, Instant startedAt, long revision, boolean callerlessShape) { @Override public String toString() { return "Call[redacted]"; } }
    record Candidate(UUID id, String taskId, UUID bindingId, UUID subjectId, UUID ownerAccountId,
            UUID ownerOrganizationId, UUID creatorId, String callerHmac, String calleeCiphertext, String calleeMasked,
            String businessType, String status, Instant expiresAt, String claimedCallId, long revision) {
        @Override public String toString() { return "Candidate[redacted]"; }
    }
    Witness begin(boolean readOnly);
    void restore(Witness witness);
    void lock(String namespace);
    Instant time();
    Optional<Stored> decision(String callId);
    Optional<Session> session(String callId, boolean lock);
    Optional<Call> call(String callId, boolean lock);
    Session createSession(IvrInboundResolveService.Invocation invocation, UUID subject, String callerCiphertext, String callerHmac, String prompt);
    Call createCall(Session session, String callerCiphertext, String callerMask, boolean rejected, String reason);
    void reject(Session session, Call call, String reason);
    String activation(UUID subject);
    boolean consent(UUID subject, IvrInboundProviders.ApprovedConfiguration configuration);
    boolean competing(String callId, String callerHmac, UUID subject);
    List<Candidate> tasks(String callerHmac, boolean lock);
    String access(Candidate task, UUID subject, UUID binding);
    boolean expire(Candidate task);
    boolean claim(Candidate task, Call call);
    boolean link(Candidate task, Call call);
    void freeze(Stored stored);
    void appendClaim(Candidate task, String callId, UUID reservationId);
    void audit(Stored decision, UUID serviceId, UUID traceId);
}
