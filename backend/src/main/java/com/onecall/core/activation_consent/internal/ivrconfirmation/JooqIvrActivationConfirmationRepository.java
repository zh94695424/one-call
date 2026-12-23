package com.onecall.core.activation_consent.internal.ivrconfirmation;

import com.onecall.core.activation_consent.ivrconfirmation.IvrActivationConfirmation.*;
import java.util.Objects;
import java.util.UUID;
import org.jooq.DSLContext;
import static com.onecall.core.activation_consent.internal.command.ActivationSemantics.*;

public final class JooqIvrActivationConfirmationRepository {
    private final DSLContext dsl;
    public JooqIvrActivationConfirmationRepository(DSLContext dsl) { this.dsl = dsl; }
    public LockedActivation head(UUID subjectId, boolean lock) {
        var rows = lock
                ? dsl.fetch("SELECT id,subject_id,status,revision FROM activation_consent.service_activation WHERE subject_id=? FOR UPDATE", subjectId)
                : dsl.fetch("SELECT id,subject_id,status,revision FROM activation_consent.service_activation WHERE subject_id=?", subjectId);
        if (rows.size() > 1) throw unavailable();
        if (rows.isEmpty()) return new LockedActivation(subjectId, null, null, null);
        var row = rows.getFirst();
        String status = row.get("status", String.class);
        Integer revision = row.get("revision", Integer.class);
        if (!subjectId.equals(row.get("subject_id", UUID.class)) || revision == null || revision < 1
                || !java.util.Set.of("INACTIVE", "ACTIVE", "SUSPENDED").contains(status)) throw unavailable();
        return new LockedActivation(subjectId, row.get("id", UUID.class), status, revision);
    }
    public ConfirmationResult accept(Confirmation command, LockedActivation held, UUID policyId) {
        if (!held.equals(head(command.subjectId(), false))) throw unavailable();
        if ("SUSPENDED".equals(held.status())) return new ConfirmationResult(Outcome.CONFIRMATION_NOT_ALLOWED, null, null, held.status(), held.revision(), null);
        if (!dsl.fetch("SELECT id,request_fingerprint FROM activation_consent.consent_record WHERE event_domain='IVR_CONFIRM' AND event_id=?", command.eventId()).isEmpty()
                || !dsl.fetch("SELECT id,request_fingerprint FROM activation_consent.service_activation_transition WHERE source_action_domain='IVR_CONFIRM' AND source_action_event_id=?", command.eventId()).isEmpty()) throw unavailable();
        UUID anchor = null;
        if ("ACTIVE".equals(held.status())) {
            var rows = dsl.fetch("SELECT id,activation_id,subject_id,to_status,to_revision FROM activation_consent.service_activation_transition WHERE activation_id=? AND to_revision=?", held.activationId(), held.revision());
            if (rows.size() != 1) throw unavailable();
            var row = rows.getFirst();
            if (!Objects.equals(held.activationId(), row.get("activation_id", UUID.class))
                    || !command.subjectId().equals(row.get("subject_id", UUID.class)) || !"ACTIVE".equals(row.get("to_status", String.class))
                    || !held.revision().equals(row.get("to_revision", Integer.class))) throw unavailable();
            anchor = row.get("id", UUID.class);
            if (anchor == null) throw unavailable();
        }
        var at = dsl.fetchSingle("SELECT clock_timestamp() AS occurred_at").get("occurred_at", java.time.OffsetDateTime.class);
        UUID consentId = UUID.randomUUID();
        String snapshot = IvrActivationConfirmationSemantics.snapshot(command);
        String fingerprint = IvrActivationConfirmationSemantics.consentFingerprint(command);
        if (dsl.execute("INSERT INTO activation_consent.consent_record (id,subject_id,purpose,channel,event_domain,policy_code,policy_version,prompt_version,action,source_type,source_ref,ivr_session_id,account_id,employee_id,snapshot,snapshot_sha256,event_id,request_fingerprint,accepted_at) VALUES (?,?,'SERVICE_ACTIVATION','IVR','IVR_CONFIRM',?,?,?,'ACCEPT','IVR_SESSION',?,?,NULL,NULL,?::jsonb,?,?,?,?::timestamptz)",
                consentId, command.subjectId(), command.policyCode(), command.policyVersion(), command.promptVersion(), IvrActivationConfirmationSemantics.sourceRef(command), command.sessionId(), snapshot, sha(snapshot), command.eventId(), fingerprint, at) != 1) throw unavailable();
        UUID activationId = held.activationId();
        Integer revision = held.revision();
        if (activationId == null) {
            activationId = UUID.randomUUID(); revision = 1;
            if (dsl.execute("INSERT INTO activation_consent.service_activation (id,subject_id,status,revision,created_at,updated_at) VALUES (?,?,'INACTIVE',1,?::timestamptz,?::timestamptz)", activationId, command.subjectId(), at, at) != 1) throw unavailable();
        }
        if (anchor == null) {
            if (dsl.execute("UPDATE activation_consent.service_activation SET status='ACTIVE',revision=revision+1,updated_at=?::timestamptz WHERE id=? AND subject_id=? AND status='INACTIVE' AND revision=?", at, activationId, command.subjectId(), revision) != 1) throw unavailable();
            anchor = UUID.randomUUID();
            int destination = revision + 1;
            String statusEvent = statusEvent(activationId, destination);
            String transitionFingerprint = IvrActivationConfirmationSemantics.transitionFingerprint(command, activationId, destination);
            if (dsl.execute("INSERT INTO activation_consent.service_activation_transition (id,activation_id,subject_id,from_status,to_status,from_revision,to_revision,source_channel,source_action_domain,source_action_event_id,status_event_domain,status_event_id,request_fingerprint,actor_account_id,actor_employee_id,reason_code,consent_record_id,occurred_at) VALUES (?,?,?,'INACTIVE','ACTIVE',?,?,'IVR','IVR_CONFIRM',?,'ACTIVATION_STATUS',?,?,NULL,NULL,'IVR_ACTIVATION_CONFIRMED',?,?::timestamptz)", anchor, activationId, command.subjectId(), revision, destination, command.eventId(), statusEvent, transitionFingerprint, consentId, at) != 1) throw unavailable();
            String payload = canonical(fields("activationId", activationId, "transitionId", anchor, "subjectId", command.subjectId(),
                    "fromStatus", "INACTIVE", "toStatus", "ACTIVE", "fromRevision", revision, "toRevision", destination,
                    "sourceChannel", "IVR", "sourceActionDomain", "IVR_CONFIRM", "sourceActionEventId", command.eventId(),
                    "statusEventDomain", "ACTIVATION_STATUS", "statusEventId", statusEvent, "occurredAt", at.toInstant().toString()));
            dsl.fetchSingle("SELECT platform.outbox_append('ACTIVATION_STATUS',?,'SERVICE_ACTIVATION',?,'ACTIVATION_TRANSITION_APPLIED',?::jsonb,NULL,?)", "activation_transition:" + anchor, activationId, payload, sha(payload));
            revision = destination;
        }
        return new ConfirmationResult(Outcome.ACCEPTED, consentId, anchor, "ACTIVE", revision, policyId);
    }
    private static IllegalStateException unavailable() { return new IllegalStateException("IVR activation unavailable"); }
}
