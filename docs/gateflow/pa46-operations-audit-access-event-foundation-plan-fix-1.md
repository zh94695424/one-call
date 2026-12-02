# PA46 — Plan Fix 1 — Finding Closure Record

- Work unit: `PA46-operations-audit-access-event-foundation`
- Gate: `plan fix`
- Task label: `pa46-plan-fix1-qwen4max-20261130-01`
- Provider/runtime: `qwen4max` through the Codex one-shot runner
- Author: plan-fix agent (this artifact)
- Amended cumulative plan: `docs/gateflow/pa46-operations-audit-access-event-foundation-plan.md`
- Binding scope: `docs/gateflow/project-execution-control.md` "Active resume checkpoint - PA46" (goal confirmation accepted; user decisions **1A** and **2A**; "Accepted plan-fix findings").
- Review inputs (both read in full, independently authored, identical frozen checkpoint `8572b688…`):
  - Reviewer A (`ds`): `docs/reviews/plan-review-20261130-180804.md` — conclusion `fail`, findings A1–A5.
  - Reviewer B (`qwen38flash`): `docs/reviews/plan-review-20261130-182004.md` — conclusion `fail`, findings B1–B8.
- This artifact records, for every original finding ID: the Controller disposition, the fix-0 (before) state, the fix-1 (after) state with the exact closing plan section, and the final status. Final status vocabulary: `已修复 / 部分修复 / 未修复 / 证据失效`.
- Scope of this gate: plan text only. No source, test, migration, OpenAPI, CI, POM, README, docs/14, Control, or review artifact was modified. The fixes below are **plan-level closures** (the amended plan is now code-generation-ready on each point); implementation-time execution and re-review verification remain the next gates.

---

## 1. Cumulative plan metrics after fix

| item | value |
| --- | --- |
| path | `docs/gateflow/pa46-operations-audit-access-event-foundation-plan.md` |
| line count | 833 |
| byte count | 118,573 |
| SHA256 (raw, LF) | `a07a32dc360968226e620b364395d4be5444f6ea16266da7b56337a3be9a0d60` |
| fix-0 baseline | 517 lines / 64,283 bytes / SHA256 `256f4653a44fb4f4f4da732954a47a45b3a905946a9466639bba18ec7eda3680` |
| new paths created by this task | 1 (this fix artifact) |
| paths modified by this task | 1 (the cumulative plan) |
| trailing-whitespace scan | clean (zero matches) |

Slice decision: the amended plan remains a **single end-to-end behavior slice** (PA46-S1). Plan §9 justifies why no independently verifiable behavior boundary requires a split (schema, write path, filter path and docs/14 truth-source sync are mutually dependent; a partial slice would leave the schema source of truth contradicting the implemented schema or a CHECK with no emitter).

---

## 2. Reviewer A finding closure (`ds`, plan-review-20261130-180804.md)

### A1 — `1-未修复-[严重]-拒绝读取语义与"错误 audience"写入点不一致，且集成测试不可达`
- Controller disposition: **accepted** (Control adjudication: "the plan misclassifies wrong-audience filter rejection as a reachable service-level denial"; user decision **1A** brings filter-level auth into PA46).
- Before (fix-0): §6.1 listed "wrong session audience → UNAUTHENTICATED → SERVICE/null → `DefaultOperationsAuditReadService.java:113`" as a service write point and asserted one denial event in §9.4, while separately deferring filter-level bearer failure to `SECURITY_AUTH_DENIED` (R-PA46-03). The `:113` audience-mismatch path is unreachable via HTTP (the filter rejects foreign audience first), so the integration test was infeasible and credential probing recorded nothing.
- After (fix-1): plan §2.1 establishes the filter rejects foreign audience before the service (`EmployeeBearerAuthenticator.java:17–34`; fixture `"wrong"` token = customer-session). §6.1 reclassifies service `:113` as **defensive/unreachable**, keeps service `:115` missing-row as the reachable SERVICE/null denial, and adds the **filter-level 1A write point** (§6.1.2) with exact shape, ordering, trace reuse, no-duplicate guarantee, and fail-closed behavior. §12.4 replaces the infeasible "wrong audience service" case with filter-level integration cases (missing/invalid/expired/foreign-audience → one SERVICE/null denial + 401; wrong-route → zero events; flag-off → fail-closed 503). R-PA46-03 is reclassified **fixed in current slice** (§14.2).
- Final status: **已修复** (plan §2.1, §6.1, §6.1.2, §12.4, §14.2).

### A2 — `2-未修复-[高]-测试/清单不完整：PA25 历史重建辅助器被硬钉，实现会失败 verify 或被迫越界重写冻结证明`
- Controller disposition: **accepted** ("the PA25 449→450 / 20→21 edit is not a local numeric bump … the plan neither names nor specifies the required two-level reconstruction changes").
- Before: §8.3 omitted `CustomerCatalogOfferReadPrivilegesIT`; the discovery regex did not match `isEqualTo(449)`/`<> 449`; the plan claimed historical PA25 scripts stay byte-identical without a reconstruction algorithm.
- After: plan §5.3.1 names both `historicalV019Pa25Script()` (`:79–122`) and `historicalV018Pa25Script()` (`:123–160`), gives the exact two-tuple/two-history cut points and tokens, the `450→432`/`21→19` token remap, the new `$routines$` removal step, the unchanged role-graph deltas, and the immutable historical SHA pins (`ae0261bf…`, `8f02d4d4…`, `b5e4bbde…`). §5.3.2 gives the per-call-site `current449Oracle`→`current450Oracle` decision table (16 referencing files classified historical vs current). §5.3 corrects the guard count to **three** `<> 449` sites (`:4135,:4136,:4166`) and **one** `<> 20` (`:4040`). §10.5 discovery sweeps now match these literals. All consumers enumerated.
- Final status: **已修复** (plan §5.3, §5.3.1, §5.3.2, §10.3, §10.5).

### A3 — `3-未修复-[中]-共享静态 fixture 上的精确事件计数不可确定，且 §9.3 的 P0001/42501 期望自相矛盾`
- Controller disposition: **accepted** ("event assertions must be trace-scoped or use fresh-DB isolation … distinguish runtime privilege denial 42501 from owner-trigger denial P0001").
- Before: §9.5 asserted absolute global event counts ("exactly five denials", "exactly one success") on the untruncatable static fixture (order-dependent); §9.3 asserted both P0001 and 42501 for runtime-role DML.
- After: plan §3.2 states the precise privilege-before-trigger rule (runtime roles → 42501; owner/superuser → P0001). §12.3 asserts exactly that split and never both for the same actor/operation. §12.5 forbids absolute global counts: all event assertions are per-trace and/or within-method before/after deltas; the dedicated event ITs use fresh-DB-per-test. §8 preserves the catalog-wide digest (see B5).
- Final status: **已修复** (plan §3.2, §12.3, §12.5, §8).

### A4 — `4-未修复-[中]-新 audit schema 对象与冻结 docs/14 结构性契约冲突，且被当作 residual 延后到未确认单元`
- Controller disposition: **accepted**; user decision **2A** authorizes in-band docs/14 amendment.
- Before: §8.4 declared docs/14 frozen and deferred reconciliation to an unconfirmed unit (R-PA46-01); §11.1 claimed no blocking question while §7's stop condition required halting on a frozen-spec change.
- After: plan §11 specifies the exact in-band amendment (new §4A.1 dictionary, §10.6A function contract, ownership/write/grant matrix rows, §11.6 migration note, §12.9 lifecycle note, current-state closure statements 45/532/17, new §13.12 check) while preserving every frozen block and historical decision. docs/14 is in the implementation path inventory (§10.4). R-PA46-01 reclassified **fixed in current slice** (§14.2). The 8 docs/14 hash pins re-measure as current-state (§10.3). §14.1 records no blocking question (resolved by 2A).
- Final status: **已修复** (plan §11, §10.3, §10.4, §14.1, §14.2).

### A5 — `5-未修复-[中]-数据库 reason/outcome 约束"精确但不可扩展"，与服务 Code 枚举存在未记录的同步耦合`
- Controller disposition: **accepted** ("DB reason/actor/lifecycle constraints require an explicit service-code mapping, deliberate narrowing rationale and migration extension rule").
- Before: the DB CHECK enumerated five reasons; the service denial set was fixed to the same five; no documented `Code -> event` mapping or extension path; `RATE_LIMITED` exclusion undocumented.
- After: plan §6.1 gives the single explicit service/filter `Code -> (action, actor_type, actor_id, reason_code)` mapping table. §6.1.1 states the two-sided sync (shared enumeration), the extension rule (new V0NN migration + mapping + docs/14), and adds unmapped-code fail-closed unit tests; records the `RATE_LIMITED` dependency (R-PA46-11). §3.2.1 states the deliberate narrowing vs docs/17 and its migration cost. §12.2 adds the unmapped-code tests.
- Final status: **已修复** (plan §6.1, §6.1.1, §3.2.1, §12.2, §14.2 R-PA46-11).

### Reviewer A open questions
- A-Q1 (filter credential ownership): resolved by **1A** — filter-level `AUDIT_READ_DENIED` SERVICE/null in PA46; no `SECURITY_AUTH_DENIED` append-fact work (plan §6.1.2, §1.4).
- A-Q2 (docs/14 amendment ownership/gate): resolved by **2A** — amended in-band in this unit (plan §11).
- A-Q3 (missing port bean fail-closed): resolved as an invariant — `ObjectProvider` resolution failure → 503, no page (plan §7.8, §6.1.2).
- A-Q4 (over-record direction accepted): confirmed accepted fail-safe; R-PA46-05 (plan §7.7, §14.2).
- A-Q5 (stale `JooqOperationsAuditReader.java:69–83` citation; file is 65 lines): corrected — plan §2.1 cites the file without the stale range; citation rule re-measures all offsets (plan header, §2.1).

---

## 3. Reviewer B finding closure (`qwen38flash`, plan-review-20261130-182004.md)

### B1 — `1-未修复-[严重]-The two new PostgreSQL 16 IT classes are outside the Failsafe container-smoke include allowlist, and backend/pom.xml is outside the plan's own permitted write set`
- Controller disposition: **accepted** ("Add backend/pom.xml to the exact file inventory and include both new PostgreSQL IT classes in the closed container-smoke Failsafe allowlist").
- Before: §8 added three production + three test paths; `backend/pom.xml` appeared nowhere; the closed Failsafe `<includes>` (52 entries) would not discover the new ITs, so binding success signal 4 was vacuous or the gate uncloseable.
- After: plan §10.2 adds `backend/pom.xml` with `+**/OperationsAuditAccessEventRoleLeastPrivilegeIT.java`, `+**/OperationsAuditAccessEventsIT.java` (52→54 includes). §10.3 moves CI `len(includes)` 52→54 (`ci.yml:3121`), `exact_inventory` totals re-measured (`:3131–3132`), print summary POM54, and adds `pa46_container_additions`. §12.7 asserts both reports exist and match CI, and proves non-vacuity by removing one include and watching the inventory check go red.
- Final status: **已修复** (plan §10.2, §10.3, §12.7).

### B2 — `2-未修复-[严重]-The mandated PA25 live edit breaks the two-level historical-PA25 reconstruction chain, which the plan records as a mechanical +1 tuple / 449→450 / 20→21 change`
- Controller disposition: **accepted** ("Specify the two-level PA25 historical reconstruction changes … exact cut points, tokens, target counts and immutable historical digests").
- Before: §4.3/§8.3 treated the PA25 region as mechanical current-state re-measurement and claimed historical scripts byte-identical without naming the generators; miscounted the `<> 449` guards.
- After: identical closure to A2 — plan §5.3.1 exact reconstruction algorithm (two-tuple/two-history cuts, routine removal, token remap, immutable SHAs), §5.3.2 per-call-site oracle decision, §5.3 corrected guard count, §10.3 generator edit row, §10.5 sweeps. The current-state vs historical dichotomy is resolved per site (e.g. `CustomerOrderReadPrivilegesIT` raw-replay stays historical; latest-state assertions move to 450/21; `fixture.provision()` runs after full migration to 21).
- Final status: **已修复** (plan §5.3, §5.3.1, §5.3.2, §10.3, §10.5).

### B3 — `3-未修复-[高]-§8's "exact" affected-file inventory omits the current-state guards that adding V021 provably breaks, and the plan's own discovery command cannot surface them`
- Controller disposition: **accepted** ("Specify the complete current-state migration/table/manifest/ACL/doc-pin inventory … Replace the catch-all discovery instruction with exact file -> guard -> current value -> target value -> historical/current classification").
- Before: §8.3 named eight modified tests + a catch-all of nine more, delegated to one regex that missed the 44-table pin, 11 of 14 migration-count pins, two aggregate manifest hashes, and the PA25 literal guards.
- After: plan §10.3 is a full file → guard → current → target → classification table covering: all 16 `applied().hasSize(20)` sites + `info().all()` (PostgresContainerIT:1396); all 6 `migrationsExecuted==20` sites; the whole-DB 44→45 table pin (`CustomerCatalogOfferReadPrivilegesIT:536`); manifest hashes 377/378/380 and production/test/resource counts 357/250/23; migration cut ladders (20→21, remove-V021→20→19→18, hostile V021/V020/V019); PA25 literal guards (`CustomerEvidenceBoundaryTests:191`, `CustomerSubjectDetailBoundaryTests:88`, `CustomerBusinessNumberBoundaryTests:75`); README/runbook markers; the 8 docs/14 hash pins; CI totals. §10.5 replaces the catch-all with 11 reconciled read-only sweeps that must reconcile to zero unexplained matches. Historical proofs (V001–V018 byte-identity, frozen manifests, historical oracles) stay byte-identical; current-state pins embedded in historical manifests (docs/14 hash lines) re-measure only that line.
- Final status: **已修复** (plan §10.3, §10.5).

### B4 — `4-未修复-[高]-The new table falsifies docs/14's frozen numeric closure while §8.4 refuses the amendment — and the plan's own §7 stop condition says exactly that case must halt, not be deferred`
- Controller disposition: **accepted**; user decision **2A**.
- Before: docs/14 declared frozen; "no blocking question" claimed; §7 stop condition contradicted the deferral.
- After: identical closure to A4 — plan §11 exact amendment preserving frozen blocks (structural script §13.3 still `catalog=44 … lifecycle=28/16`; PowerShell `Dictionaries=44/Columns=523`), adding §4A.1/§10.6A/§13.12 and current-state closure 45/532/17; §10.4 puts docs/14 in the write inventory; §14.1 no blocking question; the stop condition (§9, §13.3) now halts only on changes **beyond** the authorized docs/14 amendment.
- Final status: **已修复** (plan §11, §10.4, §14.1, §9, §13.3).

### B5 — `5-未修复-[高]-§9.5 weakens PA45's whole-database zero-write proof to two tables instead of excising only the new table, reducing coverage of Control's binding "explicit tests for unexpected writes"`
- Controller disposition: **accepted** ("Preserve the whole-database unexpected-write inventory for every table other than audit.audit_access_event … prove the before/after table-set delta is exactly the new access-event table").
- Before: §6.5/§9.5 redefined the invariant to `audit.audit_fact` + access-event only, dropping catalog-wide coverage.
- After: plan §8 keeps `inventory()` catalog-wide; adds `inventory(Set<String> excluded)` excluding only `audit.audit_access_event`; asserts the before/after **changed-table set equals exactly `{audit.audit_access_event}`** and every other table digest unchanged; infra/500 paths assert whole-DB unchanged. §8.3 adds a mutation test (inject `outbox_append`/`UPDATE employee_account` → assertion goes red). §12.5 revises the PA45 methods to the delta invariant, not a two-table narrowing.
- Final status: **已修复** (plan §8, §8.3, §12.5, §6.2).

### B6 — `6-未修复-[中]-Filter-level authentication rejection is booked as an accepted residual rather than an unresolved policy question, leaving zero persisted evidence for credential-level attacks on the audit endpoint`
- Controller disposition: **accepted**; user decision **1A** resolves the policy question.
- Before: R-PA46-03/R-PA46-04 booked as accepted residuals; §11.1 claimed no blocking question; credential probing left no persistent evidence.
- After: plan §6.1.2 implements the filter-level 1A write point (one SERVICE/null `UNAUTHENTICATED` denial before the 401; fail-closed 503 if the event cannot commit, including flag-off). §14.1 records the question resolved by 1A; §14.2 reclassifies R-PA46-03 **fixed in current slice** and R-PA46-04 as an accurately-characterized defensive branch (not a deferred policy gap). §12.4 adds the excluded-class assertions (wrong-route zero events; flag-off fail-closed) naming the owning event.
- Final status: **已修复** (plan §6.1.2, §12.4, §14.1, §14.2).

### B7 — `7-未修复-[中]-Audit persistence is coupled to the read feature flag, the 4-connection guarded read pool and the read-path boundary pins, with no budget/timeout/capacity analysis and no operator-visible failure signal`
- Controller disposition: **accepted** ("Resolve event-transaction pool/feature-flag ownership and capacity, deadline behavior, role/session restoration, latency bounds and operator-visible failure behavior without weakening the 5-second budget or existing guards").
- Before: §6.2 placed the event txn on the read pool gated by the read flag with no capacity/deadline/ops analysis; §9.2 tested only construction settings; the `budget(deadline)` 8-split pin was not reconciled.
- After: plan §7.2 decides and justifies reusing the guarded read pool + dedicated read-write template (same flag ownership; existing `pa36_operations → operations_iam_role` SET edge; catalog-sale precedent) and explicitly rejects the command-side `operationsLifecycle*` pool (different flag/module/login, no guarded cleanup, cross-module coupling). §7.4 adds a pre-append budget checkpoint and reconciles the guard 8→9 splits (`OperationsAuditReadBoundaryTests:65`), `5_000_000_000L` stays 2. §7.5 gives capacity/latency analysis (4 connections, 3s borrow timeout, accepted >4 ceiling → R-PA46-12) with container evidence (4 concurrent reads succeed; injected borrow timeout → fail-closed 503). §7.6 adds a non-throwing PII-free WARN marker `OPERATIONS_AUDIT_ACCESS_APPEND_FAILED` (R-PA46-13). §7.3 specifies role witness/restoration.
- Final status: **已修复** (plan §7.2, §7.3, §7.4, §7.5, §7.6, §10.3, §12.4, §14.2).

### B8 — `8-未修复-[中]-The lifecycle constraint set is narrower than the frozen actor domain and its access_event shape has no reviewed dictionary, while one conflict branch is unreachable`
- Controller disposition: **accepted** ("the unreachable conflict branch and access-event retrieval/retention ownership must be stated accurately").
- Before: §3.2 presented the CHECK as "exactly the frozen mapping" (it is a strict subset); §5.3 step 3 listed an unreachable `NOT FOUND` conflict as a normal fail-closed path; no reviewed dictionary; retrieval/retention ownership only implied.
- After: plan §3.2.1 states the deliberate narrowing vs `docs/17:669` and the migration extension cost; §11 gives the reviewed docs/14 dictionary (§4A.1). §3.2.2 re-characterizes the `NOT FOUND` branch as defence-in-depth, unreachable under READ_COMMITTED + append-only, with no concurrency test claiming to reach it; the reachable fingerprint-mismatch conflict is proven (§12.3). §12.3 asserts intended narrowness (SERVICE+FORBIDDEN rejected by design). §14.2 records explicit retrieval (R-PA46-08) and retention (R-PA46-10, Q13 owner Operations/Backend) residuals.
- Final status: **已修复** (plan §3.2.1, §3.2.2, §11, §12.3, §14.2).

### Reviewer B open questions
- B-Q1 (identity determinism vs Control wording): resolved — server-derived per-request trace identity; client retry is a new request/new event; Controller-accepted reading (plan §4.1).
- B-Q2 (filter credential ownership): resolved by **1A** (plan §6.1.2).
- B-Q3 (infra/rate-limit exclusion dependency): recorded — `RATE_LIMITED` never emitted today; a future 429 unit must extend CHECK+mapping via migration (plan §6.1.1, R-PA46-11).
- B-Q4 (docs/14 closure ownership): resolved by **2A** — amended in this unit before the accepted-slice commit (plan §11).
- B-Q5 (write pool authority): decided — guarded read pool; independent ACL unit owns long-term redesign (plan §7.2, R-PA46-07).
- B-Q6 (stale Control line citations): resolved — Control cited by section title; all `file:line` citations re-measured; citation rule in plan header (plan §1, header).
- B-Q7 (access_event lifecycle class in docs/14): resolved — §4A.1 classifies the table append-only; current lifecycle 28 mutable-head / 17 append-only; frozen 28/16 baseline preserved (plan §11).

### Reviewer B residuals not accepted as residuals (now fixed)
- R-PA46-01 (docs/14) → **fixed in current slice** (§11, 2A).
- R-PA46-03/R-PA46-04 (filter auth) → R-PA46-03 **fixed in current slice** (§6.1.2, 1A); R-PA46-04 accurately characterized defensive branch (§14.2).

### Reviewer B suggested new residuals (now recorded with owners)
- RR-PA46-A (retention/purge) → R-PA46-10, owner Operations/Backend, destination docs/17 Q13 (plan §14.2).
- RR-PA46-B (metric/alert) → R-PA46-13, owner PA46/Operations, observability unit; minimal WARN marker provided (§7.6).
- RR-PA46-C (pool capacity ceiling) → R-PA46-12, owner capacity unit, destination docs/18 (plan §7.5, §14.2).
- RR-PA46-D (actor/reason extension migration) → R-PA46-11, owner PA46/Security, security audit-conformance unit (plan §3.2.1, §6.1.1, §14.2).

---

## 4. Controller accepted-findings (task A–I) closure crosswalk

| task item | Controller accepted finding | closing plan section | review findings | status |
| --- | --- | --- | --- | --- |
| A | Failsafe/build boundary: add backend/pom.xml + both IT includes + CI re-measurement; no binding proof silently undiscovered | §10.2, §10.3, §12.7 | B1, A2 | 已修复 |
| B | PA25 historical reconstruction: both generators, exact tokens/cuts, 449/20 vs 432/19 (+410/18), consumers, immutable SHAs | §5.3, §5.3.1, §5.3.2 | A2, B2 | 已修复 |
| C | Complete current-state inventory: all hasSize(20), 44-table closure, manifest hashes/counts, cut ladders, PA25 literals, module/resource lists, docs pins; exact file→guard→current→target→class | §10.3, §10.5 | B3, A2 | 已修复 |
| D | Test non-vacuity & event counts: trace-scoped/fresh-DB; 42501 runtime vs P0001 owner | §3.2, §12.3, §12.5 | A3 | 已修复 |
| E | Whole-database zero/unexpected-write proof: catalog-wide digest; changed-table set == {access-event}; infra/500/authority exact delta | §8, §8.3, §12.5 | B5 | 已修复 |
| F | Lifecycle/authority/denial: single Code→action/actor/reason map; 1A filter 401 once, trace reuse, no duplicate; PA45 precedence; fail-closed; narrowing + extension cost; unreachable branch; two-sided sync tests | §6.1, §6.1.1, §6.1.2, §3.2.1, §3.2.2, §7.8, §12.2 | A1, A5, B6, B8 | 已修复 |
| G | Transaction/pool boundary & operations: minimal write txn/pool/flag decision; reject lifecycle pool vs read pool; deadline/capacity/latency/role restoration/failure mapping/operator signal; reconcile budget guards | §7.2–§7.6, §10.3, §12.4 | B7 | 已修复 |
| H | docs/14 2A: exact 45th-table dictionary + lifecycle + counts (tables/columns/append-only/closure) + every docs/14 hash/count guard; docs/14 in path inventory; not deferred | §11, §10.3, §10.4 | A4, B4 | 已修复 |
| I | Risks/citations: re-measure citations, remove stale ranges; reclassify residuals with owners; filter auth & docs/14 no longer deferred; retention/accessibility/operator risks recorded | header citation rule, §2.1, §14.1, §14.2 | A-Q5, B-Q6, B8 | 已修复 |

---

## 5. Allowed files / modules (implementation slice PA46-S1)

Exactly the paths enumerated in plan §10 (production new/modified §10.1–10.2; tests/CI/build §10.3; docs §10.4). Summary of the write boundary:
- Production new: `V021__audit_access_event.sql`, `OperationsAuditAccessEventPort.java`, `JooqOperationsAuditAccessEventAppender.java`.
- Production modified: `OperationsAuditReadService.java`, `DefaultOperationsAuditReadService.java`, `OperationsAuditReadConfiguration.java`, `OperationsAuditReadController.java`, `OperationsBoundaryFilter.java`, `OperationsWebConfiguration.java`, `OperationsSubjectReadPersistenceConfiguration.java`, `pa25-runtime-identities.sql`, `backend/pom.xml`.
- Tests/CI/build: the new unit + two new ITs; the behavioral and current-state manifest edits in §10.3; `.github/workflows/ci.yml`.
- Docs: `docs/14-…spec.md` (§11 amendment), `backend/README.md`, `docs/operations/pa25-…runbook.md` (current provisioning boundary; historical bodies byte-identical).
- No other repository path. No new role/edge/named-interface/endpoint; no OpenAPI change; V001–V020 and docs/17 byte-identical.

## 6. Changed calls / types / data flow (summary)
- `OperationsAuditReadService.list(Caller, RawListRequest)` → `list(Caller, RawListRequest, UUID traceId)` (Java port evolution; HTTP/OpenAPI unchanged).
- New port `OperationsAuditAccessEventPort.append(AccessEvent)`; `AccessEvent(traceId, occurredAt, actionCode, actorType, actorId, reasonCode)` with redacted `toString()`.
- Adapter computes canonical SHA-256 fingerprint → `SELECT audit.append_access_event(...)` under `operations_iam_role` in the dedicated read-write txn → role restoration → uuid; failure → PII-free WARN + `Failure(SERVICE_UNAVAILABLE)`.
- Service: read txn (unchanged) → pre-append budget checkpoint → append `AUDIT_READ`/`AUDIT_READ_DENIED` per §6.1 mapping → fail-closed precedence (§7.8).
- Filter: exact audit-route `UNAUTHENTICATED` → append SERVICE/null denial → original 401 (same trace); append failure → 503 (fail closed).
- DB: new append-only table + two triggers + one SECURITY DEFINER function + one EXECUTE grant; UNIQUE(trace_id) replay/conflict.

## 7. Schema / function / role / grant / ACL / default-privilege contracts
- Table `audit.audit_access_event` (9 columns; PK + UNIQUE(trace_id); action/actor/object/reason/fingerprint/lifecycle CHECKs; no FK; no secondary index; no range/precision CHECK).
- Triggers `trg_audit_access_event_immutable` (row, UPDATE/DELETE) and `trg_audit_access_event_no_truncate` (statement, TRUNCATE) reuse `audit.reject_row_mutation()` (P0001).
- Function `audit.append_access_event(uuid,timestamptz,text,text,uuid,text,text) RETURNS uuid`, SECURITY DEFINER, `search_path=audit, pg_temp`, owner `audit_owner`; argument validation (P0001 `AUDIT_ACCESS_ARGUMENT_INVALID`); INSERT ON CONFLICT DO NOTHING + locked fingerprint replay/conflict (P0001 `AUDIT_ACCESS_EVENT_CONFLICT`); never touches `audit.audit_fact`.
- Roles/graph unchanged (7 logins / 12 edges / 8 SET edges). One intrinsic grant: EXECUTE to `operations_iam_role`. No runtime table DML/SELECT; REVOKE ALL FROM PUBLIC; no ALTER DEFAULT PRIVILEGES. `audit_reader_role` stays SELECT-only on `audit.audit_fact`, no privilege on the new table. ACL set 449→450 (exactly one new counted tuple).

## 8. docs/14 edit (2A)
Per plan §11: preserve frozen 44-table blocks; add §4A.1 dictionary (9 columns), §10.6A function contract, ownership/write/grant matrix rows, §11.6 migration note, §12.9 lifecycle note; update current-state closure statements to 45 tables / 532 columns / 28 mutable-head + 17 append-only; add §13.12 incremental-closure check; clarify §10.6 "no second write function for audit.audit_fact". Frozen checks (§13.1 `-eq 44`, §13.2 coverage, §13.3 structural script, §13.4 a0 hashes, PowerShell 44/523) stay green; 8 docs/14 hash pins re-measure.

## 9. Tests / assertions
Per plan §12: unit (fingerprint/orchestration/unmapped-code fail-closed), PG16 fresh-DB ACL/constraint/append-only/idempotency/non-recursion/role-restoration (42501 runtime / P0001 owner), PG16 integration (success/denial/filter-1A/wrong-route/flag-off/concurrency/failure-injection/A2), revised PA45 delta assertions (catalog-wide changed-table set == {access-event}), mutation non-vacuity, build-registration non-vacuity, historical-reconstruction SHA pins.

## 10. Commands
- Focused: `./mvnw -B -ntp -Dtest='OperationsAuditReadServiceTests,JooqOperationsAuditAccessEventAppenderTests,OperationsAuditReadBoundaryTests,CustomerCatalogOfferReadAclBoundaryTests' test`
- Full: `./mvnw -B -ntp -Pcontainer-smoke verify`
- OpenAPI: `npm run check:s3`
- Read-only discovery sweeps: plan §10.5. docs/14 deterministic checks: docs/14 §13.1–§13.4, §13.12.
- This plan-fix gate ran only read-only hashes/inventory checks (no implementation).

## 11. Completion signals
Focused unit loop green AND full `-Pcontainer-smoke verify` green (zero skips/errors/failures) AND `check:s3` green; re-measured inventories reconciled to §10.3 with zero unexplained matches; both new IT reports present and matching CI; all non-vacuity proofs pass; V001–V020 byte-identity green; docs/14 amended and hash pins re-measured; historical PA25 digests unchanged.

## 12. Stop conditions
Any required fact absent; any need to change V001–V020/OpenAPI/docs/17 beyond the authorized docs/14 amendment; any need for a new role/edge/endpoint/named-interface; any user-visible policy/schema decision not delegated by Control/1A/2A; any unclassified residual; any historical proof that cannot stay byte-identical → stop and report rather than expand scope.

## 13. Residual risks (classified, with owners/destinations)
Per plan §14.2: R-PA46-02 (R12, later remediation unit, PA45/Security); R-PA46-05 (over-record, accepted consequence, PA46/Backend); R-PA46-06 (not WORM, independent ACL unit, PA46/Security); R-PA46-07 (broader append_fact surface / pool redesign, independent ACL unit, PA45/Security); R-PA46-08 (no read model, later work unit, PA46/Operations); R-PA46-09 (R13/R14, later work unit, PA45/Backend); R-PA46-10 (retention/purge, later work unit, Operations/Backend, docs/17 Q13); R-PA46-11 (actor/reason extension migration, security audit-conformance unit, PA46/Security); R-PA46-12 (pool capacity ceiling, capacity unit, docs/18); R-PA46-13 (metric/alert, observability unit, PA46/Operations); R-PA46-04 (defensive controller branch, accepted consequence, PA46/Backend). Reclassified fixed-in-current-slice: filter-level auth (1A), docs/14 (2A). No unclassified residual.

## 14. Completion report format (for the implementation gate)
Task label/provider/runtime; changed paths; binding inputs + hashes; schema/function/role/grant/ACL delta; docs/14 amendment + re-measured hashes; exact validation commands/exits/outputs with zero skips/errors/failures; re-measured inventories; docs decision; residual risks with owners/destinations (all classified); completion status; artifact path; next entry point (`code review`). Explicit: no production-readiness claim; V001–V020/OpenAPI/docs/17 unamended; docs/14 amended only per §11.

## 15. Gate state and boundaries
- Current gate: `plan fix` (amended cumulative plan + this fix artifact produced).
- Next entry point: `plan re-review`.
- This task stopped before re-review. No commit, push, PR, merge, approval, mark-ready, reviewer request, external comment, or implementation was performed. No source/test/migration/OpenAPI/CI/POM/README/docs/14/Control/review artifact was modified. The Controller's pre-existing Control edit was not touched.
- Remaining open questions/blockers: **none** (1A/2A resolved the prior blocking questions; all accepted findings closed at plan level).
