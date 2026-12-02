# PA48 — aggregate deep code review (S1 + S2, final current tree)

- Task: `pa48-ci-validation-layering-aggregate-review-a-ds-20261203-01`.
- Reviewer: `deepseek-flash[1m]`; method: `deepreview` (adversarial, evidence-first). Date: 2026-12-03 (local).
- Workspace: `/mnt/c/Temp/pa48-aggregate-review-a-20261203`.
- Checkpoint under review: `5646a031e30ef7f148fb68bb8c187e9c7ad8dfe8`; base: `39f8fdf9fcf29cfcb73c9faa2a4f025fd3b5dee9`.
- Scope: complete PA48 S1+S2 range and the current workflow/helper/tests/operations-doc end state, judged against the accepted plan (`docs/gateflow/pa48-ci-validation-layering-plan.md`), fix-1 closures, and the S1/S2 implementation records.
- Verdict: **PASS WITH RISKS** — no demonstrated false-green or provenance bypass found in the fail-closed design; one substantive hosted-environment risk and two test/coverage blind spots remain (all fail-closed, none weaken coverage).

## Manifest (files reviewed; line counts from `wc -l`)

| Path | Lines | Role |
| --- | --- | --- |
| `.github/workflows/ci.yml` | 4002 | 5-job graph, preserved full/contract bodies, attest/upload, resolver |
| `.github/scripts/ci_validation.py` | 603 | classifier, identity, REST verifier, attest/resolve, unit-report gate |
| `.github/scripts/test_ci_validation.py` | 1151 | offline fixtures / policy / archive / graph tests |
| `docs/operations/ci-validation-layering.md` | 216 | operational contract |
| `docs/gateflow/pa48-ci-validation-layering-plan.md` | 349 | accepted plan (binding) |
| `docs/gateflow/pa48-ci-validation-layering-plan-fix-1.md` | 57 | five accepted finding closures |
| `docs/gateflow/pa48-ci-validation-layering-s1-implementation.md` | 366 | S1 record |
| `docs/gateflow/pa48-ci-validation-layering-s1-implementation-blocker-1.md` | 73 | historical blocker |
| `docs/gateflow/pa48-ci-validation-layering-s2-implementation.md` | 258 | S2 record |

Not inspected (by instruction): current peer review outputs, private `.codex`/`.pa*` state, other agents' artifacts. No repository file other than this artifact was created or modified. Git worktree pointer on this host resolves to a Windows path (`D:/…`), so no `git diff`/`log` was available to this review; conclusions rest on direct file reading plus documentary evidence.

## Findings (most severe first)

### F1 — Medium — Reuse viability rests on the workflow-runs *list* endpoint publishing full `pull_requests`/repository objects; offline fixtures cannot detect list-vs-detail divergence

- **Entry/input:** a `pull_request`/`synchronize` event with a legitimately verified older full origin.
- **Branch/location:** `.github/scripts/ci_validation.py:361-374` (`bind_run` PR association on the discovery item), `:424-427` (cross-endpoint object equality that includes `pull_requests`, `repository`, `head_repository`), and `:476-484` (`classify` discovery loop) versus `.github/scripts/test_ci_validation.py:547-554`, `:556-569` (fixtures reuse one `run_record` dict for the list route, latest route, and attempt route).
- **Expected:** classification filters the discovery page by the plan's identifying fields (repo id, workflow id/path, event, PR number, head sha, base sha, run/attempt, completed-success) and tolerates list-endpoint metadata that differs in *shape* from the detail endpoints, so an authentic origin still yields `full_required=false`.
- **Actual:** the discovery loop calls `bind_run(...)` (current=False) on each `workflow_runs[]` list item, which requires `len(run["pull_requests"]) == 1` and a populated head/base repo. It then requires `run[field] == discovered[field]` for `repository`, `head_repository`, and `pull_requests` between the detail/attempt objects and the list item. The fixtures populate all routes from the **same** dict, so a list response with an empty/short `pull_requests` (a long-standing, widely reported GitHub Actions list-endpoint behavior) or a differently-shaped `repository` object is never exercised.
- **Direct evidence:** `bind_run` returns-or-raises on the discovery item at `:361-372`; the full-object equality is at `:424-427`; `classify` swallows the failure and continues (`:488-491`), then falls through to `reason="full_no_origin"` (`:492`). Tests build one shared record: `self.origin_run = self.run_record(self.origin)` is placed at the discovery route (`:538-539`) and again via `install_origin` at the latest/attempt routes (`:559-560`).
- **Impact:** if the hosted list endpoint omits PR association, *every* eligible docs-only synchronize falls back to full. That is fail-closed (no false-green, no coverage loss) but silently defeats G3 (the entire S2 objective) and would only surface in the unrun hosted B→A→C scenarios. The plan explicitly requires exact provenance agreement; it does not require whole-object equality between list and detail endpoints, so this is stricter than the accepted design.
- **Actionable fix:** (a) tolerate an absent/empty `pull_requests` on discovery and bind PR identity only from the authenticated detail/attempt object (or query `runs?head_sha=`); and (b) compare only the plan's identifying fields, not entire `repository`/`head_repository`/`pull_requests` objects, or normalize them. Add a fixture where the discovery item has `pull_requests: []` (and a reduced `repository` object) but the detail/attempt endpoints are authoritative and reuse must still succeed; keep a negative where they genuinely disagree on identity.
- **Risk if unfixed:** not a correctness/security hole; a functional deliverability risk for S2 that local green cannot reveal.
- **Severity:** Medium.

### F2 — Low — No offline evidence that `actions/upload-artifact@v4` ZIP metadata satisfies `read_evidence`'s strict single-root-entry/regular-mode contract

- **Location:** `.github/scripts/ci_validation.py:268-281` (`read_evidence`: exactly one entry named `evidence.json`, `orig_filename == filename`, regular/non-symlink `S_IFMT`, unencrypted, ≤16 KiB) consumed by `verify_origin` (`:451`) for the *current-attempt* executed path.
- **Expected:** the uploaded artifact's archive shape is asserted (or at least documented) so `FULL EXECUTED` resolution cannot be systematically rejected by entry nesting/mode.
- **Actual:** the offline tests synthesize the ZIP themselves (`evidence_zip`, `test_ci_validation.py:444-452`) and therefore prove `read_evidence` logic, not upload-artifact's emitted layout (root entry vs. path prefix, `create_system`/`external_attr` mode). If the action emits a nested/odd entry, `FULL EXECUTED` resolves red (fail-closed) and the Controller must recover.
- **Impact:** fail-closed only; would surface as repeated red `full-evidence` on every runtime-sensitive PR. No false-green.
- **Actionable fix:** once a hosted `full-runtime` has run, capture its artifact ZIP shape in the Controller record; optionally relax `read_evidence` to accept the documented upload-artifact layout (e.g., allow a single `pa48-full-evidence/` prefix) if it differs.
- **Severity:** Low (hosted-observation item, owned by Controller).

### F3 — Low — `current_context` strictly requires a two-parent synthetic merge; conflicted/merge-fallback PR heads will fail resolution rather than just forcing full

- **Location:** `.github/scripts/ci_validation.py:242-245` (parents must equal `[base_sha, head_sha]`), reached by `attest` (`:498-504`) in `full-runtime`.
- **Expected per plan §4.1:** "Validate that merge commit's two parents are the event base/head; mismatch/missing object cannot permit reuse." For classification this yields full (correct). For `attest`, the same check fails the *full job itself*.
- **Actual:** on GitHub events where `github.sha` is the head commit rather than a produced merge (e.g., an unmergeable PR whose synthetic merge ref is absent), `attest` raises, the `full-runtime` job fails, and `full-evidence` fails. This is fail-closed but turns a validation limitation into a red run rather than a full-only result.
- **Impact:** operational noise / Controller friction on conflicted PRs; no false-green.
- **Actionable fix:** acceptable as-is under the plan, but document that conflicted PR heads cannot receive `FULL EXECUTED` and require the Controller's manual recovery path; or, for non-reuse `attest`, record the actual single-parent identity and let resolution fail explicitly rather than at the upstream job.
- **Severity:** Low.

### No material finding found on the following adversarial targets

- **False-green:** none found. Every uncertain path (`classify` bare `except`, missing/failed classifier, missing origin, API/Git/ZIP/JSON mismatch, deadline) resolves to `full_required=true`; `resolve` re-verifies independently and never echoes green on a skipped full. Reuse additionally re-checks exact base, ancestor head, nonempty docs-only `origin_head..current_head` diff, workflow blob, and current-merge digest (`eligible_origin`, `:407-412`).
- **Provenance:** origin is bound by repository/workflow-id/path/event/PR/older-run/completed-success/exact-attempt/one-successful-`full-runtime`-job/one-attempt-named-live-artifact, with artifact `workflow_run` id/repo/head-repo/head-sha binding (`:348-455`). The record cannot self-assert its artifact ID.
- **Allowlist:** anchored `re.fullmatch`, `100644 blob` only, UTF-8/control/traversal/backslash/nested rejection, additions (`000000`→`100644`) or true modifications only, `--no-renames`, `core.abbrev=40`, duplicate-path rejection, nonempty diff required (`:141-176`, `:197-213`).
- **Archive:** 64 KiB download cap, ≤16 KiB JSON, one entry, no traversal/duplicate/symlink/encrypted/non-regular, 16 385-byte read cap defeats zip-bomb size lies, strict JSON (duplicate keys, nonfinite) (`:257-281`).
- **Cancellation/concurrency:** workflow-level concurrency absent; only `full-runtime` holds `ci-full-…` with `cancel-in-progress: true`; fast jobs and resolver are lock-free; failed/in-progress/cancelled candidates cannot become evidence (`workflow:78-85`; `bind_run:354-360`; `test:269-290`, `:944-953`).
- **Preservation:** six decoded full bodies remain the only pre-attest run steps in original order; `attest`/`upload` are appended after the firewall with no `if:`/`always()`; contract job commands/pins/dirs frozen by test. (Hashes not independently recomputed here — see limits.)
- **S1/S2 coupling:** S2's policy/ops/implementation docs are *not* allowlisted, so S2's own workflow/policy change is runtime-sensitive and forces full (no S1/PA47 reuse). Fast-java still runs the complete helper suite and `./mvnw test` without container-smoke/packaging; `unit-reports` remains a same-job freshness gate.
- **Events:** `opened/reopened/synchronize/ready_for_review/converted_to_draft`, push `[main]`, `workflow_dispatch`; no paths filters; no `pull_request_target`/`workflow_run`; only `pull_request`+`synchronize` may reuse; forks/base-change/retarget default full.

## Open questions (hosted-only; Controller)

1. Does the hosted `GET /repos/{owner}/{repo}/actions/runs?event=pull_request&status=success` page populate `pull_requests`, `repository`, `head_repository` identically enough to the detail endpoints to satisfy `bind_run`/the `:424-427` equality? (Determines whether F1 disables reuse in production.)
2. Does `actions/upload-artifact@v4` emit exactly one root `evidence.json` with regular mode/no encryption as `read_evidence` requires? (F2.)
3. Does the synthetic-merge projection of a docs-only descendant equal the attested origin digest when `base_sha` is identical, as the design assumes? (V4 scenario A/C.)

## Classified residual risks (owners / destination)

| Residual | Owner / destination |
| --- | --- |
| Hosted B→A→C, real timings, API envelopes, artifact delivery, cancellation/order, actual 145/1304 + 54/826 / Testcontainers / both JAR smokes / firewall | Controller: later authorized hosted intake; not claimed by this review. |
| Discovered/executed reuse viability (F1) and upload-artifact ZIP shape (F2) | CI implementer + Controller: confirm in the hosted scenarios; add the discovery-omits-PR fixture before relying on G3. |
| Conflicted/merge-fallback PR heads cannot reach `FULL EXECUTED` (F3) | Controller: manual full recovery; document in the operational contract. |
| Equal tree ≠ immutable runner/environment freshness | Controller: manual full revalidation when freshness is needed; no stronger guarantee asserted. |
| No branch protection/ruleset; an authorized contributor (or a same-repo/fork PR whose merge edits `ci.yml`/`ci_validation.py`) can tamper with the very policy that decides reuse | Repository owner: separate administration decision. This is an **accepted PA48 residual** (plan §9), not a defect of S2; a malicious PR rewriting CI is out of scope for tree-digest reuse. |
| Inherited PA46/PA47 production limits | Existing Backend/Security/Operations owners; not expanded by PA48. |

## Validation performed and limits

**Performed (static, bounded, read-only):** full read of the workflow (job graph, triggers, permissions, conditions, concurrency, attest/upload placement), the helper (all functions), the 1 151-line test module, the operations doc, and all five PA48 gate artifacts; line-precise cross-checking of each plan §4/§5 contract and each fix-1 closure against the code; adversarial audit of every exception path for fail-open behavior.

**Attempted but blocked by the review sandbox (reported honestly, not as a PASS):**
- `python3 -B -m unittest discover -s .github/scripts -p test_ci_validation.py` — the harness denied execution (`This command requires approval`), so the author-reported `Ran 86 tests … OK` could **not** be independently reproduced here.
- `/mnt/c/Temp/actionlint-1.7.12/actionlint .github/workflows/ci.yml` — the actionlint directory lies outside the allowed workspace and is inaccessible to this session; no actionlint result is claimed.
- `git diff --check` / byte-level fingerprint recomputation — the worktree `.git` pointer resolves to the Windows path `D:/codex-call/...`, which is unreachable from this WSL session; the six decoded-body SHA256s and the `fast-contracts` normalized hash were therefore verified only as *documentary consistency* (plan values == S1/S2 records == hard-coded test constants), not independently recomputed.

**Machine/tooling:** Python 3.10.12 present; sandbox denies running project Python with arguments and denies the out-of-workspace actionlint binary. Consequently this review is a static + documentary aggregate review, not a local green execution. That matches the plan's own stance that local green ≠ hosted proof and that V1/V3 are later execution gates.

## Plan conformance summary

| Plan requirement | Status |
| --- | --- |
| Five-job DAG; fast independent; full needs only classify; resolver `always()` needs all four | Matches (`ci.yml:13-85`, `:3910-3928`); test `:266-290` |
| Exact triggers/types, no paths filters, no privileged events | Matches (`ci.yml:3-8`); test `:309-324` |
| Event-SHA checkout, `persist-credentials: false`, fetch-depth 0 for classify/resolve | Matches (`ci.yml:29-33`, `:3919-3923`); test `:300-307`, `:331-332` |
| Only full holds PR/ref concurrency, cancel-in-progress | Matches (`ci.yml:83-85`); test `:280-290` |
| Fast-java: unittest → fresh target → `./mvnw test` → unit-reports; no container-smoke | Matches (`ci.yml:57-76`); test `:292-298` |
| Full preserves six bodies + JAR smokes + firewall; attest/upload appended, success-only | Matches (`ci.yml:100-3908`); test `:431-441`, `:326-341` |
| Narrow allowlist, projections/diff, exact base + ancestor-head, fail-closed | Matches (`ci_validation.py:141-213`, `:407-412`) |
| Bounded discovery, strict artifact/JSON, resolver distinguishes executed/reused | Matches (`:289-538`) |
| Read-only permissions; no PAT/secrets/write; token only on API steps | Matches (`ci.yml:10-19`, `:3915-3927`); test `:309-324` |
| Fix-1 A-01..A-04/B-01/B-02 closures | Reflected in code and tests (origin-first discovery, no `before`, current-merge digest, full-only concurrency, independent scheduling, escaped-dot allowlist) |

## Conclusion

The S1+S2 implementation is faithful to the accepted plan and the fix-1 closures, and the reuse path is engineered fail-closed: I found **no false-green, provenance bypass, event/cancellation/allowlist/archive/preservation defect, or coverage-weakening change**. The residual exposure is deliverability of the reuse optimization itself (F1/F2) and a narrow conflicted-PR operational friction (F3), all of which require the still-unrun hosted B→A→C intake — exactly the Controller-owned residual the plan already carves out. Recommend **pass with risks**: accept the design, but before claiming G3 delivered, have the Controller (i) confirm the list-endpoint `pull_requests` behavior in the hosted scenarios and (ii) record the upload-artifact ZIP shape, adding the discovery-omits-PR fixture if the list endpoint is empty; route F1/F2/F3 to the CI implementer/Controller as listed.
