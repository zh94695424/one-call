package com.onecall.archtests.container;

import static org.assertj.core.api.Assertions.*;
import static com.onecall.archtests.container.CustomerBusinessNumbersFixture.*;
import static com.onecall.core.operations_iam.trialpolicycommand.OperationsTrialPolicyCommand.*;
import com.onecall.core.operations_iam.trialpolicycommand.OperationsTrialPolicyCommand;
import java.nio.file.*;
import java.sql.*;
import java.util.*;
import org.flywaydb.core.Flyway;
import org.junit.jupiter.api.*;

class OperationsTrialPolicyDraftSchemaIT {
    CustomerBusinessNumbersFixture base;
    final UUID employee=new UUID(49,1),policy=new UUID(49,2);
    @BeforeEach void start() throws Exception {base=new CustomerBusinessNumbersFixture();base.start("021");try(var connection=base.admin()){execute(connection,"INSERT INTO operations_iam.employee_account(id,login_name_hmac,login_name_masked,auth_issuer,auth_subject_hmac,display_name,role) VALUES (?,repeat('a',64),'fixture','fixture',repeat('b',64),'fixture','ADMIN')",employee);}}
    @AfterEach void stop(){if(base!=null)base.close();}
    void upgrade(){assertThat(Flyway.configure().dataSource(base.url,"fixture_admin",base.password).locations("classpath:db/migration").target("022").load().migrate().migrationsExecuted).isEqualTo(1);}
    void provisionCurrent() throws Exception {
        assertThat(Flyway.configure().dataSource(base.url,"fixture_admin",base.password).locations("classpath:db/migration").target("023").load().migrate().migrationsExecuted).isEqualTo(1);
        assertThat(value("SELECT count(*) FROM public.flyway_schema_history WHERE success")).isEqualTo("23");
        base.provision();
    }
    String value(String query,Object...parameters) throws Exception {try(var connection=base.admin()){return OperationsIvrSessionReadFixture.one(connection,query,parameters);}}
    void sql(String query,Object...parameters) throws Exception {try(var connection=base.admin()){execute(connection,query,parameters);}}
    void draft() throws Exception {sql("INSERT INTO entitlement_metering.trial_policy_version(id,campaign_key,version_no,granted_seconds,valid_days,enabled,snapshot,snapshot_sha256,published_by_employee_id,published_at,revision) VALUES (?,'FIRST-TRIAL',1,60,1,false,'{}',repeat('a',64),NULL,NULL,1)",policy);}
    void denied(String query,String state,Object...parameters) throws Exception {try(var connection=base.admin()){assertThatThrownBy(()->execute(connection,query,parameters)).isInstanceOfSatisfying(SQLException.class,failure -> assertThat(failure.getSQLState()).isEqualTo(state));}}
    void noMutation(List<String> statements) {
        assertThat(statements).isNotEmpty();
        assertThat(statements).noneMatch(statement -> statement.matches("(?is)^\\s*(INSERT|UPDATE|DELETE)\\b.*") || statement.contains("audit.append_fact") || statement.contains("platform.outbox_append"));
    }
    Map<String,Boolean> acl() throws Exception {
        var result=new TreeMap<String,Boolean>();
        try(var connection=base.admin();var statement=connection.createStatement();var rows=statement.executeQuery("SELECT attname,grantee::regrole::text,grantor::regrole::text,privilege_type,is_grantable FROM pg_attribute CROSS JOIN LATERAL aclexplode(attacl) WHERE attrelid='entitlement_metering.trial_policy_version'::regclass")) {
            while(rows.next())result.put(rows.getString(1)+"|"+rows.getString(2)+"|"+rows.getString(3)+"|"+rows.getString(4),rows.getBoolean(5));
        }
        return result;
    }
    String trigger() throws Exception {return value("SELECT pg_get_triggerdef(oid)||'|'||tgtype::integer::text||'|'||tgenabled::text FROM pg_trigger WHERE tgrelid='entitlement_metering.trial_policy_version'::regclass AND tgname='trg_trial_policy_version_guard' AND NOT tgisinternal");}
    void guardBinding() throws Exception {
        assertThat(value("SELECT count(*) FROM pg_trigger WHERE tgrelid='entitlement_metering.trial_policy_version'::regclass AND tgname='trg_trial_policy_version_guard' AND tgtype=27 AND tgenabled='O' AND tgfoid='entitlement_metering.guard_trial_policy_version()'::regprocedure AND NOT tgisinternal")).isEqualTo("1");
        assertThat(value("SELECT proowner::regrole::text||'|'||prosecdef::text||'|'||array_to_string(proconfig,',') FROM pg_proc WHERE oid='entitlement_metering.guard_trial_policy_version()'::regprocedure")).isEqualTo("entitlement_metering_owner|false|search_path=entitlement_metering, pg_temp");
    }
    String appendAcl() throws Exception {return value("SELECT jsonb_agg(jsonb_build_array(pronamespace::regnamespace::text,proname,grantor::regrole::text,grantee::regrole::text,privilege_type,is_grantable) ORDER BY pronamespace,proname,grantor,grantee,privilege_type,is_grantable)::text FROM pg_proc CROSS JOIN LATERAL aclexplode(coalesce(proacl,acldefault('f',proowner))) WHERE oid IN ('audit.append_fact(timestamptz,text,uuid,text,text,uuid,text,jsonb,jsonb,text,text)'::regprocedure,'platform.outbox_append(text,text,text,uuid,text,jsonb,text,text)'::regprocedure)");}
    @Test void upgradeAndFreshTwentyTwoHaveExactChecksAndHistory() throws Exception {upgrade();guardBinding();assertThat(value("SELECT count(*) FROM public.flyway_schema_history WHERE success")).isEqualTo("22");assertThat(value("SELECT checksum FROM public.flyway_schema_history WHERE version='022'")).isEqualTo("-1778894221");assertThat(value("SELECT convalidated FROM pg_constraint WHERE conname='ck_trial_policy_draft_shape'")).isEqualTo("f");assertThat(value("SELECT convalidated FROM pg_constraint WHERE conname='ck_trial_policy_published_publisher'")).isEqualTo("t");assertThat(value("SELECT attnotnull FROM pg_attribute WHERE attrelid='entitlement_metering.trial_policy_version'::regclass AND attname='published_by_employee_id'")).isEqualTo("f");provisionCurrent();
        base.close();base=new CustomerBusinessNumbersFixture();base.start("022");guardBinding();
        assertThat(value("SELECT count(*) FROM public.flyway_schema_history WHERE success")).isEqualTo("22");
        assertThat(value("SELECT checksum FROM public.flyway_schema_history WHERE version='022'")).isEqualTo("-1778894221");
        assertThat(value("SELECT count(*) FROM pg_constraint WHERE conrelid='entitlement_metering.trial_policy_version'::regclass AND conname IN ('ck_trial_policy_published_publisher','ck_trial_policy_draft_shape')")).isEqualTo("2");provisionCurrent();
    }
    @Test void canonicalDraftAllowsNullPublisherAndChecksPublishedFk() throws Exception {upgrade();draft();denied("DELETE FROM entitlement_metering.trial_policy_version WHERE id=?","P0001",policy);denied("UPDATE entitlement_metering.trial_policy_version SET enabled=true,published_at=clock_timestamp(),revision=2 WHERE id=?","P0001",policy);denied("UPDATE entitlement_metering.trial_policy_version SET enabled=true,published_at=clock_timestamp(),published_by_employee_id=?,revision=2 WHERE id=?","23503",UUID.randomUUID(),policy);assertThat(value("SELECT revision FROM entitlement_metering.trial_policy_version WHERE id=?",policy)).isEqualTo("1");
        denied("INSERT INTO entitlement_metering.trial_policy_version(id,campaign_key,version_no,granted_seconds,valid_days,enabled,snapshot,snapshot_sha256,published_by_employee_id,published_at) VALUES (gen_random_uuid(),'FIRST-TRIAL',2,60,1,true,'{}',repeat('a',64),NULL,clock_timestamp())","23514");
    }
    @Test void newEnabledUnpublishedAndDefaultEnabledRowsAreRejected() throws Exception {upgrade();for(String enabled:List.of(",enabled", "")){String query="INSERT INTO entitlement_metering.trial_policy_version(id,campaign_key,version_no,granted_seconds,valid_days,snapshot,snapshot_sha256,published_by_employee_id"+enabled+") VALUES (gen_random_uuid(),'FIRST-TRIAL',9,60,1,'{}',repeat('a',64),?"+(enabled.isEmpty()?"":",true")+")";for(UUID publisher:Arrays.asList(employee,null))denied(query,"23514",publisher);}assertThat(value("SELECT column_default FROM information_schema.columns WHERE table_schema='entitlement_metering' AND table_name='trial_policy_version' AND column_name='enabled'")).isEqualTo("true");}
    @Test void legacyPseudoDraftSurvivesNotValidUpgradeButCannotBeRepaired() throws Exception {
        for(int version=1;version<=4;version++) sql("INSERT INTO entitlement_metering.trial_policy_version(id,campaign_key,version_no,granted_seconds,valid_days,enabled,snapshot,snapshot_sha256,published_by_employee_id,published_at) VALUES (?,'FIRST-TRIAL',?,60,1,?,?::jsonb,repeat('a',64),?,?::timestamptz)",new UUID(49,version+10),version,version==1||version==3,"{\"legacy\":"+version+"}",employee,version<=2?"2026-12-04T00:00:00Z":null);
        String census="SELECT jsonb_agg(grouped ORDER BY enabled,unpublished,publisher_missing)::text FROM (SELECT enabled,published_at IS NULL AS unpublished,published_by_employee_id IS NULL AS publisher_missing,count(*) AS count,array_agg(id ORDER BY id) AS ids FROM entitlement_metering.trial_policy_version GROUP BY 1,2,3) grouped";
        String rows="SELECT jsonb_agg(to_jsonb(policy) ORDER BY id)::text FROM entitlement_metering.trial_policy_version policy";
        String before=value(rows),groups=value(census),issuer=value("SELECT md5(pg_get_functiondef(oid)) FROM pg_proc WHERE pronamespace='entitlement_metering'::regnamespace AND proname='issue_first_trial'");
        upgrade();assertThat(value(rows)).isEqualTo(before);assertThat(value(census)).isEqualTo(groups);
        assertThat(value("SELECT md5(pg_get_functiondef(oid)) FROM pg_proc WHERE pronamespace='entitlement_metering'::regnamespace AND proname='issue_first_trial'")).isEqualTo(issuer);
        for(int version=1;version<=4;version++)denied("DELETE FROM entitlement_metering.trial_policy_version WHERE version_no=?","P0001",version);
        for(int version:List.of(3,4)) denied("UPDATE entitlement_metering.trial_policy_version SET enabled=false,published_by_employee_id=NULL,revision=2 WHERE version_no=?","P0001",version);
        assertThat(value(rows)).isEqualTo(before);
        provisionCurrent();
        sql("ALTER ROLE pa36_operations PASSWORD '" + base.password + "'");
        try (var pool = new com.zaxxer.hikari.HikariDataSource()) {
            pool.setJdbcUrl(base.url); pool.setUsername("pa36_operations"); pool.setPassword(base.password);
            var statements = new ArrayList<String>();
            var configuration = new org.jooq.impl.DefaultConfiguration();
            configuration.set(org.jooq.SQLDialect.POSTGRES);
            configuration.set(new org.jooq.impl.DataSourceConnectionProvider(new org.springframework.jdbc.datasource.TransactionAwareDataSourceProxy(pool)));
            configuration.set(new org.jooq.impl.DefaultExecuteListenerProvider(new org.jooq.impl.DefaultExecuteListener() {
                @Override public void executeStart(org.jooq.ExecuteContext context) { statements.add(context.sql()); }
            }));
            var dsl = org.jooq.impl.DSL.using(configuration);
            var transaction = new org.springframework.transaction.support.TransactionTemplate(new org.springframework.jdbc.datasource.DataSourceTransactionManager(pool));
            transaction.setPropagationBehavior(org.springframework.transaction.TransactionDefinition.PROPAGATION_REQUIRES_NEW);
            transaction.setIsolationLevel(org.springframework.transaction.TransactionDefinition.ISOLATION_READ_COMMITTED);
            transaction.setTimeout(5);
            Class<?> repositoryType = Class.forName("com.onecall.core.entitlement_metering.internal.operationspolicy.TrialPolicyWriteRepository");
            var repositoryConstructor = Class.forName("com.onecall.core.entitlement_metering.internal.operationspolicy.JooqTrialPolicyWriteRepository")
                    .getDeclaredConstructor(javax.sql.DataSource.class, org.jooq.DSLContext.class);
            repositoryConstructor.setAccessible(true);
            Object repository = repositoryConstructor.newInstance(pool, dsl);
            var authority = new com.onecall.core.operations_iam.internal.employeeauthority.DefaultEmployeeAuthorityReadPort(pool, dsl);
            var commandConstructor = Class.forName("com.onecall.core.entitlement_metering.internal.operationspolicy.DefaultOperationsTrialPolicyCommand")
                    .getDeclaredConstructor(org.springframework.transaction.support.TransactionTemplate.class,
                            com.onecall.core.operations_iam.employeeauthority.EmployeeAuthorityReadPort.class, repositoryType);
            commandConstructor.setAccessible(true);
            var commands = (OperationsTrialPolicyCommand) commandConstructor.newInstance(transaction, authority, repository);
            var caller = new Caller(employee, UUID.randomUUID());
            UUID enabled = new UUID(49,11), disabled = new UUID(49,12), noncanonical = new UUID(49,16);
            UUID canonical = commands.create(new CreateCommand(5,60,1,"canonical","a".repeat(64),caller)).draft().policyVersionId();
            sql("INSERT INTO entitlement_metering.trial_policy_version(id,campaign_key,version_no,granted_seconds,valid_days,enabled,snapshot,snapshot_sha256,published_by_employee_id,published_at,revision) VALUES (?,'FIRST-TRIAL',6,60,1,false,'{}',repeat('a',64),NULL,NULL,1)",noncanonical);
            String policiesBefore = value(rows);
            String factsBefore = value("SELECT (SELECT count(*) FROM audit.audit_fact)||'|'||(SELECT count(*) FROM platform.outbox_event)");
            statements.clear();
            var publication = commands.publish(new PublishCommand(enabled,enabled,1,caller));
            assertThat(publication.enabled()).isTrue(); assertThat(publication.revision()).isEqualTo(1);
            assertThat(publication.currentEnabledPolicyVersionId()).isEqualTo(enabled);
            var replay = commands.disable(new DisableCommand(disabled,1,caller));
            assertThat(replay.enabled()).isFalse(); assertThat(replay.revision()).isEqualTo(1);
            assertThat(replay.currentEnabledPolicyVersionId()).isEqualTo(enabled);
            var failures = new LinkedHashMap<Runnable,Code>();
            failures.put(() -> commands.publish(new PublishCommand(enabled,enabled,2,caller)), Code.TRIAL_POLICY_STALE_VIEW);
            failures.put(() -> commands.publish(new PublishCommand(enabled,null,1,caller)), Code.TRIAL_POLICY_STALE_VIEW);
            failures.put(() -> commands.publish(new PublishCommand(disabled,null,2,caller)), Code.TRIAL_POLICY_PUBLICATION_CONFLICT);
            failures.put(() -> commands.disable(new DisableCommand(disabled,2,caller)), Code.TRIAL_POLICY_STALE_VIEW);
            failures.put(() -> commands.disable(new DisableCommand(enabled,2,caller)), Code.TRIAL_POLICY_STALE_VIEW);
            failures.put(() -> commands.create(new CreateCommand(1,60,1,"canonical","a".repeat(64),caller)), Code.TRIAL_POLICY_DRAFT_CONFLICT);
            failures.put(() -> commands.replace(new ReplaceCommand(enabled,1,60,1,"canonical","a".repeat(64),caller)), Code.TRIAL_POLICY_DRAFT_CONFLICT);
            failures.put(() -> commands.disable(new DisableCommand(enabled,1,caller)), Code.SERVICE_UNAVAILABLE);
            failures.put(() -> commands.publish(new PublishCommand(canonical,enabled,1,caller)), Code.SERVICE_UNAVAILABLE);
            failures.put(() -> commands.replace(new ReplaceCommand(noncanonical,1,61,2,"canonical","a".repeat(64),caller)), Code.SERVICE_UNAVAILABLE);
            for (var entry : failures.entrySet()) {
                statements.clear();
                assertThatThrownBy(entry.getKey()::run).isInstanceOfSatisfying(
                    Failure.class, failure -> {
                        assertThat(failure.code()).isEqualTo(entry.getValue()); assertThat(failure.getMessage()).isEqualTo("Trial policy command failed");
                    });
                noMutation(statements);
                assertThat(value(rows)).isEqualTo(policiesBefore);
                assertThat(value("SELECT (SELECT count(*) FROM audit.audit_fact)||'|'||(SELECT count(*) FROM platform.outbox_event)")).isEqualTo(factsBefore);
            }
            sql("UPDATE entitlement_metering.trial_policy_version SET enabled=false,revision=revision+1 WHERE id=?",enabled);
            String withoutCurrent = value(rows);
            assertThat(value("SELECT count(*) FROM entitlement_metering.trial_policy_version WHERE enabled AND published_at IS NOT NULL")).isEqualTo("0");
            statements.clear();
            assertThatThrownBy(() -> commands.publish(new PublishCommand(noncanonical,null,1,caller))).isInstanceOfSatisfying(
                    Failure.class, failure -> {
                        assertThat(failure.code()).isEqualTo(Code.SERVICE_UNAVAILABLE);
                        assertThat(failure.getMessage()).isEqualTo("Trial policy command failed");
                    });
            noMutation(statements);
            assertThat(value(rows)).isEqualTo(withoutCurrent);
            assertThat(value("SELECT (SELECT count(*) FROM audit.audit_fact)||'|'||(SELECT count(*) FROM platform.outbox_event)")).isEqualTo(factsBefore);
        }
    }

    @Test void draftContentRequiresExactRevisionIncrementAndIdentityFreeze() throws Exception {upgrade();draft();for(String assignment:List.of("granted_seconds=61","granted_seconds=61,revision=3","id=gen_random_uuid(),revision=2","campaign_key='OTHER',revision=2","version_no=2,revision=2","published_by_employee_id='"+employee+"',revision=2"))denied("UPDATE entitlement_metering.trial_policy_version SET "+assignment+" WHERE id=?","P0001",policy);sql("UPDATE entitlement_metering.trial_policy_version SET granted_seconds=61,valid_days=2,snapshot='{\"changed\":true}',snapshot_sha256=repeat('b',64),revision=2 WHERE id=?",policy);assertThat(value("SELECT granted_seconds||'|'||valid_days||'|'||revision FROM entitlement_metering.trial_policy_version WHERE id=?",policy)).isEqualTo("61|2|2");}
    @Test void publicationIsSingleUpdateAndAllPublishedContentRemainsImmutable() throws Exception {upgrade();draft();sql("UPDATE entitlement_metering.trial_policy_version SET enabled=true,published_at=clock_timestamp(),published_by_employee_id=?,revision=2 WHERE id=?",employee,policy);for(String assignment:List.of("granted_seconds=61","valid_days=2","snapshot='{}'::jsonb||'{\"changed\":true}'::jsonb","snapshot_sha256=repeat('b',64)","published_by_employee_id=NULL","published_at=published_at+interval '1 second'","id=gen_random_uuid()"))denied("UPDATE entitlement_metering.trial_policy_version SET "+assignment+",revision=revision+1 WHERE id=?","P0001",policy);denied("DELETE FROM entitlement_metering.trial_policy_version WHERE id=?","P0001",policy);
        for(String assignment:List.of("enabled=true,revision=2","enabled=true,revision=3","enabled=false,revision=2","enabled=false,revision=4"))denied("UPDATE entitlement_metering.trial_policy_version SET "+assignment+" WHERE id=?","P0001",policy);
        sql("UPDATE entitlement_metering.trial_policy_version SET enabled=false,revision=3 WHERE id=?",policy);
        for(String assignment:List.of("enabled=true,revision=3","enabled=true,revision=4","enabled=false,revision=4","enabled=false,revision=2","granted_seconds=61,revision=3","published_at=published_at+interval '1 second',revision=3","published_by_employee_id=NULL,revision=3"))denied("UPDATE entitlement_metering.trial_policy_version SET "+assignment+" WHERE id=?","P0001",policy);
        sql("UPDATE entitlement_metering.trial_policy_version SET enabled=false,revision=3 WHERE id=?",policy);
        assertThat(value("SELECT enabled||'|'||revision FROM entitlement_metering.trial_policy_version WHERE id=?",policy)).isEqualTo("false|3");
    }
    @Test void onlyFourNonGrantableOwnerIssuedUpdateTuplesAreAdded() throws Exception {
        var before=acl();String appendBefore=appendAcl();String issuer=value("SELECT md5(pg_get_functiondef(oid)) FROM pg_proc WHERE pronamespace='entitlement_metering'::regnamespace AND proname='issue_first_trial'");
        assertThat(before.keySet().stream().filter(key -> key.endsWith("|UPDATE"))).hasSize(4);
        upgrade();var after=acl();var expected=new TreeMap<>(before);
        for(String column:List.of("granted_seconds","valid_days","snapshot","snapshot_sha256")) {
            String key=column+"|entitlement_metering_role|entitlement_metering_owner|UPDATE";
            assertThat(before).doesNotContainKey(key);expected.put(key,false);
        }
        assertThat(after).isEqualTo(expected);
        assertThat(after.entrySet().stream().filter(entry -> entry.getKey().endsWith("|UPDATE")).toList()).containsExactlyInAnyOrderElementsOf(List.of("enabled","granted_seconds","published_at","published_by_employee_id","revision","snapshot","snapshot_sha256","valid_days").stream().map(column -> Map.entry(column+"|entitlement_metering_role|entitlement_metering_owner|UPDATE",false)).toList());
        assertThat(appendAcl()).isEqualTo(appendBefore);
        assertThat(value("SELECT md5(pg_get_functiondef(oid)) FROM pg_proc WHERE pronamespace='entitlement_metering'::regnamespace AND proname='issue_first_trial'")).isEqualTo(issuer);
        assertThat(value("SELECT has_table_privilege('entitlement_metering_role','entitlement_metering.trial_policy_version','UPDATE,DELETE,TRUNCATE')")).isEqualTo("f");provisionCurrent();
    }
    @Test void transactionalDdlFailureRollsBackSchemaGuardAndAllGrants() throws Exception {var before=acl();String triggerBefore=trigger(),appendBefore=appendAcl();String guard=value("SELECT pg_get_functiondef('entitlement_metering.guard_trial_policy_version()'::regprocedure)");try(var connection=base.admin()){connection.setAutoCommit(false);execute(connection,Files.readString(Path.of("src/main/resources/db/migration/V022__operations_trial_policy_drafts.sql")));assertThatThrownBy(()->execute(connection,"SELECT 1/0")).isInstanceOf(SQLException.class);connection.rollback();}assertThat(acl()).isEqualTo(before);assertThat(trigger()).isEqualTo(triggerBefore);assertThat(appendAcl()).isEqualTo(appendBefore);assertThat(value("SELECT pg_get_functiondef('entitlement_metering.guard_trial_policy_version()'::regprocedure)")).isEqualTo(guard);assertThat(value("SELECT count(*) FROM pg_constraint WHERE conname IN ('ck_trial_policy_draft_shape','ck_trial_policy_published_publisher')")).isEqualTo("0");}
}
