# Parallel development governance v1 — final closeout

## Disposition

- Work unit: `parallel-development-v1`.
- Status: **final closeout pass — work unit complete**.
- Draft PR: https://github.com/zh94695424/one-call/pull/72
- Branch: `codex/parallel-development-v1`.
- Base: merged PA58 `main` at
  `910196515acfe5c5559535c5679899d527febc49`.
- Accepted PR-review / hosted-evidence head:
  `9b0c7200b79359127065223c0b30136dbaf2a905`.
- PR state at closeout intake: OPEN, Draft, MERGEABLE, `mergeStateStatus=CLEAN`.
- Exact-head GitHub Actions run `53038206391` completed successfully:
  `classify`, `fast-java`, `fast-contracts`, `full-runtime` and
  `full-evidence` are all SUCCESS. `full-runtime` completed at
  `2026-12-31T22:53:00Z`; `full-evidence` at `22:53:16Z`.

## What changed

- Landed a repository-local v1 operating protocol for parallel ONECALL
  development: Controller-owned lane board and current Control authority;
  one implementation lane, one planning/review activity and one read-only
  audit lane; fresh worktree/branch and frozen-manifest discipline.
- Defined concurrent peer-isolated Reviewer A/B review pairs on one canonical
  bundle with submit-before-read sealed receipts, access-scoped destinations
  and withheld conclusion logs.
- Defined host-wide serial native PostgreSQL custody, ordered cooperative locks
  (`10` through `80`), and a closed 14-state merge-train model with
  non-terminal `BLOCKED`, explicit custody/release proof, disjoint terminal
  triggers, new train/attempt IDs after reconciliation, and post-LANDED
  `BLOCKED -> CLOSED` recovery.
- Added ten-minute heartbeat/bounded-probe rules, authoritative current
  checkpoint/handoff routing, live-board versus immutable-snapshot rules,
  canonical Git/LF identity and raw representation receipts.
- Added copyable lane-board and handoff templates plus completed non-live
  F5/F7-F12 fixtures, including nine F10 train branches and explicit
  documentary-versus-dispatch verification boundaries.
- Delivered the closed six-path S1 surface:
  `docs/operations/parallel-development-v1.md`,
  `docs/gateflow/parallel-development-v1-handoff-template.md`,
  `docs/gateflow/parallel-development-v1-s1-implementation.md`,
  `docs/gateflow/parallel-development-v1-lane-board-template.md`,
  `docs/gateflow/parallel-development-v1-lane-board.md` and bounded
  `docs/gateflow/project-execution-control.md` records.
- No product backend/web/API, test, CI execution semantics, POM, migration or
  OpenAPI change was made. PA59 product implementation remains blocked until
  this work unit is merged and a new Phaseflow cycle is started.

## What was verified

- Plan, plan-fix-1/2, concurrent A/B plan reviews and re-review-2 passed.
- S1 implementation, receipt reconciliation, Controller bookkeeping fixes,
  bounded code fix 1 and concurrent A/B code re-review passed.
- Aggregate concurrent A/B deepreview found only stale Controller board
  bookkeeping; Controller reconciled revision 6 and fresh A/B aggregate
  re-review passed.
- Mandatory PR #72 A/B review found only stale board bookkeeping; Controller
  fixed revision 7 and fresh A/B PR re-review passed.
- Final documentary validation passed: six-path scope and hashes, UTF-8/LF,
  local links/fragments, state/locks/heartbeat/routing rules, fixtures and no
  product/runtime mutation.
- Hosted exact-head CI on `9b0c7200...` passed all five jobs. This evidence
  belongs to that accepted PR-review head; the final closeout document commit
  is bookkeeping only and is not used to chase another CI run.

## Finding status

- Plan findings PR-A01..A05 and B01/B02: fixed and independently re-reviewed.
- S1 code review findings A01-A08 and B01/B02: fixed by Controller/I-owned
  paths and independently closed on re-review.
- Aggregate findings ADR-A01/AGG-B01: Controller-only board staleness fixed and
  independently closed.
- PR #72 findings PR72-A01/PR-72-B1: Controller-only board staleness fixed and
  independently closed.
- No accepted blocking or unclassified finding remains.

## Residual risks and owners

| Residual | Owner / destination |
| --- | --- |
| Cooperative Markdown protocol cannot prevent nonparticipating writers or processes | Controller / workspace operator; live custody checks and fail-closed quarantine |
| Runtime isolation, concurrent reviewer launch, sealed destinations, log withholding and provider availability are dispatch prerequisites | Controller / dispatch operator; verify before every real review pair |
| Long-command ten-minute receipt capability and host-wide native PostgreSQL custody are not proven by tabletop fixtures | Controller / runner operator / DB Operations; verify at actual runtime dispatch |
| Windows managed-worktree Git metadata requires read-only adapter or environment maintenance | Controller / workspace administrator / runner operator; never repair metadata inside S1 |
| Existing PA58 product/provider/security/policy/media/edge-test residuals retain prior owners/destinations | Existing PA58 owners; unchanged and not closed by governance v1 |
| CI sharding, executable validator or orchestration automation remains out of v1 | Controller / CI Platform; separately confirmed goal/plan/review only |

Every residual has an owner and destination. None blocks this governance
foundation.

## Issue and external actions

- This work unit is not associated with a GitHub issue; no closing keyword or
  issue closeout comment is applicable.
- No merge, approval, mark-ready action, GitHub reviewer request, external
  comment, issue mutation or branch deletion was performed.

## Post-merge next entry

After the user merges Draft PR #72, fetch updated `main`, create a fresh managed
worktree and `codex/` branch from the merge commit, then start a fresh
Phaseflow goal confirmation for the next prioritized ONECALL product work unit
(PA59). Do not reuse this unmerged branch or treat governance-v1 confirmation
as PA59 scope authorization. PA59 planning and implementation may use the v1
lane/board/lock/review protocol once the governance closeout is merged.

Merge remains user-authorized only. Do not merge, approve, mark ready, request
GitHub reviewers, send external comments or delete the branch from this
closeout.
