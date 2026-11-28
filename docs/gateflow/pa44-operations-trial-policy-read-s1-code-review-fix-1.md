# PA44 Operations Trial Policy Read — S1 Code-Review Fix 1 Evidence

- Task: `pa44-s1-code-review-fix1-qwen4max-20261128-01` (one-shot code-fix author).
- Date: 2026-11-28 (Asia/Shanghai). Base HEAD: `cae18d5333c6d174cbd9faa490d4504fab04582f`
  (S1 candidate is the uncommitted working tree on top of this base; verified via
  `GIT_DIR=/mnt/d/codex-call/.git/worktrees/codex-call4`).
- Accepted plan LF SHA256 `69f1c7947808f714803ca5522da27a0ce4010493e3a4109279bac8d0254b3c64`
  — reproduced exactly. S1 evidence SHA256
  `de3d6323c586942337b24f5d38ec50c2256b5c8fdc24bd580cd7f1d8588704d5` — reproduced exactly.
- Inputs read in full: Control PA44 implementation/code-review intake and adjudication,
  `docs/reviews/code-review-20261128-181522.md` (A, SHA256 `d809a0e45e2da95a0975e3282a4de76c0531264a9340b648542efa3209792a75`),
  `docs/reviews/code-review-20261128-182441.md` (B, SHA256 `dd5a2836e92fd4a9de52cdbf6709d6ee7131488c19f595f7a42413c753f6d7f6`),
  S1 evidence, and all affected production/test/guard sources.
- Environment: `/opt/jdk21` (Temurin 21.0.13+9), repository Maven wrapper (Maven 3.9.9,
  offline `-o`), Docker 29.1.3 with `postgres:16` / `testcontainers/ryuk:0.14.0`.
  Full machine access; all runtime checks below were executed in this run.

## 1. Finding dispositions (exactly the accepted items)

1. **B-F1 / A-F3 — mutable public `EMPTY_FILTER_DIGEST` — FIXED.**
   `OperationsTrialPolicyReadRequest` now stores `private static final byte[] EMPTY_FILTER_DIGEST`
   (computed by renamed private `computeEmptyFilterDigest()`) and exposes
   `public static byte[] emptyFilterDigest() { return EMPTY_FILTER_DIGEST.clone(); }`.
   `DefaultOperationsTrialPolicyReadService` calls the accessor separately at the decode
   seam and the encode seam, so encode/decode no longer share one exposed reference and
   callers cannot mutate the cursor filter binding. The exact value
   `2ce47f64b12b4e9b7568a56fa0f1b52deef1af31405025bc34ef513552e3712f` is pinned by hex
   assertion and independently recomputed in-test as `SHA-256(lp("filters") + int32(0))`.
   Cursor wire format, key ring, AAD, payload layout and issued-cursor compatibility are
   unchanged (digest bytes identical; codec untouched).
2. **A-F1 — seven 5-second budget checkpoints — FIXED (behavioral + supplement guard).**
   `budgetExhaustionAtEntryAuthorityFetchAndCompletionNeverEmitsPartialPage` now covers
   eight stages: `entry`, `authority`, `parse`, `preFetch`, `fetch`, `preReturn`, `exit`,
   `commit`. The three previously unwitnessed checkpoints use the existing injectable
   `LongSupplier` seam with a read-counting clock (read 1 = deadline baseline; reads 2–8 =
   the seven checkpoints in order), plus distinguishing facts so every single-checkpoint
   deletion mutant is killed behaviorally, not only by the count guard:
   - post-parse (`parse` stage): structurally valid, authentication-tampered cursor; if the
     checkpoint is deleted, decode throws `CURSOR_INVALID` instead of the asserted 503.
   - pre-owner-fetch (`preFetch` stage): `verifyNoInteractions(graph.policies)` — no owner
     query is invoked after pre-fetch expiry; deletion makes `fetchPolicies` run.
   - pre-return (`preReturn` stage): `Failure(SERVICE_UNAVAILABLE)` with
     `verify(connection).rollback()` and `verify(connection, never()).commit()` — no page
     is returned after pre-return expiry; deletion lets the transaction commit first.
   - entry: added `verify(dsl, never()).fetchOne(...)` (budget before authority query).
   - authority: invalid `limit=0` query so deletion surfaces `VALIDATION_FAILED` (parse ran).
   - fetch: stub now returns a non-order-malformed emitted row so deletion surfaces
     `INTERNAL` (whole-row validation ran) instead of 503.
   Supplement (not substitute): `OperationsTrialPolicyReadBoundaryTests.exactProductionAllowlistAndOwnerOnlySqlStayBounded`
   pins `budget(deadline)` exactly 7 occurrences, `5_000_000_000L` exactly 1, the accessor
   used at both service seams (2 occurrences), no `EMPTY_FILTER_DIGEST` reference in the
   service, and the private-array/clone-accessor representation in the request source.
3. **A-F2 / B-F3 — sentinel semantics — FIXED (pinned).**
   `sentinelOnlyDeterminesOrderingAndHasMore` now loops seven non-order-malformed sentinel
   variants (`campaignKey=OTHER`, `grantedSeconds=0`, `validDays=null`, `enabled=null`,
   `revision=0`, sub-millisecond `publishedAt`, out-of-range `publishedAt`) with `limit=1`
   through the existing keyset stub: page 1 returns exactly the valid emitted row
   (`items=[POLICY]`, size 1 — no sentinel leak), `hasMore=true`, non-blank `nextCursor`;
   requesting page 2 with that issued cursor makes the malformed row emitted and fails
   `INTERNAL`. Moving whole-row `validate` into the all-roots loop turns page 1 red
   (mutant m8 below), so future validation reordering cannot silently change paging.
4. **A-F4 — leading-zero limit parsing — FIXED (exact).**
   `defaultsBoundsAndCardinalityAreExact` replaces the `isBetween(1,100)` loop with exact
   per-entry assertions `1→1`, `001→1`, `020→20`, `100→100`. All existing invalid-limit,
   cardinality, unknown-key and default-20 assertions are retained unchanged (no weakening).
5. **B-F2 — cursor/controller duplication — `deferred-with-owner`, untouched.** No
   refactor performed; belongs to the later boundary-normalization unit with R1.

## 2. Exact changed paths (8, all inside the existing 33-path allowlist)

Production (2, allowlist paths 3 and 5):

| Path | LF SHA256 |
| --- | --- |
| `backend/src/main/java/com/onecall/core/operations_iam/internal/trialpolicyread/OperationsTrialPolicyReadRequest.java` | `b8e13d8b5107024e85ee8ea00d93d81107fa06749b7d3ca82f26392bcb427a32` |
| `backend/src/main/java/com/onecall/core/operations_iam/internal/trialpolicyread/DefaultOperationsTrialPolicyReadService.java` | `7ee0f302893066261886a9d7a7e1b30b822aa36b775236fa4c7766315db9302d` |

Tests/guards (6, allowlist paths 11, 12, 13, 17, 25, 26):

| Path | LF SHA256 |
| --- | --- |
| `backend/src/test/java/com/onecall/core/operations_iam/internal/trialpolicyread/OperationsTrialPolicyReadRequestTests.java` | `cc5b3e124b45822c611dce2c3fa226385b4949a79aa11e3fca545ea4340e57b5` |
| `backend/src/test/java/com/onecall/core/operations_iam/internal/trialpolicyread/OperationsTrialPolicyCursorCodecTests.java` | `e836755ab8735c9cdf27a971a54470339946f56579c7d3b6b1934a1469a9e09f` |
| `backend/src/test/java/com/onecall/core/operations_iam/internal/trialpolicyread/OperationsTrialPolicyReadServiceTests.java` | `acd17920be4c3c5209ac1c2428ebf5b4ddfbc0139cf6d9eb45418ebfaa595490` |
| `backend/src/test/java/com/onecall/archtests/architecture/OperationsTrialPolicyReadBoundaryTests.java` | `9cb341b359cdc57a9c24dda13660608b58c4490a65985a64739699564de4b319` |
| `backend/src/test/java/com/onecall/archtests/architecture/CustomerCatalogOfferReadAclBoundaryTests.java` | `89c7d6b6a80eafeb1bdc7a9d7a4a001f3266a77614b2d4d1bc882be2ed484c55` |
| `backend/src/test/java/com/onecall/archtests/architecture/EvidenceRoleIvrAssociationAclBoundaryTests.java` | `ebf688902720c0da493bda8795a8ce9c236da804a4defebd4c54743854c5cb81` |

Production delta is exactly the digest representation change: Request gains the private
field + clone accessor and renames the private computation (5 diff lines); Service swaps
the two constant references for accessor calls (2 diff lines). No HTTP/SQL/JSON/cursor
wire change; no plan/Control/review/OpenAPI/migration/schema/ACL change; no new
implementation path. `git diff --check` clean.

## 3. Test hardening details (no new `@Test`, no deletion/skip/weakening)

- `OperationsTrialPolicyReadRequestTests.emptyFilterDigestIsFixedThirtyTwoBytesAndIndependentOfLimitAndCursor`:
  exact hex pin; independent `SHA-256(lp("filters")+int32(0))` recomputation; defensive-copy
  proof (`isNotSameAs` between accessor calls; zero-fill a returned copy, accessor still
  returns the pinned value); digest independence from `limit=100` parse and from a valid
  cursor parse (cursor issued via the fixture codec round-trips through `parse`).
- `OperationsTrialPolicyCursorCodecTests`: all 16 constant references switched to the
  accessor; `authenticatedRoundTripIsRandomizedOpaqueAndLimitIndependent` additionally
  encodes with a caller-owned copy, zero-fills that copy after encode, and proves the
  issued cursor still decodes to the anchor with a fresh accessor copy (encode consumes
  the digest immediately; caller mutation cannot pollute issued cursors).
- `OperationsTrialPolicyReadServiceTests`: budget test extended as in §1.2 (method name
  unchanged); sentinel test extended as in §1.3. All prior assertions retained.
- `OperationsTrialPolicyReadBoundaryTests`: supplement source guards added inside the
  existing `exactProductionAllowlistAndOwnerOnlySqlStayBounded` method (§1.2).
- Aggregate re-pins forced by the production byte change (algorithm replicated exactly —
  LF-normalized per-file `path hash` lines, sorted, joined + trailing newline, SHA-256;
  the replication reproduced all three pre-fix pins exactly before re-pinning):
  - 370-member aggregate (`CustomerCatalogOfferReadAclBoundaryTests`, excludes V019/V020):
    `db813241…` → `6a1d77089aca4050497c6ed44a6c3a33fa71aa484f3ddfa894d9d9e3bdc86f2d`.
  - 372-member all-main aggregate (same class):
    `a9dddbce…` → `664826a15d1939d089944a8db5e07cdacdc9665c87b27780e535df1ce54f4cbd`.
  - 369-member aggregate (`EvidenceRoleIvrAssociationAclBoundaryTests`, excludes V018/V019/V020):
    `b09d4963…` → `62536cca64a42d3e8e7c1b5160823ea0fd123739eba766da07014fd166209017`.
  Member counts unchanged (370/372/369). No other pin literal changed.

### Mutant battery (11/11 killed; bytes restored and SHA-256-verified after each)

Each mutant was applied to the real production file, the focused suite
`OperationsTrialPolicyReadServiceTests,OperationsTrialPolicyReadRequestTests,OperationsTrialPolicyReadBoundaryTests`
run (exit 1 required), then the original bytes restored. Every checkpoint mutant was
killed by the behavioral budget test itself; the boundary count guard and the 370-aggregate
pin also failed as expected collateral (production bytes changed).

| Mutant | Behavioral kill |
| --- | --- |
| m1 delete entry budget | `budgetExhaustion…` — authority `fetchOne` invoked (never-assertion) |
| m2 delete post-authority budget | `budgetExhaustion…` — `VALIDATION_FAILED` instead of 503 (parse ran) |
| m3 delete post-parse budget | `budgetExhaustion…` — `CURSOR_INVALID` instead of 503 (decode ran) |
| m4 delete pre-fetch budget | `budgetExhaustion…` — `verifyNoInteractions(policies)` violated |
| m5 delete post-fetch budget | `budgetExhaustion…` — `INTERNAL` instead of 503 (validation ran) |
| m6 delete pre-return budget | `budgetExhaustion…` — commit invoked (never-commit violated) |
| m7 delete post-commit budget | `budgetExhaustion…` — page returned instead of 503 |
| m8 move `validate` into all-roots loop | `sentinelOnlyDeterminesOrderingAndHasMore` — page 1 fails |
| m9 `"filters"`→`"filter"` domain drift | `emptyFilterDigestIsFixed…` — hex pin mismatch |
| m10 accessor returns raw array (no clone) | `emptyFilterDigestIsFixed…` — `isNotSameAs`/mutation + representation guard |
| m11 octal limit parse (`parseInt(text, 8)`) | `defaultsBoundsAndCardinalityAreExact` — `020→16≠20` |

## 4. Inventory deltas: ZERO

- No `@Test` method added, renamed, deleted or skipped; all extensions are inside existing
  methods. Re-measured with the exact guard algorithms: production Java **349**, test Java
  **239**, main resources **23**, migrations **20** (no V021); unit **1241**, integration
  **785**, annotation lines **2027**; test identity-set digest
  `5007aaf9f2fb977de92e3c10408b67dde6b1254267a8866b88febe44622a2a58` — byte-identical to S1.
- Because the inventory is identical, the S1-proven CI method maps
  (`pa44_unit_additions`/`pa44_container_additions`), annotation totals, POM 50 Failsafe
  includes, `exact_inventory` constants and all historical baselines remain byte-applicable;
  no CI/POM/README/S1-count edit was needed or made. Nevertheless, because production
  packaging bytes changed, **every** post-step was re-executed fresh (§5) rather than
  inherited from the prior green run.

## 5. Commands executed and results (from `backend/`, JDK21, offline)

1. Focused new + order guard:
   `./mvnw -B -ntp -o -Dtest=OperationsTrialPolicyReadRequestTests,OperationsTrialPolicyCursorCodecTests,OperationsTrialPolicyReadServiceTests,JooqOperationsTrialPolicyReaderTests,OperationsTrialPolicyReadWebTests,OperationsTrialPolicyReadConfigurationTests,OperationsTrialPolicyReadBoundaryTests,OperationsOrderReadBoundaryTests test`
   → **PASS**, **45/45** (Request 4, Codec 6, Service 13, Reader 2, Web 6, Configuration 2,
   Boundary 6, OrderBoundary 6), 0 failures/errors/skips.
2. Sibling-guard regression (17 classes incl. `ModuleBoundaryTests`, both re-pinned ACL
   guards, catalog draft/version, IVR, customer guards/web): → **PASS**, **130/130**,
   0 failures/errors/skips (re-pinned aggregates green).
3. Focused Failsafe:
   `./mvnw -B -ntp -o -Pcontainer-smoke -Dit.test=OperationsTrialPoliciesReadIT,OperationsTrialPolicyReadRoleLeastPrivilegeIT,OperationsOrdersReadIT,OperationsIvrSessionReadsIT verify`
   → **PASS**, Surefire **1241/1241** + Failsafe **41/41** (TrialPolicies 6,
   RoleLeastPrivilege 4, Orders 7, IvrSession 24), 0 failures/errors/skips, 07:48 min.
4. Final full clean verify (production changed after prior green):
   `./mvnw -B -ntp -o -Pcontainer-smoke clean verify`
   → **BUILD SUCCESS**, exit 0, total time **01:16 h**. Surefire **1241** tests
   (**137** `TEST-*.xml`) + Failsafe **785** tests (**50** `TEST-*.xml`),
   **0 failures, 0 errors, 0 skips**. `OperationsTrialPoliciesReadIT` 6/6,
   `OperationsTrialPolicyReadRoleLeastPrivilegeIT` 4/4, `PostgresContainerIT` 64/64.
   PA44 EXPLAIN re-captured under `role=TRIAL` for both prepared statements
   (bounded Limit + top-N Sort over `entitlement_metering.trial_policy_version`).
5. Verbatim source=CI=POM=XML checker (ci.yml "assert container smoke actually ran"
   block extracted unmodified to `/tmp/pa44-fix1-ci-inventory.py`; content-identical to
   the S1-proven extraction modulo CR): `python3 /tmp/pa44-fix1-ci-inventory.py`
   → **PASS**: `137/1241 + 50/785 = 187/2026; annotation lines 2027; POM 50; historical
   PA43 130/1202 + 48/775 and all older identities retained; zero skips/errors/failures`.
6. JAR parity + production dependency firewall (verbatim CI block,
   `/tmp/pa44-fix1-ci-firewall.py`): `jar tf` index + `dependency:list` then checker
   → **PASS**: `baseline37/34, ssm72/65, counterparts64, dependency-only8, packager1;
   deltas35/0 and31/0; 116 adversarial probes`; complete `BOOT-INF/classes`↔`target/classes`
   byte parity, 20 migrations exactly once, no test/fixture/ops packaging, no dependency delta.
   Executable JAR SHA256
   `931f305ab2591589af7cfa3f686aa4861d6355693c406184e9988dd6c27d1919`, **40283268 bytes**
   (differs from S1 `a9e7c8b9…`/40283231 exactly because production bytes changed).
7. Default/web JAR smokes (verbatim CI block, `/tmp/pa44-fix1-ci-websmoke.py`, java 21.0.13):
   → **PASS**, **264 probes**; default boot has no Tomcat/Netty/Jetty/Undertow/HikariPool;
   web profile exact problem shapes/headers/fresh traceIds; JVMs cleaned up.
8. PA44 trial-policies web-profile JAR adversarial probes (S1 ad-hoc script
   `/tmp/pa44-jar-probes.py`, unchanged): → **PASS**, **18 probes** (401/503 canonical GET,
   404 non-GET methods, 8 rejected aliases); native TRACE/ERROR dispatch excluded (plan R1).
9. `git diff --check` clean; final `git status --porcelain` shows exactly the S1 candidate
   paths (the 8 fix paths are a subset) plus this evidence artifact; the pre-existing
   untracked `.codex` marker, the Controller's own uncommitted Control intake edit and the
   two untracked review artifacts are untouched by this task.

## 6. Frozen inputs re-verified after the run

- Plan LF `69f1c794…`, S1 evidence `de3d6323…`, review A `d809a0e4…`, review B `dd5a2836…`
  — all equal the dispatch/Control values.
- OpenAPI LF `ce8de66d9bbc3c3e2fbbc6469f146e6d7e9b58223d3fd7c2187e95c26a6e7e30` unchanged;
  docs 12/14/15/17, PA25 SQL/runbook, V001–V020 untouched (no migration/grant/role/schema
  change; the full-run `PostgresContainerIT` 64/64 and both ACL guards re-prove the chain).
- `OperationsBoundaryFilter`/`CustomerBoundaryFilter` bytes untouched by this fix (their
  S1 delta pins remain valid; sibling guards green).

## 7. Residual risks and blockers

- No new defect was exposed by any test; no scope conflict; **no blocker**.
- Inherited plan §13 residuals unchanged: R1 rejected-alias ERROR-dispatch parity
  (deferred-with-owner, pinned by the frozen ERROR-branch guard), R2 `version_no`
  capacity-or-index closure before production enablement (EXPLAIN remains evidence-only),
  R4 live same-versionNo UUID tie unreachable, R5 sibling-local timestamp truth.
- B-F2 cursor-envelope/controller-glue duplication remains `deferred-with-owner` to the
  boundary-normalization unit (explicitly out of this slice).
- Key custody/rotation, TLS and live/production verification remain NOT EXECUTED
  (Security/Operations/Platform responsibility); this artifact is not a
  production-readiness conclusion.

## 8. Boundary confirmation

- Modified only the 8 already-allowlisted paths in §2 plus this new evidence artifact.
  No plan/Control/review/OpenAPI/migration/schema/ACL edit; no new implementation path;
  no `.codex`/`.pa44-*` file created; helper scripts live only in `/tmp`.
- No test deleted, skipped or weakened; no `@Test` inventory change; no CI/POM/README edit.
- No stage, commit, push, PR, merge, approval, ready action, reviewer request or external
  action performed. Public API/HTTP/SQL/JSON behavior and cursor wire format unchanged
  except the private digest representation.
