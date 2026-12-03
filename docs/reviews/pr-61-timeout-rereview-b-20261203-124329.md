# Code Review — PA48 timeout recovery (Reviewer B)

## Identity and boundary

- Provider/runtime/task: OpenAI / Codex CLI / `gpt56terra` / `pa48-timeout-rereview-b-gpt56terra-20261203-01`.
- Gate: independent PR re-review B, `deepreview` current-changes mode applied manually because the named `deepreview` skill is not installed in this environment.
- Repository/worktree: `/mnt/c/Temp/pa48-timeout-rereview-b-20261203-1229`.
- Frozen checkpoint: `6aeb1b4e9d69e816e51e1e8cbd2d9ef3611a2e06` (detached HEAD).
- PR: `https://github.com/zh94695424/one-call/pull/61`; global base `39f8fdf9fcf29cfcb73c9faa2a4f025fd3b5dee9`; prior reviewed head `57ce991a44b7d1f904f19e5cbe2007e39bbe96ab`.
- Review range: `57ce991a44b7d1f904f19e5cbe2007e39bbe96ab..6aeb1b4e9d69e816e51e1e8cbd2d9ef3611a2e06`.
- Output: this file is the only path written by this review. No source, test, workflow, operations contract, Control, PR, branch, issue, reviewer assignment, or external system was mutated. Pre-existing untracked `.codex` was not touched.

## Coverage

- Repository instructions: no `AGENTS.md` was present in the repository or applicable parent search; no local deepreview skill was available. The repository’s existing review-artifact structure and the user’s frozen scope governed this review.
- Complete base-to-candidate diff inventory: 26 paths, 5,645 insertions and 28 deletions, including the PA48 helper/workflow, plans, operations contract, Control, and historical evidence/review artifacts. The complete workflow and helper were read, and the business implementation was regression-checked against the prior reviewed head rather than re-adjudicated outside the frozen timeout fix.
- Narrow fix diff: exactly five paths: three one-line replacements, the new timeout-fix artifact, and the appended Control record. No deletion or rename occurred.
- Relevant canonical surfaces read: `.github/workflows/ci.yml`, `.github/scripts/ci_validation.py`, `.github/scripts/test_ci_validation.py`, `docs/operations/ci-validation-layering.md`, `docs/gateflow/pa48-ci-validation-timeout-fix-1.md`, and the PA48 section of `docs/gateflow/project-execution-control.md`.
- The complete full-runtime body was checked for preservation: toolchain pins, Docker check, full Maven verify, container-smoke report/count/assertion block, report/security inventories, executable JAR checks, both JAR smokes, dependency firewall, attestation, and current-attempt artifact upload remain present and unchanged.
- Resolver and concurrency semantics were checked adversarially: current cancelled runs cannot resolve green; incomplete candidates do not replace a completed origin; reuse requires an exact verified origin; full execution requires successful full-runtime and empty origin fields; `cancel-in-progress: true` remains scoped to the full PR/ref lock.

## Exact timeout projection

| Surface | Result |
| --- | --- |
| `.github/workflows/ci.yml` | `full-runtime.timeout-minutes` is `120`; all other job timeouts remain `classify=5`, `fast-java=25`, `fast-contracts=25`, `full-evidence=5`. |
| `.github/scripts/test_ci_validation.py` | The exact contract expectation changes only `full-runtime` from `90` to `120`. |
| `docs/operations/ci-validation-layering.md` | The single `full-runtime` table cell changes only from `90 minutes` to `120 minutes`. |
| Artifact and Control | The new bounded-recovery artifact records the scope/evidence; Control records the checkpoint and keeps the next hosted gate pending. |

An exact byte-reconstruction audit passed for each existing target: replacing precisely one authorized old byte sequence in the prior-head file reproduced the candidate file byte-for-byte. Therefore no full command, step body, required runner step, assertion, inventory/count, JAR smoke, dependency firewall, attest/upload action, resolver behavior, permission, event, concurrency setting, or unrelated timeout was removed, skipped, weakened, or semantically changed.

## Findings

- No blocking or material implementation finding remains in the frozen timeout-only fix.
- `pass-with-risks` is appropriate rather than unconditional pass: the three hosted exact-head runs at 90 minutes demonstrate the original hard-limit cancellation, but do not prove that 120 minutes will complete the full PostgreSQL/Testcontainers workload. A future 120-minute cancellation or an independent runtime/test failure remains possible.
- The timeout increase does not weaken fail-closed behavior. A timeout/cancellation still prevents the full-runtime success job and current-attempt evidence; `full-evidence` still rejects cancellation, missing artifacts, stale/reused evidence, or failed fast jobs.

## Validation

- Complete offline helper suite: `python3 -B -m unittest discover -s .github/scripts -p 'test_ci_validation.py'` — `91` tests passed in `1.570s`.
- Pinned actionlint: `/mnt/c/Temp/actionlint-1.7.12/actionlint .github/workflows/ci.yml` — passed; version `1.7.12`.
- Whitespace: `git diff --check 39f8fdf9fcf29cfcb73c9faa2a4f025fd3b5dee9 6aeb1b4e9d69e816e51e1e8cbd2d9ef3611a2e06` — passed.
- Structural audit: five timeout declarations are present with `5/25/25/120/5` by job identity; the workflow retains the two `GH_TOKEN` uses and one full-runtime concurrency block. The narrow range has only the authorized three replacements plus artifact/Control additions.
- Frozen identity: `git rev-parse HEAD` equals `6aeb1b4e9d69e816e51e1e8cbd2d9ef3611a2e06`.

## Validation limits

- No hosted run was dispatched, rerun, fetched, or treated as green. The next hosted run remains pending and must complete classification, both fast jobs, `full-runtime`, and `full-evidence` with `FULL EXECUTED` before any hosted-green conclusion.
- The GitHub PR remote was intentionally not consulted; the requested checkpoint is local/frozen and is not required to exist remotely.
- Docker/Testcontainers, the full Maven runtime, JAR smoke execution, dependency firewall, attestation, upload, and GitHub artifact/API provenance were not executed locally. The offline suite exercises their contract and fail-closed fixtures only.
- The 120-minute bound is a bounded recovery authorized by the user, not proof of a performance margin or guarantee that the suite will finish before the new hard limit.

## Conclusion

**pass-with-risks**

The candidate is a safe exact timeout-only recovery: it raises only `full-runtime` from 90 to 120 minutes, aligns the exact contract test and operations table, preserves all other timeouts and all validation/evidence behavior, and keeps hosted completion pending.
