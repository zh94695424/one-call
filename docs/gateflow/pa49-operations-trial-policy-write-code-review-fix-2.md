# PA49 Code-Review Fix 2 — Bounded Test and Custody Evidence

## Dispatch and Inputs

- Task: `pa49-code-review-fix2-gpt-20261205-0145`, December 5, 2026, Asia/Shanghai; work unit `PA49-operations-trial-policy-write-foundation`; sole author, no delegation or independent review dispatch.
- Runtime: OpenAI / Codex CLI. Requested routing is GPT `gpt-6.1-sol` / high; the serving model/tier is not independently attested by local tools. Validation uses Linux Temurin Java 21.0.13 and Maven 3.9.9, offline cached dependencies, on WSL2. `runtime.log` records versions.
- Worktree: `/mnt/c/Users/Administrator/.codex/worktrees/pa49-next-work-unit/codex-call`; independently resolved branch `codex/pa49-next-work-unit`, entry/current HEAD `bd6dda26216332c163d5652557fbba8cff0a037a`. Accepted-plan base: `0e90ea93ceb7bb521f5240e239a96695c821dd8a`. No new output commit or tested final Git SHA is claimed: the output is an unstaged working-tree patch.
- Inputs consulted: PA49 cumulative plan and its fix history, `docs/gateflow/project-execution-control.md` PA49 checkpoints, cumulative implementation/fix artifacts, M1 evidence, and code-review fix1. The Controller's three accepted A2 findings define this narrower five-path write allowance; earlier implementation allowances do not expand it.
- The two requested reports are absent from this worktree and `/mnt/d/codex-call/docs/reviews`. Read-only discovery located and read their actual sibling-worktree copies; nothing was copied into or edited in either review worktree. A2: `/mnt/c/Users/Administrator/.codex/worktrees/pa49-code-review-a2-fix1/docs/reviews/code-review-20261205-014008.md`, raw SHA256 `15cf558fecb4182ed9e5a01196871862345c163357e6cfc40ea61aedc021da13`. B: `/mnt/c/Users/Administrator/.codex/worktrees/pa49-code-review-b-fix1/docs/reviews/code-review-20261205-012431.md`, raw SHA256 `044857c85b180ed4f84c250136bba0a5b9783d17190d1f9d9333f21d5645308f`. Both identify the supplied candidate/base. B has zero findings; its existing review-custody caveat is not adjudicated by this fix.
- Ordinary Linux Git discovery fails because `.git` contains `D:/codex-call/.git/worktrees/codex-call30`. All successful Git commands use the explicit read-only override below. No Git metadata/configuration repair occurs. Entry untracked `.codex` and `.github/scripts/__pycache__/` are pre-existing and untouched.

## Finding Disposition

### PA49-CR3-A-01 — Noncanonical Actual-Mutation Branches

Extended only `legacyPseudoDraftSurvivesNotValidUpgradeButCannotBeRepaired` and added a non-test assertion helper in its existing class. The original V021 legacy census, exact upgrade, immutable rows, enabled-publish/disabled-disable no-ops, stale/conflict precedence, disable-on-noncanonical and publish-over-noncanonical-prior assertions remain.

- Insert a separate never-published row at version 6 with false enabled, null publication/publisher, revision 1 and noncanonical `{}` snapshot. Replace requests changed quota/duration with matching revision, so the case is an actual replacement attempt, not published-state conflict or identical replay.
- Publish that noncanonical candidate with matching revision and **no enabled published prior**. After the original matrix, explicit admin fixture setup retires the legacy enabled published row, asserts zero enabled published rows, and captures a fresh policy baseline. This prevents the already-covered noncanonical-prior check from masking a missing candidate-integrity check.
- Each reviewed failing call independently clears the existing jOOQ ExecuteListener trace, asserts sanitized `SERVICE_UNAVAILABLE` / `Trial policy command failed`, and requires a **nonempty** trace before rejecting every attempted leading INSERT/UPDATE/DELETE or occurrence of `audit.append_fact` / `platform.outbox_append`. The assertion runs before administrative verification queries. Full policy-row JSON equality proves row contents and row counts unchanged; exact audit/Outbox counts are also unchanged for each call. The explicit admin setup UPDATE is outside the reviewed command and precedes its trace reset/new baseline; it is not claimed to be zero DML.
- Source/compilation correction complete. PostgreSQL execution of these assertions remains blocked below; runtime closure is not claimed.

### PA49-CR3-A-02 — Quarantine, Body Cap and Web Values

- Existing `uniqueSerializationAndCommitLossHaveOneNoWriteRecovery` now tests `23505`, `40001`, and ambiguous `08006`, each with resolved and unknown/unresolved recovery. Every case asserts exactly one original call, one no-write recovery and two locks. Quarantine is exactly once for `08006` and zero times for both other states, including their unresolved `SERVICE_UNAVAILABLE` branches.
- Existing `missingNullWrongTypeAndUnknownMetadataFailBeforeCommandLookup` adds an otherwise-valid create JSON padded with JSON whitespace to **8193 UTF-8 bytes**, independently asserting its byte length. This exceeds the existing 8192-byte cap without relying on a second invalid metadata condition. The real controller/filter/binder returns closed sanitized `422 VALIDATION_FAILED`, retains existing security-header assertions, leaks neither prompt/content hash nor size/exception detail, and invokes no command. No new method identity is added.
- Existing `publishAndDisableHaveExactNineKeyStateProjection` now uses distinct command results: publish enabled=true/revision=2/current ID=policy; disable enabled=false/revision=3/current ID=null. Both retain the same publication timestamp and exact nine-key projection. Argument assertions verify endpoint-specific command, policy ID, expected revision/current ID and employee; interaction checks reject cross-wiring or additional calls.
- Both complete modified unit/web classes pass: 22 methods, zero failures/errors/skips. This is focused Linux evidence, not database or full-suite evidence.

### PA49-CR3-A-03 — Fix1 Candidate Raw Pins

Changed exactly the two fix1 full-raw rows, leaving all other fix1 bytes unchanged. Read candidate **Git blobs**, not checkout projections, via `git cat-file blob bd6dda26216332c163d5652557fbba8cff0a037a:<path>`; both contain no CR bytes and raw=LF:

| Candidate blob | Bytes | Raw = LF SHA256 |
| --- | ---: | --- |
| `backend/README.md` | 140764 | `d6abda924e5e2adbd03f7223ecc37d99eff0c1a2636f5c88eb7f38cdfc42a495` |
| `docs/operations/pa25-production-database-identity-provisioning-runbook.md` | 53333 | `c2428d180a55be7a971df73905ba46c121f8307b1f19753fcc69f023e46dc7cc` |

The two LF rows, every enforced test pin and all unrelated historical evidence are unchanged. An exact comparison to the HEAD fix1 blob passes with only those two authorized substitutions.

## Command and Result Ledger

All local evidence below is under `/tmp/pa49-crfix2/`; this scratch directory is not a repository artifact. `entry.json` captures raw SHA256 of all 2,836 entry tracked regular files; `methods.json` captures ordered identities of all 263 test Java files. `validate.py`, `static-validation.log`, `changed.json` and copied selected XML under `reports/` preserve independent checks. Logs/report totals, not a successful shell wrapper, determine test results.

Successful Git invocations use this prefix (no persistent configuration change):

```bash
git --git-dir=/mnt/d/codex-call/.git/worktrees/codex-call30 --work-tree="$PWD"
```

Every Maven invocation uses:

```bash
export JAVA_HOME=/opt/jdk21
export PATH=/opt/jdk21/bin:/opt/maven-3.9.9/bin:$PATH
```

| Command / invocation | Exit | Actual result / evidence |
| --- | ---: | --- |
| Ordinary `git status --short` | 128 | Windows-form gitdir cannot be resolved by Linux Git; no repair attempted. |
| `git.exe status --short`; `git.exe rev-parse HEAD` | 1 each | Windows process launch fails: `WSL ... UtilBindVsockAnyPort:309: socket failed 1`. |
| Explicit-prefix `status --short`; `rev-parse HEAD`; `symbolic-ref --short HEAD`; `ls-files -z` | 0 each | Establish entry/current candidate, branch, pre-existing untracked files and tracked baseline. |
| `cat docs/reviews/code-review-20261205-014008.md docs/reviews/code-review-20261205-012431.md`; `ls -l /mnt/d/codex-call/docs/reviews/code-review-20261205-{014008,012431}.md` | 1; 2 | Requested paths absent there, not unreadable reports passed off as reviewed. Sibling discovery and subsequent `cat`/`sed` reads succeed (exit 0). |
| Read-only `pwd`, `rg --files`, `rg -n`, `find . -name AGENTS.md`, ancestor AGENTS reads, `find` for review artifacts, `wc -l`, `cat`, `sed -n`, `ls`, `command -v`, `tail` | 0 for successful reads/searches | Inspect plan/Control/artifacts, three tests, production semantics/repository/command/controller/binder and existing CI/POM/fixture. Empty/missing optional tool/file probes return nonzero, not test evidence; the initial mixed discovery command ends 1 on missing review files. No applicable nonempty AGENTS instructions found. |
| Inline Python entry SHA/ordered-method capture | 0 | 2,836 tracked files; 263 test Java files; targeted identities 8/12/10. |
| `apply_patch` bounded patches, including scratch verifier and this artifact | 0 each | Four allowed existing paths plus this new artifact only; scratch files remain in `/tmp`. |
| `mvn -o -B -ntp -f backend/pom.xml -DskipTests test-compile` (initial) | 0 | BUILD SUCCESS; compiles all 263 test sources; 1m23s; finished `2026-12-05T01:47:26+08:00`; `compile.log`. |
| `mvn -o -B -ntp -f backend/pom.xml -DargLine=-javaagent:/root/.m2/repository/org/mockito/mockito-core/5.23.0/mockito-core-5.23.0.jar -Dtest=OperationsTrialPolicyCommandTests,OperationsTrialPolicyWriteWebTests test` | 0 | BUILD SUCCESS; 2 classes/22 methods, failures 0/errors 0/skips 0; 20.414s; finished `2026-12-05T01:48:54+08:00`; `targeted-unit.log`. Startup agent avoids unavailable dynamic attachment; no configuration/mock-maker change. |
| `mvn -o -B -ntp -f backend/pom.xml -DskipTests test-compile` (final, after isolating the candidate-publish case from prior integrity) | 0 | BUILD SUCCESS; recompiles all final 263 test sources; 50.914s; finished `2026-12-05T01:50:38+08:00`; `final-compile.log`. No test source changes afterward. |
| `powershell.exe -NoProfile -Command '$PSVersionTable.PSVersion; Get-Service *postgres*'` | 1 | Windows-native PostgreSQL availability cannot be established or used: `WSL (135 - ) ERROR: UtilBindVsockAnyPort:309: socket failed 1`; `windows-postgresql.log`. Native psql-path probes also find no executable at the probed paths; no host configuration changes. |
| `docker info` | 1 | `permission denied while trying to connect to the docker API at unix:///var/run/docker.sock`; `docker.log`. `readlink -f /var/run/docker.sock` exits 0, `/run/dify.sock`. No socket/permission/daemon/endpoint changes. |
| `mvn -o -B -ntp -f backend/pom.xml -Pcontainer-smoke -Dit.test=OperationsTrialPolicyDraftSchemaIT failsafe:integration-test failsafe:verify` | 1 | BUILD FAILURE; 1 class/8 discovered methods, failures 0/**errors 8**/skips 0; 3.906s; finished `2026-12-05T01:50:42+08:00`; `targeted-it.log`. Testcontainers throws `java.net.SocketException: Operation not permitted`, then `Could not find a valid Docker environment`; all methods fail at fixture start before PostgreSQL/assertion execution. This is **not** 8 passing or skipped tests. |
| `python3 -B /tmp/pa49-crfix2/validate.py` | 0 | Exact ordered identities unchanged; checked-in `ci_validation.source_inventory` 151/1360; IT 57/856; POM57; 2217 annotation lines; selected unit XML 22/22 zero failures/errors/skips; candidate blob pins and raw tracked scope pass. |
| Inline Python exact fix1-blob substitution comparison | 0 | Only the two authorized raw-pin replacements; every other fix1 byte preserved. |
| `mkdir -p /tmp/pa49-crfix2/reports`; `cp` the three selected XML reports there; `mvn -version` | 0 each | Preserve selected reports and independently record Java/Maven/runtime. Repeated `tail`/`rg`/XML parsing reconciles logs and class/method totals, exit 0. |
| Explicit-prefix `diff --stat`; `diff --` the four modified tracked paths; `status --short` | 0 each | Review bounded delta and unchanged branch; no staging. Existing checkout emits LF→CRLF warnings but commands do not normalize files. |
| Explicit-prefix `diff --check` (initial and final) | 0 each | No whitespace defects; final scope/static checks retained under the same evidence directory. |
| Explicit-prefix `diff --no-index --check /dev/null docs/gateflow/pa49-operations-trial-policy-write-code-review-fix-2.md` | 1 | No whitespace-error diagnostics; only the existing LF→CRLF warning. No-index reports the new-file difference with exit 1, not an exit-0 validation pass; `artifact-diff-check.log`. |

## Exact Inventory and Validation Limits

| Targeted source class | Unchanged source methods | Fresh result |
| --- | ---: | --- |
| `OperationsTrialPolicyCommandTests` | 12 | 12 executed, failures 0/errors 0/skips 0 |
| `OperationsTrialPolicyWriteWebTests` | 10 | 10 executed, failures 0/errors 0/skips 0 |
| `OperationsTrialPolicyDraftSchemaIT` | 8 | 8 setup errors, failures 0/skips 0; **database assertions NOT EXECUTED** |

All 263 Java test files retain their exact ordered entry `@Test` identities, including all unchanged methods in these three classes. There are **no new test methods/classes**. Static totals remain Surefire **151/1360**, Failsafe **57/856**, combined **208/2216**, annotation lines **2217**. The 57 exact POM includes equal the 57 IT source classes. CI workflow/helper/helper-tests/POM bytes are unchanged; no count/literal update or additional-path stop is needed. Source/CI/POM inventories are consequently unchanged, and the two fresh selected green XML identity sets equal their source sets.

The full checked-in source=CI=POM=XML runtime validator is **not run against mixed/stale full reports**: no inventory changed, only the selected 22 unit methods are freshly green, and the fresh schema report contains eight environment errors. No full 151/1360 or 57/856 execution/pass, Windows-native validation, packaged-JAR, contract, hosted gate, M1/M2 acceptance, production/live readiness or fresh independent review is claimed. Historical Controller green results in Control/fix1 are historical, not this dispatch's execution.

## Exact Authored Paths and Output Custody

| Allowed authored path | Final raw SHA256 (existing files) |
| --- | --- |
| `backend/src/test/java/com/onecall/archtests/container/OperationsTrialPolicyDraftSchemaIT.java` | `6136831b42d62445ddbb51aa966078b2cc784927b1aa2e3c752781819eb8e145` |
| `backend/src/test/java/com/onecall/core/entitlement_metering/internal/operationspolicy/OperationsTrialPolicyCommandTests.java` | `24d5de0a760645321e7d8e051eb6f824dab9746d90d181e93ebb5567aaa2bbcc` |
| `backend/src/test/java/com/onecall/archtests/OperationsTrialPolicyWriteWebTests.java` | `d2a6c87308a85e6dd5747916b31b5fc1b4bb87c167c9bdcc33dd1c19b5f45865` |
| `docs/gateflow/pa49-operations-trial-policy-write-code-review-fix-1.md` | `5c5ded73c43bc9023307127494428c24881b3254e3974fc905dc3a5296903821` |
| `docs/gateflow/pa49-operations-trial-policy-write-code-review-fix-2.md` | New artifact; intentionally no recursive self-pin |

The raw entry comparison proves exactly four existing tracked paths changed and **2,832 other tracked regular files are byte-identical**, including production, V001–V022, OpenAPI, POM, CI, plan/Control, fixtures outside the allowance, enforced test pins and unrelated historical evidence. This artifact is the sole new authored repository path. Maven output under ignored target/generated directories is validation output, not additional authored source scope.

## Residual Risks and Stop Point

- **Controller/runtime owner:** rerun the complete final `OperationsTrialPolicyDraftSchemaIT` on authorized PostgreSQL 16 (Windows-native if available), require 8/8 with zero failures/errors/skips, and retain the instrumented legacy matrix including both new branches. This dispatch proves compilation only for database assertions; it cannot certify zero attempted DML at runtime while fixture startup is blocked.
- **Controller/gate owner:** determine subsequent full-runtime/hosted evidence and independent re-review. Existing real-data census, noncanonical legacy remediation, NOT VALID/global-validation and operational/identity-provider risks remain with their existing owners; no production change or new remediation authority is introduced.
- **STOP before independent re-review.** Bounded source/evidence corrections are complete, with database verification explicitly environment-blocked. No staging, commit, push, branch creation/change, PR creation/change, merge, approval, ready marking, reviewer request, external comment, external mutation or downstream workflow occurs. No agents/reviewers are dispatched. Return the unstaged patch and this evidence to Controller without claiming acceptance.
