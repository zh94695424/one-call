# PA49 Implementation Fix 7 — Cumulative Fixture Clock Repair

## Dispatch And Scope

- Accepted replacement dispatch: `pa49-trial-policy-write-implementation-fix7b-gpt-20261204-2045`, dated December 4, 2026 (Asia/Shanghai), for `PA49-operations-trial-policy-write-foundation`.
- Superseded dispatch: `pa49-trial-policy-write-implementation-fix7-gpt-20261204-2045`. Its artifact is not accepted: its JSONL contained invalid/non-JSON lines and its diagnostic output included a binary dump of `apply_patch`. This document replaces that artifact with independently checked cumulative evidence; it does not accept the earlier dispatch's execution claims.
- Workspace: `/mnt/c/Users/Administrator/.codex/worktrees/pa49-next-work-unit/codex-call`; branch: `codex/pa49-next-work-unit`, independently confirmed with a read-only Git directory/worktree override. Ordinary Git discovery fails because `.git` contains a Windows-form path. No metadata was repaired and no Git write operation was performed.
- The existing partial fixture change correctly moved verification into PostgreSQL and bound the ACCEPTED predicate. This dispatch retains it and adds the required SQL one-second offset. Applicable ancestor and backend/docs `AGENTS.md` discovery found no additional instructions.

## Controller Failure And Root Cause

- Controller's final Windows-native `.\mvnw.cmd -B -ntp -Pcontainer-smoke clean verify` completed with Surefire **151 classes / 1360 methods all green** and Failsafe **57 classes / 856 methods with exactly one error**. These are supplied Controller results, not executions by this dispatch.
- Exact failing method: `com.onecall.archtests.container.CustomerSubjectClaimsIT.openRiskPreemptsSameAccountDuplicateAndStoredReferenceErrors`, at `CustomerSubjectClaimsIT.java:125`.
- Failed row: PostgreSQL `risk_checked_at = 2026-12-04 19:43:51.496254+08`; JVM-derived `verified_at = 2026-12-04 19:43:50.895492+08`.
- Constraint: `ck_claim_verified_after_risk`, requiring `verified_at IS NULL OR verified_at >= risk_checked_at`. Verification preceded the risk check by 0.600762 seconds.
- Root cause: the fixture used PostgreSQL `clock_timestamp()` for risk checking but JVM `OffsetDateTime.now(ZoneOffset.UTC).plusSeconds(1)` for verification. Adding one second in the JVM does not establish ordering against an independent database clock. This is a test-fixture clock-domain defect, not a production, migration, security, or API defect.

## Exact Cumulative Source Change

In `CustomerSubjectClaimFixture.historyEnvelope`, the original pre-fix SQL and eighth argument were:

```sql
VALUES (?,?,?,?,?,?,?,clock_timestamp(),?)
```

```java
status == ClaimStatus.ACCEPTED ? OffsetDateTime.now(ZoneOffset.UTC).plusSeconds(1) : null
```

The final SQL and eighth argument are exactly:

```sql
VALUES (?,?,?,?,?,?,?,clock_timestamp(),CASE WHEN ? THEN clock_timestamp() + interval '1 second' ELSE NULL END)
```

```java
status == ClaimStatus.ACCEPTED
```

- Both timestamps remain in the same PostgreSQL INSERT/statement clock domain. `risk_checked_at` uses `clock_timestamp()`; `verified_at` uses exactly `CASE WHEN ? THEN clock_timestamp() + interval '1 second' ELSE NULL END`.
- Eight placeholders still receive eight arguments. Arguments one through seven remain unchanged: `id, seed.subject(), claimant, method.name(), envelope, key, status.name()`. The eighth argument is the ACCEPTED predicate. Non-ACCEPTED statuses still receive SQL NULL.
- All other bytes, original mixed line endings, request identities, status semantics, methods, imports that remain used, and assertions are preserved. `java.time.*` remains used elsewhere in the fixture.

## Independent Validation

- Final fixture diff against HEAD contains only the two intended semantic substitutions above. A byte-level comparison against `/tmp/pa49-fix7-fixture.before` independently confirms exactly those two substitutions and no other byte changes. A separate comparison against this dispatch's `/tmp/pa49-fix7b-fixture.dispatch-before` confirms only the missing SQL interval was added. The first patch normalized one edited line ending; it was restored with `apply_patch`, and both final byte comparisons passed.
- Compile command: `JAVA_HOME=/opt/jdk21 PATH=/opt/jdk21/bin:/opt/maven-3.9.9/bin:$PATH /opt/maven-3.9.9/bin/mvn -o -f backend/pom.xml -DskipTests test-compile`.
- Compile result: **BUILD SUCCESS**, exit **0**, total time **51.772 s**, finished **2026-12-04T20:49:13+08:00**. Log: `/tmp/pa49-fix7b-test-compile.log`. Non-fatal compiler diagnostics include annotation processing, deprecated APIs, and unchecked operations. This command compiles tests; it does not execute Surefire/Failsafe tests.
- V001–V022: all 22 SHA-256 checks pass against the freshly captured current pre-fix baseline `/tmp/pa49-fix7b-migrations.before.sha256`; all 22 also match `/tmp/pa49-fix7-migrations.before.sha256`. Migration preservation is byte-for-byte against those workspace baselines, not a claim of equality with HEAD. An additional normalized HEAD comparison encountered an existing V022 difference; no migration was edited or reconciled.
- PostgreSQL runtime: **NOT RUN**. PostgreSQL is unavailable in WSL. Focused test execution and runtime/full-suite verification remain with the Controller; this dispatch makes no runtime-pass claim.

## Exact Authored Paths And Preservation

1. `backend/src/test/java/com/onecall/archtests/container/CustomerSubjectClaimFixture.java`
2. `docs/gateflow/pa49-operations-trial-policy-write-implementation-fix-7.md`

No production code, V001–V022, OpenAPI, POM/CI, Control, plan, historical artifact, or other test was authored. Existing workspace changes outside these paths were not modified. No commit, staging, push, branch creation, PR, merge, approval, ready marking, reviewer request, or external comment was performed.

## Stop Before Re-review

Current-scope residual risk is limited to Controller PostgreSQL runtime verification, including the focused failing method and required Windows-native rerun. **STOP before re-review**: return the bounded patch and evidence to the Controller without entering another gate or initiating re-review. No commit is authorized.
