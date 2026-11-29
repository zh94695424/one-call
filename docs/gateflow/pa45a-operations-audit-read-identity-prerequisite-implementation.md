# PA45A Operations Audit Read Identity Prerequisite — Implementation Evidence

- Work unit: `PA45A-operations-audit-read-identity-prerequisite`
- Task label: `pa45a-identity-implementation-qwen4max-20261129-01`
- Runtime/provider: Codex runner / Qwen4 Max `qwen4max`
- Gate: `implementation S1` (one behavior slice)
- Accepted plan SHA256: `c5eca40a70688b64fe9c1416579d810d8ee47d9a9b3d7d4ff8e2ba4fab95aadc` (re-measured from `docs/gateflow/pa45a-operations-audit-read-identity-prerequisite-plan.md`, raw==LF, matches)
- Date: 2026-11-29 (Asia/Shanghai)
- Status: see §12 (terminal state)

## 1. Exact operation implemented

Exactly one production provisioning edge added to `backend/ops/postgresql/pa25-runtime-identities.sql`:

```
GRANT audit_reader_role TO pa36_operations WITH ADMIN FALSE, INHERIT FALSE, SET TRUE
```

(executed by the existing idempotent edge loop as `GRANT %I TO %I WITH ADMIN FALSE, INHERIT FALSE, SET TRUE` with the new `('audit_reader_role', external_names[4])` VALUES row inserted before `('ivr_role', external_names[4])`).

PA25 current graph moves 7 logins / 11 memberships → 7 logins / 12 memberships; shared-context targets 4→5 (`audit_reader_role` added); capability boundary 13→14 (9 effective + 5 shared); boundary names 17→18 (4 external + 14). `effective_roles=9` unchanged; `audit_reader_role` is a shared-context target, NOT a monitored effective role. All 449 ACL tuples preserved; the original 11 memberships unchanged; all frozen migration inputs byte-identical.

Five exact PA25 edits (the only diff hunks in the file):
1. `shared_context_targets` array: appended `'audit_reader_role'` (4→5).
2. Ops SET-whitelist array in the membership predicate: appended `'audit_reader_role'` (7→8 targets for `external_names[4]`).
3. `edge_count <> 11` → `edge_count <> 12`.
4. VALUES edge list: added `('audit_reader_role', external_names[4])` before `('ivr_role', external_names[4])` (11→12 rows).
5. Both echo markers: `PA25_APPLY_OK` / `PA25_CHECK_OK logins=7 effective_roles=9 memberships=11` → `memberships=12`.

No second edge, no new role/login/schema/table/column/function/index, no V001–V020 change, no V021, no direct `audit.audit_fact` privilege to `pa36_operations`, no application/enum/API/pool/credential change, no audit API/controller/service, no `OperationsReadContext.Role.AUDIT`, no access event, no Outbox write, no production/live action or readiness claim.

## 2. Changed paths (exactly 23 implementation paths + this artifact)

Raw = working-tree bytes (CRLF, `core.autocrlf=true`); LF = normalized (`\r\n`→`\n`), the form CI checks out and guards pin.

| Path | Raw SHA256 | LF SHA256 |
| --- | --- | --- |
| `.github/workflows/ci.yml` | `2862a95f9721676cdcc96e9c78c48128d2d0bbaf38a45cff2aac72cce1885fcd` | `e88dd5dc541b0b7ada92d4790417210a166691e48374c2b1ae36d35ba55ceb70` |
| `backend/README.md` | `bb6ac63f264d27456adb5378fa5cea9030a73abc8313c95e4cee36873ef73392` | `d303105875ff976fa48744419be478d333ed1449e5bebd2c0979071adbe91528` |
| `backend/ops/postgresql/pa25-runtime-identities.sql` | `8d2d34efdccdd26097f595d9ab95b316c4657af0b5ab85e7e3069fda45d62a87` | `798c586a5ec325e3194bc89c8309533e1abf229c928af49ecd7efab63d47c8be` |
| `backend/src/test/java/com/onecall/archtests/architecture/CustomerCatalogOfferReadAclBoundaryTests.java` | `30b00cf32d3fda5b51e557620b19f27dde53eeb1f3443c896a4ba44f5e97e2b4` | `0fc77d3d1ddb0e1528e4ea307963922b204d106e63e5b1b4b3ac9e52a1b7463c` |
| `backend/src/test/java/com/onecall/archtests/architecture/EvidenceRoleIvrAssociationAclBoundaryTests.java` | `ab826830d7f71c40931efcbf400cf24ecad7adc77c75cc317cbf25051be18114` | `1556a6b3fcdb83304f2d865846a265f812fa54b36b28073b69b618b1def3e669` |
| `backend/src/test/java/com/onecall/archtests/architecture/OperationsActivationReadBoundaryTests.java` | `3e2047e64d59b2c4b83b1ac42db7391cbbb739d5e7c85ed77c291db6842aa505` | `e49d38b309eb4a1ffd2a722075adb7a7882bef5f91229d0f6d1e1cb26b092cf1` |
| `backend/src/test/java/com/onecall/archtests/architecture/OperationsCatalogDraftBoundaryTests.java` | `bea85181f71e98e5e2e3751c13259b746165b8587633b63fa90e6b212ab6ef0c` | `0ac4d6cae8442c5c949b2877f15692620896d5fad4c597cd1dded3a84f8d4844` |
| `backend/src/test/java/com/onecall/archtests/architecture/OperationsCatalogVersionBoundaryTests.java` | `83a39d0c052ddffc8176cd213d0a65eaad099d2d505e87d3bd8598b57d8ee194` | `90778ac2cd2250a7c76fe9df2d68cbccfaba095f86869fcc65c1c980a15daab0` |
| `backend/src/test/java/com/onecall/archtests/architecture/OperationsIvrSessionReadBoundaryTests.java` | `0722c01d11987476e229137b64596c6bdb3c1281b8daef10e650e8b018e6b45c` | `5587685838fd43803b48225b8f2ec317dd2f0e86b30eba2a0222716680aeb086` |
| `backend/src/test/java/com/onecall/archtests/architecture/OperationsLifecycleBoundaryTests.java` | `3a772bcd4c63e9a6797eb5fab2abb1515f49644c790628f7a0162d8484d7476e` | `9d76ff40c7c5f3bca42d6bb9f4097dc3953c1fdd2e53f15b645242108434ec3e` |
| `backend/src/test/java/com/onecall/archtests/container/CustomerBusinessNumberReadPrivilegeIT.java` | `ed63eaf281fe44947bf1fb77c49358b4d1c8585c2a98bc86a5b880af9cf1e1d3` | `346b95bdf50c7db56884c97f91a9a9111b18764dc9a662b43c97252184b147cf` |
| `backend/src/test/java/com/onecall/archtests/container/CustomerCatalogOfferReadPrivilegesIT.java` | `1f5a647224e3548432869bcf8337ad3d6edcc7bd095ab26566b4745bcf985f43` | `3e3d5a8ccf204d932e6c5390d5975bff1cf01150f8d84d5e75c9fb421d5be105` |
| `backend/src/test/java/com/onecall/archtests/container/CustomerOrderRoleLeastPrivilegeIT.java` | `51fca1b3a02b26290b3e68757272309921e878245ed01089e2ee11288b752327` | `9d85f3ac682a5076465d949626353c34c6757d8e47737f932552b1be4f8508b6` |
| `backend/src/test/java/com/onecall/archtests/container/DatabaseRuntimeAclRbacHardeningIT.java` | `a7e9dee459cfd642b7eddb145fff4967e218bb8a7405cdfa50170322df796f12` | `0817632081e928c737022eadd475e2200f06a08e856f4ac8d5920574ef561bb7` |
| `backend/src/test/java/com/onecall/archtests/container/EvidenceRoleIvrAssociationAclIT.java` | `b92c0eb34b39e1e90adf29c53be0853f8127b1a37d5378b51274b74aa3dbadc0` | `9bd1582fecf272bb920dc21d4014ac91c2ca8d95ed42ea1e51b5066c53d07f56` |
| `backend/src/test/java/com/onecall/archtests/container/OperationsActivationReadsIT.java` | `4c863c9f554910e9d885e3c3add9f9c3ab4689bc0b8c0d0ad9e537659670d516` | `85d96135530bb59fae47f417e18321f7398ede5ddc82ca47a5c53e1a12d7d436` |
| `backend/src/test/java/com/onecall/archtests/container/OperationsCatalogDraftFixture.java` | `8a17bcade872737eddcabb33f513c55314482323438fe370ab2818b290e4acde` | `1a18643cb00471edb130080030a47063a01560f8f366c218280e7798e470cf49` |
| `backend/src/test/java/com/onecall/archtests/container/OperationsIvrSessionReadsIT.java` | `530d9f0cd3d562582e03e714136089fb5ff2087c21436549f37aaf9d41c789ab` | `3afa67c3aba7a85d55f2fa90157827af64a48faa64ec77d0e01959410a8c6729` |
| `backend/src/test/java/com/onecall/archtests/container/OperationsOrderReadRoleLeastPrivilegeIT.java` | `6ebdfd36626d21b82481ed95a341f8cc58d49f883d7150646ea28f4bae42f4dc` | `d9668a2dd09c00bed26ba78bb4bd6de6c3b94cdce240a60259ab90d20be28fd8` |
| `backend/src/test/java/com/onecall/archtests/container/OperationsTrialPolicyReadRoleLeastPrivilegeIT.java` | `41c670e67c264d6f84ca3d60373a5ba275391b92ea2669b8c4ea766ea93973c9` | `c7f3bd721b8add47ba749ef8ab4bc66fd6a533abafe04482bbb36e8f5eba8b28` |
| `backend/src/test/java/com/onecall/archtests/container/ProductionDatabaseIdentityProvisioningIT.java` | `2b9efd46302d1d8aa925ccdfee7501074faa4536200ca5dfd431d18fa368db47` | `4ea6ac668ffb38f86eee8b71650c3f548f9dd37eff486692f8051d4697702061` |
| `docs/17-production-security-design-spec.md` | `933e512c8afcbc9cefef820ec8d6b194f272cf288dbead79dc5da49a8d5602d5` | `9f5590b0c51a96651289e082a239db726160d7bc6111d92a0dbffdeddf7ce60f` |
| `docs/operations/pa25-production-database-identity-provisioning-runbook.md` | `7be22f782135e341bb98a1505b207b967981f20d07e6339036b0f545e840f8da` | `71e1943ddfe1a643b741e664fd410d658217e62ebb7f57abb55f250d228f9855` |

No other path modified. No `.codex`, no `target/`, no generated or private helper file in the change set. This evidence artifact is the single additional allowed path.

## 3. Current pins re-measured from final bytes

- PA25 script LF `798c586a5ec325e3194bc89c8309533e1abf229c928af49ecd7efab63d47c8be` (raw `8d2d34efdccdd26097f595d9ab95b316c4657af0b5ab85e7e3069fda45d62a87`).
- docs17 whole-file LF `9f5590b0c51a96651289e082a239db726160d7bc6111d92a0dbffdeddf7ce60f` (raw `933e512c8afcbc9cefef820ec8d6b194f272cf288dbead79dc5da49a8d5602d5`).
- runbook LF `71e1943ddfe1a643b741e664fd410d658217e62ebb7f57abb55f250d228f9855` (raw `7be22f782135e341bb98a1505b207b967981f20d07e6339036b0f545e840f8da`).
- README LF `d303105875ff976fa48744419be478d333ed1449e5bebd2c0979071adbe91528` (raw `bb6ac63f264d27456adb5378fa5cea9030a73abc8313c95e4cee36873ef73392`).
- ci.yml LF `e88dd5dc541b0b7ada92d4790417210a166691e48374c2b1ae36d35ba55ceb70` (raw `2862a95f9721676cdcc96e9c78c48128d2d0bbaf38a45cff2aac72cce1885fcd`).
- 28-entry current composite `0086df8394da189c406ffe9fb6e04f359d9b937c3d846647cd82cf4d9247279a` — independently reproduced (unsigned-byte-ordered `path\0hashhash` binary) and pinned in `OperationsIvrSessionReadBoundaryTests` and `OperationsIvrSessionReadsIT`; all 28 LF pins re-verified against final file bytes.
- Method-identity-set digest re-pinned `5007aaf9…` (old) → `dbc8ee63c0839de1475c9bdd55cfcdbadf10e635eccbcc1e4635a39d03cd4660` (measured; `CustomerCatalogOfferReadAclBoundaryTests:149`); independently reproduced from final test sources. Counts preserved: unit=1241, integration=785, annotation lines=2027.
- docs17 exact-prefix stripping: content from the unique `## PA36 Current Runtime Boundary (V018)` heading onward, LF-normalized, hashes to the frozen `4e7df589380f70ba7e9e1a5b7e9c1542ca6ed89313a775dacfc91e109852ceb6` — reproduced exactly; frozen tables keep this pin.

## 4. Frozen inputs verified unchanged

- V001–V018 raw/LF migration hashes: unchanged (all 28 composite LF pins verified against final bytes; Flyway validates 20 migrations in-container).
- V019/V020 LF pins `32fc494347cb88acca8b8f3d882cef5d357d76195e501df45cad056f9b50659e` / `804c46dda94cdfdf609b16057200fe5a9a526f288ef291ad82fc71edeeaf19dd`: unchanged.
- OpenAPI `api/openapi/onecall-v1.openapi.yaml` raw `0ef64251846ce6f23e136bdcaa39e45a6cc9d54d5f86470b8589d8d14fc94c68` / LF `ce8de66d9bbc3c3e2fbbc6469f146e6d7e9b58223d3fd7c2187e95c26a6e7e30`: unchanged.
- docs12/14/15 hashes: unchanged (composite pins verified).
- Historical PA25 reconstructions `ae0261bf…`, `8f02d4d4…`, `b5e4bbde…`; historical-body hashes `8f96a69c…`, `8b2daec1…`, `fb6ab282…`; frozen PA35 26-row composite `ed03b90f…`; historical-current 27-entry composite `738652e4…`: byte-identical, asserted green by boundary/container guards.
- Production source/resource manifests: 372-entry manifest `664826a15d1939d089944a8db5e07cdacdc9665c87b27780e535df1ce54f4cbd` independently re-measured and unchanged; `6a1d7708…`, `62536cca…`, `943375ab…` guards green. `src/main/java`=349 files, `src/main/resources`=23 files, zero changes.
- Frozen PA35 tables, historical PA25 reconstructions and `docs/gateflow` history: never edited.

## 5. Docs decisions

- Append-only supersession: docs17 gains a new leading section `## PA45A Current Audit Read Identity Boundary — 2026-11-29` (heading unique); every byte from the unique `## PA36 Current Runtime Boundary (V018)` heading onward is preserved (exact-prefix strip reproduces frozen LF `4e7df589…`).
- Runbook and README gain a PA45A addendum before the unique `<!-- PA36 HISTORICAL BODY -->` marker (exact `\n<!-- PA36 HISTORICAL BODY -->` count = 1 in each); historical bodies byte-preserved.
- Superseded seven/eleven wording retained as historical-era text under explicit PA45A supersession notes (accepted plan R2); current guards assert 8 SET targets / 12 edges.
- All `security-*-map` markers consumed by `security/validate.mjs` preserved exactly once; PA45A section adds none. A3 s3 validator passes (see §9).
- `audit_reader_role` documented as fifth shared-context target (SET-only, non-inheriting, non-admin), not a monitored effective role; no direct login table grant documented or implemented.

## 6. Method renames (five) and digest re-pin

| Old | New | Location |
| --- | --- | --- |
| `pa25DefinesOnlyTheElevenApprovedNonInheritingEdges` | `pa25DefinesOnlyTheTwelveApprovedNonInheritingEdges` | `EvidenceRoleIvrAssociationAclBoundaryTests.java:117` |
| `pa25ApplyAndCheckEnforceExactElevenEdgeTopology` | `pa25ApplyAndCheckEnforceExactTwelveEdgeTopology` | `EvidenceRoleIvrAssociationAclIT.java:760` |
| `operationsLoginSetsExactlySevenRolesAndRestoresSessionContext` | `operationsLoginSetsExactlyEightRolesAndRestoresSessionContext` | `EvidenceRoleIvrAssociationAclIT.java:778` |
| `existingSevenLoginElevenEdgeGraphRemainsUnchanged` | `existingSevenLoginTwelveEdgeGraphRemainsUnchanged` | `CustomerCatalogOfferReadAclBoundaryTests.java:111` |
| `allSevenLoginsElevenMembershipEdgesAndCredentialsRemainUnchanged` | `allSevenLoginsTwelveMembershipEdgesAndCredentialsRemainUnchanged` | `CustomerCatalogOfferReadPrivilegesIT.java:473` |

All five new names synchronized in `.github/workflows/ci.yml` inventory lists; method/class/annotation counts unchanged (1241/785/2027); digest re-pin measured, never invented. Historical-provision keep-7 assertion retained in `CustomerCatalogOfferReadPrivilegesIT.java:522` (plan reference :502 pre-edit): after `provisionHistorical()` the ops SET-edge count stays 7. Ordered eight-name role strings identical in `OperationsOrderReadRoleLeastPrivilegeIT.java:33` and `OperationsTrialPolicyReadRoleLeastPrivilegeIT.java:33`: `activation_consent_role,audit_reader_role,catalog_order_role,entitlement_metering_role,evidence_role,ivr_role,operations_iam_role,subject_number_role`.

## 7. PostgreSQL 16 evidence (SQLSTATE separation, probes, restoration)

All proofs execute on PostgreSQL 16.16 (Testcontainers, `postgres:16`) via the focused and full Failsafe runs (§8); the assertions below are the exact executed probes.

- Apply/check markers: `PA25_APPLY_OK` / `PA25_CHECK_OK logins=7 effective_roles=9 memberships=12` (both echoed by the script; asserted literally in guards and ITs). Idempotent re-apply and check-only runs leave `pg_authid` and all ACLs byte-identical.
- Exact 12-edge topology: `EvidenceRoleIvrAssociationAclIT.pa25ApplyAndCheckEnforceExactTwelveEdgeTopology` and `CustomerCatalogOfferReadPrivilegesIT.allSevenLoginsTwelveMembershipEdgesAndCredentialsRemainUnchanged` assert the full edge set; the new edge tuple is `audit_reader_role|pa36_operations|false|false|true|true` (admin=false, inherit=false, set=true, superuser grantor). Original 11 edges unchanged; credentials (`pg_authid` snapshot) unchanged.
- Operations SET count 8: `operationsLoginSetsExactlyEightRolesAndRestoresSessionContext`; ordered role strings in both least-privilege ITs (§6). Capability boundary 14 / boundary names 18 derived from 9 effective + 5 shared + 4 external constants (`ProductionDatabaseIdentityProvisioningIT:74-76`).
- SET matrix: 98 probes, 15 allowed / 83 rejected (`assertThat(allowed).isEqualTo(15); assertThat(rejected).isEqualTo(83); allowed+rejected==98`, `ProductionDatabaseIdentityProvisioningIT:308-310`); every non-self `SET ROLE` across logins denied `42501`.
- Direct login access denied: on a writable `pa36_operations` connection (`transaction_read_only=off`), `SELECT count(*) FROM audit.audit_fact` → SQLSTATE `42501` (`ProductionDatabaseIdentityProvisioningIT:334`).
- Audit reader SELECT succeeds: `SET ROLE audit_reader_role` → `current_user=audit_reader_role`, `session_user=pa36_operations`; `SELECT count(*) FROM audit.audit_fact` succeeds (>=0) (`:335-337`).
- Writes denied at ACL layer on writable connections: INSERT/UPDATE/DELETE/TRUNCATE on `audit.audit_fact` as `audit_reader_role` → `42501` each (`:338-342`); `has_table_privilege('pa36_operations','audit.audit_fact','SELECT')=f` and reader-role INSERT/UPDATE/DELETE/TRUNCATE all `f` (`:348-350`).
- Read-only wrapper separation: `BEGIN READ ONLY; SET LOCAL ROLE sharing_command_role; UPDATE sharing.evidence_share_grant …` → SQLSTATE `25006` (read-only transaction failure, distinct from ACL `42501`) (`:328-330`); pool wrappers (`sharingQuery`, `customerQuery`, `publicShareQuery`, `evidenceMediaRead`) probed separately via `transactionProbe`.
- Restoration exact: `RESET ROLE` → `current_user=session_user=pa36_operations`; role/session/backend (`pg_backend_pid`), `transaction_read_only`, isolation and settings restored on success and failure paths (pool proofs in `CustomerCatalogOfferReadPrivilegesIT.customerPoolRestoresRoleTransactionAndSettingsOnSuccessAndFailure` and operations pool proof).
- 449 ACL tuple oracle retained: `assertThat(actual.size()).isEqualTo(449)` and full-oracle equality (`ProductionDatabaseIdentityProvisioningIT:1400`, `EvidenceRoleIvrAssociationAclIT:654`); 432/449 delta-oracle recovery chains green.
- Historical replay (R1): 11-edge historical script path uses `successHistorical` (literal `memberships=11`); current path uses `success` (literal `memberships=12`); frozen V018/V019/V020 replays green without migration edits.

## 8. Validation commands and results

Executed from the implementation worktree with the repository Maven wrapper (Maven 3.9.9) on Linux JDK 21.0.13+9 (CI pins), Docker 29.1.3, `postgres:16` (PostgreSQL 16.16). Windows-default `java`/`mvn` binaries were bypassed via `JAVA_HOME=/opt/jdk21 PATH=/opt/jdk21/bin:$PATH`; no tool install/upgrade performed.

1. Git preflight (§10) and `git diff --check`: PASS (clean).
2. Focused unit/boundary guards (plan §10 exact command, 9 classes):
   `./mvnw -B -ntp -Dtest=CustomerCatalogOfferReadAclBoundaryTests,EvidenceRoleIvrAssociationAclBoundaryTests,OperationsActivationReadBoundaryTests,OperationsLifecycleBoundaryTests,OperationsIvrSessionReadBoundaryTests,OperationsCatalogDraftBoundaryTests,OperationsCatalogVersionBoundaryTests,CustomerOrderCreationBoundaryTests,CustomerOrderReadBoundaryTests test`
   Final-byte re-run: **69 tests, 0 failures, 0 errors, 0 skipped, BUILD SUCCESS** (9 classes: 8+8+8+8+8+8+8+8+5). An earlier identical focused run (pre container-IT fixes) was also 69/0/0/0; unit boundary sources were unchanged by the later container-IT fixes.
3. Focused PostgreSQL 16 Failsafe set (plan §10 exact command, 13 ITs incl. both draft-fixture consumers `OperationsCatalogDraftLifecycleIT` and `OperationsCatalogDraftRoleLeastPrivilegeIT`):
   `./mvnw -B -ntp -Pcontainer-smoke -Dit.test=ProductionDatabaseIdentityProvisioningIT,EvidenceRoleIvrAssociationAclIT,CustomerCatalogOfferReadPrivilegesIT,CustomerBusinessNumberReadPrivilegeIT,CustomerOrderRoleLeastPrivilegeIT,DatabaseRuntimeAclRbacHardeningIT,CustomerOrderReadPrivilegesIT,OperationsOrderReadRoleLeastPrivilegeIT,OperationsTrialPolicyReadRoleLeastPrivilegeIT,OperationsIvrSessionReadsIT,OperationsActivationReadsIT,OperationsCatalogDraftLifecycleIT,OperationsCatalogDraftRoleLeastPrivilegeIT failsafe:integration-test failsafe:verify`
   Final-byte re-run: **180 tests, 0 failures, 0 errors, 0 skipped, BUILD SUCCESS, FIT_EXIT=0** (13 ITs, 44:03 min, log `/tmp/pa45a-focused-it-final.log`). The first focused execution exposed three real defects (180 tests, 2 failures + 1 error; log `/tmp/pa45a-focused-it.log`), fixed inside the allowlist (§8 notes) and re-verified; the final focused run is fully green. Partial focused XML is never presented as full inventory proof.
4. Full clean regression: `./mvnw -B -ntp -Pcontainer-smoke clean verify`
   Final authoritative run against final bytes: **BUILD SUCCESS, FULL_EXIT=0; Surefire 1241/0/0/0 (137 classes), Failsafe 785/0/0/0 (50 classes); 187 classes / 2026 methods / 2027 annotation lines; zero skips/errors/failures; total time 01:17 h** (log `/tmp/pa45a-full-verify2.log`). An earlier full clean verify (before the final `successHistorical` refactor in `EvidenceRoleIvrAssociationAclIT`) also passed 1241+785; the final run supersedes it and its XML/JAR feed the CI checkers.
5. CI checker blocks in documented order against fresh full-run XML/JAR (§9).
6. All current pins measured from final bytes (§3); no hash invented.
7. Path membership audit (§10): exactly 23 implementation paths + this artifact.

No false-green focused command: the exact plan §10 `-Dtest`/`-Dit.test` lists were used; partial focused XML is never presented as full inventory proof (full inventory comes only from the clean `container-smoke verify` run).

Implementation-time defects found by the focused runs and fixed inside the allowlist (all re-verified green):
- `CustomerCatalogOfferReadPrivilegesIT` edge query: exclude PostgreSQL 16 default `pg_*` memberships (`WHERE target.rolname NOT LIKE 'pg_%' OR member_role.rolname NOT LIKE 'pg_%'`) so the 11/12-edge oracle counts only PA25 edges.
- `EvidenceRoleIvrAssociationAclIT`: split `success(mode)` (literal `memberships=12`, current script) from `successHistorical(mode)` (literal `memberships=11`, frozen historical reconstruction); the historical-replay topology branch calls `successHistorical("apply")`. Literal `memberships=12` token retained in source for the CI inventory checker.
- `ProductionDatabaseIdentityProvisioningIT`: `has_table_privilege` checks on schema-qualified `audit.audit_fact` moved to the admin connection (login lacks `audit` USAGE); SELECT/write-denial probes remain on the login connection.

## 9. CI checker blocks, OpenAPI/node validators, JAR/firewall

CI checker blocks extracted verbatim (heredoc bodies) from final `.github/workflows/ci.yml` and executed from `backend/` in documented order against the fresh full-run XML/JAR:

1. Inventory/equality checker (ci.yml `run:` block at line 64): source=CI=POM=XML identity equality, historical inventories, PA25 token/pair pins (12 pairs incl. `('audit_reader_role','4')`), literal `memberships=12` source token, five renamed method identities, zero skips/errors/failures.
   **PASS** (exit 0): `PA44 exact source=CI=POM=XML inventory passed: 137/1241 + 50/785 = 187/2026; annotation lines2027; POM50; historical PA43 130/1202 + 48/775 and all older identities retained; zero skips/errors/failures`; PA41 historical chain 116/1127 + 44/738 = 160/1865, line scans 1866, POM 44 includes, all historical identities retained.
2. Bounded default/web JAR smoke checker (ci.yml block at line 3075): default boot (no web server/DB), web-profile boots with `/error` and custom error path, JVM cleanup.
   **PASS** (exit 0): `PA11 bounded default/web JAR smokes passed; no DB/verifier adapter; JVM cleaned up`; default boot has no Tomcat/Netty/Jetty/Undertow/HikariPool; web-profile error-path probes (503/404) exact.
3. Production dependency firewall checker (ci.yml block at line 3243), preceded by its exact shell steps:
   `jar tf target/onecall-runtime-0.0.1-SNAPSHOT.jar > target/jar-index.txt`
   `./mvnw -B -ntp dependency:list -DincludeScope=runtime -DoutputFile=target/pa11-runtime-dependencies.txt`
   Baseline/SSM coordinate comparisons, packaged class/resource parity, adversarial probes.
   **PASS** (exit 0): `PA11 firewall passed: baseline37/34, ssm72/65, counterparts64, dependency-only8, packager1; deltas35/0 and31/0; 116 adversarial probes`; approved legacy-regex collisions positive-first; only packager branch `spring-boot-jarmode-tools-4.1.2.jar`; commons-logging parsed; tuple order group:artifact:type:version:classifier:scope.

Packaged JAR (from the full clean verify): `backend/target/onecall-runtime-0.0.1-SNAPSHOT.jar`, 40283268 bytes, SHA256 `39d7e1357e5f2eb994502392dbb3d8a77849a953d496c4c309c2858f0f4a9d56` (measured; build timestamps make JAR hashes non-reproducible across builds — parity is proven by the firewall checker's class/resource inventory, not by cross-build hash equality).

OpenAPI / contract-regressions (node 22.23.4, exact CI pin; `npm ci` locked toolchain):
- A1 `npm run check:s3`: PASS (executed in the CRLF worktree).
- A2 s3 / A3 s3 / A4 s2 / A5 s1 / A5 s2: PASS when executed against LF-normalized copies of the tracked files (mirror of `git ls-files` content with CRLF→LF, matching CI's LF checkout). Direct execution in the Windows worktree first showed A2/A5 failures caused solely by CRLF line endings in unmodified inputs (`acceptance/validate.mjs` splits on LF only); all A2/A5 inputs are byte-identical to baseline in LF form, and the LF-mirror runs pass. A3 (the docs17 consumer) passes in both forms, proving the PA45A addendum preserves every `security-*-map` marker and the frozen stripped prefix.
- OpenAPI source hash unchanged (§4); no contract change.

Frozen production manifests and source/CI/POM/XML equality: green via boundary guards and checker 1.

## 10. Git preflight and path membership

- Worktree `.git` pointer translated from Windows path; git dir `/mnt/d/codex-call/.git/worktrees/codex-call26`, back-pointer verified.
- HEAD `8a016684fe9a93bef2911669be5e1d535ec88c20` (checkpoint commit). Plan §10 baseline `f1c0cb47a4557d885db5f39a5e8564118773fb04`; delta is exactly two gateflow bookkeeping commits (`a938a376` plan acceptance, `8a016684` checkpoint) touching only 7 `docs/gateflow`/`docs/reviews` documents — no implementation-relevant file differs; proceed justified, recorded here.
- `git diff --check`: clean (no whitespace/conflict markers).
- `git status --porcelain`: exactly the 23 allowlisted paths modified; this artifact is the only added path. No `.codex`, no `target/`, no generated/private helper in the change set.
- No commit, stage, push, PR, merge, approve, mark-ready, reviewer request, external comment or code-review entry performed.

## 11. Residual risks (accepted plan §12)

| ID | Disposition |
| --- | --- |
| R1 | Accepted limitation: frozen V018/V019/V020 verifiers pin the 11-edge era (`marked_count=4`); raw replay against a live 12-edge provisioned DB is rejected. Historical-provision-only replays kept green (keep-7; `successHistorical` 11-edge path). No migration edit made; later migration work unit if replay-after-provision is ever required. |
| R2 | Accepted docs pattern: superseded seven/eleven wording retained as history under explicit PA45A supersession notes; current guards assert 8/12. |
| R3 | Closed by measurement: all re-pins measured from final bytes and independently reproduced; full `container-smoke verify` + CI blocks green. |
| R4 | Pre-existing prerequisite, NOT EXECUTED: TLS/pg_hba, protected credential custody, pool-drain/rollback, marker custody, exclusive administration, production deployment. No production-readiness claim. |
| R5 | Binding non-goal: later PA45 audit endpoint, `OperationsReadContext.Role.AUDIT`, AUDIT_READ access events and Outbox writes not implemented here. |

## 12. Completion status

**Terminal state: PASS.**

- Exactly one behavior slice implemented under the accepted 23-path allowlist; one provisioning edge; no second edge/role/grant/migration/application change; no frozen input rewritten; no scope widening required.
- All mandatory validation green: git preflight + `git diff --check`; focused unit 69/0/0/0; focused 13-IT Failsafe set 180/0/0/0 (final-byte re-run; initial defects fixed inside allowlist); full clean `container-smoke verify` 1241+785=2026 methods / 2027 annotation lines, zero skips/errors/failures; CI checkers 1–3 PASS against fresh full XML/JAR; OpenAPI/node A1–A5 PASS (LF semantics); frozen manifests/hashes unchanged; all current pins measured from final bytes.
- No source outside the allowlist; no customer/application behavior change; no contract/migration modification; no production/live validation claim; no stage/commit/push/PR/merge/approval/ready/reviewer/external-comment action.
- Blockers: none. Residual risks R1–R5 as §11 (R4 pre-existing prerequisites remain NOT EXECUTED; no production-readiness claim).
- This artifact is the single evidence path; no Control or prior review modified.
