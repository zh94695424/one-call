# PA50 customer outbound-call-task foundation — executable plan

## 1. Authority, disposition and read basis

- Task: `pa50-plan-fix4-gpt61sol-20261208-01-retry1` (bounded cumulative fix4 of original
  `pa50-outbound-call-task-plan-v023-gpt-20261208-01`).
- Work unit: `PA50-customer-outbound-call-task-foundation`; gate: `plan fix 4`;
  date: 2026-12-08; sole GPT author; no implementation.
- Worktree: `C:\Users\Administrator\.codex\worktrees\post-pa49-next-work-unit\codex-call`;
  branch: `codex/pa50-customer-outbound-call-task-foundation`.
- Base merge: `ada65527ca89ba34cdd057c918bfa81212f22926`; fix4 input HEAD:
  `5e8cd1594976362b1f8a8faaa9b93560b1dba440` (accepted B2 intake); initial A/B
  reviewed plan candidate: `7f5b60c7`. Accepted findings are binding.
- **Outcome: COMPLETE — code-generation-ready, awaiting independent plan
  re-review. Fix4 addresses only accepted `PA50-S1-B2`: add the omitted
  existing SharingQueryBoundaryTests consumer and its single S1 dependency
  expectation append, making the exact registry 66 paths. Final fix3 A/B
  reviews passed with risks; B1's confirmed fail-closed transport decision
  and all prior finding/question closures stay intact. S1 stopped before
  production edits on B2. This correction is not independent acceptance or
  permission to resume implementation.**
- The complete PA50 Goal Confirmation, B1/B2 blocker records and renewed scope
  confirmation in Control are binding. The prior contents of this artifact
  were read in full as historical blocker evidence. Their BLOCKED disposition
  is superseded, not their explanation of why durable cancellation identity
  was necessary. User confirmation on 2026-12-08 resolves B1.
- Only this artifact and sibling
  `pa50-customer-outbound-call-task-foundation-plan-fix-4.md` may change in
  this turn. All paths below describe
  **future implementation scope after gate acceptance**, not current writes.

Read basis (repository sources, not external/current-product research):

1. `docs/gateflow/project-execution-control.md`, complete PA50 sections from
   Goal Confirmation through accepted plan-review intake; complete PA50 plan;
   accepted reviews `docs/reviews/plan-review-20261208-142049.md` and
   `docs/reviews/plan-review-20261208-143750.md`.
   Fix2 additionally reads fix1 evidence, Control's re-review intake and
   `docs/reviews/plan-review-20261208-151307.md` / `151111.md` (same directory).
   Fix3 reads the complete current plan, all PA50 Control sections through
   the confirmed task-ID transport decision, blocked S1 evidence
   `docs/gateflow/pa50-customer-outbound-call-task-foundation-s1-implementation.md`,
   and final reviews `docs/reviews/plan-review-20261208-153529.md` /
   `154026.md`. The user's 2026-12-08 transport decision supersedes the old
   broader addressability claim, not V005's storage domain or OpenAPI bytes.
   Fix4 reads the complete current plan, fix1/fix2/fix3, all eight prior PA50
   reviews (also `165059.md` / `171345.md` in that review directory), the
   complete PA50 Control through accepted B2 and the cumulative blocked S1
   artifact. Re-scans all current backend test sources for exact customer
   allowed-dependency consumers; direct source evidence and scan coverage
   are recorded in fix4 evidence, not inferred from earlier review passes.
2. `docs/13-ivr-call-task-and-inbound-design.md`, especially §§3–6, 8, 10–11;
   `docs/12-technology-stack-and-system-architecture.md` architecture,
   provisioning, ownership, transactions, security and delivery rules;
   `docs/11-account-identity-and-workspaces.md` authority/number distinctions.
3. `docs/14-production-data-model-and-flyway-schema-spec.md` §§2.5, 4.23,
   related binding/call/activation tables, 7.3, 9.0.1, guard/ACL contracts and
   10.17; `docs/15-production-openapi-surface-spec.md` operation map and §3.3;
   `docs/17-production-security-design-spec.md` key purposes, envelope,
   D06, security actions, redaction and fail-closed rules.
4. `api/openapi/onecall-v1.openapi.yaml`: all three task operations,
   `TaskIdempotencyKeyParam`, task create/cancel/projection DTOs and referenced
   Problems; `api/openapi/package.json`, contract/doc-map/client checks.
5. V001 platform idempotency/Outbox; V004 role/platform ACL pattern; V005 task,
   call, indexes, trigger and cross-owner grants; V006 entitlement/claim
   context; V007 activation grants; V008–V022 resource/history/ACL deltas.
   All 22 migration bytes/checksums were independently measured, not edited.
6. Existing customer order/subject command controllers, binders, DTOs,
   application facades, trusted session/workspace, boundary filter,
   problem writer and web configuration; IVR/package dependencies;
   subject-number query/claim provider and reference-cipher patterns;
   activation purchase-consent same-connection witness/role restoration;
   activation command lock order; qualified persistence configuration.
7. Customer/owner unit, web, configuration and architecture tests;
   `PostgresContainerIT`, customer-number fixture, order/activation/claim and
   Operations tests; production identity provisioning SQL/test/runbook;
   migration/resource/history/ACL and source-manifest guards; POM Failsafe
   includes; CI inventories, offline helper/tests, JAR smokes and firewall.
   Applicable ancestor AGENTS files were checked; the discovered ancestor
   `.codex/AGENTS.md` has no instructions; no nested AGENTS was found.

No browser, provider, external comment, remote operation or sub-agent is
needed. Ordinary `.git` points to a Windows path; read-only inspection used
`--git-dir=/mnt/d/codex-call/.git/worktrees/codex-call17 --work-tree="$PWD"`.
Do not repair that pointer or alter Git configuration. Pre-existing untracked
`.codex` is not part of this work.

## 2. Frozen decisions and acceptance mapping

| ID | Goal signal and exact decision | Verification |
| --- | --- | --- |
| G1 | Trusted session is the sole account/channel/workspace authority. Current ACTIVE account, organization and membership are re-read; no body identity is trusted. | Web spoofing, owner-scoped SQL, PostgreSQL revoked-access tests. |
| G2 | IVR owns task state. Subject-number owns masked binding display; activation-consent owns activation row locking. Cross-owner seams run on the same enlisted connection, never a new transaction. | Witness, ACL and architecture tests. |
| G3 | Server-normalized callee is transient; D06 purpose-bound encryption stores only envelope and mask. Missing/ambiguous/invalid dependencies fail closed. | Semantics, provider, configuration and log-leak tests. |
| G4 | Every PA50 insert freezes TTL 30 and database-time expiry. Replay never changes task, revision, TTL or event count; GET only projects expiry. | Exact-deadline, lock-wait and replay tests. |
| G5 | One live task for canonical caller **or subject**. Account-key create identity is unchanged. Only same-key/same-fingerprint is HTTP 200. | Concurrent caller/subject, cross-account and replay tests. |
| G6 | New key plus changed canonical callee replaces only the same creator/workspace/binding/subject's unexpired PENDING task. All replacement facts commit together. | Replacement, claim, call-exclusion and fault tests. |
| G7 | GET is exact-task, creator and workspace scoped, never latest fallback. Missing/foreign tasks are indistinguishable 404. | Cross-space, cross-account, legacy opaque-ID tests. |
| G8 | V023's two nullable task fields are the **only** durable cancel-result association. Same action replays; changed action conflicts before non-PENDING classification. | SQL/guard, cancel races, restart and lost-response tests. |
| G9 | Atomic task/Outbox writes; no call/session/evidence/reservation/usage writes, scheduler or provider dialing. | Rollback, SQL inventory, architecture and complete delivery evidence. |

### 2.1 Contract interpretations, not new public contract

- Public routes/methods/DTOs/errors remain the three exact frozen operations.
  docs13's illustrative `calleeNumber`/`replacePending` example is not a wire
  schema: accept **`callee`**, never `calleeNumber` or `replacePending`.
- Omitted `businessType` means the schema-approved baseline `EVIDENCE_CALL`.
  Explicitly supplied value must be a string of 1–64 Unicode code points and
  equal **exactly** `EVIDENCE_CALL`; case/whitespace variants, other codes,
  empty/overlength values, null and non-strings are422 VALIDATION_FAILED.
  No trimming/default on explicit input. OpenAPI supplies the string envelope;
  docs13's server whitelist and docs14 §4.23's approved baseline supply the
  semantic restriction. This adds no OpenAPI enum or public field.
- `clientReference` is optional, non-null when present, nonblank, 1–128 Unicode
  code points, valid UTF-8, no NUL. **Omission is permitted; JSON null is 422**
  because the frozen schema does not include null. Do not trim, normalize or
  case-fold an accepted value. Whitespace-only (Java String.isBlank), empty,
  129+ code points, NUL, invalid Unicode and non-string input are also422
  VALIDATION_FAILED on both create/cancel. This explicitly retains the bounded
  application nonblank/no-NUL policy beyond OpenAPI's 1–128 string envelope;
  it is not inferred from a schema pattern. Other well-formed Unicode,
  including surrounding whitespace on a nonblank value, is retained exactly.
  Invalid metadata is rejected after authentication but before dependencies,
  transaction/replay lookup; no provider invocation or writes on invalid input.
- Create `clientReference` is inert client metadata: validate and discard,
  never persist, echo or include in create fingerprint. This is necessary to
  preserve docs14's exact creation semantic field set. Changing it alone with
  the same key replays. It cannot signal replacement or create an alias key.
- Cancel `clientReference` is part of the new cancellation action identity:
  include its exact text or canonical JSON null for **omitted** in the cancel
  fingerprint. Changed present/omitted/text conflicts under the same key.
- Different-key equivalent create is **409 OUTBOUND_TASK_CONFLICT**, not 200
  and not an unpersisted alias. docs13 says equivalent-input reuse *may* be
  supported; it is not mandatory. Frozen OpenAPI reserves 200 for same-key
  replay. **Normative reconciliation:** current OpenAPI
  `createCustomerOutboundCallTask` plus docs15 §3.3 same-key replay and
  OUTBOUND_TASK_CONFLICT rules supersede older docs14 §9.12 step 4's
  contradictory same-input/different-key “return it” wording for this surface.
  A different key cannot obtain200 or become an unpersisted alias. This
  supplemental decision changes neither frozen document nor API. A different
  outcome later requires explicit user contract confirmation.
  No extra column/table/key-alias framework is needed.
- Generated `id` is a random UUID; `task_id = lower(id::text)` for new tasks,
  so docs14 Outbox aggregate `task_id` maps losslessly to UUID `id`. Existing
  task IDs are never rewritten. GET/cancel address exactly one raw path
  segment of 1–64 ASCII characters in the RFC3986 unreserved set
  `[A-Za-z0-9._~-]`, excluding exactly `.` and `..`; no UUID syntax is
  required. New lowercase UUIDs and safe legacy opaque `legacy-task-id` are
  valid. Preserve case and bytes; no percent decoding or path normalization.
  This is an explicit **fail-closed compatibility boundary**, confirmed by
  the user on 2026-12-08 for `PA50-S1-B1`. V005's broader stored-ID CHECK
  and frozen OpenAPI's 1–64 string envelope remain byte-identical; neither
  guarantees that every stored value is GET/cancel-addressable. Existing
  stored IDs outside this transport subset remain immutable but cannot be
  addressed by GET/cancel: no backfill, rewrite, alias or lookup fallback,
  and no new DB CHECK. Boundary admission rejects them with safe404 before
  authentication, including with missing/invalid bearer (§5), not422.
  Existing legacy task mutations use the row's internal UUID aggregate ID,
  with the exact persisted task_id in payload/key, never a parsed legacy ID.
- Stable PA50 reason codes: replacement `TASK_REPLACED`, cancellation
  `TASK_CANCELLED`, expiry `TASK_EXPIRED`. New PENDING reason is null. Other
  persisted states/reasons are projected unchanged, not reinterpreted.
- No new rate-limiter, platform idempotency scope, role, schema, generalized
  event/canonicalization library, owner escalation or SECURITY DEFINER is
  introduced. Existing approved Outbox append function remains unchanged.

## 3. Exact V023 artifact

Future path:
`backend/src/main/resources/db/migration/V023__outbound_task_cancel_identity.sql`.
UTF-8 without BOM, LF, exactly one final newline; copy **only** the following
SQL fence contents. Flyway runs it transactionally; no explicit BEGIN/COMMIT.
The existing invoker function retains its owner, OID and ACL via OR REPLACE.
The named trigger is re-enrolled for INSERT as well as UPDATE **as part of the
authorized guard extension**, because V005's table-level INSERT privilege
would otherwise permit planting a cancel identity without the required
transition. No DELETE event, extra function, privilege or lifecycle change is
added. An INSERT with both fields null retains V005 behavior. Existing
CANCELLED/null rows remain valid and are not backfilled.

```sql
SET LOCAL ROLE ivr_owner;

ALTER TABLE ivr.outbound_call_task
    ADD COLUMN cancel_idempotency_key text,
    ADD COLUMN cancel_request_fingerprint text,
    ADD CONSTRAINT ck_outbound_task_cancel_pair
        CHECK ((cancel_idempotency_key IS NULL) = (cancel_request_fingerprint IS NULL)),
    ADD CONSTRAINT ck_outbound_task_cancel_key
        CHECK (cancel_idempotency_key IS NULL OR
            (length(cancel_idempotency_key) BETWEEN 1 AND 512 AND
             cancel_idempotency_key ~ '[^[:space:]]')),
    ADD CONSTRAINT ck_outbound_task_cancel_fingerprint
        CHECK (cancel_request_fingerprint IS NULL OR
            cancel_request_fingerprint ~ '^[0-9a-f]{64}$');

CREATE UNIQUE INDEX uq_outbound_task_cancel_idempotency
    ON ivr.outbound_call_task (created_by_account_id, cancel_idempotency_key)
    WHERE cancel_idempotency_key IS NOT NULL;

CREATE OR REPLACE FUNCTION ivr.guard_outbound_call_task() RETURNS trigger
LANGUAGE plpgsql
SECURITY INVOKER
SET search_path = ivr, pg_temp
AS $fn$
BEGIN
    IF TG_OP = 'INSERT' THEN
        IF NEW.cancel_idempotency_key IS NOT NULL
            OR NEW.cancel_request_fingerprint IS NOT NULL THEN
            RAISE EXCEPTION 'OUTBOUND_CALL_TASK_CANCEL_IDENTITY' USING ERRCODE = 'P0001';
        END IF;
        RETURN NEW;
    END IF;
    IF NEW.id IS DISTINCT FROM OLD.id
        OR NEW.task_id IS DISTINCT FROM OLD.task_id
        OR NEW.caller_binding_id IS DISTINCT FROM OLD.caller_binding_id
        OR NEW.subject_id IS DISTINCT FROM OLD.subject_id
        OR NEW.owner_account_id IS DISTINCT FROM OLD.owner_account_id
        OR NEW.owner_organization_id IS DISTINCT FROM OLD.owner_organization_id
        OR NEW.created_by_account_id IS DISTINCT FROM OLD.created_by_account_id
        OR NEW.caller_number_hmac IS DISTINCT FROM OLD.caller_number_hmac
        OR NEW.callee_ciphertext IS DISTINCT FROM OLD.callee_ciphertext
        OR NEW.callee_masked IS DISTINCT FROM OLD.callee_masked
        OR NEW.business_type IS DISTINCT FROM OLD.business_type
        OR NEW.ttl_seconds IS DISTINCT FROM OLD.ttl_seconds
        OR NEW.expires_at IS DISTINCT FROM OLD.expires_at
        OR NEW.idempotency_key IS DISTINCT FROM OLD.idempotency_key
        OR NEW.request_fingerprint IS DISTINCT FROM OLD.request_fingerprint
        OR NEW.created_at IS DISTINCT FROM OLD.created_at THEN
        RAISE EXCEPTION 'OUTBOUND_CALL_TASK_IMMUTABLE' USING ERRCODE = 'P0001';
    END IF;
    IF (NEW.cancel_idempotency_key, NEW.cancel_request_fingerprint)
        IS DISTINCT FROM
        (OLD.cancel_idempotency_key, OLD.cancel_request_fingerprint) THEN
        IF OLD.status <> 'PENDING' OR NEW.status <> 'CANCELLED'
            OR OLD.cancel_idempotency_key IS NOT NULL
            OR OLD.cancel_request_fingerprint IS NOT NULL
            OR NEW.cancel_idempotency_key IS NULL
            OR NEW.cancel_request_fingerprint IS NULL THEN
            RAISE EXCEPTION 'OUTBOUND_CALL_TASK_CANCEL_IDENTITY' USING ERRCODE = 'P0001';
        END IF;
    END IF;
    IF OLD.status NOT IN ('PENDING','CLAIMED') AND NEW.status IN ('PENDING','CLAIMED') THEN
        RAISE EXCEPTION 'OUTBOUND_CALL_TASK_TERMINAL' USING ERRCODE = 'P0001';
    END IF;
    IF OLD.status NOT IN ('PENDING','CLAIMED')
        AND (NEW.status, NEW.reason_code, NEW.claimed_call_id, NEW.claimed_at,
             NEW.terminal_at, NEW.updated_at, NEW.revision)
            IS DISTINCT FROM
            (OLD.status, OLD.reason_code, OLD.claimed_call_id, OLD.claimed_at,
             OLD.terminal_at, OLD.updated_at, OLD.revision) THEN
        RAISE EXCEPTION 'OUTBOUND_CALL_TASK_TERMINAL' USING ERRCODE = 'P0001';
    END IF;
    IF NEW.claimed_call_id IS DISTINCT FROM OLD.claimed_call_id THEN
        IF OLD.claimed_call_id IS NOT NULL OR NEW.claimed_call_id IS NULL THEN
            RAISE EXCEPTION 'OUTBOUND_CALL_TASK_CLAIM_IMMUTABLE' USING ERRCODE = 'P0001';
        END IF;
        IF NOT EXISTS (SELECT 1 FROM ivr.call_record c WHERE c.call_id = NEW.claimed_call_id) THEN
            RAISE EXCEPTION 'OUTBOUND_CALL_TASK_CLAIM_INVALID' USING ERRCODE = 'P0001';
        END IF;
    END IF;
    RETURN NEW;
END;
$fn$;

DROP TRIGGER trg_outbound_call_task_guard ON ivr.outbound_call_task;
CREATE TRIGGER trg_outbound_call_task_guard
BEFORE INSERT OR UPDATE ON ivr.outbound_call_task
FOR EACH ROW EXECUTE FUNCTION ivr.guard_outbound_call_task();

GRANT UPDATE (cancel_idempotency_key, cancel_request_fingerprint)
    ON TABLE ivr.outbound_call_task TO ivr_role;

RESET ROLE;
```

V023 is **4,487 LF bytes**, signed Flyway CRC32 **-572904005**, LF SHA256
**`f797f04e10e7d764f63f98227b9b2b69d540f56482921e94d6815c9db032ed28`**.
These values were calculated from the original plan's exact fence and
rechecked unchanged in fix3, not from an implemented migration. Flyway checksum is signed CRC32 of
UTF-8 lines concatenated without line terminators (not CRC32 of whole-file
bytes). LF SHA256 includes the final LF. Validate both against Flyway history
in PostgreSQL16; line-ending conversion cannot change Flyway checksum.

### 3.1 Inventory/history/ACL integration (S3)

- Exactly +2 nullable text columns, +3 validated checks, +1 partial unique
  index, replacement of the existing guard body and trigger enrollment,
  +2 column UPDATE grants. No new tables/sequences/functions/roles/FKs.
- Existing UPDATE columns remain precisely `status,reason_code,
  claimed_call_id,claimed_at,terminal_at,updated_at,revision`; add only the two
  named cancel columns. SELECT/INSERT table ACLs already cover them; no new
  SELECT grant. No grant option/PUBLIC privilege/default ACL change.
- Function: `ivr_owner`, invoker (`prosecdef=false`),
  `search_path=ivr, pg_temp`; unchanged EXECUTE ACL. Named trigger enabled O,
  row BEFORE INSERT OR UPDATE, `tgtype=23` (old UPDATE-only type 19).
- Independent PA25 monitored ACL oracle: **450 → 452**, IVR **106 → 108**;
  customer 92, Operations, entitlement and all other roles unchanged.
  Add exactly owner-issued non-grantable tuples
  `[ivr_role,column,ivr.outbound_call_task,cancel_idempotency_key,UPDATE,ivr_owner]`
  and the same tuple for `cancel_request_fingerprint`.
- `backend/ops/postgresql/pa25-runtime-identities.sql`: append history row
  `["023","V023__outbound_task_cancel_identity.sql",-572904005,
  "outbound task cancel identity"]`, require 23 successful SQL rows, and
  change each **current** 450 cardinality assertion to 452. Seven logins,
  12 membership edges, eight Operations SET-role edges, creation markers,
  capability topology and four name inputs of **PA25 itself** remain unchanged.
  They are not sufficient to provision the PA50 production credential: §4.2
  requires a separately externally provisioned exact-three-role LOGIN. Do not
  add that login, role or membership grants to repository provisioning,
  migrations or production ACL oracles. Test-only setup is bounded in §10.2.
- All migration/resource inventories become V001–V023, history 23, resources
  26. Targeted historical migration tests must retain their original target
  and predecessor checksums. Explicitly pin PA49's schema test to target
  `022` in its upgrade and its fresh-22 subcase; do not let it accidentally
  migrate to 23 then assert 22. Shared latest fixtures move default 22 → 23.
- PostgresContainerIT remains target013/applied13, but all-resource23 and
  V023 ABOVE_TARGET; add the V023 filename to its exact resource list. Its
  historical V005 schema/ACL maps stay unchanged on target005 databases.
- PA25 apply/check, bootstrap, repeat-migrate-zero, history tamper, resource
  tamper, ACL contamination and packaged migration assertions include V023.
  Pin concrete CRC/SHA, not a wildcard or dynamically trusted current hash.
- Historical inverse helpers must first undo the exact PA50 history row,
  452→450 assertions, and the **two exact ACL tuples**, then pass the result
  through existing PA49/older inverses. Removing arbitrary columns/rows or
  accepting any checksum/ACL drift is forbidden. Guard enrollment type/body
  changes are allowed only for this named function/trigger; negative probes
  must reject wrong owner/search_path, SECURITY DEFINER, extra grant and
  unexpected trigger events.
- Migration failure rolls back all DDL/grants; application rollback retains
  V023 and null-capable fields. No down migration, cleanup/backfill, changed
  task IDs, or V001–V022 edit. The database owner executes Flyway DDL only;
  runtime code never SETs an owner role.

## 4. Ownership, interfaces and runtime configuration

### 4.1 Published seams

1. IVR named interface `customer-outbound-task` in
   `ivr.customeroutboundtask`; `CustomerOutboundCallTaskService` exposes only
   `CreateResult create(CreateCommand, Caller)`, `TaskView get(String, Caller)`
   and `TaskView cancel(CancelCommand, Caller)` (cancel added in S3).
   Nested immutable records:
   - `Caller(UUID accountId,String channel,String workspaceType,UUID organizationId)`;
   - `CreateCommand(UUID callerBindingId,String callee,String businessType,
     String clientReference,String idempotencyKey)`;
   - `CancelCommand(String taskId,String clientReference,String idempotencyKey)`;
   - `CreateResult(TaskView task,boolean replayed)`;
   - `TaskView(String taskId,String status,String maskedCaller,String maskedCallee,
     String accessNumberMasked,int ttlSeconds,Instant serverTime,Instant expiresAt,
     String reasonCode)`.
   `OutboundCallTaskException.Code` contains only the task operations' union
   of documented Problems. Constructors/records containing callee, key,
   fingerprint, envelope or credentials have redacted toString; no record's
   default diagnostic representation may expose those values.
2. Subject-number named interface `outbound-task-binding-display` in
   `subject_number.outboundtaskdisplay`; `OutboundTaskBindingDisplay.read`
   takes bindingId, subjectId, ownerAccountId/ownerOrganizationId and its own
   `Witness(login,pid,transactionId)` record; returns
   `Display(bindingId,subjectId,String maskedCaller)` or unavailable.
   This is **not** a general binding/phone reader. It reads exact owner and
   binding identity under already-held caller/number/subject locks, using
   `subject_number_role` to read `number_masked`. No plaintext/ciphertext/HMAC
   is returned. It performs no lock acquisition, writes or provider call.
3. Activation-consent named interface `outbound-task-activation-lock` in
   `activation_consent.outboundtasklock`; `OutboundTaskActivationLock.lock`
   takes subjectId and its own Witness and returns
   `Activation(subjectId,activationId,status,revision)` (nullable head).
   `Propagation.MANDATORY` on `outboundTaskTransactionManager`;
   `activation_consent_role` runs exact
   `SELECT id,subject_id,status,revision FROM activation_consent.service_activation
   WHERE subject_id=? FOR UPDATE` at rank4. Missing row is serialized by
   already-held subject advisory. It creates/updates/appends nothing.
   Do not call PurchaseConsentService with fake PURCHASE inputs.
4. Customer facade `CustomerOutboundCallTaskApplicationService` converts
   `TrustedCustomerCaller` to IVR Caller, never passes a caller from JSON.
   Uses qualified ObjectProvider for lazy unavailable owner behavior.
   Controller owns HTTP/binding/DTO only; no SQL, crypto or state machine.
5. Owner-local `OutboundCallTaskRepository` has narrowly named operations:
   `begin(readOnly), discoverBinding, discoverTask, lockCaller, lockNumber,
   lockSubject, readSubject, readBinding, authorizeWorkspace,
   findCreateIdentity, findCancelIdentity, findLive, findCompetingCall,
   lockTask, databaseTime, insertPending, expirePending, replacePending,
   cancelPending, appendCreated, appendReplaced, appendCancelled, restore`.
   Service sequences them; Jooq repository owns fixed prepared SQL and row
   count assertions. No generic execute/query/role-name string public API.

Customer module adds only `ivr::customer-outbound-task`. IVR replaces its
unused broad `subject_number` and `activation_consent` dependency entries
with the two named seams; retains other existing entries unchanged. No
collaborator depends on IVR, so no cycle. Named interfaces are declared in
their package-info files; no foreign `internal` imports or open modules.
Modulith's currently discovered 15 module-to-module edges gain exactly
customer_iam→ivr, ivr→subject_number and ivr→activation_consent = **18**;
multiple classes using one edge do not add a module edge.

### 4.2 Persistence and fail-closed dependencies

- New opt-in property `onecall.outbound-task.enabled=true`, under
  `@Profile("persistence")`; endpoints themselves are `@Profile("web")`.
  Default application remains non-web/no pool; web alone has lazy endpoints
  that return existing safe 401/503, never fake tasks.
- Qualified beans: `outboundTaskDataSource`, `outboundTaskDsl`,
  `outboundTaskTransactionManager`, `outboundTaskWriteTransaction`,
  `outboundTaskReadTransaction`, `customerOutboundCallTaskService`,
  `outboundTaskPhoneCipher`, `outboundTaskDisplaySettings`,
  `outboundTaskBindingDisplay`, `outboundTaskActivationLock`.
- Credentials at `onecall.outbound-task.datasource.{url,username,password}`
  are required only when opt-in is enabled. They identify one externally
  provisioned least-privilege **outbound-task LOGIN**, never the existing
  eight-SET-role Operations login or an owner/admin. Its SET-reachable
  membership set must equal `ivr_role`, `subject_number_role`,
  `activation_consent_role` (§6.1), not merely contain them. Production
  identity is an explicit Database/Security deployment input outside PA25's
  existing four-name protocol. No repository login/role/membership/ACL change
  is authorized for this decision (only the already confirmed V023 grants).
  Missing/partial/blank configuration, duplicate credential/pool candidates,
  conflicting datasource identity or fallback to Operations/default/admin
  credentials must fail closed. Validate catalog identity on enabled startup
  before readiness and every transaction; reject unsafe startup with a
  sanitized configuration failure, runtime drift with503 before domain reads
  or writes. Catalog/connectivity failure is not readiness.
  Secrets are external configuration; no sample secret,
  env-name proliferation, key value or production fake adapter is checked in.
- Hikari uses explicit credentials, pool maximum2/minimumIdle0 and
  connectionTimeout2000ms; redacted properties/errors. jOOQ POSTGRES,
  indexed PREPARED_STATEMENT, executeLogging=false, transaction-aware proxy
  of the exact qualified DataSource. Same datasource injected into both
  owner collaborators; no collaborator-local pool/manager.
- Manager rollbackOnCommitFailure=true. Both templates REQUIRES_NEW,
  READ_COMMITTED, timeout5s; write=false readOnly flag for commands and
  readOnly=true for GET. Set LOCAL statement_timeout2000ms,
  lock_timeout250ms, idle_in_transaction_session_timeout5000ms per request.
  Verify template/manager/source/isolation/propagation/timeouts at wiring.
- Provider result is sealed `Available<T>(T value)` / `Unavailable<T>()`.
  Null, wrong result subtype/value, duplicates, throwing provider or malformed
  output →503, no fallback. Deferred fallback beans return Unavailable.
  Reject ambiguous candidates even if one is marked primary/qualified;
  cardinality and explicit qualified collaborator identity must agree.
- Phone cipher is a local injectable contract, **not** reuse of the D05
  claim-reference cipher. `OutboundTaskPhoneCipher` exposes
  `seal(byte[] normalizedUtf8, Purpose purpose, DataClass dataClass)` returning
  `SealedPhone(String envelope)` and
  `open(SealedPhone, Purpose, DataClass)` returning byte[]. The only allowed
  call values are `PHONE_NUMBER`, `D06`; AAD is exactly
  `onecall:v1:PHONE_NUMBER:D06`. Production adapter/registry owns K05,
  AES256-GCM/12-byte fresh nonce/16-byte tag, key lifecycle and docs17 actions
  `SECURITY_KEY_PURPOSE_MISMATCH` / `SECURITY_KEY_ACCESS_DENIED` on relevant
  refusals. Do not add a key store, fake production cipher, network SDK,
  alternate key or bypass. Provider must have preloaded approved material;
  no external key fetch/network operation while PostgreSQL locks are held.
- Validate v1 first delimiter, last delimiter, opaque key_ref character set,
  unpadded canonical base64url and decoded body length >=29. The provider
  must authenticate purpose/dataClass/registry/key state, not merely satisfy
  the regex. New seal must open to the exact normalized bytes before insert;
  wrong-purpose/ref/body/roundtrip fails closed. Temporary byte arrays are
  cleared in finally. `open` occurs **only** for the just-sealed transient new
  input's roundtrip check, after the locked decision requires a new task and
  before any expiry/replacement/insert DML. It uses preloaded local material,
  never network/key fetch while locks are held. No persisted task envelope is
  opened on create comparison, replay, GET, cancel, expiry or replacement.
  Fingerprints prove semantic equality; incompatible/invalid legacy identity
  fails closed, never decrypts as fallback.
- `OutboundTaskDisplaySettings` binds
  `onecall.outbound-task.access-number-masked`: required trusted masked
  display, 1–64 code points, no controls/NUL, at least one `*`, no run of six
  digits, only ASCII digits/+/-/space/*/parentheses. No raw access number,
  number HMAC or client-supplied display is accepted. A missing/invalid value
  yields503 even on replay/GET; do not invent a line number. Masked caller
  comes from the subject owner seam and callee mask from frozen task state.
  Apply the same safe masked-display shape (mandatory `*`, no run of six
  digits) to all three output mask fields, including legacy stored values.
  A supposedly masked column containing a raw number is integrity503, never
  permission to disclose it. No display fallback is allowed.
  This display is trusted **current** configuration, not frozen identity;
  only serverTime/access display may change on replay. Task identity,
  callee mask, TTL, expiry, terminal reason/time do not.
- No new audit action is invented for task mutation: exact prescribed task
  facts are Outbox. Security provider owns its docs17 audit actions through
  its authorized integration, never logs an envelope/key_ref/raw phone. A
  supplied adapter unable to meet that contract is unavailable, not accepted
  as successful encryption. Production provider/line readiness is not claimed.

### 4.3 Exact callee normalization/mask

There is no reusable production phone normalizer in the inspected backend.
Use this narrow, deterministic server algorithm; **do not infer country,
region, carrier or trunk prefix** and do not import a new phone library:

1. Validate original string 1–128 code points, valid UTF-8/no NUL. Remove only
   ASCII space, hyphen, `(` and `)`; retain all other characters for validation.
2. Accept exactly `(?:\+[1-9][0-9]{5,14}|[1-9][0-9]{5,14}|0[1-9][0-9]{4,13})`
   after removal. A leading `+` remains significant; a single national trunk
   zero is retained, so ordinary fixed-line syntax is not lost. Reject
   letters, extensions, `00` prefixes, controls, Unicode
   digits, `*`, `#`, commas, multiple pluses and shorter/longer numbers. This
   deliberately does not guess how a national number maps to `+country`.
3. Canonical normalized value is those remaining ASCII characters, byte for
   byte. Separator variants are equivalent; `+` vs no `+` is not silently
   equated. Invalid input →422 before any task write or provider call.
4. Mask: preserve optional plus, first three digits and last two digits,
   replace **each** intervening digit with `*` (at least one). Never use a
   constant mask for equality. Mask has no identity significance.

This is syntax normalization, not proof of deliverability or approval of a
telephony route. Telephony/IVR owns any later country/trunk/dialability policy;
changing this accepted semantic algorithm requires its own confirmed scope.

## 5. HTTP, binding and error precedence

Exact methods only:

| Operation | Success | Documented errors (only) |
| --- | --- | --- |
| POST `/api/v1/customer/outbound-call-tasks` | 201 first/new replacement; 200 same-key replay | 401 UNAUTHENTICATED; 403 FORBIDDEN/ACTIVATION_NOT_ACTIVE; 409 OUTBOUND_CALL_IN_PROGRESS/OUTBOUND_TASK_CONFLICT; 422 VALIDATION_FAILED; 429 RATE_LIMITED; 503 SERVICE_UNAVAILABLE; default500 INTERNAL |
| GET `/api/v1/customer/outbound-call-tasks/{taskId}` | 200 exact projection | 401 UNAUTHENTICATED; 403 FORBIDDEN; 404 NOT_FOUND; 422 VALIDATION_FAILED; 429 RATE_LIMITED; 503 SERVICE_UNAVAILABLE; default500 INTERNAL |
| POST `/api/v1/customer/outbound-call-tasks/{taskId}/cancellations` | 200 first or matching durable replay | 401 UNAUTHENTICATED; 403 FORBIDDEN; 404 NOT_FOUND; 409 OUTBOUND_TASK_CONFLICT/OUTBOUND_TASK_NOT_CANCELLABLE; 422 VALIDATION_FAILED; 429 RATE_LIMITED; 503 SERVICE_UNAVAILABLE; default500 INTERNAL |

Closed success body: required `taskId,status,maskedCaller,maskedCallee,
accessNumberMasked,ttlSeconds,serverTime,expiresAt`, optional non-null
`reasonCode`; ISO UTC instants. No revision, owner IDs, cipher/key, plaintext,
countdown, claim details or historical callee. Never nullable expiresAt.

Boundary precedence:

1. Exact raw-route/method admission, retaining existing alias/percent/encoded
   slash/semicolon/double-slash/extra-segment defenses and the exact
   `contextPath + servletPath == requestURI` admission check. GET/cancel
   taskId is admitted only by the raw segment contract below, including its
   length/ASCII/dot-segment restrictions. Nonconforming IDs and noncanonical
   routes are safe404 **before authentication**, even with a missing/invalid
   bearer; no verifier, controller, owner, provider or task lookup is invoked.
   TRACE has the two dispatch cases explicitly pinned below;
   do not assert that CustomerBoundaryFilter itself converts TRACE to500.
   Do not accidentally authorize GET collection or POST individual-task.
2. Authenticate exactly one bearer through existing verifier. Missing/bad
   credential401 precedes subsequent body/header/semantic validation on an
   admitted route; unavailable verifier503. This never overrides step1's404
   for a nonconforming taskId. There is no later broader taskId422 domain.
3. Validate trusted account/channel/workspace shape; invalid trusted context503.
   Validate required single Idempotency-Key on create/cancel only: exact bytes,
   valid UTF-8, 1–512 code points, nonblank, no NUL. No trimming/casefolding.
   Duplicate headers (including two identical values), missing/513 invalid422.
   Keep all other endpoints' 128/475 limits unchanged.
4. Validate POST Content-Type application/json, then existing Accept policy.
   For these three routes only,
   reject nonempty raw query strings (including unknown/duplicate/owner-spoofing
   parameters) with422 VALIDATION_FAILED after authentication, key/content-type
   and Accept validation, before body/dependency resolution. No query or an
   empty raw query is accepted. This is a **new task-only rule**, not existing
   filter behavior; other endpoints' query behavior remains unchanged.
   TaskId has already passed step1 unchanged. Then validate POST body
   <=8192 bytes, strict UTF-8,
   duplicate property detection, one object/no trailing JSON, closed field
   names and exact scalar types. Cancellation requires `{}` or its optional
   field, **not** absent body/JSON null. UUID callerBindingId is canonical
   lowercase UUID. Preserve existing safe Accept/error/header behavior.
5. Validate semantic callee/business/reference metadata per §§2.1/4.3, then
   resolve required owner/cipher/display collaborators; unavailable503. Re-read
   authority in transaction. Current disabled account/org/membership403;
   missing/foreign create binding403 (never new create404). On GET/cancel,
   valid current workspace but absent/foreign creator/owner/task404.
6. For create: current ownership/ACTIVE verified-binding checks403; ACTIVE activation
   check403 ACTIVATION_NOT_ACTIVE; competing ACTIVE/UNKNOWN call409
   OUTBOUND_CALL_IN_PROGRESS; **then** create replay/fingerprint/slot conflict.
   These checks precede replay even when original task is terminal/expired.
   GET/cancel never invent activation/call-conflict errors.
7. Cancel identity vs lifecycle ordering is §7; expected domain outcomes are
   typed, not SQL exception-message passthrough. Known constraint/index names
   are matched from structured server fields, never substring body leakage.
   Timeout/connectivity/permission/role/provider/commit ambiguity →503;
   unclassified bugs →safe500. Unexpected cardinality/integrity fails closed
   503; no speculative successful projection.

Exact task-route admission (task-only, no general route-validation framework):

- Retain the equality check above; compare the unmodified raw request URI
  and full-match method/path predicates. GET uses
  `/api/v1/customer/outbound-call-tasks/[A-Za-z0-9._~-]{1,64}`;
  cancellation POST uses
  `/api/v1/customer/outbound-call-tasks/[A-Za-z0-9._~-]{1,64}/cancellations`.
  These are full-string matches (as with existing String.matches), not
  substring/prefix matches. In addition, reject the exact captured taskId
  `.` or `..` in either route. A regex match alone is insufficient.
  Create remains POST of the exact collection literal. S1 admits only
  create/GET; cancellation remains unlisted until S3.
- Admit the exact segment as-is, without decoding percent escapes, Unicode
  normalization, trimming, case folding, slash collapsing, dot-segment
  removal, path-parameter stripping or a URL codec. Do not route a normalized
  alias to a task. No new alias/schema/public field or reusable framework.
- Raw `%` and every percent escape (even for an unreserved character),
  encoded slash, raw/encoded semicolon, spaces, plus, backslash, other
  non-unreserved ASCII, non-ASCII, double slash, path parameters, aliases,
  trailing slash and extra segments are safe404 at step1. No task lookup or
  authentication is used to distinguish these from a missing route.

Finite route/test edge table (append each candidate segment to the exact
collection prefix; cancellation adds only the exact `/cancellations` suffix):

| Case | Examples / expected admission |
| --- | --- |
| Valid non-UUID and boundaries | `legacy-task-id`, `A`, 64 ASCII `a` characters, `-`, `_`, `~`, `.a`, `a.`, `...`, `a..b`, `Az09._~-` admitted unchanged; new lowercase UUID admitted. Admission is not task existence/authorization. |
| Empty/overlength/dot | Empty segment, 65 ASCII `a` characters, exactly `.`, exactly `..` →404 before auth. A dot within another valid ID is not a dot segment. |
| Percent/encoded slash | `legacy%task`, `legacy%`, `%ZZ`, `%6cegacy-task-id`, `legacy%20task`, `legacy%2Ftask`, `legacy%2ftask`, `legacy%252Ftask` →404 before auth; never decode once or twice. |
| Semicolon/parameters | `legacy;task`, `legacy%3Btask`, `legacy%3btask`, `legacy-task-id;x=1`, `legacy-task-id;jsessionid=x` →404 before auth. |
| Other characters | `legacy task`, `legacy+task`, `legacy%2Btask`, `legacy\task`, `legacy%5Ctask`, `legacy:task`, `legacy@task`, `legacy!task`, raw non-ASCII `旧任务`, `%E6%97%A7%E4%BB%BB%E5%8A%A1` →404 before auth. Exhaust the remaining non-unreserved ASCII values in direct-filter subcases. |
| Route shape/aliases | Double slash in prefix or at task segment, trailing slash, extra segment, `legacy-task-id/../other`, percent-encoded prefix alias, wrong-case prefix or cancellation suffix, repeated `/cancellations` →404 before auth. Keep unsupported-method404 and existing TRACE dispatch split. |

For each rejection test missing, invalid and valid bearer (and unavailable
verifier) to prove route defense precedes authentication, key/query/body
validation and dependency resolution. In particular invalid-ID+invalid-bearer
is404, not401; invalid-ID+query or malformed/missing cancel body is404, not422.
For admitted IDs, missing/invalid bearer is401; unavailable verifier503;
invalid bearer+query401, valid bearer+nonempty query422, alias+query404.
Retain the exact safe Problem/header shape, no Bearer challenge on404, zero
verifier/service/provider interactions and zero writes on admission rejection.
Use direct-filter request doubles with independently set servletPath and raw
requestURI for raw spaces, raw percent, raw backslash/non-ASCII and all ASCII
negatives a normal HTTP client cannot preserve. Include decoded-servletPath
vs encoded-requestURI and normalized-servletPath vs original-requestURI
mismatch probes: equality must reject, never repair. Embedded HTTP tests use
the transportable raw/encoded variants and verify the client does not
normalize dot segments before sending; a client-rejected/normalized request
is not server rejection evidence. Container-level limitations are reported,
not a reason to decode/normalize, weaken the contract or claim a runtime pass.

Controller handlers mirror CustomerOrdersController: typed
`@ExceptionHandler(OutboundCallTaskException.class)` calls a new enum overload
on CustomerProblemWriter, separate CustomerContextException handler preserves
existing boundary errors, generic handler sanitizes500. Add literal mappings
OUTBOUND_CALL_IN_PROGRESS→409/"Outbound call in progress",
OUTBOUND_TASK_CONFLICT→409/"Outbound task conflict",
OUTBOUND_TASK_NOT_CANCELLABLE→409/"Outbound task not cancellable" to the string
writer; reuse existing ACTIVATION_NOT_ACTIVE mapping. Do not add task codes
to unrelated shared exception enums or change any old mapping.

All Problems preserve current exact five-property shape, safe titles,
traceId, no-store/Pragma/nosniff, Bearer challenge only401; never Set-Cookie,
exception, stack, SQL, request body/key/bearer, JDBC URL, fingerprint or phone
in logs/responses. 429 remains supported only through existing admission
behavior, not an invented always-on task throttle.

Source-verified boundary baseline (fix1; no runtime pass claimed):
`CustomerBoundaryFilter.doFilter` compares contextPath+servletPath to
requestURI (which excludes query), admits explicit method/path predicates,
and has **no query-string check and no TRACE branch**. Current outbound
routes are unlisted and therefore404. Add only create POST, exact-task GET,
and exact-task cancellation POST admission using the full-match unreserved
segment plus explicit `.`/`..` exclusion above, never copy another route's
broader `[^/;%]+` identifier domain. GET collection, POST individual,
HEAD/OPTIONS/PUT/DELETE and extra segments remain404 when reaching the filter.
Direct-filter TRACE also fails method admission with404 before authentication.
`CustomerWebConfiguration` registers the filter for REQUEST only, not ERROR.
`CustomerApiErrorController` maps ERROR dispatch404 to NOT_FOUND, 401/503 to
their codes, all other container errors to500 INTERNAL. The embedded HTTP
regression `CustomerCatalogOffersWebTests.
unsupportedMethodsAliasesTrailingAndEncodedVariantsAre404BeforeAuth` asserts
TRACE500: this is container/error-dispatch behavior, not filter admission.
New task web tests cover direct-filter404 and embedded HTTP500 TRACE, no
controller/service invocation, and no echoed body/headers. Retain current
container rejection of TRACE; diagnose a differing runtime result rather
than admitting TRACE or changing unrelated routes. New task query checks are
after authentication: invalid bearer+query401, valid bearer+query422,
alias+query404. Empty/no raw query remains accepted. No prior endpoint's
query or method policy is changed.

## 6. Transactions, locks, witness and exact queries

### 6.1 One connection and total acquisition order

Every request starts one qualified REQUIRES_NEW transaction; no nested
independent transaction, transaction across requests or automatic mutation
resend. Nonlocking discovery is not authority. For create discover binding
subject/hmac; for GET/cancel discover only a creator/workspace-scoped task.
If absent, validate current account/workspace and return404 without looking
up the latest task. Never take an early access lock and then start the caller
lock sequence; missing-discovery handling terminates that transaction.

For GET/cancel a discovered task supplies one caller/number/subject key.
For create, discover the requested binding and live rows for its caller OR
subject, collecting those rows' caller HMACs and subject IDs. Acquire caller
keys sorted by HMAC, number keys sorted by HMAC, then subject keys sorted by
lowercase UUID. Include the requested binding's keys even if no task exists.
This narrowly bounded multi-key case is needed to expire a stale slot from
another account/workspace or another binding of the same subject without
taking an earlier lock after a later one. Re-query live candidates after
caller locks and after subject locks; any newly discovered key outside the
held sets aborts503 with zero writes (client retries original identity),
never dynamically takes an earlier key. Do not retry a mutation internally.

For a discovered target, acquire exactly this order via
`SELECT pg_advisory_xact_lock(pg_catalog.hashtextextended(?,0))`:

1. `ivr.caller:<canonical lowercase caller hmac>`, sorted if create has more
   than one discovered caller.
2. `subject_number.number:<hmac>`, same sorted set.
3. `subject_number.subject:<canonical lowercase subject UUID>`, sorted if
   create has more than one discovered subject.
4. Create only: activation lock-only owner collaborator under the existing
   activation role. PA50 does not lock/write session or call rows; competing
   call writers cooperate with rank1 and subject locking. GET/cancel skip4.
5. Exact subject-owner read, under subject advisory.
6. Exact binding read and subject-owner masked-display seam; no foreign
   row lock. Compare authoritative binding subject/hmac to discovery; changed
   discovery aborts503, do not acquire a new earlier key in this transaction.
7. Organization advisory `organization_access.organization:<orgId>` if org,
   exact ACTIVE organization read.
8. Membership advisory `organization_access.membership:<orgId>:<accountId>`
   if org, exact ACTIVE membership read. Allowed current roles are the frozen
   customer workspace roles ADMINISTRATOR/MEMBER/EVIDENCE_MANAGER/AUDITOR;
   do not turn AUDITOR into an Operations role or grant a new privilege.
9. Account advisory `customer_iam.account:<accountId>`, exact ACTIVE read.
   Re-read subject/binding ownership and membership facts after access locks.
10. **No platform idempotency record**; task columns are action identity.
11. Authoritative task row lock(s), only where mutation is possible; rows
    selected for mutation are ordered by internal UUID if more than one.
    Replacement/cancel are creator/workspace scoped. Intrinsic expiry may
    lock an exact discovered stale candidate under all its caller/subject
    keys, even if its creator/workspace differs, without exposing it. An
    unexpired incompatible foreign slot is rejected, never replaced/cancelled.
12–13. No reservation/balance/employee locks.
14. Required Outbox appends, after all task changes. No further earlier lock.
15. No new task audit fact; security provider integration obeys its contract.

GET also uses ranks1/2/3/5–9 for a stable authorized read, but no `FOR UPDATE`
or DML. PostgreSQL transaction advisory locks are permitted in a read-only
transaction; never change its readOnly flag to permit a task write.

At transaction start obtain exact ConnectionHolder connection, assert active
transaction/autocommit false/READ_COMMITTED/expected readOnly. Capture
`SELECT session_user AS login,current_user AS role,pg_backend_pid() AS pid,
txid_current() AS transaction_id`. Initial role must equal login, and must be
a provisioned runtime identity, never owner/superuser. Check the login against
configured runtime username and `pg_roles` (`rolcanlogin=true`,
`rolsuper/rolcreatedb/rolcreaterole/rolreplication/rolbypassrls/rolinherit=false`).
Enumerate **all** pg_roles except session_user and require the set for which
`pg_has_role(session_user,oid,'SET')` is true to equal exactly the three
literal runtime roles, resolving direct and transitive SET reachability.
Reject missing roles, extra built-in/runtime/admin SET roles, and any owner
or admin membership (direct or transitive, even with SET FALSE). Walk
pg_auth_members recursively without filtering SET/INHERIT flags for that
owner/admin check; forbid schema/object owner roles and roles with elevated
attributes, including the login itself; reject ADMIN OPTION on any reachable
membership edge, and membership in `operations_iam_role` even SET FALSE.
Require the login to own no schema,
relation or routine and have no direct application ACL grants; authority
comes only through the three approved runtime roles. Do not confuse the
session's implicit ability to SET itself with a membership edge. Verify the
same conditions on enabled startup and every transaction; drift/permission/
catalog ambiguity is503 with zero business SQL/effects. This is an assertion,
never a CREATE/GRANT/REVOKE repair. PA25's broad Operations identity must be
an explicit negative case, not a production fallback.
SET LOCAL ROLE ivr_role;
verify login, current role, same Java connection object, PID and txid.

Owner handoffs are literal roles only: IVR→activation_consent_role→IVR,
IVR→subject_number_role→IVR. Each owner method is MANDATORY on the same
manager, checks the same witness and connection before/after, and restores
ivr_role in finally. The service finally returns to login with
`SET LOCAL ROLE NONE`, verifies witness, and clears ThreadLocals through
afterCompletion as well as finally. Restore/witness failure marks rollback
only and emits sanitized503, even if there was an apparent success. On an
aborted connection restoration may fail; never mask the primary failure or
return success. PostgreSQL transaction rollback resets SET LOCAL; prove
connection reuse has original role, no leaked ThreadLocal/identity/timeout.
Never acquire a fresh datasource connection for a collaborator or event.

### 6.2 Fixed SQL and scoping

All SQL uses indexed prepared parameters, explicit named columns (no `*`),
hardcoded schemas/roles and two constant owner-predicate alternatives. No
request identifier, order, column, WHERE fragment or callee interpolation.
Use UUID bind types and UTC timestamp binds. String concatenation is limited
to compile-time constant column lists and these two constant scope branches.

`SCOPE` is **not client SQL**; expand it to one of:

```sql
created_by_account_id = :account
AND owner_account_id = :account AND owner_organization_id IS NULL
```

or:

```sql
created_by_account_id = :account
AND owner_account_id IS NULL AND owner_organization_id = :organization
```

Use it on every customer task-id read/update, including cancellation and
replay result projection. The only exception is exact intrinsic stale-slot
housekeeping on fresh create, as explicitly constrained in §7.2. Re-read
current subject ownership against the same frozen owner.
Never authorize another organization member's task solely by org membership.

Exact query predicates/columns (bind labels below translate to `?`):

```sql
SELECT id,subject_id,number_hmac,status,verified_at,revision
FROM subject_number.caller_number_binding WHERE id=:binding;

SELECT id,owner_account_id,owner_organization_id,revision
FROM subject_number.business_subject WHERE id=:subject;

SELECT id,status FROM customer_iam.customer_account WHERE id=:account;
SELECT id,status FROM organization_access.organization WHERE id=:organization;
SELECT organization_id,account_id,role,status
FROM organization_access.organization_membership
WHERE organization_id=:organization AND account_id=:account AND status<>'REVOKED';

SELECT id,call_id,status FROM ivr.call_record
WHERE (caller_number_hmac=:hmac OR subject_id=:subject)
  AND status IN ('ACTIVE','UNKNOWN');

SELECT <TASK_COLUMNS> FROM ivr.outbound_call_task
WHERE created_by_account_id=:account AND idempotency_key=:key;

SELECT <TASK_COLUMNS> FROM ivr.outbound_call_task
WHERE task_id=:taskId AND <SCOPE>;

SELECT <TASK_COLUMNS> FROM ivr.outbound_call_task
WHERE (caller_number_hmac=:hmac OR subject_id=:subject)
  AND status IN ('PENDING','CLAIMED') ORDER BY id;

SELECT <TASK_COLUMNS> FROM ivr.outbound_call_task
WHERE id=:internalId AND task_id=:taskId AND <SCOPE> FOR UPDATE;
```

`TASK_COLUMNS` is the explicit V005 column sequence `id,task_id,
caller_binding_id,subject_id,owner_account_id,owner_organization_id,
created_by_account_id,caller_number_hmac,callee_ciphertext,callee_masked,
business_type,status,reason_code,ttl_seconds,expires_at,idempotency_key,
request_fingerprint,claimed_call_id,claimed_at,terminal_at,created_at,
updated_at,revision`, with exactly `cancel_idempotency_key,
cancel_request_fingerprint` appended when S3 adds V023. Never select arbitrary
task history or callee by mask; at most the requested identity/live candidates.

Subject owner seam SQL (only as subject_number_role, on same connection):

```sql
SELECT binding.id AS binding_id,binding.subject_id,binding.number_masked
FROM subject_number.caller_number_binding binding
JOIN subject_number.business_subject subject ON subject.id=binding.subject_id
WHERE binding.id=:binding AND binding.subject_id=:subject
  AND subject.owner_account_id IS NOT DISTINCT FROM :ownerAccount
  AND subject.owner_organization_id IS NOT DISTINCT FROM :ownerOrganization;
```

Create requires owned ACTIVE binding and non-null verified_at, ACTIVE
activation, and no ACTIVE/UNKNOWN call for caller OR subject. No risk-model
read, OPEN-risk error or call-blocking risk predicate is authorized. docs14
§§4.6/4.15 says OPEN is not itself an outbound-call ban; a Q24 call-blocking
policy needs separate approval. Otherwise eligible OPEN-risk bindings must
still create/replay. No new identity-profile SELECT/real-name gate is
invented. GET/cancel permit
revoked/retired binding or inactive activation while current task ownership
and workspace authority still hold: those operations must remain usable for
status/cancellation, not inherit create eligibility. Invalid/missing masked
display is503, never decrypted caller fallback.

## 7. Exact state machines and SQL mutation predicates

### 7.1 Create/replay

Within §6 acquisition order, collect/re-read the activation head at rank4 but
do not turn that early read into an early domain denial. After access locks,
evaluate current account/workspace → subject/binding ownership and ACTIVE
verified binding → ACTIVE activation → call exclusion → exact fingerprint →
account create key → slot/lifecycle decision. This is the §5 denial order;
lock acquisition order is not error precedence. Fingerprint is lowercase
SHA256 of canonical JSON with
**exactly** docs14 fields:

`businessType,calleeNumberNormalized,callerBindingId,callerNumberHmac,
createdByAccountId,ownerAccountId,ownerOrganizationId,subjectId`.

Canonical keys sorted by UTF-16 code units, UUID lowercase, absent owner
explicit null, exact EVIDENCE_CALL, normalized callee transient only; no
clientReference, key, channel, generated task ID, TTL/time/status/revision.
Use local deterministic canonical serializer for this closed object (reuse
order semantics' algorithm, not its foreign internal class). Do not persist
the canonical preimage or substitute a callee HMAC/mask/envelope into this
frozen field set.

- Key exists: require same workspace/frozen identity AND equal fingerprint.
  Otherwise409 conflict without exposing original task. Match returns200
  **that task**, any state; project expired PENDING effectively EXPIRED.
  No housekeeping, encryption seal, write, event or TTL renewal on replay.
- Fresh key: inspect all live rows for caller OR subject under the complete
  discovered-key lock set. No row → new201. Check expiry before treating a
  PENDING row as an incompatible live intent: a stale foreign slot must not
  block a fresh authorized create forever. An **unexpired** conflicting
  account/space/binding/subject/caller or any CLAIMED →409 TASK_CONFLICT,
  unless earlier competing call check produced CALL_IN_PROGRESS.
  Never disclose another row's task ID, mask, expiry or callee.
- Same-owner compatible PENDING: lock/re-read it. Fresh key and same
  fingerprint →409 even if metadata differs. First prove equality of all
  other fingerprint fields from the persisted row/authoritative binding:
  business type, binding ID, caller HMAC, subject, creator, both owner fields.
  Require a valid lowercase64 SHA256 stored fingerprint. With those seven
  fields equal, fingerprint equality proves the same normalized callee;
  inequality proves changed callee under the frozen hash contract. Compare
  neither masks nor ciphertext and never open the old envelope. Incompatible
  non-callee fields are409; malformed identity is503, not a decryption
  fallback. New key with
  changed canonical callee and same binding/subject/owner/business is explicit
  replacement. A metadata-only change cannot replace.
- Stale PENDING: explicit-request expiry as below, then create fresh201.
  Expiry is an intrinsic deadline convergence, not replacement authorization:
  all exact stale caller/subject candidates may converge under their already
  held caller/number/subject locks even across creators/spaces. Do not decrypt
  their historical callees. More than one unexpired candidate conflicts.
  A foreign unexpired slot never becomes replaceable because of this rule.
- `CALLER_NUMBER_HMAC` comes from the authoritative binding, never recomputed
  from untrusted input or assumed equal to session phone.

Insert all columns explicitly, including frozen30 and null claim/terminal/
cancel fields. SQL:

```sql
WITH decision AS MATERIALIZED (SELECT clock_timestamp() AS at)
INSERT INTO ivr.outbound_call_task
 (id,task_id,caller_binding_id,subject_id,owner_account_id,owner_organization_id,
  created_by_account_id,caller_number_hmac,callee_ciphertext,callee_masked,
  business_type,status,reason_code,ttl_seconds,expires_at,idempotency_key,
  request_fingerprint,claimed_call_id,claimed_at,terminal_at,created_at,
  updated_at,revision,cancel_idempotency_key,cancel_request_fingerprint)
SELECT :id,:taskId,:binding,:subject,:ownerAccount,:ownerOrganization,
 :account,:hmac,:envelope,:mask,'EVIDENCE_CALL','PENDING',NULL,30,
 decision.at+interval '30 seconds',:key,:fingerprint,NULL,NULL,NULL,
 decision.at,decision.at,1,NULL,NULL FROM decision
RETURNING <TASK_COLUMNS>;
```

Before S3 the two not-yet-existing cancel columns/NULL values are omitted.
Exactly one returned row required. New task mask/envelope are validated
before DML, with no external operations under locks. Transaction commits
before returning201/200. A committed response lost to the client is recovered
by original key+fingerprint; no automatic resend after uncertain commit.

Create `23505` mapping is restricted to exact structured constraint names
`uq_outbound_task_idempotency` and `uq_outbound_task_live_caller`. Roll back
the whole transaction, then classify with a fresh fully ordered decision
transaction that performs no mutation: matching account/key/fingerprint plus
current create eligibility may return200 original projection; changed identity
or occupied slot returns409 TASK_CONFLICT. Never retry INSERT/replace
automatically. Unknown uniqueness/check/FK errors are integrity503, not an
invented domain success or raw SQL response.

### 7.2 PostgreSQL-time expiry and replacement

All lifecycle comparisons use `clock_timestamp()` sampled **after** caller,
subject/access and task-row lock waits. No Java Clock/Instant.now/transaction
start `now()` for eligibility. At equality PENDING is expired. CLAIMED is
never expired because of the original deadline. GET samples database time
after its serialized read and returns effective `EXPIRED`/`TASK_EXPIRED` for
stale PENDING without DML, stable original expiry and no expiry event.

Fresh create or first cancel may materialize expiry of an exact eligible
PENDING task. Conditional housekeeping shown here is the **scoped cancel**
form:

```sql
WITH decision AS MATERIALIZED (SELECT clock_timestamp() AS at)
UPDATE ivr.outbound_call_task task
SET status='EXPIRED',reason_code='TASK_EXPIRED',terminal_at=decision.at,
    updated_at=decision.at,revision=task.revision+1
FROM decision
WHERE task.id=:internalId AND task.task_id=:taskId AND <SCOPE>
  AND task.caller_number_hmac=:hmac AND task.subject_id=:subject
  AND task.revision=:revision AND task.status='PENDING'
  AND task.expires_at<=decision.at
RETURNING <TASK_COLUMNS>;
```

Zero rows means no expiry was applied, not permission to pretend it was.
Re-read the already locked row and sample a fresh DB decision on the next
branch. Do not loop/resend on connection failure. A fresh create that later
fails rolls this housekeeping back. Expired cancel returns a typed409 result
**after committing only its expiry update**; do not throw inside a transaction
template and inadvertently roll that intended convergence back. It emits
no TASK_CANCELLED and stores no cancellation association. No TASK_EXPIRED
Outbox type is invented; no scheduler is introduced.

For **fresh create housekeeping only**, use the same SQL but omit `AND
<SCOPE>`, bind `id/task_id/caller_number_hmac/subject_id/revision` from each
exact discovered candidate, and require that candidate's caller/number/
subject keys are in the held sets. A customer cannot submit any of those
housekeeping identifiers. Rows are locked and expired in ascending internal
UUID. Current requester authorization/activation/call checks must already
have passed, and all identity/slot conflicts are decided before any expiry
DML. If any incompatible unexpired/CLAIMED task exists, return409 with **no
committed housekeeping**. At a final predicate crossing the deadline, re-read
the locked candidate and converge it, not a different row. All convergences,
new task and created/replacement facts share the one transaction; any later
denial/fault rolls them all back. No stale foreign task projection, mask or
callee is returned. This is not a generic cross-account update API.

Replacement final predicate (after all eligibility/identity checks):

```sql
WITH decision AS MATERIALIZED (SELECT clock_timestamp() AS at)
UPDATE ivr.outbound_call_task task
SET status='REPLACED',reason_code='TASK_REPLACED',terminal_at=decision.at,
    updated_at=decision.at,revision=task.revision+1
FROM decision
WHERE task.id=:oldId AND task.task_id=:oldTaskId AND <SCOPE>
  AND task.caller_binding_id=:binding AND task.subject_id=:subject
  AND task.caller_number_hmac=:hmac AND task.business_type='EVIDENCE_CALL'
  AND task.status='PENDING' AND task.expires_at>decision.at
  AND task.revision=:revision
RETURNING <TASK_COLUMNS>;
```

Exactly one row is the only replacement win. Zero due to expiry is re-read
under held locks and takes the expiry/new-create branch, **not** replacement;
other zero-row state is409 conflict. After old termination insert new PENDING
using the database decision time returned as old terminal_at, new frozen
expiry that time+30, new UUID/key/fingerprint, then append old TASK_REPLACED
and new TASK_CREATED. The exact insert SQL is §7.1 with only its first CTE
replaced by `WITH decision AS MATERIALIZED (SELECT ?::timestamptz AS at)`,
binding returned old terminal_at. Do not sample another timestamp per field
or start replacement TTL from an application clock.
This entire transaction is one atomic replacement; never upsert the old
row, clear CLAIMED, renew a deadline or release the lock
between termination and insertion. Any insert/event/commit failure rolls
all effects back (uncertain commit reported503 until durable retry).

### 7.3 Durable cancel: precedence, query and atomic update

Cancel namespace is **`(created_by_account_id,cancel_idempotency_key)`**;
create namespace is separate existing `(created_by_account_id,idempotency_key)`.
The same textual key may be used once in each namespace. Cancel action
fingerprint is lowercase SHA256 of canonical JSON with exact fields
`action="CANCEL",taskId,createdByAccountId,ownerAccountId,
ownerOrganizationId,clientReference`; nullable owner and omitted reference
represented by JSON null; taskId is exact persisted opaque ID. No status,
revision, time, reason, generated result ID, original create key or envelope.

After current access checks and scoped task row lock, query (nonlocking,
unique-index backed; do not lock another caller's task out of order):

```sql
SELECT id,task_id,cancel_request_fingerprint
FROM ivr.outbound_call_task
WHERE created_by_account_id=:account AND cancel_idempotency_key=:key;
```

Evaluate this order, including on expired/CLAIMED/terminal rows:

1. Target missing/foreign404 first; never use a reused key to disclose that
   some foreign target or stored cancellation exists.
2. Key associated with a different task →409 TASK_CONFLICT. Target has a
   stored cancel pair but **key or fingerprint differs** →409 TASK_CONFLICT.
   This remains conflict even though target is CANCELLED/non-PENDING and
   even when that changed key has no other row. Do not collapse into
   NOT_CANCELLABLE or return200 for arbitrary CANCELLED tasks.
3. Both target pair and key lookup match exact task/key/fingerprint →200
   original CANCELLED projection, using persisted status/reason/terminal time
   and frozen task/expiry, fresh serverTime. No update, event append or TTL
   renewal. Pair on a non-CANCELLED row or contradictory lookup is integrity503.
4. No stored pair: CLAIMED/REPLACED/EXPIRED/REJECTED/COMPLETED/FAILED or
   legacy CANCELLED/null →409 OUTBOUND_TASK_NOT_CANCELLABLE, zero association
   writes. Never claim an unrelated legacy cancellation as this request's.
5. No stored pair, PENDING: final database-time conditional update below.
   Expired PENDING converges as §7.2 then returns NOT_CANCELLABLE; deadline
   equality is never cancellable. An incompatible key association still wins
   precedence before this expiry housekeeping; conflict does not mutate.
6. Only an update returning exactly one row permits append TASK_CANCELLED
   and200 after commit. Zero row → authoritative re-read under held locks,
   reapply steps2–5 once; no success inferred from zero affected rows.

```sql
WITH decision AS MATERIALIZED (SELECT clock_timestamp() AS at)
UPDATE ivr.outbound_call_task task
SET status='CANCELLED',reason_code='TASK_CANCELLED',terminal_at=decision.at,
    updated_at=decision.at,revision=task.revision+1,
    cancel_idempotency_key=:key,cancel_request_fingerprint=:fingerprint
FROM decision
WHERE task.id=:internalId AND task.task_id=:taskId AND <SCOPE>
  AND task.caller_number_hmac=:hmac AND task.subject_id=:subject
  AND task.status='PENDING' AND task.expires_at>decision.at
  AND task.revision=:revision
  AND task.cancel_idempotency_key IS NULL
  AND task.cancel_request_fingerprint IS NULL
RETURNING <TASK_COLUMNS>;
```

Caller advisory serializes same-task cancel/cancel, cancel/replace and
cooperating claim writers; row status/revision/deadline predicates are the
backstop. Distinct callers using the same account cancellation key can race
outside that advisory: the new partial unique index is the arbiter. A
`23505` specifically naming `uq_outbound_task_cancel_idempotency` rolls the
**whole transaction back**, then returns sanitized409 TASK_CONFLICT; no
catch-and-continue in an aborted PostgreSQL transaction. Matching same-task
replay normally never reaches this exception because caller lock serialized
it. A defensive classification re-read, if needed, is a fresh transaction
with the complete lock/access order and **read/decision only**, not a resend.

Do not store cancellation response JSON, task/key aliases, extra fingerprint
metadata, an audit association, new platform row, Outbox identity extension,
reason-code encoding of keys, or in-memory replay cache. The authorized two
columns plus immutable terminal task projection fully determine replay;
no further user schema decision is needed.

### 7.4 Outbox exact identities and payloads

Call existing prepared
`SELECT platform.outbox_append('IVR_EVENT',?,'OUTBOUND_CALL_TASK',?, ?,?::jsonb,NULL,?)`
as ivr_role on the same connection after all DML. Aggregate UUID is the
persisted task internal id (§2.1); never hash the request to invent an ID.
For TASK_REPLACED it is **oldTask.id**, not newTask.id: this fact records
the old aggregate's REPLACED transition, and payload taskId/dedupe anchor
are oldTask.task_id. The subsequent TASK_CREATED belongs to newTask.id.
Exact append arguments are domain=`IVR_EVENT`, dedupe=table key,
aggregateType=`OUTBOUND_CALL_TASK`, aggregateId=oldTask.id for REPLACED (the
target task.id for CREATED/CANCELLED), eventType=table event,
payload=table canonical JSON, payloadCiphertext=SQL NULL, payloadSha256=hash.
REPLACED `taskId=oldTask.task_id`, `newTaskId=newTask.task_id`, subject and
both owner fields from oldTask, `reasonCode=TASK_REPLACED`, and
`terminalAt=oldTask.terminal_at` returned by the winning update. Assert this
with distinct old/new internal UUIDs **and distinct opaque protocol IDs**;
no parsing of legacy IDs, swapping aggregates, or extra payload key.
Payloads include explicit null owner counterpart, UTC stored instants and
only these docs14 §10.17 fields:

| Event | Dedupe key | Exact canonical redacted payload |
| --- | --- | --- |
| TASK_CREATED | `outbound_task:<task_id>:created` | `taskId,callerBindingId,subjectId,ownerAccountId,ownerOrganizationId,createdByAccountId,businessType,expiresAt,createdAt` |
| TASK_REPLACED | `outbound_task:<old_task_id>:replaced:<new_task_id>` | `taskId,newTaskId,subjectId,ownerAccountId,ownerOrganizationId,reasonCode,terminalAt` |
| TASK_CANCELLED | `outbound_task:<task_id>:cancelled` | `taskId,subjectId,ownerAccountId,ownerOrganizationId,reasonCode,terminalAt` |

`payload_sha256` is SHA256 of canonical JSON of **that exact payload**; key
sorting/null/UUID rules equal §7.1. No request key/fingerprint/clientReference,
phone/mask/envelope/HMAC/revision/result is added. On replay skip append
entirely; if the existing function sees same domain/key/hash it is idempotent,
different hash is OUTBOX_DEDUPE_CONFLICT → transaction rollback and409
TASK_CONFLICT. No ad hoc platform table read/write grant or SECURITY DEFINER
escape hatch. Fault after any DML/event returns no partial success.

## 8. Three behavioral implementation/review gates

All slices include their vertical HTTP→trusted facade→owner→SQL→tests and
necessary exact CI enrollment; none is a controller/service/repository split.

1. **S1 — Authorized create and frozen explicit read.** Implement two routes,
   trusted account/workspace/binding/activation/call checks, owner seams,
   qualified opt-in configuration, strict normalization/D06 fail closure,
   exact first create/TASK_CREATED, restart-safe same-key replay, explicit
   GET and effective expiry. No replacement success yet (compatible occupied
   slot conflicts), no cancellation route before S3. Gate independently
   because this is the first exposed privacy/authority/transaction boundary;
   masked-only and create replay must be proven before adding state changes
   to an existing task. S1's deliberate incomplete surface is not PA50
   completion and must not be released as all three operations.
2. **S2 — Serialized replacement and request-local expiry.** Enable changed-
   callee replacement through the same POST; converge exact stale PENDING
   on fresh create, preserve same-key read-only replay; prove caller/subject
   exclusion, ACTIVE/UNKNOWN call races, CLAIMED non-replacement and atomic
   old/new/events under rollback. Separate gate because this is a
   multi-aggregate-effect transaction that can destroy the prior usable slot
   if incorrect; S1's insert-only/replay evidence cannot prove it.
3. **S3 — Durable conditional cancellation and whole-goal evidence.** Add
   exact V023 and provisioning/resource/ACL guard deltas, third route,
   key/fingerprint precedence, cancellation and expiry convergence, replay
   after restart/response loss, cancel/claim/replace/cross-task-key races and
   fault recovery. Separate gate because this is the explicitly renewed
   schema authority and durable-action invariant, requiring its own SQL/ACL
   review, upgrade proof and full three-route contract evidence. Run the
   complete validation set, not a selection substituted for full checks.

No fourth slice, schema-only slice or generic preparatory framework. Each
slice enters implementation and independent review only after the preceding
required acceptance. This turn **stops before fresh plan re-review**.

## 9. Exact future file allowlist

No directory glob authorizes edits. Paths are repository-relative. New
production files (25 total; introduced S1, evolved only as specified in S2/S3):

```text
backend/src/main/java/com/onecall/core/customer_iam/internal/application/CustomerOutboundCallTaskApplicationService.java
backend/src/main/java/com/onecall/core/customer_iam/internal/web/CustomerOutboundCallTasksController.java
backend/src/main/java/com/onecall/core/customer_iam/internal/web/CustomerOutboundCallTaskJsonBinder.java
backend/src/main/java/com/onecall/core/customer_iam/internal/web/CustomerOutboundCallTaskDtos.java
backend/src/main/java/com/onecall/core/ivr/customeroutboundtask/package-info.java
backend/src/main/java/com/onecall/core/ivr/customeroutboundtask/CustomerOutboundCallTaskService.java
backend/src/main/java/com/onecall/core/ivr/customeroutboundtask/OutboundCallTaskException.java
backend/src/main/java/com/onecall/core/ivr/internal/customeroutboundtask/DefaultCustomerOutboundCallTaskService.java
backend/src/main/java/com/onecall/core/ivr/internal/customeroutboundtask/OutboundCallTaskRepository.java
backend/src/main/java/com/onecall/core/ivr/internal/customeroutboundtask/JooqOutboundCallTaskRepository.java
backend/src/main/java/com/onecall/core/ivr/internal/customeroutboundtask/OutboundCallTaskSemantics.java
backend/src/main/java/com/onecall/core/ivr/internal/customeroutboundtask/OutboundTaskPhoneCipher.java
backend/src/main/java/com/onecall/core/ivr/internal/customeroutboundtask/OutboundTaskProviderResult.java
backend/src/main/java/com/onecall/core/ivr/internal/customeroutboundtask/OutboundTaskUnavailableProviders.java
backend/src/main/java/com/onecall/core/ivr/internal/customeroutboundtask/OutboundTaskPersistenceProperties.java
backend/src/main/java/com/onecall/core/ivr/internal/customeroutboundtask/OutboundTaskPersistenceConfiguration.java
backend/src/main/java/com/onecall/core/ivr/internal/customeroutboundtask/OutboundTaskDisplaySettings.java
backend/src/main/java/com/onecall/core/subject_number/outboundtaskdisplay/package-info.java
backend/src/main/java/com/onecall/core/subject_number/outboundtaskdisplay/OutboundTaskBindingDisplay.java
backend/src/main/java/com/onecall/core/subject_number/internal/outboundtaskdisplay/DefaultOutboundTaskBindingDisplay.java
backend/src/main/java/com/onecall/core/subject_number/internal/outboundtaskdisplay/OutboundTaskBindingDisplayConfiguration.java
backend/src/main/java/com/onecall/core/activation_consent/outboundtasklock/package-info.java
backend/src/main/java/com/onecall/core/activation_consent/outboundtasklock/OutboundTaskActivationLock.java
backend/src/main/java/com/onecall/core/activation_consent/internal/outboundtasklock/DefaultOutboundTaskActivationLock.java
backend/src/main/java/com/onecall/core/activation_consent/internal/outboundtasklock/OutboundTaskActivationLockConfiguration.java
```

Existing production files (6; only narrow dependency/wiring/filter/Problem
dispatch deltas, no other operations' behavior change):

```text
backend/src/main/java/com/onecall/core/customer_iam/package-info.java
backend/src/main/java/com/onecall/core/customer_iam/internal/web/CustomerWebConfiguration.java
backend/src/main/java/com/onecall/core/customer_iam/internal/web/CustomerBoundaryFilter.java
backend/src/main/java/com/onecall/core/customer_iam/internal/web/CustomerProblemWriter.java
backend/src/main/java/com/onecall/core/ivr/package-info.java
backend/ops/postgresql/pa25-runtime-identities.sql
```

New tests/support (13; package/class identities in §10):

```text
backend/src/test/java/com/onecall/core/ivr/internal/customeroutboundtask/OutboundCallTaskSemanticsTests.java
backend/src/test/java/com/onecall/core/ivr/internal/customeroutboundtask/CustomerOutboundCallTaskServiceTests.java
backend/src/test/java/com/onecall/core/ivr/internal/customeroutboundtask/JooqOutboundCallTaskRepositoryTests.java
backend/src/test/java/com/onecall/archtests/CustomerOutboundCallTasksWebTests.java
backend/src/test/java/com/onecall/archtests/CustomerOutboundCallTaskConfigurationTests.java
backend/src/test/java/com/onecall/archtests/architecture/CustomerOutboundCallTaskBoundaryTests.java
backend/src/test/java/com/onecall/core/subject_number/internal/outboundtaskdisplay/OutboundTaskBindingDisplayTests.java
backend/src/test/java/com/onecall/core/activation_consent/internal/outboundtasklock/OutboundTaskActivationLockTests.java
backend/src/test/java/com/onecall/archtests/container/CustomerOutboundCallTaskFixture.java
backend/src/test/java/com/onecall/archtests/container/CustomerOutboundCallTasksIT.java
backend/src/test/java/com/onecall/archtests/container/CustomerOutboundCallTaskConcurrencyIT.java
backend/src/test/java/com/onecall/archtests/container/CustomerOutboundCallTaskCancellationIT.java
backend/src/test/java/com/onecall/archtests/container/OutboundTaskCancelIdentitySchemaIT.java
```

Existing tests allowed **only** oracle/inventory/history/inverse/import/strict
route enumeration maintenance, keeping every existing test identity and
assertion intent. Exactly66 existing paths below (original58 plus7 fix2
additions plus1 fix4 addition), set-equal to §10.4's66 rows with no duplicates/missing/extra
paths. No unrelated business/test fix is authorized:

```text
backend/src/test/java/com/onecall/archtests/architecture/CustomerApiBoundaryTests.java
backend/src/test/java/com/onecall/archtests/architecture/ModuleBoundaryTests.java
backend/src/test/java/com/onecall/archtests/architecture/CustomerSubjectClaimBoundaryTests.java
backend/src/test/java/com/onecall/archtests/architecture/CustomerSubjectActivationBoundaryTests.java
backend/src/test/java/com/onecall/archtests/architecture/CustomerEvidenceBoundaryTests.java
backend/src/test/java/com/onecall/archtests/architecture/SharingQueryBoundaryTests.java
backend/src/test/java/com/onecall/archtests/architecture/CustomerOrderReadBoundaryTests.java
backend/src/test/java/com/onecall/archtests/architecture/CustomerCatalogOfferReadAclBoundaryTests.java
backend/src/test/java/com/onecall/archtests/architecture/OperationsActivationReadBoundaryTests.java
backend/src/test/java/com/onecall/archtests/architecture/OperationsIvrSessionReadBoundaryTests.java
backend/src/test/java/com/onecall/archtests/architecture/EvidenceRoleIvrAssociationAclBoundaryTests.java
backend/src/test/java/com/onecall/archtests/architecture/OperationsOrderReadBoundaryTests.java
backend/src/test/java/com/onecall/archtests/architecture/OperationsTrialPolicyWriteBoundaryTests.java
backend/src/test/java/com/onecall/archtests/architecture/CustomerBusinessNumberBoundaryTests.java
backend/src/test/java/com/onecall/archtests/architecture/CustomerSubjectDetailBoundaryTests.java
backend/src/test/java/com/onecall/archtests/architecture/CustomerOrderCreationBoundaryTests.java
backend/src/test/java/com/onecall/archtests/architecture/OperationsLifecycleBoundaryTests.java
backend/src/test/java/com/onecall/archtests/architecture/CustomerCatalogOfferBoundaryTests.java
backend/src/test/java/com/onecall/archtests/architecture/OperationsCatalogDraftBoundaryTests.java
backend/src/test/java/com/onecall/archtests/architecture/OperationsCatalogVersionBoundaryTests.java
backend/src/test/java/com/onecall/archtests/architecture/OperationsAuditReadBoundaryTests.java
backend/src/test/java/com/onecall/archtests/architecture/OperationsTrialPolicyReadBoundaryTests.java
backend/src/test/java/com/onecall/archtests/container/CustomerBusinessNumbersFixture.java
backend/src/test/java/com/onecall/archtests/container/PostgresContainerIT.java
backend/src/test/java/com/onecall/archtests/container/ProductionDatabaseIdentityProvisioningIT.java
backend/src/test/java/com/onecall/archtests/container/DatabaseRuntimeAclRbacHardeningIT.java
backend/src/test/java/com/onecall/archtests/container/CustomerCatalogOfferReadPrivilegesIT.java
backend/src/test/java/com/onecall/archtests/container/OperationsActivationReadsIT.java
backend/src/test/java/com/onecall/archtests/container/OperationsIvrSessionReadsIT.java
backend/src/test/java/com/onecall/archtests/container/OperationsCatalogVersionRoleLeastPrivilegeIT.java
backend/src/test/java/com/onecall/archtests/container/OperationsTrialPolicyDraftSchemaIT.java
backend/src/test/java/com/onecall/archtests/container/OperationsAuditAccessEventRoleLeastPrivilegeIT.java
backend/src/test/java/com/onecall/archtests/container/OperationsAuditReadRoleLeastPrivilegeIT.java
backend/src/test/java/com/onecall/archtests/container/OperationsCatalogProductReadRoleLeastPrivilegeIT.java
backend/src/test/java/com/onecall/archtests/container/OperationsOrderReadRoleLeastPrivilegeIT.java
backend/src/test/java/com/onecall/archtests/container/OperationsTrialPolicyReadRoleLeastPrivilegeIT.java
backend/src/test/java/com/onecall/archtests/container/EvidenceRoleIvrAssociationAclIT.java
backend/src/test/java/com/onecall/archtests/container/CustomerMeFixture.java
backend/src/test/java/com/onecall/archtests/container/CustomerCatalogOffersFixture.java
backend/src/test/java/com/onecall/archtests/container/CustomerSubjectClaimsIT.java
backend/src/test/java/com/onecall/archtests/container/CustomerBusinessNumberReadPrivilegeIT.java
backend/src/test/java/com/onecall/archtests/container/OperationsTrialPolicyReadFixture.java
backend/src/test/java/com/onecall/archtests/container/CustomerSubjectActivationFixture.java
backend/src/test/java/com/onecall/archtests/container/CustomerOrderReadPrivilegesIT.java
backend/src/test/java/com/onecall/archtests/container/SharingQueryFixture.java
backend/src/test/java/com/onecall/archtests/container/SharingQueryServiceIT.java
backend/src/test/java/com/onecall/archtests/container/SharingRoleLeastPrivilegeIT.java
backend/src/test/java/com/onecall/archtests/container/SharingAdmissionRoleLeastPrivilegeIT.java
backend/src/test/java/com/onecall/archtests/container/PublicShareAdmissionIT.java
backend/src/test/java/com/onecall/archtests/container/EvidenceMediaReadIT.java
backend/src/test/java/com/onecall/archtests/container/EvidenceMediaReadRoleLeastPrivilegeIT.java
backend/src/test/java/com/onecall/archtests/container/SubjectClaimRoleLeastPrivilegeIT.java
backend/src/test/java/com/onecall/archtests/container/CustomerEvidenceReadPrivilegeIT.java
backend/src/test/java/com/onecall/archtests/container/CustomerSubjectDetailReadPrivilegeIT.java
backend/src/test/java/com/onecall/archtests/container/CustomerOrderRoleLeastPrivilegeIT.java
backend/src/test/java/com/onecall/archtests/container/CustomerSubjectsIT.java
backend/src/test/java/com/onecall/archtests/container/CustomerEvidenceIT.java
backend/src/test/java/com/onecall/archtests/container/CustomerCatalogOffersIT.java
backend/src/test/java/com/onecall/archtests/container/CustomerBusinessNumbersIT.java
backend/src/test/java/com/onecall/archtests/container/ActivationCommandRoleLeastPrivilegeIT.java
backend/src/test/java/com/onecall/archtests/container/OperationsActivationReadRoleLeastPrivilegeIT.java
backend/src/test/java/com/onecall/archtests/container/OperationsCatalogDraftRoleLeastPrivilegeIT.java
backend/src/test/java/com/onecall/archtests/container/OperationsSubjectReadsIT.java
backend/src/test/java/com/onecall/archtests/container/OperationsSubjectReadRoleLeastPrivilegeIT.java
backend/src/test/java/com/onecall/archtests/container/CustomerOrdersReadIT.java
backend/src/test/java/com/onecall/archtests/container/OperationsCatalogDraftLifecycleIT.java
```

Migration/CI/build/documentation future maintenance, no dependency addition:

```text
backend/src/main/resources/db/migration/V023__outbound_task_cancel_identity.sql
backend/pom.xml
.github/workflows/ci.yml
.github/scripts/ci_validation.py
.github/scripts/test_ci_validation.py
backend/README.md
docs/operations/pa25-production-database-identity-provisioning-runbook.md
docs/gateflow/pa50-customer-outbound-call-task-foundation-plan.md
```

Explicit exclusions: V001–V022, OpenAPI YAML/checker/fixtures/client files,
docs12/13/14/15/17, Control, all other source/resources, wrappers, dependency
versions, shared/prototype/protocol/security/deployment/acceptance model
files and historical review artifacts. A necessary unlisted file/contract
change is a scope issue for the Controller, not permission to edit broadly.

## 10. Exact tests, cases and inventory deltas

All names below are ordinary `@Test void name()` with no parameters,
parameterization, conditional skip, nested suite or dynamic count. The
prefix S1/S2/S3 in these lists is the slice allocation, **not** part of the
Java method name. Package identity is derived exactly from §9's test path.
Each method includes the stated positive and negative subcases; loops may
cover finite edge sets but must not hide missing assertions.

### 10.1 Eight new Surefire classes, eight methods each (+64)

**OutboundCallTaskSemanticsTests** — G3/G4/G5/G8:

- S1 `normalizesOnlyApprovedAsciiSeparatorsWithoutCountryInference` — canonical
  equivalent presentations, optional plus, six/fifteen-digit boundaries.
- S1 `rejectsUndialableSyntaxUnicodeControlsAndOverlongCallee` — invalid set §4.3.
- S1 `masksEveryMiddleDigitWithoutUsingMaskAsIdentity` — colliding masks remain distinct.
- S1 `creationFingerprintHasExactlyFrozenSemanticFields` — exact golden JSON/hash,
  owner nulls, no key/clientReference/time/TTL; metadata-only replay equality.
- S1 `rejectsMalformedWrongPurposeAndNonRoundtrippingCipherResults` — envelope,
  base64, key_ref delimiter, missing/duplicate/throw/null provider, D06 mismatch.
- S1 `projectsEffectiveExpiryAtEqualityButNeverExpiresClaimed` — DB time supplied.
- S2 `changedCalleeButNotChangedMetadataExpressesReplacement` — fingerprint proof
  with seven other fields equal; colliding masks, no persisted-envelope open.
- S3 `cancellationFingerprintDistinguishesReferenceAndOmitsMutableState` — golden
  field set/hash, omission→canonical null, explicit input null rejected by binder.

**CustomerOutboundCallTaskServiceTests** — G1/G4/G5/G6/G8/G9:

- S1 `createsOnePendingTaskAndOneCreatedFactAfterAuthorityChecks`.
- S1 `checksActivationAndCompetingCallBeforeCreateReplay` — strict invocation order.
- S1 `replaysOriginalIdentityWithoutRenewalWriteOrSecondSeal` — terminal/stale too;
  assert zero open calls and eligible OPEN-risk case is not rejected.
- S1 `concealsForeignTaskAndNeverFallsBackToLatest` — absent/foreign/creator mismatch.
- S2 `replacesOnlyCompatiblePendingSlotWithTwoAtomicFacts` — no CLAIMED overwrite.
- S2 `expiresStalePendingOnlyForFreshExplicitRequest` — replay/GET zero writes.
- S3 `resolvesCancelIdentityBeforeNonPendingClassification` — full §7.3 table.
- S3 `returnsExpectedExpiryDenialAfterCommitAndNeverResendsAmbiguousMutation`.

**JooqOutboundCallTaskRepositoryTests** — G2/G4/G8/G9:

- S1 `usesPreparedExactScopeQueriesAndNoCallerSuppliedSql`.
- S1 `takesFrozenCallerNumberSubjectAccessTaskOutboxLockOrder`.
- S1 `verifiesSameConnectionPidTransactionAndLiteralRoleRestoration`.
- S1 `usesPostLockPostgresTimeAndFrozenThirtySecondInsert`.
- S2 `requiresExactlyOneUnexpiredRevisionMatchedReplacementRow`.
- S2 `rollsBackBeforeClassifyingUniqueConstraintFailure` — no aborted-tx reuse.
- S3 `conditionsCancellationOnScopeRevisionDeadlineAndNullPair`.
- S3 `mapsCancelUniqueRaceWithoutContinuingAbortedTransaction`.

**CustomerOutboundCallTasksWebTests** — G1/G3/G7/G8:

- S1 `exposesOnlyExactCreateAndExplicitGetRoutes` — status201/200/404; all §5
  route-table positives/negatives, 1/64/65 ASCII boundaries, explicit dot
  exclusion and raw-URI equality mismatch defenses. Safe opaque
  `legacy-task-id` and lowercase UUID pass admission without UUID-only parsing;
  percent/semicolon/encoded-slash/non-ASCII/dot variants never reach service.
  Direct-filter raw cases and unnormalized embedded HTTP cases are distinct
  evidence; no client-side URI normalization is counted as a server404.
- S1 `authenticatesBeforeBindingAndRejectsSpoofedAuthority` — §5 step1 first:
  invalid taskId with missing/invalid/valid bearer or unavailable verifier404,
  zero authentication/service calls. Only admitted routes apply safe401/503
  before body/header/semantic validation; invalid-ID+query404 vs admitted-ID
  invalid-bearer+query401 and valid-bearer+query422. No authority spoofing.
- S1 `enforcesClosedTaskDtosAndNonNullableOptionalMetadata` — all bad JSON/types/keys;
  §§2.1/5 metadata edge table, whitespace/non-BMP bounds, task-only query422.
- S1 `acceptsOneToFiveHundredTwelveCharacterTaskKeysOnly` — duplicate/missing/513,
  UTF-8, NUL; other operations retain128/475.
- S2 `returnsReplacement201AndEquivalentFreshKey409` — exact codes/projection.
- S3 `exposesOnlyExactCancellationRouteAndRequiresObjectBody` — same §5 raw-ID
  table and pre-auth404 as GET, including missing/invalid bearer plus bad key,
  query or absent/malformed body; admitted route retains existing body/key
  policy. Safe legacy opaque ID is not parsed as UUID.
- S3 `mapsCancellationReplayConflictAndNotCancellableWithoutLeakage`.
- S3 `keepsAllTaskProblemsAndHeadersWithinFrozenOperationSets` — 401/403/404/409/
  422/429/503/500, unique trace/no-store/no bearer/key/body/SQL/phone leakage.

**CustomerOutboundCallTaskConfigurationTests** — G2/G3/G9:

- S1 `keepsDefaultApplicationNonWebAndWithoutOutboundTaskPool`.
- S1 `keepsWebOnlyRoutesLazyAndUnavailableWithoutPersistence`.
- S1 `requiresExplicitOptInAndExternalQualifiedRuntimeCredentials` — exact-three
  startup success; missing/partial/duplicate/conflicting credentials fail;
  extra/missing/direct/transitive SET, owner/admin membership and Operations
  login fail before readiness; never default-pool fallback.
- S1 `bindsTemplatesAndOwnerSeamsToSameQualifiedDataSource`.
- S1 `failsClosedForMissingDuplicateOrThrowingPhoneCipher`.
- S1 `rejectsUntrustedMissingRawOrMalformedAccessDisplay`.
- S3 `rejectsWrongManagerPropagationReadOnlyAndWitnessConfiguration`.
- S3 `neverCreatesOwnerEscalationOrAdditionalRuntimeRole` — no production
  CREATE/GRANT/REVOKE repair; test-only login absent from main/JAR/PA25 script.

**CustomerOutboundCallTaskBoundaryTests** — G1–G9:

- S1 `publishesOnlyThreeNarrowOwnerInterfacesWithoutModuleCycle` — S1 two routes,
  eventual interface method count grows only at S3; exact18 module edges.
- S1 `pinsPrePa50ProductionResourceManifestAndRejectsInverseTamper` — helper below.
- S1 `keepsControllersFreeOfSqlCryptoAndForeignInternalImports` — exact62 customer files.
- S1 `enrollsExactSourceCiPomAndXmlIdentityContract` — stage counts below;
  §9/§10.4 exact66 existing-path registry and per-site C/J/E probes, including
  SharingQueryBoundaryTests' single append and unchanged sharing assertions.
- S2 `forbidsCallEvidenceReservationSchedulerAndProviderNetworkWrites`.
- S3 `pinsMinimalV023ChecksGuardIndexGrantAndImmutablePredecessors`.
- S3 `keepsFrozenOpenApiAndExactOutboxPayloadRegistryUnchanged`.
- S3 `rejectsProvisioningHistoryAclAndTriggerEnrollmentDrift`.

**OutboundTaskBindingDisplayTests** — G1/G2/G3/G7:

- S1 `readsOnlyExactBindingSubjectAndFrozenOwnerMask`.
- S1 `usesSubjectOwnerRoleOnEnlistedConnectionOnly`.
- S1 `requiresMandatoryTransactionAndMatchingWitness`.
- S1 `restoresIvrRoleAfterSuccessfulDisplayRead`.
- S1 `failsClosedOnMissingBlankOrMalformedStoredMask`.
- S1 `neverReturnsCallerPlaintextCiphertextOrLookupHmac`.
- S2 `holdsNoAdditionalLockAfterTaskMutationStarts`.
- S3 `marksRollbackOnRestorationOrConnectionWitnessFailure`.

**OutboundTaskActivationLockTests** — G1/G2/G5:

- S1 `locksOnlyExactServiceActivationThroughOwnerRole`.
- S1 `returnsMissingHeadWithoutInsertUnderHeldSubjectAdvisory`.
- S1 `requiresMandatorySameManagerAndConnectionWitness`.
- S1 `restoresIvrRoleAfterActiveAndInactiveHeadRead`.
- S1 `neverWritesConsentActivationTrialOrEntitlementFacts`.
- S1 `rejectsForeignDirectLockAndWrongRoleWitness`.
- S2 `takesActivationBeforeAccessAndTaskRowLocks`.
- S3 `marksRollbackWhenOwnerRoleRestorationFails`.

### 10.2 Four PostgreSQL16 IT classes, twelve methods each (+48)

Fixture extends/reuses customer-number fixture behavior, not its runtime
authority. Provision baseline via current PA25. **Only in the new
CustomerOutboundCallTaskFixture**, use admin setup to CREATE one disposable
LOGIN with NOINHERIT, NOSUPERUSER, NOCREATEDB, NOCREATEROLE, NOREPLICATION,
NOBYPASSRLS and an in-memory password, then GRANT exactly the three existing
runtime roles WITH ADMIN FALSE, INHERIT FALSE, SET TRUE. No object ownership,
direct application ACL or other membership. Production repositories use this
qualified test credential, not Operations. Test role names/passwords are not
in main resources/JAR, migration or PA25 SQL. Apply/check PA25 baseline before
test-only provisioning; assert its seven-login/twelve-edge historical graph
unchanged, then snapshot/assert only this fixture's explicit additional LOGIN
and three edges. Never run shared PA25 graph assertions against a contaminated
test cluster. Negative cases mutate only this disposable graph and restore it
in finally or discard the container; transitive-edge cases may create only
disposable test NOLOGIN intermediates, never a repository/production role.
Admin is setup/assertion/competing-writer
only. Requests must not succeed as fixture_admin/owner. Test-only
cipher is authenticated deterministic-or-real AES-GCM with purpose assertions;
never shipped in main resources/JAR. Disposable containers are PostgreSQL16;
Docker unavailable is build failure, never skip/pass.

All addressable legacy-task fixtures use safe opaque `legacy-task-id` (or
another distinct §2.1-conforming value), not UUID-only IDs or a broader
Unicode scalar assumption. Separately, admin setup may insert V005-valid
out-of-transport IDs such as `legacy task`, `legacy;task`, `legacy%task`,
`旧任务`, `.` and `..` to prove the fail-closed compatibility boundary.
Snapshot their exact IDs/rows/revisions/Outbox counts: GET/cancel cannot
address them through raw/encoded/normalized aliases, cannot fall back to a
latest/safe task, and must not rewrite/backfill them. This is not a new DB
constraint, migration or requirement to reject their storage. Wire negatives
use §5's transportable variants; direct-filter tests cover raw cases that the
HTTP client cannot send unchanged. Subcases remain within the named methods
below; no added @Test/class, method rename or inventory delta.

**CustomerOutboundCallTasksIT** — G1/G3/G4/G5/G6/G7/G9:

- S1 `createsPersonalTaskWithExactFrozenTtlAndCreatedOutbox`.
- S1 `createsOrganizationTaskOnlyWithCurrentMemberAndOwnedBinding`.
- S1 `rejectsRevokedBindingAndInactiveActivationButAllowsOpenRiskBeforeReplay`
  — revoked/not-owned binding403, activation403 ACTIVATION_NOT_ACTIVE; actual
  OPEN-risk fixture still creates/replays. Assert no production risk-table SQL.
- S1 `rejectsActiveAndUnknownCallForCallerOrSubjectBeforeReplay`.
- S1 `replaysSameKeyAfterRestartWithNoTaskOrOutboxMutation`.
- S1 `rejectsChangedFingerprintAndConcealsOtherWorkspaceCreateIdentity`.
- S1 `readsOnlyExplicitCreatorWorkspaceTaskIncludingLegacyOpaqueId` — authorized
  GET200 of exact `legacy-task-id` with distinct internal UUID; absent/foreign
  creator/workspace404, no UUID parsing or latest-task fallback. Exercise §5
  percent/semicolon/encoded-slash/non-ASCII/dot-segment wire variants with
  missing/invalid/valid bearer: boundary404, not401/422, before verifier/task
  lookup, no cipher call/write/event. For safe admitted ID, missing/invalid
  bearer401 and valid query422 remain unchanged. Assert out-of-transport
  stored fixtures remain byte-exact and no safe task is returned as an alias.
- S1 `projectsOverduePendingAtEqualityWithoutWriteOrClaimedExpiry`.
- S2 `replacesChangedCalleeWithExactOldAndNewOutboxPayloads` — §7.4 old UUID
  REPLACED/new UUID CREATED mapping, legacy opaque ID, zero persisted opens.
- S2 `rejectsEquivalentFreshKeyAndForeignOrClaimedReplacement`.
- S2 `expiresStalePendingInsideFreshCreateWithoutExpiryEvent` — same/foreign
  creator and workspace, changed caller binding/subject discovery, sorted
  multi-key locking, zero foreign projection and no historical decrypt.
- S2 `rollsBackOldTerminationNewInsertAndEitherReplacementFactOnFault`.

**CustomerOutboundCallTaskConcurrencyIT** — G1/G2/G4/G5/G6/G8/G9:

- S1 `serializesSameKeySameFingerprintCreatesToOneTaskAndFact`.
- S1 `rejectsSameKeyChangedFingerprintConcurrentCreate`.
- S1 `excludesLiveCallerAcrossAccountsAndWorkspaces`.
- S1 `serializesCreateAgainstActivationAndWorkspaceRevocation`.
- S2 `excludesLiveSubjectAcrossDistinctCallerBindings`.
- S2 `serializesTwoReplacementsWithoutTwoLiveSlotsOrLostFacts`.
- S2 `serializesCreateAgainstActiveAndUnknownCallWriters`.
- S2 `resamplesDeadlineAfterCallerAndTaskLockWaits`.
- S2 `restoresRoleWitnessAndPoolConnectionAfterFaultTimeoutOrPermissionDenial`
  — includes post-startup missing/extra SET edges (direct/transitive), owner
  membership even SET FALSE, elevated login and eight-role Operations login;
  assert transaction503 before business reads/writes, no event, clean reuse.
- S3 `serializesCancelAgainstReplacementAndCooperatingClaim`.
- S3 `arbitratesSameCancelKeyAcrossDifferentCallerTasksWithUniqueIndex`.
- S3 `recoversCommittedResponseLossWithoutMutationResend` — both create/cancel,
  restart owner instances, fresh connections; also definite precommit rollback.

**CustomerOutboundCallTaskCancellationIT** — G1/G4/G7/G8/G9 (all S3):

- `cancelsPendingWithOneDurablePairAndExactCancelledFact`.
- `replaysMatchingCancelAfterRestartWithoutWriteOrDuplicateFact`.
- `rejectsSameKeyChangedReferenceBeforeTerminalStateClassification`.
- `rejectsDifferentKeyOnAlreadyAssociatedCancellation`.
- `rejectsCancelKeyAssociatedWithAnotherOwnedTask`.
- `concealsMissingForeignAndOtherWorkspaceTasksBeforeKeyLookup` — also assert
  §5's invalid-ID404 before missing/invalid bearer, cancel-key/body validation
  or lookup; out-of-transport stored IDs remain untouched/unaddressable.
- `rejectsClaimedReplacedCompletedFailedAndLegacyNullCancelledTasks`.
- `expiresOverduePendingWithoutStoringCancelAssociation`.
- `serializesSameAndDifferentIdentityConcurrentCancellations`.
- `rollsBackCancellationPairStatusAndFactOnOutboxOrPostUpdateFault`.
- `doesNotCancelAtExactDeadlineOrAfterLockWaitCrossesDeadline`.
- `keepsCreateAndCancelNamespacesSeparateAndPreservesFrozenProjection` — include
  eligible safe legacy `legacy-task-id` cancellation200 and durable replay,
  using the distinct persisted internal UUID; no parsed-ID aggregate or alias.

**OutboundTaskCancelIdentitySchemaIT** — G2/G8/G9 (all S3):

- `upgradesTwentyTwoToTwentyThreeWithPinnedFlywayChecksumAndLfHash`.
- `createsFreshTwentyThreeAndRepeatsMigrationWithoutEffects`.
- `addsOnlyTwoColumnsThreeChecksOneIndexAndTwoUpdateGrants`.
- `rejectsHalfPairBlankOverlongAndNonLowercaseHexFingerprints`.
- `allowsOnlyAtomicPendingToCancelledPairAssignment` — reject pair on INSERT,
  on same-state PENDING, CLAIMED→CANCELLED, expired/replaced/other terminal.
- `freezesCancelPairAndPreservesLegacyNullCancelledRows` — no backfill/change/clear.
- `enforcesCreatorCancelKeyPartialUniquenessAndSeparateCreateIdentity`.
- `preservesGuardOwnerInvokerSearchPathAclAndExactTriggerEnrollment`.
- `runsOnlyAuthorizedRuntimeColumnUpdatesAndDeniesAllOtherWrites`.
- `rollsBackEntireV023DdlAndGrantOnInjectedMigrationFault`.
- `provisionsExactTwentyThreeHistoryAndFourHundredFiftyTwoAclTuples`.
- `rejectsHistoryResourceAclGrantorGrantOptionAndTriggerTampering`.

Concurrency evidence uses independent real connections, bounded executor
futures, barriers/latches and pg_locks/statement-observer proof of actual
blocking; release gates in finally and assert no leaked transaction/thread.
No sleep-only races. Deadline equality uses a fixture-frozen DB timestamp in
the SQL predicate test and a genuine clock_timestamp lock-crossing case;
never alter production time SQL to accept a client/Java clock. Claim/call
writers are test-only IVR transactions following the same caller/subject lock
order and real V005 constraints, not production IVR endpoints or fake task
completion. Inject faults after insert, old termination, new insert, first
replacement event, cancel update and Outbox append; assert exact task,
identity, revision, expiry and event counts before/after. Also inject
OUTBOX_DEDUPE_CONFLICT, 42501, lock/statement timeout, provider outage,
witness/restore failure, definite rollback and postcommit response loss.

### 10.3 Source = CI = POM = XML and historical guards

Retained pre-implementation source measurement (not transport-addressability
or runtime evidence): **368 main Java, 263 test Java,
25 resources/22 migrations; 151 Surefire classes/1360 methods + 57 Failsafe
classes/856 methods = 208/2216; 2217 annotation lines** (one historical
comment). These are measured source identities, not executed test evidence.

| Stage | Surefire | Failsafe | Total | Annotation lines | POM IT includes |
| --- | --- | --- | --- | --- | --- |
| Baseline | 151/1360 | 57/856 | 208/2216 | 2217 | 57 |
| S1 (+40 unit,+12 IT; +8/+2 classes) | 159/1400 | 59/868 | 218/2268 | 2269 | 59 |
| S2 (+9 unit,+9 IT) | 159/1409 | 59/877 | 218/2286 | 2287 | 59 |
| S3 (+15 unit,+27 IT; +0/+2 classes) | 159/1424 | 61/904 | 220/2328 | 2329 | 61 |

All25 production additions are in S1:393 main Java; S1/S2 test Java274
(8 unit +2 IT +1 support); S3 test Java276 (+2 IT). S1/S2 resources25,
production/resource manifest418; S3 resources26, manifest419.

CI changes, exact rather than broad waivers:

- Append exact FQCN→method-name sets above to `unit_expected` and
  `container_expected`; add PA50 additions map, retain all historical sets
  and predecessor reconstruction assertions. Current totals become the
  stage's row above; final `[1424,904]`, annotation lines2329, classes159/61.
- Update early Surefire count assertion1360→stage count, exact total/class/
  annotation assertions, final output strings and `exact_inventory` calls.
  Preserve zero failures/errors/skips and duplicate/missing/extra XML rejection.
- `ci_validation.py`: UNIT_CLASSES159, UNIT_METHODS stage's count; final
  INVENTORY `{unit_classes:159,unit_methods:1424,integration_classes:61,
  integration_methods:904}`. Update **only current expected numeric values**
  and corresponding assertions/mocks/messages in offline helper tests;
  leave its event/attempt/tree/freshness/remote-evidence policy unchanged.
- POM adds exactly these explicit includes, first two S1, last two S3:
  `**/CustomerOutboundCallTasksIT.java`,
  `**/CustomerOutboundCallTaskConcurrencyIT.java`,
  `**/CustomerOutboundCallTaskCancellationIT.java`,
  `**/OutboundTaskCancelIdentitySchemaIT.java`. Do not use `**/*IT.java`
  as a replacement for the cumulative allowlist. No dependency/version change.
- CustomerApiBoundaryTests: exact customer internal files58→62 (the four
  additions); extend exact controller/import/body-binding whitelist, retaining
  SQL/foreign-internal bans. ModuleBoundaryTests: exact named dependency map
  and discovered edge multiset15→18, retaining negative fixtures/cycle tests.
- Old test method identities are unchanged. Update their **current** counts,
  oracle pins and exact-file sets only. Historical target/checksums and
  historical method sets remain independent evidence, not rebased away.
- Add `CustomerOutboundCallTaskBoundaryTests.prePa50Source(Path,byte[])` and
  `isNewProductionPath(Path)` using exact §9 additions. For each of the five
  modified Java files, validate the **complete new LF hash**, undo only the
  exact PA50 additions to recover the measured pre-PA50 bytes, assert the
  original full-file hash, then feed existing prePa49Source/older inverses.
  Unchanged files are hashed whole. Unknown/tampered additions must fail.
  The provisioning inverse additionally removes the exact V023 row/two ACL
  tuples and current count changes. Do not strip matching arbitrary text.
- Before implementation save the complete 393-entry pre-PA50 manifest as a
  literal independent oracle in the new boundary test: sorted repository-
  relative `path + " " + sha256(LF(bytes)) + "\n"` for all main Java/resources.
  Its measured hash is
  `1039e5fce9029303a4ed70efeebb2827b67f7e98e4bfb0f58bd62f0c010d99bc`.
  After filtering exactly25 new Java paths and V023, inverse-transform only
  authorized five Java edits and require that same hash. Independently hash
  the new exact418/419-entry current manifest after code generation and pin
  its concrete value in tests/CI; no expected hash may be computed from the
  very bytes being tested without an independent literal oracle.
- Existing resource/manifest tests with explicit predecessor exclusions add
  only V023/new25 paths and run the exact inverse before historical checks;
  keep old golden hashes. New tests include mutation-negative probes for
  arbitrary extra source/migration, missing registered file, modified old
  byte, overbroad regex inverse and changed OpenAPI. Follow the existing
  multi-generation historical inverse chain, not a global blanket exclusion.
- Existing PA49 boundary test's main/test/resource/current helper count
  assertions move to stage counts; its V022-specific SQL/hash and OpenAPI/
  doc-overlay tamper assertions remain byte-exact. Frozen OpenAPI LF SHA is
  `3bf14789e725f4be18014d805c69d0cb808f47bda4c6b1db8c80068d63e04c0f`.

### 10.4 Exact cumulative S3 lockstep matrix (fix4)

This matrix is part of §10 (before execution commands); no wildcard file
permission is implied. The §9 existing-test/support list and this matrix
each contain exactly **66 distinct existing paths**: the original58 plus
exactly7 fix2 additions plus1 fix4 addition. Require set equality, all66 paths existing, no duplicates,
and zero missing/extra entries; no prior path is removed. S1/S2 retain
V022/450/106. Apply current Java/dependency transforms in S1 (retain in S2/S3),
and latest migration/ACL/resource transforms in S3 with V023. Every existing @Test/class identity remains exactly
unchanged, including names containing TwentyTwo, 450 or V001ThroughV018.
New helper methods below have **no @Test**, so the §10.3 +64/+48 inventory
and all stage counts remain unchanged. New-method case additions in §10.1/2
are subcases within the already allocated 112 methods, not extra tests.

Exact transformation definitions (no global number replacement):

- **L**: only assertions about untargeted latest/applied successful SQL
  history or full current migration resource inventory move22→23, append
  exactly V023 with §3 CRC/SHA. Fresh migrationsExecuted22→23; repeat
  migrationsExecuted0 stays0. Preserve old target-specific checksums/counts.
- **A**: add `cancelIdentityDeltaOracle()` and `current452Oracle()` to
  `OperationsAuditAccessEventRoleLeastPrivilegeIT` without annotations.
  Delta is exactly the two §3.1 tuples with trailing `|false`; current452 is
  independent current450 plus that delta, size452/IVR108/customer92.
  Keep `current450Oracle()` body/identity/450 assertion frozen. Latest-only
  consumers call current452; historical450 stays current450. In reflective
  latest callers change only literal method name current450Oracle→current452Oracle.
  Recovery to an older oracle removes exactly the cancel delta **first**,
  then each existing predecessor delta in its existing order.
- **I**: before the existing historical inverse, validate complete current
  LF hash, undo only the exact V023 history row, two ordered appended ACL
  tuples and named current452 count tokens to recover the full pre-PA50
  script bytes/hash. Then run prePa49Source/historicalV021Pa25Script and older
  inverses unchanged in intent. Never replace every 452/23, filter arbitrary
  fields, or alter literal 450/22 historical expectations. Register current
  and predecessor full-file hashes independently after generation. For source
  manifests filter exactly the §9 new paths and inverse exactly five changed
  production Java files. For docs strip only a hash-pinned PA50 overlay,
  preserving complete PA49 overlay and golden hashes. Unknown bytes fail.
- **H**: explicit historical targets remain historical. A full-current PA25
  provisioning check cannot run on a target022 database: either the matrix
  explicitly promotes its provisioning helper to023, or uses exact I-produced
  V022 provisioning bytes for the historical subcase. No historical test is
  silently rebased to latest. Current resource inventories still include023.
- **C**: current `customer_iam` allowedDependencies count15→16, adding only
  `ivr::customer-outbound-task` to the existing exact15 names/tuples. Keep
  all15 old entries, not merely a size check. In ModuleBoundaryTests apply C
  to EXPECTED_ALLOWED and **both** production-customer assertion blocks
  (`verifiesNoCyclesOrBoundaryViolations` and the production check within
  `rejectsInternalPackageAccessFixture`); both hasSize15→16
  and both exact tuple lists append (`ivr`,`customer-outbound-task`).
  CustomerEvidenceBoundaryTests' existing
  `namedOwnerInterfacesAndTenCustomerDependenciesAreExact` has an exact15-name
  list, not a hasSize15 token: append the same single name to produce exact16
  and preserve that historical method name.
  SharingQueryBoundaryTests' existing `sharingQueryApiAndProjectionAreExact`
  (declaration line41, current customer assertion lines113–116) likewise has
  an exact15-name `containsExactlyInAnyOrder` list, not a hasSize15 token.
  Append only `ivr::customer-outbound-task` as its 16th expected name in S1;
  retain that expectation in S2/S3. No sharing-module dependency changes.
- **J**: current production Java368→393 from S1 onward; current test
  Java263→274 in S1/S2, then274→276 in S3. No old manifest hash changes;
  inverse-fed historical counts remain their original values.
- **E**: current discovered module direct-dependency sum15→18 in S1 onward;
  retain the original15 source→target edges and add exactly
  `customer_iam→ivr`, `ivr→subject_number`, `ivr→activation_consent`.
  ModuleBoundaryTests' flattened exact target multiset changes
  `{activation_consent:2, sharing:1, evidence:2, subject_number:1,
  catalog_order:1, entitlement_metering:1, operations_iam:7}` to
  `{activation_consent:3, sharing:1, evidence:2, subject_number:2,
  catalog_order:1, entitlement_metering:1, operations_iam:7, ivr:1}`.
  Its EXPECTED_ALLOWED `ivr` entries replace broad `subject_number` with
  `subject_number::outbound-task-binding-display` and broad
  `activation_consent` with `activation_consent::outbound-task-activation-lock`;
  retain `entitlement_metering`, `evidence`, `operations_iam::operations-subject-read`
  exactly (IVR allowed-entry count stays5). No other module-name/edge delta.
- **R**: current regular files under `src/main/resources` stay25 in S1/S2,
  then25→26 in S3 (only V023). Historical inverse-fed resource counts stay
  historical. Current latest successful SQL `string_agg(version, ',')` and
  equivalent applied/history range `001..022`→`001..023` append only `023`
  in S3; explicit target-pinned ranges never use this latest transform.

| Individual existing file | Exact bounded edit and preserved evidence |
| --- | --- |
| `backend/src/test/java/com/onecall/archtests/container/OperationsAuditAccessEventRoleLeastPrivilegeIT.java` | A helpers; latest assertions/calls use452, history22→23; keep current450Oracle and `schemaFunctionAndExactAclMatch450TupleBoundary` identity; I before historical provisioning reconstruction. |
| `backend/src/test/java/com/onecall/archtests/container/OperationsAuditReadRoleLeastPrivilegeIT.java` | Latest hasSize450→452 and A current452 call; old privilege denials unchanged. |
| `backend/src/test/java/com/onecall/archtests/container/OperationsCatalogProductReadRoleLeastPrivilegeIT.java` | Latest hasSize450→452 and A current452 call; product columns unchanged. |
| `backend/src/test/java/com/onecall/archtests/container/OperationsOrderReadRoleLeastPrivilegeIT.java` | Latest hasSize450→452 and A current452 call; order fields unchanged. |
| `backend/src/test/java/com/onecall/archtests/container/OperationsTrialPolicyReadRoleLeastPrivilegeIT.java` | Latest hasSize450→452 and A current452 call; policy read ACL unchanged. |
| `backend/src/test/java/com/onecall/archtests/container/EvidenceRoleIvrAssociationAclIT.java` | Untargeted fresh and promoted provision calls use A452. provision helper target022→023 and `22-applied`→`23-applied`; later target022 calls immediately followed by current PA25 checks promote to023. Recovery sets subtract exact cancel delta first. **V018-only** `v018AddsExactlyTwoOwnerIssuedTuplesAndMatches410Oracle` retains IVR106,410,18 and its two-tuple delta; do not turn that historical106 into108. Current IVR split proven108 in A/new schema suite. I for historical scripts. |
| `backend/src/test/java/com/onecall/archtests/container/CustomerCatalogOfferReadPrivilegesIT.java` | Untargeted018→latest migration counts3→4, latest A calls452; historicalV021Pa25Script first applies I so historical450/432/449 expectations and existing V019 delta22 stay exact. V019-only catalogRoleAndOperationsIdentityRetainExactCapabilitiesAndPool retains IVR106/7 historical SET edges. No broad106 replacement. |
| `backend/src/test/java/com/onecall/archtests/container/CustomerOrderReadPrivilegesIT.java` | Untargeted019→latest3→4 and020→latest2→3; latest history22→23 and A452 calls; latest-vs432 expected delta adds exactly cancel delta. Parsed current tuples450→452, but old432/449 and target020 upgrade1 remain exact. Keep all existing names; I for historical reconstruction. |
| `backend/src/test/java/com/onecall/archtests/container/CustomerBusinessNumberReadPrivilegeIT.java` | latest from015 migrations7→8, history22→23, latest privilege contamination loop A452; V015/current target counts and catalog delta22 unchanged. |
| `backend/src/test/java/com/onecall/archtests/container/CustomerEvidenceReadPrivilegeIT.java` | Full-current helper latest target022→023,017→latest5→6 and applied22→23; old V017 ACL and catalog22 unchanged; I before historical PA25 reconstruction. |
| `backend/src/test/java/com/onecall/archtests/container/CustomerSubjectDetailReadPrivilegeIT.java` | Full-current helper target022→023, applied22→23;015→latest7→8,016→latest6→7; current recovery oracle includes cancel delta where IVR is monitored, historical subject/customer column oracles unchanged; I for historical PA25 scripts. |
| `backend/src/test/java/com/onecall/archtests/container/CustomerMeFixture.java` | L: fresh22→23 and applied22→23, no session behavior change. |
| `backend/src/test/java/com/onecall/archtests/container/CustomerCatalogOffersFixture.java` | L: fresh22→23 only. |
| `backend/src/test/java/com/onecall/archtests/container/CustomerBusinessNumbersFixture.java` | L: default target-null22→23; explicit Integer.parseInt(target) remains exact. |
| `backend/src/test/java/com/onecall/archtests/container/CustomerSubjectClaimsIT.java` | L: applied22→23; claim/risk behavior untouched. |
| `backend/src/test/java/com/onecall/archtests/container/SubjectClaimRoleLeastPrivilegeIT.java` | L: applied22→23; existing risk-policy assertions untouched. |
| `backend/src/test/java/com/onecall/archtests/container/OperationsTrialPolicyReadFixture.java` | Preserve base.start("021") and legacy row setup; untargeted021→latest migrations1→2 before current PA25 provisioning. Latest branch remains untargeted. |
| `backend/src/test/java/com/onecall/archtests/container/CustomerSubjectActivationFixture.java` | Preserve legacy021 input/rows; untargeted021→latest migrations1→2 before current PA25 provisioning. No activation behavior change. |
| `backend/src/test/java/com/onecall/archtests/container/OperationsTrialPolicyDraftSchemaIT.java` | H: upgrade helper explicitly target("022"), migrations1 and both history22 assertions retained; fresh-TwentyTwo subcase base.start("022"). All PA25 provisioning calls on this historical database use I-produced exact V022 script, never current23 script. V022 DDL/checksum/NOT VALID assertions unchanged. |
| `backend/src/test/java/com/onecall/archtests/container/SharingQueryFixture.java` | L: fresh/applied22→23. |
| `backend/src/test/java/com/onecall/archtests/container/SharingQueryServiceIT.java` | L: applied22→23. |
| `backend/src/test/java/com/onecall/archtests/container/SharingRoleLeastPrivilegeIT.java` | L: only latest fresh/applied22→23; targeted011 and013 upgrades and their migration1 counts unchanged. |
| `backend/src/test/java/com/onecall/archtests/container/SharingAdmissionRoleLeastPrivilegeIT.java` | L: shared latest applied22→23. |
| `backend/src/test/java/com/onecall/archtests/container/PublicShareAdmissionIT.java` | L: shared latest applied22→23. |
| `backend/src/test/java/com/onecall/archtests/container/EvidenceMediaReadIT.java` | L: scratch latest fresh migrations22→23. |
| `backend/src/test/java/com/onecall/archtests/container/EvidenceMediaReadRoleLeastPrivilegeIT.java` | L: shared latest applied22→23. |
| `backend/src/test/java/com/onecall/archtests/container/CustomerOrderRoleLeastPrivilegeIT.java` | L: both latest SQL history string22→23; existing Operations eight SET edges remain historical negative/reference evidence, not the PA50 credential. |
| `backend/src/test/java/com/onecall/archtests/container/CustomerSubjectsIT.java` | L: latest SQL history string22→23. |
| `backend/src/test/java/com/onecall/archtests/container/CustomerEvidenceIT.java` | L: latest SQL history string22→23. |
| `backend/src/test/java/com/onecall/archtests/container/CustomerCatalogOffersIT.java` | L: latest SQL history string22→23. |
| `backend/src/test/java/com/onecall/archtests/container/CustomerBusinessNumbersIT.java` | L: latest SQL history string22→23. |
| `backend/src/test/java/com/onecall/archtests/container/ActivationCommandRoleLeastPrivilegeIT.java` | L: latest SQL history string22→23, all activation ACLs unchanged. |
| `backend/src/test/java/com/onecall/archtests/container/OperationsActivationReadRoleLeastPrivilegeIT.java` | L: latest SQL history string22→23. |
| `backend/src/test/java/com/onecall/archtests/container/OperationsCatalogDraftRoleLeastPrivilegeIT.java` | L: latest SQL history string22→23; explicit019/020 history presence stays1. |
| `backend/src/test/java/com/onecall/archtests/container/OperationsSubjectReadsIT.java` | L: latest SQL history string22→23. |
| `backend/src/test/java/com/onecall/archtests/container/OperationsSubjectReadRoleLeastPrivilegeIT.java` | L: latest SQL history string22→23. |
| `backend/src/test/java/com/onecall/archtests/container/DatabaseRuntimeAclRbacHardeningIT.java` | Untargeted014→latest migrations8→9, applied22→23, full resource22→23; V014 targeted upgrade1 and ACL oracle unchanged; I before predecessor script hashes. |
| `backend/src/test/java/com/onecall/archtests/container/ProductionDatabaseIdentityProvisioningIT.java` | L fresh/applied22→23; current expected450→452 via A, exact V023 row/two tuples; recovered sets subtract cancel delta before prior deltas. I for all historical script/README/runbook hashes. Seven logins/twelve PA25 edges unchanged. |
| `backend/src/test/java/com/onecall/archtests/container/PostgresContainerIT.java` | Full resource/all/probed22→23 with V023 ABOVE_TARGET; target013 applied13 and V005 targeted maps unchanged; I for PA25 historical reconstruction/manifest checks. |
| `backend/src/test/java/com/onecall/archtests/container/OperationsActivationReadsIT.java` | L SQL history/full filenames22→23, add exact V023; I for frozen source/resource/overlay comparisons. |
| `backend/src/test/java/com/onecall/archtests/container/OperationsIvrSessionReadsIT.java` | L SQL history/current expected migration names22→23, add exact V023 CRC/SHA; I for old manifests/current pins. |
| `backend/src/test/java/com/onecall/archtests/container/OperationsCatalogVersionRoleLeastPrivilegeIT.java` | L SQL history/full names22→23 plus V023 filename; retain existing historical method identity. |
| `backend/src/test/java/com/onecall/archtests/architecture/CustomerCatalogOfferReadAclBoundaryTests.java` | Current migration set/count22→23 plus V023; current Java368→393 (J), resources25→26 in S3 (R); remove precisely V023 before old20/19/18 reconstruction. Latest reflective A452; I before historical PA25 and source manifests. V01922-column proof unchanged. |
| `backend/src/test/java/com/onecall/archtests/architecture/EvidenceRoleIvrAssociationAclBoundaryTests.java` | Current frozen ACL450→452, history22→23 and reflective A452; exact V023 current inventory; I before frozen manifests/docs; keep V018410 and complete PA49 overlay pins. |
| `backend/src/test/java/com/onecall/archtests/architecture/OperationsActivationReadBoundaryTests.java` | L current resource set/count plus V023; I before old source/resource/provisioning pins. |
| `backend/src/test/java/com/onecall/archtests/architecture/OperationsIvrSessionReadBoundaryTests.java` | L current expected22→23 and exact V023; E current direct-dependency sum15→18 in S1 onward; I before older manifest/resource/current-pin reconstruction. |
| `backend/src/test/java/com/onecall/archtests/architecture/OperationsTrialPolicyWriteBoundaryTests.java` | Current all-migration count22→23, stage §10.3 source/test/CI totals; V022 byte/CRC/hash/schema checks untouched. I for main/CI/doc predecessor views. |
| `backend/src/test/java/com/onecall/archtests/architecture/CustomerApiBoundaryTests.java` | Exact58→62 customer internals and four class/controller imports; literal task routes only; I before frozen source pins. |
| `backend/src/test/java/com/onecall/archtests/architecture/ModuleBoundaryTests.java` | C current customer allowedDependencies15→16 in EXPECTED_ALLOWED and both size/exact-tuple blocks; append only ivr::customer-outbound-task. E exact IVR broad→named replacements, three source→target additions and target multiset15→18 as enumerated above; update current edge-count diagnostic, no new permitted cycle or foreign internal import. |
| `backend/src/test/java/com/onecall/archtests/architecture/CustomerSubjectClaimBoundaryTests.java` | I/new exact path filtering before old manifest proof; no risk-policy assertion change. |
| `backend/src/test/java/com/onecall/archtests/architecture/CustomerSubjectActivationBoundaryTests.java` | I/new exact path filtering before old manifest/provisioning proof. |
| `backend/src/test/java/com/onecall/archtests/architecture/CustomerEvidenceBoundaryTests.java` | C current customer allowed-dependency exact-name list15→16 in namedOwnerInterfacesAndTenCustomerDependenciesAreExact, append only ivr::customer-outbound-task; preserve method identity. I/new exact path filtering before frozen source/provisioning proof; old ACL counts retained after inverse. |
| `backend/src/test/java/com/onecall/archtests/architecture/SharingQueryBoundaryTests.java` | Fix4, S1 C only: sharingQueryApiAndProjectionAreExact (declaration line41), lines113–116 current customer_iam getAllowedDependencies(modules) target-module::named-interface projection and containsExactlyInAnyOrder exact15 expectation → exact16 by appending only ivr::customer-outbound-task after catalog_order::customer-order-query. Preserve all15 names, order-independent exactness, method/class identity and every other byte/assertion, including sharing's exact two dependencies at lines463–465 and all API/projection assertions. No new test/helper/inverse or behavior change. |
| `backend/src/test/java/com/onecall/archtests/architecture/CustomerBusinessNumberBoundaryTests.java` | C current customer allowedDependencies hasSize15→16, only ivr::customer-outbound-task added. Raw current PA25 token assertions450→452 and history22→23; frozen source/hash assertions use I before old inverses, old V015 read delta untouched. |
| `backend/src/test/java/com/onecall/archtests/architecture/CustomerSubjectDetailBoundaryTests.java` | C current customer allowedDependencies hasSize15→16, only ivr::customer-outbound-task added. Raw current PA25 token assertions450→452 and history22→23; I before old frozen source/PA25 proofs, V016 ACL unchanged. |
| `backend/src/test/java/com/onecall/archtests/architecture/CustomerOrderCreationBoundaryTests.java` | C current customer allowedDependencies hasSize15→16, only ivr::customer-outbound-task added; E current module direct-dependency sum15→18; J current Java368→393/test263→274 (S1/S2)→276 (S3). L full migration count22→23, exact V023 only; old order command boundaries unchanged. |
| `backend/src/test/java/com/onecall/archtests/architecture/OperationsLifecycleBoundaryTests.java` | L full SQL migration count22→23; I for historical bytes before golden hashes, old lifecycle contract unchanged. |
| `backend/src/test/java/com/onecall/archtests/architecture/CustomerOrderReadBoundaryTests.java` | J current Java368→393/test263→274 (S1/S2)→276 (S3); I/new exact path filtering; old order ACL449/85 remains historical. |
| `backend/src/test/java/com/onecall/archtests/architecture/OperationsOrderReadBoundaryTests.java` | Route prePa49Source/isNewProductionPath consumers through the exact PA50 inverse/filter before prior manifest proofs; retain every old golden hash. |
| `backend/src/test/java/com/onecall/archtests/architecture/CustomerCatalogOfferBoundaryTests.java` | C current customer allowedDependencies hasSize15→16 in S1 onward; only ivr::customer-outbound-task added; existing offer boundaries unchanged. |
| `backend/src/test/java/com/onecall/archtests/architecture/OperationsCatalogDraftBoundaryTests.java` | J current Java368→393/test263→274 (S1/S2)→276 (S3); retain exact five-file operationsdraft owner list and draft behavior. |
| `backend/src/test/java/com/onecall/archtests/architecture/OperationsCatalogVersionBoundaryTests.java` | J current Java368→393/test263→274 (S1/S2)→276 (S3); retain catalog version boundary assertions. |
| `backend/src/test/java/com/onecall/archtests/architecture/OperationsAuditReadBoundaryTests.java` | E current module direct-dependency sum15→18 in S1 onward; R current resources25→26 only in S3 (S1/S2 stay25); update current edge diagnostic, retain historical audit/source pins. |
| `backend/src/test/java/com/onecall/archtests/architecture/OperationsTrialPolicyReadBoundaryTests.java` | E current module direct-dependency sum15→18 in S1 onward; R current resources25→26 only in S3 (S1/S2 stay25); update current edge diagnostic, retain historical trial-policy/source pins. |
| `backend/src/test/java/com/onecall/archtests/container/CustomerOrdersReadIT.java` | L/R latest successful applied/history string 001..022→001..023 in S3: postgres16FullChainAndCustomerRuntimeRoleAreUsed's IntStream.rangeClosed(1, 22)→rangeClosed(1, 23), append only 023; CustomerOrdersFixture→CustomerBusinessNumbersFixture.start(null) stays latest; do not change explicit historical target tests. |
| `backend/src/test/java/com/onecall/archtests/container/OperationsCatalogDraftLifecycleIT.java` | L/R latest successful applied/history string 001..022→001..023 in S3: postgres16RunsExactlyV001ThroughV018's IntStream.rangeClosed(1, 22)→rangeClosed(1, 23), append only 023; preserve that method name. OperationsCatalogDraftFixture→OperationsCatalogVersionLifecycleFixture→OperationsCatalogProductReadFixture→OperationsIvrSessionReadFixture.start(null) stays latest; historical targets unchanged. |

Fix4's exact SharingQueryBoundaryTests edit is confined to the customer
expectation tail at current line116: replace
`"catalog_order::customer-order-query");` with
`"catalog_order::customer-order-query", "ivr::customer-outbound-task");`
once, within `sharingQueryApiAndProjectionAreExact`. The current fifteen
expected names, in their existing source order, are:

```text
sharing::customer-query
sharing::customer-command
sharing::public-query
sharing::public-admission
subject_number::customer-business-number-query
activation_consent::customer-activation-query
subject_number::customer-subject-query
evidence::customer-subject-count-query
catalog_order::customer-subject-count-query
evidence::customer-evidence-query
subject_number::customer-subject-claim-command
activation_consent::customer-subject-activation-command
catalog_order::customer-catalog-offer-query
catalog_order::customer-order-command
catalog_order::customer-order-query
```

These fifteen equal the current production annotation set. S1 requires
exactly their union with the single IVR task seam, not an at-least/subset/size
assertion. Prove the narrow edit by a whole-file comparison to the independent
pre-PA50 LF source pin
`9192112831e74ee07747d4796e0896a4def4ed037368aed04393efd5d6eaf9c6`:
the sole permitted difference is that one appended literal and separator.
Every other byte remains unchanged (with LF normalization for comparison),
including all sharing API/projection and the separate sharing-module exact
`evidence::share-projection`, `evidence::media-read` assertion at lines463–465.
No helper, historical inverse or new assertion is added to this existing file;
proof subcases belong only to the already allocated PA50 boundary methods.

For `CustomerEvidenceBoundaryTests` the raw-current portion specifically
changes expected_resolved450→452, parsed current frozen size450→452,
history22→23 and validates appended row index22 against §3's V023 pin.
Existing row index21 V022 checksum and customer92/evidence18/other219 splits
remain unchanged. Only historical views first apply I and retain old counts.
This distinguishes raw-current assertions from inverse-fed historical ones.

`backend/ops/postgresql/pa25-runtime-identities.sql` receives only §3.1's
history row, two tuples and current count substitutions; inverse I restores
its independently pinned pre-PA50 bytes. `backend/README.md` and
`docs/operations/pa25-production-database-identity-provisioning-runbook.md`
gain hash-pinned PA50 overlays with external credential prerequisites; old
PA25/PA49 overlays remain byte-identical. Build/CI paths and their exact
stage deltas remain §9/§10.3; no existing test name is deleted/renamed.

Negative inventory case allocation is within
`CustomerOutboundCallTaskBoundaryTests.enrollsExactSourceCiPomAndXmlIdentityContract`
and `rejectsProvisioningHistoryAclAndTriggerEnrollmentDrift`: capture every
pre-PA50 existing classname/method-name set literally, require zero removal
or rename and exactly the112 named additions. Enumerate all current-history,
current ACL and target021 consumers against this matrix, rejecting unlisted
consumer edits, stale latest22/450/106 assertions, and accidental edits to
historical22/450/106 or the unrelated22-column catalog delta. Mutate one
current count, old checksum, inverse input, SET edge and filename to prove
each rejection, not just source substring presence.

Fix2's **negative current-consumer inventory probe**, extended by fix4, is a required subcase
of those same two already allocated methods (no additional @Test). Capture
the literal66-path registry from §9 and its per-path transforms from this
matrix as independent expected data, not expectations derived from current
source. Require66/66 set equality, path existence, no duplicates and no
missing/extra entries. The exact current assertion-site registry includes:

- C in CustomerCatalogOfferBoundaryTests, CustomerBusinessNumberBoundaryTests,
  CustomerOrderCreationBoundaryTests, CustomerSubjectDetailBoundaryTests;
  both ModuleBoundaryTests size/tuple sites and EXPECTED_ALLOWED; and the
  exact-name list in CustomerEvidenceBoundaryTests' named method; also
  SharingQueryBoundaryTests.sharingQueryApiAndProjectionAreExact lines113–116,
  its exact fifteen old names plus only ivr::customer-outbound-task (16),
  and the pinned single-append/no-unrelated-sharing-change proof above.
- J in OperationsCatalogDraftBoundaryTests, OperationsCatalogVersionBoundaryTests,
  CustomerOrderCreationBoundaryTests, CustomerOrderReadBoundaryTests and
  OperationsTrialPolicyWriteBoundaryTests; production Java368→393 also in
  CustomerCatalogOfferReadAclBoundaryTests. E in ModuleBoundaryTests,
  CustomerOrderCreationBoundaryTests, OperationsIvrSessionReadBoundaryTests,
  OperationsAuditReadBoundaryTests and OperationsTrialPolicyReadBoundaryTests.
- R resources25→26 in OperationsAuditReadBoundaryTests,
  OperationsTrialPolicyReadBoundaryTests and CustomerCatalogOfferReadAclBoundaryTests;
  L/R latest001..022→001..023 in CustomerOrdersReadIT and
  OperationsCatalogDraftLifecycleIT, in addition to every original L/A/I/H row.

For each registered site, inspect the specific assertion expression/current
oracle call (method plus expected literal/list/multiset), not whole-file
substring absence. Require its exact slice value and exact transform; absence
of either path or transform fails. Independently mutate **each** current site
back to15 customer entries,15 direct edges,368/263 Java,25 resources (S3),
latest001..022, or current106/450/22 as applicable, and require rejection.
Also remove each new named dependency/edge, add an unauthorized one, remove
each of all66 registry paths from either view, duplicate each path in either
view, add/substitute an extra path (even a real but unauthorized existing
test), and delete each per-path transform in turn. Reject mutually equal
but incomplete/extra registries as well as disagreement, stale normative
65-path expectations, and count-correct substitutions. Historical evidence
that an earlier review reported65 is not a current expectation to mutate.
Each mutant must fail, including a correct total with wrong names
or edge multiplicities. S1/S2 legitimately retain25 resources/latest022;
only their C/J/E current sites must already advance. Historical106/450/22,
explicit target versions/checksums and old manifest oracles must still pass
unchanged behind the exact inverse. Reject a mutant that promotes a historical
target or broad-replaces historical numbers. A grep for any occurrence of22
or15 is not this probe and must not reject historical evidence.

For the new sharing site separately reject: omitted/duplicate path or row;
missing transform; stale exact15 expectation; a missing, duplicated or
substituted old name; duplicate/extra/wrong IVR seam despite a total16;
weakened exactness; renamed class/method; and any unrelated sharing
dependency/API/projection/assertion edit. Use the existing allocated S1
`enrollsExactSourceCiPomAndXmlIdentityContract` for these current registry/C
subcases and retain S3's existing
`rejectsProvisioningHistoryAclAndTriggerEnrollmentDrift` cumulative probes.
No new @Test, class, inverse framework, product behavior or slice is added.

## 11. Full validation commands and evidence requirements

These commands are the **future execution contract**, not this plan turn's
test results. Run with pinned Java21/Maven wrapper, Node22.23.4, PostgreSQL16
Docker and approved external test/provider configuration. Never print secrets.

```bash
java -version
cd backend
./mvnw -version
./mvnw -B -ntp -Dtest=OutboundCallTaskSemanticsTests,CustomerOutboundCallTaskServiceTests,JooqOutboundCallTaskRepositoryTests,CustomerOutboundCallTasksWebTests,CustomerOutboundCallTaskConfigurationTests,CustomerOutboundCallTaskBoundaryTests,OutboundTaskBindingDisplayTests,OutboundTaskActivationLockTests test
docker info
./mvnw -B -ntp -Pcontainer-smoke -Dit.test=CustomerOutboundCallTasksIT,CustomerOutboundCallTaskConcurrencyIT,CustomerOutboundCallTaskCancellationIT,OutboundTaskCancelIdentitySchemaIT verify
./mvnw -B -ntp -Pcontainer-smoke -Dit.test=OperationsAuditAccessEventRoleLeastPrivilegeIT,OperationsAuditReadRoleLeastPrivilegeIT,OperationsCatalogProductReadRoleLeastPrivilegeIT,OperationsOrderReadRoleLeastPrivilegeIT,OperationsTrialPolicyReadRoleLeastPrivilegeIT,EvidenceRoleIvrAssociationAclIT,CustomerBusinessNumberReadPrivilegeIT,CustomerCatalogOfferReadPrivilegesIT,CustomerOrderReadPrivilegesIT,CustomerSubjectClaimsIT,OperationsTrialPolicyDraftSchemaIT,OperationsTrialPoliciesReadIT,CustomerSubjectActivationsIT verify
cd ..
python3 -B -m unittest discover -s .github/scripts -p 'test_ci_validation.py'
export CI_UNIT_STARTED_NS="$(python3 -c 'import time; print(time.time_ns())')"
cd backend
./mvnw -B -ntp clean test
cd ..
python3 -B .github/scripts/ci_validation.py unit-reports
cd backend
./mvnw -B -ntp -Pcontainer-smoke verify
cd ../api/openapi
npm ci
npm run check:s3
cd ../..
```

At S1/S2 target only introduced test methods/classes; final full verify must
run **all61 explicit Failsafe includes**, not only the four new suites. Check
current reports are not stale, source names exactly match XML classname/name,
all tests run once, zero skips/errors/failures. Fresh unit workspace and
CI_UNIT_STARTED_NS checks remain unchanged.

Runner enrollment rechecked against current `backend/pom.xml`: Surefire's
configuration only excludes Flyway classpath dependencies; it has no test
include/exclude, skip or selector restriction. Therefore full `clean test`
executes all five fix2 added-allowlist `*Tests` classes, fix4's existing
SharingQueryBoundaryTests and every other already-listed
architecture `*Tests` via default naming; focused `-Dtest` commands do not
replace that run. The `container-smoke` profile explicitly includes both
CustomerOrdersReadIT and OperationsCatalogDraftLifecycleIT already, and binds
Failsafe integration-test/verify. Its baseline57 unique exact includes remain
unchanged; the four §10.3 PA50 includes alone yield final61 unique includes
(59 in S1/S2). Require exact set equality to baseline57 plus those4, all paths
present in the implementation tree and zero duplicate/extra/missing includes;
do not add an include for the two newly allowlisted IT consumers or use a
wildcard. Final unfiltered `-Pcontainer-smoke verify` has no `-Dit.test` selector
and must exercise both existing ITs and all other59. Static enrollment is not
a Maven execution result; full-suite XML/source/CI proof remains mandatory.

The second focused IT command exercises the accepted omitted-consumer and
target021 fixture regressions; it does not substitute for full61-suite verify.
Before S3 execution, extract §3's SQL fence and require byte equality to the
future V023 resource plus bytes4487/CRC-572904005/SHA-f797f04e…032ed28. Compare
every V001–V022 blob to the base, and run `git diff --check`. Re-run §10.4
negative current-vs-historical count/identity/filename probes and exact
source=CI=POM=XML checks; printed grep counts are not test-pass evidence.

Run the actual current CI shell blocks for inventory, JAR and firewall (no
handwritten weaker substitute). From repository root this bounded extractor
uses only stdlib and executes the three exact backend steps locally:

```bash
python3 - <<'PY'
from pathlib import Path
import subprocess
lines = Path('.github/workflows/ci.yml').read_text().splitlines()
for name in ('assert container smoke actually ran',
             'default and opt-in web jar smokes',
             'production jar dependency firewall'):
    marker = '      - name: ' + name
    assert lines.count(marker) == 1, name
    start = lines.index(marker) + 1
    assert lines[start] == '        run: |', name
    end = start + 1
    while end < len(lines) and not lines[end].startswith('      - name:'):
        end += 1
    body = lines[start + 1:end]
    assert all(not line.strip() or line.startswith('          ') for line in body)
    command = '\n'.join(line[10:] if line else '' for line in body) + '\n'
    subprocess.run(['bash', '-e', '-o', 'pipefail', '-c', command], cwd='backend', check=True)
PY
```

JAR smoke delta in the existing block: add the three exact task route/method
tuples using §5-conforming IDs with unauthenticated401 and absent-verifier503;
add §5's transportable invalid-ID/method/alias/percent/semicolon/encoded-slash/
non-ASCII/dot-segment/double-slash/extra-segment404, including invalid bearer
precedence and no normalization to a safe task. Raw cases not representable
by the HTTP client remain direct-filter obligations, not fabricated JAR
evidence. Retain HEAD body-empty and existing TRACE behavior. Run for both
standard and configured `/error` paths. Default
non-web exits cleanly with no server/pool; web-only needs neither pool nor
cipher; missing owner/provider/display always fails closed and creates no
task or phone output. Opt-in configuration and available-verifier/no-owner
cases are additionally exercised by web/configuration/IT tests, never a
production fake verifier/cipher inside the packaged JAR.

Firewall keeps exact dependency/packager/bytecode policy and all adversarial
probes unchanged. Add exact single JAR entry for V023, 23 migrations and
source-resource equality, check the pinned LF hash, and assert no test fake
cipher/session/provider credentials in BOOT-INF. No exception/waiver/new SDK
is necessary. Keep all previous packaged route probes.

Run cumulative non-backend gates without editing their frozen inputs:

```bash
node protocol/ivr/validate.mjs --stage s3 --model protocol/ivr/v1/ivr-protocol-v1.json --fixtures protocol/ivr/v1/fixtures --spec docs/16-production-ivr-protocol-spec.md --a1-bundle tmp/openapi-client/onecall-v1.bundle.json --a0 docs/14-production-data-model-and-flyway-schema-spec.md
node security/validate.mjs --stage s3 --model security/v1/security-design-v1.json --fixtures security/v1/fixtures --spec docs/17-production-security-design-spec.md --a1-bundle tmp/openapi-client/onecall-v1.bundle.json --a0 docs/14-production-data-model-and-flyway-schema-spec.md --a2-model protocol/ivr/v1/ivr-protocol-v1.json --a2-fixtures protocol/ivr/v1/fixtures
node deployment/capacity/validate.mjs --stage s2 --template deployment/capacity/inputs.template.json --fixtures deployment/capacity/fixtures
node acceptance/validate.mjs --stage s1 --matrix acceptance/v1/acceptance-matrix-v1.json --doc docs/19-production-acceptance-matrix.md --fixtures acceptance/fixtures --a0 docs/14-production-data-model-and-flyway-schema-spec.md --a1-bundle tmp/openapi-client/onecall-v1.bundle.json --a2-model protocol/ivr/v1/ivr-protocol-v1.json --a2-fixtures protocol/ivr/v1/fixtures --a3-model security/v1/security-design-v1.json --a3-fixtures security/v1/fixtures --a4-calc deployment/capacity/calc.mjs --a4-fixtures deployment/capacity/fixtures
node acceptance/validate.mjs --stage s2 --matrix acceptance/v1/acceptance-matrix-v1.json --doc docs/19-production-acceptance-matrix.md --fixtures acceptance/fixtures --a0 docs/14-production-data-model-and-flyway-schema-spec.md --a1-bundle tmp/openapi-client/onecall-v1.bundle.json --a2-model protocol/ivr/v1/ivr-protocol-v1.json --a2-fixtures protocol/ivr/v1/fixtures --a3-model security/v1/security-design-v1.json --a3-fixtures security/v1/fixtures --a4-calc deployment/capacity/calc.mjs --a4-fixtures deployment/capacity/fixtures --check-doc-links
```

OpenAPI checks must retain exact operationId/status/error sets, 1–512 task
keys, closed request/response property sets and non-null expiresAt client
assertions. No OpenAPI/YAML/type fixture fix is authorized to make code pass.

At the later authorized full gate, Controller records exact tested SHA/tree,
commands/toolchains, suite names/source/CI/POM/XML deltas, zero-skip evidence,
SQL/ACL/upgrade/hash findings, provider configuration **class** (no secret),
JAR/firewall outputs and hosted run/attempt links with current evidence
attestation. Passing local tests is not hosted acceptance. This turn starts
no CI run or remote evidence action.

## 12. Documentation decisions, residuals and stop boundary

- Keep this plan as the PA50 supplemental V023/behavior decision record.
  Do not amend frozen docs14/15 or OpenAPI: user confirmation is the precise
  additive schema authority and fix3's explicit fail-closed GET/cancel
  compatibility boundary, not a change to the stored-ID CHECK or public
  string envelope. Frozen files and exact event registry remain unchanged.
  Controller owns any later Control/gate entry.
- During implementation update only `backend/README.md` and the PA25
  provisioning runbook with a clearly labeled PA50 current overlay: V023
  path/checksum/LF SHA, 23 history rows,452 monitored ACL tuples, unchanged
  PA25 login topology, separate external exact-three-role outbound-task
  credential prerequisite, explicit opt-in config/provider/display requirements,
  scoped three routes, §2.1/§5's raw unreserved-ID admission and explicit
  unaddressable-legacy compatibility boundary, replay/expiry/recovery behavior
  and final inventory.
  Preserve historical text/pins through exact existing inverse helpers.
  No production-ready, independent review or hosted-pass claim without proof.
- Security owns approved PHONE_NUMBER/D06 provider/key custody, key-state and
  security audit integration; absent provider remains503. No production key
  or nonce policy is invented by a test fixture.
- Telephony/IVR owns approved access-number masked configuration, later
  country/trunk/dialability policy and future claim/call writers' cooperation
  with rank1/subject locking. PA50 makes no real call and writes no fake
  call/claim/reservation/usage/evidence. A noncooperating future writer would
  invalidate exclusion guarantees and must not be released as compatible.
- Database/Security owns migration upgrade/ACL/provisioning and legacy
  census. Legacy CANCELLED/null tasks do not gain fabricated replay identity;
  only §2.1-conforming legacy opaque IDs remain GET-readable and, when still
  eligible PENDING, cancellable using persisted internal UUID. Outside-subset
  IDs remain immutable but GET/cancel-unaddressable, with no rewrite/backfill,
  alias, normalization or lookup fallback. This intentional fail-closed
  compatibility boundary does not narrow V005's storage CHECK or frozen
  OpenAPI bytes. CANCELLED/null is never replayable.
  External exact-three-role LOGIN provisioning is a deployment prerequisite,
  not repository work or a claim that PA25's four names suffice. Absent or
  nonconforming credentials block readiness/runtime; no new schema decision
  or fallback is pending.
- SRE/Platform owns production pool/provider availability, lock-timeout
  tuning within accepted policy, deployment and ambiguous-commit operation.
  A503 after uncertain COMMIT means unknown outcome: retry the original
  identity after recovery, never generate a new key to force success.
  The explicit maximum2/minimumIdle0 pool is a bounded PA50 capacity choice,
  not a throughput claim; SRE must validate capacity before deployment.
  Tuning beyond this plan requires Controller scope review, not a silent default.
- Deterministic syntax normalization deliberately does not infer region or
  certify actual phone deliverability. This is an explicit bounded policy,
  not a hidden unresolved implementation default. A later broadened policy
  must preserve old fingerprint/replay semantics or obtain new confirmation.
- The two authorized cancellation columns are sufficient: status/reason/time
  and existing task projection retain the associated terminal result; no
  additional field/table/framework is requested. If implementation discovers
  an actual representability gap, stop with its exact counterexample and
  required user decision rather than encoding data in events/reasons.

Residual classification (all known plan questions closed):

| Item | Classification / owner / release condition |
| --- | --- |
| A-01 through A-04 | Closed by fix1 decisions in §§2/4–7/9/10; fresh A/B re-review still required, not self-acceptance. |
| OQ-1 old replacement aggregate | Closed normative mapping in §7.4; distinct old/new UUID+opaque-ID IT required. |
| OQ-2 unnecessary decryption | Closed: seven-field/fingerprint proof; open only fresh seal roundtrip, never stored envelopes. |
| OQ-3 business/reference policy | Closed explicit422/type/length/whitelist/nonblank rules §2.1; metadata edge tests required. |
| OQ-4 query/TRACE/routes | Closed by source-verified dispatch split §5; task-only query rule is additive, direct/embedded runtime tests pending. |
| Runtime SQL/ACL/upgrade/concurrency/rollback/response loss | Implementation verification risk, IVR/Database; full §11 evidence required, not plan-turn pass. |
| External LOGIN, D06 provider/keys and masked access line | Deployment prerequisites, Database/Security/Telephony; reject readiness or503 on missing/unsafe inputs, no production fallback. |
| Two-connection capacity and lock budgets | Operational validation risk, SRE; capacity/load/deployment sign-off external to plan, no extra feature work. |
| V005 guard permits other writers' PENDING→CANCELLED without pair or CLAIMED→CANCELLED | Inherited bounded DB invariant risk, Database/IVR. PA50 SQL prohibits both; do not broaden confirmed V023. Future writers require separately reviewed contracts and must not claim PA50 replay identity. |
| Noncooperating call/claim writers | Future integration release blocker, IVR/Telephony; must follow caller/subject locks before compatible release, no future endpoints in PA50. |
| PA50-S1-B1 transport domain | Fixed in current plan fix3 by the user's 2026-12-08 decision (§§2.1/5/10/11/12); independent re-review and S1/S3 runtime proof pending, no author self-acceptance. |
| PA50-S1-B2 omitted exact dependency consumer | Fixed in current plan fix4 (§§9/10.4): original58 +7 fix2 +1 fix4 =66 existing paths; only the pinned S1 exact15→16 expectation append. Controller owns fresh A/B re-review; S1/full-suite proof remains implementation work, not author acceptance. |
| Legacy null-cancel/opaque IDs | Compatibility/census risk, Database/Security; GET/cancel support only §2.1's raw unreserved subset excluding `.`/`..`; outside-subset IDs immutable/unaddressable, no backfill/rewrite/alias/fallback, fabricated replay or UUID parsing. |
| Phone reachability/country/trunk policy | Explicit deferred non-goal, Telephony; syntax normalization is not deliverability. |
| Concrete schema/contract/allowlist representability gap discovered later | Stop-and-escalate condition, Controller/user; no implicit widening. No such unresolved blocker is known in this plan. |

Fix4 plan-turn validation is bounded text/extraction, checksum/hash,
SQL/contract comparison and artifact/scope checks only, recorded in cumulative
fix4 evidence. The broader V005/OpenAPI scalar envelope is storage/schema
evidence, not proof of GET/cancel addressability. No Java,
PostgreSQL, npm, JAR, firewall or hosted test pass is claimed here.

Forbidden actions remain: source/test/migration/OpenAPI/docs14/15/Control/
build/CI edits in this turn; stage/commit/push/branch/PR changes; merge,
approval/reviewer requests or external comments; implementation or plan
re-review initiation. The only changed/new deliverable paths must be this
plan and its sibling cumulative fix4 evidence artifact. Do not stage either.

**STOP before plan re-review**
