# PA49 Operations Trial-Policy Write Foundation — Plan

## 1. Custody, gate and decision

- Task: `pa49-trial-policy-write-plan-gpt-20261203-01`; authored 2026-12-03.
- Gate: **plan only**. This is a proposal, not plan acceptance, review, implementation authorization, production readiness or live acceptance.
- Worktree: `/mnt/c/Users/Administrator/.codex/worktrees/pa49-next-work-unit/codex-call`.
- Branch: `codex/pa49-next-work-unit`.
- Exact baseline HEAD: `aac027804abe890d775af0da8c06b07ac1f4b607` (the supplied `aac02780`).
- Runtime: Codex CLI / GPT planning agent; Control requests GPT `gpt-6.1-sol` / high. That routing declaration is not independent attestation of the model/tier serving this session.
- Read the entire PA49 Active resume checkpoint, including the 2026-12-03 user confirmation, before choosing this design. The confirmation is binding.
- Only this new artifact may be written at this gate. No existing file, Control, review artifact or Git/remote state is changed. No agents/reviewers are dispatched.
- Local Git discovery: `.git` contains a Windows `D:/...` gitdir, which Linux Git cannot resolve directly. Read-only commands use `git --git-dir=/mnt/d/codex-call/.git/worktrees/codex-call30 --work-tree="$PWD" ...`; do not repair `.git` or Git configuration.

**Judgment:** propose **one behavioral slice**, “Trusted ADMIN trial-policy write lifecycle,” delivering all four operations with their shared campaign serialization and atomic facts. A schema-only slice is not independently useful; splitting controllers, persistence and tests would be mechanical. The strictly necessary database substep is isolated in §5, not disguised as a separate business capability.

**Important baseline correction:** this checkout already contains `V021__audit_access_event.sql`. It has 21 migrations, not 20. PA49 must preserve V001–V021 bytes, and any new migration must be **V022**, never a second V021. This does not authorize audit-read feature changes. V006/V020 alone cannot implement the confirmed draft behavior; §5 proves why. No business-scope blocker was found, but implementation must not proceed on the false premise that zero schema/column-privilege change is feasible.

## 2. Confirmed goal, non-goals and alignment

Implement only:

| Operation | Exact method and path | Observable success |
| --- | --- | --- |
| `createOperationsTrialPolicyDraft` | `POST /api/v1/operations/trial-policies` | 201 new never-published draft; 200 identical natural-key replay; changed content/non-draft 409 |
| `replaceOperationsTrialPolicyDraft` | `PUT /api/v1/operations/trial-policies/{policyVersionId}/draft` | Conditional content replacement, immutable identity/publication facts, 200 applied/current replay |
| `publishOperationsTrialPolicy` | `POST /api/v1/operations/trial-policies/{policyVersionId}/publications` | Serialized expected-state publication, previous enabled policy disabled first, actual authenticated publisher |
| `disableOperationsTrialPolicy` | `POST /api/v1/operations/trial-policies/{policyVersionId}/disables` | Conditional enabled→disabled, published disabled replay, frozen grants unchanged |

Only a trusted employee session plus current ACTIVE ADMIN may mutate. OPS, disabled employees, stale authority and untrusted identities fail closed. Exact OpenAPI response bodies/problem sets, state-conditional replay, revisions, redacted audit and prescribed Outbox facts are part of success, not optional enhancements. Existing PA44 GET, entitlement issuance/reservation and all unrelated APIs remain behaviorally unchanged. PostgreSQL 16, privilege-denial, race, atomicity, packaged-JAR and hosted evidence are required before any later completion claim.

Non-goals: no customer/IVR/public-share/payment-callback/outbound-task work; no catalog writes, front-end, new policy/default/quota/pricing/renewal/refund/tax/installment behavior, retention/KMS/credential/deployment decisions, generic workflow/idempotency layer, trial reissuance, grant rewriting or production/live acceptance. Test values are synthetic, never policy defaults. Do not invent a creator employee to satisfy the publisher FK.

Goal alignment: the owner seam exposes exactly these commands; the database delta only makes their frozen draft states representable; the existing Operations pool/session/authority machinery is reused; facts carry only the required policy metadata. Every maintenance edit below is an exact-inventory/provisioning consequence, not another endpoint or feature.

## 3. First-principles evidence and current capability

Repository-relative paths and source anchors below were inspected locally; no network research or historical count assumptions were used.

| Evidence | Capability / implication |
| --- | --- |
| `docs/gateflow/project-execution-control.md`, PA49 checkpoint | Four confirmed writes; no assumed migration; minimal additive exception permitted only with proof. Gate remains plan. |
| `docs/12-technology-stack-and-system-architecture.md` §§6, 12 | Modular monolith; owner-only table mutations through public seams; local transaction + Outbox; Java 21 and module tests. |
| `docs/14-production-data-model-and-flyway-schema-spec.md` §§2.5, 4.29, 9.26, 10.9, owner privilege matrix, §10.17 Outbox table, T-S2-64 | RFC 8785-compatible semantic hashing; campaign serialization; immutable published policy; immediate partial unique; authenticated publisher; issuance selects policy inside unchanged V006 function. |
| `docs/15-production-openapi-surface-spec.md` §§3.3–3.5, error table, §7.3 references, §8 residual table, §10 | Natural identity/projection; replay/stale distinctions; exact operation domain-code sets. `R-A0-O20-PUBLISHER` explicitly documents the NOT NULL publisher runtime blocker; it is not permission to fake a publisher. |
| `docs/17-production-security-design-spec.md` D15, audit event catalog, high-risk mutation table | ADMIN, current state, `ACTION_DERIVED`, `TRIAL_POLICY_CREATE/REPLACE/PUBLISH/DISABLE`, object `TRIAL_POLICY`, audit failure rolls back mutation; no publisher in public projection. |
| `api/openapi/onecall-v1.openapi.yaml` paths near 1851/1909/1983/2061/2489 and schemas `TrialPolicyDraft`, `TrialPolicyDraftCreateRequest`, `TrialPolicyDraftReplaceRequest`, `TrialPolicyState`, `TrialPolicyPublicationRequest`, `TrialPolicyDisableRequest` | Frozen wire contract already exists. No new route/schema/client generation contract is needed. Descriptions retain the historical static-only publisher prerequisite. |
| `operations_iam/internal/web/OperationsTrialPolicyReadController.java`, `internal/trialpolicyread/{DefaultOperationsTrialPolicyReadService,OperationsTrialPolicyReadConfiguration}.java`, `entitlement_metering/internal/operationsread/JooqOperationsTrialPolicyReader.java` under `backend/src/main/java/com/onecall/core/` | PA44 GET exists; ADMIN/OPS, stable `versionNo desc, policyVersionId desc`, read-only separate transaction/cursor. No mutation surface/service exists. Do not change the PA44 projection or cursor. |
| `operations_iam/internal/web/{OperationsBoundaryFilter,OperationsProblemWriter,OperationsCatalogDraftController,CatalogDraftRequestBinder,OperationsCatalogVersionController}.java` | Filter currently rejects the four trial writes; trusted principal, closed JSON binder, security headers, exception dispatch, status selection and absent-provider behavior are established patterns. |
| `catalog_order/internal/operationsdraft/{DefaultOperationsCatalogDraftCommand,JooqCatalogDraftRepository,CatalogDraftSemantics,CatalogDraftConfiguration}.java` | Natural-key create; owner semantic canonicalization; matching-revision no-write and proven one-revision replay; bounded recovery; same-connection witness and role restoration. Do not import catalog business semantics. |
| `catalog_order/internal/operationscommand/{DefaultOperationsCatalogSaleCommand,JooqCatalogSaleLifecycleRepository,CatalogSaleLifecycleSemantics}.java` | Accepted serialization, retire-old-first publication, stable stale/conflict mapping, one bounded recovery, actual transaction budget and deterministic facts. |
| `operations_iam/internal/employeeauthority/DefaultEmployeeAuthorityReadPort.java`, public `employeeauthority/EmployeeAuthorityReadPort.java` | Current employee read on the enlisted connection under `operations_iam_role`, identity/backend/transaction witnesses; no foreign employee SQL in entitlement owner code. |
| `operations_iam/internal/subjectread/OperationsSubjectReadPersistenceConfiguration.java` | Existing qualified shared pool/DSL and `operationsSubjectReadCatalogSaleTransactionTemplate`: non-read-only, REQUIRES_NEW, READ_COMMITTED, five seconds, rollback-on-commit-failure and guarded-pool cleanup. Reusable despite historical bean name. No new pool/property family required. |
| `backend/src/main/resources/db/migration/V006__trial_entitlement_issuance_reservation_usage.sql` lines 14–49, 473–515, 641–643 | Publisher NOT NULL; all content changes unconditionally rejected, even before publication; draft UPDATE rejected at end; runtime UPDATE lacks content columns. Thus neither create without publisher nor replace can work as frozen. |
| V001 audit/Outbox grants, V004 platform grants, V006 owner Outbox grant; V014–V020 ACL/history/owner inventories; V021 access-event migration | Existing `entitlement_metering_role` can append Outbox; `operations_iam_role` can append audit; LO can SET both. No new audit grant, Outbox grant, owner assumption, role edge or SECURITY DEFINER command function is needed. V014–V020 do not remove the V006 draft blockers. V021 is unrelated and must stay immutable. |
| `backend/ops/postgresql/pa25-runtime-identities.sql` and current README/runbook overlays | 21-history prerequisite; 450 monitored effective ACL tuples; seven logins, twelve membership edges; eight Operations SET edges. Entitlement role is an existing shared-context target, not an added monitored-role universe. |
| PA44 tests; `OperationsCatalogDraftLifecycleIT`, `OperationsCatalogDraftRoleLeastPrivilegeIT`, their fixtures; catalog-version tests | Real servlet + PostgreSQL 16, same-connection role witnesses, genuine lock waits, injected audit/Outbox/restore faults, exact method inventories, denial SQLSTATEs and cleanup conventions. |

Paths without a repository prefix in this table are relative to `backend/src/main/java/com/onecall/core/`.

### 3.1 Measured inventories, not guessed historical numbers

Read-only source scan and POM XML parse found:

- 359 production Java files; 253 test Java files (fixtures/package/support files included).
- 145 Surefire classes / 1,304 `@Test` methods; 54 Failsafe classes / 826 methods; 199 / 2,130 actual methods total.
- CI annotation-line total is 2,131 because of one historical non-method annotation occurrence. Preserve that distinction.
- POM `container-smoke` has exactly 54 IT includes. `.github/scripts/ci_validation.py` pins 145/1304 and 54/826; its tests contain corresponding assertions.
- `.github/workflows/ci.yml` has fast Java/contracts, classified full runtime and full-evidence resolution. Full runtime timeout is 120 minutes, fast Java 25 minutes. Older README 30-minute/history/count statements are historical, not current requirements.
- Five existing whole-source count guards need exact numeric maintenance: `OperationsCatalogDraftBoundaryTests`, `OperationsCatalogVersionBoundaryTests`, `CustomerOrderCreationBoundaryTests`, `CustomerOrderReadBoundaryTests`, `CustomerCatalogOfferReadAclBoundaryTests`.

## 4. Interface, validation and state machine

### 4.1 Call/data flow and module ownership

HTTP exact-route filter → existing employee bearer authentication → trusted `OperationsRequestPrincipal` → trial-policy controller + closed binder → new Operations-owned named interface `operations-trial-policy-command` → entitlement owner command service → existing shared write transaction → current employee authority port → entitlement repository/campaign lock → owner DML + required facts → role restoration → commit → exact response.

New interface `OperationsTrialPolicyCommand` has only `create`, `replace`, `publish`, `disable`; immutable Caller(employeeId, traceId), typed commands/results, closed failure enum, no Spring/jOOQ/JDBC types. Caller is server-created, not JSON. Add exactly `operations_iam::operations-trial-policy-command` and `operations_iam::employee-authority-read` to entitlement's existing dependency list. Keep Operations independent of entitlement internals. Do not reuse the catalog named interface for trial semantics and do not expand catalog dependencies.

Reuse existing persistence enablement (`persistence`, `onecall.operations-subject-read.enabled=true`), shared DSL/datasource and catalog-sale transaction template. New configuration verifies write/REQUIRES_NEW/READ_COMMITTED/5-second settings and exactly one authority/repository provider. Missing/duplicate/unavailable provider fails 503, never a second transaction/pool or permissive fallback. Web profile without persistence must boot and return safe failures, not eagerly instantiate the repository.

### 4.2 Exact request/response table

All request objects are closed (`additionalProperties:false`). Reject duplicate keys, trailing JSON, invalid UTF-8, non-object/null/empty bodies, missing fields, booleans/strings/fractions/exponents used as integer tokens, out-of-range integers, and noncanonical UUIDs like accepted sibling binders. Positive int range is 1..2147483647. Validate required-null separately from missing.

| Operation | Accepted body only | Response |
| --- | --- | --- |
| Create | `versionNo`, `grantedSeconds`, `validDays`, each required positive integer | `TrialPolicyDraft`; 201 first insertion / 200 existing identical never-published draft |
| Replace | `expectedRevision`, `grantedSeconds`, `validDays`, each required positive integer | `TrialPolicyDraft`, 200 |
| Publish | required nullable canonical UUID `expectedEnabledPolicyVersionId`; required positive `expectedRevision` | `TrialPolicyState`, 200 |
| Disable | required positive `expectedRevision` | `TrialPolicyState`, 200 |

Draft response has exactly `policyVersionId,campaignKey,versionNo,grantedSeconds,validDays,enabled,publishedAt,revision,snapshotSha256`; force `enabled:false`, `publishedAt:null`. No createdAt, snapshot, publisher or audit-derived time. State response has exactly `policyVersionId,campaignKey,versionNo,grantedSeconds,validDays,enabled,revision,publishedAt,currentEnabledPolicyVersionId`; preserve explicit nulls. Public publisher identity is never projected. `priceCents`, `currency`, campaign/version replacement inputs, enabled/publishedAt/publisher inputs are unknown fields → 422, not silently ignored. No `Idempotency-Key` is accepted or persisted; no platform idempotency scope is introduced. Do not add query-string policy, business defaults or body-size business rules; use the sibling bounded parser/transport posture.

Preserve existing 401/403/404-before-body precedence and safe Problem envelope `{type,title,status,code,traceId}`, no-store/no-cache/nosniff, Bearer challenge only for 401, no cookies. Exact routes only; reject suffix/semicolon/encoded aliases/trailing slash and unsupported verbs using existing Operations boundary conventions. Keep read routes unchanged. Both default/custom error paths must preserve denial/status/redaction.

### 4.3 Canonical content and revision decisions

Natural identity is exactly `(FIRST-TRIAL, versionNo)`. Define owner canonical snapshot S as `{campaign_key,version_no,granted_seconds,valid_days}` serialized in RFC 8785-compatible UTF-16 key order (`campaign_key`, `granted_seconds`, `valid_days`, `version_no`), UTF-8, no whitespace, decimal exact positive ints. H = lowercase SHA-256(S). Define frozen projection P = `{campaign_key,version_no,granted_seconds,valid_days,snapshot_sha256:H}`. Hash excludes ID, revision, timestamps, enabled, publisher and the hash itself. No recursive self-hash. Response hash is required. Validate stored snapshot/object/hash/relational semantic agreement for application-created canonical drafts; legacy opaque snapshots are not rewritten into the new representation on replay/publication. Same identity alone is not proof of replay.

| Locked state / condition | Decision and facts |
| --- | --- |
| Create natural key absent | Insert UUID, revision 1, S/H, explicitly false/null/null enabled/time/publisher; one CREATE audit, no Outbox; 201 |
| Create existing never-published canonical draft, identical P | Current draft 200, no DML/audit/Outbox |
| Create changed P or previously published | 409 `TRIAL_POLICY_DRAFT_CONFLICT`, zero effects |
| Replace target absent | 404 `NOT_FOUND` |
| Replace previously published, even disabled | 409 `TRIAL_POLICY_DRAFT_CONFLICT`; no reopening |
| Replace revision matches, P already identical | 200 current, no revision bump/fact |
| Replace revision matches, P differs | Conditional content/S/H update and revision +1 only; one REPLACE audit, no Outbox; 200 |
| Replace current revision = expected +1 and P identical | Proven immediate applied replay, 200 current, no new fact (wide arithmetic avoids overflow). This is the accepted sibling proof-of-application interpretation of docs15's “cannot prove already applied” stale rule. |
| Replace other revision mismatch, including older-by-many identical content | 409 `TRIAL_POLICY_DRAFT_STALE_VIEW`; no generic content-only replay |
| Publish target absent | 404 `NOT_FOUND` |
| Publish already-published disabled target | 409 `TRIAL_POLICY_PUBLICATION_CONFLICT`; never re-enable a historical version |
| Publish expected current-enabled ID or candidate revision differs | 409 `TRIAL_POLICY_STALE_VIEW`; no automatic choice of another policy, no retry mutation |
| Publish already enabled/published target with matching current ID and candidate revision | 200 current state, no facts. A replay of the original pre-publication expectations is stale, not unconditional 200. |
| Publish never-published target, valid content, matching expectations | Disable prior enabled published row first (+1 revision); one candidate UPDATE sets actual publisher/time/enabled/revision together (+1); required audit/Outbox; 200 |
| Disable absent | 404 `NOT_FOUND` |
| Disable never-published draft | 409 `TRIAL_POLICY_PUBLICATION_CONFLICT`; frozen operation targets published versions, not draft cancellation |
| Disable published target, mismatched revision | 409 `TRIAL_POLICY_STALE_VIEW`, including an old pre-disable revision; expectation is checked before disabled replay |
| Disable published target already false, matching revision | 200 current state, no facts |
| Disable enabled/published target, matching revision | enabled false, revision +1; one DISABLE audit/Outbox; 200 |

Expected revision refers to the target candidate/version, not the previous enabled policy. Explicit expected-enabled null means no currently enabled published FIRST-TRIAL policy; omission is 422. Revision overflow is sanitized 503 before any write, including old-policy retirement overflow. Public errors are not raw SQL errors. Invalid/corrupt storage and unavailable dependency/authority are 503, unexpected nondependency faults 500. A well-shaped but noncanonical legacy draft cannot be claimed as identical replay or published without validated content: changed/unsupported draft projection yields draft conflict; unreconcilable stored integrity failures fail 503 with no repair. No legacy snapshot backfill is part of PA49.

Domain codes are exactly: create `TRIAL_POLICY_DRAFT_CONFLICT`; replace adds `NOT_FOUND`, `TRIAL_POLICY_DRAFT_STALE_VIEW`; publish/disable `NOT_FOUND`, `TRIAL_POLICY_PUBLICATION_CONFLICT`, `TRIAL_POLICY_STALE_VIEW`. Standard 401/403/422/429/503/default INTERNAL remain as frozen; this task does not invent a rate limiter or numeric limits. Titles map these failures consistently to the sibling Problem writer, without exposing SQL, payload or auth internals.

## 5. Necessary minimal database substep — V022, not V021

### 5.1 Why existing capabilities cannot suffice

1. V006 publisher is NOT NULL, while O20 requires **no publisher**. Omitting it fails 23502; draft creator/sentinel/premature authenticated publisher violates actual-publisher semantics and goal confirmation.
2. V006 guard rejects changes to granted_seconds/valid_days/snapshot/hash unconditionally, and rejects all remaining never-published updates. Replacing a draft is impossible even as table owner. Switching to owner or adding a grant alone cannot solve it.
3. V006 runtime UPDATE covers only publisher/enabled/published_at/revision; it lacks the four content columns. Application code cannot bypass 42501 without a narrowly scoped additive grant or an unjustifiably broader owner/security-definer mechanism.
4. V014–V020 preserve that schema/guard. V021 adds audit access events only. Hence “application-only” is demonstrably false.

### 5.2 Exact proposed delta

Create only `V022__operations_trial_policy_drafts.sql` under the migration directory, transactional, owner-issued:

- `SET LOCAL ROLE entitlement_metering_owner`; `ALTER ... published_by_employee_id DROP NOT NULL`.
- Add named `ck_trial_policy_published_publisher` requiring `published_at IS NULL OR published_by_employee_id IS NOT NULL`. Retain employee FK. Do not force/backfill a creator/publisher or touch existing rows.
- `CREATE OR REPLACE` the existing `entitlement_metering.guard_trial_policy_version()` with same owner, SECURITY INVOKER, exact `search_path=entitlement_metering, pg_temp`, same function identity, PUBLIC revoke and trigger binding. No new routine/trigger.
- Guard always rejects DELETE and id/campaign/version changes. Published content/S/H/publisher/publishedAt stay frozen exactly. Preserve valid existing published enable/revision control behavior; do not silently widen to content edits or implement re-publication.
- For OLD unpublished → NEW unpublished, allow only canonical draft shape (old/new enabled false, publisher null, publishedAt null), content/S/H changes and exact revision +1; immutable identity retained. Malformed/legacy placeholder drafts are not silently normalized.
- For OLD unpublished → NEW published, content/S/H and identity unchanged; require nonnull actual publisher, enabled true, exact revision +1 and nonnull publishedAt in **one** UPDATE. No pre-publication publisher UPDATE.
- Grant only non-grantable `UPDATE(granted_seconds,valid_days,snapshot,snapshot_sha256)` to existing `entitlement_metering_role`, grantor entitlement owner. Retain all prior exact ACLs; no table UPDATE/DELETE/TRUNCATE, no grant option, no audit/Outbox grant, no new roles/edges/login/owner membership/DB ownership/default ACLs.
- RESET ROLE. Retain existing enabled default for historical compatibility; application INSERT explicitly writes false. Do not add draft defaults, quotas, policy rows or non-trial objects.

This is four additive column-UPDATE tuples on an existing shared-context target, **not** four monitored PA25 tuples: its current nine-role 450 oracle remains 450; customer stays 92. Seven logins/twelve memberships/eight Operations SET edges remain exact. Add independent entitlement-role before/after ACL evidence for the +4 and role-wide amplification; do not smuggle entitlement into the monitored universe or claim all existing roles are unchanged. No new audit privilege is needed: §6 uses existing IAM audit capability on the same connection.

PA25 provisioning currently requires exact history21. Update only its history22 prerequisite and V022 filename/description/checksum pin; retain graph/provenance/password/OID/object-right oracles and all 450 tuples. Capture actual Flyway checksum and canonical-LF/raw-line-ending evidence from implementation, not guessed numbers here. Existing V001–V021 bytes/checksums remain frozen.

Legacy rows with unpublished placeholder publishers remain readable (important for PA44). The new published-publisher check is compatible with them, but PA49 never creates/adopts such a placeholder as a canonical draft. No cleanup/backfill/destructive normalization. SQL grants are role-wide: other legitimate holders of entitlement role gain these four draft-edit permissions, bounded by the revised guard; this amplification must be explicitly tested/reviewed, not represented as per-endpoint DB authorization.

### 5.3 Failure and rollback

Flyway applies the complete DDL/grant delta atomically. Test upgrade from exact V021 and fresh V001–V022; inject failure after DDL/before grant to prove unchanged schema/function/ACL/history. Preserve owners/security/search_path and unchanged issue_first_trial definition. Drift or incompatible published rows fail migration; never repair by inventing data.

No automatic down migration or modification of historical migrations. An in-transaction failed upgrade rolls back fully. After successful use, rollback means application rollback with V022 retained (old reads/issuance remain compatible). Restoring NOT NULL/old guard and revoking +4 is only a separately approved owner-maintenance operation after proving no null-publisher drafts and no consumer; otherwise unsafe. Document that limitation, not a promised lossless down migration.

## 6. Transaction, locks, authority, facts and recovery

### 6.1 Ordering and authority

1. Authenticate exact employee audience through existing security layer; never accept a caller employee or publisher from request fields/headers. Controller checks current-session role as sibling writes, but **does not rely on cached role for mutation authority**.
2. Begin shared REQUIRES_NEW READ_COMMITTED write transaction. Require enlisted same connection, autoCommit=false, write mode, actual transaction and login=current_user at entry. Set/assert 2s statement, 250ms lock, 5s idle-in-transaction budgets, five-second overall transaction timeout.
3. Obtain TransactionWitness(login,backendPid,transactionId). IAM authority port SET LOCAL ROLE operations_iam_role and reads employee current role/status/revision. Missing/unavailable/malformed identity fails closed using existing authority failure mapping (503 at owner seam); valid non-ACTIVE/non-ADMIN is 403. Unauthenticated/expired/untrusted session is 401 at boundary. No employee table SQL in entitlement repository.
4. Repository asserts same connection/witness, SET LOCAL ROLE entitlement_metering_role. Acquire exactly `pg_advisory_xact_lock(hashtextextended('entitlement_metering.trial_policy:FIRST-TRIAL',0))` for **all four** commands, including create/replace. Natural-key absence therefore serializes with publication without a new key namespace. No administrator-mutation, subject, task or reservation advisory key.
5. Revalidate current employee authority after obtaining the campaign lock (same IAM port, same witness) so a demotion/disable committed during lock waiting cannot use an earlier read. Switch back to entitlement role and re-read target/natural/current-enabled state under lock. Do not take employee mutation locks or promise an authority lease against revocation after this fresh authoritative read; this matches current-state Operations authorization boundaries.
6. Lock affected owner rows only, deterministic ascending UUID when two rows are involved, after the campaign lock. Read expected state under lock, validate invariants/overflow; single DB `clock_timestamp()` decision time at microsecond precision. Check failures before writing.
7. Apply state transition in §4.3. Publish old retirement precedes candidate enablement because partial unique is immediate. Conditional UPDATE count must equal one; zero never silently succeeds. No grant/issuance/reservation/order/catalog write or IVR lock.
8. Append facts on the same enlisted connection/transaction (§6.2). Assert every role handoff/witness. Restore `SET LOCAL ROLE NONE`, verify login/witness, clear ThreadLocal on all exits and afterCompletion; guarded pool must be clean. A restore/commit/witness failure aborts, never returns a successful response.

No broad row-lock privilege on employee or foreign tables. Existing V006 issue_first_trial keeps the sole authoritative policy selection: disabling before that read is seen; disabling after selection does not revoke selected grants; replay/already-granted bypass new policy selection. No “safety” second enabled check is introduced.

### 6.2 Audit and Outbox identities

Use audit.append_fact (not direct INSERT) under **operations_iam_role**, same connection/tx; then return to entitlement role as needed. Audit actor `EMPLOYEE`/trusted employee UUID, object `TRIAL_POLICY`/policy UUID, reason `ACTION_DERIVED`, actual trace UUID. Actions exactly `TRIAL_POLICY_CREATE`, `TRIAL_POLICY_REPLACE`, `TRIAL_POLICY_PUBLISH`, `TRIAL_POLICY_DISABLE` (docs17). Never log/audit bearer, raw body, session, login/HMAC, phone/IP/provider fields or publicize publisher. Before/after snapshots contain bounded policy identity/revision/hash and enabled/publication facts needed by that action; no whole opaque snapshot or arbitrary map. Snapshot fields are an audit-only safe projection, not the public `RedactedAuditSnapshot` schema.

Action-derived audit request IDs (implementation-local deterministic identity, patterned on accepted catalog draft): `trial_policy_version:<uuid>:draft:create:1`, `trial_policy_version:<uuid>:draft:replace:<toRevision>`, `trial_policy_version:<uuid>:published`, `trial_policy_version:<uuid>:disabled`. No request trace or request arrival time in action identity. Distinguish actual revision transitions; retry cannot create another CREATE/REPLACE audit. A no-op/replay emits **nothing**, not a misleading new actor fact. Persist the actual publishing employee only in the successful candidate publication UPDATE; another ADMIN may publish a draft created by a different ADMIN.

Outbox uses platform.outbox_append under entitlement role, source domain `OPERATIONS`, aggregate type `TRIAL_POLICY_VERSION`, aggregate id policy UUID. Exact docs14 identities:

- `trial_policy_version:<uuid>:published`, type `TRIAL_POLICY_PUBLISHED`.
- `trial_policy_version:<uuid>:disabled`, type `TRIAL_POLICY_DISABLED`.
- Redacted payload exactly `trialPolicyVersionId,campaignKey,versionNo,grantedSeconds,validDays,enabled,publishedAt,snapshotSha256`; SHA-256 canonical redacted payload, no publisher/trace/createdAt/raw snapshot. Key name is **trialPolicyVersionId**, not response policyVersionId.
- Create/replace require audit only, **no draft Outbox** (frozen operation A0 mapping excludes it).
- Standalone disable produces one DISABLE audit + one disabled Outbox. Publication with no prior current produces one PUBLISH audit + published Outbox. Publication with prior current also records its actual disable: one DISABLE audit and disabled Outbox for old version plus candidate PUBLISH audit/Outbox. Old disabled payload retains old publishedAt/content/hash; candidate payload uses new decision time and true. No second disable fact when already false.

No history reactivation means a published/disabled key is terminal per version. A later explicit disable of an automatically retired version replays state without adding another disabled fact. Different content under an existing identity must fail/rollback, never silently accept a misleading fact. Both append routines' failures roll back old retirement, candidate update, audit and Outbox together.

### 6.3 Stable errors and bounded recovery

Map 55P02/55P03 to operation-family 409 conflict (`TRIAL_POLICY_DRAFT_CONFLICT` or `TRIAL_POLICY_PUBLICATION_CONFLICT`), as accepted catalog commands; a genuine bounded lock timeout is not a successful serialization wait. If waiter obtains lock within budget, state table decides 200/409. Test both real waiting paths.

23505/40001: let original transaction rollback; at most one fresh **read-only-in-effects**, independently reauthorized write-context transaction takes the same campaign lock and rereads persisted state. It can return only a proven existing no-write replay or stable family conflict/stale; it never replays mutation/chooses a replacement candidate. No use of an aborted connection, unlimited retry, raw unique or duplicated facts. Recovery failure→503 except known domain outcome. 57014/connection/commit/authority/provider/role restore failures→503; unexpected internal failures→500. Constraint P0001/check failures caused by invalid stored state are sanitized, not leaked. SQLSTATE tests must distinguish true server exceptions from mocked callback throws.

## 7. Numbered behavioral slice and exact ownership

### Slice 1 — Trusted ADMIN trial-policy write lifecycle

Depends on confirmed goal and subsequent accepted plan only. One implementer owns the entire slice; no parallel file ownership or reviewer dispatch is authorized here. Sequence within the slice: V022/compatibility evidence → trusted draft create/replace → serialized publish/disable/facts → web/architecture/regression/inventory/docs closure. No schema-only release or intermediate production capability claim.

#### 7.1 New production files (exactly nine)

All paths are exact; no directory wildcard authorization:

```text
backend/src/main/java/com/onecall/core/operations_iam/trialpolicycommand/package-info.java
backend/src/main/java/com/onecall/core/operations_iam/trialpolicycommand/OperationsTrialPolicyCommand.java
backend/src/main/java/com/onecall/core/operations_iam/internal/web/OperationsTrialPolicyWriteController.java
backend/src/main/java/com/onecall/core/operations_iam/internal/web/TrialPolicyWriteRequestBinder.java
backend/src/main/java/com/onecall/core/entitlement_metering/internal/operationspolicy/TrialPolicyWriteConfiguration.java
backend/src/main/java/com/onecall/core/entitlement_metering/internal/operationspolicy/DefaultOperationsTrialPolicyCommand.java
backend/src/main/java/com/onecall/core/entitlement_metering/internal/operationspolicy/TrialPolicyWriteRepository.java
backend/src/main/java/com/onecall/core/entitlement_metering/internal/operationspolicy/JooqTrialPolicyWriteRepository.java
backend/src/main/java/com/onecall/core/entitlement_metering/internal/operationspolicy/TrialPolicyWriteSemantics.java
```

#### 7.2 New tests/support (exactly ten) and migration

```text
backend/src/main/resources/db/migration/V022__operations_trial_policy_drafts.sql
backend/src/test/java/com/onecall/core/entitlement_metering/internal/operationspolicy/TrialPolicyWriteSemanticsTests.java
backend/src/test/java/com/onecall/core/entitlement_metering/internal/operationspolicy/OperationsTrialPolicyCommandTests.java
backend/src/test/java/com/onecall/core/operations_iam/internal/web/TrialPolicyWriteRequestBinderTests.java
backend/src/test/java/com/onecall/archtests/OperationsTrialPolicyWriteWebTests.java
backend/src/test/java/com/onecall/archtests/OperationsTrialPolicyWriteConfigurationTests.java
backend/src/test/java/com/onecall/archtests/architecture/OperationsTrialPolicyWriteBoundaryTests.java
backend/src/test/java/com/onecall/archtests/container/OperationsTrialPolicyDraftSchemaIT.java
backend/src/test/java/com/onecall/archtests/container/OperationsTrialPolicyWriteLifecycleIT.java
backend/src/test/java/com/onecall/archtests/container/OperationsTrialPolicyWriteRoleLeastPrivilegeIT.java
backend/src/test/java/com/onecall/archtests/container/OperationsTrialPolicyWriteFixture.java
```

#### 7.3 Existing production/config/docs files allowed for this slice

```text
backend/src/main/java/com/onecall/core/entitlement_metering/package-info.java
backend/src/main/java/com/onecall/core/operations_iam/internal/web/OperationsBoundaryFilter.java
backend/src/main/java/com/onecall/core/operations_iam/internal/web/OperationsProblemWriter.java
backend/ops/postgresql/pa25-runtime-identities.sql
backend/pom.xml
backend/README.md
.github/workflows/ci.yml
.github/scripts/ci_validation.py
.github/scripts/test_ci_validation.py
docs/14-production-data-model-and-flyway-schema-spec.md
docs/15-production-openapi-surface-spec.md
docs/operations/pa25-production-database-identity-provisioning-runbook.md
```

Scope per file: module dependency edges only; route allowlist/error dispatch only; exact V022 history/checksum only in PA25; three explicit IT includes in POM; exact inventory/JAR probes and no gate-policy weakening in CI/helper tests; current capability/schema/provisioning overlays in docs. No runtime dependencies or toolchain upgrades. No OpenAPI YAML edit; no security spec change, catalog behavior change or shared transaction-bean refactor.

#### 7.4 Existing tests allowed for compatibility/inventory maintenance only

These are a bounded maintenance set, not permission to change unrelated expected behavior or delete methods. Historical target-prefix evidence remains pinned to its original version/ACL/guard; only latest-chain/resource-list assertions advance. Class/method identities must be retained. Never globally replace the number 21, hashes or ACL totals.

```text
backend/src/test/java/com/onecall/archtests/architecture/OperationsCatalogDraftBoundaryTests.java
backend/src/test/java/com/onecall/archtests/architecture/OperationsCatalogVersionBoundaryTests.java
backend/src/test/java/com/onecall/archtests/architecture/CustomerOrderCreationBoundaryTests.java
backend/src/test/java/com/onecall/archtests/architecture/CustomerOrderReadBoundaryTests.java
backend/src/test/java/com/onecall/archtests/architecture/CustomerCatalogOfferReadAclBoundaryTests.java
backend/src/test/java/com/onecall/archtests/container/PostgresContainerIT.java
backend/src/test/java/com/onecall/archtests/container/ProductionDatabaseIdentityProvisioningIT.java
backend/src/test/java/com/onecall/archtests/container/DatabaseRuntimeAclRbacHardeningIT.java
backend/src/test/java/com/onecall/archtests/container/SubjectClaimRoleLeastPrivilegeIT.java
backend/src/test/java/com/onecall/archtests/container/SharingRoleLeastPrivilegeIT.java
backend/src/test/java/com/onecall/archtests/container/SharingQueryServiceIT.java
backend/src/test/java/com/onecall/archtests/container/SharingQueryFixture.java
backend/src/test/java/com/onecall/archtests/container/SharingAdmissionRoleLeastPrivilegeIT.java
backend/src/test/java/com/onecall/archtests/container/PublicShareAdmissionIT.java
backend/src/test/java/com/onecall/archtests/container/CustomerMeFixture.java
backend/src/test/java/com/onecall/archtests/container/CustomerCatalogOffersFixture.java
backend/src/test/java/com/onecall/archtests/container/CustomerCatalogOffersIT.java
backend/src/test/java/com/onecall/archtests/container/CustomerOrderRoleLeastPrivilegeIT.java
backend/src/test/java/com/onecall/archtests/container/CustomerOrderReadPrivilegesIT.java
backend/src/test/java/com/onecall/archtests/container/CustomerCatalogOfferReadPrivilegesIT.java
backend/src/test/java/com/onecall/archtests/container/CustomerBusinessNumbersIT.java
backend/src/test/java/com/onecall/archtests/container/CustomerBusinessNumberReadPrivilegeIT.java
backend/src/test/java/com/onecall/archtests/container/CustomerSubjectDetailReadPrivilegeIT.java
backend/src/test/java/com/onecall/archtests/container/CustomerSubjectsIT.java
backend/src/test/java/com/onecall/archtests/container/CustomerEvidenceReadPrivilegeIT.java
backend/src/test/java/com/onecall/archtests/container/CustomerEvidenceIT.java
backend/src/test/java/com/onecall/archtests/container/CustomerSubjectClaimsIT.java
backend/src/test/java/com/onecall/archtests/container/CustomerOrdersReadIT.java
backend/src/test/java/com/onecall/archtests/container/EvidenceMediaReadRoleLeastPrivilegeIT.java
backend/src/test/java/com/onecall/archtests/container/EvidenceMediaReadIT.java
backend/src/test/java/com/onecall/archtests/container/ActivationCommandRoleLeastPrivilegeIT.java
backend/src/test/java/com/onecall/archtests/container/OperationsSubjectReadsIT.java
backend/src/test/java/com/onecall/archtests/container/OperationsSubjectReadRoleLeastPrivilegeIT.java
backend/src/test/java/com/onecall/archtests/container/OperationsIvrSessionReadsIT.java
backend/src/test/java/com/onecall/archtests/container/OperationsActivationReadsIT.java
backend/src/test/java/com/onecall/archtests/container/OperationsActivationReadRoleLeastPrivilegeIT.java
backend/src/test/java/com/onecall/archtests/container/OperationsCatalogVersionRoleLeastPrivilegeIT.java
backend/src/test/java/com/onecall/archtests/container/OperationsCatalogDraftRoleLeastPrivilegeIT.java
backend/src/test/java/com/onecall/archtests/container/OperationsCatalogDraftLifecycleIT.java
backend/src/test/java/com/onecall/archtests/container/OperationsAuditAccessEventRoleLeastPrivilegeIT.java
```

The whole-source guards advance Java file totals to 368/263. Resource/history guards recognize the additional V022 without dropping V001–V021 hash evidence; historical prefix ACL tests must not be changed to assert latest +4 as old V006 truth. For example, run V006 catalog/guard oracle on target006, V020 historical privilege oracle on target020, and add independent V022 evidence; a latest-chain guard must not reuse the obsolete draft trigger expectation. Existing PA44 fixtures intentionally include legacy unpublished placeholder publishers; retain their read assertions. New fixture owns canonical draft seeds, real PostgreSQL16 provisioning and synthetic trusted sessions and must not weaken PA44's tests.

No other existing file is allowed. If implementation discovers another unavoidable exact-history/contract guard, stop and report the path/evidence for Controller adjudication; do not silently extend this set. This plan artifact itself and future implementation reports are not an implementation edit allowance; report path/custody must be explicitly assigned by the later dispatch. Control/review/historical artifact writes remain forbidden.

## 8. Test obligations and exact validation

### 8.1 Proposed method allocation and inventory arithmetic

Use ordinary named `@Test void` methods, no dynamic/parameterized/nested/skipped tests. Preserve every existing method identity. Allocation is a plan requirement, not an assertion that tests already exist:

| New test class | Methods | Required assertion groups |
| --- | ---: | --- |
| `TrialPolicyWriteSemanticsTests` | 12 | S/H/P fixed golden vectors, sorted keys, independent SHA, integer boundaries, no self-hash/identity/time/publisher, immutable fields, malformed storage and legacy projection, revision overflow, exact audit IDs, exact Outbox payload/keys/hashes |
| `OperationsTrialPolicyCommandTests` | 12 | Current ADMIN authority, OPS/inactive/changed authority, missing/malformed authority, lock-before-second-authority, connection/role witness, create replay, replace CAS/no-op/proven replay, publication expected-ID/revision, disable precedence, no-write recovery, rollback/error mapping |
| `TrialPolicyWriteRequestBinderTests` | 8 | Four closed request shapes, null-vs-missing enabled expectation, integer/UUID bounds, unknown/immutable/pricing fields, duplicate/trailing/non-UTF8 and Idempotency-Key rejection |
| `OperationsTrialPolicyWriteWebTests` | 10 | Four success statuses/exact fields, auth/role precedence, malformed bodies/paths, aliases/verbs, each exact error code, provider absence, custom/default error dispatch, redaction/security headers, PA44 GET unchanged |
| `OperationsTrialPolicyWriteConfigurationTests` | 6 | Profile/property absence, lazy safe web boot, missing/duplicate provider, reused qualified shared transaction, invalid transaction settings, no extra datasource/property |
| `OperationsTrialPolicyWriteBoundaryTests` | 8 | Named edges/DTO purity, owner SQL only, no foreign employee SQL, role/witness/timeout order, exact lock, no generic idempotency/foreign business DML, nine new source files/ten test files and frozen migration/OpenAPI manifest, exact test/POM/CI identities |
| `OperationsTrialPolicyDraftSchemaIT` | 8 | Fresh22/upgrade21, nullable draft+published FK/check, draft content CAS guard, publication single UPDATE/publisher freeze, delete/identity/published-content denial, exact +4/non-target ACL invariants, transactional DDL rollback, V001–V021 hashes/function/security/checksum invariants |
| `OperationsTrialPolicyWriteLifecycleIT` | 14 | Create201/exact200/changed409, same/changed natural-key races, replace/no-op/proven replay/stale/not-found, replace-vs-publish race, publish none/prior/current expectations, authenticated different publisher, competing publications, disable/replay/stale/not-found, publish-vs-disable race, overflow/zero-update, audit/Outbox failure atomicity, issuance/grant linearization compatibility |
| `OperationsTrialPolicyWriteRoleLeastPrivilegeIT` | 8 | Current authority denial with zero facts, same physical connection/role sequence, genuine lock waits+timeout, 42501/25006 denial, role-wide +4 and no owner escalation, audit/Outbox revoked capability rollback, restore/termination/commit/pool cleanup, provisioning history22/unchanged450+graph/password/provenance |

Totals: +6 unit classes/+56 methods → **151 / 1360**; +3 IT classes/+30 methods → **57 / 856**; **208 classes / 2216 methods**, annotation lines **2217**; POM includes **57**. Production **359+9=368**; test files **253+10=263**. Exactly 19 new Java files. Existing maintenance adds no methods. Any justified change to this allocation requires explicit reconciled arithmetic, not padded/dummy tests or weakening an oracle.

In CI, add exact FQCN→method sets for these nine classes, retain every old set, advance latest totals/source-line scans and POM membership, and update helper constants plus its three hard-coded count assertions. Regenerate/compare source/CI/XML sets from actual method names; do not derive expected failures away from observed XML. Historical manifests/count outputs remain labeled historical. No dependency addition is necessary.

### 8.2 PostgreSQL assertions that must not be simulated away

- `postgres:16`, verified server_version_num 160000..169999; no skipped containers. Fresh chain22 and exact21 upgrade; old migrations and issue_first_trial unchanged.
- Published guard rejects every content/publisher/time/identity mutation and DELETE, including privileged-owner probes; draft guard allows only intended replacement/revision/publication shapes. FK enforces actual existing employee, published publisher nonnull, partial unique one enabled published row at every statement.
- Genuine two-connection bounded races: same/different create P; replace vs replace; replace vs publish; two different publications from same expectations; publish vs disable. Observe waiting backend/pg_locks, winner/loser statuses, exact revisions, 0/1 enabled count and facts; no sleep-only proof and no raw23505.
- Different trusted ADMIN publishes another ADMIN's draft; caller body cannot spoof publisher. OPS/disabled/demoted-while-waiting/current missing employee never mutate. Authority pre-read without the post-lock recheck is insufficient.
- Revoke audit append EXECUTE under its existing IAM role and Outbox append EXECUTE under entitlement role separately; inject failure after old retirement, candidate update, first audit and first Outbox. Compare complete policy/audit/Outbox/grant/balance/issuance snapshots and show zero partial writes after rollback. First success has exact fact counts; each replay/failure adds zero.
- Connection terminate, statement timeout57014, real lock timeout55P03, serialization40001/unique23505 recovery, zero conditional-update count, revision max and failed role restoration all prove safe state and clean subsequent pooled request. No success before commit; ambiguous commit is reconciled via state semantics, never unconditional resend.
- LO login has no direct business rights before SET; `operations_iam_role` cannot write trial table, entitlement role cannot directly write audit/Outbox tables, unrelated roles cannot edit policy, read-only attempted UPDATE→25006, unauthorized access→42501. Four new UPDATE columns only; no table-wide UPDATE/DELETE/TRUNCATE/grant options/SET owner. Existing monitored450/customer92 graph stays exact.
- Historic grants/snapshots remain byte-identical across publish/disable. V006 replay/already-granted returns old facts without another current-policy lookup; pre-selection disable blocks new trial, post-selection disable does not revoke already-selected grant. Do not modify issuance code to make tests pass.

### 8.3 Direct commands for later implementation validation (not run here)

Run with pinned Temurin `21.0.13+9`, Maven wrapper `3.9.9`, Docker daemon and approved synthetic-only DB fixtures. Paths are from repository root unless `cd backend` is shown. Focused runs do not satisfy full report inventory gates.

```bash
python3 -B -m unittest discover -s .github/scripts -p 'test_ci_validation.py'
cd backend
./mvnw -B -ntp -Dtest=TrialPolicyWriteSemanticsTests,OperationsTrialPolicyCommandTests,TrialPolicyWriteRequestBinderTests,OperationsTrialPolicyWriteWebTests,OperationsTrialPolicyWriteConfigurationTests,OperationsTrialPolicyWriteBoundaryTests test
./mvnw -B -ntp -Dtest=OperationsTrialPolicyReadWebTests,OperationsTrialPolicyReadServiceTests,OperationsTrialPolicyReadRequestTests,OperationsTrialPolicyCursorCodecTests,OperationsTrialPolicyReadConfigurationTests,JooqOperationsTrialPolicyReaderTests,OperationsTrialPolicyReadBoundaryTests,ModuleBoundaryTests test
./mvnw -B -ntp -Pcontainer-smoke -Dit.test=OperationsTrialPolicyDraftSchemaIT,OperationsTrialPolicyWriteLifecycleIT,OperationsTrialPolicyWriteRoleLeastPrivilegeIT,OperationsTrialPoliciesReadIT,OperationsTrialPolicyReadRoleLeastPrivilegeIT verify
./mvnw -B -ntp -Pcontainer-smoke -Dit.test=OperationsCatalogDraftLifecycleIT,OperationsCatalogDraftRoleLeastPrivilegeIT,OperationsCatalogVersionLifecycleIT,OperationsCatalogVersionRoleLeastPrivilegeIT,DatabaseRuntimeAclRbacHardeningIT,ProductionDatabaseIdentityProvisioningIT,PostgresContainerIT verify
./mvnw -B -ntp -Pcontainer-smoke clean verify
jar tf target/onecall-runtime-0.0.1-SNAPSHOT.jar > target/jar-index.txt
./mvnw -B -ntp dependency:list -DincludeScope=runtime -DoutputFile=target/pa11-runtime-dependencies.txt
cd ../api/openapi
npm ci
npm run check:s3
```

Expected focused assertions are §4/§8.1/§8.2, not only process exit0. Full clean verify must yield 151/1360 and 57/856, zero skips/errors/failures and no unapproved migration/dependency/route changes. Run fast unit gate in a fresh target-free checkout with `CI_UNIT_STARTED_NS=$(date +%s%N)` exported before `./mvnw -B -ntp test`; from root `python3 -B .github/scripts/ci_validation.py unit-reports` must validate exact fresh XML at 151/1360. Do not run that gate against focused/mixed/stale reports.

For direct local execution of the existing workflow's full assertions/smokes/firewall without a new repo script, extract the named inline `run: |` blocks verbatim and execute from their declared backend directory:

```bash
python3 -B - <<'PY'
from pathlib import Path
import subprocess
text = Path('.github/workflows/ci.yml').read_text()
for name in ('assert container smoke actually ran',
             'default and opt-in web jar smokes',
             'production jar dependency firewall'):
    marker = '      - name: ' + name + '\n        run: |\n'
    block = text.split(marker, 1)[1]
    lines = []
    for line in block.splitlines():
        if line and not line.startswith('          '):
            break
        lines.append(line[10:] if line else '')
    subprocess.run(['bash', '-e', '-o', 'pipefail', '-c', '\n'.join(lines)],
                   cwd='backend', check=True)
PY
```

Run this only after the full verify and inventory maintenance, not after focused IT selection. It executes repository assertions rather than substituting a weaker `java -jar` smoke. Preserve default bounded no-web boot, web servlet boot with **both** `/error` and custom error paths, no DB/verifier/cloud credential and process cleanup. Add unauthenticated401 probes for each exact new write route and 404 aliases/unsupported methods; preserve PA44 GET401 and existing endpoints. Bare `java -jar` alone is not evidence for authenticated lifecycle success.

Dependency firewall must preserve exact resolved-coordinate + packaged-JAR filename allowlists, legacy negative regex and adversarial probes; no new runtime coordinate/JAR or firewall relaxation. `npm run check:s3` must retain 49 operations (18/21/6/3/1), zero doc/A0 mapping differences, strict generated client and media-gateway lint; generated client stays ignored, no YAML change.

Hosted acceptance, later and only by authorized workflow events: require green `fast-java`, `fast-contracts` and offline helper; because runtime/migration/provisioning/CI files change, classifier must require **full-runtime**, not reuse doc-only evidence. Full-runtime must run all PostgreSQL16 ITs, exact XML checks, JAR smokes and firewall and produce current-attempt attestation; `full-evidence` must resolve exact tested SHA/runtime tree under unchanged PA48 provenance rules. Fast green or an old accepted tree does not replace this runtime-changing full run. This plan gate must not dispatch a workflow, push, create PR or contact hosted APIs.

## 9. Documentation and compatibility decisions

- `backend/README.md`: append a clearly current PA49 overlay for four routes, canonical draft/no-publisher semantics, V022 delta/rollback limits, unchanged issuance, exact final inventories and non-readiness. Do not rewrite historical PA0–PA48 evidence or claim past tests were run against V022.
- `docs/14`: narrowly document V022 published-publisher conditional nullability, never-published content replacement guard and four column UPDATE privileges, preserving the frozen V006 historical catalog/issuance meaning and existing machine-readable maps. Do not alter business values or existing grants retrospectively.
- `docs/15`: narrowly record PA49's implementation resolution of `R-A0-O20-PUBLISHER` by V022 in a current overlay. Preserve frozen operation/request/response/error/natural projection and historical “static-only” provenance; no wire contract or OpenAPI YAML edit. Re-run doc-map/contract validations. If validators require a wider contract change, stop rather than changing them opportunistically.
- `backend/ops/postgresql/pa25-runtime-identities.sql` + its runbook: history22/checksum and explicit unchanged450 graph plus role-wide entitlement +4 explanation; no credentials/provisioning redesign. Preserve latest seven-logins/twelve-edges/eight Operations SET edges and no owner role grants.
- CI/POM/helper updates are necessary exact-test enrollment and packaged-JAR coverage only. No new job, cache strategy, evidence bypass, timeout or dependency/toolchain upgrade. All older exact sets and provenance policy survive.
- `docs/12`, `docs/17`, root docs index, Control, review files, historical Gateflow artifacts, catalog/issuance source and canonical OpenAPI remain unchanged. A later implementation report must disclose real command results and residual owners, not amend historical acceptance.

## 10. Risks, open questions and destinations

| Classification | Risk / decision | Owner / destination |
| --- | --- | --- |
| Must resolve in slice | R-A0-O20-PUBLISHER plus draft-trigger/column-ACL blockers | Backend entitlement + Database/Security; V022, conditional published publisher check, independent upgrade/rollback/ACL evidence and docs14/15 overlay |
| Must resolve in slice | Existing V021 makes supplied “V021” proposal invalid | Backend/Controller; use exact baseline and V022; retain audit-access history/bytes |
| Must resolve in slice | Role-wide amplification on existing entitlement holders | Database/Security; exact +4 column oracle and trigger denial for published content; no owner/grant-option/role widening |
| Must resolve in slice | Current authority can change while waiting | Operations IAM/Backend; same-connection post-lock fresh authority read; no cached-role authorization |
| Must resolve in slice | Stale vs replay precedence, partial unique ordering, canonical equality | Backend entitlement; §4 golden vectors/state matrix, bounded races, no unconditional replay |
| Must resolve in slice | Audit's existing capability belongs to IAM, not entitlement | Backend/Security; same-connection role handoffs with witnesses; atomic failure injection; no unnecessary audit grant |
| Must resolve in slice | Exact history/resource/count guards have broad maintenance impact | Test/CI maintainer; exact §7 set, preserve historical target prefixes and all method identities, source=CI=POM=XML reconciliation |
| Accepted bounded design risk | Campaign serialization limits concurrent admin writes | Backend/Database; frozen owner lock, 250ms conflict budget, deterministic timeout tests; no new distributed workflow/performance claim |
| Accepted boundary risk | Valid session/current authority read is not a DB authorization lease against later employee revocation | IAM/Security; preserve current authoritative-read semantics, post-lock recheck, no unapproved cross-domain employee mutation locks |
| Deferred-with-owner, not a success substitute | Raw entitlement-role holders can bypass application caller checks within granted/trigger-bounded rights | Database/Security / existing trusted-application and provisioning deployment boundary; no credential/owner escalation claim |
| Deferred-with-owner | Noncanonical legacy unpublished placeholders have no new write-adoption/backfill flow | Entitlement/Data Integrity / separately confirmed cleanup work; PA44 reads retained, writes fail closed without destructive repair |
| Deferred-with-owner | Production scale contention, retention/audit growth, monitoring/runbook execution | Backend/Database/SRE/Operations / later deployment and operational validation; no values or live acceptance here |
| Deferred-with-owner | MFA/IdP, gateway body limits, real session issuer, cloud keys/credentials and production rollout | Security/Platform / existing docs17 Q rows and launch process; synthetic test identity is not real-provider acceptance |
| Gate custody issue, worked around read-only | Windows gitdir path in Linux worktree | Controller/Repository / use explicit read-only gitdir override; no configuration repair at plan gate |

No blocking product-value question remains: requests supply positive values and do not establish defaults. The minimal additive schema/privilege exception and existing V021 correction are material plan discoveries requiring Controller/plan-review consideration, **not** accepted decisions or authority to implement now. If review disallows nullable drafts or the +4 despite the proof, stop: the four frozen write goals cannot honestly be completed application-only. Do not substitute fake publishers, creator labels, owner-role escalation or a different endpoint contract.

## 11. Completion report contract and stop

A later slice report must provide: runtime/provider/model/tier as actually observable; task/slice/gate; exact input/output SHA and allowed-path diff; V001–V021 preservation and V022 checksum/DDL/ACL delta; goal-to-test/state-matrix mapping; all executed commands with exit/results/report paths; current source/CI/POM/XML arithmetic; real PostgreSQL race/authority/atomicity/42501/25006 evidence; JAR/firewall and fast/full hosted tested-SHA/runtime-tree attestation; docs decisions; findings fixed/open with residual owner/destination; unrun/blocked gates; explicit non-production/non-live status. Never label a skipped or not-executed command PASS. Any accepted material unfixed issue blocks completion, not merely a residual list.

This planning task stops after creating/verifying this file. No implementation, test suite, Maven build, Docker/PostgreSQL execution, contract generation, packaged-JAR smoke, firewall execution, hosted gate, review, commit/stage/push/PR/merge/approval/reviewer request/issue/comment or Control edit is performed. Only source reading, inventory measurement and artifact integrity/scope checks support this plan. Plan acceptance is not claimed.
