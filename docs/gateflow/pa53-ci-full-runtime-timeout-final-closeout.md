# PA53 CI full-runtime timeout — final closeout

Status: **FINAL CLOSEOUT PASS**

- Work unit: `PA53-ci-full-runtime-timeout`.
- Branch: `codex/pa53-ci-full-runtime-timeout`.
- Draft PR: https://github.com/zh94695424/one-call/pull/66 (`OPEN`, draft, base `main`).
- Accepted slice commit: `d8c3f52fa3067f73d99cc117cfb4abf323f73913`.
- Accepted aggregate-deepreview commit: `cae0074d8d03a50fe742b574d03dd5351ad95f6b`.
- Accepted PR-review checkpoint pushed at closeout observation: `47440a3f45e1e950e0a2d78141f8bb83c4206e3f`.
- Date: 2026-12-26, Asia/Shanghai.

## What changed

- `.github/workflows/ci.yml:82`: changed only the `full-runtime` job
  `timeout-minutes` from 120 to 180.
- `.github/scripts/test_ci_validation.py:315`: changed only its exact expected
  tuple from `("full-runtime", 120)` to `("full-runtime", 180)`.
- Added the PA53 plan, this final closeout, the implementation/fix report and
  review artifacts under Controller/Gateflow authority.
- No production source, application test logic, migration/schema, OpenAPI,
  POM/dependency, runner, command body, trigger, permission, job graph or
  evidence-upload behavior changed.

## What was verified

- The direct triggering failure was diagnosed: authoritative post-merge PA52
  main run `51769341016` ran `full-runtime` for 120.3 minutes and cancelled at
  its configured 120-minute limit while Maven/PostgreSQL 16 was still active;
  `full-evidence` then failed because its dependency was cancelled. Fast jobs
  succeeded. The final clean local PA52 verification took about 2h13m and
  passed 2,516/2,516 tests.
- Pre-edit raw working bytes were captured into
  `/tmp/pa53-pre-edit.fLjqkEBw`; the CRLF/binary-preserving patch and final
  audit passed. Final raw hashes are
  `0967ec89a1d71f850142159180938cf736f7aea1406acd833c14aa032dae6f7f` for
  `ci.yml` and
  `cd28c96fce9c9e23e024bd8614737736de9dc30da7c7b576912aaa1fc6551fca`
  for the test; every non-target byte and original 4,277/1,235 CRLF counts
  remain intact.
- Parsed timeout map is exactly `classify=5`, `fast-java=25`,
  `fast-contracts=25`, `full-runtime=180`, `full-evidence=5`.
- The offline CI contract suite passed 91/91 with unchanged test identities.
  Fast-contracts/full-runtime decoded command hashes/run counts, inventory
  constants and all unrelated job bodies remained exact.
- `git diff --check` passed. The frozen plan raw hash remained
  `aaa58f9e3ea6697a228fb3533c8abca4cb61d5771bcad3af96e5a88ec0806c7f`.
- Independent GPT plan, Reviewer A/B plan reviews, implementation review,
  code review A/B, aggregate deepreview A/B and PR review A/B completed.
  All accepted findings are closed and no blocking open question remains.
- Hosted CI is not claimed green. At closeout observation, newly pushed PR
  head checks had not yet populated. Final hosted `full-runtime` duration must
  be observed separately; 180 minutes is a bounded budget increase, not a
  guarantee that hosted infrastructure cannot exceed it.
- `actionlint` was unavailable on PATH. YAML parsing, byte/hash audits and the
  repository's 91-test offline contract suite passed; no tool was installed.
  The unrelated Maven/container suite was intentionally not re-run for this
  two-scalar workflow configuration change.

## Documentation

- `docs/gateflow/pa53-ci-full-runtime-timeout-plan.md` records confirmed goal,
  exact allowlist, causal evidence, byte-preserving audit and validation
  boundaries.
- `docs/gateflow/pa53-ci-full-runtime-timeout-implementation.md` records the
  successful implementation and preserves the prior blocked CRLF patch attempt.
- Plan/code/aggregate/PR review artifacts retain both independent reviewer
  conclusions and Controller adjudications.
- `docs/operations/ci-validation-layering.md:18` still states the previous
  `full-runtime | 120 minutes`; updating it was outside the confirmed PA53
  goal and is assigned to separately authorized documentation follow-up.

## Finding status

- Plan finding B-01 (LF blob vs CRLF working-tree audit false block): accepted
  and fixed by capturing pre-edit working bytes outside the repository.
- Second plan re-review concern demanding an anti-tamper immutable custodian:
  `rejected-with-reason`; it exceeded the goal/threat model, and Controller
  independently verifies final diff/hashes/tests/report/commit.
- Implementation, code review, aggregate deepreview and PR review: no material
  finding. Both PR reviewers passed with explicit residual hosted-validation
  risk. No accepted current-scope finding is open.

## Residual risks, owners and destinations

- Hosted `full-runtime` may still exceed 180 minutes or encounter an unrelated
  runner failure: Controller/CI own observing the exact-head hosted run after
  draft/merge; PA53 does not claim green.
- Operations documentation table still lists 120 minutes: documentation owner
  with Controller owns a separately authorized follow-up; no automated test
  currently requires it in PA53 scope.
- `actionlint` is unavailable: implementation/CI owner retains YAML plus the
  custom offline contract checks as bounded evidence; hosted execution remains
  the external validation surface.
- The pre-existing PA52 post-merge CI cancellation's product behavior was
  already locally verified at 2,516/2,516 tests; PA53 changes only budget and
  its contract assertion. No production-readiness or deployment claim is made.

## Issue and external-action status

- No GitHub issue was associated with PA53; no issue closing keyword or comment
  is required.
- No merge, approval, mark-ready transition, GitHub reviewer request, external
  comment, branch deletion, deployment, Maven re-run or hosted dispatch was
  performed. PR #66 remains OPEN and Draft.

## Next entry point

- After the user merges PR #66, fetch updated `origin/main`, create a fresh
  managed worktree and `codex/` branch from the merge commit, preserve older
  worktrees/private helpers, reread this Control and design sources, and
  perform fresh Phaseflow goal confirmation for the next bounded work unit.
- No next work-unit name or scope is authorized by PA53. Observe the merged
  main hosted CI result before choosing any follow-up if `full-runtime` still
  exceeds 180 minutes or fails for another reason.

PA53-ci-full-runtime-timeout is complete at `final closeout pass`.
