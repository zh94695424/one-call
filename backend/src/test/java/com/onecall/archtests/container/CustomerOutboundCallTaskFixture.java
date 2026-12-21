package com.onecall.archtests.container;

import static org.assertj.core.api.Assertions.*;
import static com.onecall.archtests.container.CustomerBusinessNumbersFixture.execute;
import static com.onecall.archtests.container.CustomerBusinessNumbersFixture.one;
import com.onecall.core.ivr.customeroutboundtask.CustomerOutboundCallTaskService;
import com.onecall.core.ivr.customeroutboundtask.CustomerOutboundCallTaskService.*;
import com.onecall.core.ivr.internal.customeroutboundtask.*;
import com.onecall.core.subject_number.internal.outboundtaskdisplay.OutboundTaskBindingDisplayConfiguration;
import com.onecall.core.activation_consent.internal.outboundtasklock.OutboundTaskActivationLockConfiguration;
import java.sql.*;
import java.time.Instant;
import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;
import javax.crypto.Cipher;
import javax.crypto.spec.*;
import org.springframework.context.annotation.*;
import org.springframework.core.env.MapPropertySource;
import com.zaxxer.hikari.HikariDataSource;

final class CustomerOutboundCallTaskFixture implements AutoCloseable {
    final CustomerBusinessNumbersFixture base = new CustomerBusinessNumbersFixture();
    final UUID account = UUID.randomUUID(), other = UUID.randomUUID(), organization = UUID.randomUUID(), subject = UUID.randomUUID(), binding = UUID.randomUUID();
    final String hmac = "a".repeat(64), password = UUID.randomUUID().toString();
    final String login = "pa50_disposable_task";
    AnnotationConfigApplicationContext context;
    CustomerOutboundCallTaskService service;
    TestCipher cipher;
    void start() throws Exception {
        base.start("22");
        var flyway = org.flywaydb.core.Flyway.configure().dataSource(base.url, "fixture_admin", base.password)
                .locations("classpath:db/migration").load();
        var migration = flyway.migrate();
        assertThat(migration.migrationsExecuted).isEqualTo(2);
        assertThat(migration.migrations).extracting(applied -> applied.version).containsExactly("023", "024");
        assertThat(migration.migrations).extracting(applied -> java.nio.file.Path.of(applied.filepath).getFileName().toString())
                .containsExactly("V023__outbound_task_cancel_identity.sql", "V024__ivr_callerless_rejected_call.sql");
        flyway.validate();
        assertThat(flyway.info().applied()).extracting(applied -> applied.getVersion().getVersion())
                .containsExactlyElementsOf(java.util.stream.IntStream.rangeClosed(1, 24).mapToObj(version -> "%03d".formatted(version)).toList());
        assertThat(flyway.info().current().getVersion().getVersion()).isEqualTo("024");
        assertThat(flyway.info().pending()).isEmpty();
        base.provision();
        try (var connection = admin()) {
            assertThat(one(connection, "SHOW server_version_num")).startsWith("16");
            execute(connection, "CREATE ROLE " + login + " LOGIN NOINHERIT NOSUPERUSER NOCREATEDB NOCREATEROLE NOREPLICATION NOBYPASSRLS PASSWORD '" + password + "'");
            for (String role : List.of("ivr_role", "subject_number_role", "activation_consent_role")) execute(connection, "GRANT " + role + " TO " + login + " WITH ADMIN FALSE, INHERIT FALSE, SET TRUE");
            assertThat(one(connection, "SELECT count(*) FROM pg_auth_members WHERE member='" + login + "'::regrole")).isEqualTo("3");
        }
        restart(); reset();
    }
    void restart() {
        if (context != null) context.close();
        context = new AnnotationConfigApplicationContext(); context.getEnvironment().setActiveProfiles("persistence");
        context.getEnvironment().getPropertySources().addFirst(new MapPropertySource("pa50", Map.of("onecall.outbound-task.enabled", "true", "onecall.outbound-task.datasource.url", base.url, "onecall.outbound-task.datasource.username", login, "onecall.outbound-task.datasource.password", password, "onecall.outbound-task.access-number-masked", "400***12")));
        context.register(OutboundTaskPersistenceConfiguration.class, OutboundTaskBindingDisplayConfiguration.class, OutboundTaskActivationLockConfiguration.class, CipherBeans.class);
        context.refresh(); service = context.getBean(CustomerOutboundCallTaskService.class); cipher = context.getBean(TestCipher.class);
        assertThat(context.getBean("outboundTaskDataSource", HikariDataSource.class).getMaximumPoolSize()).isEqualTo(2);
    }
    @Configuration(proxyBeanMethods = false)
    static class CipherBeans { @Bean TestCipher outboundTaskPhoneCipher() { return new TestCipher(); } }
    static final class TestCipher implements OutboundTaskPhoneCipher {
        final AtomicInteger seals = new AtomicInteger(), opens = new AtomicInteger();
        private final byte[] key = new byte[32];
        private byte[] crypt(int mode, byte[] nonce, byte[] input, Purpose purpose, DataClass dataClass) throws Exception {
            if (purpose != Purpose.PHONE_NUMBER || dataClass != DataClass.D06) throw new IllegalArgumentException();
            var cipher = Cipher.getInstance("AES/GCM/NoPadding"); cipher.init(mode, new SecretKeySpec(key, "AES"), new GCMParameterSpec(128, nonce));
            cipher.updateAAD("onecall:v1:PHONE_NUMBER:D06".getBytes(java.nio.charset.StandardCharsets.UTF_8)); return cipher.doFinal(input);
        }
        public OutboundTaskProviderResult<SealedPhone> seal(byte[] input, Purpose purpose, DataClass dataClass) {
            try {
                seals.incrementAndGet(); byte[] nonce = new byte[12]; new java.security.SecureRandom().nextBytes(nonce);
                byte[] encrypted = crypt(Cipher.ENCRYPT_MODE, nonce, input, purpose, dataClass);
                byte[] body = java.nio.ByteBuffer.allocate(nonce.length + encrypted.length).put(nonce).put(encrypted).array();
                return new OutboundTaskProviderResult.Available<>(new SealedPhone("v1.test.k05." + Base64.getUrlEncoder().withoutPadding().encodeToString(body)));
            } catch (Exception unavailable) { return new OutboundTaskProviderResult.Unavailable<>(); }
        }
        public OutboundTaskProviderResult<byte[]> open(SealedPhone phone, Purpose purpose, DataClass dataClass) {
            try {
                opens.incrementAndGet(); if (!phone.envelope().startsWith("v1.test.k05.")) throw new IllegalArgumentException();
                byte[] body = Base64.getUrlDecoder().decode(phone.envelope().substring(phone.envelope().lastIndexOf('.') + 1));
                return new OutboundTaskProviderResult.Available<>(crypt(Cipher.DECRYPT_MODE, Arrays.copyOfRange(body, 0, 12), Arrays.copyOfRange(body, 12, body.length), purpose, dataClass));
            } catch (Exception unavailable) { return new OutboundTaskProviderResult.Unavailable<>(); }
        }
    }
    void reset() throws Exception {
        try (var connection = admin()) {
            execute(connection, "TRUNCATE customer_iam.customer_account,organization_access.organization,subject_number.business_subject,platform.outbox_event CASCADE");
            execute(connection, "INSERT INTO customer_iam.customer_account(id,display_name) VALUES (?,'Customer'),(?,'Other')", account, other);
            execute(connection, "INSERT INTO organization_access.organization(id,display_name) VALUES (?,'Org')", organization);
            execute(connection, "INSERT INTO organization_access.organization_membership(id,organization_id,account_id,role,status) VALUES (?,?,?,'MEMBER','ACTIVE')", UUID.randomUUID(), organization, account);
            execute(connection, "INSERT INTO subject_number.business_subject(id,owner_account_id,source) VALUES (?,?,'WEB')", subject, account);
            execute(connection, "INSERT INTO subject_number.caller_number_binding(id,subject_id,number_type,number_ciphertext,number_hmac,number_masked,verified_at) VALUES (?,?,'MOBILE','v1.fixture.AAAA',?,'123***45',clock_timestamp())", binding, subject, hmac);
            execute(connection, "INSERT INTO activation_consent.service_activation(id,subject_id,status) VALUES (?,?,'ACTIVE')", UUID.randomUUID(), subject);
        }
        cipher.seals.set(0); cipher.opens.set(0);
    }
    Caller caller() { return new Caller(account, "WEB", "PERSONAL", null); }
    UUID secondBinding() throws Exception {
        UUID secondSubject = UUID.randomUUID(), secondBinding = UUID.randomUUID();
        try (var connection = admin()) {
            execute(connection, "INSERT INTO subject_number.business_subject(id,owner_account_id,source) VALUES (?,?,'WEB')", secondSubject, account);
            execute(connection, "INSERT INTO subject_number.caller_number_binding(id,subject_id,number_type,number_ciphertext,number_hmac,number_masked,verified_at) VALUES (?,?,'MOBILE','v1.fixture.AAAA',?,'234***56',clock_timestamp())", secondBinding, secondSubject, "b".repeat(64));
            execute(connection, "INSERT INTO activation_consent.service_activation(id,subject_id,status) VALUES (?,?,'ACTIVE')", UUID.randomUUID(), secondSubject);
        }
        return secondBinding;
    }
    CustomerOutboundCallTaskService responseLossService() {
        var source = context.getBean("outboundTaskDataSource", javax.sql.DataSource.class);
        var lost = new java.util.concurrent.atomic.AtomicBoolean();
        var manager = new org.springframework.jdbc.datasource.DataSourceTransactionManager(source) {
            @Override protected void doCommit(org.springframework.transaction.support.DefaultTransactionStatus status) {
                super.doCommit(status);
                if (lost.compareAndSet(false, true)) throw new org.springframework.transaction.TransactionSystemException("simulated committed response loss");
            }
        };
        manager.setRollbackOnCommitFailure(true);
        var write = new org.springframework.transaction.support.TransactionTemplate(manager);
        write.setPropagationBehavior(org.springframework.transaction.TransactionDefinition.PROPAGATION_REQUIRES_NEW);
        write.setIsolationLevel(org.springframework.transaction.TransactionDefinition.ISOLATION_READ_COMMITTED); write.setTimeout(5);
        return new DefaultCustomerOutboundCallTaskService(write, context.getBean("outboundTaskReadTransaction", org.springframework.transaction.support.TransactionTemplate.class),
                new JooqOutboundCallTaskRepository(source, context.getBean("outboundTaskDsl", org.jooq.DSLContext.class), login),
                context.getBean(com.onecall.core.subject_number.outboundtaskdisplay.OutboundTaskBindingDisplay.class),
                context.getBean(com.onecall.core.activation_consent.outboundtasklock.OutboundTaskActivationLock.class), cipher, new OutboundTaskDisplaySettings("400***12"));
    }
    void organizationBinding() throws Exception {
        try (var connection = admin()) {
            execute(connection, "TRUNCATE subject_number.business_subject CASCADE");
            execute(connection, "INSERT INTO subject_number.business_subject(id,owner_organization_id,source) VALUES (?,?,'WEB')", subject, organization);
            execute(connection, "INSERT INTO subject_number.caller_number_binding(id,subject_id,number_type,number_ciphertext,number_hmac,number_masked,verified_at) VALUES (?,?,'MOBILE','v1.fixture.AAAA',?,'123***45',clock_timestamp())", binding, subject, hmac);
            execute(connection, "INSERT INTO activation_consent.service_activation(id,subject_id,status) VALUES (?,?,'ACTIVE')", UUID.randomUUID(), subject);
        }
    }
    Caller organizationCaller() { return new Caller(account, "WEB", "ORGANIZATION", organization); }
    CreateCommand command(String key, String callee) { return new CreateCommand(binding, callee, "EVIDENCE_CALL", null, key); }
    CreateResult create(String key, String callee) { return service.create(command(key, callee), caller()); }
    Connection admin() throws SQLException { return base.admin(); }
    Connection runtime() throws SQLException { return DriverManager.getConnection(base.url, login, password); }
    String snapshot() throws Exception {
        try (var connection = admin()) { return one(connection, "SELECT coalesce(jsonb_agg(to_jsonb(task) ORDER BY task.id),'[]'::jsonb)::text FROM ivr.outbound_call_task task") + one(connection, "SELECT coalesce(jsonb_agg(to_jsonb(event) ORDER BY event.id),'[]'::jsonb)::text FROM platform.outbox_event event"); }
    }
    int count(String table) throws Exception { try (var connection = admin()) { return Integer.parseInt(one(connection, "SELECT count(*) FROM " + table)); } }
    String nonTaskSnapshot() throws Exception {
        var result = new TreeMap<String, String>();
        try (var connection = admin(); var statement = connection.createStatement(); var rows = statement.executeQuery("SELECT schemaname,tablename FROM pg_tables WHERE schemaname IN ('ivr','evidence','entitlement_metering','activation_consent','subject_number','platform') AND tablename NOT IN ('outbound_call_task','outbox_event') ORDER BY 1,2")) {
            while (rows.next()) {
                String table = rows.getString(1) + "." + rows.getString(2);
                result.put(table, one(connection, "SELECT coalesce(jsonb_agg(to_jsonb(entry) ORDER BY to_jsonb(entry)::text),'[]'::jsonb)::text FROM " + table + " entry"));
            }
        }
        return result.toString();
    }
    void insertLegacy(String taskId, String status, Instant expiry) throws Exception {
        insertLegacy(taskId, status, expiry, "legacy-key");
    }
    void insertLegacy(String taskId, String status, Instant expiry, String idempotencyKey) throws Exception {
        insertLegacy(taskId, status, expiry, idempotencyKey, binding, subject, hmac, caller());
    }
    void insertLegacy(String taskId, String status, Instant expiry, String key, UUID taskBinding, UUID taskSubject, String taskHmac, Caller creator) throws Exception {
        var command = new CreateCommand(taskBinding, "123456", "EVIDENCE_CALL", null, key);
        try (var connection = admin()) {
            execute(connection, "INSERT INTO ivr.outbound_call_task(id,task_id,caller_binding_id,subject_id,owner_account_id,owner_organization_id,created_by_account_id,caller_number_hmac,callee_ciphertext,callee_masked,business_type,status,ttl_seconds,expires_at,idempotency_key,request_fingerprint,created_at,updated_at,terminal_at) VALUES (?,?,?,?,?,?,?,?,'v1.fixture.AAAA','123*56','EVIDENCE_CALL',?,30,?::timestamptz,?,?,?::timestamptz,?::timestamptz,?::timestamptz)", UUID.randomUUID(), taskId, taskBinding, taskSubject, creator.organizationId() == null ? creator.accountId() : null, creator.organizationId(), creator.accountId(), taskHmac, status, expiry.toString(), key, OutboundCallTaskSemantics.fingerprint(command, creator, taskSubject, taskHmac), expiry.minusSeconds(30).toString(), expiry.minusSeconds(30).toString(), Set.of("PENDING", "CLAIMED").contains(status) ? null : expiry.toString());
        }
    }
    void call(String status, boolean sameCaller) throws Exception {
        try (var connection = admin()) { call(connection, status, sameCaller); }
    }
    void call(Connection connection, String status, boolean sameCaller) throws Exception {
            UUID session = UUID.randomUUID(); String call = UUID.randomUUID().toString();
            execute(connection, "INSERT INTO ivr.inbound_session(id,call_id,subject_id,status,trusted_caller,caller_ciphertext,caller_number_hmac,caller_masked,access_number_masked,node_id,protocol_version,prompt_version,confirmed_at,confirmed_subject_id) VALUES (?,?,?,'CONFIRMED',true,'v1.fixture.AAAA',?,'123***45','400***12','test','v1','v1',clock_timestamp(),?)", session, call, subject, sameCaller ? hmac : "b".repeat(64), subject);
            execute(connection, "INSERT INTO ivr.call_record(id,call_id,session_id,subject_id,caller_ciphertext,caller_number_hmac,caller_masked,access_number_masked,status,node_id,protocol_version,started_at,ended_at) VALUES (?,?,?,?,'v1.fixture.AAAA',?,'123***45','400***12',?,'test','v1',clock_timestamp(),CASE WHEN ? IN ('ACTIVE','UNKNOWN') THEN NULL ELSE clock_timestamp() END)", UUID.randomUUID(), call, session, subject, sameCaller ? hmac : "b".repeat(64), status, status);
    }
    void awaitBlocked() throws Exception {
        long deadline = System.nanoTime() + java.util.concurrent.TimeUnit.SECONDS.toNanos(2);
        try (var connection = admin()) {
            while (System.nanoTime() < deadline) if (!one(connection, "SELECT count(*) FROM pg_stat_activity WHERE usename='" + login + "' AND wait_event_type='Lock'").equals("0")) return;
        }
        throw new AssertionError("No actual PostgreSQL lock wait observed");
    }
    @Override public void close() { if (context != null) context.close(); base.close(); }
}
