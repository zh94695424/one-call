# PA46 — Plan Fix 2 — GPT Fallback Closure Record

## 1. Identity, gate and recovery

- Task: `pa46-plan-fix2-gpt-fallback-20261130-01`; author runtime/provider: **Codex / gpt**; date: **2026-11-30**.
- Work unit: `PA46-operations-audit-access-event-foundation`; gate: **plan fix 2**, not implementation and not plan re-review 2.
- Binding authority: Control, “Active resume checkpoint - PA46”, its accepted goal, user decisions **1A** (filter authentication denial) and **2A** (in-band docs/14 amendment), and accepted re-review corrections. Control was read, not edited.
- Scope remains **one PA46-S1 end-to-end behavior slice**: one access-event table/function/intrinsic EXECUTE grant, service success/denial and exact-route filter denial, one shared transaction/pool design, whole-DB unexpected-write proof, and synchronized current-state evidence. Inventory breadth is dependency repair, not additional product behavior.
- Neither failed qwen attempt is a valid completion; inherited text was untrusted and reconciled against committed fix-1 and directly inspected source. No further qwen retry was attempted.

### Provider-failure evidence

| Attempt | Evidence file (outside repository) | Independently observed result |
| --- | --- | --- |
| First `pa46-plan-fix2-qwen4max-20261130-01` | `/mnt/c/Users/Administrator/AppData/Local/Temp/onecall-pa46-plan-fix-2-20261130/pa46-plan-fix2-qwen4max-20261130-01.jsonl` | 1,436,853 bytes; 358 JSONL events; 16 completed file-change events, zero `turn.completed`, one `turn.failed`. Error at event 356 / failed turn at 358: `exceeded retry limit, last status: 429 Too Many Requests`; request ID `95629b4f-1948-93e6-84ec-85b7b6fb36b3`. SHA256 `a305e405ecff8e59f35d44ddfe0c8cb8fca9cb256f3093d66cd9c8b1d5c94f82`. Partial plan only; no fix-2 artifact. |
| Sole same-provider retry `pa46-plan-fix2-qwen4max-retry1-20261130-01` | `/mnt/c/Users/Administrator/AppData/Local/Temp/onecall-pa46-plan-fix-2-retry1-20261130/pa46-plan-fix2-qwen4max-retry1-20261130-01.jsonl` | 389 bytes; four events (`thread.started`, `turn.started`, `error`, `turn.failed`); zero completed turns/file changes. Same 429 retry-exhaustion error; request ID `e72720f3-b1e7-9a6f-baff-575c6ad15ae3`. SHA256 `73503676a663deb0e1acb7458615502fb4bda38496c05ae0b3c22d74f0b44b4f`. |

**Explicit provider-switch reason:** the first qwen4max attempt and the one permitted same-provider retry both exhausted on HTTP 429. The user authorized a fresh GPT fallback against the same worktree; GPT repairs the incomplete result rather than retrying qwen or claiming its partial edits were verified.

## 2. Inputs, baseline and final cumulative artifact

Read the original prompt, gateflow/planreview instructions, Control PA46 section, both initial reviews, both re-reviews, fix-1 report, committed fix-1 plan, inherited working plan/diff, and the referenced current code/test/build/doc guards. A read-only WSL-compatible `GIT_DIR=/mnt/d/codex-call/.git/worktrees/codex-call28`, `GIT_WORK_TREE=$PWD`, `GIT_OPTIONAL_LOCKS=0` override resolves the Windows gitdir pointer without changing Git metadata.

- Current committed HEAD: `7228d34d23e577998db272a1120bc86fee54dec4` (`gateflow: record PA46 plan re-reviews`). Fix-1 checkpoint `65ea124b991c9550f794aa014e3e813d790435fd` is present in the Git history.
- Committed fix-1 cumulative plan: **118,573 bytes / 833 lines**, SHA256 `a07a32dc360968226e620b364395d4be5444f6ea16266da7b56337a3be9a0d60` (independently recomputed, not trusted from fix-1).
- Inherited partial plan: **140,839 bytes / 891 lines**, SHA256 `491a2b87e2e2f49d19efef1c004009c0d365dd329367ad5f249e340e725195d5`; inherited HEAD diff was 96 additions / 38 deletions. This is provenance, not an accepted baseline.
- Final cumulative plan: `docs/gateflow/pa46-operations-audit-access-event-foundation-plan.md`: **163,989 bytes / 1009 lines**, raw-file SHA256 **`743591171d6fce9d1b26ba08875ba133a849db8efa2dd8a359ba5fe2289be3bf`**.
- This closure artifact: `docs/gateflow/pa46-operations-audit-access-event-foundation-plan-fix-2.md`; its final raw byte/line/hash metrics are emitted in the completion report after creation. No self-referential hash is embedded here.

| Input artifact | Bytes | Lines | SHA256 |
| --- | ---: | ---: | --- |
| `docs/reviews/plan-review-20261130-180804.md` | 25,745 | 135 | `59d9d8140d234c0e7586a3a3c860c6a39fc1f80dbc8d9ce36f84b397267b6ed6` |
| `docs/reviews/plan-review-20261130-182004.md` | 63,055 | 711 | `3fe1b61db50e457c0af20536bd1fd34600a2aa3b6182829b7fb1910a7a588d76` |
| `docs/reviews/plan-review-20261130-185054.md` | 22,716 | 100 | `5f9086ab845fa615a68e85fde8f0fd036891629a47227ddadb2056964ed2d313` |
| `docs/reviews/plan-review-20261130-191254.md` | 49,932 | 259 | `bddf3ffc9dd9f50da8aa9724939affdf8a823b05dd5aa8d938635ee88cc8e731` |
| `docs/gateflow/pa46-operations-audit-access-event-foundation-plan-fix-1.md` | 31,494 | 215 | `01c02ca28236d1c97c2c791b27b64dffde977211b25f1a826526b673ba8e31a8` |

## 3. Complete accepted re-review finding closure table

Source A = `docs/reviews/plan-review-20261130-185054.md`; source B = `docs/reviews/plan-review-20261130-191254.md`. All dispositions are **Controller-accepted / addressed**, not dismissed or converted into blockers deferred to another gate. “已修复 (plan-level)” means the plan correction is complete; it does not mean code exists or an independent reviewer has passed it.

| Finding / source | Disposition | Before (committed fix-1 / untrusted partial where relevant) | After | Exact closing cumulative-plan sections | Final status |
| --- | --- | --- | --- | --- | --- |
| A-F1 / A | Accepted | Configuration test calls and dependency surfaces were outside the claimed closed inventory. | Include `OperationsAuditReadConfigurationTests`, exact constructors/calls/providers and deterministic non-null mock returns; choose singleton stub, clear success interactions before infra-failure assertion; enumerate 95 implementation paths. | §10.2–§10.3, §10.5–§10.6, §12.7, §13.1 | 已修复 (plan-level) |
| A-F2 / A | Accepted | `v020ReplaysOldAndCompleteStatesExactly` latest-upgrade result was misclassified historical 449; helper expected one migration. | `CustomerOrderReadPrivilegesIT:71` 1→2 (019→021), seven callers classified; current ACL at :95,102,106,137,179 goes 449→450. Raw V020 replay :130 remains 449 and :132 remains 19. Hostile installed rank :248 changes 21→22. | §5.3.2, §10.3 | 已修复 (plan-level) |
| B-F1 / B | Accepted | Constructor regex missed fully qualified `new`; absolute SQL history counts and latest migration deltas escaped discovery; some tests would not compile. | All 17 filter constructions (including `OperationsOrderReadBoundaryTests:474`), three direct default-service constructors, 40 list calls, 15 absolute history assertions / 14 files, 15 applied-size assertions / 14 files, and 54 migration-result sites / 17 files classified. Exact 95-path boundary, strengthened sweeps and full test-compile precede tests. | §5.3, §10.1–§10.6, §13.1 | 已修复 (plan-level) |
| B-F2 / B | Accepted | Inserting dictionary §4A inside frozen S3 scan silently made its 8/8/8 counts 9/9/9; validation omitted later docs checks. | Append §4A dictionary after existing docs/14 §16 at EOF, outside frozen scan :2138–2502; keep 8/8/8. Execute all executable docs/14 §13.1–§13.13 checks and inspect non-executable matrices/limitations; add §13.12 current totals and §13.13 isolation guard. | §10.4, §11.1–§11.3, §13.1–§13.2 | 已修复 (plan-level) |
| B-F3 / B | Accepted | New transaction bean names violated `operationsSubjectRead*` qualifier-prefix guards. | Name beans `operationsSubjectReadAuditAccessEventTransactionManager` / `operationsSubjectReadAuditAccessEventTransactionTemplate`; keep both configuration guards unchanged and explicitly validate them. | §7.3, §10.3, §13.1 | 已修复 (plan-level) |
| B-F4 / B | Accepted | Invalid-token write amplification/shared-pool starvation lacked explicit classification and bounded availability proof. | Add R-PA46-14 owner Security + Operations / docs17 Q13 and docs18; bounded 8-probe + ADMIN + OPS case: healthy exact ten events and 2/2 valid reads; forced saturation permits 0/2 valid reads, all 503, zero events, then recovery. Ten-second ceiling is an observed test criterion, not a latency guarantee. No limiter/new denial code. | §7.7, §12.4, §14.2 | 已修复 (plan-level) |
| B-F5 / B | Accepted | Evidence manifest mistakenly targeted 380 despite four excluded migrations. | Evidence manifest is 383−4=379 excluding V018–V021; catalog-offer manifest is 383−3=380 excluding V019–V021. Keep the separate customer-order historical manifest at 19 excluding V020/V021. | §10.3 | 已修复 (plan-level) |
| B-F6 / B | Accepted | Two direct pages shared one trace while tests expected a new event each; replay/conflict setup was insufficiently explicit. | `OperationsAuditFactsReadIT:252,254` use distinct page traces, one event per trace / delta two; replay uses fresh DB, fixed trace and microsecond clock, changed-content conflict is separate. EXPLAIN is a separate zero-write segment. | §4.1, §12.3, §12.5 | 已修复 (plan-level) |
| B-F7 / B | Accepted | “Supersede” versus “preserve” historical README/runbook wording was ambiguous. | Preserve every existing PA42/PA45A/PA36 historical byte; append exact `## PA46 Current Provisioning Boundary — 2026-11-30` section with 21/450/92/+1 routine markers; guards require old AND new. | §10.3–§10.4 | 已修复 (plan-level) |
| B-F8 / B | Accepted | Digest API/capture points and transient mutation evidence/restoration criterion were underspecified. | Concrete `Map<String,String> tableDigests() throws Exception`, static `Set<String> changedTables(Map<String,String>,Map<String,String>)`; preserve `inventory()` shape. Before after-seed/request and after awaited append/before cleanup. Transient appender admin-connection supplier mutates employee in a separate committed transaction; red must show two changed tables with successful response/event, then remove hook against saved legitimate candidate, empty candidate-relative diff, identical green test and implementation-artifact evidence. | §8.1–§8.3, §12.4–§12.5, §13.2–§13.4 | 已修复 (plan-level) |
| B-F9 / B | Accepted | Timeout was called two occurrences, CI anchors and section references were stale/ambiguous. | Literal is one occurrence/two splits; forbid a second service literal; budget split 8→9. Re-measure CI :3121,3130,3131,3132 and source anchors; replace stale §8.5/§6.3/§6.4 references and qualify docs/14 §13. | §7.5, §10.3, §10.5, §11, §13 | 已修复 (plan-level) |

### Additional independent reconciliation (not just inherited-patch acceptance)

- The filter placement must preserve `OperationsOrderReadBoundaryTests.statement:314–340` marker adjacency: put `auditRead` after draft classification, not between read and catalog. Keep `EXPECTED_READ`/ERROR bytes; update prefix/suffix, both full-source pins and whole/outside literal census, not “normalized” source.
- The broad historical V020 table-cut prefix occurs 14 times. Strengthen to the exact first customer-order `id` tuple before requiring uniqueness. The selected first cut and historical V019/V018 output bytes remain unchanged.
- `CustomerOrderReadBoundaryTests:57–66` historical migration manifest remains 19, SHA prefix `943375ab…`, by excluding V020 and V021; do not mechanically bump to 20.
- Restore internally consistent commit-then-respond semantics: successful service return requires an event; later serialization can over-record, never justify a false success/no event. Preserve disclosed R-PA46-05.
- Resolve README consumer census: new PA46 docs section must not introduce a backticked full Java path that changes the four-consumer guard.

## 4. Open questions, residual dispositions and preserved initial closures

| Re-review question | Final decision / closing plan section |
| --- | --- |
| A-Q1: flag-off probe reachability | `OperationsWebConfiguration:15–18` is web/profile + servlet gated, not subject-read flag gated; registrations :23/:36 survive flag-off. Missing port therefore gives fail-closed 503, not 401; §2.1 / §6.1.2 / §12.4. |
| A-Q2: direct constructor changes | Three default-service constructions including two test sites and main configuration, plus exact filter/provider inventory; §10.2–§10.3. |
| A-Q3: test port strategy | Explicit singleton mock, non-null event UUID and per-call interactions; no test-profile production bean; §10.3. |
| B-Q1: clock | Service injected `Supplier<Instant>` with system-UTC default; filter `Instant.now`; mutually exclusive write paths for a request, both truncated to microseconds. Pin service clock for replay; §4.1. |
| B-Q2: flag-off reachability | Direct annotation/registration inspection as A-Q1; no invented conditional registration; §6.1.2. |
| B-Q3: docs checks | All executable docs/14 §13.1–§13.13 including nested §13.2 checks required; non-executable matrices inspected; §11 / §13. |
| B-Q4: line anchors | Re-measured named guard symbols and line ranges, including subject migration guard; §10.3. |
| B-Q5: object domain | `object_type` is exactly the single constant `'AUDIT'`; extensions require a later migration; §3.2.1. |
| RR-B1 | Explicit R-PA46-14 plus bounded current-slice evidence; §12.4 / §14.2. |
| RR-B2 | Clock decision fixed now, not deferred; §4.1. |
| RR-B3 | Complete docs execution/inspection fixed now; §11 / §13. |
| RR-B4 | Reviewable transient mutation/restoration record fixed now; §8.3 / §13.4. |
| RR-B5 | Git objects/history independently readable with environment-only WSL override; no metadata edit and no Controller action needed for this evidence gap. |

| Initial finding (source in §2) | Closure preserved / strengthened in cumulative plan |
| --- | --- |
| A1 | 1A exact-route filter denial and unreachable service audience branch classification; §6.1–§6.1.2. |
| A2 | Two-level PA25 reconstruction with byte-stable V019/V018 and complete dependent guards; §5.3 / §10.3. |
| A3 | Fresh DB / trace-scoped events and runtime 42501 versus owner-trigger P0001 split; §3.2 / §12.3–§12.5. |
| A4 | 2A exact docs14 current amendment, historical blocks preserved; §11. |
| A5 | Closed action/reason/outcome mapping and explicit migration/mapper coupling; §3.2 / §6.1.1 / R-PA46-11. |
| B1 | Two new ITs in POM/CI, 52→54 non-vacuous include registration; §10.3 / §12.7. |
| B2 | Deterministic historical reconstruction and immutable migrations; §5.3.1. |
| B3 | Complete current-state inventory and qualified discovery; §10.3 / §10.5–§10.6. |
| B4 | Current data-model truth synchronized within authorized 2A, not deferred; §11. |
| B5 | All-table digest union and only intentional event-table exception; §8 / §12.5. |
| B6 | Filter credential-level denial persisted under 1A; §6.1.2 / §12.4. |
| B7 | Shared four-connection pool, qualifier-safe transaction boundary, decision budget and fail-closed signal; §7 / R-PA46-12–14. |
| B8 | Exact frozen actor domain, dictionary, privilege/trigger split and explicit unreachable branch; §3.2 / §6.1 / §11 / §12.3. |

**Open questions / blockers: none at plan-fix scope.** No finding is left “partially fixed”. Independent re-review has not occurred; implementation evidence remains future work, not a present pass claim.

## 5. Exact implementation inventory and independent current-state measurements

The following **95 paths** are the single PA46-S1 implementation write boundary from plan §10.6 (**88 Java**, including five planned new Java files; **seven non-Java**, including V021). This is NOT permission to edit them in plan fix 2. Read-only configuration guards and frozen historical source files are deliberately excluded from the write list; the cumulative plan names their assertions separately.

```text
.github/workflows/ci.yml
backend/README.md
backend/ops/postgresql/pa25-runtime-identities.sql
backend/pom.xml
backend/src/main/java/com/onecall/core/operations_audit/internal/operationsread/JooqOperationsAuditAccessEventAppender.java
backend/src/main/java/com/onecall/core/operations_iam/internal/auditread/DefaultOperationsAuditReadService.java
backend/src/main/java/com/onecall/core/operations_iam/internal/auditread/OperationsAuditReadConfiguration.java
backend/src/main/java/com/onecall/core/operations_iam/internal/subjectread/OperationsSubjectReadPersistenceConfiguration.java
backend/src/main/java/com/onecall/core/operations_iam/internal/web/OperationsAuditReadController.java
backend/src/main/java/com/onecall/core/operations_iam/internal/web/OperationsBoundaryFilter.java
backend/src/main/java/com/onecall/core/operations_iam/internal/web/OperationsWebConfiguration.java
backend/src/main/java/com/onecall/core/operations_iam/subjectread/OperationsAuditAccessEventPort.java
backend/src/main/java/com/onecall/core/operations_iam/subjectread/OperationsAuditReadService.java
backend/src/main/resources/db/migration/V021__audit_access_event.sql
backend/src/test/java/com/onecall/archtests/OperationsActivationReadWebTests.java
backend/src/test/java/com/onecall/archtests/OperationsAuditReadConfigurationTests.java
backend/src/test/java/com/onecall/archtests/OperationsAuditReadWebTests.java
backend/src/test/java/com/onecall/archtests/OperationsCatalogDraftWebTests.java
backend/src/test/java/com/onecall/archtests/OperationsCatalogVersionWebTests.java
backend/src/test/java/com/onecall/archtests/OperationsOrderReadWebTests.java
backend/src/test/java/com/onecall/archtests/OperationsSubjectsWebTests.java
backend/src/test/java/com/onecall/archtests/OperationsTrialPolicyReadWebTests.java
backend/src/test/java/com/onecall/archtests/architecture/CustomerBusinessNumberBoundaryTests.java
backend/src/test/java/com/onecall/archtests/architecture/CustomerCatalogOfferReadAclBoundaryTests.java
backend/src/test/java/com/onecall/archtests/architecture/CustomerEvidenceBoundaryTests.java
backend/src/test/java/com/onecall/archtests/architecture/CustomerOrderCreationBoundaryTests.java
backend/src/test/java/com/onecall/archtests/architecture/CustomerOrderReadBoundaryTests.java
backend/src/test/java/com/onecall/archtests/architecture/CustomerSubjectActivationBoundaryTests.java
backend/src/test/java/com/onecall/archtests/architecture/CustomerSubjectClaimBoundaryTests.java
backend/src/test/java/com/onecall/archtests/architecture/CustomerSubjectDetailBoundaryTests.java
backend/src/test/java/com/onecall/archtests/architecture/EvidenceRoleIvrAssociationAclBoundaryTests.java
backend/src/test/java/com/onecall/archtests/architecture/OperationsActivationReadBoundaryTests.java
backend/src/test/java/com/onecall/archtests/architecture/OperationsAuditReadBoundaryTests.java
backend/src/test/java/com/onecall/archtests/architecture/OperationsCatalogDraftBoundaryTests.java
backend/src/test/java/com/onecall/archtests/architecture/OperationsCatalogVersionBoundaryTests.java
backend/src/test/java/com/onecall/archtests/architecture/OperationsIvrSessionReadBoundaryTests.java
backend/src/test/java/com/onecall/archtests/architecture/OperationsLifecycleBoundaryTests.java
backend/src/test/java/com/onecall/archtests/architecture/OperationsOrderReadBoundaryTests.java
backend/src/test/java/com/onecall/archtests/architecture/OperationsSubjectReadBoundaryTests.java
backend/src/test/java/com/onecall/archtests/architecture/OperationsTrialPolicyReadBoundaryTests.java
backend/src/test/java/com/onecall/archtests/container/ActivationCommandRoleLeastPrivilegeIT.java
backend/src/test/java/com/onecall/archtests/container/CustomerBusinessNumberReadPrivilegeIT.java
backend/src/test/java/com/onecall/archtests/container/CustomerBusinessNumbersFixture.java
backend/src/test/java/com/onecall/archtests/container/CustomerBusinessNumbersIT.java
backend/src/test/java/com/onecall/archtests/container/CustomerCatalogOfferReadPrivilegesIT.java
backend/src/test/java/com/onecall/archtests/container/CustomerCatalogOffersFixture.java
backend/src/test/java/com/onecall/archtests/container/CustomerCatalogOffersIT.java
backend/src/test/java/com/onecall/archtests/container/CustomerEvidenceIT.java
backend/src/test/java/com/onecall/archtests/container/CustomerEvidenceReadPrivilegeIT.java
backend/src/test/java/com/onecall/archtests/container/CustomerMeFixture.java
backend/src/test/java/com/onecall/archtests/container/CustomerOrderReadPrivilegesIT.java
backend/src/test/java/com/onecall/archtests/container/CustomerOrderRoleLeastPrivilegeIT.java
backend/src/test/java/com/onecall/archtests/container/CustomerSubjectClaimsIT.java
backend/src/test/java/com/onecall/archtests/container/CustomerSubjectDetailReadPrivilegeIT.java
backend/src/test/java/com/onecall/archtests/container/CustomerSubjectsIT.java
backend/src/test/java/com/onecall/archtests/container/DatabaseRuntimeAclRbacHardeningIT.java
backend/src/test/java/com/onecall/archtests/container/EvidenceMediaReadIT.java
backend/src/test/java/com/onecall/archtests/container/EvidenceMediaReadRoleLeastPrivilegeIT.java
backend/src/test/java/com/onecall/archtests/container/EvidenceRoleIvrAssociationAclIT.java
backend/src/test/java/com/onecall/archtests/container/OperationsActivationReadRoleLeastPrivilegeIT.java
backend/src/test/java/com/onecall/archtests/container/OperationsActivationReadsIT.java
backend/src/test/java/com/onecall/archtests/container/OperationsAuditAccessEventRoleLeastPrivilegeIT.java
backend/src/test/java/com/onecall/archtests/container/OperationsAuditAccessEventsIT.java
backend/src/test/java/com/onecall/archtests/container/OperationsAuditFactsReadIT.java
backend/src/test/java/com/onecall/archtests/container/OperationsAuditReadFixture.java
backend/src/test/java/com/onecall/archtests/container/OperationsAuditReadRoleLeastPrivilegeIT.java
backend/src/test/java/com/onecall/archtests/container/OperationsCatalogDraftLifecycleIT.java
backend/src/test/java/com/onecall/archtests/container/OperationsCatalogDraftRoleLeastPrivilegeIT.java
backend/src/test/java/com/onecall/archtests/container/OperationsCatalogProductReadRoleLeastPrivilegeIT.java
backend/src/test/java/com/onecall/archtests/container/OperationsCatalogVersionRoleLeastPrivilegeIT.java
backend/src/test/java/com/onecall/archtests/container/OperationsIvrSessionReadsIT.java
backend/src/test/java/com/onecall/archtests/container/OperationsLifecycleRoleLeastPrivilegeIT.java
backend/src/test/java/com/onecall/archtests/container/OperationsOrderReadRoleLeastPrivilegeIT.java
backend/src/test/java/com/onecall/archtests/container/OperationsSubjectReadRoleLeastPrivilegeIT.java
backend/src/test/java/com/onecall/archtests/container/OperationsSubjectReadsIT.java
backend/src/test/java/com/onecall/archtests/container/OperationsTrialPolicyReadRoleLeastPrivilegeIT.java
backend/src/test/java/com/onecall/archtests/container/PostgresContainerIT.java
backend/src/test/java/com/onecall/archtests/container/ProductionDatabaseIdentityProvisioningIT.java
backend/src/test/java/com/onecall/archtests/container/PublicShareAdmissionIT.java
backend/src/test/java/com/onecall/archtests/container/SharingAdmissionRoleLeastPrivilegeIT.java
backend/src/test/java/com/onecall/archtests/container/SharingQueryFixture.java
backend/src/test/java/com/onecall/archtests/container/SharingQueryServiceIT.java
backend/src/test/java/com/onecall/archtests/container/SharingRoleLeastPrivilegeIT.java
backend/src/test/java/com/onecall/archtests/container/SubjectClaimRoleLeastPrivilegeIT.java
backend/src/test/java/com/onecall/archtests/operations/OperationsActivationReadTestProviders.java
backend/src/test/java/com/onecall/archtests/operations/OperationsAuditReadTestProviders.java
backend/src/test/java/com/onecall/archtests/operations/OperationsCatalogProductReadTestProviders.java
backend/src/test/java/com/onecall/archtests/operations/OperationsIvrSessionReadTestProviders.java
backend/src/test/java/com/onecall/archtests/operations/OperationsOrderReadTestProviders.java
backend/src/test/java/com/onecall/archtests/operations/OperationsSubjectReadTestProviders.java
backend/src/test/java/com/onecall/archtests/operations/OperationsTrialPolicyReadTestProviders.java
backend/src/test/java/com/onecall/core/operations_audit/internal/operationsread/JooqOperationsAuditAccessEventAppenderTests.java
backend/src/test/java/com/onecall/core/operations_iam/internal/auditread/OperationsAuditReadServiceTests.java
docs/14-production-data-model-and-flyway-schema-spec.md
docs/operations/pa25-production-database-identity-provisioning-runbook.md
```

### Current signature/call-site census (directly inspected)

- Filter constructors: **17** = two production + 15 test/helper constructions, including fully qualified construction. Exact current anchors:

```text
backend/src/main/java/com/onecall/core/operations_iam/internal/web/OperationsWebConfiguration.java:23
backend/src/main/java/com/onecall/core/operations_iam/internal/web/OperationsWebConfiguration.java:36
backend/src/test/java/com/onecall/archtests/OperationsActivationReadWebTests.java:60
backend/src/test/java/com/onecall/archtests/OperationsAuditReadWebTests.java:126
backend/src/test/java/com/onecall/archtests/OperationsCatalogDraftWebTests.java:61
backend/src/test/java/com/onecall/archtests/OperationsCatalogVersionWebTests.java:55
backend/src/test/java/com/onecall/archtests/OperationsOrderReadWebTests.java:115
backend/src/test/java/com/onecall/archtests/OperationsSubjectsWebTests.java:47
backend/src/test/java/com/onecall/archtests/OperationsTrialPolicyReadWebTests.java:116
backend/src/test/java/com/onecall/archtests/architecture/OperationsOrderReadBoundaryTests.java:474
backend/src/test/java/com/onecall/archtests/operations/OperationsActivationReadTestProviders.java:81
backend/src/test/java/com/onecall/archtests/operations/OperationsAuditReadTestProviders.java:75
backend/src/test/java/com/onecall/archtests/operations/OperationsCatalogProductReadTestProviders.java:64
backend/src/test/java/com/onecall/archtests/operations/OperationsIvrSessionReadTestProviders.java:85
backend/src/test/java/com/onecall/archtests/operations/OperationsOrderReadTestProviders.java:76
backend/src/test/java/com/onecall/archtests/operations/OperationsSubjectReadTestProviders.java:91
backend/src/test/java/com/onecall/archtests/operations/OperationsTrialPolicyReadTestProviders.java:72
```

- Default service constructors: **three**:

```text
backend/src/main/java/com/onecall/core/operations_iam/internal/auditread/OperationsAuditReadConfiguration.java:29
backend/src/test/java/com/onecall/archtests/operations/OperationsAuditReadTestProviders.java:67
backend/src/test/java/com/onecall/core/operations_iam/internal/auditread/OperationsAuditReadServiceTests.java:27
```

- Audit list calls: **40** = 35 service unit + two configuration + two direct integration + one controller:

- `OperationsAuditReadServiceTests.java`: `:45`, `:48`, `:50`, `:52`, `:58`, `:81`, `:86`, `:97`, `:134`, `:137`, `:143`, `:148`, `:156`, `:161`, `:169`, `:171`, `:173`, `:176`, `:185`, `:187`, `:189`, `:191`, `:193`, `:200`, `:203`, `:208`, `:210`, `:213`, `:218`, `:220`, `:258`, `:275`, `:286`, `:312`, `:342`.
- `OperationsAuditReadConfigurationTests.java`: `:50`, `:58`.
- `OperationsAuditFactsReadIT.java`: `:252`, `:254`.
- `OperationsAuditReadController.java`: `:39`.

- Current source baseline: 357 production Java + 23 resources = 380; 250 test Java; 20 migrations; Failsafe container-smoke include count 52. Planned additions make 359 production Java + 24 resources = 383; Failsafe 54; exact final test/annotation hashes must be re-measured after implementation, never guessed.
- `OperationsSubjectReadConfigurationTests:79–95` and `OperationsCatalogVersionConfigurationTests:39–44` qualifier-prefix guards remain unchanged and run in focused validation.
- `OperationsAuditReadBoundaryTests` contains one `5_000_000_000L` / two split segments; budget currently eight segments, planned nine. No second service timeout literal is permitted.
- PA25 current JSON: 449 ACL tuples, 20 history entries, no access-event routine. V021 adds exactly one counted EXECUTE tuple, not table DML or a default ACL; target 450 tuples / 21 history / 92 customer ACL tuples. The role graph remains seven logins / 12 membership edges / eight Operations SET edges.

### Every migration-result site classified

This is the full independent `migrationsExecuted` inventory (54 sites across 17 files); “no change” means deliberately target-qualified historical/zero/replay proof, not omitted discovery. Exact edited deltas are binding in cumulative plan §5.3.2 / §10.3.

| File | All current lines |
| --- | --- |
| `CustomerBusinessNumberReadPrivilegeIT.java` | 44, 47, 218 |
| `CustomerBusinessNumbersFixture.java` | 66 |
| `CustomerCatalogOfferReadPrivilegesIT.java` | 171, 312, 462, 480 |
| `CustomerCatalogOffersFixture.java` | 67 |
| `CustomerEvidenceReadPrivilegeIT.java` | 50, 51, 494, 581 |
| `CustomerMeFixture.java` | 87 |
| `CustomerOrderReadPrivilegesIT.java` | 71, 73 |
| `CustomerSubjectDetailReadPrivilegeIT.java` | 51, 414, 466, 516, 554, 572, 593 |
| `DatabaseRuntimeAclRbacHardeningIT.java` | 110, 124, 128, 145, 325, 327 |
| `EvidenceMediaReadIT.java` | 245 |
| `EvidenceMediaReadRoleLeastPrivilegeIT.java` | 135, 210 |
| `EvidenceRoleIvrAssociationAclIT.java` | 44, 562, 620, 672 |
| `PostgresContainerIT.java` | 1231, 1232, 1233, 1234, 1235, 1237, 1427 |
| `ProductionDatabaseIdentityProvisioningIT.java` | 124, 730 |
| `SharingAdmissionRoleLeastPrivilegeIT.java` | 50 |
| `SharingQueryFixture.java` | 70 |
| `SharingRoleLeastPrivilegeIT.java` | 62, 191, 204, 208, 607, 646, 680 |

Every current absolute history `"20"` assertion (15 sites / 14 files) becomes `"21"`; every current `applied()).hasSize(20)` (15 sites / 14 files) becomes 21. Exact paths/lines and individual historical exemptions are in plan §10.3, not a blanket text replacement. Main unqualified/target-qualified changes:

- `DatabaseRuntimeAclRbacHardeningIT:128,327`: 6→7; catalog-offer :462,:480: 1→2; customer-business-number :47: 5→6.
- Customer-subject-detail latest target 020→021: :466,:572,:593 5→6; :554 4→5; history size 20→21 while version-specific rank probes remain unchanged.
- Customer-evidence latest target 020→021: migration delta 3→4, applied size 20→21. Evidence-role provisioning :562 `20-applied` / target020 becomes `21-applied` / target021; three direct latest targets also move.
- Customer-order shared upgrade :71 1→2; seven callers, current ACL 449→450, raw V020 replay 449/19 unchanged; hostile next rank 21→22.
- Every frozen V001–V020 version/checksum remains unchanged. Latest name-set guards add V021; historical sets explicitly exclude it. Version-specific probes stay pinned.

### Current-state versus historical mapping / hashes

| Surface | Current amendment | Frozen historical proof |
| --- | --- | --- |
| PA25 | 20→21 history, 449→450 ACL, +one intrinsic routine EXECUTE; 92 customer ACL tuples unchanged | Reconstruct V019 first, V018 from it; raw outputs unchanged. |
| V019 generator output | New V021 removal added before old cuts | LF 96,153 bytes, SHA256 `ae0261bf90f916323bd387ca5dc314ab425576b6a17560408e9bf9fee2db7e47`. |
| V018 generator output | Existing V019→V018 transform preserved | LF 92,595 bytes SHA256 `8f02d4d4842e734f10eac0c15b431afa16eb062790773b8696ae0de67d63b451`; CRLF 96,714 bytes SHA256 `b5e4bbdea2830effbbd244f15f00d2f69a950e625cae1a4cf51559bb29eddcc9`. |
| README historical region | Append PA46 current boundary | SHA256 `fb6ab282e38c7a308ad963b9481a856682dd488ff30cc8eb412ab80f55fb3beb` unchanged. |
| Runbook historical region | Same exact PA46 current section / markers | SHA256 `8b2daec18d9d0ab5498a50d63392f0a253b82eff68822d2a04860981c80c242d` unchanged. |
| docs14 | New append-only dictionary/function/current counts 45 tables / 532 columns / 17 append-only tables; §13.12–13.13 | Historical 44/523/16 closure and S3 8/8/8 preserved. Current raw SHA256 `0a65833d202e566e56f8c11bcd27734812a62a27e8c9c5342b42301720a17b31`; LF `bd898f2978c186cf1ccc41c83807f226c6b5aeb7121bc07486748e16453c8c58`. |
| Evidence manifest | 379 excludes V018/V019/V020/V021 | Historical migration bytes fixed. |
| Catalog-offer manifest | 380 excludes V019/V020/V021 | Older ladder retains 19/18 after removing later migrations. |
| Customer-order historical manifest | Count 19 stays 19 by excluding V020/V021 | Existing historical hash remains unchanged. |

## 6. Commands, assertions, completion and stop conditions

### Performed at this gate (read-only only)

- Read current source/test/build/docs and Git baseline/diff; exact-symbol searches included qualified `new ...OperationsBoundaryFilter`, direct default-service constructors, all audit `.list` uses, SQL absolute history assertions, `applied` sizes, every `migrationsExecuted`, qualifier names, timeout/budget splits, marker consumers, POM include list and CI method/set anchors.
- Static independent verifier passed constructor/call-site inventories, migration classifications, 205 current Java file/line anchors and material guard text, 95 permitted implementation paths, flag-off annotations, docs14 dictionary 44 / S3 8/8/8, PA25 manifests and historical reconstruction hashes. Hash/source checks were performed against actual bytes, not copied fix-1 claims.
- Independently reconstructed V019/V018 scratch bytes from current PA25; no repository script or migration was modified. Source hashing is additional evidence, not a substitute for reading guard semantics.
- `git diff --check` and raw SHA256/line/byte checks; compare every pre-existing workspace file against an invocation snapshot (2,709 files), allowing only the cumulative plan to differ and only this report to be new. Private `.codex` and Control must retain their original bytes.
- No Maven, Docker, CI, npm or executable docs14 suite was run at this gate. Those commands are implementation requirements, not fabricated green evidence.

### Required implementation commands and completion assertions (not run now)

```bash
cd backend
./mvnw -B -ntp test-compile
./mvnw -B -ntp -Dtest='OperationsAuditReadServiceTests,JooqOperationsAuditAccessEventAppenderTests,OperationsAuditReadConfigurationTests,OperationsSubjectReadConfigurationTests,OperationsCatalogVersionConfigurationTests,OperationsAuditReadBoundaryTests,OperationsOrderReadBoundaryTests,CustomerCatalogOfferReadAclBoundaryTests' test
./mvnw -B -ntp -Pcontainer-smoke verify
cd .. && npm run check:s3   # OpenAPI unchanged
```

Plus plan §10.5 discovery, all executable docs/14 §13.1–§13.13 checks (including §13.2.1/§13.2.2), and explicit inspection of §13.7/§13.9 matrices, §13.10 closure, §13.11 limitations where prose is not runnable. Record each command, working directory, exit status and derived count/hash; do not execute Markdown blindly.

Completion requires the registered tests actually execute (POM 54 includes and exact CI method sets), all history/ACL/manifest counts match, frozen bytes/hashes match, docs14 current/frozen assertions both hold, all-table unexpected-write assertions and transient mutation red/green/restoration records are present, and no unrelated table or event action appears. Healthy/concurrent and saturated/recovery cases must include exact per-trace counts and stated availability outcomes. No green compile or container result is claimed by this plan-fix record.

Stop implementation if frozen OpenAPI/docs17/V001–V020 or scope must change, reconstruction differs, any source surface falls outside the exact 95-path boundary, an unexpected table changes, or a required guard cannot pass without weakening its historical proof. No silent inventory widening, new limiter, new outcome code or independent ACL redesign.

## 7. Residual list (preserved owners / destinations)

- R-PA46-02 — R12 `occurred_at` storage-range/precision class remains open for both tables (no range CHECK added). **assigned to later work unit** (separately confirmed remediation unit); owner PA45/Security; binding non-goal.
- R-PA46-05 — Event committed but response serialization fails → orphan `AUDIT_READ` (over-record, fail-safe). **accepted consequence**; owner PA46/Backend; inherent to commit-then-respond; no under-recording/false success.
- R-PA46-06 — Owner/superuser can disable triggers; append-only is trigger+privilege enforced, not WORM. **assigned to later work unit** (independent ACL/database hardening); owner PA46/Security; same class as `audit.audit_fact` (`V001:435–437`).
- R-PA46-07 — PA45 R9 write-capable principal set / broader `append_fact` EXECUTE surface unchanged; long-term pool/role-graph redesign. **assigned to later work unit** (independent ACL unit); owner PA45/Security.
- R-PA46-08 — No read path/index for access events (no read model); events are inspectable only by superuser/owner within this slice. **assigned to later work unit** if an audit-access read surface is confirmed; owner PA46/Operations; non-goal here.
- R-PA46-09 — PA45 R13 (unbounded jsonb width) / R14 (port-record stringification) unchanged for the read path; the new port record has a redacted `toString()`. **assigned to later work unit**; owner PA45/Backend.
- R-PA46-10 — **Access-event retention/purge has no owner implementation in this slice** (append-only by binding; one permanent row per request). **assigned to later work unit**; owner Operations/Backend; destination `docs/17:431` Q13 "Operations runbook and observability design" (Reviewer B RR-PA46-A). Recorded, not implied.
- R-PA46-11 — **Actor/reason domain extension** (any future SERVICE-actor denial, new reason class, or `SECURITY_AUTH_DENIED`/`SECURITY_AUDIENCE_MISMATCH` for this route) requires a CHECK-relaxing migration + mapping change; `RATE_LIMITED` 429 wiring inherits this dependency. **assigned to later work unit** (security audit-conformance); owner PA46/Security (Reviewer B RR-PA46-D, Reviewer A finding 5).
- R-PA46-12 — **Guarded-pool capacity/latency ceiling** for audit reads under the doubled transaction count (>4 concurrent reads may fail closed with 503). **assigned to later work unit**; owner capacity unit; destination `docs/18` growth/capacity inputs (`docs/18:134,245–248`) (Reviewer B RR-PA46-C). Accepted ceiling disclosed; container evidence §12.4.
- R-PA46-13 — **No metric/alert distinguishes audit-append outage from read outage** beyond the named WARN log marker (§7.6). **assigned to later work unit** (observability/security-operations); owner PA46/Operations (Reviewer B RR-PA46-B). PA46 provides the minimal PII-free log signal.
- R-PA46-14 — **Unauthenticated audit-route write amplification and shared-read-pool starvation (1A)**: each committed probe produces one permanent event, competes with valid ADMIN/OPS reads for the same four connections and can deny availability under sustained traffic. **assigned to later work unit**, owner **PA46/Security + Operations**, destination **docs/17 Q13 Operations runbook/observability and docs/18 growth/capacity inputs**. §12.4 supplies bounded exact-count and availability evidence, not an attack-resistance claim. Accepted forced-saturation ceiling: valid-read availability may be 0/2 with sanitized 503; healthy bounded phase requires 2/2. No rate limiter, second pool, queue or new denial reason is implemented here; R-PA46-10 separately owns retention and R-PA46-12 legitimate-load capacity.
- R-PA46-04 — Controller defensive `UNAUTHENTICATED` (non-`OperationsRequestPrincipal`) writes no event; unreachable via the filter. **accepted consequence** (defensive branch, accurately characterized); owner PA46/Backend; destination later Operations hardening if reached.

The two original “residuals” R-PA46-01 (docs14 reconciliation) and R-PA46-03 (filter auth rejection) are **fixed in this planned slice** via 2A and 1A; they are not deferred. Clock, docs-validation and mutation-proof re-review risks are resolved as current plan obligations, not used to hide blockers.

## 8. Boundary verification and final gate state

- Exactly two task-written repository paths: the cumulative plan and this new fix-2 record. The inherited partial plan edits are included in the cumulative result, not discarded without reconciliation.
- Invocation state had modified cumulative plan and a pre-existing zero-byte untracked `.codex` private file. Although recovery instructions anticipated Control/private state, **Control was not dirty in the actual invocation**; do not misreport it as changed. Its raw invocation and final SHA256 is `bca842a4ebbf491778789673badf106ad1acde6951c3a3bedf718bf16dd1545b` (3,241,366 bytes / 9,489 lines), unchanged.
- **Observed verification: PASS.** Whole-workspace raw-file comparison of all 2,709 pre-existing files found only the cumulative plan modified, only this fix-2 record added, and no deletion. All other 2,708 pre-existing hashes, including private `.codex`, Control, reviews, fix-1, source and docs, are identical. Git status confirms modified plan, new fix-2 record and unchanged pre-existing untracked `.codex`; `git diff --check` passes. The final untracked report is also checked against an empty file with `git diff --no-index --check`; both final artifact metrics are emitted in completion.
- Source, tests, migrations, OpenAPI, CI, POM, README, docs14, docs17/18, Control, fix-1 and all review artifacts remain untouched. No staging, commit, branch creation, push, PR, merge, approval, reviewer request or external comment; no implementation or re-review was performed.
- **No plan-fix blocker or open question remains. Stop here before plan re-review 2.** This is an author's closure, not independent approval, production readiness or permission to skip the next gate.
