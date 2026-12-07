# PA50 customer outbound-call-task foundation — planning blocker

## 1. Identity, authority and disposition

- Task: `pa50-outbound-call-task-plan-gpt-20261207-01`.
- Work unit: `PA50-customer-outbound-call-task-foundation`.
- Date: 2026-12-07; gate: `plan`; sole planner: GPT.
- Branch: `codex/pa50-customer-outbound-call-task-foundation`.
- Supplied merge base: `ada65527ca89ba34cdd057c918bfa81212f22926`.
- Observed HEAD: `8fcdbf3e3b061971f0441b6af8967b277423a3df`, the direct
  child of that base, titled `gateflow: confirm PA50 outbound-call-task goal`.
  This is the local Goal Confirmation commit, not an implementation change.
- Binding authority: the complete PA50 Goal Confirmation in
  `docs/gateflow/project-execution-control.md`, followed by docs13 lifecycle,
  docs12 ownership/architecture, docs14 persisted-data/locking contracts,
  docs15 and the frozen OpenAPI, and docs17 security requirements.
- **Disposition: BLOCKED — user re-confirmation required before completing a
  code-generation-ready plan.** This document records the exact blocker and
  preserves the scoped implementation requirements; it is not an accepted or
  executable implementation authorization. Do not enter implementation or
  plan review on the strength of the conditional material below.

The user explicitly requires a stop when a schema/ACL/public-contract change
is genuinely necessary. The cancellation identity gap below triggers that
rule. No V023, grant, role, new public field or event-payload extension is
silently included in an implementation allowlist.

## 2. B1 — durable cancellation identity is not representable

### Required observable behavior

The frozen `cancelCustomerOutboundCallTask` operation requires:

1. A first authenticated, owner/workspace-scoped PENDING cancellation returns
   200 and atomically commits cancellation plus `TASK_CANCELLED`.
2. The matching retry returns 200, including after response loss or process
   restart. The OpenAPI success description is “First or replayed cancelled
   task projection.”
3. An incompatible concurrent cancel identity returns exactly
   `409 OUTBOUND_TASK_CONFLICT`.
4. An unrelated CLAIMED/non-PENDING task returns exactly
   `409 OUTBOUND_TASK_NOT_CANCELLABLE`; it cannot be made cancellable again.

Evidence: `api/openapi/onecall-v1.openapi.yaml` operation
`cancelCustomerOutboundCallTask`, `OutboundCallTaskCancelRequest`, and
docs15 §3.3. Its required `Idempotency-Key` permits 1–512 characters and its
optional `clientReference` permits 1–128 characters.

### Existing storage and why it is insufficient

| Existing mechanism | Exact limitation |
| --- | --- |
| V005 `ivr.outbound_call_task.idempotency_key` and `request_fingerprint` | Already identify creation. `uq_outbound_task_idempotency` is `(created_by_account_id,idempotency_key)`. `ivr.guard_outbound_call_task` prohibits changing either column, including during cancellation. |
| V005 cancellation update grant | Only `status, reason_code, claimed_call_id, claimed_at, terminal_at, updated_at, revision` are updateable. There is no cancellation action key/fingerprint/result association. Terminal rows cannot subsequently change. |
| V001 `platform.idempotency_record` | `ck_idempotency_scope` permits only `IVR_CONFIRM` and `PURCHASE`. A customer task cancellation is neither. Introducing a task scope requires a new schema contract; borrowing either existing scope would invent a semantic namespace. |
| docs14 §10.17 `TASK_CANCELLED` | Exact payload fields are `taskId, subjectId, ownerAccountId, ownerOrganizationId, reasonCode, terminalAt`; identity is `IVR_EVENT / outbound_task:<task_id>:cancelled`. Neither request key, actor nor cancel fingerprint is present. |
| `platform.outbox_append` | Same domain/key and same canonical payload hash returns the existing event. Different hash conflicts. The exact existing cancellation payload is identical for two different cancel request identities, so this mechanism cannot distinguish them. |

The Outbox restriction is not a missing permission: V004 already grants
`platform` USAGE and `outbox_append` EXECUTE to `ivr_role`. Adding a broad
platform reader role would not recover facts that were never persisted.
The docs14 registry explicitly calls its payload field list **exact** and
requires `payload_sha256` to hash that canonical payload, not hidden request
bytes or an unrelated cancellation digest.

### Concrete indistinguishability case

Take the same task T, account A and workspace W. In history H1, request
`(key=K1, clientReference=R1)` cancels T. In H2, request
`(key=K2, clientReference=R2)` cancels T at the same database decision time.
With the frozen representations, both histories can have identical task
status, stable reason, terminal time, revision and exact cancellation event
payload. Now retry `(K1,R1)`: H1 requires replay; H2 requires incompatible
identity handling. No persisted discriminator exists to select the result.
Locks serialize the writes but do not supply that missing durable fact.

Consequently, a task-state-only implementation cannot satisfy both replay
and incompatible-concurrent-identity behavior, or safely recover an ambiguous
commit. This is a blocker for a confirmed success signal, not optional
hardening or a request for a generic idempotency platform.

### Rejected workarounds

- Do not return 200 for every CANCELLED task: that accepts incompatible keys.
- Do not return NOT_CANCELLABLE for every CANCELLED task: that breaks replay.
- Do not keep an in-memory cache or lock-only witness: restart/multiple JVMs
  and lost commit acknowledgement defeat it.
- Do not overwrite the immutable create fingerprint/key, encode identities in
  timestamps/revision/claim fields, or overload the public stable reason code.
- Do not hash request identity instead of the exact Outbox payload, add an
  unregistered event/dedupe variant, or add fields to its exact payload.
- Do not use `IVR_CONFIRM`/`PURCHASE` as a task-cancel idempotency scope.
- Do not add privileged direct platform writes or a new role to evade these
  contracts.

### Required user decision — not an approved design

Re-confirm a bounded durable cancellation-identity contract, or explicitly
revise the cancellation success semantics. A decision must identify where the
accepted cancel key, semantic fingerprint and frozen result association live;
its account/workspace/task scope; same-key changed-body and different-key
behavior; and restart/ambiguous-commit recovery. If that decision requires a
new migration, ACL or persisted/public contract change, authorize its exact
scope before the planner names or designs the change. Keep V001–V022
immutable. This artifact does **not** select an alternative or request a
generic workflow/idempotency platform.

## 3. Goal-aligned requirements preserved for resumed planning

These are bounded requirements and candidate implementation decisions, not
permission to implement around B1.

| Signal | Required implementation and verification |
| --- | --- |
| S1 trusted identity and access | Customer bearer/session supplies account, channel and selected workspace. Never trust request account/organization/subject ownership. Re-read ACTIVE account, ACTIVE organization/current ACTIVE membership where applicable, binding and subject ownership. Create requires ACTIVE activation and no `ivr.call_record` with `status IN ('ACTIVE','UNKNOWN')` for either canonical caller or subject, **before replay**. |
| S2 privacy | Normalize callee server-side, mask it, and seal through an injectable D06 phone-number cipher with docs17 purpose/data-class AAD and envelope validation. Missing/ambiguous provider, malformed envelope, wrong purpose or provider failure fails closed. No fake production cipher/key, plaintext fallback or provider dialing. No callee, ciphertext, key reference, HMAC, bearer/key/body or SQL exception in response/logs. |
| S3 frozen time | PostgreSQL `clock_timestamp()` sampled after lock waits supplies lifecycle time; insert `created_at=t, updated_at=t, ttl_seconds=30, expires_at=t+interval '30 seconds'` together. At `t >= expires_at`, PENDING is effectively EXPIRED; CLAIMED is not expired by this TTL. No Java-clock decisions or renewal. |
| S4 create identity and uniqueness | Preserve `(created_by_account_id,idempotency_key)` identity and partial unique live-caller index. Same key/same semantics returns original task, not latest; changed semantics or foreign/incompatible live task gives `OUTBOUND_TASK_CONFLICT`. Account/workspace/canonical caller/subject must agree before any reuse/replacement. |
| S5 replacement | Only an unexpired PENDING task owned by the same initiating account/workspace with compatible binding/subject/business identity is replaceable. A new key with an explicitly changed callee expresses replacement through the frozen create operation; no replacement endpoint or request property. Old terminalization, new task and both prescribed events are one transaction. CLAIMED is never replaced. |
| S6 exact GET | Lookup by explicit `taskId` AND creator/owner/workspace, with current trusted account/workspace access. Missing/foreign/other-workspace task is unified NOT_FOUND. No latest fallback or historical-callee lookup. GET is read-only: project effective expiry without a write, preserving frozen expiry and original masked callee. |
| S7 cancellation | Same scoping as GET, PENDING conditional update, database deadline check, serialized against replace/claim/cancel, and durable replay/conflict distinctions. **B1 prevents finalizing this row.** |
| S8 atomic facts only | Create/replace/cancel and prescribed Outbox facts commit together. No call, session, reservation, entitlement, evidence, fake claim/completion or scheduler is introduced. |
| S9 gate evidence | Unit/web/architecture/PostgreSQL16 concurrency and rollback; frozen OpenAPI/client fixtures; packaged-JAR/firewall; exact source=CI=POM=XML inventories; full local and hosted gates. No evidence is asserted without execution. |

Normalization and metadata must be pinned on resume: docs14 §4.23 names
baseline `EVIDENCE_CALL`; do not broaden the whitelist. Approve an explicit
server interpretation for omitted businessType rather than requiring an
OpenAPI-optional field. Callee normalization must reuse/define the approved
business-number convention, reject ambiguous/non-dialable inputs with 422,
and make equivalent presentations fingerprint-equivalent. A normalized
callee must not be persisted in plaintext fingerprint input. Mask equality
never proves callee equality. Optional `clientReference` semantics and null
versus omitted behavior must be frozen for create and cancel.

`maskedCaller` is not a task column and V005's binding projection for
`ivr_role` lacks `number_masked`. Resolve it through a narrow subject-number
owner seam rather than undeclared foreign SELECT. `accessNumberMasked` is
also not a task column: require trusted configured display data/provider,
never invent a dial/access number. Missing required projection dependencies
return SERVICE_UNAVAILABLE. No claim details enter the customer DTO.

## 4. Transaction and SQL requirements after re-confirmation

The resumed plan must name exact queries and connection witnesses; these
constraints cannot be dropped to bypass B1.

1. Reuse the existing customer controller/application-to-owner-service shape.
   IVR owns task state; customer_iam owns session/web admission; subject_number
   owns any binding display collaborator. No controller SQL or direct imports
   of foreign internals. Add only narrowly named Modulith interfaces.
2. Use a qualified opt-in persistence pool, transaction manager and prepared
   jOOQ context with execute logging disabled, READ_COMMITTED,
   REQUIRES_NEW, bounded statement/lock/transaction timeout, and
   rollback-on-commit-failure. GET uses a read-only transaction. Provider/key
   loading must not cause an unbounded external operation under DB locks.
3. Use non-locking discovery only to identify canonical caller/subject, then
   acquire docs14 §9.0.1 ranks in order and authoritatively re-read identity:
   `ivr.caller:<hmac>`; needed canonical-number key; subject lifecycle key;
   rank-4 activation owner collaborator if an activation row lock is needed;
   owner/binding/risk reads; organization then membership then account
   lifecycle advisories and current reads; task row; Outbox. Never acquire
   rank 1 or subject/activation/access locks after the task row.
4. Foreign activation row locking cannot be performed by `ivr_role`.
   Existing `PurchaseConsentService.lockServiceActivation` demonstrates a
   same-transaction owner handoff and `(login,pid,transactionId)` witness;
   do not turn a task into a purchase to reuse its semantic API. Determine a
   narrow lock-only seam or demonstrate sufficient serialization under the
   existing subject-lifecycle advisory and exact activation SELECT.
5. At each legitimate role handoff, verify `session_user/current_user`,
   `pg_backend_pid()` and transaction ID before/after, use the same bound
   physical connection, restore prior role in `finally`, and roll back on
   restoration/witness failure. No second transaction/connection performs
   authorization or the Outbox append. No owner/superuser runtime credential.
6. Core SQL predicates to freeze in the final executable plan:
   - replay: `created_by_account_id=? AND idempotency_key=?`;
   - scoped task: `task_id=? AND created_by_account_id=?` plus exact personal
     owner or selected organization predicates and current access checks;
   - live caller: `caller_number_hmac=? AND status IN ('PENDING','CLAIMED')`;
   - competing call: `(caller_number_hmac=? OR subject_id=?) AND
     status IN ('ACTIVE','UNKNOWN')`;
   - explicit-request housekeeping: `UPDATE ... SET status='EXPIRED',
     terminal_at=t,updated_at=t,revision=revision+1 WHERE ...
     AND status='PENDING' AND expires_at<=t AND revision=?`;
   - replace/cancel: condition on scoped ID, expected revision,
     `status='PENDING' AND expires_at>t`, and assert exactly one affected row.
7. Create replay precedes housekeeping and performs no task mutation. It
   returns an effective-expiry projection if necessary. A fresh create may
   terminalize stale PENDING inside the caller lock before attempting insert.
   Do not invent TASK_EXPIRED: the frozen task registry prescribes creation,
   replacement and cancellation facts, not an expiry event. GET writes none.
8. Insert/replace errors roll back the entire transaction, including prior
   expiry or terminalization. A uniqueness race is resolved only after full
   rollback and authoritative re-read in a new correctly ordered transaction;
   no catch-and-continue SQL in an aborted PostgreSQL transaction.
9. Outbox domain is `IVR_EVENT`; aggregate type is `OUTBOUND_CALL_TASK` and
   aggregate UUID is the task's internal `id`, with generated taskId kept
   UUID-shaped for unambiguous mapping. Exact keys: create
   `outbound_task:<task_id>:created`, replace
   `outbound_task:<old_task_id>:replaced:<new_task_id>`, cancel
   `outbound_task:<task_id>:cancelled`. Emit exact docs14 §10.17 payloads and
   their canonical hashes. Replacement also emits the new TASK_CREATED.
10. Never automatically reissue a mutation after uncertain COMMIT. Retry the
    original identity and re-read durable truth under all required access and
    lock checks. Create has a durable identity today; cancellation recovery
    remains blocked by B1. A lost connection is SERVICE_UNAVAILABLE, not an
    assertion that the transaction definitely rolled back.

## 5. Exact HTTP obligations

All successful bodies use only the closed `OutboundCallTask` DTO:
`taskId,status,maskedCaller,maskedCallee,accessNumberMasked,ttlSeconds,
serverTime,expiresAt` plus optional stable `reasonCode`. Do not add IDs,
revision, countdown, claim fields or ciphertext. serverTime can advance on
replay; frozen task identity and expiry cannot.

| Operation | Success | Exact documented failures |
| --- | --- | --- |
| POST collection / `createCustomerOutboundCallTask` | 201 first create or replacement; 200 same-key/same-fingerprint replay | 401 UNAUTHENTICATED; 403 FORBIDDEN or ACTIVATION_NOT_ACTIVE; 409 OUTBOUND_CALL_IN_PROGRESS or OUTBOUND_TASK_CONFLICT; 422 VALIDATION_FAILED; 429 RATE_LIMITED; 503 SERVICE_UNAVAILABLE; default INTERNAL (500). No invented 404. |
| GET task / `getCustomerOutboundCallTask` | 200 explicit scoped projection | 401 UNAUTHENTICATED; 403 FORBIDDEN; 404 NOT_FOUND; 422 VALIDATION_FAILED; 429 RATE_LIMITED; 503 SERVICE_UNAVAILABLE; default INTERNAL (500). No activation/create conflict codes on GET. |
| POST cancellations / `cancelCustomerOutboundCallTask` | 200 first or compatible replay | 401 UNAUTHENTICATED; 403 FORBIDDEN; 404 NOT_FOUND; 409 OUTBOUND_TASK_NOT_CANCELLABLE or OUTBOUND_TASK_CONFLICT; 422 VALIDATION_FAILED; 429 RATE_LIMITED; 503 SERVICE_UNAVAILABLE; default INTERNAL (500). Identity resolution blocked by B1. |

Use existing safe Problem/no-store/header behavior; no internal exception
message. Extend CustomerBoundaryFilter only for the three exact routes and
methods; 512-character task keys must not inherit the existing 128/475
limits. Reject duplicate/missing keys, unknown JSON fields, overlong values,
malformed UTF-8/types and invalid path input consistently after authentication.
Cancellation requires a JSON object, even though its sole field is optional.
Keep percent/semicolon/extra-segment/method route defenses and all other
surfaces unchanged. Do not introduce a new rate-limiting platform.

## 6. Behavioral slices — reserved, not executable

No PA50 override permits more than three. These are behavioral acceptance
boundaries, not controller/service/repository splits. All await B1 resolution
and the exact file/test inventory in a resumed plan.

1. **Authorized create and frozen explicit read** (S1–S4, S6, S8–S9): trusted
   context, cipher failure closure, atomic TASK_CREATED, exact DTO/errors,
   explicit GET and database-time expiry. Demonstrate restart-safe create
   replay and activation/call checks before replay.
2. **Serialized replacement and request-local expiry** (S3–S5, S8–S9): two
   connections contend for canonical caller; replacement is all-or-nothing;
   stale PENDING cannot block new create; CLAIMED and competing ACTIVE/UNKNOWN
   calls cannot be displaced. No second task or TTL renewal on replay.
3. **Durable conditional cancellation and complete gate evidence**
   (S1–S3, S6–S9): resolve B1 first; prove same-identity replay, changed-identity
   conflict, claim/replace/deadline races, rollback and ambiguous-commit
   recovery, then run full OpenAPI/JAR/firewall/inventory/hosted gates.

## 7. File scope and minimum allowlist

**The only currently writable/authorized path is this file:**

`docs/gateflow/pa50-customer-outbound-call-task-foundation-plan.md`

There is deliberately **no source implementation allowlist** yet: specifying
one as implementation-ready would conceal B1's unresolved persistence
decision. On re-confirmation, the plan must enumerate individual existing/new
paths (no directory globs), including constructor/import and hardcoded
inventory ripple. The measured existing touchpoints are:

- Customer integration: `backend/src/main/java/com/onecall/core/customer_iam/package-info.java`,
  `backend/src/main/java/com/onecall/core/customer_iam/internal/web/CustomerBoundaryFilter.java`,
  `backend/src/main/java/com/onecall/core/customer_iam/internal/web/CustomerProblemWriter.java`,
  `backend/src/main/java/com/onecall/core/customer_iam/internal/web/CustomerWebConfiguration.java`.
  New controller, strict binder/DTO and trusted-caller facade belong alongside
  the existing customer subject/order command counterparts.
- IVR owner: `backend/src/main/java/com/onecall/core/ivr/package-info.java`
  and a narrowly named customer-task interface plus owner-local service,
  repository, semantics, provider and opt-in persistence configuration. Exact
  filenames depend on B1; no placeholder source files are authorized.
- Owner collaborators, if needed: subject_number binding display and
  activation_consent lock-only seams; not customer_iam foreign SQL.
- Architecture ripple: `backend/src/test/java/com/onecall/archtests/architecture/CustomerApiBoundaryTests.java`
  currently hardcodes 58 customer internal files and controller/import
  inventories; `backend/src/test/java/com/onecall/archtests/architecture/ModuleBoundaryTests.java`
  hardcodes module dependencies/named interfaces/discovered edges. Preserve
  bans and narrowly enumerate new seams rather than weakening checks.
- Validation allocation: new task unit/web/configuration/architecture tests,
  PostgreSQL16 task fixture/IT classes, `backend/pom.xml` Failsafe includes,
  and `.github/workflows/ci.yml` exact inventories and packaged-JAR scenarios.
  No new dependency is justified for this feature.

No modifications to OpenAPI, design contracts, V001–V022, build, source,
tests, CI, Control or deployment are authorized in this planning turn.

## 8. Verification contract for the resumed executable plan

Each named method in the final test allocation must map to S1–S9; do not
substitute annotation totals or mocks for behavior.

- Unit/provider: callee equivalence/invalid input, approved business type,
  fingerprint semantic changes, no plaintext in toString/errors, D06 purpose
  mismatch and malformed envelope, absent/duplicate/throwing provider,
  terminal immutability, effective deadline equality, no TTL renewal.
- Web: exact three routes/methods/DTO property sets/statuses/error codes,
  trusted sessions versus spoofed fields, personal/organization cross-scope
  concealment, 1/512 accepted and 513 rejected task keys, duplicate headers,
  body/unknown-field/type/path validation, no provider/SQL/body leakage.
- Architecture: named interfaces, no module cycles, no controller SQL or
  foreign internal imports, narrow SQL inventory and role transitions, no
  call/evidence/reservation/scheduler/provider-network code, frozen migration
  and OpenAPI bytes, no new dependency/firewall exception.
- PostgreSQL16: production-role execution, real constraints/guards/grants,
  same-key same/different-body creates, distinct keys for one canonical
  caller across accounts/workspaces, simultaneous replacements, task-vs-call
  ACTIVE/UNKNOWN exclusion, cancel/cancel, cancel/replace and simulated
  owner-transaction claim races. Use barriers/latches and independent real
  connections; no sleep-only race evidence or application-only locking.
- Time: exact deadline, overdue PENDING, CLAIMED after TTL, lock wait crossing
  deadline, GET effective expiry with zero writes, expired-task replay with
  unchanged revision/expiry/event count, fresh create after stale PENDING.
- Rollback: fail after old-task terminalization, new insert, first replacement
  event and cancellation update; assert all-or-none task/event changes.
  Include Outbox conflict, SQL permission denial, timeout, role-restore
  failure and pool connection reuse. Simulate lost response after committed
  transaction and recover by durable identity; B1 must first be solved.

The existing CI declares baseline 151 Surefire classes/1360 cases plus 57
Failsafe classes/856 cases = 208 classes/2216 cases, with 2217 annotation
lines and 57 explicit Failsafe includes. These are repository-declared
baselines, **not freshly executed evidence**. The resumed plan must measure
the source identities, list exact added/changed methods, compute the delta
and synchronize source=CI=POM=XML with zero failures/errors/skips; retain all
historical identities. It must not guess PA50 totals while B1 is unresolved.

Execution expectations after an accepted executable plan:

1. Java 21/Maven wrapper: targeted new suites, then `cd backend && ./mvnw -B
   -ntp test`, then Docker-backed `./mvnw -B -ntp -Pcontainer-smoke verify`
   running **all** explicit IT includes, not a selected substitute.
2. OpenAPI: `cd api/openapi && npm ci && npm run check:s3`; retain contract
   rules' exact task error sets/key lengths and client-compat's exact
   operation/status/non-null expiresAt assertions. No frozen YAML edit.
3. Reuse the complete CI packaged-JAR/default-versus-web/opt-in smoke and
   production dependency firewall, including migration inventory/hash checks.
   Prove new routes exist only on intended web wiring and fail closed without
   configured persistence/session/cipher/display dependencies. No telephony
   call or plaintext in JAR smoke logs.
4. Run the full existing hosted gate set only in its later authorized gate;
   capture exact revision, commands, source/CI/XML/POM identity deltas,
   provider configuration class (never secrets) and run links/results.
   Passing local tests is not hosted success. This turn starts no CI run,
   push, PR, approval, reviewer request or external comment.

## 9. Documentation, risks and uncovered areas

This artifact is the only documentation change now. Control remains untouched.
Once B1 is re-confirmed, update this plan's exact decisions/allowlist/slices
and test inventory before any review. Frozen docs14/OpenAPI changes are not
implicitly permitted by that update; any required contract amendment must be
explicit in the user's decision.

Residuals to close in resumed planning: durable cancel identity (blocking),
approved phone normalization and create fingerprint field set, exact
clientReference semantics, owner display seam and trusted access mask,
same-connection role/activation serialization choice, and precise handling of
different-key equivalent create requests. docs13 permits equivalent-input
reuse, but OpenAPI labels 200 specifically as same-key replay; do not invent
an alias-key persistence scheme or silently return 200 for a fresh key.

No runtime, PostgreSQL, OpenAPI generation, JAR, firewall or hosted tests were
run in this plan-only turn. Production key custody, line/access number
approval, future IVR writers' cooperation with caller locks, and provider
availability remain deployment/integration risks, not reasons to add broad
privileges or fake defaults. The ordinary Windows `.git` pointer is not
Linux-resolvable here; read-only Git inspection used the existing
`/mnt/d/codex-call/.git/worktrees/codex-call17` metadata explicitly. No pointer
repair or repository configuration edit was performed.

Out of scope remain IVR resolve/confirm/direct authorization, actual
telephony/callbacks, recording/upload/evidence, entitlement reservation or
usage, background scheduling, login/account merge and generic idempotency or
workflow infrastructure. Test-only competing-call/claim fixtures must not
become production endpoint implementations.

## 10. Completion report format

```text
Task: pa50-outbound-call-task-plan-gpt-20261207-01
Gate: plan
Outcome: BLOCKED — user re-confirmation required (B1)
Artifact: docs/gateflow/pa50-customer-outbound-call-task-foundation-plan.md
Changed paths: <exact list; this artifact only>
Read basis: <Goal Confirmation, frozen design/OpenAPI/schema, current seams>
Blocking decision: <durable cancellation key/fingerprint/result contract>
Executable slices / implementation authorization: none until B1 is resolved
Validation: <read-only checks actually performed; no unexecuted pass claims>
Forbidden actions performed: none
Next authorized action: user resolves B1, then resume the plan gate
```

**STOP before plan review**
