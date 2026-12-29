# PA57 IVR Direct Outbound Authorization Foundation — Plan

## 1. Authority, motivation and success

- Task/provider: `pa57-plan-gpt-20261229-104241`, sole GPT/high planner, 2026-12-29.
- Plan-fix task/provider: `pa57-plan-fix1-gpt-20261229-204421`, sole GPT/high author, 2026-12-29; entry HEAD `8df9e1ef8e3618c28c00166b552be87a7d323957`. Accepted A1/A2/A3 and duplicate B finding are mapped in `docs/gateflow/pa57-ivr-direct-outbound-authorization-foundation-plan-fix-1.md`. Controller records B's actual provider as `mimo26flash`, correcting the artifact's `gpt56terra` label.
- Plan-fix-2 task/provider: `pa57-plan-fix2-gpt-20261229-210500`, sole GPT/high author, 2026-12-29; entry HEAD `f96d91bc48237805e0365c66a1da1ef01a86f7da`. Accepted High PA57-PR-A4, exhaustive consumer audit and corrected arithmetic are mapped in `docs/gateflow/pa57-ivr-direct-outbound-authorization-foundation-plan-fix-2.md`; A1/A2/A3 and duplicate B dispositions remain binding.
- Work unit: `PA57-ivr-direct-outbound-authorization-foundation`; gate: `plan-fix-2` only.
- Binding goal: the active PA57 entry in `docs/gateflow/project-execution-control.md:44`; goal-confirmation checkpoint `074a658c947ebe1fda24b5eaf3d055cc28c27424`.
- Branch: `codex/pa57-ivr-direct-outbound-authorization-foundation`. Verified HEAD and branch using the existing worktree metadata at `/mnt/d/codex-call/.git/worktrees/codex-call71`, without repairing `.git`. Its Windows `D:/...` pointer is not directly usable by Linux Git. Initial status contains an existing untracked `.codex`; do not modify, delete or stage it.
- This plan-fix-2 changes only this plan and adds its fix-2 artifact; fix-1, Control and all reviews remain unchanged. Future implementation authority requires independent plan re-review and Controller acceptance; this task does not enter re-review or implementation.

Motivation: PA51 resolves inbound calls and PA52 confirms activation, but the legitimate no-task `ENTER_CALLEE` result cannot yet obtain the frozen direct authorization. Implement the already published operation, not a new dialing workflow.

Success means the exact authenticated POST returns one durable `DIRECT_AUTHORIZATION` decision, with one reservation on success and none on a normal refusal. Success has `action=null`, `taskMatch=NONE`, `reasonCode=DIRECT_AUTHORIZED`, null task fields, frozen seconds/cutoff, and the normalized callee only in the encrypted internal decision payload and its authenticated IVR-only response projection. Every retry returns the first result without extension, task mutation, authorization renewal or external dialing. Identity/risk failures, technical failures, concurrency and uncertain commits fail closed as specified below.

**One slice: S1, direct authorization end to end.** Both permitted purpose chains, the shared selector/codec, HTTP boundary, owner transaction, concurrency/rollback proof, CI and documentation enrollment are one externally verifiable behavior. There is no independently shippable safety boundary warranting layer-based subdivision. Internal implementation order in §9 is not a slice split.

Non-goals: task claiming, task cleanup/update/replacement/cancellation or fallback; events, recordings, settlement, payment, live telephony, B-leg stores, providers, key custody, front end, policy values, registration/login/real-name requirements, generic workflow engines, a second authorization/idempotency registry, new dependencies, new pools, new module edges, or a future media/payment abstraction. No OpenAPI operation/schema edit, V001–V024 rewrite, V025, role/grant/function/schema expansion, historical plan/report rewrite or remote action is authorized.

## 2. Direct evidence and design alignment

The following facts were read in source, not inferred from prior reports. Paths below are repository-relative.

| Authority/evidence | Verified fact and implementation consequence |
| --- | --- |
| `docs/12-technology-stack-and-system-architecture.md` §§1, 7; `docs/13-ivr-call-task-and-inbound-design.md` §§6.3–6.5 | One Java/PostgreSQL business transaction; existing IVR owns telephony. Only the no-task path collects/confirms DTMF. Unregistered/unverified callers are not banned. Post-activation `ENTER_CALLEE` is legitimate. |
| `docs/14-production-data-model-and-flyway-schema-spec.md` §§9.14, 9.21, 10.14, 10.15, 10.17, 10.18; INV-14/31/34/35; assertions T-S2-22/24/46/60/61 | Direct authorization has two valid current purpose chains, replay before fresh eligibility/effects, one balance/reservation, expected-denial savepoint, immutable decision and exact direct Outbox. Transaction section T-S2-04 is §9.14; do not confuse its identifier with the differently numbered acceptance-assertion table. |
| Accepted A0 plan §10 category-2 outcome, around line 599 | Platform completion is used where the entry uses `IVR_CONFIRM`; otherwise the unique decision is the frozen first result. Direct authorization needs no platform receipt. |
| `docs/16-production-ivr-protocol-spec.md` §§2–5; protocol model direct-success and identity rows | Seven actions, three purposes; direct success is not an eighth action or `ENTER_CALLEE`. Changed direct semantics are `409 SESSION_IDENTITY_MISMATCH`; unknown call is also 409, not `CALL_UNKNOWN`. |
| `api/openapi/onecall-v1.openapi.yaml:3260`, `:6673`, `:6858` | Existing `authorizeIvrDirectOutbound`; exact five-field closed request; all normal non-dial results are `200 IvrDecision`. `authorization` is an internal success-only object, excluded from redacted snapshots. There are exactly 49 operations. |
| A3 `docs/17-production-security-design-spec.md` D08/K06 and replay/rotation rules; accepted A3 final closeout | Use existing `IVR_DECISION`/D08 cipher seam; decrypt the original envelope, preserve hashes and projection; retain replay-compatible HMAC/key material or fail closed. No production crypto/provider implementation. |
| A5 `docs/19-production-acceptance-matrix.md` FAM-IVR and PATH-IVR-SETTLEMENT, all six axes; accepted A5 final closeout | Test normal, duplicate, timeout, ordering, recovery and denial behavior relevant here. Model coverage does not prove DB execution or LINE acceptance; `authorityRegistry` remains empty and this feature cannot claim `productionAccepted=true`. |
| V005 lines 337–387 | `uq_ivr_decision_call_purpose`, source unique `(call_id,source_event_domain,source_event_id)`, source domain `IVR_DIRECT_AUTH`, direct null-action success/reservation and permitted refusal shapes already exist. Decisions are append-only. |
| V001 `ck_idempotency_scope` and `platform.idempotency_begin` | Only `IVR_CONFIRM` and `PURCHASE` are accepted. **Do not copy PA52's platform `begin/complete` calls with `IVR_DIRECT_AUTH`, alias PURCHASE, or change this registry.** The V005 unique direct decision is sufficient for the call-scoped contract. |
| V006 reservation guards, late decision FK, grants; `DefaultIvrCallUsageReservation` | Entitlement owner already selects/locks one balance then inserts/locks the reservation; immutable cutoff/units; same physical connection with MANDATORY and literal role restoration. Direct IVR SQL must not write entitlement tables. |
| V007 grants and consent/activation guards | `ivr_role` can read the required current activation and matching consent columns, not write them. Direct is not activation confirmation and grants no trial/consent. |
| V024; `IvrInboundResolveRepository.Call` | Callerless call shape is structurally allowed only for rejected calls. Direct must not fabricate caller/subject or create a placeholder parent. Current `taskId`, `startedAt`, status and revision are available. |
| `JooqIvrInboundResolveRepository.validateIdentity/begin/restore` | Exact four SET-reachable roles: `ivr_role`, `subject_number_role`, `entitlement_metering_role`, `activation_consent_role`; restricted NOINHERIT LOGIN; no direct grants. Existing five-second REQUIRES_NEW READ_COMMITTED write/read templates and witness checks are reusable unchanged. |
| `IvrActivationConfirmRepository` / `JooqIvrActivationConfirmRepository` | Reusable narrow reads: confirmation decision/source event, session confirmation metadata, and current-binding OPEN risk. Risk is a witnessed bounded read, not a cache, wildcard read or foreign row lock. |
| `IvrSubjectIdentity.discover`; `IvrCallUsageReservation.preview/reserve` | Existing owner APIs suffice. Direct discovers but never ensures/creates a subject; no owner seam implementation changes are needed. |
| `IvrInboundResolveService.Decision`; `IvrInboundDecisionCodec` | Both currently admit only resolve/activation purposes. Codec dereferences `action.name()`, validates non-null action and has no authorization object. Extend both deliberately; merely adding a controller cannot work. |
| `IvrCallActionSelector` | PA51/52 already share routing/reservation behavior. Its existing task mode expires/claims tasks: direct must get a bounded direct entry in this same class, never execute that task branch. |
| `IvrBoundaryFilter`, `IvrWebConfiguration`, confirmation controller/binder | Existing complete-body-before-binding verifier pattern, private request wrapper, canonical route handling, error-dispatch shielding and redaction are the required model. Constructor consumers include the existing resolve/confirmation web tests. |
| `CustomerBoundaryFilter`, `CustomerWebConfiguration`; `IvrActivationConfirmConfigurationTests` | IVR filter runs at HIGHEST_PRECEDENCE, customer filter at +1 on `/*`. Customer currently bypasses only canonical resolve/activation-confirm, so direct needs its own exact bypass without importing IVR internals. The existing confirmation configuration test also constructs the IVR filter and must receive direct provider plumbing, retaining all six identities/assertions. |
| Current source enumeration, POM, `.github/scripts/ci_validation.py`, workflow and helper tests | 440 production Java, 27 resources, 467 main files, 24 migrations, 306 test Java; 177/1532 unit classes/methods and 69/984 native IT classes/methods, total 246/2516; 69 includes, 2517 annotation-scan lines, 91 Python helper identities. Four PA51 native classes total 40; four PA52 native classes total 40. These are inspected inventories, not test execution. |
| PA50/PA51/PA52 architecture tests and workflow | Historical exact manifests, method sets and reversible LF-byte chains are active checks. PA52 has 21 new-production pins, 30 inverse entries and 94 enrolled methods. New PA57 changes must project back through PA57 → PA52 → PA51 → PA50, not repin historical baselines or relax checks. |

Accepted A0/A3/A5 closeouts establish their specification authority, not fresh runtime validation. Active Control, not historical closeout wording or its older branch banner, defines PA57's current gate. No schema insufficiency was found under the decision-only replay design. If implementation proves an additional durable registry/schema/grant necessary, stop for renewed goal confirmation rather than adding one.

## 3. Unconditional implementation allowlist

This is a closed future implementation write set: **49 files, no globs, no “as needed” additions**. All listed work is part of S1; exclusions in §1 still bind. For compactness, each prefix below expands literally and only to the filenames in its row. The current plan-fix task may edit none of these other files.

| Kind | Exact directory prefix | Exact filenames and responsibility |
| --- | --- | --- |
| NEW production (8) | `backend/src/main/java/com/onecall/core/ivr/internal/directauthorization/` | `IvrDirectAuthorizationService.java` (Command/Invocation API); `IvrDirectAuthorizationSemantics.java` (validation, route, exact fingerprint); `IvrDirectAuthorizationProviders.java` (trusted verifier/facts); `IvrDirectAuthorizationUnavailableProviders.java` (only unavailable production implementation); `IvrDirectAuthorizationConfiguration.java` (existing qualified graph); `IvrDirectAuthorizationRepository.java` (direct frozen result/no-task/current-access reads/freeze); `JooqIvrDirectAuthorizationRepository.java` (IVR-owned persistence); `DefaultIvrDirectAuthorizationService.java` (atomic orchestration). |
| NEW production (2) | `backend/src/main/java/com/onecall/core/ivr/internal/web/` | `IvrDirectAuthorizationController.java`; `IvrDirectAuthorizationJsonBinder.java`. |
| EDIT production (3) | `backend/src/main/java/com/onecall/core/ivr/internal/inboundresolve/` | `IvrInboundResolveService.java` (shared decision/authorization shape and source-compatible old constructors); `IvrInboundDecisionCodec.java` (direct-only seal/open/validation); `IvrCallActionSelector.java` (bounded direct entry, shared predicates/owner reservation). |
| EDIT production (2) | `backend/src/main/java/com/onecall/core/ivr/internal/web/` | `IvrBoundaryFilter.java`; `IvrWebConfiguration.java` (direct verifier/wrapper/exact route and ERROR coverage). |
| EDIT production (1) | `backend/src/main/java/com/onecall/core/customer_iam/internal/web/` | `CustomerBoundaryFilter.java` (exact canonical direct POST bypass only, independently of `core.ivr.internal`; preserve all other route/method/encoding/context/query concealment). |
| NEW unit (4) | `backend/src/test/java/com/onecall/core/ivr/internal/directauthorization/` | `IvrDirectAuthorizationSemanticsTests.java`; `IvrDirectAuthorizationServiceTests.java`; `IvrDirectAuthorizationCodecTests.java`; `JooqIvrDirectAuthorizationRepositoryTests.java`. |
| NEW unit (2) | `backend/src/test/java/com/onecall/archtests/` | `IvrDirectAuthorizationWebTests.java`; `IvrDirectAuthorizationConfigurationTests.java`. |
| NEW architecture (1) | `backend/src/test/java/com/onecall/archtests/architecture/` | `IvrDirectAuthorizationBoundaryTests.java` (exact allowlist, inverse chain, method/source/CI/POM/XML and packaged-verifier contracts). |
| NEW native/fixture (5) | `backend/src/test/java/com/onecall/archtests/container/` | `IvrDirectAuthorizationIT.java`; `IvrDirectAuthorizationConcurrencyIT.java`; `IvrDirectAuthorizationRollbackIT.java`; `IvrDirectAuthorizationRoleLeastPrivilegeIT.java`; `IvrDirectAuthorizationFixture.java` (no test annotations). |
| EDIT adjacent tests (3) | `backend/src/test/java/com/onecall/archtests/` | `IvrInboundResolveWebTests.java`; `IvrActivationConfirmWebTests.java`; `IvrActivationConfirmConfigurationTests.java` (constructor/provider plumbing only: supply direct ObjectProvider to the changed filter constructor; retain every existing test identity/assertion). |
| EDIT historical-test adapters (3) | `backend/src/test/java/com/onecall/archtests/architecture/` | `CustomerOutboundCallTaskBoundaryTests.java`; `IvrInboundResolveBoundaryTests.java`; `IvrActivationConfirmBoundaryTests.java` (PA57 predecessor projection/new-path enrollment for unchanged historical contracts, plus current live source/POM/helper/workflow assertions per §8.3). |
| EDIT live-count/CI consumers (7) | `backend/src/test/java/com/onecall/archtests/architecture/` | `CustomerCatalogOfferReadAclBoundaryTests.java`; `CustomerOrderCreationBoundaryTests.java`; `CustomerOrderReadBoundaryTests.java`; `OperationsCatalogDraftBoundaryTests.java`; `OperationsCatalogVersionBoundaryTests.java`; `OperationsTrialPolicyWriteBoundaryTests.java`; `EvidenceRoleIvrAssociationAclBoundaryTests.java` (current live expectations and necessary exact predecessor projection only; preserve all 53 method identities and historical assertions, §8.3). |
| EDIT build/CI (4) | repository root | `backend/pom.xml`; `.github/workflows/ci.yml`; `.github/scripts/ci_validation.py`; `.github/scripts/test_ci_validation.py`. |
| EDIT documentation (3) | repository root | `backend/README.md`; `docs/14-production-data-model-and-flyway-schema-spec.md`; `docs/operations/ci-validation-layering.md`. |
| NEW completion artifact (1) | repository root | `docs/gateflow/pa57-ivr-direct-outbound-authorization-foundation-s1-implementation.md`. |

Exact arithmetic: 10 new production + 6 edited production + 12 new test Java (7 unit/architecture + 4 IT + 1 annotation-free fixture) + 13 edited test Java (3 adjacent + 3 historical adapters + 7 live-count/CI consumers) + 4 edited build/CI + 3 edited docs + 1 new completion artifact = **49**. The **26 edited-existing inverses** are 6 production + 13 tests + 4 build/CI + 3 docs; the other 23 paths are 10 new production + 12 new test + 1 completion artifact. Touched Java paths: 16 production + 25 tests = 41; plus 7 build/CI/docs and 1 completion artifact = 49. Fix-2 adds seven existing-file edits/inverses, not new source files or test methods. Full Java/source/test/CI targets in §§8–10 do not increase; the focused adjacent selection grows by those seven classes/53 existing methods from 26/166 to 33/219, and with the new 7/56 becomes 40/275.

No edits to Control, this accepted plan during implementation, design docs/12/13/16/17/19, migrations, OpenAPI, owner implementations/interfaces, credential provisioning, existing fixtures, root README, reviews or other Gateflow artifacts. No package-info file is needed for a new internal package. Dependency map remains the existing 19 edges. Existing `IvrDecisionDtos.internal` already delegates to the shared projection and requires no edit.

### 3.1 Inspected predecessor LF SHA256 anchors

LF normalization means replacing CRLF by LF only, with no whitespace/EOF repair. These are **pre-PA57** hashes, not future edited-file hashes. Raw bytes of migrations/OpenAPI/provisioning remain frozen; implementation must retain raw as well as LF comparisons against the confirmed checkpoint.

| Existing allowlisted file | Pre-PA57 LF SHA256 |
| --- | --- |
| `backend/src/main/java/com/onecall/core/ivr/internal/inboundresolve/IvrInboundResolveService.java` | `610e1c790bb0789a35b65e0f88be5e9efa7efaf2807a3bbe623c7f633fd91be1` |
| `backend/src/main/java/com/onecall/core/ivr/internal/inboundresolve/IvrInboundDecisionCodec.java` | `f384d423eff07b109cce9d2cde1594d2f765d24936cfd6bb34b34c38deb58ad2` |
| `backend/src/main/java/com/onecall/core/ivr/internal/inboundresolve/IvrCallActionSelector.java` | `76e7824b78a66b3d20d0f13dbc7ae6b9e2854070b5c95965db94805f482fa9e4` |
| `backend/src/main/java/com/onecall/core/ivr/internal/web/IvrBoundaryFilter.java` | `e50c9187e8abd53018d7d1e0f77d30143d5a3b8cbe2f2e0b15455a111042ca8b` |
| `backend/src/main/java/com/onecall/core/ivr/internal/web/IvrWebConfiguration.java` | `ef90bb901121476fc01e7b02848a1ae91ff90cfa6783c6bd29a20a2fed5334f6` |
| `backend/src/main/java/com/onecall/core/customer_iam/internal/web/CustomerBoundaryFilter.java` | `5f660b7bec81f1e10b14f8561d1bb4fe9ce4427afefcf812c8dec00120cd73f4` |
| `backend/src/test/java/com/onecall/archtests/IvrInboundResolveWebTests.java` | `560ed87e394b4bf8fdc54f027980ece021ddc3b3c096434bf36848ea083a8992` |
| `backend/src/test/java/com/onecall/archtests/IvrActivationConfirmWebTests.java` | `47908f862d7da36b22a085883f7c14dd5d8ec553955a1e7e4f0c37b5f687d0cf` |
| `backend/src/test/java/com/onecall/archtests/IvrActivationConfirmConfigurationTests.java` | `a552022052fd0e3cca32efda5ccf89fba4bee430fcc28b0215c87b243409c3b9` |
| `backend/src/test/java/com/onecall/archtests/architecture/IvrInboundResolveBoundaryTests.java` | `e29dfe4c22ae809b26aa3f40c72af057dc4e0e9b893a3f075504c81a6d1b5663` |
| `backend/src/test/java/com/onecall/archtests/architecture/IvrActivationConfirmBoundaryTests.java` | `35d530ce972225fa5d427c7024a4820915a4fa135e0c5d93a36e1eb471bd1802` |
| `backend/src/test/java/com/onecall/archtests/architecture/CustomerOutboundCallTaskBoundaryTests.java` | `c274a249517f8eaa598d42c3a16073f9d7bd7c62b510d4d14831f432737815a7` |
| `backend/src/test/java/com/onecall/archtests/architecture/CustomerCatalogOfferReadAclBoundaryTests.java` | `155e4ff3db00e42c50de8f762a53263c408b4b913c7003166a4e8eba53e2b215` |
| `backend/src/test/java/com/onecall/archtests/architecture/CustomerOrderCreationBoundaryTests.java` | `bc5115713a7fe92d01d4b5f01c7728160817e7b8ab9e8ce241881cb113322b33` |
| `backend/src/test/java/com/onecall/archtests/architecture/CustomerOrderReadBoundaryTests.java` | `b75681fc225445530e1d8027819b2cb7f711603e9a50e6c831db6cc9acc2d69d` |
| `backend/src/test/java/com/onecall/archtests/architecture/OperationsCatalogDraftBoundaryTests.java` | `f9ddf2e4d19c0dd9c5c321972c2fd3bb9b6a398cf0695c41839c577e6dbb4d13` |
| `backend/src/test/java/com/onecall/archtests/architecture/OperationsCatalogVersionBoundaryTests.java` | `9fd06bee3f3674bae39755204558d1acce53cc8bc00a6ae40a8763834bf3ea87` |
| `backend/src/test/java/com/onecall/archtests/architecture/OperationsTrialPolicyWriteBoundaryTests.java` | `64f7685300afa54d53b13c4a87b8f137542bd7f261e7e573049a3ff648674254` |
| `backend/src/test/java/com/onecall/archtests/architecture/EvidenceRoleIvrAssociationAclBoundaryTests.java` | `1a994fa87aa75c7ea196947c6ade683db6320c786274c082c46860b619e01a64` |
| `backend/pom.xml` | `0e96e91188f5867a6071451b931226de9edb9fd25d99c6ada780028a5ae0f33e` |
| `.github/workflows/ci.yml` | `bad10c08c62e25826b6f5c25ae5226fe9c54b5e065212a5f3758a68979eafb02` |
| `.github/scripts/ci_validation.py` | `4b9afb76ef47823e3d792dd7352431d598503dd3647ce8e53a8e32b9c188699c` |
| `.github/scripts/test_ci_validation.py` | `0bc71153680a5c96d681ae1b11a04203eed056d319c42213a201bda01353f33c` |
| `backend/README.md` | `ec1c3a00aa56a7c383377698f241aadfd31ac489ce384682e4da9f464e42401c` |
| `docs/14-production-data-model-and-flyway-schema-spec.md` | `4fb5d02511886ca8adaa61794bc249277f6f13223bc68ce129178fbdb50bc865` |
| `docs/operations/ci-validation-layering.md` | `87dcf577f3620fdb9fead7eee6b5c3bda5883fe12f4d1893cfed23287acff061` |

Additional unchanged LF anchors: V005 `2f4cdef48fd5b1cec9b5f4479e99df3359073c94bf2c45cbc5b2cf8e87ba9310`; V006 `830ed14c0acab61bb2ce74fd2f3a314239fc133ef59b76d53b08e1f95f36c475`; V007 `bd919cf367f6713d26c7e6f1f7148e81d275c838e5e307cde13ebd014e17d659`; V024 `5e2f224d9bbae17532e4722fc08fdd31e2269e57d345c680202f64e4eb8ae006`; OpenAPI `3bf14789e725f4be18014d805c69d0cb808f47bda4c6b1db8c80068d63e04c0f` (raw `d89f14bad0f98b73835d47562c38a19a175a2c7aeb61bfaf9b2bd73a3b1194a1`); provisioning SQL `e4250b368b4e25b8bebe03f632c4ad96d5232a96623a7c93fd50060263f9b7d2`. Verify all 24 migration bytes against the checkpoint, not just these four examples.

## 4. HTTP, trust, binding and error semantics

1. Admit only `POST /api/v1/ivr/calls/{callId}/outbound-authorizations`, REQUEST dispatch, no query, no trailing/extra segment, no semicolon, canonical context/path/UTF-8 encoding and exactly one decoded call segment of 1–128 code points. Apply the confirmation route's canonical percent-encoding/round-trip rules to this suffix; reject encoded separators, double encodings, dot segments, lowercase/noncanonical encodings, backslash, NUL and aliases. Add the same exact canonical direct bypass in `CustomerBoundaryFilter`, which runs after `IvrBoundaryFilter`; implement customer-side route validation independently, without importing `core.ivr.internal`, trusting a request attribute, adding an IVR wildcard, or moving authentication out of the IVR filter. Preserve resolve/activation bypasses, other customer/public/operations routes, filter registrations/order and all existing method/encoding/context/query concealment; change no other audience filter. Wrong routes/methods remain concealed with existing safe 404 behavior; this does not add NOT_FOUND to the admitted operation's Problem set. Require an Available direct verifier with the real `IvrBoundaryFilter -> CustomerBoundaryFilter -> controller` chain to prove canonical 200 and alias/query/non-POST 404 (§8.1); unavailable-verifier 503 probes alone cannot establish reachability.
2. Add `TrustedDirectAuthorizationVerifier.verify(HttpServletRequest, byte[] completeBody)` returning the existing sealed Available/Denied/Unavailable vocabulary. Exactly one verifier is required; zero, ambiguity, exception or unavailable is 503. The only production implementation returns unavailable. No mTLS/signature, nonce store, body parser, network or provider simulator is implemented here.
3. Verifier facts bind the existing authenticated line facts, session identity, final normalized callee, echoed prompt/key/content and an explicit confirmation-accepted fact. Verify request/facts equality, canonical caller/access/callee, line call/node/protocol, and approved service identity. A false explicit-confirmation fact is a fresh normal refusal, not an authentication bypass. Exact key/content negotiation stays Q15/Q26; do not hardcode direct key `1`, treat any nonempty key as acceptance, or invent a prompt/policy value. Authenticated prompt/key/content changes still reach fingerprint conflict on replay before a fresh acceptance check.
4. Reuse complete bounded envelope handling: read at most 8193 bytes, pass `null` to verifier when a complete ≤8192-byte body cannot be represented, never attest a prefix as complete; authenticate before binding, including oversized/malformed bodies. Clear temporary body/plaintext byte arrays in finally. Single required signature/timestamp/nonce headers retain PA51/52 checks and X-ONECALL spellings. No bearer/customer/workspace/header or request attribute is authority. A private direct request-wrapper class alone carries the invocation to the controller.
5. Closed binder: exactly `eventId`, `callee`, `promptVersion`, `confirmationKey`, `confirmationContent`, all strings; strict duplicate detection, strict UTF-8/surrogates, one JSON object and no trailing token. Bounds: event/callee/content 1–128, prompt/key 1–64 Unicode code points. Reject every `taskId` spelling in the JSON, even null/empty, and task/fallback extras with 422; do not bind and then ignore it. Server normalizes callee using the existing outbound number semantics and HMAC seam. Invalid number syntax is `400 IVR_ARGUMENT_INVALID`, not an unavailable provider. Do not truncate to the internal callee maximum; a canonical number must meet existing normalization and ≤64 internal response bounds.
6. Resolve event identity specially before any decision read/effect: blank, NUL, invalid text or >128 event is `400 IVR_ARGUMENT_INVALID` per A0 §9.14. Missing/non-string event and other schema type/length violations are `422 VALIDATION_FAILED`. Other malformed semantic arguments use the existing 400/422 distinction; trusted-fact provider inconsistencies fail closed 503, immutable captured identity changes are 409.
7. Controller returns `IvrDecisionDtos.internal(service.authorizeIvrDirectOutbound(invocation))`; no SQL/crypto/owner internals or generic controller advice changes. Exact Problems: 400 IVR_ARGUMENT_INVALID, 401 UNAUTHENTICATED, 403 FORBIDDEN, 409 SESSION_IDENTITY_MISMATCH, 422 VALIDATION_FAILED, 429 RATE_LIMITED, 503 SERVICE_UNAVAILABLE, default 500 INTERNAL. Provider Denied accepts only 401/403/429, all other claimed codes fail 503. Never expose EVENT_ID_CONFLICT, CALL_UNKNOWN, exception messages, provider details or DB constraints here.
8. All Problems retain exact safe envelope, fresh trace, application/problem+json, no-store/nosniff, existing challenge and cookie rules. Add direct origins to both `/error` and configured ERROR-dispatch handling; direct-origin exception unwrapping mirrors confirmation, without leaking body, URI identifiers or secrets. Resolve/confirmation behavior remains unchanged.

## 5. Exact semantic identities, replay and frozen result

### 5.1 Canonical fingerprint and keys

SHA256 over the existing RFC8785-compatible canonical JSON/UTF-8, lowercase 64 hex, with **exactly** these ten keys:

`purpose`, `protocolVersion`, `callId`, `sessionId`, `callerNumberHmac`, `accessNumberHmac`, `promptVersion`, `enteredCalleeHmac`, `confirmationKey`, `confirmationContent`.

Values: purpose is `DIRECT_AUTHORIZATION`; protocol and session come from authenticated captured identity; UUID text is canonical lowercase; caller/access/entered callee HMACs come from the existing NumberIndex with approved normalized numbers. Access and entered-callee HMACs are ephemeral inputs only: no separate columns, response fields, logs, audit, Outbox or snapshots. Exclude `eventId`, trace/request IDs, subject/binding/node/service IDs, entry mode, policy/allocation input, generated IDs, all timestamps/status/revision/balance/reservation/result values. Do not silently copy the activation fingerprint's additional fields. Those additional captured identity fields are validated separately in the encrypted identity and parent/origin checks.

| Registry/key | Exact handling |
| --- | --- |
| Source event identity | Existing `(callId, IVR_DIRECT_AUTH, eventId)` V005 source unique; eventId validated before reads. This is not IVR_EVENT's globally unique call-event receipt. |
| Frozen first result | Unique `(callId, DIRECT_AUTHORIZATION)`, original source event ID never changed. |
| Same event + same semantics | Read/decrypt first direct decision; no write/effect. |
| New event + same semantics | Read/decrypt the same decision; do not insert alias receipt, update source_event_id or append audit/Outbox. |
| Same/new event + changed semantics | 409 SESSION_IDENTITY_MISMATCH, no write and no leaked stale payload. |
| Same event text on another call | A different composite source key; must independently satisfy that call's identity/chain/current predicates. Never returns the first call's result. Do not invent global direct event uniqueness. |
| Outbox | Domain `IVR_DIRECT_AUTH`, dedupe `ivr_decision:<decision UUID>`, aggregate `IVR_DECISION`/decision UUID, type `IVR_DIRECT_AUTHORIZATION_DECIDED`. |

Direct does **not** invoke `platform.idempotency_begin/complete`; it therefore has no NEW/COMPLETED alias row, incomplete receipt repair or new platform result type. Existing callers of these functions remain unchanged. This is required by the existing scopes, accepted A0 category rule and no-second-registry boundary, not a weakened replay check.

### 5.2 Shared model and codec

Extend the existing Decision with a nested redacted-toString Authorization value carrying calleeNumber; retain both existing constructor signatures as overloads defaulting authorization to null. Admit DIRECT_AUTHORIZATION only with its separate closed invariant set. Do not loosen resolve/confirmation validation or permit null actions there.

Add direct identity/seal/open methods to the same codec. Direct encrypted identity contains session/caller/subject/binding/entryMode/node/protocol/service facts, so rebinding or provider identity changes cannot release a callee even though those fields are not all direct fingerprint members. Verify the prior resolve fingerprint using current authenticated access HMAC, and use the existing confirmation codec/identity when validating the post-activation predecessor. Validate envelopes, round-trip plaintext equality before persisting, canonical redacted SHA, decision column/snapshot/internal-payload equality, exact fields/types/nullability, and no unknown protected fields. Malformed cipher/result shape is 503; changed valid captured identity is generic 409. Restore/clear byte arrays on all paths.

Internal direct success projection has all required IvrDecision fields, `task:null`, and `authorization:{calleeNumber:<canonical callee>}`. The redacted projection excludes the entire authorization object and includes no task callee or ad-hoc `authorization.calleeMasked` property; follow A1's precise internal-only shape rather than inventing a public mask field from A0's general display prose. Refusals omit authorization completely and have null reservation/authorized seconds/cutoff. Existing task projections stay byte-equivalent. Full callee is encrypted at rest; only authenticated IVR internal response rendering may open it, exactly as A1's internal payload contract requires. No customer rendering is added.

The planned docs/14 PA57 overlay must explicitly reconcile §10.14's generic “masked callee” sentence with this frozen A1/OpenAPI shape: for direct authorization the safe redacted representation omits the entire authorization object, rather than publishing a mask field; only the authenticated internal success response contains `authorization.calleeNumber`. This is a scoped interpretation for PA57, not permission to change frozen registries/tables, OpenAPI, historical overlays or task projections. The customer-filter bypass conveys no customer authority to see that field.

### 5.3 Fresh decision mapping and transitions

All direct results have `taskMatch=NONE`, `task=null`, including refusals; taskMatch is not itself proof of no task. The allowed direct action set is null or GUIDE_PURCHASE/REJECT/REJECT_SUSPENDED/REJECT_CALL_IN_PROGRESS. The frozen 21-value reason registry is unchanged (docs/16 §4/OpenAPI/V005); no new reason enum is authorized. The new direct codec admits only these fresh pairings:

| Fresh condition | Action / reason | State/effects |
| --- | --- | --- |
| All guards, one approved balance, reservation accepted | null / DIRECT_AUTHORIZED | ACTIVE unstarted taskless current call retained; absent reservation → HELD; selected balance reserved_units/revision increases once. Freeze decision once. |
| Wrong/absent current ENTER_CALLEE chain, explicit confirmation not accepted, task-backed call or PENDING/CLAIMED task | REJECT / CONFIRMATION_NOT_ALLOWED | No task/reservation mutation. Do not reject a linked task call. |
| Untrusted caller with coherent existing callerless identity | REJECT / CALLER_UNTRUSTED | Never fabricate identity, create active callerless call or reserve. |
| Other ACTIVE/UNKNOWN call (exclude current callId) | REJECT_CALL_IN_PROGRESS / CALL_IN_PROGRESS | No reservation; may finalize only this never-started taskless ACTIVE call. UNKNOWN unchanged. |
| Current UNKNOWN/started/terminal/unresolved state | REJECT / CALL_STATE_UNRESOLVED | Existing call/terminal/UNKNOWN facts unchanged, no reservation. |
| Current activation SUSPENDED | REJECT_SUSPENDED / ACTIVATION_SUSPENDED | No activation resume/trial; only permitted rejectable current-call finalization. |
| Missing/non-ACTIVE activation; missing current accepted consent | REJECT / ACTIVATION_REQUIRED; REJECT / CONSENT_REQUIRED respectively | Do not return GUIDE_ACTIVATION or mutate consent/activation on direct. |
| Current owner organization/account revoked | REJECT / ORGANIZATION_INACTIVE or ACCOUNT_DISABLED | Advisory-serialized exact owner reads; no membership/login/real-name prerequisite. Unowned caller remains eligible. |
| No eligible positive entitlement | GUIDE_PURCHASE / NO_AVAILABLE_ENTITLEMENT | No order/payment, reservation or balance mutation. |
| Owner typed `Denial.DATA_INTEGRITY` allocation/integrity denial | REJECT / DATA_INTEGRITY | Roll back tentative reservation branch first. No new stored reason or free-text detail. |

Typed allocation results use exactly the existing `IvrCallUsageReservation.Denial`: `NONE` permits continuation only with coherent required result fields, `NO_AVAILABLE_ENTITLEMENT` maps to GUIDE_PURCHASE / NO_AVAILABLE_ENTITLEMENT, and `DATA_INTEGRITY` maps to REJECT / DATA_INTEGRITY. The latter two returned reservation denials use category-2 rollback before freezing; preview denials have no tentative writes. `DATA_INTEGRITY` is the existing typed allocation/integrity code for this slice, not an invented `ALLOCATION_*` subcode, extra payload member or owner API extension. Preserve only existing safe typed information in the established encrypted internal/audit representation; never add free-text allocation detail to snapshots, Outbox or Problems. Null/malformed results and owner exceptions are technical category 3, not typed denials; no exception may be converted into a normal200 DATA_INTEGRITY decision.

Captured caller/subject/binding/session/access/node mismatch, changed fingerprint and OPEN current-binding risk are generic 409 before releasing any frozen result, matching the established PA52 identity/risk barrier. Absent/cleared risk is allowed. Technical failures are 503/500, not normal domain decisions. CallerState follows the shared selector: ACTIVE/SUSPENDED activation first, otherwise owned INACTIVE or unowned UNREGISTERED; no registration gate is introduced.

Valid chains, checked only for a **fresh** direct decision after identity/risk/replay:

- (a) Frozen `INBOUND_RESOLVE=ENTER_CALLEE`, coherent captured session/call, no superseding/conflicting activation decision.
- (b) Frozen `INBOUND_RESOLVE=GUIDE_ACTIVATION`, session CONFIRMED for the same subject with confirmation metadata, exactly one committed `ACTIVATION_NEXT_ACTION=ENTER_CALLEE` validated against its encrypted identity.
- Reject obsolete ENTER_CALLEE, later non-dial/task dial, unconfirmed/contradictory chain and task fallback. Never rewrite either predecessor. CONFIRMED is absorbing even on a later normal refusal. Normal refusal must not destructively finalize task-linked, started, terminal or UNKNOWN calls; use the existing guarded reject semantics only for an eligible taskless unstarted ACTIVE call, and never session rejection for CONFIRMED.

Do not rescan task eligibility, current activation/consent/entitlement or expiry to reverse a matching frozen decision. Replays still require current captured identity/binding/risk authority; no post-commit eligibility reread can rescind an already issued authorization. Replay at/after cutoff returns that same expired cutoff, not a renewed permission to dial.

## 6. Atomic owners, locks, savepoints and uncertainty

### 6.1 Owner graph and lock ordering

Use the existing opt-in `onecall.ivr-inbound.enabled=true`, persistence profile, datasource/DSL, write/read templates and transaction manager. New configuration validates the same qualified physical datasource, REQUIRES_NEW/READ_COMMITTED, five-second templates, rollback-on-commit-failure, correct readOnly flags, single ApprovedInputs/NumberIndex/DecisionCipher and required owner collaborators. No second pool or fallback manager. Preserve default non-web/pool-free boot and lazy unavailable web-only behavior.

Reuse `IvrInboundResolveRepository` for begin/restore/advisories/session/call/origin/current activation/consent/competing reads and guarded rejection; `IvrSubjectIdentity.discover` for current binding/subject; `IvrActivationConfirmRepository` only for session metadata, prior confirmation result and witnessed OPEN risk read; `IvrCallUsageReservation` for preview/reserve. No activation/trial owner write/lock collaborator is invoked. Direct repository adds only direct-purpose read/freeze and bounded task-existence/owner-access reads. Foreign writes are forbidden, including customer/org/subject/activation/entitlement SQL writes in IVR.

One connection, READ COMMITTED; existing begin sets 2000ms statement, 250ms lock and 5000ms idle-in-transaction timeouts. Acquire in A0 total order:

1. `ivr.caller:<callerHmac>`, then `subject_number.number:<callerHmac>`; discover binding/subject without creating them.
2. `subject_number.subject:<subject UUID>`, then rediscover/compare the current owner/binding facts; identity drift triggers one bounded whole-transaction restart, never a mixed snapshot.
3. Owned session FOR UPDATE, then current call FOR UPDATE. Unknown parent is 409, no placeholder. Check parent/captured identities; discover direct frozen result and validate origin identity. Current activation is a non-locking exact read under subject advisory per direct §9.14, **not** a foreign FOR UPDATE and not the confirmation writer's rank-4 owner lock.
4. Re-read current subject/binding/risk under number/subject locks; validate identity/risk before returning a replay. Matching replay exits here before fresh guards/effects.
5. Fresh path: if owned, organization lifecycle advisory then exact org SELECT; account lifecycle advisory then exact account SELECT, sorted canonical UUIDs within rank. No membership advisory or membership eligibility is required for an unowned/no-task call. Do not take foreign row locks or acquire an earlier key afterward.
6. Positive no-task proof and recheck: no PENDING/CLAIMED caller task and no task claimed for this call, including contradictory linkage; no cleanup/expiry/claim SQL. Caller advisory serializes cooperating PA50 task create/cancel/replace. Re-read current chain, activation/consent, current/competing call and owner predicates before selecting/reserving. No platform idempotency row is acquired for direct; rank 10 is absent. Direct also acquires no task row lock/claim at rank 11.
7. Reservation owner preview, then same-connection attempt savepoint before tentative reservation. Owner locks selected balance (ascending UUID if ever enumerated) then reservation, never reversed. No reservation before balance and no earlier-rank lock after entry.
8. Direct decision insert and exact Outbox append, then audit append, then commit. Release/restoration paths are mandatory on success, refusal, retry and exception.

The new selector entry (`selectDirect` with a narrow DirectContext/result in the existing class) calls the existing pure shared predicate selector with no candidate and no task-side effect. Remap task-mode GUIDE_ACTIVATION to the permitted direct REJECT reason, normalize taskMatch NONE, and only a fresh eligible ENTER_CALLEE candidate proceeds to the reservation branch and becomes null-action DIRECT_AUTHORIZED. Do not feed any task into this entry or call the old task-mode `select` with an empty list merely to hide its housekeeping. Share existing predicate/allocation semantics, not a second routing engine.

### 6.2 Transaction categories and role restoration

- Category 1: precondition domain refusal freezes one direct no-dial decision; no reservation. No activation/trial is authored here.
- Category 2: reservation owner returns expected NO_AVAILABLE_ENTITLEMENT or DATA_INTEGRITY. `ROLLBACK TO SAVEPOINT`, release it, discard tentative owner values, then freeze mapped refusal and its Outbox/audit. The savepoint is after parent/identity/current guards and before the first possible balance/reservation write. Prior committed PA52 consent/trial/session facts are untouched. Do not catch a SQL/technical exception as a category-2 denial.
- Category 3: technical SQL, cipher, audit, Outbox, missing result/guard, wrong witness, role restoration or connection failure rolls back **every** write in this request. Never attempt refusal freeze on an aborted/rollback-only transaction. For a genuinely observable named decision/source error only, direct-owned SQL may roll back to a pre-effect same-connection recovery savepoint before restoring its own role and must still force whole-attempt rollback before §6.3 retry; no partial commit or autonomous subtransaction. This does not repair, wrap, intercept or change the reservation owner's internal finally. Any reservation-owner technical/uncertain failure, including an unexpected reservation unique failure or lost role restoration, is full rollback and safe 503 SERVICE_UNAVAILABLE (integrity-class failure where applicable), with no refusal freeze, reauthorization or second reserve. It is distinct from a returned typed DATA_INTEGRITY denial/normal200.
- Subject seam changes `ivr_role → subject_number_role → ivr_role`; usage seam changes `ivr_role → entitlement_metering_role → ivr_role`. All witnesses compare session_user, current_user, pg_backend_pid, txid_current and exact enlisted connection, with MANDATORY manager/transaction checks. Outer repository restores `SET LOCAL ROLE NONE` to the LOGIN in finally. Failed restoration poisons the ConnectionHolder/whole transaction. No broad RESET/SET ROLE interpolation, SECURITY DEFINER shortcut or owner escalation.
- Reuse current exact four-role LOGIN startup/current-transaction validator unchanged; no five-role credential, PA25 script amendment, role/grant/migration or manager adjustment.

### 6.3 Concurrency, replay recovery and lost acknowledgements

Canonical caller/subject/session/call serialization plus unique call/purpose and reservation/call constraints make one winner. Retry only a genuine PostgreSQL `23505` with structured constraint name **`uq_ivr_decision_call_purpose` or `uq_ivr_decision_source`**, after proven rollback of the whole attempt; allow **one** fresh-transaction reread/replay/re-evaluation (two attempts maximum), with all identity/risk checks repeated. Do not retry `uq_usage_reservation_call`, arbitrary unique/FK/check/deadlock/timeout failures, unknown constraint names, masked exceptions, or any reservation-owner technical/uncertain failure. Repeated decision races, unexpected reservation unique/integrity failures or orphan reservations without a frozen direct decision fail closed as 503/integrity failures, never repaired by reauthorization or mapped from exceptions to normal DATA_INTEGRITY decisions. Named-constraint tests must use real PostgreSQL exceptions and exact SQLSTATE/constraint fields, not message substrings or invented SQL states.

Keep `DefaultIvrCallUsageReservation` and its interface unchanged. Its `owner(...)` finally executes `SET LOCAL ROLE ivr_role`; after a SQL failure aborts the transaction this can itself fail with 25P02, mark the ConnectionHolder rollback-only and replace the original error with a cause-free generic unavailable exception. The direct service cannot reliably observe a reservation constraint name or roll back inside that finally. Cooperating requests already hold the same session/call FOR UPDATE locks (and caller/subject advisories) before the owner checks an existing reservation and inserts one, so a concurrent reservation insert for the same call is normally unreachable there; selected-balance locking also serializes balance mutation. The database unique remains a backstop against invalid/noncooperating writes, not a promised observable service retry branch. Native tests distinguish an independently verified DB constraint from the owner's masked technical failure and prove whole rollback/no second reserve for the latter.

Write outcome candidate is recorded only after decision, reservation, Outbox and audit operations have completed within the transaction. A TransactionException/commit-ack ambiguity never starts a second write attempt. One separate read-only REQUIRES_NEW reconciliation may return only the candidate's exact committed original decision ID, original source event, fingerprint, redacted hash, ciphertext-derived payload and immutable identity after current binding/risk validation. It may not call usage preview/reserve or refresh eligibility/cutoff. Missing/mismatched row, revoked identity/OPEN risk, unavailable read/decrypt, or ambiguity before candidate capture is 503. A new-event replay is read-only in this design and produces no alias candidate to “prove”; it cannot manufacture a fresh success after an uncertain write. An ordinary later client retry may safely read the first decision.

## 7. Audit, Outbox and disclosure closure

Use `platform.outbox_append` in the direct transaction. The **exact seven** payload members from A0 §10.17 are `decisionId`, `callId`, `action`, `reasonCode`, `reservationId`, `authorizedRecordingSeconds`, `authorizationExpiresAt`, including explicit nulls on refusal. **No `purpose` or `taskId`** in this direct payload (those belong to the different IVR_CONFIRM registry). Canonicalize before hashing. Dedupe/type/domain/aggregate are §5.1. No claim/activation/trial event, dispatch command or second direct fact is emitted.

Use existing `audit.append_fact` convention with SERVICE/authenticated serviceId, action `IVR_DIRECT_AUTHORIZATION`, object `IVR_DECISION`/decision UUID, stable reason, canonical redacted decision snapshot and existing trace/request correlation fields. This is an audit action label, not a new IvrDecision reason enum. Audit/outbox failure rolls back reservation, balance, decision and each other's inserts. First normal outcome yields exactly one direct decision + one direct Outbox + one direct audit; replay/conflict yields zero new business/audit/Outbox facts. No best-effort async audit.

Never persist or log full caller/access/callee, ephemeral access/callee HMAC, raw confirmation content/body, key material, provider/DB error, URI containing input, object URL or token. The exact frozen fingerprint is stored, not its inputs. Identity/HMAC values needed to validate replay live only in the established encrypted envelope, not redacted snapshots. Preserve redacted toString on every new sensitive value and prevent exception serialization of records. Test recursive canaries in DB JSON/audit/Outbox, HTTP Problems, logs and ERROR dispatch. Test-only fake verifiers/ciphers remain under test sources and absent from the executable JAR.

## 8. Exact test identity and assertion contract

Only ordinary zero-argument `@Test void` methods; no parameterized/repeated/dynamic/nested/disabled tests or changed historical identities. Tables enumerate **96 new Java method identities: 56 unit/web/architecture + 40 native**. Class package/file paths are fixed by §3; each listed name is one method. Multiple data rows belong in a loop inside that named method, not additional unenrolled methods. All new fixture helpers remain in the one allowlisted fixture or their owning test class. Every assertion described here is required, not a coverage suggestion.

### 8.1 Unit, web and architecture (56)

`com.onecall.core.ivr.internal.directauthorization.IvrDirectAuthorizationSemanticsTests` — 8:

| Method | Required assertion |
| --- | --- |
| `admitsOnlyCanonicalDirectAuthorizationRoutes` | Canonical context/call UTF-8 round-trip accepted; wrong method/query/encoding/separators/aliases concealed. |
| `enforcesClosedDirectRequestAndExactBounds` | Five fields only, duplicates/null/type/trailing/UTF-8/surrogate/size and all field bounds; any taskId/fallback rejected. |
| `validatesEventIdentityBeforeAnyReadOrEffect` | Blank/NUL/129 event is 400 before repository/cipher/owner calls; absent/type event 422. |
| `normalizesCalleeUsingExistingBusinessNumberRules` | Equivalent input normalization, internal ≤64 bound, invalid-number 400, server—not client—HMAC input. |
| `fingerprintUsesExactlyFrozenTenSemanticFields` | Independent canonical golden JSON/hash, sorted UTF-16 keys, exact ten members and canonical UUIDs. |
| `newEventReplaysButChangedSemanticFieldsConflict` | Excluded event/trace/time/result changes leave digest unchanged; individually change each semantic member, digest differs. |
| `accessMaskCollisionNeverBecomesReplayIdentity` | Same display mask/different canonical access HMAC differs; missing/malformed NumberIndex result fails before effects. |
| `confirmationEvidenceIsAuthenticatedWithoutInventedKeyPolicy` | Echoed callee/key/content/prompt and explicit acceptance fact bound; false acceptance never authorizes; no key-1 default. |

`com.onecall.core.ivr.internal.directauthorization.IvrDirectAuthorizationServiceTests` — 14:

| Method | Required assertion |
| --- | --- |
| `authorizesDirectInboundEnterCalleeOnce` | Fresh chain (a), exact success and one owner reserve, no task/activation/trial call. |
| `authorizesConfirmedPostActivationEnterCalleeOnce` | Chain (b) accepted, original resolve and confirmation unchanged. |
| `rejectsObsoleteContradictoryAndTaskBackedChains` | Later no-dial/task dial, missing confirmation metadata, task link/claimed linkage and pending/claimed tasks are normal no-reservation refusal. |
| `replaysFirstResultBeforeFreshEligibilityChecks` | Same/new event success/refusal and post-cutoff/suspension replay; same frozen fields; no config/policy/usage/task-effect invocation. |
| `conflictsOnChangedSemanticsWithoutReturningCallee` | Each semantic field including mask-collision access produces 409/no effects/no stale callee. |
| `rechecksCurrentIdentityAndBindingRiskBeforeReplay` | Binding replaced/revoked/rebound, subject/node/service mismatch and OPEN risk do not release frozen data; absent/CLEARED passes. |
| `mapsEveryNormalDirectRefusalWithoutReservation` | All §5.3 mappings, callerState/taskMatch, allowed direct actions only, null task/reservation/authorization. |
| `excludesCurrentCallAndNeverMutatesUnresolvedCalls` | Current call excluded from competing guard; UNKNOWN/started/terminal/task-linked call protected; CONFIRMED absorbing. |
| `checksCurrentOwnerConsentActivationAndEntitlement` | Current owner/activation/consent and single-balance inputs; unowned/unregistered/unverified positive control; no membership/login check. |
| `rollsBackExpectedReservationDenialBeforeFreezingRefusal` | Same-connection attempt savepoint before reserve, rollback/release before freeze, all denials/cutoff identities correct. |
| `rollsBackTechnicalFailuresAndRestoresRoles` | SQL/cipher/audit/outbox/witness failures propagate, no normal refusal, rollback-only restoration behavior. |
| `restartsOnlyNamedUniqueRacesOnce` | Only genuine decision call/purpose or source23505 after whole rollback, two-attempt bound; reservation unique, generic/masked owner failure, unknown constraint and unrelated errors fail 503 without a second reserve or reauthorization. |
| `reconcilesOnlyProvenCommittedOriginalAfterLostAck` | Before/after commit and candidate capture, new-event replay, exact source/hash/identity/risk proof, inconclusive503 and no second write. |
| `neverWritesTasksReceiptsProvidersOrSensitiveDiagnostics` | No task mutator/ensure/activation/trial/platform begin-complete/network; redacted values/exception paths and sensitive canaries. |

`com.onecall.core.ivr.internal.directauthorization.IvrDirectAuthorizationCodecTests` — 8:

| Method | Required assertion |
| --- | --- |
| `roundTripsNullActionDirectSuccessInExistingCipherEnvelope` | D08/IVR_DECISION, seal-open bytes, null-action/canonical callee and immutable reservation fields. |
| `redactedProjectionOmitsAuthorizationAndAllTaskFields` | task null; authorization omitted, no callee/HMAC/confirmation content in snapshot/audit-compatible JSON. |
| `roundTripsEveryPermittedNoDialDecision` | Every §5.3 pair with no auth/reservation and taskMatch NONE. |
| `rejectsCrossPurposeAndInvalidDirectShapes` | Non-direct null action rejected; direct task/ENTER_CALLEE/dial/incorrect reason/reservation/seconds/cutoff and extra fields fail. |
| `rejectsCipherSnapshotColumnAndIdentityTampering` | Ciphertext/envelope/key/hash/columns/source identity/JSON types/canonical UUID/duplicate tampering; 409 only valid changed identity, corruption503. |
| `freezesOriginalPayloadAndCutoffAcrossReplay` | No reseal/renormalize/balance query; original bytes/decision/hash/time/cutoff returned after expiry. |
| `preservesResolveAndActivationProjectionCompatibility` | Existing constructors and purpose checks, old projection field sets/bytes and task callee behavior unchanged. |
| `redactsRepresentationsAndClearsTransientPlaintext` | Canary-free toString/errors, temporary opened/sealed plaintext arrays cleared on both success and exception. |

`com.onecall.core.ivr.internal.directauthorization.JooqIvrDirectAuthorizationRepositoryTests` — 6:

| Method | Required assertion |
| --- | --- |
| `readsOnlyTheDirectPurposeAndOriginalSourceIdentity` | Exact purpose/source domain, source event validation, ≤1 row and complete Stored mapping. |
| `provesNoTaskWithoutClaimCleanupOrFallback` | Bounded positive existence checks for caller PENDING/CLAIMED and current-call claimed/link contradictions; no task writes/locks. |
| `readsCurrentOwnerFactsUnderExistingAdvisories` | Exact allowed foreign SELECT columns, no FOR SHARE/UPDATE or membership prerequisite. |
| `freezesExactDecisionAndSevenFieldOutboxAtomically` | SQL literals/columns, null action/source, exact7 payload and dedupe/type; correct audit call/trace. |
| `rejectsWrongConnectionRoleWitnessAndTransaction` | Missing/wrong manager/connection/readOnly/isolation/login/pid/txid rejected, no call to platform receipts. |
| `propagatesTechnicalFailureWithoutPartialCompletion` | Insert/Outbox/audit errors not swallowed; recovery recognizes only structured decision/source23505 after whole rollback, never reservation-owner errors; no success candidate before all operations; no sensitive messages. |

`com.onecall.archtests.IvrDirectAuthorizationWebTests` — 8:

| Method | Required assertion |
| --- | --- |
| `admitsOnlyExactDirectPostAndCanonicalCallId` | Available direct verifier + valid body/facts through real `IvrBoundaryFilter -> CustomerBoundaryFilter -> controller` (not IVR-only or mocked customer filter): canonical POST200 and controller invoked once; aliases, trailing/extra/semicolon segments, bare/nonempty query, six non-POST methods, invalid encoding/context404 and controller never invoked. Exercise canonical context/UTF-8 round trips through both filters; no customer bearer required. Also test customer bypass predicate independently so IVR-first rejection cannot hide a broadened bypass; unrelated route concealment unchanged. |
| `authenticatesCompleteBodyBeforeBinding` | Authentication precedes malformed/oversized/schema errors, null-not-prefix contract and body clearing. |
| `rejectsClosedSchemaViolationsAndTaskIdentity` | Exact binder field/type/duplicate/Unicode/length bounds, taskId null/empty/nonempty, content types/headers consistent with PA52 boundary. |
| `requiresSingleHeadersAndTrustedDirectWrapper` | Header duplication/missing/length, forged request attrs/wrapper, bearer/workspace fallback never admitted. |
| `mapsDirectSuccessAndEveryNormalNoDialOutcome` | Available-verifier full two-filter/controller chain returns canonical200 with internal-only authorization.calleeNumber, null action/task, exact required fields; refusal200 and no authorization. Keep these checks within the existing eight direct web identities. |
| `mapsOnlyFrozenProblemsWithoutSecretLeakage` | Exact eight codes/statuses, denial restriction, no CALL_UNKNOWN/EVENT_ID_CONFLICT; traces/headers/challenges/cookies safe. |
| `shieldsDefaultAndConfiguredErrorDispatch` | REQUEST/ERROR paths, nested service failures, `/error` and configured error origin safe. |
| `keepsResolveActivationAndOtherAudiencesIsolated` | Missing/ambiguous direct verifier/service unavailable, no alternate audience or impact on old endpoints. |

`com.onecall.archtests.IvrDirectAuthorizationConfigurationTests` — 6:

| Method | Required assertion |
| --- | --- |
| `keepsDefaultBootstrapNonWebPoolFreeAndUnavailable` | No default pool/web start; web-only direct503 and unavailable provider only. |
| `reusesExactInboundDataSourceManagerAndOwnerBeans` | Same qualified beans, no new pool/DSL/manager or owner write collaborator. |
| `requiresExactTransactionAndFourRoleCredentialContract` | Five seconds, REQUIRES_NEW/READ_COMMITTED, rollback-on-commit-failure, read/write flags and exact four-role validator. |
| `rejectsMissingAmbiguousThrowingAndUnavailableProviders` | ApprovedInputs/NumberIndex/DecisionCipher/trust verifier/service closure fails closed with no fallback. |
| `preservesExistingDecisionConstructorsAndOwnerConfiguration` | Old service/test construction and PA51/52/PA50 owner graph remain usable, no module edge added. |
| `registersOneHighestPrecedenceBoundaryForRequestAndError` | One filter, exact dispatcher/order, direct verifier separate from ingress/activation, private wrapper only. |

`com.onecall.archtests.architecture.IvrDirectAuthorizationBoundaryTests` — 6:

| Method | Required assertion |
| --- | --- |
| `pinsExactAllowlistAndReconstructsPrePa57Bytes` | Closed49 write set, 10 exact new-production paths, 26 edited-predecessor inverses/hashes including customer filter, confirmation configuration test and all seven §8.3 live-count/CI consumers, LF/raw distinction; tampered/path-prefix/basename ambiguity/intermediate/wrong-order inverses fail. |
| `retainsHistoricalManifestsAndEveryTestIdentity` | PA57→PA52→PA51→PA50 reconstruction and forward replay, no historical hash/method loss; predecessor baseline anchors §3.1 retained. |
| `enforcesDirectOwnerSqlLocksRolesAndNoTaskEffects` | Existing module map19, owner-only writes, selector direct branch/lock/savepoint ordering, decision/source-only named23505 recovery, unchanged reservation owner/no owner-error retry, exact customer direct bypass without IVR-internal import; no platform receipts/task cleanup/foreign lock/provider implementation. |
| `enrollsExactCurrentSourceCiPomAndXmlInventory` | 450 production Java/477 main/27 resources/24 migrations/318 test Java; 184/1588 +73/1024=257/2612, annotation2613, 73 POM includes; all ten §8.3 existing current consumers agree with live counts/CI literals, while projected historical manifests/identities remain exact; exact96 new identities and unchanged old identities. |
| `enforcesPackagedVerifierAndSensitiveProjectionFirewall` | JAR direct verifier interface scan accepts unavailable anonymous implementation only, negatives below; no test classes/adapters/dependency drift or protected projections. |
| `pinsFrozenMigrationsOpenApiAndCredentialProvisioning` | Checkpoint raw/LF equality for all24 migrations/OpenAPI/provisioning, exact four-role behavior and 49 operations unchanged. |

### 8.2 Real PostgreSQL 16 (40)

All classes are `com.onecall.archtests.container`. Use the existing `postgres:16` Testcontainers/native fixture path, apply exactly V001–V024 and assert `SHOW server_version_num` starts with16. The new fixture composes existing fixture/provider utilities, seeds both valid chains through existing services where possible, and creates its own direct test verifier facts locally. Do not modify old fixtures or ship a simulator. Real connections/barriers prove ordering; no H2/SQLite, sleeps-as-proof, mocked SQL-state strings, conditional skip or container-less replacement.

| Class (10 methods each) | Exact method → required assertion |
| --- | --- |
| `IvrDirectAuthorizationIT` | `directInboundChainFreezesOneAuthorization` → chain(a), exact wire/DB reservation/cutoff; `postActivationChainFreezesOneAuthorization` → chain(b), prior facts unchanged; `unownedUnregisteredUnverifiedCallerRemainsEligible` → no account/membership/real-name gate; `sameAndNewEventReplayReturnFirstDecision` → success and refusal replay, original source/no alias; `changedSemanticsConflictWithoutMutation` → each field including access mask collision, same event/new event; `expiredAuthorizationReplayNeverRenews` → original seconds/time/cutoff/ciphertext; `taskAndObsoletePurposeChainsAreNormalRefusals` → pending/claimed/linked/late no-dial/contradictory metadata; `currentEligibilityRefusalsHaveNoReservation` → activation/consent/owner/entitlement mapping; `currentUnknownAndCompetingCallsRemainSafe` → current exclusion, UNKNOWN/terminal/started preservation; `snapshotsAuditOutboxAndErrorsRemainRedacted` → exact7 Outbox, one audit, recursive canaries, task/activation/consent/trial immutability. |
| `IvrDirectAuthorizationConcurrencyIT` | `sameEventConcurrentAuthorizationHasOneWinner` → one exact decision/reservation/balance change/fact; `newEventSameSemanticsConcurrentAuthorizationReplaysWinner` → original source retained; `changedCalleeConcurrentAuthorizationConflictsLoser` → one success, loser409; `directAuthorizationAndTaskCreationUseCallerLock` → both serial orders: task-first refusal, direct-first reservation makes fresh task path fail its current guard, no task claim; `directAuthorizationAndCompetingCallUseCallerSubjectLocks` → both orders, current excluded; `bindingRevocationAndReplacementSerializeWithAuthorization` → both orders/no stale release; `activationSuspensionAndConsentChangeSerializeWithAuthorization` → owner subject lock protocol, fresh refusal vs committed frozen result; `ownerAccountAndOrganizationRevocationSerializeWithAuthorization` → advisory ranks and both orders, no membership gate; `currentBindingRiskOpenAndClearSerializeWithReplay` → fresh/same/new-event/lost-ack risk barrier, absent/OPEN/CLEARED; `balanceContentionAndNamedUniqueRacesNeverDoubleReserve` → real balance contention and session/call serialization prevent cooperating duplicate reservation; genuine structured decision/source23505 backstops alone permit whole-rollback/two-attempt retry, unrelated23505 negative; verify reservation/call unique independently with real fixture SQL, not as an observable owner retry. |
| `IvrDirectAuthorizationRollbackIT` | `expectedInsufficientReservationRollsBackAttemptThenFreezesRefusal` → returned Denial.NO_AVAILABLE_ENTITLEMENT, tentative writes undone, GUIDE_PURCHASE/NO_AVAILABLE_ENTITLEMENT normal200; `expectedIntegrityDenialRollsBackAttemptThenFreezesRefusal` → returned Denial.DATA_INTEGRITY, REJECT/DATA_INTEGRITY and no leaked balance revision/reservation or invented allocation code; `technicalReservationFailureRollsBackWholeTransaction` → real owner SQL failure (including generic failure after aborted-transaction role restore), safe503, full rollback of balance/reservation/decision/Outbox/audit, no category2 freeze or second reserve/reauthorization; `cipherFailureRollsBackReservationAndDecision` → seal/open/mismatch failures; `outboxFailureRollsBackBalanceReservationDecisionAndAudit` → no partial facts; `auditFailureRollsBackBalanceReservationDecisionAndOutbox` → no partial facts; `roleRestorationFailurePoisonsWholeTransaction` → unchanged owner finally masks original SQL error when restoration fails, rollback-only whole transaction/no retry, outer finally and LOGIN pool recovery; `lostAckAfterCommitReturnsOnlyProvenOriginal` → actual committed DB rows, injected commit-ack failure outside owner, read proof; `lostAckBeforeCommitOrFailedProofReturnsUnavailable` → rollback/absent/mismatch/read failure/OPEN risk503, no second write; `readOnlyReplayAndNewEventNeverCreateRecoveryArtifacts` → no alias/idempotency/audit/Outbox/cutoff mutation, existing PA52 facts retained. |
| `IvrDirectAuthorizationRoleLeastPrivilegeIT` | `exactFourRoleLoginPassesStartupAndTransactionValidation` → genuine PostgreSQL16 closure; `missingExtraInheritedAndAdminRolesFailClosed` → subset/superset/INHERIT/admin variations; `directLoginGrantsSettingsAndPrivilegeDriftFailClosed` → direct ACL/default/session privilege drift; `subjectDiscoveryUsesSameConnectionMandatoryWitness` → correct role/pid/txid and no subject ensure; `reservationOwnerUsesSameConnectionMandatoryWitness` → balance/reservation writes only under owner; `wrongManagerConnectionReadOnlyAndIsolationAreRejected` → transactional negative matrix; `foreignWritesAndForeignRowLocksRemainDenied` → real42501, subject/org/account/activation/entitlement restrictions under ivr_role; `callerRiskAndCurrentConsentReadsUseOnlyGrantedColumns` → bounded exact reads, no extra grant/schema change; `savepointAndWholeRollbackRestoreRoleAndPhysicalConnection` → category2/category3 physical witness and next checkout; `allTwentyFourMigrationsAndRuntimeAclInventoryRemainUnchanged` → V005/6/7/24 shapes, guard/unique/FK/ACL inventory, no new table/function/role/receipt. |

### 8.3 Existing test edits and finite compatibility closure

- Existing resolve/activation web tests and `IvrActivationConfirmConfigurationTests` change only construction/provider plumbing; retain all six names/assertion obligations in each class, including `preservesCustomerTrialAndResolveConfiguration` and its no-`core.ivr.internal`/no-IVR-wildcard customer-filter assertions. New Available-verifier full-chain proof belongs in the already enumerated eight direct web methods, not extra existing/new method identities.
- The three historical adapters keep their existing 8/6/6 method names; the seven newly enrolled consumers keep 8/8/5/8/8/8/8 = 53 existing method identities in the order of the table below. Retain every predecessor manifest/hash, identity set and adversarial assertion. Change only current live expectations and explicit PA57 projection/new-path delegation at historical reads; never globally exclude a package/path prefix, allow arbitrary modified bytes, repin a predecessor hash or replace historical expected counts with current ones.
- New boundary provides `prePa57Source(Path,byte[])`, `isNewProductionPath(Path)` and `isNewTestIdentity(String)` with exact registries. It has 26 edited-existing-file inverses (not itself), 10 new-production hashes, and the96-method map. The inverse registry is exactly all 26 §3.1 table paths, including `CustomerBoundaryFilter.java`, `IvrActivationConfirmConfigurationTests.java` and all seven newly enrolled consumers; no basename-only entry or implicit exclusion. Every inverse stores pre/post LF hashes and exact bounded edits; before/after stages must match whole hashes, replacements exactly once, predecessor idempotence and corrupted/intermediate/wrong-order rejection. Compute post hashes from actual final implementation bytes; they cannot honestly be fixed before code exists. Reconstruct the §3.1 prehash first, then call unchanged older inverse logic. No cyclic inverse calls or self-referential hash pinning.
- Make `IvrActivationConfirmBoundaryTests.prePa52Source` apply `prePa57Source` first, and its new-production/test-identity predicates delegate to the exact PA57 registries before their own PA52 registries. Existing PA51→PA52 and PA50→PA51 delegation then carries PA57 exclusion/projection to older consumers, including `OperationsTrialPolicyWriteBoundaryTests.prePa49Source`/`historicalBytes`. PA57 inverse implementation must not call these older adapters. Any PA50 helper/POM/docs or source read bypassing those hooks must explicitly apply PA57 first. Project PA52's currently pinned21 new-production files and all modified existing tests before historical hash checks, retaining PA52-only94 and PA51 method sets. Skip exactly the10 PA57 new-production files and subtract exactly the96 PA57 new method identities from predecessor inventories. In particular retain `CustomerCatalogOfferReadAclBoundaryTests`' 419/383 manifests, pre-PA51 identity hash and 2130-method historical set/hash. Never run a current assertion against a projected predecessor merely to retain a stale live expectation.
- CI helper remains91 method identities. Update only current inventory fixtures/expectations, `UnitReportTests.test_wrong_frozen_counts`, `UnitReportTests.test_cli_success`, and `WorkflowContractTests.test_six_full_decoded_body_sha256`'s changed decoded bodies3/4/5 after the implementation. Preserve the six-body identity check, seven-run-block count, unchanged bodies0/1/2, fast-contracts hash, event/job/timeout/permissions contracts and every negative. Derive new decoded body hashes independently; PA57 inverse must recover all old helper/workflow bytes. No blanket fixture repinning or weakened hash assertions.

**Exhaustive current-consumer closure (PA57-PR-A4):** The read-only audit covered all306 existing test Java files (177 unit/69 native classes with methods), all28 architecture test classes, all91 Python helper test identities, the three `shared/qa/*.test.js` files and inline workflow assertions. Exact baseline literal searches and a separate source/POM/CI reader walk found ten existing Java current-consumer files: the three adapters already allowlisted plus exactly the following seven omissions. No additional affected existing test was found; audit paths, exclusions and evidence are recorded in fix-2. Implementation must re-run the same audit on final bytes and stop on any unlisted affected consumer, rather than silently enlarging §3.

All paths in this table are under `backend/src/test/java/com/onecall/archtests/architecture/` and are exact §3/§3.1 entries. These are **future implementation edits**, not permission for this plan-fix task to edit test sources.

| Newly enrolled existing test | Direct live assertions to update; historical assertions to retain |
| --- | --- |
| `CustomerCatalogOfferReadAclBoundaryTests.java` | `migrationOnlyAddsOnePackagedResource`: production440→450, resources27 unchanged. `sourceCiPomAndXmlIdentitiesMatchExactly`: raw unit1532→1588/native984→1024/annotation2517→2613 and current workflow totals/line scan; preserve projected manifests and identity hashes by the exact delegated PA57 subtraction/projection above. |
| `CustomerOrderCreationBoundaryTests.java` | `productionAndTestAllowlistIsExact`: 440/306→450/318. `sourceCiPomAndXmlInventoryIsExact`: POM IT includes69→73 and all current workflow totals, line scan, class/include lengths and exact XML method literals; retain unchanged delegated offer-read proof and `pa41_start_*`/older totals. |
| `CustomerOrderReadBoundaryTests.java` | `finalSourceCiPomXmlAndJarInventoriesAreExact`: 440/306→450/318 and current workflow totals/line scan, unit/native class lengths, include length and exact XML method literals; keep V020, prior IT includes and source/XML mismatch negatives. |
| `OperationsCatalogDraftBoundaryTests.java` | `scansExactPlannedProductionAndTestFiles`: 440/306→450/318; retain exact five-file draft-owner directory inventory, all architecture assertions and frozen/projection proofs. |
| `OperationsCatalogVersionBoundaryTests.java` | `scansExactProductionFiles`: 440/306→450/318; retain owner/module/SQL boundaries and frozen/projection proofs. |
| `OperationsTrialPolicyWriteBoundaryTests.java` | `sourceTestPomAndCiCountsEnrollEveryNewClassExactly`: 440/306→450/318 and helper `UNIT_CLASSES = 177`/`UNIT_METHODS = 1532`→184/1588; preserve all three old IT includes, older inverse bodies/hashes and exact delegation. |
| `EvidenceRoleIvrAssociationAclBoundaryTests.java` | `ciPomAndOrdinaryMethodInventoryMatchExactly`: change only current workflow class/include lengths, totals/annotation scan and exact XML method literals; retain every `pa36_*`/`pa35_*`/`pa38_*`, `[788, 556]`, `1345`, `method_totals == [1127, 738]` and `line_scan_total == 1866` historical assertion. |

**Exact live-literal mapping for all ten Java consumers and CI:** raw production/test440/306→450/318; unit classes/methods177/1532→184/1588; native classes/methods69/984→73/1024; combined methods2516→2612; annotation2517→2613; POM includes69→73. Apply these only to current assertions: workflow `len(unit_expected) == 184`, `len(container_expected) == 73`, `len(includes) == 73`, `current_method_totals == [1588, 1024]`, `sum(current_method_totals) == 2612`, `current_line_scan_total == 2613`, `exact_inventory("target/surefire-reports/TEST-*.xml", unit_expected, 1588)` and `exact_inventory("target/failsafe-reports/TEST-*.xml", container_expected, 1024)`; current unit guard/diagnostic `!= 1588:` / `expected exactly 1588 Surefire unit/module tests`; helper `UNIT_CLASSES = 184`, `UNIT_METHODS = 1588`, `integration_classes": 73`, `integration_methods": 1024`. In the existing three adapters this includes PA50's live POM/helper assertions, PA51's live workflow assertions and PA52's live source/helper assertions. Do not globally replace numeric tokens in embedded historical inverse data, hashes, method names, old diagnostics, fixture values or historical workflow stages. The26 exact PA57 inverses restore every edited current literal and projection addition to its pre-PA57 bytes before older checks; the new boundary additionally proves current live totals without projection.

## 9. Implementation order, CI and documentation decisions

Future S1 order: (1) extend the shared model/codec with compatibility tests; (2) implement direct semantics/trust boundary and same-selector direct branch; (3) wire existing owner graph and atomic repository/service; (4) prove both purpose chains, replay/concurrency/rollback/privileges in real PG16; (5) close exact inverse/CI/JAR/docs evidence. Never claim partial layers as accepted slices.

Expected final inventory: **10 new production Java →450 Java/477 main files; 12 new test Java →318; 7 new unit classes/56 methods →184/1588; 4 new IT classes/40 methods →73/1024; aggregate257 classes/2612 methods; annotation scan2613; 73 POM includes; resources27/migrations24; helper91**. Existing tests receive no additional methods.

Build/CI edits are limited to:

- Add the four exact direct IT includes once each in the existing container-smoke profile; keep failIfNoTests, all69 predecessors, plugin/dependency/toolchain pins and skip behavior unchanged. No new profile or execution split.
- Add exact PA57 FQCN→method sets to workflow unit/native current inventory, raw source scans and report equality; assert184/1588 +73/1024 and source/include/XML set equality. Preserve older PA52→PA51→PA50 reconstruction and every predecessor test, using exact PA57 subtraction/projection. Keep older assertions/diagnostic counts as historical; add current PA57 diagnostics rather than cosmetically rewriting old history.
- Helper UNIT_CLASSES/METHODS and evidence INVENTORY become184/1588/73/1024. Fail-closed current source/report/attestation equality must agree. Runtime-sensitive changes require full evidence, not docs-only reuse. Do not change the five-job DAG, event/permissions/evidence schema, 5/25/25/180/5-minute timeouts, cancellation, transport or provenance policy.
- JAR smoke: retain default boot and both web error-path boots/all existing probes; add exactly11 direct probes per error path: POST canonical503, six non-POST methods404, and POST aliases trailing slash/bare query/nonempty query/semicolon404. Thus22 new direct probes, not substitutes for old ones. Keep no-pool/no-verifier-adapter, exact Problem/header/trace and process-cleanup checks.
- Extend the packaged class-file verifier guard with the direct trusted interface, scanning actual implemented interfaces, not class-name substrings. Only the anonymous unavailable implementation in `IvrDirectAuthorizationUnavailableProviders$<digits>.class` may implement it. Require one packaged unavailable implementation; add a positive actual-class probe, three AlternateVerifier/FixtureVerifier/named-unavailable implementation negatives and two renamed actual-class negatives, preserving the existing ingress and confirmation guards/probes. No production verifier or test fixture may enter BOOT-INF/classes. Dependency coordinates/JAR libraries remain unchanged; retain baseline37/34, ssm72/65, counterparts64, dependency-only8 and packager1 assertions and all existing adversarial probes.

Documentation: add a bounded PA57 implementation overlay to docs/14, without touching frozen registries/tables or older PA51/PA52 overlays: existing decision is replay store, both chains, shared-owner roles, no platform direct scope, payload redaction, transaction proof and remaining provider boundary. Explicitly resolve §10.14's generic “masked callee” prose as §5.2 specifies: A1/OpenAPI internal-only `authorization.calleeNumber`, entire authorization omitted from redacted projections, no public mask field or contract edit. Record the existing three-value Denial mapping and decision/source-only retry versus reservation-owner full-rollback503 distinction. Update backend/README current inventories/route, full-filter-chain admission and internal encrypted-payload boundary, not historical implementation statements. In docs/operations/ci-validation-layering.md change only current inventory references184/1588/73/1024 and73 includes, preserving PA55's 180-minute timeout and PA56's historical evidence. No docs/12/13/16/17/19, protocol/security/acceptance model or operations provisioning change is needed. The completion report describes real evidence, never production/provider acceptance.

## 10. Validation commands, counts and stop conditions

**Plan-stage evidence:** read-only source/contract inspection, independently enumerated baseline counts, branch/HEAD and predecessor hashes only. No Maven, container, JAR, CI helper test or contract suite was run by this planner. All commands below are obligations for the authorized implementation gate, not claims of green.

Use the current project pins: JDK21.0.13+9, Maven wrapper3.9.9, Node22.23.4, locked A1 npm dependencies and real Docker/PostgreSQL16. Preserve command output, exit code, start/end identity, fresh XML, counts and SHA256 logs under allowed generated output locations, not new tracked/private repo files. No skip flags, selective profile masquerading as full evidence or reuse of stale XML. Environment/quota/Docker/toolchain/runtime/time-budget inability is a blocker, not a waiver; do not launch work known to exceed the runner's permitted budget.

### 10.1 Focused new and adjacent checks

From `backend`, new unit/web/architecture (7 classes, **56** methods):

```bash
./mvnw -B -ntp -Dtest=IvrDirectAuthorizationSemanticsTests,IvrDirectAuthorizationServiceTests,IvrDirectAuthorizationCodecTests,JooqIvrDirectAuthorizationRepositoryTests,IvrDirectAuthorizationWebTests,IvrDirectAuthorizationConfigurationTests,IvrDirectAuthorizationBoundaryTests test
```

Affected existing unit/web/architecture (**33 classes/219 methods** = original26/166 + seven audited consumers/53, retain every identity):

```bash
./mvnw -B -ntp -Dtest=IvrInboundResolveSemanticsTests,IvrInboundResolveServiceTests,IvrInboundDecisionCodecTests,JooqIvrInboundResolveRepositoryTests,IvrInboundResolveWebTests,IvrInboundResolveConfigurationTests,IvrInboundResolveBoundaryTests,IvrActivationConfirmSemanticsTests,IvrActivationConfirmServiceTests,IvrActivationConfirmCodecTests,JooqIvrActivationConfirmRepositoryTests,IvrActivationConfirmWebTests,IvrActivationConfirmConfigurationTests,IvrActivationConfirmBoundaryTests,IvrSubjectIdentityTests,IvrCallUsageReservationTests,IvrActivationConfirmationTests,IvrActivationTrialTests,OutboundCallTaskSemanticsTests,CustomerOutboundCallTaskServiceTests,JooqOutboundCallTaskRepositoryTests,CustomerOutboundCallTasksWebTests,CustomerOutboundCallTaskConfigurationTests,CustomerOutboundCallTaskBoundaryTests,CustomerCatalogOfferReadAclBoundaryTests,CustomerOrderCreationBoundaryTests,CustomerOrderReadBoundaryTests,OperationsCatalogDraftBoundaryTests,OperationsCatalogVersionBoundaryTests,OperationsTrialPolicyWriteBoundaryTests,EvidenceRoleIvrAssociationAclBoundaryTests,ModuleBoundaryTests,BootstrapDependencyBoundaryTests test
```

Together these are **40/275**, not the full unit gate. Each selected run must report exactly its own class/method identity set and zero failures/errors/skips; archive focused reports before later runs overwrite them.

New native proof (**4 classes/40**, plus all unfiltered184/1588 unit tests run by verify):

```bash
./mvnw -B -ntp -Pcontainer-smoke -Dit.test=IvrDirectAuthorizationIT,IvrDirectAuthorizationConcurrencyIT,IvrDirectAuthorizationRollbackIT,IvrDirectAuthorizationRoleLeastPrivilegeIT verify
```

Affected existing PG16 regressions (**12 classes/180**: PA51 four40, PA52 four40, PA50 three36, PostgresContainerIT64; plus unfiltered184/1588 units):

```bash
./mvnw -B -ntp -Pcontainer-smoke -Dit.test=IvrInboundResolveIT,IvrInboundResolveConcurrencyIT,IvrInboundResolveRollbackIT,IvrCallerlessRejectedCallSchemaIT,IvrActivationConfirmIT,IvrActivationConfirmConcurrencyIT,IvrActivationConfirmRollbackIT,IvrActivationConfirmRoleLeastPrivilegeIT,CustomerOutboundCallTasksIT,CustomerOutboundCallTaskConcurrencyIT,CustomerOutboundCallTaskCancellationIT,PostgresContainerIT verify
```

Combined focused native proof is **16/220**, not full native proof. Assert PG16, fixture schema/ACL and actual concurrency serial orders; any skipped container or stale/extra selected report fails. Do not apply the full73-class report gate to a deliberately selected run or call a selected run full evidence.

### 10.2 Required clean full Maven, helper, report/JAR/firewall evidence

From repository root, in this order (the final full command supersedes earlier reports):

```bash
python3 -B -m unittest discover -s .github/scripts -p 'test_ci_validation.py'
export CI_UNIT_STARTED_NS=$(date +%s%N)
(cd backend && ./mvnw -B -ntp clean test)
python3 -B .github/scripts/ci_validation.py unit-reports
export CI_UNIT_STARTED_NS=$(date +%s%N)
(cd backend && ./mvnw -B -ntp -Pcontainer-smoke clean verify)
python3 -B .github/scripts/ci_validation.py unit-reports
```

Expected helper91/91; each clean unit gate184/1588; full native73/1024; aggregate257/2612, all zero failures/errors/skips. Full verify must be unfiltered, build the executable JAR and have exact fresh XML/source/POM identities, annotation2613 and includes73. Preserve these as current-run evidence; neither old PA52 reports nor successful source enumeration qualifies.

Execute the workflow's **actual decoded** full-runtime run blocks3,4,5 (zero-based among seven) locally after full verify: exact report/inventory contract; default/two-web JAR smokes; actual JAR/dependency/verifier firewall. Do not hand-copy a reduced replacement. This read/execution wrapper avoids maintaining another CI script:

```bash
python3 -B - <<'PY'
from pathlib import Path
import re
import subprocess
import sys
sys.path.insert(0, '.github/scripts')
from test_ci_validation import WorkflowContractTests
workflow = Path('.github/workflows/ci.yml').read_text()
parts = re.split(r'^  ([a-z][a-z-]*):\n', workflow.split('\njobs:\n', 1)[1], flags=re.M)
contract = WorkflowContractTests()
contract.jobs = dict(zip(parts[1::2], parts[2::2]))
bodies = contract.decoded_runs('full-runtime')
assert len(bodies) == 7
for index in (3, 4, 5):
    subprocess.run(['bash', '-e', '-o', 'pipefail', '-c', bodies[index]], cwd='backend', check=True)
PY
```

Expected all pre-existing probe/dependency inventories retained, exactly22 added direct web probes, unavailable-only direct verifier and its specified positive/three implementation-negative/two rename-negative checks. Helper digest test must independently match decoded edited bodies and inverse proof. Do not execute hosted `attest/resolve/classify` without the separately authorized event/remote context; local tests prove their policy offline, not hosted provenance. Hosted final-candidate full-evidence observation remains Controller-owned.

### 10.3 Frozen contract/architecture checks

Run the unchanged `fast-contracts` commands from the current workflow (after JDK/Maven/Node version checks), including `(cd api/openapi && npm ci && npm run check:s3)`, A2s3, A3s3, A4s2, A5s1 and A5s2 with all current arguments and `--check-doc-links`. A reproducible local invocation executes its existing decoded bodies rather than inventing alternate arguments:

```bash
python3 -B - <<'PY'
from pathlib import Path
import re
import subprocess
workflow = Path('.github/workflows/ci.yml').read_text()
parts = re.split(r'^  ([a-z][a-z-]*):\n', workflow.split('\njobs:\n', 1)[1], flags=re.M)
jobs = dict(zip(parts[1::2], parts[2::2]))
for block in re.split(r'^      - ', jobs['fast-contracts'], flags=re.M)[1:]:
    lines = block.splitlines(keepends=True)
    directory = re.search(r'^        working-directory: (.+)$', block, re.M)
    for offset, line in enumerate(lines):
        run = re.fullmatch(r'        run: (.*)\n', line)
        if not run:
            continue
        command = run[1]
        if command == '|':
            body = []
            for following in lines[offset + 1:]:
                if following.strip() and not following.startswith('          '):
                    break
                body.append(following[10:] if following.strip() else '\n')
            command = ''.join(body)
        subprocess.run(['bash', '-e', '-o', 'pipefail', '-c', command], cwd=directory[1] if directory else '.', check=True)
PY
```

No contract/model fixture additions are authorized, so their exact stage inventories remain those enforced by the unchanged validators/fixtures; record the actual stage summaries and verify zero drift/invalid fixtures. In particular A149 operations, A5 fixed16 units/96 cells/90 represented/6 justified N/A/zero deferred; runtime evidence stays NOT_RUN/productionAccepted=false absent separately admitted evidence. Fake/stale OpenAPI bundles, missing npm tools, skipped stages or edited validator expectations are stop conditions, not acceptable substitutes. ModuleBoundaryTests/BootstrapDependencyBoundaryTests and both old/new architectural inverse/firewall checks must also pass in focused and full Maven runs.

Finally compare the implementation diff against the exact49 write set and 26 edited-existing inverses, all96 new test identities and original identities; repeat the exhaustive current-consumer audit in §8.3 and assert no unaccounted direct live count/CI literal consumer, changed migration/OpenAPI/provisioning bytes, role/schema/resource/dependency drift or generated files staged. Any extra file, method/count discrepancy, lost old assertion, inverse ambiguity, unsupported direct shape/policy assumption, absent PG16 proof or unresolved technical failure stops S1 and returns to Controller. Do not expand scope, lower counts, repin historical artifacts or call the slice complete.

## 11. Risks, residual owners and completion gate

| Risk/residual | Bound and owner |
| --- | --- |
| Incorrectly copying IVR_CONFIRM receipts/direct event-global uniqueness | This plan uses only V005 composite source + call/purpose; Backend implements/tests, independent plan/code reviewers verify. If a stronger durable identity requirement is requested, Controller must reconfirm schema scope first. |
| Two-chain/current-purpose ambiguity and expired/fresh task races | Exact A0§9.14 chain/no-task rules and caller lock; Backend owns all serial-order/native proof. Never expire or claim a task to make direct succeed. |
| Shared Decision null-action or model constructor regression | Old overloads/byte projections plus all adjacent/full tests; Backend/reviewers. |
| Privilege/lock/role/savepoint error | No new owner seam/ACL, exact four-role witness, real42501 and native rollback tests; Backend/DB security. |
| Live ingress/session/callee confirmation attribution and key negotiation | Q1/Q15/Q26 Security/IVR/Backend owners; production verifier remains unavailable. No hardcoded confirmation key or simulated provider constitutes closure. |
| Number HMAC/envelope key retention and access-identity replay across rotation | Q2/Q3/Q25 Security/KMS/Operations, existing approved provider contract; unavailable historical material fails closed, no key/provider scope here. |
| Allocation, duration/cap/window policy values | Q5/Q25 Product/Finance/Entitlement/IVR owners; ApprovedInputs only, no chosen production numeric value. |
| Noncooperating direct-role SQL and hosted infrastructure/CI | Existing R6/credential/operations owners retain residual risk; native cooperative proofs and unchanged ACLs do not claim every arbitrary role write is safe. Hosted final-head CI/timeouts/runner access are Controller/Infrastructure observations, not a planner claim. |
| B-leg exactly-once, telephony, media, settlement and production acceptance | Q7/Q28 and existing IVR/line/evidence owners; not implemented or simulated, A5 acceptance unchanged. |
| Worktree portability | Linux Git needs the existing explicit git-dir/work-tree mapping; never rewrite `.git` or index/metadata to make this plan task convenient. |

Blocking contract/schema questions at planning completion: **none under the frozen composite-key, decision-only design**. Residual production inputs are deliberately unavailable owners, not authority to invent policy or enlarge this feature. Independent review may reject the plan; that does not authorize implementation before acceptance.

Future S1 completion artifact must contain: task/provider, confirmed base and final inspected identity, exact49-file allowlist/diff disposition and 26 inverse entries, exhaustive current-consumer audit, one-slice outcome,96 method-identity table and current/predecessor counts, API/replay/reason/chain and role/lock/savepoint evidence, all command/exit/fresh XML/log hashes, PG16 version/concurrency/rollback details, Available-verifier full-chain canonical200/concealed404 and exact Outbox/redaction/JAR/firewall results, docs changes, unresolved findings/residual owners, and explicit local-vs-hosted/production limits. An incomplete required gate is `blocked`, not pass. Implementation completion returns to Controller for the separately authorized independent code-review gate; no automatic commit/stage/push/PR/approval/reviewer/comment/merge action.

**Plan-fix-2 completion format:** task/provider; exact two changed artifact paths and raw/LF SHA256; accepted High PA57-PR-A4 disposition and preserved A1/A2/A3/duplicate-B fixes; exhaustive consumer audit, corrected file/inverse/source/test/focused/CI arithmetic and bounded read-only validation, not fabricated test passes; blockers/residual owners; next entry **`independent plan re-review`**. Stop after editing this plan, adding only its fix-2 artifact and self-checking both. No implementation, re-review dispatch or external action is authorized or performed by this task.
