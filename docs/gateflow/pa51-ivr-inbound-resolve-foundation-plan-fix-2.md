# PA51 IVR inbound resolve foundation — cumulative plan fix 2

Status: **READY FOR PLAN REVIEW**. Bounded plan-fix disposition only; not accepted, approved, implemented, deployed or production-ready. Fresh independent A/B re-review and Controller adjudication remain required.

- Date: 2026-12-14.
- Runtime/provider: Codex CLI / GPT.
- Task/runtime label: `pa51-inbound-resolve-plan-fix2-gpt-20261214-01`.
- Work unit: `PA51-ivr-inbound-resolve-foundation`.
- Starting commit: `8435a40fd76c63a0563119eb5e3816d3806890ef` (verified with the supplied managed Git environment).
- Authority: complete current PA51 Goal Confirmation, renewed minimal-V024 scope, and initial A/B plan-review intake/adjudication in `docs/gateflow/project-execution-control.md`. Historical work-unit authority does not widen this task.
- Review intake read: `docs/reviews/plan-review-20261214-192038.md` (A) and `docs/reviews/plan-review-20261214-191707.md` (B). All four material findings were already accepted by Controller; this artifact resolves the plan, not the independent review verdicts.
- Authored paths: revised `docs/gateflow/pa51-ivr-inbound-resolve-foundation-plan.md` and this new cumulative artifact only. Fix 1 and both reviews remain untouched historical evidence.

## 1. Cumulative disposition and preserved boundaries

| Finding | Disposition in this plan gate |
| --- | --- |
| `PA51-PLAN-B1` — original callerless-parent blocker | Remains resolved **in plan** by the confirmed exact V024 plus application transaction. This fix explicitly corrects any stronger schema-origin/reciprocal inference: V024 is structural; verified origin and identical real session/call/immutable decision are application-transaction invariants with classified direct-writer residual R6. No renewed schema authority is invented. |
| `PA51-PR-F1` — A high, exact existing-test edit map | Resolved in plan: corrected six named rows, closed the additional identity/CI/manifest consumers, split live current proof from unchanged reconstructed-predecessor proof, and specified current/inverse tamper negatives. S1 execution evidence remains pending. |
| `PA51-PR-F2` — A medium, PA25 versus separate PA51 LOGIN | Resolved in plan: PA25 apply/check before or independently of the separate credential; after its three external edges exist, unchanged PA25 topology rejects. PA51 startup/current-transaction validator is authoritative for that credential. README/runbook obligations and bounded negative evidence are explicit. |
| `PA51-PR-F3` — B high, structural V024 versus verified parent | Resolved in plan under Controller's accepted application-only disposition: sole authorized callerless writer, direct-role committed residual probes, bounded read-only integrity scan and runtime/release owners. Residual capability is retained and classified, not falsely described as DB enforcement. |
| `PA51-PR-F4` — B medium, hardcoded Git metadata | Resolved in plan: require Controller-supplied variables, fail closed if absent, assert supplied worktree and Git top-level equal the current evidence workspace before diff/status. No managed directory literal or pointer repair. |

The original goal, non-goals, seven actions, trust boundary, replay-before-effects, same-task atomic claim/link/reservation/freeze, owner transaction/lock order, savepoint versus whole rollback, encrypted frozen decision, privacy constraints and one behavioral S1 remain unchanged. The exact implementation allowlist remains **112 unique paths = 42 new + 70 existing** (26 new production Java, one V024, 15 new test/support files). Duplicate BusinessNumber/SubjectDetail descriptions were consolidated without adding/removing a unique path. No new test method, annotation, class, resource, role, grant, trigger, table, production scanner or second behavioral slice is proposed by this fix.

## 2. F1 — evidence and exact accepted edits

Evidence was checked against actual source, not inferred from the old plan row descriptions:

| Source / baseline anchor | Verified fact and accepted resolution |
| --- | --- |
| `backend/src/test/java/com/onecall/archtests/architecture/OperationsCatalogDraftBoundaryTests.java:35` | Lines35–49 retain historical raw OpenAPI/PA25 Map pins; line47 hashes live PA25 against pre-PA518e6b…; line49 proves older5e7e…. Row now permits strict current PA51 validation followed by inverse/restored-byte comparisons to both unchanged old hashes, as well as393/276→419/291 source/test counts. |
| `backend/src/test/java/com/onecall/archtests/architecture/OperationsCatalogVersionBoundaryTests.java:23` | Same live PA25/predecessor split at35/37 and historical Map pins27–32. Same accepted reconstruction, separate current evidence and inventory changes; no old hash substitution. |
| `backend/src/test/java/com/onecall/archtests/architecture/CustomerOutboundCallTaskBoundaryTests.java:435` | Checked PA50_DOC_HASHES, preS3Documentation441, prePa50Source457, preS3Pa25474 and its exact23→22/452→450 inverse. PA51 reconstruction precedes those old checks. Live doc assertions510–517, docs14 hash593 and PA25 hash603 now validate current bytes first and compare restored bytes to unchanged old pins. PA25 tamper probes608–610 must throw through strict current validation/inverse, not trivially differ from an obsolete live hash. |
| `backend/src/test/java/com/onecall/archtests/architecture/CustomerOutboundCallTaskBoundaryTests.java:497` | Current419-entry digest509 is genuinely live, not only an old PRE_MANIFEST. Keep CURRENT_MANIFEST_HASH4efa8c… as reconstructed419 evidence, and add separate current446 manifest proof in PA51 registry. PRE_MANIFEST1039e5… stays exact. Physical POM includes558 advance61→65; current constants559 advance159/1424/61/904→168/1478/65/944. Historical66-path REGISTRY/PA50 plan checks do not change. |
| `backend/src/test/java/com/onecall/archtests/architecture/OperationsTrialPolicyWriteBoundaryTests.java:97` | The physical migration-directory file count is live23, so it must become24. V022 content assertions do not change. Line100 current production/test/constants advance; historicalBytes27/prePa49Source57 compose PA51-before-PA50-before-PA49 with unchanged historical raw/LF evidence. Removed the row language that forbade this required count change. |
| `backend/src/test/java/com/onecall/archtests/architecture/CustomerBusinessNumberBoundaryTests.java:74` | Actual edit is only live PA25 `history) <> 23`→`history) <> 24` at75. No local migration manifest/set edit exists.452 ACL, V015 content/checksum and frozen hashes stay unchanged. |
| `backend/src/test/java/com/onecall/archtests/architecture/CustomerSubjectDetailBoundaryTests.java:87` | Same exact live PA25 history-token edit at88; preserve452 ACL and fixed V016/V017 evidence. Removed the inaccurate migration-set/manifest description and duplicate row. |
| `backend/src/test/java/com/onecall/archtests/architecture/CustomerCatalogOfferReadAclBoundaryTests.java:134` | Live393 Java/26 resources/419 main and4b776f… manifest140 require separate current419 Java/27 resources/446 main proof and restored419/unchanged old digest. Retain383/ba3799… predecessor. Current method identities145–160 see all2422 methods/2423 annotation lines; remove exactly94 PA51 additions before unchanged2328-identity581917… proof, then retain unchanged2130/565ebc… older proof. Line159 live CI tokens advance, historical1127/738/1866 do not. |
| `backend/src/test/java/com/onecall/archtests/architecture/CustomerOrderCreationBoundaryTests.java:109` and `backend/src/test/java/com/onecall/archtests/architecture/CustomerOrderReadBoundaryTests.java:73` | Checked physical POM count and actual live CI string assertions: method totals, annotation scan, XML totals, unit/container classes and includes require the exact current replacements in plan §7.5.1. Historical PA41/PA40a and earlier tokens stay untouched. Current migration filename/source/test assertions also advance as mapped. |
| `backend/src/test/java/com/onecall/archtests/architecture/EvidenceRoleIvrAssociationAclBoundaryTests.java:173` | Checked live23 migration filename set and179 live CI identities/counts. Append exact V024/current24 and advance only current tokens;452 ACL, frozen prefixes, historical totals and method identities remain. |
| `backend/src/test/java/com/onecall/archtests/architecture/OperationsIvrSessionReadBoundaryTests.java` and `backend/src/test/java/com/onecall/archtests/container/OperationsIvrSessionReadsIT.java` | Checked currentPins/binary-digest and temporary historical projections named in the existing map. They remain pre-PA51 proofs through exact reconstruction, with independent live24/current registry evidence. No replacement of old pins or indiscriminate latest-target conversion. |
| `.github/workflows/ci.yml:2014`, `.github/workflows/ci.yml:3035`, `.github/workflows/ci.yml:4029`, `.github/scripts/ci_validation.py:25`, `.github/scripts/test_ci_validation.py`, `backend/pom.xml` | Checked PA25 historical inverse, live source/CI/XML inventories, JAR migration count/hash/equality, script current constants and Python workflow-body fixtures. Validate current PA25 before inverse024/count24→23, then retain existing PA50 inverse. Add exact V024 JAR entry/hash/current24; keep all23 predecessor/dependency/firewall pins. Update only current inventory/intentional current workflow fixtures. |

Changed plan: §7.5 named rows, new §7.5.1 exact accepted hunk/evidence table and negatives; §§8.1–8.4/9 retain exact method arithmetic and mandatory focused/unfiltered gates. Both Draft/Version rows now explicitly authorize necessary live-hash changes, not “inventory only.” TrialPolicyWrite97 is explicitly a live count, not frozen history.

Current-mode PA51 validation requires independently pinned accepted **post-PA51** bytes before inversion; inverse-helper acceptance of an independently pinned predecessor cannot let missing live edits pass. Exact original LF/raw hashes remain unchanged. Current hashes are to be independently computed from accepted S1 bytes and registered separately, not fabricated in a planning artifact. Tests reject current tamper both inside/outside allowed hunks, altered/restored predecessors, missing/duplicated/altered inverse hunks/markers, missing/wrong/duplicate identities and V024, unlisted paths, and count-correct wrong-resource/hash substitutions. LF/CRLF testing preserves each original raw-versus-LF policy. No old expected hash is repinned or weakened.

## 3. F2 — topology sequencing and authority

Checked `backend/ops/postgresql/pa25-runtime-identities.sql:4018` and4090–4118: every membership touching boundary roles is checked; the allowed external member for the three PA51 roles is PA25's fourth slot, and the expected topology has12 edges. The separate LOGIN adds three inadmissible edges. Checked PA50's disposable LOGIN pattern in `backend/src/test/java/com/onecall/archtests/container/CustomerOutboundCallTaskFixture.java:39`, the current repository catalog-identity/witness validator, `backend/README.md:291` and the runbook's historical PA50 section at148.

Changed plan §5.1 and both README rows/runbook row in §7: PA25 apply/check is defined for its own graph and runs before/independently of separate PA51 provisioning. Afterwards, expect `PA25_TOPOLOGY_REJECTED`; do not claim PA25 validates that credential, add a fifth slot, relax topology or erase failed evidence. Application startup and every current transaction validate the exact separate three-role credential. PA25 expected_history alone advances; four slots, graph, grants,452 ACL oracle and script apply/check semantics stay unchanged.

Bounded future evidence is assigned inside existing planned `preservesIndexesForeignKeysAndAllRuntimePrivileges` and `admitsOnlyExactRuntimeRoleClosure`: PA25 apply/check passes before the fixture LOGIN, then both reject after its three edges, with no persistent partial repair/mutation. PA51 startup/current-transaction validation independently accepts the exact credential and rejects drift. README/runbook must state identical sequencing/authority and negative-evidence obligation. R7 assigns Database/SRE/Platform/Backend deployment ownership; this is not production provisioning.

## 4. F3 — application invariant, direct-role probe and scan

Checked `backend/src/main/resources/db/migration/V005__ivr_task_session_call.sql:93` (session caller/trust shape),153 (call columns/checks),337 (decision shape/unique call-purpose),453–510 (immutability/terminal guards),581–594 (unchanged SELECT/INSERT and column UPDATE grants),667–698 (one-way session/call FKs), and V006 reservation call identity. V024's two predicates reference caller-triplet cardinality/status only. They cannot attest ingress, require a particular end_reason/session trust, or require a reciprocal decision.

Changed plan §§2.2–2.4: `DefaultIvrInboundResolveService` is the sole authorized callerless writer; it verifies ingress and commits the identical real session/call/frozen REJECT/CALLER_UNTRUSTED decision atomically. Repository writes serve that transaction, not a second authorized ingress. V024 only admits the necessary structural shape. All other production/direct-role callerless writers are unauthorized, despite retained SQL capability.

Plan §2.4 and §8.4's already-listed `requiresRealCallAndSessionParentsForFrozenRejection` now require direct-ivr_role adversarial **commits** under no-decision/alternate-end-reason/trusted-session/incompatible-decision scenarios. Structurally successful commits are expected residual evidence; SQL rejection is not fabricated. A separate committed read-only transaction must detect incompatible rows and leave a proper service-created triplet clean. Missing-parent FK, append-only and ACL negatives remain.

The current PA51 runbook row requires the concrete §2.4 read-only query: at most1000 callerless rows per UUID-keyset page,2000ms statement timeout, empty initial cursor (includes zero UUID), UUID/count-only output, no repair or new ACL/schema/service. It flags missing/incompatible session/call/decision and callerless usage-reservation state. Continue until an empty page and report completeness/timeouts; per-page snapshots are not a perpetual or whole-run snapshot guarantee. A compatible forged triplet may pass: the query cannot authenticate origin, decrypt or prove the verifier was called. Runtime verifier/codec/identity checks remain authoritative.

Changed plan §§7.4–7.5/8.2/8.4/10 and residual R6 explicitly assign Backend/IVR runtime enforcement; Database/IVR/Backend external-writer inventory and malformed/orphan triage at the release integration gate; Database/SRE bounded operator scan/evidence. An unknown/unapproved writer or nonzero/incomplete unresolved scan blocks deployment. This accepted application-only boundary is not a claim of database prevention, a new scanner service or an unresolved plan-scope conflict.

## 5. F4 and Reviewer A questions

Plan §9.2 now consumes Controller-supplied `GIT_DIR`/`GIT_WORK_TREE`, aborts on either missing variable, exports them, compares canonical supplied worktree and `git rev-parse --show-toplevel` to `pwd -P`, then permits diff/status. No literal managed Git directory, metadata repair or fallback remains. Positive preflight and negative absent/mismatched-input checks are recorded below.

Reviewer A questions are closed in plan without widening scope:

1. §2.3 step4 and §§5.3/8.4 explicitly create a fresh callerless session **already REJECTED**. It is not docs14 §4.24's fresh transition of a never-confirmed session for suspension/competition. That inbound-session subsection receives no new schema/design edit.
2. V024 row and witness say exactly **13 LF-terminated lines**, not14. Fence bytes are unchanged.
3. BusinessNumber/SubjectDetail rows now describe their actual live PA25 history-token assertions, not nonexistent local migration manifests.
4. The existing docs14 §7.5 row's caller-HMAC immutable-origin inclusion and removal of unconditional task_id immutability remain within Controller-confirmed directly necessary `ivr.call_record` errata. Existing guarded reciprocal NULL→task assignment is unchanged; no broader docs14 cleanup or inbound-session expansion is authorized.

## 6. Unchanged V024 and predecessor witnesses

The revised plan §2.1 remains the **sole complete migration SQL fence**. This artifact adds no second migration body. Byte-for-byte comparison against the pre-edit extracted fence passes.

| Property | Unchanged value |
| --- | --- |
| Future filename | `V024__ivr_callerless_rejected_call.sql` |
| Bytes / lines | **529 UTF-8 bytes / 13 LF-terminated lines**, no BOM/CR, final `RESET ROLE;` plus one LF |
| Flyway line CRC32 | signed **-286515914**, unsigned **4008451382** |
| LF SHA256 | `5e2f224d9bbae17532e4722fc08fdd31e2269e57d345c680202f64e4eb8ae006` |
| Structural accounting | Three caller attnotnull flags cleared; two immediate validated CHECKs; no named constraint drops/recreates; original formats/time/terminal/immutability/FKs/indexes/roles/ACLs unchanged |
| Current history requirement | rank24 /024 /SQL /success /`ivr callerless rejected call`;23 immutable predecessors remain exact |

All23 predecessor line-CRC/LF-SHA rows in plan §7.6 were recomputed from actual existing migration bytes and match. Whole-repository raw-byte before/after comparison independently protects raw immutability; LF checks alone are not treated as raw proof. No migration file was created or edited. Current physical migration count remains23 at this plan gate;24 is a future S1 requirement.

Independently recomputed pre-PA51 LF pins remain docs14 `4c1a823d5a989d274fbd4eff0bbf3250bbb3ca80ccf85d25d6226d01a86f895f`, PA25 `8e6b7df6b00e7a5eec9e0e19ecde6157c19a7f30b5c4a2456e88004b57f51c6c`, README `54e0239ba1caa9c928648bfb54b36483f3829665f4d4707d15490b2cbefb7344`, runbook `e79688d720e2abe92a7ffc3e44aabe4eaa86dabbd736221bf0109da454f764c4`. Their actual CRLF raw hashes were captured separately; no normalization or repinning of these files occurred.

## 7. Validation at this plan gate

- Verified starting HEAD and workspace using only the supplied managed Git environment; initial authored tree was clean, with pre-existing untracked `.codex` excluded and untouched. Captured a2933-file raw-byte baseline excluding private `.codex`/Git metadata for final exact-path comparison.
- Re-extracted the sole V024 fence, compared exact bytes to the pre-edit fence and recomputed529 bytes/13 LF/CRC/SHA. Recomputed all23 predecessor witnesses; no V024 file exists at this gate.
- Parsed §7's exact path union: unchanged112 unique paths,42 new/70 existing,26 new production Java+V024+15 test/support. No implementation allowlist expansion.
- Read-only source inventory verified baseline159/1424 unit,61/904 integration,2329 annotation lines,393 production Java,276 test Java,26 resources and61 POM includes. Planned deltas remain9/54+4/40, yielding168/1478+65/944,233/2422 total,2423 annotations,419 production Java,291 test Java,27 resources,446 main files and65 includes. No additional method is needed for the fixes.
- Executed the plan's exact Git preflight/diff/status block successfully in this workspace. Missing GIT_DIR, missing GIT_WORK_TREE and mismatched supplied worktree each exited nonzero before status output. Git top-level equality is required independently of supplied-worktree equality.
- `git diff --check` passed. Final raw-byte comparison found exactly the two authorized authored paths; all2932 other baseline files, including23 migrations, reviews, Control, fix1, source/tests, README/runbook and CI, were unchanged. The pre-existing private `.codex` entry remains excluded/untouched. No stage/commit/push/PR/issue/external action, subagent or Controller-file edit occurred.
- **Not run / not claimed:** Maven/JUnit/PostgreSQL16/Docker, migration execution, direct-role runtime probes, read-only query execution against PostgreSQL, PA25 provisioning, OpenAPI/npm, CI/JAR/firewall suites or deployment validation. Their planned focused and unfiltered commands/owners remain mandatory for S1; plan-level static checks are not their substitute.

## 8. Residuals, owners and completion

R6 direct-role schema capability and R7 topology sequencing are now explicitly classified in addition to retained Q1–Q3 and R1–R5: external trusted transport/security/key/configuration inputs remain fail closed; actual B-leg durability belongs to IVR/Telephony Q28; cooperating-writer lock discipline to release integration owners; immutable/current evidence maintenance to Backend/CI/Controller; inherited protocol/acceptance failures to their existing owners; uncertain commit and key retention to Backend/Database/Security/SRE. No residual is silently converted to schema or production-readiness proof.

**Completion:** all accepted F1–F4 findings and A's four questions are resolved at the bounded plan gate; no remaining plan blocker or scope conflict is identified. S1 implementation/runtime evidence and fresh independent A/B re-review remain pending. Stop after this revised plan and cumulative fix-2 artifact; READY FOR PLAN REVIEW is not acceptance or authority to implement.

Delivered revised plan: **142,447 bytes**, raw/LF SHA256 `724e41448a855f93af30b8a3e20f8cee1f733c35ee55b846d8c551fe81e193f2`. This artifact's own final byte count/SHA256 are reported in the completion handoff rather than introducing a self-referential hash.
