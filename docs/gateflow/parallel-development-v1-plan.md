# Parallel development governance v1 — implementation plan

## 1. Identity, gate and binding contract

- Task: `parallel-v1-plan-gpt-20261231-1325`; work unit: `parallel-development-v1`.
- Author/provider: GPT, acting as planner; exact runtime model identifier is
  not exposed to this planner; date: 2026-12-31.
- Gate: **plan ONLY**. This is a proposed implementation contract, not an
  accepted plan, dispatch, implementation, review, runtime result or permission
  to advance a gate. Controller must separately authorize every later gate.
- Deliver repository-local actionable Phaseflow/Gateflow rules, lane-board and
  handoff templates, and Controller bookkeeping. Controller alone owns the
  authoritative lane board and `docs/gateflow/project-execution-control.md`.
- PA59 product work, including its lane dispatch, remains blocked until this
  governance work unit passes its own Gateflow and Controller records closeout.
- Current-turn write allowlist is exactly this new file:
  `docs/gateflow/parallel-development-v1-plan.md`. No other file is authorized.

### Confirmed requirements and decision keys

All normative decisions below carry these traceability keys. The validation
matrix uses the same keys; no optimization may weaken them.

| Key | Confirmed goal / success signal or scope boundary |
| --- | --- |
| G0 | Durable repository-local governance, templates and sole-Controller bookkeeping; one active Control checkpoint |
| G1 | At most one implementation writer, one next-unit planning/review lane and one read-only audit lane |
| G2 | Fresh managed worktree and `codex/` branch per lane; explicit frozen inputs, owner, disjoint ownership and stop condition |
| G3 | A/B review the same frozen diff; both submit before Controller or peer reads either conclusion |
| G4 | Native PostgreSQL suites serialize on one WSL host; concurrent/shared database evidence is never acceptance evidence |
| G5 | POM, CI, migration, OpenAPI, global-count and Control changes require shared-resource locks and one Controller merge train |
| G6 | Ten-minute heartbeat, bounded status checks, no continuous polling |
| G7 | Governance passes its own Gateflow before PA59; minimal behaviorally verifiable slices |
| G8 | Documentation-first; no product/build/CI semantics, services, automatic external actions or speculative validator |

## 2. First-principles evidence and baseline reconciliation

The following are local observations, not newly executed product evidence.
No network access or external state verification is needed for this plan.

| Input / location | Observed evidence | Consequence / keys |
| --- | --- | --- |
| `docs/gateflow/project-execution-control.md`, active PARALLEL-V1 checkpoint, lines 78–137 | Confirms origin merge, lane caps, ownership, isolation, serial database, locks, heartbeat and plan-only boundary | Binding specification; do not substitute a new scheduler or parallel product effort [G0–G8] |
| Same file, validation tiering, lines 37–76 | Documentation needs relevant document/link/contract checks; runtime evidence is hash-bound; native sharding deferred | Use documentation validation here; preserve later runtime obligations [G4,G8] |
| Same file, historical PA58 closeout, lines 954–992 | PA58 complete; residuals have owners; next entry is governance before PA59 | Do not reopen PA58 or begin PA59 [G7,G8] |
| `docs/gateflow/pa58-ivr-call-event-ingestion-foundation-final-closeout.md`, Disposition, Validation, Residual risks, Post-merge next entry | Historical accepted head is `27678d64daba3a59fc2afa673e881bf990bb0a43`; closeout repeats the governance conditions | Historical evidence is not evidence for this candidate or a fresh database run [G3,G4,G7] |
| `docs/operations/ci-validation-layering.md`, Current contract, Full and contract ownership, Publication/resolution/recovery, PA58 Validation Boundary | Five-job CI; job-local artifacts; provenance-sensitive reuse; current PA58 inventory 192/1652 unit and 77/1064 native | Do not change jobs, counts, reuse classification or promote shared reports [G4,G5,G8] |
| `docs/12-technology-stack-and-system-architecture.md`, sections 2, 10.2, 14 | PostgreSQL 16+, local transaction boundary, existing integration and delivery gates | Coordination is an operating protocol, not a product database or architecture change [G4,G8] |
| `.gitignore` | Ignores `tmp/`, `build/`, `node_modules/`, Playwright and test-result directories; does not generally ignore `.codex` | No assumption that private dispatch outputs are safe to stage; exact-path staging only in later authorized gates [G2,G8] |
| `.gitattributes` | LF for shell/Maven wrapper; CRLF exceptions for cmd/bat, provisioning SQL and frozen OpenAPI; no new Markdown rule | Add UTF-8 Markdown with LF; do not normalize unrelated files [G2,G8] |
| Local tracked-path/filename inspection | No existing governance lane-board or handoff protocol/template found; operations directory contains CI layering and database provisioning runbook | Add narrow documents, not a competing execution framework [G0,G8] |

### Actual input identities [G0,G2,G8]

User-specified product baseline / PA58 merge:
`910196515acfe5c5559535c5679899d527febc49`.
Observed checkout HEAD:
`c85fdf107df83004e01dc49d00b4c4b3c77f25c4`, whose sole parent is that
merge and whose subject is `gateflow: confirm parallel-development-v1 goal`.
The committed delta from the merge is only
`docs/gateflow/project-execution-control.md`. Thus the merge is the product
baseline, while the actual frozen planning input includes the goal-confirmation
commit. Do not falsely report HEAD as the merge or discard that Control update.

Ordinary Git resolution fails because `.git` names
`D:/codex-call/.git/worktrees/codex-call1`. Read-only inspection succeeds with
explicit Git directory `/mnt/d/codex-call/.git/worktrees/codex-call1` and this
worktree as `--work-tree`, with `GIT_OPTIONAL_LOCKS=0`. No metadata repair,
index refresh, configuration change or worktree creation is part of this gate.
Initial status has no tracked modifications and has pre-existing untracked
`.codex`; preserve it without reading private outputs or claiming absolute
untracked cleanliness. Later dispatch must use the accepted actual commit,
not silently reuse either identity if Controller has advanced it.

## 3. Documentation decision and exact implementation allowlist

**One coherent documentation slice, no executable validator.** [G0,G7,G8]
The concrete hazards are ownership collisions, differing review inputs, lock
inversion, shared native evidence and stale merge bases. Mandatory ledger
fields, exclusive Controller writes, frozen handoffs and independently checked
scenarios make each observable without introducing a new parser or claiming
machine-enforced locking. A read-only script cannot enforce process isolation
or exclusive database use by itself. No evidenced enforcement gap justifies
its maintenance cost in v1. Any later validator requires a separately approved
scope and plan; it cannot be slipped into this slice.

S1's **closed implementation allowlist is exactly six repository paths**:

| Exact path | Action / owner | Required change |
| --- | --- | --- |
| `docs/operations/parallel-development-v1.md` | New / implementation lane | Normative protocol implementing sections 4–10 and validation scenarios below; link Control and CI policy |
| `docs/gateflow/parallel-development-v1-lane-board-template.md` | New / Controller | Copyable ledger, lane/lock/train tables and completed illustrative safe/blocked cases; clearly label examples non-live |
| `docs/gateflow/parallel-development-v1-handoff-template.md` | New / implementation lane | Copyable input, ownership, evidence, review-seal and completion receipt forms with required fields |
| `docs/gateflow/parallel-development-v1-lane-board.md` | New / Controller | Single live board initialized for this work unit; link sole active Control checkpoint; real known values or explicit pending/unassigned fields, never invented run IDs |
| `docs/gateflow/project-execution-control.md` | Edit / Controller only | Bounded active PARALLEL-V1 records, links to protocol/board, gate evidence and next authorized entry; preserve historical checkpoints and PA58 facts |
| `docs/gateflow/parallel-development-v1-s1-implementation.md` | New / implementation lane | S1 delivery receipt, path/hash manifest, documentation scenario results, limitations and residual ownership; no runtime-green claim |

No directory globs or implicit helper, test, configuration, lockfile, schema,
review-artifact or generated-file writes are included. This plan remains an
immutable planning input, not an S1 editable path. Review/fix/closeout artifacts
at later gates need their own explicit Controller-approved exact paths; they
are not automatically authorized by the six-path allowlist. No edits to
`.github`, `.pa*`, `.codex`, `.gitignore`, `.gitattributes`, architecture, CI
layering, PA58 artifacts, backend, web, APIs or migrations. Unexpected required
changes stop S1 for scope confirmation, not opportunistic expansion. [G2,G8]

## 4. Lane roles, capacity and ownership [G0,G1,G2,G7]

Controller is coordinator, not an extra implementation lane. Its writes are
restricted to the three Controller-owned S1 paths and authorized gate
bookkeeping. It cannot use that exception to perform a second product edit.

| Slot | Capacity / permissions | Owner / stop condition |
| --- | --- | --- |
| I — implementation | Zero or one running writer; explicit file allowlist; own fresh worktree and branch | Named implementer; stop on delivery, deadline, scope/input drift, collision or blocker |
| P — next-unit planning / review | Zero or one running planner or reviewer; planning artifacts only under separately granted paths, source read-only | Named planner/reviewer; stop on artifact submission or failed prerequisite; plans confer no implementation authority |
| A — audit | Zero or one running read-only auditor; no source or repository artifact writes | Named auditor; return out-of-band receipt and stop on conclusion or budget |

Reviewer A and Reviewer B are roles, not two extra capacity exemptions. In v1
run them **sequentially in the P slot**, each in a separate fresh worktree and
branch. Pause any next-unit planning while either review runs. Running A first
does not permit reading A before B submits. Audit may continue against the
same frozen input without receiving review conclusions. The I lane must not
change the review candidate while A/B inspect it. PA59 receives no slot before
governance closeout. [G1,G3,G7]

Board fields: board revision; sole active Control checkpoint; work unit/gate;
Controller identity; lane ID/slot/owner; state; absolute worktree and branch;
input commit/tree and allowlist-manifest hash; output paths; stop/deadline;
last receipt/next ten-minute heartbeat; lock grants; evidence owner; train ID;
blocker/escalation destination. Empty mandatory fields prohibit RUNNING.
Templates use conspicuous `<required>` placeholders, not plausible fake hashes.
Live paused/unassigned rows explicitly say so. [G0,G2,G6]

### Lane state machine

`PROPOSED -> RESERVED -> RUNNING -> SUBMITTED -> VERIFIED -> CLOSED`.
Controller alone records transitions. RESERVED requires disjoint ownership,
capacity, fresh workspace, immutable inputs, stop condition and needed locks.
RUNNING begins only after the worker acknowledges the exact handoff manifest.
SUBMITTED ends worker write authority. VERIFIED means Controller has checked
receipt identity and scope, not that a Gateflow review has passed. CLOSED
requires no live process or outstanding evidence/lock custody.

Any active state may enter `BLOCKED` or `STOPPED`; neither resumes directly.
Controller reconciles cause, inputs, artifacts and permissions, then issues a
new reservation/attempt. `ABANDONED` retains failed evidence but grants no
capacity release until process termination and resource custody are verified.
No timer alone releases a lane or lock. [G1,G2,G4,G6]

### Ownership matrix

- Controller exclusively edits Control, the live board and its template.
- I owns only the protocol, handoff template and S1 receipt listed above.
- P owns no S1 file; future planning output requires its own exact assignment.
- A owns no repository files; reviewers own separate out-of-band submission
  artifacts, never the candidate, board, Control or each other's artifacts.
- Exact path sets must have empty intersections across writers. Shared topics
  do not imply permission to edit the same document. An ownership transfer
  requires stopped prior writer, verified receipt and new Controller grant.
- Snapshots of a board are historical evidence, never competing authorities.
  Controller's named coordination workspace holds the sole live board; a
  candidate snapshot does not receive independent lane writes. [G0,G2,G5]

## 5. Fresh-worktree, freeze and handoff protocol [G2,G3,G8]

1. Controller records the authorized gate, accepted input commit/tree, product
   baseline if different, and exact changed-path ownership before dispatch.
2. Controller provisions a fresh managed worktree and unique `codex/` branch
   per lane/attempt using the established managed-worktree facility. Do not
   reuse PA58, another lane's checkout, index, reports or private `.codex`.
   This is a future authorization requirement, not a command run by this plan.
3. Read-only checks confirm branch, HEAD/tree, intended absolute location,
   absence of tracked changes, and absence of unapproved untracked inputs.
   A documented runner-private output is excluded from staging and inputs;
   uncertainty blocks dispatch. Broken Windows Git paths are resolved only
   by explicit read-only paths or escalated to workspace administration.
4. Freeze a handoff manifest: work unit/attempt/role/provider/model; owner;
   gate; UTC timestamps; full input/base/head/tree IDs; per-input SHA256 where
   uncommitted material is necessary; exact allowlist and its hash; exclusions;
   lock grants; stop/deadline; validation commands; output destination and
   required receipt. Hash the manifest's exact UTF-8 bytes. No floating HEAD,
   mutable branch name alone, or another lane's in-progress files suffice.
5. Worker acknowledges identity before work. Return original input/manifest
   hash, resulting tree or file manifest, diff SHA256, exact changed paths,
   commands/exits, owned evidence hashes, unresolved findings and stop status.
   Controller independently recomputes scope and hashes before VERIFIED.
6. Stale input, ownership drift, hidden untracked dependency or missing receipt
   means stop/quarantine, not optimistic acceptance. New work needs new inputs.

### A/B frozen-input barrier

Controller freezes a review bundle containing base/head/tree identities, exact
binary-capable diff bytes and SHA256, changed-file content hashes, accepted
goal/plan hashes, scope and evidence manifest. An uncommitted candidate needs
complete changed-file snapshots including new files; `git diff` alone omits
untracked additions and is insufficient. Both reviewers acknowledge the same
bundle hash, review scope and candidate identity, on fresh isolated inputs.

A/B get no peer artifacts, summaries, conclusions, prior discussion or shared
conversation state. Each receives a fresh/no-persist invocation. Use the
Controller's currently confirmed provider routing, not inferred precedence
from historical routing paragraphs; unavailable routing stops that review,
and substitutions need explicit authorization. No review dispatch occurs now.

Each submission is sealed in a separately access-scoped out-of-band destination.
Receipt metadata contains reviewer/attempt, input-bundle hash, artifact SHA256,
size, exit and completion timestamp **without findings or verdict**. A wrapper
must not stream conclusions into a Controller/peer-readable status log. If the
runner cannot withhold content, review dispatch is blocked. The Controller can
verify metadata/existence but may read neither body until both valid receipts
exist. Only then release both for adjudication. One missing, failed or
contaminated submission fails the barrier; exposed conclusions require a fresh
independent pair. No partial acceptance or majority shortcut. [G3]

Any candidate-byte change invalidates this pair, including changes to reviewed
Control/board files. Prepare the complete delivery candidate before freezing;
ongoing live coordination belongs to Controller's coordination workspace, not
the review snapshot. A later candidate carrying newer bookkeeping needs a new
freeze if included in the reviewed diff. Separate post-acceptance gate receipts
are historical bookkeeping, cannot change accepted policy bytes, and require
their own gate authorization. Runtime evidence reuse and diff-review identity
are different checks; a documentation exemption for one is not the other.

## 6. Serial PostgreSQL and evidence custody [G4,G5,G8]

Reserve one host-wide `80-native-postgresql-wsl` lock for **all** native suites
on the shared WSL host, including focused tests and runs from other worktrees.
Separate databases/containers do not authorize concurrent native suites in v1.
Suite-internal concurrency explicitly required by a test remains within the
single owning suite. Before grant, Controller reconciles known native activity;
unknown/uncooperative host activity blocks acceptance work.

The lock spans setup, migrations, native execution, report capture and cleanup
verification. Record lane/run owner, host, input/tree/content identities,
toolchain/dependencies, command, start/end, exit, PostgreSQL image/container
identity, `server_version_num`, report locations and SHA256. Retain fresh raw
reports in the owning worktree and deliver an immutable manifest. Do not copy
another lane's XML, target directory, container state or credentials as proof.

Overlap, shared reports, reused stale target output, unknown native processes
or missing provenance quarantines affected evidence even when green. Stop the
owned run safely, identify affected intervals, restore an isolated baseline
under Controller/DB Operations authority and rerun serially on the intended
bytes. Do not kill an unknown owner's process or erase its database.

For later runtime units preserve impact-based focused/adjacent tests and the
final-candidate command:

```sh
export CI_UNIT_STARTED_NS="$(date +%s%N)"
(cd backend && ./mvnw -B -ntp -Pcontainer-smoke clean verify)
```

This command is **not to be executed for this documentation-only unit**.
Control's documentation impact rule selects document/link/contract checks,
not a new clean-full acceptance requirement. Production/test/CI/POM/helper
or relevant contract changes invalidate affected evidence and are outside S1.
Future runtime reuse requires identical relevant source/tree/content hashes,
commands, toolchain and dependencies and the established CI provenance rules;
metadata-only updates do not manufacture a new tested head or hosted success.
Preserve PA58's 192/1652 and 77/1064 inventory without re-counting it into a new
runtime claim. CI sharding and job/artifact changes remain separate work.

## 7. Shared locks and single merge train [G0,G2,G4,G5]

Locks are exclusive **cooperative ledger grants**, not OS/distributed mutexes.
Controller alone grants/releases them in the live board. All lanes name their
complete resource set up front; resource ownership does not confer file-write
permission. Request in ascending order, release in reverse order:

| Order / lock name | Protected resource |
| --- | --- |
| `10-control-board` | Control, board, capacity/ownership and lock-ledger transactions; Controller only |
| `20-merge-train` | One candidate integration/reconciliation at a time; Controller only |
| `30-pom` | Maven POM/build descriptor changes |
| `40-ci` | CI workflows, validation helpers and CI-contract changes |
| `50-migration` | Migration SQL and schema-contract changes |
| `60-openapi` | OpenAPI/public-contract changes and generated-contract ownership |
| `70-global-count` | Global inventory declarations/assertions wherever located |
| `80-native-postgresql-wsl` | Host-wide native PostgreSQL suite and evidence custody |

S1 uses Control/board and merge-train grants; other resource writes are
forbidden. The other names govern subsequent approved units. Changes touching
multiple resources need all corresponding grants. No read-to-write lock upgrade:
stop, release safely and request the full set. Controller grants the requested
set atomically or waits without granting a partial set. Grant records include
owner/attempt, paths/resources, acquisition order, time, status, release proof
and waiting reason. Never infer release from silence or an expired heartbeat.

The short `10-control-board` transaction records a reservation and releases
before a long worker operation. Workers never acquire that lock themselves or
hold lower/higher locks while requesting it; status messages are queued for
Controller. Controller ledger updates do not wait on worker resources. A
Controller train operation reserves its full ordered set in one transaction.
Do not carry a worker's high-order native lock into low-order train acquisition:
finish/release the worker run first, then re-reserve any needed train resources.

Train states:
`QUEUED -> INPUT_CHECKED -> RESERVED -> INTEGRATING -> VALIDATING -> ACCEPTED
-> LANDED -> CLOSED`; `BLOCKED`, `REJECTED` and `WITHDRAWN` are explicit exits.
These are local operating states, not new Gateflow gates or remote actions.

- QUEUED records candidate base/head/tree, reviewed bundle, exact paths,
  receipts, evidence, required locks and intended target base.
- INPUT_CHECKED verifies permissions, A/B barrier/adjudication and scope;
  RESERVED grants one train slot and its resource set. Others remain queued.
- INTEGRATING is Controller-only, only under the corresponding authorized
  Gateflow action. Never auto-merge or resolve conflicts speculatively.
- VALIDATING compares integrated bytes/base to reviewed and tested identities.
  A moved base, conflict or changed relevant bytes stops acceptance; re-evaluate
  impact, freeze anew, obtain applicable A/B reviews and rerun invalid evidence.
- ACCEPTED requires Controller's explicit current-gate decision. LANDED means
  an actually authorized landing has occurred, not that review implies merge
  permission. Remote merge, approval and publication require separate user
  authorization; none is delegated by this plan.
- CLOSED records resulting identity, residuals and next gate, releases resources
  only after custody checks. Failed integration stays quarantined with evidence;
  no force push, reset, branch deletion or invented green recovery.

## 8. Ten-minute coordination and bounded probes [G6,G0,G2]

Use UTC timestamps; first receipt at start, then every ten minutes while a
lane is active. Receipt fields: lane/attempt, frozen input hash, state, last
completed milestone, current operation, own-process/run identifier if known,
blocker, locks, evidence destination, next expected receipt and stop/deadline.
Workers send messages; only Controller transcribes authoritative board state.
No new scheduler/daemon or automatic lease expiry is introduced.

At a missed ten-minute receipt Controller marks status uncertain and performs
at most one read-only status snapshot for that interval, with a 30-second
budget and bounded output: own-process status, receipt metadata and artifact
existence/hash as appropriate. One transient-failure retry is allowed no
earlier than the next ten-minute boundary, also at most 30 seconds. No looping
`ps`, tight log-tail polling, repeated tool waits or remote polling. A timeout
is UNKNOWN, not failure or success. Existing heartbeat-provider routing remains
binding if a heartbeat probe is dispatched; v1 does not replace it.

Two missed intervals (20 minutes) or exhausted retry budget transitions to
BLOCKED and escalates to Controller/operator. Retain reservations until actual
process/resource status is reconciled. A real task failure, scope collision,
credential leak or evidence overlap stops immediately; do not wait 20 minutes.
Long valid native runs may remain active with receipts; no heartbeat can extend
an explicit deadline without Controller authorization. [G4,G6]

## 9. Failure, escalation, recovery and sole Control authority

| Failure | Required response / owner / recovery destination | Keys |
| --- | --- | --- |
| Ownership collision, excess lane or unexpected file | Stop writers; Controller inventories existing bytes, quarantines overlap, issues disjoint new assignments; no blind overwrite | G0,G1,G2 |
| Stale/missing input or changed candidate | Stop intake; Controller regenerates manifests and fresh attempts; re-review changed diff | G2,G3,G5 |
| A/B leak, missing artifact or mismatched bundle | Hold gate; Controller requires fresh independent pair on one bundle; provider failure goes to dispatch operator | G3 |
| Native overlap, shared report, unknown host activity | Reject affected evidence; Controller and DB Operations restore custody, then authorized serial rerun | G4 |
| Lock inversion, unexplained owner or abandoned process | No new grants; Controller reconciles actual holders, releases only proven-safe grants and restarts ordered reservation | G5,G6 |
| Base moves / integration conflict | Block train; Controller assesses delta, new freeze/review/evidence as applicable; never silent rebase-and-accept | G2,G3,G5 |
| Missing heartbeat / uncertain runner | Bounded protocol above; Controller/operator reconcile, never steal workspace or lock on timeout | G6 |
| Governance scope needs code or product change | Stop S1; user/Controller renewed goal/plan required; no PA59 shortcut | G7,G8 |

Control remains the **only gate authority**. Board is a dispatch/resource ledger
subordinate to its one active checkpoint; a speculative plan/review lane has no
active product checkpoint and cannot advance itself. Controller records child
lane links under the current checkpoint, never creates a second active resume
header. Historical checkpoints are preserved. If board and Control disagree,
stop dispatch/landing and have Controller reconcile to confirmed authorization,
not whichever file is newest. [G0,G7]

Only Controller applies Control/board deltas in its coordination workspace,
under `10-control-board`. Workers submit suggested text out of band, never
patch those paths. Each update verifies prior file hash/revision to detect
unexpected writes; mismatches block, not last-writer-wins. Controller snapshots
these documents into a delivery candidate through its one train. Concurrent
heartbeats cannot mutate frozen review inputs. No automatic commit or merge
follows an accepted ledger transition. [G0,G2,G3,G5,G8]

## 10. S1 execution and Gateflow sequence [G0–G8]

1. After this plan receives its separately authorized review/acceptance,
   Controller issues exact fresh S1 handoffs and reserves ownership. I writes
   only its three files; Controller writes only its three. No PA59 lane.
2. Produce one coherent protocol and templates, populate board with actual
   known state, preserve Control history and record S1 scenarios/limitations.
   All six paths are delivered together; no partial protocol can claim safety.
3. Controller integrates through the train, freezes the complete candidate and
   runs document/scope checks. Sequential A/B code review uses the barrier;
   fixes require fresh freeze and applicable independent re-review.
4. Preserve existing Gateflow: accepted slice checkpoint, aggregate deepreview,
   final documentation validation, ready-to-open-draft-PR, separately authorized
   publication, mandatory PR review, exact-head CI reconciliation, draft-PR-pass
   and final closeout. Do not treat local scenario success as hosted CI success
   or as permission to perform any of these gates now.
5. Controller records governance closeout and only then presents PA59's next
   authorized entry. No PA59 implementation, changed CI semantics or automatic
   external action is part of S1.

Slice count justification: the ledger, templates, isolation, locks and Control
are one operating behavior. Splitting by document would create temporarily
unsafe partial rules. There is no separate executable enforcement boundary or
runtime risk needing a second slice. One S1 is therefore the fewest verifiable
choice. Reviewer and final gate artifacts are gate evidence, not extra slices.

## 11. Validation commands, assertions and traceability

### Read-only command context

Use normal `git` only when its metadata resolves. In this checkout the following
shell function is a process-local read-only adapter, not a config/file edit:

```sh
g() {
  GIT_OPTIONAL_LOCKS=0 git \
    --git-dir=/mnt/d/codex-call/.git/worktrees/codex-call1 \
    --work-tree="$PWD" "$@"
}
g rev-parse HEAD
g show -s --format='%H%n%P%n%s' HEAD
g diff --name-status 910196515acfe5c5559535c5679899d527febc49 HEAD
g status --short --untracked-files=all
```

Do not hard-code that administrative path into the future protocol as a
portable worktree-creation method. Other workspaces resolve their own metadata.

### Plan-gate checks (run now, no runtime execution)

| ID / keys | Command or inspection | Required assertion |
| --- | --- | --- |
| V1 / G0,G2,G8 | Read-only Git commands above; compare tracked files to actual HEAD | Parent/HEAD difference explained; only this new plan added; pre-existing `.codex` unchanged and excluded |
| V2 / G0–G8 | Strict UTF-8 decode; inspect sections 1–13, requirement table and all keyed decisions | Well-formed UTF-8/LF, all required subjects and goal mappings present; proposals not execution claims |
| V3 / G2,G8 | Parse exact paths in section 3 and inspect action/owner columns | Six unique closed implementation paths, three per writer; current-turn allowlist remains one distinct plan file |
| V4 / G0–G8 | Inspect V5–V12, residual table and completion format | Every goal has an acceptance scenario/check, every residual has classification/owner/destination, no implied later-gate authority |
| V5 / G2,G8 | `g diff --no-index --check /dev/null docs/gateflow/parallel-development-v1-plan.md`; `sha256sum docs/gateflow/parallel-development-v1-plan.md` | No whitespace errors; report exact artifact digest; no self-referential digest embedded in artifact |

### S1 fast/final documentation checks (future, not claimed run)

Let `S1_INPUT` be the approved full input commit in the S1 handoff, not a guessed
branch name. Reuse the read-only adapter only after verifying its workspace.

```sh
g diff --check "$S1_INPUT" --
g diff --name-status "$S1_INPUT" --
g ls-files --others --exclude-standard
python3 - <<'PY'
from pathlib import Path
paths = (
    'docs/operations/parallel-development-v1.md',
    'docs/gateflow/parallel-development-v1-lane-board-template.md',
    'docs/gateflow/parallel-development-v1-handoff-template.md',
    'docs/gateflow/parallel-development-v1-lane-board.md',
    'docs/gateflow/project-execution-control.md',
    'docs/gateflow/parallel-development-v1-s1-implementation.md',
)
for name in paths:
    content = Path(name).read_bytes()
    assert content.decode('utf-8').strip(), name
    assert not content.startswith(b'\xef\xbb\xbf'), name
    if name != 'docs/gateflow/project-execution-control.md':
        assert b'\r' not in content, name
    print(name)
PY
sha256sum docs/operations/parallel-development-v1.md \
  docs/gateflow/parallel-development-v1-lane-board-template.md \
  docs/gateflow/parallel-development-v1-handoff-template.md \
  docs/gateflow/parallel-development-v1-lane-board.md \
  docs/gateflow/project-execution-control.md \
  docs/gateflow/parallel-development-v1-s1-implementation.md
```

New/untracked paths must also be inspected and hashed; a tracked diff alone is
not a scope proof. Preserve existing Control encoding/newline convention and
bounded content edits rather than normalizing the historical file. Manually
resolve each local Markdown link/heading in the new documents; examples and
future paths must be labeled, not asserted to exist. Do not fetch remote links.

| ID / keys | Future acceptance assertion / documentary scenario |
| --- | --- |
| V6 / G0,G2,G8 | Changed-path union is exactly the six paths, ownership matches the matrix; no unrelated bytes, executable/helper additions or hidden tracked/untracked inputs; all new local document links resolve |
| V7 / G0,G1,G2,G7 | Filled sample admits I+P+A; second I is denied; overlapping path reservation is denied; missing input/owner/stop blocks RUNNING; PA59 is denied before closeout; child planning cannot create an active checkpoint |
| V8 / G2,G3 | Sample A receipt arrives first and remains sealed; Controller cannot adjudicate until B's matching bundle receipt; mismatched hash, leaked A result, missing B or mutated candidate rejects pair; sequential P use respects cap |
| V9 / G4 | Second native suite, even in another container, is queued; reused XML/shared database/overlap is rejected; owner/host/time/source/toolchain/report manifest required; no documentation check claims runtime coverage |
| V10 / G0,G5 | POM+CI+counts request is atomic and ordered; native holder cannot acquire train out of order; stale lease not stolen; second train candidate queues; moved base invalidates acceptance; only Controller edits board/Control |
| V11 / G6 | Timeline t=0 receipt, t=10m one bounded probe, t=20m at most one delayed retry and BLOCKED/escalation; no busy loop, no timeout success, no automatic lock release; legitimate long run continues with receipts |
| V12 / G0–G8 | S1 receipt records scenario inputs, expected/actual outcomes and document section references; independent A/B inspect same frozen diff; final doc checks on final bytes; Control contains one active checkpoint and PA59 remains blocked until governance closeout |

These are tabletop/protocol acceptance cases, not automated process/DB tests.
Record pass/fail and counterexample handling, not merely the phrase "reviewed".
S1's final local command set is the same documentation checks plus the frozen
bundle/scope comparisons and V7–V12; no Maven/Docker/native or CI redesign.
Any policy/template byte change invalidates its document/link/scenario review;
rerun affected checks and freeze again. Unchanged runtime evidence remains
historical hash-bound evidence only. Existing hosted CI may run at a later
authorized publication gate under its unchanged classifier; observe its actual
tested identity and outcome, never promise documentation reuse or skip it.

## 12. Residual classification and destinations

| Residual / classification | Owner | Destination / disposition |
| --- | --- | --- |
| Cooperative protocol cannot stop nonparticipating writers/processes; accepted operational limitation | Controller / workspace operator | Live board ownership checks and fail-closed quarantine; separately confirm enforcement work only if concrete incidents justify it |
| Windows `.git` path portability; known environment limitation, not a product defect | Controller / workspace administrator | Per-attempt read-only metadata resolution; blocked provisioning goes to environment maintenance, never metadata repair here |
| Observed HEAD includes Control-only goal commit; resolved provenance discrepancy | Controller | Handoff records both merge baseline and actual input commit; future dispatch must acknowledge actual accepted identity |
| Pre-existing untracked `.codex`; excluded private input | Controller / runner operator | Preserve and exclude from staging/review inputs; explicit-path intake, no broad add or cleanup |
| Reviewer/provider availability and ability to seal output; future dispatch prerequisite | Controller / dispatch operator | Check current routing and sealed receipt capability before each review; block rather than expose one verdict or substitute silently |
| Markdown bookkeeping may become laborious; accepted v1 tradeoff | Controller | Later separately confirmed read-only validator only if measurable invariant-enforcement need arises; none now |
| Native host contention / genuine runtime evidence; deferred outside documentation unit | Controller / DB Operations | Serialize later runtime work and preserve existing CI evidence rules; no runtime claim from this plan |
| Product/provider/security/policy/media and edge-test residuals already classified in PA58 | Existing IVR, Security, Provider, Metering, Operations, Telephony, Media, Platform, Product and Legal owners | Retain PA58 closeout destinations verbatim by reference; no governance reassignment or assertion of closure |
| CI native sharding or orchestration automation; explicit non-goal | Controller / CI Platform owner | Separate goal/plan/review, not v1 and not a hidden S1 follow-up |

No unresolved goal-level question blocks producing this plan. Dispatch
prerequisites above remain real stop conditions, not waived risks. No residual
authorizes product work or an additional file in this gate. [G0–G8]

## 13. Completion-report contract

Planner's final response must state task label; provider/model; gate; exact
artifact path and externally computed SHA256; one-slice summary; current
one-file write boundary and future six-path allowlist; checks actually run and
their limitations; classified residuals; and explicit no-stage/no-commit/
no-push/no-review/no-implementation/no-external-action statement. Do not claim
S1 scenarios, runtime suites, A/B review or hosted CI were executed. [G0–G8]

Later S1 receipt must record: work unit/gate/attempt and author/provider/model;
approved input identities and manifest hash; exact changed paths and resulting
hashes; scenario V6–V12 expected/actual outcomes; commands/exits and evidence
ownership; review bundle identity and both sealed receipt identities (only after
the barrier, actual conclusions); lock/train history; unresolved findings with
owner/destination; and explicit stop/next gate. SHA256 of the receipt itself is
reported externally to avoid self-reference. Only Controller can accept it or
advance Control. This artifact ends at plan submission.
