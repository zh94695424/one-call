# PA48 timeout recovery — independent PR re-review A

## Identity, scope, base, coverage, manifest

- Task: `pa48-timeout-rereview-a-ds-20261203-01`.
- Reviewer/provider/runtime: Reviewer A; Claude Code; DeepSeek `ds`
  (`deepseek-flash[1m]`).
- Mode: `deepreview`, current-changes mode, independent PR re-review only.
- Worktree: `/mnt/c/Temp/pa48-timeout-rereview-a-20261203-1229`.
- Detached checkpoint (frozen candidate): `6aeb1b4e9d69e816e51e1e8cbd2d9ef3611a2e06`.
- Global base: `39f8fdf9fcf29cfcb73c9faa2a4f025fd3b5dee9`.
- Prior reviewed head: `57ce991a44b7d1f904f19e5cbe2007e39bbe96ab`.
- Frozen fix range: `57ce991a44b7d1f904f19e5cbe2007e39bbe96ab..6aeb1b4e9d69e816e51e1e8cbd2d9ef3611a2e06`.
- PR: `zh94695424/one-call#61` (remote intentionally still at prior head; no
  remote existence is required for this checkpoint).
- Confirmed intent accepted as binding: raise only `full-runtime.timeout-minutes`
  90 → 120 after three exact-head hosted cancellations at the 90-minute hard
  limit while PostgreSQL 16 Testcontainers work was still active; keep every
  other byte, check, command, permission, event, concurrency, resolver and
  timeout unchanged. This is not a hosted-green claim.
- No `AGENTS.md` / `CLAUDE.md` / `.github/*.md` repository instruction file was
  found in the worktree.

Coverage read in full or by targeted inspection: `.github/workflows/ci.yml`
(top-level graph, all five job headers, `full-runtime` step inventory,
smoke/firewall/attest/upload tail), `.github/scripts/test_ci_validation.py`
(job split, exact events/permissions/timeouts test, body-fingerprint tests,
resolver timeout test, weakening scan), `.github/scripts/ci_validation.py`
(fail-closed resolver/attest points), `docs/operations/ci-validation-layering.md`,
`docs/gateflow/pa48-ci-validation-timeout-fix-1.md`, and the PA48 section of
`docs/gateflow/project-execution-control.md`. No peer reviewer path or current
peer conclusion was read.

Candidate evidence hashes (SHA256, computed with `sha256sum`):

| Path | SHA256 |
| --- | --- |
| `.github/workflows/ci.yml` | `48f7297392ca9e94809840e9d250c0d4cedd862dbbaf3ce57f9d4f84f09a5cab` |
| `.github/scripts/test_ci_validation.py` | `1dabd7122f6222d31c9216d3fbce1b7c5d9a431b1bdf1ca87588c6067416230a` |
| `docs/operations/ci-validation-layering.md` | `da3e8ba8c417ccb701fb184255ae97c51d6e107453f19b7d8f8d642c163f7b8e` |
| `docs/gateflow/pa48-ci-validation-timeout-fix-1.md` | `4d0003093e09cf6497958af343ecaa39574bd00cb8a60ba393f30f6da5bbcad5` |

## Timeout projection: source → contract test → operations documentation

All three projections agree on 120 and on every non-full timeout:

| Projection | Location | Observed |
| --- | --- | --- |
| Workflow source | `.github/workflows/ci.yml:82` | `    timeout-minutes: 120` under `full-runtime:` (job header line 78) |
| Contract test | `.github/scripts/test_ci_validation.py:314-315` | `("classify", 5), ("fast-java", 25), ("fast-contracts", 25), ("full-runtime", 120), ("full-evidence", 5)` |
| Operations contract | `docs/operations/ci-validation-layering.md:18` | `| full-runtime | 120 minutes | Docker, full Maven verify, ... |` |

Other job timeouts remain the required 5/25/25/5:

| Job | Timeout line | Value |
| --- | --- | --- |
| `classify` | `ci.yml:16` | 5 |
| `fast-java` | `ci.yml:42` | 25 |
| `fast-contracts` | `ci.yml:3932` | 25 |
| `full-evidence` | `ci.yml:3914` | 5 |

`timeout-minutes:` occurs exactly five times in the workflow (lines
16/42/82/3914/3932). A `\b90\b` search of `ci.yml`,
`test_ci_validation.py` and the operations document returned no matches; the
only `120` matches are the intended timeout and pre-existing unrelated numbers
(e.g. `1120` in an assertion). The `full-runtime` timeout is therefore the only
value changed among the five jobs.

## Preservation audit (no removal, skip or weakening observed statically)

- `full-runtime` graph unchanged: `needs: [classify]` (79), fail-open-to-full
  `if:` (80-81), and job-level `concurrency` with
  `cancel-in-progress: true` (83-85). Exactly one `    concurrency:` exists in
  the workflow, on `full-runtime`.
- `full-runtime` required step inventory intact: checkout, `setup-java`
  Temurin 21.0.13+9.0.LTS, `assert toolchains and jdk pin`, `require docker
  daemon` (`docker info`), `build, module checks, container smoke`
  (`./mvnw -B -ntp -Pcontainer-smoke verify`), `assert container smoke actually
  ran`, `default and opt-in web jar smokes` (3263), `production jar dependency
  firewall` (3443), `attest completed full validation` (3899/3901),
  `upload current-attempt full evidence` (3902-3908). Ordering
  firewall → attest → upload is preserved.
- Complete-inventory assertions remain: `1304` Surefire / `145` classes,
  `826` Failsafe / `54` POM includes at `ci.yml:214-215`, `3240-3260`; the
  operations contract still states 145/1,304 and 54/826.
- Publication/security surfaces unchanged: one `actions/upload-artifact@v4`,
  no `download-artifact@`, no `actions/cache@`, `if-no-files-found: error`,
  `retention-days: 30`, no `overwrite:`. No `continue-on-error`, `secrets.`,
  `pull_request_target`, `workflow_run:`, `skipTests`, `-Dskip` or
  `assertTrue(True)` in the workflow.
- Permissions/events: top-level `permissions: contents: read`; only `classify`
  and `full-evidence` add `actions: read`; `GH_TOKEN:` occurs exactly twice.
  The trigger header matches the exact accepted `workflow_dispatch` / `push:
  [main]` / `pull_request` activity list.
- Contract test integrity: the test file statically declares exactly **91**
  `def test_` methods (matching the required 91-test suite size) and contains
  no `skipTest`, `@unittest.skip`, or trivial `assertTrue(True)`. The exact
  header assertion, per-job timeout tuple, body-fingerprint tests (six
  `full-runtime` `run` bodies plus whole-job `fast-contracts` SHA256) and
  resolver timeout test are all present in source.
- Fail-closed resolver present: `resolve` at `ci_validation.py:507` and the
  `verification failed ...; full recovery required` path at
  `ci_validation.py:597`; `full-evidence` still runs under `always()` and still
  consumes `toJSON(needs)`.
- Evidence reuse cannot silently absorb this change: the workflow blob changed,
  and the new `docs/gateflow/pa48-ci-validation-timeout-fix-1.md` is not in the
  narrow docs allowlist (`docs/reviews/*`, Control, `pa*-final-closeout`), so
  the diff is runtime-sensitive and full execution is required. No stale origin
  can satisfy the current workflow-blob/identity checks.

## Findings

No material defect found. `未发现实质性问题`.

Concrete observations (non-material, recorded for completeness):

- Entry: fix-artifact wording. Input: `docs/gateflow/pa48-ci-validation-timeout-fix-1.md:54`
  ("Workflow CRLF and test/docs LF were preserved"). Branch: line-ending claim.
  Location: fix artifact prose. Expected: describe canonical blob EOL or
  working-tree bytes explicitly. Actual: the frozen WSL working tree is
  uniformly CRLF for `ci.yml` (4002/4002 lines contain CR), the test file
  (1235/1235) and the operations document (216/216). Direct evidence: `grep -c`
  of CR per file via Grep count mode. Impact: wording only; the Python contract
  reads with universal newlines, so `\n` assertions are unaffected, and the
  author's byte-baseline replacement audit implies no mass EOL rewrite.
  Actionable fix: none required for this fix; future artifacts should state
  "blob-normalized EOL." Risk: low/none. Severity: informational.
- Entry: actionlint availability prose. Input: fix artifact line 93 says
  actionlint is "unavailable on PATH." Evidence: Controller's Control record
  (lines 658-661) says it ran actionlint 1.7.12 at
  `/mnt/c/Temp/actionlint-1.7.12/actionlint` with exit 0. These are consistent
  (the author did not run it; the Controller did). No defect. Severity:
  informational.

## Adversarial pass

- Timeout/cancellation semantics: `timeout-minutes` is the GitHub job wall
  clock. 120 minutes remains well under GitHub-hosted job limits; only the
  cancellation horizon moves. A canceled `full-runtime` still produces no
  attest/upload and `full-evidence` still fails closed; raising the value cannot
  convert a cancelled or incomplete attempt into evidence.
- Fail-closed: unchanged. `full-evidence` retains `always()` and
  `NEEDS_JSON`; a `cancelled`/failed full result still forces "full recovery
  required," exactly as observed in prior attempts 1-3.
- Evidence reuse: no reuse loophole is created. The workflow-blob change plus
  the new non-allowlisted gateflow artifact force a fresh full run; the
  classifier may choose full without reuse. No old artifact is promoted.
- Concurrency: `cancel-in-progress: true` on the PR/ref group is unchanged. A
  longer-running full candidate remains cancelable by a newer `synchronize`;
  this is the pre-existing bounded behavior and still requires Controller
  reconciliation of the final candidate—no new guarantee is implied.
- Sufficiency of 120 minutes: **not proven.** Prior accepted full execution
  completed in about 1h09m57s; the three later attempts were still inside the
  Testcontainers/core step at the 90-minute limit. An extra 30 minutes is a
  plausible bounded recovery, but a degraded hosted environment could still
  exceed 120. Only a new exact-head hosted run can establish `FULL EXECUTED`.
- Resource/feedback effects: a genuinely hung suite can now consume up to 120
  minutes before cancellation (30 more than before), and a full candidate holds
  its concurrency group longer. Both are bounded and within authorized scope.

## Open questions

- Will a new exact-head hosted run complete within 120 minutes, including
  attest/upload and `FULL EXECUTED`? Pending; not observable offline.
- Does the frozen checkpoint exist remotely? Not required by the task; the
  remote PR intentionally remains at the prior head.

## Classified residual risks (owner / destination)

| Risk | Class | Owner / destination |
| --- | --- | --- |
| 120 minutes may still be insufficient on a degraded runner | medium, residual | Controller / CI; destination: next exact-head hosted `full-runtime` run |
| Independent `git diff` of fix range and changed-path set not executed in this session (git blocked; gitdir on `/mnt/d` outside allowed dirs; `/tmp` baselines unreadable) | medium, validation limit | Reviewer environment; destination: Controller's recorded `git diff --stat`/`--check` plus hosted `classify`/fast jobs; no new code action |
| 91-test suite not independently executed here (Bash permission layer denied `python3`); only static 91-method count confirmed | medium, validation limit | Controller / hosted `fast-java` step; destination: hosted run and Controller's recorded 91-test rerun |
| actionlint 1.7.12 not independently executed here (execution blocked; binary presence unconfirmed because exit codes are not surfaced) | low, validation limit | Controller; destination: recorded Controller actionlint run and hosted workflow parse |
| Longer cancellation horizon and runner occupancy; hangs surface later | low, operational | CI/Controller; destination: monitoring of hosted timings |
| Stale evidence reuse | none | Prevented by workflow-blob change + non-allowlisted artifact |

## Validation commands, logs and limits

Executed (static, read-only):

- `sha256sum` on the four candidate evidence files (hashes above): exit 0.
- Grep/read audit of `.github/workflows/ci.yml` (job graph, five
  `timeout-minutes`, step inventory, permissions/events/concurrency, absence of
  weakening markers, one upload/no download, firewall→attest→upload order).
- Grep/read audit of `test_ci_validation.py` (91 `def test_` methods; exact
  header/timeout tuple; six body hashes; resolver timeout; no skip/trivial
  assertions).
- Grep/read audit of `docs/operations/ci-validation-layering.md` (120-minute
  cell; 145/1,304 and 54/826 preserved) and the new fix artifact / Control PA48
  section.
- Targeted trailing-whitespace check on the changed timeout tokens: none found.
  Working-tree EOL is uniformly CRLF (checkout artifact); canonical blob EOL
  could not be independently inspected without git.

Not run (reported honestly, not passed):

- **Complete 91-test offline helper suite — NOT RUN.** Every attempt
  (`python3 -B -m unittest discover -s .github/scripts -p test_ci_validation.py`,
  including via a subagent) was blocked by the session permission layer with
  `This command requires approval`. No pass/fail is claimed. Static count is 91
  test methods.
- **actionlint 1.7.12 against `.github/workflows/ci.yml` — NOT RUN.**
  `/mnt/c/Temp/actionlint-1.7.12/actionlint` execution was blocked with
  `This command requires approval`; binary presence could not be confirmed
  because the Bash wrapper does not surface nonzero exit status
  (control probes of nonexistent paths returned identically). Controller's
  recorded actionlint result is cited, not independently reproduced.
- **git status / log / diff / diff --check / changed-path audit — NOT RUN.**
  Git commands require approval, and the links gitdir
  (`/mnt/d/codex-call/.git/worktrees/pa48-timeout-rereview-a-20261203-1229`) is
  outside the session's allowed working directory. The author's recorded
  `/tmp/pa48-timeout-fix1-audit` baselines could not be read (`find`/`sha256sum`
  on `/tmp` blocked; `test` probes are status-blind here). The "only the three
  one-line replacements plus the new artifact changed" claim therefore rests on
  the author/Controller records and on the static invariants above, not on an
  independent diff.
- Hosted execution — NOT RUN. No `FULL EXECUTED`, no hosted green and no
  exact-head result is claimed. The next hosted run remains pending.

Tooling note: the `deepreview` skill file documented at
`/mnt/c/Users/Administrator/.codex/skills/deepreview/SKILL.md` was outside the
session's allowed directories and could not be opened. This artifact follows
the required Deepreview element set (scope/base/coverage/manifest; findings
with entry/input/branch/location/expected/actual/direct-evidence/impact/actionable
fix/risk/severity; open questions; classified residual risks with
owner/destination; validation commands/logs/limits).

## Verdict

`pass-with-risks`.

The frozen candidate is a correct, internally consistent exact timeout-only
recovery: the `full-runtime` timeout is 120 in the workflow source, the exact
contract test, and the operations table, while all other job timeouts remain
5/25/25/5 and no step, assertion, inventory, smoke, firewall, attest/upload,
permission, event, concurrency or resolver behavior was found removed, skipped
or weakened. The remaining risks are the unproven sufficiency of 120 minutes and
the independent git/suite/actionlint executions that this sandbox could not run;
the next exact-head hosted run is still required and remains pending.
