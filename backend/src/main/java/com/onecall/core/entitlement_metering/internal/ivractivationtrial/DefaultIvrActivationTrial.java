package com.onecall.core.entitlement_metering.internal.ivractivationtrial;

import com.onecall.core.entitlement_metering.internal.activation.ActivationTrialPolicySnapshot;
import com.onecall.core.entitlement_metering.ivractivationtrial.IvrActivationTrial;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.sql.Connection;
import java.time.OffsetDateTime;
import java.util.HexFormat;
import java.util.Objects;
import java.util.Set;
import java.util.TreeMap;
import java.util.UUID;
import java.util.function.Supplier;
import javax.sql.DataSource;
import org.jooq.DSLContext;
import org.springframework.jdbc.datasource.ConnectionHolder;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import tools.jackson.core.StreamReadFeature;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

public class DefaultIvrActivationTrial implements IvrActivationTrial {
    private final DataSource source;
    private final DSLContext dsl;
    private static final JsonMapper MAPPER = JsonMapper.builder().enable(StreamReadFeature.STRICT_DUPLICATE_DETECTION).build();
    public DefaultIvrActivationTrial(DataSource source, DSLContext dsl) { this.source = source; this.dsl = dsl; }
    @Override
    @Transactional(transactionManager = "ivrInboundTransactionManager", propagation = Propagation.MANDATORY)
    public PolicyResult currentPolicy(Witness witness) {
        return owner(witness, () -> {
            var rows = dsl.fetch("SELECT id,campaign_key,version_no,granted_seconds,valid_days,enabled,published_at,snapshot::text,snapshot_sha256 FROM entitlement_metering.trial_policy_version WHERE campaign_key='FIRST-TRIAL' AND enabled AND published_at IS NOT NULL");
            if (rows.isEmpty()) return new PolicyResult(null);
            if (rows.size() != 1) throw unavailable();
            var row = rows.getFirst();
            try {
                if (row.get("granted_seconds", Integer.class) < 1 || row.get("valid_days", Integer.class) < 1) return new PolicyResult(null);
                String snapshot = row.get("snapshot", String.class);
                String hash = row.get("snapshot_sha256", String.class);
                JsonNode root;
                try (var parser = MAPPER.createParser(snapshot)) {
                    root = MAPPER.readTree(parser);
                    if (root == null || !root.isObject() || parser.nextToken() != null) return new PolicyResult(null);
                }
                if (!Objects.equals(hash, HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256")
                        .digest(canonical(root).getBytes(StandardCharsets.UTF_8))))) return new PolicyResult(null);
                var parsed = ActivationTrialPolicySnapshot.parse(row.get("id", UUID.class), row.get("version_no", Integer.class), snapshot, hash).policy();
                if (parsed == null) return new PolicyResult(null);
                return new PolicyResult(new CurrentPolicy(parsed.id(), parsed.versionNo(), parsed.policyCode(), parsed.policyVersion(),
                        parsed.promptVersion(), parsed.contentSha256(), parsed.snapshotSha256()));
            } catch (Exception invalidDescriptor) { return new PolicyResult(null); }
        });
    }
    private static String canonical(JsonNode node) {
        if (node.isObject()) {
            var fields = new TreeMap<String, JsonNode>();
            for (var entry : node.properties()) fields.put(entry.getKey(), entry.getValue());
            return "{" + fields.entrySet().stream().map(entry -> MAPPER.writeValueAsString(entry.getKey()) + ":" + canonical(entry.getValue()))
                    .collect(java.util.stream.Collectors.joining(",")) + "}";
        }
        if (node.isArray()) {
            var values = new java.util.ArrayList<String>();
            for (JsonNode value : node) values.add(canonical(value));
            return "[" + String.join(",", values) + "]";
        }
        return MAPPER.writeValueAsString(node);
    }
    @Override
    @Transactional(transactionManager = "ivrInboundTransactionManager", propagation = Propagation.MANDATORY)
    public TrialResult issueFirstTrial(TrialCommand command, Witness witness) {
        if (command == null || command.subjectId() == null || command.policyVersionId() == null || command.eventId() == null
                || command.eventId().isBlank() || command.eventId().codePointCount(0, command.eventId().length()) > 128
                || command.requestFingerprint() == null || !command.requestFingerprint().matches("[0-9a-f]{64}")) throw unavailable();
        return owner(witness, () -> {
            var rows = dsl.fetch("SELECT trial_grant_id,entitlement_grant_id,entitlement_balance_id,outcome,first_granted_at FROM entitlement_metering.issue_first_trial(?,'FIRST-TRIAL',?,'IVR_CONFIRM',?,?)",
                    command.subjectId(), command.policyVersionId(), command.eventId(), command.requestFingerprint());
            if (rows.size() != 1) throw unavailable();
            var result = rows.getFirst();
            var originals = dsl.fetch("SELECT id,subject_id,campaign_key,trial_policy_version_id,entitlement_grant_id,source_action_domain,source_action_event_id,request_fingerprint,granted_at,expires_at FROM entitlement_metering.trial_grant WHERE subject_id=?", command.subjectId());
            if (originals.size() != 1) throw unavailable();
            var original = originals.getFirst();
            var grants = dsl.fetch("SELECT id,subject_id,source_type,source_ref_id,entitlement_type,granted_units,valid_from,expires_at,granted_at FROM entitlement_metering.entitlement_grant WHERE id=?", original.get("entitlement_grant_id", UUID.class));
            var balances = dsl.fetch("SELECT id,grant_id,granted_units FROM entitlement_metering.entitlement_balance WHERE grant_id=?", original.get("entitlement_grant_id", UUID.class));
            if (grants.size() != 1 || balances.size() != 1) throw unavailable();
            var grant = grants.getFirst();
            var balance = balances.getFirst();
            String outcome = result.get("outcome", String.class);
            boolean sameAction = "IVR_CONFIRM".equals(original.get("source_action_domain", String.class))
                    && command.eventId().equals(original.get("source_action_event_id", String.class));
            OffsetDateTime grantedAt = original.get("granted_at", OffsetDateTime.class);
            OffsetDateTime expiresAt = original.get("expires_at", OffsetDateTime.class);
            Long units = grant.get("granted_units", Long.class);
            if (outcome == null || !Set.of("GRANTED", "REPLAY", "ALREADY_GRANTED").contains(outcome)
                    || ("ALREADY_GRANTED".equals(outcome) == sameAction)
                    || !command.subjectId().equals(original.get("subject_id", UUID.class))
                    || !"FIRST-TRIAL".equals(original.get("campaign_key", String.class))
                    || !Objects.equals(original.get("id", UUID.class), result.get("trial_grant_id", UUID.class))
                    || !Objects.equals(original.get("entitlement_grant_id", UUID.class), result.get("entitlement_grant_id", UUID.class))
                    || !Objects.equals(balance.get("id", UUID.class), result.get("entitlement_balance_id", UUID.class))
                    || grantedAt == null || !grantedAt.equals(result.get("first_granted_at", OffsetDateTime.class))
                    || expiresAt == null || !expiresAt.isAfter(grantedAt) || units == null || units < 1
                    || !units.equals(balance.get("granted_units", Long.class))
                    || !Objects.equals(grant.get("id", UUID.class), balance.get("grant_id", UUID.class))
                    || !command.subjectId().equals(grant.get("subject_id", UUID.class))
                    || !"TRIAL".equals(grant.get("source_type", String.class))
                    || !Objects.equals(original.get("trial_policy_version_id", UUID.class), grant.get("source_ref_id", UUID.class))
                    || !"RECORDING_SECONDS".equals(grant.get("entitlement_type", String.class))
                    || !grantedAt.equals(grant.get("valid_from", OffsetDateTime.class))
                    || !grantedAt.equals(grant.get("granted_at", OffsetDateTime.class))
                    || !expiresAt.equals(grant.get("expires_at", OffsetDateTime.class))
                    || original.get("trial_policy_version_id", UUID.class) == null
                    || sameAction && (!command.policyVersionId().equals(original.get("trial_policy_version_id", UUID.class))
                        || !command.requestFingerprint().equals(original.get("request_fingerprint", String.class)))) throw unavailable();
            return new TrialResult(outcome, result.get("trial_grant_id", UUID.class), result.get("entitlement_grant_id", UUID.class),
                    result.get("entitlement_balance_id", UUID.class), original.get("trial_policy_version_id", UUID.class), grantedAt.toInstant());
        });
    }
    private <Value> Value owner(Witness witness, Supplier<Value> work) {
        Connection connection = connection();
        java.sql.Savepoint savepoint;
        try { savepoint = connection.setSavepoint(); }
        catch (java.sql.SQLException failure) { poison(); throw unavailable(); }
        try {
            verify(connection, witness, "ivr_role");
            dsl.execute("SET LOCAL ROLE entitlement_metering_role");
            verify(connection, witness, "entitlement_metering_role");
            Value value = work.get();
            connection.releaseSavepoint(savepoint);
            return value;
        } catch (RuntimeException failure) { poison();
            if (namedUnique(failure)) {
                try { connection.rollback(savepoint); connection.releaseSavepoint(savepoint); }
                catch (java.sql.SQLException restoration) { throw unavailable(); }
            }
            var sanitized = unavailable(); sanitized.initCause(failure); throw sanitized;
        } catch (java.sql.SQLException failure) { poison(); throw unavailable(); }
        finally {
            try { dsl.execute("SET LOCAL ROLE ivr_role"); verify(connection, witness, "ivr_role"); }
            catch (RuntimeException restoration) { poison(); throw unavailable(); }
        }
    }
    private boolean namedUnique(Throwable failure) {
        for (Throwable cause = failure; cause != null; cause = cause.getCause()) {
            if (cause instanceof java.sql.SQLException sql && "23505".equals(sql.getSQLState())) {
                try {
                    Object server = cause.getClass().getMethod("getServerErrorMessage").invoke(cause);
                    return Set.of("uq_trial_grant_subject", "uq_trial_grant_source").contains(server.getClass().getMethod("getConstraint").invoke(server));
                } catch (ReflectiveOperationException unavailable) { return false; }
            }
        }
        return false;
    }
    private Connection connection() {
        if (!TransactionSynchronizationManager.isActualTransactionActive() || TransactionSynchronizationManager.isCurrentTransactionReadOnly()
                || !(TransactionSynchronizationManager.getResource(source) instanceof ConnectionHolder holder)) throw unavailable();
        try {
            Connection connection = holder.getConnection();
            if (connection.getAutoCommit() || connection.isReadOnly() || connection.getTransactionIsolation() != Connection.TRANSACTION_READ_COMMITTED) throw unavailable();
            return connection;
        } catch (java.sql.SQLException failure) { poison(); throw unavailable(); }
    }
    private void verify(Connection expected, Witness witness, String role) {
        if (witness == null || expected != connection()) throw unavailable();
        var row = dsl.fetchSingle("SELECT session_user AS login,current_user AS role,pg_backend_pid() AS pid,txid_current() AS transaction_id");
        if (!Objects.equals(witness.login(), row.get("login", String.class)) || !role.equals(row.get("role", String.class))
                || witness.pid() != row.get("pid", Integer.class) || witness.transactionId() != row.get("transaction_id", Long.class)) throw unavailable();
    }
    private void poison() { if (TransactionSynchronizationManager.getResource(source) instanceof ConnectionHolder holder) holder.setRollbackOnly(); }
    private static IllegalStateException unavailable() { return new IllegalStateException("IVR trial unavailable"); }
}
