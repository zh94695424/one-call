# PA49 Code-Review Fix 3 — Remove Misplaced Trace Assertion

## Dispatch and Scope

- Task: `pa49-code-review-fix3-gpt-20261205-0210`; December 5, 2026, Asia/Shanghai. Sole author; no delegation or independent review dispatch. Requested routing: GPT `gpt-6.1-sol` / high; local tools do not independently attest the serving model/tier.
- Worktree: `/mnt/c/Users/Administrator/.codex/worktrees/pa49-next-work-unit/codex-call`; branch `codex/pa49-next-work-unit`; entry/current HEAD and supplied review candidate: `bd6dda26216332c163d5652557fbba8cff0a037a`. Output is an unstaged working-tree delta, not a new commit or tested final Git SHA.
- Read the current fix2 patch/test and `docs/gateflow/pa49-operations-trial-policy-write-code-review-fix-2.md`. Its existing four tracked modifications and untracked fix2 artifact remain intact except for the single test-line correction below. Pre-existing untracked `.codex` and `.github/scripts/__pycache__/` are untouched.
- Fix3 changes only `backend/src/test/java/com/onecall/archtests/container/OperationsTrialPolicyDraftSchemaIT.java` and this new artifact. No production, migration, OpenAPI, other test, fix2 artifact, plan, Control or CI change.

## Exact Correction

In `legacyPseudoDraftSurvivesNotValidUpgradeButCannotBeRepaired`, remove only the `noMutation(statements)` call immediately following the successful publish/disable outcome assertions and immediately preceding construction of the failure matrix. A no-attempted-write assertion at that position incorrectly applies to the accumulated successful-command trace; it is not an independently reset failure trace. No replacement assertion or other test edit is introduced.

Preserved byte-for-byte:

- All successful publish/disable outcome assertions, including enabled state, revision and current enabled policy ID.
- Each failure-matrix call's independent `statements.clear()`, sanitized failure code/message, `noMutation(statements)`, full policy-row equality and exact audit/Outbox counts.
- The helper's nonempty-trace assertion and rejection of attempted INSERT/UPDATE/DELETE, `audit.append_fact` and `platform.outbox_append`; verification queries remain after that assertion.
- The noncanonical never-published replacement path, with matching revision and changed quota/duration; the isolated noncanonical-candidate publication path with no enabled published prior, its separate trace reset and baseline, sanitized failure, no-mutation and unchanged-row/fact checks.
- Every other fix2 assertion and every test method identity/count.

Raw-byte verification compares the entry test file against the final file after exactly one uniquely anchored line deletion. SHA256 checks also establish that the other 2,836 captured entry files (2,836 tracked files plus the untracked fix2 artifact, minus the one edited test) remain byte-identical. The new fix3 artifact is outside that entry inventory.

## Commands and Actual Results

Evidence directory: `/tmp/pa49-crfix3`. Linux Temurin Java 21.0.13, Maven 3.9.9, offline cached dependencies. Commands run from the worktree root with:

```sh
export JAVA_HOME=/opt/jdk21
export PATH=/opt/jdk21/bin:/opt/maven-3.9.9/bin:$PATH
```

Ordinary Linux Git discovery returns 128 because `.git` points to Windows-form `D:/codex-call/.git/worktrees/codex-call30`. Successful Git commands use the following explicit prefix without modifying Git metadata/configuration:

```sh
git --git-dir=/mnt/d/codex-call/.git/worktrees/codex-call30 --work-tree="$PWD"
```

| Command / invocation | Exit | Result |
| --- | ---: | --- |
| Explicit-prefix `rev-parse HEAD`; `symbolic-ref --short HEAD`; `status --short`; `ls-files -z` | 0 each | Confirm candidate, branch and pre-existing patch; capture tracked-file baseline. |
| `mvn -version` | 0 | Java/Maven versions recorded in `runtime.log`. |
| `mvn -o -B -ntp -f backend/pom.xml -DskipTests test-compile` | 0 | BUILD SUCCESS; javac compiles all 263 test source files, release 21; 49.214 seconds; finished `2026-12-05T02:05:17+08:00`; `compile.log`. |
| `mvn -o -B -ntp -f backend/pom.xml -DargLine=-javaagent:/root/.m2/repository/org/mockito/mockito-core/5.23.0/mockito-core-5.23.0.jar -Dtest=OperationsTrialPolicyCommandTests,OperationsTrialPolicyWriteWebTests test` | 0 | BUILD SUCCESS; 22 executed, failures 0/errors 0/skips 0; 18.267 seconds; finished `2026-12-05T02:05:54+08:00`; `targeted-unit.log`. Startup agent avoids dynamic attachment; no repository configuration change. |
| `docker info` | 1 | Permission denied connecting to Docker API at `unix:///var/run/docker.sock`; `docker.log`. No daemon/socket/permission changes. |
| `python3 -B /tmp/pa49-crfix3/validate.py` | 0 | Exact single-line deletion, all other captured file bytes preserved, all ordered source test identities/counts unchanged against both fix3 entry and saved fix2 entry; fresh selected Surefire XML matches the 22 source identities with zero failures/errors/skips; `validation.log`. |
| Explicit-prefix `diff --check` (before and after artifact creation) | 0 each | No whitespace defects; `diff-check.log`, `final-diff-check.log`. |
| Artifact raw-byte whitespace check | 0 | New artifact has final newline, no CR, trailing whitespace or conflict markers; new untracked artifact checked separately from tracked diff. |

The initial generic `java -version` probe selected an unusable Windows executable and reported WSL `UtilBindVsockAnyPort:309: socket failed 1`; all successful compilation/tests explicitly use the Linux Java above. Optional absent root `AGENTS.md` probe returned 2; no applicable nonempty repository instructions were found. These discovery failures are not test results.

## Source Identity Evidence

All 263 Java test files retain their exact ordered `@Test` identities against fix3 entry and the saved fix2 entry. The unchanged inventory is 151 unit/web source classes with 1,360 methods and 57 IT source classes with 856 methods (208 classes / 2,216 methods); source annotations are not claimed as executed tests.

| Targeted class | Unchanged source methods | Fresh execution |
| --- | ---: | --- |
| `OperationsTrialPolicyCommandTests` | 12 | 12 passed; zero failures/errors/skips |
| `OperationsTrialPolicyWriteWebTests` | 10 | 10 passed; zero failures/errors/skips |
| `OperationsTrialPolicyDraftSchemaIT` | 8 | Compiled only; PostgreSQL assertions not executed |

## Residual Risk and Stop Point

Docker is blocked in this child sandbox, so no schema IT or PostgreSQL execution is claimed or attempted in fix3. Fix2's earlier eight fixture-start errors are not passing tests and are not reused as fix3 runtime evidence. The corrected test still requires Controller execution on Windows-native PostgreSQL 16; compilation, byte preservation and unit/web passes cannot establish database runtime behavior.

STOP before Controller PostgreSQL verification and independent re-review. No staging, commit, push, branch change, PR creation/change, merge, approval, ready marking, reviewer request, external comment or other external mutation. No acceptance or gate completion is claimed. Return this bounded unstaged correction to Controller.
