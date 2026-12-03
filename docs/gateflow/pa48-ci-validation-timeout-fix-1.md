# PA48 CI validation bounded timeout recovery — fix 1

## Identity and boundary

- Task: `pa48-ci-validation-timeout-fix1-gpt-20261203-01`.
- Date: December 3, 2026 (local timezone: Asia/Shanghai).
- Runtime/provider/model tier: Codex CLI / OpenAI / GPT implementation tier.
  The exact underlying model identifier is not exposed to this session.
- Gate: PA48 PR fix, bounded timeout recovery; author completion only, before
  independent re-review. This document does not approve or enter another gate.
- Branch: `codex/pa48-ci-validation-layering`; PR: `#61` in
  `zh94695424/one-call`.
- Verified local pre-edit HEAD: `57ce991a44b7d1f904f19e5cbe2007e39bbe96ab`.

## Confirmed scope and direct evidence

The confirmed goal is only to raise `full-runtime.timeout-minutes` from 90 to
120, with its existing exact test expectation and operations table aligned.
The unchanged complete suite receives 30 additional minutes, not less coverage.

Direct hosted evidence supplied by the Controller/user for final-head run
`46989176179` (not independently fetched by this offline implementation):

| Attempt | Observed result |
| --- | --- |
| 1 | `full-runtime` cancelled at the configured 90-minute hard limit; classification and both fast jobs succeeded. |
| 2 | `full-runtime` cancelled at the configured 90-minute hard limit; classification and both fast jobs succeeded. |
| 3 | `full-runtime` cancelled at the configured 90-minute hard limit; classification and both fast jobs succeeded. |

The supplied current job logs still showed active PostgreSQL 16 Testcontainers
migrations/tests immediately before cancellation. Repeated cancellation while
work remained active supports a bounded timeout recovery, not removing checks
or treating incomplete execution as success. These observations do not prove
that 120 minutes will suffice.

Non-goals: no sharding, skips, caching changes, reduced counts, weaker assertions,
older artifacts accepted as current proof, or changes to product code,
migrations, OpenAPI, application tests, accepted plans, reviews, Control, or
historical artifacts. No evidence resolver behavior changes are authorized.

## Exact authored paths and preservation proof

| Path and location | Only authorized change |
| --- | --- |
| `.github/workflows/ci.yml:82` | `full-runtime` job: `timeout-minutes: 90` becomes `timeout-minutes: 120`. |
| `.github/scripts/test_ci_validation.py:315` | Existing exact-timeout tuple: `("full-runtime", 90)` becomes `("full-runtime", 120)`. |
| `docs/operations/ci-validation-layering.md:18` | Only the `full-runtime` timeout cell changes from `90 minutes` to `120 minutes`. |
| `docs/gateflow/pa48-ci-validation-timeout-fix-1.md:1` | New author evidence artifact (this document). |

Before editing, `rg` found exactly one relevant occurrence in each of the three
existing files. Byte baselines were saved outside the repository under
`/tmp/pa48-timeout-fix1-audit`. A Python byte-equality audit required each edited
file to equal its baseline with exactly the single authorized replacement.
All three comparisons passed. Workflow CRLF and test/docs LF were preserved.
The tracked diff is three one-line replacements, plus this new artifact.

Since every other workflow byte is unchanged, every full command, assertion,
inventory/count, complete Maven suite, JAR build and both JAR smokes, dependency
firewall, attestation/upload step, permissions, events, and concurrency remain
unchanged. No tests were added, removed, or weakened. The evidence helper and
resolver were not edited; no old artifact is claimed as current proof.

Job parsing used the existing helper test's top-level job-splitting pattern,
required exactly five jobs, exactly one `full-runtime` job, and exactly one
job-level timeout per job. Results:

| Job | Verified timeout (minutes) |
| --- | --- |
| `classify` | 5 (unchanged) |
| `fast-java` | 25 (unchanged) |
| `fast-contracts` | 25 (unchanged) |
| `full-runtime` | 120 |
| `full-evidence` | 5 (unchanged) |

## Local validation commands and results

The checkout's Git pointer contains a Windows `D:/...` path. Git inspection
used these process-local overrides, without editing Git metadata/configuration:

```sh
export GIT_DIR=/mnt/d/codex-call/.git/worktrees/codex-call29
export GIT_WORK_TREE="$PWD"
```

- `git rev-parse HEAD` and `git branch --show-current`: match the identity above.
- `rg -n 'full-runtime|timeout-minutes|\b90\b|\b120\b' .github/workflows/ci.yml .github/scripts/test_ci_validation.py docs/operations/ci-validation-layering.md`:
  pre-edit occurrence audit found only the three relevant timeout projections.
- `rg -n 'timeout-minutes:' .github/workflows/ci.yml`: after editing, lines
  16/42/82/3914/3932 contain 5/25/120/5/25 respectively. Parsed job identity,
  rather than file order, confirms the table above.
- `python3 -B -m unittest discover -s .github/scripts -p test_ci_validation.py`:
  exit 0; `Ran 91 tests in 1.717s`; `OK`.
- `command -v actionlint`: unavailable on PATH. No version can be reported;
  actionlint against `.github/workflows/ci.yml` was not run. Nothing downloaded
  or installed; no external state mutated.
- `git diff --check`: exit 0, no whitespace errors. Git emitted existing
  LF-to-CRLF conversion warnings for some tracked files; this did not change
  their working-tree bytes or indicate whitespace failure.
- `git diff --stat -- .github/workflows/ci.yml .github/scripts/test_ci_validation.py docs/operations/ci-validation-layering.md`:
  three files, three insertions and three deletions.
- `git status --short --untracked-files=all -- . ':!.codex' ':!.codex/**'`:
  final scope is exactly the four authored paths plus the separately owned,
  pre-existing dirty `docs/gateflow/project-execution-control.md`.
- Python byte-replacement assertions and parsed-job timeout assertions: passed.
  Control SHA-256 matched its pre-edit fingerprint. The final changed-path set
  is checked against the exact allowlist plus that existing Controller path.
- `git diff --cached --quiet`: exit 0; nothing staged.

Control is read-only and remains unchanged by this task. Private `.codex` is
excluded from inspection and scope reporting. No repository generated output,
target, cache, or unrelated path is authored. The helper suite used `-B`.

## Residual risk and stop boundary

A 120-minute job may still exceed infrastructure duration. Local offline tests
and unchanged workflow bytes do not establish hosted green or `FULL EXECUTED`.
Only a new exact-head hosted run can establish `FULL EXECUTED`; the older run
and its artifacts are not current proof. The hosted complete runtime suite
has not been executed by this author session. Actionlint remains unavailable.

Author implementation is complete, with independent re-review still required.
No commit, push, PR creation/update/readiness change, approval, merge, reviewer
request/dispatch, external comment, issue mutation, workflow dispatch, or next
gate action is performed.
