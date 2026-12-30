# PA57 Plan Fix 2 — Exhaustive Live-Consumer Closure

## 1. Task, authority and output boundary

- Task/provider: `pa57-plan-fix2-gpt-20261229-210500`; sole GPT/high plan-fix author; 2026-12-29.
- Workdir: `/mnt/c/Users/Administrator/.codex/worktrees/pa57-ivr-direct-outbound-authorization-foundation/codex-call`; branch: `codex/pa57-ivr-direct-outbound-authorization-foundation`; verified entry HEAD: `f96d91bc48237805e0365c66a1da1ef01a86f7da`.
- Binding authority: active PA57 Control, especially its accepted High **PA57-PR-A4** and rejection of re-review B's pass as insufficient. Read the fixed plan, fix-1, both original reviews, both re-reviews and the real test/source/POM/helper/workflow consumers. A1/A2/A3 and duplicate-B dispositions remain intact.
- This is a plan-only correction, not implementation or approval. The confirmed endpoint, one end-to-end S1, 96 planned new identities, contract/schema/role/provider exclusions and owner-preserving retry design do not change.

Exactly two repository output paths are authorized and produced:

1. EDIT `docs/gateflow/pa57-ivr-direct-outbound-authorization-foundation-plan.md`.
2. ADD `docs/gateflow/pa57-ivr-direct-outbound-authorization-foundation-plan-fix-2.md` (this artifact).

No Control, review, fix-1, implementation, test, CI, contract or other repository path is edited. Initial untracked `.codex` remains untouched. Read-only Git inspection uses the existing explicit `--git-dir=/mnt/d/codex-call/.git/worktrees/codex-call71` / `--work-tree` mapping; the Windows `.git` pointer is not repaired. No staging, commit, branch creation, external lookup or external action occurs.

## 2. Finding disposition and exact plan changes

**PA57-PR-A4, High — addressed at plan level; runtime proof remains unexecuted.** The original 42-file/19-inverse closure omitted seven existing tests with direct live source/count/CI assertions. Reading the real files confirms all seven would fail after the planned source and CI inventory growth if left untouched. They are mandatory compatibility edits, not optional cleanup and not seven new test classes.

- §3 now lists all seven exact filenames, giving **49 future implementation files / 26 edited-existing inverses**. §3.1 adds each actual pre-PA57 LF anchor. No new implementation path beyond those seven omissions is added.
- §8.3 separates **current live** expectations from **historical predecessor** expectations, gives every newly enrolled method's exact responsibility, and explicitly updates live assertions in the three already-enrolled adapters as well. No stale current count is hidden by projecting its input backward.
- Current raw source expectations become450/318; current unit/native counts become184/1588 and73/1024; combined methods2612, annotation2613 and includes73. The helper/workflow literals, current guard/error text and XML method totals follow those targets. Historical stage constants, inverse data, manifests and hashes remain unchanged.
- The exact PA57 projection comes before PA52→PA51→PA50→PA49 reconstruction. PA52 delegates only the exact new-path and method registries; every changed test/source/CI/doc file first reconstructs its §3.1 prehash. PA57 inverses never call older adapters, avoiding cycles. Whole-hash/exact-once/idempotence/corruption/wrong-order checks remain mandatory.
- §8.1 boundary pins, §§10–11 stop/completion requirements and the plan-fix completion contract all use49/26. §10.1 now directly selects all seven omitted consumers, adding53 existing methods: adjacent33/219, with the new7/56 giving40/275. No Java or Python method identity is added, removed or renamed by this correction.

Earlier accepted fixes remain binding: exact independent customer-filter bypass and Available-verifier full-chain proof (A1); confirmation configuration constructor plumbing (A2/duplicate B); decision/source-only genuine23505 retry and full-rollback reservation-owner failures (A3); existing three-value Denial and internal-only callee/docs14 overlay. No owner/API/schema expansion is introduced.

## 3. Exhaustive consumer audit

### 3.1 Scope and independent search surfaces

The audit scans **all306 existing Java test sources**, not merely the seven names or only the focused command. These contain177 ordinary unit classes/1532 methods and69 native classes/984 methods; the other60 Java sources have no ordinary test method. All28 architecture test classes are included. Also audited: `.github/scripts/test_ci_validation.py` (91 identities), `.github/scripts/ci_validation.py`, inline `.github/workflows/ci.yml` assertions, `backend/pom.xml`, the test resource, and all three non-Java tests: `shared/qa/business.test.js`, `shared/qa/call-task.test.js`, `shared/qa/runner-exit.test.js`.

Two complementary passes establish closure:

1. Exact current numeric/literal searches, including440,306,467,177,1532,69,984,2516,2517, underscore/comma spellings, helper constants, workflow totals/lengths/guards and XML assertions. A repository-wide hidden-file search, excluding Markdown, confirms the executable old440/306/1532/2517 and corresponding helper-literal consumers are precisely the ten Java files below plus the already-enrolled helper/helper-test/workflow paths. Numeric hits in hashes, SQL checksums, JSON overflow and crypto golden vectors are not inventory expectations and are not changed.
2. A separate reader walk for `Files.walk`, `Files.list`, `ci_validation`, `workflows/ci`, `pom.xml` and `prePa49Source`/`prePa50Source`/`prePa51Source`/`prePa52Source` finds **41 candidate Java reader files: 25 architecture +12 container +4 other**. Inspect their current assertions, source/identity/manifest readers and delegation, including nonnumeric hashed inventories. This confirms the three existing adapters are the finite projection hooks for older consumers; there is no further unlisted direct live-count/CI consumer.

Read-only search forms, from repository root (search matches are evidence to classify, not instructions to replace all numbers):

```bash
rg -n --hidden --glob '!*.md' --glob '!.git' '\b(440|306|467|177|1532|69|984|2516|2517)\b|UNIT_CLASSES|UNIT_METHODS|current_method_totals|current_line_scan_total|exact_inventory' backend/src/test .github shared/qa
rg -l --glob '*.java' 'Files\.(walk|list)|ci_validation|workflows/ci|pom\.xml|prePa(49|50|51|52)Source' backend/src/test/java
```

### 3.2 Ten current Java consumers: seven additions and three existing adapters

Every filename in this subsection has exact prefix `backend/src/test/java/com/onecall/archtests/architecture/`. Source line references describe the unchanged entry files, not future line positions. Full paths and LF anchors are enumerated in §4 and in plan §3.1.

| Newly enrolled consumer | Entry direct live reads | Required future edit; retained historical contract |
| --- | --- | --- |
| `CustomerCatalogOfferReadAclBoundaryTests.java` | :136 production440/resources27; :155 unit1532/native984/annotation2517; :160 current workflow totals/scan |450/27,1588/1024/2613 and matching current workflow. Its :139/:142 manifests and :156–159 historical identity projections retain exact419/383 manifest counts/hashes, pre-PA51 identity hash and2130-method set/hash, excluding only exact PA57 additions through the delegated registry. Eight existing methods. |
| `CustomerOrderCreationBoundaryTests.java` | :101 raw440/306; :109 POM includes69; :110 workflow current totals, scan, class/include lengths and XML totals |450/318,73 includes and current184/1588/73/1024/2613 literals. Retain `pa41_start_*`, older method/scan totals, exact owner directories and delegated offer-read proof. Eight existing methods. |
| `CustomerOrderReadBoundaryTests.java` | :73–77 current workflow totals/scan/XML/class/include literals; :82/:85 raw440/306 |Current target literals and450/318; retain V020, both prior IT includes and mismatch negatives. Five existing methods. |
| `OperationsCatalogDraftBoundaryTests.java` | :20 raw440/306 |450/318 only for live counts; exact five-file draft owner directory and all older projection/frozen assertions remain. Eight existing methods. |
| `OperationsCatalogVersionBoundaryTests.java` | :12 raw440/306 |450/318 only for live counts; preserve all owner/module/SQL and projected predecessor checks. Eight existing methods. |
| `OperationsTrialPolicyWriteBoundaryTests.java` | :100 raw440/306 and helper `UNIT_CLASSES = 177`, `UNIT_METHODS = 1532` |450/318 and184/1588 helper literals. Keep the three old IT includes, pre-PA49 inverse bodies/pins and delegation through PA50→PA51→PA52 with PA57 first. Eight existing methods. |
| `EvidenceRoleIvrAssociationAclBoundaryTests.java` | :179 current workflow class/include lengths, totals/scan and XML method totals |Current184/73/73,1588/1024,2613 and exact XML totals. Preserve every historical `pa35_*`/`pa36_*`/`pa38_*`, `[788, 556]`,1345,1127/738 and1866 assertion in `ciPomAndOrdinaryMethodInventoryMatchExactly`. Eight existing methods. |

The above are exactly **seven files /53 methods =8+8+5+8+8+8+8**. No additional omitted file was found.

Already-enrolled current consumers, also explicitly covered by the plan's mapping:

- `CustomerOutboundCallTaskBoundaryTests.java:568-569`: live POM69→73; helper177/1532 and69/984→184/1588 and73/1024. Its eight methods and all historical manifests/inverses/identity checks remain; raw reads that bypass older hooks must receive PA57 projection only when checking history.
- `IvrInboundResolveBoundaryTests.java:281`: live workflow guard/diagnostic1532→1588, current totals1532/984→1588/1024 and annotation2517→2613. Retain its six methods, 54-unit/40-native PA51 method sets, historical hashes and failure cases.
- `IvrActivationConfirmBoundaryTests.java:285-286`: live440/306→450/318 and helper177/1532→184/1588; keep all prior IT includes. Its six methods, PA52-only94 identities and pinned21 new-production hashes stay historical. Its `prePa52Source` and exact new-path/method predicates provide PA57-first projection/subtraction to downstream readers.

### 3.3 Unchanged consumers and exclusions

The other **18 architecture test classes** require no file edit for this count/CI change. Exact prefix is again `backend/src/test/java/com/onecall/archtests/architecture/`:

- `BootstrapDependencyBoundaryTests.java`, `ModuleBoundaryTests.java`: unchanged module/dependency contracts, no current count/CI literal repin.
- `CustomerApiBoundaryTests.java`, `CustomerBusinessNumberBoundaryTests.java`, `CustomerCatalogOfferBoundaryTests.java`, `CustomerEvidenceBoundaryTests.java`, `CustomerSubjectActivationBoundaryTests.java`, `CustomerSubjectClaimBoundaryTests.java`, `CustomerSubjectDetailBoundaryTests.java`.
- `OperationsActivationReadBoundaryTests.java`, `OperationsAuditReadBoundaryTests.java`, `OperationsCatalogProductReadBoundaryTests.java`, `OperationsIvrSessionReadBoundaryTests.java`, `OperationsLifecycleBoundaryTests.java`, `OperationsOrderReadBoundaryTests.java`, `OperationsSubjectReadBoundaryTests.java`, `OperationsTrialPolicyReadBoundaryTests.java`, `SharingQueryBoundaryTests.java`.

Their relevant reads are unchanged scoped/package/resource/module/ACL inventories or historical hashes/manifests already projected through the existing adapters. For example, `OperationsIvrSessionReadBoundaryTests` delegates frozen bytes to `OperationsTrialPolicyWriteBoundaryTests.historicalBytes`; `SharingQueryBoundaryTests` retains its scoped sharing inventory and unchanged CI marker rather than a PA57-sensitive live count. A broad production SQL/provider exclusion scan still applies to the new code; it is not a reason to remove an old assertion.

The **16 non-architecture candidate readers** likewise add no missing live-count/CI edit:

- Exact prefix `backend/src/test/java/com/onecall/archtests/`: `CustomerOutboundCallTaskConfigurationTests.java`, `OperationsIvrSessionReadConfigurationTests.java`, `SharingPersistenceConfigurationTests.java`. These scan unchanged packages or enforce an unchanged prohibited-provider rule, not total source/CI inventory.
- Exact prefix `backend/src/test/java/com/onecall/archtests/container/`: `CustomerBusinessNumberReadPrivilegeIT.java`, `CustomerEvidenceReadPrivilegeIT.java`, `CustomerSubjectDetailReadPrivilegeIT.java`, `DatabaseRuntimeAclRbacHardeningIT.java`, `EvidenceMediaReadRoleLeastPrivilegeIT.java`, `OperationsActivationReadsIT.java`, `OperationsCatalogVersionRoleLeastPrivilegeIT.java`, `OperationsIvrSessionReadsIT.java`, `OutboundTaskCancelIdentitySchemaIT.java`, `ProductionDatabaseIdentityProvisioningIT.java`, `SharingAdmissionRoleLeastPrivilegeIT.java`, `SharingRoleLeastPrivilegeIT.java`. Migration/script/temp-directory inventories remain unchanged; historical docs/provisioning reads retain the existing projection chain.
- `backend/src/test/java/com/onecall/core/sharing/internal/keysource/FileMediaPlaybackSigningKeyProviderTests.java`: temporary key-directory inventory, unrelated to source/POM/CI counts.

The remaining Java files, test resource and three JavaScript test files contain no additional affected current count/CI assertion. `MediaPlaybackCredentialAuthorityTests`' standalone177 is a crypto golden-vector value, not a unit-class count. Checksums/hash substrings, historical numeric values and overflow fixtures are likewise not replacements. The already-enrolled Python helper tests retain all91 identities: only current count fixtures/expectations and independently derived changed decoded-body hashes are updated as plan §8.3 requires. The workflow's live aggregate2516→2612 is included, not confused with the annotation count2517→2613.

## 4. Exact added pre-PA57 LF anchors and inverses

LF normalization is CRLF→LF replacement only, without whitespace/EOF repair. These actual entry hashes are the seven **additional** inverse keys; together with the19 existing entries they equal exactly the26 edited-existing paths in plan §3.1. Each future inverse stores its actual final posthash and bounded exact edits and restores the whole prehash below before any older inverse. Posthashes are deliberately not invented before implementation exists.

| Exact existing path | LF lines | Pre-PA57 LF SHA256 |
| --- | --- | --- |
| `backend/src/test/java/com/onecall/archtests/architecture/CustomerCatalogOfferReadAclBoundaryTests.java` |163| `155e4ff3db00e42c50de8f762a53263c408b4b913c7003166a4e8eba53e2b215` |
| `backend/src/test/java/com/onecall/archtests/architecture/CustomerOrderCreationBoundaryTests.java` |112| `bc5115713a7fe92d01d4b5f01c7728160817e7b8ab9e8ce241881cb113322b33` |
| `backend/src/test/java/com/onecall/archtests/architecture/CustomerOrderReadBoundaryTests.java` |88| `b75681fc225445530e1d8027819b2cb7f711603e9a50e6c831db6cc9acc2d69d` |
| `backend/src/test/java/com/onecall/archtests/architecture/OperationsCatalogDraftBoundaryTests.java` |51| `f9ddf2e4d19c0dd9c5c321972c2fd3bb9b6a398cf0695c41839c577e6dbb4d13` |
| `backend/src/test/java/com/onecall/archtests/architecture/OperationsCatalogVersionBoundaryTests.java` |39| `9fd06bee3f3674bae39755204558d1acce53cc8bc00a6ae40a8763834bf3ea87` |
| `backend/src/test/java/com/onecall/archtests/architecture/OperationsTrialPolicyWriteBoundaryTests.java` |101| `64f7685300afa54d53b13c4a87b8f137542bd7f261e7e573049a3ff648674254` |
| `backend/src/test/java/com/onecall/archtests/architecture/EvidenceRoleIvrAssociationAclBoundaryTests.java` |185| `1a994fa87aa75c7ea196947c6ade683db6320c786274c082c46860b619e01a64` |

## 5. Recomputed arithmetic

| Inventory | Exact result |
| --- | --- |
| Closed future implementation paths |10 new production +6 edited production +12 new test Java +13 edited test Java +4 build/CI +3 docs +1 new completion artifact = **49**, previously42. |
| Edited-existing inverses/anchors |6 production +13 tests +4 build/CI +3 docs = **26**, previously19. The13 tests are3 adjacent +3 adapters +7 consumers. |
| New paths / touched Java paths |23 new paths =10 production +12 tests +1 completion;26+23=49. Touched Java =16 production +25 tests =41;41+7 build/CI/docs+1 completion=49. |
| Production/main/resources |440+10= **450 Java**;467+10= **477 main files**;27 resources unchanged. |
| Test Java sources |306+12= **318**;12 =7 unit/architecture +4 IT +1 annotation-free fixture. Existing-file edits add no source files. |
| Unit classes/methods |177+7= **184**;1532+56= **1588**. |
| Native classes/methods |69+4= **73**;984+40= **1024**. |
| Combined execution / new methods |184+73= **257 classes**;1588+1024= **2612 methods**;56+40= **96 new methods**, unchanged identities. Baseline246/2516. |
| Annotation scan / includes / helper |2517+96= **2613 annotation lines** (one above method count, as before);69+4= **73 POM IT includes**; **91 Python test identities** unchanged. |
| Focused existing units / combined units |26/166 +7/53 = **33/219**; with new7/56 = **40/275**, replacing33/222 combined. Selection changes only, not additional test identities. |
| Focused native |Existing12/180 unchanged; new4/40; combined **16/220**, not full native proof. |
| Frozen inventories / probes |24 migrations,49 OpenAPI operations,19 module edges unchanged; direct JAR11 probes ×2 error paths =22, Available full-chain proof still separate. |

All current plan write-set/boundary/completion pins now use49/26. Historical40/42/17/19 counts, docs/17/19 references, native40 methods, prior baseline literals and source line numbers are not blanket replacement targets. Historical fix-1 and reviews remain immutable even where their prior arithmetic is superseded here.

## 6. Read-only validation and hashes

Self-checks performed (static evidence, not runtime tests):

- Confirm entry HEAD/branch through the existing mapping and inspect initial/final scope. Expand every §3 row literally, verify its declared row count,49 unique paths,26 existing edits and23 not-yet-existing additions, and equality of the EDIT path set with all26 §3.1 inverse/anchor keys.
- Independently recompute **all26** pre-PA57 LF hashes from real files, not just the seven additions; all match. Verify each newly documented existing method name against actual source and the seven-method-count sum53.
- Enumerate all current source/resource/test/migration counts, ordinary method identities, annotation lines, POM IT includes and Python AST `test_` identities. Recompute focused command33/219 and native12/180 from actual source; compare the planned56 unit +40 native method names with entry HEAD: all96 unchanged and unique.
- Review the exact plan diff and bounded whitespace check; assert the only tracked edit is the plan and the only new task output is this fix-2 artifact. Confirm Control, all four reviews, fix-1, source/tests/CI and other tracked files remain unchanged. No source/test/POM/helper/workflow implementation is performed.

Input hashes (actual checkout bytes; raw=LF unless stated):

| Exact input path | Raw SHA256 / LF SHA256 |
| --- | --- |
| `docs/gateflow/project-execution-control.md` | Raw `0339e79974e93f405870f37450e6d4270808b70895bfa0687dabcaf7dc343a4f`; LF `b9e1a002cc5cab3f7187a12a815765a286c9f9e80208561d8f85c005455ab404` |
| `docs/gateflow/pa57-ivr-direct-outbound-authorization-foundation-plan.md` at entry | `1f8800f1a32bb981f4e0c8e7f4e00d41e813fdefbc4baae748e757c2321dd394` |
| `docs/gateflow/pa57-ivr-direct-outbound-authorization-foundation-plan-fix-1.md` | `6c2176d3d855ad7ad0897b589ed784ea9231ed7c79cac084e8f04da1f1ee485b` |
| `docs/reviews/plan-review-20261229-180906.md` | `2e452e8033b4e02a233fd197f727de72c44d8cfbd0e9785b7b527dd064053c17` |
| `docs/reviews/plan-review-20261229-183220.md` | `9b3b77b1d49770c9ad3913e154e5d25d63b938a3168d7c59fdeb338eb65e58f3` |
| `docs/reviews/plan-review-20261229-205927.md` | `6b150effcd7a9ca7b8739ddd29a77011b76be7555d12ffb11f117c95dbe91881` |
| `docs/reviews/plan-review-20261229-205934.md` | `02ca02bac01d38262ddc7488ed08ac944316ff02a42d547563d143172b9fb916` |

The actual entry plan in this checkout is LF:84,228 raw/LF bytes,481 lines. Prior re-review checkouts reported84,709 CRLF raw bytes with the same84,228 LF bytes/hash. These are distinct raw representations, not different canonical plan contents; no historical metadata is rewritten.

Fixed plan output: **506 LF lines /92,743 raw and LF bytes**; raw and LF SHA256 **`1b9cdcbd5ccd08705c426aa19e1d98a4c335bc6264bd38a2bcba7bbde227f8bb`**. This artifact's final raw/LF SHA256 is reported in task completion, not embedded self-referentially.

## 7. Residuals and next entry

No additional unlisted current inventory consumer was found. A4 is corrected in the plan, not certified by execution. Maven/test compilation, full clean unit/native/helper suites, real PostgreSQL16 concurrency/rollback/role tests, full-chain web and packaged JAR/CI evidence are still **unexecuted obligations**, not pass claims. All unavailable production verifier/key/policy inputs, noncooperating SQL, telephony/B-leg/settlement/media, hosted final-head CI and production acceptance retain their existing owners and exclusions. An unexpected consumer or failed required gate blocks implementation completion; it does not authorize implicit allowlist growth or weakened history.

Next entry: **`independent plan re-review`**, separately dispatched by Controller. Stop after this plan-only correction and self-check. This task does not dispatch re-review, implement, approve/mark ready, stage/commit/push, create a PR, merge, request reviewers, comment externally or perform other external action.
