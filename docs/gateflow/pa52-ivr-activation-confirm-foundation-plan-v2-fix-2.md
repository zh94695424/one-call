# PA52 accepted-plan fix-2 — shared purpose-aware Decision

Task: `pa52-plan-v2-fix2-gpt-20261221-201314` · Date: 2026-12-21.

**Status: plan amended only; stop before plan re-review.** No S1 implementation,
acceptance, readiness, external comment or reviewer request is claimed.

## 1. Authority and inspected evidence

- Workspace: `/mnt/c/Users/Administrator/.codex/worktrees/pa52-ivr-activation-confirm-foundation/codex-call`.
- Branch: `codex/pa52-ivr-activation-confirm-foundation`.
- Starting HEAD: `1fdaacfa028b907ff122f15b9c6fe1b68c9f70c0` (confirmed locally).
- Binding target: `docs/gateflow/pa52-ivr-activation-confirm-foundation-plan-v2.md`.
- Control's S1 blocker intake at `docs/gateflow/project-execution-control.md:417`
  accepts PA52-S1-B1 and selects exactly the additional existing model path;
  its next-entry instruction at line440 requires plan fix-2, not implementation.
- Read the blocked S1 report, original blocked plan, accepted plan v2/fix-1,
  and reviews `plan-review-20261221-193226.md`, `plan-review-20261221-194034.md`,
  `plan-review-20261221-195946.md`, `plan-review-20261221-200115.md` under
  `docs/reviews/`. They remain immutable; old58-path/23-witness statements in
  historical artifacts are not rewritten as current authority.
- Direct source evidence: `backend/src/main/java/com/onecall/core/ivr/internal/inboundresolve/IvrInboundResolveService.java:19`
  defines a final record with13 components and a hardcoded `purpose()` returning
  `INBOUND_RESOLVE`. `IvrDecisionDtos.java:9` calls the shared codec projection;
  `IvrInboundDecisionCodec.java:29` projects `decision.purpose()`. Its open path
  constructs the13-argument default and compares the full reprojected wire.
  `DefaultIvrInboundResolveService.java:187` constructs that13-argument model.
  Existing PA51 codec tests exercise frozen resolve purpose/envelope, tamper,
  replay, buffer clearing and redaction. No alternate DTO is necessary.
- Inspected exact boundary/hash consumers, CI inventory constants/maps, POM
  includes and ModuleBoundaryTests' discovered-edge logic. No dependency or
  further write outside the selected59-path closure is required by this change.

## 2. Before/after amendment map

| Plan section | Before | After |
| --- | --- | --- |
| Intro | Original plan inspection only | Preserve original base; identify fix-2 HEAD and accepted B1 without claiming acceptance |
| §3.3 | Reuse existing Decision while it always returned resolve purpose | Exact14-argument purpose-aware record plus exact13-argument compatibility constructor; constant redacted toString; two allowed purposes; shared unchanged DTO |
| §§3.3/4.3 | New confirmation service returns existing model without constructible confirmation purpose | Same service return type; all fresh confirmation branches explicitly construct carried ACTIVATION_NEXT_ACTION; existing resolve construction/default remains INBOUND_RESOLVE |
| §3.3 codec | General expected-purpose prose | Fixed expected purpose per existing/new public seal/open pair; private shared expected-purpose helpers; strict projection/open/snapshot/lookup purpose validation; old resolve wire/envelope unchanged |
| §7/§7.1 | 58 =21 existing +21 new production +15 new tests/support +1 report;21 existing entries | 59 =22 existing +21 new production +15 new tests/support +1 report; model added as existing item22; old new-path items22–58 become23–59 |
| §8.1 | Existing94 method identities/case matrix | Same exact94 identities; assign legacy constructor/DTO/envelope/cross-purpose/replay/redaction and inverse tamper assertions inside them |
| §9.1/§10 | Planned final counts and implementation commands | Unchanged: existing-file modification adds no source file/class/test method/resource/include |
| §9.2 | Finite inverses for21 existing paths; size58 |22 exact existing-path inverses; size59; exact model current→predecessor block/hash and negative probes; PA52 before PA51 |
| §9.2 lockstep consumers | Existing planned consumer obligations | Name all affected consumers; retain14 modules/19 discovered edges and historical PA51 pins; no new consumer write path |
| §9.3 |23 witnesses =21 changed paths +2 controls |24 witnesses =22 changed paths +2 controls audited at fix-2 HEAD;23 prior values unchanged |
| §10 final inventory | exact58-path registry | exact59-path registry; all validation commands otherwise unchanged |

The new canonical constructor carries `String purpose` third; null/unknown values
throw constant-message IllegalArgumentException, not a payload-bearing error.
The compatibility constructor delegates to the literal `INBOUND_RESOLVE` and
adds no unrelated field validation. Generated accessor/equality/hashCode carry
purpose; cross-purpose values are intentionally unequal. The old resolve service
constructor, API and observable envelope remain unchanged; binary/reflective
record-layout compatibility is not claimed. Confirmation does not manufacture a
second return type or add a DTO overload. New code still maps persisted integrity
failures to sanitized503 and identity conflicts under existing409 precedence.

Exact **planned, not applied** single-record replacement:

```diff
--- a/backend/src/main/java/com/onecall/core/ivr/internal/inboundresolve/IvrInboundResolveService.java
+++ b/backend/src/main/java/com/onecall/core/ivr/internal/inboundresolve/IvrInboundResolveService.java
@@ -16,10 +16,21 @@
     record Task(String taskId, String businessType, String calleeMasked, String calleeNumber) {
         @Override public String toString() { return "Task[redacted]"; }
     }
-    record Decision(UUID decisionId, String callId, Action action, CallerState callerState, TaskMatch taskMatch,
+    record Decision(UUID decisionId, String callId, String purpose, Action action, CallerState callerState, TaskMatch taskMatch,
             String reasonCode, int availableRecordingSeconds, Instant balanceAsOf, UUID reservationId,
             Integer authorizedRecordingSeconds, Instant authorizationExpiresAt, Instant decisionAt, Task task) {
-        public String purpose() { return "INBOUND_RESOLVE"; }
+        public Decision {
+            if (!"INBOUND_RESOLVE".equals(purpose) && !"ACTIVATION_NEXT_ACTION".equals(purpose)) {
+                throw new IllegalArgumentException("invalid decision purpose");
+            }
+        }
+        public Decision(UUID decisionId, String callId, Action action, CallerState callerState, TaskMatch taskMatch,
+                String reasonCode, int availableRecordingSeconds, Instant balanceAsOf, UUID reservationId,
+                Integer authorizedRecordingSeconds, Instant authorizationExpiresAt, Instant decisionAt, Task task) {
+            this(decisionId, callId, "INBOUND_RESOLVE", action, callerState, taskMatch, reasonCode,
+                    availableRecordingSeconds, balanceAsOf, reservationId, authorizedRecordingSeconds,
+                    authorizationExpiresAt, decisionAt, task);
+        }
         @Override public String toString() { return "Decision[redacted]"; }
     }
     Decision resolve(Invocation invocation);
```

The complete original model LF hash is `1f65372f99c1ca151addd5d92d604f57bd4b88b70eb96580fe8e2d8894536da3`.
The complete prospective model LF hash is `610e1c790bb0789a35b65e0f88be5e9efa7efaf2807a3bbe623c7f633fd91be1`.
Those values were computed from starting committed bytes and this one literal
replacement; no Java source file was written or compiled. §9.2 requires the two
record blocks as one Base64 hunk pair, exact-count1, with the full-file guards.

## 3. Complete recomputed §9.3 witness audit

Read-only Python standard library used `subprocess.check_output(['git','show',
commit + ':' + path])` and `hashlib.sha256(blob.replace(b'\r\n', b'\n'))`.
For every row, asserted zero CR in the committed start blob, matched the
published old value when present, and asserted equality to the original
`64fa3ede1764bc98c9d71554da673c1153bea1e6` blob. Result:24/24 audited,23/23
prior values matched; the added interface is1471 LF bytes. The last two entries
are controls, not changed-file permissions. This audit does not repin PA51 or
change any §9.4 migration hash.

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
| `api/openapi/onecall-v1.openapi.yaml` | `3bf14789e725f4be18014d805c69d0cb808f47bda4c6b1db8c80068d63e04c0f` |
| `backend/ops/postgresql/pa25-runtime-identities.sql` | `e4250b368b4e25b8bebe03f632c4ad96d5232a96623a7c93fd50060263f9b7d2` |

## 4. Lockstep closure and unchanged inventories

- `IvrActivationConfirmBoundaryTests`: exact59/existing22 registry and all22
  inverses, current440/467 manifest, existing94 new identities, model-specific
  missing/duplicate/renamed/altered-hunk/default/purpose/hash/prefix/suffix and
  wrong-order negatives; positive LF/CRLF and predecessor forms.
- `IvrInboundResolveBoundaryTests`: run shared prePa52Source on the added model
  before its production manifest/prePa51Source; keep6 existing methods,
  ALLOWLIST114, NEW_MAIN27, INVERSES6,446/419 and historical hashes/identities.
  Existing read-only CustomerOutboundCallTaskBoundaryTests,
  OperationsCatalogVersionBoundaryTests and OperationsCatalogDraftBoundaryTests
  keep consuming that adapter; no independent broad exclusion or edit.
- `CustomerCatalogOfferReadAclBoundaryTests`: unchanged planned current counts;
  shared adapter strips the model for historical manifests and identity chains.
- `ModuleBoundaryTests`: exact allowedDependency named-interface additions remain
  the already-planned three.14 modules and19 unique discovered module edges
  remain fixed because the target modules already depend on each other; adding
  a field to the internal Decision model introduces no module edge.
- Workflow/CI helpers/POM/README retain the same planned identity maps, three
  changing runtime-body hashes, four Failsafe includes,91 Python identities and
  current totals. Runbook/docs14 gain no extra fix-2 obligation. DTO and PA51
  codec/service tests remain read-only. No external59-path consumer is needed.

Final planned inventories remain production Java440/main files467/resources27/
migrations24, test Java306, unit177 classes/1532 methods, IT69/984, aggregate246/
2516, annotation lines2517; new slice unit9/54 +IT4/40 =13 classes/94 methods.
The fix adds no class, test method, resource, dependency or command. §10 commands
remain future implementation obligations, not commands executed by this agent.

## 5. Preserved contracts and honest validation

Preserved one behavior slice, renewed Option A exact-four existing roles,
selector reuse, owner seams, transaction/lock order, immutable replay before
mutable effects, savepoint boundary, concurrency and role/restoration failure
behavior, whole rollback/uncertain commit, redaction, and residual owners.
Preserved nine-key IVR_CONFIRMATION_DECIDED payload with no decidedAt,
ACTIVATION_CONFIRMATION idempotency result type, structural422/eventId400
precedence and all prior accepted fixes. No schema, DB role, SQL function,
migration, V025, production adapter/key or direct foreign write is introduced;
V001–V024, PA25/OpenAPI controls and historical PA51 pins remain unchanged.

Validation is limited to read-only source/history inspection, committed-blob
hash and prospective-hunk reconstruction audits, exact document registry/test
identity/count comparisons and `git diff --check`. No build, Java/Python test
suite, compiler probe, database/container, runtime/HTTP, CI or native validation
was run. No staging, commit, push, PR, merge, approval, ready action, reviewer
request or external comment. Only this new evidence and the binding plan are
written; all historical artifacts (including blocked S1 report) remain unchanged.
Stop before plan re-review; implementation remains blocked pending its separate
authorized review/acceptance process.
