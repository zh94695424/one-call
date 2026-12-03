# PA48 CI validation layering — final closeout

## Work unit

- Work unit: `PA48-ci-validation-layering`.
- Type: bounded GitHub Actions validation-policy refactor.
- Base: merged `main` at
  `39f8fdf9fcf29cfcb73c9faa2a4f025fd3b5dee9`.
- Branch: `codex/pa48-ci-validation-layering`.
- Reviewed and hosted-checked head:
  `55e56a554a16b883669ae1fb14f2643328c54a8a`.
- Draft PR: https://github.com/zh94695424/one-call/pull/61.
- PR state: OPEN, Draft, base `main`, `MERGEABLE`, merge state `CLEAN`.
- Status: completed at `final closeout pass`.

## What changed

- Added independent `classify`, `fast-java` and `fast-contracts` jobs while
  preserving one complete `full-runtime` job containing the existing Maven,
  PostgreSQL 16 Testcontainers, report/security inventory, executable JAR,
  JAR-smoke and dependency-firewall work.
- Added the bounded evidence layer:
  `.github/scripts/ci_validation.py` verifies current-attempt execution or a
  previously authenticated full-origin result, exact repository/PR/run/job/
  attempt/artifact provenance, runtime-relevant tree projection, ancestry and
  the narrow documentation allowlist. Uncertain or malformed evidence falls
  back to full execution.
- Added `full-evidence` with read-only Actions access and a fail-closed
  resolver. Incomplete, cancelled, expired, malformed or mismatched evidence
  can never satisfy the gate.
- Added permanent workflow-contract and offline policy coverage in
  `.github/scripts/test_ci_validation.py`; the final suite has 91 passing tests.
- Added the operations contract
  `docs/operations/ci-validation-layering.md`.
- After three consecutive exact-head 90-minute hosted cancellations while the
  full suite was still progressing, increased only `full-runtime`'s
  `timeout-minutes` from 90 to 120 and aligned its exact test expectation and
  operations table. No test, assertion, command body, smoke, firewall,
  attest/upload or resolver behavior was weakened.

The cumulative range from merged base to hosted head contains 28 changed paths,
5,984 insertions and 28 deletions. It includes the implementation,
operations contract, plan/fix evidence, Control and peer-isolated review
artifacts.

## What was verified

- Controller ran the complete offline helper suite:
  `python3 -B -m unittest discover -s .github/scripts -p test_ci_validation.py`
  — 91 tests, `OK`, exit `0`.
- Controller ran actionlint 1.7.12 against `.github/workflows/ci.yml` — exit
  `0`, no diagnostics.
- `git diff --check` passed; the timeout recovery changed exactly three
  existing lines by one insertion/one deletion each, plus its durable artifact.
- Reviewer A (`ds`) and Reviewer B (`gpt56terra`) independently reviewed the
  same frozen timeout-recovery checkpoint
  `6aeb1b4e9d69e816e51e1e8cbd2d9ef3611a2e06`. Both returned
  `pass-with-risks` with no material finding, and their conclusions were not
  read until both had submitted.
- Reviewer A artifact:
  `docs/reviews/pr-61-timeout-rereview-a-20261203-123634.md`, SHA256
  `06e49fc2b583e93b04ad192636fe971176cb57d2ba8966e400b3460661835ed3`.
  Its git/test/actionlint permission limits were recorded honestly.
- Reviewer B artifact:
  `docs/reviews/pr-61-timeout-rereview-b-20261203-124329.md`, SHA256
  `4be98e9419f7401860764d8d26e2793168c84a95c3c5f83ea508985a77b352fb`.
  It independently ran the 91-test suite, actionlint 1.7.12 and diff check.
- Final exact-head hosted run
  [47037869954](https://github.com/zh94695424/one-call/actions/runs/47037869954)
  completed successfully for head `55e56a55...`:
  - `classify`: SUCCESS.
  - `fast-java`: SUCCESS, 1m27s.
  - `fast-contracts`: SUCCESS.
  - `full-runtime` job `144018617659`: SUCCESS for every step, including
    container-smoke assertion, default/opt-in JAR smokes, production dependency
    firewall, attestation and current-attempt artifact upload.
  - `full-evidence` job `144040787226`: SUCCESS and resolution
    `FULL EXECUTED`.
- The successful full run retained exact inventories of 145 classes / 1,304
  unit methods and 54 classes / 826 integration methods.
- Current artifact `pa48-full-evidence-47037869954-1` contains one
  `evidence.json`, 660 bytes / SHA256
  `10adb59238add77df0aed06b986249dddd2d2bf04e3dabaf35f20207724a172a`,
  recording:
  - run `47037869954`, attempt `1`, job `144018617659`;
  - artifact `15690281366`;
  - base `39f8fdf9...`, head `55e56a55...`, tested SHA
    `35bb1aea4d488e3b689e2f50c7c4b029d2085b0c`;
  - runtime tree
    `cab30b13fdcbffb56bd6db1e6781f2f6faa0592d24b6de428c97f6c16222110e`;
  - workflow blob `489ce261190148171c7c67e51147577bd69397f5`.
- Before closeout, `refs/heads/codex/pa48-ci-validation-layering` and
  `refs/pull/61/head` both resolved to the hosted-checked head.
- This is a hosted validation claim for the exact candidate, not production
  readiness.

## Documentation and finding status

- Plan and correction artifacts:
  `docs/gateflow/pa48-ci-validation-layering-plan.md`,
  `docs/gateflow/pa48-ci-validation-layering-plan-fix-1.md`.
- Slice, fix and recovery artifacts:
  `docs/gateflow/pa48-ci-validation-layering-s1-implementation.md`,
  `docs/gateflow/pa48-ci-validation-layering-s1-implementation-blocker-1.md`,
  `docs/gateflow/pa48-ci-validation-layering-s2-implementation.md`,
  `docs/gateflow/pa48-ci-validation-pr-fix-1.md`, and
  `docs/gateflow/pa48-ci-validation-timeout-fix-1.md`.
- Plan, code, aggregate and PR review/re-review artifacts are committed under
  `docs/reviews/`.
- All accepted plan, slice, aggregate, PR-review and timeout-recovery findings
  are fixed and independently re-reviewed. `PA48-PR-FIX-1` is `已修复`. The
  timeout recovery is accepted. No accepted finding or blocking open question
  remains.

## Remaining risks and ownership

| Risk | Classification and owner/destination |
| --- | --- |
| The verified reuse branch (`FULL REUSED`) was not exercised end-to-end by this run | Fail-closed residual; Controller/CI. The run legitimately used `FULL EXECUTED` because the workflow blob and tree required fresh execution. A future docs-only descendant must prove hosted reuse without weakening provenance. |
| Runs-list metadata may omit PR/repository fields and prevent reuse | Fail-closed residual; CI implementer/Controller. Missing metadata forces full execution and cannot create false-green. Monitor through hosted reuse validation. |
| Conflicted or merge-fallback heads may fail the attestation preconditions rather than reuse | Fail-closed operational residual; Controller/CI. Use manual full recovery and document the incident when encountered. |
| A degraded hosted runner may still exceed 120 minutes | CI/Controller operations. The configured bound is now 120 minutes; another timeout requires a separate measured decision rather than a premature green claim. |
| No branch protection or repository ruleset currently requires these check names | Repository owner/Controller. Gateflow evidence remains independent of administrative enforcement. |
| PR-body test/check text predates the final 91-test suite and hosted green run | Documentation-only residual; Controller/user before merge. It under-reports the final evidence and does not overclaim success. No external PR-body edit was performed under the no-external-mutation boundary. |

No unclassified residual risk remains. No GitHub issue is associated with PA48;
no closing keyword, issue closeout comment or issue mutation is applicable.

## Completion and next entry

- `draft-PR-pass` is accepted from independent reviews, the accepted PR
  re-review commit, final push, all-five-job exact-head hosted success, the
  immutable full artifact and `FULL EXECUTED`.
- PA48 is complete at `final closeout pass`.
- No merge, approval, mark-ready action, reviewer request, external comment,
  issue mutation or branch deletion was performed.
- After the user merges PR #61, fetch the updated `origin/main`, verify the merge
  commit, create a fresh managed worktree and `codex/` branch from that merge,
  preserve existing worktrees/private helper files, reread
  `docs/gateflow/project-execution-control.md`, and start a fresh Phaseflow goal
  confirmation for the next bounded work unit.
- This closeout does not authorize or define a PA49 scope. Do not start the next
  work unit from this unmerged branch or inherit PA48 goal authorization.
