# PA49 Implementation Fix 5 — Bounded Current-Chain And Fixture Corrections

## Task, Runtime And Boundary

- Task label: `pa49-trial-policy-write-implementation-fix5-gpt-20261204-01`.
- Work unit: `PA49-operations-trial-policy-write-foundation`; gate: implementation / bounded fix 5 only.
- Date/runtime: 2026-12-04, Asia/Shanghai; OpenAI GPT through Codex CLI, Bash on Linux/WSL. Exact serving model/tier is not independently attested. Java: Temurin `21.0.13+9-LTS`; Maven: `3.9.9`; Linux reports `6.18.33.2-microsoft-standard-WSL2`.
- Worktree: `/mnt/c/Users/Administrator/.codex/worktrees/pa49-next-work-unit/codex-call`; read-only Git checks verify branch `codex/pa49-next-work-unit` and input HEAD `99c5ceda9f37a886f67e5d956f99c30e2b972f2d`. This HEAD is custody, not a clean or tested implementation SHA.
- Binding inputs: the complete active PA49 Control checkpoint, cumulative plan's exact-path/latest-chain rules, implementation fix-3/fix-4 artifacts, accessible Failsafe summary and all six failing XML reports. Existing dirty PA49 implementation is preserved, not attributed to this task.
- Evidence directory: `/tmp/pa49-implementation-fix5/` (local only).

## Exact Changed Paths

1. `backend/src/test/java/com/onecall/archtests/container/CustomerCatalogOfferReadPrivilegesIT.java`
2. `backend/src/test/java/com/onecall/archtests/container/CustomerOrderReadPrivilegesIT.java`
3. `backend/src/test/java/com/onecall/archtests/container/DatabaseRuntimeAclRbacHardeningIT.java`
4. `backend/src/test/java/com/onecall/archtests/container/OperationsIvrSessionReadsIT.java`
5. `backend/src/test/java/com/onecall/archtests/container/OperationsTrialPoliciesReadIT.java`
6. `backend/src/test/java/com/onecall/archtests/container/CustomerSubjectClaimFixture.java`
7. `docs/gateflow/pa49-operations-trial-policy-write-implementation-fix-5.md` (new)

No other final repository input differs from the entry byte snapshot. Generated Maven outputs are not source changes; see the explicit generated-file custody note below.

## Failure Evidence And Decisions

Controller reports Windows-native `-Pcontainer-smoke clean verify`: Surefire 151 suites / 1360 tests passed; Failsafe 57 suites / 856 tests, 11 failures, 1 error, 0 skips. This is Controller evidence, not a command run by this task. The accessible entry `failsafe-summary.xml` has already been overwritten by the focused claim rerun: completed 1, errors 1, failures 0, skipped 0. Likewise the accessible `CustomerSubjectClaimsIT` XML contains only the reproduced claim method, not its original full-suite census. These differing scopes are retained, not presented as a fresh aggregate reconciliation. Entry copies of the summary and all six failing XML reports are in `controller-reports/`, before this task's Failsafe execution overwrote generated reports.

| Exact failing owner/method | Finding and bounded correction |
| --- | --- |
| `CustomerCatalogOfferReadPrivilegesIT.pa25ApplyAndCheckRequireNineteenHistoryAndExact432Oracle` and `allSevenLoginsTwelveMembershipEdgesAndCredentialsRemainUnchanged` | Both observed 3 rather than expected 2 latest executions after target019. Change only these two expectations to 3 for V020+V021+V022. Historical target019 one-step upgrade, 432 oracle, topology, credentials and method identities remain exact. |
| `CustomerOrderReadPrivilegesIT.customerRoleCanReadOnlyApprovedColumns`, `freshAndV019UpgradeReachTwentyOneMigrationsAnd450Tuples`, `v020HasOnlyExactSeventeenTupleDelta`, `localRoleIsVerifiedAndRestoredAfterCommitRollbackAndReuse` | Shared `upgrade()` observed 3 rather than 2. Advance only that helper's latest count to 3. |
| `CustomerOrderReadPrivilegesIT.v021HasOnlyExactOneTupleDelta` | Target020 to current observed 2 rather than 1 because V021 and V022 both apply. Change only that latest execution count to 2; retain exact one-tuple V021 ACL delta, history22 checks and historical V020 step. |
| `DatabaseRuntimeAclRbacHardeningIT.v014UpgradesFrozenPrefixAndMatchesIndependentAclOracle` and `v014ReplaysWithoutChangingAclsMembershipsOrBusinessObjects` | Both target014-to-current counts observed 8 rather than 7. Change only those counts to 8. V014 one-step execution, independent ACL oracle, exact before/after observations and replay no-op semantics remain intact. |
| `OperationsIvrSessionReadsIT.postgres16UsesExactlyFrozenEighteenMigrations` | Current PA25 expected the superseded pin. Advance only the latest PA25 and V022 pins plus their aggregate, as detailed below. All predecessor layers and tamper checks remain byte-identical. |
| `OperationsTrialPoliciesReadIT.rejectedRoutesAndMethodsReturnGeneric404WithoutBusinessPorts` | Canonical unauthenticated POST observed the accepted 401 instead of stale unsupported 404. Remove POST only when the loop path equals BASE; retain POST on every alias and all PUT/PATCH/DELETE cases. Add explicit canonical POST assertions through the existing `problem` helper: 401, `UNAUTHENTICATED`, `application/problem+json`, exact five-member problem shape, no-store, valid trace UUID and no cookies, plus `WWW-Authenticate: Bearer` and no ERROR dispatch. Existing zero business/employee SQL counter encloses this request too. |
| `CustomerSubjectClaimsIT.clearedRiskReevaluatesAndReplaysFirstStoredOutcome` | Entry report reproduces `ck_risk_cleared_after_observed`: DB observation `2026-12-04 14:32:26.195601+08` was later than JVM clear time `2026-12-04 14:32:26.134183+08`. Only fixture `risk(...)` changes: explicitly insert `observed_at=clock_timestamp()` and use `CASE WHEN ?='CLEARED' THEN clock_timestamp() ELSE NULL END` for clear time. Pass state, not a JVM timestamp. On conflict update state and both timestamps together from the same excluded DB-time row, retaining revision+1, advisory lock and transaction. OPEN still has NULL clear time; no constraint or production behavior changes. |

### Route Contract Source

`OperationsTrialPolicyReadWebTests.rejectedRoutesAndMethodsNeverAuthenticateOrResolvePolicyPorts` already asserts canonical POST401/Bearer and no policy/DSL interactions. `OperationsBoundaryFilter` explicitly accepts the canonical create POST, authenticates before binding, and writes authentication failure through the existing Operations problem writer. The writer maps `UNAUTHENTICATED` to 401 and title `Authentication required`, with `about:blank`, the existing problem fields and bearer challenge. `NOT_FOUND` is therefore not the correct canonical unauthenticated POST code. These production and unit-test files were inspected only, not edited. All alias/malformed paths remain 404 before authentication/business resolution; no authenticated write or business-port invocation is introduced by this unauthenticated test request.

### Independently Recomputed Binary Map

- Retain the full 29-entry predecessor map and digest `e15e332343d9126a5230f482a9116516bae34035eee2a4b0fb38b61d631d7498`.
- Latest PA25 LF pin only: `1cf0b8a492171930293aa39f25dd6e10911a03478fcba4ea485696dbfe36dd16` → `e0588c5cf43457330bd5e6d891687e4c9378eeb2311c59f8013d5652df2abeee`.
- Current V022 pin only: `423595eff84aaa09c81fe4dc5f446e51931d4b80edddc90a688e6f3db2f86302` → `f010637041abf605e86a3c7ce992fec38f80959b6e53226cccb6a18197791904`.
- Current aggregate only: `b3250258efe538835eda544a92fd77c3162c2ad94535506fead8c8b8d0a81e00` → `ee17e71e458d1773354ff5d5c4af1052302ae17fd5d7609589ecb7e88d8589b9`.
- Independent Python reconstruction uses the existing frozen LF pins and ordered current overrides; sort by unsigned UTF-8 path bytes, append path bytes, NUL, decoded raw digest bytes and decoded LF digest bytes for each entry, then SHA256. It reproduces the old 30-entry aggregate before the two pin changes, the unchanged 29-entry predecessor at its actual snapshot point, and the new 30-entry aggregate afterward. Actual current PA25/V022 LF bytes independently match their pins. This is not a disk-wide hash refresh.
- The equivalent architecture test independently contains these same correct latest pins/aggregate and is unchanged. Current map size30, current migration count22, V001–V018 historical filtering, docs14/docs15 prefix/suffix checks, complete temp LF/CRLF copies, serialization negatives and every tamper proof remain unchanged. Exact source-transformation comparison proves there are no other IVR-test changes.

## Validation Commands And Results

Runtime setup used for Maven commands:

```bash
export JAVA_HOME=/opt/jdk21
export PATH=/opt/jdk21/bin:/opt/maven-3.9.9/bin:$PATH
java -version
mvn -version
```

Offline cached dependencies and the existing Mockito Java agent are command-line environment accommodations only; no POM, dependency or configuration change.

### Full Linux Surefire And Compilation

```bash
mvn -o -B -ntp -f backend/pom.xml \
  -DargLine=-javaagent:/root/.m2/repository/org/mockito/mockito-core/5.23.0/mockito-core-5.23.0.jar test
```

The command successfully recompiles all 368 production sources and 263 test sources, including all six changed Java files. Overall result: exit1 / BUILD FAILURE, finished `2026-12-04T14:42:57+08:00`, duration5:23. Independent XML reconciliation confirms 151 suites / 1360 tests, 0 failures, 82 errors, 0 skips (1278 passes). Of the82 errors,20 have root cause `java.net.SocketException: Operation not permitted` while Tomcat opens a server socket;62 are repeated ApplicationContext failure-threshold errors from those startup failures. This is sandbox socket denial, not a full-suite pass; unrelated tests and production code were not changed to bypass it.

The original PA49 focused56 all pass within this run, as do `OperationsTrialPolicyReadWebTests`6, the equivalent `OperationsIvrSessionReadBoundaryTests`8, and the latest-chain catalog-offer/draft/version guards8 each. Console: `linux-surefire.log`; all151 copied XML reports and independently reconciled summary: `linux-surefire-reports/`. These copies precede the focused rerun, so the full-run failure evidence remains intact.

An additional socket-free focused selection is run with the same setup and agent:

```bash
mvn -o -B -ntp -f backend/pom.xml \
  -DargLine=-javaagent:/root/.m2/repository/org/mockito/mockito-core/5.23.0/mockito-core-5.23.0.jar \
  -Dtest=TrialPolicyWriteSemanticsTests,OperationsTrialPolicyCommandTests,TrialPolicyWriteRequestBinderTests,OperationsTrialPolicyWriteWebTests,OperationsTrialPolicyWriteConfigurationTests,OperationsTrialPolicyWriteBoundaryTests,OperationsTrialPolicyReadWebTests,OperationsIvrSessionReadBoundaryTests test
```

This is the existing focused56 plus read-web6 and IVR-boundary8, not new or renamed test methods. Result: exit0 / BUILD SUCCESS, eight selected suites /70 tests,0 failures,0 errors,0 skips; finished `2026-12-04T14:44:41+08:00`, duration35.131s. Console: `linux-focused70.log`; copied exact eight XML reports and independent summary: `linux-focused70-reports/`. This successful unit/MockMvc/architecture selection does not require real server sockets or PostgreSQL and does not erase the separate full-run startup errors.

### Six Affected PostgreSQL Suites

```bash
docker info
command -v psql postgres pg_ctl
mvn -o -B -ntp -f backend/pom.xml -Pcontainer-smoke \
  -Dit.test=CustomerCatalogOfferReadPrivilegesIT,CustomerOrderReadPrivilegesIT,DatabaseRuntimeAclRbacHardeningIT,OperationsIvrSessionReadsIT,OperationsTrialPoliciesReadIT,CustomerSubjectClaimsIT \
  failsafe:integration-test failsafe:verify
```

- `docker info`: exit1, permission denied connecting to `unix:///var/run/docker.sock`; `docker-info.log`. No socket/permission/configuration changes or escalation attempted. PostgreSQL tool discovery finds no executable on PATH.
- Direct affected-suite attempt: exit1 / BUILD FAILURE, finished `2026-12-04T14:41:05+08:00`, duration5.912s. Failsafe reports 42 tests, 0 failures, 42 errors, 0 skips. All errors occur during fixture startup because Testcontainers cannot find a valid Docker environment, followed by its cached failure. No PostgreSQL assertion is reached; this is neither a PostgreSQL pass nor 42 behavioral regressions. Per-suite startup counts: catalog16, order11, hardening12, IVR1, policy-read1, claims1. These startup counts do not replace source method counts.
- Console: `linux-affected-its.log`; copied XML/summary: `linux-affected-reports/`. Direct plugin goals intentionally do not rerun the preceding full lifecycle. No Windows test run, full clean verify or PA49 container30 pass is claimed by this task.

### Task Custody

- Initial ordinary `git status --short` cannot resolve the Windows-form `.git` pointer. Read-only Git commands instead use `git --git-dir=/mnt/d/codex-call/.git/worktrees/codex-call30 --work-tree="$PWD"`; no metadata repair, index write or config change. Entry/final status evidence distinguishes this task from pre-existing dirty files.
- Entry SHA256 snapshot covers 2,833 repository input files, excluding `.git`, private `.codex`, generated `target` trees and `node_modules`. `python3 /tmp/pa49-implementation-fix5/check-custody.py` compares every input hash and added/deleted path, verifies all22 migration hashes, preserves exact ordered method identity lists, verifies the three-change IVR source transform, and independently recomputes predecessor/current map digests. `custody-results.json` and `custody-check.log` retain the result. `task-only-tests.diff` isolates this task's six Java deltas from the pre-existing implementation.
- Maven compilation transiently regenerated ignored root `build/generated-spring-modulith/javadoc.json`, an environment side effect outside the allowed final delta. It was restored byte-for-byte using an independently hash-matched pre-existing local copy; entry/final SHA256 `1ecdbab69d44df83b514765cf309e503971b296026a45b5ae636fa497914f817`. It is not retained as a task change. Final custody checks include this file, rather than silently excluding all build output.
- Exact before/after transform checks additionally verify that the three migration-count classes change only the authorized six expectations. No historical counts, ACL equality, provenance, credentials, topology, no-op replay, domain assertion, test identity or test count is weakened. Changed IT method counts remain catalog16/order11/hardening12/IVR24/policy-read6; fixture has no test methods. Untouched `CustomerSubjectClaimsIT` remains24 methods.
- Task-only `git -c core.autocrlf=false diff --no-index --check` comparisons for all six entry/source pairs and the new artifact against `/dev/null` run from `/tmp` to avoid the broken Windows-form gitdir. Each exits1 because inputs differ, with no whitespace diagnostics; this is not represented as exit0. Results: `whitespace-results.json`. Final byte custody verifies exactly the seven allowed paths differ, with 2,834 output input-files versus2,833 at entry (one new artifact).
- V001–V022, production source bytes, all other tests including the equivalent architecture test and claim IT, Control, plan, all prior fix artifacts, cumulative implementation/M1 evidence, provisioning, OpenAPI, build configuration and project contracts are unchanged at completion.

## Completion And Residual Risk

The bounded source corrections and this artifact are complete. PostgreSQL execution remains blocked by this runtime's unavailable Docker access, and full Linux Surefire is additionally blocked by sandbox server-socket denial. Controller must independently rerun the six affected Windows suites, the PA49 three-class30-method lock and full Windows-native `clean verify`. In particular, the fixture's actual insert/upsert and the expanded real-HTTP route method still need that database-backed evidence. Linux compilation, static custody and unit/architecture results cannot substitute for it.

Stop at implementation / bounded fix5. No staging, commit, push, branch/PR creation, merge, approval, mark-ready, reviewer request, external comment, issue mutation, code-review entry or agent dispatch. No readiness, M1/M2 acceptance, live capability or tested implementation SHA is asserted.
