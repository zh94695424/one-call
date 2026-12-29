# PA56 CI validation inventory documentation sync — plan

## 1. Authority, goal and success signals

- Task: `pa56-plan-gpt-20261228-215649`; provider: GPT through Codex CLI;
  role: sole GPT/high planner; date: 2026-12-28; current gate: `plan`.
- Work unit: `PA56-ci-validation-inventory-doc-sync`; branch:
  `codex/pa56-ci-validation-inventory-doc-sync`; goal-confirmation checkpoint:
  `efac7589dfaa1ca9a1c5acff09335ccf78a9e4b2`.
- Binding authority is the active PA56 confirmation in
  `docs/gateflow/project-execution-control.md:44`, not historical sections or
  Control's older branch header. Planning verified HEAD equals the checkpoint.
- Goal: correct only the stale current-contract inventory and PA48 wording in
  `docs/operations/ci-validation-layering.md:92`, `:114`, `:115` and `:180`.
  Current Surefire is 177 classes / 1,532 methods; Failsafe is 69 classes /
  984 methods; the POM has 69 Failsafe includes. Preserve the explicitly
  reviewed-contract-change rule, CRLF representation and all unrelated bytes.
- Success: all four replacements in section 5 match the executable facts;
  exact forward/reverse byte checks, protected hashes, CRLF, whitespace and
  scope checks pass. No stale current counts or `frozen for PA48` remain in
  this operations document. Later authorized independent A/B reviews must pass
  without material findings; this planner neither performs nor claims them.

## 2. Evidence, motivation and design alignment

| Read-only source | Observed fact | Decision |
| --- | --- | --- |
| Operations document, lines 92, 114–115, 180 | Current-contract prose retains 145/1,304, 54/826, 54 POM includes and `frozen for PA48`; the evidence-record inventory is 145/1304/54/826. | Repair these four lines, not the surrounding contract. |
| `.github/scripts/ci_validation.py:25` and `:26` | `UNIT_CLASSES = 177`, `UNIT_METHODS = 1532`. | Match the unit inventory, leave helper bytes unchanged. |
| `.github/scripts/ci_validation.py:114` and `:115` | Evidence inventory pins unit 177/1532 and integration 69/984. | Update the described current record values without changing its schema/version. |
| `.github/workflows/ci.yml:215` and `:216` | Full validation requires 1532 Surefire methods. | No workflow repair is needed. |
| `.github/workflows/ci.yml:3449` through line 3469 | Current totals are 1532/984, class counts 177/69, includes count 69 with exact class-set equality; report validation agrees. | Use these current assertions, not later historical diagnostic strings. |
| `backend/pom.xml:173` onward | The `container-smoke` profile's Failsafe configuration lists 69 distinct includes. | Preserve POM and dependencies. |
| `backend/src/test/java` | Read-only enumeration using the helper's accepted `@Test` method regex finds 177/1532 non-IT and 69/984 IT inventory; IT basenames equal the POM include set. | Independent local corroboration, not execution or green report evidence. |
| `.github/scripts/test_ci_validation.py:73`, `:97`, `:252` | Existing green-fixture, source-count rejection and unit-output checks cover the contract, including 177/1532 expectations. | Read only; no fixture/test updates or suite run. |

The failure is documentation drift. Updating executable counts or relaxing their
validation would change the wrong side of the contract. In particular, keep the
sentence `A changed inventory requires an explicitly reviewed contract change,
not an automatic count update.` unchanged, including its existing line break.
This repair documents an already-existing contract, not permission to derive
future accepted counts automatically.

The binding Control record reports PA55 PR #68 merged as
`1a9cb2e1f9fe24ddfac3e5d0bf9418cfdcd9fba0`; merged-main push run `52196073397`
passed `classify`, `fast-java`, `fast-contracts`, `full-runtime` and
`full-evidence`. Full runtime took approximately 2 hours 24 minutes within the
180-minute budget. These are attributed Control facts, not a run independently
fetched or repeated by this planner, and not proof of a future candidate. Keep
this run ID only in PA56 evidence/Control, never in the operations document.

Design source `docs/12-technology-stack-and-system-architecture.md:434` describes
Java unit/module and integration testing in section 14.1; section 14.2 at line
449 describes delivery gates, including static/unit/module checks and
migration/integration/OpenAPI checks. It does not prescribe these exact current
counts. Aligning the operations description with existing executable contracts
supports auditable delivery without changing architecture, test coverage, CI
topology or the design's broader roadmap. No design-source update is warranted.

## 3. Scope, exact allowlists and documentation decision

Current planning authorization allows exactly one write:

- `docs/gateflow/pa56-ci-validation-inventory-doc-sync-plan.md` — this artifact.

After independent plan review and explicit implementation entry, S1 may write
exactly these two paths:

1. `docs/operations/ci-validation-layering.md` — four existing lines changed
   exclusively by section 5; no file-type, mode, newline or unrelated change.
2. `docs/gateflow/pa56-ci-validation-inventory-doc-sync-implementation.md` — new
   implementation evidence report in the format in section 7.

Plan, review and eventual closeout artifacts are separately authorized gate
outputs, not additional S1 product edits. Controller bookkeeping remains owned
by the Controller; the implementer must not edit Control. Future gate ownership
does not authorize creating review or closeout artifacts at this planning gate.

Non-goals: no workflow, helper/contract-test, POM/dependency, Java source/test,
migration/schema, OpenAPI, runtime, historical artifact, new validator,
automation, broad documentation cleanup or additional work slice. No Maven,
container, Python suite or hosted rerun is needed or authorized here. Do not
stage, commit, push, create a PR, merge, approve, mark ready, request reviewers,
comment externally or begin plan review under planning authorization.

Documentation decision: update the existing operations contract in place;
retain all headings, schema identifiers, PA48 runtime/evidence names, historical
records, timeout statements and unrelated prose. Do not insert a run ID,
evidence paragraph, changelog, new contract page or architecture/README change.
Historical inventory diagnostics in the workflow are explicitly out of scope.

## 4. One bounded implementation slice

S1 is one coherent documentation-consistency repair: recheck entry guards,
apply all four exact replacements together, run bounded byte/diff/scope checks,
then record the evidence. The four statements describe the same current
inventory; splitting by paragraph or file would permit a partially inconsistent
contract and create no independent safety boundary. Control has no PA56 slice
override. One slice follows Gateflow's fewest-behaviorally-verifiable-slices
default; neither mechanical decomposition nor a fixed quota is justified.

Entry requires an accepted plan and explicit implementation authorization.
Recheck the branch, checkpoint ancestry, raw hashes and baseline status. Any
unexpected drift or occurrence-count mismatch stops S1 for Controller resolution;
do not adapt the counts, widen the allowlist or silently rebaseline. Use
`apply_patch` for the future document/report edits, retaining the CRLF bytes.
If patch tooling normalizes unrelated bytes, the candidate fails acceptance;
do not normalize the file as a workaround. No implementation occurs now.

## 5. Exact replacements and raw-byte contract

Each old fragment must occur exactly once, and each replacement is literal.
No replacement includes or changes the existing CRLF line terminator.

| Existing line | Old fragment | New fragment |
| --- | --- | --- |
| 92 | `145 classes / 1,304 methods are frozen for PA48.` | `177 classes / 1,532 methods are the current contract.` |
| 114 | `145/1,304 Surefire,` | `177/1,532 Surefire,` |
| 115 | `54/826 Failsafe, exactly 54 POM includes,` | `69/984 Failsafe, exactly 69 POM includes,` |
| 180 | `145/1304/54/826 inventory.` | `177/1532/69/984 inventory.` |

The first replacement continues the preceding `Exactly` and retains the next
sentence's explicit-review requirement. Do not reflow either sentence.

All five supplied before hashes were independently verified during planning.
The operations candidate was computed in memory only; it was not written.

| File | Before raw SHA-256 | Expected S1 after raw SHA-256 |
| --- | --- | --- |
| `docs/operations/ci-validation-layering.md` | `96d30bc6b0eb3585029cb8e78bb59771e15728f75589352d9c4996e3462c1443` | `462ab6c0bd1f0d78ab02c6fcb181c7161b15bcaf0c24c66220d961f957e122d5` |
| `.github/workflows/ci.yml` | `0967ec89a1d71f850142159180938cf736f7aea1406acd833c14aa032dae6f7f` | unchanged |
| `.github/scripts/ci_validation.py` | `724527b6dad316bb42af8db23093bba22b8569283172797ae39ec30c55e972c5` | unchanged |
| `.github/scripts/test_ci_validation.py` | `cd28c96fce9c9e23e024bd8614737736de9dc30da7c7b576912aaa1fc6551fca` | unchanged |
| `backend/pom.xml` | `085faa732fc198e4f50b075763cc79c9ae3b47a6919c67320d279708d5c93f3d` | unchanged |

Before: 13,117 bytes, 216 CRLF endings, zero bare LF/CR. Expected after: 13,122
bytes, 216 CRLF endings, zero bare LF/CR. Four lines change with no line-count
change; the five-byte increase is solely the first replacement.

## 6. Bounded validation commands and assertions

Run from the repository root. Ordinary Git fails here because `.git` references
`D:/codex-call/.git/worktrees/codex-call61`. Planning verified the existing WSL
metadata at the path below; use process-local mapping, not a metadata/config
edit. Omit the path mapping in an environment where ordinary Git already works.

```sh
export GIT_DIR=/mnt/d/codex-call/.git/worktrees/codex-call61
export GIT_WORK_TREE="$PWD"
export GIT_OPTIONAL_LOCKS=0
git branch --show-current
git merge-base --is-ancestor efac7589dfaa1ca9a1c5acff09335ccf78a9e4b2 HEAD
git status --short --untracked-files=all
git diff --cached --name-status
git diff --name-status
```

Expected: stated branch; ancestry exit 0; no unexplained tracked/index changes.
Planning HEAD equals the checkpoint. Preserve pre-existing untracked `.codex`;
it is not a deliverable. At implementation entry record the new gate-approved
baseline and preserve all existing gate artifacts, rather than treating them
as S1 edits or resetting them.

Run the following read-only inline check with `before` at S1 entry and `after`
after the patch. It is not a repository validator or Python suite execution.
The `before` mode computes but never writes the expected candidate; `after`
proves the exact inverse restores the pinned original.

```sh
python3 -B - before <<'PY'
import sys
from hashlib import sha256
from pathlib import Path

phase = sys.argv[1]
assert phase in ('before', 'after')
original_hash = '96d30bc6b0eb3585029cb8e78bb59771e15728f75589352d9c4996e3462c1443'
candidate_hash = '462ab6c0bd1f0d78ab02c6fcb181c7161b15bcaf0c24c66220d961f957e122d5'
replacements = (
    (b'145 classes / 1,304 methods are frozen for PA48.',
     b'177 classes / 1,532 methods are the current contract.'),
    (b'145/1,304 Surefire,', b'177/1,532 Surefire,'),
    (b'54/826 Failsafe, exactly 54 POM includes,',
     b'69/984 Failsafe, exactly 69 POM includes,'),
    (b'145/1304/54/826 inventory.', b'177/1532/69/984 inventory.'),
)
data = Path('docs/operations/ci-validation-layering.md').read_bytes()
assert sha256(data).hexdigest() == (original_hash if phase == 'before' else candidate_hash)
original = data
if phase == 'after':
    for old, new in reversed(replacements):
        assert original.count(new) == 1 and old not in original
        original = original.replace(new, old, 1)
assert sha256(original).hexdigest() == original_hash
candidate = original
for old, new in replacements:
    assert candidate.count(old) == 1 and new not in candidate
    candidate = candidate.replace(old, new, 1)
assert sha256(candidate).hexdigest() == candidate_hash
assert phase != 'after' or candidate == data
for content, size in ((original, 13117), (candidate, 13122)):
    assert len(content) == size and content.count(b'\r\n') == 216
    assert content.count(b'\n') == content.count(b'\r') == 216
assert sum(old != new for old, new in zip(original.splitlines(), candidate.splitlines())) == 4
for stale in (b'145/1,304', b'54/826', b'54 POM includes',
              b'145/1304/54/826', b'frozen for PA48'):
    assert stale not in candidate
assert b'52196073397' not in candidate
assert (b'A changed inventory requires an\r\n'
        b'explicitly reviewed contract change, not an automatic count update.') in candidate
for filename, expected in (
    ('.github/workflows/ci.yml', '0967ec89a1d71f850142159180938cf736f7aea1406acd833c14aa032dae6f7f'),
    ('.github/scripts/ci_validation.py', '724527b6dad316bb42af8db23093bba22b8569283172797ae39ec30c55e972c5'),
    ('.github/scripts/test_ci_validation.py', 'cd28c96fce9c9e23e024bd8614737736de9dc30da7c7b576912aaa1fc6551fca'),
    ('backend/pom.xml', '085faa732fc198e4f50b075763cc79c9ae3b47a6919c67320d279708d5c93f3d'),
):
    assert sha256(Path(filename).read_bytes()).hexdigest() == expected, filename
print('PASS:', phase, 'exact four-line repair; CRLF and protected bytes preserved')
PY
```

For post-edit validation, rerun the identical heredoc with only the invocation
argument changed from `before` to `after`. Both modes must exit 0. Then run:

```sh
git diff --check
git diff -- docs/operations/ci-validation-layering.md
git diff --name-status
git diff --cached --name-status
git status --short --untracked-files=all
git -c core.autocrlf=false diff --no-index --check -- /dev/null docs/gateflow/pa56-ci-validation-inventory-doc-sync-implementation.md
```

Expected: tracked whitespace check exits 0; operations diff contains only the
four line replacements; no staged delta; mode/type unchanged. Relative to S1
entry, status adds only the implementation report and the operations change.
The report's no-index whitespace check must emit no diagnostics; exit 0 or the
new-file difference exit 1 is acceptable only without diagnostics. Any other
change or failed assertion stops acceptance. Whole-tree diff/status checks
protect Java/source/tests and every other path beyond the four separately
hash-pinned executable files. Record actual commands, exits and observations.
These checks establish document consistency, not newly executed runtime proof.

## 7. Risks, completion format and next gate

- CRLF normalization, reflow or unintended replacements: implementer owns
  prevention; forward/reverse hashes and exact scope checks are acceptance
  requirements, not optional formatting preferences.
- Confusing current facts with historical contracts or schema identities:
  implementer preserves all historical artifacts and PA48 identifiers; reviewers
  check the narrow diff and retained explicit-review rule.
- Input/checkpoint drift or inaccessible WSL metadata: stop and refer to the
  Controller. Do not repair repository metadata or silently refresh this plan.
- Existing `.codex` belongs to the environment/Controller and remains untouched.
- Review acceptance, later Controller records and final-candidate reconciliation
  belong to the Controller and independent reviewers at their authorized gates.
  No blocking goal/design question remains and no fresh hosted run is required
  merely to validate this docs-only repair.

Implementation completion report must include task label/provider, branch and
accepted checkpoint, S1 result, exact changed paths, original/candidate hashes
and unchanged protected hashes, sizes/CRLF, commands/exits, scope comparison,
existing PA55 merge/run evidence from section 2 explicitly attributed to Control,
residuals and owners, and confirmation of no external action. Its next entry
point is `independent code review`, not self-approval or implementation expansion.

Planning completion reports this task label/provider, artifact path and raw
SHA-256, exact changed paths, one-slice rationale, actual read-only validation,
residuals/owners and next entry point `independent plan review`. Stop immediately
after writing and self-checking this artifact. No operations edit, implementation,
review execution, staging, commit or external action is authorized now.
