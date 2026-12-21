package com.onecall.archtests.container;

import static org.assertj.core.api.Assertions.*;
import static com.onecall.archtests.container.CustomerBusinessNumbersFixture.execute;
import static com.onecall.archtests.container.CustomerBusinessNumbersFixture.one;
import com.onecall.core.ivr.internal.inboundresolve.*;
import com.onecall.core.ivr.internal.inboundresolve.IvrInboundResolveService.*;
import java.sql.Connection;
import java.util.*;
import java.util.concurrent.*;
import org.junit.jupiter.api.Test;

class IvrInboundResolveConcurrencyIT {
    private List<Object> race(IvrInboundResolveFixture f,Invocation a,Invocation b)throws Exception{
        var barrier=new CyclicBarrier(2);var starts=new java.util.concurrent.atomic.AtomicInteger();var service=f.customized(r->IvrInboundResolveFixture.intercept(r,(m,args)->{if(m.getName().equals("begin")&&starts.getAndIncrement()<2){try{barrier.await(5,TimeUnit.SECONDS);}catch(Exception e){throw new IllegalStateException(e);}}return IvrInboundResolveFixture.PASS;}),u->u,f.providers.decisions());
        try(var executor=Executors.newFixedThreadPool(2)){
            var first=executor.submit(()->outcome(service,a));var second=executor.submit(()->outcome(service,b));return List.of(first.get(10,TimeUnit.SECONDS),second.get(10,TimeUnit.SECONDS));
        }
    }
    private Object outcome(IvrInboundResolveService service,Invocation request){try{return service.resolve(request);}catch(IvrInboundResolveException denied){return denied.code();}}
    private void ready(IvrInboundResolveFixture f)throws Exception{f.start();f.seedSubject(true);f.activate("ACTIVE",true);f.entitlement();f.task();}
    @Test void serializesSameCallSameIdentityToOneDecision()throws Exception{for(boolean trusted:List.of(false,true))try(var f=new IvrInboundResolveFixture()){f.start();var request=f.invocation("same",trusted);var results=race(f,request,request);assertThat(results.getFirst()).isInstanceOf(Decision.class);assertThat(results.getLast()).isEqualTo(results.getFirst());assertThat(f.scalar("SELECT count(*) FROM ivr.ivr_decision")).isEqualTo("1");assertThat(f.scalar("SELECT count(*) FROM ivr.call_record")).isEqualTo("1");}}
    @Test void rejectsConcurrentSameCallDifferentIdentity()throws Exception{for(boolean trustedFirst:List.of(false,true))try(var f=new IvrInboundResolveFixture()){f.start();var first=f.invocation("identity-race",trustedFirst);var second=f.invocation("identity-race",!trustedFirst);var results=race(f,first,second);assertThat(results.stream().filter(Decision.class::isInstance).count()).isEqualTo(1);assertThat(results).contains(IvrInboundResolveException.Code.SESSION_IDENTITY_MISMATCH);assertThat(f.scalar("SELECT count(*) FROM ivr.ivr_decision")).isEqualTo("1");assertThat(f.scalar("SELECT count(*) FROM ivr.inbound_session s JOIN ivr.call_record c ON c.session_id=s.id WHERE s.call_id=c.call_id AND s.trusted_caller=(c.caller_number_hmac IS NOT NULL)")).isEqualTo("1");}}
    @Test void allowsOnlyOneCallToClaimOneTask()throws Exception{try(var f=new IvrInboundResolveFixture()){ready(f);var results=race(f,f.invocation("first",true),f.invocation("second",true));assertThat(results.stream().filter(x->x instanceof Decision d&&d.action()==Action.DIAL_TASK_CALLEE).count()).isEqualTo(1);assertThat(f.scalar("SELECT count(*) FROM entitlement_metering.usage_reservation")).isEqualTo("1");assertThat(f.scalar("SELECT reserved_units FROM entitlement_metering.entitlement_balance")).isEqualTo("30");}}
    @Test void serializesResolveAgainstTaskCancellation()throws Exception{taskWriterOrders("CANCELLED","TASK_CANCELLED");}
    @Test void serializesResolveAgainstTaskReplacement()throws Exception{taskWriterOrders("REPLACED","TASK_REPLACED");}
    private void taskWriterOrders(String status,String reason)throws Exception {
        for(boolean writerFirst:List.of(true,false))try(var f=new IvrInboundResolveFixture()) {
            ready(f);var request=f.invocation("task-order",true);
            if(writerFirst)try(var c=f.database.admin()) {
                c.setAutoCommit(false);execute(c,"SELECT pg_advisory_xact_lock(hashtextextended(?,0))","ivr.caller:"+f.hmac(f.caller));
                execute(c,"UPDATE ivr.outbound_call_task SET status=?,reason_code=?,terminal_at=clock_timestamp(),updated_at=clock_timestamp(),revision=revision+1 WHERE status='PENDING'",status,reason);
                assertThat(releaseAfterObservedWait(f,c,"task-order").action()).isEqualTo(Action.ENTER_CALLEE);
                assertThat(f.scalar("SELECT status FROM ivr.outbound_call_task")).isEqualTo(status);
                assertThat(f.scalar("SELECT count(*) FROM entitlement_metering.usage_reservation")).isEqualTo("0");
            } else {
                var frozen=f.service().resolve(request);assertThat(frozen.action()).isEqualTo(Action.DIAL_TASK_CALLEE);
                try(var c=f.database.admin()){c.setAutoCommit(false);execute(c,"SELECT pg_advisory_xact_lock(hashtextextended(?,0))","ivr.caller:"+f.hmac(f.caller));
                    assertThat(executeUpdate(c,"UPDATE ivr.outbound_call_task SET status=?,reason_code=?,terminal_at=clock_timestamp(),updated_at=clock_timestamp(),revision=revision+1 WHERE status='PENDING'",status,reason)).isZero();c.commit();}
                String before=f.snapshot();assertThat(f.service().resolve(request)).isEqualTo(frozen);assertThat(f.snapshot()).isEqualTo(before);
            }
        }
    }
    private int executeUpdate(Connection c,String sql,Object...args)throws Exception {try(var statement=c.prepareStatement(sql)){for(int i=0;i<args.length;i++)statement.setObject(i+1,args[i]);return statement.executeUpdate();}}
    @Test void observesBothActivationSuspensionSerialOrders()throws Exception {
        for(boolean writerFirst:List.of(true,false))try(var f=new IvrInboundResolveFixture()) {
            f.start();f.seedSubject(true);f.activate("ACTIVE",true);f.entitlement();var request=f.invocation("suspension",true);
            if(writerFirst)try(var c=f.database.admin()) {c.setAutoCommit(false);execute(c,"SELECT pg_advisory_xact_lock(hashtextextended(?,0))","subject_number.subject:"+f.subject);
                execute(c,"UPDATE activation_consent.service_activation SET status='SUSPENDED',revision=revision+1,updated_at=clock_timestamp() WHERE subject_id=?",f.subject);
                assertThat(releaseAfterObservedWait(f,c,"suspension").action()).isEqualTo(Action.REJECT_SUSPENDED);
            } else {var frozen=f.service().resolve(request);assertThat(frozen.action()).isEqualTo(Action.ENTER_CALLEE);
                try(var c=f.database.admin()){c.setAutoCommit(false);execute(c,"SELECT pg_advisory_xact_lock(hashtextextended(?,0))","subject_number.subject:"+f.subject);execute(c,"UPDATE activation_consent.service_activation SET status='SUSPENDED',revision=revision+1,updated_at=clock_timestamp() WHERE subject_id=?",f.subject);c.commit();}
                String before=f.snapshot();assertThat(f.service().resolve(request)).isEqualTo(frozen);assertThat(f.snapshot()).isEqualTo(before);}
        }
    }
    @Test void observesBothMembershipAndAccountRevocationOrders()throws Exception {
        for(String kind:List.of("account","membership","organization"))for(boolean writerFirst:List.of(true,false))try(var f=new IvrInboundResolveFixture()) {
            f.start();if(kind.equals("account"))f.seedSubject(true);else f.seedWorkspace();f.activate("ACTIVE",true);f.entitlement();f.task();
            String namespace=kind.equals("account")?"customer_iam.account:"+f.account:kind.equals("membership")?"organization_access.membership:"+f.workspace+":"+f.account:"organization_access.organization:"+f.workspace;
            String sql=kind.equals("account")?"UPDATE customer_iam.customer_account SET status='DISABLED',revision=revision+1 WHERE id=?":kind.equals("membership")?"UPDATE organization_access.organization_membership SET status='REVOKED',revision=revision+1 WHERE organization_id=?":"UPDATE organization_access.organization SET status='DISABLED',revision=revision+1 WHERE id=?";
            Object id=kind.equals("account")?f.account:f.workspace;var request=f.invocation("authority",true);
            if(writerFirst)try(var c=f.database.admin()){c.setAutoCommit(false);execute(c,"SELECT pg_advisory_xact_lock(hashtextextended(?,0))",namespace);execute(c,sql,id);
                assertThat(releaseAfterObservedWait(f,c,"authority").reasonCode()).isEqualTo(kind.equals("account")?"ACCOUNT_DISABLED":kind.equals("membership")?"WORKSPACE_ACCESS_REVOKED":"ORGANIZATION_INACTIVE");
                assertThat(f.scalar("SELECT count(*) FROM entitlement_metering.usage_reservation")).isEqualTo("0");
            } else {var frozen=f.service().resolve(request);assertThat(frozen.action()).isEqualTo(Action.DIAL_TASK_CALLEE);
                try(var c=f.database.admin()){c.setAutoCommit(false);execute(c,"SELECT pg_advisory_xact_lock(hashtextextended(?,0))",namespace);execute(c,sql,id);c.commit();}
                String before=f.snapshot();assertThat(f.service().resolve(request)).isEqualTo(frozen);assertThat(f.snapshot()).isEqualTo(before);}
        }
    }
    @Test void excludesOtherActiveAndUnknownCallAcrossSubjects()throws Exception {
        for(String status:List.of("ACTIVE","UNKNOWN"))for(boolean sameCaller:List.of(true,false))try(var f=new IvrInboundResolveFixture()) {
            f.start();f.seedSubject(false);UUID other=UUID.randomUUID(),otherSubject=sameCaller?UUID.randomUUID():f.subject;String otherCaller=sameCaller?f.caller:"12355678";
            try(var c=f.database.admin()) {
                if(sameCaller)execute(c,"INSERT INTO subject_number.business_subject(id,source) VALUES (?,'IVR')",otherSubject);
                execute(c,"INSERT INTO ivr.inbound_session(id,call_id,subject_id,trusted_caller,caller_ciphertext,caller_number_hmac,caller_masked,access_number_masked,node_id,protocol_version,prompt_version) VALUES (?,'other',?,true,?,?,'123***78',?,'node','v1','prompt')",other,otherSubject,f.ciphertext(otherCaller),f.hmac(otherCaller),IvrInboundResolveSemantics.mask(f.access));
                execute(c,"INSERT INTO ivr.call_record(id,call_id,session_id,subject_id,caller_ciphertext,caller_number_hmac,caller_masked,access_number_masked,status,node_id,protocol_version) VALUES (?,'other',?,?,?,?,'123***78',?,?,'node','v1')",UUID.randomUUID(),other,otherSubject,f.ciphertext(otherCaller),f.hmac(otherCaller),IvrInboundResolveSemantics.mask(f.access),status);
            }
            var result=f.service().resolve(f.invocation("current",true));assertThat(result.action()).isEqualTo(Action.REJECT_CALL_IN_PROGRESS);assertThat(f.scalar("SELECT status FROM ivr.call_record WHERE call_id='other'")).isEqualTo(status);assertThat(f.scalar("SELECT status FROM ivr.call_record WHERE call_id='current'")).isEqualTo("REJECTED");
        }
    }
    @Test void resamplesExpiryAfterCallerAndTaskLockWaits()throws Exception {
        for(boolean callerLock:List.of(true,false))try(var f=new IvrInboundResolveFixture()) {
            f.start();f.seedSubject(true);f.activate("ACTIVE",true);f.entitlement();
            try(var c=f.database.admin()) {
                c.setAutoCommit(false);
                if(callerLock)execute(c,"SELECT pg_advisory_xact_lock(hashtextextended(?,0))","ivr.caller:"+f.hmac(f.caller));
                f.task(180L);
                if(!callerLock)execute(c,"SELECT id FROM ivr.outbound_call_task FOR UPDATE");
                assertThat(one(c,"SELECT (expires_at>clock_timestamp())::text FROM ivr.outbound_call_task")).isEqualTo("true");
                var result=releaseAfterObservedWait(f,c,"expired-after-wait");
                assertThat(result.reasonCode()).isEqualTo("TASK_EXPIRED");assertThat(f.scalar("SELECT status FROM ivr.outbound_call_task")).isEqualTo("EXPIRED");
                assertThat(f.scalar("SELECT count(*) FROM entitlement_metering.usage_reservation")).isEqualTo("0");
            }
        }
    }
    @Test void reusesUniqueBindingWinnerWithoutOrphanSubject()throws Exception{try(var f=new IvrInboundResolveFixture()){f.start();var results=race(f,f.invocation("binding-a",true),f.invocation("binding-b",true));assertThat(results).allMatch(x->x instanceof Decision);assertThat(f.scalar("SELECT count(*) FROM subject_number.business_subject")).isEqualTo("1");assertThat(f.scalar("SELECT count(*) FROM subject_number.caller_number_binding WHERE status='ACTIVE'")).isEqualTo("1");assertThat(f.scalar("SELECT count(*) FROM ivr.ivr_decision")).isEqualTo("2");}}
    private Decision releaseAfterObservedWait(IvrInboundResolveFixture f,Connection holder,String call)throws Exception{
        try(var executor=Executors.newSingleThreadExecutor()){
            var result=executor.submit(()->f.service().resolve(f.invocation(call,true)));boolean waiting=false;long deadline=System.nanoTime()+TimeUnit.SECONDS.toNanos(2);
            try(var observer=f.database.admin()){
                while(System.nanoTime()<deadline&&!result.isDone()){
                    if("t".equals(one(observer,"SELECT EXISTS(SELECT 1 FROM pg_locks l JOIN pg_stat_activity a ON a.pid=l.pid WHERE a.usename='"+f.login+"' AND NOT l.granted)::text"))||"true".equals(one(observer,"SELECT EXISTS(SELECT 1 FROM pg_locks l JOIN pg_stat_activity a ON a.pid=l.pid WHERE a.usename='"+f.login+"' AND NOT l.granted)::text"))){waiting=true;break;}
                    Thread.onSpinWait();
                }
                assertThat(waiting).as("observed PostgreSQL waiter before release").isTrue();
                if(call.equals("expired-after-wait")) {
                    assertThat(one(observer,"SELECT (expires_at>clock_timestamp())::text FROM ivr.outbound_call_task")).as("live task when PostgreSQL begins waiting").isEqualTo("true");
                    long expiryDeadline=System.nanoTime()+TimeUnit.MILLISECONDS.toNanos(220);
                    while(!"true".equals(one(observer,"SELECT (expires_at<=clock_timestamp())::text FROM ivr.outbound_call_task"))) {
                        if(System.nanoTime()>expiryDeadline)throw new AssertionError("task did not cross database deadline within lock budget");Thread.onSpinWait();
                    }
                }
                holder.commit();return result.get(5,TimeUnit.SECONDS);
            }finally{holder.rollback();}
        }
    }
}
