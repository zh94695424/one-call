# PA52 accepted-plan fix-3 — exact confirmation customer-filter bypass

Task: `pa52-plan-v2-fix3-gpt-20261221-203337` · Date: 2026-12-21.

**Status: plan amended only; stop before plan re-review.** Accepted blocker
PA52-S1-B2 is addressed at author plan level, not by source implementation or
independent acceptance. No gate transition or runtime validation is claimed.

## 1. Authority, baseline and blocker evidence

- Workspace: `/mnt/c/Users/Administrator/.codex/worktrees/pa52-ivr-activation-confirm-foundation/codex-call`.
- Branch: `codex/pa52-ivr-activation-confirm-foundation`.
- Starting HEAD: `47fe27b16bdcaae7c93906be5db7b79dc5adfd79` (confirmed locally).
- Binding target: `docs/gateflow/pa52-ivr-activation-confirm-foundation-plan-v2.md`.
- Control's accepted B2 intake: `docs/gateflow/project-execution-control.md:537`;
  the next-entry instruction at line543 authorizes exactly this plan fix and
  existing path23, not resumed implementation or a review request.
- Before plan LF SHA256: `25021947f467ff6a20b3bef98781e4730a9d3629c780d02484d4b2af5ce312cb`.
- After plan LF SHA256: `d7fa67879fc2b5a0c1a6cf16140d777893bb8b888140e66045eca0333f4b7a16`.
- Only repository writes are the binding plan and this new evidence. The
  pre-existing untracked zero-byte `.codex` remains untouched and unstaged.

Inspected current plan, prior fix-1/fix-2 evidence and blocked S1 report as
immutable context; the accepted-plan review checkpoints remain historical.
Read the latest independent fix-2 reviews
`docs/reviews/plan-review-20261221-202455.md` and
`docs/reviews/plan-review-20261221-202530.md` for preserved contracts and counts.
The blocked S1 report is not rewritten to describe the resumed read-only B2
attempt: that attempt's accepted evidence is Control's current intake.

Direct source evidence:

| Source | Observed blocker / consequence |
| --- | --- |
| `backend/src/main/java/com/onecall/core/ivr/internal/web/IvrWebConfiguration.java:19` | Global IVR filter is REQUEST+ERROR and `HIGHEST_PRECEDENCE`; it admits verified resolve today and must admit exact confirmation under the existing plan. |
| `backend/src/main/java/com/onecall/core/customer_iam/internal/web/CustomerWebConfiguration.java:63` | Global customer filter is REQUEST-only, `HIGHEST_PRECEDENCE + 1`; it runs after IVR, not instead of it. No registration/order edit is needed. |
| `backend/src/main/java/com/onecall/core/customer_iam/internal/web/CustomerBoundaryFilter.java:48` | Only exact POST resolve has an IVR bypass; current confirmation falls through into customer admission. |
| `backend/src/main/java/com/onecall/core/customer_iam/internal/web/CustomerBoundaryFilter.java:132` | Non-customer confirmation is rejected404 before reaching the controller. Bypassing only the IVR filter cannot repair the real chain. |
| `backend/src/main/java/com/onecall/core/ivr/internal/web/IvrBoundaryFilter.java:33` | Exact method/servlet/raw URI/query gate precedes verification and a private typed request wrapper; retain that authority and add no customer-bearer fallback. |
| `backend/src/test/java/com/onecall/archtests/IvrInboundResolveWebTests.java:19` | Existing helper invokes an isolated IVR filter; do not confuse it with real-chain proof for confirmation. |
| `backend/src/test/java/com/onecall/archtests/container/IvrInboundResolveFixture.java:54` | Existing test-only HTTP application imports production IVR and customer web configurations; proposed PA52 fixture can exercise the same real-chain pattern within its already-listed path. |
| `backend/src/test/java/com/onecall/archtests/architecture/IvrInboundResolveBoundaryTests.java:49` | Customer filter already has a PA51 exact inverse/full-file guard; PA52 must strip its change before that existing inverse. |

Read the relevant customer configuration tests and historical
CustomerCatalogOfferReadAclBoundaryTests, CustomerOutboundCallTaskBoundaryTests,
OperationsCatalogVersionBoundaryTests and OperationsCatalogDraftBoundaryTests
hash consumers. Their historical expectations remain intact through the shared
PA52→PA51 adapter. No further required write path was identified.

## 2. Exact before/after changes

| Plan section | Before | After |
| --- | --- | --- |
| Intro / §3.1 | Prior fix-2 checkpoint; IVR admission contract but global customer gate omitted | Preserve checkpoints; record B2 authority and independent canonical exact confirmation bypass after higher-order IVR trust; existing resolve and other boundaries unchanged |
| §7 / §7.1 |59 =22 existing +21 new production +15 tests/support +1 report |60 =23 existing +21 new production +15 tests/support +1 report; add only CustomerBoundaryFilter as existing item23 |
| §§7.2–7.3 | New/report numbered23–59 | Same exact paths renumber24–60; no new source/test/support/report beyond the one added existing path |
| §8.1 |94 proposed identities; isolated-filter proof insufficient for B2 | Same94 identities; assign production-order real-chain resolve/confirm, no-customer-auth, independent bad-route gate, trust/error and customer/operations/public regressions inside existing methods |
| §9.1 | Existing-file fix-2 had no final inventory growth | Fix-3 also modifies only existing source; all final counts, commands, maps, XML, includes and identities unchanged |
| §9.2 |22 inverses / size59; no PA52 customer-filter hunk |23 inverses / size60, exact prospective block/anchor, full current/predecessor and hunk hashes; reverse PA52 before untouched PA51 inverse |
| §9.2 consumers | Model-specific extra finite inverse | Model plus customer-filter inverses in central adapter; existing downstream consumers need no write or historical repin; retain all prior model tamper cases |
| §9.3 |24 LF/blob witnesses =22 changed-existing +2 controls |25 =23 changed-existing +2 controls recomputed at current HEAD; all24 prior hashes unchanged |
| §10 / completion | exact59-path future S1 check; original planner-only completion text | exact60-path S1 check; only amended plan plus this new fix-3 evidence written now; all implementation commands remain future obligations |

No broad `/api/v1/ivr/**` exemption, IVR-internal dependency, request-attribute
trust flag, customer bearer substitution, registration-order change, or removed/
weakened boundary is authorized. The new block only classifies an exact canonical
REQUEST/POST route with null query. Reporting UTF-8 decoding and canonical
re-encoding cover both context segments and callId; decoded servlet path must
agree with raw URI. It neither authenticates nor reads the body. IVR trust still
must pass first in the actual registered chain; the controller's typed wrapper
remains required. Existing resolve bypass bytes and all following branches are
unchanged. Parsing catches do not catch downstream controller exceptions.

## 3. Exact prospective insertion and chained inverse

The following is **planned, not applied** to production source. The complete
current hunk is the added block plus unchanged `String operationsPath` anchor
and its LF; predecessor hunk is only the exact anchor line with eight leading
spaces and LF. Store one literal Base64 pair and require exactly one match.
There are no import/helper/constructor/other-byte changes.

```diff
--- a/backend/src/main/java/com/onecall/core/customer_iam/internal/web/CustomerBoundaryFilter.java
+++ b/backend/src/main/java/com/onecall/core/customer_iam/internal/web/CustomerBoundaryFilter.java
@@ -54 +54,54 @@
+        if (request.getDispatcherType() == jakarta.servlet.DispatcherType.REQUEST
+                && "POST".equals(request.getMethod()) && request.getQueryString() == null) {
+            String contextPath = request.getContextPath();
+            String requestUri = request.getRequestURI();
+            String prefix = "/api/v1/ivr/calls/";
+            String suffix = "/activation-confirmations";
+            String segmentPattern = "(?:[A-Za-z0-9._~-]|%[0-9A-F]{2})+";
+            if (contextPath != null && contextPath.matches("(?:/" + segmentPattern + ")*")
+                    && requestUri != null && requestUri.startsWith(contextPath + prefix)
+                    && requestUri.endsWith(suffix)
+                    && requestUri.length() > contextPath.length() + prefix.length() + suffix.length()) {
+                String rawCallId = requestUri.substring(contextPath.length() + prefix.length(),
+                        requestUri.length() - suffix.length());
+                if (rawCallId.matches(segmentPattern)) {
+                    boolean canonicalRoute = false;
+                    try {
+                        boolean canonical = true;
+                        String callId = null;
+                        for (String rawSegment : (contextPath + "/" + rawCallId).substring(1).split("/", -1)) {
+                            var bytes = new ByteArrayOutputStream();
+                            for (int offset = 0; offset < rawSegment.length(); offset++) {
+                                if (rawSegment.charAt(offset) == '%') {
+                                    bytes.write(Integer.parseInt(rawSegment.substring(offset + 1, offset + 3), 16));
+                                    offset += 2;
+                                } else {
+                                    bytes.write(rawSegment.charAt(offset));
+                                }
+                            }
+                            String decoded = StandardCharsets.UTF_8.newDecoder()
+                                    .onMalformedInput(java.nio.charset.CodingErrorAction.REPORT)
+                                    .onUnmappableCharacter(java.nio.charset.CodingErrorAction.REPORT)
+                                    .decode(java.nio.ByteBuffer.wrap(bytes.toByteArray())).toString();
+                            String encoded = java.net.URLEncoder.encode(decoded, StandardCharsets.UTF_8)
+                                    .replace("+", "%20").replace("*", "%2A").replace("%7E", "~");
+                            if (!encoded.equals(rawSegment) || decoded.isBlank() || decoded.indexOf('\0') >= 0
+                                    || decoded.indexOf('/') >= 0 || decoded.indexOf('\\') >= 0
+                                    || decoded.indexOf(';') >= 0 || decoded.equals(".") || decoded.equals("..")) {
+                                canonical = false;
+                                break;
+                            }
+                            callId = decoded;
+                        }
+                        canonicalRoute = canonical && callId != null && callId.codePointCount(0, callId.length()) <= 128
+                                && (prefix + callId + suffix).equals(request.getServletPath());
+                    } catch (java.nio.charset.CharacterCodingException | IllegalArgumentException invalidRoute) {
+                    }
+                    if (canonicalRoute) {
+                        chain.doFilter(incoming, outgoing);
+                        return;
+                    }
+                }
+            }
+        }
         String operationsPath = request.getServletPath();
```

| Guard / stage | LF SHA256 |
| --- | --- |
| Prospective complete PA52 current file | `5f660b7bec81f1e10b14f8561d1bb4fe9ce4427afefcf812c8dec00120cd73f4` |
| PA52 predecessor = untouched PA51 current complete file | `665e76e3c6d33f02147e241dd2aed1c767aab3f7a8846cf8b2ec316030cd9ec7` |
| Current hunk (block + anchor + LF) | `629dbd504f2a862124f39b2a7685979db875d99a53b9d51185c722807f712ab4` |
| Predecessor hunk (anchor + LF) | `8373bc080da71dc87e9f58766e14ccb0c7ce6994802a3ca3b278d031a7e64a7b` |
| Historical PA51 predecessor complete file | `2d3fa8a09fd7b3547ba60c3fe2323911ed28cd271625f0a110c7df2c1e3ed9b0` |

Read-only reconstruction verified: insert the exact block once into current
committed source, hash the full prospective LF file, replace that exact current
hunk once by the anchor, and recover the starting blob byte-for-byte. Decode
and apply the **existing unchanged** PA51 Base64 hunk pair next and recover its
independently pinned pre-PA51 hash. PA51's current/predecessor hashes, hunk pair,
ALLOWLIST114, NEW_MAIN27, INVERSES6 and manifests/identities are not overwritten.
These are byte-reconstruction audits, not executed Java or authentication proof.

Implementation boundary obligations under the existing two inverse/manifest
test identities: positive exact LF/CRLF current and predecessor forms, two-stage
composition, and negative missing/duplicate/renamed entry/path, unlisted path,
altered/removed/duplicated bypass or anchor, weakened canonical route/query/
method/context checks, broad prefix exemption, altered resolve/other branch,
changed hunk/hash, surplus prefix/suffix, wrong PA51-first order, old58/59-path
allowlist or22-inverse registry. Unknown/partial/third-state bytes fail. Existing
model-purpose/default/constructor and all earlier tamper cases stay required.
No historical repinning or blanket path/hash exemption substitutes for reversal.

## 4. Recomputed25-witness table

All25 entries were recomputed from `git show 47fe27b16bdcaae7c93906be5db7b79dc5adfd79:<path>`.
Convention is SHA256 of committed bytes after CRLF→LF replacement only, never
raw checkout hashes or Git object IDs. All25 committed blobs have zero CR and
are byte-identical to original plan-start
`64fa3ede1764bc98c9d71554da673c1153bea1e6`; all24 published fix-2 values match.
The sole new witness is CustomerBoundaryFilter, whose PA52 predecessor is the
already-PA51-modified current file. The last two rows remain read-only controls.

| Exact path | Starting LF/blob SHA256 |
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
| `api/openapi/onecall-v1.openapi.yaml` | `3bf14789e725f4be18014d805c69d0cb808f47bda4c6b1db8c80068d63e04c0f` |
| `backend/ops/postgresql/pa25-runtime-identities.sql` | `e4250b368b4e25b8bebe03f632c4ad96d5232a96623a7c93fd50060263f9b7d2` |

## 5. Consumer closure and unchanged inventories

- Exact60 numbered paths are unique:23 existing +21 new production Java +15 new
  tests/support +1 report. The sole new existing path is CustomerBoundaryFilter.
  S1's existing report path is unchanged; it remains immutable in this plan fix.
- New IvrActivationConfirmBoundaryTests owns all23 inverses and size60. Existing
  IvrInboundResolveBoundaryTests calls the central prePa52Source before its
  existing PA51 inverse and manifests. CustomerCatalogOfferReadAclBoundaryTests
  and the read-only outbound/catalog consumers inherit this exact composition.
- ModuleBoundaryTests retains14 modules/19 discovered unique edges and only the
  already-planned three named-interface refinements. The independent route
  predicate introduces no IVR/customer module dependency or extra interface.
- Workflow/CI helpers/POM/README retain177/1532 unit,69/984 IT and current inventory;
  existing91 Python identities, four Failsafe additions, three changing runtime
  decoded-body hashes and §10 future commands remain unchanged. Runbook/docs14
  gain no extra fix-3 obligation; migrations/resources/OpenAPI/docs16 unchanged.
- Existing proposed web methods and two existing proposed IvrActivationConfirmIT
  methods carry the §8.1 real-chain assertions. Direct customer path-gate probes
  additionally prove invalid routes do not bypass independently; no new method,
  class, support fixture or out-of-scope test/configuration edit is implied.

Final planned totals remain production Java440/main files467/resources27/
migrations24; test Java306; unit177 classes/1532 methods; IT69/984; aggregate246/
2516; annotation lines2517. New slice remains unit9/54 +IT4/40 =13 classes and
**94 exact method identities**, identical to accepted fix-2. No new POM include,
resource, migration, production method/helper or Java file is added by fix-3.

Preserved: fix-1 LF/blob convention; exact nine-key confirmation Outbox payload
including authorizedRecordingSeconds/authorizationExpiresAt but no decidedAt;
ACTIVATION_CONFIRMATION result type; structural422/eventId400 exception and
schema-valid consent-required behavior; selector reuse; fix-2 purpose-aware
Decision/legacy constructor/DTO/codec isolation and exact inverse. Exact-four
existing roles, same-connection owner seams, transaction/locks, replay-before-
effects, savepoint/expected-denial retention, whole rollback, uncertain commit,
concurrency, role/restoration failure, redaction and residual ownership stay
binding. No schema/role/function/migration, V025, provider implementation, key,
foreign write, extra operation or goal expansion is introduced.

## 6. Honest plan-only validation and stop

Validation performed: read-only source/Control/history inspection; recomputation
of25 committed LF/blob witnesses; prospective full-file/hunk and existing PA51
inverse byte reconstruction; document registry/94-identity/inventory/preserved-
section comparisons and whitespace/scope checks. The first audit launcher used
unavailable `python` (exit127), then reran successfully with `python3`. An initial
generated patch used unsupported numbered hunk headers and failed without
repository writes; the patch was retried with supported headers. These are
documentation/hash operations, not product tests or builds. Disposable `/tmp` notes
are not repository outputs. No Java compiler, build, tests (Java/Python), native
verification, database/container, runtime/HTTP, CI or packaged validation ran.
Required real-chain assertions and tamper probes remain S1 obligations, not
planner pass claims. No source/test/POM/resource/migration, docs14, OpenAPI,
README/runbook/CI, Control/review or prior evidence file is changed.

Recorded audit outcomes: the documentation/byte audit exits0; tracked
`git diff --check` exits0; index-only `git diff --cached --quiet` exits0.
The new-file `git diff --no-index --check /dev/null <fix-3-evidence>` comparison
exits1 for the differing added file with no whitespace diagnostics; this is not
reported as a test failure or a zero-exit command. Scope enumeration shows only
the tracked plan modification, new untracked fix-3 evidence and pre-existing
untracked `.codex`. Git's configured LF→CRLF checkout warnings did not change
historical files; committed LF/blob witnesses, not checkout hashes, are used.

No subagents, staging, commit, push, PR, merge, approval, ready action, reviewer
request, external comment or gate transition. Stop here before plan re-review;
resumed implementation requires its separate authorized acceptance process.
