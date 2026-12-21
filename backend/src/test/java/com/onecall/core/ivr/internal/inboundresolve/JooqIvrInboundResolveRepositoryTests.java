package com.onecall.core.ivr.internal.inboundresolve;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;
import java.nio.file.*;
import java.time.Instant;
import java.util.*;
import org.jooq.DSLContext;
import org.jooq.SQLDialect;
import org.jooq.impl.DSL;
import org.junit.jupiter.api.Test;

class JooqIvrInboundResolveRepositoryTests {
    private String source()throws Exception{return Files.readString(Path.of("src/main/java/com/onecall/core/ivr/internal/inboundresolve/JooqIvrInboundResolveRepository.java"));}
    private final DSLContext dsl=mock(DSLContext.class);
    private final JooqIvrInboundResolveRepository repository=new JooqIvrInboundResolveRepository(mock(javax.sql.DataSource.class),dsl,"runtime");
    private IvrInboundResolveRepository.Candidate candidate(){return new IvrInboundResolveRepository.Candidate(UUID.randomUUID(),"task",UUID.randomUUID(),UUID.randomUUID(),UUID.randomUUID(),null,UUID.randomUUID(),"a".repeat(64),"v1.fixture.cipher","123***45","EVIDENCE_CALL","PENDING",Instant.parse("2026-12-18T00:00:00Z"),null,1);}
    private IvrInboundResolveRepository.Call call(){return new IvrInboundResolveRepository.Call(UUID.randomUUID(),"call",UUID.randomUUID(),UUID.randomUUID(),"a".repeat(64),"123***45","node","v1","ACTIVE",null,null,1,false);}
    @Test void usesPreparedExactGrantedColumnQueries()throws Exception{
        assertThat(source()).doesNotContain("SELECT *","FOR SHARE","INSERT INTO subject_number","UPDATE entitlement_metering","INSERT INTO platform","INSERT INTO audit");
        assertThat(source()).contains("purpose='INBOUND_RESOLVE'","source_event_domain,source_event_id","NULL,NULL","rejected ? \"REJECTED\" : \"ACTIVE\"");
        doReturn(DSL.using(SQLDialect.POSTGRES).newResult(DSL.field("id",UUID.class))).when(dsl).fetch(anyString(),any(Object[].class));
        assertThat(repository.decision("untrusted' OR TRUE")).isEmpty();
        var query=org.mockito.ArgumentCaptor.forClass(String.class);var args=org.mockito.ArgumentCaptor.forClass(Object[].class);
        verify(dsl).fetch(query.capture(),args.capture());assertThat(query.getValue()).doesNotContain("untrusted").contains("call_id=?");assertThat(args.getValue()).containsExactly("untrusted' OR TRUE");
    }
    @Test void takesFrozenAdvisoryAndOwnerRowLockOrder()throws Exception{
        String service=Files.readString(Path.of("src/main/java/com/onecall/core/ivr/internal/inboundresolve/DefaultIvrInboundResolveService.java"));
        assertThat(service.indexOf("repository.lock(\"ivr.caller:")).isLessThan(service.indexOf("repository.decision("));
        assertThat(service.indexOf("repository.decision(")).isLessThan(service.indexOf("subjects.findOrCreate("));
        assertThat(service.indexOf("lockAccess(discovered)")).isLessThan(service.indexOf("repository.tasks(caller, true)"));
        assertThat(service).contains("organization_access.membership:","customer_iam.account:");
        assertThat(source()).contains("pg_advisory_xact_lock(pg_catalog.hashtextextended(?,0))","FOR UPDATE");
    }
    @Test void samplesClockAfterWaitAndConditionsClaimAtDeadline(){
        when(dsl.execute(anyString(),any(Object[].class))).thenReturn(1);assertThat(repository.claim(candidate(),call())).isTrue();
        var query=org.mockito.ArgumentCaptor.forClass(String.class);verify(dsl).execute(query.capture(),any(Object[].class));
        assertThat(query.getValue()).contains("clock_timestamp()","MATERIALIZED","task.expires_at>decision.at","task.revision=?","task.status='PENDING'","task.claimed_call_id IS NULL","task.owner_account_id IS NOT DISTINCT FROM ?::uuid").doesNotContain("SET expires_at","ttl_seconds=");
    }
    @Test void linksTaskThenCurrentCallUnderExistingGuards()throws Exception{
        when(dsl.execute(anyString(),any(Object[].class))).thenReturn(0);assertThat(repository.link(candidate(),call())).isFalse();
        var query=org.mockito.ArgumentCaptor.forClass(String.class);verify(dsl).execute(query.capture(),any(Object[].class));
        assertThat(query.getValue()).contains("task_id IS NULL AND status='ACTIVE'","claimed_call_id=?","revision=?","session_id=?");
        String service=Files.readString(Path.of("src/main/java/com/onecall/core/ivr/internal/inboundresolve/DefaultIvrInboundResolveService.java"));assertThat(service).contains("repository.claim(candidate, call) && repository.link(candidate, call)");
    }
    @Test void verifiesWitnessAndLiteralRoleRestoration()throws Exception{
        assertThatThrownBy(()->repository.begin(false)).isInstanceOf(IvrInboundResolveException.class);
        assertThat(source()).contains("validateIdentity(dsl, username)","SET LOCAL ROLE ivr_role","SET LOCAL ROLE NONE","enlisted.get() != connection()","witness.pid()","witness.transactionId()","setRollbackOnly()");
    }
    @Test void appendsOnlyRegisteredClaimFactAndSafeDecisionAudit()throws Exception{
        assertThat(source()).contains("platform.outbox_append('IVR_EVENT'","'OUTBOUND_CALL_TASK'","'TASK_CLAIMED'","audit.append_fact(?::timestamptz,'SERVICE',?,'IVR_INBOUND_RESOLVE','IVR_DECISION'","payload.put(\"reservationId\"");
        String appends=source().substring(source().indexOf("@Override public void appendClaim"));
        assertThat(appends).doesNotContain("calleeNumber","calleeCiphertext","callerHmac","accessNumberHmac");
    }
}
