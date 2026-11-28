# PA44 operations trial-policy read foundation — plan fix 1 disposition record

- Task label: `pa44-plan-fix1-qwen4max-20261128-01`
- Work unit: `PA44-operations-trial-policy-read-foundation`
- Gate: `fix` (one-shot bounded plan fix after dual independent plan review
  approval-with-findings; no implementation/review/PR action)
- Date: 2026-11-28 (Asia/Shanghai)
- Branch: `codex/pa44-sharing-persistence-foundation`

## 1. Frozen inputs verified at fix time

| Input | Verified value |
| --- | --- |
| Baseline HEAD | `37c7e2b0384acfd4eed1306146a864015fd5bf28` (via derived git dir `/mnt/d/codex-call/.git/worktrees/codex-call4`, whose `gitdir` back-pointer resolves to this worktree) |
| Control | `docs/gateflow/project-execution-control.md` SHA256 `830003c4b7c66f35831c9341c87c818346bf593a45c7ca613b28029c627fb181` — equals dispatch value; active PA44 checkpoint and adjudication read in full |
| Plan before fix | `docs/gateflow/pa44-operations-trial-policy-read-plan.md` 585 lines, SHA256 `eb82b4cbe734ac0b3bba51c6d0eb79837e58656f2e06024188f41e49eaf066cb` — equals frozen review input |
| Review A | `docs/reviews/plan-review-20261128-143815.md` SHA256 `9298fbcee9afb872ffc87cfcde498a6a5327e25e22408a63208f1c3f7b9c8af0` — read in full |
| Review B | `docs/reviews/plan-review-20261128-144158.md` SHA256 `8cd8f8701cc26118ddd3920e2d85cf83ec8fd0ec9643bfde40e7a1ea602f2103` — read in full |

## 2. Result

- Revised plan: `docs/gateflow/pa44-operations-trial-policy-read-plan.md`,
  **753 lines / 56,128 bytes**, SHA256
  **`bc910b6690bff51d22f24929f11d7a937b06b17c4eb273a0bc3030e9130e31ee`**
  (measured after the last plan edit and before this artifact was written; this
  artifact's `apply_patch` is the final write of this task).
- Every Controller-accepted finding and clarification is resolved below. The
  confirmed goal, non-goals, one end-to-end slice, no-migration/grant/role/pool/
  index boundary, frozen OpenAPI/V001–V020/docs12/14/15/17/PA25, exact projection,
  current ADMIN/OPS authority and existing read-only resources are unchanged.
- **33-path boundary re-evaluated and unchanged** (§5 below). No scope blocker.

## 3. Accepted findings — dispositions

### A-F1 (Medium) — same-versionNo UUID tie-break unreachable in real PostgreSQL — RESOLVED
- Direct evidence re-verified: `V006__trial_entitlement_issuance_reservation_usage.sql:27`
  (`uq_trial_policy_campaign_version UNIQUE (campaign_key, version_no)`) and `:28`–`:29`
  (`ck_trial_policy_campaign CHECK (campaign_key = 'FIRST-TRIAL')`).
- Plan edits: §7 D6 keeps the `(versionNo, unsigned policyVersionId)` comparator and
  codec anchor but states the live tie is unrepresentable; §9
  `OperationsTrialPolicyReadServiceTests` now requires same-`versionNo` tie-break and
  strict-order rejection with fake facts, and `OperationsTrialPolicyCursorCodecTests`
  requires UUID sign-boundary anchor round-trips; §10 seeding mandates distinct
  `version_no` values (never seed a same-version pair, never disable constraints) and
  the paging bullet asserts unique-version ordering, tail/limit+1 and no
  duplicate/skipped rows only; new §13 R4 records the unreachable live tie as
  test-scope residual (owner: Test Maintenance/Controller).

### A-F2 (Medium) — filterless CURSOR_FILTER_MISMATCH real-HTTP assertion unreachable — RESOLVED
- Plan edits: §5 steps 5/7 classify CURSOR_FILTER_MISMATCH as contract-declared but
  inherited/unreachable at real HTTP (like RATE_LIMITED); §6 D4 defines one explicit
  codec-only test seam: codec API `encode(Anchor, byte[] normalizedFilterDigest)` /
  `decode(String, byte[] expectedFilterDigest)`, production caller (service only)
  always passes the fixed `OperationsTrialPolicyReadRequest.EMPTY_FILTER_DIGEST`;
  the codec unit test encodes with a different 32-byte digest and decodes against the
  constant to prove the branch — no reflection, no duplicated crypto, no new filter,
  contract field, production path or HTTP behavior. §10 removes the real-HTTP
  digest-mismatch assertion and retains real-HTTP tamper/wrong-key/cross-endpoint
  `CURSOR_INVALID`; §9 codec test row updated accordingly.
- Seam feasibility verified against the PA43 precedent
  (`OperationsOrderCursorCodec.encode/decode` consume `request.digest()`); the digest
  parameter makes the same branch constructible without the PA43 filter machinery.

### A-F3 (Medium) — README exactly-four backend Java path tokens — RESOLVED
- Direct evidence re-verified: `backend/README.md:41`–`:44` carries exactly four
  backticked `backend/src/main/java/...java` tokens;
  `EvidenceRoleIvrAssociationAclBoundaryTests.java:131` counts them and asserts
  `consumers == 4` (loop region `:127`–`:131`).
- Plan edits: §12 documentation decision now explicitly forbids a fifth backticked
  backend Java path token in the PA44 addendum (prose/bare class names only) and
  states the `consumers == 4` assertion is not weakened, widened or recomputed;
  §9 modified-test #5 restricts `EvidenceRoleIvrAssociationAclBoundaryTests` changes
  to the aggregate (`:102`) and CI literals (`:146`) with every other assertion
  byte-identical. No measured-guard widening is claimed or authorized.

### A-F4 (Low) / B2 (Medium) — CustomerOrderCreationBoundaryTests:108 POM-include count — RESOLVED
- Direct evidence re-verified: `CustomerOrderCreationBoundaryTests.java:100`
  (341/228 counts) and `:108` (`<include>**/...IT.java</include>` regex count
  `isEqualTo(48)`).
- Plan edits: §9 modified-test #3 now lists `:100` **and** `:108` (48→50); §11 adds a
  POM-include reconciliation enumerating every holder: the direct POM count at
  `CustomerOrderCreationBoundaryTests.java:108`; CI assertions
  `len(container_expected) == 48` / `len(includes) == 48` at
  `.github/workflows/ci.yml:3000`,`:3004`; CI string-literal mirrors at
  `CustomerOrderReadBoundaryTests.java:73`–`:77` and
  `EvidenceRoleIvrAssociationAclBoundaryTests.java:146`;
  `CustomerCatalogOfferReadAclBoundaryTests.java:144` carries current totals only
  (no include-count literal). A repository-wide grep confirmed no other current
  guard asserts the POM include count. All holders sit inside the already-allowed
  9 modified tests + CI; all are recomputed to the measured 50 together.

### A-F5 (Medium) / B1 (Medium) — tail-page nextCursor semantics — RESOLVED
- Direct evidence re-verified: `DefaultOperationsOrderReadService.java:70`–`:83`
  (`more = roots.size() > limit`; `next = null` unless `more`); sibling services
  agree per Review B §5 B1.
- Plan edits: §7 D6 pins `hasMore = roots.size() > limit`; `nextCursor` is null
  unless `hasMore == true`; exact matrix pinned: empty → `(0, null, false)`;
  `total < limit` → `(total, null, false)`; `total == limit` → `(limit, null, false)`;
  `total == limit+1` → page 1 `(limit, non-null, true)`, page 2 `(1, null, false)`.
  §10 asserts the matrix value-by-value (IT and service tests), page-union equality
  and `nextCursor` never non-null when `hasMore=false`; the ambiguous
  "empty continuation" wording is removed (empty-table rule retained); §9
  service-test row pins the same matrix. Semantics now match PA43/sibling reads.

### B3 (Low) — EXPLAIN acceptance contradicts no-index decision — RESOLVED
- Direct evidence re-verified: `OperationsOrdersReadIT.java:244`–`:256` captures
  `EXPLAIN (ANALYZE, BUFFERS, FORMAT JSON)`, asserts a single row, prints the plan
  and proves zero side effects by inventory equality; it never asserts plan shape.
- Plan edits: §10 EXPLAIN bullet rewritten as evidence capture — actual prepared
  SQL and bind values via the execute listener, EXPLAIN with those binds inside the
  same TRIAL-scoped read-only transaction, single-row assertion, printed plan,
  before/after security-inventory equality; explicitly no index-usage or
  plan-node-name assertion; expected bounded Seq Scan + top-N Sort recorded as
  §13 R2 evidence (no `campaign_key` predicate; `(version_no, id)` seek absent from
  every existing index). §13 R2 and §14 completion format updated to require the
  captured SQL/binds and printed plan. No-index residual and performance owner
  (entitlement-metering) retained.

### B4 (Low) — draft shape misnamed — RESOLVED
- Direct evidence re-verified: `docs/15-production-openapi-surface-spec.md:125`
  (createDraft `enabled` always boolean `false`, `publishedAt` always null);
  `V006:20` (`enabled boolean NOT NULL DEFAULT true`);
  `OperationsSubjectReadFixture.java:182` seeds drafts with `enabled=false`.
- Plan edits: §8 D7 now states the canonical draft is `enabled=false,
  publishedAt=null`; the column default makes `enabled=true/null` storage-legal and
  such rows are projected exactly as stored — not named the draft default; no
  invented `enabled ⇒ publishedAt` invariant, no filtering. §10 seeding pins three
  fixture classes — draft (`false`/null), published (`true`/non-null), disabled
  (`false`/non-null) — plus one storage-legal `true`/null row projected as stored;
  the projection bullet and §9 service-test row match.

## 4. Accepted bounded clarifications — dispositions

1. **Duplicate/unknown query keys → existing 422 convention (item 8) — RESOLVED.**
   §5 step 3 now states unknown keys and duplicate keys (e.g. `limit=5&limit=6`)
   are rejected by the existing `shape()` cardinality convention
   (`OperationsOrderReadRequest.java:55`–`:61`, `invalid()` = VALIDATION_FAILED at
   `:101`) → 422, exactly as PA43; §9 request/web test rows and §10 assert it.
2. **`CAST(? AS integer)` seek scalar (item 9) — RESOLVED.** §7 D5 SQL is now
   `(version_no, id) < (CAST(? AS integer), CAST(? AS uuid))` (plan line 266),
   mirroring PA43's two-column cast pattern (`JooqOperationsOrderReader.java:52`);
   declared up front so a parameter-type inference failure is pre-empted by design,
   not a stop condition.
3. **`publishedAt` ISO-8601 UTC `Z` + JSON string type (item 10) — RESOLVED.**
   §8 D7 pins the controller mapper exactly like PA43
   (`JsonMapper.builder().disable(DateTimeFeature.WRITE_DATES_AS_TIMESTAMPS).build()`,
   `OperationsOrderReadController.java:29`); non-null `publishedAt` must be a JSON
   string in ISO-8601 UTC with `Z` (microsecond precision), null when absent;
   web/IT tests assert the JSON string type and `Z` form (§9 web row, §10
   projection bullet). No reliance on default mapper behavior.
4. **TRACE/native ERROR excluded from REQUEST-gate 404 probes (item 11) —
   RESOLVED.** §10 method-probe bullet limits the probed method set to methods that
   reach the REQUEST dispatch (e.g. POST/PUT/PATCH/DELETE); native TRACE and
   container-generated ERROR dispatches (malformed 400/405) are excluded and remain
   classified residual R1 (PA43 precedent `OperationsOrdersReadIT.java:75`–`:84`);
   §13 R1 cross-references the exclusion so no acceptance assertion depends on it.
5. **Git directory preflight (item 12) — RESOLVED.** §12 replaces the hard-coded
   `GIT_DIR`/`GIT_WORK_TREE` exports with a derive-and-verify preflight: read this
   worktree's `.git` pointer, translate a Windows drive path to `/mnt/<drive>/...`,
   verify the git dir's `gitdir` back-pointer resolves to this worktree, verify
   HEAD equals baseline `37c7e2b0…`, then export the derived pair; stop on any
   mismatch without repairing repository state. The snippet was syntax-checked
   (`bash -n`) and executed successfully in this worktree at fix time (including
   `git diff --check`); the observed values
   (`D:/codex-call/.git/worktrees/codex-call4` →
   `/mnt/d/codex-call/.git/worktrees/codex-call4`) are recorded as evidence only,
   not as instructions.

## 5. Adjudicated non-findings / deferrals preserved

- **CustomerBoundaryFilter pass-through**: kept as the single exact GET equality
  with the unchanged URI-equality guard (§5 D3, §9 modified production #2, §11
  exact delta proof); §13 records the Controller adjudication that it is necessary
  admission, not new scope. No other customer behavior change.
- **Timestamp single-truth**: no shared helper created; §7 D6 keeps the
  sibling-local validation convention and new §13 R5 records cross-feature
  single-truth as deferred-with-owner (operations_iam contract owner) to a later
  Operations contract-hardening unit.
- **Shared Operations read flag/pool**: unchanged
  (`onecall.operations-subject-read.enabled`, `operationsSubjectReadDataSource`);
  §13 records it as deliberate family convention.
- **R1/R2/R3 retained** with corrected wording (R1 TRACE/ERROR exclusion
  cross-reference; R2 captured-plan evidence; R3 unchanged measurement rule).

## 6. 33-path boundary re-evaluation (direct evidence)

Every fix edit is plan text or a test-spec clarification inside already-listed
paths: the codec digest seam is the API shape of new production file
`operations_iam/internal/trialpolicyread/OperationsTrialPolicyCursorCodec.java`;
`EMPTY_FILTER_DIGEST` lives in new
`operations_iam/internal/trialpolicyread/OperationsTrialPolicyReadRequest.java`;
the tie-break/tail/projection fixtures live in the already-listed new unit/web/IT
files; the POM-include holders are all inside modified tests #2/#3/#5 plus CI
(§3 A-F4/B2); the README rule forbids a token rather than adding a path; the git
preflight is command text only. **Total remains 33** = 8 new production + 2
modified production + 11 new tests/helpers + 9 modified guards + POM + CI + README
(plan §9). No genuinely new required path was discovered; no scope blocker.

## 7. Residual risks (final classification)

- **R1** — rejected-alias native TRACE/ERROR-dispatch parity for the new route
  (deferred-with-owner: Controller; future bounded operations-boundary unit).
- **R2** — version-list bounded Seq Scan + top-N Sort performance; EXPLAIN is
  captured evidence, never an index assertion (owner: entitlement-metering;
  future performance work only on measured need).
- **R3** — final method/annotation/aggregate/README/filter-hash values are
  post-implementation measurements (owner: Implementation/Testing completion
  evidence, within the 33-path scope).
- **R4** — live same-versionNo UUID tie unreachable under
  `uq_trial_policy_campaign_version`; proof in service/codec fake-facts fixtures
  (owner: Test Maintenance/Controller; no schema change authorized).
- **R5** — cross-feature timestamp single-truth deferred to a later Operations
  contract-hardening unit (owner: operations_iam contract owner).
- Inherited/unreachable contract codes: RATE_LIMITED (no limiter) and
  CURSOR_FILTER_MISMATCH at HTTP (codec-only branch proof) remain declared in the
  frozen contract; no filter or contract field added.

## 8. Blockers

**None.** No frozen field/domain, grant, SET edge, guard or path conflict was
found; all accepted items were resolvable inside the confirmed boundary.

## 9. Write-boundary attestation

- Modified exactly one repository file:
  `docs/gateflow/pa44-operations-trial-policy-read-plan.md`
  (final SHA256 `bc910b6690bff51d22f24929f11d7a937b06b17c4eb273a0bc3030e9130e31ee`,
  measured before this artifact write).
- Created exactly one repository file: this record,
  `docs/gateflow/pa44-operations-trial-policy-read-plan-fix-1.md`; its
  `apply_patch` is the last tool call of this task.
- No source, test, migration, OpenAPI, CI, POM, README, Control, review or other
  path was modified. Control and both review artifacts re-measured byte-identical
  to their dispatch SHA256 values after all plan edits. The working tree's
  pre-existing uncommitted Control bookkeeping and runner-created empty `.codex`
  marker predate this task and were not touched; this task created no `.codex` or
  `.pa44-*` repository file. A scratch preflight script was written only under
  `/tmp` (outside the repository).
- No commit, push, PR, merge, approval, ready action, reviewer request, external
  comment or issue mutation was performed. No implementation was performed; all
  commands in the plan remain implementation-acceptance instructions for a later
  authorized slice.
