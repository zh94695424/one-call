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
