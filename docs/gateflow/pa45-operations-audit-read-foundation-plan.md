# PA45 operations audit read foundation — implementation plan

- Work unit: `PA45-operations-audit-read-foundation`
- Gate: `plan` (this artifact is the plan; it does not authorize implementation by itself)
- Task label: `pa45-audit-read-plan-qwen4max-20261130-01`
- Runtime/provider: Codex runner / Qwen4 Max `qwen4max`
- Branch: `codex/pa45-operations-audit-read-foundation`
- Planning baseline HEAD: `fa6ce58d31346c9558340ea6ad34e5840bd91b1e` (merged `main`, PR #57 merge commit `723ed5549446bb450244a45c7f98dc20db7692fd`)
- Design sources: `docs/12-technology-stack-and-system-architecture.md`, `docs/14-production-data-model-and-flyway-schema-spec.md`, `docs/15-production-openapi-surface-spec.md`, `docs/17-production-security-design-spec.md`, frozen `api/openapi/onecall-v1.openapi.yaml`, V001–V020, merged PA45A identity work.
- Prior PA45 planning artifacts (`pa45-next-work-unit` worktree plan + two plan reviews) are **evidence only**, not authority. Every count, line number, access-control conclusion, allowlist and repository state below is re-derived against the current merged tree. The current PA25 graph is **7 logins / 8 Operations SET targets / 12 memberships** (PA45A, PR #56/#57).

## 0. Reading order and method

This plan is code-generation-ready: an implementation agent can write the slice without re-designing contracts, guessing file ownership, inventing state transitions or deciding test scope. It was derived by (a) reading Gateflow (`$CODEX_HOME/skills/gateflow/SKILL.md`) and the complete active Control checkpoint (`docs/gateflow/project-execution-control.md:11`–`:88`), (b) reading the four design docs and the frozen OpenAPI audit operation/schemas, (c) reading V001–V020 and the merged PA45A PA25 script/oracles, (d) reading the current Operations read controllers/services/cursors/configuration/context/fixtures and the PA44 trial-policy precedent end-to-end, and (e) a **mechanical holder sweep** (raw + canonical-LF SHA256 of every production file the slice touches, grepped across `backend/src/test` and `.github`; plus every numeric inventory pin) to derive the complete allowlist. The two prior plan reviews' accepted findings are each addressed explicitly in §13.

## 1. Binding goal, motivation, success signal

**Goal (binding, from Control `:29`–`:56`).** Implement exactly one capability: `GET /api/v1/operations/audit` / `listOperationsAuditFacts`. A trusted employee session is re-authorized against the **current database** authority for an ACTIVE `ADMIN` or `OPS` employee. The endpoint preserves the frozen OpenAPI `AuditFactPage`, `AuditFact` and `RedactedAuditSnapshot` contracts; accepts `cursor + limit` only (no filters); pages in stable `occurredAt desc, auditId desc` order. It reuses the existing Operations read-only transaction, pool and `OperationsReadContext`, adds the audit read role to that context, and reads only `audit.audit_fact` through the PA45A-provisioned SET-only `pa36_operations -> audit_reader_role` edge.

**Motivation.** `audit.audit_fact` SELECT is held only by `audit_reader_role` (V001:533); PA45A already gave `pa36_operations` the SET-only route to it (PA25 script `:4322`, docs/17 PA45A boundary `:11`–`:41`). The endpoint is the read surface that makes that provisioned identity usable for ADMIN/OPS oversight, with an exact redacted projection and tamper-evident keyset paging. No write, schema, grant or identity change is needed or permitted.

**Success signal (all must be proven by the slice's tests):**
1. Exact frozen `AuditFactPage`/`AuditFact`/`RedactedAuditSnapshot` projection (closed snapshots; only `status`/`revision`/`reasonCode` admitted; never raw snapshots, `request_id`, credentials, provider fields or recording payloads).
2. `cursor + limit` only; stable `occurredAt desc, auditId desc` keyset paging including an equal-`occurredAt` UUID tie-break group that **crosses a page boundary**, and the empty/below/equal/above-limit tail matrix.
3. Cursor binding/tamper rejection (endpoint/sort/purpose AAD; cross-endpoint/tamper → `CURSOR_INVALID`; filterless digest seam → `CURSOR_FILTER_MISMATCH`, codec-only).
4. ADMIN/OPS authorization against the current DB row; trusted employee audience; deterministic HTTP/error precedence.
5. Role/session/backend/pool restoration and **zero writes** on every path (success, failure, rollback, backend termination).
6. A distinctive non-null `request_id` canary is seeded and proven never to appear in any response body or problem detail.
7. Storage-legal but unrepresentable snapshots (arrays / untranslatable objects) are handled fail-closed without representing stored content as absent.

**Goal alignment.** Every design decision (§5–§8), every slice element (§9) and every validation (§10–§12) maps to one of these seven signals or to a necessary correctness/safety condition (frozen-contract preservation, guard bookkeeping, zero-write proof). Nothing else is in scope.

## 2. Non-goals and scope boundary (binding)

- No filters/search/export/live-tail; no audit GET detail/subpath (none exists in the frozen OpenAPI).
- No raw snapshots, `request_id`, credentials, provider fields or recording payloads in any output.
- No audit mutation; no `audit.append_fact`/Outbox/idempotency write on any read path.
- No schema/migration/grant/role/pool/index/ACL change; V001–V020 and the PA25 7-login/8-SET/12-membership graph stay byte-exact; no V021.
- No OpenAPI change (frozen `onecall-v1.openapi.yaml` stays byte-exact).
- No UI/cache/read-model; no unrelated Operations refactor.
- No production-readiness claim.
- **Scope option A (user-confirmed, Control `:48`–`:56`):** this work unit is strictly zero-write and does **not** implement `AUDIT_READ`, `AUDIT_READ_DENIED`, `SECURITY_SENSITIVE_READ` or `SECURITY_REDACTION_BLOCKED`. Frozen `docs/17` remains unamended. This is recorded as a **deferred-with-owner** limitation (§13 R4) to PA45/Security and a later, separately confirmed audit access-event persistence/database work unit. The endpoint is **not** claimed conformant to those access-event design rows.

## 3. Direct repository evidence (current merged tree)

| Fact | Evidence (file:line) |
| --- | --- |
| Audit table DDL, 12 columns, append-only | `backend/src/main/resources/db/migration/V001__platform_schemas_roles_idempotency_outbox_audit.sql:394`–`:421` |
| `actor_id` null only for SYSTEM (one-directional storage CHECK) | V001:409 `ck_audit_actor_id ((actor_type='SYSTEM') OR actor_id IS NOT NULL)` |
| `object_id` null only for SYSTEM | V001:412 `ck_audit_object_id (object_id IS NOT NULL OR object_type='SYSTEM')` |
| Snapshots storage-legal `object` or `array` | V001:414–`:415` `ck_audit_before_type`/`ck_audit_after_type` |
| `request_id`/`trace_id` nullable 1–128 | V001:416–`:417` |
| `occurred_at DESC` index (tie-break `id` unindexed) | V001:423 `ix_audit_occurred_at` |
| Immutable trigger blocks UPDATE/DELETE (not TRUNCATE) | V001:435–`:437` `trg_audit_fact_immutable` |
| `append_fact` rejects only non-SYSTEM-with-null-id; SYSTEM-with-id is legal | V001:462, `:465`; `id` from `gen_random_uuid()` V001:519 |
| SELECT granted only to `audit_reader_role`; PUBLIC revoked | V001:528 (revoke), `:533` (grant); schema USAGE `:532` |
| V002–V020 add no competing `audit.audit_fact` SELECT (only `append_fact` EXECUTE) | `grep audit_fact backend/src/main/resources/db/migration/V0[0-2]*.sql` |
| PA45A SET-only edge + 12-membership/8-SET graph | `backend/ops/postgresql/pa25-runtime-identities.sql:44` (shared targets incl `audit_reader_role`), `:4085`, `:4096` (`edge_count <> 12`), `:4322` (edge), `:4339` (`memberships=12`) |
| docs/17 PA45A current boundary (supersedes PA36 "no eighth") | `docs/17-production-security-design-spec.md:1`–`:53` |
| Audit read access-event design rows (deferred, §13 R4) | docs/17:643, `:668`–`:672` |
| Frozen operation | `api/openapi/onecall-v1.openapi.yaml:2271`–`:2324` (`operationId` `:2274`, roles `:2300`, sort `:2301`, 8 error codes, `CursorParam`+`LimitParam` only) |
| `Cursor` 1–512; `limit` default 20 / 1–100 | OpenAPI `:4356`–`:4360`, `:4029`–`:4036` |
| `RedactedAuditSnapshot` closed, `minProperties:1`, 3 optional props | OpenAPI `:5926`–`:5942` |
| `AuditFact` 9 required + 2 optional nullable snapshots, `additionalProperties:false` | OpenAPI `:5943`–`:6013` |
| `AuditFactPage` required `[items,nextCursor,hasMore]`, nullable `nextCursor` 1–512 | OpenAPI `:6014`–`:6030` |
| One-directional nullable wording ("null only when … SYSTEM") | OpenAPI `:5971`–`:5975` (actorId), `:5986`–`:5990` (objectId); docs/15:130 |
| Cursor binding + sort convention | docs/15:258–`:260`, `:267` |
| `operations-audit` owns `audit.audit_fact`; reader role | docs/14:358, `:450`, `:642`–`:675` |
| `OperationsReadContext.Role` has 6 values (no AUDIT yet); enter/scoped/exit | `backend/src/main/java/com/onecall/core/operations_iam/subjectread/OperationsReadContext.java:13`–`:16`, `:29`–`:73` |
| Read-only REPEATABLE_READ witness, 2000ms statement timeout | OperationsReadContext.java:33–`:40` |
| Operations GET read gate (10 alternatives today) | `OperationsBoundaryFilter.java:47`–`:56`; ERROR branch `:26`–`:45` |
| Customer GET pass-through (10 alternatives) | `CustomerBoundaryFilter.java:67`–`:80` |
| PA44 list-only precedent (service/codec/request/config/controller/reader) | `operations_iam/internal/trialpolicyread/*`, `operations_iam/internal/web/OperationsTrialPolicyReadController.java`, `entitlement_metering/internal/operationsread/JooqOperationsTrialPolicyReader.java` |
| Employee audience constant | `EmployeeBearerAuthenticator.java:12` `onecall:employee-session:v1` |
| No existing audit read implementation | `grep listOperationsAuditFacts/operations/audit/Role.AUDIT backend/src` → empty |
| `operations_audit` module today: `ModuleMarker` + `package-info(allowedDependencies={})` | `operations_audit/package-info.java:1` |
| `operations_iam` declares `{"operations_audit"}` but no reverse edge; subjectread named interface | `operations_iam/package-info.java:1`, `operations_iam/subjectread/package-info.java:1` |
| Owner-adapter precedent (owner implements operations_iam port) | `entitlement_metering/package-info.java:1` + `JooqOperationsTrialPolicyReader` |
| Current inventory: 349 production java / 239 test java / 23 main resources / 372 main total | measured `find backend/src/main/java …`; guards §11 |
| Current CI totals: 137 unit classes / 1241 unit methods + 50 IT classes / 785 IT methods = 2026; annotation lines 2027; POM 50 includes | `.github/workflows/ci.yml:165`, `:3053`–`:3071`; `backend/pom.xml:183`–`:232` |

## 4. First-principles judgment

The work unit is sound and minimal. The table-layer SELECT already exists (V001:533) and the runtime SET route already exists (PA45A). Therefore the endpoint needs **no** migration/grant/identity change — only application read code, the `Role.AUDIT` constant, route admission, and the guard/inventory bookkeeping that every Operations read slice carries. The PA44 trial-policy list is an accepted, verified, filterless list-only precedent; PA45 is its audit-shaped sibling (timestamp+UUID anchor instead of versionNo+UUID, redacted snapshot projection instead of scalar summary). Reusing the existing named interface, pool, transaction, context and cursor key ring avoids new resources and over-coupling. The only genuinely new behaviors beyond PA44 are (a) the closed redacted snapshot projection with a fail-closed unrepresentable policy, and (b) the one-directional SYSTEM nullable rule — both dictated by the frozen contract and the accepted prior-review findings, not invented.

## 5. HTTP contract and deterministic error precedence

**D1 — list-only route.** Admit exactly `GET /api/v1/operations/audit`. The frozen OpenAPI has no audit GET detail/subpath, so the GET `read` gate gains only the exact equality `"/api/v1/operations/audit".equals(path)` — no `[^/;%]+` detail regex, no prefix/startsWith/decoding/normalization. Same single exact equality in the customer pass-through (`operationsPath`). Alignment: implements only the binding capability.

**D2 — boundary admission is read-gate-only; ERROR branch stays byte-identical.** Add the single exact GET alternative to `OperationsBoundaryFilter`'s `read` expression (after the `trial-policies` alternative, before `);`) and the single exact GET equality to `CustomerBoundaryFilter`'s operations GET pass-through (retaining its nonnull `operationsPath` check and `(contextPath + operationsPath).equals(requestURI)` guard). Do **not** modify the ERROR-dispatch branch (`OperationsBoundaryFilter.java:26`–`:45`); its activations/orders pins remain literally valid. Non-GET REQUEST dispatches and rejected aliases still return generic 404 through the unchanged REQUEST read gate. Native ERROR dispatches for the new route retain pre-existing behavior; parity with the PA43 orders ERROR-concealment family is a classified residual (§13 R1), not an added criterion.

**D3 — customer pass-through is admission, not authentication.** The customer filter forwards the identical request/response/upstream `OperationsRequestPrincipal` exactly once and returns before customer trace/header/auth/body/idempotency handling. No employee/customer verifier is invoked in the pass-through; employee authentication remains solely upstream and ADMIN/OPS authority remains in the service. All other customer bytes/sources stay frozen.

**Deterministic precedence after successful boundary pass-through** (mirrors PA44 `DefaultOperationsTrialPolicyReadService.execute`/`authority`, `OperationsTrialPolicyReadRequest.parse`; resolves prior-review O1 by fixing PA44's order explicitly):

1. Resolve the lazy read service/resources and enter the guarded read-only transaction (`context.enter()`). Connection/disabled graph/missing-or-multiple service beans/role-witness failure → **503 SERVICE_UNAVAILABLE**.
2. Authority, in this exact order:
   a. Caller shape: `caller != null && employeeId != null && audience != null && !audience.isBlank()` else **503**.
   b. Audience equals `onecall:employee-session:v1` else **401 UNAUTHENTICATED**.
   c. Fetch current row `SELECT id, status, role, revision FROM operations_iam.employee_account WHERE id = CAST(? AS uuid)` under `operations_iam_role`. Missing row → **401**.
   d. Validate facts: `id` matches, `status ∈ {ACTIVE,DISABLED}`, `role ∈ {ADMIN,OPS}`, `revision >= 1`; any null/unknown/malformed → **503**.
   e. `DISABLED` → **403 FORBIDDEN**; ACTIVE ADMIN/OPS → continue.
3. Parse `RawListRequest`: only `cursor`+`limit`, single-valued, no unknown/duplicate keys; `limit` default 20, `[0-9]{1,3}` then 1–100; Accept compatible with `application/json`. Malformed → **422 VALIDATION_FAILED**. Cursor frame malformed → **400 CURSOR_INVALID**. (GET ignores `Idempotency-Key`/`Content-Type`; `x-onecall-idempotency: not-applicable`.)
4. Decode cursor (endpoint/sort/purpose-bound AES-GCM). Tamper/wrong-key/cross-endpoint → **400 CURSOR_INVALID**; decoded digest ≠ expected constant → **400 CURSOR_FILTER_MISMATCH** (codec-only seam, unreachable at real HTTP, §6).
5. AUDIT-scoped bounded keyset SELECT (§7); validate facts/projection (§8). Dependency/SQL/role/timeout/provider fault → **503**; list corruption/malformed/unrepresentable row → **500 INTERNAL** (distinct from dependency 503).
6. Assemble page; write manual safe JSON; restore role/pool (`context.exit()` in `finally`). No audit/Outbox/idempotency write on any path.

The cause-chain mapping mirrors PA44 `execute`: any `SQLException`/jOOQ or Spring `DataAccessException`/`TransactionException`/`BeansException`/`ContractRejectionException` in the cause chain → 503; a known `Failure` is rethrown; otherwise 500. A 5-second request budget (`5_000_000_000L` ns) with `budget(deadline)` checkpoints mirrors PA44 (seven checkpoints; exhaustion → 503, never a partial page).

## 6. Cursor contract

**D4 — endpoint-isolated authenticated cursor, list-only anchor.** New `OperationsAuditCursorCodec` mirrors `OperationsOrderCursorCodec`/`OperationsTrialPolicyCursorCodec` AES-GCM envelope and reuses the existing `OperationsSubjectReadProperties.cursor()` key ring (1–3 keys, 32-byte material, active key id). Constants:

- `PURPOSE = "onecall:operations-audit-list:cursor:v1"`
- `ENDPOINT = "GET /api/v1/operations/audit"`
- `SORT = "occurredAt desc, auditId desc"`

Anchor = `(occurredAt Instant, auditId UUID)`. Payload = version byte `1` + 32-byte normalized-filter digest + 8-byte `occurredAt.getEpochSecond()` + 4-byte `occurredAt.getNano()` + 16-byte UUID (most/least significant bits) = **61 bytes** (`PAYLOAD_LENGTH = 61`, mirroring `OperationsOrderCursorCodec.java:24`). AAD binds `lp(PURPOSE)`, `lp(ENDPOINT)`, `lp(SORT)` + header, so a cursor from any other endpoint/sort/purpose fails AES-GCM authentication → `CURSOR_INVALID`. Randomized 12-byte nonce; opaque base64url without padding; 1–512 chars; canonical frame re-encode check.

There are no filters, so the normalized-filter digest is a fixed endpoint-specific constant: `OperationsAuditReadRequest.emptyFilterDigest()` = SHA-256 of `lp("filters") + int(0)` (deterministic empty-filter encoding, defensive clone, mirroring PA44). The codec API is `encode(Anchor, byte[] normalizedFilterDigest)` and `decode(String, byte[] expectedFilterDigest)`; both digest arguments must be nonnull and exactly 32 bytes (structural guard → 503). The production caller (service only) always passes `emptyFilterDigest()`. A decoded digest differing from the expected constant → `CURSOR_FILTER_MISMATCH`; this branch is **unreachable at real HTTP** (every server-issued cursor carries the same constant; any tamper/cross-endpoint/wrong-key fails AES-GCM first → `CURSOR_INVALID`). One explicit codec-only test seam proves it: `OperationsAuditCursorCodecTests` encodes with a different 32-byte digest and decodes against the constant. This seam adds no production path/filter/contract field/HTTP behavior. `limit` is deliberately not bound (page-size change across pages allowed), matching PA44. Alignment: binds stable sort + last internal sort values + normalized filter digest per docs/15:258–`:260`; no offset/SQL key/HMAC/plain ID.

## 7. SQL facts and data flow

**D5 — AUDIT-scoped bounded keyset read, owner-local.** New `operations_audit/internal/operationsread/JooqOperationsAuditReader` implements `OperationsAuditReadPorts.AuditReader` (owner-adapter precedent: `entitlement_metering/internal/operationsread/JooqOperationsTrialPolicyReader`). It injects `@Qualifier("operationsSubjectReadDsl")` DSLContext and `@Qualifier("operationsSubjectReadContext")` OperationsReadContext, and runs inside `context.scoped(Role.AUDIT, …)` (which executes `SET LOCAL ROLE audit_reader_role`, asserts, and restores `operations_iam_role` in `finally`).

Exact projection SELECT (11 columns; `request_id` is **never** selected):
```
SELECT id, occurred_at, actor_type, actor_id, action_code, object_type, object_id,
       reason_code, before_snapshot, after_snapshot, trace_id
FROM audit.audit_fact
[WHERE (occurred_at, id) < (CAST(? AS timestamptz), CAST(? AS uuid))]
ORDER BY occurred_at DESC, id DESC
LIMIT ?
```
The two-column cast row-comparison keyset predicate agrees with `ORDER BY occurred_at DESC, id DESC` (precedent pinned at `OperationsTrialPolicyReadBoundaryTests.java:62`–`:63`). `fetchLimit` is `limit + 1` (sentinel), bounded `2..101`; invalid port inputs (null anchor, out-of-range fetchLimit, anchor present with null occurredAt/auditId) throw `ContractRejectionException` **before** entering owner scope (→ 503, mirroring PA44 reader). Snapshots are read as jsonb text (`row.get(..., String.class)`); `occurred_at` as `OffsetDateTime` → `Instant`. No `SELECT *`, JOIN, COUNT, OFFSET, `FOR UPDATE`/`FOR SHARE`, no write, no `request_id`.

**D6 — timestamp single-truth, local.** `occurredAt` validation is a local microsecond-precision + API-range check inside the new service (`getNano() % 1000 == 0`, range `0001-01-01T00:00:00Z`..`9999-12-31T23:59:59.999999Z`), mirroring PA44 `publishedAt`. Do **not** reference `OperationsOrderReadPorts.validInstant` (that single-truth pin is scoped to PA43 sources; cross-feature reuse over-couples) and do not create a shared generic helper. Cross-feature timestamp single-truth is deferred-with-owner (§13 R5).

**Service orchestration** (list-only, mirrors `DefaultOperationsTrialPolicyReadService.list`):
- validate `roots != null && roots.size() <= limit + 1` (else 500);
- for **every** root (including the sentinel): nonnull `auditId`/`occurredAt`, strict descending `(occurredAt, unsigned auditId)` order via `Long.compareUnsigned` on most/least-significant bits, and strict relation to the incoming anchor (else 500). The sentinel contributes only `hasMore`/order integrity — **not** full projection validation;
- `hasMore = roots.size() > limit`; emitted = first `min(roots.size(), limit)` rows;
- per-row contract validation (§8) applies **only to emitted rows** (`emitted.forEach(validate)`), resolving prior-review F3's sentinel-scope question;
- empty emitted → `(items:[], nextCursor:null, hasMore:false)`;
- `nextCursor` nonnull **only** when `hasMore`, encoding the last **emitted** anchor; the sentinel is never emitted.

Exact tail matrix: empty → `([], null, false)`; `total < limit` → `(total, null, false)`; `total == limit` → `(limit, null, false)`; `total == limit + 1` → page 1 `(limit, non-null, true)`, page 2 via that cursor `(1, null, false)`. Never Java re-sort. The same-`occurredAt` UUID tie-break is reachable in real PostgreSQL (no unique constraint on `occurred_at`); ITs seed an equal-`occurredAt` group of at least `limit + 2` rows so it necessarily straddles a page boundary, and assert the union of pages equals all seeded rows in exact `occurredAt desc, unsigned auditId desc` order with no duplicates/skips (assert against **observed** UUID ordering, never pre-selected values, since `id` is `gen_random_uuid()`).

## 8. Exact projection and closed snapshot validation

**D7 — frozen records, maximum 11 fields.** New `OperationsAuditReadService` (in `operations_iam/subjectread`, exported via the existing `operations-subject-read` named interface) declares:

- `RedactedAuditSnapshot(@JsonInclude(NON_NULL) String status, @JsonInclude(NON_NULL) Integer revision, @JsonInclude(NON_NULL) String reasonCode)` — exactly 3 components; closed object; at least one present (`minProperties:1`).
- `AuditFact(UUID auditId, Instant occurredAt, String actorType, @JsonInclude(ALWAYS) UUID actorId, String actionCode, String objectType, @JsonInclude(ALWAYS) UUID objectId, @JsonInclude(ALWAYS) String reasonCode, @JsonInclude(ALWAYS) RedactedAuditSnapshot beforeSnapshot, @JsonInclude(ALWAYS) RedactedAuditSnapshot afterSnapshot, @JsonInclude(ALWAYS) String traceId)` — exactly 11 components; required 9 (all except the two snapshots).
- `AuditFactPage(List<AuditFact> items, @JsonInclude(ALWAYS) String nextCursor, boolean hasMore)` — exactly 3 components; `List.copyOf`.
- `RawListRequest(Map<String,List<String>> query, List<String> accept)` with defensive copies and redacted `toString` (PA44 shape).

**Per-row scalar validation (one-directional nullable rule — fixes prior-review PA45A-03 / F2).** Malformed → 500 INTERNAL, never partial/coerced:
- `actorType ∈ {ACCOUNT,EMPLOYEE,SERVICE,SYSTEM}`;
- `actorId == null ⇒ actorType == SYSTEM` (else 500). A SYSTEM row **may** carry a non-null UUID and is emitted as stored — the contract is one-directional ("null only when SYSTEM"), NOT "null iff SYSTEM". Do not reject a contract-valid SYSTEM-with-id row;
- `objectId == null ⇒ objectType == SYSTEM` (else 500); SYSTEM may carry a non-null UUID;
- `actionCode` matches `^[A-Z][A-Z0-9_]{1,127}$` (length 2–128);
- `objectType` length 1–64 non-blank;
- `reasonCode` null or length 1–128; `traceId` null or length 1–128;
- `occurredAt` microsecond precision + API range (§7 D6).

Nullable scalars `actorId`/`objectId`/`reasonCode`/`traceId` are always emitted (null when absent) to match the frozen required-nullable semantics. Non-SYSTEM-with-null-id is storage-impossible (V001:409/:412) but the service still enforces the implication fail-closed.

**D8 — closed redacted snapshot projection (uniform fail-closed — fixes prior-review PA45A-04 / F3).** For each of `beforeSnapshot`/`afterSnapshot`, the service receives the raw jsonb text (nullable) from the port and projects:

1. **SQL NULL → emit null** (genuinely absent; the only case that emits null).
2. Parse with the controller-equivalent `JsonMapper` (`DateTimeFeature.WRITE_DATES_AS_TIMESTAMPS` disabled). A **non-object node** (storage-legal `array`, per V001:414–`:415`) is **unrepresentable → 500 INTERNAL** (fail-closed). It is **never** laundered into null, because null would falsely assert "no state was recorded" (OpenAPI `:5997`–`:6005` `oneOf:[RedactedAuditSnapshot,null]`). Scalars are storage-impossible.
3. From an object node, admit **only** the keys `status`, `revision`, `reasonCode`. Every other key (identifiers, PII, nested maps, `enc` ciphertext envelopes, provider/credential/recording fields) is ignored and never emitted (this is the designed redaction; the snapshot remains non-null).
4. Validate each admitted key present: `status` textual length 1–64; `revision` integral JSON number (no fraction) ≥ 0; `reasonCode` textual length 1–64. A present admitted key with a wrong type/bound is a malformed row → **500 INTERNAL** (fail-closed; never coerce or drop silently). `audit.append_fact` does not type-check these three keys, so a storage-legal but contract-invalid admitted value yields 500 by design (§13 R6).
5. If **zero** admitted keys remain (object with only non-admitted keys) → **unrepresentable → 500 INTERNAL** (fail-closed; `minProperties:1` forbids `{}`, and null would misrepresent stored content as absent). Otherwise build `RedactedAuditSnapshot` with only the present admitted fields.

This makes the policy **uniform**: any non-null stored snapshot that cannot be projected to a valid non-null `RedactedAuditSnapshot` (array, zero-admitted object, wrong-typed admitted value) is fail-closed 500; only SQL NULL emits null. The lossiness/availability consequence (one unrepresentable row permanently hides the older tail because the cursor only advances from emitted rows) is disclosed as §13 R6 with the Controller accepting it; the compensating `SECURITY_REDACTION_BLOCKED` signal is deferred with R4. `beforeSnapshot`/`afterSnapshot` are always emitted as keys on `AuditFact` (null only for SQL NULL), satisfying the frozen optional-nullable allowance deterministically.

Serialization is pinned: the controller builds its mapper exactly like PA44 (`JsonMapper.builder().disable(DateTimeFeature.WRITE_DATES_AS_TIMESTAMPS).build()`, `OperationsTrialPolicyReadController.java:29`) so a non-null `occurredAt` is a JSON string in ISO-8601 UTC with a `Z` suffix (microsecond precision is an upper bound, not a fixed 6-digit requirement — whole-second instants may omit the fraction; resolves prior-review B O3). UUID strings, integral safe JSON numbers; immutable records/`List.copyOf`; no database records/maps/raw JSON. Tests compare actual key/required sets against frozen OpenAPI `AuditFact`/`AuditFactPage`/`RedactedAuditSnapshot` properties/required, not merely counts. Never expose `request_id`, raw/internal snapshots, credentials, tokens, provider fields or unrelated IDs.

## 9. Module, role and database boundaries

**Module ownership/direction.** `operations_audit` owns `audit.audit_fact` (docs/14:358). The owner adapter `operations_audit/internal/operationsread/JooqOperationsAuditReader` implements the `operations_iam::operations-subject-read` port `OperationsAuditReadPorts.AuditReader`. `operations_audit/package-info.java` changes `allowedDependencies = {}` → `{"operations_iam::operations-subject-read"}`. This adds exactly **one** observed directed edge `operations_audit -> operations_iam` (discovered-edge multiset 14 → 15). `operations_iam`'s declared-but-unused `{"operations_audit"}` creates no reverse edge (no `operations_iam` production type references `operations_audit`); `ModuleBoundaryTests`/`modules.verify()` derive the graph from actual dependencies, so no Modulith cycle. The service/ports/records live in `operations_iam/subjectread` (the existing named interface — no new named interface). This mirrors the accepted `entitlement_metering`/`catalog_order`/`evidence`/`ivr`/`subject_number`/`activation_consent` owner-adapter precedent exactly.

**Role use (PA45A).** `OperationsReadContext.Role` gains exactly one constant `AUDIT("audit_reader_role")` (6 → 7 values). No switch over `Role` exists; this is a constant-only change. `context.scoped(Role.AUDIT, …)` executes `SET LOCAL ROLE audit_reader_role` via the PA45A SET-only edge. `audit_reader_role` is the fifth shared-context target (docs/17 PA45A `:24`), NOT a tenth ACL-monitored effective role; the 449-tuple oracle and `effective_roles=9` are unchanged. No new role/login/membership/grant.

**Database boundary / no-migration proof.** Read only `audit.audit_fact` under `audit_reader_role` (SELECT-only, V001:533). The login has no direct table privilege (without SET, direct SELECT stays 42501). Inside the read-only transaction a write attempt fails 25006 (read-only wrapper); the reader role's missing write ACL (42501) is proven on a writable direct connection. V001–V020 bytes, the PA25 script, the 449-tuple oracle, the 7-login/8-SET/12-membership graph, all indexes and the OpenAPI are byte-frozen. No V021, no schema/grant/role/pool/index/ACL change. The existing `operationsSubjectReadDataSource` pool (max 4), `operationsSubjectReadTransactionTemplate` (read-only REQUIRES_NEW/REPEATABLE_READ, `setTimeout(5)`) and `operationsSubjectReadContext` are reused unchanged.

## 10. Implementation slice (exactly one)

**Slice S1 — `pa45-audit-read-end-to-end`.** One end-to-end implementation slice delivering the complete `GET /api/v1/operations/audit` capability and all its guard/inventory bookkeeping.

- **Objective / expected outcome:** a working, zero-write, ADMIN/OPS-only audit read endpoint with the exact frozen projection, tamper-evident keyset paging, fail-closed unrepresentable-snapshot policy, and full role/session/backend/pool restoration; all affected guards/CI/POM/docs re-pinned; the focused and full validation suites green.
- **Prerequisites/dependencies:** merged PA45A identity graph (present at baseline); frozen OpenAPI/V001–V020/PA25 (read-only). No other work unit is required first.
- **Allowed files:** exactly the 40 paths in §11. No other path may be created or modified.
- **Exact allowed changes:** the 8 new production files (§5–§9 shapes), the 4 production edits (`Role.AUDIT`, two GET literals, `operations_audit` allowedDependencies), the 11 new test files, the 14 guard/test edits, CI pa45 additions + totals, POM +2 includes, README PA45 section. No migration/grant/role/pool/index/ACL/OpenAPI change; no ERROR-branch change; no unrelated refactor.
- **Internal work order (sequenced within the single slice, not separate slices):** (a) contract records/ports (`OperationsAuditReadService`/`Ports`) → (b) cursor codec + request → (c) service + owner reader + `Role.AUDIT` → (d) filter/controller/configuration/module edge → (e) unit/web/boundary/IT tests + fixtures → (f) guard/hash/count/CI/POM/README bookkeeping.
- **Non-goals:** everything in §2; no future-slice work pulled forward; no access-event persistence.
- **Completion signal:** all §12 validations pass; the §16 completion report is produced with measured hashes/counts; zero writes proven; the access-event deferral restated verbatim.
- **Stop condition:** if any required change falls outside the §11 allowlist, or a frozen input (OpenAPI/V001–V020/PA25/docs/17 current boundary) would need editing, or a blocking open question (§13) arises, STOP and report — do not silently expand scope.

**Why the slice count cannot be reduced below one, and why a second slice is not warranted.** There is exactly one endpoint with one read path and no filters/mutations; every layer (route admission, authority, cursor, AUDIT-scoped read, projection, page assembly) serves the single binding capability and has no independently verifiable sub-behavior. The PA45A identity prerequisite was already a separate, merged work unit. Splitting S1 by layer/file/owner/mechanical step would be a mechanical split, not a behavioral boundary, and would multiply gate cost without reducing implementation risk — exactly what Gateflow's plan gate forbids. The internal work order (a)–(f) is a sequence within one implementation pass and one review pass, matching the accepted PA44 single-slice precedent. Hence **one** slice.

## 11. Complete exact path allowlist (40 paths) and bookkeeping

Derived mechanically (§0): raw + canonical-LF SHA256 of each touched production file grepped across `backend/src/test` + `.github`; every numeric inventory pin grepped; every `Role.values()` consumer enumerated. **No other path may be created or modified.** Paths are relative to the repo root unless noted.

### 11.1 New production (8)
1. `backend/src/main/java/com/onecall/core/operations_iam/subjectread/OperationsAuditReadService.java`
2. `backend/src/main/java/com/onecall/core/operations_iam/subjectread/OperationsAuditReadPorts.java`
3. `backend/src/main/java/com/onecall/core/operations_iam/internal/auditread/OperationsAuditReadRequest.java`
4. `backend/src/main/java/com/onecall/core/operations_iam/internal/auditread/OperationsAuditCursorCodec.java`
5. `backend/src/main/java/com/onecall/core/operations_iam/internal/auditread/DefaultOperationsAuditReadService.java`
6. `backend/src/main/java/com/onecall/core/operations_iam/internal/auditread/OperationsAuditReadConfiguration.java`
7. `backend/src/main/java/com/onecall/core/operations_iam/internal/web/OperationsAuditReadController.java`
8. `backend/src/main/java/com/onecall/core/operations_audit/internal/operationsread/JooqOperationsAuditReader.java`

### 11.2 Modified production (4)
9. `backend/src/main/java/com/onecall/core/operations_iam/subjectread/OperationsReadContext.java` — add `AUDIT("audit_reader_role")`.
10. `backend/src/main/java/com/onecall/core/operations_iam/internal/web/OperationsBoundaryFilter.java` — add `|| "/api/v1/operations/audit".equals(path)` to the read gate.
11. `backend/src/main/java/com/onecall/core/customer_iam/internal/web/CustomerBoundaryFilter.java` — add `|| "/api/v1/operations/audit".equals(operationsPath)` to the GET pass-through.
12. `backend/src/main/java/com/onecall/core/operations_audit/package-info.java` — `allowedDependencies = {"operations_iam::operations-subject-read"}`.

### 11.3 New test files (11)
Unit suites (7):
13. `backend/src/test/java/com/onecall/core/operations_iam/internal/auditread/OperationsAuditReadRequestTests.java`
14. `backend/src/test/java/com/onecall/core/operations_iam/internal/auditread/OperationsAuditCursorCodecTests.java`
15. `backend/src/test/java/com/onecall/core/operations_iam/internal/auditread/OperationsAuditReadServiceTests.java`
16. `backend/src/test/java/com/onecall/core/operations_audit/internal/operationsread/JooqOperationsAuditReaderTests.java`
17. `backend/src/test/java/com/onecall/archtests/OperationsAuditReadWebTests.java`
18. `backend/src/test/java/com/onecall/archtests/OperationsAuditReadConfigurationTests.java`
19. `backend/src/test/java/com/onecall/archtests/architecture/OperationsAuditReadBoundaryTests.java`

Container IT suites (2):
20. `backend/src/test/java/com/onecall/archtests/container/OperationsAuditFactsReadIT.java`
21. `backend/src/test/java/com/onecall/archtests/container/OperationsAuditReadRoleLeastPrivilegeIT.java`

Non-suite helpers (2, no `@Test`; counted in the test-file inventory only):
22. `backend/src/test/java/com/onecall/archtests/operations/OperationsAuditReadTestProviders.java`
23. `backend/src/test/java/com/onecall/archtests/container/OperationsAuditReadFixture.java`

### 11.4 Modified guards/tests (14)
24. `backend/src/test/java/com/onecall/archtests/architecture/ModuleBoundaryTests.java` — `EXPECTED_ALLOWED` `operations_audit` → `Set.of("operations_iam::operations-subject-read")`; discovered-edge multiset 14 → 15 (add one `"operations_iam"`).
25. `backend/src/test/java/com/onecall/archtests/architecture/OperationsIvrSessionReadBoundaryTests.java` — add `OperationsAuditReadRoleLeastPrivilegeIT.java` to the role-loop scan list (`:86`); edge count 14 → 15 (`:96`); re-pin `backend/README.md` current LF hash + 28-entry composite (`:279`, `:304`).
26. `backend/src/test/java/com/onecall/archtests/architecture/OperationsTrialPolicyReadBoundaryTests.java` — edge count 14 → 15 (`:143`).
27. `backend/src/test/java/com/onecall/archtests/architecture/CustomerOrderCreationBoundaryTests.java` — edge count 14 → 15 (`:35`); production/test counts 349/239 → 357/250 (`:100`); POM includes 50 → 52 (`:108`).
28. `backend/src/test/java/com/onecall/archtests/architecture/CustomerOrderReadBoundaryTests.java` — counts 349/239 → 357/250 (`:82`/`:85`); CI literals (`current_method_totals`, `current_line_scan_total`, `len(unit_expected)`, `len(container_expected)`, `len(includes)`, `exact_inventory` totals).
29. `backend/src/test/java/com/onecall/archtests/architecture/CustomerCatalogOfferReadAclBoundaryTests.java` — aggregates 370 → 378 (`:93`) and 372 → 380 (`:136`) + manifest hashes; count 349 → 357 (`:132`); unit/integration/annotations 1241/785/2027 → new (`:148`); method-identity-set digest (`:149`); CI literals (`:150`).
30. `backend/src/test/java/com/onecall/archtests/architecture/EvidenceRoleIvrAssociationAclBoundaryTests.java` — aggregate 369 → 377 (`:102`) + manifest hash; CI literals (`:149`).
31. `backend/src/test/java/com/onecall/archtests/architecture/OperationsCatalogDraftBoundaryTests.java` — counts 349/239 → 357/250 (`:16`).
32. `backend/src/test/java/com/onecall/archtests/architecture/OperationsCatalogVersionBoundaryTests.java` — counts 349/239 → 357/250 (`:10`).
33. `backend/src/test/java/com/onecall/archtests/architecture/OperationsOrderReadBoundaryTests.java` — `EXPECTED_READ`/`CUSTOMER_EXPECTED_GET`/`READ_ROUTES` add the audit route; re-pin `EXPECTED_NO_ERROR_DELTA_SHA256` (`:226`) and `EXPECTED_PROBE_REQUIRED_ERROR_DELTA_SHA256` (`:227`); customer baseline `4c254b85…` (`:429`) stays frozen; ERROR branch byte-frozen.
34. `backend/src/test/java/com/onecall/archtests/OperationsCatalogProductReadConfigurationTests.java` — re-pin `OperationsReadContext.java` canonical-LF SHA256 (`:33`).
35. `backend/src/test/java/com/onecall/core/operations_iam/internal/subjectread/OperationsSubjectReadServiceTests.java` — `Role.values()` `containsExactly` adds `AUDIT` (`:165`).
36. `backend/src/test/java/com/onecall/archtests/container/CustomerCatalogOfferReadPrivilegesIT.java` — historical `operationsPoolProof` loop (`:552`) enumerates the six historical roles explicitly (SUBJECT, ACTIVATION, TRIAL, EVIDENCE, ORDER, IVR), excluding AUDIT; the historical 7-SET/11-edge graph and `set_option` count `7` (`:527`) stay frozen (PA45A-PLAN-F04 rule).
37. `backend/src/test/java/com/onecall/archtests/container/OperationsIvrSessionReadsIT.java` — re-pin `backend/README.md` current LF hash + 28-entry composite (`:259`, `:283`); historical 27-pin aggregate `738652e4…` stays frozen.

### 11.5 CI / POM / docs (3)
38. `.github/workflows/ci.yml` — add `pa45_unit_additions`/`pa45_container_additions`; merge into expected maps; strip pa45 names before pa44 in the per-class loop; update early gate (`:165`), `current_method_totals`/`current_line_scan_total`/`len(unit_expected)`/`len(container_expected)`/`len(includes)`/`exact_inventory` totals/prints (`:3053`–`:3071`).
39. `backend/pom.xml` — add `<include>**/OperationsAuditFactsReadIT.java</include>` and `<include>**/OperationsAuditReadRoleLeastPrivilegeIT.java</include>` (50 → 52).
40. `backend/README.md` — add a `## PA45 Operations Audit Read Foundation — 2026-11-30` section after the PA45A section (`:195`) and before `<!-- PA36 HISTORICAL BODY -->` (`:227`); historical representation stays byte-identical.

### 11.6 Verified-unaffected holders (mechanical sweep covered; NO change)
- `EvidenceRoleIvrAssociationAclIT.java:796` — `Role.values()` loop against the **current** 8-SET graph; AUDIT is reachable via the PA45A edge, no count assertion → unchanged.
- `CustomerApiBoundaryTests.java:155` and `CustomerOrderCreationBoundaryTests.java:29` — `modules.stream().count()` is the **module** count (14 modules), not the edge count → unchanged.
- `OperationsActivationReadsIT.java` — pins docs/17 current LF hash `9f5590b0…` and the historical 21-entry manifest; neither changes → unchanged.
- `ProductionDatabaseIdentityProvisioningIT.java`, `PostgresContainerIT.java` — already contain `audit_reader_role` (PA45A); no identity change → unchanged.
- `OperationsSubjectReadBoundaryTests.java`, `OperationsSubjectReadPersistenceConfiguration.java` — pool/timeout/context pins unchanged → unchanged.
- `CustomerBoundaryFilter.java` / `operations_audit/package-info.java` — no individual hash holders beyond the route census in `OperationsOrderReadBoundaryTests` → no extra guard.
- All frozen inputs (OpenAPI `ce8de66d…`, V001–V020, PA25 `798c586a…`, docs/17 `9f5590b0…`, runbook `71e1943d…`) — byte-frozen.

### 11.7 Inventory deltas (re-measured at implementation, not hard-coded)
| Quantity | Before | After | Delta |
| --- | --- | --- | --- |
| Production `.java` | 349 | 357 | +8 |
| Test `.java` | 239 | 250 | +11 |
| Main resources | 23 | 23 | 0 |
| Main total (java+resources) | 372 | 380 | +8 |
| Aggregate excl V019/V020 | 370 | 378 | +8 |
| Aggregate excl V018/V019/V020 | 369 | 377 | +8 |
| Discovered module edges | 14 | 15 | +1 |
| `OperationsReadContext.Role` values | 6 | 7 | +1 (AUDIT) |
| Unit classes / methods | 137 / 1241 | 144 / 1281 | +7 / +40 |
| IT classes / methods | 50 / 785 | 52 / 798 | +2 / +13 |
| Annotation line scan | 2027 | 2080 | +53 |
| POM failsafe includes | 50 | 52 | +2 |

The exact final manifest hashes, method-identity-set digest, filter variant hashes, `OperationsReadContext` LF hash, README LF hash and 28-entry composite are **measured at implementation** using the existing guard algorithms (the accepted PA44/PA45A convention), then re-pinned. The method-name inventory in §12 determines the CI pa45 additions; the deltas above follow from it and are verified by re-measurement. The single allowlist number (40) is identical in §10, §11, §13 and §16.

## 12. Test and validation matrix

### 12.1 New unit-suite method inventory (determines CI `pa45_unit_additions`)

**`OperationsAuditReadRequestTests`** (4): `defaultsBoundsAndCardinalityAreExact`, `emptyFilterDigestIsFixedThirtyTwoBytesAndIndependentOfLimitAndCursor`, `malformedLimitBeatsCursorAndUnknownKeysAreNotFilters`, `acceptSpecificityAndRedactionRemainFrozen`.

**`OperationsAuditCursorCodecTests`** (6): `authenticatedRoundTripIsRandomizedOpaqueAndLimitIndependent`, `digestMismatchSeamIsFilterMismatchOnlyAfterAuthentication`, `structuralDigestGuardsRejectNullAndWrongLengthAtTheSeam`, `canonicalFrameAndAnchorValidationAreStrict`, `uuidSignBoundaryAnchorsRoundTripWithUnsignedOrdering`, `rotationRetainsOnlyExplicitKeysAndConfigurationFailsClosed`.

**`OperationsAuditReadServiceTests`** (14): `authorityPrecedesParsingPropertiesAndOwners`, `activeAdminAndOpsUseCurrentRowAndExactProjection`, `emptyPageNeverResolvesOwnerAndMissingPropertiesUnavailable`, `projectionClassesProjectAsStoredIncludingSystemWithNonNullId`, `malformedFactsAreInternalAndDependencyUnavailable`, `sentinelOnlyDeterminesOrderingAndHasMore`, `sameOccurredAtUuidTieBreakAndStrictOrderUseUnsignedFakeFacts`, `tailMatrixPinsNextCursorAndHasMoreForEmptyBelowEqualAndAboveLimit`, `transactionCompletionAndRoleCleanupOverrideDomainOrSuccess`, `ownerPortContractRejectionIsServiceUnavailableNotInternal`, `nonPortIllegalArgumentFailuresRemainInternalNotServiceUnavailable`, `budgetExhaustionAtEntryAuthorityFetchAndCompletionNeverEmitsPartialPage`, `fiveSecondRequestBudgetIsExactAndStrictAtTheListFetchCheckpoint`, `unrepresentableSnapshotsAreFailClosedInternalNeverAbsent`.

**`JooqOperationsAuditReaderTests`** (2): `allPredicatesAreBoundAndOwnerScopeIsRestoredByContext`, `invalidPortInputsNeverEnterOwnerScope`.

**`OperationsAuditReadWebTests`** (6): `exactFrozenPageAndFactKeysPassThroughRealFilterChain`, `rejectedRoutesAndMethodsNeverAuthenticateOrResolveAuditPorts`, `authenticationAuthorityAndValidationPrecedenceHaveExactMappings`, `customerPassThroughPreservesIdentityAndSentinelsAndNeverVerifiesCustomer`, `occurredAtSerializesAsIsoUtcStringAndDependencyResponsesAreSanitized`, `errorDispatchPreservesExistingBehaviorAndNeverConcealsCanonicalGetFailures`.

**`OperationsAuditReadConfigurationTests`** (2): `persistenceConfigurationIsLazyConditionalAndReusesExistingResources`, `listWithoutWebOrPurchaseGraphUsesOnlyAuditScope`.

**`OperationsAuditReadBoundaryTests`** (6): `exactProductionAllowlistAndOwnerOnlySqlStayBounded`, `namedInterfacePortAndExactResponseRecordsAreFrozen`, `auditAdmissionIsExactGetOnlyAndErrorBranchRemainsFrozen`, `frozenOpenApiPropertiesRequiredSetsAndMigrationsRemainExact`, `localTimestampValidationDoesNotReusePa43InstantTruth`, `auditOwnerEdgeAndReusedResourcesAreExact` (asserts the single new `operations_audit -> operations_iam` edge, edge total 15, `operations_audit` allowedDependencies, reused pool/transaction/context, 23 resources).

Unit method subtotal U = 4+6+14+2+6+2+6 = **40**.

### 12.2 New container-IT method inventory (determines CI `pa45_container_additions`)

**`OperationsAuditFactsReadIT`** (9): `bothEmployeeRolesReadExactProjectionAndCurrentAuthority`, `tailMatrixAndProjectionClassesAreExactOnPostgres16`, `cursorPagingRemainsStableAcrossLimitAndEmployeeChanges`, `authorityValidationAndDependencyFailuresAreSanitizedAndWriteNothing`, `rejectedRoutesAndMethodsReturnGeneric404WithoutBusinessPorts`, `explainsActualPreparedQueryWithAuditScopedReadOnlyTransaction`, `equalOccurredAtGroupCrossesPageBoundaryWithUnsignedUuidTieBreak`, `requestIdCanaryNeverAppearsAndRawSnapshotsAreNeverReturned`, `unrepresentableSnapshotRowIsFailClosedFiveHundredInIsolatedDataset`.

**`OperationsAuditReadRoleLeastPrivilegeIT`** (4): `provisionedLoginHasExactlyExistingSafeSetEdgesAndNoDirectObjectAccess`, `readOnlyTransactionDeniesWritesAndRowLocksWithoutPretendingOwnersAreReadOnly`, `auditScopeWitnessesOneReadOnlyRepeatableReadBackendAndRestoresAfterFailure`, `constraintsRejectImpossibleAuditFactsWithoutDisablingAnything`. This IT contains **exactly one** `for (var role : List.of(OperationsReadContext.Role.AUDIT))` loop (the scan-pattern constraint in `OperationsIvrSessionReadBoundaryTests:86`–`:93`), so the exercised-role union covers all 7 `Role.values()`.

Container method subtotal C = 9+4 = **13**.

### 12.3 Fixture design and isolation (`OperationsAuditReadFixture`)

Mirrors `OperationsTrialPolicyReadFixture` (base `CustomerBusinessNumbersFixture`, PA25-provisioned `pa36_operations`, synthetic employee sessions admin/ops/disabled/missing/wrong-audience, `ErrorWitness`, pool `clean()` witness). `reset()` TRUNCATEs `operations_iam.employee_account, audit.audit_fact, platform.outbox_event CASCADE` as superuser (TRUNCATE is not blocked by the row-level immutable trigger) and re-seeds employees. Seeds audit facts **only** through `audit.append_fact` (the sole write path), so every storage CHECK applies.

**Seed classes (valid dataset — used by traversal/tie-break/projection/tail methods):**
- distinct-`occurredAt` rows across multiple pages;
- an equal-`occurredAt` group of at least `limit + 2` rows (distinct `gen_random_uuid()` ids) that necessarily straddles a page boundary;
- SYSTEM actor/object rows with **null** ids, and a SYSTEM row carrying **non-null** actor/object UUIDs (proves the one-directional rule, emitted as stored);
- null/non-null `reasonCode`/`traceId`;
- snapshot classes: SQL NULL; object with admitted keys (`{"status":"SUSPENDED","revision":2,"reasonCode":"X"}`); object with admitted + non-admitted keys (e.g. catalog-draft shape `{"productId":…,"versionNo":…,"saleStatus":"DRAFT","revision":N,"snapshotSha256":…}` → projects `{"revision":N}`); `enc`-envelope/unknown-key-only values that are redacted.
- a distinctive non-null `request_id` canary (e.g. `PA45-REQ-CANARY-<uuid>`) on at least one row.

**Isolation rule (fixes prior-review F3):** full-page traversal, union-equals-all-seeded, tie-break and tail-matrix assertions run in methods whose dataset contains **only valid rows**. The deliberate-500 case (`unrepresentableSnapshotRowIsFailClosedFiveHundredInIsolatedDataset`) runs in a **separate `@Test` method** with its own `reset()`-clean dataset, seeding one unrepresentable row (a storage-legal `array` snapshot, e.g. `[{"status":"SUSPENDED"}]`, and/or a zero-admitted object) placed mid-stream; it asserts 500 INTERNAL, that no partial page is emitted, and that no cursor past the unrepresentable row is obtainable (the older tail is hidden — §13 R6). Because `reset()` TRUNCATEs between methods, the valid-traversal and deliberate-500 datasets never coexist; the immutable trigger forbids DELETE, so per-method TRUNCATE isolation is the only mechanism and is sufficient. The sentinel (limit+1) row requires only nonnull `occurredAt`/`auditId` + ordering; §8 projection validation covers only emitted ≤limit rows.

**Required real-HTTP/database assertions:** exact `AuditFactPage`/`AuditFact`/`RedactedAuditSnapshot` key/required sets vs frozen OpenAPI; `request_id` canary string appears nowhere in any response body or problem detail; raw snapshot content/`enc` values never appear; pinned tail matrix; union of pages equals all seeded valid rows in exact `occurredAt desc, unsigned auditId desc` order (no duplicates/skips); equal-`occurredAt` unsigned-UUID tie-break across a page boundary; ADMIN/OPS succeed, DISABLED 403, missing/wrong-audience 401, malformed facts 503; cursor tamper/cross-endpoint 400; role/session/backend/pool restoration and zero writes (business + security inventory unchanged before/after); `EXPLAIN` shows the AUDIT-scoped read-only REPEATABLE_READ keyset plan; write attempts inside the read-only transaction → 25006, reader-role write ACL denial → 42501 on a writable connection; direct login SELECT without SET → 42501.

### 12.4 Validation commands (run from `backend/` unless noted)

Focused fast loop — unit-only (Surefire `-Dtest=… test`). It includes the 7 new unit suites plus **all 12 breaking unit guards** (fixes prior-review PA45A-01 false-green). The 2 breaking IT guards (`CustomerCatalogOfferReadPrivilegesIT`, `OperationsIvrSessionReadsIT`) and the 2 new ITs are Failsafe suites and are validated by the full `-Pcontainer-smoke verify` below, not by this unit loop; a green focused loop alone is never sufficient:
```
./mvnw -B -ntp -Dtest=OperationsAuditReadRequestTests,OperationsAuditCursorCodecTests,OperationsAuditReadServiceTests,JooqOperationsAuditReaderTests,OperationsAuditReadWebTests,OperationsAuditReadConfigurationTests,OperationsAuditReadBoundaryTests,OperationsSubjectReadServiceTests,OperationsCatalogProductReadConfigurationTests,ModuleBoundaryTests,OperationsIvrSessionReadBoundaryTests,OperationsTrialPolicyReadBoundaryTests,OperationsOrderReadBoundaryTests,CustomerOrderCreationBoundaryTests,CustomerOrderReadBoundaryTests,CustomerCatalogOfferReadAclBoundaryTests,EvidenceRoleIvrAssociationAclBoundaryTests,OperationsCatalogDraftBoundaryTests,OperationsCatalogVersionBoundaryTests test
```
Full container + module + inventory gate (CI equivalent):
```
./mvnw -B -ntp -Pcontainer-smoke verify
```
OpenAPI contract regression (repo root; CI `contract-regressions` job, `.github/workflows/ci.yml:3707`–`:3714`):
```
cd api/openapi && npm ci && npm run check:s3
```
Expected: focused loop green; full `verify` green with the re-measured inventory (144/1281 + 52/798 = 196/2079; annotation lines 2080; POM 52; production 357 / test 250 / main total 380; aggregates 378/377; edges 15); `check:s3` green (OpenAPI unchanged). Zero skips/errors/failures. The exact totals are confirmed by the CI inventory step re-measurement, not assumed.

## 13. Residual risks, open questions, and accepted prior-review findings

### 13.1 Residual risks (classified)
- **R1 — ERROR-dispatch parity (deferred-with-owner → later Operations hardening).** The new route's native ERROR dispatch retains pre-existing behavior; parity with the PA43 orders ERROR-concealment family is not added as a criterion. Same class as the accepted PA44 residual; no new risk category.
- **R2 — index/performance (covered by existing design).** `ix_audit_occurred_at` leading key + 2000ms statement timeout + bounded `limit+1`; the `auditId` tie-break is unindexed but bounded. Acceptable; tracked with production enablement.
- **R3 — final inventory values (fixed in current slice by re-measurement).** Exact hashes/totals are re-derived at implementation using the existing guard algorithms; the 40-path allowlist and deltas are verified by a fresh holder sweep returning an empty unlisted set.
- **R4 — audit access-event conformance (deferred-with-owner → PA45/Security + a later, separately confirmed audit access-event persistence/database work unit).** This zero-write slice intentionally does **not** emit `AUDIT_READ` or `AUDIT_READ_DENIED` (docs/17:643, `:668`–`:669`), and does **not** invoke/write `SECURITY_SENSITIVE_READ` (`:671`) or `SECURITY_REDACTION_BLOCKED` (`:672`). Frozen docs/17 remains unamended. The endpoint is **not** conformant to those access-event design rows and **no production readiness is claimed**. Production enablement is gated on closing the access-event work unit. The §16 completion report restates this deferral set verbatim.
- **R5 — timestamp single-truth (deferred-with-owner → later Operations contract-hardening).** Local `occurredAt` validation deliberately avoids reusing `OperationsOrderReadPorts.validInstant` (anti-over-coupling); cross-feature single-truth is a later concern.
- **R6 — unrepresentable snapshot availability (accepted consequence, Controller-visible).** A storage-legal but unrepresentable snapshot (array / zero-admitted object / wrong-typed admitted value) yields fail-closed 500; because the cursor only advances from emitted rows and there is no filter/offset, one such row permanently hides the older tail through this interface. This is the deliberate uniform fail-closed choice (§8 D8) that never misrepresents stored content as absent; the compensating `SECURITY_REDACTION_BLOCKED` signal is deferred with R4. The Controller accepts this consequence; the IT proves the end-to-end behavior including what the client can still reach.
- **R7 — shared snapshot semantics (documentation-only).** `audit_reader_role` and `operations_iam_role` share the same REPEATABLE READ transaction snapshot (enter→scoped order guaranteed by `OperationsReadContext`); the completion report cites the pool witness, no new path.

### 13.2 Open questions
- None blocking. The prior-review O1 (audience ordering) is resolved by fixing PA44's order in §5; O2 (exactly-one-loop) is resolved in §12.2; O3 (OpenAPI job in local validation) is resolved by including `check:s3` in §12.4. The prior B1 identity blocker is **resolved by merged PA45A** (the SET edge exists); no fixture-only/inert-endpoint option is needed.

### 13.3 Accepted prior-review findings → disposition in this plan
- **PA45A-01 / B-F1 (allowlist incomplete; false-green focused loop):** addressed by the mechanical holder sweep (§0, §11) yielding the complete 40-path allowlist including every `Role.values()` proof and every hash/count/inventory consumer; the focused command (§12.4) includes every breaking guard.
- **PA45A-02 / B-F4 (B1 identity blocker; under-scoped options):** resolved upstream by merged PA45A; this plan uses the real provisioned SET edge (§9), no ACL change, no inert endpoint.
- **PA45A-03 / B-F2 ("null iff SYSTEM" over-strict; permanent 500 on valid rows):** fixed by the one-directional rule (§8 D7) + SYSTEM-with-non-null-id seed/assertion (§12.3).
- **PA45A-04 (array→null misrepresentation; asymmetric policy):** fixed by the uniform fail-closed policy (§8 D8) + R6 disclosure + isolated IT proof.
- **PA45A-05 (access-event deferral not recorded/enumerated):** fixed by R4 enumerating all four rows and the §16 verbatim restatement; Control already records scope option A.
- **PA45A-06 / B-F3 (seeding cannot prove canary/tie-break-crossing/500; fixture conflict; sentinel scope):** fixed by the request_id canary, the ≥limit+2 equal-`occurredAt` crossing group, the isolated deliberate-500 dataset, and the emitted-only projection-validation scope (§7, §12.3).
- **B-O3 (microsecond precision wording):** fixed by treating microsecond precision as an upper bound, asserting string type + `Z` form (§8 D8).

## 14. Docs decision

- `backend/README.md` gains a `## PA45 Operations Audit Read Foundation — 2026-11-30` section (after PA45A, before the historical marker), describing the capability, the exact projection/paging, the reused resources, the PA45A role use, the zero-write/access-event deferral and the no-production-readiness boundary — matching the PA43/PA44/PA45A convention. The historical representation (prefix strip) stays byte-identical. The two current-pin guards (`OperationsIvrSessionReadBoundaryTests`, `OperationsIvrSessionReadsIT`) re-pin the README canonical-LF hash and the 28-entry composite.
- `docs/12`–`docs/17` and the frozen OpenAPI are **not** amended (frozen design sources; docs/17 access-event rows remain as the deferred conformance target).
- The durable implementation evidence (measured hashes/counts, validation output, finding status, residual owners) lives in the Gateflow implementation artifact produced at the implementation gate, not in canonical specs.

## 15. Anti-overdesign and anti-goal-drift statement

Every design decision maps to a confirmed goal/success signal or a necessary correctness/safety condition: the codec seam, named-interface reuse, owner-adapter placement, local timestamp validation and fail-closed projection are the minimal audit-shaped subset of the accepted PA44 precedent, not inventions. No new pool/login/role/named interface/generic framework/shared cross-feature helper is created. No discovered risk (R1/R2/R4/R5/R6) is upgraded into a new goal, acceptance criterion, architecture hardening or future-slice work; each is recorded as a classified residual/deferral. The ERROR branch, customer baseline, all frozen inputs and the historical PA25 graph stay byte-exact. The slice implements only the binding capability and its mandatory guard bookkeeping; it claims no production readiness and silently conforms to nothing outside scope. There is no goal drift and no over-design.

## 16. Implementation completion report format

The implementation artifact (produced at the implementation gate, not by this plan) must record:
- gate / work unit / slice id / baseline HEAD / branch;
- changed-files list (exactly the 40 allowlist paths) with per-file raw + canonical-LF SHA256;
- measured inventory: production 357 / test 250 / main total 380 / aggregates 378/377 / edges 15 / Role values 7 / unit 144/1281 / IT 52/798 / annotations 2080 / POM 52; re-pinned manifest hashes, method-identity digest, filter variant hashes, `OperationsReadContext` LF hash, README LF hash, 28-entry composite;
- validation commands run + exact results (focused loop, `-Pcontainer-smoke verify`, `check:s3`), zero skips/errors/failures;
- success-signal evidence mapping (§1 items 1–7) to specific test methods/assertions;
- finding status (accepted/rejected-with-reason/deferred-with-owner/needs-more-evidence) and residual-risk owners (R1–R7);
- **verbatim access-event deferral restatement:** "This zero-write slice does not implement `AUDIT_READ`, `AUDIT_READ_DENIED`, `SECURITY_SENSITIVE_READ` or `SECURITY_REDACTION_BLOCKED`; frozen docs/17 is unamended; conformance is deferred-with-owner to PA45/Security and a later, separately confirmed audit access-event persistence/database work unit; no production readiness is claimed.";
- docs decision; completion status; artifact path; next entry point.

---
Plan artifact path: `docs/gateflow/pa45-operations-audit-read-foundation-plan.md`. This plan stops at the `plan` gate; it does not enter plan review or implementation, and authorizes no source/test/migration/OpenAPI/CI/POM/README/Control change by itself.
