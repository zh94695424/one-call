# PA52 IVR activation-confirm foundation — blocked plan

Status: **BLOCKED — STOP FOR RENEWED USER SCOPE CONFIRMATION**.

- Task: `pa52-plan-gpt-20261221-182026`; gate: `plan`.
- Date: 2026-12-21, Asia/Shanghai.
- Work unit: `PA52-ivr-activation-confirm-foundation`.
- Branch supplied at intake: `codex/pa52-ivr-activation-confirm-foundation`.
- Starting HEAD supplied at intake: `348f014973723daccdb6199e69a889a0ccdbf919`.
- Base main merge supplied at intake: `212eb6e9982391055c8409e22e3f985b840d6703`.
- This is a concrete feasibility-blocker report, **not an implementation-ready
  plan**, accepted plan, plan-review request, schema proposal or authority to code.
  Read-only source inspection established the blocker below. No build, test,
  PostgreSQL experiment or CI validation is claimed at this gate.

## 1. Confirmed goal, motivation and boundary

Implement only `confirmIvrActivation` at exactly
`POST /api/v1/ivr/calls/{callId}/activation-confirmations`. The motivation is
docs/12 §9.1 steps 3–5: trusted explicit confirmation, immutable consent,
internal activation, one-time trial and an atomic next-call decision/reservation.
docs/13's API map and docs/16's S1 message map already identify this operation;
it is not permission to implement the other protocol messages.

Success requires replay before every effect, immutable call/event identity,
changed-input/current-binding conflicts, one IVR-owned transaction, owner-only
writes, expected-denial savepoint rollback, technical/uncertain-commit fail-closed
behavior, exact credential/connection/transaction/role restoration, redaction,
and real PostgreSQL 16 concurrency/rollback plus complete CI evidence.

The binding Control stop rule is explicit at
`docs/gateflow/project-execution-control.md:91`: use accepted V001–V024 and
existing owner seams; if these cannot satisfy the operation, stop and return
the direct blocker for renewed user scope confirmation. This report exercises
that rule. The Control's intake statement that there were no blocking open
questions is not evidence that an uninspected owner API exists.

Non-goals remain production mTLS/signature/nonce windows, KMS/cipher/key custody,
provider SDKs, real telephony/B-leg, recording, settlement, payment, sharing,
other IVR operations, new orchestration/Redis/approval infrastructure and schema
expansion. No V025, column, role, grant, policy, key or production value is
proposed. No customer-login requirement may be added to anonymous trusted IVR.

## 2. Blocking finding PA52-PLAN-B1

**The required same-transaction IVR activation/consent owner operation does not
exist in current production code, and the accepted PA51 credential cannot
enter the activation owner role. Existing customer activation and trial APIs
are not substitutable.** This is an owner-seam/credential feasibility gap, not
proof that the accepted table shapes are inadequate.

### 2.1 Required predicate and ownership

`docs/14-production-data-model-and-flyway-schema-spec.md:3258` (§9.11) requires:
canonical-caller then subject lifecycle serialization; IVR-owned session/current
call locks; owner-mediated activation-head locking; event and call-purpose replay
before suspension/effects; original `GUIDE_ACTIVATION`; then
`activation-consent.record_activation_confirmation` with `MANDATORY`
propagation. That owner validates current prompt/policy/key/content and appends
`SERVICE_ACTIVATION` consent with domain `IVR_CONFIRM`, source reference
`ivr-session:` plus lowercase session UUID, and the frozen semantic fingerprint.
It alone creates/transitions the activation head. FIRST_TRIAL issuance must
retain the IVR action identity, and claim/reservation/decision/facts must share
the outer transaction. docs/12's ownership prohibition is explicit at
`docs/12-technology-stack-and-system-architecture.md:242`.

Searching production Java and V001–V024 directly finds no
`record_activation_confirmation` implementation or equivalent public IVR
activation-confirmation command. V007 defines tables and guard/immutability
functions, not that application operation. A specification name is not an
implemented database function or Java seam.

### 2.2 Direct input-to-effect traces

| Candidate | Input → predicate → downstream owner/SQL → return/raise → effect |
| --- | --- |
| Required operation | Trusted call-bound IVR `ACCEPT` → §9.11 replay/origin/policy gates → IVR-capable activation owner with mandatory outer transaction → immutable next decision → consent/head/transition/trial/reservation/facts commit together. No such owner command is present. |
| Customer activation | `CustomerSubjectActivationService.ActivationCommand` and `ActivationCaller` (`backend/src/main/java/com/onecall/core/activation_consent/customeractivation/CustomerSubjectActivationService.java:7`) → caller requires account, workspace and `MINIAPP`/`WEB`, not IVR → `DefaultCustomerSubjectActivationService.validate` at line 192 raises `SERVICE_UNAVAILABLE` for missing caller account → no usable anonymous-IVR activation. Supplying an invented account/channel is forbidden. |
| Customer transaction | `DefaultCustomerSubjectActivationService.activate` at `backend/src/main/java/com/onecall/core/activation_consent/internal/command/DefaultCustomerSubjectActivationService.java:44` → `transaction.execute` → `ActivationCommandPersistenceConfiguration` at `backend/src/main/java/com/onecall/core/activation_consent/internal/command/ActivationCommandPersistenceConfiguration.java:39` configures `REQUIRES_NEW` on its separate `activationCommandDataSource` → customer effect can commit independently of IVR failure. Its private inner mandatory template does not make its public entry join the IVR transaction. |
| Customer authorization and action | Same service at line 65 → account/workspace ownership gates at lines 77–84, customer policy comparison at lines 90–95 → transition at lines 115–117 uses caller channel, action domain `ACTIVATION` and customer account → cannot produce required anonymous IVR identity by parameter substitution. |
| Trial API | `ActivationTrialService.TrialIssueCommand` at `backend/src/main/java/com/onecall/core/entitlement_metering/activationtrial/ActivationTrialService.java:24` has no action-domain or IVR transaction witness → implementation `backend/src/main/java/com/onecall/core/entitlement_metering/internal/activation/DefaultActivationTrialService.java:104` invokes `issue_first_trial(...,'ACTIVATION',...)` → returned trial checked against that customer action at line 118 → using it for IVR would persist the wrong action domain, not satisfy `IVR_CONFIRM`. |
| Trial enlistment | Same trial implementation at line 27 binds `activationCommandTransactionManager`/`activationCommandDsl`; `scope` at line 34 requires that datasource's active resource and `activation_consent_role` → missing resource raises `Failure(UNAVAILABLE)` → does not join the PA51 IVR datasource merely because a transaction is active. |
| Existing activation lock | `OutboundTaskActivationLock.lock` at `backend/src/main/java/com/onecall/core/activation_consent/outboundtasklock/OutboundTaskActivationLock.java:6` → implementation `backend/src/main/java/com/onecall/core/activation_consent/internal/outboundtasklock/DefaultOutboundTaskActivationLock.java:19` mandates `outboundTaskTransactionManager`, checks witness and switches to `activation_consent_role` → only locks/selects head → returns optional activation, never records consent/activation. Configuration at `backend/src/main/java/com/onecall/core/activation_consent/internal/outboundtasklock/OutboundTaskActivationLockConfiguration.java:13` is outbound-task-property/datasource specific. |
| Purchase consent | `backend/src/main/java/com/onecall/core/activation_consent/purchaseconsent/PurchaseConsentService.java:6` publishes purchase lock/replay/append/fact methods with purchase input including account → no IVR activation command or head-transition operation. Repurposing this API would be a new owner contract, not existing-seam reuse. |

### 2.3 Independent credential barrier

`backend/src/main/java/com/onecall/core/ivr/internal/inboundresolve/JooqIvrInboundResolveRepository.java:39`
admits **exactly** `ivr_role`, `subject_number_role`, and
`entitlement_metering_role` as reachable roles. The surrounding membership walk
also rejects unsafe membership options/privileged reachable roles. It does not
admit `activation_consent_role`. Startup validates this before handling requests.

V007 at
`backend/src/main/resources/db/migration/V007__activation_and_consent.sql:207`
grants activation writes to `activation_consent_role`; its line 217 grants IVR
only selected reads. The existing outbound activation-lock implementation's
`SET LOCAL ROLE activation_consent_role` therefore cannot be used with the
accepted exact-three-role PA51 credential. Adding that membership would also
make PA51's exact-set validator reject the credential. This is not cured by
constructing a witness or enabling the outbound bean.

V006 does provide the real owner function
`backend/src/main/resources/db/migration/V006__trial_entitlement_issuance_reservation_usage.sql:153`:
`issue_first_trial(uuid,text,uuid,text,text,text)`, `SECURITY DEFINER`, accepts
`IVR_CONFIRM` or `ACTIVATION` and raises `P0001/TRIAL_ARGUMENT_INVALID` for bad
action inputs. Its execute grant at line 664 includes the entitlement role.
That is positive schema evidence for trial issuance, **not** a function capable
of appending activation consent/head/transition or authority for IVR to write
entitlement/activation tables directly. No assertion of schema impossibility or
need for a migration follows from B1.

### 2.4 Why not work around it

Do not widen the PA51 credential, replace exact membership checks with a subset,
borrow the customer pool, open an independent owner transaction, call another
module's internal repository, issue foreign-table writes from IVR, manufacture
an account or relabel an `ACTIVATION` trial as `IVR_CONFIRM`. Do not treat a
database permission failure as an expected policy denial. These alternatives
violate at least ownership, anonymous-IVR semantics, replay identity or atomic
rollback. Adding/rebinding an IVR-capable owner API and deciding its credential
authority would require renewed scope confirmation under the binding stop rule.

## 3. Contract facts retained, not implementation decisions

- `api/openapi/onecall-v1.openapi.yaml:3171` freezes the route and operation;
  line 6830 defines the closed `IvrActivationConfirmRequest`: required `eventId`
  (1–128), `policyCode`, `policyVersion`, `promptVersion` (each 1–64),
  lowercase 64-hex `contentSha256`, and `decision: ACCEPT`. It does not authorize
  adding body `sessionId`, `confirmationKey`, caller, subject, node or policy
  selection fields. Trusted invocation evidence must not become caller-supplied
  authority. `eventId` must additionally be nonblank before effects (§9.11).
- The OpenAPI operation describes 200 `IvrDecision`, immutable
  `ACTIVATION_NEXT_ACTION`, and identity/fingerprint conflict 409 Problems;
  docs/16 lists exactly `UNAUTHENTICATED`, `FORBIDDEN`, `VALIDATION_FAILED`,
  `IVR_ARGUMENT_INVALID`, `SESSION_IDENTITY_MISMATCH`, `RATE_LIMITED`,
  `SERVICE_UNAVAILABLE`, `INTERNAL` for this operation at its line 155.
- There is pre-existing projection wording to reconcile before coding:
  OpenAPI's operation describes missing/stale content as
  `GUIDE_ACTIVATION/CONSENT_REQUIRED`, whereas docs/14 §9.11 phase B describes
  `REJECT/CONSENT_REQUIRED`. This report chooses neither, changes neither,
  and does not silently map a domain decision into a new Problem code.
  Protocol/Data/IVR owners must identify authoritative wire projection in any
  resumed plan; this is separate from the proven missing-owner blocker.
- Replay/current-binding validation must still precede mutable effects;
  `eventId` is excluded from the semantic fingerprint. Existing call-purpose
  decisions with matching semantics must freeze the first decision, including
  when a new event arrives, and must never renew authorization.
- The detailed state machine, canonical byte serialization, trusted key-1
  evidence mapping, owner calls, database-time predicates, savepoint boundaries,
  lock order, fact identities, role restoration, error precedence and uncertain
  commit recovery are **not authorized designs here**. Filling in invented
  downstream owner behavior to appear code-generation-ready would defeat the
  explicit stop condition.

## 4. Slices and exact write authority

**Executable slice count: zero while B1 is unresolved.** If the user reconfirms
feasible owner/credential scope, recommend evaluating **one end-to-end behavior
slice** for this single frozen operation. Admission alone, owner code alone or
separate consent/trial modules do not deliver independently correct confirmation
behavior and do not deserve mechanical gates. This is a conditional minimum,
not acceptance of an implementation slice or a fixed PA52 slice override.

The entire current exact authoring allowlist is:

1. `docs/gateflow/pa52-ivr-activation-confirm-foundation-plan.md` — this report.

There is **no** source/test/CI/POM/README/schema-doc/runbook implementation
allowlist. No wildcard permission, new test identity, migration or hidden
follow-on file is authorized. No existing PA51 plan, failed-run evidence,
implementation, fix or closeout artifact is rewritten. A resumed plan must
enumerate every exact path and test method after the owner decision exists.

## 5. Validation and inventory disposition

No implementation validation commands were executed or are prescribed as a way
around B1. Existing accepted evidence is historical: the PA51 final closeout at
`docs/gateflow/pa51-ivr-inbound-resolve-foundation-final-closeout.md:30`
records native verify success, 168/1478 unit and 65/944 PostgreSQL integration
classes/methods, zero failures/errors/skips. Its implementation artifact contains
earlier failed attempts; the final fix/closeout evidence supersedes their
current-result interpretation, not their history.

No test addition means current expected totals remain 233 classes / 2422
methods, 2423 annotation lines and 65 POM IT includes. This is a source/evidence
baseline, **not a fresh execution result**. `backend/README.md:308` also records
24 migrations, 27 resources, 419 production Java / 446 main files and 291 test
Java files. The blocked documentation-only report changes none of those sets.

Known current lockstep consumers which a resumed implementation plan must
explicitly account for, without altering historical predecessor hashes:

- `.github/workflows/ci.yml:215`: live unit total; line 491 exact source/XML
  inventory helper; line 3144 PA51 identity retention; line 3420 aggregate totals;
  line 3438 exact unit/IT XML checks and current inventory message. Its packaged
  migration pins at line 4072 must remain frozen for this schema-free goal.
- `.github/scripts/ci_validation.py:26` and line 114: live unit and aggregate
  class/method constants.
- `.github/scripts/test_ci_validation.py:97`, line 252 and line 255: live helper
  expectations; line 410 and line 431: current workflow/full decoded-body hash
  consumers. An authorized workflow edit needs exact affected decoded-body
  analysis, positive controls and mutation probes, not blanket repinning.
- `backend/pom.xml`: exact Failsafe includes; `backend/README.md:291`: current
  PA51 documentation region. Preserve that historical region; any later current
  PA52 region would need explicit permission and reconciled inventories.

There is no proposed PA52 test matrix, exact method-name list or future total:
those depend on an authorized feasible owner contract. A resumed plan must
provide each input → predicate → owner SQL → result/SQLSTATE/constraint →
persisted row/version/fact/reservation assertion, including concurrent ordering,
savepoint faults, owner-restoration faults, uncertain commit and no-sensitive-
output checks. It must provide exact native commands, fresh XML equality,
static/hash consumers and PostgreSQL 16 evidence before any implementation gate.
Do not substitute the PA51 pass or fabricated totals for these obligations.

## 6. Decision request, owners and stop

Controller must return B1 for renewed user scope confirmation. Database/Security,
activation-consent, entitlement-metering and IVR/Backend owners must establish
whether an IVR-capable mandatory owner seam and its same-connection credential
authority may be added/rebound **without new schema/roles/grants**. This report
does not choose or authorize that solution. If unchanged existing-seam-only
scope remains binding, PA52 stays blocked; a separate approved foundation work
unit may be needed. Protocol/Data owners also own the wire-projection discrepancy
in §3 before a code-generation-ready plan can be issued.

Q1 ingress trust, Q2 approved prompt/policy/allocation inputs, Q3 custody and
credentials, and real telephony remain with the owners/destinations in PA51's
final closeout; they are not new PA52 deliverables or excuses to weaken fail-
closed behavior. A blocked plan neither provisions credentials nor resolves
deployment readiness.

Completion report format: outcome `BLOCKED`; artifact path; B1's missing owner
seam plus incompatible transaction/action/credential evidence; validation
`read-only inspection only`; no gate transition/staging/commit/push/PR action.
**Stop after this artifact and report. Do not enter plan review.**
