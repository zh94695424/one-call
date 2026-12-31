# PA58 — IVR call-event ingestion foundation plan

## 1. Identity, authority and gate

- Work unit: `PA58-ivr-call-event-ingestion-foundation`.
- Original task: `pa58-call-event-plan-gpt-20261231-01`. Current bounded fix task: `pa58-call-event-plan-fix1-gpt-20261231-01`; provider: OpenAI GPT through Codex; role: sole fresh high plan-fix author. Date: 2026-12-31, Asia/Shanghai.
- Worktree: `/mnt/c/Users/Administrator/.codex/worktrees/pa58-next-work-unit/codex-call`; branch: `codex/pa58-ivr-call-event-ingestion-foundation`; inspected fix-entry HEAD: `1f4423a90c1e3b87287607957ef6771d7d59e88f` (original plan-entry HEAD: `de7de8f29f375361408b2f90c013d8383bceaaed`).
- Binding scope: `docs/gateflow/project-execution-control.md`, “Active resume checkpoint - PA58”, including the preceding Validation tiering policy. This document proposes implementation; it does not authorize implementation, review, acceptance or a remote action.
- This fix turn may edit **only this plan** and add `docs/gateflow/pa58-ivr-call-event-ingestion-foundation-plan-fix-1.md`. All implementation paths below remain prospective. The Control-accepted A1–A4 findings and clarifications govern this revision; next entry is **independent A/B plan re-review**, not implementation or acceptance. Stop after read-only self-checks and reporting both artifacts.
- The Windows-format `.git` pointer does not resolve directly in this Linux shell. Read-only Git inspection used `--git-dir=/mnt/d/codex-call/.git/worktrees/codex-call --work-tree=<this worktree>` with optional locks disabled. It confirms the entry HEAD and branch. The pre-existing untracked `.codex` file is not ours and must remain untouched. Do not repair `.git`, rewrite configuration or infer cleanliness from the initially failing default `git status`.

## 2. Goal, motivation, alignment and limits

Implement only `POST /api/v1/ivr/calls/{callId}/events` (`ingestIvrCallEvent`) for an already committed parent call. PA50–PA57 can create/claim/reserve/authorize; they cannot yet ingest execution facts to finish that lifecycle. This is the missing backend transaction, not a telephony implementation.

Success means: the trusted IVR boundary admits precisely the frozen envelope and eleven closed payloads; server-computed semantic identity enforces global event replay/conflict; forward-consistent facts converge despite arrival order; contradictions have durable, redacted quarantine receipts; the first terminal wins; UNKNOWN keeps occupancy; valid reconciliation and backend-observed expiry proofs are the only applicable routes to terminal settlement/release; call, legs, task, balance, reservation, usage, Outbox and audit commit or roll back together. PostgreSQL 16, not mocks or the protocol evaluator, proves locks, constraints, concurrent winners, rollback and role restoration.

Non-goals: recording declaration/upload/completion, evidence/media lifecycle, object storage, malware scanning, live calls, B-leg local store, IVR event outbox runtime, provider adapter, production ingress, production mTLS/signature key custody, operations reconciliation endpoint/scheduler/provider query, new public operations, invented Q8/Q13/Q15/Q26/Q28 values, new dependency/pool/role/schema or module dependency edge. Recording start/end here are **call facts only**, never recording/evidence rows. No reauthorization, task recreation, redial, consent change or eligibility re-evaluation when ingesting an already authorized call's facts.

One implementation slice, **S1: trusted event ingestion through atomic terminal convergence and its evidence**. Separating “endpoint”, “persistence” and “settlement” would leave a reachable partial transaction and force duplicate validation. Concurrency/UNKNOWN/settlement are the behavioral risk and must be proved together. There is no later slice to pre-implement. If review discovers an independently deployable second behavioral boundary, return to plan review rather than quietly splitting work.

## 3. First-principles evidence and database sufficiency

Read in this order: Control; frozen architecture/design/API/protocol/security/acceptance; V001–V024; PA50 task, PA51 resolve, PA52 confirmation and PA57 authorization source/tests; current CI and inventory guards. Relevant anchors:

| Evidence | Consequence |
| --- | --- |
| `docs/12-technology-stack-and-system-architecture.md`; `docs/13-ivr-call-task-and-inbound-design.md` §6.5 | Modular monolith, owned writes and one backend event transaction; no telephony/media implementation. |
| `docs/14-production-data-model-and-flyway-schema-spec.md` §§2.5,4.25–4.27,9.0.1,9.15,9.16,9.24,10.17 | Ordered locks; source/receipt JSON shape; server fingerprints; same-transaction owner settlement; balance-before-reservation; existing Outbox identities. |
| `docs/15-production-openapi-surface-spec.md`; `api/openapi/onecall-v1.openapi.yaml:3344`, `:6886` | Existing operation, opaque A1 payload but A2 closed vocabulary, exact receipt and operation error allowlist. No OpenAPI change. |
| `docs/16-production-ivr-protocol-spec.md` §§6–6.9; `protocol/ivr/v1/ivr-protocol-v1.json`; `protocol/ivr/validate.mjs` | Eleven events, nine end reasons, ten processing reasons; authoritative terminals, UNKNOWN, zero/excess duration, backend receive-time expiry. Evaluator is a frozen fixture oracle, not production code or a substitute for SQL proofs. |
| `docs/17-production-security-design-spec.md` D10/K07 and IVR security rules | Event payload encryption is a D10 boundary, not D08 decision encryption; raw inputs, ciphertext and provider errors never leave the boundary. |
| `docs/19-production-acceptance-matrix.md` A5-IVR and A5-X-IVR rows | Local INTEGRATION coverage is required; LINE, production signatures and provider recovery remain unproved. |
| V005 `call_event` lines 264–335 | Global `uq_call_event_domain_id`, partial `uq_call_event_sequence`, immutable source with original sequence, indexed sequence nullable, parent FK, processing/reason/revision columns already exist. |
| V005 `guard_call_record_parties`, `guard_call_leg` | `started_at` and party identity immutable; terminal call is absorbing; UNKNOWN cannot rewrite its call facts while staying UNKNOWN. Do not issue cosmetic revision updates to frozen calls. |
| V006 reservation/usage/balance tables and guards | `HELD/RECONCILING/SETTLED/RELEASED`, due/attempt/error/authority/terminal columns, positive-only usage and two unique usage identities already support settlement. |
| V014 runtime ACL; V018 evidence read grant; V024 callerless rejected shape | Reuse exact existing restricted four-role IVR login; callerless rejection must remain ingestible as a known terminal parent without inventing a caller. Evidence grants do not authorize evidence writes. |
| `IvrBoundaryFilter`, `IvrWebConfiguration`, `CustomerBoundaryFilter` | Private request-wrapper trust; bounded complete body; strict canonical routes; the customer filter needs an exact event-route bypass as well as the IVR filter admission. |
| `IvrDirectAuthorizationJsonBinder`, `IvrInboundDecisionCodec`, `OutboundCallTaskSemantics` | Existing strict UTF-8/duplicate detection, canonical serializer/SHA helpers, unavailable provider and sensitive-value erasure patterns. |
| `JooqIvrInboundResolveRepository:76`, `DefaultIvrDirectAuthorizationService`, `DefaultIvrCallUsageReservation` | Existing physical datasource, witness, transaction templates, local role switch, rollback-only restoration failure, structured named-unique retry; reservation owner locks balance before reservation. |

V001 supplies owned Outbox/audit functions; V002/V003 identity/lifecycle ownership; V004 catalog; V005 IVR; V006 metering; V007 activation; V008/V009 evidence/sharing; V010–V020 harden existing grants; V021 access audit; V022 trial drafts; V023 task cancel identity; V024 rejected-call nullability. None requires modification for this endpoint. Native fixtures must migrate **all 24**, not construct hand-written stand-in tables.

Measured source baseline: 450 main Java files + 27 main resource files = 477 production files; 24 migrations. OpenAPI SHA-256 `d89f14bad0f98b73835d47562c38a19a175a2c7aeb61bfaf9b2bd73a3b1194a1`; protocol model SHA-256 `6373337d6b60035bfa5b0feafa9173cc6232e169f3431ca5227833494ab8b8ab`. SHA-256 of the UTF-8 manifest `path + " " + sha256(bytes) + "\n"`, ordered OpenAPI, protocol model, then migrations sorted by path: `67e102d5dd76e144a423891e66926a73bc2f1218e6017919680099b89a455450`. Record all individual migration hashes in implementation evidence; native Flyway checks also retain script/version/rank/checksum validation.

**Sufficiency judgment:** no proven database blocker. No V025 is planned. Neither lack of a Java collaborator nor a production provider is a missing schema feature. If a real constraint/ACL/immutable-column failure makes a frozen valid case impossible, stop with the smallest SQL reproduction, exact V001–V024 versions, SQLSTATE/constraint, required versus permitted mutation and rollback proof. Request renewed Goal Confirmation; do not widen ACLs, disable guards, change frozen JSON or invent a migration.

### 3.1 Controller-accepted contract interpretation pins

1. A0 §10.17's stored call-event digest excludes `occurredAt`, while A2 and Control require a changed occurred time to conflict. Preserve the **exact A0 stored fingerprint field set**, and also compare normalized `occurred_at` for equality on replay. The semantic replay key is `(A0 fingerprint, occurredAt)`. This is not a second durable registry or a new column. Do not add time to A0's digest or omit time from conflict checking. Tests mutate time alone and corrupt the stored digest independently.
2. A0 §9.15's excess-duration audit/quarantine wording must not erase A2's accepted communication terminal. Accept otherwise-consistent terminal call/leg/task facts and return APPLIED; metering alone enters/stays RECONCILING with `DURATION_EXCEEDS_AUTHORIZED`, no balance change, settlement, release, usage or evidence. Audit the metering anomaly separately under §8.4. “NormalProcessingOutcome” is not permission to settle excess units. The Controller has accepted this interpretation; do not mark the event QUARANTINED while applying its business facts.
3. A2 evaluator has shortcuts that are not database contracts (fallback to client time, sequence indexing only non-quarantined events, changing a leg start time). Follow Control/A0: no client-time fallback, reserve every non-conflicting provided sequence including a quarantined receipt, and never change immutable leg `started_at`. Missing ring followed by answer may create an answered callee with start=answer; a later earlier ring is observed/ignored, not backfilled into immutable start.
4. Fresh processing may mark an already UNKNOWN call's expired HELD reservation RECONCILING without changing the call: a **new UNKNOWN event** at/after the deadline can be IGNORED/ALREADY_TERMINAL for call facts and perform this owner maintenance. Same-event replay is strictly write-free; heartbeat is domain/owner-write-free (a fresh heartbeat still persists its required durable IGNORED receipt). Neither seeds/reschedules reconciliation. No automatic wall-clock scheduler is claimed; expiry alone does not cause code execution. `reconciliation_due_at=the observed database time` means immediately due, not a newly invented retry interval. Q28 polling/retry policy is not implemented.

All four decisions are accepted in Control's “PA58 plan review split - bounded plan fix 1 required”; they are no longer open interpretation choices. They do not change frozen documents. Independent re-review checks consistent implementation of these decisions; it does not substitute evaluator shortcuts or reopen Goal Confirmation.

## 4. Exact prospective affected-file allowlist

Paths below are exact; braces and directory-wide permission are not used. No deletion, rename, generated client, migration, external dependency or new module edge. All unlisted paths are unchanged. Gateflow implementation/review reports are later gate-owned artifacts, not permission in this plan-only turn.

### 4.1 New production files — 13

| Path | Responsibility |
| --- | --- |
| `backend/src/main/java/com/onecall/core/ivr/internal/callevent/IvrCallEventService.java` | Invocation/command/receipt contracts and ingest method; redacted record strings. |
| `backend/src/main/java/com/onecall/core/ivr/internal/callevent/DefaultIvrCallEventService.java` | Single orchestration/transaction entry, replay precedence and owner handoff. |
| `backend/src/main/java/com/onecall/core/ivr/internal/callevent/IvrCallEventSemantics.java` | Single executable event vocabulary, closed payload definitions, canonical identity and pure transition proposal. |
| `backend/src/main/java/com/onecall/core/ivr/internal/callevent/IvrCallEventRepository.java` | IVR-owned rows, immutable event receipt, compare/write and publication interface. |
| `backend/src/main/java/com/onecall/core/ivr/internal/callevent/JooqIvrCallEventRepository.java` | Only IVR SQL and existing Outbox/audit function calls; witnessed connection. |
| `backend/src/main/java/com/onecall/core/ivr/internal/callevent/IvrCallEventCodec.java` | D10 encrypted original payload, canonical redacted source and integrity validation. |
| `backend/src/main/java/com/onecall/core/ivr/internal/callevent/IvrCallEventProviders.java` | Narrow trusted-event-verifier and event-payload-cipher contracts. |
| `backend/src/main/java/com/onecall/core/ivr/internal/callevent/IvrCallEventConfiguration.java` | Existing opt-in persistence composition/templates; cardinality validation. |
| `backend/src/main/java/com/onecall/core/ivr/internal/callevent/IvrCallEventUnavailableProviders.java` | Conditional missing-provider, fail-closed web behavior. |
| `backend/src/main/java/com/onecall/core/ivr/internal/web/IvrCallEventController.java` | One existing POST; consumes only sealed wrapper; exact receipt DTO. |
| `backend/src/main/java/com/onecall/core/ivr/internal/web/IvrCallEventJsonBinder.java` | Transport shape/parser validation, delegates closed vocabulary to semantics. |
| `backend/src/main/java/com/onecall/core/entitlement_metering/ivrreservation/IvrCallUsageSettlement.java` | Same named-interface, MANDATORY witnessed owner settlement/observation API. |
| `backend/src/main/java/com/onecall/core/entitlement_metering/internal/ivrreservation/DefaultIvrCallUsageSettlement.java` | Balance/reservation/usage owned reads/writes and settlement Outbox/audit. |

`IvrCallUsageSettlement` lives in the **existing** `ivr-call-usage-reservation` named interface; `ivr/package-info.java`, metering `package-info.java` and module graph stay unchanged. Do not add a second reservation allocator or routing/action selector. Existing `IvrCallUsageReservation` and `DefaultIvrCallUsageReservation` remain unchanged.

### 4.2 Edited production files — 6

| Path | Exact bounded edit |
| --- | --- |
| `backend/src/main/java/com/onecall/core/ivr/internal/web/IvrBoundaryFilter.java` | Inject one event verifier provider; exact REQUEST/ERROR route, private wrapper, bounded body and event errors. |
| `backend/src/main/java/com/onecall/core/ivr/internal/web/IvrWebConfiguration.java` | Pass event verifier to same earliest IVR filter; no extra registration. |
| `backend/src/main/java/com/onecall/core/customer_iam/internal/web/CustomerBoundaryFilter.java` | Add `/events` to existing canonical IVR bypass; no broad prefix exemption. |
| `backend/src/main/java/com/onecall/core/ivr/internal/inboundresolve/IvrInboundResolveException.java` | Add only `CALL_UNKNOWN(404)` and `EVENT_ID_CONFLICT(409)`; retain existing codes/statuses. |
| `backend/src/main/java/com/onecall/core/ivr/internal/web/IvrProblemWriter.java` | Generic safe conflict title for event conflict; preserve existing session-conflict title and output shape. |
| `backend/src/main/java/com/onecall/core/entitlement_metering/internal/ivrreservation/IvrCallUsageReservationConfiguration.java` | Add settlement bean on same qualified datasource/DSL and existing opt-in profile. |

### 4.3 New test files — 13 (8 unit classes, 4 native classes, 1 fixture)

```text
backend/src/test/java/com/onecall/core/ivr/internal/callevent/IvrCallEventSemanticsTests.java
backend/src/test/java/com/onecall/core/ivr/internal/callevent/IvrCallEventCodecTests.java
backend/src/test/java/com/onecall/core/ivr/internal/callevent/IvrCallEventServiceTests.java
backend/src/test/java/com/onecall/core/ivr/internal/callevent/JooqIvrCallEventRepositoryTests.java
backend/src/test/java/com/onecall/core/entitlement_metering/internal/ivrreservation/IvrCallUsageSettlementTests.java
backend/src/test/java/com/onecall/archtests/IvrCallEventWebTests.java
backend/src/test/java/com/onecall/archtests/IvrCallEventConfigurationTests.java
backend/src/test/java/com/onecall/archtests/architecture/IvrCallEventBoundaryTests.java
backend/src/test/java/com/onecall/archtests/container/IvrCallEventIT.java
backend/src/test/java/com/onecall/archtests/container/IvrCallEventConcurrencyIT.java
backend/src/test/java/com/onecall/archtests/container/IvrCallEventRollbackIT.java
backend/src/test/java/com/onecall/archtests/container/IvrCallEventRoleLeastPrivilegeIT.java
backend/src/test/java/com/onecall/archtests/container/IvrCallEventFixture.java
```

### 4.4 Edited test files — 17

Constructor/error-loop ripple, retaining all existing test method identities:

```text
backend/src/test/java/com/onecall/archtests/IvrInboundResolveWebTests.java
backend/src/test/java/com/onecall/archtests/IvrActivationConfirmWebTests.java
backend/src/test/java/com/onecall/archtests/IvrActivationConfirmConfigurationTests.java
backend/src/test/java/com/onecall/archtests/IvrDirectAuthorizationWebTests.java
backend/src/test/java/com/onecall/archtests/IvrDirectAuthorizationConfigurationTests.java
backend/src/test/java/com/onecall/core/ivr/internal/directauthorization/IvrDirectAuthorizationSemanticsTests.java
```

Exact current inventories, owner-interface counts, source classification and strict predecessor inverses only; do not weaken historical assertions:

```text
backend/src/test/java/com/onecall/archtests/architecture/CustomerCatalogOfferReadAclBoundaryTests.java
backend/src/test/java/com/onecall/archtests/architecture/CustomerOrderCreationBoundaryTests.java
backend/src/test/java/com/onecall/archtests/architecture/CustomerOrderReadBoundaryTests.java
backend/src/test/java/com/onecall/archtests/architecture/CustomerOutboundCallTaskBoundaryTests.java
backend/src/test/java/com/onecall/archtests/architecture/EvidenceRoleIvrAssociationAclBoundaryTests.java
backend/src/test/java/com/onecall/archtests/architecture/IvrActivationConfirmBoundaryTests.java
backend/src/test/java/com/onecall/archtests/architecture/IvrDirectAuthorizationBoundaryTests.java
backend/src/test/java/com/onecall/archtests/architecture/IvrInboundResolveBoundaryTests.java
backend/src/test/java/com/onecall/archtests/architecture/OperationsCatalogDraftBoundaryTests.java
backend/src/test/java/com/onecall/archtests/architecture/OperationsCatalogVersionBoundaryTests.java
backend/src/test/java/com/onecall/archtests/architecture/OperationsTrialPolicyWriteBoundaryTests.java
```

### 4.5 Edited CI/documentation files — 6

```text
.github/scripts/ci_validation.py
.github/scripts/test_ci_validation.py
.github/workflows/ci.yml
backend/pom.xml
backend/README.md
docs/operations/ci-validation-layering.md
```

Purpose: exact current method/class/file enrollment (including test Java 318→331); four Failsafe includes; event packaged-route and both event-provider firewall probes (§5.3); current operating boundary and validation commands. No CI DAG, timeout, evidence schema, provider, dependency, runtime cache or sharding change. `ci_validation.py`'s current `UNIT_*` is 184/1588, but its pre-existing provenance `INVENTORY` still contains 177/1532 and 73/1024. Update the complete current attestation tuple to the PA58 target together with positive/negative helper fixtures and exact-head provenance tests; do not use that stale tuple as source truth or accept old artifacts as PA58 evidence.

Arithmetic: **26 new = 13 production + 13 tests; 29 edited = 6 production + 17 tests + 6 CI/docs; 55 implementation paths total**. The prospective implementation plus this plan is 56 paths; the separate fix artifact is gate bookkeeping, not a 56th implementation path (57 combined paths including both documents). This turn changes only the two authorized documents. Prospective production count 477+13=490 (463 Java + unchanged 27 resources); test Java files 318+13=331, including the new zero-test fixture. No allowlist entry changes in this fix.

### 4.6 Unchanged inventories and documentation decision

Keep all V001–V024, OpenAPI, A0–A5 design sources, protocol model/fixtures/validator, security/capacity/acceptance models/fixtures/validators, generated clients and existing Gateflow evidence byte-identical. All dependencies, all resources, all roles, four-role IVR login validator, datasource/pool/transaction-manager definitions, named-interface package declarations, current reservation allocation code, PA50–PA57 service/repository behavior and all old method identities remain. Old architecture tests may learn how to remove precisely the PA58 delta before proving their original sources, never replace their expected historical source with today's source.

Do not edit `docs/14-...` or `docs/16-...` merely to announce an implementation or resolve a discrepancy. Only backend README and CI operating document receive a current PA58 section; earlier dated sections remain historical. Record interpretation residuals here and in review adjudication. This keeps design freeze separate from implementation evidence.

## 5. Frozen transport and trusted boundary

### 5.1 Route/filter and security

Only canonical `POST /api/v1/ivr/calls/{callId}/events`, REQUEST dispatcher, no query, no extra slash/segment/matrix parameter, canonical context and UTF-8 path encoding. Reuse `IvrActivationConfirmSemantics.route` by suffix substitution, as PA57 does, rather than inventing another decoder. Decoded callId is nonblank, 1–128; no Unicode normalization or case folding. Reject percent aliases, malformed UTF-8/escape, encoded separators and noncanonical re-encoding as NOT_FOUND. Mirror this exact admission in `CustomerBoundaryFilter`; web tests execute **both filters in registered order**, not just the controller. ERROR dispatch from this endpoint to configured `/error` is sanitized INTERNAL, with no request wrapper/attribute forgery accepted.

Security remains `ivrMtls + ivrSignature`; required headers are `X-ONECALL-SIGNATURE`, `X-ONECALL-TIMESTAMP` (1–64) and `X-ONECALL-NONCE` (1–128), exactly one nonblank value, following existing filter rules. No new Idempotency-Key header. Timestamp/nonce policy is the trusted verifier's responsibility; no invented skew, replay cache, crypto key or signature algorithm implementation here.

Event verifier receives transport and complete original bytes, or **null**, never a truncated prefix, if the existing 8192-byte boundary is exceeded. Read at most 8193, strict UTF-8, strict duplicate-field detection at every nesting level, exactly one JSON document. Verify before returning parsing details. Missing/duplicate/throwing/unavailable provider gives safe 503. Typed denials are only UNAUTHENTICATED/FORBIDDEN/RATE_LIMITED; an invalid provider denial is 503. Erase temporary byte arrays on every exit; never log body/header/provider details.

`VerifiedEvent` contains authenticated service UUID, parent callId, session UUID, nodeId, protocolVersion and a non-null typed execution attestation nested in `IvrCallEventProviders` (no new file). The closed attestation alternatives are `EnvelopeAuthenticated` and `NoLineRequestProven`. The latter is a trusted verifier assertion that this call's outbound operation never issued a line request, not merely that the event signature is valid. Its immutable binding contains the same service/call/session/node/protocol identity, eventId, eventType=OUTBOUND_NOT_STARTED and digest of the exact complete body verified for this canonical route. The filter checks these bindings against the verified input and parsed command before constructing its private invocation. No proof field is added to JSON, SQL or the public API; the provider result is its only source. No caller number is necessary to report a callerless terminal or past execution after identity revocation.

`EnvelopeAuthenticated` suffices for other events but never authorizes OUTBOUND_NOT_STARTED; missing no-line proof on that event or mismatched proof binding is 403 FORBIDDEN, before any receipt/domain write. A null/malformed provider result is 503. Forged request attributes, ordinary wrappers or JSON proof claims cannot construct an invocation or upgrade envelope authentication: reject forged trust at the boundary (401 when no authentic invocation; a payload proof key remains 400 under closed-payload validation). Test a genuine available verifier returning only `EnvelopeAuthenticated` separately from a verifier returning a bound `NoLineRequestProven`; authentication alone and absence of a callee row never release units. Provider custody/actual verification are deferred; test providers assert facts only in test sources and cannot enter the runtime JAR (§5.3).

Check all captured identifiers against the stored parent/session (including node/protocol) before returning a same-call receipt; mismatch is FORBIDDEN, never an operation-unlisted SESSION_IDENTITY_MISMATCH. Global cross-call conflict discloses no receipt and precedes parent lookup (§7.1). No current customer session, active membership, consent or available-balance reauthorization gate on executed facts. Do not trust caller-supplied receive time. Only a private final `VerifiedEventRequest` in `IvrBoundaryFilter` can carry the invocation to the controller. Do not expose invocation setters.

### 5.2 Request, response and errors

Envelope keys exactly `eventId,eventType,legId?,sequenceNo?,occurredAt,payload`. Required values cannot be null. An optional key when present is non-null; omission is the absent representation. Valid JSON but unknown event/payload member, wrong payload type/value or envelope-leg requirement failure is **400 IVR_ARGUMENT_INVALID**, no event write. Malformed UTF-8/JSON, duplicate keys, trailing JSON, absent required envelope member, invalid envelope scalar/shape or >8192 bytes is **422 VALIDATION_FAILED**, except invalid eventId and semantic envelope-leg violations remain 400 as A0 §9.24 requires. Unknown top-level members are 422; A2 payload closure is 400. HTTP media type behavior remains the existing IVR bounded-body behavior; do not add a new public 415 contract.

`eventId`: nonblank, valid UTF-8 text, 1–128, exact immutable identity. `eventType`: exact enum, 1–64. `legId`: 1–64, nonblank, present only on the three leg events. `sequenceNo`: JSON integral number, 1..2147483647 (V005 integer), no fractional/exponent-to-floating coercion, string, negative or overflow. `occurredAt`: valid UTC RFC3339 instant; accept Z or zero UTC offset and normalize to canonical UTC. Require exact PostgreSQL microsecond representability (reject nonzero submicrosecond precision), to prevent a first accepted request from conflicting with its own persisted replay. Same rule for payload times. Offset not equivalent to UTC, nonfinite/unrepresentable timestamps or invalid ordering is not silently rounded. No comparison of occurredAt to client clock and no freshness/TTL authorization based on it.

Error precedence is explicit: route/security admission first; then bounded strict UTF-8/JSON parsing (malformed/duplicate/trailing/non-object input is 422). For a parsed object, absent eventId is 422; present null, non-string, blank/whitespace-only or over-128 eventId is 400 IVR_ARGUMENT_INVALID **before** other envelope/payload semantic checks, parent/global lookup or cipher. Thus invalid present eventId plus bad time, missing eventType or extra payload key is 400; malformed JSON containing an invalid-looking ID remains 422. With a valid ID, missing/null required members and invalid timestamp representation are 422; structurally valid payload contradictions/order failures and closed-payload member violations are 400. No generic schema length checker may turn invalid present eventId into 422. Existing parser/auth-first denial precedence is preserved.

For both occurredAt and payload instants, accept exact microseconds including `.123456Z`, `.123456000Z`, and equivalent `+00:00` presentations; canonicalize these to the same instant before hashing/persistence. Reject `.123456001Z`, non-UTC offsets, invalid dates, infinity and values outside the intersection of strict RFC3339/Java instant parsing and PostgreSQL timestamptz representability as 422 VALIDATION_FAILED (never round/truncate); do not invent a telephony freshness window. Valid instant order contradictions remain 400. Test boundary and DB round-trip equality, time-only conflict, and equivalent normalized spelling replay. This is a production precision rule, not permission to modify or use the evaluator's broader time acceptance.

200 response: exactly `callId,eventId,processingStatus,receivedAt`, optionally `reasonCode`; statuses APPLIED/IGNORED/QUARANTINED only. Omit absent reason, never return RECEIVED or the internal event UUID/source/fingerprint. `receivedAt` is the first persisted backend observation, not a new retry time. JSON/string/date formatting and response no-store/nosniff headers use existing writer conventions.

| Error | HTTP | Write behavior |
| --- | --- | --- |
| IVR_ARGUMENT_INVALID | 400 | No event/domain write; unknown/foreign reconciliation reference and absent/mismatched required reservation included. |
| UNAUTHENTICATED / FORBIDDEN | 401 / 403 | No event write; sanitized authenticated parent-binding failure. |
| CALL_UNKNOWN | 404 | No placeholder/session/leg/reservation/usage/Outbox/audit. |
| EVENT_ID_CONFLICT | 409 | First event receipt and every business row unchanged. |
| VALIDATION_FAILED | 422 | No write; parsing/transport-envelope failures as above. |
| RATE_LIMITED | 429 | Typed verifier denial only; no local rate policy. |
| SERVICE_UNAVAILABLE | 503 | Missing provider or uncertain persistence/integrity/restoration/commit; whole rollback when possible. |
| INTERNAL | 500 | Sanitized unexpected web/ERROR failure; never raw exception text. |

Problem is exactly existing `type,title,status,code,traceId`, `application/problem+json`; no details, SQL, credentials, full numbers or ciphertext. NOT_FOUND is a route-filter rejection, not an added operation business error. Extend old error enumeration tests with operation-specific sets so adding two codes does not accidentally advertise them on the old operations.

### 5.3 Packaged event-provider firewall

Extend the existing class-file interface scan and adversarial probes in `.github/workflows/ci.yml` to both exact interfaces `com/onecall/core/ivr/internal/callevent/IvrCallEventProviders$TrustedEventVerifier` and `com/onecall/core/ivr/internal/callevent/IvrCallEventProviders$EventPayloadCipher`. For either implemented interface, permit only an anonymous unavailable implementation matching the whole entry `BOOT-INF/classes/com/onecall/core/ivr/internal/callevent/IvrCallEventUnavailableProviders\$[0-9]+\.class`. Assert exactly one packaged implementation per seam, inspect its real class interfaces, and pin its mapping after compilation; class names alone or a permissive prefix are insufficient. The unavailable verifier and cipher remain two independent fail-closed ports; no available fallback is packaged.

For **each** seam run the unavailable anonymous positive, three interface-bearing negatives named `AlternateVerifier`/`AlternateCipher`, `FixtureVerifier`/`FixtureCipher`, and `IvrCallEventUnavailableProviders$AlternateVerifier`/`$AlternateCipher`, plus two renamed real-class negatives: feed the actual unavailable class's interface list under alternate and fixture entry names. Each must fail without relying on a fixture-name regex, proving the implemented interface controls admission. Keep compiled-file/JAR identity, full actual class scan, duplicate-entry and fixture/test bans, dependency firewall, all four inbound seams, and every confirmation/direct positive and negative probe unchanged. `IvrCallEventBoundaryTests` pins guard source/seam coverage and tamper rejection; `IvrCallEventConfigurationTests` proves default unavailable-only behavior and rejects duplicate providers. A test available verifier/cipher may exist only in the already allowlisted test files; do not add a runtime fixture or provider adapter.

## 6. Event registry and payload dictionary

Registry order/digest are frozen: `c6b769d4953db7b38d5bf1b5d396845b51a651ad38e53157f20dec978249f4e9`. `IvrCallEventSemantics` holds the one executable vocabulary consumed by binder/transition logic. Its projection must equal the existing model; no parallel event enum/map in web, repository or metering; no new resource registry.

| Order / event | Envelope leg | Payload fields, dictionary order (`?` optional) | Normal |
| --- | --- | --- | --- |
| 1 CALLER_LEG_ANSWERED | REQUIRED | `{}` | APPLIED |
| 2 CALLEE_LEG_RINGING | REQUIRED | `{}` | APPLIED |
| 3 CALLEE_LEG_ANSWERED | REQUIRED | `{}` | APPLIED |
| 4 BRIDGE_STARTED | ABSENT | `calleeLegId,callerLegId` | APPLIED |
| 5 RECORDING_STARTED | ABSENT | `{}` | APPLIED |
| 6 RECORDING_ENDED | ABSENT | `{}` | APPLIED |
| 7 CALL_TERMINATED | ABSENT | `authoritativeRecordingSeconds,bridgedAt?,calleeLegAnsweredAt?,calleeLegId?,calleeLegOutcome?,calleeLegStartedAt?,callerLegAnsweredAt?,callerLegId,callerLegOutcome,endReason,recordingEndedAt?,recordingStartedAt?` | APPLIED |
| 8 CALL_TERMINATION_UNKNOWN | ABSENT | `reasonCode` | APPLIED |
| 9 CALL_TERMINAL_RECONCILED | ABSENT | `authoritativeRecordingSeconds,bridgedAt?,calleeLegAnsweredAt?,calleeLegId?,calleeLegOutcome?,calleeLegStartedAt?,callerLegAnsweredAt?,callerLegId,callerLegOutcome,endReason,recordingEndedAt?,recordingStartedAt?,resolvesUnknownEventId` | APPLIED |
| 10 OUTBOUND_NOT_STARTED | ABSENT | `reasonCode,reservationId?` | APPLIED |
| 11 CALL_HEARTBEAT | ABSENT | `{}` | IGNORED |

Payload scalar dictionary:

- `authoritativeRecordingSeconds`: required terminal JSON integer, 0..2147483647 (call_record integer); compare to bigint authorization without narrowing. Over authorization is not parse rejection or clamping.
- `callerLegId`, `calleeLegId`: nonblank UTF-8 string, 1–64; distinct if both given. Caller required for the two terminal payloads; callee conditional. No wire `leg_type` or `direction`.
- `callerLegOutcome`, `calleeLegOutcome`: exactly ENDED or FAILED; required caller; callee required iff a callee is represented by the terminal. If existing callee facts would be silently omitted, quarantine; no deleting them. Outcome must agree with §7 mapping.
- `callerLegAnsweredAt`, `calleeLegStartedAt`, `calleeLegAnsweredAt`, `bridgedAt`, `recordingStartedAt`, `recordingEndedAt`: UTC instants as above; optional facts are absent, not null. Associated callee fields require calleeLegId. Existing time may supply an omitted time but cannot be contradicted by a supplied time.
- `endReason`: exactly the nine values in §7.3, no arbitrary strings.
- `reasonCode`: UNKNOWN exactly LINE_OUTCOME_UNKNOWN; not-started exactly AUTHORIZATION_EXPIRED; not the ten processing codes.
- `resolvesUnknownEventId`: nonblank 1–128, same identity rules as eventId; must reference a same-call APPLIED CALL_TERMINATION_UNKNOWN receipt, never merely a matching raw payload.
- `reservationId`: canonical UUID; optional in not-started payload only; resolve by call when omitted, reject mismatch when supplied. Required persisted reservation still must exist.

No numbers/DTMF/free-text metadata/provider data are allowed in these closed payloads. Unknown keys never get retained “for forward compatibility”. Do not add a vendor event type or use an unknown enum as a heartbeat.

### 6.1 Fingerprint, encryption, redaction and stored receipt

Use existing `OutboundCallTaskSemantics.canonical` and SHA-256 after normalizing validated instants and UUIDs, deep immutable ordered objects. Canonical sorting is UTF-16 key order, not input order; payload dictionary above specifies the set. Hash payload first: `payloadSha256=sha256(canonical(source.payload))`. Then A0 fingerprint is `sha256(canonical({callId,eventId,eventType,legId:null-or-text,payloadSha256,sequenceNo:null-or-integer}))`. No receive time, trace, processing result, revision, account state, authorized units or ciphertext in either digest. Additionally compare occurredAt as §3.1 pins. EventId is included in this A0 scope, unlike decision fingerprints.

Persist exactly:

```text
call_event.payload_redacted = {
  source: {eventType, legId: null-or-text, sequenceNo: null-or-integer, payload: <validated canonical payload>},
  receipt: {payloadSha256, eventFingerprint}
}
```

`payload_sha256` equals receipt.payloadSha256. The original sequence remains in source even when indexed `sequence_no` is NULL for sequence conflict. Call/event identity and occurrence are their immutable columns. Reconstruct first receipt from those columns plus processing_status/reason_code/received_at, not encrypted arbitrary response JSON. Recompute both hashes from stored source and compare with stored metadata; corrupt/missing/incomplete rows are unavailable, not legitimate replay.

New `EventPayloadCipher` is scoped explicitly to `IVR_EVENT`/D10, using the same sealed-result/envelope pattern as the D08 provider, not D08's key/purpose. Seal complete original validated payload bytes in V005's `v1.<key-reference>.<body>` envelope, whose key reference retains version for later decrypt; reject null/malformed envelope. Encryption provider owns authenticated encryption/nonce/AAD and historical-key access; this plan does not implement keys. Bind callId/eventId/eventType/occurredAt and payload hash as authenticated context in its contract. Resolve a missing cipher as the existing unavailable seam rather than preemptively rejecting an otherwise authenticated replay. Cipher availability is checked by `seal` only after global precheck, known-parent binding, rank-1/4 locks and locked global recheck establish a fresh candidate (§8.2). Never seal speculatively before identity lookup or before that recheck. A fresh candidate calls seal once per fresh transaction attempt before event insertion or domain/owner/publication writes; an insert race retry that discovers the winner calls it zero times. No global eventId lock is invented; the existing unique constraint still arbitrates cross-call races.

The event cipher can be unavailable in local/web default configuration: a fresh candidate then fails 503 and rolls back before any event/call/leg/task/balance/reservation/usage/Outbox/audit write. Valid replay of APPLIED, IGNORED or QUARANTINED returns the exact first receipt with **zero cipher calls**, including unavailable/throwing cipher cases. Conflict, invalid input and unknown fresh parent likewise make zero cipher calls. Replay verifies persisted semantic projection without decrypting raw payload. An authentic, integrity-valid stored row is authoritative; never refresh ciphertext on replay. Verifier authentication remains mandatory on replay; this does not make an unavailable verifier usable.

Only bounded safe source fields survive redaction. No arbitrary raw-body logging, full phone, signature, nonce, ciphertext, key reference, HMAC, internal SQL or exception cause in wire, Outbox or audit. All sensitive record `toString()` methods return `[redacted]`. Clear original body/canonical plaintext buffers after use; do not claim guaranteed JVM heap zeroization. Receipt does not expose hashes. Do not store a duplicate plaintext raw envelope or a second receipt table.

## 7. Deterministic state machines

Compute a **pure transition proposal before applying SQL**. A failed semantic proposal cannot leave a newly created leg, updated call, terminal task or metering change. Validate the entire terminal bundle first, including all existing leg/time facts. The durable event is independent of whether its proposal applies.

### 7.1 Precedence, replay and sequence

1. Complete transport/semantic envelope validation and trusted attestation, including route/body call binding, then nonlocking global `(IVR_EVENT,eventId)` precheck **before parent validation**. Validate any persisted row's immutable source/receipt integrity. A different stored callId or changed semantic identity is EVENT_ID_CONFLICT, even when the requested parent is unknown; never return that row's receipt or parent data. A matching same-call row is only a replay candidate until its real parent/session binding and the locked recheck are complete. Corrupt/nonfinal stored rows fail unavailable, not replay/conflict by guessed metadata.
2. Discover the requested parent nonlocking. If absent, perform a fresh nonlocking global identity recheck before deciding: a now-visible other-call identity is EVENT_ID_CONFLICT; only an absent identity yields CALL_UNKNOWN with no placeholder. If a matching same-call event becomes visible, rediscover its parent in a fresh read and continue the normal lock/binding path; do not infer corruption from a stale pre-commit parent lookup. A matching stored event whose parent is still absent violates the FK/integrity contract and is unavailable, never a fabricated receipt. Under READ_COMMITTED the final absent identity read is the not-found decision point; it does not promise exclusion of a later concurrent commit. When a parent exists, acquire rank 1 then rank 4 locks (§8.2), authenticate its session and reread global identity before any seal/write. Matching recomputed fingerprint plus normalized occurredAt returns the original final receipt, no revision/time/Outbox/audit/maintenance/cipher call. Any changed call/type/leg/sequence/payload/time is EVENT_ID_CONFLICT; compare original source sequence, not its nullable index. If identity is absent at locked recheck, proceed as fresh; a cross-call insert after this check is handled only by the named unique/savepoint retry (§8.5). No global identity or missing-parent row lock/schema is added.
3. Under parent locks, validate same-call reconciliation reference and not-started reservation identity (400, no insert). Validate immutable role/leg identity; then evaluate sequence. Sequence collision takes SEQUENCE_CONFLICT precedence over ordinary fact transition; retain original sequence in source, set index NULL. Otherwise preserve provided positive index for APPLIED, IGNORED **and** QUARANTINED. Omitted sequence stays NULL. Never wait for a sequence gap, reorder existing receipts or enqueue a deferred event application.
4. Unknown same-call callee answer without a preceding ring can create the answer-derived callee; a bridge referring to nonexistent/foreign legs is LEG_UNKNOWN. Envelope roles are derived; no global legId lookup can adopt another call's leg. Same textual legId on two calls is valid because V005 identity is `(call_id,leg_id)`; “foreign” is a reference not belonging to the current aggregate, not globally banning the string. Conflicting role, same caller/callee ID or second different leg of the same role is CONTRADICTORY_FACT.
5. Heartbeat after the above replay/sequence rules is IGNORED/HEARTBEAT_IGNORED with **no** business mutation. Sequence-conflicting heartbeat is still SEQUENCE_CONFLICT. Validate malformed payload before even heartbeat handling.
6. Terminal absorption and UNKNOWN restrictions below, then active-call transitions. Final event status is written once, with a revision compare; never transition an already final receipt. No background re-application of quarantined events.

Processing reasons are exactly: LEG_UNKNOWN, SEQUENCE_CONFLICT, CONTRADICTORY_FACT, CALL_TERMINAL, ALREADY_TERMINAL, AUTHORIZATION_NOT_EXPIRED, OUTBOUND_ALREADY_STARTED, USE_RECONCILIATION_EVENT, NOT_UNKNOWN, HEARTBEAT_IGNORED. APPLIED normally has no reason. An identical nonterminal fact under a new eventId may be IGNORED without a reason; do not invent DUPLICATE or OUT_OF_ORDER codes.

### 7.2 Active-call facts

| Event | Forward rule | Ignore/quarantine |
| --- | --- | --- |
| CALLER_LEG_ANSWERED | Create CALLER/INBOUND ANSWERED; start=answer=occurredAt. | Existing same answer is IGNORED; differing role/answer or second caller is contradictory. |
| CALLEE_LEG_RINGING | Create CALLEE/OUTBOUND RINGING; start=occurredAt. | Same ring is IGNORED; late ring at/before already accepted answer is IGNORED without changing immutable start; conflicting later ring is contradictory. |
| CALLEE_LEG_ANSWERED | Existing RINGING advances to ANSWERED when occurredAt >= start; if absent create ANSWERED with start=answer=occurredAt. | Same accepted answer ignored; earlier than start, different answer, wrong role/terminal-leg change contradictory. |
| BRIDGE_STARTED | Both specified same-call legs exist, distinct, ANSWERED; occurredAt >= both answer times; set bridged_at once. | Missing leg LEG_UNKNOWN; unanswered/timing/second bridge mismatch contradictory; exact same bridge ignored. |
| RECORDING_STARTED | bridged_at exists; occurredAt >= bridge; set recording_started_at once. | Missing prerequisite/reversed/different start contradictory; same start ignored. |
| RECORDING_ENDED | recording_started_at exists; occurredAt >= start; set recording_ended_at once. | Missing prerequisite/reversed/different end contradictory; same end ignored. |

Call `started_at` is immutable in V005 and can be NULL on a resolved call; never fill it from these events. Established leg start times are immutable. Updates are explicit field/revision comparisons, not generic entity saves. Arrival gaps do not stop later authoritative terminal bundle application.

### 7.3 Authoritative terminal bundle and task mapping

CALL_TERMINATED accepts only ACTIVE; CALL_TERMINAL_RECONCILED accepts only UNKNOWN with valid reference. Reconciliation on a non-UNKNOWN call is QUARANTINED/NOT_UNKNOWN (same-event replay still precedes this). CALL_TERMINATED on UNKNOWN is QUARANTINED/USE_RECONCILIATION_EVENT. Missing/foreign/non-APPLIED unknown reference is 400 before event insert, not an invented quarantine code.

Merge supplied optional facts with previously accepted facts: no differing non-null value, removal or invented timestamp. Require caller start/answer evidence for a missing caller row; require start or answer evidence for a missing callee (derive start from supplied answer only when no start is supplied). An existing un-answered callee can be ended/failed without an answer. Caller/callee identities/outcomes must agree with the role and mapping. Once callee exists, terminal cannot hide it. Bridged fact needs both answered legs. Require chronological `callerAnswer <= bridge <= recordingStart <= recordingEnd <= occurredAt` for present/effective facts, `calleeStart <= calleeAnswer <= occurredAt`, bridge >= callee answer, and all leg starts/answers <= end. Omitted middle times are not fabricated; prerequisites must be available from payload or stored facts. Seconds >0 require effective recordingStart; absent effective recordingStart requires zero seconds. Differences/reversed/impossible facts produce CONTRADICTORY_FACT and no business proposal.

| endReason | Call | Task if linked | Caller outcome | Callee outcome if present |
| --- | --- | --- | --- | --- |
| CALLER_HANGUP_AFTER_BRIDGE | ENDED | COMPLETED | ENDED | ENDED |
| CALLEE_HANGUP_AFTER_BRIDGE | ENDED | COMPLETED | ENDED | ENDED |
| RECORDING_LIMIT_REACHED | ENDED | COMPLETED | ENDED | ENDED |
| CALLER_HANGUP_BEFORE_BRIDGE | FAILED | FAILED | ENDED | FAILED |
| CALLEE_BUSY | FAILED | FAILED | ENDED | FAILED |
| CALLEE_NO_ANSWER | FAILED | FAILED | ENDED | FAILED |
| CALLEE_REJECTED | FAILED | FAILED | ENDED | FAILED |
| B_LEG_FAILED | FAILED | FAILED | ENDED | FAILED |
| BRIDGE_FAILED | FAILED | FAILED | ENDED | ENDED |

Post-bridge reasons require bridge fact; before-bridge/no-answer/busy/rejected/B-leg/bridge-failed meanings cannot contradict an already established bridge or answered-leg outcome. Do not infer task success from positive duration: FAILED calls may have billable seconds. Write call `ended_at=occurredAt`, authoritative_seconds, mapped status and end_reason in one update; end represented legs at occurredAt with the same reason. Only mapped CLAIMED task linked bidirectionally to this call advances to COMPLETED/FAILED, setting terminal_at/updated_at to backend processing time and reason_code to the mapped reason, preserving claimed identity and incrementing revision. No task for direct path, no PENDING cleanup/expiry, no claimed task reopened. Inconsistent task linkage/status is persistence integrity failure and whole rollback, not a partial call terminal.

### 7.4 Terminal absorption and UNKNOWN

Terminal means ENDED/FAILED/REJECTED (callerless REJECTED included). After terminal, fully already-proven facts are IGNORED/ALREADY_TERMINAL; any adding/changing fact is QUARANTINED/CALL_TERMINAL, no revision changes. Compare effective terminal fields, all supplied optional facts, end reason, occurrence and authoritative seconds; no duration-only comparison. Late identical ring/answer/bridge/recording facts match their stored times and role. A different terminal cannot add even a missing optional time. The reconciliation-specific NOT_UNKNOWN rule applies after validating its reference. No ignored/late terminal re-enters settlement.

ACTIVE + CALL_TERMINATION_UNKNOWN: APPLIED; set only status UNKNOWN, end_reason LINE_OUTCOME_UNKNOWN and call revision; ended_at/authoritative_seconds remain NULL, preserve other call facts and legs. Task remains CLAIMED; no balance decrement, usage, terminal task, release or renewed authorization. The first APPLIED UNKNOWN event remains the durable reference. A later new UNKNOWN event is IGNORED/ALREADY_TERMINAL for call facts and cannot become a second authoritative reference. Before expiry reservation stays HELD. On an eligible fresh UNKNOWN observation at/after expiry the owner moves HELD to RECONCILING, due immediately at observed time, increments attempts once, records LINE_OUTCOME_UNKNOWN, no balance change. An already RECONCILING reservation is not repeatedly rescheduled by replay or heartbeat. Active-call unique index includes UNKNOWN, so competing PA51/PA57 remains blocked.

While UNKNOWN, never UPDATE call_record fields **or revision** for ordinary progress; V005's UNKNOWN guard forbids it. It does not freeze the separate owned call_leg rows. After the normal replay/reference/sequence precedence, apply §7.2's same forward-only rules to CALLER_LEG_ANSWERED, CALLEE_LEG_RINGING and CALLEE_LEG_ANSWERED: a missing valid owned leg may be inserted, a RINGING callee may advance to ANSWERED, identical/late consistent facts are IGNORED, and role/time/terminal-leg contradictions are QUARANTINED/CONTRADICTORY_FACT. Preserve established leg identity and started_at under guard_call_leg; never regress terminal legs. Only actual leg inserts/changes and the event receipt/publication are written; no parent revision bump, task transition or metering maintenance follows ordinary leg progress. Parent/session locks still serialize writers. An out-of-order consistent fact must not be quarantined solely because the parent is UNKNOWN.

BRIDGE_STARTED, RECORDING_STARTED and RECORDING_ENDED while UNKNOWN cannot fill call-record-only facts under V005. If the same fact is already fully proven with matching prerequisites, return IGNORED without call UPDATE; a missing or different fact is QUARANTINED/CONTRADICTORY_FACT (missing/foreign bridge leg still takes LEG_UNKNOWN under §7.1). Preserve it only in that immutable event source, not as an applied call fact. A later reconciliation may explicitly supply the missing bridge/recording times; never silently merge quarantined sources into authoritative state. Quarantine/ignore produces no business mutation.

A not-started claim on UNKNOWN is USE_RECONCILIATION_EVENT, never a release. Valid CALL_TERMINAL_RECONCILED merges its consistent bundle with all **accepted stored leg facts**, then atomically changes UNKNOWN to ENDED/FAILED and performs owner settlement/release. Omitted optional times may come from these legs, so a delayed valid leg event cannot make a concise reconciliation impossible. Native proof: create caller answer at t0 and callee ring at t1; accept UNKNOWN; deliver CALLEE_LEG_ANSWERED at t2>=t1 after UNKNOWN, assert APPLIED and only callee state/answered_at/revision change with parent/owner snapshot unchanged; deliver reconciliation at t3>=t2 referencing that first APPLIED UNKNOWN, naming both legs and valid outcomes, endReason=CALLER_HANGUP_BEFORE_BRIDGE and seconds=0, **omitting** callerLegAnsweredAt/calleeLegStartedAt/calleeLegAnsweredAt. Stored times satisfy the bundle, call/task become FAILED, reservation releases exactly once, no usage fact. Also test missing-leg insertion, identical late ring/answer, contradictory answer, forbidden bridge/recording progress, and replay of delayed leg/reconciliation with no new writes. No external IVR query under locks; this endpoint receives a trusted authoritative bundle, not an operations polling implementation.

### 7.5 OUTBOUND_NOT_STARTED

Trusted verifier must supply the typed, correctly bound `NoLineRequestProven` result (§5.1); envelope authentication and absence of backend callee rows alone are not proof. Unproven/forged assertions are denied before transaction, not persisted as authoritative no-start events. Require a committed reservation for this call and subject, optional payload reservation match, a still nonterminal ACTIVE call, no accepted callee/ring/answer/bridge/recording outbound fact and no non-null backend start evidence. Caller answer alone is allowed. Compare the **first backend-observed receive time** to persisted authorization_expires_at. Equality permits expiry; earlier is QUARANTINED/AUTHORIZATION_NOT_EXPIRED. Any outbound fact is QUARANTINED/OUTBOUND_ALREADY_STARTED (takes precedence over an early deadline). No reservation or payload mismatch is 400/no write. Missing/invalid backend receive time is unavailable/no release, never replaced by occurredAt or header timestamp.

Acceptance: call FAILED/AUTHORIZATION_EXPIRED, authoritative_seconds=0, ended_at=occurredAt; linked CLAIMED task FAILED; reservation RELEASED/IVR, reserved units removed once; no usage fact. Existing caller leg need not be manufactured or given a new unsupported terminal payload. Repeated same event returns first receipt even after deadline or state change; new identical terminal facts use terminal absorption, never a second release. An original resolve that never committed returns CALL_UNKNOWN. No speculative placeholder, no “deadline elapsed therefore unused” shortcut.

## 8. Owner seams, transaction, locks and publication

### 8.1 Composition and owner contract

Reuse `onecall.ivr-inbound.enabled=true`, persistence profile, `ivrInboundDataSource`, `ivrInboundDsl`, `ivrInboundTransactionManager`, write/read templates (REQUIRES_NEW, READ_COMMITTED, timeout five seconds, rollback-on-commit-failure). Validate qualified physical connection, template flags and provider cardinality. Default non-web remains pool-free; web-only missing verifier/cipher/persistence remains safe unavailable. No second Hikari pool, fallback manager or secret credentials. `IvrCallEventConfiguration` must not require a current policy/number-index lookup just to absorb completed execution facts; existing parent HMAC is sufficient for locking. Parent authentication is the verified immutable session/node/call binding, not current caller eligibility.

Reuse `IvrInboundResolveRepository.begin/restore/lock/time/session/call` for connection management and parent locks. New repository fetches full owned facts and leg/event records with witnessed SQL. Entitlement owner API exports only safe records:

- `observe(callId, expectedSubjectId, Witness)` reads immutable reservation association without locking to discover balanceId; never queries IVR tables.
- `settle(ValidatedTerminal(callId,reservationId,subjectId,domain,eventId,units,occurredAt,backendReceivedAt,serviceId,traceId), Witness)` locks/verifies owned association and applies positive/zero/excess outcomes.
- `observeUnknown(callId, reservationId, subjectId, backendReceivedAt, serviceId, traceId, Witness)` does bounded expiry transition only.

All use `Propagation.MANDATORY` on the existing manager and same witness (login/PID/transaction ID/connection), switch `ivr_role -> entitlement_metering_role -> ivr_role` in try/finally, and return typed immutable results. No interface imports SQL/jOOQ/DataSource/IVR internals, no foreign IVR SQL in metering. A validated terminal command is constructed only after the IVR proposal passed; a mere event UUID, RECEIVED row or unit count cannot authorize settlement. No reverse module dependency and no second registry of event/end-reason policy in metering.

### 8.2 Exact transaction sequence and ranks

1. Validate invocation/attestation and canonical source before transaction; start existing write template, begin witness. Capture `clock_timestamp()` **once before blocking locks** as the backend receive observation, normalize to DB precision and retain it across a permitted retry. This is backend receipt observation, not request-generated or line time. No fabricated clock when missing. Perform the nonlocking global identity precheck first, with no cipher/owner invocation. Then nonlocking parent discovery. For an absent parent, reread global identity as §7.1 requires and return conflict or truly fresh CALL_UNKNOWN without creating anything. A positive same-call replay precheck still requires actual parent/session authentication and a locked recheck before receipt disclosure.
2. From immutable parent caller_number_hmac acquire rank **1** `ivr.caller:<hmac>` (all event requests for a non-callerless call, to cooperate with PA50–PA57 settlement/authorization). No fabricated HMAC for V024 callerless REJECTED. There is no rank 2/3 eligibility lock: call ownership cannot be changed by these events; those writers also cooperate on caller rank 1. Rank **4**: lock real inbound_session first, then call_record, reread and check the discovery/attestation identities. No activation lock.
3. Under these locks recheck parent/session binding and global event identity, including persisted source/receipt integrity, before any cipher invocation or event mutation. Matching replay returns immediately with zero cipher calls; cross-call/changed semantics conflict. Only an absent identity after this locked recheck is a fresh candidate. No platform.idempotency_record at rank 10: IVR_EVENT uses its V005 row, not a second idempotency store.
4. Load owned legs ordered by leg_id for deterministic reads; the parent lock serializes their writers. Validate reference/reservation association, sequence and complete proposal. For this fresh candidate only, call EventPayloadCipher.seal and validate its envelope **now**, after step 3 and before event insertion, domain writes or any owner mutation. Unavailable/throwing/null/malformed seal aborts 503 with full rollback, zero new rows and all domain revisions unchanged. This one bounded cipher operation occurs under rank-1/4 locks using the existing transaction timeout; no new timeout policy or pre-lock speculative seal is permitted. Rank **11**: after successful seal, when an accepted terminal touches a task, lock the linked IVR task and verify claimed linkage/revision; no task locks for heartbeat/replay/quarantine. No ranks 5–9 needed for terminal eligibility and no foreign owner row locks.
5. Insert one event (RECEIVED, or already-final QUARANTINED for preclassified leg/sequence conflict) with immutable encrypted source and first received_at. Place an IVR-owned same-connection recovery savepoint immediately before insert, before any call/task/owner effect. Sequence conflict detected under call lock is inserted with sequence index NULL; no 23505-to-500 normal path.
6. Apply validated IVR call/leg/task proposal, or no proposal for ignore/quarantine except the explicitly accepted fresh UNKNOWN owner observation (§3.1.4/§7.4). Owner observation discovers balanceId nonlocking; rank **12** owner locks selected balance(s), ascending UUID, **then** usage_reservation, **then** usage_fact identity/insert. Verify association, revisions, state and backend time again. Never lock reservation first. No external I/O/provider query in this phase: the sole bounded cipher call already completed in step 4. Ordinary leg progress under UNKNOWN changes only owned legs; a call UPDATE to bump revision is forbidden.
7. Finalize event status/reason exactly once from RECEIVED with revision guard; no committed RECEIVED row. Collect safe publication descriptions without inserting early Outbox/audit while later owner locks are still needed. Ranks **14,15**: append all Outbox rows first, then all audit facts, then commit. Owner returns safe publication result or exposes a same-transaction publication completion on the same owner seam; do not append owner audit inside `settle` before IVR Outbox. No new generic dispatcher is needed. Verify/restores at every owner exit and outer `finally`.

All call/leg/task/reservation/balance mutations are conditional on expected id/revision/status and affected-row count 1; zero/multiple is integrity/unavailable and whole rollback. Never catch an SQL error and commit the remaining event receipt. Reads on replay perform no role-owned mutation besides transaction-local roles/locks. A preliminary wrong parent must never be used to select another balance or leak another receipt.

### 8.3 Settlement and release

With locked balance then reservation, verify callId, subject, balance and expected reservation id. No reservation is normal only for a no-authorization/no-usage call; positive usage without reservation is quarantined as contradictory before terminal proposal. Zero terminal for a known unreserved call may finish call/legs with no metering operation. A task-backed accepted terminal requires its committed reservation; missing is integrity failure.

- `1 <= units <= authorized_units`: one balance UPDATE subtracts **authorized_units** from reserved, adds units to consumed and derives status EXHAUSTED iff resulting consumed==granted (otherwise retains valid status). Check reserved >= authorized, sums, revision and current counters. In the same transaction reservation -> SETTLED, settled_units=units, authority_source=IVR, terminal_at=backend time; append one RECORDING_SECONDS usage_fact. Unused remainder is thereby released, not a second decrement.
- `units == 0`, known authoritative terminal: one balance UPDATE subtracts authorized from reserved, consumes nothing, does not mark EXHAUSTED; reservation -> RELEASED, settled_units=0, authority_source=IVR, terminal_at=backend time; no zero usage_fact.
- `units > authorized`: terminal communication facts remain accepted (§3.1); reservation ->/stays RECONCILING, due_at=backend observed time, attempts+1 for this fresh accepted observation, last_error_code=DURATION_EXCEEDS_AUTHORIZED; no balance counter/status change, usage or evidence; no tolerance, clamp or release.
- UNKNOWN: retain occupied counters; HELD before expiry, RECONCILING on fresh due observation per §7.4. No repeated replay maintenance.
- SETTLED/RELEASED is absorbing; same authority is a no-op proof, contradictory authority is not recharged. Under normal call serialization a new terminal never reaches owner a second time. Owner still verifies the two unique facts/source keys and prior reservation terminal facts; do not rely on a unique violation to define normal idempotency. Unknown or corrupted prior owner state fails closed.

Usage snapshot canonical fields are the A0 usage semantic tuple `callId,reservationId,sourceEventDomain,sourceEventId,units,usageType`; hash canonical snapshot server-side; UUIDs canonical, units integral, usageType RECORDING_SECONDS. Occurrence is accepted terminal occurredAt; created/terminal time is backend time. `uq_usage_fact_reservation_type` and `uq_usage_fact_source` are independent backstops.

### 8.4 Outbox/audit identities and ordering

Reuse V001 functions; do not create domain rows directly in platform/audit tables. IVR APPLIED event: domain IVR_EVENT, dedupe `call_event:<eventId>`, aggregate CALL_RECORD / actual call_record UUID, type CALL_EVENT_APPLIED; payload exactly `callEventId,callId,eventId,eventType,sequenceNo,occurredAt,authoritativeSeconds` (null where inapplicable, original sequence, no raw payload). IGNORED/QUARANTINED do not masquerade as CALL_EVENT_APPLIED; durable receipt plus safe audit makes them observable, no invented Outbox event type.

Owner settlement/release: domain IVR_EVENT, dedupe `usage_reservation:<uuid>:settled` or `:released`, aggregate USAGE_RESERVATION / uuid, type USAGE_SETTLED/USAGE_RELEASED; payload exactly `reservationId,callId,balanceId,subjectId,authorizedUnits,settledUnits,sourceEventDomain,sourceEventId,terminalStatus,terminalAt`. No new Outbox identity for UNKNOWN maintenance. Audit through existing append_fact with SERVICE actor/service UUID, trace ID, aggregate identifier, outcome/reason and a closed safe snapshot of event id/type/status/reason or owner outcome. No number, raw payload, ciphertext or provider/internal error in audit. Publication failure is fatal to the complete transaction. Replay publishes nothing.

### 8.5 Savepoints, named uniqueness, rollback and lost acknowledgements

Only event insertion can expose a retryable race: real SQLSTATE 23505 with structured PostgreSQL constraint name `uq_call_event_domain_id` or `uq_call_event_sequence`. Do not parse messages. Catch it inside the IVR-owned insert savepoint, rollback/release that savepoint before restoring roles, and mark the entire attempt for rollback. After proven full rollback, allow **one** fresh transaction (two attempts maximum); repeat identity checks/locks/global replay, with original backend receive time retained. Global winner replays/conflicts; sequence winner produces durable NULL-index quarantine. Never continue business effects in the aborted first attempt.

Do not retry arbitrary unique/FK/check/deadlock/timeout errors, usage unique errors or masked owner errors. Existing owner's finally may turn SQL failure into unavailable during restoration; never promise to recover a structured name from such a failure. Unexpected owner SQL means whole rollback, 503, no second settle/release. No “expected insufficient funds” denial branch at settlement: frozen reservation counters inconsistent with settlement are integrity failures, not a new refusal decision.

Owner restoration verifies physical connection, session_user, current_user, pg_backend_pid and txid_current. Failure marks the existing ConnectionHolder rollback-only. Outer `restore` uses existing SET LOCAL ROLE NONE plus witness validation, on success/error/retry; failed restoration cannot commit. No SECURITY DEFINER/owner login/temporary widening/fallback datasource. Tests inspect the returned pool connection and use a new checkout to prove no role leaks.

Lost commit acknowledgement: after uncertain commit, **read-only** existing template may return only a fully integrity-verified committed first receipt matching the attempted event/source/occurredAt and, for a candidate created by this attempt, its exact event UUID/receivedAt/ciphertext hash and final outcome. Do not retry writes or regenerate event/receipt time on uncertain commit. Missing/corrupt/nonmatching proof is 503. A client retry later can replay normally. Read-only recovery must never create a savepoint, event, Outbox/audit or reconcile reservation.

## 9. Test specification and exact inventories

Use ordinary `@Test void name()` methods only; no skipped/disabled/nested/dynamic/parameterized suites. Scenario loops inside named tests may cover finite registries. Four new native classes each contain **10** methods; eight new unit classes each contain **8** methods. New fixture has **0** methods. No old test deletion/rename or new method in an edited old class; extend existing assertions instead.

### 9.1 Unit method enrollment — 64 exact identities

Each row is an eight-method inventory; assertions after the semicolon describe the grouped obligation. All class names are the exact paths in §4.

| Class | Exact method names and assertions |
| --- | --- |
| IvrCallEventSemanticsTests | `matchesFrozenElevenEventRegistry`, `validatesClosedPayloadTypesAndBounds`, `normalizesInstantsWithoutPrecisionLoss`, `fingerprintsOriginalSequenceAndDetectsTimeChanges`, `appliesForwardAndLateLegFacts`, `validatesCompleteTerminalBundles`, `absorbsTerminalAndPreservesUnknown`, `requiresBackendExpiryAndSameCallReconciliation`; all 11 events/9 end reasons/10 processing reasons, missing/extra/null/overflow, terminal-first and no mutation proposals. |
| IvrCallEventCodecTests | `sealsD10PayloadWithAuthenticatedContext`, `storesExactSourceAndReceiptProjection`, `canonicalizesPayloadIndependentOfKeyOrder`, `recomputesStoredFingerprintAndOccurrence`, `preservesOriginalConflictingSequence`, `rejectsCorruptOrIncompleteStoredRows`, `redactsSecretsAndErasesTemporaryBuffers`, `replaysWithoutReencryptionOrNewReceiveTime`; swapped cipher context, digest/source mismatch, unavailable provider and no D08 key reuse. |
| IvrCallEventServiceTests | `validatesBeforeStartingAnyWrite`, `checksKnownParentAndTrustedBinding`, `replaysBeforeTransitionOrExpiryWork`, `quarantinesSequenceAndLegConflicts`, `convergesTerminalTaskAndOwnerAtomically`, `keepsUnknownOccupiedUntilValidReconciliation`, `usesOriginalBackendReceiveTimeForExpiry`, `boundsNamedRacesAndReadOnlyCommitRecovery`; captured order/witness and no generic retries. |
| JooqIvrCallEventRepositoryTests | `usesGlobalEventIdentityAndImmutableSource`, `locksSessionBeforeCallAndTask`, `insertsConflictingSequenceAsNull`, `writesOnlyForwardOwnedFacts`, `finalizesReceiptOnceWithRevisionGuard`, `publishesExactEventOutboxAndSafeAudit`, `usesInsertSavepointForNamedRaces`, `rejectsWrongWitnessAndAffectedRowCounts`; SQL and all publication/rollback boundaries. |
| IvrCallUsageSettlementTests | `requiresMandatoryWitnessAndSameConnection`, `locksBalanceBeforeReservation`, `settlesPositiveUnitsAndReleasesRemainder`, `releasesKnownZeroWithoutUsageFact`, `keepsExcessDurationOccupiedAndDue`, `marksExpiredUnknownWithoutReleasing`, `absorbsFirstOwnerTerminalAndUniqueFacts`, `restoresRoleAndPropagatesTechnicalFailure`; no IVR SQL, one balance update, no eligibility lookup/policy. |
| IvrCallEventWebTests | `admitsOnlyCanonicalEventRouteThroughBothFilters`, `verifiesCompleteBoundedBodyBeforeBinding`, `rejectsForgedWrappersHeadersAndAttestation`, `rejectsMalformedEnvelopeAndClosedPayloads`, `returnsExactReceiptForAllThreeOutcomes`, `mapsOnlyFrozenProblemsWithoutPrivateDetails`, `handlesErrorDispatchAndUnavailableProviders`, `keepsOldRoutesAndCustomerAuthenticationIntact`; genuine available-verifier filter-chain probes, canonical encoded call IDs, cap/duplicates, auth-first parser behavior. |
| IvrCallEventConfigurationTests | `keepsDefaultBootPoolFree`, `keepsWebOnlyEventRouteUnavailable`, `requiresExactlyOneTrustedEventVerifier`, `requiresExactlyOneD10Cipher`, `reusesQualifiedIvrTransactionInfrastructure`, `rejectsWrongTemplatesIsolationAndConnection`, `wiresSettlementInsideExistingNamedInterface`, `registersOnlyExistingFilterAndOperation`; missing/duplicate/throwing/foreign manager scenarios. |
| IvrCallEventBoundaryTests | `pinsExactAllowlistAndPredecessorInverses`, `enrollsExactSourceCiPomAndXmlMethods`, `matchesFrozenRegistryAndContractHashes`, `keepsOwnerSqlAndModuleEdgesClosed`, `enforcesRoleLockAndTransactionOrder`, `protectsSensitiveProjectionAndProviderBoundary`, `preservesMigrationsAndPackagedFirewalls`, `rejectsInventoryAndInverseTampering`; no lax source exclusions or production test/provider adapters. |

### 9.2 PostgreSQL 16 method enrollment — 40 exact identities

| Class | Ten exact method names and expected proof |
| --- | --- |
| IvrCallEventIT | `appliesAllElevenFrozenEventTypes` (finite case matrix); `replaysAllOutcomesAndConflictsAllSemanticFields` (global/cross-call/time/source); `quarantinesDuplicateSequenceWithoutLosingOriginal` (replay original index); `convergesOutOfOrderLegBridgeAndRecordingFacts` (gaps/no backwards writes); `terminalBundleCreatesMissingLegsAndMapsNineReasons` (all mappings); `absorbsLateConsistentAndContradictoryTerminalFacts` (first winner); `unknownOccupiesUntilReferencedReconciliation` (active caller index, no reauthorization); `expiresNotStartedOnlyFromBackendReceiveTime` (before/equal/after, invalid/absent/no reservation/outbound facts); `settlesPositiveZeroAndExcessDurationExactly` (counters/status/facts/outbox); `unknownParentAndCallerlessTerminalNeverCreatePlaceholders` (404 and V024 terminal). |
| IvrCallEventConcurrencyIT | `sameEventSameCallHasOneReceiptAndMutation`; `sameEventDifferentCallsHasOneGlobalWinner`; `changedPayloadAndTimeConflictWithConcurrentWinner`; `sameSequenceDifferentEventsQuarantinesOne`; `concurrentTerminalsSettleOnlyFirstWinner`; `terminalAndUnknownSerializeWithoutRelease`; `reconciliationAndLateTerminalCannotDoubleSettle`; `expiryAndOutboundFactHaveOneSafeWinner`; `settlementAndNewAuthorizationUseCallerBalanceOrder`; `taskCancellationAndEventPreserveClaimedTerminalLinkage`. Use barriers, separate real connections, observed waits/lock order and bounded joins; assert final exact rows/revisions/counters, not only HTTP status. |
| IvrCallEventRollbackIT | `cipherFailureWritesNoEventOrBusinessFacts`; `legOrTaskWriteFailureRollsBackWholeProposal`; `balanceOrReservationFailureRollsBackCallAndEvent`; `usageInsertFailureNeverDoubleDebits`; `eventAndOwnerOutboxFailureRollBackTogether`; `auditFailureRollsBackEveryOwner`; `namedEventUniqueRaceRetriesOnlyAfterFullRollback`; `unknownUniqueAndMaskedOwnerFailureNeverRetry`; `roleRestorationFailurePoisonsTransactionAndConnection`; `lostCommitAcknowledgementReturnsOnlyProvenReceipt`. Inject at actual seams, separately prove structured native constraint names, masked error behavior and no partial final RECEIVED rows. |
| IvrCallEventRoleLeastPrivilegeIT | `exactExistingFourRoleLoginPasses`; `missingExtraInheritedAdminRolesFailClosed`; `wrongManagerIsolationReadOnlyOrWitnessFails`; `ivrCannotWriteOrLockForeignOwnerRows`; `settlementUsesSameConnectionMandatoryOwnerRole`; `meteringNeverReadsIvrOrIdentityTables`; `balanceReservationUsageOrderIsObservable`; `savepointRollbackAndCheckoutRestoreRoles`; `allTwentyFourMigrationsAndGrantsRemainExact`; `receiptsAuditOutboxAndErrorsContainOnlySafeFields`. Use provisioned restricted login/TCP, not a superuser simulating roles. |

Fixture may reuse existing PA57/PA51 fixtures for setup/authorization (unmodified), but endpoint under test is production service and available-verifier boundary. Create genuine committed parents via existing flows, then use known event facts; do not mock DB or alter schema. Native class failures for unavailable Docker/PostgreSQL are failures/NOT RUN, never assumptions/skips. All blocker proofs retain logs, SQLSTATE/constraint, server version and transaction snapshots with secrets redacted.

### 9.2.1 Accepted-finding assertions within existing method budgets

All following cases extend the named methods in §§9.1–9.2, using scenario loops/helpers in the existing 13 new test paths. They add **zero** classes/method identities beyond 8×8 + 4×10 and no new fixture file. For every no-business-write assertion compare complete call/leg/task/balance/reservation/usage snapshots and revisions plus Outbox/audit counts; fresh ignored/quarantined events may add only their specified durable receipt/publications. For replay, conflict, rejected input and failed seal assert all these plus event rows unchanged.

| Closure | Unit/web assertions | PostgreSQL 16 assertions |
| --- | --- | --- |
| A1 UNKNOWN leg progress | `appliesForwardAndLateLegFacts`, `absorbsTerminalAndPreservesUnknown`, `keepsUnknownOccupiedUntilValidReconciliation`, `writesOnlyForwardOwnedFacts`: missing valid leg creation and ring→answer allowed under UNKNOWN, exact repeated fact ignored, backwards/terminal-leg change quarantined; no call-record UPDATE/revision bump. Missing bridge/recording progress quarantines, exact already stored progress ignores. | `unknownOccupiesUntilReferencedReconciliation`, `convergesOutOfOrderLegBridgeAndRecordingFacts`: run §7.4's t0/t1/UNKNOWN/t2/t3 chain against unchanged V005 under restricted roles. Reconciliation omits all three known leg times, succeeds from stored accepted facts, releases once and leaves zero usage for zero seconds. Test same-event replay, changed answer quarantine, and call-record-only bridge/recording quarantine while UNKNOWN; no trigger exception or permanently stranded legal reconciliation. |
| A2 replay before seal | `replaysBeforeTransitionOrExpiryWork`, `replaysWithoutReencryptionOrNewReceiveTime`, `usesInsertSavepointForNamedRaces`: spy call order precheck→parent locks→identity recheck→fresh seal→insert; inject winner between precheck and locks and assert no seal. Test all three replay statuses with unavailable and throwing cipher, unchanged first receivedAt/receipt, zero calls. Conflict/invalid/fresh unknown also zero calls. | `replaysAllOutcomesAndConflictsAllSemanticFields`, `cipherFailureWritesNoEventOrBusinessFacts`, `namedEventUniqueRaceRetriesOnlyAfterFullRollback`: seed legitimate receipt, then unavailable/throwing cipher and replay it; fresh unavailable/throwing/null/malformed seal gives 503, no event/domain/owner/publication writes, restored role. Global unique race after seal fully rolls back; retry reads winner with zero additional seal, no second business effect. |
| A3 global identity before parent | `checksKnownParentAndTrustedBinding`, `usesGlobalEventIdentityAndImmutableSource`: known eventId under different, unknown requested call returns 409 before parent-not-found, no receipt or parent fields; fresh identity on same unknown call returns 404. Same-call candidate must authenticate parent/session and recheck before receipt. | `unknownParentAndCallerlessTerminalNeverCreatePlaceholders`, `sameEventDifferentCallsHasOneGlobalWinner`: existing other-call identity + unknown requested parent → EVENT_ID_CONFLICT; absent identity + unknown requested parent → CALL_UNKNOWN. Both leave all rows/counts unchanged, no placeholder or foreign receipt disclosure. Inject newly visible identity between nonlocking reads to prove final identity recheck precedence; retain real cross-call unique-race proof. |
| A4 both provider firewalls | `preservesMigrationsAndPackagedFirewalls`, `protectsSensitiveProjectionAndProviderBoundary`, `requiresExactlyOneTrustedEventVerifier`, `requiresExactlyOneD10Cipher`: pin both interface guards, two unavailable positives, six interface negatives and four renamed-class negatives in total, actual-class scan/counts, and all existing probes. Removing either seam, loosening anonymous-name matching, or replacing interface scan with filename-only logic fails. | Final packaged JAR evidence in §10.4 executes §5.3 using actual compiled bytes; native tests do not substitute for this firewall. No packaged test provider or new runtime provider. |
| Typed no-line proof | `rejectsForgedWrappersHeadersAndAttestation`, `requiresBackendExpiryAndSameCallReconciliation`: valid envelope-only not-started →403; forged attribute/wrapper →401 absent authentic invocation; extra proof payload key →400; wrong call/session/node/event/body-bound typed proof →403; null provider result →503. Genuine typed proof still obeys persisted outbound/expiry/reservation rules. | `expiresNotStartedOnlyFromBackendReceiveTime` invokes both filters with the production service: unproven/forged/binding-mismatched cases leave reservation occupied with no event/owner writes; proven before/equal/after deadlines use backend time and existing 400/quarantine/acceptance outcomes. No “no callee therefore safe” shortcut. |
| Timestamp and invalid ID | `normalizesInstantsWithoutPrecisionLoss`, `rejectsMalformedEnvelopeAndClosedPayloads`, `validatesBeforeStartingAnyWrite`: test §5.2 precedence combinations and scalar/null/blank/129-character IDs, missing ID, duplicate/malformed input, zero/nonzero submicroseconds, equivalent UTC spellings, invalid UTC/date/range and payload-time errors with exact 400/422 codes. | `replaysAllOutcomesAndConflictsAllSemanticFields`: accepted microsecond times survive PostgreSQL round trip, equivalent normalized times replay, one-microsecond change conflicts, six-field digest remains exact; invalid precision/ID creates nothing. |
| Accepted §3.1 interpretations | `fingerprintsOriginalSequenceAndDetectsTimeChanges`, `keepsExcessDurationOccupiedAndDue`, `marksExpiredUnknownWithoutReleasing`: exact six-field digest plus separate occurredAt; never use evaluator client-time/sequence/leg-start shortcuts. | `settlesPositiveZeroAndExcessDurationExactly`, `unknownOccupiesUntilReferencedReconciliation`, `expiresNotStartedOnlyFromBackendReceiveTime`: over-authorized consistent communication event APPLIED with terminal call/task but reservation RECONCILING/DURATION_EXCEEDS_AUTHORIZED, unchanged counters, no usage/release/settlement/evidence and one anomaly audit. Fresh UNKNOWN before expiry keeps HELD; at/equal-after expiry seeds RECONCILING, due at backend observation and attempts+1 once, preserving occupancy. Replay/heartbeat/ordinary delayed leg never maintain owner state; later fresh UNKNOWN does not reschedule an already RECONCILING reservation. |

Test-file inventory assertions below belong in `enrollsExactSourceCiPomAndXmlMethods` and `rejectsInventoryAndInverseTampering`; stale 318 live-count expectations, wrong 331 and altered inverse hashes must fail independently of method totals.

### 9.3 Current/predecessor arithmetic and strict reconstruction

Measured entry: **184 unit classes / 1588 methods**, **73 native classes / 1024 methods**, total **257 / 2612**, **2613 annotation lines** (one existing count difference, do not “fix” it), **73 POM includes**. PA58 adds 8/64 and 4/40: target **192 / 1652 unit**, **77 / 1064 native**, total **269 / 2716**, **2717 annotation lines**, **77 POM includes**. Helpers, workflow explicit per-class sets, source scan, Surefire/Failsafe XML, package smoke and docs must agree. This is a proposed target, not executed test evidence.

Independent file arithmetic: **318→331 test Java files**, exactly +13 = 8 unit + 4 native + 1 zero-method fixture. Main Java is 450→463, main resources stay 27, production 477→490. Update the live file-count assertions in all seven existing allowlisted guards: `CustomerOrderCreationBoundaryTests`, `CustomerOrderReadBoundaryTests`, `IvrActivationConfirmBoundaryTests`, `IvrDirectAuthorizationBoundaryTests`, `OperationsCatalogDraftBoundaryTests`, `OperationsCatalogVersionBoundaryTests`, `OperationsTrialPolicyWriteBoundaryTests`. Their PA58 inverse reconstructs the exact prior **318** assertions/hashes; historical counts are not globally replaced. Enroll the new independent file-count assertion in `IvrCallEventBoundaryTests`, corresponding CI/source inventory consumers and helper positive/negative fixtures; method counts alone do not prove file enrollment. Preserve strict handling of all other allowlisted guards and fail closed if a new out-of-allowlist live consumer is discovered.

Predecessors remain exact: PA57 184/1588 + 73/1024; PA52/current pre-PA57 177/1532 + 69/984 (246/2516, 2517 annotation lines, 69 includes). Older PA51/PA50/PA49 inventory literals are recovered through their existing chain, not replaced with PA58 totals. `IvrCallEventBoundaryTests` owns exact new-production/new-test-method classification and `prePa58Source(path,bytes)` that reverses **only** explicit PA58 hunks after checking their independent current hashes. Then existing PA57 -> PA52 -> PA51 -> older inverse helpers run unchanged semantically. Keep independently frozen pre-PA58 manifest digest, migration/API hashes and per-file before/after hashes. New metering named-interface count becomes 3 files (package-info + existing allocator interface + settlement interface), reconstructed old count remains 2.

Test tampering: missing/extra/duplicate method/class/include, wrong hash, removed/duplicate/altered inverse hunk, unknown production file, unexpected XML, skipped/failed/error test, stale/future XML, changed annotation style, conditional test or fake source classifier must fail. LF/CRLF normalization is only the established line-ending normalization; never use it to accept any other byte change. Update older guards to enter PA58 reconstruction without recursive calls from the pure PA58 inverse to older inspectors. No broad name-prefix exemption.

## 10. Validation tiering, commands and evidence

Planning runs **no build, native test, contract generation or production request**. Only read-only source/hash/inventory checks and this document's self-check. Commands here are for the reviewed implementation candidate. JDK must be the repository-pinned Temurin 21.0.13+9, Maven wrapper 3.9.9; native requires functioning Docker, loopback and real `postgres:16`. Record resolved container image ID/digest and server_version_num. No H2, SQLite, mocks or skip-on-missing-Docker substitute.

### 10.1 Fast feedback (from repository root)

First focused layer, no clean full and no Failsafe:

```sh
python3 -B -m unittest discover -s .github/scripts -p 'test_ci_validation.py'
(cd backend && ./mvnw -B -ntp '-Dtest=IvrCallEvent*Tests,JooqIvrCallEventRepositoryTests,IvrCallUsageSettlementTests,IvrInboundResolveWebTests,IvrActivationConfirm*Tests,IvrDirectAuthorization*Tests,IvrCallUsageReservationTests,CustomerApiBoundaryTests,*BoundaryTests' test)
git diff --check
```

Use canonical worktree Git invocation if the Windows pointer remains unresolved; do not repair it as implementation work. Run plan/allowlist and frozen 26-file contract-manifest hash checks as §3 describes; ensure no generated, target or secret file enters the allowlist. Every fix reruns its focused class; shared filter, metering or inverse changes trigger the whole focused set above. Command selections use real JUnit method identities and fail on missing requested suites.

For an independent complete fast-unit evidence run (at most when its unit layer needs refreshing), with fresh report directory and start time:

```sh
export CI_UNIT_STARTED_NS="$(date +%s%N)"
(cd backend && ./mvnw -B -ntp clean test)
python3 -B .github/scripts/ci_validation.py unit-reports
```

Do not pass focused reports to the exact-full unit checker or treat existing XML as this run. Reused old reports require their original signed/hash provenance, not a freshly manufactured start time.

Contract checks when relevant (generate only under existing ignored `tmp`, no client source change):

```sh
(cd api/openapi && npm ci && npm run check:s3)
node protocol/ivr/validate.mjs --stage s3 --model protocol/ivr/v1/ivr-protocol-v1.json --fixtures protocol/ivr/v1/fixtures --spec docs/16-production-ivr-protocol-spec.md --a1-bundle tmp/openapi-client/onecall-v1.bundle.json --a0 docs/14-production-data-model-and-flyway-schema-spec.md
```

Frozen A3–A5 commands stay exactly those in the `contract` workflow job; rerun their relevant row on changed shared contract/model/helper inputs. A copied protocol evaluator pass is not endpoint coverage and does not authorize model edits.

### 10.2 Targeted native strategy and proof that units are skipped

Do not repeatedly run all 1652 proposed unit methods via `verify`. Use existing Surefire/Failsafe command-line filters, **no new POM profile**. First route smoke in a clean diagnostic report workspace:

```sh
(cd backend && ./mvnw -B -ntp -Pcontainer-smoke '-Dtest=__PA58_NATIVE_ONLY__' -Dsurefire.failIfNoSpecifiedTests=false '-Dit.test=IvrCallEventRoleLeastPrivilegeIT#exactExistingFourRoleLoginPasses' verify)
```

This is an approved focused strategy only after evidence proves **zero fresh Surefire testcase executions** and exactly the requested native testcase in fresh Failsafe XML (with zero skipped/errors/failures). Record before/after reports, command/log and timestamps. The sentinel deliberately matches no unit class; the flag relaxes that one selection only, not Failsafe failures. Do not assume `skipTests`, `maven.test.skip` or `skipITs` means “skip only units”; they are forbidden here. If route smoke cannot prove skipping, stop this optimization and use direct existing Failsafe goals with an explicitly compiled test tree only after review; do not silently run a full unit phase on every attempt or claim it was skipped.

Once proved, direct PA58 native feedback:

```sh
(cd backend && ./mvnw -B -ntp -Pcontainer-smoke '-Dtest=__PA58_NATIVE_ONLY__' -Dsurefire.failIfNoSpecifiedTests=false '-Dit.test=IvrCallEventIT,IvrCallEventConcurrencyIT,IvrCallEventRollbackIT,IvrCallEventRoleLeastPrivilegeIT' verify)
```

Shared-owner/transaction/locks/identity/settlement changes additionally run:

```sh
(cd backend && ./mvnw -B -ntp -Pcontainer-smoke '-Dtest=__PA58_NATIVE_ONLY__' -Dsurefire.failIfNoSpecifiedTests=false '-Dit.test=IvrInboundResolveIT,IvrInboundResolveConcurrencyIT,IvrInboundResolveRollbackIT,IvrActivationConfirmIT,IvrActivationConfirmConcurrencyIT,IvrActivationConfirmRollbackIT,IvrActivationConfirmRoleLeastPrivilegeIT,IvrDirectAuthorizationIT,IvrDirectAuthorizationConcurrencyIT,IvrDirectAuthorizationRollbackIT,IvrDirectAuthorizationRoleLeastPrivilegeIT,CustomerOutboundCallTasksIT,CustomerOutboundCallTaskConcurrencyIT,CustomerOutboundCallTaskCancellationIT,IvrCallerlessRejectedCallSchemaIT,ProductionDatabaseIdentityProvisioningIT' verify)
```

Only the implicated subset is necessary for an intermediate narrowly diagnosed fix (e.g. event-only codec does not rerun unrelated cancellation), but source/CI/POM/report identity checks still verify exactly what was selected. No complete adjacent-native rerun immediately before the final full; the final full includes all these.

### 10.3 Impact triggers

| Change | Required feedback before reuse |
| --- | --- |
| Plan/README/operating docs only | Scope/link/contract/hash checks; no claim of source-runtime invalidation when bytes unchanged. |
| Test-only, unchanged production | Affected test classes plus applicable unit layer; native classes if native test changed; source/CI/POM/XML exact inventory. Runtime evidence reusable only by hashes below. |
| Binder/semantics/codec/controller | Focused event unit/web plus direct PA58 native; both-filter route and packaged endpoint probes when boundary changed. |
| Filter/shared error/configuration/customer bypass | All old/new IVR web/config, CustomerApiBoundaryTests, architecture; genuine packaged default/custom-error routes; native configuration/role proofs. |
| Owner collaborator/task/transaction/lock/replay/expiry | Direct native plus the relevant adjacent set above, rollback/restoration and concurrency; no mock-only acceptance. |
| CI/POM/helper/inverse/evidence changes | Python helper adversarial suite; all architecture units; source/CI/POM inventories and focused-route smoke if test execution semantics changed. |
| Frozen schema/OpenAPI/protocol change appears necessary | Stop: outside allowlist; renew goal/plan rather than invalidating and rewriting freeze. |

### 10.4 Single final clean full

On the **final candidate bytes**, once fixes/reviews no longer expect code/test/CI changes, run exactly this full Maven command from root:

```sh
export CI_UNIT_STARTED_NS="$(date +%s%N)"
(cd backend && ./mvnw -B -ntp -Pcontainer-smoke clean verify)
```

This is the single acceptance clean-full command: all **192/1652** unit and **77/1064** native proposed tests, no filters/skip flags. Then run `python3 -B .github/scripts/ci_validation.py unit-reports` and the workflow's complete exact source/CI/POM/XML assertions, including **331 test Java files**; run its default and opt-in web executable-JAR smokes (including new event endpoint under default/custom error paths, unavailable-verifier + genuine available-verifier test coverage distinguished), dependency firewall, packaged-resource/migration guards and frozen A1–A5 contract evidence. Execute both new event verifier/cipher interface guards and every §5.3 unavailable/alternate/fixture/renamed-class probe against the actual packaged class files, in addition to all unchanged inbound/confirmation/direct probes. These are parts of the final evidence package, not a second Maven clean full. Preserve all existing adversarial firewall probes, toolchain assertions and redaction checks; do not replace them with a counts-only script.

If final code/test/CI/contract bytes change after this run, it was not the final candidate: invalidate affected evidence and schedule one replacement final clean full after fixes settle. “Exactly once” prohibits speculative repetitive full cycles, not accepting stale final-byte evidence. No PR push/acceptance until the actual final-byte package is green under the Controller's later gates.

### 10.5 Evidence reuse and invalidation

Every reusable record must bind command/working directory/filter, exit status, relevant Git tree **and** deterministic content manifest, exact unit/native class+method set, POM/CI/helper/contract hashes, JDK/Maven/container/dependency identities, fresh XML/log artifact SHA-256s and source candidate. Production/runtime-only reuse after test-only changes requires identical production resources/dependencies/DDL and toolchain plus explicit test-delta attribution; changed tests themselves require new execution. Never reuse PA57 logs as PA58 endpoint proof. Control/review-report-only bookkeeping can preserve runtime evidence when all relevant bytes/hashes match.

Any production/test/CI/POM/helper/relevant contract byte change invalidates affected evidence; inverse/hash updates are test changes, not “documentation only”. No broad whole-job reuse from an unverified ref, failed/cancelled job, missing artifact, old tuple, mismatched exact head or expired provenance. Local evidence is not hosted attestation. Hosted full-runtime retains exact-head CI and fail-closed provenance gating; no new sharding or concurrent cooperating database proofs on a shared PostgreSQL instance.

## 11. Residual risks and destinations

| Risk / boundary | Owner and disposition |
| --- | --- |
| A0/A2 interpretation maintenance | Controller decisions are closed in §3.1 and asserted in §9.2.1: exact digest plus separate time, APPLIED excess-duration communication fact with metering-only reconciliation, production contracts over evaluator shortcuts. Re-review verifies consistency; no open policy choice or frozen-source edit. |
| Immediate reconciliation due-time observation versus missing timer | Metering/operations owners: fresh event-driven HELD→RECONCILING is bounded here; future Q28 scheduler must coordinate attempt increments/due ownership with this seed. No polling, external query or deadline scheduler is implemented; replay/heartbeat never reschedule. |
| D10 cipher purpose/key context and trusted no-line proof are unavailable in production | IVR/security owners under Q15/Q26: typed proof and both unavailable-only packaged ports are specified; production custody/ingress cannot be claimed by synthetic providers. The bounded fresh seal holds caller/parent locks under the existing transaction timeout; a production provider's latency/readiness requires its separately confirmed integration, not a pre-replay seal optimization. |
| Java/DB timestamp precision, canonical payload and original sequence integrity | IVR implementation owner: bounds/canonicalization unit cases plus DB round-trip replay, immutable-source negative tests. |
| Global event race and owner-finally masking a SQL error | IVR/metering owners: same-call locks plus global unique/savepoint proof, only observable named event retry; masked owner failures full rollback. |
| Source inverse chains and stale helper provenance tuple | CI owner: independent predecessor hash checks, exact old/new method inventories and negative tampering tests, no silent broadening. |
| Genuine PostgreSQL ACL/grantor/role restoration differs from mock SQL | Database/Controller: restricted provisioned login, all V001–V024, PostgreSQL16 native evidence. Any proven schema insufficiency stops for renewed goal. |
| Windows Git pointer / pre-existing `.codex` / restricted local environment | Worktree Controller: read-only override for this plan, no repairs or private-file changes; cannot claim hosted, Docker or production readiness from this plan. |
| Live telephony, B-leg operation recovery, LINE/CLOUD acceptance, media/evidence, production keys | Respective IVR/media/security/operations owners and later separately confirmed work units; remain explicitly NOT PROVED. |

No benchmark, user-scale load, production deadline policy, provider no-start verification or key custody is inferred from local tests. No operations API, scheduler, new public endpoint, schema or dependency may be smuggled in to close these residuals.

## 12. Plan-only self-check and handoff

Before completion: verify only this plan and the authorized fix artifact changed; compare read-only Git/source hashes with entry state and preserve `.git`, `.codex`, all other Gateflow/Control/review and frozen files. Check exact unchanged 55-path prospective implementation allowlist with 26/29 arithmetic, 318→331 test files, 8×8 + 4×10 tests and 192/1652 + 77/1064 targets; verify no listed “new” path already exists and every “edit” path does. Record original/revised plan hashes and counts in the fix artifact; compute both final SHA-256s for completion. Never embed a document's own hash in itself.

Report task/provider, both exact paths/hashes, A1–A4 and clarification closure mapping, unchanged goal/one slice/allowlist/inventories, residuals and any blocker. Next entry: **independent A/B plan re-review** on the exact revised bytes. This turn performs no implementation, build/native/hosted execution, acceptance, staging, commit, push, PR, merge, approval, ready action, reviewer request or external comment.
