# PA50 S1 code review fix1 evidence

Task: `pa50-s1-code-review-fix1b-gpt61sol-20261210-10`
Date: 2026-12-10
Gate: PA50 S1 code review fix; bounded fix author evidence, no acceptance claim.
Worktree: `/mnt/c/Users/Administrator/.codex/worktrees/post-pa49-next-work-unit/codex-call`
Frozen reviewed commit: `d7295eb3840ad53006dcbbd6f6d1f3622cb53837`
Base: `ada65527ca89ba34cdd057c918bfa81212f22926`

## Accepted findings and final author status

| Finding | Status | Change and evidence |
| --- | --- | --- |
| A1, medium: configuration test lacked behavioral runtime identity/ACL negatives | Implemented; same-process behavioral validation passes; independent re-review pending | Expanded only `requiresExplicitOptInAndExternalQualifiedRuntimeCredentials`. Calls the real repository public `validateStartup()`, which invokes production `validateIdentity`, through a mock DataSource and jOOQ MockConnection. Thirty-two scenarios cover all eight subsets of the required SET roles (only exact-three succeeds), mismatched session/current identities, missing LOGIN, INHERIT or non-LOGIN credentials, direct/transitive extra SET reachability, direct/transitive ADMIN, direct ownership and SET-FALSE owner membership, Operations LOGIN and SET-FALSE Operations membership, each of the five elevated attributes on LOGIN and a reachable member, and direct object ACL. |
| A2, low: invalid requested IDs had no corresponding stored rows | Implemented; all tests compile; PostgreSQL execution blocked by agent Docker environment | Expanded only `readsOnlyExplicitCreatorWorkspaceTaskIncludingLegacyOpaqueId`. Each of `legacy task`, `legacy;task`, `legacy%task`, `旧任务`, `.`, and `..` is inserted by the existing admin helper in an isolated reset subcase. An admin SELECT asserts exact stored text. Exact requests, encoded candidates and safe fallback candidates must return NOT_FOUND. Full ordered JSON snapshots of every task column and every Outbox column must remain byte-for-byte equal after every request; one task, no Outbox, no cipher opens. Existing safe opaque-ID success and workspace concealment remain, with snapshot assertions added. |

A1 doubles return catalog result sets rather than mocking the validator. Assertions check SQL category, absence of noncatalog startup SQL, prepared ACL bindings, exact rejection stage/query count, sanitized startup exception with no cause, and connection closure. The good case reaches all five queries and succeeds. The bad cases must fail at the intended guard; an unrelated earlier failure cannot satisfy the stage assertion. Catalog roles, membership edges, SET reachability, owners and direct ACL result are independently represented so SET-FALSE membership remains traversable for ownership/Operations/ADMIN checks.

A2 reuses `insertLegacy`, `reset`, and `snapshot` without modifying the fixture. Each subcase uses a fresh row to obey existing live-caller and idempotency uniqueness constraints. Admin insertion exercises V005 storage constraints; no production, schema or transport behavior is changed.

## Changed paths

- `backend/src/test/java/com/onecall/archtests/CustomerOutboundCallTaskConfigurationTests.java`
- `backend/src/test/java/com/onecall/archtests/container/CustomerOutboundCallTasksIT.java`
- `docs/gateflow/pa50-customer-outbound-call-task-foundation-s1-code-review-fix1.md` (this artifact)

## Commands and results

All Maven commands used:

```bash
export JAVA_HOME=/opt/jdk21
export PATH="$JAVA_HOME/bin:/opt/maven-3.9.9/bin:$PATH"
```

1. Initial focused Surefire and all-test compilation:

```bash
mvn -f /mnt/c/Users/Administrator/.codex/worktrees/post-pa49-next-work-unit/codex-call/backend/pom.xml -Dtest=CustomerOutboundCallTaskConfigurationTests,JooqOutboundCallTaskRepositoryTests test
```

Log: `/tmp/pa50-fix1b-surefire.log`. All 274 test source files compiled using release 21. Test execution failed: 10 tests, 0 failures, 5 errors, 0 skipped. Both modified and unchanged tests encountered Mockito initialization failure: `It appears as if your JDK does not supply a working agent attachment mechanism.` Underlying error: `Could not self-attach to current VM using external process - set a property net.bytebuddy.agent.attacher.dump to dump the process output to a file at the specified location`.

2. Focused Surefire with locally available Mockito loaded explicitly at JVM startup:

```bash
mvn -f /mnt/c/Users/Administrator/.codex/worktrees/post-pa49-next-work-unit/codex-call/backend/pom.xml -Dtest=CustomerOutboundCallTaskConfigurationTests,JooqOutboundCallTaskRepositoryTests -DargLine=-javaagent:/root/.m2/repository/org/mockito/mockito-core/5.23.0/mockito-core-5.23.0.jar test
```

Log: `/tmp/pa50-fix1b-surefire-agent.log`. Exit 0, BUILD SUCCESS: 10 tests, 0 failures, 0 errors, 0 skipped. Configuration XML reports 6 tests and repository XML reports 4, both with zero failures/errors/skips. The command-only workaround changes no POM or repository configuration.

3. Focused PostgreSQL attempt:

```bash
mvn -f /mnt/c/Users/Administrator/.codex/worktrees/post-pa49-next-work-unit/codex-call/backend/pom.xml -Pcontainer-smoke -DskipTests=false -Dtest=CustomerOutboundCallTaskConfigurationTests,JooqOutboundCallTaskRepositoryTests -Dit.test=CustomerOutboundCallTasksIT -DargLine=-javaagent:/root/.m2/repository/org/mockito/mockito-core/5.23.0/mockito-core-5.23.0.jar verify
```

Log: `/tmp/pa50-fix1b-postgres.log`. Exit 1, BUILD FAILURE at Failsafe verify. The focused Surefire suite again passed all 10 tests. Failsafe XML reports one class setup error, zero failures/skips; no IT test body executed. Exact environment diagnostics:

```text
Could not find a valid Docker environment. Please check configuration. Attempted configurations were:
DockerDesktopClientProviderStrategy: failed with exception NullPointerException (Cannot invoke "java.nio.file.Path.toString()" because the return value of "org.testcontainers.dockerclient.DockerDesktopClientProviderStrategy.getSocketPath()" is null)As no valid configuration was found, execution cannot continue.
java.lang.IllegalStateException: Could not find a valid Docker environment. Please see logs and check configuration
```

Failure occurs in the shared container fixture at class startup before a PostgreSQL connection or any subcase. No PostgreSQL runtime result is claimed. Controller must independently run PostgreSQL 16 and re-review.

4. Inventory and integrity inspection used the explicit gitdir, never `git rev-parse --show-toplevel`:

```bash
git --git-dir=/mnt/d/codex-call/.git/worktrees/codex-call17 --work-tree="$PWD" rev-parse HEAD
git --git-dir=/mnt/d/codex-call/.git/worktrees/codex-call17 --work-tree="$PWD" show d7295eb3840ad53006dcbbd6f6d1f3622cb53837:backend/src/test/java/com/onecall/archtests/CustomerOutboundCallTaskConfigurationTests.java
git --git-dir=/mnt/d/codex-call/.git/worktrees/codex-call17 --work-tree="$PWD" show d7295eb3840ad53006dcbbd6f6d1f3622cb53837:backend/src/test/java/com/onecall/archtests/container/CustomerOutboundCallTasksIT.java
git --git-dir=/mnt/d/codex-call/.git/worktrees/codex-call17 --work-tree="$PWD" -c core.safecrlf=false diff --check
git --git-dir=/mnt/d/codex-call/.git/worktrees/codex-call17 --work-tree="$PWD" -c core.safecrlf=false diff --name-only
git --git-dir=/mnt/d/codex-call/.git/worktrees/codex-call17 --work-tree="$PWD" status --short
```

Source extraction of ordered `@Test void` identities against the frozen commit shows exact identity preservation: configuration **6 before / 6 after**, CustomerOutboundCallTasksIT **8 before / 8 after**. The requested eight configuration tests conflict with the frozen source and executed XML count of six. No test was added to manufacture that count. Repository tests retain four. Existing test classes and inventory files are unchanged; no new test class or @Test identity. Failsafe XML's one setup error is not evidence of eight executed methods.

Explicit tracked diff/check passes with no whitespace errors and changes only the two allowed test paths; this new artifact is untracked. HEAD remains the frozen reviewed commit. Production code, other tests, fixture, README, POM, CI, migrations, OpenAPI, plan, Control and implementation evidence remain unchanged.

## Residual risks and boundaries

- A1 proves Java guard behavior against supplied PostgreSQL-shaped catalog results. It does not prove PostgreSQL catalog semantics, ACL computation or the live provisioning environment.
- A2 compiled but did not execute against PostgreSQL here because Docker was unavailable. Snapshot and storage assertions require the Controller run.
- The configuration inventory discrepancy above remains explicit; test identities were preserved.
- `.codex` was not opened, copied, modified, deleted, staged or committed. The two untracked review artifacts `docs/reviews/code-review-20261210-090501.md` and `docs/reviews/code-review-20261210-090513.md` were not opened, copied, edited, deleted, staged or committed. They remain untracked. No review-content or byte-hash inspection was performed, respecting the instruction not to open them.
- No production defect was discovered. No staging, commit, push, PR, merge, approval, ready action, reviewer request, external comment or other remote action was performed. This artifact supplies author evidence only; acceptance remains with Controller.
