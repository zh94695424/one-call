package com.onecall.core.subject_number.ivrinbound;

import java.util.UUID;

public interface IvrSubjectIdentity {
    record Witness(String login, int pid, long transactionId) { @Override public String toString() { return "Witness[redacted]"; } }
    record ObservedNumber(String numberType, String ciphertext, String hmac, String masked) {
        @Override public String toString() { return "ObservedNumber[redacted]"; }
    }
    enum Status { ACTIVE, ABSENT, IVR_NUMBER_BINDING_DISABLED, CONFLICT }
    record Identity(Status status, UUID subjectId, UUID bindingId, UUID ownerAccountId, UUID ownerOrganizationId) { }
    Identity discover(String hmac, Witness witness);
    Identity findOrCreate(ObservedNumber number, Witness witness);
}
