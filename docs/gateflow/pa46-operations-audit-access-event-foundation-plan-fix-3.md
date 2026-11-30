# PA46 — Final Bounded Plan-fix 3

- Task: `pa46-plan-fix3-gpt-20261130-01`.
- Role/runtime/provider: final bounded Plan-fix 3 author / Codex / `gpt`.
- Work unit: `PA46-operations-audit-access-event-foundation`; date: 2026-11-30.
- Gate: `plan fix 3`; author closure only, not implementation, independent acceptance or production readiness.
- Workspace: `/mnt/c/Users/Administrator/.codex/worktrees/pa46-operations-audit-access-event-foundation/codex-call`.
- Binding authority: Control's complete PA46 section, including accepted goal, user decisions **1A/2A**, second-re-review adjudication and final `plan fix 3` dispatch. Gateflow and planreview skills applied; the explicit bounded dispatch overrides automatic gate advancement/review-artifact creation.
- Exactly two authorized writes: cumulative `docs/gateflow/pa46-operations-audit-access-event-foundation-plan.md` and this new fix-3 record. No source/test implementation is authorized.
- Completion: **no blockers or new policy questions**; stop before another independent plan re-review, owned by the Controller.

## 1. Inputs, Provenance And Measurements

Read the complete cumulative plan, fix-1/fix-2, initial reviews `180804`/`182004`, first re-reviews `185054`/`191254`, both second re-reviews below, Control PA46 and Gateflow/planreview instructions. Direct source reads cover the exact source/tests/migrations/docs/build paths named by the reviews, including the two full customer-order ITs, fixtures, frozen V020 history/ACL guards, PA25 manifests, POM/CI method sets and OpenAPI package/lock/toolchain directory. All twenty migrations were read and their Flyway-compatible signed CRC32 values independently matched against PA25 history. No peer-review isolation restriction applies to this final fix: both submitted second reviews are authorized inputs.

Invocation preflight: ordinary Git cannot resolve the unchanged Windows-style `.git` pointer. Read-only commands used `GIT_OPTIONAL_LOCKS=0 git --git-dir=/mnt/d/codex-call/.git/worktrees/codex-call28 --work-tree="$PWD" ...` without editing metadata. Actual branch is `codex/pa46-operations-audit-access-event-foundation`; HEAD is `59d95f0b71431904516805b34217dfa8ea6350ce`. Initial status was only the pre-existing zero-byte untracked `.codex`; it remains outside task ownership. There was no inherited dirty plan patch to reconcile in this invocation.

All table hashes below are canonical LF SHA256. The plan and review/fix artifacts in this invocation are already LF; docs/14/docs/17 retain their existing CRLF materialization. Raw versus LF is explicitly distinguished rather than silently normalizing frozen files.

| Input | LF bytes / physical lines | LF SHA256 |
| --- | --- | --- |
| Cumulative fix-2 input | 163,989 / 1,009 | `743591171d6fce9d1b26ba08875ba133a849db8efa2dd8a359ba5fe2289be3bf` |
| Unchanged fix-2 record | 41,786 / 341 | `7c4f0fb58583b92082759295d9c503b931e983c2040bdf4b8b31b940d425889d` |
| Second A `docs/reviews/plan-review-20261130-202118.md` | 16,899 / 143 | `5c068cfe230eb1cc3022aaf98328eb739f5815d81d72e2d753dd21ebce5e2ebe` |
| Second B `docs/reviews/plan-review-20261130-203255.md` | 31,528 / 212 | `9ba19df1fa2f3d841116d77bcd6e1fce74478f7ef9c3351c965938a9e07586cf` |
| Corrected cumulative plan (fix-3) | **176,104 / 1,045** | **`294092ab7cc3b722af783601ede34a9c1b4dc3fb13c62251d360bc6f851cf9fc`** |

The corrected plan has **903 nonblank lines**, UTF-8 without BOM/replacement characters, raw=LF bytes/hash. Delta from fix-2: **+36 physical lines / +12,115 LF bytes**. This record's final raw/LF byte, physical/nonblank line and SHA256 metrics are emitted in completion after writing; its own full-file hash is intentionally not embedded in itself. No metric here claims generated implementation counts or executed tests.

## 2. Accepted Findings Closed

All dispositions are **accepted / 已修复 (plan-level)**. The historical failing reviews and fix-2 claims remain unchanged; only the new cumulative plan and this record state the updated author closure.

| Accepted correction | Prior defect | Exact correction / proof obligation | Cumulative-plan anchor |
| --- | --- | --- | --- |
| Second A finding 1; first A-F2 | `upgrade()` now reaches 021, but raw V020 replay `:136` and ACL reject `:243` encounter V020's HISTORY guard before ACL. | New target-020 helper; three historical methods stay at 20/449, while four original callers retain latest 21/450. Preserve raw replays at 019 and 020; separate current `v021HasOnlyExactOneTupleDelta` proves 020→021 and the single ACL tuple. Also cover raw V020 preservation replay `:293`, found in the same class. | §5.3.2 `:319`, §5.3.3 `:354`, §10.3 `:556` |
| Second B B2-F1; first B-F1; initial A2/B3 completeness | Mandatory `CustomerOrdersReadIT` successful-history range was 001..020 but absent from the closed 95-path boundary. | Add its exact path in §10.3 and §10.6; `:94` becomes `rangeClosed(1, 21)`, retaining exact ordered equality and the existing method. Boundary is **96 unique paths**, not 95. Existing Failsafe include and all 16 CI methods remain registered. | §10.3 `:556`, §10.5 `:717`, §10.6 `:743`, §12.7 `:921` |
| Second B B2-F2 | After `cd backend`, `cd .. && npm run check:s3` ran at root without `package.json`. | Execute `cd ../api/openapi`, `npm ci`, `npm run check:s3`; actual directory and locked-install prerequisite match CI. OpenAPI/package/lock sources stay frozen. | §13.1 `:950` |
| Associated second A finding 2 — vacuous HISTORY assertions | At 21 rows, `:244–248` passed merely because even clean V020 replay rejected history; rank20→21 was also wrongly moved to 22. | At target 020, clean committed replay must succeed before and after **each** mutant; six independent mutations require **1 ACL + 5 HISTORY** exact categories, savepoint no-write proof and full mutation rollback. Rank20→21 stays unchanged and collision-free; no V021 row exists here. | §5.3.3 `:354`, §12.8, closure table §14.1.1 `:979` |

### 2.1 Code-generation-ready Historical/Current Organization

Shared `@BeforeEach start()` remains a fresh target-019 fixture; `@AfterEach stop()` closes the current fixture on success/failure. Add `upgradeToV020()` with explicit `.target("020")`, migration result 1, validate, repeat 0, exact 20-row/001..020 history and 449 ACL equality. Do not run live PA25 450/21 provisioning at target 020. Existing `upgrade()` remains untargeted, result 2 from 019, validate/repeat 0.

| Original method / call site | Setup/target and assertions | Cleanup / registration |
| --- | --- | --- |
| `v020ReplaysOldAndCompleteStatesExactly`, `:122–140` | Preserve historical provision and two raw replays at 019 →449, history stays19. Replace `:134` with target-020 helper; replay `:136` at exactly20, retain `:137` 449, prove full snapshot/business snapshot equality and admin role restoration. | Commit replay, close connection; per-test fixture closes. Name unchanged in PA42 CI set. |
| `completedHistoryCannotRepairMissingGrantsOrAcceptInvalidSelfRows`, `:241–249` | Target020 at `:242`; new `rejectsAtV020` wraps existing rejects for `:243` ACL and `:244–248` HISTORY. New `assertV020CompleteReplayIsNoOp` commits an unmutated replay before/after every mutation and checks 20/449/snapshot/role. | Existing rejects savepoint proves rejected SQL preserves mutated state; whole transaction then rolls back the mutation. Positive controls must succeed, never be swallowed. Both helpers are non-tests. Name unchanged. |
| `successAndFailurePreserveEveryWriteInventory`, `:279–297` | Historical injected failures remain at019; target020 at `:288`; raw SQL `:293` never runs after021; preserve business/full-snapshot equality. | Committed replay + connection close + `@AfterEach`. Name unchanged. |
| Four original latest callers `:92,:105,:142,:251` | Keep untargeted019→021 helper and relevant450/21 assertions; `:179` is latest450, whereas historical `:137` is449. | Normal per-test close. Rename only fresh/latest method as below. |
| New `v021HasOnlyExactOneTupleDelta` | Close inherited019 fixture, replace with `start("020")`; assert20/449; local untargeted migrate1/validate/repeat0; assert21/001..021, exactly one V020/V021 row,450 oracle, forward delta exactly the one PA46 tuple/reverse delta empty, new table empty. Only now live provision apply/check and reassert21/450. | Capture business snapshot **after** migration, assert unchanged across provision; never compare unfiltered table-name snapshots across table creation. No raw V020 SQL; replacement fixture closed by `@AfterEach`. |

V020 remains frozen: `V020__customer_order_read_privileges.sql:1911–1933` accepts only19/20 history and precedes ACL (`:2012`); no test “fix” changes the migration or weakens rejection categories. `rejects` is actually at `CustomerOrderReadPrivilegesIT:190–208`; the additional preservation replay is at `:293`, not `:292`. These anchors were re-read directly.

### 2.2 Exact CI/Failsafe Method Manifest

Retain existing POM includes `**/CustomerOrderReadPrivilegesIT.java` (`backend/pom.xml:228`) and `**/CustomerOrdersReadIT.java` (`:227`). There are still exactly two new IT includes planned, so **52→54**, not55.

In `.github/workflows/ci.yml:2618–2629`, replace only the fresh/latest method name in `pa42_container_additions` and preserve the other nine. Add the V021 method separately in `pa46_container_additions` under `com.onecall.archtests.container.CustomerOrderReadPrivilegesIT`; disjoint union/report equality must be these **11** methods:

```text
v020HasOnlyExactSeventeenTupleDelta
freshAndV019UpgradeReachTwentyOneMigrationsAnd450Tuples
v020ReplaysOldAndCompleteStatesExactly
v020RejectsPartialExtraWrongGrantorAndGrantOptionStatesAtomically
v020RejectsAuthorityHistoryTopologyAndProvenanceDrift
customerRoleCanReadOnlyApprovedColumns
localRoleIsVerifiedAndRestoredAfterCommitRollbackAndReuse
successAndFailurePreserveEveryWriteInventory
authorityProvenanceDatabaseAndDependencyDriftRejectAtomically
completedHistoryCannotRepairMissingGrantsOrAcceptInvalidSelfRows
v021HasOnlyExactOneTupleDelta
```

`com.onecall.archtests.container.CustomerOrdersReadIT` retains its existing **16-method** set (`ci.yml:2600–2617`), including `postgres16FullChainAndCustomerRuntimeRoleAreUsed` at `:2601`. Do not rename/remove that method or its include to hide the history failure. Failsafe reports must contain it and all eleven privilege tests with zero skips/errors/failures; §12.7 retains the independent registration-negative experiment and new-IT report checks. No CI/POM/test file was edited in this task.

## 3. Re-measured Inventory And Guards

| Surface | Directly measured baseline / classification | Planned disposition |
| --- | --- | --- |
| §10.6 implementation maximum | **96 entries =96 unique =90 existing +6 new** | Added only `backend/src/test/java/com/onecall/archtests/container/CustomerOrdersReadIT.java`; other95 paths unchanged. |
| Path categories | 9 main Java,80 test Java,1 migration,6 other | Six new paths =2 main Java +3 test Java +1 SQL; five Java total. |
| §5.3.2 per-call-site table | **27 rows**:15 current,7 historical,1 shared setup,1 split helper,3 mixed phases | Historical definitions/decompositions are not current450 assertions; 7 original helper callers split4 latest/3 historical. |
| §10.3 current-state manifest/guard table | **117 data rows**:106 current or current-with-historical-coverage,8 historical,2 mixed,1 reconstruction generator | Four bold category separators excluded; repaired one pre-existing four-cell CI row to the same five-column table shape. Rows are inventory obligations, not117 distinct source assertions. |
| Filter/service/list census |17 filter constructions =2 main+15 tests/helpers;3 direct service constructors;40 audit-list calls =35+2+2+1 | Existing signature/provider/trace corrections unchanged. Fully qualified filter construction `OperationsOrderReadBoundaryTests:474` included. |
| Migration-result census |54 `migrationsExecuted` occurrences /17 files | Existing current/historical/zero classifications preserved except the specified 4/3 caller split. New helper/test result sites will increase the post-implementation census; do not report54 as a future total. |
| Absolute history literals |15 `isEqualTo("20")` sites /14 files | All current→21; separate historical19/20 replay assertions remain historical. |
| Applied/history-info guards |15 `applied()).hasSize(20)` sites /14 files;1 `info().all()).hasSize(20)` | Current→21; target013 applied size stays13. Customer-evidence `:692` and subject-detail `:377` already classified current in §10.3. |
| Closed-range enumerations |**3** `rangeClosed(1,20)` sites | `CustomerOrdersReadIT:94`, `OperationsCatalogDraftLifecycleIT:13`, `DatabaseRuntimeAclRbacHardeningIT:608` all→21; hardening row's `:606` names containing method. |
| Production/discovery baseline |357 main Java +23 resources =380;250 test Java;20 migrations |359 main +24 resources =383 after2 main Java/1SQL additions; existing path reclassification adds no new source file. |
| Aggregate manifest exclusions |Evidence boundary excludes V018–V021 (4); catalog-offer excludes V019–V021 (3) |383−4=**379**,383−3=**380**; distinct frozen aggregate proofs retained. |
| PA25 JSON/guards |449 ACL tuples,20 history entries,43 routines;3 `<>449` sites,1 `history <>20` |450/21/44 routines; customer ACL92 unchanged; graph7 logins/12 memberships/8 Operations SET edges unchanged. |
| Completed-V020 negative proofs |6 mutants =1 ACL+5 HISTORY |12 clean replay controls, two around each isolated mutant, at20/449. No HISTORY success merely from21-row history. |

The discovery union is not certified solely by decimal counters: §10.5 keeps history queries, ranges, target/migration deltas, ACL oracles, reconstruction generators, hash/manifest guards, source constructors and CI totals. The new `CustomerOrdersReadIT` row closes the concrete omission exposed by that sweep. Source/current counts above were recomputed, not inferred from fix-2's claim of closure. Final Java method/test totals remain implementation-time report measurements, never invented here.

### 3.1 Every Existing Migration-result Anchor Re-measured

These are the **54 current source sites /17 files**, not blanket replacements. Exact per-site target/current dispositions remain cumulative §5.3.2/§5.3.3/§10.3; historical target-qualified/zero results stay.

| File | Current line anchors |
| --- | --- |
| `CustomerBusinessNumberReadPrivilegeIT.java` |44,47,218 |
| `CustomerBusinessNumbersFixture.java` |66 |
| `CustomerCatalogOfferReadPrivilegesIT.java` |171,312,462,480 |
| `CustomerCatalogOffersFixture.java` |67 |
| `CustomerEvidenceReadPrivilegeIT.java` |50,51,494,581 |
| `CustomerMeFixture.java` |87 |
| `CustomerOrderReadPrivilegesIT.java` |71,73; 7 helper callers92,105,134,142,242,251,288 split as above |
| `CustomerSubjectDetailReadPrivilegeIT.java` |51,414,466,516,554,572,593 |
| `DatabaseRuntimeAclRbacHardeningIT.java` |110,124,128,145,325,327 |
| `EvidenceMediaReadIT.java` |245 |
| `EvidenceMediaReadRoleLeastPrivilegeIT.java` |135,210 |
| `EvidenceRoleIvrAssociationAclIT.java` |44,562,620,672 |
| `PostgresContainerIT.java` |1231,1232,1233,1234,1235,1237,1427 |
| `ProductionDatabaseIdentityProvisioningIT.java` |124,730 |
| `SharingAdmissionRoleLeastPrivilegeIT.java` |50 |
| `SharingQueryFixture.java` |70 |
| `SharingRoleLeastPrivilegeIT.java` |62,191,204,208,607,646,680 |

## 4. OpenAPI Command Correction

Actual implementation validation directory: **`api/openapi`**. After the Maven steps run from `backend`, the exact continuation is:

```bash
cd ../api/openapi
npm ci
npm run check:s3
```

This matches CI's install/check working directories (`.github/workflows/ci.yml:3783,:3786`), locked install (`:3784`), script (`:3787`, `api/openapi/package.json:20`) and Node22.23.4 (`:3777–3781`). `npm ci` is required unless dependencies already reflect that exact committed lock; the reproducible plan always runs it. Do not create a root package, change OpenAPI/spec/toolchain files or update the lockfile. The implementation report must record actual directory/commands/exits. These commands were **not run** in this read-only plan fix.

## 5. Reconciled Prior Closures And Residuals

Cumulative §14.1.1 now explicitly reconciles A-F1/A-F2, B-F1–B-F9, initial A1–A5/B1–B8 and second-round findings. A-F2's old fix-2 claim that `:137` becomes450 and `:248` becomes22 is superseded: both remain historical449/rank21 at target020. B-F1/A2/B3's former95-path completeness claim is superseded by96 and the missing current-history row. B2-F2 is closed by the CI-aligned directory/install command. A-F1 and all other independently confirmed closures remain in force, without pretending the second reviews passed.

Preserved obligations: one **PA46-S1 behavior slice**;1A filter denials and fail-closed precedence;2A docs/14 amendment only at implementation; immutable V001–V020/OpenAPI/docs17; exact single intrinsic ACL delta; A2/null/cursor/wire behavior; catalog-wide table digests and transient mutation red/green/restoration; distinct traces; qualifier-safe bean names; bounded healthy/saturated availability evidence; append-only README/runbook amendments with historical-body bytes/consumer count unchanged; docs/14 frozen44/523/28+16 versus current45/532/28+17, EOF appendix isolation and8/8/8.

| Residual IDs | Preserved classification / owner / destination |
| --- | --- |
| R-PA46-01/03 |Fixed in planned current slice by2A/1A, not deferred. |
| R-PA46-02 |Assigned later separately confirmed R12 remediation; PA45/Security. No range/precision CHECK here. |
| R-PA46-04/05 |Accepted defensive/unreachable-principal and commit-before-response over-record consequences; PA46/Backend, later Operations/response hardening if needed. |
| R-PA46-06/07 |Assigned independent ACL/database/pool-role-graph unit; PA46/Security and PA45/Security. Not WORM or broader principal hardening. |
| R-PA46-08/09 |Assigned later confirmed access-event read-model unit (PA46/Operations) and PA45 backend/logging hygiene (PA45/Backend). |
| R-PA46-10/11 |Assigned retention/runbook (Operations/Backend, docs17Q13) and later security audit-conformance domain/CHECK migration (PA46/Security). |
| R-PA46-12/13 |Assigned capacity unit/docs18 and observability/security-operations (PA46/Operations). |
| R-PA46-14 |Assigned PA46/Security+Operations, docs17Q13/docs18: sustained anonymous amplification/fairness/starvation. Bounded healthy2/2 and forced-saturation allowed0/2 are evidence, not mitigation or production-SLA claims. |

No residual is newly unclassified, no accepted blocker is deferred, and no new user decision or broader security/ACL/R12 work is introduced.

## 6. Read-only Validation And Write Boundary

Performed read-only source/path discovery, complete-file reads, UTF-8/line/byte/SHA256 measurements, POM XML/PA25 JSON parsing, source constructor/call/result/history/range scans, exact path and method-set checks, all20 migration CRC32 comparisons, and Git status/diff/whitespace inspection with optional locks disabled. Python's unversioned command was absent; validation used `python3`. Intermediate table/heading selectors and new-path lexical placement were corrected before the successful final checks; no failed check was treated as passing or used to execute product tests.

Frozen set digest method: sort repository-relative paths; for each regular file append UTF-8 `path + NUL + raw_SHA256 + LF`; SHA256 the concatenation. Whole-workspace scope proof excludes **only the two authorized paths**. Invocation baseline is **2,712 protected existing regular files**, digest **`0dbd3700c656a56267102d10d3654cd97a046974ee3fd9d64568ac642799bf29`**. **Final comparison: PASS**, same2,712 paths and identical digest; no protected file changed/was added/removed, including source, tests, migrations, OpenAPI, CI/POM, README/runbook, docs14/docs17, Control, reviews, earlier fixes and private `.codex`. Exact inventory, preserved residual-body equality, CI method-set reconciliation, UTF-8 and whitespace assertions also passed.

| Frozen surface | Measured raw set/file identity |
| --- | --- |
| V001–V020 (20 files) |Set digest `89066d63528b183f3b574ec2b111d2383ac0ba92e09950ff51e526cc720d08a7`;20 signed Flyway CRC32 values match immutable PA25 history. |
| OpenAPI tree (10 files) |Set digest `b713977c7cf8f44dce33029d0ae73fefdf7202916ede0b9295406568cb4f6779`; no dependencies installed. |
| docs/14 |Raw921,490 bytes/4,995 lines, SHA256 `0a65833d202e566e56f8c11bcd27734812a62a27e8c9c5342b42301720a17b31`; LF `bd898f2978c186cf1ccc41c83807f226c6b5aeb7121bc07486748e16453c8c58`. |
| docs/17 |Raw120,213 bytes/918 lines, SHA256 `933e512c8afcbc9cefef820ec8d6b194f272cf288dbead79dc5da49a8d5602d5`; LF `9f5590b0c51a96651289e082a239db726160d7bc6111d92a0dbffdeddf7ce60f`. |

Maven, npm, Docker/PG16 suites, executable docs checks, dependency installation and transient mutation experiments were **not run**; they remain implementation-time obligations, not claimed green evidence. Only read-only checks run at this gate. Git's CRLF warnings describe checkout policy; no frozen files were rewritten/normalized.

Finalization emits this record's metrics and repeats the protected-set comparison outside the self-hashed artifact. Observed task diff: modified cumulative plan plus new fix-3 only; pre-existing `.codex` remains unowned/unmodified. No stage/commit/branch creation/push/PR/merge/approval/mark-ready/reviewer request/external comment/Control mutation/implementation/re-review was performed.

**Plan-fix complete; no blockers. Stop before another independent plan re-review.** This is not permission to skip acceptance or implement.
