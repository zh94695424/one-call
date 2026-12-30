package com.onecall.archtests.container;

import com.onecall.core.ivr.internal.directauthorization.IvrDirectAuthorizationService;
import com.onecall.core.ivr.internal.inboundresolve.*;
import org.junit.jupiter.api.Test;
import static org.assertj.core.api.Assertions.*;

class IvrDirectAuthorizationIT {
    @Test void directInboundChainFreezesOneAuthorization() throws Exception {
        try (var fixture = new IvrDirectAuthorizationFixture()) {
            fixture.start(true); var request = fixture.initial("direct-inbound"); var decision = fixture.service().authorizeIvrDirectOutbound(request);
            assertThat(decision.action()).isNull(); assertThat(decision.authorization().calleeNumber()).isEqualTo("12345645");
            assertThat(fixture.sql("SELECT count(*) FROM ivr.ivr_decision WHERE purpose='DIRECT_AUTHORIZATION'")).isEqualTo("1");
            assertThat(fixture.sql("SELECT count(*) FROM entitlement_metering.usage_reservation")).isEqualTo("1");
            assertThat(fixture.sql("SELECT reserved_units FROM entitlement_metering.entitlement_balance")).isEqualTo("30");
            assertSuccess(fixture, decision);
        }
    }
    @Test void postActivationChainFreezesOneAuthorization() throws Exception {
        try (var fixture = new IvrDirectAuthorizationFixture()) {
            fixture.start(true); var request = fixture.postActivation("direct-confirmed");
            String before = fixture.sql("SELECT jsonb_agg(to_jsonb(row) ORDER BY id)::text FROM ivr.ivr_decision row");
            var result = fixture.service().authorizeIvrDirectOutbound(request); assertThat(result.action()).isNull(); assertSuccess(fixture, result);
            assertThat(fixture.sql("SELECT jsonb_agg(to_jsonb(row) ORDER BY id)::text FROM ivr.ivr_decision row WHERE purpose<>'DIRECT_AUTHORIZATION'")).isEqualTo(before);
            assertThat(fixture.sql("SELECT status FROM ivr.inbound_session")).isEqualTo("CONFIRMED");
        }
    }
    @Test void unownedUnregisteredUnverifiedCallerRemainsEligible() throws Exception {
        try (var fixture = new IvrDirectAuthorizationFixture()) {
            fixture.start(false); var request = fixture.initial("direct-unowned");
            assertThat(fixture.sql("SELECT count(*) FROM customer_iam.identity_profile WHERE real_name_status='VERIFIED'")).isEqualTo("0");
            assertThat(fixture.service().authorizeIvrDirectOutbound(request).action()).isNull();
            assertThat(fixture.sql("SELECT owner_account_id IS NULL AND owner_organization_id IS NULL FROM subject_number.business_subject")).isEqualTo("t");
        }
    }
    @Test void sameAndNewEventReplayReturnFirstDecision() throws Exception {
        for (boolean refusal : java.util.List.of(false, true)) try (var fixture = new IvrDirectAuthorizationFixture()) {
            fixture.start(true); var request = fixture.initial("direct-replay"); var service = fixture.service();
            if (refusal) fixture.execute("UPDATE customer_iam.customer_account SET status='DISABLED',revision=revision+1 WHERE id=?", fixture.inbound.account);
            var result = service.authorizeIvrDirectOutbound(request);
            assertThat(result.reasonCode()).isEqualTo(refusal ? "ACCOUNT_DISABLED" : "DIRECT_AUTHORIZED");
            String before = fixture.activation.callFacts();
            assertThat(service.authorizeIvrDirectOutbound(request)).isEqualTo(result);
            assertThat(service.authorizeIvrDirectOutbound(fixture.change(request, "new-event", "12345645"))).isEqualTo(result);
            assertThat(fixture.sql("SELECT source_event_id FROM ivr.ivr_decision WHERE purpose='DIRECT_AUTHORIZATION'")).isEqualTo(request.command().eventId());
            assertThat(fixture.activation.callFacts()).isEqualTo(before);
        }
    }
    @Test void changedSemanticsConflictWithoutMutation() throws Exception {
        try (var fixture = new IvrDirectAuthorizationFixture()) {
            fixture.start(true); var request = fixture.initial("direct-conflict"); var service = fixture.service(); service.authorizeIvrDirectOutbound(request);
            String before = fixture.activation.callFacts();
            for (String field : java.util.List.of("callee", "prompt", "key", "content", "access", "caller", "session", "protocol", "call", "node", "service")) {
                for (String event : java.util.List.of(request.command().eventId(), "changed-event")) {
                    var changed = fixture.changedField(request, field, event);
                    assertThatThrownBy(() -> service.authorizeIvrDirectOutbound(changed)).as(field + "/" + event)
                            .isInstanceOfSatisfying(IvrInboundResolveException.class, failure -> assertThat(failure.code()).isEqualTo(IvrInboundResolveException.Code.SESSION_IDENTITY_MISMATCH));
                    assertThat(fixture.activation.callFacts()).isEqualTo(before);
                }
            }
        }
    }
    @Test void expiredAuthorizationReplayNeverRenews() throws Exception {
        try (var fixture = new IvrDirectAuthorizationFixture()) {
            fixture.start(true); var request = fixture.initial("direct-expired");
            var previous = fixture.inbound.approved;
            var input = previous.authorization();
            fixture.inbound.approved = new IvrInboundProviders.ApprovedConfiguration(previous.promptVersion(), previous.policyCode(), previous.policyVersion(), previous.consentChannel(),
                    new com.onecall.core.entitlement_metering.ivrreservation.IvrCallUsageReservation.ApprovedInput(input.policyCode(), input.policyVersion(), input.requestedUnits(), input.perCallCapUnits(), java.time.Duration.ofMillis(1), input.selectedBalanceId()));
            var service = fixture.service(); var result = service.authorizeIvrDirectOutbound(request);
            assertThat(fixture.sql("SELECT authorization_expires_at<clock_timestamp() FROM entitlement_metering.usage_reservation")).isEqualTo("t");
            fixture.inbound.approved = null;
            assertThat(service.authorizeIvrDirectOutbound(fixture.change(request, "replay-without-policy", "12345645"))).isEqualTo(result);
            assertThat(fixture.sql("SELECT count(*) FROM entitlement_metering.usage_reservation")).isEqualTo("1");
        }
    }
    @Test void taskAndObsoletePurposeChainsAreNormalRefusals() throws Exception {
        for (boolean expired : java.util.List.of(false, true)) try (var fixture = new IvrDirectAuthorizationFixture()) {
            fixture.start(true); var request = fixture.initial("direct-task"); fixture.inbound.task(expired);
            String before = fixture.parents(), protectedFacts = fixture.protectedFacts();
            var result = fixture.service().authorizeIvrDirectOutbound(request);
            assertThat(result.reasonCode()).isEqualTo("CONFIRMATION_NOT_ALLOWED");
            assertThat(fixture.sql("SELECT status FROM ivr.outbound_call_task")).isEqualTo("PENDING");
            assertThat(fixture.sql("SELECT count(*) FROM entitlement_metering.usage_reservation")).isEqualTo("0");
            assertThat(fixture.parents()).isEqualTo(before); assertThat(fixture.protectedFacts()).isEqualTo(protectedFacts);
        }
        for (String scenario : java.util.List.of("claimed", "linked", "obsolete-enter", "later-no-dial", "later-task-dial", "missing-confirmation", "contradictory-metadata")) {
            try (var fixture = new IvrDirectAuthorizationFixture()) {
                fixture.start(true);
                IvrDirectAuthorizationService.Invocation request;
                if (scenario.equals("later-task-dial")) {
                    var confirmation = fixture.activation.original("task-chain"); fixture.inbound.task();
                    assertThat(fixture.activation.service().confirmIvrActivation(confirmation).action()).isEqualTo(IvrInboundResolveService.Action.DIAL_TASK_CALLEE);
                    request = fixture.request(confirmation.callId(), confirmation.confirmation().line());
                } else if (scenario.equals("missing-confirmation") || scenario.equals("contradictory-metadata")) {
                    var confirmation = fixture.activation.original("metadata-chain");
                    fixture.inbound.activate("ACTIVE", true); fixture.inbound.entitlement();
                    request = fixture.request(confirmation.callId(), confirmation.confirmation().line());
                    if (scenario.equals("contradictory-metadata")) fixture.laterRefusal(request);
                } else {
                    request = fixture.initial("task-chain");
                    if (scenario.equals("claimed") || scenario.equals("linked")) {
                        var task = fixture.inbound.task();
                        fixture.execute("UPDATE ivr.outbound_call_task SET status='CLAIMED',claimed_call_id=?,claimed_at=clock_timestamp(),revision=revision+1 WHERE id=?", request.callId(), task);
                        if (scenario.equals("linked")) fixture.execute("UPDATE ivr.call_record SET task_id=?,revision=revision+1 WHERE call_id=?", task, request.callId());
                    } else if (scenario.equals("obsolete-enter")) {
                        fixture.execute("UPDATE ivr.inbound_session SET status='CONFIRMED',confirmed_subject_id=subject_id,confirmed_at=clock_timestamp(),revision=revision+1 WHERE call_id=?", request.callId());
                    } else fixture.laterRefusal(request);
                }
                String parents = fixture.parents(), protectedFacts = fixture.protectedFacts();
                String balances = fixture.sql("SELECT jsonb_agg(to_jsonb(row) ORDER BY id)::text FROM entitlement_metering.entitlement_balance row");
                var result = fixture.service().authorizeIvrDirectOutbound(request);
                assertThat(result.reasonCode()).as(scenario).isEqualTo("CONFIRMATION_NOT_ALLOWED");
                assertThat(result.action()).isEqualTo(IvrInboundResolveService.Action.REJECT); assertNoAuthorization(result);
                assertThat(fixture.parents()).as(scenario).isEqualTo(parents); assertThat(fixture.protectedFacts()).isEqualTo(protectedFacts);
                assertThat(fixture.sql("SELECT jsonb_agg(to_jsonb(row) ORDER BY id)::text FROM entitlement_metering.entitlement_balance row")).isEqualTo(balances);
                assertThat(fixture.sql("SELECT count(*) FROM entitlement_metering.usage_reservation")).isEqualTo(scenario.equals("later-task-dial") ? "1" : "0");
                assertThat(fixture.service().authorizeIvrDirectOutbound(fixture.change(request, "refusal-replay", "12345645"))).isEqualTo(result);
                assertThat(fixture.parents()).isEqualTo(parents); assertThat(fixture.protectedFacts()).isEqualTo(protectedFacts);
            }
        }
    }
    @Test void currentEligibilityRefusalsHaveNoReservation() throws Exception {
        try (var fixture = new IvrDirectAuthorizationFixture()) {
            fixture.start(true); var original = fixture.inbound.invocation("direct-callerless", false);
            assertThat(fixture.inbound.service().resolve(original).reasonCode()).isEqualTo("CALLER_UNTRUSTED");
            var request = fixture.request(original.command().callId(), original.facts());
            String before = fixture.sql("SELECT row_to_json(row)::text FROM ivr.call_record row");
            assertThat(fixture.service().authorizeIvrDirectOutbound(request).reasonCode()).isEqualTo("CALLER_UNTRUSTED");
            assertThat(fixture.sql("SELECT count(*) FROM entitlement_metering.usage_reservation")).isEqualTo("0");
            assertThat(fixture.sql("SELECT row_to_json(row)::text FROM ivr.call_record row")).isEqualTo(before);
        }
        for (String reason : java.util.List.of("ACCOUNT_DISABLED", "ORGANIZATION_INACTIVE", "ACTIVATION_REQUIRED", "ACTIVATION_SUSPENDED", "CONSENT_REQUIRED", "NO_AVAILABLE_ENTITLEMENT")) {
            try (var fixture = new IvrDirectAuthorizationFixture()) {
                fixture.activation.start(true, reason.equals("ORGANIZATION_INACTIVE")); var request = fixture.initial("direct-ineligible");
                switch (reason) {
                    case "ACCOUNT_DISABLED" -> fixture.execute("UPDATE customer_iam.customer_account SET status='DISABLED',revision=revision+1 WHERE id=?", fixture.inbound.account);
                    case "ORGANIZATION_INACTIVE" -> fixture.execute("UPDATE organization_access.organization SET status='DISABLED',revision=revision+1 WHERE id=?", fixture.inbound.workspace);
                    case "ACTIVATION_SUSPENDED" -> fixture.execute("UPDATE activation_consent.service_activation SET status='SUSPENDED',revision=revision+1,updated_at=clock_timestamp()");
                    case "ACTIVATION_REQUIRED" -> fixture.execute("UPDATE activation_consent.service_activation SET status='INACTIVE',revision=revision+1,updated_at=clock_timestamp()");
                    case "CONSENT_REQUIRED" -> {
                        var prior = fixture.inbound.approved;
                        fixture.inbound.approved = new IvrInboundProviders.ApprovedConfiguration(prior.promptVersion(), prior.policyCode(), "missing-consent", prior.consentChannel(), prior.authorization());
                    }
                    case "NO_AVAILABLE_ENTITLEMENT" -> fixture.execute("UPDATE entitlement_metering.entitlement_balance SET consumed_units=granted_units,status='EXHAUSTED',revision=revision+1,updated_at=clock_timestamp()");
                    default -> throw new AssertionError(reason);
                }
                String callBefore = fixture.sql("SELECT row_to_json(row)::text FROM ivr.call_record row");
                assertThat(fixture.sql("SELECT status FROM ivr.call_record")).isEqualTo("ACTIVE");
                var result = fixture.service().authorizeIvrDirectOutbound(request);
                assertThat(result.reasonCode()).isEqualTo(reason);
                assertThat(result.reservationId()).isNull(); assertThat(result.authorization()).isNull(); assertThat(result.task()).isNull();
                assertThat(fixture.sql("SELECT count(*) FROM entitlement_metering.usage_reservation")).isEqualTo("0");
                if (reason.equals("NO_AVAILABLE_ENTITLEMENT")) {
                    assertThat(result.action()).isEqualTo(IvrInboundResolveService.Action.GUIDE_PURCHASE);
                    assertThat(fixture.sql("SELECT row_to_json(row)::text FROM ivr.call_record row")).isEqualTo(callBefore);
                    assertThat(fixture.sql("SELECT status FROM ivr.call_record")).isEqualTo("ACTIVE");
                    assertThat(fixture.service().authorizeIvrDirectOutbound(request)).isEqualTo(result);
                    assertThat(fixture.sql("SELECT row_to_json(row)::text FROM ivr.call_record row")).isEqualTo(callBefore);
                } else {
                    assertThat(fixture.sql("SELECT status FROM ivr.call_record")).isEqualTo("REJECTED");
                    assertThat(fixture.sql("SELECT end_reason FROM ivr.call_record")).isEqualTo(reason);
                }
            }
        }
        try (var fixture = new IvrDirectAuthorizationFixture()) {
            fixture.start(true); var request = fixture.postActivation("confirmed-refusal");
            fixture.execute("UPDATE activation_consent.service_activation SET status='SUSPENDED',revision=revision+1,updated_at=clock_timestamp()");
            String protectedFacts = fixture.protectedFacts();
            assertThat(fixture.service().authorizeIvrDirectOutbound(request).reasonCode()).isEqualTo("ACTIVATION_SUSPENDED");
            assertThat(fixture.sql("SELECT status FROM ivr.inbound_session")).isEqualTo("CONFIRMED"); assertThat(fixture.protectedFacts()).isEqualTo(protectedFacts);
            assertThat(fixture.sql("SELECT count(*) FROM entitlement_metering.usage_reservation")).isEqualTo("0");
        }
    }
    @Test void currentUnknownAndCompetingCallsRemainSafe() throws Exception {
        for (String state : java.util.List.of("UNKNOWN", "STARTED", "ENDED", "FAILED")) try (var fixture = new IvrDirectAuthorizationFixture()) {
            fixture.start(true);
            if (state.equals("STARTED")) {
                fixture.execute("CREATE FUNCTION public.pa57_started() RETURNS trigger LANGUAGE plpgsql AS $$ BEGIN NEW.started_at=clock_timestamp(); RETURN NEW; END $$");
                fixture.execute("CREATE TRIGGER pa57_started BEFORE INSERT ON ivr.call_record FOR EACH ROW EXECUTE FUNCTION public.pa57_started()");
            }
            var request = fixture.initial("direct-unresolved");
            if (!state.equals("STARTED")) fixture.execute("UPDATE ivr.call_record SET status=?,ended_at=CASE WHEN ?='UNKNOWN' THEN NULL ELSE clock_timestamp() END,revision=revision+1 WHERE call_id=?", state, state, request.callId());
            String before = fixture.sql("SELECT row_to_json(row)::text FROM ivr.call_record row");
            assertThat(fixture.service().authorizeIvrDirectOutbound(request).reasonCode()).isEqualTo("CALL_STATE_UNRESOLVED");
            assertThat(fixture.sql("SELECT row_to_json(row)::text FROM ivr.call_record row")).isEqualTo(before);
            assertThat(fixture.sql("SELECT count(*) FROM entitlement_metering.usage_reservation")).isEqualTo("0");
        }
        for (String state : java.util.List.of("NONE", "ACTIVE", "UNKNOWN")) try (var fixture = new IvrDirectAuthorizationFixture()) {
            fixture.start(true); var request = fixture.initial("current-excluded");
            if (!state.equals("NONE")) {
                var session = java.util.UUID.randomUUID();
                fixture.execute("INSERT INTO ivr.inbound_session(id,call_id,subject_id,trusted_caller,caller_ciphertext,caller_number_hmac,caller_masked,access_number_masked,node_id,protocol_version,prompt_version) VALUES (?,'competing',?,true,?,?,'123***79','876***21','node','v1','prompt')",
                        session, fixture.inbound.subject, fixture.inbound.ciphertext("12345679"), fixture.inbound.hmac("12345679"));
                fixture.execute("INSERT INTO ivr.call_record(id,call_id,session_id,subject_id,caller_ciphertext,caller_number_hmac,caller_masked,access_number_masked,status,node_id,protocol_version) VALUES (?,'competing',?,?,?,?,'123***79','876***21',?,'node','v1')",
                        java.util.UUID.randomUUID(), session, fixture.inbound.subject, fixture.inbound.ciphertext("12345679"), fixture.inbound.hmac("12345679"), state);
            }
            String before = fixture.sql("SELECT coalesce(jsonb_agg(to_jsonb(row)),'[]'::jsonb)::text FROM ivr.call_record row WHERE call_id='competing'");
            var result = fixture.service().authorizeIvrDirectOutbound(request);
            assertThat(result.reasonCode()).isEqualTo(state.equals("NONE") ? "DIRECT_AUTHORIZED" : "CALL_IN_PROGRESS");
            assertThat(fixture.sql("SELECT coalesce(jsonb_agg(to_jsonb(row)),'[]'::jsonb)::text FROM ivr.call_record row WHERE call_id='competing'")).isEqualTo(before);
            assertThat(fixture.sql("SELECT count(*) FROM entitlement_metering.usage_reservation")).isEqualTo(state.equals("NONE") ? "1" : "0");
        }
    }
    @Test void snapshotsAuditOutboxAndErrorsRemainRedacted() throws Exception {
        try (var fixture = new IvrDirectAuthorizationFixture()) {
            fixture.start(true); var request = fixture.initial("direct-redacted"); fixture.service().authorizeIvrDirectOutbound(request);
            assertThat(fixture.sql("SELECT response_snapshot::text FROM ivr.ivr_decision WHERE purpose='DIRECT_AUTHORIZATION'")).doesNotContain("12345645", "authorization\"", "callee-confirmed");
            assertThat(fixture.sql("SELECT payload_redacted::text FROM platform.outbox_event WHERE event_type='IVR_DIRECT_AUTHORIZATION_DECIDED'")).doesNotContain("12345645", "callee-confirmed", "purpose", "taskId");
            assertThat(fixture.sql("SELECT count(*) FROM audit.audit_fact WHERE action_code='IVR_DIRECT_AUTHORIZATION'")).isEqualTo("1");
            assertThat(fixture.sql("SELECT count(*) FROM platform.outbox_event WHERE event_type='IVR_DIRECT_AUTHORIZATION_DECIDED'")).isEqualTo("1");
            assertThat(fixture.sql("SELECT count(*) FROM platform.outbox_event event CROSS JOIN LATERAL jsonb_object_keys(event.payload_redacted) key WHERE event_type='IVR_DIRECT_AUTHORIZATION_DECIDED'")).isEqualTo("7");
            assertThat(fixture.sql("SELECT payload_redacted ?& ARRAY['decisionId','callId','action','reasonCode','reservationId','authorizedRecordingSeconds','authorizationExpiresAt'] FROM platform.outbox_event WHERE event_type='IVR_DIRECT_AUTHORIZATION_DECIDED'")).isEqualTo("t");
        }
        for (String scenario : java.util.List.of("success", "post-activation", "task-refusal", "eligibility-refusal")) {
            try (var fixture = new IvrDirectAuthorizationFixture()) {
                fixture.start(true); var request = scenario.equals("post-activation") ? fixture.postActivation("redaction-matrix") : fixture.initial("redaction-matrix");
                if (scenario.equals("task-refusal")) fixture.inbound.task();
                if (scenario.equals("eligibility-refusal")) fixture.execute("UPDATE activation_consent.service_activation SET status='SUSPENDED',revision=revision+1,updated_at=clock_timestamp()");
                String protectedFacts = fixture.protectedFacts();
                var result = fixture.service().authorizeIvrDirectOutbound(request);
                assertThat(fixture.protectedFacts()).isEqualTo(protectedFacts);
                var mapper = tools.jackson.databind.json.JsonMapper.builder().build();
                var outbox = mapper.readTree(fixture.sql("SELECT payload_redacted::text FROM platform.outbox_event WHERE event_type='IVR_DIRECT_AUTHORIZATION_DECIDED'"));
                var snapshot = mapper.readTree(fixture.sql("SELECT response_snapshot::text FROM ivr.ivr_decision WHERE purpose='DIRECT_AUTHORIZATION'"));
                var audit = mapper.readTree(fixture.sql("SELECT after_snapshot::text FROM audit.audit_fact WHERE action_code='IVR_DIRECT_AUTHORIZATION'"));
                assertThat(outbox.propertyNames()).containsExactlyInAnyOrder("decisionId", "callId", "action", "reasonCode", "reservationId", "authorizedRecordingSeconds", "authorizationExpiresAt");
                var wire = mapper.valueToTree(com.onecall.core.ivr.internal.web.IvrDecisionDtos.internal(result));
                for (String member : outbox.propertyNames()) assertThat(outbox.get(member)).as(member).isEqualTo(wire.get(member));
                assertThat(audit).isEqualTo(snapshot);
                for (var document : java.util.List.of(outbox, snapshot, audit)) assertRedacted(document, fixture);
                assertThat(fixture.sql("SELECT count(*) FROM audit.audit_fact WHERE action_code='IVR_DIRECT_AUTHORIZATION'")).isEqualTo("1");
                assertThat(fixture.sql("SELECT count(*) FROM platform.outbox_event WHERE event_type='IVR_DIRECT_AUTHORIZATION_DECIDED'")).isEqualTo("1");
                String before = fixture.activation.snapshot();
                assertThatThrownBy(() -> fixture.service().authorizeIvrDirectOutbound(fixture.change(request, "secret-error", "12345646")))
                        .isInstanceOfSatisfying(IvrInboundResolveException.class, failure -> {
                            assertThat(failure.code()).isEqualTo(IvrInboundResolveException.Code.SESSION_IDENTITY_MISMATCH);
                            assertThat(failure.toString()).doesNotContain("12345645", "12345646", "callee-confirmed", "accepted");
                        });
                assertThat(fixture.activation.snapshot()).isEqualTo(before);
                assertThat(fixture.service().authorizeIvrDirectOutbound(fixture.change(request, "redacted-replay", "12345645"))).isEqualTo(result);
                assertThat(fixture.activation.snapshot()).isEqualTo(before);
            }
        }
    }
    private void assertRedacted(tools.jackson.databind.JsonNode node, IvrDirectAuthorizationFixture fixture) {
        if (node.isObject()) for (var property : node.properties()) {
            assertThat(property.getKey()).isNotIn("authorization", "calleeNumber", "callerNumberHmac", "accessNumberHmac", "enteredCalleeHmac", "confirmationContent", "confirmationKey", "taskId");
            assertRedacted(property.getValue(), fixture);
        }
        else if (node.isArray()) node.forEach(child -> assertRedacted(child, fixture));
        else if (node.isString()) assertThat(node.asString()).doesNotContain("12345645", "12345678", "87654321", "callee-confirmed", "accepted", fixture.inbound.hmac("12345645"), fixture.inbound.hmac(fixture.inbound.caller));
    }
    private void assertNoAuthorization(IvrInboundResolveService.Decision decision) {
        assertThat(decision.taskMatch()).isEqualTo(IvrInboundResolveService.TaskMatch.NONE); assertThat(decision.task()).isNull(); assertThat(decision.authorization()).isNull();
        assertThat(decision.reservationId()).isNull(); assertThat(decision.authorizedRecordingSeconds()).isNull(); assertThat(decision.authorizationExpiresAt()).isNull();
    }
    private void assertSuccess(IvrDirectAuthorizationFixture fixture, IvrInboundResolveService.Decision decision) throws Exception {
        assertThat(decision.purpose()).isEqualTo("DIRECT_AUTHORIZATION"); assertThat(decision.action()).isNull(); assertThat(decision.reasonCode()).isEqualTo("DIRECT_AUTHORIZED");
        assertThat(decision.taskMatch()).isEqualTo(IvrInboundResolveService.TaskMatch.NONE); assertThat(decision.task()).isNull();
        assertThat(decision.authorizedRecordingSeconds()).isEqualTo(30);
        assertThat(fixture.sql("SELECT id::text||':'||authorized_units||':'||status FROM entitlement_metering.usage_reservation WHERE id='" + decision.reservationId() + "'"))
                .isEqualTo(decision.reservationId() + ":30:HELD");
        var mapper = tools.jackson.databind.json.JsonMapper.builder().build();
        var row = mapper.readTree(fixture.sql("SELECT jsonb_build_object('at',(SELECT response_snapshot->>'balanceAsOf' FROM ivr.ivr_decision WHERE purpose='DIRECT_AUTHORIZATION'),'cutoff',authorization_expires_at)::text FROM entitlement_metering.usage_reservation WHERE id='" + decision.reservationId() + "'"));
        assertThat(java.time.Instant.parse(row.get("at").asString())).isEqualTo(decision.balanceAsOf());
        assertThat(java.time.Instant.parse(row.get("cutoff").asString())).isEqualTo(decision.authorizationExpiresAt());
        assertThat(com.onecall.core.ivr.internal.web.IvrDecisionDtos.internal(decision)).containsEntry("action", null).containsEntry("task", null).containsEntry("authorization", java.util.Map.of("calleeNumber", "12345645"));
    }
}
