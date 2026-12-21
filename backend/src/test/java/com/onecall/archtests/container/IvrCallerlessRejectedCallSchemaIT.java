package com.onecall.archtests.container;

import static org.assertj.core.api.Assertions.*;
import static com.onecall.archtests.container.CustomerBusinessNumbersFixture.execute;
import static com.onecall.archtests.container.CustomerBusinessNumbersFixture.one;
import java.nio.file.*;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.sql.*;
import java.util.*;
import java.util.zip.CRC32;
import org.flywaydb.core.Flyway;
import org.junit.jupiter.api.Test;

class IvrCallerlessRejectedCallSchemaIT {
    private static final Path SQL = Path.of("src/main/resources/db/migration/V024__ivr_callerless_rejected_call.sql");
    private static byte[] canonicalV024(byte[] bytes) {
        String text = new String(bytes,StandardCharsets.UTF_8);
        if (text.contains("\r")) {
            assertThat(bytes).hasSize(542);
            assertThat(text.replace("\r\n","")).doesNotContain("\r","\n");
        }
        return text.replace("\r\n","\n").getBytes(StandardCharsets.UTF_8);
    }
    private Flyway latest(CustomerBusinessNumbersFixture f) { return Flyway.configure().dataSource(f.url,"fixture_admin",f.password).locations("classpath:db/migration").load(); }
    @Test void upgradesTwentyThreeToTwentyFourWithPinnedChecksumAndLfHash() throws Exception {
        byte[] bytes = canonicalV024(Files.readAllBytes(SQL)); assertThat(bytes).hasSize(529);
        assertThat(new String(bytes,StandardCharsets.UTF_8)).doesNotContain("\r").endsWith("RESET ROLE;\n");
        assertThat(HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(bytes))).isEqualTo("5e2f224d9bbae17532e4722fc08fdd31e2269e57d345c680202f64e4eb8ae006");
        var crc = new CRC32(); for (String line : new String(bytes,StandardCharsets.UTF_8).split("\n")) crc.update(line.getBytes(StandardCharsets.UTF_8));
        assertThat((int)crc.getValue()).isEqualTo(-286515914);
        try (var f = new CustomerBusinessNumbersFixture()) {
            f.start("023"); try (var c = f.admin()) {
                assertThat(one(c,"SHOW server_version_num")).startsWith("16");
                String before = one(c,"SELECT jsonb_agg(to_jsonb(h) ORDER BY installed_rank)::text FROM public.flyway_schema_history h");
                for (String status : List.of("ACTIVE","UNKNOWN","ENDED","FAILED","REJECTED")) insert(c,status,"v1.fixture.AAAA",UUID.randomUUID().toString().replace("-","").repeat(2),"123***45",true);
                assertThat(latest(f).migrate().migrationsExecuted).isEqualTo(1); latest(f).validate();
                assertThat(one(c,"SELECT jsonb_agg(to_jsonb(h) ORDER BY installed_rank)::text FROM public.flyway_schema_history h WHERE installed_rank<=23")).isEqualTo(before);
                assertThat(one(c,"SELECT version||'|'||script||'|'||checksum||'|'||description||'|'||type||'|'||success FROM public.flyway_schema_history WHERE installed_rank=24"))
                    .isEqualTo("024|V024__ivr_callerless_rejected_call.sql|-286515914|ivr callerless rejected call|SQL|true");
                assertThat(one(c,"SELECT count(*) FROM ivr.call_record")).isEqualTo("5");
            }
        }
    }
    @Test void createsFreshTwentyFourAndRepeatsWithoutEffects() throws Exception {
        try (var f = new CustomerBusinessNumbersFixture()) {
            f.start("024"); var flyway = latest(f); flyway.validate(); assertThat(flyway.info().pending()).isEmpty();
            try (var c = f.admin()) { String before = catalog(c); assertThat(flyway.migrate().migrationsExecuted).isZero(); assertThat(catalog(c)).isEqualTo(before); assertThat(one(c,"SELECT count(*) FROM public.flyway_schema_history")).isEqualTo("24"); }
        }
    }
    @Test void changesOnlyThreeNullabilitiesAndAddsTwoValidatedChecks() throws Exception {
        try (var f = new CustomerBusinessNumbersFixture()) {
            f.start("023"); try (var c=f.admin()) {
                String before = catalog(c); String columns=columns(c); String oldChecks=checks(c);
                assertThat(latest(f).migrate().migrationsExecuted).isEqualTo(1);
                assertThat(catalog(c)).isEqualTo(before);
                assertThat(columns(c)).isEqualTo(columns.replace("caller_ciphertext:true","caller_ciphertext:false").replace("caller_number_hmac:true","caller_number_hmac:false").replace("caller_masked:true","caller_masked:false"));
                assertThat(one(c,"SELECT count(*) FROM pg_constraint WHERE conrelid='ivr.call_record'::regclass AND conname IN ('ck_call_record_caller_shape','ck_call_record_caller_presence') AND contype='c' AND convalidated AND NOT condeferrable")).isEqualTo("2");
                assertThat(checks(c)).isEqualTo(oldChecks);
            }
        }
    }
    @Test void allowsOnlyTerminalRejectedCallerlessTriplet() throws Exception {
        try(var f=new CustomerBusinessNumbersFixture()) { f.start("024"); try(var c=f.admin()) {
            insert(c,"REJECTED",null,null,null,true);
            for(String status:List.of("ACTIVE","UNKNOWN","ENDED","FAILED")) failure(c,"23514","ck_call_record_caller_presence",()->insert(c,status,null,null,null,true));
            for(String status:List.of("ACTIVE","UNKNOWN","ENDED","FAILED","REJECTED")) insert(c,status,"v1.fixture.AAAA",UUID.randomUUID().toString().replace("-","").repeat(2),"123***45",true);
        }}
    }
    @Test void rejectsEveryPartialNullCallerCombination() throws Exception {
        try(var f=new CustomerBusinessNumbersFixture()) { f.start("024"); try(var c=f.admin()) {
            for(int bits=1;bits<7;bits++){ int mask=bits; failure(c,"23514","ck_call_record_caller_shape",()->insert(c,"REJECTED",(mask&1)==0?null:"v1.fixture.AAAA",(mask&2)==0?null:"a".repeat(64),(mask&4)==0?null:"123***45",true)); }
            insert(c,"REJECTED",null,null,null,true); insert(c,"REJECTED","v1.fixture.AAAA","a".repeat(64),"123***45",true);
        }}
    }
    @Test void preservesNonnullCallerFormatChecks() throws Exception {
        try(var f=new CustomerBusinessNumbersFixture()) { f.start("024"); try(var c=f.admin()) {
            failure(c,"23514","ck_call_record_caller_ciphertext",()->insert(c,"REJECTED","plaintext","a".repeat(64),"123***45",true));
            for(String h:List.of("A".repeat(64),"a".repeat(63))) failure(c,"23514","ck_call_record_caller_hmac",()->insert(c,"REJECTED","v1.fixture.AAAA",h,"123***45",true));
            for(String m:List.of(""," ","m".repeat(65))) failure(c,"23514","ck_call_record_caller_masked",()->insert(c,"REJECTED","v1.fixture.AAAA","a".repeat(64),m,true));
        }}
    }
    @Test void preservesTerminalTimesAndAbsorbingPartyGuard() throws Exception {
        try(var f=new CustomerBusinessNumbersFixture()) { f.start("024"); try(var c=f.admin()) {
            failure(c,"23514","ck_call_record_terminal_shape",()->insert(c,"REJECTED",null,null,null,false));
            String call=insert(c,"REJECTED",null,null,null,true);
            failure(c,"P0001","CALL_RECORD_PARTIES_IMMUTABLE",()->execute(c,"UPDATE ivr.call_record SET caller_ciphertext='v1.fixture.AAAA',caller_number_hmac=?,caller_masked='123***45' WHERE call_id=?","a".repeat(64),call));
            failure(c,"P0001",null,()->execute(c,"UPDATE ivr.call_record SET status='ACTIVE',ended_at=NULL,revision=revision+1 WHERE call_id=?",call));
            c.setAutoCommit(false); execute(c,"SET LOCAL ROLE ivr_role");
            failure(c,"42501",null,()->execute(c,"UPDATE ivr.call_record SET caller_masked='123***45' WHERE call_id=?",call)); c.rollback();c.setAutoCommit(true);
        }}
    }
    @Test void preservesIndexesForeignKeysAndAllRuntimePrivileges() throws Exception {
        try(var f=new CustomerBusinessNumbersFixture()) { f.start("023"); try(var c=f.admin()) {
            String before=catalog(c);latest(f).migrate();assertThat(catalog(c)).isEqualTo(before);
        }
        f.provision();
        try(var c=f.admin()) { execute(c,"CREATE ROLE pa51_fixture LOGIN NOINHERIT NOSUPERUSER NOCREATEDB NOCREATEROLE NOREPLICATION NOBYPASSRLS");
            for(String role:List.of("ivr_role","subject_number_role","entitlement_metering_role")) execute(c,"GRANT "+role+" TO pa51_fixture WITH ADMIN FALSE, INHERIT FALSE, SET TRUE");
            String before=catalog(c);
            for(String mode:List.of("check","apply")) { var result=f.psql(mode);assertThat(result.getExitCode()).isNotZero(); assertThat(result.getStdout()+result.getStderr()).contains("PA25_TOPOLOGY_REJECTED"); }
            assertThat(catalog(c)).isEqualTo(before);
        }}
    }
    @Test void requiresRealCallAndSessionParentsForFrozenRejection() throws Exception {
        try(var f=new IvrInboundResolveFixture()) {
            f.start();f.service().resolve(f.invocation("clean-callerless",false));
            try(var c=f.database.admin()) {
                failure(c,"23503","fk_call_record_session",()->execute(c,"INSERT INTO ivr.call_record(id,call_id,session_id,caller_ciphertext,caller_number_hmac,caller_masked,access_number_masked,status,node_id,protocol_version,ended_at) VALUES (?, ?, ?,NULL,NULL,NULL,'123***45','REJECTED','node','v1',clock_timestamp())",UUID.randomUUID(),UUID.randomUUID().toString(),UUID.randomUUID()));
                c.setAutoCommit(false);execute(c,"SET LOCAL ROLE ivr_role");
                String orphan=insert(c,"REJECTED",null,null,null,true);
                String incompatible=insert(c,"REJECTED",null,null,null,true);
                execute(c,"INSERT INTO ivr.ivr_decision(id,session_id,call_id,purpose,request_fingerprint,action,reason_code,response_snapshot,response_payload_ciphertext,response_sha256,key_version,decided_at) SELECT ?,session_id,?,'INBOUND_RESOLVE',request_fingerprint,action,reason_code,response_snapshot,response_payload_ciphertext,response_sha256,key_version,decided_at FROM ivr.ivr_decision WHERE call_id='clean-callerless'",UUID.randomUUID(),incompatible);
                UUID trustedSession=UUID.randomUUID();String trustedCall=UUID.randomUUID().toString();
                execute(c,"INSERT INTO ivr.inbound_session(id,call_id,trusted_caller,caller_ciphertext,caller_number_hmac,caller_masked,access_number_masked,node_id,protocol_version,prompt_version,status) VALUES (?,?,true,'v1.fixture.AAAA',repeat('b',64),'123***45','123***45','node','v1','prompt','RECEIVED')",trustedSession,trustedCall);
                execute(c,"INSERT INTO ivr.call_record(id,call_id,session_id,access_number_masked,status,node_id,protocol_version,ended_at,end_reason) VALUES (?,?,?,'123***45','REJECTED','node','v1',clock_timestamp(),'CALLER_UNTRUSTED')",UUID.randomUUID(),trustedCall,trustedSession);
                c.commit();c.setAutoCommit(true);
                assertThat(one(c,"SELECT count(*) FROM ivr.call_record WHERE call_id IN ('"+orphan+"','"+incompatible+"','"+trustedCall+"')")).isEqualTo("3");
            }
            try(var c=f.database.admin()) {
                c.setReadOnly(true);c.setAutoCommit(false);execute(c,"SET LOCAL statement_timeout='2000ms'");
                try(var statement=c.createStatement();var rows=statement.executeQuery("""
WITH batch AS (
    SELECT id, call_id, session_id, status, ended_at, end_reason,
           task_id, subject_id, callee_ciphertext, callee_masked,
           access_number_masked, node_id, protocol_version,
           started_at, bridged_at, recording_started_at, recording_ended_at,
           authoritative_seconds
    FROM ivr.call_record
    WHERE caller_ciphertext IS NULL AND caller_number_hmac IS NULL
      AND caller_masked IS NULL
      AND (NULLIF('', '')::uuid IS NULL
           OR id > NULLIF('', '')::uuid)
    ORDER BY id LIMIT 1000
), checked AS (
    SELECT current_call.id,
           (current_call.status IS DISTINCT FROM 'REJECTED'
            OR current_call.ended_at IS NULL
            OR current_call.end_reason IS DISTINCT FROM 'CALLER_UNTRUSTED'
            OR num_nonnulls(current_call.task_id, current_call.subject_id,
                 current_call.callee_ciphertext, current_call.callee_masked,
                 current_call.started_at, current_call.bridged_at,
                 current_call.recording_started_at, current_call.recording_ended_at,
                 current_call.authoritative_seconds) <> 0
            OR session_row.id IS NULL
            OR session_row.trusted_caller IS DISTINCT FROM FALSE
            OR session_row.status IS DISTINCT FROM 'REJECTED'
            OR num_nonnulls(session_row.caller_ciphertext, session_row.caller_number_hmac,
                 session_row.caller_masked, session_row.subject_id,
                 session_row.confirmed_subject_id, session_row.confirmed_at,
                 session_row.guidance_status) <> 0
            OR (session_row.call_id, session_row.access_number_masked,
                session_row.node_id, session_row.protocol_version)
               IS DISTINCT FROM (current_call.call_id, current_call.access_number_masked,
                current_call.node_id, current_call.protocol_version)
            OR decision_row.id IS NULL
            OR decision_row.session_id IS DISTINCT FROM current_call.session_id
            OR decision_row.action IS DISTINCT FROM 'REJECT'
            OR decision_row.reason_code IS DISTINCT FROM 'CALLER_UNTRUSTED'
            OR num_nonnulls(decision_row.reservation_id, decision_row.source_event_domain,
                 decision_row.source_event_id) <> 0
            OR EXISTS (SELECT 1 FROM entitlement_metering.usage_reservation reservation_row
                       WHERE reservation_row.call_id = current_call.call_id)) AS incompatible
    FROM batch current_call
    LEFT JOIN ivr.inbound_session session_row ON session_row.id = current_call.session_id
    LEFT JOIN ivr.ivr_decision decision_row
      ON decision_row.call_id = current_call.call_id AND decision_row.purpose = 'INBOUND_RESOLVE'
)
SELECT count(*) AS checked_rows,
       (SELECT id FROM batch ORDER BY id DESC LIMIT 1) AS next_cursor,
       count(*) FILTER (WHERE incompatible) AS incompatible_rows,
       array_agg(id ORDER BY id) FILTER (WHERE incompatible) AS incompatible_record_ids
FROM checked;
""")) {
                    assertThat(rows.next()).isTrue();assertThat(rows.getInt("checked_rows")).isEqualTo(4);
                    assertThat(rows.getInt("incompatible_rows")).isEqualTo(3);assertThat(rows.getString("next_cursor")).isNotBlank();
                    assertThat(rows.getArray("incompatible_record_ids").getArray()).isNotNull();assertThat(rows.next()).isFalse();
                }
                c.commit();
            }
        }
    }
    @Test void rollsBackEntireV024OnInjectedMigrationFault() throws Exception {
        try(var f=new CustomerBusinessNumbersFixture()) {f.start("023");try(var c=f.admin()) {
            insert(c,"REJECTED","v1.fixture.AAAA","a".repeat(64),"123***45",true);
            String data=one(c,"SELECT jsonb_agg(to_jsonb(row) ORDER BY id)::text FROM ivr.call_record row");
            String before=catalog(c),columns=columns(c);c.setAutoCommit(false);execute(c,Files.readString(SQL));
            assertThatThrownBy(()->execute(c,"SELECT 1/0")).isInstanceOf(SQLException.class);c.rollback();c.setAutoCommit(true);
            assertThat(columns(c)).isEqualTo(columns);assertThat(catalog(c)).isEqualTo(before);assertThat(one(c,"SELECT jsonb_agg(to_jsonb(row) ORDER BY id)::text FROM ivr.call_record row")).isEqualTo(data);assertThat(one(c,"SELECT count(*) FROM public.flyway_schema_history")).isEqualTo("23");
            assertThat(latest(f).migrate().migrationsExecuted).isEqualTo(1);
        }}
    }
    private String insert(Connection c,String status,String ciphertext,String hmac,String mask,boolean validEnd)throws SQLException {
        String call=UUID.randomUUID().toString();UUID session=UUID.randomUUID();
        execute(c,"INSERT INTO ivr.inbound_session(id,call_id,trusted_caller,access_number_masked,node_id,protocol_version,prompt_version,status) VALUES (?,?,false,'123***45','node','v1','prompt','REJECTED')",session,call);
        boolean terminal=Set.of("ENDED","FAILED","REJECTED").contains(status);
        execute(c,"INSERT INTO ivr.call_record(id,call_id,session_id,caller_ciphertext,caller_number_hmac,caller_masked,access_number_masked,status,node_id,protocol_version,ended_at) VALUES (?,?,?,?,?,?,'123***45',?,'node','v1',CASE WHEN ? THEN clock_timestamp() ELSE NULL END)",UUID.randomUUID(),call,session,ciphertext,hmac,mask,status,validEnd&&terminal);
        return call;
    }
    private String columns(Connection c)throws SQLException { return one(c,"SELECT string_agg(attname||':'||attnotnull,',' ORDER BY attnum) FROM pg_attribute WHERE attrelid='ivr.call_record'::regclass AND attnum>0 AND NOT attisdropped"); }
    private String checks(Connection c)throws SQLException { return one(c,"SELECT jsonb_agg(jsonb_build_array(conname,pg_get_constraintdef(oid),convalidated,condeferrable) ORDER BY conname)::text FROM pg_constraint WHERE conrelid='ivr.call_record'::regclass AND conname NOT IN ('ck_call_record_caller_shape','ck_call_record_caller_presence')"); }
    private String catalog(Connection c)throws SQLException { return one(c,"SELECT jsonb_build_object('attributes',(SELECT jsonb_agg(to_jsonb(a)-'attnotnull' ORDER BY attrelid,attnum) FROM pg_attribute a WHERE attrelid IN (SELECT oid FROM pg_class WHERE relnamespace IN (SELECT oid FROM pg_namespace WHERE nspname NOT LIKE 'pg_%' AND nspname<>'information_schema'))),'defaults',(SELECT jsonb_agg(to_jsonb(a) ORDER BY oid) FROM pg_attrdef a),'constraints',(SELECT jsonb_agg(to_jsonb(a) ORDER BY oid) FROM pg_constraint a WHERE connamespace IN (SELECT oid FROM pg_namespace WHERE nspname NOT LIKE 'pg_%' AND nspname<>'information_schema') AND conname NOT IN ('ck_call_record_caller_shape','ck_call_record_caller_presence')),'triggers',(SELECT jsonb_agg(to_jsonb(a) ORDER BY oid) FROM pg_trigger a WHERE tgrelid IN (SELECT oid FROM pg_class WHERE relnamespace IN (SELECT oid FROM pg_namespace WHERE nspname NOT LIKE 'pg_%' AND nspname<>'information_schema'))),'indexes',(SELECT jsonb_agg(jsonb_build_array(indexname,indexdef) ORDER BY schemaname,tablename,indexname) FROM pg_indexes WHERE schemaname NOT IN ('pg_catalog','information_schema')),'relations',(SELECT jsonb_agg(jsonb_build_array(oid,relowner,relacl) ORDER BY oid) FROM pg_class WHERE relnamespace IN (SELECT oid FROM pg_namespace WHERE nspname NOT LIKE 'pg_%' AND nspname<>'information_schema')),'roles',(SELECT jsonb_agg(to_jsonb(r) ORDER BY oid) FROM pg_roles r),'members',(SELECT jsonb_agg(to_jsonb(m) ORDER BY roleid,member) FROM pg_auth_members m),'functions',(SELECT jsonb_agg(jsonb_build_array(oid,proowner,proacl,proconfig,prosrc) ORDER BY oid) FROM pg_proc WHERE pronamespace IN (SELECT oid FROM pg_namespace WHERE nspname NOT LIKE 'pg_%' AND nspname<>'information_schema')))::text"); }
    @FunctionalInterface private interface SqlAction {void run() throws SQLException;}
    private void failure(Connection c,String state,String message,SqlAction action)throws SQLException {
        boolean auto=c.getAutoCommit();if(auto)c.setAutoCommit(false);var save=c.setSavepoint();
        try { assertThatThrownBy(action::run).isInstanceOfSatisfying(SQLException.class,sql->{assertThat(sql.getSQLState()).isEqualTo(state);if(message!=null)assertThat(sql.getMessage()).contains(message);}); }
        finally{c.rollback(save);if(auto){c.rollback();c.setAutoCommit(true);}}
    }
}
