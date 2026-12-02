# PA46-S1 implementation fix 3

- Task: `pa46-implementation-fix3-gpt-20261201-01`; date: 2026-12-01.
- Scope: `CustomerBusinessNumbersFixture.java` connection creation and this artifact only. Existing candidate changes, including the fixture's 21-migration assertion, are preserved. No production changes, commit, push, PR, external action, or review entry.

## Root cause

Controller evidence identifies a recurring Windows host ephemeral-port conflict while `DriverManager.getConnection` opens fixture admin connections: a nested `java.net.BindException` containing `Address already in use` (including the observed `getsockopt` suffix). The first PostgreSQL 16.15 full verify had 1304/1304 Surefire passes and 824/826 Failsafe passes, with two pre-assertion errors in `CustomerEvidenceIT`; an independent rerun passed 24/24. A second full verify again passed 1304/1304 Surefire tests but encountered the same connection conflict in `CustomerBusinessNumbersIT.inactiveMissingAndForeignOrganizationsOrMembershipsAreForbidden`. These are supplied controller observations, not local post-fix results.

## Exact task-local diff and classification

Add `import java.net.BindException;`. Replace only the two direct connection factories and add their private helpers:

```java
Connection admin() throws SQLException { return connect("fixture_admin"); }
Connection runtime() throws SQLException { return connect("pa27_customer"); }
private Connection connect(String username) throws SQLException {
    for (int attempt = 1; ; attempt++) {
        try {
            return DriverManager.getConnection(url, username, password);
        } catch (SQLException failure) {
            if (attempt >= 3 || !isAddressAlreadyInUse(failure)) throw failure;
            try {
                Thread.sleep(25L * attempt);
            } catch (InterruptedException interrupted) {
                Thread.currentThread().interrupt();
                failure.addSuppressed(interrupted);
                throw failure;
            }
        }
    }
}
private static boolean isAddressAlreadyInUse(SQLException failure) {
    for (Throwable cause = failure; cause != null; cause = cause.getCause()) {
        if (cause instanceof BindException && cause.getMessage() != null
                && cause.getMessage().contains("Address already in use")) return true;
    }
    return false;
}
```

- Maximum three total connection attempts, with only 25 ms then 50 ms requested backoff (75 ms total). No sleep after attempt three. Scheduler delays and existing driver connection durations are not newly time-bounded.
- Retry only a caught `SQLException` with the exact exception type/message predicate somewhere in its cause chain; no generic SQLState, top-level message, or OS-name matching. Authentication failures, refused connections, DNS failures, SQL/driver errors without that cause, and arbitrary exceptions are not retried. A different failure on a later attempt is immediately rethrown.
- Exhaustion rethrows the final original `SQLException`. Interrupted backoff restores the interrupt flag, attaches the interruption as suppressed, and rethrows that attempt's original `SQLException` without another connection attempt.
- URL, credentials, roles, caller ownership/closing, autocommit, driver timeouts, pooling, SQL, and all existing test assertions remain unchanged. No statement execution is retried; other connection paths are untouched.

## Compilation and constraint checks

JDK: Temurin 21.0.13; Maven: 3.9.9. Exact local compilation command:

```bash
JAVA_HOME=/opt/jdk21 /opt/maven-3.9.9/bin/mvn -o -Dmaven.repo.local=/mnt/d/tools/m2/repository -f backend/pom.xml -DskipTests test-compile
```

Result: exit 0, `BUILD SUCCESS`; 253 test sources compiled with release 21, finished `2026-12-01T16:12:10+08:00`. Existing annotation-processing, deprecation, and unchecked-operation notices remain. Compilation log: `/tmp/pa46-fix3-compile.log`.

- All 21 V001–V021 SHA-256 hashes match the task-entry manifest: `sha256sum -c /tmp/pa46-fix3-migrations-before.sha256`, including pre-existing untracked V021.
- Git commands use `git --git-dir=/mnt/d/codex-call/.git/worktrees/codex-call28 --work-tree="$PWD"` to accommodate the existing Windows `.git` pointer without modifying metadata.
- `git diff --check` with the explicit metadata/work-tree arguments exits 0 (existing line-ending notices only); the new untracked artifact is also checked using `git diff --no-index --check /dev/null docs/gateflow/pa46-operations-audit-access-event-foundation-implementation-fix-3.md`.
- Before/after tracked diffs excluding the two allowed paths compare identically (`cmp` exit 0), SHA-256 `20ae3d5e7238227f2f93b99ba33c7581eb6f051bba1ee106255dbd63877a9221`. No existing candidate edits are reverted or expanded outside scope.

## Proof limitations and controller rerun

`docker info` exits 1 with `permission denied while trying to connect to the docker API at unix:///var/run/docker.sock`; log: `/tmp/pa46-fix3-docker.log`. No container tests or live PostgreSQL race reproduction ran locally. Compilation is not runtime proof, and no post-fix full-verify pass is claimed.

Exact Windows-native controller commands with working Docker and JDK 21:

```powershell
Set-Location 'C:\Users\Administrator\.codex\worktrees\pa46-operations-audit-access-event-foundation\codex-call'
$env:JAVA_HOME = 'D:\tools\jdk21'
$mvn = 'D:\tools\maven\bin\mvn.cmd'
& $mvn -o '-Dmaven.repo.local=D:\tools\m2\repository' -f backend/pom.xml -DskipTests test-compile
if ($LASTEXITCODE -ne 0) { throw 'Compilation failed' }
& $mvn -o '-Dmaven.repo.local=D:\tools\m2\repository' -f backend/pom.xml -Pcontainer-smoke '-Dit.test=CustomerBusinessNumbersIT,CustomerEvidenceIT' failsafe:integration-test failsafe:verify
if ($LASTEXITCODE -ne 0) { throw 'Targeted fixture integration tests failed' }
& $mvn -o '-Dmaven.repo.local=D:\tools\m2\repository' -f backend/pom.xml -Pcontainer-smoke verify
if ($LASTEXITCODE -ne 0) { throw 'Full verify failed' }
```

Residual risks: a conflict persisting through all three attempts still fails visibly; message variants not containing the exact substring are deliberately not retried. The retry does not resolve host-wide port exhaustion or change other database connection paths. Windows-native targeted and full verification remain necessary; no gate approval is implied.

**Final status: bounded test-only fix 3 delivered; JDK21/Maven test compilation, whitespace checks, and all V001–V021 hash checks pass. Runtime verification is blocked locally by Docker permissions. Stop after this fix; no review or external action.**
