# PA48 — PR fix 1: omitted empty classification outputs

- Task: `pa48-ci-validation-layering-pr-fix1-gpt-20261203-01`.
- Date: 2026-12-03; provider: gpt; dispatch: `gpt-6.1-sol` / high.
- Gate: PR fix for accepted high finding `PA48-PR-FIX-1`, PR #61.
- Local pre-edit HEAD: `c146f4353ee9e8c5720664be5c915663d232575d`.
- Result: local correction and validation only; not acceptance or hosted-green evidence.
- Stop boundary: Controller intake before independent PR re-review. No re-review started.

## 1. Inputs and exact scope

Read the PA48 Control section including hosted failure isolation and fix authorization,
the cumulative plan and plan fix-1, S2 implementation artifact, workflow/helper/tests,
and both PR #61 review artifacts (`052130`, `052319`). No subagents were used.

Exactly three task paths change:

1. `.github/scripts/ci_validation.py`.
2. `.github/scripts/test_ci_validation.py`.
3. `docs/gateflow/pa48-ci-validation-pr-fix-1.md` (this new artifact).

Workflow, full-runtime bodies, product/test sources, POM, plans, operations document,
Control and all reviews remain unchanged. The pre-existing untracked private
`.codex` entry is excluded from the task delta and left untouched; its contents
and other private configuration were not opened or copied. Temporary validation
logs and the pre-edit public tracked-file hash snapshot are under
`/tmp/pa48-pr-fix-1/`, outside the repository.

The Windows `.git` pointer is not repaired. Read-only Git inspection uses
`GIT_DIR=/mnt/d/codex-call/.git/worktrees/codex-call29`,
`GIT_COMMON_DIR=/mnt/d/codex-call/.git`, and `GIT_WORK_TREE` set to this workspace.
No index/config update is performed.

## 2. Exact finding and correction

Controller's recorded hosted run `46974187743` on head `050c771e...` completed
classify, both fast jobs and full-runtime (including attestation/upload), but
full-evidence failed; the identical rerun also failed. Controller isolated the
failure using the real API/artifact successfully, then identified the hosted
`NEEDS_JSON` classification outputs as containing only `full_required`,
`runtime_tree`, `tested_sha` and `reason`. GitHub omitted the three empty origin
outputs. The resolver's exact `set(outputs) == OUTPUTS` guard rejected that valid
executed-full envelope before processing evidence. This report relies on that
accepted Controller intake, not a new live observation of the run or PR.

The correction changes only output-envelope validation inside `resolve`:

- Require a dictionary containing all four mandatory output keys, and no keys
  outside the existing seven-key `OUTPUTS` contract.
- Require every supplied value to be exactly a string before normalization;
  explicit null, boolean, numeric, list and object values are never treated as absent.
- Create a local copy defaulting only absent `origin_run`, `origin_attempt` and
  `origin_artifact` to empty strings. Do not mutate the supplied needs payload.
- Executed-full still requires full-runtime success, an accepted full reason,
  and all three origin values empty. Nonempty supplied origins are rejected.
- Reuse still requires the eligible same-repository PR synchronize event,
  `reason == "reuse_verified"`, skipped full-runtime, and all three nonempty IDs
  accepted by the unchanged strict ID validator. Missing origin IDs cannot grant reuse.

No event, current identity, API bound/deadline, run/attempt/job/artifact provenance,
archive validation, ancestry, docs diff, runtime projection or proof-loss behavior
changes. Current full proof is still downloaded and authenticated after envelope
normalization; accepting absent empty outputs does not itself establish success.

## 3. Regression coverage and validation

Five new test methods increase the existing 86-test suite to **91 tests**:

- A realistic JSON-decoded `toJSON(needs)` fixture has exactly the four hosted
  classification outputs and empty outputs maps on the other three successful
  jobs. Only dynamic SHA/tree identities are substituted from the local fixture.
  It resolves `FULL EXECUTED`, downloads current evidence and leaves input unchanged.
- All eight present/absent combinations of the three empty origin outputs pass
  for each of the three accepted executed-full reasons (24 combinations).
- Missing mandatory outputs and unknown/mistyped key names fail on both paths.
- Wrong origin value types, malformed IDs, nonempty executed-full IDs and each
  individually missing reuse ID fail. Existing valid reuse remains covered.
- Every non-verified reason tested on the reuse path fails.

| Command / check | Exact result |
| --- | --- |
| New tests against the original resolver, `python3 -B -m unittest discover -s .github/scripts -p test_ci_validation.py` | 91 tests in 1.520s; expected `FAILED (errors=22)`, at the original exact-output-set guard; captured in `regression-before.log` |
| Same complete command after correction | 91 tests in 1.612s; `OK`, exit 0; `tests.log` |
| Network isolation | All test classes inherit `OfflineTests`; socket connection and DNS entry points raise `AssertionError("network disabled in helper tests")`; existing network-blocking self-test passes |
| `/mnt/c/Temp/actionlint-1.7.12/actionlint -version` | `1.7.12` |
| `/mnt/c/Temp/actionlint-1.7.12/actionlint .github/workflows/ci.yml` | Exit 0, no diagnostics; `actionlint.log` |
| `git diff --check` with the explicit WSL Git mapping | Exit 0; only existing LF-to-CRLF advisory warnings, no whitespace errors; `diff-check.log` |
| Public tracked raw-byte SHA256 comparison | Snapshot 2,775 files; exactly the two allowed tracked scripts differ; all other **2,773 protected files** match before/after |
| Exact task scope | Two tracked script changes plus this single new public artifact; pre-existing private `.codex` entry unchanged |
| Existing workflow contracts | Pass, including all six decoded full-body fingerprints, fast-contracts fingerprint, job graph, events, pins, permissions, timeouts and command preservation |

Protected raw-byte SHA256 values below match the pre-edit snapshot and final files:

| Protected file | SHA256 |
| --- | --- |
| `.github/workflows/ci.yml` | `156f6b2a99d4b732c335f05df538abfb195154a2f2c2b42fae03e1d855956e8e` |
| `backend/pom.xml` | `df150295fe5a9f24842fb16e95c97f8f05f1ead34784a6d067ce53dcc2b075c5` |
| `docs/gateflow/project-execution-control.md` | `95e82d616ab5bcc97002766c92f7f498d250a415f79df03406abf4182caeeb0d` |
| PA48 plan | `a6ca2ac42be2b32ea8644c5590a3ba5395594733d578e3335a3636397ad71758` |
| PA48 plan fix-1 | `4c68928b7847e0e1e7f590d728b209257d469b6c406b82f00b8a908da182333d` |
| S2 implementation artifact | `72ca009adccc52789b96b5a41e4acfba39a0035cd694b4a199c40399ae0209dc` |
| PR #61 review `052130` | `46df90a8824a08b92b47c5e82575ebb6ddad05fd46323b7dbc135b2cdf5aa304` |
| PR #61 review `052319` | `08e61524a32c538ee51e0d9078de56972f73aa5a660c6e79bf6a7e6964d52e76` |

## 4. Residuals and handoff

The deterministic omitted-empty-output defect is corrected locally, with a
reproducing regression. This does not assert hosted full-evidence green or close
the Controller's hosted acceptance gate. No live GitHub query, hosted run/rerun,
artifact upload/download, Maven/Testcontainers/JAR/firewall or npm execution was
performed in this fix task; local API/artifact proof uses offline fixtures.

Controller owns independent PR re-review and any subsequently authorized
exact-candidate hosted validation/recovery. The helper and its tests are runtime
projection inputs: this patch must not be represented as already covered by the
older full run's digest merely because the workflow itself is unchanged.
Prior review residuals for discovery-list metadata, hosted reuse B→A→C,
conflicted merges, scheduling/cancellation, artifact lifecycle and infrastructure
freshness retain their existing Controller/CI owners. The accepted real-artifact
isolation supports this incident's provenance/download path only, not a blanket
claim that every deferred hosted scenario is closed. Branch protection remains
a separate repository-owner administrative boundary.

No commit, push, branch creation, PR mutation, external comment, approval, merge,
ready action or reviewer request occurred. Stop here before PR re-review.
