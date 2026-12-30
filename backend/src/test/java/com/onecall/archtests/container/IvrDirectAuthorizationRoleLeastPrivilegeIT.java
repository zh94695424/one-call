package com.onecall.archtests.container;

import com.onecall.core.ivr.internal.directauthorization.JooqIvrDirectAuthorizationRepository;
import com.onecall.core.ivr.internal.inboundresolve.*;
import com.onecall.core.subject_number.ivrinbound.IvrSubjectIdentity;
import com.onecall.core.entitlement_metering.ivrreservation.IvrCallUsageReservation;
import java.sql.*;
import java.util.*;
import org.junit.jupiter.api.Test;
import static org.assertj.core.api.Assertions.*;
import static com.onecall.archtests.container.CustomerBusinessNumbersFixture.execute;
import static com.onecall.archtests.container.CustomerBusinessNumbersFixture.one;

class IvrDirectAuthorizationRoleLeastPrivilegeIT {
    private JooqIvrInboundResolveRepository inbound(IvrDirectAuthorizationFixture fixture) {
        return new JooqIvrInboundResolveRepository(fixture.activation.source(), fixture.activation.dsl(), fixture.inbound.login);
    }
    @Test void exactFourRoleLoginPassesStartupAndTransactionValidation() throws Exception {
        try (var fixture = new IvrDirectAuthorizationFixture()) {
            fixture.start(true); inbound(fixture).validateStartup(); var request = fixture.initial("four-role");
            var beans = fixture.inbound.context;
            com.onecall.core.ivr.internal.directauthorization.IvrDirectAuthorizationService configured = org.springframework.test.util.ReflectionTestUtils.invokeMethod(
                    new com.onecall.core.ivr.internal.directauthorization.IvrDirectAuthorizationConfiguration(), "ivrDirectAuthorizationService",
                    fixture.activation.source(), fixture.activation.dsl(), beans.getBean(IvrInboundPersistenceProperties.class), fixture.activation.write(),
                    beans.getBean("ivrInboundReadTransaction", org.springframework.transaction.support.TransactionTemplate.class),
                    new JooqIvrDirectAuthorizationRepository(fixture.activation.source(), fixture.activation.dsl()),
                    beans.getBean(com.onecall.core.ivr.internal.activationconfirm.IvrActivationConfirmRepository.class), beans.getBean(IvrSubjectIdentity.class),
                    beans.getBean(IvrCallUsageReservation.class), beans.getBeanProvider(IvrInboundProviders.NumberIndex.class),
                    beans.getBeanProvider(IvrInboundProviders.ApprovedInputs.class), beans.getBeanProvider(IvrInboundProviders.DecisionCipher.class));
            assertThat(configured).isNotNull(); assertThat(configured.authorizeIvrDirectOutbound(request).action()).isNull();
            assertThat(fixture.sql("SELECT count(*) FROM pg_auth_members m JOIN pg_roles r ON r.oid=m.member WHERE r.rolname='" + fixture.inbound.login + "'")).isEqualTo("4");
        }
    }
    @Test void missingExtraInheritedAndAdminRolesFailClosed() throws Exception {
        try (var fixture = new IvrDirectAuthorizationFixture()) {
            fixture.start(true);
            fixture.execute("GRANT catalog_order_role TO " + fixture.inbound.login + " WITH ADMIN FALSE, INHERIT FALSE, SET TRUE");
            assertThatThrownBy(() -> inbound(fixture).validateStartup()).isInstanceOf(IvrInboundResolveException.class);
            fixture.execute("REVOKE catalog_order_role FROM " + fixture.inbound.login);
            fixture.execute("REVOKE activation_consent_role FROM " + fixture.inbound.login);
            assertThatThrownBy(() -> inbound(fixture).validateStartup()).isInstanceOf(IvrInboundResolveException.class);
            fixture.execute("GRANT activation_consent_role TO " + fixture.inbound.login + " WITH ADMIN FALSE, INHERIT FALSE, SET TRUE");
            fixture.execute("GRANT ivr_role TO " + fixture.inbound.login + " WITH ADMIN TRUE");
            assertThatThrownBy(() -> inbound(fixture).validateStartup()).isInstanceOf(IvrInboundResolveException.class);
            fixture.execute("GRANT ivr_role TO " + fixture.inbound.login + " WITH ADMIN FALSE, INHERIT TRUE, SET TRUE");
            assertThatThrownBy(() -> inbound(fixture).validateStartup()).isInstanceOf(IvrInboundResolveException.class);
            fixture.execute("GRANT ivr_role TO " + fixture.inbound.login + " WITH ADMIN FALSE, INHERIT FALSE, SET TRUE");
            for (String attribute : List.of("SUPERUSER", "CREATEDB", "CREATEROLE", "REPLICATION", "BYPASSRLS", "INHERIT")) {
                fixture.execute("ALTER ROLE " + fixture.inbound.login + " " + attribute);
                assertThatThrownBy(() -> inbound(fixture).validateStartup()).as(attribute).isInstanceOf(IvrInboundResolveException.class);
                fixture.execute("ALTER ROLE " + fixture.inbound.login + " NO" + attribute);
                inbound(fixture).validateStartup();
            }
        }
    }
    @Test void directLoginGrantsSettingsAndPrivilegeDriftFailClosed() throws Exception {
        try (var fixture = new IvrDirectAuthorizationFixture()) {
            fixture.start(true); fixture.execute("GRANT SELECT ON ivr.call_record TO " + fixture.inbound.login);
            assertThatThrownBy(() -> inbound(fixture).validateStartup()).isInstanceOf(IvrInboundResolveException.class);
            fixture.execute("REVOKE SELECT ON ivr.call_record FROM " + fixture.inbound.login);
            fixture.execute("ALTER ROLE " + fixture.inbound.login + " SET search_path=public");
            assertThatThrownBy(() -> inbound(fixture).validateStartup()).isInstanceOf(IvrInboundResolveException.class);
            fixture.execute("ALTER ROLE " + fixture.inbound.login + " RESET search_path");
            for (var drift : List.of(
                    List.of("GRANT SELECT(id) ON ivr.call_record TO ", "REVOKE SELECT(id) ON ivr.call_record FROM "),
                    List.of("GRANT USAGE ON SCHEMA ivr TO ", "REVOKE USAGE ON SCHEMA ivr FROM "))) {
                fixture.execute(drift.getFirst() + fixture.inbound.login);
                assertThatThrownBy(() -> inbound(fixture).validateStartup()).as(drift.getFirst()).isInstanceOf(IvrInboundResolveException.class);
                fixture.execute(drift.getLast() + fixture.inbound.login); inbound(fixture).validateStartup();
            }
            fixture.execute("ALTER DEFAULT PRIVILEGES FOR ROLE " + fixture.inbound.login + " GRANT SELECT ON TABLES TO ivr_role");
            assertThatThrownBy(() -> inbound(fixture).validateStartup()).isInstanceOf(IvrInboundResolveException.class);
            fixture.execute("ALTER DEFAULT PRIVILEGES FOR ROLE " + fixture.inbound.login + " REVOKE SELECT ON TABLES FROM ivr_role");
            inbound(fixture).validateStartup();
            try (var connection = fixture.activation.source().getConnection()) {
                execute(connection, "SET ROLE ivr_role");
                assertThatThrownBy(() -> JooqIvrInboundResolveRepository.validateIdentity(org.jooq.impl.DSL.using(connection, org.jooq.SQLDialect.POSTGRES), fixture.inbound.login))
                        .isInstanceOf(IvrInboundResolveException.class);
                execute(connection, "RESET ROLE");
                JooqIvrInboundResolveRepository.validateIdentity(org.jooq.impl.DSL.using(connection, org.jooq.SQLDialect.POSTGRES), fixture.inbound.login);
            }
        }
    }
    @Test void subjectDiscoveryUsesSameConnectionMandatoryWitness() throws Exception {
        try (var fixture = new IvrDirectAuthorizationFixture()) {
            fixture.start(true); var subject = fixture.inbound.context.getBean(IvrSubjectIdentity.class);
            assertThatThrownBy(() -> subject.discover(fixture.inbound.hmac(fixture.inbound.caller), new IvrSubjectIdentity.Witness(fixture.inbound.login, 1, 1))).isInstanceOf(RuntimeException.class);
            fixture.activation.write().execute(status -> {
                var repository = inbound(fixture); var witness = repository.begin(false);
                try {
                    var identity = subject.discover(fixture.inbound.hmac(fixture.inbound.caller), new IvrSubjectIdentity.Witness(witness.login(), witness.pid(), witness.transactionId()));
                    assertThat(identity.subjectId()).isEqualTo(fixture.inbound.subject);
                    assertThat(subject.discover("0".repeat(64), new IvrSubjectIdentity.Witness(witness.login(), witness.pid(), witness.transactionId())).status()).isEqualTo(IvrSubjectIdentity.Status.ABSENT);
                    var row = fixture.activation.dsl().fetchSingle("SELECT current_user AS role,pg_backend_pid() AS pid,txid_current() AS txid");
                    assertThat(row.get("role", String.class)).isEqualTo("ivr_role");
                    assertThat(row.get("pid", Integer.class)).isEqualTo(witness.pid()); assertThat(row.get("txid", Long.class)).isEqualTo(witness.transactionId());
                    return null;
                } finally { repository.restore(witness); }
            });
            assertThat(fixture.sql("SELECT count(*) FROM subject_number.business_subject")).isEqualTo("1");
            assertThat(fixture.sql("SELECT count(*) FROM subject_number.caller_number_binding")).isEqualTo("1");
        }
    }
    @Test void reservationOwnerUsesSameConnectionMandatoryWitness() throws Exception {
        try (var fixture = new IvrDirectAuthorizationFixture()) {
            fixture.start(true); var request = fixture.initial("owner-witness"); var observations = new ArrayList<String>();
            var service = fixture.customized(owner -> new IvrCallUsageReservation() {
                private void observe(Witness witness) {
                    var row = fixture.activation.dsl().fetchSingle("SELECT current_user AS role,pg_backend_pid() AS pid,txid_current() AS txid");
                    assertThat(row.get("pid", Integer.class)).isEqualTo(witness.pid()); assertThat(row.get("txid", Long.class)).isEqualTo(witness.transactionId());
                    observations.add(row.get("role", String.class));
                }
                public Preview preview(UUID subject, ApprovedInput input, Witness witness) { observe(witness); return owner.preview(subject, input, witness); }
                public Reservation reserve(String call, UUID subject, ApprovedInput input, Preview preview, Witness witness) { observe(witness); var result = owner.reserve(call, subject, input, preview, witness); observe(witness); return result; }
            }, fixture.inbound.providers.decisions(), fixture.activation.write());
            assertThat(service.authorizeIvrDirectOutbound(request).action()).isNull(); assertThat(observations).containsOnly("ivr_role").hasSize(3);
        }
    }
    @Test void wrongManagerConnectionReadOnlyAndIsolationAreRejected() throws Exception {
        try (var fixture = new IvrDirectAuthorizationFixture()) {
            fixture.start(true); var repository = new JooqIvrDirectAuthorizationRepository(fixture.activation.source(), fixture.activation.dsl());
            var fake = new IvrInboundResolveRepository.Witness(fixture.inbound.login, 1, 1);
            assertThatThrownBy(() -> repository.decision("call", fake)).isInstanceOf(IvrInboundResolveException.class);
            assertThatThrownBy(() -> fixture.activation.write().execute(status -> repository.decision("call", fake))).isInstanceOf(IvrInboundResolveException.class);
            var readOnly = new org.springframework.transaction.support.TransactionTemplate(fixture.activation.write().getTransactionManager());
            readOnly.setReadOnly(true); readOnly.setIsolationLevel(Connection.TRANSACTION_READ_COMMITTED);
            assertThatThrownBy(() -> readOnly.execute(status -> inbound(fixture).begin(false))).isInstanceOf(IvrInboundResolveException.class);
            for (int isolation : List.of(Connection.TRANSACTION_REPEATABLE_READ, Connection.TRANSACTION_SERIALIZABLE)) {
                var isolated = new org.springframework.transaction.support.TransactionTemplate(fixture.activation.write().getTransactionManager());
                isolated.setIsolationLevel(isolation);
                assertThatThrownBy(() -> isolated.execute(status -> inbound(fixture).begin(false))).isInstanceOf(IvrInboundResolveException.class);
            }
            var foreign = new org.springframework.jdbc.datasource.DriverManagerDataSource(fixture.inbound.database.url, fixture.inbound.login, fixture.inbound.password);
            var wrong = new org.springframework.transaction.support.TransactionTemplate(new org.springframework.jdbc.datasource.DataSourceTransactionManager(foreign));
            assertThatThrownBy(() -> wrong.execute(status -> repository.decision("call", fake))).isInstanceOf(IvrInboundResolveException.class);
        }
    }
    @Test void foreignWritesAndForeignRowLocksRemainDenied() throws Exception {
        try (var fixture = new IvrDirectAuthorizationFixture()) {
            fixture.start(true);
            try (var connection = DriverManager.getConnection(fixture.inbound.database.url, fixture.inbound.login, fixture.inbound.password)) {
                for (String sql : List.of("UPDATE subject_number.business_subject SET revision=revision+1", "SELECT id FROM customer_iam.customer_account FOR UPDATE",
                        "SELECT id FROM organization_access.organization FOR UPDATE", "UPDATE activation_consent.service_activation SET revision=revision+1", "UPDATE entitlement_metering.entitlement_balance SET revision=revision+1")) {
                    connection.setAutoCommit(false); execute(connection, "SET LOCAL ROLE ivr_role");
                    assertThatThrownBy(() -> execute(connection, sql)).isInstanceOfSatisfying(SQLException.class, failure -> assertThat(failure.getSQLState()).isEqualTo("42501"));
                    connection.rollback();
                }
                for (String table : List.of("subject_number.business_subject", "customer_iam.customer_account", "organization_access.organization", "activation_consent.service_activation", "entitlement_metering.entitlement_balance")) {
                    for (String lock : List.of("UPDATE", "SHARE")) {
                        connection.setAutoCommit(false); execute(connection, "SET LOCAL ROLE ivr_role");
                        assertThatThrownBy(() -> execute(connection, "SELECT id FROM " + table + " FOR " + lock))
                                .as(table + "/" + lock).isInstanceOfSatisfying(SQLException.class, failure -> assertThat(failure.getSQLState()).isEqualTo("42501"));
                        connection.rollback();
                    }
                }
            }
        }
    }
    @Test void callerRiskAndCurrentConsentReadsUseOnlyGrantedColumns() throws Exception {
        try (var fixture = new IvrDirectAuthorizationFixture()) {
            fixture.start(false); var request = fixture.initial("read-grants");
            assertThat(fixture.service().authorizeIvrDirectOutbound(request).action()).isNull();
            assertThat(fixture.sql("SELECT count(*) FROM subject_number.subject_risk_state")).isEqualTo("0");
            assertThat(fixture.sql("SELECT count(*) FROM activation_consent.consent_record")).isEqualTo("1");
            fixture.activation.risk("CONFLICT", true);
            fixture.activation.write().execute(status -> {
                var repository = inbound(fixture); var witness = repository.begin(false);
                try {
                    assertThat(fixture.inbound.context.getBean(com.onecall.core.ivr.internal.activationconfirm.IvrActivationConfirmRepository.class)
                            .hasOpenCurrentBindingRisk(fixture.inbound.binding, witness)).isTrue();
                    assertThat(repository.consent(fixture.inbound.subject, fixture.inbound.approved)).isTrue();
                    return null;
                } finally { repository.restore(witness); }
            });
            try (var connection = DriverManager.getConnection(fixture.inbound.database.url, fixture.inbound.login, fixture.inbound.password)) {
                connection.setAutoCommit(false); execute(connection, "SET LOCAL ROLE ivr_role");
                assertThatThrownBy(() -> execute(connection, "SELECT * FROM subject_number.subject_risk_state")).isInstanceOfSatisfying(SQLException.class, failure -> assertThat(failure.getSQLState()).isEqualTo("42501")); connection.rollback();
            }
        }
    }
    @Test void savepointAndWholeRollbackRestoreRoleAndPhysicalConnection() throws Exception {
        try (var fixture = new IvrDirectAuthorizationFixture()) {
            fixture.start(true); var request = fixture.initial("restore-role"); fixture.service().authorizeIvrDirectOutbound(request);
            try (var connection = fixture.activation.source().getConnection()) {
                assertThat(one(connection, "SELECT current_user=session_user")).isEqualTo("t");
                assertThat(connection.getAutoCommit()).isTrue();
            }
            inbound(fixture).validateStartup();
        }
        for (boolean technical : List.of(false, true)) try (var fixture = new IvrDirectAuthorizationFixture()) {
            fixture.start(true); var request = fixture.initial("restore-category"); var pids = new ArrayList<Integer>();
            var service = fixture.customized(owner -> new IvrCallUsageReservation() {
                private void observe(Witness witness) {
                    var row = fixture.activation.dsl().fetchSingle("SELECT current_user AS role,session_user AS login,pg_backend_pid() AS pid,txid_current() AS txid");
                    assertThat(row.get("role", String.class)).isEqualTo("ivr_role"); assertThat(row.get("login", String.class)).isEqualTo(witness.login());
                    assertThat(row.get("txid", Long.class)).isEqualTo(witness.transactionId()); assertThat(row.get("pid", Integer.class)).isEqualTo(witness.pid()); pids.add(witness.pid());
                }
                public Preview preview(UUID subject, ApprovedInput input, Witness witness) { observe(witness); return owner.preview(subject, input, witness); }
                public Reservation reserve(String call, UUID subject, ApprovedInput input, Preview preview, Witness witness) {
                    observe(witness); owner.reserve(call, subject, input, preview, witness); observe(witness);
                    if (technical) throw new IllegalStateException("private-role-fault");
                    return new Reservation(Denial.DATA_INTEGRITY, null, null, 0, null, null, null);
                }
            }, fixture.inbound.providers.decisions(), fixture.activation.write());
            String before = fixture.activation.snapshot();
            if (technical) { assertThatThrownBy(() -> service.authorizeIvrDirectOutbound(request)).isInstanceOf(IvrInboundResolveException.class); assertThat(fixture.activation.snapshot()).isEqualTo(before); }
            else assertThat(service.authorizeIvrDirectOutbound(request).reasonCode()).isEqualTo("DATA_INTEGRITY");
            assertThat(pids).hasSize(3).containsOnly(pids.getFirst());
            assertThat(fixture.sql("SELECT count(*) FROM entitlement_metering.usage_reservation")).isEqualTo("0");
            try (var connection = fixture.activation.source().getConnection()) {
                assertThat(one(connection, "SELECT current_user=session_user")).isEqualTo("t"); assertThat(connection.getAutoCommit()).isTrue();
                assertThat(Integer.parseInt(one(connection, "SELECT pg_backend_pid()"))).isEqualTo(pids.getFirst());
            }
            inbound(fixture).validateStartup();
        }
    }
    @Test void allTwentyFourMigrationsAndRuntimeAclInventoryRemainUnchanged() throws Exception {
        try (var fixture = new IvrDirectAuthorizationFixture()) {
            fixture.start(true);
            String catalog = catalog(fixture); var request = fixture.initial("catalog-inventory");
            var first = fixture.service().authorizeIvrDirectOutbound(request);
            assertThat(fixture.service().authorizeIvrDirectOutbound(fixture.change(request, "catalog-replay", "12345645"))).isEqualTo(first);
            assertThat(catalog(fixture)).isEqualTo(catalog);
            assertThat(fixture.sql("SHOW server_version_num")).startsWith("16");
            assertThat(fixture.sql("SELECT count(*) FROM public.flyway_schema_history WHERE success AND type='SQL'")).isEqualTo("24");
            assertThat(fixture.sql("SELECT count(*) FROM pg_index i JOIN pg_class c ON c.oid=i.indexrelid WHERE i.indisunique AND c.relname IN ('uq_ivr_decision_call_purpose','uq_ivr_decision_source','uq_usage_reservation_call')")).isEqualTo("3");
            assertThat(fixture.sql("SELECT count(*) FROM platform.idempotency_record")).isEqualTo("0");
        }
    }
    private String catalog(IvrDirectAuthorizationFixture fixture) throws Exception {
        return fixture.sql("SELECT jsonb_build_object("
                + "'roles',(SELECT jsonb_agg(to_jsonb(row) ORDER BY oid) FROM pg_roles row),"
                + "'memberships',(SELECT jsonb_agg(to_jsonb(row) ORDER BY roleid,member,grantor) FROM pg_auth_members row),"
                + "'schemas',(SELECT jsonb_agg(jsonb_build_array(oid,nspowner,nspacl) ORDER BY oid) FROM pg_namespace),"
                + "'relations',(SELECT jsonb_agg(jsonb_build_array(oid,relowner,relacl) ORDER BY oid) FROM pg_class),"
                + "'columns',(SELECT jsonb_agg(jsonb_build_array(attrelid,attnum,attacl) ORDER BY attrelid,attnum) FROM pg_attribute WHERE attacl IS NOT NULL),"
                + "'routines',(SELECT jsonb_agg(jsonb_build_array(oid,proowner,proacl,proconfig,prosecdef) ORDER BY oid) FROM pg_proc),"
                + "'constraints',(SELECT jsonb_agg(jsonb_build_array(oid,conrelid,conname,pg_get_constraintdef(oid)) ORDER BY oid) FROM pg_constraint),"
                + "'indexes',(SELECT jsonb_agg(jsonb_build_array(indexrelid,pg_get_indexdef(indexrelid)) ORDER BY indexrelid) FROM pg_index),"
                + "'defaults',(SELECT jsonb_agg(to_jsonb(row) ORDER BY oid) FROM pg_default_acl row),"
                + "'settings',(SELECT jsonb_agg(to_jsonb(row) ORDER BY setdatabase,setrole) FROM pg_db_role_setting row),"
                + "'history',(SELECT jsonb_agg(to_jsonb(row) ORDER BY installed_rank) FROM flyway_schema_history row))::text");
    }
}
