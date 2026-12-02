# PA46-S1 implementation fix 1 — focused fixture clock alignment

## Identity and boundary

- Task: `pa46-implementation-fix1-gpt-20261201-01`.
- Date: December 1, 2026 (runner timezone Asia/Shanghai).
- Provider/config: OpenAI, Codex CLI, requested GPT/high implementation-fix role; exact serving model identifier is not exposed to this run.
- Run directory: `/mnt/c/Users/Administrator/.codex/worktrees/pa46-operations-audit-access-event-foundation/codex-call`.
- Local validation: Linux Eclipse Temurin JDK 21.0.13 (`/opt/jdk21`), Maven 3.9.9 (`/mnt/d/tools/maven/bin/mvn`), offline dependency repository `/mnt/d/tools/m2/repository`.
- Windows JDK execution was attempted but blocked by WSL `UtilBindVsockAnyPort: socket failed 1`; the available Linux JDK was used instead.
- Only the four paths listed below are authored by this task. The candidate already contained unrelated modifications and untracked implementation files; those were preserved. No peer review artifacts were inspected and no external gate action was taken.

## Direct diagnosis and limits

The controller's supplied results are prior evidence, not results reproduced here: media 8 tests / 2 failures, lifecycle least privilege 12 / 3 failures, subject lifecycle 24 / 8 failures. Its CustomerSubjectClaimsIT result was 24/24; that class is untouched.

Direct source inspection establishes two different time domains:

1. `DefaultCustomerSubjectActivationService` obtains the accepted transition timestamp with `Instant.now()`. `JooqSubjectActivationRepository` persists that timestamp into the head and transition. `JooqOperationsLifecycleRepository.decisionTime` reads PostgreSQL `clock_timestamp()`, and `DefaultOperationsSubjectLifecycleService` rejects a decision time before `head.updatedAt()` with `SERVICE_UNAVAILABLE`. An accepted head ahead of the database clock therefore explains a first 503 followed by a later successful replay. Exact head/transition timestamp equality remains required. Reset creates a fresh host-timestamped acceptance before every method, and two methods create another accepted subject inside the test.
2. `MediaGatewayTransportIT.issue` previously created a separate real authority fixed at the scenario's database-derived issued time, while the application-configured real authority and playback service used host `Clock.systemUTC()`. The codec requires `issuedAt <= now < expiresAt`; a future database-issued credential can be rejected with 403 before range/object handling. The playback service also performs its own host-clock checks, so aligning only the verifier would be insufficient.

These are directly verified fixture clock-domain mismatches, consistent with the reported failures. Actual skew magnitude and live PostgreSQL rows could not be inspected here: `docker version` reports permission denied for `/var/run/docker.sock` (a symlink to `/var/run/dify.sock`), and all three targeted runs fail before container creation with `java.net.SocketException: Operation not permitted` / `Could not find a valid Docker environment`. No live-database root-cause confirmation or successful PostgreSQL assertion is claimed. No direct evidence of a PA46 production defect was obtained.

## Exact changed paths and behavior

- `backend/src/test/java/com/onecall/archtests/container/MediaGatewayTransportIT.java`: a REAL-mode-only static bean postprocessor injects a scenario-backed clock into the existing production-created `MediaPlaybackCredentialAuthority` and `MediaPlaybackService` beans before initialization. Reflection changes only their `clock` fields; verifier, state, evidence, reader and signing-key wiring remain production-wired. Credential issuance now uses that same application authority, not a second instance. A volatile scenario reference publishes scenario changes to HTTP threads. The FUTURE adversarial credential is relative to the same scenario time. Real signatures, production verification, one-authority identity assertions, byte/range behavior, snapshots and all denial/no-read assertions remain intact; STUB mode is unchanged.
- `backend/src/test/java/com/onecall/archtests/container/OperationsSubjectLifecycleFixture.java`: reset now asserts exactly one ACTIVE revision-2 head matching the customer ACTIVATION transition with exact timestamp equality, then polls the database until `clock_timestamp() >= updated_at`. The 15-second monotonic deadline fails with head/database/host timestamp diagnostics rather than waiving a bad fixture. The 1 ms polling interval is conditional convergence, not a fixed settling sleep. The helper performs SELECTs only and never retries an operation or rewrites a timestamp, head, transition, audit fact or outbox row.
- `backend/src/test/java/com/onecall/archtests/container/OperationsSubjectLifecycleIT.java`: invoke the same helper after each of the two extra accepted subjects, before snapshots/concurrent requests. Existing assertions are unchanged.
- `docs/gateflow/pa46-operations-audit-access-event-foundation-implementation-fix-1.md`: this new evidence artifact.

`OperationsLifecycleRoleLeastPrivilegeIT` benefits from the shared reset helper without any edit. `CustomerSubjectActivationFixture` and `CustomerSubjectClaimsIT` are not edited. No production Java, migration, OpenAPI, existing documentation/review artifact, POM, CI or private configuration was authored by this fix. Existing role assertions, lock ordering, exact counts/equality, replay semantics, atomicity and no-write checks are retained. The PA46 persistence implementation, PA45 wire/cursor/A2-null behavior, and V001–V021 are not changed.

## Executed validation

From the run directory, compilation was run before focused tests; a subsequent post-edit compilation also succeeded:

```bash
JAVA_HOME=/opt/jdk21 /mnt/d/tools/maven/bin/mvn -o -Dmaven.repo.local=/mnt/d/tools/m2/repository -f backend/pom.xml -DskipTests test-compile
```

Both compilation invocations exit 0 with BUILD SUCCESS. The post-edit run finishes at `2026-12-01T13:59:49+08:00`. Existing deprecation/unchecked warnings remain.

Each class was then run separately, sequentially, with these exact commands:

```bash
JAVA_HOME=/opt/jdk21 /mnt/d/tools/maven/bin/mvn -o -Dmaven.repo.local=/mnt/d/tools/m2/repository -f backend/pom.xml -Pcontainer-smoke -Dit.test=MediaGatewayTransportIT failsafe:integration-test failsafe:verify
JAVA_HOME=/opt/jdk21 /mnt/d/tools/maven/bin/mvn -o -Dmaven.repo.local=/mnt/d/tools/m2/repository -f backend/pom.xml -Pcontainer-smoke -Dit.test=OperationsLifecycleRoleLeastPrivilegeIT failsafe:integration-test failsafe:verify
JAVA_HOME=/opt/jdk21 /mnt/d/tools/maven/bin/mvn -o -Dmaven.repo.local=/mnt/d/tools/m2/repository -f backend/pom.xml -Pcontainer-smoke -Dit.test=OperationsSubjectLifecycleIT failsafe:integration-test failsafe:verify
```

| Class | Reported tests | Failures | Errors | Skipped | Exit | Interpretation |
| --- | ---: | ---: | ---: | ---: | ---: | --- |
| MediaGatewayTransportIT | 8 | 0 | 8 | 0 | 1 | Each method fails at container setup |
| OperationsLifecycleRoleLeastPrivilegeIT | 1 | 0 | 1 | 0 | 1 | BeforeAll startup failure, not 12 exercised tests |
| OperationsSubjectLifecycleIT | 1 | 0 | 1 | 0 | 1 | BeforeAll startup failure, not 24 exercised tests |

The runner cannot validate PostgreSQL 16 state, HTTP outcomes, real Spring clock injection at runtime, or lifecycle locks/atomicity. Logs are local at `/tmp/pa46-fix1/compile-before.log`, `/tmp/pa46-fix1/compile-after.log`, and `/tmp/pa46-fix1/<Class>.log`.

Diff review uses the actual worktree Git metadata because its `.git` file contains a Windows drive path that Linux Git cannot resolve directly:

```bash
git --git-dir=/mnt/d/codex-call/.git/worktrees/codex-call28 --work-tree="$PWD" diff --check -- backend/src/test/java/com/onecall/archtests/container/MediaGatewayTransportIT.java backend/src/test/java/com/onecall/archtests/container/OperationsSubjectLifecycleFixture.java backend/src/test/java/com/onecall/archtests/container/OperationsSubjectLifecycleIT.java docs/gateflow/pa46-operations-audit-access-event-foundation-implementation-fix-1.md
```

Result: exit 0; only Git line-ending conversion notices, no whitespace errors. The three Java diffs were inspected against pre-task copies and Git diffs. SHA-256 checks confirm V001–V021 are byte-for-byte unchanged from task entry. The tracked diff excluding the four authored paths has the identical before/after SHA-256 `f698f3d11a40e53fada525554180b5ca16e780d8df2ee1568fdbf240cf1b27d9`, confirming pre-existing tracked candidate edits are unchanged.

## Required controller rerun

Use the Windows controller with working Docker access. Run compilation first, then all three classes separately; do not treat setup errors as passes:

```powershell
Set-Location 'C:\Users\Administrator\.codex\worktrees\pa46-operations-audit-access-event-foundation\codex-call'
$env:JAVA_HOME = 'D:\tools\jdk21'
$mvn = 'D:\tools\maven\bin\mvn.cmd'
& $mvn -o '-Dmaven.repo.local=D:\tools\m2\repository' -f backend/pom.xml -DskipTests test-compile
if ($LASTEXITCODE -ne 0) { throw 'Compilation failed' }
& $mvn -o '-Dmaven.repo.local=D:\tools\m2\repository' -f backend/pom.xml -Pcontainer-smoke -Dit.test=MediaGatewayTransportIT failsafe:integration-test failsafe:verify
& $mvn -o '-Dmaven.repo.local=D:\tools\m2\repository' -f backend/pom.xml -Pcontainer-smoke -Dit.test=OperationsLifecycleRoleLeastPrivilegeIT failsafe:integration-test failsafe:verify
& $mvn -o '-Dmaven.repo.local=D:\tools\m2\repository' -f backend/pom.xml -Pcontainer-smoke -Dit.test=OperationsSubjectLifecycleIT failsafe:integration-test failsafe:verify
```

Required exercised totals are respectively 8, 12 and 24 tests, each with zero failures/errors/skips; capture each result separately.

## Residual risks and final status

- Clock skew greater than 15 seconds, or a database clock that does not converge, intentionally fails fixture setup with diagnostics. There is no unbounded wait, tolerance equality, status waiver, or operation retry.
- The test-only real-bean clock injection depends on the current production classes' private `clock` fields. Compilation succeeds, but real HTTP/Spring execution still requires the controller rerun.
- Host/database skew is inferred from direct code and supplied controller symptoms, not measured in this runner. If the controller still fails, inspect the reported head/database timestamps and request outcomes before considering any production change; this fix does not authorize expanding the write boundary.
- **Final status: bounded fixture fixes delivered; compilation passed; focused PostgreSQL validation blocked by Docker permissions. All remaining focused tests passed: NO, not established.** Phaseflow independently reruns validation and decides the gate. No commit, PR, reviewer routing or next-gate action is performed.
