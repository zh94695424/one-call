# PA47 PR #60 — Review evidence correction 1

## 1. Authority and scope

- Task: `pa47-pr-review-fix1-gpt-20261202-01`.
- Date: December 2, 2026 (Asia/Shanghai).
- Authority: Controller-accepted F-1 from
  `docs/reviews/pr-60-review-a-20261202-104300.md`, read together with
  `docs/reviews/pr-60-review-b-20261202-104301.md`, the active PA47 checkpoint
  in `docs/gateflow/project-execution-control.md`, and the frozen PR diff.
- Sole repository write: `docs/gateflow/pa47-pr60-review-fix-1.md`.
  This is a documentation-only evidence-input correction, not implementation,
  PR acceptance, or entry into re-review. Original reviews and Control remain
  unchanged as historical evidence.

## 2. F-1 disposition and corrected frozen basis

**F-1: corrected in this artifact; independent re-review remains required.**
The error was Controller metadata/evidence input supplied for PR review,
not a code/PR defect. The 11-path aggregate checkpoint's insertion count was
carried forward into the later 13-path PR-review dispatch without updating it.

The corrected metadata describes only this immutable range:

- Base: `aa293d68d84cc45a78fb8fd4abe7db7e31a89c49`.
- Head: `2f575ab99da6a0c7092a93e2007a9987bf1ef050`.
- Exactly **13 paths; 1,200 insertions / 4 deletions**.
- Normal binary diff SHA256:
  `f0917646d7e56d81ad26a773334f172dc1935f0a395e92b25d4a6c6e28aa0da3`.

The per-path numstat is:

| Path | Insertions | Deletions |
| --- | ---: | ---: |
| `.github/workflows/ci.yml` | 3 | 3 |
| `docs/gateflow/pa47-jar-smoke-contract-alignment-implementation.md` | 135 | 0 |
| `docs/gateflow/pa47-jar-smoke-contract-alignment-plan-fix-1.md` | 46 | 0 |
| `docs/gateflow/pa47-jar-smoke-contract-alignment-plan.md` | 224 | 0 |
| `docs/gateflow/project-execution-control.md` | 226 | 1 |
| `docs/reviews/code-review-20261202-101300.md` | 101 | 0 |
| `docs/reviews/code-review-20261202-101301.md` | 45 | 0 |
| `docs/reviews/code-review-20261202-103100.md` | 116 | 0 |
| `docs/reviews/code-review-20261202-103101.md` | 28 | 0 |
| `docs/reviews/plan-review-20261202-092100.md` | 77 | 0 |
| `docs/reviews/plan-review-20261202-092101.md` | 41 | 0 |
| `docs/reviews/plan-review-20261202-094100.md` | 69 | 0 |
| `docs/reviews/plan-review-20261202-094101.md` | 89 | 0 |
| **Total: 13 paths** | **1,200** | **4** |

The earlier base-to-aggregate-head range ended at
`8b40783cedb49a4cb0adc789151fca4082e7384d`: **11 paths; 1,014 insertions /
4 deletions**. The PR-review range adds the two aggregate review artifacts
(116 + 28 insertions) and 42 further Control insertions (184 to 226).
Thus **1,014 + 116 + 28 + 42 = 1,200**, with four deletions unchanged.
The 1,014/4 figure is valid historical aggregate evidence, but stale for the
13-path PR-review dispatch.

The normal binary diff hash supplied to both reviewers was already correct;
its bytes have not been corrected or replaced. Reviewer A's
`pass-with-risks` and Reviewer B's `PASS` remain their original candidate
conclusions based on that correct diff identity. Correcting the count neither
invalidates the reviewed candidate bytes nor upgrades those conclusions into
Controller acceptance of the PR gate. This artifact does not rewrite either
review or purport to perform a new independent review.

## 3. Product and evidence boundaries

**No product/CI source byte changes occur in this fix.** The frozen PR's only
CI delta remains the three canonical audit GET credential-rejection tuples
changed from `401 / UNAUTHENTICATED / Authentication required` to
`503 / SERVICE_UNAVAILABLE / Service unavailable`. The opaque-bearer 503,
six wrong-method 404 probes, eight alias 404 probes, and shared assertions
are unchanged. This correction changes no source, CI, tests, contracts,
Control, or existing review artifact.

The 13-path count and hash above identify the historical frozen range, not
a future range that includes this correction or the submitted PR reviews.
Any later review basis must be frozen separately by the Controller.

## 4. Residual classifications and owners

| Item | Classification and disposition | Owner / destination |
| --- | --- | --- |
| F-1 stale dispatch stat | Metadata/evidence-input error corrected here; fresh A/B verification still required. No code/PR defect. | Controller; separate PR re-review dispatch. |
| F-2 hosted-run bookkeeping | Evidence freshness limitation, not resolved here. `46796972348` is historical Control context; `46797030656` was the exact-head run reported pending at dispatch. No current hosted state was queried. | Controller / CI; exact-head gate observation and later bookkeeping. |
| F-3 Git review environment | Prior reviewer reproducibility limitation. This task reproduces the frozen object stats/hash through a read-only translated gitdir; it does not retroactively make that capability available to either prior reviewer. | Controller; reproducible frozen inputs for fresh A/B review. |
| F-4 native evidence provenance | Controller-attested runtime evidence, not independently re-executed here. Historical WSL socket denial remains a diagnostic, not a current runtime blocker after the bounded native pass. | Controller; evidence custody and CI integration gate. |
| F-5 smoke coverage | Accepted coverage limitation: identical wire-level 503 outcomes do not distinguish denial-append failure from verifier unavailability. No new persistence, append-failure injection, capacity, or production proof. | Backend / Security / Operations; existing PA46 web/service/PostgreSQL evidence and later hardening. |
| Assertion or newline drift | Bounded regression risk; no workflow edits in this fix. Existing whole-file guards and bounded dual-error-path smoke retain their original scope. | Controller / CI; fresh review and unchanged hosted checks. |
| PA46 inherited residuals | Out of scope: anonymous-denial write amplification/fairness/capacity, retention/Q13, observability, and later hardening remain unresolved by this correction. | Existing PA46 Security / Operations / Backend owners and assigned later work units. |
| Live PR body | Review-evidence limitation: this task relies on frozen Control/review records and does not attest live PR-body bytes or perform an external update. | Controller; separately authorized PR-gate verification. |

No hosted-CI-green or production-readiness claim is made. The bounded native
JAR smoke remains only its previously recorded evidence; neither the metadata
correction nor local documentation checks substitute for hosted integration,
independent review, or production validation.

## 5. Local validation and stop boundary

Read-only object checks use the existing mounted Git metadata via `GIT_DIR`
and this checkout via `GIT_WORK_TREE`, with `GIT_OPTIONAL_LOCKS=0`; the
Windows-style `.git` pointer is not edited or repaired. For the exact base
and head above, normal `git diff --no-ext-diff --binary` output reproduces
the stated SHA256; `--numstat` and `--shortstat` reproduce all 13 rows and
1,200/4. The earlier aggregate range independently reproduces 11 paths and
1,014/4. Frozen-range `git diff --check` passes.

Local correction checks cover Markdown heading/table structure, local file
references, trailing whitespace/final newline, the complete new-file diff,
and a before/after raw-byte scope manifest of tracked and non-ignored
untracked files. Only this new artifact may differ; pre-existing `.codex`
and the two submitted PR reviews must remain untouched. These are document
and scope checks, not a build, test suite, runtime rerun, or hosted-CI result.

**Stop after this artifact and its checks. Fresh independent A/B PR re-review
is required under separate Controller dispatch.** This task does not enter
re-review, dispatch reviewers, accept its own correction, commit, push,
create or update a PR, merge, approve, mark ready, request reviewers, or
comment externally.
