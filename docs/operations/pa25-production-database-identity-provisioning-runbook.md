## PA52 Exact-Four IVR Credential Overlay

This additive overlay supersedes only PA51 current exact-three IVR rollout
advice. All historical PA25/PA51 procedures, hashes and callerless R6 diagnostic
writer inventories remain intact. No PA25 SQL, migration, role, grant oracle,
function or external-name slot is changed by PA52.

1. Before separately provisioning IVR, execute the unchanged PA25 apply/check
   procedure below with its existing four external-name slots. Preserve command,
   operator, database identity, start/end/exit, 24 successful migration history
   rows, 452 ACL oracle and seven LOGIN/twelve membership evidence. An independent
   database without the separate IVR edges may supply the same PA25 proof.
2. Capture the existing dedicated IVR LOGIN, NOINHERIT/safe attributes, direct
   exact-three membership graph and absence of direct object/column/schema/
   routine/default grants, ownership and unsafe role/database settings. Stop
   admission, drain in-flight transactions and close the old IVR pool.
3. Through trusted administrative tooling with a quoted/validated identifier,
   add only this membership to the existing LOGIN:

   ```sql
   GRANT activation_consent_role TO <existing_dedicated_ivr_login>
     WITH ADMIN FALSE, INHERIT FALSE, SET TRUE;
   ```

4. Capture the exact one-edge diff and unchanged four NOLOGIN target roles.
   The LOGIN's complete direct/SET closure must now be exactly `ivr_role`,
   `subject_number_role`, `activation_consent_role`, `entitlement_metering_role`;
   every edge is ADMIN FALSE/INHERIT FALSE/SET TRUE. No replacement credential,
   intermediate role, second datasource, startup GRANT or direct object grant
   is authorized. Password/TLS/pg_hba/secret delivery remain operator duties.
5. Deploy PA52, prove startup and current-transaction checks on the existing
   inbound datasource/manager and one READ COMMITTED connection, then resume.
   Record LOGIN/PID/transaction and literal role restoration evidence without
   logging passwords, raw numbers, SQL parameters or sensitive payloads.
6. Preserve negative PA25 apply AND check runs after separate exact-three IVR
   provisioning and after exact-four expansion. Both must reject atomically
   with `PA25_TOPOLOGY_REJECTED`, without ACL/history/role mutation. Do not add
   a fifth input slot, edit the PA25 SQL, weaken its oracle or claim post-IVR
   PA25 green. PA52 validation is separate credential evidence, not PA25 proof.

Rollback: stop/drain PA52 traffic and pool, revoke only the added
`activation_consent_role` membership through trusted tooling, prove the original
exact-three graph and restart the old binary before resuming. PA51 rejects four
roles and PA52 rejects three; never overlap the validators or loosen equality
to permit a rolling deployment. Retain before/after/rollback operator evidence
and the implementation report's actual native results; this procedure is not
production acceptance or readiness evidence.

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

Current test inventory: Surefire77/712 + Failsafe32/520 =109 classes/1232 ordinary methods; annotation lines1233 with one historical comment. PA25 remains20 methods; PA36 adds8+16. POM includes32. XML must show failures0/errors0/skipped0; source/static assertions are not runtime evidence. Controller owns full PostgreSQL16/Docker/packaging validation and external production acceptance; production readiness NOT CLAIMED. No dependencies, wrappers, OpenAPI, V001–V017 or application code change.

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

## PA45A Operations Audit Read Identity Prerequisite — 2026-11-29

PA45A supersedes the PA42 "eleven-membership-edge" and "seven SET targets"
wording for the membership graph only; the PA42 ACL counts (**20** migrations,
**449** tuples, customer **92** = seven schema USAGE + 85 column SELECT) are
unchanged. The current approved graph is **twelve** membership edges with
**eight** Operations SET targets. Exactly one edge is added:

```text
LO -> audit_reader_role   WITH ADMIN FALSE, INHERIT FALSE, SET TRUE
```

audit_reader_role is the fifth shared-context target (NOLOGIN, migration-default
INHERIT TRUE, only audit schema USAGE and audit.audit_fact SELECT from V001); it
is not a monitored effective role. effective_roles=9 and the 449-tuple oracle are
unchanged; capability boundary is 14 and full boundary 18. Current success
markers are exactly `PA25_APPLY_OK logins=7 effective_roles=9 memberships=12`
and `PA25_CHECK_OK logins=7 effective_roles=9 memberships=12`. Apply/check
inputs and the four-name command pattern are unchanged from the PA42 block.

Validation steps on PostgreSQL 16 after Flyway V001→V020 and PA25 apply/check:

1. Assert the exact twelve-edge graph; the original eleven edges stay exact and
   the new edge is `audit_reader_role|pa36_operations|false|false|true|true`.
2. Without SET, direct login SELECT on audit.audit_fact is denied (42501) and
   `has_table_privilege` for the login is false.
3. After `SET LOCAL ROLE audit_reader_role` the minimum SELECT succeeds;
   INSERT/UPDATE/DELETE/TRUNCATE stay denied with 42501 on a writable direct
   connection. Inside a read-only transaction a write attempt fails with 25006
   (read-only wrapper), which is never ACL evidence.
4. Role/session/backend identity restoration is exact across success, failure,
   rollback and backend termination; pool checkout returns the operations login
   with autoCommit=true and readOnly=false.

No migration, new role/object, direct login table grant, audit API, access event
or Outbox write is added. Production acceptance is **NOT EXECUTED**; TLS,
pg_hba, credential custody, pool-drain and deployment prerequisites retain their
Platform/Security/Operations owners.


## PA46 Current Provisioning Boundary — 2026-11-30

This section supersedes the PA42/PA45A numeric provisioning counts without rewriting their historical-in-place statements. Current provisioning requires exactly **21** successful migrations through V021 and **450** effective ACL tuples. Customer privileges remain **92**: seven schema USAGE plus 85 column SELECT grants.

V021 adds exactly **+1** `operations_iam_role` routine EXECUTE versus PA42: `audit.append_access_event(uuid,timestamp with time zone,text,text,uuid,text,text)`. This is not a customer grant. The seven logins, 12 membership edges and eight Operations SET edges are unchanged; `audit_reader_role` remains SELECT-only on `audit.audit_fact` with no access-event table privilege. PUBLIC and runtime direct table access are revoked; default ACL safety remains empty.

`JooqOperationsAuditAccessEventAppender` uses a dedicated guarded read-write transaction after the unchanged read-only audit transaction, on the same four-connection read pool and read feature flag. Successful pages (including empty pages) and the five frozen denials append one trace-identified, fingerprint-bound event; exact replay returns the same id and changed content conflicts. Exact-route authentication denials commit a SERVICE/null-actor event before the original 401. Any append failure suppresses the page/original denial and returns sanitized 503; flag-off credential probes also fail closed 503. Wrong routes/methods and infrastructure faults create no event. Access events never recursively append audit facts.

Operator signal: `OPERATIONS_AUDIT_ACCESS_APPEND_FAILED` WARN contains only a fixed failure classification, never tokens, actor ids, trace content or SQL. Sequential pool borrowals can increase latency and fail closed under saturation; this is not a hard five-second HTTP SLA. Retention/purge belongs to Q13 Operations/Backend; capacity belongs to the growth/capacity unit; sustained unauthenticated probe amplification and starvation belong to Security + Operations; metric/alert integration belongs to observability/security-operations. No limiter, queue, second pool, retention implementation or production-readiness claim is added here.

<!-- PA51 BEGIN -->
## PA51 Current Callerless Migration and Separate Inbound Credential — 2026-12-18

V024 is the exact authorized callerless-parent migration: `V024__ivr_callerless_rejected_call.sql`, description `ivr callerless rejected call`, 529 bytes / 13 LF lines, signed Flyway line CRC32 `-286515914`, LF SHA256 `5e2f224d9bbae17532e4722fc08fdd31e2269e57d345c680202f64e4eb8ae006`. Apply V023→V024 before enabling the application; current history requires all 24 migrations and the unchanged 452 ACL tuples. Retain V024 when rolling the application back; no reverse migration or ACL change is authorized.

V024 enforces caller triplet counts 0/3 and permits absence only for terminal REJECTED calls. It does not attest ingress origin or require a reciprocal decision. `DefaultIvrInboundResolveService` is the sole authorized callerless writer and commits one verified real REJECTED session, terminal CALLER_UNTRUSTED call and immutable decision atomically. Shared-role capability is not authorization for another writer. No fabricated caller, login, account, activation, consent, trial, task or reservation is created for this branch.

PA25 apply/check is defined for its own four-slot graph and twelve membership edges. It must run **before or independently of provisioning the separate PA51 LOGIN** (and without other separate-login edges touching that graph). After that LOGIN exists, its three external edges are not admitted by PA25's unchanged topology oracle: on an otherwise valid database expect `PA25_TOPOLOGY_REJECTED`, not a post-provisioning green PA25 claim. The PA51 application startup/current-transaction validator is authoritative for that separate credential; it does not replace PA25's history/ACL evidence. Preserve the pre-provisioning PA25 evidence and independent current migration/ACL checks; do not pass the PA51 LOGIN as a fifth/fallback slot, omit a failure, grant extra edges or relax PA25. The identical sequencing statement and negative-evidence obligation belong in backend README and the runbook's new current PA51 section, leaving historical sections intact.

On a disposable validation database, retain successful PA25 apply/check evidence before adding the separate exact-three-role PA51 LOGIN. After adding only those three edges, unchanged PA25 check **and apply** must fail `PA25_TOPOLOGY_REJECTED` without partial ACL/history/membership mutation. PA51 startup/current-transaction admission must independently accept the exact credential and reject missing/extra/admin/inherit/wrong-role drift. This is an operator evidence obligation; these instructions do not provision a production credential or claim production execution.

R6 is an accepted application-only invariant with a remaining noncooperating direct-writer capability. Backend/IVR own runtime verifier/codec/transaction enforcement; Database/IVR/Backend own external-writer inventory and triage at the release integration gate. Database/SRE own the bounded read-only scan and completeness evidence. A clean scan cannot authenticate a forged compatible triplet, decrypt a payload or prevent later writes. No new trigger, role, grant, policy, scanner service or repair is authorized.

Run the following only with an **existing privileged PA25 diagnostic/database-owner identity** that already has SELECT visibility over every listed `ivr.call_record` caller/scan column, `ivr.inbound_session` field, `ivr.ivr_decision` field and `entitlement_metering.usage_reservation.call_id`. A missing required SELECT is a reported permission blocker; PA51 adds no role/grant/policy/service to satisfy it. Return only UUIDs/counts, never caller values, ciphertext, HMAC, payload or credentials.

Set psql `after_record_id` to the empty string for the first page (SQL NULL includes the zero UUID), then to each returned `next_cursor`. Each committed-snapshot invocation checks at most 1000 rows with a 2000ms statement timeout. Continue until `checked_rows=0`; record every page and any timeout/error. An incomplete, timeout or unknown scan is never clean. Multi-page execution spans snapshots; concurrent/later changes require another pass. A nonzero/unknown scan or unapproved writer blocks deployment pending owner triage; never adopt/repair rows silently.

```sql
BEGIN READ ONLY;
SET LOCAL statement_timeout = '2000ms';
WITH batch AS (
    SELECT id, call_id, session_id, status, ended_at, end_reason,
           task_id, subject_id, callee_ciphertext, callee_masked,
           access_number_masked, node_id, protocol_version,
           started_at, bridged_at, recording_started_at, recording_ended_at,
           authoritative_seconds
    FROM ivr.call_record
    WHERE caller_ciphertext IS NULL AND caller_number_hmac IS NULL
      AND caller_masked IS NULL
      AND (NULLIF(:'after_record_id', '')::uuid IS NULL
           OR id > NULLIF(:'after_record_id', '')::uuid)
    ORDER BY id LIMIT 1000
), checked AS (
    SELECT current_call.id,
           (current_call.status IS DISTINCT FROM 'REJECTED'
            OR current_call.ended_at IS NULL
            OR current_call.end_reason IS DISTINCT FROM 'CALLER_UNTRUSTED'
            OR num_nonnulls(current_call.task_id, current_call.subject_id,
                 current_call.callee_ciphertext, current_call.callee_masked,
                 current_call.started_at, current_call.bridged_at,
                 current_call.recording_started_at, current_call.recording_ended_at,
                 current_call.authoritative_seconds) <> 0
            OR session_row.id IS NULL
            OR session_row.trusted_caller IS DISTINCT FROM FALSE
            OR session_row.status IS DISTINCT FROM 'REJECTED'
            OR num_nonnulls(session_row.caller_ciphertext, session_row.caller_number_hmac,
                 session_row.caller_masked, session_row.subject_id,
                 session_row.confirmed_subject_id, session_row.confirmed_at,
                 session_row.guidance_status) <> 0
            OR (session_row.call_id, session_row.access_number_masked,
                session_row.node_id, session_row.protocol_version)
               IS DISTINCT FROM (current_call.call_id, current_call.access_number_masked,
                current_call.node_id, current_call.protocol_version)
            OR decision_row.id IS NULL
            OR decision_row.session_id IS DISTINCT FROM current_call.session_id
            OR decision_row.action IS DISTINCT FROM 'REJECT'
            OR decision_row.reason_code IS DISTINCT FROM 'CALLER_UNTRUSTED'
            OR num_nonnulls(decision_row.reservation_id, decision_row.source_event_domain,
                 decision_row.source_event_id) <> 0
            OR EXISTS (SELECT 1 FROM entitlement_metering.usage_reservation reservation_row
                       WHERE reservation_row.call_id = current_call.call_id)) AS incompatible
    FROM batch current_call
    LEFT JOIN ivr.inbound_session session_row ON session_row.id = current_call.session_id
    LEFT JOIN ivr.ivr_decision decision_row
      ON decision_row.call_id = current_call.call_id AND decision_row.purpose = 'INBOUND_RESOLVE'
)
SELECT count(*) AS checked_rows,
       (SELECT id FROM batch ORDER BY id DESC LIMIT 1) AS next_cursor,
       count(*) FILTER (WHERE incompatible) AS incompatible_rows,
       array_agg(id ORDER BY id) FILTER (WHERE incompatible) AS incompatible_record_ids
FROM checked;
COMMIT;
```

This documents the required operator procedure and residual ownership; no production scan, provisioning or readiness pass is asserted. Runtime inputs and validation commands are in the backend README PA51 section.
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

This PA49 overlay supersedes earlier current numeric boundaries without rewriting them: PA25 now requires exactly **22** successful migrations through V022 and **450** monitored ACL tuples. Customer privileges remain **92** (seven schema USAGE plus 85 column SELECT); seven logins, twelve membership edges and eight Operations SET edges remain unchanged. The independent entitlement delta is four owner-issued, non-grantable UPDATE column tuples (granted_seconds, valid_days, snapshot, snapshot_sha256), eight total with V006's existing four; it is not monitored454. No append privilege or role graph is added. Continue using the existing four external-name inputs and seven-login PA25 apply/check protocol; the old commands and counts retained below are historical only.

V022__operations_trial_policy_drafts.sql is 3,487 bytes, Flyway signed CRC32 **-1778894221**, LF/raw SHA256 **b54a022c6afd98192136c6dc47e8010614799cafc79139cde4eb118f77352f8b**. It permits null draft publishers, validates published publishers, adds the NOT VALID draft-shape check, and re-enrolls the named invoker guard as BEFORE UPDATE OR DELETE without changing its owner, identity or search path. Legacy rows are not certified canonical or globally validated.

The four ADMIN-only operations are create draft, replace draft, publish and disable, on the existing canonical trial-policy routes. JooqTrialPolicyWriteRepository uses the existing Operations connection and enlisted transaction/witness: IAM reads current authority only; entitlement_metering_role owns policy DML and audit.append_fact/platform.outbox_append. Create/replace append one audit fact per change and no Outbox; publication/disable append their redacted facts and required Outbox events atomically. State-only published no-ops and conflicts precede canonical snapshot validation; any actual mutation requiring a noncanonical audit snapshot fails closed with sanitized 503 and zero DML/facts. Advisory/affected-row locking, canonical content integrity and no-write uncertain-commit recovery remain mandatory.

Final source inventory is 368 production Java files, 263 test Java files and 25 resources, including 22 migrations; the latest production/resource manifest has 393 entries. Required Surefire inventory remains 151 classes/1360 methods and Failsafe 57/856 (208/2216 total, 2217 annotation lines including the historical comment, 57 POM IT includes). These are inventories, not claims of runtime execution.

Application rollback retains V022; no automatic down migration, legacy cleanup or global VALIDATE is authorized. The existing FIRST-TRIAL issuance/activation implementation and existing grants remain unchanged. This foundation and its documentation do not establish deployment readiness, live acceptance, independent M1/M2 acceptance or real-data validation; Database/Security own census/ACL evidence and SRE/Platform own operational readiness.

<!-- PA36 HISTORICAL BODY -->

# PA25 PostgreSQL 16 runtime identity provisioning

## PA29 Current Runtime Boundary (V017)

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


## Authority and limits

This is the bounded operator handoff for the accepted PA25 S1 contract. The executable is `backend/ops/postgresql/pa25-runtime-identities.sql`, not a Flyway migration or an application initializer. It is outside the runtime JAR. V001–V014 remain byte-frozen; V014 narrows the two target roles and V015 adds only the approved fourteen customer read tuples before this script runs. There is no business DDL, provisioning-time object ACL repair, new datasource or credential manager.

Backend owns this nonsecret contract and disposable acceptance tests. Platform/Database owns the selected cluster/database, actual superuser migrator/provisioner, protected service profile and exclusive cluster-wide administration window. Security owns credential generation, distribution, authentication policy, TLS, `pg_hba`, expiry approval and administrative audit. Operations owns deployment evidence, pool drain/restart and recovery coordination. No production connection, identity, password or endpoint is supplied here.

Role comments are trusted administrative assertions, not signatures. Anyone authorized to write the relevant shared-catalog comments can forge provenance; PostgreSQL administrative/catalog-writing authority must therefore be explicitly protected and audited. An advisory lock only coordinates cooperative executions in the same database. Platform must exclude concurrent role/catalog writers across the entire cluster, including other databases. A provider that cannot provide the frozen PostgreSQL 16 superuser authority blocks deployment; CREATEROLE alone is insufficient.

## Exact current identity map

The symbols LQ, LC and LW are private, externally approved names, not literal deployed names. There are six logins, seven effective roles, ten managed nodes and four membership edges.

| Boundary | Credential inputs | Effective identity |
| --- | --- | --- |
| Sharing query (`persistence`) | `ONECALL_DB_URL`, `ONECALL_DB_USERNAME`, `ONECALL_DB_PASSWORD` | LQ → `sharing_role` |
| Customer context (`web`) | `ONECALL_CUSTOMER_DB_URL`, `ONECALL_CUSTOMER_DB_USERNAME`, `ONECALL_CUSTOMER_DB_PASSWORD` | LC → `customer_iam_role` |
| Sharing commands (`persistence`, `ONECALL_SHARING_COMMAND_ENABLED=true`) | `ONECALL_SHARING_COMMAND_DB_URL`, `ONECALL_SHARING_COMMAND_DB_USERNAME`, `ONECALL_SHARING_COMMAND_DB_PASSWORD` | LW → `sharing_command_role` and separately `evidence_role` |
| Public share GET (command-enabled persistence) | `ONECALL_SHARING_PUBLIC_READ_DATASOURCE_URL`, `_USERNAME`, `_PASSWORD` | Direct `sharing_public_read_role` |
| Admission (`persistence`, `ONECALL_SHARING_ADMISSION_DATASOURCE_ENABLED=true`) | `ONECALL_SHARING_ADMISSION_DATASOURCE_URL`, `_USERNAME`, `_PASSWORD` | Direct `sharing_admission_role` |
| Evidence media read (`persistence`, `ONECALL_EVIDENCE_MEDIA_READ_DATASOURCE_ENABLED=true`) | `ONECALL_EVIDENCE_MEDIA_READ_DATASOURCE_URL`, `_USERNAME`, `_PASSWORD` | Direct `evidence_media_reader_role` |

The `_USERNAME` and `_PASSWORD` suffixes in the last three rows extend that row's full `_URL` prefix. Direct usernames are fixed. Use actual Spring environment binding; do not invent dashed-name aliases. No pool may fall back to another boundary's credentials. The evidence projection reader uses the command's same transaction/connection, not a seventh datasource. Default application startup remains database-free.

All four approved edges require `ADMIN FALSE, INHERIT FALSE, SET TRUE`. No nested/reversed/duplicate-grantor/additional/inbound-login edge is accepted. In particular, do not grant `evidence_role` to `sharing_command_role`: the membership belongs to LW. Direct logins have no memberships in either direction. Session-wide SET ROLE to the same approved target is a PostgreSQL capability; the application deliberately uses SET LOCAL ROLE. Own-role/RESET/NONE restoration is allowed.

The former customer/evidence write/routine and broad evidence capabilities are superseded by V014's restrictions with the exact PA27 V015 read delta in the current-boundary table. LW retains the needed evidence assumption but not its historical writes or routines. Read-only transactions are not the authorization proof; exact database ACLs are. PA25 still does not repair object ACLs. The evidence media reader has no runtime current-user assertion; its fixed username, qualified pool and ACL boundary are distinct proofs.

## Preconditions and execution order

1. Platform/Database records the intended cluster/database and authorized administrator privately; verifies PostgreSQL major 16 and actual current/session superuser authority; approves protected, sanitized client/server/audit logging and an exclusive cluster-wide change window. A structurally identical wrong cluster cannot be identified by this script: independently verify service resolution.
2. The migration owner runs/validates V001 → V015 using the approved external Flyway mechanism. Require exactly fifteen successful SQL history entries, exact scripts/checksums and named module ownership. Preserve migration-era provenance for the three direct logins: V011/V012/V013 may encounter existing names during migration, so custody of the original migration process/evidence remains necessary. PA25 does not retrospectively attest their creation and does not rewrite or replay those migrations after password handoff.
3. Platform/Security approves absent LQ/LC/LW names matching `[a-z_][a-z0-9_]{0,62}`. They must be distinct and cannot be managed/system/administrator names. Provisioner runs initial `apply`, or `check` for an existing provisioned deployment. An existing compatible but unmarked name is a collision, never an adoption candidate.
4. Security generates six independent credentials and distributes them using the existing private mechanism. Use an approved non-logged process such as controlled interactive `psql \password`, with server/audit/history handling separately approved. Never put passwords/verifiers in `-v`, a URI, command-line ALTER PASSWORD, shell trace, repository `.pgpass`, report or CI artifact. The script accepts only the four nonsecret variables below; it neither reads nor changes login password verifiers.
5. Provisioner reruns `check`. Platform/Database/Security then independently prove each actual runtime login's TCP authentication, TLS/peer verification, `pg_hba` policy, current/session identities, role-switch boundary and actual application operation. Container-local fixture trust is not production authentication evidence. Production checks must exclude trust/other password-bypass paths as required by approved policy.
6. Operations records sanitized evidence and obtains the external deployment/security decisions. Synthetic success alone does not authorize deployment or establish production readiness.

Six logins are LOGIN/NOINHERIT, non-owner, NOSUPERUSER/NOCREATEDB/NOCREATEROLE/NOREPLICATION/NOBYPASSRLS, connection limit -1, no role/database-role settings or direct database grants. Validity is NULL except the frozen evidence reader's infinity. The four effective service roles remain NOLOGIN; sharing/customer/evidence retain INHERIT while command retains NOINHERIT, with NULL passwords. There is no automatic attribute demotion, expiry normalization, settings reset, ownership transfer or object ACL repair.

## Nonsecret invocation

Run from repository root with an externally approved service/authentication profile. All shell values here are externally supplied nonsecret profile/identifier names. No real values or secret-bearing example file belongs in Git.

```sh
PGSERVICE="$PA25_ADMIN_SERVICE" psql -X -w -v ON_ERROR_STOP=1 \
  -v mode=apply -v sharing_login="$PA25_SHARING_LOGIN" \
  -v customer_login="$PA25_CUSTOMER_LOGIN" -v command_login="$PA25_COMMAND_LOGIN" \
  -f backend/ops/postgresql/pa25-runtime-identities.sql

PGSERVICE="$PA25_ADMIN_SERVICE" psql -X -w -v ON_ERROR_STOP=1 \
  -v mode=check -v sharing_login="$PA25_SHARING_LOGIN" \
  -v customer_login="$PA25_CUSTOMER_LOGIN" -v command_login="$PA25_COMMAND_LOGIN" \
  -f backend/ops/postgresql/pa25-runtime-identities.sql
```

`-X` suppresses local startup commands; `-w` prevents unexpected password prompting. Retain only the exit status and fixed sanitized marker. Success is exactly `PA25_APPLY_OK logins=6 effective_roles=7 memberships=4` or `PA25_CHECK_OK logins=6 effective_roles=7 memberships=4`, after COMMIT. Failure exits nonzero with a fixed `PA25_*_REJECTED` category; provenance failures use `PA25_PROVENANCE_REJECTED`. Do not retain raw connection/authentication diagnostics or catalog rows. Client connection failures can occur before the script takes control: the external launcher/operator must sanitize them too.

## Creation-only provenance and replay

Each newly created external login receives exactly one shared role comment, in the same explicit transaction as creation and membership grants:

```text
onecall:pa25:v1:db=<database_oid>:role=<role_oid>:slot=<slot>:name=<login_name>
```

There is no whitespace/newline. Decimal OIDs have no leading zero. Slots are `sharing_query`, `customer_context`, `sharing_command`, respectively. The script constructs the marker from the current database/role catalogs and chosen validated name. All existing external markers are checked byte-for-byte using UTF-8 bytea equality, independently of collation, before any DDL, and checked again after reconciliation.

`apply` creates only absent external roles, immediately comments only those newly created roles, reaffirms already-compatible marked login flags and repairs only absent approved edges. It preserves existing marker bytes, role OIDs, compatible edge grantors, password verifiers, validity, settings and object ACLs. `check` never changes persistent state. Both modes validate history, safe attributes, ownership, all touching memberships, shared dependencies, explicit/effective ACLs, PUBLIC/current-database/default ACLs and the exact 261-tuple current seven-role privilege set. Locking and transaction-local GUCs stay inside the same explicit transaction. All guarded changes roll back together on rejection.

Unmarked, missing, empty, malformed, wrong-version, copied, renamed or OID-mismatched markers reject. Copying a marker between slots, roles or databases is invalid. Restore/drop-recreate changes to OIDs require external disposition. PA25 never adopts an existing name, regenerates/restamps a lost comment, accepts an operator-provided marker, or adds comments to direct-login/NOLOGIN migration roles. Protect comment-writing authority accordingly.

## Stop, recovery and rotation handoff

On any incompatibility stop rollout, retain only sanitized category/version/count evidence, and escalate to Platform/Database/Security. Do not retry with disabled guards, shared application superuser credentials or a guessed old name. A provenance rejection is not permission to manually stamp a colliding role. The script has no adoption/override/force/revoke/drop/rename mode and no destructive rollback.

Investigation and any authorized remediation occur through a separate protected external change process. Do not transfer ownership, alter object grants, delete settings, replay old migrations, drop old logins or terminate sessions as an implicit PA25 recovery action. Current-database PUBLIC CONNECT is preserved, while CREATE/TEMP and unapproved settings are rejected. Other-database/shared dependencies and strict cluster policy conflicts need explicit disposition. The script does not certify all cluster PUBLIC reachability or client connection options.

Security owns external password/credential rotation and expiry decisions; Operations owns distribution, rollback window and rolling pool drain/restart. Existing authenticated pooled sessions survive password changes. Prove new-password success, old-password denial on new connections, required TLS/authentication, pool recycling and the unchanged graph using separately approved evidence. Script rollback does not roll back external credential rotation. No rotation interval, secret manager, certificate, `pg_hba` rule or topology is invented here.

## Acceptance evidence checklist

| Evidence | Owner | Live status |
| --- | --- | --- |
| Approved intended cluster/database, exact PG16 patch/image/provider and actual superuser principal | Platform/Database | NOT EXECUTED |
| Exclusive cluster-wide administration and protected comment/catalog writers/audit | Platform/Database/Security | NOT EXECUTED |
| V001–V015 validate/checksums/history and frozen direct-login migration custody | Database | NOT EXECUTED |
| Private LQ/LC/LW mapping and six independent credential-version/distribution records | Platform/Security | NOT EXECUTED |
| Sanitized initial apply, post-handoff check and replay/no-drift evidence | Database/Operations | NOT EXECUTED |
| Six real TCP/TLS/password-authentication and wrong-password-denial proofs | Platform/Database/Security | NOT EXECUTED |
| Role/ACL/read-only/writable application probes and pool restoration | Backend/Operations | NOT EXECUTED |
| Rotation, old-password denial, session drain, recovery/rollback window | Security/Operations | NOT EXECUTED |
| Production deployment/security acceptance and residual-risk ownership | Platform/Database/Security/Operations | NOT EXECUTED |

The checked-in test class has twenty ordinary methods, each with a fresh migrated `postgres:16` fixture and synthetic UUID credentials; the image tag is inherited and unpinned. Actual image digest/patch and XML results belong in execution evidence, not inferred from the tag. The full current expected inventory is 40/341 Surefire plus 17/272 Failsafe = 57/613, annotation scan 614 and seventeen Failsafe includes. These are acceptance requirements, not claims that tests or live checks have passed.

**Live acceptance NOT PERFORMED / production readiness NOT CLAIMED.**
