# PA46 — Operations Audit Access-Event Foundation — Implementation Plan (cumulative, fix-1)

- Work unit: `PA46-operations-audit-access-event-foundation`
- Gate: `plan fix` (this artifact is the amended cumulative plan; it stops before `plan re-review`)
- Type: architecture-sensitive PostgreSQL persistence/migration + application transaction-boundary feature
- Branch: `codex/pa46-operations-audit-access-event-foundation`
- Binding scope source: `docs/gateflow/project-execution-control.md` — section "Active resume checkpoint - PA46", sub-section "PA46 operations audit access-event foundation - goal confirmation accepted" (goal confirmation accepted 2026-11-30), including user scope decisions **1A** and **2A** and the "Accepted plan-fix findings" list. Citations to Control below use section titles, not line numbers, because Control is a live controller document whose line offsets shift (Reviewer B open question 6).
- Author route: `qwen4max` plan-fix task `pa46-plan-fix1-qwen4max-20261130-01`.
- Fix inputs: Reviewer A `docs/reviews/plan-review-20261130-180804.md` (findings 1–5), Reviewer B `docs/reviews/plan-review-20261130-182004.md` (findings 1–8), the Controller adjudication, and user decisions 1A/2A. The finding-by-finding closure record is `docs/gateflow/pa46-operations-audit-access-event-foundation-plan-fix-1.md`.
- Allowed write for this gate: exactly this plan file and the new fix artifact. No source, test, migration, OpenAPI, CI, POM, README, docs/14, Control, or review artifact is modified by the plan-fix gate.

> Status legend: **PROVEN** = behavior already established by current code/migrations/tests cited inline; **PLANNED** = behavior this plan proposes to implement and prove. Nothing below claims production readiness.
>
> Citation rule (Reviewer A open question 5, Reviewer B open question 6): every `file:line` citation in this plan was re-measured against the current worktree at fix time. Where a cited range was stale in fix-0 it is corrected here. Control is cited by section title. If implementation finds a cited line has shifted, it re-measures from the named symbol/guard, never from the old offset.

---

## 1. Goal, motivation, success signal (binding, restated)

### 1.1 Goal
Persist exactly the two frozen audit-read security outcomes `AUDIT_READ` and `AUDIT_READ_DENIED` through an access-event path that does **not** recursively call `audit.append_fact`, and integrate that persistence into the existing `GET /api/v1/operations/audit` success/denial flow while preserving the PA45 API/read behavior and A2 null-projection semantics (Control "Binding goal").

### 1.2 Motivation
`docs/17-production-security-design-spec.md:643` fixes the audit truth source as `audit.audit_fact`, requires successful employee audit reads to write an `AUDIT_READ` access event and rejected reads to write an `AUDIT_READ_DENIED` access event, and forbids both from recursively calling `audit.append_fact`. `docs/17:259` and the audit map rows `docs/17:668–669` freeze exactly two `access_event` persistence rows (`AUDIT_READ` actor `EMPLOYEE` object `AUDIT`; `AUDIT_READ_DENIED` actor `SERVICE/EMPLOYEE` object `AUDIT`) plus 37 `append_fact` rows. PA45 deliberately shipped zero-write and deferred this conformance. PA46 closes that deferral for these two events only.

### 1.3 Success signals (binding, Control "Binding success signals")
1. Exactly `AUDIT_READ` and `AUDIT_READ_DENIED` are admitted, with exact action/actor/object and reason/outcome constraints enforced by database rules; no arbitrary action codes.
2. Successful employee audit reads create one stable access event; rejected audit reads create the frozen denial event with the approved non-sensitive failure classification, without changing the existing HTTP/error wire contract. **User decision 1A** extends this to filter-level authentication rejection on the exact audit-read route (§6.1).
3. Exact replay yields one logical event and no duplicate; changed content for the same identity is a stable conflict; transaction/failure injection leaves neither a partial event nor a falsely delivered success.
4. PostgreSQL 16 tests prove append-only behavior, constraints, least privilege, exact grants/ACL, role restoration, idempotency/conflict, atomicity, and non-recursion into `audit.audit_fact`.
5. Existing PA45 contract, cursor/pagination, authority precedence, A2 null semantics, and all V001–V020 bytes remain unchanged, with explicit tests for unexpected writes and denial paths. The whole-database unexpected-write proof is preserved for every table except the intentionally written `audit.audit_access_event` (§8.5, §12.5).

### 1.4 User scope decisions (binding, Control "User scope decision 1A/2A")
- **1A** — Filter-level authentication rejection on the exact audit-read route is **in PA46**. Missing, invalid, expired or foreign-audience bearer rejection before the controller must produce exactly one `AUDIT_READ_DENIED` access event with `actor_type=SERVICE` and a null actor id, preserve the existing 401/error wire contract, and fail closed if the event cannot be committed. Wrong-path and wrong-method requests are not audit reads and remain outside this event path. No `SECURITY_AUTH_DENIED` or `SECURITY_AUDIENCE_MISMATCH` append-fact work is authorized.
- **2A** — PA46 may amend `docs/14` in-band to document `audit.audit_access_event`, its dictionary/lifecycle/ownership/ACL and the necessary revised closure/count assertions. The amendment is limited to what this schema addition necessarily changes; unrelated schema history and accepted decisions remain intact. The exact amendment is §11 of this plan. `docs/14` is in the implementation path inventory (§10.4) and is **not** deferred.

### 1.5 Non-goals / scope boundary (binding, Control "Binding non-goals")
- No `SECURITY_SENSITIVE_READ` or `SECURITY_REDACTION_BLOCKED` persistence; no `SECURITY_AUTH_DENIED`/`SECURITY_AUDIENCE_MISMATCH` append-fact work (1A).
- No R12 `occurred_at` storage-constraint remediation (no range/precision CHECK added to any table).
- No independent ACL hardening/fix; the only ACL change is the intrinsic, minimal, explicitly enumerated grant required for these two events (§5).
- No audit-fact schema redesign, historical backfill, snapshot repair, read-model/cache, UI, filters, export, live-tail.
- No changes to V001–V020 (byte-identical), unrelated roles/grants, unrelated endpoints, or production-readiness claim. A new migration is additive.
- The later independent ACL/database and security remediation units retain their original ownership.
- No new role, no new role-graph SET/membership edge, no new named Modulith interface, no new HTTP endpoint, no OpenAPI change.
- No access-event read endpoint, read model, index for retrieval, or retention/purge implementation in this slice (residuals R-PA46-08/10, §14).

---

## 2. First-principles judgment and direct code evidence

### 2.1 What exists today (PROVEN)
- `audit.audit_fact` is created under `SET LOCAL ROLE audit_owner` with an append-only row trigger and a SECURITY DEFINER append function; `audit_reader_role` has SELECT only; six runtime roles have EXECUTE on `audit.append_fact` (`backend/src/main/resources/db/migration/V001__platform_schemas_roles_idempotency_outbox_audit.sql:392–437,528–534`). There is **no** generic `platform.access_event` table and **no** audit access-event table anywhere in V001–V020 (verified by reading all 20 migrations).
- `sharing.share_access_event` is sharing-owned, scoped to `event_domain='SHARE_ACCESS'` with FKs into sharing tables (`docs/14:491,2457–2498`; `V009__sharing.sql`). It cannot be commandeered for audit events. PA46 therefore designs a new audit-owned table, not a reuse.
- The PA45 read service executes the read inside a **read-only** `REPEATABLE_READ` `REQUIRES_NEW` transaction on a guarded read pool, switching `operations_iam_role → audit_reader_role → operations_iam_role → NONE` (`DefaultOperationsAuditReadService.java:48–110`; `OperationsReadContext.java`; `OperationsSubjectReadPersistenceConfiguration.java:86–112`). The reader adapter `JooqOperationsAuditReader.java` (65 lines) only SELECTs `audit.audit_fact` under `Role.AUDIT`. This path is provably zero-write today (PA45 container ITs assert whole-DB inventory unchanged, `OperationsAuditFactsReadIT.java:22–29,203–218,294–309,311–358`).
- The read pool is `operationsSubjectReadDataSource`: `maximumPoolSize(4)`, `minimumIdle(0)`, `connectionTimeout(3000)`, `initializationFailTimeout(-1)`, wrapped by `GuardedReadDataSource` which evicts on any session drift and exposes `assertClean()` (`OperationsSubjectReadPersistenceConfiguration.java:69–84,172–231`). The same configuration already hosts a **read-write** catalog-sale append template `operationsSubjectReadCatalogSaleTransactionTemplate` (`REQUIRES_NEW`, `READ_COMMITTED`, `readOnly=false`, timeout 5, `assertClean()` finally-wrapper) (`:114–141`). This is the in-module precedent for a read-write append on the guarded read pool.
- The command-side `operationsLifecycleTransactionTemplate` lives in `activation_consent/internal/operations/OperationsLifecyclePersistenceConfiguration.java:24–58`, is gated on a **different** feature flag `onecall.operations-lifecycle.enabled`, uses its own pool/login, and has no `GuardedReadDataSource` cleanup discipline. It is owned by another module/flag (§7.2 rejects it for this slice).
- `OperationsBoundaryFilter` generates one trace UUID per request (`:43–44`), authenticates via `EmployeeBearerAuthenticator.authenticate(...)` (`:70`), and writes a 401 problem on `Failure(UNAUTHENTICATED)` before the controller (`:103`). `EmployeeBearerAuthenticator.java:17–34` throws `Failure(UNAUTHENTICATED)` for missing/malformed/duplicate bearer, failed verification, or foreign audience, and `Failure(SERVICE_UNAVAILABLE)` for verifier unavailability. The fixture's `"wrong"` token verifies to a `onecall:customer-session:v1` session (`OperationsAuditReadFixture.java:154`) and is rejected at the filter; the `"missing"` token verifies with the correct audience but has no employee row (`:152`). Therefore service-level audience mismatch (`DefaultOperationsAuditReadService.java:113`) is **unreachable via HTTP** (defensive only); service-level missing-row (`:115`) **is** reachable.
- `OperationsSubjectReadService.Code` (read-side) = `{CURSOR_INVALID, CURSOR_FILTER_MISMATCH, UNAUTHENTICATED, FORBIDDEN, NOT_FOUND, VALIDATION_FAILED, RATE_LIMITED, SERVICE_UNAVAILABLE, INTERNAL}` (`OperationsSubjectReadService.java:57–58`). `RATE_LIMITED` is declared but never emitted on this route (`OperationsProblemWriter.java:40,45`). The filter uses the separate `OperationsSubjectLifecycleService.Code` enum.
- `DefaultOperationsAuditReadService.execute` sets a 5-second deadline (`:83`) and enforces it at seven `budget(deadline)` checkpoints; `OperationsAuditReadBoundaryTests.java:65` pins `budget(deadline)` to exactly 8 splits (7 checkpoints) and `:66` pins `5_000_000_000L` to exactly 2 occurrences.

### 2.2 What PA46 must add (PLANNED)
One additive migration `V021__audit_access_event.sql`; one audit-owned append-only table `audit.audit_access_event`; one SECURITY DEFINER append function `audit.append_access_event`; one intrinsic EXECUTE grant to the existing `operations_iam_role`; one named-interface port + owner adapter; a dedicated read-write append transaction after the unchanged read-only reader transaction; a filter-level denial write point on the exact audit-read route (1A); deterministic request-trace identity with fingerprint replay/conflict; exact lifecycle constraints; and the docs/14 in-band amendment (2A). V001–V020 and OpenAPI remain frozen.

---

## 3. Persistence model and public interface (PLANNED)

### 3.1 New migration
- Exact file: `backend/src/main/resources/db/migration/V021__audit_access_event.sql`.
- Number justification: V020 is the current highest; the next additive version is `021`. Name follows the frozen `Vnnn__snake_case.sql` convention. V001–V020 remain byte-identical (success signal 5; proven by the byte-identity guards in §12.4).
- The migration is applied once by Flyway; it is **not** written to be re-runnable as raw SQL against an already-provisioned schema (no `IF NOT EXISTS`), matching V001–V020 style. The PA25 `check` mode and the upgrade ITs prove the exact post-state.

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

Exact DDL (PLANNED, full content of the table/trigger portion):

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

- Append-only strategy: reuse the existing `audit.reject_row_mutation()` (`V001:425–433`, SECURITY INVOKER, `search_path=audit, pg_temp`, PUBLIC revoked, already in the PA25 routine manifest). It only `RAISE EXCEPTION 'AUDIT_APPEND_ONLY' USING ERRCODE='P0001'`, so it is valid for both row triggers (UPDATE/DELETE) and the statement-level TRUNCATE trigger. Reuse avoids creating a second trigger function (minimal routine surface). The row trigger mirrors `trg_audit_fact_immutable` (`V001:435–437`); the TRUNCATE trigger is **added** because the binding requires TRUNCATE rejection and `audit.audit_fact` itself has no TRUNCATE trigger (PROVEN: `V001:435–437` is UPDATE/DELETE only).
- **Privilege vs trigger semantics (Reviewer A finding 3, Reviewer B finding 8; precise rule):** PostgreSQL checks table privileges **before** firing row/statement triggers. No runtime role has any DML grant on the table (§5), so a runtime role's direct `INSERT`/`UPDATE`/`DELETE`/`TRUNCATE`/`SELECT` is denied by privilege with SQLSTATE **42501** and never reaches the trigger. Only a role that holds the privilege (the owner `audit_owner`, or a superuser) reaches the trigger and gets **P0001** `AUDIT_APPEND_ONLY`. Tests assert exactly this split (§12.3); they never assert both codes for the same actor/operation.
- No FK: `actor_id` intentionally has no FK to `operations_iam.employee_account`, mirroring `audit.audit_fact.actor_id` (PROVEN: `V001:394–418` has no FK). Justification: append-only audit rows must not be blocked or cascaded by domain-row lifecycle; a cross-schema FK would add a `REFERENCES` privilege dependency and a deletion coupling the audit design avoids. `SERVICE` denials carry null `actor_id` by design.
- No secondary indexes: the only access path in scope is the append function's `ON CONFLICT (trace_id)`/`SELECT … WHERE trace_id` (uses the UNIQUE constraint) and the PK. There is no read/query endpoint for access events in this work unit (non-goal), so actor/time indexes would be unneeded design.

#### 3.2.1 Deliberate actor/reason narrowing vs docs/17 (Reviewer B finding 8)
`docs/17:669` freezes the `AUDIT_READ_DENIED` actor domain as `SERVICE/EMPLOYEE` for *any* audit-read rejection. The lifecycle CHECK above is a **deliberate strict subset** of that domain, chosen to match exactly the denial classes this slice persists:
- `SERVICE` + `UNAUTHENTICATED` + null actor — the filter-level credential rejection (1A) and the service missing-employee-row rejection;
- `EMPLOYEE` + `{FORBIDDEN, VALIDATION_FAILED, CURSOR_INVALID, CURSOR_FILTER_MISMATCH}` + non-null actor — the authenticated-employee denials.

This narrowing is intentional, not derived: it forbids arbitrary action/reason codes (binding success signal 1) and encodes the exact §6.1 mapping in database rules. **Extension cost (stated explicitly):** any future in-domain case not covered here — e.g. a `SERVICE`-actor `FORBIDDEN`, a new reason class, or the `docs/17:656/657` `SECURITY_AUTH_DENIED`/`SECURITY_AUDIENCE_MISMATCH` outcomes expressed for this route — requires a new additive `V0NN` migration that relaxes `ck_audit_access_event_reason`/`ck_audit_access_event_lifecycle`, plus the matching adapter/service mapping change (§6.1.1). That extension is owned by the later security audit-conformance unit (R-PA46-11), not by PA46. The narrowing and its cost are recorded in the docs/14 dictionary (§11) so the schema source of truth documents the choice. A container case asserts the intended narrowness: a `SERVICE`+`FORBIDDEN` append is rejected by design (`AUDIT_ACCESS_ARGUMENT_INVALID`), not by accident (§12.3).

#### 3.2.2 Unreachable conflict branch re-characterized (Reviewer B finding 8)
The append function's `INSERT … ON CONFLICT (trace_id) DO NOTHING` followed by `SELECT … FOR UPDATE` (§3.3) runs under `READ_COMMITTED`. `ON CONFLICT DO NOTHING` skips only when a concurrent inserter **committed**; the follow-up locked read therefore always finds the row (deletion is impossible by trigger and by privilege). The `IF NOT FOUND` branch is consequently **unreachable under the append-only/privilege model** and is retained only as defence-in-depth against an anomalous state that cannot occur in normal operation. It is labelled defensive; **no container test claims to reach it via realistic concurrency**. The reachable conflict path is the fingerprint-mismatch branch (§3.3 step 5), which §12.3 proves. The adapter still maps the defensive raise to `SERVICE_UNAVAILABLE` (fail closed) so that, were the invariant ever violated, the request fails closed rather than fabricating an id.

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
        -- Defence-in-depth only; unreachable under READ_COMMITTED + append-only (§3.2.2).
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

- `SECURITY DEFINER` is **required**: no runtime role gets direct INSERT/SELECT/UPDATE/DELETE on the table; the function (owner `audit_owner`) is the sole write interface, exactly like `audit.append_fact` (`V001:453`) and `platform.outbox_append` (`V001:296`). `SET search_path = audit, pg_temp` pins resolution (matches the frozen routine-config convention asserted by PA25 `expected_routines`, `pa25-runtime-identities.sql:3696,3721–3726`).
- Non-recursion (binding): the body touches only `audit.audit_access_event`; it never calls `audit.append_fact` and never inserts into `audit.audit_fact`. Proven by container test (§12.3) and by the production-source boundary guard forbidding the string `append_fact` in the new adapter (§12.6).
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
  The record carries the immutable identity/content inputs; the fingerprint is derived deterministically by the adapter (§4.2), not supplied by callers. `toString()` is redacted to avoid the R14-class stringification leak.
- Owner adapter (in `operations_audit`, the audit owner module):
  `backend/src/main/java/com/onecall/core/operations_audit/internal/operationsread/JooqOperationsAuditAccessEventAppender.java` — `@Component("operationsAuditAccessEventAppender")`, `@Profile("persistence")`, `@ConditionalOnProperty(prefix="onecall.operations-subject-read", name="enabled", havingValue="true")`, `@Lazy`, implementing `OperationsAuditAccessEventPort`. It owns the write transaction (§7.3), the role witness/restoration, the canonical fingerprint, the single `SELECT audit.append_access_event(...)` call, and a non-throwing PII-free operator failure signal (§7.6). It mirrors `JooqCatalogSaleLifecycleRepository`'s witness discipline but is scoped to one append.
- The service orchestrates via `ObjectProvider<OperationsAuditAccessEventPort>` (same wiring style as the existing `ObjectProvider<AuditReader>`, `OperationsAuditReadConfiguration.java:28`). The filter receives the same `ObjectProvider<OperationsAuditAccessEventPort>` for the 1A write point (§6.1.2).

---

## 4. Deterministic identity, idempotency, and conflict (PLANNED)

### 4.1 Identity
- The event identity is the request trace UUID (`trace_id`), generated once at the boundary (`OperationsBoundaryFilter.java:43–44`, PROVEN) and passed unchanged through the controller → service → adapter → function. For the filter-level 1A path the same boundary trace is used (the filter generates it before authentication). UNIQUE `uq_audit_access_event_trace` enforces **at most one access event per HTTP request** (success or denial, never both).
- Determinism: for a given request the trace is fixed; an internal retry of the append for the same request reuses the same `trace_id` and the same captured `occurred_at`/outcome, so the append is deterministic and idempotent. A new HTTP request is a new logical access (new trace → new event); there is no client idempotency key in the frozen PA45 contract (PROVEN: `OperationsAuditReadRequest.java` allows only `cursor`/`limit`), and the contract is not changed. This is the Controller-accepted reading of "deterministic identity / exact retry is idempotent" (Reviewer B open question 1): identity is server-derived per request, not client-supplied; a client retry is a new request and legitimately a new event.
- Immutable inputs bound by the fingerprint: `action_code`, `actor_type`, `actor_id`, `object_type` (constant `AUDIT`), `reason_code`, `occurred_at`, `trace_id`. `occurred_at` is captured **once** per service call (microsecond-truncated) and reused on any internal retry, so replay does not manufacture a false conflict.

### 4.2 Canonical fingerprint (computed in the adapter)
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
`occurred_at` is formatted with `DateTimeFormatter.ISO_INSTANT` after `Instant.truncatedTo(ChronoUnit.MICROS)` (PostgreSQL `timestamptz` microsecond precision; matches PA45 microsecond alignment, `DefaultOperationsAuditReadService.java:137–141`). Unit tests assert the exact canonical bytes and digest for representative success/denial events (§12.2).

### 4.3 Replay / conflict algorithm (function-level, mirrors `platform.outbox_append`)
1. `INSERT … ON CONFLICT (trace_id) DO NOTHING RETURNING id`. If inserted → return new id (first outcome).
2. Else `SELECT id, request_fingerprint … WHERE trace_id = ? FOR UPDATE`.
3. If not found → raise `AUDIT_ACCESS_EVENT_CONFLICT` (defence-in-depth; unreachable per §3.2.2; fail closed).
4. If stored fingerprint equals the supplied fingerprint → return the stored id (exact replay; no duplicate; first outcome wins).
5. Else → raise `AUDIT_ACCESS_EVENT_CONFLICT`. No second row, no partial effect (the function performs a single INSERT; the conflict path raises before any other write; the surrounding transaction rolls back).
- Same identity + changed content (any of action/actor/reason/occurred_at) ⇒ stable conflict, proven by container test (§12.3). The adapter maps `AUDIT_ACCESS_ARGUMENT_INVALID` and `AUDIT_ACCESS_EVENT_CONFLICT` (and any SQL/data-access failure) to `Failure(SERVICE_UNAVAILABLE)`; the service then applies the fail-closed response precedence (§6.4).

---

## 5. Exact ACL / role / grant / default-privilege design (PLANNED unless marked PROVEN)

### 5.1 Roles and graph — unchanged (PROVEN preserved)
- No `CREATE ROLE`, no `GRANT role TO role`, no new SET/membership edge. The PA25 graph stays exactly 7 logins / 12 membership edges / 8 `pa36_operations` SET edges (`OperationsAuditReadRoleLeastPrivilegeIT.java:31–33`; PA25 `:4085,4096,4322`). The append runs under the existing `operations_iam_role` SET edge.
- `audit_reader_role` stays SELECT-only on `audit.audit_fact` (`V001:533`, PROVEN) and gets **no** privilege on `audit.audit_access_event`. The PA45 read surface is not widened; the reader cannot read access events (minimal surface; access-event read model is a non-goal).

### 5.2 The single intrinsic ACL delta
- One new grant: `GRANT EXECUTE ON FUNCTION audit.append_access_event(uuid, timestamptz, text, text, uuid, text, text) TO operations_iam_role`. `operations_iam_role` already has USAGE on schema `audit` (`V001:532`, PROVEN), so no schema grant is added.
- No runtime role gets any table DML or SELECT on `audit.audit_access_event`; `REVOKE ALL … FROM PUBLIC` removes the default PUBLIC EXECUTE on the function and the default PUBLIC table privileges. The owner `audit_owner` retains owner privileges (as for `audit.audit_fact`); the function is the sole runtime write interface.
- No `ALTER DEFAULT PRIVILEGES` is added or changed (PROVEN: none exists in V001–V020 for the audit schema; the PA25 `pg_default_acl` check stays empty).
- **Exact ACL arithmetic (PROVEN by PA25 mechanics):** PA25 `actual_acls` counts ACL rows whose grantee is a managed role, or PUBLIC, or whose grantor is a boundary role (`pa25-runtime-identities.sql:4141–4166`). Owner roles (`audit_owner`) are **not** in `managed_names`/`boundary_names` (`:4006–4008`), so the new table's owner-default ACL rows and the function's owner-self EXECUTE row are excluded. `REVOKE ALL FROM PUBLIC` removes the PUBLIC rows. The only counted new row is `operations_iam_role|routine|audit.append_access_event(uuid,timestamp with time zone,text,text,uuid,text,text)||EXECUTE|audit_owner|false`. Hence the frozen ACL set grows by **exactly one** tuple: 449 → 450. The new table contributes zero counted rows; the two triggers contribute none.

### 5.3 PA25 script frozen-manifest edit (current-state) and the historical-reconstruction sub-plan
The live script `backend/ops/postgresql/pa25-runtime-identities.sql` is edited as follows (current-state; exact sites re-measured at fix time):
- `$frozen$` array (ends `:3564`): append exactly one single-line 7-element tuple after the V020 block, preserving the 449 prefix:
  `["operations_iam_role","routine","audit.append_access_event(uuid,timestamp with time zone,text,text,uuid,text,text)","","EXECUTE","audit_owner",false]`
  (The 7th element `false` mirrors the V020 single-line convention; `expected_resolved` reads only `item->>0..5` and hard-codes `false`, `:4127–4134`, so the shape is consistent. The cut token used by the reconstruction helper is `,\n  ["operations_iam_role","routine","audit.append_access_event` — unique in the file.)
- `$history$` array (ends `:3695`): append exactly one single-line entry after the V020 entry (`:3694`):
  `["021","V021__audit_access_event.sql",<CRC32>,"audit access event"]`
  where `<CRC32>` is the Flyway CRC32 of the actual V021 file bytes, computed at implementation time (precedent `CustomerCatalogOfferReadAclBoundaryTests.java:104–107`). Cut token: `,\n  ["021",`.
- `$routines$` map (`:3696`): add one entry after `audit.append_fact` (`:3721–3726`):
  `"audit.append_access_event": { "security": true, "config": ["search_path=audit, pg_temp"] }`
  (serialized in the existing multi-line style). Removal token for reconstruction: the exact block `  "audit.append_access_event": {\n    "security": true,\n    "config": [\n      "search_path=audit, pg_temp"\n    ]\n  },\n` → `""` (unique).
- Guard literals: the three `<> 449` guards (`:4135`, `:4136`, `:4166`) become `<> 450`; the one `<> 20` history guard (`:4040`) becomes `<> 21`. (Fix-0 miscounted these as "two `<> 449` guards" while citing three sites; the correct count is **three** `<> 449` sites and **one** `<> 20` site.)
- Role-graph region (`:4085,4096,4322`, `edge_count <> 12`, `memberships=12`, the `shared_context_targets`/`external_names[4]` lines) is **unchanged** (no new edge).

#### 5.3.1 Historical PA25 reconstruction is a generator, not a stored artifact (Reviewer A finding 2, Reviewer B finding 2)
`CustomerCatalogOfferReadPrivilegesIT.historicalV019Pa25Script()` (`:79–122`) and `historicalV018Pa25Script()` (`:123–160`) **derive** historical scripts at test time from the live file by exact-token surgery, then pin SHA-256 over the derived bytes. They are consumed by real container upgrade ITs that copy the derived script into PostgreSQL and run `apply`+`check`. After the §5.3 live edit the derivation must be updated so the derived historical bytes stay **bit-identical**. The exact algorithm:

**`historicalV019Pa25Script()` (modified):**
1. `:86` `assertThat(rows.size()).isEqualTo(449)` → `isEqualTo(450)`.
2. `:88` `for (int index = 432; index < 449; index++)` → `index < 450`. The `appended` set assertion (`:90`) is split: rows `[432,449)` must equal `CustomerOrderReadPrivilegesIT.orderReadDeltaOracle()` (17 V020 tuples); row `449` must equal the single new PA46 tuple constant (asserted explicitly).
3. **Two-tuple cut:** first cut the V021 tuple at `,\n  ["operations_iam_role","routine","audit.append_access_event` (new, unique), then cut the V020 block at the existing `,\n  ["customer_iam_role","column","catalog_order.customer_order"` (`:93`). Result: 432 tuples (the V019-era state).
4. `:100` `historyRows.size()).isEqualTo(20)` → `isEqualTo(21)`; `:101–102` `get(19)`=`020`/`V020…` → `get(20)`=`021`/`V021__audit_access_event.sql`.
5. **Two-history-entry cut:** first cut at `,\n  ["021",` (new), then at the existing `,\n  ["020",` (`:103`). Result: 19 entries (V019-era).
6. `:106–108` token list becomes `jsonb_array_length(expected_resolved) <> 450`, `count(DISTINCT value) FROM jsonb_array_elements(expected_resolved)) <> 450`, `jsonb_array_length(coalesce(actual_acls, '[]'::jsonb)) <> 450`, `count(*) FROM public.flyway_schema_history) <> 21`; each still asserted `indexOf == lastIndexOf && isNotNegative()`, then rewritten `450→432` / `21→19`.
7. **New routine-removal step:** remove the `audit.append_access_event` `$routines$` block (token above) so the derived V019-era script has no PA46 routine. This step is inserted before the role-graph deltas.
8. `:110–115` role-graph deltas (shared_context_targets, ARRAY membership, `edge_count <> 12→11`, removal of the `('audit_reader_role', external_names[4]),` line, `memberships=12→11` echoes) are **unchanged** (PA46 adds no edge).
9. `:120` SHA-256 pin `ae0261bf90f916323bd387ca5dc314ab425576b6a17560408e9bf9fee2db7e47` (LF) is **unchanged** — it is the immutable historical V019-era digest. The derived bytes must still hash to it; this is the proof that the reconstruction stayed byte-identical.

**`historicalV018Pa25Script()` (UNCHANGED):** it derives from `historicalV019Pa25Script()` output (`:124`), which is byte-identical after the fix. Its assertions (`:130` 432, `:132` index 410..432, `:137` cut token, `:140` 410, `:146` 19, `:149` cut, `:152–155` 432→410/19→18) and SHA pins (`:156` `8f02d4d4842e734f10eac0c15b431afa16eb062790773b8696ae0de67d63b451` LF, `:158` `b5e4bbdea2830effbbd244f15f00d2f69a950e625cae1a4cf51559bb29eddcc9` CRLF) all stay **byte-identical**. No edit is needed; its green SHA pins are the chain proof.

**Immutable historical digests (must not change):** V019-era LF `ae0261bf…`; V018-era LF `8f02d4d4…`, CRLF `b5e4bbde…`. The V018-era 410-tuple/18-history and V019-era 432-tuple/19-history targets are historical and stay.

**Consumers of the derived scripts (all must stay green; enumerated):** `CustomerCatalogOfferReadPrivilegesIT` (`:173` V018 → `/tmp/pa40a-old.sql`, `:178` V019 → `/tmp/pa27-identities.sql`, `:459` `pa25ApplyAndCheckRequireNineteenHistoryAndExact432Oracle`); `CustomerOrderReadPrivilegesIT.historicalProvision()` (`:76` V019 → `/tmp/pa42-historical.sql`) and `v020HasOnlyExactSeventeenTupleDelta()` (`:109`); `CustomerCatalogOfferReadAclBoundaryTests.historicalPa25()` (`:45–48`) and `pa25PinsNineteenHistoryAndIndependent432TupleOracle` (`:98–109`); `EvidenceRoleIvrAssociationAclBoundaryTests.pa25UsesExactEighteenHistoryAndIndependent410TupleOracle` (`:107–118`); `ActivationCommandRoleLeastPrivilegeIT` (`:98`); `OperationsIvrSessionReadsIT`; `CustomerOrderCreationBoundaryTests`; `EvidenceRoleIvrAssociationAclIT`.

**Dedicated reconstruction guard (new assertion, non-vacuity):** a test asserts the reconstructed V019-era and V018-era scripts hash to the immutable digests **before and after** the PA25 edit (the SHA pins already do this; the plan additionally requires the two-tuple/two-history cut and routine-removal steps to be covered by the existing `indexOf==lastIndexOf` uniqueness assertions so a malformed cut fails loudly rather than silently producing wrong bytes).

#### 5.3.2 `current449Oracle` → `current450Oracle` decision per call site (Reviewer B finding 2)
`CustomerOrderReadPrivilegesIT.current449Oracle()` (`:35–44`) is retained as the **historical V020-state** oracle (432 + 17 = 449). A new `current450Oracle()` = `current449Oracle()` + the single PA46 tuple (450) is added and hosts the current-state assertion. Each call site is classified:

| file:site | current assertion | classification | target |
| --- | --- | --- | --- |
| `CustomerOrderReadPrivilegesIT.java:35–44` | defines 449 oracle | historical definition | keep `current449Oracle`; add `current450Oracle` |
| `CustomerOrderReadPrivilegesIT.java:90–107` `freshAndV019UpgradeReachTwentyMigrationsAnd449Tuples` | `upgrade()` to latest; `start(null)`; 449/20 | current-state | `upgrade()` migrates 019→021 (`migrationsExecuted` 1→2); latest assertions → `current450Oracle`/21; method renamed (CI manifest); historical V020 proof preserved by the raw-replay method below |
| `CustomerOrderReadPrivilegesIT.java:109–121` `v020HasOnlyExactSeventeenTupleDelta` | live 449 vs historical 432 prefix | current-state | live `currentTuples` 449→450; `subList(0,432)` prefix unchanged; add `subList(432,449)`==V020 delta and row 449==PA46 tuple; `fixture.provision()` runs after full migration to 21 |
| `CustomerOrderReadPrivilegesIT.java:123–140` `v020ReplaysOldAndCompleteStatesExactly` | start("019")+raw V020 replay; 449; history 19 | historical (V020-era raw replay) | unchanged (no Flyway latest migrate; raw V020 SQL replay keeps 449/19) |
| `CustomerOrderReadPrivilegesIT.java:179` | `current449Oracle` after raw replay | historical | unchanged |
| `OperationsAuditReadRoleLeastPrivilegeIT.java:38` | `hasSize(449)==current449Oracle` | current-state | `hasSize(450)==current450Oracle` |
| `OperationsTrialPolicyReadRoleLeastPrivilegeIT.java:38` | 449 | current-state | 450/current450Oracle |
| `OperationsOrderReadRoleLeastPrivilegeIT.java:38` | 449 | current-state | 450/current450Oracle |
| `OperationsCatalogProductReadRoleLeastPrivilegeIT.java:114` | 449 | current-state | 450/current450Oracle |
| `OperationsLifecycleRoleLeastPrivilegeIT.java:117` | decompose 449 (remove operations_iam_role/ivr_role) → historical 290 | historical decomposition | keep 449 decomposition; the PA46 tuple is `operations_iam_role|` and is removed by the existing `removeIf`, so the historical recovery is unaffected; add a separate current-state 450 assertion if the method asserts latest ACL |
| `ActivationCommandRoleLeastPrivilegeIT.java:98` | decompose 449 → historical | historical decomposition | keep 449 (PA46 tuple removed by `removeIf`); unchanged |
| `CustomerBusinessNumberReadPrivilegeIT.java:159` | iterate `current449Oracle` for denial probes | current-state | iterate `current450Oracle` (probes must cover the new routine) |
| `EvidenceRoleIvrAssociationAclIT.java:621` | ladder 018→410, 019→432, start(null)→449 | current-state at latest | start(null)→`current450Oracle`; extend ladder 020→449 then latest→450 |
| `EvidenceRoleIvrAssociationAclIT.java:654,713–714` | latest 449 | current-state | 450/current450Oracle |
| `ProductionDatabaseIdentityProvisioningIT.java:1400` | decompose 449→432→410; `actual.size()==449` | mixed | decomposition stays historical (449→432→410); the `actual` latest-state equality → 450/current450Oracle |
| `EvidenceRoleIvrAssociationAclBoundaryTests.java:111–112` | `tuples(current,"frozen")` 449 | current-state | 450 |
| `CustomerEvidenceBoundaryTests.java:193` | `provisioned` 449 | current-state | 450 |

`CustomerOrderReadPrivilegesIT` additionally gains a new current-state method `v021HasOnlyExactOneTupleDelta`: `fixture.start("020")` → assert `current449Oracle` (historical V020 state) → migrate to latest (1 migration) → assert `current450Oracle` and delta == the single PA46 tuple → `fixture.provision()` (live script `check` passes at 21/450). This proves the V021 delta at the database level without requiring a historical V020 script.

### 5.4 Post-state ACL/identity assertions (PLANNED)
- `current450Oracle()` equality; the single new tuple present; `audit_reader_role` SELECT-only on `audit.audit_fact` preserved and denied SELECT/INSERT/UPDATE/DELETE/TRUNCATE on `audit.audit_access_event` (42501); `operations_iam_role` EXECUTE-only on the new function and no direct table DML; `pa36_operations` login (NOINHERIT) denied direct `SELECT audit.append_access_event(...)` without `SET ROLE` (42501) — keeps `DatabaseRuntimeAclRbacHardeningIT.java:499–500`'s dynamic routine-denial sweep green for the new routine.
- `audit.audit_access_event` relowner = `audit_owner`; the two triggers exist with `tgfoid = audit.reject_row_mutation` and `tgenabled='O'`; no default ACL rows.
- Role restoration: after the append transaction, `current_user = session_user = pa36_operations`, `transaction_read_only` back to the pool baseline, timeouts reset (PROVEN pattern: `OperationsAuditReadFixture.clean():297–308`; `JooqCatalogSaleLifecycleRepository.restore()`).

---

## 6. Success/DENIED lifecycle, write points, precedence (PLANNED)

### 6.1 Exact lifecycle enumeration and the single Code → action/actor/reason mapping
Writes exactly one `AUDIT_READ` (actor `EMPLOYEE`, `actor_id = caller.employeeId`, `reason_code` null):
- Any 200 page from `list`, **including the empty page** (`DefaultOperationsAuditReadService.java:70` returns an empty page; a successful read still occurred).

Writes exactly one `AUDIT_READ_DENIED` per the mapping below. **This is the single explicit service/filter `Code -> (action, actor_type, actor_id, reason_code)` mapping** (Reviewer A finding 5, Reviewer B finding 8):

| source | code | action | actor_type | actor_id | reason_code | reachability |
| --- | --- | --- | --- | --- | --- | --- |
| filter `EmployeeBearerAuthenticator` (1A) | `UNAUTHENTICATED` (lifecycle Code) | `AUDIT_READ_DENIED` | `SERVICE` | null | `UNAUTHENTICATED` | reachable: missing/invalid/expired/foreign-audience bearer on exact `GET /api/v1/operations/audit` |
| service `DefaultOperationsAuditReadService.java:115` | `UNAUTHENTICATED` | `AUDIT_READ_DENIED` | `SERVICE` | null | `UNAUTHENTICATED` | reachable: verified audience, missing employee row (`"missing"` token) |
| service `:113` | `UNAUTHENTICATED` | `AUDIT_READ_DENIED` | `SERVICE` | null | `UNAUTHENTICATED` | defensive only: audience mismatch is rejected at the filter, unreachable via HTTP; mapping retained for defence-in-depth, no duplicate event (UNIQUE trace) |
| service `:122` | `FORBIDDEN` | `AUDIT_READ_DENIED` | `EMPLOYEE` | `caller.employeeId` | `FORBIDDEN` | reachable: verified-but-DISABLED employee |
| `OperationsAuditReadRequest.java:76` | `VALIDATION_FAILED` | `AUDIT_READ_DENIED` | `EMPLOYEE` | `caller.employeeId` | `VALIDATION_FAILED` | reachable: request parse rejection |
| `OperationsAuditCursorCodec.java:102` | `CURSOR_INVALID` | `AUDIT_READ_DENIED` | `EMPLOYEE` | `caller.employeeId` | `CURSOR_INVALID` | reachable: malformed cursor |
| `OperationsAuditCursorCodec.java:86` | `CURSOR_FILTER_MISMATCH` | `AUDIT_READ_DENIED` | `EMPLOYEE` | `caller.employeeId` | `CURSOR_FILTER_MISMATCH` | reachable: cursor filter digest mismatch |

Actor rule justification: `UNAUTHENTICATED` arises before/without a trusted current employee identity (filter credential rejection, audience mismatch, or absent row), so the denying principal is the service itself → `SERVICE`/null (allowed by `docs/17:669`, and mandated by 1A for the filter path). `FORBIDDEN` arises only after audience + row + id verification (`:117–122`), and input/cursor denials occur only after authority passes (`:85–91`), so the employee identity is trusted → `EMPLOYEE`/`caller.employeeId`. The DB lifecycle CHECK (§3.2) encodes exactly this mapping.

Writes **no** event (enumerated):
- `SERVICE_UNAVAILABLE` (context enter failure, budget exhaustion, dependency/SQL failure, malformed authority row, missing properties/port, verifier unavailability) — infrastructure failure, not an authorization/input denial; the persistence path may itself be unavailable. No event.
- `INTERNAL` (malformed audit row, non-port `IllegalArgumentException`, null result) — service fault, not a denial. No event.
- Filter `NOT_FOUND` (wrong path/method) and declared-but-never-emitted `RATE_LIMITED` — not an audit-read outcome. No event (1A: wrong-path/method is not an audit read).
- Controller defensive `UNAUTHENTICATED` when the principal is not an `OperationsRequestPrincipal` (`OperationsAuditReadController.java:48–51`) — unreachable via the filter on this path; no event. Characterized accurately as defensive (R-PA46-04), not a deferred policy gap.

#### 6.1.1 Service-code ↔ DB-CHECK two-sided synchronization (Reviewer A finding 5)
- The service denial set is exactly `{UNAUTHENTICATED, FORBIDDEN, VALIDATION_FAILED, CURSOR_INVALID, CURSOR_FILTER_MISMATCH}` — identical to the DB `ck_audit_access_event_reason` set. The mapping is implemented as a single shared enumeration (a package-private `DenialMapping` in the service or a constant map) so the service set and the persisted reason set cannot drift silently.
- **Extension rule (stated):** adding a new denial code to the persisted set requires (a) a new additive `V0NN` migration relaxing `ck_audit_access_event_reason`/`ck_audit_access_event_lifecycle`, (b) the adapter/service mapping entry, and (c) the docs/14 dictionary update. It is not a service-only change.
- **Unmapped-code fail-closed test (new, §12.2):** a unit test drives a denial code outside the mapped set (e.g. `RATE_LIMITED`, `NOT_FOUND`) and asserts the service attempts **no** append and rethrows the original code unchanged (no event, no silent 503). A second test asserts that if an unmapped reason were ever passed to the adapter, the function rejects it (`AUDIT_ACCESS_ARGUMENT_INVALID`) and the adapter maps that to `SERVICE_UNAVAILABLE` (fail closed), never persisting an invalid reason. This documents the 503 choice for an impossible unmapped append rather than leaving it silent.
- `RATE_LIMITED` dependency recorded: if a later unit wires 429s on this route, that unit must extend the CHECK + mapping via migration; PA46 records the dependency (R-PA46-11) so the future unit does not inherit a silent contradiction of success signal 2.

#### 6.1.2 Filter-level 1A write point — exact shape, ordering, trace reuse, no duplicate
- Location: `OperationsBoundaryFilter.doFilter`, REQUEST branch. Compute `boolean auditRead = read && "/api/v1/operations/audit".equals(path);` (this reuses the existing `read` boolean; it does **not** add a second `|| "/api/v1/operations/audit".equals(path)` occurrence, so the `OperationsAuditReadBoundaryTests` split pin on that exact `|| …` string stays at 2). The ERROR branch is untouched (byte-frozen R1).
- Wrap only the authenticate call:
  ```java
  OperationsRequestPrincipal principal;
  try {
      principal = new OperationsRequestPrincipal(authenticator.authenticate(request.getHeaders("Authorization")));
  } catch (Failure authenticationFailure) {
      if (auditRead && authenticationFailure.code() == Code.UNAUTHENTICATED) {
          // 1A: persist exactly one SERVICE/null UNAUTHENTICATED denial before the 401.
          try {
              accessEvents.getObject().append(new AccessEvent(trace, Instant.now().truncatedTo(MICROS),
                  "AUDIT_READ_DENIED", "SERVICE", null, "UNAUTHENTICATED"));
          } catch (RuntimeException appendFailure) {
              problems.write(response, Code.SERVICE_UNAVAILABLE, trace); // fail closed; no 401
              return;
          }
      }
      throw authenticationFailure; // outer catch writes the original 401 with the same trace
  }
  ```
  (`Code` here is the filter's `OperationsSubjectLifecycleService.Code`; `accessEvents` is the injected `ObjectProvider<OperationsAuditAccessEventPort>`; `getObject()` failing → caught → fail closed.)
- Ordering & trace reuse: the boundary trace (`:43–44`) is generated before authentication and is used for both the event and the 401 problem. The event commits **before** the 401 is emitted. Because authentication failure means `chain.doFilter` is never invoked, the service is never entered, so there is no second event; UNIQUE(trace_id) guarantees at most one event per trace even if a defensive service path were ever reached.
- Only `UNAUTHENTICATED` writes the filter event. Authenticator `SERVICE_UNAVAILABLE` (verifier unavailable) is infrastructure → no event, original 503 preserved.
- **Fail-closed when the event cannot be committed** (1A): any append failure — including a missing port bean (e.g. `onecall.operations-subject-read.enabled=false`, so the persistence-profile bean is absent) — yields `503 SERVICE_UNAVAILABLE` with the same trace, never a 401 without evidence. **Deliberate documented consequence:** with the read feature disabled, a credential probe of the audit route returns 503 (fail closed) rather than PA45's 401, because denial evidence cannot be persisted; this matches the existing flag-off behavior for valid tokens (controller `service()` → 503) and avoids a silent audit gap. A container case asserts this flag-off behavior (§12.4).
- Wrong-path/method (`read==false`) → `NOT_FOUND` before authentication → no event, zero business SQL (preserves `OperationsAuditFactsReadIT.rejectedRoutesAndMethodsReturnGeneric404WithoutBusinessPorts`).

### 6.2 A2 null projection and reader zero-write preservation (binding)
- `project(...)`/`validate(...)`/`occurredAt(...)` (`DefaultOperationsAuditReadService.java:126–175`) are **not** modified. A2 null semantics (SQL NULL → JSON null; non-projectable stored snapshot → JSON null; no raw leak) are unchanged and re-proven by the existing A2 regression tests (§12.5).
- The pure reader (`JooqOperationsAuditReader`, `audit_reader_role` scope) remains zero-write. Access-event persistence is a separate, explicit adapter/transaction; the reader adapter is not touched. The PA45 "zero-write" invariant is refined to: (a) every table **except** `audit.audit_access_event` is byte-unchanged by the read flow (whole-DB digest preserved, §8.5), (b) reader scope zero-write, (c) infrastructure-failure paths write nothing, while (d) success/denial each persist exactly one access event.

---

## 7. Transaction/pool boundary, deadline, capacity, operations (PLANNED)

### 7.1 Read transaction — unchanged
`operationsSubjectReadTransactionTemplate` (`REQUIRES_NEW`, `REPEATABLE_READ`, `readOnly=true`, `enforceReadOnly=true`, timeout 5) (`OperationsSubjectReadPersistenceConfiguration.java:86–112`, PROVEN). The pure reader scope (`audit_reader_role`) remains zero-write; no read-only role transaction is implicitly broadened (binding).

### 7.2 Pool / feature-flag ownership decision (Reviewer B finding 7)
**Decision: reuse the guarded read pool `operationsSubjectReadDataSource` with a new dedicated read-write append template, gated on the same `onecall.operations-subject-read.enabled` flag.** Justification:
- **Same feature-flag ownership:** an audit-read access event exists iff the audit-read feature exists. Gating persistence on the read flag is coherent — there is no audit read to record when the feature is off. The 1A filter path fails closed (503) when the port is absent (§6.1.2), so disabling the flag never produces an unrecorded 401.
- **Role-graph reachability:** the read pool login is `pa36_operations`, which already has the SET edge to `operations_iam_role` (the append role). No new role/edge is needed.
- **In-module precedent:** `operationsSubjectReadCatalogSaleTransactionTemplate` (`:114–141`) already performs a read-write append on this exact pool with the same `GuardedReadDataSource.assertClean()` discipline. The new template mirrors it.
- **Why the command-side `operationsLifecycle*` pool is rejected:** it is owned by `activation_consent/internal/operations`, gated on the **different** `onecall.operations-lifecycle.enabled` flag, uses a separate pool/login, and has no guarded cleanup. Reusing it would (a) couple audit-read persistence to an unrelated feature flag (audit reads would silently lose persistence when the lifecycle flag is off — the exact "silently gating audit persistence on read availability" failure inverted), (b) require new cross-module wiring and a new dependency edge, and (c) add a second pool borrowal against a different capacity budget. Although other audit *fact* appends run inside command transactions on owner pools, those are command-side writes co-located with their business transaction; the audit-read access event is a read-side outcome with no business write transaction, so the read-side guarded pool is the representative home. The independent ACL unit retains ownership of any longer-term pool/role-graph redesign (R-PA46-07).

### 7.3 Event transaction — new dedicated beans
In `OperationsSubjectReadPersistenceConfiguration` (the only configuration that already holds the guarded pool and `DataSourceTransactionManager`, and which `OperationsAuditReadBoundaryTests.java:170–173` forbids from appearing in `OperationsAuditReadConfiguration`):
- `operationsAuditAccessEventTransactionManager` — `DataSourceTransactionManager` on `operationsSubjectReadDataSource`, `setRollbackOnCommitFailure(true)`, `setEnforceReadOnly(false)` (mirrors `:116–123`).
- `operationsAuditAccessEventTransactionTemplate` — `REQUIRES_NEW`, `ISOLATION_READ_COMMITTED`, `readOnly=false`, timeout 5, with the same `GuardedReadDataSource.assertClean()` finally-wrapper as the catalog-sale template (`:126–141`). The adapter asserts these exact settings at construction (mirrors `CatalogSaleLifecycleConfiguration.java:20–21`).
- Sequencing: the event transaction runs **after** the read transaction completes (success commit or denial rollback), never nested inside it. Both are `REQUIRES_NEW` on the same pool; because the read transaction has already released its connection, the two borrowals are sequential per request, not simultaneous.
- Role switching inside the event transaction (explicit, verified): witness `session_user=pa36_operations`, `current_user=pa36_operations`, `autoCommit=false`, `readOnly=false`, isolation `READ_COMMITTED`, `pg_backend_pid`, `txid_current`; set `LOCAL statement_timeout='2000ms'`, `lock_timeout='250ms'`, `idle_in_transaction_session_timeout='5000ms'`; `SET LOCAL ROLE operations_iam_role`; assert `current_user=operations_iam_role`; call `SELECT audit.append_access_event(?::uuid, ?::timestamptz, ?::text, ?::text, ?::uuid, ?::text, ?::text)`; `SET LOCAL ROLE NONE`; assert `current_user=session_user=login`. Any assertion/SQL failure → rollback + `Failure(SERVICE_UNAVAILABLE)` (mirrors `JooqCatalogSaleLifecycleRepository.java:35–73,89–95`).

### 7.4 Deadline interaction (Reviewer B finding 7)
**Decision: add one `budget(deadline)` checkpoint immediately before the event append** in `DefaultOperationsAuditReadService.execute`, so an already-exhausted 5-second budget fails closed (`SERVICE_UNAVAILABLE`, no event, no page) rather than starting an append that cannot finish. This makes the budget cover the whole request including the append decision.
- Guard reconciliation: `OperationsAuditReadBoundaryTests.java:65` `budget(deadline)` split moves **8 → 9** (7 → 8 checkpoints); the comment "seven 5-second budget checkpoints" → "eight". `:66` `5_000_000_000L` stays at 2 occurrences. This is an enumerated §10.3 current-state guard edit, not a silent change.
- The event transaction's own timeout 5 and `statement_timeout=2000ms`/`lock_timeout=250ms` bound the append independently; the pre-append budget check prevents starting an append with no remaining request budget.

### 7.5 Capacity / latency (Reviewer B finding 7)
- Each audit read performs two sequential `REQUIRES_NEW` borrowals on a 4-connection pool (`connectionTimeout=3000`). Worst-case added latency is one extra borrowal + one append round-trip (bounded by `statement_timeout=2000ms`); total request latency stays within the 5-second budget plus the 3-second borrow timeout in the degraded case.
- Under ≥5 concurrent audit reads the second borrowal can wait up to 3s and, on timeout, convert an already-successful read into a fail-closed 503 (page dropped per §6.3). This is an **accepted availability ceiling**, recorded as R-PA46-12 with owner (capacity unit / `docs/18` growth inputs), not silently ignored.
- Container evidence (§12.4): (a) 4 concurrent audit reads (pool size) all return 200 with exactly one event each and no pool-timeout 503; (b) an injected pool-borrow timeout on the append yields 503 with no event and no page (fail closed, no false success). The >4 ceiling is disclosed as a residual rather than claimed away.

### 7.6 Operator-visible failure signal (Reviewer B finding 7, RR-PA46-B)
- The adapter emits a **non-throwing, PII-free** WARN log on any append failure with a fixed marker `OPERATIONS_AUDIT_ACCESS_APPEND_FAILED` and the failure class only (e.g. `CONFLICT`, `ARGUMENT_INVALID`, `SQL_FAILURE`, `POOL_TIMEOUT`); no trace content, actor id, reason payload, token or SQL text is logged. This distinguishes "audit trail is not being written" from "read database is slow" for an operator.
- The signal is best-effort: a logging failure never changes the fail-closed response. The response wire contract is unchanged (503 `SERVICE_UNAVAILABLE`). A metric/alert hookup is owned by the observability/security-operations unit (R-PA46-13); PA46 provides the named log marker as the minimal operator signal.

### 7.7 Response commit ordering (all-or-nothing observable behavior)
- Success: read txn commits (zero-write) → pre-append budget check → event txn commits `AUDIT_READ` → service returns page → controller serializes 200 (`OperationsAuditReadController.java:57–63`). If the event txn fails/rolls back → `Failure(SERVICE_UNAVAILABLE)` → 503; the page is **not** delivered. Because the read is provably zero-write, the observable outcome is exactly one of: (event committed ∧ 200 delivered) or (no event ∧ error). No partial event and no falsely delivered success (success signal 3).
- Denial: read txn rolls back (zero-write) → event txn commits `AUDIT_READ_DENIED` → service rethrows the original `Failure` → original PA45 status/code. If the denial event txn fails → `Failure(SERVICE_UNAVAILABLE)` → 503 (fail-closed; §6.4).
- Residual (disclosed, accepted fail-safe direction): if the event commits but controller serialization subsequently fails (`INTERNAL`), an `AUDIT_READ` event exists without a delivered 200. This over-records a computed read; it never under-records and never delivers a false success. Inherent to commit-then-respond; recorded as R-PA46-05 (§14), not fixed here. The filter buffers the response (`OperationsBoundaryFilter.java:99–102`), confirming the over-record direction.

### 7.8 Error/write precedence (implementable rule)
In `DefaultOperationsAuditReadService.execute`, after the read transaction completes:
1. If the read succeeded → budget check → append `AUDIT_READ`; on append success return the page; on append failure throw `Failure(SERVICE_UNAVAILABLE)` (do not return the page).
2. If the read threw a `Failure` whose code is in the denial set (§6.1) → append `AUDIT_READ_DENIED` with the mapped actor/reason; on append success rethrow the **original** `Failure` (preserve exact PA45 status/code); on append failure throw `Failure(SERVICE_UNAVAILABLE)` (never emit the original denial code when its event is not committed — binding "no falsely successful denied response").
3. If the read threw `SERVICE_UNAVAILABLE`/`INTERNAL` (or any non-denial) → do **not** attempt an event; rethrow unchanged (preserve PA45 sanitization/precedence, `:96–109`).
- The existing cause-chain sanitization (`SQLException`/`DataAccessException`/`TransactionException`/`BeansException`/`ContractRejectionException` → `SERVICE_UNAVAILABLE`, `:96–105`) is preserved and also applies to the event append path. The HTTP/error wire contract (code→status mapping, problem shape, `traceId`) is unchanged; only the injected-persistence-failure outcome becomes 503, which the binding mandates.
- Missing port bean is fail-closed: `ObjectProvider` resolution failure → `SERVICE_UNAVAILABLE`, no page (Reviewer A open question 3 resolved as an invariant).

---

## 8. Whole-database zero/unexpected-write proof (PLANNED; Reviewer A finding 3, Reviewer B finding 5)

### 8.1 Preserve the catalog-wide digest
`OperationsAuditReadFixture.inventory()` (`:261–273`) builds a per-table md5 digest set from `pg_class … relkind='r'` (every user table). PA46 **does not narrow it to two tables**. Instead:
- Add `inventory(Set<String> excluded)` (or `inventoryIgnoringAccessEvents()`) that keeps **every** table in the digest except the explicitly excluded `audit.audit_access_event`. The no-arg `inventory()` remains the whole-DB digest (no exclusion) for infrastructure/failure paths.
- The refined invariant for success/denial: the before/after **changed-table set equals exactly `{audit.audit_access_event}`**, and every other table's digest is byte-identical. This preserves coverage of `platform.idempotency_record`, `platform.outbox_event`, `operations_iam.employee_account`, `evidence.*`, `sharing.*`, `catalog_order.*`, etc.

### 8.2 Exact delta assertion
For each success/denial method: capture `before` (whole-DB per-table map), perform the request(s), capture `after`; assert `changedTables(before, after) == {"audit.audit_access_event"}`; assert all other table digests equal; assert the access-event delta is exactly the intended per-trace event(s) (§12.5). Infrastructure/500/authority-failure paths assert `inventory()` (whole-DB, no exclusion) **unchanged** (zero delta, no event).

### 8.3 Mutation non-vacuity
A mutation test deliberately adds one `outbox_append`/`UPDATE employee_account` in the appender path and proves the revised inventory assertion goes red (the fix-0 two-table formulation would not catch it). This proves the catalog-wide proof is live (Reviewer B finding 5 verification point).

---

## 9. Implementation slice (behavior-based, single end-to-end slice)

### PA46-S1 — "Audit access events persisted end-to-end through the Operations audit read flow"
- Objective / expected outcome: on PostgreSQL 16, a successful employee audit read persists exactly one `AUDIT_READ` access event and a rejected audit read (including filter-level credential rejection on the exact route, 1A) persists exactly one frozen `AUDIT_READ_DENIED` event, through a non-recursive, append-only, idempotent, least-privilege path, with the PA45 read contract/cursor/A2/authority precedence preserved, V001–V020 byte-identical, and docs/14 truthfully amended (2A).
- **Why one slice (justified against the split lens):** this is a single coherent verifiable behavior increment (schema + ACL + write path + filter path + integration + proofs + docs/14 truth-source sync). The schema, the write path, the filter path and the docs/14 dictionary are mutually dependent: the docs/14 closure is only true once the table exists, and the table's lifecycle CHECK is only meaningful once the write path emits exactly those classes. Splitting into "migration" / "adapter" / "service" / "filter" / "docs" would be a mechanical layer/file split with no independently verifiable behavior boundary (each partial slice would leave the schema source of truth contradicting the implemented schema, or leave a CHECK with no emitter), which the gateflow skill forbids. The manifest/oracle updates are mechanical consequences of the one behavior, not separate behaviors. One slice keeps one implementation pass + one review pass. No current evidence proves an independently verifiable behavior boundary requires more than one slice.
- Prerequisites/dependencies: merged `main` baseline (PR #58 merge `9c9da8c…`); PA45 read path and PA25/PA45A role graph present (PROVEN §2.1).
- Allowed files/modules: exactly the paths in §10. No other repository path.
- Exact allowed changes / call paths / data flow:
  1. Add `V021__audit_access_event.sql` (§3.2–3.3).
  2. Add `OperationsAuditAccessEventPort` (§3.4) and `JooqOperationsAuditAccessEventAppender` (§3.4, §4.2, §7.3, §7.6). Data flow: `AccessEvent` record → canonical fingerprint → `SELECT audit.append_access_event(...)` under `operations_iam_role` in the dedicated read-write txn → role restoration → returned `uuid`; failure → PII-free WARN + `SERVICE_UNAVAILABLE`.
  3. Add the two event-transaction beans to `OperationsSubjectReadPersistenceConfiguration` (§7.3).
  4. `OperationsAuditReadService.list` gains a `UUID traceId` parameter (Java port evolution; the frozen HTTP/OpenAPI contract is unchanged). `OperationsAuditReadController.listOperationsAuditFacts` passes `OperationsBoundaryFilter.trace(request)` (`OperationsAuditReadController.java:37–40`). `RawListRequest` components stay exactly `query, accept` (frozen by `OperationsAuditReadBoundaryTests.java:92–93`).
  5. `DefaultOperationsAuditReadService`: inject `ObjectProvider<OperationsAuditAccessEventPort>` and an injectable `Supplier<Instant>` clock (default system UTC; package-private constructor mirrors the existing `nanoTime` injection, `:43–47`); capture `occurredAt` once per call (microsecond-truncated); add the pre-append budget checkpoint (§7.4); implement §6.1–6.4/§7.8 orchestration. Authority precedence, budget checkpoints, projection, and sanitization are preserved.
  6. `OperationsAuditReadConfiguration`: wire the new `ObjectProvider<OperationsAuditAccessEventPort>` into the service bean (`:24–30`); keep the forbidden-string constraints (`OperationsAuditReadBoundaryTests.java:170–173`).
  7. `OperationsBoundaryFilter` + `OperationsWebConfiguration`: inject `ObjectProvider<OperationsAuditAccessEventPort>`; add the 1A audit-route authentication-denial write point (§6.1.2). The filter constructor gains the provider parameter; both filter registrations pass it.
  8. Update the PA25 script frozen manifest and the historical-reconstruction generator (§5.3).
  9. Amend docs/14 in-band (§11) and the README/runbook current provisioning boundary (§10.4).
  10. Update/add tests, build wiring and CI manifests (§10.3, §12).
- Constraints/invariants: non-recursion; append-only; least privilege; one event per request; idempotent replay; fail-closed conflict; no read-only broadening; explicit role restoration; V001–V020 byte-identical; OpenAPI unchanged; no new role/edge/named-interface/endpoint; whole-DB unexpected-write proof preserved.
- Error handling: §7.8 precedence; adapter maps argument-invalid/conflict/SQL failures to `SERVICE_UNAVAILABLE`; denial-event failure → 503; infrastructure failure → no event; filter append failure → 503.
- Non-goals: §1.5 (verbatim).
- Tests/validation: §12 and §13.
- Completion signal: focused unit loop green **and** full `-Pcontainer-smoke verify` green with re-measured inventories **and** `check:s3` green (OpenAPI unchanged), zero skips/errors/failures; all §12 non-vacuity proofs pass; V001–V020 byte-identity guards green; both new IT reports exist under `target/failsafe-reports/` and match the CI method sets.
- Stop condition: any required fact absent, any need to change V001–V020/OpenAPI/docs/17 (frozen security spec) beyond the authorized docs/14 amendment, any need for a new role/edge/endpoint, any user-visible policy/schema decision not delegated by Control/1A/2A, or any unclassified residual → stop and report rather than expand scope.

---

## 10. Affected files / paths (exact, from current repository facts)

> Classification rule: **current-state** proofs are updated to re-measured truth (counts/hashes/names derived from the actual post-change tree, never invented); **historical/frozen** proofs (V001–V020 byte-identity, historical PA25 scripts/digests, historical role graph, frozen baseline blocks, historical V018/V019/V020-era oracles) stay byte-identical. The full `verify` run plus the reconciled discovery sweeps (§10.5) are the authority that no current-state guard was missed.

### 10.1 Production (new)
- `backend/src/main/resources/db/migration/V021__audit_access_event.sql`
- `backend/src/main/java/com/onecall/core/operations_iam/subjectread/OperationsAuditAccessEventPort.java`
- `backend/src/main/java/com/onecall/core/operations_audit/internal/operationsread/JooqOperationsAuditAccessEventAppender.java`

### 10.2 Production (modified)
- `backend/src/main/java/com/onecall/core/operations_iam/subjectread/OperationsAuditReadService.java` — `list` signature `+UUID traceId`.
- `backend/src/main/java/com/onecall/core/operations_iam/internal/auditread/DefaultOperationsAuditReadService.java` — event orchestration, clock, port, pre-append budget checkpoint.
- `backend/src/main/java/com/onecall/core/operations_iam/internal/auditread/OperationsAuditReadConfiguration.java` — wire port provider.
- `backend/src/main/java/com/onecall/core/operations_iam/internal/web/OperationsAuditReadController.java` — pass trace.
- `backend/src/main/java/com/onecall/core/operations_iam/internal/web/OperationsBoundaryFilter.java` — 1A audit-route denial write point; constructor `+ObjectProvider<OperationsAuditAccessEventPort>`.
- `backend/src/main/java/com/onecall/core/operations_iam/internal/web/OperationsWebConfiguration.java` — pass port provider to both filter registrations.
- `backend/src/main/java/com/onecall/core/operations_iam/internal/subjectread/OperationsSubjectReadPersistenceConfiguration.java` — two new event-txn beans.
- `backend/ops/postgresql/pa25-runtime-identities.sql` — frozen ACL `+1` tuple (449→450 at `:4135,:4136,:4166`), `expected_history` `+V021` and 20→21 (`:4040`), `expected_routines` `+audit.append_access_event` (`:3696`). Role graph region (`:4085,4096,4322`) unchanged.
- `backend/pom.xml` — Failsafe `container-smoke` `<includes>`: `+**/OperationsAuditAccessEventRoleLeastPrivilegeIT.java`, `+**/OperationsAuditAccessEventsIT.java` (closed allowlist; 52→54 includes). **(Reviewer A finding 2 / Reviewer B finding 1; fix-0 omitted this file.)**

### 10.3 Tests / CI / build (new and modified) — exact current-state guard inventory
New:
- `backend/src/test/java/com/onecall/core/operations_audit/internal/operationsread/JooqOperationsAuditAccessEventAppenderTests.java` (unit).
- `backend/src/test/java/com/onecall/archtests/container/OperationsAuditAccessEventRoleLeastPrivilegeIT.java` (PG16 ACL/constraint/append-only/idempotency/non-recursion/role-restoration; hosts `current450Oracle()` reference; fresh-DB-per-test).
- `backend/src/test/java/com/onecall/archtests/container/OperationsAuditAccessEventsIT.java` (PG16 success/denial/filter-1A integration, unexpected-write delta, failure injection, A2 regression, concurrency).

Modified (behavioral):
- `OperationsAuditReadServiceTests.java` — event orchestration cases + `list(...,traceId)` call sites; unmapped-code fail-closed tests (§6.1.1).
- `OperationsAuditReadTestProviders.java` — register the new port mock; construct service with port + clock; `list` call sites.
- `OperationsAuditFactsReadIT.java` — revise whole-DB zero-write assertions to the refined delta invariant (§8, §12.5); `list(...,traceId)` call sites (`:252,254`); rename `authorityValidationAndDependencyFailuresAreSanitizedAndWriteNothing` (CI manifest).
- `OperationsAuditReadFixture.java` — add `inventory(Set<String> excluded)`/`inventoryIgnoringAccessEvents()` and per-trace access-event inspection helpers; do **not** TRUNCATE the append-only table.
- `OperationsAuditReadRoleLeastPrivilegeIT.java` — `:38` 449→450/current450Oracle; add new-table denial assertions (42501 runtime / P0001 owner).
- `OperationsBoundaryFilter`-related web tests (`OperationsAuditReadWebTests`, `OperationsSubjectReadBoundaryTests` filter assertions) — add 1A filter-denial cases; keep the `|| "/api/v1/operations/audit".equals(path)` split pin at 2 and the ERROR-branch byte-freeze.

Modified (current-state manifests/oracles — mechanical re-measurement; exact file → guard → current → target → class):

| file | guard/site | current | target | class |
| --- | --- | --- | --- | --- |
| `CustomerBusinessNumbersFixture.java:66` | `start(null)` migrationsExecuted | 20 | 21 | current |
| `CustomerMeFixture.java:87,89` | migrationsExecuted / applied hasSize | 20 / 20 | 21 / 21 | current |
| `SharingQueryFixture.java:70,72` | migrationsExecuted / applied hasSize | 20 / 20 | 21 / 21 | current |
| `CustomerCatalogOffersFixture.java:67` | migrationsExecuted | 20 | 21 | current |
| `SharingRoleLeastPrivilegeIT.java:62,569` | migrationsExecuted / applied hasSize | 20 / 20 | 21 / 21 | current |
| `SharingQueryServiceIT.java:36` | applied hasSize | 20 | 21 | current |
| `SharingAdmissionRoleLeastPrivilegeIT.java:51` | applied hasSize | 20 | 21 | current |
| `PublicShareAdmissionIT.java:285` | applied hasSize | 20 | 21 | current |
| `EvidenceMediaReadRoleLeastPrivilegeIT.java:49` | applied hasSize | 20 | 21 | current |
| `EvidenceMediaReadIT.java:245` | migrationsExecuted | 20 | 21 | current |
| `SubjectClaimRoleLeastPrivilegeIT.java:119` | applied hasSize | 20 | 21 | current |
| `CustomerSubjectClaimsIT.java:42` | applied hasSize | 20 | 21 | current |
| `CustomerBusinessNumberReadPrivilegeIT.java:47` | applied hasSize (latest) | 20 | 21 | current |
| `CustomerEvidenceReadPrivilegeIT.java:692` | applied hasSize | 20 | 21 | current |
| `CustomerSubjectDetailReadPrivilegeIT.java:377` | applied hasSize + rank-20 probe | 20 | 21 (+ rank-21 V021 probe) | current |
| `DatabaseRuntimeAclRbacHardeningIT.java:130,329` | applied hasSize | 20 | 21 | current |
| `DatabaseRuntimeAclRbacHardeningIT.java:606` | `assertFrozen` resources hasSize + rangeClosed(1,20) | 20 / 1..20 | 21 / 1..21 (FROZEN V001–V018 hashes unchanged) | current count, historical hashes |
| `PostgresContainerIT.java:1396` | `info().all()` hasSize (target-013 fixture) | 20 | 21 (applied stays 13) | current |
| `ProductionDatabaseIdentityProvisioningIT.java:124` | migrationsExecuted | 20 | 21 | current |
| `ProductionDatabaseIdentityProvisioningIT.java:666–668` | current-row rank-20 probe; extra-version list ("020","021"); hostile rank 1020; version='20' | rank 20 / ("020","021") / 1020 / '20' | rank 21 / ("021","022") / 1021 / '21' | current |
| `ProductionDatabaseIdentityProvisioningIT.java:732` | applied hasSize | 20 | 21 | current |
| `ProductionDatabaseIdentityProvisioningIT.java:1400` | latest `actual.size()`==449 | 449 | 450 (decomposition 449→432→410 stays historical) | mixed |
| `CustomerCatalogOfferReadPrivilegesIT.java:536` | whole-DB `relkind='r'` table count | 44 | 45 | current |
| `CustomerCatalogOfferReadPrivilegesIT.java:79–122` | `historicalV019Pa25Script` generator | 449/20, one cut | 450/21, two cuts + routine removal (§5.3.1); SHA `ae0261bf…` unchanged | generator edit, historical digest immutable |
| `CustomerCatalogOfferReadPrivilegesIT.java:123–160` | `historicalV018Pa25Script` | 432/19 | unchanged (SHA `8f02d4d4…`/`b5e4bbde…` immutable) | historical |
| `CustomerOrderReadPrivilegesIT.java` | per §5.3.2 | 449/20 latest | 450/21 latest; add current450Oracle + v021 delta method; historical raw-replay unchanged | mixed |
| `EvidenceRoleIvrAssociationAclIT.java:621,654,713–714` | latest ACL | 449 | 450 (ladder 018→410/019→432/020→449 historical) | current |
| `OperationsTrialPolicyReadRoleLeastPrivilegeIT.java:38` | ACL hasSize | 449 | 450 | current |
| `OperationsOrderReadRoleLeastPrivilegeIT.java:38` | ACL hasSize | 449 | 450 | current |
| `OperationsCatalogProductReadRoleLeastPrivilegeIT.java:114` | ACL hasSize | 449 | 450 | current |
| `OperationsLifecycleRoleLeastPrivilegeIT.java:117` | 449 decomposition | 449 | unchanged historical decomposition (PA46 tuple removed by removeIf) | historical |
| `ActivationCommandRoleLeastPrivilegeIT.java:98` | 449 decomposition | 449 | unchanged historical | historical |
| `CustomerBusinessNumberReadPrivilegeIT.java:159` | iterate current449Oracle | 449 | current450Oracle | current |
| `CustomerCatalogOfferReadAclBoundaryTests.java:50,54–58` | `currentMigrationProof` name set + cut ladder | 20; remove V020→19; remove V019→18; hostile V020/V019 | 21; remove V021→20; remove V020→19; remove V019→18; hostile V021/V020/V019 | current (ladder extended) |
| `CustomerCatalogOfferReadAclBoundaryTests.java:88–97` | frozen manifest count/hash (excl V019/V020) | 378 / `e9c1923e…` | 380 / re-measured (excl V019/V020/V021) | current |
| `CustomerCatalogOfferReadAclBoundaryTests.java:100` | `tuples(source,"frozen")` | 449 | 450 | current |
| `CustomerCatalogOfferReadAclBoundaryTests.java:131–137` | production/resource/main-total | 357 / 23 / 380 / `0052524f…` | 359 / 24 / 383 / re-measured | current |
| `CustomerCatalogOfferReadAclBoundaryTests.java:123–128` | README/runbook current markers | **20**/**449**/**92** | **21**/**450**/**92** | current |
| `CustomerCatalogOfferReadAclBoundaryTests.java:139–152` | unit/integration/annotation totals + identity hash + CI strings | 1282 / 798 / 2081 / `8b30ac72…` | re-measured | current |
| `EvidenceRoleIvrAssociationAclBoundaryTests.java:100–102` | manifest count/hash (excl V018/V019/V020) | 377 / `d97e5e1b…` | 380 / re-measured (excl V018/V019/V020/V021) | current |
| `EvidenceRoleIvrAssociationAclBoundaryTests.java:111–112` | `tuples(current,"frozen")` | 449 | 450 | current |
| `EvidenceRoleIvrAssociationAclBoundaryTests.java:114` | `tagged(current,"history")` | 20 | 21 | current |
| `EvidenceRoleIvrAssociationAclBoundaryTests.java:133` | runbook current markers | **20**/**449**/**92** | **21**/**450**/**92** | current |
| `EvidenceRoleIvrAssociationAclBoundaryTests.java:143` | migration name set | 20 | 21 (+V021) | current |
| `EvidenceRoleIvrAssociationAclBoundaryTests.java:63` | FROZEN manifest docs/14 hash line | `0a65833d…`/`bd898f29…` | re-measured docs/14 hashes (other lines byte-identical) | current pin in historical manifest |
| `CustomerEvidenceBoundaryTests.java:191` | PA25 literal guards | `<> 449`/`history) <> 20` | `<> 450`/`history) <> 21` | current |
| `CustomerEvidenceBoundaryTests.java:193` | provisioned tuples | 449 | 450 | current |
| `CustomerEvidenceBoundaryTests.java:198` | history size | 20 | 21 | current |
| `CustomerSubjectDetailBoundaryTests.java:88` | PA25 literal guards | `<> 449`/`history) <> 20` | `<> 450`/`history) <> 21` | current |
| `CustomerBusinessNumberBoundaryTests.java:75` | PA25 literal guards | `<> 449`/`history) <> 20` | `<> 450`/`history) <> 21` | current |
| `CustomerOrderReadBoundaryTests.java:62` | V001–V019 manifest (excl V020) | 19 / `943375ab…` | 20 / re-measured (excl V020/V021) | current |
| `CustomerOrderReadBoundaryTests.java:75–80` | CI totals strings | 1282/798/2081/144/52 | re-measured (54 includes) | current |
| `CustomerOrderReadBoundaryTests.java:82,85` | production/test counts | 357 / 250 | 359 / re-measured | current |
| `CustomerOrderCreationBoundaryTests.java:88` | migration file count | 20 | 21 | current |
| `CustomerOrderCreationBoundaryTests.java:98` | PRODUCTION/CURRENT_PRODUCTION | 18 / 20 | 18 / 21 (CURRENT_PRODUCTION +V021-era files) | current |
| `CustomerOrderCreationBoundaryTests.java:100` | production/test counts | 357 / 250 | 359 / re-measured | current |
| `OperationsCatalogDraftBoundaryTests.java:16` | production/test counts | 357 / 250 | 359 / re-measured | current |
| `OperationsCatalogVersionBoundaryTests.java:10` | production/test counts | 357 / 250 | 359 / re-measured | current |
| `OperationsTrialPolicyReadBoundaryTests.java:147` | resource count | 23 | 24 | current |
| `OperationsAuditReadBoundaryTests.java:15–23` | PRODUCTION allowlist (`*OperationsAudit*.java`) | 8 files | 10 files (+port,+appender) | current |
| `OperationsAuditReadBoundaryTests.java:65` | `budget(deadline)` splits | 8 | 9 | current |
| `OperationsAuditReadBoundaryTests.java:168` | resource count | 23 | 24 | current |
| `OperationsAuditReadBoundaryTests.java` (per-file forbidden strings) | extend to new files | — | new files must not contain `append_fact`/`INSERT `/`FROM audit.`(iam)/etc. | current |
| `OperationsSubjectReadBoundaryTests.java:95–108` | migration name set + hostile ladder | 20 | 21 (+V021; hostile V021/V020/V019) | current |
| `OperationsIvrSessionReadBoundaryTests.java:313` | current migration name set | 20 | 21 | current |
| `OperationsIvrSessionReadBoundaryTests.java:329–330` | hostile-name ladder | V020/V019 | V021/V020/V019 | current |
| `OperationsIvrSessionReadBoundaryTests.java:188` | frozen V001–V018 manifest migration count | 18 | unchanged (historical) | historical |
| `OperationsIvrSessionReadBoundaryTests.java:26` | frozen manifest docs/14 hash line | `0a65833d…`/`bd898f29…` | re-measured docs/14 hashes | current pin in historical manifest |
| `OperationsLifecycleBoundaryTests.java:83` | migration file count | 20 | 21 | current |
| `OperationsLifecycleBoundaryTests.java:62` | docs/14 hash Map.entry | `0a65833d…`/`bd898f29…` | re-measured | current |
| `OperationsActivationReadBoundaryTests.java:100` | migration name set | 20 | 21 (+V021) | current |
| `OperationsActivationReadBoundaryTests.java:73` | docs/14 hash Map.entry | `0a65833d…`/`bd898f29…` | re-measured | current |
| `CustomerSubjectClaimBoundaryTests.java:62,70` | FROZEN manifest entry/path count | 20 / 20 (migration 17) | unchanged (historical manifest) | historical |
| `CustomerSubjectClaimBoundaryTests.java:71–74` | current-tree migration set | +V018/V019/V020 | +V018/V019/V020/V021 | current |
| `CustomerSubjectClaimBoundaryTests.java:81` | FROZEN manifest docs/14 hash line | `0a65833d…`/`bd898f29…` | re-measured | current pin in historical manifest |
| `CustomerSubjectActivationBoundaryTests.java:55` | FROZEN manifest entry count | 20 | unchanged (historical) | historical |
| `CustomerSubjectActivationBoundaryTests.java:57` | current-tree migration set | +V018/V019/V020 | +V018/V019/V020/V021 | current |
| `CustomerSubjectActivationBoundaryTests.java:68` | FROZEN manifest docs/14 hash line | `0a65833d…`/`bd898f29…` | re-measured | current pin in historical manifest |
| `OperationsIvrSessionReadsIT.java:292` | expectedNames hasSize | 20 | 21 | current |
| `OperationsIvrSessionReadsIT.java:52` | docs/14 hash line | `0a65833d…`/`bd898f29…` | re-measured | current |
| `OperationsActivationReadsIT.java:58` | migration file count | 20 | 21 (+V021) | current |
| `OperationsActivationReadsIT.java:31` | docs/14 hash Map.entry | `0a65833d…`/`bd898f29…` | re-measured | current |
| `.github/workflows/ci.yml:165–166` | Surefire total | 1282 | re-measured | current |
| `.github/workflows/ci.yml:3121` | `len(includes)` | 52 | 54 | current |
| `.github/workflows/ci.yml:3131–3132` | `exact_inventory` unit/container totals | 1282 / 798 | re-measured | current |
| `.github/workflows/ci.yml:3133` | print summary `144/1282 + 52/798 = 196/2080; …POM52` | — | re-measured (POM54) | current |
| `.github/workflows/ci.yml` `current_method_totals`/`current_line_scan_total` | [1282,798] / 2081 | re-measured | current |
| `.github/workflows/ci.yml` pa45 method manifests | modified-class method sets | — | update renamed/added methods; add `pa46_unit_additions`/`pa46_container_additions` (mirror `:2738–2790`) | current |

**docs/14 hash pins re-measured as current-state (8 sites):** `EvidenceRoleIvrAssociationAclBoundaryTests.java:63`, `CustomerSubjectClaimBoundaryTests.java:81`, `CustomerSubjectActivationBoundaryTests.java:68`, `OperationsActivationReadBoundaryTests.java:73`, `OperationsLifecycleBoundaryTests.java:62`, `OperationsIvrSessionReadBoundaryTests.java:26`, `OperationsIvrSessionReadsIT.java:52`, `OperationsActivationReadsIT.java:31`. In each FROZEN manifest only the docs/14 line's two hashes change; every other line (OpenAPI, docs/15, V001–V017 migrations) stays byte-identical; entry counts stay 20. docs/17 hash (`9f5590b0…`) and the README/runbook **historical-body** hashes stay unchanged.

### 10.4 Docs (modified — implementation path inventory)
- `docs/14-production-data-model-and-flyway-schema-spec.md` — in-band amendment per §11 (2A). **In scope, not deferred.**
- `backend/README.md` — add "PA46 Current Provisioning Boundary — 2026-11-30" section: 21 migrations through V021, 450 effective ACL tuples, customer 92 unchanged (the new tuple is `operations_iam_role`, not customer), +1 `operations_iam_role` routine EXECUTE; mark PA42 numeric counts superseded; preserve the PA42/PA45A historical wording and the `<!-- PA36 HISTORICAL BODY -->` historical body byte-identical.
- `docs/operations/pa25-production-database-identity-provisioning-runbook.md` — same current-boundary update; historical body byte-identical.
- Implementation-time gate artifacts (implementation/review/fix artifacts under `docs/gateflow/`) are produced by their own gates, not by this plan-fix gate.

### 10.5 Reconciled discovery sweeps (replace the fix-0 catch-all)
The fix-0 single regex could not surface the table-count pin, 11 of 14 migration-count pins, the aggregate manifest hashes, or the PA25 literal guards. The implementation must run **all** of the following read-only sweeps and reconcile the union to the §10.3 table with **zero** unexplained matches before editing:
```bash
cd backend
rg -n "applied\(\)\)\.hasSize\(20\)|info\(\)\.all\(\)\)\.hasSize\(20\)" src/test
rg -n "migrationsExecuted\)\.isEqualTo\(20\)" src/test
rg -n "hasSize\(44\)|hasSize\(449\)|isEqualTo\(449\)|isEqualTo\(450\)" src/test
rg -n "current449Oracle|current432Oracle|current450Oracle" src/test
rg -n "historicalV019Pa25Script|historicalV018Pa25Script" src/test
rg -n "hasSize\(377\)|hasSize\(378\)|hasSize\(380\)|isEqualTo\(357\)|isEqualTo\(250\)|isEqualTo\(23\)" src/test
rg -n "expected_resolved\) <> 449|history\) <> 20|<> 449|<> 20" src/test ops/postgresql/pa25-runtime-identities.sql
rg -n "0a65833d202e566e56f8c11bcd27734812a62a27e8c9c5342b42301720a17b31" src/test
rg -n "V020__unexpected|V019__unexpected|hasSize\(19\)|hasSize\(18\)" src/test/java/com/onecall/archtests/architecture
rg -n "\*\*449\*\*|\*\*20\*\*" ../backend/README.md ../docs/operations src/test
rg -n "len\(includes\)|exact_inventory|current_method_totals|current_line_scan_total|1282|798|2081" ../.github/workflows/ci.yml
```
Rule: every match is classified current-state (update to re-measured truth) or historical (keep byte-identical) per §10.3; the full `verify` run is the final authority. No binding proof may be silently undiscovered: the two new ITs are in the closed Failsafe allowlist (§10.2) and their reports/method sets are asserted (§12.7).

---

## 11. docs/14 in-band amendment (2A; exact; Reviewer A finding 4, Reviewer B finding 4)

### 11.1 Principle — preserve frozen blocks, add a labeled post-baseline increment
The frozen structural blocks (`<!-- catalog:start/end -->`, `<!-- baseline-matrix:start/end -->`, function-wave, FK catalog, key sets, wave/slice membership) are validated by the **immutable** accepted-plan structural-script-v2 (§13.3, extracted from the hash-pinned `docs/gateflow/a0-production-data-model-schema-spec-plan.md`, §13.4) which expects `catalog=44 matrix=44 … lifecycle=28/16`. The separate read-only PowerShell checker expects `Dictionaries=44, Columns=523` against the accepted-plan catalog. Therefore the frozen 44-table blocks **stay byte-identical** (preserving unrelated historical decisions, per 2A). PA46 adds a clearly-labeled **post-baseline incremental** section — exactly how V010 is treated as "a tenth Flyway history/current-inventory entry … outside the nine frozen structural waves" (`docs/14:156,4194`). The document then truthfully states the current implemented schema is 45 tables.

### 11.2 Exact edits (sections, text, counts)
1. **New dictionary section** `## 4A. Post-baseline incremental schema additions (PA46)` inserted after §4.46 (before §5), with heading `### 4A.1 audit.audit_access_event`. The heading deliberately does **not** match the frozen dictionary regex `^### 4\.[0-9]+ [a-z_]+\.[a-z_]+$`, so §13.1's `-eq 44` (frozen dictionary count) stays 44 and the PowerShell `Dictionaries=44` stays valid; the incremental dictionary is counted by the new §13.12 check. Content:
   - Purpose: append-only audit-read access-event ledger (the `docs/17:259,668–669` `access_event` persistence class). Owner: `operations-audit`. Wave V021 (post-baseline increment, outside the nine frozen waves). Lifecycle: append-only/frozen. Deletion: no update/delete/truncate; retention is Q13 (Operations/Backend).
   - The 9-column dictionary table (id, trace_id, occurred_at, action_code, actor_type, actor_id, object_type, reason_code, request_fingerprint) exactly as §3.2, with named checks `pk_audit_access_event`, `uq_audit_access_event_trace`, `ck_audit_access_event_action`, `ck_audit_access_event_actor_type`, `ck_audit_access_event_object_type`, `ck_audit_access_event_reason`, `ck_audit_access_event_fingerprint`, `ck_audit_access_event_lifecycle`.
   - Keys/indexes: PK + UNIQUE(trace_id); no secondary index; no FK (actor_id polymorphic, mirrors audit.audit_fact).
   - Append-only control: `trg_audit_access_event_immutable` (BEFORE UPDATE OR DELETE, row) and `trg_audit_access_event_no_truncate` (BEFORE TRUNCATE, statement) call `audit.reject_row_mutation()`; privilege backstop (no runtime DML grant; 42501 runtime / P0001 owner).
   - **Narrowing note (§3.2.1):** the lifecycle CHECK is a deliberate strict subset of `docs/17:669`'s `SERVICE/EMPLOYEE` domain; extending it requires a new migration; `SECURITY_AUTH_DENIED`/`SECURITY_AUDIENCE_MISMATCH` are not implemented here.
   - Sensitive representation: no plaintext secret/PII; actor_id internal; reason_code is the frozen non-sensitive classification; request_fingerprint is a SHA-256 digest, never raw input.
2. **New function contract** `### 10.6A audit.append_access_event (PA46)` after §10.6: signature, owner/mode (`audit_owner`, SECURITY DEFINER, `search_path=audit, pg_temp`, V021), caller roles (`operations_iam_role` only), arguments, outcomes (new id / replay id), errors (`AUDIT_ACCESS_ARGUMENT_INVALID`, `AUDIT_ACCESS_EVENT_CONFLICT`), semantics (insert one immutable row; never writes `audit.audit_fact`; non-recursive), atomicity (caller transaction; rollback removes the event), redaction.
3. **§10.6 audit.append_fact "Semantics" row** (`docs/14:3609`): clarify "No update, delete, truncate or second write function exists **for `audit.audit_fact`**; PA46 adds a separate `audit.append_access_event` (§10.6A) writing only `audit.audit_access_event` (§4A.1), never `audit.audit_fact`." (Minimal clarification; the V001 contract otherwise unchanged.)
4. **§3.1 ownership matrix** (`docs/14:358`): operations-audit owned-table cell → `audit.audit_fact, audit.audit_access_event (PA46; §4A.1)`; note that `audit_reader_role` SELECT applies to `audit.audit_fact` only and the access-event table has no runtime read role.
5. **§3.2 write matrix** (`docs/14:382`): add row `| audit.audit_access_event | operations-audit | V021 | PA46 | none (function-only) | audit.append_access_event only; operations_iam_role EXECUTE |`.
6. **§10.8 grant matrix**: add rows `| audit.append_access_event | audit_owner | none | EXECUTE to operations_iam_role only (PA46) |` and `| audit.audit_access_event | audit_owner | none | no runtime table grant; function only for writes; audit_reader_role has no privilege |`.
7. **§11 migration order**: add `### 11.6 PA46 incremental migration (V021)` noting V021 is a post-baseline incremental history entry outside the nine frozen waves (like V010), additive, V001–V020 byte-identical.
8. **§12 deletion/retention**: add `### 12.9 PA46 access-event lifecycle` — append-only; no ordinary delete/truncate; retention/purge owner Q13 Operations/Backend; no retention period column.
9. **Current-state closure statements** (not frozen blocks):
   - `docs/14:132` "Baseline counts remain: 44 tables …" — keep verbatim, append: "PA46 adds one post-baseline incremental table (`audit.audit_access_event`, V021, §4A); the current implemented schema is therefore **45 tables / 532 columns / 28 mutable-head + 17 append-only**. The frozen 44-table baseline blocks are preserved verbatim as the accepted-plan structural handoff."
   - **§13.10 closure matrix** (`docs/14:4864,4868`): update "Tables / columns" row to "Frozen baseline 44 tables / 523 accepted columns (S1 13/121, S2 23/308, S3 8/94); **PA46 current increment +1 table / +9 columns → 45 tables / 532 columns** (§4A.1; §13.12)." Update "Lifecycle" row to "Frozen 28 mutable-head / 16 append-only; **PA46 current 28 / 17** (+1 append-only, §4A.1)." Add a "PA46 increment" row referencing §4A/§10.6A/§13.12.
10. **New deterministic check** `### 13.12 PA46 incremental closure` asserting: `### 4A.1 audit.audit_access_event` heading exists exactly once; its column rows = 9; current total tables = 45 (44 frozen + 1); current append-only = 17 (16 + 1); current columns = 532 (523 + 9); the incremental table is append-only with two triggers and one write function; the frozen catalog/matrix blocks are unchanged (structural script §13.3 still exits 0 with `catalog=44 … lifecycle=28/16`).

### 11.3 docs/14 count/hash/test synchronization
- Frozen checks that stay green unchanged: §13.1 dictionary heading count `-eq 44` (new heading non-matching), §13.2/13.2.1/13.2.2 coverage (scoped to §4.3–§4.46), §13.3 structural script (`catalog=44 … lifecycle=28/16`), §13.4 a0 plan/fix-6 hashes, PowerShell `Dictionaries=44/Columns=523`.
- New check: §13.12 (current increment 45/532/17).
- The 8 docs/14 hash pins (§10.3) re-measure to the amended file's raw + LF SHA256 (computed at implementation time). The docs/14 trailing-whitespace/LF cleanliness checks (§13.1/§13.4) must still pass for the amended file.
- No other docs/14 section, frozen block, or historical decision is changed.

---

## 12. Tests and assertions (PLANNED)

### 12.1 Test strategy
PostgreSQL 16 Testcontainers for all binding database proofs; Mockito unit tests for orchestration/canonicalization. Every binding success signal has at least one runtime assertion that fails if the behavior is absent (non-vacuity, §12.8). Event assertions are **trace-scoped or fresh-database isolated**; no order-dependent global counts (Reviewer A finding 3).

### 12.2 Unit tests (Surefire)
- `JooqOperationsAuditAccessEventAppenderTests`: exact canonical fingerprint bytes/digest for success and each denial class; null-sentinel handling; microsecond truncation; role-witness assertion failures → `SERVICE_UNAVAILABLE`; argument-invalid/conflict SQLState mapping; template-config assertion (REQUIRES_NEW/READ_COMMITTED/readOnly=false/timeout 5); PII-free operator log marker on failure (§7.6).
- `OperationsAuditReadServiceTests` additions: success appends one `AUDIT_READ` (EMPLOYEE/id/null reason) including empty page; each denial code appends the mapped `AUDIT_READ_DENIED` actor/reason; `SERVICE_UNAVAILABLE`/`INTERNAL` append nothing; denial-event failure → 503 (original code suppressed); success-event failure → 503 (no page); append occurs after read txn (ordering witness); pre-append budget exhaustion → 503 no event; authority precedence unchanged; A2 projection unchanged; **unmapped-code fail-closed** (§6.1.1): `RATE_LIMITED`/`NOT_FOUND` → no append, original code rethrown; unmapped reason at adapter → `AUDIT_ACCESS_ARGUMENT_INVALID` → 503. Existing 15 methods preserved (call sites pass a fixed trace UUID).

### 12.3 PostgreSQL 16 container tests — `OperationsAuditAccessEventRoleLeastPrivilegeIT` (fresh-DB-per-test)
- Append-only & privilege split (precise, §3.2): runtime roles (`operations_iam_role`, `audit_reader_role`, `pa36_operations` without SET) direct `INSERT`/`UPDATE`/`DELETE`/`TRUNCATE`/`SELECT` → **42501** (privilege, before trigger); owner `audit_owner` `UPDATE`/`DELETE` → **P0001** (row trigger), `TRUNCATE` → **P0001** (statement trigger). Assert row count unchanged after each denial. Never assert both codes for the same actor/operation.
- Exact action/actor/object/lifecycle constraints: function rejects arbitrary action codes, wrong actor types, `AUDIT_READ` with null actor/reason, `SERVICE` with non-null actor, `UNAUTHENTICATED` with `EMPLOYEE`, `FORBIDDEN`/input codes with `SERVICE`, **`SERVICE`+`FORBIDDEN` (intended narrowness, §3.2.1)**, bad fingerprint, null trace/occurred_at (P0001 `AUDIT_ACCESS_ARGUMENT_INVALID`); direct owner INSERT violating each CHECK fails.
- Idempotent replay: append twice with identical args → one row, same returned id. Conflict: same trace, changed action/actor/reason/occurred_at → `AUDIT_ACCESS_EVENT_CONFLICT`, still one row, original content intact (no partial effect). The defensive `NOT FOUND` branch (§3.2.2) is **not** claimed reachable by any concurrency test.
- Least privilege / exact ACL: `current450Oracle()` equality; the single new tuple present; `audit_reader_role` SELECT-only on `audit.audit_fact` preserved and denied on the new table; `operations_iam_role` EXECUTE-only (no table DML); login direct EXECUTE denied (42501); no PUBLIC grant; no default ACL; table owner `audit_owner`; triggers enabled.
- Non-recursion: after appending events, `audit.audit_fact` count unchanged; `pg_proc.prosrc` of `append_access_event` contains no `append_fact`/`audit_fact` insert; reader scope performs zero writes.
- Role restoration: after success and after injected failure, `current_user=session_user=pa36_operations`, pool baseline restored.
- PA25 `check` mode passes on the migrated+provisioned DB (450/21/routine manifest).

### 12.4 PostgreSQL 16 container tests — `OperationsAuditAccessEventsIT`
- Success integration: ADMIN and OPS reads (including empty page and multi-page traversal) each create exactly one `AUDIT_READ` event with the correct actor/id and null reason (per-trace); `audit.audit_fact` byte-unchanged; response body/cursor/hasMore identical to PA45; event `trace_id` equals the response trace UUID; whole-DB changed-table set == {audit.audit_access_event}.
- Denial integration: missing row → one `AUDIT_READ_DENIED` (SERVICE/null, `UNAUTHENTICATED`) + 401; DISABLED → one denial (EMPLOYEE/id, `FORBIDDEN`) + 403; bad query/limit → `VALIDATION_FAILED` + 422; bad cursor → `CURSOR_INVALID`/`CURSOR_FILTER_MISMATCH` + 400. Exact wire status/code/title/traceId preserved.
- **Filter-level 1A integration:** missing/invalid/expired/foreign-audience bearer on exact `GET /api/v1/operations/audit` → exactly one `AUDIT_READ_DENIED` (SERVICE/null, `UNAUTHENTICATED`) + 401, event trace == problem trace; wrong-path/method → 404, **zero** events, zero business SQL; authenticator `SERVICE_UNAVAILABLE` → 503, zero events; **flag-off** (port absent) credential probe → 503 fail closed, zero events (§6.1.2).
- Unexpected-write delta: infrastructure failure (injected read SQL failure) → 503 and whole-DB inventory unchanged (zero events); malformed-row 500 → zero events; each success/denial changed-table set == {audit.audit_access_event}.
- Transaction failure injection: inject event-insert failure (jOOQ ExecuteListener on `append_access_event`) → success path 503 no page no event; denial path 503 (original denial code suppressed) no event; read transaction zero-write; pool/role restored.
- Concurrency/capacity (§7.5): 4 concurrent audit reads → all 200, one event each, no pool-timeout 503; injected append pool-borrow timeout → 503 no event no page.
- A2 regression: non-projectable snapshots project to JSON null with no raw leak and exactly one success event per read; `request_id` canary never appears in output or in the access-event table.
- V001–V020 byte-identity: the existing frozen-manifest guards (re-measured) prove all 20 files unchanged; `currentMigrationProof` includes V021 and rejects unexpected/missing/duplicate names.

### 12.5 Revised PA45 zero-write assertions (explicit; preserve catalog-wide proof)
The PA45 container methods that asserted whole-DB `inventory()` unchanged across success/denial are revised to the refined delta invariant (§8), **not** narrowed to two tables:
- `authorityValidationAndDependencyFailuresAreSanitizedAndWriteNothing` (`OperationsAuditFactsReadIT.java:203–218`): the five `VALIDATION_FAILED` requests now produce exactly five `AUDIT_READ_DENIED` events (EMPLOYEE/id), asserted **per-trace** and by within-method count delta; changed-table set == {audit.audit_access_event}; `audit.audit_fact` unchanged; the injected read-failure 503 segment still writes nothing (whole-DB inventory unchanged). Method renamed to reflect "writes only frozen denial events" (CI manifest updated).
- `requestIdCanaryNeverAppearsAndRawSnapshotsAreNeverReturned` (`:294–309`): success read produces exactly one `AUDIT_READ` event (per-trace); changed-table set == {audit.audit_access_event}; `audit.audit_fact` (and its canary) unchanged; canary absent from output and from the access-event table.
- `productionShapedNonProjectableSnapshotsProjectNullWithNoLeakOrWrite` (`:311–358`): two success pages → exactly two `AUDIT_READ` events (per-trace); changed-table set == {audit.audit_access_event}; scalar 500 → zero events (whole-DB unchanged); A2 nulls preserved.
- `success()` helper (`:22–29`) and any other PA45 success/denial method asserting whole-DB inventory unchanged are revised identically (delta == {audit.audit_access_event}). The reader-scope zero-write proof (`OperationsAuditReadRoleLeastPrivilegeIT.readOnlyTransactionDeniesWritesAndRowLocks…`, `:56–73`) is preserved unchanged.
- Direct `service.list` call sites (e.g. `explainsActualPreparedQuery…`, `:252,254`) pass a fixed trace UUID; each appends one event; assertions that capture inventory **after** those calls are unaffected (events already present in `before`).
- **No absolute global event counts** anywhere: the static fixture cannot TRUNCATE the append-only table, so all event assertions use per-trace queries and/or within-method before/after count deltas (order-independent). The new dedicated event ITs use fresh-DB-per-test where absolute counts are needed.

### 12.6 Production-source boundary guards
- `OperationsAuditReadBoundaryTests` PRODUCTION allowlist +2 files; per-file forbidden-string assertions extended to the new files (no `append_fact`, `INSERT `, `UPDATE `, `DELETE `, `FOR UPDATE`, `SELECT *`, `request_id`, `outbox_event`, `new Hikari`; operations_iam files no `FROM audit.`/`com.onecall.core.operations_audit`); `budget(deadline)` split 8→9; resource count 23→24; module edge count stays 15; `list` method-name freeze stays `list`; filter `|| "/api/v1/operations/audit".equals(path)` split stays 2; ERROR branch byte-frozen.
- New appender-specific assertions: contains `SELECT audit.append_access_event`, role witness/restoration, `@Qualifier` event template; doesNotContain `append_fact`/`INSERT `.

### 12.7 Build/CI registration non-vacuity (Reviewer B finding 1)
- After implementation, assert both new reports exist under `target/failsafe-reports/` and their method names equal the CI `pa46_container_additions` expectation.
- Deliberately remove one `<include>` and prove the CI inventory check (`len(includes)==54`, `exact_inventory`) goes red — proving the registration itself is non-vacuous.
- Surefire needs no include change (default `**/*Tests.java` picks up the new unit class); the unit total is re-measured.

### 12.8 Non-vacuity proof (binding requirement)
Each item is a runtime assertion that fails if the corresponding behavior is missing:
- Append-only UPDATE/DELETE/TRUNCATE denial → §12.3 (P0001 owner / 42501 runtime + count unchanged).
- Exact action constraints + intended narrowness → §12.3 (arbitrary code rejected; SERVICE+FORBIDDEN rejected by design).
- Idempotent replay → §12.3 (one row, same id).
- Conflict / no duplicate → §12.3 (fingerprint-mismatch conflict raise, one row, original intact).
- Direct write denial / least privilege → §12.3 (42501, exact 450 oracle, no PUBLIC/default ACL).
- Non-recursion / no `audit.audit_fact` insertion → §12.3 (count unchanged + prosrc inspection).
- Unexpected-write delta → §12.4/§12.5 (catalog-wide changed-table set == {access-event}; infra/500 → zero; mutation test §8.3).
- Transaction failure → §12.4 (injected insert failure → 503, no partial event, no false success/denial).
- Filter 1A → §12.4 (one SERVICE/null denial + 401; wrong-route zero; flag-off fail closed).
- Role restoration → §12.3/§12.4 (login restored after success/failure).
- Success and denial integration → §12.4 (exact one event + preserved wire).
- Existing read/contract/A2 regression → §12.5 + preserved PA45 suites.
- V001–V020 unchanged → §12.4 byte-identity guards.
- Build registration → §12.7 (reports exist; removed include goes red).
- Historical reconstruction → §5.3.1 (immutable SHA pins green; cut uniqueness assertions).

---

## 13. Validation commands and completion signals

### 13.1 Commands (mirror PA45 plan)
```bash
cd backend
./mvnw -B -ntp -Dtest='OperationsAuditReadServiceTests,JooqOperationsAuditAccessEventAppenderTests,OperationsAuditReadBoundaryTests,CustomerCatalogOfferReadAclBoundaryTests' test
./mvnw -B -ntp -Pcontainer-smoke verify
cd .. && npm run check:s3   # OpenAPI unchanged
```
Plus the read-only discovery sweeps (§10.5), the docs/14 deterministic checks (§13.1–§13.4, §13.12 of docs/14), and the re-measured hash/inventory checks. The plan-fix gate itself runs **only** read-only hashes/inventory checks (§16); it does not run implementation.

### 13.2 Completion signal
Focused unit loop green **and** full `-Pcontainer-smoke verify` green (zero skips/errors/failures) **and** `check:s3` green; re-measured inventories reconciled to §10.3 with zero unexplained matches; both new IT reports present and matching CI; all §12.8 non-vacuity proofs pass; V001–V020 byte-identity green; docs/14 amended and its hash pins re-measured; historical PA25 digests unchanged.

### 13.3 Stop conditions
Any required fact absent; any need to change V001–V020/OpenAPI/docs/17 beyond the authorized docs/14 amendment; any need for a new role/edge/endpoint/named-interface; any user-visible policy/schema decision not delegated by Control/1A/2A; any unclassified residual; any historical proof that cannot stay byte-identical → stop and report rather than expand scope.

### 13.4 Completion report format (implementation gate)
Task label/provider/runtime; changed paths; binding inputs + hashes; schema/function/role/grant/ACL delta; docs/14 amendment + re-measured hashes; exact validation commands/exits/outputs (`-Pcontainer-smoke verify`, `check:s3`, focused loop) with zero skips/errors/failures; re-measured inventories; docs decision; residual risks with owners/destinations (all classified); completion status; artifact path; next entry point (`code review`). Explicit statement: no production-readiness claim; V001–V020/OpenAPI/docs/17 unamended; docs/14 amended only per §11.

---

## 14. Risks, open questions, residual risks (classified)

### 14.1 Blocking open questions
None. The two prior blocking questions are resolved by user decisions 1A (filter-level auth in scope) and 2A (docs/14 in-band amendment). Every policy/schema choice is frozen by docs/code or explicitly delegated by Control/1A/2A. Reviewer B open questions 1 (identity determinism — resolved §4.1), 2 (filter ownership — resolved 1A), 3 (rate-limit dependency — recorded R-PA46-11), 4 (docs/14 ownership — resolved 2A), 5 (write pool authority — decided §7.2), 6 (stale citations — re-measured, Control cited by section), 7 (access_event lifecycle class — docs/14 §4A.1 classifies append-only, current 17) are all addressed.

### 14.2 Residual risks (each classified with owner/destination)
- R-PA46-02 — R12 `occurred_at` storage-range/precision class remains open for both tables (no range CHECK added). **assigned to later work unit** (separately confirmed remediation unit); owner PA45/Security; binding non-goal.
- R-PA46-05 — Event committed but response serialization fails → orphan `AUDIT_READ` (over-record, fail-safe). **accepted consequence**; owner PA46/Backend; inherent to commit-then-respond; no under-recording/false success.
- R-PA46-06 — Owner/superuser can disable triggers; append-only is trigger+privilege enforced, not WORM. **assigned to later work unit** (independent ACL/database hardening); owner PA46/Security; same class as `audit.audit_fact` (`V001:435–437`).
- R-PA46-07 — PA45 R9 write-capable principal set / broader `append_fact` EXECUTE surface unchanged; long-term pool/role-graph redesign. **assigned to later work unit** (independent ACL unit); owner PA45/Security.
- R-PA46-08 — No read path/index for access events (no read model); events are inspectable only by superuser/owner within this slice. **assigned to later work unit** if an audit-access read surface is confirmed; owner PA46/Operations; non-goal here.
- R-PA46-09 — PA45 R13 (unbounded jsonb width) / R14 (port-record stringification) unchanged for the read path; the new port record has a redacted `toString()`. **assigned to later work unit**; owner PA45/Backend.
- R-PA46-10 — **Access-event retention/purge has no owner implementation in this slice** (append-only by binding; one permanent row per request). **assigned to later work unit**; owner Operations/Backend; destination `docs/17:431` Q13 "Operations runbook and observability design" (Reviewer B RR-PA46-A). Recorded, not implied.
- R-PA46-11 — **Actor/reason domain extension** (any future SERVICE-actor denial, new reason class, or `SECURITY_AUTH_DENIED`/`SECURITY_AUDIENCE_MISMATCH` for this route) requires a CHECK-relaxing migration + mapping change; `RATE_LIMITED` 429 wiring inherits this dependency. **assigned to later work unit** (security audit-conformance); owner PA46/Security (Reviewer B RR-PA46-D, Reviewer A finding 5).
- R-PA46-12 — **Guarded-pool capacity/latency ceiling** for audit reads under the doubled transaction count (>4 concurrent reads may fail closed with 503). **assigned to later work unit**; owner capacity unit; destination `docs/18` growth/capacity inputs (`docs/18:134,245–248`) (Reviewer B RR-PA46-C). Accepted ceiling disclosed; container evidence §12.4.
- R-PA46-13 — **No metric/alert distinguishes audit-append outage from read outage** beyond the named WARN log marker (§7.6). **assigned to later work unit** (observability/security-operations); owner PA46/Operations (Reviewer B RR-PA46-B). PA46 provides the minimal PII-free log signal.
- R-PA46-04 — Controller defensive `UNAUTHENTICATED` (non-`OperationsRequestPrincipal`) writes no event; unreachable via the filter. **accepted consequence** (defensive branch, accurately characterized); owner PA46/Backend; destination later Operations hardening if reached.

**Reclassified (no longer residual/deferred):** filter-level authentication rejection (fix-0 R-PA46-03) is **fixed in current slice** by 1A (§6.1.2); docs/14 reconciliation (fix-0 R-PA46-01) is **fixed in current slice** by 2A (§11). Neither is deferred.

### 14.3 Implementation risks / mitigations
- Broad current-state test/CI manifest surface (§10.3). Mitigation: reconciled discovery sweeps (§10.5) + full `verify` as authority; update only current-state proofs, keep historical proofs byte-identical; re-measure, never invent.
- Append-only table cannot be TRUNCATEd/DELETEd for test reset. Mitigation: trace-scoped/delta assertions on the shared fixture; fresh-DB-per-test for the dedicated event ITs (precedent `CustomerOrderReadPrivilegesIT` per-test fixture). Existing `OperationsAuditReadFixture.reset()` TRUNCATEs only `audit.audit_fact`/`employee_account`/`outbox_event` (no FK to the new table, CASCADE does not reach it) so existing resets are unaffected.
- Flyway CRC32 checksum for the PA25 history entry must match the exact V021 bytes. Mitigation: compute from the actual file at implementation time (precedent `CustomerCatalogOfferReadAclBoundaryTests.java:104–107`).
- Historical PA25 reconstruction generator edit. Mitigation: §5.3.1 exact algorithm; immutable SHA pins prove byte-identity; cut-uniqueness assertions fail loudly on a malformed cut.

---

## 15. Goal alignment matrix (every decision/slice/test → binding goal)

| Plan element | Binding goal / success signal |
| --- | --- |
| New audit-owned table + two-action CHECK (§3.2) | Goal: persist exactly the two outcomes; SS1 exact action/actor/object constraints |
| Lifecycle CHECK + actor mapping + narrowing rationale (§3.2.1, §6.1) | SS1 DB-enforced lifecycle; SS2 frozen denial classification |
| SECURITY DEFINER append function, no `append_fact` (§3.3) | Goal: non-recursive access-event path; SS4 non-recursion |
| Append-only triggers + no runtime DML grant; 42501/P0001 split (§3.2, §5, §12.3) | Binding append-only; SS4 append-only/least privilege |
| One EXECUTE grant to existing `operations_iam_role`, no new role/edge (§5) | Binding minimal intrinsic ACL; SS4 exact grants/ACL; preserve `audit_reader_role` SELECT-only |
| UNIQUE(trace_id) + fingerprint replay/conflict (§4) | SS3 idempotent replay / stable conflict / no duplicate |
| Dedicated read-write txn after unchanged read txn; pool/flag decision (§7) | Binding explicit all-or-nothing boundary; no read-only broadening; SS3 atomicity |
| Filter-level 1A write point (§6.1.2) | SS2 rejected-read denial event incl. credential probing; 1A |
| Success/denial write points + fail-closed precedence (§6.1, §7.8) | SS2 one stable event per outcome, wire contract preserved; SS3 no false success/denial |
| Whole-DB delta proof (§8, §12.5) | SS5 explicit unexpected-write tests; preserve catalog-wide coverage |
| A2/reader/cursor/authority untouched (§6.2) | Goal preserve PA45 behavior; SS5 A2/contract/cursor/precedence unchanged |
| V021 additive; V001–V020 byte-identical (§3.1, §12.4) | SS5 V001–V020 unchanged |
| docs/14 in-band amendment (§11) | 2A; data-model truth source matches schema; preserve historical decisions |
| Single end-to-end slice (§9) | Gateflow behavior-based minimal slice rule |
| PG16 non-vacuity suite + build registration (§12) | SS4 PostgreSQL 16 proofs; SS5 explicit unexpected-write/denial tests |
| Residuals only for out-of-goal risks (§14) | Binding non-goals; no goal drift / no independent ACL / no R12 / no redaction events |

---

## 16. Gate state
- Current gate: `plan fix` (amended cumulative plan + fix artifact produced).
- Next entry point: `plan re-review` (Reviewer A `ds`, Reviewer B `qwen38flash`, identical frozen inputs, independent artifacts).
- This plan-fix task stops before `plan re-review`. No commit, push, PR, merge, approval, mark-ready, reviewer request, external comment, or implementation was performed. The only repository paths written by this task are `docs/gateflow/pa46-operations-audit-access-event-foundation-plan.md` and `docs/gateflow/pa46-operations-audit-access-event-foundation-plan-fix-1.md`. The Controller's pre-existing `docs/gateflow/project-execution-control.md` edit is not touched.
- Plan-fix validation performed: read-only hashes/inventory checks only (baseline plan SHA256 `256f4653a44fb4f4f4da732954a47a45b3a905946a9466639bba18ec7eda3680`, 517 lines / 64,283 bytes; worktree status shows only the pre-existing Control modification and untracked `.codex`). No source/test/migration/OpenAPI/CI/POM/README/docs/14/Control/review artifact was modified.
