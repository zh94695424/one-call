# PA52 renewed Option A plan v2 — fix 4 evidence

Task: `pa52-plan-v2-fix4-gpt-20261221-210706` · Date: 2026-12-21 · Gate: `plan fix 4`.

## 1. Authority, exact baseline and limits

**Plan amendment only — not implementation, S1 validation, acceptance or review.**
Authority is Control's active PA52 checkpoint, especially accepted PA52-S1-B3 at
`docs/gateflow/project-execution-control.md:641`. The renewed Option A goal and
all prior accepted plan corrections remain binding. This artifact records exact
planned edits and documentation/byte checks; it does not certify any product test.

- Branch: `codex/pa52-ivr-activation-confirm-foundation`.
- Starting/current HEAD: `0590a0e5323c44a8c81ebaf432f0d67b6a5d23f9`; no branch/index/Git-history change.
- Frozen pre-fix-4 plan LF SHA256:
  `d7fa67879fc2b5a0c1a6cf16140d777893bb8b888140e66045eca0333f4b7a16`.
- Amended plan LF SHA256: `340f2b452c4942d65ac360ee758df582c2f364b839c781b5b8b22f41de9d56aa`.
- Authorized writes: `docs/gateflow/pa52-ivr-activation-confirm-foundation-plan-v2.md`
  and this new `docs/gateflow/pa52-ivr-activation-confirm-foundation-plan-v2-fix-4.md` only.
- Existing untracked zero-byte `.codex` is unrelated, untouched and not staged.

Read the complete active PA52 checkpoint, accepted plan v2, fix-1/2/3 evidence,
all eight PA52 plan-review artifacts (193226,194034,195946,200115,202455,202530,
205319,205535 on20261221), blocked S1 report, and the B1/B2/B3 disposable evidence.
Direct source inspection includes the complete seven affected files, their
historical adapter calls, POM, workflow, CI helpers/helper tests and README
inventory targets. No review/control/history artifact is a write target.

Historical evidence remains: fix-1 SHA256
`65981068938f02d5778b37dc74f91093a3373e5a90e9c58549dbb5b908110f86`,
fix-2 `b7de8a6429dea1c3947f6713cd9650682590a4d768ba7ad855099e00741b0e21`,
fix-3 `dac33bf742b71e62be7d0b6781fffb2ac7d6a47c87097c9cfdea17f5327c700d`.
The existing blocked S1 report stays
`c0d811835747c6c89f6a5c1cf7770037bbd56f06d37c6d872b4a1a4fa8709c05`.
These are LF hashes, not raw CRLF checkout claims.

## 2. B3 evidence and the corrected assumption

The prior plan's §9.2 assumed that inverse-aware historical calls made the
outbound/catalog consumers read-only. Those calls really do preserve historical
bytes, but are independent of raw Files.walk counts, POM counts and current
CI/helper/workflow substring assertions. A byte adapter cannot change a live
filesystem count or make a new live CI constant equal the old one. All seven
Controller-directed paths genuinely require changed bytes; none can be omitted
or proved immutable under the accepted final inventory.

Preserved latest failed-entry evidence:
`/tmp/pa52-s1-retry2-preflight-9iWdMwzh/blocker.md`, its `blocker/reproduce.py`,
`LiveInventoryProbe.java`, `commands.json`, compile and reproduction logs.
The prior worker copied the two operations count-method bodies verbatim, compiled
exit0 with one optional API-status annotation warning, and observed baseline
419/291 exit0, final440/306 exit1 (expected419,actual440), and test-only419/306
exit1 (expected291,actual306). Reproduction driver exit0 means those expected
failures were observed, **not** S1 passed. This task read that evidence and did
not rerun the compiler, Java probes, native suite or fabricated XML. Controller's
source audit additionally confirms the trial/helper/outbound/workflow consumers;
no runtime execution is claimed for them here. B1 Decision and B2 customer-filter
blocked attempts, prior reports and review conclusions remain historical evidence.

## 3. Per-file failure, minimal amendment, negatives and residual

Every line reference below uses LF committed source at the starting HEAD; newline
normalization does not change source line numbering. The changed-existing source
remains untouched in this gate. The seven classes keep53 existing identities: five methods in
CustomerOrderReadBoundaryTests and eight each in the other six classes. No new
methods/helpers/classes/skips/conditions.

| Item / exact path and source lines | Current failure / existing method | Minimal planned change | Negative / residual |
| --- | --- | --- | --- |
| 24. `backend/src/test/java/com/onecall/archtests/architecture/OperationsCatalogVersionBoundaryTests.java`:12 | `scansExactProductionFiles`: Direct Files.walk expects419/291; final440/306 fails independently of the PA51 adapter. | `isEqualTo(419)` → `isEqualTo(440)`; `isEqualTo(291)` → `isEqualTo(306)`; no other byte. | Revert either count; add/remove either Java path; omit/alter its inverse. Require exact live failure and unchanged historical hash checks. R3: specified only; native execution unproven. |
| 25. `backend/src/test/java/com/onecall/archtests/architecture/OperationsCatalogDraftBoundaryTests.java`:20 | `scansExactPlannedProductionAndTestFiles`: Direct Files.walk expects419/291; final440/306 fails independently of the PA51 adapter; the five-file owner directory itself is unchanged. | `isEqualTo(419)` → `isEqualTo(440)`; `isEqualTo(291)` → `isEqualTo(306)`; no other byte. | Revert either count; add/remove owner member; alter any inverse/hash. Owner-set equality and historical witnesses must still fail. R3: specified only; native execution unproven. |
| 26. `backend/src/test/java/com/onecall/archtests/architecture/CustomerOrderCreationBoundaryTests.java`:101,109,110 | `productionAndTestAllowlistIsExact; sourceCiPomAndXmlInventoryIsExact`: Direct Files.walk expects419/291; direct live POM count65 and live CI1478/944,2423,168/65/XML strings contradict final440/306,69,1532/984,2517,177/69. | `isEqualTo(419)` → `isEqualTo(440)`; `isEqualTo(291)` → `isEqualTo(306)`; `isEqualTo(65)` → `isEqualTo(69)`; `current_method_totals == [1478, 944]` → `current_method_totals == [1532, 984]`; `current_line_scan_total == 2423` → `current_line_scan_total == 2517`; `unit_expected, 1478)` → `unit_expected, 1532)`; `container_expected, 944)` → `container_expected, 984)`; `len(unit_expected) == 168` → `len(unit_expected) == 177`; `len(container_expected) == 65` → `len(container_expected) == 69`; `len(includes) == 65` → `len(includes) == 69`; no other byte. | Revert either source count, POM69 or each live CI token independently; omit/exchange/duplicate an include; mutate retained PA41 literal/pin. Each corresponding old assertion must fail. R3: specified only; native execution unproven. |
| 27. `backend/src/test/java/com/onecall/archtests/architecture/CustomerOrderReadBoundaryTests.java`:73,74,75,76,77,82,85 | `finalSourceCiPomXmlAndJarInventoriesAreExact`: Direct Files.walk expects419/291; live workflow methods/lines/classes/includes/XML require the obsolete PA51 current values. | `isEqualTo(419)` → `isEqualTo(440)`; `isEqualTo(291)` → `isEqualTo(306)`; `current_method_totals == [1478, 944]` → `current_method_totals == [1532, 984]`; `current_line_scan_total == 2423` → `current_line_scan_total == 2517`; `unit_expected, 1478)` → `unit_expected, 1532)`; `container_expected, 944)` → `container_expected, 984)`; `len(unit_expected) == 168` → `len(unit_expected) == 177`; `len(container_expected) == 65` → `len(container_expected) == 69`; `len(includes) == 65` → `len(includes) == 69`; no other byte. | Revert either source count or any live CI/XML token independently; mutate V001–V019 manifest/pin. Live and historical failures remain independent. R3: specified only; native execution unproven. |
| 28. `backend/src/test/java/com/onecall/archtests/architecture/OperationsTrialPolicyWriteBoundaryTests.java`:100 | `sourceTestPomAndCiCountsEnrollEveryNewClassExactly`: Direct Files.walk expects419/291 and live ci_validation.py constants168/1478; final values fail both. | `isEqualTo(419)` → `isEqualTo(440)`; `isEqualTo(291)` → `isEqualTo(306)`; `UNIT_CLASSES = 168` → `UNIT_CLASSES = 177`; `UNIT_METHODS = 1478` → `UNIT_METHODS = 1532`; no other byte. | Revert either count or either helper unit constant independently; mutate OpenAPI/docs inverse or pin. No historical adapter branch changes. R3: specified only; native execution unproven. |
| 29. `backend/src/test/java/com/onecall/archtests/architecture/CustomerOutboundCallTaskBoundaryTests.java`:568,569 | `enrollsExactSourceCiPomAndXmlIdentityContract`: Direct POM include count65 and helper unit168/1478/integration65/944 strings fail at final69 and177/1532/69/984. | `isEqualTo(65)` → `isEqualTo(69)`; `UNIT_CLASSES = 168` → `UNIT_CLASSES = 177`; `UNIT_METHODS = 1478` → `UNIT_METHODS = 1532`; `integration_classes\": 65` → `integration_classes\": 69`; `integration_methods\": 944` → `integration_methods\": 984`; no other byte. | Revert POM count or any of four helper constants independently; mutate registry66 or any historical source/hunk/pin. Both live and historical negatives remain mandatory. R3: specified only; native execution unproven. |
| 30. `backend/src/test/java/com/onecall/archtests/architecture/EvidenceRoleIvrAssociationAclBoundaryTests.java`:179 | `ciPomAndOrdinaryMethodInventoryMatchExactly`: Direct live workflow contains obsolete current1478/944,2423,168/65,65 includes and XML counts; retained PA36/PA35 witnesses cannot make those current assertions correct. | `current_method_totals == [1478, 944]` → `current_method_totals == [1532, 984]`; `current_line_scan_total == 2423` → `current_line_scan_total == 2517`; `unit_expected, 1478)` → `unit_expected, 1532)`; `container_expected, 944)` → `container_expected, 984)`; `len(unit_expected) == 168` → `len(unit_expected) == 177`; `len(container_expected) == 65` → `len(container_expected) == 69`; `len(includes) == 65` → `len(includes) == 69`; no other byte. | Revert any live workflow/XML token independently; mutate PA36/PA35/PA38/PA41 historical literals, class identities or hashes. Historical tokens remain checked verbatim. R3: specified only; native execution unproven. |

All seven rows share residual R3, Backend/CI/Controller → resumed S1 execution,
independent review and final native verification. Planned assertion alignment is
bounded; their actual positive runs/tamper failures remain unproven. Historical
hash/migration/ACL/owner predicates remain mandatory, not residualized away.

## 4. Committed LF/current and prospective witnesses

Computed from `git show 0590a0e5323c44a8c81ebaf432f0d67b6a5d23f9:<exact-path>` blob bytes,
then CRLF→LF replacement only. All32 §9.3 starting blobs already have zero CR and
are byte-identical at original inspection HEAD
`64fa3ede1764bc98c9d71554da673c1153bea1e6`. No checkout source bytes were hashed
as a substitute, normalized in place, or written. Current below means the
starting predecessor file; prospective means the in-memory exact minimal edit.

| Exact existing path | Current / PA52 predecessor LF SHA256 | Prospective PA52 LF SHA256 |
| --- | --- | --- |
| `backend/src/test/java/com/onecall/archtests/architecture/OperationsCatalogVersionBoundaryTests.java` | `f9de06a4eea2ad55476b32911b57d6f686234a6e23049e3397ab706b0e7d64a4` | `9fd06bee3f3674bae39755204558d1acce53cc8bc00a6ae40a8763834bf3ea87` |
| `backend/src/test/java/com/onecall/archtests/architecture/OperationsCatalogDraftBoundaryTests.java` | `2927940e8d39d591c3894a1b77ce1867a049a94c0f2bc8ad5b33e3c6cb36c120` | `f9ddf2e4d19c0dd9c5c321972c2fd3bb9b6a398cf0695c41839c577e6dbb4d13` |
| `backend/src/test/java/com/onecall/archtests/architecture/CustomerOrderCreationBoundaryTests.java` | `bd62fdb84705b1051ec0b386d3b09e87ec0ef38afaa492beb6a6df30a82908ee` | `bc5115713a7fe92d01d4b5f01c7728160817e7b8ab9e8ce241881cb113322b33` |
| `backend/src/test/java/com/onecall/archtests/architecture/CustomerOrderReadBoundaryTests.java` | `b6aff61e0a5e97feb60633f353d82fb5596364d34579aafbff6d20306117033e` | `b75681fc225445530e1d8027819b2cb7f711603e9a50e6c831db6cc9acc2d69d` |
| `backend/src/test/java/com/onecall/archtests/architecture/OperationsTrialPolicyWriteBoundaryTests.java` | `d8353003e531b8141a69fceb8169249ba138c64ee7a35e04fd8fe207a99dd287` | `64f7685300afa54d53b13c4a87b8f137542bd7f261e7e573049a3ff648674254` |
| `backend/src/test/java/com/onecall/archtests/architecture/CustomerOutboundCallTaskBoundaryTests.java` | `f338d24290d02114ddd4a6bf420991f3225b0e4f6082a4c5f17060d9834a6868` | `c274a249517f8eaa598d42c3a16073f9d7bd7c62b510d4d14831f432737815a7` |
| `backend/src/test/java/com/onecall/archtests/architecture/EvidenceRoleIvrAssociationAclBoundaryTests.java` | `ae4a1196ad2b4c9603dd0ea1a0c47a3f68b4320de1b6fbceb21a22cae4399a27` | `1a994fa87aa75c7ea196947c6ade683db6320c786274c082c46860b619e01a64` |

The binding plan §9.2.1 contains the **complete exact zero-context forward diffs**
for all seven paths, together with literal line/LF semantics and reverse-order
inversion. Each contiguous predecessor/current hunk occurs exactly once, each
replacement count is1, both full-file hashes are independent guards, and both
forward and reverse reconstruction reproduce the pinned complete file. There is
no fuzzy/regex/global-number inversion. For additional independent hunk guards:

| Exact path / unchanged source line | Predecessor single-line hunk LF SHA256 | Prospective single-line hunk LF SHA256 |
| --- | --- | --- |
| `backend/src/test/java/com/onecall/archtests/architecture/OperationsCatalogVersionBoundaryTests.java`:12 | `63c59ee0f53b7025de9b64e401368ace3edd20c152923e67eee94940f2621940` | `34f10f15af69c04b396cfa0e4bcf985c848c9de540f39161ac4456603b048fef` |
| `backend/src/test/java/com/onecall/archtests/architecture/OperationsCatalogDraftBoundaryTests.java`:20 | `2806ca624120df65b58e14e564e797185c01a144fdb0d297890bc357b9a2c392` | `90288b3ba64bf06753e583f93ee84a8063dc46db5f03367ae13fca80f34ed79d` |
| `backend/src/test/java/com/onecall/archtests/architecture/CustomerOrderCreationBoundaryTests.java`:101 | `111a9332d79f9e12079d27a425e41528418e5860ee1a81478b30d6b871d86ee0` | `11db87a58d04e6b7226526ce5d75a0b4f215f139759aed0ad16aa431b01fb16c` |
| `backend/src/test/java/com/onecall/archtests/architecture/CustomerOrderCreationBoundaryTests.java`:109 | `7fe7517afd6e66747f841cc4c3eecf969c63f3939840d94539977ac8b9151103` | `577603e9be9dacf37658e2d09eaf39abf6af909127a44958d80317dbe0cb5c11` |
| `backend/src/test/java/com/onecall/archtests/architecture/CustomerOrderCreationBoundaryTests.java`:110 | `cdfd1fae241449c4f1d6e3869e7ccc606094b03f263d0ff2ea4f8ee06c4850ee` | `c7c17e8417b1ac4eda32734a34cd5f123f9e3ce45dbcea26f03ae3a64027dfb6` |
| `backend/src/test/java/com/onecall/archtests/architecture/CustomerOrderReadBoundaryTests.java`:73 | `d5f043c0632f165c229d4c4a4f86182519d90df325f4536c5ed7c4463570367f` | `c61f21f9b93740bf21379a85acbf97dfdea5eeb8e71b2589e6077c014a5bd9db` |
| `backend/src/test/java/com/onecall/archtests/architecture/CustomerOrderReadBoundaryTests.java`:74 | `b7849665a55c1f6f8ea87a355aecb96174455ed9686a58b98e6113882861dfea` | `a5efceda78d5868d6a6593ca582604a01d246629e7e4aa4bb214c8d1aaf74a2d` |
| `backend/src/test/java/com/onecall/archtests/architecture/CustomerOrderReadBoundaryTests.java`:75 | `edfb817b48fb2b269dbdb50dc7d531050efbd4b6b98296aff87e96eb545a55c6` | `252c6cc7aff3e7fbf0dc1d45be50f49c6a7aea2d34f2a884eac86ad75a72facc` |
| `backend/src/test/java/com/onecall/archtests/architecture/CustomerOrderReadBoundaryTests.java`:76 | `04c357bd5393ab0647968ee068b8fb8a8b00baedcb9b32541314c6430e52ce23` | `5a3b5779d32d43c5a6d2dad2e5b181c305c21351c26cbbb1431dce0cbf37fede` |
| `backend/src/test/java/com/onecall/archtests/architecture/CustomerOrderReadBoundaryTests.java`:77 | `a50a3ccd9ab56fde42e9161af76a1b731bd6958c4f3781482eb44516aba7b26b` | `f3e7a2968e871bc12b8bbc7dfb55a5daf84ea823900e36ec7a3686106157e144` |
| `backend/src/test/java/com/onecall/archtests/architecture/CustomerOrderReadBoundaryTests.java`:82 | `587328446438c196fee1b7120c5e53981a170166ba1ca904b70eb1f2a98d0ce2` | `e3f6148a73f1a2ecbb9c81beb77bbd7a57a51235a4b78d1db4fad9335466d6f7` |
| `backend/src/test/java/com/onecall/archtests/architecture/CustomerOrderReadBoundaryTests.java`:85 | `a5298ba3317e5f1c6b39d8344b6d5105eea3419f23e9608fac922729f91c8613` | `f3b466895639b9dbb813ca5db3cf67de9232189e1c40dd20f38c8ddff5cd3fef` |
| `backend/src/test/java/com/onecall/archtests/architecture/OperationsTrialPolicyWriteBoundaryTests.java`:100 | `d7db272bea95d12b6fb14b94e50eb2f1178459a0e90316af1cead9997c733e63` | `d7eca87aca225a57f0a1642e3bab3d99301f5f99cb24570c1b968608ff16d1fc` |
| `backend/src/test/java/com/onecall/archtests/architecture/CustomerOutboundCallTaskBoundaryTests.java`:568 | `6e26e3c42a9886730233dfdeda11b59717b4433caf2101554f4ee13aed58c334` | `8644dda98838f7ab9fe0e89d6e83a39b08f76d43a05f6dd57515ed287fa733e2` |
| `backend/src/test/java/com/onecall/archtests/architecture/CustomerOutboundCallTaskBoundaryTests.java`:569 | `be72055dcaf9174b7747bfa6d177c1e7fc72b53ba5e323e0c860d85e494526e1` | `ad34b54b858d90b7e2dcbcd5f5d202c2ddbd72dcff0ec5adf23d41dcb6221b1d` |
| `backend/src/test/java/com/onecall/archtests/architecture/EvidenceRoleIvrAssociationAclBoundaryTests.java`:179 | `18e867118ccf99bac26100c9ddd9236106c7f4c3e49b76a6a7283963fb3bc202` | `a2ca8be7d1ca0094421e9acb0712dc4a7246701adca57df2e0702e0f0afc3ee8` |

Single-line guards are additional byte witnesses; adjacent lines may be joined
into the contiguous hunks defined in §9.2.1, without changing their exact bytes
or permitting another edit. The seven full forward/reverse reconstructions and
unique-line/hunk counts were checked in memory. Every old/source method identity
and annotation occurrence is unchanged. Unknown/partially edited full files or
extra prefix/suffix bytes must fail the full-file guard before any replacement.
LF and disposable pure-CRLF normalize to the same pinned files.

All25 prior §9.3 path/hash pairs are preserved verbatim and were recomputed at
fix-4 HEAD; the seven new rows make32 =30 changed-existing +2 immutable controls.
OpenAPI and PA25 SQL remain final immutable controls. No historical SHA256/pin,
PA51 ALLOWLIST114/NEW_MAIN27/INVERSES6 or migration checksum is overwritten.
The purpose-model and customer-filter prospective hashes/hunks are unchanged;
PA52→PA51-current→pre-PA51/older inverse order remains mandatory.

## 5. Live versus reconstructed witnesses and consumer lockstep

Only the literal diffs in plan §9.2.1 are authorized for the seven files:

- Operations version/draft: live440/306; keep all PA25/hash calls and owner sets.
- Order creation/read: live440/306; creation direct POM69; current workflow
 1532/984,2517,177/69,69 includes and fresh XML1532/984. Keep older catalog/
 migration/PA25 calls, PA41 starts1071/701/1773 and method1127/738/1866.
- Trial write: live440/306 and helper177/1532; keep historicalBytes/prePa49Source,
 exact OpenAPI/document inverses, third-party contracts and every pin.
- Outbound task: live POM69 and helper177/1532/69/984; keep adapter call sites
 415/432/447/484/513, registry66, all historical production/test/hash witnesses.
- Evidence ACL: advance only live workflow classes/includes/current totals/XML;
 retain PA36 `[788, 556]`, starts704/504/1209; PA35 starts712/520/1233;
 1345; PA38 starts848/592/1441; PA41 method1127/738/1866; all ACL/hash pins.

Workflow/current helper/test-helper/POM/README expectations are one lockstep
consumer set. Four POM additions stay exactly IvrActivationConfirmIT,
IvrActivationConfirmConcurrencyIT, IvrActivationConfirmRollbackIT and
IvrActivationConfirmRoleLeastPrivilegeIT; no fifth include. Current source/
CI/helper/POM/fresh XML must prove production440, test Java306, unit177/1532,
IT69/984, aggregate246/2516, annotation2517 and POM69 includes. Reconstructed PA51
168/1478+65/944,233/2422,2423 and its method identities remain independently
asserted and labeled historical. Old substrings left in comments/messages cannot
substitute for a current live assertion. README's current PA52 overlay agrees;
historical PA51 text remains intact. Runtime body count7 and unchanged bodies0/1/2
and fast-contracts hash stay fixed; only existing bodies3/4/5 receive computed
implementation hashes. Existing91 Python identities remain unchanged.

Central prePa52Source still precedes prePa51Source/older adapters for genuine
historical reads; it now includes all30 changed-existing entries. The plan's
new matrix distinguishes each of the seven live obligations from its historical
subpath. No duplicated per-test broad exclusion, runtime cwd change, file hiding,
filesystem interception, disabled test or conditional assertion is permitted.

## 6. Closed inventory, future tamper obligations and preserved contracts

Plan §7 is now exactly67 consecutively numbered unique paths:
30 existing (seven additions at24–30),21 new production Java at31–51,
15 new test/support at52–66 and one report at67. No wildcard. All seven named
paths are existing, not new Java files. The existing report's path is unchanged,
read-only in this plan gate. All94 proposed new method identities remain byte-
identical in §8:9×6 unit +4×10 IT. Existing53 methods in the seven old classes
are preserved; there is no class/skip/pseudotest or annotation-count growth.

Required future native positives and expected-failure probes are assigned only
inside already proposed boundary identities and the old methods in §3:

- Execute all seven unconditionally at final inventory and normal backend cwd;
 prove live exact source/helper/CI/POM/README/fresh XML sets and all historical
 reconstructed manifests/identities, with clean-restoration controls.
- Revert each current numeric expectation independently; add/remove a Java path;
 omit/duplicate/exchange an IT include/XML identity; drift any helper constant or
 live workflow token. The appropriate direct assertion/exact-set control fails.
 Retained historical PA36/PA35/PA38/PA41/PA51 literal/hash mutations also fail.
- For each seven-path inverse independently: missing/duplicate/renamed/unlisted
 registry entry; wrong/full/hunk hash; altered/missing/duplicate hunk; mixed old/
 new file; surplus prefix/suffix; wrong inverse order. All fail before blessing
 any manifest. Positive LF/CRLF forms and all30 exact round trips pass.
- Old60 or partial61–66 scope,29-entry inverse or31-witness table must fail;
 enforce67/30/32 exact equality. No skip, weakening, deletion or conditional.
- Completion report names all seven executions and each positive/negative
 command/exit, full/hunk hashes, historical chain,30 inverses/32 witnesses,
 all94 new identities and final source=CI=POM=fresh XML. Old passing PA51,
 mocked counts or this plan's hash audit is never implementation completion.

Preserved verbatim design contracts: renewed Option A exact-four existing-role
credential/owner seams, same connection/MANDATORY/literal restoration; no schema,
role,function,migration or V025; shared purpose-aware Decision with legacy
constructor/single DTO and codec isolation; exact-nine-key IVR confirmation Outbox
without decidedAt; ACTIVATION_CONFIRMATION result type; structural422/eventId400
precedence; authorized shared selector reuse; exact confirmation bypass and IVR
before customer filter order; replay-before-effects, savepoint/whole rollback,
uncertain commit, concurrency and redaction. All prior migration/hash witnesses
and Q1–Q3/R1–R7 owner/destination classifications remain binding. No external
provider, key, policy value or production-readiness claim is introduced.

## 7. Documentation-only checks and stop

Performed only read-only repository/evidence inspection, committed-blob SHA256,
prospective literal-hunk forward/reverse/uniqueness and identity comparisons,
closed registry/witness/preserved-section checks, and document whitespace/scope
checks. Disposable notes/scripts are under `/tmp/pa52-plan-fix4`; they are not
repository outputs, product validation, fabricated source delivery or XML.
No Java compiler/probe, Maven/build, Java/Python test suite, database/container,
HTTP/JAR, CI, native verification or S1 behavioral validation was run here.

Only the amended plan and this new evidence are repository writes, applied via
apply_patch. Protected paths, all prior evidence/reviews/Control/current docs,
source/test/POM/CI/migrations and index remain unchanged; preexisting `.codex`
remains untouched. No staging, commit, push, PR creation/update, merge, approval,
ready action, reviewer request, external comment, subagent or review entry.
Stop after these two documents. Implementation/validation remains unperformed;
independent re-review and acceptance, if authorized separately, are not claimed.

Documentation-audit notes: an initial amendment generator stopped on an exact
heading mismatch before writing either repository file; its subsequent apply
attempt could not open the absent temporary patch. A scratch-script correction
also failed its exact-context check without repository writes. The successful
patch was then applied only to the two authorized documents. The identity audit
caught an author-only count error: the read-order class has five methods, not
eight, so the seven existing classes total53, not56; corrected here and in the
plan without changing any source or the94 proposed new identities. These are
document preparation/audit results, not application test failures or passes.

Final documentation/byte audit: `python3 /tmp/pa52-plan-fix4/audit.py` exits0.
It confirms67 exact paths, all25 unchanged prior witnesses and32 committed-blob
rows, seven unique-hunk forward/reverse reconstructions, unchanged94 proposed
identities and53 existing identities, preserved design/test-identity/migration
sections, exactly the two authorized document outputs, unchanged HEAD and an
empty staged diff. `git -c core.autocrlf=false diff --check` exits0 with no
whitespace diagnostics. The corresponding new-file `diff --no-index --check
/dev/null` comparison exits1 for the added file, with no whitespace diagnostics;
that difference exit is not a product failure or a claimed zero-exit check.
Tracked numstat is347 added/115 removed lines in the binding plan; the new
fix-4 artifact is separately accounted for as untracked, not missed by diff.
Git LF→CRLF warnings during ordinary read-only status/diff scans do not rewrite
source or historical documents and are not used as raw-checkout hash evidence.
