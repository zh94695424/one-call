# PA46 aggregate fix 1 — packaged migration cardinality

## Identity And Gate Boundary

- Task: `pa46-aggregate-fix1-gpt-20261201-01`; author: GPT/high via Codex CLI; date: December 1, 2026 (Asia/Shanghai).
- Work unit: `PA46-operations-audit-access-event-foundation`; authoring gate: `aggregate deepreview fix`.
- Read inputs: `docs/gateflow/project-execution-control.md` (including the active PA46 aggregate adjudication), both submitted aggregate reviews `docs/reviews/code-review-20261201-203600.md` and `docs/reviews/code-review-20261201-203601.md`, and the relevant CI JAR-smoke logic.
- Starting HEAD: `00cb0ef401af894ed8a051b1663aba692b51e8d3`; merged base: `9c9da8ce3f381c3d0182d9c56898e90a6a334b17`.
- Resolve only accepted `F-PA46-AGG-01`. Exactly two task-written repository paths: `.github/workflows/ci.yml` and this new artifact. Existing Control and review changes are intake state, not authored by this task.
- Author completion is not independent acceptance. **Next gate: `aggregate deepreview re-review`**, not `accepted deepreview commit`. No re-review is entered or requested by this task.

## Exact CI Delta

At `.github/workflows/ci.yml:3824`, change only:

```diff
-              assert len(packaged_migrations) == 20
+              assert len(packaged_migrations) == 21
```

The V021 singleton assertion, source-versus-packaged migration set equality, complete per-migration singleton/byte equality, V018–V020 singleton assertions, compiled-versus-packaged file set/byte equality, forbidden-file and class-interface assertions, and every other workflow line/requirement remain intact. A comparison against the pre-edit workflow confirms exactly this text substitution. The patch tool serializes the edited line with LF rather than its former CRLF; all other original line bytes remain unchanged. Git's canonical diff is one deletion and one insertion, with no other CI delta.

This fixes the deterministic contradiction: all 21 source migrations, including V021, must be packaged, so a cardinality of 20 cannot pass. The earlier Maven full-verify evidence is not a green result for this CI-only assertion or the entire required workflow.

## Validation Environment And Command Exits

The worktree's existing `.git` points to Windows `D:/codex-call/.git/worktrees/codex-call28`. The initial ordinary `git status --short` failed with Git's fatal not-a-repository diagnostic (Git exit 128); the initial grouped discovery command exited 1 because its final `rg --files` found no AGENTS files. No pointer or Git metadata was repaired. Subsequent Git commands used read-only environment overrides:

```bash
export GIT_DIR=/mnt/d/codex-call/.git/worktrees/codex-call28
export GIT_WORK_TREE="$PWD"
export GIT_OPTIONAL_LOCKS=0
```

All subsequent instruction/review/workflow inspection groups exited 0. Before edits, a Python snapshot recorded SHA256 for all **2,733 tracked files**, both untracked submitted reviews, the workflow bytes, starting status/HEAD and the existing JAR. Snapshot and initial `apply_patch` command group exited 0. Temporary validation state is outside the repository under `/tmp`.

Two preparatory byte-exact workflow validation attempts exited **1**, before running the JAR assertions: each expected unchanged CRLF on the edited line. The first patch and a subsequent explicit-CRLF `apply_patch` both applied successfully (patch exit 0), but the patch tool retained LF on that line. A read-only newline diagnostic and patch-preview command each exited 0. The final check accounts explicitly for this single edited-line serialization difference and verifies all other workflow bytes/text, rather than presenting the failed attempts as JAR passes.

### Bounded Existing-JAR Check — Exit 0

Artifact: `backend/target/onecall-runtime-0.0.1-SNAPSHOT.jar`, **40,335,137 bytes**, SHA256:

```text
a3461e290496faa8996357720c5ac1f964410ce5f612ef1a8e4de38a125b8af2
```

Executed a `python3` heredoc from the repository root, extracting the **actual corrected workflow code**, not substituting a hand-written weaker check:

```python
workflow = Path('.github/workflows/ci.yml').read_text()
block = workflow[workflow.index('          def direct_interfaces(data):'):
                 workflow.index('          print(f"PA11 firewall passed:')]
script = textwrap.dedent(block)
os.chdir('backend')
exec(compile(script, '.github/workflows/ci.yml:direct_interfaces-and-ZipFile-block', 'exec'))
```

The heredoc imported `os`, `re`, `struct`, `textwrap`, `zipfile` and `Path`, then ran additional ZIP CRC and hash checks. Observed results:

- Exactly **one** packaged `BOOT-INF/classes/db/migration/V021__audit_access_event.sql`.
- Packaged SQL migration set equals every source `src/main/resources/db/migration/V*.sql`; **21 packaged / 21 source** migrations.
- Each V001–V021 source migration occurs **once** and its packaged content equals `migration.read_bytes()` exactly. All 21 individual results printed `occurrences=1 byte_equal=True` with source SHA256; V021 SHA256 is `03085c9eb7e1c667fd96237088cdcd4f2c7946024b321425efdb87fa30eadd75`.
- All **872** compiled files match the packaged file set and bytes. V018–V020 singleton, prohibited private/ops files, duplicate ZIP entries, forbidden fixture/test configuration filenames and forbidden direct class interfaces also pass in the extracted CI block.
- `ZipFile.testzip()` returned `None` (all-entry CRC check passes). JAR SHA256 after validation equals the pre-edit snapshot.
- Command output ended `JAR_CHECK_EXIT=0; existing JAR unchanged; no build executed` and `bounded_jar_command_exit=0`.

The existing JAR is usable for this bounded assertion because its entire compiled-file payload matches current `target/classes`, all migration payloads match current sources, and ZIP integrity passes. This does not independently establish fresh compilation of all current Java source. No compilation/package command was necessary or executed; no target/private files were modified. No JVM/HTTP smoke, dependency-firewall prefix, Maven verify, Docker/PostgreSQL run, contract-regression job or hosted workflow was rerun. The accepted approximately 1.5-hour full suite was not rerun. This is a **bounded JAR assertion pass**, not a claim that the whole required workflow is green.

### Frozen-Base Verification — Exit 0

Executed a Python heredoc over V001–V020, `api/openapi/onecall-v1.openapi.yaml` and `docs/17-production-security-design-spec.md` (**22 paths**). For every path it compared `git hash-object --path=<path> --stdin` on current bytes to `git rev-parse 9c9da8ce3f381c3d0182d9c56898e90a6a334b17:<path>` and checked bytes from `git show <base>:<path>` against current content allowing only checkout CRLF/LF conversion. All canonical blob IDs match. All 22 working-copy raw byte comparisons to base blobs are false due solely to existing checkout line endings; no raw-byte identity to base blobs is claimed. Task-relative raw hashes remain unchanged.

Also executed `git diff --exit-code 9c9da8ce3f381c3d0182d9c56898e90a6a334b17 -- <the 22 exact paths>`: **exit 0**, no diff. Wrapper printed `FROZEN_BASE_CHECK_EXIT=0` and `frozen_base_command_exit=0`.

### Whitespace And Scope Verification

- `git diff --check`: **exit 0**. Git emitted checkout LF-to-CRLF warnings for existing files; these are not whitespace failures or task-authored changes.
- `git diff -- .github/workflows/ci.yml`: **exit 0**, only the 20-to-21 assertion change.
- Final post-artifact validation compares every tracked file's raw SHA256 to the pre-edit snapshot, both submitted reviews' raw SHA256, original status entries, HEAD, index, workflow bytes and unchanged JAR hash. It requires exactly one changed tracked path (CI), exactly one newly added untracked path (this artifact), no removed/extra status entry, unchanged pre-existing Control/reviews and no staged changes. Its exit/result is recorded in the final validation section below.

## Remaining Residuals — Classification And Ownership

| Item | Classification / owner / destination |
| --- | --- |
| F-PA46-AGG-01 | Author-fixed with bounded executed proof; independent aggregate re-review still required. No acceptance claim. |
| Historical docs/14 §13.4 gate incompatibility | Nonblocking deferred documentation-gate reconciliation; PA46 Controller + docs/14 (a0) owner, later docs-only unit. Not repaired or claimed green here. |
| Standalone mutation red/green/restoration experiment | Nonblocking unexecuted proof limit; PA46 Backend test hardening. Not performed or claimed closed. |
| A-O3 / F-PA46-CR-03 SQL-aborted cleanup-path appender test | Deferred-with-owner; PA46 Backend test hardening. Existing coverage is not promoted into this missing proof. |
| R-PA46-02 timestamp precision/range; R-PA46-09 JSON read width/stringification | Retained deferred risks; PA45/Security and PA45/Backend respectively, later remediation. |
| R-PA46-04 defensive controller branch; R-PA46-05 commit-before-serialization over-record | Retained bounded risks; PA46/Backend, later Operations hardening. |
| R-PA46-06 owner/superuser trigger bypass; R-PA46-07 wider append-fact principal; O6 trusted fingerprint | Deferred independent ACL/database hardening; PA46/Security, PA45/Security and existing ACL/database owners. Not WORM or attack-resistance proof. |
| R-PA46-08 access-event read model/index; R-PA46-10 retention/purge | Deferred scope; PA46/Operations later read surface, Operations/Backend docs/17 Q13. |
| R-PA46-11 actor/reason extension | Retained security-conformance risk; PA46/Security, later CHECK-relaxing migration if authorized. |
| R-PA46-12 shared-pool capacity/latency; R-PA46-14 amplification/starvation | Retained capacity/security risks; capacity unit/docs/18 and PA46/Security + Operations/docs17 Q13. No performance or production-readiness claim. |
| R-PA46-13 outage observability | Deferred Operations/observability; no new metric work in this task. |
| Full CI / runtime validation beyond extracted block | Not rerun, not established by this fix; Controller/CI gate owns subsequent validation. Prior accepted tests remain historical evidence only. |

No source, test, V001–V021, OpenAPI, docs/14, docs/17, POM, README, Control, existing artifact, `.codex`, target or private-file write is performed. No staging, commit, branch creation, push, PR operation, merge, approval, ready action, reviewer request, external comment or entry into re-review is performed.

## Final Validation Result

Post-artifact scope audit and command group completed with **exit 0**: `SCOPE_AUDIT_EXIT=0`, `scope_audit_command_exit=0`, `final_git_diff_check_exit=0`. All 2,733 tracked raw hashes were checked; only CI differs. Both submitted review hashes and the pre-existing modified Control hash match intake. The only added status entries are CI modified and this artifact untracked; pre-existing `.codex`, `backend/D:/` and both submitted untracked reviews remain as found. HEAD/index and the JAR hash are unchanged. Artifact trailing-whitespace validation passed. `git diff --stat -- .github/workflows/ci.yml` reports one insertion and one deletion. The evidence creation and final result-recording patches each exited 0.

Disposition: **author-complete for F-PA46-AGG-01, bounded checks passed; aggregate acceptance pending**. Next gate remains **`aggregate deepreview re-review`**. Stop here without entering that gate or performing any remote/Git write action.
