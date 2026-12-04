package com.onecall.core.entitlement_metering.internal.operationspolicy;

import static com.onecall.core.operations_iam.trialpolicycommand.OperationsTrialPolicyCommand.*;

import com.onecall.core.operations_iam.employeeauthority.EmployeeAuthorityReadPort.TransactionWitness;
import java.sql.Connection;
import java.time.Instant;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import static com.onecall.core.entitlement_metering.internal.operationspolicy.TrialPolicyWriteSemantics.*;
import java.util.Objects;
import java.util.List;
import java.util.UUID;
import javax.sql.DataSource;
import org.jooq.DSLContext;
import org.jooq.Record;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Lazy;
import org.springframework.context.annotation.Profile;
import org.springframework.jdbc.datasource.ConnectionHolder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

@Component
@Profile("persistence")
@ConditionalOnProperty(prefix = "onecall.operations-subject-read", name = "enabled", havingValue = "true")
@Lazy
final class JooqTrialPolicyWriteRepository implements TrialPolicyWriteRepository {
    private final ThreadLocal<TransactionWitness> witnesses = new ThreadLocal<>();
    private static final String COLUMNS = "id, campaign_key, version_no, granted_seconds, valid_days, enabled, snapshot::text AS snapshot, snapshot_sha256, published_by_employee_id, published_at, revision";
    private final DataSource dataSource;
    private final DSLContext dsl;
    private final ThreadLocal<Connection> connections = new ThreadLocal<>();

    JooqTrialPolicyWriteRepository(@Qualifier("operationsSubjectReadDataSource") DataSource dataSource,
            @Qualifier("operationsSubjectReadDsl") DSLContext dsl) { this.dataSource = dataSource; this.dsl = dsl; }

    @Override public TransactionWitness begin() {
        connections.remove(); witnesses.remove();
        Connection connection = connection();
        dsl.execute("SET LOCAL statement_timeout = '2000ms'");
        dsl.execute("SET LOCAL lock_timeout = '250ms'");
        dsl.execute("SET LOCAL idle_in_transaction_session_timeout = '5000ms'");
        Record identity = identity(); String login = identity.get("login", String.class);
        if (login == null || !login.equals(identity.get("role", String.class))) throw unavailable();
        var witness = new TransactionWitness(login, identity.get("backend", Integer.class), identity.get("transaction", Long.class));
        connections.set(connection); witnesses.set(witness);
        TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
            @Override public void afterCompletion(int status) { connections.remove(); witnesses.remove(); }
        });
        assertIdentity(witness, login);
        var limits = dsl.fetchSingle("SELECT current_setting('statement_timeout') AS statement, current_setting('lock_timeout') AS lock, current_setting('idle_in_transaction_session_timeout') AS idle");
        if (!"2s".equals(limits.get("statement", String.class)) || !"250ms".equals(limits.get("lock", String.class)) || !"5s".equals(limits.get("idle", String.class))) throw unavailable();
        return witness;
    }
    @Override public void entitlementRole(TransactionWitness witness) {
        assertIdentity(witness, "operations_iam_role");
        dsl.execute("SET LOCAL ROLE entitlement_metering_role");
        assertIdentity(witness, "entitlement_metering_role");
    }
    @Override public void restore(TransactionWitness witness) {
        try {
            String role = identity().get("role", String.class);
            if (witness.login().equals(role)) { assertIdentity(witness, role); return; }
            if (!"operations_iam_role".equals(role) && !"entitlement_metering_role".equals(role)) throw unavailable();
            assertIdentity(witness, role);
            dsl.execute("SET LOCAL ROLE NONE");
            assertIdentity(witness, witness.login());
        } catch (RuntimeException cleanup) { throw unavailable(); }
        finally { connections.remove(); witnesses.remove(); }
    }
    private Connection connection() {
        if (!TransactionSynchronizationManager.isActualTransactionActive() || TransactionSynchronizationManager.isCurrentTransactionReadOnly()
                || !(TransactionSynchronizationManager.getResource(dataSource) instanceof ConnectionHolder holder)) throw unavailable();
        Connection connection = holder.getConnection();
        try { if (connection.getAutoCommit() || connection.isReadOnly() || connection.getTransactionIsolation() != Connection.TRANSACTION_READ_COMMITTED) throw unavailable(); }
        catch (java.sql.SQLException failure) { throw unavailable(); }
        return connection;
    }
    @Override public void quarantine() {
        try {
            var pool = dataSource.unwrap(com.zaxxer.hikari.HikariDataSource.class).getHikariPoolMXBean();
            if (pool == null) throw unavailable();
            pool.softEvictConnections();
        } catch (java.sql.SQLException | RuntimeException failure) { throw unavailable(); }
    }
    private Record identity() { return dsl.fetchSingle("SELECT session_user AS login, current_user AS role, pg_backend_pid() AS backend, txid_current() AS transaction, current_setting('transaction_read_only') AS readonly"); }
    private void assertIdentity(TransactionWitness witness, String role) {
        if (connection() != connections.get()) throw unavailable();
        Record identity = identity();
        if (!witness.login().equals(identity.get("login", String.class)) || !role.equals(identity.get("role", String.class))
                || witness.backendPid() != identity.get("backend", Integer.class) || witness.transactionId() != identity.get("transaction", Long.class)
                || !"off".equals(identity.get("readonly", String.class))) throw unavailable();
    }
    @Override public void lockCampaign(TransactionWitness witness) {
        assertIdentity(witness, "entitlement_metering_role");
        dsl.fetch("SELECT pg_advisory_xact_lock(hashtextextended('entitlement_metering.trial_policy:FIRST-TRIAL',0))");
        assertIdentity(witness, "entitlement_metering_role");
    }
    @Override public void returnToLogin(TransactionWitness witness) {
        assertIdentity(witness, "entitlement_metering_role");
        dsl.execute("SET LOCAL ROLE NONE");
        assertIdentity(witness, witness.login());
    }
    private List<StoredPolicy> policies(UUID... affectedIds) {
        assertIdentity(witnesses.get(), "entitlement_metering_role");
        var ids = java.util.Arrays.stream(affectedIds).distinct().toList();
        String affected = ids.isEmpty() ? "" : " AND id IN (" + String.join(",", java.util.Collections.nCopies(ids.size(), "?")) + ")";
        return dsl.fetch("SELECT " + COLUMNS + " FROM entitlement_metering.trial_policy_version WHERE campaign_key='FIRST-TRIAL'" + affected + " ORDER BY id" + (ids.isEmpty() ? "" : " FOR UPDATE"), ids.toArray())
                .map(this::stored);
    }
    private StoredPolicy stored(Record row) {
        var result = new StoredPolicy(row.get("id", UUID.class), row.get("campaign_key", String.class), row.get("version_no", Integer.class),
                row.get("granted_seconds", Integer.class), row.get("valid_days", Integer.class), row.get("enabled", Boolean.class),
                row.get("snapshot", String.class), row.get("snapshot_sha256", String.class), row.get("published_by_employee_id", UUID.class),
                instant(row.get("published_at")), row.get("revision", Integer.class));
        return result;
    }
    private static StoredPolicy target(List<StoredPolicy> rows, UUID id) {
        StoredPolicy row = rows.stream().filter(value -> value.id().equals(id)).findFirst().orElseThrow(() -> new Failure(Code.NOT_FOUND));
        stateIntegrity(row); return row;
    }
    private static UUID current(List<StoredPolicy> rows) {
        var enabled = rows.stream().filter(row -> row.enabled() && row.publishedAt() != null).toList();
        if (enabled.size() > 1) throw unavailable();
        if (enabled.isEmpty()) return null;
        stateIntegrity(enabled.getFirst()); return enabled.getFirst().id();
    }
    private Instant decision() { return instant(dsl.fetchSingle("SELECT clock_timestamp() AS decision").get("decision")); }
    @Override public CreateResult create(CreateCommand command, boolean recovery) {
        var rows = policies();
        StoredPolicy existing = rows.stream().filter(row -> row.version() == command.versionNo()).findFirst().orElse(null);
        if (existing != null) {
            existing = target(policies(existing.id()), existing.id());
            if (!draft(existing) || !same(existing, command.grantedSeconds(), command.validDays(), command.promptVersion(), command.contentSha256())) throw new Failure(Code.TRIAL_POLICY_DRAFT_CONFLICT);
            return new CreateResult(draftResponse(existing), false);
        }
        if (recovery) throw unavailable();
        UUID id = UUID.randomUUID(); Instant time = decision();
        String snapshot = snapshot(command.versionNo(), command.grantedSeconds(), command.validDays(), command.promptVersion(), command.contentSha256());
        StoredPolicy inserted = new StoredPolicy(id, "FIRST-TRIAL", command.versionNo(), command.grantedSeconds(), command.validDays(), false,
                snapshot, hash(snapshot), null, null, 1);
        exactlyOne(dsl.execute("INSERT INTO entitlement_metering.trial_policy_version(id,campaign_key,version_no,granted_seconds,valid_days,enabled,snapshot,snapshot_sha256,published_by_employee_id,published_at,revision) VALUES (?,'FIRST-TRIAL',?,?,?,false,?::jsonb,?,NULL,NULL,1)",
                id, inserted.version(), inserted.seconds(), inserted.days(), snapshot, inserted.hash()));
        fact(command.caller(), time, null, inserted, "CREATE", false);
        return new CreateResult(draftResponse(inserted), true);
    }
    @Override public TrialPolicyDraft replace(ReplaceCommand command, boolean recovery) {
        target(policies(), command.policyVersionId());
        StoredPolicy before = target(policies(command.policyVersionId()), command.policyVersionId());
        if (!draft(before)) throw new Failure(Code.TRIAL_POLICY_DRAFT_CONFLICT);
        boolean same = same(before, command.grantedSeconds(), command.validDays(), command.promptVersion(), command.contentSha256());
        if (before.revision() != command.expectedRevision()) {
            if ((long) before.revision() == (long) command.expectedRevision() + 1 && same) return draftResponse(before);
            throw new Failure(Code.TRIAL_POLICY_DRAFT_STALE_VIEW);
        }
        if (same) return draftResponse(before);
        if (recovery) throw unavailable();
        int revision = next(before.revision()); Instant time = decision();
        String snapshot = snapshot(before.version(), command.grantedSeconds(), command.validDays(), command.promptVersion(), command.contentSha256());
        var after = new StoredPolicy(before.id(), before.campaign(), before.version(), command.grantedSeconds(), command.validDays(), false,
                snapshot, hash(snapshot), null, null, revision);
        exactlyOne(dsl.execute("UPDATE entitlement_metering.trial_policy_version SET granted_seconds=?,valid_days=?,snapshot=?::jsonb,snapshot_sha256=?,revision=? WHERE id=? AND revision=? AND published_at IS NULL AND NOT enabled AND published_by_employee_id IS NULL",
                after.seconds(), after.days(), after.snapshot(), after.hash(), revision, before.id(), before.revision()));
        fact(command.caller(), time, before, after, "REPLACE", false);
        return draftResponse(after);
    }
    @Override public TrialPolicyState publish(PublishCommand command, boolean recovery) {
        var discovered = policies(); UUID discoveredCurrent = current(discovered);
        var rows = discoveredCurrent == null ? policies(command.policyVersionId()) : policies(command.policyVersionId(), discoveredCurrent);
        StoredPolicy before = target(rows, command.policyVersionId()); UUID current = current(rows);
        if (before.publishedAt() != null && !before.enabled() || before.publishedAt() == null && !draft(before))
            throw new Failure(Code.TRIAL_POLICY_PUBLICATION_CONFLICT);
        if (before.revision() != command.expectedRevision() || !Objects.equals(current, command.expectedEnabledPolicyVersionId()))
            throw new Failure(Code.TRIAL_POLICY_STALE_VIEW);
        if (before.publishedAt() != null) return state(before, current);
        if (recovery) throw unavailable();
        integrity(before);
        int revision = next(before.revision());
        StoredPolicy prior = current == null ? null : target(rows, current);
        if (prior != null) { integrity(prior); next(prior.revision()); }
        Instant time = decision();
        StoredPolicy retired = prior == null ? null : disabled(prior);
        if (prior != null) disableRow(prior, retired);
        var after = new StoredPolicy(before.id(), before.campaign(), before.version(), before.seconds(), before.days(), true,
                before.snapshot(), before.hash(), command.caller().employeeId(), time, revision);
        exactlyOne(dsl.execute("UPDATE entitlement_metering.trial_policy_version SET enabled=true,published_at=?::timestamptz,published_by_employee_id=?,revision=? WHERE id=? AND revision=? AND published_at IS NULL AND NOT enabled AND published_by_employee_id IS NULL",
                OffsetDateTime.ofInstant(time, ZoneOffset.UTC), after.publisher(), revision, before.id(), before.revision()));
        if (prior != null) fact(command.caller(), time, prior, retired, "DISABLE", true);
        fact(command.caller(), time, before, after, "PUBLISH", true);
        return state(after, after.id());
    }
    @Override public TrialPolicyState disable(DisableCommand command, boolean recovery) {
        var rows = policies();
        StoredPolicy before = target(policies(command.policyVersionId()), command.policyVersionId());
        UUID current = current(rows.stream().map(row -> row.id().equals(before.id()) ? before : row).toList());
        if (before.publishedAt() == null) throw new Failure(Code.TRIAL_POLICY_PUBLICATION_CONFLICT);
        if (before.revision() != command.expectedRevision()) throw new Failure(Code.TRIAL_POLICY_STALE_VIEW);
        if (!before.enabled()) return state(before, current);
        if (recovery) throw unavailable();
        integrity(before);
        StoredPolicy after = disabled(before); Instant time = decision(); disableRow(before, after);
        fact(command.caller(), time, before, after, "DISABLE", true);
        return state(after, null);
    }
    private static StoredPolicy disabled(StoredPolicy row) {
        return new StoredPolicy(row.id(), row.campaign(), row.version(), row.seconds(), row.days(), false, row.snapshot(), row.hash(), row.publisher(), row.publishedAt(), next(row.revision()));
    }
    private void disableRow(StoredPolicy before, StoredPolicy after) {
        exactlyOne(dsl.execute("UPDATE entitlement_metering.trial_policy_version SET enabled=false,revision=? WHERE id=? AND revision=? AND enabled AND published_at IS NOT NULL",
                after.revision(), before.id(), before.revision()));
    }
    private void fact(Caller caller, Instant time, StoredPolicy before, StoredPolicy after, String action, boolean outbox) {
        assertIdentity(witnesses.get(), "entitlement_metering_role");
        String base = "trial_policy_version:" + after.id();
        String identity = base + switch (action) {
            case "CREATE" -> ":draft:create:1";
            case "REPLACE" -> ":draft:replace:" + after.revision();
            case "PUBLISH" -> ":published";
            case "DISABLE" -> ":disabled";
            default -> throw unavailable();
        };
        exactlyOne(dsl.fetch("SELECT audit.append_fact(?::timestamptz,'EMPLOYEE',?,?,'TRIAL_POLICY',?,'ACTION_DERIVED',?::jsonb,?::jsonb,?,?)",
                OffsetDateTime.ofInstant(time, ZoneOffset.UTC), caller.employeeId(), "TRIAL_POLICY_" + action, after.id(),
                before == null ? null : audit(before), audit(after), identity, caller.traceId().toString()).size());
        assertIdentity(witnesses.get(), "entitlement_metering_role");
        if (outbox) {
            String payload = payload(after);
            exactlyOne(dsl.fetch("SELECT platform.outbox_append('OPERATIONS',?,'TRIAL_POLICY_VERSION',?,?,?::jsonb,NULL,?)",
                    identity, after.id(), action.equals("PUBLISH") ? "TRIAL_POLICY_PUBLISHED" : "TRIAL_POLICY_DISABLED", payload, hash(payload)).size());
            assertIdentity(witnesses.get(), "entitlement_metering_role");
        }
    }
    private static void exactlyOne(int count) { if (count != 1) throw unavailable(); }
    private static Instant instant(Object value) {
        if (value == null) return null;
        if (value instanceof Instant instant) return instant;
        if (value instanceof OffsetDateTime offset) return offset.toInstant();
        if (value instanceof java.sql.Timestamp timestamp) return timestamp.toInstant();
        throw unavailable();
    }
}
