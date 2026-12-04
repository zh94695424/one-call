package com.onecall.archtests.container;

import static org.assertj.core.api.Assertions.*;
import static com.onecall.archtests.container.CustomerBusinessNumbersFixture.*;
import static com.onecall.core.operations_iam.trialpolicycommand.OperationsTrialPolicyCommand.*;
import com.onecall.core.OneCallApplication;
import com.onecall.archtests.support.SyntheticEmployeeSessions;
import com.onecall.core.operations_iam.internal.security.*;
import com.onecall.core.operations_iam.trialpolicycommand.OperationsTrialPolicyCommand;
import com.onecall.core.operations_iam.employeeauthority.EmployeeAuthorityReadPort;
import com.zaxxer.hikari.HikariDataSource;
import java.net.URI;
import java.net.http.*;
import java.sql.*;
import java.util.*;
import java.util.concurrent.*;
import org.jooq.*;
import org.jooq.impl.DefaultExecuteListener;
import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.web.server.servlet.context.ServletWebServerApplicationContext;
import org.springframework.context.ConfigurableApplicationContext;
import org.springframework.context.annotation.Bean;
import org.springframework.core.env.MapPropertySource;
import org.springframework.jdbc.datasource.DataSourceTransactionManager;
import org.springframework.transaction.TransactionDefinition;
import org.springframework.transaction.support.TransactionTemplate;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

final class OperationsTrialPolicyWriteFixture implements AutoCloseable {
    static final String BASE="/api/v1/operations/trial-policies",LOCK="entitlement_metering.trial_policy:FIRST-TRIAL",CONTENT="a".repeat(64),PROMPT="prompt-α-😀";
    final CustomerSubjectActivationFixture activation=new CustomerSubjectActivationFixture();
    final UUID ops=new UUID(49,20),otherAdmin=new UUID(49,21);
    final JsonMapper json=JsonMapper.builder().build();
    final List<String> trace=new CopyOnWriteArrayList<>();
    ConfigurableApplicationContext context;
    DSLContext dsl;
    HikariDataSource pool;
    OperationsTrialPolicyCommand commands;
    int port;
    volatile String fault;
    volatile int faultRemaining=1;
    @TestConfiguration(proxyBeanMethods=false) static class Sessions { @Bean SyntheticEmployeeSessions sessions() { return new SyntheticEmployeeSessions(); } }
    void start() throws Exception {
        activation.start();
        var settings=new HashMap<String,Object>(); String prefix="onecall.operations-subject-read.";
        settings.put(prefix+"enabled","true"); settings.put(prefix+"datasource.url",activation.base.url); settings.put(prefix+"datasource.username","pa36_operations");settings.put(prefix+"datasource.password",activation.base.password);
        var key=com.onecall.archtests.operations.OperationsTrialPolicyReadTestProviders.properties().cursor().keys().getFirst();
        settings.put(prefix+"cursor.active-key-id",key.id()); settings.put(prefix+"cursor.keys[0].id",key.id());settings.put(prefix+"cursor.keys[0].material",key.material());
        for(String name:List.of("onecall.customer.persistence","onecall.persistence")) {settings.put(name+".url",activation.base.url);settings.put(name+".username",name.contains("customer")?"pa27_customer":"pa27_query");settings.put(name+".password",activation.base.password);}
        for(String name:List.of("business-numbers","evidence"))settings.put("onecall.customer."+name+".cursor-hmac-key",Base64.getEncoder().encodeToString(new byte[32]));
        for(String name:List.of("onecall.sharing-command.enabled","onecall.sharing-admission.datasource.enabled","onecall.evidence-media-read.datasource.enabled"))settings.put(name,"false");
        sql("ALTER ROLE pa36_operations PASSWORD '"+activation.base.password+"'");
        context=new SpringApplicationBuilder(OneCallApplication.class,Sessions.class).profiles("web","persistence").initializers(application -> application.getEnvironment().getPropertySources().addFirst(new MapPropertySource("pa49",settings))).run("--server.port=0","--spring.main.banner-mode=off");
        port=((ServletWebServerApplicationContext)context).getWebServer().getPort(); dsl=context.getBean("operationsSubjectReadDsl",DSLContext.class); pool=context.getBean("operationsSubjectReadDataSource",HikariDataSource.class);pool.setMaximumPoolSize(2);commands=context.getBean(OperationsTrialPolicyCommand.class);
        var sessions=context.getBean(SyntheticEmployeeSessions.class);sessions.sessions.put("admin",new VerifiedEmployeeSession(activation.employee,EmployeeBearerAuthenticator.AUDIENCE));sessions.sessions.put("ops",new VerifiedEmployeeSession(ops,EmployeeBearerAuthenticator.AUDIENCE));sessions.sessions.put("other-admin",new VerifiedEmployeeSession(otherAdmin,EmployeeBearerAuthenticator.AUDIENCE));reset();
        dsl.configuration().set(new org.jooq.impl.DefaultExecuteListenerProvider(new DefaultExecuteListener() {
            @Override public void executeEnd(ExecuteContext execution) {
                String query=execution.sql();
                try(var statement=execution.connection().createStatement();var rows=statement.executeQuery("SELECT session_user,current_user,pg_backend_pid(),txid_current(),current_setting('transaction_read_only')")) {assertThat(rows.next()).isTrue();trace.add(query+"|"+rows.getString(1)+"|"+rows.getString(2)+"|"+rows.getInt(3)+"|"+rows.getLong(4)+"|"+rows.getString(5));}catch(SQLException failure){throw new IllegalStateException(failure);}
                if(fault!=null&&query.contains(fault)&&--faultRemaining==0) {fault=null;throw new IllegalStateException("PA49_FAULT");}
            }
        }));
    }
    void reset() throws Exception { fault=null;faultRemaining=1;activation.reset();sql("TRUNCATE entitlement_metering.trial_policy_version,platform.outbox_event,audit.audit_fact CASCADE");for(UUID employee:List.of(ops,otherAdmin))sql("INSERT INTO operations_iam.employee_account(id,login_name_hmac,login_name_masked,auth_issuer,auth_subject_hmac,display_name,role) VALUES (?,?,'fixture','fixture',?,'fixture',?)",employee,employee.equals(ops)?"c".repeat(64):"d".repeat(64),employee.equals(ops)?"e".repeat(64):"f".repeat(64),employee.equals(ops)?"OPS":"ADMIN");trace.clear(); }
    Connection admin() throws Exception {return activation.admin();}
    Connection runtime() throws Exception {return DriverManager.getConnection(activation.base.url,"pa36_operations",activation.base.password);}
    void sql(String query,Object...values) throws Exception {try(var connection=admin()){execute(connection,query,values);}}
    String value(String query,Object...values) throws Exception {try(var connection=admin()){return OperationsIvrSessionReadFixture.one(connection,query,values);}}
    String createBody(int version,String prompt,String content) {return json.writeValueAsString(Map.of("versionNo",version,"grantedSeconds",60,"validDays",1,"promptVersion",prompt,"contentSha256",content));}
    String replaceBody(int revision,String prompt,String content) {return json.writeValueAsString(Map.of("expectedRevision",revision,"grantedSeconds",60,"validDays",1,"promptVersion",prompt,"contentSha256",content));}
    HttpResponse<String> request(String method,String suffix,String body,String token) throws Exception {var request=HttpRequest.newBuilder(URI.create("http://localhost:"+port+BASE+suffix)).header("Content-Type","application/json").method(method,HttpRequest.BodyPublishers.ofString(body));if(token!=null)request.header("Authorization","Bearer "+token);return activation.base.client.send(request.build(),HttpResponse.BodyHandlers.ofString());}
    HttpResponse<String> create(int version,String prompt,String content) throws Exception {return request("POST","",createBody(version,prompt,content),"admin");}
    UUID draft(int version) throws Exception {return UUID.fromString(success(create(version,PROMPT,CONTENT),201).path("policyVersionId").asString());}
    HttpResponse<String> replace(UUID policy,int revision,String prompt,String content) throws Exception{return request("PUT","/"+policy+"/draft",replaceBody(revision,prompt,content),"admin");}
    HttpResponse<String> publish(UUID policy,int revision,UUID current) throws Exception {return request("POST","/"+policy+"/publications","{\"expectedRevision\":"+revision+",\"expectedEnabledPolicyVersionId\":"+(current==null?"null":"\""+current+"\"")+"}","admin");}
    HttpResponse<String> disable(UUID policy,int revision) throws Exception{return request("POST","/"+policy+"/disables","{\"expectedRevision\":"+revision+"}","admin");}
    JsonNode success(HttpResponse<String> response,int status){assertThat(response.statusCode()).as(response.body()).isEqualTo(status);assertThat(response.headers().firstValue("Cache-Control")).contains("no-store");return json.readTree(response.body());}
    void problem(HttpResponse<String> response,int status,String code){assertThat(response.statusCode()).as(response.body()).isEqualTo(status);assertThat(json.readTree(response.body()).path("code").asString()).isEqualTo(code);}
    List<Long> facts() throws Exception{return activation.counts();}
    String policies() throws Exception{return value("SELECT coalesce(jsonb_agg(to_jsonb(policy) ORDER BY id)::text,'[]') FROM entitlement_metering.trial_policy_version policy");}
    void counts(long audit,long outbox) throws Exception {assertThat(value("SELECT count(*) FROM audit.audit_fact")).isEqualTo(Long.toString(audit));assertThat(value("SELECT count(*) FROM platform.outbox_event")).isEqualTo(Long.toString(outbox));}
    HttpResponse<String> waiting(Callable<HttpResponse<String>> action,boolean revoke) throws Exception {
        try(var lock=admin()){lock.setAutoCommit(false);execute(lock,"SELECT pg_advisory_xact_lock(hashtextextended(?,0))",LOCK);trace.clear();var future=CompletableFuture.supplyAsync(()->{try{return action.call();}catch(Exception failure){throw new CompletionException(failure);}});long deadline=System.nanoTime()+200_000_000L;boolean observed=false;while(System.nanoTime()<deadline){if("1".equals(value("SELECT count(*) FROM pg_locks WHERE locktype='advisory' AND NOT granted"))){observed=true;break;}Thread.onSpinWait();}assertThat(observed).isTrue();if(revoke)sql("UPDATE operations_iam.employee_account SET role='OPS',revision=revision+1 WHERE id=?",activation.employee);lock.commit();return future.get(30,TimeUnit.SECONDS);}
    }
    OperationsTrialPolicyCommand commitAcknowledgementLoss() throws Exception { return commitAcknowledgementLoss(true, () -> {}); }
    OperationsTrialPolicyCommand commitAcknowledgementLoss(boolean committed, Runnable beforeRecovery) throws Exception {
        var armed = new java.util.concurrent.atomic.AtomicBoolean(true);
        var wrapped = new org.springframework.jdbc.datasource.DelegatingDataSource(pool) {
            @Override public Connection getConnection() throws SQLException {
                Connection physical = super.getConnection();
                return (Connection) java.lang.reflect.Proxy.newProxyInstance(Connection.class.getClassLoader(), new Class<?>[]{Connection.class}, (proxy, method, arguments) -> {
                    try {
                        boolean fail = method.getName().equals("commit") && armed.compareAndSet(true, false);
                        if (fail && !committed) {
                            physical.rollback(); physical.close();
                            throw new SQLException("PA49_ROLLBACK_CONNECTION_LOSS", "08006");
                        }
                        Object result = method.invoke(physical, arguments);
                        if (fail) { beforeRecovery.run(); throw new SQLException("PA49_COMMIT_ACK", "08006"); }
                        return result;
                    } catch (java.lang.reflect.InvocationTargetException failure) { throw failure.getCause(); }
                });
            }
        };
        var manager = new DataSourceTransactionManager(wrapped) {
            @Override protected void doBegin(Object transaction, TransactionDefinition definition) {
                super.doBegin(transaction, definition);
                org.springframework.transaction.support.TransactionSynchronizationManager.bindResource(pool, org.springframework.transaction.support.TransactionSynchronizationManager.getResource(wrapped));
            }
            @Override protected void doCleanupAfterCompletion(Object transaction) {
                org.springframework.transaction.support.TransactionSynchronizationManager.unbindResource(pool);
                super.doCleanupAfterCompletion(transaction);
            }
        };
        manager.setRollbackOnCommitFailure(true);
        var template=new TransactionTemplate(manager);template.setPropagationBehavior(TransactionDefinition.PROPAGATION_REQUIRES_NEW);template.setIsolationLevel(TransactionDefinition.ISOLATION_READ_COMMITTED);template.setTimeout(5);
        Class<?> repository=Class.forName("com.onecall.core.entitlement_metering.internal.operationspolicy.TrialPolicyWriteRepository");Class<?> command=Class.forName("com.onecall.core.entitlement_metering.internal.operationspolicy.DefaultOperationsTrialPolicyCommand");var constructor=command.getDeclaredConstructor(TransactionTemplate.class,EmployeeAuthorityReadPort.class,repository);constructor.setAccessible(true);return (OperationsTrialPolicyCommand)constructor.newInstance(template,context.getBean(EmployeeAuthorityReadPort.class),context.getBean(repository));
    }
    Caller caller(){return new Caller(activation.employee,UUID.randomUUID());}
    @Override public void close(){if(context!=null)context.close();activation.close();}
}
