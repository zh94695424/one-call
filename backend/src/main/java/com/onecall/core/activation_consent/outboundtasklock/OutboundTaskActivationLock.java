package com.onecall.core.activation_consent.outboundtasklock;

import java.util.Optional;
import java.util.UUID;

public interface OutboundTaskActivationLock {
    Optional<Activation> lock(UUID subjectId, Witness witness);
    record Witness(String login, int pid, long transactionId) { }
    record Activation(UUID subjectId, UUID activationId, String status, long revision) { }
}
