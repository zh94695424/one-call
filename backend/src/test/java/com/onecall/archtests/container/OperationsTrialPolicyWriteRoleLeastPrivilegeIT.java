package com.onecall.archtests.container;

import static org.assertj.core.api.Assertions.*;
import static com.onecall.archtests.container.CustomerBusinessNumbersFixture.execute;
import static com.onecall.archtests.container.OperationsTrialPolicyWriteFixture.*;
import java.sql.*;
import java.util.*;
import org.junit.jupiter.api.*;

class OperationsTrialPolicyWriteRoleLeastPrivilegeIT {
    static final OperationsTrialPolicyWriteFixture fixture=new OperationsTrialPolicyWriteFixture();
    static final String AUDIT="audit.append_fact(timestamptz,text,uuid,text,text,uuid,text,jsonb,jsonb,text,text)",OUTBOX="platform.outbox_append(text,text,text,uuid,text,jsonb,text,text)";
    @BeforeAll static void start() throws Exception {fixture.start();}
    @AfterAll static void stop(){fixture.close();}
    @BeforeEach void reset() throws Exception {fixture.reset();}
    void denied(Connection connection,String query,String state) {assertThatThrownBy(()->execute(connection,query)).isInstanceOfSatisfying(SQLException.class,failure -> assertThat(failure.getSQLState()).isEqualTo(state));}
    Map<String,Boolean> rights(String routine) throws Exception {
        var result=new TreeMap<String,Boolean>();
        try(var connection=fixture.admin();var statement=connection.prepareStatement("SELECT grantor::regrole::text,grantee::regrole::text,privilege_type,is_grantable FROM pg_proc CROSS JOIN LATERAL aclexplode(coalesce(proacl,acldefault('f',proowner))) WHERE oid=?::regprocedure")) {
            statement.setString(1,routine);
            try(var rows=statement.executeQuery()) {while(rows.next())result.put(rows.getString(1)+"|"+rows.getString(2)+"|"+rows.getString(3),rows.getBoolean(4));}
        }
        return result;
    }
    void revoke(String routine,String owner) throws Exception {fixture.sql("SET ROLE "+owner+"; REVOKE EXECUTE ON FUNCTION "+routine+" FROM entitlement_metering_role; RESET ROLE");assertThat(fixture.value("SELECT has_function_privilege('entitlement_metering_role',?,'EXECUTE')",routine)).isEqualTo("f");assertThat(fixture.value("SELECT has_function_privilege('operations_iam_role',?,'EXECUTE')",routine)).isEqualTo("t");}
    void restore(String routine,String owner,Map<String,Boolean> expected) throws Exception {fixture.sql("SET ROLE "+owner+"; GRANT EXECUTE ON FUNCTION "+routine+" TO entitlement_metering_role; RESET ROLE");assertThat(rights(routine)).isEqualTo(expected);assertThat(fixture.value("SELECT has_function_privilege('entitlement_metering_role',?,'EXECUTE')",routine)).isEqualTo("t");}
    @Test void operationsLoginHasNoDirectTrialMutationRights() throws Exception {try(var connection=fixture.runtime()){denied(connection,"SELECT id FROM entitlement_metering.trial_policy_version","42501");denied(connection,"UPDATE entitlement_metering.trial_policy_version SET enabled=false","42501");}UUID policy=fixture.draft(1);try(var connection=fixture.runtime()){connection.setAutoCommit(false);execute(connection,"SET LOCAL ROLE entitlement_metering_role");denied(connection,"DELETE FROM entitlement_metering.trial_policy_version WHERE id='"+policy+"'","42501");connection.rollback();}fixture.counts(1,0);}
    @Test void iamAndUnrelatedRuntimeRolesCannotMutateOwnerRows() throws Exception {for(String role:List.of("operations_iam_role","customer_iam_role","activation_consent_role","subject_number_role","evidence_role","catalog_order_role","ivr_role","audit_reader_role"))try(var connection=fixture.admin()){execute(connection,"SET ROLE "+role);denied(connection,"UPDATE entitlement_metering.trial_policy_version SET enabled=false","42501");}}
    @Test void entitlementRoleCannotWriteOrAppendAuditAndOutbox() throws Exception {
        for(String routine:List.of(AUDIT,OUTBOX))assertThat(fixture.value("SELECT has_function_privilege('entitlement_metering_role',?,'EXECUTE')",routine)).isEqualTo("t");
        for(String schema:List.of("audit","platform"))assertThat(fixture.value("SELECT has_schema_privilege('entitlement_metering_role',?,'USAGE')",schema)).isEqualTo("t");
        assertThat(rights(AUDIT)).containsEntry("audit_owner|entitlement_metering_role|EXECUTE",false);
        assertThat(rights(OUTBOX)).containsEntry("platform_reliability_owner|entitlement_metering_role|EXECUTE",false);
        try(var connection=fixture.admin()) {
            execute(connection,"SET ROLE entitlement_metering_role");
            for(String table:List.of("platform.outbox_event","audit.audit_fact")) {
                denied(connection,"INSERT INTO "+table+" DEFAULT VALUES","42501");
                denied(connection,"UPDATE "+table+" SET id=id","42501");
                denied(connection,"DELETE FROM "+table,"42501");
                denied(connection,"TRUNCATE "+table,"42501");
            }
        }
        UUID policy=fixture.draft(1);fixture.success(fixture.publish(policy,1,null),200);fixture.counts(2,1);
        for(String routine:List.of("audit.append_fact","platform.outbox_append"))assertThat(fixture.trace).anyMatch(row -> row.contains(routine)&&row.contains("|entitlement_metering_role|"));
        try(var connection=fixture.runtime()) {
            execute(connection,"SET ROLE entitlement_metering_role");
            for(String assignment:List.of("enabled=true,revision=3","enabled=false,revision=2","enabled=false,revision=4"))denied(connection,"UPDATE entitlement_metering.trial_policy_version SET "+assignment+" WHERE id='"+policy+"'","P0001");
            execute(connection,"UPDATE entitlement_metering.trial_policy_version SET enabled=false,revision=3 WHERE id='"+policy+"'");
            for(String assignment:List.of("enabled=true,revision=3","enabled=true,revision=4","revision=4","revision=2"))denied(connection,"UPDATE entitlement_metering.trial_policy_version SET "+assignment+" WHERE id='"+policy+"'","P0001");
            execute(connection,"UPDATE entitlement_metering.trial_policy_version SET enabled=false,revision=3 WHERE id='"+policy+"'");
        }
        assertThat(fixture.value("SELECT enabled||'|'||revision FROM entitlement_metering.trial_policy_version WHERE id=?",policy)).isEqualTo("false|3");fixture.counts(2,1);
    }
    @Test void readOnlyOwnerTransactionRejectsEvenAuthorizedUpdate() throws Exception {UUID policy=fixture.draft(1);try(var connection=fixture.runtime()){connection.setAutoCommit(false);execute(connection,"SET TRANSACTION READ ONLY");execute(connection,"SET LOCAL ROLE entitlement_metering_role");denied(connection,"UPDATE entitlement_metering.trial_policy_version SET granted_seconds=61,revision=2 WHERE id='"+policy+"'","25006");connection.rollback();}fixture.counts(1,0);}
    @Test void auditCapabilityDenialRollsBackCreateReplacePublishAndDisable() throws Exception {var expected=rights(AUDIT);for(String operation:List.of("create","replace","publish","disable")){fixture.reset();UUID policy=operation.equals("create")?null:fixture.draft(1);if(operation.equals("disable"))fixture.success(fixture.publish(policy,1,null),200);String before=fixture.policies();var facts=fixture.facts();revoke(AUDIT,"audit_owner");try{var response=switch(operation){case "create" ->fixture.create(1,PROMPT,CONTENT);case "replace" ->fixture.replace(policy,1,"other",CONTENT);case "publish" ->fixture.publish(policy,1,null);default ->fixture.disable(policy,2);};fixture.problem(response,503,"SERVICE_UNAVAILABLE");}finally{restore(AUDIT,"audit_owner",expected);}assertThat(fixture.policies()).isEqualTo(before);assertThat(fixture.facts()).isEqualTo(facts);}}
    @Test void iamOutboxDenialRollsBackSuccessfulAuditAndPriorRetirement() throws Exception {var expected=rights(OUTBOX);UUID first=fixture.draft(1);fixture.success(fixture.publish(first,1,null),200);UUID second=fixture.draft(2);String before=fixture.policies();var facts=fixture.facts();fixture.trace.clear();revoke(OUTBOX,"platform_reliability_owner");try{fixture.problem(fixture.publish(second,1,first),503,"SERVICE_UNAVAILABLE");fixture.problem(fixture.disable(first,2),503,"SERVICE_UNAVAILABLE");}finally{restore(OUTBOX,"platform_reliability_owner",expected);}assertThat(fixture.policies()).isEqualTo(before);assertThat(fixture.facts()).isEqualTo(facts);assertThat(fixture.trace).anyMatch(row -> row.contains("audit.append_fact")&&row.contains("|entitlement_metering_role|"));assertThat(fixture.trace).noneMatch(row -> (row.contains("audit.append_fact")||row.contains("platform.outbox_append"))&&row.contains("|operations_iam_role|"));}
    @Test void publishedContentAndSnapshotCannotBeMutatedByRuntimeRole() throws Exception {UUID policy=fixture.draft(1);fixture.success(fixture.publish(policy,1,null),200);String before=fixture.policies();for(String assignment:List.of("granted_seconds=61","valid_days=2","snapshot='{}'::jsonb","snapshot_sha256=repeat('b',64)"))try(var connection=fixture.runtime()){connection.setAutoCommit(false);execute(connection,"SET LOCAL ROLE entitlement_metering_role");denied(connection,"UPDATE entitlement_metering.trial_policy_version SET "+assignment+",revision=3 WHERE id='"+policy+"'","P0001");connection.rollback();}assertThat(fixture.policies()).isEqualTo(before);}
    @Test void provisioningGraphAndOwnerIssuedGrantOptionsRemainExact() throws Exception {
        var checked=fixture.activation.provisioningCheck;
        assertThat(checked.getExitCode()).as("PA25 before temporary activation memberships stdout=%s stderr=%s",checked.getStdout(),checked.getStderr()).isZero();
        assertThat(checked.getStdout()).contains("PA25_CHECK_OK logins=7 effective_roles=9 memberships=12");
        String actual=fixture.value("SELECT string_agg(concat_ws('|',attname,grantee::regrole,grantor::regrole,privilege_type,is_grantable),E'\\n' ORDER BY attname,grantee,grantor,privilege_type,is_grantable) FROM pg_attribute CROSS JOIN LATERAL aclexplode(attacl) WHERE attrelid='entitlement_metering.trial_policy_version'::regclass AND privilege_type='UPDATE'");
        assertThat(actual.split("\\n")).containsExactlyElementsOf(List.of("enabled","granted_seconds","published_at","published_by_employee_id","revision","snapshot","snapshot_sha256","valid_days").stream().map(column -> column+"|entitlement_metering_role|entitlement_metering_owner|UPDATE|f").toList());
        assertThat(fixture.value("SELECT has_table_privilege('entitlement_metering_role','entitlement_metering.trial_policy_version','UPDATE,DELETE,TRUNCATE')")).isEqualTo("f");
        for(String routine:List.of(AUDIT,OUTBOX))for(String role:List.of("operations_iam_role","entitlement_metering_role"))assertThat(fixture.value("SELECT has_function_privilege(?,?,'EXECUTE')",role,routine)).isEqualTo("t");
    }
}
