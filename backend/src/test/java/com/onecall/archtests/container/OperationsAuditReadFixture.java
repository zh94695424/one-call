package com.onecall.archtests.container;

import static org.assertj.core.api.Assertions.*;
import static com.onecall.archtests.container.CustomerBusinessNumbersFixture.*;

import com.onecall.core.operations_iam.subjectread.OperationsAuditReadService;
import com.onecall.core.operations_iam.subjectread.OperationsReadContext;
import com.onecall.core.operations_iam.internal.security.*;
import com.onecall.archtests.support.SyntheticEmployeeSessions;
import com.onecall.core.OneCallApplication;
import com.zaxxer.hikari.HikariDataSource;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.sql.Connection;
import java.sql.DriverManager;
import java.time.Duration;
import java.time.Instant;
import java.util.*;
import org.jooq.DSLContext;
import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.web.server.servlet.context.ServletWebServerApplicationContext;
import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.context.ConfigurableApplicationContext;
import org.springframework.context.annotation.Bean;
import org.springframework.core.env.MapPropertySource;
import org.springframework.transaction.support.TransactionTemplate;
import jakarta.servlet.*;
import tools.jackson.databind.json.JsonMapper;

final class OperationsAuditReadFixture implements AutoCloseable {
    static final String BASE = "/api/v1/operations/audit";
    final CustomerBusinessNumbersFixture base = new CustomerBusinessNumbersFixture();
    final UUID employee = new UUID(45, 1), ops = new UUID(45, 2), disabled = new UUID(45, 3);
    final UUID account = new UUID(45, 10), subject = new UUID(45, 11), order = new UUID(45, 12),
            consent = new UUID(45, 13), version = new UUID(45, 14), grant = new UUID(45, 15),
            system = new UUID(45, 16), service = new UUID(45, 17);
    final Instant time = Instant.parse("2026-11-30T00:00:00.123456Z");
    final String canary = "PA45-REQ-CANARY-" + new UUID(45, 90);
    final String login = "pa36_operations";
    final HttpClient client = HttpClient.newHttpClient();
    final JsonMapper mapper = JsonMapper.builder().build();
    ConfigurableApplicationContext context;
    HikariDataSource pool;
    DSLContext dsl;
    TransactionTemplate transaction;
    OperationsReadContext scope;
    SyntheticEmployeeSessions sessions;
    ErrorWitness witness;
    OperationsAuditReadService auditService;
    int port;

    @TestConfiguration(proxyBeanMethods = false)
    static class Sessions {
        @Bean SyntheticEmployeeSessions syntheticEmployeeSessions() { return new SyntheticEmployeeSessions(); }
        @Bean ErrorWitness errorWitness() { return new ErrorWitness(); }
        @Bean FilterRegistrationBean<Filter> errorWitnessRegistration(ErrorWitness witness) {
            Filter observer = (incoming, outgoing, chain) -> {
                witness.observe((jakarta.servlet.http.HttpServletRequest) incoming);
                chain.doFilter(incoming, outgoing);
            };
            var registration = new FilterRegistrationBean<>(observer);
            registration.addUrlPatterns("/*");
            registration.setDispatcherTypes(DispatcherType.ERROR);
            registration.setOrder(org.springframework.core.Ordered.HIGHEST_PRECEDENCE);
            return registration;
        }
        @Bean static org.springframework.beans.factory.config.BeanPostProcessor productionErrorFilterAfterWitness() {
            return new org.springframework.beans.factory.config.BeanPostProcessor() {
                @Override public Object postProcessAfterInitialization(Object bean, String beanName) {
                    if ("operationsErrorBoundaryFilterRegistration".equals(beanName) && bean instanceof FilterRegistrationBean<?> registration)
                        registration.setOrder(org.springframework.core.Ordered.HIGHEST_PRECEDENCE + 1);
                    return bean;
                }
            };
        }
    }
    static final class ErrorWitness {
        private final List<Map<String, Object>> observations = Collections.synchronizedList(new ArrayList<>());
        void observe(jakarta.servlet.http.HttpServletRequest request) {
            var observation = new LinkedHashMap<String, Object>();
            observation.put("method", request.getAttribute(RequestDispatcher.ERROR_METHOD));
            observation.put("uri", request.getAttribute(RequestDispatcher.ERROR_REQUEST_URI));
            observation.put("status", request.getAttribute(RequestDispatcher.ERROR_STATUS_CODE));
            observation.put("contextPath", request.getContextPath());
            observations.add(observation);
        }
        List<Map<String, Object>> drain() {
            synchronized (observations) {
                var drained = List.copyOf(observations);
                observations.clear();
                return drained;
            }
        }
    }
    void start() throws Exception { start(true); }
    void start(boolean enabled) throws Exception {
        try {
            base.start(null);
            try (var connection = admin()) {
                execute(connection, "ALTER ROLE pa36_operations PASSWORD '" + base.password + "'");
                execute(connection, "ALTER ROLE pa27_query PASSWORD '" + base.password + "'");
            }
            var settings = new HashMap<String, Object>();
            String prefix = "onecall.operations-subject-read.";
            settings.put(prefix + "enabled", Boolean.toString(enabled));
            settings.put(prefix + "datasource.url", base.url);
            settings.put(prefix + "datasource.username", login);
            settings.put(prefix + "datasource.password", base.password);
            var key = com.onecall.archtests.operations.OperationsAuditReadTestProviders.properties().cursor().keys().getFirst();
            settings.put(prefix + "cursor.active-key-id", key.id());
            settings.put(prefix + "cursor.keys[0].id", key.id());
            settings.put(prefix + "cursor.keys[0].material", key.material());
            settings.put("onecall.customer.persistence.url", base.url);
            settings.put("onecall.customer.persistence.username", "pa27_customer");
            settings.put("onecall.customer.persistence.password", base.password);
            settings.put("onecall.persistence.url", base.url);
            settings.put("onecall.persistence.username", "pa27_query");
            settings.put("onecall.persistence.password", base.password);
            settings.put("onecall.customer.business-numbers.cursor-hmac-key", Base64.getEncoder().encodeToString(new byte[32]));
            settings.put("onecall.customer.evidence.cursor-hmac-key", Base64.getEncoder().encodeToString(new byte[32]));
            for (String keyName : List.of("onecall.sharing-command.enabled", "onecall.sharing-admission.datasource.enabled", "onecall.evidence-media-read.datasource.enabled"))
                settings.put(keyName, "false");
            context = new SpringApplicationBuilder(OneCallApplication.class, Sessions.class).profiles("web", "persistence")
                    .initializers(application -> application.getEnvironment().getPropertySources().addFirst(new MapPropertySource("pa45-fixture", settings)))
                    .run("--server.port=0", "--spring.main.banner-mode=off");
            port = ((ServletWebServerApplicationContext) context).getWebServer().getPort();
            sessions = context.getBean(SyntheticEmployeeSessions.class);
            witness = context.getBean(ErrorWitness.class);
            if (!enabled) return;
            auditService = context.getBean(OperationsAuditReadService.class);
            dsl = context.getBean("operationsSubjectReadDsl", DSLContext.class);
            scope = context.getBean("operationsSubjectReadContext", OperationsReadContext.class);
            transaction = context.getBean("operationsSubjectReadTransactionTemplate", TransactionTemplate.class);
            pool = context.getBean("operationsSubjectReadDataSource", HikariDataSource.class);
            sessions = context.getBean(SyntheticEmployeeSessions.class);
            witness = context.getBean(ErrorWitness.class);
        } catch (Exception | Error failure) { close(); throw failure; }
    }
    Connection admin() throws Exception { return base.admin(); }
    Connection runtime() throws Exception { return DriverManager.getConnection(base.url, login, base.password); }
    void reset() throws Exception {
        dsl.configuration().set(new org.jooq.ExecuteListenerProvider[0]);
        try (var connection = admin()) {
            execute(connection, "TRUNCATE operations_iam.employee_account, audit.audit_fact, platform.outbox_event CASCADE");
            int index = 1;
            for (UUID identifier : List.of(employee, ops, disabled)) {
                execute(connection, "INSERT INTO operations_iam.employee_account(id,login_name_hmac,login_name_masked,auth_issuer,auth_subject_hmac,display_name,role,status) VALUES (?,?,'fixture','fixture',?,'PA45',?,?)",
                        identifier, "%064x".formatted(index), "%064x".formatted(index + 100), identifier.equals(ops) ? "OPS" : "ADMIN", identifier.equals(disabled) ? "DISABLED" : "ACTIVE");
                index++;
            }
        }
        sessions.sessions.clear();
        for (var entry : Map.of("admin", employee, "ops", ops, "disabled", disabled, "missing", new UUID(45, 99)).entrySet())
            sessions.sessions.put(entry.getKey(), new VerifiedEmployeeSession(entry.getValue(), EmployeeBearerAuthenticator.AUDIENCE));
        sessions.sessions.put("wrong", new VerifiedEmployeeSession(employee, "onecall:customer-session:v1"));
    }
    UUID append(Instant occurredAt, String actorType, UUID actorId, String actionCode, String objectType, UUID objectId,
            String reasonCode, String before, String after, String requestId, String traceId) throws Exception {
        return appendAt(occurredAt.toString(), actorType, actorId, actionCode, objectType, objectId, reasonCode, before, after, requestId, traceId);
    }
    UUID appendAt(String occurredAt, String actorType, UUID actorId, String actionCode, String objectType, UUID objectId,
            String reasonCode, String before, String after, String requestId, String traceId) throws Exception {
        try (var connection = admin(); var statement = connection.prepareStatement(
                "SELECT audit.append_fact(?::timestamptz, ?::text, ?::uuid, ?::text, ?::text, ?::uuid, ?::text, ?::jsonb, ?::jsonb, ?::text, ?::text)")) {
            statement.setString(1, occurredAt);
            statement.setString(2, actorType);
            statement.setString(3, actorId == null ? null : actorId.toString());
            statement.setString(4, actionCode);
            statement.setString(5, objectType);
            statement.setString(6, objectId == null ? null : objectId.toString());
            statement.setString(7, reasonCode);
            statement.setString(8, before);
            statement.setString(9, after);
            statement.setString(10, requestId);
            statement.setString(11, traceId);
            try (var rows = statement.executeQuery()) {
                assertThat(rows.next()).isTrue();
                UUID identity = rows.getObject(1, UUID.class);
                assertThat(identity).as("append_fact returned the inserted identity for " + actionCode).isNotNull();
                return identity;
            }
        }
    }
    String orderShape() {
        return "{\"orderId\":\"" + order + "\",\"orderNo\":\"PA45-NO-1\",\"accountId\":\"" + account + "\",\"ownerOrganizationId\":\"" + new UUID(45, 20)
                + "\",\"subjectId\":\"" + subject + "\",\"channel\":\"MINIAPP\",\"catalogVersionId\":\"" + version + "\",\"catalogOfferId\":\"" + new UUID(45, 21)
                + "\",\"purchaseConsentId\":\"" + consent + "\",\"amountCents\":100,\"currency\":\"CNY\",\"versionToken\":\"PA45-VT\",\"snapshotSha256\":\""
                + "a".repeat(64) + "\",\"createdAt\":\"2026-11-30T00:00:00Z\"}";
    }
    String claimShape() { return "{\"reason\":\"CLAIM_APPROVED\",\"outcome\":\"APPROVED\",\"riskEvaluation\":\"LOW\"}"; }
    String consentShape() {
        return "{\"consentId\":\"" + consent + "\",\"subjectId\":\"" + subject + "\",\"accountId\":\"" + account + "\",\"channel\":\"MINIAPP\","
                + "\"purpose\":\"PURCHASE\",\"eventId\":\"" + new UUID(45, 22) + "\",\"policyCode\":\"PA45-POLICY\",\"policyVersion\":1,"
                + "\"promptVersion\":\"v1\",\"action\":\"ACCEPT\",\"snapshotSha256\":\"" + "b".repeat(64) + "\",\"acceptedAt\":\"2026-11-30T00:00:00Z\"}";
    }
    void seedValid() throws Exception {
        String trace = new UUID(45, 30).toString();
        append(time, "ACCOUNT", account, "ORDER_CREATED", "CUSTOMER_ORDER", order, null, null, orderShape(), canary, trace);
        append(time.minusSeconds(60), "ACCOUNT", account, "SUBJECT_CLAIM_DECIDED", "BUSINESS_SUBJECT", subject, "CLAIM_APPROVED", null, claimShape(), null, trace);
        append(time.minusSeconds(120), "ACCOUNT", account, "PURCHASE_CONSENT_RECORDED", "CONSENT_RECORD", consent, null, null, consentShape(), null, trace);
        append(time.minusSeconds(180), "EMPLOYEE", employee, "SUBJECT_SUSPEND", "SUBJECT", subject, "ABUSE_REPORT",
                "{\"status\":\"ACTIVE\",\"revision\":3,\"reasonCode\":\"ABUSE_REPORT\"}",
                "{\"status\":\"SUSPENDED\",\"revision\":4,\"reasonCode\":\"ABUSE_REPORT\"}", null, trace);
        append(time.minusSeconds(240), "EMPLOYEE", employee, "CATALOG_DRAFT_CREATE", "CATALOG_VERSION", version, "ACTION_DERIVED", null,
                "{\"productId\":\"" + new UUID(45, 23) + "\",\"versionNo\":1,\"saleStatus\":\"DRAFT\",\"revision\":1,\"snapshotSha256\":\"" + "c".repeat(64) + "\"}", null, trace);
        append(time.minusSeconds(300), "EMPLOYEE", employee, "CATALOG_VERSION_PUBLISH", "CATALOG_VERSION", version, "ACTION_DERIVED",
                "{\"status\":\"DRAFT\",\"revision\":1,\"snapshotSha256\":\"" + "c".repeat(64) + "\"}",
                "{\"status\":\"ACTIVE\",\"revision\":2,\"snapshotSha256\":\"" + "d".repeat(64) + "\"}", null, trace);
        append(time.minusSeconds(360), "ACCOUNT", account, "SHARE_GRANT_CREATE", "EVIDENCE_SHARE_GRANT", grant, null, null,
                "{\"status\":\"ACTIVE\",\"revision\":1}", null, trace);
        append(time.minusSeconds(420), "SYSTEM", null, "SEED_SYSTEM_ABSENT", "SYSTEM", null, null, null, null, null, trace);
        append(time.minusSeconds(480), "SYSTEM", system, "SEED_SYSTEM_IDENTIFIED", "SYSTEM", system, null,
                "{\"status\":\"ACTIVE\",\"revision\":0,\"reasonCode\":\"SEED\"}", null, null, trace);
        append(time.minusSeconds(540), "SERVICE", service, "SEED_ENVELOPE_REDACTION", "SUBJECT", subject, null,
                "{\"status\":\"ACTIVE\",\"detail\":{\"enc\":\"v1.aaa.bbb\"}}",
                "{\"revision\":2,\"reasonCode\":\"X\",\"extra\":{\"enc\":\"v1.ccc.ddd\"}}", null, null);
        append(time.minusSeconds(600), "SYSTEM", null, "SEED_REVISION_MAX", "SYSTEM", null, null, null,
                "{\"revision\":2147483647}", null, trace);
        seedTieGroup();
        assertCount(16);
    }
    List<UUID> seedTieGroup() throws Exception {
        var identities = new ArrayList<UUID>();
        for (int index = 0; index < 5; index++)
            identities.add(append(time.minusSeconds(660), "SYSTEM", null, "SEED_TIE_GROUP", "SYSTEM", null, null, null,
                    "{\"status\":\"ACTIVE\"}", null, new UUID(45, 31).toString()));
        return identities;
    }
    void seedNonProjectable() throws Exception {
        Instant head = time.minusSeconds(3600);
        String trace = new UUID(45, 32).toString();
        append(head, "SYSTEM", null, "SEED_VALID_HEAD_A", "SYSTEM", null, null, null, "{\"status\":\"ACTIVE\"}", null, trace);
        append(head.minusSeconds(60), "SYSTEM", null, "SEED_VALID_HEAD_B", "SYSTEM", null, null, null, "{\"status\":\"ACTIVE\"}", null, trace);
        append(head.minusSeconds(120), "ACCOUNT", account, "ORDER_CREATED", "CUSTOMER_ORDER", order, null, null, orderShape(),
                "PA45-REQ-CANARY-" + new UUID(45, 91), trace);
        append(head.minusSeconds(180), "ACCOUNT", account, "SUBJECT_CLAIM_DECIDED", "BUSINESS_SUBJECT", subject, "CLAIM_APPROVED", null, claimShape(), null, trace);
        append(head.minusSeconds(240), "ACCOUNT", account, "PURCHASE_CONSENT_RECORDED", "CONSENT_RECORD", consent, null, null, consentShape(), null, trace);
        append(head.minusSeconds(300), "SYSTEM", null, "SEED_NULL_ARRAY", "SYSTEM", null, null, "[{\"status\":\"SUSPENDED\"}]", null, null, trace);
        append(head.minusSeconds(360), "SYSTEM", null, "SEED_NULL_ENVELOPE", "SYSTEM", null, null, null, "{\"enc\":\"v1.aaa.bbb\"}", null, trace);
        append(head.minusSeconds(420), "SYSTEM", null, "SEED_NULL_WRONG_TYPE", "SYSTEM", null, null, "{\"status\":123}", "{\"revision\":\"2\"}", null, trace);
        append(head.minusSeconds(480), "SYSTEM", null, "SEED_NULL_REVISION_RANGE", "SYSTEM", null, null, "{\"revision\":5000000000}", "{\"revision\":-1}", null, trace);
        append(head.minusSeconds(540), "ACCOUNT", account, "SHARE_GRANT_REVOKE", "EVIDENCE_SHARE_GRANT", grant, null,
                "{\"status\":\"ACTIVE\",\"revision\":1}", "{\"status\":\"REVOKED\",\"revision\":2,\"reasonCode\":null}", null, trace);
        append(head.minusSeconds(600), "SYSTEM", null, "SEED_VALID_TAIL_A", "SYSTEM", null, null, null, "{\"status\":\"ACTIVE\"}", null, trace);
        append(head.minusSeconds(660), "SYSTEM", null, "SEED_VALID_TAIL_B", "SYSTEM", null, null, null, "{\"status\":\"ACTIVE\"}", null, trace);
        appendAt("0001-01-01 00:00:00+00 BC", "SYSTEM", null, "SEED_OUT_OF_RANGE", "SYSTEM", null, null, null, "{\"status\":\"ACTIVE\"}", null, trace);
        assertCount(13);
    }
    void bulk(int count) throws Exception {
        try (var connection = admin()) {
            execute(connection, "SELECT audit.append_fact(?::timestamptz - (n || ' seconds')::interval, 'SYSTEM', NULL, 'SEED_BULK', 'SYSTEM', NULL, NULL, NULL, '{\"status\":\"ACTIVE\"}'::jsonb, NULL, NULL) FROM generate_series(1, ?) n",
                    time.toString(), count);
            execute(connection, "ANALYZE audit.audit_fact");
        }
        assertCount(count);
    }
    void assertCount(int expected) throws Exception {
        try (var connection = admin()) {
            assertThat(Integer.parseInt(OperationsIvrSessionReadFixture.one(connection, "SELECT count(*) FROM audit.audit_fact"))).isEqualTo(expected);
        }
    }
    Map<String, String> tableDigests() throws Exception {
        try (var connection = admin()) {
            var names = new ArrayList<String>();
            try (var statement = connection.createStatement(); var rows = statement.executeQuery(
                    "SELECT quote_ident(n.nspname)||'.'||quote_ident(c.relname) FROM pg_class c JOIN pg_namespace n ON n.oid=c.relnamespace WHERE c.relkind='r' AND n.nspname NOT IN ('pg_catalog','information_schema') AND n.nspname !~ '^pg_toast' ORDER BY 1")) {
                while (rows.next()) names.add(rows.getString(1));
            }
            var result = new TreeMap<String, String>();
            for (String table : names) result.put(table, OperationsIvrSessionReadFixture.one(connection,
                    "SELECT coalesce(md5(string_agg(row_to_json(facts)::text,E'\\n' ORDER BY row_to_json(facts)::text)),'EMPTY') FROM " + table + " facts"));
            return Collections.unmodifiableMap(result);
        }
    }
    static Set<String> changedTables(Map<String, String> before, Map<String, String> after) {
        var names = new TreeSet<>(before.keySet()); names.addAll(after.keySet());
        names.removeIf(name -> before.containsKey(name) == after.containsKey(name) && Objects.equals(before.get(name), after.get(name)));
        return names;
    }
    String inventory() throws Exception { return inventory(Set.of()); }
    String inventory(Set<String> excluded) throws Exception {
        var result = new StringBuilder();
        tableDigests().forEach((table, digest) -> {
            if (!excluded.contains(table)) result.append(table).append(':').append(digest).append('\n');
        });
        return result.toString();
    }
    Set<UUID> accessEventTraces() throws Exception {
        try (var connection = admin(); var statement = connection.createStatement(); var rows = statement.executeQuery("SELECT trace_id FROM audit.audit_access_event")) {
            var result = new TreeSet<UUID>(); while (rows.next()) assertThat(result.add(rows.getObject(1, UUID.class))).isTrue();
            return result;
        }
    }
    List<Map<String, String>> accessEvents(UUID trace) throws Exception {
        try (var connection = admin(); var statement = connection.prepareStatement(
                "SELECT * FROM audit.audit_access_event WHERE trace_id=? ORDER BY id")) {
            statement.setObject(1, trace);
            try (var rows = statement.executeQuery()) {
                var events = new ArrayList<Map<String, String>>();
                while (rows.next()) {
                    var event = new TreeMap<String, String>();
                    for (int index = 1; index <= rows.getMetaData().getColumnCount(); index++)
                        event.put(rows.getMetaData().getColumnName(index), rows.getString(index));
                    events.add(Collections.unmodifiableMap(event));
                }
                return List.copyOf(events);
            }
        }
    }
    String securityInventory() throws Exception {
        try (var connection = admin()) {
            var result = new StringBuilder();
            for (String sql : List.of(
                    "SELECT oid,rolname,rolsuper,rolinherit,rolcreaterole,rolcreatedb,rolcanlogin,rolreplication,rolbypassrls,rolconfig FROM pg_roles",
                    "SELECT * FROM pg_auth_members",
                    "SELECT * FROM pg_db_role_setting",
                    "SELECT oid,nspname,nspowner,nspacl FROM pg_namespace",
                    "SELECT oid,relname,relnamespace,relowner,relkind,relacl,relnatts,relchecks,reloptions FROM pg_class WHERE relnamespace IN (SELECT oid FROM pg_namespace WHERE nspname !~ '^pg_' AND nspname <> 'information_schema')",
                    "SELECT attrelid,attname,atttypid,attnum,attnotnull,attisdropped,attacl FROM pg_attribute WHERE attrelid IN (SELECT oid FROM pg_class WHERE relnamespace IN (SELECT oid FROM pg_namespace WHERE nspname !~ '^pg_' AND nspname <> 'information_schema'))",
                    "SELECT * FROM pg_default_acl",
                    "SELECT * FROM pg_constraint WHERE connamespace IN (SELECT oid FROM pg_namespace WHERE nspname !~ '^pg_' AND nspname <> 'information_schema')",
                    "SELECT oid,tgrelid,tgname,tgfoid,tgtype,tgenabled,tgisinternal,tgconstraint,tgdeferrable,tginitdeferred,tgattr,tgargs,tgqual FROM pg_trigger WHERE tgrelid IN (SELECT oid FROM pg_class WHERE relnamespace IN (SELECT oid FROM pg_namespace WHERE nspname !~ '^pg_' AND nspname <> 'information_schema'))",
                    "SELECT oid,proname,pronamespace,proowner,prolang,prosecdef,provolatile,proargtypes,prosrc,proconfig,proacl FROM pg_proc WHERE pronamespace IN (SELECT oid FROM pg_namespace WHERE nspname !~ '^pg_' AND nspname <> 'information_schema')",
                    "SELECT * FROM pg_sequences",
                    "SELECT name,setting,unit,context,source FROM pg_settings",
                    "SELECT datname,datdba,datacl FROM pg_database WHERE datname=current_database()")) {
                result.append(sql).append(':').append(OperationsIvrSessionReadFixture.one(connection,
                        "SELECT coalesce(md5(string_agg(row_to_json(facts)::text,E'\\n' ORDER BY row_to_json(facts)::text)),'EMPTY') FROM (" + sql + ") facts")).append('\n');
            }
            return result.toString();
        }
    }
    void clean() throws Exception {
        for (int index = 0; index < 4; index++) try (var connection = pool.getConnection()) {
            assertThat(connection.getAutoCommit()).isTrue();
            assertThat(connection.isReadOnly()).isFalse();
            assertThat(connection.getTransactionIsolation()).isEqualTo(Connection.TRANSACTION_READ_COMMITTED);
            assertThat(OperationsIvrSessionReadFixture.one(connection, "SELECT current_user||'|'||session_user")).isEqualTo(login + "|" + login);
            for (String setting : List.of("statement_timeout", "lock_timeout", "idle_in_transaction_session_timeout"))
                assertThat(OperationsIvrSessionReadFixture.one(connection, "SHOW " + setting)).isEqualTo("0");
        }
    }
    HttpResponse<String> request(String method, String path, String token) throws Exception {
        var builder = HttpRequest.newBuilder(URI.create("http://127.0.0.1:" + port + path)).timeout(Duration.ofSeconds(15))
                .method(method, HttpRequest.BodyPublishers.noBody());
        if (token != null) builder.header("Authorization", "Bearer " + token);
        return client.send(builder.build(), HttpResponse.BodyHandlers.ofString());
    }
    @Override public void close() {
        if (context != null) context.close();
        base.close();
    }
}
