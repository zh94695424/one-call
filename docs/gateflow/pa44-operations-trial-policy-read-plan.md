# PA44 operations trial-policy read foundation — implementation plan

- Task label: `pa44-trial-policy-read-plan-qwen4max-20261128-01`
- Work unit: `PA44-operations-trial-policy-read-foundation`
- Gate: `plan` (one-shot planning only; no implementation/review/PR action)
- Branch: `codex/pa44-sharing-persistence-foundation`
- Baseline commit: `37c7e2b0384acfd4eed1306146a864015fd5bf28`
- Dispatch-time Control SHA256: `b3f28a6e9087d0f74eeb85f56982fc40d9c85f9dbc7383fce08e9a6f75aacaa8`
  (re-measured equal to `docs/gateflow/project-execution-control.md` at planning time)
- Active Control checkpoint: "PA44 operations trial-policy read foundation — goal
  confirmation accepted" (`docs/gateflow/project-execution-control.md:47`).
- Plan fix 1 task: `pa44-plan-fix1-qwen4max-20261128-01` (bounded fix after dual
  independent plan review approval-with-findings; disposition record:
  `docs/gateflow/pa44-operations-trial-policy-read-plan-fix-1.md`).
- Fix-time Control SHA256: `830003c4b7c66f35831c9341c87c818346bf593a45c7ca613b28029c627fb181`
  (re-measured equal to `docs/gateflow/project-execution-control.md` at fix time;
  baseline HEAD re-verified `37c7e2b0384acfd4eed1306146a864015fd5bf28`).
- Plan fix 2 task: `pa44-plan-fix2-qwen4max-20261128-01` (bounded fix after dual
  independent re-review pass-with-risks; disposition record:
  `docs/gateflow/pa44-operations-trial-policy-read-plan-fix-2.md`).
- Fix-2-time Control SHA256: `0e861a9d9ee4657793531e64bdb877154de44754577bd7c052279f5a5da2320c`
  (re-measured equal to `docs/gateflow/project-execution-control.md` at fix-2 time;
  baseline HEAD re-verified `37c7e2b0384acfd4eed1306146a864015fd5bf28` via the §12
  derived-gitdir preflight).

This document is the only repository path this planning task creates. All commands
below are implementation-acceptance instructions for a later authorized slice; they
are not executions claimed here. No source, test, migration, OpenAPI, CI, POM,
README, Control or existing review/artifact is modified by this task.
Plan fix 1 modifies only this document and creates the fix-1 disposition record
named above; no other repository path is touched, and the confirmed goal,
non-goals, single slice and 33-path boundary are unchanged.
Plan fix 2 likewise modifies only this document and creates the fix-2 disposition
record named above; the confirmed goal, non-goals, single slice, 33-path boundary
and every already-resolved finding are unchanged.

## 1. Authority, goal, motivation and success

**Goal (binding).** Implement exactly one employee-facing read-only capability:
`GET /api/v1/operations/trial-policies` / `listOperationsTrialPolicies`
(`api/openapi/onecall-v1.openapi.yaml:1851`, operationId at `:1854`). It returns the
frozen `TrialPolicyPage` (`items`, `nextCursor`, `hasMore`) whose items are exactly
the frozen 8-field-maximum `TrialPolicySummary`
(`api/openapi/onecall-v1.openapi.yaml:5803`, page at `:5840`).

**Motivation.** Operators need to inspect first-trial policy versions and their
enabled/published state without any write, publisher-identity or raw-snapshot
exposure. The read slice deliberately avoids the create-time
`R-A0-O20-PUBLISHER` blocker (`published_by_employee_id` is a NOT NULL
actual-publisher fact with no defined draft-create value), so no schema, grant,
role, pool or index work is required or authorized.

**Authority (binding).** A trusted employee session
(`EmployeeBearerAuthenticator.AUDIENCE = "onecall:employee-session:v1"`,
`backend/src/main/java/com/onecall/core/operations_iam/internal/security/EmployeeBearerAuthenticator.java:12`)
followed by current database authority for ACTIVE `ADMIN` or `OPS`
(`x-onecall-required-roles: [ADMIN, OPS]`,
`api/openapi/onecall-v1.openapi.yaml:1881`). No customer-session reuse, no
privilege widening, no caller-supplied role.

**Success signal (binding).** HTTP/PostgreSQL 16 tests prove: ADMIN/OPS versus
forbidden roles; cursor endpoint/sort binding and tamper rejection; exact limit
validation; stable paging/order; exact maximum 8-field item projection; current
role/pool restoration; zero business/audit/Outbox/idempotency writes; and green
existing regressions and architecture guards.

**Non-goals (binding).** The four trial-policy create/replace/publish/disable
operations; `R-A0-O20-PUBLISHER` resolution; trial reissue or grant mutation;
frontend; audit APIs; cache/search/read models; new contract fields or filters;
schema/ACL changes; unrelated refactoring; future policy hardening; new acceptance
criteria.

## 2. Scope, non-goals and alignment

Every decision, slice and validation below maps to the single read capability.
Alignment is stated per decision (§5–§8), per slice (§9) and per validation (§10–§12).

- In scope: one GET list endpoint; `cursor` + `limit` only; stable
  `versionNo desc, policyVersionId desc`; exact `TrialPolicyPage`/`TrialPolicySummary`
  projection; reuse of the existing Operations read-only transaction, pool, role
  context and `entitlement_metering_role`; read of
  `entitlement_metering.trial_policy_version` only; the minimal boundary admission
  and the exact bookkeeping needed to keep existing guards green.
- Out of scope: everything in §1 non-goals. Discovered out-of-scope risks are
  recorded only as classified residual/follow-up (§13) or stop on a material blocker.
- No goal drift: the plan adds no write API, no schema work, no audit write, no
  frontend, no future hardening and no new acceptance criterion. The only boundary
  change is admitting the exact canonical GET list route (§5 D2); the ERROR-dispatch
  branch is left byte-identical and its rejected-alias parity is a classified
  residual, not an added acceptance criterion (§13 R1).
- No over-design: no new generic framework, no shared cross-feature helper, no
  authority-port refactor, no new pool/role/module/named-interface. The design copies
  the semantically-owned PA43 operations-read pattern (list-only subset) and the
  sibling operations-read local-validation convention; it does not duplicate truth
  or over-couple (§7 D6, §8 D7).

## 3. Direct repository evidence

Paths are repository-relative POSIX. Java paths abbreviated later are rooted at
`backend/src/main/java/com/onecall/core/`.

| Direct evidence | Consequence |
| --- | --- |
| `api/openapi/onecall-v1.openapi.yaml:1851`, `:1854`, `:1862`–`:1882` | O12 is an `employeeSession` read; required roles ADMIN/OPS; sort `versionNo desc, policyVersionId desc`; error codes UNAUTHENTICATED/FORBIDDEN/VALIDATION_FAILED/CURSOR_INVALID/CURSOR_FILTER_MISMATCH/RATE_LIMITED/SERVICE_UNAVAILABLE/INTERNAL; `x-onecall-idempotency: not-applicable`; only `cursor`+`limit` parameters. No GET detail/subpath operation exists for trial policies. |
| Same file `:4022` (CursorParam), `:4029` (LimitParam), `:4356` (Cursor), `:5803` (TrialPolicySummary), `:5840` (TrialPolicyPage) | Cursor opaque 1–512; limit default 20, range 1–100; summary `additionalProperties:false`, required 7 fields + optional nullable `publishedAt`; page required `[items,nextCursor,hasMore]`, `nextCursor` nullable 1–512. |
| `docs/15-production-openapi-surface-spec.md:62`, `:124`, `:258`–`:260`, `:266` | O12 read-only cursor; stable sort exactly `versionNo desc, policyVersionId desc`; no offset/total; cursor binds stable sort + last internal sort values + normalized filter digest. |
| `docs/14-production-data-model-and-flyway-schema-spec.md:474`, `:1692`–`:1730` | `trial_policy_version` columns and named checks; `campaign_key` always FIRST-TRIAL; `version_no`/`granted_seconds`/`valid_days`/`revision` ≥ 1; `published_at` nullable (null for draft, set once at publication); mutable head for `enabled`/revision; snapshot/publisher immutable. No owner time column other than `published_at`. |
| `docs/12-technology-stack-and-system-architecture.md:228`, `:233`, `:274` | operations-iam owns employee session/fixed RBAC; entitlement-metering owns trial/policy; operations API uses independent employee session. |
| `docs/17-production-security-design-spec.md:24`–`:40`, `:145` | LO (`operations_login`) has exactly seven SET edges including `LO -> operations_iam_role` and `LO -> entitlement_metering_role`; each edge ADMIN FALSE/INHERIT FALSE/SET TRUE; no eighth edge, no new pool/role. |
| `backend/src/main/resources/db/migration/V006__trial_entitlement_issuance_reservation_usage.sql:14`–`:49`, `:641`–`:643` | Table DDL + `uq_trial_policy_campaign_version`, partial `uq_trial_policy_enabled`, `ix_trial_policy_enabled`. `GRANT SELECT, INSERT ON trial_policy_version TO entitlement_metering_role` (`:641`) and column UPDATE grant (`:642`–`:643`). SELECT already exists; read needs no new grant. |
| `backend/src/main/resources/db/migration/V004__catalog_order_and_payment.sql:492`–`:493` | `GRANT USAGE ON SCHEMA entitlement_metering TO entitlement_metering_role` already present. |
| `operations_iam/subjectread/OperationsReadContext.java:14` (Role.TRIAL), `:28` (enter), `:46` (scoped), `:60` (exit) | Existing TRIAL scope = `entitlement_metering_role`; same connection/PID/read-only REPEATABLE_READ witnesses; final `SET LOCAL ROLE NONE`; guarded cleanup. Reused unchanged. |
| `operations_iam/internal/subjectread/OperationsSubjectReadPersistenceConfiguration.java` | Existing `operationsSubjectReadDataSource`/`...TransactionTemplate`/`...Dsl`/`...Context` and `OperationsSubjectReadProperties` cursor key ring. Read-only REQUIRES_NEW/REPEATABLE_READ, timeout 5. Reused unchanged. |
| `entitlement_metering/internal/operationsread/JooqOperationsTrialReader.java:23`–`:35` | Owner adapter implements an operations-owned named-interface port and scopes `Role.TRIAL`; precedent for the new policy reader. It reads `trial_grant`/`entitlement_grant`/`entitlement_balance`, not `trial_policy_version`; it is not a policy-list implementation. |
| `operations_iam/internal/orderread/DefaultOperationsOrderReadService.java`, `OperationsOrderReadRequest.java`, `OperationsOrderCursorCodec.java`, `OperationsOrderReadConfiguration.java`, `operations_iam/internal/web/OperationsOrderReadController.java` | PA43 list/detail pattern: authority-before-parse, inline employee SQL, AES-GCM endpoint-bound cursor, deadline/provider handling, manual safe JSON, lazy graph. Copy the list-only subset; do not reuse order-specific filters/issuance/snapshot. |
| `operations_iam/internal/web/OperationsBoundaryFilter.java:26`–`:45` (ERROR branch), `:47`–`:55` (GET read gate) | Exact GET admission; ERROR branch currently conceals activations TRACE + bounded orders family. Trial-policies route is not admitted today. |
| `customer_iam/internal/web/CustomerBoundaryFilter.java:67`–`:80` | Global customer filter GET pass-through for operations reads; trial-policies absent. Sole customer-source exception is the exact list equality addition. |
| `operations_iam/internal/web/OperationsProblemWriter.java` (subjectread Code overload) | CURSOR_INVALID/CURSOR_FILTER_MISMATCH→400, UNAUTHENTICATED→401, FORBIDDEN→403, NOT_FOUND→404, VALIDATION_FAILED→422, RATE_LIMITED→429, SERVICE_UNAVAILABLE→503, INTERNAL→500. Reused unchanged. |
| `operations_iam/subjectread/package-info.java:1`, `entitlement_metering/package-info.java:1` | Existing `operations-subject-read` named interface; entitlement module already allows `operations_iam::operations-subject-read`. New ports in the same package add no module edge. |
| `backend/pom.xml:183`–`:230`; `.github/workflows/ci.yml:165`, `:2635`–`:2681`, `:2996`–`:3015` | 48 Failsafe includes; early Surefire gate 1202; current 130/1202 unit + 48/775 container = 178/1977; annotation lines 1978; PA43 additions maps; historical PA42 122/1164 + 46/764 retained. |
| Guard files in §11 | Current production/test Java counts 341/228; aggregates 362/364/361; identity digest; README current pin; filter byte/hash pins. These are the only current aggregate guards that may be recomputed. |

Inspection also covered V014–V020 grant/reconciliation blocks (V014 does not revoke
`entitlement_metering_role` SELECT on `trial_policy_version`), the operations
subject/activation/ivr/catalog read services and cursors, PA43 web/ACL/IT tests,
`ModuleBoundaryTests`, CI package/firewall steps and
`backend/ops/postgresql/pa25-runtime-identities.sql`. No Java controller/service
implements `listOperationsTrialPolicies` today (repository grep for `trial-policies`
and `TrialPolicy` in `backend/src` returns only the unrelated
`ActivationTrialPolicySnapshot`/`DefaultActivationTrialService` and container fixtures).

## 4. Ownership, authorization resources and no-migration proof

- Owner module: `entitlement_metering` owns `trial_policy_version`; the new reader
  adapter lives in `entitlement_metering/internal/operationsread/` and implements an
  operations-owned port in `operations_iam/subjectread/` (named interface
  `operations-subject-read`). `operations_iam` orchestrates authority/paging/projection
  and contains no foreign base-table SQL. This matches the PA25/PA43 ownership graph.
- Runtime identity: reuse LO `pa36_operations` and the existing
  `onecall.operations-subject-read.datasource.*` property family and
  `operationsSubjectReadDataSource` pool. Authority SQL runs under
  `operations_iam_role`; the policy read runs under `entitlement_metering_role` via
  `OperationsReadContext.scoped(Role.TRIAL, ...)`. Both SET edges already exist
  (`docs/17:24`,`:27`). No new pool, role, membership, enum or production switch.
- **No-migration proof.** SELECT on `entitlement_metering.trial_policy_version` is
  already granted to `entitlement_metering_role` (V006:641) and schema USAGE is
  already granted (V004:492). V014 reconciliation does not list
  `entitlement_metering_role` among its reconciled grantees, so the V006 grant is
  preserved. The read is a plain bounded SELECT; the existing
  `ix_trial_policy_enabled`/`uq_trial_policy_campaign_version` objects are irrelevant
  to a full version scan + sort. Therefore no migration, grant, role, pool or index
  is required. If implementation disproves this (e.g. a missing SET edge or SELECT
  denial observed at runtime), stop with the exact file/line/failing fact rather than
  expanding scope (§13 stop rules).
- Frozen inputs preserved: V001–V020, `api/openapi/onecall-v1.openapi.yaml`,
  docs 12/14/15/17, PA25 role/membership/ACL graph and runbook. No V021.

## 5. HTTP contract and deterministic error precedence

**D1 — list-only route.** Admit exactly `GET /api/v1/operations/trial-policies`.
There is no trial-policy GET detail/subpath operation in the frozen OpenAPI, so the
GET `read` gate gains only the exact equality `"/api/v1/operations/trial-policies".equals(path)`
— no `[^/;%]+` detail regex, no prefix/startsWith/decoding/normalization. Alignment:
implements only the binding capability; no extra route.

**D2 — boundary admission is read-gate-only; ERROR branch stays byte-identical.**
Add the single exact GET alternative to `OperationsBoundaryFilter`'s `read`
expression and the single exact GET equality to `CustomerBoundaryFilter`'s
operations GET pass-through (retaining its nonnull servletPath check and
`(contextPath + servletPath).equals(requestURI)` guard). Do **not** modify the
ERROR-dispatch branch (`OperationsBoundaryFilter.java:26`–`:45`); its existing
activations/orders pins remain literally valid. Rationale: the binding goal forbids
new acceptance criteria and future boundary hardening; admitting the canonical GET
route is the minimal change that implements the capability. Non-GET REQUEST
dispatches and all rejected aliases still return generic 404 through the unchanged
REQUEST read gate. Native ERROR dispatches (e.g. TRACE, malformed-request 400/405)
for the new route retain their pre-existing behavior; parity with the PA43 orders
ERROR-concealment family is a classified residual (§13 R1), not an added criterion.
Alignment: surgical, goal-faithful; no new capability or acceptance criterion.

**D3 — customer pass-through is admission, not authentication.** The customer filter
forwards the identical request/response/upstream `OperationsRequestPrincipal` exactly
once and returns before customer trace/header/auth/body/idempotency handling. No
employee/customer verifier is invoked in the pass-through; employee authentication
remains solely upstream and ADMIN/OPS authority remains in the service. All other
customer bytes and all other customer sources remain frozen. Alignment: reuses the
PA43-accepted pass-through semantics; no customer behavior change.

Remaining precedence after successful boundary pass-through (mirrors PA43 §5,
list-only):

1. Resolve the lazy read service/resources and enter the guarded read-only
   transaction. Connection/disabled graph/missing-or-multiple service beans/role
   witness failure → 503 SERVICE_UNAVAILABLE.
2. Query current employee by trusted UUID under `operations_iam_role` (inline SQL,
   same pattern as PA43). Missing row → 401 UNAUTHENTICATED. Validate authority facts
   first: null/unknown status, role null/outside the employee CHECK domain ADMIN|OPS,
   invalid identity/revision or any malformed row → 503. Only well-formed facts
   proceed: DISABLED → 403 FORBIDDEN; ACTIVE ADMIN or OPS → accepted. No third
   employee role is representable; do not disable the CHECK. Role is never taken from
   session claims/headers/query. Alignment: binding ADMIN/OPS authority.
3. Parse request shape and non-cursor values after authority: unknown query keys
   and duplicate keys (any key with more than one value, e.g. `limit=5&limit=6`)
   are rejected by the existing `shape()` cardinality convention
   (`OperationsOrderReadRequest.java:55`–`:61`, `invalid()` = VALIDATION_FAILED)
   → 422 VALIDATION_FAILED, exactly as PA43; blank/invalid limit and
   invalid/unacceptable Accept also → 422. Unknown keys are not filters. Limit
   defaults 20, valid decimal
   integer 1–100 (bounded decimal parser incl. leading zeros; reject
   signs/fraction/exponent/whitespace/overflow). Absent differs from blank.
4. Cursor structural validation, key-free: empty/blank, >512, non-canonical
   base64url, padding, offset/plain number, wrong envelope version/length/key-ID
   syntax → 400 CURSOR_INVALID. Validate limit first so malformed limit beats cursor.
5. Authenticated cursor decode: wrong key/tamper/cross-endpoint/cross-sort → 400
   CURSOR_INVALID. The normalized-filter-digest mismatch branch maps to 400
   CURSOR_FILTER_MISMATCH but is inherited/unreachable at real HTTP for this
   filterless endpoint (§6 D4); it is proven only by the codec-only branch test.
6. Owner read under TRIAL scope; fact validation failure → 500 INTERNAL; dependency,
   role-exit, transaction-completion, connection failures → 503 (sanitized, no partial
   page). 5-second request budget exhaustion → 503.
7. RATE_LIMITED/429 is inherited-only (declared in the contract; no rate limiter is
   introduced), exactly as PA43. CURSOR_FILTER_MISMATCH/400 is likewise declared
   in the frozen contract and retained in the codec, but structurally unreachable
   at real HTTP because every server-issued cursor carries the same fixed
   empty-filter digest (§6 D4); no filter or contract field is added to make it
   reachable.

GET ignores `Idempotency-Key` and `Content-Type` (the filter's read branch does not
require them); `x-onecall-idempotency: not-applicable`. No audit/Outbox/idempotency
write occurs on any path.

## 6. Cursor contract

**D4 — endpoint-isolated authenticated cursor, list-only anchor.** New
`OperationsTrialPolicyCursorCodec` mirrors `OperationsOrderCursorCodec`'s AES-GCM
envelope and reuses the existing `OperationsSubjectReadProperties.cursor()` key ring
(1–3 keys, 32-byte base64url materials, active key id). Constants:

- `PURPOSE = "onecall:operations-trial-policy-list:cursor:v1"`
- `ENDPOINT = "GET /api/v1/operations/trial-policies"`
- `SORT = "versionNo desc, policyVersionId desc"`

Anchor = `(versionNo int, policyVersionId UUID)`. Payload = version byte 1 +
32-byte normalized-filter digest + 4-byte `versionNo` + 16-byte UUID = 53 bytes
(`PAYLOAD_LENGTH = 53`). AAD binds `lp(PURPOSE)`, `lp(ENDPOINT)`, `lp(SORT)` so a
cursor from any other endpoint/sort/purpose fails authentication → CURSOR_INVALID.
There are no filters, so the normalized-filter digest is a fixed endpoint-specific
constant (deterministic SHA-256 encoding of the empty filter set, exposed as
`OperationsTrialPolicyReadRequest.EMPTY_FILTER_DIGEST`). A decoded digest that
differs from the expected constant → CURSOR_FILTER_MISMATCH. That branch is
inherited/unreachable at real HTTP: every server-issued cursor carries the same
constant, and any byte tamper/cross-endpoint/wrong-key attempt fails AES-GCM
first → CURSOR_INVALID. One explicit codec-only test seam makes the branch
provable without reflection or duplicated crypto: the codec API is
`encode(Anchor anchor, byte[] normalizedFilterDigest)` and
`decode(String encoded, byte[] expectedFilterDigest)`. Both the digest argument
and the expected digest must be nonnull and exactly 32 bytes, mirroring the
sibling's existing structural argument guard
(`OperationsSubjectCursorCodec.java:35`–`:36`: `digest == null ||
digest.length != 32`); `OperationsTrialPolicyCursorCodecTests` proves null and
wrong-length rejection structurally at the seam, adding no production behavior.
The production caller (the service only) always passes `EMPTY_FILTER_DIGEST`, while
`OperationsTrialPolicyCursorCodecTests` encodes with a different 32-byte digest
and decodes against the constant to assert CURSOR_FILTER_MISMATCH. This seam
adds no production path, filter, contract field or HTTP behavior.
Limit is deliberately not bound (page-size change across pages is allowed), matching
PA43. Randomized 12-byte nonce; opaque base64url without padding; 1–512 chars.
Alignment: binds stable sort + last internal sort values + normalized filter digest
per `docs/15:258`–`:260`; no offset/SQL key/HMAC/plain ID.

## 7. SQL facts and data flow

**D5 — TRIAL-scoped bounded keyset read.** New
`JooqOperationsTrialPolicyReader` implements
`OperationsTrialPolicyReadPorts.PolicyReader.fetchPolicies(Optional<Anchor>, int fetchLimit)`
inside `context.scoped(Role.TRIAL, ...)`:

```sql
SELECT id, campaign_key, version_no, granted_seconds, valid_days, enabled, published_at, revision
FROM entitlement_metering.trial_policy_version
[WHERE (version_no, id) < (CAST(? AS integer), CAST(? AS uuid))]
ORDER BY version_no DESC, id DESC
LIMIT ?
```

Exactly eight columns — the projection fields. Both seek scalars use explicit
casts (`CAST(? AS integer)`, `CAST(? AS uuid)`), mirroring PA43's two-column cast
pattern (`JooqOperationsOrderReader.java:52`), so the prepared SQL is an exact
two-column row comparison with determinate bind types; a
`could not determine data type of parameter` outcome is pre-empted by this
design, not a stop condition. Never select `snapshot`,
`snapshot_sha256` or `published_by_employee_id`. Bind every value; `fetchLimit =
limit + 1` (sentinel). No COUNT/OFFSET/SELECT */row/advisory locks, no join, no
aggregate, no write. PostgreSQL `uuid` comparison is bytewise unsigned, matching Java
`Long.compareUnsigned` ordering; `(version_no, id)` row comparison is lexicographic,
so the seek predicate and ORDER BY agree. Alignment: reads only the binding table;
stable order; no publisher/raw-snapshot exposure.

**D6 — no new index; local validation convention.** The version table is a small
mutable-head set; a bounded scan + sort within the existing 2000ms statement timeout
is acceptable and no index is authorized. Residual performance note: §13 R2. For
timestamp validation, follow the sibling operations-read convention
(`DefaultOperationsIvrSessionReadService.instant`,
`DefaultOperationsSubjectReadService.timestamp`): a local microsecond-precision +
API-range check for nullable `publishedAt` inside the new service. Do **not**
reference `OperationsOrderReadPorts.validInstant` (that single-truth pin is scoped to
PA43 sources; cross-feature reuse would over-couple) and do not redefine a shared
generic helper. Alignment: avoids duplicating truth/over-coupling; matches owned
pattern. Cross-feature single-truth for the timestamp API-range is
deferred-with-owner to a later Operations contract-hardening unit (§13 R5); no
shared helper is created in this work unit.

Service orchestration (list-only, mirrors PA43 `DefaultOperationsOrderReadService.list`):
validate root count ≤ limit+1; nonnull identities; `versionNo ≥ 1`; strict descending
`(versionNo, unsigned policyVersionId)` order and strict relation to the incoming
anchor; `campaignKey == FIRST-TRIAL`; `grantedSeconds/validDays/revision ≥ 1`;
`enabled` nonnull; `publishedAt` null or valid. Never Java re-sort. The sentinel
contributes only `hasMore`/order integrity. Page assembly is pinned to the
PA43/sibling rule (`DefaultOperationsOrderReadService.java:70`–`:83`): `hasMore =
roots.size() > limit`; retain the first `limit` rows; `nextCursor` is null unless
`hasMore == true`, and only then encodes the last emitted anchor. Exact matrix:
empty result → `(items:[], nextCursor:null, hasMore:false)`; `total < limit` →
`(total items, null, false)`; `total == limit` → `(limit items, null, false)`;
`total == limit + 1` → page 1 `(limit items, non-null cursor, true)`, page 2 via
that cursor `(1 item, null, false)`. The same-versionNo UUID tie-break is retained
in the service comparator and codec anchor, but two `FIRST-TRIAL` rows with
equal `versionNo` cannot exist in real PostgreSQL
(`uq_trial_policy_campaign_version` + `ck_trial_policy_campaign`, V006:27–29);
its proof lives in service/codec fake-facts fixtures (§9, §13 R4), never in live
seeding. No issuance/grant/trial lookup. Alignment: stable paging; exact
projection; zero writes.

## 8. Exact projection

**D7 — frozen records, maximum 8 fields.** New
`OperationsTrialPolicyReadService` declares:

- `TrialPolicySummary(UUID policyVersionId, String campaignKey, int versionNo,
  int grantedSeconds, int validDays, boolean enabled,
  @JsonInclude(ALWAYS) Instant publishedAt, int revision)` — exactly 8 components.
- `TrialPolicyPage(List<TrialPolicySummary> items,
  @JsonInclude(ALWAYS) String nextCursor, boolean hasMore)` — exactly 3 components.
- `RawListRequest(Map<String,List<String>> query, List<String> accept)` with defensive
  copies and redacted `toString` (same shape as PA43).

`publishedAt` is nullable and always emitted as null when absent. The canonical
draft shape is `enabled=false, publishedAt=null` (docs/15:125: createDraft
`enabled` is always boolean `false`, `publishedAt` always null). The column
default `enabled boolean NOT NULL DEFAULT true` (V006:20) makes `enabled=true`
with null `publishedAt` storage-legal; such a row is projected exactly as stored
— it is not named the draft default, and the read side invents no
`enabled ⇒ publishedAt` invariant and never filters on it. Serialization is
pinned, not left to default mapper behavior: the controller builds its mapper
exactly like PA43
(`JsonMapper.builder().disable(DateTimeFeature.WRITE_DATES_AS_TIMESTAMPS).build()`,
`OperationsOrderReadController.java:29`) so a non-null `publishedAt` is a JSON
string in ISO-8601 UTC with a `Z` suffix (microsecond precision per the local
validation); web/IT tests assert the JSON string type and the `Z` form, and null
when absent. UUID strings, integral safe JSON numbers; immutable records/
`List.copyOf`; no database records/maps/raw JSON. Tests compare actual
key/required sets against frozen OpenAPI
`TrialPolicySummary`/`TrialPolicyPage` properties/required (7 required + optional
`publishedAt`), not merely counts. Never expose publisher identity, raw/internal
snapshots, credentials, tokens or unrelated IDs. Alignment: exact maximum 8-field
projection; binding field set.

## 9. One implementation slice and exact allowed paths

**S1 — employee trial-policy list read foundation (single end-to-end slice).**
Deliver the route, trusted authority, owner port/SQL, cursor, validating projection,
tests and exact bookkeeping together. **Why no mechanical layer split:** the
capability is one endpoint; a DTO-only, SQL-only or web-only increment is not an
independently verifiable behavior and would duplicate review boundaries without
adding accepted value. This matches the PA43 single-slice decision. Internal work
order (each step checked by focused tests, one acceptance boundary): (a) contract
records + ports; (b) request + cursor codec; (c) service + owner reader; (d) filter
admission + controller + configuration; (e) unit/web/boundary + PostgreSQL 16 ITs;
(f) exact CI/POM/README/guard bookkeeping. Alignment: one verifiable capability
increment; no mechanical layer split.

Expected **new production** paths (8, under `backend/src/main/java/com/onecall/core/`):

1. `operations_iam/subjectread/OperationsTrialPolicyReadService.java`
2. `operations_iam/subjectread/OperationsTrialPolicyReadPorts.java`
3. `operations_iam/internal/trialpolicyread/OperationsTrialPolicyReadRequest.java`
4. `operations_iam/internal/trialpolicyread/OperationsTrialPolicyCursorCodec.java`
5. `operations_iam/internal/trialpolicyread/DefaultOperationsTrialPolicyReadService.java`
6. `operations_iam/internal/trialpolicyread/OperationsTrialPolicyReadConfiguration.java`
7. `operations_iam/internal/web/OperationsTrialPolicyReadController.java`
8. `entitlement_metering/internal/operationsread/JooqOperationsTrialPolicyReader.java`

Expected **modified production** paths (exactly 2):

- `operations_iam/internal/web/OperationsBoundaryFilter.java` — add only
  `|| "/api/v1/operations/trial-policies".equals(path)` to the GET `read` expression.
  ERROR branch and every other byte unchanged (§5 D2).
- `customer_iam/internal/web/CustomerBoundaryFilter.java` — sole customer-source
  exception: add only `|| "/api/v1/operations/trial-policies".equals(operationsPath)`
  to the existing GET pass-through with the unchanged URI-equality guard. No other
  byte or semantic change.

Existing web registration, filter ordering, problem writers, read
context/resources/properties, module and named-interface declarations need no change.

Expected **new test** paths (11, under `backend/src/test/java/com/onecall/`):

| Path | Kind | Required assertions |
| --- | --- | --- |
| `core/operations_iam/internal/trialpolicyread/OperationsTrialPolicyReadRequestTests.java` | unit | default/range/cardinality (duplicate keys, e.g. `limit=5&limit=6` → 422), unknown keys → 422, Accept, parse precedence, redaction, constant empty-filter digest (`EMPTY_FILTER_DIGEST`). |
| `core/operations_iam/internal/trialpolicyread/OperationsTrialPolicyCursorCodecTests.java` | unit | every §6 invariant; endpoint/sort/purpose binding; rotation; tamper→CURSOR_INVALID; codec-only digest-mismatch branch via the explicit digest-parameter seam (§6 D4)→CURSOR_FILTER_MISMATCH; structural nonnull/exactly-32-byte checks of the digest argument and expected digest (null/wrong length rejected at the seam, §6 D4); UUID sign-boundary anchor round-trips (unsigned ordering, fake facts); no limit binding; key-free structural precedence. |
| `core/operations_iam/internal/trialpolicyread/OperationsTrialPolicyReadServiceTests.java` | unit | authority-before-parse; ACTIVE ADMIN/OPS accepted, DISABLED403, missing401, malformed503; sentinel/order/anchor validation; same-`versionNo` UUID tie-break and strict-order rejection with fake facts (unreachable live, §13 R4); pinned tail matrix `(items.size, nextCursor, hasMore)` for empty/`total<limit`/`total=limit`/`total=limit+1` (§7 D6); draft/published/disabled and storage-legal `true`/null projection classes (§8 D7); exact projection; deadline/dependency/completion errors; zero writes. |
| `core/entitlement_metering/internal/operationsread/JooqOperationsTrialPolicyReaderTests.java` | unit | exact prepared SQL/8-column allowlist; seek/limit; TRIAL scope + restoration; no snapshot/publisher/write/aggregate. |
| `archtests/OperationsTrialPolicyReadWebTests.java` | unit/web | exact route/operationId/response keys; real operations→customer chain pass-through once; §5 precedence matrix; duplicate/unknown query keys → 422; `publishedAt` JSON string type with ISO-8601 UTC `Z` and null emission (§8 D7); customer regressions; rejected routes/methods never authenticate or resolve ports; sanitized dependency responses. |
| `archtests/OperationsTrialPolicyReadConfigurationTests.java` | unit | persistence-profile lazy conditional wiring reusing existing resources; no web/purchase graph. |
| `archtests/architecture/OperationsTrialPolicyReadBoundaryTests.java` | unit/guard | exact new-file allowlist; owner-only SQL; named-interface port method set; exact response records; trial-policies admission pin + unchanged-remainder pin; frozen OpenAPI/migration/PA25 manifests. |
| `archtests/operations/OperationsTrialPolicyReadTestProviders.java` | helper | MockMvc/bean providers (not a test suite). |
| `archtests/container/OperationsTrialPoliciesReadIT.java` | IT | real HTTP/PostgreSQL16 §10 matrix. |
| `archtests/container/OperationsTrialPolicyReadRoleLeastPrivilegeIT.java` | IT | ACL/SET-edge/read-only/no-write/role-restoration §10. |
| `archtests/container/OperationsTrialPolicyReadFixture.java` | helper | provisioning/seeding (not a test suite). |

Expected **modified test** paths (exactly 9, current aggregate guards only):

1. `archtests/architecture/OperationsOrderReadBoundaryTests.java` — extend
   `EXPECTED_READ`/`READ_ROUTES`/census and the customer `CUSTOMER_EXPECTED_GET` with
   the single trial-policies exact equality; recompute the two expected-variant
   full-source hashes; keep `BASELINE_ERROR`/`EXPECTED_REQUIRED_ERROR`, the customer
   baseline hash `4c254b85…` and all mutation sentinels unchanged.
2. `archtests/architecture/CustomerOrderReadBoundaryTests.java` — production/test
   counts (`:82`,`:85`) and CI literals (`:73`–`:77`).
3. `archtests/architecture/CustomerOrderCreationBoundaryTests.java` — counts
   (`:100`) and the direct POM Failsafe-include count (`:108`, `isEqualTo(48)` →
   measured 50 after the two new includes; §11 reconciliation).
4. `archtests/architecture/CustomerCatalogOfferReadAclBoundaryTests.java` — aggregates
   (`:93`,`:95`,`:126`,`:130`), identity counts/digest (`:142`,`:143`) and CI literals
   (`:144`).
5. `archtests/architecture/EvidenceRoleIvrAssociationAclBoundaryTests.java` — aggregate
   (`:102`) and CI literals (`:146`). Only those literals may change; the
   exactly-four README backend-Java path-token assertion (`consumers == 4`,
   `:127`–`:131`) and every other assertion in this file remain byte-identical
   (not weakened or widened).
6. `archtests/architecture/OperationsCatalogDraftBoundaryTests.java` — counts (`:16`).
7. `archtests/architecture/OperationsCatalogVersionBoundaryTests.java` — counts (`:10`).
8. `archtests/architecture/OperationsIvrSessionReadBoundaryTests.java` — README current
   pin (`:271`) + current 28-pin aggregate hash (`:296`) (README addendum only).
9. `archtests/container/OperationsIvrSessionReadsIT.java` — README current pin (`:251`)
   + current 28-pin aggregate hash (`:275`); only those two current literals are
   re-pinned. The historical README pin at `:243` (`95e6e5e0…`, an ingredient of
   the historical 27-pin aggregate `738652e4…`) and the FROZEN table stay
   byte-identical, so the historical 27-pin aggregate remains valid.

Plus `backend/pom.xml` (2 new Failsafe includes), `.github/workflows/ci.yml`
(`pa44_unit_additions`/`pa44_container_additions`, early gate, current totals, POM
include equality) and `backend/README.md` (current-capability addendum, §12).

**Total expected changed paths: 33** = 8 new production + 2 modified production +
11 new tests + 9 modified tests + POM + CI + README. Read-only dependencies (not
modified): `OperationsReadContext`, `OperationsSubjectReadPersistenceConfiguration`,
`OperationsSubjectReadProperties`, `OperationsProblemWriter`,
`EmployeeBearerAuthenticator`/`EmployeeSessionVerifier`/`VerifiedEmployeeSession`,
`OperationsWebConfiguration`, `OperationsSubjectReadService.Code/Failure`,
`OperationsSubjectLifecycleService.Caller`, V001–V020, OpenAPI, docs 12/14/15/17,
PA25 SQL/runbook.

## 10. PostgreSQL 16 and security acceptance

Use the existing Docker/Testcontainers PostgreSQL16 setup and the current provisioned
LO `pa36_operations` with the V001–V020 chain; never a superuser production query
connection. Fixture-admin connections seed/collect inventories only outside measured
requests. Seed `operations_iam.employee_account` (ACTIVE ADMIN/OPS, DISABLED) and
`entitlement_metering.trial_policy_version` rows via the fixture-admin connection,
satisfying `fk_trial_policy_employee` and all named checks; never disable
triggers/CHECKs/FKs. Pinned fixture classes: canonical draft
(`enabled=false, published_at=null`), published (`enabled=true, published_at`
non-null) and disabled (`enabled=false, published_at` non-null); plus one
storage-legal `enabled=true, published_at=null` row projected as stored (§8 D7).
All rows have distinct `version_no` values — two `FIRST-TRIAL` rows with the same
`version_no` would violate `uq_trial_policy_campaign_version` (V006:27–29) and
are never seeded; the UUID tie-break is proven only in service/codec fixtures
(§13 R4). Synthetic tokens/keys remain test-only.

Required real-HTTP/database assertions (alignment: each maps to the binding success
signal):

- ADMIN and OPS list all policy versions; forbidden/missing/disabled/malformed
  authority follows §5 (401/403/503); client role/employeeId spoofing cannot grant
  authority; customer token never authorizes operations.
- No filters; default 20; limit 1/100; duplicate/unknown query keys → 422 per the
  existing `shape()` convention (§5 step 3). Stable `versionNo desc,
  policyVersionId desc` over unique-`versionNo` rows; no duplicate/skipped rows.
  Pinned tail matrix (§7 D6), asserted value-by-value in IT and service tests:
  empty table → `(0 items, nextCursor:null, hasMore:false)`; `total < limit` →
  `(total, null, false)`; `total == limit` → `(limit, null, false)`;
  `total == limit+1` → page 1 `(limit, non-null, true)` then page 2 via that
  cursor `(1, null, false)`; the union of pages equals all seeded rows in order.
  `nextCursor` is never non-null when `hasMore=false`.
- Cursor endpoint/sort/purpose binding; tamper/wrong-key/cross-endpoint → 400
  CURSOR_INVALID at real HTTP; page-size change allowed; offset/plain-number
  rejected. No real-HTTP CURSOR_FILTER_MISMATCH assertion exists (inherited/
  unreachable, §6 D4); the digest-mismatch branch is asserted only in
  `OperationsTrialPolicyCursorCodecTests` via the explicit codec seam.
- Exact `TrialPolicyPage`/`TrialPolicySummary` key/required sets vs frozen OpenAPI;
  nullable `publishedAt` emitted as null; non-null `publishedAt` asserted to be a
  JSON string in ISO-8601 UTC with `Z` (§8 D7), never a number; canonical draft
  (`false`/null), published (`true`/non-null) and disabled (`false`/non-null)
  fixture classes projected exactly as stored, and the storage-legal `true`/null
  row returned as-is (not named draft); no publisher/snapshot/credential/
  unrelated-ID field ever present.
- Current role/pool restoration on success and failure; one read-only
  REPEATABLE_READ backend witnessed; final `SET LOCAL ROLE NONE`.
- Zero business/audit/Outbox/idempotency writes (before/after security inventory
  equality); read-only transaction denies writes/row locks (25006) without pretending
  `entitlement_metering_role` is ACL-read-only (it holds INSERT per V006:641).
- LO has exactly seven SET edges and no direct object access; 449-tuple ACL oracle
  unchanged; inject SQL/timeout/provider/role-exit/completion/close faults → sanitized
  503, no partial success; list corruption → 500 separately from dependency 503.
- Real HTTP method/alias/encoded-path probes on the canonical route and rejected
  aliases return generic 404 via the REQUEST gate with zero business-port
  interaction. The probed method set is limited to methods that actually reach
  the REQUEST dispatch (e.g. POST/PUT/PATCH/DELETE); native TRACE and
  container-generated ERROR dispatches (malformed-request 400/405) bypass the
  REQUEST gate, are excluded from this 404 assertion, and retain their
  pre-existing sanitized behavior as classified residual §13 R1 (PA43 precedent:
  `OperationsOrdersReadIT.java:75`–`:84`). Matching customer/operations
  regressions stay green.
- Fixture-local EXPLAIN evidence capture (PA43 precedent
  `OperationsOrdersReadIT.java:244`–`:256`): capture the actual prepared SQL and
  bind values of the policy query via the execute listener, run
  `EXPLAIN (ANALYZE, BUFFERS, FORMAT JSON)` with those binds inside a
  fixture-owned TRIAL-scoped read-only transaction opened for the captured query,
  reproducing the captured prepared query — not the already-completed request
  transaction. Assert exactly one result row, print the
  plan, and prove zero writes by before/after security-inventory equality. No
  assertion on plan-node names or index usage is made or allowed: with no
  `campaign_key` predicate and a `(version_no, id)` seek absent from every
  existing index, the expected observed plan is a bounded Seq Scan + top-N Sort,
  recorded as §13 R2 evidence. No index is added.

New architecture guard asserts the exact implementation allowlist, owner-only SQL,
stable named-interface port method set, no new module edge/resource/configuration,
exact response records and immutable contract/migration/PA25 manifests; run
`ModuleBoundaryTests` real module verification and adversarial fixtures.

## 11. Exact identity, historical and packaging bookkeeping

Current measured baseline (re-measured at planning time; implementation must re-measure
final values with the exact existing algorithms, never hard-code generated digests):

- Production Java 341; test Java 228; main resources 23; migrations 20.
- Aggregates: 362 members digest `dbc82998…`
  (`CustomerCatalogOfferReadAclBoundaryTests.java:93`,`:95`); 364 members digest
  `e081165c…` (`:130`); 361 members digest `e23efe75…`
  (`EvidenceRoleIvrAssociationAclBoundaryTests.java:102`).
- Test identity set digest `d38b6bbf…`; unit 1202 / integration 775 / annotations 1978
  (`CustomerCatalogOfferReadAclBoundaryTests.java:142`,`:143`).
- CI: 130 unit classes / 1202 methods + 48 IT classes / 775 methods = 178/1977;
  annotation lines 1978; POM 48 includes; early Surefire gate 1202
  (`.github/workflows/ci.yml:165`,`:2996`–`:3015`).
- README current LF pin `c107d05d…`; current 28-pin aggregate `d7ecca7f…`
  (`OperationsIvrSessionReadBoundaryTests.java:271`,`:296`;
  `OperationsIvrSessionReadsIT.java:251`,`:275`); historical 27-pin aggregate
  `738652e4…` (frozen).
- Operations filter expected-variant hashes `9b1515ba…`/`9818a08d…`; customer baseline
  hash `4c254b85…` (`OperationsOrderReadBoundaryTests.java:224`,`:225`,`:426`).

Expected after S1 (to be re-measured, not asserted as final generated values):
production Java 349 (+8); test Java 239 (+11); aggregates 370/372/369 (+8 each);
unit classes 137 (+7); IT classes 50 (+2); POM includes 50 (+2). Unit/IT method totals
and annotation-line total are derived from the actual added test methods at
implementation time and recorded in the `pa44_*_additions` maps; they are not guessed
here.

POM-include reconciliation (48→50, all holders inside the already-allowed paths):
the direct POM regex count at `CustomerOrderCreationBoundaryTests.java:108`
(`isEqualTo(48)`); the CI assertions `len(container_expected) == 48` /
`len(includes) == 48` at `.github/workflows/ci.yml:3000`,`:3004`; and their CI
string-literal mirrors at `CustomerOrderReadBoundaryTests.java:73`–`:77` and
`EvidenceRoleIvrAssociationAclBoundaryTests.java:146`. All are recomputed to the
measured 50 together with the POM/CI/class-map updates;
`CustomerCatalogOfferReadAclBoundaryTests.java:144` carries current totals only
(no include-count literal). No other current guard asserts the POM include count.

Rules:

- Only the explicitly identified current aggregate guards above may be recomputed.
  Individual frozen V001–V020/OpenAPI/docs12/14/15/17/PA25 bytes, historical
  baselines/pins (including the historical 27-pin README aggregate `738652e4…`, the
  customer baseline hash `4c254b85…`, the frozen ERROR-branch content, docs/17 LF
  `4e7df589…`), owner lists and behavioral/security assertions are immutable. A changed
  aggregate is not permission to update a frozen input.
- CI introduces explicit `pa44_unit_additions`/`pa44_container_additions` class→method
  sets for every new/added test method, asserts each exists, then removes those names
  only to reconstruct the existing PA43 baseline before the older PA42/PA43
  normalization. Preserve every older baseline map/total/comment witness and the PA42
  `CustomerOrdersWebTests` historical rename. Update both the early Surefire gate and
  the late source/CI/XML totals, current class maps, annotation-line totals, Failsafe
  include equality and final messages together; keep exact class→method
  source=CI=POM=XML equality, zero skips/errors/failures, disjoint identities, no
  missing/extra/stale reports. Include exactly `OperationsTrialPoliciesReadIT` and
  `OperationsTrialPolicyReadRoleLeastPrivilegeIT`; helpers are not suites.
- Retain all V001–V020 Flyway checksums, 20 successful latest history rows, no V021,
  PA25 exact grant/oracle/provenance/topology reconstruction (449-tuple oracle, 7
  logins/11 memberships) and existing historical digest tests.
- Package proof uses the built executable JAR: complete `BOOT-INF/classes` set equals
  `target/classes`, every entry byte-equal, no duplicates, all twenty migrations exactly
  once and byte-equal, expected new trial-policy classes present. Do not hard-code JAR
  hash/byte/entry counts before packaging. Run the existing production dependency
  firewall, baseline/SSM profile JAR comparisons and adversarial probes; no dependency
  delta is authorized.
- Frozen-input manifest covers raw worktree SHA256 separately from canonical-LF hashes;
  never conflate CRLF checkout bytes with Git blob bytes. For `CustomerBoundaryFilter`
  alone, retain baseline/final raw and canonical-LF hashes and an exact delta proof
  limited to the single GET equality; every other byte and every other customer source
  remains frozen. For `OperationsBoundaryFilter`, verify the read-gate-only delta and
  byte-identical ERROR branch; preserve baseline/final measurements and the recomputed
  expected-variant hashes in authorized execution evidence. No test-time Git/HEAD/blob
  comparison or expectation derived from actual final source is permitted.

## 12. Validation commands and documentation decision

Run from the implementation worktree. Before any Git-dependent command, derive
and verify the actual Git directory from this worktree's own `.git` pointer
instead of hard-coding one (managed worktrees store a Windows-style `gitdir:`
pointer that WSL must translate); stop on any mismatch and report, never repair
repository state or guess another git dir. Use the repository Maven wrapper
(CI pins Maven 3.9.9 / JDK 21.0.13), the actual `container-smoke` profile in
`backend/pom.xml` and Docker PostgreSQL16 access. Do not install/upgrade tools or repair
unrelated failures. Planning writes only this document; the commands below are
implementation-acceptance instructions, not executions claimed here.

```bash
# Git preflight: derive the git dir from this worktree; stop on any mismatch.
worktree_root=$(pwd)
pointer=$(sed -n 's/^gitdir: //p' .git)
case "$pointer" in
  [A-Za-z]:/*) drive=$(printf '%s' "$pointer" | cut -c1 | tr 'A-Z' 'a-z'); gitdir="/mnt/$drive/${pointer#?:/}" ;;
  /*) gitdir=$pointer ;;
  *) echo "STOP: unrecognized .git pointer: $pointer"; exit 1 ;;
esac
back=$(cat "$gitdir/gitdir")
case "$back" in
  [A-Za-z]:/*) drive=$(printf '%s' "$back" | cut -c1 | tr 'A-Z' 'a-z'); back="/mnt/$drive/${back#?:/}" ;;
esac
[ "$(realpath "$back")" = "$(realpath "$worktree_root/.git")" ] || { echo "STOP: gitdir back-pointer mismatch"; exit 1; }
head=$(git --git-dir="$gitdir" rev-parse HEAD)
[ "$head" = "37c7e2b0384acfd4eed1306146a864015fd5bf28" ] || { echo "STOP: HEAD $head != baseline"; exit 1; }
export GIT_DIR="$gitdir"
export GIT_WORK_TREE="$worktree_root"
git diff --check
cd backend
./mvnw -B -ntp -Dtest=OperationsTrialPolicyReadRequestTests,OperationsTrialPolicyCursorCodecTests,OperationsTrialPolicyReadServiceTests,JooqOperationsTrialPolicyReaderTests,OperationsTrialPolicyReadWebTests,OperationsTrialPolicyReadConfigurationTests,OperationsTrialPolicyReadBoundaryTests,OperationsOrderReadBoundaryTests test
./mvnw -B -ntp -Dtest=ModuleBoundaryTests,CustomerOrderReadBoundaryTests,CustomerOrderCreationBoundaryTests,CustomerCatalogOfferReadAclBoundaryTests,EvidenceRoleIvrAssociationAclBoundaryTests,OperationsCatalogDraftBoundaryTests,OperationsCatalogVersionBoundaryTests,OperationsSubjectReadBoundaryTests,OperationsLifecycleBoundaryTests,OperationsActivationReadBoundaryTests,OperationsIvrSessionReadBoundaryTests,OperationsOrderReadWebTests,OperationsOrderReadConfigurationTests,CustomerOrdersWebTests,CustomerWebConfigurationTests,CustomerApiBoundaryTests,OperationsSubjectsWebTests test
./mvnw -B -ntp -Pcontainer-smoke -Dit.test=OperationsTrialPoliciesReadIT,OperationsTrialPolicyReadRoleLeastPrivilegeIT,OperationsOrdersReadIT,OperationsIvrSessionReadsIT verify
./mvnw -B -ntp -Pcontainer-smoke clean verify
```

Expected assertions: focused unit/web/boundary suites green including the updated
`OperationsOrderReadBoundaryTests` filter pins; the early regression command
deliberately includes the sibling operations/customer guards that exercise the actual
filters so any admission/literal/pass-through regression fails before container/full
verification; focused Failsafe runs the two new ITs plus the orders/IVR IT regressions;
clean full `container-smoke verify` reports the complete Surefire+Failsafe inventory
with zero skips/errors/failures. The focused Failsafe run alone has partial XML and must
not be presented as full inventory proof.

At fix time the derivation was verified as evidence, not as hard-coded
instructions: this worktree's `.git` contains
`gitdir: D:/codex-call/.git/worktrees/codex-call4`, which resolves to
`/mnt/d/codex-call/.git/worktrees/codex-call4`; that directory's `gitdir`
back-pointer resolves to this worktree's `.git`, and its HEAD equals baseline
`37c7e2b0384acfd4eed1306146a864015fd5bf28`. A different implementation worktree
must derive its own pair the same way; the frozen-input manifest's raw-worktree
SHA256 measurements (§11) are taken only after this preflight passes.

Then execute the actual repository CI checker blocks from `.github/workflows/ci.yml` in
their documented order against fresh full-run XML (historical source/CI/POM/XML
equality, web smoke, packaged class/resource parity, production dependency firewall
baseline/SSM builds/probes), using the workflow's actual dependency/profile commands.

**Documentation decision.** No design/OpenAPI/Control/PA25/runbook edits.
Implementation may update only `backend/README.md`'s current capability and measured
validation inventory, inserted inside the existing addendum exclusion interval (after
the PA43 section, before `<!-- PA36 HISTORICAL BODY -->` at `backend/README.md:151`),
preserving the tokens required by
`CustomerCatalogOfferReadAclBoundaryTests.currentDocsPreserveHistoricalBoundaries`
("PA36 Current Runtime Boundary", "PA42 Current Provisioning Boundary", "**20**",
"**449**", "**92**", "seven schema USAGE", "85 column SELECT", "NOT EXECUTED",
"not RLS", "operations_login"). The PA44 addendum adds no fifth backticked
`backend/src/main/java/...java` path token:
`EvidenceRoleIvrAssociationAclBoundaryTests.currentSecurityAndRunbookBoundariesAgreeWithoutRewritingHistory`
(`:127`–`:131`) counts exactly four such tokens in the current section (the four
at `backend/README.md:41`–`:44`) and requires each to exist and contain its class
name; that `consumers == 4` assertion is not weakened, widened or recomputed.
Describe the new capability in prose and bare class names without backticked
repository Java paths. Re-pin only the current README LF pin and current
28-pin aggregate hash in the two IVR guards (in `OperationsIvrSessionReadsIT`,
exactly `:251` and `:275`); the historical README pin at
`OperationsIvrSessionReadsIT:243` stays byte-identical, so the historical 27-pin
aggregate `738652e4…` and FROZEN table remain byte-identical and valid.
No separate implementation report/closeout is authorized
by this plan-writing task; the Controller decides later reporting/gate actions.

## 13. Risks, residuals, open questions and stop rules

Residual classifications (owner / destination):

- **R1 — rejected-alias ERROR-dispatch parity (deferred-with-owner).** The new route's
  native ERROR dispatches (TRACE / malformed 400/405) retain pre-existing behavior
  rather than the PA43 orders bounded ERROR-concealment family, because the binding
  goal forbids new acceptance criteria and future boundary hardening and the ERROR
  branch is byte-frozen by the existing guard. Owner: Backend/API boundary
  maintenance. Destination: a separate boundary-normalization work unit which,
  if opened, must cover both the §10 method/alias probes and the CI TRACE
  assertion together; the Controller adjudicates and routes this residual but is
  not its owner. Not an unfixed material
  finding; no canonical GET application failure is concealed and no admission widens.
  The §10 REQUEST-gate generic-404 method/alias probes explicitly exclude native
  TRACE/ERROR dispatch, so no acceptance assertion depends on this residual.
- **R2 — version-list scan/sort performance (deferred-with-owner).** No index on
  `version_no` exists; a bounded scan + sort is acceptable for the small mutable-head
  set within the 2000ms statement timeout. Owner: entitlement-metering. Destination:
  future performance work only if measured need arises; no index is authorized here.
  Gate: if no measured capacity evidence supports this endpoint, the scan/sort
  capacity-or-index closure must occur before production enablement; this plan
  claims no production readiness.
  The §10 EXPLAIN capture records the actual printed plan — expected bounded
  Seq Scan + top-N Sort given the existing index set — as evidence; no
  index-usage or plan-node-shape assertion exists.
- **R3 — final inventory values (deferred-with-owner).** Method totals, annotation-line
  total, aggregate digests, README pin and filter expected-variant hashes can only be
  derived after implementation. Owner: Implementation/Testing completion evidence.
  Destination: the §11 bookkeeping within the already-allowed 33-path scope.
- **R4 — live same-versionNo UUID tie unreachable (test-scope residual).**
  `uq_trial_policy_campaign_version` + `ck_trial_policy_campaign` (V006:27–29)
  make two `FIRST-TRIAL` rows with equal `version_no` unrepresentable, so the UUID
  tie-break cannot be observed in real PostgreSQL. Proof lives in
  `OperationsTrialPolicyReadServiceTests`/`OperationsTrialPolicyCursorCodecTests`
  fake-facts fixtures; real ITs assert unique-version ordering, tail/limit+1 and
  no duplicate/skipped rows only. Owner: Test Maintenance/Controller.
  Destination: none required; no schema change is authorized to make the tie
  reachable.
- **R5 — cross-feature timestamp single-truth (deferred-with-owner).** The local
  `publishedAt` microsecond/API-range validation follows the sibling-local
  convention (§7 D6); PA43's `instantRangeSingleTruth` guard is scoped to PA43
  sources. A shared cross-feature contract/helper is deferred to a later
  Operations contract-hardening unit. Owner: operations_iam contract owner. No
  shared helper is created in this work unit.

Adjudicated non-findings (2026-11-28 Controller): the exact
`CustomerBoundaryFilter` pass-through is necessary admission for the confirmed
capability, not new scope (single exact equality; no other customer behavior
change); the shared Operations read flag/pool
(`onecall.operations-subject-read.enabled`, `operationsSubjectReadDataSource`)
is deliberately unchanged family convention and is not modified by this work
unit. Reviewer A's re-review no-action observation (a new bean/controller could
interact with an unlisted focused config/web test) is rejected-with-reason: the
broad §12 regression command and the unlisted-exact-guard stop rule already cover
it; no new test path is added.

Blocking open questions: **none.** The read path is fully authorized by existing
grants/SET edges (§4); no forbidden schema/ACL change or material scope decision is
required.

Stop rules: if a frozen field/domain cannot be represented, an owner role/SET edge or
SELECT is absent at runtime, an implementation would require a forbidden
migration/contract/customer change beyond the sole exact `CustomerBoundaryFilter`
pass-through exception, or a previously unknown exact guard requires an unlisted path,
stop and report its file/line, actual failing fact, minimal decision needed and owner.
Do not speculate or widen scope without evidence. Create/replace/publish/disable,
`R-A0-O20-PUBLISHER`, trial reissue/grant mutation, audit endpoints, frontend,
cache/search/read models and performance indexes are deferred to their owners, never
implemented here.

## 14. Implementation completion format

Later authorized completion must state: task/slice identity; the exact operation and
allowed changed paths (33); measured file/class/method/annotation/POM/XML inventories
plus historical equality; raw/LF frozen manifests; no-migration/no-grant/no-write
evidence; SQL/role/pool/cursor findings plus the captured prepared SQL/bind values
and printed EXPLAIN plan (§10); exact commands with pass/fail/skipped
status; packaged JAR hash/bytes/class-resource parity/firewall result; risk dispositions
and any blocker. The completion report must explicitly map the success-signal
cursor filter-binding element: for this filterless endpoint the filter dimension
is codec-only (`OperationsTrialPolicyCursorCodecTests` digest-mismatch seam,
§6 D4/§10); real HTTP retains tamper/cross-endpoint/wrong-key CURSOR_INVALID and
never claims a reachable HTTP CURSOR_FILTER_MISMATCH.
Explicitly state no source outside the allowlist, no customer behavior
change, no contract/migration/PA25 modification, no production/live validation claim,
and no stage/commit/push/PR/merge/approval/ready/reviewer/external-comment action. This
plan itself authorizes no such action.
