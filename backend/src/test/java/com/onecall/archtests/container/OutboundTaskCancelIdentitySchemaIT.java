package com.onecall.archtests.container;

import static org.assertj.core.api.Assertions.*;
import static com.onecall.archtests.container.CustomerBusinessNumbersFixture.execute;
import static com.onecall.archtests.container.CustomerBusinessNumbersFixture.one;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.sql.*;
import java.time.Instant;
import java.util.*;
import org.flywaydb.core.Flyway;
import org.junit.jupiter.api.*;

@TestInstance(TestInstance.Lifecycle.PER_CLASS)
class OutboundTaskCancelIdentitySchemaIT {
    private static final Path MIGRATION = Path.of("src/main/resources/db/migration/V023__outbound_task_cancel_identity.sql");
    private final CustomerBusinessNumbersFixture fixture = new CustomerBusinessNumbersFixture();
    private final UUID account = UUID.randomUUID(), other = UUID.randomUUID();
    private final UUID subject = UUID.randomUUID(), binding = UUID.randomUUID();
    private final String hmac = "a".repeat(64), login = "pa50_schema_runtime";
    private final String runtimePassword = UUID.randomUUID().toString();
    private static final List<String> RUNTIME_ROLES = List.of("ivr_role", "subject_number_role", "activation_consent_role");
    private boolean behavioralClusterStarted;

    // Migration cases own separate clusters: V001's roles are cluster-global.
    // The other cases share one V023 database and reset only their row data.
    @BeforeEach
    void reset(TestInfo test) throws Exception {
        String name = test.getTestMethod().orElseThrow().getName();
        if (Set.of("upgradesTwentyTwoToTwentyThreeWithPinnedFlywayChecksumAndLfHash",
                "createsFreshTwentyThreeAndRepeatsMigrationWithoutEffects",
                "addsOnlyTwoColumnsThreeChecksOneIndexAndTwoUpdateGrants",
                "preservesGuardOwnerInvokerSearchPathAclAndExactTriggerEnrollment",
                "rollsBackEntireV023DdlAndGrantOnInjectedMigrationFault").contains(name)) return;
        if (!behavioralClusterStarted) {
            startCluster(fixture, null);
            behavioralClusterStarted = true;
            try (var connection = fixture.admin()) {
                execute(connection, "CREATE ROLE " + login + " LOGIN NOINHERIT NOSUPERUSER NOCREATEDB NOCREATEROLE NOREPLICATION NOBYPASSRLS PASSWORD '" + runtimePassword + "'");
                for (String role : RUNTIME_ROLES)
                    execute(connection, "GRANT " + role + " TO " + login + " WITH ADMIN FALSE, INHERIT FALSE, SET TRUE");
            }
        }
        resetRows();
    }

    @AfterAll
    void stop() {
        fixture.close();
    }

    private void startCluster(CustomerBusinessNumbersFixture cluster, String target) throws Exception {
        cluster.postgres.withEnv("POSTGRES_INITDB_ARGS", "--encoding=UTF8 --lc-collate=C --lc-ctype=C");
        cluster.start(target);
        try (var connection = cluster.admin()) {
            assertThat(one(connection, "SHOW server_version_num")).startsWith("16");
            assertThat(one(connection, "SHOW server_encoding")).isEqualTo("UTF8");
        }
    }

    private Flyway flyway(CustomerBusinessNumbersFixture cluster, String target) {
        var configuration = Flyway.configure().dataSource(cluster.url, "fixture_admin", cluster.password)
                .locations("classpath:db/migration");
        if (target != null) configuration.target(target);
        return configuration.load();
    }

    private Connection runtime() throws SQLException {
        return DriverManager.getConnection(fixture.url, login, runtimePassword);
    }

    private void resetRows() throws SQLException {
        try (var connection = fixture.admin()) {
            execute(connection, "TRUNCATE customer_iam.customer_account,subject_number.business_subject,platform.outbox_event CASCADE");
            execute(connection, "INSERT INTO customer_iam.customer_account(id,display_name) VALUES (?,'Customer'),(?,'Other')", account, other);
            seedBinding(connection);
        }
    }

    private void seedBinding(Connection connection) throws SQLException {
        execute(connection, "INSERT INTO subject_number.business_subject(id,owner_account_id,source) VALUES (?,?,'WEB')", subject, account);
        execute(connection, "INSERT INTO subject_number.caller_number_binding(id,subject_id,number_type,number_ciphertext,number_hmac,number_masked,verified_at) VALUES (?,?,'MOBILE','v1.fixture.AAAA',?,'123***45',clock_timestamp())", binding, subject, hmac);
    }

    private String snapshot() throws SQLException {
        try (var connection = fixture.admin()) {
            return one(connection, "SELECT coalesce(jsonb_agg(to_jsonb(task) ORDER BY task.id),'[]'::jsonb)::text FROM ivr.outbound_call_task task")
                    + one(connection, "SELECT coalesce(jsonb_agg(to_jsonb(event) ORDER BY event.id),'[]'::jsonb)::text FROM platform.outbox_event event");
        }
    }

    private org.testcontainers.containers.Container.ExecResult provision(String mode) throws Exception {
        try (var connection = fixture.admin()) {
            try {
                for (String role : RUNTIME_ROLES) execute(connection, "REVOKE " + role + " FROM " + login);
                return fixture.psql(mode);
            } finally {
                for (String role : RUNTIME_ROLES)
                    execute(connection, "GRANT " + role + " TO " + login + " WITH ADMIN FALSE, INHERIT FALSE, SET TRUE");
            }
        }
    }

    private Set<String> acls(Connection connection) throws Exception {
        var result = new TreeSet<String>();
        try (var statement = connection.createStatement(); var rows = statement.executeQuery(CustomerCatalogOfferReadPrivilegesIT.ACL)) {
            while (rows.next()) assertThat(result.add(rows.getString(1))).isTrue();
        }
        return result;
    }

    private String guard(Connection connection) throws Exception {
        return one(connection, "SELECT oid::text||'|'||pg_get_userbyid(proowner)::text||'|'||prosecdef::text||'|'||array_to_string(proconfig,',')||'|'||proacl::text FROM pg_proc WHERE oid='ivr.guard_outbound_call_task()'::regprocedure");
    }

    private void assertTrigger(Connection connection) throws SQLException {
        assertThat(one(connection, "SELECT count(*) FROM pg_trigger WHERE tgrelid='ivr.outbound_call_task'::regclass AND NOT tgisinternal"))
                .isEqualTo("1");
        assertThat(one(connection, "SELECT tgname::text||'|'||tgenabled::text||'|'||tgtype::text||'|'||tgfoid::regprocedure::text FROM pg_trigger WHERE tgrelid='ivr.outbound_call_task'::regclass AND NOT tgisinternal"))
                .isEqualTo("trg_outbound_call_task_guard|O|23|ivr.guard_outbound_call_task()");
    }

    private String catalogSnapshot() throws Exception {
        try (var connection = fixture.admin()) {
            return guard(connection) + acls(connection)
                    + one(connection, "SELECT pg_get_functiondef('ivr.guard_outbound_call_task()'::regprocedure)")
                    + one(connection, "SELECT jsonb_agg(to_jsonb(history) ORDER BY installed_rank)::text FROM flyway_schema_history history")
                    + one(connection, "SELECT string_agg(pg_get_triggerdef(oid)||'|'||tgenabled::text||'|'||tgtype::text,',' ORDER BY tgname) FROM pg_trigger WHERE tgrelid='ivr.outbound_call_task'::regclass AND NOT tgisinternal");
        }
    }

    private void pending() throws SQLException {
        insertLegacy("legacy-task-id", "PENDING", "legacy-key", account);
    }

    private void insertLegacy(String taskId, String status, String key, UUID creator) throws SQLException {
        Instant expiry = Instant.now().plusSeconds(30);
        try (var connection = fixture.admin()) {
            execute(connection, "INSERT INTO ivr.outbound_call_task(id,task_id,caller_binding_id,subject_id,owner_account_id,created_by_account_id,caller_number_hmac,callee_ciphertext,callee_masked,business_type,status,ttl_seconds,expires_at,idempotency_key,request_fingerprint,created_at,updated_at,terminal_at) VALUES (?,?,?,?,?,?,?,'v1.fixture.AAAA','123*56','EVIDENCE_CALL',?,30,?,?,repeat('a',64),?,?,?)",
                    UUID.randomUUID(), taskId, binding, subject, creator, creator, hmac, status,
                    Timestamp.from(expiry), key, Timestamp.from(expiry.minusSeconds(30)), Timestamp.from(expiry.minusSeconds(30)),
                    Set.of("PENDING", "CLAIMED").contains(status) ? null : Timestamp.from(expiry));
        }
    }

    private void update(Connection connection, String assignments) throws SQLException {
        execute(connection, "UPDATE ivr.outbound_call_task SET " + assignments + " WHERE task_id='legacy-task-id'");
    }

    private void denied(Connection connection, String assignments, String state) {
        assertThatThrownBy(() -> update(connection, assignments)).isInstanceOfSatisfying(SQLException.class, failure -> assertThat(failure.getSQLState()).isEqualTo(state));
    }

    private String pair(String key, String fingerprint) {
        return "status='CANCELLED',terminal_at=clock_timestamp(),updated_at=clock_timestamp(),cancel_idempotency_key=" + key + ",cancel_request_fingerprint=" + fingerprint;
    }

    @Test
    void upgradesTwentyTwoToTwentyThreeWithPinnedFlywayChecksumAndLfHash() throws Exception {
        try (var cluster = new CustomerBusinessNumbersFixture()) {
            startCluster(cluster, "22");

            String before;
            String legacy;
            try (var connection = cluster.admin()) {
                before = guard(connection); assertThat(acls(connection)).isEqualTo(OperationsAuditAccessEventRoleLeastPrivilegeIT.current450Oracle());
                execute(connection, "INSERT INTO customer_iam.customer_account(id,display_name) VALUES (?,'Legacy')", account);
                execute(connection, "INSERT INTO subject_number.business_subject(id,owner_account_id,source) VALUES (?,?,'WEB')", subject, account);
                execute(connection, "INSERT INTO subject_number.caller_number_binding(id,subject_id,number_type,number_ciphertext,number_hmac,number_masked,verified_at) VALUES (?,?,'MOBILE','v1.fixture.AAAA',?,'123***45',clock_timestamp())", binding, subject, hmac);
                execute(connection, "INSERT INTO ivr.outbound_call_task(id,task_id,caller_binding_id,subject_id,owner_account_id,created_by_account_id,caller_number_hmac,callee_ciphertext,callee_masked,business_type,status,reason_code,expires_at,idempotency_key,request_fingerprint,created_at,updated_at,terminal_at) VALUES (?,'legacy-task-id',?,?,?,?,?,'v1.fixture.AAAA','123*56','EVIDENCE_CALL','CANCELLED','TASK_CANCELLED',clock_timestamp()-interval '1 second','legacy',repeat('a',64),clock_timestamp()-interval '31 seconds',clock_timestamp(),clock_timestamp())", UUID.randomUUID(), binding, subject, account, account, hmac);
                legacy = one(connection, "SELECT to_jsonb(task)::text FROM ivr.outbound_call_task task");
            }
            assertThat(flyway(cluster, "023").migrate().migrationsExecuted).isEqualTo(1); flyway(cluster, "023").validate();
            try (var connection = cluster.admin()) {
                assertThat(guard(connection)).isEqualTo(before);
                assertThat(one(connection, "SELECT version||'|'||script||'|'||checksum||'|'||description FROM flyway_schema_history WHERE version='023'"))
                        .isEqualTo("023|V023__outbound_task_cancel_identity.sql|-572904005|outbound task cancel identity");
                assertThat(acls(connection)).isEqualTo(OperationsAuditAccessEventRoleLeastPrivilegeIT.current452Oracle());
                assertThat(one(connection, "SELECT (to_jsonb(task)-'cancel_idempotency_key'-'cancel_request_fingerprint')::text FROM ivr.outbound_call_task task")).isEqualTo(legacy);
                assertThat(one(connection, "SELECT count(*) FROM ivr.outbound_call_task WHERE status='CANCELLED' AND cancel_idempotency_key IS NULL AND cancel_request_fingerprint IS NULL")).isEqualTo("1");
            }
            byte[] bytes = Files.readString(MIGRATION, StandardCharsets.UTF_8).replace("\r\n", "\n").getBytes(StandardCharsets.UTF_8);
            assertThat(bytes).hasSize(4487);
            assertThat(java.util.HexFormat.of().formatHex(java.security.MessageDigest.getInstance("SHA-256").digest(bytes)))
                    .isEqualTo("f797f04e10e7d764f63f98227b9b2b69d540f56482921e94d6815c9db032ed28");
            var crc = new java.util.zip.CRC32();
            new String(bytes, StandardCharsets.UTF_8).lines().forEach(line -> crc.update(line.getBytes(StandardCharsets.UTF_8)));
            assertThat((int) crc.getValue()).isEqualTo(-572904005);
        }
    }

    @Test
    void createsFreshTwentyThreeAndRepeatsMigrationWithoutEffects() throws Exception {
        try (var cluster = new CustomerBusinessNumbersFixture()) {
            startCluster(cluster, "023");
            var flyway = flyway(cluster, "023");
            flyway.validate();
            try (var connection = cluster.admin()) {
                assertThat(one(connection, "SELECT count(*) FROM flyway_schema_history WHERE success")).isEqualTo("23");
                assertThat(acls(connection)).isEqualTo(OperationsAuditAccessEventRoleLeastPrivilegeIT.current452Oracle());
            }
            String before;
            try (var connection = cluster.admin()) { before = guard(connection) + acls(connection) + one(connection, "SELECT jsonb_agg(to_jsonb(history) ORDER BY installed_rank)::text FROM flyway_schema_history history"); }
            assertThat(flyway.migrate().migrationsExecuted).isZero();
            try (var connection = cluster.admin()) {
                assertThat(guard(connection) + acls(connection) + one(connection, "SELECT jsonb_agg(to_jsonb(history) ORDER BY installed_rank)::text FROM flyway_schema_history history")).isEqualTo(before);
            }
        }
    }

    @Test
    void addsOnlyTwoColumnsThreeChecksOneIndexAndTwoUpdateGrants() throws Exception {
        try (var cluster = new CustomerBusinessNumbersFixture()) {
            startCluster(cluster, "22");

            Set<String> before;
            String columns;
            int checks;
            int indexes;
            try (var connection = cluster.admin()) {
                before = acls(connection);
                columns = one(connection, "SELECT string_agg(attname::text,',' ORDER BY attnum) FROM pg_attribute WHERE attrelid='ivr.outbound_call_task'::regclass AND attnum>0 AND NOT attisdropped");
                checks = Integer.parseInt(one(connection, "SELECT count(*) FROM pg_constraint WHERE conrelid='ivr.outbound_call_task'::regclass"));
                indexes = Integer.parseInt(one(connection, "SELECT count(*) FROM pg_index WHERE indrelid='ivr.outbound_call_task'::regclass"));
            }
            flyway(cluster, "023").migrate();
            try (var connection = cluster.admin()) {
                assertThat(one(connection, "SELECT string_agg(attname::text,',' ORDER BY attnum) FROM pg_attribute WHERE attrelid='ivr.outbound_call_task'::regclass AND attnum>0 AND NOT attisdropped")).isEqualTo(columns + ",cancel_idempotency_key,cancel_request_fingerprint");
                assertThat(Integer.parseInt(one(connection, "SELECT count(*) FROM pg_constraint WHERE conrelid='ivr.outbound_call_task'::regclass"))).isEqualTo(checks + 3);
                assertThat(Integer.parseInt(one(connection, "SELECT count(*) FROM pg_index WHERE indrelid='ivr.outbound_call_task'::regclass"))).isEqualTo(indexes + 1);
                var delta = new TreeSet<>(acls(connection)); delta.removeAll(before); assertThat(delta).isEqualTo(OperationsAuditAccessEventRoleLeastPrivilegeIT.cancelIdentityDeltaOracle());
                assertThat(acls(connection)).containsAll(before);
                assertThat(one(connection, "SELECT count(*) FROM pg_attribute WHERE attrelid='ivr.outbound_call_task'::regclass AND attname IN ('cancel_idempotency_key','cancel_request_fingerprint') AND atttypid='text'::regtype AND NOT attnotnull AND atthasdef=false")).isEqualTo("2");
                assertThat(one(connection, "SELECT pg_get_indexdef('ivr.uq_outbound_task_cancel_idempotency'::regclass)"))
                        .contains("UNIQUE INDEX", "(created_by_account_id, cancel_idempotency_key)", "WHERE (cancel_idempotency_key IS NOT NULL)");
            }
        }
    }

    @Test
    void rejectsHalfPairBlankOverlongAndNonLowercaseHexFingerprints() throws Exception {
        pending();
        String before = snapshot();
        try (var connection = fixture.admin()) {
            for (String[] invalid : List.of(new String[] {"NULL", "'" + "a".repeat(64) + "'"}, new String[] {"'key'", "NULL"})) denied(connection, pair(invalid[0], invalid[1]), "P0001");
            for (String key : List.of("", " ", "\t", "x".repeat(513))) denied(connection, pair("'" + key + "'", "'" + "a".repeat(64) + "'"), "23514");
            for (String fingerprint : List.of("", "a".repeat(63), "a".repeat(65), "A".repeat(64), "g".repeat(64), "a".repeat(64) + "\n"))
                denied(connection, pair("'key'", "'" + fingerprint + "'"), "23514");
        }
        assertThat(snapshot()).isEqualTo(before);
        String supplementaryKey = "𐐀".repeat(512);
        assertThat(supplementaryKey.codePointCount(0, supplementaryKey.length())).isEqualTo(512);
        assertThat(supplementaryKey.length()).isEqualTo(1024);
        try (var connection = fixture.admin(); var statement = connection.prepareStatement("SELECT length(?::text)")) {
            statement.setString(1, supplementaryKey);
            try (var rows = statement.executeQuery()) {
                assertThat(rows.next()).isTrue();
                assertThat(rows.getInt(1)).isEqualTo(512);
            }
        }
        for (String key : List.of("x", "x".repeat(512), " x ", supplementaryKey)) {
            assertThat(key.codePointCount(0, key.length())).isBetween(1, 512);
            resetRows();
            pending();
            try (var connection = fixture.admin()) {
                update(connection, pair("'" + key + "'", "'" + "a".repeat(64) + "'"));
                assertThat(one(connection, "SELECT cancel_idempotency_key FROM ivr.outbound_call_task WHERE task_id='legacy-task-id'"))
                        .isEqualTo(key);
            }
        }
    }

    @Test
    void allowsOnlyAtomicPendingToCancelledPairAssignment() throws Exception {
        for (String status : List.of("PENDING", "CLAIMED", "REPLACED", "CANCELLED", "EXPIRED", "COMPLETED", "FAILED", "REJECTED")) {
            resetRows();
            insertLegacy("legacy-task-id", status, "legacy-key", account);
            String before = snapshot();
            try (var connection = fixture.admin()) {
                denied(connection, "cancel_idempotency_key='key',cancel_request_fingerprint='" + "a".repeat(64) + "'", "P0001");
                if (!status.equals("PENDING")) denied(connection, pair("'key'", "'" + "a".repeat(64) + "'"), "P0001");
                else {
                    String insert = "INSERT INTO ivr.outbound_call_task SELECT (jsonb_populate_record(NULL::ivr.outbound_call_task,to_jsonb(task)||jsonb_build_object('id',gen_random_uuid(),'task_id','insert-pair','idempotency_key','insert-key','cancel_idempotency_key','key','cancel_request_fingerprint',repeat('a',64)))).* FROM ivr.outbound_call_task task";
                    assertThatThrownBy(() -> execute(connection, insert)).isInstanceOfSatisfying(SQLException.class, failure -> assertThat(failure.getSQLState()).isEqualTo("P0001"));
                }
            }
            assertThat(snapshot()).isEqualTo(before);
        }
        resetRows();
        pending(); try (var connection = fixture.admin()) { update(connection, pair("'key'", "'" + "a".repeat(64) + "'")); }
    }

    @Test
    void freezesCancelPairAndPreservesLegacyNullCancelledRows() throws Exception {
        insertLegacy("legacy-task-id", "CANCELLED", "legacy-key", account);
        String legacy = snapshot();
        try (var connection = fixture.admin()) {
            denied(connection, "cancel_idempotency_key='key',cancel_request_fingerprint='" + "a".repeat(64) + "'", "P0001");
            update(connection, "cancel_idempotency_key=NULL,cancel_request_fingerprint=NULL");
        }
        assertThat(snapshot()).isEqualTo(legacy);
        resetRows();
        pending();
        try (var connection = fixture.admin()) {
            update(connection, pair("'key'", "'" + "a".repeat(64) + "'")); String before = snapshot();
            for (String assignment : List.of("cancel_idempotency_key=NULL,cancel_request_fingerprint=NULL", "cancel_idempotency_key='different'", "cancel_request_fingerprint='" + "b".repeat(64) + "'")) denied(connection, assignment, "P0001");
            update(connection, "cancel_idempotency_key=cancel_idempotency_key,cancel_request_fingerprint=cancel_request_fingerprint"); assertThat(snapshot()).isEqualTo(before);
        }
    }

    @Test
    void enforcesCreatorCancelKeyPartialUniquenessAndSeparateCreateIdentity() throws Exception {
        pending();
        try (var connection = fixture.admin()) { update(connection, pair("'legacy-key'", "'" + "a".repeat(64) + "'")); }
        insertLegacy("second-task", "PENDING", "second-key", account);
        String before = snapshot();
        try (var connection = fixture.admin()) {
            assertThatThrownBy(() -> execute(connection, "UPDATE ivr.outbound_call_task SET " + pair("'legacy-key'", "'" + "b".repeat(64) + "'") + " WHERE task_id='second-task'"))
                    .isInstanceOfSatisfying(org.postgresql.util.PSQLException.class, failure -> {
                        assertThat(failure.getSQLState()).isEqualTo("23505"); assertThat(failure.getServerErrorMessage().getConstraint()).isEqualTo("uq_outbound_task_cancel_idempotency");
                    });
        }
        assertThat(snapshot()).isEqualTo(before);
        try (var connection = fixture.admin()) { execute(connection, "UPDATE ivr.outbound_call_task SET " + pair("'second-key'", "'" + "b".repeat(64) + "'") + " WHERE task_id='second-task'"); }
        insertLegacy("foreign-task", "PENDING", "foreign-key", other);
        try (var connection = fixture.admin()) { execute(connection, "UPDATE ivr.outbound_call_task SET " + pair("'legacy-key'", "'" + "c".repeat(64) + "'") + " WHERE task_id='foreign-task'"); }
    }

    @Test
    void preservesGuardOwnerInvokerSearchPathAclAndExactTriggerEnrollment() throws Exception {
        try (var cluster = new CustomerBusinessNumbersFixture()) {
            startCluster(cluster, "22");
            String before;
            try (var connection = cluster.admin()) { before = guard(connection); }
            flyway(cluster, "023").migrate();
            try (var connection = cluster.admin()) {
                assertThat(guard(connection)).isEqualTo(before).contains("|ivr_owner|false|search_path=ivr, pg_temp|");
                assertTrigger(connection);
                assertThat(one(connection, "SELECT count(*) FROM pg_proc p,LATERAL aclexplode(p.proacl) acl WHERE p.oid='ivr.guard_outbound_call_task()'::regprocedure AND acl.grantee=0")).isEqualTo("0");
            }
        }
    }

    @Test
    void runsOnlyAuthorizedRuntimeColumnUpdatesAndDeniesAllOtherWrites() throws Exception {
        pending();
        try (var connection = runtime()) {
            execute(connection, "SET ROLE ivr_role");
            for (String column : List.of("status", "reason_code", "claimed_call_id", "claimed_at", "terminal_at", "updated_at", "revision", "cancel_idempotency_key", "cancel_request_fingerprint")) update(connection, column + "=" + column);
            for (String column : List.of("id", "task_id", "caller_binding_id", "subject_id", "owner_account_id", "owner_organization_id", "created_by_account_id", "caller_number_hmac", "callee_ciphertext", "callee_masked", "business_type", "ttl_seconds", "expires_at", "idempotency_key", "request_fingerprint", "created_at")) denied(connection, column + "=" + column, "42501");
            for (String sql : List.of("DELETE FROM ivr.outbound_call_task", "TRUNCATE ivr.outbound_call_task", "ALTER TABLE ivr.outbound_call_task DISABLE TRIGGER trg_outbound_call_task_guard"))
                assertThatThrownBy(() -> execute(connection, sql)).isInstanceOfSatisfying(SQLException.class, failure -> assertThat(failure.getSQLState()).isEqualTo("42501"));
            update(connection, pair("'key'", "'" + "a".repeat(64) + "'"));
        }
    }

    @Test
    void rollsBackEntireV023DdlAndGrantOnInjectedMigrationFault() throws Exception {
        try (var cluster = new CustomerBusinessNumbersFixture()) {
            startCluster(cluster, "22");

            String before;
            Set<String> acls;
            try (var connection = cluster.admin()) { before = guard(connection); acls = acls(connection); }
            Path directory = Files.createTempDirectory("pa50-v023-fault-");
            Path migration = directory.resolve(MIGRATION.getFileName());
            try {
                Files.writeString(migration, Files.readString(MIGRATION) + "\nSELECT 1/0;\n");
                var faulty = Flyway.configure().dataSource(cluster.url, "fixture_admin", cluster.password).locations("filesystem:" + directory).validateOnMigrate(false).load();
                assertThatThrownBy(faulty::migrate).isInstanceOf(org.flywaydb.core.api.FlywayException.class);
                try (var connection = cluster.admin()) {
                    assertThat(guard(connection)).isEqualTo(before); assertThat(acls(connection)).isEqualTo(acls);
                    assertThat(one(connection, "SELECT count(*) FROM flyway_schema_history WHERE success")).isEqualTo("22");
                    assertThat(one(connection, "SELECT count(*) FROM pg_attribute WHERE attrelid='ivr.outbound_call_task'::regclass AND attname LIKE 'cancel_%' AND NOT attisdropped")).isEqualTo("0");
                    assertThat(one(connection, "SELECT tgtype FROM pg_trigger WHERE tgname='trg_outbound_call_task_guard'")).isEqualTo("19");
                }
                assertThat(flyway(cluster, "023").migrate().migrationsExecuted).isEqualTo(1);
            } finally { Files.deleteIfExists(migration); Files.deleteIfExists(directory); }
        }
    }

    @Test
    void provisionsExactTwentyThreeHistoryAndFourHundredFiftyTwoAclTuples() throws Exception {
        for (String mode : List.of("apply", "check", "apply", "check")) assertThat(provision(mode).getExitCode()).isZero();
        try (var connection = fixture.admin()) {
            assertThat(one(connection, "SELECT count(*) FROM flyway_schema_history WHERE success")).isEqualTo("24");
            assertThat(acls(connection)).isEqualTo(OperationsAuditAccessEventRoleLeastPrivilegeIT.current452Oracle());
        }
    }

    @Test
    void rejectsHistoryResourceAclGrantorGrantOptionAndTriggerTampering() throws Exception {
        var mutations = List.of(
                new String[] {"UPDATE flyway_schema_history SET checksum=0 WHERE version='023'", "UPDATE flyway_schema_history SET checksum=-572904005 WHERE version='023'"},
                new String[] {"UPDATE flyway_schema_history SET script='V023__tampered.sql' WHERE version='023'", "UPDATE flyway_schema_history SET script='V023__outbound_task_cancel_identity.sql' WHERE version='023'"},
                new String[] {"SET ROLE ivr_owner; GRANT UPDATE(cancel_idempotency_key) ON ivr.outbound_call_task TO ivr_role WITH GRANT OPTION", "SET ROLE ivr_owner; REVOKE GRANT OPTION FOR UPDATE(cancel_idempotency_key) ON ivr.outbound_call_task FROM ivr_role"},
                new String[] {"SET ROLE ivr_owner; GRANT UPDATE(callee_ciphertext) ON ivr.outbound_call_task TO ivr_role", "SET ROLE ivr_owner; REVOKE UPDATE(callee_ciphertext) ON ivr.outbound_call_task FROM ivr_role"},
                new String[] {"ALTER FUNCTION ivr.guard_outbound_call_task() SECURITY DEFINER", "ALTER FUNCTION ivr.guard_outbound_call_task() SECURITY INVOKER"},
                new String[] {"ALTER FUNCTION ivr.guard_outbound_call_task() OWNER TO platform_reliability_owner", "ALTER FUNCTION ivr.guard_outbound_call_task() OWNER TO ivr_owner"},
                new String[] {"ALTER FUNCTION ivr.guard_outbound_call_task() SET search_path=public,pg_temp", "ALTER FUNCTION ivr.guard_outbound_call_task() SET search_path=ivr,pg_temp"},
                new String[] {"GRANT EXECUTE ON FUNCTION ivr.guard_outbound_call_task() TO PUBLIC", "REVOKE EXECUTE ON FUNCTION ivr.guard_outbound_call_task() FROM PUBLIC"});
        for (String[] mutation : mutations) {
            String original = catalogSnapshot();
            try {
                try (var connection = fixture.admin()) { execute(connection, mutation[0]); }
                String tampered = catalogSnapshot();
                String rows = snapshot();
                for (String mode : List.of("apply", "check")) {
                    assertThat(provision(mode).getExitCode()).isNotZero();
                    assertThat(catalogSnapshot()).isEqualTo(tampered);
                    assertThat(snapshot()).isEqualTo(rows);
                }
            } finally {
                try (var connection = fixture.admin()) { execute(connection, mutation[1]); }
            }
            assertThat(catalogSnapshot()).isEqualTo(original);
            assertThat(provision("check").getExitCode()).isZero();
        }
        try (var connection = fixture.admin()) {
            String original = one(connection, "SELECT pg_get_triggerdef(oid) FROM pg_trigger WHERE tgname='trg_outbound_call_task_guard'");
            for (String tampered : List.of(original.replace("INSERT OR UPDATE", "UPDATE"),
                    original.replace("INSERT OR UPDATE", "INSERT OR DELETE OR UPDATE"), original)) {
                connection.setAutoCommit(false);
                try {
                    execute(connection, "DROP TRIGGER trg_outbound_call_task_guard ON ivr.outbound_call_task");
                    execute(connection, tampered);
                    if (tampered.equals(original))
                        execute(connection, "ALTER TABLE ivr.outbound_call_task DISABLE TRIGGER trg_outbound_call_task_guard");
                    assertThatThrownBy(() -> assertTrigger(connection)).isInstanceOf(AssertionError.class);
                } finally {
                    connection.rollback();
                    connection.setAutoCommit(true);
                }
                assertTrigger(connection);
                assertThat(one(connection, "SELECT pg_get_triggerdef(oid) FROM pg_trigger WHERE tgname='trg_outbound_call_task_guard'"))
                        .isEqualTo(original);
            }
        }
        // A disposable grantor needs schema access as well as the column grant option.
        String original;
        try (var connection = fixture.admin()) {
            if (one(connection, "SELECT count(*) FROM pg_roles WHERE rolname='pa50_test_grantor'").equals("1")) {
                execute(connection, "SET ROLE ivr_owner; REVOKE UPDATE(cancel_idempotency_key) ON ivr.outbound_call_task FROM pa50_test_grantor CASCADE; REVOKE USAGE ON SCHEMA ivr FROM pa50_test_grantor; RESET ROLE; DROP ROLE pa50_test_grantor");
            }
            assertThat(acls(connection)).isEqualTo(OperationsAuditAccessEventRoleLeastPrivilegeIT.current452Oracle());
            original = catalogSnapshot();
            execute(connection, "CREATE ROLE pa50_test_grantor NOLOGIN");
            try {
                execute(connection, "SET ROLE ivr_owner; GRANT USAGE ON SCHEMA ivr TO pa50_test_grantor; GRANT UPDATE(cancel_idempotency_key) ON ivr.outbound_call_task TO pa50_test_grantor WITH GRANT OPTION; SET ROLE pa50_test_grantor; GRANT UPDATE(cancel_idempotency_key) ON ivr.outbound_call_task TO ivr_role; RESET ROLE");
                assertThat(acls(connection)).contains("ivr_role|column|ivr.outbound_call_task|cancel_idempotency_key|UPDATE|pa50_test_grantor|false");
                String tampered = catalogSnapshot();
                String rows = snapshot();
                for (String mode : List.of("apply", "check")) {
                    assertThat(provision(mode).getExitCode()).isNotZero();
                    assertThat(catalogSnapshot()).isEqualTo(tampered);
                    assertThat(snapshot()).isEqualTo(rows);
                }
            } finally {
                execute(connection, "RESET ROLE; SET ROLE ivr_owner; REVOKE UPDATE(cancel_idempotency_key) ON ivr.outbound_call_task FROM pa50_test_grantor CASCADE; REVOKE USAGE ON SCHEMA ivr FROM pa50_test_grantor; RESET ROLE; DROP ROLE pa50_test_grantor");
            }
            assertThat(one(connection, "SELECT count(*) FROM pg_roles WHERE rolname='pa50_test_grantor'")).isEqualTo("0");
            assertThat(acls(connection)).isEqualTo(OperationsAuditAccessEventRoleLeastPrivilegeIT.current452Oracle());
        }
        assertThat(catalogSnapshot()).isEqualTo(original);
        assertThat(provision("check").getExitCode()).isZero();
        flyway(fixture, null).validate();
        Path directory = Files.createTempDirectory("pa50-v023-resource-");
        try {
            try (var paths = Files.list(MIGRATION.getParent())) { for (Path path : paths.toList()) Files.copy(path, directory.resolve(path.getFileName())); }
            Files.writeString(directory.resolve(MIGRATION.getFileName()), Files.readString(MIGRATION).replace("BETWEEN 1 AND 512", "BETWEEN 1 AND 513"));
            assertThatThrownBy(() -> Flyway.configure().dataSource(fixture.url, "fixture_admin", fixture.password).locations("filesystem:" + directory).load().validate())
                    .isInstanceOf(org.flywaydb.core.api.FlywayException.class);
        } finally {
            try (var paths = Files.list(directory)) { for (var path : paths.toList()) Files.delete(path); }
            Files.delete(directory);
        }
    }
}
