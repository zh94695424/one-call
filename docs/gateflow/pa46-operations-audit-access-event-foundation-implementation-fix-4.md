# PA46-S1 implementation fix 4 — admission replay clock assertion

Task: `pa46-implementation-fix4-gpt-20261201-01` · Date: 2026-12-01.

## Root cause and scope

Controller-supplied Windows-native PostgreSQL 16.15 clean-verify evidence: Surefire passed 1304/1304; Failsafe passed 824/826, with the reported sole failing method `PublicShareAdmissionIT.lostResponseRetryReconstructsWithoutSecondAdmission`. Its 2-second policy assertion measured 2041ms against the strict 1..2000ms range. The expiry originates from PostgreSQL `clock_timestamp()` (`JooqShareAdmissionRepository.now()`), but the assertion subtracted host `Instant.now()`. Cross-clock skew can therefore produce a false upper-bound failure. These are supplied pre-fix results, not locally reproduced results.

Only the test fixture and this new artifact are changed by this task. Existing candidate edits, including the test's applied-migration count of 21, are preserved. No production code, migrations, contracts, configuration, or other documentation is edited.

## Exact task diff

In `backend/src/test/java/com/onecall/archtests/container/PublicShareAdmissionIT.java`, replace only the assertion's host-clock operand and add a five-line helper before `race`:

```diff
-            assertThat(Duration.between(Instant.now(),replay.mediaAuthorization().expiresAt()).toMillis()).isBetween(1L,seconds*1000L);
+            assertThat(Duration.between(databaseNow(),replay.mediaAuthorization().expiresAt()).toMillis()).isBetween(1L,seconds*1000L);
```

```java
    private static Instant databaseNow() throws SQLException {
        try(Connection connection=BASE.admin(); var statement=connection.prepareStatement("SELECT clock_timestamp()"); var rows=statement.executeQuery()) {
            rows.next(); return rows.getObject(1,OffsetDateTime.class).toInstant();
        }
    }
```

The helper reads the admission service's PostgreSQL clock domain through the existing `BASE.admin()` connection factory, converts the timestamp to `Instant`, and closes all JDBC resources. The bounds remain exactly `1L` and `seconds*1000L`; policies remain 2 and 45 seconds. All other assertions and behavior remain unchanged. No tolerance, sleep, retry, skip, or production change is introduced.

## Compilation and checks

Temurin JDK 21.0.13 / Maven 3.9.9:

```bash
JAVA_HOME=/opt/jdk21 /opt/maven-3.9.9/bin/mvn -o -Dmaven.repo.local=/mnt/d/tools/m2/repository -f backend/pom.xml -DskipTests test-compile
```

Exit 0, `BUILD SUCCESS`; 253 test sources compiled with release 21. Finished `2026-12-01T17:57:46+08:00`; log `/tmp/pa46-fix4-compile.log`. Annotation-processing, missing JAXB annotation enum, deprecation, and unchecked-operation notices appeared without failing compilation. Compilation does not execute tests.

- `sha256sum -c /tmp/pa46-fix4-migrations-before.sha256`: all 21 V001–V021 files match the task-entry SHA-256 manifest, including pre-existing untracked V021.
- `git diff --check`: exit 0. The new artifact is additionally checked with `git diff --no-index --check /dev/null docs/gateflow/pa46-operations-audit-access-event-foundation-implementation-fix-4.md`.
- Git uses `git --git-dir=/mnt/d/codex-call/.git/worktrees/codex-call28 --work-tree="$PWD"` to accommodate the existing Windows `.git` pointer without modifying metadata.
- Tracked diffs excluding the two allowed paths are byte-identical before/after (`cmp` exit 0), SHA-256 `7df884a96bef36bef4317cd687bb7e43caa30eb84d2b879a9828bd2889cef6a3`. Task-only fixture diff: `/tmp/pa46-fix4-fixture.diff`.

## Proof limitations and controller command

`docker info` exits 1: permission denied connecting to `unix:///var/run/docker.sock` (log `/tmp/pa46-fix4-docker.log`). No local container integration test or post-fix full verify is claimed.

Exact Windows PowerShell command sequence for the single failing method, with working Docker and JDK 21:

```powershell
Set-Location 'C:\Users\Administrator\.codex\worktrees\pa46-operations-audit-access-event-foundation\codex-call'
$env:JAVA_HOME = 'D:\tools\jdk21'
$mvn = 'D:\tools\maven\bin\mvn.cmd'
& $mvn -o '-Dmaven.repo.local=D:\tools\m2\repository' -f backend/pom.xml -DskipTests test-compile
if ($LASTEXITCODE -ne 0) { throw 'Compilation failed' }
& $mvn -o '-Dmaven.repo.local=D:\tools\m2\repository' -f backend/pom.xml -Pcontainer-smoke '-Dit.test=PublicShareAdmissionIT#lostResponseRetryReconstructsWithoutSecondAdmission' failsafe:integration-test failsafe:verify
if ($LASTEXITCODE -ne 0) { throw 'Targeted admission replay test failed' }
```

Residual risks: real elapsed time, including the additional admin connection/query, can still exhaust the 2-second lifetime and fail the intentionally strict lower bound; database clock adjustments or JDBC failures remain visible. This fix removes only the host/database clock-domain mismatch and does not guarantee runtime success without the controller rerun.

**Final status: bounded test-only fix 4 delivered; JDK21/Maven test compilation, whitespace checks, and V001–V021 hash checks pass. Runtime proof remains blocked locally by Docker permissions. No commit, push, PR, review, approval, or external action performed. Stop at this scope.**
