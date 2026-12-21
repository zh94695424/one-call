package com.onecall.archtests.container;

import static org.assertj.core.api.Assertions.*;
import static com.onecall.archtests.container.CustomerBusinessNumbersFixture.execute;
import com.onecall.core.ivr.internal.inboundresolve.*;
import com.onecall.core.ivr.internal.inboundresolve.IvrInboundResolveService.*;
import java.util.*;
import org.junit.jupiter.api.Test;

class IvrInboundResolveIT {
    @Test void createsUnownedSubjectAndActivationGuidance()throws Exception{try(var f=new IvrInboundResolveFixture()){f.start();Decision result;try{result=f.service().resolve(f.invocation("new",true));}catch(RuntimeException failure){throw new AssertionError("subject creation SQL diagnostic",f.repositoryFailure.get()==null?failure:f.repositoryFailure.get());}assertThat(result.action()).isEqualTo(Action.GUIDE_ACTIVATION);assertThat(result.callerState()).isEqualTo(CallerState.UNREGISTERED);assertThat(f.scalar("SELECT count(*) FROM customer_iam.customer_account")).isEqualTo("0");assertThat(f.scalar("SELECT count(*) FROM subject_number.business_subject WHERE source='IVR' AND real_name_status='UNVERIFIED' AND owner_account_id IS NULL AND owner_organization_id IS NULL")).isEqualTo("1");}}
    @Test void reusesExistingSubjectSessionAndCurrentCall()throws Exception{try(var f=new IvrInboundResolveFixture()){f.start();f.seedSubject(false);var request=f.invocation("reuse",true);var first=f.service().resolve(request);var snapshot=f.snapshot();assertThat(f.service().resolve(request)).isEqualTo(first);assertThat(f.snapshot()).isEqualTo(snapshot);assertThat(f.scalar("SELECT count(*) FROM subject_number.business_subject")).isEqualTo("1");}}
    @Test void freezesEveryNormalActionWithCanonicalShape()throws Exception {
        for(Action expected:Action.values())try(var f=new IvrInboundResolveFixture()) {
            f.start();boolean trusted=expected!=Action.REJECT;
            if(trusted) {
                f.seedSubject(true);
                if(expected!=Action.GUIDE_ACTIVATION)f.activate(expected==Action.REJECT_SUSPENDED?"SUSPENDED":"ACTIVE",true);
                if(Set.of(Action.DIAL_TASK_CALLEE,Action.ENTER_CALLEE,Action.REJECT_CALL_IN_PROGRESS).contains(expected))f.entitlement();
                if(expected==Action.DIAL_TASK_CALLEE)f.task();
                if(expected==Action.REJECT_CALL_IN_PROGRESS)assertThat(f.service().resolve(f.invocation("competing-parent",true)).action()).isEqualTo(Action.ENTER_CALLEE);
            }
            var request=f.invocation("normal-action",trusted);var decision=f.service().resolve(request);
            assertThat(decision.action()).isEqualTo(expected);
            var map=IvrInboundDecisionCodec.projection(decision,true);assertThat(map).hasSize(14).containsEntry("purpose","INBOUND_RESOLVE");
            if(expected!=Action.DIAL_TASK_CALLEE)assertThat(map).containsEntry("reservationId",null).containsEntry("authorizedRecordingSeconds",null).containsEntry("authorizationExpiresAt",null);
            else assertThat(decision.task().calleeNumber()).isEqualTo("12345645");
            String frozen=f.snapshot();assertThat(f.service().resolve(request)).isEqualTo(decision);assertThat(f.snapshot()).isEqualTo(frozen);
            assertThat(f.scalar("SELECT count(*) FROM ivr.ivr_decision WHERE call_id='normal-action' AND source_event_domain IS NULL AND source_event_id IS NULL")).isEqualTo("1");
        }
    }
    @Test void claimsTaskWithReciprocalCallAndOneReservation()throws Exception{try(var f=new IvrInboundResolveFixture()){f.start();f.seedSubject(true);f.activate("ACTIVE",true);f.entitlement();var task=f.task();var result=f.service().resolve(f.invocation("dial",true));assertThat(result.action()).isEqualTo(Action.DIAL_TASK_CALLEE);assertThat(result.authorizedRecordingSeconds()).isEqualTo(30);assertThat(f.scalar("SELECT count(*) FROM ivr.outbound_call_task t JOIN ivr.call_record c ON c.task_id=t.id AND c.call_id=t.claimed_call_id JOIN entitlement_metering.usage_reservation r ON r.call_id=c.call_id JOIN ivr.ivr_decision d ON d.reservation_id=r.id WHERE t.id='"+task+"' AND t.status='CLAIMED' AND r.status='HELD'")).isEqualTo("1");assertThat(f.scalar("SELECT reserved_units FROM entitlement_metering.entitlement_balance")).isEqualTo("30");String frozen=f.snapshot();var http=f.httpResolve(f.invocation("dial",true));assertThat(http.get("decisionId").asString()).isEqualTo(result.decisionId().toString());assertThat(http.get("task").get("calleeNumber").asString()).isEqualTo("12345645");assertThat(f.snapshot()).isEqualTo(frozen);
        assertThat(f.scalar("SELECT count(*) FROM platform.outbox_event WHERE event_domain='IVR_EVENT' AND event_type='TASK_CLAIMED'")).isEqualTo("1");
        assertThat(f.scalar("SELECT count(*) FROM audit.audit_fact WHERE action_code='IVR_INBOUND_RESOLVE' AND actor_type='SERVICE' AND actor_id='"+f.serviceId+"'")).isEqualTo("1");
        assertThat(f.scalar("SELECT payload_redacted::text FROM platform.outbox_event WHERE event_type='TASK_CLAIMED'")).doesNotContain("12345645",f.hmac(f.caller),"calleeNumber");
        assertThat(f.scalar("SELECT after_snapshot::text FROM audit.audit_fact WHERE action_code='IVR_INBOUND_RESOLVE'")).doesNotContain("12345645",f.hmac(f.caller),"calleeNumber");
    }}
    @Test void checksCurrentTaskCreatorAndWorkspaceAuthority()throws Exception {
        for(String state:List.of("personal-disabled","workspace-active","membership-revoked","organization-inactive"))try(var f=new IvrInboundResolveFixture()) {
            f.start();if(state.equals("personal-disabled"))f.seedSubject(true);else f.seedWorkspace();f.activate("ACTIVE",true);f.entitlement();f.task();
            try(var c=f.database.admin()) {
                if(state.equals("personal-disabled"))execute(c,"UPDATE customer_iam.customer_account SET status='DISABLED',revision=revision+1 WHERE id=?",f.account);
                if(state.equals("membership-revoked"))execute(c,"UPDATE organization_access.organization_membership SET status='REVOKED',revision=revision+1 WHERE organization_id=?",f.workspace);
                if(state.equals("organization-inactive"))execute(c,"UPDATE organization_access.organization SET status='DISABLED',revision=revision+1 WHERE id=?",f.workspace);
            }
            var decision=f.service().resolve(f.invocation(state,true));
            if(state.equals("workspace-active"))assertThat(decision.action()).isEqualTo(Action.DIAL_TASK_CALLEE);
            else {assertThat(decision.reasonCode()).isEqualTo(state.equals("personal-disabled")?"ACCOUNT_DISABLED":state.equals("membership-revoked")?"WORKSPACE_ACCESS_REVOKED":"ORGANIZATION_INACTIVE");assertThat(decision.task()).isNull();assertThat(f.scalar("SELECT status FROM ivr.outbound_call_task")).isEqualTo("PENDING");}
        }
    }
    @Test void rejectsChangedCallerNodeProtocolAccessAndBinding()throws Exception {
        try(var f=new IvrInboundResolveFixture()) {
            f.start();f.seedSubject(false);var request=f.invocation("identity",true);f.service().resolve(request);
            var original=request.facts();
            for(String field:List.of("caller","node","protocol","access","entry","prompt","observation")) {
                var command=new Command(request.command().callId(),"INBOUND_RESOLVE",field.equals("protocol")?"v2":"v1",field.equals("prompt")?"other":null);
                var facts=new IvrInboundProviders.VerifiedFacts(field.equals("observation")?IvrInboundProviders.CallerObservation.VERIFIED_CALLERLESS:original.observation(),
                    field.equals("observation")?null:field.equals("caller")?"12355678":original.canonicalCaller(),field.equals("observation")?null:original.numberType(),
                    field.equals("access")?"87655321":original.canonicalAccessNumber(),field.equals("node")?"other-node":original.nodeId(),
                    field.equals("entry")?"other-entry":original.entryMode(),original.serviceId(),original.callId(),command.protocolVersion(),command.promptVersion());
                String before=f.snapshot();var changed=new Invocation(command,facts,request.traceId());
                assertThatThrownBy(()->f.service().resolve(changed)).as(field).isInstanceOfSatisfying(IvrInboundResolveException.class,e->assertThat(e.code()).isEqualTo(IvrInboundResolveException.Code.SESSION_IDENTITY_MISMATCH));
                assertThat(f.snapshot()).isEqualTo(before);
            }
            try(var c=f.database.admin()) {
                execute(c,"UPDATE subject_number.caller_number_binding SET status='RETIRED',revision=revision+1 WHERE id=?",f.binding);
                UUID replacementSubject=UUID.randomUUID();execute(c,"INSERT INTO subject_number.business_subject(id,source) VALUES (?,'IVR')",replacementSubject);
                execute(c,"INSERT INTO subject_number.caller_number_binding(id,subject_id,number_type,number_ciphertext,number_hmac,number_masked,status,verified_at) VALUES (?,?,'MOBILE',?,?,'123***78','ACTIVE',clock_timestamp())",UUID.randomUUID(),replacementSubject,f.ciphertext(f.caller),f.hmac(f.caller));
            }
            String before=f.snapshot();assertThatThrownBy(()->f.service().resolve(request)).isInstanceOfSatisfying(IvrInboundResolveException.class,e->assertThat(e.code()).isEqualTo(IvrInboundResolveException.Code.SESSION_IDENTITY_MISMATCH));assertThat(f.snapshot()).isEqualTo(before);
        }
    }
    @Test void replaysAfterRestartWithoutEffectsOrExtension()throws Exception{try(var f=new IvrInboundResolveFixture()){f.start();f.seedSubject(true);f.activate("ACTIVE",true);f.entitlement();f.task();var request=f.invocation("restart",true);var first=f.service().resolve(request);String before=f.snapshot();f.restart();assertThat(f.service().resolve(request)).isEqualTo(first);assertThat(f.snapshot()).isEqualTo(before);}}
    @Test void expiresOnlyPendingAtDatabaseDeadline()throws Exception{try(var f=new IvrInboundResolveFixture()){f.start();f.seedSubject(true);f.activate("ACTIVE",true);f.entitlement();UUID task=f.task(true);var result=f.service().resolve(f.invocation("expiry",true));assertThat(result.reasonCode()).isEqualTo("TASK_EXPIRED");assertThat(result.taskMatch()).isEqualTo(TaskMatch.EXPIRED);assertThat(f.scalar("SELECT status FROM ivr.outbound_call_task")).isEqualTo("EXPIRED");}}
    @Test void storesOnlyEncryptedInternalDialCallee()throws Exception{try(var f=new IvrInboundResolveFixture()){f.start();f.seedSubject(true);f.activate("ACTIVE",true);f.entitlement();f.task();var result=f.service().resolve(f.invocation("privacy",true));assertThat(result.task().calleeNumber()).isEqualTo("12345645");assertThat(f.scalar("SELECT response_snapshot::text||response_payload_ciphertext FROM ivr.ivr_decision")).doesNotContain("12345645","accessNumberHmac");assertThat(f.scalar("SELECT count(*) FROM ivr.call_record WHERE callee_ciphertext IS NOT NULL OR callee_masked IS NOT NULL")).isEqualTo("0");}}
    @Test void freezesAndReplaysVerifiedCallerlessRejectionWithRealParents()throws Exception{try(var f=new IvrInboundResolveFixture()){f.start();var request=f.invocation("callerless",false);Decision first;try{first=f.tracedService().resolve(request);}catch(RuntimeException failure){Throwable origin=f.repositoryFailure.get();if(origin!=null){throw new AssertionError(origin.getClass().getName()+":"+origin.getMessage(),origin);}throw failure;}assertThat(first.action()).isEqualTo(Action.REJECT);assertThat(first.reasonCode()).isEqualTo("CALLER_UNTRUSTED");assertThat(f.scalar("SELECT count(*) FROM ivr.inbound_session s JOIN ivr.call_record c ON c.session_id=s.id AND c.call_id=s.call_id JOIN ivr.ivr_decision d ON d.session_id=s.id AND d.call_id=c.call_id WHERE NOT s.trusted_caller AND s.status='REJECTED' AND c.status='REJECTED' AND c.ended_at IS NOT NULL AND num_nonnulls(c.caller_ciphertext,c.caller_number_hmac,c.caller_masked,c.subject_id,c.task_id)=0")).isEqualTo("1");String before=f.snapshot();f.restart();assertThat(f.service().resolve(request)).isEqualTo(first);assertThat(f.snapshot()).isEqualTo(before);assertThat(f.scalar("SELECT count(*) FROM subject_number.business_subject")).isEqualTo("0");var http=f.httpResolve(request);assertThat(http.get("reasonCode").asString()).isEqualTo("CALLER_UNTRUSTED");assertThat(http.get("reservationId").isNull()).isTrue();assertThat(f.snapshot()).isEqualTo(before);}}
}
