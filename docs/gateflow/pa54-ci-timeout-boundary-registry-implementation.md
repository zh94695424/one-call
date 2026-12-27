# PA54 CI timeout boundary registry — implementation evidence

## Result and authority

- Task: `pa54-implementation-gpt-20261227-105722`; work unit: `PA54-ci-timeout-boundary-registry`.
- Result: the accepted two-entry registry repair and every required local validation passed. This is implementation evidence, not independent review or hosted CI approval.
- Branch: `codex/pa54-ci-timeout-boundary-registry`.
- Entry and final HEAD: `ab25b103fe62945f438eaddf2559858481d4fb41`. No commit, staging, push, PR mutation, review dispatch, Control edit or remote operation.
- Authority: active PA54 goal and accepted-plan implementation entry in `docs/gateflow/project-execution-control.md`; accepted plan `docs/gateflow/pa54-ci-timeout-boundary-registry-plan.md`.
- Accepted plan raw SHA256: `6f76888ebbc6cc6310a39e7bb58253a814b8d859897b7d953347544a724bf746`; LF SHA256: `f1d418d8f46de0a83d3137dbb75a8bceecba4db388d8bc08005926f546b6d6a6`. Plan and Control remain byte-identical.
- Exact author delta: only the existing Java file below plus this new report. Entry worktree and index were clean; there are no pre-existing author changes to attribute elsewhere.
  - `backend/src/test/java/com/onecall/archtests/architecture/IvrActivationConfirmBoundaryTests.java`: replace two outer current hashes and append two terminal Changes; exactly two existing lines changed.
  - `docs/gateflow/pa54-ci-timeout-boundary-registry-implementation.md`: new evidence report, not enrolled in any historical allowlist.

## Frozen baseline and environment

- Unique external evidence root: `/tmp/pa54-registry.5gi5oJzA`. No audit helper, snapshot, generated patch or log was written into the repository.
- Before source editing, captured `boundary.before.java`, `ci.before.yml`, `test_ci_validation.before.py`, `plan.before.md`, `control.before.md`, `head.before`, `branch.before`, `status.before`, `index.before`, `index-raw.before`, `tracked.before`, and `tracked-hashes.before.json`. Baselines were never recaptured after editing; raw snapshots are read-only.
- Protected Control raw/LF SHA256: `04b181ae67d08cf3eef72493f24c4771441e9938e19a8f075399a37ff9170b34` / `23a191802d90122616a3f2300f5eb69536c1d868c16ddfd5a446592c103a2cc0`.
- All 3087 tracked paths were hashed at entry; all 3086 paths other than the authorized Java source remained raw-byte identical. Tracked file list, staged entries, raw index bytes, HEAD and branch matched baseline in the pre-report scope audit.
- Raw index SHA256: `74c84da6d873616b1f3c391b768ec4a56d2c336f6ba8e7376234c6c0c10f9269`.
- Environment: Linux WSL2 x86_64, Temurin OpenJDK 21.0.13+9-LTS, Maven 3.9.9. `JAVA_HOME=/opt/jdk21`; `PATH=/opt/jdk21/bin:/opt/maven-3.9.9/bin:/opt/node-v22.23.4-linux-x64/bin:/usr/local/bin:/usr/bin:/bin`. Maven enforcer passed JDK/Maven rules. Exact environment and version outputs: `environment.txt`, `java-version.log`, `maven-version.log`, `os-version.log`.

## Exact terminal changes

All hashes in this section refer to complete LF-normalized input files unless explicitly labeled as hunk hashes. Normalization is only CRLF → LF; no trimming or other transformation.

### Workflow H11

- Input: `.github/workflows/ci.yml`.
- Unchanged predecessor: `b9ec19f6a66efb52add3c92de89de02bc503d6850a4f966efaae46ba0206af02`.
- Old outer current / appended beforeHash: `eed406b32e56ee5beb9cc658422b4f01f3143895532a637af381d8f1d27c8fa0`.
- New outer current / appended afterHash: `bad10c08c62e25826b6f5c25ae5226fe9c54b5e065212a5f3758a68979eafb02`.
- Change count: 10 → 11; all old Changes remain verbatim and ordered.
- Old/new hunk SHA256: `3fd6c968141eafdb0f024a74f5fddcc5668023fd8a3256092b03dbaaa497a512` / `9ef213b071177973142b4e68a92a5f072b29489a96fe78122a5003ac48c6a315`.
- Literal old hunk: `b'    timeout-minutes: 120\n'`.
- Literal new hunk: `b'    timeout-minutes: 180\n'`.

```java
new Change("ICAgIHRpbWVvdXQtbWludXRlczogMTIwCg==", "ICAgIHRpbWVvdXQtbWludXRlczogMTgwCg==", "eed406b32e56ee5beb9cc658422b4f01f3143895532a637af381d8f1d27c8fa0", "bad10c08c62e25826b6f5c25ae5226fe9c54b5e065212a5f3758a68979eafb02")
```

### Python assertion H5

- Input: `.github/scripts/test_ci_validation.py`.
- Unchanged predecessor: `dc1957488fc7ac7efc40661c3607cdb81d302be7fb54986c31cb81fd033c817e`.
- Old outer current / appended beforeHash: `55ec865bd9682d370b905160a751e62c1a6d4d478b18c7ae3087e6206cd64944`.
- New outer current / appended afterHash: `0bc71153680a5c96d681ae1b11a04203eed056d319c42213a201bda01353f33c`.
- Change count: 4 → 5; all old Changes remain verbatim and ordered.
- Old/new hunk SHA256: `965c89a815bb94b1a634918238f6048e9a9ae503cebdf63a357036ac2ca52ad3` / `1d006725f7f76fe03461746b49f1edcf4afc3feb073e5f61f914d6488302fc76`.
- Literal old hunk: `b'                              ("full-runtime", 120), ("full-evidence", 5)):\n'`.
- Literal new hunk: `b'                              ("full-runtime", 180), ("full-evidence", 5)):\n'`.

```java
new Change("ICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgKCJmdWxsLXJ1bnRpbWUiLCAxMjApLCAoImZ1bGwtZXZpZGVuY2UiLCA1KSk6Cg==", "ICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgKCJmdWxsLXJ1bnRpbWUiLCAxODApLCAoImZ1bGwtZXZpZGVuY2UiLCA1KSk6Cg==", "55ec865bd9682d370b905160a751e62c1a6d4d478b18c7ae3087e6206cd64944", "0bc71153680a5c96d681ae1b11a04203eed056d319c42213a201bda01353f33c")
```

The workflow hunk is unique inside `jobs.full-runtime` and preserves four leading spaces and LF. The Python hunk is unique inside `WorkflowContractTests.test_exact_events_permissions_timeouts`, preserves 30 leading spaces and LF, and retains the full-evidence tuple and assertion body.

### Retained complete-file stages

Every prior Base64 payload, beforeHash and afterHash is retained. The complete 69-old/71-new Change ledger, including payloads for all 30 entries, is archived in `transition-ledger.json`.

| Stage | Workflow complete LF SHA256 |
| --- | --- |
| W0 | `b9ec19f6a66efb52add3c92de89de02bc503d6850a4f966efaae46ba0206af02` |
| W1 | `243482d75a66f89ce7ef32172f6e2dcab07d070efab445568ad6cecab49295bf` |
| W2 | `b4579ce1408c203d83ef3cd5532d923f89cc94db1a5f718265fadc5fe8b0db8a` |
| W3 | `11c439a13621bc196fd0bfa1a822c68d74bbd3956ca61aff6c577d23fc8aa4ee` |
| W4 | `8c6e70c12e4a528240c82a01687bbddad84d5a98096fb48f8e3391c2c249325e` |
| W5 | `478985edc6d4ff01490298bf9514dafb4bc673a5d5b0b5540348cd03fb462536` |
| W6 | `f2d2c53ebd396853e703b0dcafd1f679dbe7e4c2603f16a8e1420969093826db` |
| W7 | `65954b2799d9efe4fac7a2afda6be2bd31a5416b67fe93f5f39817e2ab289d8f` |
| W8 | `95072be89062c42daced239acc874ccda037f50eba15dfef240ffa69110b335f` |
| W9 | `7a58af2df33769df166cf36153bfe758f9b3c5bc4b55582c5c84e9a96256cd16` |
| W10 | `eed406b32e56ee5beb9cc658422b4f01f3143895532a637af381d8f1d27c8fa0` |
| W11 | `bad10c08c62e25826b6f5c25ae5226fe9c54b5e065212a5f3758a68979eafb02` |

| Stage | Python complete LF SHA256 |
| --- | --- |
| P0 | `dc1957488fc7ac7efc40661c3607cdb81d302be7fb54986c31cb81fd033c817e` |
| P1 | `0f9541fd2b9be0565ae6f3a0de8187d8da4938eb6a400fa9be5e8d82ad62a1a8` |
| P2 | `40aa3c01a964402cbd43e5eb4681fed67d6ebec687f8d07e87e5e490aaf079ea` |
| P3 | `95290ecd1fd6665d2ec7b0480d9cb289d331fc7dc244481403a55bdd303d4def` |
| P4 | `55ec865bd9682d370b905160a751e62c1a6d4d478b18c7ae3087e6206cd64944` |
| P5 | `0bc71153680a5c96d681ae1b11a04203eed056d319c42213a201bda01353f33c` |

## Byte preservation and audit results

- Java baseline raw/LF: `eabd2f2f5f24b14ca3e1d244f894d66408391421e3605f5499c4f25e46fbad68` / `254ace0ee9a87dde5167bb9252d17a3a4b5693b97684d64c8c85dc7a0446b491`.
- Java final raw/LF: `8cf880dd87ec65ddfeba96ffb1622c45cc33e7dd02885586f8704d5955491b19` / `35d530ce972225fa5d427c7024a4820915a4fa135e0c5d93a36e1eb471bd1802`.
- Java line endings remain exactly 294 CRLF pairs and 294 LF bytes, with no lone LF added. Size changes from 259842 to 260434 bytes. Only the two authorized registry lines differ; all remaining Java bytes are identical.
- Plan helper saved verbatim from the accepted Python block as `audit.py`, SHA256 `01ae51c57aef5e55c7d9449ca614c6a9d7650aaf43b0ea5524caec54acfa2046`.
- External candidate generated from the frozen baseline; binary-safe `git diff --no-index --binary` patch SHA256 `c41e641b9bb2f1dcff743fb30546956cbdf4450186f047c546d09e8decdd7a98`. Only patch path headers were retargeted to the authorized Java file. `git apply --check` passed before `git apply`; no whitespace-ignore, EOL normalization, Git config/attribute change or broad rewrite was used.
- `patch-preflight.log` and `patch-apply.log` record successful exit-zero operations; both have empty output. `candidate-derivation.log` records the pre-application candidate audit.

Commands from repository root (all exit 0):

```sh
export PA54_AUDIT_DIR=/tmp/pa54-registry.5gi5oJzA
python3 -B "$PA54_AUDIT_DIR/audit.py" "$PWD" "$PA54_AUDIT_DIR/boundary.before.java" before
git apply --check "$PA54_AUDIT_DIR/registry.patch"
git apply "$PA54_AUDIT_DIR/registry.patch"
python3 -B "$PA54_AUDIT_DIR/audit.py" "$PWD" "$PA54_AUDIT_DIR/boundary.before.java" after
```

- `audit-before.log` and `audit-after.log`: PASS; exact current candidate equals frozen baseline plus the two authorized updates. 30 inverse paths, 67 allowlist paths, 21 new production paths and all 94 PA52 method identities are unchanged; Changes increase 69 → 71 only.
- `supplemental-audit.log`: all 30 old chains and all 30 new chains reverse to their independently pinned predecessors and reproduce their complete current bytes forward. Every intermediate full-file hash is checked. All 69 old Changes and the other 28 raw registry entries are unchanged. No self-reference is enrolled.
- All 16 required in-memory negative controls reject: per target, old-current bytes under the upgraded chain; prefixed/suffixed bytes; missing/duplicated new Change; swapped final Changes; corrupt Base64 payload content; and zeroed beforeHash. Positive old-current/old-chain and LF/CRLF equivalence controls pass. The compiled Java tests additionally execute their existing deletion/duplication/payload/hash mutations and item15 wrong-order checks.
- Helpers, assertions, historical pass-through map, six existing class test methods, 94 identities, item15 seven-hunk S0/S7 pins, PA52-before-PA51 composition and all older consumers are unchanged. PA51 remains 114 allowlist paths / 27 new production paths / 6 inverses.
- Inventory audit: 440 production Java / 467 main files / 306 test Java; 177 unit classes / 1532 methods; 69 integration classes / 984 methods; 246 classes / 2516 methods in aggregate. Integration counts are static inventory only, not executed integration results. See `inventory-and-xml.json`.

| Untouched input | Raw SHA256 | LF SHA256 |
| --- | --- | --- |
| `.github/workflows/ci.yml` | `0967ec89a1d71f850142159180938cf736f7aea1406acd833c14aa032dae6f7f` | `bad10c08c62e25826b6f5c25ae5226fe9c54b5e065212a5f3758a68979eafb02` |
| `.github/scripts/test_ci_validation.py` | `cd28c96fce9c9e23e024bd8614737736de9dc30da7c7b576912aaa1fc6551fca` | `0bc71153680a5c96d681ae1b11a04203eed056d319c42213a201bda01353f33c` |

## Required validation, in order

Commands ran with the configured JDK/PATH. Each command completed before the next began. Each Maven run has its own immutable result record and copied fresh XML under the external evidence root; no totals below are aggregated from stale reports.

| Run | Start UTC | End UTC | Seconds | Exit | Fresh classes/tests | Failures/errors/skips |
| --- | --- | --- | ---: | ---: | --- | --- |
| focused | 2026-12-27T02:59:29.681023+00:00 | 2026-12-27T03:00:55.812267+00:00 | 86.131 | 0 | 1/6 | 0/0/0 |
| adjacent | 2026-12-27T03:01:00.785461+00:00 | 2026-12-27T03:02:10.105605+00:00 | 69.320 | 0 | 11/82 | 0/0/0 |
| python | 2026-12-27T03:02:20.860677+00:00 | 2026-12-27T03:02:22.633603+00:00 | 1.773 | 0 | 91 Python tests | 0 failures/errors; OK |
| full-unit | 2026-12-27T03:02:22.671029+00:00 | 2026-12-27T03:08:44.754735+00:00 | 382.084 | 0 | 177/1532 | 0/0/0 |

### focused

Working directory: `/mnt/c/Users/Administrator/.codex/worktrees/pa54-ci-timeout-boundary-registry/codex-call/backend`.

```sh
./mvnw -B -ntp -Dtest=IvrActivationConfirmBoundaryTests test
```

Evidence: `focused/command.log`, `focused/result.json`, `focused/xml/TEST-*.xml`.

### adjacent

Working directory: `/mnt/c/Users/Administrator/.codex/worktrees/pa54-ci-timeout-boundary-registry/codex-call/backend`.

```sh
./mvnw -B -ntp -Dtest=IvrActivationConfirmBoundaryTests,IvrInboundResolveBoundaryTests,CustomerCatalogOfferReadAclBoundaryTests,ModuleBoundaryTests,OperationsCatalogVersionBoundaryTests,OperationsCatalogDraftBoundaryTests,CustomerOrderCreationBoundaryTests,CustomerOrderReadBoundaryTests,OperationsTrialPolicyWriteBoundaryTests,CustomerOutboundCallTaskBoundaryTests,EvidenceRoleIvrAssociationAclBoundaryTests test
```

Evidence: `adjacent/command.log`, `adjacent/result.json`, `adjacent/xml/TEST-*.xml`.

### python

Working directory: `/mnt/c/Users/Administrator/.codex/worktrees/pa54-ci-timeout-boundary-registry/codex-call`.

```sh
python3 -B -m unittest discover -s .github/scripts -p test_ci_validation.py
```

Evidence: `python/command.log`, `python/result.json`. Output: `Ran 91 tests`, `OK`.

### full-unit

Working directory: `/mnt/c/Users/Administrator/.codex/worktrees/pa54-ci-timeout-boundary-registry/codex-call/backend`.

```sh
./mvnw -B -ntp test
```

Evidence: `full-unit/command.log`, `full-unit/result.json`, `full-unit/xml/TEST-*.xml`.

- Focused run: the six pre-existing methods execute, including the real inverse reconstruction, tamper loops, manifest identities and wrong-order permutations.
- Adjacent run: all 11 exact selected classes execute (82 tests), including the PA51 adapter and historical consumers. Individual suite counts and every testcase identity are archived in `adjacent/result.json`.
- Full-unit run: mandatory unfiltered `./mvnw -B -ntp test`, no `-Dtest`, exclusions, skip flags, container profile or Failsafe. Exactly 177 fresh Surefire XML files, 1532 tests, zero failures/errors/skips. The unchanged CI validator also checks archived XML filenames, timestamps, class/method identity sets and exact inventory against live source; `inventory-and-xml.json` records PASS.
- Runner snapshots pre-run XML modification times and archives only reports freshly rewritten by that run, before starting any later command; `result.json` includes XML SHA256 and testcase identities. Copying preserves report timestamps. Command logs retain Maven warnings and all output.

## Retained failed attempt and warnings

- One external setup attempt failed before source editing: helper extraction used an LF-only code-fence delimiter against raw CRLF plan text, raising `IndexError: list index out of range`; the following invocation could not find `audit.py`, and the shell command exited 2. See `retained-extraction-failure.log`. The completed baseline captures were kept, not recaptured. Extraction was corrected using CRLF-to-LF interpretation of the same frozen plan snapshot; the helper content matches the accepted block. No Java/CI/plan byte or acceptance condition changed.
- A separate supplemental inventory helper initially failed its PA51 NEW_MAIN count assertion: its newline-only closing-delimiter assumption ran through later declarations and counted 46 Map.entry occurrences instead of the actual 27. Read-only inspection confirmed the inline closing delimiter and the existing compiled 27-entry assertion, which had passed in all required Java runs. The external parser was bounded to the next field declaration, retaining the same 27/6 expectations. The original helper is retained as `verify-inventories.failed.py`; the failed traceback is `inventory-and-xml.log`, and the corrected run is `inventory-and-xml-retry.log`. No repository source, canonical plan audit or test was changed or weakened.
- The final external handoff wrapper initially treated the normal exit 1 from `git diff --no-index --check /dev/null` for this new report as an error. Its stdout contained no whitespace diagnostic; stderr contained only Git's LF-to-CRLF checkout warning, with no file rewrite. The wrapper's exit-code assertion was corrected, retaining `retained-handoff-wrapper-failure.log` and `report-diff-check.log`; the tracked-file `git diff --check` and explicit report whitespace checks pass. No report or Java EOL normalization was performed.
- No canonical plan audit, patch-preflight, hash, compilation, required test, actual repository inventory or environment failure occurred. No test retry or acceptance waiver was used. Nonfatal compiler/annotation/deprecation and dynamic-agent warnings remain in command logs; no dependency, build or source changes were made to silence them.

## Scope, final handoff and residuals

- `git diff --check` passed before report creation. `before-report-diff.patch`, `before-report-status.log` and `before-report-scope.json` preserve exact source diff/status and protection checks; source numstat is two additions/two deletions. This new report is the sole additional untracked author path.
- The post-creation handoff repeats whitespace, exact two-path scope, protected bytes, tracked manifest, raw index, HEAD and branch checks using `verify-scope.py after-report`; external results are `after-report-diff-check.log`, `after-report-diff.patch`, `after-report-status.log` and `after-report-scope.json`. Final report raw/LF digests and the external evidence manifest are recorded outside this report in `handoff.json` / `evidence-sha256.json`; neither this report nor Java embeds its own digest.
- No production, workflow, Python test/assertion, CI validator, POM, dependencies, migrations/schema, OpenAPI, operations/current documentation, historical evidence, plan, Control, other test or test identity was changed. Build-generated ignored outputs are validation byproducts only.
- Local validation establishes the deterministic adapter repair, not hosted green or `FULL EXECUTED`. Controller/CI must observe a future exact-head run passing fast-java and full-runtime beyond this boundary, then actual container completion and full-evidence resolution. The local results do not prove 180 minutes will suffice; a later timeout/runtime failure is a separate diagnosis.
- No container-smoke profile, Failsafe, clean verify, full container runtime, JAR/security rerun or hosted dispatch was run. The known operations-document timeout discrepancy remains with its separately authorized owner. No broader repair, remote mutation or review is authorized here.
- Stop at implementation handoff. Independent code review and any commit/push/PR/merge remain Controller-owned later gates.
