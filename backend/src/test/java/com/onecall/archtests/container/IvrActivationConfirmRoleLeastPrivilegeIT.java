package com.onecall.archtests.container;

import com.onecall.core.entitlement_metering.ivractivationtrial.IvrActivationTrial;
import com.onecall.core.ivr.internal.activationconfirm.*;
import com.onecall.core.ivr.internal.inboundresolve.*;
import java.nio.file.*;
import java.sql.*;
import java.util.*;
import org.junit.jupiter.api.Test;
import org.springframework.jdbc.datasource.ConnectionHolder;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import static com.onecall.archtests.container.CustomerBusinessNumbersFixture.execute;
import static com.onecall.archtests.container.CustomerBusinessNumbersFixture.one;
import static org.assertj.core.api.Assertions.*;

class IvrActivationConfirmRoleLeastPrivilegeIT {
    private JooqIvrInboundResolveRepository repository(IvrActivationConfirmFixture fixture) {
        return new JooqIvrInboundResolveRepository(fixture.source(), fixture.dsl(), fixture.inbound.login);
    }
    private void drift(String change, String undo) throws Exception {
        try (var fixture = new IvrActivationConfirmFixture()) {
            fixture.start(false); var request = fixture.original("drift"); String before = fixture.snapshot();
            try (var connection = fixture.inbound.database.admin()) { execute(connection, change.replace("LOGIN_NAME", fixture.inbound.login)); }
            try {
                assertThatThrownBy(() -> repository(fixture).validateStartup()).isInstanceOf(IvrInboundResolveException.class);
                assertThatThrownBy(() -> fixture.service().confirmIvrActivation(request)).isInstanceOf(IvrInboundResolveException.class);
                assertThat(fixture.snapshot()).isEqualTo(before);
            } finally { try (var connection = fixture.inbound.database.admin()) { execute(connection, undo.replace("LOGIN_NAME", fixture.inbound.login)); } }
            repository(fixture).validateStartup();
        }
    }
    @Test void provesOnePhysicalConnectionAndTransactionAcrossFourRoles() throws Exception {
        try (var fixture = new IvrActivationConfirmFixture()) {
            fixture.start(false);
            fixture.write().execute(status -> {
                var repository = repository(fixture); var witness = repository.begin(false);
                var connection = ((ConnectionHolder) TransactionSynchronizationManager.getResource(fixture.source())).getConnection();
                for (String role : List.of("ivr_role", "subject_number_role", "activation_consent_role", "entitlement_metering_role", "ivr_role")) {
                    fixture.dsl().execute("SET LOCAL ROLE " + role);
                    var row = fixture.dsl().fetchSingle("SELECT session_user AS login,current_user AS role,pg_backend_pid() AS pid,txid_current() AS transaction_id");
                    assertThat(row.get("login", String.class)).isEqualTo(witness.login()); assertThat(row.get("role", String.class)).isEqualTo(role);
                    assertThat(row.get("pid", Integer.class)).isEqualTo(witness.pid()); assertThat(row.get("transaction_id", Long.class)).isEqualTo(witness.transactionId());
                    assertThat(((ConnectionHolder) TransactionSynchronizationManager.getResource(fixture.source())).getConnection()).isSameAs(connection);
                }
                assertThat(fixture.inbound.context.getBean(IvrActivationConfirmRepository.class).hasOpenCurrentBindingRisk(fixture.inbound.binding, witness)).isFalse();
                assertThat(fixture.dsl().fetchSingle("SELECT count(*) AS locks FROM pg_locks WHERE pid=pg_backend_pid() AND locktype='tuple'").get("locks", Long.class)).isZero();
                repository.restore(witness); return null;
            });
            var request = fixture.original("observed-owner-switches");
            var roles = new ArrayList<String>(); var identities = new HashSet<String>(); var connections = Collections.newSetFromMap(new IdentityHashMap<Connection, Boolean>());
            fixture.dsl().configuration().set(new org.jooq.impl.DefaultExecuteListener() {
                @Override public void resultEnd(org.jooq.ExecuteContext context) {
                    if (context.result() == null || context.result().isEmpty() || context.result().field("transaction_id") == null || context.result().field("role") == null) return;
                    var row = context.result().getFirst(); roles.add(row.get("role", String.class));
                    identities.add(row.get("login", String.class) + ":" + row.get("pid", Integer.class) + ":" + row.get("transaction_id", Long.class));
                    connections.add(((ConnectionHolder) TransactionSynchronizationManager.getResource(fixture.source())).getConnection());
                }
            });
            fixture.service().confirmIvrActivation(request); fixture.assertAccepted();
            assertThat(roles).contains("ivr_role", "subject_number_role", "activation_consent_role", "entitlement_metering_role", fixture.inbound.login);
            assertThat(identities).hasSize(1); assertThat(connections).hasSize(1); assertThat(roles.getLast()).isEqualTo(fixture.inbound.login);
        }
    }
    @Test void requiresMandatoryOwnerCallsAndRejectsForeignManager() throws Exception {
        try (var fixture = new IvrActivationConfirmFixture()) {
            fixture.start(false); var risk = fixture.inbound.context.getBean(IvrActivationConfirmRepository.class);
            assertThatThrownBy(() -> risk.hasOpenCurrentBindingRisk(fixture.inbound.binding, new IvrInboundResolveRepository.Witness(fixture.inbound.login, 1, 1))).isInstanceOf(RuntimeException.class);
            assertThatThrownBy(() -> fixture.inbound.context.getBean(IvrActivationTrial.class).currentPolicy(new IvrActivationTrial.Witness(fixture.inbound.login, 1, 1))).isInstanceOf(RuntimeException.class);
            assertThatThrownBy(() -> fixture.write().execute(status -> {
                var repository = repository(fixture); var witness = repository.begin(false);
                try { return risk.hasOpenCurrentBindingRisk(fixture.inbound.binding, new IvrInboundResolveRepository.Witness(witness.login(), witness.pid() + 1, witness.transactionId())); }
                finally { repository.restore(witness); }
            })).isInstanceOf(IvrInboundResolveException.class);
            var foreign = new org.springframework.jdbc.datasource.DriverManagerDataSource(fixture.inbound.database.url, fixture.inbound.login, fixture.inbound.password);
            var transaction = new org.springframework.transaction.support.TransactionTemplate(new org.springframework.jdbc.datasource.DataSourceTransactionManager(foreign));
            assertThatThrownBy(() -> transaction.execute(status -> risk.hasOpenCurrentBindingRisk(fixture.inbound.binding, new IvrInboundResolveRepository.Witness(fixture.inbound.login, 1, 1)))).isInstanceOf(RuntimeException.class);
            assertThatThrownBy(() -> fixture.write().execute(status -> {
                var repository = repository(fixture); var witness = repository.begin(false);
                fixture.dsl().execute("SET LOCAL ROLE entitlement_metering_role");
                return risk.hasOpenCurrentBindingRisk(fixture.inbound.binding, witness);
            })).isInstanceOf(IvrInboundResolveException.class);
            fixture.write().execute(status -> {
                assertThat(fixture.dsl().fetchSingle("SELECT current_user AS role").get("role", String.class)).isEqualTo(fixture.inbound.login);return null;
            });
        }
    }
    @Test void acceptsOnlyFourExactSafeSetMemberships() throws Exception {
        try (var fixture = new IvrActivationConfirmFixture()) {
            fixture.start(false); repository(fixture).validateStartup();
            try (var connection = fixture.inbound.database.admin()) {
                assertThat(one(connection, "SELECT string_agg(target.rolname,',' ORDER BY target.rolname) FROM pg_auth_members edge JOIN pg_roles target ON target.oid=edge.roleid JOIN pg_roles login ON login.oid=edge.member WHERE login.rolname='" + fixture.inbound.login + "' AND NOT edge.admin_option AND NOT edge.inherit_option AND edge.set_option"))
                        .isEqualTo("activation_consent_role,entitlement_metering_role,ivr_role,subject_number_role");
            }
        }
    }
    @Test void rejectsMissingExtraAdminInheritAndIndirectRoleDrift() throws Exception {
        for (String role : List.of("ivr_role", "subject_number_role", "activation_consent_role", "entitlement_metering_role"))
            drift("REVOKE " + role + " FROM LOGIN_NAME", "GRANT " + role + " TO LOGIN_NAME WITH ADMIN FALSE, INHERIT FALSE, SET TRUE");
        drift("GRANT catalog_order_role TO LOGIN_NAME WITH ADMIN FALSE, INHERIT FALSE, SET TRUE", "REVOKE catalog_order_role FROM LOGIN_NAME");
        drift("GRANT ivr_role TO LOGIN_NAME WITH ADMIN TRUE, INHERIT FALSE, SET TRUE", "GRANT ivr_role TO LOGIN_NAME WITH ADMIN FALSE, INHERIT FALSE, SET TRUE");
        drift("ALTER ROLE LOGIN_NAME INHERIT", "ALTER ROLE LOGIN_NAME NOINHERIT");
        drift("GRANT catalog_order_role TO subject_number_role WITH ADMIN FALSE, INHERIT FALSE, SET TRUE", "REVOKE catalog_order_role FROM subject_number_role");
    }
    @Test void rejectsDirectPrivilegesOwnershipAndUnsafeRoleSettings() throws Exception {
        drift("GRANT SELECT(id) ON subject_number.subject_risk_state TO LOGIN_NAME", "REVOKE SELECT(id) ON subject_number.subject_risk_state FROM LOGIN_NAME");
        drift("ALTER ROLE LOGIN_NAME SET search_path TO public", "ALTER ROLE LOGIN_NAME RESET search_path");
        drift("CREATE SCHEMA pa52_owned AUTHORIZATION LOGIN_NAME", "DROP SCHEMA pa52_owned");
    }
    @Test void provesIvrCannotWriteForeignTablesAndOwnersCannotWriteIvr() throws Exception {
        try (var fixture = new IvrActivationConfirmFixture()) {
            fixture.start(false);
            try (var connection = fixture.source().getConnection()) {
                connection.setAutoCommit(false);
                for (String role : List.of("ivr_role", "activation_consent_role", "entitlement_metering_role", "subject_number_role")) {
                    execute(connection, "SET LOCAL ROLE " + role);
                    List<String> forbidden = role.equals("ivr_role") ? List.of(
                            "SELECT id,source,observed_at,cleared_at FROM subject_number.subject_risk_state",
                            "INSERT INTO subject_number.subject_risk_state DEFAULT VALUES",
                            "UPDATE subject_number.subject_risk_state SET state='CLEARED' WHERE false",
                            "DELETE FROM subject_number.subject_risk_state WHERE false",
                            "UPDATE activation_consent.service_activation SET status='ACTIVE' WHERE false")
                            : List.of("UPDATE ivr.inbound_session SET status='CONFIRMED' WHERE false");
                    for (String sql : forbidden) {
                        var savepoint = connection.setSavepoint();
                        assertThatThrownBy(() -> execute(connection, sql)).isInstanceOfSatisfying(SQLException.class, failure -> assertThat(failure.getSQLState()).isEqualTo("42501"));
                        connection.rollback(savepoint); connection.releaseSavepoint(savepoint);
                    }
                    if (role.equals("ivr_role")) assertThat(one(connection, "SELECT EXISTS(SELECT 1 FROM subject_number.subject_risk_state WHERE caller_number_binding_id='" + fixture.inbound.binding + "' AND state='OPEN')::text")).isEqualTo("false");
                    for (String relation : role.equals("ivr_role") ? List.of("activation_consent.consent_record", "activation_consent.service_activation", "activation_consent.service_activation_transition", "entitlement_metering.trial_grant", "entitlement_metering.entitlement_grant", "entitlement_metering.entitlement_balance", "entitlement_metering.usage_reservation") : List.of("ivr.ivr_decision", "ivr.inbound_session", "ivr.outbound_call_task")) {
                        for (String sql : List.of("SELECT * FROM " + relation, "INSERT INTO " + relation + " DEFAULT VALUES", "UPDATE " + relation + " SET id=id WHERE false")) {
                            var savepoint = connection.setSavepoint();
                            assertThatThrownBy(() -> execute(connection, sql)).as(role + " cannot execute " + sql).isInstanceOfSatisfying(SQLException.class, failure -> assertThat(failure.getSQLState()).isEqualTo("42501"));
                            connection.rollback(savepoint); connection.releaseSavepoint(savepoint);
                        }
                    }
                }
                connection.rollback();
            }
        }
    }
    @Test void provisionsOnlyOneAddedExistingRoleMembership() throws Exception {
        try (var fixture = new IvrActivationConfirmFixture()) {
            fixture.start(false);
            try (var connection = fixture.inbound.database.admin()) {
                execute(connection, "REVOKE activation_consent_role FROM " + fixture.inbound.login);
                assertThatThrownBy(() -> repository(fixture).validateStartup()).isInstanceOf(IvrInboundResolveException.class);
                execute(connection, "GRANT activation_consent_role TO " + fixture.inbound.login + " WITH ADMIN FALSE, INHERIT FALSE, SET TRUE");
                repository(fixture).validateStartup();
                assertThat(one(connection, "SELECT count(*) FROM pg_roles WHERE rolname IN ('ivr_role','activation_consent_role','entitlement_metering_role','subject_number_role')")).isEqualTo("4");
            }
        }
    }
    @Test void preservesMigrationsFunctionsAclAndCustomerTrialBehavior() throws Exception {
        try (var fixture = new IvrActivationConfirmFixture()) {
            fixture.start(false); var request = fixture.original("immutable-trial"); fixture.service().confirmIvrActivation(request);
            String before = fixture.inbound.scalar("SELECT row_to_json(row)::text FROM entitlement_metering.trial_grant row")
                    + fixture.inbound.scalar("SELECT row_to_json(row)::text FROM entitlement_metering.entitlement_grant row");
            assertThat(fixture.inbound.scalar("SELECT row_to_json(row)::text FROM entitlement_metering.trial_grant row")
                    + fixture.inbound.scalar("SELECT row_to_json(row)::text FROM entitlement_metering.entitlement_grant row")).isEqualTo(before);
            assertThat(fixture.inbound.scalar("SELECT count(*) FROM flyway_schema_history WHERE success AND version IS NOT NULL")).isEqualTo("24");
            assertThat(fixture.inbound.scalar("SELECT (grant_row.source_ref_id=trial.trial_policy_version_id AND grant_row.source_ref_id<>trial.id)::text FROM entitlement_metering.trial_grant trial JOIN entitlement_metering.entitlement_grant grant_row ON grant_row.id=trial.entitlement_grant_id")).isEqualTo("true");
            try (var connection = fixture.inbound.database.admin()) {
                assertThatThrownBy(() -> execute(connection, "UPDATE entitlement_metering.entitlement_grant SET source_ref_id=(SELECT id FROM entitlement_metering.trial_grant)"))
                        .isInstanceOfSatisfying(SQLException.class, failure -> assertThat(failure.getSQLState()).isEqualTo("P0001"));
                assertThatThrownBy(() -> execute(connection, "UPDATE entitlement_metering.trial_grant SET trial_policy_version_id=?", UUID.randomUUID()))
                        .isInstanceOfSatisfying(SQLException.class, failure -> assertThat(failure.getSQLState()).isEqualTo("P0001"));
            }
            try (var connection = fixture.inbound.database.admin()) { execute(connection, "UPDATE entitlement_metering.trial_policy_version SET enabled=false,revision=revision+1"); }
            fixture.service().confirmIvrActivation(fixture.event(request, "immutable-alias"));
            assertThat(fixture.inbound.scalar("SELECT row_to_json(row)::text FROM entitlement_metering.trial_grant row")
                    + fixture.inbound.scalar("SELECT row_to_json(row)::text FROM entitlement_metering.entitlement_grant row")).isEqualTo(before);
        }
    }
    @Test void preservesPa25BeforeProvisioningAndRejectsAfterBothTopologies() throws Exception {
        try (var fixture = new IvrActivationConfirmFixture()) {
            fixture.start(false);
            for (boolean four : List.of(false, true)) {
                try (var connection = fixture.inbound.database.admin()) {
                    if (!four) execute(connection, "REVOKE activation_consent_role FROM " + fixture.inbound.login);
                    else execute(connection, "GRANT activation_consent_role TO " + fixture.inbound.login + " WITH ADMIN FALSE, INHERIT FALSE, SET TRUE");
                }
                String before = pa25State(fixture);
                for (String mode : List.of("check", "apply")) {
                    var result = fixture.inbound.database.psql(mode);
                    assertThat(result.getExitCode()).as("PA25 %s four=%s", mode, four).isNotZero();
                    assertThat(result.getStdout() + result.getStderr()).as("PA25 %s four=%s", mode, four).contains("PA25_TOPOLOGY_REJECTED");
                    assertThat(pa25State(fixture)).as("PA25 %s four=%s leaves catalogs/history unchanged", mode, four).isEqualTo(before);
                }
            }
        }
    }
    private String pa25State(IvrActivationConfirmFixture fixture) throws Exception {
        return fixture.inbound.scalar("SELECT jsonb_build_object("
                + "'roles',(SELECT jsonb_agg(to_jsonb(row) ORDER BY oid) FROM pg_roles row),"
                + "'memberships',(SELECT jsonb_agg(to_jsonb(row) ORDER BY roleid,member,grantor) FROM pg_auth_members row),"
                + "'schemas',(SELECT jsonb_agg(jsonb_build_array(oid,nspowner,nspacl) ORDER BY oid) FROM pg_namespace),"
                + "'relations',(SELECT jsonb_agg(jsonb_build_array(oid,relowner,relacl) ORDER BY oid) FROM pg_class),"
                + "'columns',(SELECT jsonb_agg(jsonb_build_array(attrelid,attnum,attacl) ORDER BY attrelid,attnum) FROM pg_attribute WHERE attacl IS NOT NULL),"
                + "'routines',(SELECT jsonb_agg(jsonb_build_array(oid,proowner,proacl,proconfig,prosecdef) ORDER BY oid) FROM pg_proc),"
                + "'defaults',(SELECT jsonb_agg(to_jsonb(row) ORDER BY oid) FROM pg_default_acl row),"
                + "'databases',(SELECT jsonb_agg(jsonb_build_array(oid,datdba,datacl) ORDER BY oid) FROM pg_database),"
                + "'roleSettings',(SELECT jsonb_agg(to_jsonb(row) ORDER BY setdatabase,setrole) FROM pg_db_role_setting row),"
                + "'sessionSettings',(SELECT jsonb_agg(jsonb_build_array(name,setting,source) ORDER BY name) FROM pg_settings WHERE name IN ('role','search_path','session_replication_role','row_security','default_transaction_read_only')),"
                + "'history',(SELECT jsonb_agg(to_jsonb(row) ORDER BY installed_rank) FROM flyway_schema_history row))::text");
    }
    @Test void rejectsStartupAndCurrentTransactionCredentialDrift() throws Exception {
        drift("GRANT activation_consent_role TO LOGIN_NAME WITH ADMIN FALSE, INHERIT TRUE, SET TRUE", "GRANT activation_consent_role TO LOGIN_NAME WITH ADMIN FALSE, INHERIT FALSE, SET TRUE");
        drift("GRANT activation_consent_role TO LOGIN_NAME WITH ADMIN FALSE, INHERIT FALSE, SET FALSE", "GRANT activation_consent_role TO LOGIN_NAME WITH ADMIN FALSE, INHERIT FALSE, SET TRUE");
    }
}
