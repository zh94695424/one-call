# PA44 operations trial-policy read — PR review fix 1

- Task: `pa44-pr-review-fix1-qwen4max-20261129-01` (one-shot PR-review fix author).
- Runtime/provider: Codex runner / Qwen4 Max `qwen4max`. Date: 2026-11-29 (Asia/Shanghai).
- Work unit: `PA44-operations-trial-policy-read-foundation`. Gate: PR review → fix.
- Frozen PR #56: base `e0dd92c268859006dc73ce641185d64c64652036`, review/product head
  `df055c40db5058c06e6529ba006b20bb7f5d46c1`. Worktree HEAD verified equal to the frozen
  head via `GIT_DIR=/mnt/d/codex-call/.git/worktrees/codex-call4` (the worktree `.git`
  file stores a Windows gitdir path; no git metadata file was modified).
- Inputs: the two untracked PR-review artifacts
  `docs/reviews/pr-56-review-a-20261128-232802.md` (A) and
  `docs/reviews/pr-56-review-b-20261128-232803.md` (B), the controller-accepted finding
  list in the dispatch, and the three gateflow documents named below. Both reviews
  found 0 material findings; this fix implements only the controller-accepted
  documentation items.

## 1. Scope and finding dispositions

Exactly two accepted documentation findings were implemented; one review item stays
deferred. No product, test, build, schema, OpenAPI, migration, grant, ACL, README,
Control or PR-review-artifact byte was changed.

1. **A-F01 (Low, evidence bookkeeping) — FIXED.** The S1 implementation evidence
   recorded the three pre-code-fix-1 aggregate digests without an in-place
   supersession note. Appended a 21-line append-only block (note text at
   `docs/gateflow/pa44-operations-trial-policy-read-s1-implementation.md:156`,
   directly under the three aggregate bullets at `:146-154`, same style as the
   existing ERROR-branch supersession precedent). The note preserves the historical
   values verbatim, states that code-fix-1 re-pinned the aggregates after the
   production byte change (private `EMPTY_FILTER_DIGEST` representation in
   `OperationsTrialPolicyReadRequest`), records the three current committed values
   (§2), points to the conversion record
   `docs/gateflow/pa44-operations-trial-policy-read-s1-code-review-fix-1.md:114-119`,
   and clarifies that the historical `:93` reference now points at the
   `assertThat(count).isEqualTo(370)` line while the pin lives at `:95`.
2. **B-F02 (Low, gateflow identifier-collision bookkeeping) — FIXED.** Appended a
   22-line append-only section
   `docs/gateflow/pa44-operations-trial-policy-read-aggregate-fix-1.md:176` (§8)
   declaring the finding namespace: `CODE-B-F2` = the code-review-round `B-F2`
   (cursor/controller duplication and normalized filter-digest family contract,
   still `deferred-with-owner` to boundary normalization); `AGG-B-F02` = the
   aggregate-review-round `B F-02` (unreproducible ERROR-branch subdigest citation,
   FIXED by the earlier supersession note). Future references should use these
   namespaced labels. The original historical wording is preserved verbatim;
   nothing was renamed in place and no prior adjudication changed.
3. **B-F01 (Low, budget-start polish) — DEFERRED, untouched.** The request-budget
   start point after connection acquisition / `context.enter()` is a sibling-family
   convention, not a behavior defect (fail-closed 503 unchanged). Per review B's own
   routing and the controller acceptance, it belongs to the existing
   `deferred-with-owner` boundary-normalization work unit (`CODE-B-F2` destination).
   No production code was touched here.

## 2. Old → current aggregate digest mappings (recorded in the A-F01 note)

| Aggregate | Historical (pre-code-fix-1, preserved) | Current committed (frozen head) | Committed pin |
| --- | --- | --- | --- |
| 370-member (excl. V019/V020) | `db813241d6b6292a1ddd511f9903f92f69489353e36567a5eb2574be928b2164` | `6a1d77089aca4050497c6ed44a6c3a33fa71aa484f3ddfa894d9d9e3bdc86f2d` | `CustomerCatalogOfferReadAclBoundaryTests.java:95` |
| 372-member (all main) | `a9dddbcee97c5808647afaf91ec099c6459f66d91f1e1ad2d00854c0f11272b3` | `664826a15d1939d089944a8db5e07cdacdc9665c87b27780e535df1ce54f4cbd` | `CustomerCatalogOfferReadAclBoundaryTests.java:130` |
| 369-member (excl. V018/V019/V020) | `b09d496301bbdd800c9c5fdf1c7874b9fd8889a5d2590442d9016cfe2b70b510` | `62536cca64a42d3e8e7c1b5160823ea0fd123739eba766da07014fd166209017` | `EvidenceRoleIvrAssociationAclBoundaryTests.java:102` |

Member counts unchanged (370/372/369). Conversion record:
`docs/gateflow/pa44-operations-trial-policy-read-s1-code-review-fix-1.md:114-119`
(all three `old…→current` lines present and untouched).

## 3. Append-only / no-semantic-change statement

Both source documents were changed strictly by insertion; no existing line was
rewritten, reordered or deleted, and no accepted meaning, historical value or prior
adjudication was altered:

- S1 implementation evidence: `git diff --numstat` = **21 added / 0 deleted**
  (543 → 564 lines). The three historical digest bullets (`:147`, `:150`, `:153`)
  remain byte-identical; the note only adds the supersession context.
- Aggregate fix 1: `git diff --numstat` = **22 added / 0 deleted** (174 → 196 lines).
  §1–§7 including the original `B-F2` / `B F-02` wording and dispositions are
  byte-identical; §8 only declares the namespace.

Both files remain LF-only (0 CR bytes) and UTF-8, matching their existing convention.

## 4. Direct validation (executed in this run)

1. `git diff --check` → **clean** (no whitespace/conflict errors; git's
   `core.autocrlf` LF→CRLF advisories are informational only, no bytes affected).
2. Exact path check: `git diff --name-only` (tracked) = exactly
   `docs/gateflow/pa44-operations-trial-policy-read-aggregate-fix-1.md`,
   `docs/gateflow/pa44-operations-trial-policy-read-s1-implementation.md`, and the
   pre-existing uncommitted Controller intake edit
   `docs/gateflow/project-execution-control.md` (+49 lines of PR-review freeze/intake
   bookkeeping that predates this task and was not touched by this fix). Untracked =
   exactly the pre-existing `.codex` marker, the two PR-review artifacts, plus this
   one new fix artifact. No other path created or modified.
3. Forbidden-scope diff: `git diff --name-only -- backend/src backend/pom.xml .github
   api README.md security deployment shared protocol` → **empty** (product, test,
   build/POM, CI, schema/migrations — migrations live under
   `backend/src/main/resources/db/migration` — OpenAPI, grants and ACL-related paths
   all byte-unchanged).
4. Hash scans: each of the three current aggregate values appears verbatim in the
   updated S1 note (`:163`, `:165`, `:167`) and in the committed guard sources at the
   frozen head (`git grep` at HEAD → `CustomerCatalogOfferReadAclBoundaryTests:95`,
   `:130`; `EvidenceRoleIvrAssociationAclBoundaryTests:102`); each historical value
   still appears exactly once in the S1 bullets; the code-fix-1 conversion record
   `:114-119` contains all three `→` mappings unchanged.
5. Pre-fix blob identity: `git show HEAD:…s1-implementation.md | sha256sum` =
   `228cd4b67676ac646e669a64c5b57619cae23504086718f00d57d07ab94f2d6e` — equals the
   post-aggregate-fix-1 value recorded in that artifact's §4, proving the fix started
   from the exact reviewed bytes.
6. No test/build run was required or performed: zero product/test/build bytes changed;
   all prior full-suite, JAR and CI evidence (code-fix-1, aggregate-fix-1, PR reviews
   A/B) remains byte-applicable.

## 5. Current SHA256 values (raw = LF; worktree after this fix)

| Path | Pre-fix (HEAD blob) SHA256 | Current SHA256 |
| --- | --- | --- |
| `docs/gateflow/pa44-operations-trial-policy-read-s1-implementation.md` | `228cd4b67676ac646e669a64c5b57619cae23504086718f00d57d07ab94f2d6e` | `d47420679aa6101c76692fa6d063d2f94dc8211910cd11185a19812bcec9dc57` |
| `docs/gateflow/pa44-operations-trial-policy-read-aggregate-fix-1.md` | `0e6b4041fb3188329f4a6fbfe3fb6bb0c31f5d3d5dc0405a92f513b51d37427a` | `98257afe2401a8a1e541da9f287abc38a184b63d241c52d0de1cc7d64e76ea45` |

This new artifact's own SHA256 cannot be embedded in itself; it is computed after
finalization and recorded verbatim in the task completion report (and is available
via `sha256sum docs/gateflow/pa44-operations-trial-policy-read-pr-review-fix-1.md`).

## 6. Docs decision, residual risks, finding final status

- **Docs decision**: the S1 evidence is now independently replayable — a reader
  reconciles the three historical aggregates against the frozen head without
  cross-reading, via the in-place supersession note; the aggregate-fix ledger carries
  an explicit `CODE-B-F2` / `AGG-B-F02` namespace so the deferred code-review item and
  the fixed aggregate-review item can no longer be conflated. All historical values
  and adjudications are preserved append-only.
- **Residual risks**: no new risk introduced (documentation-only, zero runtime
  consequence). Inherited classified residuals unchanged: B-F01 budget-start polish
  and `CODE-B-F2` cursor/controller duplication + filter-digest family contract
  (`deferred-with-owner`, boundary-normalization unit); A2-F01 budget-clock ordinal
  guard (`deferred-with-owner`, test maintenance); R1 rejected-alias ERROR-dispatch
  parity, R2 `version_no` capacity-or-index closure, R4 live same-versionNo UUID tie,
  R5 sibling-local timestamp truth. Hosted CI on the frozen head remains unobserved
  by the reviewers (Controller PR-gate obligation); key custody/rotation, TLS and
  live/production verification remain NOT EXECUTED. This artifact is not a
  production-readiness, merge/PR or approve conclusion.
- **Finding final status**: A-F01 → FIXED (this fix); B-F02 → FIXED (this fix);
  B-F01 → DEFERRED (`deferred-with-owner`, unchanged classification).
- **Completion status**: COMPLETE — both accepted findings implemented, validation
  green, no blocker.

## 7. Boundary confirmation

- Modified exactly the two allowed existing docs and created exactly this one new
  artifact; no other path written. Control, `.codex`, the two PR-review artifacts and
  all product/test/build/schema/OpenAPI/migration/grant/ACL/README bytes untouched.
- No stage, commit, push, PR creation/edit, merge, approve, ready action, reviewer
  request, comment or gate transition performed; stopped after author validation.
