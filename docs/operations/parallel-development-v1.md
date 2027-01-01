# Parallel development v1 operating protocol

## Authority and boundary

This is the documentation-only implementation of the accepted
[plan](../gateflow/parallel-development-v1-plan.md). It supplies rules, not an
enforcement service, executable validator, new Gateflow gate or permission to
act externally. The [current Control checkpoint](../gateflow/project-execution-control.md#parallel-development-v1-s1-implementation-started)
and its matching handoff alone authorize this S1 attempt. Future dispatch must
resolve the then-current checkpoint, not treat this historical link as permanent.
The [live board](../gateflow/parallel-development-v1-lane-board.md),
[board template](../gateflow/parallel-development-v1-lane-board-template.md),
[handoff forms](../gateflow/parallel-development-v1-handoff-template.md) and
[S1 receipt](../gateflow/parallel-development-v1-s1-implementation.md) support it.

Controller alone edits Control, the live board and board template. Workers
send receipts or suggested deltas out of band. No worker patches those files.
The sole live board is in Controller's named coordination workspace; committed
or review copies are immutable snapshots even if their captured header says
`live`. Record `authority=immutable-snapshot`, source board revision, Control
revision/hash and checkpoint in the enclosing snapshot manifest. Never rewrite
a frozen snapshot to follow a moving live board.

Only one current-checkpoint link and matching Control revision on the live
board identify current authority. Preserve historical Active headings and
facts; S1 adds no `## Active resume checkpoint` heading. Do not count historical
headings to select authority. Disagreement between board, Control, handoff or
actual invocation blocks dispatch/landing until Controller reconciles it under
`10-control-board` with checked prior hashes. Newer timestamps are not authority.

At S1 input the authoritative routing record specifies GPT/high through
`codex-agent-run --provider gpt --sandbox workspace-write --no-persist` for
planning/implementation/fixes; Reviewer A uses
`claude-agent-run --provider ds`, official `deepseek-flash[1m]`; Reviewer B uses
`claude-agent-run --provider mimo26flash`. Heartbeat/liveness probes, if
dispatched, use a fresh read-only `claude-agent-run --provider ds` instance,
`--no-persist --permission-mode plan`. Verify availability and exact current
handoff match before dispatch. Historical provider paragraphs are not fallback
permission; missing/mismatched/unavailable routes block and go to the dispatch
operator. Do not expose credentials or fetch private inputs into evidence.

S1 is one coherent slice, not six independent implementation lanes. Its closed
path ownership is:

| Owner | Exact path |
| --- | --- |
| I | `docs/operations/parallel-development-v1.md` |
| I | `docs/gateflow/parallel-development-v1-handoff-template.md` |
| I | `docs/gateflow/parallel-development-v1-s1-implementation.md` |
| Controller | `docs/gateflow/parallel-development-v1-lane-board-template.md` |
| Controller | `docs/gateflow/parallel-development-v1-lane-board.md` |
| Controller | `docs/gateflow/project-execution-control.md` |

No glob, helper, validator, service, private input, product, test, CI, POM,
migration, OpenAPI or historical artifact change is implied. This implementation
attempt writes only the first three new paths. PA59 remains blocked until
Controller records governance closeout. No automatic staging, commit, push,
PR, merge, approval, reviewer request, review dispatch or external comment.

## Lane admission and lifecycle

| Slot | Capacity and work | Stop |
| --- | --- | --- |
| I | At most one implementation writer, exact disjoint paths | Submission, deadline, drift, collision or blocker |
| P | At most one activity: one next-unit planner OR one concurrent peer-isolated A/B review pair | Submission or failed prerequisite; planning paused throughout a pair |
| AUDIT | At most one read-only auditor; no repository writes or third review vote | Conclusion or budget |

Controller coordinates, not a second implementation writer. Both reviewers
belong to one P activity, but each has a fresh context/worktree/branch. Audit is
not Reviewer A and cannot replace or supplement either reviewer. P has no S1
file ownership. Future planning paths require a separate exact assignment.

Required board/handoff fields are board ID/revision; authority; coordination
workspace; one current Control checkpoint/anchor and canonical hash/revision;
work unit/gate; Controller; lane ID/slot/owner/provider/model; `lane_state`;
absolute worktree and unique `codex/` branch; full input commit/tree and
allowlist/manifest hashes; exact output paths and exclusions; stop/deadline;
last receipt and next ten-minute receipt; locks; evidence owner/destination;
train ID; blocker and escalation owner. Missing mandatory values prohibit
RUNNING. Unassigned/paused rows say so explicitly; templates use `<required>`,
never plausible invented IDs.

Controller records `PROPOSED -> RESERVED -> RUNNING -> SUBMITTED -> VERIFIED
-> CLOSED`. RESERVED requires capacity, disjoint ownership, fresh workspace,
immutable inputs, stop condition and needed grants. RUNNING requires worker
acknowledgment of the exact manifest. SUBMITTED ends worker write authority.
VERIFIED is independent receipt/hash/scope verification, not Gateflow approval.
CLOSED requires no outstanding process, evidence or lock custody.

Any active lane may enter BLOCKED or STOPPED; neither resumes directly.
Controller reconciles cause, input/artifact identity and permissions, then
issues a new reservation/attempt. ABANDONED preserves failed evidence and does
not release capacity before verified termination/custody. Silence, timeout,
lease expiry and a successful probe release nothing. Ownership transfer
requires stopped prior writer, verified receipt and a new Controller grant.

## Worktree and canonical freeze

1. Controller records authorized gate, full accepted input commit/tree,
   product baseline when different, exact paths and owner before launch.
2. Provision a fresh managed worktree and unique `codex/` branch per attempt.
   Never share another lane's checkout/index/reports/private `.codex` or reuse
   a failed attempt. Read-only checks verify absolute path, branch, HEAD/tree,
   tracked cleanliness and absence of undeclared untracked inputs. Declared
   runner-private outputs remain excluded from staging and review.
3. Resolve broken Windows Git metadata with explicit read-only administrative
   paths verified for that workspace, or escalate to workspace administration.
   Do not edit `.git`, config or attributes or assume another worktree's path.
4. Freeze input/ownership/validation/output/receipt fields from the handoff
   form, including UTC times and locks. Floating HEAD or a branch name alone
   is insufficient. Worker acknowledges the immutable manifest before work.
5. Return original manifest identity, resulting tree or complete file manifest,
   diff identity, changed paths, commands/exits, evidence hashes, findings and
   stop status. Controller recomputes independently before VERIFIED.

For committed inputs use full commit/tree, slash-separated repository path,
Git mode and blob ID; read content using `git cat-file blob <blob-id>`, not a
materialized checkout. Record raw blob SHA256 and length. Declared UTF-8 text
must decode strictly without BOM or lone CR. Canonicalization only replaces
CRLF with LF: no trimming, Unicode normalization or final-newline insertion.
Record canonical SHA256 and length separately. For uncommitted text, including
new files, freeze complete canonical snapshots and source snapshot identities;
record deletions as absence. Non-text is exact mode/bytes/length/SHA256 with no
newline conversion.

Serialize manifest and bundle descriptor as JSON, sorted keys,
`ensure_ascii=False`, separators `(',', ':')`, UTF-8 without BOM and exactly one
final LF. Sort file entries by case-preserved repository-relative slash path;
include operation, mode, source commit/blob or snapshot, canonical length and
SHA256. Bundle descriptor binds base/head/tree or explicit uncommitted candidate,
scope, manifest digest, complete ordered snapshots and evidence/goal/plan
digests. SHA256 of descriptor bytes identifies the bundle. No self-digest
inside the hashed object. Any supplied binary-capable diff is an immutable
view of those base/candidate snapshots with its own raw SHA256 bound in the
descriptor; never independently regenerate different diffs for A and B.

Per-checkout raw length/SHA256 and LF/CRLF classification are separate
representation receipts outside the bundle. Different representations pass
only with exact canonical equality and disclosed differences. Missing snapshot,
manifest or mode, BOM/lone CR, changed whitespace/final newline or other
canonical mismatch blocks intake. Preserve historical CRLF materializations;
new authored Markdown is LF. Runtime/binary evidence needs exact raw identity.

## Concurrent review and sealed intake

Controller freezes the complete candidate, including reviewed board/Control
snapshots, goal, plan, diff and owned evidence. Actual review is a separately
authorized later gate, not an S1 action. Before dispatch the operator must
prove fresh peer-isolated contexts/worktrees, identical bundle access, current
routes, concurrent invocation capability and separate writer-only sealed
destinations. Neither peer can read the other's destination; Controller may
observe existence/metadata but not receipt bodies until release. Withhold
stdout/stderr, logs, status summaries and other conclusion-bearing output from
both Controller and peer. Fresh contexts alone do not prove access isolation.

Launch both without waiting for either result. Record launch acknowledgments
and overlapping review lifetimes; serial reviews fail even if sealed. Pause
planning and candidate mutation. Require two valid same-bundle sealed receipt
identities with UTC submission times before any body/conclusion read. Record
release and first-read times later than both submissions; release both for
adjudication together. Metadata must not leak verdicts. A missing/failed receipt,
hash mismatch, unavailable sealing, leak, serial substitute, third reviewer or
contamination rejects the pair. Require two new independent invocations and a
fresh pair/attempt; no B-only retry, reused A, partial acceptance or majority.

Any candidate canonical content, mode, manifest or bound diff-byte change
invalidates review, including reviewed bookkeeping. Proven representation-only
CRLF/LF conversion is not canonical drift. Ongoing coordination belongs in the
live workspace, not frozen inputs. Later separate gate receipts cannot change
accepted policy bytes and require their own authorization. Runtime evidence
reuse does not excuse stale diff-review identity.

## Host-wide native custody

All native PostgreSQL suites on one shared WSL host, even focused suites in
different worktrees/databases/containers, require exclusive
`80-native-postgresql-wsl`. Reconcile known activity before grant; unknown or
uncooperative activity blocks acceptance. Suite-internal required concurrency
stays within the one owning suite. Lock spans setup, migrations, execution,
raw report capture and verified cleanup.

Record host, owner/lane/run, input/tree/content, toolchain/dependencies,
command, start/end/exit, PostgreSQL image/container and `server_version_num`,
raw reports and SHA256 manifest. Preserve fresh evidence in its owner worktree.
Never copy another lane's XML, target output, container state or credentials as
proof. Overlap, shared/stale reports or unknown process/provenance quarantines
affected evidence even if green. Safely stop only owned work; Controller/DB
Operations restore custody and an isolated baseline, then authorize a serial
rerun. Do not kill unknown processes or erase someone else's database.

S1 runs no native suite. For later authorized runtime work preserve focused/
adjacent impact validation and the final-candidate command in the
[CI validation policy](ci-validation-layering.md), including:

```sh
export CI_UNIT_STARTED_NS="$(date +%s%N)"
(cd backend && ./mvnw -B -ntp -Pcontainer-smoke clean verify)
```

This is a future command, not an instruction to run it for documentation.
Runtime reuse requires identical relevant source/tree/content, commands,
toolchain/dependencies and CI provenance. Product/test/CI/POM/helper/relevant
contract changes invalidate affected evidence. Preserve PA58 inventory
192/1652 and 77/1064 as historical, not new validation. No CI sharding redesign.

## Ordered cooperative locks

| Order/name | Resource |
| --- | --- |
| `10-control-board` | Controller-only board/Control, capacity and lock ledger |
| `20-merge-train` | Controller-only single integration/reconciliation candidate |
| `30-pom` | Maven POM/build descriptors |
| `40-ci` | CI workflows/helpers/contracts |
| `50-migration` | Migration SQL/schema contracts |
| `60-openapi` | Public OpenAPI/generated contracts |
| `70-global-count` | Global inventory assertions/declarations |
| `80-native-postgresql-wsl` | Host-wide native suite and evidence custody |

These are exclusive cooperative ledger grants, not OS/distributed mutexes or
file permissions. Controller alone grants/releases. Declare the full resource
set; grant atomically in ascending order or wait with no partial grant. Release
explicitly in reverse order with proof. No read-to-write upgrades: stop and
safely release, then request the full set. Record owner/attempt, paths/resources,
order, time, status, wait reason and release evidence. S1 uses Controller board
and train resources only; names do not authorize other resource writes.

Short `10-control-board` transactions end before long work. Workers never
acquire it or request it while holding other locks; receipts queue for
Controller, whose ledger update cannot wait on worker resources. Controller
train operations reserve their full ordered set atomically. Finish/release a
worker's high-order native run before low-order train reservation. No expired
heartbeat, terminal label or successful probe releases custody.

## Closed train model

`train_state` is distinct from `lane_state`. Each train has immutable train ID
and attempt ID, candidate/base/head/tree/bundle/paths/receipts/resources/target
base, `landed=false` initially, and explicit `pending_disposition=none` when not
blocked. BLOCKED records origin, cause/evidence and pending disposition.

| train_state | Terminal | Meaning |
| --- | --- | --- |
| QUEUED | no | New identity waits without occupying train slot |
| INPUT_CHECKED | no | Controller checks permissions, A/B/adjudication and scope |
| RESERVED | no | Checks pass; full ordered set and sole train slot granted |
| INTEGRATING | no | Separately authorized integration starts |
| VALIDATING | no | Integration completed; compare bytes/base and required evidence |
| ACCEPTED | no | Validation passes and current gate explicitly accepts; no landing permission |
| LANDED | no | Authorized landing confirmed by commit/tree; landed permanently true |
| BLOCKED | no | Quarantine retaining all unreleased grants; never auto-resumes |
| CLOSED | yes | Successful landed result with synchronization/custody/release proof |
| REJECTED | yes | Current-identity intake permission/A-B/scope rejection |
| WITHDRAWN | yes | Submitter withdraws pre-landing before higher-priority stop |
| FAILED | yes | Current-identity pre-landing integration/validation failure after reconciliation |
| CANCELLED | yes | Controller cancellation or reconciled uncertainty-only pre-landing stop |
| SUPERSEDED | yes | Pre-landing base/reviewed identity invalidation after reconciliation |

Normal edges: allocation (NEW is not a state) -> QUEUED -> INPUT_CHECKED ->
RESERVED -> INTEGRATING -> VALIDATING -> ACCEPTED -> LANDED -> CLOSED. A wait
preserves state. Define PRE = QUEUED, INPUT_CHECKED, RESERVED, INTEGRATING,
VALIDATING, ACCEPTED. The following exceptional edges have precedence over
normal progress; for simultaneous triggers use the first matching row:

| Source | Trigger | Destination / pending_disposition |
| --- | --- | --- |
| PRE | Base or relevant candidate/reviewed identity invalidated | BLOCKED / SUPERSEDED |
| INTEGRATING or VALIDATING | Integration error/conflict or required validation failure with identities current | BLOCKED / FAILED |
| INPUT_CHECKED | Permission, A/B/adjudication or scope rejection, identity current | REJECTED / none |
| PRE | Submitter withdrawal, no prior/higher-priority stop | WITHDRAWN / none |
| PRE | Explicit Controller cancellation, no prior/higher-priority stop | CANCELLED / none |
| PRE | Other safety stop or uncertain process/custody | BLOCKED / CANCELLED |
| BLOCKED, landed=false | Controller verifies stopped processes, evidence preserved, custody reconciled | Only fixed pending SUPERSEDED, FAILED or CANCELLED |
| LANDED | Sync, identity or custody fails/is uncertain | BLOCKED / CLOSED, landed=true |
| LANDED or BLOCKED, landed=true | Controller verifies synchronization, custody and release | CLOSED / none |

No other edges exist. A clean post-ACCEPTED landing failure with no actual
landing, no identity drift and no integration/validation failure defaults to
CANCELLED: Controller reconciles custody before closing it; uncertainty first
holds BLOCKED/pending CANCELLED. Never relabel it FAILED or pretend it landed.
For an uncertain in-flight authorized landing stay BLOCKED until resolved. A
confirmed actual commit/tree sets `landed=true`, `pending_disposition=CLOSED`
even if the origin was pre-landing; it cannot end in a pre-landing terminal.

Once pre-landing BLOCKED, pending disposition is fixed. Later withdrawal,
cancellation or a passing probe cannot overwrite it or resume active work.
Post-landing BLOCKED only recovers to CLOSED under the same IDs; it cannot
be FAILED, CANCELLED, SUPERSEDED, WITHDRAWN or REJECTED. Corrective product
work is a separately authorized new candidate, not an invented rollback.

Terminals have no outgoing edges, including to CLOSED. Direct REJECTED,
WITHDRAWN or CANCELLED may retain grants: no new train until Controller proves
safe process/resource custody and explicitly releases in reverse order.
BLOCKED always retains every unreleased grant. CLOSED requires release proof
at entry. Preserve candidate, receipts, cause and failed evidence; no force
push, reset, branch deletion or manufactured green. After unsuccessful terminal
AND verified custody closure, retry only with both new train ID and new attempt
ID linked to predecessor; recheck base/permissions/evidence, freeze anew, obtain
applicable review and rerun invalid evidence. Never reuse either old ID.

## Receipts and bounded uncertainty

Use UTC. Worker sends a start receipt and every ten minutes while active:
lane/attempt, frozen manifest, state, last milestone, current operation, owned
process/session/run ID if known, blocker, locks, evidence destination, next due
time and stop/deadline. Controller alone records board transitions.

Before any long native command the operator must demonstrate an existing
nonblocking runner session: launch once, retain owned session/process ID,
return control to the foreground worker so it can emit receipts while the child
runs. At boundaries take at most one bounded snapshot. No daemon, scheduler,
timer loop, tight log tail, repeated waits, remote polling or duplicate native
run. Output stays owner-scoped. If the runner blocks receipt emission, deny
native dispatch before launch; tabletop cannot establish this capability.

| Time from last valid receipt | Required action |
| --- | --- |
| t=0 | Record valid same-attempt receipt and next due t=10m |
| t=10m, no receipt | Mark coordination UNCERTAIN (not a new lane/train state); one read-only probe, at most 30s, bounded process/receipt/artifact metadata |
| First probe | Valid same-attempt receipt resets cadence; process-alive alone does not. Conclusive failure stops immediately. UNKNOWN/timeout permits at most one delayed retry, never before t=20m |
| t=20m, still two missed boundaries | First record lane BLOCKED and escalate; only then optional final retry, at most 30s, reconciliation only |
| After BLOCKED | Even a valid late receipt/probe success cannot resume or release; Controller reconciles and issues a new lane reservation/attempt |

A valid receipt before t=20 ends the missing-receipt episode; at/after blocking
it is reconciliation evidence only. No further retry this attempt. Preserve
reservations pending custody proof. Real task failure, collision, credential
leak or evidence overlap stops immediately, without waiting twenty minutes.
Receipts cannot extend explicit deadlines without Controller authorization.

## Failure recovery and post-landing synchronization

Controller stops conflicting writers, inventories/quarantines existing bytes
and reassigns disjoint paths only after safe custody. Input drift needs new
manifest/attempt and applicable re-review. Pair failures need two new reviewers.
Native overlap goes to Controller/DB Operations; route/sealing/runner failure
to dispatch operator; metadata/provisioning failure to workspace administration.
Lock inversion or unknown holder blocks new grants pending verified release.
Scope expansion needs renewed user/Controller goal/plan, not opportunistic S1
edits or PA59 work.

After actual authorized landing pause dispatch and next train. Under
`10-control-board`, Controller checks prior hashes and reconciles actual landed
commit/tree to accepted bundle, then updates Control and live board as one
logical transaction. Record matching Control/board revisions, current
checkpoint, terminal state, custody/release evidence and next authorized gate.
Partial updates or uncertainty mean LANDED -> BLOCKED, landed=true,
pending_disposition=CLOSED. Only completed synchronization and explicit release
allow BLOCKED -> CLOSED (or direct LANDED -> CLOSED when all succeeds).
Never rewrite immutable review snapshots to conceal the discrepancy.

## Documentary validation and dispatch prerequisites

S1 checks exact ownership/scope, UTF-8/LF for new files, unchanged historical
representations, local links/headings, canonical six-path identities and V6-V12
filled fixtures. Compare to independently frozen expected inputs, not an
expected manifest silently regenerated from the candidate. Canonical policy,
mode, manifest or bound diff changes require affected checks and a new freeze.
Input-relative headings must remain intact. Inspect untracked files explicitly;
tracked diff alone is insufficient. Report receipt self-hash externally.

Tabletop success proves written consistency only, not Controller-only filesystem
enforcement, runtime isolation/sealing, actual concurrency, reliable heartbeat
or exclusive host custody. Before real dispatch Controller/operator must record
owner/time/evidence for fresh workspaces/inputs, writers, routes, concurrency,
sealed access/log withholding, host custody and long-session receipts as
applicable. Missing or uncertain proof means BLOCKED, never a documentary waiver.

Controller separately authorizes intake, code review, slice acceptance,
aggregate deepreview, final documentation validation, ready-to-open-draft-PR,
publication, mandatory PR review, exact-head CI reconciliation, draft-PR-pass
and final closeout. Existing hosted CI is observed only at authorized
publication; local checks promise neither skip/reuse nor green status.

Residual owners/destinations remain: Controller/workspace operator for
cooperative enforcement and quarantine; workspace administration for Windows
metadata; runner operator for private-output exclusion and receipt capability;
Controller/dispatch operator for route/concurrency/sealing; Controller/DB
Operations for host custody and later native evidence; Controller for any
separately justified validator; CI Platform for separately scoped sharding.
Existing IVR/Security/Provider/Metering/Operations/Telephony/Media/Platform/
Product/Legal PA58 residuals remain at the
[PA58 closeout](../gateflow/pa58-ivr-call-event-ingestion-foundation-final-closeout.md),
without reassignment or closure by S1.
