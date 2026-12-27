# PA54 CI timeout boundary registry — code-generation-ready plan

## 1. Authority, diagnosis, and gate

- Task: `pa54-plan-gpt-20261227-103505`; work unit: `PA54-ci-timeout-boundary-registry`.
- Planning branch: `codex/pa54-ci-timeout-boundary-registry`; starting HEAD: `546235fda5f2251032737c53ac443c7d3f864528`.
- Binding authority: `docs/gateflow/project-execution-control.md`, active PA54 goal. No blocking design question remains. Implementation-entry HEAD must be the subsequently accepted planning checkpoint, not assumed to remain the starting HEAD.
- Control records PA53 merge `755df0f143ec51880d6db072b4d8e99d59c80dae` and main run `51890570643`: classify/fast-contracts passed, but fast-java/full-runtime failed in `IvrActivationConfirmBoundaryTests.pinsExactAllowlistAndReconstructsPrePa52Bytes`. Containers were not reached; full-evidence failed transitively. This is a stale full-file inverse pin, not a renewed timeout failure.
- PA53 correctly changed the job timeout and existing Python assertion from 120 to 180. Its two new LF hashes differ from the PA52 inverse registry's current pins. Preserve PA53 bytes and repair the consuming registry, not the workflow or assertion.
- This session writes only this plan. It does not implement, run Maven/test suites, enter review, stage, commit, push, dispatch, or change remote state.

### Evidence consulted and precedence

Read the complete existing Java boundary registry and its restoration/assertion logic; inspect its PA51 adapter consumer and adjacent boundary consumers. Relevant evidence is PA52 plan v2 §§9.1–9.3 (especially finite inverses, self-reference exclusion, and PA52-before-PA51 composition), fix-6 closure, and S1 report's current/historical hashes, ordered-hunk ledger and retained failures; PA53 plan, completed implementation/retry report and current Control; PA48 timeout-fix report and CI-layering preservation precedent.

PA52's older report table has workflow current `95072be8...` and Python current `95290ecd...`; these are retained intermediate stages, NOT today's old-current pins. The live Java registry also retains subsequent PA52 firewall transitions through `7a58af2d...` and `eed406b3...` for the workflow, and through `55ec865b...` for Python. PA53's initially blocked text patch and successful byte-preserving retry remain historical evidence. PA48's 90→120 timeout and older test-count observations must not be rewritten as current facts. Current PA54 Control plus exact live bytes determine this repair.

## 2. Exact authoring scope

Future implementation-author allowlist is exactly:

| Path | Authorized operation |
| --- | --- |
| `backend/src/test/java/com/onecall/archtests/architecture/IvrActivationConfirmBoundaryTests.java` | Edit only the two existing `INVERSES` entries for `.github/workflows/ci.yml` and `.github/scripts/test_ci_validation.py` (currently lines 122 and 124): replace each outer current hash and append one exact `Change`. |
| `docs/gateflow/pa54-ci-timeout-boundary-registry-implementation.md` | Create one new implementation evidence report. |

The planning-author allowlist is only `docs/gateflow/pa54-ci-timeout-boundary-registry-plan.md`. The accepted plan is read-only during implementation. Control is Controller-owned/read-only. No workflow, `test_ci_validation.py`, `ci_validation.py`, production, other test, migration/schema, OpenAPI, POM, dependency, operations/current documentation or historical plan/report/review edit is authorized. The one new report is the sole documentation exception. Do not enroll either report or this plan in PA52's historical allowlist. Build-generated ignored outputs are validation byproducts, not authored source; do not stage or include them in the patch. All audit helpers, snapshots and logs belong outside the repository.

Before implementation, confirm branch, accepted checkpoint, clean authorized source, and existing dirty/untracked/index state. Capture immutable raw snapshots of the Java file, both CI inputs, accepted plan, Control, and protected tracked-file hashes outside the repository; retain index/HEAD/status evidence. Do not overwrite or recapture baselines after editing. Stop on unexplained pre-existing edits instead of cleaning or reverting another owner's work.

## 3. Exact representation and transitions

The actual records are `Change(String predecessor, String current, String beforeHash, String afterHash)` and `Inverse(String predecessorHash, String currentHash, List<Change> changes)`. There is no Java `Chain` type: “chain before/after” means each `Change`'s complete-file stage hashes.

- `predecessor`/`current` hold Base64 of literal UTF-8 LF **hunk bytes**, including indentation and trailing LF.
- `beforeHash`/`afterHash` are SHA-256 of the **entire LF-normalized file** immediately before/after that forward replacement, NOT hashes of the hunk, Base64 text, Java file, or raw CRLF checkout.
- Hunk SHA-256 values below are separate audit evidence; do not put them into those stage fields.
- Lists are forward chronological order. `restoreInverse` validates exact current full hash, reverses the list, checks each outgoing hash and exactly one current hunk occurrence, replaces it, checks the incoming full hash, then checks the independently pinned predecessor.
- `lf` means precisely UTF-8 bytes with CRLF replaced by LF. Do not strip whitespace, trim the final newline, remove lone CRs, add a BOM, or use platform-default encoding. Preserve original working-tree EOL bytes in the edited Java source and both untouched CI files.

### Workflow: append H11 after existing H1–H10

- Path: `.github/workflows/ci.yml`.
- Unchanged `predecessorHash`: `b9ec19f6a66efb52add3c92de89de02bc503d6850a4f966efaae46ba0206af02`.
- Old outer `currentHash` / new H11 `beforeHash`: `eed406b32e56ee5beb9cc658422b4f01f3143895532a637af381d8f1d27c8fa0`.
- New outer `currentHash` / H11 `afterHash`: `bad10c08c62e25826b6f5c25ae5226fe9c54b5e065212a5f3758a68979eafb02`.
- Literal old hunk is `b"    timeout-minutes: 120\n"`; new is `b"    timeout-minutes: 180\n"` (four leading spaces, trailing LF). Scope the uniquely occurring full line to `jobs.full-runtime`, not another job's timeout.
- Old/new hunk hashes: `3fd6c968141eafdb0f024a74f5fddcc5668023fd8a3256092b03dbaaa497a512` / `9ef213b071177973142b4e68a92a5f072b29489a96fe78122a5003ac48c6a315`.

Append precisely this element, retaining all ten old elements verbatim:

```java
new Change("ICAgIHRpbWVvdXQtbWludXRlczogMTIwCg==", "ICAgIHRpbWVvdXQtbWludXRlczogMTgwCg==", "eed406b32e56ee5beb9cc658422b4f01f3143895532a637af381d8f1d27c8fa0", "bad10c08c62e25826b6f5c25ae5226fe9c54b5e065212a5f3758a68979eafb02")
```

### Python assertion: append H5 after existing H1–H4

- Path: `.github/scripts/test_ci_validation.py`.
- Unchanged `predecessorHash`: `dc1957488fc7ac7efc40661c3607cdb81d302be7fb54986c31cb81fd033c817e`.
- Old outer `currentHash` / H5 `beforeHash`: `55ec865bd9682d370b905160a751e62c1a6d4d478b18c7ae3087e6206cd64944`.
- New outer `currentHash` / H5 `afterHash`: `0bc71153680a5c96d681ae1b11a04203eed056d319c42213a201bda01353f33c`.
- Literal old/new hunks are the entire line, with **30 leading spaces** and trailing LF:

```python
old = b'                              ("full-runtime", 120), ("full-evidence", 5)):\n'
new = b'                              ("full-runtime", 180), ("full-evidence", 5)):\n'
```

- Scope the unique line to `WorkflowContractTests.test_exact_events_permissions_timeouts`, retaining the full-evidence tuple and assertion body.
- Old/new hunk hashes: `965c89a815bb94b1a634918238f6048e9a9ae503cebdf63a357036ac2ca52ad3` / `1d006725f7f76fe03461746b49f1edcf4afc3feb073e5f61f914d6488302fc76`.

Append precisely this element, retaining all four old elements verbatim:

```java
new Change("ICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgKCJmdWxsLXJ1bnRpbWUiLCAxMjApLCAoImZ1bGwtZXZpZGVuY2UiLCA1KSk6Cg==", "ICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgKCJmdWxsLXJ1bnRpbWUiLCAxODApLCAoImZ1bGwtZXZpZGVuY2UiLCA1KSk6Cg==", "55ec865bd9682d370b905160a751e62c1a6d4d478b18c7ae3087e6206cd64944", "0bc71153680a5c96d681ae1b11a04203eed056d319c42213a201bda01353f33c")
```

### Preserve every previous stage, not just the endpoint

These are existing forward-stage hashes; their existing hunk payloads and every corresponding `beforeHash`/`afterHash` remain byte-for-byte unchanged. Each stage's incoming hash is the preceding row. Append only the new final stage above.

| Stage | Workflow complete LF SHA-256 |
| --- | --- |
| W0 predecessor | `b9ec19f6a66efb52add3c92de89de02bc503d6850a4f966efaae46ba0206af02` |
| W1 | `243482d75a66f89ce7ef32172f6e2dcab07d070efab445568ad6cecab49295bf` |
| W2 | `b4579ce1408c203d83ef3cd5532d923f89cc94db1a5f718265fadc5fe8b0db8a` |
| W3 | `11c439a13621bc196fd0bfa1a822c68d74bbd3956ca61aff6c577d23fc8aa4ee` |
| W4 | `8c6e70c12e4a528240c82a01687bbddad84d5a98096fb48f8e3391c2c249325e` |
| W5 | `478985edc6d4ff01490298bf9514dafb4bc673a5d5b0b5540348cd03fb462536` |
| W6 | `f2d2c53ebd396853e703b0dcafd1f679dbe7e4c2603f16a8e1420969093826db` |
| W7 | `65954b2799d9efe4fac7a2afda6be2bd31a5416b67fe93f5f39817e2ab289d8f` |
| W8 | `95072be89062c42daced239acc874ccda037f50eba15dfef240ffa69110b335f` |
| W9 | `7a58af2df33769df166cf36153bfe758f9b3c5bc4b55582c5c84e9a96256cd16` |
| W10 old current | `eed406b32e56ee5beb9cc658422b4f01f3143895532a637af381d8f1d27c8fa0` |

| Stage | Python complete LF SHA-256 |
| --- | --- |
| P0 predecessor | `dc1957488fc7ac7efc40661c3607cdb81d302be7fb54986c31cb81fd033c817e` |
| P1 | `0f9541fd2b9be0565ae6f3a0de8187d8da4938eb6a400fa9be5e8d82ad62a1a8` |
| P2 | `40aa3c01a964402cbd43e5eb4681fed67d6ebec687f8d07e87e5e490aaf079ea` |
| P3 | `95290ecd1fd6665d2ec7b0480d9cb289d331fc7dc244481403a55bdd303d4def` |
| P4 old current | `55ec865bd9682d370b905160a751e62c1a6d4d478b18c7ae3087e6206cd64944` |

Reverse order becomes W11→W10→…→W0 and P5→P4→…→P0. Forward reproduction of the old current must use the old chain; forward reproduction of today's bytes adds only the new terminal change. Do not replace H10/H4, prepend the new hunk, squash predecessors, or globally substitute the old current hash: it must remain as the old terminal `afterHash` AND the new terminal `beforeHash`.

## 4. Hard preservation and self-reference guards

- Keep all 30 inverse paths/keys, all 67 allowlist paths, 21 new-production paths, all 94 PA52 method identities and the existing six methods of this Java class. Only total `Change` count increases, 69→71; per-target lengths are 10→11 and 4→5. Other 28 inverse entries remain raw-byte identical.
- Do not change `Change`/`Inverse`, helper methods, method signatures, historical pass-through map, assertions, test annotations, inventories, path matching, hash/encoding behavior or test classification. No added helper/test class or 95th method. Existing deletion/duplication/payload/hash tamper loops automatically cover the appended elements.
- In particular preserve 67/30/21 and 94 assertions, unknown path/prefix/suffix rejection, LF/CRLF equivalence, predecessor pass-through, every mutation assertion, the item15 seven-hunk check and wrong-order permutations. Do not add old current stages to `prePa52Source`'s special historical map or relax its exact-current admission check.
- Preserve PA52→PA51→older composition, PA51 ALLOWLIST114/NEW_MAIN27/INVERSES6, item15 S0/S7 hashes `9bd0224087601de6f8c7d3fbda71060fe1475fa706e2cb35a7215b63dc3db330`/`e29dfe4c22ae809b26aa3f40c72af057dc4e0e9b893a3f075504c81a6d1b5663`, and all older consumers. No registry entry for `IvrActivationConfirmBoundaryTests.java` itself: embedding its own current digest creates a self-referential fixed-point problem.
- Published Java/report/plan hashes are external handoff evidence, never inserted into the object being hashed. Do not “refresh all hashes,” regenerate all Base64 hunks or recompute predecessor pins from new bytes. Preserve independently anchored historical truth.
- Inventories stay 440 production Java / 467 main files / 306 test Java, 177 unit classes / 1532 unit methods, 69 integration classes / 984 methods (246 / 2516 aggregate). No POM/XML/include/synthetic fixture constants change.

## 5. Executable external read-only derivation/audit

The following helper is deliberately outside the repo and adds no test identity. It parses every existing `Change` completely (including the last closing parenthesis), verifies exact literal serialization, derives both new changes from actual LF bytes, checks hunk scope and uniqueness, reverses old and new stages to the independently pinned predecessor, forward-reconstructs all stages, exercises CRLF normalization, and proves every other Java byte unchanged in `after` mode. It also audits all 30 resulting chains. It computes a candidate only in memory and never writes a repository source.

Create a unique external evidence directory at implementation entry; copy the unmodified Java bytes once as `boundary.before.java`, save this helper as `audit.py` there, and retain its hash. Run from the repository root:

```sh
export PA54_AUDIT_DIR="$(mktemp -d /tmp/pa54-registry.XXXXXXXX)"
cp backend/src/test/java/com/onecall/archtests/architecture/IvrActivationConfirmBoundaryTests.java "$PA54_AUDIT_DIR/boundary.before.java"
# Save the following Python block as "$PA54_AUDIT_DIR/audit.py", outside the repository.
python3 -B "$PA54_AUDIT_DIR/audit.py" "$PWD" "$PA54_AUDIT_DIR/boundary.before.java" before
# After the authorized Java patch, repeat with final argument: after
```

```python
import ast
import base64
import hashlib
from pathlib import Path
import re
import sys

root = Path(sys.argv[1]).resolve()
baseline_file = Path(sys.argv[2]).resolve()
mode = sys.argv[3]
assert mode in {"before", "after"}
java_path = "backend/src/test/java/com/onecall/archtests/architecture/IvrActivationConfirmBoundaryTests.java"
sha = lambda data: hashlib.sha256(data).hexdigest()
lf = lambda data: data.replace(b"\r\n", b"\n")
baseline = baseline_file.read_bytes()
assert sha(lf(baseline)) == "254ace0ee9a87dde5167bb9252d17a3a4b5693b97684d64c8c85dc7a0446b491"
entry_pattern = re.compile(r'^            Map\.entry\("([^"\n]+)", new Inverse\("([0-9a-f]{64})", "([0-9a-f]{64})", List\.of\((.*)\)\)\),?\r?$', re.M)
change_pattern = re.compile(r'new Change\("([A-Za-z0-9+/=]*)", "([A-Za-z0-9+/=]*)", "([0-9a-f]{64})", "([0-9a-f]{64})"\)')

def entries(source):
    parsed = {}
    for match in entry_pattern.finditer(source):
        path, predecessor, current, body = match.groups()
        pieces = list(change_pattern.finditer(body))
        assert ", ".join(piece.group() for piece in pieces) == body, path
        assert path not in parsed
        parsed[path] = (predecessor, current, [piece.groups() for piece in pieces], match)
    assert len(parsed) == 30
    return parsed

def forward(data, changes):
    for old_b64, new_b64, before, after in changes:
        old = base64.b64decode(old_b64, validate=True)
        new = base64.b64decode(new_b64, validate=True)
        assert old and new and sha(data) == before and data.count(old) == 1
        data = data.replace(old, new)
        assert sha(data) == after
    return data

def reverse(data, predecessor, current, changes):
    assert sha(data) == current
    for old_b64, new_b64, before, after in reversed(changes):
        old = base64.b64decode(old_b64, validate=True)
        new = base64.b64decode(new_b64, validate=True)
        assert old and new and sha(data) == after and data.count(new) == 1
        data = data.replace(new, old)
        assert sha(data) == before
    assert sha(data) == predecessor
    return data

def must_reject(action):
    try:
        action()
    except (AssertionError, ValueError):
        return
    raise AssertionError("negative control was accepted")

source = baseline.decode("utf-8")
original = entries(source)
assert sum(len(value[2]) for value in original.values()) == 69
allowlist = source.split("ALLOWLIST = Set.of(", 1)[1].split(");", 1)[0]
new_main = source.split("NEW_MAIN = Map.ofEntries(", 1)[1].split("\n    );", 1)[0]
methods = source.split("METHODS = Map.ofEntries(", 1)[1].split("\n    );", 1)[0]
assert len(re.findall(r'"[^"]+"', allowlist)) == 67
assert new_main.count("Map.entry(") == 21
assert sum(len(re.findall(r'"[^"]+"', body)) for body in re.findall(r'Set.of\((.*?)\)', methods)) == 94
specs = {
    ".github/workflows/ci.yml": (
        b"    timeout-minutes: 120\n", b"    timeout-minutes: 180\n",
        "bad10c08c62e25826b6f5c25ae5226fe9c54b5e065212a5f3758a68979eafb02", 10),
    ".github/scripts/test_ci_validation.py": (
        b'                              ("full-runtime", 120), ("full-evidence", 5)):\n',
        b'                              ("full-runtime", 180), ("full-evidence", 5)):\n',
        "0bc71153680a5c96d681ae1b11a04203eed056d319c42213a201bda01353f33c", 4),
}
expected = source
for path, (old, new, target_hash, count) in specs.items():
    predecessor, current, changes, match = original[path]
    live = lf((root / path).read_bytes())
    assert b"\r" not in live and sha(live) == target_hash
    assert len(changes) == count and live.count(new) == 1 and live.count(old) == 0
    prior = live.replace(new, old)
    assert sha(prior) == current and prior.count(old) == 1
    if path.endswith(".yml"):
        headers = list(re.finditer(rb"^  [a-z][a-z0-9-]*:\n", live, re.M))
        positions = [index for index, header in enumerate(headers) if header.group() == b"  full-runtime:\n"]
        assert len(positions) == 1
        index = positions[0]
        end = headers[index + 1].start() if index + 1 < len(headers) else len(live)
        assert live[headers[index].start():end].count(new) == 1
    else:
        tree = ast.parse(live)
        selected = [method for klass in tree.body if isinstance(klass, ast.ClassDef)
                    and klass.name == "WorkflowContractTests" for method in klass.body
                    if isinstance(method, ast.FunctionDef)
                    and method.name == "test_exact_events_permissions_timeouts"]
        assert len(selected) == 1
        method = selected[0]
        assert b"".join(live.splitlines(keepends=True)[method.lineno-1:method.end_lineno]).count(new) == 1
        identities = [f"{klass.name}.{method.name}" for klass in tree.body
                      if isinstance(klass, ast.ClassDef) for method in klass.body
                      if isinstance(method, ast.FunctionDef) and method.name.startswith("test_")]
        assert len(identities) == len(set(identities)) == 91
    old_b64 = base64.b64encode(old).decode()
    new_b64 = base64.b64encode(new).decode()
    change = (old_b64, new_b64, current, target_hash)
    print(path, "BLOCK_HASHES", sha(old), sha(new))
    print('new Change("' + '", "'.join(change) + '")')
    historical = reverse(prior, predecessor, current, changes)
    assert forward(historical, changes) == prior
    assert forward(prior, [change]) == live
    assert reverse(live, predecessor, target_hash, changes + [change]) == historical
    assert reverse(lf(live.replace(b"\n", b"\r\n")), predecessor, target_hash, changes + [change]) == historical
    upgraded = changes + [change]
    must_reject(lambda: reverse(prior, predecessor, target_hash, upgraded))
    for damaged in (b"X" + live, live + b"X"):
        must_reject(lambda: reverse(damaged, predecessor, target_hash, upgraded))
    corrupted = (old_b64, base64.b64encode(new + b"X").decode(), current, target_hash)
    wrong_hash = (old_b64, new_b64, "0" * 64, target_hash)
    for altered in (changes, upgraded + [change], changes[:-1] + [change, changes[-1]],
                    changes + [corrupted], changes + [wrong_hash]):
        must_reject(lambda: reverse(live, predecessor, target_hash, altered))
    replacement = match.group().replace('"' + current + '", List.of(', '"' + target_hash + '", List.of(', 1)
    insertion = replacement.rfind(")))")
    replacement = replacement[:insertion] + ', new Change("' + '", "'.join(change) + '")' + replacement[insertion:]
    assert expected.count(match.group()) == 1
    expected = expected.replace(match.group(), replacement, 1)
    print("OLD_NEW_PREDECESSOR_ROUND_TRIPS_OK", path)

candidate = (root / java_path).read_bytes()
assert candidate == (baseline if mode == "before" else expected.encode("utf-8"))
updated = entries(expected)
assert sum(len(value[2]) for value in updated.values()) == 71
for path, (predecessor, current, changes, _) in updated.items():
    live = lf((root / path).read_bytes())
    historical = reverse(live, predecessor, current, changes)
    assert forward(historical, changes) == live
    print("ALL_CHAIN_OK", path, len(changes))
print("PASS", mode, "30 inverses / 67 paths / 21 new production / 94 identities; 69 -> 71 changes")
```

The baseline LF Java hash above is the planning-entry source, not the future changed source. A mismatch means stop and reconcile the accepted checkpoint; do not just update the constant. This helper is a source audit, not a replacement for executing Java assertions. The helper also requires in-memory new-chain rejection of the old-current bytes, any prefix/suffix byte, a deleted or duplicated appended change, swapped last-two changes, a corrupted payload, and a zeroed stage hash; the negative-control wrapper asserts that rejection actually occurs. Keep old-chain restoration of old-current bytes as the positive control. Do not demand that the upgraded registry admit obsolete intermediate current states.

## 6. Implementation and required validation sequence

1. Freeze baseline/authority as in §2, hash both CI files in raw and LF form, record the existing index and protected files, and run the external helper in `before` mode. Its expected full-file hashes are binding; the PA53 current inputs themselves must not be changed. Record Java/OS versions and Maven wrapper prerequisites (JDK 21 per POM).
2. Construct a surgical structured patch for only the two registry lines. Preserve raw Java EOL style. Prefer external old/new byte copies and a binary-safe `git diff --no-index --binary` patch if text hunks cannot preserve CRLF; rewrite only patch path headers to the authorized Java path. Run `git apply --check` before `git apply`. Never force with whitespace-ignore, normalize the file, change git config/attributes, or fall back to broad text replacement. Stop on a failed preflight; PA53 demonstrates why LF context against CRLF is a real risk.
3. Run the helper in `after` mode and the in-memory negative checks. Require exact baseline-plus-two-updates equality, 30 successful old/new chain round trips, unchanged inventories and unchanged raw bytes for both CI files and every protected path. Inspect the long-line diff; two changed entries do not authorize changes elsewhere in either line.
4. Compile and execute the changed class, then its adjacent boundary consumers, from `backend`:

   ```sh
   ./mvnw -B -ntp -Dtest=IvrActivationConfirmBoundaryTests test
   ./mvnw -B -ntp -Dtest=IvrActivationConfirmBoundaryTests,IvrInboundResolveBoundaryTests,CustomerCatalogOfferReadAclBoundaryTests,ModuleBoundaryTests,OperationsCatalogVersionBoundaryTests,OperationsCatalogDraftBoundaryTests,CustomerOrderCreationBoundaryTests,CustomerOrderReadBoundaryTests,OperationsTrialPolicyWriteBoundaryTests,CustomerOutboundCallTaskBoundaryTests,EvidenceRoleIvrAssociationAclBoundaryTests test
   ```

   Require the changed class's six existing methods and all selected classes to execute, zero failures/errors/skips. This tests the real compiled `restoreInverse`, negatives and PA52-before-PA51 consumers; passing a Python model alone is insufficient. Do not alter production/test sources or POM to get compilation to pass.
5. Run the complete unchanged offline suite from the repository root:

   ```sh
   python3 -B -m unittest discover -s .github/scripts -p 'test_ci_validation.py'
   ```

   Require exactly 91 tests, `OK`, zero failures/errors/skips; retain identities and exit code. Do not use a selected-method subset or silently call a different discovery directory. CI input byte equality also proves its prior frozen job/body/hash assertions remain unchanged.
6. **Require the full unfiltered non-container unit suite for implementation completion**, from `backend`:

   ```sh
   ./mvnw -B -ntp test
   ```

   This is proportionate despite a two-line registry repair: a central test adapter is imported by multiple historical consumers, and the reported failure is in fast-java as well as full-runtime. The previous PA53 offline-only validation could not detect this coupling. Expect the existing 177 Surefire classes / 1532 tests, zero failures/errors/skips, without `-Dtest`, exclusions, skip flags or the container profile. Focused results are intermediate evidence, not a substitute. If environment/resources/dependencies prevent this run, record a blocker and leave completion pending; only the Controller may explicitly adjudicate a narrower acceptance, not the author silently waive it. Archive each command's fresh XML/logs before a later run overwrites them; report exact start/end/exit and aggregate only that run's fresh XML, never stale totals.
7. Run `git diff --check`, inspect source diff/status, compare protected raw snapshots and tracked-file manifests, verify no new test identities/classes or changed index/HEAD, then create the one authorized report and repeat scope/whitespace checks. Report both source LF hashes and final report raw/LF hashes externally. Ensure final author diff is only the Java file plus the new report, with the accepted plan and Controller-owned changes distinguished from the author delta.

Do not run `-Pcontainer-smoke`, Failsafe integration tests, `clean verify`, full container runtime, JAR/security reruns or hosted dispatch in this work unit without a new direct reason/authorization. No production, build, dependency, workflow command or container behavior changes; the deterministic adapter repair is exercised by compilation, focused consumers, the 91-test suite and full unit suite. Deleting build output via `clean` is unnecessary. If unit validation identifies an actual container-sensitive dependency, stop with evidence for scope/validation adjudication rather than start an unbounded multi-hour run.

## 7. Risks and stop conditions

- Wrong hash domain (raw CRLF/hunk/Base64/Java instead of complete LF input), lost indentation/newline, ambiguous anchor or wrong job/method: stop if any expected digest, unique occurrence or scoped match fails.
- Hash-only repin or new hunk in the wrong position: the terminal hashes may look correct while reverse reconstruction fails. Require both old-stage and new-stage round trips, every intermediate hash, all old payloads unchanged, and the real Java negative loops.
- Parser silently drops the final `Change`: require full-body consumption and original 10/4 lengths, total69, upgraded11/5, total71. Never infer stages from an older report alone.
- Self-reference, squashed history, changed historical allowances, method/assertion edits, inventory drift, extra paths, pre-existing source drift, unexpected index movement, unavailable exact baseline or failed structured patch: stop; no broad “repair” is authorized.
- Any required test fails/is skipped/cannot run or counts differ: preserve authentic failing logs, do not soften hashes/assertions or alter tests/CI to fit. Investigate read-only; request Controller adjudication for any new write need. Do not claim completion, hosted green or review approval.
- External diagnostics must not accidentally execute workflow bodies, access credentials, mutate remote state, add repo scripts/caches, or turn this into timeout/runtime optimization. Keep helper files outside the repo and use Python `-B`.

## 8. Completion report and remaining gate

Implementation report must contain: (1) task/branch/entry and final HEAD, accepted plan identity and exact two-path author delta; (2) old/new complete hashes, hunk hashes/Base64 and original→new change counts; (3) evidence that all previous stages/payloads, 28 other entries, 67/30/21/94 inventories and both raw CI inputs are unchanged; (4) old/new/all-chain and negative audit commands/results; (5) exact focused, adjacent, 91-test and full-unit commands, timings, exits, fresh report totals and any retained failed attempts; (6) `git diff --check`, raw/LF source/report hashes, protected-file/index checks and external evidence paths; (7) explicit residuals and stop boundary. Keep the report's own digest in external handoff output, not embedded in itself.

Planning checks performed here: inspected supplied/local evidence, verified actual PA53 LF hashes, derived the two literal changes, and successfully ran the external read-only audit in `before` mode and tested `after` mode against an in-memory-only Java candidate, including upgraded chain reconstruction for all30 entries and the negative controls. No source was edited and no Maven/JUnit/Python test suite or hosted run was executed. These audits are not implementation acceptance or independent review.

Residual hosted observation remains with CI/Controller: on a future exact-head run, observe fast-java and full-runtime advancing past this boundary; then observe actual container execution/completion and full-evidence resolution. Neither a local pass nor the historical 2516-test clean verification proves hosted success, `FULL EXECUTED`, or that 180 minutes will suffice. A later timeout or runtime failure is separately diagnosed, not permission to modify this registry's assertions or timeout again. The known operations-document timeout discrepancy stays with its separately authorized owner.

Stop this planning session after the plan artifact and raw/LF hash handoff. Next gate is independent plan review under the Controller, not implementation. After acceptance and explicit authorization, one bounded implementation slice writes the Java repair/report and stops before independent code review. No review dispatch, stage/commit, push, PR mutation, merge or later gate is performed by this planner.
