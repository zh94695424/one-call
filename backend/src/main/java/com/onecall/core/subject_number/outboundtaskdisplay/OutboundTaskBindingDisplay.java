package com.onecall.core.subject_number.outboundtaskdisplay;

import java.util.Optional;
import java.util.UUID;

public interface OutboundTaskBindingDisplay {
    Optional<Display> read(UUID bindingId, UUID subjectId, UUID ownerAccountId, UUID ownerOrganizationId, Witness witness);
    record Witness(String login, int pid, long transactionId) { }
    record Display(UUID bindingId, UUID subjectId, String maskedCaller) { }
}
