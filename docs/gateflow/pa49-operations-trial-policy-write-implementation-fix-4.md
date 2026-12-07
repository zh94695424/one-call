# PA49 Implementation Fix 4 — Trigger Fingerprint Type Projection

## Task And Gate

- Task label: `pa49-trial-policy-write-implementation-fix4-gpt-20261204-01`.
- Work unit: `PA49-operations-trial-policy-write-foundation`.
- Date/runtime: 2026-12-04, Asia/Shanghai; Codex CLI / GPT, Linux/WSL Bash. Exact provider model identifier and reasoning tier are not independently exposed to this task; no inferred model claim is made.
- Worktree: `/mnt/c/Users/Administrator/.codex/worktrees/pa49-next-work-unit/codex-call`; branch verified as `codex/pa49-next-work-unit`.
- Authorization: implementation / bounded fix 4 only, following the active PA49 Control checkpoint, cumulative plan and implementation fix-3 evidence. This is not code review, plan acceptance, M1/M2 acceptance or production readiness.

## Exact Changed Paths

1. `backend/src/test/java/com/onecall/archtests/container/OperationsTrialPolicyDraftSchemaIT.java`
2. `docs/gateflow/pa49-operations-trial-policy-write-implementation-fix-4.md` (new)

The test already existed as an untracked PA49 implementation file at entry. The broad existing tracked/untracked implementation delta is not attributed to this task. This task changes one SQL projection in that file and adds this artifact; it does not reconcile or modify any other dirty implementation file.

## Failure Evidence And Correction

The accessible Controller report at `backend/target/failsafe-reports/com.onecall.archtests.container.OperationsTrialPolicyDraftSchemaIT.txt` recorded 8 tests, 0 failures, 1 error, 0 skips. The error was in `transactionalDdlFailureRollsBackSchemaGuardAndAllGrants`, reached through `trigger()` at line 28:

```text
ERROR: operator is not unique: text || "char"
Could not choose a best candidate operator. You might need to add explicit type casts.
```

That original report was copied before validation to `/tmp/pa49-implementation-fix4/controller-failsafe-before.txt`. Control records the wider Controller selection as 29 passes / 1 error across 30 methods; that is prior Controller evidence, not a run performed by this task.

Only this projection changes:

```sql
-- Before
pg_get_triggerdef(oid)||'|'||tgtype||'|'||tgenabled
-- After
pg_get_triggerdef(oid)||'|'||tgtype::integer::text||'|'||tgenabled::text
```

`tgtype::integer::text` projects the numeric trigger event mask as text; `tgenabled::text` explicitly projects the catalog's internal `"char"` enabled state as text. Both metadata operands therefore have explicit text types before pipe concatenation, removing the reported overloaded-operator ambiguity without altering trigger behavior or the observation's fields.

Byte-for-byte replacement validation proves every other byte of the test is unchanged. In particular, `pg_get_triggerdef(oid)`, exact relation/name predicates, `NOT tgisinternal`, before/after trigger equality, ACL and append-ACL restoration, guard function-definition equality, constraint count 0 after rollback, deliberate division-by-zero failure and explicit transaction rollback remain intact. The independent binding assertions still require event mask 27, enabled state O and the same function/owner/search path. No assertion, method or class is removed, renamed or weakened; the test remains a PostgreSQL integration test, not a source-only substitute.

## Commands Actually Run And Outcomes

Evidence directory: `/tmp/pa49-implementation-fix4/` (local, not committed).

### Windows And Database Availability

Both exact Windows launches below were attempted from the repository root:

```bash
/mnt/c/WINDOWS/system32/cmd.exe /d /s /c 'cd /d C:\Users\Administrator\.codex\worktrees\pa49-next-work-unit\codex-call\backend && mvnw.cmd -B -ntp -Dtest=TrialPolicyWriteSemanticsTests,OperationsTrialPolicyCommandTests,TrialPolicyWriteRequestBinderTests,OperationsTrialPolicyWriteWebTests,OperationsTrialPolicyWriteConfigurationTests,OperationsTrialPolicyWriteBoundaryTests test'
/mnt/c/WINDOWS/system32/cmd.exe /d /s /c 'cd /d C:\Users\Administrator\.codex\worktrees\pa49-next-work-unit\codex-call\backend && mvnw.cmd -B -ntp -Pcontainer-smoke -Dit.test=OperationsTrialPolicyDraftSchemaIT,OperationsTrialPolicyWriteLifecycleIT,OperationsTrialPolicyWriteRoleLeastPrivilegeIT verify'
docker info
command -v psql postgres initdb pg_ctl
```

- Windows focused56 and container30 launches each exit 1 before Maven starts: `WSL ... UtilBindVsockAnyPort:309: socket failed 1`. Logs: `windows-focused56.log`, `windows-container30.log`. Neither is a Windows test result or pass.
- `docker info` exits 1: permission denied connecting to the Docker API at `unix:///var/run/docker.sock`. Log: `docker-info.log`. No socket, permission or Docker configuration is changed.
- PostgreSQL executable discovery exits 1 with no tools found on PATH (`postgresql-tools.log`); no independent local PostgreSQL server execution is available through those tools.

### Linux Focused56 And Compilation

```bash
export JAVA_HOME=/opt/jdk21
export PATH=/opt/jdk21/bin:/opt/maven-3.9.9/bin:$PATH
java -version
mvn -version
mvn -o -B -ntp -f backend/pom.xml \
  -DargLine=-javaagent:/root/.m2/repository/org/mockito/mockito-core/5.23.0/mockito-core-5.23.0.jar \
  -Dtest=TrialPolicyWriteSemanticsTests,OperationsTrialPolicyCommandTests,TrialPolicyWriteRequestBinderTests,OperationsTrialPolicyWriteWebTests,OperationsTrialPolicyWriteConfigurationTests,OperationsTrialPolicyWriteBoundaryTests test
```

Result: exit 0 / `BUILD SUCCESS`, **56 tests, 0 failures, 0 errors, 0 skips**, finished `2026-12-04T12:56:24+08:00` (1:26). XML was independently reconciled for exactly six selected suites/56 tests and copied to `focused-reports/`; summary: `focused-summary.json`; console: `linux-focused56.log`. Maven recompiled 263 test sources, including the changed integration-test class. Runtime: Temurin `21.0.13+9-LTS`, Maven `3.9.9`; version logs are retained. Offline cached dependencies and the existing Mockito startup agent are command-line environment accommodations, not repository/POM changes. This is Linux unit/compilation evidence, not PostgreSQL execution or Windows validation.

### Direct Rollback Integration-Test Attempt

With the same Linux JAVA_HOME/PATH:

```bash
mvn -o -B -ntp -f backend/pom.xml -Pcontainer-smoke \
  '-Dit.test=OperationsTrialPolicyDraftSchemaIT#transactionalDdlFailureRollsBackSchemaGuardAndAllGrants' \
  failsafe:integration-test failsafe:verify
```

Result: exit 1 / `BUILD FAILURE`, **1 test, 0 failures, 1 error, 0 skips**, finished `2026-12-04T12:56:42+08:00`. Testcontainers fails in `start()` with `Could not find a valid Docker environment`; the PostgreSQL query and rollback assertions are not reached. Logs: `linux-rollback-it.log`, copied `linux-rollback-it-report.txt`. This direct attempt does not execute preceding full Surefire/package lifecycle phases and is not represented as the full 30-method container-smoke gate. It overwrites the generated schema IT report; the original Controller failure evidence remains preserved separately.

### Static Custody And Diff Checks

- Entry `git status --short` failed because `.git` points at the Windows path `D:/codex-call/.git/worktrees/codex-call30`. Read-only commands thereafter use `git --git-dir=/mnt/d/codex-call/.git/worktrees/codex-call30 --work-tree="$PWD"`; no gitdir/config repair is made. `symbolic-ref --short HEAD` verifies the expected branch. Entry/final status and binary tracked diffs are saved; tracked diff bytes remain identical because both task paths are untracked at this checkpoint.
- An entry Python SHA256 snapshot of repository files, excluding `.git`, private `.codex`, generated `target` and `node_modules`, provides the task-specific custody baseline independently of the pre-existing dirty implementation. The final command `python3 /tmp/pa49-implementation-fix4/check-scope.py` verifies exactly the two listed task paths differ and all protected hashes remain unchanged; results are saved in `final-scope.json`.
- Python exact-byte replacement validation verifies there is exactly one original projection and that the final test equals the entry test with only the specified casts inserted. `projection-custody.json` records entry SHA256 `39ef925290c380b3068bca690acc1faaf34211af55a60f637213ea0a41b630f2` and final SHA256 `48971869a63f8ee1e46b157a2b5f2f5fc0e9c374f4cfa8e45438bfa3d8ae702a`. The same validation reconciles unchanged schema8/lifecycle14/role8 = 30 test methods; the exact diff is `task-only-test.diff`.
- `git ... diff --no-index --check /tmp/pa49-implementation-fix4/OperationsTrialPolicyDraftSchemaIT.java.before backend/src/test/java/com/onecall/archtests/container/OperationsTrialPolicyDraftSchemaIT.java` and the equivalent new-artifact check against `/dev/null` each exit 1 for differing no-index inputs, with no whitespace-error diagnostics (not exit-0 test passes). A repeat of the test-file check with `-c core.autocrlf=false` also exits 1 with empty diagnostics. Neither task file introduces whitespace errors; existing checkout LF/CRLF warnings are not source changes. `cmp entry.diff final.diff` exits 0, confirming identical tracked baseline diffs; status comparison exits 1 showing only the newly added artifact, since the test was already untracked.

## Custody, Residual Risks And Completion

- V001–V022, production sources, all other tests, build/POM/CI/OpenAPI, plan, prior fix artifacts, cumulative implementation report and Control remain untouched by this task. The final hash check independently verifies all 22 migration files plus plan, Control and fix-3. No trigger DDL, ACL, publisher invariant, constraint or transaction behavior is changed.
- Residual validation risk: the corrected SQL has not executed against PostgreSQL in this runtime. The Controller must independently rerun Windows focused56 and the identical three-class 30-method container-smoke selection with zero failures/errors/skips. Linux focused56 and exact-byte/source-count checks cannot substitute for that database evidence. Broader existing implementation/full-runtime obligations remain with Controller; none is claimed complete here.
- Completion status: the bounded source correction and evidence artifact are complete; database and Windows validation remain environment-blocked. No readiness, M1/M2 success, code-review acceptance, production/live capability or tested implementation SHA is asserted.
- Stop boundary honored: no stage, commit, push, branch/PR creation, merge, approval, mark-ready, reviewer request, external comment, issue change, code review or agent dispatch. Stop after this fix and artifact, within implementation / bounded fix 4.
