## PA52 IVR Activation Confirmation Current Overlay

This overlay supersedes PA51 exact-three IVR deployment advice only. Historical
sections and their manifests remain evidence, not current provisioning commands.
PA52 adds `POST /api/v1/ivr/calls/{callId}/activation-confirmations` through the
dedicated trusted confirmation verifier; no customer identity, audience fallback,
provider default, schema migration, role, function or wire-contract change is added.
Default bootstrap remains pool-free and unavailable until explicitly configured.

The existing inbound datasource and transaction manager own one writable READ
COMMITTED physical connection. The dedicated NOINHERIT LOGIN must have exactly
four direct SET memberships: `ivr_role`, `subject_number_role`,
`activation_consent_role`, `entitlement_metering_role`, each ADMIN FALSE, INHERIT
FALSE, SET TRUE. Owner calls are MANDATORY and restore literal `ivr_role` on all
exits. Startup and every transaction reject credential, ownership, ACL and unsafe
role-setting drift. There is no startup provisioning or second pool.

After captured/current identity validation, a nonlocking parameterized EXISTS
query at `ivr_role` checks OPEN risks on exactly the current ACTIVE binding,
before any confirmation replay payload is opened. Any OPEN type returns generic
409; technical failures return sanitized 503. Absent/all-CLEARED risks permit
otherwise valid frozen same/new-event replay without renewed trial, expiry,
reservation, audit or Outbox facts. Lost commit acknowledgement uses read-only
reconciliation: only a proven committed first-event result may return 200;
OPEN, alias, uncommitted and inconclusive reconciliation return 503.

Fresh accepted consent, activation, permanent first trial, session confirmation
and next-action decision commit atomically. Expected post-activation attempt
denials roll back only tentative claim/link/reservation/debit to the savepoint;
technical/owner/cipher/role faults roll back the whole transaction. V006 remains
authoritative: entitlement grant `source_ref_id` is the original trial policy
version ID, not the trial grant ID. Replays never renew its immutable original.

Current source contract is 440 production Java / 467 main files including 27
resources / 24 migrations / 306 test Java. Execution enrollment is 177 unit
classes / 1532 methods and 69 PG16 IT classes / 984 methods, aggregate 246/2516,
2517 annotation lines, 69 Failsafe includes and 91 Python helper identities.
These are required inventories, not a claim that a local validation has passed.
Run `./mvnw -B -ntp -Pcontainer-smoke clean verify` from `backend`; preserve fresh
XML and command logs. Local outcomes belong in the PA52 S1 implementation report.

Before changing IVR credentials, run unchanged PA25 apply/check on the original
topology and preserve its 24-history/452-ACL evidence. Then stop/drain IVR, add
only the existing activation role SET edge, deploy PA52 and validate before
resuming. Unchanged PA25 apply/check must reject both separate IVR topologies;
never widen its four input slots/seven LOGINs/twelve edges. Rollback drains PA52,
removes exactly that edge and restarts the exact-three binary. See the additive
PA52 procedure in the PA25 runbook; incompatible validators must not overlap.

## PA36 Current Runtime Boundary (V018)

This section is authoritative. Everything after `<!-- PA36 HISTORICAL BODY -->` is retained historical/non-current evidence, including all formerly undated PA25 instructions and counts. Do not use those old three-input commands for current provisioning.

### Privilege and history boundary

V001 → V018 is exactly 18 successful SQL history rows. V001–V017 bytes and signed Flyway checksums remain frozen. V018 (`V018__evidence_role_ivr_association_read_privileges.sql`, description `evidence role ivr association read privileges`) has signed Flyway checksum **1606293398**, repository-canonical LF SHA256 **892c607787c7bfeb0e8eed0a6235f14563fab515872ee6558263e2feada84817**; a standard CRLF-materialized checkout has raw SHA256 **ea2911ea92fa4b3d043f7fe63777d8cf35fb0733202784952886ac7978a4b37c**. Checkout bytes depend on the line-ending representation.

V018's only mutation is owner-issued, non-grantable `SELECT(session_id,call_id)` on `evidence.evidence_record` to `evidence_role`. Its independent evidence-only oracle is **16→18**, not a cross-module 408/410 predicate. The eight readable record columns are `id,subject_id,status,source_type,source_ref_id,identity_at_capture,session_id,call_id`. All other record columns, broad table SELECT, writes, grant options, new routines and ownership remain denied. Associations are existing `session_id uuid` and canonical `call_id text`, not interchangeable identifiers or values inferred from `source_ref_id`; no backfill or business/schema change occurs.

The PA25-only exact nine-monitored-role oracle is **408→410**: original seven **288→290** (customer53 + evidence18 + others219), plus unchanged Operations14 + IVR106 = **120 unchanged tuples** newly monitored, not newly granted. V018 checks exact predecessor17 history and optional self18 metadata/non-null checksum; Flyway validate and PA25 pin its concrete self checksum. Raw replay does not authenticate its own checksum. Only clean evidence16 or complete evidence18 states are accepted; partial/extra/wrong-grantor/grant-option/history/provenance/topology drift is rejected atomically with sanitized P0001 categories, never reconciled by revocation or widening. Non-target ACLs/owners/definitions are preserved rather than forced to the PA25 oracle. The cooperative advisory lock is `(725025,1)`; exclusive administration remains required.

### Existing shared Operations reader identity

Four required, distinct externally assigned inputs: `sharing_login`, `customer_login`, `command_login`, **`operations_login`**. Slots are `sharing_query`, `customer_context`, `sharing_command`, **`operations_ivr_read`**. LO binds the existing `onecall.operations-subject-read.datasource.url|username|password` property family and `operationsSubjectReadDataSource`; no new pool, production enum, role hierarchy or PA35 code is added.

The exact eleven approved pairs are:

```text
LQ -> sharing_role
LC -> customer_iam_role
LW -> sharing_command_role
LW -> evidence_role
LO -> operations_iam_role
LO -> subject_number_role
LO -> activation_consent_role
LO -> entitlement_metering_role
LO -> evidence_role
LO -> catalog_order_role
LO -> ivr_role
```

Each edge is `ADMIN FALSE, INHERIT FALSE, SET TRUE` with an actual unmanaged superuser grantor. LO has exactly seven SET roles, no eighth; no object rights before SET. All four external logins are LOGIN NOINHERIT with safe flags, no role/database settings or object/default privileges/ownership; creation uses PASSWORD NULL, not a ready credential. Operations/IVR and the four shared-context targets retain migration-default true INHERIT and NOLOGIN; their attributes are never altered. Existing direct logins remain `sharing_public_read_role`, `sharing_admission_role`, `evidence_media_reader_role`, with zero touching edges.

Current success markers are exactly `PA25_APPLY_OK logins=7 effective_roles=9 memberships=11` and `PA25_CHECK_OK logins=7 effective_roles=9 memberships=11`. Here **effective_roles=9 means exact-ACL-monitored roles**, not all reachable targets. Separate shared_context_targets are subject_number_role, activation_consent_role, entitlement_metering_role, catalog_order_role: capability boundary13, managed names13 (external4 + monitored9), full boundary17 (including context4). Project roles are31 before provisioning and35 afterward. No context-target ACL inventory is added to410. Apply/check require history18; three-input invocations fail closed. Complete old three-slot/four-edge provisioning upgrades without altering old OIDs/password verifiers/comments/grantors. Creation-only UTF-8 PA25 v1 markers bind database OID, role OID, slot and exact name; protect comment/catalog writers, never adopt, restamp or force-recover an unmarked collision.

### Role-wide amplification and limits

Read amplification is role-wide, not Operations-only. Every direct/externally authorized holder or SET assumer and owner-maintenance consumer of evidence_role gains both scalar associations. Verified production consumers include:

- `DefaultCustomerShareCommandService`: `backend/src/main/java/com/onecall/core/sharing/internal/commandservice/DefaultCustomerShareCommandService.java`.
- `JooqSharingCommandRepository`: `backend/src/main/java/com/onecall/core/sharing/internal/persistence/JooqSharingCommandRepository.java`.
- `ShareableEvidenceProjectionReader`: `backend/src/main/java/com/onecall/core/evidence/shareprojection/ShareableEvidenceProjectionReader.java`.
- `JooqOperationsEvidenceCounter`: `backend/src/main/java/com/onecall/core/evidence/internal/operationsread/JooqOperationsEvidenceCounter.java` through `OperationsReadContext.Role.EVIDENCE`.

LW's customer-sharing command path already assumes evidence_role. This change grants no application authority or response/log payload. customer_iam_role evidence-list ACLs remain V017-only. Full identity_at_capture JSON is already readable at the raw role boundary; scalar-safe output/redaction is an application control, not JSON-path ACL. No media bytes, payloads, URLs, locators, bucket/object/crypto identifiers, snapshot, contact or playback authority is added.

Existing Operations/IVR/context roles retain writes and sensitive cross-module rights: **explicit SET is not a read-only privilege sandbox**. LO is a trusted backend credential; the existing REQUIRES_NEW, read-only REPEATABLE_READ transaction and fixed role restoration are application safety controls. Authentication, authorization, PA35 owner collaborator, tenancy/RLS and playback policy remain separate. No production readiness is claimed.

### Current provisioning and validation

After protected offline superuser Flyway migration/validate through018, use psql `-X -w -v ON_ERROR_STOP=1` with the four externally supplied names, never secrets in Git or command output:

```sh
psql -X -w -v mode=apply -v sharing_login="$SHARING_LOGIN" -v customer_login="$CUSTOMER_LOGIN" -v command_login="$COMMAND_LOGIN" -v operations_login="$OPERATIONS_LOGIN" -f backend/ops/postgresql/pa25-runtime-identities.sql
psql -X -w -v mode=check -v sharing_login="$SHARING_LOGIN" -v customer_login="$CUSTOMER_LOGIN" -v command_login="$COMMAND_LOGIN" -v operations_login="$OPERATIONS_LOGIN" -f backend/ops/postgresql/pa25-runtime-identities.sql
```

Stop on any sanitized rejection; check never repairs, apply only creates missing provenanced external identities/approved edges. Do not revoke drift or alter base roles to get a pass. Provision credentials using protected external controls, then validate all seven ordinary TCP/TLS logins, no inherited privileges, seven LO SET targets and session/transaction/pool restoration after success/failure. TLS/pg_hba, credential assignment/rotation, new-connection old-password denial, pool drain/old-session policy, marker custody, cluster-global cross-database dependencies and exclusive administration are Platform/Security/Operations acceptance prerequisites **NOT EXECUTED** here; PASSWORD NULL is not credential readiness. Shared advisory locking is cooperative only. PA25 runbook Q17/Q23 remains historical context, not evidence of these live proofs.

### PA39 Catalog Draft Commands

PA39 adds only `POST /api/v1/operations/catalog/versions` and `PUT /api/v1/operations/catalog/versions/{versionId}/draft`. A verified employee session and a current ACTIVE ADMIN are required. Both reuse the existing shared Operations pool and writable transaction template, switching operations_iam_role → catalog_order_role → NONE on one connection. Production employee-verifier/credential adapters are not supplied; default and web-only runtime remain fail-closed.

Create uses the existing product's natural `(productId, versionNo)` identity: 201 on application, 200 on equal never-published draft replay, otherwise sanitized 409. Replace applies at `expectedRevision`, including equal commercial content, increments once, and only replays an exact successor projection; other revisions are stale 409. Schema-external immutable replace fields are strict unknown fields, returning 422 before provider/state checks. Benefit/channel identities are append-only; only existing offer tokens/revisions regenerate. Snapshot equality uses recursively UTF-16 sorted keys and exact integer JSON through Long.MAX_VALUE, never jsonb text or double coercion. Commands share the publication product lock; lock SQLSTATE 55P02/55P03 is 409 with rollback/no retry. Mutations and their single action-derived audit are atomic. Replay/denial/conflict has no audit, Outbox or platform idempotency write. Query strings and Idempotency-Key do not influence identity or authority.

Focused validation: `mvn -B -ntp -Dtest=CatalogDraftRequestBinderTests,CatalogDraftSemanticsTests,CatalogDraftRepositoryTests,DefaultOperationsCatalogDraftCommandTests,OperationsCatalogDraftConfigurationTests,OperationsCatalogDraftWebTests,OperationsCatalogDraftBoundaryTests test`, then after compilation `mvn -B -ntp -Pcontainer-smoke -Dit.test=OperationsCatalogDraftLifecycleIT,OperationsCatalogDraftRoleLeastPrivilegeIT failsafe:integration-test failsafe:verify`. Use the accepted external LF projection for inherited PA35 materialization, not normalization of the primary checkout's frozen inputs.

Current test inventory: Surefire104/1018 + Failsafe40/666 =144 classes/1684 ordinary methods; annotation lines1685 with one historical comment. PA25 remains20 methods; PA36 historically adds8+16; PA39 adds84+36. POM includes40. XML requires failures0/errors0/skipped0 and exact source=CI=POM=XML. V001–V018, OpenAPI and docs12/14/15/17 remain frozen; no V019. Executed evidence belongs in the PA39 implementation artifact; production readiness NOT CLAIMED.

## PA42 Current Provisioning Boundary — 2026-11-25

PA42 is the latest numeric provisioning boundary: exactly **20** successful
migrations through V020, **449** effective ACL tuples, including customer **92**
(seven schema USAGE and 85 column SELECT), and the unchanged seven-login,
eleven-membership-edge, nine-monitored-role graph. The PA36 prefix above is an
older 18/410 boundary retained as historical evidence, not the current deploy target.

Apply migrations through `V020__customer_order_read_privileges.sql`
**before** current PA25 apply/check. Supply all four external-name inputs:
`sharing_login`, `customer_login`, `command_login`, and `operations_login`.
The success markers remain `PA25_APPLY_OK logins=7 effective_roles=9 memberships=11`
and `PA25_CHECK_OK logins=7 effective_roles=9 memberships=11`.
PA25 never repairs missing privileges; V019-only and V018-only targets fail closed.

The existing customer identity still SETs only customer_iam_role; Operations
retains its separate login and seven SET targets. Historical V019 grants only 22
owner-issued, non-grantable scalar column SELECT privileges across catalog
product/version/offer/benefit tables (2/10/5/5), with all 12 adjacent columns denied.
These role-wide reads include DRAFT/OFFSALE and other-channel rows: column ACLs
are not RLS, row visibility or endpoint authority. V020 adds exactly 17
owner-issued, non-grantable tuples: 14 order-column SELECTs, issuance order_id/status
SELECTs and entitlement_metering schema USAGE. No table SELECT, write privilege,
new pool, identity, membership or secret is added. PA42 GET list/detail require
ACTIVE account/workspace and account plus workspace ownership. Historical snapshots
are validated, UNKNOWN is visible, and issuance status is computed without writes.
Orders reuse the catalog-offers cursor key; rotation invalidates both families.

Production acceptance is **NOT EXECUTED**. Controller must validate fresh,
provisioned upgrade, raw replay, rejection atomicity, all-business-table no-write
proofs and real customer/Operations pool restoration on PostgreSQL16 before use.
Existing TLS, pg_hba, protected credential custody, pool-drain and rollback
ownership prerequisites remain unchanged. Rollback means transaction abort or
Controller/Database-owned backup restore, not a privilege REVOKE migration.

## PA40B Current Customer Catalog Offer Read Boundary — 2026-11-24

PA40B adds exactly one read endpoint, `GET /api/v1/customer/catalog/offers`, through the existing customer pool and `customer_iam_role`. It implements the already-frozen OpenAPI operation; no migration, OpenAPI, docs12/14/15/17, pool, identity, membership, grant or write privilege changes. V001–V019 bytes and the PA25 seven-login, eleven-membership-edge, nine-monitored-role graph remain frozen.

The owner reader CustomerCatalogOfferReader (implemented by JooqCustomerCatalogOfferReader) reads only the 22 V019-granted columns across catalog product/version/offer/benefit on the qualified customer DSL. CustomerCatalogOfferQueryService verifies the trusted customer caller and selected workspace, then reads under a read-only REPEATABLE_READ/REQUIRES_NEW transaction on the existing customer query pool. Visibility is ACTIVE version + ACTIVE offer + caller channel + derived audience (PERSONAL or ENTERPRISE), with an optional offerType narrowing; QUOTE rows project a null price. The projection is the exact 13-field offer item and 4-field benefit line with canonical benefit ordering. No write, count, OFFSET, SELECT * or adjacent column is touched.

Pagination is a mixed keyset (productCode ASC, versionNo DESC, catalogOfferId ASC) with an endpoint-isolated HMAC cursor. The cursor key is supplied only by `ONECALL_CUSTOMER_CATALOG_OFFER_CURSOR_HMAC_KEY` (canonical base64 of 32 bytes, no default); a missing or invalid key fails closed. A malformed or tampered cursor, or account/workspace/scope/endpoint/sort replay, is CURSOR_INVALID (400); only a normalized channel/audience/offerType change after valid scope and MAC verification is CURSOR_FILTER_MISMATCH (400). The endpoint emits no 429 and adds no limiter.

CustomerCatalogOffersController is admitted by the existing customer boundary filter for GET only; default and web-only runtime remain fail-closed without a verified session. Production acceptance is **NOT EXECUTED**: TLS/pg_hba, credential custody/rotation for the new cursor key, pool drain and rollback ownership remain Platform/Security/Operations prerequisites. Column ACLs are not RLS; the ACTIVE/channel/audience predicates are the application row control.

## PA43 Operations Order Read Foundation — 2026-11-27

The employee-only operations capability adds exactly GET
`/api/v1/operations/orders` and GET `/api/v1/operations/orders/{orderId}`.
Trusted employee sessions are reauthorized against the current ACTIVE
ADMIN/OPS database row before request parsing or owner reads. No customer
workspace or caller-supplied role grants authority.

OperationsOrderReadService orchestrates owner-local JooqOperationsOrderReader
and JooqOperationsOrderIssuanceReader through the existing named interface,
operations read pool, read-only REQUIRES_NEW/REPEATABLE_READ transaction and
ORDER/TRIAL role scopes. Historical snapshots use the existing stateless
validator directly within the catalog owner. Payment status is read from the
order; payment workflow/provider records are not read or changed.

The list exposes only the frozen eleven-field summary and the detail the
sixteen-field Order. Paging uses descending creation time/order UUID with an
authenticated, endpoint-isolated cursor bound only to normalized subject and
payment filters, not employee, page size or time-to-live. Missing/unrepresentable
detail is404; malformed list facts are500; dependency failures are503.

PA42 remains the current provisioning boundary: V001–V020, the449-tuple oracle,
customer92 privileges, all seven logins and eleven graph edges are unchanged.
PA43 adds no migration, index, grant, identity, role, membership, pool, write,
audit event, Outbox event or idempotency operation. The customer filter's sole
change is the exact two canonical operations GET pass-through alternatives.

Validation inventory is measured from source/CI/POM/XML rather than inferred
from route count. New production layout is nine Java files; test layout is
eight unit suites, two PostgreSQL16 IT suites and two non-suite helpers.
Execution status and exact measured results belong to the PA43 implementation
artifact; this capability description is not a production-readiness claim.
Production provisioning, key custody/rotation, TLS and live validation remain
Platform/Security/Operations responsibilities and are NOT EXECUTED here.

## PA44 Operations Trial Policy Read Foundation — 2026-11-28

The employee-only operations capability adds exactly GET
`/api/v1/operations/trial-policies` (listOperationsTrialPolicies). Trusted
employee sessions are reauthorized against the current ACTIVE ADMIN/OPS
database row before request parsing or owner reads. No customer workspace or
caller-supplied role grants authority; a customer token cannot authorize.

OperationsTrialPolicyReadService orchestrates the owner-local
JooqOperationsTrialPolicyReader through the existing named interface, the
existing operations read pool, the read-only REQUIRES_NEW/REPEATABLE_READ
transaction and the TRIAL role scope (entitlement_metering_role). The reader
selects exactly the eight projection columns from
entitlement_metering.trial_policy_version; snapshot, snapshot digest and
publisher identity are never selected or exposed. Rows project as stored,
including any storage-legal enabled/publishedAt combination; publishedAt
serializes as an ISO-8601 UTC instant with Z and null stays null.

The page is the exact TrialPolicyPage with the eight-field TrialPolicySummary.
Paging is the stable keyset versionNo DESC, policyVersionId DESC with an
authenticated AES-GCM endpoint-isolated cursor reusing the existing operations
cursor key ring. The endpoint has no filters, so every cursor carries the
fixed empty-filter digest; the decode-side digest guard is structural and its
mismatch branch is unreachable at real HTTP. nextCursor is null unless more
rows exist; limit defaults to 20 within 1–100. No COUNT, OFFSET, SELECT *,
join, lock or write is used, and no new index is added: the bounded scan plus
top-N sort runs inside the existing statement timeout.

The operations boundary filter admits only the exact canonical GET equality;
its ERROR branch is byte-identical. The customer boundary filter gains only
the same exact GET pass-through equality with its URI guard unchanged. PA42
remains the current provisioning boundary: V001–V020, the 449-tuple oracle,
all seven logins and eleven graph edges are unchanged. PA44 adds no migration,
grant, identity, role, membership, pool, index, schema or contract change and
no business, audit, Outbox or idempotency write on any path.

Validation inventory is measured from source/CI/POM/XML rather than inferred
from route count. New production layout is eight Java files; test layout is
seven unit suites, two PostgreSQL16 IT suites and two non-suite helpers.
Execution status and exact measured results belong to the PA44 implementation
artifact; this capability description is not a production-readiness claim.
Production provisioning, key custody/rotation, TLS and live validation remain
Platform/Security/Operations responsibilities and are NOT EXECUTED here.

## PA45A Operations Audit Read Identity Prerequisite — 2026-11-29

PA45A adds exactly one production provisioning membership edge,
`pa36_operations -> audit_reader_role` with
`ADMIN FALSE, INHERIT FALSE, SET TRUE`, making the later audit read path
provisionable. The current graph is
twelve membership edges with eight Operations SET targets; the original eleven
edges remain exact. The PA42 "eleven-membership-edge" and "seven SET targets"
wording above is superseded for the graph only; its **20** migrations, **449**
ACL tuples and customer **92** (seven schema USAGE + 85 column SELECT) counts
are unchanged.

audit_reader_role is the fifth shared-context target: a migration-created
NOLOGIN role with migration-default INHERIT TRUE holding only audit schema
USAGE and audit.audit_fact SELECT from V001. It is not a monitored effective
role; effective_roles=9 and the 449-tuple oracle stay unchanged. Capability
boundary is 14 and full boundary 18. Current markers are
`PA25_APPLY_OK logins=7 effective_roles=9 memberships=12` and
`PA25_CHECK_OK logins=7 effective_roles=9 memberships=12`.

The edge grants no direct table privilege and no write. Without SET the login's
direct SELECT on audit.audit_fact stays denied (42501); under
SET LOCAL ROLE audit_reader_role the minimum SELECT succeeds while
INSERT/UPDATE/DELETE/TRUNCATE stay denied at the ACL layer (42501) on writable
connections. Writes inside read-only transactions fail earlier with 25006,
which is read-only-wrapper evidence, not ACL evidence. Role/session/backend
restoration stays exact. No migration, new role/object, audit API,
OperationsReadContext.Role.AUDIT value, access event or Outbox write is added;
the later audit endpoint remains unimplemented. Production acceptance is
**NOT EXECUTED** and no production-readiness claim is made.

## PA45 Operations Audit Read Foundation — 2026-11-30

PA45 adds exactly one read endpoint, `GET /api/v1/operations/audit`
(`listOperationsAuditFacts`), implementing the already-frozen OpenAPI
operation. A verified employee session is authorized against the current
database ACTIVE ADMIN/OPS row before request parsing or owner reads; a
customer token cannot authorize. The page is the exact frozen AuditFactPage
with eleven-field AuditFact rows and the closed three-key
RedactedAuditSnapshot (status, revision, reasonCode). Paging is the stable
keyset occurredAt DESC, auditId DESC with an authenticated AES-GCM
endpoint-isolated cursor reusing the existing operations cursor key ring;
the only query parameters are cursor and limit (default 20, within 1–100),
with no filters, so every cursor carries the fixed empty-filter digest.
nextCursor is null unless more rows exist.

OperationsAuditReadService orchestrates the owner-local
JooqOperationsAuditReader through the existing named interface, the existing
operations read pool, the read-only REQUIRES_NEW/REPEATABLE_READ transaction
and the new OperationsReadContext.Role.AUDIT scope, which SETs only
audit_reader_role through the PA45A `pa36_operations -> audit_reader_role`
SET-only edge. The reader selects exactly eleven columns from
audit.audit_fact — never request_id — with explicit before_snapshot::text /
after_snapshot::text casts. No COUNT, OFFSET, SELECT *, join, lock or write
is used and no new index is added.

Snapshots project under the user-confirmed A2 policy: only the keys status,
revision and reasonCode are admitted from a stored object, each type- and
range-checked (revision within 0..Integer.MAX_VALUE before any int
conversion); every other key, including enc ciphertext envelopes, is
ignored. A null snapshot means either no stored snapshot or no safely
projectable redacted view; redacted information loss is accepted. Arrays,
zero-admitted objects, wrong-typed admitted values and out-of-range
revisions project to JSON null, never to a 500 and never to raw content.
Scalar contract violations and order corruption remain 500. RATE_LIMITED is
declared in the frozen problem union but never emitted, exactly as in PA44.

The operations boundary filter admits only the exact canonical GET equality
with its ERROR branch byte-identical; the customer boundary filter gains
only the same exact GET pass-through equality. PA42 remains the current
provisioning boundary and PA45A the current identity graph: V001–V020, the
449-tuple oracle, seven logins and twelve membership edges are unchanged.
PA45 adds no migration, grant, identity, role, membership, pool, index,
schema or contract change and no business, audit, Outbox or idempotency
write on any path. AUDIT_READ, AUDIT_READ_DENIED, SECURITY_SENSITIVE_READ
and SECURITY_REDACTION_BLOCKED persistence is deferred to the later audit
access-event work unit; docs/17 stays unchanged.

Validation inventory is measured from source/CI/POM/XML rather than inferred
from route count. Execution status and exact measured results belong to the
PA45 implementation artifact; this capability description is not a
production-readiness claim. Production provisioning, key custody/rotation,
TLS and live validation remain Platform/Security/Operations responsibilities
and are NOT EXECUTED here.


## PA46 Current Provisioning Boundary — 2026-11-30

This section supersedes the PA42/PA45A numeric provisioning counts without rewriting their historical-in-place statements. Current provisioning requires exactly **21** successful migrations through V021 and **450** effective ACL tuples. Customer privileges remain **92**: seven schema USAGE plus 85 column SELECT grants.

V021 adds exactly **+1** `operations_iam_role` routine EXECUTE versus PA42: `audit.append_access_event(uuid,timestamp with time zone,text,text,uuid,text,text)`. This is not a customer grant. The seven logins, 12 membership edges and eight Operations SET edges are unchanged; `audit_reader_role` remains SELECT-only on `audit.audit_fact` with no access-event table privilege. PUBLIC and runtime direct table access are revoked; default ACL safety remains empty.

`JooqOperationsAuditAccessEventAppender` uses a dedicated guarded read-write transaction after the unchanged read-only audit transaction, on the same four-connection read pool and read feature flag. Successful pages (including empty pages) and the five frozen denials append one trace-identified, fingerprint-bound event; exact replay returns the same id and changed content conflicts. Exact-route authentication denials commit a SERVICE/null-actor event before the original 401. Any append failure suppresses the page/original denial and returns sanitized 503; flag-off credential probes also fail closed 503. Wrong routes/methods and infrastructure faults create no event. Access events never recursively append audit facts.

Operator signal: `OPERATIONS_AUDIT_ACCESS_APPEND_FAILED` WARN contains only a fixed failure classification, never tokens, actor ids, trace content or SQL. Sequential pool borrowals can increase latency and fail closed under saturation; this is not a hard five-second HTTP SLA. Retention/purge belongs to Q13 Operations/Backend; capacity belongs to the growth/capacity unit; sustained unauthenticated probe amplification and starvation belong to Security + Operations; metric/alert integration belongs to observability/security-operations. No limiter, queue, second pool, retention implementation or production-readiness claim is added here.

<!-- PA51 BEGIN -->
## PA51 Current IVR Inbound Resolve Boundary — 2026-12-18

The only new operation is raw exact `POST /api/v1/ivr/inbound/resolve`, with no query/path aliases. Web is opt-in. Persistence separately requires profile `persistence`, `onecall.ivr-inbound.enabled=true` and external `onecall.ivr-inbound.datasource.url`, `.username`, `.password`. Default bootstrap creates no inbound pool. The separate NOINHERIT LOGIN must reach exactly `ivr_role`, `subject_number_role`, `entitlement_metering_role`; no elevated attributes, admin option, object ownership or direct ACL is accepted. Both owner collaborators share one inbound connection and transaction, with witness checks and literal role restoration.

Trusted transport/body/node/line attribution, mTLS/signature/timestamp/nonce verification, canonical caller/access facts and SERVICE UUID are external IVR/Security/Platform inputs (Q7/Q15/Q25). Compatible PHONE_NUMBER/D06 cipher, independent canonical-number HMAC, IVR_DECISION/D08 cipher/key retention and approved consent/prompt/allocation/cutoff inputs are external owner prerequisites. Missing/ambiguous/unavailable capability fails closed; no permissive verifier, algorithm, default quota or provisioning recipe is shipped. An explicitly verified callerless observation can freeze REJECT/CALLER_UNTRUSTED; absent verification capability is 503, never a callerless decision.

V024 is the exact authorized callerless-parent migration: `V024__ivr_callerless_rejected_call.sql`, description `ivr callerless rejected call`, 529 bytes / 13 LF lines, signed Flyway line CRC32 `-286515914`, LF SHA256 `5e2f224d9bbae17532e4722fc08fdd31e2269e57d345c680202f64e4eb8ae006`. Apply V023→V024 before enabling the application; current history requires all 24 migrations and the unchanged 452 ACL tuples. Retain V024 when rolling the application back; no reverse migration or ACL change is authorized.

V024 enforces caller triplet counts 0/3 and permits absence only for terminal REJECTED calls. It does not attest ingress origin or require a reciprocal decision. `DefaultIvrInboundResolveService` is the sole authorized callerless writer and commits one verified real REJECTED session, terminal CALLER_UNTRUSTED call and immutable decision atomically. Shared-role capability is not authorization for another writer. No fabricated caller, login, account, activation, consent, trial, task or reservation is created for this branch.

PA25 apply/check is defined for its own four-slot graph and twelve membership edges. It must run **before or independently of provisioning the separate PA51 LOGIN** (and without other separate-login edges touching that graph). After that LOGIN exists, its three external edges are not admitted by PA25's unchanged topology oracle: on an otherwise valid database expect `PA25_TOPOLOGY_REJECTED`, not a post-provisioning green PA25 claim. The PA51 application startup/current-transaction validator is authoritative for that separate credential; it does not replace PA25's history/ACL evidence. Preserve the pre-provisioning PA25 evidence and independent current migration/ACL checks; do not pass the PA51 LOGIN as a fifth/fallback slot, omit a failure, grant extra edges or relax PA25. The identical sequencing statement and negative-evidence obligation belong in backend README and the runbook's new current PA51 section, leaving historical sections intact.

On a disposable validation database, retain successful PA25 apply/check evidence before adding the separate exact-three-role PA51 LOGIN. After adding only those three edges, unchanged PA25 check **and apply** must fail `PA25_TOPOLOGY_REJECTED` without partial ACL/history/membership mutation. PA51 startup/current-transaction admission must independently accept the exact credential and reject missing/extra/admin/inherit/wrong-role drift. This is an operator evidence obligation; these instructions do not provision a production credential or claim production execution.

Replay checks the exact immutable call/session/current binding and semantic fingerprint before all effects and returns the stored decision without expiry renewal or a second reservation. Dial requires one database-time conditional claim, reciprocal link and HELD reservation in one transaction. Expected denial rolls back the tentative savepoint; technical failures roll back the whole transaction. The internal authenticated dial response may carry the callee; persisted ordinary snapshots/audit/Outbox omit full numbers, ciphertext and HMAC. No real switch/B-leg or production readiness claim is made.

Current inventory: 24 migrations, 27 resources, 419 production Java files / 446 main files, 291 test Java files; Surefire 168 classes / 1478 methods and Failsafe 65 / 944, 2423 annotation lines and 65 explicit IT includes. These are required inventories; execution status is recorded only in the PA51 implementation artifact.

```bash
./mvnw -B -ntp -Dtest=IvrInboundResolveWebTests,IvrInboundResolveConfigurationTests,IvrInboundResolveBoundaryTests,IvrInboundResolveServiceTests,IvrInboundResolveSemanticsTests,IvrInboundDecisionCodecTests,JooqIvrInboundResolveRepositoryTests,IvrSubjectIdentityTests,IvrCallUsageReservationTests test
./mvnw -B -ntp -Pcontainer-smoke -Dit.test=IvrInboundResolveIT,IvrInboundResolveConcurrencyIT,IvrInboundResolveRollbackIT,IvrCallerlessRejectedCallSchemaIT verify
./mvnw -B -ntp clean test
./mvnw -B -ntp -Pcontainer-smoke verify
```

R6 callerless direct-writer inventory and bounded committed-state diagnostics belong to Database/IVR/Backend at the release integration gate; Database/SRE own execution/completeness. See the current PA51 section of the PA25 runbook. Unapproved writers or a nonzero/unknown scan block deployment. External Q1–Q3 trust/policy/keys/credentials remain deployment prerequisites.
<!-- PA51 END -->

## PA50 Current Outbound-Call Task Cancellation Boundary — 2026-12-10

This PA50 overlay is current and supersedes the PA50 S1 and PA49 runtime,
provisioning and inventory assertions. PA49 is the predecessor; its complete
overlay and the PA46/PA45A/PA42/PA36 text remain historical-in-place, verified
by exact inverse reconstruction and independently pinned historical hashes.
The `<!-- PA36 HISTORICAL BODY -->` marker and historical body are preserved.

Current provisioning requires **23** successful migrations through
`V023__outbound_task_cancel_identity.sql`, **452** monitored ACL tuples,
including IVR **108** and customer **92 unchanged** (seven schema USAGE plus
85 column SELECT). Seven PA25 logins, twelve membership edges, eight
Operations SET edges and the four external-name inputs are unchanged.
Current PA25 LF SHA256 is
`8e6b7df6b00e7a5eec9e0e19ecde6157c19a7f30b5c4a2456e88004b57f51c6c`.
Apply V023 before current PA25 apply/check; earlier history/ACL targets fail
closed. PA25 does not provision the separate outbound-task LOGIN.

V023 is 4,487 bytes, signed CRC32 **-572904005**, LF SHA256
`f797f04e10e7d764f63f98227b9b2b69d540f56482921e94d6815c9db032ed28`.
It adds only nullable `cancel_idempotency_key` and
`cancel_request_fingerprint`, three validated checks (paired nullability,
1–512 nonblank key, lowercase 64-hex fingerprint), and the partial unique
index `uq_outbound_task_cancel_idempotency` on
`(created_by_account_id,cancel_idempotency_key)` WHERE the key IS NOT NULL.
The invoker guard admits setting the pair only on exact PENDING→CANCELLED
with both old values NULL and both new values non-NULL, preserves immutable
and terminal guards, rejects supplied cancel identity on INSERT, and enrolls
the trigger for BEFORE INSERT OR UPDATE. The only added grants are the two
cancel-column UPDATE grants to `ivr_role`; no role graph or append privilege
is added. Existing legacy CANCELLED/null rows gain no fabricated identity.

The scoped routes are `POST /api/v1/customer/outbound-call-tasks`,
`GET /api/v1/customer/outbound-call-tasks/{taskId}` and
`POST /api/v1/customer/outbound-call-tasks/{taskId}/cancellations`.
GET/cancel admit only the raw 1–64 ASCII unreserved taskId segment; legacy
IDs outside that transport remain immutable and unaddressable, without
normalization, alias or fallback. Current creator/workspace access checks
precede cancellation replay and key conflict decisions. The cancel key is
account-scoped in its own namespace. Exact task/key/fingerprint replay returns
200 from the persisted CANCELLED projection with fresh serverTime, no write,
event or TTL renewal. A key bound to another task, or a different key or
fingerprint on an associated target, returns 409 TASK_CONFLICT before expiry
housekeeping. Without a stored pair, terminal/CLAIMED and legacy
CANCELLED/null return 409 OUTBOUND_TASK_NOT_CANCELLABLE.

Only unexpired PENDING can become CANCELLED: the database-time conditional
update writes the pair and terminal projection, increments revision once,
and atomically appends one TASK_CANCELLED Outbox event. Expired PENDING
converges to EXPIRED without storing a cancel association and without
emitting an expiry Outbox event, then returns NOT_CANCELLABLE;
deadline equality is not cancellable. GET expiry is projected without DML.
Unique-index cancellation races roll back the whole transaction and return
sanitized conflict. Uncertain-commit recovery rechecks authority and durable
state without mutation resend. No phone decrypt, real call, call/claim/
evidence/reservation/scheduler mutation or unrelated business write occurs.

Persistence remains an explicit `persistence`-profile opt-in with
`onecall.outbound-task.enabled=true` and externally supplied
`onecall.outbound-task.datasource.url`, `.username` and `.password`.
A separately provisioned LOGIN must have exactly three SET-reachable roles:
`ivr_role`, `subject_number_role`, `activation_consent_role`; Operations is
not a credential fallback. Catalog identity is checked at startup and before
each transaction. Security owns the approved PHONE_NUMBER/D06 encryption
provider, keys, key-state and audit integration; missing/ambiguous providers
fail closed. Telephony/IVR owns trusted
`onecall.outbound-task.access-number-masked` configuration and future
cooperating claim/call writers. Platform/Database/Security/Operations own
external credentials, TLS/pg_hba, deployment, rotation, pool drain and old
session policy. Source/static checks do not establish these live boundaries:
production/live readiness is **NOT CLAIMED**.

Current source inventory: **159/1424 Surefire + 61/904 Failsafe**, 2328
ordinary methods, **2329 annotation lines**, **276 test Java** files and
**61 POM includes**. There are 393 production Java files and **26 resources**
(including 23 migrations), with 419 production/resource manifest entries.
These are inventories, not full-runtime execution evidence. PostgreSQL16,
embedded HTTP/full Testcontainers, packaged JAR and final Controller runtime
gates remain pending; no S3 acceptance, review pass or hosted CI green is
claimed.

## PA49 Current Provisioning and Trial-Policy Write Boundary — 2026-12-04

This PA49 overlay supersedes earlier current numeric boundaries without rewriting them: PA25 now requires exactly **22** successful migrations through V022 and **450** monitored ACL tuples. Customer privileges remain **92** (seven schema USAGE plus 85 column SELECT); seven logins, twelve membership edges and eight Operations SET edges remain unchanged. The independent entitlement delta is four owner-issued, non-grantable UPDATE column tuples (granted_seconds, valid_days, snapshot, snapshot_sha256), eight total with V006's existing four; it is not monitored454. No append privilege or role graph is added.

V022__operations_trial_policy_drafts.sql is 3,487 bytes, Flyway signed CRC32 **-1778894221**, LF/raw SHA256 **b54a022c6afd98192136c6dc47e8010614799cafc79139cde4eb118f77352f8b**. It permits null draft publishers, validates published publishers, adds the NOT VALID draft-shape check, and re-enrolls the named invoker guard as BEFORE UPDATE OR DELETE without changing its owner, identity or search path. Legacy rows are not certified canonical or globally validated.

The four ADMIN-only operations are create draft, replace draft, publish and disable, on the existing canonical trial-policy routes. JooqTrialPolicyWriteRepository uses the existing Operations connection and enlisted transaction/witness: IAM reads current authority only; entitlement_metering_role owns policy DML and audit.append_fact/platform.outbox_append. Create/replace append one audit fact per change and no Outbox; publication/disable append their redacted facts and required Outbox events atomically. State-only published no-ops and conflicts precede canonical snapshot validation; any actual mutation requiring a noncanonical audit snapshot fails closed with sanitized 503 and zero DML/facts. Advisory/affected-row locking, canonical content integrity and no-write uncertain-commit recovery remain mandatory.

Final source inventory is 368 production Java files, 263 test Java files and 25 resources, including 22 migrations; the latest production/resource manifest has 393 entries. Required Surefire inventory remains 151 classes/1360 methods and Failsafe 57/856 (208/2216 total, 2217 annotation lines including the historical comment, 57 POM IT includes). These are inventories, not claims of runtime execution.

Application rollback retains V022; no automatic down migration, legacy cleanup or global VALIDATE is authorized. The existing FIRST-TRIAL issuance/activation implementation and existing grants remain unchanged. This foundation and its documentation do not establish deployment readiness, live acceptance, independent M1/M2 acceptance or real-data validation; Database/Security own census/ACL evidence and SRE/Platform own operational readiness.

## PA50 S1 Current Outbound-Task Runtime Boundary — 2026-12-09

PA50 S1 adds only `POST /api/v1/customer/outbound-call-tasks` and explicit
creator/workspace-scoped `GET /api/v1/customer/outbound-call-tasks/{taskId}`.
It adds no migration, database role, grant or provisioning change. The
default application remains non-web and creates no outbound-task pool; web
routes are enabled separately and fail closed until their verifier and
customer session are available.

Persistence is an explicit `persistence`-profile opt-in with
`onecall.outbound-task.enabled=true` and externally supplied
`onecall.outbound-task.datasource.url`, `.username` and `.password`. The
credential must be a separately provisioned LOGIN whose SET-reachable role
set is exactly `ivr_role`, `subject_number_role` and
`activation_consent_role`; the Operations credential is not a fallback.
Catalog identity is checked on startup and before each transaction. Phone
encryption provider/key material and the trusted masked
`onecall.outbound-task.access-number-masked` setting are external deployment
inputs; missing, ambiguous or invalid dependencies fail closed. No
production-readiness claim is made. Same-key replay is read-only; GET expiry
is projected using database time without task DML. Only the raw 1–64 ASCII
unreserved taskId segment is addressable; legacy IDs outside that transport
remain immutable and unaddressable.

<!-- PA36 HISTORICAL BODY -->

# onecall-runtime（PA0–PA9 foundations / PA10-S1 query / PA11-S1 and PA12 customer API）

## PA31 Current Runtime Boundary (V017)

PA31 adds only `createCustomerSubjectActivation`, `POST /api/v1/customer/subjects/{subjectId}/activations`. The closed body has exactly `activationEventId`, `decision`, `policyCode`, `policyVersion`, `promptVersion`, `contentSha256`; body event identity, not an Idempotency-Key header, controls replay. Verified sessions alone supply account, WEB/MINIAPP channel and selected personal/organization workspace. ACTIVE lifecycle and matching subject ownership are reread under the frozen lifecycle advisory locks; organization access requires an ACTIVE membership in ADMINISTRATOR, MEMBER, EVIDENCE_MANAGER or AUDITOR.

Persistence is explicit opt-in: profiles `web,persistence`, `ONECALL_ACTIVATION_COMMAND_ENABLED=true`, and dedicated `ONECALL_ACTIVATION_COMMAND_DB_URL`, `ONECALL_ACTIVATION_COMMAND_DB_USERNAME`, `ONECALL_ACTIVATION_COMMAND_DB_PASSWORD`. There are no credential defaults. One writable READ_COMMITTED command pool initializes UTC and owns three-attempt REQUIRES_NEW transactions. Its non-inherited LOGIN must externally receive exactly SET memberships for `activation_consent_role` and `entitlement_metering_role`; entitlement owner scopes are MANDATORY on that same manager/DSL/connection and restore/assert activation role before local work. PA25 does not provision this login. Credentials, TLS, rotation and policy publication remain external deployment prerequisites.

The sole enabled/published FIRST-TRIAL snapshot must contain top-level string `policyCode`, `promptVersion`, lowercase-hex `contentSha256`; version identity is positive decimal `version_no` (optional snapshot `policyVersion` must match exactly). There is no fallback, publisher or seed. Absent/stale/malformed metadata returns CONSENT_REQUIRED without writes. The existing function is the sole fresh-issuance policy-selection authority.

ACCEPT atomically appends consent, advances INACTIVE to ACTIVE once and issues/reuses the permanent original trial. Success has exactly six fields and a two-field trial; units/expiry come from stored original grants, never today's policy. Later ACTIVE events append consent without duplicate transition/trial. Exact authorized replay returns the immutable event-time descriptor, even after policy replacement or Operations suspension; it is history, not live-state projection. New valid ACCEPT on SUSPENDED is 403 FORBIDDEN with zero writes. DECLINE commits only a replayable refusal consent and then returns 409 ACTIVATION_CONSENT_DECLINED. Both decisions append zero decision audits. Only a new transition emits the frozen activation Outbox; the existing trial function owns its own new-grant Outbox. Technical failure rolls back the whole attempt.

Candidate source/CI inventory is 59 Surefire classes/520 methods plus 25 Failsafe classes/404 methods = 84/924; annotation scan925 includes the one historical comment, POM25. OpenAPI, docs14/docs15 and all17 migrations remain frozen; no V018, grant, dependency, production session verifier/provider/KMS, UI, IVR, Operations lifecycle or live acceptance is delivered. This statement does not claim review acceptance, CI success or production readiness.

Validation from `backend`: Java21/Maven3.9.9 `test-compile`; focused unit classes `CustomerSubjectActivationsWebTests,CustomerSubjectActivationServiceTests,ActivationTrialServiceTests,CustomerSubjectActivationConfigurationTests,CustomerSubjectActivationBoundaryTests` plus the six architecture regressions named in the accepted plan; PostgreSQL16 `-Pcontainer-smoke -Dit.test=CustomerSubjectActivationsIT,ActivationCommandRoleLeastPrivilegeIT verify`; then independent full clean-container/source=CI=XML/JAR/firewall/OpenAPI validation. Docker denial does not permit skipping implementation or calling integration tests passed. Child outcomes and Controller-deferred gates are recorded in `../docs/gateflow/pa31-customer-subject-activation-foundation-s1-implementation.md`.

## PA30 Historical Boundary


## PA30 Current Runtime Boundary (V017, Candidate)

PA30 adds only `POST /api/v1/customer/subject-claims` (`createCustomerSubjectClaim`). The verified customer session supplies the account and must select a personal workspace. The closed body contains only `subjectId`, `bindingId`, `verificationMethod`, `verificationProofId`; exactly one opaque 1–128-code-point `Idempotency-Key` is the immutable claim request ID. The response is only `claimId`, `status`, `subjectId`, with `verifiedAt` present only for ACCEPTED. Initial durable denials use problems; an exact permitted replay returns its first stored outcome, including REJECTED/CONFLICT without a timestamp. Only `CLAIM_RISK_BLOCKED`, `CLAIM_REPLAY_CONFLICT`, `CLAIM_CONTEXT_CONFLICT` are domain 409 codes. Missing/inactive current account or nonpersonal workspace is FORBIDDEN; malformed input/proof or unresolved subject/binding is VALIDATION_FAILED. Problems and results are no-store and omit private reference/provider facts.

The default is fail-closed 503 after authentication and validation: there is no production proof verifier or reference cipher. Enabling the command requires profile `persistence` (HTTP also requires `web`), `onecall.subject-claim-command.enabled=true` / `ONECALL_SUBJECT_CLAIM_COMMAND_ENABLED=true`, and all three dedicated properties `onecall.subject-claim-command.datasource.url`, `.username`, `.password`, mapped respectively from `ONECALL_SUBJECT_CLAIM_COMMAND_DB_URL`, `ONECALL_SUBJECT_CLAIM_COMMAND_DB_USERNAME`, `ONECALL_SUBJECT_CLAIM_COMMAND_DB_PASSWORD`. No customer-query, sharing, default or administrator credential fallback exists. Production credentials, provisioning, SMS/WeChat/caller/manual-review providers and KMS remain undelivered.

Subject-number owns the published `customer-subject-claim-command` interface and all SQL. Each of at most three whole attempts uses one READ_COMMITTED/REQUIRES_NEW transaction, `SET LOCAL ROLE subject_number_role`, exact role assertion and the same transaction-bound pool connection for local proof/cipher calls, reads, writes and audit. Locks are canonical number advisory, requested subject advisory, subject FOR UPDATE, binding FOR SHARE, ascending risk rows FOR SHARE, then authenticated account advisory and plain account read. Current lifecycle predicates and OPEN risk preempt every stored success. Immutable row subject/account/null-organization/method identity is checked before any stored-reference open. Logical decoded fields, never randomized ciphertext equality, determine replay/duplicate identity. No network/provider side effect is allowed under locks. Only the two named uniqueness constraints and serialization/deadlock failures can retry after complete cleanup.

Fresh acceptance appends one immutable claim and sets ownership only when both owner columns are null, with revision+1/time atomically. Exact duplicate/replay adds only safe audit; changed duplicate context appends CONFLICT. No transfer, repair or adjacent business write occurs. Audit uses the existing same-connection `audit.append_fact` with exactly reason/outcome/riskEvaluation snapshot keys; audit failure rolls everything back. Existing subject-number ACLs are reused and are broader than a newly invented claim-only role; no new grant or role graph is delivered.

Candidate inventory: 54 Surefire classes / 468 methods + 23 Failsafe classes / 370 methods = 77 classes / 838 methods; 839 annotation lines include the one historical comment; 23 explicit POM includes, 14 modules, 43 customer internal files, **17 unchanged migrations** and unchanged OpenAPI. Mandatory commands are focused 51 Surefire methods, existing boundary regressions, `test-compile`, full default `clean verify`, focused PostgreSQL16 `-Pcontainer-smoke -Dit.test=CustomerSubjectClaimsIT,SubjectClaimRoleLeastPrivilegeIT -DfailIfNoTests=false verify`, full `clean -Pcontainer-smoke verify`, OpenAPI `npm ci && npm run check:s3`, and the plan §10.2 exact source/CI/XML/JAR/dependency-firewall extractor with nonempty JAR index/dependency-list prerequisites. Preserve staged firewall **82 / 116** adversarial totals.

Use `./mvnw -B -ntp` normally. The approved retry environment instead uses `JAVA_HOME=/opt/jdk21 PATH=/opt/jdk21/bin:/usr/local/bin:/usr/bin:/bin /opt/maven-3.9.9/bin/mvn -B -ntp` from `backend`, without changing the CRLF wrapper. Child-sandbox PostgreSQL/Failsafe/full-container/JAR/firewall/XML **NOT RUN** labels are historical child evidence, not the current implementation-validation state: Controller completed focused **34/34**, clean full-container **838 tests /77 classes**, exact source=CI=XML inventory, packaged JAR smokes/firewall **116**, OpenAPI **s3**, and frozen20 raw/LF and exact scope checks; see section 13 of `../docs/gateflow/pa30-customer-personal-subject-claim-foundation-s1-implementation.md`. The bounded review-fix rerun status and Controller follow-up are recorded separately in section 14. Real production proof verification, reference cipher/KMS, credentials/provisioning and live acceptance remain deferred. These results do not claim code-review/PR approval or production readiness.

## PA29 Historical Runtime Boundary (V017)

This current boundary supersedes PA28 V016 and all older current capability/history/inventory statements below; their evidence remains historical. PA29 adds only `GET /api/v1/customer/evidence` / `listCustomerEvidence` and `GET /api/v1/customer/evidence/{evidenceId}` / `getCustomerEvidence`. OpenAPI and V001–V016 remain byte-frozen. Existing customer endpoints retain their prior contracts.

Exact safe shapes: page has only `items`, `nextCursor`, `hasMore`; summary has only `evidenceId`, `subjectId`, `status`, `sourceType`, `capturedAt`, `consentVersion`, `createdAt`, `artifactRoles` (always present, including `[]`). Detail has only `evidenceId`, `subjectId`, `status`, `sourceType`, `capturedAt`, `consentVersion`, optional `solidifiedAt`, `artifacts`; **detail has no `createdAt`**. Each artifact requires `artifactRole`; optional `mimeType`, `sizeBytes`, `validatedDurationSeconds`, `sha256` are omitted when absent, not fabricated. `capturedAt` is the validated immutable `identity_at_capture.capturedAt` scalar, never live identity or snapshot fallback. All four statuses PENDING, SOLIDIFIED, QUARANTINED, FAILED are visible; detail re-reads current facts. Artifacts order ORIGINAL then DERIVED, then hash/size/MIME; duration is authoritative only for ORIGINAL with a unique validated source/media match, never DERIVED.

Only the verified session supplies account/workspace authority. Personal scope matches subject `owner_account_id`; selected organization scope matches `owner_organization_id`, requires ACTIVE account/organization/membership and accepts ADMINISTRATOR, MEMBER, EVIDENCE_MANAGER, AUDITOR. Inactive lifecycle is FORBIDDEN 403. Missing/unowned/foreign-workspace/other-subject detail is uniform NOT_FOUND 404. Any OPEN risk on any binding, regardless of binding status, of **any accessible subject having evidence** denies the **whole list with 403 before pagination**, including off-page subjects; owned subject without evidence does not deny the list. Detail checks requested subject risk after ownership. Malformed UUID/limit returns 422; malformed/tampered/context-replayed cursor returns 400; unsupported methods/aliases/extra route segments return 404. Authentication precedes input parsing; ignored query/header/body selectors never grant authority. Unrepresentable persisted detail facts fail closed as 404, list facts as sanitized 500; dependency/completion failure is sanitized 503.

Stable keyset order is `createdAt DESC, evidenceId DESC` using PostgreSQL UUID order, fetch limit+1, next anchor from the last returned item; tail has `nextCursor: null`. Default limit 20, inclusive 1–100. HMAC-SHA256 cursor binds version, fixed evidence endpoint, verified account, workspace type/organization, fixed sort and anchor; limit is deliberately not cursor-bound; no offset/count or cross-request snapshot promise. Explicit independent `onecall.customer.evidence.cursor-hmac-key` must be canonical base64 of exactly 32 bytes; there is no production default. Key/service resolution stays lazy after structural input validation; detail never resolves the cursor key.

Customer composes only named `customer-subject-query` and `customer-evidence-query` owner interfaces. Lifecycle, ownership, all-binding risk and batched safe facts share one customer-role **read-only REQUIRES_NEW / REPEATABLE_READ** transaction/connection; no N+1 or business/event/audit/outbox writes. Pool state and suspended transactions restore on success/failure. Authorization is application predicates plus exact ACLs, not RLS or linearizable revocation: later committed changes govern the next request.

V017 is privilege-only: **19** owner-issued column SELECT tuples, no grant options: `evidence_record(id,status,source_type,source_ref_id,identity_at_capture,consent_version,created_at,solidified_at)` (8), `evidence_artifact(evidence_id,artifact_role,media_object_id)` (3), `media_object(id,mime_type,size_bytes,sha256)` (4), `recording(id,status,media_object_id,validated_duration)` (4). All grantors are `evidence_owner`, grantee `customer_iam_role`. Arithmetic: **269 + 19 = 288 = customer53 + evidence16 + others219**; customer53 = 6 schema USAGE + 47 column SELECT, target pair50→69. No new table SELECT, writes, routines, sequences, schema CREATE, roles, memberships or pools. The JSONB column grant makes full capture JSON readable at the raw-role boundary: scalar-only SQL/output/logging is a trusted-application Security/Database residual, **not JSON-path security**.

Apply/Flyway-validate V001→V017 before current PA25 apply/check: exact **17** successful SQL history rows, V016-only rejected. V017 raw SHA256 `57f1cac30dabdaee3e08fd43baaf6e696b453473ee8753f4c5da44cb0ecafbad`; Flyway checksum **-41822162**. Replay accepts only exact V016 pre-state or complete V017 final state; partial/widened/wrong-grantor/grant-option/history drift rejects atomically without PA25 repair. Six logins/seven effective roles/four membership edges and credential/provenance/owner/PUBLIC/default-ACL invariants remain unchanged.

Required source=CI=POM=XML inventory is **49 classes / 417 Surefire + 21 / 336 Failsafe = 70 / 753**, 76 additions (42/34), annotation lines **754** with one historical comment, **21** exact Failsafe includes. Execution outcomes and any NOT EXECUTED gates belong to `docs/gateflow/pa29-customer-evidence-read-foundation-s1-implementation.md`, not an inferred pass from these requirements.

No media bytes/playback/download/URLs/storage/crypto references, share credentials/operations, live identity, snapshot/event payloads, lifecycle mutation or session issuance is added. External production credentials, TLS/pg_hba, migrator custody, deployment/rotation/pool drain/session invalidation and Q17/Q23 remain Platform/Database/Security/Operations work: **NOT EXECUTED; production/live readiness NOT CLAIMED**.

## PA28 Historical Runtime Boundary (V016; superseded by PA29 V017)

This boundary supersedes all older current-runtime capability, history and inventory claims below; historical model/catalog evidence remains unchanged. Only `GET /api/v1/customer/subjects/{subjectId}` / `getCustomerSubject` is added: success contains exactly `subjectId`, `activationStatus`, `evidenceCount`, `orderCount`. OpenAPI and V001–V015 remain byte-frozen. Optional `numberMasked`, `trial`, `consentRequirements` are absent, including nulls; `claimState` is not a schema field. Larger operation prose does not authorize those future projections.

Authority comes only from the verified session's account and selected workspace. ACTIVE account is required. Personal access requires matching `owner_account_id`; organization access requires matching `owner_organization_id`, ACTIVE organization/membership and ADMINISTRATOR, MEMBER, EVIDENCE_MANAGER or AUDITOR. Missing/unowned/foreign-workspace subjects return the same NOT_FOUND after lifecycle checks; inactive contexts are FORBIDDEN. After ownership, any OPEN risk on any binding of the subject is FORBIDDEN, regardless of binding status; absent risk is not OPEN. No client owner/workspace/role selector is authoritative. Extra query/body inputs are ignored; malformed full UUID values return 422, extra path segments/unsupported methods 404. Null owner/service results are INTERNAL, not not-found.

Activation uses the existing owner projection, defaulting to INACTIVE without insertion. Evidence counts every `evidence_record` for the subject, all statuses. Orders count all statuses for that subject: personal requires purchaser account equality AND NULL organization; organization requires selected organization equality, regardless of purchaser. Counts disclose no row content/media. Lifecycle, ownership, all-binding risk, activation and counts execute on one customer-role read-only REQUIRES_NEW / REPEATABLE_READ snapshot; commit/completion failures return sanitized 503, including the empty/not-found path. This is not RLS or linearizable revocation and adds no business writes.

Owner seams remain in subject-number (`customer-subject-query`), evidence and catalog/order (`customer-subject-count-query`); customer orchestrates without owner-internal SQL. Existing activation seam is reused. V016 is privilege-only and adds exactly **8 = 2 schema USAGE + 6 column SELECT** owner-issued/no-grant-option tuples: USAGE on evidence/catalog_order; SELECT `subject_number.subject_risk_state(caller_number_binding_id,state)`, `evidence.evidence_record.subject_id`, and `catalog_order.customer_order(subject_id,account_id,owner_organization_id)`. Customer becomes **34 = 6 schema + 28 column**; evidence remains **16**, other roles **219**, independent seven-effective-role PA25 oracle **269**. No table SELECT, ciphertext/HMAC, claim/consent/trial reads, routines/sequences, writes, schema CREATE, grant options, new roles or pools. Predicate-column raw reads remain sensitive within the trusted-application boundary.

Apply and Flyway-validate V001 → V016 before current PA25 apply/check. Exactly sixteen successful SQL rows with exact rank/version/script/description/checksum are required; V014/V015-only is rejected. V016 `V016__customer_subject_detail_read_privileges.sql` has Flyway checksum **1669606497**. Replay accepts only exact clean V015 pre-state or complete V016 final state; partial/widened/wrong-grantor/grant-option states fail without repair. Six logins / seven effective roles / four edges remain LQ→sharing, LC→customer, LW→command and evidence, with ADMIN FALSE / INHERIT FALSE / SET TRUE; direct login boundaries, OIDs, credential verifiers, provenance, owners, PUBLIC/default ACLs and unrelated privileges are preserved.

Required inventory: **44 classes / 375 Surefire + 19 / 302 Failsafe = 63 / 677**, annotation-line scan **678** (one historical comment), nineteen exact Failsafe includes; 64 new named tests preserve all 613 baseline identities. Prefix-pinned PostgresContainerIT/PA26/PA27 security checks remain historical; only explicit latest upgrades use V016/current PA25. Execution evidence, not these requirements, is recorded in `docs/gateflow/pa28-customer-subject-detail-read-foundation-s1-implementation.md`.

External production connection, credential assignment, TLS/pg_hba, migrator/comment custody, deployment/rotation/pool-drain/session-invalidation acceptance and Q17/Q23 remain Platform/Database/Security/Operations residuals: **NOT EXECUTED; production readiness NOT CLAIMED**.

## PA27 historical (V015; superseded by PA28 V016)

Historical-only notice: the following PA27 statements, numbers and commands describe V015, not the current V016 runtime. Current PA25 requires V001→V016 as specified above.

This section supersedes the following PA26 V014 section, its capability rows, history prerequisites and inventory claims, and all older current customer-capability claims. It does not change the structural/business/security model or unrelated roles. V001–V014 and OpenAPI remain byte-frozen. Apply and validate V001 → V015 before current PA25 apply/check: exactly fifteen successful SQL history entries with independent exact script/description/checksum/rank validation are required; V014-only is rejected. V015 is privilege-only, transactional and replayable only on the exact clean pre-state or complete final state; partial, widened, wrong-grantor or grant-option states fail without repair.

Customer has **26 = 4 schema USAGE + 22 column SELECT** explicit owner-issued/no-grant-option tuples. Retained V014 reads are `customer_iam.customer_account(id,display_name,status)`, `organization_access.organization(id,display_name,status)` and `organization_access.organization_membership(organization_id,account_id,role,status)` plus USAGE on those two schemas. Exactly **14 = 2 schema + 12 column** additions are:

| Owner and grantor | Exact addition to `customer_iam_role` |
| --- | --- |
| `subject_number_owner` | USAGE on `subject_number`; SELECT `(id,owner_account_id,owner_organization_id,real_name_status,created_at)` on `subject_number.business_subject`; SELECT `(id,subject_id,number_masked,number_type,status)` on `subject_number.caller_number_binding` |
| `activation_consent_owner` | USAGE on `activation_consent`; SELECT `(subject_id,status)` on `activation_consent.service_activation` |

Evidence remains **16** tuples; the independent seven-effective-role PA25 oracle is **261**, with the other-role **219** unchanged. No table SELECT, number ciphertext/HMAC, claim/risk/consent reads, business writes, routines, sequences, schema CREATE, grant option or privilege outside this delta is added. Existing V014 restrictions remain. Six logins / seven effective roles / four edges remain unchanged: LQ → sharing; LC → customer; LW → command and evidence; three direct logins retain their boundaries. Edge options remain ADMIN FALSE / INHERIT FALSE / SET TRUE; provenance, OIDs, credentials, owners, PUBLIC/default ACLs and unrelated grants are preserved, never repaired or logged.

Only `GET /api/v1/customer/business-numbers` / `listCustomerBusinessNumbers` is added. Verified session account and selected workspace alone select authority. Current ACTIVE account is required; organizations additionally require ACTIVE organization/membership with any of ADMINISTRATOR, MEMBER, EVIDENCE_MANAGER, AUDITOR. Inactive/missing context returns generic 403; active empty scope returns 200 with `items: []`, `nextCursor: null`, `hasMore: false`. Every owned binding is visible for ACTIVE/DISABLED/RETIRED and both number types/real-name states. All INACTIVE/ACTIVE/SUSPENDED activations remain visible; absent activation alone defaults INACTIVE. Seven item fields and three page fields are the frozen masked projection; timestamps and owner IDs are not serialized.

One LC/customer-pool read-only REQUIRES_NEW REPEATABLE_READ transaction sets/asserts `customer_iam_role`, checks lifecycle and runs the owned subject-number query plus one bounded activation batch on the same snapshot. Cleanup restores pooled state. This is not RLS or linearizable revocation: application predicates enforce tenant isolation; a later committed revocation applies on the next request. Order is subject.createdAt descending / native binding UUID ascending; limit defaults 20, range 1–100, fetch limit+1, cursor from last returned row, null on tail; no offset/count or cross-page snapshot promise.

Security/Operations must externally supply `ONECALL_CUSTOMER_BUSINESS_NUMBER_CURSOR_HMAC_KEY`, canonical padded standard base64 of exactly 32 random bytes. The endpoint-only HMAC-SHA256 cursor is canonical 93 bytes / 124 base64url characters, binds account/workspace/order/anchor and has no TTL. The key is mandatory even for first/empty pages; absent/invalid key produces sanitized 503 without eagerly activating unrelated endpoints. All replicas require one consistent key; replacement invalidates prior cursors with CURSOR_INVALID. No live secret is assigned here. Error precedence is route 404 → authentication 401/503 → workspace 503 → limit 422 → structural cursor 400 → key 503 → MAC/scope 400 → lifecycle 403; role failures map 503 and projection failures 500.

Current exact acceptance inventory is **40 Surefire classes / 341 methods + 17 Failsafe classes / 272 methods = 57 / 613**, annotation-line scan **614** (one retained historical comment), **17** explicit Failsafe includes. Existing methods are preserved. `PostgresContainerIT` remains the V001–V013 prefix (64 methods), observing V014/V015 ABOVE_TARGET; twelve PA26 methods remain pinned to V014; latest-chain suites target V015. These are source/CI requirements, not a passing XML or production claim. Actual commands, failures and unavailable validation are recorded in the PA27 S1 implementation report.

Backend/Architecture owns deferred qualified-DSL inversion review; Backend/Database owns representative sort/index EXPLAIN; Security/Database owns the non-RLS limitation. Platform/Database/Security retain Q17/Q23, migration/comment custody, credential assignment, TLS/pg_hba and exclusive administration; Security/Operations retain key distribution/rotation, old-session invalidation and pool drain. Production connection, deployment, credential assignment and live acceptance: **NOT EXECUTED**. Production readiness: **NOT CLAIMED**.

## PA26 Historical Runtime Boundary (V014; superseded by PA27 V015)

Historical-only notice: every capability row, history prerequisite, supersession ledger and inventory claim in this PA26 section describes V014-era evidence only. The preceding PA27 section is the current authority, including fifteen-row history and customer26/global261; no older “current” wording in this section overrides it.

This section supersedes the two target roles' V001–V013 capability claims, not the frozen structural/business model or any other role. Apply/validate V001 → V014 before PA25 apply/check; a V013-only database is rejected. V014 is append-only and privilege-only: no production Java/configuration, role graph, ownership, business object, trigger/function definition, PUBLIC or default-ACL change. No future customer/profile mutation or evidence uploader capability is reserved.

All grants below are explicit owner-issued grants without grant option. There are no target-role table-level grants.

| Role | Schema USAGE only | Exact column SELECT only |
| --- | --- | --- |
| `customer_iam_role` | `customer_iam`, `organization_access` | `customer_iam.customer_account(id,display_name,status)`; `organization_access.organization(id,display_name,status)`; `organization_access.organization_membership(organization_id,account_id,role,status)` |
| `evidence_role` | `evidence` | `evidence.evidence_record(id,subject_id,status,source_type,source_ref_id,identity_at_capture)`; `evidence.evidence_artifact(evidence_id,media_object_id,artifact_role)`; `evidence.media_object(id,sha256,size_bytes,mime_type)`; `evidence.recording(media_object_id,validated_duration)` |

The grantors are `customer_iam_owner`, `organization_access_owner` and `evidence_owner` for their respective objects. Customer has 12 explicit tuples (2 schema + 10 column), replacing 39; evidence has 16 (1 + 15), replacing 42. PA25's independent seven-role oracle is exactly 247 tuples: the other 219 are unchanged. Neither target can read any `auth_identity`, `identity_profile` or `evidence_event` column; evidence cannot read storage locators/keys or remaining recording/record payloads. No INSERT, UPDATE, DELETE, TRUNCATE, REFERENCES, TRIGGER, sequence privilege, schema CREATE, application routine EXECUTE or grant option remains. FOR UPDATE/FOR SHARE are denied. PostgreSQL built-ins are not revoked.

The historical customer `platform`/`audit` USAGE and four append/idempotency routines, three IAM guard EXECUTEs, all three IAM table SELECT/INSERT and fifteen IAM UPDATE-column tuples are superseded by the customer row above. Its seven organization projection columns remain. Evidence's five old table SELECT/INSERT pairs, nine UPDATE columns, five guard EXECUTEs, two append routines, former subject/IVR/entitlement column reads and `subject_number`/`ivr`/`entitlement_metering`/`platform`/`audit` USAGE are removed. Owner fixtures retain ordinary invoker guards and force deferred FK/cycle checks before leaving their owner role; guard definitions are not upgraded to SECURITY DEFINER.

Six logins / seven effective roles / four edges remain: LQ → `sharing_role`; LC → `customer_iam_role`; LW → `sharing_command_role` and separately `evidence_role`; three direct login boundaries remain unchanged. Each edge is ADMIN FALSE / INHERIT FALSE / SET TRUE. SET ROLE authority follows `session_user`: LW command ↔ evidence restoration is allowed; LC cannot enter evidence/command. No additional membership or production Java switch is introduced. Exact PA25 v1 database-OID/role-OID/slot/name provenance is retained; non-NULL externally assigned verifiers are allowed and preserved byte-identically, never printed or cleared. No unmarked-name adoption or broad ACL repair exists.

The current required inventory is 36 classes / 309 Surefire methods + 15 / 246 Failsafe = 51 / 555; annotation scan 556 (one historical comment), fifteen exact Failsafe includes. `PostgresContainerIT` deliberately proves only the V001–V013 historical prefix (64 methods); the twelve-method PA26 suite and every other latest-chain application/provisioning suite prove V014. Counts are requirements, not a substitute for zero-skip XML evidence.

Projection access remains cross-row sensitive, especially `identity_at_capture`; no RLS/tenant boundary or content declassification is claimed. Platform/Database/Security retain Q17/Q23, migrator/comment custody, external login selection, pg_hba/TLS and exclusive administration; Security/Operations retain rotation, old-session invalidation and pool drain. Live production connection, credential assignment, deployment/rotation acceptance: **NOT EXECUTED**. Production readiness: **NOT CLAIMED**.


## Historical PA26 database identity and ACL contract

Historical PA26-only inventory (superseded by PA27 above) is **36 Surefire classes / 309 methods + 15 Failsafe classes / 246 methods = 51 / 555**, with annotation scan **556** (including the one historical comment) and **15** explicit Failsafe includes. These are exact source/CI/POM acceptance counts, not a claim of executed XML or production acceptance. Counts in older checkpoint sections below are historical. Flyway is still test-only with byte-frozen V001–V013 followed by privilege-only V014; there is no runtime migration/provisioning bean.

Use the standalone nonsecret PostgreSQL 16 `psql` contract at `ops/postgresql/pa25-runtime-identities.sql`, outside Flyway resources and the packaged JAR. Its only inputs are exact `mode=apply|check` and nonsecret `sharing_login`, `customer_login`, `command_login`, matching `[a-z_][a-z0-9_]{0,62}`. Connection selection is external. Follow `../docs/operations/pa25-production-database-identity-provisioning-runbook.md` for approved service-profile invocation, ordering, stop/recovery and the external credential/rotation handoff.

The exact current graph is six logins, seven effective roles and four edges. External LQ assumes `sharing_role`; LC assumes `customer_iam_role`; LW separately assumes `sharing_command_role` and `evidence_role`. Every edge is `ADMIN FALSE, INHERIT FALSE, SET TRUE`; do not grant evidence to the command role itself. The other three logins are fixed direct `sharing_public_read_role`, `sharing_admission_role`, `evidence_media_reader_role`, with zero memberships and isolated qualified pools. All six use safe LOGIN/NOINHERIT/non-owner attributes. The four effective service roles remain NOLOGIN with their frozen INHERIT shapes. The former customer/evidence write/routine capabilities are historical and are superseded by the exact V014 projection-only boundary below; database ACLs, not read-only settings, now remove those capabilities. PostgreSQL permits session-wide switching to the same approved target even though the application chooses SET LOCAL.

Activate sharing commands under `persistence` with `ONECALL_SHARING_COMMAND_ENABLED=true`; supply that boundary's credentials through `ONECALL_SHARING_COMMAND_DB_URL`, `ONECALL_SHARING_COMMAND_DB_USERNAME` and `ONECALL_SHARING_COMMAND_DB_PASSWORD`. The activation key uses Spring environment-style property binding.

Initial apply creates only absent external logins and their creation-only shared role comments, then missing approved edges, in one explicit locked transaction. Every existing external login must already have its exact database-OID/role-OID/slot/name-bound `onecall:pa25:v1` marker. UTF-8 byte comparison is independent of collation. Global preflight rejects unmarked collisions, lost/tampered/copied/renamed/restored markers and incompatible roles/settings/ownership/dependencies/history/ACLs before any DDL. There is no adoption, restamping, password change, grant repair or destructive recovery mode. Replay preserves marker bytes/OIDs, passwords, validity and compatible grantors; check makes no persistent changes. Direct-login migration-era provenance remains dependent on protected migration custody, not retrospective PA25 markers or rewritten migrations.

Platform/Database owns the actual PostgreSQL 16 superuser principal, intended cluster/database, exclusive cluster-wide administration and protected role-comment/catalog writers. Nonsecret comments are administrative assertions, not signatures against an authorized forger. Security owns six independent real credentials, distribution, expiry approval, TLS and `pg_hba`; Operations owns evidence, pool restart/drain and rotation/recovery. No password/verifier/endpoint, secret CLI input, usable default, production identity or real deployment is supplied here. The script cannot infer the operator's intended cluster from structural equality. Live runbook rows remain **NOT EXECUTED**; **live acceptance NOT PERFORMED / production readiness NOT CLAIMED**.

`ProductionDatabaseIdentityProvisioningIT` adds exactly twenty ordinary methods with fresh migrated `postgres:16` containers, the real unmodified script, synthetic UUID passwords, TCP authentication/role-boundary probes and fail-closed/no-mutation/redaction matrices. Run `./mvnw -B -ntp -Pcontainer-smoke -Dit.test=ProductionDatabaseIdentityProvisioningIT verify`, then `./mvnw -B -ntp -Pcontainer-smoke clean verify` and the checked-in CI inventory, packaged-JAR smokes and dependency firewall. Java 21, Maven 3.9.9, a working Docker daemon and loopback access are required; environment failure is not success or a skip.

## Historical PA20 internal media data plane

The historical PA20 source/CI/POM inventory was **29 Surefire classes / 196 methods + 13 Failsafe classes / 204 methods = 42 / 400**. CI requires exact fresh XML method identities, zero failures/errors/skips, 13 POM IT includes and the 401-line annotation scan (400 methods plus the retained historical comment). PA20 adds 34 Surefire methods and six IT methods; all original 360 methods remain. Flyway remains test-only with exactly V001–V013; those migrations and the public-control OpenAPI remain frozen. This checkpoint is historical, not the current inventory or a claim of runtime success.

With `web`, `GET /internal/media-gateway/v1/playback` is a terminal REQUEST filter before the customer boundary (`HIGHEST_PRECEDENCE`, customer `+1`). One strict opaque HTTP Bearer is the only selector. No Range selects PLAYBACK; a syntactically valid single Range selects SEEK. RENEW is not byte delivery. Query/body/framing/conditional headers are rejected; malformed input precedes PA19. All authorization is delegated exactly once to the unchanged `MediaPlaybackService.authorizeAndOpen`.

Original audio bytes are served only for a full authenticated temporal window (zero through duration) and safe lower-case audio MIME. Partial temporal windows return the non-disclosing 403 after metadata authorization, before range resolution or physical open. No duration-to-byte conversion is attempted. Full objects return 200, one satisfiable range returns 206 (including full-covering ranges), authorized unsatisfiable ranges return 416. The separate contract is `api/openapi/media-gateway-v1.openapi.yaml` (`readAuthorizedMedia`); the existing public issuance contract and five-surface governance are unchanged. `npm run check:s3` also lints this standalone contract.

Evidence owns `ControlledMediaByteSource` and its sole half-open `ByteInterval`. One session binds the authorized UUID/hash/size and interval; copying uses one 8192-byte buffer and long accounting, without an EOF probe or post-open SQL/clock/authorization/replay/event work. Both transaction/resource guards fail closed. Success closes once before flushing. Failure attempts abort once and close once; uncommitted responses reset to a safe 500, committed responses terminate without a second status or appended problem. Already-buffered bytes cannot be recalled.

**Production verification, metadata-read authority and physical byte access remain unavailable by default.** Zero physical providers selects a local unavailable fallback, one uses that exact bean, two fail even with Primary. No deterministic provider, secret, property bypass or test profile is packaged. Default runtime remains non-servlet/database-free; opt-in `web` without adapters returns 401 without a bearer and 503 with a valid bearer. This internal contract does not authorize public routing, deployment, COS/KMS, Q22 policy or player rollout.

Run the focused gateway/PA19/architecture Surefire tests, then `mvn -B -ntp -Pcontainer-smoke clean verify` on Java 21 / Maven 3.9.9 with a working Docker daemon and loopback sockets. The six `MediaGatewayTransportIT` methods require actual PostgreSQL 16, qualified real readers, immutable fixtures, durable snapshots and physical callback transaction/lock checks. Direct committed-write injection with the real PG-backed service and separate real-HTTP truncation are distinct mandatory proofs. See `docs/gateflow/pa20-sharing-media-gateway-transport-controlled-reader-provider-implementation-report.md` for actual execution results and environment limitations; no local or hosted green status is implied here.

## Historical PA10-S1 internal query capability

This PA10-S1 capability description is historical context. The current PA11 runtime adds the opt-in MVC/Tomcat/Jackson customer boundary described below; PA10 remains an internal sharing query service.

The PA10 application service remains internal `CustomerShareQueryService.listCustomerShares(TrustedShareCaller, SharePageRequest)`.
Trusted embedding code supplies the authenticated account and optional selected organization; there is no sharing HTTP adapter or public module API. PA11 adds the separate opt-in customer boundary described below.
Every call rechecks current ACTIVE account/organization/membership facts without locks, then lists only that creator's personal or exact organization grants.
The eleven-column immutable metadata projection includes all stored statuses, never secrets/snapshots, and uses PostgreSQL-native descending timestamp/text keyset ordering (default 20, range 1–100, lookahead +1).
This advisory listing is not a playback/share authorization lease and does not serialize a lifecycle change racing after a check.

The opt-in Spring `persistence` profile requires exactly `onecall.persistence.url`, `onecall.persistence.username`, `onecall.persistence.password`, supplied through `ONECALL_DB_URL`, `ONECALL_DB_USERNAME`, `ONECALL_DB_PASSWORD`; no usable defaults are supplied.
Use the PA25-provisioned LQ non-owner, non-superuser login allowed to assume `sharing_role`, never migration/admin credentials.
Historically, V010 preserved frozen V001–V009 and added an unwired `sharing_command_role` for database-only lifecycle probes; PA14 later wired explicit commands, and PA16 isolated public GET under a dedicated direct-login read boundary. `SharingRoleLeastPrivilegeIT` independently checks the PostgreSQL 16 ACL catalog and effective behavior. No view or `SECURITY DEFINER` object is added.
The managed Hikari/Spring JDBC/jOOQ path starts a fresh READ_COMMITTED/read-only/REQUIRES_NEW transaction, uses fixed transaction-local `SET LOCAL ROLE sharing_role`, asserts the effective role, and cleans up on commit/rollback.
Flyway is test/CI only: the runtime neither provisions/migrates the database nor accepts migration properties. Default non-web bootstrap remains database-free.
Only fixed public errors and a six-field sanitized failure diagnostic are emitted; SQL, bindings, identities, credentials and raw exception messages are not logged by the query path.

## Current PA11/PA12 shared runtime dependency summary

The following current dependency summary covers the shared PA10 query stack and PA11 MVC/Tomcat/Jackson boundary, with test-only tooling identified by scope; it is not a historical PA10 inventory.

| Dependency | Resolved version | Maven scope |
| --- | --- | --- |
| `org.springframework:spring-jdbc` / transitive `spring-tx` | 7.0.10 | compile |
| `org.springframework:spring-webmvc` / `spring-context` / `spring-beans` | 7.0.10 | compile |
| `com.fasterxml.jackson.core:jackson-annotations` | 2.21 | compile |
| `tools.jackson.core:jackson-databind` / `tools.jackson.core:jackson-core` | 3.1.7 | compile |
| `org.apache.tomcat.embed:tomcat-embed-core` / `tomcat-embed-el` / `tomcat-embed-websocket` | 11.0.27 | compile |
| `org.jooq:jooq` | 3.21.9 | compile |
| `com.zaxxer:HikariCP` | 7.0.2 | compile |
| `org.postgresql:postgresql` | 42.7.14 | runtime |
| `org.flywaydb:flyway-core` / `flyway-database-postgresql` | 12.4.0 | test only |
| `org.testcontainers:testcontainers` | 2.0.5 | test only |
| `org.springframework.boot:spring-boot-starter-test` | 4.1.2 | test only |

The PA11 JAR firewall freezes the complete resolved and packaged inventories below, including the inherited PA10 query stack. Surefire still excludes Flyway from its classpath; only Failsafe fixtures use it.

Historical PA17 expected inventory: **103 Surefire methods in 20 classes; 162 Failsafe methods in 9 classes (64+10+10+8+12+18+8+24+8); 265 combined**. The historical PA16 change added exactly four Failsafe methods to the then-12-method least-privilege suite; that checkpoint suite includes the PA17 admission tests. Public reads require command-enabled persistence plus explicit dedicated credentials and use an isolated Hikari datasource, enforced READ ONLY transaction manager and evidence-owned MANDATORY reader. There is no command-credential fallback or runtime role transition. CI requires zero failures/errors/skips, packaged-JAR default/web smokes and all 82 dependency-firewall probes. `./mvnw -B -ntp -Pcontainer-smoke verify` runs the complete inventory against disposable PostgreSQL 16.
Historical PA17 Flyway history had twelve entries: V010, V011 and V012 are privilege-only increments outside the nine frozen structural waves. V001–V011 remain byte-for-byte unchanged. V011 creates `sharing_public_read_role` with no password, no memberships, two schema USAGE and exactly 24 column SELECT grants. It removes only current-database PUBLIC TEMPORARY, preserving PUBLIC CONNECT and unrelated ACLs. Database/SRE owns external TEMP consumers, cross-database ACLs and deployment authentication; incompatibility must be escalated, not waived.
Required properties are `onecall.sharing-public-read.datasource.url`, `onecall.sharing-public-read.datasource.username` (exactly `sharing_public_read_role`) and `onecall.sharing-public-read.datasource.password`. PA25 supplies the nonsecret provisioning/check contract; actual authentication, pg_hba/TLS, credentials and rotation remain deployment-owned; no production credentials, policy values or usable migration password are supplied. Create/revoke/rotate/list/me and public API semantics remain unchanged. Public POST admission is a separate opt-in write graph; media authorization endpoints, cloud integration and production readiness remain outside this slice.
PA25 provisioning execution, collation and performance remain Platform/Database/Security concerns; transport/authentication and wire cursor serialization remain adapter concerns.

PA17 admission is enabled only with `persistence` plus `onecall.sharing-admission.datasource.enabled=true` and explicit `onecall.sharing-admission.datasource.url`, `.username` (exactly `sharing_admission_role`) and `.password`. Its dedicated pool, prepared DSL, writable READ_COMMITTED/REQUIRES_NEW transaction and admission-only SHA provider never fall back to creator or public-read credentials. V012 grants only the frozen schema/column privileges; no table-level grants, trigger-function EXECUTE, foreign writes, memberships or usable password are introduced.
`POST /api/v1/public/shares/{capabilityToken}/admissions` uses closed JSON and optional strict bearer authentication. Admission/witness/count commit atomically before any credential/ticket operation. Same-key replay uses immutable persisted windows, including with LOCKED grants, and checks terminal/expiry/generation/risk/member predicates before exactly one current ticket-policy lookup after PostgreSQL closure. The current policy changes only ephemeral ticket expiry, not session/admission windows or counts. Missing fresh policy writes nothing; missing replay policy preserves durable state and emits no ticket-failure event. Production policy/code/mobile/media/ticket adapters fail closed; approved policy and deployment/provider values remain externally owned. No production TTL, provider secret or Redis client dependency is supplied.

Evidence: `docs/gateflow/pa10-sharing-application-service-s1-implementation.md` and `docs/gateflow/pa10-sharing-application-service-s1-completion-1.md` (repository-relative).
## PA11-S1 / PA12 customer API foundation

Default startup stays non-web and database-free, even with the MVC classes on the classpath. Opt in explicitly:

```sh
java -jar target/onecall-runtime-0.0.1-SNAPSHOT.jar --spring.profiles.active=web --spring.main.web-application-type=servlet
```

Only exact `GET /api/v1/customer/me` and `GET /api/v1/customer/shares` are application-reachable. Other methods/paths, aliases and direct `/error` return sanitized 404. The embedded connector's default rejects network TRACE before application-filter dispatch; the filter-level TRACE 404 is tested by direct filter invocation. The provider-neutral opaque `customerSession` port always receives audience `onecall:customer-session:v1`; no JWT decoding or client-selected account/workspace/role/channel is supported. The fresh request principal carries the verifier-attested account, channel and optional selected workspace. `/me` ignores selection and preserves its existing projection; `/shares` requires a structurally valid verifier-attested PERSONAL or ORGANIZATION selection. Query, body, cookie, forwarded identity and selector headers cannot select identity or workspace.

**No production verifier exists.** Missing/malformed/ambiguous bearer returns 401 with bare `WWW-Authenticate: Bearer`; a syntactically valid bearer returns fixed 503 until a separately approved real adapter exists. `/shares` also fails closed when the verifier has no trusted workspace selection or its selection is structurally invalid. Neither case initializes a DB pool. There is no property, `test`/`dev` profile or fake-token bypass. Do not mistake these expected 401/503 responses for login or provider readiness.

With a future real verifier, the lazy qualified customer graph requires `ONECALL_CUSTOMER_DB_URL`, `ONECALL_CUSTOMER_DB_USERNAME`, `ONECALL_CUSTOMER_DB_PASSWORD`, mapped only to `onecall.customer.persistence.url/username/password` with no usable defaults. Use a separately provisioned non-owner, non-superuser login allowed to assume only `customer_iam_role`, never migration/admin credentials. PA10 sharing persistence uses its separate `ONECALL_DB_*` credentials and `sharing_role`; `/shares` composes with it only through the declared `sharing::customer-query` interface. Profiles `web,persistence` coexist through explicit qualifiers, not aliases or primary beans. Runtime never provisions or migrates the database.

The `/me` service uses a fresh read-only READ_COMMITTED/REQUIRES_NEW transaction, fixed `SET LOCAL ROLE customer_iam_role` plus role assertion, and one prepared SELECT over V002-granted columns. It requires the current ACTIVE account and projects only ACTIVE memberships under ACTIVE organizations, PostgreSQL UUID order, PERSONAL first. PERSONAL has exactly `workspaceType,status`; organization fields are omitted, not null. Account includes `accountId,displayName,status`; organization workspace includes `workspaceType,organizationId,organizationDisplayName,role,status`; response also includes server-attested `channel`. The `/shares` adapter requires server-attested workspace selection and calls the PA10 query service, which opens its separately qualified read-only READ_COMMITTED/REQUIRES_NEW transaction, asserts `sharing_role`, rechecks ACTIVE creator/account/membership/organization state, and applies creator/workspace-scoped keyset pagination. Each request rechecks lifecycle state; there is no authorization lease or cache.

Success is JSON. Application failures use exactly `type,title,status,code,traceId` as `application/problem+json`, fresh server UUID traces and fixed titles/codes. Every application response uses `Cache-Control: no-store`, `Pragma: no-cache`, `X-Content-Type-Options: nosniff`, never session/cookie creation. Authentication precedes content negotiation; authenticated unsupported/malformed negotiation maps to sanitized 500. SQL/credentials/bearers/exception causes never appear in PA11 responses or logs. Error dispatch uses the custom Boot ErrorController; connector errors are not promised this JSON shape.

No login/signup/logout/OTP/WeChat/provider mapping, session issuance/storage/TTL, Redis, profile edit, API beyond `/me` and the read-only `/shares` list, mutation, schema/ACL change or production-readiness claim is included. Future adapter/session storage is owned by Customer IAM/Security; production provisioning, collation and performance remain Platform/Database concerns. Deferred denial acknowledgement is not implemented by these read paths.

### Frozen runtime firewall inventories

The only added direct runtime dependency is managed `org.springframework.boot:spring-boot-starter-webmvc:4.1.2` (no explicit POM version). The following **55** tuples are literal CI approvals, not generated from the candidate. Field order is **group:artifact:type:version:classifier:scope**; `<empty>` means an empty classifier and every type is `jar`. Baseline **37 resolved / 34 packaged** are also literal CI data, never rebuilt at CI time. Exact differences are **18 additions / 0 removals** resolved and **14 additions / 0 removals** packaged. There are **eight dependency-only rows**, **47 packaged counterparts**, and only the exact packager addition `spring-boot-jarmode-tools-4.1.2.jar`, for **48 packaged JARs**. Entry observations match these identities; any mismatch fails closed rather than changing approvals. The observed omission of `spring-modulith-apt` is empirical repackager evidence, not a claim about its internal mechanism.

| Resolved tuple | Exact packaged counterpart |
| --- | --- |
| `org.springframework:spring-jdbc:jar:7.0.10:<empty>:compile` | `spring-jdbc-7.0.10.jar` |
| `org.springframework:spring-beans:jar:7.0.10:<empty>:compile` | `spring-beans-7.0.10.jar` |
| `org.springframework:spring-core:jar:7.0.10:<empty>:compile` | `spring-core-7.0.10.jar` |
| `commons-logging:commons-logging:jar:1.3.6:<empty>:compile` | `commons-logging-1.3.6.jar` |
| `org.jspecify:jspecify:jar:1.0.1:<empty>:compile` | `jspecify-1.0.1.jar` |
| `org.springframework:spring-tx:jar:7.0.10:<empty>:compile` | `spring-tx-7.0.10.jar` |
| `org.jooq:jooq:jar:3.21.9:<empty>:compile` | `jooq-3.21.9.jar` |
| `io.r2dbc:r2dbc-spi:jar:1.0.0.RELEASE:<empty>:compile` | `r2dbc-spi-1.0.0.RELEASE.jar` |
| `org.reactivestreams:reactive-streams:jar:1.0.4:<empty>:compile` | `reactive-streams-1.0.4.jar` |
| `com.zaxxer:HikariCP:jar:7.0.2:<empty>:compile` | `HikariCP-7.0.2.jar` |
| `org.slf4j:slf4j-api:jar:2.0.20:<empty>:compile` | `slf4j-api-2.0.20.jar` |
| `org.springframework.boot:spring-boot-starter:jar:4.1.2:<empty>:compile` | **dependency-only; no packaged JAR** |
| `org.springframework.boot:spring-boot-starter-logging:jar:4.1.2:<empty>:compile` | **dependency-only; no packaged JAR** |
| `ch.qos.logback:logback-classic:jar:1.5.38:<empty>:compile` | `logback-classic-1.5.38.jar` |
| `ch.qos.logback:logback-core:jar:1.5.38:<empty>:compile` | `logback-core-1.5.38.jar` |
| `org.apache.logging.log4j:log4j-to-slf4j:jar:2.25.5:<empty>:compile` | `log4j-to-slf4j-2.25.5.jar` |
| `org.apache.logging.log4j:log4j-api:jar:2.25.5:<empty>:compile` | `log4j-api-2.25.5.jar` |
| `org.slf4j:jul-to-slf4j:jar:2.0.20:<empty>:compile` | `jul-to-slf4j-2.0.20.jar` |
| `org.springframework.boot:spring-boot-autoconfigure:jar:4.1.2:<empty>:compile` | `spring-boot-autoconfigure-4.1.2.jar` |
| `org.springframework.boot:spring-boot:jar:4.1.2:<empty>:compile` | `spring-boot-4.1.2.jar` |
| `jakarta.annotation:jakarta.annotation-api:jar:3.0.0:<empty>:compile` | `jakarta.annotation-api-3.0.0.jar` |
| `org.yaml:snakeyaml:jar:2.6:<empty>:compile` | `snakeyaml-2.6.jar` |
| `org.springframework.boot:spring-boot-starter-webmvc:jar:4.1.2:<empty>:compile` | **dependency-only; no packaged JAR** |
| `org.springframework.boot:spring-boot-starter-jackson:jar:4.1.2:<empty>:compile` | **dependency-only; no packaged JAR** |
| `org.springframework.boot:spring-boot-jackson:jar:4.1.2:<empty>:compile` | `spring-boot-jackson-4.1.2.jar` |
| `org.springframework.boot:spring-boot-starter-tomcat:jar:4.1.2:<empty>:compile` | **dependency-only; no packaged JAR** |
| `org.springframework.boot:spring-boot-starter-tomcat-runtime:jar:4.1.2:<empty>:compile` | **dependency-only; no packaged JAR** |
| `org.springframework.boot:spring-boot-web-server:jar:4.1.2:<empty>:compile` | `spring-boot-web-server-4.1.2.jar` |
| `org.apache.tomcat.embed:tomcat-embed-core:jar:11.0.27:<empty>:compile` | `tomcat-embed-core-11.0.27.jar` |
| `org.apache.tomcat.embed:tomcat-embed-el:jar:11.0.27:<empty>:compile` | `tomcat-embed-el-11.0.27.jar` |
| `org.apache.tomcat.embed:tomcat-embed-websocket:jar:11.0.27:<empty>:compile` | `tomcat-embed-websocket-11.0.27.jar` |
| `org.springframework.boot:spring-boot-tomcat:jar:4.1.2:<empty>:compile` | `spring-boot-tomcat-4.1.2.jar` |
| `org.springframework.boot:spring-boot-http-converter:jar:4.1.2:<empty>:compile` | `spring-boot-http-converter-4.1.2.jar` |
| `org.springframework:spring-web:jar:7.0.10:<empty>:compile` | `spring-web-7.0.10.jar` |
| `io.micrometer:micrometer-observation:jar:1.17.2:<empty>:compile` | `micrometer-observation-1.17.2.jar` |
| `io.micrometer:micrometer-commons:jar:1.17.2:<empty>:compile` | `micrometer-commons-1.17.2.jar` |
| `org.springframework.boot:spring-boot-webmvc:jar:4.1.2:<empty>:compile` | `spring-boot-webmvc-4.1.2.jar` |
| `org.springframework.boot:spring-boot-servlet:jar:4.1.2:<empty>:compile` | `spring-boot-servlet-4.1.2.jar` |
| `org.springframework:spring-webmvc:jar:7.0.10:<empty>:compile` | `spring-webmvc-7.0.10.jar` |
| `org.springframework:spring-aop:jar:7.0.10:<empty>:compile` | `spring-aop-7.0.10.jar` |
| `org.springframework:spring-expression:jar:7.0.10:<empty>:compile` | `spring-expression-7.0.10.jar` |
| `org.springframework.modulith:spring-modulith-starter-core:jar:2.1.2:<empty>:compile` | **dependency-only; no packaged JAR** |
| `org.springframework.modulith:spring-modulith-api:jar:2.1.2:<empty>:compile` | `spring-modulith-api-2.1.2.jar` |
| `org.springframework.modulith:spring-modulith-apt:jar:2.1.2:<empty>:compile` | **dependency-only; no packaged JAR** |
| `org.springframework.modulith:spring-modulith-core:jar:2.1.2:<empty>:runtime` | `spring-modulith-core-2.1.2.jar` |
| `com.tngtech.archunit:archunit:jar:1.4.2:<empty>:runtime` | `archunit-1.4.2.jar` |
| `org.springframework:spring-context:jar:7.0.10:<empty>:compile` | `spring-context-7.0.10.jar` |
| `org.springframework.modulith:spring-modulith-moments:jar:2.1.2:<empty>:compile` | `spring-modulith-moments-2.1.2.jar` |
| `org.jmolecules:jmolecules-events:jar:2.0.1:<empty>:compile` | `jmolecules-events-2.0.1.jar` |
| `org.jmolecules:jstereotype:jar:2.0.1:<empty>:compile` | `jstereotype-2.0.1.jar` |
| `com.fasterxml.jackson.core:jackson-annotations:jar:2.21:<empty>:compile` | `jackson-annotations-2.21.jar` |
| `org.postgresql:postgresql:jar:42.7.14:<empty>:runtime` | `postgresql-42.7.14.jar` |
| `org.checkerframework:checker-qual:jar:3.55.1:<empty>:runtime` | `checker-qual-3.55.1.jar` |
| `tools.jackson.core:jackson-databind:jar:3.1.7:<empty>:compile` | `jackson-databind-3.1.7.jar` |
| `tools.jackson.core:jackson-core:jar:3.1.7:<empty>:compile` | `jackson-core-3.1.7.jar` |

Exact 48 packaged filenames (not a one-to-one 55-entry mapping):

```text
HikariCP-7.0.2.jar
archunit-1.4.2.jar
checker-qual-3.55.1.jar
commons-logging-1.3.6.jar
jackson-annotations-2.21.jar
jackson-core-3.1.7.jar
jackson-databind-3.1.7.jar
jakarta.annotation-api-3.0.0.jar
jmolecules-events-2.0.1.jar
jooq-3.21.9.jar
jspecify-1.0.1.jar
jstereotype-2.0.1.jar
jul-to-slf4j-2.0.20.jar
log4j-api-2.25.5.jar
log4j-to-slf4j-2.25.5.jar
logback-classic-1.5.38.jar
logback-core-1.5.38.jar
micrometer-commons-1.17.2.jar
micrometer-observation-1.17.2.jar
postgresql-42.7.14.jar
r2dbc-spi-1.0.0.RELEASE.jar
reactive-streams-1.0.4.jar
slf4j-api-2.0.20.jar
snakeyaml-2.6.jar
spring-aop-7.0.10.jar
spring-beans-7.0.10.jar
spring-boot-4.1.2.jar
spring-boot-autoconfigure-4.1.2.jar
spring-boot-http-converter-4.1.2.jar
spring-boot-jackson-4.1.2.jar
spring-boot-jarmode-tools-4.1.2.jar
spring-boot-servlet-4.1.2.jar
spring-boot-tomcat-4.1.2.jar
spring-boot-web-server-4.1.2.jar
spring-boot-webmvc-4.1.2.jar
spring-context-7.0.10.jar
spring-core-7.0.10.jar
spring-expression-7.0.10.jar
spring-jdbc-7.0.10.jar
spring-modulith-api-2.1.2.jar
spring-modulith-core-2.1.2.jar
spring-modulith-moments-2.1.2.jar
spring-tx-7.0.10.jar
spring-web-7.0.10.jar
spring-webmvc-7.0.10.jar
tomcat-embed-core-11.0.27.jar
tomcat-embed-el-11.0.27.jar
tomcat-embed-websocket-11.0.27.jar
```

Exact full-tuple plus filename membership is checked **before** the unchanged legacy negative regex. Seven approved packaged filenames collide with that regex and are exempt only through their exact positive entries; absent dependency-only counterparts may never materialize. Inherited `archunit:1.4.2` and `spring-modulith-core:2.1.2` remain approved runtime coordinates, not permission for arbitrary test tooling. The exact jarmode-tools entry has its own sole packager branch; no broad tools exemption exists. Jackson 2 core/databind are rejected by resolved **group/artifact** even with forged Jackson-3-looking filenames. All unknown versions/scopes/classifiers/groups/JARs, duplicates, missing entries, filename collisions, security/JPA/migration/validation/test stacks and actual reactive DB drivers fail. `commons-logging` and hyphenated groups/artifacts are parsed explicitly. Inline adversarial CI probes and product-class bans enforce these properties without adding JUnit methods.

CI retains the 30-minute backend ceiling, reconciles every exact source/CI/XML method set, and runs bounded default/web packaged-JAR smokes without credentials or a verifier. PostgreSQL fixtures own provisioning, canary redaction, no-write/ACL/transaction/pool cleanup and disposable-resource evidence. Implementation evidence: `docs/gateflow/pa11-customer-auth-api-foundation-s1-implementation.md` (repository-relative).

The following PA0–PA9 sections describe historical checkpoints, not the current PA10/PA11 dependency/service inventory.

Phase A 生产运行时引导脚手架，外加 PA2 V002 identity/organization/employee foundation、PA3 V003 subject-number/claim foundation、PA4 V004 catalog-order/payment foundation、PA5 V005 ivr task/session/call foundation、PA6 V006 trial/entitlement/reservation/usage foundation 与 PA7 V007 activation/consent foundation (S1–S2) 的证据。本工程包含运行时入口、14 个 Spring Modulith 包边界、架构/依赖防火墙测试，以及 V001+V002+V003+V004+V005+V006+V007+V008+V009 的容器行为证据：S1 的 PostgreSQL 16 migration、精确 inventory 和 fail-visible delivery，S2 的 idempotency/Outbox first-result 与事务原子性，以及 S3 的 audit append-only、reason/denylist、固定 search_path、owner/PUBLIC/角色权限边界和 hostile search_path 防护；PA2 V002 S2 追加四个 DB 行为方法，证明六表默认值/条件 revision/34 个命名 check/FK RESTRICT、本地不可变 guard 与 auth rotation、identity/profile/employee/membership 的唯一性与 revoke-regrant，以及并发 identity/live-membership 唯一冲突；PA2 V002 S3 追加两个授权/事务方法，证明 runtime 与 cross-module 的精确 least-privilege 以及 last-enabled-admin 串行/并发 fail-closed 协议；PA3 V003 S1 追加两个 catalog/ACL 方法，证明四张 `subject_number` 表（36 列、25 命名 check、七个普通 immediate RESTRICT FK、18 索引）、三个本地不可变 guard 与 append-only claim 控制，以及精确 owner/PUBLIC/schema/table/column/function ACL；PA3 V003 S2 追加五个行为/并发方法，证明 subject owner set-once、real-name 分离、binding 生命周期、append-only claim、risk open/clear/reopen 与 active HMAC 并发唯一；PA4 V004 S1 追加两个 catalog/ACL 方法，证明四张 S2 schema（`catalog_order`/`ivr`/`entitlement_metering`/`activation_consent`）、八个 NOLOGIN 角色、七张 `catalog_order` 表（78 列、51 命名 check、11 唯一键、28 索引、11 普通 immediate RESTRICT FK）、五个本地 `SECURITY INVOKER` 触发函数、七个触发器与精确 owned/cross-module/PUBLIC ACL；PA4 V004 S2 追加四个行为/并发方法，证明 V004 catalog version/order/payment 生命周期 revision 与四类 `P0001` guard 回压、append-only/runtime 拒绝、51 命名 check 的精确 `23514` 探针、全部 11 个缺失父 FK `23503` 与父删除 RESTRICT、staged absent consent FK/空 `activation_consent`，以及五个有界双连接并发场景的唯一胜者与 scoped FK-safe 清理（方法局部 id 收集、依赖序删除、命名触发器同事务恢复）；PA5 V005 S1 追加两个 catalog/ACL 方法，证明 `ivr` 六张表（103 列、73 命名 check、14 唯一键、31 索引、15 普通 immediate RESTRICT FK、2 NO_FK root `call_id`、1 个 V006-deferred reservation FK 缺席、五个本地 `SECURITY INVOKER` 触发函数、五个触发器、17 默认列、零 id default/sequence）、option-B `call_record.created_at` 与三列 `ix_call_record_subject_time`、reciprocal claim guard 形状，以及精确 owner/PUBLIC/runtime/cross-module ACL 与 `ivr_role` catalog_order USAGE 仍为 FALSE；PA5 V005 S2 追加五个行为/并发方法，证明 V005 六张 `ivr` 表的数据库可见生命周期、guard、named-check、FK 与有界并发 backstop（无 application service）；PA6 V006 S1 追加三个 catalog/ACL/`issue_first_trial` 方法，证明 `entitlement_metering` 七张表（84 列、50 命名 check、12 唯一键=9 普通+3 partial unique、29 索引、15+1 late 普通 immediate RESTRICT FK、19 默认列、零 id default/sequence）、一个 `SECURITY DEFINER` 服务函数 `issue_first_trial`、七个 `SECURITY INVOKER` 触发函数与七个触发器，以及精确 owner/PUBLIC/runtime/cross-module ACL 与 `GRANTED`/`REPLAY`/`ALREADY_GRANTED`/`TRIAL_*` 语义；PA6 V006 S2 追加四个行为/并发方法，证明 V006 trial/balance/issuance 生命周期与 append-only backstop、全部 16 个缺失父 FK `23503` 与 late `fk_ivr_decision_reservation`、nested Outbox `42501` 原子性/回滚/REPLAY，以及 `issue_first_trial`/reservation/unique 身份的有界双连接并发唯一胜者；PA7 V007 S1 追加三个 catalog/ACL/FK 方法，证明 `activation_consent` 三张表（`consent_record`/`service_activation`/`service_activation_transition`，共 43 列 19/6/18、31 命名 check 15/3/13、3 PK、5 普通 unique、4 secondary/12 total 索引、10 本地 immediate RESTRICT FK + late immediate validated non-deferrable `fk_customer_order_consent`、6 默认列、2 个本地 `SECURITY INVOKER` 触发函数、3 个触发器、零 id default/sequence、零 service function），精确 owner/PUBLIC/runtime/cross-module ACL 与 `SERVICE_ACTIVATION_HEAD_IMMUTABLE`/`CONSENT_TRANSITION_APPEND_ONLY` 回压，以及 staged V004 orphan-consent 可插入并回滚、final 有效订单需真实 consent parent 而 orphan `purchase_consent_id` 被 late FK `23503` 拒绝；PA7 V007 S2 追加三个行为/并发方法，证明 consent 形状/默认/append-only/回滚、activation head/transition 生命周期矩阵与不可变回压、以及 consent 事件/head subject/transition revision/action/status-event 身份与 expected-revision head update 的有界双连接并发唯一胜者；PA8 V008 S1–S2 追加六个 catalog/ACL/FK/生命周期/回滚/并发方法（仅 evidence 数据库 backstop）；PA9 V009 S1 追加三个 catalog/ACL/FK 方法（仅 sharing persistence 数据库 backstop）；当前累计容器方法总数为 64。V001 只创建六个 schema（其中四个为空）、15 个 NOLOGIN 角色、`platform`/`audit` 三张表、append-only audit guard 和四个 `SECURITY DEFINER` 函数；V002 在既有角色/scope 上再创建 `customer_iam`/`organization_access`/`operations_iam` 六张表、34 个命名 check、四个 RESTRICT FK、六个本地 guard 触发器与精确 owned/cross-module grants；V003 在既有角色/scope 上再创建 `subject_number` 四张表、25 个命名 check、七个 RESTRICT FK、三个本地 guard、一个 append-only claim 控制与精确 grants；V004 在既有角色/scope 上再创建四个 S2 schema、八个 NOLOGIN 角色、七张 `catalog_order` 表、51 个命名 check、11 个 RESTRICT FK、五个本地触发函数与七个触发器及精确 grants；V005 在既有角色/scope 上再创建六张 `ivr` 表（`outbound_call_task`/`inbound_session`/`call_record`/`call_leg`/`call_event`/`ivr_decision`，共 103 列、73 个命名 check、14 个唯一键、31 个索引、15 个 RESTRICT FK、两个 NO_FK root `call_id`、`reservation_id` 为可空无 FK 的 V006-deferred 列）、五个本地触发函数与五个触发器及精确 grants；V006 在既有角色/scope 上再创建七张 `entitlement_metering` 表（`trial_policy_version`/`entitlement_grant`/`trial_grant`/`entitlement_balance`/`entitlement_issuance`/`usage_reservation`/`usage_fact`，共 84 列、50 个命名 check、12 个唯一键、29 个索引、15+1 late RESTRICT FK、19 默认列）、一个 `SECURITY DEFINER` 服务函数 `issue_first_trial`、七个本地触发函数与七个触发器及精确 grants，并把 `fk_ivr_decision_reservation` 延迟到 V006 添加；V007 在既有角色/scope 上再创建 `activation_consent` 三张表（`consent_record` 19 列/15 check、`service_activation` 6 列/3 check、`service_activation_transition` 18 列/13 check，共 43 列、31 个命名 check、3 PK、5 个普通 unique、12 个索引）、2 个本地 `SECURITY INVOKER` 触发函数与 3 个触发器及精确 grants，并把 `fk_customer_order_consent` 延迟到 V007 以 immediate validated non-deferrable 方式添加；**V008 在既有角色/scope 上再创建 `evidence` schema 与 `evidence_owner`/`evidence_role` 两个 NOLOGIN 角色、五张 evidence 表（`media_object` 11 列/9 check、`recording` 15 列/11 check、`evidence_record` 17 列/13 check、`evidence_artifact` 5 列/1 check、`evidence_event` 8 列/5 check，共 56 列、39 命名 check、5 PK、5 普通 unique + 2 partial unique、8 secondary 索引、10 默认列、8 普通 immediate RESTRICT FK + 2 DEFERRABLE INITIALLY DEFERRED creation-cycle FK）、五个本地 `SECURITY INVOKER` 触发函数与七个触发器及精确 grants**；PA8 V008 S1 只证明 V008 catalog/ACL/FK inventory 与 staged-prefix 边界，**不含 V009/sharing 对象、SQL service function、运行时 DataSource/Flyway、API、认证、供应商或云集成**。S3 只证明既有 V001/V002 行为；PA3 S1/S2 只证明 V003 catalog/ACL 与数据库 backstop 行为；PA4 S1 只证明 V004 catalog/ACL inventory，S2 只证明 V004 数据库可见生命周期/guard/check/FK/并发 backstop；PA5 S1 只证明 V005 catalog/ACL inventory，S2 只证明 V005 数据库可见生命周期/guard/check/FK/并发 backstop；PA6 S1/S2 只证明 V006 catalog/ACL inventory、`issue_first_trial` 数据库语义与数据库可见生命周期/guard/FK/Outbox/并发 backstop；PA7 V007 S1 只证明 V007 catalog/ACL/FK inventory 与 staged-prefix 边界，S2 只证明 V007 数据库可见 consent/head/transition 生命周期/矩阵/append-only/并发 backstop，均不新增超出本切片范围的生产对象。

## 工具链 pin

| 组件 | Pin | 说明 |
| --- | --- | --- |
| Java | Temurin `21.0.13+9` | `backend/.java-version`；`maven.compiler.release=21`；Enforcer `[21,22)` |
| Maven | `3.9.9` | Maven Wrapper 3.3.2（`only-script`）；distribution SHA-256 `4ec3f26fb1a692473aea0235c300bd20f0f9fe741947c82c1234cefd76ac3a3c` |
| Spring Boot | `4.1.2` | parent/BOM；Boot 4.0.x 与 3.x 均不可用 |
| Spring Modulith | `2.1.2` | `spring-modulith-bom` + `spring-modulith-starter-core` |
| Testcontainers | `2.0.5` | 仅 test scope（core + manual lifecycle；`container-smoke` profile） |
| PostgreSQL JDBC | `42.7.14` | 由 Boot `4.1.2` BOM 管理；仅 test scope |
| Flyway core / database-postgresql | 已由 Boot `4.1.2` BOM 管理并解析为 `12.4.0`（R-02 已关闭） | 仅 test scope；Surefire classpath 排除；Enforcer 禁止 compile/runtime；不进入 production fat jar |

执行 PA1 命令前必须显式选择精确 JDK（示例）：

```bash
export JAVA_HOME=/path/to/jdk-21.0.13+9
export PATH="$JAVA_HOME/bin:$PATH"
```

`./mvnw` 首次运行需要从 Maven Central 下载 Maven 3.9.9，并在下载后校验固定的 SHA-256。运行 wrapper 的环境还需具备 `unzip`（或等价的 zip 解压能力）；缺少 `unzip` 时 wrapper 会改走 `.tar.gz` 而固定的 zip SHA-256 无法匹配，因此会 fail closed。

## PA1 默认命令（S1+S2+S3 证据构建）

```bash
cd backend
grep -Fx '21.0.13+9' .java-version
java -version 2>&1 | grep -F '21.0.13+9'
./mvnw -B -ntp -v
./mvnw -B -ntp -U dependency:resolve
./mvnw -B -ntp dependency:tree \
  -Dincludes=org.springframework.boot:*,org.springframework.modulith:*,org.testcontainers:*,org.postgresql:*,org.flywaydb:*
./mvnw -B -ntp validate              # Enforcer: toolchain / convergence / banned deps
./mvnw -B -ntp verify                # compile + surefire + jar + Enforcer
java -jar target/onecall-runtime-0.0.1-SNAPSHOT.jar > target/boot.log 2>&1
grep -F 'Started OneCallApplication' target/boot.log
jar tf target/onecall-runtime-0.0.1-SNAPSHOT.jar > target/jar-index.txt
```

预期：

- `verify` 运行 10 个测试（ModuleBoundaryTests 8、OneCallApplicationTests 1、BootstrapDependencyBoundaryTests 1），无 skip；默认 `verify` **不运行** container IT，也不需要 Docker。
- `BootstrapDependencyBoundaryTests` 保持不变：Flyway 仅以 test scope 存在，并由 Surefire `classpathDependencyExcludes` 从 unit/bootstrap classpath 排除；Failsafe container IT 仍可见 Flyway。
- 应用启动后输出 `Started OneCallApplication` 并以 `0` 退出（无 web server、无 DB、无调度线程）。
- production fat jar 不包含 `spring-security`、`flyway`、`jooq`、`HikariCP`、`postgresql`、`testcontainers` 库。

## PA1 S1+S2+S3 命令：PostgreSQL container smoke

```bash
cd backend
./mvnw -B -ntp -Pcontainer-smoke verify
```

- 只在显式 `container-smoke` profile 下运行 `PostgresContainerIT`：启动真实 `postgres:16` 容器（`onecall`/`onecall`，密码为每次 JVM 运行生成的 UUID，不落盘、不写日志），先断言 clean database，再执行 Flyway `classpath:db/migration`。
- 历史 PA16 checkpoint 的 Flyway history 有十个条目；V010 是权限增量，不是第十个结构 wave。当前 PA17 history 有十二个条目，V001–V011 字节与结构 history 保持冻结，V012 仅增加 admission 权限。
- 累计既有 S1+S2+S3 加 PA9 S1–S3 恰好包含 64 个容器测试方法（PA2 V002 S2 新增四个，S3 新增两个，PA3 V003 S1 新增两个，S2 新增五个，PA4 V004 S1 新增两个，S2 新增四个，PA5 V005 S1 新增两个，S2 新增五个，PA6 V006 S1 新增三个，S2 新增四个，PA7 V007 S1 新增三个，S2 新增三个，PA8 V008 S1 新增三个，S2 新增三个，PA9 V009 S1 新增三个，S2 新增两个，S3 新增两个）。S1 方法：`v001ThroughV009MigrateCleanPostgres16WithoutSkipping`（依次应用 V001+V002+V003+V004+V005+V006+V007+V008+V009 共九个 migration、`validate()` 通过、重复 migrate 为零、staged V004 orphan-consent 可插入后回滚、以已授权角色成功调用 V001 函数并对 V002/V003/V005 表做 runtime-role insert 后回滚（V006/V007 表不在此方法写入））、`v001ThroughV003InventoryMatchesTheFrozenContract`（六个 S1 schema/owner、15 个角色属性、十三张表列/命名 check/index、十五个函数/十一个 trigger、精确 schema/table/column/function grant、V002 34 + V003 25 check 谓词的 normalized whole `pg_get_constraintdef` inventory）、`brokenMigrationFailsVisibly`（隔离 history schema/table + 非冲突 version，断言 sentinel 来自故意失败语句且前置 valid DDL 的 marker table 回滚后不存在）、`v003SubjectNumberCatalogAndGuardsAreExact`（四表/36 列/25 check/18 index/七个普通 immediate RESTRICT FK、三个 guard 与 append-only claim 触发器的 tgtype 矩阵、零 id default/sequence）、`v003OwnerPublicAndRuntimeAclsAreExact`（`subject_number` schema USAGE 无 CREATE、owned/cross/列级 grants、PUBLIC ACL 为零、guard EXECUTE 仅 owning role 且 `reject_row_mutation` 不向 runtime/verification 授予）、`v004CatalogOrderInventoryAndGuardsAreExact`（七表/78 列/51 check/28 index/11 唯一键/11 普通 immediate RESTRICT FK、五个 `SECURITY INVOKER` 触发函数与七个触发器的 tgtype 矩阵、零 id default/sequence、staged 时 `purchase_consent_id` NOT NULL 无默认无 FK）、`v004OwnerPublicRuntimeAndCrossModuleAclsAreExact`（四 S2 schema USAGE/CREATE 矩阵、owned `SELECT`/`INSERT`/列级 `UPDATE`、cross-module 精确列 `SELECT`、function `EXECUTE`、PUBLIC ACL 为零、全部 §6.6.5 拒绝项）、`v005IvrTaskSessionCallInventoryAndGuardShapesAreExact`（六表/103 列/73 check/14 唯一键/31 索引/15 普通 immediate RESTRICT FK/2 NO_FK root `call_id`、option-B `call_record.created_at` 与三列 `ix_call_record_subject_time`、五个 `SECURITY INVOKER` 触发函数与五个触发器的 tgtype 矩阵、73 check 谓词 whole-def inventory、零 id default/sequence、`reservation_id` 可空无 FK、late `fk_ivr_decision_reservation` 存在于 V006）、`v005OwnerPublicRuntimeAndCrossModuleAclsAreExact`（`ivr` schema USAGE 无 CREATE、owned `SELECT`/`INSERT`/精确列级 `UPDATE`、`call_record.created_at`/`subject_id` UPDATE 拒绝、cross-module 精确列 `SELECT`、function `EXECUTE` 仅四个 guard 给 runtime、PUBLIC ACL 为零、`ivr_role` catalog_order USAGE 仍为 FALSE）、`v006EntitlementReservationUsageInventoryAndGuardShapesAreExact`（七表/84 列/50 check/12 唯一键/29 索引/15+1 late 普通 immediate RESTRICT FK、`issue_first_trial` 与七个 `SECURITY INVOKER` 触发函数与七个触发器的 tgtype 矩阵、50 check 谓词 whole-def inventory、零 id default/sequence、`source_ref_id` 有意无 FK、无 V008+ 对象）、`v006OwnerPublicRuntimeAndCrossModuleAclsAreExact`（`entitlement_metering` schema USAGE/CREATE 矩阵、owned `SELECT`/`INSERT`/精确列级 `UPDATE`、cross-module 精确列 `SELECT`、function `EXECUTE` 仅 `issue_first_trial` 给 `activation_consent_role`/`entitlement_metering_role`、PUBLIC ACL 为零、append-only 表 runtime `42501`（owner 不可变 guard 行为由 S2 方法证明））、`v007ActivationConsentInventoryAndGuardShapesAreExact`（三表/43 列 19/6/18/31 check 15/3/13/12 索引/3 PK/5 普通 unique/10 本地 immediate RESTRICT FK、两个 `SECURITY INVOKER` 触发函数与三个触发器的 tgtype 矩阵、31 check 谓词 whole-def inventory、零 id default/sequence、无 V008+ 对象）和 `v007OwnerPublicRuntimeAndCrossModuleAclsAreExact`（`activation_consent` schema USAGE/CREATE 矩阵、owned `SELECT`/`INSERT`/精确列级 `UPDATE`（仅 `status`/`revision`/`updated_at`）、cross-module 精确列 `SELECT`、function `EXECUTE` 仅 `guard_service_activation` 给 runtime、`reject_row_mutation` 不授予 runtime、PUBLIC ACL 为零、runtime `42501` 与 owner `SERVICE_ACTIVATION_HEAD_IMMUTABLE`/`CONSENT_TRANSITION_APPEND_ONLY`）。
- 四个 S2 方法：`idempotencyNewReplayConflictAndFinalizeOnce`（`NEW` revision 1 空结果、complete 一次性成功、同 key/同 fingerprint `REPLAY` 返回首次结果、同 key/改 fingerprint `CONFLICT` 无副作用、同 hash 重复为 `ALREADY_COMPLETED`、改 hash/过期 revision 为 `IDEMPOTENCY_CONFLICT`，存储行不变且方法局部仅一行）、`committedNewIdempotencyRowIsAlertableAndRolledBackWritesLeaveNoRow`（committed `NEW` 使下次 begin 抛 `IDEMPOTENCY_INCOMPLETE`，`ix_idempotency_new_alert` 可查到该行，begin-only 与 begin+complete 回滚均不留下行）、`concurrentIdempotencyRetryObservesOneWinner`（两个连接经 latch/阻塞探测竞争同一 key：winner commit 时 loser 为 `REPLAY`，winner rollback 时 loser 为 `NEW`；最终仅一行且仅一个 `NEW` winner）和 `outboxReplayConflictRollbackAndDenylist`（同 domain/dedupe key 同 hash 返回原 id 且一行、改 hash 抛 `OUTBOX_DEDUPE_CONFLICT` 且存储行不变、调用方回滚不留行、缺失 payload/坏 envelope/受保护明文均抛 `OUTBOX_PAYLOAD_INVALID` 且不留行）。
- 五个 S3 方法：`auditIsAppendOnlyAndRuntimeWritesAreDenied`（授权 runtime role 经 `audit.append_fact` 追加、调用方回滚删除该行、domain role 直接 insert 与 `audit_reader_role` update/delete/truncate 均以 `42501` 拒绝、`audit_owner` update/delete 触发 `AUDIT_APPEND_ONLY`/`P0001`）、`auditReasonAndDenylistRulesAreEnforced`（EMPLOYEE actor 与高风险 SERVICE action 缺 reason 均抛 `AUDIT_REASON_REQUIRED`、带 reason 成功、受保护 key 抛 `AUDIT_ARGUMENT_INVALID`、masked variant 成功）、`functionsHaveFixedSearchPathAndNoTransactionControl`（四个声明函数为 `SECURITY DEFINER`、六个 V002 guard 与四个 V003 subject_number 函数为 `SECURITY INVOKER`、owner 与有序 `<owner schema>, pg_temp` search_path 精确、无事务控制语句、`pg_catalog.gen_random_uuid()` 仅出现在三个插入函数且 guard 不生成 ID、V006 `issue_first_trial` 存在为 `SECURITY DEFINER` 服务函数（staged V005 前缀仍由迁移方法证明其缺席））、`ownerPublicAndRoleExecutionBoundariesAreExact`（owner 角色 NOLOGIN/非超级/不可建库建角色、`PUBLIC` 无 schema/table/function 权限、声明角色精确 EXECUTE/USAGE 无 CREATE、dispatcher 仅可 UPDATE 五个列且 DELETE/TRUNCATE 被拒）、`hostileSearchPathCannotRedirectFunctionEffects`（唯一 decoy schema/table/function + hostile caller search_path 不能重定向 `platform.idempotency_begin`，真实行写入、decoy 不变，finally 清理）。
- PA2 V002 S2 的四个行为方法：`mutableHeadsEnforceLifecycleRevisionAndNamedChecks`（六表默认值与有效条件 revision 更新、stale revision 零行、34 个命名 check 的精确 `23514`+约束名违反探针、FK 缺失父/父删除 RESTRICT `23503`、无 id default/sequence）、`localImmutabilityGuardsRejectRelationAndRotationChanges`（owner 对全部不可变列与 auth rotation 的稳定 guard 错误、runtime 列权限 `42501`、允许的可变列更新成功）、`identityCollisionAndMembershipRevokeRegrantSemantics`（同 account 幂等/不同 account `IDENTITY_CONFLICT`、profile/employee 唯一、membership live 唯一/revoke/new-row regrant/revoked revival 冲突/多个 revoked/不可变 pair）和 `concurrentIdentityAndMembershipLiveCollisionsHaveOneWinner`（两个连接竞争 identity tuple 与 live membership pair：commit race 一个 winner、loser `23505` 后读取分类；rollback race loser 成功插入；每个场景恰好一个 committed winner，方法局部 cleanup）。
- PA2 V002 S3 的两个方法：`runtimeAndCrossModulePrivilegesAreExactAndWritesDenied`（owned 表 runtime SELECT/INSERT/精确 UPDATE 列成功、undeclared UPDATE/DELETE/TRUNCATE `42501`、cross-module 精确列可读且 undeclared 列/`FOR UPDATE`/写入 `42501`、customer/organization/employee 域分离、schema 精确 USAGE 无 CREATE、guard EXECUTE 仅 owning runtime role 且非 PUBLIC；全部为方法局部行并整体回滚，无 runtime DELETE/TRUNCATE）和 `lastEnabledAdminTransactionIsSerializedAndFailsClosed`（transient SQL 协议：`pg_advisory_xact_lock(hashtextextended('operations_iam.admin_mutation', 0))` + 目标行 `FOR UPDATE` + enabled-admin count + 条件 revision 更新；两个 enabled admin 时 disable/demote 成功且 revision+1，最终 enabled ADMIN 的 disable/demote 均稳定 `LAST_ENABLED_ADMIN` 且不改数据；两连接按 advisory lock 串行，first commit、second 观察新 count 并 fail closed；终态 enabled count >= 1；cleanup 仅方法局部 employee；并 reassert `operations_iam_role` 列级 UPDATE 下 `FOR UPDATE` 可行）。
- PA3 V003 S2 的五个行为/并发方法：`subjectOwnerSetOnceAndRealNameSeparation`（unowned create、null→account owner 单次设置且 revision+1、不同/清空 owner 与 owner-issued real-name 修改被 guard `P0001` 拒绝、runtime owner/binding/real-name 写入 `42501`、verification role 可更新 real-name 但不能改 owner/source、六个 subject check 的精确 `23514`+约束名探针）、`bindingLifecycleTerminalityAndActiveNumberUniqueness`（七个 binding check、ACTIVE 必须 verified_at、跨 subject 的 active-HMAC 唯一与 `(subject_id, number_hmac)` 唯一、条件 disable/re-enable/retire revision、stale/二次 retire 零行、owner guard `P0001` 与 runtime `42501`、FK 缺失父/父删除 RESTRICT）、`appendOnlyClaimAndForeignKeyBackstops`（有效 ACCEPTED 行、runtime UPDATE/DELETE `42501`、owner UPDATE/DELETE `SUBJECT_CLAIM_APPEND_ONLY`/`P0001`、六个 claim check、request/ACCEPTED 唯一、三个父 FK 的缺失父与父删除 RESTRICT；全程事务回滚，claim 从不删除）、`riskOpenClearReopenRevisionProtocol`（六个 risk check、`(binding,type)` 唯一、条件 clear/reopen revision、stale/wrong-state 零行、owner guard `P0001`/runtime `42501`、FK RESTRICT，并证明 OPEN 不创建任何 dialing/IVR schema 或对象）和 `concurrentActiveBindingUniquenessHasOneWinner`（两个真实连接在 subject A/B 上竞争同一 ACTIVE HMAC：loser 经 `application_name`/`pg_stat_activity` 探测阻塞，winner commit 后 loser 收到精确 `23505`+`uq_binding_active_number`，rollback 后读取 winner；另有 winner rollback 变体使 loser 最终成功插入；终态恰一行 ACTIVE，binding→subject FK-safe cleanup）。
- PA4 V004 S2 的四个行为/并发方法：`v004CatalogVersionLifecycleAndGuardBackstops`（有效 conditional revision/lifecycle DRAFT→ACTIVE→OFFSALE 与第二版本 DRAFT→ACTIVE，均为合成 DB backstop 探针、OFFSALE 终态由 catalog-order 服务拥有且数据库不证明 OFFSALE→ACTIVE、stale revision 零行、`CATALOG_VERSION_PUBLISHED_IMMUTABLE`/`CATALOG_OFFER_RELATION_IMMUTABLE` `P0001` guard、`uq_catalog_version_active` 第二个 ACTIVE 精确 `23505`、retire-then-activate 后恰一行 ACTIVE、product/benefit runtime `42501` 与 owner `CATALOG_ROW_APPEND_ONLY`、product/version/offer/benefit 共 22 个 `23514`+精确约束名探针，全程回滚）、`v004OrderPaymentLifecycleAndAppendOnlyBackstops`（order/payment 合法 UNPAID→PAID 且 PAID 保持终态、独立 UNPAID→CLOSED fixture 条件 revision 与真实 stale 零行，均为合成 DB backstop 探针、PAID/CLOSED 终态与 verified provider 证据由 catalog-order 服务拥有且数据库不证明 PAID→CLOSED、`ck_customer_order_payment_shape` 双向形状、`CUSTOMER_ORDER_SNAPSHOT_IMMUTABLE`/`PAYMENT_ORDER_IDENTITY_IMMUTABLE` 六列 guard、`purchase_consent_id` NULL `23502`、payment event verified/unverified 保留与 `(provider,provider_event_id)` 唯一 `23505`、event runtime `42501`/owner append-only、13+9+7 个 check 探针，全程回滚）、`v004ForeignKeyAndStagedConsentFkBackstops`（staged V004 证据：orphan-consent 可插入并回滚、V004/V006 时 `activation_consent` 零表且无 late consent FK；final 有效订单使用真实 PURCHASE consent parent、随机 orphan `purchase_consent_id` 以精确 `23503`+`fk_customer_order_consent` 拒绝、全部缺失父 `23503`、代表性父删除 RESTRICT、consent 父删除触发 `CONSENT_TRANSITION_APPEND_ONLY`/`P0001`，全程回滚）和 `concurrentCatalogPublicationAndCommerceIdentityHasOneWinner`（五个双连接场景：unlocked publication、advisory-lock retire/activate stale loser、order idempotency、payment_order-by-order 与 provider transaction、payment event identity；distinct `application_name`、`statement_timeout`、`pg_stat_activity` wait-event 阻塞探测与 future 超时，loser 收到精确 `23505`+约束名，终态唯一胜者；finally scoped FK-safe 清理（方法局部 catalog/commerce id 依赖序删除、两个命名 append-only 触发器同事务恢复、逐 id 零行断言））。
- PA5 V005 S2 的五个行为/并发方法（仅数据库可见 backstop；无 application service、无 API/JPA/runtime DataSource/Flyway 接线、无 trial/entitlement/reservation/activation/consent/evidence/sharing/cloud/UI）：`v005TaskTtlLifecycleAndGuardBackstops`（16 个 outbound named check 精确 `23514`、PENDING/ttl 30/revision 1 默认、重复 idempotency `23505` 不改 TTL、`OUTBOUND_CALL_TASK_IMMUTABLE`/`TERMINAL`/`CLAIM_INVALID` `P0001`、live-caller `23505`、conditional state+revision 成功/stale 零行、terminal 后新 PENDING、runtime `42501`，全程回滚）、`v005SessionCallCanonicalCallerAndReciprocalLinkBackstops`（14+15 个 session/call check、ACTIVE/UNKNOWN caller occupancy 与终态释放、immutable origin owner `P0001` 与 runtime `42501`、started_at 按 F-PA5-PLAN-04 为 guard `P0001` 而非 `42501`、reciprocal link 顺序与 relink/clear 拒绝、`uq_outbound_task_claimed_call` `23505`，全程回滚）、`v005LegEventDecisionFrozenIdentityAndAppendOnlyBackstops`（7+10+11 个 leg/event/decision check、`CALL_LEG_IDENTITY_IMMUTABLE`、event domain/id 与 sequence `23505`、payload/identity runtime `42501`、legal ENTER_CALLEE/DIAL_TASK_CALLEE+random reservationUUID（noFK）/direct success/refusal shapes、decision `uq_ivr_decision_call_purpose` `23505`、owner append-only `IVR_DECISION_APPEND_ONLY` `P0001` 与 runtime `42501`；DTMF/ENTER_CALLEE/Q-input 为 shapes only，全程回滚）、`v005ForeignKeyAndDeferredReservationFkBackstops`（全部 15 个缺失父 `23503`、代表性父删除 RESTRICT、`V005_FK_DEFS` 全量复核、两个 NO_FK root、reservation 可空无 FK、无 entitlement/activation 表，全程回滚）和 `concurrentV005TaskClaimAndActiveCallHasOneWinner`（六个双连接场景：live-caller task、active-call occupancy、conditional claim、event domain/id、event sequence、decision purpose；distinct `application_name`、`statement_timeout`、`pg_stat_activity` wait-event 阻塞探测与 future 超时；unique loser 精确 `23505`+约束名、conditional-claim loser 零行、category-2 savepoint 清除双向 link 且 pre-savepoint call 存活、category-3 整体回滚后无 claim/link；finally scoped FK-safe 清理（方法局部 ivr id 依赖序删除、cyclic `claimed_call_id` 链接按 plan §7.3 先清除、`trg_ivr_decision_immutable`/`trg_outbound_call_task_guard` 同事务恢复、逐 id 零行断言））。
- PA6 V006 S1 的三个方法：`v006EntitlementReservationUsageInventoryAndGuardShapesAreExact`（七表/84 列/50 check/12 唯一键/29 索引/15+1 late 普通 immediate RESTRICT FK、`issue_first_trial` 与七个 `SECURITY INVOKER` 触发函数与七个触发器的 tgtype 矩阵、50 check 谓词 whole-def inventory、零 id default/sequence、`source_ref_id` 有意无 FK、无 V008+ 对象）、`v006OwnerPublicRuntimeAndCrossModuleAclsAreExact`（`entitlement_metering` schema USAGE/CREATE 矩阵、owned `SELECT`/`INSERT`/精确列级 `UPDATE`、cross-module 精确列 `SELECT`（`ivr_role`/`catalog_order_role` 对七表逐列 exact 期望）、function `EXECUTE` 仅 `issue_first_trial` 给 `activation_consent_role`/`entitlement_metering_role`、PUBLIC ACL 为零、append-only 表 runtime `42501` 含 `trial_grant` 直接 INSERT 拒绝（owner 不可变 guard 行为由 S2 方法证明））和 `v006IssueFirstTrialGrantReplayConflictAndPolicySemantics`（参数/`FIRST-TRIAL` campaign/`TRIAL_POLICY_NOT_FOUND`/draft/disabled/stale policy 探针、`GRANTED` 写入 grant+trial_grant+balance 与有限 10 字段 Outbox 身份/字段集/timestamp token 等于持久化事实/独立 Java 规范化 SHA-256 相等、grant snapshot/sha 等于所选 policy、policy 停用后对已授予 subject 的 `REPLAY`/`ALREADY_GRANTED` 无新 policy 选择、`TRIAL_ACTION_CONFLICT`、`TRIAL_DATA_INTEGRITY` missing-grant/missing-balance/subject/source_type/source_ref_id/entitlement_type/valid_from/granted_at/expires_at/unit-mismatch/cross-subject-source、回滚后零行）。
- PA6 V006 S2 的四个方法（仅数据库可见 backstop；无 application reserve/settle/issue/publish/select service、无 API/JPA/runtime DataSource/Flyway 接线、无 V008+ 对象）：`v006TrialBalanceIssuanceLifecycleAndAppendOnlyBackstops`（trial-policy publication/disable 形状、`uq_trial_policy_enabled`、publication guard 允许一次 publish UPDATE 后拒绝 content/publisher 变更、entitlement grant/trial grant/usage fact append-only owner `P0001` 与 runtime `42501`、balance 两个精确 `23514`、issuance 状态形状（`ck_issuance_state_shape` 行形状检查；`ISSUED` 终态为未来应用服务生命周期规则，非 DB 拥有）、7+8+5+5+10 命名 check 探针与有效正控、回滚零行）、`v006ReservationUsageForeignKeyAndLateFkBackstops`（reservation 状态形状含 `ck_usage_reservation_state_shape`/`ck_usage_reservation_settled`、usage-fact reservation/type 与 source/event 唯一、全部 16 个缺失父 FK 精确 `23503`+约束名含 late `fk_ivr_decision_reservation`、代表性父删除 RESTRICT、late FK 仅 V006 之后存在且 immediate/not deferrable、`source_ref_id` 无 FK、9+6 reservation/usage check 探针、回滚零行）、`v006NestedOutboxAtomicityAndReplayRollbackEvidence`（事务性 REVOKE `outbox_append` 后 `issue_first_trial` 原生 `42501 permission denied for function outbox_append`、savepoint 回滚保留 revoke 且零 local trial/grant/balance/Outbox 行、外层回滚后新连接 EXECUTE 恢复且调用成功、整事务失败回滚全部、commit 一次 GRANTED 后从新连接观察恰一行 trial/grant/balance/Outbox 与 REPLAY/ALREADY_GRANTED 零新增，finally FK-safe 清理）和 `concurrentV006FirstTrialAndReservationIdentityHasOneWinner`（两个真实连接 + distinct `application_name` + `pg_stat_activity` lock-wait 探测 + bounded `statement_timeout`/future timeout；race `issue_first_trial` 恰一 GRANTED 且 loser 为精确 REPLAY/ALREADY_GRANTED/TRIAL_ACTION_CONFLICT；race reservation/trial_grant/usage_fact reservation+type/usage_fact source 各恰一 winner 且 loser 精确 `23505`+约束名；category-2 savepoint 保留已提交 trial/grant/balance；category-3 整体回滚无 partial row；finally 仅删除 method-local 行并恢复四个命名触发器）。
- PA7 V007 S2 的三个方法（仅数据库可见 backstop；无 application service、无 API/JPA/runtime DataSource/Flyway 接线、无 V008+ 对象）：`v007ConsentShapeDefaultsAppendOnlyAndRollbackBackstops`（IVR/session、account、employee 三种 source/channel 形状正控、15 个 consent 命名 check 精确 `23514`+约束名（重叠 check 以 savepoint 隔离并验证 catalog 恢复）、PostgreSQL 填充的 `accepted_at` 默认、event-domain 唯一 winner 与跨 domain 同 event_id 放行、owner `P0001`/runtime `42501` append-only、强制后续失败回滚 consent 插入，全程回滚零行）、`v007ActivationHeadTransitionRevisionMatrixAndImmutabilityBackstops`（head 默认 INACTIVE/revision 1/数据库时间戳与 time-order check、每 subject 一个 activation、仅 status/revision/updated_at 的合法 runtime 更新、immutable 列 owner `P0001` 与 runtime `42501`、3 head + 13 transition 命名 check 精确 `23514`+约束名与正控、精确矩阵含非矩阵 pair 拒绝与 shape-valid/service-invalid 回滚控件、revision progression、三个 transition 唯一身份、actor/channel 形状、append-only、整事务插入 consent/head/transition 并更新 head 后强制失败无 partial）和 `concurrentV007ActivationAndTransitionIdentityHasOneWinner`（两个真实连接 + distinct `application_name` + `pg_stat_activity` lock-wait 探测 + bounded `statement_timeout`/future timeout；race `uq_consent_event`/`uq_service_activation_subject`/`uq_activation_transition_revision`/`uq_activation_transition_action`/`uq_activation_transition_status_event` 各恰一 winner 且 loser 精确 `23505`+约束名；conditional expected-revision head update loser 零行并 reread winner 状态；整事务强制失败无 partial consent/head/transition；finally 仅删除 method-local 行并恢复两个命名触发器）。
- PA8 V008 S1 的三个方法：`v008EvidenceInventoryAndGuardShapesAreExact`（精确 catalog/guard/default/service-wave 与 staged-prefix 边界）、`v008OwnerPublicRuntimeAndCrossModuleAclsAreExact`（owner/PUBLIC/runtime/cross-module ACL）和 `v008ForeignKeyAndDeferredCreationCycleFkBackstops`（10 FK 的精确模式、缺失父/RESTRICT/deferred 父删除及局部清理）。
- PA8 V008 S2 的三个方法：`v008MediaRecordingShapeDefaultsAppendOnlyAndRollbackBackstops`（media/recording 20 check、默认、状态/revision、append-only 与 recording-only 回滚）、`v008CreationCycleBothOrdersAndTerminalLifecycleBackstops`（其余 19 check、双顺序含 ORIGINAL/runtime 提交、精确错误类别、终态与完整 T-S3-12 回滚）和 `concurrentV008EvidenceCreationAndRecordingIdentityHasOneWinner`（四个命名 unique 与同 source record/event pair 的有界双连接唯一胜者、loser 全回滚与局部清理）。
- S2/S3 断言全部按方法局部 key/UUID 范围计数；共享容器中其他方法或历史行不影响断言。并发用例使用两个连接、`pg_stat_activity` 阻塞探测、`statement_timeout` 与 future 超时，不依赖仅靠 sleep 的时序断言。S3 的临时 decoy schema、outbox 行与 hostile-test idempotency 行均在 `finally` 中有界清理；audit append-only 表从不 truncate。
- **fail-closed**：Docker daemon 不可用、镜像拉取失败、容器启动失败、JDBC 连接失败、Flyway 失败或任一断言失败都使 Maven build 非 0。没有 `@Disabled`、`Assumptions`、`disabledWithoutDocker` 或环境变量 skip。
- `maven-failsafe-plugin` 只在 `container-smoke` profile 内绑定，`failIfNoTests=true`；若 profile 激活但测试未被匹配，build 失败。
- 默认 `./mvnw -B -ntp verify` 成功**不等于** container smoke 通过；只有 `-Pcontainer-smoke verify` 的 failsafe 结果（累计既有 S1+S2+S3 加 PA9 S1–S3 恰好 64 个 test、`skipped=0 failures=0 errors=0`）才算容器证据。
- V001/V002/V003/V004/V005/V006/V007/V008/V009 的创建顺序、checksum 和 inventory 是 S1 证据；S2 证据覆盖 idempotency/Outbox first-result 与事务原子性，S3 证据覆盖 audit/security 行为矩阵。PA7 V007 S1 只证明 V007 catalog/ACL/FK inventory 与 staged-prefix 边界，S2 只证明 V007 数据库可见 consent/head/transition 生命周期/矩阵/append-only/并发 backstop，不新增 V008+ migration 或 application service；author 证据不等于 accepted checkpoint 或生产验收。
- `postgres:16` 是 test-only fixture（design family `16+`），不是 production DB 版本承诺；digest 尚未 pin。Testcontainers superuser 用于迁移 owner/grantor setup、`CREATE ROLE`/`SET LOCAL ROLE` 与 catalog probes，不是 production provisioning。V010 生产迁移身份必须证明可假定各命名 owner 并管理 role 属性/成员。

## 模块边界

14 个模块都是 `com.onecall.core` 的直接子包；每个包包含 `package-info.java`（`@ApplicationModule`）和 package-private `ModuleMarker`。`allowedDependencies` 表示同步 Java 依赖上限；空集合必须是显式 `{}`（deny-all），不得使用 bare `@ApplicationModule`（默认 `OPEN_TOKEN` 为 unrestricted）。

| 模块包 | allowedDependencies |
| --- | --- |
| `customer_iam` | `{"sharing::customer-query"}` |
| `organization_access` | `{customer_iam}` |
| `operations_iam` | `{operations_audit}` |
| `subject_number` | `{}` |
| `activation_consent` | `{subject_number}` |
| `ivr` | `{subject_number, activation_consent, entitlement_metering, evidence}` |
| `catalog_order` | `{customer_iam, subject_number}` |
| `entitlement_metering` | `{catalog_order, subject_number}` |
| `evidence` | `{entitlement_metering}` |
| `sharing` | `{evidence}` |
| `ai_orchestration` | `{evidence, entitlement_metering}` |
| `notary` | `{evidence}` |
| `operations_audit` | `{}` |
| `platform_reliability` | `{}` |

`ModuleBoundaryTests` 断言精确 14 模块集、annotation 存在、与上表 exact set equality、discovered production edges 精确包含 `customer_iam -> sharing::customer-query` 且不超过配置上限，并证明 cycle / forbidden / internal 三类 test-only fixture 均被 `Violations` 拒绝；同时断言 production/fixture model exposure 与精确允许目标。`SharingQueryBoundaryTests` 断言 `customer-query` 是精确的非 unnamed named interface，恰有八个顶层类型和三个嵌套类型（包括 `ShareQueryDiagnostic`）、存在 source annotation，并断言 named interface 的精确导出成员和方法。`CustomerApiBoundaryTests` 断言 controller imports 精确，并禁止 persistence、reflection、直接构造及 diagnostic import/use。测试类位于 `com.onecall.archtests`，fixtures 位于 `com.onecall.archfixtures`，不会成为第 15 个模块。

## Modulith moments auto-configuration

`spring-modulith-starter-core` 传递引入 `spring-modulith-moments`，其 `MomentsAutoConfiguration` 启用 `@EnableScheduling` 并创建非 daemon 调度线程，使本无 domain event 的 bootstrap JVM 启动后无法退出。S1 在 `application.yml` 通过 `spring.autoconfigure.exclude` 排除该未使用的 auto-configuration；依赖本身保留。后续 domain work 需要时间事件时，必须显式重新启用并评审生命周期/调度线程配置。

## CI（`.github/workflows/ci.yml`）

- 两个 job、只读权限（`contents: read`），只在 `backend/**`、contract assets（`api/openapi/**`、`protocol/**`、`security/**`、`deployment/capacity/**`、`acceptance/**`）、本 workflow 与顶层 `docs/*.md` 变化时触发；prototype/screenshot-only 变更不触发。
- `java-runtime`：Temurin `21.0.13+9`（`actions/setup-java` 精确 pin，不用 `check-latest`）、`./mvnw` 断言 Maven `3.9.9`、先 `docker info`、再 `./mvnw -B -ntp -Pcontainer-smoke verify`；job 解析 Surefire XML（196 methods / 29 classes）与 Failsafe XML（204 methods / 13 classes），要求合计 400 且 failures/errors/skips 均为零，然后执行 default 与 opt-in web packaged-JAR smokes，以及 production-JAR firewall 的 82 个 adversarial probes；保留 Java/Maven/Docker 与 30 分钟 ceiling 约束。
- `contract-regressions`：Node `22.23.4` 精确 pin、`npm ci` + `npm run check:s3`，以及 A2/A3/A4/A5 既有 validator 命令（不修改其 fixtures/语义）。
- `docker info` 在任何 Maven/容器步骤之前；Docker 不可用时 job 立即失败，不会出现“测试被 skip 但 job 绿”。

## 证据边界（重要）

- 本工程只提供 **build/static/synthetic** 证据：Maven 构建、Enforcer 规则、Modulith 边界测试、classpath/jar firewall、boot smoke、真实 PostgreSQL container smoke，以及 A1-A5 静态/合成 contract regressions。
- 默认 `./mvnw verify` 不需要 Docker，且**不等于**容器 smoke 通过；author 环境的 container smoke 可以是 `NOT RUN`，但 PA1 accepted checkpoint 前必须由 controller 在 Docker-capable 环境实际执行 `-Pcontainer-smoke verify` 并通过。
- 本地/CI 成功都**不是** A5 `PASS`、`productionAccepted=true` 或生产验收；不证明 carrier/IVR media/腾讯云/provider/load/restore/penetration/manual/production acceptance，不创建 A5 evidence/authority/acceptance record。GitHub Actions 结果只有在真实运行时才算证据，未运行前不得声称 CI 绿。
- 历史 PA12 checkpoint：当时 `verify` 产生 67 个 Surefire 方法（13 classes），`-Pcontainer-smoke verify` 产生 92 个 Failsafe 方法（4 classes，64+10+10+8），合计 159。历史 PA14 slice 1 inventory 是 108 Failsafe、77 Surefire、185 combined；历史 revoke slice inventory 是 113 Failsafe、78 Surefire、191 combined；历史 rotation slice 预期是 118 Failsafe、79 Surefire、197 combined；历史 PA15 inventory 是 19 Surefire classes/91 methods + 7 Failsafe classes/126 methods（64+10+10+8+8+18+8），217 combined；历史 PA17 是 103 Surefire / 20 classes + 162 Failsafe / 9 classes = 265，原 ACL suite 12 methods 加 admission ACL suite 8 methods；V001–V011 与 OpenAPI 保持冻结。author 证据和本地/CI 成功均不是 accepted checkpoint 或生产验收。
- PA5 aggregate deepreview fix-1 backstops (database-only): terminal task/call facts are absorbing, `UNKNOWN` only converges to `ENDED`/`FAILED`, confirmed sessions bind `confirmed_subject_id` to `subject_id` and clear it outside `CONFIRMED`, and call-event redacted payloads require typed source members plus a lowercase 64-hex server fingerprint. These are covered by existing V005 S2 methods; no application service/API claim is added.

## PA9 V009 S1 Sharing Persistence

- Historical PA9 S1 `-Pcontainer-smoke verify` inventory was 64 named Failsafe methods; the current cumulative inventory adds the later PA10–PA13 suites and PA14 through rotation slice 3. CI checks source = expected names = XML, rejects duplicate cases, and requires zero failures/errors/skips.
- The historical PA9 clean chain staged 004 → 005 → 006 → 007 → explicit 008, executed both sharing-absence fences at 008, then applied exactly one V009; that checkpoint required nine ordered successful migration rows/resources. Current PA17 history has twelve entries, including privilege-only V010, V011 and V012 outside the nine structural waves. Final V006/V007/V008 inventory calls use the live V009 fence, preserving all non-sharing exclusions.
- V009 atomically creates the complete frozen sharing schema: three tables, 38 ordered columns, 31 literal checks, 13 named indexes, six immediate RESTRICT/RESTRICT FKs, nine defaults, three owner-local SECURITY INVOKER trigger functions and four triggers. ACL evidence covers eight grant UPDATE columns and exactly 34 foreign SELECT columns, with no foreign write/row lock.
- Added S1 methods: `v009SharingInventoryAndGuardShapesAreExact`, `v009OwnerPublicRuntimeAndCrossModuleAclsAreExact`, `v009ForeignKeyAndRestrictDeleteBackstops`. The independent CHECK oracle is generated on PostgreSQL 16 from literal accepted-plan predicates, not the delivered migration.
- Historical V009 S1 evidence proved catalog/ACL/FK boundaries; S2 added executable predicate/default/append-only and lifecycle/revision evidence. S3 added SQL-only admission count-once/replay/limit, whole-transaction rollback and bounded two-connection race witnesses; no application service consumption was proven. The historical statement that no V010 object was introduced applies to that V009 gate only. Local S1 commands/results remain in `docs/gateflow/pa9-v009-sharing-foundation-s1-implementation.md`; author completion is not gate acceptance or remote CI success.

## PA9 V009 S2 Database Evidence

- Added exactly `v009ShapeDefaultsAndAppendOnlyBackstops` and `v009GrantLifecycleRevisionMatrixAndImmutabilityBackstops`; the accepted S2 checkpoint had 62 source/CI/Failsafe methods (current S3 total: 64), with 10 separate Surefire tests and no skipped/disabled methods.
- PostgreSQL 16/Flyway probes cover all 31 named CHECK predicates with positive/boundary and exact `23514` negatives, nine explicit defaults, 32 NOT NULL columns (`23502`), eight PK/UNIQUE names (`23505`), and owner `P0001/SHARING_ROW_APPEND_ONLY` versus runtime `42501`. Overlapping checks/guards are isolated only within unconditionally rolled-back savepoints; full catalog and trigger state are restored. CHECK UNKNOWN for absent/null nested JSON is deliberately preserved, not strengthened into a service schema.
- All 16 status pairs, the six legal directed changes, controlled revision deltas old+1/old/old−1/old+2, stale expected-revision zero-row explicit rollback, extension/early-expiry/rotation/generation guards and all 12 frozen columns are exercised. Every probe rolls back and verifies complete grant/history restoration, including fresh connections for committed lifecycle baselines.
- Same-state LOCKED/EXPIRED/REVOKED generation increases, ACTIVE code rotation and mixed ACTIVE lock+extension are structural successes but service-forbidden; only LOCKED→ACTIVE is a legal code-rotation action. Synthetic timestamps, salts/digests and one-hour extension probes are DB-shape witnesses, not approved KDF/TTL/limit policy. The count-update witness checks only revision shape, not an S3 admission transaction.
- Local command outcomes, retained logs/XML and hashes are recorded in `docs/gateflow/pa9-v009-sharing-foundation-s2-implementation.md` and `docs/gateflow/pa9-v009-sharing-foundation-s2-completion-1.md`. V009 remains frozen; the historical S2 gate added no sharing service/API/worker/integration or V010. Author completion is not controller acceptance, independent review, remote CI green or production readiness.


## PA57 Direct Outbound Authorization

The authenticated `POST /api/v1/ivr/calls/{callId}/outbound-authorizations` boundary uses the existing opt-in inbound persistence graph. Its default trusted verifier is unavailable; this foundation does not configure live ingress, policy, keys or telephony. A fresh no-task authorization freezes one `DIRECT_AUTHORIZATION` result and one reservation in the owner transaction. Same/new-event retries retain the original source, encrypted payload and cutoff, after current identity/binding/risk checks. A direct success has null action/task and an internal-only `authorization.calleeNumber`; redacted snapshots omit the entire authorization object.

PA57's validation target is 450 production Java files, 318 test Java files, 184 unit classes/1588 methods and 73 PostgreSQL classes/1024 methods, with 24 unchanged migrations. These are required inventories, not a claim that a particular run has passed; fresh execution evidence and remaining obligations are recorded in `../docs/gateflow/pa57-ivr-direct-outbound-authorization-foundation-s1-implementation.md`.

## PA9 V009 S3 SQL Transaction And Race Evidence

- At the historical PA9 S3 checkpoint, exactly `v009AdmissionCountOnceLimitAndAtomicRollbackBackstops` and `concurrentV009AdmissionIdentityLimitAndLifecycleHasOneWinner` completed the source/CI/XML inventory at 64, with 10 separate Surefire tests. Historical PA15 cumulative totals were 7 Failsafe classes/126 methods (64+10+10+8+8+18+8) / 19 Surefire classes/91 methods / 217 combined. Historical PA17 totals were 20 Surefire classes/103 methods + 9 Failsafe classes/162 methods = 265, including the 12-method ACL suite. Both suites require zero failures/errors/skips.
- Historical V009 S3 test SQL ran this READ COMMITTED transaction/race protocol under `sharing_role`; that evidence predates V010 and does not describe the current query principal. Since V010, `sharing_role` is read-only and the future command-side ACL principal is `sharing_command_role` (still unwired). The historical SQL locked and read the grant, looked up the existing key before limit/INSERT, wrote the synthetic redacted admission event, and conditionally updated count/revision; it was never a sharing service, authorization decision or ticket reconstruction.
- Observation events (`PAGE_OPENED`, `PREFETCH_IGNORED`, `VERIFICATION_FAILED`) and a post-admission `TICKET_FAILED` shape append without consuming another admission. Exact event-domain/id lookup replays the first fact; unique collisions report the frozen constraint. No ticket is issued, and placeholder digests/expiry labels are synthetic database witnesses, not production hashing or TTL policy.
- Whole-transaction rollback covers admission/event/count sentinel, duplicate event/key/number errors, guard refusal, forced zero-row stale expected revision (explicit rollback), and lifecycle/event plus rollback-only existing audit/Outbox function calls. Fresh connections verify full grant/history equality and no nested side effect. Clock probes cover future/past windows and a long-lived transaction whose `now()` remains before expiry while `clock_timestamp()` has crossed it.
- Real two-connection races cover separate grant share-ID/token-hash and event identities with winner commit/rollback; same admission key including max=1; distinct last-slot keys with winner commit/rollback; and admission vs revoke, legal lock-then-code-rotation, observed expiry and LOCK in both orders. Distinct application names, 20-second statement timeout, observed `pg_stat_activity` Lock wait (15-second detection) and 30-second future bound prove ordering, not sleep. Fresh reads pin identities, counts, status, generations, revisions and loser-sentinel absence. No explicit foreign row lock is taken.
- Method-local FK-safe cleanup restores the two sharing immutable triggers and existing V008 cleanup controls, then rechecks sharing catalog/triggers/FKs and V008 FK flags. Actual local commands, outcomes and retained hashes are in `docs/gateflow/pa9-v009-sharing-foundation-s3-implementation.md` and `docs/gateflow/pa9-v009-sharing-foundation-s3-completion-1.md`. That historical S3 gate added no service/API/worker/Redis/COS/KMS, production policy or V010; remote CI, controller acceptance and production readiness were not claimed.

## PA58 Call-Event Ingestion Foundation

`POST /api/v1/ivr/calls/{callId}/events` accepts only the eleven frozen event types through the existing IVR boundary. Authentication covers the complete bounded body before parsing. The default trusted event verifier and D10 payload cipher are unavailable; no production credential, signing implementation, key custody, live telephony or provider ingress is supplied.

Global event identity and normalized occurrence time govern replay. Proven replays do not encrypt again, renew authorization, settle twice or publish again. Fresh events bind the persisted session and call, serialize with caller/session/call locks, and persist an APPLIED, IGNORED or QUARANTINED receipt. UNKNOWN retains occupancy while allowing consistent owned leg progress; only a valid authoritative terminal/reconciliation or attested expired no-start can settle or release. The metering collaborator uses the existing four-role login, physical transaction and named interface; no new allocator, pool, role, migration or module edge is introduced.

The PA58 target is 463 production Java files plus 27 resources, 331 test Java files, 192 unit classes/1652 methods and 77 PostgreSQL classes/1064 methods. V001–V024 and OpenAPI remain frozen. These inventories are requirements, not passing evidence. The implementation report at `../docs/gateflow/pa58-ivr-call-event-ingestion-foundation-s1-implementation.md` records actual commands, failures, hashes and deferred acceptance. Q28 scheduling, production verifier/D10 custody and live LINE/CLOUD acceptance remain separately owned work.
