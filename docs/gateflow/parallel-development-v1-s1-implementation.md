# Parallel development v1 S1 implementation receipt

## Fix 1 current disposition and scope

- Task: `parallel-v1-s1-fix1-gpt-20261231-2350`; gate: bounded S1 code fix 1 only.
- Frozen HEAD: `cd7d4ac21e47a9f66cafaeb38ce5447f4d1024b0`; tree:
  `0e8aee73449b5fc6e8ba338122cc7be0ea3fe505`; same assigned branch/workspace.
- Binding [Control adjudication](project-execution-control.md#parallel-development-v1-s1-code-review-split---bounded-code-fix-1-required)
  accepts A01-A08/B01-B02. This fix addresses only I-owned A05/B02 and A08;
  Controller-owned A01-A04/A06/A07/B01 are read-only inputs, not author fixes.
- Source board `parallel-v1-live` revision 4 has I1 CLOSED, P CLOSED, AUDIT
  CLOSED and the existing implementation train CLOSED, landed=true. This is
  an immutable observation, not an author lane reservation or state change.
  Sole current checkpoint and exact Control identity are in the F12 row and
  six-path snapshot table below; C1/C2/C3 sections remain historical evidence.
- Exact writes: handoff template, this receipt, and new
  [fix receipt](parallel-development-v1-s1-code-review-fix-1.md). Protocol is
  allowed but unchanged; no Controller, plan, review, product, test or CI edit.
- Read-only fix checks supersede historical C3 assertions only for the current
  fix output. No runtime proof, acceptance, fresh pair, re-review or next gate
  is claimed. Stop before re-review; PA59 remains blocked.

## Historical C1-C3 identity and disposition

- Original C1 task/attempt: `parallel-v1-s1-impl-gpt-20261231-2335`.
- C2 receipt-only continuation:
  `parallel-v1-s1-receipt-reconcile-gpt-20261231-2345`.
- C3 bounded receipt finalization:
  `parallel-v1-s1-receipt-finalize-gpt-20261231-2350`.
- Work unit: `parallel-development-v1`; gate: **S1 implementation only**.
- Author/provider: GPT through Codex, provider `gpt`, requested routing
  GPT/high. Exact runtime model identifier is not exposed in this session.
- Date: 2026-12-31. This is an implementation submission, not acceptance,
  review, dispatch, merge, publication, hosted CI or governance closeout.
- Original C1 frozen input: `3258b730511944542cde990bc59fc78679e6d6bd`;
  tree: `ae0a06fea3f6147d827b01090e63545af3ad6bcc`;
  branch: `codex/parallel-development-v1-s1-impl`.
- Workspace: `/mnt/c/Users/Administrator/.codex/worktrees/parallel-development-v1-s1-impl/codex-call`,
  the WSL representation of the Controller-assigned fresh Windows workspace.
- C2 continuation input HEAD: `63468553072db5280da2bf5ecbb880594bc5b2a2`;
  tree: `152bd3f9e72683cc8943d64f5a345587ce35793a`; same branch/workspace.
- C3 frozen Controller candidate: `5b5d7cff3eb1fbc279dbc0ab9f5fdd9fc32bd83c`;
  tree: `87e44340780162cdc09e0d094ba6155a3316d429`; same branch/workspace.
- C1 had three-path implementation ownership. C2 changed only this receipt;
  C3 may likewise change **only this receipt**. Original protocol and handoff
  bytes remain unchanged. The committed C2 receipt is preserved as provenance:
  SHA256 `f5d05594bd34800c5bec9091462f181de565a16485adf614b64103c3ce227a7e`,
  28569 bytes / 313 lines, blob `2e37a70137ea60547334f21f6ec1bbae035c8647`.
  No author-created Controller grant, lane transition or train is asserted.
- While C1 was active, Controller legally advanced its sole live board to
  revision 2: I1 `RUNNING`, handoff manifest SHA256
  `c906e314b7643d559c68fa31f0364b404a7e07803ab9b6605a196e83a5c0c9fb`.
  C1's revision-1 RESERVED observation is historical, not current authority.
  C2 reconciled that observation; both revisions are now historical. C3 observes
  Controller revision 3: I1 CLOSED, P review pair RESERVED and local
  implementation train CLOSED; it does not backfill or edit the live board.
- Stop: bounded S1 receipt finalization for Controller intake. No staging, commit,
  push, PR, reviewer dispatch/request, code review, merge, approval, external
  comment or later gate. PA59 remains blocked.

## Original C1 inputs and immutable provenance

Read the accepted [plan](parallel-development-v1-plan.md), its sections 3-13,
the [original S1 Control entry](project-execution-control.md#parallel-development-v1-s1-implementation-started),
the immediately preceding accepted-plan adjudication, authoritative routing
record, [board template](parallel-development-v1-lane-board-template.md) and
[board snapshot](parallel-development-v1-lane-board.md). The accepted-plan
checkpoint is `e657eb7ef60a5dab2cdc53bf55c7619dc87bc723`; Controller preparation
between that checkpoint and the frozen input adds its two boards and modifies
only Control. The earlier product merge baseline
`910196515acfe5c5559535c5679899d527febc49` is historical, not this input HEAD.

| Frozen input | Git mode / blob | Canonical LF SHA256 / bytes |
| --- | --- | --- |
| Plan | `100644` / `51b7508633e30941fc21eaf67300a0fa7d8a6095` | `784412ad5fa69018a4e7392ba4ecf1f0f4a2d1c17926b237a5ee8e8287572080` / 61334 |
| Board template | `100644` / `75e9e008898ff6204d0c77838595f711926f2c97` | `a82a96339e86098ec91e0ca5e84172a873e9d1fd676f673152519695d355983e` / 9206 |
| Board | `100644` / `ef4d434e67520db6a52f8420d85b1d9249fe772b` | `82ae0800f12ba87f34d0f507af53a011e9afd0440fe4de63ea9abede500e3504` / 4551 |
| Control | `100644` / `bb895baa3218556ecc6a5cc1bccb9c0e27c80539` | `498a8a01687ce0adce498cfa5adce2e3811de7605a9f49366cbd8f711db5ec7c` / 3955706 |

The original C1 inputs were CRLF-materialized, with raw SHA256/bytes below.
The revision-1 board identities are historical; C2 revision 2 is recorded next:

| Input | Raw SHA256 | Bytes |
| --- | --- | --- |
| Plan | `d86c46d2cb4c88de0c5e155f951b5041a17b10f1e32e1a8e5c6c295a47b28c13` | 62093 |
| Board template | `a82f235031cc10dd69d180413fe36a8c28ede6282a1f3106e7da25c31ead8e9e` | 9347 |
| Board | `21594d708d364a26fdb781baa60ef4a6837fecc7f615702bed9289700a945a54` | 4623 |
| Control | `3893f3fe620e51f8c076d3bb4ca310f01d547e2008932ab095667ea73409da66` | 3975855 |

Original canonical contents were compared with `git cat-file blob` output;
historical checkout bytes were not normalized or edited. The known `.codex`
private untracked input remains excluded and unread. No metadata repair.

Author-side reproducible input manifest SHA256:
`ce5b7b64e2f52244aa21e67caad63084d0f935559bcda86810331bf84d5b0503`.
This records supplied inputs, not a claim of a separately sealed Controller
review package. To reproduce, serialize with protocol canonical JSON rules:
top-level keys `files`, `gate`=`S1 implementation`, `input_commit`, `input_tree`,
`write_allowlist`; file entries path-sorted for the four table inputs, each
containing `canonical_length`, `canonical_sha256`, `mode`, `operation`=`input`,
`path`, `source_blob`, `source_commit` (the frozen input). Use the table lengths,
hashes and blobs. `write_allowlist` is the ordered JSON array below, whose
separately canonicalized SHA256 is
`732353953ccd741414d243d8013ff140de5348a4c9da6bc0ecfdf9dab7b162a0`:

```json
["docs/gateflow/parallel-development-v1-handoff-template.md","docs/gateflow/parallel-development-v1-s1-implementation.md","docs/operations/parallel-development-v1.md"]
```

## C2 historical authority and continuation boundary

The continuation HEAD differs from C1's input only at the Controller-owned
board. Its revision-2 Git blob is
`43356a1fb0735859d887507cdb14624ba2db436d`, mode `100644`. The supplied
Controller continuation and that board were C2's coordination evidence;
the C1 four-input manifest above remains historical and is not silently
regenerated or substituted for the Controller handoff manifest.

Revision 2 records `parallel-v1-live`, I1 `RUNNING`, the original initialization
commit, the handoff digest above, and worker launch/acknowledgment. Its recorded
heartbeat is `2026-12-31T15:03:55Z`, next due `2026-12-31T15:13:55Z`; these
are board evidence, not a newly observed heartbeat or renewed deadline.
Control's S1 entry reserves ownership and freezes the checkpoint before launch;
the later Controller board records launch. That historical reservation wording
did not override C2's then-current RUNNING lane state. That board cited one
checkpoint, `#parallel-development-v1-s1-implementation-started`, and
Control blob `bb895baa3218556ecc6a5cc1bccb9c0e27c80539`. C2 routing was
GPT/high via `codex-agent-run --provider gpt`; runtime model remains unexposed.
The C2 worker's board copy was an immutable observation of source live revision 2,
not a second live ledger. Controller alone may record subsequent transitions.

C2 preserves the accepted plan at canonical/raw SHA256
`784412ad5fa69018a4e7392ba4ecf1f0f4a2d1c17926b237a5ee8e8287572080` /
`d86c46d2cb4c88de0c5e155f951b5041a17b10f1e32e1a8e5c6c295a47b28c13`
(61334/62093 bytes, 759 lines). Control, board, board template, protocol and
handoff identities were checked at C2; C3 final identities supersede them below. No plan/fix/review,
Controller-owned, product, test, CI or private path is changed by C2.

## C3 historical authority and bounded finalization

The frozen C3 candidate includes Controller's integration of all three I files
at `280388bde7ac299f84ca30d835b061282a654927` and its subsequent Control/board
checkpoint. The [current implementation-return entry](project-execution-control.md#parallel-development-v1-s1-implementation-returned---independent-code-review-entry)
records that intake, local fast-forward integration and independent review as
Controller's next entry point. This task remains receipt finalization within
the same S1 implementation slice, not entry into that review gate.

Source live board `parallel-v1-live` revision 3 is committed as mode `100644`,
blob `82bd44e24ea31a6970e7872b84f0dd10c3589038`. It records I1 CLOSED with
worker exit and grants released; P RESERVED for Reviewer A `ds` and Reviewer B
`mimo26flash`, planning paused; AUDIT CLOSED. The local-only implementation
train `parallel-v1-s1-impl-train` / attempt 1 is CLOSED, `landed=true`, no
pending disposition, candidate `280388bde7ac299f84ca30d835b061282a654927`.
This is Controller-recorded local integration, not remote merge/publication or
review acceptance. Lock `10-control-board` is RELEASED; `20-merge-train` is FREE.

The board retains exactly one checkpoint anchor,
`#parallel-development-v1-s1-implementation-started`, and cites current Control
blob `ae6f7c393574a3f7224d2b184cb6e28eb25f6eaf`, canonical SHA256
`b4542eff398fca1dfc1eb77bb002eba988cc92acfdf413498bf51e25e68b644a`.
The later implementation-return entry supplies current disposition; historical
start/reservation wording does not reopen I1. Recorded heartbeat
`2026-12-31T15:14:49Z`, next due `2026-12-31T15:24:49Z`, is snapshot evidence,
not a new heartbeat or renewed dispatch deadline. This workspace observes the
source live ledger immutably; it is not another live authority. Reviewer routes
are reserved only, not launched or verified available by this task.

C3 preserves both original protocol/handoff bytes and the committed identity
of the prior receipt; only receipt text is finalized. Plan and all three
Controller inputs remain byte-for-byte unchanged. No new implementation,
review artifact, Controller manifest, grant or transition is created here.

## Fix 1 six-path delivery and immutable input snapshot

The six-path S1 delivery is separate from the additional fix receipt. I-owned
handoff/receipt rows reflect this fix; the protocol is unchanged. Controller
rows bind **only** frozen fix input `cd7d4ac21e47a9f66cafaeb38ce5447f4d1024b0`
(tree `0e8aee73449b5fc6e8ba338122cc7be0ea3fe505`), not future live ledger
contents. Board revision 4 and Control may later receive append-only gate
bookkeeping; such later hashes must be recorded at the later gate, not treated
as drift in this immutable input snapshot or silently backfilled here.
Canonical means UTF-8 with CRLF replaced by LF; raw means checkout bytes.
Receipt self-hash and the additional fix-receipt hash are reported externally
only after final bytes, avoiding recursive self-hashing.

| Exact path | Action / owner | Canonical SHA256 / bytes | Raw SHA256 / bytes |
| --- | --- | --- | --- |
| `docs/operations/parallel-development-v1.md` | unchanged/I | `d2f2acc28ae10175ff7c0216613da0c884791c00b21dcca439938427488d1a23` / 24211 | Same / 24211 |
| `docs/gateflow/parallel-development-v1-handoff-template.md` | fix 1 modified/I | `0363e3de414e48ad049582d37e2c49f8f4ac025dd5c1f32177315311156bc165` / 28407 | Same / 28407 |
| `docs/gateflow/parallel-development-v1-s1-implementation.md` | fix 1 modified/I | External completion report; no recursive self-hash | Same; bytes/lines external |
| `docs/gateflow/parallel-development-v1-lane-board-template.md` | fix-input snapshot/Controller; unchanged | `e736ab8e94279785577f9a9e93b0ab98da5ff3f0a432afce9f31e859ab33676f` / 9290 | `1f4a45de25ad3cb00e6623920a0afb52f22e75be0af1b9f2585bc366171bce59` / 9431 |
| `docs/gateflow/parallel-development-v1-lane-board.md` | revision 4 fix-input snapshot/Controller; unchanged | `2207a0588347c8e1fba8d3e0092fd641ef2978fd959b217b6757fdb453a1b7b4` / 6130 | `1c3c0ecc9ca7a16aaf891fd7ad06a59ff29f76517097af929567db14516ca3b6` / 6206 |
| `docs/gateflow/project-execution-control.md` | fix-input snapshot/Controller; unchanged | `b1514e3e3e3d7fd20c4593b30d8f25a2d04cbea019f6b7410474a7b60a16e321` / 3961605 | `82c054016444b499012502377f7a16c016c2d0e814e63da0eb9fe6a9f18dbcc0` / 3981844 |

The final review base/head/tree, binary-capable diff, canonical delivery bundle,
review launch/overlap evidence, actual sealed A/B receipt IDs/hashes, release
and first-read times, and conclusions are **not created by this receipt task**.
The supplied C3 commit is a Controller candidate, not a review bundle produced
here. Controller must include the finalized receipt when freezing the complete candidate at the
separately authorized review gate. The F5 bundle below is only a synthetic
identity test, never the delivery review identity. No implementation-author
freeze substitutes for Controller's independent scope/hash verification.

## C3 historical V6-V12 expected and actual documentary checks

“PASS” here means final-byte/documentary consistency, not operational proof.
Filled fixtures reproduce the plan's required decisions; no agents, suites,
leases, processes or host resources were exercised by those examples.

| Check | Expected | Actual documentary outcome |
| --- | --- | --- |
| V6 | Six-path aggregate, ownership preserved; C3 only receipt; valid local links; no unrelated bytes | PASS: C1 produced the three I outputs; Controller owns its three paths and advanced board revision 3. C3 changes only this receipt; original two I files, prior receipt provenance, plan and current Controller inputs preserved. Final canonical/raw identities and links checked; private `.codex` excluded |
| V7 | One I/P/A, fresh disjoint inputs; reject missing fields/reuse/extra lanes/PA59 | PASS documentary: protocol admission/lifecycle and filled F7 decisions agree; current Controller revision 3 records I1 CLOSED, P review pair RESERVED and AUDIT CLOSED; C1 RESERVED/C2 RUNNING observations are historical, not new admissions or author transitions |
| V8 | Same canonical bundle, overlapping A/B, two sealed submissions before read; reject leaks/mismatch/serial/reuse | PASS: F5 computed identity and F8 transcript yield the required ordering; forms require actual ACL/log evidence. No real review conducted |
| V9 | One host-native owner, queue second, reject borrowed evidence | PASS: F9 queues second container and rejects shared/stale reports/DB/overlap; native provenance form complete; no native execution |
| V10 | Closed 14-state train, disjoint triggers, retained custody, fresh retry IDs, post-landed recovery | PASS: protocol's 14 rows, explicit lane/train names, landed/pending fields, nine F10 branches and clean post-ACCEPTED cancellation agree; Controller records local implementation train CLOSED with landed=true and grants released; this author allocates no train |
| V11 | t=10 uncertainty/probe, t=20 BLOCKED before retry; valid receipt vs alive; nonblocking long command | PASS: F11 missing/success/incapable-runner branches and <=30s bounds explicit; no runner cadence claimed demonstrated |
| V12 | Historical headings unchanged; single current reference/revision and route; no later gate/PA59 | PASS documentary: Control unchanged by C3; historical headings preserved; source live board revision 3 cites S1-start once and matching current Control blob/SHA256. Implementation-return entry records intake and next gate; I1 CLOSED, P A=ds/B=mimo26flash RESERVED. Historical C1/C2 states do not override it. No live route availability, new heartbeat, review dispatch or author gate advance claimed |

## Evaluated F5 identity transcript

The [filled handoff fixture](parallel-development-v1-handoff-template.md#filled-canonical-fixture-f5)
contains exact canonical JSON objects and snapshot bytes for reproduction.
Python canonical JSON serialization and SHA256 calculation returned exit 0:

| Input | Expected / actual |
| --- | --- |
| `sample.txt`, mode 100644, exact `abc`, length 3, no final LF | SHA256 `ba7816bf8f01cfea414140de5dae2223b00361a396177a9cb410ff61f20015ad`; PASS |
| Path-sorted snapshot manifest | SHA256 `9e1abef1b909d640125544838f70cc3b49dfd05dbb9bf887c54ca709af51aa6a`; PASS |
| Complete illustrative bundle descriptor | SHA256 `010cb26f241a22237ca9ff77b77aa85ad41ab874e6eeeaedae566b08989644d6`; PASS; synthetic, not real commits |
| `a\r\nb\r\n` vs `a\nb\n` | Raw 6/4 bytes; SHA256 `58055bdcc73787eb88c78d36f0b4939e9c5dc1c3ad17e25cc85a6833cf1a0cab` / `911169ddaaf146aff539f58c26c489af3b892dff0fe283c1c264c65ae5aa59a2`; canonical both latter; PASS only with raw disclosure |
| `a\nb \n` | Canonical SHA256 `f380530adbc3b297ef5207d822f4f9830c19c59101c669aa137b7a19ba7f88e5`; DENY as expected |
| Omitted manifest, lone CR, BOM, changed mode/final newline | Each DENY as expected; not representation-only equivalence |

## Evaluated F7-F9 transcripts

Required schema and full initial identities: [CTX-F5](parallel-development-v1-handoff-template.md#shared-transcript-context-and-required-row-fields).
Each row inherits that immutable context and reset/default time rules, retaining
its exact original IDs, events and observations; per-row fields below are the
actual tabletop evaluation, not a dispatch or review acceptance.

These copy the completed handoff scenarios, not live events. All fixture times
are illustrative UTC on 2026-12-31; `example-*` IDs and `/example` worktrees
are synthetic. “Observed” means the written rule applied to the stated input.

| Fixture and filled inputs | Expected | Observed documentary result | Initial context / event / actor | Clause reference | Actual tabletop decision | Resulting state | Check pass/fail |
| --- | --- | --- | --- | --- | --- | --- | --- |
| F7: example-board/r7 and Control/r7, Controller example-C; example-I/a1 `/example/I1` `codex/example-I1` writes `sample.txt`; example-P/a1 `/example/P1` `codex/example-P1` writes `next-plan.md`; example-A/a1 `/example/A1` `codex/example-A1` read-only. All acknowledge 12:00Z, receipt due 12:10Z, stop 12:30Z, F5 bundle, own evidence, no locks/train/blockers | Admit one I+P+AUDIT | ADMIT; disjoint sample paths, no real ownership grant | CTX-F5; example-I/P/A submit; example-C admits/closes; default times unless specified | [Protocol: lane-admission-and-lifecycle](../operations/parallel-development-v1.md#lane-admission-and-lifecycle) | PASS admission | I/P/AUDIT RUNNING; example-P/a1 CLOSED before example-R1/ra1 RESERVED | PASS (expected decision/state matched) |
| F7 mutations: second I/P/A separately; reused worktree/branch; stale input; overlap `sample.txt`; missing manifest/input/owner/stop; PA59 | Deny each; child planning adds no current heading | DENY each independently; no timer release | CTX-F5; Invalid submitter requests; example-C denies; default times unless specified | [Protocol: lane-admission-and-lifecycle](../operations/parallel-development-v1.md#lane-admission-and-lifecycle) | DENY each invalid admission | Existing lanes unchanged; invalid attempt not RUNNING; quarantine/new attempt required | PASS (expected decision/state matched) |
| F8: example-R1/ra1, P planning paused, isolated `/example/RA1` and `/example/RB1` with distinct `codex/example-*` branches; operator example-O records illustrative ACL/log suppression at 11:59Z; same F5 bundle; A launch 12:00:00, B launch 12:00:02; A sealed example-seal-A 12:03:00, B sealed example-seal-B 12:04:00; release and first reads 12:04:01 | Both dispatched before result, overlap and double receipt before read | PASS [12:00:02,12:03:00] overlap, both seals before read; attempted 12:03:01 read DENIED; actual sealed receipt hashes absent because no review ran | CTX-F5; example-O/A/B; use explicit launch/seal/read times; default times unless specified | [Protocol: concurrent-review-and-sealed-intake](../operations/parallel-development-v1.md#concurrent-review-and-sealed-intake) | PASS overlap/barrier; DENY early read | example-R1/ra1 RUNNING -> SUBMITTED after both seals; remains SUBMITTED at read, not accepted | PASS (expected decision/state matched) |
| F8 negative variants: missing B, mismatched hash, A verdict in stdout/status/log, unavailable ACL/sealing, B starts after A exits, third C, post-freeze mutation | Reject/block; fresh pair, no reused A or B-only retry | DENY each; example-R2/ra2 requires both fresh contexts/receipts; no partial acceptance | CTX-F5; example-O/A/B variants; example-C blocks; default times unless specified | [Protocol: concurrent-review-and-sealed-intake](../operations/parallel-development-v1.md#concurrent-review-and-sealed-intake) | DENY each invalid pair | example-R1/ra1 BLOCKED; no acceptance; fresh example-R2/ra2 only after reconciliation | PASS (expected decision/state matched) |
| F9: example-N1/n1 owns example-WSL lock80 from 12:00 through cleanup, F5 source, example-JDK/Maven, example-PG/illustrative 160000, illustrative-native command, `/example/N1/reports`; N2 requests other container 12:01 and offers N1 XML | Queue N2; reject overlap/shared DB/reused reports | QUEUE/DENY; provenance requires actual command/times/exit and raw hashes before any runtime acceptance; no suite ran | CTX-F5; example-N2 requests at 12:01Z; example-C queues; default times unless specified | [Protocol: host-wide-native-custody](../operations/parallel-development-v1.md#host-wide-native-custody) | DENY overlap/reused evidence; PASS queue | example-N1/n1 RUNNING, lock80 retained; example-N2 unadmitted/queued | PASS (expected decision/state matched) |

F8's post-barrier toy receipt bodies are reproduced in the handoff template:
canonical JSON keys `bundle_sha256`, `conclusion`=`illustrative-pass`,
`pair_id`=`example-R1`, and `reviewer`=`A` or `B`, with the F5 bundle digest.
Calculated synthetic receipt SHA256s are
`fa66e8fffa036fe086f4a160ffeab098414ea30c33635ef5c086fff5a07f8d29` (A) and
`e5a924b39e77edeb49d1550c2e7b52092ab829cfd6565f6be9c58decfe12403d` (B).
These identities complete the illustrative double-receipt check; they are
not actual reviewer artifacts, and their conclusions are shown only in the
post-release portion of the example.

## Evaluated F10 nine-branch transcript

Synthetic grants 10/20, if held, require explicit Controller reverse release
20 then 10 after custody proof. All initial identities are current unless
the row says otherwise. No real train ID or lock is allocated by this receipt.

| Branch | Filled input and expected transition | Actual documentary result | Initial context / event / actor | Clause reference | Actual tabletop decision | Resulting state | Check pass/fail |
| --- | --- | --- | --- | --- | --- | --- | --- |
| 1 locks | example-T1/t1 requests 20 then 10; lease expires; example-T2/t2 requests slot before T1 custody closure | DENY inversion, partial grant, lease theft and second train; no release from silence | CTX-F5; T1 initially RESERVED; T2 initially QUEUED; default times unless specified | [Protocol: ordered-cooperative-locks](../operations/parallel-development-v1.md#ordered-cooperative-locks) | DENY inversion/theft/partial/second grant | example-T1/t1 RESERVED retains grants; example-T2/t2 QUEUED | PASS (expected decision/state matched) |
| 2 rejection | example-R1/r1 INPUT_CHECKED, current bundle, path outside allowlist -> REJECTED | REJECTED, landed=false, pending=none; DENY terminal -> RESERVED/CLOSED and status-only release; custody retained | CTX-F5; R1 initially INPUT_CHECKED; default times unless specified | [Protocol: closed-train-model](../operations/parallel-development-v1.md#closed-train-model) | PASS rejection; DENY outgoing edge/release | example-R1/r1 INPUT_CHECKED -> REJECTED; landed=false, pending=none; custody retained | PASS (expected decision/state matched) |
| 3 withdrawal/cancellation | example-W1/w1 RESERVED submitter withdraws -> WITHDRAWN; example-C1/c1 ACCEPTED Controller cancels -> CANCELLED; example-C2/c2 clean post-ACCEPTED landing fails, confirmed not landed/no drift/no validation failure -> CANCELLED | Three expected outcomes applied, distinct actors/triggers; custody retained until proof; DENY withdrawal/cancellation after confirmed landing | CTX-F5; W1 initially RESERVED; C1/C2 initially ACCEPTED; default times unless specified | [Protocol: closed-train-model](../operations/parallel-development-v1.md#closed-train-model) | PASS distinct terminal decisions; DENY after landing | example-W1/w1 WITHDRAWN; example-C1/c1 and example-C2/c2 CANCELLED; landed=false; custody retained | PASS (expected decision/state matched) |
| 4 superseded | example-S1/s1 VALIDATING base moves plus validation fails; later withdrawal | BLOCKED, landed=false, origin VALIDATING, pending SUPERSEDED; identity trigger wins; later withdrawal/passing probe cannot overwrite; custody proof -> SUPERSEDED | CTX-F5; S1 initially VALIDATING; later withdrawal before reconciliation; default times unless specified | [Protocol: closed-train-model](../operations/parallel-development-v1.md#closed-train-model) | PASS supersession; DENY resume/relabel | example-S1/s1 VALIDATING -> BLOCKED(pending SUPERSEDED, landed=false) -> SUPERSEDED after proof | PASS (expected decision/state matched) |
| 5 failed | example-E1/e1 INTEGRATING conflicts, base current; example-E2/e2 VALIDATING required check fails, identities current | Both BLOCKED, landed=false, pending FAILED; no resume after passed probe; proof -> FAILED, never REJECTED/SUPERSEDED | CTX-F5; E1 initially INTEGRATING; E2 initially VALIDATING; default times unless specified | [Protocol: closed-train-model](../operations/parallel-development-v1.md#closed-train-model) | PASS failure; DENY resume/relabel | example-E1/e1 INTEGRATING and example-E2/e2 VALIDATING -> BLOCKED(pending FAILED, landed=false) -> FAILED after proof | PASS (expected decision/state matched) |
| 6 uncertain | example-U1/u1 RESERVED uncertain process/custody; process-alive later | BLOCKED, landed=false, pending CANCELLED; stays blocked despite probe/timeout; reconciliation -> CANCELLED, no old attempt restart | CTX-F5; U1 initially RESERVED; probe before reconciliation; default times unless specified | [Protocol: closed-train-model](../operations/parallel-development-v1.md#closed-train-model) | PASS safety stop; DENY probe resume | example-U1/u1 RESERVED -> BLOCKED(pending CANCELLED, landed=false) -> CANCELLED after proof | PASS (expected decision/state matched) |
| 7 retry | Each unsuccessful predecessor above: retry before release, reuse old train ID or old attempt ID, then new example-N3/n3 after release | DENY premature/reused identities; admit new QUEUED only with predecessor link and fresh input/review/evidence checks; no terminal outgoing edge | CTX-F5; Named predecessors request retries; example-C adjudicates; default times unless specified | [Protocol: closed-train-model](../operations/parallel-development-v1.md#closed-train-model) | DENY early/reused IDs; PASS fresh admission after proof | Predecessors terminal/custody retained until proof; example-N3/n3 newly QUEUED only after release | PASS (expected decision/state matched) |
| 8 landed | example-L1/l1 LANDED with matching revisions/release; example-L2/l2 LANDED with stale board/uncertain custody, later matched example-Control/r9 and example-board/r9 plus release | L1 -> CLOSED; L2 -> BLOCKED, landed=true, pending CLOSED, then same-ID CLOSED; deny next train, automatic release, FAILED/CANCELLED/QUEUED | CTX-F5; L1/L2 initially LANDED; Controller syncs example-Control/r9 and example-board/r9; default times unless specified | [Protocol: failure-recovery-and-post-landing-synchronization](../operations/parallel-development-v1.md#failure-recovery-and-post-landing-synchronization) | PASS same-ID closure; DENY next train/automatic release | example-L1/l1 LANDED -> CLOSED; example-L2/l2 LANDED -> BLOCKED(landed=true,pending CLOSED) -> CLOSED after r9 sync/proof | PASS (expected decision/state matched) |
| 9 late confirmation | example-L3/l3 BLOCKED origin ACCEPTED, uncertain authorized landing, initially landed=false/pending CANCELLED; actual landed commit/tree confirmed while board stale | Remain BLOCKED, set landed=true/pending CLOSED; never pre-landing terminal; matched revisions and custody/release -> same-ID CLOSED, no retry/fictional rollback | CTX-F5; L3 initially BLOCKED, origin ACCEPTED; Controller receives confirmation; default times unless specified | [Protocol: failure-recovery-and-post-landing-synchronization](../operations/parallel-development-v1.md#failure-recovery-and-post-landing-synchronization) | PASS late-confirmed same-ID closure; DENY retry/rollback | example-L3/l3 BLOCKED(landed=false,pending CANCELLED) -> BLOCKED(landed=true,pending CLOSED) -> CLOSED after proof | PASS (expected decision/state matched) |

All 14 train states and six terminal flags are explicit in the protocol.
BLOCKED is non-terminal. Pre-landing pending disposition is fixed except
actual in-flight landing confirmation; post-landing recovery is only CLOSED.
Direct unsuccessful terminals do not release grants merely by being terminal.

## Evaluated F11-F12 transcripts

| Fixture | Filled input and expected action | Actual documentary result | Initial context / event / actor | Clause reference | Actual tabletop decision | Resulting state | Check pass/fail |
| --- | --- | --- | --- | --- | --- | --- | --- |
| F11 missing | 12:00Z example-I/a1 valid F5-bound receipt, RUNNING, freeze done, docs underway, no child/locks, evidence `/example/I1`, due 12:10, stop 12:30; no 12:10 receipt; probe 12:10:00-12:10:20 alive-only (alternate UNKNOWN/timeout); none by 12:20 | UNCERTAIN at 12:10, one <=30s probe; at 12:20:00 first BLOCKED/escalate, then optional retry 12:20:01-12:20:21 for reconciliation; even success retains custody; no third retry | CTX-F5; example-I/example-C/operator; explicit row times; default times unless specified | [Protocol: receipts-and-bounded-uncertainty](../operations/parallel-development-v1.md#receipts-and-bounded-uncertainty) | PASS timed block/escalation; DENY resume/release | example-I/a1 RUNNING with coordination UNCERTAIN at 12:10 -> BLOCKED at 12:20 before optional retry | PASS (expected decision/state matched) |
| F11 valid receipt | Independent branch: same-attempt receipt 12:10:20, same bundle, draft milestone, docs ongoing, no child/locks/blocker, own evidence, due 12:20:20, deadline 12:30 | Resets cadence, not task acceptance; at/after BLOCKED receipt cannot resume | CTX-F5; example-I emits 12:10:20Z; example-C validates; default times unless specified | [Protocol: receipts-and-bounded-uncertainty](../operations/parallel-development-v1.md#receipts-and-bounded-uncertainty) | PASS cadence reset; DENY late resume | example-I/a1 remains RUNNING, due 12:20:20; alternate already-BLOCKED lane stays BLOCKED | PASS (expected decision/state matched) |
| F11 long command | Proposed example-native-session returns foreground control; alternate runner blocks receipts | Demand real capability evidence before native dispatch; deny incapable runner, no daemon/tight polling; no actual capability demonstrated | CTX-F5; example-native-session operator requests at 12:01Z; default times unless specified | [Protocol: receipts-and-bounded-uncertainty](../operations/parallel-development-v1.md#receipts-and-bounded-uncertainty) | DENY incapable/unproven native launch | No native RUNNING transition; documentation lane unchanged; no lock grant | PASS (expected decision/state matched) |
| F12 authority | example-board/r7 has one current reference matching example-Control/r7 and route; preserve history; independently add second link/new Active heading, stale revision, historical provider route, unavailable route | Positive PASS; each mutation DENY, reconcile via Controller; PA59 remains blocked. Current fix-input source board `parallel-v1-live` revision 4 records I1 CLOSED, P review pair CLOSED and AUDIT CLOSED; its sole checkpoint is `#parallel-development-v1-s1-code-review-split---bounded-code-fix-1-required`, Control blob `7aa8f84f59ef1d97adc3d0a78657c2bb21c0dc1b`, canonical SHA256 `b1514e3e3e3d7fd20c4593b30d8f25a2d04cbea019f6b7410474a7b60a16e321`. These match the unchanged fix-input Controller bytes; C1/C2/C3 observations remain historical, not current authority | CTX-F5; example-C checks authority at 12:01Z; live observation separately snapshot-scoped; default times unless specified | [Protocol: authority-and-boundary](../operations/parallel-development-v1.md#authority-and-boundary) | PASS matching authority; DENY each mutation | Positive lane/train states unchanged; mutation blocks dispatch pending Controller reconciliation | PASS (expected decision/state matched) |

## Original C1 read-only command evidence

Evidence owner is this implementation author; terminal results are local
documentation evidence, not runtime suite reports. Read-only adapter used
after verifying metadata points at this worktree:

```sh
g() {
  GIT_OPTIONAL_LOCKS=0 git \
    --git-dir=/mnt/d/codex-call/.git/worktrees/codex-call2 \
    --work-tree="$PWD" "$@"
}
g rev-parse HEAD 'HEAD^{tree}' --abbrev-ref HEAD
g diff --name-status e657eb7ef60a5dab2cdc53bf55c7619dc87bc723 3258b730511944542cde990bc59fc78679e6d6bd --
g diff --check 3258b730511944542cde990bc59fc78679e6d6bd --
g diff --name-status 3258b730511944542cde990bc59fc78679e6d6bd --
g ls-files --others --exclude-standard
g diff --cached --name-status
```

| Commands/checks | Exit / actual result |
| --- | --- |
| Initial plain `git status --short` / `git rev-parse HEAD` | 128: inherited Windows `D:/...` gitdir does not resolve in WSL; no file repaired |
| Read-only explicit adapter `rev-parse`, `ls-tree`, `cat-file` | 0: exact HEAD/tree/branch and four frozen blob identities above; canonical content equals blobs |
| Controller preparation diff, accepted checkpoint -> frozen input | 0: board/template added, Control modified, exactly Controller's three paths |
| Final adapter tracked diff/check, cached diff, untracked enumeration | 0: no tracked/cached changes; precisely the three new outputs plus preserved private `.codex` |
| `git -c core.autocrlf=false diff --no-index --check /dev/null <each-new-path>` | 1 for each (expected new-file difference), with empty whitespace diagnostics; process-local setting avoids conversion warnings and changes no config/file |
| `python3 -` final strict decode/canonicalization, hashes, input comparisons, local heading/link checks and fixture assertions | 0 on final bytes; exact scope, no BOM/CR in new files, no historical-byte change; full six-path hashes emitted externally |
| `sha256sum` and Python SHA256 for inputs, new files and synthetic manifest/bundle | 0: recorded table values; final receipt self-hash emitted externally |

The first final-check harness expected exit 0 for the no-index comparisons
and stopped on Git's expected exit 1, not a whitespace defect. Corrected the
check to require exit 1 with empty diagnostics and repeated final validation.
The final inline checks do not install or add a repository validator. They
read final files, independently fixed expected input hashes and committed
blobs, resolve relative Markdown targets/fragments in authored documents,
check input-relative Active headings and board's one current anchor/blob,
count the closed-state table and nine F10 rows, and recalculate fixture JSON
digests. Documentary scenario judgments are the explicit tables above, not
claims that lexical assertions enforce real processes.

## C2 historical final-byte read-only validation

C2 used the same explicit read-only Git adapter, with `GIT_OPTIONAL_LOCKS=0`;
plain Git failed on inherited Windows metadata (exit 128). No metadata,
index or configuration repair was performed. Historical continuation checks:

| Check | Actual result |
| --- | --- |
| HEAD/tree/branch and C1-input-to-C2-HEAD changed paths | Match the full continuation identities above; only Controller's board differs between commits |
| Current committed inputs vs `git cat-file blob` | Canonical plan, Control, template and revision-2 board equal their HEAD blobs; raw CRLF representations preserved |
| C2 baseline vs final bytes | Exactly this receipt changes; protocol, handoff, plan and all three Controller inputs retain baseline hashes |
| Tracked/cached diff and untracked enumeration | No tracked or staged changes relative to continuation HEAD; original three I outputs remain untracked, plus excluded/unread private `.codex` |
| Strict UTF-8, EOL and whitespace | All three I files have no BOM/CR and retain final LF; no-index whitespace checks return expected difference exit 1 without diagnostics; tracked `diff --check` returns 0 |
| Local Markdown links/headings | Relative targets/fragments in protocol, handoff, receipt, board and template resolve; historical Control headings unchanged; exactly one current board checkpoint/blob |
| Documentary fixtures and authority | F5 canonical JSON and F8 synthetic receipt hashes recomputed; closed 14 train states and nine F10 branches retained; V6/V12 use revision 2 and current Control, not C1 reservation |
| Final identity report | SHA256, canonical/raw lengths and line counts calculated after the last receipt edit; full six-path manifest and receipt self-hash returned externally |

Checks read final repository bytes and independently captured C2 baseline
hashes; temporary validation evidence stays outside the repository. No
repository validator, runtime suite, review bundle or new Controller manifest
is created. C1 command outcomes above are preserved as historical evidence,
not misrepresented as commands rerun against the earlier frozen HEAD.

## C3 final-byte read-only validation

C3 uses the explicit read-only Git adapter with `GIT_OPTIONAL_LOCKS=0`;
no metadata, index or configuration repair. Plain Git returned exit 128 for
the inherited Windows gitdir. `python` was unavailable (exit 127); checks use
`python3`. Baseline identities were captured before editing outside the repo.

| Check | Actual result |
| --- | --- |
| Frozen identity and scope | HEAD/tree/branch match C3 above; relative to C3 HEAD exactly this receipt is modified, staged diff empty, private `.codex` remains excluded/unread |
| Committed inputs and byte preservation | Canonical bytes of plan, protocol, handoff and all three Controller inputs equal C3 blobs; raw baseline hashes unchanged; prior committed receipt still matches its recorded C2 identity |
| UTF-8 / LF / whitespace | Six delivery files and plan decode strictly as UTF-8 without BOM; three I files retain LF without CR and final newline; existing Controller/plan CRLF bytes preserved; tracked `diff --check` passes |
| Links and authority | Local Markdown targets/fragments in protocol, handoff, receipt, board and template resolve; Control historical Active headings preserved; board has one current anchor, matching Control blob/SHA256 and revision-3 lane/train disposition |
| Final identity | Six-path canonical/raw SHA256, byte lengths and line counts computed from final bytes; receipt self-hash reported externally, not recursively embedded |

These checks validate documentary consistency, not runtime behavior or review
acceptance. C1/C2 validation and fixture outcomes above remain historical;
they are not represented as newly executed against their earlier checkpoints.
No repository validator, review bundle or Controller manifest is created.

## Limitations, residual owners and next boundary

| Residual / classification | Owner | Destination |
| --- | --- | --- |
| Cooperative rules cannot enforce nonparticipating writers/processes | Controller / workspace operator | Verify allowed writers/custody at dispatch; quarantine violations; separate enforcement scope only if justified |
| Windows Git path portability; inherited environment limitation | Controller / workspace administrator | Read-only per-attempt resolution; environment maintenance, never metadata repair in S1 |
| Private `.codex` input; preserved/excluded | Controller / runner operator | Explicit-path intake, no broad staging/cleanup or private content inspection |
| C1/C2/C3 lane observations are historical; fix 1 observes revision 4 I1 CLOSED, P CLOSED and local train CLOSED | Controller | Controller must separately reconcile/freeze fix outputs before any authorized re-review; sole live ledger remains Controller-owned; no author backfill |
| Actual route availability, concurrency, sealed ACL and log withholding not proven | Controller / dispatch operator | Verify evidence before each actual review; unavailable/uncertain means BLOCKED and fresh pair after failure |
| Long-session receipt cadence and runtime isolation not proven by tabletop | Controller / runner operator | Demonstrate nonblocking session and receipt delivery before long native work |
| Exclusive host-native custody and runtime evidence deferred | Controller / DB Operations | Reconcile host, serialize authorized future native runs; no S1 runtime claim |
| Markdown maintenance/possible automation | Controller | Separately confirm a read-only validator only if measured need; no service/validator added here |
| CI sharding/hosted validation deferred | Controller / CI Platform | Separate approved goal/plan; observe actual exact-head CI only at authorized publication |
| Existing PA58 product/provider/security/policy/media/edge residuals | Existing IVR, Security, Provider, Metering, Operations, Telephony, Media, Platform, Product and Legal owners | Preserve [PA58 closeout](pa58-ivr-call-event-ingestion-foundation-final-closeout.md) destinations by reference; not reassigned or closed |

Tabletop cannot prove runtime isolation, Controller-only filesystem authority,
access-scoped sealing, actual concurrent execution, heartbeat reliability or
host-wide custody. No Maven, Docker, native PostgreSQL, runtime or CI suite ran;
no hosted-green, runtime pass, actual A/B review or remote merge is claimed.
Controller's local implementation integration/train closure is recorded, not
independently repeated here. Remaining dispatch prerequisites are stop
conditions, not waived risks.

Controller alone may verify receipt/scope/hashes, reconcile the live board and
freeze the complete candidate including these final receipt bytes for a
separately authorized next gate. This author stops at bounded S1 code fix 1 before re-review: **no stage, no commit, no push,
no review or external action**.
