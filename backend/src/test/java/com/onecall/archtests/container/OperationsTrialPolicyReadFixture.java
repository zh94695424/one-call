package com.onecall.archtests.container;

import static org.assertj.core.api.Assertions.*;
import static com.onecall.archtests.container.CustomerBusinessNumbersFixture.*;

import com.onecall.core.operations_iam.subjectread.OperationsTrialPolicyReadService;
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

final class OperationsTrialPolicyReadFixture implements AutoCloseable {
    static final String BASE = "/api/v1/operations/trial-policies";
    CustomerBusinessNumbersFixture base = new CustomerBusinessNumbersFixture();
    final UUID employee = new UUID(44, 1), ops = new UUID(44, 2), disabled = new UUID(44, 3);
    final Instant time = Instant.parse("2026-11-27T00:00:00.123456Z");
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
    OperationsTrialPolicyReadService service;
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
    void start() throws Exception { start(false); }
    private void start(boolean legacyProjection) throws Exception {
        try {
            base.start(legacyProjection ? "021" : null);
            if (legacyProjection) {
                try (var connection = admin()) {
                    int index = 1;
                    for (UUID identifier : List.of(employee, ops, disabled)) {
                        execute(connection, "INSERT INTO operations_iam.employee_account(id,login_name_hmac,login_name_masked,auth_issuer,auth_subject_hmac,display_name,role,status) VALUES (?, ?, 'fixture', 'fixture', ?, 'PA44', ?, ?)", identifier, "%064x".formatted(index), "%064x".formatted(index + 100), identifier.equals(ops) ? "OPS" : "ADMIN", identifier.equals(disabled) ? "DISABLED" : "ACTIVE");
                        index++;
                    }
                }
                seedLegacyProjectionRows();
                assertThat(org.flywaydb.core.Flyway.configure().dataSource(base.url, "fixture_admin", base.password).locations("classpath:db/migration").target("023").load().migrate().migrationsExecuted).isEqualTo(2);
                base.provision();
            }
            try (var connection = admin()) {
                execute(connection, "ALTER ROLE pa36_operations PASSWORD '" + base.password + "'");
                execute(connection, "ALTER ROLE pa27_query PASSWORD '" + base.password + "'");
            }
            var settings = new HashMap<String, Object>();
            String prefix = "onecall.operations-subject-read.";
            settings.put(prefix + "enabled", "true");
            settings.put(prefix + "datasource.url", base.url);
            settings.put(prefix + "datasource.username", login);
            settings.put(prefix + "datasource.password", base.password);
            var key = com.onecall.archtests.operations.OperationsTrialPolicyReadTestProviders.properties().cursor().keys().getFirst();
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
                    .initializers(application -> application.getEnvironment().getPropertySources().addFirst(new MapPropertySource("pa44-fixture", settings)))
                    .run("--server.port=0", "--spring.main.banner-mode=off");
            port = ((ServletWebServerApplicationContext) context).getWebServer().getPort();
            service = context.getBean(OperationsTrialPolicyReadService.class);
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
            execute(connection, "TRUNCATE operations_iam.employee_account, entitlement_metering.trial_policy_version, platform.outbox_event, audit.audit_fact CASCADE");
            int index = 1;
            for (UUID identifier : List.of(employee, ops, disabled)) {
                execute(connection, "INSERT INTO operations_iam.employee_account(id,login_name_hmac,login_name_masked,auth_issuer,auth_subject_hmac,display_name,role,status) VALUES (?,?,'fixture','fixture',?,'PA44',?,?)",
                        identifier, "%064x".formatted(index), "%064x".formatted(index + 100), identifier.equals(ops) ? "OPS" : "ADMIN", identifier.equals(disabled) ? "DISABLED" : "ACTIVE");
                index++;
            }
        }
        sessions.sessions.clear();
        for (var entry : Map.of("admin", employee, "ops", ops, "disabled", disabled, "missing", new UUID(44, 99)).entrySet())
            sessions.sessions.put(entry.getKey(), new VerifiedEmployeeSession(entry.getValue(), EmployeeBearerAuthenticator.AUDIENCE));
        sessions.sessions.put("wrong", new VerifiedEmployeeSession(employee, "onecall:customer-session:v1"));
    }
    UUID policy(int versionNo, boolean enabled, Instant publishedAt) throws Exception {
        UUID identity = new UUID(45, versionNo);
        try (var connection = admin()) {
            execute(connection, "INSERT INTO entitlement_metering.trial_policy_version(id,campaign_key,version_no,granted_seconds,valid_days,enabled,snapshot,snapshot_sha256,published_by_employee_id,published_at,revision) VALUES (?,'FIRST-TRIAL',?,?,?,?,'{}'::jsonb,?,?,?::timestamptz,1)",
                    identity, versionNo, 3600, 30, enabled, repeat('a', 64), employee, publishedAt == null ? null : publishedAt.toString());
        }
        return identity;
    }
    private static String repeat(char value, int count) { return String.valueOf(value).repeat(count); }
    void seedProjectionClasses() throws Exception {
        close(); base = new CustomerBusinessNumbersFixture(); start(true);
        for (var entry : Map.of("admin", employee, "ops", ops, "disabled", disabled).entrySet()) sessions.sessions.put(entry.getKey(), new VerifiedEmployeeSession(entry.getValue(), EmployeeBearerAuthenticator.AUDIENCE));
    }
    private void seedLegacyProjectionRows() throws Exception {
        policy(1, false, null);
        policy(2, true, time);
        policy(3, false, time.minusSeconds(60));
        policy(4, true, null);
    }
    void bulk(int count) throws Exception {
        try (var connection = admin()) {
            execute(connection, """
                    INSERT INTO entitlement_metering.trial_policy_version(id,campaign_key,version_no,granted_seconds,valid_days,enabled,snapshot,snapshot_sha256,published_by_employee_id,published_at,revision)
                    SELECT md5('pa44-policy-'||n)::uuid,'FIRST-TRIAL',n,3600,30,false,'{}'::jsonb,repeat('a',64),?,NULL,1
                    FROM generate_series(1,?) n
                    """, employee, count);
            execute(connection, "ANALYZE entitlement_metering.trial_policy_version");
        }
    }
    String inventory() throws Exception {
        try (var connection = admin()) {
            var names = new ArrayList<String>();
            try (var statement = connection.createStatement(); var rows = statement.executeQuery(
                    "SELECT quote_ident(n.nspname)||'.'||quote_ident(c.relname) FROM pg_class c JOIN pg_namespace n ON n.oid=c.relnamespace WHERE c.relkind='r' AND n.nspname NOT IN ('pg_catalog','information_schema') AND n.nspname !~ '^pg_toast' ORDER BY 1")) {
                while (rows.next()) names.add(rows.getString(1));
            }
            var result = new StringBuilder();
            for (String table : names) result.append(table).append(':').append(OperationsIvrSessionReadFixture.one(connection,
                    "SELECT coalesce(md5(string_agg(row_to_json(facts)::text,E'\\n' ORDER BY row_to_json(facts)::text)),'EMPTY') FROM " + table + " facts")).append('\n');
            return result.toString();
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
