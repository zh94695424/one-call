# PA53 CI full-runtime timeout — completed bounded implementation

## Retry completion and exact scope

- Task: `pa53-implementation-retry1-gpt-20261226-085309`.
- Implementation-entry and final HEAD:
  `201d754de96cdf0e9571b45fd949b632e885b94f`.
- Branch: `codex/pa53-ci-full-runtime-timeout`.
- Status: **implemented and locally validated; not committed**.
- `.github/workflows/ci.yml:82`: only `timeout-minutes: 120` changed to
  `timeout-minutes: 180` under `jobs.full-runtime`.
- `.github/scripts/test_ci_validation.py:315`: only
  `("full-runtime", 120)` changed to `("full-runtime", 180)` in
  `WorkflowContractTests.test_exact_events_permissions_timeouts`.
- This existing report is the only other changed path. The accepted plan,
  Control, validator helper, and all other tracked paths remain unchanged;
  index remains clean. Both source files retain their original CRLF bytes
  everywhere except the single authorized scalar replacement in each file.

## Workflow and test invariants

The accepted plan's embedded final audit passed unchanged, including raw-byte
snapshot comparison, unchanged HEAD/Control, YAML `BaseLoader` parsing,
exact five-job inventory, and all 91 original AST test identities. Parsed
timeouts are exactly `classify=5`, `fast-java=25`, `fast-contracts=25`,
`full-runtime=180`, and `full-evidence=5`.

The raw-byte comparison proves that triggers, permissions, runners, needs/if
graph, concurrency, pins, steps, evidence uploads, and every decoded command
remain unchanged. A separate comparison also verified the workflow header and
each job body against the retained baseline, allowing only the timeout scalar.
The exact job/inventory tests and frozen fast-contracts command/name/directory
assertions passed without changing their constants. The focused command
`python3 -B -m unittest discover -s .github/scripts -p 'test_ci_validation.py'`
exited **0**, reporting **Ran 91 tests in 1.504s; OK**, with no skips.

Frozen decoded evidence remains:

- fast-contracts job SHA256:
  `d577aac6384bd66ed71bf36b8a36a0ec2e6d2cd0947610ab29cccda610105d75`;
  eight decoded runs, unchanged.
- full-runtime has seven decoded runs; its first six SHA256 values remain,
  in order:
  `8143727d8befaa8dcb401919b35d07ea41eeeab1f20b2b07b734e8b4b05f2444`,
  `4c32d9892772d9b9ea466ddf678b974fceb79404511fad4fdfe177a3dec663e3`,
  `73c31634e01787727e3abbb00c3d7568e4052da5c68ceb5aec3e9b4d6221d54b`,
  `ef5a519aaf478e653449de1738069071ec21e7d8cf1c73f8b730aa9c70aba56f`,
  `c1295f0bfe96ae7a9fcbc4fc63b05d0e1e6a7a7bbaad32f4ba310e237cfe8d23`,
  `1a483552fb85de5198dcb6dd1dc18ee64965752faad5dc85e3cc552686d919fa`.
- Source inventory remains `unit_classes=177`, `unit_methods=1532`,
  `integration_classes=69`, `integration_methods=984`, total 2,516.
  This is an inventory assertion, not a new full-runtime execution claim.

## Retry baseline and byte-preserving patch

Immediately before source edits, the accepted baseline command was extracted
verbatim from the read-only plan and executed successfully. Its exported
`PA53_BASELINE_DIR=/tmp/pa53-pre-edit.fLjqkEBw` was retained in the **same
shell** through execution of the plan's verbatim final audit block, including
the focused suite and Git checks. It was never recaptured after source edits.
Retained manifest: `/tmp/pa53-pre-edit.fLjqkEBw/manifest.json`; raw source
snapshots: `ci.yml` and `test_ci_validation.py` in that directory. The manifest
records the entry HEAD above, source hashes below, and Control raw SHA256
`3485771ce45a6c3a50b4d5237b884b7e99c00b4d35b59ff25fa0330703baea95`.

External exact one-replacement CRLF copies were compared using
`git -c core.autocrlf=false -c core.attributesFile=<external-binary.attributes> diff --no-index --binary --no-ext-diff old new`.
The external attributes file contains `* -diff` and changes no repository
configuration. The resulting patch contains exactly two Git binary patches.
An external-copy rehearsal first passed `git apply --check`, then application
and exact raw-byte comparisons. Repository preflight/application then used
`git -c core.autocrlf=false apply --binary -p2 --check <source-binary.patch>`
and the same command without `--check`; both exited **0**. Every resulting
source byte equalled its baseline after exactly the authorized replacement.

Before that successful runner, an external rehearsal failed because patch
generation had inherited Git EOL filtering while application explicitly
disabled it. That runner exited **1** at the external-copy preflight and
never reached repository mutation. Its evidence and untouched baseline remain
at `/tmp/pa53-retry-evidence.MOEzccIL` and `/tmp/pa53-pre-edit.tvTjyz80`.
Setting `core.autocrlf=false` consistently for patch generation and application
resolved that preparation mismatch; a fresh baseline was captured while both
sources and the index were still clean. No source normalization or bulk rewrite
was used. The original blocked attempt is retained separately below.

## Commands, execution evidence, and hashes

All retry commands ran from
`/mnt/c/Users/Administrator/.codex/worktrees/pa53-ci-full-runtime-timeout/codex-call`,
with `GIT_DIR=/mnt/d/codex-call/.git/worktrees/codex-call26`, `GIT_WORK_TREE`
equal to that cwd, and `JAVA_HOME=/opt/jdk21`.

- Exact successful runner:
  `/tmp/pa53-retry-evidence.e3ndHRPu/implement.sh`.
- Invocation: `bash /tmp/pa53-retry-evidence.e3ndHRPu/implement.sh`, exit **0**.
- Complete commands, traced stdout/stderr, audit and suite output:
  `/tmp/pa53-retry-evidence.e3ndHRPu/implementation.log`.
- Baseline handoff: `/tmp/pa53-retry-evidence.e3ndHRPu/baseline-path.txt`.
- Applied patch: `/tmp/pa53-retry-evidence.e3ndHRPu/source-binary.patch`.
- Initial HEAD/branch/status assertions, clean tracked/index checks, embedded
  baseline/final audit, explicit frozen hash/job-body/inventory checks,
  `git diff --check`, `git diff --stat`, source diff, final status, and
  `git diff --cached --quiet` all exited **0**. Source diff is exactly two
  insertions and two deletions, one pair per authorized source file.
- `command -v actionlint` returned **1**; actionlint was unavailable and was
  neither installed nor run. This optional lookup did not fail the runner.
- Post-report commands, assertions, raw/LF report digest, and final status are
  retained in `/tmp/pa53-retry-evidence.e3ndHRPu/final-handoff.log`; its exact
  command script is `finalize.sh` in that directory. The report digest is
  external to avoid a self-referential hash.
- The first post-report runner stopped at an extra untracked-report
  `git diff --no-index --check /dev/null <report>` comparison, exit **1**,
  with only an LF/CRLF warning and no whitespace-error diagnostics. Its
  output is retained as `final-handoff-first.log` in the same evidence
  directory. The tracked-source `git diff --check` passed. Final handoff
  uses a direct read-only report trailing-whitespace check instead, avoiding
  the no-index difference exit status; no source changes were needed.

| Source | Baseline raw SHA256 | Final raw SHA256 | Final LF SHA256 |
| --- | --- | --- | --- |
| `.github/workflows/ci.yml` | `c593823e961bf16bf0495204a29d776b3bbbd2eb2a65c038c962200e8547d5a6` | `0967ec89a1d71f850142159180938cf736f7aea1406acd833c14aa032dae6f7f` | `bad10c08c62e25826b6f5c25ae5226fe9c54b5e065212a5f3758a68979eafb02` |
| `.github/scripts/test_ci_validation.py` | `0ea02e28115a36a747a7b67509ddc7cd7f6767efb9967fb214142165c7ee6151` | `cd28c96fce9c9e23e024bd8614737736de9dc30da7c7b576912aaa1fc6551fca` | `0bc71153680a5c96d681ae1b11a04203eed056d319c42213a201bda01353f33c` |

Accepted plan raw/LF hashes remain respectively
`aaa58f9e3ea6697a228fb3533c8abca4cb61d5771bcad3af96e5a88ec0806c7f` /
`05837b8777680833433476a960d0edc784b8f4e15c4c5e18933c13be0abc8531`.
Control LF hash remains
`64d790373fab4708197ce33d3c199f89823d7533f0e8ceabfaa6ec4adfbeb8be`.
Untouched `ci_validation.py` raw/LF hashes remain
`724527b6dad316bb42af8db23093bba22b8569283172797ae39ec30c55e972c5` /
`4b9afb76ef47823e3d792dd7352431d598503dd3647ce8e53a8e32b9c188699c`.
Baseline LF and entry HEAD-blob hashes are retained in the historical table
below and successful execution log; HEAD did not change.

## Final allowlist and limitations

The exact final changed-path allowlist is `.github/workflows/ci.yml`,
`.github/scripts/test_ci_validation.py`, and this existing implementation
report. No plan, Control, reviews, other docs, production, migrations,
OpenAPI, POM, or dependencies were edited. Nothing was staged, committed,
pushed, dispatched, reviewed, merged, or made into a PR. No full Maven verify
or hosted CI was run, and **no hosted-green claim is made**. Hosted
infrastructure can still exceed 180 minutes; the operations-documentation
discrepancy remains deferred to its separately authorized owner.

---

## Historical blocked attempt — retained unchanged below

The following sections describe only the prior attempt, not the completed
retry above. Their incomplete status and 120-minute observations are historical.

## Entry and disposition

- Task: `pa53-implementation-gpt-20261226-084145` / `PA53-ci-full-runtime-timeout`.
- Entry and current HEAD: `201d754de96cdf0e9571b45fd949b632e885b94f`.
- Branch: `codex/pa53-ci-full-runtime-timeout`.
- Status: **incomplete; stopped before source edits**. Neither authorized
  replacement was applied. This report is the only changed repository path.
- All commands ran from
  `/mnt/c/Users/Administrator/.codex/worktrees/pa53-ci-full-runtime-timeout/codex-call`.
- Explicit runner environment: `GIT_DIR=/mnt/d/codex-call/.git/worktrees/codex-call26`,
  `GIT_WORK_TREE` equal to the cwd above, `JAVA_HOME=/opt/jdk21`.

## Baseline and authority

The complete accepted plan and relevant Control sections were read. The entry
worktree and index were clean. The plan's embedded baseline command was executed
verbatim via shell `eval` extracted from its fenced block, before patching.
Capture succeeded (exit 0), recording raw working-tree bytes, actual HEAD and
the raw Control hash in:

- Baseline directory: `/tmp/pa53-pre-edit.wKcQuxf1`.
- Manifest: `/tmp/pa53-pre-edit.wKcQuxf1/manifest.json`.
- Snapshots: `ci.yml` and `test_ci_validation.py` in that directory.
- Retained environment value: `PA53_BASELINE_DIR=/tmp/pa53-pre-edit.wKcQuxf1`.
- Accepted plan raw SHA256:
  `aaa58f9e3ea6697a228fb3533c8abca4cb61d5771bcad3af96e5a88ec0806c7f`.
- Accepted plan LF SHA256:
  `05837b8777680833433476a960d0edc784b8f4e15c4c5e18933c13be0abc8531`.
- Control raw SHA256:
  `3485771ce45a6c3a50b4d5237b884b7e99c00b4d35b59ff25fa0330703baea95`.
- Control LF / HEAD-blob SHA256:
  `64d790373fab4708197ce33d3c199f89823d7533f0e8ceabfaa6ec4adfbeb8be`.

The baseline has not been recaptured, replaced or deleted and is retained for
handoff together with external execution evidence.

## Intended replacements and blocking result

The only intended source replacements were:

1. `.github/workflows/ci.yml:82`, under `jobs.full-runtime`:
   `timeout-minutes: 120` -> `timeout-minutes: 180`.
2. `.github/scripts/test_ci_validation.py:315`, in
   `WorkflowContractTests.test_exact_events_permissions_timeouts`:
   `("full-runtime", 120)` -> `("full-runtime", 180)`.

The external runner generated a two-hunk structured patch retaining each
original line's CRLF bytes. Preflight command:

```sh
git apply --check /tmp/pa53-evidence.s7fxWRf0/source.patch
```

It exited **1** with both errors:

```text
error: patch failed: .github/workflows/ci.yml:82
error: .github/workflows/ci.yml: patch does not apply
error: patch failed: .github/scripts/test_ci_validation.py:315
error: .github/scripts/test_ci_validation.py: patch does not apply
```

Python raised `subprocess.CalledProcessError`. The enclosing `set -euo pipefail`
runner exited 1; the subsequent `git apply` mutation command was never reached.
The runner's same shell for baseline capture and final audit terminated before
the final audit. This attempt stops rather than recapturing the baseline or
claiming the prescribed same-shell sequence completed. No retry or alternate
patch method was attempted. This is an execution/preflight blocker, not a
finding that the accepted two-scalar design requires expansion.

## Commands, logs and validation limits

- Exact external runner, including embedded plan-block extraction and all
  commands scheduled after the failed preflight:
  `/tmp/pa53-evidence.s7fxWRf0/implement.sh`.
- Invocation: `bash /tmp/pa53-evidence.s7fxWRf0/implement.sh`, exit **1**.
- Complete traced stdout/stderr:
  `/tmp/pa53-evidence.s7fxWRf0/implementation.log`.
- Raw generated patch: `/tmp/pa53-evidence.s7fxWRf0/source.patch`.
- Baseline path handoff: `/tmp/pa53-evidence.s7fxWRf0/baseline-path.txt`.
- Subsequent read-only Python check compared each source's raw bytes with its
  retained snapshot, verified manifest hashes and unchanged Control, and printed
  raw/LF/HEAD-blob hashes: exit **0**. Output:
  `/tmp/pa53-evidence.s7fxWRf0/blocker-checks.log`.
- `git diff --check`, `git diff --stat`,
  `git diff -- .github/workflows/ci.yml .github/scripts/test_ci_validation.py`,
  `git status --short --untracked-files=all`, and `git diff --cached --quiet`
  each exited **0** after the blocker and before report creation, with empty
  Git output. The index remained clean and both sources remained unchanged.
- `command -v actionlint` returned **1**: unavailable; not installed or run.
- The embedded final timeout/91-identity audit was **not run**. The required
  `python3 -B -m unittest discover -s .github/scripts -p 'test_ci_validation.py'`
  was **not run**. No claim of 91 passing tests is made for this attempt.
- Decoded fast-contracts/full-runtime body hash/count and inventory execution
  checks were **not reached**. Their constants and all test identities remain
  byte-identical because the complete source files remain byte-identical; this
  does not substitute for the required execution evidence.
- No Maven verify, hosted CI, workflow dispatch, staging, commit, push, PR,
  merge or plan re-review was performed. No hosted-green claim is made.

## Source and report hashes

Both source files remain CRLF and equal their captured raw baseline. The LF
hashes below also equal the respective implementation-entry HEAD blob hashes.

| Path | Raw SHA256 | LF / HEAD-blob SHA256 |
| --- | --- | --- |
| `.github/workflows/ci.yml` | `c593823e961bf16bf0495204a29d776b3bbbd2eb2a65c038c962200e8547d5a6` | `eed406b32e56ee5beb9cc658422b4f01f3143895532a637af381d8f1d27c8fa0` |
| `.github/scripts/test_ci_validation.py` | `0ea02e28115a36a747a7b67509ddc7cd7f6767efb9967fb214142165c7ee6151` | `55ec865bd9682d370b905160a751e62c1a6d4d478b18c7ae3087e6206cd64944` |

The untouched `.github/scripts/ci_validation.py` raw SHA256 is
`724527b6dad316bb42af8db23093bba22b8569283172797ae39ec30c55e972c5`;
its LF / HEAD-blob SHA256 is
`4b9afb76ef47823e3d792dd7352431d598503dd3647ce8e53a8e32b9c188699c`.

The new report has no entry HEAD blob. Its final raw and LF hashes, together
with final changed-path and index checks, are recorded externally in
`/tmp/pa53-evidence.s7fxWRf0/final-handoff.log` to avoid a self-referential
report digest. This report is LF-only, so those two digests are identical.

## Final scope and residual risk

The only changed repository path is this new implementation report,
`docs/gateflow/pa53-ci-full-runtime-timeout-implementation.md`. Plan, Control,
workflow, tests and all other tracked sources remain unchanged. Report creation
used `apply_patch`; no existing source was rewritten or normalized.

The requested 180-minute configuration is **not implemented**: full-runtime
still has its original 120-minute timeout and remains exposed to the observed
hosted cancellation risk. Even a future successful 180-minute scalar change
cannot guarantee hosted completion within 180 minutes. The known operations-doc
discrepancy remains deferred to its separately authorized owner. This blocked
attempt supplies no new runtime or hosted acceptance evidence.
