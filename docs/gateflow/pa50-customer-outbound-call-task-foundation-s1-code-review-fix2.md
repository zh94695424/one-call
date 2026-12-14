# PA50 S1 code re-review fix2 author evidence

Task: `pa50-s1-code-review-fix2-gpt61sol-20261210-11` (2026-12-10).

This is bounded fix-author evidence, not acceptance, approval or readiness. HEAD is `f98cacdb101f748a0da537eef859ea94e240b780`; reviewed prior checkpoint is `d7295eb3840ad53006dcbbd6f6d1f3622cb53837`; base is `ada65527ca89ba34cdd057c918bfa81212f22926`.

## Finding status

| Finding | Final author status | Evidence and limit |
| --- | --- | --- |
| A1: runtime identity/ACL negative evidence | Previously fixed; preserved by fix2 | Configuration source is unchanged; focused Surefire result is recorded below. No new A1 changes or acceptance claim. |
| A2 / B1: invalid stored-ID aliases with another readable safe task | Code evidence gap addressed; PostgreSQL 16 execution pending Controller | Each of the six stored-ID subcases now contains the readable safe task and the invalid stored row concurrently. Local IT startup is blocked by Docker. |

## Bounded change

Only the existing `readsOnlyExplicitCreatorWorkspaceTaskIncludingLegacyOpaqueId` method and fixture insertion helper were edited. No test/class/parameterized/dynamic identity was added or renamed.

Each V005-valid out-of-transport stored ID (`legacy task`, `legacy;task`, `legacy%task`, `旧任务`, `.`, `..`) coexists with `legacy-task-id` for the same creator, caller binding, caller HMAC and personal workspace. The safe task is CANCELLED with key `safe-legacy-key`; the invalid stored row is PENDING with `legacy-key`. Terminal status satisfies the live-caller partial uniqueness constraint, distinct keys satisfy creator/idempotency uniqueness, and existing terminal/time shape constraints remain intact. The helper overload only parameterizes the key and matching fingerprint; the existing helper still defaults to `legacy-key`.

Before invalid probes, the safe task must return its exact ID and CANCELLED projection. Every distinct raw, normalized alias, percent-encoded, URI-form-encoded and dot-encoded candidate must throw exactly `NOT_FOUND`, including `legacy%2Dtask-id` while the real safe task exists. The valid literal `legacy-task-id` is now a positive control rather than an invalid request. Returning any task/projection from a negative probe fails the exception assertion.

The existing snapshot helper captures every column of both rows (including revision, IDs, timestamps, ciphertext and idempotency/fingerprint fields), plus every Outbox row, as ordered full-row JSON. Snapshots bracket the initial safe read, every invalid request and every subsequent safe read. Each is compared with the original two-row baseline. The invalid stored ID is additionally checked as exact UTF-8 hex before probes and after each invalid request; complete snapshots protect the remaining row bytes/values against rewrite/backfill. Every probe also checks two rows, zero Outbox and zero cipher opens, and compares the safe task's full projection with its original projection.

## Validation

All commands ran in `/mnt/c/Users/Administrator/.codex/worktrees/post-pa49-next-work-unit/codex-call`; no directory change to `/mnt/d/codex-call` occurred. Git commands use `--git-dir=/mnt/d/codex-call/.git/worktrees/codex-call17 --work-tree="$PWD"`.

Initial compilation:

```bash
JAVA_HOME=/opt/jdk21 PATH=/opt/jdk21/bin:$PATH backend/mvnw -f backend/pom.xml -DskipTests test-compile
```

Log: `/tmp/pa50-fix2-test-compile.log`. BUILD SUCCESS; 274 test source files compiled with release 21. The final validation below recompiles the final source after adding explicit percent/dot aliases.

Final focused validation command:

```bash
JAVA_HOME=/opt/jdk21 PATH=/opt/jdk21/bin:$PATH backend/mvnw -f backend/pom.xml -Pcontainer-smoke -DskipTests=false -Dtest=CustomerOutboundCallTaskConfigurationTests,JooqOutboundCallTaskRepositoryTests -Dit.test=CustomerOutboundCallTasksIT -DargLine=-javaagent:/root/.m2/repository/org/mockito/mockito-core/5.23.0/mockito-core-5.23.0.jar verify
```

Log: `/tmp/pa50-fix2-final-verify.log`. An earlier run before the final alias additions is `/tmp/pa50-fix2-focused-verify.log`. Final result: exit 1 at Failsafe verify due to Docker class setup failure. All 274 test source files compiled successfully. Focused Surefire passed Configuration 6/6 and repository 4/4 (10 total, zero failures/errors/skips). Failsafe reports one class setup error, zero failures/skips; no IT body executed. Mockito is supplied as an explicit Java agent without repository build changes.

Docker CLI diagnostic (`docker info`, exit 1; `/tmp/pa50-fix2-docker-info.log`):

```text
permission denied while trying to connect to the docker API at unix:///var/run/docker.sock
```

Testcontainers startup diagnostic:

```text
Could not find a valid Docker environment. Please check configuration. Attempted configurations were:
DockerDesktopClientProviderStrategy: failed with exception NullPointerException (Cannot invoke "java.nio.file.Path.toString()" because the return value of "org.testcontainers.dockerclient.DockerDesktopClientProviderStrategy.getSocketPath()" is null)As no valid configuration was found, execution cannot continue.
java.lang.IllegalStateException: Could not find a valid Docker environment. Please see logs and check configuration
```

No IT method body executes when class setup fails; a one-error Failsafe class report is not eight executed IT methods. Controller must execute the final IT against PostgreSQL 16.

Ordered `@Test void` identities were compared with both HEAD and the prior reviewed checkpoint: IT remains eight and Configuration remains six, with exact names/order preserved. No inventory identity changed. Explicit-gitdir `git -c core.safecrlf=false diff --check` passed.

## Integrity and remaining limits

Only the two allowed test/helper paths and this new artifact belong to fix2. Production, Configuration test, README, POM, CI, migrations, OpenAPI, plan, Control, implementation evidence, existing fix artifacts and existing review artifacts are unchanged. The pre-existing untracked `.codex` entry was not opened, copied or modified. The two pre-existing untracked reviews `docs/reviews/code-review-20261210-092629.md` and `docs/reviews/code-review-20261210-092702.md` remain preserved; they were read for the supplied re-review context and were not edited. Integrity is supported by scoped writes and the final explicit-gitdir diff/status; no baseline byte hash of `.codex` was taken.

No production defect was found. The remaining material evidence limitation is unavailable local PostgreSQL execution; source compilation and focused unit results cannot establish the new database assertions at runtime. No staging, commit, push, PR, merge, approval, ready action, reviewer request or external comment was performed. Acceptance remains with Controller/reviewers.

## Fix2a validation (2026-12-10)

The repeated safe-task positive control now compares every stable `TaskView` field and intentionally omits dynamic `serverTime`; full database/Outbox snapshot checks and all alias `NOT_FOUND` assertions remain unchanged. `test-compile` and PostgreSQL 16 IT execution are pending this bounded fix; no IT pass is claimed. Controller should rerun the PostgreSQL 16 gate. No remote or review action was performed.
