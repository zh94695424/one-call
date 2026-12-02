package com.onecall.archtests.container;

import static org.assertj.core.api.Assertions.*;
import static com.onecall.archtests.container.CustomerBusinessNumbersFixture.*;
import static com.onecall.archtests.container.OperationsIvrSessionReadFixture.one;
import com.onecall.core.operations_iam.subjectread.OperationsReadContext;
import java.sql.*;
import java.util.*;
import org.junit.jupiter.api.*;

class OperationsAuditReadRoleLeastPrivilegeIT {
    static final OperationsAuditReadFixture fixture = new OperationsAuditReadFixture();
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
        denied(null, "SELECT id FROM audit.audit_fact", "42501", false);
        denied("operations_iam_role", "SELECT id FROM audit.audit_fact", "42501", false);
        denied("operations_iam_role", "SELECT id FROM entitlement_metering.trial_policy_version", "42501", false);
        for (String role : List.of("audit_owner", "entitlement_metering_owner", "customer_iam_role",
                "platform_reliability_owner", "operations_service_role"))
            denied(null, "SET LOCAL ROLE " + role, "42501", false);
        fixture.append(fixture.time, "SYSTEM", null, "SEED_PRIVILEGE", "SYSTEM", null, null, null, "{\"status\":\"ACTIVE\"}", null, null);
        try (var connection = fixture.runtime()) {
            connection.setAutoCommit(false);
            execute(connection, "SET LOCAL ROLE audit_reader_role");
            assertThat(one(connection, "SELECT count(*) FROM audit.audit_fact")).isEqualTo("1");
            assertThat(one(connection, "SELECT current_user||'|'||session_user")).isEqualTo("audit_reader_role|" + fixture.login);
            connection.rollback();
        }
    }
    @Test void readOnlyTransactionDeniesWritesAndRowLocksWithoutPretendingOwnersAreReadOnly() throws Exception {
        fixture.append(fixture.time, "SYSTEM", null, "SEED_PRIVILEGE", "SYSTEM", null, null, null, "{\"status\":\"ACTIVE\"}", null, null);
        for (String sql : List.of("UPDATE audit.audit_fact SET reason_code='X'",
                "DELETE FROM audit.audit_fact",
                "TRUNCATE audit.audit_fact",
                "SELECT id FROM audit.audit_fact FOR UPDATE",
                "SELECT id FROM audit.audit_fact FOR SHARE",
                "INSERT INTO audit.audit_fact(id,occurred_at,actor_type,action_code,object_type) VALUES (gen_random_uuid(),now(),'SYSTEM','SEED_DENIED','SYSTEM')"))
            denied("audit_reader_role", sql, "25006", true);
        for (String sql : List.of("UPDATE audit.audit_fact SET reason_code='X'",
                "DELETE FROM audit.audit_fact",
                "TRUNCATE audit.audit_fact",
                "INSERT INTO audit.audit_fact(id,occurred_at,actor_type,action_code,object_type) VALUES (gen_random_uuid(),now(),'SYSTEM','SEED_DENIED','SYSTEM')",
                "SELECT audit.append_fact(now(),'SYSTEM',NULL,'SEED_DENIED','SYSTEM',NULL,NULL,NULL,NULL,NULL,NULL)"))
            denied("audit_reader_role", sql, "42501", false);
        denied("audit_reader_role", "CREATE TABLE audit.pa45_denied(id integer)", "42501", false);
        fixture.assertCount(1);
    }
    @Test void auditScopeWitnessesOneReadOnlyRepeatableReadBackendAndRestoresAfterFailure() throws Exception {
        fixture.transaction.execute(status -> {
            fixture.scope.enter();
            try {
                int backend = fixture.dsl.fetchSingle("SELECT pg_backend_pid()").get(0, Integer.class);
                for (var role : List.of(OperationsReadContext.Role.AUDIT)) {
                    fixture.scope.scoped(role, () -> {
                        assertThat(fixture.dsl.fetchSingle("SELECT current_user").get(0, String.class)).isEqualTo("audit_reader_role");
                        assertThat(fixture.dsl.fetchSingle("SELECT session_user").get(0, String.class)).isEqualTo(fixture.login);
                        assertThat(fixture.dsl.fetchSingle("SELECT pg_backend_pid()").get(0, Integer.class)).isEqualTo(backend);
                        assertThat(fixture.dsl.fetchSingle("SHOW transaction_read_only").get(0, String.class)).isEqualTo("on");
                        assertThat(fixture.dsl.fetchSingle("SHOW transaction_isolation").get(0, String.class)).isEqualTo("repeatable read");
                        return null;
                    });
                    assertThat(fixture.dsl.fetchSingle("SELECT current_user").get(0, String.class)).isEqualTo("operations_iam_role");
                    assertThatThrownBy(() -> fixture.scope.scoped(role, () -> { throw new IllegalStateException("SYNTHETIC"); }))
                            .isInstanceOf(IllegalStateException.class);
                    assertThat(fixture.dsl.fetchSingle("SELECT current_user").get(0, String.class)).isEqualTo("operations_iam_role");
                }
            } finally { fixture.scope.exit(); }
            assertThat(fixture.dsl.fetchSingle("SELECT current_user").get(0, String.class)).isEqualTo(fixture.login);
            return null;
        });
    }
    @Test void constraintsRejectImpossibleAuditFactsWithoutDisablingAnything() throws Exception {
        UUID identity = fixture.append(fixture.time, "SYSTEM", null, "SEED_CONSTRAINT", "SYSTEM", null, null, null, "{\"status\":\"ACTIVE\"}", null, null);
        try (var connection = fixture.admin()) {
            for (String sql : List.of(
                    "SELECT audit.append_fact(now(),'ACCOUNT',NULL,'SEED_DENIED','SYSTEM',NULL,NULL,NULL,NULL,NULL,NULL)",
                    "SELECT audit.append_fact(now(),'EMPLOYEE','" + fixture.employee + "','SEED_DENIED','SYSTEM',NULL,NULL,NULL,NULL,NULL,NULL)",
                    "SELECT audit.append_fact(now(),'SYSTEM',NULL,'bad_code','SYSTEM',NULL,NULL,NULL,NULL,NULL,NULL)",
                    "SELECT audit.append_fact(now(),'SYSTEM',NULL,'SEED_DENIED','SUBJECT',NULL,NULL,NULL,NULL,NULL,NULL)",
                    "SELECT audit.append_fact(now(),'SYSTEM',NULL,'SEED_DENIED','SYSTEM',NULL,NULL,'123'::jsonb,NULL,NULL,NULL)",
                    "SELECT audit.append_fact(now(),'SYSTEM',NULL,'SEED_DENIED','SYSTEM',NULL,NULL,'{\"phone\":\"x\"}'::jsonb,NULL,NULL,NULL)",
                    "SELECT audit.append_fact(now(),'SYSTEM',NULL,'SEED_DENIED','SYSTEM',NULL,NULL,'{\"enc\":\"v1.a.b\",\"status\":\"ACTIVE\"}'::jsonb,NULL,NULL,NULL)",
                    "SELECT audit.append_fact(now(),'SYSTEM',NULL,'SEED_DENIED','SYSTEM',NULL,NULL,'{\"enc\":\"bad\"}'::jsonb,NULL,NULL,NULL)",
                    "SELECT audit.append_fact(now(),'SYSTEM',NULL,'SEED_DENIED','SYSTEM',NULL,' ',NULL,NULL,NULL,NULL)"))
                assertThatThrownBy(() -> execute(connection, sql)).as(sql)
                        .isInstanceOfSatisfying(SQLException.class, failure -> assertThat(failure.getSQLState()).isEqualTo("P0001"));
            assertThatThrownBy(() -> execute(connection, "UPDATE audit.audit_fact SET reason_code='X' WHERE id='" + identity + "'"))
                    .isInstanceOfSatisfying(SQLException.class, failure -> assertThat(failure.getSQLState()).isEqualTo("P0001"));
            assertThatThrownBy(() -> execute(connection, "DELETE FROM audit.audit_fact WHERE id='" + identity + "'"))
                    .isInstanceOfSatisfying(SQLException.class, failure -> assertThat(failure.getSQLState()).isEqualTo("P0001"));
        }
        fixture.assertCount(1);
    }
}
