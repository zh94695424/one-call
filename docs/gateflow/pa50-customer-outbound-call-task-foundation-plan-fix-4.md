# PA50 plan fix4 — omitted exact customer-dependency consumer

## Authority, inputs and disposition

- Task: `pa50-plan-fix4-gpt61sol-20261208-01-retry1`; date: 2026-12-08.
- Work unit: `PA50-customer-outbound-call-task-foundation`; gate: bounded
  `plan fix 4`. Sole author; supplied runtime Codex runner, provider `gpt`,
  configured model `gpt-6.1-sol`, reasoning `high`. These are dispatch
  identifiers, not a separately probed provider/model claim.
- Branch: `codex/pa50-customer-outbound-call-task-foundation`; observed input
  HEAD: `5e8cd1594976362b1f8a8faaa9b93560b1dba440`.
- Input plan: 147,787 bytes, SHA256
  `c71e13d40dee4e6892ec16a07090253c8b43ee0dcc06ced2cd6efa8849c34968`.
- Input Control: 3,465,007 bytes, SHA256
  `149be68f6793183e93d1b4bd07cffd735c546fff0c5f3d293097807cbb1b1a12`.
  Both supplied hashes and sizes matched before editing.
- Read complete `gateflow` and `sub-agents` skills under
  `/mnt/c/Users/Administrator/.codex/skills/`, complete current plan,
  complete active PA50 Control authority through the accepted B2 decision,
  complete fix1/fix2/fix3, all eight prior PA50 reviews and the complete
  cumulative blocked S1 artifact before editing. No nested applicable
  AGENTS instructions were found; the ancestor AGENTS file is empty.
- The eight review inputs are `docs/reviews/plan-review-20261208-142049.md`,
  `143750.md`, `151307.md`, `151111.md`, `153529.md`, `154026.md`,
  `165059.md` and `171345.md` (all in that directory). Historical pass/risk
  verdicts and genuinely historical 65-path reports remain untouched.
- **Status: COMPLETE at author plan-fix level. `PA50-S1-B2` 已修复 in the
  plan; fresh independent A/B re-review and Controller acceptance remain
  pending.** No source/test implementation, runtime pass, deployment
  readiness, review acceptance or permission to resume S1 is claimed.
- Only the plan and this new evidence artifact are written. No child agent,
  fresh review, provider invocation or switch was initiated. The task label's
  `retry1` is retained as supplied; no additional retry was initiated here.
  The user's sole-author and stop-before-re-review instructions override
  automatic gate progression. Control is not modified.

## Accepted B2 and exact old/new delta

Old §9 registry = old §10.4 matrix = **65 unique existing paths**, comprising
the original58 plus seven fix2 paths. Their agreement did not establish
completeness: the mandatory sharing boundary class was absent from both.

New §9 registry = new §10.4 matrix = **66 unique existing paths**:

```text
old registry ∪ {backend/src/test/java/com/onecall/archtests/architecture/SharingQueryBoundaryTests.java}
```

The old65 ordered members and all65 old matrix descriptions remain unchanged;
zero old path removed, renamed or broadened. Architecture paths21→22;
container/support paths remain44. Both views contain the added path once,
with zero duplicates, missing or extra entries. Original58 provenance was
independently extracted from the fix2 input checkpoint `38039a98`; its exact
seven-path difference to the current input matches fix2:

| Prior fix2 addition (under `backend/src/test/java/com/onecall/archtests/`) | Preserved transform |
| --- | --- |
| `architecture/CustomerCatalogOfferBoundaryTests.java` | S1 customer dependency15→16. |
| `architecture/OperationsCatalogDraftBoundaryTests.java` | Java368/263→393/274, test276 in S3. |
| `architecture/OperationsCatalogVersionBoundaryTests.java` | Same stage-aware Java counts. |
| `architecture/OperationsAuditReadBoundaryTests.java` | S1 edges15→18; S3 resources25→26. |
| `architecture/OperationsTrialPolicyReadBoundaryTests.java` | Same edge/resource timing. |
| `container/CustomerOrdersReadIT.java` | S3 latest history001..022→001..023. |
| `container/OperationsCatalogDraftLifecycleIT.java` | Same latest-history append, old method identity retained. |

Every normative current registry count is now66 in §§9/10.1/10.4, including
literal registry capture, set equality, existence and negative probes.
References to 65-character invalid task IDs are unrelated transport tests and
remain65. Prior review/fix artifacts genuinely reporting65 remain historical.
The plan explicitly rejects a stale current65 expectation rather than
rewriting or rejecting historical evidence.

## Direct source proof and narrow S1 transform

Exact source:
`backend/src/test/java/com/onecall/archtests/architecture/SharingQueryBoundaryTests.java`.
Its independent LF SHA256 is
`9192112831e74ee07747d4796e0896a4def4ed037368aed04393efd5d6eaf9c6`.
The file remains unchanged in this plan-only fix.

- Existing method `sharingQueryApiAndProjectionAreExact` is declared at
  line41. Lines113–116 select current `customer_iam` allowed dependencies,
  map each to `targetModule + "::" + targetNamedInterface`, and call
  `containsExactlyInAnyOrder` with exactly15 distinct literal names.
- A source-set extraction proves these15 names equal the15 names in
  `backend/src/main/java/com/onecall/core/customer_iam/package-info.java:1`.
  The required S1 annotation change adds exactly the IVR task seam. An
  unchanged sharing assertion would therefore reject the required graph.
  This is static incompatibility proof, not an executed failing test.
- The single permitted future edit, at the line116 expectation tail, is:

```text
old: "catalog_order::customer-order-query");
new: "catalog_order::customer-order-query", "ivr::customer-outbound-task");
```

- Apply once inside that existing method in S1; retain in S2/S3. Exact15
  becomes exact16 while all15 old names and order-independent exactness
  remain. The plan enumerates the full fifteen-name baseline independently.
- Whole-file LF comparison must prove this is the only difference from the
  pinned source. All unrelated sharing dependency/API/projection assertions
  remain byte-identical, including the separate sharing-module dependency
  assertion at lines463–465: exactly `evidence::share-projection` and
  `evidence::media-read`. No added helper, inverse, test, class, import,
  method rename, count-only weakening or product behavior is authorized.
- An in-memory single-replacement model verifies exact16 and inverse
  recovery of the complete pinned baseline source. No Java file was written.
- `backend/pom.xml:108` configures ordinary Surefire without test include,
  exclude, selector or skip filters; only Flyway classpath exclusions exist.
  The existing `*Tests` class is therefore part of the mandatory unfiltered
  `clean test`. Focused selectors cannot waive its assertion. No POM edit or
  extra runner include is needed or authorized by fix4.

## Exhaustive current-test consumer scan

Re-scanned **all264 regular files under `backend/src/test`**, including all263
Java sources and the one non-Java test file. No reliance on B2 uniqueness or
on the previous Controller's terminal-name-only scan. The static search used
the union of API calls, annotation/property introspection, expected maps,
module discovery and terminal customer seam:

```bash
rg -n 'getAllowedDependencies|allowedDependencies|EXPECTED_ALLOWED' backend/src/test
rg -n 'ApplicationModule\.class|getDeclaredMethod|ApplicationModules|ApplicationModuleInformation' backend/src/test
rg -n 'customer-order-query|customer_iam/package-info' backend/src/test
```

The first search matches15 files: six archfixture package annotations and
nine architecture files. Reviewing all matches and module-discovery sites
finds **seven current customer-dependent consumer files**, eight direct API
assertion sites plus ModuleBoundaryTests' exact annotation-map site:

| Current customer consumer | Exact source sites | Reconciliation |
| --- | --- | --- |
| `CustomerBusinessNumberBoundaryTests.java` | line46, `customerImportsOnlyPublicQuerySeamsAndNoForeignInternalImplementation`, hasSize15. | Already listed; C15→16 unchanged. |
| `CustomerCatalogOfferBoundaryTests.java` | line52, `customerImportsOnlyThePublicCatalogSeamAndNoForeignInternalImplementation`, hasSize15. | Already listed by fix2; C unchanged. |
| `CustomerEvidenceBoundaryTests.java` | line49, `namedOwnerInterfacesAndTenCustomerDependenciesAreExact`, exact15-name list. | Already listed; append-only C unchanged. |
| `CustomerOrderCreationBoundaryTests.java` | line31, `newNamedInterfacesAndExactDependencyDeltasAreBounded`, hasSize15. | Already listed; C unchanged. |
| `CustomerSubjectDetailBoundaryTests.java` | line57, `subjectEvidenceAndOrderExposeOnlyMinimalNamedQueryInterfaces`, hasSize15. | Already listed; C unchanged. |
| `ModuleBoundaryTests.java` | line42 EXPECTED_ALLOWED customer map, checked at lines78–95; customer API blocks lines129–148 and230–249 in `verifiesNoCyclesOrBoundaryViolations` and `rejectsInternalPackageAccessFixture`. | Already listed; map and both size/exact-tuple C transforms unchanged. |
| `SharingQueryBoundaryTests.java` | lines113–116, `sharingQueryApiAndProjectionAreExact`. | Sole missing path; added once to both registries with only the pinned append. |

All paths in this table are under
`backend/src/test/java/com/onecall/archtests/architecture/`.
Other hits were individually classified, not treated as omissions:

- Six `archfixtures/{cycle,forbidden,internal}/.../package-info.java` files
  declare isolated fixtures, not the production customer graph.
- `OperationsSubjectReadBoundaryTests.java:119` uses `anySatisfy` over OWNERS
  declared at line21: subject_number, activation_consent,
  entitlement_metering, evidence and catalog_order. Customer is absent;
  its predicate only requires the existing operations-subject-read seam.
  No current customer exact set/count or edit is required.
- `OperationsTrialPolicyWriteBoundaryTests.java:68` contains the pinned
  entitlement_metering package-info historical inverse; it is not another
  customer annotation consumer and is already listed for its existing work.
- The terminal `customer-order-query` search matches exactly four files:
  ModuleBoundaryTests, CustomerEvidenceBoundaryTests, SharingQueryBoundaryTests
  and CustomerOrderReadBoundaryTests. The latter's lines67–68 only require
  existing named-interface substrings, not an exact customer-dependency set;
  it is already registered for its approved inventory/inverse work.
- Annotation introspection finds only ModuleBoundaryTests. The13 files
  referencing module discovery were cross-checked: the other sites verify
  general boundaries, non-customer interfaces or the already registered
  discovered-edge sums; none introduces an unlisted exact customer consumer.
- SharingQueryBoundaryTests' second API site at line463 concerns the sharing
  module, not customer; it stays unchanged. Other modules' exact assertions
  in CustomerEvidenceBoundaryTests and ModuleBoundaryTests remain bounded by
  their previously accepted transforms.

**Result: zero additional unlisted exact customer-dependency consumer after
adding B2.** No different contract, user-visible choice or additional path
reconciliation is required by this scan. This is bounded current-source
evidence, not a guarantee about future undiscovered or subsequently added code.

## Registry probes and static results

The revised future `CustomerOutboundCallTaskBoundaryTests` probes remain
inside the already allocated `enrollsExactSourceCiPomAndXmlIdentityContract`
(S1) and `rejectsProvisioningHistoryAclAndTriggerEnrollmentDrift` (S3).
Require independent literal66 registry/per-path transforms, exact set equality,
existence and no missing/duplicate/extra entries. Reject equal-but-incomplete
registries, unauthorized real-path substitution, stale transforms and stale
current65 expectations. Each of all66 paths is checked, not just the eight
post-original additions. Sharing probes additionally require the exact
single-append file delta and reject unrelated assertion/method/class changes.
These are future implementation requirements, not implemented Java probes.

Local checks used Python stdlib extraction, in-memory mutations, hashes,
XML parsing and explicit read-only Git. No Maven, Docker or implementation
test ran. The following are **static author evidence only**:

| Check | Observed result |
| --- | --- |
| Registry extraction | Old65→new66, exact set equality, all66 paths exist, 22 architecture +44 container/support; exact one-path delta; old ordered paths and all65 row descriptions unchanged. |
| Provenance extraction | Original58 from `38039a98` + exact seven fix2 additions + exact one fix4 addition =66. |
| Registry negative mutations | **399/399 rejected**:66 removals +66 duplications in each of the two views (264);66 missing per-row transforms;66 synchronized path/row removals; one synchronized extra real path, one count-preserving real-path substitution and one synchronized duplicate (3). |
| Stale authoritative counts | **8/8 rejected** by independently required normative66 anchors in §§9/10.1/10.4. Historical reports/transport65 are deliberately not rewritten. |
| Sharing single-edit model | Exact15 source=production set; one append produces16; exact whole-file inverse recovery; **12/12 noncanonical source models rejected** against that unique permitted result. Models cover stale15, old-name removal/substitution/duplication, wrong/duplicate/extra seam, class/method rename, unrelated dependency/API edits and weakened exactness. |
| Unchanged plan decisions | Entire §§2–8 byte-identical to input, including taskId/route decisions, V023, credential/seams/SQL/state machines/Outbox, three slices and S2/S3 boundaries. |
| File/allocation invariants | §9's25 new production,6 existing production,13 new test/support and8 migration/build/CI/doc paths unchanged. Only existing-test registry gains one member. |
| Methods and inventory | Ordered64 unit +48 IT identities unchanged; unit stage40/9/15, IT12/9/27. §10.2 and §10.3 byte-identical. §10.1 differs only by probe-description detail. No new method/class or fourth slice. |
| V023 fence | Byte-equal to input:4,487 LF bytes, signed Flyway CRC32 **-572904005**, LF SHA256 **f797f04e10e7d764f63f98227b9b2b69d540f56482921e94d6815c9db032ed28**. CRC over concatenated UTF-8 lines without separators. Resource still absent. |
| Frozen inputs | All22 V001–V022, OpenAPI and docs12/13/14/15/17:28/28 LF-equal to HEAD. No frozen-file write. |
| Production/resource manifest | Unchanged393 entries (368 main Java +25 resources), LF SHA256 **1039e5fce9029303a4ed70efeebb2827b67f7e98e4bfb0f58bd62f0c010d99bc**; test Java263. |
| POM XML | Default unrestricted Surefire; baseline57 distinct explicit Failsafe includes unchanged, future four additions alone yield61. No runner exclusion/workaround. |
| Historical inputs | Control, fix1/fix2/fix3, blocked S1 and all eight reviews (13 files) LF-equal to HEAD; raw hashes retain their recorded values. |
| Whitespace/scope | `git diff --check` passes; untracked evidence checked separately with `git diff --no-index --check /dev/null <artifact>`. Only two authorized deliverables; index empty, HEAD unchanged. |

Revised plan: **153,050 LF bytes**, SHA256
`35a020ce37085c6d3b06ac605798b626bc15d0e22884a21e7c78070302cfa1ae`.
This identifies the author candidate, not an accepted plan or implementation.

Preserved raw SHA256 input anchors:

| Protected input | Unchanged raw SHA256 |
| --- | --- |
| Control | `149be68f6793183e93d1b4bd07cffd735c546fff0c5f3d293097807cbb1b1a12` |
| Fix1 | `e358c3fd104f7b55f6fc0a191da51c49a068fc3137cd0e92ce0250ed020ff5b1` |
| Fix2 | `7668f37b3396ece430193202ed3d3b5183df3c27a73c08e346bde90880b1ddf1` |
| Fix3 | `c4eafd0d88872e06c00ae803a58cbc55ee8ef21e14f40bf3c70645e04f889559` |
| Blocked S1 | `a0d472bb0bc61375ede7f8da5e7906250508af4b9d5d3ed255d4ccca28675fad` |

Git inspection uses the supplied explicit metadata path, without pointer or
configuration repair:

```bash
git --git-dir=/mnt/d/codex-call/.git/worktrees/codex-call17 --work-tree="$PWD" diff --check
git --git-dir=/mnt/d/codex-call/.git/worktrees/codex-call17 --work-tree="$PWD" diff --cached --name-only
git --git-dir=/mnt/d/codex-call/.git/worktrees/codex-call17 --work-tree="$PWD" status --short
git --git-dir=/mnt/d/codex-call/.git/worktrees/codex-call17 --work-tree="$PWD" diff --no-index --check /dev/null docs/gateflow/pa50-customer-outbound-call-task-foundation-plan-fix-4.md
```

Known LF/CRLF Git notices do not authorize rewrites; comparisons distinguish
raw hashes from LF-normalized Git blob equality. The initial sole untracked
`.codex` is authorized private metadata: not opened, copied, modified,
deleted, staged or included in any content manifest/check.
An initial ordinary `git diff --no-index` also attempted to resolve the
Windows worktree pointer and failed before checking the artifact; the
explicit-metadata invocation above is the successful whitespace check.

## Cumulative findings, risks and stop boundary

- A-01 remains closed: no OPEN-risk create ban or risk SQL; otherwise eligible
  OPEN-risk create/replay succeeds, existing claim-risk policy unchanged.
- A-02/F1's prior58+7 transforms remain intact; B2 is an additional accepted
  completeness correction, now original58+7+1. Earlier reviews' completeness
  conclusions are historical, not evidence to ignore the new direct consumer.
- A-03 remains closed: external LOGIN SET reachability exactly ivr_role,
  subject_number_role and activation_consent_role; no Operations/default/owner
  fallback, role expansion or production credential provisioned here.
- A-04 and all four questions remain closed: same-key replay versus fresh-key
  equivalent409; old-task replacement aggregate; no stored-envelope open;
  exact metadata policy; query/TRACE dispatch and B1 raw unreserved taskId
  boundary. No public contract, route, schema or behavior changes in fix4.

| Residual / uncovered area | Classification / owner / destination |
| --- | --- |
| B2 plan omission | Fixed in current bounded plan fix; Controller owns fresh peer-isolated A/B re-review and acceptance. Author stops before review. |
| Actual narrow sharing assertion edit and full unfiltered suite | Covered by approved S1 implementation/validation, next S1 author; not implemented or executed here. |
| CI/POM/XML literal lockstep and full identities | Existing implementation/full-validation owner and obligations; no new waiver or evidence substitution. |
| Real route/container handling, SQL/ACL/upgrade/concurrency/rollback/recovery | Existing approved S1/S2/S3 verification, IVR/Database; static checks are not runtime proof. |
| External exact-three-role LOGIN, D06 provider/keys/audit and trusted masked access line | Database/Security/Telephony deployment prerequisites; missing/unsafe inputs fail closed, no production readiness claim. |
| Pool/timeouts, catalog-check cost, capacity and ambiguous commit | SRE/Platform operational validation before deployment; unchanged bounded policy. |
| Legacy null-cancel/out-of-transport IDs | Database/Security census and communication; immutable/unaddressable subset, no backfill/rewrite/alias/UUID parsing or fabricated replay. |
| Inherited V005 permissiveness / future noncooperating claim-call writers | Existing Database/IVR/Telephony integration release condition; do not widen V023 or claim compatible replay/exclusion without separately reviewed cooperation. |
| Country/trunk/deliverability and Q24 call-blocking policy | Explicit deferred non-goals, Telephony/policy owner; no new policy work authorized. |
| New concrete contract/representability/unlisted-path need | Stop and return exact evidence to Controller/user; none found by this bounded current consumer scan. |

**Completion: complete; blocked reason: none for this plan-fix task.** S1
remains unimplemented and the next gate is fresh A/B plan re-review, not
implementation or acceptance. No Maven/Docker/PostgreSQL, npm/JAR/firewall,
hosted CI or implementation tests ran; historical baseline results in the
blocked artifact were read as history, not rerun or adopted as fix4 passes.

Exactly these repository paths change:

```text
docs/gateflow/pa50-customer-outbound-call-task-foundation-plan.md
docs/gateflow/pa50-customer-outbound-call-task-foundation-plan-fix-4.md
```

**STOP before fresh A/B plan re-review.** No stage, commit, branch creation,
push, PR, merge, approval, ready action, reviewer request, external comment,
issue mutation, remote CI or other external action. No prior artifact,
Control, production source, test, migration, OpenAPI, POM, CI or README edit.
