package com.onecall.archtests;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;
import com.onecall.core.ivr.internal.customeroutboundtask.*;
import java.nio.file.*;
import java.util.*;
import javax.sql.DataSource;
import org.jooq.Field;
import org.jooq.SQLDialect;
import org.jooq.impl.DSL;
import org.jooq.tools.jdbc.MockConnection;
import org.jooq.tools.jdbc.MockResult;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;

class CustomerOutboundCallTaskConfigurationTests {
    @Test void rejectsWrongManagerPropagationReadOnlyAndWitnessConfiguration() throws Exception {
        for (String variant : List.of("manager", "source", "rollback", "timeout", "propagation", "isolation", "write-read-only", "read-write", "split-manager")) {
            var source = mock(DataSource.class); var dsl = mock(org.jooq.DSLContext.class);
            var manager = new org.springframework.jdbc.datasource.DataSourceTransactionManager(source); manager.setRollbackOnCommitFailure(true);
            var write = new org.springframework.transaction.support.TransactionTemplate(manager);
            var read = new org.springframework.transaction.support.TransactionTemplate(manager);
            for (var template : List.of(write, read)) {
                template.setTimeout(5); template.setPropagationBehavior(org.springframework.transaction.TransactionDefinition.PROPAGATION_REQUIRES_NEW);
                template.setIsolationLevel(org.springframework.transaction.TransactionDefinition.ISOLATION_READ_COMMITTED);
            }
            read.setReadOnly(true);
            switch (variant) {
                case "manager" -> write.setTransactionManager(mock(org.springframework.transaction.PlatformTransactionManager.class));
                case "source" -> manager.setDataSource(mock(DataSource.class));
                case "rollback" -> manager.setRollbackOnCommitFailure(false);
                case "timeout" -> write.setTimeout(4);
                case "propagation" -> write.setPropagationBehavior(org.springframework.transaction.TransactionDefinition.PROPAGATION_REQUIRED);
                case "isolation" -> read.setIsolationLevel(org.springframework.transaction.TransactionDefinition.ISOLATION_SERIALIZABLE);
                case "write-read-only" -> write.setReadOnly(true);
                case "read-write" -> read.setReadOnly(false);
                case "split-manager" -> { var second = new org.springframework.jdbc.datasource.DataSourceTransactionManager(source); second.setRollbackOnCommitFailure(true); read.setTransactionManager(second); }
                default -> throw new AssertionError(variant);
            }
            var cipher = mock(OutboundTaskPhoneCipher.class);
            var displays = mock(com.onecall.core.subject_number.outboundtaskdisplay.OutboundTaskBindingDisplay.class);
            var activation = mock(com.onecall.core.activation_consent.outboundtasklock.OutboundTaskActivationLock.class);
            var beans = new org.springframework.beans.factory.support.DefaultListableBeanFactory();
            beans.registerSingleton("cipher", cipher); beans.registerSingleton("displays", displays); beans.registerSingleton("activation", activation);
            var method = Arrays.stream(OutboundTaskPersistenceConfiguration.class.getDeclaredMethods()).filter(candidate -> candidate.getName().equals("customerOutboundCallTaskService")).findFirst().orElseThrow();
            method.setAccessible(true);
            assertThatThrownBy(() -> method.invoke(new OutboundTaskPersistenceConfiguration(), source, dsl, write, read,
                    new OutboundTaskPersistenceProperties("jdbc:postgresql:fixture", "fixture", "secret"), displays, activation, cipher, new OutboundTaskDisplaySettings("400***12"),
                    beans.getBeanProvider(OutboundTaskPhoneCipher.class), beans.getBeanProvider(com.onecall.core.subject_number.outboundtaskdisplay.OutboundTaskBindingDisplay.class),
                    beans.getBeanProvider(com.onecall.core.activation_consent.outboundtasklock.OutboundTaskActivationLock.class)))
                    .as(variant).hasCauseInstanceOf(IllegalStateException.class).rootCause().hasMessage("Outbound task transaction configuration unavailable");
            verifyNoInteractions(source, dsl);
        }
        var repository = new JooqOutboundCallTaskRepository(mock(DataSource.class), mock(org.jooq.DSLContext.class), "fixture");
        assertThatThrownBy(() -> repository.begin(false)).hasMessage("SERVICE_UNAVAILABLE");
    }
    @Test void neverCreatesOwnerEscalationOrAdditionalRuntimeRole() throws Exception {
        try (var paths = Files.walk(Path.of("src/main/java/com/onecall/core/ivr/internal/customeroutboundtask"))) {
            for (var path : paths.filter(candidate -> candidate.toString().endsWith(".java")).toList())
                assertThat(Files.readString(path)).doesNotContain("CREATE ROLE", "GRANT ", "REVOKE ", "SET LOCAL ROLE ivr_owner", "pa50_disposable_task");
        }
        assertThat(Files.readString(Path.of("ops/postgresql/pa25-runtime-identities.sql"))).doesNotContain("pa50_disposable_task");
    }
    @Test void keepsDefaultApplicationNonWebAndWithoutOutboundTaskPool() {
        new ApplicationContextRunner().withUserConfiguration(OutboundTaskPersistenceConfiguration.class)
                .run(context -> assertThat(context).doesNotHaveBean("outboundTaskDataSource"));
    }
    @Test void keepsWebOnlyRoutesLazyAndUnavailableWithoutPersistence() throws Exception {
        new ApplicationContextRunner().withPropertyValues("spring.profiles.active=web", "onecall.outbound-task.enabled=true")
                .withUserConfiguration(OutboundTaskPersistenceConfiguration.class).run(context -> assertThat(context).doesNotHaveBean("outboundTaskDataSource"));
        assertThat(Files.readString(Path.of("src/main/java/com/onecall/core/customer_iam/internal/web/CustomerWebConfiguration.java")))
                .contains("@org.springframework.context.annotation.Lazy", "customerOutboundCallTaskApplicationService");
    }
    @Test void requiresExplicitOptInAndExternalQualifiedRuntimeCredentials() throws Exception {
        for (var properties : List.of(new OutboundTaskPersistenceProperties(null, null, null), new OutboundTaskPersistenceProperties("jdbc:postgresql:x", "", "x"), new OutboundTaskPersistenceProperties("jdbc:postgresql:x", "fixture", "")))
            assertThatThrownBy(properties::validate).hasMessage("Outbound task runtime credentials required").hasNoCause();
        var valid = new OutboundTaskPersistenceProperties("jdbc:postgresql:fixture", "fixture", "SECRET"); valid.validate();
        assertThat(valid.toString()).doesNotContain("SECRET", "jdbc:");
        // All proper subsets fail; exactly the three SET-reachable roles succeeds.
        for (int mask = 0; mask < 8; mask++) assertRuntimeIdentity("set-mask-" + mask);
        for (String scenario : List.of("session-mismatch", "current-role-mismatch", "missing-login",
                "login-inherit", "login-no-login", "direct-extra-set", "transitive-extra-set",
                "direct-admin", "transitive-admin-set-false", "login-owner", "member-owner-set-false",
                "operations-login", "operations-member-set-false", "direct-object-acl"))
            assertRuntimeIdentity(scenario);
        for (String attribute : List.of("rolsuper", "rolcreatedb", "rolcreaterole", "rolreplication", "rolbypassrls")) {
            assertRuntimeIdentity("elevated-login-" + attribute);
            assertRuntimeIdentity("elevated-member-" + attribute);
        }
    }
    @Test void bindsTemplatesAndOwnerSeamsToSameQualifiedDataSource() throws Exception {
        String configuration = source("OutboundTaskPersistenceConfiguration");
        assertThat(configuration).contains("setMaximumPoolSize(2)", "setMinimumIdle(0)", "setConnectionTimeout(2000)", "setRollbackOnCommitFailure(true)", "PROPAGATION_REQUIRES_NEW", "ISOLATION_READ_COMMITTED", "setTimeout(5)", "new TransactionAwareDataSourceProxy(source)", "manager.getDataSource() != source", "repository.validateStartup()", "withExecuteLogging(false)", "StatementType.PREPARED_STATEMENT");
        for (String path : List.of("subject_number/internal/outboundtaskdisplay/OutboundTaskBindingDisplayConfiguration", "activation_consent/internal/outboundtasklock/OutboundTaskActivationLockConfiguration"))
            assertThat(Files.readString(Path.of("src/main/java/com/onecall/core/" + path + ".java"))).contains("@Qualifier(\"outboundTaskDataSource\")", "@Qualifier(\"outboundTaskDsl\")", "@Qualifier(\"outboundTaskTransactionManager\")", "manager.getDataSource() != source");
    }
    @Test void failsClosedForMissingDuplicateOrThrowingPhoneCipher() throws Exception {
        var caller = new com.onecall.core.ivr.customeroutboundtask.CustomerOutboundCallTaskService.Caller(UUID.randomUUID(), "WEB", "PERSONAL", null);
        var command = new com.onecall.core.ivr.customeroutboundtask.CustomerOutboundCallTaskService.CreateCommand(UUID.randomUUID(), "123456", null, null, "key");
        var repository = mock(OutboundCallTaskRepository.class);
        var service = new DefaultCustomerOutboundCallTaskService(null, null, repository,
                mock(com.onecall.core.subject_number.outboundtaskdisplay.OutboundTaskBindingDisplay.class), mock(com.onecall.core.activation_consent.outboundtasklock.OutboundTaskActivationLock.class), null, new OutboundTaskDisplaySettings("400***12"));
        assertThatThrownBy(() -> service.create(command, caller)).hasMessage("SERVICE_UNAVAILABLE"); verifyNoInteractions(repository);
        assertThat(source("OutboundTaskPersistenceConfiguration")).contains("ciphers.stream().count() != 1", "ciphers.getObject() != cipher");
    }
    @Test void rejectsUntrustedMissingRawOrMalformedAccessDisplay() {
        for (String display : Arrays.asList(null, "", "12345678901", "123456*01", "CALL*ME", "400***12\n", "400***12\0", "*".repeat(65), "４００***12"))
            assertThatThrownBy(() -> new OutboundTaskDisplaySettings(display).validated()).hasMessage("SERVICE_UNAVAILABLE");
        for (String display : List.of("400***12", "+1 (234) ***-01", "*")) assertThat(new OutboundTaskDisplaySettings(display).validated()).isEqualTo(display);
    }
    private static void assertRuntimeIdentity(String scenario) throws Exception {
        String username = scenario.equals("operations-login") ? "operations_iam_role" : "fixture";
        var catalog = DSL.using(SQLDialect.POSTGRES);
        Field<?>[] roleFields = {DSL.field("oid", Long.class), DSL.field("rolname", String.class),
                DSL.field("rolcanlogin", Boolean.class), DSL.field("rolsuper", Boolean.class),
                DSL.field("rolcreatedb", Boolean.class), DSL.field("rolcreaterole", Boolean.class),
                DSL.field("rolreplication", Boolean.class), DSL.field("rolbypassrls", Boolean.class),
                DSL.field("rolinherit", Boolean.class), DSL.field("reachable", Boolean.class)};
        var roles = new ArrayList<Object[]>();
        roles.add(new Object[] {1L, username, true, false, false, false, false, false, false, true});
        var memberships = new ArrayList<Object[]>();
        int mask = scenario.startsWith("set-mask-") ? Integer.parseInt(scenario.substring(9)) : 7;
        var required = List.of("ivr_role", "subject_number_role", "activation_consent_role");
        for (int i = 0; i < 3; i++) {
            roles.add(new Object[] {2L + i, required.get(i), false, false, false, false, false, false, false, (mask & (1 << i)) != 0});
            if ((mask & (1 << i)) != 0) memberships.add(new Object[] {2L + i, 1L, false});
        }
        boolean extraSet = scenario.endsWith("extra-set");
        boolean extraMember = extraSet || scenario.equals("transitive-admin-set-false")
                || scenario.equals("member-owner-set-false") || scenario.equals("operations-member-set-false");
        if (extraMember) {
            roles.add(new Object[] {5L, scenario.equals("operations-member-set-false") ? "operations_iam_role" : "extra_role",
                    false, false, false, false, false, false, false, extraSet});
            memberships.add(new Object[] {5L, scenario.startsWith("transitive-") ? 2L : 1L,
                    scenario.equals("transitive-admin-set-false")});
        }
        if (scenario.equals("direct-admin")) memberships.getFirst()[2] = true;
        if (scenario.equals("login-inherit")) roles.getFirst()[8] = true;
        if (scenario.equals("login-no-login")) roles.getFirst()[2] = false;
        if (scenario.startsWith("elevated-")) {
            String attribute = scenario.substring(scenario.lastIndexOf('-') + 1);
            int index = List.of("rolsuper", "rolcreatedb", "rolcreaterole", "rolreplication", "rolbypassrls").indexOf(attribute) + 3;
            roles.get(scenario.startsWith("elevated-login-") ? 0 : 1)[index] = true;
        }
        if (scenario.equals("missing-login")) roles.removeFirst();
        int expectedQueries = 5;
        if (scenario.endsWith("mismatch")) expectedQueries = 1;
        else if (mask != 7 || extraSet || List.of("missing-login", "login-inherit", "login-no-login").contains(scenario)) expectedQueries = 2;
        else if (scenario.contains("admin") || scenario.startsWith("operations-") || scenario.startsWith("elevated-")) expectedQueries = 3;
        else if (scenario.contains("owner")) expectedQueries = 4;
        var queries = new ArrayList<String>();
        var connection = new MockConnection(query -> {
            queries.add(query.sql());
            Field<?>[] fields;
            List<Object[]> rows;
            switch (queries.size()) {
                case 1 -> {
                    assertThat(query.sql()).isEqualTo("SELECT session_user AS login,current_user AS role");
                    fields = new Field<?>[] {DSL.field("login", String.class), DSL.field("role", String.class)};
                    rows = Collections.singletonList(new Object[] {scenario.equals("session-mismatch") ? "other" : username,
                            scenario.equals("current-role-mismatch") ? "ivr_role" : username});
                }
                case 2 -> {
                    assertThat(query.sql()).contains("pg_catalog.pg_roles", "pg_has_role(session_user,oid,'SET') AS reachable");
                    fields = roleFields; rows = roles;
                }
                case 3 -> {
                    assertThat(query.sql()).isEqualTo("SELECT roleid,member,admin_option FROM pg_catalog.pg_auth_members");
                    fields = new Field<?>[] {DSL.field("roleid", Long.class), DSL.field("member", Long.class), DSL.field("admin_option", Boolean.class)};
                    rows = memberships;
                }
                case 4 -> {
                    assertThat(query.sql()).contains("nspowner", "relowner", "proowner");
                    fields = new Field<?>[] {DSL.field("owner", Long.class)};
                    rows = Collections.singletonList(new Object[] {scenario.equals("login-owner") ? 1L : scenario.equals("member-owner-set-false") ? 5L : 99L});
                }
                case 5 -> {
                    assertThat(query.sql()).contains("aclexplode(object.nspacl)", "aclexplode(object.relacl)",
                            "aclexplode(object.proacl)", "aclexplode(object.attacl)");
                    assertThat(query.bindings()).containsExactly(1L, 1L, 1L, 1L);
                    fields = new Field<?>[] {DSL.field("direct", Boolean.class)};
                    rows = Collections.singletonList(new Object[] {scenario.equals("direct-object-acl")});
                }
                default -> throw new AssertionError("Unexpected startup SQL: " + query.sql());
            }
            if (queries.size() < 5) assertThat(query.bindings()).isEmpty();
            var result = catalog.newResult(fields);
            for (var row : rows) {
                var record = catalog.newRecord(fields);
                record.fromArray(row); result.add(record);
            }
            return new MockResult[] {new MockResult(result.size(), result)};
        });
        var source = mock(DataSource.class);
        when(source.getConnection()).thenReturn(connection);
        var repository = new JooqOutboundCallTaskRepository(source, DSL.using(connection, SQLDialect.POSTGRES), username);
        if (scenario.equals("set-mask-7")) assertThatCode(repository::validateStartup).as(scenario).doesNotThrowAnyException();
        else assertThatThrownBy(repository::validateStartup).as(scenario).isExactlyInstanceOf(IllegalStateException.class)
                .hasMessage("Outbound task runtime identity unavailable").hasNoCause();
        assertThat(queries).as("catalog validation stage for %s", scenario).hasSize(expectedQueries);
        verify(source).getConnection();
        assertThat(connection.isClosed()).as("startup connection closed for %s", scenario).isTrue();
    }
    private static String source(String name) throws Exception { return Files.readString(Path.of("src/main/java/com/onecall/core/ivr/internal/customeroutboundtask/" + name + ".java")); }
}
