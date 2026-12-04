# PA49 M1 Evidence — Historical Attempts and Final Superseding Custody

All attempt sections below are historical evidence, including superseded V022 custody, append ownership and execution limitations. The final superseding section at the end is authoritative for current custody and role ownership; it does not erase or retroactively accept earlier execution claims.

## Current Attempt — December 4, 2026

- Task: `pa49-trial-policy-write-implementation-fix1-gpt-20261204-01`; worktree `/mnt/c/Users/Administrator/.codex/worktrees/pa49-next-work-unit/codex-call`. **M1/M2 remain UNACCEPTED; stop on PA49-IMPL-FIX1-BLOCK-01.** Only this report and the assigned cumulative implementation report change. No source/fixture/assertion/count, migration, provisioning or accepted-plan change is applied.
- Mandatory contract/scope stop: accepted plan lines587/589 require entitlement Outbox EXECUTE false and a +4-only V022 column delta, but unchanged V004 lines26–35 explicitly grant platform USAGE and Outbox EXECUTE to `entitlement_metering_role` under `platform_reliability_owner`. V004 lines39–44 also grant audit append capability. Raw V004 SHA256 remains `8d03b32814baf9a9a812e89d3f56f666a5fb025fc518ab92d454fdcf6f5ea030`; no later entitlement Outbox revoke was found. V006's owner grant does not replace the earlier runtime grant.
- Retained Windows-native Failsafe evidence reports the initial `has_function_privilege` expectation false/actual true. This reveals a historical capability contradicting the accepted baseline, not privilege amplification by V022. Direct INSERT denial and PA49's required IAM append-role witness remain distinct. Changing the expected result changes the accepted contract; revoking entitlement EXECUTE exceeds the +4-only migration boundary. Neither is done.
- Controller/Database/Security must explicitly adjudicate a baseline-contract correction preserving existing privileges versus separately authorized privilege-removal migration/compatibility scope. No choice or acceptance is inferred. Earlier prose claiming entitlement has no Outbox EXECUTE is superseded by this evidence; dated history remains unchanged below.

## Other Failure Diagnostics — Not Fixes

- Schema: V022 handles DELETE, but V006's `trg_trial_policy_version_guard` is UPDATE-only. The failing method includes DELETE after immutable UPDATE vectors. Owner-side trigger enrollment, not weaker immutable assertions, is needed; no runtime reproduction or DDL edit occurs here.
- Lifecycle: query `entitlement_grant.granted_units`, not nonexistent `granted_seconds`; retain real HTTP producer/activation, exact consent negatives, issuance amount/identity and replay proof.
- ACL restoration: complete audit ACL grants match but ordering differs. Compare canonical grantee/grantor/privilege/grant-option tuples/maps with exact equality. Outbox revoke/restore must use `platform_reliability_owner`, not nonexistent `platform_owner`.
- Provisioning expected0/actual3 is `psql("check")` exit status, not an aggregate grant-option result; its later four-column query never runs. The activation fixture adds `pa31_activation_*` plus two SET memberships after provisioning; PA25's exact allowed-edge/count checks reject extra memberships by source inspection. Capture psql diagnostics and isolate temporary topology on resume; do not loosen 450/customer92/7-login/12-edge/8-SET oracles or claim an observed grant-option violation.
- No predecessor, V022 checksum, trigger, privilege, schema/issuer or test identity/count changes in fix1. All six failures remain open; companion report records full diagnostics and required disposition.

## Actual Results And Unrun Gates

- Prior Controller evidence: focused units56/56; PostgreSQL30 methods24 passes/4 failures/2 errors/0 skips. These are retained results, not a fix1 rerun. No fresh pass or M1 disposition is claimed.
- This attempt runs `cmd.exe /d /c ver`: exit1, WSL `UtilBindVsockAnyPort:309: socket failed 1`; Windows-native tests inaccessible. `docker info --format '{{.ServerVersion}}'`: exit1, daemon socket permission denied. No configuration/access workaround.
- Fresh required56/56 units and30/30 PostgreSQL methods with zero failures/errors/skips are **NOT RUN / NOT SATISFIED**. Full regression, fresh/upgrade/rollback/ACL observation, packaging/smokes and hosted validation are also unrun. Contract-conflict stop precedes implementation and further test work. Retain prior Database/Security census/NOT VALID cleanup, customer discovery, Controller runtime-validation and deployment residual ownership.
- Stop before code review. No stage/commit/push/PR/merge/approval/ready/reviewer/external/issue action, Control/accepted-plan edit or subagent dispatch. Historical material below does not override this current stop.

# PA49 M1 Schema/ACL Evidence — Continuation 4, Unaccepted

## Current Attempt — December 4, 2026

- Task `pa49-trial-policy-write-implementation5-gpt-20261204-01`; input/unchanged output HEAD `50b294f0d3cff7bbc0ab35680f8a2dd1d2f43409`. This report and the companion implementation report are cumulative evidence, not a tested implementation SHA or Controller disposition.
- **M1 and M2 NOT ACCEPTED / PostgreSQL-UNVERIFIED.** Source implementation, tests, provisioning, documentation, contract and CI paths are supplied, but no successful PostgreSQL migration/ACL/census/issuance/concurrency transaction ran. Docker permission denial and WSL socket/interop restrictions persist. Do not apply or deploy on the strength of this report.
- Earlier blockers01–04 are resolved by Control and accepted fixes1–4, including explicit consent metadata and the authorized ModuleBoundary/PA44 web/activation test paths. No new scope blocker, publisher invention, consumer fallback or endpoint was introduced. Runtime: OpenAI/Codex CLI; model/tier not independently attested.

## Current V022 Custody And Intended Delta

- Path `backend/src/main/resources/db/migration/V022__operations_trial_policy_drafts.sql`; raw/LF SHA256 `423595eff84aaa09c81fe4dc5f446e51931d4b80edddc90a688e6f3db2f86302`.
- Independently computed Flyway-style line CRC32 is **-843914132**; the same calculation reproduces V021 **134234351**. This is a source checksum, **not an observed applied Flyway history row**.
- All21 historical V001–V021 raw SHA256 pins retained below were independently rechecked and match. No predecessor migration or production activation parser/service/issuance caller was modified. V006's issuer definition and selection semantics remain unchanged; runtime equality still requires database evidence.
- V022 removes only `published_by_employee_id` NOT NULL; adds validated `ck_trial_policy_published_publisher` and NOT VALID `ck_trial_policy_draft_shape`; retains enabled DEFAULT true; replaces the existing SECURITY INVOKER guard with fixed search_path, immutable identity/published content, one-step draft revision and atomic real publication checks. PUBLIC guard EXECUTE remains revoked. No backfill, creator/placeholder publisher, owner escalation, new role, table-wide UPDATE or Outbox grant.
- Owner-issued, non-grantable entitlement delta is exactly UPDATE on `granted_seconds,valid_days,snapshot,snapshot_sha256`. The separately monitored provisioning graph remains450/customer92/7 logins/12 memberships/8 Operations SET edges. IAM, not entitlement, appends both audit and Outbox on the same enlisted witness. These are bounded DDL/application expectations and assertions, **not effective-database privilege observations**.
- PA25 script now requires exactly22 successful SQL history rows including022 and its source checksum. CI/helper/POM enroll57 IT classes/856 methods, including M1 schema8, lifecycle14 and role8. Production368/tests263/resources25/migrations22; Surefire151/1360; total2216 methods/2217 annotation lines. PostgresContainerIT's resolved inventory22 does not rewrite its staged applied13 boundary.

## Authored M1 And Compatibility Proofs (Unexecuted Against PostgreSQL)

| Source witness | Intended independent assertions |
| --- | --- |
| `OperationsTrialPolicyDraftSchemaIT` (8 methods) | Empty021 upgrade and fresh022;22 history/source checksum/named checks/convalidated/defaults; null-publisher canonical draft; publication FK; new enabled/unpublished rejection; pre021 published enabled/disabled and unpublished placeholder census with sorted IDs/unchanged complete rows; immutable issuer definition; exact draft revision/identity; published immutability; transactional DDL-failure rollback of guard/checks/grants; exact+4 owner-issued/non-grantable ACL additions. |
| `OperationsTrialPolicyWriteRoleLeastPrivilegeIT` (8 methods) | Login/IAM/cross-module denial42501, read-only25006, entitlement no Outbox EXECUTE/direct fact writes, all-operation audit-capability revocation rollback, IAM Outbox revocation rollback including prior retirement, immutable published content and PA25 graph/+4 witnesses. |
| PA44 read fixture and existing methods | Preseed legacy021 shapes, then migrate022 and provision22 before booting original read servlet; preserve all four projections rather than bypassing new checks or deleting legacy expectations. |
| Existing activation fixture and new lifecycle source | Old unpublished scenario staged021→022. Real new HTTP create→replace metadata→publish passes stored canonical consent metadata to unchanged activation consumer; changed exact tuple→CONSENT_REQUIRED before issuance. Source composition only; no successful activation observed here. |
| `OperationsTrialPolicyWriteBoundaryTests` and historical oracles | Exact S7/P8/hash contracts, fixed predecessor bytes, API current/inverse custody, raw historical doc prefixes and closed overlays, role/timeout/SQL/module/source/test/CI/POM boundaries. Focused architecture/unit execution passes; this cannot establish DB ACLs. |

## Executed Evidence And Runtime Blockers

- Linux Java21.0.13/Maven3.9.9 work. Production368 and all263 tests compile. Focused232 tests pass with failures0/errors0/skips0, including all56 new unit methods: `/tmp/pa49-implementation5-final-focused.log`. Command-only Byte Buddy agent avoids WSL self-attach; no unrelated toolchain/POM change.
- Focused three-class PostgreSQL command exits1 during container startup:10 reported errors,0 skips, Docker environment inaccessible; no M1 DB acceptance. `/tmp/pa49-implementation5-final-it.log`. `docker info` independently gives permission denied `/var/run/docker.sock`; no daemon or privilege mutation.
- Full ordinary unit run1360 reported1 stale-count failure (subsequently fixed and focused-green) and82 local-socket/context errors. Full `-Pcontainer-smoke clean verify` was attempted; final outcome is recorded in the closeout addendum. Embedded Tomcat cannot bind (`java.net.SocketException: Operation not permitted`). Windows `cmd.exe /c ver` also fails with `UtilBindVsockAnyPort:309: socket failed 1`.
- CI-helper91 tests and exact workflow source/CI/POM/static historical arithmetic pass; PostgreSQL XML equality is deliberately not claimed. OpenAPI `check:s3` passes. Correctly parameterized A3 s3 and A4 s2 pass; raw CRLF-sensitive A2 fails while an explicit temporary LF projection passes; A5 s1/s2 fail their child-process determinism check with directly reproduced `spawnSync ... EPERM`. Companion report has exact log paths and distinguishes these from passes.
- No real-data census, observed effective tuple delta, successful failure-injection transaction, database rollback-retention rehearsal, hosted gate, tested-SHA/runtime-tree attestation, deployment or live acceptance exists in this attempt.

## Controller Handoff

Database/Data Integrity/Security must run actual fresh/upgrade/failed-upgrade/census/constraint/trigger/function-definition/ACL/grant-option/450 graph/+4-only evidence and approve later real-data NOT VALID cleanup. Entitlement/IAM/Test must run the lifecycle, exact consent/zero-issuance, race, physical witness, atomic audit/Outbox and real COMMIT acknowledgement/no-write recovery matrix. Controller must run complete Windows-native/hosted validation and independently dispose M1 and M2; neither inherits acceptance from compilation, static counts or an LF projection. Application rollback retains V022; there is no automatic down migration. Customer metadata discovery remains accepted residual `PA49-CUSTOMER-DISCOVERY-01`, not a new endpoint or M1 privilege.

No staging, commit, push, PR, merge, approval, ready/reviewer action, external comment, issue mutation or code review. Earlier evidence and raw predecessor table remain preserved below; old status statements are historical only.

## Closeout Validation — December 4, 2026

- Final `mvn -o -B -ntp -Pcontainer-smoke -DargLine=-javaagent:... clean verify` exits1 after **1360 tests, failures0/errors82/skips0**; all remaining errors are local Tomcat/socket/context-start failures. It does not reach full Failsafe/package acceptance. `/tmp/pa49-implementation5-final-verify.log`; duration4m57s. The earlier stale54-count failure is absent.
- After the final JDBC recovery/schema coverage edits, the closeout focused command recompiles all263 tests and passes **56/56, failures0/errors0/skips0** across the six new classes. `/tmp/pa49-implementation5-closeout-focused.log`. Earlier broader focused232/232 remains the separately executed architecture/parser result; no30-method PostgreSQL success is inferred.
- Offline `mvn -o -B -ntp -DskipTests package dependency:list -DincludeScope=runtime -DoutputFile=target/pa11-runtime-dependencies.txt` exits0, compiles all tests, creates the production executable JAR and resolves the runtime dependency inventory. **Tests were explicitly skipped for packaging**; this is not a replacement verify pass. `/tmp/pa49-implementation5-package.log`.
- Executed the exact checked-in production-JAR dependency-firewall Python: exit0, **116 adversarial probes**, exact dependency tuples/compiled-vs-packaged bytes,22 migrations including exactly one V022, no fixture/session verifier implementations or provisioning SQL in the product. `/tmp/pa49-implementation5-firewall.log`. Local generated JAR SHA256: `17191f10f9d29453ff0d2de65ce87532a492b6d08087b5af6bd8a335fb65bf7d`; this is a local artifact identifier, not a tested-SHA/runtime-tree or hosted attestation.
- Exact checked-in JAR smoke starts the default application successfully, then exits1 when opt-in web JVM cannot bind (`SocketException: Operation not permitted`). `/tmp/pa49-implementation5-smokes.log`; `backend/target/boot.log`, `backend/target/web-boot.log`. **Default smoke passes; web probes, including the added write probes, do not execute.** No claim that the complete smoke passed.
- Final CI-helper91 tests pass: `/tmp/pa49-implementation5-helper-closeout.log`. Final exact workflow source/CI/POM/historical arithmetic passes with PostgreSQL XML checks deliberately excluded: `/tmp/pa49-implementation5-inventory-closeout.log`. Final tracked `git diff --check` is clean.
- Scope check finds **101 authored dirty paths =81 tracked modifications +20 new source/test/migration paths**, all within102 authorized paths plus the two assigned reports; no staged files; pre-existing `.codex` excluded. `/tmp/pa49-implementation5-scope.log`. Three authorized existing paths need no edits: OperationsSubjectReadBoundaryTests, OperationsTrialPoliciesReadIT and OperationsTrialPolicyReadRoleLeastPrivilegeIT; their existing assertions are retained, with the latter two using the updated shared latest/legacy fixture. No unauthorized source path, Git repair or remote action.
- Final disposition remains **M1/M2 UNACCEPTED** for Controller Windows-native PostgreSQL/full-web/hosted validation. Missing real database evidence, raw-CRLF A2 gate and A5 child-process restrictions are not converted into passes. No production deployment/live acceptance.

## Preserved Earlier Cumulative Evidence

# PA49 M1 Schema/ACL Evidence — Continuation 3 Partial Draft, Not Accepted

## Current Attempt — 2026-12-04

- Task `pa49-trial-policy-write-implementation4-gpt-20261204-01`; input HEAD `08fb4f10a64306a1a94d190576a1151fd2a17667`; accepted plan `b53b674dcb72d673174e33b945125bb40620246e`. This is assigned cumulative evidence custody, not a tested implementation SHA or Controller disposition.
- **M1 INCOMPLETE / NOT ACCEPTED.** A V022 source draft exists; no new schema IT/support has been written, no database migration or ACL probe ran. M2 is also incomplete/unaccepted. The implementation stopped on newly evidenced `PA49-IMPL-BLOCK-04`, not on the resolved precedence/ModuleBoundary/PA44 web paths or solely on missing runtime tools.
- The cumulative implementation report documents the source chain and executed Java reproduction: accepted PA49 S/H lacks the three root consent metadata strings required by unlisted `ActivationTrialPolicySnapshot`; `DefaultActivationTrialService.readCurrentPolicy` passes S directly to it, and new activation returns `CONSENT_REQUIRED` before calling issuance. The parser and independent `ActivationTrialServiceTests` are outside the94 plan paths plus2 Controller additions. An approved metadata source/compatibility disposition and minimal exact path authorization are required; no defaults, snapshot expansion, consent bypass or issuance modification is authorized by this report.

## V022 Draft And Frozen Predecessors

- New path: `backend/src/main/resources/db/migration/V022__operations_trial_policy_drafts.sql`.
- Actual draft raw SHA256 = LF SHA256 = `423595eff84aaa09c81fe4dc5f446e51931d4b80edddc90a688e6f3db2f86302`. This identifies current draft bytes only; it is not a Flyway applied checksum, a reviewed DDL result, or permission to apply.
- Draft intent is bounded to nullable unpublished publisher, `ck_trial_policy_published_publisher` validated, `ck_trial_policy_draft_shape` NOT VALID, retained enabled DEFAULT true, replacement same invoker guard/identity/search_path, PUBLIC revoke, and four non-grantable UPDATE columns to the existing entitlement runtime role under its owner. No policy-row backfill, new role/owner edge, table-wide grant, Outbox grant or function beyond the existing guard is added. Database enforcement/owner/ACL results are **not established** by source intent.
- Independently rechecked all21 raw V001–V021 migration hashes against the existing table retained below: every filename/hash matches, exit0. None of those migrations was modified. No Flyway checksum or applied-history observation for V022 exists.
- PA25 still expects history21; POM still has54 IT includes; the new8/14/8-method schema/lifecycle/role ITs and support are absent. No schema-only capability or release is claimed. Do not apply the partial migration or treat latest source inventory22 as migrated history22.

## Current Commands And Non-Evidence

A working Linux Temurin21.0.13+9 and Maven3.9.9 were found at `/opt/jdk21` and `/opt/maven-3.9.9`; the wrapper runs with JAVA_HOME/PATH set to them. Earlier Windows-interoperability failure is not a current claim that Java/Maven is unavailable.

- Linux offline production compile: exit1 at new binder's incorrect `com.fasterxml.jackson.core.StreamReadFeature` import, not an environment failure. This is an acknowledged partial-implementation defect; no source editing continued after the compatibility stop.
- Focused six-class Maven test attempt and full `./mvnw -o -B -ntp -Pcontainer-smoke clean verify`: both exit1 at that production compile error, before any tests or containers run. No JUnit/Failsafe/HTTP/PostgreSQL pass is claimed.
- `docker info --format '{{.ServerVersion}}'`: exit1, permission denied at `/var/run/docker.sock`; no daemon change, privilege bypass or known working server. Windows-native Docker availability remains unknown.
- Offline unchanged CI-helper unit suite: exit0,91 tests in1.830s, OK. Standalone javac/java against the unchanged activation parser: exit0 and confirms PA49 canonical snapshot rejection. Neither is M1 evidence.
- Read-only static checks: all21 predecessor raw hashes unchanged; docs14/docs15 original raw hashes unchanged, no PA49 overlay. Production368/test253/resource25/migration22 files are observed; new tests0 and no fresh XML. Static inventory is not database state.

**NOT RUN / NOT PROVEN:** PostgreSQL16 server identity; fresh22; target021→022 upgrade and legacy census; validated/unvalidated named-check catalog states; draft INSERT/default/owner denials; employee FK and immediate partial unique behavior; guard function owner/invoker/search_path/trigger identity and unchanged applied `issue_first_trial`; exact entitlement role-wide +4 tuples/grantor/non-grantable delta and amplification denials; unchanged monitored450/customer92/seven-login/twelve-membership/eight-SET graph; unchanged effective IAM platform/audit/Outbox capability and absent entitlement-runtime Outbox EXECUTE; transactional failed-upgrade rollback; actual published/draft/grant/read compatibility; runtime pool/role/authority/recovery/ambiguous-commit probes; provisioning password/OID/provenance assertions; JAR/firewall/contract/hosted gates. No predecessor report's results are relabeled as this attempt's execution.

Application rollback with V022 retained remains the accepted rollback boundary, not a proven operation here or an automatic down migration. Restoring NOT NULL/old guard/revoking grants remains separate owner maintenance requiring proof/authorization. No legacy cleanup, automatic validation or production census claim is made.

Controller must resolve BLOCK-04 and later record independent M1 disposition against a completed tested SHA/evidence; behavior aggregate green cannot substitute. Database/Security own actual census/effective privileges; Controller owns Windows-native verification after authorized completion. No commit/stage/push/PR/merge/approval/ready/reviewer/external/issue/code-review action occurred. Only the two assigned cumulative report paths hold new permanent evidence; earlier records below remain historical.

Final read-only scope/whitespace assertions exit0:8 modified tracked plus10 new authorized paths; no extra repository evidence file; predecessor sources in the compatibility chain unchanged from HEAD. This custody check does not change M1's incomplete/unaccepted status.

## Preserved Prior M1 Evidence

The prior continuation record and its21 predecessor raw-hash table follow unchanged in meaning; their old statements that no V022 exists or no working Java is available are historical, superseded by this current section.

# PA49 M1 Schema/ACL Evidence — Continuation 2 Blocked, Not Implemented

## Current Attempt — 2026-12-03

- Task: `pa49-trial-policy-write-implementation3-gpt-20261203-01`; worktree: `/mnt/c/Users/Administrator/.codex/worktrees/pa49-next-work-unit/codex-call`; input/output HEAD: `02920fc8c3ad38251377e5d5425e79490c0d02ef`; no new commit/tested implementation SHA.
- Runtime: OpenAI / Codex CLI; serving model/tier not independently attested. No subagent or reviewer dispatched.
- **M1 and M2 remain NOT IMPLEMENTED, NOT RUNTIME-TESTED and NOT ACCEPTED.** No V022 exists, and no database/schema/privilege/provisioning change was made. Neither a schema-only capability nor behavior acceptance is claimed.
- BLOCK-01 is resolved by `PA49-IMPL-DECISION-01`; BLOCK-02 is resolved by Controller's narrow `ModuleBoundaryTests.java` authorization. Neither is reopened. New **`PA49-IMPL-BLOCK-03`** invokes the explicit additional-path stop rule before source editing, not the Maven/Docker limitation.

## New Exact-Path Blocker

`backend/src/test/java/com/onecall/archtests/OperationsTrialPolicyReadWebTests.java:42` includes POST in its canonical-BASE unsupported-method loop and asserts404 at line44 without Authorization. `OperationsTrialPolicyReadTestProviders.java:32` defines that BASE as the accepted create route `/api/v1/operations/trial-policies`, and lines71–73 register the real Operations filter. Once the accepted route is admitted, authentication at `OperationsBoundaryFilter.java:82` calls the existing authenticator, whose line17 rejects missing Authorization with401 before content-type/body/controller processing. Accepted `PA49-IMPL-DECISION-01` requires precisely that precedence. Thus the accepted implementation and unchanged mandatory PA44 vector cannot both pass. This is static source proof, not a reported executed Java failure.

Read-only parsing confirmed94 paths in four exact plan blocks; the additional ModuleBoundary authorization makes95. This PA44 web-test path is absent, although it is enrolled in the required focused regression command at plan line512. The separate read *boundary* test is allowlisted, not this web test. Plan line467 and the current user instruction require a stop for this additional unavoidable contract guard.

Minimal disposition: authorize only that web-test path to retain the existing method, remove POST only from the canonical-BASE unsupported-method404 loop, and assert canonical unauthenticated POST401/Bearer explicitly. Keep all alias404 assertions, six unsupported canonical methods, no-interaction checks, read/error-dispatch behavior and every method identity. No new method/class, interface/schema/privilege, business scope or auth decision is needed. Existing maintenance paths would become63 and combined union96. This proposal is not permission to edit; Controller must adjudicate. Complete exact source/command/custody evidence is in the current implementation-report addendum.

## Current M1 Evidence And Preservation

- Before report edits, `/tmp/pa49-continuation3-baseline.json` captured raw SHA256 for2,796 tracked regular files. V001–V021 still match all21 raw hashes retained in the historical table below; these are source hashes, not executed Flyway checksums. No V022 checksum or DDL delta exists.
- Recounted359 production Java/253 test Java,24 resources/21 migrations. No test method/class was added/renamed/deleted; baseline unit145/1304 and IT54/826 remain source allocations, not fresh XML results. Planned368/263,25/22,151/1360 and57/856 remain unachieved.
- docs14 raw/LF remains `9e302169c837df1fa3c5f28182b786fe452a8fb75ea8bd21d0638a275a046670` / `b38304559c964ef157ebf0e3133759df8fb5c0364af8cd2f2739708b48e0a18f`; docs15 remains `db2f9b5a548288b71be4566ce1b820b9a9ffd0118978c24f92bdcc69d6aab5a0` / `0b3b996e3e4a4acc3cb38211290be5ae874d66e7c63d670958b8bc23f67b9b02`. Zero PA49 markers in each; no suffix pins or historical digest refresh. README/runbook and all eight doc-digest owners remain untouched. Both IVR V022 historical exclusions remain unapplied obligations.
- Current `python3 -B -m unittest discover -s .github/scripts -p 'test_ci_validation.py'`: exit0,91 tests in1.591s, OK. This is unchanged offline-helper coverage, not M1 evidence.
- Current `./mvnw -v`, `mvn -v`, native `cmd.exe /d /c 'D:\tools\maven\bin\mvn.cmd -v'`, and focused `./mvnw -B -ntp -Dtest=OperationsTrialPolicyReadWebTests test` all exited1 at WSL `UtilBindVsockAnyPort:309: socket failed 1`; no Maven/Java tests started. Two `docker info --format '{{.ServerVersion}}'` attempts exited1 on Docker socket permission denial. Windows-native tool availability is unknown, not proven absent; Controller owns later native suite execution. No sandbox/daemon/Git configuration was changed.
- **NOT RUN:** all M1 fresh22,021→022, legacy census, named-check/DDL/FK/default/guard/issue-first-trial/owner/grantor/+4/unchanged450/customer92/7-login/12-membership/8-SET/IAM-effective-capability/failed-upgrade/rollback-retention probes. No effective ACL, PostgreSQL16 result, M1 tested SHA or Controller disposition exists. M2 behavioral/race/authority/witness/atomicity/revocation/commit-ack/recovery/pool, full Java/XML/JAR/firewall, npm/OpenAPI/IVR/security/acceptance and hosted gates also remain unrun. Source preservation does not prove database privileges.
- Final verification: compare every tracked raw hash with the above baseline; require exactly the two assigned reports changed and all other2,794 matched, all21 migration hashes matched the retained table, no V022, no staged delta, only pre-existing untracked `.codex`, and clean report whitespace. The command result is recorded at handoff; none is database acceptance.

## Current Stop And Ownership

Stop before source implementation and code review on BLOCK-03. Controller owns the additional-path adjudication and later independent M1 disposition. Database/Security own effective ACL/census; Backend/IAM own authority/recovery/fact/pool evidence; SRE/Platform own readiness. All accepted V022 scope, role/witness/IAM audit+Outbox sequence, state/replay/recovery, history and M1-before-M2-acceptance rules remain binding. No commit/stage/push/PR/merge/approval/ready/reviewer/external/issue action, review dispatch or Control/review change occurred. This report does not approve M1, M2, release or live operation.

---

# Historical Attempt — implementation2 (Preserved, Superseded Status)

The remaining sections preserve the preceding attempt verbatim, including its21 source-hash pins. Task/HEAD/blocker/command claims below belong only to implementation2, not this attempt; BLOCK-02 is now resolved.

## Custody And Milestone Status

- Task: `pa49-trial-policy-write-implementation2-gpt-20261203-01`; date: 2026-12-03.
- Worktree: `/mnt/c/Users/Administrator/.codex/worktrees/pa49-next-work-unit/codex-call`.
- Observed input/output HEAD: `120886293edcad51a51b083af6409036ff4b6828`; accepted-plan checkpoint: `b53b674dcb72d673174e33b945125bb40620246e`. No new commit/tested SHA exists.
- Runtime: OpenAI assistant in Codex CLI; serving model/tier not independently attested.
- Prior report at input HEAD has raw SHA256 `9455a5342fe856d3d682c0c9b82be0af031b5292977ad56b5f8e7ce41d9802b9`; its blocked contents remain committed history. This is the cumulative replacement, not a second evidence milestone.
- **M1 is NOT IMPLEMENTED, NOT RUNTIME-TESTED and NOT ACCEPTED. M2 is NOT IMPLEMENTED and NOT ACCEPTED.** No V022 was authored/executed/checksummed; no DDL, privilege, provisioning, schema census or effective-ACL result exists. This is not a schema-only delivery, deployment or live approval.

## Current Blocker And Previous Resolution

Controller resolved `PA49-IMPL-BLOCK-01` through `PA49-IMPL-DECISION-01`. Binding precedence remains exact-route404/authentication401 before body; structural422 before current authority; valid non-ACTIVE/non-ADMIN403; target404 after authority; state/replay/conflict409 last. ACTIVE OPS plus `{}` is422, plus valid body403. No earlier conflict is reopened.

New `PA49-IMPL-BLOCK-02` is an exact-path scope conflict, not a request for another schema/interface/privilege. The accepted plan at line87 requires entitlement's two named Operations dependencies; `backend/src/test/java/com/onecall/archtests/architecture/ModuleBoundaryTests.java:50` pins only the old three-item set. Its method `assertsExactAllowedDependencyMapFromPlan62` at line78 compares every annotation with exact equality at line95. The required five-item annotation cannot satisfy the unchanged three-item oracle. The test is explicitly in the plan's focused regression command at line512 but its path is absent from all four exact path blocks. Plan line467 requires stopping on another unavoidable guard. Read-only parsing confirmed the 94-path union and this omission; Java execution is not claimed.

Minimal proposed disposition is to authorize that one existing test path for only the two required additions in entitlement's `EXPECTED_ALLOWED` entry, preserving exact equality, all method identities, unrelated entries, graph15 and negative tests. It does not alter the nine production/ten test-support Java paths, +56/+30 methods, V022 scope or any ACL. Existing-test allowlist would become62 rather than61. Controller must adjudicate; this author did not edit the guard or implement around it. Full evidence is in `docs/gateflow/pa49-operations-trial-policy-write-implementation.md`.

## M1 Evidence Matrix

| Required independent evidence | Actual status |
| --- | --- |
| V001–V021 raw source hashes | Captured below; preservation checked separately against the task baseline. This is not Flyway checksum/DB evidence. |
| V022 checksum and exact owner-issued DDL diff | NOT AVAILABLE; migration not authored. |
| Fresh22 and target021→022; deterministic four-shape legacy census and exact row/snapshot hashes | NOT RUN. |
| Published-publisher validated check; draft-shape `convalidated=false`; default/INSERT/UPDATE/FK denials | NOT RUN. |
| Existing invoker guard owner/search_path/trigger binding; unchanged issue_first_trial runtime behavior | Source unchanged; PostgreSQL catalog/behavior evidence NOT RUN. |
| Exact four additive entitlement UPDATE-column tuples with owner grantor and no grant option; role-wide amplification denials | NOT RUN; no migration/grant executed. |
| Unchanged monitored450/customer92, seven logins/twelve membership edges/eight Operations SET edges | Required plan oracles only; no current effective-ACL/graph test result claimed. |
| IAM platform USAGE/audit append/Outbox EXECUTE unchanged; entitlement runtime Outbox EXECUTE absent | Required plan oracles only; no before/after runtime result claimed. |
| Failed-upgrade transaction rollback | NOT RUN. |
| Application rollback retaining V022 and no down migration | Accepted design remains binding; NOT EXERCISED. |
| Independent Controller M1 disposition against tested SHA/evidence | NOT REQUESTED OR CLAIMED. |

The accepted V022 scope is unchanged: publisher nullable only as needed for drafts, validated published-publisher check, NOT VALID new/updated-row draft-shape enforcement, same invoker guard identity, exactly four non-grantable draft-content UPDATE grants, no other privilege/role/routine/ownership expansion. NOT VALID legacy retention, later real-data census ownership and application rollback retaining V022 remain obligations; none is represented as completed.

## Captured V001–V021 Raw Filesystem SHA256

These are actual current raw bytes, including existing line endings, not LF-normalized hashes or Flyway CRCs. No predecessor migration changed. SQL filenames are relative to `backend/src/main/resources/db/migration/`.

| Filename | Raw SHA256 |
| --- | --- |
| `V001__platform_schemas_roles_idempotency_outbox_audit.sql` | `96e72bdacb32610dd03975e3e4fd6b828579b574a375e4241482f19c96b4e1c6` |
| `V002__identity_organization_and_employee.sql` | `4cf2b66d5ad7870272102c90868a0d9ecbcf9e620ec1bd7ea26dec9541f66505` |
| `V003__subject_number_and_claim.sql` | `4148f4acdeb9e56b57fe2d5d0a4fde616087f87bf16a836569edddbb0c8ae1d7` |
| `V004__catalog_order_and_payment.sql` | `8d03b32814baf9a9a812e89d3f56f666a5fb025fc518ab92d454fdcf6f5ea030` |
| `V005__ivr_task_session_call.sql` | `6feb3cbc87014fc83362e6faa33cc8d4107348c31540bf382df320657dc8d065` |
| `V006__trial_entitlement_issuance_reservation_usage.sql` | `7a30ab8a97ad4062918a58dbcfcab97580fdca5752b939dd56c484c425a0a09d` |
| `V007__activation_and_consent.sql` | `bf3fc710b76eb7b95b317458089f1f796f9aa42fde50444762db54152a350d81` |
| `V008__evidence_media.sql` | `32aab5baf90ca09774241f5b9a4dd819e03352c5fbeb7e62d53cde8c3292ddde` |
| `V009__sharing.sql` | `3226255afdf44a2dcc06b55d8059511b6cec5795a38083471f310c1c89bcd1b1` |
| `V010__sharing_role_least_privilege.sql` | `d48c624d5f5c6d9ec47f0152a61fc48355f1025ac7b8b84cf9343170bfa94559` |
| `V011__sharing_public_read_least_privilege.sql` | `ba7d485dce97d6cfd81a9f1c5a2e384b68a82fe865d73af7ee9edc92defde48e` |
| `V012__sharing_admission_least_privilege.sql` | `ff5e65fe808c8c98b1a71a5abadaab513516206e173fc6a7dada5f599fde39c6` |
| `V013__evidence_media_reader_role.sql` | `1143f4a5a87b6727edc1878cb86b3eadb034d485add81e3a33558150f0a5db8e` |
| `V014__database_runtime_acl_rbac_hardening.sql` | `bc9f9240f25820a78510aa6512009053bd066689abd13fdcd9fe101de941aea8` |
| `V015__customer_business_number_read_privileges.sql` | `c069ea5393138d208c885b3fff852882412d3e9fd418ad0626ffff90717544fc` |
| `V016__customer_subject_detail_read_privileges.sql` | `a9913a9fad57fdba5a07b8be20cee5e4c81c4d113120d1c19851c276145eea5c` |
| `V017__customer_evidence_read_privileges.sql` | `74f0b860c6da0d2ebc4d03b9baa94010f2ece5c1e4a1a4512a34ffe64044dcc3` |
| `V018__evidence_role_ivr_association_read_privileges.sql` | `ea2911ea92fa4b3d043f7fe63777d8cf35fb0733202784952886ac7978a4b37c` |
| `V019__customer_catalog_offer_read_privileges.sql` | `0f0638de0c29609c4c6f0c5df969d971ea6e40cb09d46b94c174654bdf22c695` |
| `V020__customer_order_read_privileges.sql` | `29db840942112da312c888130c7bc385c562404c96fe236aa44cbfd14194d7cb` |
| `V021__audit_access_event.sql` | `83461bb7355f0df2949a09111aa46cda48ef7664abe20a39a90b1d52b55ad87e` |

## Documentation And Inventory Custody

Rechecked actual raw bytes against the input inventory of2,796 tracked regular files at `/tmp/pa49-continuation2-baseline.json`. All21 migration hashes above match the committed first-attempt report. No V022 exists. docs14 raw/LF SHA256 remains `9e302169c837df1fa3c5f28182b786fe452a8fb75ea8bd21d0638a275a046670` / `b38304559c964ef157ebf0e3133759df8fb5c0364af8cd2f2739708b48e0a18f`; docs15 remains `db2f9b5a548288b71be4566ce1b820b9a9ffd0118978c24f92bdcc69d6aab5a0` / `0b3b996e3e4a4acc3cb38211290be5ae874d66e7c63d670958b8bc23f67b9b02`. Both have zero PA49 markers. No suffix pins, overlays, consumer changes or historical-hash refresh occurred.

Current source remains production359/test253 Java, resources24/migrations21; unit145/1304 and IT54/826. No method/class was added/renamed/removed. Planned368/263,25/22,151/1360 and57/856 are not observed implementation results. Both IVR historical-filter V022 exclusions remain required but unapplied. README/runbook bodies, provisioning450/customer92/7-logins/12-memberships/8-SET assertions and old Java consumers remain untouched; source preservation is not proof of effective database privileges.

## Commands And Unrun Evidence

The cumulative implementation report records the full commands and outcomes. This continuation actually ran the unchanged offline helper command `python3 -B -m unittest discover -s .github/scripts -p 'test_ci_validation.py'`: exit0,91 tests in1.778s, OK. Read-only exact-set/source/hash checks exited0. Neither is M1 database evidence.

`docker info --format '{{.ServerVersion}}'` exited1 on permission denied at `/var/run/docker.sock`. Both `./mvnw -v` (cwd `backend`) and `mvn -v` exited1 with WSL `UtilBindVsockAnyPort:309: socket failed 1`. Windows-native attempts through `cmd.exe /d /c 'docker info --format "{{.ServerVersion}}"'`, `cmd.exe /d /c 'D:\tools\maven\bin\mvn.cmd -v'`, and `powershell.exe -NoProfile -Command '$PSVersionTable.PSVersion.ToString()'` each exited1 at WSL interop before a Windows process could start. No working Maven/Java or Docker server was established; Windows Docker/Maven availability is unknown, not proven absent. No sandbox/daemon/Git configuration was changed to bypass these limitations.

**NOT RUN:** focused/full Java/container verify, fresh22,021→022, legacy census, all DDL/check/FK/guard/default/denial/grantor/+4/unchanged450 probes, failed-upgrade rollback, M2 behavioral/race/authority/fault/commit-ack/recovery/pool probes, fresh fast-unit/XML, JAR/web smokes, dependency/firewall, OpenAPI/npm, IVR/security/acceptance and hosted/provenance gates. No result from the first task is relabeled as a current execution. No post-implementation tested SHA or M1 disposition is available.

## Stop And Ownership

Stop before source implementation on `PA49-IMPL-BLOCK-02`; only the two assigned cumulative reports change. The resolved precedence decision and all accepted schema/ACL/audit/Outbox/recovery/history obligations remain binding. Controller owns the missing-path disposition and later independent M1 disposition; Database/Security own effective ACL and real-data census; SRE/Platform own deployment readiness. No commit/stage/push/PR/merge/approval/ready/reviewer/external/issue action, code review or subagent dispatch occurred. No M1/M2 success or acceptance is claimed.

## Implementation Fix 2 — December 4, 2026

### Current Source Evidence

Task `pa49-trial-policy-write-implementation-fix2-gpt-20261204-01` resumes the dirty implementation under the user's explicit instruction and accepted fixes5–7. Earlier absent-V022/IAM-only/path-stop statements in this cumulative report describe their historical tasks, not the current source. Input HEAD is `0e90ea93ceb7bb521f5240e239a96695c821dd8a`, resolved read-only through the mapped Windows gitdir; dirty source is not represented by that HEAD or a tested SHA. Accepted plan, fixes, Control/reviews, metadata/OpenAPI/activation contracts and V001–V021 remain unchanged from this task's entry.

| M1 obligation | Repaired source/oracle; not an executed PostgreSQL result |
| --- | --- |
| Existing append privileges, no new append grant | V004 already supplies entitlement runtime platform/audit USAGE and both append EXECUTE rights. PA49 repository now keeps entitlement DML and both appends under `entitlement_metering_role`, checking the same physical connection/login/PID/transaction witness before/after. IAM only rereads current authority. V022 retains its sole four-content-column UPDATE grant, with no new append privilege or predecessor change. |
| Trigger enrollment and guard behavior | V022 drops/recreates only the existing `trg_trial_policy_version_guard`, now BEFORE UPDATE OR DELETE on the same invoker function. Schema IT checks event mask27, enabled row/before binding, function owner and search path, canonical-draft/published/legacy DELETE rejection and existing positive draft/publication/disable controls. Runtime DELETE denial42501 is separately asserted. |
| Exact four-new/eight-total column tuples | Canonical before/after column ACL maps must equal the predecessor map plus only `granted_seconds`, `valid_days`, `snapshot`, `snapshot_sha256` UPDATE entries. The exact eight-total oracle also includes `published_by_employee_id`, `enabled`, `published_at`, `revision`; every UPDATE tuple must have grantee `entitlement_metering_role`, grantor `entitlement_metering_owner`, grantable=false. All UPDATE grantees/grantors are enumerated so unexpected entries cannot hide behind a filtered count. No table-wide UPDATE/DELETE/TRUNCATE is allowed. |
| Atomic rollback and canonical ACL restoration | Forced V022 transaction failure must restore constraints, full predecessor column ACL map, function and original trigger definition/event mask, plus canonical append ACLs. Routine capability tests restore owner-issued entitlement EXECUTE as `audit_owner` and `platform_reliability_owner` and compare full canonical grantor/grantee/privilege→grantable maps, never incidental ACL array order. IAM EXECUTE remains true but cannot rescue a denied entitlement append. |
| Exact pristine provisioning graph | Shared activation fixture captures PA25 check exit/stdout/stderr before its existing test-only activation login and two SET memberships are created. Role IT checks that successful pristine result, not the deliberately augmented graph. A nonzero psql process status is not a grant-option count. Existing450/customer92/7-logins/12-memberships/8-operations-SET semantics are not weakened or expanded. Activation still runs with its original temporary memberships. |
| No unrelated lifecycle/schema repair | `entitlement_grant.granted_units` is the lifecycle evidence column, without changing `trial_policy_version.granted_seconds`, API fields, issuance or activation production code. Legacy NOT VALID/default/publisher/FK behavior remains as planned; no row repair/backfill, new routine identity, table, trigger identity or down migration is added. |

The updated migration is3,248 actual raw LF-only bytes, zero CR. Its actual raw SHA256 is `f010637041abf605e86a3c7ce992fec38f80959b6e53226cccb6a18197791904`; LF-normalized SHA256 is identical. The entry dirty V022 raw SHA256 was `423595eff84aaa09c81fe4dc5f446e51931d4b80edddc90a688e6f3db2f86302`. These are directly measured source bytes in this checkout, not Git blob or deployed migration custody.

Flyway-style source CRC32 changes from historical dirty-draft **-843914132** to **533289699**. Provisioner history, schema IT and both existing checksum/strict-inverse consumers are synchronized; all22 source history pins independently reproduce. V001–V021 bytes are unchanged. No already-applied V022 database is contacted or repaired, and no applied checksum/history row is claimed from this task.

### Executed Checks And Limitations

- Final Linux-native new-unit suite: **56/56**, six original classes/method identities, failures0/errors0/skips0. All368 production and263 test sources compile. Startup instrumentation uses the existing cached Mockito JAR because sandboxed dynamic self-attach fails; no repository test/runtime configuration or dependency is changed. Exact command, earlier failed attempts, logs and copied six-suite XML are recorded in the cumulative implementation report and `/tmp/pa49-implementation-fix2/`.
- Offline CI helper: **91 tests PASS**. Static checks confirm unit151/1360, IT57/856, unchanged schema8/lifecycle14/role8 allocation, exact450 distinct monitored ACL rows/customer92, all22 source checksum pins, +4-only V022 grant, no IAM append switch, and preservation of all predecessor/accepted contract/plan bytes. These are not effective database ACL or runtime results.
- Existing `CustomerEvidenceBoundaryTests`: **4/4 PASS**, zero failures/errors/skips; the subsequent build recompiles all263 final test sources. The separate PostgreSQL checksum/strict-inverse consumer is updated but unrun. Scoped Git whitespace check exits0. Final raw custody shows exactly13 changed paths (eleven implementation/test/provisioning plus these two reports), no new/removed nonignored paths, and2,816 other entry files unchanged; generated/ignored build outputs are excluded.
- Windows Maven, Docker and PowerShell launch probes each exit1 at WSL `UtilBindVsockAnyPort:309: socket failed 1`, before Windows execution. Linux Docker exits1 on permission denied at `/var/run/docker.sock`. Neither working Windows-native execution nor a PostgreSQL16 server is established. Windows host installation/availability is unknown, not proven absent; no sandbox, socket, daemon or Git configuration is changed.
- **NOT RUN:** requested Windows-native56, all three new PostgreSQL ITs/30 methods, fresh/upgrade/legacy census/forced-DDL-rollback and effective four-new/eight-total/450/customer92/topology/actual-grantor probes; same-witness append denial atomicity and activation/race/fault/commit-ack/recovery/pool behavior; full suites, packaging/contracts/hosted/live gates. No unavailable test is disabled or represented as pass. Historical six-failure observations are not rerun or self-closed as database findings.

### Stop And Residual Ownership

Source fixes are complete for the six supplied defects, but **M1 and M2 remain unproven at PostgreSQL runtime**. Database/Security own effective +4-only/eight-total and real-data legacy census evidence; Backend/IAM own authority/atomicity/recovery evidence; SRE/Platform own deployment and runtime readiness. The implementation report is the current command/result ledger. Stop before code review: no reviewer/subagent, stage/commit/push/PR/merge/approval/ready/external/issue action or readiness/tested-SHA claim occurs.

## Final Superseding Custody and Append Ownership — 2026-12-04 Code-Review Fix 1

This section supersedes all earlier custody and append-role statements in this artifact. Earlier sections remain historical attempts, not current V022 or runtime authority evidence.

- Final unchanged V022__operations_trial_policy_drafts.sql: **3,487 bytes**, signed Flyway CRC32 **-1778894221**, LF/raw SHA256 **b54a022c6afd98192136c6dc47e8010614799cafc79139cde4eb118f77352f8b**. V001–V022 are not edited by this fix.
- IAM is authority-read-only. The existing entitlement runtime executes **audit.append_fact** and **platform.outbox_append** under **entitlement_metering_role**, on the same enlisted connection, witness and transaction as the policy mutation. No new append privilege is granted. The final guard is enrolled as BEFORE UPDATE OR DELETE; function identity, owner and search path remain unchanged.
- Final inventories remain 22 migrations, monitored450/customer92, seven logins/twelve memberships/eight Operations SET edges, four new/eight total non-grantable entitlement UPDATE column tuples, 368 production/263 test Java files, 25 resources/393 manifest entries, Surefire151/1360 and Failsafe57/856. Inventory is not a new execution claim.
- The current fix's commands/results, exact current documentation pins and runtime blocker are recorded in pa49-operations-trial-policy-write-code-review-fix-1.md. Linux Docker cannot access /var/run/docker.sock (permission denied); this dispatch does not claim PostgreSQL runtime, M1/M2 acceptance, deployment readiness or global legacy validation. Existing issuance bytes and historical evidence remain unchanged. Stop before re-review.
