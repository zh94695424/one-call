package com.onecall.archtests.container;

import static org.assertj.core.api.Assertions.*;
import static com.onecall.archtests.container.CustomerBusinessNumbersFixture.execute;
import com.onecall.core.ivr.internal.inboundresolve.*;
import com.onecall.core.ivr.internal.inboundresolve.IvrInboundResolveService.*;
import com.onecall.core.entitlement_metering.ivrreservation.IvrCallUsageReservation;
import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;
import org.junit.jupiter.api.Test;

class IvrInboundResolveRollbackIT {
    private void ready(IvrInboundResolveFixture f)throws Exception{f.start();f.seedSubject(true);f.activate("ACTIVE",true);f.entitlement();f.task();}
    private IvrCallUsageReservation denyAfter(IvrCallUsageReservation owner,boolean debit){return new IvrCallUsageReservation(){
        public Preview preview(UUID subject,ApprovedInput input,Witness witness){return owner.preview(subject,input,witness);}
        public Reservation reserve(String call,UUID subject,ApprovedInput input,Preview preview,Witness witness){if(debit)owner.reserve(call,subject,input,preview,witness);return new Reservation(Denial.DATA_INTEGRITY,null,null,0,null,preview.balanceAsOf(),null);}
    };}
    private void noTentativeEffects(IvrInboundResolveFixture f)throws Exception{assertThat(f.scalar("SELECT status FROM ivr.outbound_call_task")).isEqualTo("PENDING");assertThat(f.scalar("SELECT count(*) FROM ivr.call_record WHERE task_id IS NULL")).isEqualTo("1");assertThat(f.scalar("SELECT reserved_units FROM entitlement_metering.entitlement_balance")).isEqualTo("0");assertThat(f.scalar("SELECT count(*) FROM entitlement_metering.usage_reservation")).isEqualTo("0");assertThat(f.scalar("SELECT count(*) FROM ivr.ivr_decision WHERE reservation_id IS NULL AND action<>'DIAL_TASK_CALLEE'")).isEqualTo("1");}
    @Test void preservesPreSavepointCallOnExpectedReserveDenial()throws Exception{try(var f=new IvrInboundResolveFixture()){ready(f);var service=f.customized(r->r,u->denyAfter(u,false),f.providers.decisions());var result=service.resolve(f.invocation("denial",true));assertThat(result.reasonCode()).isEqualTo("DATA_INTEGRITY");noTentativeEffects(f);}}
    @Test void undoesClaimAndReciprocalLinkOnZeroRowLink()throws Exception{try(var f=new IvrInboundResolveFixture()){ready(f);var calls=new AtomicInteger();var service=f.customized(r->IvrInboundResolveFixture.intercept(r,(m,a)->{if(m.getName().equals("link")){calls.incrementAndGet();return false;}return IvrInboundResolveFixture.PASS;}),u->u,f.providers.decisions());assertThat(service.resolve(f.invocation("zero-link",true)).reasonCode()).isEqualTo("TASK_UNAVAILABLE");assertThat(calls.get()).isEqualTo(1);noTentativeEffects(f);}}
    @Test void undoesDebitAndReservationOnExpectedOwnerDenial()throws Exception{try(var f=new IvrInboundResolveFixture()){ready(f);var service=f.customized(r->r,u->denyAfter(u,true),f.providers.decisions());assertThat(service.resolve(f.invocation("after-debit",true)).reservationId()).isNull();noTentativeEffects(f);}}
    @Test void neverSwitchesTaskOrBalanceAfterTentativeFailure()throws Exception {
        try(var f=new IvrInboundResolveFixture()) {
            ready(f);var claims=new AtomicInteger();var service=f.customized(r->IvrInboundResolveFixture.intercept(r,(m,a)->{if(m.getName().equals("claim"))claims.incrementAndGet();return IvrInboundResolveFixture.PASS;}),u->denyAfter(u,true),f.providers.decisions());
            var request=f.invocation("same-task",true);var first=service.resolve(request);String before=f.snapshot();assertThat(service.resolve(request)).isEqualTo(first);assertThat(f.snapshot()).isEqualTo(before);assertThat(claims.get()).isEqualTo(1);noTentativeEffects(f);
        }
        try(var f=new IvrInboundResolveFixture()) {
            ready(f);var source=f.context.getBean("ivrInboundDataSource",javax.sql.DataSource.class);
            var repository=new JooqIvrInboundResolveRepository(source,f.context.getBean("ivrInboundDsl",org.jooq.DSLContext.class),f.login);
            var transaction=f.context.getBean("ivrInboundWriteTransaction",org.springframework.transaction.support.TransactionTemplate.class);
            var owner=f.context.getBean(IvrCallUsageReservation.class);
            var reserved=transaction.execute(status->{var witness=repository.begin(false);var ownerWitness=new IvrCallUsageReservation.Witness(witness.login(),witness.pid(),witness.transactionId());
                var request=f.invocation("owner-reuse",true);var session=repository.createSession(request,f.subject,f.ciphertext(f.caller),f.hmac(f.caller),"prompt");repository.createCall(session,f.ciphertext(f.caller),"123***78",false,null);
                var preview=owner.preview(f.subject,f.approved.authorization(),ownerWitness);var first=owner.reserve("owner-reuse",f.subject,f.approved.authorization(),preview,ownerWitness);
                assertThat(first.denial()).isEqualTo(IvrCallUsageReservation.Denial.NONE);
                assertThat(owner.reserve("owner-reuse",f.subject,f.approved.authorization(),preview,ownerWitness)).isEqualTo(first);
                var different=new IvrCallUsageReservation.ApprovedInput("SOLE_ELIGIBLE","v1",29L,null,java.time.Duration.ofSeconds(20),null);
                assertThat(owner.reserve("owner-reuse",f.subject,different,preview,ownerWitness).denial()).isEqualTo(IvrCallUsageReservation.Denial.DATA_INTEGRITY);
                repository.restore(witness);return first;});
            assertThat(reserved).isNotNull();assertThat(f.scalar("SELECT count(*) FROM entitlement_metering.usage_reservation")).isEqualTo("1");assertThat(f.scalar("SELECT reserved_units FROM entitlement_metering.entitlement_balance")).isEqualTo("30");
        }
    }
    @Test void rollsBackNewSubjectBindingSessionAndCallOnSqlFault()throws Exception{for(boolean trusted:List.of(false,true))try(var f=new IvrInboundResolveFixture()){f.start();String before=f.snapshot();var service=f.customized(r->IvrInboundResolveFixture.intercept(r,(m,a)->{if(m.getName().equals("freeze"))f.context.getBean("ivrInboundDsl",org.jooq.DSLContext.class).execute("SELECT 1/0");return IvrInboundResolveFixture.PASS;}),u->u,f.providers.decisions());assertThatThrownBy(()->service.resolve(f.invocation("sql-fault",trusted))).isInstanceOf(IvrInboundResolveException.class);assertThat(f.snapshot()).isEqualTo(before);}}
    @Test void rollsBackClaimReservationAndDecisionOnCipherFault()throws Exception{try(var f=new IvrInboundResolveFixture()){ready(f);String before=f.snapshot();var broken=new IvrInboundProviders.DecisionCipher(){public IvrInboundProviders.Result<IvrInboundProviders.Envelope> seal(byte[] b,IvrInboundProviders.Purpose p,IvrInboundProviders.DataClass d){return new IvrInboundProviders.Unavailable<>();}public IvrInboundProviders.Result<byte[]> open(IvrInboundProviders.Envelope e,IvrInboundProviders.Purpose p,IvrInboundProviders.DataClass d){return new IvrInboundProviders.Unavailable<>();}};var service=f.customized(r->r,u->u,broken);assertThatThrownBy(()->service.resolve(f.invocation("cipher-fault",true))).isInstanceOf(IvrInboundResolveException.class);assertThat(f.snapshot()).isEqualTo(before);}}
    @Test void rollsBackEverythingOnDecisionOutboxOrAuditFault()throws Exception{for(String operation:List.of("freeze","appendClaim","audit"))try(var f=new IvrInboundResolveFixture()){ready(f);String before=f.snapshot();var service=f.customized(r->IvrInboundResolveFixture.intercept(r,(m,a)->{if(m.getName().equals(operation))throw new IllegalStateException("injected "+operation);return IvrInboundResolveFixture.PASS;}),u->u,f.providers.decisions());assertThatThrownBy(()->service.resolve(f.invocation("append-fault",true))).isInstanceOf(IvrInboundResolveException.class);assertThat(f.snapshot()).isEqualTo(before);}}
    @Test void rollsBackTimeoutAndRestorationFailureWithoutPoolLeak()throws Exception{for(String operation:List.of("restore","time"))try(var f=new IvrInboundResolveFixture()){f.start();String before=f.snapshot();var service=f.customized(r->IvrInboundResolveFixture.intercept(r,(m,a)->{if(m.getName().equals(operation)){if(operation.equals("time"))f.context.getBean("ivrInboundDsl",org.jooq.DSLContext.class).fetch("SELECT pg_sleep(3)");throw new org.jooq.exception.DataAccessException("injected restoration failure");}return IvrInboundResolveFixture.PASS;}),u->u,f.providers.decisions());assertThatThrownBy(()->service.resolve(f.invocation("restore-fault",false))).isInstanceOf(IvrInboundResolveException.class);assertThat(f.snapshot()).isEqualTo(before);assertThat(f.service().resolve(f.invocation("pool-reuse",false)).reasonCode()).isEqualTo("CALLER_UNTRUSTED");}
        try(var f=new IvrInboundResolveFixture()) {
            f.start();
            for(String[] drift:List.of(
                new String[]{"REVOKE entitlement_metering_role FROM ","GRANT entitlement_metering_role TO "," WITH ADMIN FALSE, INHERIT FALSE, SET TRUE"},
                new String[]{"GRANT activation_consent_role TO ","REVOKE activation_consent_role FROM ",""},
                new String[]{"GRANT ivr_role TO ","GRANT ivr_role TO "," WITH ADMIN FALSE, INHERIT FALSE, SET TRUE"},
                new String[]{"ALTER ROLE ","ALTER ROLE ",""})) {
                String before=f.snapshot();
                boolean attribute=drift[0].equals("ALTER ROLE ");
                try(var c=f.database.admin()){execute(c,drift[0]+f.login+(attribute?" INHERIT":drift[0].equals("GRANT ivr_role TO ")?" WITH ADMIN TRUE, INHERIT FALSE, SET TRUE":""));}
                try {
                    assertThatThrownBy(()->f.service().resolve(f.invocation("credential-drift",false))).isInstanceOf(IvrInboundResolveException.class);
                    assertThat(f.snapshot()).isEqualTo(before);
                    assertThatThrownBy(f::restart).isInstanceOf(RuntimeException.class);
                } finally {try(var c=f.database.admin()){execute(c,drift[1]+f.login+(attribute?" NOINHERIT":drift[2]));}f.restart();}
            }
        }
    }
    @Test void preservesCurrentUnknownAndConfirmedSessionOnRefusal()throws Exception{try(var f=new IvrInboundResolveFixture()){f.start();f.seedSubject(false);UUID session=UUID.randomUUID();try(var c=f.database.admin()){
        execute(c,"INSERT INTO ivr.inbound_session(id,call_id,subject_id,trusted_caller,caller_ciphertext,caller_number_hmac,caller_masked,access_number_masked,node_id,protocol_version,prompt_version,status,confirmed_subject_id,confirmed_at) VALUES (?,'unknown',?,true,?,?,'123***78',?,'node','v1','prompt','CONFIRMED',?,clock_timestamp())",session,f.subject,f.ciphertext(f.caller),f.hmac(f.caller),IvrInboundResolveSemantics.mask(f.access),f.subject);
        execute(c,"INSERT INTO ivr.call_record(id,call_id,session_id,subject_id,caller_ciphertext,caller_number_hmac,caller_masked,access_number_masked,status,node_id,protocol_version) VALUES (?,'unknown',?,?,?,?,'123***78',?,'UNKNOWN','node','v1')",UUID.randomUUID(),session,f.subject,f.ciphertext(f.caller),f.hmac(f.caller),IvrInboundResolveSemantics.mask(f.access));
        }assertThat(f.service().resolve(f.invocation("unknown",true)).reasonCode()).isEqualTo("CALL_STATE_UNRESOLVED");assertThat(f.scalar("SELECT status FROM ivr.call_record")).isEqualTo("UNKNOWN");assertThat(f.scalar("SELECT status FROM ivr.inbound_session")).isEqualTo("CONFIRMED");}}
    @Test void reconcilesLostCommittedResponseWithoutSecondMutation()throws Exception{try(var f=new IvrInboundResolveFixture()){ready(f);var source=f.context.getBean("ivrInboundDataSource",javax.sql.DataSource.class);var write=f.context.getBean("ivrInboundWriteTransaction",org.springframework.transaction.support.TransactionTemplate.class);var reads=f.context.getBean("ivrInboundReadTransaction",org.springframework.transaction.support.TransactionTemplate.class);var attempts=new AtomicInteger();
        var lost=new org.springframework.transaction.support.TransactionTemplate(){@Override public <T>T execute(org.springframework.transaction.support.TransactionCallback<T> callback){attempts.incrementAndGet();write.execute(callback);throw new org.springframework.transaction.TransactionSystemException("lost committed acknowledgement");}};
        var service=new DefaultIvrInboundResolveService(lost,reads,new JooqIvrInboundResolveRepository(source,f.context.getBean("ivrInboundDsl",org.jooq.DSLContext.class),f.login),f.context.getBean(com.onecall.core.subject_number.ivrinbound.IvrSubjectIdentity.class),f.context.getBean(IvrCallUsageReservation.class),f.providers.phones(),f.providers.numbers(),()->new IvrInboundProviders.Available<>(f.approved),new IvrInboundDecisionCodec(f.providers.decisions()));
        var request=f.invocation("uncertain",true);var result=service.resolve(request);assertThat(result.action()).isEqualTo(Action.DIAL_TASK_CALLEE);assertThat(attempts.get()).isEqualTo(1);String before=f.snapshot();assertThat(f.service().resolve(request)).isEqualTo(result);assertThat(f.snapshot()).isEqualTo(before);assertThat(f.scalar("SELECT count(*) FROM entitlement_metering.usage_reservation")).isEqualTo("1");}}
}
