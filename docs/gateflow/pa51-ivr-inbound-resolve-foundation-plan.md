# PA51 IVR inbound resolve foundation — plan

Status: **BLOCKED**. Plan gate only; no implementation is authorized by this artifact.

- Date: 2026-12-14.
- Runtime/provider: Codex CLI / GPT; task `pa51-inbound-resolve-plan-gpt-20261214-01`.
- Work unit: `PA51-ivr-inbound-resolve-foundation`.
- Starting commit: `e22b454876a3c57387add90509007cd1182e0da7`.
- Merged-main parent: `344ab786a93239f0018275dacfc715207c051362`.
- Binding contract: `docs/gateflow/project-execution-control.md`, “PA51 IVR inbound resolve foundation - goal confirmed”, lines 37–130. Historical PA50 instructions do not authorize PA51 changes.
- Sole plan-gate write: this file. The implementation paths below are a conditional, finite proposal for plan review, not permission to start coding while blocked.

## 1. Binding goal and alignment

Implement only `POST /api/v1/ivr/inbound/resolve` / `resolveIvrInbound`: authenticated IVR facts establish/reuse the inbound session and current call, the shared ordered predicates choose one of the seven existing actions, and one immutable typed `IvrDecision` is committed. A task dial additionally commits a database-time conditional claim, reciprocal current-call link and exactly one usage reservation, in the same V005/V006 local transaction. Identical semantic retries return the first decision without renewal or redial permission; changed identity conflicts before effects.

Motivation: PA50 supplies customer task creation/read/cancellation but no production inbound resolve. IVR must not implement account, task, permission or entitlement policy, infer the latest callee, or turn a stale task into an authorization. The current schema supplies task/session/call/decision/reservation objects, not the application transaction.

Success is the confirmed goal's complete set: fail-closed injectable IVR trust; replay before all mutations; server-derived caller/access/node and stable subject identity without fake accounts; seven ordered actions; atomic claim/link/reservation/freeze; category-2 savepoint rollback versus category-3 whole rollback; encrypted-only internal full callee; unchanged TTL/cutoff and no second task/reservation; unit/web/module/PostgreSQL16/OpenAPI/JAR/firewall/inventory evidence without weaker gates. Section 2 identifies one required case that cannot currently satisfy that set.

Non-goals: activation confirmation or accepted consent writes, first-trial issuance, direct DTMF authorization, other IVR operations, events/legs/recordings, settlement/reconciliation, scheduler, telephony/bridge/media operations, customer login/merge, enterprise claim, generic workflow/idempotency/security frameworks, production provisioning. No migrations, schema or ACL changes; V001–V023 are immutable. No new allocation policy, cap, authorization duration, security algorithm, certificate, signature encoding, nonce store or replay window.

| Decision / validation | Binding reason; bounded implementation consequence |
| --- | --- |
| Dedicated IVR filter and injected verified-facts provider | Enforces the confirmed trusted-IVR boundary; no customer/employee bearer fallback or home-grown verifier. |
| IVR-owned transaction plus two owner collaborators | Implements existing docs14 services, not a second architecture or foreign-table DML grants. |
| Immutable call/purpose fingerprint and encrypted frozen result | Supplies first-result replay before cleanup; no platform idempotency scope or mutable replay policy. |
| Database-time task claim, same-task reservation and savepoint | Directly proves the confirmed atomicity/no-switch/no-renewal success signals. |
| Existing selector contract and unavailable provider results | No product allocation/default-duration invention; typed no-dial when approved inputs are absent. |
| One complete behavioral implementation slice | Avoids independently shipping a claim without its reservation/freeze or a partial resolve endpoint. |
| Exact method inventories, real PostgreSQL, packaged JAR and existing firewall | Required evidence, not new production capability or unrelated test repair. |
| BLOCKED instead of sentinel caller or migration | Obeys the immutable-schema and server-derived-identity boundaries. |

## 2. Blocking capability gap — B1

The authenticated **missing canonical caller** case cannot be durably frozen as specified without fabricating a caller or changing the contract/schema:

1. docs13 §6.3 requires missing/untrusted/invalid caller → normal `REJECT`; docs14 §9.13 step 1 specifies `REJECT` / `CALLER_UNTRUSTED`. The canonical operation says normal domain outcomes are `200 IvrDecision`; docs14 §10.14 and §10.15 require an immutable decision with its call parent, rather than a transient fabricated response.
2. V005 `ivr.inbound_session` deliberately permits absent caller fields when `trusted_caller = FALSE` (lines 93–120).
3. V005 `ivr.call_record` instead requires `caller_ciphertext`, `caller_number_hmac` and `caller_masked` **NOT NULL** (lines 153–186); the ciphertext and HMAC also have structural CHECKs. A terminal `REJECTED` call is not exempt.
4. V005 `fk_ivr_decision_call` (near the end of V005) is an immediate FK from every decision's `call_id` to `call_record.call_id`. `ivr_decision.session_id` is also mandatory with an immediate session FK. A callerless session alone cannot parent a frozen decision. V006–V023 do not relax these requirements.
5. An authenticated observation with no canonical caller has no server-derived canonical-number HMAC or encrypted/masked canonical number. Hashing an empty value, callId, node, random UUID or an invented phone would be a synthetic caller identity, not the confirmed identity contract. Reusing an unrelated call or allowing a decision without its FK parent is equally invalid.

Missing **verification capability**, invalid IVR credentials and an authenticated **callerless line observation** are different cases. The former can fail closed at the trust boundary; silently relabeling the latter 400/401/503, returning an unfrozen 200, or dropping that acceptance case would change the frozen normal outcome rather than solve B1. A verified, syntactically valid but explicitly untrusted observed number can be encrypted/HMAC-indexed for a rejection without authorizing it; that does not solve absence of a number.

**Required disposition:** Controller + IVR/API/Data/Security owners must return to the user with this exact mismatch for renewed scope/contract confirmation. This plan chooses neither a new rejection representation nor a migration. No migration name, DDL, ACL amendment or sentinel scheme is proposed. B1 blocks the whole work unit, not just a later slice. Sections 3–10 record the supported-path implementation contract and validation preparation; they are not a claim that the missing-caller branch is code-generation-ready. Do not start implementation or count B1 as deferred/accepted residual work.

## 3. Direct evidence and reusable seams

Paths here are repository-relative. References name current source, not a hypothetical prior implementation.

| Evidence | Reuse / consequence |
| --- | --- |
| `docs/12-technology-stack-and-system-architecture.md` §§3, 6, 8–10, 14 | Modular monolith, explicit SQL, one local transaction, owner interfaces, no PostgreSQL lock across external I/O. |
| `docs/13-ivr-call-task-and-inbound-design.md` §§3–6 | Trusted actual caller, encrypted numbers/HMAC lookup, single task, seven actions, automatic task dial and no IVR-side composition. Its illustrative older request fields are not the current wire DTO. |
| `docs/14-production-data-model-and-flyway-schema-spec.md` §9.0.1, §9.13, §10.13–10.18, §10.20 | Exact global order, published find/create/reserve services, two rollback classes, typed payload and fingerprint. |
| `docs/15-production-openapi-surface-spec.md` §§3, 6, 9; `api/openapi/onecall-v1.openapi.yaml:3087` and components `IvrInboundResolveRequest`, `IvrDecision`, `Problem`, `ProblemCode`, `FieldProblem` | Exact operation, request/response closure, shared headers/security/Problems, no account/payment/evidence projection. |
| `backend/src/main/resources/db/migration/V005__ivr_task_session_call.sql` | Live caller/task uniqueness, call/task/decision guards, immediate parents, append-only decision, exact IVR UPDATE grants. |
| `backend/src/main/resources/db/migration/V006__trial_entitlement_issuance_reservation_usage.sql` | `uq_usage_reservation_call`, owned balance/reservation writes and eligible grant projection. No reserve SQL function exists or is needed. |
| `backend/src/main/resources/db/migration/V003__subject_number_and_claim.sql` | Unowned `IVR` subject, `UNVERIFIED` real-name state, active binding uniqueness and owned INSERT grants. |
| `backend/src/main/resources/db/migration/V007__activation_and_consent.sql:217` | IVR exact activation/consent SELECT columns. Initial resolve neither locks nor writes activation. |
| V001–V023, especially V014 and V023 | Existing functions/ACLs and task cancellation identity stay immutable. There is no `INBOUND_RESOLVE` platform-idempotency scope. |
| `backend/src/main/java/com/onecall/core/ivr/internal/customeroutboundtask/DefaultCustomerOutboundCallTaskService.java` and `JooqOutboundCallTaskRepository.java` | Existing IVR caller/number/subject/access ordering, exact role-catalog admission, witness, short transaction, conditional updates and bounded post-rollback reconciliation. Reuse conventions, not this customer's create/replay semantics. |
| `backend/src/main/java/com/onecall/core/ivr/internal/customeroutboundtask/OutboundTaskPhoneCipher.java` and `OutboundCallTaskSemantics.java` | Existing PHONE_NUMBER/D06 opaque provider, envelope validation, normalization/masking and canonical sorted JSON/hash helpers. Open PA50 ciphertext with that provider; do not introduce a second incompatible callee cipher. |
| `backend/src/main/java/com/onecall/core/subject_number/internal/outboundtaskdisplay/DefaultOutboundTaskBindingDisplay.java` and its configuration | Owner-local same-connection `MANDATORY` collaborator, PID/login/txid witness and literal role restoration. This read-only display port cannot create an IVR subject; add the already-specified find/create owner port. |
| `backend/src/main/java/com/onecall/core/entitlement_metering/internal/activation/DefaultActivationTrialService.java` | Same-transaction entitlement-role handoff pattern. Do not call trial issuance or broaden that activation-specific interface. Add the already-specified reservation owner port. |
| `backend/src/main/java/com/onecall/core/activation_consent/internal/outboundtasklock/DefaultOutboundTaskActivationLock.java` | Lock-only owner pattern already exists, but initial resolve must use non-locking activation reads under subject advisory; this collaborator is not invoked. |
| `backend/src/main/java/com/onecall/core/customer_iam/internal/web/CustomerBoundaryFilter.java`, `CustomerOutboundCallTasksController.java`, `CustomerOutboundCallTaskJsonBinder.java`, `CustomerProblemWriter.java` | Existing web route admission, authenticate-before-bind, closed strict JSON and sanitized Problem conventions. The customer filter currently covers `/*`; it must narrowly delegate the IVR route instead of rejecting it. |
| PA50 `CustomerOutboundCallTaskFixture`, concurrency/cancellation ITs, configuration/web/semantics/repository/boundary tests | PostgreSQL16 disposable LOGIN, production bean wiring, genuine crypto test adapters, barriers/lock waits, fault injection, restart replay and exact assertions. No sleeps as proof of serialization. |
| `backend/pom.xml`, `.github/workflows/ci.yml`, `.github/scripts/ci_validation.py`, `.github/scripts/test_ci_validation.py` | Explicit Failsafe enrollment, exact source=CI=POM=XML inventories, default/web JAR smokes and production dependency firewall. |
| `docs/gateflow/pa50-customer-outbound-call-task-foundation-s3-implementation.md` and `pa50-customer-outbound-call-task-foundation-final-closeout.md` in the same directory | Baseline evidence: unit 159/1424, integration 61/904; known unrelated protocol/acceptance frozen-input failures must not be hidden or fixed here. |

Source inspection finds no existing production resolve controller/service/repository. Current production inventory is 393 Java files + 26 resources = 419; test Java inventory is 276. Existing owner seams, not a new orchestration platform, are sufficient for trusted canonical-caller paths. That finding does not negate B1.

## 4. HTTP, trusted input, replay and privacy

### 4.1 Exact operation and trust boundary

- Admit only raw exact `POST /api/v1/ivr/inbound/resolve`, without query parameters or path aliases; reject encoded separators, semicolon/trailing-slash/suffix aliases and other methods as unadmitted routes. Never auto-redirect/replay POST. Other IVR operations remain absent. Unadmitted route 404 is not a new resolve domain Problem.
- Canonical security is conjunctive `ivrMtls` + `ivrSignature`; signature header is `X-ONECALL-SIGNATURE`. Required timestamp/nonce headers are `X-ONECALL-TIMESTAMP` (1–64 characters) and `X-ONECALL-NONCE` (1–128). Validate single-valued header bounds; do not interpret a nonce format or select a time window.
- A single injectable `IvrInboundProviders.TrustedIngressVerifier` consumes the actual transport/security context and exact request envelope and returns typed verified facts or a bounded denial/unavailable result. It attests service identity, node/entry identity, actual-line caller observation, canonical access number, protocol/body binding and completed deployment-required transport replay verification. No application header/body field, servlet principal from another audience, forwarded header or client certificate attribute alone constructs these facts.
- The application seam does not implement mTLS termination, signature algorithms/serialization, certificate issuance, credential lookup, clock policy or nonce persistence. Missing/ambiguous verifier, failed provider capability or absent required verified facts cannot allow a decision. A declared authenticated callerless observation is B1, not a made-up successful verifier result with a fake caller.
- Resolve `callId`, `protocolVersion`, optional `promptVersion` from authenticated body; `purpose` must be the literal `INBOUND_RESOLVE` but the endpoint sets the internal purpose. Protocol version is **client supplied and authenticated**, never silently server-defaulted. Caller, access number, node, entry mode, service audit UUID, subject, binding, owner/workspace and reservation inputs are server-derived. No customer authentication is required on the no-task path.
- Web profile registers the IVR filter ahead of the catch-all customer filter, with REQUEST and scoped ERROR handling for both default and configured error path. Customer filter delegates only the exact admitted IVR request and its narrowly identified error dispatch. No generic `/api/v1/*` bypass, trust marker from a request header, or change to other audiences.

Trust/validation precedence: exact route → IVR verification → closed body/header validation → immutable identity/replay/conflict → fresh predicates/effects. Missing/invalid service authentication is 401 `UNAUTHENTICATED`; verified service with forbidden node/line scope is 403 `FORBIDDEN`; unavailable/ambiguous verifier or required crypto/HMAC infrastructure is 503 `SERVICE_UNAVAILABLE`. None writes business state. Authentication failures do not expose JSON parsing/identity results.

### 4.2 Binder, DTO and Problems

Request is an object with required string `callId` (1–128), `purpose` (constant), `protocolVersion` (1–32); optional non-null string `promptVersion` (1–64). Use strict UTF-8, strict duplicate-key detection and no trailing tokens, scalar coercion, null substitutes or unknown keys. Reject empty/blank/NUL/unpaired-surrogate opaque values; preserve significant code points without normalization/case folding. Read at most 8193 bytes for an 8192-byte bounded request; the verifier must attest the actual complete envelope, not authenticate a truncated substitute. Do not log request content.

Malformed JSON/UTF-8/object shape, duplicates, unknown fields, wrong token types/nulls and oversized bodies map to 422 `VALIDATION_FAILED`. Structurally correct protocol arguments failing the stated string/constant/header bounds map to 400 `IVR_ARGUMENT_INVALID`. This separates the canonical generic 422 from IVR's named protocol-parameter 400, without making task denials into Problems. Unsupported/unattested protocol capability fails closed, not a default version.

Normal outcomes, including fresh `REJECT`, are 200 `application/json`. Response has exactly the 13 required `IvrDecision` keys (`decisionId`, `callId`, `purpose`, `action`, `callerState`, `taskMatch`, `reasonCode`, `availableRecordingSeconds`, `balanceAsOf`, `reservationId`, `authorizedRecordingSeconds`, `authorizationExpiresAt`, `decisionAt`) plus optional nullable `task`; PA51 omits `authorization`. Use `purpose = INBOUND_RESOLVE`, non-null action, the canonical enums and explicit null reservation fields for no-dial. A task object has exactly `taskId`, `businessType`, `calleeMasked`; only the authenticated internal dial result can additionally carry `calleeNumber` as specified below.

409 `SESSION_IDENTITY_MISMATCH` is only for identity/session/access/fingerprint conflicts that cannot freeze this decision. 429 `RATE_LIMITED` is reserved for an injected upstream rate denial, not a new limiter. Technical dependency/timeout failure maps to sanitized 503; unexpected application defects to default 500 `INTERNAL`. Do not add a Problem code, status, new authentication scheme or direct-authorization result. All Problems use the canonical closed RFC9457 schema with required `type`, `title`, `status`, `code`, `traceId`; no exception/SQL/provider text or raw path/query/body details. All IVR responses carry `Cache-Control: no-store`, `Pragma: no-cache`, `X-Content-Type-Options: nosniff`; no redirect or bearer challenge borrowed from customer/employee security.

### 4.3 Immutable replay and conflict ordering

1. Normalize and HMAC the authenticated canonical caller and canonical access number using the external independent number-index key provider; reject absent/invalid results before reading an authorization. Masks never establish identity. Acquire the caller advisory before any mutation.
2. Look up `(callId, INBOUND_RESOLVE)` first. For an existing decision, non-mutating identity discovery reconstructs the existing session ID and **current active** caller binding/subject. No find/create, expiry housekeeping, account mutation, call creation, reservation or task lookup for a replacement is allowed on replay.
3. Compare immutable session/call/node/protocol/entry identity and exactly the docs14 §10.17 fingerprint fields: `purpose`, `protocolVersion`, `callId`, `sessionId`, `callerNumberHmac`, `accessNumberHmac`, nullable `subjectId`, nullable `callerBindingId`, `entryMode`, `nodeId`. Canonical sorted-key UTF-8 JSON with explicit nulls → lowercase SHA-256. A changed caller or same-mask/different access number, missing/revoked/replaced binding, changed subject/session/protocol/node/entry, or incompatible existing call/session is 409 before disclosing the first payload or performing effects.
4. Exclude timestamps, transport nonce/signature, request IDs, task/balance/status/results, decision UUID and mutable policy. `promptVersion` is not an invented fingerprint field: on first creation freeze the effective server-approved prompt in the session; an explicit incompatible retry prompt conflicts with that immutable session field, while omitted replay uses the stored prompt, not today's default. A request prompt never selects the current consent policy.
5. Exact identity/fingerprint returns the same committed decision ID, action, encrypted-payload content, balance snapshot, units and cutoff. Do not re-evaluate activation/entitlement, expire a task, refresh TTL, select another task, append audit/Outbox or call a provider to initiate a dial. Current identity discovery is necessary to detect rebinding, not a rerun of mutable policy.
6. Store binding/entry identity metadata needed for replay inside the encrypted internal decision document, alongside the typed result; do not add response-schema keys or a column. **Never persist or emit `accessNumberHmac`, including inside ciphertext**: recompute it transiently and persist only the resulting fingerprint. Replay compares that fingerprint plus immutable/current identity.
7. First-write uniqueness races roll back the entire loser before one bounded fresh attempt/identity reread. Never continue a failed PostgreSQL transaction, turn a different identity into a task conflict, or disclose the winner to a mismatching caller. For an uncertain commit, perform at most one no-write reconciliation of this exact identity; do not automatically resend mutations. An inconclusive reconciliation returns 503, not a second claim.

### 4.4 Ciphertext, masking and redaction

Reuse PA50's number normalization/mask and PHONE_NUMBER/D06 cipher contract for caller storage and opening task ciphertext. A separate narrow opaque decision-payload cipher port provides the existing IVR-decision/D08 envelope, positive key version and decrypt/verify operation. Do not extend PHONE_NUMBER purpose to mean decision JSON, choose a production cipher algorithm, or implement key management here. Number HMAC provider must use the existing independent canonical-number index domain so PA50 binding/task HMACs match; no unkeyed phone hash or request-selected key.

Seal and open-check envelopes with typed unavailable results and explicit purpose/data classification; validate round trip, decoded bounds and canonical structure; clear temporary byte arrays on all paths. Sensitive records/providers/commands have redacted `toString`; no automatic DTO/request/SQL-parameter logging.

The internal encrypted decision document contains identity metadata and the canonical typed result; its redacted result projection must exactly equal `response_snapshot`, and `response_sha256` hashes that canonical redacted snapshot. Replay opens the **stored** payload and verifies projection/hash/identity/row metadata; failure is 503 with no replacement decision. Full callee occurs only at `decision.task.calleeNumber` inside the stored encrypted internal document for `DIAL_TASK_CALLEE`; it never exists in non-dial payloads. Do not copy it into call/audit/Outbox/diagnostic JSON. The task already retains only its encrypted callee/mask; call creation uses nullable callee fields rather than an extra plaintext store.

For transport, follow the frozen OpenAPI: only the authenticated internal IVR response projects the decrypted dial task field. This is the explicitly redacted/internal-payload exception, not an ordinary/general response or an added ciphertext field on the wire. No ordinary DTO, read endpoint, response snapshot, audit, Outbox or log can expose full callee, ciphertext, HMAC, credentials or other-owner task details. No customer/operations endpoint is added to decrypt it. SQL logging stays disabled; production key/provider delivery remains external.

## 5. One local transaction and exact sequencing

### 5.1 Runtime and ownership

Use the existing explicit `persistence` opt-in convention with `onecall.ivr-inbound.enabled=true` and `onecall.ivr-inbound.datasource.url`, `.username`, `.password`; default non-web startup creates no pool. One qualified `ivrInboundDataSource`, transaction manager, write `TransactionTemplate` and transaction-aware prepared-statement jOOQ context. Match PA50: READ COMMITTED, REQUIRES_NEW outer transaction, rollback-on-commit-failure, 5-second transaction, pool maximum 2/minimum 0/connection timeout 2000 ms; per-transaction statement 2000 ms, lock 250 ms, idle-in-transaction 5000 ms. No second pool for a collaborator.

Admit only an externally supplied separately scoped NOINHERIT LOGIN whose SET-reachable runtime-role set is exactly `ivr_role`, `subject_number_role`, `entitlement_metering_role`, with no admin option, elevated attributes, object ownership or direct object ACL. This is an external deployment prerequisite, not a requested grant/provisioning change. PA50's three-role LOGIN includes activation instead of entitlement and is **not** a fallback; the Operations context is not a fallback. Validate catalog identity at startup and each transaction. If no such credential is available, remain disabled/fail closed. Do not alter PA25's four supplied identity slots or the immutable provisioning script.

IVR performs only IVR-owned DML. `subject_number::ivr-subject-identity` implements docs14 `find_or_create_ivr_subject`; `entitlement_metering::ivr-call-usage-reservation` implements `reserve_call_usage` plus a non-mutating routing preview using the same selector. Both run `MANDATORY` on the same connection/transaction, with literal owner-role handoff and finally restore `ivr_role`. Verify actual bound connection, session_user, current_user, PID and txid against the IVR witness before/after; rollback-only on restoration failure. Return expected denial as typed data, **not an exception crossing a MANDATORY proxy and marking the outer transaction rollback-only**. SQL/runtime errors propagate and force category 3. No collaborator commits, uses REQUIRES_NEW, opens a connection, performs network I/O or changes runtime grants.

### 5.2 Total lock order

Use `pg_advisory_xact_lock(hashtextextended(?, 0))`, bound namespace text. Consume docs14 §9.0.1 (the S2 refinement of the global order), never its earlier S1 task/idempotency placement:

1. `ivr.caller:<canonicalCallerHmac>`.
2. Needed `subject_number.number:<numberHmac>` keys, HMAC ascending.
3. `subject_number.subject:<subjectId>`; multiple discovered subjects UUID-text ascending if required by a bounded identity restart.
4. IVR session row, then current call row. Initial resolve does **not** take an activation row lock; read its exact granted columns under rank 3.
5. Subject-owner non-locking reread.
6. Current binding/risk non-locking rereads under ranks 2/3 (UUID order for multiple rows); no foreign row lock. An OPEN risk is not a blanket dialing ban.
7. Task-backed organization lifecycle advisory, if any.
8. Task-backed membership logical pair advisory `organization_access.membership:<lowercaseOrganizationUuid>:<lowercaseCreatorUuid>`, never membership-row ID.
9. Task-backed account lifecycle advisories for creator/required personal owner, UUID ascending.
10. Skip platform idempotency: this operation has no authorized platform scope.
11. Selected candidate task row (and scoped housekeeping task rows in UUID order).
12. Selected balance row(s) in UUID order, then usage-reservation insert/read/lock. No usage_fact in PA51.
13. Skip employee/admin locks.
14. Approved Outbox append(s).
15. Audit append.

Do not take a rank-11 housekeeping/task lock before missing access/session locks. Discover needed task owner/creator identifiers non-lockingly, acquire earlier keys, then reread. A newly discovered earlier key requires whole rollback and at most one complete restart, never an in-place inversion. Cross-owner organization/member/account access uses lifecycle advisories and exact granted SELECTs, not foreign `FOR UPDATE`/`FOR SHARE`. Task and balance locks are owner-local. No lock spans an external call.

### 5.3 Fresh path, savepoint and claim

1. Finish trust/argument validation; establish the transaction witness and caller lock. Complete section 4.3 replay/conflict checks **before every mutation**. Discover existing session/call and current binding without creating anything. Existing inconsistent terminal/started/current-UNKNOWN state cannot be rewritten into an ACTIVE new call; preserve UNKNOWN. A structurally valid but unresolved current call freezes `REJECT` / `CALL_STATE_UNRESOLVED` when its existing parent identity is valid.
2. Only if no resolve exists: take rank 2, call subject owner before rank 3/4. Reuse exactly one ACTIVE binding, irrespective of later activation/access outcome. With none, create one unowned `source='IVR'`, `real_name_status='UNVERIFIED'` subject and ACTIVE binding using verified observed number type/ciphertext/HMAC/mask and database `verified_at`; no login/account, ownership, real-name, activation, consent, trial or grant. DISABLED is typed `IVR_NUMBER_BINDING_DISABLED` (mapped `REJECT` / `CALLER_BINDING_REVOKED`), not revived; RETIRED history permits a fresh subject/binding. Multiple active bindings fail closed as integrity conflict, not a chosen row. A unique loser rolls back its entire resolve and retries once from the beginning.
3. Acquire subject lifecycle and session/current-call locks in order, reread immutable identity, subject, binding/risk and activation/consent exact projections. Create/reuse the session with server-derived fields and the frozen effective prompt. New sessions are RECEIVED; PA51 never marks CONFIRMED or writes accepted consent. B1 prevents specifying creation for absent canonical callers.
4. Discover candidate identity/access keys, take ranks 7–9 where task-backed, reread current access. Check other ACTIVE/UNKNOWN calls by caller HMAC **or subject**, excluding this callId, before creating an ACTIVE current call (the caller unique index otherwise forbids a competing ACTIVE parent). A competing-call branch creates a terminal REJECTED current call if absent; only a never-started/rejectable own ACTIVE row may be finalized, never an UNKNOWN/started/other call. On fresh suspended/in-progress refusal only, a not-confirmed session may become REJECTED. Preserve an already-CONFIRMED session.
5. At rank 11, lock/reread the bounded candidate(s). Expire only scoped PENDING rows with `expires_at <= clock_timestamp()` and expected revision; terminal timestamp/update timestamp use one materialized database clock sample. Never expire CLAIMED. Replay ran before this housekeeping. Preserve the observed expiry result for the taskMatch; never choose a historical latest task.
6. Evaluate section 6's ordered predicates. All non-terminal actions have an ACTIVE current call established **before** the attempt savepoint with `task_id=NULL`. Caller ciphertext/HMAC/mask, session/subject/node/protocol/access mask are immutable. Its callee columns may remain null. No task field is pre-linked based on an unclaimed candidate. Rejection parents obey step 4, not the ACTIVE-call insertion path.
7. For a dial candidate, hold its task row before the savepoint; establish a savepoint through the outer transaction status on this connection before any tentative claim/link/debit/reservation. No NESTED/independent transaction and no savepoint-based recovery from SQL errors. An earlier routing preview is read-only and uses the same approved selector/input reference as reservation.
8. Inside the tentative branch, with the original selected task only, conditionally UPDATE task to CLAIMED using its ID, expected revision, caller HMAC, subject, binding, frozen owner/workspace/creator, `business_type='EVIDENCE_CALL'`, `status='PENDING'`, null claimed pair and `expires_at > clock_timestamp()`. Set `claimed_call_id=:currentCallId`, `claimed_at=dbTime`, `updated_at=dbTime`, revision +1. Do not modify ttl, expiry, callee or create/cancel identity.
9. Then conditionally UPDATE the already-locked current call's `task_id` from NULL to that task ID using expected revision and correct call/session/subject, incrementing revision. The task UPDATE must precede the call UPDATE: V005's call guard requires the task's `claimed_call_id` already equal this existing call. Check one returned row from each and reciprocal equality. No arbitrary relink, null clearing, non-null task switch or second call. The task FK parent already exists before the task UPDATE.
10. Invoke entitlement owner reserve on the same witness/connection. It rechecks the approved selector, subject/grant validity and unchanged selected balance under its owner-local balance lock; conditional debit followed by unique call reservation insert. Return authoritative reservation ID, units, cutoff, selected balance and snapshot. Do not commit any CLAIMED task without this success.
11. Freeze one decision with non-null reservation/units/cutoff only after the claim, reciprocal link and owner reservation succeed. Seal full task callee only in that dial payload. Insert append-only `ivr_decision` with null source-event columns for INBOUND_RESOLVE; no platform idempotency begin/complete. Append permitted effects, release savepoint and commit. Return only after successful commit.
12. **Category 2:** expected zero-row conditional claim/link, stale task, typed reservation/allocation denial → rollback to the savepoint, clearing claim pair/revision, call's task assignment/revision, debit and reservation; retain pre-savepoint session/call and held pre-savepoint identity/task locks. Perform one bounded reread of the same selected task/current-call state; freeze the corresponding no-dial result. Never switch task/balance, retry a claim inside this attempt, fall through a conflict to ENTER_CALLEE, or retain reservation fields. A later *different call* may use the still-PENDING task within its TTL; this call's frozen refusal never changes.
13. **Category 3:** SQL/constraint/connection/lock/statement timeout, provider/cipher failure, role restoration failure, unexpected runtime error, decision/Outbox/audit write failure or failed commit rolls back the **whole** transaction, including newly created subject/binding/session/call, claim/link/balance/reservation/decision/events/audit. No swallowed SQL exception, rollback-only commit or technical-error no-dial freeze. A named uniqueness race is classified only after whole rollback as in section 4.3; unknown DB errors do not become expected denials.

### 5.4 Balance/reservation and events

The approved authorization-input provider supplies policy code/version, at least one approved positive requestedUnits/perCallCapUnits bound, and a separate approved authorization-expiry window/input; none are taken from the public body. Also supply the current consent tuple and effective prompt through a fail-closed approved configuration seam, not a new policy store. No default seconds, cap, expiry, consent version or allocation ordering is chosen.

Use docs14 §10.18 eligibility at database time: AVAILABLE balance, same-subject RECORDING_SECONDS grant, `valid_from <= t < expires_at`, matching immutable granted units and positive `granted-reserved-consumed`. No summing, trial-first, FIFO, stacking, expiry/UUID tie-break. An explicitly approved SOLE_ELIGIBLE mechanical selector can choose exactly one candidate; absent/unapproved policy, multiple candidates, invalid selected ID or missing authorization bound/cutoff is typed denial. Zero eligible balances is `NO_AVAILABLE_ENTITLEMENT`. Selection preview and locked reserve share the **same selector implementation** in entitlement owner, not two copies.

Freeze availableRecordingSeconds as that one balance's available units at `balanceAsOf` (or zero when no selection). At reservation recheck the selected balance under lock, including immutable grant units, subject/type/validity. `authorizedUnits = min(present approved bounds, availableUnits)` must be positive and representable by the wire integer contract; do not truncate/overflow bigint arithmetic. Balance UPDATE matches expected revision, AVAILABLE, matching grant units and sufficient available units, adds reserved units and revision once. Then insert one HELD usage reservation for the existing call with that balance/subject, units and approved cutoff. `uq_usage_reservation_call` prevents duplication; an existing reservation can be reused only after exact identity/amount/cutoff validation and without a second debit, otherwise typed integrity denial. PA51 does not settle/release/change status or invent a usage_fact.

`authorizationExpiresAt` is the frozen last instant to **start** B-leg, not task TTL or call end. No expired grant selection, task TTL extension, authorization renewal on replay, retry against a different balance or second reservation. The IVR's own durable single-callId B-leg operation remains an external Q28 protocol responsibility; this backend does not claim to implement real redial prevention in the switch.

Use only the existing docs14 §10.17 Outbox registry: successful task dial appends IVR_EVENT / `outbound_task:<task_id>:claimed:<call_id>` / OUTBOUND_CALL_TASK (task UUID) / TASK_CLAIMED, payload exactly `taskId`, `callId`, `subjectId`, `ownerAccountId`, `ownerOrganizationId`, `claimedAt`, `reservationId`, canonical hash, no ciphertext payload. Fresh no-task/denial has no registered task-claim event. Do not invent an INBOUND_RESOLVE event or misuse IVR_CONFIRMATION_DECIDED as accepted confirmation. Append one fresh decision audit through existing `audit.append_fact`: SERVICE plus verified service UUID, action code `IVR_INBOUND_RESOLVE`, object IVR_DECISION plus decision UUID, stable reason, null before snapshot, safe result projection after snapshot, trace ID and no raw transport credentials. Typed allocation denial detail may appear only in the encrypted internal diagnostics and sanitized audit, not the response reason registry. Replay appends nothing. Outbox/audit failure is category 3. No direct platform/audit table DML or privilege is needed.

## 6. Shared ordered predicates — all normal results are 200

The single IVR-owned selector is an ordered decision function used by resolve. No separate task/no-task controller policies. The order is trusted caller → other/current call state → suspension → activation/current consent → current binding/subject identity → task/owner/workspace access and bounded task match → eligible positive entitlement → dial or positively proven no-task entry. Immutable conflict/replay precedes this fresh selector. Identity mismatch that prevents establishing a valid decision remains 409, not a competing task decision.

| First failing/matching predicate | Action / reason | taskMatch / effect |
| --- | --- | --- |
| Authenticated line observation untrusted or invalid | REJECT / CALLER_UNTRUSTED | NONE, no subject/claim/reservation authorization. Absent canonical caller is blocked by B1; do not fabricate its parent. |
| Another ACTIVE or UNKNOWN call for caller/subject, excluding current callId | REJECT_CALL_IN_PROGRESS / CALL_IN_PROGRESS | NONE, terminal/rejectable own current parent only, no claim/reservation. |
| Current existing UNKNOWN/started/unresolvable state incompatible with a fresh attempt | REJECT / CALL_STATE_UNRESOLVED | NONE, preserve current UNKNOWN and all other calls; no claim/reservation. |
| Subject activation SUSPENDED | REJECT_SUSPENDED / ACTIVATION_SUSPENDED | NONE, no claim/reservation; no accepted activation write. |
| No ACTIVE activation | GUIDE_ACTIVATION / ACTIVATION_REQUIRED | NONE, no claim/reservation, no fake account. |
| ACTIVE but no matching current accepted SERVICE_ACTIVATION consent tuple | GUIDE_ACTIVATION / CONSENT_REQUIRED | NONE, no accepted consent/claim/reservation. |
| Stable binding disabled/revoked or candidate no longer belongs to the current binding | REJECT / CALLER_BINDING_REVOKED | REJECTED, no task details from another identity. Changed identity on replay is instead 409. |
| Subject/task binding or frozen owner/creator mismatch | REJECT / TASK_ACCESS_REVOKED | REJECTED; no foreign task projection, no claim/reservation. |
| Task organization not ACTIVE | REJECT / ORGANIZATION_INACTIVE | REJECTED, no foreign task projection. |
| Task organization membership not current ACTIVE with recognized role | REJECT / WORKSPACE_ACCESS_REVOKED | REJECTED, no claim/reservation. |
| Task creator/personal owner account not ACTIVE | REJECT / ACCOUNT_DISABLED | REJECTED, no claim/reservation. |
| More than one bounded live task or contradictory task/current-call link | REJECT / TASK_CONFLICT | CONFLICT, no candidate selection/claim/reservation. |
| Existing claimed candidate cannot be the exact already-frozen replay | REJECT / TASK_UNAVAILABLE | REJECTED, never steal or switch; no ENTER_CALLEE fallback. |
| Selector has zero eligible recording entitlement | GUIDE_PURCHASE / NO_AVAILABLE_ENTITLEMENT | NONE or the already-established safe EXPIRED/REJECTED match; reservation fields null. |
| Missing/unapproved/ambiguous allocation/authorization input, integrity mismatch or stale selected balance | REJECT / DATA_INTEGRITY | REJECTED if a safe task was evaluated, otherwise NONE; typed internal denial only, no claim/reservation. |
| One matching PENDING task, valid access/consent, positive eligible balance, post-lock deadline and claim/link/reserve all succeed | DIAL_TASK_CALLEE / TASK_CLAIMED | CLAIMED, safe task fields and committed reservation/seconds/cutoff, encrypted internal full task callee. |
| No PENDING/CLAIMED candidate after positive scoped check; eligible positive balance | ENTER_CALLEE / NO_VALID_TASK, or TASK_EXPIRED if this fresh attempt expired its sole scoped pending task | NONE or EXPIRED respectively, no reservation; no direct authorization yet. |
| Same selected task expires before claim | ENTER_CALLEE / TASK_EXPIRED only after bounded reread proves no remaining live task and the positive-entitlement no-task predicates; otherwise REJECT / TASK_UNAVAILABLE or TASK_CONFLICT as applicable | EXPIRED or REJECTED/CONFLICT; rollback tentative effects first, no replacement task selection. |
| Same selected task cancelled/replaced or loses conditional claim/link | REJECT / TASK_UNAVAILABLE (contradictory link → TASK_CONFLICT) | REJECTED/CONFLICT, category-2 rollback and one reread; no latest-callee/direct fallback. |

Caller state: SUSPENDED for suspended activation; ACTIVE for active activation even if the caller is unowned/unregistered with the platform; INACTIVE for a known owned caller without active activation; UNREGISTERED for an unowned/no-established-customer caller without active activation. It never asserts real-name/login. Every result supplies non-negative availableRecordingSeconds and a database balanceAsOf; no selected balance means zero, not null. A positive routing number never overrides a no-dial action. No-dial always has three explicit null reservation fields; task object is null unless a safe, same-identity candidate was actually evaluated. No denied foreign-owner task ID/businessType/mask is exposed.

## 7. Exact conditional implementation allowlist

All paths below are exact, repository-relative; **no wildcard authoring permission**. No paths in this section are authored during this plan gate. Any additional required path or B1 resolution must return to Controller/plan review; do not silently widen this list.

### 7.1 New production files (26)

| Path | Exact responsibility |
| --- | --- |
| `backend/src/main/java/com/onecall/core/ivr/internal/inboundresolve/IvrInboundResolveService.java` | Resolve command/result/verified invocation contract, including redacted sensitive record strings. |
| `backend/src/main/java/com/onecall/core/ivr/internal/inboundresolve/IvrInboundResolveException.java` | Only canonical Problem codes and sanitized failure classification. |
| `backend/src/main/java/com/onecall/core/ivr/internal/inboundresolve/IvrInboundProviders.java` | Narrow injectable trusted ingress, number-index HMAC, approved prompt/consent/authorization input and opaque decision-cipher interfaces/typed results; no concrete production adapters. |
| `backend/src/main/java/com/onecall/core/ivr/internal/inboundresolve/IvrInboundResolveSemantics.java` | Exact fingerprint, validation and shared ordered seven-action function; delegate compatible phone normalization/masking to existing IVR helper. |
| `backend/src/main/java/com/onecall/core/ivr/internal/inboundresolve/IvrInboundDecisionCodec.java` | Canonical internal/encrypted versus redacted decision, strict envelope/projection/hash validation and buffer clearing. |
| `backend/src/main/java/com/onecall/core/ivr/internal/inboundresolve/IvrInboundResolveRepository.java` | IVR-owned persistence operations and transaction witness, no cross-owner DML API. |
| `backend/src/main/java/com/onecall/core/ivr/internal/inboundresolve/JooqIvrInboundResolveRepository.java` | Prepared exact-column SQL, catalog checks, advisory/row order, session/call/claim/link/freeze and approved Outbox/audit functions. |
| `backend/src/main/java/com/onecall/core/ivr/internal/inboundresolve/DefaultIvrInboundResolveService.java` | One transaction/replay/owner collaborators/savepoint/categories/reconciliation; no telephony. |
| `backend/src/main/java/com/onecall/core/ivr/internal/inboundresolve/IvrInboundPersistenceProperties.java` | Enabled-pool external credentials and redacted rendering; no credentials/default policy material. |
| `backend/src/main/java/com/onecall/core/ivr/internal/inboundresolve/IvrInboundPersistenceConfiguration.java` | Explicit opt-in single pool/manager/DSL, provider uniqueness and READ COMMITTED/rollback configuration validation. |
| `backend/src/main/java/com/onecall/core/ivr/internal/inboundresolve/IvrInboundUnavailableProviders.java` | Deferred fail-closed defaults only when corresponding providers are absent; never a successful verifier/cipher/policy. |
| `backend/src/main/java/com/onecall/core/ivr/internal/web/IvrInboundResolveController.java` | Exact POST, authenticated invocation, binder, typed internal response and bounded Problems. |
| `backend/src/main/java/com/onecall/core/ivr/internal/web/IvrInboundResolveJsonBinder.java` | Strict closed bounded raw JSON/body argument validation. |
| `backend/src/main/java/com/onecall/core/ivr/internal/web/IvrDecisionDtos.java` | Closed canonical wire projection; explicit nulls and no generalized sensitive serializer. |
| `backend/src/main/java/com/onecall/core/ivr/internal/web/IvrBoundaryFilter.java` | Exact route/method/error admission, verifier invocation, private trusted invocation context, headers and no audience fallback. |
| `backend/src/main/java/com/onecall/core/ivr/internal/web/IvrProblemWriter.java` | Existing Problem-schema shape and safe status/code messages, no exception details. |
| `backend/src/main/java/com/onecall/core/ivr/internal/web/IvrWebConfiguration.java` | Web-only filter/controller support with default and configured ERROR boundary; no default web/DB activation. |
| `backend/src/main/java/com/onecall/core/subject_number/ivrinbound/package-info.java` | Named interface `ivr-subject-identity`. |
| `backend/src/main/java/com/onecall/core/subject_number/ivrinbound/IvrSubjectIdentity.java` | Owner find/create and read-only identity discovery, trusted normalized/cipher/HMAC/mask inputs, witness and typed result. No IVR-internal imports. |
| `backend/src/main/java/com/onecall/core/subject_number/internal/ivrinbound/DefaultIvrSubjectIdentity.java` | MANDATORY owner-role lookup/create under rank 2, disabled/retired/conflict rules and guaranteed role restoration. |
| `backend/src/main/java/com/onecall/core/subject_number/internal/ivrinbound/IvrSubjectIdentityConfiguration.java` | Bind collaborator to qualified inbound pool/DSL/manager, not the subject-claim pool. |
| `backend/src/main/java/com/onecall/core/entitlement_metering/ivrreservation/package-info.java` | Named interface `ivr-call-usage-reservation`. |
| `backend/src/main/java/com/onecall/core/entitlement_metering/ivrreservation/IvrCallUsageReservation.java` | Read-only preview and MANDATORY reserve contracts, approved-input reference, witness and typed denial/success; no IVR-internal imports. |
| `backend/src/main/java/com/onecall/core/entitlement_metering/internal/ivrreservation/IvrBalanceSelection.java` | One §10.18 eligible-balance selector shared by preview/reserve; no invented allocation policy. |
| `backend/src/main/java/com/onecall/core/entitlement_metering/internal/ivrreservation/DefaultIvrCallUsageReservation.java` | Owner-role preview/locked conditional debit/one call reservation, no settlement/issuance/network. |
| `backend/src/main/java/com/onecall/core/entitlement_metering/internal/ivrreservation/IvrCallUsageReservationConfiguration.java` | Same inbound qualified resources/MANDATORY wiring and provider/config validation. |

### 7.2 Existing production files (2)

| Path | Exact permitted modification |
| --- | --- |
| `backend/src/main/java/com/onecall/core/ivr/package-info.java` | Add only `subject_number::ivr-subject-identity` and `entitlement_metering::ivr-call-usage-reservation` named dependencies; preserve every existing dependency and module direction. No new module or cycle; module edge count remains 18. |
| `backend/src/main/java/com/onecall/core/customer_iam/internal/web/CustomerBoundaryFilter.java` | Exact IVR route/error delegation from the catch-all filter; no other admission/auth/body/idempotency behavior change. |

Do not edit PA50 service/repository/cipher, activation lock/activation-trial implementation, any application resource, provider SDK, production provisioning script, migration or OpenAPI. Existing properties/classes are reused by composition, not renamed/moved. Production Java becomes 419; main Java+resources becomes 445.

### 7.3 New tests/support (14)

| Path | Exact modification/test allocation |
| --- | --- |
| `backend/src/test/java/com/onecall/archtests/IvrInboundResolveWebTests.java` | Six exact methods in §8.1. |
| `backend/src/test/java/com/onecall/archtests/IvrInboundResolveConfigurationTests.java` | Six exact methods in §8.1. |
| `backend/src/test/java/com/onecall/archtests/architecture/IvrInboundResolveBoundaryTests.java` | Six exact methods plus exact PA51 path/manifest/method registry and narrow predecessor inverse helpers. |
| `backend/src/test/java/com/onecall/core/ivr/internal/inboundresolve/IvrInboundResolveServiceTests.java` | Six exact methods in §8.1. |
| `backend/src/test/java/com/onecall/core/ivr/internal/inboundresolve/IvrInboundResolveSemanticsTests.java` | Six exact methods in §8.1. |
| `backend/src/test/java/com/onecall/core/ivr/internal/inboundresolve/IvrInboundDecisionCodecTests.java` | Six exact methods in §8.1. |
| `backend/src/test/java/com/onecall/core/ivr/internal/inboundresolve/JooqIvrInboundResolveRepositoryTests.java` | Six exact methods in §8.1. |
| `backend/src/test/java/com/onecall/core/subject_number/internal/ivrinbound/IvrSubjectIdentityTests.java` | Six exact methods in §8.1. |
| `backend/src/test/java/com/onecall/core/entitlement_metering/internal/ivrreservation/IvrCallUsageReservationTests.java` | Six exact methods in §8.1. |
| `backend/src/test/java/com/onecall/archtests/container/IvrInboundResolveIT.java` | Ten exact PostgreSQL16 methods in §8.2, real production wiring. |
| `backend/src/test/java/com/onecall/archtests/container/IvrInboundResolveConcurrencyIT.java` | Ten exact PostgreSQL16 methods in §8.2, separate connections and explicit barriers. |
| `backend/src/test/java/com/onecall/archtests/container/IvrInboundResolveRollbackIT.java` | Ten exact PostgreSQL16 methods in §8.2, production transaction/savepoint/witness and injected faults. |
| `backend/src/test/java/com/onecall/archtests/container/IvrInboundResolveFixture.java` | Reuse existing container base/Flyway/SQL helpers, disposable exact-three-role LOGIN, seeded trust/number/consent/grant/task facts and fault/barrier controls; no test methods or production provisioning. |
| `backend/src/test/java/com/onecall/archtests/support/TrustedIvrTestProviders.java` | Explicit test-only trusted transport, HMAC, compatible number cipher, decision cipher and approved input adapters; no production provider enrollment. |

### 7.4 Existing tests and support/build/docs (10)

| Path | Exact permitted modification |
| --- | --- |
| `backend/src/test/java/com/onecall/archtests/architecture/ModuleBoundaryTests.java` | Only current IVR allowed-named-dependency expectations; preserve frozen module set and adversarial cycle/internal-access tests. |
| `backend/src/test/java/com/onecall/archtests/architecture/CustomerOutboundCallTaskBoundaryTests.java` | Invoke exact PA51 predecessor reconstruction/classification before existing historical PA50 manifest/inverse checks; update only current inventory/count references to §8.3. Preserve original PA50 manifests/hashes, method names, forbidden PA50 writes and tamper probes. Do not make PA51 production paths pretend to be PA50 paths. |
| `backend/src/test/java/com/onecall/archtests/architecture/OperationsTrialPolicyWriteBoundaryTests.java` | Only current Java/test/helper counts; existing historical projection continues through the PA50 helper, with no changed policy/OpenAPI/docs/migration hash. |
| `backend/src/test/java/com/onecall/archtests/architecture/CustomerOrderReadBoundaryTests.java` | Only current source/test/CI inventory arithmetic, preserve historical order-read identities and semantics. |
| `backend/src/test/java/com/onecall/archtests/architecture/CustomerOrderCreationBoundaryTests.java` | Only current source/test/CI inventory arithmetic, preserve historical PA41 identities and order/consent tests. |
| `backend/pom.xml` | Add exactly the three named new IT includes to the existing container-smoke Failsafe set, no dependency/plugin/toolchain/firewall change. |
| `.github/workflows/ci.yml` | Add §8 method identities/current arithmetic; extend existing JAR probes for only resolve; extend class scanning for IVR verifier/cipher/test-provider absence; keep migration/dependency/firewall/historical evidence and fail-closed recovery. |
| `.github/scripts/ci_validation.py` | Current unit/integration inventory constants only, preserve report freshness/completeness/skip and evidence-classification behavior. |
| `.github/scripts/test_ci_validation.py` | Updated current-count expectations and exact intentionally changed workflow-body hash fixtures; retain all adversarial helper tests, add no weaker bypass. |
| `backend/README.md` | One PA51 runtime section: exact route, fail-closed external trust/key/consent/allocation inputs, opt-in properties, separate role-set prerequisite, commands, no production-readiness claim and B1 disposition once user-confirmed. No rewrite of historical material. |

Total conditional implementation list: 26 new production + 2 modified production + 14 new tests/support + 10 modified tests/build/docs = **52 exact paths**. This plan artifact is additional plan-gate output, not a production/support path. Root README, Controller, docs12–17, protocol/security/capacity/acceptance assets, PA25 runbook/script and all migrations are excluded. If historical reconstruction needs another existing test edited, return with the exact path/reason; do not use a blanket “all boundary tests” allowance.

## 8. Exact test contract and inventory

Use ordinary `@Test void` methods matching existing inventory parsers. No conditional/disabled/parameterized/dynamic tests, skip-if-no-Docker or reduced XML set. Multiple assertions/cases inside a listed behavioral method are expected; exact counts are not permission to omit coverage. These are **planned** tests, not executed results. The callerless method cannot be made green under the current contract/schema; B1 must be resolved first without an invented assertion or skip.

### 8.1 Nine unit/web/architecture classes, six methods each (54)

Each row names the exact simple class already mapped to its full path in §7.3; comma-separated names are literal test methods.

| Class | Exact methods / behavior |
| --- | --- |
| IvrInboundResolveWebTests | `admitsOnlyExactResolveRouteAndMethod`, `authenticatesBeforeBindingWithoutAudienceFallback`, `bindsOnlyClosedCanonicalRequestAndHeaders`, `mapsNormalActionsAndOnlyFrozenProblems`, `handlesAuthenticatedCallerlessObservationWithoutFabrication`, `redactsResponsesErrorsAndConfiguredErrorDispatch` |
| IvrInboundResolveConfigurationTests | `keepsDefaultBootstrapNonWebAndPoolFree`, `requiresExplicitPersistenceAndExternalCredentials`, `rejectsMissingAmbiguousAndUnavailableProviders`, `admitsOnlyExactRuntimeRoleClosure`, `rejectsWrongManagerConnectionAndTransactionSettings`, `bindsBothOwnersToOneInboundTransaction` |
| IvrInboundResolveBoundaryTests | `publishesOnlyTwoNarrowOwnerInterfacesWithoutCycle`, `keepsWebFreeOfSqlCryptoAndForeignInternals`, `pinsExactProductionAllowlistAndPredecessorInverse`, `enrollsExactSourceCiPomAndXmlMethods`, `forbidsUnapprovedWritesProvidersAndSensitiveProjections`, `pinsImmutableMigrationsOpenApiAndExistingFirewall` |
| IvrInboundResolveServiceTests | `replaysFrozenDecisionBeforeEveryMutableEffect`, `rejectsChangedIdentityBeforePayloadDisclosure`, `selectsAllSevenActionsInSharedPredicateOrder`, `commitsClaimLinkReservationAndDecisionTogether`, `rollsExpectedDenialToSavepointWithoutTaskSwitch`, `rollsTechnicalFailureAndBoundsCommitReconciliation` |
| IvrInboundResolveSemanticsTests | `fingerprintsExactlyInitialResolveSemanticFields`, `distinguishesSameMaskAccessAndCurrentBindingIdentity`, `validatesProtocolTextWithoutCoercionOrDefaults`, `ordersCallerCallSuspensionConsentAccessAndEntitlement`, `requiresPositiveNoLiveTaskProofForEnterCallee`, `keepsAllNoDialReservationFieldsNull` |
| IvrInboundDecisionCodecTests | `sealsAndVerifiesExactCanonicalFrozenProjection`, `limitsFullCalleeToEncryptedDialTaskPayload`, `rejectsWrongPurposeEnvelopeKeyVersionAndCipherFailure`, `rejectsSnapshotHashRowAndPayloadMismatch`, `replaysStoredPayloadWithoutRenewalOrResealing`, `clearsTemporaryBytesAndRedactsSensitiveStrings` |
| JooqIvrInboundResolveRepositoryTests | `usesPreparedExactGrantedColumnQueries`, `takesFrozenAdvisoryAndOwnerRowLockOrder`, `samplesClockAfterWaitAndConditionsClaimAtDeadline`, `linksTaskThenCurrentCallUnderExistingGuards`, `verifiesWitnessAndLiteralRoleRestoration`, `appendsOnlyRegisteredClaimFactAndSafeDecisionAudit` |
| IvrSubjectIdentityTests | `reusesExactlyOneActiveBindingWithoutWrites`, `createsOnlyUnownedUnverifiedIvrSubjectAndBinding`, `refusesDisabledAndAllowsRetiredHistory`, `classifiesUniqueLoserOnlyAfterWholeRollback`, `requiresMandatorySameConnectionAndNumberLockOrder`, `restoresOwnerRoleAndPropagatesTechnicalFailure` |
| IvrCallUsageReservationTests | `sharesSingleEligibleSelectorBetweenPreviewAndReserve`, `rejectsAbsentAmbiguousAndUnapprovedPolicyInputs`, `checksGrantSubjectTypeValidityAndPositiveUnits`, `conditionsDebitAndCreatesOneCallReservation`, `returnsTypedDenialWithoutRollbackOnlyOrSecondBalance`, `requiresMandatoryWitnessAndRestoresIvrRole` |

Web tests additionally exercise duplicate fields/headers, null/wrong types, significant Unicode bounds, spoofed caller/access/node/owner/balance fields, wrong purpose, query/trailing slash/encoding variants, unavailable verifier and ordinary-versus-internal callee projection. Architecture tests independently pin literal path/method sets, add/remove/duplicate/tamper rejection and byte/LF-normalized historical reconstruction. Service tests must assert operation order, not merely the selected enum.

### 8.2 Three PostgreSQL16 classes, ten methods each (30)

| Class | Exact methods |
| --- | --- |
| IvrInboundResolveIT | `createsUnownedSubjectAndActivationGuidance`, `reusesExistingSubjectSessionAndCurrentCall`, `freezesEveryNormalActionWithCanonicalShape`, `claimsTaskWithReciprocalCallAndOneReservation`, `checksCurrentTaskCreatorAndWorkspaceAuthority`, `rejectsChangedCallerNodeProtocolAccessAndBinding`, `replaysAfterRestartWithoutEffectsOrExtension`, `expiresOnlyPendingAtDatabaseDeadline`, `storesOnlyEncryptedInternalDialCallee`, `provesCallerlessDecisionParentCapabilityRequirement` |
| IvrInboundResolveConcurrencyIT | `serializesSameCallSameIdentityToOneDecision`, `rejectsConcurrentSameCallDifferentIdentity`, `allowsOnlyOneCallToClaimOneTask`, `serializesResolveAgainstTaskCancellation`, `serializesResolveAgainstTaskReplacement`, `observesBothActivationSuspensionSerialOrders`, `observesBothMembershipAndAccountRevocationOrders`, `excludesOtherActiveAndUnknownCallAcrossSubjects`, `resamplesExpiryAfterCallerAndTaskLockWaits`, `reusesUniqueBindingWinnerWithoutOrphanSubject` |
| IvrInboundResolveRollbackIT | `preservesPreSavepointCallOnExpectedReserveDenial`, `undoesClaimAndReciprocalLinkOnZeroRowLink`, `undoesDebitAndReservationOnExpectedOwnerDenial`, `neverSwitchesTaskOrBalanceAfterTentativeFailure`, `rollsBackNewSubjectBindingSessionAndCallOnSqlFault`, `rollsBackClaimReservationAndDecisionOnCipherFault`, `rollsBackEverythingOnDecisionOutboxOrAuditFault`, `rollsBackTimeoutAndRestorationFailureWithoutPoolLeak`, `preservesCurrentUnknownAndConfirmedSessionOnRefusal`, `reconcilesLostCommittedResponseWithoutSecondMutation` |

Use the real production context/service/owner beans, migrated V001–V023, PostgreSQL major 16 assertion, least-privilege disposable LOGIN and separate physical connections. Assert SQLSTATE/constraint for capability/negative cases, persisted rows/revisions/pairs, reserved units, decision ciphertext/hash, exact Outbox/audit count/content, restart recovery and no role/connection leak. Barriers and observed `pg_locks`/wait-state evidence prove lock waits; time must be resampled after acquisition. Run both serial orders, including cancellation/replacement before and after claim, and injected failures immediately after task claim, after reciprocal link, after debit/insert, after decision and either append. Reconstruct the frozen cutoff after response loss; do not rely on an assertion of “no exception.”

`provesCallerlessDecisionParentCapabilityRequirement` initially documents B1: legitimate callerless session insertion is possible, call insertion without caller fails NOT NULL and decision without call fails the named FK; transaction leaves no rows. It is not a substitute for the blocked web acceptance method. A renewed contract must determine that method's final assertion before this inventory is accepted for implementation.

### 8.3 Exact current versus historical arithmetic

- Baseline: Surefire **159 classes / 1424 methods**, Failsafe **61 / 904**, total **220 / 2328**, source annotation-line scan **2329**, POM includes **61**.
- Conditional delta: **9 / 54** unit and **3 / 30** integration; no new methods in existing Java test classes, two helper files without tests.
- Proposed current: Surefire **168 / 1478**, Failsafe **64 / 934**, total **232 / 2412**, annotation-line scan **2413**, POM includes **64**. Source Java counts: production **419**, tests **290**; main files/resources **445**. Preserve historical PA18/PA41 and all pre-PA51 identities, not just totals.
- `.github/scripts/ci_validation.py` current constants become UNIT_CLASSES=168, UNIT_METHODS=1478; INVENTORY also becomes integration_classes=64, integration_methods=934. CI literal per-class method sets must equal source extraction and fresh XML exactly. Retain all helper negative probes; the existing 91 Python helper methods remain unless separately reviewed evidence proves a necessary change.
- Historical checks normalize only this approved PA51 delta via an exact inverse: exclude only the 26 newly listed production files, undo only the two exact modified production hunks, and verify the resulting full LF-normalized main manifest equals the 419-file starting manifest. Store accepted before/after hashes at implementation time; reject changed/duplicated inverse hunks and any unexpected file. Do not replace historical expected hashes with current hashes or exempt a directory. Then run the unchanged PA50→PA49→older inverse chain. Current inventory still sees every PA51 file.
- B1 resolution may force a revised plan/inventory. Do not code a workaround solely to preserve these numbers or claim an exact final inventory before scope reconfirmation.

## 9. Slice and validation gates

### 9.1 Proposed S1 — complete trusted inbound decision transaction

**One behavioral slice**, contingent on B1 resolution and accepted plan. Implement the whole exact resolve operation, including trust/body boundary, session/subject identity and frozen replay, ordered normal outcomes, conditional claim/link/reservation/savepoint, encryption/redaction and all tests/build evidence in §§7–8. All 52 conditional paths belong to S1; no layer-only or file-owner sub-slices and no later activation/direct/event functionality.

Why its own implementation/review gate: the smallest independently correct deliverable is the complete operation; replay ordering and current-call creation determine the same transaction that must claim/reserve/freeze. Separately exposing a non-dial placeholder for a dial-eligible task, or shipping claim before reservation, would violate the frozen contract. Owner collaborators are small parts of that behavior, not independent deliverables. Review must trace real service SQL/role/savepoint paths and adversarial concurrency, not approve interfaces in isolation. After implementation return, stop for independent code review and Controller adjudication; no self-approval or automatic later gate.

### 9.2 Exact commands after implementation, not run in this plan gate

Prerequisites: repo-pinned Temurin 21.0.13+9, Maven wrapper 3.9.9, Node 22.23.4, Docker with PostgreSQL16 container support and cached/available locked dependencies. Test providers/credentials are disposable test inputs, never production secrets. Run on a fresh evidence workspace so stale XML cannot pass; record command, tool versions, exit status, elapsed time and report/log paths. Do not mutate metadata, stage, commit or fetch as part of these commands.

```bash
python3 -B -m unittest discover -s .github/scripts -p 'test_ci_validation.py'
(cd backend && ./mvnw -B -ntp -Dtest=IvrInboundResolveWebTests,IvrInboundResolveConfigurationTests,IvrInboundResolveBoundaryTests,IvrInboundResolveServiceTests,IvrInboundResolveSemanticsTests,IvrInboundDecisionCodecTests,JooqIvrInboundResolveRepositoryTests,IvrSubjectIdentityTests,IvrCallUsageReservationTests test)
(cd backend && ./mvnw -B -ntp -Dtest=ModuleBoundaryTests,CustomerOutboundCallTaskBoundaryTests,CustomerOutboundCallTasksWebTests,CustomerOutboundCallTaskConfigurationTests,CustomerOutboundCallTaskServiceTests,JooqOutboundCallTaskRepositoryTests,OutboundCallTaskSemanticsTests test)
(cd backend && ./mvnw -B -ntp -Pcontainer-smoke -Dit.test=IvrInboundResolveIT,IvrInboundResolveConcurrencyIT,IvrInboundResolveRollbackIT verify)
(cd backend && ./mvnw -B -ntp -Pcontainer-smoke -Dit.test=CustomerOutboundCallTasksIT,CustomerOutboundCallTaskConcurrencyIT,CustomerOutboundCallTaskCancellationIT,OutboundTaskCancelIdentitySchemaIT verify)
CI_UNIT_STARTED_NS=$(date +%s%N)
export CI_UNIT_STARTED_NS
(cd backend && ./mvnw -B -ntp clean test)
python3 -B .github/scripts/ci_validation.py unit-reports
(cd backend && ./mvnw -B -ntp -Pcontainer-smoke verify)
(cd api/openapi && npm ci && npm run check:s3)
```

Full `verify` must run unfiltered 168/1478 + 64/934 with zero errors/failures/skips; focused filters are debugging evidence only. OpenAPI expected **49 operations**, surfaces **18/21/6/3/1**, zero A0/doc-map drift, lint/generate/typecheck compatibility; exact operation/components and immutable source bytes stay unchanged. No backend endpoint is inferred merely from static OpenAPI success.

Run the **actual current CI scripts**, not hand-written lookalikes, for inventory, JAR and firewall:

```bash
python3 -B - <<'PY'
from pathlib import Path
import subprocess
import textwrap
workflow = Path('.github/workflows/ci.yml').read_text()
for name in ('assert container smoke actually ran',
             'default and opt-in web jar smokes',
             'production jar dependency firewall'):
    marker = '      - name: ' + name + '\n'
    if workflow.count(marker) != 1:
        raise SystemExit('non-unique CI evidence step: ' + name)
    block = workflow.split(marker, 1)[1].split('\n      - name:', 1)[0]
    script = textwrap.dedent(block.split('        run: |\n', 1)[1])
    subprocess.run(['bash', '-euo', 'pipefail', '-c', script],
                   cwd='backend', check=True)
PY
```

Expected packaged artifact is `backend/target/onecall-runtime-0.0.1-SNAPSHOT.jar`. Existing smoke proves default batch bootstrap exits with no servlet/pool and opt-in web binds only approved routes; extend it to prove resolve unauthenticated/unavailable failure, no fake verifier/cipher, no accidental other IVR route and correct default/custom error-path no-store Problem with no sensitive logs. Production-wired positive HTTP/crypto/DB cases are in ITs; the default packaged JAR is not supplied a pretend successful trust adapter.

Firewall evidence must retain exact dependency tuples, approved library/JAR counts, all existing adversarial probes (PA50 baseline 116), original 23 migration names/checksums and source-resource=JAR-resource equality, no production test-provider/private-key/secret artifacts, no newly enrolled Spring Security stack/ORM/extra DB/driver/SDK. No dependency is added, so approved runtime library inventory does not grow. Verify IVR trusted-ingress interfaces are not implemented by a packaged permissive provider; do not forbid the intentionally fail-closed unavailable adapter.

Re-run existing static security/protocol/capacity/acceptance workflow validation commands unchanged as nonregression evidence; execute their current named CI run blocks `A2 s3`, `A3 s3`, `A4 s2`, `A5 s1`, `A5 s2` from repository root after OpenAPI generation. The same extraction command above can be used with those five literal names and `cwd='.'`. PA50 records protocol s3 and acceptance s1/s2 pre-existing failures; preserve actual failure outputs/owners, do not claim a green aggregate or change their assets under PA51. Security/capacity expected existing passing fixtures remain unchanged. A new failure caused by PA51 must be resolved within the accepted allowlist or returned as a blocker.

Inventory evidence includes fresh XML per-method equality, no unexpected/missing reports, current source counts, literal CI sets, 64 explicit POM includes, no modified old test identity, method/line arithmetic and historical inverse tamper rejection. `git diff --check` and exact authored-path comparison complete evidence. If Git is needed in this managed worktree, use the Controller-provided environment only:

```bash
GIT_DIR=/mnt/d/codex-call/.git/worktrees/codex-call50 GIT_WORK_TREE="$PWD" git diff --check
GIT_DIR=/mnt/d/codex-call/.git/worktrees/codex-call50 GIT_WORK_TREE="$PWD" git status --short --untracked-files=all
```

No hosted CI, production security, real telephony, provisioning or deployment pass is implied by local validation. All implementation validation remains **not run** at this plan gate.

## 10. Docs decision, questions and residual owners

Docs decision: retain canonical API/model/design inputs unchanged; one implementation README section is sufficient to explain the new operational boundary without repinning historical root README/runbook/docs overlays. This plan records the full application transaction. Controller owns any future status/evidence log, not this planning agent. No implementation artifacts, review files or Controller amendment are authorized now.

| ID / classification | Risk, question or disposition | Owner / destination |
| --- | --- | --- |
| B1 — BLOCKING, not deferred | Missing-caller normal frozen REJECT cannot have the mandatory real-caller call parent. Need renewed user-confirmed disposition; no migration/workaround selected. | Controller + IVR/API/Data/Security → goal/contract confirmation, then revised plan review. |
| Q1 — external deployment input, fail closed | mTLS/verified service mapping, signature/body binding, node/line attribution, canonical caller/access/entry facts, certificate/nonce/window policy and verified audit service UUID. Test fakes prove the application seam only. | IVR/Security/Platform → Q7/Q15/Q25 deployment contract; absent capability gives no authorization. |
| Q2 — external approved policy input, typed no-dial | Current consent/prompt tuple, allocation code/version, positive bounds and authorization-start cutoff are not selected here. Unknown/unapproved values map through existing typed denial; no arbitrary default. | Product/Finance/Entitlement + IVR/Backend → Q5/Q25 approved owner configuration. |
| Q3 — external infrastructure prerequisite, fail closed | Compatible D06 number cipher, independent canonical-number HMAC key/domain and D08 decision payload cipher/key versions, exact-three-role inbound LOGIN and TLS/pg_hba. No production provisioning in PA51. | Security/Database/SRE → deployment readiness/key custody; missing inputs keep feature unavailable. |
| R1 — residual protocol capability, not PA51 implementation | A committed authorization/replay is not evidence that the actual switch persists one B-leg or honors its cutoff. No actual dial or redial-proof claim. | IVR/Telephony → Q28 durable-callId switch integration/real-line acceptance. |
| R2 — existing cooperating-writer contract | Correct serial orders require lifecycle/task/call writers to honor the shared caller/number/subject/access namespaces. Tests cover current cooperating writers; unknown external writers are not silently safe. | IVR/Subject/Activation/Organization/Database → release integration gate; unsupported writer is fail-closed/blocking deployment evidence. |
| R3 — evidence/inventory maintenance | Historical manifest/inverse chains and current method counts are strict; an unexpected affected path is a plan amendment, not an allowlist exception. | Backend/CI + Controller → implementation review, exact reconstructed-predecessor evidence. |
| R4 — inherited validator drift | PA50 protocol/acceptance frozen-input failures remain separate, visible failed evidence, not an excuse to weaken PA51 runtime gates. | Protocol/Data and Acceptance/spec owners → their existing reconciliation work units. |
| R5 — uncertain commit and crypto retention | Response loss may return 503 until read-only reconciliation can verify the stored first decision; old key versions must remain decryptable. Never resend a mutation or reseal current state to mask uncertainty. | Backend/Database/Security/SRE → implementation tests and deployment key-retention/runbook input. |

**Stop condition:** this artifact is complete as a blocked planning return. No source/test/build/contract/migration/ACL/Controller edits, subagents, staging/commit/PR/external actions, implementation gate entry or scope expansion occur. Review must resolve B1 through the Controller/user before promoting this plan to READY FOR PLAN REVIEW or authorizing its proposed S1.
