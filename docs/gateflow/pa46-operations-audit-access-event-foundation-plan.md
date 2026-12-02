# PA46 — Operations Audit Access-Event Foundation — Implementation Plan (cumulative, fix-4)

- Work unit: `PA46-operations-audit-access-event-foundation`
- Gate: `plan fix 4` (this artifact is the amended cumulative plan; it stops before another independent `plan re-review`)
- Type: architecture-sensitive PostgreSQL persistence/migration + application transaction-boundary feature
- Branch: `codex/pa46-operations-audit-access-event-foundation`
- Binding scope source: `docs/gateflow/project-execution-control.md` — section "Active resume checkpoint - PA46", sub-section "PA46 operations audit access-event foundation - goal confirmation accepted" (goal confirmation accepted 2026-11-30), including user scope decisions **1A** and **2A** and the "Accepted plan-fix findings" list. Citations to Control below use section titles, not line numbers, because Control is a live controller document whose line offsets shift (Reviewer B open question 6).
- Author route: Codex / `gpt`, final bounded task `pa46-plan-fix4-gpt-20261130-01`, 2026-11-30. Fix-1 through fix-3 provenance remains historical in the unchanged reports; this task closes only the Controller-accepted final-round NULL-reason lifecycle correction, not implementation or independent acceptance.
- Fix inputs: initial Reviewer A `docs/reviews/plan-review-20261130-180804.md` (A1–A5) and Reviewer B `docs/reviews/plan-review-20261130-182004.md` (B1–B8); final re-review A `docs/reviews/plan-review-20261130-185054.md` (A-F1/A-F2 + open questions) and re-review B `docs/reviews/plan-review-20261130-191254.md` (B-F1…B-F9 + open questions); the Controller re-review adjudication; and user decisions 1A/2A. The fix-1 closure record is `docs/gateflow/pa46-operations-audit-access-event-foundation-plan-fix-1.md`; the fix-2 finding-by-finding closure record is `docs/gateflow/pa46-operations-audit-access-event-foundation-plan-fix-2.md`.
- Allowed write for this gate: exactly this plan file and the new fix artifact. No source, test, migration, OpenAPI, CI, POM, README, docs/14, Control, or review artifact is modified by the plan-fix gate.
- Second-re-review inputs: `docs/reviews/plan-review-20261130-202118.md` (A finding 1 and vacuity finding 2) and `docs/reviews/plan-review-20261130-203255.md` (B2-F1/B2-F2), plus Control's `plan fix 3` dispatch. Closure/measurements: `docs/gateflow/pa46-operations-audit-access-event-foundation-plan-fix-3.md`. Prior review/fix artifacts remain immutable provenance, not current closure authority.
- Final-round inputs: `docs/reviews/plan-review-20261130-210037.md` (A: pass-with-risks, no material finding) and `docs/reviews/plan-review-20261130-210444.md` (B: fail, medium B3-F1), reconciled by Control in favor of B's concrete denial+NULL counterexample. Fix-4 closure/measurements: `docs/gateflow/pa46-operations-audit-access-event-foundation-plan-fix-4.md`. A's implementation-time Flyway-wiring/re-measured-total notes remain obligations, not new blockers; neither submitted review is rewritten or treated as independent acceptance of fix-4.

> Status legend: **PROVEN** = behavior already established by current code/migrations/tests cited inline; **PLANNED** = behavior this plan proposes to implement and prove. Nothing below claims production readiness.
>
> Citation rule (Reviewer A open question 5, Reviewer B open question 6; re-review B finding 9): source/guard anchors are re-measured against the unchanged current worktree at fix-3 time; plan section anchors refer to this cumulative artifact. Where a cited range was stale in earlier fixes it is corrected here. Control is cited by section title. References to the data-model spec's validation subsections are always written `docs/14 §13.x` to avoid collision with this plan's own §13 (Commands/Completion/Stop/Report). If implementation finds a cited line has shifted, it re-measures from the named symbol/guard, never from the old offset.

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
5. Existing PA45 contract, cursor/pagination, authority precedence, A2 null semantics, and all V001–V020 bytes remain unchanged, with explicit tests for unexpected writes and denial paths. The whole-database unexpected-write proof is preserved for every table except the intentionally written `audit.audit_access_event` (§8.2, §12.5).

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
- `DefaultOperationsAuditReadService.execute` sets a 5-second deadline (`:83`) and enforces it at seven `budget(deadline)` checkpoints (`:51,56,58,78,88,90,95`); `OperationsAuditReadBoundaryTests.java:65` pins `budget(deadline)` to exactly 8 splits (7 checkpoints) and `:66` pins `5_000_000_000L` to exactly **1 occurrence (2 splits)** — the single production occurrence is the deadline definition at `DefaultOperationsAuditReadService.java:83` (re-review B finding 9; fix-1 said "2 occurrences", which conflated splits with occurrences).
- `OperationsWebConfiguration` (`:15–18`) is annotated only `@Profile("web")` + `@ConditionalOnWebApplication(SERVLET)`; it has **no** `@ConditionalOnProperty` on `onecall.operations-subject-read.enabled`. Both filter registrations (`:23,:36`) therefore exist even when the read flag is off, while the persistence-profile appender bean (§3.4) is flag-gated. This proves the flag-off credential-probe path reaches the filter and fails closed 503 when the port is absent (§6.1.2; re-review B open question 2 resolved).
- `OperationsOrderReadBoundaryTests.selectedProductionFiltersMatchIndependentExpressionsCensusRemainderAndHashes` (`:524–527`) reads the **entire production `OperationsBoundaryFilter.java`** and pins it three ways: the `boolean read =` statement equals the independent `EXPECTED_READ` text block (`:403`), the ERROR branch equals its independent text block (`:406`), and the **whole normalized source** equals the reconstructed `EXPECTED_PROBE_REQUIRED_ERROR_DELTA` text block (`:411`) with a fixed SHA-256 (`:415`); a route-literal census (`:391–400`) pins the exact whole-file/GET-region/ERROR-region/command-region literal multisets. Any filter edit (constructor, 1A write point, new route literal) requires regenerating those independent text blocks, SHA pins and census expectations in the same slice (§10.3). Its `errorDispatch` helper also constructs the real filter with the fully-qualified name at `:474` (a 15th test construction site the simple-name sweep misses).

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
| `object_type` | `text` | NO | none | CHECK single constant `AUDIT` (`object_type = 'AUDIT'`); function-supplied, not a parameter (§3.3); deliberate single-value narrowing (§3.2.1) |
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
    CONSTRAINT ck_audit_access_event_lifecycle CHECK ((
        (action_code = 'AUDIT_READ' AND actor_type = 'EMPLOYEE' AND actor_id IS NOT NULL AND reason_code IS NULL)
        OR (action_code = 'AUDIT_READ_DENIED' AND reason_code = 'UNAUTHENTICATED' AND actor_type = 'SERVICE' AND actor_id IS NULL)
        OR (action_code = 'AUDIT_READ_DENIED' AND reason_code IN ('FORBIDDEN','VALIDATION_FAILED','CURSOR_INVALID','CURSOR_FILTER_MISMATCH') AND actor_type = 'EMPLOYEE' AND actor_id IS NOT NULL)
    ) IS TRUE)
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

**Total lifecycle predicate (final-round B3-F1):** the exact form is `CHECK ((<existing allowed-shape expression>) IS TRUE)`, as expanded without changing any branch in §3.2. Only SQL TRUE is admitted; FALSE and UNKNOWN become FALSE. `reason_code` remains nullable for the valid `AUDIT_READ`/`EMPLOYEE`/non-null-actor/null-reason shape. For `AUDIT_READ_DENIED` with a null reason, both the `SERVICE`/null-actor and `EMPLOYEE`/non-null-actor forms previously made the OR expression UNKNOWN; both now fail `ck_audit_access_event_lifecycle` with SQLSTATE `23514` even on a direct owner INSERT. No arbitrary action, actor, object, reason or fingerprint domain is widened; all other named constraints, NOT NULL declarations and append-only triggers remain unchanged.

**Table/function parity:** on the common non-null trace/time, valid fingerprint and constant-object domain, the table CHECK and §3.3 function guard admit exactly six lifecycle classes: one success (`AUDIT_READ`, `EMPLOYEE`, non-null actor, null reason); one service denial (`AUDIT_READ_DENIED`, `SERVICE`, null actor, `UNAUTHENTICATED`); and four employee denials (`AUDIT_READ_DENIED`, `EMPLOYEE`, non-null actor, one of the four authenticated reasons above). The function's explicit denial+NULL guard remains unchanged and raises `P0001 AUDIT_ACCESS_ARGUMENT_INVALID` for both rejected null-reason forms. Every other lifecycle tuple is rejected by the function guard and/or the table's NOT NULL/domain/total-lifecycle constraints; SQL UNKNOWN must never count as an admitted table shape. §12.3 pairs direct INSERT and function controls across all six admitted classes and rejected classes, including NULL/arbitrary codes and crossed actor/reason shapes. The function always supplies `object_type='AUDIT'`; direct INSERT object-domain rejection remains separately required. This supersedes historical unqualified parity claims, not the intended narrowing or its extension policy.

This narrowing is intentional, not derived: it forbids arbitrary action/reason codes (binding success signal 1) and encodes the exact §6.1 mapping in database rules. **`object_type` is the single constant `'AUDIT'`** (re-review B open question 5 resolved): `ck_audit_access_event_object_type` is `CHECK (object_type = 'AUDIT')`, the append function supplies `'AUDIT'` literally and exposes no `object_type` parameter, and the port record (§3.4) carries no `object_type` field. This is a deliberate single-value domain, not a multi-value CHECK; any future object domain requires a new additive `V0NN` migration relaxing this CHECK (same extension rule as the reason/actor domain below). **Extension cost (stated explicitly):** any future in-domain case not covered here — e.g. a `SERVICE`-actor `FORBIDDEN`, a new reason class, a new `object_type`, or the `docs/17:656/657` `SECURITY_AUTH_DENIED`/`SECURITY_AUDIENCE_MISMATCH` outcomes expressed for this route — requires a new additive `V0NN` migration that relaxes `ck_audit_access_event_reason`/`ck_audit_access_event_lifecycle` (and/or `ck_audit_access_event_object_type`), plus the matching adapter/service mapping change (§6.1.1). That extension is owned by the later security audit-conformance unit (R-PA46-11), not by PA46. The narrowing and its cost are recorded in the docs/14 dictionary (§11) so the schema source of truth documents the choice. A container case asserts the intended narrowness: a `SERVICE`+`FORBIDDEN` append is rejected by design (`AUDIT_ACCESS_ARGUMENT_INVALID`), not by accident (§12.3).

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
- **Single clock strategy (re-review B open question 1 resolved):** every access-event `occurred_at` is system UTC captured once at its write point and `Instant.truncatedTo(ChronoUnit.MICROS)` (PostgreSQL `timestamptz` microsecond precision; matches the PA45 alignment at `DefaultOperationsAuditReadService.java:137–141`). The service exposes an injectable `Supplier<Instant>` (default system UTC) purely for deterministic unit tests, mirroring the existing `LongSupplier nanoTime` injection (`:43–47`); the filter's 1A write point uses `Instant.now().truncatedTo(MICROS)` directly with no injection. The two write points are **mutually exclusive per request**: an authentication failure never enters the service (§6.1.2), and a service-path request authenticated successfully so the filter writes nothing. There is therefore no request in which two clocks could disagree, and both apply the identical microsecond truncation, so the divergence is testability-only, not behavioral. The filter append runs **before** the service and is outside the service's 5-second request budget; it is bounded independently by the event transaction's own timeout 5 and `statement_timeout=2000ms`/`lock_timeout=250ms` (§7.3), and fails closed 503 on any failure (§6.1.2). Container tests (§12.4) exercise the filter path with the real clock; unit tests pin the service clock.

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
- Same identity + changed content (any of action/actor/reason/occurred_at) ⇒ stable conflict, proven by container test (§12.3). The adapter maps `AUDIT_ACCESS_ARGUMENT_INVALID` and `AUDIT_ACCESS_EVENT_CONFLICT` (and any SQL/data-access failure) to `Failure(SERVICE_UNAVAILABLE)`; the service then applies the fail-closed response precedence (§7.8).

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
3. **Two-tuple cut:** first cut the V021 tuple at `,\n  ["operations_iam_role","routine","audit.append_access_event` (new, unique), then cut V020 at `,\n  ["customer_iam_role","column","catalog_order.customer_order","id",` (unique first-row anchor). Current `:93` uses only the table prefix, which occurs for **14** V020 columns and is therefore **not unique**; strengthen that generator anchor to include `"id",` before adding an `indexOf==lastIndexOf` assertion. Both anchors cut at the same first-row comma as before, preserving bytes. Result: 432 tuples (the V019-era state).
4. `:100` `historyRows.size()).isEqualTo(20)` → `isEqualTo(21)`; `:101–102` `get(19)`=`020`/`V020…` → `get(20)`=`021`/`V021__audit_access_event.sql`.
5. **Two-history-entry cut:** first cut at `,\n  ["021",` (new), then at the existing `,\n  ["020",` (`:103`). Result: 19 entries (V019-era).
6. `:106–108` token list becomes `jsonb_array_length(expected_resolved) <> 450`, `count(DISTINCT value) FROM jsonb_array_elements(expected_resolved)) <> 450`, `jsonb_array_length(coalesce(actual_acls, '[]'::jsonb)) <> 450`, `count(*) FROM public.flyway_schema_history) <> 21`; each still asserted `indexOf == lastIndexOf && isNotNegative()`, then rewritten `450→432` / `21→19`.
7. **New routine-removal step:** remove the `audit.append_access_event` `$routines$` block (token above) so the derived V019-era script has no PA46 routine. This step is inserted before the role-graph deltas.
8. `:110–115` role-graph deltas (shared_context_targets, ARRAY membership, `edge_count <> 12→11`, removal of the `('audit_reader_role', external_names[4]),` line, `memberships=12→11` echoes) are **unchanged** (PA46 adds no edge).
9. `:120` SHA-256 pin `ae0261bf90f916323bd387ca5dc314ab425576b6a17560408e9bf9fee2db7e47` (LF) is **unchanged** — it is the immutable historical V019-era digest. The derived bytes must still hash to it; this is the proof that the reconstruction stayed byte-identical.

**`historicalV018Pa25Script()` (UNCHANGED):** it derives from `historicalV019Pa25Script()` output (`:124`), which is byte-identical after the fix. Its assertions (`:130` 432, `:132` index 410..432, `:137` cut token, `:140` 410, `:146` 19, `:149` cut, `:152–155` 432→410/19→18) and SHA pins (`:156` `8f02d4d4842e734f10eac0c15b431afa16eb062790773b8696ae0de67d63b451` LF, `:158` `b5e4bbdea2830effbbd244f15f00d2f69a950e625cae1a4cf51559bb29eddcc9` CRLF) all stay **byte-identical**. No edit is needed; its green SHA pins are the chain proof.

**Immutable historical digests (must not change):** V019-era LF `ae0261bf…`; V018-era LF `8f02d4d4…`, CRLF `b5e4bbde…`. The V018-era 410-tuple/18-history and V019-era 432-tuple/19-history targets are historical and stay.

**Consumers of the derived scripts (all must stay green; enumerated):** `CustomerCatalogOfferReadPrivilegesIT` (`:173` V018 → `/tmp/pa40a-old.sql`, `:178` V019 → `/tmp/pa27-identities.sql`, `:459` `pa25ApplyAndCheckRequireNineteenHistoryAndExact432Oracle`); `CustomerOrderReadPrivilegesIT.historicalProvision()` (`:76` V019 → `/tmp/pa42-historical.sql`) and `v020HasOnlyExactSeventeenTupleDelta()` (`:109`); `CustomerCatalogOfferReadAclBoundaryTests.historicalPa25()` (`:45–48`) and `pa25PinsNineteenHistoryAndIndependent432TupleOracle` (`:98–109`); `EvidenceRoleIvrAssociationAclBoundaryTests.pa25UsesExactEighteenHistoryAndIndependent410TupleOracle` (`:107–118`); `ActivationCommandRoleLeastPrivilegeIT` (`:98`); `OperationsIvrSessionReadsIT`; `CustomerOrderCreationBoundaryTests`; `EvidenceRoleIvrAssociationAclIT`.

**Dedicated reconstruction guard (new assertion, non-vacuity):** assert the reconstructed V019-era and V018-era scripts hash to the immutable digests before and after the PA25 edit. Add explicit `indexOf==lastIndexOf && isNotNegative()` guards for the two V019-generator tuple anchors (including the strengthened `"id",` anchor), the two history cuts and routine-removal block; do not claim the current broad V020 table prefix is unique. Existing literal-replacement uniqueness checks stay. The V018 generator remains byte-unchanged and is protected by its immutable output hashes.

#### 5.3.2 `current449Oracle` → `current450Oracle` decision per call site (Reviewer B finding 2)
`CustomerOrderReadPrivilegesIT.current449Oracle()` (`:35–44`) is retained as the **historical V020-state** oracle (432 + 17 = 449). A new `current450Oracle()` = `current449Oracle()` + the single PA46 tuple (450) is added and hosts the current-state assertion. Each call site is classified:

| file:site | current assertion | classification | target |
| --- | --- | --- | --- |
| `CustomerOrderReadPrivilegesIT.java:35–44` | defines 449 oracle | historical definition | keep `current449Oracle` (432+17); add `current450Oracle()` = `current449Oracle()` + the single PA46 tuple |
| `CustomerOrderReadPrivilegesIT.java:46–57` `approvedColumns()` | iterates `current449Oracle`, sums 85 customer columns | historical definition | **unchanged** — PA46 adds an `operations_iam_role` routine tuple, no customer column; consumers `CustomerSubjectDetailReadPrivilegeIT:467`, `CustomerEvidenceReadPrivilegeIT:523` stay green |
| `CustomerOrderReadPrivilegesIT.java:59` `@BeforeEach start()` | `fixture.start("019")` | shared baseline | unchanged (every method starts at 019) |
| `CustomerOrderReadPrivilegesIT.java:68–74` `upgrade()` helper | `:71` `migrationsExecuted==1` (019→latest) | split current/historical | `:71` `1`→`2` for latest 019→021; `:73` re-migrate `isZero()` unchanged. Of **7 original callers**, retain latest at `:92,:105,:142,:251`; replace `:134,:242,:288` with new `upgradeToV020()` (explicit target 020, 1 migration, validate, repeat 0; §5.3.3) |
| `CustomerOrderReadPrivilegesIT.java:90–103` `freshAndV019UpgradeReachTwentyMigrationsAnd449Tuples` | `upgrade()`; `start(null)`; 449/20 | current-state | `:95` `current449Oracle`→`current450Oracle`; `:96–97` delta `orderReadDeltaOracle()` (17) → 18-tuple set = `orderReadDeltaOracle()` + PA46 tuple; `:98` flyway `"20"`→`"21"`; `:99` `version='020'` stays `"1"`; `:102` `start(null)`→`current450Oracle`; method renamed (CI manifest) |
| `CustomerOrderReadPrivilegesIT.java:104–121` `v020HasOnlyExactSeventeenTupleDelta` | live 449 vs historical 432 prefix | current-state | `:106` `acls()==current449Oracle`→`current450Oracle`; `:118` `currentTuples` 449→450; `:119` `oldTuples` 432 unchanged; `:120` `subList(0,432)` unchanged; add `subList(432,449)`==V020 delta and row 449==PA46 tuple; `fixture.provision()` runs after full migration to 21 |
| `CustomerOrderReadPrivilegesIT.java:122–140` `v020ReplaysOldAndCompleteStatesExactly` | raw V020 replay at 019, then replay at completed history | historical V020 proof | `:130` 449 and `:132` 19 unchanged; `:134` uses `upgradeToV020()`, **not latest**; `:136` frozen SQL replay succeeds at exactly 20 history rows; `:137` remains `current449Oracle`. Assert complete 001..020 history, replay no-op snapshot and unchanged business snapshot; no V021 in this method (§5.3.3) |
| `CustomerOrderReadPrivilegesIT.java:141–184` `customerRoleCanReadOnlyApprovedColumns` | `:142` `upgrade()`; `:179` `current449Oracle` | current-state (re-review A-F2) | `:179` `current449Oracle`→`current450Oracle` (post-upgrade latest state — fix-1 wrongly classified historical); column-privilege probes unchanged (PA46 adds no customer column) |
| `CustomerOrderReadPrivilegesIT.java:241–249` `completedHistoryCannotRepairMissingGrantsOrAcceptInvalidSelfRows` | `:242` upgrade; `:243` ACL reject; `:244–248` history rejects | historical V020 proof | `:242` uses `upgradeToV020()`; positive replay controls before/after each of six mutations (§5.3.3). `:243` must reach `V020_ACL_REJECTED`; `:244–248` must reach `V020_HISTORY_REJECTED` only after the injected mutation. Keep rank-20 predicates and hostile rank **21** at `:248`: rank 21 is unoccupied at target 020, so no 23505 and no 21-row vacuity |
| `CustomerOrderReadPrivilegesIT.java:251` | `localRoleIsVerifiedAndRestoredAfterCommitRollbackAndReuse` | current-state | retain `upgrade()` latest 019→021 (2), then live provision; role-restoration probes unchanged |
| `CustomerOrderReadPrivilegesIT.java:279–297` | `successAndFailurePreserveEveryWriteInventory`, including raw V020 at `:293` | mixed, separate phases | injected failures at 019 remain historical; `:288` uses `upgradeToV020()` (1), **not latest**; `:293` raw V020 replay stays at 20/449, snapshot equality stays. Latest V021 delta/zero-write checks live only in the separate V021 method (§5.3.3) |
| `OperationsAuditReadRoleLeastPrivilegeIT.java:38` | `hasSize(449)==current449Oracle` | current-state | `hasSize(450)==current450Oracle` |
| `OperationsTrialPolicyReadRoleLeastPrivilegeIT.java:38` | 449 | current-state | 450/current450Oracle |
| `OperationsOrderReadRoleLeastPrivilegeIT.java:38` | 449 | current-state | 450/current450Oracle |
| `OperationsCatalogProductReadRoleLeastPrivilegeIT.java:114` | 449 | current-state | 450/current450Oracle |
| `OperationsLifecycleRoleLeastPrivilegeIT.java:117` | decompose 449 (remove operations_iam_role/ivr_role) → historical 290 | historical decomposition | keep 449 decomposition; the PA46 tuple is `operations_iam_role|` and is removed by the existing `removeIf`, so the historical recovery is unaffected; add a separate current-state 450 assertion if the method asserts latest ACL |
| `ActivationCommandRoleLeastPrivilegeIT.java:98` | decompose 449 → historical | historical decomposition | keep 449 (PA46 tuple removed by `removeIf`); unchanged |
| `CustomerBusinessNumberReadPrivilegeIT.java:159` | iterate `current449Oracle` for denial probes | current-state | iterate `current450Oracle` (probes must cover the new routine) |
| `EvidenceRoleIvrAssociationAclIT.java:621` | ladder 018→410 (`currentOracle`), 019→432 (`current432Oracle`), `start(null)`→449 | mixed | 018→410 and 019→432 steps stay historical; the `start(null)` latest assertion →`current450Oracle` |
| `EvidenceRoleIvrAssociationAclIT.java:654` | `acls()==current449Oracle` after `upgrade()`+`provision()` | current-state | `current450Oracle` |
| `EvidenceRoleIvrAssociationAclIT.java:713–714` | `provision()` then `acls()==current449Oracle`; iterate `current449Oracle` | current-state | both →`current450Oracle` (probe loop must cover the new routine) |
| `CustomerCatalogOfferReadPrivilegesIT.java:464` | iterate `current449Oracle` for revoke/grant probes | current-state | iterate `current450Oracle` |
| `CustomerCatalogOfferReadPrivilegesIT.java:471` | `acls()==current449Oracle` | current-state | `current450Oracle` |
| `CustomerCatalogOfferReadPrivilegesIT.java:524` | `operations_iam_role` filter `hasSize(14)` | **historical (V019-state)** | **unchanged** — this method's `upgrade()` is `target("019")` (`:171`), so V021 is never applied here; the count stays 14 (re-measured; do NOT raise to 15) |
| `ProductionDatabaseIdentityProvisioningIT.java:1400` | decompose 449→432→410; `actual.size()==449` | mixed | decomposition stays historical (449→432→410); the `actual` latest-state equality → 450/current450Oracle |
| `EvidenceRoleIvrAssociationAclBoundaryTests.java:111–112` | `tuples(current,"frozen")` 449 | current-state | 450 |
| `CustomerEvidenceBoundaryTests.java:193` | `provisioned` 449 | current-state | 450 |

`CustomerOrderReadPrivilegesIT` additionally gains the new current-state method `v021HasOnlyExactOneTupleDelta`, with exact setup/assertions/cleanup in §5.3.3. It never re-executes frozen V020 SQL after applying V021.

#### 5.3.3 Frozen V020 replay organization and current V021 proof (fix-3)
**Chosen organization: keep the three replay/reject/preservation methods historical at target 020; use a separate V021 delta method for latest 450/21 assertions.** Frozen `V020__customer_order_read_privileges.sql:1911–1933` admits only 19/20 history rows; its HISTORY guard precedes ACL checks (`:2012`). Neither changing that SQL nor treating a 21-row rejection as an ACL/history mutation proof is allowed.

- Shared setup stays `@BeforeEach start()` (`:59`): new `CustomerBusinessNumbersFixture`, `start("019")`, 432 ACL baseline. Shared `@AfterEach stop()` (`:60`) closes the current fixture even on failure. Do not call the live 450/21 PA25 provisioner in a target-020 phase; existing `historicalProvision()` remains the reconstructed V019 script.
- Add `upgradeToV020()` beside `upgrade()`: configure Flyway with the same admin datasource/locations but **`.target("020")`**; `migrate().migrationsExecuted==1`, `validate()`, repeated migrate ==0. Assert 20 applied/successful history rows, exact ordered versions `001..020`, no version 021, and `acls()==current449Oracle()`. The latest helper remains untargeted and expects 2 from 019; never use it for frozen SQL replay.
- `v020ReplaysOldAndCompleteStatesExactly` (`:122–140`): preserve historical provision, two committed raw replays at history 019 (`:127,:129`), 449 ACL equality and history count 19. Then `upgradeToV020()` (`:134`); capture full `snapshot` before replay, execute frozen SQL and commit (`:136`), assert snapshot equality, 20/001..020, `current449Oracle` (`:137`), `fixture_admin|fixture_admin` and unchanged original business snapshot. These are genuinely historical checks, not latest-ACL assertions.
- Add non-test helpers `assertV020CompleteReplayIsNoOp()` and `rejectsAtV020(mutation, category)`. The former checks 20/001..020 and 449, captures `snapshot`, commits an **unmutated** frozen V020 replay, then proves snapshot equality and role restoration. The latter invokes that positive control **before and after** existing `rejects()` (`:190–208`), which mutates inside a transaction, asserts exact `P0001`/`V020_<category>_REJECTED`, rolls back to its savepoint, proves rejection did not change the mutated-state snapshot, and finally rolls back the mutation. Use try/finally for connection rollback/close on all paths. Positive controls must succeed; an unmutated replay failure is never swallowed as an expected reject.
- `completedHistoryCannotRepairMissingGrantsOrAcceptInvalidSelfRows` (`:241–249`): call `upgradeToV020()` then use `rejectsAtV020` for **all six** existing mutations. `:243` revokes exactly the V020 delta and must report **ACL**, not HISTORY. At `:244–248`, preserve checksum NULL, forged description, wrong script, success=false and rank20→21; each must report HISTORY. Rank 21 is free here. Before/after controls prove clean state succeeds, each mutation is independently rolled back, and the next control again sees exact 20/449; this eliminates the formerly vacuous 21-history pass.
- `successAndFailurePreserveEveryWriteInventory` (`:279–297`): keep both injected failures at target 019 with historical provision; retain business snapshot, but use `upgradeToV020()` at `:288` before the committed raw replay at **`:293`**; assert 20/449 and full before/after snapshot equality. This additional replay site is the same root cause and must not escape the target-020 rule.
- `v021HasOnlyExactOneTupleDelta` (new `@Test`): explicitly **close** the inherited 019 fixture, replace it with a new fixture and `start("020")`; assert exact 20/449. Configure a local untargeted Flyway instance, migrate exactly **1** (020→021), validate and repeat migrate **0**. Assert exact 21 rows/ordered `001..021`, exactly one V020 row and one V021 row, `current450Oracle()`, set difference against 449 equals the one PA46 EXECUTE tuple and reverse difference empty. Assert the newly created access-event table is empty. Capture `fixture.businessSnapshot()` **after** migration, then run live `fixture.provision()` apply/check, reassert 21/450 and unchanged post-migration business snapshot. Do not compare the unfiltered business snapshot across V021 table creation (`CustomerBusinessNumbersFixture:186–192` enumerates table names). No raw V020 execution; `@AfterEach` closes this replacement fixture. Fresh/latest and role-restoration methods retain their latest 21/450 checks.
- **Exact CI manifest edits:** in `.github/workflows/ci.yml:2618–2629` `pa42_container_additions['com.onecall.archtests.container.CustomerOrderReadPrivilegesIT']`, replace only `freshAndV019UpgradeReachTwentyMigrationsAnd449Tuples` with `freshAndV019UpgradeReachTwentyOneMigrationsAnd450Tuples`; preserve the other **9** method names (including the three historical methods above). Add `v021HasOnlyExactOneTupleDelta` under the same FQCN in `pa46_container_additions`, disjoint from those 10 methods. Final class report set is those **10 + 1 = 11** tests, exact equality/no skip. Non-test helpers do not count. Retain existing Failsafe include `**/CustomerOrderReadPrivilegesIT.java` (`backend/pom.xml:228`); new IT includes still only 52→54. Re-measure aggregate method totals from reports (§12.7), not by assuming this is the only PA46 addition.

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
- Location: `OperationsBoundaryFilter.doFilter`, REQUEST branch. Compute `boolean auditRead = read && "/api/v1/operations/audit".equals(path);` **after the complete `boolean draft` statement and before the admission `if`**, not between `boolean read` and `boolean catalog`. This preserves the immediate-next-marker requirement of `OperationsOrderReadBoundaryTests.statement` (`:314–340`) and the unchanged independent GET expression. This reuses `read` and does **not** add a second `|| "/api/v1/operations/audit".equals(path)` occurrence, so the `OperationsAuditReadBoundaryTests` split pin stays 2. The ERROR branch is untouched (byte-frozen R1).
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
- **Fail-closed when the event cannot be committed** (1A): any append failure — including a missing port bean (e.g. `onecall.operations-subject-read.enabled=false`, so the persistence-profile bean is absent) — yields `503 SERVICE_UNAVAILABLE` with the same trace, never a 401 without evidence. **Reachability proven (re-review B open question 2):** `OperationsWebConfiguration` carries only `@Profile("web")` + `@ConditionalOnWebApplication(SERVLET)` and **no** `@ConditionalOnProperty` (`:15–18`), so both filter registrations (`:23,:36`) exist regardless of the read flag; the appender bean is flag-gated (§3.4), so with the flag off the `ObjectProvider` is empty and `getObject()` throws → caught → 503. The flag-off probe path is therefore reachable, not hypothetical. **Deliberate documented consequence:** with the read feature disabled, a credential probe of the audit route returns 503 (fail closed) rather than PA45's 401, because denial evidence cannot be persisted; this matches the existing flag-off behavior for valid tokens (controller `service()` → 503) and avoids a silent audit gap. This is the 1A-ratified fail-closed direction (Control 1A: "fail closed if the event cannot be committed"); the 401 wire contract is preserved exactly when the event commits. A container case asserts this flag-off behavior (§12.4).
- Wrong-path/method (`read==false`) → `NOT_FOUND` before authentication → no event, zero business SQL (preserves `OperationsAuditFactsReadIT.rejectedRoutesAndMethodsReturnGeneric404WithoutBusinessPorts`).

### 6.2 A2 null projection and reader zero-write preservation (binding)
- `project(...)`/`validate(...)`/`occurredAt(...)` (`DefaultOperationsAuditReadService.java:126–175`) are **not** modified. A2 null semantics (SQL NULL → JSON null; non-projectable stored snapshot → JSON null; no raw leak) are unchanged and re-proven by the existing A2 regression tests (§12.5).
- The pure reader (`JooqOperationsAuditReader`, `audit_reader_role` scope) remains zero-write. Access-event persistence is a separate, explicit adapter/transaction; the reader adapter is not touched. The PA45 "zero-write" invariant is refined to: (a) every table **except** `audit.audit_access_event` is byte-unchanged by the read flow (whole-DB digest preserved, §8.2), (b) reader scope zero-write, (c) infrastructure-failure paths write nothing, while (d) success/denial each persist exactly one access event.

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
- `operationsSubjectReadAuditAccessEventTransactionManager` — `DataSourceTransactionManager` on `operationsSubjectReadDataSource`, `setRollbackOnCommitFailure(true)`, `setEnforceReadOnly(false)` (mirrors `:116–123`).
- `operationsSubjectReadAuditAccessEventTransactionTemplate` — `REQUIRES_NEW`, `ISOLATION_READ_COMMITTED`, `readOnly=false`, timeout 5, with the same `GuardedReadDataSource.assertClean()` finally-wrapper as the catalog-sale template (`:126–141`). The adapter asserts these exact settings at construction (mirrors `CatalogSaleLifecycleConfiguration.java:20–21`).
- **Bean-name qualifier-guard compliance (re-review B finding 3; recommended rename adopted):** both new bean methods take their `DataSource`/`DataSourceTransactionManager` parameter with `@Qualifier("operationsSubjectReadDataSource")` / `@Qualifier("operationsSubjectReadAuditAccessEventTransactionManager")`. Two existing unit guards iterate **every** declared method of `OperationsSubjectReadPersistenceConfiguration` and require each `DataSource`/`DSLContext`/`OperationsReadContext`/`TransactionTemplate`/`DataSourceTransactionManager` parameter's `@Qualifier` to `startsWith("operationsSubjectRead")`: `OperationsSubjectReadConfigurationTests.everyReadBeanUsesExactQualifiedDatasourceDslAndContext` (`:79–95`, guard loop `:80–88`) and `OperationsCatalogVersionConfigurationTests.reusesSamePhysicalDslBinding` (`:39–44`, guard `:40–41`). The `operationsSubjectReadAuditAccessEvent*` names satisfy both guards with **zero guard edits**; neither configuration test is modified. The beans stay in this configuration class because it already owns the guarded pool, the read `DataSourceTransactionManager` and the catalog-sale read-write precedent (`operationsSubjectReadCatalogSaleTransactionManager/Template`, `:114–141`); moving them elsewhere would either duplicate the pool wiring or violate the `OperationsAuditReadConfiguration` forbidden-string guard. The appender's own `@Qualifier` references (§12.6) use the same new names.
- Sequencing: the event transaction runs **after** the read transaction completes (success commit or denial rollback), never nested inside it. Both are `REQUIRES_NEW` on the same pool; because the read transaction has already released its connection, the two borrowals are sequential per request, not simultaneous.
- Role switching inside the event transaction (explicit, verified): witness `session_user=pa36_operations`, `current_user=pa36_operations`, `autoCommit=false`, `readOnly=false`, isolation `READ_COMMITTED`, `pg_backend_pid`, `txid_current`; set `LOCAL statement_timeout='2000ms'`, `lock_timeout='250ms'`, `idle_in_transaction_session_timeout='5000ms'`; `SET LOCAL ROLE operations_iam_role`; assert `current_user=operations_iam_role`; call `SELECT audit.append_access_event(?::uuid, ?::timestamptz, ?::text, ?::text, ?::uuid, ?::text, ?::text)`; `SET LOCAL ROLE NONE`; assert `current_user=session_user=login`. Any assertion/SQL failure → rollback + `Failure(SERVICE_UNAVAILABLE)` (mirrors `JooqCatalogSaleLifecycleRepository.java:35–73,89–95`).

### 7.4 Deadline interaction (Reviewer B finding 7)
**Decision: add one `budget(deadline)` checkpoint immediately before the event append** in `DefaultOperationsAuditReadService.execute`, so an already-exhausted 5-second budget fails closed (`SERVICE_UNAVAILABLE`, no event, no page) rather than starting an append that cannot finish. This makes the budget cover the whole request including the append decision.
- Guard reconciliation: `OperationsAuditReadBoundaryTests.java:65` `budget(deadline)` split moves **8 → 9** (7 → 8 checkpoints); the assertion description "seven 5-second budget checkpoints" → "eight". `:66` `5_000_000_000L` stays at **one occurrence / two splits** in `DefaultOperationsAuditReadService`; no second copy of that literal is introduced in that class. The filter uses the transaction timeout, not another nanoTime deadline. New transaction beans may use `setTimeout(5)`; that is not another occurrence of the guarded nanosecond literal. This is an enumerated §10.3 current-state guard edit, not a silent change.
- The event transaction's own timeout 5 and `statement_timeout=2000ms`/`lock_timeout=250ms` bound the append independently; the pre-append budget check prevents starting an append with no remaining request budget.

### 7.5 Capacity / latency (Reviewer B finding 7)
- Each audit read performs two sequential `REQUIRES_NEW` borrowals on a 4-connection pool (`connectionTimeout=3000`). The existing 5-second monotonic deadline gates the **decision to start** the append; it does not cancel a borrow/SQL already started. An append begun just before expiry can add a borrow up to 3 seconds and a statement up to 2 seconds (plus scheduling/commit overhead); do not claim a hard 5- or 8-second HTTP SLA. The bounded local container cases in §12.4 require a stated 10-second observed response ceiling, not a production latency guarantee. The transaction timeout remains 5 seconds; no second service timeout literal/deadline is added.
- Under ≥5 concurrent audit reads the second borrowal can wait up to 3s and, on timeout, convert an already-successful read into a fail-closed 503 (page dropped per §7.7). This is an **accepted availability ceiling**, recorded as R-PA46-12 with owner (capacity unit / `docs/18` growth inputs), not silently ignored. The same ceiling applies to unauthenticated probe storms; the attacker-driven amplification/starvation case is separately classified as R-PA46-14 (§14.2) with a bounded container proof (§12.4).
- Container evidence (§12.4): (a) 4 concurrent audit reads (pool size) all return 200 with exactly one event each and no pool-timeout 503; (b) an injected pool-borrow timeout on the append yields 503 with no event and no page (fail closed, no false success). The >4 ceiling is disclosed as a residual rather than claimed away.

### 7.6 Operator-visible failure signal (Reviewer B finding 7, RR-PA46-B)
- The adapter emits a **non-throwing, PII-free** WARN log on any append failure with a fixed marker `OPERATIONS_AUDIT_ACCESS_APPEND_FAILED` and the failure class only (e.g. `CONFLICT`, `ARGUMENT_INVALID`, `SQL_FAILURE`, `POOL_TIMEOUT`); no trace content, actor id, reason payload, token or SQL text is logged. This distinguishes "audit trail is not being written" from "read database is slow" for an operator.
- The signal is best-effort: a logging failure never changes the fail-closed response. The response wire contract is unchanged (503 `SERVICE_UNAVAILABLE`). A metric/alert hookup is owned by the observability/security-operations unit (R-PA46-13); PA46 provides the named log marker as the minimal operator signal.

### 7.7 Response commit ordering (all-or-nothing observable behavior)
- Success: read txn commits (zero-write) → pre-append budget check → event txn commits `AUDIT_READ` → service returns page → controller serializes 200 (`OperationsAuditReadController.java:57–63`). If the event txn fails/rolls back → `Failure(SERVICE_UNAVAILABLE)` → 503; the page is **not** delivered. At service return, a committed event precedes page release; append failure suppresses the page. Final HTTP delivery also has the serialization/finish over-record window below; a committed event does not guarantee a delivered 200. No partial event and no falsely delivered success (success signal 3).
- Denial: read txn rolls back (zero-write) → event txn commits `AUDIT_READ_DENIED` → service rethrows the original `Failure` → original PA45 status/code. If the denial event txn fails → `Failure(SERVICE_UNAVAILABLE)` → 503 (fail-closed; §7.8).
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
`OperationsAuditReadFixture.inventory()` (`:261–273`) currently returns a **String**, not a map: sorted `table:md5\n` entries from `pg_class … relkind='r'` (every user table, including Flyway history). PA46 **does not narrow it to two tables**. Add these concrete APIs in that same fixture, not a new helper class:
- `Map<String,String> tableDigests() throws Exception`: retain exactly the current catalog query, quoting, table ordering, row-to-JSON ordering, md5 and `EMPTY` sentinel; return a sorted `TreeMap` keyed by the catalog's qualified table identity. A missing/extra table is observable, not ignored.
- `static Set<String> changedTables(Map<String,String> before, Map<String,String> after)`: sorted union of both key sets, keeping each name for which key presence differs or `!Objects.equals(before.get(name), after.get(name))`. Return a `TreeSet`; do not use only the intersection.
- Keep `String inventory() throws Exception` with its existing signature and exact `table:md5\n` shape, implemented by formatting `tableDigests()`. Add `String inventory(Set<String> excluded) throws Exception` using the same formatting and filtering only explicit keys; success/denial callers may exclude exactly `Set.of("audit.audit_access_event")`, never exclude a schema or use a two-table allowlist. No alternative `inventoryIgnoringAccessEvents()` API is needed.
- The refined invariant for success/denial: the before/after **changed-table set equals exactly `{audit.audit_access_event}`**, and every other table's digest is byte-identical. This preserves coverage of `platform.idempotency_record`, `platform.outbox_event`, `operations_iam.employee_account`, `evidence.*`, `sharing.*`, `catalog_order.*`, etc.

### 8.2 Exact delta assertion
For each success/denial method: finish reset/seed/failure-injection setup first; capture `before = fixture.tableDigests()` and the trace/count baseline **immediately before the first request in the asserted sequence**; perform and await all requests and committed appends; capture `after = fixture.tableDigests()` **before cleanup, reset or another request**. Assert `changedTables(before, after) == Set.of("audit.audit_access_event")`, equal other-table digests and exactly the intended per-trace events (§12.5). Infrastructure/500 paths take a **new** before/after pair around that segment and assert `changedTables` empty and whole-DB `inventory()` unchanged. An authority denial in the frozen mapping is a denial event, not a zero-write infrastructure failure. Page calls at `OperationsAuditFactsReadIT:252,254` are inside their own before/after pair (§12.5); do not take `before` after those calls and claim to have proved their delta.

### 8.3 Mutation non-vacuity
Transient, reviewable procedure (implementation gate only; no mutation in this plan-fix):
1. On the completed, green implementation, save the intended appender bytes and a clean temporary baseline of that candidate under `/tmp`; save the scoped baseline diff. This baseline includes the legitimate PA46 implementation, not pre-PA46 HEAD.
2. Temporarily edit `JooqOperationsAuditAccessEventAppender.append(AccessEvent)` in the §10.1 path and add a **transient** `public static Supplier<Connection> mutationAdmin` field in that class. In `OperationsAuditAccessEventsIT.unexpectedWritesAreDetectedAcrossAllTables` temporarily assign a supplier wrapping `fixture.admin()` and reset it in finally. After the event append transaction commits, before returning its id, use this **test-only injected admin connection** to execute `UPDATE operations_iam.employee_account SET revision=revision+1 WHERE id=?` for the seeded event actor and commit. Save both file edits in the reviewable mutation diff; never use a production credential or new runtime grant. Do not put the UPDATE under `operations_iam_role` (42501 would only prove privilege rejection, not the digest oracle). The field, supplier, admin SQL and test assignment are all removed on restoration.
3. Run the focused `OperationsAuditAccessEventsIT` success/delta case from §12.4. Required **red**: HTTP read/event still succeeds, but `changedTables` includes **both** `audit.audit_access_event` and `operations_iam.employee_account`, failing the exact-singleton assertion. A compile failure, 42501, or missing event is not the required red proof.
4. Restore both files byte-for-byte to the saved candidate, remove the transient admin harness and run the identical case **green**. Compare restored files against the temporary candidate baseline with `git diff --no-index`; required exit 0 and empty diff. Also require the candidate-relative `git diff` to be empty (a temporary local index/tree may be used, **no commit**). The ordinary pre-implementation-HEAD diff remains the intended implementation, so it is not falsely claimed empty.
5. Record file/method surfaces, reviewable transient patch, exact commands/exits, red assertion output, green output, candidate hashes and empty-restoration-diff evidence in the PA46 implementation artifact (§13.4). Review must confirm no mutation/admin hook remains in the intended diff. This proves the catalog-wide assertion is live without shipping a mutation or adding product behavior.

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
  5. `DefaultOperationsAuditReadService`: inject `ObjectProvider<OperationsAuditAccessEventPort>` and an injectable `Supplier<Instant>` clock (default system UTC; package-private constructor mirrors the existing `nanoTime` injection, `:43–47`); capture `occurredAt` once per call (microsecond-truncated); add the pre-append budget checkpoint (§7.4); implement §6.1–6.2 + §7.7/§7.8 orchestration. Authority precedence, budget checkpoints, projection, and sanitization are preserved.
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
- `OperationsAuditReadFixture.java` — add `Map<String,String> tableDigests()`, `static Set<String> changedTables(Map<String,String>,Map<String,String>)`, `String inventory(Set<String> excluded)` and per-trace access-event inspection helpers exactly per §8; preserve no-arg `inventory()` String shape; do **not** TRUNCATE the append-only table.
- `OperationsAuditReadRoleLeastPrivilegeIT.java` — `:38` 449→450/current450Oracle; add new-table denial assertions (42501 runtime / P0001 owner).
- `OperationsBoundaryFilter`-related web tests (`OperationsAuditReadWebTests`, `OperationsSubjectReadBoundaryTests` filter assertions) — add 1A filter-denial cases; keep the `|| "/api/v1/operations/audit".equals(path)` split pin at 2 and the ERROR-branch byte-freeze. **`OperationsAuditReadWebTests.java:126` is also a filter constructor call site** (updated below, not merely a new-case host).

Modified (constructor / call-site compilation surface — re-review A-F1 / B-F1; these break `test-compile` before any `verify`, so each is an explicit in-boundary edit, **not** a compatible overload):

**Decision: evolve the signatures in place and update every call site; no two-arg compatibility overload is added** (a compat overload would leave the 1A write point unwired on the old path and silently weaken the binding). The filter constructor gains `ObjectProvider<OperationsAuditAccessEventPort>`; `OperationsAuditReadService.list` gains `UUID traceId`; `DefaultOperationsAuditReadService` gains the port provider + `Supplier<Instant>` clock.

- **`new OperationsBoundaryFilter(...)` — all 15 test construction sites** pass the new port provider (a mock/empty `ObjectProvider` in unit/web tests; the real provider in container tests). Simple-name sites (14): `OperationsTrialPolicyReadWebTests.java:116`, `OperationsSubjectsWebTests.java:47`, `OperationsOrderReadWebTests.java:115`, `OperationsCatalogVersionWebTests.java:55`, `OperationsCatalogDraftWebTests.java:61`, `OperationsActivationReadWebTests.java:60`, `OperationsAuditReadWebTests.java:126`, `operations/OperationsTrialPolicyReadTestProviders.java:72`, `operations/OperationsSubjectReadTestProviders.java:91`, `operations/OperationsOrderReadTestProviders.java:76`, `operations/OperationsIvrSessionReadTestProviders.java:85`, `operations/OperationsCatalogProductReadTestProviders.java:64`, `operations/OperationsAuditReadTestProviders.java:75`, `operations/OperationsActivationReadTestProviders.java:81`. **Fully-qualified site (1, missed by a simple-name sweep): `architecture/OperationsOrderReadBoundaryTests.java:474`** (`new com.onecall.core.operations_iam.internal.web.OperationsBoundaryFilter(`). Main registrations `OperationsWebConfiguration.java:23,36` are in §10.2.
- **`new DefaultOperationsAuditReadService(...)` — all 3 sites** pass the port provider + clock: `OperationsAuditReadServiceTests.java:27` (the `timed()` helper — re-review A open question 2: this direct-constructor site is explicitly listed, not only `OperationsAuditReadTestProviders`), `operations/OperationsAuditReadTestProviders.java:67`, main `OperationsAuditReadConfiguration.java:29` (§10.2).
- **`OperationsAuditReadService.list(...)` call sites** gain the trace argument (40 calls total): `OperationsAuditReadConfigurationTests.java:50,58` (2), `OperationsAuditFactsReadIT.java:252,254` (2, distinct per-call traces, §12.5), main `OperationsAuditReadController.java:39` (1, passes `OperationsBoundaryFilter.trace(request)`), and all 35 calls in `OperationsAuditReadServiceTests.java:45,48,50,52,58,81,86,97,134,137,143,148,156,161,169,171,173,176,185,187,189,191,193,200,203,208,210,213,218,220,258,275,286,312,342`. Each independent invocation uses a distinct deterministic test UUID; only explicit replay/conflict proofs reuse identity. The `:258` helper accepts/creates a per-invocation trace, and `:275`/`:286` cover the separately constructed timed services, not only `graph.service`.
- **`OperationsAuditReadConfigurationTests.java` (re-review A-F1; was absent from the write boundary):** the context at `:39–48` registers only `OperationsAuditReadConfiguration` + `JooqOperationsAuditReader` and four `operationsSubjectRead*` singletons — **no access-event port**. Edits: (a) register a Mockito stub port singleton `beans.registerSingleton("operationsAuditAccessEventPort", stubPort)` alongside `:43–46`, returning a non-null deterministic event UUID from `append`; (b) `:50` gains a trace argument and verifies exactly one append with that trace; (c) clear only the mock's recorded interactions after that success, then `:58` gains a **different** trace and the injected `DataAccessException` asserts zero **new** port interactions; (d) new method `missingAccessEventPortFailsClosedWithoutPage` uses a second context with no port and asserts the success read fails closed `SERVICE_UNAVAILABLE` with no page. CI gains that method. **Singleton-registration is chosen**, not a production test-profile bean. `OperationsAuditReadTestProviders` registers the same non-null-returning mock in its bean factory for both service and filter; non-audit constructor callers pass their existing factory's empty provider and do not add audit behavior.
- **`architecture/OperationsOrderReadBoundaryTests.java` whole-source filter pin (re-review B-F1):** the calling test is at `:524–527`; independent source constants are `EXPECTED_PREFIX` (`:18`), `EXPECTED_REQUIRED_ERROR` (`:56`), `EXPECTED_BETWEEN` (`:75`), `EXPECTED_READ` (`:90`), `EXPECTED_SUFFIX` (`:103`), concatenated complete sources (`:226–227`) and their hashes (`:228–229`). Assertions are at `:403,:406,:411,:415`; `:411` compares **exact whole source**, not normalized tokens. Update prefix/suffix for imports, provider constructor/field, post-draft `auditRead` and auth-catch write point; regenerate both complete-source hashes. **Keep `EXPECTED_READ`, all ERROR branch bytes, GET census and customer filter unchanged.** In `census` (`:383–400`), add one audit-route literal to the Operations whole-file expected multiset and Operations outside-read/outside-error expected list; keep the customer expectations unchanged. Preserve immediate marker adjacency (`statement`, `:314–340`) by the placement specified in §6.1.2. Update the existing mutation/sentinel source fixtures to the new current prefix/suffix while preserving their deliberate bad-route/error mutations; no historical migration or ERROR contract is re-pinned. The audit `|| …` split stays 2.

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
| `CustomerOrderReadPrivilegesIT.java` | per §5.3.2/§5.3.3 | 449/20 latest, historical replay | latest 450/21; add current450Oracle + V021 delta method; latest `upgrade()` 1→2 with 4 retained callers; 3 callers use target-020 helper. `:137` historical 449, `:179` latest 450; `:248` hostile rank stays 21 at target 020; `:243–248` positive controls; `:136,:293` never replay V020 at latest | mixed |
| **Absolute `flyway_schema_history` `isEqualTo("20")` → `"21"` (re-review B-F1; all in the 52-include Failsafe allowlist):** | | | | |
| `CustomerCatalogOffersIT.java:49` | `count(*) … WHERE success` | "20" | "21" | current |
| `CustomerOrderRoleLeastPrivilegeIT.java:28,187` | `count(*) … WHERE success` | "20" | "21" | current |
| `CustomerBusinessNumbersIT.java:52` | `count(*) … WHERE success` | "20" | "21" | current |
| `CustomerSubjectsIT.java:77` | `count(*) … WHERE success AND type='SQL'` | "20" | "21" | current |
| `CustomerEvidenceIT.java:82` | `count(*) … WHERE success AND type='SQL'` | "20" | "21" | current |
| `OperationsSubjectReadsIT.java:41` | `count(*) … WHERE success AND version IS NOT NULL` | "20" | "21" | current |
| `OperationsSubjectReadRoleLeastPrivilegeIT.java:216` | `count(*) … WHERE success AND version IS NOT NULL` | "20" | "21" | current |
| `OperationsCatalogDraftRoleLeastPrivilegeIT.java:36` | `count(*) … WHERE success AND version IS NOT NULL` | "20" | "21" | current |
| `OperationsCatalogVersionRoleLeastPrivilegeIT.java:44` | `count(*) … WHERE success AND version IS NOT NULL` | "20" | "21" | current |
| `OperationsActivationReadRoleLeastPrivilegeIT.java:93` | `count(*) … WHERE success AND version IS NOT NULL` | "20" | "21" | current |
| `ActivationCommandRoleLeastPrivilegeIT.java:101` | `count(*) … WHERE success` | "20" | "21" | current |
| `OperationsIvrSessionReadsIT.java:314` | `count(*) … WHERE success AND version IS NOT NULL` | "20" | "21" | current |
| `OperationsActivationReadsIT.java:26` | `count(*) … WHERE success AND version IS NOT NULL` | "20" | "21" | current |
| `CustomerOrderReadPrivilegesIT.java:98` | `count(*) … WHERE success` | "20" | "21" | current |
| `OperationsCatalogDraftLifecycleIT.java:13` | `string_agg(version …)` pinned to `IntStream.rangeClosed(1,20)` | 1..20 | `rangeClosed(1,21)` (method name `postgres16RunsExactlyV001ThroughV018` kept; CI manifest stable) | current |
| `backend/src/test/java/com/onecall/archtests/container/CustomerOrdersReadIT.java:91–95` | `postgres16FullChainAndCustomerRuntimeRoleAreUsed`: successful `string_agg(version,',' ORDER BY installed_rank)` | 001..020 (`rangeClosed(1, 20)` at `:94`) | **001..021**, `IntStream.rangeClosed(1, 21)`; keep exact ordered equality so missing/extra versions fail; no method rename | current |
| **Untargeted `migrationsExecuted` deltas that change after V021 (re-review B-F1):** | | | | |
| `DatabaseRuntimeAclRbacHardeningIT.java:128,327` | untargeted `current.migrate()` from 014 | 6 | 7 | current |
| `CustomerCatalogOfferReadPrivilegesIT.java:462,480` | untargeted inline `migrate()` from 019 | 1 | 2 | current |
| `CustomerBusinessNumberReadPrivilegeIT.java:47` | untargeted `latest.migrate()` after `upgrade()` to 015 | 5 | 6 (015→021) | current |
| `CustomerSubjectDetailReadPrivilegeIT.java:466,572,593` | `latest().migrate()` (target-020→021) | 5 | 6 | current |
| `CustomerSubjectDetailReadPrivilegeIT.java:554` | `latest().migrate()` (target-020→021) | 4 | 5 | current |
| **Target-020 helpers that must become target-021 (they run live PA25, which requires 21 history after V021):** | | | | |
| `CustomerEvidenceReadPrivilegeIT.java:50` | `latest()` `target("020")`, `migrationsExecuted==3` | 020 / 3 | `target("021")` / 4 | current |
| `CustomerEvidenceReadPrivilegeIT.java:692` | `current().info().applied()` hasSize | 20 | 21 | current |
| `CustomerSubjectDetailReadPrivilegeIT.java:50` | `latest()` `target("020")` | 020 | `target("021")` | current |
| `CustomerSubjectDetailReadPrivilegeIT.java:377` | `currentHistory()` applied hasSize + rank-18/19/20 probes | 20 | 21 (rank-18/19/20 version-pinned probes unchanged; optional +rank-21 V021 probe) | current |
| `EvidenceRoleIvrAssociationAclIT.java:562` | `provision()` `20 - applied` + `target("020")` | 20 / 020 | `21 - applied` / `target("021")` | current |
| `EvidenceRoleIvrAssociationAclIT.java:736,748,859` | direct `target("020").load().migrate()` | 020 | `target("021")` | current |
| **Other current-state migration-set guards surfaced by re-review:** | | | | |
| `OperationsCatalogVersionRoleLeastPrivilegeIT.java:48` | `noV019IsNeededOrPresent` names hasSize | 20 | 21 | current |
| `OperationsCatalogVersionRoleLeastPrivilegeIT.java:52` | names contains V019/V020 | +V021 | contains V019/V020/V021 | current |
| `OperationsCatalogVersionRoleLeastPrivilegeIT.java:53–55` | historical filter excl V019/V020 hasSize(18); `names.noneMatch(V021)` | 18 / no V021 | filter also excl V021 (hasSize stays 18); `noneMatch(V021)` moves to `historical`, `names` now contains V021 | current |
| `OperationsCatalogVersionRoleLeastPrivilegeIT.java:57–58` | `version='019'`/`'020'` probes | "1" | unchanged (version-pinned historical) | historical |
| `EvidenceRoleIvrAssociationAclIT.java:621,654,713–714` | latest ACL | 449 | 450 (ladder 018→410/019→432/020→449 historical) | current |
| `OperationsTrialPolicyReadRoleLeastPrivilegeIT.java:38` | ACL hasSize | 449 | 450 | current |
| `OperationsOrderReadRoleLeastPrivilegeIT.java:38` | ACL hasSize | 449 | 450 | current |
| `OperationsCatalogProductReadRoleLeastPrivilegeIT.java:114` | ACL hasSize | 449 | 450 | current |
| `OperationsLifecycleRoleLeastPrivilegeIT.java:117` | 449 decomposition | 449 | unchanged historical decomposition (PA46 tuple removed by removeIf) | historical |
| `ActivationCommandRoleLeastPrivilegeIT.java:98` | 449 decomposition | 449 | unchanged historical | historical |
| `CustomerBusinessNumberReadPrivilegeIT.java:159` | iterate current449Oracle | 449 | current450Oracle | current |
| `CustomerCatalogOfferReadAclBoundaryTests.java:50,54–58` | `currentMigrationProof` name set + cut ladder | 20; remove V020→19; remove V019→18; hostile V020/V019 | 21; remove V021→20; remove V020→19; remove V019→18; hostile V021/V020/V019 | current (ladder extended) |
| `CustomerCatalogOfferReadAclBoundaryTests.java:88–97` | frozen manifest count/hash; filter excludes **V019/V020** (2 files) | 378 / `e9c1923e…` | **380** / re-measured; filter excludes **V019/V020/V021** (3 files): 383 total − 3 = 380 | current |
| `CustomerCatalogOfferReadAclBoundaryTests.java:100` | `tuples(source,"frozen")` | 449 | 450 | current |
| `CustomerCatalogOfferReadAclBoundaryTests.java:131–137` | production/resource/main-total | 357 / 23 / 380 / `0052524f…` | 359 / 24 / 383 / re-measured | current |
| `CustomerCatalogOfferReadAclBoundaryTests.java:126` | README/runbook current-region `contains` guard (`currentDocsPreserveHistoricalBoundaries`, `:123–129`) | contains **20**/**449**/**92** + PA36/PA42 markers | **append** PA46 markers (**21**/**450**/**92**, "PA46 Current Provisioning Boundary") to the `contains` list; **keep** old PA36/PA42/PA45A markers (old ∧ new); historical-body SHA unchanged | current |
| `CustomerCatalogOfferReadAclBoundaryTests.java:139–152` | unit/integration/annotation totals + identity hash + CI strings | 1282 / 798 / 2081 / `8b30ac72…` | re-measured | current |
| `EvidenceRoleIvrAssociationAclBoundaryTests.java:100–102` | manifest count/hash; filter excludes **V018/V019/V020** (3 files, `:100`) | 377 / `d97e5e1b…` | **379** / re-measured; filter excludes **V018/V019/V020/V021** (4 files): 383 total − 4 = 379 (re-review B-F5; fix-1's 380 was wrong — that is the *other* manifest's target, which excludes only V019/V020/V021) | current |
| `EvidenceRoleIvrAssociationAclBoundaryTests.java:111–114` | current tuple oracle + recovery + history | 449 / 20 | use `current450Oracle`, 450 / 21; remove the PA46 tuple **before** V020/V019 deltas to recover exact 432 then 410 | current with historical recovery preserved |
| `EvidenceRoleIvrAssociationAclBoundaryTests.java:114` | `tagged(current,"history")` | 20 | 21 | current |
| `EvidenceRoleIvrAssociationAclBoundaryTests.java:133` | runbook/README current-region `contains` guard | contains **20**/**449**/**92** + PA42 markers | **append** PA46 markers (**21**/**450**/**92**) to `contains`; **keep** old markers (old ∧ new); `:131` consumers==4 pin stays (PA46 section adds no backticked `backend/src/main/java/…java` path); `:127` historical-body SHAs unchanged | current |
| `EvidenceRoleIvrAssociationAclBoundaryTests.java:143` | migration name set | 20 | 21 (+V021) | current |
| `EvidenceRoleIvrAssociationAclBoundaryTests.java:63` | FROZEN manifest docs/14 hash line | `0a65833d…`/`bd898f29…` | re-measured docs/14 hashes (other lines byte-identical) | current pin in historical manifest |
| `CustomerEvidenceBoundaryTests.java:191` | PA25 literal guards | `<> 449`/`history) <> 20` | `<> 450`/`history) <> 21` | current |
| `CustomerEvidenceBoundaryTests.java:193` | provisioned tuples | 449 | 450 | current |
| `CustomerEvidenceBoundaryTests.java:198` | history size | 20 | 21 | current |
| `CustomerSubjectDetailBoundaryTests.java:88` | PA25 literal guards | `<> 449`/`history) <> 20` | `<> 450`/`history) <> 21` | current |
| `CustomerBusinessNumberBoundaryTests.java:75` | PA25 literal guards | `<> 449`/`history) <> 20` | `<> 450`/`history) <> 21` | current |
| `CustomerOrderReadBoundaryTests.java:57–66` | V001–V019 manifest (excl V020) | 19 / `943375ab…` | add V021 exclusion; **19 and `943375ab…` unchanged** (21 minus V020/V021 = 19) | historical manifest, filter extension only |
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
| `OperationsSubjectReadBoundaryTests.java:93–106` | migration name set + hostile ladder (re-measured; fix-1 said :95–108) | 20 | 21 (+V021; hostile V021/V020/V019) | current |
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
| `.github/workflows/ci.yml:3130–3131` | `exact_inventory` unit/container totals (re-measured; fix-1 said :3131–3132) | 1282 / 798 | re-measured | current |
| `.github/workflows/ci.yml:3132` | print summary `144/1282 + 52/798 = 196/2080; …POM52` (re-measured; fix-1 said :3133) | — | re-measured (POM54) | current |
| `.github/workflows/ci.yml` | `current_method_totals`/`current_line_scan_total` | [1282,798] / 2081 | re-measured | current |
| `.github/workflows/ci.yml` pa45 method manifests | modified-class method sets | — | update renamed/added methods; add `pa46_unit_additions`/`pa46_container_additions` (mirror `:2738–2790`) | current |

**docs/14 hash pins re-measured as current-state (8 sites):** `EvidenceRoleIvrAssociationAclBoundaryTests.java:63`, `CustomerSubjectClaimBoundaryTests.java:81`, `CustomerSubjectActivationBoundaryTests.java:68`, `OperationsActivationReadBoundaryTests.java:73`, `OperationsLifecycleBoundaryTests.java:62`, `OperationsIvrSessionReadBoundaryTests.java:26`, `OperationsIvrSessionReadsIT.java:52`, `OperationsActivationReadsIT.java:31`. In each FROZEN manifest only the docs/14 line's two hashes change; every other line (OpenAPI, docs/15, V001–V017 migrations) stays byte-identical; entry counts stay 20. docs/17 hash (`9f5590b0…`) and the README/runbook **historical-body** hashes stay unchanged.

### 10.4 Docs (modified — implementation path inventory)
- `docs/14-production-data-model-and-flyway-schema-spec.md` — in-band amendment per §11 (2A). **In scope, not deferred.**
- **README/runbook single classification (re-review B-F7 resolved): APPEND a new PA46 current-boundary section; PRESERVE every existing byte.** The fix-1 wording "mark PA42 numeric counts superseded" read as a *replacement* and contradicted "preserve PA42 wording"; the adopted reading is **append-only**:
  - `backend/README.md` — insert a new section titled exactly `## PA46 Current Provisioning Boundary — 2026-11-30` in the current region, after the PA45A section and **before** the `<!-- PA36 HISTORICAL BODY -->` marker (`:281`). It states: exactly **21** successful migrations through V021, **450** effective ACL tuples, customer **92** unchanged (seven schema USAGE + 85 column SELECT; the new tuple is `operations_iam_role|routine|audit.append_access_event(…)|EXECUTE`, not a customer grant), and **+1** `operations_iam_role` routine EXECUTE versus PA42; it declares the PA42/PA45A numeric counts superseded **by this new section** (the PA42 sentence at `:73–74` and the PA45A sentence at `:203–204` stay **byte-identical** — their `**20**`/`**449**`/`**92**` literals are preserved as historical-in-place evidence, exactly as PA45A preserved PA42's graph wording). The `<!-- PA36 HISTORICAL BODY -->` historical body (`:281` onward) stays byte-identical.
  - `docs/operations/pa25-production-database-identity-provisioning-runbook.md` — same append: new `## PA46 Current Provisioning Boundary — 2026-11-30` section after PA45A and before the marker (`:138`); PA42 (`:65–66`) and PA45A (`:101–102`) text and the historical body stay byte-identical.
  - **Exact new marker strings** (both files): `PA46 Current Provisioning Boundary — 2026-11-30`, `**21**`, `**450**`, `**92**`, and the `+1` `operations_iam_role` routine EXECUTE statement.
  - **Guard expectations:** the two current-region `contains` guards (`CustomerCatalogOfferReadAclBoundaryTests:126`, `EvidenceRoleIvrAssociationAclBoundaryTests:133`) are extended to require **old ∧ new** markers (PA36/PA42/PA45A/PA46 coexist); they are `contains` checks on the pre-marker region, so appending keeps them green. The `EvidenceRoleIvrAssociationAclBoundaryTests:131` **consumers==4** pin counts backticked `backend/src/main/java/…java` paths in the current region — the PA46 section **must not add any such backticked full path** (refer to the appender by simple class name only) so the count stays 4. The `:127` historical-body SHA pins (README `fb6ab282…`, runbook `8b2daec1…`, docs/17 `8f96a69c…`) and the docs/17 LF pin `9f5590b0…` stay unchanged.
- Implementation-time gate artifacts (implementation/review/fix artifacts under `docs/gateflow/`) are produced by their own gates, not by this plan-fix gate.

### 10.5 Reconciled discovery sweeps (replace the fix-0 catch-all)
The fix-0 single regex could not surface the table-count pin, 11 of 14 migration-count pins, the aggregate manifest hashes, or the PA25 literal guards. The implementation must run **all** of the following read-only sweeps and reconcile the union to the §10.3 table with **zero** unexplained matches before editing:
```bash
cd backend
rg -n "applied\(\)\)\.hasSize\(20\)|info\(\)\.all\(\)\)\.hasSize\(20\)" src/test
rg -n 'new ([[:alnum:]_]+\.)*OperationsBoundaryFilter[[:space:]]*\(' src
rg -n 'new ([[:alnum:]_]+\.)*DefaultOperationsAuditReadService[[:space:]]*\(' src
rg -n 'OperationsAuditReadService|\.list[[:space:]]*\(' src/main src/test
rg -n 'flyway_schema_history|isEqualTo\("20"\)|rangeClosed\(1,[[:space:]]*20\)' src/test
rg -n 'migrationsExecuted|target\("0(1[0-9]|20)"\)' src/test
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
Rule: every match is classified current-state (update to re-measured truth), historical (keep historical target/oracle/bytes), or mixed (separate phases per §5.3.3); the full `verify` run is the final authority. Fix-3 re-measures **96 unique implementation paths**, not the fix-2 historical 95. In particular the history/range sweep includes `CustomerOrdersReadIT:93–95` as well as `OperationsCatalogDraftLifecycleIT:13`; counting only the 15 absolute `"20"` assertions is insufficient. Every frozen V020 execute/injected-failure site in `CustomerOrderReadPrivilegesIT` is historical (19 or 20), never latest. No binding proof may be silently undiscovered: the two new ITs are in the closed Failsafe allowlist (§10.2) and their reports/method sets are asserted (§12.7).

**Fix-3 baseline census (read-only, not implemented totals):** 17 filter constructions (2 main + 15 test/helper), 3 direct service constructions, 40 audit-list calls (35 service-unit + 2 configuration + 2 integration + 1 controller); 54 `migrationsExecuted` sites in 17 files; 15 absolute history `isEqualTo("20")` sites in 14 files; 15 `applied()).hasSize(20)` sites in 14 files; one `info().all()).hasSize(20)` site (`PostgresContainerIT:1396`, target-013 applied size remains 13); **3** `rangeClosed(1,20)` sites: `CustomerOrdersReadIT:94`, `OperationsCatalogDraftLifecycleIT:13`, `DatabaseRuntimeAclRbacHardeningIT:608` (all current enumeration guards →21). §10.3's hardening `:606` row names the containing method; its range expression is `:608`. Historical oracles remain 410/18, 432/19 and 449/20; latest is 450/21. The 7 original customer-order upgrade callers split **4 latest + 3 target-020**, not seven latest. Its six completed-history mutations split **1 ACL + 5 HISTORY**, each with two clean-replay controls. Final method/result-site totals are re-measured after implementation because new helper/test result assertions are additive.

---

### 10.6 Resolved implementation path boundary (PA46-S1 only)
The **96 exact unique paths** below expand every basename in §10.1–§10.4: **90 existing + 6 new** (five Java and one SQL). They are the maximum implementation write boundary, not an instruction to edit historical-only rows. Per-site current/historical dispositions in §5.3.2/§5.3.3/§10.3 control each permitted edit. This is **not** this plan-fix gate's write set (which is exactly the plan + fix-3 report). The two qualifier-prefix configuration tests are read-only validation inputs (§7.3), not guard-edit exemptions.

- `.github/workflows/ci.yml`
- `backend/README.md`
- `backend/ops/postgresql/pa25-runtime-identities.sql`
- `backend/pom.xml`
- `backend/src/main/java/com/onecall/core/operations_audit/internal/operationsread/JooqOperationsAuditAccessEventAppender.java`
- `backend/src/main/java/com/onecall/core/operations_iam/internal/auditread/DefaultOperationsAuditReadService.java`
- `backend/src/main/java/com/onecall/core/operations_iam/internal/auditread/OperationsAuditReadConfiguration.java`
- `backend/src/main/java/com/onecall/core/operations_iam/internal/subjectread/OperationsSubjectReadPersistenceConfiguration.java`
- `backend/src/main/java/com/onecall/core/operations_iam/internal/web/OperationsAuditReadController.java`
- `backend/src/main/java/com/onecall/core/operations_iam/internal/web/OperationsBoundaryFilter.java`
- `backend/src/main/java/com/onecall/core/operations_iam/internal/web/OperationsWebConfiguration.java`
- `backend/src/main/java/com/onecall/core/operations_iam/subjectread/OperationsAuditAccessEventPort.java`
- `backend/src/main/java/com/onecall/core/operations_iam/subjectread/OperationsAuditReadService.java`
- `backend/src/main/resources/db/migration/V021__audit_access_event.sql`
- `backend/src/test/java/com/onecall/archtests/OperationsActivationReadWebTests.java`
- `backend/src/test/java/com/onecall/archtests/OperationsAuditReadConfigurationTests.java`
- `backend/src/test/java/com/onecall/archtests/OperationsAuditReadWebTests.java`
- `backend/src/test/java/com/onecall/archtests/OperationsCatalogDraftWebTests.java`
- `backend/src/test/java/com/onecall/archtests/OperationsCatalogVersionWebTests.java`
- `backend/src/test/java/com/onecall/archtests/OperationsOrderReadWebTests.java`
- `backend/src/test/java/com/onecall/archtests/OperationsSubjectsWebTests.java`
- `backend/src/test/java/com/onecall/archtests/OperationsTrialPolicyReadWebTests.java`
- `backend/src/test/java/com/onecall/archtests/architecture/CustomerBusinessNumberBoundaryTests.java`
- `backend/src/test/java/com/onecall/archtests/architecture/CustomerCatalogOfferReadAclBoundaryTests.java`
- `backend/src/test/java/com/onecall/archtests/architecture/CustomerEvidenceBoundaryTests.java`
- `backend/src/test/java/com/onecall/archtests/architecture/CustomerOrderCreationBoundaryTests.java`
- `backend/src/test/java/com/onecall/archtests/architecture/CustomerOrderReadBoundaryTests.java`
- `backend/src/test/java/com/onecall/archtests/architecture/CustomerSubjectActivationBoundaryTests.java`
- `backend/src/test/java/com/onecall/archtests/architecture/CustomerSubjectClaimBoundaryTests.java`
- `backend/src/test/java/com/onecall/archtests/architecture/CustomerSubjectDetailBoundaryTests.java`
- `backend/src/test/java/com/onecall/archtests/architecture/EvidenceRoleIvrAssociationAclBoundaryTests.java`
- `backend/src/test/java/com/onecall/archtests/architecture/OperationsActivationReadBoundaryTests.java`
- `backend/src/test/java/com/onecall/archtests/architecture/OperationsAuditReadBoundaryTests.java`
- `backend/src/test/java/com/onecall/archtests/architecture/OperationsCatalogDraftBoundaryTests.java`
- `backend/src/test/java/com/onecall/archtests/architecture/OperationsCatalogVersionBoundaryTests.java`
- `backend/src/test/java/com/onecall/archtests/architecture/OperationsIvrSessionReadBoundaryTests.java`
- `backend/src/test/java/com/onecall/archtests/architecture/OperationsLifecycleBoundaryTests.java`
- `backend/src/test/java/com/onecall/archtests/architecture/OperationsOrderReadBoundaryTests.java`
- `backend/src/test/java/com/onecall/archtests/architecture/OperationsSubjectReadBoundaryTests.java`
- `backend/src/test/java/com/onecall/archtests/architecture/OperationsTrialPolicyReadBoundaryTests.java`
- `backend/src/test/java/com/onecall/archtests/container/ActivationCommandRoleLeastPrivilegeIT.java`
- `backend/src/test/java/com/onecall/archtests/container/CustomerBusinessNumberReadPrivilegeIT.java`
- `backend/src/test/java/com/onecall/archtests/container/CustomerBusinessNumbersFixture.java`
- `backend/src/test/java/com/onecall/archtests/container/CustomerBusinessNumbersIT.java`
- `backend/src/test/java/com/onecall/archtests/container/CustomerCatalogOfferReadPrivilegesIT.java`
- `backend/src/test/java/com/onecall/archtests/container/CustomerCatalogOffersFixture.java`
- `backend/src/test/java/com/onecall/archtests/container/CustomerCatalogOffersIT.java`
- `backend/src/test/java/com/onecall/archtests/container/CustomerEvidenceIT.java`
- `backend/src/test/java/com/onecall/archtests/container/CustomerEvidenceReadPrivilegeIT.java`
- `backend/src/test/java/com/onecall/archtests/container/CustomerMeFixture.java`
- `backend/src/test/java/com/onecall/archtests/container/CustomerOrderReadPrivilegesIT.java`
- `backend/src/test/java/com/onecall/archtests/container/CustomerOrderRoleLeastPrivilegeIT.java`
- `backend/src/test/java/com/onecall/archtests/container/CustomerOrdersReadIT.java`
- `backend/src/test/java/com/onecall/archtests/container/CustomerSubjectClaimsIT.java`
- `backend/src/test/java/com/onecall/archtests/container/CustomerSubjectDetailReadPrivilegeIT.java`
- `backend/src/test/java/com/onecall/archtests/container/CustomerSubjectsIT.java`
- `backend/src/test/java/com/onecall/archtests/container/DatabaseRuntimeAclRbacHardeningIT.java`
- `backend/src/test/java/com/onecall/archtests/container/EvidenceMediaReadIT.java`
- `backend/src/test/java/com/onecall/archtests/container/EvidenceMediaReadRoleLeastPrivilegeIT.java`
- `backend/src/test/java/com/onecall/archtests/container/EvidenceRoleIvrAssociationAclIT.java`
- `backend/src/test/java/com/onecall/archtests/container/OperationsActivationReadRoleLeastPrivilegeIT.java`
- `backend/src/test/java/com/onecall/archtests/container/OperationsActivationReadsIT.java`
- `backend/src/test/java/com/onecall/archtests/container/OperationsAuditAccessEventRoleLeastPrivilegeIT.java`
- `backend/src/test/java/com/onecall/archtests/container/OperationsAuditAccessEventsIT.java`
- `backend/src/test/java/com/onecall/archtests/container/OperationsAuditFactsReadIT.java`
- `backend/src/test/java/com/onecall/archtests/container/OperationsAuditReadFixture.java`
- `backend/src/test/java/com/onecall/archtests/container/OperationsAuditReadRoleLeastPrivilegeIT.java`
- `backend/src/test/java/com/onecall/archtests/container/OperationsCatalogDraftLifecycleIT.java`
- `backend/src/test/java/com/onecall/archtests/container/OperationsCatalogDraftRoleLeastPrivilegeIT.java`
- `backend/src/test/java/com/onecall/archtests/container/OperationsCatalogProductReadRoleLeastPrivilegeIT.java`
- `backend/src/test/java/com/onecall/archtests/container/OperationsCatalogVersionRoleLeastPrivilegeIT.java`
- `backend/src/test/java/com/onecall/archtests/container/OperationsIvrSessionReadsIT.java`
- `backend/src/test/java/com/onecall/archtests/container/OperationsLifecycleRoleLeastPrivilegeIT.java`
- `backend/src/test/java/com/onecall/archtests/container/OperationsOrderReadRoleLeastPrivilegeIT.java`
- `backend/src/test/java/com/onecall/archtests/container/OperationsSubjectReadRoleLeastPrivilegeIT.java`
- `backend/src/test/java/com/onecall/archtests/container/OperationsSubjectReadsIT.java`
- `backend/src/test/java/com/onecall/archtests/container/OperationsTrialPolicyReadRoleLeastPrivilegeIT.java`
- `backend/src/test/java/com/onecall/archtests/container/PostgresContainerIT.java`
- `backend/src/test/java/com/onecall/archtests/container/ProductionDatabaseIdentityProvisioningIT.java`
- `backend/src/test/java/com/onecall/archtests/container/PublicShareAdmissionIT.java`
- `backend/src/test/java/com/onecall/archtests/container/SharingAdmissionRoleLeastPrivilegeIT.java`
- `backend/src/test/java/com/onecall/archtests/container/SharingQueryFixture.java`
- `backend/src/test/java/com/onecall/archtests/container/SharingQueryServiceIT.java`
- `backend/src/test/java/com/onecall/archtests/container/SharingRoleLeastPrivilegeIT.java`
- `backend/src/test/java/com/onecall/archtests/container/SubjectClaimRoleLeastPrivilegeIT.java`
- `backend/src/test/java/com/onecall/archtests/operations/OperationsActivationReadTestProviders.java`
- `backend/src/test/java/com/onecall/archtests/operations/OperationsAuditReadTestProviders.java`
- `backend/src/test/java/com/onecall/archtests/operations/OperationsCatalogProductReadTestProviders.java`
- `backend/src/test/java/com/onecall/archtests/operations/OperationsIvrSessionReadTestProviders.java`
- `backend/src/test/java/com/onecall/archtests/operations/OperationsOrderReadTestProviders.java`
- `backend/src/test/java/com/onecall/archtests/operations/OperationsSubjectReadTestProviders.java`
- `backend/src/test/java/com/onecall/archtests/operations/OperationsTrialPolicyReadTestProviders.java`
- `backend/src/test/java/com/onecall/core/operations_audit/internal/operationsread/JooqOperationsAuditAccessEventAppenderTests.java`
- `backend/src/test/java/com/onecall/core/operations_iam/internal/auditread/OperationsAuditReadServiceTests.java`
- `docs/14-production-data-model-and-flyway-schema-spec.md`
- `docs/operations/pa25-production-database-identity-provisioning-runbook.md`

---

## 11. docs/14 in-band amendment (2A; exact; Reviewer A finding 4, Reviewer B finding 4)

### 11.1 Principle — preserve frozen blocks, add a labeled post-baseline increment
The frozen structural blocks (`<!-- catalog:start/end -->`, `<!-- baseline-matrix:start/end -->`, function-wave, FK catalog, key sets, wave/slice membership) are validated by the **immutable** accepted-plan structural-script-v2 (docs/14 §13.3, extracted from the hash-pinned `docs/gateflow/a0-production-data-model-schema-spec-plan.md`, docs/14 §13.4) which expects `catalog=44 matrix=44 … lifecycle=28/16`. The separate read-only PowerShell checker expects `Dictionaries=44, Columns=523` against the accepted-plan catalog. Therefore the frozen 44-table blocks **stay byte-identical** (preserving unrelated historical decisions, per 2A). PA46 adds a clearly-labeled **post-baseline incremental** section — exactly how V010 is treated as "a tenth Flyway history/current-inventory entry … outside the nine frozen structural waves" (`docs/14:156,4194`). The document then truthfully states the current implemented schema is 45 tables.

### 11.2 Exact edits (sections, text, counts)
1. **New dictionary section** `## 4A. Post-baseline incremental schema additions (PA46)` appended at the **end of docs/14, after the existing §16 completion-report body** (current EOF `docs/14:4995`), with heading `### 4A.1 audit.audit_access_event`. This intentionally non-linear, labeled appendix is **outside** the docs/14 §13.8 `sed` range `^### 4.39 ` through `^## 5\.` (`docs/14:2138–2502`); it must not be inserted between §4.46 and §5. Consequently the three frozen S3 control checks at `docs/14:4806–4808` stay **8/8/8**, not 9/9/9. It also does **not** match the frozen dictionary regex `^### 4\.[0-9]+ [a-z_]+\.[a-z_]+$`, so docs/14 §13.1's `-eq 44` and PowerShell `Dictionaries=44/Columns=523` stay valid; the incremental dictionary is counted by new docs/14 §13.12. Content:
   - Purpose: append-only audit-read access-event ledger (the `docs/17:259,668–669` `access_event` persistence class). Owner: `operations-audit`. Wave V021 (post-baseline increment, outside the nine frozen waves). Lifecycle: append-only/frozen. Deletion: no update/delete/truncate; retention is Q13 (Operations/Backend).
   - The 9-column dictionary table (id, trace_id, occurred_at, action_code, actor_type, actor_id, object_type, reason_code, request_fingerprint) exactly as §3.2, with named checks `pk_audit_access_event`, `uq_audit_access_event_trace`, `ck_audit_access_event_action`, `ck_audit_access_event_actor_type`, `ck_audit_access_event_object_type`, `ck_audit_access_event_reason`, `ck_audit_access_event_fingerprint`, `ck_audit_access_event_lifecycle`.
   - **Exact total lifecycle CHECK (B3-F1):** copy the full expanded `CONSTRAINT ck_audit_access_event_lifecycle CHECK ((...three unchanged allowed-shape branches from §3.2...) IS TRUE)` into §4A.1, not an unwrapped OR or an ellipsis in the implemented dictionary. Keep `reason_code` nullable for success only; document all six admitted lifecycle classes from §3.2.1 and rejection of both SERVICE/null-actor and EMPLOYEE/non-null-actor denial+NULL forms (`23514`, constraint `ck_audit_access_event_lifecycle`). Mirror the unchanged function guard's `P0001 AUDIT_ACCESS_ARGUMENT_INVALID` for denial+NULL in §10.6A. The dictionary predicate and V021 DDL must be semantically identical, including the outer `IS TRUE`; docs/14 itself is not edited at this plan-fix gate.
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
   - **docs/14 §13.10 closure matrix** (`docs/14:4864,4868`): update "Tables / columns" row to "Frozen baseline 44 tables / 523 accepted columns (S1 13/121, S2 23/308, S3 8/94); **PA46 current increment +1 table / +9 columns → 45 tables / 532 columns** (§4A.1; docs/14 §13.12)." Update "Lifecycle" row to "Frozen 28 mutable-head / 16 append-only; **PA46 current 28 / 17** (+1 append-only, §4A.1)." Add a "PA46 increment" row referencing §4A/§10.6A/docs/14 §13.12.
10. **New deterministic check** `### 13.12 PA46 incremental closure` asserting: `### 4A.1 audit.audit_access_event` heading exists exactly once; its column rows = 9; current total tables = 45 (44 frozen + 1); current append-only = 17 (16 + 1); current columns = 532 (523 + 9); the incremental table is append-only with two triggers and one write function; its documented lifecycle predicate matches the full §3.2/V021 three-branch expression with outer `IS TRUE`, nullable success and non-null classified denials; the frozen catalog/matrix blocks are unchanged (structural script docs/14 §13.3 still exits 0 with `catalog=44 … lifecycle=28/16`).
11. **New deterministic check** `### 13.13 PA46 frozen-coverage isolation` immediately after docs/14 §13.12 and before docs/14 §14. Assert the §4A heading occurs after the existing §16 heading and outside the S3 dictionary scan; rerun the exact three docs/14 §13.8 control expressions and require 8/8/8. Assert the frozen catalog/matrix/function-wave/FK/key-set/wave/slice blocks have the same LF bytes as the pre-amendment file. This is a regression check for the authorized 2A amendment, not a new product behavior. docs/14 currently has **no docs/14 §13.12 or docs/14 §13.13**; both are new, not existing checks.

### 11.3 docs/14 count/hash/test synchronization
- Frozen checks that stay green unchanged: docs/14 §13.1 dictionary heading count `-eq 44` (new heading non-matching), docs/14 §13.2/13.2.1/13.2.2 coverage (scoped to §4.3–§4.46), docs/14 §13.3 structural script (`catalog=44 … lifecycle=28/16`), docs/14 §13.4 a0 plan/fix-6 hashes, PowerShell `Dictionaries=44/Columns=523`.
- Frozen docs/14 §13.5/docs/14 §13.6/docs/14 §13.8 control coverage remains 13/23/8 respectively; in particular docs/14 §13.8 stays 8/8/8 because the new dictionary is outside its scanned range. New docs/14 §13.12 proves current increment 45/532/17; new docs/14 §13.13 proves frozen coverage isolation. All executable checks in docs/14 §13.1–docs/14 §13.13, including docs/14 §13.2.1/docs/14 §13.2.2, run at implementation; docs/14 §13.7/docs/14 §13.9 behavior matrices and docs/14 §13.10/docs/14 §13.11 non-executable closure/limitations are explicitly inspected, not represented as executable tests.
- The 8 docs/14 hash pins (§10.3) re-measure to the amended file's raw + LF SHA256 (computed at implementation time). The docs/14 trailing-whitespace/LF cleanliness checks (docs/14 §13.1/docs/14 §13.4) must still pass for the amended file.
- No other docs/14 section, frozen block, or historical decision is changed.

---

## 12. Tests and assertions (PLANNED)

### 12.1 Test strategy
PostgreSQL 16 Testcontainers for all binding database proofs; Mockito unit tests for orchestration/canonicalization. Every binding success signal has at least one runtime assertion that fails if the behavior is absent (non-vacuity, §12.8). Event assertions are **trace-scoped or fresh-database isolated**; no order-dependent global counts (Reviewer A finding 3).

### 12.2 Unit tests (Surefire)
- `JooqOperationsAuditAccessEventAppenderTests`: exact canonical fingerprint bytes/digest for success and each denial class; null-sentinel handling; microsecond truncation; role-witness assertion failures → `SERVICE_UNAVAILABLE`; argument-invalid/conflict SQLState mapping; template-config assertion (REQUIRES_NEW/READ_COMMITTED/readOnly=false/timeout 5); PII-free operator log marker on failure (§7.6).
- `OperationsAuditReadServiceTests` additions: success appends one `AUDIT_READ` (EMPLOYEE/id/null reason) including empty page; each denial code appends the mapped `AUDIT_READ_DENIED` actor/reason; `SERVICE_UNAVAILABLE`/`INTERNAL` append nothing; denial-event failure → 503 (original code suppressed); success-event failure → 503 (no page); append occurs after read txn (ordering witness); pre-append budget exhaustion → 503 no event; authority precedence unchanged; A2 projection unchanged; **unmapped-code fail-closed** (§6.1.1): `RATE_LIMITED`/`NOT_FOUND` → no append, original code rethrown; unmapped reason at adapter → `AUDIT_ACCESS_ARGUMENT_INVALID` → 503. Existing 15 methods preserved; their independent calls use distinct per-call deterministic traces (§10.3), not one shared identity across page calls.

### 12.3 PostgreSQL 16 container tests — `OperationsAuditAccessEventRoleLeastPrivilegeIT` (fresh-DB-per-test)
- Append-only & privilege split (precise, §3.2): runtime roles (`operations_iam_role`, `audit_reader_role`, `pa36_operations` without SET) direct `INSERT`/`UPDATE`/`DELETE`/`TRUNCATE`/`SELECT` → **42501** (privilege, before trigger); owner `audit_owner` `UPDATE`/`DELETE` → **P0001** (row trigger), `TRUNCATE` → **P0001** (statement trigger). Assert row count unchanged after each denial. Never assert both codes for the same actor/operation.
- Exact action/actor/object/lifecycle constraints: function rejects arbitrary action codes, wrong actor types, `AUDIT_READ` with null actor **or non-null reason** (success reason is null), `AUDIT_READ_DENIED` with **null reason for both SERVICE/null-actor and EMPLOYEE/non-null-actor**, `SERVICE` with non-null actor, `UNAUTHENTICATED` with `EMPLOYEE`, `FORBIDDEN`/input codes with `SERVICE`, **`SERVICE`+`FORBIDDEN` (intended narrowness, §3.2.1)**, bad fingerprint, null trace/occurred_at (P0001 `AUDIT_ACCESS_ARGUMENT_INVALID`); direct owner INSERT violating each CHECK fails. Keep these domain/action/actor negatives in addition to, not instead of, the dedicated null-reason cases below.
- **Direct-owner NULL-reason negatives (B3-F1; two independently reported PG16 cases in this already planned IT):** each starts a fresh database migrated through V021 and provisioned by the current fixture. Use the owner-capable fixture connection, disable autocommit, `SET LOCAL ROLE audit_owner`, and assert `current_user='audit_owner'`; do not invoke the append function, disable triggers/constraints, or grant a runtime role table privileges. Seed and verify valid direct-INSERT controls first: success/EMPLOYEE/non-null actor/NULL reason, SERVICE/null actor/UNAUTHENTICATED denial, and each of the four EMPLOYEE/non-null actor/authenticated-reason denials. Use fresh distinct PK/trace UUIDs for every row, non-null valid occurred_at, literal object `AUDIT` and valid lowercase 64-hex fingerprint, so no other constraint can mask the lifecycle failure. Capture total row count plus the full ordered seeded-row contents, and then exercise the following exact failing INSERT (bind `actor_type`/`actor_id` from the two-row matrix):

  ```sql
  INSERT INTO audit.audit_access_event
      (id, trace_id, occurred_at, action_code, actor_type, actor_id,
       object_type, reason_code, request_fingerprint)
  VALUES
      (pg_catalog.gen_random_uuid(), pg_catalog.gen_random_uuid(),
       TIMESTAMPTZ '2026-11-30 00:00:00.123456+00', 'AUDIT_READ_DENIED', ?, ?,
       'AUDIT', NULL, repeat('a', 64));
  ```

  | Fresh-DB case | actor_type binding | actor_id binding | Exact expected failure |
  | --- | --- | --- | --- |
  | SERVICE denial with NULL reason | `SERVICE` | SQL NULL (`uuid`) | SQLSTATE `23514`; server constraint `ck_audit_access_event_lifecycle` |
  | EMPLOYEE denial with NULL reason | `EMPLOYEE` | fresh non-null UUID | SQLSTATE `23514`; server constraint `ck_audit_access_event_lifecycle` |

  Before each failing statement create a JDBC savepoint. Catch the PostgreSQL exception and assert both `getSQLState()=="23514"` and `getServerErrorMessage().getConstraint()=="ck_audit_access_event_lifecycle"` (unwrap the driver exception if needed); a generic exception/message-only or function `P0001` is not a passing owner-INSERT negative. Roll back **to that savepoint**, release it, then query in the recovered transaction and require zero total-row delta and identical full seeded-row contents. Reassert `current_user='audit_owner'`; transaction-aborted state must not masquerade as a no-write check. Retain an equivalent function call for each denial+NULL tuple under `operations_iam_role`: assert exact `P0001`/`AUDIT_ACCESS_ARGUMENT_INVALID`, savepoint rollback and no row/content delta. Restore owner role before owner controls. Finish each fresh-DB case by re-proving owner UPDATE/DELETE/TRUNCATE rejection on the valid seeded rows with `P0001 AUDIT_APPEND_ONLY`, a separate savepoint/recovery and unchanged count/content after each; require both triggers still enabled. Roll back the outer transaction in finally, restore session role/autocommit and close the per-test fixture. Invalid denials must never be persisted as immutable rows, while valid success/denial rows remain immutable.
- **Lifecycle parity matrix:** exercise all six admitted classes via both direct owner INSERT and the function (distinct PK/trace values), then pair the rejected classes above, null/arbitrary action/actor/reason and crossed actor/reason/id combinations. Match admitted/rejected sets, not error-code equality: table rejection uses the relevant NOT NULL/CHECK and function rejection uses `P0001 AUDIT_ACCESS_ARGUMENT_INVALID`. The two denial+NULL direct cases must specifically hit the named lifecycle CHECK. Inspect catalog `pg_get_constraintdef` for the total `IS TRUE` lifecycle form and keep all domain constraints and append-only trigger checks. Do not confuse function protection with proof that a direct owner INSERT is rejected.
- Idempotent replay: in a fresh DB, pin one trace and `Instant.parse("2026-11-30T00:00:00.123456Z")`; append twice with identical args → one row, same returned id. **Separate explicit fresh-DB conflict case:** append that fixed event, then reuse its trace with a different valid content tuple or timestamp → `AUDIT_ACCESS_EVENT_CONFLICT`, still one row, original content intact (no partial effect). Change action/actor/reason together when needed to keep the tuple valid, so this tests fingerprint conflict rather than argument rejection. The defensive `NOT FOUND` branch (§3.2.2) is **not** claimed reachable by any concurrency test.
- Least privilege / exact ACL: `current450Oracle()` equality; the single new tuple present; `audit_reader_role` SELECT-only on `audit.audit_fact` preserved and denied on the new table; `operations_iam_role` EXECUTE-only (no table DML); login direct EXECUTE denied (42501); no PUBLIC grant; no default ACL; table owner `audit_owner`; triggers enabled.
- Non-recursion: after appending events, `audit.audit_fact` count unchanged; `pg_proc.prosrc` of `append_access_event` contains no `append_fact`/`audit_fact` insert; reader scope performs zero writes.
- Role restoration: after success and after injected failure, `current_user=session_user=pa36_operations`, pool baseline restored.
- PA25 `check` mode passes on the migrated+provisioned DB (450/21/routine manifest).

### 12.4 PostgreSQL 16 container tests — `OperationsAuditAccessEventsIT`
- Success integration: ADMIN and OPS reads (including empty page and multi-page traversal) each create exactly one `AUDIT_READ` event with the correct actor/id and null reason (per-trace); `audit.audit_fact` byte-unchanged; response body/cursor/hasMore identical to PA45; event `trace_id` equals the response trace UUID; whole-DB changed-table set == {audit.audit_access_event}.
- Denial integration: missing row → one `AUDIT_READ_DENIED` (SERVICE/null, `UNAUTHENTICATED`) + 401; DISABLED → one denial (EMPLOYEE/id, `FORBIDDEN`) + 403; bad query/limit → `VALIDATION_FAILED` + 422; bad cursor → `CURSOR_INVALID`/`CURSOR_FILTER_MISMATCH` + 400. Exact wire status/code/title/traceId preserved.
- **Filter-level 1A integration:** missing/invalid/expired/foreign-audience bearer on exact `GET /api/v1/operations/audit` → exactly one `AUDIT_READ_DENIED` (SERVICE/null, `UNAUTHENTICATED`) + 401, event trace == problem trace; wrong-path/method → 404, **zero** events, zero business SQL; authenticator `SERVICE_UNAVAILABLE` → 503, zero events; **flag-off** (port absent) credential probe → 503 fail closed, zero events (§6.1.2).
- Unexpected-write delta method `unexpectedWritesAreDetectedAcrossAllTables` (its success segment is the exact mutation red/green target, §8.3): infrastructure failure (injected read SQL failure) → 503 and whole-DB inventory unchanged (zero events); malformed-row 500 → zero events; each success/denial changed-table set == {audit.audit_access_event}.
- Transaction failure injection: inject event-insert failure (jOOQ ExecuteListener on `append_access_event`) → success path 503 no page no event; denial path 503 (original denial code suppressed) no event; read transaction zero-write; pool/role restored.
- Concurrency/capacity (§7.5): 4 concurrent audit reads → all 200, one event each, no pool-timeout 503; injected append pool-borrow timeout → 503 no event no page.
- **Bounded 1A amplification case** `invalidTokenProbesConcurrentWithAdminAndOpsReadsHaveExactEventsAndBoundedAvailability`: fresh DB and warmed enabled app, launch **N=8** invalid-token audit-route probes plus one valid ADMIN and one valid OPS request via a start barrier (10 concurrent requests; pool remains 4). In the healthy/local DB case require all 8 probes 401 and both valid reads 200, exactly **10** events (8 SERVICE/null UNAUTHENTICATED denials + 2 EMPLOYEE successes), one per distinct response trace, no other changed table; each response completes within **10 seconds** of barrier release (test ceiling, not a production SLA). Repeat a separate **forced-saturation** phase while holding all four pool connections beyond the 3000ms acquisition timeout: 8 probes and 2 valid reads may all fail closed 503 (accepted availability floor **0/2** valid successes in this phase), each within 10 seconds; require **zero events**, no page, and no unrecorded 401. Release holders in finally and require clean pool plus a subsequent ADMIN read 200/one event. This records both healthy exact-count behavior and the deliberate starvation ceiling; no limiter/queue/new denial code is added. R-PA46-14 owns sustained attacks, fairness and growth outside this bounded evidence.
- A2 regression: non-projectable snapshots project to JSON null with no raw leak and exactly one success event per read; `request_id` canary never appears in output or in the access-event table.
- V001–V020 byte-identity: the existing frozen-manifest guards (re-measured) prove all 20 files unchanged; `currentMigrationProof` includes V021 and rejects unexpected/missing/duplicate names.

### 12.5 Revised PA45 zero-write assertions (explicit; preserve catalog-wide proof)
The PA45 container methods that asserted whole-DB `inventory()` unchanged across success/denial are revised to the refined delta invariant (§8), **not** narrowed to two tables:
- `authorityValidationAndDependencyFailuresAreSanitizedAndWriteNothing` (`OperationsAuditFactsReadIT.java:203–218`): the five `VALIDATION_FAILED` requests now produce exactly five `AUDIT_READ_DENIED` events (EMPLOYEE/id), asserted **per-trace** and by within-method count delta; changed-table set == {audit.audit_access_event}; `audit.audit_fact` unchanged; the injected read-failure 503 segment still writes nothing (whole-DB inventory unchanged). Method renamed to reflect "writes only frozen denial events" (CI manifest updated).
- `requestIdCanaryNeverAppearsAndRawSnapshotsAreNeverReturned` (`:294–309`): success read produces exactly one `AUDIT_READ` event (per-trace); changed-table set == {audit.audit_access_event}; `audit.audit_fact` (and its canary) unchanged; canary absent from output and from the access-event table.
- `productionShapedNonProjectableSnapshotsProjectNullWithNoLeakOrWrite` (`:311–358`): two success pages → exactly two `AUDIT_READ` events (per-trace); changed-table set == {audit.audit_access_event}; scalar 500 → zero events (whole-DB unchanged); A2 nulls preserved.
- `success()` helper (`:22–29`) and any other PA45 success/denial method asserting whole-DB inventory unchanged are revised identically (delta == {audit.audit_access_event}). The reader-scope zero-write proof (`OperationsAuditReadRoleLeastPrivilegeIT.readOnlyTransactionDeniesWritesAndRowLocks…`, `:56–73`) is preserved unchanged.
- Direct page calls in `explainsActualPreparedQuery…` (`OperationsAuditFactsReadIT.java:252,254`) use **two distinct** deterministic UUIDs, `pageOneTrace` and `pageTwoTrace`; assert exactly one event for each and two total new events, with a before-map captured before `:252` and after-map after `:254`. The SQL EXPLAIN/read-only inspection that follows takes a **separate** before/after pair and remains zero-write; events in that later baseline do not prove the page-call delta. Replay/conflict stays in the separate fresh-DB tests (§12.3).
- **No absolute global event counts** anywhere: the static fixture cannot TRUNCATE the append-only table, so all event assertions use per-trace queries and/or within-method before/after count deltas (order-independent). The new dedicated event ITs use fresh-DB-per-test where absolute counts are needed.

### 12.6 Production-source boundary guards
- `OperationsAuditReadBoundaryTests` PRODUCTION allowlist +2 files; per-file forbidden-string assertions extended to the new files (no `append_fact`, `INSERT `, `UPDATE `, `DELETE `, `FOR UPDATE`, `SELECT *`, `request_id`, `outbox_event`, `new Hikari`; operations_iam files no `FROM audit.`/`com.onecall.core.operations_audit`); `budget(deadline)` split 8→9; resource count 23→24; module edge count stays 15; `list` method-name freeze stays `list`; filter `|| "/api/v1/operations/audit".equals(path)` split stays 2; ERROR branch byte-frozen.
- New appender-specific assertions: contains `SELECT audit.append_access_event`, role witness/restoration, `@Qualifier("operationsSubjectReadAuditAccessEventTransactionTemplate")` (the renamed bean, §7.3); doesNotContain `append_fact`/`INSERT `. The two qualifier-prefix guards (`OperationsSubjectReadConfigurationTests:79–95`, `OperationsCatalogVersionConfigurationTests:39–44`) stay green unchanged because the new bean names carry the `operationsSubjectRead` prefix (§7.3).

### 12.7 Build/CI registration non-vacuity (Reviewer B finding 1)
- After implementation, assert both new reports exist under `target/failsafe-reports/` and their method names equal the CI `pa46_container_additions` expectation.
- Preserve `**/CustomerOrdersReadIT.java` (`backend/pom.xml:227`) and its **16** exact CI methods (`.github/workflows/ci.yml:2600–2617`), including unchanged `postgres16FullChainAndCustomerRuntimeRoleAreUsed`; require that method's Failsafe testcase with zero skips/errors/failures and 001..021 assertion. The existing include counts once, not as a third new IT. `CustomerOrderReadPrivilegesIT` reports exactly the 11 methods specified in §5.3.3, with target-020 historical methods and the disjoint current V021 method all present.
- Deliberately remove one `<include>` and prove the CI inventory check (`len(includes)==54`, `exact_inventory`) goes red — proving the registration itself is non-vacuous.
- Surefire needs no include change (default `**/*Tests.java` picks up the new unit class); the unit total is re-measured.

### 12.8 Non-vacuity proof (binding requirement)
Each item is a runtime assertion that fails if the corresponding behavior is missing:
- Append-only UPDATE/DELETE/TRUNCATE denial → §12.3 (P0001 owner / 42501 runtime + count unchanged).
- Exact action constraints + intended narrowness → §12.3 (arbitrary code rejected; SERVICE+FORBIDDEN rejected by design).
- Total lifecycle / table-function parity → §12.3: both fresh-DB PG16 owner denial+NULL INSERTs fail with `23514` on `ck_audit_access_event_lifecycle`, savepoint recovery proves no row/content delta, all six valid direct/function classes succeed (including success/NULL), paired function null-reason calls fail `P0001 AUDIT_ACCESS_ARGUMENT_INVALID`, and owner mutation controls still fail `P0001 AUDIT_APPEND_ONLY`.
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
- Frozen V020 replay/reject non-vacuity → §5.3.3: positive clean replay before/after each ACL/history mutant at exactly 20/449, exact rejection category, rollback/restoration; separate V021 delta at 21/450 without replaying V020.

---

## 13. Validation commands and completion signals

### 13.1 Commands (mirror PA45 plan)
```bash
cd backend
./mvnw -B -ntp test-compile
./mvnw -B -ntp -Dtest='OperationsAuditReadServiceTests,JooqOperationsAuditAccessEventAppenderTests,OperationsAuditReadConfigurationTests,OperationsSubjectReadConfigurationTests,OperationsCatalogVersionConfigurationTests,OperationsAuditReadBoundaryTests,OperationsOrderReadBoundaryTests,CustomerCatalogOfferReadAclBoundaryTests' test
./mvnw -B -ntp -Pcontainer-smoke verify
cd ../api/openapi
npm ci
npm run check:s3
```
The commands start at repository root; after Maven the shell is in `backend`, then **`../api/openapi`**, not repository root. OpenAPI validation's actual working directory is **`api/openapi`**, matching `.github/workflows/ci.yml:3782–3787`; `package.json:20` defines `check:s3`. CI pins Node **22.23.4** (`:3777–3781`). `npm ci` installs the committed `api/openapi/package-lock.json` toolchain (required unless that exact locked dependency installation is already present; the reproducible recipe above always runs it). Do not regenerate/update the lockfile or alter any OpenAPI contract/tooling source. These are **implementation-time** validation commands only; no Maven/npm/container or dependency installation runs in this docs-only fix.
Plus all read-only discovery sweeps (§10.5), re-measured hashes/inventories, and **every executable check in docs/14 §13.1–§13.13** (including docs/14 §13.2.1/§13.2.2 and §13.5–§13.13). Execute each fenced shell/PowerShell block from its documented repository-relative directory, not a shell that blindly runs Markdown; preserve the accepted-plan structural script and its hashes. Record section, exact command, exit and output in the implementation artifact. Explicitly inspect non-executable docs/14 §13.7/§13.9 behavior matrices, §13.10 closure and §13.11 limitations and record unchanged historical decisions versus PA46 increment. docs/14 §13.12/§13.13 are authored per plan §11 before execution. The plan-fix gate itself runs **only** read-only hashes/inventory checks (§16); it does not execute implementation tests or amend docs/14.

### 13.2 Completion signal
Focused unit loop green **and** full `-Pcontainer-smoke verify` green (zero skips/errors/failures) **and** `check:s3` green; re-measured inventories reconciled to §10.3 with zero unexplained matches; both new IT reports present and matching CI; all §12.8 non-vacuity proofs pass, including transient red/green/restoration evidence (§8.3); V001–V020 byte-identity green; docs/14 amended, all executable docs/14 §13.1–§13.13 checks pass and non-executable subsections are inspected, frozen S3 coverage remains 8/8/8, and its hash pins are re-measured; historical PA25 digests unchanged; bounded probe/valid-read availability evidence recorded (§12.4).

### 13.3 Stop conditions
Any required fact absent; any need to change V001–V020/OpenAPI/docs/17 beyond the authorized docs/14 amendment; any need for a new role/edge/endpoint/named-interface; any user-visible policy/schema decision not delegated by Control/1A/2A; any unclassified residual; any historical proof that cannot stay byte-identical → stop and report rather than expand scope.

### 13.4 Completion report format (implementation gate)
Task label/provider/runtime; changed paths; binding inputs + hashes; schema/function/role/grant/ACL delta; docs/14 amendment + re-measured hashes; exact validation commands/exits/outputs (`-Pcontainer-smoke verify`, `check:s3`, focused loop, each executable docs/14 §13.1–§13.13 check and inspected matrix) with zero skips/errors/failures; re-measured inventories; **transient mutation patch, exact file/method, red failure, restored green and empty candidate-relative git diff plus restored hashes (§8.3)**; bounded probe/valid-read outcomes/event counts/latencies (§12.4); docs decision; residual risks with owners/destinations (all classified); completion status; artifact path; next entry point (`code review`). Explicit statement: no production-readiness claim; V001–V020/OpenAPI/docs/17 unamended; docs/14 amended only per §11.

---

## 14. Risks, open questions, residual risks (classified)

### 14.1 Blocking open questions
None. The two prior blocking questions are resolved by user decisions 1A (filter-level auth in scope) and 2A (docs/14 in-band amendment). Every policy/schema choice is frozen by docs/code or explicitly delegated by Control/1A/2A. Reviewer B open questions 1 (identity determinism — resolved §4.1), 2 (filter ownership — resolved 1A), 3 (rate-limit dependency — recorded R-PA46-11), 4 (docs/14 ownership — resolved 2A), 5 (write pool authority — decided §7.2), 6 (stale citations — re-measured, Control cited by section), 7 (access_event lifecycle class — docs/14 §4A.1 classifies append-only, current 17) are all addressed.

#### 14.1.1 Reconciled review closure (fix-4 author status, not independent acceptance)
All finding entries below are **accepted / 已修复 (plan-level)**. Earlier fix artifacts' unqualified closure labels, including inherited table/function parity claims, are historical claims superseded by this table; neither failing second re-review nor the failing final-round B review is rewritten or represented as a pass.

| Finding provenance | Reconciled closure / current proof |
| --- | --- |
| Final-round B B3-F1; Control final-round adjudication | §3.2 wraps the unchanged three-branch lifecycle expression in `CHECK ((...) IS TRUE)`. §3.2.1 enumerates all six admitted lifecycle classes and table/function parity; denial+NULL is rejected for both actors, not deferred to R-PA46-11. §11 synchronizes the exact predicate into the planned docs/14 dictionary/closure check. §12.3 mandates two fresh-DB PG16 direct-owner INSERT negatives with exact `23514`/`ck_audit_access_event_lifecycle`, savepoint recovery/no row or content delta, valid success/NULL and all denial controls, unchanged function `P0001` controls, and re-proven append-only behavior. Runtime proof remains implementation-time. |
| Final-round A no-material-finding conclusion / implementation notes | Preserve all fix-3 corrections below. Flyway helper datasource/locations wiring follows the existing fixture/upgrade precedents (§5.3.2/§5.3.3); aggregate CI/method totals remain implementation-time measurements (§12.7), not fabricated plan-fix evidence. A's pass-with-risks does not override B3-F1 or accept this amended plan independently. |
| First re-review A-F1; B-F1; initial A2/B3 | Signature inventories preserved; omitted `CustomerOrdersReadIT` now explicit in §10.3/§10.6, 96 unique paths (90 existing + 6 new), all three closed-range guards classified; registration retained (§12.7). B2-F1 from second B is closed by this correction. |
| First re-review A-F2; second A finding 1 | §5.3.2/§5.3.3 splits 7 original upgrade callers into 4 latest + 3 target-020. Frozen replays at `:136` and `:293` and ACL reject `:243` execute only at valid historical 20/449; separate V021 method proves current 21/450. |
| Second A finding 2 (vacuous HISTORY tests) | `:244–248` stay target-020, rank20→21 remains collision-free, and clean committed replay succeeds before/after each isolated mutant. Exact 1 ACL + 5 HISTORY categories and rollback/snapshot proofs are mandatory (§5.3.3). |
| Second B B2-F2 | §13.1 enters `api/openapi` from `backend` using `cd ../api/openapi`, then `npm ci` and `npm run check:s3`; locked prerequisite/Node/actual directory match CI. OpenAPI remains frozen. |
| First re-review B-F2/B-F3/B-F4/B-F5 | Preserve docs/14 EOF isolation and 8/8/8, qualifier-safe bean names/zero guard exemptions, R-PA46-14 bounded evidence, and distinct 379/380 manifest arithmetic (§7.3/§10/§11/§12.4). |
| First re-review B-F6/B-F7/B-F8/B-F9 | Preserve distinct traces, append-only README/runbook markers, catalog-wide digest/mutation red-green-restoration proof, timeout occurrence/split precision and CI anchors (§4.1/§8/§10/§13). |
| All other initial A1–A5/B1–B8 and prior questions | Prior accepted 1A/2A decisions and corrections remain binding; no new policy decision, ACL/R12/security expansion or behavior slice. Residual classifications/owners/destinations below remain unchanged. |

### 14.2 Residual risks (each classified with owner/destination)
Re-review A questions are closed: flag-off filter reachability and 401→503 fail-closed precedence (§2.1, §6.1.2), both direct test constructor sites plus main wiring (§10.3), and the singleton stub choice (§10.3). Re-review B questions are closed: mutually exclusive system-UTC clocks with identical microsecond truncation (§4.1), flag-off reachability (§6.1.2), full docs/14 §13.1–§13.13 execution/inspection (§11, §13), re-measured source anchors (§10.3), and single constant `object_type='AUDIT'` (§3.2.1). B residual RR-B1 is R-PA46-14; RR-B2/RR-B3/RR-B4 are fixed in the current planned slice (§4.1/§11/§8.3); RR-B5 Git-object verification is resolved by the read-only Git directory/worktree override in fix-2. No unresolved blocker is deferred as a residual.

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
- R-PA46-14 — **Unauthenticated audit-route write amplification and shared-read-pool starvation (1A)**: each committed probe produces one permanent event, competes with valid ADMIN/OPS reads for the same four connections and can deny availability under sustained traffic. **assigned to later work unit**, owner **PA46/Security + Operations**, destination **docs/17 Q13 Operations runbook/observability and docs/18 growth/capacity inputs**. §12.4 supplies bounded exact-count and availability evidence, not an attack-resistance claim. Accepted forced-saturation ceiling: valid-read availability may be 0/2 with sanitized 503; healthy bounded phase requires 2/2. No rate limiter, second pool, queue or new denial reason is implemented here; R-PA46-10 separately owns retention and R-PA46-12 legitimate-load capacity.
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
| Total lifecycle CHECK + actor mapping + table/function parity + direct-owner NULL negatives (§3.2.1, §6.1, §12.3) | SS1 DB-enforced lifecycle, including SQL UNKNOWN rejection; SS2 frozen denial classification |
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
- Current gate: `plan fix 4` (cumulative plan + fix-4 report produced; all closures are plan-level, not an implementation/review pass).
- Next entry point: another independent `plan re-review`, Controller-owned; this task stops before that gate and does not dispatch reviewers. No blocker or new policy decision remains.
- No stage, commit, push, PR, merge, approval, mark-ready, reviewer request, external comment or implementation. Exactly two task-written paths: `docs/gateflow/pa46-operations-audit-access-event-foundation-plan.md` and `docs/gateflow/pa46-operations-audit-access-event-foundation-plan-fix-4.md`. Fix-1 through fix-3, Control, reviews and private `.codex` state remain untouched.
- Validation: read-only inventory/hash/diff and three-valued lifecycle-parity checks only. Invocation HEAD `9652358f6ee3fa84644dd233930b528e558d0de7` is read through an argument-only Git directory/worktree override (Windows `.git` pointer unmodified); branch `codex/pa46-operations-audit-access-event-foundation`, initial status only pre-existing untracked `.codex`. Fix-3 input is 1045 lines / 176,104 LF bytes, SHA256 `294092ab7cc3b722af783601ede34a9c1b4dc3fb13c62251d360bc6f851cf9fc`. Independent final metrics and invocation-to-final whole-workspace scope proof are recorded with fix-4. Source/test/migration/OpenAPI/CI/POM/README/docs/14/docs/17/Control/review artifacts are unchanged; no implementation-time Maven/npm/container or mutation experiment was run. No blocker or new policy decision remains; stop before another independent re-review.
