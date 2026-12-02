# PA47 JAR-smoke contract alignment - final closeout

## Work unit

- Work unit: `PA47-jar-smoke-contract-alignment`
- Type: bounded CI/test-contract bug fix
- Status: completed at `final closeout pass`
- Base: merged PA46 `main` at
  `aa293d68d84cc45a78fb8fd4abe7db7e31a89c49`
- Branch: `codex/pa47-jar-smoke-contract-alignment`
- Reviewed and hosted-checked head:
  `d8faa53b953c2e0a717f248dd76b19786ae5f28b`
- Draft PR: https://github.com/zh94695424/one-call/pull/60
- PR title: `[PA47] Align audit JAR smoke with fail-closed behavior`
- PR state at closeout: OPEN, Draft, base `main`, mergeable/clean

## What changed

- Changed exactly three canonical audit authentication-rejection assertions in
  `.github/workflows/ci.yml` from `401 / UNAUTHENTICATED` to sanitized
  `503 / SERVICE_UNAVAILABLE`.
- The corrected probes are the three cases for the exact
  `GET /api/v1/operations/audit` route with no credentials, an invalid
  authorization value, and HTML/untrusted trace headers.
- Preserved the existing opaque-bearer `503`; six wrong-method and eight
  wrong-path alias `404` probes; problem shape, headers, trace, no-leak,
  `HikariPool`, JVM cleanup and every unrelated assertion.
- No product Java, tests, migration, OpenAPI, POM, README, data model or
  security contract changed. The web-only no-adapter JAR continues to fail
  closed instead of granting audit access.
- The cumulative PA47 range from merged base to reviewed head contains exactly
  18 paths with 1,748 insertions / 4 deletions. Its normal binary diff is
  200,965 bytes with SHA256
  `ac78a9cce3cf28eda25c6c0fa7c4337e642b6ffe77ef9b6d6f777aaa253c8ffb`.

## What was verified

- Plan review, plan re-review, code review, aggregate deepreview and PR review
  used independent Reviewer A (`ds`) and Reviewer B (`gpt56terra`) artifacts.
  Each reviewer pair submitted before either peer conclusion was read.
- A fresh 40,335,151-byte executable JAR was built with JDK 21 and Maven
  wrapper 3.9.9. Its SHA256 is
  `9bb9a1744b11f1b9d0878ac6c75fdded0d21456a21492878533e67c7b5f1df3a`.
- The same extracted smoke script ran natively to exit 0 across both
  `/error` and `/internal/pa34-error`. Each path passed four canonical audit
  `503`s, six method and eight alias `404`s, all shared assertions and JVM
  cleanup: 36 audit probes overall.
- Durable native log:
  `C:\Temp\pa47-windows-native-jar-smoke-20261202.log`, 29,303 bytes, SHA256
  `b3b8318e2607bef24e16d6a2870ae73a35692012461a06e23913e27bbafb1976`.
- Exact-head hosted run
  [46801019949](https://github.com/zh94695424/one-call/actions/runs/46801019949)
  passed for reviewed head `d8faa53b...`:
  - `contract-regressions`: SUCCESS, 26 seconds
  - `java-runtime`: SUCCESS, 1 hour 1 minute 19 seconds
- `refs/heads/codex/pa47-jar-smoke-contract-alignment` and
  `refs/pull/60/head` resolved to the same `d8faa53b...` head before the
  documentation-only closeout commit.
- The hosted result is a passing CI claim only for that exact reviewed head.
  It does not claim production readiness. The later Controller-only closeout
  commit changes documentation and must not be represented as green unless
  separately observed.

## Documentation

- Accepted plan:
  `docs/gateflow/pa47-jar-smoke-contract-alignment-plan.md`
- Plan correction:
  `docs/gateflow/pa47-jar-smoke-contract-alignment-plan-fix-1.md`
- Implementation and runtime evidence:
  `docs/gateflow/pa47-jar-smoke-contract-alignment-implementation.md`
- PR review evidence correction:
  `docs/gateflow/pa47-pr60-review-fix-1.md`
- Plan, code, aggregate and PR review/re-review artifacts are committed under
  `docs/reviews/`.
- No product documentation update was required because application and
  security behavior did not change; only the stale executable smoke
  expectation was aligned with the already accepted PA46 contract.

## Finding status

- `PA47-PLAN-A-01` is `已修复`: validation derives the implementation base and
  gitdir instead of relying on stale hard-coded worktree/head values.
- `F-PA47-PR-01` is `已修复`: the stale 11-path aggregate stat was corrected
  to the 13-path PR-review stat of 1,200/4, then independently reconciled to
  the 16-path re-review head of 1,534/4 and the final 18-path reviewed head of
  1,748/4.
- All accepted plan, implementation, code-review, aggregate and PR-review
  findings are closed and re-reviewed. No blocking open question or accepted
  finding remains.

## Remaining risks and ownership

| Risk | Classification / destination |
| --- | --- |
| Historical Git review environment and native-evidence custody | Controller/CI evidence limitation. The Controller independently reproduced the final range and has now observed the exact-head hosted result. Future reviewer harnesses should receive isolated, reproducible frozen inputs. |
| Live PR-body verification | The Controller separately read the public PR metadata/body and confirmed it matches the frozen CI-only behavior, bounded native evidence, review status and no-production-readiness claim. Not a product defect. |
| Smoke coverage | The web-only no-adapter smoke cannot distinguish a denial-append failure from verifier unavailability, nor prove successful persistence, failure injection, capacity or production readiness. Existing PA46 tests/evidence cover their own scope; further hardening belongs to Backend/Security/Operations. |
| Inherited PA46 production residuals | Anonymous-denial write amplification/fairness/capacity, retention/Q13, observability and later security hardening remain with the existing Security/Operations/Backend owners and assigned later work units. PA47 neither changes nor resolves them. |
| Long monolithic CI feedback | The current `java-runtime` job serializes full Maven/PostgreSQL/Testcontainers, JAR smoke and dependency checks. The user has explicitly requested a follow-up fast/full CI-validation layering work unit; it is deferred from PA47 to avoid goal drift. |

No unclassified residual risk remains for PA47.

## Completion

- `draft-PR-pass` is accepted from PR #60's independent reviews, accepted PR
  review checkpoint, final push and green exact-head hosted checks.
- No GitHub issue is associated with this work unit, so no closing keyword,
  issue closeout comment or issue mutation is required.
- The Draft PR was not marked ready, no reviewer was requested, and no
  approval, merge, external comment or branch deletion was performed.
- The Controller-only final closeout commit may advance the PR head while
  leaving reviewed product/CI bytes unchanged.

After the user merges PR #60, fetch the updated `main`, confirm the merge
commit, create a fresh managed worktree and `codex/` branch from that commit,
preserve existing worktrees/private helper files, reread
`docs/gateflow/project-execution-control.md`, and perform a new Phaseflow goal
confirmation for the user-requested CI fast/full validation-layering work
unit. Do not start it from this unmerged branch or inherit PA47 goal
authorization.
