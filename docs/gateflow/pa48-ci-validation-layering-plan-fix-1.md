# PA48 — CI validation layering plan fix 1

- Task: `pa48-ci-validation-layering-plan-fix1-gpt-20261202-01`.
- Runtime/provider: Codex Runner / GPT; date: 2026-12-02.
- Work unit/gate: `PA48-ci-validation-layering` / `plan fix`.
- Binding intake: PA48 goal, both submitted reviews and Controller adjudications in `docs/gateflow/project-execution-control.md`; reviews `docs/reviews/plan-review-20261202-142032.md` and `docs/reviews/plan-review-20261202-142450.md`.
- Result: cumulative plan amended for the five accepted findings only. This is a correction submission, not independent review, plan acceptance, implementation authorization or hosted-green evidence.

## 1. Exact write scope

1. Updated `docs/gateflow/pa48-ci-validation-layering-plan.md`.
2. Created `docs/gateflow/pa48-ci-validation-layering-plan-fix-1.md` (this artifact).

All other repository paths remain read-only. No workflow, script, source, test, POM, API, migration, README, Control or review artifact changed. Private `.codex`, `.pa8-*`, generated targets and private configuration were not opened or copied. Temporary validation tooling is outside the repository, under `/tmp`; no implementation helper was added.

## 2. Accepted finding closures

| Finding | Correction and aligned destinations in the cumulative plan |
| --- | --- |
| `PA48-PLAN-A-01` — high | §§4.1–4.3 and 5.2 now discover a provenance-verified successful full origin first, require identical base and origin-head ancestry, and use only the nonempty `origin_head..current_head` docs guard. Current event is exactly same-repository `pull_request` / `synchronize`; real PR head/base/number fields supply identity. No push-style event-before dependency and no `base..head` substitution. V2 explicitly tests absent/irrelevant fake `before`, missing/zero/non-ancestor origin heads, changed base and mixed/runtime paths. |
| `PA48-PLAN-A-02` — high | §§4.3/5.2 require the current event synthetic merge's parent-validated projection to equal the authenticated full-origin digest after exact repository/workflow/event/PR/job/run/attempt/artifact/base/ancestor-head checks. Full attestation validates its own merge at creation. The historical merge SHA is retained only as audit identity: no re-fetch, projection or ancestry requirement for it. Current merge/base/head and origin head in current ancestry are the only required Git identities now. V2 positively requires reuse with the historical merge absent/unfetchable and negatively rejects policy/digest/provenance mismatches. Classification uncertainty is full; proof loss at resolution fails and requires recovery full. |
| `PA48-PLAN-A-03` / `PA48-PLAN-B-02` — medium | §5 skeleton, §5.3, S1/S2, goal mapping, V2/V4 and residuals remove workflow-level per-SHA non-cancellation. S1 already puts only `full-runtime` in a PR/ref group with `cancel-in-progress: true`, one running/one pending full candidate under GitHub concurrency semantics. Fast jobs remain lock-free and independently schedulable. Cancelled/incomplete work is never evidence; completed successful origins survive eligible skipped-full docs descendants. Late arrival/cancellation ordering requires final-candidate reconciliation and full recovery, not an assumed newest-first scheduler. |
| `PA48-PLAN-B-01` — high | Graph, S1 validation and V4 B now promise independent scheduling and separate actionable results, not fast-before-full completion. Full needs only classify, never the fast jobs. V2 requires fast-failed/full-success to preserve visible completed coverage but fail resolution, and full-success-before-fast-failure not to mask the fast failure. No fast-to-full dependency was added. |
| `PA48-PLAN-A-04` — low | §4.2 escapes both literal suffix dots as `\.md` and keeps `re.fullmatch`. Only allowlisted regular `100644 blob` additions/modifications qualify. V2 adds `.tmd`, `-final-closeoutXmd`, malformed-path and mode/type negatives. Flat allowlist and unknown-path-full behavior are unchanged. |

The event table, five-job DAG, classifier/discovery ordering, attestation/resolution contracts, API envelope verification, concurrency policy, both slices, V2/V4, residual owners and reporting instructions now use the same semantics. Numeric artifact/job IDs bind the API envelope; the JSON does not require knowing its own future artifact ID. Reused runs never publish a new full-origin attestation.

## 3. Preserved boundary

- Goal, non-goals and G1–G6 remain unchanged; exactly two behavioral slices remain: independent fast feedback with mandatory full, then narrow verified docs-descendant reuse.
- All six original decoded full-runtime command bodies/fingerprints remain unchanged. One complete full job owns build/JAR/reports/smokes/firewall; no report/JAR handoff or generic cache was introduced.
- Source/config inventories remain 145 classes/1,304 unit methods and 54 classes/826 integration methods, with zero failures/errors/skips required at execution. Source counts are not a new test execution.
- Complete workflow/policy scripts and consumed PA34/PA35 plans/A4 closeout remain runtime-sensitive. Only the existing narrow evidence-document allowlist may be excluded.
- Read-only repository/Actions permissions, unprivileged events, no PAT/write-token, bounded lookup and one small cross-run JSON attestation remain intact.

## 4. Validation performed

- Re-read the amended cumulative plan end-to-end and cross-checked all five accepted closures against both reviews and the Controller's PA48 adjudications. Checked current workflow, POM/test layout, architecture §§14.1/14.2 and first-party PA34/PA35/A4 document consumers.
- Parsed the embedded skeleton with PyYAML `BaseLoader`, preserving `on`; verified the five exact job IDs, acyclic needs, classifier step/output references, permissions, event types, condition contexts and full-job-only PR/ref concurrency. Enumerated 24 cancelled/classifier-result/output combinations; missing/failed classification cannot silently skip full. Checked absence of any fast-before-full completion promise or stale non-cancelling per-SHA policy.
- Recalculated allowlist fixtures against the specified expressions/path restrictions: 5 positives, 21 path negatives and 5 mode/type negatives passed, including `.tmd`, `-final-closeoutXmd`, traversal/nested/control-character/backslash paths and symlink/executable/tree impostors.
- Cross-checked V2's artifact/API/provenance negative checklist: repository/head/base repository, workflow ID/path/blob, event/action, PR, job/run/attempt/artifact identities, head-versus-merge SHA, base/ancestry/digest, incomplete/cancelled origins, reused-origin copies, missing/expired/ambiguous/oversized/traversal artifacts, JSON schema/types, forbidden/rate-limited/truncated/bounded lookup and upload/resolution failures. Positive paths require real current PR fields and reachable origin-head ancestry, never historical synthetic-merge availability. These are specification/structural checks, not execution of a future policy verifier.
- Parsed the complete current workflow and all three embedded Python bodies (3,147/176/449 lines), without executing probes. Recomputed all six decoded-run SHA256 fingerprints successfully. Recounted source inventories as 145/1,304 and 54/826 and checked 54 POM Failsafe includes.
- `git diff --check` and non-private tracked/untracked scope reconciliation pass for exactly the two paths in §1. Read-only Git inspection uses explicit WSL `GIT_DIR`/`GIT_COMMON_DIR` mapping because the worktree pointer contains a Windows path; no pointer/config repair occurred. Other tracked content remains unchanged, including workflow/POM/Control/reviews.

## 5. Limitations, residuals and next gate

| Residual / limitation | Owner and destination |
| --- | --- |
| `actionlint` unavailable; proposed YAML is not an executed workflow | CI implementer / Controller: V1 actionlint on the actual implementation before push, then approved S1/S2 validation. |
| Artifact/REST metadata availability, runner environment and hosted scheduling are not established by local structure checks | CI implementer: V2 mocked verifier cases; Controller: V4 hosted B → A → C, actual timings/conclusions and candidate identity intake. Missing/ambiguous metadata requires full; environment revalidation uses manual full, not a stronger tree-only guarantee. |
| Lookup/retention bounds, docs push before origin finishes, cancellation/late-arrival ordering and shared hosted capacity | CI implementer: bounded full/burst/result tests from S1; Controller: exact final-candidate reconciliation and rerun/dispatch full if needed. Insufficient meaningful fast feedback blocks acceptance for scoped correction/re-review. |
| No branch protection/ruleset; future docs consumers; inherited PA46/47 production limits | Repository owner: separate administration decision; CI/Backend owner: owning consumer change updates classification; existing Backend/Security/Operations owners: original Control destinations. None expands PA48 or waives proof. |

No Maven/npm/runtime suite, actionlint or hosted B → A → C check was run or claimed passed. No live run/artifact query was used to manufacture new evidence. The Windows-pointer limitation is worked around for local read-only scope checks, not silently repaired. No unresolved code-generation decision is delegated: ambiguous proof conservatively requires full, and invalid resolution blocks acceptance pending full recovery.

No other repository file or external state was mutated: no commit, push, branch, PR/issue creation/update, merge, approval, ready action, reviewer request, external comment or hosted check. Stop after this fix artifact. The next gate is fresh independent plan re-review under the Controller, not implementation.
