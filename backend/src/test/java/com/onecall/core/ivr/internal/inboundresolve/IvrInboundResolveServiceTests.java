package com.onecall.core.ivr.internal.inboundresolve;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;
import com.onecall.archtests.support.TrustedIvrTestProviders;
import com.onecall.core.ivr.internal.inboundresolve.IvrInboundResolveService.*;
import com.onecall.core.ivr.internal.inboundresolve.IvrInboundResolveRepository.*;
import com.onecall.core.subject_number.ivrinbound.IvrSubjectIdentity;
import com.onecall.core.entitlement_metering.ivrreservation.IvrCallUsageReservation;
import java.time.Instant;
import java.util.*;
import java.util.concurrent.atomic.AtomicReference;
import org.junit.jupiter.api.Test;
import org.springframework.transaction.TransactionStatus;
import org.springframework.transaction.support.TransactionTemplate;

class IvrInboundResolveServiceTests {
    private final IvrInboundResolveRepository repository=mock(IvrInboundResolveRepository.class);
    private final IvrSubjectIdentity subjects=mock(IvrSubjectIdentity.class);
    private final IvrCallUsageReservation usage=mock(IvrCallUsageReservation.class);
    private final TransactionStatus status=mock(TransactionStatus.class);
    private final TrustedIvrTestProviders providers=new TrustedIvrTestProviders();
    private final Instant at=Instant.parse("2026-12-18T00:00:00Z");
    private final UUID sessionId=UUID.randomUUID(),subjectId=UUID.randomUUID(),bindingId=UUID.randomUUID(),callId=UUID.randomUUID();
    private final Witness witness=new Witness("login",123,456);
    private final IvrInboundDecisionCodec codec=new IvrInboundDecisionCodec(providers.decisions());
    private final AtomicReference<IvrInboundDecisionCodec.Stored> frozen=new AtomicReference<>();
    private final IvrInboundProviders.ApprovedConfiguration configuration=new IvrInboundProviders.ApprovedConfiguration("prompt","policy","v1","IVR",new IvrCallUsageReservation.ApprovedInput("SOLE_ELIGIBLE","v1",30L,null,java.time.Duration.ofSeconds(20),null));
    private final IvrInboundProviders.ApprovedInputs inputs=mock(IvrInboundProviders.ApprovedInputs.class);
    private TransactionTemplate transaction(){return new TransactionTemplate(){@Override public <T>T execute(org.springframework.transaction.support.TransactionCallback<T> callback){return callback.doInTransaction(status);}};}
    private Invocation invocation(boolean trusted){return new Invocation(new Command("call","INBOUND_RESOLVE","v1",null),new IvrInboundProviders.VerifiedFacts(trusted?IvrInboundProviders.CallerObservation.TRUSTED:IvrInboundProviders.CallerObservation.VERIFIED_CALLERLESS,trusted?"12345678":null,trusted?"MOBILE":null,"87654321","node","INBOUND",UUID.randomUUID(),"call","v1",null),UUID.randomUUID());}
    private String hmac(String value){return IvrInboundProviders.required(providers.numbers().hmac(value));}
    private DefaultIvrInboundResolveService service(){return new DefaultIvrInboundResolveService(transaction(),transaction(),repository,subjects,usage,providers.phones(),providers.numbers(),inputs,codec);}
    private Session setup(boolean trusted){
        String caller=trusted?hmac("12345678"):null;
        var session=new Session(sessionId,"call",trusted?subjectId:null,trusted,caller,IvrInboundResolveSemantics.mask("87654321"),"node","v1","prompt",trusted?"RECEIVED":"REJECTED",!trusted);
        var call=new Call(callId,"call",sessionId,trusted?subjectId:null,caller,session.accessMask(),"node","v1",trusted?"ACTIVE":"REJECTED",null,null,1,!trusted);
        when(repository.begin(anyBoolean())).thenReturn(witness);when(repository.time()).thenReturn(at);
        when(repository.decision("call")).thenAnswer(i->Optional.ofNullable(frozen.get()));when(repository.session("call",true)).thenReturn(Optional.empty());when(repository.call("call",true)).thenReturn(Optional.empty());
        when(repository.session("call",false)).thenReturn(Optional.of(session));when(repository.call("call",false)).thenReturn(Optional.of(call));
        when(repository.createSession(any(),any(),any(),any(),any())).thenReturn(session);when(repository.createCall(any(),any(),any(),anyBoolean(),any())).thenReturn(call);
        when(inputs.current()).thenReturn(new IvrInboundProviders.Available<>(configuration));
        doAnswer(i->{frozen.set(i.getArgument(0));return null;}).when(repository).freeze(any());
        var identity=new IvrSubjectIdentity.Identity(IvrSubjectIdentity.Status.ACTIVE,subjectId,bindingId,null,null);
        when(subjects.findOrCreate(any(),any())).thenReturn(identity);when(subjects.discover(any(),any())).thenReturn(identity);
        when(repository.tasks(anyString(),anyBoolean())).thenReturn(List.of());
        when(usage.preview(any(),any(),any())).thenReturn(new IvrCallUsageReservation.Preview(IvrCallUsageReservation.Denial.NO_AVAILABLE_ENTITLEMENT,null,0,at));
        return session;
    }
    @Test void replaysFrozenDecisionBeforeEveryMutableEffect(){
        setup(false);var request=invocation(false);var first=service().resolve(request);clearInvocations(repository,subjects,usage,inputs);
        assertThat(service().resolve(request)).isEqualTo(first);
        verify(repository).decision("call");verify(repository,never()).createSession(any(),any(),any(),any(),any());verify(repository,never()).tasks(any(),anyBoolean());verifyNoInteractions(subjects,usage,inputs);
    }
    @Test void rejectsChangedIdentityBeforePayloadDisclosure(){
        setup(false);var request=invocation(false);service().resolve(request);clearInvocations(repository,subjects,usage,inputs);
        var f=request.facts();var changed=new Invocation(request.command(),new IvrInboundProviders.VerifiedFacts(f.observation(),null,null,"87655321",f.nodeId(),f.entryMode(),f.serviceId(),f.callId(),f.protocolVersion(),null),request.traceId());
        assertThatThrownBy(()->service().resolve(changed)).isInstanceOfSatisfying(IvrInboundResolveException.class,e->assertThat(e.code()).isEqualTo(IvrInboundResolveException.Code.SESSION_IDENTITY_MISMATCH));
        verify(repository,never()).freeze(any());verifyNoInteractions(subjects,usage,inputs);
    }
    @Test void selectsAllSevenActionsInSharedPredicateOrder(){
        setup(true);var request=invocation(true);
        when(repository.activation(subjectId)).thenReturn(null);assertThat(service().resolve(request).action()).isEqualTo(Action.GUIDE_ACTIVATION);
        frozen.set(null);when(repository.activation(subjectId)).thenReturn("SUSPENDED");assertThat(service().resolve(request).action()).isEqualTo(Action.REJECT_SUSPENDED);
        frozen.set(null);when(repository.competing(any(),any(),any())).thenReturn(true);assertThat(service().resolve(request).action()).isEqualTo(Action.REJECT_CALL_IN_PROGRESS);
        frozen.set(null);when(repository.competing(any(),any(),any())).thenReturn(false);when(repository.activation(subjectId)).thenReturn("ACTIVE");when(repository.consent(any(),any())).thenReturn(true);
        assertThat(service().resolve(request).action()).isEqualTo(Action.GUIDE_PURCHASE);
        frozen.set(null);when(usage.preview(any(),any(),any())).thenReturn(new IvrCallUsageReservation.Preview(IvrCallUsageReservation.Denial.NONE,UUID.randomUUID(),100,at));assertThat(service().resolve(request).action()).isEqualTo(Action.ENTER_CALLEE);
        frozen.set(null);when(repository.access(any(),any(),any())).thenReturn("TASK_ACCESS_REVOKED");candidate();assertThat(service().resolve(request).action()).isEqualTo(Action.REJECT);
        frozen.set(null);when(repository.access(any(),any(),any())).thenReturn(null);when(repository.claim(any(),any())).thenReturn(true);when(repository.link(any(),any())).thenReturn(true);reserve();assertThat(service().resolve(request).action()).isEqualTo(Action.DIAL_TASK_CALLEE);
    }
    private Candidate candidate(){
        var sealed=(com.onecall.core.ivr.internal.customeroutboundtask.OutboundTaskProviderResult.Available<com.onecall.core.ivr.internal.customeroutboundtask.OutboundTaskPhoneCipher.SealedPhone>)providers.phones().seal("12345645".getBytes(java.nio.charset.StandardCharsets.UTF_8),com.onecall.core.ivr.internal.customeroutboundtask.OutboundTaskPhoneCipher.Purpose.PHONE_NUMBER,com.onecall.core.ivr.internal.customeroutboundtask.OutboundTaskPhoneCipher.DataClass.D06);
        var task=new Candidate(UUID.randomUUID(),"task",bindingId,subjectId,UUID.randomUUID(),null,UUID.randomUUID(),hmac("12345678"),sealed.value().envelope(),"123***45","EVIDENCE_CALL","PENDING",at.plusSeconds(30),null,1);when(repository.tasks(anyString(),anyBoolean())).thenReturn(List.of(task));return task;
    }
    private void ready(){setup(true);candidate();when(repository.activation(subjectId)).thenReturn("ACTIVE");when(repository.consent(any(),any())).thenReturn(true);when(usage.preview(any(),any(),any())).thenReturn(new IvrCallUsageReservation.Preview(IvrCallUsageReservation.Denial.NONE,UUID.randomUUID(),100,at));when(status.createSavepoint()).thenReturn(new Object());}
    private void reserve(){when(usage.reserve(any(),any(),any(),any(),any())).thenReturn(new IvrCallUsageReservation.Reservation(IvrCallUsageReservation.Denial.NONE,UUID.randomUUID(),UUID.randomUUID(),100,30,at,at.plusSeconds(20)));}
    @Test void commitsClaimLinkReservationAndDecisionTogether(){
        ready();when(repository.claim(any(),any())).thenReturn(true);when(repository.link(any(),any())).thenReturn(true);reserve();
        var result=service().resolve(invocation(true));assertThat(result.reservationId()).isNotNull();
        var order=inOrder(repository,subjects,usage,status);order.verify(repository).decision("call");order.verify(subjects).findOrCreate(any(),any());order.verify(status).createSavepoint();order.verify(repository).claim(any(),any());order.verify(repository).link(any(),any());order.verify(usage).reserve(any(),any(),any(),any(),any());order.verify(repository).freeze(any());order.verify(repository).appendClaim(any(),eq("call"),eq(result.reservationId()));order.verify(repository).audit(any(),any(),any());
    }
    @Test void rollsExpectedDenialToSavepointWithoutTaskSwitch(){
        ready();when(repository.claim(any(),any())).thenReturn(true);when(repository.link(any(),any())).thenReturn(false);
        var decision=service().resolve(invocation(true));assertThat(decision.action()).isEqualTo(Action.REJECT);assertThat(decision.reservationId()).isNull();verify(status).rollbackToSavepoint(any());verify(repository,times(1)).claim(any(),any());verify(usage).preview(any(),any(),any());verifyNoMoreInteractions(usage);
    }
    @Test void rollsTechnicalFailureAndBoundsCommitReconciliation(){
        setup(false);doThrow(new IllegalStateException("technical")).when(repository).audit(any(),any(),any());
        assertThatThrownBy(()->service().resolve(invocation(false))).isInstanceOf(IvrInboundResolveException.class);verify(repository,never()).restore(any());verify(status,never()).rollbackToSavepoint(any());
        var writes=mock(TransactionTemplate.class);var reads=mock(TransactionTemplate.class);when(writes.execute(any())).thenThrow(new org.springframework.transaction.TransactionSystemException("unknown commit"));when(reads.execute(any())).thenThrow(IvrInboundResolveException.unavailable());
        var uncertain=new DefaultIvrInboundResolveService(writes,reads,repository,subjects,usage,providers.phones(),providers.numbers(),inputs,codec);
        assertThatThrownBy(()->uncertain.resolve(invocation(false))).isInstanceOf(IvrInboundResolveException.class);verify(writes,times(1)).execute(any());verify(reads,times(1)).execute(any());
    }
}
