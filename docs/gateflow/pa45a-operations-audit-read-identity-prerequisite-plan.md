# PA45A operations audit read identity prerequisite — implementation plan

> Work unit: `PA45A-operations-audit-read-identity-prerequisite`
> Task label: `pa45a-identity-plan-qwen4max-20261129-01`
> Gate: `plan` (author completion only; no implementation authorized by this document)
> Runtime/provider: Codex runner / Qwen4 Max `qwen4max`
> Branch: `codex/pa45a-audit-read-identity-prerequisite`
> Implementation baseline HEAD: `f1c0cb47a4557d885db5f39a5e8564118773fb04`
> (goal-confirmation bookkeeping on merged `origin/main` `f6284d4b19c68f8b3e8335dc0bbc6782a4565371`, PR #56)
> Plan fix 1 (2026-11-29, task `pa45a-plan-fix1-qwen4max-20261129-01`): closes accepted
> findings PA45A-PLAN-F01–F07; allowlist 22 → 23 paths; one-edge goal unchanged.
> Fix record: `docs/gateflow/pa45a-operations-audit-read-identity-prerequisite-plan-fix-1.md`.
> Binding design sources: `docs/gateflow/project-execution-control.md` (active PA45A checkpoint),
> `docs/17-production-security-design-spec.md`, `docs/14-production-data-model-and-flyway-schema-spec.md`,
> `backend/ops/postgresql/pa25-runtime-identities.sql`,
> `backend/src/main/resources/db/migration/V001__platform_schemas_roles_idempotency_outbox_audit.sql`.

## 1. Authority, goal, motivation and success

### 1.1 Binding authorization

The active PA45A checkpoint (Control `:13`–`:78`) accepts exactly one production
provisioning membership edge:

```text
pa36_operations -> audit_reader_role   WITH ADMIN FALSE, INHERIT FALSE, SET TRUE
```

This is the sole exception to the earlier PA45 no-role/ACL-change boundary. It
authorizes **no other** role, grant, membership, schema/table privilege, migration
or direct table access on `pa36_operations`. The later PA45 audit read API is out
of scope and must not be implemented here.

### 1.2 Motivation (source-supported)

- `audit.audit_fact` exists at
  `backend/src/main/resources/db/migration/V001__platform_schemas_roles_idempotency_outbox_audit.sql:394`.
- Its SELECT is granted **only** to `audit_reader_role` at `V001:533`
  (`GRANT SELECT ON TABLE audit.audit_fact TO audit_reader_role`); schema USAGE is
  granted at `V001:532`. `audit_reader_role` is created `NOLOGIN` at `V001:7` with
  PostgreSQL 16 default `INHERIT TRUE` and no membership of its own.
- `backend/ops/postgresql/pa25-runtime-identities.sql` currently gives
  `pa36_operations` (external slot 4, `operations_ivr_read`) exactly **seven** SET
  edges (`:4316`–`:4322`) and enforces an **11**-edge membership graph
  (`edge_count <> 11` at `:4096`; success markers `memberships=11` at `:4338`/`:4340`).
  `audit_reader_role` is absent from the script entirely, so the operations login
  has no route to the reader role and the later audit endpoint is production-inert.
- `docs/17-production-security-design-spec.md:24`–`:35` states LO has "exactly seven
  SET roles, no eighth" and pins the eleven approved pairs and `memberships=11`.

Adding the single explicit SET edge makes the audit read path provisionable and
independently provable without any application, schema or privilege widening.

### 1.3 Binding success signals (all must hold)

1. PA25 apply/check succeeds with exactly one new operations SET edge: approved
   operations SET edges **7 → 8**, membership graph **11 → 12**, no unrelated graph
   change, no direct table privilege granted to the login.
2. After `SET LOCAL ROLE audit_reader_role`, `pa36_operations` can execute the
   minimum read against `audit.audit_fact`; without switching role, direct SELECT
   remains denied (`42501`).
3. SELECT under the reader role succeeds while INSERT/UPDATE/DELETE/TRUNCATE remain
   denied (`42501` ACL denial proven on a writable direct connection; a write
   attempted inside a read-only transaction fails earlier with `25006`, §5.3);
   role/session/backend identity is restored exactly; the original seven
   operations SET edges and all other identity memberships remain exact.
4. All affected PA25 logs/oracles, security-design text, boundary pins, generated
   inventories, README/CI references and PostgreSQL 16/Testcontainers tests change
   together, with **no stale 7/11 assertion** in any current guard.
   The intentional historical-provision pin at
   `CustomerCatalogOfferReadPrivilegesIT:502` stays `7` and is not a current
   guard (§3.3, F04).

### 1.4 Binding non-goals

No V001–V020 change or new migration; no new role/login/schema/table/column/
function/index; no direct `audit.audit_fact` grant to the login; no audit
controller/service/API; no `OperationsReadContext.Role.AUDIT`; no access-event or
Outbox write; no other login or role edge; no production deployment or live
provisioning; no trial-policy work; no broad ACL cleanup or unrelated identity
refactor; no production-readiness claim.

## 2. Scope, non-goals and explicit goal alignment

| Binding element | Plan realization | Alignment |
| --- | --- | --- |
| Exactly one new edge `pa36_operations -> audit_reader_role`, ADMIN/INHERIT FALSE, SET TRUE | §4.1 single `GRANT` pair added to the PA25 apply loop; topology whitelist + edge count updated | exact |
| No other grant/membership/privilege | `audit_reader_role` added only as a shared-context target; `expected_acls` stays 449; no login ACL added | exact |
| Update PA25 + security contract + every dependent proof/oracle/guard together | §6 allowlist (23 paths) + §8 per-file synchronization | exact |
| Later audit API out of scope | no production Java change; `OperationsReadContext.Role` stays 6 values; proofs use raw `SET LOCAL ROLE` | exact |
| 7→8 SET, 11→12 graph, original seven exact | §4.3 catalog; §9 graph/matrix proofs assert the exact 12-edge set incl. the original seven | exact |
| SET-only, direct denial, write denial, restoration | §5 invariants; §9 PostgreSQL 16 proofs | exact |
| No migration/new object | §4.4 no-migration proof; V001–V020 byte-frozen | exact |

Anti-drift: this plan adds no capability beyond the single edge. It does not
introduce an audit read path, enum value, pool, credential, contract field,
migration or write. Every test edit either (a) updates a current count/literal from
7/11 to 8/12, (b) extends an existing proof harness to witness the new edge, or
(c) re-pins a measured hash that necessarily changes because a guarded file changed.

## 3. Direct repository evidence — every current 7-edge / 11-membership pin

### 3.1 PA25 script (the source of truth)

`backend/ops/postgresql/pa25-runtime-identities.sql`:

- `:44` `shared_context_targets text[] := ARRAY['subject_number_role', 'activation_consent_role', 'entitlement_metering_role', 'catalog_order_role'];` (4 targets).
- `:42`–`:43` `effective_names` (9 ACL-monitored roles); `:41` `login_names` derivation (7 logins).
- `:4061`–`:4062` `expected_inherit` includes `role_name = ANY(shared_context_targets)` (true INHERIT).
- `:4085` operations SET whitelist array of **7** names: `'operations_iam_role', 'subject_number_role', 'activation_consent_role', 'entitlement_metering_role', 'evidence_role', 'catalog_order_role', 'ivr_role'`.
- `:4086` `OR membership.admin_option OR membership.inherit_option OR NOT membership.set_option` (SET-only enforcement).
- `:4096` `IF (requested_mode = 'check' OR pass = 2) AND edge_count <> 11 THEN`.
- `:4135`–`:4136` `expected_resolved) <> 449` ACL oracle (unchanged by this unit).
- `:4316`–`:4322` apply `VALUES` edge list (11 pairs; operations pairs at `:4318`–`:4322`).
- `:4325` `EXECUTE format('GRANT %I TO %I WITH ADMIN FALSE, INHERIT FALSE, SET TRUE', ...)`.
- `:4338` `\echo PA25_APPLY_OK logins=7 effective_roles=9 memberships=11`.
- `:4340` `\echo PA25_CHECK_OK logins=7 effective_roles=9 memberships=11`.

### 3.2 Live test pins of the echo string `... memberships=11`

| File | Line(s) | Pin |
| --- | --- | --- |
| `architecture/CustomerCatalogOfferReadAclBoundaryTests.java` | `:113` | both echo markers + `edge_count <> 11` + SET-only clause; `:114`–`:116` declaration-region equality vs historical PA25 |
| `architecture/EvidenceRoleIvrAssociationAclBoundaryTests.java` | `:120` | echo markers + `edge_count <> 11` + `boundary_names := managed_names || shared_context_targets` |
| `container/CustomerBusinessNumberReadPrivilegeIT.java` | `:298` | `PA25_CHECK_OK ... memberships=11` |
| `container/CustomerCatalogOfferReadPrivilegesIT.java` | `:468` | apply/check echo loop `memberships=11` |
| `container/CustomerOrderRoleLeastPrivilegeIT.java` | `:29` | `PA25_CHECK_OK ... memberships=11` |
| `container/DatabaseRuntimeAclRbacHardeningIT.java` | `:524` | `PA25_<MODE>_OK ... memberships=11` |
| `container/EvidenceRoleIvrAssociationAclIT.java` | `:540` | `PA25_<MODE>_OK ... memberships=11` |
| `container/OperationsCatalogDraftFixture.java` | `:191` | `PA25_CHECK_OK ... memberships=11` |
| `container/ProductionDatabaseIdentityProvisioningIT.java` | `:849` | `PA25_<MODE>_OK ... memberships=11` |

### 3.3 Live test pins of the operations SET-edge count `7`

| File | Line | Pin | PA45A disposition |
| --- | --- | --- | --- |
| `container/CustomerCatalogOfferReadPrivilegesIT.java` | `:502` | `count(*) ... member='pa36_operations' ... set_option ... = "7"` | **stays 7** — intentional historical provision (F04, see below) |
| `container/CustomerOrderRoleLeastPrivilegeIT.java` | `:36` | operations SET count `= "7"` | 7 → 8 (current provision) |
| `container/EvidenceRoleIvrAssociationAclIT.java` | `:739` | operations SET count `= "7"` | 7 → 8 (current provision) |
| `container/OperationsOrderReadRoleLeastPrivilegeIT.java` | `:31`–`:33` | operations SET count `= "7"` (`:31`) + exact ordered `string_agg` membership string (`:32`–`:33`) | count 7 → 8 **and** string 7 → 8 names (§8.3, F03) |
| `container/OperationsTrialPolicyReadRoleLeastPrivilegeIT.java` | `:31`–`:33` | operations SET count `= "7"` (`:31`) + exact ordered `string_agg` membership string (`:32`–`:33`) | count 7 → 8 **and** string 7 → 8 names (§8.3, F03) |

`CustomerCatalogOfferReadPrivilegesIT:502` lives in
`catalogRoleAndOperationsIdentityRetainExactCapabilitiesAndPool` (`:490`–`:507`),
which calls `provisionHistorical()` (`:162`–`:166`, running the historical V018
11-edge script via `historicalV018Pa25Script()`) then `upgrade()` (`:161`, Flyway
target `019`) and **never applies the current PA25 script**. Its operations count
is intentionally historical and remains `"7"`. Its distinct proof: the V019
upgrade preserves the historical identity capabilities and pool. The
current-graph single-edge delta is proven separately by
`allSevenLoginsElevenMembershipEdgesAndCredentialsRemainUnchanged` (`:463`,
renamed per §8.2), which does apply the current script after historical
provisioning.

The two least-privilege ITs pin, immediately after the `:31` count, the exact
ordered list
`"activation_consent_role,catalog_order_role,entitlement_metering_role,evidence_role,ivr_role,operations_iam_role,subject_number_role"`
(`:33` in both; `string_agg(target.rolname, ',' ORDER BY target.rolname)` at
`:32`). Both fixtures provision with the **current** script (`base.start(null)`
via `OperationsOrderReadFixture`/`OperationsTrialPolicyReadFixture` →
`CustomerBusinessNumbersFixture`), so after PA45A the query returns eight names
and both pins must change together with the counts (§8.3).

### 3.4 Live pins of the 11-pair set / 7-role operations list / graph shape

- `architecture/EvidenceRoleIvrAssociationAclBoundaryTests.java`
  `pa25DefinesOnlyTheElevenApprovedNonInheritingEdges` asserts
  `containsExactlyInAnyOrder("sharing_role|1", ..., "ivr_role|4")` — **11** pairs.
- `architecture/CustomerCatalogOfferReadAclBoundaryTests.java`
  `existingSevenLoginElevenEdgeGraphRemainsUnchanged` (`:111`) — name + declaration-region equality.
- `container/CustomerCatalogOfferReadPrivilegesIT.java`
  `allSevenLoginsElevenMembershipEdgesAndCredentialsRemainUnchanged` (`:463`) — name + zero-drift graph after upgrade.
- `container/EvidenceRoleIvrAssociationAclIT.java`
  `pa25ApplyAndCheckEnforceExactElevenEdgeTopology` and
  `operationsLoginSetsExactlySevenRolesAndRestoresSessionContext` (`:774`) — names;
  `OPERATIONS` list of 7 (`:21`); `allOtherLoginAndDirectRoleBoundariesRemainExact`
  (declaration `:817`, body `:817`–`:833`) iterates every `pg_roles` and denies SET
  unless in `OPERATIONS`;
  `:824` NOLOGIN/INHERIT witness over 6 named roles `= "6"`.
- `container/ProductionDatabaseIdentityProvisioningIT.java`
  `SHARED_CONTEXT_TARGETS` (`:74`, 4), `TARGETS` operations list (`:83`, 7),
  `CAPABILITY_BOUNDARY` = 9+4 = 13, `assertGraph()` `hasSize(11)` (`:898`),
  `deniesEveryUnapprovedRoleTargetIncludingOwnersAndPredefinedRoles`
  allowed `14` / rejected `77` / total `91` (`:308`–`:310`).
- `.github/workflows/ci.yml` `:1968` token pins (`edge_count <> 11`, both echo
  markers), `:1971` (`memberships=11` in IT source), `:1973`–`:1975`
  `pa36_pairs` regex set `len == 11` with the exact 11 pairs.

### 3.5 docs17 / README / runbook current text pins

- `docs/17-production-security-design-spec.md:24`–`:35`: eleven approved pairs,
  "exactly seven SET roles, no eighth", `memberships=11`, `capability boundary13`,
  `full boundary17`, `effective_roles=9`.
- `backend/README.md:71`–`:104` and
  `docs/operations/pa25-production-database-identity-provisioning-runbook.md:63`–`:96`
  (`## PA42 Current Provisioning Boundary`): "seven-login, eleven-membership-edge,
  nine-monitored-role graph", "seven SET targets", both `memberships=11` markers.
- `architecture/EvidenceRoleIvrAssociationAclBoundaryTests.java`
  `currentSecurityAndRunbookBoundariesAgreeWithoutRewritingHistory` (`:122`–`:135`):
  historical-body hashes for docs17/README/runbook; current-region contains
  `"PA36 Current Runtime Boundary"`, `"PA42 Current Provisioning Boundary"`,
  `"**20**"`, `"**449**"`, `"**92**"`, `"seven schema USAGE"`, `"85 column SELECT"`;
  `consumers == 4` backticked `backend/src/main/java/*.java` tokens; whole-file
  docs17 LF hash `4e7df589…`.
- `architecture/CustomerCatalogOfferReadAclBoundaryTests.java`
  `currentDocsPreserveHistoricalBoundaries` (`:118`–`:123`): same current-region tokens.

### 3.6 Hash pins that necessarily change when a guarded file changes

- Current PA25 canonical-LF `b1cd2e46…` pinned in
  `architecture/OperationsCatalogDraftBoundaryTests.java:31`,
  `architecture/OperationsCatalogVersionBoundaryTests.java:26`,
  `container/OperationsIvrSessionReadsIT.java:249`,
  `architecture/OperationsIvrSessionReadBoundaryTests.java:269`.
- Whole-file docs17 LF `4e7df589…` pinned in six live consumers:
  `architecture/EvidenceRoleIvrAssociationAclBoundaryTests.java:135`,
  `architecture/OperationsActivationReadBoundaryTests.java:111`,
  `architecture/OperationsLifecycleBoundaryTests.java:96` and
  `container/OperationsActivationReadsIT.java:278` re-pin to the new measured LF
  (§8.5); the frozen 26-row table rows in
  `architecture/OperationsIvrSessionReadBoundaryTests.java:28` and
  `container/OperationsIvrSessionReadsIT.java:54` **stay at `4e7df589…`** and are
  kept valid by the PA45A-prefix strip in `historicalBytes` (§8.5, F06).
- Method-identity-set digest `5007aaf9…` pinned in
  `architecture/CustomerCatalogOfferReadAclBoundaryTests.java:143`
  (`sourceCiPomAndXmlIdentitiesMatchExactly`, `:132`): SHA-256 over the sorted
  `fqcn#method` identity set of every `@Test` method under `src/test/java`. The
  five §8.2 renames change five identity strings, so this digest **necessarily
  changes** and is re-measured/re-pinned (§8.5, F02); the `1241`/`785`/`2027`
  counts do not change.
- 28-entry current composite `e4a5b5ed…` in
  `container/OperationsIvrSessionReadsIT.java:275` and
  `architecture/OperationsIvrSessionReadBoundaryTests.java:296`.
- Historical PA25 reconstructions `historicalV019Pa25Script()` (`ae0261bf…`) and
  `historicalV018Pa25Script()` (`8f02d4d4…` / raw `b5e4bbde…`) live in
  `container/CustomerCatalogOfferReadPrivilegesIT.java:79`/`:113`; consumed by
  `architecture/CustomerCatalogOfferReadAclBoundaryTests.historicalPa25()`,
  `architecture/CustomerOrderCreationBoundaryTests.java:89`–`:92`,
  `architecture/OperationsCatalogDraftBoundaryTests.java:31`,
  `architecture/OperationsCatalogVersionBoundaryTests.java:22`,
  `container/CustomerOrderReadPrivilegesIT.java:107`–`:109`,
  `container/OperationsIvrSessionReadsIT.java:86`.

### 3.7 Verified UNAFFECTED live consumers (must stay green; not in allowlist)

- `architecture/CustomerOrderCreationBoundaryTests.java`: pins only the historical
  V019 hash `ae0261bf…` via reconstruction; unchanged if §8.4 reconstruction is correct.
- `architecture/CustomerOrderReadBoundaryTests.java`: pins current method totals
  `[1241, 785]` / line scan `2027`, `exact_inventory(... 1241/785)`, production
  manifest `943375ab…`, V020 name, class counts `137/50/50`. This plan adds **no**
  test method (§6.2), so all remain valid.
- `container/OperationsActivationReadRoleLeastPrivilegeIT.java:99`: contains only
  the substring `PA25_CHECK_OK` (no count); per-module least-privilege fixture grants
  a single role to a dedicated login, not the `pa36_operations` full graph.
- `container/OperationsSubjectReadRoleLeastPrivilegeIT.java`,
  `OperationsCatalogProductReadRoleLeastPrivilegeIT.java`,
  `OperationsCatalogVersionRoleLeastPrivilegeIT.java`,
  `OperationsCatalogDraftRoleLeastPrivilegeIT.java`,
  `OperationsIvrSessionReadRoleLeastPrivilegeIT.java`: per-module single-role grants;
  no 7/11 pin.
- `container/PostgresContainerIT.java`: V001–V013 prefix migration-level ACL matrix;
  `audit_reader_role` assertions there are migration-grant facts (unchanged), not
  PA25 membership pins; it never applies PA25.
- `container/CustomerOrderReadPrivilegesIT.java`: reads current PA25 only to compare
  the 449/432 ACL tuple lists (unchanged); its frozen-migration replays use
  `historicalProvision()` (11-edge historical script), see §4.4.
- All `docs/gateflow/*` and `docs/reviews/*` historical artifacts: frozen provenance,
  never edited.

## 4. Exact PA25 SQL semantics and object catalog

### 4.1 The single edit family (one coherent prerequisite)

`audit_reader_role` is mechanistically identical to the four existing
`shared_context_targets`: a migration-created `NOLOGIN`, `INHERIT TRUE` read-context
role that the operations login assumes via explicit SET, whose own ACL grants are
**not** part of the 449-tuple monitored oracle. Therefore the minimal, semantics-
preserving change is to add it as the **fifth shared-context target**, not as a tenth
monitored `effective_name` (which would wrongly add ACL tuples and change
`effective_roles=9`). Five exact edits to
`backend/ops/postgresql/pa25-runtime-identities.sql`:

1. `:44` append `'audit_reader_role'` to `shared_context_targets` (4 → 5). This
   automatically extends `boundary_names` (`:4008`, 17 → 18) and the
   `expected_inherit` true-set (`:4061`–`:4062`) and the input-name rejection list
   (`:3989`) and the `PA25_DEPENDENCY_REJECTED` shared-target whitelist — all already
   keyed on `shared_context_targets`, so no further attribute/dependency edit is needed.
2. `:4085` append `'audit_reader_role'` to the operations SET whitelist array
   (7 → 8 names).
3. `:4096` `edge_count <> 11` → `edge_count <> 12`.
4. `:4321`–`:4322` insert `('audit_reader_role', external_names[4]),` into the apply
   `VALUES` list immediately before `('ivr_role', external_names[4]))` (11 → 12 pairs).
   The existing `:4325` `GRANT ... WITH ADMIN FALSE, INHERIT FALSE, SET TRUE` applies
   unchanged; the `IF NOT EXISTS` guard keeps apply idempotent.
5. `:4338` and `:4340` `memberships=11` → `memberships=12` (both markers).

No other line changes. `expected_acls` (449), `expected_history` (20),
`expected_owners`, `effective_names` (9), `login_names` (7), `managed_names` (13),
the ACL capture predicate (`grantee = ANY(managed_oids) OR grantee = 0 OR
grantor = ANY(boundary_oids)`), the advisory lock `(725025,1)`, the provenance
marker format, and all `PA25_*_REJECTED` categories are byte-identical.

### 4.2 Why the ACL oracle stays 449 (SET-only, no privilege widening)

- `managed_oids = external_names || effective_names`; `audit_reader_role` is a
  shared-context target, **not** managed, so its two grantee ACL rows
  (`audit` USAGE, `audit.audit_fact` SELECT, both grantor `audit_owner`) are not
  captured — exactly like the existing four shared targets, whose grants are also
  absent from the 449 oracle.
- `audit_reader_role` grants nothing, so `grantor = ANY(boundary_oids)` adds no row.
- Its `pg_shdepend` ACL dependencies are admitted by the existing
  `shared_context_targets` branch of `PA25_DEPENDENCY_REJECTED`.
- Its attributes satisfy the existing shared-target expectations: `NOLOGIN`
  (`expected_login=false`), `INHERIT TRUE` (`expected_inherit=true`),
  `PASSWORD NULL`, `rolvaliduntil NULL`, `rolconnlimit -1`, `rolconfig NULL`,
  no superuser/createdb/createrole/replication/bypassrls.
- The login receives **no** object ACL: `has_table_privilege('pa36_operations',
  'audit.audit_fact', 'SELECT')` remains false; access exists only through SET.

### 4.3 Affected object catalog / tuple counts (before → after)

| Quantity | Before | After |
| --- | --- | --- |
| External logins | 7 | 7 |
| ACL-monitored effective roles (`effective_roles`) | 9 | 9 |
| Shared-context targets | 4 | 5 |
| Operations SET edges | 7 | 8 |
| Total membership graph (`memberships`) | 11 | 12 |
| `boundary_names` | 17 | 18 |
| Capability boundary (effective + shared) | 13 | 14 |
| `managed_names` | 13 | 13 |
| Frozen ACL oracle (`expected_acls`) | 449 | 449 |
| Flyway history rows | 20 | 20 |
| Project roles before / after provisioning | 31 / 35 | 31 / 35 |
| SET matrix probes (7 logins × capability boundary) | 91 | 98 |
| SET matrix allowed / rejected | 14 / 77 | 15 / 83 |

The twelfth edge is exactly `audit_reader_role|pa36_operations|false|false|true|true`
(admin=false, inherit=false, set=true, grantor superuser=true). The original eleven
edges remain byte-identical in `pg_auth_members`.

### 4.4 No-migration proof and frozen-migration replay boundary

- `audit_reader_role`, `audit.audit_fact`, the append-only trigger
  `trg_audit_fact_immutable` (`V001:435`), `audit.append_fact`, and the reader grants
  (`V001:532`–`:533`) already exist after V001. No V001–V020 byte changes; no V021.
- Normal ordering is Flyway V001→V020 **then** PA25 apply. At migration time no
  PA25-marked login exists (`marked_count=0`), so the frozen migration verifiers'
  `edge_count <> (CASE marked_count WHEN 0 THEN 0 WHEN 3 THEN 4 ELSE 11 END)`
  (`V018:809`, `V019:1642`, `V020:1982`) evaluate the `0` branch and are unaffected.
- Every existing frozen-migration replay test provisions with the **historical**
  11-edge script first (`CustomerOrderReadPrivilegesIT.historicalProvision():75`
  uses `historicalV019Pa25Script()`; `CustomerCatalogOfferReadPrivilegesIT`
  `provisionHistorical()` likewise), then replays V019/V020 against the 11-edge
  state, and only afterwards applies the current script. No test replays a frozen
  migration against the current 12-edge graph, so all replay tests stay green.
- Residual (owned, §12): the frozen V018/V019/V020 verifiers still pin the 11-edge
  era for their `marked_count=4` branch. Raw replay of those frozen migrations
  against a database already provisioned with the current 12-edge graph is rejected
  by their frozen `ELSE 11` guard. This is a pre-existing drift-rejection behavior,
  not a PA45A operation; it must not be claimed as supported. Changing it would
  require a migration edit, which is a binding non-goal.

## 5. Security invariants, privilege ordering and SET-only proof

### 5.1 Invariants preserved

1. All four external logins remain `LOGIN NOINHERIT NOSUPERUSER NOCREATEDB
   NOCREATEROLE NOREPLICATION NOBYPASSRLS CONNECTION LIMIT -1`; no inherited
   privileges; no role/database settings; no object/default ACL; no ownership.
2. Every membership edge is `ADMIN FALSE, INHERIT FALSE, SET TRUE` with an actual
   unmanaged superuser grantor (`:4086` rejects admin/inherit/non-set or non-superuser
   grantor; `:4089` rejects duplicate edges).
3. `audit_reader_role` keeps `NOLOGIN`, migration-default `INHERIT TRUE`, no
   membership of its own, and only `audit` USAGE + `audit.audit_fact` SELECT.
4. No direct `audit.audit_fact` (or any object) grant to `pa36_operations`.
5. `audit.audit_fact` stays append-only: UPDATE/DELETE fire
   `audit.reject_row_mutation()` (`AUDIT_APPEND_ONLY`, `P0001`) for writers that
   pass the ACL; the reader role has no INSERT/UPDATE/DELETE/TRUNCATE privilege,
   so on a writable connection every write fails at the ACL layer (`42501`).
   Inside a read-only transaction a write fails earlier with `25006` (read-only
   wrapper), which is not ACL evidence (§5.3, F05).
6. Provenance markers, advisory lock, history/ACL/owner/dependency/database/
   default-ACL rejection categories and atomic sanitized failure are unchanged.
7. The three direct logins (`sharing_public_read_role`, `sharing_admission_role`,
   `evidence_media_reader_role`) and the other three external logins keep their
   exact existing edges; no cross-service or transitive edge is added.

### 5.2 Privilege ordering (strict)

```text
Flyway V001→V020 (creates audit_reader_role + audit.audit_fact + reader grants)
  → PA25 apply (creates 4 external logins + 12 SET edges; no object ACL)
    → SET LOCAL ROLE audit_reader_role (assumes reader privileges for the transaction)
      → minimum SELECT on audit.audit_fact
    → SET LOCAL ROLE operations_iam_role / RESET / rollback (restores identity)
```

The login never receives a table grant; the reader role never receives a write
grant; the edge never carries ADMIN or INHERIT.

### 5.3 SET-only proof obligations (PostgreSQL 16, §9)

- Before SET: `SELECT ... FROM audit.audit_fact` as `pa36_operations` → `42501`;
  `has_table_privilege('pa36_operations','audit.audit_fact','SELECT') = false`.
- After `SET LOCAL ROLE audit_reader_role`: `SELECT count(*) FROM audit.audit_fact`
  succeeds; `current_user = audit_reader_role`, `session_user = pa36_operations`,
  `pg_backend_pid()` unchanged.
- Under the reader role on a **writable direct connection**
  (`ProductionDatabaseIdentityProvisioningIT.login(...)`, autocommit,
  `transaction_read_only = off`): INSERT / UPDATE / DELETE / TRUNCATE on
  `audit.audit_fact` each denied with SQLSTATE `42501` (the write reaches the ACL
  check because the connection is writable);
  `has_table_privilege('audit_reader_role','audit.audit_fact',
  'INSERT'/'UPDATE'/'DELETE'/'TRUNCATE') = false`.
- SQLSTATE separation (F05): inside the operations read pool's read-only
  REPEATABLE_READ transaction (`EvidenceRoleIvrAssociationAclIT:793` asserts
  `transaction_read_only = on`), any attempted write fails first with `25006`
  (cannot execute in a read-only transaction), never reaching the ACL layer.
  `25006` is asserted **only** where a write is attempted inside that read-only
  transaction and proves the read-only wrapper, not the reader role's missing
  write ACL; the `42501` write-denial proof runs only on the writable direct
  connection. The two SQLSTATEs must never be substituted for each other.
- Restoration: after `SET LOCAL ROLE operations_iam_role` (or transaction rollback)
  `current_user` returns to the expected role; pool checkout returns
  `pa36_operations|pa36_operations`, `autoCommit=true`, `readOnly=false`; backend
  pid identical across success and failure paths.
- Graph exactness: the full `pg_auth_members` snapshot equals the exact 12-edge set
  (original eleven + the new reader edge), each `false|false|true|true`.
- Negative space: every other login still cannot SET `audit_reader_role`; the
  operations login still cannot SET any owner, `pg_*`, superuser or unapproved role.

## 6. One implementation slice and exact allowed paths

### 6.1 Slice choice (one behavior slice)

A single end-to-end database/security prerequisite slice: "provision and prove the
single operations→audit-reader SET edge." There is no independently verifiable
behavior boundary that justifies a second slice — the SQL edit, its security
contract, and every dependent guard/oracle/inventory must land together to avoid a
stale 7/11 assertion (binding signal 4). Splitting would create an intermediate
state where guards contradict the script. Gateflow default maximum is three; this
plan uses **one**.

### 6.2 No new test identity (anti-overdesign)

The slice adds **zero** new test methods and **zero** new files. The required new
proofs (§5.3) are witnessed by extending two existing harnesses that already own the
exact behavior:

- `container/EvidenceRoleIvrAssociationAclIT.java`
  `operationsLoginSetsExactlySevenRolesAndRestoresSessionContext` (renamed, §8.2)
  already drives the real `operationsSubjectReadDataSource` pool, read-only
  REPEATABLE_READ transaction, raw `SET LOCAL ROLE ivr_role`/restore, pid/session
  invariance and fault/rollback/`pg_terminate_backend` restoration. The audit proof
  is added as a raw `SET LOCAL ROLE audit_reader_role` block (SELECT success,
  identity/pid invariance, restore; a write attempt here may only assert `25006`,
  the read-only wrapper — §5.3/§8.7) plus a pre-SET direct-denial
  assertion — no `OperationsReadContext.Role.AUDIT`, no enum change.
- `container/ProductionDatabaseIdentityProvisioningIT.java`
  `readGraphsDenyWritesAndDistinguishAclFromReadOnlyFailures` already distinguishes
  ACL denial (`42501`) from read-only failure (`25006`) with the `login`/`denied`/
  `identity` helpers on writable direct connections; the audit reader
  SELECT-success, the INSERT/UPDATE/DELETE/TRUNCATE `42501` write-denial proof
  (writable connection, §5.3) and the direct-login denial are added there.
  `assertGraph()` and the SET matrix witness the exact 12-edge graph.

Adding a dedicated new method would force a new CI additions dictionary, ~25
historical-baseline union edits, four current-total pin updates and an
`exact_inventory` count change with **no** behavioral benefit. Keeping the method
count constant preserves `current_method_totals == [1241, 785]`,
`current_line_scan_total == 2027`, `method_totals == [1127, 738]`,
`line_scan_total == 1866`, `len(unit_expected) == 137`,
`len(container_expected) == 50`, POM includes `50`, and every historical start-total
baseline byte-identically. Five existing methods are **renamed** only to remove
stale 7/11 names (§8.2); renames preserve all counts but change the
method-identity-set digest `5007aaf9…`, which is re-measured and re-pinned
(§8.5, F02).

### 6.3 Complete affected/new path allowlist (23 paths, all modified, 0 new)

Production / ops (1):

1. `backend/ops/postgresql/pa25-runtime-identities.sql` — the single edge (§4.1).

Design / runbook / README (3):

2. `docs/17-production-security-design-spec.md` — new current PA45A section (§7.1).
3. `docs/operations/pa25-production-database-identity-provisioning-runbook.md` — new current PA45A section (§7.2).
4. `backend/README.md` — new current PA45A addendum (§7.3).

CI (5):

5. `.github/workflows/ci.yml` — token/pair pins + five rename strings (§8.6).

Architecture boundary tests (7):

6. `backend/src/test/java/com/onecall/archtests/architecture/CustomerCatalogOfferReadAclBoundaryTests.java`
7. `backend/src/test/java/com/onecall/archtests/architecture/EvidenceRoleIvrAssociationAclBoundaryTests.java`
8. `backend/src/test/java/com/onecall/archtests/architecture/OperationsActivationReadBoundaryTests.java`
9. `backend/src/test/java/com/onecall/archtests/architecture/OperationsLifecycleBoundaryTests.java`
10. `backend/src/test/java/com/onecall/archtests/architecture/OperationsIvrSessionReadBoundaryTests.java`
11. `backend/src/test/java/com/onecall/archtests/architecture/OperationsCatalogDraftBoundaryTests.java`
12. `backend/src/test/java/com/onecall/archtests/architecture/OperationsCatalogVersionBoundaryTests.java`

Container ITs / fixtures (11):

13. `backend/src/test/java/com/onecall/archtests/container/ProductionDatabaseIdentityProvisioningIT.java`
14. `backend/src/test/java/com/onecall/archtests/container/EvidenceRoleIvrAssociationAclIT.java`
15. `backend/src/test/java/com/onecall/archtests/container/CustomerCatalogOfferReadPrivilegesIT.java`
16. `backend/src/test/java/com/onecall/archtests/container/CustomerBusinessNumberReadPrivilegeIT.java`
17. `backend/src/test/java/com/onecall/archtests/container/CustomerOrderRoleLeastPrivilegeIT.java`
18. `backend/src/test/java/com/onecall/archtests/container/DatabaseRuntimeAclRbacHardeningIT.java`
19. `backend/src/test/java/com/onecall/archtests/container/OperationsCatalogDraftFixture.java`
20. `backend/src/test/java/com/onecall/archtests/container/OperationsOrderReadRoleLeastPrivilegeIT.java`
21. `backend/src/test/java/com/onecall/archtests/container/OperationsTrialPolicyReadRoleLeastPrivilegeIT.java`
22. `backend/src/test/java/com/onecall/archtests/container/OperationsIvrSessionReadsIT.java`
23. `backend/src/test/java/com/onecall/archtests/container/OperationsActivationReadsIT.java`

### 6.4 Why no path is missing

- Every live consumer of the changed literals (`memberships=11`, `edge_count <> 11`,
  operations SET count `7`, the exact ordered 7-name operations membership strings
  in the two least-privilege ITs (`:32`–`:33`, F03), the 11-pair set, the 7-role
  operations array, the 4-target `shared_context_targets` declaration, the docs17
  whole-file LF hash (all six consumers, including `OperationsActivationReadsIT:278`
  — allowlist path 23, F01), the current PA25 LF hash, the 28-entry current
  composite and the method-identity-set digest `5007aaf9…` (F02)) was enumerated
  by repo-wide search (§3) and is in the allowlist. The historical-provision count
  `CustomerCatalogOfferReadPrivilegesIT:502` intentionally stays `7` (§3.3, F04)
  and is not a stale pin.
- The frozen migrations V018/V019/V020 contain the same array literals but are
  binding non-goals; §4.4 proves their replay paths stay green via historical
  provisioning, so they are correctly excluded.
- `CustomerOrderCreationBoundaryTests` and `CustomerOrderReadBoundaryTests` consume
  only historical hashes / unchanged inventories (§3.7) and are correctly excluded.
- No production Java, OpenAPI, POM, docs12/14/15, migration or historical
  gateflow/review artifact changes, so none is listed.
- The new test proofs live inside existing allowlisted files (§6.2), so no new path
  is required.

## 7. Documentation decision

The binding requires the security-design contract to change with the script. The
repository's established pattern is append-only current sections that explicitly
supersede older counts while preserving historical bytes and hashes. No historical
body, frozen hash table, or historical gateflow/review artifact is rewritten.

### 7.1 `docs/17-production-security-design-spec.md`

Prepend a new authoritative section at the very top (before
`## PA36 Current Runtime Boundary (V018)`):

```text
## PA45A Current Audit Read Identity Boundary — 2026-11-29
```

It must state: this section is authoritative for the current membership graph;
the PA36 section below is retained historical-era evidence whose "exactly seven SET
roles, no eighth", eleven-pair list and `memberships=11` markers are superseded;
the current approved graph is **twelve** edges / **eight** operations SET targets,
adding exactly `LO -> audit_reader_role` (`ADMIN FALSE, INHERIT FALSE, SET TRUE`);
current markers are `PA25_APPLY_OK logins=7 effective_roles=9 memberships=12` and
`PA25_CHECK_OK logins=7 effective_roles=9 memberships=12`; `audit_reader_role` is the
fifth shared-context target (NOLOGIN, migration-default INHERIT TRUE), the 449-tuple
monitored ACL oracle and `effective_roles=9` are unchanged, capability boundary is
14 and full boundary 18; the edge grants no direct table privilege and no write;
the later audit API is not implemented; production acceptance NOT EXECUTED.

Constraints: do not add any backticked `backend/src/main/java/...java` path token
(the `consumers == 4` guard counts the four existing PA36 tokens); reference types
by bare class name. Keep the PA36 section and every byte from
`## PA36 Current Runtime Boundary (V018)` onward byte-identical, including the
`<!-- PA36 HISTORICAL BODY -->` marker and the entire historical body.

Marker/heading uniqueness (F06): the new PA45A section must not contain the
literal line `## PA36 Current Runtime Boundary (V018)` nor a second
`<!-- PA36 HISTORICAL BODY -->` anywhere. The guards locate these by `indexOf`
and assert uniqueness (e.g. `OperationsActivationReadsIT:280`–`:281`), and the
PA45A-prefix strip (§8.5) requires the heading to occur exactly once, at the
start of the retained historical-era bytes.

Heading authority (F07): the PA36 section's sentence "This section is
authoritative" stays verbatim as historical-era text. The PA45A section must
explicitly state that it supersedes the PA36 section's authority claim for the
current membership graph — the same reader convention already accepted for
PA42-over-PA36 in the runbook (whose `:68` labels the PA36 prefix historical).
Two "authoritative-current" headings therefore coexist in docs17, with the
topmost PA45A section authoritative for the current graph and the PA36 claim
retained only as superseded history.

### 7.2 `docs/operations/pa25-production-database-identity-provisioning-runbook.md`

Append a `## PA45A Operations Audit Read Identity Prerequisite — 2026-11-29` section
after the PA42 current block and before `<!-- PA36 HISTORICAL BODY -->` (`:99`).
Same content as §7.1 (current 8/12 graph, the single edge, SET-only/write-denial/
restoration validation steps, NOT EXECUTED). Keep the PA42 heading and its
`**20**`/`**449**`/`**92**`/`seven schema USAGE`/`85 column SELECT` tokens present
(required by current-region contains guards); explicitly note the PA42
"eleven-membership-edge"/"seven SET targets" wording is superseded by PA45A for the
graph only (ACL counts 20/449/92 unchanged). No new backticked Java path token.

### 7.3 `backend/README.md`

Append a `## PA45A Operations Audit Read Identity Prerequisite — 2026-11-29`
addendum after the PA44 section (`:151`) and before
`<!-- PA36 HISTORICAL BODY -->` (`:195`). Same content; preserve all current-region
tokens required by `currentDocsPreserveHistoricalBoundaries`
(`PA36 Current Runtime Boundary`, `PA42 Current Provisioning Boundary`, `**20**`,
`**449**`, `**92**`, `seven schema USAGE`, `85 column SELECT`, `NOT EXECUTED`,
`not RLS`, `operations_login`) and the `consumers == 4` Java-path count. Describe
the capability in prose and bare class names.

### 7.4 Historical preservation guarantee

All three files keep their post-`<!-- PA36 HISTORICAL BODY -->` bytes identical, so
the historical-body hashes (`8f96a69c…` docs17, `8b2daec1…` runbook, `fb6ab282…`
README in `EvidenceRoleIvrAssociationAclBoundaryTests`) remain valid. README/runbook
additions fall inside the existing addendum-exclusion interval
(`## PA42 Current Provisioning Boundary` → marker) stripped by the IVR guards, so
their historical README/runbook pins and the 27-entry historical-current composite
`738652e4…` stay valid. Only whole-file/current pins are re-measured (§8.5).

## 8. Guard, oracle and inventory synchronization (per file)

### 8.1 PA25 script

Apply §4.1 edits 1–5 exactly. No other change.

### 8.2 Renames (five methods; counts preserved) and their name pins

| File | Old name | New name |
| --- | --- | --- |
| `EvidenceRoleIvrAssociationAclBoundaryTests` | `pa25DefinesOnlyTheElevenApprovedNonInheritingEdges` | `pa25DefinesOnlyTheTwelveApprovedNonInheritingEdges` |
| `EvidenceRoleIvrAssociationAclIT` | `pa25ApplyAndCheckEnforceExactElevenEdgeTopology` | `pa25ApplyAndCheckEnforceExactTwelveEdgeTopology` |
| `EvidenceRoleIvrAssociationAclIT` | `operationsLoginSetsExactlySevenRolesAndRestoresSessionContext` | `operationsLoginSetsExactlyEightRolesAndRestoresSessionContext` |
| `CustomerCatalogOfferReadAclBoundaryTests` | `existingSevenLoginElevenEdgeGraphRemainsUnchanged` | `existingSevenLoginTwelveEdgeGraphRemainsUnchanged` |
| `CustomerCatalogOfferReadPrivilegesIT` | `allSevenLoginsElevenMembershipEdgesAndCredentialsRemainUnchanged` | `allSevenLoginsTwelveMembershipEdgesAndCredentialsRemainUnchanged` |

Name-pin updates required by these renames:

- `EvidenceRoleIvrAssociationAclBoundaryTests` `UNIT` list (`:20`) and `CONTAINER`
  list (`:21`) — replace the three affected names; the
  `ciPomAndOrdinaryMethodInventoryMatchExactly` loop asserts CI contains each name.
- `.github/workflows/ci.yml`: `pa36_unit_additions` (`:1677`),
  `pa36_container_additions` (`:1696`, `:1697`), `pa40a_unit_additions` (`:2327`),
  `pa40a_container_additions` (`:2347`) — replace the five name strings. Method
  counts per class are unchanged, so all `len(...)` and start-total assertions hold.

The renames also change the method-identity-set digest `5007aaf9…`
(`CustomerCatalogOfferReadAclBoundaryTests:143`): counts are preserved but the
digest is re-measured and re-pinned (§8.5, F02). Chosen resolution: **keep the
renames and re-pin the digest**; removing the renames would leave stale
Seven/Eleven method names in current guards.

### 8.3 Count/literal updates (7/11 → 8/12) in current guards

- `CustomerCatalogOfferReadAclBoundaryTests:113`: echo markers → `memberships=12`,
  `edge_count <> 11` → `<> 12`. Replace the declaration-region byte-equality
  (`:114`–`:116`) with an exact-delta assertion: the current
  `external_names text[]`→`expected_acls jsonb` region equals the historical region
  **except** `shared_context_targets` gains exactly `'audit_reader_role'` (assert the
  single added element and that all other declaration bytes are unchanged).
- `EvidenceRoleIvrAssociationAclBoundaryTests:120`: echo markers → 12,
  `edge_count <> 11` → `<> 12`; `pa25DefinesOnlyTheTwelveApprovedNonInheritingEdges`
  expected pair set adds `"audit_reader_role|4"` (12 pairs).
- `CustomerBusinessNumberReadPrivilegeIT:298`,
  `CustomerCatalogOfferReadPrivilegesIT:468`,
  `CustomerOrderRoleLeastPrivilegeIT:29`,
  `DatabaseRuntimeAclRbacHardeningIT:524`,
  `EvidenceRoleIvrAssociationAclIT:540`,
  `OperationsCatalogDraftFixture:191`,
  `ProductionDatabaseIdentityProvisioningIT:849`: echo `memberships=11` → `12`.
- Operations SET count `7` → `8` (current-provision tests only):
  `CustomerOrderRoleLeastPrivilegeIT:36`,
  `EvidenceRoleIvrAssociationAclIT:739`,
  `OperationsOrderReadRoleLeastPrivilegeIT:31`,
  `OperationsTrialPolicyReadRoleLeastPrivilegeIT:31`.
  **Keep `CustomerCatalogOfferReadPrivilegesIT:502` at `"7"`** (F04):
  `catalogRoleAndOperationsIdentityRetainExactCapabilitiesAndPool` (`:490`–`:507`)
  provisions the historical 11-edge graph (`provisionHistorical()` →
  `historicalV018Pa25Script()`) and upgrades to V019 without applying the current
  script; its distinct proof is that the historical identity capabilities and
  pool survive the V019 upgrade (§3.3). The current-graph single-edge delta is
  proven separately by the renamed
  `allSevenLoginsTwelveMembershipEdgesAndCredentialsRemainUnchanged` (`:463`).
- Exact ordered membership strings (F03): in both
  `OperationsOrderReadRoleLeastPrivilegeIT:32`–`:33` and
  `OperationsTrialPolicyReadRoleLeastPrivilegeIT:32`–`:33`, replace the 7-name
  `string_agg(... ORDER BY target.rolname)` expected string
  `"activation_consent_role,catalog_order_role,entitlement_metering_role,evidence_role,ivr_role,operations_iam_role,subject_number_role"`
  with the exact 8-name ordered string
  `"activation_consent_role,audit_reader_role,catalog_order_role,entitlement_metering_role,evidence_role,ivr_role,operations_iam_role,subject_number_role"`
  (`audit_reader_role` sorts second, after `activation_consent_role`). Keep the
  exact ordered-string assertion style; do not weaken it to a set/count
  comparison. Both fixtures provision the current script, so both strings change
  together with the `:31` counts.
- `EvidenceRoleIvrAssociationAclIT`: `OPERATIONS` list (`:21`) add
  `"audit_reader_role"` (8); `:824` NOLOGIN/INHERIT witness add `audit_reader_role`
  to the IN list and `= "6"` → `= "7"`; `allOtherLoginAndDirectRoleBoundariesRemainExact`
  now permits operations SET to `audit_reader_role` via the updated `OPERATIONS`.
- `ProductionDatabaseIdentityProvisioningIT`: `SHARED_CONTEXT_TARGETS` (`:74`) add
  `"audit_reader_role"` (5); `TARGETS` operations list (`:83`) add
  `"audit_reader_role"` (8); `assertGraph()` `hasSize(11)` → `hasSize(12)` (`:898`);
  SET matrix allowed `14` → `15`, rejected `77` → `83`, total `91` → `98`
  (`:308`–`:310`). `CAPABILITY_BOUNDARY` derives 14 automatically.
- `CustomerCatalogOfferReadPrivilegesIT`
  `allSevenLoginsTwelveMembershipEdgesAndCredentialsRemainUnchanged`: after historical
  provision (11 edges) + upgrade + current apply, assert the graph gains **exactly
  one** edge `audit_reader_role|pa36_operations|false|false|true|true` (12 total) and
  the original eleven are byte-identical; echo `memberships=12`. Replace the prior
  zero-drift equality with this exact single-edge delta.

### 8.4 Historical PA25 reconstruction (reverse the PA45A delta)

`CustomerCatalogOfferReadPrivilegesIT.historicalV019Pa25Script()` (`:79`) must, in
addition to its existing ACL/history/count reverse-deltas, reverse the five §4.1
edits before hashing: restore the 4-element `shared_context_targets`, the 7-name
operations whitelist array, `edge_count <> 11`, the 11-pair `VALUES` list (drop the
`audit_reader_role` pair) and `memberships=11` markers. The reconstructed V019 script
must still hash to `ae0261bf…`; `historicalV018Pa25Script()` (`:113`) builds on it and
must still hash to `8f02d4d4…` (LF) / `b5e4bbde…` (raw). This keeps every historical
consumer (§3.6) green, including `CustomerOrderCreationBoundaryTests` (unchanged).
The reverse-deltas must be anchor-exact, not naive global string replacement: the
literal `'audit_reader_role'` will occur in three distinct places
(`shared_context_targets`, the operations SET whitelist, the apply `VALUES` list),
and each reverse edit targets only its own anchored declaration/line (review A
RR1). The three historical hashes jointly gate any mis-strip.

### 8.5 Hash re-pins (measure from implementation bytes; never guess)

- Current PA25 canonical-LF: replace `b1cd2e46…` with the new measured LF SHA256 in
  `OperationsCatalogDraftBoundaryTests:31`, `OperationsCatalogVersionBoundaryTests:26`,
  `OperationsIvrSessionReadsIT:249`, `OperationsIvrSessionReadBoundaryTests:269`.
- Method-identity-set digest (F02): the five §8.2 renames change five `fqcn#method`
  identity strings, so re-measure and re-pin `5007aaf9…` at
  `CustomerCatalogOfferReadAclBoundaryTests:143`
  (`sourceCiPomAndXmlIdentitiesMatchExactly`, `:132`). Exact rule (guard logic
  unchanged): walk `backend/src/test/java`, collect every
  `@Test (public )?void <name>(` regex match into a sorted `TreeSet` of
  `fqcn + "#" + name`, join with `\n` plus one trailing `\n`, SHA-256, lowercase
  hex. Only the five name strings change; `unit=1241`, `integration=785`,
  `annotations=2027` and every CI count stay identical. Verification: focused
  `CustomerCatalogOfferReadAclBoundaryTests` green (§10) plus full-regression
  identity equality; the new digest is measured from final implementation bytes,
  never guessed.
- Whole-file docs17 LF: replace `4e7df589…` with the new measured LF SHA256 in
  exactly four consumers: `EvidenceRoleIvrAssociationAclBoundaryTests:135` (end of
  `currentSecurityAndRunbookBoundariesAgreeWithoutRewritingHistory`),
  `OperationsActivationReadBoundaryTests:111`, `OperationsLifecycleBoundaryTests:96`
  and `OperationsActivationReadsIT:278`. **Do not re-pin the docs17 row of the
  frozen 26-row tables** in `OperationsIvrSessionReadBoundaryTests:28` /
  `OperationsIvrSessionReadsIT:54` (F06): those rows are compared against the
  frozen PA35 plan table and feed the frozen composite `ed03b90f…`; they stay at
  `4e7df589…` and remain valid only because `historicalBytes` strips the PA45A
  prefix (next bullet). The frozen PA35 plan artifact is never edited. The docs17
  historical-body hash `8f96a69c…` and raw slot `7d1de5bb…` (PA34 plan table
  comparison) stay unchanged.
- IVR guards docs17 handling (`OperationsIvrSessionReadBoundaryTests:108` and
  `OperationsIvrSessionReadsIT:84`, `historicalBytes`): add a docs17 branch that
  strips **exactly** the new PA45A prefix — in the LF-normalized text, locate the
  single line `## PA36 Current Runtime Boundary (V018)`, assert it occurs exactly
  once (`indexOf == lastIndexOf`, offset > 0), and return the bytes of
  `text.substring(headingIndex)`. docs17 previously began with that heading, so
  the stripped result is byte-identical to the prior full-file LF bytes and
  hashes to `4e7df589…`. No other transformation is permitted. This keeps the
  frozen 26-row tables, the PA35 plan digest `afda2837…`, the frozen composite
  `ed03b90f…` and the historical README override valid. Marker/heading uniqueness
  is a docs constraint (§7.1): a duplicated heading or
  `<!-- PA36 HISTORICAL BODY -->` marker fails the guards loudly. Add a docs17
  `currentPins` override (new measured LF in both slots, matching the existing
  override pattern) in the final 28-entry current stage only; recompute the
  28-entry current composite `e4a5b5ed…` → new measured value
  (`OperationsIvrSessionReadsIT:275`, `OperationsIvrSessionReadBoundaryTests:296`).
  The 27-entry historical-current composite `738652e4…`
  (`OperationsIvrSessionReadsIT:248`) keeps docs17 at `4e7df589…` (historical) and
  is unchanged.
- README/runbook current LF pins in the two IVR guards
  (`OperationsIvrSessionReadsIT:250`/`:251`,
  `OperationsIvrSessionReadBoundaryTests:270`/`:271`): re-measure after the §7
  addenda; historical README/runbook pins and `738652e4…` stay unchanged.
- `EvidenceRoleIvrAssociationAclBoundaryTests`
  `currentSecurityAndRunbookBoundariesAgreeWithoutRewritingHistory`: add current-region
  contains assertions for the PA45A section (`PA45A Current Audit Read Identity
  Boundary`, `memberships=12`, `audit_reader_role`, `ADMIN FALSE, INHERIT FALSE,
  SET TRUE`); keep all existing PA36/PA42 contains and `consumers == 4`.

### 8.6 `.github/workflows/ci.yml`

- `:1968` token tuple: `edge_count <> 11` → `<> 12`; both echo markers →
  `memberships=12`.
- `:1971` IT-source token: `memberships=11` → `memberships=12`.
- `:1973`–`:1975` `pa36_pairs`: `len(pa36_pairs) == 11` → `== 12`; add
  `('audit_reader_role', '4')` to the expected set.
- Five rename strings (§8.2) in `pa36_unit_additions`, `pa36_container_additions`,
  `pa40a_unit_additions`, `pa40a_container_additions`.
- No change to `current_method_totals == [1241, 785]`,
  `current_line_scan_total == 2027`, `method_totals == [1127, 738]`,
  `line_scan_total == 1866`, `exact_inventory(... 1241/785)`, any historical
  start-total, `len(unit_expected) == 137`, `len(container_expected) == 50`, or POM
  includes `50` (no method added/removed).

### 8.7 New proofs inside existing methods (§6.2)

- `EvidenceRoleIvrAssociationAclIT`
  `operationsLoginSetsExactlyEightRolesAndRestoresSessionContext` (read-only pool
  transaction; `transaction_read_only = on` asserted at `:793`): add a pre-SET
  direct `SELECT audit.audit_fact` denial (`42501` — reads reach the ACL check
  inside a read-only transaction) and a raw `SET LOCAL ROLE audit_reader_role`
  block asserting SELECT success, `current_user=audit_reader_role`,
  `session_user=pa36_operations`, pid invariance, and restore to
  `operations_iam_role`. **No `42501` write assertion in this method** (F05): any
  write attempted inside this read-only transaction fails with `25006`; if a
  write attempt is included here, assert exactly `25006` and treat it as
  read-only-wrapper evidence, never ACL evidence (§5.3). Keep the existing
  `Role.values()` iteration (6 values) and fault/rollback/termination restoration.
- `ProductionDatabaseIdentityProvisioningIT`
  `readGraphsDenyWritesAndDistinguishAclFromReadOnlyFailures` (writable direct
  `login(...)` connection, `transaction_read_only = off`): under
  `SET ROLE audit_reader_role` assert SELECT success and INSERT / UPDATE /
  DELETE / TRUNCATE on `audit.audit_fact` each denied with `42501` via the
  existing `denied(...)` helper; assert
  `has_table_privilege('audit_reader_role','audit.audit_fact',
  'INSERT'/'UPDATE'/'DELETE'/'TRUNCATE') = false`; restore identity with the
  `identity(...)` helper. On the same writable connection without SET, assert
  direct-login SELECT denial (`42501`) and
  `has_table_privilege('pa36_operations','audit.audit_fact','SELECT') = false`.
  This is the only place the reader role's missing write ACL is proven (F05).

## 9. PostgreSQL 16 / Testcontainers acceptance

All proofs run on real `postgres:16` Testcontainers with Flyway V001→V020 then PA25
apply/check, using the existing fixtures (`ProductionDatabaseIdentityProvisioningIT`,
`EvidenceRoleIvrAssociationAclIT`, `CustomerCatalogOfferReadPrivilegesIT`,
`CustomerOrderRoleLeastPrivilegeIT`, `OperationsOrderReadRoleLeastPrivilegeIT`,
`OperationsTrialPolicyReadRoleLeastPrivilegeIT`). Required witnesses:

1. PA25 apply then check succeed; stdout exactly
   `PA25_APPLY_OK logins=7 effective_roles=9 memberships=12` /
   `PA25_CHECK_OK logins=7 effective_roles=9 memberships=12`; replay idempotent
   (`createsExactIdentityGraphAndReplaysWithoutDrift` snapshot equality).
2. Exact 12-edge `pg_auth_members` graph (`assertGraph`), original eleven unchanged;
   new edge `audit_reader_role|pa36_operations|false|false|true|true`.
3. Operations SET count = 8; full SET matrix 98 probes, allowed 15 / rejected 83;
   every other login denied SET to `audit_reader_role`.
4. Direct access denial: login SELECT on `audit.audit_fact` → `42501`;
   `has_table_privilege(login, audit.audit_fact, SELECT) = false`.
5. Reader-role SELECT success after `SET LOCAL ROLE audit_reader_role`;
   INSERT/UPDATE/DELETE/TRUNCATE denied with `42501` on the writable direct
   connection and reader-role write privileges false; inside the read-only pool
   transaction a write attempt observes `25006` only (read-only wrapper, not ACL
   proof — §5.3/§8.7).
6. Identity restoration: `current_user`/`session_user`/`pg_backend_pid()` exact
   across success, exception, rollback and `pg_terminate_backend`; pool checkout
   `pa36_operations|pa36_operations`, `autoCommit=true`, `readOnly=false`.
7. ACL oracle still 449; `effective_roles=9`; NOLOGIN/INHERIT witness 7 shared
   targets; frozen-migration replays (historical 11-edge provision) green.
8. Attributes/provenance/topology/dependency drift still fail closed atomically with
   sanitized `PA25_*_REJECTED` categories; no credential/canary leakage.

## 10. Exact validation commands

Run from the implementation worktree. Before any Git-dependent command, derive and
verify the actual Git directory from this worktree's own `.git` pointer (managed
worktrees store a Windows-style `gitdir:` pointer that WSL must translate); stop on
any mismatch and report, never repair repository state or guess another git dir.
Use the repository Maven wrapper (CI pins Maven 3.9.9 / JDK 21.0.13), the actual
`container-smoke` profile in `backend/pom.xml` and Docker PostgreSQL 16 access. Do
not install/upgrade tools or repair unrelated failures. Planning writes only this
document; the commands below are implementation-acceptance instructions, not
executions claimed here.

```bash
# Git preflight: derive the git dir from this worktree; stop on any mismatch.
worktree_root=$(pwd)
pointer=$(sed -n 's/^gitdir: //p' .git)
case "$pointer" in
  [A-Za-z]:/*) drive=$(printf '%s' "$pointer" | cut -c1 | tr 'A-Z' 'a-z'); gitdir="/mnt/$drive/${pointer#?:/}" ;;
  /*) gitdir=$pointer ;;
  *) echo "STOP: unrecognized .git pointer: $pointer"; exit 1 ;;
esac
back=$(cat "$gitdir/gitdir")
case "$back" in
  [A-Za-z]:/*) drive=$(printf '%s' "$back" | cut -c1 | tr 'A-Z' 'a-z'); back="/mnt/$drive/${back#?:/}" ;;
esac
[ "$(realpath "$back")" = "$(realpath "$worktree_root/.git")" ] || { echo "STOP: gitdir back-pointer mismatch"; exit 1; }
head=$(git --git-dir="$gitdir" rev-parse HEAD)
[ "$head" = "f1c0cb47a4557d885db5f39a5e8564118773fb04" ] || { echo "STOP: HEAD $head != baseline"; exit 1; }
export GIT_DIR="$gitdir"; export GIT_WORK_TREE="$worktree_root"
git diff --check
cd backend
# Focused unit/boundary guards (source pins, hashes, inventories, reconstructions).
./mvnw -B -ntp -Dtest=CustomerCatalogOfferReadAclBoundaryTests,EvidenceRoleIvrAssociationAclBoundaryTests,OperationsActivationReadBoundaryTests,OperationsLifecycleBoundaryTests,OperationsIvrSessionReadBoundaryTests,OperationsCatalogDraftBoundaryTests,OperationsCatalogVersionBoundaryTests,CustomerOrderCreationBoundaryTests,CustomerOrderReadBoundaryTests test
# Focused PostgreSQL 16 identity / ACL / least-privilege proofs.
./mvnw -B -ntp -Pcontainer-smoke -Dit.test=ProductionDatabaseIdentityProvisioningIT,EvidenceRoleIvrAssociationAclIT,CustomerCatalogOfferReadPrivilegesIT,CustomerBusinessNumberReadPrivilegeIT,CustomerOrderRoleLeastPrivilegeIT,DatabaseRuntimeAclRbacHardeningIT,CustomerOrderReadPrivilegesIT,OperationsOrderReadRoleLeastPrivilegeIT,OperationsTrialPolicyReadRoleLeastPrivilegeIT,OperationsIvrSessionReadsIT,OperationsActivationReadsIT,OperationsCatalogDraftLifecycleIT,OperationsCatalogDraftRoleLeastPrivilegeIT failsafe:integration-test failsafe:verify
# Full clean regression (complete Surefire + Failsafe inventory, zero skips/errors/failures).
./mvnw -B -ntp -Pcontainer-smoke clean verify
```

Expected: focused boundary suites green including updated echo/pair/hash pins and
the corrected historical reconstruction, the re-pinned method-identity-set digest
(§8.5, F02, verified by `CustomerCatalogOfferReadAclBoundaryTests`) and the
unchanged frozen PA35 26-row table/composite `ed03b90f…` (F06); focused Failsafe
proves the 8/12 graph, SET-only audit read, `42501` write/direct denial on writable
connections, `25006` read-only-wrapper separation and restoration on PostgreSQL 16.
`OperationsCatalogDraftLifecycleIT` and `OperationsCatalogDraftRoleLeastPrivilegeIT`
are in the focused list (F07) because they execute the edited
`OperationsCatalogDraftFixture:191` echo pin (`provisioningOracle()`), so a stale
`memberships=11` there fails in the focused run, not only in the full run; full
`container-smoke verify` reports the complete inventory
(`1241` Surefire + `785` Failsafe = `2026` methods, `2027` annotation lines) with
zero failures/errors/skips. The focused Failsafe run alone has partial XML and must
not be presented as full inventory proof.

Then execute the actual repository CI checker blocks from `.github/workflows/ci.yml`
in their documented order against fresh full-run XML (historical source/CI/POM/XML
equality, web smoke, packaged class/resource parity, production dependency firewall
baseline/SSM builds/probes), using the workflow's actual dependency/profile commands.
The PA25 apply/check command pattern (four external-name inputs, never secrets in
Git/output) is unchanged from the runbook; only the success marker count differs.

## 11. Historical / packaging bookkeeping

- Production source/resource manifest hashes (`6a1d7708…` in
  `CustomerCatalogOfferReadAclBoundaryTests`, `943375ab…` in
  `CustomerOrderReadBoundaryTests`, `664826a1…` 372-entry manifest) are unchanged:
  no `src/main/java` or `src/main/resources` file changes.
- V001–V020 raw/LF hashes, Flyway checksums, OpenAPI and docs12/14/15 hashes are
  unchanged (frozen inputs).
- Re-measure only: current PA25 LF, whole-file docs17 LF, current README/runbook LF,
  the 28-entry current composite and the method-identity-set digest
  `5007aaf9…` → new (§8.5, F02). Historical PA25 reconstructions
  (`ae0261bf…`, `8f02d4d4…`, `b5e4bbde…`), historical-body hashes (`8f96a69c…`,
  `8b2daec1…`, `fb6ab282…`), the frozen 26-row tables, PA35 plan digest `afda2837…`,
  frozen composite `ed03b90f…` and historical-current composite `738652e4…` remain
  byte-identical and valid.
- Method/class/annotation/POM/XML inventory **counts** are unchanged (§6.2, §8.6);
  the method-identity-set **digest** changes with the five renames and is
  re-pinned (§8.5, F02).
- The implementation completion report records the measured raw/LF values and the
  exact commands; this plan persists no credential and claims no live provisioning.

## 12. Residual risks, open questions, owners and stop rules

| ID | Item | Classification | Owner / destination |
| --- | --- | --- | --- |
| R1 | Frozen V018/V019/V020 verifiers pin the 11-edge era for `marked_count=4`; raw replay against a live 12-edge provisioned DB is rejected (§4.4). Not a PA45A operation; no migration edit allowed. | Accepted limitation | Controller / Database; later migration work unit if replay-after-provision is ever required |
| R2 | docs17/README/runbook retain superseded seven/eleven wording as historical-era text under an explicit PA45A supersession note (§7). Current guards assert 8/12; historical bytes preserved. | Accepted docs pattern | Controller; docs boundary cleanup if a future unit consolidates history |
| R3 | Hash re-pins (§8.5) must be measured from final implementation bytes; any drift between measured and pinned values fails the guard. | Implementation acceptance | Implementation agent; verified by full `container-smoke verify` + CI blocks |
| R4 | TLS/pg_hba, protected credential custody, pool-drain/rollback, marker custody, exclusive administration and production deployment remain NOT EXECUTED. | Pre-existing prerequisite | Platform / Security / Operations; production acceptance |
| R5 | The later PA45 audit endpoint, `OperationsReadContext.Role.AUDIT`, AUDIT_READ access events and Outbox writes are not implemented here. | Binding non-goal | Later PA45 work unit |

Open questions: none blocking. The shared-context-target classification (§4.1) is
fully source-supported by the four existing targets' identical attribute/ACL/
dependency treatment; no topology, pool, credential or contract expansion is needed.

Stop rules: stop and report (do not widen scope) if any proof requires a V001–V020
edit, a new role/login/schema/object, a direct login table grant, a second new
edge, an application/enum/API change, a credential, or a production/live action; or
if a frozen-migration replay test would require provisioning the current 12-edge
graph before replay (R1). Do not repair unrelated failures or historical artifacts.

## 13. Anti-overdesign / anti-goal-drift statement

This plan implements exactly one provisioned SET edge and the minimum synchronized
proof/guard/docs surface required to keep every current assertion truthful. It adds
no new file, no new test method, no migration, no role/login/object, no application
code, no enum value, no pool/credential, no contract field, no audit API/access
event/Outbox write, and no production claim. It prefers extending existing proof
harnesses over new identities to avoid ~30 mechanical CI inventory edits with zero
behavioral benefit. It preserves all historical bytes/hashes and uses the
repository's append-only supersession pattern rather than rewriting history. Any
discovery that the read cannot be proven without widening privilege or changing a
frozen input is a scope stop, not an expansion.

## 14. Implementation completion report format

Later authorized completion must state: task/slice identity (one slice); the exact
operation and the 23 allowed changed paths; measured file/class/method/annotation/
POM/XML inventories plus historical equality (`1241`/`785`/`2026`/`2027`,
`1127`/`738`/`1865`/`1866`, `137`/`50`/`50`); the re-measured raw/LF current pins
(PA25, docs17, README, runbook, 28-entry composite, method-identity-set digest)
and unchanged historical hashes;
no-migration/no-new-object/no-direct-grant/no-write evidence; the PostgreSQL 16
findings for apply/check markers (`memberships=12`), exact 12-edge graph, operations
SET count 8, SET matrix 15/83/98, direct-access denial, reader-role SELECT success,
INSERT/UPDATE/DELETE/TRUNCATE denial, and role/session/backend restoration; exact
commands with pass/fail/skipped status; packaged JAR hash/bytes/class-resource
parity/firewall result; risk dispositions (R1–R5) and any blocker. It must
explicitly state: no source outside the allowlist, no customer/application behavior
change, no contract/migration modification, no production/live validation claim,
and no stage/commit/push/PR/merge/approval/ready/reviewer/external-comment action.
This plan itself authorizes no such action.
