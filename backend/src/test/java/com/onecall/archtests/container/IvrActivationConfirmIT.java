package com.onecall.archtests.container;

import com.onecall.core.activation_consent.ivrconfirmation.IvrActivationConfirmation;
import com.onecall.core.entitlement_metering.ivractivationtrial.IvrActivationTrial;
import com.onecall.core.ivr.internal.inboundresolve.JooqIvrInboundResolveRepository;
import org.junit.jupiter.api.Test;
import static org.assertj.core.api.Assertions.*;

class IvrActivationConfirmIT {
    @Test void activatesUnownedCallerAndIssuesFirstTrial() throws Exception {
        try (var fixture = new IvrActivationConfirmFixture()) {
            fixture.start(false); var request = fixture.original("unowned");
            String before = fixture.snapshot();
            assertThat(fixture.http(request, false).statusCode()).isEqualTo(401);
            assertThat(fixture.snapshot()).isEqualTo(before);
            var response = fixture.http(request, true);
            assertThat(response.statusCode()).as(response.body() + ":" + fixture.failure.get()).isEqualTo(200);
            assertThat(fixture.mapper.readTree(response.body()).get("purpose").asString()).isEqualTo("ACTIVATION_NEXT_ACTION");
            fixture.assertAccepted();
            assertThat(fixture.inbound.scalar("SELECT count(*) FROM subject_number.business_subject WHERE owner_account_id IS NOT NULL OR owner_organization_id IS NOT NULL")).isEqualTo("0");
        }
    }
    @Test void confirmsOwnedInactiveSubjectWithoutOwnershipChange() throws Exception {
        try (var fixture = new IvrActivationConfirmFixture()) {
            fixture.start(true); fixture.inbound.activate("INACTIVE", false); var request = fixture.original("owned");
            String ownership = fixture.inbound.scalar("SELECT owner_account_id||':'||revision FROM subject_number.business_subject");
            var response = fixture.http(request, true); assertThat(response.statusCode()).isEqualTo(200); fixture.assertAccepted();
            assertThat(fixture.inbound.scalar("SELECT owner_account_id||':'||revision FROM subject_number.business_subject")).isEqualTo(ownership);
        }
    }
    @Test void retainsActiveTransitionAndAlreadyGrantedTrial() throws Exception {
        try (var fixture = new IvrActivationConfirmFixture()) {
            fixture.start(true); var request = fixture.original("active"); fixture.service().confirmIvrActivation(request); fixture.assertAccepted();
            String before = fixture.snapshot(); assertThat(fixture.service().confirmIvrActivation(request)).isEqualTo(fixture.service().confirmIvrActivation(request));
            assertThat(fixture.snapshot()).isEqualTo(before);
        }
        try (var fixture = new IvrActivationConfirmFixture()) {
            fixture.start(true); var previous = fixture.original("previous-active-call");
            try (var connection = fixture.inbound.database.admin()) {
                CustomerBusinessNumbersFixture.execute(connection, "UPDATE ivr.call_record SET status='ENDED',ended_at=clock_timestamp(),revision=revision+1 WHERE call_id=?", previous.callId());
            }
            var request = fixture.original("active");
            var originalTrial = fixture.write().execute(status -> {
                var repository = new JooqIvrInboundResolveRepository(fixture.source(), fixture.dsl(), fixture.inbound.login);
                var witness = repository.begin(false);
                try {
                    var owner = fixture.inbound.context.getBean(IvrActivationConfirmation.class);
                    var ownerWitness = new IvrActivationConfirmation.Witness(witness.login(), witness.pid(), witness.transactionId());
                    var held = owner.lockServiceActivation(fixture.inbound.subject, ownerWitness);
                    var accepted = owner.recordActivationConfirmation(new IvrActivationConfirmation.Confirmation(
                            "preexisting-active-event", previous.callId(), previous.confirmation().sessionId(), fixture.inbound.subject, fixture.inbound.subject,
                            "prompt", "policy", "1", "prompt", fixture.digest, "ACCEPT", "1", fixture.digest), held, ownerWitness);
                    assertThat(accepted.outcome()).isEqualTo(IvrActivationConfirmation.Outcome.ACCEPTED);
                    assertThat(accepted.activationStatus()).isEqualTo("ACTIVE"); assertThat(accepted.activationRevision()).isEqualTo(2);
                    assertThat(accepted.confirmationAnchorId()).isNotNull();
                    return fixture.inbound.context.getBean(IvrActivationTrial.class).issueFirstTrial(
                            new IvrActivationTrial.TrialCommand(fixture.inbound.subject, fixture.policy, "preexisting-active-event", "a".repeat(64)),
                            new IvrActivationTrial.Witness(witness.login(), witness.pid(), witness.transactionId()));
                } finally { repository.restore(witness); }
            });
            assertThat(originalTrial.outcome()).isEqualTo("GRANTED");
            String retainedSql = "SELECT jsonb_build_object('heads',(SELECT jsonb_agg(to_jsonb(row) ORDER BY id) FROM activation_consent.service_activation row),"
                    + "'transitions',(SELECT jsonb_agg(to_jsonb(row) ORDER BY id) FROM activation_consent.service_activation_transition row),"
                    + "'trial',(SELECT jsonb_agg(to_jsonb(row) ORDER BY id) FROM entitlement_metering.trial_grant row),"
                    + "'grants',(SELECT jsonb_agg(to_jsonb(row) ORDER BY id) FROM entitlement_metering.entitlement_grant row),"
                    + "'balances',(SELECT jsonb_agg(to_jsonb(row) ORDER BY id) FROM entitlement_metering.entitlement_balance row),"
                    + "'consents',(SELECT jsonb_agg(to_jsonb(row) ORDER BY id) FROM activation_consent.consent_record row WHERE event_id='preexisting-active-event'),"
                    + "'outbox',(SELECT jsonb_agg(to_jsonb(row) ORDER BY id) FROM platform.outbox_event row WHERE event_type<>'IVR_CONFIRMATION_DECIDED'),"
                    + "'audit',(SELECT jsonb_agg(to_jsonb(row) ORDER BY id) FROM audit.audit_fact row WHERE action_code<>'IVR_ACTIVATION_CONFIRM'))::text";
            String retained = fixture.inbound.scalar(retainedSql);
            String counts = fixture.inbound.scalar("SELECT (SELECT count(*) FROM platform.outbox_event)||':'||(SELECT count(*) FROM audit.audit_fact)");
            var observed = new java.util.ArrayList<String>();
            fixture.dsl().configuration().set(new org.jooq.impl.DefaultExecuteListener() {
                @Override public void fetchEnd(org.jooq.ExecuteContext context) {
                    if (context.sql().contains("SELECT trial_grant_id,entitlement_grant_id,entitlement_balance_id,outcome,first_granted_at FROM entitlement_metering.issue_first_trial")) {
                        assertThat(context.result()).hasSize(1);
                        var row = context.result().getFirst(); observed.add(row.get("outcome", String.class));
                        assertThat(row.get("trial_grant_id", java.util.UUID.class)).isEqualTo(originalTrial.trialGrantId());
                        assertThat(row.get("entitlement_grant_id", java.util.UUID.class)).isEqualTo(originalTrial.entitlementGrantId());
                        assertThat(row.get("entitlement_balance_id", java.util.UUID.class)).isEqualTo(originalTrial.entitlementBalanceId());
                        assertThat(row.get("first_granted_at", java.time.OffsetDateTime.class).toInstant()).isEqualTo(originalTrial.firstGrantedAt());
                    }
                }
            });
            var result = fixture.service().confirmIvrActivation(request);
            assertThat(observed).containsExactly("ALREADY_GRANTED");
            assertThat(result.action()).isEqualTo(com.onecall.core.ivr.internal.inboundresolve.IvrInboundResolveService.Action.ENTER_CALLEE);
            assertThat(result.availableRecordingSeconds()).isEqualTo(100); assertThat(result.reservationId()).isNull();
            assertThat(fixture.inbound.scalar(retainedSql)).isEqualTo(retained);
            assertThat(fixture.inbound.scalar("SELECT status||':'||revision FROM activation_consent.service_activation")).isEqualTo("ACTIVE:2");
            assertThat(fixture.inbound.scalar("SELECT count(*) FROM activation_consent.consent_record")).isEqualTo("2");
            assertThat(fixture.inbound.scalar("SELECT count(*) FROM activation_consent.consent_record WHERE event_id='" + request.command().eventId()
                    + "' AND channel='IVR' AND event_domain='IVR_CONFIRM' AND ivr_session_id='" + request.confirmation().sessionId() + "' AND prompt_version='prompt' AND action='ACCEPT'")).isEqualTo("1");
            assertThat(fixture.inbound.scalar("SELECT count(*) FROM activation_consent.service_activation_transition")).isEqualTo("1");
            assertThat(fixture.inbound.scalar("SELECT count(*) FROM entitlement_metering.trial_grant")).isEqualTo("1");
            assertThat(fixture.inbound.scalar("SELECT count(*) FROM entitlement_metering.usage_reservation")).isEqualTo("0");
            String[] priorCounts = counts.split(":");
            assertThat(fixture.inbound.scalar("SELECT count(*) FROM platform.outbox_event")).isEqualTo(Long.toString(Long.parseLong(priorCounts[0]) + 1));
            assertThat(fixture.inbound.scalar("SELECT count(*) FROM audit.audit_fact")).isEqualTo(Long.toString(Long.parseLong(priorCounts[1]) + 1));
            assertThat(fixture.inbound.scalar("SELECT count(*) FROM platform.outbox_event WHERE event_type='IVR_CONFIRMATION_DECIDED' AND aggregate_id='" + result.decisionId() + "'")).isEqualTo("1");
            assertThat(fixture.inbound.scalar("SELECT count(*) FROM audit.audit_fact WHERE action_code='IVR_ACTIVATION_CONFIRM' AND object_id='" + result.decisionId() + "'")).isEqualTo("1");
            String before = fixture.snapshot(); assertThat(fixture.service().confirmIvrActivation(request)).isEqualTo(fixture.service().confirmIvrActivation(request));
            assertThat(fixture.snapshot()).isEqualTo(before);
        }
        for (String corruption : java.util.List.of("later", "missing", "inconsistent")) try (var fixture = new IvrActivationConfirmFixture()) {
            fixture.start(true); var request = fixture.original("anchor-integrity");
            if (corruption.equals("missing")) fixture.inbound.activate("ACTIVE", false);
            else {
                fixture.service().confirmIvrActivation(request);
                try (var connection = fixture.inbound.database.admin()) {
                    if (corruption.equals("later")) CustomerBusinessNumbersFixture.execute(connection,
                            "INSERT INTO activation_consent.service_activation_transition (id,activation_id,subject_id,from_status,to_status,from_revision,to_revision,source_channel,source_action_domain,source_action_event_id,status_event_domain,status_event_id,request_fingerprint,reason_code,consent_record_id) SELECT ?,activation_id,subject_id,'ACTIVE','SUSPENDED',to_revision,to_revision+1,'IVR','IVR_CONFIRM','later-ledger','ACTIVATION_STATUS','later-ledger',request_fingerprint,'INTEGRITY_PROBE',consent_record_id FROM activation_consent.service_activation_transition", java.util.UUID.randomUUID());
                    else CustomerBusinessNumbersFixture.execute(connection, "UPDATE activation_consent.service_activation SET revision=revision+1,updated_at=clock_timestamp()");
                }
            }
            String before = fixture.snapshot();
            var result = assertThatThrownBy(() -> fixture.write().execute(status -> {
                var repository = new com.onecall.core.ivr.internal.inboundresolve.JooqIvrInboundResolveRepository(fixture.source(), fixture.dsl(), fixture.inbound.login);
                var witness = repository.begin(false);
                try {
                    var owner = fixture.inbound.context.getBean(com.onecall.core.activation_consent.ivrconfirmation.IvrActivationConfirmation.class);
                    var ownerWitness = new com.onecall.core.activation_consent.ivrconfirmation.IvrActivationConfirmation.Witness(witness.login(), witness.pid(), witness.transactionId());
                    var held = owner.lockServiceActivation(fixture.inbound.subject, ownerWitness);
                    return owner.recordActivationConfirmation(new com.onecall.core.activation_consent.ivrconfirmation.IvrActivationConfirmation.Confirmation(
                            "anchor-negative", request.callId(), request.confirmation().sessionId(), fixture.inbound.subject, fixture.inbound.subject, "prompt", "policy", "1", "prompt", fixture.digest, "ACCEPT", "1", fixture.digest), held, ownerWitness);
                } finally { repository.restore(witness); }
            }));
            result.isInstanceOf(IllegalStateException.class).hasMessage("IVR activation unavailable");
            assertThat(fixture.snapshot()).as(corruption).isEqualTo(before);
        }
    }
    @Test void claimsTaskLinksCallAndReservesAtomically() throws Exception {
        try (var fixture = new IvrActivationConfirmFixture()) {
            fixture.start(true); fixture.inbound.task(); var request = fixture.original("dial");
            var result = fixture.service().confirmIvrActivation(request); fixture.assertAccepted();
            assertThat(result.action()).isEqualTo(com.onecall.core.ivr.internal.inboundresolve.IvrInboundResolveService.Action.DIAL_TASK_CALLEE);
            assertThat(result.reservationId()).isNotNull(); assertThat(result.task().calleeNumber()).isEqualTo("12345645");
            assertThat(fixture.inbound.scalar("SELECT count(*) FROM ivr.outbound_call_task task JOIN ivr.call_record call ON call.task_id=task.id AND task.claimed_call_id=call.call_id JOIN entitlement_metering.usage_reservation reservation ON reservation.call_id=call.call_id WHERE task.status='CLAIMED' AND reservation.status='HELD'")).isEqualTo("1");
        }
    }
    @Test void entersCalleeOnlyWithPositiveNoTaskProof() throws Exception {
        try (var fixture = new IvrActivationConfirmFixture()) {
            fixture.start(false); var result = fixture.service().confirmIvrActivation(fixture.original("no-task")); fixture.assertAccepted();
            assertThat(result.action()).isEqualTo(com.onecall.core.ivr.internal.inboundresolve.IvrInboundResolveService.Action.ENTER_CALLEE);
            assertThat(result.availableRecordingSeconds()).isPositive(); assertThat(result.reservationId()).isNull();
            assertThat(fixture.inbound.scalar("SELECT count(*) FROM entitlement_metering.usage_reservation")).isEqualTo("0");
        }
    }
    @Test void guidesPurchaseWithoutAvailableEntitlement() throws Exception {
        try (var fixture = new IvrActivationConfirmFixture()) {
            fixture.start(false); var request = fixture.original("purchase");
            fixture.write().execute(status -> {
                var repository=new com.onecall.core.ivr.internal.inboundresolve.JooqIvrInboundResolveRepository(fixture.source(),fixture.dsl(),fixture.inbound.login);var witness=repository.begin(false);
                try {
                    fixture.inbound.context.getBean(com.onecall.core.entitlement_metering.ivractivationtrial.IvrActivationTrial.class).issueFirstTrial(
                            new com.onecall.core.entitlement_metering.ivractivationtrial.IvrActivationTrial.TrialCommand(fixture.inbound.subject,fixture.policy,"preissued-purchase","a".repeat(64)),
                            new com.onecall.core.entitlement_metering.ivractivationtrial.IvrActivationTrial.Witness(witness.login(),witness.pid(),witness.transactionId()));
                    return null;
                } finally { repository.restore(witness); }
            });
            try(var connection=fixture.inbound.database.admin()){CustomerBusinessNumbersFixture.execute(connection,"UPDATE entitlement_metering.entitlement_balance SET consumed_units=granted_units,status='EXHAUSTED',revision=revision+1,updated_at=clock_timestamp()");}
            var result = fixture.service().confirmIvrActivation(request); fixture.assertAccepted();
            assertThat(result.reservationId()).isNull();assertThat(result.availableRecordingSeconds()).isZero();
            assertThat(result.action()).isEqualTo(com.onecall.core.ivr.internal.inboundresolve.IvrInboundResolveService.Action.GUIDE_PURCHASE);
            assertThat(result.reasonCode()).isEqualTo("NO_AVAILABLE_ENTITLEMENT");
        }
    }
    @Test void freezesMissingStaleAndInvalidContentAsConsentRequired() throws Exception {
        for (String shape : java.util.List.of("missing", "unpublished", "stale", "invalid", "hash", "version", "prompt", "content", "type", "duplicate", "trailing", "nonobject")) try (var fixture = new IvrActivationConfirmFixture()) {
            fixture.start(false); var request = fixture.original("content-" + shape);
            var injected = new java.util.concurrent.atomic.AtomicInteger();
            if (shape.equals("prompt")) {
                String descriptor = com.onecall.core.ivr.internal.customeroutboundtask.OutboundCallTaskSemantics.canonical(java.util.Map.of(
                        "campaign_key", "FIRST-TRIAL", "version_no", 1, "granted_seconds", 100, "valid_days", 7,
                        "policyCode", "policy", "promptVersion", "new-current-prompt", "contentSha256", fixture.digest));
                try (var connection = fixture.inbound.database.admin()) {
                    CustomerBusinessNumbersFixture.execute(connection, "SET session_replication_role = replica");
                    CustomerBusinessNumbersFixture.execute(connection, "UPDATE entitlement_metering.trial_policy_version SET snapshot=?::jsonb,snapshot_sha256=?,revision=revision+1", descriptor,
                            com.onecall.core.ivr.internal.customeroutboundtask.OutboundCallTaskSemantics.sha256(descriptor));
                    CustomerBusinessNumbersFixture.execute(connection, "SET session_replication_role = origin");
                }
            }
            try (var connection = fixture.inbound.database.admin()) {
                if (shape.equals("missing")) CustomerBusinessNumbersFixture.execute(connection, "UPDATE entitlement_metering.trial_policy_version SET enabled=false,revision=revision+1");
                if (java.util.Set.of("unpublished", "hash", "version", "content", "type").contains(shape)) {
                    CustomerBusinessNumbersFixture.execute(connection, "SET session_replication_role = replica");
                    if (shape.equals("unpublished")) CustomerBusinessNumbersFixture.execute(connection,
                            "UPDATE entitlement_metering.trial_policy_version SET enabled=false,published_at=NULL,published_by_employee_id=NULL");
                    if (shape.equals("hash")) CustomerBusinessNumbersFixture.execute(connection,
                            "UPDATE entitlement_metering.trial_policy_version SET snapshot_sha256=repeat('c',64)");
                    String descriptor = com.onecall.core.ivr.internal.customeroutboundtask.OutboundCallTaskSemantics.canonical(
                            shape.equals("version")
                                    ? java.util.Map.of("campaign_key", "FIRST-TRIAL", "version_no", 1, "granted_seconds", 100, "valid_days", 7,
                                            "policyCode", "policy", "policyVersion", "2", "promptVersion", "prompt", "contentSha256", fixture.digest)
                                    : java.util.Map.of("campaign_key", "FIRST-TRIAL", "version_no", 1, "granted_seconds", 100, "valid_days", 7,
                                            "policyCode", shape.equals("type") ? 42 : "policy", "promptVersion", "prompt", "contentSha256", shape.equals("type") ? fixture.digest : "bad"));
                    if (!java.util.Set.of("hash", "unpublished").contains(shape)) CustomerBusinessNumbersFixture.execute(connection,
                            "UPDATE entitlement_metering.trial_policy_version SET snapshot=?::jsonb,snapshot_sha256=?", descriptor,
                            com.onecall.core.ivr.internal.customeroutboundtask.OutboundCallTaskSemantics.sha256(descriptor));
                    CustomerBusinessNumbersFixture.execute(connection, "SET session_replication_role = origin");
                }
            }
            if (java.util.Set.of("duplicate", "trailing", "nonobject").contains(shape)) {
                String descriptor = fixture.inbound.scalar("SELECT snapshot::text FROM entitlement_metering.trial_policy_version");
                String corrupt = shape.equals("duplicate") ? descriptor.replaceFirst("\\{", "{\"policyCode\":\"duplicate\",")
                        : shape.equals("trailing") ? descriptor + " {}" : "[]";
                fixture.dsl().configuration().set(new org.jooq.impl.DefaultExecuteListener() {
                    @Override public void fetchEnd(org.jooq.ExecuteContext context) {
                        if (context.sql().contains("snapshot::text,snapshot_sha256 FROM entitlement_metering.trial_policy_version")) {
                            context.result().getFirst().set(org.jooq.impl.DSL.field("snapshot", String.class), corrupt);
                            context.result().getFirst().set(org.jooq.impl.DSL.field("snapshot_sha256", String.class),
                                    com.onecall.core.ivr.internal.customeroutboundtask.OutboundCallTaskSemantics.sha256(corrupt));
                            injected.incrementAndGet();
                        }
                    }
                });
            }
            if (shape.equals("stale") || shape.equals("invalid")) {
                var command = request.command(); request = new com.onecall.core.ivr.internal.activationconfirm.IvrActivationConfirmService.Invocation(request.callId(),
                        new com.onecall.core.ivr.internal.activationconfirm.IvrActivationConfirmService.Command(command.eventId(), shape.equals("stale") ? "stale" : command.policyCode(), command.policyVersion(), command.promptVersion(), shape.equals("invalid") ? "c".repeat(64) : command.contentSha256(), command.decision()),
                        new com.onecall.core.ivr.internal.activationconfirm.IvrActivationConfirmProviders.VerifiedConfirmation(request.confirmation().line(), request.confirmation().sessionId(), request.confirmation().confirmedSubjectId(), "1", shape.equals("invalid") ? "c".repeat(64) : command.contentSha256()), request.traceId());
            }
            var response = fixture.http(request, true);
            assertThat(response.statusCode()).isEqualTo(200);
            var responseBody = fixture.mapper.readTree(response.body());
            assertThat(responseBody.get("action").asString()).isEqualTo("GUIDE_ACTIVATION");
            assertThat(responseBody.get("reasonCode").asString()).isEqualTo("CONSENT_REQUIRED");
            assertThat(fixture.inbound.scalar("SELECT count(*) FROM activation_consent.consent_record")).isEqualTo("0");
            assertThat(fixture.inbound.scalar("SELECT count(*) FROM activation_consent.service_activation")).isEqualTo("0");
            assertThat(fixture.inbound.scalar("SELECT count(*) FROM activation_consent.service_activation_transition")).isEqualTo("0");
            assertThat(fixture.inbound.scalar("SELECT count(*) FROM entitlement_metering.trial_grant")).isEqualTo("0");
            assertThat(fixture.inbound.scalar("SELECT count(*) FROM entitlement_metering.usage_reservation")).isEqualTo("0");
            assertThat(fixture.inbound.scalar("SELECT count(*) FROM entitlement_metering.entitlement_grant")).isEqualTo("0");
            assertThat(fixture.inbound.scalar("SELECT count(*) FROM entitlement_metering.entitlement_balance")).isEqualTo("0");
            assertThat(fixture.inbound.scalar("SELECT status FROM ivr.inbound_session")).isEqualTo("RECEIVED");
            assertThat(fixture.inbound.scalar("SELECT count(*) FROM ivr.inbound_session WHERE confirmed_at IS NOT NULL OR confirmed_subject_id IS NOT NULL")).isEqualTo("0");
            if (java.util.Set.of("duplicate", "trailing", "nonobject").contains(shape)) assertThat(injected.get()).isEqualTo(1);
            String before = fixture.snapshot();
            var replay = fixture.service().confirmIvrActivation(request);
            assertThat(replay.reasonCode()).isEqualTo("CONSENT_REQUIRED"); assertThat(fixture.snapshot()).isEqualTo(before);
        }
    }
    @Test void rejectsForbiddenOriginAndFreshSuspensionWithoutAcceptedEffects() throws Exception {
        for (String shape : java.util.List.of("suspended", "key")) try (var fixture = new IvrActivationConfirmFixture()) {
            fixture.start(false); var request = fixture.original("forbidden-" + shape);
            if (shape.equals("suspended")) fixture.inbound.activate("SUSPENDED", false);
            else {
                var verified = request.confirmation(); request = new com.onecall.core.ivr.internal.activationconfirm.IvrActivationConfirmService.Invocation(request.callId(), request.command(),
                        new com.onecall.core.ivr.internal.activationconfirm.IvrActivationConfirmProviders.VerifiedConfirmation(verified.line(), verified.sessionId(), verified.confirmedSubjectId(), "2", verified.confirmationContent()), request.traceId());
            }
            var result = fixture.service().confirmIvrActivation(request);
            assertThat(result.reasonCode()).isEqualTo(shape.equals("key") ? "CONFIRMATION_NOT_ALLOWED" : "ACTIVATION_SUSPENDED");
            assertThat(fixture.inbound.scalar("SELECT count(*) FROM activation_consent.consent_record")).isEqualTo("0");
            assertThat(fixture.inbound.scalar("SELECT count(*) FROM entitlement_metering.trial_grant")).isEqualTo("0");
        }
    }
    @Test void replaysSameAndNewEventWithoutRenewalOrFacts() throws Exception {
        for (boolean committed : java.util.List.of(false, true)) try (var fixture = new IvrActivationConfirmFixture()) {
            fixture.start(false); var request = fixture.original("open-receipt");
            if (committed) fixture.service().confirmIvrActivation(request);
            var attempt = committed ? fixture.event(request, "open-alias") : request;
            String fingerprint = com.onecall.core.ivr.internal.activationconfirm.IvrActivationConfirmSemantics.fingerprint(attempt,
                    fixture.inbound.subject, fixture.inbound.binding, fixture.inbound.hmac(fixture.inbound.caller),
                    fixture.inbound.hmac(attempt.confirmation().line().canonicalAccessNumber()));
            try (var connection = fixture.inbound.database.admin()) {
                CustomerBusinessNumbersFixture.execute(connection, "INSERT INTO platform.idempotency_record(id,scope,idempotency_key,request_fingerprint) VALUES (?,'IVR_CONFIRM',?,?)",
                        java.util.UUID.randomUUID(), attempt.command().eventId(), fingerprint);
            }
            String before = fixture.snapshot();
            var response = fixture.http(attempt, true); assertThat(response.statusCode()).as(response.body()).isEqualTo(409);
            assertThat(fixture.snapshot()).isEqualTo(before);
            assertThat(fixture.inbound.scalar("SELECT count(*) FROM entitlement_metering.trial_grant")).isEqualTo(committed ? "1" : "0");
        }
        try (var fixture = new IvrActivationConfirmFixture()) {
            fixture.start(true); fixture.inbound.task(); var request = fixture.original("replay"); var result = fixture.service().confirmIvrActivation(request);
            String before = fixture.snapshot(); assertThat(fixture.service().confirmIvrActivation(request)).isEqualTo(result); assertThat(fixture.snapshot()).isEqualTo(before);
            String owners = fixture.inbound.scalar("SELECT (SELECT count(*) FROM activation_consent.consent_record)||':'||(SELECT count(*) FROM platform.outbox_event)||':'||(SELECT count(*) FROM audit.audit_fact)");
            assertThat(fixture.service().confirmIvrActivation(fixture.event(request, "alias"))).isEqualTo(result);
            assertThat(fixture.inbound.scalar("SELECT count(*) FROM platform.idempotency_record WHERE result_type='ACTIVATION_CONFIRMATION'")).isEqualTo("2");
            assertThat(fixture.inbound.scalar("SELECT (SELECT count(*) FROM activation_consent.consent_record)||':'||(SELECT count(*) FROM platform.outbox_event)||':'||(SELECT count(*) FROM audit.audit_fact)")).isEqualTo(owners);
            String immutable = fixture.callFacts();
            for (String risk : java.util.List.of("RECYCLED", "CONFLICT", "MANUAL_REVIEW")) {
                fixture.risk(risk, true);
                for (var replay : java.util.List.of(request, fixture.event(request, "blocked-" + risk))) {
                    String blocked = fixture.snapshot();
                    assertThatThrownBy(() -> fixture.service().confirmIvrActivation(replay)).isInstanceOfSatisfying(com.onecall.core.ivr.internal.inboundresolve.IvrInboundResolveException.class,
                            failure -> assertThat(failure.code()).isEqualTo(com.onecall.core.ivr.internal.inboundresolve.IvrInboundResolveException.Code.SESSION_IDENTITY_MISMATCH));
                    assertThat(fixture.snapshot()).isEqualTo(blocked); assertThat(fixture.callFacts()).isEqualTo(immutable);
                }
                fixture.risk(risk, false);
                assertThat(fixture.service().confirmIvrActivation(request)).isEqualTo(result);
                assertThat(fixture.service().confirmIvrActivation(fixture.event(request, "cleared-" + risk))).isEqualTo(result);
                assertThat(fixture.callFacts()).isEqualTo(immutable);
            }
            for (String risk : java.util.List.of("RECYCLED", "CONFLICT", "MANUAL_REVIEW")) fixture.risk(risk, true);
            fixture.risk("RECYCLED", false);
            String mixed = fixture.snapshot();
            assertThatThrownBy(() -> fixture.service().confirmIvrActivation(request)).isInstanceOf(com.onecall.core.ivr.internal.inboundresolve.IvrInboundResolveException.class);
            assertThat(fixture.snapshot()).isEqualTo(mixed);
            fixture.risk("CONFLICT", false); fixture.risk("MANUAL_REVIEW", false);
            assertThat(fixture.service().confirmIvrActivation(request)).isEqualTo(result); assertThat(fixture.callFacts()).isEqualTo(immutable);
            try (var connection = fixture.inbound.database.admin()) { CustomerBusinessNumbersFixture.execute(connection, "UPDATE activation_consent.service_activation SET status='SUSPENDED',revision=revision+1,updated_at=clock_timestamp()"); }
            assertThat(fixture.service().confirmIvrActivation(request)).isEqualTo(result);
            assertThat(fixture.inbound.scalar("SELECT count(*) FROM platform.idempotency_record WHERE scope='IVR_CONFIRM' AND result_type<>'ACTIVATION_CONFIRMATION'")).isEqualTo("0");
        }
    }
    @Test void conflictsChangedPayloadTrustedIdentityAndCurrentBinding() throws Exception {
        for (boolean replay : java.util.List.of(false, true)) try (var fixture = new IvrActivationConfirmFixture()) {
            fixture.start(false); var request = fixture.original("prompt-binding");
            if (replay) { fixture.service().confirmIvrActivation(request); fixture.assertAccepted(); }
            for (var attempt : java.util.List.of(request, fixture.event(request, "prompt-alias"))) {
                for (String prompt : new String[]{null, "other-provider-prompt"}) {
                    var inconsistent = fixture.prompt(attempt, prompt, "prompt");
                    String before = fixture.snapshot();
                    assertThatThrownBy(() -> fixture.service().confirmIvrActivation(inconsistent)).isInstanceOfSatisfying(
                            com.onecall.core.ivr.internal.inboundresolve.IvrInboundResolveException.class,
                            failure -> assertThat(failure.code()).isEqualTo(com.onecall.core.ivr.internal.inboundresolve.IvrInboundResolveException.Code.SERVICE_UNAVAILABLE));
                    var response = fixture.http(inconsistent, true);
                    assertThat(response.statusCode()).isEqualTo(503);
                    assertThat(response.body()).contains("SERVICE_UNAVAILABLE").doesNotContain("other-provider-prompt", fixture.inbound.caller,
                            request.confirmation().sessionId().toString(), fixture.inbound.subject.toString(), "ACTIVATION_NEXT_ACTION", "SELECT ");
                    assertThat(fixture.snapshot()).isEqualTo(before);
                }
                var changed = fixture.prompt(attempt, "changed-prompt", "changed-prompt");
                String before = fixture.snapshot();
                var response = fixture.http(changed, true);
                assertThat(response.statusCode()).as(response.body()).isEqualTo(replay ? 409 : 503);
                assertThat(response.body()).doesNotContain("changed-prompt", fixture.inbound.caller, "ACTIVATION_NEXT_ACTION");
                assertThat(fixture.snapshot()).isEqualTo(before);
            }
            fixture.service().confirmIvrActivation(request); fixture.assertAccepted();
        }
        try (var fixture = new IvrActivationConfirmFixture()) {
            fixture.start(false); var request = fixture.original("risk");
            for (String risk : java.util.List.of("RECYCLED", "CONFLICT", "MANUAL_REVIEW")) {
                try (var connection = fixture.inbound.database.admin()) {
                    CustomerBusinessNumbersFixture.execute(connection, "INSERT INTO subject_number.subject_risk_state(id,caller_number_binding_id,risk_type,state,source,observed_at) VALUES (?,?,?,'OPEN','OPERATIONS',clock_timestamp())", java.util.UUID.randomUUID(), fixture.inbound.binding, risk);
                }
                String before = fixture.snapshot();
                assertThatThrownBy(() -> fixture.service().confirmIvrActivation(request)).isInstanceOfSatisfying(com.onecall.core.ivr.internal.inboundresolve.IvrInboundResolveException.class,
                        failure -> assertThat(failure.code()).isEqualTo(com.onecall.core.ivr.internal.inboundresolve.IvrInboundResolveException.Code.SESSION_IDENTITY_MISMATCH));
                assertThat(fixture.snapshot()).isEqualTo(before);
                try (var connection = fixture.inbound.database.admin()) { CustomerBusinessNumbersFixture.execute(connection, "UPDATE subject_number.subject_risk_state SET state='CLEARED',cleared_at=clock_timestamp(),revision=revision+1 WHERE state='OPEN'"); }
            }
            var result = fixture.service().confirmIvrActivation(request); fixture.assertAccepted(); assertThat(fixture.service().confirmIvrActivation(request)).isEqualTo(result);
            try (var connection = fixture.inbound.database.admin()) {
                java.util.UUID other = java.util.UUID.randomUUID(), binding = java.util.UUID.randomUUID();
                CustomerBusinessNumbersFixture.execute(connection, "INSERT INTO subject_number.business_subject(id,source) VALUES (?,'IVR')", other);
                CustomerBusinessNumbersFixture.execute(connection, "INSERT INTO subject_number.caller_number_binding(id,subject_id,number_type,number_ciphertext,number_hmac,number_masked,status,verified_at) VALUES (?,?,'MOBILE',?,?,'333***33','ACTIVE',clock_timestamp())", binding, other, fixture.inbound.ciphertext("33333333"), fixture.inbound.hmac("33333333"));
                CustomerBusinessNumbersFixture.execute(connection, "INSERT INTO subject_number.subject_risk_state(id,caller_number_binding_id,risk_type,state,source,observed_at) VALUES (?,?,'CONFLICT','OPEN','OPERATIONS',clock_timestamp())", java.util.UUID.randomUUID(), binding);
            }
            assertThat(fixture.service().confirmIvrActivation(request)).isEqualTo(result);
            fixture.risk("RECYCLED", true);
            var original = request.command();
            var changed = new com.onecall.core.ivr.internal.activationconfirm.IvrActivationConfirmService.Invocation(request.callId(),
                    new com.onecall.core.ivr.internal.activationconfirm.IvrActivationConfirmService.Command(original.eventId(), "changed", original.policyVersion(), original.promptVersion(), original.contentSha256(), original.decision()), request.confirmation(), request.traceId());
            String unchanged = fixture.snapshot();
            var attestation = request.confirmation(); var line = attestation.line();
            var changedIdentity = new com.onecall.core.ivr.internal.activationconfirm.IvrActivationConfirmService.Invocation(request.callId(), original,
                    new com.onecall.core.ivr.internal.activationconfirm.IvrActivationConfirmProviders.VerifiedConfirmation(
                            new com.onecall.core.ivr.internal.inboundresolve.IvrInboundProviders.VerifiedFacts(line.observation(), line.canonicalCaller(), line.numberType(), line.canonicalAccessNumber(), "changed-node", line.entryMode(), line.serviceId(), line.callId(), line.protocolVersion(), line.promptVersion()),
                            attestation.sessionId(), attestation.confirmedSubjectId(), attestation.confirmationKey(), attestation.confirmationContent()), request.traceId());
            for (var refused : java.util.List.of(changed, changedIdentity)) {
                assertThatThrownBy(() -> fixture.service().confirmIvrActivation(refused)).isInstanceOfSatisfying(com.onecall.core.ivr.internal.inboundresolve.IvrInboundResolveException.class,
                        failure -> assertThat(failure.code()).isEqualTo(com.onecall.core.ivr.internal.inboundresolve.IvrInboundResolveException.Code.SESSION_IDENTITY_MISMATCH));
                var response = fixture.http(refused, true); assertThat(response.statusCode()).isEqualTo(409);
                assertThat(response.body()).doesNotContain("RECYCLED", "subject_risk_state", fixture.inbound.caller, fixture.inbound.binding.toString(), result.decisionId().toString(), "ACTIVATION_NEXT_ACTION", "SELECT ");
            }
            assertThat(fixture.snapshot()).isEqualTo(unchanged);
        }
    }
}
