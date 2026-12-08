# PA50 S1 implementation — blocked before production edits

## Authority and disposition

- Work unit: `PA50-customer-outbound-call-task-foundation`.
- Gate: `implementation S1` only; date: 2026-12-08.
- Task: `pa50-s1-implementation-gpt61sol-20261208-02`.
- Dispatch runtime: Codex runner, provider `gpt`, configured model
  `gpt-6.1-sol`, reasoning `high`, as supplied by the Controller. No child
  author, reviewer, provider call, or provider switch was initiated.
- Branch: `codex/pa50-customer-outbound-call-task-foundation`.
- Accepted dispatch base and observed HEAD:
  `80eb3dd6be20562f3dd6dd972dc3030a95610c32`.
- Accepted plan:
  `docs/gateflow/pa50-customer-outbound-call-task-foundation-plan.md`;
  SHA256 `4ecfda88aa86a5139785382cd3db155844afaa8e2288365f5763d078e0bce2ae`.
- Dispatch Control:
  `docs/gateflow/project-execution-control.md`;
  SHA256 `d05f06faf47b5219608332881d62cdea165ca943337bcfe138b5d870eae44603`.
- Final accepted plan reviews:
  `docs/reviews/plan-review-20261208-153529.md` and
  `docs/reviews/plan-review-20261208-154026.md`.
- Skills read: the complete `gateflow` and `sub-agents` skill instructions
  under `/mnt/c/Users/Administrator/.codex/skills/`. The current dispatch
  overrides automatic gate progression and authorizes no commit or review.
- Status: **BLOCKED**. No production implementation is claimed. This is a
  contract-domain question for the Controller, not a Docker failure, failed
  baseline test, permission to change frozen inputs, or S1 acceptance.

S1's objective remains the authorized create/explicit-GET vertical behavior,
trusted session authority, strict normalization/D06 handling, three-role
qualified persistence, first create/TASK_CREATED, durable same-key replay,
and PostgreSQL-time read-only effective expiry. None of that behavior has
been introduced by this task.

## PA50-S1-B1 — legacy task-ID transport domain needs adjudication

The accepted plan leaves an unresolved intersection between legacy identity
acceptance and raw-route rejection. A literal implementation must choose
which rule limits the other; this task does not silently make that choice.

1. Plan §2.1 says GET accepts legacy opaque task IDs of 1–64 Unicode code
   points, nonblank, without NUL or invalid Unicode, and must not require
   UUID syntax. It supplies no path-character restriction. The S1 IT
   `readsOnlyExplicitCreatorWorkspaceTaskIncludingLegacyOpaqueId` is its
   executable witness.
2. The frozen V005 `ck_outbound_task_task_id` predicate is exactly
   `length(task_id) BETWEEN 1 AND 64 AND btrim(task_id) <> ''`.
   The frozen GET path parameter in OpenAPI is a string with minLength 1
   and maxLength 64, without a pattern narrowing this domain.
3. Plan §5 requires retaining alias/percent/encoded-slash/semicolon route
   defenses. Its source-verified baseline explicitly retains the comparison
   of `contextPath + servletPath` against raw `requestURI`. Plan §11 also
   requires percent/semicolon variants to remain 404 in packaged route probes.
4. Both `legacy task` and `legacy;task` meet the specified legacy scalar
   domain. PostgreSQL 16.16 also accepts both under the exact V005 task-ID
   check. Neither contains NUL, invalid Unicode, or a blank-only value.
5. A space cannot occur literally in an HTTP request target: the client uses
   `/api/v1/customer/outbound-call-tasks/legacy%20task`. Its decoded servlet
   path differs from that raw URI, so retaining the existing equality test
   rejects it before authentication/owner lookup. A literal semicolon is
   rejected by the segment/matrix-parameter defenses; encoding it as `%3B`
   again encounters percent/raw-URI admission. Restricting the implementation
   to URL-safe legacy IDs would introduce an unstated identity-domain limit.

This is **not** a claim that an implemented S1 route failed: PA50 routes are
absent in the accepted baseline. The evidence is a static domain/transport
counterexample plus a real PostgreSQL check, not a fabricated S1 runtime test.
The counterexamples do not depend on cancellation, replacement, V023, a real
call, or production data containing a particular legacy row.

**Controller decision required:** define the exact supported transport domain
for legacy task IDs and its relationship to the mandatory rejection rules.
For example, clarify whether narrowly canonical encoding of otherwise valid
legacy IDs is allowed on the new explicit GET, with exact negative cases, or
whether legacy compatibility is intentionally restricted and how valid but
unaddressable stored IDs are classified. The author does not select either
policy, weaken existing route defenses, rewrite task IDs, add a lookup alias,
or modify frozen OpenAPI/schema to resolve it. Reconcile the accepted plan
before redispatch. No new production path is being requested on speculation.

## Changed paths and slice boundary

Exactly one repository path is created:

```text
docs/gateflow/pa50-customer-outbound-call-task-foundation-s1-implementation.md
```

There are zero production, test-source, POM, CI, README, provisioning, schema,
or frozen-contract edits. No S1 classes or routes, future S2/S3 methods,
cancellation route, V023 resource, role, ACL delta, scheduler, provider, or
generic framework was added. Control and all historical review/fix artifacts
remain unchanged. The authorized pre-existing untracked `.codex` path was not
opened, copied, modified, deleted, staged, or committed.

## Runtime and executed validation

Runtime selection was environment-only; wrappers and Git configuration were
not modified. The initial inherited Java launcher was the Windows-managed
launcher, reporting Temurin 21.0.12.1. Wrapper startup initially failed with
`ClassNotFoundException: org.codehaus.plexus.classworlds.launcher.Launcher`.
It ran zero tests. Selecting the existing Linux JDK resolved that startup
failure without a repository edit:

```bash
export JAVA_HOME=/opt/jdk21
export PATH="$JAVA_HOME/bin:/opt/node-v22.23.4-linux-x64/bin:/opt/maven-3.9.9/bin:$PATH"
java -version
cd backend
./mvnw -version
./mvnw -B -ntp clean test
```

- Java: Eclipse Temurin **21.0.13+9-LTS**, Linux amd64.
- Wrapper-selected Maven: **3.9.9**, distribution under
  `/root/.m2/wrapper/dists/apache-maven-3.9.9/3477a4f1`.
- Full **baseline** `clean test`: exit 0, **151 classes / 1,360 tests;
  failures 0, errors 0, skipped 0**; Maven elapsed 06:55, finished
  `2026-12-08T16:01:47+08:00`.
- Local command log: `/tmp/pa50-s1-baseline-clean-test.log`.
- XML totals were independently summed from current
  `backend/target/surefire-reports/TEST-*.xml`.
- This run precedes any S1 source changes. It is not the required S1
  159-class/1,400-method result or a CI freshness attestation.

Additional baseline Docker/Testcontainers preflight:

```bash
docker version
docker image ls --format '{{.Repository}}:{{.Tag}}'
docker run --rm --entrypoint postgres postgres:16 --version
cd backend
export JAVA_HOME=/opt/jdk21
export PATH="$JAVA_HOME/bin:$PATH"
./mvnw -B -ntp -Pcontainer-smoke -Dit.test=PostgresContainerIT failsafe:integration-test failsafe:verify
```

- Docker client/server **29.1.3**, API **1.52**; daemon reachable.
- Testcontainers **2.0.5**, Unix socket `/var/run/docker.sock`, Ryuk **0.14.0**.
- `postgres:16` reports PostgreSQL **16.16 (Debian 16.16-1.pgdg13+1)**.
- Baseline `PostgresContainerIT`: exit 0, **1 class / 64 tests;
  failures 0, errors 0, skipped 0**; Maven elapsed 52.080 seconds, finished
  `2026-12-08T16:02:10+08:00`.
- Local log: `/tmp/pa50-s1-baseline-postgres.log`; current Failsafe XML was
  independently counted. This baseline historical suite is not the focused
  12-method S1 proof, required regression subset, or full Failsafe contract.

For the domain counterexample, a separate disposable `postgres:16` container
used a generated in-memory setup password, `fixture_admin`, and database
`pa50_domain`. No password was printed or stored in a repository artifact.
After bounded `pg_isready` readiness checks, the assertion command was
`docker exec -i "$container_name" psql -X -v ON_ERROR_STOP=1 -U fixture_admin -d pa50_domain`:

```sql
SHOW server_version;
BEGIN;
CREATE TEMP TABLE task_id_domain (
  task_id text NOT NULL,
  CONSTRAINT ck_outbound_task_task_id
    CHECK (length(task_id) BETWEEN 1 AND 64 AND btrim(task_id) <> '')
);
INSERT INTO task_id_domain (task_id) VALUES ('legacy;task'), ('legacy task');
SELECT task_id, length(task_id) AS code_points FROM task_id_domain ORDER BY task_id;
ROLLBACK;
```

Result: exit 0, PostgreSQL **16.16**, **2/2 values accepted**, both length 11;
the transaction rolled back and the container was removed by an EXIT trap.
This is an assertion fixture, not application execution as an owner/admin,
not an outbound-task runtime credential, and not a new integration test.
An inline Python source probe also verified the frozen check, absence of an
OpenAPI taskId pattern, the plan's stated domain/route requirements, and the
existing raw-URI equality expression. It reported both counterexamples and
the decoded-path/raw-URI mismatch. No production code was changed for it.

**Required S1 validation not executed:** eight-class/40-method focused
Surefire suite; two-class/12-method focused S1 IT suite; §11 regression IT
subset; post-implementation full 1,400-method `clean test`; `ci_validation.py
unit-reports`; unfiltered full 59-include `-Pcontainer-smoke verify`; offline
CI helper unit tests; S1 source=CI=POM=XML inventory; packaged JAR route smokes
and firewall; cumulative OpenAPI/non-backend gates. They remain unperformed
because implementation stopped at the contract question. No skipped test is
being counted as a pass and no focused result substitutes for a full gate.

## Frozen-input and scope proof

- Ordinary Git failed on the Windows `.git` pointer. Read-only inspection
  used `git --git-dir=/mnt/d/codex-call/.git/worktrees/codex-call17 --work-tree="$PWD" ...`.
  Neither pointer nor Git configuration was repaired.
- Observed branch/HEAD match dispatch. Initial status contained only the
  explicitly authorized `.codex`; there were no other dirty paths.
- Plan and Control SHA256 values matched dispatch before work and were
  rechecked before writing this artifact.
- The complete current main-Java/resource manifest has **393 baseline
  entries** and LF-normalized SHA256
  `1039e5fce9029303a4ed70efeebb2827b67f7e98e4bfb0f58bd62f0c010d99bc`,
  matching the accepted pre-PA50 oracle. This is the baseline manifest, not
  the unimplemented 418-entry S1 manifest.
- All **22/22 V001–V022 migrations**, frozen OpenAPI, and docs12/13/14/15/17
  were compared against accepted HEAD with LF normalization and matched.
- V023 is absent. POM retains the baseline **57** explicit IT includes;
  the S1 additions have not been falsely enrolled without implementations.
- The pre-artifact tracked diff was empty. Final status and
  `git diff --check` are the closeout checks for this artifact-only return.
- Build outputs are ignored runtime evidence; no unlisted tracked source
  path is changed and no additional deliverable is created in the repository.

## Residual risks and uncovered areas

| Item | Classification / owner |
| --- | --- |
| PA50-S1-B1 legacy task-ID domain versus raw-route rejection | Requiring explicit decision; Controller/user, before S1 implementation resumes. |
| Entire S1 behavior and mandatory S1 validation | Uncovered current approved slice; next sole implementation author after adjudication. Baseline passes do not cover it. |
| Replacement, stale-task DML, subject/replacement races | Covered by later approved S2; not implemented here. |
| Cancellation, V023, provisioning/ACL/resource deltas | Covered by later approved S3; no early implementation. |
| Qualified external three-role LOGIN | Deployment prerequisite; Database/Security. No production role or fallback was provisioned. |
| PHONE_NUMBER/D06 adapter, registry, approved keys and security audit | Deployment prerequisite; Security. No production readiness claimed. |
| Trusted masked access line and cooperative future call/claim writers | Later integration/deployment prerequisite; Telephony/IVR. |
| Capacity, timeouts, ambiguous commits and operational readiness | Operational validation; SRE/Platform, still unproven. |

## Completion report

**Blocked before production edits.** One artifact is created; baseline unit
tests and one baseline PostgreSQL suite pass with zero failures/errors/skips.
The S1 implementation and its validation contract are not complete. Return
PA50-S1-B1 to the Controller for a binding task-ID transport decision; do not
advance the gate or treat this artifact as an accepted implementation.
No stage, commit, push, branch creation, PR, review request, approval, ready
action, merge, external comment, issue change, or remote CI action occurred.
