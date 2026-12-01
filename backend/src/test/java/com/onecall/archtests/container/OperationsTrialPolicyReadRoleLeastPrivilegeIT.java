package com.onecall.archtests.container;

import static org.assertj.core.api.Assertions.*;
import static com.onecall.archtests.container.CustomerBusinessNumbersFixture.*;
import static com.onecall.archtests.container.OperationsIvrSessionReadFixture.one;
import com.onecall.core.operations_iam.subjectread.OperationsReadContext.Role;
import java.sql.*;
import java.util.*;
import org.junit.jupiter.api.*;

class OperationsTrialPolicyReadRoleLeastPrivilegeIT {
    static final OperationsTrialPolicyReadFixture fixture = new OperationsTrialPolicyReadFixture();
    String securityBefore;
    @BeforeAll static void start() throws Exception { fixture.start(); }
    @AfterAll static void stop() { fixture.close(); }
    @BeforeEach void reset() throws Exception { fixture.reset(); securityBefore = fixture.securityInventory(); }
    @AfterEach void clean() throws Exception { fixture.clean(); assertThat(fixture.securityInventory()).isEqualTo(securityBefore); }

    private void denied(String role, String sql, String state, boolean readonly) throws Exception {
        try (var connection = fixture.runtime()) {
            connection.setReadOnly(readonly);
            connection.setAutoCommit(false);
            if (role != null) execute(connection, "SET LOCAL ROLE " + role);
            assertThatThrownBy(() -> execute(connection, sql)).isInstanceOfSatisfying(SQLException.class,
                    failure -> assertThat(failure.getSQLState()).isEqualTo(state));
            connection.rollback();
        }
    }
    @Test void provisionedLoginHasExactlyExistingSafeSetEdgesAndNoDirectObjectAccess() throws Exception {
        try (var connection = fixture.admin()) {
            assertThat(one(connection, "SELECT count(*) FROM pg_auth_members m JOIN pg_roles r ON r.oid=m.member WHERE r.rolname='pa36_operations' AND NOT m.admin_option AND NOT m.inherit_option AND m.set_option")).isEqualTo("8");
            assertThat(one(connection, "SELECT string_agg(target.rolname,',' ORDER BY target.rolname) FROM pg_auth_members m JOIN pg_roles member ON member.oid=m.member JOIN pg_roles target ON target.oid=m.roleid WHERE member.rolname='pa36_operations'"))
                    .isEqualTo("activation_consent_role,audit_reader_role,catalog_order_role,entitlement_metering_role,evidence_role,ivr_role,operations_iam_role,subject_number_role");
            var field = EvidenceRoleIvrAssociationAclIT.class.getDeclaredField("ACL"); field.setAccessible(true);
            try (var statement = connection.createStatement(); var rows = statement.executeQuery((String) field.get(null))) {
                var actual = new TreeSet<String>();
                while (rows.next()) actual.add(rows.getString(1));
                assertThat(actual).hasSize(450).isEqualTo(OperationsAuditAccessEventRoleLeastPrivilegeIT.current450Oracle());
            }
        }
        denied(null, "SELECT id FROM entitlement_metering.trial_policy_version", "42501", false);
        denied("operations_iam_role", "SELECT id FROM entitlement_metering.trial_policy_version", "42501", false);
        denied("operations_iam_role", "SELECT id FROM catalog_order.customer_order", "42501", false);
        for (String role : List.of("entitlement_metering_owner", "catalog_order_owner", "customer_iam_role",
                "platform_reliability_owner", "operations_service_role"))
            denied(null, "SET LOCAL ROLE " + role, "42501", false);
    }
    @Test void readOnlyTransactionDeniesWritesAndRowLocksWithoutPretendingOwnersAreReadOnly() throws Exception {
        fixture.policy(1, false, null);
        for (String sql : List.of("UPDATE entitlement_metering.trial_policy_version SET revision=revision+1",
                "DELETE FROM entitlement_metering.trial_policy_version",
                "SELECT id FROM entitlement_metering.trial_policy_version FOR UPDATE",
                "SELECT id FROM entitlement_metering.trial_policy_version FOR SHARE",
                "INSERT INTO entitlement_metering.trial_policy_version(id,campaign_key,version_no,granted_seconds,valid_days,enabled,snapshot,snapshot_sha256,published_by_employee_id,revision) VALUES (gen_random_uuid(),'FIRST-TRIAL',99,3600,30,false,'{}'::jsonb,repeat('a',64),'" + fixture.employee + "',1)"))
            denied("entitlement_metering_role", sql, "25006", true);
        denied("entitlement_metering_role", "CREATE TABLE entitlement_metering.pa44_denied(id integer)", "42501", false);
        denied("entitlement_metering_role", "ALTER DEFAULT PRIVILEGES FOR ROLE entitlement_metering_owner GRANT SELECT ON TABLES TO operations_iam_role", "42501", false);
    }
    @Test void trialScopeWitnessesOneReadOnlyRepeatableReadBackendAndRestoresAfterFailure() throws Exception {
        fixture.transaction.execute(status -> {
            fixture.scope.enter();
            try {
                int backend = fixture.dsl.fetchSingle("SELECT pg_backend_pid()").get(0, Integer.class);
                fixture.scope.scoped(Role.TRIAL, () -> {
                    assertThat(fixture.dsl.fetchSingle("SELECT current_user").get(0, String.class)).isEqualTo("entitlement_metering_role");
                    assertThat(fixture.dsl.fetchSingle("SELECT session_user").get(0, String.class)).isEqualTo(fixture.login);
                    assertThat(fixture.dsl.fetchSingle("SELECT pg_backend_pid()").get(0, Integer.class)).isEqualTo(backend);
                    assertThat(fixture.dsl.fetchSingle("SHOW transaction_read_only").get(0, String.class)).isEqualTo("on");
                    assertThat(fixture.dsl.fetchSingle("SHOW transaction_isolation").get(0, String.class)).isEqualTo("repeatable read");
                    return null;
                });
                assertThat(fixture.dsl.fetchSingle("SELECT current_user").get(0, String.class)).isEqualTo("operations_iam_role");
                assertThatThrownBy(() -> fixture.scope.scoped(Role.TRIAL, () -> { throw new IllegalStateException("SYNTHETIC"); }))
                        .isInstanceOf(IllegalStateException.class);
                assertThat(fixture.dsl.fetchSingle("SELECT current_user").get(0, String.class)).isEqualTo("operations_iam_role");
            } finally { fixture.scope.exit(); }
            assertThat(fixture.dsl.fetchSingle("SELECT current_user").get(0, String.class)).isEqualTo(fixture.login);
            return null;
        });
    }
    @Test void constraintsRejectImpossiblePolicyFactsWithoutDisablingAnything() throws Exception {
        fixture.policy(1, false, null);
        fixture.policy(2, false, null);
        try (var connection = fixture.admin()) {
            assertThatThrownBy(() -> execute(connection, "INSERT INTO entitlement_metering.trial_policy_version(id,campaign_key,version_no,granted_seconds,valid_days,enabled,snapshot,snapshot_sha256,published_by_employee_id,revision) VALUES (gen_random_uuid(),'OTHER',91,3600,30,false,'{}'::jsonb,repeat('a',64),'" + fixture.employee + "',1)"))
                    .isInstanceOfSatisfying(SQLException.class, failure -> assertThat(failure.getSQLState()).isEqualTo("23514"));
            assertThatThrownBy(() -> execute(connection, "INSERT INTO entitlement_metering.trial_policy_version(id,campaign_key,version_no,granted_seconds,valid_days,enabled,snapshot,snapshot_sha256,published_by_employee_id,revision) VALUES (gen_random_uuid(),'FIRST-TRIAL',0,3600,30,false,'{}'::jsonb,repeat('a',64),'" + fixture.employee + "',1)"))
                    .isInstanceOfSatisfying(SQLException.class, failure -> assertThat(failure.getSQLState()).isEqualTo("23514"));
            assertThatThrownBy(() -> execute(connection, "INSERT INTO entitlement_metering.trial_policy_version(id,campaign_key,version_no,granted_seconds,valid_days,enabled,snapshot,snapshot_sha256,published_by_employee_id,revision) VALUES (gen_random_uuid(),'FIRST-TRIAL',2,3600,30,false,'{}'::jsonb,repeat('a',64),'" + fixture.employee + "',1)"))
                    .isInstanceOfSatisfying(SQLException.class, failure -> assertThat(failure.getSQLState()).isEqualTo("23505"));
            assertThatThrownBy(() -> execute(connection, "UPDATE entitlement_metering.trial_policy_version SET campaign_key='OTHER' WHERE version_no=1"))
                    .isInstanceOfSatisfying(SQLException.class, failure -> assertThat(failure.getSQLState()).isEqualTo("P0001"));
            assertThatThrownBy(() -> execute(connection, "UPDATE entitlement_metering.trial_policy_version SET version_no=0 WHERE version_no=1"))
                    .isInstanceOfSatisfying(SQLException.class, failure -> assertThat(failure.getSQLState()).isEqualTo("P0001"));
            assertThatThrownBy(() -> execute(connection, "UPDATE entitlement_metering.trial_policy_version SET version_no=2 WHERE version_no=1"))
                    .isInstanceOfSatisfying(SQLException.class, failure -> assertThat(failure.getSQLState()).isEqualTo("P0001"));
            assertThatThrownBy(() -> execute(connection, "UPDATE operations_iam.employee_account SET role='SUPPORT' WHERE id=?", fixture.employee))
                    .isInstanceOfSatisfying(SQLException.class, failure -> assertThat(failure.getSQLState()).isEqualTo("23514"));
        }
    }
}
