# PA44 operations trial-policy read foundation — final closeout

## Work unit

- Work unit: `PA44-operations-trial-policy-read-foundation`
- Type: employee-facing read-only API feature
- Status: completed at `final closeout pass`
- Base: merged PA43 `main` at
  `e0dd92c268859006dc73ce641185d64c64652036`
- Branch: `codex/pa44-sharing-persistence-foundation`
- Reviewed-content / PR head at closeout:
  `c47f4b50c9eaf09a13eb4c9a9ae036b40fdefd7f`
- Draft PR: https://github.com/zh94695424/one-call/pull/56
- PR title: `feat(PA44): add operations trial-policy read foundation`
- PR state at closeout: OPEN, Draft, base `main`

## What changed

- Added only `GET /api/v1/operations/trial-policies` /
  `listOperationsTrialPolicies`.
- Added trusted employee-session admission, followed by current database
  authority for ACTIVE `ADMIN` or `OPS`.
- Added endpoint-scoped encrypted cursors with `cursor + limit`, no filters, and
  stable `versionNo desc, policyVersionId desc` keyset ordering.
- Added the exact `TrialPolicyPage` contract and the bounded eight-field
  `TrialPolicySummary` projection. Publisher, snapshot, credential and
  customer-session authority are not exposed.
- Reused the existing Operations read-only transaction, pool, context and
  `entitlement_metering_role`. No migration, grant, role, pool, index, schema,
  OpenAPI or ACL change was introduced; V001–V020 and the frozen public
  contracts remain byte-unchanged.
- Added source, unit, web, architecture, PostgreSQL 16 integration, inventory,
  least-privilege and packaged-JAR web-smoke coverage.

## What was verified

- Final clean container-smoke verification:
  - Surefire: 1241 tests
  - Failsafe: 785 tests
  - Total: 1977
  - Failures/errors/skips: 0/0/0
  - Surefire/Failsafe XML: 137/50 files
- Source/CI/POM/XML inventory and source=CI=POM=XML consistency passed.
- Packaged-JAR parity and dependency firewall passed 116 probes.
- Default/web JAR smoke passed 300 probes after adding 36 PA44 probes while
  preserving the prior 264 probes in byte-identical order.
- PostgreSQL 16 integration tests proved the ACTIVE ADMIN/OPS authority matrix,
  read-only and zero-write behavior, role restoration, least-privilege denial,
  cursor tamper/cross-endpoint/rotation behavior, stable paging, sentinel
  exclusion and bounded `Limit -> Sort -> Seq Scan` evidence.
- The final packaged JAR is 40,283,268 bytes with SHA256
  `931f305ab2591589af7cfa3f686aa4861d6355693c406184e9988dd6c27d1919`.
- Independent code and aggregate reviews reproduced the critical source,
  authority, cursor, SQL/projection, no-write and no-schema/ACL facts.

## Hosted CI

- Run `46168033172` on reviewed-content / PR head
  `c47f4b50c9eaf09a13eb4c9a9ae036b40fdefd7f`:
  - `contract-regressions`: SUCCESS in 31 seconds
  - `java-runtime`: SUCCESS in 1 hour 10 minutes 32 seconds
- PR #56 was observed OPEN, Draft, `MERGEABLE`, `mergeStateStatus=CLEAN`, with
  no requested reviewers and no submitted GitHub review.
- A later controller-only final-closeout documentation commit may advance the
  PR head without changing reviewed product/test bytes. No hosted-green claim is
  made for such a later commit unless separately observed.

## Documentation

- Accepted plan:
  `docs/gateflow/pa44-operations-trial-policy-read-plan.md`
- Implementation evidence:
  `docs/gateflow/pa44-operations-trial-policy-read-s1-implementation.md`
- Code-fix evidence:
  `docs/gateflow/pa44-operations-trial-policy-read-s1-code-review-fix-1.md`
- Aggregate-fix and PR-review fix evidence:
  `docs/gateflow/pa44-operations-trial-policy-read-aggregate-fix-1.md`
  and
  `docs/gateflow/pa44-operations-trial-policy-read-pr-review-fix-1.md`
- Plan, code, aggregate and PR review/re-review artifacts are committed under
  `docs/reviews/`.
- `backend/README.md` records the PA44 capability and validation inventory.

## Finding status

- All accepted plan, implementation, code-review, aggregate-review and
  PR-review findings are closed and re-reviewed.
- `A-F01` (three aggregate pins needed an in-place supersession note) and
  `B-F02` (cross-round finding identifier collision) are `已修复`.
- `B-F01` (first five-second budget checkpoint occurs after connection and
  `OperationsReadContext.enter()`) remains `deferred-with-owner`. It matches the
  existing PA43 read-service convention, fails closed and only permits bounded
  wasted work under pool contention. Owner/destination: Backend/Operations Read
  Performance, in the shared boundary-normalization/performance work unit.
- `A-R1-F01` (the namespace note does not enumerate the parallel F-01
  identifiers) remains a Low non-material Controller-bookkeeping risk. Owner:
  Controller bookkeeping; destination: this closeout namespace summary and the
  next boundary-normalization ledger pass. The authoritative mappings are:
  `CODE-B-F1` = code-review mutable-public-digest finding; `AGG-B-F01` =
  aggregate-review committed-package-probe finding; `PRR-B-F01` =
  PR-review budget-start finding; `CODE-B-F2` = code-review cursor/controller
  duplication finding; `AGG-B-F02` = aggregate ERROR-branch subdigest finding;
  `PRR-B-F02` = PR-review identifier-collision finding.
- Other classified residuals retain owners/destinations:
  - `A2-F01` budget-clock ordinal guard -> Backend/Test Maintenance,
    test-hardening work unit.
  - `CODE-B-F2` cursor/controller duplication and normalized filter-digest
    family contract -> boundary-normalization work unit.
  - `R1` rejected-alias ERROR-dispatch parity -> Backend/API boundary
    maintenance in the boundary-normalization work unit.
  - `R2` `version_no` capacity/index closure -> Backend/Database,
    pre-production enablement gate.
  - `R4` production-unreachable same-version UUID tie -> Backend/Database.
  - `R5` sibling-local timestamp truth -> Backend/Test Maintenance.
  - Profile-conditioned controller guard hardening -> Backend/Test Maintenance.
  - Cursor key custody/rotation, TLS, production provisioning and live
    acceptance remain NOT EXECUTED and belong to Security/Operations/Platform.
- No unclassified residual or blocking open question remains for this read
  foundation. This closeout does not claim production readiness or live
  acceptance.

## Completion

No GitHub issue is associated with this work unit, so no closing keyword,
issue closeout comment or issue mutation is required.

The Draft PR was not marked ready, no GitHub reviewer was requested, and no
approval, merge, external comment or branch deletion was performed.

After the user merges PR #56, fetch the updated `main`, confirm the merge commit,
create a fresh managed worktree and `codex/` branch from that commit, preserve
the earlier worktrees and private helper files, reread
`docs/gateflow/project-execution-control.md`, and perform a new Phaseflow goal
confirmation for the next user-approved ONECALL work unit. This unmerged branch
and PA44 goal authorization must not be reused for that next work unit.
