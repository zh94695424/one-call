# PA53 CI full-runtime timeout — bounded implementation plan

## Scope and confirmed goal

- Work unit: `PA53-ci-full-runtime-timeout`.
- Historical planning-entry HEAD: `5571f4be947e561958e8467d00f4b77b93ac7aed`.
  Implementation-entry HEAD must be the Controller-accepted plan-fix
  checkpoint; record its actual hash at implementation runtime.
- Goal source: `docs/gateflow/project-execution-control.md`, active checkpoint
  `PA53 CI full-runtime timeout - goal confirmed`.
- The triggering evidence is merged main `78ef0303...` run `51769341016`:
  `classify`, `fast-contracts`, and `fast-java` succeeded; `full-runtime` ran
  120.3 minutes and was cancelled at its configured 120-minute limit while
  Maven/PostgreSQL16 testing was still active; `full-evidence` then failed
  because its dependency was cancelled. The preceding clean local verify
  passed 2,516/2,516 in about 2h13m.
- The implementation is limited to raising the `full-runtime` job timeout from
  120 to 180 minutes and aligning the existing offline workflow-contract
  assertion. It does not change application code, migrations, OpenAPI, POMs,
  dependencies, runners, test semantics, retries, sharding, skips, or any
  other workflow behavior.

## Authorized edit set and exact changes

Only these two existing source files may be edited by implementation:

| File | Exact location | Minimal edit | Reason |
| --- | --- | --- | --- |
| `.github/workflows/ci.yml` | Current line 82, under `jobs.full-runtime` | Change `timeout-minutes: 120` to `timeout-minutes: 180`. | Give the already-complete full runtime the additional hosted budget shown to be necessary by the 120-minute cancellation and local 2h13m run. |
| `.github/scripts/test_ci_validation.py` | Current lines 309–316, `WorkflowContractTests.test_exact_events_permissions_timeouts` | Change only the expected tuple `("full-runtime", 120)` to `("full-runtime", 180)`. | Keep the offline contract validator exact and synchronized with the workflow; do not weaken or remove the assertion. |

The new plan artifact is `docs/gateflow/pa53-ci-full-runtime-timeout-plan.md`.
The later implementation artifact is
`docs/gateflow/pa53-ci-full-runtime-timeout-implementation.md` (new report only).
Thus the future implementation-author allowlist is exactly the two source
files and that report; this accepted plan remains read-only. Control updates
are Controller-owned gate bookkeeping, not implementation-author authority.
This planner writes only this plan; no other path is authorized now.

## Contract impact audit

The timeout text is projected in exactly two active source locations:

1. `.github/workflows/ci.yml:82` is the sole `full-runtime` job-level timeout
   declaration and becomes 180.
2. `.github/scripts/test_ci_validation.py:315` is the sole exact expected
   `full-runtime` timeout value and becomes 180.

The following existing assertions must remain byte-for-byte and semantically
unchanged; none receives a new hash, body, inventory, or identity:

- Job identity and inventory assertion at
  `.github/scripts/test_ci_validation.py:266–267` must still require exactly
  `classify`, `fast-java`, `fast-contracts`, `full-runtime`, and `full-evidence`.
- The exact events/permissions/runner/timeout test at
  `.github/scripts/test_ci_validation.py:309–324` changes only the one tuple
  value described above. `classify=5`, `fast-java=25`, `fast-contracts=25`,
  and `full-evidence=5` remain exact; runner, permissions, token count, and
  forbidden-pattern assertions remain exact.
- The fast-contracts decoded command/name/directory inventory and frozen job
  body SHA-256 at `.github/scripts/test_ci_validation.py:343–411` remain
  unchanged, including
  `d577aac6384bd66ed71bf36b8a36a0ec2e6d2cd0947610ab29cccda610105d75`.
- The six frozen decoded `full-runtime` run-body SHA-256 values and the
  seven-run count at `.github/scripts/test_ci_validation.py:431–442` remain
  unchanged. The timeout is a job scalar outside every decoded `run:` body.
  The six unchanged hashes, in decoded-command order, are:

  ```text
  8143727d8befaa8dcb401919b35d07ea41eeeab1f20b2b07b734e8b4b05f2444
  4c32d9892772d9b9ea466ddf678b974fceb79404511fad4fdfe177a3dec663e3
  73c31634e01787727e3abbb00c3d7568e4052da5c68ceb5aec3e9b4d6221d54b
  ef5a519aaf478e653449de1738069071ec21e7d8cf1c73f8b730aa9c70aba56f
  c1295f0bfe96ae7a9fcbc4fc63b05d0e1e6a7a7bbaad32f4ba310e237cfe8d23
  1a483552fb85de5198dcb6dd1dc18ee64965752faad5dc85e3cc552686d919fa
  ```
- The workflow structure, exact five-job set, needs/if graph, concurrency
  block, checkout pins, step ordering, upload/evidence assertions, and all
  other workflow text remain unchanged. In particular, no workflow body hash
  requires an assertion update for this one-line scalar change. The raw full
  workflow/job hashes necessarily change, but neither is a frozen full-job
  assertion in this suite.
- `ci_validation.py` is not edited. Its runtime identity, workflow-blob
  provenance, source inventory, evidence inventory, and attestation/resolver
  behavior remain unchanged. A changed workflow blob is expected to be
  naturally reflected in future provenance. The actual runtime-tree digest
  also changes because workflow/tests/planning artifacts are part of its
  projection; this is expected, not authority to alter its algorithm or
  frozen synthetic test fixtures. The fixed inventory remains
  `unit_classes=177`, `unit_methods=1532`, `integration_classes=69`, and
  `integration_methods=984` (2,516 tests total).
- The offline suite currently contains exactly 91 test identities. No test is
  added, removed, renamed, skipped, retried, or disabled; the existing
  `test_exact_events_permissions_timeouts` identity remains the same.

There is no operations-doc edit: `docs/operations/ci-validation-layering.md:18`
already states `full-runtime | 120 minutes` and
is documentation of the current contract, but the confirmed PA53 goal
authorizes only the workflow and existing offline CI validation update. If an
implementation audit discovers a required documentation projection outside
this plan, it must stop and request scope clarification rather than silently
expand the patch. The known operations-table discrepancy is explicitly
deferred to the Controller/documentation owner for separately authorized
follow-up, not treated as an implementation blocker. Historical PA48 evidence
continues to describe its then-valid 90-to-120 change and must not be rewritten.

## Planning-entry evidence and documentation decisions

- No `AGENTS.md` was found in the repository or its applicable ancestor chain.
- This planner ran the existing offline suite without source edits: 91 tests
  passed (`OK`) in 1.530 seconds; a verbose repeat also passed all 91 in
  1.521 seconds. These are baseline results, not implementation acceptance.
- `docs/gateflow/pa48-ci-validation-timeout-fix-1.md` records the relevant
  earlier 90-to-120 recovery, unchanged frozen commands, the same 91-test
  suite, and the limit of local versus hosted proof. Its historical contents
  remain unchanged.
- `docs/gateflow/pa52-ivr-activation-confirm-foundation-final-closeout.md`
  records the final clean local run as 2h13m43s, 177/1,532 unit plus 69/984
  integration, with zero failures/errors/skips. The current PA53 Control
  goal supplies the later post-merge run/cancellation evidence; the earlier
  closeout's queued-run observation is historical, not current hosted proof.
- No hosted run is queried, dispatched, or treated as green by this planner.
  Hosted CI is unavailable to plan execution. No screenshots, generated
  outputs, caches, new helper scripts, dependencies, or test fixtures belong
  in the repository for this change. Use temporary audit outputs outside it.
- The named implementation report records local evidence only. Control is
  read-only here and remains exclusively Controller-owned. No product/API
  docs or historical reports require amendment under this confirmed scope.

## Why no broader design is needed

The failure is a deterministic hosted hard limit, not an application failure
or an evidence-policy defect. The full runtime was still actively testing at
120 minutes, and an unchanged clean local run took about 133 minutes. Raising
the existing job scalar supplies the requested margin while retaining every
existing check, dependency, artifact, and fail-closed behavior. Updating the
already-present exact offline assertion preserves the contract without
introducing a new parser, abstraction, test, or runtime policy.

## Invariants and non-goals

- Preserve all five job identities, all triggers, permissions, runners,
  concurrency, dependencies, conditions, step order, command bodies, artifact
  publication, and evidence policy.
- Preserve the complete Maven/PostgreSQL16 execution and all existing report,
  security, JAR, smoke, dependency-firewall, and attestation checks.
- Preserve all 91 offline test identities and their strictness; only the
  expected timeout scalar changes.
- Do not change `classify`, `fast-java`, `fast-contracts`, `full-evidence`, or
  any workflow-level timeout.
- Do not change production/migration/OpenAPI/POM/dependency/runner code,
  source inventories, workflow identity algorithms, test logic, retries,
  sharding, caching, skips, or failure handling.
- Do not claim hosted CI green, `FULL EXECUTED`, or a new exact-head evidence
  artifact from local validation.

## Risks and failure modes

- A broad replacement could alter another timeout or unrelated `120` text;
  reject any diff beyond the two authorized source lines.
- A workflow reformat or incidental edit could change frozen body hashes or
  semantics; the implementation must prove those hashes and decoded bodies
  remain unchanged.
- A test edit that changes a method name, count, or assertion shape violates
  the 91-identity invariant; stop rather than repairing by weakening tests.
- The 180-minute budget may still be insufficient on hosted infrastructure,
  and this change does not guarantee a successful hosted run.
- Action syntax or GitHub-hosted behavior cannot be fully established by the
  offline helper suite; report `actionlint` as unavailable if it is not on
  `PATH`, rather than installing tools or claiming that validation.

## Required implementation and verification sequence

1. Confirm clean source scope, branch `codex/pa53-ci-full-runtime-timeout`,
   and accepted plan-fix implementation-entry HEAD. Immediately before edits,
   capture both source files' raw working-tree bytes in a unique external
   temporary directory, with hashes, HEAD, and the read-only Control hash,
   using the baseline command below. Retain it through evidence handoff.
2. Apply exactly the two scalar replacements above using structured patching,
   preserving the captured working-tree line endings and every other byte.
3. Inspect `git diff -- .github/workflows/ci.yml
   .github/scripts/test_ci_validation.py` and require exactly one deletion and
   one insertion in each source file, with no whitespace or reformatting.
4. Run the focused offline contract suite:

   ```sh
   python3 -B -m unittest discover -s .github/scripts -p 'test_ci_validation.py'
   ```

   Expected result: exit 0, `Ran 91 tests`, `OK`, with no test identity count
   change.
5. Parse the workflow with the existing test logic or an equivalent read-only
   audit and verify exactly these job timeouts: `classify=5`, `fast-java=25`,
   `fast-contracts=25`, `full-runtime=180`, `full-evidence=5`.
6. Recompute and compare the unchanged fast-contracts job hash, all six
   full-runtime decoded-body hashes, the seven decoded full-runtime run count,
   the exact five-job inventory, and the unchanged test identity list. Any
   unexpected difference is a stop condition.
7. Run `git diff --check`, then inspect `git status --short --untracked-files=all`
   and the final diff allowlist. Do not run hosted CI, dispatch workflows,
   commit, push, create/update a PR, or edit Control.

### Executable local audits

Run these from repository root during the later implementation gate, before
any implementation commit. The accepted plan-fix checkpoint is the entry
HEAD, not the historical planning commit. Git stores these source blobs as
LF while this checkout uses CRLF; neither representation is an error. The
byte baseline must therefore be the actual pre-edit working tree captured
at implementation runtime, never `git show` output. Do not normalize or
rewrite any repository file to establish or satisfy the audit.

Run this capture once, immediately before step 2, in the same shell used for
the final audit. Do not recapture after editing or overwrite the snapshots.
A missing/corrupt baseline is a blocker, not permission to infer one from
edited files. Record the external directory and manifest in the report.

```sh
export PA53_BASELINE_DIR="$(mktemp -d /tmp/pa53-pre-edit.XXXXXXXX)"
python3 -B - <<'PY_BASELINE'
import hashlib
import json
import os
from pathlib import Path
import subprocess

baseline = Path(os.environ["PA53_BASELINE_DIR"])
source_paths = (".github/workflows/ci.yml", ".github/scripts/test_ci_validation.py")
subprocess.run(["git", "diff", "--exit-code", "HEAD", "--", *source_paths], check=True)
manifest = {"head": subprocess.check_output(["git", "rev-parse", "HEAD"], text=True).strip(),
            "sha256": {}}
for filename in source_paths:
    original = Path(filename).read_bytes()
    with (baseline / Path(filename).name).open("xb") as snapshot:
        snapshot.write(original)
    manifest["sha256"][filename] = hashlib.sha256(original).hexdigest()
control_path = "docs/gateflow/project-execution-control.md"
manifest["control_sha256"] = hashlib.sha256(Path(control_path).read_bytes()).hexdigest()
with (baseline / "manifest.json").open("x") as output:
    json.dump(manifest, output, indent=2)
print(baseline, json.dumps(manifest, sort_keys=True))
PY_BASELINE
```

Stop if capture fails; apply the two edits only after successful capture.
After edits, run the following final audit. PyYAML is already available
locally; use `BaseLoader` so the YAML `on` key is not coerced to a YAML 1.1
boolean. Do not install tools to make this check pass. A missing parser is a
validation blocker, not a passing parse.

```sh
python3 -B - <<'PY_AUDIT'
import ast
import hashlib
import json
import os
from pathlib import Path
import re
import subprocess
import yaml

baseline = Path(os.environ["PA53_BASELINE_DIR"])
manifest = json.loads((baseline / "manifest.json").read_bytes())
assert subprocess.check_output(["git", "rev-parse", "HEAD"], text=True).strip() == manifest["head"]
control_path = "docs/gateflow/project-execution-control.md"
assert hashlib.sha256(Path(control_path).read_bytes()).hexdigest() == manifest["control_sha256"]
workflow_path = ".github/workflows/ci.yml"
test_path = ".github/scripts/test_ci_validation.py"
replacements = {
    workflow_path: (b"    timeout-minutes: 120", b"    timeout-minutes: 180"),
    test_path: (b'("full-runtime", 120)', b'("full-runtime", 180)'),
}
originals = {}
for filename, (old, new) in replacements.items():
    original = (baseline / Path(filename).name).read_bytes()
    assert hashlib.sha256(original).hexdigest() == manifest["sha256"][filename], filename
    current = Path(filename).read_bytes()
    originals[filename] = original
    assert original.count(old) == 1, filename
    assert original.count(new) == 0, filename
    if filename == workflow_path:
        headers = list(re.finditer(rb"(?m)^  [a-z][a-z0-9-]*:\r?$", original))
        selected = [index for index, header in enumerate(headers)
                    if header.group().rstrip(b"\r") == b"  full-runtime:"]
        assert len(selected) == 1
        index = selected[0]
        start = headers[index].start()
        end = headers[index + 1].start() if index + 1 < len(headers) else len(original)
        scope = original[start:end]
        assert scope.splitlines().count(old) == 1, filename
    else:
        tree = ast.parse(original)
        methods = [method for klass in tree.body if isinstance(klass, ast.ClassDef)
                   and klass.name == "WorkflowContractTests" for method in klass.body
                   if isinstance(method, ast.FunctionDef)
                   and method.name == "test_exact_events_permissions_timeouts"]
        assert len(methods) == 1
        method = methods[0]
        scope = b"".join(original.splitlines(keepends=True)[method.lineno - 1:method.end_lineno])
    assert scope.count(old) == 1, filename
    assert current == original.replace(old, new, 1), filename
    assert current.count(old) == 0 and current.count(new) == 1, filename

workflow = yaml.load(Path(workflow_path).read_text(), Loader=yaml.BaseLoader)
expected = {"classify": "5", "fast-java": "25", "fast-contracts": "25",
            "full-runtime": "180", "full-evidence": "5"}
assert set(workflow["jobs"]) == set(expected)
assert {name: job["timeout-minutes"] for name, job in workflow["jobs"].items()} == expected

def identities(source):
    tree = ast.parse(source)
    return sorted(f"{klass.name}.{method.name}" for klass in tree.body
                  if isinstance(klass, ast.ClassDef) for method in klass.body
                  if isinstance(method, ast.FunctionDef) and method.name.startswith("test_"))

before = identities(originals[test_path])
after = identities(Path(test_path).read_bytes())
assert len(before) == len(after) == 91 and before == after
print("Exact two source replacements, parsed five-job timeouts, and 91 identities: PASS")
PY_AUDIT
python3 -B -m unittest discover -s .github/scripts -p 'test_ci_validation.py'
git diff --check
git diff --stat
git diff -- .github/workflows/ci.yml .github/scripts/test_ci_validation.py
git status --short --untracked-files=all
git diff --cached --quiet
```

The audit requires exactly two raw-byte replacements in total, one per
authorized file, uniquely matched in the full-runtime job timeout line and
the named contract-test method respectively. Equality to each captured raw
working baseline after that single replacement preserves line endings and
every other workflow/test byte. Together with the passing existing hash
tests it proves every frozen body hash and run count remains exact, without
refreshing constants. The identity audit is read-only and is not an added
92nd test. If line endings or any other bytes change after capture beyond
the authorized replacement,
stop; ordinary LF/CRLF differences between Git blobs and the captured working
files are not a blocker and are never compared by this audit.
If `actionlint` is already present, additionally run
`actionlint .github/workflows/ci.yml`; it is currently absent on PATH. A
parser check is not a substitute claim for hosted Actions execution.

The full Maven verify is not required for this bounded configuration change;
the recorded 2,516/2,516 clean local verify is evidence for the budget
decision, not a command to repeat as part of timeout-contract validation.

Plan-fix self-check exercised both embedded Python audits on external LF and
CRLF copies, without editing either repository source file. Both accepted
the exact two replacements and rejected extra bytes, EOL conversion, a
wrong-job edit, a wrong-tuple edit, and snapshot corruption. Git entry checks
used the unchanged repository; no implementation or hosted result is claimed.

## Unambiguous stop conditions

Stop immediately and report a blocker if any of the following occurs:

- The workflow or test file has more than the one authorized scalar edit.
- Any other job timeout, trigger, permission, job identity, step body,
  decoded-body hash, inventory, test identity, or `ci_validation.py` behavior
  changes.
- The offline suite does not report exactly 91 passing tests, or any test is
  renamed, removed, skipped, disabled, or weakened.
- Any frozen hash/body/count/inventory comparison changes unexpectedly.
- YAML/workflow parsing, `git diff --check`, or the exact timeout audit fails.
- The requested change would require touching a production file, Control,
  operations documentation, or another unlisted artifact.

On a stop, leave the partial implementation unreported as complete and do not
enter a broader design or workaround.

## Completion report format

An implementation author should report, in this order:

1. Implementation-entry HEAD/branch, changed paths, and exact one-line replacements.
2. Proof that the five-job inventory, four unchanged timeouts, 180-minute
   `full-runtime` timeout, permissions, triggers, needs/if graph, and workflow
   bodies are unchanged except for the scalar.
3. Proof that all 91 existing test identities remain and the focused suite
   passes.
4. Frozen hash/body/count/inventory comparison results and `git diff --check`.
5. Exact final changed-path allowlist, with no hosted-green claim; state any
   unavailable `actionlint` or hosted validation explicitly.
6. Residual risk that hosted infrastructure may still exceed 180 minutes.

## Next gate boundary

This artifact is the end of the planning gate. The current session must stop
after writing it and must not implement, review, commit, push, dispatch, or
claim hosted success. The next gate is independent plan review under the
Controller, not implementation; no review is dispatched here. Only after
plan acceptance and explicit implementation authorization may the author
edit the two source files and write the named implementation report. Any
scope expansion requires a new confirmed goal before work continues.
