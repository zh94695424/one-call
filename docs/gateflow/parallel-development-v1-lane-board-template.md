# Parallel development v1 — lane board template

> **Non-live template.** Copy the forms below into Controller's sole live
> board. Completed examples use synthetic identities and are documentary
> fixtures only; they are not repository commits, runners or real runs.
>
> Controller alone writes the live board and `project-execution-control.md`.
> Workers submit evidence out of band and never edit these files.

## 1. Header and authority

| Field | Required value |
| --- | --- |
| Board ID / revision | `<board-id>` / `<monotonic-revision>` |
| Authority | `live` or `immutable-snapshot` |
| Coordination workspace | `<absolute Controller-owned workspace>` |
| Control checkpoint heading/anchor | `<exactly one current heading and anchor>` |
| Control canonical Git blob / revision | `<full blob object ID and commit>` |
| Work unit / gate | `<work-unit>` / `<current Gateflow gate>` |
| Controller identity | `<named Controller>` |
| Last ten-minute heartbeat (UTC) | `<timestamp or explicit none>` |
| Next heartbeat due (UTC) | `<timestamp>` |
| Board contradiction / blocker | `<none or explicit fail-closed state>` |

Every snapshot records its source live-board revision, Control revision and
`authority=immutable-snapshot`; it never becomes a competing live ledger.
Missing mandatory fields prohibit `RUNNING`. If board and Control disagree,
dispatch and train admission stop until Controller reconciles both.

## 2. Lane ledger

One P activity is either one planner or one frozen-diff review pair containing
concurrent Reviewer A and Reviewer B. The pair adds no lane or third reviewer.
At most one I, one P activity and one read-only A audit may run.

| Field | Required value |
| --- | --- |
| Lane ID / slot | `<lane-id>` / `I`, `P` or `AUDIT` |
| Owner / provider / model | `<named owner>` / `<verified route>` |
| State | `PROPOSED`, `RESERVED`, `RUNNING`, `SUBMITTED`, `VERIFIED`, `CLOSED`, `BLOCKED`, `STOPPED` or `ABANDONED` |
| Worktree / branch | `<fresh absolute worktree>` / `<unique codex/ branch>` |
| Frozen input | `<full commit/tree plus canonical manifest bundle ID>` |
| Owned output paths | `<exact disjoint allowlist>` |
| Stop / deadline (UTC) | `<explicit stop condition and deadline>` |
| Last / next ten-minute receipt | `<UTC timestamp>` / `<UTC timestamp>` |
| Locks / evidence owner | `<ordered lock names>` / `<owner>` |
| Blocker / escalation owner | `<none or exact blocker and recipient>` |

Allowed lane transitions are Controller-recorded:
`PROPOSED -> RESERVED -> RUNNING -> SUBMITTED -> VERIFIED -> CLOSED`.
Any active state may enter `BLOCKED` or `STOPPED`; neither resumes directly.
`ABANDONED` retains evidence until process/resource custody is verified.
No timeout or missed heartbeat releases capacity or a lock.

For a review pair, one P row records both fresh isolated invocations, both
launch times proving overlap, both sealed receipt identities, release time and
first body-read time. No conclusion is readable until both receipts exist.

## 3. Ordered lock ledger

| Order | Lock | Protected resource |
| --- | --- | --- |
| 10 | `10-control-board` | Control, board and capacity/lock ledger; Controller only |
| 20 | `20-merge-train` | One integration/reconciliation candidate |
| 30 | `30-pom` | Maven POM/build descriptors |
| 40 | `40-ci` | CI workflows, helpers and contracts |
| 50 | `50-migration` | Migration/schema contracts |
| 60 | `60-openapi` | OpenAPI/public contracts |
| 70 | `70-global-count` | Global inventories/count assertions |
| 80 | `80-native-postgresql-wsl` | Host-wide native PostgreSQL suite/evidence |

Requests are complete and atomic, acquired in ascending order and released in
reverse order. No read-to-write upgrade. Controller releases only after proven
process/resource custody; state change, timeout, silence and passed probes are
not release proof. Record owner/attempt, paths, grant time, waiting reason,
release proof and evidence location. Worker runs release high-order native
locks before a Controller train reserves its lower-order set.

## 4. Train state model

Train and lane vocabularies are separate fields: use `train_state` here and
`lane_state` in section 2. The closed 14-state train vocabulary is
`QUEUED`, `INPUT_CHECKED`, `RESERVED`, `INTEGRATING`, `VALIDATING`, `ACCEPTED`,
`LANDED`, `BLOCKED`, `CLOSED`, `REJECTED`, `WITHDRAWN`, `FAILED`, `CANCELLED`,
`SUPERSEDED`. Only `CLOSED`, `REJECTED`, `WITHDRAWN`, `FAILED`, `CANCELLED`
and `SUPERSEDED` are terminal. `BLOCKED` is non-terminal and retains custody.

Normal path:
`QUEUED -> INPUT_CHECKED -> RESERVED -> INTEGRATING -> VALIDATING -> ACCEPTED
-> LANDED -> CLOSED`.

| Field | Required value |
| --- | --- |
| Train / attempt ID | `<unique immutable IDs>` |
| Predecessor | `<none or terminal predecessor train/attempt IDs>` |
| Train state | `<one of the 14 states>` |
| Landed flag | `true` or `false`; once true remains true |
| Pending disposition | `<only while BLOCKED: SUPERSEDED, FAILED, CANCELLED or CLOSED>` |
| Candidate/input identity | `<commit/tree/canonical bundle and exact paths>` |
| Required locks / state | `<ordered set and grant status>` |
| Evidence / decision | `<A/B receipts, review, validation, Controller acceptance>` |
| Custody / release proof | `<exact process/resource reconciliation>` |

Exhaustive exceptional rules:

- Pre-LANDED base/identity invalidation enters `BLOCKED` with pending
  `SUPERSEDED`; integration/validation failure enters `BLOCKED` with pending
  `FAILED`.
- `INPUT_CHECKED` permission/A-B/scope rejection goes directly to `REJECTED`;
  submitter withdrawal directly to `WITHDRAWN`; Controller cancellation
  directly to `CANCELLED`; uncertainty/safety stop enters `BLOCKED` with
  pending `CANCELLED`. Earlier recorded stops take precedence and cannot be
  relabelled later.
- `BLOCKED`, `landed=false`, leaves only to its fixed pending terminal after
  Controller reconciles custody. No probe, timeout or status change resumes
  it. After terminal plus custody closure, retry gets both a new train ID and
  attempt ID and freshly checked inputs/reviews/evidence.
- `LANDED` synchronization/custody failure enters `BLOCKED`, `landed=true`,
  pending `CLOSED`. Only Controller-verified identity, board/Control match and
  release proof allow `BLOCKED -> CLOSED`; no unsuccessful terminal or
  automatic release applies to a landed train. Late landing confirmation uses
  the same recovery.

## 5. Filled illustrative transcripts

| Fixture | Synthetic input/events | Expected documentary decision |
| --- | --- | --- |
| F7-capacity | `I1/P1/Audit1` reserve `/fixture/i1`, `/fixture/p1`, `/fixture/a1`; deny R1 while P1 active; close P1; request second I2/P2/Audit2; reserve review pair `R1=A∥B` | Admit first I/P/A and R1 only after P1 closes; deny R1 as a second P activity, each second slot and reviewer C; planning remains paused while A and B overlap |
| F7-intake | Reuse a worktree/branch; omit frozen input, owner, stop or manifest; overlap a path | Deny `RUNNING`; quarantine; stale branch/path requires a new attempt |
| F8-pair | A launches 12:01:00Z, B 12:01:01Z on one bundle; sealed receipts 12:03:00Z and 12:04:00Z; first read 12:04:01Z | Admit concurrent pair; deny read before both receipts; deny serial substitute, mutation, leak, missing sealing or third reviewer; failure requires fresh A/B |
| F9-native | N1 owns `80-native-postgresql-wsl`; N2 requests another container or reuses N1 XML | Queue N2; reject shared/reused evidence; no runtime proof is claimed by this fixture |
| F10-locks/rejection | T1/a1 holds resources; R1/r1 fails `INPUT_CHECKED` scope then requests RESERVED/CLOSED or release by status | Deny inversion, theft, partial grants, terminal outgoing edge and automatic release; retain custody until explicit reconciliation |
| F10-withdrawal/cancellation | W1 withdraws in `RESERVED`; C1 is Controller-cancelled from `ACCEPTED` | Record `WITHDRAWN` versus `CANCELLED`; neither synonym applies; grants remain until safe release |
| F10-superseded/failed/uncertain | Base moves plus validation failure; separate clean validation failure; separate custody uncertainty | Enter `BLOCKED` with fixed pending SUPERSEDED / FAILED / CANCELLED by trigger precedence; a later withdrawal or passed probe cannot change it; reconcile then terminate |
| F10-retry | Request retry before custody closure or reuse old IDs | Deny premature admission and ID reuse; after closure allow linked new train and attempt IDs with fresh checks |
| F10-landed | L1 sync succeeds; L2 sync/custody uncertain; L3 is blocked during uncertain authorized landing | L1 `LANDED -> CLOSED`; L2 `LANDED -> BLOCKED(landed=true,pending CLOSED)`; L3 sets `landed=true` on confirmation, never pre-LANDED terminal; only explicit reconciliation reaches CLOSED under same IDs |
| F12-authority | Preserve all historical Active headings; add no new Active heading; live board links one Control anchor/revision; attempt second link, stale route or old provider prose | First sample passes; every variant blocks; only current checkpoint/handoff routing is authoritative |

These are tabletop checks only. Runtime isolation, sealed access, concurrent
runner capability, heartbeat emission and host-native custody must be verified
before real dispatch; uncertainty blocks.
