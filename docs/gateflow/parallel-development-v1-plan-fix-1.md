# Parallel development v1 — bounded plan fix 1 report

## 1. Identity and authority

- Task: `parallel-v1-plan-fix1-gpt-20261231-2200`.
- Work unit: `parallel-development-v1`; date: 2026-12-31.
- Author/provider: GPT coding agent; exact runtime model identifier is not
  exposed. Gate: **bounded plan fix 1 ONLY**, not acceptance or re-review.
- Authority: Control, **Active resume checkpoint - PARALLEL-V1** /
  **Parallel development v1 plan review split - bounded plan fix 1 required**.
- Read-only intake HEAD: `574e40896a8c93666f3f1b401fe01f7180fb8c0b`;
  prior frozen review checkpoint: `e599825db03d94f92f91411e2563ec05a4cefcea`.
- Original goal, documentation-only S1, exactly six implementation paths,
  three Controller-owned and three implementation-owned paths, and all
  non-goals remain unchanged. No seventh S1 path, validator, service, product
  code, CI/POM/migration/OpenAPI change or future-slice work is introduced.

## 2. Accepted finding and clarification map

Section references below identify exact numbered sections and named
subsections of `docs/gateflow/parallel-development-v1-plan.md`.

| Accepted item | Exact plan destinations | Bounded correction |
| --- | --- | --- |
| PARALLEL-V1-PR-A01 High; duplicate B Finding 1 | §1 G3; §4 capacity table and pair paragraph; §5 **A/B frozen-input barrier**; §10 step 3; §11 V8, F7-capacity, F8-pair, F8-negative | One P activity concurrently dispatches fresh peer-isolated A/B on identical canonical bundle; planning pauses. Both sealed receipts precede any body read. Overlap/launch evidence is required; missing/leaked/serial substitutes and third reviewer are denied. No extra lane. |
| PARALLEL-V1-PR-A02 | §5 intake and sealing prerequisites; §8 runner prerequisite; §11 V7–V12 and **Filled fixtures, transcripts and limits**; §12 prerequisites; §13 receipt contract | Requires completed illustrative fixtures in existing templates and evaluated transcripts in existing S1 receipt, with inputs/events/expected/actual documentary decisions. Includes second I/P/A, third reviewer, reused/stale worktree/branch, missing manifest/hash mismatch, leaked status/log and unavailable sealing. Explicitly does not prove runtime isolation, Controller-only writes or host serialization; real dispatch prerequisites fail closed. |
| PARALLEL-V1-PR-A03 | §5 **Canonical identity and representation**, barrier/invalidation; §11 V5, S1 inline commands and F5-identity | Committed inputs bind commit/tree/path/mode/blob and raw blob digest; uncommitted text binds full snapshots. Strict UTF-8 canonical CRLF-to-LF conversion rejects BOM/lone CR and changes nothing else. Deterministic LF JSON manifests/bundles and raw checkout receipts are distinct. Commands report both identities and require independent expected-manifest comparison; preserve Control CRLF. |
| PARALLEL-V1-PR-A04 | §8 **Ten-minute coordination and bounded probes**; §11 V11, F11-receipts, F11-success; §12 | Existing nonblocking command session lets foreground worker emit ten-minute receipts while one owned native child runs. Capability is a dispatch prerequisite, not a new scheduler. At t=10m probe may recover a valid receipt, otherwise remains uncertain; at t=20m BLOCKED/escalation occurs before optional final bounded retry. Retry cannot resume or release automatically. |
| PARALLEL-V1-PR-A05 | §2 evidence headings; §3 Control row; §5 **A/B frozen-input barrier** routing; §10 step 2; §11 V12/F12-authority | Current checkpoint's explicit routing plus matching handoff is sole authority; actual invocation must match. Missing/mismatched/unavailable route blocks; reassignment remains explicit. Future S1 Controller edit marks conflicting older routing prose historical/non-authoritative while preserving facts. Historical line-number citations replaced by headings. |
| PARALLEL-V1-PR-B02 | §1 G0; §9 **Failure, escalation, recovery and sole Control authority**; §11 V12/F12-authority | Incremental comparison adds no Active resume checkpoint heading in S1, preserves historical headings, and binds exactly one live-board current-checkpoint link/revision. Never count legacy Active headings as current authority. |
| Live board versus immutable snapshot | §4 board fields/ownership; §5 candidate freeze; §9 synchronization; §11 F10-train/F12-authority; §13 | Explicit authority marker, coordination workspace, source board revision and Control checkpoint/canonical revision; immutable snapshots never become live ledgers. |
| Sealed destinations and log withholding | §5 **A/B frozen-input barrier**; §11 F8-negative/runtime limits; §12 | Access-scoped separate submission destinations and withholding of verdict-bearing stdout/stderr/status/logs must be verified before dispatch. Metadata only until both receipts. |
| Train terminal exit/new identity | §7 **Shared locks and single merge train**; §11 V10/F10-train; §13 | FAILED/CANCELLED/SUPERSEDED are terminal; new train and attempt identities link predecessor after custody checks. No terminal-state re-entry or timer-based release. |
| Post-LANDED resynchronization | §7 terminal closure; §9 final paragraph; §11 V10/F10-train; §13 | Pause dispatch/train admission, reconcile landed identity, update live board and Control under checked prior revisions, record custody and next authorization, then close; mismatches block. Never rewrite frozen evidence. |
| Conservative retry disposition | §5 barrier; §10 step 3; §11 F8-negative | Failed or contaminated pair always requires fresh independent A/B, even with sealed successful A. B-only retry remains rejected; no third-reviewer shortcut. |

## 3. Changed paths and artifact identity

Exactly two paths are changed in this gate:

1. `docs/gateflow/parallel-development-v1-plan.md` — modified proposed plan.
2. `docs/gateflow/parallel-development-v1-plan-fix-1.md` — this new fix report.

Fixed plan SHA256:
`0762ac2ce60cce37871b11091136e6e1a309b050d7bf6d1730495e5de5fced4a`.
Fixed plan size: **52,960 bytes / 694 LF-terminated lines**. Strict UTF-8, no
BOM/CR; canonical LF identity equals raw worktree identity for this artifact.
This report's final SHA256 is computed and returned externally, not embedded
in its own content.

The six future S1 paths remain exactly:

- `docs/operations/parallel-development-v1.md`
- `docs/gateflow/parallel-development-v1-lane-board-template.md`
- `docs/gateflow/parallel-development-v1-handoff-template.md`
- `docs/gateflow/parallel-development-v1-lane-board.md`
- `docs/gateflow/project-execution-control.md`
- `docs/gateflow/parallel-development-v1-s1-implementation.md`

## 4. Read-only validation and immutable evidence

- Read complete Controller adjudication, both review artifacts, plan, relevant
  Control/PA58 closeout/CI policy facts, `.gitattributes`, applicable AGENTS
  instructions and read-only repository metadata.
- Ordinary Git cannot resolve the existing Windows `.git` pointer in WSL.
  Used explicit `--git-dir=/mnt/d/codex-call/.git/worktrees/codex-call1`,
  `--work-tree` and `GIT_OPTIONAL_LOCKS=0`; no metadata repair/configuration or
  index refresh. Git's LF-to-CRLF warning is representation information, not
  permission to normalize historical Control.
- `git diff --check` validates tracked edits; `git diff --no-index --check`
  validates the newly added report. Inline read-only Python checks strict
  UTF-8/LF, numbered sections 1–13, V1–V12, exact six-path/three-per-owner
  implementation table, required correction clauses and canonical/raw hashes.
- Compared unchanged Control and review content to HEAD; Control retains
  19,892 CRLF terminators. Its unchanged raw SHA256 is
  `fab3528aacb1c886a174f17439d24f512824530b044fd56f335095e60cae7ffc`.
- Immutable A review:
  `docs/reviews/plan-review-20261231-213512.md`, SHA256
  `06429ead11b7a83bfc5790932ab59c38d3692a5d4ccfa3530997cbbc58889579`.
- Immutable B review:
  `docs/reviews/plan-review-20261231-214625.md`, SHA256
  `72e35c88a00b83817d0273bc86fae9f910ff9b703f694c1d9c59dbe704556737`.
- These are plan-only static checks. No S1 tabletop acceptance, runtime
  isolation proof, runner/provider/sealing test, PostgreSQL suite, Maven,
  Docker, hosted CI or actual review-pair dispatch is claimed. Future S1
  commands/fixtures are specifications, not executed implementation evidence.

## 5. Residual owners, destinations and stop

| Residual | Owner | Destination / disposition |
| --- | --- | --- |
| Cooperative protocol cannot prevent outside writers; tabletop cannot prove permissions, peer isolation or host serialization | Controller / workspace operator / DB Operations | Future dispatch-time custody/access checks and live-board quarantine; block uncertain prerequisites, no enforcement platform added |
| Provider routing, concurrent runner capability, sealing and withheld logs | Controller / dispatch operator | Current checkpoint and matching handoff; verify before future pair, block mismatch/unavailability; explicit reassignment only |
| Long blocking native command cannot emit receipts without suitable existing session support | Controller / runner operator | Future runtime dispatch precondition; verify nonblocking owned session capability or block; never relax heartbeat/release rules |
| Windows managed-worktree metadata and private `.codex` | Controller / workspace administrator / runner operator | Read-only metadata resolution or environment maintenance; preserve and exclude private inputs, no repair or cleanup in this gate |
| Live-board/Control revision reconciliation and old routing labels | Controller | Future authorized S1 Control/board edits, then post-LANDED synchronization; no Control edit now |
| PA58 product/security/provider/media/policy residuals | Existing PA58 owners | Existing PA58 closeout destinations unchanged; no reassignment or asserted closure |
| CI sharding, validator or orchestration automation | Controller / CI Platform owner | Separate confirmed goal/plan/review only; not S1 or a hidden future slice |

No unresolved goal-level question is reopened. Runtime prerequisites remain
real blockers, not waived risks. Controller owns intake/validation and any
later freeze or fresh concurrent re-review; this report does not enter it.

**Stop statement:** no stage, commit, push, PR creation, reviewer dispatch,
review request, approval, external comment, merge, re-review, implementation
or runtime action occurred. No product/tests/CI/`.github`/`.pa*`/`.codex`,
Control, prior review or other repository path was edited. Work stops at
bounded plan-fix submission.
