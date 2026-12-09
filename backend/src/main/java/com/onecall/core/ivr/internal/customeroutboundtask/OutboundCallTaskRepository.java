package com.onecall.core.ivr.internal.customeroutboundtask;

import com.onecall.core.ivr.customeroutboundtask.CustomerOutboundCallTaskService.*;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface OutboundCallTaskRepository {
    record Witness(String login, int pid, long transactionId) { }
    record Binding(UUID id, UUID subjectId, String hmac, String status, boolean verified) {
        @Override public String toString() { return "Binding[redacted]"; }
    }
    record Subject(UUID id, UUID ownerAccountId, UUID ownerOrganizationId) { }
    record Task(UUID id, String taskId, UUID bindingId, UUID subjectId, UUID ownerAccountId,
            UUID ownerOrganizationId, UUID creator, String hmac, String mask, String businessType,
            String status, String reason, int ttl, Instant expiresAt, String key, String fingerprint,
            Instant createdAt) {
        @Override public String toString() { return "Task[redacted]"; }
    }
    Witness begin(boolean readOnly);
    Optional<Binding> discoverBinding(UUID bindingId);
    Optional<Task> discoverTask(String taskId, Caller caller);
    void lockCaller(String hmac);
    void lockNumber(String hmac);
    void lockSubject(UUID subjectId);
    Optional<Subject> readSubject(UUID subjectId);
    Optional<Binding> readBinding(UUID bindingId);
    void authorizeWorkspace(Caller caller);
    Optional<Task> findCreateIdentity(Caller caller, String key);
    List<Task> findLive(String hmac, UUID subjectId);
    boolean findCompetingCall(String hmac, UUID subjectId);
    Instant databaseTime();
    Task insertPending(CreateCommand command, Caller caller, Binding binding, String fingerprint, String envelope, String mask);
    void appendCreated(Task task);
    void restore(Witness witness);
}
