# PA46 — Operations Audit Access-Event Foundation — Implementation Plan

- Work unit: `PA46-operations-audit-access-event-foundation`
- Gate: `plan` (this artifact stops before `plan review`)
- Type: architecture-sensitive PostgreSQL persistence/migration + application transaction-boundary feature
- Branch: `codex/pa46-operations-audit-access-event-foundation`
- Binding scope source: `docs/gateflow/project-execution-control.md` — "Active resume checkpoint - PA46", goal confirmation accepted 2026-11-30 (lines 13–141).
- Author route: `qwen4max` planning task `pa46-audit-access-event-plan-qwen4max-20261130-01`.
- Allowed write for this gate: exactly this one new file. No source, test, migration, OpenAPI, CI, POM, README, Control, or review artifact is modified by the planning gate.

> Status legend used throughout: **PROVEN** = behavior already established by current code/migrations/tests cited inline; **PLANNED** = behavior this plan proposes to implement and prove. Nothing below claims production readiness.

---

## 1. Goal, motivation, success signal (binding, restated)

### 1.1 Goal
Persist exactly the two frozen audit-read security outcomes `AUDIT_READ` and `AUDIT_READ_DENIED` through an access-event path that does **not** recursively call `audit.append_fact`, and integrate that persistence into the existing `GET /api/v1/operations/audit` success/denial flow while preserving the PA45 API/read behavior and A2 null-projection semantics (Control lines 33–39).

### 1.2 Motivation
`docs/17-production-security-design-spec.md:643` fixes the audit truth source as `audit.audit_fact`, requires successful employee audit reads to write an `AUDIT_READ` access event and rejected reads to write an `AUDIT_READ_DENIED` access event, and forbids both from recursively calling `audit.append_fact`. `docs/17:259` and the audit map rows `docs/17:668–669` freeze exactly two `access_event` persistence rows (`AUDIT_READ` actor `EMPLOYEE` object `AUDIT`; `AUDIT_READ_DENIED` actor `SERVICE/EMPLOYEE` object `AUDIT`) plus 37 `append_fact` rows. PA45 deliberately shipped zero-write and deferred this conformance (PA45 implementation artifact R4, `docs/gateflow/pa45-operations-audit-read-foundation-implementation.md:138,152`). PA46 closes that deferral for these two events only.

### 1.3 Success signals (binding, Control lines 53–62)
1. Exactly `AUDIT_READ` and `AUDIT_READ_DENIED` are admitted, with exact action/actor/object and reason/outcome constraints enforced by database rules; no arbitrary action codes.
2. Successful employee audit reads create one stable access event; rejected audit reads create the frozen denial event with the approved non-sensitive failure classification, without changing the existing HTTP/error wire contract.
3. Exact replay yields one logical event and no duplicate; changed content for the same identity is a stable conflict; transaction/failure injection leaves neither a partial event nor a falsely delivered success.
4. PostgreSQL 16 tests prove append-only behavior, constraints, least privilege, exact grants/ACL, role restoration, idempotency/conflict, atomicity, and non-recursion into `audit.audit_fact`.
5. Existing PA45 contract, cursor/pagination, authority precedence, A2 null semantics, and all V001–V020 bytes remain unchanged, with explicit tests for unexpected writes and denial paths.

### 1.4 Non-goals / scope boundary (binding, Control lines 63–74)
- No `SECURITY_SENSITIVE_READ` or `SECURITY_REDACTION_BLOCKED` persistence.
- No R12 `occurred_at` storage-constraint remediation (no range/precision CHECK added to any table).
- No independent ACL hardening/fix; the only ACL change is the intrinsic, minimal, explicitly enumerated grant required for these two events (§4).
- No audit-fact schema redesign, historical backfill, snapshot repair, read-model/cache, UI, filters, export, live-tail.
- No changes to V001–V020 (byte-identical), unrelated roles/grants, unrelated endpoints, or production-readiness claim. A new migration is additive.
- The later independent ACL/database and security remediation units retain their original ownership.
- No new role, no new role-graph SET/membership edge, no new named Modulith interface, no new HTTP endpoint, no OpenAPI change.

---

## 2. First-principles judgment and direct code evidence

### 2.1 What exists today (PROVEN)
- `audit.audit_fact` is created under `SET LOCAL ROLE audit_owner` with an append-only row trigger and a SECURITY DEFINER append function; `audit_reader_role` has SELECT only; six runtime roles have EXECUTE on `audit.append_fact` (`backend/src/main/resources/db/migration/V001__platform_schemas_roles_idempotency_outbox_audit.sql:394,425,435,439,528–534`). There is **no** generic `platform.access_event` table and **no** audit access-event table anywhere in V001–V020 (Control lines 92–95; verified by reading all 20 migrations).
- `sharing.share_access_event` is sharing-owned, scoped to `event_domain='SHARE_ACCESS'` with FKs into sharing tables (`docs/14-production-data-model-and-flyway-schema-spec.md:491,2457–2498`; `V009__sharing.sql`). It cannot be commandeered for audit events (Control line 95). PA46 therefore designs a new audit-owned table, not a reuse.
- The PA45 read service executes the read inside a **read-only** `REPEATABLE_READ` `REQUIRES_NEW` transaction on a guarded read pool, switching `operations_iam_role → audit_reader_role → operations_iam_role → NONE` (`DefaultOperationsAuditReadService.java:48–110`; `OperationsReadContext.java:28–68`; `OperationsSubjectReadPersistenceConfiguration.java:86–112`). The reader adapter `JooqOperationsAuditReader.java:69–83` only SELECTs `audit.audit_fact` under `Role.AUDIT`. This path is provably zero-write today (PA45 container ITs assert whole-DB inventory unchanged, e.g. `OperationsAuditFactsReadIT.java:23–27,199–218,296–304,353–358`).
- A **read-write** transaction template already exists on the *same* guarded pool for the catalog-sale command: `operationsSubjectReadCatalogSaleTransactionManager` (`setEnforceReadOnly(false)`) + `operationsSubjectReadCatalogSaleTransactionTemplate` (`REQUIRES_NEW`, `READ_COMMITTED`, `readOnly=false`, timeout 5) (`OperationsSubjectReadPersistenceConfiguration.java:114–141`). The catalog command writes domain rows + `audit.append_fact` + outbox under explicit `SET LOCAL ROLE catalog_order_role` with identity witness and `SET LOCAL ROLE NONE` restoration (`JooqCatalogSaleLifecycleRepository.java:35–73,180–188`). This is the exact, accepted precedent for a write transaction that does not broaden the read-only reader transaction.
- The login `pa36_operations` already has a SET-only edge to `operations_iam_role` (one of exactly 8 SET edges / 12 membership edges; `OperationsAuditReadRoleLeastPrivilegeIT.java:29–33`; PA25 script `backend/ops/postgresql/pa25-runtime-identities.sql:4085,4322`). `operations_iam_role` already has USAGE on schema `audit` (`V001:532`). Therefore **no new role and no new SET edge** are needed to call a new audit function under `operations_iam_role`.
- Request identity: `OperationsBoundaryFilter` generates one `UUID.randomUUID()` trace per request and stores it as a request attribute (`OperationsBoundaryFilter.java:21,43–44`); the same trace is emitted in every problem response (`OperationsProblemWriter.java`). The controller currently does not pass it to the service (`OperationsAuditReadController.java:37–40`).
- Authority precedence (PROVEN, must be preserved): `enter → authority(caller) → parse/read` (`DefaultOperationsAuditReadService.java:85–91,111–125`). `UNAUTHENTICATED` is thrown for wrong audience (`:113`) or missing employee row (`:115`); `FORBIDDEN` for a verified-but-DISABLED employee (`:122`); `VALIDATION_FAILED` from request parse (`OperationsAuditReadRequest.java:76`); `CURSOR_INVALID`/`CURSOR_FILTER_MISMATCH` from the codec (`OperationsAuditCursorCodec.java:86,102`). Wire mapping: 400/401/403/422/503/500 (`OperationsProblemWriter.java:38–44`).
- Idempotency/conflict precedent: `platform.outbox_append` uses `INSERT … ON CONFLICT … DO NOTHING RETURNING`, then `SELECT … FOR UPDATE`, fingerprint-equal → return first id, else raise conflict (`V001:285,344–372`). PA46 mirrors this exact pattern for the access-event append.

### 2.2 First-principles conclusion
The confirmed goal is implementable with a single additive audit-owned append-only table + one SECURITY DEFINER append function + one intrinsic EXECUTE grant to the existing `operations_iam_role`, called from a new dedicated read-write transaction that runs **after** the unchanged read-only read transaction, using the existing catalog-sale write precedent. No policy or schema decision is left to the user: Control explicitly delegates the denial-classification and write-point enumeration to this plan (Control lines 113–124), and every choice below is derived from cited code/docs. There is **no blocking open question** (§11).

### 2.3 Why this is minimal / not over-designed / no goal drift
- One table, one function, one grant, one migration; reuse of the existing `audit.reject_row_mutation()` trigger function and the existing `operations_iam_role`/SET edge/pool. No new role, edge, named interface, endpoint, index beyond PK+UNIQUE, read model, or default privilege.
- The read path, cursor codec, A2 projection, authority precedence, and OpenAPI are untouched. The only production-code edits are those required to emit the two events (§6).
- Every design decision and test in §§4–10 maps to a binding goal/success signal (§12). Risks discovered outside the goal are recorded only as residuals/open questions (§11), never as new work.

---

## 3. Persistence model and public interface (PLANNED)

### 3.1 New migration
- Exact file: `backend/src/main/resources/db/migration/V021__audit_access_event.sql`.
- Number justification: V020 is the current highest (`V020__customer_order_read_privileges.sql`); the next additive version is `021`. Name follows the frozen `Vnnn__snake_case.sql` convention. V001–V020 remain byte-identical (success signal 5; proven by the byte-identity guards in §9.4).
- The migration is idempotent-safe to replay only in the Flyway sense (applied once); it is **not** written to be re-runnable as raw SQL against an already-provisioned schema (no `IF NOT EXISTS`), matching V001–V020 style. The PA25 `check` mode and the upgrade ITs prove the exact post-state.

### 3.2 Exact schema/table/columns
Schema `audit`, owner `audit_owner` (created under `SET LOCAL ROLE audit_owner`, matching `V001:392–394`). Table `audit.audit_access_event`:

| column | type | null | default | notes |
| --- | --- | --- | --- | --- |
| `id` | `uuid` | NO | none (function supplies `gen_random_uuid()`) | PK `pk_audit_access_event` |
| `trace_id` | `uuid` | NO | none | deterministic per-request identity; UNIQUE `uq_audit_access_event_trace` |
| `occurred_at` | `timestamptz` | NO | none | captured once per request, microsecond-truncated; **no** range/precision CHECK (R12 excluded) |
| `action_code` | `text` | NO | none | CHECK exactly `AUDIT_READ`/`AUDIT_READ_DENIED` |
| `actor_type` | `text` | NO | none | CHECK exactly `EMPLOYEE`/`SERVICE` |
| `actor_id` | `uuid` | YES | none | null only for `SERVICE` denial; lifecycle CHECK binds it |
| `object_type` | `text` | NO | none | CHECK constant `AUDIT` |
| `reason_code` | `text` | YES | none | null for success; frozen denial classification otherwise |
| `request_fingerprint` | `text` | NO | none | CHECK `~ '^[0-9a-f]{64}$'`; content binding for conflict detection |

Exact DDL (PLANNED, full content of the table/trigger/function/grant portion):

```sql
SET LOCAL ROLE audit_owner;

CREATE TABLE audit.audit_access_event (
    id uuid NOT NULL,
    trace_id uuid NOT NULL,
    occurred_at timestamptz NOT NULL,
    action_code text NOT NULL,
    actor_type text NOT NULL,
    actor_id uuid,
    object_type text NOT NULL,
    reason_code text,
    request_fingerprint text NOT NULL,
    CONSTRAINT pk_audit_access_event PRIMARY KEY (id),
    CONSTRAINT uq_audit_access_event_trace UNIQUE (trace_id),
    CONSTRAINT ck_audit_access_event_action CHECK (action_code IN ('AUDIT_READ','AUDIT_READ_DENIED')),
    CONSTRAINT ck_audit_access_event_actor_type CHECK (actor_type IN ('EMPLOYEE','SERVICE')),
    CONSTRAINT ck_audit_access_event_object_type CHECK (object_type = 'AUDIT'),
    CONSTRAINT ck_audit_access_event_reason CHECK (reason_code IS NULL OR reason_code IN ('UNAUTHENTICATED','FORBIDDEN','VALIDATION_FAILED','CURSOR_INVALID','CURSOR_FILTER_MISMATCH')),
    CONSTRAINT ck_audit_access_event_fingerprint CHECK (request_fingerprint ~ '^[0-9a-f]{64}$'),
    CONSTRAINT ck_audit_access_event_lifecycle CHECK (
        (action_code = 'AUDIT_READ' AND actor_type = 'EMPLOYEE' AND actor_id IS NOT NULL AND reason_code IS NULL)
        OR (action_code = 'AUDIT_READ_DENIED' AND reason_code = 'UNAUTHENTICATED' AND actor_type = 'SERVICE' AND actor_id IS NULL)
        OR (action_code = 'AUDIT_READ_DENIED' AND reason_code IN ('FORBIDDEN','VALIDATION_FAILED','CURSOR_INVALID','CURSOR_FILTER_MISMATCH') AND actor_type = 'EMPLOYEE' AND actor_id IS NOT NULL)
    )
);

CREATE TRIGGER trg_audit_access_event_immutable
BEFORE UPDATE OR DELETE ON audit.audit_access_event
FOR EACH ROW EXECUTE FUNCTION audit.reject_row_mutation();

CREATE TRIGGER trg_audit_access_event_no_truncate
BEFORE TRUNCATE ON audit.audit_access_event
FOR EACH STATEMENT EXECUTE FUNCTION audit.reject_row_mutation();
```

- Append-only strategy: reuse the existing `audit.reject_row_mutation()` (`V001:425–433`, SECURITY INVOKER, `search_path=audit, pg_temp`, PUBLIC revoked, already in the PA25 routine manifest). It only `RAISE EXCEPTION 'AUDIT_APPEND_ONLY' USING ERRCODE='P0001'`, so it is valid for both row triggers (UPDATE/DELETE) and the statement-level TRUNCATE trigger. Reuse avoids creating a second trigger function (minimal routine surface). The row trigger mirrors `trg_audit_fact_immutable` (`V001:435–437`); the TRUNCATE trigger is **added** because the binding requires TRUNCATE rejection and `audit.audit_fact` itself has no TRUNCATE trigger (PROVEN: `V001:435–437` is UPDATE/DELETE only). Privilege backstop: no runtime role has any DML grant on the table (§4), so UPDATE/DELETE/TRUNCATE are denied by privilege (42501) for runtime roles and by trigger (P0001) even for the owner.
- No FK: `actor_id` intentionally has no FK to `operations_iam.employee_account`, mirroring `audit.audit_fact.actor_id` (PROVEN: `V001:394–418` has no FK). Justification: append-only audit rows must not be blocked or cascaded by domain-row lifecycle; cross-schema FK would add a `REFERENCES` privilege dependency and a deletion coupling the audit design avoids. `SERVICE` denials carry null `actor_id` by design.
- No secondary indexes: the only access path in scope is the append function's `ON CONFLICT (trace_id)`/`SELECT … WHERE trace_id` (uses the UNIQUE constraint) and the PK. There is no read/query endpoint for access events in this work unit (non-goal), so actor/time indexes would be unneeded design.

### 3.3 Append function — exact signature and body
```sql
CREATE FUNCTION audit.append_access_event(
    p_trace_id uuid,
    p_occurred_at timestamptz,
    p_action_code text,
    p_actor_type text,
    p_actor_id uuid,
    p_reason_code text,
    p_request_fingerprint text
) RETURNS uuid
LANGUAGE plpgsql
SECURITY DEFINER
SET search_path = audit, pg_temp
AS $fn$
#variable_conflict use_column
DECLARE
    v_id uuid;
    v_fingerprint text;
BEGIN
    IF p_trace_id IS NULL
        OR p_occurred_at IS NULL
        OR p_action_code IS NULL OR p_action_code NOT IN ('AUDIT_READ','AUDIT_READ_DENIED')
        OR p_actor_type IS NULL OR p_actor_type NOT IN ('EMPLOYEE','SERVICE')
        OR p_request_fingerprint IS NULL OR p_request_fingerprint !~ '^[0-9a-f]{64}$'
        OR (p_reason_code IS NOT NULL AND p_reason_code NOT IN ('UNAUTHENTICATED','FORBIDDEN','VALIDATION_FAILED','CURSOR_INVALID','CURSOR_FILTER_MISMATCH'))
        OR (p_action_code = 'AUDIT_READ' AND (p_actor_type <> 'EMPLOYEE' OR p_actor_id IS NULL OR p_reason_code IS NOT NULL))
        OR (p_action_code = 'AUDIT_READ_DENIED' AND p_reason_code IS NULL)
        OR (p_action_code = 'AUDIT_READ_DENIED' AND p_reason_code = 'UNAUTHENTICATED' AND (p_actor_type <> 'SERVICE' OR p_actor_id IS NOT NULL))
        OR (p_action_code = 'AUDIT_READ_DENIED' AND p_reason_code IN ('FORBIDDEN','VALIDATION_FAILED','CURSOR_INVALID','CURSOR_FILTER_MISMATCH') AND (p_actor_type <> 'EMPLOYEE' OR p_actor_id IS NULL))
        OR (p_actor_type = 'SERVICE' AND p_actor_id IS NOT NULL) THEN
        RAISE EXCEPTION 'AUDIT_ACCESS_ARGUMENT_INVALID' USING ERRCODE = 'P0001';
    END IF;

    INSERT INTO audit.audit_access_event AS e
        (id, trace_id, occurred_at, action_code, actor_type, actor_id, object_type, reason_code, request_fingerprint)
    VALUES
        (pg_catalog.gen_random_uuid(), p_trace_id, p_occurred_at, p_action_code, p_actor_type, p_actor_id, 'AUDIT', p_reason_code, p_request_fingerprint)
    ON CONFLICT (trace_id) DO NOTHING
    RETURNING e.id INTO v_id;

    IF FOUND THEN
        RETURN v_id;
    END IF;

    SELECT e.id, e.request_fingerprint
    INTO v_id, v_fingerprint
    FROM audit.audit_access_event AS e
    WHERE e.trace_id = p_trace_id
    FOR UPDATE;

    IF NOT FOUND THEN
        RAISE EXCEPTION 'AUDIT_ACCESS_EVENT_CONFLICT' USING ERRCODE = 'P0001';
    END IF;

    IF v_fingerprint = p_request_fingerprint THEN
        RETURN v_id;
    END IF;

    RAISE EXCEPTION 'AUDIT_ACCESS_EVENT_CONFLICT' USING ERRCODE = 'P0001';
END;
$fn$;

REVOKE ALL ON TABLE audit.audit_access_event FROM PUBLIC;
REVOKE ALL ON FUNCTION audit.append_access_event(uuid, timestamptz, text, text, uuid, text, text) FROM PUBLIC;
GRANT EXECUTE ON FUNCTION audit.append_access_event(uuid, timestamptz, text, text, uuid, text, text) TO operations_iam_role;

RESET ROLE;
```

- `SECURITY DEFINER` is **required**: no runtime role gets direct INSERT/SELECT/UPDATE/DELETE on the table; the function (owner `audit_owner`) is the sole write interface, exactly like `audit.append_fact` (`V001:453`) and `platform.outbox_append` (`V001:296`). `SET search_path = audit, pg_temp` pins resolution (matches the frozen routine-config convention asserted by PA25 `expected_routines`, `pa25-runtime-identities.sql:3696,3715–3725`).
- Non-recursion (binding): the body touches only `audit.audit_access_event`; it never calls `audit.append_fact` and never inserts into `audit.audit_fact`. Proven by container test (§9.3) and by the production-source boundary guard forbidding the string `append_fact` in the new adapter (§9.4).
- `object_type` is a function-supplied constant `'AUDIT'` (not a parameter), so callers cannot vary the object domain.
- The `SELECT … FOR UPDATE` runs as `audit_owner` inside the definer; row locks do not fire the immutable trigger (PROVEN pattern: `platform.outbox_append` `V001:357–361`). It serializes concurrent same-identity appends so replay/conflict is deterministic.

### 3.4 Public application boundary
- New named-interface port (in the existing `operations_iam::operations-subject-read` named interface, no new named interface):
  `backend/src/main/java/com/onecall/core/operations_iam/subjectread/OperationsAuditAccessEventPort.java`
  ```java
  public interface OperationsAuditAccessEventPort {
      record AccessEvent(UUID traceId, Instant occurredAt, String actionCode,
              String actorType, UUID actorId, String reasonCode) {
          @Override public String toString() { return "AccessEvent[REDACTED]"; }
      }
      UUID append(AccessEvent event);
  }
  ```
  The record carries the immutable identity/content inputs; the fingerprint is derived deterministically by the adapter (§5.2), not supplied by callers. `toString()` is redacted to avoid the R14-class stringification leak.
- Owner adapter (in `operations_audit`, the audit owner module):
  `backend/src/main/java/com/onecall/core/operations_audit/internal/operationsread/JooqOperationsAuditAccessEventAppender.java` — `@Component("operationsAuditAccessEventAppender")`, `@Profile("persistence")`, `@ConditionalOnProperty(prefix="onecall.operations-subject-read", name="enabled", havingValue="true")`, `@Lazy`, implementing `OperationsAuditAccessEventPort`. It owns the write transaction (§6.2), the role witness/restoration, the canonical fingerprint, and the single `SELECT audit.append_access_event(...)` call. It mirrors `JooqCatalogSaleLifecycleRepository`'s witness discipline but is scoped to one append.
- The service orchestrates via `ObjectProvider<OperationsAuditAccessEventPort>` (same wiring style as the existing `ObjectProvider<AuditReader>`, `OperationsAuditReadConfiguration.java:28`).

---

## 4. Exact ACL / role / grant / default-privilege design (PLANNED unless marked PROVEN)

### 4.1 Roles and graph — unchanged (PROVEN preserved)
- No `CREATE ROLE`, no `GRANT role TO role`, no new SET/membership edge. The PA25 graph stays exactly 7 logins / 12 membership edges / 8 `pa36_operations` SET edges (`OperationsAuditReadRoleLeastPrivilegeIT.java:31–33`; PA25 `:4085,4096,4322`). The append runs under the existing `operations_iam_role` SET edge.
- `audit_reader_role` stays SELECT-only on `audit.audit_fact` (`V001:533`, PROVEN) and gets **no** privilege on `audit.audit_access_event`. The PA45 read surface is not widened; the reader cannot read access events (minimal surface; access-event read model is a non-goal).

### 4.2 The single intrinsic ACL delta
- One new grant: `GRANT EXECUTE ON FUNCTION audit.append_access_event(uuid, timestamptz, text, text, uuid, text, text) TO operations_iam_role` (grantor `audit_owner`).
- `REVOKE ALL … FROM PUBLIC` on the new table and function. The function REVOKE is mandatory: PostgreSQL grants EXECUTE to PUBLIC by default on `CREATE FUNCTION`; the PA25 verifier counts PUBLIC grants (`grantee = 0`) and rejects any (`pa25-runtime-identities.sql:4163–4173`), so leaving the default would fail `check`. The table REVOKE is defensive/explicit (tables have no PUBLIC default; matches `V001:528`).
- No table-level INSERT/SELECT/UPDATE/DELETE grant to any runtime role; no broad schema write grant; no `ALTER DEFAULT PRIVILEGES` (PA25 forbids default ACLs for boundary roles, `:4267–4276`). The definer owner `audit_owner` is the only principal with table DML, exercised solely through the function.
- This is the entire ACL change. It is intrinsic (the two events cannot be persisted without an EXECUTE path), minimal (one grant to one existing role), and explicitly enumerated. It is **not** independent ACL hardening; the broader `append_fact` EXECUTE surface (PA45 R9) and any other ACL remediation remain owned by the later independent ACL unit.

### 4.3 Exact expected catalog/ACL assertions (PLANNED tests)
- The frozen runtime-ACL oracle grows by exactly one tuple. Current oracle is 449 tuples (`CustomerOrderReadPrivilegesIT.current449Oracle():35–45`; ACL query grantees are the 9 runtime roles, `EvidenceRoleIvrAssociationAclIT.java:24–37`). New tuple (exact `regprocedure` rendering, `timestamptz` → `timestamp with time zone`):
  `operations_iam_role|routine|audit.append_access_event(uuid,timestamp with time zone,text,text,uuid,text,text)||EXECUTE|audit_owner|false`
  New current oracle = 450 tuples (`current450Oracle()`), built as `current449Oracle()` + this one delta, asserting the 449 prefix is unchanged (mirrors `orderReadDeltaOracle()`/`current449Oracle()` construction, `CustomerOrderReadPrivilegesIT.java:23–45`).
- PA25 script frozen manifest (`pa25-runtime-identities.sql:49,3564`) gains exactly this one tuple appended at the end (preserving the 449 prefix invariant used by `CustomerOrderReadPrivilegesIT.java:118–120`); the two `<> 449` guards (`:4135–4136,4166`) become `<> 450`; `expected_history` (`:3579`) gains the V021 entry and the `<> 20` guard (`:4040`) becomes `<> 21`; `expected_routines` (`:3696`) gains `"audit.append_access_event": {"security": true, "config": ["search_path=audit, pg_temp"]}`. The V021 history checksum is the Flyway CRC32 of the migration file, computed at implementation time from the actual file (precedent: `CustomerCatalogOfferReadAclBoundaryTests.java:105–107` computes CRC32 over migration lines).
- `audit.audit_access_event` relowner = `audit_owner`; the two triggers exist with `tgfoid = audit.reject_row_mutation` and are enabled (`tgenabled='O'`); no default ACL rows; `audit_reader_role` has SELECT on `audit.audit_fact` and is denied SELECT/INSERT/UPDATE/DELETE/TRUNCATE on `audit.audit_access_event` (42501); `operations_iam_role` has EXECUTE on the new function and no direct table DML; `pa36_operations` login (NOINHERIT) is denied direct `SELECT audit.append_access_event(...)` without `SET ROLE` (42501) — this keeps `DatabaseRuntimeAclRbacHardeningIT.java:499–500`'s dynamic routine-denial sweep green for the new routine.
- Role restoration: after the append transaction, `current_user = session_user = pa36_operations`, `transaction_read_only` back to the pool baseline, timeouts reset (PROVEN pattern: `OperationsAuditReadFixture.clean():297–308`; `JooqCatalogSaleLifecycleRepository.restore():62–68`).

---

## 5. Deterministic identity, idempotency, and conflict (PLANNED)

### 5.1 Identity
- The event identity is the request trace UUID (`trace_id`), generated once at the boundary (`OperationsBoundaryFilter.java:43–44`, PROVEN) and passed unchanged through the controller → service → adapter → function. UNIQUE `uq_audit_access_event_trace` enforces **at most one access event per HTTP request** (success or denial, never both).
- Determinism: for a given request the trace is fixed; an internal retry of the append for the same request reuses the same `trace_id` and the same captured `occurred_at`/outcome, so the append is deterministic and idempotent. A new HTTP request is a new logical access (new trace → new event); there is no client idempotency key in the frozen PA45 contract (PROVEN: `OperationsAuditReadRequest.java:25` allows only `cursor`/`limit`), and the contract is not changed.
- Immutable inputs bound by the fingerprint: `action_code`, `actor_type`, `actor_id`, `object_type` (constant `AUDIT`), `reason_code`, `occurred_at`, `trace_id`. `occurred_at` is captured **once** per service call (microsecond-truncated) and reused on any internal retry, so replay does not manufacture a false conflict.

### 5.2 Canonical fingerprint (computed in the adapter)
Lowercase hex SHA-256 over the UTF-8 bytes of this exact canonical string (newline-joined, `-` sentinel for null):
```
onecall:operations-audit-access-event:v1
action=<action_code>
actor_type=<actor_type>
actor_id=<lowercase uuid or ->
object_type=AUDIT
reason=<reason_code or ->
occurred_at=<ISO-8601 UTC, microsecond-truncated>
trace=<lowercase uuid>
```
`occurred_at` is formatted with `DateTimeFormatter.ISO_INSTANT` after `Instant.truncatedTo(ChronoUnit.MICROS)` (PostgreSQL `timestamptz` microsecond precision; matches PA45 microsecond alignment, `DefaultOperationsAuditReadService.java:137–141`). Unit tests assert the exact canonical bytes and digest for representative success/denial events (§9.2).

### 5.3 Replay / conflict algorithm (function-level, mirrors `platform.outbox_append`)
1. `INSERT … ON CONFLICT (trace_id) DO NOTHING RETURNING id`. If inserted → return new id (first outcome).
2. Else `SELECT id, request_fingerprint … WHERE trace_id = ? FOR UPDATE`.
3. If not found (concurrent rollback anomaly) → raise `AUDIT_ACCESS_EVENT_CONFLICT` (fail closed).
4. If stored fingerprint equals the supplied fingerprint → return the stored id (exact replay; no duplicate; first outcome wins).
5. Else → raise `AUDIT_ACCESS_EVENT_CONFLICT`. No second row, no partial effect (the function performs a single INSERT; the conflict path raises before any other write; the surrounding transaction rolls back).
- Same identity + changed content (any of action/actor/reason/occurred_at) ⇒ stable conflict, proven by container test (§9.3). The adapter maps `AUDIT_ACCESS_ARGUMENT_INVALID` and `AUDIT_ACCESS_EVENT_CONFLICT` (and any SQL/data-access failure) to `Failure(SERVICE_UNAVAILABLE)`; the service then applies the fail-closed response precedence (§6.4).

---

## 6. Success/DENIED lifecycle, write points, precedence, transactions (PLANNED)

### 6.1 Exact lifecycle enumeration
Writes exactly one `AUDIT_READ` (actor `EMPLOYEE`, `actor_id = caller.employeeId`, `reason_code` null):
- Any 200 page from `list`, **including the empty page** (`DefaultOperationsAuditReadService.java:70` returns an empty page; a successful read still occurred).

Writes exactly one `AUDIT_READ_DENIED` (reason = the frozen wire code; actor per rule):
| failure | code | actor_type | actor_id | source (PROVEN) |
| --- | --- | --- | --- | --- |
| wrong session audience | `UNAUTHENTICATED` | `SERVICE` | null | `DefaultOperationsAuditReadService.java:113` |
| missing employee row | `UNAUTHENTICATED` | `SERVICE` | null | `:115` |
| verified-but-DISABLED employee | `FORBIDDEN` | `EMPLOYEE` | `caller.employeeId` | `:122` |
| request parse rejection | `VALIDATION_FAILED` | `EMPLOYEE` | `caller.employeeId` | `OperationsAuditReadRequest.java:76` |
| malformed cursor | `CURSOR_INVALID` | `EMPLOYEE` | `caller.employeeId` | `OperationsAuditCursorCodec.java:102` |
| cursor filter digest mismatch | `CURSOR_FILTER_MISMATCH` | `EMPLOYEE` | `caller.employeeId` | `OperationsAuditCursorCodec.java:86` |

Actor rule justification: `UNAUTHENTICATED` is thrown before/without a trusted current employee identity (audience mismatch or absent row), so the denying principal is the service itself → `SERVICE`/null (allowed by `docs/17:669`). `FORBIDDEN` is thrown only after audience + row + id verification (`:117–122`), and input/cursor denials occur only after authority passes (`:85–91`), so the employee identity is trusted → `EMPLOYEE`/`caller.employeeId`. The DB lifecycle CHECK (§3.2) encodes exactly this mapping, so it is enforced by database rules, not convention.

Writes **no** event (enumerated):
- Filter-level bearer authentication failure (invalid/missing token) — happens in `OperationsBoundaryFilter.java:70` before the controller/service; the frozen design owns session/credential denial under `SECURITY_AUTH_DENIED` (`docs/17:660`), which is a different event and a non-goal here. Residual R-PA46-03 (§11).
- Controller defensive `UNAUTHENTICATED` when the principal is not an `OperationsRequestPrincipal` (`OperationsAuditReadController.java:48–51`) — unreachable via the filter on this path; no event. Residual R-PA46-04.
- `SERVICE_UNAVAILABLE` (context enter failure, budget exhaustion, dependency/SQL failure, malformed authority row, missing properties/port) — infrastructure failure, not an authorization/input denial; the persistence path may itself be unavailable. No event.
- `INTERNAL` (malformed audit row, non-port `IllegalArgumentException`, null result) — service fault, not a denial. No event.
- Filter `NOT_FOUND` (wrong path/method) and declared-but-never-emitted `RATE_LIMITED` — not an audit read outcome. No event.

"Allowed denial" vs "authority rejection": an *authority rejection* is the HTTP 401/403 outcome; an *allowed denial* is a denial this design persists as `AUDIT_READ_DENIED`. Every service-level authority rejection (`UNAUTHENTICATED`, `FORBIDDEN`) and every service-level input rejection (`VALIDATION_FAILED`, `CURSOR_INVALID`, `CURSOR_FILTER_MISMATCH`) is an allowed denial with a frozen non-sensitive classification. Infrastructure faults are neither persisted nor reclassified.

### 6.2 Transaction boundaries and propagation
- Read transaction: **unchanged** — `operationsSubjectReadTransactionTemplate` (`REQUIRES_NEW`, `REPEATABLE_READ`, `readOnly=true`, `enforceReadOnly=true`, timeout 5) (`OperationsSubjectReadPersistenceConfiguration.java:86–112`, PROVEN). The pure reader scope (`audit_reader_role`) remains zero-write; no read-only role transaction is implicitly broadened (binding).
- Event transaction: **new** dedicated beans in `OperationsSubjectReadPersistenceConfiguration` (the only configuration that already holds the guarded pool and `DataSourceTransactionManager`, and which `OperationsAuditReadBoundaryTests.java:170–173` forbids from appearing in `OperationsAuditReadConfiguration`):
  - `operationsAuditAccessEventTransactionManager` — `DataSourceTransactionManager` on `operationsSubjectReadDataSource`, `setRollbackOnCommitFailure(true)`, `setEnforceReadOnly(false)` (mirrors `:116–123`).
  - `operationsAuditAccessEventTransactionTemplate` — `REQUIRES_NEW`, `ISOLATION_READ_COMMITTED`, `readOnly=false`, timeout 5, with the same `GuardedReadDataSource.assertClean()` finally-wrapper as the catalog-sale template (`:126–141`). The adapter asserts these exact settings at construction (mirrors `CatalogSaleLifecycleConfiguration.java:20–21`).
- Sequencing: the event transaction runs **after** the read transaction completes (success commit or denial rollback), never nested inside it. Both are `REQUIRES_NEW` on the same pool; because the read transaction has already released its connection, there is no connection contention. This is the catalog-sale precedent (PROVEN: `JooqCatalogSaleLifecycleRepository` writes in a separate read-write transaction on the same guarded pool).
- Role switching inside the event transaction (explicit, verified): witness `session_user=pa36_operations`, `current_user=pa36_operations`, `autoCommit=false`, `readOnly=false`, isolation `READ_COMMITTED`, `pg_backend_pid`, `txid_current`; set `LOCAL statement_timeout='2000ms'`, `lock_timeout='250ms'`, `idle_in_transaction_session_timeout='5000ms'`; `SET LOCAL ROLE operations_iam_role`; assert `current_user=operations_iam_role`; call `SELECT audit.append_access_event(?::uuid, ?::timestamptz, ?::text, ?::text, ?::uuid, ?::text, ?::text)`; `SET LOCAL ROLE NONE`; assert `current_user=session_user=login`. Any assertion/SQL failure → rollback + `Failure(SERVICE_UNAVAILABLE)` (mirrors `JooqCatalogSaleLifecycleRepository.java:35–73,89–95`).

### 6.3 Response commit ordering (all-or-nothing observable behavior)
- Success: read txn commits (zero-write) → event txn commits `AUDIT_READ` → service returns page → controller serializes 200 (`OperationsAuditReadController.java:57–63`). If the event txn fails/rolls back → `Failure(SERVICE_UNAVAILABLE)` → 503; the page is **not** delivered. Because the read is provably zero-write, the observable outcome is exactly one of: (event committed ∧ 200 delivered) or (no event ∧ error). No partial event and no falsely delivered success (success signal 3).
- Denial: read txn rolls back (zero-write) → event txn commits `AUDIT_READ_DENIED` → service rethrows the original `Failure` → original PA45 status/code. If the denial event txn fails → `Failure(SERVICE_UNAVAILABLE)` → 503 (fail-closed; §6.4).
- Residual (disclosed, accepted fail-safe direction): if the event commits but controller serialization subsequently fails (`INTERNAL`), an `AUDIT_READ` event exists without a delivered 200. This over-records a computed read; it never under-records and never delivers a false success. It is inherent to commit-then-respond and is recorded as R-PA46-05 (§11), not fixed here.

### 6.4 Error/write precedence (implementable rule)
In `DefaultOperationsAuditReadService.execute`, after the read transaction completes:
1. If the read succeeded → append `AUDIT_READ`; on append success return the page; on append failure throw `Failure(SERVICE_UNAVAILABLE)` (do not return the page).
2. If the read threw a `Failure` whose code is in the denial set (§6.1) → append `AUDIT_READ_DENIED` with the mapped actor/reason; on append success rethrow the **original** `Failure` (preserve exact PA45 status/code); on append failure throw `Failure(SERVICE_UNAVAILABLE)` (never emit the original denial code when its event is not committed — binding "no falsely successful denied response").
3. If the read threw `SERVICE_UNAVAILABLE`/`INTERNAL` (or any non-denial) → do **not** attempt an event; rethrow unchanged (preserve PA45 sanitization/precedence, `:96–109`).
- The existing cause-chain sanitization (`SQLException`/`DataAccessException`/`TransactionException`/`BeansException`/`ContractRejectionException` → `SERVICE_UNAVAILABLE`, `:96–105`) is preserved and also applies to the event append path. The HTTP/error wire contract (code→status mapping, problem shape, `traceId`) is unchanged; only the injected-persistence-failure outcome becomes 503, which the binding mandates.

### 6.5 A2 null projection and reader zero-write preservation (binding)
- `project(...)`/`validate(...)`/`occurredAt(...)` (`DefaultOperationsAuditReadService.java:126–175`) are **not** modified. A2 null semantics (SQL NULL → JSON null; non-projectable stored snapshot → JSON null; no raw leak) are unchanged and re-proven by the existing A2 regression tests (§9.5).
- The pure reader (`JooqOperationsAuditReader`, `audit_reader_role` scope) remains zero-write. Access-event persistence is a separate, explicit adapter/transaction; the reader adapter is not touched. The PA45 "zero-write" invariant is refined to: (a) `audit.audit_fact` byte-unchanged by the read flow, (b) reader scope zero-write, (c) infrastructure-failure paths write nothing, while (d) success/denial each persist exactly one access event (§9.5 spells out the revised assertions).

---

## 7. Implementation slice (behavior-based, single end-to-end slice)

### PA46-S1 — "Audit access events persisted end-to-end through the Operations audit read flow"
- Objective / expected outcome: on PostgreSQL 16, a successful employee audit read persists exactly one `AUDIT_READ` access event and a rejected audit read persists exactly one frozen `AUDIT_READ_DENIED` event, through a non-recursive, append-only, idempotent, least-privilege path, with the PA45 read contract/cursor/A2/authority precedence preserved and V001–V020 byte-identical.
- Why one slice: this is a single coherent verifiable behavior increment (schema + ACL + write path + integration + proofs). Splitting into "migration" / "adapter" / "service" / "tests" would be a mechanical layer/file split with no independently verifiable behavior boundary, which the gateflow skill forbids. The manifest/oracle updates are mechanical consequences of the one behavior, not separate behaviors. One slice keeps one implementation pass + one review pass.
- Prerequisites/dependencies: merged `main` baseline (PR #58 merge `9c9da8c…`, Control lines 17–24); PA45 read path and PA25/PA45A role graph present (PROVEN §2.1).
- Allowed files/modules: exactly the production paths in §8.1, the PA25 script (§8.2), the implementation-time docs in §8.4, and the test/CI paths in §8.3. No other repository path.
- Exact allowed changes / call paths / data flow:
  1. Add `V021__audit_access_event.sql` (§3.2–3.3).
  2. Add `OperationsAuditAccessEventPort` (§3.4) and `JooqOperationsAuditAccessEventAppender` (§3.4, §5.2, §6.2). Data flow: `AccessEvent` record → canonical fingerprint → `SELECT audit.append_access_event(...)` under `operations_iam_role` in the dedicated read-write txn → role restoration → returned `uuid`.
  3. Add the two event-transaction beans to `OperationsSubjectReadPersistenceConfiguration` (§6.2).
  4. `OperationsAuditReadService.list` gains a `UUID traceId` parameter (Java port evolution; the frozen HTTP/OpenAPI contract is unchanged). `OperationsAuditReadController.listOperationsAuditFacts` passes `OperationsBoundaryFilter.trace(request)` (`OperationsAuditReadController.java:37–40`). `RawListRequest` components stay exactly `query, accept` (frozen by `OperationsAuditReadBoundaryTests.java:96–97`).
  5. `DefaultOperationsAuditReadService`: inject `ObjectProvider<OperationsAuditAccessEventPort>` and an injectable `Supplier<Instant>` clock (default system UTC; package-private constructor mirrors the existing `nanoTime` injection, `:43–47`); capture `occurredAt` once per call (microsecond-truncated); implement §6.1–6.4 orchestration. Authority precedence, budget checkpoints, projection, and sanitization are preserved.
  6. `OperationsAuditReadConfiguration`: wire the new `ObjectProvider<OperationsAuditAccessEventPort>` into the service bean (`:24–30`); keep the forbidden-string constraints (`OperationsAuditReadBoundaryTests.java:170–173`).
  7. Update the PA25 script frozen manifest (§4.3, §8.2).
  8. Update/add tests and CI manifests (§8.3, §9) and implementation-time docs (§8.4).
- Constraints/invariants: non-recursion; append-only; least privilege; one event per request; idempotent replay; fail-closed conflict; no read-only broadening; explicit role restoration; V001–V020 byte-identical; OpenAPI unchanged; no new role/edge/named-interface/endpoint.
- Error handling: §6.4 precedence; adapter maps argument-invalid/conflict/SQL failures to `SERVICE_UNAVAILABLE`; denial-event failure → 503; infrastructure failure → no event.
- Non-goals: §1.4 (verbatim).
- Tests/validation: §9 and §10.
- Completion signal: focused unit loop green **and** full `-Pcontainer-smoke verify` green with re-measured inventories **and** `check:s3` green (OpenAPI unchanged), zero skips/errors/failures; all §9 non-vacuity proofs pass; V001–V020 byte-identity guards green.
- Stop condition: any required fact absent, any need to change V001–V020/OpenAPI/frozen specs, any need for a new role/edge/endpoint, any user-visible policy/schema decision not delegated by Control, or any unclassified residual → stop and report rather than expand scope.

---

## 8. Affected files / paths (exact, from current repository facts)

### 8.1 Production (new)
- `backend/src/main/resources/db/migration/V021__audit_access_event.sql`
- `backend/src/main/java/com/onecall/core/operations_iam/subjectread/OperationsAuditAccessEventPort.java`
- `backend/src/main/java/com/onecall/core/operations_audit/internal/operationsread/JooqOperationsAuditAccessEventAppender.java`

### 8.2 Production (modified)
- `backend/src/main/java/com/onecall/core/operations_iam/subjectread/OperationsAuditReadService.java` — `list` signature `+UUID traceId`.
- `backend/src/main/java/com/onecall/core/operations_iam/internal/auditread/DefaultOperationsAuditReadService.java` — event orchestration, clock, port.
- `backend/src/main/java/com/onecall/core/operations_iam/internal/auditread/OperationsAuditReadConfiguration.java` — wire port provider.
- `backend/src/main/java/com/onecall/core/operations_iam/internal/web/OperationsAuditReadController.java` — pass trace.
- `backend/src/main/java/com/onecall/core/operations_iam/internal/subjectread/OperationsSubjectReadPersistenceConfiguration.java` — two new event-txn beans.
- `backend/ops/postgresql/pa25-runtime-identities.sql` — frozen ACL `+1` tuple (449→450 at `:4135–4136,4166`), `expected_history` `+V021` and 20→21 (`:4040`), `expected_routines` `+audit.append_access_event` (`:3696`). Role graph region (`:4085,4096,4322`) unchanged.

### 8.3 Tests / CI (new and modified)
New:
- `backend/src/test/java/com/onecall/core/operations_audit/internal/operationsread/JooqOperationsAuditAccessEventAppenderTests.java` (unit).
- `backend/src/test/java/com/onecall/archtests/container/OperationsAuditAccessEventRoleLeastPrivilegeIT.java` (PG16 ACL/constraint/append-only/idempotency/non-recursion/role-restoration; hosts `current450Oracle()`).
- `backend/src/test/java/com/onecall/archtests/container/OperationsAuditAccessEventsIT.java` (PG16 success/denial integration, unexpected-write counts, failure injection, A2 regression).
Modified (behavioral):
- `backend/src/test/java/com/onecall/core/operations_iam/internal/auditread/OperationsAuditReadServiceTests.java` — event orchestration cases + `list(...,traceId)` call sites.
- `backend/src/test/java/com/onecall/archtests/operations/OperationsAuditReadTestProviders.java` — register the new port mock; construct service with port + clock; `list` call sites.
- `backend/src/test/java/com/onecall/archtests/container/OperationsAuditFactsReadIT.java` — revise whole-DB zero-write assertions to the refined invariant (§9.5); `list(...,traceId)` call sites (`:252,254`).
- `backend/src/test/java/com/onecall/archtests/container/OperationsAuditReadFixture.java` — expose access-event count/inspection helpers; do **not** TRUNCATE the append-only table (trigger forbids it); use fresh-DB isolation for event assertions.
Modified (current-state manifests/oracles — mechanical re-measurement, precedent PA45/PA20):
- `backend/src/test/java/com/onecall/archtests/container/CustomerBusinessNumbersFixture.java` — `start(null)` migration count 20→21 (`:66`).
- `backend/src/test/java/com/onecall/archtests/container/CustomerOrderReadPrivilegesIT.java` — add `current450Oracle()`; pin `upgrade()` to `target("020")` so its 449/20 assertions stay historical; add V021 delta proof.
- `backend/src/test/java/com/onecall/archtests/container/EvidenceRoleIvrAssociationAclIT.java` — latest-state assertion 449→450 (`:621`).
- `backend/src/test/java/com/onecall/archtests/container/OperationsAuditReadRoleLeastPrivilegeIT.java` — 449→450 oracle reference (`:38`); add new-table denial assertions.
- `backend/src/test/java/com/onecall/archtests/container/ProductionDatabaseIdentityProvisioningIT.java` — migration count 20→21 (`:124`); last-rank/extra-version history probes shift 20→21 (`:666–668`).
- `backend/src/test/java/com/onecall/archtests/container/DatabaseRuntimeAclRbacHardeningIT.java` — applied-history `hasSize(20)`→21 (`:130,329`); dynamic routine sweep already covers the new function.
- `backend/src/test/java/com/onecall/archtests/architecture/OperationsAuditReadBoundaryTests.java` — PRODUCTION allowlist `+2` files (`:15–23`); resource count 23→24 (`:168`); per-file forbidden-string assertions extended to the new files; `list` method-name freeze stays `list`.
- `backend/src/test/java/com/onecall/archtests/architecture/CustomerCatalogOfferReadAclBoundaryTests.java` — `currentMigrationProof` `+V021` (`:52–60`); frozen-manifest count/hash 378 (`:88–97`); PA25 frozen tuples 449→450 (`:100`); production/resource/manifest counts 357/23/380 (`:131–137`); README/runbook markers (`:123–128`).
- The remaining current-state manifest guards that pin 357 production / 250 test / 23 resources / migration-name sets / 449 tuples / README markers, to be re-measured: `CustomerOrderReadBoundaryTests`, `CustomerOrderCreationBoundaryTests`, `OperationsCatalogDraftBoundaryTests`, `OperationsCatalogVersionBoundaryTests`, `OperationsTrialPolicyReadBoundaryTests`, `EvidenceRoleIvrAssociationAclBoundaryTests`, `CustomerEvidenceBoundaryTests`, `CustomerSubjectDetailBoundaryTests`, `CustomerBusinessNumberBoundaryTests`, and any other guard surfaced by the discovery command below.
- `.github/workflows/ci.yml` — Surefire total 1282→re-measured (`:165`); add `pa46_unit_additions`/`pa46_container_additions` blocks (mirror `:2739–2800`); update modified-class method manifests; update line-scan/POM/aggregate baselines exactly as PA45 did.
- Discovery command (read-only) to enumerate every current-state guard before editing:
  `cd backend && rg -ln "isEqualTo\(357\)|isEqualTo\(250\)|isEqualTo\(23\)|isEqualTo\(378\)|hasSize\(380\)|hasSize\(449\)|current449Oracle|assertCurrentMigrationNames|V020__customer_order_read_privileges|\*\*449\*\*|\*\*20\*\*" src/test .github ../.github`
- Rule: every **current-state** proof is updated to the re-measured truth (counts/hashes/names derived from the actual post-change tree, never invented); every **historical/frozen** proof (V001–V018 byte-identity, historical PA25 scripts, historical role graph) stays byte-identical. The full `verify` run is the authority that no current-state guard was missed.

### 8.4 Docs decision
- This planning gate writes only this artifact.
- Implementation-time docs (precedent: PA45 implementation artifact §10 docs decision, `:177`): add a `## PA46 Operations Audit Access-Event Foundation — 2026-11-30` section to `backend/README.md` and update the current-boundary markers in `backend/README.md` and `docs/operations/pa25-production-database-identity-provisioning-runbook.md` (migration count 20→21, ACL tuples 449→450) — these are asserted by `CustomerCatalogOfferReadAclBoundaryTests.currentDocsPreserveHistoricalBoundaries():123–128`. The `<!-- PA36 HISTORICAL BODY -->` historical region stays byte-identical.
- Frozen specs **not** amended: `docs/14`, `docs/17`, `api/openapi/onecall-v1.openapi.yaml`, V001–V020, PA25 role graph. `docs/17` already prescribes the two `access_event` rows without naming a table, so no `docs/17` amendment is needed. The `docs/14` table inventory / append-only closure (`docs/14:346,423,491`) does not yet list `audit.audit_access_event`; its amendment is **deferred-with-owner** to the docs/schema-spec work unit (R-PA46-01, §11), not done here.

---

## 9. Tests, validation, and non-vacuity proof

### 9.1 Test strategy
Behavior-based, PostgreSQL 16 Testcontainers for all persistence/ACL/transaction proofs (pattern: `OperationsAuditReadFixture` + `CustomerBusinessNumbersFixture`, full app on `pa36_operations` login); Mockito unit tests for orchestration/canonicalization. Every binding success signal has at least one runtime assertion that fails if the behavior is absent (non-vacuity, §9.6).

### 9.2 Unit tests (Surefire)
- `JooqOperationsAuditAccessEventAppenderTests`: exact canonical fingerprint bytes/digest for success and each denial class; null-sentinel handling; microsecond truncation; role-witness assertion failures → `SERVICE_UNAVAILABLE`; argument-invalid/conflict SQLState mapping; template-config assertion (REQUIRES_NEW/READ_COMMITTED/readOnly=false/timeout 5).
- `OperationsAuditReadServiceTests` additions: success appends one `AUDIT_READ` (EMPLOYEE/id/null reason) including empty page; each denial code appends the mapped `AUDIT_READ_DENIED` actor/reason; `SERVICE_UNAVAILABLE`/`INTERNAL` append nothing; denial-event failure → 503 (original code suppressed); success-event failure → 503 (no page); append occurs after read txn (ordering witness via mock transaction/port); authority precedence unchanged; A2 projection unchanged. Existing 15 methods preserved (call sites pass a fixed trace UUID).

### 9.3 PostgreSQL 16 container tests — `OperationsAuditAccessEventRoleLeastPrivilegeIT`
- Append-only: as `audit_owner` and as runtime roles, `UPDATE`/`DELETE` raise P0001 (trigger) and `TRUNCATE` raises P0001 (statement trigger); runtime-role direct `INSERT`/`UPDATE`/`DELETE`/`TRUNCATE`/`SELECT` on the table raise 42501 (privilege). Assert row count unchanged after each denial.
- Exact action/actor/object/lifecycle constraints: function rejects arbitrary action codes, wrong actor types, `AUDIT_READ` with null actor/reason, `SERVICE` with non-null actor, `UNAUTHENTICATED` with `EMPLOYEE`, `FORBIDDEN`/input codes with `SERVICE`, bad fingerprint, null trace/occurred_at (P0001 `AUDIT_ACCESS_ARGUMENT_INVALID`); direct INSERT violating each CHECK fails.
- Idempotent replay: append twice with identical args → one row, same returned id. Conflict: same trace, changed action/actor/reason/occurred_at → `AUDIT_ACCESS_EVENT_CONFLICT`, still one row, original content intact (no partial effect).
- Least privilege / exact ACL: `current450Oracle()` equality; the single new tuple present; `audit_reader_role` SELECT-only on `audit.audit_fact` preserved and denied on the new table; `operations_iam_role` EXECUTE-only (no table DML); login direct EXECUTE denied (42501); no PUBLIC grant; no default ACL; table owner `audit_owner`; triggers enabled.
- Non-recursion: after appending events, `audit.audit_fact` count unchanged; `pg_proc.prosrc` of `append_access_event` contains no `append_fact`/`audit_fact` insert; reader scope performs zero writes.
- Role restoration: after success and after injected failure, `current_user=session_user=pa36_operations`, pool baseline restored (mirror `OperationsAuditReadFixture.clean()`).
- PA25 `check` mode passes on the migrated+provisioned DB (450/21/routine manifest).

### 9.4 PostgreSQL 16 container tests — `OperationsAuditAccessEventsIT`
- Success integration: ADMIN and OPS reads (including empty page and multi-page traversal) each create exactly one `AUDIT_READ` event with the correct actor/id and null reason; `audit.audit_fact` byte-unchanged; response body/cursor/hasMore identical to PA45; event `trace_id` equals the response/problem trace UUID.
- Denial integration: wrong audience/missing row → one `AUDIT_READ_DENIED` (SERVICE/null, reason `UNAUTHENTICATED`) + 401; DISABLED → one denial (EMPLOYEE/id, `FORBIDDEN`) + 403; bad query/limit → `VALIDATION_FAILED` + 422; bad cursor → `CURSOR_INVALID`/`CURSOR_FILTER_MISMATCH` + 400. Exact wire status/code/title/traceId preserved.
- Unexpected-write counts: infrastructure failure (injected read SQL failure) → 503 and zero events; malformed-row 500 → zero events; filter auth failure → zero events (owned elsewhere).
- Transaction failure injection: inject event-insert failure (jOOQ ExecuteListener on `append_access_event`) → success path returns 503 with no page and no event row; denial path returns 503 (original denial code suppressed) with no event row; read transaction remains zero-write; pool/role restored.
- A2 regression: non-projectable snapshots project to JSON null with no raw leak and exactly one success event per read; `request_id` canary never appears in output or in the access-event table.
- V001–V020 byte-identity: the existing frozen-manifest guards (re-measured) prove all 20 files unchanged; `currentMigrationProof` includes V021 and rejects unexpected/missing/duplicate names.

### 9.5 Revised PA45 zero-write assertions (explicit)
The PA45 container methods that asserted whole-DB `inventory()` unchanged across success/denial are revised to the refined invariant (binding: preserve reader zero-write + explicit unexpected-write/denial tests):
- `authorityValidationAndDependencyFailuresAreSanitizedAndWriteNothing` (`OperationsAuditFactsReadIT.java:199–218`): the five `VALIDATION_FAILED` requests now produce exactly five `AUDIT_READ_DENIED` events (EMPLOYEE/id); assert `audit.audit_fact` unchanged and exact denial-event count/content; the injected read-failure 503 segment still writes nothing. Method renamed to reflect "writes only frozen denial events" (CI manifest updated).
- `requestIdCanaryNeverAppearsAndRawSnapshotsAreNeverReturned` (`:296–304`): success read produces exactly one `AUDIT_READ` event; `audit.audit_fact` (and its canary) unchanged; canary absent from output and from the access-event table.
- `productionShapedNonProjectableSnapshotsProjectNullWithNoLeakOrWrite` (`:312–358`): two success pages → exactly two `AUDIT_READ` events; scalar 500 → zero events; `audit.audit_fact` unchanged; A2 nulls preserved.
- Any other PA45 success/denial method asserting whole-DB inventory unchanged (e.g. `:23–27`) is revised identically. The reader-scope zero-write proof (`OperationsAuditReadRoleLeastPrivilegeIT.readOnlyTransactionDeniesWritesAndRowLocks…`, `:56–73`) is preserved unchanged.

### 9.6 Non-vacuity proof (binding requirement 11)
Each item is a runtime assertion that fails if the corresponding behavior is missing:
- Append-only UPDATE/DELETE/TRUNCATE denial → §9.3 (P0001/42501 + count unchanged).
- Exact action constraints → §9.3 (arbitrary code rejected).
- Idempotent replay → §9.3 (one row, same id).
- Conflict / no duplicate → §9.3 (conflict raise, one row, original intact).
- Direct write denial / least privilege → §9.3 (42501, exact 450 oracle, no PUBLIC/default ACL).
- Non-recursion / no `audit.audit_fact` insertion → §9.3 (count unchanged + prosrc inspection).
- Unexpected-write counts → §9.4 (infra/500/auth → zero events).
- Transaction failure → §9.4 (injected insert failure → 503, no partial event, no false success/denial).
- Role restoration → §9.3/§9.4 (login restored after success/failure).
- Success and denial integration → §9.4 (exact one event + preserved wire).
- Existing read/contract/A2 regression → §9.5 + preserved PA45 suites.
- V001–V020 unchanged → §9.4 byte-identity guards.

### 9.7 Validation commands (mirror PA45 plan §12)
Focused fast unit loop (Surefire; includes new suites + breaking unit guards):
```
cd backend
./mvnw -B -ntp -Dtest=JooqOperationsAuditAccessEventAppenderTests,OperationsAuditReadServiceTests,OperationsAuditReadRequestTests,OperationsAuditCursorCodecTests,JooqOperationsAuditReaderTests,OperationsAuditReadWebTests,OperationsAuditReadConfigurationTests,OperationsAuditReadBoundaryTests,OperationsSubjectReadServiceTests,ModuleBoundaryTests,CustomerCatalogOfferReadAclBoundaryTests,EvidenceRoleIvrAssociationAclBoundaryTests,CustomerOrderReadBoundaryTests,CustomerOrderCreationBoundaryTests,OperationsCatalogDraftBoundaryTests,OperationsCatalogVersionBoundaryTests,OperationsTrialPolicyReadBoundaryTests test
```
Full runtime gate (Failsafe PG16 ITs + re-measured inventories; a green focused loop alone is never sufficient):
```
cd backend
./mvnw -B -ntp -Pcontainer-smoke verify
```
OpenAPI surface check (unchanged contract; proven precedent PA45 plan §12.4, script `api/openapi/package.json:20`):
```
cd api/openapi && npm ci && npm run check:s3
```
Expected: focused loop green; full `verify` green with re-measured inventories (production 357→359, resources 23→24, main total 380→383, test count and Surefire/Failsafe totals re-measured; edges stay 15; ACL oracle 449→450; PA25 history 20→21); `check:s3` green. Zero skips/errors/failures. Exact totals are confirmed by the CI inventory re-measurement, not assumed.

---

## 10. Completion report format (for the implementation artifact)
The implementation artifact must record: gate/work-unit/scope; changed-files list (exact §8 paths); decisions/findings; validation commands run + exact results (focused loop, `-Pcontainer-smoke verify`, `check:s3`) with zero skips/errors/failures; re-measured inventories; docs decision; residual risks with owners/destinations (all classified); completion status; artifact path; and the next entry point (`code review`). It must explicitly state no production-readiness claim and that V001–V020/OpenAPI/frozen specs are unamended.

---

## 11. Risks, open questions, residual risks (classified)

### 11.1 Blocking open questions
None. Every policy/schema choice is either frozen by docs/code or explicitly delegated to this plan by Control (lines 113–124). No user-visible decision remains; therefore the plan does not stop for goal re-confirmation.

### 11.2 Residual risks (each classified with owner/destination)
- R-PA46-01 — `docs/14` table inventory / append-only closure does not list `audit.audit_access_event`. **assigned to later work unit** (docs/schema-spec amendment); owner PA46/Docs+Schema; not amended here (frozen spec).
- R-PA46-02 — R12 `occurred_at` storage-range/precision class remains open for both `audit.audit_fact` and the new table (no range CHECK added). **assigned to later work unit** (the separately confirmed remediation unit); owner PA45/Security; explicitly excluded by binding non-goal.
- R-PA46-03 — Filter-level bearer authentication failure writes no `AUDIT_READ_DENIED`; session/credential denial conformance (`SECURITY_AUTH_DENIED`) is unimplemented. **assigned to later work unit** (security audit-conformance); owner PA46/Security.
- R-PA46-04 — Controller defensive `UNAUTHENTICATED` (non-`OperationsRequestPrincipal`) writes no event; unreachable via the filter. **accepted consequence** (defensive branch); owner PA46/Backend; destination later Operations hardening if reached.
- R-PA46-05 — Event committed but response serialization fails → orphan `AUDIT_READ` (over-record, fail-safe). **accepted consequence**; owner PA46/Backend; inherent to commit-then-respond; no under-recording/false success.
- R-PA46-06 — Owner/superuser can disable triggers; append-only is trigger+privilege enforced, not WORM. **assigned to later work unit** (independent ACL/database hardening); owner PA46/Security; same class as `audit.audit_fact` (PROVEN `V001:435–437`); no production-readiness claim.
- R-PA46-07 — PA45 R9 write-capable principal set / broader `append_fact` EXECUTE surface unchanged. **assigned to later work unit** (independent ACL unit); owner PA45/Security; binding forbids independent ACL hardening here.
- R-PA46-08 — No read path/index for access events (no read model). **assigned to later work unit** if an audit-access read surface is confirmed; owner PA46/Operations; non-goal here.
- R-PA46-09 — PA45 R13 (unbounded jsonb width) / R14 (port-record stringification) unchanged for the read path; the new port record has a redacted `toString()`. **assigned to later work unit**; owner PA45/Backend.

### 11.3 Implementation risks / mitigations
- Broad current-state test/CI manifest surface (§8.3). Mitigation: discovery command + full `verify` as authority; update only current-state proofs, keep historical proofs byte-identical; re-measure, never invent.
- Append-only table cannot be TRUNCATEd/DELETEd for test reset. Mitigation: fresh-DB isolation per event test (precedent `CustomerOrderReadPrivilegesIT` per-test fixture); existing `OperationsAuditReadFixture.reset()` TRUNCATEs only `audit.audit_fact`/`employee_account`/`outbox_event` (no FK to the new table, CASCADE does not reach it) so existing resets are unaffected.
- Flyway CRC32 checksum for the PA25 history entry must match the exact V021 bytes. Mitigation: compute from the actual file at implementation time (precedent `CustomerCatalogOfferReadAclBoundaryTests.java:105–107`).

---

## 12. Goal alignment matrix (every decision/slice/test → binding goal)

| Plan element | Binding goal / success signal |
| --- | --- |
| New audit-owned table + two-action CHECK (§3.2) | Goal: persist exactly the two outcomes; SS1 exact action/actor/object constraints |
| Lifecycle CHECK + actor mapping (§3.2, §6.1) | SS1 DB-enforced lifecycle; SS2 frozen denial classification |
| SECURITY DEFINER append function, no `append_fact` (§3.3) | Goal: non-recursive access-event path; SS4 non-recursion |
| Append-only triggers + no runtime DML grant (§3.2, §4) | Binding append-only; SS4 append-only/least privilege |
| One EXECUTE grant to existing `operations_iam_role`, no new role/edge (§4) | Binding minimal intrinsic ACL; SS4 exact grants/ACL; preserve `audit_reader_role` SELECT-only |
| UNIQUE(trace_id) + fingerprint replay/conflict (§5) | SS3 idempotent replay / stable conflict / no duplicate |
| Dedicated read-write txn after unchanged read txn (§6.2) | Binding explicit all-or-nothing boundary; no read-only broadening; SS3 atomicity |
| Success/denial write points + fail-closed precedence (§6.1, §6.4) | SS2 one stable event per outcome, wire contract preserved; SS3 no false success/denial |
| A2/reader/cursor/authority untouched (§6.5) | Goal preserve PA45 behavior; SS5 A2/contract/cursor/precedence unchanged |
| V021 additive; V001–V020 byte-identical (§3.1, §9.4) | SS5 V001–V020 unchanged |
| Single end-to-end slice (§7) | Gateflow behavior-based minimal slice rule |
| PG16 non-vacuity suite (§9) | SS4 PostgreSQL 16 proofs; SS5 explicit unexpected-write/denial tests |
| Residuals only for out-of-goal risks (§11) | Binding non-goals; no goal drift / no independent ACL / no R12 / no redaction events |

---

## 13. Gate state
- Current gate: `plan` (artifact produced).
- Next entry point: `plan review` (Reviewer A `ds`, Reviewer B `qwen38flash`, identical frozen inputs, independent artifacts).
- This planning task stops before `plan review`. No commit, push, PR, merge, approval, mark-ready, reviewer request, external comment, or implementation was performed. The only repository path written by this task is `docs/gateflow/pa46-operations-audit-access-event-foundation-plan.md`.
