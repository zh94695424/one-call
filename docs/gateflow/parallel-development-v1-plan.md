# Parallel development governance v1 — implementation plan

## 1. Identity, gate and binding contract

- Original task: `parallel-v1-plan-gpt-20261231-1325`; work unit: `parallel-development-v1`.
- Bounded correction task: `parallel-v1-plan-fix2-gpt-20261231-2305`, under
  Control's **Parallel development v1 plan re-review split - bounded plan fix 2 required**;
  only accepted finding `PARALLEL-V1-PRR-A01` is reopened.
- Author/provider: GPT, acting as planner; exact runtime model identifier is
  not exposed to this planner; date: 2026-12-31.
- Gate: **bounded plan fix 2 ONLY**. This is a proposed implementation contract, not an
  accepted plan, dispatch, implementation, review, runtime result or permission
  to advance a gate. Controller must separately authorize every later gate.
- Deliver repository-local actionable Phaseflow/Gateflow rules, lane-board and
  handoff templates, and Controller bookkeeping. Controller alone owns the
  authoritative lane board and `docs/gateflow/project-execution-control.md`.
- PA59 product work, including its lane dispatch, remains blocked until this
  governance work unit passes its own Gateflow and Controller records closeout.
- Current-turn write allowlist is exactly this plan and
  `docs/gateflow/parallel-development-v1-plan-fix-2.md` (fix report).
  No other file is authorized; the S1 allowlist below is unchanged.

### Confirmed requirements and decision keys

All normative decisions below carry these traceability keys. The validation
matrix uses the same keys; no optimization may weaken them.

| Key | Confirmed goal / success signal or scope boundary |
| --- | --- |
| G0 | Durable repository-local governance, templates and sole-Controller bookkeeping; one current Control checkpoint linked by the live board, not a count of historical headings |
| G1 | At most one implementation writer, one next-unit planning/review lane and one read-only audit lane |
| G2 | Fresh managed worktree and `codex/` branch per lane; explicit frozen inputs, owner, disjoint ownership and stop condition |
| G3 | One concurrent, peer-isolated A/B review-pair activity reviews the same frozen canonical diff; both submit before Controller or peer reads either conclusion |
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
| `docs/gateflow/project-execution-control.md`, **Active resume checkpoint - PARALLEL-V1**, **Parallel development governance v1 - goal confirmed**, and **Parallel development v1 plan review split - bounded plan fix 1 required** | Confirms origin merge, lane caps, concurrent review pair, isolation, serial database, locks, heartbeat and bounded fix boundary | Binding specification; do not substitute a new scheduler or parallel product effort [G0–G8] |
| Same file, **Validation tiering policy - subsequent work units** | Documentation needs relevant document/link/contract checks; runtime evidence is hash-bound; native sharding deferred | Use documentation validation here; preserve later runtime obligations [G4,G8] |
| Same file, **PA58 draft-PR-pass and final closeout** | PA58 complete; residuals have owners; next entry is governance before PA59 | Do not reopen PA58 or begin PA59 [G7,G8] |
| `docs/gateflow/pa58-ivr-call-event-ingestion-foundation-final-closeout.md`, Disposition, Validation, Residual risks, Post-merge next entry | Historical accepted head is `27678d64daba3a59fc2afa673e881bf990bb0a43`; closeout repeats the governance conditions | Historical evidence is not evidence for this candidate or a fresh database run [G3,G4,G7] |
| `docs/operations/ci-validation-layering.md`, Current contract, Full and contract ownership, Publication/resolution/recovery, PA58 Validation Boundary | Five-job CI; job-local artifacts; provenance-sensitive reuse; current PA58 inventory 192/1652 unit and 77/1064 native | Do not change jobs, counts, reuse classification or promote shared reports [G4,G5,G8] |
| `docs/12-technology-stack-and-system-architecture.md`, sections 2, 10.2, 14 | PostgreSQL 16+, local transaction boundary, existing integration and delivery gates | Coordination is an operating protocol, not a product database or architecture change [G4,G8] |
| `.gitignore` | Ignores `tmp/`, `build/`, `node_modules/`, Playwright and test-result directories; does not generally ignore `.codex` | No assumption that private dispatch outputs are safe to stage; exact-path staging only in later authorized gates [G2,G8] |
| `.gitattributes` | LF for shell/Maven wrapper; CRLF exceptions for cmd/bat, provisioning SQL and frozen OpenAPI; no new Markdown rule | Add UTF-8 Markdown with LF; do not normalize unrelated files [G2,G8] |
| Local tracked-path/filename inspection | No existing governance lane-board or handoff protocol/template found; operations directory contains CI layering and database provisioning runbook | Add narrow documents, not a competing execution framework [G0,G8] |

### Actual input identities [G0,G2,G8]

User-specified product baseline / PA58 merge:
`910196515acfe5c5559535c5679899d527febc49`.
Original planning checkout HEAD:
`c85fdf107df83004e01dc49d00b4c4b3c77f25c4`, whose sole parent is that
merge and whose subject is `gateflow: confirm parallel-development-v1 goal`.
The committed delta from the merge is only
`docs/gateflow/project-execution-control.md`. Thus the merge is the product
baseline, while the actual frozen planning input includes the goal-confirmation
commit. Do not falsely report HEAD as the merge or discard that Control update.
Fix-1 read-only intake HEAD is `574e40896a8c93666f3f1b401fe01f7180fb8c0b`,
following frozen review checkpoint `e599825db03d94f92f91411e2563ec05a4cefcea`.
The newer commits record the plan/reviews and Controller adjudication; original
planning identities above are historical, not a dispatch default.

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
| `docs/gateflow/project-execution-control.md` | Edit / Controller only | Bounded active PARALLEL-V1 records, authoritative routing and links to protocol/board, gate evidence and next authorized entry; label conflicting older routing non-authoritative without deleting history; preserve historical checkpoints and PA58 facts |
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
| P — next-unit planning / review | Zero or one activity: one planner OR one frozen-diff review pair containing concurrent Reviewer A and Reviewer B invocations; source read-only, planning artifacts only under separately granted paths | Named planner or pair owner; stop on submission or failed prerequisite; no second P activity or third reviewer |
| A — audit | Zero or one running read-only auditor; no source or repository artifact writes | Named auditor; return out-of-band receipt and stop on conclusion or budget |

Reviewer A and Reviewer B run **concurrently as one review-pair activity in P**,
each in a separate fresh peer-isolated context, managed worktree and branch,
on the identical canonical bundle. Dispatch both without awaiting either
result and record launch acknowledgments proving overlapping review lifetimes;
a serial substitute is denied even if both conclusions stayed sealed. Pause
next-unit planning until the pair closes. The pair adds no lane, second P
activity or third reviewer; the audit slot cannot supply a third review.
Both access-scoped sealed receipts must exist before Controller or peer reads
either conclusion. Missing, leaked or serial submissions reject the pair.
Audit may continue without conclusions; I must not mutate the frozen candidate.
PA59 receives no slot before governance closeout. [G1,G3,G7]

Board fields: board revision; authority=`live` or `immutable-snapshot`;
coordination workspace; exactly one current Control checkpoint heading/anchor
and its canonical file hash/revision; work unit/gate;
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
  candidate snapshot does not receive independent lane writes. Each snapshot
  records its source live-board revision and bound Control revision/checkpoint;
  it remains immutable even when the live board advances. [G0,G2,G5]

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
   required receipt. Hash canonical manifest bytes as defined below. No floating HEAD,
   mutable branch name alone, or another lane's in-progress files suffice.
5. Worker acknowledges identity before work. Return original input/manifest
   hash, resulting tree or file manifest, diff SHA256, exact changed paths,
   commands/exits, owned evidence hashes, unresolved findings and stop status.
   Controller independently recomputes scope and hashes before VERIFIED.
6. Stale input, ownership drift, hidden untracked dependency or missing receipt
   means stop/quarantine, not optimistic acceptance. New work needs new inputs.

### Canonical identity and representation

For committed inputs record full commit/tree ID, repository-relative path,
Git mode and blob object ID; read content with `git cat-file blob <blob-id>`,
not a checkout. Also record raw blob SHA256. For declared UTF-8 text, reject
invalid UTF-8, BOM and lone CR; canonical bytes replace CRLF with LF and make
no other changes (no trimming, Unicode normalization or final-newline insertion).
Record canonical SHA256 and length separately from raw blob identities. For
uncommitted text, freeze complete bytes including new files, apply that same
text rule and store the complete canonical snapshot; deletions record absence.
Non-text content is exact bytes with mode/length/SHA256, never newline-normalized.

The immutable input manifest and bundle descriptor use JSON, sorted keys,
`ensure_ascii=False`, separators `(',', ':')`, UTF-8 without BOM and one final
LF. File entries are sorted by repository-relative slash path (case preserved),
with operation, mode, source commit/blob or snapshot identity, canonical length
and SHA256. The bundle descriptor binds base/head/tree or explicit uncommitted
candidate identity, scope, manifest digest, complete ordered snapshots and
evidence/goal/plan digests. Its SHA256 is the canonical bundle identity. No
self-digest goes inside its own hashed object. A diff is a view of these exact
base/candidate snapshots; bind any supplied binary-capable diff by its own raw
SHA256 in the descriptor and give both reviewers the identical frozen artifact,
never independently regenerate it from differently materialized worktrees.

Per-checkout raw SHA256, byte length and LF/CRLF classification are separate
representation receipts outside the canonical bundle. They may differ across
Windows/WSL only if canonical bytes match exactly. Any other byte change,
missing snapshot/manifest, mode change or canonical mismatch blocks intake.
Preserve historical Control CRLF materialization and bounded content changes;
do not normalize Control or change `.gitattributes`. New authored Markdown is
LF. Runtime/binary evidence still requires exact raw identities, not this text
equivalence. [G2,G3,G8]

### A/B frozen-input barrier

Controller freezes a canonical review bundle containing base/head/tree identities, exact
binary-capable diff bytes and SHA256, changed-file content hashes, accepted
goal/plan hashes, scope and evidence manifest. An uncommitted candidate needs
complete changed-file snapshots including new files; `git diff` alone omits
untracked additions and is insufficient. Both reviewers acknowledge the same
bundle hash, review scope and candidate identity, on fresh isolated inputs.

A/B get no peer artifacts, summaries, conclusions, prior discussion or shared
conversation state. Each receives a fresh/no-persist invocation. Dispatch the
pair concurrently per section 4, never serially; deny a third reviewer or
concurrent next-unit planning. The current Control checkpoint's explicit
role/provider/model/runner routing record and its matching frozen handoff are
the only authority. Record their checkpoint/revision and compare both to the
actual invocation. Missing, mismatched or unavailable routing blocks dispatch;
never select a provider from old “current primary” prose. Reassignment requires
explicit Controller authorization and a new matching handoff. During future
S1 Controller's bounded Control edit must add this routing record and mark the
older introductory routing/probe paragraphs historical/non-authoritative,
preserving their facts. This fix does not edit Control or dispatch any review.

Each submission is sealed in a separately access-scoped out-of-band destination.
Receipt metadata contains reviewer/attempt, input-bundle hash, artifact SHA256,
size, exit and completion timestamp **without findings or verdict**. A wrapper
must not stream conclusions into a Controller/peer-readable status log.
Before dispatch the operator must verify separate writer-only submission
destinations, no peer read access, Controller body-read withheld until release,
and withholding of stdout/stderr, status/logs and summaries (metadata only).
Fresh contexts alone do not establish these access controls. If sealing or
log-withholding cannot be demonstrated, review dispatch is blocked. The Controller can
verify metadata/existence but may read neither body until both valid receipts
exist and concurrent launch/overlap is verified. Record both receipt times and
the later release/first-read time; only then release both for adjudication.
One missing, failed, leaked, serial or contaminated submission fails the pair;
restart a fresh independent A/B pair, even if only B failed and A stayed sealed.
No B-only retry, third reviewer, partial acceptance or majority shortcut. [G3]

Any canonical candidate content, mode, manifest or bound diff-byte change
invalidates this pair, including reviewed Control/board changes. Disclosed
CRLF/LF-only checkout representation changes are not canonical content drift;
section 5's strict comparison must prove equivalence. Prepare the complete
delivery candidate before freezing;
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

### Closed train state model

This table is the complete train-state vocabulary, distinct from the lane
states in section 4. All transitions require a Controller-recorded event;
these local operating states grant no Gateflow or remote-action permission.
Each train has one immutable train ID and attempt ID, a landed flag, and, while
BLOCKED, an origin state, cause/evidence and pending disposition.

| State | Terminal? | Exact role / entry condition |
| --- | --- | --- |
| QUEUED | No | New identity records candidate base/head/tree, reviewed bundle, paths, receipts, required resources and target base; waiting grants no train slot |
| INPUT_CHECKED | No | Controller begins the permissions, A/B barrier/adjudication and scope check; no resource reservation until it passes |
| RESERVED | No | Input check passes and the full ordered resource set plus sole train slot is atomically granted; otherwise remain INPUT_CHECKED waiting |
| INTEGRATING | No | Controller begins the separately authorized integration action under those grants |
| VALIDATING | No | Integration completes without conflict/error; compare integrated bytes/base to reviewed/tested identities and required validation |
| ACCEPTED | No | Validation passes and Controller explicitly accepts at the authorized current gate; this does not authorize landing |
| LANDED | No | An actually authorized landing is confirmed with commit/tree evidence; landed flag is permanently true |
| BLOCKED | **No** | Holding/quarantine state for a pre-LANDED safety stop or post-LANDED synchronization/custody failure; retains every unreleased grant and never auto-resumes |
| CLOSED | **Yes** | Successful landed outcome only, after section 9 synchronization, verified custody and recorded Controller release proof |
| REJECTED | **Yes** | INPUT_CHECKED permissions, A/B/adjudication or scope check rejects an otherwise current candidate; not a validation failure |
| WITHDRAWN | **Yes** | Submitter explicitly withdraws a pre-LANDED candidate before any higher-priority stop is recorded; not Controller cancellation |
| FAILED | **Yes** | Pre-LANDED integration conflict/error or required validation failure; entered from BLOCKED after custody reconciliation |
| CANCELLED | **Yes** | Controller explicitly cancels a pre-LANDED attempt, or closes an uncertainty-only safety stop after reconciliation; not submitter withdrawal |
| SUPERSEDED | **Yes** | Base moves or relevant candidate/reviewed identity changes before landing, invalidating this attempt; entered from BLOCKED after custody reconciliation |

### Exhaustive transition graph and trigger mapping

The normal graph is `NEW -> QUEUED -> INPUT_CHECKED -> RESERVED -> INTEGRATING
-> VALIDATING -> ACCEPTED -> LANDED -> CLOSED`, with NEW an allocation event,
not a state. Define PRE as exactly QUEUED, INPUT_CHECKED, RESERVED,
INTEGRATING, VALIDATING and ACCEPTED. The following edges complete the graph;
no other edge is allowed. A wait/no new event preserves the current state.

| Source | Single trigger / required action | Destination |
| --- | --- | --- |
| PRE | Base move or relevant candidate/reviewed identity invalidation; record pending SUPERSEDED | BLOCKED |
| INTEGRATING or VALIDATING | Integration conflict/error or required validation failure with identities still current; record pending FAILED | BLOCKED |
| INPUT_CHECKED | Permissions, A/B/adjudication or scope rejection, with no identity invalidation | REJECTED |
| PRE | Submitter withdrawal, with no prior/higher-priority stop | WITHDRAWN |
| PRE | Explicit Controller cancellation, with no prior/higher-priority stop | CANCELLED |
| PRE | Uncertain process/resource custody or other safety stop not classified above; abort this attempt, record pending CANCELLED | BLOCKED |
| BLOCKED, landed=false | Controller verifies stopped processes, preserved evidence and reconciled resource custody | Recorded pending SUPERSEDED, FAILED or CANCELLED, and no other state |
| LANDED | Synchronization, identity verification or custody check fails/is uncertain; record pending CLOSED | BLOCKED |
| LANDED or BLOCKED, landed=true | Section 9 synchronization and custody/release checks all succeed, explicitly recorded by Controller | CLOSED |

For one observation containing multiple triggers, apply the first matching
exceptional row in table order; exceptional rows take precedence over normal
progress. Thus base drift is SUPERSEDED rather than FAILED, withdrawal is not
cancellation, and intake rejection is not validation failure. Once BLOCKED,
its pre-LANDED pending disposition is fixed: later withdrawal/cancellation or
successful retry of a probe cannot overwrite it or return to an active state.
Unresolved custody stays BLOCKED. If an in-flight authorized landing is found
to have completed, its confirmed commit/tree instead sets landed=true and
pending CLOSED; never classify an actual landed result as an unsuccessful
pre-LANDED outcome. An uncertain landing remains BLOCKED until resolved.
Post-LANDED failures can only hold in BLOCKED and recover to CLOSED, never to
FAILED, CANCELLED, SUPERSEDED, REJECTED or WITHDRAWN; corrective product work
requires a separately authorized new candidate, not a rollback fiction.

### Terminal custody and retry identity

Terminal means no outgoing state edge, including no terminal-to-CLOSED edge.
REJECTED, WITHDRAWN and direct CANCELLED may be recorded before custody is
settled; they retain any grants and block next-train admission until Controller
reconciles processes/resources and records safe release. BLOCKED always retains
custody; its successful reconciliation is an explicit Controller action, not
timeout, lease expiry, a passing probe or automatic lock release. For every
terminal outcome, retain candidate, receipts, reason and release evidence;
release proven-safe grants explicitly in reverse order, never merely because
the state changed. CLOSED requires this proof at entry. Failed integration
remains quarantined with evidence; no force push, reset, branch deletion or
invented green recovery.

After an unsuccessful terminal outcome **and** verified custody closure,
any retry allocates both a new train ID and a new attempt ID linked to the
predecessor; never reuse either old ID, even for identical bytes. Recheck base,
candidate, permissions and required evidence; re-evaluate impact, freeze anew,
obtain applicable A/B reviews and rerun invalid evidence. No new train is
admitted against retained predecessor custody. Recovery of a landed BLOCKED
train to CLOSED is reconciliation of the same landing, not a retry/redispatch.
Remote merge, approval and publication still require separate authorization.

## 8. Ten-minute coordination and bounded probes [G6,G0,G2]

Use UTC timestamps; first receipt at start, then every ten minutes while a
lane is active. Receipt fields: lane/attempt, frozen input hash, state, last
completed milestone, current operation, own-process/run identifier if known,
blocker, locks, evidence destination, next expected receipt and stop/deadline.
Workers send messages; only Controller transcribes authoritative board state.
No new scheduler/daemon or automatic lease expiry is introduced.

Long blocking native commands require an existing runner's nonblocking command
session: launch once, retain the owned session/process ID, and let the active
worker return control to its foreground agent to send receipts at ten-minute
boundaries while the child runs. At each boundary take only one bounded status
snapshot; do not start a scheduler, daemon, timer polling loop or another
native run. Output stays in the owning evidence destination, not shared logs.
Before dispatch, the runner operator must demonstrate that the session can
remain live while that worker emits receipts at the required cadence. A runner
that blocks the worker or lacks this capability fails closed before native
dispatch; a tabletop example is not proof of that capability.

Use the last valid receipt as t=0. At t=10m with no new valid receipt, mark
UNCERTAIN and take one read-only probe, maximum 30 seconds and bounded output
(owned process, receipt metadata, artifact existence/hash). A successful probe
with a valid same-attempt receipt resumes normal cadence from that receipt;
“process alive” alone is not a receipt. A conclusive failure stops immediately.
Timeout, unavailable route or inconclusive data stays UNCERTAIN: at most one
retry is eligible, never earlier than t=20m. No looping `ps`, tight log-tail,
repeated tool waits or remote polling. Existing heartbeat-provider routing
remains binding if such a probe is dispatched; v1 does not replace it.

At t=20m if two receipt boundaries were missed, first record BLOCKED and
escalate, then optionally run the one delayed retry (maximum 30 seconds) for
reconciliation only. Retry success never automatically clears BLOCKED;
Controller must verify custody and issue a new reservation/attempt under
section 4. Retry uncertainty/failure retains BLOCKED; no further retry in that
attempt. A valid receipt arriving before t=20m ends the missing-receipt episode;
one arriving at/after the blocked transition is reconciliation evidence only.
Retain reservations until actual process/resource status is reconciled.
A real task failure, scope collision,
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
| Base moves / integration conflict or validation failure | Pre-LANDED BLOCKED with pending SUPERSEDED for identity invalidation, otherwise FAILED for conflict/error or validation failure; Controller reconciles custody then records that terminal outcome before any new-ID retry; never silent rebase-and-accept | G2,G3,G5 |
| Missing heartbeat / uncertain runner | Bounded protocol above; Controller/operator reconcile, never steal workspace or lock on timeout | G6 |
| Governance scope needs code or product change | Stop S1; user/Controller renewed goal/plan required; no PA59 shortcut | G7,G8 |

Control remains the **only gate authority**. Board is a dispatch/resource ledger
subordinate to its one current checkpoint; a speculative plan/review lane has no
active product checkpoint and cannot advance itself. Controller records child
lane links under the current checkpoint. For S1, compare against its approved
input: add no new `## Active resume checkpoint` heading, preserve all historical
headings, and require exactly one current-checkpoint link on the live board.
“Current” means that explicit link and matching Control revision/authorization,
not counting old headings that still say Active. Historical checkpoints remain
unchanged. If board and Control disagree,
stop dispatch/landing and have Controller reconcile to confirmed authorization,
not whichever file is newest. [G0,G7]

Only Controller applies Control/board deltas in its coordination workspace,
under `10-control-board`. Workers submit suggested text out of band, never
patch those paths. Each update verifies prior file hash/revision to detect
unexpected writes; mismatches block, not last-writer-wins. Controller snapshots
these documents into a delivery candidate through its one train. Concurrent
heartbeats cannot mutate frozen review inputs. No automatic commit or merge
follows an accepted ledger transition. [G0,G2,G3,G5,G8]

After an authorized LANDED result, pause dispatch and next-train admission.
Controller reconciles actual landed commit/tree and accepted bundle, then
under `10-control-board` updates the current Control record and live board as
one logical transaction with checked prior hashes. Record resulting Control
revision, matching board revision, train terminal state, custody/release proof
and next authorized gate. A partial update, mismatch or uncertain custody takes
`LANDED -> BLOCKED` with landed=true and pending CLOSED; retain all unreleased
grants and admit no next train. After verified reconciliation, Controller
explicitly records `BLOCKED -> CLOSED` (or `LANDED -> CLOSED` if no failure),
with release proof. There is no automatic resume or pre-LANDED terminal outcome
for this landed train. Never rewrite immutable candidate snapshots or review receipts to
look current. New coordination-only bookkeeping requires its own authorized
gate handling; any changed reviewed policy/candidate needs a new freeze and
applicable review. Only after synchronization and custody checks may the train
close and later authorized dispatch resume.

## 10. S1 execution and Gateflow sequence [G0–G8]

1. After this plan receives its separately authorized review/acceptance,
   Controller issues exact fresh S1 handoffs and reserves ownership. I writes
   only its three files; Controller writes only its three. No PA59 lane.
2. Produce one coherent protocol and templates, populate board with actual
   known state, preserve Control history, label old conflicting routing prose
   non-authoritative, and record filled S1 fixtures/transcripts/limitations.
   All six paths are delivered together; no partial protocol can claim safety.
3. Controller integrates through the train, freezes the complete candidate and
   runs document/scope checks. One P review-pair activity concurrently dispatches
   fresh peer-isolated A/B on the identical canonical bundle, with next-unit
   planning paused and both sealed receipts required before either read.
   Verify overlapping launches, double-receipt-before-read and rejection of
   missing/leaked/serial substitutions and a third reviewer. Failed or
   contaminated pairs require fresh A/B, never B-only retry. No extra lane.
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
| V1 / G0,G2,G8 | Read-only Git commands above; compare tracked files to actual HEAD | Original/fix HEAD difference explained; only plan and fix report changed; pre-existing `.codex` preserved and excluded |
| V2 / G0–G8 | Strict UTF-8 decode; inspect sections 1–13, requirement table and all keyed decisions | Well-formed UTF-8/LF, all required subjects and goal mappings present; proposals not execution claims |
| V3 / G2,G8 | Parse exact paths in section 3 and inspect action/owner columns | Six unique closed implementation paths, three per writer; current-turn allowlist is plan plus fix report only |
| V4 / G0–G8 | Inspect V5–V12, residual table and completion format | Every goal has an acceptance scenario/check, every residual has classification/owner/destination, no implied later-gate authority |
| V5 / G2,G8 | `g diff --check -- docs/gateflow/parallel-development-v1-plan.md`; strict canonical/raw check below for plan and fix report | No whitespace errors; canonical LF UTF-8 SHA256/bytes/lines reported separately from raw representation; no self-digest embedded in artifact |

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
    canonical = content.replace(b'\r\n', b'\n')
    assert b'\r' not in canonical, name
    import hashlib
    print(name, 'canonical-sha256', hashlib.sha256(canonical).hexdigest(),
          'canonical-bytes', len(canonical), 'lines', canonical.count(b'\n'),
          'raw-sha256', hashlib.sha256(content).hexdigest(), 'raw-bytes', len(content))
PY
```

Use the same inline check for V5 with the tuple replaced by this plan and fix
report. It prints representation and canonical identity, not acceptance by
itself. In S1 compare each canonical digest/mode/operation to the independently
frozen expected manifest; missing entries or mismatches fail, not regenerate
the expected manifest from the candidate under test. Resolve committed source
with `g ls-tree "$S1_INPUT" -- <path>` and `g cat-file blob <blob-id>` and apply
the same strict text rule. Compare raw Control representation to its approved
input's newline convention; preserve CRLF history. Require LF for newly
authored files; a review checkout may materialize CRLF only with disclosed raw
receipt and exact canonical match. Missing manifest, bare CR, BOM, changed
final newline, whitespace/content or mode drift cannot pass as EOL conversion.

New/untracked paths must also be inspected and hashed; a tracked diff alone is
not a scope proof. Preserve existing Control encoding/newline convention and
bounded content edits rather than normalizing the historical file. Manually
resolve each local Markdown link/heading in the new documents; examples and
future paths must be labeled, not asserted to exist. Do not fetch remote links.

| ID / keys | Future acceptance assertion / documentary scenario |
| --- | --- |
| V6 / G0,G2,G8 | Changed-path union is exactly the six paths, ownership matches the matrix; no unrelated bytes, executable/helper additions or hidden tracked/untracked inputs; all new local document links resolve |
| V7 / G0,G1,G2,G7 | Filled samples admit I+P+A; deny second I/P/A, reused/stale worktree or branch, overlapping paths, missing manifest/input/owner/stop, and PA59 before closeout; child planning adds no current heading |
| V8 / G2,G3 | Filled pair transcript has concurrent dispatch/overlapping lifetimes on identical canonical bundle, planning paused, A sealed first, B sealed before either read; deny missing receipt, hash mismatch, leaked status/log, unavailable sealing, serial substitute, third reviewer or mutation; failed pair requires fresh A/B |
| V9 / G4 | Second native suite, even in another container, is queued; reused XML/shared database/overlap is rejected; owner/host/time/source/toolchain/report manifest required; no documentation check claims runtime coverage |
| V10 / G0,G5 | Filled ordered/atomic lock and closed-state graph samples deny inversion, lease theft, second train and unlisted edges; cover INPUT_CHECKED rejection, submitter withdrawal, Controller cancellation, base/identity invalidation and integration/validation failure with disjoint terminal outcomes; pre-LANDED BLOCKED retains custody then takes only its pending terminal edge, never resumes; LANDED synchronization failure holds BLOCKED then explicitly returns to CLOSED only after matched board/Control and release proof; terminal locks never auto-release, old train/attempt IDs never re-enter or get reused, and any retry waits for reconciliation and allocates both new IDs; only Controller-authorized writes |
| V11 / G6 | Filled t=0/10m/20m transcripts distinguish valid receipt from process-alive/UNKNOWN; at 20m BLOCKED/escalation precedes optional final retry; no automatic resume/release; reject incapable long-command runner before dispatch |
| V12 / G0–G8 | S1 receipt records concrete expected/actual document outcomes and references; same canonical diff for A/B; final-byte checks; input-relative S1 diff adds no Active resume checkpoint heading, all historical headings unchanged, live board links exactly one current Control checkpoint and revision; reject stale/unavailable routing; PA59 blocked until closeout |

### Filled fixtures, transcripts and limits

S1 must place completed, explicitly **illustrative/non-live** fixtures in the
existing board/handoff templates and copy their evaluated transcripts into
the existing S1 receipt (no additional path). Blank forms remain available for
future use, but placeholders or a checklist saying “reviewed/pass” do not count
as completed evidence. Use this reproducible synthetic identity fixture:
snapshot path `sample.txt`, mode `100644`, exact UTF-8 bytes `abc` (no final
newline), length `3`, canonical SHA256
`ba7816bf8f01cfea414140de5dae2223b00361a396177a9cb410ff61f20015ad`.
Construct its section-5 manifest/bundle and record actual calculated full
digests in S1; never present synthetic IDs as repository commits or real runs.

Each transcript includes fixture ID, full initial board/handoff/manifest,
event time, actor/request, expected decision, actual **tabletop** decision,
resulting state, clause reference and pass/fail. At minimum fill these cases:

| Fixture | Concrete input/events | Expected documentary decision |
| --- | --- | --- |
| F7-capacity | At 2026-12-31T12:00:00Z synthetic I1/P1/Audit1 own `/fixture/i1`, `/fixture/p1`, `/fixture/a1` and unique `codex/fixture-*` branches; request I2, P2 and Audit2 separately | Admit initial three; DENY each second slot. Close P1 before reserving pair R1; DENY planning while R1 is active and DENY reviewer C, including an attempt via Audit1 |
| F7-intake | Reuse I1's path or branch for new attempt I2; stale input identity; omit manifest, owner or stop independently; overlap I1's owned path | DENY RUNNING for each variant; new empty path alone cannot cure stale branch/input |
| F8-pair | R1 reserves P; A starts 12:01:00Z and B starts 12:01:01Z on same full calculated bundle hash; sealed A receipt 12:03:00Z, sealed B receipt 12:04:00Z, release/first body reads 12:04:01Z | Accept documentary concurrency and double-receipt barrier; a 12:03:01Z read request is DENIED while A remains sealed |
| F8-negative | Independently remove B receipt, change one hash, send A verdict to status/log, remove sealing capability, start B only after A exits, or add reviewer C | Reject/block each variant; leaked/failed pair R1 cannot reuse A in R2; require two new isolated invocations and fresh pair/attempt identities |
| F5-identity | Compare `abc` to `abc`; separately compare exact bytes `a\r\nb\r\n` to `a\nb\n`; mutate latter to `a\nb \n`, omit manifest, or use lone CR/BOM | Equal canonical bytes pass only with recorded raw differences; whitespace mutation/missing manifest/lone CR/BOM fail. Committed blob source and snapshot source remain explicitly distinguished |
| F9-native | Native owner N1 holds host lock; N2 requests another container, then offers N1's XML | QUEUE N2; reject reused/shared evidence. Record no actual suite ran |
| F10-train / locks | T1/a1 requests 20 then 10 or expires a lease; T2/a2 queues while T1 retains grants | DENY inversion, lease theft, partial grants and second train admission; only Controller reconciliation plus explicit reverse-order release clears custody |
| F10-train / rejection | R1/r1 enters INPUT_CHECKED with current identities but scope outside allowlist; after REJECTED, try RESERVED or CLOSED and release by status alone | INPUT_CHECKED -> REJECTED; DENY either outgoing edge and automatic release; retain any custody until Controller proves safe release |
| F10-train / withdrawal | W1/w1 submitter withdraws from RESERVED before any stop; C1/c1 instead receives Controller cancellation from ACCEPTED before landing | W1 -> WITHDRAWN, C1 -> CANCELLED, never synonyms; terminal status keeps grants until safe release; DENY withdrawal/cancellation of a confirmed landed train |
| F10-train / superseded | S1/s1 base moves in VALIDATING; same observation also reports a validation failure; a later submitter withdrawal arrives | VALIDATING -> BLOCKED (pending SUPERSEDED by precedence), retains grants; passing probe or withdrawal cannot resume/change disposition; verified custody reconciliation -> SUPERSEDED |
| F10-train / failed | E1/e1 integration conflicts with base unchanged; E2/e2 required validation fails with all identities current | Each -> BLOCKED (pending FAILED), no ACCEPTED/resume despite later passing probe; verified custody reconciliation -> FAILED, never REJECTED or SUPERSEDED |
| F10-train / uncertain | U1/u1 loses process/custody certainty in RESERVED, without another classified cause; probe succeeds but no Controller custody proof yet | RESERVED -> BLOCKED (pending CANCELLED); stays BLOCKED despite probe/timeout, then explicit reconciliation -> CANCELLED; no old-attempt restart |
| F10-train / retry | For each unsuccessful terminal above, request retry before custody closure, reuse old train ID or old attempt ID, then request fresh N1/n1 after proven closure | DENY premature admission and either ID reuse; allow new QUEUED identity only after closure, linked predecessor and freshly checked inputs/reviews/evidence; no terminal-to-QUEUED or terminal-to-CLOSED edge |
| F10-train / landed | L1/l1 lands with matching board/Control; L2/l2 lands but board is stale or custody uncertain | L1: LANDED -> CLOSED only with sync/release proof. L2: LANDED -> BLOCKED (landed=true, pending CLOSED); DENY automatic release, next train, FAILED/cancellation and QUEUED/resume; Controller records matched revisions and custody/release proof, then BLOCKED -> CLOSED under same IDs |
| F10-train / late confirmation | L3/l3 is BLOCKED while an authorized in-flight landing is uncertain; confirmation supplies actual landed commit/tree but board remains stale | Stay BLOCKED, set landed=true/pending CLOSED, never finalize pre-LANDED terminal; after section 9 checks Controller records BLOCKED -> CLOSED, no retry or invented rollback |
| F11-receipts | t=0 12:00 receipt; none at 12:10; one probe returns process-alive only or times out; none at 12:20 | UNCERTAIN at 12:10; BLOCKED/escalated at 12:20 before optional one retry; even retry success retains BLOCKED/locks pending Controller reconciliation |
| F11-success | Alternate branch: valid same-attempt receipt at 12:10:20Z after first probe; separate long-command runner unable to yield session control | Receipt resets cadence without claiming task success; incapable runner denied before native dispatch |
| F12-authority | Preserve all input historical Active headings; add no heading; board points once to current checkpoint/revision. Try second current link, added Active heading, stale revision, old provider paragraph or unavailable route | First sample passes; each variant blocks. Current routing must match handoff and invocation, not historical prose |

These fixtures verify written decision logic, completeness and internal
consistency only. They do **not** prove runtime isolation/access control,
Controller-only filesystem writes, actual concurrent invocation, reliable
heartbeat emission or host-wide serialization. Before real dispatch,
Controller and operator must separately verify fresh worktrees/branches and
inputs, allowed writers and host custody, current provider availability,
concurrent runner capability, sealed access-scoped destinations and withheld
logs, and long-command receipt capability where relevant. Record evidence
references and owner/time in handoff; unavailable or uncertain prerequisite
means BLOCKED, never a waiver based on tabletop success. No new runtime test,
validator, process or service is authorized by this documentary acceptance.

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
| Reviewer/provider availability, concurrency and access-scoped sealing/log-withholding; future dispatch prerequisites | Controller / dispatch operator | Verify current checkpoint/handoff routing and actual capabilities before each pair; block missing/mismatched/unavailable routes, sealing or concurrency; fresh pair after failure |
| Long-command heartbeat emission and host/writer isolation cannot be proved by tabletop; future dispatch prerequisites | Controller / runner operator / DB Operations | Verify nonblocking session receipt capability and exclusive custody at actual dispatch; fail closed if unavailable; never infer enforcement from S1 documents |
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
two-file bounded-fix write boundary and future six-path allowlist; checks actually run and
their limitations; classified residuals; and explicit no-stage/no-commit/
no-push/no-review/no-implementation/no-external-action statement. Do not claim
S1 scenarios, runtime suites, A/B review or hosted CI were executed. [G0–G8]

Later S1 receipt must record: work unit/gate/attempt and author/provider/model;
approved input identities and manifest hash; exact changed paths and resulting
hashes; scenario V6–V12 expected/actual outcomes; commands/exits and evidence
ownership; review bundle identity, launch/overlap evidence, both sealed receipt
identities and release/read ordering (only after the barrier, actual conclusions);
filled fixture outcomes distinguished from runtime preconditions; current
routing and live/snapshot board/Control revisions; lock/train history including
terminal/re-entry and post-LANDED synchronization; unresolved findings with
owner/destination; and explicit stop/next gate. SHA256 of the receipt itself is
reported externally to avoid self-reference. Only Controller can accept it or
advance Control. This artifact ends at bounded plan-fix submission.
