# PA45 operations audit read foundation — plan fix 1

- Work unit: `PA45-operations-audit-read-foundation`
- Gate: `plan fix`
- Task label: `pa45-plan-fix1-qwen4max-20261130-01`
- Runtime/provider: Codex runner / Qwen4 Max `qwen4max`
- Workspace: `C:\Users\Administrator\.codex\worktrees\pa45-operations-audit-read-foundation\codex-call`
- Branch: `codex/pa45-operations-audit-read-foundation`
- Baseline HEAD: `0df262624abf21a146b60e23a1d3058370ab7fa8` (verified; `git diff --stat fa6ce58d..0df26262` shows only Gateflow plan/Control/review-artifact additions, so every source/test/migration/OpenAPI/CI/POM/README byte equals the reviewed planning baseline `fa6ce58d31346c9558340ea6ad34e5840bd91b1e`)
- Date: 2026-11-30 (Asia/Shanghai)

## 1. Inputs read (frozen for this fix)

- Active Control: `docs/gateflow/project-execution-control.md` — current PA45 checkpoint `:13`–`:207`; goal `:31`–`:49`; scope A `:50`–`:57`; review intake/adjudication `:113`–`:168`; user-confirmed **A2** `:169`–`:185`; plan-fix mandate `:186`–`:207`. Raw SHA256 at fix time: `ef3d4a9023afc05902fa7ef86d32bc2706600d0e85df368faa08e570cb5276b9`.
- Cumulative plan (revision 1, input): `docs/gateflow/pa45-operations-audit-read-foundation-plan.md`, 396 lines / 60,990 bytes, SHA256 `d8975f83d5328e514752c46daa649b4df5829ba0626c75b77e578f6baa662d06` (matches Control and both reviews).
- Reviewer A artifact: `docs/reviews/plan-review-20261130-093952.md` (SHA256 `294ba6d330c1268890360debe902380fd6b416b6a39ded5698071056ea117b33`, conclusion `pass-with-risks`, findings A-01/A-02).
- Reviewer B artifact: `docs/reviews/plan-review-20261130-095427.md` (SHA256 `c998f5690c202d77bcd496079ed49db468a412058812f05b412c9cff9221d479`, conclusion `fail`, findings B-F1/B-F2/B-F3/B-F4).
- Frozen design docs 12/14/15/17, frozen `api/openapi/onecall-v1.openapi.yaml` (audit operation `:2271`–`:2325`; `RedactedAuditSnapshot` `:5926`–`:5942` with `revision` `type: integer, minimum: 0` and no maximum at `:5936`–`:5938`; `AuditFact` `:5943`–`:6013`; snapshot `oneOf:[…,null]` `:5997`–`:6006`; `AuditFactPage` `:6014`–`:6030`), V001–V020, merged PA45A graph (`pa25-runtime-identities.sql` 7 logins / 8 Operations SET targets / 12 memberships), and all relevant code/tests, re-measured directly:
  - `CustomerCatalogOfferReadPrivilegesIT.java` — `:552` live `Role.values()` sweep; `:522` `set_option` count `"7"`; `:526` `operationsPoolProof()`; `:511` `provisionHistorical()`; `:111`–`:116` historical derivation (deletes the audit SET edge, `<> 12` → `<> 11`); `:171` `upgrade()` `target("019")`.
  - All four `OperationsReadContext.Role.values()` consumers (`OperationsIvrSessionReadBoundaryTests:93`, `OperationsSubjectReadServiceTests:165`, `CustomerCatalogOfferReadPrivilegesIT:552`, `EvidenceRoleIvrAssociationAclIT:796` with `upgrade(); provision();` at `:779`); no fifth consumer.
  - All seven production `audit.append_fact` call sites (§3.1 of the amended plan), including the three zero-admitted producers `JooqCustomerOrderRepository.java:157` (payload `:146`–`:151`), `JooqSubjectClaimRepository.java:70`–`:73`, `JooqPurchaseConsentRepository.java:94` (`PurchaseConsentSemantics.java:54`–`:58`).
  - `V001__platform_schemas_roles_idempotency_outbox_audit.sql` — DDL/CHECKs `:394`–`:421`; immutable trigger `:435`–`:437`; `append_fact` actor/object nullability `:462`/`:465`, reason-required `:473`–`:477`, jsonb-kind `:466`–`:467`, recursive forbidden-key/`enc` scan `:486`–`:512`, `gen_random_uuid()`/`RETURNING` `:519`–`:524`; grants `:532`–`:534`.
  - `OperationsSubjectReadService.java:57`–`:64` (`Code`/`Failure`), `OperationsTrialPolicyReadPorts.java:9`–`:18` (nested exception/records/reader precedent), `OperationsTrialPolicyReadController.java:31` (mapper), `OperationsReadContext.java:13`–`:20`/`:28`–`:68`, `OperationsTrialPolicyReadFixture.java:139` (TRUNCATE precedent).

## 2. Binding policy restatement (unchanged, applied uniformly)

**A2 (user-confirmed, Control `:169`–`:185`).** SQL NULL projects to JSON null; any non-null stored snapshot that cannot form a valid non-null frozen `RedactedAuditSnapshot` — arrays, zero-admitted-key objects, wrong-typed admitted values (and, closing A-01, revisions outside `0..Integer.MAX_VALUE`) — also projects to JSON null. No stored snapshot content is ever emitted; no access-event or remediation write occurs. Null explicitly means **either absent storage or no safely projectable redacted view**; redacted information loss is accepted so the endpoint remains available on existing order, claim and purchase-consent audit rows. Audit-snapshot repair/migration is outside this work unit, deferred-with-owner. No production-readiness claim.

**R4 / scope A (Control `:50`–`:57`, restated verbatim in amended plan §16).** This zero-write slice does not implement `AUDIT_READ`, `AUDIT_READ_DENIED`, `SECURITY_SENSITIVE_READ` or `SECURITY_REDACTION_BLOCKED`; frozen docs/17 is unamended; conformance is deferred-with-owner to PA45/Security and a later, separately confirmed audit access-event persistence/database work unit; no production readiness is claimed.

## 3. Accepted findings → exact amended-plan locations

All line numbers refer to the amended plan (revision 2, 481 lines, SHA256 `ec0f61e7d2fd39bc79af57330a08923da0089f92f8e10f6305ae4dfd2c891daf`).

| Finding | Disposition | Exact amended-plan location |
| --- | --- | --- |
| **A-01** — projected `revision` unbounded vs `Integer`; silent truncation risk | Closed. Admitted `revision` bounded to `0 <= revision <= Integer.MAX_VALUE`, wide-value range check before any `int` conversion (never `intValue()`); storage-legal out-of-range values use the A2 null projection, not truncation/500. Exact unit test `snapshotRevisionIsBoundedToIntegerDomainAndOutOfRangeProjectsNull` (`5000000000`/`-1`/`2147483648`/`1.5` → whole-snapshot null, asserts `705032704` never emitted; `0`/`2147483647` → exact) plus IT seeds V11/N4. | §8 D8 step 4 (`:207`); §12.1 (`:337`, `:341`); §12.3 V11 (`:385`) / N4 (`:395`); §1 signal 1 (`:26`); §13.4 (`:449`) |
| **A-02 / B-F1** — historical `Role.values()` proof misdescribed; `Role.AUDIT` provably breaks the container IT | Closed. §11.4 item 36 rewritten as an **imperative edit**: replace the `:552` sweep with `List.of(OperationsReadContext.Role.SUBJECT, ACTIVATION, TRIAL, EVIDENCE, ORDER, IVR)` (fully qualified in the plan); historical `set_option="7"` kept with citation corrected `:527` → **`:522`**; historical 7-SET/11-edge graph and derived-script pins `:111`–`:116` untouched; compensating AUDIT proof named: `OperationsAuditReadRoleLeastPrivilegeIT` on the current 8-SET/12-membership graph + §12.2 single-loop union (all 7 values). All four `Role.values()` holder dispositions enumerated with a reproduce-grep verification point; other-enum hits excluded. Narrowing disclosed as R10; IT-only coverage stated (focused unit loop cannot prove it; full `-Pcontainer-smoke verify` does). | §11.4 item 36 (`:289`); §11.6 (`:298`–`:303`); §12.2 (`:357`); §12.4 (`:417`); §13.1 R10 (`:431`); §13.4 (`:450`) |
| **B-F2** — three of seven merged writers emit zero-admitted snapshots; uniform-500 made the endpoint unusable | Closed by user-confirmed A2. New §3.1 records the mechanical sweep of **all seven** `audit.append_fact` call sites with payload builders and A2 classification; the three zero-admitted producers (`JooqCustomerOrderRepository`, `JooqSubjectClaimRepository`, `JooqPurchaseConsentRepository`) project to null and the endpoint stays usable. Real production-shaped rows seeded in the valid dataset (V1/V2/V3, traversal proves pages flow past them) **and** in an isolated `reset()`-clean dataset (renamed IT method `productionShapedNonProjectableSnapshotsProjectNullWithNoLeakOrWrite`) proving 200 + null snapshots + no raw leak + zero writes + cursor traversal past the rows, not 500. Information loss disclosed as R6; producer-side repair deferral as R8; write-capable principals as R9. | §3.1 (`:91`–`:105`); §8 D8 (`:202`–`:211`); §5 step 5 (`:130`); §12.2 (`:355`); §12.3 (`:373`–`:399`); §13.1 R6/R8/R9 (`:427`, `:429`, `:430`); §13.4 (`:451`) |
| **B-F3** — seed prose not insertable through `append_fact`; contradictions with the projection policy | Closed. §12.3 replaced with an exact `audit.append_fact`-valid matrix: explicit actor/object/reason nullability preconditions (V001 `:462`/`:465`/`:473`–`:477`); redaction proven via a **nested single-key `enc`** inside an admitted-bearing object (V10: `{"status":"ACTIVE","detail":{"enc":"v1.aaa.bbb"}}`); the uninsertable `{"enc":…,"status":…}` top-level shape and EMPLOYEE-with-null-reason rows explicitly excluded; zero-admitted/wrong-type/array/out-of-range cases in the A2-null N-series dataset; every seed asserts a non-null returned UUID and the exact post-seed row count; scalar-malformed 500 proof is unit-only (storage-impossible via `append_fact`). TRUNCATE order stated (single CASCADE statement). | §12.3 (`:361`–`:401`): preconditions `:365`–`:369`, V-series `:371`–`:386`, N-series `:388`–`:397`, isolation `:399`, assertions `:401`; §13.4 (`:452`) |
| **B-F4** — contract ownership/type/member names undecided | Closed. New §7 D5a: `OperationsAuditReadService`/`DefaultOperationsAuditReadService` **reuse** `OperationsSubjectReadService.Code`/`Failure` (`:57`–`:64`; no new enum/failure/writer overload); `OperationsAuditReadPorts` declares its **own** nested `ContractRejectionException extends IllegalArgumentException`, `record Anchor(Instant occurredAt, UUID auditId)`, `record AuditFacts(...)` (exactly 11 raw components, snapshots as nullable raw jsonb text, no `request_id`), and `interface AuditReader { List<AuditFacts> fetchFacts(Optional<Anchor> anchor, int fetchLimit); }`. §5 cause-chain and §7 D5 name the audit-owned exception; the boundary guard `namedInterfacePortAndExactResponseRecordsAreFrozen` pins these exact names/components; §12.1/§12.2 method names and CI `pa45_*_additions` name sets aligned. | §7 D5a (`:162`–`:168`); §7 D5 (`:160`); §5 (`:133`); §8 D7 (`:184`); §12.1 (`:349`); §11.7 (`:327`); §13.4 (`:453`) |
| **Evidence line drift** (Reviewer A observation; Reviewer B F1 citations) | Corrected: `OperationsTrialPolicyReadController.java:29` → `:31`; `CustomerCatalogOfferReadPrivilegesIT` `set_option` `:527` → `:522`; `OperationsReadContext.Role` enum `:13`–`:16` → `:13`–`:20` (enter/scoped/exit `:28`–`:68`); Control citations re-derived (`:13`–`:207`, goal `:31`–`:49`, scope A `:50`–`:57`, A2 `:169`–`:185`); writer call-site lines measured (§3.1; Reviewer B's `JooqCatalogSaleLifecycleRepository:133`–`:138` call reference resolved to the SQL execution at `:181`, method `:180`–`:183`; the sharing writer's SQL site is `JooqSharingCommandRepository.java:283`–`:286` with payload producer `DefaultCustomerShareCommandService.java:209`–`:212`/`:273`–`:277`/`:351`–`:355`). Remaining pins re-measured at implementation (R3). | §3 (`:69`, new evidence rows `:85`–`:89`); §8 (`:213`); §11.4 (`:289`); §0/§1/§2; §13.4 (`:454`) |

## 4. Changed sections in the cumulative plan (revision 1 → revision 2)

- Header (`:1`–`:13`): gate → `plan fix`; fix task label/baseline; revision history with both revision hashes.
- §0 (`:17`): current Control citation; merged writer sweep added as derivation step (f); current-review findings pointed at §13.4.
- §1 (`:21`, `:26`, `:32`): goal citations re-derived; signal 1 revision bound; signal 7 rewritten as the A2 projection signal.
- §2 (`:45`–`:46`): scope A citation corrected; new binding A2 bullet.
- §3 (`:69`, `:85`–`:89`) + new §3.1 (`:91`–`:105`): citation fixes; new evidence rows (Code/Failure, ports precedent, reason-required, `enc` rule, historical-IT bytes); seven-writer inventory table.
- §4 (`:109`): A2 wording replaces fail-closed wording.
- §5 (`:130`, `:133`): snapshot content never 500; audit-owned `ContractRejectionException` in the cause chain.
- §7 (`:160`, `:162`–`:168`): port exception ownership; new D5a exact port contract.
- §8 (`:184`, `:202`–`:211`, `:213`): D7 reuse statement; D8 fully rewritten to A2 (six steps + uniform rule + explicit null semantics); mapper citation `:31`.
- §10 (`:227`): slice objective wording (A2); one slice and 40 paths unchanged.
- §11.4 item 36 (`:289`): imperative six-role edit (A-02/B-F1).
- §11.6 (`:298`–`:303`): complete four-consumer `Role.values()` dispositions + reproduce-grep verification point.
- §11.7 (`:322`, `:324`, `:327`): unit methods 1241→1282 (+41), annotation scan 2027→2081 (+54); pin-the-rule clarification (Reviewer B O3); allowlist count unchanged.
- §12.1 (`:337`–`:341`, `:349`, `:351`): ServiceTests 14→15 methods (renamed A2 method + new exact A-01 method); boundary-guard pin description; subtotal U=41.
- §12.2 (`:355`): IT method renamed to `productionShapedNonProjectableSnapshotsProjectNullWithNoLeakOrWrite` (9 methods unchanged).
- §12.3 (`:361`–`:401`): retitled; exact insertable seed matrix (V1–V12, N1–N4), preconditions, insertion assertions, A2-null isolation, unit-only scalar-500 scope, updated real-HTTP assertions.
- §12.4 (`:417`): expected totals 144/1282 + 52/798 = 196/2080, annotations 2081; IT-only guard note.
- §13.1 (`:427`–`:433`): R6 rewritten (A2 information loss); new R8/R9/R10/R11 (RR-B1…RR-B4); RR-B5/RR-B6 mapping note.
- §13.2 (`:437`): Reviewer B open questions 1–5 resolved (A2 confirmation; RATE_LIMITED parity; pin rule; remediation owner; TRUNCATE order).
- §13.3 (`:443`, `:445`): PA45A-04/PA45A-06 dispositions updated for the A2 supersession.
- New §13.4 (`:448`–`:454`): current accepted findings → disposition mapping.
- §14 (`:458`): README section must state A2 null semantics verbatim and the RATE_LIMITED parity.
- §15 (`:464`): A2 wording; residual list extended to R8–R11.
- §16 (`:471`, `:474`–`:477`): measured inventory updated; residual owners R1–R11; verbatim A2 restatement added alongside the unchanged verbatim R4 restatement; compensating-AUDIT-proof and holder-grep evidence requirements.
- Footer (`:480`–`:481`): stops at `plan fix`; Controller freezes for fresh A/B plan re-review.

Unchanged by design: §6 cursor contract, §9 boundaries, §10 slice count/stop condition, §11.1–§11.3/§11.5 path lists, the 40-path allowlist, all frozen-input hashes, the focused-loop command, `-Pcontainer-smoke verify`, `check:s3`, zero-write proofs, R1/R2/R3/R4/R5/R7, and the verbatim access-event deferral.

## 5. Slice / path / inventory counts after the fix

- Implementation slices: **exactly one** (`pa45-audit-read-end-to-end`), unchanged.
- Implementation allowlist: **exactly 40 paths**, unchanged (8 new production + 4 production edits + 11 new test files + 14 guard/test edits + CI + POM + README; verified by counting the numbered §11 entries = 40). No path added or removed; the +1 unit method lives inside already-listed path 15 (`OperationsAuditReadServiceTests.java`).
- Method inventory deltas: unit 137/1241 → 144/1282 (+7 classes/+41 methods); IT 50/785 → 52/798 (+2/+13); annotation line scan 2027 → 2081 (+54); production 349→357, test 239→250, main total 372→380, aggregates 370→378 / 369→377, edges 14→15, Role values 6→7, POM 50→52 (all unchanged from revision 1 except the unit-method/annotation deltas caused by the one added A-01 test). Totals are re-measured at implementation per R3.
- No migration/grant/role/schema/OpenAPI/CI-contract/application-write change; docs/17 unamended; zero-write scope A intact.

## 6. Residual risks retained (owners/destinations)

- R1 ERROR-dispatch parity — later Operations hardening (unchanged).
- R2 index/performance — production enablement (unchanged; = Reviewer B RR-B6).
- R3 re-measured inventory/hashes — implementation gate (unchanged; absorbs RR-B5 execution discipline).
- R4 audit access-event conformance — PA45/Security + later audit access-event persistence/database work unit (unchanged, verbatim §16 restatement).
- R5 timestamp single-truth — later Operations contract-hardening (unchanged).
- R6 **A2 redacted information loss** (rewritten) — user-accepted; null = absent storage or no safely projectable redacted view; no detection signal while R4 is open; owner PA45/Security, destination later access-event work unit.
- R7 shared REPEATABLE READ snapshot — documentation-only (unchanged).
- R8 producer-side zero-admitted snapshots + no repair path (RR-B1) — PA45/Operations; later audit access-event/redaction work unit + Control checkpoint.
- R9 write-capable principal set (RR-B2) — PA45/Security; same later work unit.
- R10 historical proof narrowing (RR-B3) — PA45; implementation-gate evidence must cite the compensating AUDIT proof.
- R11 cursor key-ring sharing (RR-B4) — PA45; accepted, documented, AAD-bound.
- No production-readiness claim anywhere.

## 7. Verification performed at this gate

- Baseline HEAD equals `0df262624abf21a146b60e23a1d3058370ab7fa8`; source bytes identical to the reviewed planning baseline (docs-only diff).
- Every finding's code evidence re-measured against the current tree before editing (call sites, line numbers, CHECKs, grants, enum consumers, guard pins) — no citation carried over unverified.
- Amended plan allowlist count = 40 (numbered entries recounted); one slice; method arithmetic consistent across §11.7/§12.1/§12.2/§12.4/§16 (4+6+15+2+6+2+6 = 41 unit; 9+4 = 13 IT; 1241+41 = 1282; 785+13 = 798; 1282+798 = 2080; 2027+54 = 2081).
- Exactly two files touched by this task: the cumulative plan (modified) and this artifact (created). `git status` shows no other modification; no source/test/migration/OpenAPI/CI/POM/README/Control/review-artifact change; nothing staged, committed, pushed, PR'd, merged, approved, marked ready; no reviewer requested; no external comment; no plan re-review entered.
- Amended plan: `docs/gateflow/pa45-operations-audit-read-foundation-plan.md` — 481 lines / 92,718 bytes, raw = canonical-LF SHA256 `ec0f61e7d2fd39bc79af57330a08923da0089f92f8e10f6305ae4dfd2c891daf`.

## 8. Blockers and conclusion

- Blockers: **none**. The 40-path count was preserved without alteration; no frozen input required editing; no open question remains blocking (Reviewer B O1–O5 resolved in §13.2; the policy question was settled by the user's A2 confirmation, not by this fix).
- All accepted findings — A-01, A-02/B-F1, B-F2, B-F3, B-F4 and the evidence line-drift corrections — are addressed at the exact amended-plan locations mapped in §3 above. The binding goal/non-goals, scope A, A2, one-slice/40-path structure, exact projection/cursor/keyset/authorization decisions, zero-write tests and fresh full verification requirements are preserved; all residual risks carry owners/destinations; no production readiness is claimed.
- This fix stops here. Next entry point (Controller-owned): freeze the amended plan, this fix artifact, the current reviews and Control for fresh independent A/B plan re-review. This artifact authorizes no implementation.

---
Artifact path: `docs/gateflow/pa45-operations-audit-read-foundation-plan-fix-1.md`.
