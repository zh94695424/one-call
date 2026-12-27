# PA54 CI timeout boundary registry repair — final closeout

Status: **FINAL CLOSEOUT PASS**

- Work unit: `PA54-ci-timeout-boundary-registry`.
- Branch: `codex/pa54-ci-timeout-boundary-registry`.
- Draft PR: https://github.com/zh94695424/one-call/pull/67 (`OPEN`, Draft,
  base `main` at `755df0f143ec51880d6db072b4d8e99d59c80dae`).
- Accepted plan commit: `ab25b103fe62945f438eaddf2559858481d4fb41`.
- Accepted slice commit: `d3a40478bf2e9f16fc717c5189f1206c787f2dcd`.
- Accepted aggregate-deepreview commit:
  `a9b2bd42785e05589306760c69415e89d93cd85b`.
- Accepted PR-review checkpoint:
  `461b8d2df3906fb52a67d9ddc4384ac128cbc8f6`.
- Closeout observation date: 2026-12-27, using GitHub API timestamps.

## What changed

- `backend/src/test/java/com/onecall/archtests/architecture/IvrActivationConfirmBoundaryTests.java`
  changed exactly two existing `INVERSES` entries:
  - workflow chain: append the `timeout-minutes: 120 -> 180` `Change`,
    update the current end hash from `eed406b3...` to `bad10c08...`, and
    move the Change count from 10 to 11;
  - Python contract chain: append the matching
    `("full-runtime", 120) -> ("full-runtime", 180)` `Change`, update the
    current end hash from `55ec865b...` to `0bc71153...`, and move the Change
    count from 4 to 5.
- All older `Change` payloads and hashes, the other 28 inverse entries, the
  30-entry registry, 67-path allowlist, 21 `NEW_MAIN` paths, 94 method
  identities, assertions and 294/294 CRLF pairs remain intact. Total
  `Change` entries move only from 69 to 71.
- Added the PA54 plan, implementation report, independent review artifacts
  and this final closeout under Controller/Gateflow authority.
- No workflow, Python contract test, application source, runtime behavior,
  migration/schema, OpenAPI, POM, dependency or historical document changed.

## What was verified

- Implementation evidence preserved in `/tmp/pa54-registry.5gi5oJzA` proves
  old, new and all 30 full-chain reconstructions plus 16 negative controls.
- Focused boundary test: 6/6 passed. Adjacent boundary consumers: 82/82
  passed. Unchanged offline CI contract suite: 91/91 passed. Full unfiltered
  `./mvnw -B -ntp test`: 177 classes / 1,532 tests, zero failures, errors or
  skips.
- Final Java raw SHA-256 is
  `8cf880dd87ec65ddfeba96ffb1622c45cc33e7dd02885586f8704d5955491b19`;
  LF SHA-256 is
  `35d530ce972225fa5d427c7024a4820915a4fa135e0c5d93a36e1eb471bd1802`.
  The implementation report raw/LF SHA-256 is
  `8e07c113610c27cc37c4529f2425fe0ffc9f200394e7af320d941defb461b6e4`.
- Both fresh PR reviewers examined the same frozen head
  `08c2d881fd6031bcc8c6245b0ba053d84e5e1787` in isolated worktrees and
  submitted before Controller read either conclusion. Both passed with no
  material finding. Reviewer A independently reconstructed the baseline and
  chains; Reviewer B independently reversed/applied all 30 entries and ran
  Python 91/91.
- Pushed accepted PR-review checkpoint `461b8d2...`; local HEAD, upstream and
  PR #67 head matched. PR #67 remained OPEN/Draft.
- Hosted CI is not claimed green. For accepted PR-review head `461b8d2...`,
  run `52054424090` was observed at closeout with `classify` succeeded,
  `fast-java` and `fast-contracts` in progress, and `full-runtime` pending.
  This proves the hosted workflow was progressing but not that the boundary,
  180-minute runtime budget or `full-evidence` completed successfully.

## Documentation

- `docs/gateflow/pa54-ci-timeout-boundary-registry-plan.md` binds the confirmed
  two-entry repair and validation boundary.
- `docs/gateflow/pa54-ci-timeout-boundary-registry-implementation.md` preserves
  hashes, chain audits, required test results, retained auxiliary failures and
  scope evidence.
- Plan, implementation-code, aggregate-deepreview and PR-review artifacts
  retain both independent reviewer conclusions and Controller adjudications.

## Finding status

- Plan review A/B: `pass-with-risks`, no material finding.
- Code review A/B: `pass`, no material finding.
- Aggregate deepreview A/B: `pass`, no material finding.
- PR review A/B: `pass`, no material finding.
- All accepted findings are closed. No blocking open question or unclassified
  residual risk remains.

## Residual risks, owners and destinations

- Hosted exact-head CI has not yet proved that `fast-java` and
  `full-runtime` pass this repaired boundary, that actual container execution
  completes within 180 minutes, or that `full-evidence` resolves: Controller
  and CI own observing PR #67 and the post-merge `origin/main` run. A later
  timeout or runtime failure is a separate diagnosis and does not authorize
  weakening this registry.
- Reviewer B could not start a local Maven rerun because WSL failed before
  Maven startup with a vsock socket error: CI/Controller own the independent
  exact-head and merged-main execution; implementation and Controller fresh
  local evidence plus Reviewer B's independent chain audit and Python 91/91
  bound the claim without treating this environment limitation as a test
  failure.
- PA54 did not run container-smoke, Failsafe or a full clean verify because
  the confirmed scope is a deterministic test-registry repair: CI owns those
  runtime proofs on the exact head and merged main.
- `docs/operations/ci-validation-layering.md:18` still records the prior
  `full-runtime | 120 minutes` value: Documentation with Controller owns a
  separately authorized follow-up; it is outside PA54 scope.

## Issue and external-action status

- No GitHub issue was associated with PA54; no closing keyword, issue comment
  or issue mutation is required or claimed.
- No merge, approval, mark-ready transition, GitHub reviewer request, external
  comment, branch deletion, deployment or hosted dispatch was performed.
  PR #67 remains OPEN and Draft.

## Next entry point

- After the user merges PR #67, fetch updated `origin/main`, create a fresh
  managed worktree and `codex/` branch from the merge commit, preserve older
  worktrees and private helpers, reread `docs/gateflow/project-execution-control.md`,
  and inspect the merged-main hosted CI result.
- Observe `fast-java` and `full-runtime` passing the repaired registry
  boundary, then actual container completion and `full-evidence` resolution.
  No next work-unit name or scope is authorized by PA54; if 180 minutes is
  still insufficient or another runtime failure appears, diagnose it through
  a fresh Phaseflow goal confirmation.

PA54-ci-timeout-boundary-registry is complete at `final closeout pass`.
