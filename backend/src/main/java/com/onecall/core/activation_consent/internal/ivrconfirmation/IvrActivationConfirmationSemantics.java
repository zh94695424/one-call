package com.onecall.core.activation_consent.internal.ivrconfirmation;

import com.onecall.core.activation_consent.internal.command.ActivationSemantics;
import com.onecall.core.activation_consent.ivrconfirmation.IvrActivationConfirmation.Confirmation;
import java.util.UUID;
import static com.onecall.core.activation_consent.internal.command.ActivationSemantics.*;

public final class IvrActivationConfirmationSemantics {
    private IvrActivationConfirmationSemantics() { }
    public static String sourceRef(Confirmation command) { return "ivr-session:" + command.sessionId(); }
    public static String consentFingerprint(Confirmation command) {
        return sha(canonical(fields("accountId", null, "action", "ACCEPT", "channel", "IVR", "eventDomain", "IVR_CONFIRM",
                "policyCode", command.policyCode(), "policyVersion", command.policyVersion(), "promptVersion", command.promptVersion(),
                "purpose", "SERVICE_ACTIVATION", "sourceRef", sourceRef(command), "sourceType", "IVR_SESSION", "subjectId", command.subjectId())));
    }
    public static String snapshot(Confirmation command) {
        return canonical(fields("schemaVersion", 1, "policyCode", command.policyCode(), "policyVersion", command.policyVersion(),
                "promptVersion", command.promptVersion(), "contentSha256", command.contentSha256(), "decision", "ACCEPT",
                "confirmationKey", "1", "confirmationContent", command.contentSha256()));
    }
    public static String transitionFingerprint(Confirmation command, UUID activationId, int revision) {
        return sha(canonical(fields("accountId", null, "actorEmployeeId", null, "channel", "IVR",
                "consentRequestFingerprint", consentFingerprint(command), "reasonCode", "IVR_ACTIVATION_CONFIRMED",
                "sourceActionDomain", "IVR_CONFIRM", "sourceActionEventId", command.eventId(), "statusEventDomain", "ACTIVATION_STATUS",
                "statusEventId", ActivationSemantics.statusEvent(activationId, revision), "subjectId", command.subjectId(), "toStatus", "ACTIVE")));
    }
}
