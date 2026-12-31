package com.onecall.archtests.container;

import com.onecall.core.ivr.internal.callevent.*;
import com.onecall.core.ivr.internal.inboundresolve.*;
import java.util.*;
import org.junit.jupiter.api.Test;
import static org.assertj.core.api.Assertions.*;

class IvrCallEventRoleLeastPrivilegeIT {
    @Test void exactExistingFourRoleLoginPasses() throws Exception {
        try (var fixture = new IvrCallEventFixture()) {
            fixture.start();
            new JooqIvrInboundResolveRepository(fixture.direct.activation.source(), fixture.direct.activation.dsl(), fixture.direct.inbound.login).validateStartup();
            assertThat(fixture.ingest("heartbeat", "CALL_HEARTBEAT", null, 0, Map.of()).processingStatus()).isEqualTo("IGNORED");
            assertThat(fixture.sql("SELECT count(*) FROM pg_auth_members member JOIN pg_roles role ON member.member=role.oid WHERE role.rolname='" + fixture.direct.inbound.login + "'")).isEqualTo("4");
        }
    }
    @Test void missingExtraInheritedAdminRolesFailClosed() throws Exception {
        try (var fixture = new IvrCallEventFixture()) {
            fixture.start(); var source = fixture.direct.activation.source(); var dsl = fixture.direct.activation.dsl();
            String login = fixture.direct.inbound.login;
            for (String mutation : List.of("REVOKE activation_consent_role FROM " + login,
                    "GRANT catalog_order_role TO " + login + " WITH ADMIN FALSE, INHERIT FALSE, SET TRUE",
                    "GRANT activation_consent_role TO " + login + " WITH ADMIN TRUE, INHERIT FALSE, SET TRUE",
                    "ALTER ROLE " + login + " INHERIT")) {
                fixture.direct.execute(mutation);
                assertThatThrownBy(() -> new JooqIvrInboundResolveRepository(source, dsl, login).validateStartup()).isInstanceOf(IvrInboundResolveException.class);
                fixture.direct.execute("REVOKE catalog_order_role FROM " + login);
                fixture.direct.execute("REVOKE activation_consent_role FROM " + login);
                fixture.direct.execute("GRANT activation_consent_role TO " + login + " WITH ADMIN FALSE, INHERIT FALSE, SET TRUE");
                fixture.direct.execute("ALTER ROLE " + login + " NOINHERIT");
                new JooqIvrInboundResolveRepository(source, dsl, login).validateStartup();
            }
        }
    }
    @Test void wrongManagerIsolationReadOnlyOrWitnessFails() throws Exception {
        try (var fixture = new IvrCallEventFixture()) {
            fixture.start();
            assertThatThrownBy(() -> fixture.repository().event("missing", new IvrInboundResolveRepository.Witness("forged", 0, 0))).isInstanceOf(IvrInboundResolveException.class);
            for (boolean readOnly : List.of(false, true)) {
                var transaction = new org.springframework.transaction.support.TransactionTemplate(
                        new org.springframework.jdbc.datasource.DataSourceTransactionManager(fixture.direct.activation.source()));
                transaction.setPropagationBehavior(3); transaction.setIsolationLevel(readOnly ? 2 : 4);
                transaction.setReadOnly(readOnly); transaction.setTimeout(5);
                var service = fixture.service(fixture.repository(), fixture.owner(), fixture.cipher(), transaction);
                fixture.error(service, fixture.event("wrong-transaction", "CALL_HEARTBEAT", null, 0, Map.of()), IvrInboundResolveException.Code.SERVICE_UNAVAILABLE);
            }
            assertThat(fixture.sql("SELECT count(*) FROM ivr.call_event")).isEqualTo("0");
        }
    }
    @Test void ivrCannotWriteOrLockForeignOwnerRows() throws Exception {
        try (var fixture = new IvrCallEventFixture()) {
            fixture.start();
            assertThatThrownBy(() -> fixture.direct.activation.write().execute(status -> {
                var repository = new JooqIvrInboundResolveRepository(fixture.direct.activation.source(), fixture.direct.activation.dsl(), fixture.direct.inbound.login);
                var witness = repository.begin(false);
                try { return fixture.direct.activation.dsl().fetch("SELECT * FROM entitlement_metering.usage_reservation FOR UPDATE"); }
                finally { repository.restore(witness); }
            })).isInstanceOf(RuntimeException.class);
        }
    }
    @Test void settlementUsesSameConnectionMandatoryOwnerRole() throws Exception {
        try (var fixture = new IvrCallEventFixture()) {
            fixture.start(); assertThatThrownBy(() -> fixture.owner().observe(fixture.callId, fixture.direct.inbound.subject,
                    new com.onecall.core.entitlement_metering.ivrreservation.IvrCallUsageSettlement.Witness("forged", 0, 0))).isInstanceOf(RuntimeException.class);
            assertThat(fixture.ingest("terminal", "CALL_TERMINATED", null, 10, fixture.terminal(2, "CALLER_HANGUP_AFTER_BRIDGE")).processingStatus()).isEqualTo("APPLIED");
            assertThat(fixture.sql("SELECT status FROM entitlement_metering.usage_reservation")).isEqualTo("SETTLED");
        }
    }
    @Test void meteringNeverReadsIvrOrIdentityTables() throws Exception {
        try (var fixture = new IvrCallEventFixture()) {
            fixture.start();
            try (var connection = java.sql.DriverManager.getConnection(fixture.direct.inbound.database.url, fixture.direct.inbound.login, fixture.direct.inbound.password)) {
                connection.setAutoCommit(false);
                try (var statement = connection.createStatement()) { statement.execute("SET LOCAL ROLE entitlement_metering_role");
                    assertThatThrownBy(() -> statement.executeQuery("SELECT * FROM ivr.call_record")).isInstanceOf(java.sql.SQLException.class); }
                connection.rollback();
            }
        }
    }
    @Test void balanceReservationUsageOrderIsObservable() throws Exception {
        try (var fixture = new IvrCallEventFixture()) {
            fixture.start(); var statements = new ArrayList<String>();
            fixture.direct.activation.dsl().configuration().set(new org.jooq.impl.DefaultExecuteListener() {
                @Override public void renderEnd(org.jooq.ExecuteContext context) { statements.add(context.sql()); }
            });
            fixture.ingest("terminal", "CALL_TERMINATED", null, 10, fixture.terminal(2, "CALLER_HANGUP_AFTER_BRIDGE"));
            String joined = String.join("\n", statements); int balance = joined.indexOf("FOR UPDATE OF balance"), reservation = joined.indexOf("usage_reservation WHERE call_id=? FOR UPDATE");
            assertThat(balance).isNotNegative(); assertThat(reservation).isGreaterThan(balance); assertThat(joined.indexOf("INSERT INTO entitlement_metering.usage_fact")).isGreaterThan(reservation);
        }
    }
    @Test void savepointRollbackAndCheckoutRestoreRoles() throws Exception {
        try (var fixture = new IvrCallEventFixture()) {
            fixture.start();
            fixture.direct.activation.write().execute(status -> {
                var inbound = new JooqIvrInboundResolveRepository(fixture.direct.activation.source(), fixture.direct.activation.dsl(), fixture.direct.inbound.login);
                var witness = inbound.begin(false);
                try {
                    Object savepoint = status.createSavepoint();
                    fixture.direct.activation.dsl().execute("SET LOCAL ROLE entitlement_metering_role");
                    assertThatThrownBy(() -> fixture.direct.activation.dsl().fetch("SELECT * FROM ivr.call_record")).isInstanceOf(RuntimeException.class);
                    status.rollbackToSavepoint(savepoint); status.releaseSavepoint(savepoint);
                    assertThat(fixture.direct.activation.dsl().fetchSingle("SELECT current_user").get(0, String.class)).isEqualTo("ivr_role");
                    assertThat(fixture.repository().event("absent", witness)).isEmpty();
                    return null;
                } finally { inbound.restore(witness); }
            });
            fixture.ingest("heartbeat", "CALL_HEARTBEAT", null, 0, Map.of());
            try (var connection = fixture.direct.activation.source().getConnection(); var statement = connection.createStatement(); var row = statement.executeQuery("SELECT session_user=current_user")) {
                assertThat(row.next()).isTrue(); assertThat(row.getBoolean(1)).isTrue();
            }
        }
    }
    @Test void allTwentyFourMigrationsAndGrantsRemainExact() throws Exception {
        try (var fixture = new IvrCallEventFixture()) {
            fixture.start(); assertThat(fixture.sql("SELECT count(*) FROM public.flyway_schema_history WHERE success")).isEqualTo("24");
            assertThat(fixture.sql("SELECT has_column_privilege('ivr_role','ivr.call_event','processing_status','UPDATE')")).isEqualTo("t");
            assertThat(fixture.sql("SELECT has_table_privilege('ivr_role','entitlement_metering.usage_fact','INSERT')")).isEqualTo("f");
        }
    }
    @Test void receiptsAuditOutboxAndErrorsContainOnlySafeFields() throws Exception {
        try (var fixture = new IvrCallEventFixture()) {
            fixture.start(); var receipt = fixture.ingest("caller", "CALLER_LEG_ANSWERED", "caller", 0, Map.of());
            assertThat(receipt.toString()).isEqualTo("Receipt[redacted]");
            String payload = fixture.sql("SELECT payload_redacted::text FROM platform.outbox_event WHERE event_type='CALL_EVENT_APPLIED'");
            assertThat(payload).doesNotContain("ciphertext", "12345678", "fixture.");
            fixture.ingest("heartbeat", "CALL_HEARTBEAT", null, 1, Map.of());
            fixture.ingest("conflict", "CALLER_LEG_ANSWERED", "caller", 2, Map.of());
            fixture.ingest("terminal", "CALL_TERMINATED", null, 10, fixture.terminal(2, "CALLER_HANGUP_AFTER_BRIDGE"));
            for (String query : List.of("SELECT jsonb_agg(payload_redacted)::text FROM platform.outbox_event",
                    "SELECT jsonb_agg(to_jsonb(row))::text FROM audit.audit_fact row",
                    "SELECT jsonb_agg(payload_redacted)::text FROM ivr.call_event")) {
                assertThat(fixture.sql(query)).doesNotContain("v1.fixture.", "verified body", "callerNumber", "calleeNumber", "authorizationHeader", "private-provider");
            }
            assertThat(fixture.sql("SELECT count(*) FROM platform.outbox_event WHERE event_type='CALL_EVENT_APPLIED'")).isEqualTo("2");
            assertThat(fixture.sql("SELECT count(*) FROM platform.outbox_event WHERE event_type='USAGE_SETTLED'")).isEqualTo("1");
            assertThat(fixture.sql("SELECT count(*) FROM audit.audit_fact WHERE action_code='IVR_CALL_EVENT'")).isEqualTo("4");
            for (var code : List.of(IvrInboundResolveException.Code.CALL_UNKNOWN, IvrInboundResolveException.Code.EVENT_ID_CONFLICT,
                    IvrInboundResolveException.Code.IVR_ARGUMENT_INVALID, IvrInboundResolveException.Code.SERVICE_UNAVAILABLE)) {
                assertThat(new IvrInboundResolveException(code).getMessage()).doesNotContain("fixture", "ciphertext", "callerNumber");
            }
        }
    }
}
