# PA51 IVR inbound resolve foundation — plan

Status: **READY FOR PLAN REVIEW**. Plan gate only; no implementation is authorized by this artifact.

- Date: 2026-12-14.
- Runtime/provider: Codex CLI / GPT; task `pa51-inbound-resolve-plan-fix2-gpt-20261214-01`.
- Work unit: `PA51-ivr-inbound-resolve-foundation`.
- Starting commit for this bounded fix: `8435a40fd76c63a0563119eb5e3816d3806890ef`; source-line baseline remains `bcdc7c18fb7d293eaedccbd36d6c689d4afafeae`.
- Merged-main parent: `344ab786a93239f0018275dacfc715207c051362`.
- Binding contract: `docs/gateflow/project-execution-control.md`, “PA51 IVR inbound resolve foundation - goal confirmed”, lines 37–130. Historical PA50 instructions do not authorize PA51 changes.
- Plan-gate writes: this plan and `docs/gateflow/pa51-ivr-inbound-resolve-foundation-plan-fix-2.md` only; fix 1 remains historical evidence. The finite implementation proposal requires fresh independent A/B re-review and Controller authorization; READY FOR PLAN REVIEW is not approval.
- Joint binding scope: the complete Goal Confirmation and “PA51 renewed scope confirmation - minimal callerless rejection schema”, control lines 183–223. The latter authorizes only exact V024 and directly necessary docs14/inventory lockstep, not generic schema/provisioning expansion.
- Accepted plan-fix authority: Control “PA51 initial A/B plan-review intake and adjudication”, `PA51-PR-F1`–`PA51-PR-F4` and Reviewer A's four open-question dispositions. The callerless origin/reciprocal-decision invariant is application-transaction enforced, not a V024 database guarantee (§§2.2–2.4, R6).

## 1. Binding goal and alignment

Implement only `POST /api/v1/ivr/inbound/resolve` / `resolveIvrInbound`: authenticated IVR facts establish/reuse the inbound session and current call, the shared ordered predicates choose one of the seven existing actions, and one immutable typed `IvrDecision` is committed. A task dial additionally commits a database-time conditional claim, reciprocal current-call link and exactly one usage reservation, in the same V005/V006 local transaction. Identical semantic retries return the first decision without renewal or redial permission; changed identity conflicts before effects.

Motivation: PA50 supplies customer task creation/read/cancellation but no production inbound resolve. IVR must not implement account, task, permission or entitlement policy, infer the latest callee, or turn a stale task into an authorization. The current schema supplies task/session/call/decision/reservation objects, not the application transaction.

Success is the confirmed goal's complete set: fail-closed injectable IVR trust; replay before all mutations; server-derived caller/access/node and stable subject identity without fake accounts; seven ordered actions; atomic claim/link/reservation/freeze; category-2 savepoint rollback versus category-3 whole rollback; encrypted-only internal full callee; unchanged TTL/cutoff and no second task/reservation; unit/web/module/PostgreSQL16/OpenAPI/JAR/firewall/inventory evidence without weaker gates. Section 2 resolves the formerly blocking callerless case through the renewed V024 authorization.

Non-goals: activation confirmation or accepted consent writes, first-trial issuance, direct DTMF authorization, other IVR operations, events/legs/recordings, settlement/reconciliation, scheduler, telephony/bridge/media operations, customer login/merge, enterprise claim, generic workflow/idempotency/security frameworks, production provisioning. Only exact V024 (§2.1) and directly necessary docs14/inventory lockstep (§7.5) enter schema scope; no ACL change. V001–V023 are byte-for-byte immutable. No new allocation policy, cap, authorization duration, security algorithm, certificate, signature encoding, nonce store or replay window.

| Decision / validation | Binding reason; bounded implementation consequence |
| --- | --- |
| Dedicated IVR filter and injected verified-facts provider | Enforces the confirmed trusted-IVR boundary; no customer/employee bearer fallback or home-grown verifier. |
| IVR-owned transaction plus two owner collaborators | Implements existing docs14 services, not a second architecture or foreign-table DML grants. |
| Immutable call/purpose fingerprint and encrypted frozen result | Supplies first-result replay before cleanup; no platform idempotency scope or mutable replay policy. |
| Database-time task claim, same-task reservation and savepoint | Directly proves the confirmed atomicity/no-switch/no-renewal success signals. |
| Existing selector contract and unavailable provider results | No product allocation/default-duration invention; typed no-dial when approved inputs are absent. |
| One complete behavioral implementation slice | Avoids independently shipping a claim without its reservation/freeze or a partial resolve endpoint. |
| Exact method inventories, real PostgreSQL, packaged JAR and existing firewall | Required evidence, not new production capability or unrelated test repair. |
| Exact V024 and callerless terminal parent, never a sentinel | Renewed user authorization resolves PA51-PLAN-B1 without changing runtime ACLs or normal API outcomes. |

## 2. PA51-PLAN-B1 — exact authorized resolution

Initial state: docs13 §6.3/docs14 §9.13/canonical 200 result require a frozen `REJECT / CALLER_UNTRUSTED`, but V005's call parent has three NOT NULL caller fields and the immutable decision requires immediate call/session FKs. The blocked plan correctly refused synthetic caller/HMAC, unparented decision, unfrozen 200, transport-error relabeling or unauthorized migration. User renewed scope on 2026-12-14; exact V024 below is the selected resolution, not deferred alternatives.

### 2.1 Exact complete V024 bytes

S1 creates only `backend/src/main/resources/db/migration/V024__ivr_callerless_rejected_call.sql`, not during this plan gate. Content is exactly this fence body, UTF-8 without BOM, LF only, one LF after `RESET ROLE;`; no comments/wrapper/leading or trailing blank line:

```sql
SET LOCAL ROLE ivr_owner;

ALTER TABLE ivr.call_record
    ALTER COLUMN caller_ciphertext DROP NOT NULL,
    ALTER COLUMN caller_number_hmac DROP NOT NULL,
    ALTER COLUMN caller_masked DROP NOT NULL,
    ADD CONSTRAINT ck_call_record_caller_shape
        CHECK (num_nonnulls(caller_ciphertext, caller_number_hmac, caller_masked) IN (0, 3)),
    ADD CONSTRAINT ck_call_record_caller_presence
        CHECK (status = 'REJECTED'
            OR num_nonnulls(caller_ciphertext, caller_number_hmac, caller_masked) = 3);

RESET ROLE;
```

Witness derived from exactly that fence: **529 bytes / 13 LF-terminated lines**, signed Flyway line CRC32 **-286515914** (unsigned **4008451382**), LF SHA256 **`5e2f224d9bbae17532e4722fc08fdd31e2269e57d345c680202f64e4eb8ae006`**. CRC updates each UTF-8 line excluding line terminators, in order, not whole-file bytes. History tuple: `024 | V024__ivr_callerless_rejected_call.sql | -286515914 | ivr callerless rejected call`, rank24/type SQL/success true.

### 2.2 Constraint and DDL accounting

- PostgreSQL16 stores V005's three NOT NULL requirements as `pg_attribute.attnotnull`, not named `pg_constraint` rows. V024 clears only those attributes. **Zero named constraints dropped; zero named constraints recreated.** Do not invent `call_record_*_not_null` names or use DROP/IF EXISTS/CASCADE.
- Add exactly two immediate validated CHECKs: `ck_call_record_caller_shape` admits counts0/3 and rejects all six partial-null combinations; `ck_call_record_caller_presence` requires count3 unless `status='REJECTED'`. Existing NOT NULL/status enum and `ck_call_record_terminal_shape` require terminal REJECTED/non-null ended_at. Callerless ACTIVE/UNKNOWN/ENDED/FAILED cannot pass.
- Retain `ck_call_record_caller_ciphertext`, `ck_call_record_caller_hmac`, `ck_call_record_caller_masked` **unchanged**: SQL CHECK already accepts UNKNOWN for NULL operands; non-null original regex/length/btrim checks remain effective. Explicit IS NULL replacement would be redundant DDL, so none is planned.
- Preserve every other column/default/NOT NULL, CHECK, unique/index definition, FK timing/action, trigger/function identity/definition/owner/search_path, role graph and object/column ACL. In particular `uq_call_record_active_caller`, `uq_call_record_task`, all452 PA25 ACL tuples, immutable-party/terminal guards and runtime UPDATE grants remain identical. Table gains exactly two CHECKs; no column/table/index/role/ACL/security-definer function, synthetic identity or generic nullable lifecycle. `SET LOCAL ROLE ivr_owner` uses an existing role; RESET restores it. Flyway supplies transactional PostgreSQL DDL; no manual BEGIN/COMMIT.
- Existing all-non-null REJECTED callers remain valid with unchanged data. Callerless rows are inserted already terminal, never ACTIVE then emptied. Existing guard/ACL rejects caller triplet changes including NULL→value/value→NULL, terminal revival and terminal fact/revision rewrite. Schema allows terminal absence; application limits it to the verified refusal below.
- **Structural boundary, not origin or reciprocal proof (`PA51-PR-F3`):** V024 permits the callerless row shape needed by the authorized writer; it cannot verify ingress, constrain the session's trusted-caller facts, require `end_reason='CALLER_UNTRUSTED'`, or require a corresponding decision to exist. V005 retains `ivr_role` INSERT and one-way decision→session/call FKs. A noncooperating direct writer can commit a structurally valid callerless call with no decision or incompatible session. No new database guard is authorized; this is classified residual R6, not schema enforcement or a hidden scope blocker.

### 2.3 Verified callerless transaction and replay

This follows the renewed parent authorization and original replay/privacy goal, not a new verifier/numbering policy/lock namespace/API. A successful verifier must explicitly attest a callerless line observation (absent/untrusted/invalid canonical caller), plus authenticated call/body/node/protocol/entry/access facts and SERVICE audit UUID. Missing/ambiguous verifier, null provider/result, invalid credentials, forbidden node/line, malformed arguments or missing canonical access/HMAC/decision-cipher/approved prompt remain existing non-domain 400/401/403/503/500 with no business writes. Never derive caller identity from raw invalid number text, empty value, call/node or sentinel.

`DefaultIvrInboundResolveService` is the **sole authorized callerless writer**. Its application transaction enforces the verified-origin/identical-real-session/call/immutable-decision invariant; the repository executes that transaction, not another independently callable ingress writer. PA50 task services, other IVR operations and direct-role tools have no authorization to create callerless calls. Shared-role capability is not writer authorization. Boundary tests prohibit a second production callerless write path; deployment owners inventory any external writer before release. Schema tests must distinguish structural capability from this application contract.

1. Authenticate/validate §§4.1–4.2. Compute canonical access HMAC transiently, never persist even encrypted. No caller HMAC exists: fingerprint uses explicit JSON null for existing `callerNumberHmac`, `subjectId`, `callerBindingId` keys; all other §4.3 fields remain, including actual session UUID, purpose/callId/protocol/node/verified entryMode. No extra fingerprint field, null-token HMAC or raw invalid caller persistence. Required crypto/access/prompt capability still fails closed.
2. In the same IVR transaction/witness, discover existing `(callId, INBOUND_RESOLVE)` and its real session/call **before any mutation**. Replay requires immutable callerless triplet/null subject-binding, exact authenticated access fingerprint/node/protocol/entry and compatible stored prompt. Decrypt/verify stored payload/snapshot/hash (§4.4), then return original decision without DML/audit/expiry/subject/task/usage effects. Trusted-caller retry of callerless, callerless retry of trusted-caller, changed access even same mask, node/protocol/entry/session/prompt or inconsistent parents gives409 before payload disclosure. Never populate caller parties after later caller discovery.
3. With no decision, there is no legitimate caller/number/subject advisory: skip ranks1–3, no fake key. If owned session/call already exists, lock session then call at rank4, re-read decision after waits, and reuse only exact immutable callerless identities and safe REJECTED shape. For absent parents, immediate `uq_inbound_session_call`, `uq_call_record_call`, `uq_call_record_session`, `uq_ivr_decision_call_purpose` arbitrate concurrent same-call attempts. A named unique loser rolls the entire transaction back before at most one fresh **read-only** identity/decision reconciliation; absent/unresolved winner→503, not another mutation attempt. No new lock namespace. Trusted-caller order/restart design stays unchanged.
4. Fresh callerless observation inserts a real-UUID `inbound_session`: authenticated callId, `trusted_caller=FALSE`, caller triplet/subject NULL, trusted access mask/node/protocol/effective approved prompt, status REJECTED, confirmation/confirmed-subject/guidance/time NULL. This session is **created already REJECTED**; it is not a fresh transition of an existing session under docs14 §4.24's SUSPENDED/competing-call wording. Do not widen or edit that inbound-session subsection. Insert real-UUID `call_record` for exactly that call/session: status REJECTED, end_reason CALLER_UNTRUSTED, caller triplet/task/subject/callee NULL, trusted access mask/node/protocol, started/bridge/recording/authoritative-seconds NULL, ended_at one materialized `clock_timestamp()` sample. Preserve defaults/revision/time rules. Existing ACTIVE non-null parties are never emptied; partial/incompatible callerless parents conflict rather than being repaired/adopted with a new session identity.
5. Insert immutable decision on **that same real session/call**: purpose INBOUND_RESOLVE, REJECT/CALLER_UNTRUSTED, callerState UNREGISTERED, taskMatch NONE, seconds0, database balanceAsOf/decisionAt, task null and all three reservation fields explicit null, source-event pair null. Ordinary encrypted internal envelope/redacted snapshot/hash still mandatory; no raw caller/callee/access HMAC. Append only §5.4 sanitized SERVICE decision audit; no invented Outbox event. Session/call/decision/audit commit before200; SQL/crypto/audit/commit failure rolls back all tentative facts, subject to bounded read-only uncertain-commit reconciliation. No subject/binding/account/activation/consent/trial/task/claim/link/balance/reservation lookup or write is needed on this branch.
6. Prove restart replay, both same-call race directions (callerless/callerless and callerless/trusted), missing-parent FK rejection and technical rollback. Exactly one consistent decision and its parents may win; mismatching loser conflicts without disclosure. Unresolved winner is fail-closed503. No raw unique/FK failure becomes domain success.

### 2.4 Callerless residual probe and bounded committed-state scan

Inside already-listed schema method `requiresRealCallAndSessionParentsForFrozenRejection`, use a disposable PostgreSQL16 database and direct `SET LOCAL ROLE ivr_role`, bypassing service/verifier. Commit (a) a callerless terminal call under a valid callerless session with no decision and nullable/alternate valid end reason, and (b) a callerless terminal call under an otherwise valid trusted-caller session. Both structurally succeed with unchanged grants/V024; assert this capability rather than expecting an invented SQL rejection. Also seed an incompatible same-call decision/session pairing permitted by the separate FKs. A separate read-only transaction runs the scan below and must flag each committed incompatible row; a service-created callerless triplet is clean. Dispose of the database afterwards, not a runtime repair. Existing missing-parent FK/append-only/ACL negatives remain mandatory.

The current PA51 runbook section must include this bounded read-only query, run by an already-authorized diagnostic operator (no new role/ACL). `after_record_id` is a psql cursor: begin with the empty string (SQL NULL, so even a direct writer's zero UUID cannot evade the first page), then advance to the returned UUID `next_cursor`; each invocation inspects at most 1000 callerless rows in one committed snapshot, with a 2000ms statement timeout. Continue until `checked_rows=0`; record page completion and failures, never claim an incomplete/timeout scan is clean. Returned data is record UUIDs/counts only, not numbers, ciphertext, HMAC, payload or credentials. Query text is a future runbook requirement, not another migration fence:

```text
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

V005's unique call/purpose ensures the decision join does not multiply rows. The scan detects orphan/incompatible relational state; it cannot prove authenticated origin of a perfectly forged compatible triplet or decrypt/validate its frozen payload. Runtime verifier/codec/identity checks remain authoritative and fail closed; scanning is detection, not prevention, reciprocal enforcement or a production scanning service. Database/IVR/Backend own R6 at the release integration gate; Database/SRE own operator execution and bounded page evidence. Nonzero/unknown scan or an unapproved external callerless writer blocks deployment pending owner triage; never repair/adopt rows or expand V024 silently. Later insertions/concurrent changes require another pass; a multi-page run is not a perpetual or single-snapshot guarantee.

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

Source inspection finds no existing production resolve controller/service/repository. Current production inventory is 393 Java files + 26 resources = 419; test Java inventory is 276. Existing owner seams, not a new orchestration platform, are sufficient for trusted canonical-caller paths. V024 closes B1 for the separate verified callerless refusal branch without widening trusted-caller behavior.

## 4. HTTP, trusted input, replay and privacy

### 4.1 Exact operation and trust boundary

- Admit only raw exact `POST /api/v1/ivr/inbound/resolve`, without query parameters or path aliases; reject encoded separators, semicolon/trailing-slash/suffix aliases and other methods as unadmitted routes. Never auto-redirect/replay POST. Other IVR operations remain absent. Unadmitted route 404 is not a new resolve domain Problem.
- Canonical security is conjunctive `ivrMtls` + `ivrSignature`; signature header is `X-ONECALL-SIGNATURE`. Required timestamp/nonce headers are `X-ONECALL-TIMESTAMP` (1–64 characters) and `X-ONECALL-NONCE` (1–128). Validate single-valued header bounds; do not interpret a nonce format or select a time window.
- A single injectable `IvrInboundProviders.TrustedIngressVerifier` consumes the actual transport/security context and exact request envelope and returns typed verified facts or a bounded denial/unavailable result. It attests service identity, node/entry identity, actual-line caller observation, canonical access number, protocol/body binding and completed deployment-required transport replay verification. No application header/body field, servlet principal from another audience, forwarded header or client certificate attribute alone constructs these facts.
- The application seam does not implement mTLS termination, signature algorithms/serialization, certificate issuance, credential lookup, clock policy or nonce persistence. Missing/ambiguous verifier, failed provider capability or absent required verified facts cannot allow a decision. Only an explicitly verified callerless line observation takes §2.3; absent verifier capability or required authenticated line/access facts is never such an observation.
- Resolve `callId`, `protocolVersion`, optional `promptVersion` from authenticated body; `purpose` must be the literal `INBOUND_RESOLVE` but the endpoint sets the internal purpose. Protocol version is **client supplied and authenticated**, never silently server-defaulted. Caller, access number, node, entry mode, service audit UUID, subject, binding, owner/workspace and reservation inputs are server-derived. No customer authentication is required on the no-task path.
- Web profile registers the IVR filter ahead of the catch-all customer filter, with REQUEST and scoped ERROR handling for both default and configured error path. Customer filter delegates only the exact admitted IVR request and its narrowly identified error dispatch. No generic `/api/v1/*` bypass, trust marker from a request header, or change to other audiences.

Trust/validation precedence: exact route → IVR verification → closed body/header validation → immutable identity/replay/conflict → fresh predicates/effects. Missing/invalid service authentication is 401 `UNAUTHENTICATED`; verified service with forbidden node/line scope is 403 `FORBIDDEN`; unavailable/ambiguous verifier or required crypto/HMAC infrastructure is 503 `SERVICE_UNAVAILABLE`. None writes business state. Authentication failures do not expose JSON parsing/identity results.

### 4.2 Binder, DTO and Problems

Request is an object with required string `callId` (1–128), `purpose` (constant), `protocolVersion` (1–32); optional non-null string `promptVersion` (1–64). Use strict UTF-8, strict duplicate-key detection and no trailing tokens, scalar coercion, null substitutes or unknown keys. Reject empty/blank/NUL/unpaired-surrogate opaque values; preserve significant code points without normalization/case folding. Read at most 8193 bytes for an 8192-byte bounded request; the verifier must attest the actual complete envelope, not authenticate a truncated substitute. Do not log request content.

Malformed JSON/UTF-8/object shape, duplicates, unknown fields, wrong token types/nulls and oversized bodies map to 422 `VALIDATION_FAILED`. Structurally correct protocol arguments failing the stated string/constant/header bounds map to 400 `IVR_ARGUMENT_INVALID`. This separates the canonical generic 422 from IVR's named protocol-parameter 400, without making task denials into Problems. Unsupported/unattested protocol capability fails closed, not a default version.

Normal outcomes, including fresh `REJECT`, are 200 `application/json`. Response has exactly the 13 required `IvrDecision` keys (`decisionId`, `callId`, `purpose`, `action`, `callerState`, `taskMatch`, `reasonCode`, `availableRecordingSeconds`, `balanceAsOf`, `reservationId`, `authorizedRecordingSeconds`, `authorizationExpiresAt`, `decisionAt`) plus optional nullable `task`; PA51 omits `authorization`. Use `purpose = INBOUND_RESOLVE`, non-null action, the canonical enums and explicit null reservation fields for no-dial. A task object has exactly `taskId`, `businessType`, `calleeMasked`; only the authenticated internal dial result can additionally carry `calleeNumber` as specified below.

409 `SESSION_IDENTITY_MISMATCH` is only for identity/session/access/fingerprint conflicts that cannot freeze this decision. 429 `RATE_LIMITED` is reserved for an injected upstream rate denial, not a new limiter. Technical dependency/timeout failure maps to sanitized 503; unexpected application defects to default 500 `INTERNAL`. Do not add a Problem code, status, new authentication scheme or direct-authorization result. All Problems use the canonical closed RFC9457 schema with required `type`, `title`, `status`, `code`, `traceId`; no exception/SQL/provider text or raw path/query/body details. All IVR responses carry `Cache-Control: no-store`, `Pragma: no-cache`, `X-Content-Type-Options: nosniff`; no redirect or bearer challenge borrowed from customer/employee security.

### 4.3 Immutable replay and conflict ordering

1. For a trusted canonical caller, normalize and HMAC the authenticated canonical caller and canonical access number using the external independent number-index key provider; reject absent/invalid results before reading an authorization. Masks never establish identity. Acquire the caller advisory before any mutation.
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

Admit only an externally supplied separately scoped NOINHERIT LOGIN whose SET-reachable runtime-role set is exactly `ivr_role`, `subject_number_role`, `entitlement_metering_role`, with no admin option, elevated attributes, object ownership or direct object ACL. This is an external deployment prerequisite, not a requested grant/provisioning change. PA50's three-role LOGIN includes activation instead of entitlement and is **not** a fallback; the Operations context is not a fallback. Validate catalog identity at startup and each transaction. If no such credential is available, remain disabled/fail closed. Do not alter PA25's four supplied identity slots, graph, grants or ACL oracle. Its current history list/count alone advances to V024 in §7.5; it does not provision PA51's separate credential.

**PA25 topology versus separate PA51 credential (`PA51-PR-F2`):** PA25 apply/check is defined for its own four-slot graph and twelve membership edges. It must run **before or independently of provisioning the separate PA51 LOGIN** (and without other separate-login edges touching that graph). After that LOGIN exists, its three external edges are not admitted by PA25's unchanged topology oracle: on an otherwise valid database expect `PA25_TOPOLOGY_REJECTED`, not a post-provisioning green PA25 claim. The PA51 application startup/current-transaction validator is authoritative for that separate credential; it does not replace PA25's history/ACL evidence. Preserve the pre-provisioning PA25 evidence and independent current migration/ACL checks; do not pass the PA51 LOGIN as a fifth/fallback slot, omit a failure, grant extra edges or relax PA25. The identical sequencing statement and negative-evidence obligation belong in backend README and the runbook's new current PA51 section, leaving historical sections intact.

Bounded deployment validation lives inside existing planned methods, not a new test class/method: in `preservesIndexesForeignKeysAndAllRuntimePrivileges`, on a disposable latest24 cluster, assert PA25 apply/check success with its twelve-edge graph, then add only the fixture's separate exact-three-role NOINHERIT LOGIN and assert unchanged PA25 check **and apply** fail `PA25_TOPOLOGY_REJECTED` without ACL/history/membership repair or partial mutation. `admitsOnlyExactRuntimeRoleClosure` separately proves PA51 startup acceptance and fail-closed rejection after missing/extra/admin/inherit/wrong-role drift; service/transaction evidence proves revalidation after startup. Capture before/after catalogs. Deployment operators reproduce the stated sequencing as an assertion/evidence requirement, not production provisioning in PA51.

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

1. Finish trust/argument validation; verified callerless observations take §2.3 and never enter steps 2–12 below. For a trusted caller, establish the transaction witness and caller lock. Complete section 4.3 replay/conflict checks **before every mutation**. Discover existing session/call and current binding without creating anything. Existing inconsistent terminal/started/current-UNKNOWN state cannot be rewritten into an ACTIVE new call; preserve UNKNOWN. A structurally valid but unresolved current call freezes `REJECT` / `CALL_STATE_UNRESOLVED` when its existing parent identity is valid.
2. Only if no resolve exists: take rank 2, call subject owner before rank 3/4. Reuse exactly one ACTIVE binding, irrespective of later activation/access outcome. With none, create one unowned `source='IVR'`, `real_name_status='UNVERIFIED'` subject and ACTIVE binding using verified observed number type/ciphertext/HMAC/mask and database `verified_at`; no login/account, ownership, real-name, activation, consent, trial or grant. DISABLED is typed `IVR_NUMBER_BINDING_DISABLED` (mapped `REJECT` / `CALLER_BINDING_REVOKED`), not revived; RETIRED history permits a fresh subject/binding. Multiple active bindings fail closed as integrity conflict, not a chosen row. A unique loser rolls back its entire resolve and retries once from the beginning.
3. Acquire subject lifecycle and session/current-call locks in order, reread immutable identity, subject, binding/risk and activation/consent exact projections. Create/reuse the session with server-derived fields and the frozen effective prompt. New trusted-caller sessions are RECEIVED; PA51 never marks CONFIRMED or writes accepted consent. The separate verified callerless branch creates its session already REJECTED (§2.3), never by widening docs14 §4.24's existing-session transitions.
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
| Authenticated line observation untrusted or invalid | REJECT / CALLER_UNTRUSTED | NONE, no subject/claim/reservation authorization. Verified callerless observation freezes the real terminal parent and rejection in §2.3; never fabricate a caller. |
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

## 7. Exact proposed implementation allowlist

All paths below are exact, repository-relative; **no wildcard authoring permission**. No paths in this section are authored during this plan gate. The closed supplement in §7.5 is part of this exact list. Any further path requires a plan amendment; no implicit evidence exception.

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

Do not edit PA50 service/repository/cipher, activation lock/activation-trial implementation, existing application resources, provider SDK or OpenAPI. Sole new resource is V024; provisioning history-only exception is §7.5. Existing classes are composed, not renamed/moved. Production Java becomes 419; resources 27; main Java+resources 446.

### 7.3 New behavioral tests/support (14; schema IT in §7.5)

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

### 7.4 Existing behavioral tests and support/build/docs (10; inventory supplement in §7.5)

| Path | Exact permitted modification |
| --- | --- |
| `backend/src/test/java/com/onecall/archtests/architecture/ModuleBoundaryTests.java` | Only current IVR allowed-named-dependency expectations; preserve frozen module set and adversarial cycle/internal-access tests. |
| `backend/src/test/java/com/onecall/archtests/architecture/CustomerOutboundCallTaskBoundaryTests.java` | Invoke exact PA51 predecessor reconstruction/classification before existing historical PA50 manifest/inverse checks; update only current inventory/count references to §8.3. Preserve original PA50 manifests/hashes, method names, forbidden PA50 writes and tamper probes. Do not make PA51 production paths pretend to be PA50 paths. |
| `backend/src/test/java/com/onecall/archtests/architecture/OperationsTrialPolicyWriteBoundaryTests.java` | Only current Java/test/helper counts; existing historical projection continues through the PA50 helper, with no changed policy/OpenAPI/docs/migration hash. |
| `backend/src/test/java/com/onecall/archtests/architecture/CustomerOrderReadBoundaryTests.java` | Only current source/test/CI inventory arithmetic, preserve historical order-read identities and semantics. |
| `backend/src/test/java/com/onecall/archtests/architecture/CustomerOrderCreationBoundaryTests.java` | Only current source/test/CI inventory arithmetic, preserve historical PA41 identities and order/consent tests. |
| `backend/pom.xml` | Add exactly the four named new IT includes to the existing container-smoke Failsafe set, no dependency/plugin/toolchain/firewall change. |
| `.github/workflows/ci.yml` | Add §8 method identities/current arithmetic; extend existing JAR probes for only resolve; extend class scanning for IVR verifier/cipher/test-provider absence; keep migration/dependency/firewall/historical evidence and fail-closed recovery. |
| `.github/scripts/ci_validation.py` | Current unit/integration inventory constants only, preserve report freshness/completeness/skip and evidence-classification behavior. |
| `.github/scripts/test_ci_validation.py` | Updated current-count expectations and exact intentionally changed workflow-body hash fixtures; retain all adversarial helper tests, add no weaker bypass. |
| `backend/README.md` | One PA51 runtime section: exact route, fail-closed external trust/key/consent/allocation inputs, opt-in properties, separate role-set prerequisite and explicit PA25-before/independent sequencing/expected post-LOGIN topology rejection (§5.1), commands, application-only callerless invariant/R6, no production-readiness claim and confirmed V024 B1 disposition. No rewrite of historical material. |

Original behavioral list: 52 exact paths (26 new production Java, 2 modified production Java, 14 new behavioral test/support, 10 existing test/build/docs). Its closed union with §7.5 is the revised S1 allowlist. Plan artifacts are separate plan-gate output. Controller, root README, docs12/13/15–19, OpenAPI/protocol/security/capacity/acceptance assets, existing migrations and unrelated paths remain excluded.

### 7.5 Closed V024/docs14/current-inventory supplement and line edit map

This is required lockstep for the renewed schema authorization, not another feature. Baseline line numbers refer to starting commit `bcdc7c18fb7d293eaedccbd36d6c689d4afafeae`; named anchors govern after shifts. A listed frozen literal means preserve, not globally renumber. Existing test method names/annotations remain unchanged. Original §7.1–7.4 plus this table is **112 exact unique S1 paths** (duplicates count once). New files are exactly26 production Java, V024 and15 test/support (13 test classes,2 helpers). No wildcard authoring permission.

| Exact path | Baseline line/anchor; bounded edit |
| --- | --- |
| `backend/src/main/resources/db/migration/V024__ivr_callerless_rejected_call.sql` | New lines1–13 (13 LF-terminated lines): exact §2.1 body only. Three NOT NULL attributes cleared, two validated CHECKs; no other DDL. |
| `backend/src/test/java/com/onecall/archtests/container/IvrCallerlessRejectedCallSchemaIT.java` | New ten-method class (§8.4); existing PostgreSQL helpers and `IvrInboundResolveFixture`, isolated migration/fault clusters. |
| `docs/14-production-data-model-and-flyway-schema-spec.md` | §4.25 1483–1551: caller triplet presence YES conditional on REJECTED; add exact two CHECKs, retain original format predicates; correct contradictory immutable-origin sentence to include caller HMAC and omit task_id from unconditional immutable list (its already-defined guarded reciprocal NULL→task assignment remains unchanged). Add immutable null triplet/absorbing terminal rejection. INV-12/13/14 at2814–2816, §9.0.1 ranks1/4 at3084–3087, §9.13 steps1–4/6 at3294–3299 and IVR validation assertions T-S2-12/13/16/45 at4767/4768/4771/4800 (add one bounded callerless assertion adjacent to T-S2-13; payment T-S2-03 at4758 unchanged): only directly necessary callerless presence, no fabricated caller lock, null fingerprint identity/replay, real session/call parent, terminal/time/no-effects assertions (§2.3). No other model, algorithm, allocation, activation/consent, fingerprint key or grant changes. Exact PA51 inverse restores all predecessor bytes before older hash checks. |
| `backend/ops/postgresql/pa25-runtime-identities.sql` | Append exactly `["024","V024__ivr_callerless_rejected_call.sql",-286515914,"ivr callerless rejected call"]` after expected_history tuple at3700 (add preceding comma); history count4052:23→24. All452 ACL tuples/counts at4147/4148/4178, routines, grantors, owners, role graph, four supplied slots, apply/check semantics unchanged. No PA51 identity provisioning. |
| `docs/operations/pa25-production-database-identity-provisioning-runbook.md` | Insert one delimited current PA51 section before historical PA50 heading148: current required24 history, V024 filename/description/529 bytes/13 LF lines/-286515914/LF SHA, unchanged452 ACL,23→24 prerequisite, retain schema on app rollback. Include verbatim sequencing/authority/expected topology failure and bounded negative-evidence obligation from §5.1, and §2.4 read-only committed-state query/cursor/timeout/completeness limits, application-only invariant, R6 owners/release disposition. No production execution claim, scanner service or credential recipe. Preserve older overlays at157–166/223 exactly. |
| `backend/README.md` | Add one delimited PA51 runtime/current provisioning section before PA50 heading291: §7.4 inputs, route/commands,24 migrations/27 resources/419 Java/446 main/291 test Java/168-1478 +65-944/2423 annotations/65 includes. State PA25 apply/check before/independently of separate PA51 LOGIN, expected rejection of its three edges afterwards and authoritative PA51 startup/current-transaction validator (§5.1); state structural V024/application-only invariant and runbook scan/R6 destination (§2.4). Preserve all historical23/26/419/159-1424/61-904 overlays byte-for-byte. |
| `backend/pom.xml` | container-smoke include list near243: add only IvrInboundResolveIT, IvrInboundResolveConcurrencyIT, IvrInboundResolveRollbackIT, IvrCallerlessRejectedCallSchemaIT;61→65 includes, no dependency/plugin change. |
| `.github/workflows/ci.yml` | At3035–3408 current literal method sets/counts source=CI=POM=XML; add9 unit/4 IT sets (§8), preserve prior sets for inverse subtraction. Before PA36 script inverse2014–2022, validate24/V024 then reverse only V024 tuple/count to pinned PA50 script before existing452→450/23→22 inverse unchanged. At4029–4037 add exact one V024 JAR path/SHA and length24, retain source/JAR equality/all old migration/dependency pins/adversarial probes; scoped smoke extensions (§9). |
| `.github/scripts/ci_validation.py` | Current UNIT_CLASSES/UNIT_METHODS/INVENTORY:168/1478/65/944 only; no weaker freshness/completeness/skip/report behavior. |
| `.github/scripts/test_ci_validation.py` | Current arithmetic and intentionally changed workflow-body hash fixtures only, all91 methods/adversarial tests retained; recompute actual current script hash, never replace historical evidence hash. |
| `backend/src/test/java/com/onecall/archtests/architecture/CustomerBusinessNumberBoundaryTests.java` | In `v015AndPa25DeltasAreReadOnlyAndFrozenInputsRemainByteIdentical`, live PA25 assertion74–75 changes exactly `history) <> 23`→`history) <> 24`. No migration-set/count or manifest edit exists here. Preserve `expected_resolved) <> 452`, V015 content/checksum, all frozen LF/raw hashes and helper-routed historical OpenAPI evidence unchanged. |
| `backend/src/test/java/com/onecall/archtests/architecture/CustomerCatalogOfferReadAclBoundaryTests.java` | Lines 36,54,58,95,142: Current migration set/count adds exact V024 (24); historical prefix/manifest excludes only exact V024 in addition to already-approved later files. Preserve old names/checksums/hashes/counts; helper projections first restore PA51 predecessor bytes. At136–159 current419 Java/27 resources/446 main/1478 unit/944 IT/2423 annotations/65 includes; before original419-entry/4b776f… manifest pin reconstruct pre-PA51 exactly, then preserve383-entry predecessor check. Remove V024 before historical20/19 assertions. |
| `backend/src/test/java/com/onecall/archtests/architecture/CustomerEvidenceBoundaryTests.java` | Lines 191,198: Current migration set/count adds exact V024 (24); historical prefix/manifest excludes only exact V024 in addition to already-approved later files. Preserve old names/checksums/hashes/counts; helper projections first restore PA51 predecessor bytes. At191 current history token24; index23 gains exact V024 checksum/tuple, all index0–22 values and452 ACL oracle unchanged. |
| `backend/src/test/java/com/onecall/archtests/architecture/CustomerOrderCreationBoundaryTests.java` | Current migration filename set89 appends exact V024; source/test counts101:393/276→419/291. `sourceCiPomAndXmlInventoryIsExact`109–111 changes POM include count61→65 and only live CI tokens per §7.5.1 (1424/904/2329/159/61→1478/944/2423/168/65). Historical PA41 1071/701/1773 and PA40a 1127/738/1866 tokens, existing method identity, owner-file set and old hashes remain unchanged. |
| `backend/src/test/java/com/onecall/archtests/architecture/CustomerOrderReadBoundaryTests.java` | Current migration filename set57 appends exact V024; `finalSourceCiPomXmlAndJarInventoriesAreExact`73–85 updates only live CI tokens per §7.5.1 and source/test393/276→419/291. Preserve V020 resource assertion, fixed-prefix/read/ACL/hash evidence and existing POM include identities. |
| `backend/src/test/java/com/onecall/archtests/architecture/CustomerOutboundCallTaskBoundaryTests.java` | At `prePa50Source`457, `preS3Documentation`441 and `preS3Pa25`474 apply strict PA51 inverse before old input/hash checks (no recursion); `isNewProductionPath` adds only exact26 Java+V024. Live doc hashes510–517, docs14 hash593 and live PA25 hash601–610 first validate exact current bytes in PA51 registry, then compare restored pre-PA51 bytes to the unchanged PA50_DOC_HASHES/4c1a…/8e6b… pins. PA25 tamper probes608–610 must call strict current validator/inverse and throw, not merely hash-unequal against an obsolete pin. Manifest509 splits live446/current registry hash from restored419/unchanged CURRENT_MANIFEST_HASH4efa8c… evidence; PRE_MANIFEST1039e5… and old content stay exact. Enrollment558–559 changes physical POM includes61→65 and current CI constants159/1424/61/904→168/1478/65/944. The historical66-path REGISTRY and PA50 plan checks remain unchanged; separate identity-digest projections subtract exactly94 PA51 methods per §7.5.1. Preserve V023 exact bytes/checksum/grants/guards, PA50 tuple/count inverse479–482, all old raw/LF hashes and every existing method. See §7.5.1 for current/predecessor/tamper obligations. |
| `backend/src/test/java/com/onecall/archtests/architecture/CustomerSubjectActivationBoundaryTests.java` | Lines 57: Append exact V024 path only to current filename allowlist. Frozen docs14/hash evidence is restored by PA51-before-PA50-before-PA49 helper chain; no historical hash replacement. |
| `backend/src/test/java/com/onecall/archtests/architecture/CustomerSubjectClaimBoundaryTests.java` | Lines 74: Append exact V024 path only to current filename allowlist. Frozen docs14/hash evidence is restored by PA51-before-PA50-before-PA49 helper chain; no historical hash replacement. |
| `backend/src/test/java/com/onecall/archtests/architecture/CustomerSubjectDetailBoundaryTests.java` | Live PA25 assertion87–88 changes exactly `history) <> 23`→`history) <> 24`. No migration-set/count or manifest edit exists here. Preserve `expected_resolved) <> 452`, V016/V017 evidence, fixed-prefix checks and all frozen LF/raw hashes. |
| `backend/src/test/java/com/onecall/archtests/architecture/EvidenceRoleIvrAssociationAclBoundaryTests.java` | Lines 100,126,173: Current migration set/count adds exact V024 (24); historical prefix/manifest excludes only exact V024 in addition to already-approved later files. Preserve old names/checksums/hashes/counts; helper projections first restore PA51 predecessor bytes. At126 current history24;452 oracle/FROZEN/old overlays unchanged. At179 only current CI tokens advance168/65/1478/944/2423/65 includes; historical1127/738/1866 and earlier baselines stay. |
| `backend/src/test/java/com/onecall/archtests/architecture/OperationsActivationReadBoundaryTests.java` | Lines 100: Current migration set/count adds exact V024 (24); historical prefix/manifest excludes only exact V024 in addition to already-approved later files. Preserve old names/checksums/hashes/counts; helper projections first restore PA51 predecessor bytes. |
| `backend/src/test/java/com/onecall/archtests/architecture/OperationsIvrSessionReadBoundaryTests.java` | Lines 196,310,343: Current migration set/count adds exact V024 (24); historical prefix/manifest excludes only exact V024 in addition to already-approved later files. Preserve old names/checksums/hashes/counts; helper projections first restore PA51 predecessor bytes. At196 V024 excluded only for frozen projection. Preserve original currentPins/binary digest as pre-PA51 evidence, reconstruct modified bytes before old hashes; physical current migration set is original23 plus independently pinned V024. Original projected temp fixtures remain23, no old digest rewrite. |
| `backend/src/test/java/com/onecall/archtests/architecture/OperationsLifecycleBoundaryTests.java` | Lines 83: Current migration set/count adds exact V024 (24); historical prefix/manifest excludes only exact V024 in addition to already-approved later files. Preserve old names/checksums/hashes/counts; helper projections first restore PA51 predecessor bytes. |
| `backend/src/test/java/com/onecall/archtests/architecture/OperationsTrialPolicyWriteBoundaryTests.java` | In `v022IsMinimalAndPredecessorsRemainIndependentlyPinned`97, live `Files.list(...db/migration).filter(Files::isRegularFile).count()` changes23→24; its V022 content/privilege assertions are unchanged. Current inventory100 changes393/276/159/1424→419/291/168/1478. historicalBytes27/prePa49Source57/isNewProductionPath53 compose strict PA51 restoration before PA50 then unchanged PA49 PREFIX/SUFFIX/OpenAPI inverses; retain every historical raw/LF hash and V001–V022 byte/content pin. Live count must not be described as frozen. |
| `backend/src/test/java/com/onecall/archtests/container/ActivationCommandRoleLeastPrivilegeIT.java` | Lines 101: Unbounded/current full-chain migrate/history count23→24 only; current resolved names append V024. Fixed-prefix counts/names/checksums, method identity, ACL oracle and behavior unchanged. |
| `backend/src/test/java/com/onecall/archtests/container/CustomerBusinessNumberReadPrivilegeIT.java` | Lines 47: Unbounded/current full-chain migrate/history count23→24 only; current resolved names append V024. Fixed-prefix counts/names/checksums, method identity, ACL oracle and behavior unchanged. At latest()47 full-chain executed8→9 after015; targeted015 upgrade remains1. |
| `backend/src/test/java/com/onecall/archtests/container/CustomerBusinessNumbersFixture.java` | Lines 67: start(String)68: `target == null ? 23`→24 only; explicit targets keep numeric count. Current PA25 script copy/run unchanged except authorized history pin; no role/ACL repair. |
| `backend/src/test/java/com/onecall/archtests/container/CustomerBusinessNumbersIT.java` | Lines 52: Unbounded/current full-chain migrate/history count23→24 only; current resolved names append V024. Fixed-prefix counts/names/checksums, method identity, ACL oracle and behavior unchanged. |
| `backend/src/test/java/com/onecall/archtests/container/CustomerCatalogOffersFixture.java` | Lines 67: Unbounded/current full-chain migrate/history count23→24 only; current resolved names append V024. Fixed-prefix counts/names/checksums, method identity, ACL oracle and behavior unchanged. |
| `backend/src/test/java/com/onecall/archtests/container/CustomerCatalogOffersIT.java` | Lines 49: Unbounded/current full-chain migrate/history count23→24 only; current resolved names append V024. Fixed-prefix counts/names/checksums, method identity, ACL oracle and behavior unchanged. |
| `backend/src/test/java/com/onecall/archtests/container/CustomerEvidenceIT.java` | Lines 82: Unbounded/current full-chain migrate/history count23→24 only; current resolved names append V024. Fixed-prefix counts/names/checksums, method identity, ACL oracle and behavior unchanged. |
| `backend/src/test/java/com/onecall/archtests/container/CustomerEvidenceReadPrivilegeIT.java` | Lines 692: Unbounded/current full-chain migrate/history count23→24 only; current resolved names append V024. Fixed-prefix counts/names/checksums, method identity, ACL oracle and behavior unchanged. At latest()50 full-chain executed6→7 after017; targeted017 upgrade remains1. |
| `backend/src/test/java/com/onecall/archtests/container/CustomerMeFixture.java` | Lines 87,89: Unbounded/current full-chain migrate/history count23→24 only; current resolved names append V024. Fixed-prefix counts/names/checksums, method identity, ACL oracle and behavior unchanged. |
| `backend/src/test/java/com/onecall/archtests/container/CustomerOrderReadPrivilegesIT.java` | Lines119,146: current provisioning upgrade target023→024, executed2→3 from021; current full-chain history24. Historical020 migration case remains its existing count; preserve all old migration checksums and452 ACL oracle. At upgrade()71 unbounded chain after019 executes4→5, while targeted020 upgrade78/108 remains1. |
| `backend/src/test/java/com/onecall/archtests/container/CustomerOrderRoleLeastPrivilegeIT.java` | Lines 28,187: Unbounded/current full-chain migrate/history count23→24 only; current resolved names append V024. Fixed-prefix counts/names/checksums, method identity, ACL oracle and behavior unchanged. |
| `backend/src/test/java/com/onecall/archtests/container/CustomerSubjectActivationFixture.java` | Lines 51: Legacy current provisioning upgrade only: target023→024, executed2→3 from021. Preserve seeded legacy rows/V022 evidence. Default latest already resolves24. |
| `backend/src/test/java/com/onecall/archtests/container/CustomerSubjectClaimsIT.java` | Lines 42: Unbounded/current full-chain migrate/history count23→24 only; current resolved names append V024. Fixed-prefix counts/names/checksums, method identity, ACL oracle and behavior unchanged. |
| `backend/src/test/java/com/onecall/archtests/container/CustomerSubjectDetailReadPrivilegeIT.java` | Lines 378: Unbounded/current full-chain migrate/history count23→24 only; current resolved names append V024. Fixed-prefix counts/names/checksums, method identity, ACL oracle and behavior unchanged. At latest() calls467/573/594 executed8→9 from015; at555 executed7→8 after016. Targeted016 upgrade52 remains1. |
| `backend/src/test/java/com/onecall/archtests/container/CustomerSubjectsIT.java` | Lines 77: Unbounded/current full-chain migrate/history count23→24 only; current resolved names append V024. Fixed-prefix counts/names/checksums, method identity, ACL oracle and behavior unchanged. |
| `backend/src/test/java/com/onecall/archtests/container/DatabaseRuntimeAclRbacHardeningIT.java` | Lines 130,329,606: Post014 current upgrade128/327 executes10 not9, applied24. Resource606–608 size24/rangeClosed(1,24), independent V024 checksum/hash. Target013/014 execution13/14/1, FROZEN hashes/ACL oracle unchanged. |
| `backend/src/test/java/com/onecall/archtests/container/EvidenceMediaReadIT.java` | Lines 245: Unbounded/current full-chain migrate/history count23→24 only; current resolved names append V024. Fixed-prefix counts/names/checksums, method identity, ACL oracle and behavior unchanged. |
| `backend/src/test/java/com/onecall/archtests/container/EvidenceMediaReadRoleLeastPrivilegeIT.java` | Lines 49: Unbounded/current full-chain migrate/history count23→24 only; current resolved names append V024. Fixed-prefix counts/names/checksums, method identity, ACL oracle and behavior unchanged. |
| `backend/src/test/java/com/onecall/archtests/container/EvidenceRoleIvrAssociationAclIT.java` | Lines 562: provision()562 and current-script setups736/748/859: target023→024; expected23−applied→24−applied. Original target018 catalog/ACL/history assertions unchanged; current provisioning never runs against only023. |
| `backend/src/test/java/com/onecall/archtests/container/OperationsActivationReadRoleLeastPrivilegeIT.java` | Lines 93: Unbounded/current full-chain migrate/history count23→24 only; current resolved names append V024. Fixed-prefix counts/names/checksums, method identity, ACL oracle and behavior unchanged. |
| `backend/src/test/java/com/onecall/archtests/container/OperationsActivationReadsIT.java` | Lines 26,58: Unbounded/current full-chain migrate/history count23→24 only; current resolved names append V024. Fixed-prefix counts/names/checksums, method identity, ACL oracle and behavior unchanged. |
| `backend/src/test/java/com/onecall/archtests/container/OperationsAuditAccessEventRoleLeastPrivilegeIT.java` | Lines 263: Unbounded/current full-chain migrate/history count23→24 only; current resolved names append V024. Fixed-prefix counts/names/checksums, method identity, ACL oracle and behavior unchanged. |
| `backend/src/test/java/com/onecall/archtests/container/OperationsCatalogDraftRoleLeastPrivilegeIT.java` | Lines 36: Unbounded/current full-chain migrate/history count23→24 only; current resolved names append V024. Fixed-prefix counts/names/checksums, method identity, ACL oracle and behavior unchanged. |
| `backend/src/test/java/com/onecall/archtests/container/OperationsCatalogVersionRoleLeastPrivilegeIT.java` | Lines 44,48,52,53: Unbounded/current full-chain migrate/history count23→24 only; current resolved names append V024. Fixed-prefix counts/names/checksums, method identity, ACL oracle and behavior unchanged. At52–53 current names include V024, explicitly remove it before original18 projection; legacy method name stays. |
| `backend/src/test/java/com/onecall/archtests/container/OperationsIvrSessionReadsIT.java` | Lines 172,317,338,340,341,343: Preserve pre-PA51 currentPins/binary digest and projected fixture identities. At actual-root history/name checks338–343 append independently pinned V024, count/loop24; original23/temp hashes unchanged. Restore docs/provisioning predecessor bytes before old comparisons. |
| `backend/src/test/java/com/onecall/archtests/container/OperationsSubjectReadRoleLeastPrivilegeIT.java` | Lines 216: Unbounded/current full-chain migrate/history count23→24 only; current resolved names append V024. Fixed-prefix counts/names/checksums, method identity, ACL oracle and behavior unchanged. |
| `backend/src/test/java/com/onecall/archtests/container/OperationsSubjectReadsIT.java` | Lines 41: Unbounded/current full-chain migrate/history count23→24 only; current resolved names append V024. Fixed-prefix counts/names/checksums, method identity, ACL oracle and behavior unchanged. |
| `backend/src/test/java/com/onecall/archtests/container/OperationsTrialPolicyDraftSchemaIT.java` | Lines 21: provisionCurrent20–21: target024 from022 executes2, history24. Retain isolated upgrade022/fresh22 assertions and baseline021 exactly. |
| `backend/src/test/java/com/onecall/archtests/container/OperationsTrialPolicyReadFixture.java` | Lines 107: Legacy current provisioning upgrade only: target023→024, executed2→3 from021. Preserve seeded legacy rows/V022 evidence. Default latest already resolves24. |
| `backend/src/test/java/com/onecall/archtests/container/OutboundTaskCancelIdentitySchemaIT.java` | Lines 16,26,34,177,199,358,386,395: V023-only migration cases keep names/count23/hash: explicitly target023 for fresh23 and null-target upgrades from022 at173/195/196/226/335/377. Shared behavioral fixture remains latest24, so current provisioning assertion386 becomes24 (legacy method name retained), same452 oracle/V023 tamper tuples; no removal/rename. |
| `backend/src/test/java/com/onecall/archtests/container/PostgresContainerIT.java` | Lines 1396,1425,10824: At1396 resolved info().all size24; applied target013 remains13. Add V024 ABOVE_TARGET tuple beside1423–1428 and filename after10824. All V005 catalog/73-check/non-null evidence remains target005/006/013 unchanged, not relaxed. |
| `backend/src/test/java/com/onecall/archtests/container/ProductionDatabaseIdentityProvisioningIT.java` | Lines 124,732: Unbounded/current full-chain migrate/history count23→24 only; current resolved names append V024. Fixed-prefix counts/names/checksums, method identity, ACL oracle and behavior unchanged. Extend existing history tamper method near668 for024 duplicate/missing/name/checksum/description/rank/type/success and exact row restore; no repair on denial. All graph/452 ACL rejection probes unchanged. |
| `backend/src/test/java/com/onecall/archtests/container/PublicShareAdmissionIT.java` | Lines 285: Unbounded/current full-chain migrate/history count23→24 only; current resolved names append V024. Fixed-prefix counts/names/checksums, method identity, ACL oracle and behavior unchanged. |
| `backend/src/test/java/com/onecall/archtests/container/SharingAdmissionRoleLeastPrivilegeIT.java` | Lines 51: Unbounded/current full-chain migrate/history count23→24 only; current resolved names append V024. Fixed-prefix counts/names/checksums, method identity, ACL oracle and behavior unchanged. |
| `backend/src/test/java/com/onecall/archtests/container/SharingQueryFixture.java` | Lines 70,72: Unbounded/current full-chain migrate/history count23→24 only; current resolved names append V024. Fixed-prefix counts/names/checksums, method identity, ACL oracle and behavior unchanged. |
| `backend/src/test/java/com/onecall/archtests/container/SharingQueryServiceIT.java` | Lines 36: Unbounded/current full-chain migrate/history count23→24 only; current resolved names append V024. Fixed-prefix counts/names/checksums, method identity, ACL oracle and behavior unchanged. |
| `backend/src/test/java/com/onecall/archtests/container/SharingRoleLeastPrivilegeIT.java` | Lines 62,569: Unbounded/current full-chain migrate/history count23→24 only; current resolved names append V024. Fixed-prefix counts/names/checksums, method identity, ACL oracle and behavior unchanged. |
| `backend/src/test/java/com/onecall/archtests/container/SubjectClaimRoleLeastPrivilegeIT.java` | Lines 119: Unbounded/current full-chain migrate/history count23→24 only; current resolved names append V024. Fixed-prefix counts/names/checksums, method identity, ACL oracle and behavior unchanged. |

| `backend/src/test/java/com/onecall/archtests/container/OperationsCatalogDraftLifecycleIT.java` | Current full-chain version-sequence13: rangeClosed(1,23)→rangeClosed(1,24); retain legacy method name, all lifecycle assertions and provisioning oracle. |
| `backend/src/test/java/com/onecall/archtests/container/CustomerOrdersReadIT.java` | Current full-chain version-sequence94: rangeClosed(1,23)→rangeClosed(1,24); preserve snapshot/role/query/unchanged-write assertions. |

| `backend/src/test/java/com/onecall/archtests/container/CustomerCatalogOfferReadPrivilegesIT.java` | Current post019 full-chain upgrades483/501: executed4→5; original target019 upgrade192/333 stays1/0. Existing historicalV021Pa25Script80 uses PA50 helper, which first restores exact PA51 tuple/count, preserving original432/410 history/ACL oracles. No other change. |
| `backend/src/test/java/com/onecall/archtests/architecture/OperationsAuditReadBoundaryTests.java` | Current resource count170:26→27 only; module edges18, operations_audit dependency, configuration/owner/SQL/read behavior unchanged. |
| `backend/src/test/java/com/onecall/archtests/architecture/OperationsTrialPolicyReadBoundaryTests.java` | Current resource count147:26→27 only; module edges18, trial-policy read projection/configuration assertions unchanged. |
| `backend/src/test/java/com/onecall/archtests/architecture/OperationsCatalogDraftBoundaryTests.java` | Source inventory20 advances393/276→419/291. In `preservesFrozenContractsEighteenMigrationsAndProvisioning`35–49, validate live PA25 bytes via strict PA51 registry, then compare PA51-restored LF bytes at46–47 to unchanged8e6b… pin; pass restored bytes to existing preS3Pa2548–49 for unchanged5e7e… predecessor pin. Historical Map pins39–44 (b5e4… PA25 and0ef6… raw OpenAPI), exact owner-file set and behavior unchanged. No substitution of a current hash for an old pin. |
| `backend/src/test/java/com/onecall/archtests/architecture/OperationsCatalogVersionBoundaryTests.java` | Source inventory12 advances393/276→419/291. `preservesFrozenContractsEighteenMigrationsAndProvisioning`23–37 validates live PA25 via strict PA51 registry, compares restored LF bytes at34–35 to unchanged8e6b… pin and uses restored input for preS3Pa2536–37/unchanged5e7e… pin. Preserve historical Map pins27–32 (b5e4… PA25/0ef6… raw OpenAPI), named owner port/module edges/projection and existing behavior. |

#### 7.5.1 Accepted live-assertion hunks and evidence split (`PA51-PR-F1`)

These are bounded assertion/helper-body edits within already-listed methods and paths, not permission to add old test methods, rename tests or repin evidence. Exact accepted before/after source hunks and independently computed post-PA51 current hashes must be registered in `IvrInboundResolveBoundaryTests` during S1 and checked before inverse reconstruction. Live/current-mode validation requires the accepted **post-PA51** entry; acceptance of known predecessor input by an inverse helper is not a bypass for a missing live PA51 edit/overlay. Pre-PA51 LF and raw pins remain verbatim; raw OpenAPI hashes remain raw (do not normalize a raw pin to make it pass). Unknown paths, suffix matching ambiguity, absent/duplicate/altered hunk or unrecognized current bytes fail closed. A successful old hash after a permissive deletion is not sufficient current evidence.

| Current consumer / baseline anchors | Exact current hunk and unchanged predecessor obligation |
| --- | --- |
| Draft35–49, Version23–37, Outbound510–517/593/601–610 | Validate current PA25/docs14/README/runbook against their exact post-PA51 registry entries **before** inverse; hash the independently reconstructed predecessor against the unchanged8e6b…/4c1a…/PA50_DOC_HASHES pins. Then run existing older inverses with unchanged b5e4…/5e7e…/raw OpenAPI pins. Delegate current hash proof to the registry, not a replacement of any old expected hash. |
| Outbound497–509 current main manifest | Keep CURRENT_MANIFEST_HASH `4efa8c18303939f9828c4bc9575ad64fc17ba77a10882cf2032a874e9e37cd71` as419-entry pre-PA51 evidence (backend-prefixed serialization). Build a separate live446-entry exact path/hash manifest pinned by the PA51 registry. Exclude only exact26 Java+V024 and undo only approved two production hunks for419 proof; preserve old PRE_MANIFEST `1039e5fce9029303a4ed70efeebb2827b67f7e98e4bfb0f58bd62f0c010d99bc` and older projections. |
| CustomerCatalogOfferReadAclBoundaryTests136–143 | Live source393→419/resources26→27/main419→446 and current manifest proof use PA51 registry. Preserve original419-entry `4b776f3715d1af1735706d3ef37cd2879fdf758ded986605d60599434d47f635` over exactly reconstructed pre-PA51 bytes (different serialization from Outbound); then original383-entry `ba3799…` predecessor remains unchanged. No removal of the old419 proof. |
| CustomerCatalogOfferReadAclBoundaryTests145–160, Outbound enrollment, current CI identity consumers | Full live methods1478/944/2422 and annotations2423 stay visible; PA51 registry independently pins exact94 additions and full current identity digest. Before old2328-identity digest at156 (`581917cd59cf0196c468a9562bcbc339253bf65f71efbd2d9cbe947e34de0bf6`), subtract exactly the registered54 unit+40 IT additions, checking no missing/duplicate/wrong-class identity. Original historical2130/`565ebc…` check at157–158 then runs unchanged. Existing class/annotation/method identities are not edited. |
| CustomerOrderCreation109–111, CustomerOrderRead73–82, EvidenceRoleIvrAssociationAcl179, CustomerCatalogOfferReadAcl159, Outbound559, TrialPolicyWrite100 | Live tokens only: `current_method_totals == [1424, 904]`→`[1478, 944]`; `current_line_scan_total == 2329`→2423; current XML totals1424/904→1478/944; `len(unit_expected) == 159`→168; `len(container_expected) == 61` and `len(includes) == 61`→65; current script UNIT_CLASSES159/UNIT_METHODS1424/integration61/904→168/1478/65/944. Creation's physical POM count61→65. Keep all historical method_totals1127/738, line_scan1866, PA41 and earlier literals unchanged. |
| TrialPolicyWrite97; BusinessNumber74–75; SubjectDetail87–88 | Physical live migration count23→24 at TrialPolicyWrite97, while V022 body assertions stay. BusinessNumber/SubjectDetail change **only** the PA25 `history) <> 23` token to24, not a nonexistent migration manifest. All452 ACL and old migration/hash assertions survive. |
| OperationsIvrSessionReadBoundaryTests currentPins/temp projections; CI/JAR/firewall | Existing23-entry currentPins/binary digests become explicitly pre-PA51 proofs: restore only registered changed bytes and omit exact V024 for old temporary fixtures. Independently validate live24 resources/446 main/current identities. Workflow2014–2022 first validates current PA25 and inverts V024 tuple/count24→23 before the unchanged PA50 23→22/452→450 inverse. JAR4029–4037 adds one V024 with exact fence hash and count24/source equality; all23 old pins, dependency/firewall probes and old method sets stay. CI helper current workflow-body fixtures are separate post-change evidence, never old-hash replacements. |

Adversarial coverage is folded into already-listed `pinsExactProductionAllowlistAndPredecessorInverse`, `pinsImmutableMigrationsOpenApiAndExistingFirewall`, `enrollsExactSourceCiPomAndXmlMethods` and existing Outbound inverse/provisioning test bodies. Mutate **current** PA25 outside and inside its accepted V024 tuple/count hunks, docs14 errata, README/runbook PA51 delimiters/body, either changed production file and a manifest entry: each must fail current validation before an old hash can hide it. Independently mutate/remove/duplicate an inverse hunk or marker, add an unlisted path, alter a restored predecessor, omit/duplicate/rename V024 and alter/miss/duplicate/misclassify an identity; each must fail. Run LF/CRLF inputs under the explicitly applicable LF/raw policy; do not silently accept arbitrary newline/suffix changes. CI/JAR equality must reject count-correct wrong-resource/hash substitutions. Retain existing PA50 inverse tamper probes and all old expected pins. §9.3 focused consumers and §9.2 unfiltered source=CI=POM=XML checks are required S1 evidence, **not executed at plan gate**.

#### Current versus historical lockstep

- Current sequence is the original23 immutable filenames followed by exact V024. Fresh chain executes24/validates24 applied/repeat executes0; target023→024 executes1. Prefix013 still applies13 but resolves24 (V024 ABOVE_TARGET); isolated022/023 evidence stays22/23. Current provisioning requires24 and rejects missing/extra/duplicate/checksum/name/description/rank/type/success drift without repair. ACL remains452, not454. No runtime grant or role closure change.
- Strict finite inverse registry lives in new `IvrInboundResolveBoundaryTests` and depends on **no PA50 inverse**. Classify exact normalized path; accept only independently pinned pre-PA51 bytes or exact accepted post-PA51 bytes. Every reversed hunk must occur exactly once; verify predecessor LF SHA after reversal. Reject absent/duplicate/altered hunks, unexpected marker/suffix/path and unrelated tamper. PA50 helpers invoke this first, then original PA50→PA49→older chain; no recursive helper call. Exact-new-path classifier adds26 Java and V024, never a directory/prefix exemption. Current positive checks see all446 main files/all24 migrations/all tests.
- Old currentPins maps/binary digests are now named pre-PA51 evidence, not replaced expected history. Validate old bytes after inverse and project out exact V024 for old sets/temp fixtures; independently require exact V024 in current roots/JAR/history. Current README/runbook additions have one exact PA51 begin/end delimiter, removed before PA50 overlay checks. Store exact accepted before/after hunk and current-byte pins at implementation time; do not invent future source hashes or repin old hashes.
- Independent pre-PA51 LF SHA: docs14 **4c1a823d5a989d274fbd4eff0bbf3250bbb3ca80ccf85d25d6226d01a86f895f**; PA25 **8e6b7df6b00e7a5eec9e0e19ecde6157c19a7f30b5c4a2456e88004b57f51c6c**; README **54e0239ba1caa9c928648bfb54b36483f3829665f4d4707d15490b2cbefb7344**; runbook **e79688d720e2abe92a7ffc3e44aabe4eaa86dabbd736221bf0109da454f764c4**; IVR package **d3fe105b10a3378e33e0d8ffe3447d94aacccca300325e6678bdca4dedbb0d2e**; customer filter **2d3fa8a09fd7b3547ba60c3fe2323911ed28cd271625f0a110c7df2c1e3ed9b0**. Java edit anchors are package allowedDependencies1–3 and customer doFilter44–94 exact route/error delegation; original manifest419 entries remains its original hash after reconstruction.
- No direct edits needed in `CustomerCatalogOfferBoundaryTests` and `OperationsSubjectReadBoundaryTests`: fixed-prefix hashes/shared validator use predecessor helper routing. Other consumers (`CustomerOutboundCallTaskFixture`, `CustomerOrdersFixture`, other Flyway fixtures) use default discovery/dynamic snapshots or fixed targets, not new literal24; current chain propagates. `CustomerOrderReadPrivilegesIT` current provisioning119 changes to024/3 and latest helper71 to5; isolated historical020 evidence stays unchanged. V001–V023 internal inventory checks remain historical bytes, never consumers to update. All historical gateflow evidence and docs14 migration-history appendices stay unchanged. No global replacement of23/419. No other production resource needs authoring.

### 7.6 Immutable predecessor migration checksum inventory

This is a **read-only starting-state witness**, not authority to rewrite source or historical expected evidence. CRC uses Flyway line bytes; SHA uses LF UTF-8. Every existing filename, signed checksum and LF hash below stays unchanged. The single current addition is the exact V024 tuple/witness in §2.1; each current inventory consumer uses these23 plus V024, not a newly accepted replacement baseline.

| Immutable filename | Signed line CRC32 | LF SHA256 |
| --- | ---: | --- |
| `V001__platform_schemas_roles_idempotency_outbox_audit.sql` | -709123726 | `946a0a13e07a4bfe583587a8cf5b1a24c56e3dcfb8cfeca2e28e84427cf81045` |
| `V002__identity_organization_and_employee.sql` | -1229975166 | `534a0a06c9520856ef555275100e8b8a194de80556b336f6ed4c984c3d9795d5` |
| `V003__subject_number_and_claim.sql` | -1355776370 | `1d3ffb5ffd60d1be5f85b93b87f52c727e7b43dad5929280123cc567ab873fb1` |
| `V004__catalog_order_and_payment.sql` | -665258487 | `a7ba7a8cbaf5eecaf04f117b53c1b4bfd31c31b04e9432984d6c108b6e496edc` |
| `V005__ivr_task_session_call.sql` | -1005314773 | `2f4cdef48fd5b1cec9b5f4479e99df3359073c94bf2c45cbc5b2cf8e87ba9310` |
| `V006__trial_entitlement_issuance_reservation_usage.sql` | 366834714 | `830ed14c0acab61bb2ce74fd2f3a314239fc133ef59b76d53b08e1f95f36c475` |
| `V007__activation_and_consent.sql` | -1281725572 | `bd919cf367f6713d26c7e6f1f7148e81d275c838e5e307cde13ebd014e17d659` |
| `V008__evidence_media.sql` | -245169007 | `2ea0c6fd2be335fddb566ce4c02fae29a0f76656538cef3592b75ca880468e7e` |
| `V009__sharing.sql` | -59961153 | `ac150576208a8ee3a44fdc111f00cc63ff03f6da8105fe01bade64e30c77b3ae` |
| `V010__sharing_role_least_privilege.sql` | 247431460 | `fadd30a3c058c8847d734f83b22af3a93b2c79ab92cba1b0d1a8a547e5f4a343` |
| `V011__sharing_public_read_least_privilege.sql` | 492686454 | `f5fddaf46a4a24bec427e5978364aa585f695b4ee9d03d5deb759eef0930e17b` |
| `V012__sharing_admission_least_privilege.sql` | -291628548 | `13e6ae056134cd48b2fa8d840119a3268efe8bfc178d4fee24e7e3feac46f828` |
| `V013__evidence_media_reader_role.sql` | -611381791 | `691f9a773e1a4c2d5f8c46b1be18515e1dccdbeadacfd15c5d113fcf1878e9f6` |
| `V014__database_runtime_acl_rbac_hardening.sql` | -340359494 | `e0e97abcc86a9e9db354e44f33925f336b3266b267cf7107e821e2420668b85a` |
| `V015__customer_business_number_read_privileges.sql` | -1316980027 | `1697a69fd39a61a9f8f7e0c1d2d699deda965840b58f7ff9937308f5670191c3` |
| `V016__customer_subject_detail_read_privileges.sql` | 1669606497 | `988a9876943ae07a32210bc0380128294fc823817f5b6c3d4a44a28dfdd4696f` |
| `V017__customer_evidence_read_privileges.sql` | -41822162 | `57f1cac30dabdaee3e08fd43baaf6e696b453473ee8753f4c5da44cb0ecafbad` |
| `V018__evidence_role_ivr_association_read_privileges.sql` | 1606293398 | `892c607787c7bfeb0e8eed0a6235f14563fab515872ee6558263e2feada84817` |
| `V019__customer_catalog_offer_read_privileges.sql` | -1794072022 | `32fc494347cb88acca8b8f3d882cef5d357d76195e501df45cad056f9b50659e` |
| `V020__customer_order_read_privileges.sql` | 207560051 | `804c46dda94cdfdf609b16057200fe5a9a526f288ef291ad82fc71edeeaf19dd` |
| `V021__audit_access_event.sql` | 134234351 | `03085c9eb7e1c667fd96237088cdcd4f2c7946024b321425efdb87fa30eadd75` |
| `V022__operations_trial_policy_drafts.sql` | -1778894221 | `b54a022c6afd98192136c6dc47e8010614799cafc79139cde4eb118f77352f8b` |
| `V023__outbound_task_cancel_identity.sql` | -572904005 | `f797f04e10e7d764f63f98227b9b2b69d540f56482921e94d6815c9db032ed28` |

## 8. Exact test contract and inventory

Use ordinary `@Test void` methods matching existing inventory parsers. No conditional/disabled/parameterized/dynamic tests, skip-if-no-Docker or reduced XML set. Multiple assertions/cases inside a listed behavioral method are expected; exact counts are not permission to omit coverage. These are **planned** tests, not executed results. Callerless acceptance is concrete in §§2.3/8.4: authorized V024 terminal parent, frozen normal rejection and exact replay; no skip or synthetic caller.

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
| IvrInboundResolveIT | `createsUnownedSubjectAndActivationGuidance`, `reusesExistingSubjectSessionAndCurrentCall`, `freezesEveryNormalActionWithCanonicalShape`, `claimsTaskWithReciprocalCallAndOneReservation`, `checksCurrentTaskCreatorAndWorkspaceAuthority`, `rejectsChangedCallerNodeProtocolAccessAndBinding`, `replaysAfterRestartWithoutEffectsOrExtension`, `expiresOnlyPendingAtDatabaseDeadline`, `storesOnlyEncryptedInternalDialCallee`, `freezesAndReplaysVerifiedCallerlessRejectionWithRealParents` |
| IvrInboundResolveConcurrencyIT | `serializesSameCallSameIdentityToOneDecision`, `rejectsConcurrentSameCallDifferentIdentity`, `allowsOnlyOneCallToClaimOneTask`, `serializesResolveAgainstTaskCancellation`, `serializesResolveAgainstTaskReplacement`, `observesBothActivationSuspensionSerialOrders`, `observesBothMembershipAndAccountRevocationOrders`, `excludesOtherActiveAndUnknownCallAcrossSubjects`, `resamplesExpiryAfterCallerAndTaskLockWaits`, `reusesUniqueBindingWinnerWithoutOrphanSubject` |
| IvrInboundResolveRollbackIT | `preservesPreSavepointCallOnExpectedReserveDenial`, `undoesClaimAndReciprocalLinkOnZeroRowLink`, `undoesDebitAndReservationOnExpectedOwnerDenial`, `neverSwitchesTaskOrBalanceAfterTentativeFailure`, `rollsBackNewSubjectBindingSessionAndCallOnSqlFault`, `rollsBackClaimReservationAndDecisionOnCipherFault`, `rollsBackEverythingOnDecisionOutboxOrAuditFault`, `rollsBackTimeoutAndRestorationFailureWithoutPoolLeak`, `preservesCurrentUnknownAndConfirmedSessionOnRefusal`, `reconcilesLostCommittedResponseWithoutSecondMutation` |

Use the real production context/service/owner beans, migrated V001–V024, PostgreSQL major 16 assertion, least-privilege disposable LOGIN and separate physical connections. Assert SQLSTATE/constraint for capability/negative cases, persisted rows/revisions/pairs, reserved units, decision ciphertext/hash, exact Outbox/audit count/content, restart recovery and no role/connection leak. Barriers and observed `pg_locks`/wait-state evidence prove lock waits; time must be resampled after acquisition. Run both serial orders, including cancellation/replacement before and after claim, and injected failures immediately after task claim, after reciprocal link, after debit/insert, after decision and either append. Reconstruct the frozen cutoff after response loss; do not rely on an assertion of “no exception.”

`freezesAndReplaysVerifiedCallerlessRejectionWithRealParents` proves §2.3 through real production web/service wiring: verified callerless observation→one real session/terminal call/immutable200 decision, zero synthetic caller/subject/task/usage effects, restart replay unchanged and changed identity conflict before disclosure. Web method `handlesAuthenticatedCallerlessObservationWithoutFabrication` distinguishes this from missing verifier/invalid credentials/argument/infrastructure failures. Schema-only negatives (§8.4) supplement, never replace, acceptance.

### 8.3 Exact current versus historical arithmetic

- Baseline: Surefire **159 classes / 1424 methods**, Failsafe **61 / 904**, total **220 / 2328**, source annotation-line scan **2329**, POM includes **61**.
- Planned delta: **9 / 54** unit and **4 / 40** integration; no added/removed/renamed methods in existing Java classes; two new helpers without tests. Fourth IT is ten-method V024 schema class (§8.4).
- Proposed current: Surefire **168 / 1478**, Failsafe **65 / 944**, total **233 / 2422**, annotation-line scan **2423**, POM includes **65**. Source Java counts: production **419**, tests **291**; resources **27**, main files/resources **446**. Preserve historical PA18/PA41 and all pre-PA51 identities, not just totals.
- `.github/scripts/ci_validation.py` current constants become UNIT_CLASSES=168, UNIT_METHODS=1478; INVENTORY also becomes integration_classes=65, integration_methods=944. CI literal per-class method sets must equal source extraction and fresh XML exactly. Retain all helper negative probes; the existing 91 Python helper methods remain unless separately reviewed evidence proves a necessary change.
- Historical checks normalize only this approved PA51 delta via an exact inverse: exclude only the 26 newly listed production Java files and exact V024, undo only the two modified production Java hunks, and verify the resulting full LF-normalized main manifest equals the 419-file starting manifest. Store accepted before/after hashes at implementation time; reject changed/duplicated inverse hunks and any unexpected file. Do not replace historical expected hashes with current hashes or exempt a directory. Then run the unchanged PA50→PA49→older inverse chain. Current inventory still sees every PA51 file.
- §7.5 is the closed V024 inventory supplement. Current assertions advance; frozen prefix assertions do not. Any further path/count change requires a plan amendment.

### 8.4 V024 PostgreSQL16 schema evidence (one class, ten methods)

New `IvrCallerlessRejectedCallSchemaIT` uses ordinary `@Test void`, no skips/dynamic tests; methods are enrolled literally in CI/POM/XML:

| Exact method | Required assertions |
| --- | --- |
| `upgradesTwentyThreeToTwentyFourWithPinnedChecksumAndLfHash` | PostgreSQL16; seed valid V023 ACTIVE/UNKNOWN/ENDED/FAILED/REJECTED callers, upgrade executes1; exact529 bytes/lineCRC/LF SHA/rank24 tuple; original23 history/rows/ciphertext byte-identical; Flyway validate. |
| `createsFreshTwentyFourAndRepeatsWithoutEffects` | Fresh24 and target023→024 produce same catalog; validate/pending empty; rerun executes0 and history/ACL/guard/data snapshots unchanged. |
| `changesOnlyThreeNullabilitiesAndAddsTwoValidatedChecks` | Diff complete pg_attribute/default/type/order/catalog: only3 attnotnull false; only2 named validated CHECK additions; original format/status/terminal/time checks exact; no columns/tables/indexes/FKs/functions/roles/ACL changes. |
| `allowsOnlyTerminalRejectedCallerlessTriplet` | SQL all-null accepted only REJECTED/ended_at non-null; ACTIVE/UNKNOWN/ENDED/FAILED reject23514 at caller_presence (isolate valid time shape). Existing all-non-null values valid for all5 statuses with valid times; preserve existing rejected caller row. |
| `rejectsEveryPartialNullCallerCombination` | All6 nonempty proper subsets of3 caller fields fail23514 caller_shape even REJECTED; all-null and all-non-null pass where permitted. Use transaction/savepoint isolation per attempted insert so one failure cannot hide others. |
| `preservesNonnullCallerFormatChecks` | Non-null malformed ciphertext, uppercase/wrong-length HMAC, empty/blank/over64 mask each fail23514 at original named check with a full triplet. Original valid envelope/HMAC/mask accepted; null does not bypass partial shape. |
| `preservesTerminalTimesAndAbsorbingPartyGuard` | REJECTED ended_at NULL fails terminal_shape; ENDED/FAILED missing end and ACTIVE/UNKNOWN non-null end still fail; end<start/bridge<start/record-end<record-start fail time_order. Callerless prestart rejection has started NULL/end non-null/authoritative NULL. Owner-role NULL↔non-null caller mutations fail P0001 CALL_RECORD_PARTIES_IMMUTABLE; terminal status/end/revision rewrite fails existing guard; runtime caller UPDATE fails42501. |
| `preservesIndexesForeignKeysAndAllRuntimePrivileges` | Before/after exact452 ACL tuples, grants/grantors/options/roles/memberships/owners/proacl/functions/triggers/index definitions/FK action/timing equality; SELECT/INSERT allowed to ivr_role; caller UPDATE/DDL/foreign DML/row locks/delete denied; trusted active-caller/task uniqueness unchanged; no migration grant/role change. In a separate disposable topology scenario, §5.1 PA25-before-LOGIN apply/check succeeds; provision only fixture's external three-edge LOGIN then require unchanged PA25 apply/check topology rejection with no repair/mutation. |
| `requiresRealCallAndSessionParentsForFrozenRejection` | Valid service callerless session+terminal call+decision succeed with identical call/session; decision missing call/session fails23503 named immediate FK; missing session on call fails fk_call_record_session. Decision mutation/delete fails append-only; callerless never gets reservation or dial decision through service. Also perform §2.4 adversarial direct-ivr_role commits: no-decision/alternate-end-reason/trusted-session/incompatible-decision cases structurally succeed and read-only scan detects them. This documents R6, not reciprocal/schema origin enforcement. No loosened parent/grant or new method. |
| `rollsBackEntireV024OnInjectedMigrationFault` | On V023 seeded database, execute exact V024 plus injected failure inside disposable test migration transaction; all three notnull bits and original catalog/ACL/history/data restored, no024 success row; original V024 then succeeds once. Altered byte/resource/checksum/history/current inverse/ACL negative probes fail without repair in existing/new boundary/provisioning methods. |

Additional assertions live inside already-listed methods (no added existing methods): Web callerless method authenticates before bind and distinguishes401/403/503 from verified200; semantics fingerprint method uses explicit null caller/subject/binding, accessHMAC remains required and absent from persisted payload. Service replay/conflict methods assert zero mutable-owner calls for callerless; repository prepared-query test asserts three explicit SQL NULL parties and terminal ended_at, never a fabricated caller lock. `serializesSameCallSameIdentityToOneDecision` and `rejectsConcurrentSameCallDifferentIdentity` run callerless/callerless and both callerless/trusted winner orders. Rollback SQL/cipher/audit tests include callerless parents with whole rollback and bounded no-write uncertain-commit recovery. Codec tests prove no callee in callerless envelope and validate canonical null identity/projection. No test changes trust semantics to make a missing verifier a normal decision.

`freezesAndReplaysVerifiedCallerlessRejectionWithRealParents` asserts the fresh session is inserted already REJECTED, not an UPDATE transition justified by docs14 §4.24, with identical authenticated call/session/node/protocol/access facts throughout. `forbidsUnapprovedWritesProvidersAndSensitiveProjections` inventories the sole authorized callerless service/repository path; direct-role probes are test-only adversaries. The existing planned ACL schema/configuration/transaction methods contain §5.1 sequencing/PA25 topology negatives and credential revalidation. No extra annotations or method/class count are needed for F1–F3.

## 9. Slice and validation gates

### 9.1 Proposed S1 — complete trusted inbound decision transaction

**One behavioral slice**, contingent on accepted plan and Controller implementation authorization. Implement the whole exact resolve operation, including trust/body boundary, session/subject identity and frozen replay, ordered normal outcomes, conditional claim/link/reservation/savepoint, encryption/redaction and all tests/build evidence in §§7–8. All paths in the closed §7 union belong to S1, including V024/schema evidence and current inventory lockstep; no layer-only or file-owner sub-slices and no later activation/direct/event functionality.

Why its own implementation/review gate: the smallest independently correct deliverable is the complete operation; replay ordering and current-call creation determine the same transaction that must claim/reserve/freeze. Separately exposing a non-dial placeholder for a dial-eligible task, or shipping claim before reservation, would violate the frozen contract. Owner collaborators are small parts of that behavior, not independent deliverables. Review must trace real service SQL/role/savepoint paths and adversarial concurrency, not approve interfaces in isolation. After implementation return, stop for independent code review and Controller adjudication; no self-approval or automatic later gate.

### 9.2 Exact commands after implementation, not run in this plan gate

Prerequisites: repo-pinned Temurin 21.0.13+9, Maven wrapper 3.9.9, Node 22.23.4, Docker with PostgreSQL16 container support and cached/available locked dependencies. Test providers/credentials are disposable test inputs, never production secrets. Run on a fresh evidence workspace so stale XML cannot pass; record command, tool versions, exit status, elapsed time and report/log paths. Do not mutate metadata, stage, commit or fetch as part of these commands.

```bash
python3 -B -m unittest discover -s .github/scripts -p 'test_ci_validation.py'
(cd backend && ./mvnw -B -ntp -Dtest=IvrInboundResolveWebTests,IvrInboundResolveConfigurationTests,IvrInboundResolveBoundaryTests,IvrInboundResolveServiceTests,IvrInboundResolveSemanticsTests,IvrInboundDecisionCodecTests,JooqIvrInboundResolveRepositoryTests,IvrSubjectIdentityTests,IvrCallUsageReservationTests test)
(cd backend && ./mvnw -B -ntp -Dtest=ModuleBoundaryTests,CustomerOutboundCallTaskBoundaryTests,CustomerOutboundCallTasksWebTests,CustomerOutboundCallTaskConfigurationTests,CustomerOutboundCallTaskServiceTests,JooqOutboundCallTaskRepositoryTests,OutboundCallTaskSemanticsTests test)
(cd backend && ./mvnw -B -ntp -Pcontainer-smoke -Dit.test=IvrInboundResolveIT,IvrInboundResolveConcurrencyIT,IvrInboundResolveRollbackIT,IvrCallerlessRejectedCallSchemaIT verify)
(cd backend && ./mvnw -B -ntp -Pcontainer-smoke -Dit.test=CustomerOutboundCallTasksIT,CustomerOutboundCallTaskConcurrencyIT,CustomerOutboundCallTaskCancellationIT,OutboundTaskCancelIdentitySchemaIT verify)
CI_UNIT_STARTED_NS=$(date +%s%N)
export CI_UNIT_STARTED_NS
(cd backend && ./mvnw -B -ntp clean test)
python3 -B .github/scripts/ci_validation.py unit-reports
(cd backend && ./mvnw -B -ntp -Pcontainer-smoke verify)
(cd api/openapi && npm ci && npm run check:s3)
```

Full `verify` must run unfiltered 168/1478 + 65/944 with zero errors/failures/skips; focused filters are debugging evidence only. OpenAPI expected **49 operations**, surfaces **18/21/6/3/1**, zero A0/doc-map drift, lint/generate/typecheck compatibility; exact operation/components and immutable source bytes stay unchanged. No backend endpoint is inferred merely from static OpenAPI success.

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

Firewall evidence must retain exact dependency tuples, approved library/JAR counts, all existing adversarial probes (PA50 baseline 116), all original 23 migration names/checksums unchanged plus exact V024 (24 current migration resources), source-resource=JAR-resource equality, no production test-provider/private-key/secret artifacts, no newly enrolled Spring Security stack/ORM/extra DB/driver/SDK. No dependency is added, so approved runtime library inventory does not grow. Verify IVR trusted-ingress interfaces are not implemented by a packaged permissive provider; do not forbid the intentionally fail-closed unavailable adapter.

Re-run existing static security/protocol/capacity/acceptance workflow validation commands unchanged as nonregression evidence; execute their current named CI run blocks `A2 s3`, `A3 s3`, `A4 s2`, `A5 s1`, `A5 s2` from repository root after OpenAPI generation. The same extraction command above can be used with those five literal names and `cwd='.'`. PA50 records protocol s3 and acceptance s1/s2 pre-existing failures; preserve actual failure outputs/owners, do not claim a green aggregate or change their assets under PA51. Security/capacity expected existing passing fixtures remain unchanged. A new failure caused by PA51 must be resolved within the accepted allowlist or returned as a blocker.

Inventory evidence includes fresh XML per-method equality, no unexpected/missing reports, current source counts, literal CI sets, 65 explicit POM includes, no modified old test identity, method/line arithmetic and historical inverse tamper rejection. `git diff --check` and exact authored-path comparison complete evidence. If Git is needed in this managed worktree, use the Controller-provided environment only:

```bash
set -euo pipefail
: "${GIT_DIR:?Controller must supply GIT_DIR for this fresh evidence workspace}"
: "${GIT_WORK_TREE:?Controller must supply GIT_WORK_TREE for this fresh evidence workspace}"
export GIT_DIR GIT_WORK_TREE
evidence_workspace="$(pwd -P)"
test "$(realpath "$GIT_WORK_TREE")" = "$evidence_workspace"
test "$(git rev-parse --show-toplevel)" = "$evidence_workspace"
git diff --check
git status --short --untracked-files=all
```

No managed Git directory literal, `.git` pointer repair or fallback to another worktree is permitted. Missing either variable or mismatching top-level/worktree aborts before diff/status evidence. Validate this preflight positively in the fresh workspace and negatively with each variable absent and with an intentionally mismatched worktree; rejection is expected evidence, not a reason to invent metadata (`PA51-PR-F4`).

No hosted CI, production security, real telephony, provisioning or deployment pass is implied by local validation. All implementation validation remains **not run** at this plan gate.

### 9.3 Exact V024/lockstep validation commands

These are planned S1 commands, **not executed at plan gate**. The first runs schema-only evidence independently of the service. The second checks actual migration bytes against this accepted plan fence; no extraction to a production file. The full §9.2 unfiltered build then exercises every mapped legacy consumer and all new resolve behavior.

```bash
(cd backend && ./mvnw -B -ntp -Pcontainer-smoke -Dit.test=IvrCallerlessRejectedCallSchemaIT verify)
(cd backend && ./mvnw -B -ntp -Dtest=IvrInboundResolveBoundaryTests,CustomerOutboundCallTaskBoundaryTests,CustomerCatalogOfferReadAclBoundaryTests,CustomerBusinessNumberBoundaryTests,CustomerSubjectDetailBoundaryTests,CustomerEvidenceBoundaryTests,EvidenceRoleIvrAssociationAclBoundaryTests,OperationsIvrSessionReadBoundaryTests,OperationsTrialPolicyWriteBoundaryTests,OperationsAuditReadBoundaryTests,OperationsTrialPolicyReadBoundaryTests,OperationsCatalogDraftBoundaryTests,OperationsCatalogVersionBoundaryTests,OperationsLifecycleBoundaryTests,OperationsActivationReadBoundaryTests,CustomerSubjectActivationBoundaryTests,CustomerSubjectClaimBoundaryTests,CustomerOrderReadBoundaryTests,CustomerOrderCreationBoundaryTests test)
python3 -B - <<'PYV024'
from pathlib import Path
import hashlib
import re
import zlib
plan = Path('docs/gateflow/pa51-ivr-inbound-resolve-foundation-plan.md').read_text()
fences = re.findall(r'```sql\n(.*?)```', plan, re.S)
assert len(fences) == 1
sql = fences[0].encode('utf-8')
assert len(sql) == 529 and b'\r' not in sql and sql.endswith(b'RESET ROLE;\n')
assert hashlib.sha256(sql).hexdigest() == '5e2f224d9bbae17532e4722fc08fdd31e2269e57d345c680202f64e4eb8ae006'
checksum = zlib.crc32(b''.join(sql.splitlines()))
assert checksum == 4008451382 and checksum - (1 << 32) == -286515914
migration = Path('backend/src/main/resources/db/migration/V024__ivr_callerless_rejected_call.sql')
assert migration.read_bytes() == sql
rows = re.findall(r'^\| `(V0(?:0[1-9]|1[0-9]|2[0-3])__[^`]+\.sql)` \| (-?\d+) \| `([0-9a-f]{64})` \|$', plan, re.M)
assert len(rows) == 23 and len({row[0] for row in rows}) == 23
for name, expected_crc, expected_sha in rows:
    original = (migration.parent / name).read_bytes().replace(b'\r\n', b'\n')
    actual_crc = zlib.crc32(b''.join(original.splitlines()))
    if actual_crc >= 1 << 31:
        actual_crc -= 1 << 32
    assert actual_crc == int(expected_crc)
    assert hashlib.sha256(original).hexdigest() == expected_sha
assert len(list(migration.parent.glob('V*.sql'))) == 24
print('V024 exact fence/file and immutable23/current24 checksum inventory verified')
PYV024
```

Retain a pre-S1 raw-byte SHA256 manifest of all23 existing migrations and compare after S1 as well as the independent LF/line checks above: LF normalization alone is not evidence of byte-for-byte immutability. Fresh23→24, fresh24/repeat0, fault rollback, callerless/nonnull/partial-null/time/format/ACL/FK/immutable/replay cases in §8.4 are mandatory. No availability-driven skip, no changing historical target23 to latest indiscriminately. Unavailable Docker/dependencies are failed/not-run evidence with owner, never green evidence. Boundary inverse negative probes must include V024 missing/duplicate/name/checksum, tampered predecessor outside allowed hunks and altered/duplicated inverse hunk; current CI/JAR exact resource count/equality must fail for each corresponding mutation.

## 10. Docs decision, questions and residual owners

Docs decision: canonical API/OpenAPI and all design inputs except directly necessary docs14 call-record errata (§7.5) remain unchanged. Add current PA51 sections to backend README and PA25 runbook without rewriting or repinning historical overlays. This plan records the full application transaction. Controller owns any future status/evidence log, not this planning agent. No implementation artifacts, review files or Controller amendment are authorized now.

| ID / classification | Risk, question or disposition | Owner / destination |
| --- | --- | --- |
| B1 — RESOLVED IN PLAN, evidence pending | Exact V024 structurally permits all-null callers only for terminal REJECTED shape, while retaining full non-null callers. Verified origin/identical real session/call/frozen decision is enforced by the sole authorized resolve application transaction, not V024 or reciprocal FKs; §§2/7.5/8.4 and R6 classify/probe the remaining direct-role capability. | Backend/Database/CI → S1 implementation and independent review; no migration/test execution claimed. |
| Q1 — external deployment input, fail closed | mTLS/verified service mapping, signature/body binding, node/line attribution, canonical caller/access/entry facts, certificate/nonce/window policy and verified audit service UUID. Test fakes prove the application seam only. | IVR/Security/Platform → Q7/Q15/Q25 deployment contract; absent capability gives no authorization. |
| Q2 — external approved policy input, typed no-dial | Current consent/prompt tuple, allocation code/version, positive bounds and authorization-start cutoff are not selected here. Unknown/unapproved values map through existing typed denial; no arbitrary default. | Product/Finance/Entitlement + IVR/Backend → Q5/Q25 approved owner configuration. |
| Q3 — external infrastructure prerequisite, fail closed | Compatible D06 number cipher, independent canonical-number HMAC key/domain and D08 decision payload cipher/key versions, exact-three-role inbound LOGIN and TLS/pg_hba. No production provisioning in PA51. | Security/Database/SRE → deployment readiness/key custody; missing inputs keep feature unavailable. |
| R1 — residual protocol capability, not PA51 implementation | A committed authorization/replay is not evidence that the actual switch persists one B-leg or honors its cutoff. No actual dial or redial-proof claim. | IVR/Telephony → Q28 durable-callId switch integration/real-line acceptance. |
| R2 — existing cooperating-writer contract | Correct serial orders require lifecycle/task/call writers to honor the shared caller/number/subject/access namespaces. Tests cover current cooperating writers; unknown external writers are not silently safe. | IVR/Subject/Activation/Organization/Database → release integration gate; unsupported writer is fail-closed/blocking deployment evidence. |
| R3 — evidence/inventory maintenance | Historical manifest/inverse chains and current method counts are strict; an unexpected affected path is a plan amendment, not an allowlist exception. | Backend/CI + Controller → implementation review, exact reconstructed-predecessor evidence. |
| R4 — inherited validator drift | PA50 protocol/acceptance frozen-input failures remain separate, visible failed evidence, not an excuse to weaken PA51 runtime gates. | Protocol/Data and Acceptance/spec owners → their existing reconciliation work units. |
| R5 — uncertain commit and crypto retention | Response loss may return 503 until read-only reconciliation can verify the stored first decision; old key versions must remain decryptable. Never resend a mutation or reseal current state to mask uncertainty. | Backend/Database/Security/SRE → implementation tests and deployment key-retention/runbook input. |
| R6 — accepted application-only callerless invariant / noncooperating direct writer | Unchanged ivr_role INSERT and one-way FKs allow callerless no-decision/incompatible rows; structural V024 cannot attest origin. DefaultIvrInboundResolveService is sole authorized callerless writer and enforces identical real session/call/decision atomically. §2.4 direct-role commit/scan evidence documents—not closes—the capability; even a clean scan cannot authenticate a forged compatible triplet. No new trigger/table/role/ACL or scanner service. | Backend/IVR own runtime verifier/codec/transaction/write-path enforcement; Database/IVR/Backend own external-writer inventory and nonzero/unknown-scan triage → release integration gate. Database/SRE own bounded read-only runbook execution/completeness evidence. Unapproved writer or unresolved scan blocks deployment, not this authorized plan disposition. |
| R7 — PA25/separate-LOGIN topology sequencing | PA25 twelve-edge graph excludes the separate PA51 LOGIN's three edges; apply/check after that provisioning is expected topology rejection, not a green credential gate. §5.1 preserves pre-provisioning PA25 evidence and assigns PA51 credential admission/revalidation to application startup/current transaction. | Database/SRE/Platform + Backend → deployment sequencing/negative evidence and credential-readiness gate; never relax PA25 topology/ACLs. |

**Stop condition:** READY FOR PLAN REVIEW is not acceptance, approval or implementation. Stop after this plan and cumulative fix artifact. No source/test/build/docs14/migration/ACL/Controller edits, subagents, staging/commit/PR/external actions or implementation gate entry. Fresh independent review and Controller adjudication remain mandatory.
