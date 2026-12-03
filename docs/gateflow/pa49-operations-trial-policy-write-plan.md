# PA49 Operations Trial-Policy Write Foundation — Plan

## 1. Custody, gate and decision

- Task: `pa49-trial-policy-write-plan-gpt-20261203-01`; authored 2026-12-03.
- Cumulative revision: plan fix 1, task `pa49-trial-policy-write-plan-fix1-gpt-20261203-01`, 2026-12-03; provider OpenAI / Codex CLI / GPT (serving model/tier not independently attested). Fix custody HEAD: `95cb2d619673321e441c6b860618d400dafa4e25`; the baseline below remains the original planning baseline, not the fix HEAD.
- Prior cumulative revision: plan fix 2, task `pa49-trial-policy-write-plan-fix2-gpt-20261203-01`, 2026-12-03; provider OpenAI / Codex CLI / GPT (serving model/tier not independently attested). Input HEAD: `d4d79bdfbe564257cfbd68d71785c7bfe73a4e93`; fix-1 custody and all earlier accepted dispositions remain historical evidence.
- Current cumulative revision: plan fix 3, task `pa49-trial-policy-write-plan-fix3-gpt-20261203-01`, 2026-12-03; provider OpenAI / Codex CLI / GPT (serving model/tier not independently attested). Read-only resolved input HEAD: `2b91afe5762e52c50ade4b7b337a3639828439c0`; fix-1/fix-2 and all prior dispositions remain historical evidence, subject to the repo-wide correction below.
- Gate: **plan only**. This is a proposal, not plan acceptance, review, implementation authorization, production readiness or live acceptance.
- Worktree: `/mnt/c/Users/Administrator/.codex/worktrees/pa49-next-work-unit/codex-call`.
- Branch: `codex/pa49-next-work-unit`.
- Exact baseline HEAD: `aac027804abe890d775af0da8c06b07ac1f4b607` (the supplied `aac02780`).
- Runtime: Codex CLI / GPT planning agent; Control requests GPT `gpt-6.1-sol` / high. That routing declaration is not independent attestation of the model/tier serving this session.
- Read the entire PA49 Active resume checkpoint, including the 2026-12-03 user confirmation, before choosing this design. The confirmation is binding.
- At this fix-3 gate only this cumulative plan and the new `docs/gateflow/pa49-operations-trial-policy-write-plan-fix-3.md` may change; fix-1/fix-2 remain byte-frozen. No source/test/migration/config/OpenAPI/README/Control/review edits or Git/remote mutations; no agents/reviewers are dispatched. Later implementation allowlists in §7 are not authority to edit those paths now.
- Local Git discovery: `.git` contains a Windows `D:/...` gitdir, which Linux Git cannot resolve directly. Read-only commands use `git --git-dir=/mnt/d/codex-call/.git/worktrees/codex-call30 --work-tree="$PWD" ...`; do not repair `.git` or Git configuration.

**Judgment:** propose **one behavioral slice**, “Trusted ADMIN trial-policy write lifecycle,” delivering all four operations with their shared campaign serialization and atomic facts. A schema-only slice is not independently useful; splitting controllers, persistence and tests would be mechanical. The strictly necessary database substep is isolated in §5, not disguised as a separate business capability.

**Important baseline correction:** this checkout already contains `V021__audit_access_event.sql`. It has 21 migrations, not 20. PA49 must preserve V001–V021 bytes, and any new migration must be **V022**, never a second V021. This does not authorize audit-read feature changes. V006/V020 alone cannot implement the confirmed draft behavior; §5 proves why. No business-scope blocker was found, but implementation must not proceed on the false premise that zero schema/column-privilege change is feasible.

**Binding fix inputs:** read the complete PA49 Control checkpoint and both accepted fail reviews, `docs/reviews/plan-review-20261203-152534.md` (A) and `docs/reviews/plan-review-20261203-155400.md` (B). Original plan SHA256: `7321d438e62787cd7fce2e99335ad873f2bb3c09c6e8ae36b3c60ed2f7609a4d`. On 2026-12-03 the user explicitly approved bounded V022: preserve V001–V021; publisher required only for published rows; named draft-shape check and replacement of the existing invoker guard; exactly four draft-content column UPDATE grants to the existing entitlement role; no owner escalation, grant option, new role, table-wide mutation or SECURITY DEFINER; application rollback retains V022, no automatic down migration. `PA49-PR-A-02` is closed/superseded by that confirmation, not by author self-approval. Technical necessity/minimality and this revised plan still require fresh A/B review; plan acceptance and implementation authorization are not claimed.

**Binding fix-2 inputs:** retain fix-1 and all eight original finding dispositions; amend only accepted `PA49-RR-A-01`, `PA49-RR-A-02` and `PA49-RR-B-01` from `docs/reviews/plan-review-20261203-164916.md` and `docs/reviews/plan-review-20261203-165359.md`, as adjudicated in Control. Input cumulative-plan SHA256: `eafb8fe4c4c893c2b54f059ee55a367bccbe9cea2a72415e9614b37fe4e86b07`. The original A review's assertion that entitlement runtime can append Outbox is superseded by Controller's V001/V006 source verification, not permission for another grant. V022's confirmed scope is unchanged.

**Binding fix-3 inputs:** accepted high `PA49-RR2-A-01` in `docs/reviews/plan-review-20261203-183054.md`, Control's repo-wide disposition, and the companion `docs/reviews/plan-review-20261203-183158.md`. Input cumulative-plan SHA256 is `d2428d0dcc87c515455c32bfb8ac09662fe4f83560e6e88adeb73ae5ee743bc4` (actual local bytes, not the earlier review checkpoint's digest). Extend docs14/docs15 prefix/suffix treatment to every actual current-file digest oracle in §§7.4–7.5; correct nonexistent docs ownership; preserve all historical constants, README/runbook evidence, V022 scope, earlier role/recovery closures and inventory allocations. This is a plan-level correction, not independent finding acceptance or implementation proof.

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
| V001 audit/Outbox grants, V004 platform grants, V006 owner Outbox grant; V014–V020 ACL/history/owner inventories; V021 access-event migration | Existing `operations_iam_role` has both audit append capability and platform schema USAGE/Outbox EXECUTE; `entitlement_metering_role` lacks Outbox EXECUTE. V006 grants platform/Outbox capability to `entitlement_metering_owner` only, never the runtime role. LO can SET both runtime roles. Use IAM for both appends on the same connection; no new audit grant, Outbox grant, owner assumption, role edge or SECURITY DEFINER command function. V014–V020 do not remove the V006 draft blockers. V021 is unrelated and must stay immutable. |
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

**Wire adjudication (`PA49-PR-B-02`):** canonical `api/openapi/onecall-v1.openapi.yaml`, `TrialPolicyDraftCreateRequest`, is the frozen wire authority. It requires only `versionNo,grantedSeconds,validDays` and forbids additional properties. docs15 §3's claim that request `enabled` is required false is contradictory prose, not a second accepted input. Server output/state still forces false. The later bounded docs15 current overlay must explicitly supersede that input sentence, distinguish request from response, and link these vectors; no opportunistic OpenAPI edit. Accept `{"versionNo":1,"grantedSeconds":60,"validDays":1}` (201 absent / 200 identical). Reject adding `enabled:false`, `enabled:true`, `enabled:null`, or any other enabled token with 422, just like publisher/publishedAt; omission of enabled is required for acceptance, not missing-required 422. Missing any of the three actual required fields is 422. Binder, web and independent YAML required/property-set assertions must agree. If direct evidence contradicts the YAML shape, stop for Controller re-confirmation; do not accept both contracts or amend YAML.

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
- Add named `ck_trial_policy_published_publisher` requiring `published_at IS NULL OR published_by_employee_id IS NOT NULL`, fully validated (V021 publisher NOT NULL proves this for every predecessor row). Retain employee FK. Do not force/backfill a creator/publisher or touch existing rows.
- Add named `ck_trial_policy_draft_shape CHECK (NOT enabled OR published_at IS NOT NULL) NOT VALID`. PostgreSQL enforces it on every new INSERT and UPDATE, including owner probes; NOT VALID exempts only existing rows from the initial scan. This is intentional legacy compatibility, not a claim that every historical row is canonical. Keep `convalidated=false` in the exact V022 schema oracle; no automatic VALIDATE or cleanup is included. §5.4 proves why a globally validated check is unsafe on known repository evidence. An enabled/unpublished INSERT, including omission of enabled with its retained true default, fails 23514 naming this constraint.
- `CREATE OR REPLACE` the existing `entitlement_metering.guard_trial_policy_version()` with same owner, SECURITY INVOKER, exact `search_path=entitlement_metering, pg_temp`, same function identity, PUBLIC revoke and trigger binding. No new routine/trigger.
- Guard always rejects DELETE and id/campaign/version changes. Published content/S/H/publisher/publishedAt stay frozen exactly. Preserve valid existing published enable/revision control behavior; do not silently widen to content edits or implement re-publication.
- For OLD unpublished → NEW unpublished, allow only canonical draft shape (old/new enabled false, publisher null, publishedAt null), content/S/H changes and exact revision +1; immutable identity retained. Malformed/legacy placeholder drafts are not silently normalized.
- For OLD unpublished → NEW published, content/S/H and identity unchanged; require nonnull actual publisher, enabled true, exact revision +1 and nonnull publishedAt in **one** UPDATE. No pre-publication publisher UPDATE.
- Grant only non-grantable `UPDATE(granted_seconds,valid_days,snapshot,snapshot_sha256)` to existing `entitlement_metering_role`, grantor entitlement owner. Retain all prior exact ACLs; no table UPDATE/DELETE/TRUNCATE, no grant option, no audit/Outbox grant, no new roles/edges/login/owner membership/DB ownership/default ACLs.
- RESET ROLE. Explicit decision: retain `enabled DEFAULT true` for historical DDL compatibility; it is acceptable only with the enforced named draft-shape check. An omitted enabled on an unpublished INSERT is rejected, never a defaulted draft. Application INSERT explicitly writes false. No default-changing DDL, draft defaults, quotas, policy rows or non-trial objects.

This is four additive column-UPDATE tuples on an existing shared-context target, **not** four monitored PA25 tuples: its current nine-role 450 oracle remains 450; customer stays 92. Seven logins/twelve memberships/eight Operations SET edges remain exact. Add independent entitlement-role before/after ACL evidence for the +4 and role-wide amplification; do not smuggle entitlement into the monitored universe or claim all existing roles are unchanged. No new audit privilege is needed: §6 uses existing IAM audit capability on the same connection.

PA25 provisioning currently requires exact history21. Update only its history22 prerequisite and V022 filename/description/checksum pin; retain graph/provenance/password/OID/object-right oracles and all 450 tuples. Capture actual Flyway checksum and canonical-LF/raw-line-ending evidence from implementation, not guessed numbers here. Existing V001–V021 bytes/checksums remain frozen.

Legacy rows with unpublished placeholder publishers remain readable (important for PA44). The new published-publisher check is compatible with them, but PA49 never creates/adopts such a placeholder as a canonical draft. No cleanup/backfill/destructive normalization. SQL grants are role-wide: other legitimate holders of entitlement role gain these four draft-edit permissions, bounded by the revised guard; this amplification must be explicitly tested/reviewed, not represented as per-endpoint DB authorization.

### 5.3 Failure and rollback

Flyway applies the complete DDL/grant delta atomically. Test upgrade from exact V021 and fresh V001–V022; inject failure after DDL/before grant to prove unchanged schema/function/ACL/history. Preserve owners/security/search_path and unchanged issue_first_trial definition. Drift or incompatible published rows fail migration; never repair by inventing data.

No automatic down migration or modification of historical migrations. An in-transaction failed upgrade rolls back fully. After successful use, rollback means application rollback with V022 retained (old reads/issuance remain compatible). Restoring NOT NULL/old guard and revoking +4 is only a separately approved owner-maintenance operation after proving no null-publisher drafts and no consumer; otherwise unsafe. Document that limitation, not a promised lossless down migration.

### 5.4 Legacy proof and INSERT invariant (`PA49-PR-A-04`)

Source evidence is not clean-data evidence: V006 allows enabled/unpublished inserts and defaults enabled true. `OperationsTrialPolicyReadFixture.seedProjectionClasses()` explicitly seeds `policy(4,true,null)` with a placeholder publisher; `OperationsTrialPoliciesReadIT` asserts its enabled=true/null projection. Thus a validated global CHECK would break a deliberately supported legacy shape. Disabled unpublished placeholder rows also exist. No production row census was executed at this gate and none is invented.

Before implementation's upgrade acceptance, capture a deterministic V021 census grouped by `(enabled,published_at IS NULL,published_by_employee_id IS NULL)` with counts and sorted synthetic IDs, plus exact row/snapshot hashes. Exercise empty, canonical published enabled/disabled, disabled unpublished placeholder, and enabled unpublished placeholder fixtures. V021 cannot contain null publishers. Upgrade all to V022 without row changes; both placeholder forms remain byte-identical/readable. Re-run the census, inspect `pg_constraint` expression/name/convalidated, and assert unchanged issue_first_trial selection excludes all unpublished rows. Deployment/Data Integrity owns the equivalent real-data census at a later operational gate, not this plan task.

V022's NOT VALID check rejects all *new* pseudo-drafts and any update leaving one enabled/unpublished. Legacy pseudo-drafts remain read-only for PA49: create natural-key collision → 409 `TRIAL_POLICY_DRAFT_CONFLICT`; replace → same draft conflict before equality/replay; publish → 409 `TRIAL_POLICY_PUBLICATION_CONFLICT` before expectation/replay; disable unpublished → that publication conflict. No adoption, publisher clearing, normalization, audit or Outbox. Corrupt snapshot/hash beyond a recognized legacy shape → 503 as §4.3. Existing published shapes still use the original state precedence. Test raw INSERT explicit true, omitted enabled, both null/non-null publisher → 23514; false/null/null canonical insert succeeds, false/null/placeholder remains representable but not writable via PA49; published/null publisher → 23514, bad employee FK → 23503. Raw UPDATE of an existing pseudo-draft must either fail the check or the stricter guard, never repair it.

Preserve PA44's four-shape oracle and method identities. The two existing read IT scenarios using `seedProjectionClasses` must use an isolated fixture lifecycle: start target021, seed exact legacy rows/employee before upgrade, migrate to022, provision history22, then boot the same servlet and make the existing assertions. Do not insert pseudo-drafts after V022, temporarily remove/disable constraints, delete the version4 assertion, or run latest read evidence solely against V021. Other PA44 scenarios continue on latest22. Test fixture lifecycle changes are specifically allowed in §7.4; the new schema IT independently repeats preseed→upgrade→read and verifies new INSERT rejection. NOT VALID legacy retention is an explicit Data Integrity residual; later validation/cleanup needs separate approval.

## 6. Transaction, locks, authority, facts and recovery

### 6.1 Ordering and authority

1. Authenticate exact employee audience through existing security layer; never accept a caller employee or publisher from request fields/headers. Controller checks current-session role as sibling writes, but **does not rely on cached role for mutation authority**.
2. Begin shared REQUIRES_NEW READ_COMMITTED write transaction. Require enlisted same connection, autoCommit=false, write mode, actual transaction and login=current_user at entry. Set/assert 2s statement, 250ms lock, 5s idle-in-transaction budgets, five-second overall transaction timeout.
3. Obtain TransactionWitness(login,backendPid,transactionId). IAM authority port SET LOCAL ROLE operations_iam_role and reads employee current role/status/revision. Missing/unavailable/malformed identity fails closed using existing authority failure mapping (503 at owner seam); valid non-ACTIVE/non-ADMIN is 403. Unauthenticated/expired/untrusted session is 401 at boundary. No employee table SQL in entitlement repository.
4. Repository asserts same connection/witness, SET LOCAL ROLE entitlement_metering_role. Acquire exactly `pg_advisory_xact_lock(hashtextextended('entitlement_metering.trial_policy:FIRST-TRIAL',0))` for **all four** commands, including create/replace. Natural-key absence therefore serializes with publication without a new key namespace. No administrator-mutation, subject, task or reservation advisory key.
5. After obtaining the campaign lock, repository `returnToLogin(witness)` executes `SET LOCAL ROLE NONE` and asserts current_user=session_user=witness.login. Only then call the existing IAM authority port with the same witness: its entry requires login; it enters `operations_iam_role`, reads current employee role/status/revision, asserts that role, and returns still in IAM role. Validate ACTIVE ADMIN again; repository `entitlementRole(witness)` then executes `SET LOCAL ROLE entitlement_metering_role` and asserts it before rereading owner state. Exact sequence is entitlement lock → login → IAM read → entitlement reread, never authority.read from entitlement context. At every entry/exit assert identical enlisted physical connection, backend PID, transaction ID, session login, READ_COMMITTED, autoCommit=false and transaction_read_only=off. Any failure marks rollback-only and returns 503; no alternate connection or fallback authority. Demotion/disable committed during waiting yields 403 and zero effects. Do not take employee mutation locks or promise an authority lease against revocation after this fresh read.
6. Lock affected owner rows only, deterministic ascending UUID when two rows are involved, after the campaign lock. Read expected state under lock, validate invariants/overflow; single DB `clock_timestamp()` decision time at microsecond precision. Check failures before writing.
7. Apply state transition in §4.3. Publish old retirement precedes candidate enablement because partial unique is immediate. Conditional UPDATE count must equal one; zero never silently succeeds. No grant/issuance/reservation/order/catalog write or IVR lock.
8. After entitlement DML, execute `SET LOCAL ROLE operations_iam_role` on the same enlisted connection; assert the unchanged witness and IAM role before each `audit.append_fact` and `platform.outbox_append` (§6.2). Both append capabilities already belong to IAM; never call Outbox under entitlement runtime or assume an owner. If more owner reads/DML are needed, explicitly re-enter `entitlement_metering_role` and assert the same witness before them, then re-enter IAM for any remaining facts. Finally restore `SET LOCAL ROLE NONE`, verify login/witness, clear ThreadLocal on all exits and afterCompletion; guarded pool must be clean. Every handoff preserves physical connection/backend PID/transaction ID/session login/settings from step 5. A restore/commit/witness failure aborts, never returns a successful response; no second transaction or connection for facts.

No broad row-lock privilege on employee or foreign tables. Existing V006 issue_first_trial keeps the sole authoritative policy selection: disabling before that read is seen; disabling after selection does not revoke selected grants; replay/already-granted bypass new policy selection. No “safety” second enabled check is introduced.

Executable authority evidence (`PA49-PR-A-03`): a second real PostgreSQL connection holds the exact campaign advisory lock; start the servlet write and observe its waiting PID/pg_locks. Commit employee demotion/disable using authorized test setup while the first write is waiting, then release within 250ms. Capture the complete ordered role/witness trace and require the second IAM read sees the new revision, returns 403 with no policy/audit/Outbox effects. Pair with an unchanged-ADMIN waiter that completes successfully (not systematic 503), and a >250ms timeout case. Use latches/observed lock state, not sleep-only or mock-port evidence. Recovery in §6.3 repeats this sequence on its own fresh witness.

### 6.2 Audit and Outbox identities

Use audit.append_fact (not direct INSERT) and platform.outbox_append under **operations_iam_role**, same connection/tx/witness after entitlement DML. Remain in IAM for both append calls; return to entitlement role only for owner work and finally to login as §6.1 requires. Create/replace append audit only; publish with retirement appends both retirement and candidate fact pairs under IAM. No-op/replay/recovery enters no append phase. Audit actor `EMPLOYEE`/trusted employee UUID, object `TRIAL_POLICY`/policy UUID, reason `ACTION_DERIVED`, actual trace UUID. Actions exactly `TRIAL_POLICY_CREATE`, `TRIAL_POLICY_REPLACE`, `TRIAL_POLICY_PUBLISH`, `TRIAL_POLICY_DISABLE` (docs17). Persisted snapshots are the closed audit-only schema below, not the public `RedactedAuditSnapshot`; no arbitrary maps/whole policy snapshot. Publisher identity is restricted stored audit metadata and the publication row, never a public snapshot field.

**Exact stored JSON (`PA49-PR-B-03`).** Define A(row) with exactly these keys in canonical lexical order: `campaignKey,enabled,grantedSeconds,policyVersionId,publishedAt,publishedByEmployeeId,revision,snapshotSha256,status,validDays,versionNo`. Values: campaignKey=`FIRST-TRIAL`; booleans are JSON booleans; integers are positive decimal JSON integers; policyVersionId/publishedByEmployeeId are lowercase canonical UUID strings (publisher null for canonical draft); snapshotSha256 is H, exactly 64 lowercase hex; publishedAt is explicit null for draft, otherwise UTC RFC3339 with exactly six fractional digits and Z, from the stored microsecond instant. status is derived: `DRAFT` for never-published canonical false/null/null, `PUBLISHED_ENABLED` for true/non-null/non-null, `PUBLISHED_DISABLED` for false/non-null/non-null. No member is omitted; no other null value is allowed. Legacy noncanonical rows cannot be passed to A or written by this command.

| Actual transition | before_snapshot | after_snapshot | Audit action |
| --- | --- | --- | --- |
| Create absent → canonical revision1 draft | SQL NULL, not JSON null/empty object | A(inserted draft) | TRIAL_POLICY_CREATE |
| Replace draft r → r+1 | A(exact locked preimage) | A(updated draft), new content/H/revision only | TRIAL_POLICY_REPLACE |
| Publish candidate r → r+1 | A(locked draft) | A(published candidate), true/time/authenticated publisher/revision/status changed, content/H fixed | TRIAL_POLICY_PUBLISH |
| Automatic retirement of prior enabled version q → q+1 | A(prior enabled row) | A(disabled prior row), only enabled/revision/status changed | TRIAL_POLICY_DISABLE |
| Standalone disable q → q+1 | A(enabled row) | A(disabled row), same rule as retirement | TRIAL_POLICY_DISABLE |

Canonical input bytes are UTF-8 RFC8785-compatible sorted keys, no BOM/whitespace/newline, JSON escaping, exact integers, explicit nulls, no floating-point conversion. JSONB may reorder physical storage: append/read-back compares parsed closed key/value sets and re-canonicalized bytes, never PostgreSQL's incidental text order. H remains SHA256(S) from §4.3, not SHA256(A). Golden tests independently compute SHA256(canonical A) for evidence; there is **no new persisted audit hash field/column**, self-hash, request identity table or routine. Fix synthetic row UUID `00000000-0000-0000-0000-000000000001`, publisher `00000000-0000-0000-0000-000000000002`, time `2026-12-03T00:00:00.123456Z`, version1/seconds60/days1 and r=1,2,3 as independent transition vectors. Pin S/H, every A byte string and its evidence digest, and exact before/after differences for all five rows above, including SQL NULL vs JSON null.

Public read-back through the unchanged audit API must produce beforeSnapshot=null for create, otherwise exactly `{"status":<derived status>,"revision":<r>}`; every nonnull afterSnapshot has exactly status/revision. `reasonCode` is absent inside snapshots (not null); outer fact reasonCode remains ACTION_DERIVED. The existing reader strips all other stored keys and omits null optional snapshot fields. Assert the actual HTTP JSON and parsed DB snapshots, not merely mapper mocks, for create, replace, candidate publish, retirement and standalone disable; public publisher/identity/hash/content never leak via snapshots. Forbidden persisted and public snapshot keys include bearer/token/session/credentials/HMAC/login/phone/IP/provider/rawBody/rawSnapshot/traceId/createdAt/arbitrary metadata; public snapshots additionally forbid all A fields except status/revision. Actor/trace/object envelope metadata stays in its prescribed columns, not copied into A. No audit-reader production edit is needed. Replay/no-op/failure/reconciliation appends zero facts and leaves exact A bytes unchanged.

Action-derived audit request IDs (implementation-local deterministic identity, patterned on accepted catalog draft): `trial_policy_version:<uuid>:draft:create:1`, `trial_policy_version:<uuid>:draft:replace:<toRevision>`, `trial_policy_version:<uuid>:published`, `trial_policy_version:<uuid>:disabled`. No request trace or request arrival time in action identity. Distinguish actual revision transitions; retry cannot create another CREATE/REPLACE audit. A no-op/replay emits **nothing**, not a misleading new actor fact. Persist the actual publishing employee only in the successful candidate publication UPDATE; another ADMIN may publish a draft created by a different ADMIN.

Outbox uses platform.outbox_append under `operations_iam_role` (existing V001 schema USAGE and EXECUTE), never `entitlement_metering_role`, source domain `OPERATIONS`, aggregate type `TRIAL_POLICY_VERSION`, aggregate id policy UUID. The source/aggregate identity does not require entitlement runtime privileges or a new V022 grant. Exact docs14 identities:

- `trial_policy_version:<uuid>:published`, type `TRIAL_POLICY_PUBLISHED`.
- `trial_policy_version:<uuid>:disabled`, type `TRIAL_POLICY_DISABLED`.
- Redacted payload exactly `trialPolicyVersionId,campaignKey,versionNo,grantedSeconds,validDays,enabled,publishedAt,snapshotSha256`; SHA-256 canonical redacted payload, no publisher/trace/createdAt/raw snapshot. Key name is **trialPolicyVersionId**, not response policyVersionId.
- Create/replace require audit only, **no draft Outbox** (frozen operation A0 mapping excludes it).
- Standalone disable produces one DISABLE audit + one disabled Outbox. Publication with no prior current produces one PUBLISH audit + published Outbox. Publication with prior current also records its actual disable: one DISABLE audit and disabled Outbox for old version plus candidate PUBLISH audit/Outbox. Old disabled payload retains old publishedAt/content/hash; candidate payload uses new decision time and true. No second disable fact when already false.

No history reactivation means a published/disabled key is terminal per version. A later explicit disable of an automatically retired version replays state without adding another disabled fact. Different content under an existing identity must fail/rollback, never silently accept a misleading fact. Both append routines' failures roll back old retirement, candidate update, audit and Outbox together. V001 audit.append_fact always appends and has **no request_id uniqueness/dedupe guarantee**. Deterministic audit IDs are labels, not a magic dedupe facility: campaign serialization, conditional owner transition, atomic commit, and zero append on all no-write paths provide dedupe. Existing Outbox uniqueness is supplementary, not permission to call append again during recovery. Tests inspect exact per-action counts and IDs, not only distinct IDs.

### 6.3 Stable errors and bounded recovery

Map 55P02/55P03 to operation-family 409 conflict (`TRIAL_POLICY_DRAFT_CONFLICT` or `TRIAL_POLICY_PUBLICATION_CONFLICT`), as accepted catalog commands; a genuine bounded lock timeout is not a successful serialization wait. If waiter obtains lock within budget, state table decides 200/409. Test both real waiting paths.

23505/40001: discard the rolled-back original transaction; use at most one fresh read-only-in-effects reconciliation below. A connection loss or exception during/after commit is **ambiguous**, not proof of rollback; quarantine/close the original pooled connection (never reuse an aborted/unknown connection). Never resend DML, audit or Outbox after any ambiguous outcome. A known rollback before commit can return 503 directly except the two classified SQLSTATEs. 57014/authority/provider/role-restore failures ordinarily return 503; a role-restore failure never becomes success through recovery. Unexpected internal faults →500. Constraint P0001/check failures are sanitized. Test genuine SQLSTATE causes separately from callback throws.

**Bound and authority (`PA49-PR-B-01`):** retain only immutable parsed command, trusted caller, and any in-memory locked preimage/intended transition; this is not a durable idempotency store. There is one recovery attempt and no backoff loop, within a separate maximum five-second recovery transaction, so owner execution has at most 5s original + 5s recovery (transport overhead excluded). Recovery uses the shared qualified transaction template, fresh enlisted connection/witness, same login/IAM pre-read, entitlement campaign lock, login reset/IAM post-lock authority read/entitlement re-entry from §6.1, and the same 2s statement/250ms lock/5s idle limits. It is a write-context transaction solely to allow role/lock acquisition, but executes SELECT/lock/SET only, zero business DML or append calls. No new grants (not even audit SELECT), pool, owner role or idempotency header. Untrusted/expired session still maps 401; current non-ACTIVE/non-ADMIN →403; unavailable authority/witness/unknown backend/timeout →503. A recovery lock timeout is 503 because commit outcome remains unresolved, not an ordinary first-attempt 409. Acquiring the same xact lock proves the prior writer released it; uncertain lock/transaction termination is 503. No successful body is sent until this transaction finishes cleanly.

Evaluate the *original unchanged request* against the locked committed state, with the original state-machine precedence. Recovery proves a permissible **current-state replay**, not that this caller caused the transition; do not return a remembered pre-commit response or synthetic 201. Another ADMIN reaching the identical immediate replace state is acceptable state-conditional replay (no attribution claim); older-by-many is not. Missing/inconsistent evidence that would require a mutation is 503, never an implicit retry. Exact results:

| Original command | Observed locked state in recovery | Result, always zero new facts |
| --- | --- | --- |
| Create | Natural key canonical never-published draft with equal P, regardless of creator/caller | 200 current TrialPolicyDraft, never 201 |
| Create | Present with different P, noncanonical legacy draft, or ever-published | 409 TRIAL_POLICY_DRAFT_CONFLICT |
| Create | Absent | 503 SERVICE_UNAVAILABLE; do not insert |
| Replace | Absent / previously published / recognized legacy pseudo-draft | 404 NOT_FOUND / 409 TRIAL_POLICY_DRAFT_CONFLICT / same draft conflict |
| Replace | Canonical draft equal P and revision=expected or expected+1 (wide arithmetic) | 200 current TrialPolicyDraft |
| Replace | Other revision mismatch, including >expected+1 even if equal P | 409 TRIAL_POLICY_DRAFT_STALE_VIEW |
| Replace | revision=expected but unequal P | 503, since completing would require UPDATE |
| Publish | Absent / published disabled / recognized legacy pseudo-draft | 404 NOT_FOUND / 409 TRIAL_POLICY_PUBLICATION_CONFLICT / same publication conflict |
| Publish | Current-enabled ID or candidate revision differs from original expectation | 409 TRIAL_POLICY_STALE_VIEW, **including this request's successfully committed publication** |
| Publish | Already enabled/published candidate and original expectations match current ID/revision | 200 current TrialPolicyState (existing no-op request) |
| Publish | Still valid never-published candidate with matching expectations | 503; do not retire/publish |
| Disable | Absent / unpublished (including legacy) | 404 NOT_FOUND / 409 TRIAL_POLICY_PUBLICATION_CONFLICT |
| Disable | Published revision differs from original expectation | 409 TRIAL_POLICY_STALE_VIEW, **including this request's committed disable** |
| Disable | Published false and matching original revision | 200 current TrialPolicyState (existing no-op request) |
| Disable | Published true and matching original revision | 503; do not disable |

Integrity corruption in any row needed for the decision overrides replay with 503, as §4.3; no repair. A later state change may legitimately turn an uncertain create/replace into conflict/stale or publish into disabled conflict. This is frozen state-conditional semantics, not request-ID success recovery. Client refresh and a new explicit expected-state command is distinct from server resend and may be necessary after 409/503; no automatic mutation retry is promised.

Failure-injection/golden matrix is mandatory for **each** create, replace, publish (none/prior retirement), disable and no-op: (a) rollback before commit + dropped connection: absent/unchanged would-write state →503, zero facts; (b) actual server commit then swallow commit acknowledgement using a JDBC wrapper that delegates COMMIT before throwing: create200, changed replace200 at expected+1, publish409 stale, disable409 stale, with original success facts exactly once; (c) drop response after verified commit gives identical reissued-request precedence; (d) competing subsequent content/revision/publish/retirement → table outcomes; (e) recovery authority revocation, lock timeout, corrupted state, backend/witness/restore failure → safe 401/403/503 as above. Pair with no-op replace/publish/disable200 and changed create409. Capture state/audit/Outbox/grant pre/post inventories independently through test-admin observation after recovery (not a new runtime read privilege); assert zero recovery INSERT/UPDATE/DELETE/append invocations and original fact counts: create1/0, replace1/0, publish1/1 or2/2, disable1/1, replay0/0 (audit/Outbox). Golden vectors pin status, code, exact body/nulls, revision/current-enabled and fact identities/snapshots/payload hashes. Compare pooled next request cleanliness and ensure no unknown-outcome connection is reused. Mock commit exceptions without a real committed PostgreSQL transaction are insufficient.

## 7. Numbered behavioral slice and exact ownership

### Slice 1 — Trusted ADMIN trial-policy write lifecycle

Depends on confirmed goal and subsequent accepted plan only. One implementer owns the entire slice; no parallel file ownership or reviewer dispatch is authorized here. Sequence within the slice: V022/compatibility evidence → trusted draft create/replace → serialized publish/disable/facts → web/architecture/regression/inventory/docs closure. No schema-only release or intermediate production capability claim.

**Independent milestone M1 — schema/ACL acceptance (`PA49-PR-A-05`):** before behavioral acceptance, the same implementation owner delivers a separately identifiable evidence package: exact V001–V021 hashes, V022 checksum/DDL diff, fresh22 and target021→022 upgrade (including §5.4 legacy census), named-check validation states, invoker guard/owner/search_path/trigger/issue_first_trial preservation, exact entitlement +4 grantor/non-grantable column tuples, unchanged monitored450/customer92/seven-login/twelve-edge/eight-SET oracles, role-wide amplification denials, transactional failed-upgrade rollback, and application-rollback-with-V022-retained limits. `PostgresContainerIT`, `OperationsTrialPolicyDraftSchemaIT` and relevant provisioning/ACL probes provide independent PostgreSQL evidence, not web mocks. Controller must record explicit M1 disposition against the tested SHA/evidence before accepting M2 behavior; failure blocks M2 acceptance and any release. Implementation may build dependent behavior within the same owned slice, but neither passing behavior tests nor a single aggregate green substitutes for M1. The later dispatch must assign evidence/report custody; this plan gate writes no approval record. M1 is not plan acceptance, a schema-only production capability, deployment approval, separate implementation owner, or automatic down-migration promise. M2 is the complete four-write lifecycle plus all later validation gates.

M1's independent ACL oracle also records unchanged effective IAM platform USAGE/audit append/Outbox EXECUTE and absent entitlement-runtime Outbox EXECUTE before and after V022, alongside the sole +4 column delta. §8.2's temporary IAM revocation probes belong to isolated test fixtures, not V022 or the production provisioning delta (`PA49-RR-B-01`).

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
backend/src/main/java/com/onecall/core/customer_iam/internal/web/CustomerBoundaryFilter.java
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

Repo-wide docs14/docs15 oracle enrollment within this same set: `EvidenceRoleIvrAssociationAclBoundaryTests`, `CustomerSubjectActivationBoundaryTests`, `CustomerSubjectClaimBoundaryTests`, `OperationsActivationReadBoundaryTests`, `OperationsLifecycleBoundaryTests`, `OperationsActivationReadsIT`, `OperationsIvrSessionReadsIT`, and `OperationsIvrSessionReadBoundaryTests`. All eight must apply the exact prefix/suffix protocol in §7.5.1, including both historical and current verification paths in the two IVR classes. No new helper file or test identity is authorized: use local helpers or reuse a helper within these already enrolled paths without weakening independent expected constants. This list follows repo-wide path/digest/read-call searches, not just EvidenceRole; any further actual consumer discovered during implementation invokes the existing stop rule.

```text
backend/src/test/java/com/onecall/archtests/architecture/OperationsCatalogDraftBoundaryTests.java
backend/src/test/java/com/onecall/archtests/architecture/OperationsCatalogVersionBoundaryTests.java
backend/src/test/java/com/onecall/archtests/architecture/CustomerOrderCreationBoundaryTests.java
backend/src/test/java/com/onecall/archtests/architecture/CustomerOrderReadBoundaryTests.java
backend/src/test/java/com/onecall/archtests/architecture/CustomerCatalogOfferReadAclBoundaryTests.java
backend/src/test/java/com/onecall/archtests/architecture/OperationsTrialPolicyReadBoundaryTests.java
backend/src/test/java/com/onecall/archtests/architecture/EvidenceRoleIvrAssociationAclBoundaryTests.java
backend/src/test/java/com/onecall/archtests/architecture/CustomerEvidenceBoundaryTests.java
backend/src/test/java/com/onecall/archtests/architecture/OperationsAuditReadBoundaryTests.java
backend/src/test/java/com/onecall/archtests/architecture/CustomerBusinessNumberBoundaryTests.java
backend/src/test/java/com/onecall/archtests/architecture/CustomerCatalogOfferBoundaryTests.java
backend/src/test/java/com/onecall/archtests/architecture/CustomerSubjectClaimBoundaryTests.java
backend/src/test/java/com/onecall/archtests/architecture/CustomerSubjectActivationBoundaryTests.java
backend/src/test/java/com/onecall/archtests/architecture/CustomerSubjectDetailBoundaryTests.java
backend/src/test/java/com/onecall/archtests/architecture/OperationsLifecycleBoundaryTests.java
backend/src/test/java/com/onecall/archtests/architecture/OperationsActivationReadBoundaryTests.java
backend/src/test/java/com/onecall/archtests/architecture/OperationsIvrSessionReadBoundaryTests.java
backend/src/test/java/com/onecall/archtests/architecture/OperationsOrderReadBoundaryTests.java
backend/src/test/java/com/onecall/archtests/architecture/OperationsSubjectReadBoundaryTests.java
backend/src/test/java/com/onecall/archtests/container/OperationsTrialPolicyReadFixture.java
backend/src/test/java/com/onecall/archtests/container/OperationsTrialPoliciesReadIT.java
backend/src/test/java/com/onecall/archtests/container/OperationsTrialPolicyReadRoleLeastPrivilegeIT.java
backend/src/test/java/com/onecall/archtests/container/CustomerBusinessNumbersFixture.java
backend/src/test/java/com/onecall/archtests/container/EvidenceRoleIvrAssociationAclIT.java
backend/src/test/java/com/onecall/archtests/container/CustomerSubjectActivationFixture.java
backend/src/test/java/com/onecall/archtests/container/CustomerSubjectActivationsIT.java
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

#### 7.5 Exact-guard audit and reconciliation ledger (`PA49-PR-A-01`)

The fix audited repository-wide `V021__`, history/count/CRC/hash/manifest pins, Files.walk/list scans, README/runbook markers, dependency and route assertions, CI method dictionaries and POM IT includes. This is a measured affected set, not blanket permission to edit every search hit. §7.3/§7.4 are the union of exact later-implementation paths; every old test method remains. Additional architecture entries above have these narrowly bounded reasons:

| Guard family / exact classes (all under §7.4 architecture prefix) | Required reconciliation; invariant retained |
| --- | --- |
| OperationsTrialPolicyReadBoundaryTests | Keep eight read PRODUCTION paths and their no-write scans exact. Split whole-name discovery into those eight plus precisely the three new matching filenames: OperationsTrialPolicyCommand, OperationsTrialPolicyWriteController, DefaultOperationsTrialPolicyCommand (TrialPolicyWriteConfiguration does not match that name pattern). Do not put command files through the read-only token oracle. Resource24→25; replace GET-only admission assertion with exact unchanged GET plus four authorized writes in both filters; preserve ERROR branch baseline bytes and read DTO/cursor assertions. |
| OperationsAuditReadBoundaryTests | Independent resource24→25 (additional guard discovered by this fix); audit source/closed public projection/GET/error semantics and module-edge count15 unchanged. |
| EvidenceRoleIvrAssociationAclBoundaryTests | Current PA25 history21→22 and exact resource list +V022. Explicitly reconcile its FROZEN docs14/docs15 entries and v001ThroughV017AndPublicContractsRemainByteFrozen: hash the raw/LF prefix before the unique PA49 separator against the existing historical full-file raw/LF digests, retaining both constants and tamper proof; separately pin the complete current overlay digest, not a replacement historical digest. currentSecurityAndRunbookBoundariesAgreeWithoutRewritingHistory retains the pre-marker **21**/**450** (and **20**/**449**/**92**) assertions and adds a separate PA49 **22**/**450** overlay assertion. Keep HISTORY17, V018 checksum, historical410/290/288 and latest450 independent oracles; never change them to454. Whole source/resource fingerprint is latest inventory, not proof that new Java did not exist at V017. Retain baseline379/hash as a separately pinned baseline projection and add exact latest projection. Preserve PA36 historical-body hashes, marker cardinalities and exactly four documented Java consumers. |
| CustomerEvidenceBoundaryTests, CustomerBusinessNumberBoundaryTests | Current PA25 history literal/array21→22, pin V022 checksum independently. Retain V017/V015 original checksums, rows and exact ACL customer92/evidence18/other219/latest450. Neither owns a docs14/docs15 full-file oracle; do not attribute docs-prefix work to these files. |
| CustomerSubjectClaimBoundaryTests, CustomerSubjectActivationBoundaryTests, OperationsActivationReadBoundaryTests, OperationsLifecycleBoundaryTests | Enumerated latest migration names/count +V022→22. Preserve older FROZEN digest constants, but apply each docs14/docs15 raw/LF pair to exact bytes before the unique PA49 marker, not the augmented whole file; pin/test the complete suffix separately under §7.5.1. Retain historical plan prefixes and all negative tamper vectors; extend marker/prefix/suffix failures within existing methods. No historical contract or domain expectation change. |
| CustomerCatalogOfferBoundaryTests, CustomerSubjectDetailBoundaryTests | Neither owns a docs14/docs15 full-file oracle. Retain their own frozen OpenAPI/migration/line-ending/tamper assertions and existing domain behavior; only actual latest-chain/provisioning dependencies may advance. No invented docs digest refresh or prefix edit here. |
| OperationsIvrSessionReadBoundaryTests | Reconcile both FROZEN/historicalBytes/verifyFrozen and currentPins/verifyCurrentBytes under §7.5.1: docs14/docs15 constants become pre-marker-prefix pins with independent suffix pins, never replacement full-doc hashes. Historical maps/binary digests remain unchanged; latest resource set21→22/current map29→30 adds only V022. README/runbook latest full-file LF pins and latest binary-map digest may advance explicitly while their old map/digest stays labeled baseline; historical PA42-removal/PA36-body projections stay unchanged. Preserve LF/CRLF temp-root and current corruption/extra/missing-resource rejection. |
| OperationsIvrSessionReadsIT | Apply the same protocol to its separate FROZEN/historicalBytes/verifyFrozen and currentPins/verifyCurrentBytes implementations, not just the boundary counterpart. Both docs FROZEN entries and current docs14 pin b3830455… (docs15 inherits its LF pin from FROZEN) check pre-marker bytes; independently pin/test each suffix. Latest map29→30 and migration21→22 add only V022; explicitly advance README/runbook latest LF and latest binary-map pins, retaining their old baseline and historical projections. Exercise complete overlaid LF/CRLF copies and all marker/prefix/suffix failures within existing methods. |
| OperationsActivationReadsIT | Its own hashes map and historicalBytes disk reader contain both docs14/docs15 full-file oracles; split raw bytes before normalization and apply unchanged raw/LF constants to the prefix plus independent suffix pins/tests under §7.5.1. Preserve the historical PA31 docs14 digest override and docs17 PA36-body projection. Latest migration inventory21→22 only; no activation read behavior or method identity changes. |
| OperationsSubjectReadBoundaryTests | Shared latest migration-name validator inherits exact22, including missing/extra/duplicate/unexpected-V022 negative vectors; frozen lifecycle oracle remains separate. |
| OperationsOrderReadBoundaryTests | Filter baseline/expected-variant comparisons must include only the four new exact write bypasses in both filters, while retaining historical baseline/error bytes and current GET projection. Its delegated migration/manifests now reconcile latest22. |
| Original five whole-source guards in §3.1 | 359/253→368/263; CustomerOrderCreation migration21→22; CustomerOrderRead excludes V022 from its immutable V001–V019 fingerprint rather than replacing that digest; advance current CI literals only. CustomerCatalogOfferReadAcl migration21→22/resource24→25/latest manifest383→393 and source/CI/POM/XML identities; historical V019 PA25/history19/432 stays exact. OperationsCatalogDraft retains historical PA25 digest and separately advances its latest PA25 LF pin. |
| OperationsTrialPolicyReadFixture, OperationsTrialPoliciesReadIT, OperationsTrialPolicyReadRoleLeastPrivilegeIT | Only latest history/ACL inventory pin maintenance and §5.4 isolated preseed021→022 lifecycle; preserve all exact read projection/denial assertions and existing test identities. New pseudo-draft inserts must not bypass the CHECK. |
| CustomerBusinessNumbersFixture, EvidenceRoleIvrAssociationAclIT | Additional audit discoveries: shared fixture start(null) migration count21→22 while explicit target count remains Integer.parseInt(target); evidence IT provisioning helper currently migrates target021 before running the latest PA25 script, so its current provision/operations-login paths must use target022 and expected=22-applied. Its target017→018 one-step migration and historical410/associationDelta/ACL bytes remain untouched. |
| CustomerSubjectActivationFixture, CustomerSubjectActivationsIT, ActivationCommandRoleLeastPrivilegeIT | Additional shape audit: activation's missing/disabled/unpublished/invalid-policy matrix calls policy(valid,true,false) for its unpublished case. Preserve the same fail-closed issuance assertion using isolated target021 preseed→022 upgrade before service boot for that legacy case, never an illegal post022 INSERT or issuance-source edit. Latest migration-count21→22 only in the role IT; every grant/replay/reservation fact assertion stays exact. |
| PostgresContainerIT | Its shared database remains applied target013: initialMigration still executes five migrations after its staged setup and info().applied() remains 13. Explicitly update both all-resolved assertions: info().all()).hasSize(21)→hasSize(22), and the exact containsExactly filename list becomes ordered V001–V022 by appending only V022__operations_trial_policy_drafts.sql after V021__audit_access_event.sql. V006 50-check/old guard assertions retain target006 schema semantics on this target013 database; V022 is resolved but not applied here. Do not alter those counts/guard snapshots or advance the applied target to22. |

Historical whole-source manifests in EvidenceRoleIvrAssociationAclBoundaryTests (379) and CustomerCatalogOfferReadAclBoundaryTests (380) include the **current** pre-PA49 Java tree despite their old migration prefixes. Preserve those old digest constants as baseline projections: filter exactly the nine added Java paths and V022, substitute explicitly pinned pre-PA49 content digests only for the authorized changed existing production files; all other file digests come from disk. Verify exact substituted-path set, no duplicates, and unchanged original manifest size/hash. Independently hash every actual latest source/resource byte into a closed latest manifest: 368 Java +25 resources =393 entries. Latest full digest is computed/pinned from implementation, not fabricated here. Excluded-migration current variants are 379+9=388 (exclude V018–V022) and 380+9=389 (exclude V019–V022); do not drop older exclusion/hash evidence. Test changing any untouched historical file or any latest authorized file breaks the appropriate independent oracle. This is explicit provenance, not a permissive hash replacement/accept-anything filter.

All remaining §7.4 container/fixture paths are exact enrollment for latest history/resource/provisioning maintenance, not behavioral rewrites: latest migration totals become22 (including `CustomerSubjectsIT` and Operations subject reads' SQL string counts); latest applied/resource filename lists include V022; explicitly historical targets006/013/014/015/016/017/018/019/020/021 and their checksums/ACL snapshots keep their historical meaning. Helpers named latest/current are classified by actual caller: a helper used to run the current PA25 script must reach022, whereas one asserting an earlier migration remains target-pinned and uses its historical provisioning fixture. Preserve V021 tamper/rank/checksum vectors and additionally exercise V022 missing/extra/wrong-checksum/wrong-rank rows within existing test methods. A history22 provisioning check may not be made green by lowering its prerequisite. PostgresContainerIT's two all-resolved assertions advance as the explicit ledger row requires, but applied target013 and its V006 50-check/old guard semantics remain unchanged; the latest schema separately has two added named checks, dropped publisher NOT NULL and +4 column privileges. Do not turn its old owner-catalog snapshots into V022 truth.

#### 7.5.1 Repo-wide docs14/docs15 overlay and oracle ledger

Docs14/docs15 overlays are append-only: preserve every original byte, including original CRLF and all trailing bytes, then append the unique ASCII marker `<!-- PA49 CURRENT OVERLAY -->` and the complete current overlay. The prefix ends immediately before the marker's first byte; the suffix starts at that byte and includes the marker, its line ending, the complete overlay and final newline. Do not insert an unaccounted separator newline before the marker, trim, reconstruct or normalize the raw prefix before splitting. Earlier migration/design facts remain historical; the suffix states effective V022 and the wire correction.

This protocol applies repo-wide to **all eight** docs digest owners in §7.4, not only EvidenceRole and not only FROZEN loops. Keep these original historical full-file/pre-overlay-prefix SHA256 pairs unchanged wherever used:

| Document | Historical raw SHA256 | Historical LF SHA256 |
| --- | --- | --- |
| docs14 | `9e302169c837df1fa3c5f28182b786fe452a8fb75ea8bd21d0638a275a046670` | `b38304559c964ef157ebf0e3133759df8fb5c0364af8cd2f2739708b48e0a18f` |
| docs15 | `db2f9b5a548288b71be4566ce1b820b9a9ffd0118978c24f92bdcc69d6aab5a0` | `0b3b996e3e4a4acc3cb38211290be5ae874d66e7c63d670958b8bc23f67b9b02` |

Check raw prefix SHA against its retained raw-or-LF pair and **also** require LF-normalized prefix SHA to equal the retained LF constant; LF-only currentPins retain their original LF values but use prefix bytes and the paired raw-prefix check. Separately pin the actual complete suffix raw/LF pair, with mandatory LF equality and raw-or-LF acceptance for clean LF/CRLF checkouts. Expected suffix constants must be fixed independently from reviewed implementation bytes, never derived from the file under test at verification time. Actual suffix hashes cannot be supplied at this plan gate because no overlay is being authored. Every current doc read must enforce both prefix and suffix, so an unchanged prefix cannot mask a missing, changed or extended overlay. Non-doc14/docs15 FROZEN entries keep their existing full-file or already-defined historical projection semantics; no unrelated historical digest is refreshed.

| Actual owner / existing source anchors (pre-fix tree) | Required read-path reconciliation |
| --- | --- |
| EvidenceRoleIvrAssociationAclBoundaryTests: FROZEN lines42/63, byte loop98–102 | Split both doc entries before hashing; retain all original constants and historical manifests; independently check each suffix and marker/tamper vectors. README/runbook current/historical assertions stay separate. |
| CustomerSubjectActivationBoundaryTests: Files.readAllBytes49, FROZEN68–69 | Replace full-doc hashing only for these two paths with exact raw-prefix and independent suffix checks; retain the20-entry historical set and existing migration/line-ending proofs. |
| CustomerSubjectClaimBoundaryTests: Files.readAllBytes65, FROZEN81–82 | Same two-path split in its own FROZEN loop; retain the20-entry historical set, original raw/LF constants and negative cases. |
| OperationsActivationReadBoundaryTests: hashes73–74, loop97, historicalBytes107–108 | Handle both doc paths before the existing non-doc17 return; raw split precedes LF conversion. Retain historical plan/docs14 override and docs17 projection, with separate suffix checks. |
| OperationsLifecycleBoundaryTests: hashes62–63, loop82, historicalBytes92–93 | Same two-path handling before the non-doc17 return, with unchanged historical plan hashes/docs17 semantics and independent suffix checks. |
| OperationsActivationReadsIT: hashes31–32, loop55, historicalBytes274–275 | Independently amend the IT's reader, not merely its boundary equivalent; preserve historical plan entries/docs14 override and docs17 projection; verify both suffixes. |
| OperationsIvrSessionReadsIT: FROZEN52–53, historicalBytes84–102, verifyFrozen; currentPins259, verifyCurrentBytes288–300 | Both docs in historical verification and both inherited/overridden current pins use the prefix/suffix protocol on actual root bytes and complete temp-root copies. Do not replace docs14 b3830455… or docs15 0b3b996e… with augmented whole-file digests. |
| OperationsIvrSessionReadBoundaryTests: FROZEN26–27, historicalBytes108–127, verifyFrozen175–179; currentPins275–284, verifyCurrentBytes307–319 | Same independent reconciliation for both verifier paths, including docs15 inherited current pin; preserve immutable historical table/bare/binary manifests and their serialization negatives. |

Both IVR classes' historical helpers currently normalize disk text, and their temporary historical projections omit current addenda. Split docs raw bytes **before** LF conversion; make doc verification root-aware instead of hard-coding the live root or testing a pre-extracted prefix as though it were a complete current document. Temp LF/CRLF current-doc copies must contain the complete marker and suffix, and run the same verifier as disk. Historical map/table/bare/binary constants and PA31/PA35 artifact hashes stay exact; their serialized doc digests represent the prefix, not the new suffix. Add separate closed two-document suffix-pin maps with exact path identity/no duplicates; do not add suffix rows to historical maps. In each IVR latest currentPins map only V022 grows29→30 (migration21→22); keep doc LF prefix pins, advance only authorized latest PA25/README/runbook pins and recompute the latest binary manifest explicitly, retaining the original29-entry map and e15e3323… digest as labeled baseline evidence. README/runbook current full-file LF pins may change for their explicit PA49 insertion; this exception does **not** permit refreshing historical README/runbook digests or either docs14/docs15 prefix constant.

Within each owner's existing test methods, require exactly one marker in each complete doc (zero or multiple occurrences fail before slicing), positive unchanged-prefix/equal-suffix LF/CRLF cases, and negative prefix corruption, suffix corruption, absent marker, duplicate marker, and unexpected suffix bytes including trailing data. Test actual verifier paths, including both IVR historical/current paths and temp-root copies; deleting or corrupting either suffix must fail even if the historical prefix still matches. Existing binary-map, duplicate/extra/missing-row and resource tamper negatives remain. No new test method/class/file is needed; §8.1 arithmetic stays fixed. Stop if actual evidence requires another path.

Repo-wide search of doc paths, retained raw/LF digests and file-read helpers found these eight Java digest owners. CustomerEvidenceBoundaryTests, CustomerBusinessNumberBoundaryTests, CustomerCatalogOfferBoundaryTests and CustomerSubjectDetailBoundaryTests do **not** own docs14/docs15 digests. The following additional full-file semantic oracles also read these docs; they do not pin historical whole-file SHA256 and need **no edit or allowlist growth**:

| Existing semantic consumer | Preserve while appending the overlay |
| --- | --- |
| api/openapi/check-doc-map.mjs: readCatalog/readDocRows | docs14 catalog's44 unique tables, docs15 operation-map's49 unique operations and exact A0 mappings; retain the original blocks and no new matching delimiters/rows. |
| api/openapi/contract-rules.mjs: readA0/catalogNames/a0ContractAnchors | Same44-table catalog and approved headings/T-S anchors; do not add or replace matching numbered section headings or test-anchor tokens. |
| protocol/ivr/validate.mjs: a0Doc/parseA0Catalog/Columns/Checks/DecisionFields | Keep catalog, column/check grammars, decision-field section and required values; suffix must not add matching schema headings or check-list rows that overwrite parsed maps. |
| security/validate.mjs: a0Doc/countA0Catalog/extractA0SensitiveRows/extractA0OpenInputs | Keep44 catalog tables,28 sensitive rows, envelope/HMAC tokens and existing Q-row owner/destination facts; do not duplicate sensitive delimiters or append scanner-shaped Q rows. |
| acceptance/validate.mjs: a0Doc/parseA0/parseA0StateSections | Preserve catalog/columns, invariant section, state tables and ownership; no duplicate numbered state headings, aggregate rows or invariant identifiers in the suffix. |

Use explanatory prose under unnumbered PA49-specific headings outside machine-parsed blocks; no checker/YAML/security-model edit is required or authorized. Workflow/package invocations and security-model upstream path references are not additional byte-digest owners. All five existing semantic gates remain later validation obligations; their suites are not run at this fix gate.

README/runbook retain their existing pre-PA36-marker **21**/**450** statements and the historical **20**/**449**/**92** assertions verbatim; do not rewrite them to22. Append a separately titled PA49 current **22**/**450** overlay at the end of the pre-marker current region, still **before** `<!-- PA36 HISTORICAL BODY -->`. Test both the retained earlier statements and the new current overlay independently. Keep exactly one PA36 marker per file and every byte after it unchanged; docs14/docs15's PA49 separator counts are independently one each. Do not add backticked full Java paths to those overlays: the existing consumer oracle scans such paths and must remain exactly four (no opportunistic consumers==5 adjustment). Describe the new consumer by class name instead. PA25 historical fixture scripts retain their original history/ACL/credential/provenance/graph bytes; only the latest script requires22. Pin the actual V022 Flyway checksum in latest PA25 plus upgrade/resource/JAR assertions, never guess CRC or globally replace21.

CI/helper/POM maintenance retains old FQCN→method identity sets, historical start totals, default/full gate classification, provenance, timeouts and all older JAR resource probes; enroll nine new test classes with exact methods and three new IT includes and require V022 packaged exactly once. Source/classes/resources arithmetic is §8.1. No extra helper/config/resource file is authorized. Scanned but unchanged: CustomerApiBoundaryTests, OperationsCatalogProductReadBoundaryTests and SharingQueryBoundaryTests own unrelated closed sets; audit reader/session verifier/issuance code remain unchanged. This fix also adds the previously omitted CustomerBoundaryFilter to §7.3: it must bypass exactly these Operations writes before customer authentication (not admit them as customer operations). If any additional guard is found, the stop rule still applies; it is not authority to weaken a closed oracle.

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

Fix-1 obligations use grouped cases/assertions within that same allocation, not invented additional test identities: the 12 semantics methods own exact audit JSON/canonical bytes and recovery result golden vectors; 12 command methods own each no-resend branch/authority failure; 8 binder and 10 web methods own enabled accept/reject and public read-back; 8 boundary methods own closed source/resource/latest/historical manifests; 8 schema IT methods own NOT VALID legacy upgrade/INSERT/default/census plus independent M1; 14 lifecycle IT methods own all five audit transition append/read-back cases and real commit-ack fault matrix; 8 role IT methods own ordered witness/lock-wait/recovery-authority/connection-quarantine cases. Preserve meaningful grouped assertions and all older test names; if actual implementation needs a different method allocation, stop to reconcile exact names/counts rather than quietly widening the plan. Resources **24+1=25**, latest Java/resource manifest **368+25=393**, migrations **21+1=22**, monitored ACL **450+0=450**, independent entitlement column delta **+4**, customer ACL **92**, logins/memberships/Operations SET edges **7/12/8**.

In CI, add exact FQCN→method sets for these nine classes, retain every old set, advance latest totals/source-line scans and POM membership, and update helper constants plus its three hard-coded count assertions. Regenerate/compare source/CI/XML sets from actual method names; do not derive expected failures away from observed XML. Historical manifests/count outputs remain labeled historical. No dependency addition is necessary.

### 8.2 PostgreSQL assertions that must not be simulated away

- `postgres:16`, verified server_version_num 160000..169999; no skipped containers. Fresh chain22 and exact21 upgrade; old migrations and issue_first_trial unchanged.
- Published guard rejects every content/publisher/time/identity mutation and DELETE, including privileged-owner probes; draft guard allows only intended replacement/revision/publication shapes. FK enforces actual existing employee, published publisher nonnull, partial unique one enabled published row at every statement.
- Genuine two-connection bounded races: same/different create P; replace vs replace; replace vs publish; two different publications from same expectations; publish vs disable. Observe waiting backend/pg_locks, winner/loser statuses, exact revisions, 0/1 enabled count and facts; no sleep-only proof and no raw23505.
- Different trusted ADMIN publishes another ADMIN's draft; caller body cannot spoof publisher. OPS/disabled/demoted-while-waiting/current missing employee never mutate. Authority pre-read without the post-lock recheck is insufficient.
- Revoke audit.append_fact EXECUTE from `operations_iam_role` and platform.outbox_append EXECUTE from `operations_iam_role` in separate isolated test-admin ACL fixtures; use the existing owner-issued function signatures, restore exact ACL/grantor/grant-option state after each probe, and prove the relevant effective capability is absent. Never revoke Outbox from entitlement runtime as a failure surrogate: it already lacks EXECUTE. Exercise audit denial for all four writes and Outbox denial for publish/disable, including retirement. Trace entitlement DML → IAM audit/Outbox → entitlement re-entry if owner work remains → login, with the same physical connection/PID/transaction/login/settings at every handoff. Inject failure after old retirement, candidate update, first audit and first Outbox, plus role-handoff/restore failure. Compare complete policy/audit/Outbox/grant/balance/issuance snapshots and show zero partial writes after rollback, even when audit succeeded before Outbox denial. First success has exact fact counts; each replay/failure adds zero. Recovery repeats authority/lock witnesses but executes neither append nor DML, retaining §6.3's no-resend proof.
- Connection terminate, statement timeout57014, real lock timeout55P03, serialization40001/unique23505 recovery, zero conditional-update count, revision max and failed role restoration all prove safe state and clean subsequent pooled request. No success before commit; ambiguous commit is reconciled via state semantics, never unconditional resend.
- LO login has no direct business rights before SET; `operations_iam_role` cannot write trial table, entitlement role cannot directly write audit/Outbox tables or execute platform.outbox_append, unrelated roles cannot edit policy, read-only attempted UPDATE→25006, unauthorized access→42501. Independent M1 before/after effective-ACL evidence proves IAM retains existing platform USAGE/audit append/Outbox EXECUTE and entitlement runtime Outbox EXECUTE stays false; owner-only V006 capability does not become a runtime grant. Four new UPDATE columns only; no table-wide UPDATE/DELETE/TRUNCATE/grant options/SET owner or other new capability. Existing monitored450/customer92 graph stays exact; temporary fault-fixture revocations are not migration deltas.
- Historic grants/snapshots remain byte-identical across publish/disable. V006 replay/already-granted returns old facts without another current-policy lookup; pre-selection disable blocks new trial, post-selection disable does not revoke already-selected grant. Do not modify issuance code to make tests pass.

### 8.3 Direct commands for later implementation validation (not run here)

Run with pinned Temurin `21.0.13+9`, Maven wrapper `3.9.9`, Docker daemon and approved synthetic-only DB fixtures. Paths are from repository root unless `cd backend` is shown. Focused runs do not satisfy full report inventory gates.

```bash
python3 -B -m unittest discover -s .github/scripts -p 'test_ci_validation.py'
cd backend
./mvnw -B -ntp -Dtest=TrialPolicyWriteSemanticsTests,OperationsTrialPolicyCommandTests,TrialPolicyWriteRequestBinderTests,OperationsTrialPolicyWriteWebTests,OperationsTrialPolicyWriteConfigurationTests,OperationsTrialPolicyWriteBoundaryTests test
./mvnw -B -ntp -Dtest=OperationsTrialPolicyReadWebTests,OperationsTrialPolicyReadServiceTests,OperationsTrialPolicyReadRequestTests,OperationsTrialPolicyCursorCodecTests,OperationsTrialPolicyReadConfigurationTests,JooqOperationsTrialPolicyReaderTests,OperationsTrialPolicyReadBoundaryTests,EvidenceRoleIvrAssociationAclBoundaryTests,CustomerEvidenceBoundaryTests,OperationsAuditReadBoundaryTests,ModuleBoundaryTests test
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

- `backend/README.md`: append a clearly current PA49 overlay for four routes, canonical draft/no-publisher semantics, V022 delta/rollback limits, unchanged issuance, exact final inventories and non-readiness. Retain the existing pre-marker **21**/**450** statements and append separate PA49 **22**/**450** current evidence before the PA36 historical marker as §7.5 specifies; preserve marker/consumer counts and historical body bytes. Do not rewrite historical PA0–PA48 evidence or claim past tests were run against V022.
- `docs/14`: append the uniquely marked current overlay (§7.5) for conditional publisher nullability, named NOT VALID draft-shape check/legacy census/retained default decision, invoker replacement and four column UPDATE privileges. Preserve frozen V006 historical catalog/issuance meaning, prefix bytes and machine-readable maps. No business values or retrospective grants change.
- `docs/15`: append the uniquely marked current overlay resolving `R-A0-O20-PUBLISHER` and explicitly superseding contradictory request-enabled prose per §4.2; request accepts only the canonical OpenAPI three-field create body, server state/output forces false/null. Preserve frozen YAML operation/request/response/error/natural projection and historical “static-only” provenance; no OpenAPI edit. Include §6 audit stored/public distinction and state-conditional recovery outcomes. Re-run doc-map/contract validations; if a validator requires wider contract changes, stop for Controller rather than opportunistically altering it.
- `backend/ops/postgresql/pa25-runtime-identities.sql` + its runbook: latest script history22/checksum and explicit unchanged450 graph plus role-wide entitlement +4 explanation; no credentials/provisioning redesign. The runbook retains pre-marker **21**/**450** statements and appends a separate PA49 **22**/**450** overlay, not a rewrite; preserve PA36 historical bytes, one marker and four consumers per §7.5. Preserve latest seven-logins/twelve-edges/eight Operations SET edges and no owner role grants.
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
| Must resolve in slice | Both audit and runtime Outbox append use IAM; entitlement runtime lacks Outbox EXECUTE | Backend/Security; same-connection role handoffs with witnesses; IAM capability-revocation/atomicity proof and unchanged M1 ACL oracle; no new audit/Outbox grant |
| Must resolve in slice | Exact history/resource/count guards have broad maintenance impact | Test/CI maintainer; exact §7 set, preserve historical target prefixes and all method identities, source=CI=POM=XML reconciliation |
| Accepted bounded design risk | Campaign serialization limits concurrent admin writes | Backend/Database; frozen owner lock, 250ms conflict budget, deterministic timeout tests; no new distributed workflow/performance claim |
| Accepted boundary risk | Valid session/current authority read is not a DB authorization lease against later employee revocation | IAM/Security; preserve current authoritative-read semantics, post-lock recheck, no unapproved cross-domain employee mutation locks |
| Deferred-with-owner, not a success substitute | Raw entitlement-role holders can bypass application caller checks within granted/trigger-bounded rights | Database/Security / existing trusted-application and provisioning deployment boundary; no credential/owner escalation claim |
| Deferred-with-owner | Noncanonical legacy unpublished placeholders have no new write-adoption/backfill flow | Entitlement/Data Integrity / separately confirmed cleanup work; PA44 reads retained, writes fail closed without destructive repair |
| Explicit compatibility residual | Known enabled/unpublished legacy rows require ck_trial_policy_draft_shape NOT VALID; all new/updated rows are checked, old rows not certified canonical | Entitlement/Data Integrity + Database; §5.4 census and upgrade proof; later real-data validation/cleanup approval, never claim global validation now |
| Must resolve in slice | Commit outcome can remain unknowable after bounded no-write reconciliation | Backend/transaction/IAM; §6.3 exact 200/409/404/503 table and fault vectors; 503 is unresolved state, not permission to resend |
| Deferred-with-owner | Production scale contention, retention/audit growth, monitoring/runbook execution | Backend/Database/SRE/Operations / later deployment and operational validation; no values or live acceptance here |
| Deferred-with-owner | MFA/IdP, gateway body limits, real session issuer, cloud keys/credentials and production rollout | Security/Platform / existing docs17 Q rows and launch process; synthetic test identity is not real-provider acceptance |
| Gate custody issue, worked around read-only | Windows gitdir path in Linux worktree | Controller/Repository / use explicit read-only gitdir override; no configuration repair at plan gate |

No blocking product-value question remains: requests supply positive values and do not establish defaults. The user has explicitly confirmed the bounded V022 exception, closing A-02; this does not accept its technical implementation, this revised plan, or any test result. Fresh independent A/B plan re-review and Controller disposition are still required before implementation. M1 schema/ACL evidence and the real-data census remain future obligations, not author approvals. If direct evidence requires a different wire/schema/privilege scope, stop for re-confirmation. Do not substitute fake publishers, creator labels, owner-role escalation or a different endpoint contract.

## 11. Completion report contract and stop

A later slice report must provide: runtime/provider/model/tier as actually observable; task/slice/gate; exact input/output SHA and allowed-path diff; V001–V021 preservation and V022 checksum/DDL/ACL delta; goal-to-test/state-matrix mapping; all executed commands with exit/results/report paths; current source/CI/POM/XML arithmetic; real PostgreSQL race/authority/atomicity/42501/25006 evidence; JAR/firewall and fast/full hosted tested-SHA/runtime-tree attestation; docs decisions; findings fixed/open with residual owner/destination; unrun/blocked gates; explicit non-production/non-live status. Never label a skipped or not-executed command PASS. Any accepted material unfixed issue blocks completion, not merely a residual list.

This plan-fix-3 task stops after updating/verifying this cumulative plan and creating `docs/gateflow/pa49-operations-trial-policy-write-plan-fix-3.md`; fix-1/fix-2 stay unchanged. Only accepted PA49-RR2-A-01 is amended; earlier accepted/closed findings, including V022 and IAM audit/Outbox/recovery constraints, remain preserved. No implementation, test suite, Maven build, Docker/PostgreSQL execution, contract generation, packaged-JAR smoke, firewall execution, hosted gate, fresh A/B review, commit/stage/push/PR/merge/approval/ready action/reviewer request/issue/external comment or Control edit is performed. Only source reading, static inventory/arithmetic and artifact hash/whitespace/exact-scope checks support this fix. Plan acceptance is not claimed.
