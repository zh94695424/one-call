package com.onecall.archtests.container;

import static org.assertj.core.api.Assertions.*;
import static com.onecall.archtests.container.CustomerBusinessNumbersFixture.execute;
import static com.onecall.archtests.container.CustomerBusinessNumbersFixture.one;
import com.onecall.archtests.support.TrustedIvrTestProviders;
import com.onecall.core.ivr.internal.inboundresolve.*;
import com.onecall.core.subject_number.internal.ivrinbound.*;
import com.onecall.core.entitlement_metering.internal.ivrreservation.*;
import com.onecall.core.entitlement_metering.ivrreservation.IvrCallUsageReservation;
import com.onecall.core.ivr.internal.customeroutboundtask.OutboundTaskPhoneCipher;
import com.onecall.core.ivr.internal.customeroutboundtask.OutboundTaskProviderResult;
import java.sql.*;
import java.time.*;
import java.util.*;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;
import org.springframework.core.env.MapPropertySource;

final class IvrInboundResolveFixture implements AutoCloseable {
    final CustomerBusinessNumbersFixture database=new CustomerBusinessNumbersFixture();
    final TrustedIvrTestProviders providers=new TrustedIvrTestProviders();
    final String login="pa51_inbound", password=UUID.randomUUID().toString();
    final UUID subject=UUID.randomUUID(),binding=UUID.randomUUID(),account=UUID.randomUUID(),serviceId=UUID.randomUUID();
    final String caller="12345678",access="87654321";
    UUID workspace;
    AnnotationConfigApplicationContext context;
    IvrInboundProviders.ApprovedConfiguration approved=new IvrInboundProviders.ApprovedConfiguration("prompt","policy","v1","WEB",new IvrCallUsageReservation.ApprovedInput("SOLE_ELIGIBLE","v1",30L,null,Duration.ofSeconds(20),null));
    @org.springframework.context.annotation.Configuration(proxyBeanMethods=false)
    @org.springframework.transaction.annotation.EnableTransactionManagement
    static class Transactions { }
    void start()throws Exception {
        database.start("024");database.provision();
        try(var c=database.admin()){
            assertThat(one(c,"SHOW server_version_num")).startsWith("16");
            execute(c,"CREATE ROLE "+login+" LOGIN NOINHERIT NOSUPERUSER NOCREATEDB NOCREATEROLE NOREPLICATION NOBYPASSRLS PASSWORD '"+password+"'");
            for(String role:List.of("ivr_role","subject_number_role","entitlement_metering_role","activation_consent_role"))execute(c,"GRANT "+role+" TO "+login+" WITH ADMIN FALSE, INHERIT FALSE, SET TRUE");
        }
        restart();
    }
    void restart(){
        if(context!=null)context.close();context=new AnnotationConfigApplicationContext();context.getEnvironment().setActiveProfiles("persistence");
        context.getEnvironment().getPropertySources().addFirst(new MapPropertySource("fixture",Map.of("onecall.ivr-inbound.enabled","true","onecall.ivr-inbound.datasource.url",database.url,"onecall.ivr-inbound.datasource.username",login,"onecall.ivr-inbound.datasource.password",password)));
        context.registerBean(OutboundTaskPhoneCipher.class,providers::phones);context.registerBean(IvrInboundProviders.NumberIndex.class,providers::numbers);
        context.registerBean(IvrInboundProviders.DecisionCipher.class,providers::decisions);context.registerBean(IvrInboundProviders.ApprovedInputs.class,()->()->new IvrInboundProviders.Available<>(approved));
        context.register(Transactions.class,IvrInboundPersistenceConfiguration.class,IvrSubjectIdentityConfiguration.class,IvrCallUsageReservationConfiguration.class);
        context.refresh();
        context.getBean("ivrInboundDsl",org.jooq.DSLContext.class).configuration().set(new org.jooq.impl.DefaultExecuteListener() {
            @Override public void exception(org.jooq.ExecuteContext execution) { repositoryFailure.compareAndSet(null,execution.exception()); }
        });
    }
    IvrInboundResolveService service(){return context.getBean(IvrInboundResolveService.class);}
    @org.springframework.context.annotation.Configuration(proxyBeanMethods=false)
    @org.springframework.boot.autoconfigure.EnableAutoConfiguration
    @org.springframework.context.annotation.Import({com.onecall.core.ivr.internal.web.IvrWebConfiguration.class,
        com.onecall.core.ivr.internal.web.IvrInboundResolveController.class,com.onecall.core.customer_iam.internal.web.CustomerWebConfiguration.class})
    static class HttpApplication { }
    tools.jackson.databind.JsonNode httpResolve(IvrInboundResolveService.Invocation request)throws Exception {
        try(var web=new org.springframework.boot.builder.SpringApplicationBuilder(HttpApplication.class)
                .web(org.springframework.boot.WebApplicationType.SERVLET).profiles("web").properties("server.port=0","spring.main.banner-mode=off")
                .initializers(application->{var beans=(org.springframework.context.support.GenericApplicationContext)application;
                    beans.registerBean(IvrInboundResolveService.class,this::service);
                    beans.registerBean(IvrInboundProviders.TrustedIngressVerifier.class,()->(transport,body)->{
                        if(body==null||!new com.onecall.core.ivr.internal.web.IvrInboundResolveJsonBinder().bind(body).equals(request.command()))return new IvrInboundProviders.Denied<>(IvrInboundResolveException.Code.UNAUTHENTICATED);
                        return new IvrInboundProviders.Available<>(request.facts());
                    });}).run()) {
            int port=((org.springframework.boot.web.server.context.WebServerApplicationContext)web).getWebServer().getPort();
            var wire=new java.util.LinkedHashMap<String,Object>();wire.put("callId",request.command().callId());wire.put("purpose",request.command().purpose());wire.put("protocolVersion",request.command().protocolVersion());
            if(request.command().promptVersion()!=null)wire.put("promptVersion",request.command().promptVersion());
            var json=tools.jackson.databind.json.JsonMapper.builder().build();
            var http=java.net.http.HttpRequest.newBuilder(java.net.URI.create("http://127.0.0.1:"+port+"/api/v1/ivr/inbound/resolve"))
                .header("Content-Type","application/json").header("X-ONECALL-SIGNATURE","disposable-test-proof")
                .header("X-ONECALL-TIMESTAMP","fixture-timestamp").header("X-ONECALL-NONCE",UUID.randomUUID().toString())
                .POST(java.net.http.HttpRequest.BodyPublishers.ofString(json.writeValueAsString(wire))).build();
            var response=java.net.http.HttpClient.newHttpClient().send(http,java.net.http.HttpResponse.BodyHandlers.ofString());
            assertThat(response.statusCode()).as(response.body()).isEqualTo(200);
            assertThat(response.headers().firstValue("Cache-Control")).contains("no-store");
            return json.readTree(response.body());
        }
    }

    final java.util.concurrent.atomic.AtomicReference<Throwable> repositoryFailure=new java.util.concurrent.atomic.AtomicReference<>();
    IvrInboundResolveService tracedService(){return customized(r->(IvrInboundResolveRepository)java.lang.reflect.Proxy.newProxyInstance(IvrInboundResolveRepository.class.getClassLoader(),new Class<?>[]{IvrInboundResolveRepository.class},(p,m,a)->{try{return m.invoke(r,a);}catch(java.lang.reflect.InvocationTargetException failure){repositoryFailure.set(failure.getCause());throw failure.getCause();}}),u->u,providers.decisions());}

    IvrInboundResolveService customized(java.util.function.UnaryOperator<IvrInboundResolveRepository> repositories,
            java.util.function.UnaryOperator<IvrCallUsageReservation> usages, IvrInboundProviders.DecisionCipher cipher) {
        var source=context.getBean("ivrInboundDataSource",javax.sql.DataSource.class);
        var repository=new JooqIvrInboundResolveRepository(source,context.getBean("ivrInboundDsl",org.jooq.DSLContext.class),login);
        return new DefaultIvrInboundResolveService(context.getBean("ivrInboundWriteTransaction",org.springframework.transaction.support.TransactionTemplate.class),
                context.getBean("ivrInboundReadTransaction",org.springframework.transaction.support.TransactionTemplate.class),repositories.apply(repository),
                context.getBean(com.onecall.core.subject_number.ivrinbound.IvrSubjectIdentity.class),usages.apply(context.getBean(IvrCallUsageReservation.class)),
                providers.phones(),providers.numbers(),()->new IvrInboundProviders.Available<>(approved),new IvrInboundDecisionCodec(cipher));
    }
    static IvrInboundResolveRepository intercept(IvrInboundResolveRepository delegate, java.util.function.BiFunction<java.lang.reflect.Method,Object[],Object> interception) {
        return (IvrInboundResolveRepository)java.lang.reflect.Proxy.newProxyInstance(IvrInboundResolveRepository.class.getClassLoader(),new Class<?>[]{IvrInboundResolveRepository.class},(proxy,method,args)->{
            Object override=interception.apply(method,args);if(override!=PASS)return override;
            try{return method.invoke(delegate,args);}catch(java.lang.reflect.InvocationTargetException failure){throw failure.getCause();}
        });
    }
    static final Object PASS=new Object();

    IvrInboundResolveService.Invocation invocation(String call,boolean trusted){return new IvrInboundResolveService.Invocation(new IvrInboundResolveService.Command(call,"INBOUND_RESOLVE","v1",null),new IvrInboundProviders.VerifiedFacts(trusted?IvrInboundProviders.CallerObservation.TRUSTED:IvrInboundProviders.CallerObservation.VERIFIED_CALLERLESS,trusted?caller:null,trusted?"MOBILE":null,access,"node","INBOUND",serviceId,call,"v1",null),UUID.randomUUID());}
    String hmac(String number){return IvrInboundProviders.required(providers.numbers().hmac(number));}
    String ciphertext(String number){return ((OutboundTaskProviderResult.Available<OutboundTaskPhoneCipher.SealedPhone>)providers.phones().seal(number.getBytes(java.nio.charset.StandardCharsets.UTF_8),OutboundTaskPhoneCipher.Purpose.PHONE_NUMBER,OutboundTaskPhoneCipher.DataClass.D06)).value().envelope();}
    void seedSubject(boolean owned)throws Exception{try(var c=database.admin()){
        execute(c,"INSERT INTO customer_iam.customer_account(id,display_name) VALUES (?,'Customer')",account);
        execute(c,"INSERT INTO subject_number.business_subject(id,owner_account_id,owner_organization_id,source) VALUES (?,?,?,'IVR')",subject,owned?account:null,workspace);
        execute(c,"INSERT INTO subject_number.caller_number_binding(id,subject_id,number_type,number_ciphertext,number_hmac,number_masked,status,verified_at) VALUES (?,?,'MOBILE',?,?,'123***78','ACTIVE',clock_timestamp())",binding,subject,ciphertext(caller),hmac(caller));
    }}
    void seedWorkspace()throws Exception {
        workspace=UUID.randomUUID();
        try(var c=database.admin()) {execute(c,"INSERT INTO organization_access.organization(id,display_name) VALUES (?,'Workspace')",workspace);}
        seedSubject(false);
        try(var c=database.admin()) {execute(c,"INSERT INTO organization_access.organization_membership(id,organization_id,account_id,role,status) VALUES (?,?,?,'MEMBER','ACTIVE')",UUID.randomUUID(),workspace,account);}
    }
    void activate(String status,boolean consent)throws Exception{try(var c=database.admin()){
        execute(c,"INSERT INTO activation_consent.service_activation(id,subject_id,status) VALUES (?,?,?)",UUID.randomUUID(),subject,status);
        if(consent)execute(c,"INSERT INTO activation_consent.consent_record(id,subject_id,purpose,channel,event_domain,policy_code,policy_version,prompt_version,action,source_type,source_ref,account_id,snapshot,snapshot_sha256,event_id,request_fingerprint) VALUES (?,?,'SERVICE_ACTIVATION','WEB','ACTIVATION','policy','v1','prompt','ACCEPT','ACCOUNT',?,?, '{}'::jsonb,?, ?,?)",UUID.randomUUID(),subject,account.toString(),account,"a".repeat(64),UUID.randomUUID().toString(),"a".repeat(64));
    }}
    UUID entitlement()throws Exception{UUID grant=UUID.randomUUID(),balance=UUID.randomUUID();try(var c=database.admin()){
        execute(c,"INSERT INTO entitlement_metering.entitlement_grant(id,subject_id,source_type,source_ref_id,entitlement_type,granted_units,valid_from,expires_at,snapshot,snapshot_sha256) VALUES (?,?,'TRIAL',?,'RECORDING_SECONDS',100,clock_timestamp()-interval '1 hour',clock_timestamp()+interval '1 day','{}'::jsonb,?)",grant,subject,UUID.randomUUID(),"a".repeat(64));
        execute(c,"INSERT INTO entitlement_metering.entitlement_balance(id,grant_id,granted_units) VALUES (?,?,100)",balance,grant);
    }return balance;}
    UUID task()throws Exception{return task(false);}
    UUID task(boolean expired)throws Exception{return task(expired?-1000L:30000L);}
    UUID task(long remainingMillis)throws Exception{UUID id=UUID.randomUUID();try(var c=database.admin()){
        execute(c,"INSERT INTO ivr.outbound_call_task(id,task_id,caller_binding_id,subject_id,owner_account_id,owner_organization_id,created_by_account_id,caller_number_hmac,callee_ciphertext,callee_masked,business_type,created_at,expires_at,idempotency_key,request_fingerprint) VALUES (?,?,?,?,?,?,?,?,?,?,'EVIDENCE_CALL',clock_timestamp()-interval '1 minute',clock_timestamp()+?::bigint*interval '1 millisecond',?,?)",id,"task-"+id,binding,subject,workspace==null?account:null,workspace,account,hmac(caller),ciphertext("12345645"),"123***45",remainingMillis,UUID.randomUUID().toString(),"a".repeat(64));
    }return id;}
    String scalar(String sql)throws Exception{try(var c=database.admin()){return one(c,sql);}}
    String snapshot()throws Exception{return scalar("SELECT jsonb_build_object('subjects',(SELECT jsonb_agg(to_jsonb(x) ORDER BY id) FROM subject_number.business_subject x),'bindings',(SELECT jsonb_agg(to_jsonb(x) ORDER BY id) FROM subject_number.caller_number_binding x),'sessions',(SELECT jsonb_agg(to_jsonb(x) ORDER BY id) FROM ivr.inbound_session x),'calls',(SELECT jsonb_agg(to_jsonb(x) ORDER BY id) FROM ivr.call_record x),'tasks',(SELECT jsonb_agg(to_jsonb(x) ORDER BY id) FROM ivr.outbound_call_task x),'balances',(SELECT jsonb_agg(to_jsonb(x) ORDER BY id) FROM entitlement_metering.entitlement_balance x),'reservations',(SELECT jsonb_agg(to_jsonb(x) ORDER BY id) FROM entitlement_metering.usage_reservation x),'decisions',(SELECT jsonb_agg(to_jsonb(x) ORDER BY id) FROM ivr.ivr_decision x),'outbox',(SELECT jsonb_agg(to_jsonb(x) ORDER BY id) FROM platform.outbox_event x),'audit',(SELECT jsonb_agg(to_jsonb(x) ORDER BY id) FROM audit.audit_fact x))::text");}
    @Override public void close(){if(context!=null)context.close();database.close();}
}
