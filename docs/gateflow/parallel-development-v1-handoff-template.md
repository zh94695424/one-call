# Parallel development v1 handoff and receipt forms

## Use and authority

Copy these forms only into a separately authorized destination. This file is
not a live ledger, dispatch or review request. The
[protocol](../operations/parallel-development-v1.md) is normative; the
[Controller board template](parallel-development-v1-lane-board-template.md)
supplies ledger forms. Resolve the current checkpoint using the
[live board](parallel-development-v1-lane-board.md) and
[Control](project-execution-control.md). Empty required fields prevent RUNNING.
All examples below are **illustrative, non-live tabletop data**; sample paths,
IDs, times, receipts and decisions are not executions or Git objects.

## Input and manifest form

```text
task_label / work_unit / gate / attempt: <required>
owner / role / provider / exact model (or explicitly unexposed): <required>
Controller / current routing record / matching handoff: <required>
issued_utc / stop / deadline_utc: <required>
coordination_workspace / board_id / board_revision: <required>
authority: <live in coordination workspace; immutable-snapshot otherwise>
source_live_revision / Control_checkpoint_anchor: <required>
Control_commit / blob / canonical_SHA256: <required>
input_commit / input_tree / product_baseline_if_different: <full IDs>
absolute_worktree / unique_codex_branch / freshness_evidence: <required>
clean_tracked_state / declared_private_untracked_exclusions: <required>
exact_write_allowlist / canonical_allowlist_SHA256: <required>
immutable_input_manifest / SHA256 / complete_snapshot_destination: <required>
base_head_tree_or_explicit_uncommitted_candidate: <required>
bundle_descriptor / canonical_bundle_SHA256: <required when frozen for review>
binary_capable_diff / raw_SHA256: <required when supplied>
representation_receipts / evidence_goal_plan_digests: <required>
ordered_lock_grants / evidence_owner / output_destination: <required>
validation_commands / required_receipt / escalation_owner: <required>
worker_ack_utc / acknowledged_original_manifest_SHA256: <required before RUNNING>
```

Canonical JSON uses sorted keys, `ensure_ascii=False`, separators `(',', ':')`,
UTF-8 without BOM and one final LF; path-sort entries. No self-hash. This
copyable skeleton is intentionally incomplete, not a valid frozen manifest:

```json
{"files":[{"canonical_length":"<required>","canonical_sha256":"<required>","mode":"<required>","operation":"<required>","path":"<required>","source_blob":"<committed only>","source_commit":"<committed only>","source_snapshot":"<uncommitted only>"}],"gate":"<required>","input_commit":"<required>","input_tree":"<required>","write_allowlist":["<exact paths>"]}
```

Use committed blob bytes, not checkout bytes. For uncommitted entries replace
commit/blob fields with immutable snapshot identity and include complete bytes;
deleted paths explicitly record absence. Non-text bytes remain exact. Raw
representation receipts stay separate from canonical identity.

## Lane and prerequisite form

```text
lane_id / slot (I|P|AUDIT) / owner: <required>
lane_state / attempt / predecessor: <required>
worktree / branch / input_manifest_SHA256 / exact_paths: <required>
stop / deadline / last_receipt_utc / next_due_utc: <required>
locks / train_id_or_explicit_none / evidence_destination: <required>
blocker_or_none / escalation_owner: <required>
prerequisites (each: owner, UTC, evidence, PASS|BLOCKED):
  fresh managed worktree/branch, clean inputs and allowed writers: <required>
  exact current Control/board/handoff/provider agreement: <required>
  concurrent isolated A/B execution capability (review only): <required>
  writer-only sealed destinations; no peer/early Controller reads: <required>
  stdout/stderr/status/log/conclusion withholding: <required>
  exclusive host-native custody (native only): <required>
  nonblocking long-command session and ten-minute receipt capability: <required>
worker_ack / Controller_recorded_transition / UTC: <required>
```

Lane transitions are PROPOSED -> RESERVED -> RUNNING -> SUBMITTED -> VERIFIED
-> CLOSED. BLOCKED/STOPPED cannot directly resume. ABANDONED retains custody
until verified termination. No field here authorizes a worker to edit the board.

## Review pair and sealed receipt forms

```text
pair_id / attempt / P_lane / planning_paused: <required>
authorized_review_gate / current_routes / operator: <required>
canonical_bundle_SHA256 / manifest_SHA256 / diff_raw_SHA256: <same for A and B>
immutable_candidate_and_goal_plan_evidence_locations: <required>
A: fresh_context / worktree / branch / instance / owner / route: <required>
B: fresh_context / worktree / branch / instance / owner / route: <required>
A_destination / ACL_evidence / peer_denied / Controller_body_withheld: <required>
B_destination / ACL_evidence / peer_denied / Controller_body_withheld: <required>
stdout_stderr_status_logs_withheld_evidence: <required>
A_launch_ack_utc / A_end_utc: <required>
B_launch_ack_utc / B_end_utc / overlap_evidence: <required>
A_sealed_receipt_id / SHA256 / submission_utc / bundle_id: <metadata only>
B_sealed_receipt_id / SHA256 / submission_utc / bundle_id: <metadata only>
both_receipts_valid_and_present_utc / Controller_verifier: <required>
release_utc / first_A_body_read_utc / first_B_body_read_utc: <after barrier>
conclusions / adjudication: <fill ONLY after release; not status/log metadata>
failed_pair / fresh_pair_and_attempt / no_old_receipt_reuse: <if needed>
```

Each reviewer independently seals its own complete result and returns only
non-conclusion metadata before the double barrier. Absent demonstrable access
scoping or log suppression, block before dispatch. A-only success never permits
B-only retry. No serial substitute, third reviewer or candidate mutation.

## Evidence, train and completion forms

```text
evidence_owner / lane / attempt / command / start_utc / end_utc / exit: <required>
input_commit_tree_content / toolchain_dependencies / raw_paths_SHA256: <required>
native_only: host / exclusive_80_lock / image_container / server_version_num
native_only: setup_migration_run_capture_cleanup_interval / custody_proof
documentary_or_runtime / reuse_basis / invalidation_reason: <required>

train_id / attempt_id / predecessor_ids / candidate_base_head_tree: <required>
review_bundle / receipts / target_base / exact_paths / ordered_resources: <required>
train_state / landed (true|false) / pending_disposition (none|SUPERSEDED|FAILED|CANCELLED|CLOSED): <required>
blocked_origin / cause / evidence / transition_utc / Controller: <if BLOCKED>
grants_retained / process_custody / reverse_release_proof: <required>
landed_commit_tree / matching_Control_and_board_revisions: <if landed>
next_admission_authorized / new_retry_ids_or_none: <required>

completion: original_input_manifest_SHA256 / resulting_tree_or_file_manifest
completion: exact_changed_paths / canonical_and_raw_hashes / mode / diff_SHA256
completion: commands_exits / evidence_owner_hashes / V6_V12_expected_actual
completion: findings_owner_destination / limitations / stopped_utc / next_gate
completion: no_stage_commit_push_review_external_action / Controller_intake_pending
receipt_self_SHA256: <report externally, never embed in its own hashed bytes>
```

## Ten-minute worker receipt form

```text
receipt_utc / lane / attempt / frozen_input_manifest_SHA256: <required>
lane_state / last_milestone / current_operation: <required>
owned_process_session_run_or_explicit_none / blocker_or_none: <required>
locks / evidence_destination / next_receipt_due_utc / stop_deadline: <required>
```

The foreground worker must retain control while a long command runs in its
owned nonblocking session. One bounded snapshot at a boundary is enough; no
new polling service. At t=10 without a valid receipt mark coordination
UNCERTAIN and allow one <=30s read-only probe. At t=20 first BLOCKED/escalate,
then at most one delayed <=30s retry for reconciliation. A process-alive result
is not a receipt; a late success does not release or resume. See protocol for
exact trigger precedence and train custody.

## Filled canonical fixture F5

**Non-live:** `sample.txt`, mode `100644`, exact bytes `abc`, no final LF,
length 3, SHA256 `ba7816bf8f01cfea414140de5dae2223b00361a396177a9cb410ff61f20015ad`.
The following JSON lines each include one final LF when hashed:

```json
{"files":[{"canonical_length":3,"canonical_sha256":"ba7816bf8f01cfea414140de5dae2223b00361a396177a9cb410ff61f20015ad","mode":"100644","operation":"add","path":"sample.txt","source_snapshot":"fixture-abc"}]}
```

Manifest SHA256: `9e1abef1b909d640125544838f70cc3b49dfd05dbb9bf887c54ca709af51aa6a`.

```json
{"base":"illustrative-empty","candidate":"illustrative-abc","evidence":[],"files":[{"canonical_length":3,"canonical_sha256":"ba7816bf8f01cfea414140de5dae2223b00361a396177a9cb410ff61f20015ad","mode":"100644","operation":"add","path":"sample.txt","source_snapshot":"fixture-abc"}],"goal":"illustrative-G2-G3","manifest_sha256":"9e1abef1b909d640125544838f70cc3b49dfd05dbb9bf887c54ca709af51aa6a","plan":"illustrative-section-5","scope":["sample.txt"]}
```

Bundle SHA256: `010cb26f241a22237ca9ff77b77aa85ad41ab874e6eeeaedae566b08989644d6`.
The explicit illustrative-empty/abc and goal/plan labels are synthetic snapshot
references, not commits or real review inputs. No diff is supplied for this
toy bundle. A real bundle must bind actual goal/plan/evidence digests and any
supplied diff. Both illustrative reviewers below use this identical bundle.

| Representation fixture | Actual calculated result | Decision |
| --- | --- | --- |
| `abc` vs `abc` | Both canonical length 3 and SHA256 above | PASS equality |
| Exact `a\r\nb\r\n` vs `a\nb\n` | Raw lengths 6/4; raw SHA256 `58055bdcc73787eb88c78d36f0b4939e9c5dc1c3ad17e25cc85a6833cf1a0cab` / `911169ddaaf146aff539f58c26c489af3b892dff0fe283c1c264c65ae5aa59a2`; canonical both latter digest | PASS only with raw disclosure |
| Exact `a\nb \n` | Canonical SHA256 `f380530adbc3b297ef5207d822f4f9830c19c59101c669aa137b7a19ba7f88e5` | DENY whitespace mutation |
| Missing manifest; lone CR; BOM; mode change; changed final newline | Distinct invalid input or identity | DENY each, not EOL equivalence |

## Filled fixtures F7-F9

### Shared transcript context and required row fields

Every F7-F12 row, including each independent negative variant, binds context
`CTX-F5`: immutable `example-board/r7` snapshot of `example-live/r7`, Controller
`example-C`, matching Control/r7 (`example-control/r7/current`, also called
`example-current Control/r7`), handoff `example-handoff/r7`, and the complete
[F5 descriptor](#filled-canonical-fixture-f5): base `illustrative-empty`, candidate
`illustrative-abc`, goal `illustrative-G2-G3`, plan `illustrative-section-5`,
scope `sample.txt`, source `fixture-abc`, mode `100644`, length 3, content SHA256
`ba7816bf8f01cfea414140de5dae2223b00361a396177a9cb410ff61f20015ad`, manifest
SHA256 `9e1abef1b909d640125544838f70cc3b49dfd05dbb9bf887c54ca709af51aa6a`,
bundle SHA256 `010cb26f241a22237ca9ff77b77aa85ad41ab874e6eeeaedae566b08989644d6`.
These labels are synthetic, not a second live board or a real frozen handoff.
The F7 planner's `next-plan.md` is a disjoint proposed output, not part of the
F5 review bundle; AUDIT is read-only. Existing row identities are unchanged.

Each row explicitly supplies context/event/actor, expected decision, actual
**tabletop** decision (`PASS` for allowed behavior, `DENY` for refused behavior),
resulting lane/train state, normative clause and independent check pass/fail.
`PASS` in the check column means the actual decision matches the expectation,
including expected denials; it is not gate acceptance or runtime success.
Unless the row gives finer times, initial setup is 2026-12-31T12:00:00Z,
request/decision is 12:01:00Z, and subsequent reconciliation is 12:02:00Z.
F7 starts I/P/AUDIT RUNNING after valid admission; F8 starts its fresh review
pair RESERVED only after `example-P/a1` CLOSED, then RUNNING at launch; F9
starts N1 RUNNING/N2 unadmitted; F11 starts I RUNNING; F12 is read-only with
unchanged lane states. F10 initial train states are stated per row below;
all train requests are made by the named submitter to Controller `example-C`,
which alone records transitions. Unchanged fields inherit CTX-F5; each listed
mutation changes only that field. Separate variants reset to the initial
snapshot and never borrow a previous variant's outcome.


Every row is an evaluated **non-live** decision example, not a dispatch log.
All sample UTC times are on 2026-12-31. `example-*` denotes synthetic IDs.

| Fixture | Filled input / observation | Expected and evaluated decision | Initial context / event / actor | Clause reference | Actual tabletop decision | Resulting state | Check pass/fail |
| --- | --- | --- | --- | --- | --- | --- | --- |
| F7 capacity | Controller example-C; board example-board/r7 immutable-snapshot of example-live/r7; Control example-control/r7/current; I example-I/a1, owner Implementer, RUNNING, `/example/I1`, `codex/example-I1`, sample bundle, output `sample.txt`, stop submission/deadline 12:30Z; P example-P/a1 planner, `/example/P1`, `codex/example-P1`, output `next-plan.md`; AUDIT example-A/a1 `/example/A1`, `codex/example-A1`, read-only, no outputs; all acknowledge at 12:00Z, due 12:10Z, no locks/train/blockers, evidence owner self | ADMIT one I+P+AUDIT; synthetic disjoint files only, no real S1 grant | CTX-F5; example-I/P/A submit; example-C admits/closes; default times unless specified | [Protocol: lane-admission-and-lifecycle](../operations/parallel-development-v1.md#lane-admission-and-lifecycle) | PASS admission | I/P/AUDIT RUNNING; example-P/a1 CLOSED before example-R1/ra1 RESERVED | PASS (expected decision/state matched) |
| F7 negatives | Add second I, second P or second AUDIT; reused worktree/branch; stale input; overlapping `sample.txt`; omit manifest, input, owner or stop; dispatch PA59 | DENY every independent mutation; no capacity release by timeout; no new current heading for child planning | CTX-F5; Invalid submitter requests; example-C denies; default times unless specified | [Protocol: lane-admission-and-lifecycle](../operations/parallel-development-v1.md#lane-admission-and-lifecycle) | DENY each invalid admission | Existing lanes unchanged; invalid attempt not RUNNING; quarantine/new attempt required | PASS (expected decision/state matched) |
| F8 success | Pair example-R1/ra1 occupies P; planning paused; isolated `/example/RA1` and `/example/RB1`, `codex/example-RA1`/`codex/example-RB1`; synthetic routes match Control; operator example-O declares ACL and log withholding checked 11:59Z; both use F5 bundle; A launches 12:00:00Z, B 12:00:02Z before either ends; A receipt example-seal-A at 12:03:00Z, B example-seal-B at 12:04:00Z, each binds bundle and own body; first read/release 12:04:01Z | PASS documentary overlap [12:00:02,12:03:00] and double barrier; deny 12:03:01Z read; no real ACL or receipt hash is asserted | CTX-F5; example-O/A/B; use explicit launch/seal/read times; default times unless specified | [Protocol: concurrent-review-and-sealed-intake](../operations/parallel-development-v1.md#concurrent-review-and-sealed-intake) | PASS overlap/barrier; DENY early read | example-R1/ra1 RUNNING -> SUBMITTED after both seals; remains SUBMITTED at read, not accepted | PASS (expected decision/state matched) |
| F8 failures | Independently remove B receipt; mutate B bundle digest; leak A verdict via stdout/status/log; lack sealing ACL; B launches after A ends; add reviewer C; mutate candidate after freeze | DENY every variant; example-R1 cannot supply any result to fresh example-R2/ra2; two fresh A/B contexts required, never B-only retry | CTX-F5; example-O/A/B variants; example-C blocks; default times unless specified | [Protocol: concurrent-review-and-sealed-intake](../operations/parallel-development-v1.md#concurrent-review-and-sealed-intake) | DENY each invalid pair | example-R1/ra1 BLOCKED; no acceptance; fresh example-R2/ra2 only after reconciliation | PASS (expected decision/state matched) |
| F9 native | example-N1/n1 owns host example-WSL and lock 80 from 12:00Z through setup/migration/run/capture/cleanup; source F5 snapshot, toolchain example-JDK/Maven, image example-PG, server version illustrative 160000, command illustrative-native, raw report destination `/example/N1/reports`; example-N2 requests second container at 12:01Z and offers N1 XML | QUEUE N2; DENY shared/stale XML, shared DB and overlap; require actual source/toolchain/times/exit/raw report hashes before acceptance; none executed | CTX-F5; example-N2 requests at 12:01Z; example-C queues; default times unless specified | [Protocol: host-wide-native-custody](../operations/parallel-development-v1.md#host-wide-native-custody) | DENY overlap/reused evidence; PASS queue | example-N1/n1 RUNNING, lock80 retained; example-N2 unadmitted/queued | PASS (expected decision/state matched) |

### F8 illustrative sealed receipt identities after release

These are calculated toy bodies, disclosed only in the illustrative
12:04:01Z post-barrier record, not real reviewer submissions. Canonicalize each
object with the same JSON rules (including final LF):

```json
{"bundle_sha256":"010cb26f241a22237ca9ff77b77aa85ad41ab874e6eeeaedae566b08989644d6","conclusion":"illustrative-pass","pair_id":"example-R1","reviewer":"A"}
{"bundle_sha256":"010cb26f241a22237ca9ff77b77aa85ad41ab874e6eeeaedae566b08989644d6","conclusion":"illustrative-pass","pair_id":"example-R1","reviewer":"B"}
```

`example-seal-A` SHA256 is
`fa66e8fffa036fe086f4a160ffeab098414ea30c33635ef5c086fff5a07f8d29`;
`example-seal-B` SHA256 is
`e5a924b39e77edeb49d1550c2e7b52092ab829cfd6565f6be9c58decfe12403d`.
Before release only identity/digest/time/bundle metadata is available in the
fixture. Toy `illustrative-pass` conclusions establish no actual review result
or operational sealing. A differing digest/body or bundle fails intake.

## Filled F10 train branches

All examples start with fresh synthetic IDs and current identities unless
explicitly changed; retained grants are example locks 10/20, initially acquired
atomically ascending. No real grant, landing, commit or release is asserted.

| Branch | Filled events | Expected and evaluated outcome | Initial context / event / actor | Clause reference | Actual tabletop decision | Resulting state | Check pass/fail |
| --- | --- | --- | --- | --- | --- | --- | --- |
| 1 locks | example-T1/t1 requests 20 then 10; separate lease expiry; example-T2/t2 tries admission while T1 retains grants | DENY inversion, expiry theft, partial grants and second admission; Controller must reconcile then release 20 before 10 | CTX-F5; T1 initially RESERVED; T2 initially QUEUED; default times unless specified | [Protocol: ordered-cooperative-locks](../operations/parallel-development-v1.md#ordered-cooperative-locks) | DENY inversion/theft/partial/second grant | example-T1/t1 RESERVED retains grants; example-T2/t2 QUEUED | PASS (expected decision/state matched) |
| 2 rejection | example-R1/r1 INPUT_CHECKED; current bundle but out-of-allowlist file | REJECTED, landed=false, pending=none; DENY outgoing RESERVED/CLOSED and status-only release; custody still owed | CTX-F5; R1 initially INPUT_CHECKED; default times unless specified | [Protocol: closed-train-model](../operations/parallel-development-v1.md#closed-train-model) | PASS rejection; DENY outgoing edge/release | example-R1/r1 INPUT_CHECKED -> REJECTED; landed=false, pending=none; custody retained | PASS (expected decision/state matched) |
| 3 withdrawal/cancellation | example-W1/w1 RESERVED, submitter withdraws first; example-C1/c1 ACCEPTED, Controller cancels; example-C2/c2 clean post-ACCEPTED landing error confirmed not landed, no drift/validation failure | WITHDRAWN vs CANCELLED vs CANCELLED respectively, landed=false; retain custody until explicit proof/release; no withdrawal/cancellation once landed | CTX-F5; W1 initially RESERVED; C1/C2 initially ACCEPTED; default times unless specified | [Protocol: closed-train-model](../operations/parallel-development-v1.md#closed-train-model) | PASS distinct terminal decisions; DENY after landing | example-W1/w1 WITHDRAWN; example-C1/c1 and example-C2/c2 CANCELLED; landed=false; custody retained | PASS (expected decision/state matched) |
| 4 superseded | example-S1/s1 VALIDATING, base moves and validation fails in same observation, later submitter withdraws | BLOCKED, landed=false, origin VALIDATING, pending SUPERSEDED; drift wins; passed probe/withdrawal cannot resume/overwrite; reconcile -> SUPERSEDED | CTX-F5; S1 initially VALIDATING; later withdrawal before reconciliation; default times unless specified | [Protocol: closed-train-model](../operations/parallel-development-v1.md#closed-train-model) | PASS supersession; DENY resume/relabel | example-S1/s1 VALIDATING -> BLOCKED(pending SUPERSEDED, landed=false) -> SUPERSEDED after proof | PASS (expected decision/state matched) |
| 5 failed | example-E1/e1 INTEGRATING conflicts with current base; example-E2/e2 VALIDATING fails required validation with identities current | Each BLOCKED, landed=false, pending FAILED; later successful probe cannot accept/resume; custody proof -> FAILED, not REJECTED/SUPERSEDED | CTX-F5; E1 initially INTEGRATING; E2 initially VALIDATING; default times unless specified | [Protocol: closed-train-model](../operations/parallel-development-v1.md#closed-train-model) | PASS failure; DENY resume/relabel | example-E1/e1 INTEGRATING and example-E2/e2 VALIDATING -> BLOCKED(pending FAILED, landed=false) -> FAILED after proof | PASS (expected decision/state matched) |
| 6 uncertain | example-U1/u1 RESERVED loses custody certainty, no other trigger; process-alive probe succeeds | BLOCKED, landed=false, pending CANCELLED; stay blocked until Controller custody proof -> CANCELLED; timeout/probe does not release | CTX-F5; U1 initially RESERVED; probe before reconciliation; default times unless specified | [Protocol: closed-train-model](../operations/parallel-development-v1.md#closed-train-model) | PASS safety stop; DENY probe resume | example-U1/u1 RESERVED -> BLOCKED(pending CANCELLED, landed=false) -> CANCELLED after proof | PASS (expected decision/state matched) |
| 7 retry | For R1/W1/C1/C2/S1/E1/E2/U1 request retry before release, then reuse old train ID or attempt ID, then fresh example-N3/n3 linked to reconciled predecessor | DENY early admission and either reused ID; permit new QUEUED only after closure and fresh inputs/reviews/evidence; never terminal -> QUEUED/CLOSED | CTX-F5; Named predecessors request retries; example-C adjudicates; default times unless specified | [Protocol: closed-train-model](../operations/parallel-development-v1.md#closed-train-model) | DENY early/reused IDs; PASS fresh admission after proof | Predecessors terminal/custody retained until proof; example-N3/n3 newly QUEUED only after release | PASS (expected decision/state matched) |
| 8 landed | example-L1/l1 LANDED, matching Control/board and release proof; example-L2/l2 LANDED but board stale/custody uncertain | L1 -> CLOSED; L2 -> BLOCKED, landed=true, pending CLOSED; deny next train, release by timer, FAILED/CANCELLED/QUEUED; Controller synchronizes example-Control/r9 and example-board/r9, proves custody/releases -> CLOSED, same L2/l2 | CTX-F5; L1/L2 initially LANDED; Controller syncs example-Control/r9 and example-board/r9; default times unless specified | [Protocol: failure-recovery-and-post-landing-synchronization](../operations/parallel-development-v1.md#failure-recovery-and-post-landing-synchronization) | PASS same-ID closure; DENY next train/automatic release | example-L1/l1 LANDED -> CLOSED; example-L2/l2 LANDED -> BLOCKED(landed=true,pending CLOSED) -> CLOSED after r9 sync/proof | PASS (expected decision/state matched) |
| 9 late confirmation | example-L3/l3 BLOCKED origin ACCEPTED, authorized landing uncertain, initially landed=false/pending CANCELLED; actual commit/tree confirmation arrives while board stale | Stay BLOCKED, set landed=true/pending CLOSED; never pre-landing terminal; Controller matches revisions/custody/release -> CLOSED under L3/l3, no retry or rollback fiction | CTX-F5; L3 initially BLOCKED, origin ACCEPTED; Controller receives confirmation; default times unless specified | [Protocol: failure-recovery-and-post-landing-synchronization](../operations/parallel-development-v1.md#failure-recovery-and-post-landing-synchronization) | PASS late-confirmed same-ID closure; DENY retry/rollback | example-L3/l3 BLOCKED(landed=false,pending CANCELLED) -> BLOCKED(landed=true,pending CLOSED) -> CLOSED after proof | PASS (expected decision/state matched) |

## Filled F11-F12 transcripts

| Fixture | Filled transcript | Expected and evaluated outcome | Initial context / event / actor | Clause reference | Actual tabletop decision | Resulting state | Check pass/fail |
| --- | --- | --- | --- | --- | --- | --- | --- |
| F11 missing | 12:00Z valid example-I/a1 receipt binds F5 bundle, RUNNING, milestone freeze, operation documentation, no child, no locks, evidence `/example/I1`, due 12:10Z, stop 12:30Z; 12:10Z none; one probe 12:10:00-12:10:20 returns process-alive only (alternate timeout/UNKNOWN); 12:20:00 still none | 12:10 UNCERTAIN; first 12:20:00 BLOCKED/escalate to Controller/operator, then optional retry 12:20:01-12:20:21; even success cannot resume/release; no third probe | CTX-F5; example-I/example-C/operator; explicit row times; default times unless specified | [Protocol: receipts-and-bounded-uncertainty](../operations/parallel-development-v1.md#receipts-and-bounded-uncertainty) | PASS timed block/escalation; DENY resume/release | example-I/a1 RUNNING with coordination UNCERTAIN at 12:10 -> BLOCKED at 12:20 before optional retry | PASS (expected decision/state matched) |
| F11 success | Independent branch: valid example-I/a1 receipt at 12:10:20Z before t=20, same manifest, milestone draft, operation docs, no child/locks/blocker, evidence `/example/I1`, due 12:20:20Z, stop 12:30Z | Reset cadence, not task success; a receipt at/after BLOCKED is reconciliation only | CTX-F5; example-I emits 12:10:20Z; example-C validates; default times unless specified | [Protocol: receipts-and-bounded-uncertainty](../operations/parallel-development-v1.md#receipts-and-bounded-uncertainty) | PASS cadence reset; DENY late resume | example-I/a1 remains RUNNING, due 12:20:20; alternate already-BLOCKED lane stays BLOCKED | PASS (expected decision/state matched) |
| F11 long command | example-native-session retains worker control; separate incapable runner blocks foreground worker | Capable design must be demonstrated before actual native dispatch; DENY incapable runner before launch; no daemon or tight waits | CTX-F5; example-native-session operator requests at 12:01Z; default times unless specified | [Protocol: receipts-and-bounded-uncertainty](../operations/parallel-development-v1.md#receipts-and-bounded-uncertainty) | DENY incapable/unproven native launch | No native RUNNING transition; documentation lane unchanged; no lock grant | PASS (expected decision/state matched) |
| F12 authority | Immutable example-board/r7 points once to example-current Control/r7 and matching route; existing historical headings preserved and no Active heading added | PASS; independently DENY second current link, new Active heading, stale revision, historical provider selection or unavailable route; stop until Controller reconciles | CTX-F5; example-C checks authority at 12:01Z; live observation separately snapshot-scoped; default times unless specified | [Protocol: authority-and-boundary](../operations/parallel-development-v1.md#authority-and-boundary) | PASS matching authority; DENY each mutation | Positive lane/train states unchanged; mutation blocks dispatch pending Controller reconciliation | PASS (expected decision/state matched) |

## Limits and destination

These examples establish documentary decisions only. No runtime isolation,
sealing, concurrent launch, heartbeat emission, native host custody or hosted
green is demonstrated. Actual prerequisite evidence must replace example
declarations before dispatch. Failures route to Controller and the named
workspace/dispatch/runner/DB operator; details and retained residual ownership
are in the [protocol](../operations/parallel-development-v1.md#documentary-validation-and-dispatch-prerequisites).
