# PA58 S1 bounded code-review fix 1

## Authority and disposition

- Task: `pa58-code-fix1-gpt-20261231-01`; sole bounded code-fix author, 2026-12-31.
- Entry/current HEAD: `86b159e7dd630aaf365b4f8941cc7e8c55d46621`, branch `codex/pa58-ivr-call-event-ingestion-foundation`.
- Authority: latest **PA58 S1 code review split - bounded code fix 1 required** in `project-execution-control.md`; accepted plan, plan-fix, independent plan re-reviews, implementation report, and both code reviews (`code-review-20261231-114606.md`, `code-review-20261231-123747.md`). Reviewer A's accepted F1/F2/F3 govern despite Reviewer B's no-finding conclusion.
- This is an author fix/evidence report, not independent review, acceptance, approval, readiness, or permission to merge. Next gate is Controller validation followed by fresh independent A/B code re-review. The single acceptance clean full is deliberately not run.
- Exactly 15 existing implementation paths changed within the accepted 55-path allowlist, plus this new report. No implementation report, plan, review, Control, migration, OpenAPI, dependency, role/pool/module scope, or `.codex` edit. No staging, commit, branch creation/deletion, push, PR, external comment, or reviewer request.

## Finding closures

### PA58-CR-F1 — answered callee required for every bridge

`IvrCallEventSemantics.terminalBundle` no longer treats an absent leg as optional when the effective bridge is non-null. Both terminal event types pass through this rule. Together with the existing merge, identity, answer/bridge chronology and end-reason checks, both effective caller and callee must be present and answered no later than the bridge. Stored answers remain usable; omitted, unanswered, late-answer and contradictory callee facts fail without a mutation proposal. No task completion or owner settlement/release is reached for the impossible bridged proposal.

- `IvrCallEventSemanticsTests.validatesCompleteTerminalBundles`: both terminal types; absent/unanswered/late/contradictory callee negatives; valid supplied and stored answers.
- `IvrCallEventIT.terminalBundleCreatesMissingLegsAndMapsNineReasons`: real PostgreSQL task/reservation fixtures for both terminal types; missing/unanswered/late callee produces `QUARANTINED/CONTRADICTORY_FACT`, identical business state, zero usage and unchanged Outbox; subsequent valid terminal answers both legs, completes the task and settles the reservation. Existing nine-reason matrix retained.
- Existing terminal/UNKNOWN, rollback and concurrency proofs retained. The correction does not reconstruct a missing answer or relax chronology.

### PA58-CR-F2 — substantive behavior within the frozen identities

All 104 identities are retained: exactly eight unit classes with eight methods and four native classes with ten methods. No test method is added, removed, renamed or disabled. Existing assertions are retained; executable assertions supplement source-level architectural guards rather than replacing behavior with substrings.

| Plan obligation | Executable closure in existing methods |
| --- | --- |
| Repository SQL, binding, rows and witness | `JooqIvrCallEventRepositoryTests` now executes the production jOOQ repository through JDBC `MockConnection`: global lookup/bindings, task lock, null indexed sequence with original source retained, leg/call/task updates, receipt finalization and 0/2 affected-row rejection, wrong witness/read-only checks. |
| Actual savepoint/order and named races | Repository savepoint method executes the service and verifies create/insert/rollback/release order. Service tests use PostgreSQL structured exception metadata for each accepted constraint, exactly two failed attempts, two seals only for two genuinely fresh attempts, no third attempt, no business apply, and winner-on-recheck without another seal. Native rollback tests exercise the real named race and a real nonaccepted primary-key 23505, with exactly one attempt for the latter. |
| Read-only lost acknowledgement | Service test commits a finalized winner then throws the simulated lost acknowledgement: recovery uses the read-only template, `begin(true)`, same receipt, one insert/seal, both role restores. Native test loses acknowledgement after real commit and proves one durable receipt and one seal. |
| Owner absorption and unique fact | Settlement tests execute production owner SQL for same-authority RELEASED/SETTLED absorption, correct unique fact, missing/wrong-domain/wrong-event/wrong-units corruption, foreign authority rejection, one balance update and exact unit bindings, row-count and balance corruption. Native positive settlement also repeats owner settlement without a second publication. |
| Role/savepoint/checkout restoration | Native least-privilege test changes to the owner role, generates a real permission error, rolls back to the savepoint, proves `ivr_role` and repository access, then checks clean checkout. Existing wrong manager/isolation/witness, owner failure and connection-restoration proofs remain. |
| Safe receipt, audit, Outbox and errors | Repository tests execute all outcome publication branches and inspect payloads/bindings. Native matrix exercises APPLIED/IGNORED/QUARANTINED plus terminal owner publication; checks exact event and owner Outbox/audit counts and scans stored public projections for private markers. Codec context/buffer tests and web frozen-problem/redaction tests remain execution-based. |
| Status/error/validation precedence | Web tests exercise exact 400/422 precedence for unsupported event types versus bad IDs/payloads, scalar/missing/blank/oversized IDs, malformed/duplicate envelopes, invalid UTC/precision/payload times, seven typed-proof binding mismatches, and malformed verified call IDs. Service tests prove global identity conflict before unknown-parent lookup and all three replay statuses before cipher/owner work. |
| Plan §9.2.1 replay/time/UNKNOWN matrices | Native replay uses equivalent normalized UTC spellings, microsecond round-trip and one-microsecond conflict; all three outcomes replay with unavailable/throwing cipher and no changes. Fresh UNKNOWN before expiry retains HELD; expiry seeds once; later UNKNOWN/heartbeat cannot reschedule RECONCILING. Existing stored-leg UNKNOWN reconciliation, active caller, excess-duration, no-line proof, Outbox and concurrency matrices remain. |
| Configuration and firewall | Zero/two cipher cardinality now executes configuration with valid templates and verifies no data-source access. Both exact packaged interface firewalls run against final class bytes. |

The complete focused suite, helper suite, sentinel and final native selections are recorded below. Neither a method count alone nor old XML is used as evidence of the strengthened behavior.

### PA58-CR-F3 — closed replay receipt shapes

`IvrCallEventCodec.verify` checks allowed pairs, not merely two independent registries:

- APPLIED permits only null reason.
- IGNORED permits null, `ALREADY_TERMINAL`, or `HEARTBEAT_IGNORED`.
- QUARANTINED requires one of the remaining frozen processing reasons.
- `SEQUENCE_CONFLICT` therefore requires QUARANTINED, a null indexed sequence, and a non-null original sequence in authenticated/recomputed source. Other reasons require stored and original sequence equality.

`rejectsCorruptOrIncompleteStoredRows` and `preservesOriginalConflictingSequence` cover the closed status/reason cross-product and corrupt conflict shapes. Corrupt replay fails closed with `SERVICE_UNAVAILABLE` rather than exposing an authoritative impossible receipt. Fingerprint/source/context validation is retained.

### Additional accepted corrections

- RFC3339 `-00:00` is rejected rather than normalized to UTC. `Z` and `+00:00`, including trailing-zero precision, retain their accepted behavior; nonzero submicrosecond loss remains invalid.
- Null/blank verified `callId` is checked inside the malformed-provider boundary and maps to 503, not forbidden-parent 403. Unit and filter-chain web assertions cover both.
- Both workflow event-provider negative loops use seam-specific `AlternateVerifier`/`FixtureVerifier` and `AlternateCipher`/`FixtureCipher`, including the corresponding unavailable-prefixed alternate name. Interface scanning and positive unavailable providers remain. Helper expected body hash and reversible predecessor spans are updated; no predecessor before-hash is changed.

## Toolchain and exact validation commands

All Maven commands use:

```sh
export JAVA_HOME=/opt/jdk21
export PATH=/opt/jdk21/bin:/opt/maven-3.9.9/bin:$PATH
```

`./backend/mvnw -v` confirms Apache Maven 3.9.9 and Temurin 21.0.13. XML JVM properties also identify 21.0.13. Local Docker Engine is 29.1.3; real `postgres:16` resolves to image/repository digest `sha256:3950ad7c3148ca2175ef1b6c36c9efbf78957ae8fbe8b3a5d7c35af50500382f`. Native logs report PostgreSQL 16.16 / `server_version_num=160016`. No H2, SQLite or skip-on-missing-Docker substitution.

```sh
python3 -B -m unittest discover -s .github/scripts -p test_ci_validation.py
(cd backend && ./mvnw -B -ntp '-Dtest=IvrCallEvent*Tests,JooqIvrCallEventRepositoryTests,IvrCallUsageSettlementTests,IvrInboundResolveWebTests,IvrActivationConfirm*Tests,IvrDirectAuthorization*Tests,IvrCallUsageReservationTests,CustomerApiBoundaryTests,*BoundaryTests' test)
(cd backend && ./mvnw -B -ntp -Pcontainer-smoke '-Dtest=__PA58_NATIVE_ONLY__' -Dsurefire.failIfNoSpecifiedTests=false '-Dit.test=IvrCallEventRoleLeastPrivilegeIT#exactExistingFourRoleLoginPasses' verify)
(cd backend && ./mvnw -B -ntp -Pcontainer-smoke '-Dtest=__PA58_NATIVE_ONLY__' -Dsurefire.failIfNoSpecifiedTests=false '-Dit.test=IvrCallEventIT,IvrCallEventConcurrencyIT,IvrCallEventRollbackIT,IvrCallEventRoleLeastPrivilegeIT' verify)
(cd backend && ./mvnw -B -ntp -Pcontainer-smoke '-Dtest=__PA58_NATIVE_ONLY__' -Dsurefire.failIfNoSpecifiedTests=false '-Dit.test=IvrInboundResolveIT,IvrInboundResolveConcurrencyIT,IvrInboundResolveRollbackIT,IvrActivationConfirmIT,IvrActivationConfirmConcurrencyIT,IvrActivationConfirmRollbackIT,IvrActivationConfirmRoleLeastPrivilegeIT,IvrDirectAuthorizationIT,IvrDirectAuthorizationConcurrencyIT,IvrDirectAuthorizationRollbackIT,IvrDirectAuthorizationRoleLeastPrivilegeIT,CustomerOutboundCallTasksIT,CustomerOutboundCallTaskConcurrencyIT,CustomerOutboundCallTaskCancellationIT,IvrCallerlessRejectedCallSchemaIT,ProductionDatabaseIdentityProvisioningIT' verify)
```

The outer native runners set `START_NS=$(date +%s%N)`, print `date -Ins` before/after, record `COMMAND_EXIT`, and use Bash `set -o pipefail` with `tee`. Fresh XML is selected by original mtime after that start, parsed for requested class/method identities and zero failures/errors/skips, then copied byte-identically into `/tmp/pa58-fix1-evidence/`. XML manifests sort `filename + " " + SHA256(raw bytes) + LF`. Copy mtimes are not used to assert freshness.

Exact decoded packaging commands, not shell approximations, run with the same toolchain:

```python
import sys, subprocess, hashlib
sys.path.insert(0, '.github/scripts')
from test_ci_validation import WorkflowContractTests
case = WorkflowContractTests(); case.setUp()
try:
    for index in (4, 5):
        body = case.decoded_runs('full-runtime')[index]
        print(index, hashlib.sha256(body.encode()).hexdigest(), flush=True)
        subprocess.run(['bash', '-e', '-o', 'pipefail', '-c', body],
                       cwd='backend', check=True)
finally:
    case.tearDown()
```

This executes the packaged route probes and full dependency/class-interface firewalls, including the original `jar tf` and runtime `dependency:list` invocation. Route body SHA256 is `e6b19c8b614582211774de2d663cfea42f4af72f9d4be426ef9e87ef799c4a88`; firewall body SHA256 is `4458833a9ed51fb13c1b636ca1ce6d7def0daa510c7210f1f64ce87d3243ef9a`. Both exit 0; packaging log is `/tmp/pa58-fix1-packaging.log`, SHA256 `923fe090e8180ca1e7a46ea4b535c17800e6f738dbb0efdd503dad1a3d5132e9` (12:53:04.343810933–12:53:30.132062745 +08:00).

## Final evidence

| Selection | Result | Log and SHA256 |
| --- | --- | --- |
| Helpers | 92 tests, exit 0 | `/tmp/pa58-fix1-helpers-final.log`; `36389c3670c7946d8780aca4947d48f41761146477948575d59420c7840c7982` |
| Focused unit/web/architecture/adjacent | 52 classes / 358 tests, zero failures/errors/skips, exit 0; 12:47:47.437390040–12:50:21.886039030 +08:00 | `/tmp/pa58-fix1-focused-final.log`; `a16935f91ccc3bf1c1e3bcf059d5f07b4cfb32a39a26214382b0c8cb91815ce0` |
| Native-only sentinel | Exactly the requested single PostgreSQL method, zero fresh Surefire cases, exit 0; start ns 1798692622402746955, end 12:52:08.647259496 +08:00 | `/tmp/pa58-fix1-sentinel.log`; `a8e3eaf4ee76c89550c8030c3cf3d663ef05f77170971e13a636829d479be5b6` |
| PA58 native | Four classes / 40 tests, zero failures/errors/skips and zero fresh Surefire cases, exit 0; 12:52:15.618730391–13:03:23.921189264 +08:00; start ns 1798692735617736906 | `/tmp/pa58-fix1-pa58.log`; `e2eee2b3c973ab211963beae303fd19c8687d87f407664b4b9a8e9f71ba9974e` |
| Adjacent native | 16 classes / 176 tests, zero failures/errors/skips and zero fresh Surefire cases, exit 0; 13:03:26.844874522–14:04:59.966241318 +08:00; start ns 1798693406843824775 | `/tmp/pa58-fix1-adjacent.log`; `92944583d5311e491558e2ef050e32897277b5966c44356f76e520d8ea333f38` |

Focused XML manifest: `f8bbf5834a17887d142ef51e534c99f242cc84208f1cc9ea3fdc1a8e8f931e4d`. `/tmp/pa58-fix1-unit-proof-final.log` records each raw XML SHA256, original nanosecond mtime, method count and fresh-run bounds; all 52 files are preserved under `/tmp/pa58-fix1-evidence/focused/`.

The focused proof log SHA256 is `b09a0719552b38a4815bb1749df2a51dc044e65005ddd3a897c5738ab3c73c42`. Preserved sentinel XML `TEST-com.onecall.archtests.container.IvrCallEventRoleLeastPrivilegeIT.xml` SHA256 is `8e60999b7fa3345980d9649070802798258b0c159ca568a9f425a5f9ce1e0437`.

PA58 XML manifest: `dfeb8086345120a6c2976b61acb3917f6ae70a2c0a28166ddcfcb326c206baa8`. Proof log `/tmp/pa58-fix1-pa58-proof.log`, SHA256 `86fb85aaa7afbe48237e48a88d6592a03eb48eb4dd703ce95b11deb63cb5b083`, records original nanosecond mtimes, exact source method equality and JDK version. All four original XML files are preserved in `/tmp/pa58-fix1-evidence/pa58/`:

```text
TEST-com.onecall.archtests.container.IvrCallEventConcurrencyIT.xml fef93e57f0478fc7118f9ddb4ec4723e96bb37ecabd5b92c9b16c9e08fd244fb
TEST-com.onecall.archtests.container.IvrCallEventIT.xml c317df2546076cdb5ee36ccff8aeda160d1e0469befc8f8e3effef905ea27f48
TEST-com.onecall.archtests.container.IvrCallEventRoleLeastPrivilegeIT.xml cbd7ee70e5018265cf5eee19ec2f049be1f86c7dd53a7750223ae93b91ba7ff8
TEST-com.onecall.archtests.container.IvrCallEventRollbackIT.xml 25ad51aceea1a513d460d4df4478628fd7ce34388c6a1bccae1fe8238f0e1b62
```

Packaged JAR SHA256: `a4a714d3e5c8ba1a26b0bb0ccc1e5140b5cac9cd257166fef4110e2a63769936`. All 1132 packaged class/resource entries equal `target/classes` byte-for-byte; sorted entry-relative path/raw-hash manifest: `37912b06ed5763b064b2100be4a2bd847a994d762e5f9eb3c69db1b45f4e2233`. Runtime dependency-list SHA256 remains `6d70932bc90e62d8fbd7163d4e94c0c6e89db0ed1123f6ab9711c2fd803628fd`. `/tmp/pa58-fix1-jar-proof.log` SHA256: `4d31b370582bf552aebdd37500622c8dc3c2036c3333d0f839410ac957d51f30`; exit 0. Repackaging without source changes does not change this class/resource identity.

Adjacent XML manifest: `7f4a8b368437a97159c8ef20d5eafc0635d9f351d6f02bb2b7b4fb6fafc14b0d`. Proof log `/tmp/pa58-fix1-adjacent-proof.log`, SHA256 `65fff54a7a3f87af9c0f39f5209f2df7fe251a1c0d397f92d92b4b9c6cf280db`, exits 0 after checking freshness, exact source method identities, JDK 21.0.13, all result counters, and absence of fresh Surefire XML. Original XML bytes and nanosecond mtimes are preserved under `/tmp/pa58-fix1-evidence/adjacent/`:

```text
TEST-com.onecall.archtests.container.CustomerOutboundCallTaskCancellationIT.xml d0ac675bcb32eb7f31702a4bc63b81bdd4f5f4b3771bb8f9b32cbfb459b8674e
TEST-com.onecall.archtests.container.CustomerOutboundCallTaskConcurrencyIT.xml 8e14bbbf8c66aee8f79c6584d020c87877387339875b00d99389b197551a23dd
TEST-com.onecall.archtests.container.CustomerOutboundCallTasksIT.xml 708ceff0f2f0499c749c4ed60c0b695f4bf5374091591ae0bbd04cac089f9597
TEST-com.onecall.archtests.container.IvrActivationConfirmConcurrencyIT.xml 250ce7af51f1e243fb9d94d9aca6f2cdc756a199c756489172fdcf3a3ddab2a7
TEST-com.onecall.archtests.container.IvrActivationConfirmIT.xml 06f0e7e4fc0de751b5207da1b31ba82327c6212d9bed162507ebad61e9825adc
TEST-com.onecall.archtests.container.IvrActivationConfirmRoleLeastPrivilegeIT.xml 3e0612a3ccc566875fc576072bfb0463666aa43014dc302b8330cc328c158bd1
TEST-com.onecall.archtests.container.IvrActivationConfirmRollbackIT.xml 642ff31eb5f021bbe224202a0a95b490ffeb0e11e457a32cb5fe0bb85ea1c85d
TEST-com.onecall.archtests.container.IvrCallerlessRejectedCallSchemaIT.xml 4d68174b000650014e7354dff4e2d5f5483bfd562a828ae2af6e6a1bd61ff977
TEST-com.onecall.archtests.container.IvrDirectAuthorizationConcurrencyIT.xml 699217163f267f2becc8cd0688144c1187ee40f7a264b09f3305ae6441f7cd01
TEST-com.onecall.archtests.container.IvrDirectAuthorizationIT.xml 23862e26e5be5904f393869e2f9b97f4696d761701227d104092a7b7be2ff1a8
TEST-com.onecall.archtests.container.IvrDirectAuthorizationRoleLeastPrivilegeIT.xml 4ec1e40258f8a8926241369d79a4c4f4e285a08c9e17065c0934db7dd05aa19e
TEST-com.onecall.archtests.container.IvrDirectAuthorizationRollbackIT.xml 04003eb157d7b9778cbb4dab2ee2dff9d57e3b64b7d577c553f5898005ea3410
TEST-com.onecall.archtests.container.IvrInboundResolveConcurrencyIT.xml 68a770117ef10ec4ae2f8009028c497fbbc9d3d3cdac88992f45758e5ee80c3e
TEST-com.onecall.archtests.container.IvrInboundResolveIT.xml 8d2133f5d6af3dfc0d37fa897ef4e9db839043dbb9a3f574b6085eea72852867
TEST-com.onecall.archtests.container.IvrInboundResolveRollbackIT.xml 4c2e697ec418f12ecc69611b98da9fa6a9c5938664dbc8ed87138cd8661a6c96
TEST-com.onecall.archtests.container.ProductionDatabaseIdentityProvisioningIT.xml 4fba830ac8b9db84e632e633c3f6dd1034e2bdee2232f44bd32c4783cced532c
```

After the last native packaging invocation, the read-only JAR/ZIP comparison again confirms the identical whole-JAR hash and all 1132 class/resource bytes and manifest above. `/tmp/pa58-fix1-handoff-jar.log` SHA256 is `a74a4cce73d0fb964593b3f3d723772c3b5316a3180dec420cca818c2c08da02`; exit 0. Thus the already-passed exact packaged workflow probes apply to the unchanged final artifact; they are not rerun unnecessarily.

## Scope and hash algorithms

- Full 55-path raw manifest: `b1e821facdd1f54dc7769b934509f0fb7aabae82b768ad7d3c1982726f2f9e20`.
- Full 55-path LF-canonical manifest: `851cdda7860723df22d8da0e45b64dbf7623002e63d6db7a1e3b23720e20fc5e`.
- Main tree, 490 files: `487c24c6fea5d5cf4c21daeecc732bd0448b5a565d1f6fe6cc2cad8e96a3adae`.
- Test tree, 332 files (331 Java + one resource): `d331b2f6d7098fca7480d4d6a12d06a77ad58d8111a299c47c9db3b73a9a3f4b`.
- Frozen 26 raw files: sorted manifest `f66c0d6a3aea3f108f023a1c81828d8959461adef259483c39c152295d57add3`; original registry-order manifest remains `67e102d5dd76e144a423891e66926a73bc2f1218e6017919680099b89a455450`. Every raw file is checked against the untouched implementation report, not merely the aggregate.
- Frozen 104 method identities: `ff95c911d7489731c47dcb2c5e7ad55038ffd0e1eda37ed24a932e0d76da86e5`; SHA256 of sorted `repository-relative-path#method + LF`. Per-class names and order compare equal to entry HEAD. Source totals remain 192/1652 unit and 77/1064 native, 269/2716 combined; annotation-token count is distinct from executable-method count.
- All 29 predecessor chains reverse uniquely with every intermediate SHA256 checked and immutable before-hashes equal to entry HEAD. New workflow/helper spans extend the chains rather than accepting a new predecessor baseline.

Manifest algorithm: SHA256 over UTF-8, lexicographically sorted `repository-relative-path + " " + SHA256(raw file bytes) + LF`; canonical manifests first replace CRLF by LF within each file. No normalization is applied to raw/frozen manifests. `/tmp/pa58-fix1-scope-final.log` contains all 55 individual hashes and the independently checked inventories/inverses, SHA256 `c1662ef78effb28afe6fcc99096910a198a503559899e6949c81f709aa39a18f`.

Final raw source hashes for the 15 changed implementation paths (all other accepted-path hashes remain in the full manifest):

```text
.github/scripts/test_ci_validation.py 8c635786f42ffe64d7831d8e6561259dd4b47a9ec34f178b9711278550a40df6
.github/workflows/ci.yml f5579e2a6ecb4912184d8194363941661404837691f12287f51b0fd320fd8120
backend/src/main/java/com/onecall/core/ivr/internal/callevent/IvrCallEventCodec.java dc5ef217f8e133974448c703d3f6f97a1e85f84b0b45cfba085786240be604ff
backend/src/main/java/com/onecall/core/ivr/internal/callevent/IvrCallEventSemantics.java 04dea4f7e9993a959dadd6bb062265f25aaaec660d91deb852aea4c1250806c7
backend/src/test/java/com/onecall/archtests/IvrCallEventConfigurationTests.java 04c2695620726746bd4e4a6dedd95d3dbb5b50a15dc2b0beae08b166469369f1
backend/src/test/java/com/onecall/archtests/IvrCallEventWebTests.java 0912be92ba1477e7353d1f885424f4bfd3c71616945a2941a16431e4799c48a0
backend/src/test/java/com/onecall/archtests/architecture/IvrCallEventBoundaryTests.java 5df4e8d6f99e403cee2f79fcdbca2703941379303019f09f510a17cae9e477aa
backend/src/test/java/com/onecall/archtests/container/IvrCallEventIT.java 389628f4e985bcefe7e4aabbfb74bc25938a21540854e6102a35f73300f549e5
backend/src/test/java/com/onecall/archtests/container/IvrCallEventRoleLeastPrivilegeIT.java 84e3d8506e0af6f783df397d635b658213c5c78e824c5ef213441144ced7fe8d
backend/src/test/java/com/onecall/archtests/container/IvrCallEventRollbackIT.java 508578b9b4b0e31913b419ead1f6d584ca74344505b7a6234e5ceeb078abb08a
backend/src/test/java/com/onecall/core/entitlement_metering/internal/ivrreservation/IvrCallUsageSettlementTests.java 21ab067aa7cc16afaa925339564ae220580fc1ecd4a66ce274878433184e618b
backend/src/test/java/com/onecall/core/ivr/internal/callevent/IvrCallEventCodecTests.java 021a3d3bfdea21f38d4bdb35d53e7dfab0bf0a358c1fa707292e2c0ec158d721
backend/src/test/java/com/onecall/core/ivr/internal/callevent/IvrCallEventSemanticsTests.java b3dec011df21c3ea27e1d6228454aa81b361d42ab131aef2eb5f03d35707e5b4
backend/src/test/java/com/onecall/core/ivr/internal/callevent/IvrCallEventServiceTests.java 4e900d616e9d11735428a37afa1bace54e2824ed4c9e88383a02c6555012fb83
backend/src/test/java/com/onecall/core/ivr/internal/callevent/JooqIvrCallEventRepositoryTests.java dfa08d20f57bf45362656c5dbe86f22479ab10222825edfaa822dcbce96d57ae
```

## Diagnostic failures and reuse boundaries

- Initial focused compilation found ambiguous wildcard imports for jOOQ/JDK `Files`/`Path`; explicit imports corrected this. The next attempt exposed a wrong bind index in the new test and an unextended workflow inverse. Both were corrected.
- A subsequent broad focused run used an already-compiled inverse while a helper-hash source edit was being finished, yielding four predecessor guard failures; the final rebuilt 358-test run passes. An earlier helper run pinned the old firewall hash; final helper run is 92/92.
- Evidence-reader diagnostics were not test passes: nanosecond ISO parsing initially needed microsecond truncation for Python parsing only; original nanosecond XML mtimes are retained. Scope-reader diagnostics initially included generated Python cache files, a terminal inverse-span parser delimiter, and a literal `@Test` token in the method count; the final reader removes only its own generated caches, compares actual method declarations, and validates every chain span. `.codex` is pre-existing and untouched.
- A read-only inverse-diff computation was stopped before patching and replaced with a bounded prefix/suffix calculation. No unsupported file-writing technique was used: repository edits use the installed `apply_patch` helper because no dedicated tool is available, as expressly authorized.
- Final focused evidence predates only the last native-only test assertions, not a production/focused-source change. Sentinel recompiles the final native sources; the PA58 selection executes those final assertions. Unchanged focused evidence is not needlessly repeated or misrepresented as a complete acceptance run.
- No `clean verify`, full acceptance unit/XML checker, hosted CI, production/provider integration, or external acceptance operation is claimed here.

Failed diagnostic logs are retained separately and are not substituted for final passing evidence:

| Diagnostic | Outcome | SHA256 |
| --- | --- | --- |
| `/tmp/pa58-fix1-unit-initial.log` | Maven compilation failure | `65edfb3b06ecc412af014bf986f9e9dc267b72edec644c399a53ad297efc0443` |
| `/tmp/pa58-fix1-unit-second.log` | 64 tests, two failures | `15526c34cacff96f8d9d8a786cc1d0db92c0e4e02afa457e255a429e7b131029` |
| `/tmp/pa58-fix1-focused.log` | Earlier broad focused run, exit 1 | `20033fef2cdbbab30444542a38ff775fc20baf554ecd8b483cf15916d3bbfda4` |
| `/tmp/pa58-fix1-helpers.log` | Earlier helper run, one failure | `8adb1863703c885128f018ec021be6a6cdf0b4f6818638b231d25057e141d8ec` |

## Final handoff checks

- Read-only final scope verification exits 0: all 55 raw source hashes still match the recorded final-fix manifest; all 26 frozen contract bytes match the untouched implementation report; main/test tree manifests and all 104 ordered per-class method identities still match; exactly 15 tracked implementation paths differ from entry HEAD.
- `GIT_DIR=/mnt/d/codex-call/.git/worktrees/codex-call GIT_WORK_TREE="$PWD" git diff --check` exits 0. The staged diff is empty; HEAD and branch are unchanged. Only this new report and the pre-existing untouched `.codex` are untracked. Git emits line-ending advisory warnings only; the raw-byte checks independently verify that no source bytes changed during validation.
- Final scope log `/tmp/pa58-fix1-handoff-scope.log` SHA256: `c6c2427d66d0c1797b308c937add81bebbac0e7685e512f430787583bec32775`. Its checks use the raw path/hash and source-method algorithms recorded above, compare each method list against `git show HEAD:<path>`, and assert the exact allowed changed/untracked sets.
- All requested author-side focused/helper/packaged checks and PA58 plus adjacent PostgreSQL proofs pass on the final fix bytes. The acceptance clean full remains deferred. No staging, commit, push, PR, approval, readiness action or reviewer request was performed. Author work stops here for Controller validation and fresh independent A/B code re-review.
