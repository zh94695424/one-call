package com.onecall.core.entitlement_metering.internal.ivrreservation;

import com.onecall.core.entitlement_metering.ivrreservation.IvrCallUsageSettlement;
import java.time.*;
import java.util.*;
import org.jooq.*;
import org.jooq.impl.DSL;
import org.jooq.tools.jdbc.*;
import org.junit.jupiter.api.Test;
import org.springframework.jdbc.datasource.ConnectionHolder;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import static org.assertj.core.api.Assertions.*;

class IvrCallUsageSettlementTests {
    private static final class Fixture implements AutoCloseable {
        final UUID subject = UUID.randomUUID(), balance = UUID.randomUUID(), reservation = UUID.randomUUID();
        final Instant time = Instant.parse("2026-12-30T00:00:00Z");
        final javax.sql.DataSource source = org.mockito.Mockito.mock(javax.sql.DataSource.class);
        final List<String> statements = new ArrayList<>();
        final List<List<Object>> bindings = new ArrayList<>();
        String role = "ivr_role", status = "HELD";
        String authority;
        long settled, reserved = 30, consumed, granted = 100;
        int affected = 1;
        Map<String, Object> fact;
        boolean fail;
        final MockConnection connection;
        final DefaultIvrCallUsageSettlement owner;
        final IvrCallUsageSettlement.Witness witness = new IvrCallUsageSettlement.Witness("login", 42, 100);
        Fixture() throws Exception {
            connection = new MockConnection(context -> {
                String sql = context.sql(); statements.add(sql); bindings.add(Arrays.asList(context.bindings()));
                if (fail && sql.startsWith("UPDATE entitlement_metering")) throw new java.sql.SQLException("private failure", "23514");
                if (sql.startsWith("SET LOCAL ROLE ")) { role = sql.substring("SET LOCAL ROLE ".length()); return new MockResult[] {new MockResult(0)}; }
                if (sql.contains("session_user AS login")) return rows(Map.of("login", "login", "role", role, "pid", 42, "transaction_id", 100L));
                if (sql.startsWith("SELECT * FROM entitlement_metering.usage_reservation")) {
                    var row = new LinkedHashMap<String, Object>(); row.put("id", reservation); row.put("call_id", "call"); row.put("subject_id", subject);
                    row.put("balance_id", balance); row.put("authorized_units", 30L); row.put("status", status);
                    row.put("authorization_expires_at", time.atOffset(ZoneOffset.UTC)); row.put("settled_units", settled); row.put("authority_source", authority); row.put("revision", 1L);
                    return rows(row);
                }
                if (sql.contains("FOR UPDATE OF balance")) return rows(Map.of("id", balance, "subject_id", subject, "reserved_units", reserved,
                        "consumed_units", consumed, "granted_units", granted, "status", "AVAILABLE", "revision", 1L));
                if (sql.startsWith("SELECT source_event_domain")) return fact == null ? new MockResult[] {new MockResult(0, DSL.using(SQLDialect.POSTGRES).newResult(DSL.field("units", Long.class)))} : rows(fact);
                if (sql.startsWith("SELECT ")) return rows(Map.of("id", UUID.randomUUID()));
                return new MockResult[] {new MockResult(affected)};
            }) {
                @Override public boolean getAutoCommit() { return false; }
                @Override public int getTransactionIsolation() { return java.sql.Connection.TRANSACTION_READ_COMMITTED; }
            };
            connection.setAutoCommit(false); connection.setTransactionIsolation(java.sql.Connection.TRANSACTION_READ_COMMITTED);
            TransactionSynchronizationManager.bindResource(source, new ConnectionHolder(connection));
            TransactionSynchronizationManager.setActualTransactionActive(true);
            owner = new DefaultIvrCallUsageSettlement(source, DSL.using(connection, SQLDialect.POSTGRES));
        }
        private static MockResult[] rows(Map<String, Object> values) {
            Field<?>[] fields = values.entrySet().stream().map(entry -> DSL.field(entry.getKey(), entry.getValue() == null ? String.class : entry.getValue().getClass())).toArray(Field<?>[]::new);
            var context = DSL.using(SQLDialect.POSTGRES); var result = context.newResult(fields); var record = context.newRecord(fields);
            record.fromArray(values.values().toArray()); result.add(record); return new MockResult[] {new MockResult(1, result)};
        }
        IvrCallUsageSettlement.ValidatedTerminal terminal(long units) { return new IvrCallUsageSettlement.ValidatedTerminal("call", reservation, subject,
                "IVR_EVENT", "event", units, time, time.plusSeconds(1), UUID.randomUUID(), UUID.randomUUID()); }
        @Override public void close() throws Exception {
            TransactionSynchronizationManager.unbindResource(source); TransactionSynchronizationManager.setActualTransactionActive(false); connection.close();
        }
    }
    @Test void requiresMandatoryWitnessAndSameConnection() throws Exception {
        try (var fixture = new Fixture()) {
            assertThatThrownBy(() -> fixture.owner.observe("call", fixture.subject, new IvrCallUsageSettlement.Witness("other", 42, 100))).isInstanceOf(IllegalStateException.class);
            assertThat(fixture.owner.observe("call", fixture.subject, fixture.witness).reservationId()).isEqualTo(fixture.reservation);
        }
    }
    @Test void locksBalanceBeforeReservation() throws Exception {
        try (var fixture = new Fixture()) {
            fixture.owner.settle(fixture.terminal(2), fixture.witness); String sql = String.join("\n", fixture.statements);
            assertThat(sql.indexOf("FOR UPDATE OF balance")).isLessThan(sql.indexOf("usage_reservation WHERE call_id=? FOR UPDATE"));
        }
    }
    @Test void settlesPositiveUnitsAndReleasesRemainder() throws Exception {
        try (var fixture = new Fixture()) {
            var outcome = fixture.owner.settle(fixture.terminal(2), fixture.witness);
            assertThat(outcome.status()).isEqualTo("SETTLED");
            assertThat(String.join("\n", fixture.statements)).doesNotContain("platform.outbox_append", "audit.append_fact");
            fixture.owner.publishOutbox(outcome, fixture.witness);
            fixture.owner.publishAudit(outcome, fixture.witness);
            assertThat(fixture.statements.stream().filter(sql -> sql.startsWith("UPDATE entitlement_metering.entitlement_balance"))).hasSize(1);
            assertThat(String.join("\n", fixture.statements)).contains("INSERT INTO entitlement_metering.usage_fact", "USAGE_RESERVATION");
            int balanceUpdate = java.util.stream.IntStream.range(0, fixture.statements.size()).filter(index -> fixture.statements.get(index).startsWith("UPDATE entitlement_metering.entitlement_balance")).findFirst().orElseThrow();
            assertThat(fixture.bindings.get(balanceUpdate)).contains(30L, 2L, fixture.balance, 1L);
        }
    }
    @Test void releasesKnownZeroWithoutUsageFact() throws Exception {
        try (var fixture = new Fixture()) {
            assertThat(fixture.owner.settle(fixture.terminal(0), fixture.witness).status()).isEqualTo("RELEASED");
            assertThat(String.join("\n", fixture.statements)).doesNotContain("INSERT INTO entitlement_metering.usage_fact");
            assertThat(fixture.bindings.stream().filter(values -> values.contains("RELEASED"))).hasSize(1);
        }
    }
    @Test void keepsExcessDurationOccupiedAndDue() throws Exception {
        try (var fixture = new Fixture()) {
            assertThat(fixture.owner.settle(fixture.terminal(31), fixture.witness).status()).isEqualTo("RECONCILING");
            assertThat(String.join("\n", fixture.statements)).contains("reconciliation_attempt_count=reconciliation_attempt_count+1")
                    .doesNotContain("UPDATE entitlement_metering.entitlement_balance", "INSERT INTO entitlement_metering.usage_fact", "platform.outbox_append");
        }
    }
    @Test void marksExpiredUnknownWithoutReleasing() throws Exception {
        try (var fixture = new Fixture()) {
            assertThat(fixture.owner.observeUnknown("call", fixture.reservation, fixture.subject, fixture.time.minusNanos(1000), UUID.randomUUID(), UUID.randomUUID(), fixture.witness)).isNull();
            assertThat(fixture.statements).noneMatch(sql -> sql.startsWith("UPDATE"));
            fixture.owner.observeUnknown("call", fixture.reservation, fixture.subject, fixture.time, UUID.randomUUID(), UUID.randomUUID(), fixture.witness);
            assertThat(String.join("\n", fixture.statements)).contains("status='RECONCILING'").doesNotContain("UPDATE entitlement_metering.entitlement_balance");
            fixture.statements.clear(); fixture.status = "RECONCILING";
            assertThat(fixture.owner.observeUnknown("call", fixture.reservation, fixture.subject, fixture.time.plusSeconds(1), UUID.randomUUID(), UUID.randomUUID(), fixture.witness)).isNull();
            assertThat(fixture.statements).noneMatch(sql -> sql.startsWith("UPDATE"));
        }
    }
    @Test void absorbsFirstOwnerTerminalAndUniqueFacts() throws Exception {
        try (var fixture = new Fixture()) {
            fixture.status = "RELEASED";
            assertThatThrownBy(() -> fixture.owner.settle(fixture.terminal(2), fixture.witness)).isInstanceOf(IllegalStateException.class);
            assertThat(String.join("\n", fixture.statements)).doesNotContain("UPDATE entitlement_metering.entitlement_balance");
            fixture.authority = "IVR";
            var released = fixture.owner.settle(fixture.terminal(0), fixture.witness);
            assertThat(released.status()).isEqualTo("RELEASED"); assertThat(released.publication()).isNull();
            fixture.status = "SETTLED"; fixture.settled = 2;
            fixture.fact = Map.of("source_event_domain", "IVR_EVENT", "source_event_id", "event", "units", 2L);
            assertThat(fixture.owner.settle(fixture.terminal(2), fixture.witness).publication()).isNull();
            for (var corrupt : List.of(Map.<String, Object>of("source_event_domain", "OTHER", "source_event_id", "event", "units", 2L),
                    Map.<String, Object>of("source_event_domain", "IVR_EVENT", "source_event_id", "other", "units", 2L),
                    Map.<String, Object>of("source_event_domain", "IVR_EVENT", "source_event_id", "event", "units", 3L))) {
                fixture.fact = corrupt;
                assertThatThrownBy(() -> fixture.owner.settle(fixture.terminal(2), fixture.witness)).isInstanceOf(IllegalStateException.class);
            }
            fixture.fact = null;
            assertThatThrownBy(() -> fixture.owner.settle(fixture.terminal(2), fixture.witness)).isInstanceOf(IllegalStateException.class);
            assertThat(fixture.statements).noneMatch(sql -> sql.startsWith("UPDATE") || sql.startsWith("INSERT"));
        }
    }
    @Test void restoresRoleAndPropagatesTechnicalFailure() throws Exception {
        try (var fixture = new Fixture()) {
            fixture.fail = true; assertThatThrownBy(() -> fixture.owner.settle(fixture.terminal(2), fixture.witness)).isInstanceOf(RuntimeException.class);
            assertThat(fixture.role).isEqualTo("ivr_role");
            fixture.fail = false;
            for (int count : List.of(0, 2)) {
                fixture.affected = count;
                assertThatThrownBy(() -> fixture.owner.settle(fixture.terminal(2), fixture.witness)).isInstanceOf(IllegalStateException.class);
                assertThat(fixture.role).isEqualTo("ivr_role");
            }
            fixture.affected = 1;
            for (long reserved : List.of(29L, 101L)) {
                fixture.reserved = reserved;
                assertThatThrownBy(() -> fixture.owner.settle(fixture.terminal(2), fixture.witness)).isInstanceOf(IllegalStateException.class);
            }
        }
    }
}
