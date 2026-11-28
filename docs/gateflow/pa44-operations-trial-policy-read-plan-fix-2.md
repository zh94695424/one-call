# PA44 operations trial-policy read foundation — plan fix 2 disposition record

- Task label: `pa44-plan-fix2-qwen4max-20261128-01`
- Work unit: `PA44-operations-trial-policy-read-foundation`
- Gate: `fix` (one-shot bounded plan fix after dual independent re-review
  pass-with-risks; no implementation/review/PR action)
- Date: 2026-11-28 (Asia/Shanghai)
- Branch: `codex/pa44-sharing-persistence-foundation`

## 1. Frozen inputs verified at fix-2 time

| Input | Verified value |
| --- | --- |
| Baseline HEAD | `37c7e2b0384acfd4eed1306146a864015fd5bf28` (via the plan §12 derived-gitdir preflight: `.git` pointer `D:/codex-call/.git/worktrees/codex-call4` → `/mnt/d/codex-call/.git/worktrees/codex-call4`, back-pointer verified against this worktree) |
| Control | `docs/gateflow/project-execution-control.md` SHA256 `0e861a9d9ee4657793531e64bdb877154de44754577bd7c052279f5a5da2320c` — equals dispatch value; active PA44 checkpoint and re-review adjudication read in full |
| Plan before fix 2 | `docs/gateflow/pa44-operations-trial-policy-read-plan.md` 753 lines / 56,128 bytes, SHA256 `bc910b6690bff51d22f24929f11d7a937b06b17c4eb273a0bc3030e9130e31ee` — equals frozen re-review input |
| Fix 1 record | `docs/gateflow/pa44-operations-trial-policy-read-plan-fix-1.md` SHA256 `e41dfa39ed1b9a0230482432c727670dff5ef39bf0944b33fc2cb4d8e5033e69` — read in full; preserved untouched |
| Re-review A | `docs/reviews/plan-review-20261128-150002.md` SHA256 `0e55573e5e8841abbace387ed0e3df8526b0cb58259a543e836eee8237ff25ac` — read in full |
| Re-review B | `docs/reviews/plan-review-20261128-150932.md` SHA256 `c28a1a812100fc934a1b8049315b443bcede70f74e1814c6e548a14701589ee0` — read in full |

## 2. Result

- Revised plan: `docs/gateflow/pa44-operations-trial-policy-read-plan.md`,
  **789 lines / 58,845 bytes**, SHA256
  **`69f1c7947808f714803ca5522da27a0ce4010493e3a4109279bac8d0254b3c64`**
  (measured after the last plan edit and before this artifact was written; this
  artifact's `apply_patch` is the final write of this task).
- All seven Controller-accepted fix-2 items are resolved below. The confirmed
  goal, non-goals, one end-to-end slice, no-migration/grant/role/pool/index
  boundary, frozen OpenAPI/V001–V020/docs12/14/15/17/PA25, exact projection,
  current ADMIN/OPS authority, existing read-only resources and every
  already-resolved finding (A-F1–A-F5, B1–B4 and all accepted clarifications)
  are unchanged.
- **33-path boundary re-evaluated and unchanged** (§5 below). No scope blocker.

## 3. Accepted fix-2 items — dispositions

### Item 1 — B-N1: R1 owner naming — RESOLVED
- Plan §13 R1 now records `Owner: Backend/API boundary maintenance` and
  `Destination: a separate boundary-normalization work unit which, if opened,
  must cover both the §10 method/alias probes and the CI TRACE assertion
  together`; the Controller adjudicates and routes the residual but is not its
  owner. This matches the named-team owner convention already used by R2–R5 and
  the PA40B carve-out precedent cited by re-review B
  (`project-execution-control.md:476`,`:505`). No implementation content, path
  or acceptance assertion changed; §5 D2 and §10 keep the byte-frozen ERROR
  branch and the TRACE/ERROR probe exclusion exactly as resolved in fix 1.

### Item 2 — EXPLAIN transaction wording — RESOLVED
- Plan §10 EXPLAIN bullet replaces the ambiguous "inside the same TRIAL-scoped
  read-only transaction" with "inside a fixture-owned TRIAL-scoped read-only
  transaction opened for the captured query, reproducing the captured prepared
  query — not the already-completed request transaction". This matches the
  cited PA43 precedent (`OperationsOrdersReadIT.java:244`–`:256`), which opens a
  fixture-owned transaction per captured query. Evidence-capture semantics
  (execute-listener SQL/binds, single row, printed plan, inventory equality, no
  plan-node/index assertion) are unchanged.

### Item 3 — R2 pre-enablement gate — RESOLVED
- Plan §13 R2 adds: "Gate: if no measured capacity evidence supports this
  endpoint, the scan/sort capacity-or-index closure must occur before
  production enablement; this plan claims no production readiness." Owner
  (entitlement-metering), measured-need destination, no-index-here rule and the
  captured-plan evidence wording are retained. This reconciles R2 with PA43's
  pre-enablement gate convention without adding an index, acceptance criterion
  or production-readiness claim to this slice.

### Item 4 — completion mapping of the filter-binding success signal — RESOLVED
- Plan §14 now requires the completion report to explicitly map the
  success-signal cursor filter-binding element: for this filterless endpoint the
  filter dimension is codec-only (`OperationsTrialPolicyCursorCodecTests`
  digest-mismatch seam, §6 D4/§10); real HTTP retains tamper/cross-endpoint/
  wrong-key `CURSOR_INVALID` and never claims a reachable HTTP
  `CURSOR_FILTER_MISMATCH`. §5 steps 5/7, §6 D4 and §10 already carry the
  matching classification unchanged; no filter, contract field or real-HTTP
  filter-mismatch assertion is added.

### Item 5 — codec seam digest length contract — RESOLVED
- Plan §6 D4 now requires both the `encode` digest argument and the `decode`
  expected digest to be nonnull and exactly 32 bytes, mirroring the sibling's
  existing structural argument guard (re-verified:
  `OperationsSubjectCursorCodec.java:35`–`:36`, `digest == null ||
  digest.length != 32`); `OperationsTrialPolicyCursorCodecTests` proves null and
  wrong-length rejection structurally at the seam, adding no production
  behavior. The §9 codec-test row adds the structural nonnull/exactly-32-byte
  checks inside the already-listed test path. No new HTTP branch, error code,
  filter, contract field or production path; the production caller still always
  passes the fixed 32-byte `EMPTY_FILTER_DIGEST`.

### Item 6 — README/IVR pin clarification — RESOLVED
- Plan §9 modified-test #9 and §12 documentation decision now state that only
  the current `OperationsIvrSessionReadsIT:251` (README LF pin `c107d05d…`) and
  `:275` (current 28-pin aggregate `d7ecca7f…`) are re-pinned; the historical
  README pin at `:243` (`95e6e5e0…`, an ingredient of the historical 27-pin
  aggregate `738652e4…`) stays byte-identical so the historical aggregate
  remains valid. Re-verified in source: `OperationsIvrSessionReadsIT.java:243`
  carries `95e6e5e0…` inside the 27-pin block whose aggregate assertion is
  `738652e4…`; `:251` carries `c107d05d…` and `:275` asserts `d7ecca7f…`. The
  `OperationsIvrSessionReadBoundaryTests` `:271`/`:296` current-only rule and
  the FROZEN-table immutability are unchanged.

### Item 7 — Controller rejection of A's no-action observation — RECORDED (rejected-with-reason)
- Plan §13 adjudicated non-findings now records: Reviewer A's re-review
  no-action observation (a new bean/controller could interact with an unlisted
  focused config/web test, re-review A OQ-C) is rejected-with-reason because the
  broad §12 regression command and the unlisted-exact-guard stop rule already
  cover it; no new test path is added. The §12 command list and §13 stop rules
  are byte-unchanged.

## 4. Already-resolved findings and adjudications preserved

- A-F1/B-probe tie-break relocation (fake-facts proof, distinct `version_no`
  seeding, §13 R4), A-F2 filterless codec-only seam with real-HTTP
  tamper/wrong-key/cross-endpoint `CURSOR_INVALID`, A-F3 README exactly-four
  path-token rule (`consumers == 4` untouched), A-F4/B2 POM-include 48→50
  reconciliation, A-F5/B1 tail `nextCursor`/`hasMore` matrix, B3 EXPLAIN
  evidence capture, B4 canonical draft `false`/null with storage-legal
  `true`/null projected as stored: all retained verbatim except the bounded
  wording changes above.
- Accepted clarifications (duplicate/unknown keys → 422, integer seek cast,
  ISO-8601 `Z` `publishedAt`, TRACE/ERROR probe exclusion, derived-gitdir
  preflight) unchanged; the preflight was re-executed read-only at fix-2 time
  and verified HEAD equals baseline.
- Adjudicated non-findings preserved: exact `CustomerBoundaryFilter` GET
  equality as necessary admission; shared Operations read flag/pool as
  deliberate family convention; timestamp single-truth deferral (§13 R5).

## 5. 33-path boundary re-evaluation

Every fix-2 edit is plan text inside already-listed paths or residual/
bookkeeping wording: the R1 owner/destination and R2 gate are §13 residual
classification text; the EXPLAIN and pin clarifications tighten instructions
for already-listed files (`OperationsTrialPoliciesReadIT`,
`OperationsIvrSessionReadsIT`, `OperationsIvrSessionReadBoundaryTests`,
`backend/README.md`); the digest-length contract is the API shape of the
already-listed new codec and its already-listed unit test; the §14 mapping is
completion-report wording; the rejected observation adds no test path.
**Total remains 33** = 8 new production + 2 modified production + 11 new
tests/helpers + 9 modified guards + POM + CI + README (plan §9). No new
implementation, test, path, acceptance criterion or future work was added; no
schema/ACL/role/pool/index change; frozen inputs untouched.

## 6. Residual risks (final classification)

- **R1** — rejected-alias native TRACE/ERROR-dispatch parity
  (deferred-with-owner: **Backend/API boundary maintenance**; separate
  boundary-normalization work unit covering the §10 method/alias probes and the
  CI TRACE assertion; Controller adjudicates only).
- **R2** — version-list bounded Seq Scan + top-N Sort performance; EXPLAIN is
  captured evidence, never an index assertion (owner: entitlement-metering;
  measured-need performance work; capacity/index closure required before
  production enablement absent measured supporting evidence; no
  production-readiness claim).
- **R3** — final method/annotation/aggregate/README/filter-hash values are
  post-implementation measurements (owner: Implementation/Testing completion
  evidence, within the 33-path scope). Unchanged.
- **R4** — live same-versionNo UUID tie unreachable under
  `uq_trial_policy_campaign_version`; proof in service/codec fake-facts fixtures
  (owner: Test Maintenance/Controller; no schema change authorized). Unchanged.
- **R5** — cross-feature timestamp single-truth deferred to a later Operations
  contract-hardening unit (owner: operations_iam contract owner). Unchanged.
- Inherited/unreachable contract codes: RATE_LIMITED (no limiter) and
  CURSOR_FILTER_MISMATCH at HTTP (codec-only branch proof) remain declared in
  the frozen contract; no filter or contract field added. Unchanged.

## 7. Blockers

**None.** Every accepted item fit inside the existing plan text and the 33-path
boundary; no frozen field/domain, grant, SET edge, guard or path conflict was
found.

## 8. Write-boundary attestation

- Modified exactly one repository file:
  `docs/gateflow/pa44-operations-trial-policy-read-plan.md`
  (final SHA256 `69f1c7947808f714803ca5522da27a0ce4010493e3a4109279bac8d0254b3c64`,
  measured before this artifact write).
- Created exactly one repository file: this record,
  `docs/gateflow/pa44-operations-trial-policy-read-plan-fix-2.md`; its
  `apply_patch` is the last tool call of this task. Its content was staged
  byte-identically under `/tmp` (outside the repository) so its SHA256 could be
  measured before the final write.
- No source, test, migration, OpenAPI, CI, POM, README, Control, review or
  other path was modified. Control, fix-1 record and both re-review artifacts
  were re-measured byte-identical to their dispatch SHA256 values after all
  plan edits. No `.codex`/`.pa44-*` repository file was created or touched; the
  pre-existing empty `.codex` marker and uncommitted Control bookkeeping
  predate this task.
- No commit, push, PR, merge, approval, ready action, reviewer request,
  external comment or issue mutation was performed. No implementation was
  performed; all commands in the plan remain implementation-acceptance
  instructions for a later authorized slice.
