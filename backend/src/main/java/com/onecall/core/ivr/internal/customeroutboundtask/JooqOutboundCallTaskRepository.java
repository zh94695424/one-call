package com.onecall.core.ivr.internal.customeroutboundtask;

import com.onecall.core.ivr.customeroutboundtask.CustomerOutboundCallTaskService.*;
import com.onecall.core.ivr.customeroutboundtask.OutboundCallTaskException;
import com.onecall.core.ivr.customeroutboundtask.OutboundCallTaskException.Code;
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

public final class JooqOutboundCallTaskRepository implements OutboundCallTaskRepository {
    static final String TASK_COLUMNS = "id,task_id,caller_binding_id,subject_id,owner_account_id,owner_organization_id,created_by_account_id,caller_number_hmac,callee_ciphertext,callee_masked,business_type,status,reason_code,ttl_seconds,expires_at,idempotency_key,request_fingerprint,claimed_call_id,claimed_at,terminal_at,created_at,updated_at,revision,cancel_idempotency_key,cancel_request_fingerprint";
    private static final String PERSONAL = "created_by_account_id=? AND owner_account_id=? AND owner_organization_id IS NULL";
    private static final String ORGANIZATION = "created_by_account_id=? AND owner_account_id IS NULL AND owner_organization_id=?";
    private final DataSource source;
    private final DSLContext dsl;
    private final String username;
    private final ThreadLocal<Connection> enlisted = new ThreadLocal<>();
    public JooqOutboundCallTaskRepository(DataSource source, DSLContext dsl, String username) {
        this.source = source; this.dsl = dsl; this.username = username;
    }
    public void validateStartup() {
        try (var connection = source.getConnection()) { validateIdentity(org.jooq.impl.DSL.using(connection, org.jooq.SQLDialect.POSTGRES), username); }
        catch (Exception failure) { throw new IllegalStateException("Outbound task runtime identity unavailable"); }
    }
    static void validateIdentity(DSLContext context, String username) {
        var identity = context.fetchSingle("SELECT session_user AS login,current_user AS role");
        if (!Objects.equals(username, identity.get("login", String.class)) || !Objects.equals(username, identity.get("role", String.class))) throw unavailable();
        var roles = context.fetch("SELECT oid,rolname,rolcanlogin,rolsuper,rolcreatedb,rolcreaterole,rolreplication,rolbypassrls,rolinherit,pg_has_role(session_user,oid,'SET') AS reachable FROM pg_catalog.pg_roles");
        var byId = new HashMap<Long, Record>();
        var setRoles = new HashSet<String>();
        Long loginId = null;
        for (var role : roles) {
            long roleId = role.get("oid", Long.class);
            byId.put(roleId, role);
            String name = role.get("rolname", String.class);
            if (username.equals(name)) {
                loginId = roleId;
                if (!Boolean.TRUE.equals(role.get("rolcanlogin", Boolean.class)) || Boolean.TRUE.equals(role.get("rolinherit", Boolean.class))) throw unavailable();
            } else if (Boolean.TRUE.equals(role.get("reachable", Boolean.class))) setRoles.add(name);
        }
        if (loginId == null || !setRoles.equals(Set.of("ivr_role", "subject_number_role", "activation_consent_role"))) throw unavailable();
        var memberships = context.fetch("SELECT roleid,member,admin_option FROM pg_catalog.pg_auth_members");
        var reached = new HashSet<Long>();
        var pending = new ArrayDeque<Long>();
        pending.add(loginId);
        while (!pending.isEmpty()) {
            Long current = pending.remove();
            if (!reached.add(current)) continue;
            var role = byId.get(current);
            if (role == null || "operations_iam_role".equals(role.get("rolname", String.class))) throw unavailable();
            for (String attribute : List.of("rolsuper", "rolcreatedb", "rolcreaterole", "rolreplication", "rolbypassrls"))
                if (Boolean.TRUE.equals(role.get(attribute, Boolean.class))) throw unavailable();
            for (var membership : memberships) if (current.equals(membership.get("member", Long.class))) {
                if (Boolean.TRUE.equals(membership.get("admin_option", Boolean.class))) throw unavailable();
                pending.add(membership.get("roleid", Long.class));
            }
        }
        var owners = context.fetch("SELECT nspowner AS owner FROM pg_catalog.pg_namespace UNION SELECT relowner AS owner FROM pg_catalog.pg_class UNION SELECT proowner AS owner FROM pg_catalog.pg_proc");
        for (var owner : owners) if (reached.contains(owner.get("owner", Long.class))) throw unavailable();
        var direct = context.fetchSingle("SELECT EXISTS (SELECT 1 FROM pg_catalog.pg_namespace object CROSS JOIN LATERAL pg_catalog.aclexplode(object.nspacl) acl WHERE acl.grantee=?::oid UNION ALL SELECT 1 FROM pg_catalog.pg_class object CROSS JOIN LATERAL pg_catalog.aclexplode(object.relacl) acl WHERE acl.grantee=?::oid UNION ALL SELECT 1 FROM pg_catalog.pg_proc object CROSS JOIN LATERAL pg_catalog.aclexplode(object.proacl) acl WHERE acl.grantee=?::oid UNION ALL SELECT 1 FROM pg_catalog.pg_attribute object CROSS JOIN LATERAL pg_catalog.aclexplode(object.attacl) acl WHERE acl.grantee=?::oid) AS direct", loginId, loginId, loginId, loginId);
        if (Boolean.TRUE.equals(direct.get("direct", Boolean.class))) throw unavailable();
    }
    @Override public Witness begin(boolean readOnly) {
        Connection connection = connection(readOnly);
        if (enlisted.get() != null) throw unavailable();
        validateIdentity(dsl, username);
        enlisted.set(connection);
        TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
            @Override public void afterCompletion(int status) { enlisted.remove(); }
        });
        dsl.execute("SET LOCAL statement_timeout='2000ms'");
        dsl.execute("SET LOCAL lock_timeout='250ms'");
        dsl.execute("SET LOCAL idle_in_transaction_session_timeout='5000ms'");
        var row = dsl.fetchSingle("SELECT session_user AS login,current_user AS role,pg_backend_pid() AS pid,txid_current() AS transaction_id");
        var witness = new Witness(row.get("login", String.class), row.get("pid", Integer.class), row.get("transaction_id", Long.class));
        dsl.execute("SET LOCAL ROLE ivr_role");
        verify(witness, "ivr_role");
        return witness;
    }
    private Connection connection(boolean readOnly) {
        if (!TransactionSynchronizationManager.isActualTransactionActive()
                || TransactionSynchronizationManager.isCurrentTransactionReadOnly() != readOnly
                || !(TransactionSynchronizationManager.getResource(source) instanceof ConnectionHolder holder)) throw unavailable();
        try {
            Connection connection = holder.getConnection();
            if (connection.getAutoCommit() || connection.isReadOnly() != readOnly
                    || connection.getTransactionIsolation() != Connection.TRANSACTION_READ_COMMITTED) throw unavailable();
            return connection;
        } catch (java.sql.SQLException failure) { throw unavailable(); }
    }
    private void verify(Witness witness, String role) {
        if (witness == null || enlisted.get() != connection(TransactionSynchronizationManager.isCurrentTransactionReadOnly())) throw unavailable();
        var row = dsl.fetchSingle("SELECT session_user AS login,current_user AS role,pg_backend_pid() AS pid,txid_current() AS transaction_id");
        if (!witness.login().equals(row.get("login", String.class)) || !role.equals(row.get("role", String.class))
                || witness.pid() != row.get("pid", Integer.class) || witness.transactionId() != row.get("transaction_id", Long.class)) throw unavailable();
    }
    @Override public void restore(Witness witness) {
        try { verify(witness, "ivr_role"); dsl.execute("SET LOCAL ROLE NONE"); verify(witness, witness.login()); }
        catch (RuntimeException failure) {
            if (TransactionSynchronizationManager.getResource(source) instanceof ConnectionHolder holder) holder.setRollbackOnly();
            throw failure;
        } finally { enlisted.remove(); }
    }
    @Override public Optional<Binding> discoverBinding(UUID bindingId) { return readBinding(bindingId); }
    @Override public Optional<Binding> readBinding(UUID bindingId) {
        var rows = dsl.fetch("SELECT id,subject_id,number_hmac,status,verified_at,revision FROM subject_number.caller_number_binding WHERE id=?", bindingId);
        if (rows.size() > 1) throw unavailable();
        return rows.isEmpty() ? Optional.empty() : Optional.of(new Binding(rows.getFirst().get("id", UUID.class), rows.getFirst().get("subject_id", UUID.class), rows.getFirst().get("number_hmac", String.class), rows.getFirst().get("status", String.class), rows.getFirst().get("verified_at") != null));
    }
    @Override public Optional<Subject> readSubject(UUID subjectId) {
        var rows = dsl.fetch("SELECT id,owner_account_id,owner_organization_id,revision FROM subject_number.business_subject WHERE id=?", subjectId);
        if (rows.size() > 1) throw unavailable();
        return rows.isEmpty() ? Optional.empty() : Optional.of(new Subject(rows.getFirst().get("id", UUID.class), rows.getFirst().get("owner_account_id", UUID.class), rows.getFirst().get("owner_organization_id", UUID.class)));
    }
    @Override public Optional<Task> discoverTask(String taskId, Caller caller) {
        return single(dsl.fetch("SELECT " + TASK_COLUMNS + " FROM ivr.outbound_call_task WHERE task_id=? AND " + (caller.organizationId() == null ? PERSONAL : ORGANIZATION), taskId, caller.accountId(), caller.organizationId() == null ? caller.accountId() : caller.organizationId()));
    }
    private void advisory(String key) { dsl.fetchSingle("SELECT pg_advisory_xact_lock(pg_catalog.hashtextextended(?,0))", key); }
    @Override public void lockCaller(String hmac) { if (hmac == null || !hmac.matches("[0-9a-f]{64}")) throw unavailable(); advisory("ivr.caller:" + hmac); }
    @Override public void lockNumber(String hmac) { advisory("subject_number.number:" + hmac); }
    @Override public void lockSubject(UUID subjectId) { advisory("subject_number.subject:" + subjectId); }
    @Override public void authorizeWorkspace(Caller caller) {
        boolean allowed = true;
        if (caller.organizationId() != null) {
            advisory("organization_access.organization:" + caller.organizationId());
            var organization = dsl.fetch("SELECT id,status FROM organization_access.organization WHERE id=?", caller.organizationId());
            allowed = organization.size() == 1 && "ACTIVE".equals(organization.getFirst().get("status", String.class));
            advisory("organization_access.membership:" + caller.organizationId() + ":" + caller.accountId());
            var memberships = dsl.fetch("SELECT organization_id,account_id,role,status FROM organization_access.organization_membership WHERE organization_id=? AND account_id=? AND status<>'REVOKED'", caller.organizationId(), caller.accountId());
            allowed &= memberships.size() == 1 && "ACTIVE".equals(memberships.getFirst().get("status", String.class))
                    && Set.of("ADMINISTRATOR", "MEMBER", "EVIDENCE_MANAGER", "AUDITOR").contains(memberships.getFirst().get("role", String.class));
        }
        advisory("customer_iam.account:" + caller.accountId());
        var accounts = dsl.fetch("SELECT id,status FROM customer_iam.customer_account WHERE id=?", caller.accountId());
        allowed &= accounts.size() == 1 && "ACTIVE".equals(accounts.getFirst().get("status", String.class));
        if (!allowed) throw new OutboundCallTaskException(Code.FORBIDDEN);
    }
    @Override public Optional<Task> findCreateIdentity(Caller caller, String key) {
        return single(dsl.fetch("SELECT " + TASK_COLUMNS + " FROM ivr.outbound_call_task WHERE created_by_account_id=? AND idempotency_key=?", caller.accountId(), key));
    }
    @Override public List<Task> findLive(String hmac, UUID subjectId) {
        return dsl.fetch("SELECT " + TASK_COLUMNS + " FROM ivr.outbound_call_task WHERE (caller_number_hmac=? OR subject_id=?) AND status IN ('PENDING','CLAIMED') ORDER BY id", hmac, subjectId).stream().map(JooqOutboundCallTaskRepository::task).toList();
    }
    @Override public Optional<Task> lockTask(Task candidate) {
        return single(dsl.fetch("SELECT " + TASK_COLUMNS + " FROM ivr.outbound_call_task WHERE id=? AND task_id=? AND caller_number_hmac=? AND subject_id=? FOR UPDATE",
                candidate.id(), candidate.taskId(), candidate.hmac(), candidate.subjectId()));
    }
    @Override public Optional<Task> readLockedTask(Task candidate) {
        return single(dsl.fetch("SELECT " + TASK_COLUMNS + " FROM ivr.outbound_call_task WHERE id=? AND task_id=? AND caller_number_hmac=? AND subject_id=?",
                candidate.id(), candidate.taskId(), candidate.hmac(), candidate.subjectId()));
    }
    @Override public Optional<Task> expirePending(Task candidate) {
        return single(dsl.fetch("WITH decision AS MATERIALIZED (SELECT clock_timestamp() AS at) UPDATE ivr.outbound_call_task task SET status='EXPIRED',reason_code='TASK_EXPIRED',terminal_at=decision.at,updated_at=decision.at,revision=task.revision+1 FROM decision WHERE task.id=? AND task.task_id=? AND task.caller_number_hmac=? AND task.subject_id=? AND task.revision=? AND task.status='PENDING' AND task.expires_at<=decision.at RETURNING " + TASK_COLUMNS,
                candidate.id(), candidate.taskId(), candidate.hmac(), candidate.subjectId(), candidate.revision()));
    }
    @Override public Optional<Task> replacePending(Task candidate, Caller caller) {
        String scope = caller.organizationId() == null ? "task.owner_account_id=? AND task.owner_organization_id IS NULL" : "task.owner_account_id IS NULL AND task.owner_organization_id=?";
        return single(dsl.fetch("WITH decision AS MATERIALIZED (SELECT clock_timestamp() AS at) UPDATE ivr.outbound_call_task task SET status='REPLACED',reason_code='TASK_REPLACED',terminal_at=decision.at,updated_at=decision.at,revision=task.revision+1 FROM decision WHERE task.id=? AND task.task_id=? AND task.created_by_account_id=? AND " + scope + " AND task.caller_binding_id=? AND task.subject_id=? AND task.caller_number_hmac=? AND task.business_type='EVIDENCE_CALL' AND task.status='PENDING' AND task.expires_at>decision.at AND task.revision=? RETURNING " + TASK_COLUMNS,
                candidate.id(), candidate.taskId(), caller.accountId(), caller.organizationId() == null ? caller.accountId() : caller.organizationId(), candidate.bindingId(), candidate.subjectId(), candidate.hmac(), candidate.revision()));
    }
    @Override public Optional<CancelIdentity> findCancelIdentity(Caller caller, String key) {
        var rows = dsl.fetch("SELECT id,task_id,cancel_request_fingerprint FROM ivr.outbound_call_task WHERE created_by_account_id=? AND cancel_idempotency_key=?", caller.accountId(), key);
        if (rows.size() > 1) throw unavailable();
        if (rows.isEmpty()) return Optional.empty();
        var row = rows.getFirst();
        return Optional.of(new CancelIdentity(row.get("id", UUID.class), row.get("task_id", String.class), row.get("cancel_request_fingerprint", String.class)));
    }
    @Override public Optional<Task> lockTask(Task candidate, Caller caller) {
        return single(dsl.fetch("SELECT " + TASK_COLUMNS + " FROM ivr.outbound_call_task WHERE id=? AND task_id=? AND " + (caller.organizationId() == null ? PERSONAL : ORGANIZATION) + " FOR UPDATE",
                candidate.id(), candidate.taskId(), caller.accountId(), caller.organizationId() == null ? caller.accountId() : caller.organizationId()));
    }
    @Override public Optional<Task> expirePending(Task candidate, Caller caller) {
        String scope = caller.organizationId() == null ? "task.owner_account_id=? AND task.owner_organization_id IS NULL" : "task.owner_account_id IS NULL AND task.owner_organization_id=?";
        return single(dsl.fetch("WITH decision AS MATERIALIZED (SELECT clock_timestamp() AS at) UPDATE ivr.outbound_call_task task SET status='EXPIRED',reason_code='TASK_EXPIRED',terminal_at=decision.at,updated_at=decision.at,revision=task.revision+1 FROM decision WHERE task.id=? AND task.task_id=? AND task.created_by_account_id=? AND " + scope + " AND task.caller_number_hmac=? AND task.subject_id=? AND task.revision=? AND task.status='PENDING' AND task.expires_at<=decision.at RETURNING " + TASK_COLUMNS,
                candidate.id(), candidate.taskId(), caller.accountId(), caller.organizationId() == null ? caller.accountId() : caller.organizationId(), candidate.hmac(), candidate.subjectId(), candidate.revision()));
    }
    @Override public Optional<Task> cancelPending(Task candidate, Caller caller, String key, String fingerprint) {
        String scope = caller.organizationId() == null ? "task.owner_account_id=? AND task.owner_organization_id IS NULL" : "task.owner_account_id IS NULL AND task.owner_organization_id=?";
        return single(dsl.fetch("WITH decision AS MATERIALIZED (SELECT clock_timestamp() AS at) UPDATE ivr.outbound_call_task task SET status='CANCELLED',reason_code='TASK_CANCELLED',terminal_at=decision.at,updated_at=decision.at,revision=task.revision+1,cancel_idempotency_key=?,cancel_request_fingerprint=? FROM decision WHERE task.id=? AND task.task_id=? AND task.created_by_account_id=? AND " + scope + " AND task.caller_number_hmac=? AND task.subject_id=? AND task.status='PENDING' AND task.expires_at>decision.at AND task.revision=? AND task.cancel_idempotency_key IS NULL AND task.cancel_request_fingerprint IS NULL RETURNING " + TASK_COLUMNS,
                key, fingerprint, candidate.id(), candidate.taskId(), caller.accountId(), caller.organizationId() == null ? caller.accountId() : caller.organizationId(), candidate.hmac(), candidate.subjectId(), candidate.revision()));
    }
    @Override public void appendCancelled(Task task) {
        var payload = new TreeMap<String, Object>();
        payload.put("taskId", task.taskId()); payload.put("subjectId", task.subjectId().toString());
        payload.put("ownerAccountId", task.ownerAccountId()); payload.put("ownerOrganizationId", task.ownerOrganizationId());
        payload.put("reasonCode", "TASK_CANCELLED"); payload.put("terminalAt", task.terminalAt().toString());
        String canonical = OutboundCallTaskSemantics.canonical(payload);
        dsl.fetchSingle("SELECT platform.outbox_append('IVR_EVENT',?,'OUTBOUND_CALL_TASK',?,?,?::jsonb,NULL,?)",
                "outbound_task:" + task.taskId() + ":cancelled", task.id(), "TASK_CANCELLED", canonical, OutboundCallTaskSemantics.sha256(canonical));
    }
    @Override public boolean findCompetingCall(String hmac, UUID subjectId) {
        return !dsl.fetch("SELECT id,call_id,status FROM ivr.call_record WHERE (caller_number_hmac=? OR subject_id=?) AND status IN ('ACTIVE','UNKNOWN')", hmac, subjectId).isEmpty();
    }
    @Override public Instant databaseTime() { return instant(dsl.fetchSingle("SELECT clock_timestamp() AS at"), "at"); }
    @Override public Task insertPending(CreateCommand command, Caller caller, Binding binding, String fingerprint, String envelope, String mask) {
        return insertPending(command, caller, binding, fingerprint, envelope, mask, null);
    }
    @Override public Task insertPending(CreateCommand command, Caller caller, Binding binding, String fingerprint, String envelope, String mask, Instant decision) {
        UUID identity = UUID.randomUUID();
        var parameters = new ArrayList<Object>();
        if (decision != null) parameters.add(OffsetDateTime.ofInstant(decision, java.time.ZoneOffset.UTC));
        Collections.addAll(parameters, identity, identity.toString(), binding.id(), binding.subjectId(), caller.organizationId() == null ? caller.accountId() : null,
                caller.organizationId(), caller.accountId(), binding.hmac(), envelope, mask, command.idempotencyKey(), fingerprint);
        var rows = dsl.fetch("WITH decision AS MATERIALIZED (SELECT " + (decision == null ? "clock_timestamp()" : "?::timestamptz") + " AS at) INSERT INTO ivr.outbound_call_task (" + TASK_COLUMNS + ") SELECT ?,?,?,?,?,?,?,?,?,?,'EVIDENCE_CALL','PENDING',NULL,30,decision.at+interval '30 seconds',?,?,NULL,NULL,NULL,decision.at,decision.at,1,NULL,NULL FROM decision RETURNING " + TASK_COLUMNS,
                parameters.toArray());
        return single(rows).orElseThrow(JooqOutboundCallTaskRepository::unavailable);
    }
    @Override public void appendCreated(Task task) {
        var payload = new TreeMap<String, Object>();
        payload.put("taskId", task.taskId()); payload.put("callerBindingId", task.bindingId().toString());
        payload.put("subjectId", task.subjectId().toString()); payload.put("ownerAccountId", task.ownerAccountId());
        payload.put("ownerOrganizationId", task.ownerOrganizationId()); payload.put("createdByAccountId", task.creator().toString());
        payload.put("businessType", task.businessType()); payload.put("expiresAt", task.expiresAt().toString()); payload.put("createdAt", task.createdAt().toString());
        String canonical = OutboundCallTaskSemantics.canonical(payload);
        dsl.fetchSingle("SELECT platform.outbox_append('IVR_EVENT',?,'OUTBOUND_CALL_TASK',?,?,?::jsonb,NULL,?)", "outbound_task:" + task.taskId() + ":created", task.id(), "TASK_CREATED", canonical, OutboundCallTaskSemantics.sha256(canonical));
    }
    @Override public void appendReplaced(Task oldTask, Task newTask) {
        var payload = new TreeMap<String, Object>();
        payload.put("taskId", oldTask.taskId()); payload.put("newTaskId", newTask.taskId());
        payload.put("subjectId", oldTask.subjectId().toString()); payload.put("ownerAccountId", oldTask.ownerAccountId());
        payload.put("ownerOrganizationId", oldTask.ownerOrganizationId()); payload.put("reasonCode", "TASK_REPLACED");
        payload.put("terminalAt", oldTask.terminalAt().toString());
        String canonical = OutboundCallTaskSemantics.canonical(payload);
        dsl.fetchSingle("SELECT platform.outbox_append('IVR_EVENT',?,'OUTBOUND_CALL_TASK',?,?,?::jsonb,NULL,?)",
                "outbound_task:" + oldTask.taskId() + ":replaced:" + newTask.taskId(), oldTask.id(), "TASK_REPLACED", canonical, OutboundCallTaskSemantics.sha256(canonical));
    }
    private static Optional<Task> single(org.jooq.Result<? extends Record> rows) {
        if (rows.size() > 1) throw unavailable();
        return rows.isEmpty() ? Optional.empty() : Optional.of(task(rows.getFirst()));
    }
    private static Task task(Record row) {
        return new Task(row.get("id", UUID.class), row.get("task_id", String.class), row.get("caller_binding_id", UUID.class), row.get("subject_id", UUID.class), row.get("owner_account_id", UUID.class), row.get("owner_organization_id", UUID.class), row.get("created_by_account_id", UUID.class), row.get("caller_number_hmac", String.class), row.get("callee_masked", String.class), row.get("business_type", String.class), row.get("status", String.class), row.get("reason_code", String.class), row.get("ttl_seconds", Integer.class), instant(row, "expires_at"), row.get("idempotency_key", String.class), row.get("request_fingerprint", String.class), instant(row, "created_at"), row.get("revision", Long.class), row.get("terminal_at", OffsetDateTime.class) == null ? null : instant(row, "terminal_at"), row.get("cancel_idempotency_key", String.class), row.get("cancel_request_fingerprint", String.class));
    }
    private static Instant instant(Record row, String column) { return row.get(column, OffsetDateTime.class).toInstant(); }
    private static OutboundCallTaskException unavailable() { return new OutboundCallTaskException(Code.SERVICE_UNAVAILABLE); }
}
