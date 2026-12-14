# PA50 plan fix2 — bounded author evidence

## Authority and disposition

- Task: `pa50-plan-fix2-gpt-20261208-01`; work unit:
  `PA50-customer-outbound-call-task-foundation`; gate: `plan fix 2`;
  date: 2026-12-08; sole GPT author; no delegation or implementation.
- Worktree: `C:\Users\Administrator\.codex\worktrees\post-pa49-next-work-unit\codex-call`;
  branch: `codex/pa50-customer-outbound-call-task-foundation`.
- Input HEAD/review candidate: `38039a984db411204581456bcf1c4b4ac0caa338`
  (`38039a98`); base: `ada65527ca89ba34cdd057c918bfa81212f22926`.
  The A/B re-reviewed plan was frozen at `494f0d83`; this fix starts from
  the later Controller intake, not a different source baseline.
- Read the revised plan, fix1 evidence, complete active PA50 Control authority
  through fix2 adjudication, and both latest review artifacts:
  `docs/reviews/plan-review-20261208-151307.md` and
  `docs/reviews/plan-review-20261208-151111.md`. Inspected the exact source
  assertion sites, fixture migration chains, POM and inventories read-only.
- `PA50-PR3-A-02-F1` (high, accepted): **addressed at plan level** in §§9,
  10.4 and 11. Independent acceptance and implementation/runtime verification
  remain pending. No closed finding or resolved open question is reopened.
- Only the cumulative plan and this new evidence artifact are authored.
  Fix1 evidence, Control and reviews remain historical inputs, not rewritten.

## Exact added paths and transforms

Each of these seven existing paths is added to both §9 and §10.4, once.
All old test method/class identities and unrelated assertion intent remain.

| Added existing path | Exact current-only transform and timing |
| --- | --- |
| `backend/src/test/java/com/onecall/archtests/architecture/CustomerCatalogOfferBoundaryTests.java` | Current `customer_iam.getAllowedDependencies` hasSize15→16 in S1 onward, adding only `ivr::customer-outbound-task`. |
| `backend/src/test/java/com/onecall/archtests/architecture/OperationsCatalogDraftBoundaryTests.java` | Current production Java368→393 in S1 onward; test Java263→274 in S1/S2, then274→276 in S3. Preserve the exact five-file operationsdraft owner list. |
| `backend/src/test/java/com/onecall/archtests/architecture/OperationsCatalogVersionBoundaryTests.java` | Current production Java368→393; test Java263→274 in S1/S2, then274→276 in S3. Existing catalog version boundaries unchanged. |
| `backend/src/test/java/com/onecall/archtests/architecture/OperationsAuditReadBoundaryTests.java` | Current module direct-dependency sum15→18 in S1 onward; current resources stay25 in S1/S2, then25→26 only in S3. Current edge diagnostic follows the exact three added edges, not an audit-policy change. |
| `backend/src/test/java/com/onecall/archtests/architecture/OperationsTrialPolicyReadBoundaryTests.java` | Current module direct-dependency sum15→18 in S1 onward; resources25→26 only in S3 (S1/S2 stay25). Trial-policy historical/source assertions remain unchanged. |
| `backend/src/test/java/com/onecall/archtests/container/CustomerOrdersReadIT.java` | In `postgres16FullChainAndCustomerRuntimeRoleAreUsed`, latest successful history `IntStream.rangeClosed(1, 22)`→`rangeClosed(1, 23)` in S3, i.e.001..022→001..023. Fixture remains latest through CustomerOrdersFixture→CustomerBusinessNumbersFixture.start(null). |
| `backend/src/test/java/com/onecall/archtests/container/OperationsCatalogDraftLifecycleIT.java` | In the unchanged historical method name `postgres16RunsExactlyV001ThroughV018`, latest successful history `IntStream.rangeClosed(1, 22)`→`rangeClosed(1, 23)` in S3. Fixture remains latest through OperationsCatalogDraftFixture→OperationsCatalogVersionLifecycleFixture→OperationsCatalogProductReadFixture→OperationsIvrSessionReadFixture.start(null). Method name does not make this latest fixture target-pinned. |

## Already-listed paths made exact

No additional path permission is introduced by these row clarifications.
§10.4 now defines C/J/E/R alongside the unchanged L/A/I/H historical rules.

| Existing path | Exact additional row detail |
| --- | --- |
| `backend/src/test/java/com/onecall/archtests/architecture/CustomerBusinessNumberBoundaryTests.java` | Current customer allowedDependencies hasSize15→16, only `ivr::customer-outbound-task` added; raw-current452/23 versus inverse-fed450/22 split retained. |
| `backend/src/test/java/com/onecall/archtests/architecture/CustomerOrderCreationBoundaryTests.java` | Customer allowedDependencies15→16, direct-dependency sum15→18, production Java368→393 and test Java263→274/276 by slice; preserve existing order boundaries. |
| `backend/src/test/java/com/onecall/archtests/architecture/CustomerSubjectDetailBoundaryTests.java` | Current customer allowedDependencies hasSize15→16, only the IVR task seam added; retain V016 and old inverse proofs. |
| `backend/src/test/java/com/onecall/archtests/architecture/ModuleBoundaryTests.java` | EXPECTED_ALLOWED customer set15→16; both production-customer hasSize15→16 and exact tuple lists in `verifiesNoCyclesOrBoundaryViolations` / `rejectsInternalPackageAccessFixture` append (`ivr`,`customer-outbound-task`). Exact IVR broad→named entries and discovered target multiset15→18 are independently enumerated below. |
| `backend/src/test/java/com/onecall/archtests/architecture/CustomerEvidenceBoundaryTests.java` | `namedOwnerInterfacesAndTenCustomerDependenciesAreExact` keeps its identity; exact15-name list gains only `ivr::customer-outbound-task`, yielding16 (it has no literal hasSize15 at that site). Existing current452/23 versus inverse-fed450/22 rules remain. |
| `backend/src/test/java/com/onecall/archtests/architecture/OperationsIvrSessionReadBoundaryTests.java` | Explicit current direct-dependency sum15→18; historical source/resource/provisioning inverses remain. |
| `backend/src/test/java/com/onecall/archtests/architecture/CustomerOrderReadBoundaryTests.java` | Explicit current Java368→393/test263→274 (S1/S2)→276 (S3), not its historical ACL449/85 oracle. |
| `backend/src/test/java/com/onecall/archtests/architecture/CustomerCatalogOfferReadAclBoundaryTests.java` | Explicit current Java368→393 and resources25→26 only in S3; retain historical V01922-column delta and prior migration/source inverses. |

The exact module deltas, not just the new total:

- Customer allowed names retain all15 old entries and add only
  `ivr::customer-outbound-task` (16).
- IVR replaces `subject_number` with
  `subject_number::outbound-task-binding-display`, and `activation_consent`
  with `activation_consent::outbound-task-activation-lock`; retains
  `entitlement_metering`, `evidence`, `operations_iam::operations-subject-read`.
  Its allowed-name count stays5; other module maps are unchanged.
- Discovered directed edges retain all15 original edges and add exactly
  `customer_iam→ivr`, `ivr→subject_number`, `ivr→activation_consent` (18).
- Flattened target multiplicities change from
  `{activation_consent:2, sharing:1, evidence:2, subject_number:1,
  catalog_order:1, entitlement_metering:1, operations_iam:7}` to
  `{activation_consent:3, sharing:1, evidence:2, subject_number:2,
  catalog_order:1, entitlement_metering:1, operations_iam:7, ivr:1}`.
  Correct totals with wrong targets or source→target pairs must fail.

## Inventory proof and negative probes

Observed by local stdlib parsing against input HEAD:

| Property | Result |
| --- | --- |
| Original §9 list / §10.4 matrix |58/58, preserved as a subset of the revised inventory. |
| Revised §9 list / §10.4 matrix |**65/65**, each65 unique;21 architecture paths +44 container/support paths. |
| Exact delta from input HEAD |Exactly the7 paths in the first table; no old path removed. |
| Set equality |Allowlist-minus-matrix=∅; matrix-minus-allowlist=∅. |
| Path existence |65/65 existing files; zero missing. |
| Duplicate/missing/extra entries |0/0/0, including comparison to original58 plus exact7. |
| Required per-path transform registry |Positive PASS across15 directly clarified consumer rows. |
| Plan-registry negative mutations |**68/68 rejected**:36 individual required row-transform token removals/stale replacements;15 missing row descriptions;7 allowlist-path removals;7 matrix-path removals;2 duplicate-path mutations;1 substituted extra/nonexistent path. |

The 68 probes validate the **plan registry**, not future Java tests. They
replace one exact required transform at a time with `STALE_OR_MISSING_TRANSFORM`,
or remove/duplicate/substitute a registered path, and require the validator
to raise AssertionError. They do not claim to have run transformed source.

Reproduce the independent set/path proof from repository root (read-only):

```bash
python3 - <<'PY'
from pathlib import Path
import re
import subprocess

path = 'docs/gateflow/pa50-customer-outbound-call-task-foundation-plan.md'
git = ['git', '--git-dir=/mnt/d/codex-call/.git/worktrees/codex-call17',
       '--work-tree=' + str(Path.cwd())]
baseline = subprocess.check_output(git + ['show', '38039a98:' + path]).decode()

def inventories(text):
    section = text.split('Existing tests allowed **only**', 1)[1]
    section = section.split('Migration/CI/build/documentation future maintenance', 1)[0]
    allowed = re.search(r'```text\n(.*?)\n```', section, re.S).group(1).splitlines()
    matrix = text.split('### 10.4 ', 1)[1].split('## 11.', 1)[0]
    rows = re.findall(r'^\| `(backend/src/test/[^`]+)` \|', matrix, re.M)
    return allowed, rows

allowed, rows = inventories(Path(path).read_text())
old_allowed, old_rows = inventories(baseline)
assert len(old_allowed) == len(set(old_allowed)) == len(old_rows) == 58
assert set(old_allowed) == set(old_rows)
assert len(allowed) == len(set(allowed)) == len(rows) == len(set(rows)) == 65
assert set(allowed) == set(rows)
expected_added = {
    'architecture/CustomerCatalogOfferBoundaryTests.java',
    'architecture/OperationsCatalogDraftBoundaryTests.java',
    'architecture/OperationsCatalogVersionBoundaryTests.java',
    'architecture/OperationsAuditReadBoundaryTests.java',
    'architecture/OperationsTrialPolicyReadBoundaryTests.java',
    'container/CustomerOrdersReadIT.java',
    'container/OperationsCatalogDraftLifecycleIT.java',
}
prefix = 'backend/src/test/java/com/onecall/archtests/'
assert set(old_allowed) <= set(allowed)
assert set(allowed) - set(old_allowed) == {prefix + item for item in expected_added}
assert all(Path(item).is_file() for item in allowed)
print('PASS: original58 + exact7 = allowlist65 = matrix65; all exist; duplicates/missing/extra0')
PY
```

The plan's new **future source-level negative current-consumer probe** is
allocated within the two existing planned boundary methods
`enrollsExactSourceCiPomAndXmlIdentityContract` and
`rejectsProvisioningHistoryAclAndTriggerEnrollmentDrift`; no extra @Test or
method allocation is introduced. It independently registers every exact
current assertion site, including both ModuleBoundaryTests customer blocks,
the evidence exact-name list, C/J/E/R and original L/A/I/H consumers.
Missing path/transform, stale stage-specific scalar, missing/extra seam/edge,
wrong edge multiplicity and attempts to rebase historical targets all fail.
Each site is mutated separately, not a blanket file-wide grep that rejects
legitimate historical15/22/25/106/450. Runtime execution of that probe is
required at implementation, not asserted here.

## Runner enrollment and preserved histories

- Parsed current POM as XML. Surefire configuration has only
  `classpathDependencyExcludes` (the two Flyway dependencies), no test
  includes/excludes, skip or selector restriction. All five newly allowlisted
  architecture classes end in `Tests.java`, so the unfiltered full `clean test`
  enrolls them, together with all already-listed boundary classes.
- Current `container-smoke` POM has exactly57 distinct explicit Failsafe
  includes; each resolves to exactly one existing source path. Both
  `**/CustomerOrdersReadIT.java` and `**/OperationsCatalogDraftLifecycleIT.java`
  are already included. Failsafe binds `integration-test` and `verify`.
- The only future include additions remain `**/CustomerOutboundCallTasksIT.java`,
  `**/CustomerOutboundCallTaskConcurrencyIT.java`,
  `**/CustomerOutboundCallTaskCancellationIT.java`,
  `**/OutboundTaskCancelIdentitySchemaIT.java`: first2 S1, last2 S3.
  Disjoint union57+4=**61 unique exact includes**, zero missing/extra/duplicate;
  no two extra includes for the newly allowlisted existing ITs. All four
  future paths resolve against §9's new-test list. No wildcard replacement.
- §11 retains unfiltered `./mvnw -B -ntp clean test` and
  `./mvnw -B -ntp -Pcontainer-smoke verify`; focused selectors are not full
  evidence. Full verify must run both listed existing ITs and all other59,
  with fresh exact source=CI=POM=XML identities and zero failures/errors/skips.
  Static enrollment is verified here; execution is not claimed.
- S1/S2 structural current values393 main Java/274 test Java/18 edges/customer16
  are now explicitly distinguished from migration/ACL/resource changes in S3.
  S1/S2 retain25 resources,22 migrations,450 ACL tuples and IVR106; S3 has
  393 main/276 test Java,26 resources,23 migrations,452 ACL tuples and IVR108.
- Historical106/450/22 oracles remain frozen. `current450Oracle()` stays
  historical; only latest callers use `current452Oracle()`. V018's106/410/18,
  target-pinned migrations/checksums and unrelated22-column catalog evidence
  remain at their original targets. No global replacement or historical
  rebaseline is authorized. Existing explicitly bounded provisioning-helper
  choices from fix1's H rule are unchanged.
- Three slices,25 new main Java files,64 new unit methods and48 new IT methods
  remain fixed. Baseline source re-count is151/1360 Surefire and57/856 Failsafe;
  final planned159/1424 and61/904 (220/2328 total,2329 annotation lines) remains.

## V023 and frozen-input rechecks

All hashes below are SHA256 over LF-normalized UTF-8; no frozen file was edited.

| Input | Observed recheck |
| --- | --- |
| §3 V023 SQL fence |Byte-equal to input HEAD; **4487 LF bytes**, signed Flyway CRC32 **-572904005**, SHA **f797f04e10e7d764f63f98227b9b2b69d540f56482921e94d6815c9db032ed28**. CRC uses UTF-8 lines without separators. No migration resource created. |
| V001–V022 |All22 blobs individually equal base merge and input HEAD. |
| Production/resource manifest |368 main Java +25 resources=393 entries; SHA **1039e5fce9029303a4ed70efeebb2827b67f7e98e4bfb0f58bd62f0c010d99bc**;263 test Java. |
| Frozen OpenAPI |HEAD-equal; SHA **3bf14789e725f4be18014d805c69d0cb808f47bda4c6b1db8c80068d63e04c0f**. |
| docs14 / docs15 |HEAD-equal; SHA `4c1a823d5a989d274fbd4eff0bbf3250bbb3ca80ccf85d25d6226d01a86f895f` / `5aa65da74dce3f0cbf0800d60ec19e6ad401a0fc77405e9dcb8d58e8d31ce07b`. |
| Fix1 evidence |HEAD-equal; SHA `e358c3fd104f7b55f6fc0a191da51c49a068fc3137cd0e92ce0250ed020ff5b1`. |
| Control |HEAD-equal; SHA `b97a48eb33274864821aedb83abbf1ca878c0de659c37b38b7e544d34726fe26`. |
| Latest A / B reviews |HEAD-equal; SHA `440915515716ad580151fa76d51c3fb3cee4a3ad338f83a6f74e4ef871c41659` / `36a2e23d98e88e99ca697194f3201e53c42e559f2a9d6ceb7bf4cfd852665cf5`. |
| Provisioning SQL / POM |HEAD-equal; SHA `5e7eab16f9d86773204323d086d8fe5062456d23ad5e2e42ed99ea9e9ff9eadc` / `df8ebdfa60b8b8d6636401cca54037193203835d7a30090f5f1bf4182457c1cd`. |
| CI workflow / helper / helper tests |All HEAD-equal; SHA `ae939fdc927c4e376316806ab2f64355bf35edbaeb45e620308275a233317933` / `9a86c035de49e7b4fef6d003207d69fc2ce3ba44438770925a67fa3e79f5def8` / `2298c0312b7a6025675558f5ee20b0ec1bc96ba4975102c6a3b112571c6a4dcd`. |

Revised plan: **137446 LF bytes**, SHA256
**4ecfda88aa86a5139785382cd3db155844afaa8e2288365f5763d078e0bce2ae**.

Local author checks are stdlib registry/mutation parsing, source/POM static
inspection, hashing and read-only Git comparisons. `git diff --check` and
the new evidence whitespace check pass. Git scope is exactly the modified
plan plus this new evidence file; pre-existing untracked `.codex` is unrelated.
Ordinary `.git` has a Windows path, so inspection uses explicit read-only
`--git-dir=/mnt/d/codex-call/.git/worktrees/codex-call17 --work-tree="$PWD"`.
No pointer or configuration repair. No Maven, Java, Docker, PostgreSQL, npm,
packaged JAR, firewall or CI execution is represented as completed.

## Residual risks and stop point

- Fresh A/B plan re-review and Controller adjudication remain pending. This
  is a bounded author fix, not acceptance, reviewer solicitation or permission
  to implement. The author does not initiate the next gate.
- Future full-suite execution must prove all current transformations and
  preserved historical targets under the real three-slice implementation;
  static enrollment and plan mutation checks are not runtime evidence.
- External least-privilege exact-three-role LOGIN, D06 provider/key custody,
  trusted masked access line and SRE pool/timeouts remain assigned deployment
  prerequisites. Missing or nonconforming dependencies fail closed; no wider
  Operations credential or production ACL/role expansion is introduced.
- PostgreSQL16 migration/ACL, concurrency, atomic rollback/replay, role and
  connection restoration, deadlines and cooperating future call/claim writers
  still require implementation-gate proof. Inherited V005 guard and legacy
  null-cancel/opaque-ID compatibility risks stay bounded; no backfill or
  additional migration authority is inferred.
- OPEN-risk create/replay remains allowed when otherwise eligible; existing
  claim-risk policy is unchanged. Current OpenAPI/docs15 precedence over
  contradictory older docs14 replay wording remains exactly as closed in fix1.

No source/tests/migrations/OpenAPI/docs14/15/Control/build/CI/review artifact
edits; no stage, commit, push, PR, merge, approval, reviewer request or external
comment. Stop before fresh A/B plan re-review.

STOP before plan re-review
