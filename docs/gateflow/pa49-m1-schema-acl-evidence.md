# PA49 M1 Schema/ACL Evidence — Blocked, Not Implemented

## Custody And Milestone Status

- Task: `pa49-trial-policy-write-implementation-gpt-20261203-01`; date: 2026-12-03.
- Worktree: `/mnt/c/Users/Administrator/.codex/worktrees/pa49-next-work-unit/codex-call`.
- Observed input HEAD: `37996a2af5a37e305d3b62929787a2d59fab41b3`; accepted plan checkpoint: `b53b674dcb72d673174e33b945125bb40620246e`. Only committed intervening path: Control.
- Runtime: OpenAI assistant in Codex CLI; no independent serving-model/tier attestation.
- **M1 is NOT IMPLEMENTED and NOT ACCEPTED. M2 is NOT IMPLEMENTED and NOT ACCEPTED.** This separately assigned report records the stop and source custody, not a successful independent schema/ACL milestone.
- No V022 file was authored, executed or checksummed. No schema/ACL/provisioning delta exists. No PostgreSQL runtime census or effective-privilege result was obtained. There is no post-implementation tested SHA or deployment/live approval.

## Controller Blocker

`PA49-IMPL-BLOCK-01`: cumulative-plan §4.2 line106 requires 401/403/404-before-body, and §6.1 line187 requires a current-session role check. However §4.1 lines85–89 requires controller/binder → typed four-method command → transactional employee authority. Existing `VerifiedEmployeeSession.java:5` and the principal's `OperationsSubjectLifecycleService.Caller` at line13 carry only employee ID/audience, not role/status/revision. `EmployeeBearerAuthenticator.java:31` validates those fields and audience, not ADMIN authority. `OperationsCatalogDraftController.java:35` binds the body before invoking a command; the historical `OperationsCatalogDraftWebTests.java:74` explicitly freezes `structuralValidationPrecedesProviderAndAuthority` (invalid `{}` →422 even without a command provider). Paths are under the existing production/test Java package roots; the implementation report lists their complete paths and transaction-port evidence.

Discriminating vector: exact new create route + valid ACTIVE OPS bearer + JSON `{}`. The specified binder-first flow returns422 before current authority is consulted; literal 403-before-body needs an earlier role decision that the trusted session cannot supply. This is a source-derived conflict, not an executed HTTP result. Existing route404/authentication401 precedence is not disputed. No historical sibling test is proposed for modification.

Controller must clarify the PA49-only precedence or authorize a concrete pre-body authorization flow with reconciled transaction/interface/scope/test obligations. No extra transaction, changed session/verifier, deferred binder or alternate wire behavior has been selected. The stop follows the dispatch's explicit adjudication rule; it does not undo plan acceptance or any earlier closure. The full finding and discriminating request are in `docs/gateflow/pa49-operations-trial-policy-write-implementation.md`.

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

No overlays or historical-hash refresh occurred. docs14 raw/LF SHA256 remains `9e302169c837df1fa3c5f28182b786fe452a8fb75ea8bd21d0638a275a046670` / `b38304559c964ef157ebf0e3133759df8fb5c0364af8cd2f2739708b48e0a18f`; docs15 remains `db2f9b5a548288b71be4566ce1b820b9a9ffd0118978c24f92bdcc69d6aab5a0` / `0b3b996e3e4a4acc3cb38211290be5ae874d66e7c63d670958b8bc23f67b9b02`. Each has zero PA49 markers, as expected before implementation. README/runbook/Java digest consumers remain unchanged; no suffix-pin implementation or tamper-test pass is claimed.

The measured baseline remains Java359/253, resources24, migrations21, unit145/1304 and IT54/826. No new test identities exist and no allocation amendment was made. The accepted +56 unit/+30 IT methods and 9 production/10 test-support Java paths remain unimplemented. The accepted IVR V022 historical-filter exclusion remains required but unapplied.

## Exact Commands, Results And Unrun Gates

| Command | Observed result |
| --- | --- |
| `git status --short` | Fatal Windows gitdir resolution failure; no metadata repair. |
| `git --git-dir=/mnt/d/codex-call/.git/worktrees/codex-call30 --work-tree="$PWD" status --short` | Exit0; initially only pre-existing untracked `.codex`. |
| `git --git-dir=/mnt/d/codex-call/.git/worktrees/codex-call30 --work-tree="$PWD" rev-parse HEAD` | Exit0; input SHA above. |
| `git --git-dir=/mnt/d/codex-call/.git/worktrees/codex-call30 --work-tree="$PWD" log -3 --oneline` | Exit0; input HEAD, `b53b674d`, `1347af4e`. |
| `git --git-dir=/mnt/d/codex-call/.git/worktrees/codex-call30 --work-tree="$PWD" diff --name-only b53b674dcb72d673174e33b945125bb40620246e HEAD` | Exit0; Control only. |
| `python3 -B -m unittest discover -s .github/scripts -p 'test_ci_validation.py'` | Exit0; 91 unchanged offline-helper tests in 1.679s, OK. Not M1 evidence. |
| `docker info --format '{{.ServerVersion}}'` | Exit1; permission denied at `/var/run/docker.sock`; no server version/PG16 runtime established. |
| `./backend/mvnw -v` (repository root) | Exit1; WSL `UtilBindVsockAnyPort:309: socket failed 1`. |
| `./mvnw -v` (cwd `backend`) | Exit1; same WSL socket error; no Maven/Java build/test started. |

Read-only inline Python checks (`python3 -B - <<'PY'`) captured raw SHA256 for 2,794 tracked regular files in `/tmp/pa49-blocked-baseline.json`, checked plan/session/controller source premises, measured the inventory using the existing CI helper's `source_inventory`/`TEST_METHOD`, and checked the frozen sibling structural422 assertion. They exited0; no database or Java execution is implied. The implementation report gives the checked source premises and input hashes. Final report-only scope verification follows report creation.

**NOT RUN:** fresh22/upgrade021→022/legacy census/DDL/ACL/denial/rollback M1 probes; all new-class and PA44/audit/module focused Java runs; focused container verifications; `./mvnw -B -ntp -Pcontainer-smoke clean verify`; clean fast-unit run/fresh `unit-reports` XML; M2 behavior/race/authority/fault/commit-ack/recovery/clean-pool probes; packaged-JAR indexing and default/custom-error web smokes; runtime dependency list and production firewall; `npm ci`/`npm run check:s3`; IVR/security/acceptance semantic gates; all hosted/provenance/tested-SHA/runtime-tree gates. They remain unrun due to the adjudication stop, with the independent Docker/Maven limitations recorded above. No old result or static source count substitutes for these gates.

## Stop And Ownership

Controller owns the precedence clarification and later M1/M2 dispositions; author has not amended the plan or made an acceptance decision. Database/Security still own later effective-ACL review and real-data census; SRE/Platform still own deployment/runtime readiness. Source/test/migration/config/docs-overlay implementation must resume only after the conflict is dispositioned. Only the two explicitly assigned reports are authored. No commit/stage/push/PR/merge/approval/ready/reviewer/external/issue action or subagent dispatch occurred.
