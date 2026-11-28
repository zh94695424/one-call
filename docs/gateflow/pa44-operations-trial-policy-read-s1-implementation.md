# PA44 Operations Trial Policy Read — S1 Implementation Evidence

Task: `pa44-s1-implementation-qwen4max-20261128-01` (original author) continued by
`pa44-s1-validation-qwen4max-20261128-01` (one-shot full-access validation/repair:
execute the required Docker/Testcontainers and HTTP checks, repair only
in-allowlist defects). Binding capability: exactly
`GET /api/v1/operations/trial-policies` / `listOperationsTrialPolicies`.

- Accepted plan: `docs/gateflow/pa44-operations-trial-policy-read-plan.md`,
  SHA256 `69f1c7947808f714803ca5522da27a0ce4010493e3a4109279bac8d0254b3c64` (verified).
- Dispatch baseline/controller HEAD: `cae18d5333c6d174cbd9faa490d4504fab04582f`
  (actual worktree HEAD; matches dispatch). The plan §12 preflight pins the older
  plan-writing baseline `37c7e2b0384acfd4eed1306146a864015fd5bf28`; the actual HEAD
  `cae18d53` is its descendant (`cae18d53` → `ebaf95e4` → `37c7e2b0`, controller
  checkpoint commits added after the plan was written). The dispatch HEAD is the
  binding instruction; the plan document digest matches the accepted value.
- Derived git dir (from this worktree's own `.git` pointer):
  `D:/codex-call/.git/worktrees/codex-call4` →
  `/mnt/d/codex-call/.git/worktrees/codex-call4`; back-pointer resolves to this
  worktree. `git diff --check` is clean.

Status: **S1 runtime acceptance COMPLETE within the accepted plan's scope.** The
full-access validation run re-executed every required runtime check with a working
Docker daemon and sockets: focused suites, sibling-guard regression, focused
Failsafe ITs, the final clean full `container-smoke verify` (Surefire 1241 +
Failsafe 785, zero failures/errors/skips), the verbatim CI source=CI=POM=XML
checker, packaged class/resource/migration parity, the production dependency
firewall, the default/web-profile JAR smokes, the trial-policies HTTP adversarial
probes and the printed EXPLAIN capture. Two in-allowlist test defects were found
and repaired (§1); no assertion was weakened, skipped or deleted. The prior
sandbox blocker is resolved; no remaining blocker exists. This is still **not a
production-readiness or live-validation claim** (plan §13 R2 gate unchanged).

## 1. Exact changed paths (33, all inside the allowlist)

New production (8), under `backend/src/main/java/com/onecall/core/`:

1. `operations_iam/subjectread/OperationsTrialPolicyReadService.java`
2. `operations_iam/subjectread/OperationsTrialPolicyReadPorts.java`
3. `operations_iam/internal/trialpolicyread/OperationsTrialPolicyReadRequest.java`
4. `operations_iam/internal/trialpolicyread/OperationsTrialPolicyCursorCodec.java`
5. `operations_iam/internal/trialpolicyread/DefaultOperationsTrialPolicyReadService.java`
6. `operations_iam/internal/trialpolicyread/OperationsTrialPolicyReadConfiguration.java`
7. `operations_iam/internal/web/OperationsTrialPolicyReadController.java`
8. `entitlement_metering/internal/operationsread/JooqOperationsTrialPolicyReader.java`

Modified production (2):

9. `operations_iam/internal/web/OperationsBoundaryFilter.java` — only the exact GET
   read-gate equality `|| "/api/v1/operations/trial-policies".equals(path));`.
10. `customer_iam/internal/web/CustomerBoundaryFilter.java` — only the exact GET
    pass-through equality `|| "/api/v1/operations/trial-policies".equals(operationsPath))`;
    URI guard and all else unchanged.

New test/helper (11), under `backend/src/test/java/com/onecall/`:

11. `core/operations_iam/internal/trialpolicyread/OperationsTrialPolicyReadRequestTests.java`
12. `core/operations_iam/internal/trialpolicyread/OperationsTrialPolicyCursorCodecTests.java`
13. `core/operations_iam/internal/trialpolicyread/OperationsTrialPolicyReadServiceTests.java`
14. `core/entitlement_metering/internal/operationsread/JooqOperationsTrialPolicyReaderTests.java`
15. `archtests/OperationsTrialPolicyReadWebTests.java`
16. `archtests/OperationsTrialPolicyReadConfigurationTests.java`
17. `archtests/architecture/OperationsTrialPolicyReadBoundaryTests.java`
18. `archtests/operations/OperationsTrialPolicyReadTestProviders.java` (helper, no `@Test`)
19. `archtests/container/OperationsTrialPoliciesReadIT.java`
20. `archtests/container/OperationsTrialPolicyReadRoleLeastPrivilegeIT.java`
21. `archtests/container/OperationsTrialPolicyReadFixture.java` (helper, no `@Test`)

Modified test/guard (9):

22. `archtests/architecture/OperationsOrderReadBoundaryTests.java`
23. `archtests/architecture/CustomerOrderReadBoundaryTests.java`
24. `archtests/architecture/CustomerOrderCreationBoundaryTests.java`
25. `archtests/architecture/CustomerCatalogOfferReadAclBoundaryTests.java`
26. `archtests/architecture/EvidenceRoleIvrAssociationAclBoundaryTests.java`
27. `archtests/architecture/OperationsCatalogDraftBoundaryTests.java`
28. `archtests/architecture/OperationsCatalogVersionBoundaryTests.java`
29. `archtests/architecture/OperationsIvrSessionReadBoundaryTests.java`
30. `archtests/container/OperationsIvrSessionReadsIT.java`

Build/CI/doc (3):

31. `backend/pom.xml`
32. `.github/workflows/ci.yml`
33. `backend/README.md`

`git status --porcelain` shows exactly these 33 paths (14 modified + 19 new; the
two `trialpolicyread/` directories expand to 4 production + 3 test files). The
pre-existing untracked `.codex` marker is not part of this change. No source
outside the allowlist was created or modified. No plan/fix/Control/review file was
touched. No migration, grant, role, pool, index, schema or contract change.

In-allowlist corrections (all inside new or already-allowed files; no assertion
was weakened, skipped or deleted). The first two were made by the original
implementation run:

- `OperationsTrialPolicyReadConfigurationTests.listWithoutWebOrPurchaseGraphUsesOnlyTrialScope`
  now registers the existing `operationsSubjectReadProperties` singleton
  (`properties()` helper) before refresh, because `list` always resolves the cursor
  properties provider (`one(properties)`); without it the service correctly returns
  503. This wires the test to the existing resource, matching the sibling pattern.
- `OperationsOrderReadBoundaryTests.customerAndErrorFixturesKillAdmissionAndTruncationMutations`
  mutation anchor: the extra-route admission mutant previously anchored on
  `...orders/[^/;%]+"))` (double close paren). After `CUSTOMER_EXPECTED_GET` gained
  the trial-policies tail alternative, the orders-detail line ends with a single
  `)`, so the anchor was adjusted to `...orders/[^/;%]+")` (single close paren) in
  both the search and replacement strings. The mutation sentinel
  (`/api/v1/operations/orders/extra/[^/;%]+`) and its kill semantics are unchanged;
  the mutant still admits an unaccepted route and is still rejected by
  `customerGuard`. All other mutation sentinels, `BASELINE_ERROR`,
  `EXPECTED_REQUIRED_ERROR` and the customer baseline hash `4c254b85…` are unchanged.

The full-access validation run (`pa44-s1-validation-qwen4max-20261128-01`) found
and repaired two further defects, both in new allowlisted test/helper paths:

- `OperationsTrialPolicyReadFixture.securityInventory()` (path 21): the
  `pg_trigger` inventory SQL was missing one closing parenthesis after the
  `information_schema')` subquery, so every least-privilege scenario failed in
  `@BeforeEach`/`@AfterEach` with `ERROR: syntax error at or near "facts"`
  (Position 412). Repair: add the single `)` so the query matches the sibling
  `OperationsOrderReadFixture` form exactly. The inventory now actually includes
  `pg_trigger`; assertion strength is unchanged (stronger coverage, no widening).
- `OperationsTrialPolicyReadRoleLeastPrivilegeIT.constraintsRejectImpossiblePolicyFactsWithoutDisablingAnything`
  (path 20): the impossible-fact probes used UPDATEs and expected CHECK/UNIQUE
  SQLSTATEs, but V006's `trg_trial_policy_version_guard` is `BEFORE UPDATE` and
  raises `TRIAL_POLICY_IMMUTABLE` (`P0001`) before any constraint is evaluated
  (actual failure: expected `23514`, got `P0001`). Repair preserves and extends
  strength: three direct INSERT probes now assert the named constraints
  (`campaign_key='OTHER'` → `23514` `ck_trial_policy_campaign`; `version_no=0` →
  `23514` `ck_trial_policy_version_no`; duplicate `(FIRST-TRIAL,2)` → `23505`
  `uq_trial_policy_campaign_version`), the three UPDATE probes remain and assert
  the actual immutability-trigger rejection `P0001`, and the employee
  `role='SUPPORT'` UPDATE still asserts `23514` `ck_employee_role` (V002's guard
  only protects immutable identity columns, so the CHECK fires). Method name and
  count unchanged (4 IT methods); no schema/constraint was disabled or altered.

## 2. Measured inventories (re-measured with the exact existing algorithms)

Measured from `backend/` after implementation (script replicates each guard's
walk/hash algorithm; LF-normalized SHA-256) and re-measured identically in the
full-access validation run (349/239/23/20; 137 Surefire XML files / 1241 tests;
50 Failsafe XML files / 785 tests):

- Production Java: **349** (341 + 8). Test Java: **239** (228 + 11). Main resources:
  **23**. Migrations: **20** (V001–V020, no V021).
- Aggregate excluding V019/V020 (370 members):
  `db813241d6b6292a1ddd511f9903f92f69489353e36567a5eb2574be928b2164`
  (`CustomerCatalogOfferReadAclBoundaryTests` `:93`/`:95`, 362→370).
- Aggregate all main files (372 members):
  `a9dddbcee97c5808647afaf91ec099c6459f66d91f1e1ad2d00854c0f11272b3`
  (`:130`, 364→372).
- Aggregate excluding V018/V019/V020 (369 members):
  `b09d496301bbdd800c9c5fdf1c7874b9fd8889a5d2590442d9016cfe2b70b510`
  (`EvidenceRoleIvrAssociationAclBoundaryTests` `:102`, 361→369).

  Supersession note (PR review fix 1, 2026-11-29, per PR review A F-01): the three
  aggregate digests above (`db813241…` 370-member, `a9dddbce…` 372-member,
  `b09d4963…` 369-member) are the historical pre-code-fix-1 values and are preserved
  verbatim. The code-fix-1 production byte change (private `EMPTY_FILTER_DIGEST`
  representation in `OperationsTrialPolicyReadRequest`) forced aggregate re-pins;
  the current committed values at the frozen PR head `df055c40…` are:
  370-member aggregate
  `6a1d77089aca4050497c6ed44a6c3a33fa71aa484f3ddfa894d9d9e3bdc86f2d`;
  372-member aggregate
  `664826a15d1939d089944a8db5e07cdacdc9665c87b27780e535df1ce54f4cbd`;
  369-member aggregate
  `62536cca64a42d3e8e7c1b5160823ea0fd123739eba766da07014fd166209017`.
  Member counts are unchanged (370/372/369). Old→current conversion record:
  `docs/gateflow/pa44-operations-trial-policy-read-s1-code-review-fix-1.md:114-119`.
  Current committed pin locations: `CustomerCatalogOfferReadAclBoundaryTests` `:95`
  (370) and `:130` (372) — the historical `:93` reference above now points at that
  guard's `assertThat(count).isEqualTo(370)` line — and
  `EvidenceRoleIvrAssociationAclBoundaryTests` `:102` (369). Details and validation:
  `docs/gateflow/pa44-operations-trial-policy-read-pr-review-fix-1.md`.

- Test identity set digest:
  `5007aaf9f2fb977de92e3c10408b67dde6b1254267a8866b88febe44622a2a58`.
  Unit methods **1241** (1202 + 39); integration methods **785** (775 + 10);
  annotation lines **2027** (1978 + 49).
- Unit classes **137** (130 + 7); IT classes **50** (48 + 2); POM Failsafe includes
  **50** (48 + 2). CI current totals `[1241, 785]`, sum 2026; line scan 2027;
  `len(unit_expected)==137`, `len(container_expected)==50`, `len(includes)==50`;
  early Surefire gate 1241; `exact_inventory(...unit_expected,1241)` /
  `(...container_expected,785)`.
- New unit suites (7): Request 4, Codec 6, Service 13, Reader 2, Web 6,
  Configuration 2, Boundary 6 = 39 methods. New IT suites (2):
  `OperationsTrialPoliciesReadIT` 6, `OperationsTrialPolicyReadRoleLeastPrivilegeIT` 4
  = 10 methods. Helpers (`OperationsTrialPolicyReadTestProviders`,
  `OperationsTrialPolicyReadFixture`) carry no `@Test` and are not suites.
- README current LF pin:
  `00804f2bf221f2d5a2440b27cb9fe1a22cd95669ac786e93b6e49aa1edd0d4f7`
  (raw CRLF checkout SHA256 `f2f4e54e8a7dfe6ff21fe4ca7b8fc19a72975b247685c221b4ebc16accd91db5`).
  Current 28-pin aggregate:
  `e4a5b5edb7b652b93c2fb4aa2ef46df844c10f82a992e56b002170ba87cd9084`.
  Re-pinned only at `OperationsIvrSessionReadBoundaryTests` `:271`/`:296` and
  `OperationsIvrSessionReadsIT` `:251`/`:275`. Historical README pin
  `95e6e5e0…` (`OperationsIvrSessionReadsIT:243`), historical 27-pin aggregate
  `738652e4…` and the FROZEN table remain byte-identical.

Historical equality preserved (all asserted green in the full run): PA43 start
totals `[1164, 764]` / line scan 1929; PA42 `[1071, 701]`/1773 wait — PA41 start
`[1071, 701]`/1773; `method_totals == [1127, 738]`, `line_scan_total == 1866`;
baseline `[112, 178]`/290 and every older PA19–PA41 start total/line-scan witness;
the PA42 `CustomerOrdersWebTests` historical rename; customer baseline GET-block
hash `4c254b85…`; docs/17 LF `4e7df589…`; `consumers == 4` README Java-path-token
assertion (the PA44 addendum uses prose/bare class names, no fifth backticked
`backend/src/main/java/...java` token). The extracted CI source=CI=POM checker
(XML calls removed) passes with the new `pa44_unit_additions`/`pa44_container_additions`
maps and all older baselines intact.

## 3. Frozen-input manifest (raw worktree SHA256 vs canonical-LF SHA256)

Raw checkout bytes are CRLF-materialized; canonical-LF hashes match the frozen
pins. Never conflated. Re-verified in the validation run: every frozen input's
LF hash equals its `HEAD` Git blob hash (OpenAPI, docs 12/14/15/17, PA25
SQL/runbook, all V001–V020); Control/plan/fix-1/fix-2/final A/B review SHA256s
are unchanged (plan `69f1c794…` equals the accepted value).

| Path | Raw SHA256 | LF SHA256 |
| --- | --- | --- |
| `api/openapi/onecall-v1.openapi.yaml` | `0ef64251846ce6f2…` | `ce8de66d9bbc3c3e…` |
| `docs/12-technology-stack-and-system-architecture.md` | `9faadb2fed8dfac3…` | `772ccaee7b188f68…` |
| `docs/14-production-data-model-and-flyway-schema-spec.md` | `0a65833d202e566e…` | `bd898f2978c186cf…` |
| `docs/15-production-openapi-surface-spec.md` | `db2f9b5a548288b7…` | `0b3b996e3e4a4acc…` |
| `docs/17-production-security-design-spec.md` | `b531046014f80889…` | `4e7df589380f70ba…` |
| `backend/ops/postgresql/pa25-runtime-identities.sql` | `5c8bf55caf762bfb…` | `b1cd2e464810e00d…` |
| `docs/operations/pa25-…-runbook.md` | `bca9d4d69f282e25…` | `f4df098d569ffe2d…` |
| V001–V020 migrations | (CRLF raw) | each equals its FROZEN LF pin |

All V001–V020 LF hashes equal the frozen manifest values (e.g. V018
`892c607787c7bfeb…`, V019 `32fc494347cb88ac…`, V020 `804c46dda94cdfdf…`); PA25 LF
`b1cd2e46…` and runbook LF `f4df098d…` unchanged. OpenAPI/docs12/14/15/17 bytes
frozen. The PA25 seven-login/eleven-membership-edge/nine-monitored-role graph and
449-tuple oracle are untouched (no migration/grant/role change).

Filter delta proof (LF-normalized; raw worktree hashes recorded separately):

- `CustomerBoundaryFilter`: baseline raw=LF `07786a892143817e…`; final raw
  `2473d073fb44448d…`, final LF `884dba58ea7e6c43…`. The only LF delta is the single
  GET pass-through equality (orders-detail line loses its trailing `)`, new
  trial-policies line added). Every other customer byte and every other customer
  source remains frozen.
- `OperationsBoundaryFilter`: baseline raw=LF `9818a08d947121c3…`; final raw
  `05523fb8fbc3c455…`, final LF `6ed8e23abc05cc51…` (equals the recomputed
  `EXPECTED_PROBE_REQUIRED_ERROR_DELTA_SHA256`). The no-error-delta expected variant
  hash is `3aba194a5f5ce6ab…`. The only LF delta is the read-gate equality (3 diff
  lines). The ERROR-dispatch branch is **byte-identical** (LF SHA256
  `fd51077da7337b66…` before and after); its activations/orders pins remain valid.

  Supersession note (aggregate fix 1, 2026-11-28, per aggregate review B F-02):
  the `fd51077da7337b66…` subdigest above is superseded as the ERROR-branch
  citation because it is not reproducible from any stated extraction or
  normalization definition; the accepted byte-identity finding itself is
  unchanged and stands. The reproducible anchors are (a) the committed frozen
  guard
  `backend/src/test/java/com/onecall/archtests/architecture/OperationsOrderReadBoundaryTests.java:404`,
  which asserts complete ERROR-branch text equality against
  `EXPECTED_REQUIRED_ERROR` (lines 56–74) under
  `PROBE_REQUIRES_ERROR_DELTA = true` (line 238), plus the whole-source frozen
  equality (line 409) and the whole-source LF SHA256 pin
  `6ed8e23abc05cc51…` (lines 227 and 412–413); and (b) the independently
  re-established truth that the ERROR branch is byte-identical base↔HEAD:
  `git diff e0dd92c2…773b32e4` on `OperationsBoundaryFilter.java` contains only
  the 3-line read-gate hunk, and brace-matched extraction of the ERROR branch
  from both committed blobs compares byte-equal. Details and validation:
  `docs/gateflow/pa44-operations-trial-policy-read-aggregate-fix-1.md`.

## 4. SQL / role / pool / cursor findings

Owner reader `JooqOperationsTrialPolicyReader.fetchPolicies(Optional<Anchor>, int)`
runs inside `context.scoped(Role.TRIAL, ...)` and prepares exactly:

```sql
SELECT id, campaign_key, version_no, granted_seconds, valid_days, enabled, published_at, revision
FROM entitlement_metering.trial_policy_version
[WHERE (version_no, id) < (CAST(? AS integer), CAST(? AS uuid))]
ORDER BY version_no DESC, id DESC
LIMIT ?
```

- Exactly eight projection columns; never `snapshot`, `snapshot_sha256` or
  `published_by_employee_id`. Both seek scalars use explicit casts
  (`CAST(? AS integer)`, `CAST(? AS uuid)`), mirroring PA43's two-column cast pattern;
  bind types are determinate. `fetchLimit = limit + 1` (sentinel). All values bound.
  No COUNT/OFFSET/SELECT */join/aggregate/row/advisory lock/write. PostgreSQL `uuid`
  comparison is bytewise unsigned, matching Java `Long.compareUnsigned`; the
  `(version_no, id)` row comparison is lexicographic and agrees with ORDER BY.
- Authority is read only from current DB employee facts under `operations_iam_role`
  (`SELECT id, status, role, revision FROM operations_iam.employee_account WHERE id = CAST(? AS uuid)`),
  before request parsing/owner reads. ACTIVE ADMIN/OPS accepted; DISABLED 403;
  missing 401; malformed 503. Role is never taken from client claims/headers/query;
  a customer token cannot authorize.
- Pool/transaction/context reused unchanged: existing `operationsSubjectReadDataSource`
  / `operationsSubjectReadDsl` / `operationsSubjectReadTransactionTemplate` /
  `operationsSubjectReadContext`, read-only REQUIRES_NEW/REPEATABLE_READ, TRIAL scope
  = `entitlement_metering_role`, same connection/PID witnesses, final
  `SET LOCAL ROLE NONE`, guarded cleanup. No new pool/enum/role hierarchy.
- `publishedAt` serializes as ISO-8601 UTC string with `Z` (mapper disables
  `WRITE_DATES_AS_TIMESTAMPS`); null emission preserved (`@JsonInclude(ALWAYS)`).
  Rows project as stored, including the storage-legal `enabled=true,publishedAt=null`
  class. Local validation (`getNano()%1000==0`, range 0001–9999) follows the
  sibling-local convention; PA43's `instantRangeSingleTruth` guard is not reused (R5).
- Cursor: `OperationsTrialPolicyCursorCodec` mirrors the sibling AES-GCM envelope and
  reuses the existing `OperationsSubjectReadProperties.cursor()` key ring.
  `PURPOSE="onecall:operations-trial-policy-list:cursor:v1"`,
  `ENDPOINT="GET /api/v1/operations/trial-policies"`,
  `SORT="versionNo desc, policyVersionId desc"`, `PAYLOAD_LENGTH=53`
  (version byte 1 + 32-byte digest + 4-byte versionNo + 16-byte UUID). AAD binds
  `lp(PURPOSE)`,`lp(ENDPOINT)`,`lp(SORT)`. Fixed empty-filter digest
  `EMPTY_FILTER_DIGEST = SHA-256(lp("filters") + int32(0)) =
  2ce47f64b12b4e9b7568a56fa0f1b52deef1af31405025bc34ef513552e3712f`.
  API `encode(Anchor, byte[] normalizedFilterDigest)` /
  `decode(String, byte[] expectedFilterDigest)`; both digest argument and expected
  digest must be nonnull and exactly 32 bytes (structural guard mirrors
  `OperationsSubjectCursorCodec`), else `Failure(Code.SERVICE_UNAVAILABLE)`.
  Decode-side guard added (not copied verbatim): digest mismatch →
  `CURSOR_FILTER_MISMATCH`; tamper/cross-endpoint/cross-sort/wrong key →
  `CURSOR_INVALID`. Limit deliberately not bound. Randomized 12-byte nonce; opaque
  base64url without padding; 1–512 chars.
- Tail matrix pinned in service tests: `nextCursor=null` unless `hasMore=true`;
  empty/`<limit`/`=limit`/`=limit+1`. Targetless query returns an empty page;
  persisted query returns only the exact keyset matches (no filter). Same-versionNo
  UUID tie-break and strict-order rejection are proven only with fake facts
  (unreachable live, R4); real ITs use distinct version numbers.

### EXPLAIN (evidence-only) — EXECUTED, captured in the final full clean verify

`OperationsTrialPoliciesReadIT.explainsActualPreparedQueryWithTrialScopedReadOnlyTransaction`
captures the actual prepared SQL + bind values via a jOOQ `DefaultExecuteListener`,
then runs `EXPLAIN (ANALYZE, BUFFERS, FORMAT JSON)` inside a fixture-owned
TRIAL-scoped read-only transaction (`fixture.transaction.execute` →
`scope.enter()` → `scope.scoped(Role.TRIAL, ...)` → `scope.exit()`), prints
`PA44 EXPLAIN role=TRIAL preparedSQL=... binds=... plan=...`, and asserts the
full-table write inventory is unchanged (asserted equal). **No index-usage or
plan-node-shape assertion exists.** The test seeds `fixture.bulk(200)` (200
distinct-`version_no` rows) and issues limit=100 (fetch 101). Captured printed
plans (PostgreSQL 16, `postgres:16` Testcontainers image):

- First page — prepared SQL `SELECT id, campaign_key, version_no, granted_seconds,
  valid_days, enabled, published_at, revision FROM
  entitlement_metering.trial_policy_version ORDER BY version_no DESC, id DESC
  LIMIT ?`, binds `[101]`. Plan: `Limit` (Actual Rows 101) → `Sort` (Sort Key
  `version_no DESC, id DESC`; Sort Method `quicksort`; Sort Space Used 39 kB
  Memory; Actual Rows 101) → `Seq Scan` on `trial_policy_version` (Actual Rows
  200). Planning Time 0.050 ms; Execution Time 0.069 ms. Exactly one result row.
- Seek page — same projection plus `WHERE (version_no, id) < (CAST(? AS integer),
  CAST(? AS uuid))`, binds `[101, 03c04daa-a2a0-a0fe-a8c5-d91bfbf5d19e, 101]`.
  Plan: `Limit` (Actual Rows 100) → `Sort` (quicksort, 32 kB Memory; Actual Rows
  100) → `Seq Scan` (Filter `ROW(version_no, id) < ROW(101,
  '03c04daa-a2a0-a0fe-a8c5-d91bfbf5d19e'::uuid)`; Rows Removed by Filter 100;
  Actual Rows 100). Planning Time 0.044 ms; Execution Time 0.048 ms. Exactly one
  result row.

The observed bounded Seq Scan + top-N Sort is the shape expected under R2 given
the existing index set; recorded as evidence only. No index was added; the R2
capacity-or-index closure gate before production enablement is unchanged.

## 5. Zero-write / ACL proof

- New production sources contain no `INSERT/UPDATE/DELETE/TRUNCATE/FOR UPDATE/FOR
  SHARE/pg_advisory/Outbox/Audit/CREATE TABLE/GRANT` (asserted by
  `OperationsTrialPolicyReadBoundaryTests` and the reader/service/web suites, green).
  GET ignores `Idempotency-Key`/`Content-Type`; `x-onecall-idempotency: not-applicable`.
  No business/audit/Outbox/idempotency write on any path.
- `OperationsTrialPolicyReadFixture.inventory()` snapshots every non-catalog business
  table (md5 of ordered `row_to_json`) and `securityInventory()` snapshots
  pg_roles/pg_auth_members/pg_db_role_setting/namespace/class/attribute/default_acl/
  constraint/trigger/proc/sequences/settings/database. The ITs assert these are
  byte-identical before/after each scenario (zero writes, no ACL drift). The
  least-privilege IT asserts the provisioned login has exactly the existing safe SET
  edges and no direct object access, read-only transaction denies writes/row locks,
  TRIAL scope witnesses one read-only REPEATABLE_READ backend and restores after
  failure, and constraints reject impossible policy facts without disabling anything.
  **These IT proofs are EXECUTED and green** in the focused and final full runs
  (Docker daemon 29.1.3, `postgres:16`, provisioned LO `pa36_operations`,
  V001–V020 chain; `PostgresContainerIT` 64/64 asserts 20 successful latest
  history rows and no V021). Before/after business-table and security inventories
  are byte-identical on every scenario; the unit/web/boundary no-write assertions
  are green as well.

## 6. Commands executed — final full-access validation run (from `backend/`)

Environment: JDK21 `/opt/jdk21` (21.0.13+9, Eclipse Adoptium; `.java-version` and
`release` pins verified), repository Maven wrapper (Maven 3.9.9), offline `-o`.
Git preflight re-derived from this worktree's `.git` pointer
(`D:/codex-call/.git/worktrees/codex-call4` →
`/mnt/d/codex-call/.git/worktrees/codex-call4`); back-pointer verified; HEAD
`cae18d5333c6d174cbd9faa490d4504fab04582f` matches dispatch. Docker daemon 29.1.3
reachable via `/var/run/docker.sock`: `docker version`, `docker info` and
`docker run --rm hello-world` all exit 0; `postgres:16` and
`testcontainers/ryuk:0.14.0` images present. Sockets work in this run, so Mockito
inline mock-maker self-attaches: **no byte-buddy `-javaagent` argLine was needed**
(the prior sandbox's command-line adaptation is superseded; no repository file
changed for it). The prior sandbox's blocked commands (82 Surefire socket errors,
4 Docker-startup IT errors, web-smoke socket failure) are superseded by the green
executions below and are retained in git history only as the prior record.

1. Focused new + order guard (plan §12 command 1):
   `./mvnw -B -ntp -o -Dtest=OperationsTrialPolicyReadRequestTests,OperationsTrialPolicyCursorCodecTests,OperationsTrialPolicyReadServiceTests,JooqOperationsTrialPolicyReaderTests,OperationsTrialPolicyReadWebTests,OperationsTrialPolicyReadConfigurationTests,OperationsTrialPolicyReadBoundaryTests,OperationsOrderReadBoundaryTests test`
   → **PASS**, exit 0, **45/45** (4+6+13+2+6+2+6+6), 0 failures/errors/skips.
2. Sibling-guard regression (plan §12 command 2, 17 classes incl.
   `ModuleBoundaryTests`, `CustomerOrderReadBoundaryTests`,
   `CustomerOrderCreationBoundaryTests`, `CustomerCatalogOfferReadAclBoundaryTests`,
   `EvidenceRoleIvrAssociationAclBoundaryTests`, `OperationsCatalogDraft/VersionBoundaryTests`,
   `OperationsSubjectReadBoundaryTests`, `OperationsLifecycleBoundaryTests`,
   `OperationsActivationReadBoundaryTests`, `OperationsIvrSessionReadBoundaryTests`,
   `OperationsOrderReadWebTests`, `OperationsOrderReadConfigurationTests`,
   `CustomerOrdersWebTests`, `CustomerWebConfigurationTests`,
   `CustomerApiBoundaryTests`, `OperationsSubjectsWebTests`):
   `./mvnw -B -ntp -o -Dtest=… test`
   → **PASS**, exit 0, **130/130**, 0 failures/errors/skips (the prior 3
   `CustomerWebConfigurationTests` socket errors are gone; every updated
   aggregate guard and README pin check is green).
3. Focused Failsafe (plan §12 command 3):
   `./mvnw -B -ntp -o -Pcontainer-smoke -Dit.test=OperationsTrialPoliciesReadIT,OperationsTrialPolicyReadRoleLeastPrivilegeIT,OperationsOrdersReadIT,OperationsIvrSessionReadsIT verify`
   - First attempt: exit 1. Surefire **1241/1241** green; Failsafe **41 tests,
     4 errors**, all in `OperationsTrialPolicyReadRoleLeastPrivilegeIT`, root
     cause `ERROR: syntax error at or near "facts"` (Position 412) from the
     fixture `securityInventory()` pg_trigger query. → Repair 1 (§1).
   - Isolated re-run of the two new ITs
     (`./mvnw -B -ntp -o -Pcontainer-smoke -Dit.test=OperationsTrialPoliciesReadIT,OperationsTrialPolicyReadRoleLeastPrivilegeIT test-compile failsafe:integration-test failsafe:verify`):
     exit 1, **10 tests, 1 failure** —
     `constraintsRejectImpossiblePolicyFactsWithoutDisablingAnything` expected
     `23514` but the V006 BEFORE UPDATE immutability trigger raises `P0001`
     first. → Repair 2 (§1).
   - Isolated re-run after Repair 2: **PASS**, exit 0, **10/10** (6+4).
   - Full plan command re-run: **PASS**, exit 0, Surefire **1241/1241** +
     Failsafe **41/41** (`OperationsIvrSessionReadsIT` 24,
     `OperationsOrdersReadIT` 7, `OperationsTrialPoliciesReadIT` 6,
     `OperationsTrialPolicyReadRoleLeastPrivilegeIT` 4), 0 failures/errors/skips.
4. Final full clean verify (plan §12 command 4):
   `./mvnw -B -ntp -o -Pcontainer-smoke clean verify`
   → **BUILD SUCCESS**, exit 0, total time 01:16 h. Surefire **1241 tests**
   (137 `TEST-*.xml` files) + Failsafe **785 tests** (50 `TEST-*.xml` files),
   **0 failures, 0 errors, 0 skips** across both suites. `PostgresContainerIT`
   64/64 (V001–V020 chain, 20 successful latest history rows, no V021);
   `OperationsTrialPoliciesReadIT` 6/6;
   `OperationsTrialPolicyReadRoleLeastPrivilegeIT` 4/4. This is the complete
   Surefire+Failsafe inventory, not a partial focused run.
5. Verbatim CI checker (`.github/workflows/ci.yml` "assert container smoke
   actually ran" block — `unit_expected`/`container_expected` maps through the
   final asserts, including both `exact_inventory` XML calls — extracted
   unmodified to `/tmp/pa44-ci-inventory.py`, run from `backend/` against the
   fresh full-run XML): `python3 /tmp/pa44-ci-inventory.py` → **PASS**, exit 0:
   `PA44 exact source=CI=POM=XML inventory passed: 137/1241 + 50/785 = 187/2026;
   annotation lines2027; POM50; historical PA43 130/1202 + 48/775 and all older
   identities retained; zero skips/errors/failures` (plus the retained PA41
   historical line). Full source=CI=POM=XML equality is complete: filenames,
   class/method sets, totals, disjoint identities, no missing/extra/stale
   reports, zero skips/errors/failures.
6. Packaging: the executable JAR is produced by command 4's `package` phase
   (no separate skip-tests packaging needed).
   `target/onecall-runtime-0.0.1-SNAPSHOT.jar` SHA256
   `a9e7c8b985e3ac0ac1f6e0dcf611334231efed3f57f8496656ac53e962e3c976`,
   **40283231 bytes**.
7. Production dependency firewall + packaged parity (CI step, verbatim block
   extracted to `/tmp/pa44-ci-firewall.py`):
   `/opt/jdk21/bin/jar tf target/onecall-runtime-0.0.1-SNAPSHOT.jar > target/jar-index.txt`;
   `./mvnw -B -ntp -o dependency:list -DincludeScope=runtime -DoutputFile=target/pa11-runtime-dependencies.txt`
   (exit 0); `python3 /tmp/pa44-ci-firewall.py` → **PASS**, exit 0:
   `PA11 firewall passed: baseline37/34, ssm72/65, counterparts64,
   dependency-only8, packager1; deltas35/0 and31/0; 116 adversarial probes`.
   The block asserts complete `BOOT-INF/classes` set equals `target/classes`,
   every entry byte-equal, no duplicates, all twenty migrations exactly once
   and byte-equal, no PA25/ops packaging, no fixture/test-bean/verifier-adapter
   classes, and the baseline/SSM approved-coordinate comparisons. 16
   `TrialPolicy` class entries present (all 8 new production classes incl.
   nested records, plus the pre-existing `ActivationTrialPolicySnapshot`);
   20 migration `.sql` entries. No dependency delta.
8. Default/web JAR smokes (CI block, verbatim `/tmp/pa44-ci-websmoke.py`,
   java 21.0.13 on PATH): `python3 /tmp/pa44-ci-websmoke.py` → **PASS**, exit 0,
   **264 JAR probes** across `/error` and `/internal/pa34-error`. Default
   `java -jar` → `Started OneCallApplication`, no
   `Tomcat|Netty|Jetty|Undertow|HikariPool`. Web profile starts Tomcat; every
   probe asserts exact problem shape/status/code, sanitized bodies, fresh
   traceIds, `no-store`/`no-cache`/`nosniff`, no cookies; `HikariPool` absent;
   JVMs cleaned up.
9. PA44 trial-policies web-profile JAR adversarial probes (ad-hoc
   `/tmp/pa44-jar-probes.py`, same assertion shape as the CI block; no
   repository file changed): → **PASS**, exit 0, **18 probes**: canonical GET
   missing/bad bearer and malformed-Accept → 401 UNAUTHENTICATED; opaque bearer
   → 503 SERVICE_UNAVAILABLE (no DB/verifier adapter); POST/PUT/PATCH/DELETE/
   HEAD/OPTIONS → generic 404 (HEAD empty body); 8 rejected aliases (trailing
   slash, `;x`, `%25`, `/extra/extra`, `%2F`, double slash, UUID subpath,
   `%73`-encoded tail) → 404. Native TRACE/container ERROR dispatch excluded
   (plan R1); real-HTTP TRACE behavior is the classified residual, not probed
   here.
10. `git diff --check` → clean. Final `git status --porcelain`: exactly the 33
    allowlisted paths (14 modified + 19 new files) plus this evidence artifact;
    the pre-existing untracked `.codex` marker is untouched. Control/plan/fix
    records/final A/B reviews are byte-unchanged (SHA256 re-verified).

## 7. Success-signal mapping: cursor filter-binding (codec-only)

For this filterless endpoint the filter dimension is **codec-only**:
`OperationsTrialPolicyCursorCodecTests` encodes with a different 32-byte digest and
decodes against `EMPTY_FILTER_DIGEST` to assert `CURSOR_FILTER_MISMATCH`, and proves
the structural nonnull/exactly-32-byte guards at the seam (green, command 1). Every
server-issued cursor carries the same fixed empty-filter digest, so the mismatch
branch is **structurally unreachable at real HTTP**; real HTTP retains
tamper/offset/plain-number/cross-endpoint `CURSOR_INVALID` (asserted in
`OperationsTrialPoliciesReadIT.cursorPagingRemainsStableAcrossLimitAndEmployeeChanges`).
Wrong-key rejection is proven at the codec rotation seam
(`rotationRetainsOnlyExplicitKeysAndConfigurationFailsClosed`: a cursor encoded
under a rotated key fails decode against the original key ring →
`CURSOR_INVALID`), the same proof topology as PA43; any such cursor presented at
real HTTP fails AES-GCM first → `CURSOR_INVALID`. No dedicated wrong-key HTTP
probe exists (the server key ring is fixed per fixture), and none is claimed.
No reachable HTTP `CURSOR_FILTER_MISMATCH` is claimed, and no filter/contract
field was added to make it reachable.

## 8. Residuals (plan §13) and blockers

- **R1 — rejected-alias ERROR-dispatch parity (deferred-with-owner).** The new route's
  native ERROR dispatches retain pre-existing behavior; the ERROR branch is
  byte-frozen (verified §3). Owner: Backend/API boundary maintenance. No canonical GET
  application failure is concealed; no admission widens.
- **R2 — version-list scan/sort performance (deferred-with-owner).** No `version_no`
  index; bounded scan + top-N sort within the 2000ms statement timeout. Owner:
  entitlement-metering. EXPLAIN evidence EXECUTED and captured (§4): bounded
  Seq Scan + top-N quicksort (39/32 kB memory), sub-millisecond execution on 200
  rows. Capacity-or-index closure still required before production enablement.
  No production readiness claimed.
- **R3 — final inventory values (deferred-with-owner).** Measured and recorded in §2;
  bookkeeping kept within the 33-path scope.
- **R4 — live same-versionNo UUID tie unreachable (test-scope residual).**
  `uq_trial_policy_campaign_version` + `ck_trial_policy_campaign` make equal-version
  FIRST-TRIAL rows unrepresentable; tie-break proven only in service/codec fake-facts
  fixtures. Owner: Test Maintenance/Controller. No schema change authorized.
- **R5 — cross-feature timestamp single-truth (deferred-with-owner).** Local
  `publishedAt` validation follows the sibling-local convention; no shared helper
  created. Owner: operations_iam contract owner.

Blockers: **none remaining.** The prior execution-sandbox blocker (no socket
creation, no Docker daemon) is resolved in this full-access run: Docker 29.1.3
works, all 50 IT classes ran green, the web-profile JAR smoke and HTTP probes
executed, the EXPLAIN plan was captured, and full source=CI=POM=XML equality
completed. Mockito self-attach works without the byte-buddy javaagent. The two
source defects found by the runtime checks were repaired inside the allowlist
(§1) and all impacted focused checks plus the full clean verify were re-run
green.

## 9. Explicit boundary statements

- No source outside the 33-path allowlist was created or modified; no additional
  source/test/guard/config/POM/CI/README path was needed.
- No customer behavior change beyond the single exact GET pass-through equality;
  every other customer byte/source frozen.
- No contract/OpenAPI/migration/PA25/docs12/14/15/17 modification; V001–V020 preserved;
  no migration/grant/role/pool/index/schema change.
- No production/live validation claim. Container ITs, web smoke, HTTP probes and
  EXPLAIN are EXECUTED and green in this full-access run (§6); no green is
  fabricated; no test was removed, weakened or skipped. The only source edits in
  the validation run are the two in-allowlist test repairs (§1), both preserving
  or extending assertion strength.
- No stage/commit/push/PR/merge/approval/mark-ready/reviewer-request/external-comment
  or issue mutation was performed. Temporary scripts/logs live only under `/tmp`; no
  `.codex`/`.pa44-*`/nested-worktree/private helper file was added to the repository.
- Source implementation and S1 runtime acceptance are **complete within the
  accepted plan's scope**: every required runtime check executed green, exactly
  33 product/test/build/doc paths plus this evidence artifact changed, and all
  frozen inputs preserved. Production enablement remains gated by R2
  (capacity-or-index closure) and the Platform/Security/Operations
  responsibilities; this artifact makes no production-readiness claim.
