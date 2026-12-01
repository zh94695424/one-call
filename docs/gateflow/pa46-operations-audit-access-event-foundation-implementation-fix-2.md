# PA46-S1 implementation fix 2

- Task: `pa46-implementation-fix2-gpt-20261201-01`; date: 2026-12-01.
- Scope: one STUB clock expression in `MediaGatewayTransportIT.java`, plus this artifact. No production code or first-fix behavior changed; no commit, push, PR, external action, or review entry.

## Root cause and exact diff

The controller reports PostgreSQL 16.15/real-Docker results after fix 1: `OperationsLifecycleRoleLeastPrivilegeIT` 12/12 and `OperationsSubjectLifecycleIT` 24/24 passed; `MediaGatewayTransportIT` passed 5/8. Its remaining LOCKED/success 200-to-403 failures and unopened entered latch match the STUB service comparing a PostgreSQL-issued claim against host `Instant.now()`: a slightly ahead database timestamp is denied as not yet valid before state resolution/open.

The only Java change is at line 407, inside the STUB `MediaPlaybackService` anonymous clock:

```diff
-                    @Override public Instant instant() { assertThat(fixture.afterOpen).isFalse(); return Instant.now(); }
+                    @Override public Instant instant() { assertThat(fixture.afterOpen).isFalse(); return scenario.claim().issuedAt(); }
```

This follows `MediaPlaybackIT`'s claim-issued-at service-clock pattern, using the current scenario's original claim rather than the mutable verifier claim. Thus the deliberately expired verifier claim still expires relative to the original scenario instant. Construction initializes the scenario before the service; later scenarios are read through the existing volatile scenario field. REAL mode and fix 1 remain untouched. All assertions, verifier behavior, producer state, exact status expectations (including 200/403/416), no-read/no-write checks, five-second latch semantics, and scenario publication remain unchanged. No sleep, tolerance, retry, or latch waiver was added.

## Compilation and constraint checks

Exact local command (Temurin JDK 21.0.13, Maven 3.9.9):

```bash
JAVA_HOME=/opt/jdk21 /mnt/d/tools/maven/bin/mvn -o -Dmaven.repo.local=/mnt/d/tools/m2/repository -f backend/pom.xml -DskipTests test-compile
```

Result: exit 0, `BUILD SUCCESS`, 253 test sources compiled with release 21; finished `2026-12-01T14:14:30+08:00`. Existing deprecation/unchecked and annotation-processing notices remain. Log: `/tmp/pa46-fix2-compile.log`.

- The before/after Java comparison contains exactly the single expression replacement above; REAL mode and the first-fix additions are unchanged.
- `git --git-dir=/mnt/d/codex-call/.git/worktrees/codex-call28 --work-tree="$PWD" diff --check` exits 0 (line-ending notices only). Explicit metadata paths accommodate the existing Windows `.git` pointer without editing it.
- SHA-256 verification against the task-entry manifest passes for all 21 V001–V021 files, including pre-existing V021: `sha256sum -c /tmp/pa46-fix2-migrations-before.sha256`.
- Before/after tracked diffs excluding the transport file compare identically: SHA-256 `1d041df68ccc210b22d635e60cbc9865a8531f7ccd57b25d7322de547c6b425c`. Existing candidate edits are not reverted or expanded. The new artifact is untracked and outside that tracked-diff comparison.

## Proof limitations and controller command

`docker info` exits 1: `permission denied while trying to connect to the docker API at unix:///var/run/docker.sock` (log `/tmp/pa46-fix2-docker.log`). No container tests were rerun locally; compilation is not runtime proof. The controller's prior passes are supplied evidence, not post-fix-2 results.

Exact Windows controller rerun command, with working Docker and JDK 21:

```powershell
Set-Location 'C:\Users\Administrator\.codex\worktrees\pa46-operations-audit-access-event-foundation\codex-call'
$env:JAVA_HOME = 'D:\tools\jdk21'
$mvn = 'D:\tools\maven\bin\mvn.cmd'
& $mvn -o '-Dmaven.repo.local=D:\tools\m2\repository' -f backend/pom.xml -DskipTests test-compile
if ($LASTEXITCODE -ne 0) { throw 'Compilation failed' }
& $mvn -o '-Dmaven.repo.local=D:\tools\m2\repository' -f backend/pom.xml -Pcontainer-smoke -Dit.test=MediaGatewayTransportIT failsafe:integration-test failsafe:verify
if ($LASTEXITCODE -ne 0) { throw 'MediaGatewayTransportIT failed' }
```

Required result: 8 tests, zero failures/errors/skips, with the existing assertions intact. Residual risk: the deterministic scenario clock intentionally does not measure wall-clock passage during requests; the full HTTP, state, transfer, and latch behavior still needs the real-Docker controller rerun. No new runtime pass or gate approval is claimed.

**Final status: bounded test-only fix delivered; JDK21/Maven test compilation, diff check, and V001–V021 hash verification pass; runtime verification remains blocked locally by Docker permissions. Stop at fix 2.**
