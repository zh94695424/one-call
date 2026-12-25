package com.onecall.core.ivr.internal.inboundresolve;

import com.onecall.core.ivr.internal.inboundresolve.IvrInboundDecisionCodec.Stored;
import java.sql.Connection;
import java.time.Instant;
import java.time.OffsetDateTime;
import java.util.*;
import javax.sql.DataSource;
import org.jooq.DSLContext;
import org.jooq.Record;
import org.springframework.jdbc.datasource.ConnectionHolder;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

public final class JooqIvrInboundResolveRepository implements IvrInboundResolveRepository {
    private final DataSource source;
    private final DSLContext dsl;
    private final String username;
    private final ThreadLocal<Connection> enlisted = new ThreadLocal<>();
    public JooqIvrInboundResolveRepository(DataSource source, DSLContext dsl, String username) { this.source = source; this.dsl = dsl; this.username = username; }
    public void validateStartup() {
        try (var connection = source.getConnection()) { validateIdentity(org.jooq.impl.DSL.using(connection, org.jooq.SQLDialect.POSTGRES), username); }
        catch (Exception failure) { throw IvrInboundResolveException.unavailable(); }
    }
    public static void validateIdentity(DSLContext context, String username) {
        var identity = context.fetchSingle("SELECT session_user AS login,current_user AS role");
        if (!Objects.equals(username, identity.get("login", String.class)) || !Objects.equals(username, identity.get("role", String.class))) throw IvrInboundResolveException.unavailable();
        var roles = context.fetch("SELECT oid,rolname,rolcanlogin,rolsuper,rolcreatedb,rolcreaterole,rolreplication,rolbypassrls,rolinherit,pg_has_role(session_user,oid,'SET') AS reachable FROM pg_catalog.pg_roles");
        var byId = new HashMap<Long, Record>();
        var setRoles = new HashSet<String>();
        Long loginId = null;
        for (var role : roles) {
            Long roleId = role.get("oid", Long.class); byId.put(roleId, role);
            if (username.equals(role.get("rolname", String.class))) {
                loginId = roleId;
                if (!Boolean.TRUE.equals(role.get("rolcanlogin", Boolean.class)) || Boolean.TRUE.equals(role.get("rolinherit", Boolean.class))) throw IvrInboundResolveException.unavailable();
            } else if (Boolean.TRUE.equals(role.get("reachable", Boolean.class))) setRoles.add(role.get("rolname", String.class));
        }
        if (loginId == null || !setRoles.equals(Set.of("ivr_role", "subject_number_role", "entitlement_metering_role", "activation_consent_role"))) throw IvrInboundResolveException.unavailable();
        var memberships = context.fetch("SELECT roleid,member,admin_option,inherit_option,set_option FROM pg_catalog.pg_auth_members");
        var directRoles = new HashSet<String>();
        for (var membership : memberships) if (loginId.equals(membership.get("member", Long.class))) {
            var target = byId.get(membership.get("roleid", Long.class));
            if (target == null || Boolean.TRUE.equals(target.get("rolcanlogin", Boolean.class))) throw IvrInboundResolveException.unavailable();
            directRoles.add(target.get("rolname", String.class));
        }
        if (!directRoles.equals(setRoles)) throw IvrInboundResolveException.unavailable();
        var reached = new HashSet<Long>(); var pending = new ArrayDeque<Long>(); pending.add(loginId);
        while (!pending.isEmpty()) {
            Long current = pending.remove(); if (!reached.add(current)) continue;
            var role = byId.get(current); if (role == null) throw IvrInboundResolveException.unavailable();
            for (String attribute : List.of("rolsuper", "rolcreatedb", "rolcreaterole", "rolreplication", "rolbypassrls"))
                if (Boolean.TRUE.equals(role.get(attribute, Boolean.class))) throw IvrInboundResolveException.unavailable();
            for (var membership : memberships) if (current.equals(membership.get("member", Long.class))) {
                if (Boolean.TRUE.equals(membership.get("admin_option", Boolean.class))
                        || Boolean.TRUE.equals(membership.get("inherit_option", Boolean.class))
                        || !Boolean.TRUE.equals(membership.get("set_option", Boolean.class))) throw IvrInboundResolveException.unavailable();
                pending.add(membership.get("roleid", Long.class));
            }
        }
        for (var owner : context.fetch("SELECT nspowner AS owner FROM pg_catalog.pg_namespace UNION SELECT relowner AS owner FROM pg_catalog.pg_class UNION SELECT proowner AS owner FROM pg_catalog.pg_proc"))
            if (reached.contains(owner.get("owner", Long.class))) throw IvrInboundResolveException.unavailable();
        var direct = context.fetchSingle("SELECT EXISTS (SELECT 1 FROM pg_catalog.pg_namespace object CROSS JOIN LATERAL pg_catalog.aclexplode(object.nspacl) acl WHERE acl.grantee=?::oid UNION ALL SELECT 1 FROM pg_catalog.pg_class object CROSS JOIN LATERAL pg_catalog.aclexplode(object.relacl) acl WHERE acl.grantee=?::oid UNION ALL SELECT 1 FROM pg_catalog.pg_proc object CROSS JOIN LATERAL pg_catalog.aclexplode(object.proacl) acl WHERE acl.grantee=?::oid UNION ALL SELECT 1 FROM pg_catalog.pg_attribute object CROSS JOIN LATERAL pg_catalog.aclexplode(object.attacl) acl WHERE acl.grantee=?::oid) AS direct", loginId, loginId, loginId, loginId);
        if (Boolean.TRUE.equals(direct.get("direct", Boolean.class))) throw IvrInboundResolveException.unavailable();
        var defaults = context.fetchSingle("SELECT EXISTS (SELECT 1 FROM pg_catalog.pg_default_acl object CROSS JOIN LATERAL pg_catalog.aclexplode(object.defaclacl) acl WHERE acl.grantee=?::oid OR object.defaclrole=?::oid) AS drift", loginId, loginId);
        if (Boolean.TRUE.equals(defaults.get("drift", Boolean.class))) throw IvrInboundResolveException.unavailable();
        var settings = context.fetch("SELECT setrole,setconfig FROM pg_catalog.pg_db_role_setting WHERE setrole=?::oid OR setrole=0", loginId);
        for (var setting : settings) {
            String[] configuration = setting.get("setconfig", String[].class);
            if (configuration != null) for (String entry : configuration) {
                String key = entry.split("=", 2)[0];
                if (Set.of("role", "session_authorization", "search_path", "row_security", "session_replication_role").contains(key)) throw IvrInboundResolveException.unavailable();
            }
        }
    }
    @Override public Witness begin(boolean readOnly) {
        Connection connection = connection();
        if (enlisted.get() != null || TransactionSynchronizationManager.isCurrentTransactionReadOnly() != readOnly) throw IvrInboundResolveException.unavailable();
        validateIdentity(dsl, username); enlisted.set(connection);
        TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
            @Override public void afterCompletion(int status) { enlisted.remove(); }
        });
        dsl.execute("SET LOCAL statement_timeout='2000ms'"); dsl.execute("SET LOCAL lock_timeout='250ms'"); dsl.execute("SET LOCAL idle_in_transaction_session_timeout='5000ms'");
        var row = dsl.fetchSingle("SELECT session_user AS login,pg_backend_pid() AS pid,txid_current() AS transaction_id");
        var witness = new Witness(row.get("login", String.class), row.get("pid", Integer.class), row.get("transaction_id", Long.class));
        dsl.execute("SET LOCAL ROLE ivr_role"); verify(witness, "ivr_role"); return witness;
    }
    private Connection connection() {
        if (!TransactionSynchronizationManager.isActualTransactionActive() || !(TransactionSynchronizationManager.getResource(source) instanceof ConnectionHolder holder)) throw IvrInboundResolveException.unavailable();
        try {
            var connection = holder.getConnection();
            if (connection.getAutoCommit() || connection.getTransactionIsolation() != Connection.TRANSACTION_READ_COMMITTED
                    || connection.isReadOnly() != TransactionSynchronizationManager.isCurrentTransactionReadOnly()) throw IvrInboundResolveException.unavailable();
            return connection;
        } catch (java.sql.SQLException failure) { throw IvrInboundResolveException.unavailable(); }
    }
    private void verify(Witness witness, String role) {
        if (witness == null || enlisted.get() != connection()) throw IvrInboundResolveException.unavailable();
        var row = dsl.fetchSingle("SELECT session_user AS login,current_user AS role,pg_backend_pid() AS pid,txid_current() AS transaction_id");
        if (!witness.login().equals(row.get("login", String.class)) || !role.equals(row.get("role", String.class))
                || witness.pid() != row.get("pid", Integer.class) || witness.transactionId() != row.get("transaction_id", Long.class)) throw IvrInboundResolveException.unavailable();
    }
    @Override public void restore(Witness witness) {
        try { verify(witness, "ivr_role"); dsl.execute("SET LOCAL ROLE NONE"); verify(witness, witness.login()); }
        catch (RuntimeException failure) {
            if (TransactionSynchronizationManager.getResource(source) instanceof ConnectionHolder holder) holder.setRollbackOnly();
            throw failure;
        } finally { enlisted.remove(); }
    }
    @Override public void lock(String namespace) { dsl.fetch("SELECT pg_advisory_xact_lock(pg_catalog.hashtextextended(?,0))", namespace); }
    @Override public Instant time() { return instant(dsl.fetchSingle("SELECT clock_timestamp() AS at"), "at"); }
    private static Instant instant(Record row, String name) { var value = row.get(name, OffsetDateTime.class); return value == null ? null : value.toInstant(); }
    @Override public Optional<Stored> decision(String callId) {
        var rows = dsl.fetch("SELECT id,call_id,session_id,request_fingerprint,action,reason_code,response_snapshot::text,response_payload_ciphertext,response_sha256,key_version,reservation_id,decided_at FROM ivr.ivr_decision WHERE call_id=? AND purpose='INBOUND_RESOLVE'", callId);
        if (rows.size() > 1) throw IvrInboundResolveException.unavailable();
        return rows.stream().findFirst().map(row -> new Stored(row.get("id", UUID.class), row.get("call_id", String.class), row.get("session_id", UUID.class), row.get("request_fingerprint", String.class), row.get("action", String.class), row.get("reason_code", String.class), row.get("response_snapshot", String.class), row.get("response_payload_ciphertext", String.class), row.get("response_sha256", String.class), row.get("key_version", Integer.class), row.get("reservation_id", UUID.class), instant(row, "decided_at")));
    }
    @Override public Optional<Session> session(String callId, boolean lock) {
        var rows = dsl.fetch("SELECT id,call_id,subject_id,trusted_caller,caller_number_hmac,access_number_masked,node_id,protocol_version,prompt_version,status,(NOT trusted_caller AND status='REJECTED' AND num_nonnulls(caller_ciphertext,caller_number_hmac,caller_masked,subject_id,confirmed_subject_id,confirmed_at,guidance_status)=0) AS callerless_shape FROM ivr.inbound_session WHERE call_id=?" + (lock ? " FOR UPDATE" : ""), callId);
        return rows.stream().findFirst().map(row -> new Session(row.get("id", UUID.class), row.get("call_id", String.class), row.get("subject_id", UUID.class), row.get("trusted_caller", Boolean.class), row.get("caller_number_hmac", String.class), row.get("access_number_masked", String.class), row.get("node_id", String.class), row.get("protocol_version", String.class), row.get("prompt_version", String.class), row.get("status", String.class), row.get("callerless_shape", Boolean.class)));
    }
    @Override public Optional<Call> call(String callId, boolean lock) {
        return dsl.fetch("SELECT id,call_id,session_id,subject_id,caller_number_hmac,access_number_masked,node_id,protocol_version,status,task_id,started_at,revision,(status='REJECTED' AND ended_at IS NOT NULL AND end_reason='CALLER_UNTRUSTED' AND num_nonnulls(caller_ciphertext,caller_number_hmac,caller_masked,subject_id,task_id,callee_ciphertext,callee_masked,started_at,bridged_at,recording_started_at,recording_ended_at,authoritative_seconds)=0) AS callerless_shape FROM ivr.call_record WHERE call_id=?" + (lock ? " FOR UPDATE" : ""), callId).stream().findFirst().map(row -> new Call(row.get("id", UUID.class), row.get("call_id", String.class), row.get("session_id", UUID.class), row.get("subject_id", UUID.class), row.get("caller_number_hmac", String.class), row.get("access_number_masked", String.class), row.get("node_id", String.class), row.get("protocol_version", String.class), row.get("status", String.class), row.get("task_id", UUID.class), instant(row, "started_at"), row.get("revision", Long.class), row.get("callerless_shape", Boolean.class)));
    }
    @Override public Session createSession(IvrInboundResolveService.Invocation invocation, UUID subject, String ciphertext, String hmac, String prompt) {
        var facts = invocation.facts(); boolean trusted = facts.observation() == IvrInboundProviders.CallerObservation.TRUSTED;
        UUID id = UUID.randomUUID(); String callerMask = trusted ? IvrInboundResolveSemantics.mask(facts.canonicalCaller()) : null;
        dsl.execute("INSERT INTO ivr.inbound_session(id,call_id,subject_id,trusted_caller,caller_ciphertext,caller_number_hmac,caller_masked,access_number_masked,node_id,protocol_version,prompt_version,status) VALUES (?,?,?,?,?,?,?,?,?,?,?,?)", id, invocation.command().callId(), subject, trusted, ciphertext, hmac, callerMask, IvrInboundResolveSemantics.mask(facts.canonicalAccessNumber()), facts.nodeId(), invocation.command().protocolVersion(), prompt, trusted ? "RECEIVED" : "REJECTED");
        return session(invocation.command().callId(), false).orElseThrow();
    }
    @Override public Call createCall(Session session, String ciphertext, String callerMask, boolean rejected, String reason) {
        dsl.execute("WITH decision AS MATERIALIZED (SELECT clock_timestamp() AS at) INSERT INTO ivr.call_record(id,call_id,session_id,subject_id,caller_ciphertext,caller_number_hmac,caller_masked,access_number_masked,status,node_id,protocol_version,ended_at,end_reason) SELECT ?,?,?,?,?,?,?,?,?,?,?,CASE WHEN ? THEN decision.at ELSE NULL END,? FROM decision", UUID.randomUUID(), session.callId(), session.id(), session.subjectId(), ciphertext, session.callerHmac(), callerMask, session.accessMask(), rejected ? "REJECTED" : "ACTIVE", session.nodeId(), session.protocolVersion(), rejected, reason);
        return call(session.callId(), false).orElseThrow();
    }
    @Override public void reject(Session session, Call call, String reason) {
        if ("ACTIVE".equals(call.status()) && call.startedAt() == null && call.taskId() == null)
            if (dsl.execute("UPDATE ivr.call_record SET status='REJECTED',ended_at=clock_timestamp(),end_reason=?,revision=revision+1 WHERE id=? AND revision=? AND status='ACTIVE' AND started_at IS NULL AND task_id IS NULL", reason, call.id(), call.revision()) != 1) throw IvrInboundResolveException.unavailable();
        if (!"CONFIRMED".equals(session.status()) && Set.of("CALL_IN_PROGRESS", "ACTIVATION_SUSPENDED").contains(reason))
            dsl.execute("UPDATE ivr.inbound_session SET status='REJECTED',revision=revision+1 WHERE id=? AND status<>'CONFIRMED' AND status<>'REJECTED'", session.id());
    }
    @Override public String activation(UUID subject) {
        var rows = dsl.fetch("SELECT id,subject_id,status,revision FROM activation_consent.service_activation WHERE subject_id=?", subject);
        if (rows.size() > 1) throw IvrInboundResolveException.unavailable();
        return rows.isEmpty() ? null : rows.getFirst().get("status", String.class);
    }
    @Override public boolean consent(UUID subject, IvrInboundProviders.ApprovedConfiguration configuration) {
        return !dsl.fetch("SELECT 1 FROM activation_consent.consent_record WHERE subject_id=? AND purpose='SERVICE_ACTIVATION' AND action='ACCEPT' AND channel=? AND policy_code=? AND policy_version=? AND prompt_version=?", subject, configuration.consentChannel(), configuration.policyCode(), configuration.policyVersion(), configuration.promptVersion()).isEmpty();
    }
    @Override public boolean competing(String callId, String hmac, UUID subject) {
        return !dsl.fetch("SELECT 1 FROM ivr.call_record WHERE call_id<>? AND (caller_number_hmac=? OR subject_id=?) AND status IN ('ACTIVE','UNKNOWN')", callId, hmac, subject).isEmpty();
    }
    @Override public List<Candidate> tasks(String hmac, boolean lock) {
        return dsl.fetch("SELECT id,task_id,caller_binding_id,subject_id,owner_account_id,owner_organization_id,created_by_account_id,caller_number_hmac,callee_ciphertext,callee_masked,business_type,status,expires_at,claimed_call_id,revision FROM ivr.outbound_call_task WHERE caller_number_hmac=? AND status IN ('PENDING','CLAIMED') ORDER BY id LIMIT 3" + (lock ? " FOR UPDATE" : ""), hmac).map(row -> new Candidate(row.get("id", UUID.class), row.get("task_id", String.class), row.get("caller_binding_id", UUID.class), row.get("subject_id", UUID.class), row.get("owner_account_id", UUID.class), row.get("owner_organization_id", UUID.class), row.get("created_by_account_id", UUID.class), row.get("caller_number_hmac", String.class), row.get("callee_ciphertext", String.class), row.get("callee_masked", String.class), row.get("business_type", String.class), row.get("status", String.class), instant(row, "expires_at"), row.get("claimed_call_id", String.class), row.get("revision", Long.class)));
    }
    @Override public String access(Candidate task, UUID subject, UUID binding) {
        if (!binding.equals(task.bindingId())) return "CALLER_BINDING_REVOKED";
        if (!subject.equals(task.subjectId()) || !"EVIDENCE_CALL".equals(task.businessType())) return "TASK_ACCESS_REVOKED";
        var owners = dsl.fetch("SELECT id,owner_account_id,owner_organization_id,revision FROM subject_number.business_subject WHERE id=?", subject);
        if (owners.size() != 1 || !Objects.equals(task.ownerAccountId(), owners.getFirst().get("owner_account_id", UUID.class)) || !Objects.equals(task.ownerOrganizationId(), owners.getFirst().get("owner_organization_id", UUID.class))) return "TASK_ACCESS_REVOKED";
        if (task.ownerOrganizationId() != null) {
            var organization = dsl.fetch("SELECT id,status FROM organization_access.organization WHERE id=?", task.ownerOrganizationId());
            if (organization.size() != 1 || !"ACTIVE".equals(organization.getFirst().get("status", String.class))) return "ORGANIZATION_INACTIVE";
            var membership = dsl.fetch("SELECT organization_id,account_id,role,status FROM organization_access.organization_membership WHERE organization_id=? AND account_id=?", task.ownerOrganizationId(), task.creatorId());
            if (membership.size() != 1 || !"ACTIVE".equals(membership.getFirst().get("status", String.class)) || !Set.of("ADMINISTRATOR", "MEMBER", "EVIDENCE_MANAGER", "AUDITOR").contains(membership.getFirst().get("role", String.class))) return "WORKSPACE_ACCESS_REVOKED";
        } else if (!Objects.equals(task.creatorId(), task.ownerAccountId())) return "TASK_ACCESS_REVOKED";
        var accounts = new TreeSet<UUID>(Comparator.comparing(UUID::toString)); accounts.add(task.creatorId()); if (task.ownerAccountId() != null) accounts.add(task.ownerAccountId());
        for (UUID account : accounts) {
            var rows = dsl.fetch("SELECT id,status FROM customer_iam.customer_account WHERE id=?", account);
            if (rows.size() != 1 || !"ACTIVE".equals(rows.getFirst().get("status", String.class))) return "ACCOUNT_DISABLED";
        }
        return null;
    }
    @Override public boolean expire(Candidate task) {
        return dsl.execute("WITH decision AS MATERIALIZED (SELECT clock_timestamp() AS at) UPDATE ivr.outbound_call_task task SET status='EXPIRED',reason_code='TASK_EXPIRED',terminal_at=decision.at,updated_at=decision.at,revision=task.revision+1 FROM decision WHERE task.id=? AND task.revision=? AND task.status='PENDING' AND task.expires_at<=decision.at", task.id(), task.revision()) == 1;
    }
    @Override public boolean claim(Candidate task, Call call) {
        return dsl.execute("WITH decision AS MATERIALIZED (SELECT clock_timestamp() AS at) UPDATE ivr.outbound_call_task task SET status='CLAIMED',claimed_call_id=?,claimed_at=decision.at,updated_at=decision.at,revision=task.revision+1 FROM decision WHERE task.id=? AND task.revision=? AND task.caller_number_hmac=? AND task.subject_id=? AND task.caller_binding_id=? AND task.owner_account_id IS NOT DISTINCT FROM ?::uuid AND task.owner_organization_id IS NOT DISTINCT FROM ?::uuid AND task.created_by_account_id=? AND task.business_type='EVIDENCE_CALL' AND task.status='PENDING' AND task.claimed_call_id IS NULL AND task.claimed_at IS NULL AND task.expires_at>decision.at", call.callId(), task.id(), task.revision(), task.callerHmac(), task.subjectId(), task.bindingId(), task.ownerAccountId(), task.ownerOrganizationId(), task.creatorId()) == 1;
    }
    @Override public boolean link(Candidate task, Call call) {
        return dsl.execute("UPDATE ivr.call_record SET task_id=?,revision=revision+1 WHERE id=? AND call_id=? AND session_id=? AND subject_id=? AND revision=? AND task_id IS NULL AND status='ACTIVE' AND EXISTS (SELECT 1 FROM ivr.outbound_call_task WHERE id=? AND claimed_call_id=?)", task.id(), call.id(), call.callId(), call.sessionId(), call.subjectId(), call.revision(), task.id(), call.callId()) == 1;
    }
    @Override public void freeze(Stored stored) {
        dsl.execute("INSERT INTO ivr.ivr_decision(id,session_id,call_id,purpose,source_event_domain,source_event_id,request_fingerprint,action,reason_code,response_snapshot,response_payload_ciphertext,response_sha256,key_version,reservation_id,decided_at) VALUES (?,?,?,'INBOUND_RESOLVE',NULL,NULL,?,?,?,?::jsonb,?,?,?,?,?::timestamptz)", stored.id(), stored.sessionId(), stored.callId(), stored.fingerprint(), stored.action(), stored.reason(), stored.snapshot(), stored.ciphertext(), stored.sha256(), stored.keyVersion(), stored.reservationId(), OffsetDateTime.ofInstant(stored.decidedAt(), java.time.ZoneOffset.UTC));
    }
    @Override public void appendClaim(Candidate task, String callId, UUID reservation) {
        var claim = dsl.fetchSingle("SELECT claimed_at FROM ivr.outbound_call_task WHERE id=? AND claimed_call_id=?", task.id(), callId);
        var payload = new TreeMap<String, Object>(); payload.put("taskId", task.taskId()); payload.put("callId", callId); payload.put("subjectId", task.subjectId());
        payload.put("ownerAccountId", task.ownerAccountId()); payload.put("ownerOrganizationId", task.ownerOrganizationId()); payload.put("claimedAt", instant(claim, "claimed_at").toString()); payload.put("reservationId", reservation);
        String canonical = com.onecall.core.ivr.internal.customeroutboundtask.OutboundCallTaskSemantics.canonical(payload);
        dsl.fetchSingle("SELECT platform.outbox_append('IVR_EVENT',?,'OUTBOUND_CALL_TASK',?,'TASK_CLAIMED',?::jsonb,NULL,?)", "outbound_task:" + task.taskId() + ":claimed:" + callId, task.id(), canonical, com.onecall.core.ivr.internal.customeroutboundtask.OutboundCallTaskSemantics.sha256(canonical));
    }
    @Override public void audit(Stored decision, UUID serviceId, UUID traceId) {
        dsl.fetchSingle("SELECT audit.append_fact(?::timestamptz,'SERVICE',?,'IVR_INBOUND_RESOLVE','IVR_DECISION',?,?,NULL,?::jsonb,?,?)", OffsetDateTime.ofInstant(decision.decidedAt(), java.time.ZoneOffset.UTC), serviceId, decision.id(), decision.reason(), decision.snapshot(), traceId.toString(), traceId.toString());
    }
}
