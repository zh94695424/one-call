# PA52 renewed Option A plan v2 — fix 1 evidence

Task: `pa52-plan-v2-fix1-gpt-20261221-194548` · Date: 2026-12-21 · Gate: `fix 1`.

## 1. Authority, baseline and outcome

This is a **plan-only correction**, not implementation, approval or a gate
transition. Authority is Control's renewed Option A Goal Confirmation and
independent A/B plan-review intake in
`docs/gateflow/project-execution-control.md` (§§ starting at lines 165 and 263).
Read both complete review artifacts:
`docs/reviews/plan-review-20261221-194034.md` (A, pass-with-risks) and
`docs/reviews/plan-review-20261221-193226.md` (B, pass), the full current plan v2,
and the directly relevant contract/source/schema/hash witnesses.

- Branch: `codex/pa52-ivr-activation-confirm-foundation`.
- Fix starting HEAD: `ace18d27377bca417465172967e69a3960e14822`.
- Original plan inspection start remains
  `64fa3ede1764bc98c9d71554da673c1153bea1e6`; it is not rebased or repinned.
- Reviewed plan baseline LF SHA256:
  `c2a67002cef72ce2ef654842a9a622551938aaebbc5f5fefa8c598d411231143`.
- Corrected plan LF SHA256:
  `516f93ed93c0a5b95846b51f4195d955590289a26789a54e1a363bfbe7895878`.
- Only writes: `docs/gateflow/pa52-ivr-activation-confirm-foundation-plan-v2.md`
  and this new evidence artifact. The pre-existing untracked zero-byte `.codex`
  entry is not task output and is untouched.

All three accepted findings and both accepted OQ clarifications are addressed
in the plan. This is author evidence only; no independent acceptance is claimed.

## 2. Exact before/after changes

### PA52-PLAN-R-A-F1 — medium — starting LF hash witnesses

Before: §9.3 claimed SHA256 after CRLF→LF but mixed 20 LF values with three raw
CRLF checkout hashes. After: one explicit convention covers all 23 §9.3 entries:
SHA256 of `git show <starting-commit>:<path>` blob bytes after CRLF→LF replacement
only, not raw checkout bytes and not a Git object ID. Every audited blob already
has LF and zero CR. Original-start and fix-start committed bytes are identical
for every entry. The 20 correct values remain unchanged; only these three change:

| §9.3 path | Before (raw CRLF) | After (LF/blob SHA256) |
| --- | --- | --- |
| `backend/src/test/java/com/onecall/archtests/container/IvrInboundResolveRollbackIT.java` | `9da0110f6c3fdf5735e52fe3b64c56886b3cc00503ed13236aba3d05bd423ed2` | `597251f47f5a7a949a4bb7abad57f79cddd0c653cf1973d6cbbd5db3435812a7` |
| `api/openapi/onecall-v1.openapi.yaml` | `d89f14bad0f98b73835d47562c38a19a175a2c7aeb61bfaf9b2bd73a3b1194a1` | `3bf14789e725f4be18014d805c69d0cb808f47bda4c6b1db8c80068d63e04c0f` |
| `backend/ops/postgresql/pa25-runtime-identities.sql` | `f33cdcccd44085e20328492bc0e6080820fb62412f475b636f77d1b03565f8cf` | `e4250b368b4e25b8bebe03f632c4ad96d5232a96623a7c93fd50060263f9b7d2` |

Direct cross-checks: `.gitattributes` specifies CRLF checkouts for OpenAPI/PA25
SQL; `OperationsTrialPolicyWriteBoundaryTests.java:39` already pins the OpenAPI
LF hash; `IvrInboundResolveBoundaryTests.java:45` already uses the PA25 LF hash.
Those sources and historical pins are unchanged. §3 lists the complete audit.

### PA52-PLAN-R-A-F2 — medium — confirmation Outbox payload

Before, §6 required:

```text
decisionId,callId,purpose,action,reasonCode,reservationId,taskId,decidedAt
```

After, §6 requires exactly docs/14 §10.17's existing
`IVR_CONFIRMATION_DECIDED` key set (`docs/14-production-data-model-and-flyway-schema-spec.md:3965`):

```text
decisionId,callId,purpose,action,reasonCode,reservationId,taskId,authorizedRecordingSeconds,authorizationExpiresAt
```

Removed `decidedAt`; added the two frozen authorization fields. Domain, dedupe,
aggregate type/ID, emitter, emission cardinality and rollback rules are unchanged.
§8.1 now explicitly assigns exact key-set equality and no-extra-key assertions
to existing proposed `freezesPurposeSourceAndRedactedCompletionExactly` and
`redactsAllPersistedFactsErrorsAndCapturedLogs` methods. Database decision time
remains only in the frozen decision and separately authorized audit contract,
not this Outbox payload. No docs14 §10.17 edit or broader reconciliation is added.

### PA52-PLAN-R-A-F3 — low — persisted idempotency result type

Before, §4.3 specified:

```sql
SELECT platform.idempotency_complete(?,?,'IVR_DECISION',?,?::jsonb,?)
```

After, it specifies the literal fixed by docs/14 §9.11 step 11
(`docs/14-production-data-model-and-flyway-schema-spec.md:3282`):

```sql
SELECT platform.idempotency_complete(?,?,'ACTIVATION_CONFIRMATION',?,?::jsonb,?)
```

§5.1 step 5 changes generic replay “check result type/UUID” into an explicit
`ACTIVATION_CONFIRMATION` result-type check plus result UUID. §8.1 adds persisted
`platform.idempotency_record.result_type = 'ACTIVATION_CONFIRMATION'` assertions
for first completion, same-event replay and new-event alias under existing
proposed `freezesPurposeSourceAndRedactedCompletionExactly`,
`replaysEventAndNewEventBeforeEveryMutableEffect` and
`replaysSameAndNewEventWithoutRenewalOrFacts`. The IT observes persisted rows via
diagnostic owners; no runtime direct platform-table read/grant is introduced.
`IVR_DECISION` remains the correct Outbox/audit aggregate/resource type; it is not
globally renamed. V001 accepts nonblank result-type text and is not modified.

### OQ-1 — accepted wire-status clarification and adjacent contradictions

Before, §3.1 grouped all “nonblank/length/digest/enum semantic failures” under
400 `IVR_ARGUMENT_INVALID`; §8.1 merely said “Closed-body422 / semantic400”.
After, §3.1 and the §8.1 request-case assertion row explicitly require:

1. Retain route/authentication-before-binding ordering. Missing/null/non-string,
   unknown/duplicate fields, malformed JSON/UTF-8 and oversize body remain
   structural 422 `VALIDATION_FAILED` (including a missing/null/non-string eventId).
2. After structural binding, the operation-specific docs/14 §9.11 step 1 rule
   for a blank or over-128-character string eventId takes precedence over the
   general closed-schema length rule: 400 `IVR_ARGUMENT_INVALID`, before
   `idempotency_begin` or any domain effect.
3. Other closed-schema type/length failures, including policyCode/policyVersion/
   promptVersion outside 1–64, are 422. A contentSha256 failing the exact OpenAPI
   `^[0-9a-f]{64}$` pattern is 422. Any string decision other than `ACCEPT` is
   422 `VALIDATION_FAILED`, not 400.
4. Do not import PA51 resolve's enum-as-400 precedent or invent a blanket
   nonblank/semantic-400 rule for other body strings. Schema-valid but stale or
   nonmatching current policy/prompt/digest remains normal
   `200 GUIDE_ACTIVATION/CONSENT_REQUIRED`; absent required fields stay invalid.

Authority: OpenAPI `IvrActivationConfirmRequest` at line 6830 fixes the six
required string fields, lengths, digest pattern and ACCEPT-only enum; docs16
§1 at line 45 explicitly maps unknown closed-body enum to 422 and §4 at line 135
maps closed-schema type/length failure to 422; docs14 §9.11 at line 3262 supplies
the explicit eventId exception. This corrects actual neighboring length/digest
contradictions, without changing OpenAPI/docs16, PA51 resolve admission, trusted
key semantics, route behavior, Problem codes or domain outcomes. Cases extend
the existing proposed web binding/argument/normal-decision test identities,
not the test-method inventory.

### OQ-2 — authorized minimal PA51 selector reuse

Before, §1 said extraction was necessary; §5.2 step 12 required shared predicates
and preserving resolve behavior/constructors, but did not explicitly attribute
authorization to Control's clarification. After, those two locations state
explicitly that extracting PA51's existing task/access/entitlement/attempt block
into `IvrCallActionSelector` is authorized reuse under the renewed goal to avoid
a second routing implementation, not further scope expansion or a broader
refactor. Step 12 expressly retains all PA51 method identities, the existing
nine-argument `DefaultIvrInboundResolveService` constructor, resolve behavior,
unchanged service/IT/concurrency regressions and §9.2's exact finite inverses.
No path or proposed test identity is added; INITIAL_RESOLVE and POST_ACTIVATION
savepoint ownership/modes and the PA52-before-PA51 inverse chain stay unchanged.

## 3. Complete recomputed §9.3 LF hash audit

Read-only audit used Python standard-library `subprocess.check_output` with
`git show` at both full commit IDs in §1, then
`hashlib.sha256(blob.replace(b'\r\n', b'\n')).hexdigest()`. It asserted original
and fix-start blobs equal and zero CR in all 23. Result: 23 audited, 20 original
values match, exactly the three F1 corrections above. These are source witnesses,
not executed application tests. No source or checkout bytes were rewritten.

| Exact path | Recomputed starting LF SHA256 |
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
| `api/openapi/onecall-v1.openapi.yaml` | `3bf14789e725f4be18014d805c69d0cb808f47bda4c6b1db8c80068d63e04c0f` |
| `backend/ops/postgresql/pa25-runtime-identities.sql` | `e4250b368b4e25b8bebe03f632c4ad96d5232a96623a7c93fd50060263f9b7d2` |

## 4. Unchanged scope and history

Read-only comparison to fix-start verifies the one-slice rationale (§2), complete
58-path S1 allowlist (§7), exact 94 proposed method identities (§8 before §8.1),
inventory/finite-inverse controls (§9.1–9.2), all migration witnesses (§9.4),
future validation commands (§10), and documentation/residual/completion section
(§11) are unchanged text. The registry still has 58 unique paths and the matrix
still has 13 classes/94 methods (9 × 6 unit plus 4 × 10 IT). Existing regression
tests, method/constructor obligations and exact inverse hunks are not relaxed.

Renewed Option A, exact-four credential closure and single added SET edge,
same-connection role/witness restoration, transaction/replay/savepoint ordering,
concurrency/whole-rollback/uncertain-commit behavior, redaction, no new schema/
DB role/function/migration, and all Q1–Q3/R1–R7 residual owners/destinations remain.
The authorized future docs14 reconciliation is not broadened. No actual code,
test, migration, schema doc, OpenAPI, README, CI, POM, Control or review artifact
is edited. Historical blocked plan and all PA51 artifacts/pins are untouched.

Independent LF/blob historical identities retained:

| Unchanged artifact | SHA256 |
| --- | --- |
| `docs/gateflow/pa52-ivr-activation-confirm-foundation-plan.md` | `5babdc1ced6ee4776612d2a5fa58ffeb58db5a174166ddeece6e870ce24dd3df` |
| `docs/gateflow/project-execution-control.md` | `f92bdae8cc4d40e7f4687f373c8cd7ddbfbb57120d75c2ea2cf9634286165ee7` |
| `docs/reviews/plan-review-20261221-194034.md` | `e2a51b8f685300a95d02de7cd0c09cc08729d8be7617eef04c8f6ad249d863e2` |
| `docs/reviews/plan-review-20261221-193226.md` | `67578966fa2d6384a05c08190c618c00c9c9c8cc8b614459fa09d1b20163af5b` |

## 5. Honest plan-only validation and stop boundary

Performed only read-only repository inspection and plan-artifact consistency
checks: Git HEAD/branch/status/diff inspection, direct Git-blob SHA256 audit of
all 23 §9.3 entries at both commits, normalized historical identity checks,
unchanged-section comparisons, 58-path/94-method inventory assertions, targeted
contract/literal/key-set checks and `git diff --check`. No build, Maven, unit/
integration/native test, Docker/PostgreSQL execution, OpenAPI validator or CI
suite is run or claimed. The plan's future validation commands are not executed.
Git emits LF→CRLF checkout-conversion warnings under the existing Git settings;
they are not application validation results or reasons to rewrite source bytes.

Stop after the corrected plan and this fix artifact. No subagent, stage, commit,
push, PR, merge, approval, ready action, reviewer request, external comment,
implementation, plan re-review or gate transition is performed. Runtime safety,
fresh implementation tests and independent review remain unproven.
