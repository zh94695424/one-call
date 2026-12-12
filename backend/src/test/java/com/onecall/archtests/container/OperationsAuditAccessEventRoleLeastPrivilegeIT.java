package com.onecall.archtests.container;

import static org.assertj.core.api.Assertions.*;
import static com.onecall.archtests.container.CustomerBusinessNumbersFixture.execute;
import static com.onecall.archtests.container.OperationsIvrSessionReadFixture.one;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;
import java.util.UUID;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.postgresql.util.PSQLException;

class OperationsAuditAccessEventRoleLeastPrivilegeIT {
    static final String TUPLE = "operations_iam_role|routine|audit.append_access_event(uuid,timestamp with time zone,text,text,uuid,text,text)||EXECUTE|audit_owner|false";
    private static final String INSERT = "INSERT INTO audit.audit_access_event(id,trace_id,occurred_at,action_code,actor_type,actor_id,object_type,reason_code,request_fingerprint) VALUES (gen_random_uuid(),?::uuid,'2026-11-30T00:00:00.123456Z',?,?,?::uuid,'AUDIT',?,?)";
    private static final String APPEND = "SELECT audit.append_access_event(?::uuid,'2026-11-30T00:00:00.123456Z',?,?,?::uuid,?,?)";
    private static final UUID ACTOR = new UUID(46, 1);
    private CustomerBusinessNumbersFixture fixture;

    static Set<String> current450Oracle() {
        var result = new TreeSet<>(CustomerOrderReadPrivilegesIT.current449Oracle());
        assertThat(result.add(TUPLE)).isTrue();
        assertThat(result).hasSize(450);
        return Set.copyOf(result);
    }
    static Set<String> cancelIdentityDeltaOracle() {
        return Set.of(
                "ivr_role|column|ivr.outbound_call_task|cancel_idempotency_key|UPDATE|ivr_owner|false",
                "ivr_role|column|ivr.outbound_call_task|cancel_request_fingerprint|UPDATE|ivr_owner|false");
    }
    static Set<String> current452Oracle() {
        var result = new TreeSet<>(current450Oracle());
        assertThat(result.addAll(cancelIdentityDeltaOracle())).isTrue();
        assertThat(result).hasSize(452);
        assertThat(result.stream().filter(tuple -> tuple.startsWith("ivr_role|"))).hasSize(108);
        assertThat(result.stream().filter(tuple -> tuple.startsWith("customer_iam_role|"))).hasSize(92);
        return Set.copyOf(result);
    }
    @BeforeEach void start() throws Exception {
        fixture = new CustomerBusinessNumbersFixture(); fixture.start(null);
        try (var connection = fixture.admin()) { execute(connection, "ALTER ROLE pa36_operations PASSWORD '" + fixture.password + "'"); }
    }
    @AfterEach void stop() { if (fixture != null) fixture.close(); }
    private String contents(Connection connection) throws Exception {
        return one(connection, "SELECT coalesce(string_agg(row_to_json(event)::text,E'\\n' ORDER BY id),'EMPTY') FROM audit.audit_access_event event");
    }
    private void direct(Connection connection, String action, String actor, UUID actorId, String reason) throws Exception {
        execute(connection, INSERT, UUID.randomUUID(), action, actor, actorId, reason, "a".repeat(64));
    }
    private String append(Connection connection, UUID trace, String action, String actor, UUID actorId, String reason, String fingerprint) throws Exception {
        try (var statement = connection.prepareStatement(APPEND)) {
            statement.setObject(1, trace); statement.setString(2, action); statement.setString(3, actor);
            statement.setObject(4, actorId); statement.setString(5, reason); statement.setString(6, fingerprint);
            try (var rows = statement.executeQuery()) { assertThat(rows.next()).isTrue(); return rows.getString(1); }
        }
    }
    private void sixDirectControls(Connection connection) throws Exception {
        direct(connection, "AUDIT_READ", "EMPLOYEE", ACTOR, null);
        direct(connection, "AUDIT_READ_DENIED", "SERVICE", null, "UNAUTHENTICATED");
        for (String reason : List.of("FORBIDDEN", "VALIDATION_FAILED", "CURSOR_INVALID", "CURSOR_FILTER_MISMATCH"))
            direct(connection, "AUDIT_READ_DENIED", "EMPLOYEE", ACTOR, reason);
        assertThat(one(connection, "SELECT count(*) FROM audit.audit_access_event")).isEqualTo("6");
    }
    private void nullReasonRejected(String actor, UUID actorId) throws Exception {
        try (var connection = fixture.admin()) {
            connection.setAutoCommit(false); execute(connection, "SET LOCAL ROLE audit_owner");
            assertThat(one(connection, "SELECT current_user")).isEqualTo("audit_owner");
            sixDirectControls(connection);
            String before = contents(connection);
            var savepoint = connection.setSavepoint();
            assertThatThrownBy(() -> direct(connection, "AUDIT_READ_DENIED", actor, actorId, null))
                    .isInstanceOfSatisfying(PSQLException.class, failure -> {
                        assertThat(failure.getSQLState()).isEqualTo("23514");
                        assertThat(failure.getServerErrorMessage().getConstraint()).isEqualTo("ck_audit_access_event_lifecycle");
                    });
            connection.rollback(savepoint);
            assertThat(contents(connection)).isEqualTo(before);
            assertThat(one(connection, "SELECT count(*) FROM audit.audit_access_event")).isEqualTo("6");
            var functionSavepoint = connection.setSavepoint();
            assertThatThrownBy(() -> append(connection, UUID.randomUUID(), "AUDIT_READ_DENIED", actor, actorId, null, "a".repeat(64)))
                    .isInstanceOfSatisfying(SQLException.class, failure -> {
                        assertThat(failure.getSQLState()).isEqualTo("P0001");
                        assertThat(failure.getMessage()).contains("AUDIT_ACCESS_ARGUMENT_INVALID");
                    });
            connection.rollback(functionSavepoint);
            assertThat(contents(connection)).isEqualTo(before);
            for (String mutation : List.of("UPDATE audit.audit_access_event SET reason_code=NULL", "DELETE FROM audit.audit_access_event", "TRUNCATE audit.audit_access_event")) {
                var mutationSavepoint = connection.setSavepoint();
                assertThatThrownBy(() -> execute(connection, mutation)).isInstanceOfSatisfying(SQLException.class, failure -> {
                    assertThat(failure.getSQLState()).isEqualTo("P0001"); assertThat(failure.getMessage()).contains("AUDIT_APPEND_ONLY");
                });
                connection.rollback(mutationSavepoint);
                assertThat(contents(connection)).isEqualTo(before);
            }
            connection.rollback();
        }
    }
    @Test void serviceDenialWithNullReasonIsRejectedByTotalOwnerCheck() throws Exception { nullReasonRejected("SERVICE", null); }
    @Test void employeeDenialWithNullReasonIsRejectedByTotalOwnerCheck() throws Exception { nullReasonRejected("EMPLOYEE", ACTOR); }
    @Test void allSixLifecycleClassesHaveDirectAndFunctionParity() throws Exception {
        try (var connection = fixture.admin()) {
            execute(connection, "SET ROLE audit_owner"); sixDirectControls(connection);
            append(connection, UUID.randomUUID(), "AUDIT_READ", "EMPLOYEE", ACTOR, null, "a".repeat(64));
            append(connection, UUID.randomUUID(), "AUDIT_READ_DENIED", "SERVICE", null, "UNAUTHENTICATED", "a".repeat(64));
            for (String reason : List.of("FORBIDDEN", "VALIDATION_FAILED", "CURSOR_INVALID", "CURSOR_FILTER_MISMATCH"))
                append(connection, UUID.randomUUID(), "AUDIT_READ_DENIED", "EMPLOYEE", ACTOR, reason, "a".repeat(64));
            assertThat(one(connection, "SELECT count(*) FROM audit.audit_access_event")).isEqualTo("12");
        }
    }
    @Test void functionRejectsInvalidDomainsAndCrossedLifecycleArguments() throws Exception {
        try (var connection = fixture.admin()) {
            connection.setAutoCommit(false); execute(connection, "SET LOCAL ROLE operations_iam_role");
            Object[][] cases = {
                {"ARBITRARY", "EMPLOYEE", ACTOR, null}, {null, "EMPLOYEE", ACTOR, null},
                {"AUDIT_READ", "ROBOT", ACTOR, null}, {"AUDIT_READ", null, ACTOR, null},
                {"AUDIT_READ", "EMPLOYEE", null, null}, {"AUDIT_READ", "EMPLOYEE", ACTOR, "FORBIDDEN"},
                {"AUDIT_READ_DENIED", "EMPLOYEE", ACTOR, "UNAUTHENTICATED"},
                {"AUDIT_READ_DENIED", "SERVICE", null, "FORBIDDEN"},
                {"AUDIT_READ_DENIED", "SERVICE", ACTOR, "UNAUTHENTICATED"},
                {"AUDIT_READ_DENIED", "EMPLOYEE", ACTOR, "ARBITRARY"}
            };
            for (Object[] values : cases) {
                var savepoint = connection.setSavepoint();
                assertThatThrownBy(() -> append(connection, UUID.randomUUID(), (String) values[0], (String) values[1], (UUID) values[2], (String) values[3], "a".repeat(64)))
                        .isInstanceOfSatisfying(SQLException.class, failure -> {
                            assertThat(failure.getSQLState()).isEqualTo("P0001"); assertThat(failure.getMessage()).contains("AUDIT_ACCESS_ARGUMENT_INVALID");
                        });
                connection.rollback(savepoint);
            }
            for (String sql : List.of("SELECT audit.append_access_event(NULL,now(),'AUDIT_READ','EMPLOYEE',gen_random_uuid(),NULL,repeat('a',64))",
                    "SELECT audit.append_access_event(gen_random_uuid(),NULL,'AUDIT_READ','EMPLOYEE',gen_random_uuid(),NULL,repeat('a',64))",
                    "SELECT audit.append_access_event(gen_random_uuid(),now(),'AUDIT_READ','EMPLOYEE',gen_random_uuid(),NULL,'BAD')")) {
                var savepoint = connection.setSavepoint();
                assertThatThrownBy(() -> execute(connection, sql)).isInstanceOfSatisfying(SQLException.class,
                        failure -> assertThat(failure.getSQLState()).isEqualTo("P0001"));
                connection.rollback(savepoint);
            }
            connection.rollback();
        }
    }
    @Test void directOwnerDomainConstraintsCannotBeBypassed() throws Exception {
        try (var connection = fixture.admin()) {
            connection.setAutoCommit(false); execute(connection, "SET LOCAL ROLE audit_owner");
            for (String[] values : List.of(new String[]{"'ARBITRARY'", "'EMPLOYEE'", "'AUDIT'", "NULL", "repeat('a',64)", "action"},
                    new String[]{"'AUDIT_READ'", "'ROBOT'", "'AUDIT'", "NULL", "repeat('a',64)", "actor_type"},
                    new String[]{"'AUDIT_READ'", "'EMPLOYEE'", "'ORDER'", "NULL", "repeat('a',64)", "object_type"},
                    new String[]{"'AUDIT_READ_DENIED'", "'EMPLOYEE'", "'AUDIT'", "'ARBITRARY'", "repeat('a',64)", "lifecycle"},
                    new String[]{"'AUDIT_READ'", "'EMPLOYEE'", "'AUDIT'", "NULL", "'BAD'", "fingerprint"})) {
                var savepoint = connection.setSavepoint();
                String sql = "INSERT INTO audit.audit_access_event VALUES(gen_random_uuid(),gen_random_uuid(),now()," + values[0] + "," + values[1] + ",gen_random_uuid()," + values[2] + "," + values[3] + "," + values[4] + ")";
                assertThatThrownBy(() -> execute(connection, sql)).isInstanceOfSatisfying(PSQLException.class, failure -> {
                    assertThat(failure.getSQLState()).isEqualTo("23514");
                    assertThat(failure.getServerErrorMessage().getConstraint()).isEqualTo("ck_audit_access_event_" + values[5]);
                });
                connection.rollback(savepoint);
            }
            for (String[] values : new String[][] {
                    {"AUDIT_READ", "EMPLOYEE", null, null}, {"AUDIT_READ", "EMPLOYEE", ACTOR.toString(), "FORBIDDEN"},
                    {"AUDIT_READ_DENIED", "EMPLOYEE", ACTOR.toString(), "UNAUTHENTICATED"},
                    {"AUDIT_READ_DENIED", "SERVICE", null, "FORBIDDEN"},
                    {"AUDIT_READ_DENIED", "SERVICE", ACTOR.toString(), "UNAUTHENTICATED"}}) {
                var savepoint = connection.setSavepoint();
                assertThatThrownBy(() -> direct(connection, values[0], values[1], values[2] == null ? null : UUID.fromString(values[2]), values[3]))
                        .isInstanceOfSatisfying(PSQLException.class, failure -> {
                            assertThat(failure.getSQLState()).isEqualTo("23514");
                            assertThat(failure.getServerErrorMessage().getConstraint()).isEqualTo("ck_audit_access_event_lifecycle");
                        });
                connection.rollback(savepoint);
            }
            for (String column : List.of("trace_id", "occurred_at", "action_code", "actor_type", "object_type", "request_fingerprint")) {
                String[] columns = {"id", "trace_id", "occurred_at", "action_code", "actor_type", "actor_id", "object_type", "reason_code", "request_fingerprint"};
                String[] values = {"gen_random_uuid()", "gen_random_uuid()", "now()", "'AUDIT_READ'", "'EMPLOYEE'", "gen_random_uuid()", "'AUDIT'", "NULL", "repeat('a',64)"};
                for (int index = 0; index < columns.length; index++) if (columns[index].equals(column)) values[index] = "NULL";
                String sql = "INSERT INTO audit.audit_access_event VALUES(" + String.join(",", values) + ")";
                var savepoint = connection.setSavepoint();
                assertThatThrownBy(() -> execute(connection, sql)).isInstanceOfSatisfying(PSQLException.class, failure -> {
                    assertThat(failure.getSQLState()).isEqualTo("23502");
                    assertThat(failure.getServerErrorMessage().getColumn()).isEqualTo(column);
                });
                connection.rollback(savepoint);
            }
            assertThat(contents(connection)).isEqualTo("EMPTY"); connection.rollback();
        }
    }
    @Test void runtimeRolesCannotReadOrMutateTableOrLoginExecuteFunction() throws Exception {
        for (String role : List.of("pa36_operations", "operations_iam_role", "audit_reader_role")) {
            try (var connection = java.sql.DriverManager.getConnection(fixture.url, "pa36_operations", fixture.password)) {
                connection.setAutoCommit(false);
                if (!role.equals("pa36_operations")) execute(connection, "SET LOCAL ROLE " + role);
                for (String sql : List.of("SELECT * FROM audit.audit_access_event", "UPDATE audit.audit_access_event SET reason_code=NULL",
                        "DELETE FROM audit.audit_access_event", "TRUNCATE audit.audit_access_event",
                        "INSERT INTO audit.audit_access_event DEFAULT VALUES")) {
                    var savepoint = connection.setSavepoint();
                    assertThatThrownBy(() -> execute(connection, sql)).isInstanceOfSatisfying(SQLException.class,
                            failure -> assertThat(failure.getSQLState()).isEqualTo("42501"));
                    connection.rollback(savepoint);
                }
                if (!role.equals("operations_iam_role")) {
                    var savepoint = connection.setSavepoint();
                    assertThatThrownBy(() -> append(connection, UUID.randomUUID(), "AUDIT_READ", "EMPLOYEE", ACTOR, null, "a".repeat(64)))
                            .isInstanceOfSatisfying(SQLException.class, failure -> assertThat(failure.getSQLState()).isEqualTo("42501"));
                    connection.rollback(savepoint);
                }
                connection.rollback();
                assertThat(one(connection, "SELECT current_user||'|'||session_user")).isEqualTo("pa36_operations|pa36_operations");
            }
        }
    }
    @Test void ownerUpdateDeleteAndTruncateAreAppendOnly() throws Exception { nullReasonRejected("SERVICE", null); }
    @Test void identicalReplayHasOneRowAndSameIdentifier() throws Exception {
        try (var connection = fixture.admin()) {
            UUID trace = UUID.randomUUID();
            String identifier = append(connection, trace, "AUDIT_READ", "EMPLOYEE", ACTOR, null, "a".repeat(64));
            String before = contents(connection);
            assertThat(append(connection, trace, "AUDIT_READ", "EMPLOYEE", ACTOR, null, "a".repeat(64))).isEqualTo(identifier);
            assertThat(contents(connection)).isEqualTo(before);
            assertThat(one(connection, "SELECT count(*) FROM audit.audit_access_event")).isEqualTo("1");
        }
    }
    @Test void conflictingReplayPreservesOriginalRow() throws Exception {
        try (var connection = fixture.admin()) {
            UUID trace = UUID.randomUUID(); append(connection, trace, "AUDIT_READ", "EMPLOYEE", ACTOR, null, "a".repeat(64));
            String before = contents(connection);
            assertThatThrownBy(() -> append(connection, trace, "AUDIT_READ_DENIED", "EMPLOYEE", ACTOR, "FORBIDDEN", "b".repeat(64)))
                    .isInstanceOfSatisfying(SQLException.class, failure -> {
                        assertThat(failure.getSQLState()).isEqualTo("P0001"); assertThat(failure.getMessage()).contains("AUDIT_ACCESS_EVENT_CONFLICT");
                    });
            assertThat(contents(connection)).isEqualTo(before);
        }
    }
    @Test void schemaFunctionAndExactAclMatch450TupleBoundary() throws Exception {
        try (var connection = fixture.admin(); var statement = connection.createStatement(); var rows = statement.executeQuery(CustomerCatalogOfferReadPrivilegesIT.ACL)) {
            var actual = new TreeSet<String>(); while (rows.next()) assertThat(actual.add(rows.getString(1))).isTrue();
            assertThat(actual).isEqualTo(current452Oracle());
            assertThat(one(connection, "SELECT pg_get_userbyid(relowner) FROM pg_class WHERE oid='audit.audit_access_event'::regclass")).isEqualTo("audit_owner");
            assertThat(one(connection, "SELECT string_agg(conname,',' ORDER BY conname) FROM pg_constraint WHERE conrelid='audit.audit_access_event'::regclass"))
                    .isEqualTo("ck_audit_access_event_action,ck_audit_access_event_actor_type,ck_audit_access_event_fingerprint,ck_audit_access_event_lifecycle,ck_audit_access_event_object_type,ck_audit_access_event_reason,pk_audit_access_event,uq_audit_access_event_trace");
            assertThat(one(connection, "SELECT string_agg(attname,',' ORDER BY attnum) FROM pg_attribute WHERE attrelid='audit.audit_access_event'::regclass AND attnum>0 AND NOT attisdropped"))
                    .isEqualTo("id,trace_id,occurred_at,action_code,actor_type,actor_id,object_type,reason_code,request_fingerprint");
            assertThat(one(connection, "SELECT string_agg(attname,',' ORDER BY attnum) FROM pg_attribute WHERE attrelid='audit.audit_access_event'::regclass AND attnum>0 AND NOT attisdropped AND NOT attnotnull"))
                    .isEqualTo("actor_id,reason_code");

            assertThat(one(connection, "SELECT pg_get_constraintdef(oid) FROM pg_constraint WHERE conrelid='audit.audit_access_event'::regclass AND conname='ck_audit_access_event_lifecycle'")).contains("IS TRUE");
            assertThat(one(connection, "SELECT count(*) FROM pg_trigger WHERE tgrelid='audit.audit_access_event'::regclass AND NOT tgisinternal AND tgenabled='O'")).isEqualTo("2");
            assertThat(one(connection, "SELECT count(*) FROM pg_default_acl")).isEqualTo("0");
            assertThat(one(connection, "SELECT count(*) FROM pg_proc p, LATERAL aclexplode(coalesce(p.proacl,acldefault('f',p.proowner))) a WHERE p.oid='audit.append_access_event(uuid,timestamptz,text,text,uuid,text,text)'::regprocedure AND a.grantee=0")).isEqualTo("0");
            assertThat(one(connection, "SELECT prosecdef::text||'|'||array_to_string(proconfig,',') FROM pg_proc WHERE oid='audit.append_access_event(uuid,timestamptz,text,text,uuid,text,text)'::regprocedure")).isEqualTo("true|search_path=audit, pg_temp");
        }
        fixture.provision();
    }
    @Test void appendingAccessEventsNeverRecursesIntoFacts() throws Exception {
        try (var connection = fixture.admin()) {
            String before = one(connection, "SELECT count(*) FROM audit.audit_fact");
            append(connection, UUID.randomUUID(), "AUDIT_READ", "EMPLOYEE", ACTOR, null, "a".repeat(64));
            assertThat(one(connection, "SELECT count(*) FROM audit.audit_fact")).isEqualTo(before);
            assertThat(one(connection, "SELECT prosrc FROM pg_proc WHERE oid='audit.append_access_event(uuid,timestamptz,text,text,uuid,text,text)'::regprocedure"))
                    .doesNotContain("append_fact", "audit_fact");
            assertThat(one(connection, "SELECT count(*) FROM flyway_schema_history WHERE success")).isEqualTo("23");
        }
    }
}
