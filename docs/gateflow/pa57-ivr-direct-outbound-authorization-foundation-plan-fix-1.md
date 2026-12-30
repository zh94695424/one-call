# PA57 Plan Fix 1 — Accepted Review Corrections

## 1. Task, authority and boundaries

- Task/provider: `pa57-plan-fix1-gpt-20261229-204421`; sole GPT/high plan-fix author; 2026-12-29.
- Workdir: `/mnt/c/Users/Administrator/.codex/worktrees/pa57-ivr-direct-outbound-authorization-foundation/codex-call`; branch: `codex/pa57-ivr-direct-outbound-authorization-foundation`; inspected entry HEAD: `8df9e1ef8e3618c28c00166b552be87a7d323957`.
- Binding authority: active PA57 Control, including its accepted A1/A2/A3 findings and actual Reviewer B provider correction. B ran through `claude-agent-run --provider mimo26flash`; its artifact's `gpt56terra` label is not the actual provider. No Control/review metadata was edited.
- Read the complete current plan, both accepted reviews, active PA57 Control, relevant filter/configuration/test constructor consumers, reservation owner/interface, affected contracts/migrations, and source/POM/CI inventory definitions.
- This is a plan correction only. Preserve the confirmed goal and one end-to-end S1, frozen request/response/replay/Outbox contracts, and no implementation, migration, OpenAPI, owner API/implementation, production-provider or role/grant expansion.

Exactly two authorized output paths:

1. EDIT `docs/gateflow/pa57-ivr-direct-outbound-authorization-foundation-plan.md`.
2. ADD `docs/gateflow/pa57-ivr-direct-outbound-authorization-foundation-plan-fix-1.md` (this artifact).

The pre-existing untracked `.codex` is not an output and remains untouched. Linux Git inspection used the existing explicit `--git-dir=/mnt/d/codex-call/.git/worktrees/codex-call71` and `--work-tree` mapping; the Windows `.git` pointer was not repaired, and no index/branch operation was requested.

## 2. Finding-by-finding disposition

| Accepted finding | Exact plan changes | Status / future proof obligation |
| --- | --- | --- |
| A1 / PA57-PR-A1, High: canonical direct route blocked by customer filter | §2 records actual filter ordering and customer-filter route gap. §3 adds `backend/src/main/java/com/onecall/core/customer_iam/internal/web/CustomerBoundaryFilter.java`; §3.1 pins its LF prehash. §4.1 requires an independent customer-side exact canonical REQUEST POST bypass, without `core.ivr.internal`, wildcard, attribute trust or altered audience/filter ordering. §§8.1/8.3 and §11 require full-chain evidence and preserve historical assertions. | Addressed in plan, not runtime-verified. Strengthen existing `admitsOnlyExactDirectPostAndCanonicalCallId` and `mapsDirectSuccessAndEveryNormalNoDialOutcome` within the eight existing planned direct web identities: Available verifier, valid authenticated body/facts, real `IvrBoundaryFilter -> CustomerBoundaryFilter -> controller`, canonical200/controller once; aliases/query/non-POST404/controller never. Independently exercise customer bypass rejection to avoid IVR-first rejection hiding a broadened customer predicate. Preserve context/encoding and all other routes. |
| A2 / PA57-PR-A2, High; duplicate MiMo B finding 1 | §3 adds `backend/src/test/java/com/onecall/archtests/IvrActivationConfirmConfigurationTests.java` for constructor/provider plumbing only. §3.1 adds its LF prehash; §§3/8.1/8.3/10/11 reconcile the exact 42-file write set and 19 inverse entries. §8.3 explicitly retains `preservesCustomerTrialAndResolveConfiguration`, all six existing configuration identities and every assertion, including no IVR-internal import/wildcard. | Addressed in plan. Supply the direct ObjectProvider at the existing constructor call; no compatibility-overload alternative or extra test identity is required. All actual filter constructor consumers are now allowlisted. The configuration class was already selected in §10.1, so adjacent counts remain 26/166, not 27/172. B's duplicate is closed by the same plan correction, not counted as another path/method. |
| A3 / PA57-PR-A3, Medium: unchanged owner masks reservation unique error | §§6.2–6.3 restrict retry to genuine structured PostgreSQL23505 for `uq_ivr_decision_call_purpose` or `uq_ivr_decision_source`, only after whole rollback, at most two attempts. Keep reservation owner/interface unchanged. §§8.1–8.2 strengthen existing service/repository/architecture and native concurrency/rollback assertions. §9 requires the docs14 overlay to record the distinction. | Addressed in plan. `uq_usage_reservation_call` and every reservation-owner technical/uncertain failure are full-rollback safe503/integrity failures, never a normal denial fabricated from an exception and never reauthorization/second reserve. Native proof distinguishes isolated real constraint SQL from owner exception visibility; it does not claim the direct service can observe the swallowed name. |

### Owner reachability and SQL rationale

The existing owner locks the selected balance, checks the call's reservation, then inserts. Cooperating direct requests already hold caller/subject advisories and session/call FOR UPDATE locks, so duplicate same-call insertion is normally unreachable through that protocol. The reservation unique is still a DB backstop, not a promised service retry signal. A real SQL failure aborts PostgreSQL; the owner's finally then attempts `SET LOCAL ROLE ivr_role`, which can fail with 25P02, mark rollback-only and replace the original error with cause-free unavailable. The outer service cannot roll back inside that finally or recover a reliably named reservation23505 without forbidden owner changes.

The existing `balanceContentionAndNamedUniqueRacesNeverDoubleReserve` must prove serialization and genuine decision/source backstops plus exact retry bounds, and verify the reservation unique independently with real fixture SQL. `technicalReservationFailureRollsBackWholeTransaction` and `roleRestorationFailurePoisonsWholeTransaction` prove real owner SQL/role-restoration failure, no partial balance/reservation/decision/Outbox/audit, no category-2 freeze and no retry. Commit-ack reconciliation remains read-only proof of the exact original, never another write; owner uncertainty does not become a retry path.

## 3. Nonblocking open questions resolved

- **Typed allocation:** §§5.3/6.2/8.2/9 use only existing `IvrCallUsageReservation.Denial`: `NONE` continues only with coherent success fields; `NO_AVAILABLE_ENTITLEMENT` maps to GUIDE_PURCHASE / NO_AVAILABLE_ENTITLEMENT; `DATA_INTEGRITY` maps to REJECT / DATA_INTEGRITY. Returned reservation denials roll back the tentative savepoint before refusal freeze; preview denials have no tentative writes. No `ALLOCATION_*`, extra detail/payload field, owner API change or exception-to-denial conversion is authorized. Existing DATA_INTEGRITY is the accepted typed allocation/integrity vocabulary for S1.
- **Internal callee projection:** §§5.2/9 explicitly require the future docs14 PA57 overlay to reconcile §10.14's generic “masked callee” sentence: frozen A1/OpenAPI allows internal-only successful `authorization.calleeNumber`; redacted projections omit the entire authorization object. No `calleeMasked` field, customer projection, frozen-registry/table edit, historical-overlay rewrite or OpenAPI change. The customer bypass does not confer customer authentication/authorization.
- Confirmation key/content negotiation, policy values and key custody remain unavailable provider/owner inputs, not blockers requiring new PA57 scope. No production key or policy choice is made here.

## 4. Corrected exact arithmetic

| Inventory | Recomputed result / reason |
| --- | --- |
| Closed future implementation write set | 10 new production + 6 edited production + 12 new test Java + 6 edited test Java + 4 build/CI + 3 docs + 1 completion artifact = **42**, formerly 40; only the customer filter and confirmation configuration test were added. |
| Edited-existing inverse registry and §3.1 anchors | 6 production + 6 tests + 4 build/CI + 3 docs = **19**, formerly 17. Expanded allowlist EDIT paths equal exactly the 19 §3.1 table paths. New paths: 10 production + 12 tests + 1 completion artifact = 23; 19 + 23 = 42. |
| Touched implementation Java paths | 16 production (10 new + 6 edits) + 18 test (12 new + 6 edits) = 34; with 7 build/CI/docs and 1 completion artifact, total42. Edits do not add source files. |
| Production/resources/migrations | Baseline440 Java +10 = **450**; resources27 unchanged; main467 +10 = **477**; migrations24 unchanged; OpenAPI49 operations unchanged. |
| Test source files | Baseline306 +12 = **318**. The twelve are 7 unit/architecture +4 IT +1 annotation-free fixture. |
| Unit classes/methods | 177 +7 = **184**; 1532 +56 = **1588**. Existing tests gain no identities. |
| Native classes/methods | 69 +4 = **73**; 984 +40 = **1024**. |
| New methods / combined executed inventory | 56 +40 = **96** unchanged names; 184 +73 = **257** classes; 1588 +1024 = **2612** methods (baseline246/2516). |
| Annotation lines / POM / Python helper | Source annotation scan2517 +96 = **2613** (one above method total, as in baseline); Failsafe69 +4 = **73** includes; helper **91** identities unchanged. No annotation/helper test execution was performed. |
| Focused existing / new unit selection | Existing **26/166** already includes the confirmation configuration class; new **7/56**; together **33/222** unchanged. Existing native regression selection **12/180** unchanged. |
| Web and CI probe identities | Eight new direct web method names retained, assertions strengthened only. JAR direct probes remain11 per error path ×2 = **22**; unavailable503 JAR probes are not a substitute for Available-verifier full-chain200 web proof. |

All active write-set/inverse prose, boundary assertions and completion/stop conditions now use 42/19. The still-valid 40 native methods, PA51/PA52 historical40 counts, docs/17, hashes and line references are not stale write-set claims. No executable source/POM/CI inventory was edited during this plan-fix.

## 5. Read-only hashes, counts and validation

LF SHA256 means CRLF-to-LF replacement only, with no whitespace/EOF repair. The newly enrolled pre-PA57 anchors, computed from actual current files, are:

| Current predecessor path | Lines | LF SHA256 |
| --- | --- | --- |
| `backend/src/main/java/com/onecall/core/customer_iam/internal/web/CustomerBoundaryFilter.java` | 295 | `5f660b7bec81f1e10b14f8561d1bb4fe9ce4427afefcf812c8dec00120cd73f4` |
| `backend/src/test/java/com/onecall/archtests/IvrActivationConfirmConfigurationTests.java` | 106 | `a552022052fd0e3cca32efda5ccf89fba4bee430fcc28b0215c87b243409c3b9` |

Bounded validation performed, not runtime tests:

- Verified entry HEAD/branch through existing metadata and initial status: only pre-existing untracked `.codex`. No Git pointer repair, stage, commit or branch creation.
- Expanded §3 literal prefixes/filenames; checked row counts, exact42 unique paths, 19 existing edits and 23 future additions, path existence/nonexistence and inverse/anchor set equality. Independently recomputed every one of the 19 §3.1 LF prehashes, all matching. Rechecked additional V005/V006/V007/V024, OpenAPI raw/LF and provisioning LF anchors against actual files.
- Enumerated actual source files, ordinary Java test identities, annotation lines, POM Failsafe includes, Python `def test_` identities and OpenAPI operation IDs. Recomputed focused selections from the actual command lists. Compared all planned56 unit +40 native method names with the entry plan: unchanged.
- Checked all actual `new IvrBoundaryFilter(...)` consumers: production `IvrWebConfiguration`, resolve web tests, activation web tests and activation configuration tests are now in the future write set. Confirmed customer registration order and no-IVR-internal assertion; confirmed the three-value owner Denial and owner's finally/rollback-only behavior.
- Final self-checks: bounded whitespace/diff check and exact-two-output-path comparison against entry HEAD, preserving `.codex`; no stale active40-file/17-inverse claims. Final artifact hashes are reported in the task completion rather than attempting a self-referential hash here.

Fixed plan: 481 LF lines; raw and LF SHA256 `1f8800f1a32bb981f4e0c8e7f4e00d41e813fdefbc4baae748e757c2321dd394` (LF output). This artifact's line count and raw/LF hashes are supplied at final completion.

Accepted input artifact hashes (actual raw bytes, also LF for these two reviews): A `2e452e8033b4e02a233fd197f727de72c44d8cfbd0e9785b7b527dd064053c17`; B `9b3b77b1d49770c9ad3913e154e5d25d63b938a3168d7c59fdeb338eb65e58f3`. Reviews and Control remain unchanged; B's actual-provider correction comes from Control, not an edit to review history.

## 6. Residuals and next entry

All accepted findings are addressed in the plan only; independent reviewers still determine plan sufficiency. Implementation/compile/full-chain/real-PG16/rollback/CI/JAR evidence is unexecuted, not green. Noncooperating role SQL, provider/key negotiation, production policy, external dialing/B-leg exactly-once, settlement/media, hosted final-head CI and production acceptance retain their existing owners and exclusions. Native cooperating-lock proofs must not be represented as proof against every arbitrary SQL writer. Worktree portability remains bounded by the existing explicit Git mapping.

Next entry: **`independent plan re-review`**, dispatched separately by Controller after validating these artifacts. This author does not enter or dispatch re-review, approve the plan, mark ready, implement, modify any source/test/CI/contract/Control/review path, run Maven/container/JAR/helper tests, stage, commit, push, open a PR, merge, request reviewers or comment externally. No implementation or external action was performed.
