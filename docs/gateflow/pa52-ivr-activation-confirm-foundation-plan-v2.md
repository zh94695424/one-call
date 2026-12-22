# PA52 IVR activation-confirm foundation — renewed Option A plan v2

Task: `pa52-plan-v2-gpt-20261221-190627` · Gate: `plan` · Date: 2026-12-21.

Branch: `codex/pa52-ivr-activation-confirm-foundation`; inspected starting HEAD
`64fa3ede1764bc98c9d71554da673c1153bea1e6`; accepted main base
`212eb6e9982391055c8409e22e3f985b840d6703`.

**Outcome: planned, not implemented or reviewed.** Option A closes the former
owner/credential feasibility blocker. This document proposes one executable
behavior slice; it does not accept its own plan, transition a gate, provision a
credential, or claim any implementation validation. Inspection was read-only
except creation of this artifact and disposable `/tmp` notes. The existing
untracked `.codex` entry is not task output and must not be staged or changed.

Plan-only fix-2 (`pa52-plan-v2-fix2-gpt-20261221-201314`) starts at
`1fdaacfa028b907ff122f15b9c6fe1b68c9f70c0`. Control accepted PA52-S1-B1 and
selected exactly one additional S1 existing path: the shared Decision declaration.
The original inspection/base above and all historical artifacts remain evidence;
this amendment neither implements S1 nor claims re-review or acceptance.

Plan-only fix-3 (`pa52-plan-v2-fix3-gpt-20261221-203337`) starts at
`47fe27b16bdcaae7c93906be5db7b79dc5adfd79`. Control's accepted PA52-S1-B2
intake at `docs/gateflow/project-execution-control.md:537` adds exactly the
existing CustomerBoundaryFilter path as item23. The fix-3 closure was60; original
inspection/base, fix-1/fix-2, reviews and blocked S1 evidence remain immutable.
That historical amendment authored only the binding plan and new fix-3 evidence;
no S1 implementation, validation pass or acceptance was claimed.

Plan-only fix-4 (`pa52-plan-v2-fix4-gpt-20261221-210706`) starts at
`0590a0e5323c44a8c81ebaf432f0d67b6a5d23f9`, against frozen pre-fix-4 plan
LF SHA256 `d7fa67879fc2b5a0c1a6cf16140d777893bb8b888140e66045eca0333f4b7a16`.
Control's accepted PA52-S1-B3 intake at
`docs/gateflow/project-execution-control.md:641` supersedes the former claim
that the central adapter alone permits read-only downstream consumers. Seven
existing tests independently assert live totals; all seven require the exact
bounded amendments in §9.2.1 and become items24–30. The current closure is
**67 = 30 existing + 21 new production Java + 15 new test/support + 1 report**;
§9.3 has32 witnesses =30 changed-existing +2 immutable controls, with all25 prior
values unchanged. Final inventories and all94 proposed new method identities
are unchanged. That amendment authored only this plan and new fix-4 evidence;
no source/test/POM/CI/current-doc/control/history edit, S1 validation, acceptance,
implementation resumption or review entry was authorized by it.

Plan-only fix-5 (`pa52-plan-v2-fix5-gpt-20261221-213619`) starts at
`3a96bbebd1a4f49decc151262b1dd153ab998c52`, against frozen pre-fix-5 LF SHA256
`340f2b452c4942d65ac360ee758df582c2f364b839c781b5b8b22f41de9d56aa`.
Control's accepted PA52-S1-B4 at
`docs/gateflow/project-execution-control.md:724` requires item15's direct live
workflow assertion to advance with §9.1. Section9.2.2 now pins its complete
adapter-plus-live-literal file, not an ambiguous isolated intermediate. OQ-A is
resolved by exactly four live string updates. OQ-B remains a hard requirement:
compose the exact21 PA52 production paths before PA51 sets; Backend/CI/Controller
own the deferred S1 native proof, not a waiver. B1/B2/B3 closures remain intact.
Only this plan and new fix-5 evidence are authored in this gate; no implementation,
validation, acceptance, review entry or external action is authorized. Scope
remains67 paths/32 witnesses and all existing final inventory/identity totals.

Plan-only fix-6 (`pa52-plan-v2-fix6-gpt-20261221-220700`) starts at
`ea97c5645a21134d90f65798ce918ba343ff37ef`, against pre-fix LF SHA256
`4d394c300612efe96fd2ea8ec173855e65dd0f89958dcbe413e7dff3bb464045`.
Control's accepted PA52-S1-B5 at
`docs/gateflow/project-execution-control.md:851` establishes missing application
query authority, not missing schema or privileges. Sections3.2/4.3 now authorize
one bounded current-binding risk SELECT under the existing IVR grant. No public
subject seam, existing source path or historical inverse gains an edit. Closure
stays67/30/32 and94 proposed methods; §§9.2.1/9.2.2 remain byte-identical.
This amendment and its fix-6 evidence are plan-only, not S1 or acceptance.

## 1. Binding goal, alignment and boundaries

Implement only `confirmIvrActivation`, exactly
`POST /api/v1/ivr/calls/{callId}/activation-confirmations`. A verified explicit
key-1 confirmation of the original `GUIDE_ACTIVATION` call atomically records
current consent, activates internally if allowed, invokes the existing first
trial function once, and freezes the same call's `ACTIVATION_NEXT_ACTION`.
Task claim, reciprocal call linkage and reservation occur only if the shared
post-activation selector authorizes them. Replay returns the first immutable
decision before mutable effects; changed identity or semantics does not disclose
that result. Expected post-activation denial retains activation/trial but no
tentative dial authorization; technical failure rolls everything back.

Binding authority is
`docs/gateflow/project-execution-control.md:165` (renewed Option A), together with
the original success signals at `docs/gateflow/project-execution-control.md:51`.
The earlier restriction against a new owner application seam or changed IVR
credential topology is superseded **only** to the following extent:

1. A narrow `activation_consent` public interface uses the existing IVR physical
   connection/outer transaction, `Propagation.MANDATORY`, connection/transaction
   witnesses, literal `SET LOCAL ROLE activation_consent_role`, and literal
   restoration to `ivr_role`; restoration failure poisons the transaction.
2. The dedicated IVR LOGIN has exactly four reachable existing roles:
   `ivr_role`, `subject_number_role`, `entitlement_metering_role`,
   `activation_consent_role`. Exactly one SET membership is added to the existing
   three-edge credential. Missing, extra, admin, inherited, unsafe-attribute,
   ownership or direct-object privilege drift remains fail-closed.
3. Trial issuance uses existing V006 `issue_first_trial` under
   `entitlement_metering_role`, action `IVR_CONFIRM`, on that same transaction.
   Neither the customer activation pool nor its `ACTIVATION` invocation is reused.
4. Public OpenAPI/docs16 govern wire outcomes: missing/stale/invalid **current**
   confirmation content is `200 GUIDE_ACTIVATION/CONSENT_REQUIRED`; a
   domain-forbidden confirmation is `200 REJECT/CONFIRMATION_NOT_ALLOWED`;
   identity/fingerprint conflicts remain `409 SESSION_IDENTITY_MISMATCH`.

Non-goals: production mTLS/signature/nonce-window implementations, KMS/key/cipher
custody, provider SDKs, real switch/B-leg/recording/settlement, payment, sharing,
other IVR operations, Redis, new orchestration or approval infrastructure, and
**any** new table, column, database role, SQL function or migration. V001–V024
remain byte-identical; no V025. No production keys, policy contents, durations,
allocation amounts or deployment identities are supplied by this work.

Goal/design alignment: PostgreSQL remains the authority; application interfaces
preserve module ownership; two purpose-specific decisions coexist without
rewriting resolve; all effects use one existing transaction manager/data source;
the only credential expansion is the authorized membership. Control's accepted
OQ-2 clarification explicitly authorizes extracting PA51's existing shared
task/access/entitlement selection block into `IvrCallActionSelector` as reuse
under the renewed goal, to avoid a second routing implementation. This is not
further goal expansion or a new workflow framework. No independent consent/trial
endpoint is introduced; PA51 regression and exact finite-inverse obligations
remain binding.

### 1.1 Direct evidence and design consequences

All references are repository-local evidence, not command-execution claims.

| Evidence | Consequence |
| --- | --- |
| `docs/12-technology-stack-and-system-architecture.md:22`, `docs/12-technology-stack-and-system-architecture.md:290` (§9.1) | Explicit IVR confirmation may activate an unowned subject and grant one trial; never create a login/real-name/ownership claim. |
| `docs/13-ivr-call-task-and-inbound-design.md:211`, `docs/13-ivr-call-task-and-inbound-design.md:224` | Re-decide the same call after activation; never re-resolve or skip current task/entitlement checks. |
| `api/openapi/onecall-v1.openapi.yaml:3171`, `api/openapi/onecall-v1.openapi.yaml:6830` | Exact route, closed six-field request, event identity, normal denial projection. |
| `api/openapi/onecall-v1.openapi.yaml:6673`, `docs/16-production-ivr-protocol-spec.md:50`, `docs/16-production-ivr-protocol-spec.md:180` | Reuse `IvrDecision`; activation-confirm request/decision identities are already frozen. |
| `docs/14-production-data-model-and-flyway-schema-spec.md:3084`, `docs/14-production-data-model-and-flyway-schema-spec.md:3258` | Global lock order, replay ordering, owner-only activation, phase-B savepoint and retained activation/trial. |
| `docs/14-production-data-model-and-flyway-schema-spec.md:3711`, `docs/14-production-data-model-and-flyway-schema-spec.md:3924` | Sole authoritative V006 issue operation; exact semantic sets and fact identities. |
| `backend/src/main/resources/db/migration/V005__ivr_task_session_call.sql:93`, `backend/src/main/resources/db/migration/V005__ivr_task_session_call.sql:354` | Existing session confirmation fields and unique call/purpose decision support this operation without DDL. |
| `backend/src/main/resources/db/migration/V007__activation_and_consent.sql:14`, `backend/src/main/resources/db/migration/V007__activation_and_consent.sql:200` | Existing consent/head/transition shapes and owner INSERT/conditional UPDATE grants suffice. |
| `backend/src/main/resources/db/migration/V006__trial_entitlement_issuance_reservation_usage.sql:185`, `backend/src/main/resources/db/migration/V006__trial_entitlement_issuance_reservation_usage.sql:641` | Function validates identity and prior trial before current policy; owner role already has needed SELECT/EXECUTE. |
| `backend/src/main/java/com/onecall/core/ivr/internal/inboundresolve/JooqIvrInboundResolveRepository.java:25`, `backend/src/main/java/com/onecall/core/ivr/internal/inboundresolve/JooqIvrInboundResolveRepository.java:59` | Extend exact-three validator to exact-four, retaining startup and per-transaction checks and same-connection witness. |
| `backend/src/main/java/com/onecall/core/activation_consent/internal/outboundtasklock/DefaultOutboundTaskActivationLock.java:21` | Proven literal owner-role switch/restore pattern, but its outbound manager is **not** reusable for the inbound transaction. |
| `backend/src/main/java/com/onecall/core/entitlement_metering/internal/activation/DefaultActivationTrialService.java:25`, `backend/src/main/java/com/onecall/core/entitlement_metering/internal/activation/DefaultActivationTrialService.java:101` | Customer collaborator is bound to the customer manager and hardcodes `ACTIVATION`; leave it unchanged. |
| `backend/src/main/java/com/onecall/core/ivr/internal/inboundresolve/IvrInboundPersistenceConfiguration.java:44`, `backend/src/main/java/com/onecall/core/ivr/internal/inboundresolve/DefaultIvrInboundResolveService.java:42` | Existing two templates provide bounded write and read-only reconciliation transactions; no second pool. |
| `backend/src/main/java/com/onecall/core/ivr/internal/inboundresolve/IvrInboundDecisionCodec.java:17`, `backend/src/main/java/com/onecall/core/ivr/internal/inboundresolve/IvrInboundDecisionCodec.java:49` | Preserve resolve envelope bytes/API; add separate purpose-checked confirmation overloads. |
| `backend/src/main/java/com/onecall/core/ivr/internal/inboundresolve/JooqIvrInboundResolveRepository.java:159` | Existing prepared database-time claim/link SQL is the shared selector's implementation, not a new task writer. |
| `backend/src/test/java/com/onecall/archtests/architecture/IvrInboundResolveBoundaryTests.java:212`, `backend/src/test/java/com/onecall/archtests/architecture/CustomerCatalogOfferReadAclBoundaryTests.java:134` | Introduce a finite PA52 inverse ahead of PA51; do not replace historical hashes with current hashes. |
| `.github/workflows/ci.yml:3058`, `.github/workflows/ci.yml:3420`, `.github/scripts/ci_validation.py:25`, `.github/scripts/test_ci_validation.py:431` | Exact source/CI/POM/XML and decoded-body inventories change in lockstep. |
| `docs/operations/pa25-production-database-identity-provisioning-runbook.md:148`, `backend/README.md:291` | Add a new current overlay, preserving PA51 sections and PA25's separate fixed topology oracle. |
| `docs/gateflow/pa51-ivr-inbound-resolve-foundation-final-closeout.md:30` | Historical passing evidence: unit 168/1478, integration 65/944; not a PA52 test result. |

The blocked report remains immutable at
`docs/gateflow/pa52-ivr-activation-confirm-foundation-plan.md`, SHA256
`5babdc1ced6ee4776612d2a5fa58ffeb58db5a174166ddeece6e870ce24dd3df`.
Its B1 is resolved by renewed scope, not by pretending the old collaborator was
compatible. No historical PA51 plan, implementation, failure, review or closeout
artifact is an implementation write target.

## 2. Slice decision and gate cost

Recommend **one slice S1: verified confirmation through committed re-decision**.
The behavior increment is exactly one already-frozen operation. Admission alone,
an owner seam alone, a role change alone or trial-only code cannot meet its atomic
success signal and is unsafe to expose independently. Splitting by module/role
would multiply integration boundaries without delivering independently correct
behavior. Within S1, author in dependency order: public records/wiring and owner
operations; replay and transaction algorithm; shared selector/web projection;
PostgreSQL evidence and exact inventory closure. These are work steps, not gates.

S1 bears one implementation/evidence run and one independent A/B code-review
gate; the whole work unit still bears plan review, aggregate A/B review, PR
review and final closeout in Gateflow's normal order. Full native verification
is required despite its historical multi-hour cost. A second slice would add
another implementation/review/verification cycle with no safe standalone
business increment. No PA52 threshold override is assumed. This artifact stops
at plan; it does not initiate any of those gates.

## 3. Canonical boundary and frozen projections

### 3.1 Request and trusted invocation

Only POST on the exact raw/context-relative path is admitted, with one nonempty
callId segment, no query, suffix, trailing slash, matrix parameter, duplicated
slash, encoded slash/backslash, alternate encoded spelling, or path traversal.
The segment is canonical valid UTF-8 text, 1–128 Unicode code points, nonblank,
NUL-free; reject ambiguous container/raw-path decoding rather than normalize it.
Decode the segment exactly once with a reporting UTF-8 decoder, and require its
raw spelling to equal RFC3986 path-segment encoding of that decoded value
(uppercase percent hex, unreserved characters literal). Reject decoded slash,
backslash, semicolon and standalone `.`/`..`; percent double-encoding must not
reach another decoding pass. Compare the decoded callId with the verified and
persisted callId, never with a differently normalized path. Ordinary canonical
percent-encoded non-ASCII text remains valid within the code-point bound.
Retain exact resolve admission. All other IVR paths/methods remain 404, not a
fallback to customer/employee authentication or another operation. ERROR dispatch
from either admitted route is sanitized for default/custom error paths.

The production REQUEST chain is IVR `HIGHEST_PRECEDENCE` first, then global
CustomerBoundaryFilter `HIGHEST_PRECEDENCE + 1`. After the IVR filter's exact
route validation, complete-envelope verification, binding and typed admission,
the customer filter must pass only the exact confirmation route onward without
customer authentication. Preserve its existing exact resolve bypass verbatim.
The new bypass independently requires REQUEST dispatch, POST, canonical context
path, exact raw request URI/decoded servlet-path agreement, one canonical UTF-8
callId segment and a null query (even an empty query is forbidden), per the exact
§9.2 insertion. It does not confer IVR authentication: only the higher-order IVR
filter may admit an invocation, and the controller still requires its private
typed wrapper. No `/api/v1/ivr/**` exemption, customer bearer fallback, trusted
request-attribute marker, dependency on IVR internals or filter-order change.
No body/header/provider work is duplicated in the customer filter; invalid or
noncanonical routes never take its bypass. All existing customer, operations,
public route, authentication, admission and error behavior stays unchanged.

The complete body is at most 8192 bytes. Authenticate the bounded complete
envelope **before binding**, retaining the PA51 `null` complete-body sentinel for
oversized requests (never authenticate a prefix). Require the existing single
signature/timestamp/nonce header shape; timestamp max 64 and nonce max 128 text
characters. Actual cryptographic verification/nonce freshness remains an external
verified-provider obligation. Do not implement it or trust request attributes,
headers identifying caller/node, bearer audiences, or DTO-supplied identities.

The body is exactly this closed object, with all six properties required and
string typed, duplicate-property detection, strict UTF-8/surrogate validation,
and no trailing JSON token:

```json
{"eventId":"<1..128>","policyCode":"<1..64>","policyVersion":"<1..64>","promptVersion":"<1..64>","contentSha256":"<64 lowercase hex>","decision":"ACCEPT"}
```

No body callId, sessionId, protocolVersion, purpose, caller, binding, subject,
key, allocation input or callee is allowed. No trimming/coercion/case folding/
Unicode normalization/defaulting. Structural missing/null/non-string/unknown/
duplicate fields, malformed JSON/UTF-8, and oversize bodies map to 422
`VALIDATION_FAILED`. After closed structural binding, apply docs/14 §9.11 step 1's
operation-specific exception: a blank or over-128-character string `eventId`
maps to 400 `IVR_ARGUMENT_INVALID` before idempotency_begin or any domain effect.
That explicit eventId rule takes precedence over docs16's general closed-schema
length mapping; missing/null/non-string eventId remains structural 422.
All other closed-schema type/length failures (including policyCode, policyVersion
and promptVersion outside 1–64), a contentSha256 not matching `^[0-9a-f]{64}$`, and
any string `decision` other than `ACCEPT` map to 422 `VALIDATION_FAILED`, under
OpenAPI/docs16 wire authority (docs16 §1 unknown-enum rule and §4 error mapping).
Do not inherit PA51 resolve's enum-as-400 behavior for this separate binder or
invent a blanket nonblank/semantic-400 rule for the other body strings. A
schema-valid policy/prompt/digest that does not match **current server
policy/content** is a normal 200 `GUIDE_ACTIVATION/CONSENT_REQUIRED`, not malformed
input; missing/stale current content does not make an absent required field legal.

Add a separate `IvrActivationConfirmProviders.TrustedConfirmationVerifier` with
`verify(HttpServletRequest, byte[] completeBody)` returning the existing typed
Available/Denied/Unavailable result family. Its `VerifiedConfirmation` contains:

* `IvrInboundProviders.VerifiedFacts line` (serviceId, trusted caller observation,
  canonical caller/type and access number, enrolled node, entryMode, authenticated
  callId/protocolVersion/promptVersion);
* canonical `UUID sessionId`, canonical `UUID confirmedSubjectId` (the latter
  may be null only for a verified callerless forbidden branch);
* `String confirmationKey`, `String confirmationContent` attested against the
  same complete signed body/call and prompt. Exact successful mapping:
  key `"1"`, content equal to body `contentSha256`, body decision `"ACCEPT"`.

This adapter is a trust contract, not an implemented production adapter. Never
infer that a key was pressed merely because the body says ACCEPT. Missing,
ambiguous, unavailable or internally inconsistent provider output is 503;
provider-denied UNAUTHENTICATED/FORBIDDEN/RATE_LIMITED is 401/403/429. A verified
non-key-1 observation is a domain-forbidden confirmation, not consent. Verified
callerless confirmation cannot activate; with an existing compatible call it
returns the forbidden decision without creating a caller/subject. An identity
mismatch to an existing captured trusted call is 409. No confirmation operation
calls `findOrCreate`; subject identity is discovered, never manufactured here.

All invocation/request/provider/owner records override `toString` to a constant
redacted label. The servlet filter stores a private verified wrapper appropriate
to the selected route; overloaded accessors reject fabricated wrappers. Extend
the filter's constructor and its two existing test callers explicitly; do not
leave a legacy constructor that bypasses confirmation verification.

### 3.2 Identity and fingerprint bytes

The event key is exactly `platform` scope `IVR_CONFIRM`, key = unmodified eventId.
The decision key is `(callId, ACTIVATION_NEXT_ACTION)`. Event IDs are globally
unique within that scope, including across calls. A different call/session under
an already used event is a conflict. Do not concatenate/truncate/randomize keys.

Confirmation fingerprint = lowercase SHA256 over **UTF-8, no BOM/no newline** of
the canonical JSON object with exactly these 15 keys, sorted by Java/UTF-16
lexicographic key order:

```text
accessNumberHmac, callId, callerBindingId, callerNumberHmac,
confirmationContent, confirmationKey, confirmedSubjectId, nodeId,
policyCode, policyVersion, promptVersion, protocolVersion, purpose,
sessionId, subjectId
```

The field list has cardinality15, with no additional implicit field.
`purpose = ACTIVATION_NEXT_ACTION`; protocol/node
come from the verified invocation and captured session; sessionId is the
captured UUID; subjectId and callerBindingId are the current discovered captured
identity (explicit JSON null where absent); confirmedSubjectId is the verified
candidate subject, equal to subjectId on an eligible first request. It is **not**
read from the mutable `confirmed_subject_id` column, which changes after success.
confirmationContent is the exact validated body digest string attested by the
verifier; confirmationKey is the attested key string. policy/prompt come from
the request, so changing them conflicts even if both are now stale. UUIDs are
lowercase canonical text. The canonical serializer is the existing string/null
subset of `OutboundCallTaskSemantics.canonical` (sorted objects, JSON escaping,
no whitespace); no numeric or floating-point field is introduced.

Caller/access HMACs come only from the existing independent `NumberIndex`, using
the authenticated canonical normalized numbers. Require 64 lowercase hex and
available provider. `accessNumberHmac` is ephemeral: never put it in an envelope,
row, audit, Outbox, log, error or response. Same mask/different access number must
conflict. Do not replace the fingerprint input with a display mask.

Exclude eventId, trace/request/network timestamps, serviceId, generated consent/
transition/decision/grant IDs, task/reservation IDs, policy-row UUID, balances,
activation/session mutable status and revisions. `decision=ACCEPT` is a validated
constant and is not a sixteenth field. ServiceId and entryMode are independently
bound in the encrypted confirmation identity, not added to the frozen §10.17
semantic set. Pin serviceId at first confirmation; replay with a changed service
or entryMode conflicts. The original resolve envelope already binds its node,
entryMode, session, caller, subject, binding and protocol, but does not persist
serviceId; do not claim to recover a nonexistent original serviceId from it.
The ingress owner is responsible for enrolled service-to-node/call attribution.

Before disclosing any stored decision, compare verified call/session/node/
protocol, caller trust/canonical HMAC/access identity, parent equality, current
active binding/risk and confirmed-subject equality. Verify the original resolve
fingerprint using its **original** command/session/entry identity, and open its
original encrypted envelope to establish the captured binding. Replacement,
revocation, disabled binding or rebinding conflicts before response disclosure;
activation suspension is mutable state, not a replay fingerprint input. The
original resolve prompt is immutable; a fresh request with stale/different
prompt is consent-required, while changing a prompt after a frozen confirmation
conflicts. Missing parents/subject or inconsistent parent links is generic 409
without creating a new call. Confirmed session without a matching confirmation
decision is an integrity failure, 503 with no mutation.

**B5 current-risk gate (normative precedence).** Current risk means any V003
`OPEN` row for the exact currently discovered, captured ACTIVE caller binding;
all three risk types (`RECYCLED`, `CONFLICT`, `MANUAL_REVIEW`) block equally.
No rows, or only `CLEARED` rows, pass this gate; clearing one row does not pass
while another is OPEN. Do not infer risk from ACTIVE, from a latest timestamp,
from the original resolve decision, or from activation status. This is the
current caller-binding gate, not the all-binding customer subject-read policy.
It neither scans other subjects/bindings nor claims to authorize them.

After trust/structural validation, precedence is: (1) missing/inconsistent
parents or changed trusted/captured/current identity, including disabled,
replaced, revoked or rebound binding, gives generic409
`SESSION_IDENTITY_MISMATCH`; (2) for that validated binding, the exact §4.3 risk
read must succeed and return false; true gives the same generic409, on both
fresh and replay attempts; (3) only then compare event/decision fingerprints
and return immutable replay/complete a NEW alias; (4) only an otherwise fresh
request reaches domain refusals, current content, activation/trial or selector
effects. OPEN is a current-eligibility refusal before the decision algorithm,
not a new frozen REJECT, not a new Problem code, and not permission to replace
or redact an existing decision. Thus an OPEN attempt writes no receipt, decision,
session guidance, consent, trial, audit or Outbox and exposes no stored payload.
Changed event content plus OPEN still gives generic409 without opening the
confirmation envelope. Identity/cipher/SQL inputs that cannot be validated fail
closed503 rather than assuming a risk-free binding. A valid callerless forbidden
origin has no binding: skip this query only after proving that exact parent
shape, then retain the existing decision-only forbidden path.

Once OPEN is cleared, an identical retry may again replay the original immutable
decision (including its original expired cutoff); clearance never renews it.
Later activation suspension still does not suppress an otherwise eligible
replay. Risk is a live gate, never a sixteenth fingerprint field, stored identity
field, response key or persisted risk snapshot. No confirmation payload may
be opened and no full callee may be projected or disclosed before this gate
passes. Original resolve identity verification remains necessary; its internal
open may inspect only the captured identity/origin, never disclose its payload.

Owner fingerprints use the same canonical byte rules:

* Consent: exact §10.17 set `{accountId:null,action:"ACCEPT",channel:"IVR",
  eventDomain:"IVR_CONFIRM",policyCode,policyVersion,promptVersion,
  purpose:"SERVICE_ACTIVATION",sourceRef:"ivr-session:"+sessionId,
  sourceType:"IVR_SESSION",subjectId}`. sourceRef is exactly 48 characters.
  Exclude eventId, content hash, snapshot hash, timestamps and generated IDs;
  content is independently checked and bound by the decision fingerprint.
* Trial: `{callId,sessionId,confirmedSubjectId,policyVersionId,policyCode,
  policyVersion,promptVersion,sourceActionDomain:"IVR_CONFIRM",
  sourceActionEventId:eventId}`. Unlike decision/consent, trial's action identity
  deliberately includes the original accepted eventId. Replays with a new event
  never reach this issuance operation a second time.
* Transition: exact §10.17 set `{accountId:null,actorEmployeeId:null,channel:"IVR",
  consentRequestFingerprint,reasonCode:"IVR_ACTIVATION_CONFIRMED",
  sourceActionDomain:"IVR_CONFIRM",sourceActionEventId:eventId,
  statusEventDomain:"ACTIVATION_STATUS",statusEventId,subjectId,toStatus:"ACTIVE"}`;
  statusEventId = `activation-status:` + activation UUID + `:` + destination revision,
  following existing `ActivationSemantics.statusEvent`. Exclude occurredAt,
  fromStatus, generated consent/transition IDs and current revisions as separate
  fingerprint inputs. The revision-bearing stable statusEventId remains included.

### 3.3 Decision, encrypted/redacted storage and Problems

All normal branches return exactly the existing closed `IvrDecision` projection:
`decisionId,callId,purpose,action,callerState,taskMatch,reasonCode,
availableRecordingSeconds,balanceAsOf,reservationId,authorizedRecordingSeconds,
authorizationExpiresAt,decisionAt`, plus `task` (explicit null or typed object).
Purpose is always `ACTIVATION_NEXT_ACTION`; action is non-null. No authorization
object is emitted: direct authorization is a non-goal. Dates are frozen UTC
`Instant` strings; seconds are nonnegative bounded integers, not recomputed on
replay. Non-dial reservation fields are explicit null. Dial task is exactly
`{taskId,businessType,calleeMasked,calleeNumber}` in the authenticated internal
response; its redacted snapshot omits calleeNumber. No internal owner IDs,
fingerprints, binding, HMAC, ciphertext, key version or policy snapshot leak.

Use one existing `IvrInboundResolveService.Decision`, action/caller/task enums
and the single `IvrDecisionDtos.internal(Decision)` →
`IvrInboundDecisionCodec.projection(Decision, boolean)` projection. Do not add a
confirmation Decision type, a duplicate DTO overload, a response-purpose rewrite,
or a second projection. `IvrDecisionDtos.java` stays read-only/outside §7; if direct
code evidence makes its modification necessary, stop with a concrete blocker.

The exact replacement record block in `IvrInboundResolveService.java` is:

```java
    record Decision(UUID decisionId, String callId, String purpose, Action action, CallerState callerState, TaskMatch taskMatch,
            String reasonCode, int availableRecordingSeconds, Instant balanceAsOf, UUID reservationId,
            Integer authorizedRecordingSeconds, Instant authorizationExpiresAt, Instant decisionAt, Task task) {
        public Decision {
            if (!"INBOUND_RESOLVE".equals(purpose) && !"ACTIVATION_NEXT_ACTION".equals(purpose)) {
                throw new IllegalArgumentException("invalid decision purpose");
            }
        }
        public Decision(UUID decisionId, String callId, Action action, CallerState callerState, TaskMatch taskMatch,
                String reasonCode, int availableRecordingSeconds, Instant balanceAsOf, UUID reservationId,
                Integer authorizedRecordingSeconds, Instant authorizationExpiresAt, Instant decisionAt, Task task) {
            this(decisionId, callId, "INBOUND_RESOLVE", action, callerState, taskMatch, reasonCode,
                    availableRecordingSeconds, balanceAsOf, reservationId, authorizedRecordingSeconds,
                    authorizationExpiresAt, decisionAt, task);
        }
        @Override public String toString() { return "Decision[redacted]"; }
    }
```

The canonical 14-argument constructor carries purpose in position three and
accepts only those two exact non-null strings (no trimming/defaulting). The old
13-argument constructor keeps its exact parameter types/order/access and delegates
to `INBOUND_RESOLVE`; the generated `purpose()` now returns the carried component.
Keep `resolve(Invocation)`, all other records/enums, and the constant redacted
`toString()` unchanged. Equality/hashCode now include purpose, so otherwise equal
cross-purpose decisions are unequal; this is intentional. No binary-serialization
or reflective record-component compatibility is claimed; existing source callers
and resolve wire/encrypted bytes must remain compatible. The legacy constructor
must not validate unrelated fields more strictly than before.

`DefaultIvrInboundResolveService.decision(...)` retains its existing 13-argument
construction and hence always produces `INBOUND_RESOLVE`, including callerless
and selector paths. Its existing nine-argument service constructor is unchanged.
`DefaultIvrActivationConfirmService` constructs this same Decision with the
14-argument constructor and explicit `ACTIVATION_NEXT_ACTION` in every fresh
normal branch. Never infer response purpose from request data or mutable state.

Extend only the authorized `IvrInboundDecisionCodec`: public
`seal(Decision, Identity, String fingerprint)` and `open(Stored, Identity)` retain
signatures and fix expected purpose to `INBOUND_RESOLVE`; new public
`sealConfirmation(Decision, ConfirmationIdentity, String fingerprint)` and
`openConfirmation(Stored, ConfirmationIdentity)` fix it to
`ACTIVATION_NEXT_ACTION`. Shared private seal/open/validation helpers take the
expected purpose explicitly; callers cannot choose a different purpose through
these public methods. `projection` rejects null/unsupported carried purpose,
then projects `decision.purpose()` unchanged; it does not pick a purpose itself.
Before any cipher seal, require carried purpose = entry-point expected purpose.
On open, validate a present textual wire purpose against the expected purpose
before constructing with the 14-argument constructor (do not decode confirmation
through the legacy default); require the same purpose in the redacted snapshot,
reprojected model, and persisted call/purpose lookup. Reject missing/null/unknown
or wrong-purpose data as sanitized integrity503, even when every other field and
hash matches. Identity conflicts still obey the existing 409 precedence.
A purpose-correct resolve seal/open must retain exactly the old envelope,
identity field set, canonical plaintext, redacted snapshot and provider purpose
`IVR_DECISION`/D08; the new decision component is already present on the wire,
not an extra field. Confirmation uses that same provider purpose/D08; domain
purpose isolation is an application invariant, not a new cipher or key scheme. Confirmation encrypted plaintext is
exactly `{identity,decision}`; identity is the existing seven identity fields
plus serviceId and confirmedSubjectId. It never includes accessNumberHmac.
Require expected purpose, row/envelope/snapshot IDs, action/reason, reservation,
decisionAt, canonical redacted-projection equality and snapshot SHA256 equality.
Extend the reason validator **only** to allow CONFIRMATION_NOT_ALLOWED for
confirmation REJECT, not arbitrary purposes. Typed identity mismatch is 409;
corrupt/inconsistent stored crypto/projection is 503. Seal/open uses existing D08
provider with positive keyVersion, envelope validation, immediate roundtrip
verification, bounded plaintext and cleared temporary arrays. Replay never
reseals or changes the authorization cutoff. Full callee may be opened only on
successful task authorization after predicates pass; never log plaintext.

Problems reuse `IvrProblemWriter`: exactly
`{type:"about:blank",title,status,code,traceId}` with fresh opaque trace UUID,
`application/problem+json`, no detail/instance/SQL/provider exception text.
Titles/statuses and no-store/Pragma/nosniff headers are unchanged. Ordering:
route 404 → provider authentication/rate denial → required header/body validation
→ provider consistency/number inputs → parent/current identity 409 → current-risk
gate (OPEN409, unavailable503) → event/
decision fingerprint 409 → fresh domain decisions → typed post-activation
decisions → technical 503. Unexpected web/programming exceptions map to sanitized
500 INTERNAL; storage/role/policy-provider/integrity failures map to 503
SERVICE_UNAVAILABLE. Do not introduce another Problem code or HTTP status.

## 4. Public owners, wiring and exact SQL authority

### 4.1 Activation-consent public seam

Add named interface `activation_consent::ivr-activation-confirmation`, with
`IvrActivationConfirmation` and package-info only. Public signatures:

```java
LockedActivation lockServiceActivation(UUID subjectId, Witness witness);
ConfirmationResult recordActivationConfirmation(
        Confirmation command, LockedActivation locked, Witness witness);
```

Nested immutable records/enums are part of that interface, not JDBC types:

* `Witness(String login,int pid,long transactionId)`;
* `LockedActivation(UUID subjectId,UUID activationId,String status,Integer revision)`;
  absent head has null id/status/revision; absence is not an invented INACTIVE row;
* `Confirmation(String eventId,String callId,UUID sessionId,UUID subjectId,
  UUID confirmedSubjectId,String sessionPromptVersion,String policyCode,
  String policyVersion,String promptVersion,String contentSha256,String decision,
  String confirmationKey,String confirmationContent)`;
* `ConfirmationResult(Outcome outcome,UUID consentRecordId,UUID confirmationAnchorId,
  String activationStatus,Integer activationRevision,UUID trialPolicyVersionId)`;
  Outcome = ACCEPTED, CONSENT_REQUIRED, CONFIRMATION_NOT_ALLOWED.

Bean `ivrActivationConfirmation` is implemented by
`DefaultIvrActivationConfirmation`, constructed only from qualifiers
`ivrInboundDataSource`, `ivrInboundDsl`, and the public `IvrActivationTrial`.
Both public methods are proxy-intercepted
`@Transactional(transactionManager="ivrInboundTransactionManager",
propagation=Propagation.MANDATORY)`. No self-invocation as a replacement for proxy
admission. No customer activation manager/template/pool or account caller is
injected. The owner configuration is persistence-profile and
`onecall.ivr-inbound.enabled=true` conditional, using the existing explicit
credential settings. No new enabled flag with unsafe defaults or new pool.

`lockServiceActivation` is rank-4, lock-only. Validate writable actual transaction,
READ_COMMITTED, non-autocommit/non-readonly bound physical connection, initial
current role ivr_role and witness `(session_user,pg_backend_pid(),txid_current())`.
Switch literally to activation_consent_role, verify connection identity and
witness/current_user again, execute prepared
`SELECT id,subject_id,status,revision FROM activation_consent.service_activation
WHERE subject_id=? FOR UPDATE`, and return the zero/one head facts. Restore
literally to ivr_role in finally and verify again. Never create an absent head in
this method. Bind the returned token to this transaction's subject/witness using
a transaction resource and afterCompletion cleanup, not a process-global cache;
record refuses a forged/stale token, new connection, manager or transaction.

`recordActivationConfirmation` verifies the already-held token at ivr_role and
calls public `IvrActivationTrial.currentPolicy(witness)` **before** switching to
activation_consent_role. Thus the nested mandatory policy read enters/exits at
ivr_role; it is not an entitlement call made while activation role is active.
The activation owner, not the IVR wrapper, compares all current content fields,
key, ACCEPT, source/subject/session prompt and digest. A typed missing/invalid
current-policy result is CONSENT_REQUIRED with no owner write. An unavailable
provider/SQL/role is technical, never disguised as stale content. Re-check the
held head without a fresh late FOR UPDATE; suspended is not activated. Token,
head or latest-ledger inconsistency is technical failure. Hold no network call
or real SDK operation inside this transaction; current providers must be local
approved immutable inputs or unavailable.

Accepted owner SQL under activation_consent_role is limited to:

1. Exact SELECTs from its own consent/head/transition tables to verify the held
   head and unique event/ledger consistency; no `SELECT *`.
2. INSERT consent with `purpose=SERVICE_ACTIVATION`, `channel=IVR`,
   `event_domain=IVR_CONFIRM`, original eventId, `action=ACCEPT`,
   `source_type=IVR_SESSION`, exact 48-character sourceRef, ivr_session_id,
   subject_id and null account/employee. Snapshot is canonical
   `{schemaVersion:1,policyCode,policyVersion,promptVersion,contentSha256,
   decision:"ACCEPT",confirmationKey:"1",confirmationContent:contentSha256}`;
   snapshot_sha256 hashes those exact bytes. No caller/access HMAC or full number.
3. If absent, INSERT head INACTIVE/revision1 with database timestamp; then
   `UPDATE ... SET status='ACTIVE',revision=revision+1,updated_at=? WHERE id=?
   AND subject_id=? AND status='INACTIVE' AND revision=?` must affect exactly one.
   INSERT one transition INACTIVE→ACTIVE, revisions n→n+1, channel IVR,
   source IVR_CONFIRM/eventId, status domain ACTIVATION_STATUS, stable statusEventId,
   null actors, reason IVR_ACTIVATION_CONFIRMED, accepted consent ID.
4. If already ACTIVE, validate latest ledger row equals head/revision/subject,
   return that transition as confirmationAnchorId; no UPDATE or duplicate
   transition. Missing/inconsistent anchor is not silently repaired. Current
   valid consent may be appended once for this fresh original call.
5. New transition calls existing `platform.outbox_append` with the registry in
   §6; no transition implies no transition Outbox. No direct Outbox table write.

All timestamps come from the same transaction's `SELECT clock_timestamp()`
sample per immutable fact, not Instant.now/client time. Preserve original
created_at; optimistic revisions must be checked. Restoration failures always
mark the bound ConnectionHolder rollback-only and throw sanitized unavailable,
even when another exception is already propagating. Suppressed diagnostics, if
retained internally, contain only typed categories. Restore failure is never a
typed business denial or a recoverable savepoint event.

### 4.2 Entitlement public seam and trial

Add named interface `entitlement_metering::ivr-activation-trial`,
`IvrActivationTrial`, with:

```java
PolicyResult currentPolicy(Witness witness);
TrialResult issueFirstTrial(TrialCommand command, Witness witness);
```

Records: Witness as above; CurrentPolicy(UUID id,int versionNo,String policyCode,
String policyVersion,String promptVersion,String contentSha256,String snapshotSha256);
PolicyResult(CurrentPolicy policy), with null policy the typed unavailable-current-
content result, not a technical exception; TrialCommand(UUID subjectId,UUID
policyVersionId,String eventId,String requestFingerprint); TrialResult(String
outcome,UUID trialGrantId,UUID entitlementGrantId,UUID entitlementBalanceId,
UUID originalPolicyVersionId,Instant firstGrantedAt). Validate every field and
outcome; never return jOOQ records or SQL exceptions publicly.

Both implementation methods are MANDATORY on ivrInboundTransactionManager and
bind the same source/dsl. Each verifies ivr_role/witness, uses literal
`SET LOCAL ROLE entitlement_metering_role`, and restores literal ivr_role with
rollback-only behavior identical to §4.1. currentPolicy performs an exact-column
SELECT of enabled/published FIRST-TRIAL policy, cardinality zero/one, validates
positive seconds/days and immutable snapshot descriptor. Reuse the same-module
`ActivationTrialPolicySnapshot` parser; additionally verify the canonical JSON
snapshot against snapshot_sha256 and reject duplicate/trailing JSON, invalid
shape and version/content disagreement. The new implementation owns that stricter
check; do not change customer parser behavior to sneak in a customer refactor.
Published metadata can contain the existing policy descriptor; no policy is
generated by this code. A missing/disabled/unpublished/stale or invalid current
descriptor yields null policy for the consent-required decision; SQL/connection
failure throws unavailable. Do not select arbitrary latest/version defaults.

Issuance SQL is exactly:

```sql
SELECT trial_grant_id,entitlement_grant_id,entitlement_balance_id,outcome,first_granted_at
FROM entitlement_metering.issue_first_trial(?,'FIRST-TRIAL',?,'IVR_CONFIRM',?,?);
```

Bind subjectId, expected current policy UUID returned through accepted consent,
original eventId and exact trial fingerprint. This is an existing SECURITY
DEFINER SQL function, not a new function or direct trial-table writer. Verify one
returned row and join/read the original trial/grant/balance under the owner role
to check IDs, subject, campaign, source identity/fingerprint, units, immutable
grant/balance relation, first-granted time and expiry. GRANTED/REPLAY/
ALREADY_GRANTED retain original IDs/times; no expiry renewal, balance reset or
second Outbox. The function reads prior trial before current policy. Do not add a
second enabled recheck after it returns. A preexisting trial from ACTIVATION or
a different IVR event gives ALREADY_GRANTED, not reissuance. A same-action changed
fingerprint gives P0001/TRIAL_ACTION_CONFLICT; inconsistent prior data gives
P0001/TRIAL_DATA_INTEGRITY; both fail closed with whole rollback (conflicting
confirmed identities detected earlier remain 409). A policy disabled between
preliminary read and the function's sole authoritative selection gives
P0001/TRIAL_POLICY_NOT_FOUND and whole rollback/503; no accepted consent or
activation survives that technical attempt. Never catch arbitrary P0001 as a
consent denial after partial owner writes.

The two new module dependency edges from IVR are
`activation_consent::ivr-activation-confirmation` and
`entitlement_metering::ivr-activation-trial`; activation_consent adds only
`entitlement_metering::ivr-activation-trial`. This is acyclic. Leave customer
ActivationTrialService, customer activation application/repositories, outbound
activation lock, migrations, and their credentials unchanged. The existing
subject discovery and usage reservation public seams remain unchanged.

### 4.3 IVR service, repository and configuration

New `IvrActivationConfirmService` nests Command (path callId plus the exact six
body fields) and Invocation (command, VerifiedConfirmation, traceId), and returns
the existing Decision type. `DefaultIvrActivationConfirmService` uses §3.3's
14-argument constructor with literal `ACTIVATION_NEXT_ACTION` for every fresh
decision and `openConfirmation` for both event and decision-key replay. Require
the carried/replayed purpose before completion, DTO projection or disclosure;
the repository lookup and persisted snapshot must agree with that purpose.
`DefaultIvrInboundResolveService` keeps its 13-argument construction/default and
the existing resolve codec entry points, always `INBOUND_RESOLVE`. No second
Decision type or DTO overload is introduced. Configuration reuses named inbound write/read
templates, source/dsl and number/phone/decision/approved-allocation providers.
Validate manager/source identity, rollbackOnCommitFailure, timeout5 seconds,
REQUIRES_NEW, READ_COMMITTED, writable/read-only pairing exactly as PA51 does.
The owner beans use MANDATORY, never REQUIRES_NEW. Unique provider count is one;
the new verifier's only production implementation is an unavailable default.
Do not register test providers by package scan or production fallback.

`JooqIvrActivationConfirmRepository` delegates existing IVR begin/restore,
advisories, own session/call/task/access/claim/link to the existing IVR repository.
It adds purpose-specific decision SELECT/INSERT, exact session confirmation
projection/update, platform begin/complete, confirmation Outbox/audit. Its SQL
touches only IVR-owned tables and existing public platform/audit functions.
It never reads/writes activation-consent internals/tables or entitlement tables;
those facts come through the two public owners and existing reservation seam.
The existing resolve repository's already-authorized nonlocking cross-owner
reads remain for resolve only; confirmation must not call its activation/consent
methods. The selector receives already-validated activation/consent facts.

**Sole B5 exception to the preceding SQL restriction:** the new IVR-owned
repository (item34), through its already-listed interface (item33), may read
current risk. Add exactly this internal signature, using the existing
`IvrInboundResolveRepository.Witness` type, not a new subject public seam:

```java
boolean hasOpenCurrentBindingRisk(UUID bindingId, Witness witness);
```

Its implementation is proxy-admitted with
`@Transactional(transactionManager="ivrInboundTransactionManager",
propagation=Propagation.MANDATORY)`, never self-invoked as a substitute for
admission. Use the existing qualified inbound source and transaction-aware DSL,
the same enlisted physical connection, READ_COMMITTED and non-autocommit.
Support the existing writable attempt and read-only reconciliation transaction;
the connection readOnly flag must match the bound transaction, never be changed
by this method. Require nonnull validated bindingId and the caller's exact
`(session_user,pg_backend_pid(),txid_current())` witness with current_user
`ivr_role` immediately before and after this single prepared statement:

```sql
SELECT EXISTS (SELECT 1 FROM subject_number.subject_risk_state WHERE caller_number_binding_id=? AND state='OPEN') AS risk_open
```

Bind only that UUID, not HMAC, subjectId, eventId or client-selected identifiers.
Exactly one row with a nonnull Boolean `risk_open` is required. Return only that
boolean; no risk id/type/source/time/revision, number, row object or SQL exception
leaves the repository. V003's unique binding/type key and three-type constraint
bound the matching binding to at most three rows; EXISTS returns one scalar and
may short-circuit. No `SELECT *`, joins, unbounded subject search, latest-row
heuristic, dynamic SQL, cache, DML, function call, `FOR UPDATE` or `FOR SHARE`.
V005 lines620–626 already grant ivr_role schema USAGE and SELECT of
`caller_number_binding_id,risk_type,state,revision`; this query uses only two
of those columns. No new grant or role switch is needed or allowed here.

The risk read is rank6, after rank1 caller, explicit rank2
`subject_number.number:<callerHmac>`, rank3 subject lifecycle, rank4 parent/head
locks and current-identity revalidation, before rank7–9 access and rank10
idempotency. Do not rely on `discover()` to take rank2: its read-only discovery
does not do so. Discovery/restart must not acquire rank2 after rank3. Hold these
transaction advisories until commit/rollback; risk creates/OPEN/CLEARED updates
must cooperate by taking the same canonical-number then subject lifecycle
advisories before their own rows. No foreign row locks compensate for a missing
writer protocol. R2's writer inventory and both serial-order tests remain
release obligations, not a claim that V003's triggers acquire advisories.

This method starts and ends at ivr_role with no `SET ROLE`, including false/true
and exceptions. A witness/connection/role mismatch or query failure marks the
bound transaction rollback-only and raises sanitized unavailable; never catch it
as false or a business denial. Preserve each public owner's literal restoration
to ivr_role and the existing outer final `SET LOCAL ROLE NONE` cleanup. If either
cleanup fails, discard the connection and return503, even on a would-be409 or
replay. SQL/parameters/risk facts must not appear in logs, errors, audit, Outbox,
record strings or persisted snapshots. The selector receives only the already
passed live gate, not authority to issue additional foreign reads.

Preserve the existing distinction between **owner return** and **outer pool
cleanup**: each owner must restore the literal ivr_role and verify its witness.
At final callback exit, the IVR repository's existing restore verifies ivr_role,
executes its literal `SET LOCAL ROLE NONE`, verifies configured session LOGIN,
and removes its enlisted-connection resource before commit. This final neutral
role cleanup is not an alternative to an owner's guaranteed ivr_role restoration.
Every replay, alias and fresh result uses that same final cleanup; any failure
poisons the transaction. No statement is issued after cleanup except transaction
manager commit/rollback, and no foreign owner method runs under the neutral role.

Prepared additions (column lists must be literal and complete):

* Session SELECT adds confirmed_subject_id, confirmed_at, revision and
  guidance_status to the existing immutable identity/status fields; call/decision
  reads cross-check session/call IDs and frozen purpose/source_event identity.
* `SELECT record_id,revision,outcome,result_type,result_id,result_snapshot,
  result_sha256 FROM platform.idempotency_begin('IVR_CONFIRM',?,?)`.
* `SELECT platform.idempotency_complete(?,?,'ACTIVATION_CONFIRMATION',?,?::jsonb,?)` with
  returned revision and **redacted** decision projection/hash. Check completion
  result. No direct platform table reads/writes or upsert of its rows.
* Freeze INSERT uses the existing decision columns, purpose literal
  ACTIVATION_NEXT_ACTION, source_event_domain literal IVR_CONFIRM and the first
  eventId. No UPDATE of any decision. Enforce uq_ivr_decision_call_purpose.
* Session confirm conditional UPDATE sets status CONFIRMED,
  confirmed_subject_id=subject_id, confirmed_at=clock_timestamp(),
  guidance_status=NULL, revision=revision+1 only for the captured id/revision,
  status RECEIVED, trusted caller and captured subject equality; exactly one row.
* Consent-required guidance may update only guidance_status to CONSENT_REQUIRED
  with a checked revision, never prompt/identity. Domain-forbidden origin does
  not mutate session/call. Fresh suspended/competing rejection may mark only a
  never-confirmed session REJECTED using existing guarded rules; never alter a
  current UNKNOWN call, started/task-linked call or unrelated call.

## 5. Exact transaction, replay and selection algorithm

### 5.1 Ordered locks and replay before effects

1. Complete trust/binding/argument checks and number-index computations. Begin
   write transaction using existing source/manager, verify dedicated LOGIN and
   exact-four graph, set existing timeout literals (statement2000ms, lock250ms,
   idle-in-transaction5000ms), establish witness and SET LOCAL ROLE ivr_role.
2. Acquire `pg_advisory_xact_lock(hashtextextended(?,0))` in global order:
   rank1 `ivr.caller:<callerHmac>`; explicit rank2
   `subject_number.number:<callerHmac>` (no find/create here); rank3
   `subject_number.subject:<subjectId>`. Discover current binding using the
   existing public subject seam and re-read after lifecycle acquisition.
   Identity change across discovery requires whole rollback and at most one
   bounded discovery restart; no new earlier-rank lock is taken late.
   For a verified callerless forbidden branch, skip absent caller/number/subject
   advisories and the absent-subject activation owner lock; validate the real
   callerless parent/origin shape and freeze only a forbidden next-action
   decision. Never invent a HMAC, subject, confirmation candidate or owner token.
3. Rank4 lock own inbound_session then current call_record; call public
   lockServiceActivation for the existing activation row. Zero-row head locks
   nothing; held subject advisory serializes missing-head creation. Verify all
   captured/current identities and original resolve envelope/fingerprint.
   Then perform the §4.3 rank6 current-risk read for that validated binding.
   OPEN → generic409 and whole rollback before idempotency or confirmation
   payload open; read/witness failure →503. This gate precedes steps4–6 on
   every attempt, including unique-loser restarts and both replay forms.
4. Discover candidate tasks without row locks to obtain access keys. Take all
   rank7 organization advisories sorted by canonical UUID, rank8 membership
   logical-pair advisories sorted by text, rank9 account advisories sorted UUID;
   include subject owner and candidate owner/creator keys that actually exist.
   Re-read exact granted access facts. No foreign FOR UPDATE/SHARE. For unowned
   no-task IVR subjects do not manufacture account/membership requirements.
5. Build the exact confirmation fingerprint. Rank10 call idempotency_begin
   before any task row lock, expiry housekeeping, consent/trial/claim/reservation.
   CONFLICT →409 and whole rollback. REPLAY → check result type is exactly
   ACTIVATION_CONFIRMATION, result UUID, purpose, source, redacted hash and
   **current** invocation/binding against encrypted
   identity, return first stored decision without a policy read or any mutation.
6. NEW → read existing `(callId,ACTIVATION_NEXT_ACTION)` before suspension or
   any mutable effect. Match fingerprint and encrypted identity: complete only
   this NEW event alias with the existing redacted result, commit; do not change
   original source_event_id/consent eventId, append facts, reseal, renew, or
   housekeeping. Different fingerprint/identity:409 and discard NEW row.
   CONFIRMED session without decision:503 and discard NEW row. A regenerated
   event with matching semantics therefore returns the first decision/consent
   without second issuance, including after mutable activation suspension.

Locking and ephemeral reads are not mutable domain effects. Replays take no task
row/balance/reservation locks. Current binding checks still apply even when the
prior decision is old; current-risk must pass too. Unavailable identity/cipher inputs fail closed, not stale
replay. A denied attempt never commits a dangling incomplete idempotency row.

### 5.2 Fresh confirmation and phase-B savepoint

7. Fresh origin must be the same call's original INBOUND_RESOLVE GUIDE_ACTIVATION.
   Other original actions freeze one REJECT/CONFIRMATION_NOT_ALLOWED with no
   consent/head/trial/claim/reservation effect, complete event and commit. Invalid
   parents/identity already failed at step3. Current non-RECEIVED/noneligible
   attempt likewise cannot activate; current UNKNOWN is preserved, no repair.
8. Phase A precedence: competing active/UNKNOWN call excluding this call →
   REJECT_CALL_IN_PROGRESS/CALL_IN_PROGRESS; current unresolved attempt →
   REJECT/CONFIRMATION_NOT_ALLOWED without destructive writes; fresh SUSPENDED →
   REJECT_SUSPENDED/ACTIVATION_SUSPENDED. For these normal fresh refusals persist
   only decision/completion/confirmation-decision fact/audit and permitted own
   never-confirmed rejection state. No accepted consent/activation/trial facts.
9. Call recordActivationConfirmation using the rank4 token. Invalid/missing/
   stale current policy/prompt/digest/key-content matching produces
   GUIDE_ACTIVATION/CONSENT_REQUIRED, no accepted consent/transition/trial,
   session stays unconfirmed. Explicit non-key1 is forbidden. Freeze and complete
   the normal result; later input under this call/purpose cannot replace it.
   Production ingress should submit only a real key1 event; no auto-confirm loop.
10. ACCEPTED returns consent/anchor/status/policy ID. Call public
    issueFirstTrial under entitlement role with IVR_CONFIRM. All owner facts and
    immutable first-trial Outbox are still in this outer transaction. Missing
    head first goes INACTIVE1→ACTIVE2; existing INACTIVE advances once; ACTIVE
    retains revision/anchor; SUSPENDED never advances. No subject owner is added.
11. Establish exactly one same-connection **attempt savepoint now**, after
    accepted consent/activation/trial, before selector housekeeping/claim/link/
    reservation. There must be no tentative task link or reservation yet.
12. Invoke extracted `IvrCallActionSelector` with explicit server mode
    POST_ACTIVATION, accepted owner facts, current identity, pre-acquired access
    keys, existing approved allocation input, repository and usage owner. Its
    ordered predicates are shared with INITIAL_RESOLVE; callers do not implement
    competing routing tables. This extraction of only the already-existing
    task/access/entitlement/attempt selection block is explicitly authorized reuse
    under Control's accepted OQ-2 clarification, not a second routing path or a
    broader refactor. Preserve all PA51 method identities, the existing nine-arg
    DefaultIvrInboundResolveService constructor and resolve behavior, with unchanged
    service/IT/concurrency regressions and the exact §9.2 finite inverses.
    Its internal `select(Context, TransactionStatus, Object attemptSavepoint)`
    returns `Selected(Selection selection, Task task, Reservation reservation,
    int availableSeconds, Instant balanceAsOf, Instant decisionAt)`; Context
    carries the current session/call/subject/binding, ownership and accepted
    activation/consent facts, caller HMAC, discovered access-key set and approved
    allocation. POST_ACTIVATION requires the supplied savepoint; INITIAL_RESOLVE
    supplies null and retains its existing dial-branch-only savepoint creation.
    Only the selector rolls back/releases the supplied attempt; the wrapper
    writes session/decision/completion after Selected returns. It never persists
    a purpose decision. No second confirmation savepoint or nested transaction.
13. Rank11 lock candidate task rows sorted UUID, bounded by existing at-most-three
    discovery. Re-read identity/access-key set; if previously unseen rank7–9
    keys appear, whole rollback/bounded restart, never acquire earlier locks late.
    Evaluate task PENDING/revision/claimed-null/current caller/subject/binding/
    owner/creator/business type and `expires_at > clock_timestamp()` **after**
    waits. Existing expired PENDING housekeeping stays after replay. Multiple
    live tasks → TASK_CONFLICT; foreign claim/non-PENDING → TASK_UNAVAILABLE.
14. Obtain usage.preview on same connection under entitlement role. It applies
    existing single-eligible-balance selection and approved positive bounds,
    requested/cap/window predicates; no invented precedence among multiple
    balances or policy defaults. Positive no-PENDING/CLAIMED task proof is
    necessary for ENTER_CALLEE, including when an expired task was observed.
15. DIAL branch executes existing conditional claim then reciprocal link SQL:
    claim fixes claimed_call_id to this call; link allows only NULL→same task id
    for this active unstarted pre-savepoint call, captured revision/session/
    subject and reciprocal claim. Then usage.reserve locks selected balance(s)
    in UUID order before reservation, rechecks version/status/available units and
    database time, conditionally increases reserved_units and inserts exactly one
    HELD reservation/call. No task switch or replacement fallback after failure.
16. Expected typed denial (zero conditional claim/link, bounded invalidated
    task/access/entitlement/allocation/competing-call condition) → ROLLBACK TO
    attempt savepoint, release it, bounded reread of the **same** candidate/current
    call, select one no-dial result; no new rank keys or replacement task. This
    removes claim/link/reserved debit/reservation and selector housekeeping after
    savepoint, but preserves accepted consent/activation/trial. Capture any
    denial preview/time before rollback as immutable response inputs or resample
    under the same permitted locks; never use a rolled-back reservation ID.
17. Success releases savepoint. In either accepted phase-B outcome, conditionally
    mark session CONFIRMED with equal confirmed subject and database time; freeze
    one next-action decision **after** final attempt outcome, append only surviving
    facts/audit, complete event, verify literal ivr_role/witness and commit.
    A no-dial accepted confirmation remains CONFIRMED; only fresh phase-A rejection
    may reject a never-confirmed session. Original resolve remains byte-unchanged.

Category-2 output table (callerState ACTIVE after accepted activation):

| Predicate/result | Action/reason | TaskMatch / reservation |
| --- | --- | --- |
| Valid PENDING task and positive authorized balance; claim/link/reserve all pass | DIAL_TASK_CALLEE / TASK_CLAIMED | CLAIMED; task and three reservation fields present |
| Proven no live task and positive selected balance | ENTER_CALLEE / NO_VALID_TASK (or TASK_EXPIRED) | NONE (or existing shared EXPIRED for expired-task evidence); no reservation |
| No positive available entitlement | GUIDE_PURCHASE / NO_AVAILABLE_ENTITLEMENT | NONE or EXPIRED; no reservation |
| Binding/access/account/org/membership denial after accepted activation | REJECT / exact existing access reason | REJECTED where task-backed; no reservation |
| Multiple tasks / no longer claimable task | REJECT / TASK_CONFLICT or TASK_UNAVAILABLE | CONFLICT / REJECTED; no reservation |
| Allocation ambiguity/invalid approved bounds or inconsistent selected balance | REJECT / DATA_INTEGRITY | NONE or REJECTED; no reservation |
| Competing current-call-excluded ACTIVE/UNKNOWN call | REJECT_CALL_IN_PROGRESS / CALL_IN_PROGRESS | NONE; no reservation |

For fresh phase-A/consent refusals, use task=null, taskMatch=NONE, all three
reservation fields=null, availableRecordingSeconds=0 and
balanceAsOf=decisionAt sampled from the database for that frozen refusal. Zero
here means no selected authorization on the refused path, not a claim that the
subject's live entitlement ledger is empty. CallerState is SUSPENDED for a
suspended head, ACTIVE for an active head, otherwise INACTIVE for an owned
captured subject or UNREGISTERED for an unowned/absent one. These paths do not
read/mutate balances merely to populate a refused authorization snapshot.

Use the existing shared selector's EXPIRED evidence behavior; do not silently
change PA51's documented TASK_EXPIRED result to erase that evidence. No-task
ENTER_CALLEE is not a reservation or permission to dial: direct authorization
remains unimplemented. Missing **external approved allocation provider** is 503,
not an invented purchase/integrity decision. Typed invalid supplied allocation
is an expected policy denial; SQL/provider/I/O failures are not.

### 5.3 Whole rollback, retry and uncertain commit

Never catch SQL/lock timeout/deadlock/I/O/Outbox/audit/cipher/witness/restoration
exceptions as category2. No catch-all rollback-to-savepoint. Any category3 error
rolls back NEW aliases, consent, head/revision/transition, trial/grant/balance,
session confirmation, claim/link/reservation, decision, Outbox and audit. A
restoration/rollback failure marks rollback-only and evicts/discards an unusable
connection; no pooled privileged-role leak and no success response.

At most two write attempts total, only after **known complete rollback** for
identity/access-key discovery restart or a named unique loser. Eligible unique
constraints: uq_ivr_decision_call_purpose, uq_service_activation_subject,
uq_consent_event, uq_activation_transition_action,
uq_activation_transition_revision, and the existing trial subject/action unique
keys as named in V006 (uq_trial_grant_subject, uq_trial_grant_source).
Inspect SQLSTATE23505 **and constraint name**, not exception text alone. No retry
for unrelated unique/check/FK errors, exhausted restart, deadlock/timeout,
TRIAL_ACTION_CONFLICT or restoration faults. A loser restarts from identity and
event replay; it never retries an owner INSERT/function in the failed transaction.
Concurrent tasks/calls should ordinarily serialize through caller/subject locks;
tests must also force unique-loser paths with genuine constraints.

TransactionException/commit-acknowledgement loss is **not** permission to resend a
write. Permit one fresh bounded read-only reconciliation transaction, with
exact-four LOGIN/witness validation and current identity, original and confirmation
envelope/fingerprint checks, no `idempotency_begin` and no owner write/row lock.
Reconciliation acquires rank1 caller, rank2 canonical-number and rank3 subject
advisories in the same order, rereads parents/current identity without row locks,
then runs the same rank6 query before opening confirmation payload. OPEN, changed
identity or unavailable risk returns503 (no proven eligible reconciliation), not
a stale200; normal writable client retries use §3.2's generic409 risk refusal.
Return only a proven committed frozen first-event decision whose
source_event_id equals this event and whose immutable ID/hash equals the result
captured after successful completion inside the attempted write callback. This
proves first-event completion was atomic with the decision. If no such candidate
was reached, identity changed, the read is inconclusive/unavailable, or the event
was a NEW alias of an older decision, return503. For an alias, the existing IVR
grants cannot prove its platform receipt by read-only direct table access; do
**not** add SELECT privileges or call a mutating function to guess. A later
ordinary client retry can resolve it via idempotency_begin. Never refresh
authorization expiry or fabricate trial success on uncertainty.

## 6. Facts, audit, roles and deployment proof

Outbox calls are exactly the existing public platform function and registry:

| Domain / dedupe / event | Payload and producer |
| --- | --- |
| ACTIVATION / `trial_grant:<id>` / FIRST_TRIAL_GRANTED | Existing V006 immutable trial/grant/balance/subject/campaign/policy/units/time payload; only the function emits it. Domain remains ACTIVATION even though source action is IVR_CONFIRM. |
| ACTIVATION_STATUS / `activation_transition:<id>` / ACTIVATION_TRANSITION_APPLIED | activationId,transitionId,subjectId,fromStatus,toStatus,fromRevision,toRevision,sourceChannel,sourceActionDomain,sourceActionEventId,statusEventDomain,statusEventId,occurredAt; activation owner only, new transition only. |
| IVR_EVENT / `outbound_task:<taskId>:claimed:<callId>` / TASK_CLAIMED | Existing exact taskId,callId,subjectId,ownerAccountId,ownerOrganizationId,claimedAt,reservationId; IVR after successful savepoint release only. |
| IVR_CONFIRM / `ivr_decision:<decisionId>` / IVR_CONFIRMATION_DECIDED | decisionId,callId,purpose,action,reasonCode,reservationId,taskId,authorizedRecordingSeconds,authorizationExpiresAt; IVR once for each newly frozen next-action decision, including normal refusal. |

Aggregate IDs/types are respectively TRIAL_GRANT/trial ID,
SERVICE_ACTIVATION/activation ID, OUTBOUND_CALL_TASK/internal task UUID,
IVR_DECISION/decision UUID. Canonical redacted payload hash; ciphertext argument
NULL. No separate consent Outbox is invented: the registry's consent event is
PURCHASE-specific. Existing nested V006 trial Outbox and accepted activation
fact are deliberately pre-savepoint as required by §9.11; they survive category2
and roll back on category3. These owner-local new-fact inserts are not permission
to acquire new earlier-rank business locks afterwards; caller/subject/head/access
locks are already held. Do not suppress V006's fact or introduce a second local
transaction to cosmetically reorder it. Task/confirmation facts and audit follow
the final selector outcome. Same fact/key with different hash is technical
OUTBOX_DEDUPE_CONFLICT, never ignored.

One redacted `audit.append_fact` for each new frozen confirmation decision uses
DB decision time, actor_type SERVICE, verified serviceId, action
IVR_ACTIVATION_CONFIRM, resource_type IVR_DECISION/resource decisionId, reasonCode,
typed redacted snapshot, fresh trace/correlation IDs. No replay/new-event-alias
audit/Outbox or unauthorized success audit. Do not log provider inputs, SQL
parameters/exception messages, full caller/callee, ciphertext/HMAC, access digest,
signatures/nonces, credentials, keys or envelopes. Existing no-execute-logging
jOOQ/prepared parameter configuration remains. Catch-path tests scan body,
headers, log capture, audit, Outbox, snapshots and all record strings.

### 6.1 Exact-four credential and PA25 sequencing

Extend the existing validator once, at the common startup/per-transaction
admission site. Require session_user equals configured LOGIN, LOGIN NOINHERIT
and safe flags, exact SET closure excluding session_user equals the four roles,
each reachable membership ADMIN FALSE/INHERIT FALSE/SET TRUE, no unsafe reachable
role attributes, direct object/column/routine/schema/default privileges,
ownership, role/database session-setting bypass or unapproved extra graph edge.
Do not replace equality by containsAll/subset acceptance. Require the dedicated
LOGIN's direct four memberships, not an intermediate fifth role. Preserve the
NOLOGIN/attributes of the four existing targets; do not alter them to fit a test.

On an already-provisioned exact-three disposable IVR LOGIN, the **only** topology
delta is the operator statement (identifier bound/quoted by the existing trusted
administrative tooling, never by the app):

```sql
GRANT activation_consent_role TO <existing_dedicated_ivr_login>
  WITH ADMIN FALSE, INHERIT FALSE, SET TRUE;
```

No app startup GRANT, no new SQL file/migration/database role and no direct object
grant. Password/TLS/pg_hba/secret delivery remain operator prerequisites. Current
test fixture may create a disposable LOGIN, as before, then records the exact
three→four membership diff. Production procedure adds one edge to the existing
credential, not a replacement pool. Coordinated rollout: stop/drain old IVR
traffic/pool, retain prechange role evidence, apply one edge, deploy PA52 and prove
startup/current-transaction closure, then resume. PA51 exact-three binary rejects
four; PA52 binary rejects three. Rollback requires stopping traffic and removing
exactly the added edge before an old binary restart; never overlap incompatible
validators or loosen either to permit rolling drift.

PA25 SQL remains **unchanged**: its own four external-name slots/seven LOGINs/
twelve edges and 24-history/452-ACL oracle are not widened. Run successful PA25
apply/check **before**, or on an independently provisioned database without the
separate IVR LOGIN edges. Preserve that evidence. After separate three-role
provisioning and again after fourth-edge expansion, unchanged PA25 check **and
apply** must reject PA25_TOPOLOGY_REJECTED atomically with no ACL/history/role
mutation. Do not pass the IVR LOGIN as a fifth slot or report a post-expansion
PA25 green result. PA52 startup/current-transaction validator supplies separate
credential evidence, not a substitute for migration/ACL checks. Runbook/README
new PA52 overlays supersede current exact-three deployment advice while keeping
the complete PA51 regions and all historical hashes intact. R6 callerless writer
inventory/diagnostic procedure remains binding and unchanged.

## 7. S1 exact authoring allowlist

This plan-fix gate writes **only this plan and its new fix-6 evidence**. The
following is the complete proposed S1 implementation allowlist:
**67 exact paths = 30 existing + 21 new production
Java + 15 new test/support Java + 1 implementation report**. No directory/wildcard write
permission, migration, generated checked-in client, lockfile, extra fixture,
policy resource, hidden follow-up path or review artifact is authorized. If a
required consumer beyond this finite set is discovered, stop and return an
exact plan amendment; do not silently broaden it. Paths below are repository
relative. New implementation tests use normal nonparameterized @Test methods;
table loops provide cases without changing the identity inventory.

Fix-6 adds zero paths: items33/34 own the exact risk method/query, item35 the
gate ordering, items54/56/57/61–65 its existing proposed tests/fixture. These
are already new S1 paths; item12 remains validator-only with existing SQL
unchanged. The two subject discovery sources remain outside write authority.
No new seam declaration/implementation, public named interface or module edge
is needed. Item7's existing additive implementation-seam note must document
this exact read/gate/lock exception without changing schema or wire contracts.

### 7.1 Existing paths (30)

1. `.github/workflows/ci.yml` — live inventory, exact additions, JAR probes and
   verifier firewall only; preserve fast-contracts, toolchains, dependencies,
   attestation/security policy and historical inventory witnesses.
2. `.github/scripts/ci_validation.py` — live class/method constants only.
3. `.github/scripts/test_ci_validation.py` — corresponding constant expectations,
   exact three affected decoded-body hashes, existing positive/negative probes.
4. `backend/pom.xml` — four exact Failsafe includes only; no dependency/plugin change.
5. `backend/README.md` — additive PA52 current overlay and exact current inventory.
6. `docs/operations/pa25-production-database-identity-provisioning-runbook.md` —
   additive PA52 exact-four procedure/sequencing/rollback/evidence overlay.
7. `docs/14-production-data-model-and-flyway-schema-spec.md` — narrowly reconcile
   §9.11 REJECT/CONSENT_REQUIRED to GUIDE_ACTIVATION/CONSENT_REQUIRED and clarify
   forbidden-origin decision-only persistence; additive implementation seam note,
   no schema dictionary/privilege/function-wave change.
8. `backend/src/main/java/com/onecall/core/ivr/package-info.java` — two named owner edges.
9. `backend/src/main/java/com/onecall/core/activation_consent/package-info.java` —
   one named IVR-trial owner edge.
10. `backend/src/main/java/com/onecall/core/ivr/internal/inboundresolve/DefaultIvrInboundResolveService.java`
    — delegate shared task/access/entitlement selector block; preserve resolve semantics.
11. `backend/src/main/java/com/onecall/core/ivr/internal/inboundresolve/IvrInboundDecisionCodec.java`
    — purpose-specific confirmation overloads; preserve resolve envelope/entry API.
12. `backend/src/main/java/com/onecall/core/ivr/internal/inboundresolve/JooqIvrInboundResolveRepository.java`
    — exact-four runtime validator and mandated privilege-drift closure; existing own SQL unchanged.
13. `backend/src/main/java/com/onecall/core/ivr/internal/web/IvrBoundaryFilter.java`
    — exact second route, separate verifier/binder/wrapper and error dispatch.
14. `backend/src/main/java/com/onecall/core/ivr/internal/web/IvrWebConfiguration.java`
    — inject the second verifier provider into the filter.
15. `backend/src/test/java/com/onecall/archtests/architecture/IvrInboundResolveBoundaryTests.java`
    — exact pre-PA52 adapter ahead of existing inverses/production hashes and
    identity checks, plus the four direct live workflow literals at original
    line279; §9.2.2 pins the complete seven-hunk composition and both directions.
    Retain six method identities and all reconstructed PA51/older assertions.
16. `backend/src/test/java/com/onecall/archtests/architecture/CustomerCatalogOfferReadAclBoundaryTests.java`
    — live counts and PA52-stripped historical manifests/identities; keep pins.
17. `backend/src/test/java/com/onecall/archtests/architecture/ModuleBoundaryTests.java`
    — exact named-interface/dependency maps and discovered edge projection.
18. `backend/src/test/java/com/onecall/archtests/IvrInboundResolveConfigurationTests.java`
    — exact-four assertion and resolve nonregression; retain six identities.
19. `backend/src/test/java/com/onecall/archtests/IvrInboundResolveWebTests.java`
    — explicit new filter constructor dependency; resolve assertions unchanged.
20. `backend/src/test/java/com/onecall/archtests/container/IvrInboundResolveFixture.java`
    — disposable IVR LOGIN fourth SET edge; no production adapter registration.
21. `backend/src/test/java/com/onecall/archtests/container/IvrInboundResolveRollbackIT.java`
    — in existing rollsBackTimeoutAndRestorationFailureWithoutPoolLeak, change
    obsolete activation-role-as-extra probe to catalog_order_role-as-extra;
    retain missing-role/admin/inherit/restore probes and all ten identities.

22. `backend/src/main/java/com/onecall/core/ivr/internal/inboundresolve/IvrInboundResolveService.java`
    — the exact purpose-aware record and legacy constructor in §3.3 only;
    preserve the rest of the interface and register the §9.2 inverse.
23. `backend/src/main/java/com/onecall/core/customer_iam/internal/web/CustomerBoundaryFilter.java`
    — only the exact §9.2 confirmation-route bypass after IVR admission;
    preserve the exact resolve bypass and every other route/auth/error branch.
    No IVR-internal import, new dependency or registration/order change.

24. `backend/src/test/java/com/onecall/archtests/architecture/OperationsCatalogVersionBoundaryTests.java`
    — only live419/291 →440/306 in scansExactProductionFiles; historical pins unchanged.
25. `backend/src/test/java/com/onecall/archtests/architecture/OperationsCatalogDraftBoundaryTests.java`
    — only live419/291 →440/306 in scansExactPlannedProductionAndTestFiles;
    preserve the exact five-file owner set and historical pins.
26. `backend/src/test/java/com/onecall/archtests/architecture/CustomerOrderCreationBoundaryTests.java`
    — only live419/291 →440/306, POM65 →69 and current CI strings in
    productionAndTestAllowlistIsExact/sourceCiPomAndXmlInventoryIsExact;
    retain owner sets, PA41/older witnesses and every historical pin.
27. `backend/src/test/java/com/onecall/archtests/architecture/CustomerOrderReadBoundaryTests.java`
    — only live419/291 →440/306 and current CI strings in
    finalSourceCiPomXmlAndJarInventoriesAreExact; historical witnesses unchanged.
28. `backend/src/test/java/com/onecall/archtests/architecture/OperationsTrialPolicyWriteBoundaryTests.java`
    — only live419/291 →440/306 and CI helper168/1478 →177/1532 in
    sourceTestPomAndCiCountsEnrollEveryNewClassExactly; all inverses/pins unchanged.
29. `backend/src/test/java/com/onecall/archtests/architecture/CustomerOutboundCallTaskBoundaryTests.java`
    — only live POM65 →69 and CI helper168/1478/65/944 →177/1532/69/984
    in enrollsExactSourceCiPomAndXmlIdentityContract; retain its name,
    exact historical registry66 and all reconstructed hash assertions.
30. `backend/src/test/java/com/onecall/archtests/architecture/EvidenceRoleIvrAssociationAclBoundaryTests.java`
    — only current workflow totals/XML/classes/includes in
    ciPomAndOrdinaryMethodInventoryMatchExactly; retain PA36/PA35/PA38/PA41
    reconstructed literals, original identities and hashes. See §9.2.1.

### 7.2 New production paths (21)

31. `backend/src/main/java/com/onecall/core/ivr/internal/activationconfirm/IvrActivationConfirmService.java`
32. `backend/src/main/java/com/onecall/core/ivr/internal/activationconfirm/IvrActivationConfirmSemantics.java`
33. `backend/src/main/java/com/onecall/core/ivr/internal/activationconfirm/IvrActivationConfirmRepository.java`
34. `backend/src/main/java/com/onecall/core/ivr/internal/activationconfirm/JooqIvrActivationConfirmRepository.java`
35. `backend/src/main/java/com/onecall/core/ivr/internal/activationconfirm/DefaultIvrActivationConfirmService.java`
36. `backend/src/main/java/com/onecall/core/ivr/internal/activationconfirm/IvrActivationConfirmConfiguration.java`
37. `backend/src/main/java/com/onecall/core/ivr/internal/activationconfirm/IvrActivationConfirmProviders.java`
38. `backend/src/main/java/com/onecall/core/ivr/internal/activationconfirm/IvrActivationConfirmUnavailableProviders.java`
39. `backend/src/main/java/com/onecall/core/ivr/internal/inboundresolve/IvrCallActionSelector.java`
40. `backend/src/main/java/com/onecall/core/ivr/internal/web/IvrActivationConfirmJsonBinder.java`
41. `backend/src/main/java/com/onecall/core/ivr/internal/web/IvrActivationConfirmController.java`
42. `backend/src/main/java/com/onecall/core/activation_consent/ivrconfirmation/IvrActivationConfirmation.java`
43. `backend/src/main/java/com/onecall/core/activation_consent/ivrconfirmation/package-info.java`
44. `backend/src/main/java/com/onecall/core/activation_consent/internal/ivrconfirmation/DefaultIvrActivationConfirmation.java`
45. `backend/src/main/java/com/onecall/core/activation_consent/internal/ivrconfirmation/IvrActivationConfirmationConfiguration.java`
46. `backend/src/main/java/com/onecall/core/activation_consent/internal/ivrconfirmation/IvrActivationConfirmationSemantics.java`
47. `backend/src/main/java/com/onecall/core/activation_consent/internal/ivrconfirmation/JooqIvrActivationConfirmationRepository.java`
48. `backend/src/main/java/com/onecall/core/entitlement_metering/ivractivationtrial/IvrActivationTrial.java`
49. `backend/src/main/java/com/onecall/core/entitlement_metering/ivractivationtrial/package-info.java`
50. `backend/src/main/java/com/onecall/core/entitlement_metering/internal/ivractivationtrial/DefaultIvrActivationTrial.java`
51. `backend/src/main/java/com/onecall/core/entitlement_metering/internal/ivractivationtrial/IvrActivationTrialConfiguration.java`

### 7.3 New test/support paths (15) and report (1)

52. `backend/src/test/java/com/onecall/archtests/IvrActivationConfirmWebTests.java`
53. `backend/src/test/java/com/onecall/archtests/IvrActivationConfirmConfigurationTests.java`
54. `backend/src/test/java/com/onecall/archtests/architecture/IvrActivationConfirmBoundaryTests.java`
55. `backend/src/test/java/com/onecall/core/ivr/internal/activationconfirm/IvrActivationConfirmSemanticsTests.java`
56. `backend/src/test/java/com/onecall/core/ivr/internal/activationconfirm/IvrActivationConfirmServiceTests.java`
57. `backend/src/test/java/com/onecall/core/ivr/internal/activationconfirm/JooqIvrActivationConfirmRepositoryTests.java`
58. `backend/src/test/java/com/onecall/core/ivr/internal/activationconfirm/IvrActivationConfirmCodecTests.java`
59. `backend/src/test/java/com/onecall/core/activation_consent/internal/ivrconfirmation/IvrActivationConfirmationTests.java`
60. `backend/src/test/java/com/onecall/core/entitlement_metering/internal/ivractivationtrial/IvrActivationTrialTests.java`
61. `backend/src/test/java/com/onecall/archtests/container/IvrActivationConfirmIT.java`
62. `backend/src/test/java/com/onecall/archtests/container/IvrActivationConfirmConcurrencyIT.java`
63. `backend/src/test/java/com/onecall/archtests/container/IvrActivationConfirmRollbackIT.java`
64. `backend/src/test/java/com/onecall/archtests/container/IvrActivationConfirmRoleLeastPrivilegeIT.java`
65. `backend/src/test/java/com/onecall/archtests/container/IvrActivationConfirmFixture.java`
66. `backend/src/test/java/com/onecall/archtests/support/TrustedIvrActivationConfirmTestProviders.java`
67. `docs/gateflow/pa52-ivr-activation-confirm-foundation-s1-implementation.md`

No tests in the two new support classes. Existing test identities are retained,
not renamed/removed. Existing migrations/OpenAPI/docs16/protocol/acceptance
models and scripts/PA25 SQL/other owner/customer code are read-only controls.

## 8. Exact test identities and assertion matrix

New unit classes each have exactly six @Test methods (**9/54**). FQCN is the
class's exact path in §7 with `backend/src/test/java/` removed, slashes replaced
by dots and `.java` removed. Each name below is the complete identity suffix;
loops must execute all listed variants, not merely assert source strings.

| Class | Exact six method names |
| --- | --- |
| IvrActivationConfirmWebTests | admitsOnlyExactConfirmationRouteAndMethod; authenticatesCompleteBodyBeforeClosedBinding; rejectsNoncanonicalArgumentsAndHeaders; mapsEveryNormalDecisionAndFrozenProblem; rejectsForgedIdentityWithoutAudienceFallback; redactsErrorsResponsesAndBothErrorDispatchPaths |
| IvrActivationConfirmConfigurationTests | keepsDefaultBootstrapPoolFreeAndUnavailable; bindsOwnersToExistingInboundSourceAndManager; rejectsMissingAmbiguousAndUnavailableProviders; requiresMandatoryWritableWitnessedOwnerTransactions; requiresExactFourRoleCredentialWithoutSubsetFallback; preservesCustomerTrialAndResolveConfiguration |
| IvrActivationConfirmBoundaryTests | publishesOnlyNarrowOwnerInterfacesWithoutCycles; enforcesOwnerOnlySqlAndLiteralRoleRestoration; pinsExactAllowlistAndReconstructsPrePa52Bytes; retainsEveryHistoricalManifestAndTestIdentity; enrollsExactCiPomXmlAndPackagedInventory; rejectsSecretProvidersAndMigrationOrWireDrift |
| IvrActivationConfirmSemanticsTests | fingerprintsExactlyFifteenCanonicalConfirmationFields; excludesEventAndMutableResultsButBindsCurrentIdentity; fingerprintsConsentTransitionAndTrialExactScopes; validatesExplicitTrustedKeyAndClosedText; ordersOriginSuspensionConsentAndPostActivationPredicates; projectsEveryActionWithoutUnbackedReservation |
| IvrActivationConfirmServiceTests | replaysEventAndNewEventBeforeEveryMutableEffect; rejectsChangedEventPayloadAndCurrentIdentity; requiresOriginalGuidanceAndCurrentContent; commitsConfirmationActivationTrialAndDecisionAtomically; retainsActivationTrialAcrossExpectedAttemptDenial; boundsUniqueRestartAndUncertainCommitRecovery |
| JooqIvrActivationConfirmRepositoryTests | usesOnlyPreparedOwnedSqlAndPublicFunctions; ordersAdvisoryParentOwnerAccessAndIdempotencyLocks; freezesPurposeSourceAndRedactedCompletionExactly; confirmsSessionWithRevisionAndDatabaseTime; claimsLinksAndReservesOnlyOneOriginalTask; failsClosedOnWitnessSqlAndRestorationFaults |
| IvrActivationConfirmCodecTests | freezesExactConfirmationDecisionAndIdentityProjection; preservesResolveEnvelopeAndPurposeIsolation; confinesFullCalleeToEncryptedDialPayload; rejectsCorruptRowSnapshotHashAndCipherEnvelope; conflictsChangedTrustedIdentityBeforeDisclosure; replaysOriginalCutoffAndClearsSensitiveBuffers |
| IvrActivationConfirmationTests | locksExistingHeadWithoutCreatingOrWriting; validatesCurrentPolicyPromptKeyAndContentBeforeAppend; appendsExactIvrConsentAndInactiveToActiveTransition; preservesActiveAnchorAndForbidsSuspendedRestoration; bindsHeldTokenToPhysicalConnectionAndTransaction; restoresLiteralIvrRoleOrMarksWholeTransactionRollbackOnly |
| IvrActivationTrialTests | readsOnlyCurrentPublishedValidatedPolicyDescriptor; invokesExistingFunctionWithIvrConfirmAction; validatesGrantedReplayAndAlreadyGrantedOriginals; neverRechecksEnabledOrRenewsExistingTrial; rejectsPolicyActionAndPriorDataIntegrityFaults; restoresLiteralIvrRoleOnEveryExit |

Four new PostgreSQL16 IT classes each have exactly ten @Test methods (**4/40**):

| Class | Exact ten method names |
| --- | --- |
| IvrActivationConfirmIT | activatesUnownedCallerAndIssuesFirstTrial; confirmsOwnedInactiveSubjectWithoutOwnershipChange; retainsActiveTransitionAndAlreadyGrantedTrial; claimsTaskLinksCallAndReservesAtomically; entersCalleeOnlyWithPositiveNoTaskProof; guidesPurchaseWithoutAvailableEntitlement; freezesMissingStaleAndInvalidContentAsConsentRequired; rejectsForbiddenOriginAndFreshSuspensionWithoutAcceptedEffects; replaysSameAndNewEventWithoutRenewalOrFacts; conflictsChangedPayloadTrustedIdentityAndCurrentBinding |
| IvrActivationConfirmConcurrencyIT | serializesSameCallAndEventToOneConfirmation; serializesNewEventReplayAndRejectsChangedSemantics; conflictsSameEventAcrossDifferentCalls; allowsOnlyOneCallToClaimOneTask; serializesConfirmationAgainstTaskCancelAndReplace; observesBothSuspensionSerialOrders; observesBothBindingRevocationAndRebindOrders; observesBothOrganizationMembershipAndAccountRevocationOrders; resamplesExpiryAndBalanceAfterLockWaits; recoversNamedConsentActivationDecisionAndTrialUniqueLosers |
| IvrActivationConfirmRollbackIT | retainsActivationTrialAndConfirmedSessionOnExpectedDenial; undoesTentativeClaimLinkDebitAndReservationWithoutSwitch; rollsWholeTransactionOnOwnerAndTrialSqlFault; rollsWholeTransactionOnDecisionOutboxAuditAndCipherFault; poisonsTransactionOnEveryRoleRestorationFault; preservesCurrentUnknownAndConfirmedSessionOnRefusal; returnsOnlyProvenCommittedFirstEventAfterLostCommitAck; failsClosedForUncommittedOrAliasCommitUncertainty; rollsBackOnLockStatementAndConnectionFailures; redactsAllPersistedFactsErrorsAndCapturedLogs |
| IvrActivationConfirmRoleLeastPrivilegeIT | provesOnePhysicalConnectionAndTransactionAcrossFourRoles; requiresMandatoryOwnerCallsAndRejectsForeignManager; acceptsOnlyFourExactSafeSetMemberships; rejectsMissingExtraAdminInheritAndIndirectRoleDrift; rejectsDirectPrivilegesOwnershipAndUnsafeRoleSettings; provesIvrCannotWriteForeignTablesAndOwnersCannotWriteIvr; provisionsOnlyOneAddedExistingRoleMembership; preservesMigrationsFunctionsAclAndCustomerTrialBehavior; preservesPa25BeforeProvisioningAndRejectsAfterBothTopologies; rejectsStartupAndCurrentTransactionCredentialDrift |

### 8.1 Required case/detail closure under those identities

Fix-6 adds case loops, not identities. The following native PG16 evidence is
mandatory in the existing four IT classes (production services/proxies, migrated
V001–V024, exact-four LOGIN; diagnostic connections only for seed/observation):

* `IvrActivationConfirmIT.conflictsChangedPayloadTrustedIdentityAndCurrentBinding`
  and `replaysSameAndNewEventWithoutRenewalOrFacts`: absent risk and each/all
  CLEARED types allow the normal fresh/replay paths; each of the three OPEN
  types, mixed OPEN/CLEARED and clearing only one of multiple OPEN rows refuse
  with generic409. Use a still-ACTIVE binding and unchanged discover projection.
  Test OPEN before first confirmation (zero receipts/effects), and insert OPEN
  after a committed dial decision: same-event and NEW-event replay refuse before
  payload open, with byte-identical decision/consent/trial/reservation/cutoff and
  no alias receipt/audit/Outbox. Clear all OPEN rows using valid V003 lifecycle
  updates; both replay forms return the original bytes, not renewed expiry.
  Also test unrelated-binding OPEN (no cross-binding scan), identity change plus
  OPEN (identity first), changed payload plus OPEN (no disclosure), and later
  suspension with absent/CLEARED risk (unchanged replay precedence).
* `IvrActivationConfirmConcurrencyIT.observesBothBindingRevocationAndRebindOrders`:
  add risk INSERT and OPEN↔CLEARED serial orders under the actual rank2/rank3
  keys. Use latches plus pg_locks/pg_stat_activity, not sleep-only ordering.
  Risk-writer-first OPEN refuses; confirmation-first commits once, writer waits
  until completion and subsequent replay refuses. Clearance-first permits the
  frozen replay; replay-first OPEN refuses and clearing later cannot change it
  retroactively. Include absent-row insertion, not just updates to locked rows.
* `IvrActivationConfirmRoleLeastPrivilegeIT.provesOnePhysicalConnectionAndTransactionAcrossFourRoles`,
  `requiresMandatoryOwnerCallsAndRejectsForeignManager` and
  `provesIvrCannotWriteForeignTablesAndOwnersCannotWriteIvr`: prove the exact
  query succeeds at ivr_role using the unchanged column grant, same connection,
  LOGIN/PID/txid before/after, no switch and no foreign row lock. Calls outside a
  transaction, with another manager/source/witness or wrong role fail503. Native
  SELECT of ungranted risk `id,source,observed_at,cleared_at` fails42501;
  INSERT/UPDATE/DELETE at ivr_role fail42501. No broad table grant is introduced.
* `IvrActivationConfirmRollbackIT.rollsBackOnLockStatementAndConnectionFailures`,
  `poisonsTransactionOnEveryRoleRestorationFault`, both existing uncertainty
  methods and `redactsAllPersistedFactsErrorsAndCapturedLogs`: inject risk-query
  timeout/connection/witness failures, owner-return and outer-reset failures on
  risk refusal and eligible replay; require rollback, no pool role leak,503 and
  no stored result disclosure. Lost-ack reconciliation with OPEN returns503,
  absent/CLEARED returns only an otherwise proven first-event result; alias
  uncertainty stays503. Assert no second write/issuance and no raw SQL, UUID
  parameter, risk details or sentinel payload in captured logs/Problems/facts.

Existing `IvrActivationConfirmServiceTests.replaysEventAndNewEventBeforeEveryMutableEffect`
and `rejectsChangedEventPayloadAndCurrentIdentity` assert identity→risk→replay→
effects call order and zero confirmation codec opens on OPEN. Existing repository
`usesOnlyPreparedOwnedSqlAndPublicFunctions` permits precisely §4.3's exception,
checks UUID binding/one nonnull scalar and rejects broad/locking SQL; its
`ordersAdvisoryParentOwnerAccessAndIdempotencyLocks` and
`failsClosedOnWitnessSqlAndRestorationFaults` cover ordering/rollback. Existing
boundary `enforcesOwnerOnlySqlAndLiteralRoleRestoration` and
`rejectsSecretProvidersAndMigrationOrWireDrift` must positively admit the exact
exception and reject any other foreign risk SQL, moved query owner, missing
predicate, dropped live gate, cache, grant or migration change. Native execution
of these assertions remains future S1 evidence, not this plan's byte audit.

Fix-2 adds assertions only within the existing proposed identities (no new
classes or methods, and no edits to the out-of-scope PA51 codec/service tests):

* `IvrActivationConfirmCodecTests.preservesResolveEnvelopeAndPurposeIsolation`:
  instantiate the exact legacy 13-argument constructor and assert
  `INBOUND_RESOLVE`; compare it with the explicit 14-argument resolve value for
  equality and with an otherwise identical confirmation value for inequality.
  Assert both constant redacted strings; reject null/unknown purposes. Exercise
  both public codec pairs, the unchanged DTO path for both values, and the old
  resolve canonical plaintext/identity/snapshot against fixed expected values
  (not just a self-roundtrip). Cross-sealing and cross-opening both directions
  must fail503. Check snapshot/plaintext missing, null, unknown and exchanged
  purpose with otherwise matching fields/hashes; never silently default on open.
* `freezesExactConfirmationDecisionAndIdentityProjection` and
  `rejectsCorruptRowSnapshotHashAndCipherEnvelope`: assert carried purpose,
  DTO/internal and redacted projection equality, strict expected-purpose checks,
  and sanitized failures with no payload disclosure or new envelope fields.
* `IvrActivationConfirmSemanticsTests.projectsEveryActionWithoutUnbackedReservation`
  and `IvrActivationConfirmWebTests.mapsEveryNormalDecisionAndFrozenProblem`:
  every confirmation action carries/projects `ACTIVATION_NEXT_ACTION`; the
  shared resolve DTO still emits `INBOUND_RESOLVE`, never a remapped purpose.
* `IvrActivationConfirmServiceTests.replaysEventAndNewEventBeforeEveryMutableEffect`,
  `IvrActivationConfirmIT.replaysSameAndNewEventWithoutRenewalOrFacts`, and
  `IvrActivationConfirmCodecTests.replaysOriginalCutoffAndClearsSensitiveBuffers`:
  both replay forms retain confirmation purpose and cannot return the same-call
  resolve row; no re-seal, renewal or mutable effect. Exercise mismatched-purpose
  stored candidates as integrity failures, not fallback to another purpose.
* `IvrActivationConfirmBoundaryTests.pinsExactAllowlistAndReconstructsPrePa52Bytes`
  and `retainsEveryHistoricalManifestAndTestIdentity`: assert current size67, both added
  exact existing paths (model and customer filter), their complete §9.2 hash/hunk
  inverses and PA52-before-PA51 order;
  include all new path/hunk/purpose tamper variants under these identities.
  `enrollsExactCiPomXmlAndPackagedInventory` retains exact final counts in §9.1.
  `IvrActivationConfirmConfigurationTests.preservesCustomerTrialAndResolveConfiguration`
  also checks the unchanged resolve service constructor/default. Existing PA51
  web/codec/service/IT regressions run unchanged, except already-authorized §7
  fixture/filter/topology edits; no new test path is required for this amendment.


Fix-3 adds cases only inside these existing proposed method identities; no new
test class or method is implied:

* `IvrActivationConfirmWebTests.admitsOnlyExactConfirmationRouteAndMethod`:
  exercise the real registered IVR→customer→controller REQUEST chain, not an
  isolated IVR-filter success. Pin the two production registration orders and
  `/*` mappings; exact resolve still reaches its controller; exact confirmation
  reaches its IVR controller with no customer bearer/provider and no customer
  authentication invocation, only after the proper IVR verifier and wrapper.
  Include root and canonical nonempty context paths and canonical non-ASCII
  callIds. An IVR denial/unavailability stops before the customer/controller;
  a customer bearer cannot substitute for missing/denied IVR trust.
* `IvrActivationConfirmWebTests.rejectsNoncanonicalArgumentsAndHeaders`:
  loop bad methods, missing/extra callId segments, subpaths/suffixes/trailing
  slash, duplicate slash, empty/nonempty query, context/URI/servlet-path mismatch,
  matrix/traversal/encoded slash/backslash, malformed UTF-8/percent, lowercase
  percent and encoded-unreserved aliases. Assert no bypass/controller entry in
  both the full chain and direct production customer-filter path-gate probes
  (the higher-order rejection alone cannot prove the independent customer gate).
  Include ambiguous/double-decoding attempts without introducing a second pass.
* `IvrActivationConfirmWebTests.rejectsForgedIdentityWithoutAudienceFallback`
  and `redactsErrorsResponsesAndBothErrorDispatchPaths`: retain trust-wrapper,
  customer-bearer rejection and both sanitized IVR ERROR paths; the added
  REQUEST-only bypass changes no customer/operations/public error handling.
* `IvrActivationConfirmConfigurationTests.preservesCustomerTrialAndResolveConfiguration`:
  retain both registrations and all existing customer/operations/public route,
  authentication, deny and error cases; exercise representative existing exact
  public/operations passes and customer auth success/denial through the chain,
  including unrelated IVR routes never becoming public. Do not modify those
  modules' existing tests/configurations or weaken their assertions.
* `IvrActivationConfirmIT.activatesUnownedCallerAndIssuesFirstTrial` and
  `confirmsOwnedInactiveSubjectWithoutOwnershipChange`: use the existing proposed
  fixture's real HTTP+PostgreSQL chain with production CustomerWebConfiguration
  and IvrWebConfiguration. Reach both real controllers without customer auth,
  confirm expected frozen purpose and database effects, and prove denied IVR
  trust has no controller/database effect. No extra fixture path/method identity.
* `IvrActivationConfirmBoundaryTests.pinsExactAllowlistAndReconstructsPrePa52Bytes`
  and `retainsEveryHistoricalManifestAndTestIdentity`: add the customer-filter
  exact-hunk/full-file/two-stage inverse and all §9.2 negatives, retaining the
  model-specific fix-2 cases, exact94 identities and unchanged inventory.

Every IT uses actual PostgreSQL16, migrated V001–V024 and a real dedicated
NOINHERIT LOGIN. No H2/SQLite/container-skip assumption, superuser app connection,
mock transaction, disabled constraint or setup-only pseudotest. Fixtures may
seed approved **test-only** policy/number/cipher data and existing owner records;
never make them a packaged default. Test providers are outside main/JAR and
recognize complete bodies, exact call/session/service and actual key evidence.

For each row below assert response/Problem, all affected IDs/revisions, row
counts and full before/after logical database snapshots under diagnostic owners;
zero unwanted Outbox/audit/receipt/claim/debit is part of the test, not inferred
from an HTTP code. Audit/Outbox hashes and typed payload key equality are checked.
Within `freezesPurposeSourceAndRedactedCompletionExactly` and
`redactsAllPersistedFactsErrorsAndCapturedLogs`, assert the
IVR_CONFIRMATION_DECIDED payload key set equals exactly
`{decisionId,callId,purpose,action,reasonCode,reservationId,taskId,authorizedRecordingSeconds,authorizationExpiresAt}`
from docs14 §10.17, with no `decidedAt` or other extra key. Database decision time
remains in the frozen decision and separately authorized audit contract, not this
Outbox payload. Within `freezesPurposeSourceAndRedactedCompletionExactly`,
`replaysEventAndNewEventBeforeEveryMutableEffect` and
`replaysSameAndNewEventWithoutRenewalOrFacts`, assert the persisted
`platform.idempotency_record.result_type = 'ACTIVATION_CONFIRMATION'` for the
first completion, same-event replay and new-event alias; observe persisted rows
through diagnostic owners in the IT, never add a runtime direct-table read.

| Cases / precondition | Predicate, expected result and persisted assertions |
| --- | --- |
| Unowned captured subject, no head/trial; owned INACTIVE | Original GUIDE_ACTIVATION + trusted key1/current policy → one IVR consent (original event, exact sourceRef), ACTIVE head/one n→n+1 transition/anchor, one trial+grant+balance, session CONFIRMED, distinct resolve/next decisions; no account/ownership/real-name changes. |
| ACTIVE with valid ledger and existing trial from customer or IVR | One current IVR consent for this fresh call; original ACTIVE revision/anchor/trial/grant/balance/time retained, ALREADY_GRANTED, no transition/trial fact duplication. Missing ledger or inconsistent trial is technical rollback. |
| Current policy absent/disabled/unpublished; request prompt/code/version/digest stale; corrupt current descriptor | One GUIDE_ACTIVATION/CONSENT_REQUIRED decision/completion, no accepted owner/reservation rows, unconfirmed session. Current DB policy disable racing preliminary/issue read separately proves TRIAL_POLICY_NOT_FOUND whole rollback; no swallowed P0001. |
| Request field missing/null/non-string/unknown/duplicate, malformed JSON/UTF-8 or oversize; invalid decision/digest/length; no key or different key attested | Assert §3.1's exact precedence before SQL: structural failures422; blank/overlong string eventId400; other closed-schema length failures, non-ACCEPT decision and malformed lowercase-hex digest422. Schema-valid stale policy/prompt/digest gives200 GUIDE_ACTIVATION/CONSENT_REQUIRED; explicit nonkey1 domain-forbidden200; absent/unavailable attestation503, no inferred key from ACCEPT. Cover these variants inside the existing web argument/binding and normal-decision identities. |
| Original ENTER_CALLEE, GUIDE_PURCHASE, REJECT or task-dial; no parent; wrong call/session/node/protocol/caller/access | Existing valid foreign-origin call →200 REJECT/CONFIRMATION_NOT_ALLOWED decision only; missing/mismatched identity →409 no receipt; original frozen decision and linked/UNKNOWN/started calls unchanged. |
| Same event/same fields; new event/same fields after success, refusal, expiry or suspension | Exact first encrypted decision and original cutoff; no policy/expiry/effect calls on replay; alias completes only new receipt, original consent event/decision source preserved; no new audit/fact. |
| Same or new event changed digest/prompt/policy/key/confirmed subject; changed current binding, replacement, revoked/rebound number; service/node/entry/protocol/caller/access change | Generic409 before payload disclosure/effect; same-mask/different canonical access case included. Changed content after a frozen refusal cannot overwrite that decision. No access HMAC persisted. |
| Fresh suspended, competing ACTIVE/UNKNOWN calls, current UNKNOWN, confirmed without decision | Exact phase-A outcomes and zero accepted effects; no destructive UNKNOWN/current linked-call change; suspension never resumed by IVR. Confirmed-without-decision503 and whole rollback. A prior matching decision still replays under later suspension but not binding revocation. |
| One valid task, no task, expired, duplicate live candidates, claimed elsewhere, disabled creator/account/org/membership | Exact ordered selector action/reason/taskMatch; no-task positive-balance requirement; claim conditional revision/DB expiry; reciprocal task/call link; no task-switch/direct fallback. Claims/cancels/replaces serialize with existing writers. |
| Zero/one/multiple eligible balances; invalid selected ID/request/cap/window; depletion after preview; existing reservation mismatch | Existing usage owner predicates, GUIDE_PURCHASE vs DATA_INTEGRITY typed denial; no invented allocation or balance preference; reserve zero/debit-then-denial is savepoint rollback with unchanged balance. |
| Expiry equal/just past/just before database time, caller/task/balance waits | Time sampled after relevant lock; expires_at<=clock_timestamp cannot claim, cutoff derives from DB time and approved window, never client clock/transaction-start now; no sleep-only race oracle. |
| Unique conflict | Force real23505 on named constraint and assert constraint identity, full rollback then one bounded replay/restart; unrelated23505/FK/check errors503 without retry. Probe both subject/action trial uniques and activation/consent/decision loser variants; no orphan owner rows. |
| Parallel same call/event, different events/changed fields, same event/different calls, competing tasks/calls | Barrier/latch plus pg_locks/pg_stat_activity evidence identifies the waited key; one winner/one frozen decision/trial/reservation, or frozen conflict. Assert both serialized orders, not arbitrary thread completion. |
| Suspension and binding/org/membership/account revocation races | Owner-appropriate real connections take the same lifecycle advisories. If revoke wins, no stale authorization; if confirmation wins, committed frozen decision retained, later fresh authorization denied/current binding replay conflicts as specified. No out-of-order foreign row lock. |
| Expected claim/link/reserve/allocation denial after activation | Rollback savepoint removes tentative claim/link/debit/reservation; head/consent/trial retained; session CONFIRMED; exactly one no-dial next decision/completion/fact; original pending task can be claimed on another eligible later call within TTL. |
| Injected SQL/owner/trial/decision/cipher/Outbox/audit and timeout/I/O fault | Full logical snapshot equality to before transaction, including new receipts/owner facts; no accepted partial success. SQLSTATE/constraint assertions use actual server metadata (P0001 codes,23505,23503,23514,55P03,57014,connection08 as applicable), sanitized public503. |
| Bad source/manager/connection/login/pid/txid/isolation/autocommit/readOnly; missing/extra role or direct privilege drift | MANDATORY fails outside transaction; all owner entry/exit witnesses equal same bound physical connection+backend PID+txid+LOGIN, exact current_user sequence; role drift rejected startup and next transaction. Four-role positive control first, every mutation negative, restore control afterwards. |
| Role restoration fails after success or while another exception propagates | Every owner and IVR exit path marks rollback-only; full rollback,503, no role leaked to next checkout; failed reset/connection is discarded. Never downgrade to expected denial. |
| Commit acknowledgement lost before commit / after successful commit / NEW alias / read fails | No second write or issue invocation. Proven first-event decision only may return200; all inconclusive/alias cases503. Later ordinary retry replays at most once; no authorization extension or duplicated fact. |
| Redaction and negative dependency/JAR probes | Full sentinel numbers, HMACs, access digest, signatures/nonces, credentials, keys/ciphertext absent from ordinary snapshots/facts/logs/errors/record strings; callee only authenticated encrypted-payload response. Test adapter, fake policy, SDK and secret-file probes fail firewall; legitimate unavailable verifier passes. |

New role IT must actually execute SELECT/INSERT/UPDATE privilege negatives under
ivr_role against consent/head/transition/trial/grant/balance/reservation and
owner-role negatives against ivr_decision/session/task. Owner writes succeed only
inside their public seam with the real four-role credential; IVR role itself has
no added foreign write grant. Capture current_user/session_user/pid/txid and JDBC
connection object equality at entry, each switch, restore and completion without
including credentials or sensitive payload in the evidence.

Existing customer activation/consent/trial/outbound tests retain their identities
and assertions apart from the exact authorized fixture/topology updates and
§9.2.1 live-inventory literal amendments. All seven amended architecture classes
retain53 existing identities (five in CustomerOrderReadBoundaryTests, eight
each in the other six classes); no new
method, helper, class, skip, pseudotest, condition or file-hiding mechanism is
authorized. Their historical reconstructed witnesses remain mandatory.
Both customer trial action ACTIVATION and IVR action IVR_CONFIRM must be asserted
with native calls and original result identities; no customer-manager dependency
on the dedicated IVR credential. Existing PA51 web/codec/savepoint/role/callerless
tests prove the selector extraction and second route do not regress resolve.

## 9. Inventory, historical inverses and hash consumers

### 9.1 Exact totals and CI changes

Baseline is historical/source inspection, not a run: 419 production Java /
446 main files, 27 resources, 24 migrations, 291 test Java files; unit168/1478,
IT65/944; aggregate233/2422, annotation lines2423, Failsafe includes65.

S1 adds exactly21 production Java,15 test Java (13 test classes +2 supports),
54 unit and40 IT methods. Fix-2 and fix-3 each modify one additional existing
Java file (Decision declaration and customer filter respectively); neither adds
a file/class/test method/resource, so commands and all following inventory
values are unchanged. Fix-4 additionally changes seven existing test files only;
it adds no source/test file, method identity, POM include or annotation line.
Fix-5 enumerates item15's already-authorized adapter composition and four live
workflow string updates (§9.2.2); it adds no path, method, class or annotation.
Fix-6 adds one internal repository method/query in already-new S1 files and case
loops inside existing proposed test methods: zero files/classes/test identities/
annotations/includes/resources. Arithmetic is still67=30+21+15+1;32=30+2;
419+21=440 production,291+15=306 test Java;168+9=177 /1478+54=1532 unit;
65+4=69 /944+40=984 IT;233+13=246 /2422+94=2516;2423+94=2517 annotation lines.
Required final totals:

| Inventory | Required final value |
| --- | --- |
| Production Java / all main files / resources / migrations | 440 / 467 / 27 / 24 |
| Test Java / Surefire classes+methods | 306 / 177+1532 |
| Failsafe classes+methods / includes | 69+984 / 69 |
| All test classes+methods / annotation-line count | 246+2516 / 2517 |
| New slice classes+methods | unit9+54; IT4+40; aggregate13+94 |
| Python CI helper test identities | existing91, retained (extend cases inside existing tests) |

The one legacy annotation-comment-line surplus is preserved; new source/comments
must not add an annotation-regex pseudocase. No parameterized/nested/disabled/
dynamic tests or accidental setup pseudotests. Source method sets, CI maps,
Failsafe exact includes and **fresh** Surefire/Failsafe XML class/method sets must
be equal, no duplicate/missing/extra/audience-crossed/stale/skipped/error/failure.
Four POM additions are exactly `**/IvrActivationConfirmIT.java`,
`**/IvrActivationConfirmConcurrencyIT.java`,
`**/IvrActivationConfirmRollbackIT.java`,
`**/IvrActivationConfirmRoleLeastPrivilegeIT.java`.

In workflow, add exact `pa52_unit_additions`/`pa52_container_additions` maps with
§8 identities. Count current totals before stripping PA52; independently assert
the reconstructed PA51 168/1478+65/944 and line2423, then strip PA51 for all older
witnesses exactly as before. Change the live comparison at line215, its failure
message at line216, and current source/XML assertions around3420–3440. ci_validation constants become
177/1532 and integration69/984; update three existing helper expectations near
97/252/255. Keep historical PA51 message as a labeled reconstructed witness,
not a false live-total assertion. README gets the same current final inventory.
The seven independent live consumers in §9.2.1 and item15's direct live
workflow check in §9.2.2 advance with these targets, not through historical adapters: current workflow strings must assert1532/984,
2517,177/69 and69 includes, with current sum2516 and246 classes. POM retains
its65 existing includes plus exactly the four named additions; helper live
constants/JSON become177/1532/69/984; helper tests keep all91 identities and
advance the existing expected counts/messages. A clearly labeled reconstructed
PA51 witness must still prove168/1478+65/944,233/2422 and2423 independently.
PA36/PA35/PA38/PA41 start/method/line literals remain historical, not replaced.
README's current PA52 text, workflow live assertions, helper counts, POM set and
fresh XML must agree exactly; an obsolete substring in a comment or a labeled
historical print is not proof that a live assertion uses the right inventory.

Full-runtime decoded run blocks are ordered:0 toolchain,1 docker,2 native verify,
3 exact inventory,4 actual JAR HTTP probes,5 dependency/JAR firewall,6 attestation.
Only bodies3/4/5 change. Preserve hashes for0/1/2 and exact body count7; keep the
entire fast-contracts body/hash unchanged
`d577aac6384bd66ed71bf36b8a36a0ec2e6d2cd0947610ab29cccda610105d75`.
Preserve original body3/4/5 hashes as independently checked pre-PA52 witnesses,
then install **computed implementation-body** hashes only for those three in
test_six_full_decoded_body_sha256. Do not guess those future hashes in this plan.
Original decoded body hashes, in order:

```text
8143727d8befaa8dcb401919b35d07ea41eeeab1f20b2b07b734e8b4b05f2444
4c32d9892772d9b9ea466ddf678b974fceb79404511fad4fdfe177a3dec663e3
73c31634e01787727e3abbb00c3d7568e4052da5c68ceb5aec3e9b4d6221d54b
d748fe3ed37c1f631fe1349f818961c080fb67e859b4799ae77bf940ba8d503a
23ca69d0dc2cd1272434244a5eae3e68faf5b1098c5c56eae53f3b5a8d7a059d
06ae47a73a08364a604f425b614dbacb70deecedeb70ec80aa22b844a26a98d9
```

Actual-JAR probes add exact confirmation route default/custom-error checks:
web-only without enrolled provider/persistence gives sanitized503 for exact POST;
wrong path/method/query gives404; unavailable trust precedes malformed body.
No fake production successful request is needed for a smoke. Real HTTP+PG happy
and denial cases use the test-only fixture application. The class-file firewall
adds TrustedConfirmationVerifier; the only allowed production implementor is the
anonymous unavailable default in IvrActivationConfirmUnavailableProviders.
Keep existing provider interface allowlists, dependency coordinates, packaged
resource/migration counts/checksums, rejection probes and absent-test-assets checks.
Add positive unavailable-provider and negative alternate-verifier/fixture cases
inside existing firewall validation body; no extra dependency or packaged key.

### 9.2 Finite inverse design, no historical blanket repinning

New IvrActivationConfirmBoundaryTests owns exact finite helpers
`prePa52Source(Path,byte[])`, `isNewProductionPath(Path)`,
`isNewTestIdentity(String)`. Match normalized **exact paths/identities**, not a
prefix/regex folder exemption. For each changed existing source/docs/build/CI
file in §7, store an implementation-current LF hash, independent starting-HEAD
LF hash, and literal exact-count Base64 current→predecessor hunks. Reverse only
when the complete current hash matches; predecessor bytes may pass only on their
independently pinned complete hash. Missing/duplicate/altered hunk, surplus
prefix/suffix, wrong final hash or unlisted changed path must fail. The adapter's
own source cannot contain its own current hash; pin its fixed registry/allowlist
and predecessor consumers, and exclude only the exact13 new test identities and
21 new production paths. Newly generated current hashes are implementation
evidence, never a replacement for these predecessor pins.

Fix-2's additional finite inverse entry is exactly
`backend/src/main/java/com/onecall/core/ivr/internal/inboundresolve/IvrInboundResolveService.java`.
Its independent predecessor LF hash is
`1f65372f99c1ca151addd5d92d604f57bd4b88b70eb96580fe8e2d8894536da3`.
One contiguous current→predecessor replacement maps the **complete, verbatim
indented record block in §3.3** (including its trailing LF) to this block:

```java
    record Decision(UUID decisionId, String callId, Action action, CallerState callerState, TaskMatch taskMatch,
            String reasonCode, int availableRecordingSeconds, Instant balanceAsOf, UUID reservationId,
            Integer authorizedRecordingSeconds, Instant authorizationExpiresAt, Instant decisionAt, Task task) {
        public String purpose() { return "INBOUND_RESOLVE"; }
        @Override public String toString() { return "Decision[redacted]"; }
    }
```

No imports or other lines change in that file. The complete prospective LF file
hash for precisely this replacement is
`610e1c790bb0789a35b65e0f88be5e9efa7efaf2807a3bbe623c7f633fd91be1`;
this is a computed plan witness, not an implemented-file claim. Store these
exact block bytes as a single Base64 hunk pair with replacement count exactly1,
not a pattern matching arbitrary constructors/accessors. The remaining 29
existing paths retain their independently pinned predecessor hashes and require
the already specified exact implementation-current hunks. Final implementation
must check all 30 existing-path inverses, including this one, in the size67
allowlist registry. A different model edit requires return to plan, not repinning.

Negative probes in the same proposed boundary identities must remove/duplicate/
rename this entry, omit it from size67, exchange its path with an unlisted file,
alter either constructor/default/purpose validator/redacted string, keep an old
hardcoded accessor, change either block byte/hash, or add prefix/suffix bytes.
Each must fail. Exact predecessor and exact current LF/CRLF forms pass; unknown
intermediate or third-state bytes do not. An old size58/59/60/66 registry or applying the
PA51 view before stripping this model edit must fail, not bless a new manifest.

Fix-3's additional finite inverse entry is exactly
`backend/src/main/java/com/onecall/core/customer_iam/internal/web/CustomerBoundaryFilter.java`.
This file was already modified by PA51. Its **PA52 predecessor = historical PA51
current** LF SHA256 is
`665e76e3c6d33f02147e241dd2aed1c767aab3f7a8846cf8b2ec316030cd9ec7`.
The complete prospective PA52 current LF SHA256 is
`5f660b7bec81f1e10b14f8561d1bb4fe9ce4427afefcf812c8dec00120cd73f4`.
These are computed plan witnesses, not claims that source was edited or run.

Make exactly one insertion immediately after the unchanged resolve bypass and
before the existing `String operationsPath` line. No imports, helpers,
constructors, existing bypasses or other bytes change. For the finite inverse,
the **current hunk** is this entire indented block **plus** the next anchor line
`        String operationsPath = request.getServletPath();` and its LF:

```java
        if (request.getDispatcherType() == jakarta.servlet.DispatcherType.REQUEST
                && "POST".equals(request.getMethod()) && request.getQueryString() == null) {
            String contextPath = request.getContextPath();
            String requestUri = request.getRequestURI();
            String prefix = "/api/v1/ivr/calls/";
            String suffix = "/activation-confirmations";
            String segmentPattern = "(?:[A-Za-z0-9._~-]|%[0-9A-F]{2})+";
            if (contextPath != null && contextPath.matches("(?:/" + segmentPattern + ")*")
                    && requestUri != null && requestUri.startsWith(contextPath + prefix)
                    && requestUri.endsWith(suffix)
                    && requestUri.length() > contextPath.length() + prefix.length() + suffix.length()) {
                String rawCallId = requestUri.substring(contextPath.length() + prefix.length(),
                        requestUri.length() - suffix.length());
                if (rawCallId.matches(segmentPattern)) {
                    boolean canonicalRoute = false;
                    try {
                        boolean canonical = true;
                        String callId = null;
                        for (String rawSegment : (contextPath + "/" + rawCallId).substring(1).split("/", -1)) {
                            var bytes = new ByteArrayOutputStream();
                            for (int offset = 0; offset < rawSegment.length(); offset++) {
                                if (rawSegment.charAt(offset) == '%') {
                                    bytes.write(Integer.parseInt(rawSegment.substring(offset + 1, offset + 3), 16));
                                    offset += 2;
                                } else {
                                    bytes.write(rawSegment.charAt(offset));
                                }
                            }
                            String decoded = StandardCharsets.UTF_8.newDecoder()
                                    .onMalformedInput(java.nio.charset.CodingErrorAction.REPORT)
                                    .onUnmappableCharacter(java.nio.charset.CodingErrorAction.REPORT)
                                    .decode(java.nio.ByteBuffer.wrap(bytes.toByteArray())).toString();
                            String encoded = java.net.URLEncoder.encode(decoded, StandardCharsets.UTF_8)
                                    .replace("+", "%20").replace("*", "%2A").replace("%7E", "~");
                            if (!encoded.equals(rawSegment) || decoded.isBlank() || decoded.indexOf('\0') >= 0
                                    || decoded.indexOf('/') >= 0 || decoded.indexOf('\\') >= 0
                                    || decoded.indexOf(';') >= 0 || decoded.equals(".") || decoded.equals("..")) {
                                canonical = false;
                                break;
                            }
                            callId = decoded;
                        }
                        canonicalRoute = canonical && callId != null && callId.codePointCount(0, callId.length()) <= 128
                                && (prefix + callId + suffix).equals(request.getServletPath());
                    } catch (java.nio.charset.CharacterCodingException | IllegalArgumentException invalidRoute) {
                    }
                    if (canonicalRoute) {
                        chain.doFilter(incoming, outgoing);
                        return;
                    }
                }
            }
        }
```

The **predecessor hunk** is only that exact eight-space-indented anchor line
including its LF. Store both literal UTF-8/LF byte sequences as one Base64 pair,
with current-hunk match/replacement count exactly1. Hunk SHA256 guards:

| Guard | LF SHA256 |
| --- | --- |
| Current hunk (block + anchor + LF) | `629dbd504f2a862124f39b2a7685979db875d99a53b9d51185c722807f712ab4` |
| Predecessor hunk (anchor + LF) | `8373bc080da71dc87e9f58766e14ccb0c7ce6994802a3ca3b278d031a7e64a7b` |

The reporting decoder, unreserved-literal/uppercase-percent round trip and
context-segment checks independently enforce §3.1 without importing IVR code.
The last decoded segment is the callId; context segments are also canonical,
nonempty and not dot/traversal segments. Only callId has the128-code-point
bound. No second decoding, normalization, broad regex route allowance or trust
attribute is introduced. The downstream chain call stays outside the parsing
catch, so controller exceptions are not swallowed into customer fallthrough.

Run this PA52 inverse **before** the existing PA51 inverse. Its output must be
the complete PA51-current file above, including PA51's resolve bypass. Only then
may the unchanged historical PA51 current→predecessor hunk run; its independently
pinned final predecessor hash remains
`2d3fa8a09fd7b3547ba60c3fe2323911ed28cd271625f0a110c7df2c1e3ed9b0`.
Never overwrite PA51's two hashes, Base64 hunk pair, INVERSES6 or ALLOWLIST114.
Full PA52-current or exact PA52-predecessor LF/CRLF forms pass the PA52 adapter;
unknown/partially stripped bytes fail. The two-stage composition must reproduce
the existing pre-PA51 manifest. Wrong order must fail at PA51's full-file guard,
not be made to pass by repinning or by accepting the pre-PA51 file in PA52.

Under the same existing boundary identities, require customer-filter negatives:
missing/duplicate/renamed inverse entry or path, unlisted replacement path,
removed/duplicated/altered bypass or anchor, altered method/query/context/path/
UTF-8/canonicalization condition, broad IVR prefix exemption, changed resolve or
customer/operations/public branch, altered hunk/hash, surplus prefix/suffix,
wrong inverse order, and stale size58/59/60/66 allowlist or22/23/29-entry inverse registry.
All fail; changing any other file byte cannot be hidden by reversing this hunk.
The model's fix-2 hunk/hash/default/purpose negatives remain required as well.

The PA51 boundary feeds bytes through prePa52Source **before** its existing
prePa51Source/inverse and NEW_MAIN checks. Section9.2.2 specifies the exact
complete item15 composition, including its separate, unadapted live CI read. Its isNewProductionPath and
isNewTestIdentity compose the exact PA52 sets before PA51 sets. Its own current
main/identity checks reconstruct the PA51 view (446 files/94 PA51 methods) rather
than changing old pins. Full live inventory validation belongs to the new PA52 boundary; item15
additionally retains its direct live workflow literal assertion (§9.2.2).
CustomerCatalogOfferReadAclBoundaryTests updates live440/27 and1532/984/2517,
but strips PA52 before its pre-PA51 and older manifests/identity hashes. Its
historical2130/hash and PA40A/PA49 witnesses remain unchanged.

The central composition still serves genuine historical calls in the seven
newly authorized consumers. Their historical-call subpaths remain unchanged;
that does **not** satisfy their independent live assertions. Use this consumer
matrix together with the exact-path/line witnesses in §9.2.1:

| Consumer / layer | Live responsibility | Historical responsibility |
| --- | --- | --- |
| New IvrActivationConfirmBoundaryTests | size67/existing30; all30 inverses;440 production/467 main files;306 test Java; all94 new identities; exact source=CI=POM=fresh XML | Independently pinned PA52 predecessor bytes for all30 paths, never a new historical hash |
| IvrInboundResolveBoundaryTests (§7 item15; §9.2.2) | Existing six methods unchanged; enrollsExactSourceCiPomAndXmlMethods directly reads live ci.yml and requires !=1532, the1532 Surefire failure message, current [1532,984] and2517; exact21 PA52 production paths before PA51 sets (OQ-B) | Seven-hunk full-file pin; prePa52Source before prePa51Source, production/identity manifests and NEW_MAIN checks; PA51 ALLOWLIST114/NEW_MAIN27/INVERSES6,446/419 and94 PA51 identities/hashes unchanged |
| CustomerCatalogOfferReadAclBoundaryTests | Already planned440/27 and1532/984/2517 | Shared PA52→PA51→older composition;2130/hash, PA40A/PA49 witnesses unchanged |
| OperationsCatalogVersionBoundaryTests (§7 item24) | Direct Files.walk440/306 | Existing PA25/contract/hash calls, including PA51 adapter at line34, unchanged |
| OperationsCatalogDraftBoundaryTests (§7 item25) | Direct Files.walk440/306; exact five owner files unchanged | Existing PA25/contract/hash calls, including PA51 adapter at line46, unchanged |
| CustomerOrderCreationBoundaryTests (§7 item26) | Direct Files.walk440/306, POM69, live CI1532/984/2517/177/69 | Existing catalog/frozen/PA25 calls and PA41 start/method/line witnesses unchanged |
| CustomerOrderReadBoundaryTests (§7 item27) | Direct Files.walk440/306 and live CI1532/984/2517/177/69 | V001–V019 manifest, V020 facts, catalog historical calls and hash pins unchanged |
| OperationsTrialPolicyWriteBoundaryTests (§7 item28) | Direct Files.walk440/306 and helper177/1532 | historicalBytes/prePa49Source and all OpenAPI/document inverse tables/pins unchanged |
| CustomerOutboundCallTaskBoundaryTests (§7 item29) | Direct POM69 and helper177/1532/69/984 | PA51 adapter calls at415/432/447/484/513, registry66, original source/hash and method witnesses unchanged |
| EvidenceRoleIvrAssociationAclBoundaryTests (§7 item30) | Live workflow1532/984/2517/177/69 and XML counts | PA36/PA35/PA38/PA41 reconstructed literals, UNIT/CONTAINER sets and ACL/migration/runbook hashes unchanged |
| ModuleBoundaryTests | Only three planned named-interface refinements;14 modules/19 discovered unique module edges unchanged | Model/filter and seven test-literal amendments add no module dependency |
| Workflow, ci_validation.py, test_ci_validation.py, POM, README | §9.1 exact maps/current constants/four added includes/fresh XML/current message lockstep | Full historical PA51 and earlier witnesses retained; only runtime bodies3/4/5 get computed current hashes |

The outbound/catalog historical subpaths above continue to see original
PA51-current bytes before their existing PA51/older inverses. Do not add broad
PA52 exclusions, repin PA51/PA49 or replace PA51's registry with PA52's. The new
boundary separately pins67 paths and all30 changed-existing inverse entries;
the seven existing tests are write-authorized **only** for §9.2.1's literal
changes. All their other bytes and all53 existing method identities stay fixed.
Item15 is separate: only the full seven-hunk §9.2.2 composition is authorized;
its six identities remain unchanged and do not expand the53-method B3 group.

Workflow/CI helpers/POM/README keep91 Python identities, four new Failsafe
includes and only three changed runtime decoded-body hashes. Runbook/docs14 gain
no new fix-4 obligation. CustomerWebConfiguration/IvrWebConfiguration dispatcher
and registration orders stay unchanged; existing web/IT assertions and
fix-2/fix-3 role/model/customer-filter hunks remain binding. The seven direct
consumers are now explicitly authorized rather than presumed read-only.

Require LF and disposable pure-CRLF positive controls for adapters, and negative
missing/duplicated/renamed/unlisted path, altered hunk/hash, dropped new identity,
extra IT include/XML method, omitted four-role check, fixture-in-JAR, migration/
OpenAPI mutation probes. No checkout normalization or migration byte rewrite.
Pure-CRLF is an in-memory/disposable materialization test, not a repo edit.

### 9.2.1 B3 exact live-consumer amendments and bidirectional witnesses

All seven paths in §7 items24–30 require changed bytes; none is immutable.
Current means committed PA51-era source at fix-4 HEAD, **not** the future S1
current file. Prospective means the exact in-memory LF result of the diffs below,
not implemented source or a test pass. Each source blob is also byte-identical
at original inspection HEAD64fa3ede1764bc98c9d71554da673c1153bea1e6. Hashes use
committed blobs with CRLF→LF only, never raw checkout bytes.

| Exact existing path | Current / PA52 predecessor LF SHA256 | Prospective PA52 LF SHA256 |
| --- | --- | --- |
| `backend/src/test/java/com/onecall/archtests/architecture/OperationsCatalogVersionBoundaryTests.java` | `f9de06a4eea2ad55476b32911b57d6f686234a6e23049e3397ab706b0e7d64a4` | `9fd06bee3f3674bae39755204558d1acce53cc8bc00a6ae40a8763834bf3ea87` |
| `backend/src/test/java/com/onecall/archtests/architecture/OperationsCatalogDraftBoundaryTests.java` | `2927940e8d39d591c3894a1b77ce1867a049a94c0f2bc8ad5b33e3c6cb36c120` | `f9ddf2e4d19c0dd9c5c321972c2fd3bb9b6a398cf0695c41839c577e6dbb4d13` |
| `backend/src/test/java/com/onecall/archtests/architecture/CustomerOrderCreationBoundaryTests.java` | `bd62fdb84705b1051ec0b386d3b09e87ec0ef38afaa492beb6a6df30a82908ee` | `bc5115713a7fe92d01d4b5f01c7728160817e7b8ab9e8ce241881cb113322b33` |
| `backend/src/test/java/com/onecall/archtests/architecture/CustomerOrderReadBoundaryTests.java` | `b6aff61e0a5e97feb60633f353d82fb5596364d34579aafbff6d20306117033e` | `b75681fc225445530e1d8027819b2cb7f711603e9a50e6c831db6cc9acc2d69d` |
| `backend/src/test/java/com/onecall/archtests/architecture/OperationsTrialPolicyWriteBoundaryTests.java` | `d8353003e531b8141a69fceb8169249ba138c64ee7a35e04fd8fe207a99dd287` | `64f7685300afa54d53b13c4a87b8f137542bd7f261e7e573049a3ff648674254` |
| `backend/src/test/java/com/onecall/archtests/architecture/CustomerOutboundCallTaskBoundaryTests.java` | `f338d24290d02114ddd4a6bf420991f3225b0e4f6082a4c5f17060d9834a6868` | `c274a249517f8eaa598d42c3a16073f9d7bd7c62b510d4d14831f432737815a7` |
| `backend/src/test/java/com/onecall/archtests/architecture/EvidenceRoleIvrAssociationAclBoundaryTests.java` | `ae4a1196ad2b4c9603dd0ea1a0c47a3f68b4320de1b6fbceb21a22cae4399a27` | `1a994fa87aa75c7ea196947c6ade683db6320c786274c082c46860b619e01a64` |

The following zero-context unified diffs are the complete authorized edits.
Each `-`/`+` line denotes literal UTF-8 bytes after removing only that diff sign,
including its trailing LF, preserving all spaces, escaping and punctuation.
For each contiguous diff hunk, join the `-` lines for its predecessor and the
`+` lines for its prospective counterpart. Both complete sequences occur
**exactly once** in their respective full files. Store precisely those pairs
as Base64 current→predecessor hunks with match/replacement count exactly1;
forward replay applies predecessor→current, reverse replay applies them in
reverse order. Coordinates are evidence only, not permission for fuzzy matching.
No imports, methods, formatting, literals outside these lines or unrelated
cleanup is authorized. Inverse registry entries use the full prospective and
predecessor hashes above. Final forward and reverse full-file hashes must match;
changing any other byte is rejected before inverse application. Exact LF and
pure-CRLF input forms pass normalization; partial/third-state files fail.

#### Item 24: OperationsCatalogVersionBoundaryTests.java

```diff
--- backend/src/test/java/com/onecall/archtests/architecture/OperationsCatalogVersionBoundaryTests.java
+++ backend/src/test/java/com/onecall/archtests/architecture/OperationsCatalogVersionBoundaryTests.java
@@ -12 +12 @@
-    @Test void scansExactProductionFiles() throws Exception { try (var java = Files.walk(Path.of("src/main/java")); var tests = Files.walk(Path.of("src/test/java"))) { assertThat(java.filter(path -> path.toString().endsWith(".java")).count()).isEqualTo(419); assertThat(tests.filter(path -> path.toString().endsWith(".java")).count()).isEqualTo(291); } }
+    @Test void scansExactProductionFiles() throws Exception { try (var java = Files.walk(Path.of("src/main/java")); var tests = Files.walk(Path.of("src/test/java"))) { assertThat(java.filter(path -> path.toString().endsWith(".java")).count()).isEqualTo(440); assertThat(tests.filter(path -> path.toString().endsWith(".java")).count()).isEqualTo(306); } }
```

#### Item 25: OperationsCatalogDraftBoundaryTests.java

```diff
--- backend/src/test/java/com/onecall/archtests/architecture/OperationsCatalogDraftBoundaryTests.java
+++ backend/src/test/java/com/onecall/archtests/architecture/OperationsCatalogDraftBoundaryTests.java
@@ -20 +20 @@
-    @Test void scansExactPlannedProductionAndTestFiles() throws Exception { try (var production = Files.walk(Path.of("src/main/java")); var tests = Files.walk(Path.of("src/test/java")); var owner = Files.list(Path.of("src/main/java/com/onecall/core/catalog_order/internal/operationsdraft"))) { assertThat(production.filter(path -> path.toString().endsWith(".java")).count()).isEqualTo(419); assertThat(tests.filter(path -> path.toString().endsWith(".java")).count()).isEqualTo(291); assertThat(owner.map(path -> path.getFileName().toString()).toList()).containsExactlyInAnyOrder("CatalogDraftConfiguration.java", "DefaultOperationsCatalogDraftCommand.java", "CatalogDraftRepository.java", "JooqCatalogDraftRepository.java", "CatalogDraftSemantics.java"); } }
+    @Test void scansExactPlannedProductionAndTestFiles() throws Exception { try (var production = Files.walk(Path.of("src/main/java")); var tests = Files.walk(Path.of("src/test/java")); var owner = Files.list(Path.of("src/main/java/com/onecall/core/catalog_order/internal/operationsdraft"))) { assertThat(production.filter(path -> path.toString().endsWith(".java")).count()).isEqualTo(440); assertThat(tests.filter(path -> path.toString().endsWith(".java")).count()).isEqualTo(306); assertThat(owner.map(path -> path.getFileName().toString()).toList()).containsExactlyInAnyOrder("CatalogDraftConfiguration.java", "DefaultOperationsCatalogDraftCommand.java", "CatalogDraftRepository.java", "JooqCatalogDraftRepository.java", "CatalogDraftSemantics.java"); } }
```

#### Item 26: CustomerOrderCreationBoundaryTests.java

```diff
--- backend/src/test/java/com/onecall/archtests/architecture/CustomerOrderCreationBoundaryTests.java
+++ backend/src/test/java/com/onecall/archtests/architecture/CustomerOrderCreationBoundaryTests.java
@@ -101 +101 @@
-            assertThat(production.filter(path -> path.toString().endsWith(".java")).count()).isEqualTo(419); assertThat(tests.filter(path -> path.toString().endsWith(".java")).count()).isEqualTo(291);
+            assertThat(production.filter(path -> path.toString().endsWith(".java")).count()).isEqualTo(440); assertThat(tests.filter(path -> path.toString().endsWith(".java")).count()).isEqualTo(306);
@@ -109,2 +109,2 @@
-        String pom = Files.readString(Path.of("pom.xml")); assertThat(Pattern.compile("<include>\\*\\*/[^<]+IT.java</include>").matcher(pom).results().count()).isEqualTo(65);
-        String ci = Files.readString(Path.of("../.github/workflows/ci.yml")); assertThat(ci).contains("pa41_start_totals == [1071, 701]", "pa41_start_line_scan_total == 1773", "method_totals == [1127, 738]", "line_scan_total == 1866", "current_method_totals == [1478, 944]", "current_line_scan_total == 2423", "exact_inventory(\"target/surefire-reports/TEST-*.xml\", unit_expected, 1478)", "exact_inventory(\"target/failsafe-reports/TEST-*.xml\", container_expected, 944)", "len(unit_expected) == 168", "len(container_expected) == 65", "len(includes) == 65");
+        String pom = Files.readString(Path.of("pom.xml")); assertThat(Pattern.compile("<include>\\*\\*/[^<]+IT.java</include>").matcher(pom).results().count()).isEqualTo(69);
+        String ci = Files.readString(Path.of("../.github/workflows/ci.yml")); assertThat(ci).contains("pa41_start_totals == [1071, 701]", "pa41_start_line_scan_total == 1773", "method_totals == [1127, 738]", "line_scan_total == 1866", "current_method_totals == [1532, 984]", "current_line_scan_total == 2517", "exact_inventory(\"target/surefire-reports/TEST-*.xml\", unit_expected, 1532)", "exact_inventory(\"target/failsafe-reports/TEST-*.xml\", container_expected, 984)", "len(unit_expected) == 177", "len(container_expected) == 69", "len(includes) == 69");
```

#### Item 27: CustomerOrderReadBoundaryTests.java

```diff
--- backend/src/test/java/com/onecall/archtests/architecture/CustomerOrderReadBoundaryTests.java
+++ backend/src/test/java/com/onecall/archtests/architecture/CustomerOrderReadBoundaryTests.java
@@ -73,5 +73,5 @@
-        assertThat(ci).contains("current_method_totals == [1478, 944]", "current_line_scan_total == 2423",
-                "exact_inventory(\"target/surefire-reports/TEST-*.xml\", unit_expected, 1478)",
-                "exact_inventory(\"target/failsafe-reports/TEST-*.xml\", container_expected, 944)",
-                "V020__customer_order_read_privileges.sql", "len(unit_expected) == 168",
-                "len(container_expected) == 65", "len(includes) == 65");
+        assertThat(ci).contains("current_method_totals == [1532, 984]", "current_line_scan_total == 2517",
+                "exact_inventory(\"target/surefire-reports/TEST-*.xml\", unit_expected, 1532)",
+                "exact_inventory(\"target/failsafe-reports/TEST-*.xml\", container_expected, 984)",
+                "V020__customer_order_read_privileges.sql", "len(unit_expected) == 177",
+                "len(container_expected) == 69", "len(includes) == 69");
@@ -82 +82 @@
-            assertThat(files.filter(path -> path.toString().endsWith(".java")).count()).isEqualTo(419);
+            assertThat(files.filter(path -> path.toString().endsWith(".java")).count()).isEqualTo(440);
@@ -85 +85 @@
-            assertThat(files.filter(path -> path.toString().endsWith(".java")).count()).isEqualTo(291);
+            assertThat(files.filter(path -> path.toString().endsWith(".java")).count()).isEqualTo(306);
```

#### Item 28: OperationsTrialPolicyWriteBoundaryTests.java

```diff
--- backend/src/test/java/com/onecall/archtests/architecture/OperationsTrialPolicyWriteBoundaryTests.java
+++ backend/src/test/java/com/onecall/archtests/architecture/OperationsTrialPolicyWriteBoundaryTests.java
@@ -100 +100 @@
-    @Test void sourceTestPomAndCiCountsEnrollEveryNewClassExactly() throws Exception { try(var files=Files.walk(Path.of("src/main/java"))) { assertThat(files.filter(path -> path.toString().endsWith(".java")).count()).isEqualTo(419); } try(var files=Files.walk(Path.of("src/test/java"))) { assertThat(files.filter(path -> path.toString().endsWith(".java")).count()).isEqualTo(291); } String pom=Files.readString(Path.of("pom.xml")); for(String name:List.of("OperationsTrialPolicyDraftSchemaIT","OperationsTrialPolicyWriteLifecycleIT","OperationsTrialPolicyWriteRoleLeastPrivilegeIT")) assertThat(pom.split(java.util.regex.Pattern.quote("<include>**/"+name+".java</include>"),-1)).hasSize(2); assertThat(Files.readString(Path.of("../.github/scripts/ci_validation.py"))).contains("UNIT_CLASSES = 168","UNIT_METHODS = 1478"); }
+    @Test void sourceTestPomAndCiCountsEnrollEveryNewClassExactly() throws Exception { try(var files=Files.walk(Path.of("src/main/java"))) { assertThat(files.filter(path -> path.toString().endsWith(".java")).count()).isEqualTo(440); } try(var files=Files.walk(Path.of("src/test/java"))) { assertThat(files.filter(path -> path.toString().endsWith(".java")).count()).isEqualTo(306); } String pom=Files.readString(Path.of("pom.xml")); for(String name:List.of("OperationsTrialPolicyDraftSchemaIT","OperationsTrialPolicyWriteLifecycleIT","OperationsTrialPolicyWriteRoleLeastPrivilegeIT")) assertThat(pom.split(java.util.regex.Pattern.quote("<include>**/"+name+".java</include>"),-1)).hasSize(2); assertThat(Files.readString(Path.of("../.github/scripts/ci_validation.py"))).contains("UNIT_CLASSES = 177","UNIT_METHODS = 1532"); }
```

#### Item 29: CustomerOutboundCallTaskBoundaryTests.java

```diff
--- backend/src/test/java/com/onecall/archtests/architecture/CustomerOutboundCallTaskBoundaryTests.java
+++ backend/src/test/java/com/onecall/archtests/architecture/CustomerOutboundCallTaskBoundaryTests.java
@@ -568,2 +568,2 @@
-        assertThat(java.util.regex.Pattern.compile("<include>\\*\\*/[A-Za-z0-9]+IT\\.java</include>").matcher(pom).results().count()).isEqualTo(65);
-        assertThat(Files.readString(Path.of("../.github/scripts/ci_validation.py"))).contains("UNIT_CLASSES = 168", "UNIT_METHODS = 1478", "integration_classes\": 65", "integration_methods\": 944");
+        assertThat(java.util.regex.Pattern.compile("<include>\\*\\*/[A-Za-z0-9]+IT\\.java</include>").matcher(pom).results().count()).isEqualTo(69);
+        assertThat(Files.readString(Path.of("../.github/scripts/ci_validation.py"))).contains("UNIT_CLASSES = 177", "UNIT_METHODS = 1532", "integration_classes\": 69", "integration_methods\": 984");
```

#### Item 30: EvidenceRoleIvrAssociationAclBoundaryTests.java

```diff
--- backend/src/test/java/com/onecall/archtests/architecture/EvidenceRoleIvrAssociationAclBoundaryTests.java
+++ backend/src/test/java/com/onecall/archtests/architecture/EvidenceRoleIvrAssociationAclBoundaryTests.java
@@ -179 +179 @@
-        assertThat(ci).contains("pa36_unit_additions", "pa36_container_additions", "[788, 556]", "pa36_start_totals == [704, 504]", "pa36_start_line_scan_total == 1209", "pa35_start_totals == [712, 520]", "pa35_start_line_scan_total == 1233", "== 1345", "len(unit_expected) == 168", "len(container_expected) == 65", "len(includes) == 65", "pa38_unit_additions", "pa38_container_additions", "pa38_start_totals == [848, 592]", "pa38_start_line_scan_total == 1441", "method_totals == [1127, 738]", "line_scan_total == 1866", "current_method_totals == [1478, 944]", "current_line_scan_total == 2423", "exact_inventory(\"target/surefire-reports/TEST-*.xml\", unit_expected, 1478)", "exact_inventory(\"target/failsafe-reports/TEST-*.xml\", container_expected, 944)");
+        assertThat(ci).contains("pa36_unit_additions", "pa36_container_additions", "[788, 556]", "pa36_start_totals == [704, 504]", "pa36_start_line_scan_total == 1209", "pa35_start_totals == [712, 520]", "pa35_start_line_scan_total == 1233", "== 1345", "len(unit_expected) == 177", "len(container_expected) == 69", "len(includes) == 69", "pa38_unit_additions", "pa38_container_additions", "pa38_start_totals == [848, 592]", "pa38_start_line_scan_total == 1441", "method_totals == [1127, 738]", "line_scan_total == 1866", "current_method_totals == [1532, 984]", "current_line_scan_total == 2517", "exact_inventory(\"target/surefire-reports/TEST-*.xml\", unit_expected, 1532)", "exact_inventory(\"target/failsafe-reports/TEST-*.xml\", container_expected, 984)");
```

Historical/live distinction is literal and scoped: change only direct
Files.walk counts, live POM include totals, live CI-helper constants/JSON and
current workflow/XML expectations shown above. Retain PA36 `[788, 556]`,
`pa36_start_totals == [704, 504]`/1209, PA35 `[712, 520]`/1233,1345,
PA38 `[848, 592]`/1441, PA41 `method_totals == [1127, 738]`/1866 and
`pa41_start_totals == [1071, 701]`/1773. Reconstructed PA51168/1478+65/944,
2422/2423, ALLOWLIST114/NEW_MAIN27/INVERSES6 and every historical hash remain
unchanged. The old numeric literals are not globally replaced. For instance,
the outbound registry66 is not a POM count and stays66; dependency/owner/migration
sets and include-once assertions stay exact. All seven old class names and all
53 existing method identities remain unchanged; no new helper/method is needed.

Required positive and negative proof belongs inside existing proposed
IvrActivationConfirmBoundaryTests.pinsExactAllowlistAndReconstructsPrePa52Bytes,
retainsEveryHistoricalManifestAndTestIdentity and
enrollsExactCiPomXmlAndPackagedInventory, plus the existing old methods named by
the hunks. No new method/class/test identity is authorized:

* Positive: run every old method unconditionally in the normal backend cwd at
 440/306; compare current helper/POM/workflow/README/source and fresh XML against
 177/1532+69/984=246/2516, annotation2517 and69 includes. Assert the four exact
 added include identities, not just their count. Show exact PA52-current→PA51
 predecessor bytes for all30 entries, then unchanged PA51→pre-PA51/older hashes;
 show all53 old and94 new method identities and no added annotation pseudocase.
* Per each of the five Files.walk consumers (items24–28), reverting either
 440→419 or306→291 must fail against the final tree. Missing or surplus production
 /test path must fail the unchanged exact equality; no adapter, alternate cwd,
 hidden files, condition, exclusion, skip or filesystem interception may mask it.
* Items26/29: revert POM69→65, omit/duplicate/exchange any one of the four new
 includes or add an unregistered include; exact source/POM/CI/XML sets must fail.
 Items28/29: revert either helper unit constant to168/1478; item29 also reverts
 either integration JSON count to65/944. Their direct live assertions must fail.
* Items26/27/30: independently revert each live method/line/class/include/XML
 substring to its predecessor. The old methods must fail against the final
 live workflow, even if a historical PA51 string remains elsewhere. Mutate any
 retained PA36/PA35/PA38/PA41 literal or historical hash: the historical check
 must still fail, proving that current amendments did not weaken reconstruction.
* For every one of items24–30 independently: omit/duplicate/rename/exchange its
 registry/inverse path, remove/duplicate/alter any hunk, alter either full hash,
 append/prepend any byte, mix old/new hunks or apply inverses out of order. All
 must fail. Old size60 or partial61–66/29-entry closures fail; size67/existing30
 and32 hash witnesses are exact, never subset checks. Run LF/CRLF positives and
 round trips as well as these tamper negatives, not only happy-path restoration.

Implementation report must identify all seven old method executions, expected
failure probes and clean-restoration controls, exact full/hunk hashes and
PA52→PA51→older equality, all30 inverse entries/32 predecessor-control witnesses,
and final source=CI=POM=fresh XML evidence. A disposable byte/hash audit at plan
time is not this native proof. Residual R3 stays with Backend/CI/Controller for
S1 execution, review and final verification; no runtime or historical pin risk
is waived. Fix-4 selects bounded amendments, not a delivered/validated fix.

### 9.2.2 B4 item15: exact composed adapter and live-workflow witness

This closes PA52-S1-B4/OQ-A without adding any authoring path or weakening a
test. The source is §7 item15, already in the30 inverses/32 starting witnesses:
`backend/src/test/java/com/onecall/archtests/architecture/IvrInboundResolveBoundaryTests.java`.
The predecessor is the committed blob at fix-5 HEAD
`3a96bbebd1a4f49decc151262b1dd153ab998c52` (also identical at original inspection
and fix-4 HEADs); SHA256 uses UTF-8 bytes with CRLF→LF only. No historical hash,
Base64 Change, PA51 registry, method identity or assertion constant is repinned.

The original line279 in `enrollsExactSourceCiPomAndXmlMethods` reads live
`../.github/workflows/ci.yml`, not reconstructed bytes. Replace exactly these
four quoted literals in that one assertion (one occurrence each):

| Current live literal | Prospective live literal | Workflow origin |
| --- | --- | --- |
| `!= 1478:` | `!= 1532:` | line215, live Surefire comparison |
| `expected exactly 1478 Surefire unit/module tests` | `expected exactly 1532 Surefire unit/module tests` | line216, that comparison's failure message |
| `current_method_totals == [1478, 944]` | `current_method_totals == [1532, 984]` | line3420, live source method totals |
| `current_line_scan_total == 2423` | `current_line_scan_total == 2517` | line3421, live annotation scan |

Keep `String ci=Files.readString(Path.of("../.github/workflows/ci.yml"))`, the
unconditional `assertThat(ci).contains(...)`, the method name, all six existing
test identities, and PA51's `unit==54`/`integration==40` checks. The four old
quoted literals occur1 each in S0 and0 in S7; new quoted literals occur0 each
in S0 and1 each in S7. Do not replace bare numbers, encoded historical bytes,
PA51 reconstructed totals168/1478+65/944 or line2423. The live source/CI/fresh
XML totals remain177/1532+69/984,246/2516 and2517; these are not PA51 witnesses.

#### Complete prospective file, not a four-string-only intermediate

H1–H6 below concretize only the already-required adapters: exact PA52 production
and method predicates before PA51 sets; PA52 inverse before PA51 inverse; skip
only the21 exactly registered new production paths before building the PA51
manifest; strip PA52 before existing NEW_MAIN/hash checks, PA51 inverse mutation
probes and historical method scans. The central new boundary owns these helpers
and must normalize exact repository/backend paths itself, without delegating
back to these wrappers (no recursion). H7 is the bounded four-literal update.
No imports, fields, new methods, comment/annotation lines or other edits to this
file are authorized. This exact composition supersedes generic item15 adapter
wording; if it cannot satisfy native verification, return to plan, never silently
edit or repin a third-state file.

Each hunk is the removed/added block below including all indentation and its
trailing LF, excluding diff metadata. Store exactly seven Base64 Change pairs
in original source order H1→H7; adjacent H1/H2/H3 are deliberately separate
pairs, not a tool-dependent coalesced hunk. Every block occurs exactly once in
its applicable stage; no global replacement. Source line numbers are S0 lines.

```diff
--- a/backend/src/test/java/com/onecall/archtests/architecture/IvrInboundResolveBoundaryTests.java
+++ b/backend/src/test/java/com/onecall/archtests/architecture/IvrInboundResolveBoundaryTests.java
@@ -210,1 +210,1 @@
-    public static boolean isNewProductionPath(Path path){return NEW_MAIN.containsKey(path(path));}
+    public static boolean isNewProductionPath(Path path){return IvrActivationConfirmBoundaryTests.isNewProductionPath(path)||NEW_MAIN.containsKey(path(path));}
@@ -211,1 +211,1 @@
-    public static boolean isNewTestIdentity(String identity){int split=identity.indexOf('#');return split>0&&METHODS.getOrDefault(identity.substring(0,split),Set.of()).contains(identity.substring(split+1));}
+    public static boolean isNewTestIdentity(String identity){if(IvrActivationConfirmBoundaryTests.isNewTestIdentity(identity))return true;int split=identity.indexOf('#');return split>0&&METHODS.getOrDefault(identity.substring(0,split),Set.of()).contains(identity.substring(split+1));}
@@ -212,1 +212,2 @@
-    public static byte[] prePa51Source(Path path,byte[] bytes){
+    public static byte[] prePa51Source(Path path,byte[] bytes){
+        bytes=IvrActivationConfirmBoundaryTests.prePa52Source(path,bytes);
@@ -242,1 +243,2 @@
-            String name=path(file);byte[] bytes=Files.readAllBytes(file);current.add(name);
+            if(IvrActivationConfirmBoundaryTests.isNewProductionPath(file))continue;
+            String name=path(file);byte[] bytes=IvrActivationConfirmBoundaryTests.prePa52Source(file,Files.readAllBytes(file));current.add(name);
@@ -249,1 +251,1 @@
-            Path file=Path.of("..").resolve(name);byte[] bytes=Files.readAllBytes(file);byte[] restored=prePa51Source(file,bytes);
+            Path file=Path.of("..").resolve(name);byte[] bytes=IvrActivationConfirmBoundaryTests.prePa52Source(file,Files.readAllBytes(file));byte[] restored=prePa51Source(file,bytes);
@@ -273,1 +275,1 @@
-            Path source=Path.of("src/test/java/"+entry.getKey().replace('.','/')+".java");var names=pattern.matcher(Files.readString(source)).results().map(m->m.group(1)).toList();
+            Path source=Path.of("src/test/java/"+entry.getKey().replace('.','/')+".java");var names=pattern.matcher(new String(IvrActivationConfirmBoundaryTests.prePa52Source(source,Files.readAllBytes(source)),StandardCharsets.UTF_8)).results().map(m->m.group(1)).toList();
@@ -279,1 +281,1 @@
-        assertThat(ci).contains("!= 1478:","expected exactly 1478 Surefire unit/module tests","current_method_totals == [1478, 944]","current_line_scan_total == 2423");
+        assertThat(ci).contains("!= 1532:","expected exactly 1532 Surefire unit/module tests","current_method_totals == [1532, 984]","current_line_scan_total == 2517");
```

| Hunk | S0 line | Removed/predecessor block LF SHA256 | Added/current block LF SHA256 |
| --- | --- | --- | --- |
| H1 | 210 | `c242084f7c162fae8f62c83bf1979d0288071b21be642153996e25d5f1800e1c` | `34bb149d4acdc98f78f23a2e5e82decee1ec4b445d8b0387710c54cd4c68207c` |
| H2 | 211 | `9e9c176f68af0b046656845309300bc714a51db3e261c11bf97f45276a5d12f0` | `c371ee81062a626a1de8ecef726078990b45f2d95972290364eb2143d6c2ded9` |
| H3 | 212 | `b09a99d37bc5fa53afa27d4ff831c9b6f7a176f9e5bb2cd9888679e841af2682` | `469d0b7eeaa558625306270bb884cfe5fabb69acb084374c0430d7d8b7378f95` |
| H4 | 242 | `e3e99ec45618efa8e38066513b647c97140bf914d956b7b122cdccba058e0f12` | `a3c56540e6d557c56a022f3fba5950ea665ae834d749629c369391b34ec2c3db` |
| H5 | 249 | `dd8c82767d92533c019477ba87a7740bbe57a80abe1ee113cb337edeed90837a` | `eed6eba9d1a911fe829b01ab7684ed7a1e584885ed595084414cd8d4392d8f47` |
| H6 | 273 | `4be8fb5ec6488f1a76c1427af9842301044ace451d1682a9fe3ad895c1cff378` | `382fb7c3d557b69e2921edc494545cf72f43e03a2f3d9b97840c4a410a8da720` |
| H7 | 279 | `69d0fbb5f8d7db1024f317905ea46d7137f710308939d64115b41eacb3ec51ee` | `fe6601dc4fb8c7713e3df6902c5fc7e74a60ddffc786a1e29622a2008d2cdc82` |

| State | LF bytes | Complete LF SHA256 |
| --- | --- | --- |
| S0 (committed PA52 predecessor) | 119684 | `9bd0224087601de6f8c7d3fbda71060fe1475fa706e2cb35a7215b63dc3db330` |
| S1 (internal stage only) | 119745 | `5c54d8fdfcf2b399f171d6cf735df35ce3944b2a2a2e87beb029b0db55034eb1` |
| S2 (internal stage only) | 119822 | `d1c4d7aee99c4ce7c719702bfc621e3d29e6acb9420f637e19a68ee62cafe97f` |
| S3 (internal stage only) | 119897 | `6178182ab7fc2f3b42988da347e399bb2ef216281274fd724b9f07fd7f625622` |
| S4 (internal stage only) | 120036 | `3f384f63d3cc26a26cc7a64d1823eefd266b1e196b1f431ed0bf5ebbe213276d` |
| S5 (internal stage only) | 120090 | `c17a774a87c8ad466b7847bdbe1cc1c7e325880d50bcdece8b1eccbb62cc0d93` |
| S6 (adapter-only; forbidden external state) | 120183 | `693a5431d7e6162d7a9d59197cdf1bc11e27f6685306a6095e5e66d6bdc86400` |
| S7 (complete prospective PA52 current) | 120183 | `e29dfe4c22ae809b26aa3f40c72af057dc4e0e9b893a3f075504c81a6d1b5663` |

The four-string-only candidate (H7 applied directly to S0) is
119684 LF bytes, SHA256 `391671b3e5245f78fa198a2fa7ba50542688d2cc705e729e3712d260e2a58f1d`;
it is **not** the prospective file. S6 is adapter-only, also not current.
The sole complete prospective hash to install in item15's PA52 inverse is S7
`e29dfe4c22ae809b26aa3f40c72af057dc4e0e9b893a3f075504c81a6d1b5663`; the independent predecessor remains S0
`9bd0224087601de6f8c7d3fbda71060fe1475fa706e2cb35a7215b63dc3db330`. These are plan byte witnesses, not delivered code.

#### Ordered inverse, positive and tamper-negative obligations

Forward derivation starts at exact S0; for H1→H7 verify the entire incoming
stage hash, exact block hash/count1, replacement, and entire outgoing stage
hash. Runtime `prePa52Source` accepts only normalized exact S0 (idempotent
predecessor) or S7 (current); S1–S6 and the live-only candidate are never
publicly accepted. For S7 reverse H7→H1, checking S7→S6→…→S0 full hashes and
the corresponding added/removed block hashes/count1 at each step. Merely
reaching S0 after unordered replacements is insufficient. The internal S6
checkpoint is not permission to accept S6 as input. Only after the complete
item15 inverse reaches S0 may the existing PA51 inverse/older chain proceed.
PA51's six old inverse records/Base64 pairs/current/predecessor hashes,
ALLOWLIST114, NEW_MAIN27, METHODS94,446/419 and PRE_MANIFEST_HASH stay verbatim.

Required future proof stays inside existing proposed boundary identities
`pinsExactAllowlistAndReconstructsPrePa52Bytes`,
`retainsEveryHistoricalManifestAndTestIdentity` and
`enrollsExactCiPomXmlAndPackagedInventory`, and the six old item15 methods:

- Positive: native item15 at final tree/backend cwd reads the actual live
  workflow and passes all four current strings; source=CI=POM=fresh XML proves
  the final totals. Exact S0 and S7 LF/pure-CRLF inputs pass; ordered round trip
  produces byte-identical S0 and then the unchanged PA51/older witnesses.
- Independently revert each of the four quoted test literals against the final
  live workflow: `enrollsExactSourceCiPomAndXmlMethods` must fail. Independently
  mutate the actual corresponding workflow comparison/message/totals/scan token
  with the test unchanged: its direct live assertion must fail. Check these
  strings occur only at the intended live statements, not comments, dead text
  or duplicate historical labels; no adapter may supply the live `ci` variable.
  Native exact-set inventory also rejects missing/surplus methods, wrong
 177/69/69 class/include counts and stale/failing/skipped XML.
- Reject S1–S6, the live-only candidate, each single hunk reverted/removed/
  duplicated/altered, any combination not exactly S0/S7, prefix/suffix bytes,
  wrong full/hunk/stage hash, swapped/missing/duplicate stage, and every wrong
  reverse order **before** accepting a manifest. Reversed list H1→H7 and any
  adjacent swap must fail even though disjoint raw replacements could commute.
  Reject omitted/renamed/duplicate item15 inverse/path or a31-witness/29-inverse
  registry. Corrupt historical PA51 literals/hash/Base64 witnesses: the retained
  historical checks still fail; never rebaseline them to make a negative pass.
- OQ-B remains mandatory: H1 must recognize all21 exact new PA52 production
  paths before PA51 NEW_MAIN and reject unregistered sibling/prefix/suffix paths;
  H2 likewise composes only the94 exact new method identities. Native downstream
  `CustomerOutboundCallTaskBoundaryTests` line519 and
  `CustomerCatalogOfferReadAclBoundaryTests` line140 still reconstruct419;
  omitting one new path, admitting an extra path, bypassing H1 or applying PA51
  before PA52 must fail. Their constants/historical pins are not changed.

Item15 adds6 unchanged identities alongside, not into, the53 B3 identities;
all94 proposed new identities and the67/30/32 registry/witness counts remain.
The S1 report must record all these commands/exits, exact S7/S0 and stage/hunk
hashes, per-token expected failures, clean restoration and OQ-B downstream
native proof. Backend/CI/Controller retain deferred execution ownership (R3;
review R-B/R-C); this plan-only byte evidence claims no native pass.

### 9.2.3 B5 bounded-query and unchanged inverse closure

Fix-6 adds zero changed-existing paths/inverse entries. All30 predecessor pins,
the seven B3 prospective files/hunks and the entire item15 S0–S7/H1–H7 contract
remain unchanged. In particular S7 remains
`e29dfe4c22ae809b26aa3f40c72af057dc4e0e9b893a3f075504c81a6d1b5663`;
S0 remains `9bd0224087601de6f8c7d3fbda71060fe1475fa706e2cb35a7215b63dc3db330`.
The risk method's item33/34 files have no predecessor at starting HEAD, so there
is no invented forward/inverse hunk or prospective complete-file hash for them.
Implementation must pin their actual complete LF hashes in the exact21 new
production registry and preserve §9.2's current hashes/hunks for all30 existing
paths. Do not precompute a fictitious S1 file from this SQL fragment. Item7's
additive note remains part of its existing implementation-time inverse, not a
new entry or a reason to replace its independently pinned starting bytes.

Boundary positives must accept only this one exact constant prepared query,
its UUID binding and the §3.2 ordering, on LF and disposable CRLF forms.
The SQL literal itself is126 UTF-8 bytes without a terminator, SHA256
`8ecacf085eee3bcdbf89567e013bb47dc2b99bb6fd1ccd0b3003658c938a8790`;
the displayed SQL line including one LF is127 bytes, SHA256
`6a54bee39c4e03bd610ce7b2808f208fc2e9449bc1c70d60446b0026a182cbb0`.
These are query-only byte witnesses, not implementation-current file hashes.
Negatives independently remove `caller_number_binding_id=?`, remove/change
`state='OPEN'`, substitute subject/HMAC/event binding, use newest-risk-only or
CLEARED-as-blocking logic, append row locks, read ungranted columns, introduce
another foreign-table query, relocate it to item12/subject/owner code, omit the
MANDATORY/witness guard or bypass risk on either replay/reconciliation. Every
mutation fails the corresponding exact-source or behavioral assertion; full
file/hash drift still fails the registry even if an SQL substring survives.
Retain all prior missing/duplicate/path/hunk/stage/order/inventory negatives.
No risk SQL exception may become a general foreign-read exception in the
architecture tests or a blanket allowlist exclusion.

### 9.3 Starting LF hash witnesses for changed paths and immutable controls

Read-only recomputation uses `git show <commit>:<exact-path>` at original
inspection HEAD64fa3ede1764bc98c9d71554da673c1153bea1e6 and fix-4 starting HEAD
0590a0e5323c44a8c81ebaf432f0d67b6a5d23f9. All32 blobs are byte-identical across
those commits; all32 already contain zero CR. Convention: SHA256 of committed
blob bytes after CRLF→LF replacement only, never raw CRLF checkout hashes or
Git object IDs. Prior fix-1/fix-2/fix-3 audits remain immutable historical evidence.
All25 prior table witnesses are unchanged; exactly seven witnesses are added.
The30 changed-existing inverses must reconstruct these predecessor bytes exactly.
The final two rows are immutable OpenAPI/PA25 SQL controls, not write authority;
raw migration bytes additionally remain unchanged. CustomerBoundaryFilter's
PA52 predecessor is still PA51 current, not pre-PA51 bytes. Sections9.2.1/9.2.2 hashes
are separately pinned prospective current bytes, not historical repinning.
Fix-5 adds zero witness rows: item15's existing predecessor remains unchanged;
all32 committed blobs are also identical at fix-5 HEAD
3a96bbebd1a4f49decc151262b1dd153ab998c52.
Fix-6 adds zero rows. Recompute these same32 against
ea97c5645a21134d90f65798ce918ba343ff37ef; they remain the original starting
witnesses, not the prior amended plan hash. Separate B5 source evidence and the
exact query-byte witness are recorded in fix-6; they do not enlarge this table.

| Exact path | Starting LF SHA256 |
| --- | --- |
| `.github/workflows/ci.yml` | `b9ec19f6a66efb52add3c92de89de02bc503d6850a4f966efaae46ba0206af02` |
| `.github/scripts/ci_validation.py` | `eb31d9d25962b798fa049116bb5644f79d1af62773c028702a0717c3eb609cad` |
| `.github/scripts/test_ci_validation.py` | `dc1957488fc7ac7efc40661c3607cdb81d302be7fb54986c31cb81fd033c817e` |
| `backend/pom.xml` | `f39acf9c824f30a8d06f799b487ee7c8e417d0d7100c284668694117a3c8b383` |
| `backend/README.md` | `b293fa8f6b0d1300d8333cb092fd81a18cebc91be92195364cb87c3195a54d5a` |
| `docs/operations/pa25-production-database-identity-provisioning-runbook.md` | `ac28dbf9ca7c798bc1a1fea84cfc7f69e0a41338ad94003cdf2efc6bad96fb74` |
| `docs/14-production-data-model-and-flyway-schema-spec.md` | `9df5412d8289cdffdeec9ffc3d62a63c782ab932ab423d3999bf8920c583f492` |
| `backend/src/main/java/com/onecall/core/ivr/package-info.java` | `24520716c13ee87fe3333a8eae3c939818b48999a1a419487114e5d54597a87a` |
| `backend/src/main/java/com/onecall/core/activation_consent/package-info.java` | `23d42b13980b53e001a4b62a26e361a7e228d9add018bac9cb26e132f7d2e8ca` |
| `backend/src/main/java/com/onecall/core/ivr/internal/inboundresolve/DefaultIvrInboundResolveService.java` | `9a7cc906bc27df8e669b261b15a63882e7c6a61226baf135fa481d0a5b0be232` |
| `backend/src/main/java/com/onecall/core/ivr/internal/inboundresolve/IvrInboundDecisionCodec.java` | `92336a91d8cf0c24817f1d7af977d11eeb100a2e90b91b670e838621ada36557` |
| `backend/src/main/java/com/onecall/core/ivr/internal/inboundresolve/IvrInboundResolveService.java` | `1f65372f99c1ca151addd5d92d604f57bd4b88b70eb96580fe8e2d8894536da3` |
| `backend/src/main/java/com/onecall/core/ivr/internal/inboundresolve/JooqIvrInboundResolveRepository.java` | `57a291c51f11d2fa76cec41689e246af073014a421291d41266babd1f1bb9940` |
| `backend/src/main/java/com/onecall/core/ivr/internal/web/IvrBoundaryFilter.java` | `7832c897737792701cebab2477d4cff40d70939b29b8998c46ec47a91d1884c2` |
| `backend/src/main/java/com/onecall/core/ivr/internal/web/IvrWebConfiguration.java` | `2783efd563f9b5db5649200e7d9464795c140310bf9de66a7690abf7051a16a9` |
| `backend/src/test/java/com/onecall/archtests/architecture/IvrInboundResolveBoundaryTests.java` | `9bd0224087601de6f8c7d3fbda71060fe1475fa706e2cb35a7215b63dc3db330` |
| `backend/src/test/java/com/onecall/archtests/architecture/CustomerCatalogOfferReadAclBoundaryTests.java` | `147d4898d31b7711fec5f352ad3e046ebb924a89190de25c473cb9597b752358` |
| `backend/src/test/java/com/onecall/archtests/architecture/ModuleBoundaryTests.java` | `224f1605852762ee9b98f1bb9f86ecaba6c3bf6a11135bfcd53730eef7f55bdb` |
| `backend/src/test/java/com/onecall/archtests/IvrInboundResolveConfigurationTests.java` | `b884a1cafad021ecdee42b78c036e8cc0c1681f31ed7141de23dc14afb771345` |
| `backend/src/test/java/com/onecall/archtests/IvrInboundResolveWebTests.java` | `0df8cd8705f20b2fc8dbcbc68f5c5e3623dc5c9d39c0416e618a2ba042b9d25b` |
| `backend/src/test/java/com/onecall/archtests/container/IvrInboundResolveFixture.java` | `da8c2970375f2609d72e38c8c272970b2f3a53c999a4747670031448a2f3e71a` |
| `backend/src/test/java/com/onecall/archtests/container/IvrInboundResolveRollbackIT.java` | `597251f47f5a7a949a4bb7abad57f79cddd0c653cf1973d6cbbd5db3435812a7` |
| `backend/src/main/java/com/onecall/core/customer_iam/internal/web/CustomerBoundaryFilter.java` | `665e76e3c6d33f02147e241dd2aed1c767aab3f7a8846cf8b2ec316030cd9ec7` |
| `backend/src/test/java/com/onecall/archtests/architecture/OperationsCatalogVersionBoundaryTests.java` | `f9de06a4eea2ad55476b32911b57d6f686234a6e23049e3397ab706b0e7d64a4` |
| `backend/src/test/java/com/onecall/archtests/architecture/OperationsCatalogDraftBoundaryTests.java` | `2927940e8d39d591c3894a1b77ce1867a049a94c0f2bc8ad5b33e3c6cb36c120` |
| `backend/src/test/java/com/onecall/archtests/architecture/CustomerOrderCreationBoundaryTests.java` | `bd62fdb84705b1051ec0b386d3b09e87ec0ef38afaa492beb6a6df30a82908ee` |
| `backend/src/test/java/com/onecall/archtests/architecture/CustomerOrderReadBoundaryTests.java` | `b6aff61e0a5e97feb60633f353d82fb5596364d34579aafbff6d20306117033e` |
| `backend/src/test/java/com/onecall/archtests/architecture/OperationsTrialPolicyWriteBoundaryTests.java` | `d8353003e531b8141a69fceb8169249ba138c64ee7a35e04fd8fe207a99dd287` |
| `backend/src/test/java/com/onecall/archtests/architecture/CustomerOutboundCallTaskBoundaryTests.java` | `f338d24290d02114ddd4a6bf420991f3225b0e4f6082a4c5f17060d9834a6868` |
| `backend/src/test/java/com/onecall/archtests/architecture/EvidenceRoleIvrAssociationAclBoundaryTests.java` | `ae4a1196ad2b4c9603dd0ea1a0c47a3f68b4320de1b6fbceb21a22cae4399a27` |
| `api/openapi/onecall-v1.openapi.yaml` | `3bf14789e725f4be18014d805c69d0cb808f47bda4c6b1db8c80068d63e04c0f` |
| `backend/ops/postgresql/pa25-runtime-identities.sql` | `e4250b368b4e25b8bebe03f632c4ad96d5232a96623a7c93fd50060263f9b7d2` |

These are actual starting files, distinct from historical predecessor hashes
embedded inside earlier overlays. Do not replace either kind with the other.

### 9.4 Exact migration name/hash inventory (all read-only)

The directory is exactly these24 names. Preserve raw bytes and accepted signed
Flyway checksums from the current PA25 manifest; assert fresh database history
count24 and all names/checksums, no V025. Canonical LF SHA256 controls:

| Migration | SHA256 |
| --- | --- |
| `V001__platform_schemas_roles_idempotency_outbox_audit.sql` | `946a0a13e07a4bfe583587a8cf5b1a24c56e3dcfb8cfeca2e28e84427cf81045` |
| `V002__identity_organization_and_employee.sql` | `534a0a06c9520856ef555275100e8b8a194de80556b336f6ed4c984c3d9795d5` |
| `V003__subject_number_and_claim.sql` | `1d3ffb5ffd60d1be5f85b93b87f52c727e7b43dad5929280123cc567ab873fb1` |
| `V004__catalog_order_and_payment.sql` | `a7ba7a8cbaf5eecaf04f117b53c1b4bfd31c31b04e9432984d6c108b6e496edc` |
| `V005__ivr_task_session_call.sql` | `2f4cdef48fd5b1cec9b5f4479e99df3359073c94bf2c45cbc5b2cf8e87ba9310` |
| `V006__trial_entitlement_issuance_reservation_usage.sql` | `830ed14c0acab61bb2ce74fd2f3a314239fc133ef59b76d53b08e1f95f36c475` |
| `V007__activation_and_consent.sql` | `bd919cf367f6713d26c7e6f1f7148e81d275c838e5e307cde13ebd014e17d659` |
| `V008__evidence_media.sql` | `2ea0c6fd2be335fddb566ce4c02fae29a0f76656538cef3592b75ca880468e7e` |
| `V009__sharing.sql` | `ac150576208a8ee3a44fdc111f00cc63ff03f6da8105fe01bade64e30c77b3ae` |
| `V010__sharing_role_least_privilege.sql` | `fadd30a3c058c8847d734f83b22af3a93b2c79ab92cba1b0d1a8a547e5f4a343` |
| `V011__sharing_public_read_least_privilege.sql` | `f5fddaf46a4a24bec427e5978364aa585f695b4ee9d03d5deb759eef0930e17b` |
| `V012__sharing_admission_least_privilege.sql` | `13e6ae056134cd48b2fa8d840119a3268efe8bfc178d4fee24e7e3feac46f828` |
| `V013__evidence_media_reader_role.sql` | `691f9a773e1a4c2d5f8c46b1be18515e1dccdbeadacfd15c5d113fcf1878e9f6` |
| `V014__database_runtime_acl_rbac_hardening.sql` | `e0e97abcc86a9e9db354e44f33925f336b3266b267cf7107e821e2420668b85a` |
| `V015__customer_business_number_read_privileges.sql` | `1697a69fd39a61a9f8f7e0c1d2d699deda965840b58f7ff9937308f5670191c3` |
| `V016__customer_subject_detail_read_privileges.sql` | `988a9876943ae07a32210bc0380128294fc823817f5b6c3d4a44a28dfdd4696f` |
| `V017__customer_evidence_read_privileges.sql` | `57f1cac30dabdaee3e08fd43baaf6e696b453473ee8753f4c5da44cb0ecafbad` |
| `V018__evidence_role_ivr_association_read_privileges.sql` | `892c607787c7bfeb0e8eed0a6235f14563fab515872ee6558263e2feada84817` |
| `V019__customer_catalog_offer_read_privileges.sql` | `32fc494347cb88acca8b8f3d882cef5d357d76195e501df45cad056f9b50659e` |
| `V020__customer_order_read_privileges.sql` | `804c46dda94cdfdf609b16057200fe5a9a526f288ef291ad82fc71edeeaf19dd` |
| `V021__audit_access_event.sql` | `03085c9eb7e1c667fd96237088cdcd4f2c7946024b321425efdb87fa30eadd75` |
| `V022__operations_trial_policy_drafts.sql` | `b54a022c6afd98192136c6dc47e8010614799cafc79139cde4eb118f77352f8b` |
| `V023__outbound_task_cancel_identity.sql` | `f797f04e10e7d764f63f98227b9b2b69d540f56482921e94d6815c9db032ed28` |
| `V024__ivr_callerless_rejected_call.sql` | `5e2f224d9bbae17532e4722fc08fdd31e2269e57d345c680202f64e4eb8ae006` |

V024 additionally remains529 LF bytes/13 LF/zero CR, signed checksum-286515914.
The existing callerless schema tests and all24 packaged migration pins remain.

## 10. Required validation commands and evidence

**Future implementation commands, not executed by this planning task.** Use
native pinned Temurin21.0.13+9, Maven wrapper3.9.9, Node22.23.4, working Docker and
PostgreSQL16. Missing runtime/toolchain/Docker is an evidence blocker, not a
reason to skip/mock tests. Record command, cwd, start/end time, exit status,
environment versions, log location/hash, failed attempts and final fresh XML
identity equality in the one S1 implementation report. Do not claim hosted CI
green or production ingress/readiness from local success.

The same focused unit/IT/full-native commands below must execute §8.1's B5 case
loops without a new test identity. Report absent/OPEN/CLEARED, both replay forms,
clearance without renewal, writer serial orders, query/role/witness/cleanup
failures, lost-ack live-risk recheck and SQL/redaction negatives separately.
The prior B5 standalone PG16.16 probe established only that discover() omits
risk and that the existing IVR grant permits SELECT; it is not any of those
confirmation tests and cannot satisfy the required4/40 or94-method evidence.

From repository root:

```bash
git diff --check
python3 -B -m unittest discover -s .github/scripts -p test_ci_validation.py
node --version
npm --prefix api/openapi ci
npm --prefix api/openapi run check:s3
```

Expected: clean diff; helper91 passing without network; exact Node pin; existing
OpenAPI checks unchanged. Generated client/bundle output remains ignored scratch,
not an added authoring path. Run unchanged A2/A3/A4/A5 commands as encoded in the
unchanged fast-contracts workflow; record historical acceptance-validator drift
separately, never rewrite models/fixtures to claim PA52 success.

From `backend`, focused unit selection:

```bash
./mvnw -B -ntp -Dtest=IvrActivationConfirmWebTests,IvrActivationConfirmConfigurationTests,IvrActivationConfirmBoundaryTests,IvrActivationConfirmSemanticsTests,IvrActivationConfirmServiceTests,JooqIvrActivationConfirmRepositoryTests,IvrActivationConfirmCodecTests,IvrActivationConfirmationTests,IvrActivationTrialTests test
```

Expected new-unit9/54, no skips/errors/failures. Run the existing PA51 focused
unit command in README unchanged as a nonregression (9/54), plus
ModuleBoundaryTests, CustomerCatalogOfferReadAclBoundaryTests,
CustomerOutboundCallTaskBoundaryTests, OperationsCatalogVersionBoundaryTests,
OperationsCatalogDraftBoundaryTests, customer activation/trial tests via the
full clean unit/native verification below. Do not mistake focused XML for the
full required class set. Explicitly run all eight affected live-consumer
classes (item15 plus the seven B3 classes), including all six item15 methods:

```bash
./mvnw -B -ntp -Dtest=IvrInboundResolveBoundaryTests,OperationsCatalogVersionBoundaryTests,OperationsCatalogDraftBoundaryTests,CustomerOrderCreationBoundaryTests,CustomerOrderReadBoundaryTests,OperationsTrialPolicyWriteBoundaryTests,CustomerOutboundCallTaskBoundaryTests,EvidenceRoleIvrAssociationAclBoundaryTests test
```

Record §9.2.2's full-file and each stage/hunk hash, live-literal positives,
independent token reversions, ordered inverse/third-state negatives and exact
new-path composition proof. These future native executions are mandatory and
not replaced by the fix-5 documentation byte audit.

```bash
./mvnw -B -ntp -Pcontainer-smoke -Dit.test=IvrActivationConfirmIT,IvrActivationConfirmConcurrencyIT,IvrActivationConfirmRollbackIT,IvrActivationConfirmRoleLeastPrivilegeIT verify
./mvnw -B -ntp clean test
./mvnw -B -ntp -Pcontainer-smoke clean verify
```

Expected focused IT4/40 with real PostgreSQL16; clean unit177/1532; full final
native177/1532+69/984=246/2516, zero failures/errors/skips. The clean full run
replaces focused XML and must be the report's final-tree verification result.
No `-DskipTests`, disabled containers, reduced native profile or cached report
substitution. Capture backend PID/transaction/role sequences, blocking-order
observations, actual constraint/SQLSTATE, database snapshots and before/after
PA25 evidence without sensitive output.

After the full run, from root, execute the **actual** full-runtime bodies3/4/5
(inventory, HTTP/JAR, firewall) with the same bash error semantics. One exact
dependency-free extraction command is:

```bash
python3 -B - <<'PY'
from pathlib import Path
import re
import subprocess
text = Path('.github/workflows/ci.yml').read_text()
job = text.split('\n  full-runtime:\n', 1)[1]
job = re.split(r'\n  [A-Za-z0-9_-]+:\n', job, maxsplit=1)[0]
lines = job.splitlines(keepends=True)
bodies = []
for index, line in enumerate(lines):
    match = re.fullmatch(r'        run: (.*)\n', line)
    if not match:
        continue
    if match[1] != '|':
        bodies.append(match[1])
        continue
    body = []
    for following in lines[index + 1:]:
        if following.strip() and not following.startswith('          '):
            break
        body.append(following[10:] if following.strip() else '\n')
    bodies.append(''.join(body).rstrip('\n') + '\n')
assert len(bodies) == 7
for body in bodies[3:6]:
    subprocess.run(['bash', '-euo', 'pipefail', '-c', body], cwd='backend', check=True)
PY
```

Expected exact source=CI=POM=fresh XML equality, actual packaged default/web
HTTP probes for both error paths, dependency/class-file/packaged-secret firewall
and all existing positive/negative controls. Preserve JAVA_HOME/toolchain used
by native build. Mutations run only in memory/disposable `/tmp` materializations,
never against checked-in migrations. After any source fix, rerun relevant
focused tests and a final clean full native verification with fresh XML and
extracted checks. Report all failures honestly; a previous passing PA51 run or
partial PA52 pass is not completion.

Final read-only scope checks from root:

```bash
git diff --check
git diff --name-only 64fa3ede1764bc98c9d71554da673c1153bea1e6
git diff --exit-code 64fa3ede1764bc98c9d71554da673c1153bea1e6 -- backend/src/main/resources/db/migration api/openapi/onecall-v1.openapi.yaml backend/ops/postgresql/pa25-runtime-identities.sql docs/16-production-ivr-protocol-spec.md
```

Also compare tracked/untracked task outputs to the exact67-path S1 registry (30 existing +21 new production +15 test/support +1 report);
`git diff` alone misses new untracked paths. Keep this plan/the old blocked
artifact/controller checkpoints unchanged during implementation. The new
boundary must enforce the source/identity/hunk mutations and raw migration
equality, not just print an inventory message. No commit is required by these
commands; staging/commit remains a separate expressly authorized action.

## 11. Documentation decision, residuals and completion report

Documentation is **required**, not deferred: additive PA52 README/runbook
overlays with exact-four admission, same-connection ownership, policy/error
authority, uncertainty behavior, current counts and PA25/rollout sequencing;
narrow docs14 §9.11 reconciliation; S1 evidence report. No OpenAPI/docs16 edit is
needed because their wire contract is already authoritative. Preserve all PA51
historical regions, migration/ACL/checksum/pin evidence and the old blocked plan.
Do not edit project-execution-control in this task or treat this plan as its
approval. Future review/closeout artifacts require their own gate authority.
The existing additive docs14 seam note and README overlay also record the
single bounded IVR risk read, identity→risk→replay→effects order and generic409
OPEN refusal (503 for uncertain reconciliation), with no new schema/grant.

| Residual / limit | Owner and destination |
| --- | --- |
| Q1 real ingress proof, service/node/body/DTMF attribution and nonce/security windows | IVR/Security/Platform; later production ingress integration/enrollment acceptance. Test adapters do not close it. |
| Q2 approved current prompt/consent/trial/allocation bounds and cutoff content | Product/Finance/Entitlement with IVR/Backend; explicit approved deployment inputs. Missing content stays typed consent-required, missing technical providers503. |
| Q3 credential/TLS/pg_hba, independent HMAC and D06/D08 custody/history | Security/Database/SRE; deployment/key-readiness runbook. Four-role capability is trusted backend authority, not a sandbox against arbitrary application code. |
| R1 switch B-leg/durable redial/recording acceptance | IVR/Telephony; separate real-line work unit; no readiness claim. |
| R2 all lifecycle/task/call writers cooperate with the lock protocol | Each owning module and Database/Backend; integration/release writer inventory and concurrency acceptance, including risk INSERT/OPEN/CLEARED under rank2 canonical-number then rank3 subject. Noncooperating direct writers remain a deployment risk; V003 triggers do not supply advisory serialization. |
| R3 exact inventory/inverse maintenance and native runtime availability | Backend/CI and Controller; implementation/review evidence. An unlisted required write path or unsatisfied native inventory is a return-to-plan issue. |
| R4 historical protocol/acceptance validator drift | Protocol/Data and Acceptance/spec owners; separate accepted-spec maintenance, never change frozen sources to hide drift. |
| R5 uncertain commit/read-only alias limitation and historical decryption keys | Backend/Database/Security/SRE; operational reconciliation readiness.503 on inconclusive alias is intentional fail-closed behavior, not automatic retry issuance. |
| R6 callerless application-only invariant/direct writer scan | Backend/IVR/Database/SRE; unchanged PA51 diagnostic/writer completeness gate; this operation neither repairs nor weakens it. |
| R7 coordinated exact-three→four credential cutover, PA25-before sequencing | Database/SRE/Platform with Backend; pre-provisioning evidence, explicit single-edge change, startup/current-tx proof and drained rollback procedure. |

This amendment specifies the B5 application-query authority without claiming
independent acceptance or S1 feasibility validation. No new schema/grant is needed.
Implementation must return a genuine newly evidenced contradiction rather than
invent DDL/privileges/policy values or expand the operation. Runtime test passes,
review acceptance, hosted checks and production prerequisites remain unproven.

S1 completion report must state: actual delivered operation and exact changed
paths/counts; all seven B3 live-consumer executions, their unchanged53 method
identities, plus item15's six unchanged methods and direct live workflow check;
§9.2.2's complete item15 prospective hash, seven stage/hunk pairs, rejection of
adapter-only/live-only/mixed/third states, each four-token reversion and OQ-B
exact21-path positive/negative native proof; per-file full/hunk hashes,
all30 inverse round trips and32
predecessor/control witnesses, live-versus-historical tamper negatives,
CI/helper/POM/workflow/README lockstep and fresh XML exact-set proof;
owner/role/connection and transaction evidence; request/normal/
current-risk gate, exact SQL/UUID binding, unchanged subject-seam/column-grant
proof, absent/OPEN/CLEARED serial orders and no-disclosure replay evidence;
Problem/replay matrix; PostgreSQL16 serial-order/savepoint/whole-rollback/
uncertainty results; every validation command/exit and final XML totals; exact
hash/inverse/JAR/firewall/PA25 evidence; preserved failed attempts; documentation
changes and finding status; residual owner/destination table; deviations or
blockers; and explicit gate/external-action status. Never label implementation
complete on source-only assertions, mocks, skipped containers or old evidence.

Planning completion: this amended v2 artifact and new fix-6 evidence only; no tests/build/native/OpenAPI/CI
validation executed by the planner, no subagents, no stage/commit/push/PR/merge/
approval/ready/reviewer request/external comment, and **no gate transition or
plan-review entry**. Stop after the artifact and concise completion message.
