# PA55 CI validation layering timeout documentation repair — plan

## 1. Authority, goal and success signals

- Task: `pa55-plan-gpt-20261227-133500`; provider: GPT through Codex CLI.
- Work unit: `PA55-ci-validation-layering-timeout-doc`; gate: `plan`.
- Branch: `codex/pa55-ci-timeout-doc`; goal-confirmation checkpoint:
  `8dbf9c6b223d058e8fc69841210c4bc3b9d2a45c`.
- Binding authority: the active PA55 goal-confirmation record in
  `docs/gateflow/project-execution-control.md:44`, not the historical PA54 record
  or the older branch label in Control's header.
- Goal: repair the single active documentation discrepancy in
  `docs/operations/ci-validation-layering.md:18`: change only the `full-runtime`
  timeout cell from `120 minutes` to `180 minutes`. Preserve every other byte.
- Success: the operations contract matches the existing workflow and Python
  contract assertion; no stale active `120 minutes` text remains in that document;
  protected files remain unchanged; byte, whitespace and exact-scope checks pass.
  Existing merged-main evidence stays in PA55 Gateflow/Control records. Independent
  A/B reviews must pass without a material finding at their authorized gates;
  this plan does not perform or claim those reviews.

## 2. Direct evidence and first-principles judgment

| Read-only source | Observed fact | Consequence |
| --- | --- | --- |
| Operations document, line 18 | The `full-runtime` timeout cell uniquely says `120 minutes`. | Replace this cell once, retaining the rest of the row and file. |
| `.github/workflows/ci.yml:78`–`:82` | The `full-runtime` job has `timeout-minutes: 180`. | Workflow is already correct; do not edit it. |
| `.github/scripts/test_ci_validation.py:308`–`:315` | `test_exact_events_permissions_timeouts` expects `("full-runtime", 180)`. | Test is already correct; do not edit or rerun the suite. |
| Active PA55 Control record | PA54 merged-main execution succeeded with the 180-minute budget. | Preserve recorded evidence, not a new execution requirement. |

PA54 PR #67 merged as `77206e4e2078b16281a26f861b616c155d1b0f03` on
2026-12-27 at `04:12:31Z`. Per the binding Control record, push run `52055194974`
completed successfully at `2026-12-27T06:38:16Z`; `classify`, `fast-java`,
`fast-contracts`, `full-runtime` and `full-evidence` all passed. `full-runtime`
ran from `2026-12-27T04:12:58Z` to `2026-12-27T06:37:57Z` (2:24:59), then
`full-evidence` passed. These are already-observed implementation facts supplied
by Control, not a hosted run independently fetched or rerun by the planner and
not proof of any future candidate's outcome.

The failure is documentary drift, not missing runtime behavior. Aligning the
single consumer-facing cell with two agreeing executable contracts is sufficient.
Adding a validator, modifying the timeout, or re-executing runtime tests would
not improve the byte-level proof of this repair and is outside the confirmed goal.

## 3. Goal and design-document alignment

The design source is `docs/12-technology-stack-and-system-architecture.md`.
Its §1.2 describes a modular monolith, independent asynchronous workers and IVR
media nodes. Its §14.1 describes testing responsibilities (including Java module
tests and integration testing), and §14.2 describes broad delivery gates:
static/unit/module checks, migrations/integration/OpenAPI checks, image/security
checks and environment regressions. It does **not** prescribe the five-job CI
topology or a 120/180-minute `full-runtime` budget. Those details come from the
current workflow, Python assertion and confirmed PA55 authority, not an invented
architecture requirement. Correct documentation supports repeatable, auditable
delivery without changing those gates, architecture or coverage. No design-source
edit is needed, and PA55 does not implement the design's broader delivery roadmap.

## 4. Scope, documentation decision and exact allowlist

The sole coherent implementation slice, S1, may write exactly:

1. `docs/operations/ci-validation-layering.md` — existing operations contract;
   one timeout cell, no other bytes, mode or file-type change.
2. `docs/gateflow/pa55-ci-validation-layering-timeout-doc-implementation.md` — new
   required implementation report with validation and existing merged-main evidence.

This plan, independent review artifacts and eventual closeout artifacts are gate
outputs, not implementation product files. Their existence does not expand S1's
allowlist. Control is controller-owned and read-only for the implementer; any
later Control bookkeeping belongs to the Controller at the authorized gate.

Documentation decision: edit the existing operations contract in place, without a
new contract page, run ID, evidence paragraph, changelog, reflow or historical
correction. Keep the transient run ID and timestamps only in PA55 Gateflow/Control
records (this plan and the implementation report included).

Non-goals: no workflow, Python contract test, Java registry, production/test
source, POM/dependency, migration/schema, OpenAPI, runtime or historical artifact
change. No new validator/automation/CI behavior, hosted rerun, test broadening,
future-slice work or unrelated documentation cleanup. Do not execute Maven,
containers, Python suites or hosted CI for this correction.

## 5. S1 — repair the timeout cell and report proof

**Slice count: one.** This is one independently verifiable documentation contract
correction. Its evidence report is bookkeeping for the same correction, not a
second behavior. Control specifies no PA55 slice-count override; the Gateflow
default favors the fewest behaviorally verifiable slices, normally no more than
three. No independent safety boundary justifies another slice or a file/layer split.

At implementation entry, after independent plan review and explicit gate
authorization:

1. Confirm the branch and accepted checkpoint ancestry, inspect index/working-tree
   status, and record the exact pre-existing untracked/dirty state. Stop on
   unexpected tracked edits or source/hash mismatch; never clean or revert another
   owner's work. This planning checkout has a pre-existing untracked zero-byte
   `.codex` file; preserve it and do not count it as PA55 output.
2. Confirm the raw-byte baseline hashes below before editing. The operations
   document is UTF-8 with CRLF, 13,117 bytes and 216 CRLF endings. Preserve that
   representation; do not use a text rewrite that normalizes line endings.
3. Replace exactly one byte sequence
   ``b'| `full-runtime` | 120 minutes |'`` with
   ``b'| `full-runtime` | 180 minutes |'``. The changed character is `2` → `8`;
   the document length, row remainder and all other bytes stay identical.
4. Run only the bounded validations in §6. Write the implementation report using
   the format in §7, recording the already-observed merged-main evidence and
   actual local outcomes. Recheck final scope and whitespace including the report.
5. Stop at implementation return for independent review; do not self-approve,
   commit, stage, push, create/merge a PR, mark ready, request reviewers or comment
   externally under this plan's authoring authorization.

## 6. Validation commands and exact assertions

Run from the repository root. Standard `git` commands assume functional checkout
metadata. In this WSL checkout `.git` points to the Windows path
`D:/codex-call/.git/worktrees/codex-call51`; ordinary Git currently fails to resolve
it. Use this process-local read-only mapping here, without editing `.git` or Git
configuration (omit the two path exports in a checkout where Git already works):

```sh
export GIT_DIR=/mnt/d/codex-call/.git/worktrees/codex-call51
export GIT_WORK_TREE="$PWD"
export GIT_OPTIONAL_LOCKS=0
git branch --show-current
git merge-base --is-ancestor 8dbf9c6b223d058e8fc69841210c4bc3b9d2a45c HEAD
git status --short --untracked-files=all
git diff --cached --name-status
git diff --name-status
sha256sum docs/operations/ci-validation-layering.md .github/workflows/ci.yml .github/scripts/test_ci_validation.py
```

Entry expectations: branch as specified in §1, ancestry exit 0, no unexplained
tracked/index changes, and raw SHA-256 values:

| File | Before SHA-256 |
| --- | --- |
| Operations document | `da3e8ba8c417ccb701fb184255ae97c51d6e107453f19b7d8f8d642c163f7b8e` |
| Workflow | `0967ec89a1d71f850142159180938cf736f7aea1406acd833c14aa032dae6f7f` |
| Python contract test | `cd28c96fce9c9e23e024bd8614737736de9dc30da7c7b576912aaa1fc6551fca` |

After the cell edit, use this inline, read-only byte assertion (not a new repository
validator or a Python test-suite execution):

```sh
python3 -B - <<'PY'
from hashlib import sha256
from pathlib import Path

data = Path('docs/operations/ci-validation-layering.md').read_bytes()
old = b'| `full-runtime` | 120 minutes |'
new = b'| `full-runtime` | 180 minutes |'
assert data.count(new) == 1
assert old not in data and b'120 minutes' not in data
assert len(data) == 13117 and data.count(b'\r\n') == 216
assert sha256(data).hexdigest() == '96d30bc6b0eb3585029cb8e78bb59771e15728f75589352d9c4996e3462c1443'
assert sha256(data.replace(new, old, 1)).hexdigest() == 'da3e8ba8c417ccb701fb184255ae97c51d6e107453f19b7d8f8d642c163f7b8e'
for filename, expected in (
    ('.github/workflows/ci.yml', '0967ec89a1d71f850142159180938cf736f7aea1406acd833c14aa032dae6f7f'),
    ('.github/scripts/test_ci_validation.py', 'cd28c96fce9c9e23e024bd8614737736de9dc30da7c7b576912aaa1fc6551fca'),
):
    assert sha256(Path(filename).read_bytes()).hexdigest() == expected, filename
print('PASS: exact cell replacement; all other operations bytes and both CI inputs unchanged')
PY
git diff --check
git diff -- docs/operations/ci-validation-layering.md
git diff --name-status
git diff --cached --name-status
git status --short --untracked-files=all
```

Expected: byte assertions pass; tracked diff shows exactly one removed row and
one added row, differing only by `120 minutes` → `180 minutes`; `git diff --check`
exits 0. No workflow/test hash change, no other tracked product diff, no staged
change. Compare status against entry: S1 adds only the required implementation
report and changes the operations document; preserve all pre-existing gate outputs
and `.codex`. Investigate any other new/modified/deleted/renamed path rather than
widening scope. Historical references to 120 outside the operations document are
not stale active contracts and must not be cleaned up.

Because a newly untracked report is not covered by `git diff --check`, also run:

```sh
git -c core.autocrlf=false diff --no-index --check -- /dev/null docs/gateflow/pa55-ci-validation-layering-timeout-doc-implementation.md
```

Expected: no whitespace diagnostics; exit 0 or the `--no-index` new-file difference
exit 1 is acceptable only with no diagnostics. Any whitespace diagnostic or other
exit is a failure. The command-local setting avoids checkout-conversion warnings
without changing repository configuration or file bytes.
Record commands, exits and scope observations in the report. These checks establish
documentation consistency only, not fresh runtime or hosted-green evidence.

## 7. Risks, completion report and next gate

- Blocking product/design questions: none; do not invent additional goals.
- CRLF normalization or accidental row reflow: implementer owns prevention;
  reverse-replacement and pinned raw hashes are the acceptance proof.
- Checkout metadata mismatch: implementer uses the process-local mapping above;
  unresolved metadata/checkpoint drift goes to Controller, without repository repair.
- Existing untracked `.codex`: environment/Controller ownership, preserve unchanged;
  it is not an implementation deliverable or permission to modify it.
- Independent A/B review outcomes: Controller/reviewers own subsequent authorized
  gates. Existing hosted evidence is preserved, not rerun; future candidate
  reconciliation remains Controller-owned and outside this work unit's authoring.

Implementation report format: task label/provider; branch and accepted checkpoint;
S1 result; exact changed-file list; before/after operations hashes and unchanged CI
hashes; commands/exits/assertions and scope/status comparison; the PA54 merge SHA,
existing push run, five successful jobs and full-runtime timestamps from §2;
residuals with owners/destinations; explicit no external-action statement; next
entry point `independent code review`. Do not claim review acceptance or fresh CI.

Planning completion reports artifact path/SHA-256, exact files changed, one-slice
rationale, actual self-checks, residual owners and next entry point
`independent plan review`. Stop after writing/self-checking this plan. No
implementation, review execution, commit, push or external action is authorized.
