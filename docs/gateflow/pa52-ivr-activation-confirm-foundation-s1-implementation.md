# PA52 S1 — aggregate-fix retry2 evidence (current)

## Aggregate-fix retry2 — final local author verification

Task `pa52-s1-aggregate-fix1-retry2-gpt-20261225-104403` continues the preserved eight authorized unstaged files at starting/final HEAD `c2ec2475f425349d2c0b26fb8016475ed685f292`, branch `codex/pa52-ivr-activation-confirm-foundation`. Binding plan LF SHA256 remains `885a1d8e2a93ff8b851ce1402028dc0847257db87c0904d1b268ecd95695f2bf`; accepted review LF SHA256 remains `eeb2912bb03c316de054d02582ef05f2f9240222414d4c138403c4b6ebb2ee26`. Both findings have executable local evidence: F-PA52-AGG-01 in the descriptor/refusal and rollback native identities; F-PA52-AGG-02 in all24 methods of the four named unit classes. The complete case mapping in the retained retry1 table below applies unchanged. No source edit was needed in retry2 and no production seam/DDL/role/dependency/registry/inverse change was made.

Evidence root **AGR2**: `/tmp/pa52-aggregate-retry2-20261225`. Commands ran in the workspace `backend` directory using JAVA_HOME `/opt/jdk21`. Actual PATH, including runner-injected Codex prefixes rather than a claimed byte-equal requested base PATH, is recorded verbatim in `.meta`. Versions observed: Java21.0.13, Maven3.9.9, Docker29.1.3, PostgreSQL16.16. Native logs retain actual version evidence.

| Authentic command | Start → end (December25,2026,+08:00) | Exit | Log SHA256 |
| --- | --- | --- | --- |
| `native-4.meta`: `./mvnw -B -ntp -Pcontainer-smoke -Dit.test=IvrActivationConfirmIT,IvrActivationConfirmConcurrencyIT,IvrActivationConfirmRollbackIT,IvrActivationConfirmRoleLeastPrivilegeIT verify` | 10:46:51 → 11:16:54 | 0 | `434a17ef919eefdf534f8c72848f9327f5a0fa75155e1c8e460693b0d371a91f` |
| `full-clean.meta`: `./mvnw -B -ntp -Pcontainer-smoke clean verify` | 11:17:18 → 13:29:35 | 0 | `f1c3ea84106d4fa66308c4011d4dacf1934adc10f5a8d1b174ad720b7a112d75` |

The preliminary `./mvnw -B -ntp -DskipITs -Dtest=IvrActivationConfirmServiceTests,IvrActivationTrialTests,JooqIvrActivationConfirmRepositoryTests,IvrActivationConfirmationTests test` passed24/24, Maven finished10:46:16+08:00. Its terminal output is supplemental; final clean XML independently executes all these methods. The fresh complete focused native profile passes40/40 plus1532 unfiltered units. Its target XML was subsequently replaced by the required clean build and is not claimed as a separately archived focused XML set. Authoritative archived native XML is the subsequent clean run's four exact classes/40 cases under `full-clean/failsafe`, all passing again.

Exactly one final clean unfiltered verify ran in retry2 after the test/support edits: **177 classes/1532 unit tests +69 classes/984 IT tests =246/2516**, zero failures/errors/skips. `xml-audit.json` proves fresh mtimes, byte-equal copied/live reports and exact source=XML identity equality. Copies are `full-clean/surefire/TEST-*.xml` and `full-clean/failsafe/TEST-*.xml`. All94 slice identities remain exactly equal to plan; annotation lines2517 and exact unique POM includes69 remain unchanged. No subsequent Maven command changed those reports.

The unchanged `full-runtime` workflow bodies3–5 were extracted verbatim and executed locally using external shell files with `bash -euo pipefail`, not simulated:

| Body | Start → end (+08:00) | Exit | Log SHA256 |
| --- | --- | --- | --- |
| 3 inventory | 13:31:03.915054 →13:31:09.415495 | 0 | `a7c4b282be2d9791f87bff76f8e4d227ae249e580a44cec52ec6f2db3629e128` |
| 4 packaged boundary | 13:31:09.415902 →13:31:23.807661 | 0 | `294763be735a30094db45666efd7340bb71ce273eb3162da6a4bafa1910146ec` |
| 5 dependency/JAR/verifier firewall | 13:31:23.807800 →13:31:33.320219 | 0 | `09072b9a4098b1e5e6bf11390b0104240d29fb83a4e9839aee1ce78f93945dd0` |

`workflow-checks-repaired.json` records exact body hashes, and `workflow-checks/` retains scripts/logs. Inventory independently passes source=CI=POM=XML equality and all predecessor identities. These are local checks, not hosted CI or an attestation. `full-quiet-thread-dump.txt` and `full-quiet-pg-activity.txt` document the existing long privilege-oracle loop actively querying without lock blockers; the full run was left undisturbed and passed.

### Retry2 integrity and retained failures

`scope-audit.json`, `xml-audit.json` and post-report `final-audit.json` verify the67-path registry, only the same eight modified paths, unchanged HEAD/index entries, zero staged delta, `git diff --check`, no untracked output except preexisting `.codex`, unchanged class/test identities and protected plan/review hashes. Production/migrations/role provisioning/OpenAPI/POM/dependencies/Control/review inputs are untouched. Final report raw/LF hashes are external in `report.final.hashes.json` to avoid self-reference; `evidence.sha256` covers the external logs, command records, audits and XML.

| Changed Java path | Final LF SHA256 |
| --- | --- |
| `backend/src/test/java/com/onecall/archtests/container/IvrActivationConfirmFixture.java` | `3b1f7bd5962281b9e5520c78d2f3318383d840089eafc06f92907f11a87488bc` |
| `backend/src/test/java/com/onecall/archtests/container/IvrActivationConfirmIT.java` | `0e98a0c05b9a087693727fa775cc07062055b76560727797f20a74ab621f9ce0` |
| `backend/src/test/java/com/onecall/archtests/container/IvrActivationConfirmRollbackIT.java` | `e4a75f5fe4221e90c77cfef921dc2361fba952a11f6356f4813279b62a58ca8f` |
| `backend/src/test/java/com/onecall/core/activation_consent/internal/ivrconfirmation/IvrActivationConfirmationTests.java` | `ebf6e660ec29bda08099f6d0072890abe12967d6c7712e8e918ab2160a7b0c4b` |
| `backend/src/test/java/com/onecall/core/entitlement_metering/internal/ivractivationtrial/IvrActivationTrialTests.java` | `a148c04631dee8584731e1acc39b8e1be8778ca0fb1a4c5e2a46b7569eae90ed` |
| `backend/src/test/java/com/onecall/core/ivr/internal/activationconfirm/IvrActivationConfirmServiceTests.java` | `1c4829edf3928c58120da4247e511135d406ce393305937d0908292ae7941fc2` |
| `backend/src/test/java/com/onecall/core/ivr/internal/activationconfirm/JooqIvrActivationConfirmRepositoryTests.java` | `932977169451f2837c34d0edfec34567212e16d66728289f36e2d65bf7362a07` |

All prior quota/compilation/native/wrapper failures remain below and in `/tmp/pa52-aggregate-fix1-20261224` and `/tmp/pa52-aggregate-retry1-20261224`. Retry1 `unit-5` is30 passing; `native-repair-2` is Maven success but not a clean outer command record; quota-interrupted `focused-native-2` has no final verdict. None is relabeled. Retry2 had four rejected report-patch invocations before correctly labeled structured patches applied; those failures changed no repository bytes. The first external workflow helper hit OS `Argument list too long` before running any body; using only external shell-file invocation preserved exact bodies and all then pass. A read-only diagnostic psql call using nonexistent `postgres` role failed; the diagnostic retry used existing `fixture_admin`. No source weakening, test exclusions or extra final clean verify concealed failures.

Local author verification is complete; independent finding closure/acceptance remains with review/gate owners. Hosted CI remains CI/Controller ownership. Plan R1–R7 deployment, PA25/credential cutover, provider/key provisioning, ingress, rollout and operational readiness remain Backend/Database/SRE/Platform responsibilities. No staging, commit, push, PR, merge, approval, ready/reviewer request or external comment occurred. Earlier sections remain historical, including their then-pending verdicts; this section supersedes their current-status claims only.

## Aggregate-fix retry1 — F-PA52-AGG-01 and F-PA52-AGG-02

Task `pa52-s1-aggregate-fix1-retry1-gpt-20261224-214502` continues the
preserved partial test/support work from
`pa52-s1-aggregate-fix1-gpt-20261224-211635`. HEAD remains
`358382d554a59d37a170309cc4ae0dcec96583b7` on
`codex/pa52-ivr-activation-confirm-foundation`. Binding authority is the
67-path plan v2, LF SHA256
`885a1d8e2a93ff8b851ce1402028dc0847257db87c0904d1b268ecd95695f2bf`, and
accepted aggregate review `docs/reviews/code-review-20261224-205950.md`,
LF SHA256 `eeb2912bb03c316de054d02582ef05f2f9240222414d4c138403c4b6ebb2ee26`.
This section supersedes earlier current-code and verification claims only;
all earlier evidence and failure narratives below are retained.

Evidence root **AGR**: `/tmp/pa52-aggregate-retry1-20261224`.
Validation is in progress; final status and command ledger are recorded below
only after execution. No independent acceptance, hosted CI or production
assurance is implied.

### Executable aggregate case mapping

No production file, migration, schema, role provisioning, dependency, POM,
OpenAPI, Control, plan or review is changed. The seven Java changes are the
existing four unit identities, two native IT classes and their existing
fixture; this report is the eighth authorized path. All 94 slice method
identities remain unchanged, including the existing UNKNOWN refusal.
The fixture's default snapshot now uses the production seven-key descriptor
(`campaign_key`, `version_no`, `granted_seconds`, `valid_days`, `policyCode`,
`promptVersion`, `contentSha256`). Its overloads wrap existing production
owners and HTTP service injection only; no production test seam is needed.

| Existing identity | Added executable evidence |
| --- | --- |
| `IvrActivationConfirmIT.freezesMissingStaleAndInvalidContentAsConsentRequired` | Disabled/missing and unpublished policy, stale request, invalid attested content, stored descriptor hash mismatch, policy version mismatch, invalid content digest and non-string policyCode; duplicate/trailing/non-object read-corruption cases. Each requires exact HTTP200 GUIDE_ACTIVATION/CONSENT_REQUIRED, zero consent/head/transition/trial/grant/balance/reservation rows, RECEIVED session with null confirmation facts, then immutable replay/full snapshot equality. |
| `IvrActivationConfirmRollbackIT.rollsWholeTransactionOnOwnerAndTrialSqlFault` | Preserve both SQL constraint failures; disable policy on a separate diagnostic connection after the real activation owner has read/validated it and immediately before proxied trial issue. Require real TRIAL_POLICY_NOT_FOUND/P0001, sanitized HTTP503 and complete pre/post application-state equality, with only the deliberately external policy disable persisting. Issue existing trial with changed action fingerprint for TRIAL_ACTION_CONFLICT; corrupt an existing grant source reference for TRIAL_DATA_INTEGRITY. Both require actual P0001 metadata and full rollback equality. |
| `IvrActivationConfirmRollbackIT.preservesCurrentUnknownAndConfirmedSessionOnRefusal` | Preserve UNKNOWN business refusal and add a CONFIRMED session with confirmation timestamp/subject but no confirmation decision; require sanitized HTTP503, no repair, and identical full snapshot. |
| `IvrActivationConfirmServiceTests.replaysEventAndNewEventBeforeEveryMutableEffect` | Instantiate service, transaction callbacks, mocked owners/repositories and codec; assert two identity discoveries before current-binding risk, before receipt/replay, before effects. OPEN (including changed stored payload) makes zero confirmation codec opens, receipt writes, activation accepts or trial issues. Same-event replay has no completion; new-event alias opens the original decision then completes only its receipt. |
| `rejectsChangedEventPayloadAndCurrentIdentity` | Changed fingerprint rejects both same-event and alias replay without opening the confirmation payload; mismatched parent identity plus OPEN refuses before risk/codec, while OPEN precedes changed-payload disclosure. |
| `requiresOriginalGuidanceAndCurrentContent` | Execute forbidden original action and typed CONSENT_REQUIRED branches, including guide revision and no trial/usage. |
| `commitsConfirmationActivationTrialAndDecisionAtomically` | Execute accepted branch in one write callback; verify activation accept → trial issue → attempt savepoint rollback/release → session confirmation → seal → freeze → receipt completion. |
| `retainsActivationTrialAcrossExpectedAttemptDenial` | Execute task claim → link → reservation DATA_INTEGRITY → rollback/release of the distinct inner savepoint → confirmed session/frozen refusal. One activation/trial remains in the outer transaction; no surviving reservation/appendClaim or outer-savepoint rollback. |
| `boundsUniqueRestartAndUncertainCommitRecovery` | Real PostgreSQL-driver named-unique exception metadata drives one retry and bounded two-attempt exhaustion, with rollback-only marking; completed-first-event lost-ack uses read-only reconciliation once, alias mismatch refuses503, and pre-completion uncertainty never attempts a read or second write. |
| `IvrActivationTrialTests` (all six existing methods) | Invoke actual owner with transaction-bound physical connection/witness and executable DSL replies: valid descriptor, absent policy, canonical hash mismatch, duplicate/trailing/non-object/type/version/content rejection; GRANTED/REPLAY/ALREADY_GRANTED originals, preserved original policy/time, wrong source/balance/time/fingerprint/outcome/action rejection; function SQL and IVR_CONFIRM arguments, no policy reread/renewal, three synthetic driver P0001 paths with rollback-only/no local retry, and role restoration failure. Existing architecture/source/annotation/redaction assertions remain. |
| `JooqIvrActivationConfirmRepositoryTests` (all six existing methods) | Execute prepared UUID-bound OPEN/CLEARED risk query with two witness checks, missing/null scalar/wrong-role/SQL poison; receipt begin/result and native-shaped IDEMPOTENCY_INCOMPLETE savepoint rollback; decision projection/absence/wrong purpose; confirm/guide affected-row and revision bindings; freeze/Outbox/audit/completion calls and invalid completion. Existing structural SQL firewall and selector assertions remain. |
| `IvrActivationConfirmationTests` (all six existing methods) | Execute lock-only head read, absent/inactive accept and exact consent/source/transition/Outbox bindings, ACTIVE anchor preservation/no transition, suspended refusal, missing/stale/key/content policy denials, policy failure, missing anchor/zero update rollback, identity-equal but forged held token, changed physical connection, and failed literal-role restoration. Policy callback asserts it runs at ivr_role; transaction resource cleanup executes. Existing semantics, redaction and MANDATORY checks remain. |

Stored policy is JSONB with an enforced object check: duplicate keys are
normalized, trailing JSON is rejected, and a top-level array cannot be stored.
Those three cases therefore use an existing jOOQ ExecuteListener to corrupt
the actual native query result at `fetchEnd`, immediately before production
descriptor parsing. Each asserts exactly one injection. All SQL still executes
on migrated PostgreSQL16 via the real dedicated LOGIN, services/proxies and
HTTP chain; no check constraint is dropped/disabled and no table/column type
is changed. Hash/version/type/content cases mutate actual stored objects.
Diagnostic `session_replication_role=replica` seeds immutable-row corruption
only, bypassing row-immutability triggers for setup; no CHECK or unique
constraint is removed or disabled. Application execution uses the normal
origin setting, with the complete migrated schema and constraints.

The three native trial errors are observed in a test-only jOOQ exception
listener before restoration on the failed transaction masks their cause.
Assertions check actual `PSQLException`/ServerErrorMessage SQLSTATE P0001,
exact message, severity ERROR and routine `exec_stmt_raise`. The HTTP error
remains sanitized and full rollback is independently checked. No production
exception behavior or redaction was changed to expose diagnostics.

### Aggregate verification ledger

Pending completion of the current native rerun and the single final clean
unfiltered verification; no aggregate closure claim is made at this point.

### Preserved aggregate failure history

The prior attempt's five partial files were retained, not reset. Its logs
remain under `/tmp/pa52-aggregate-fix1-20261224`, including unqualified inbound
types/invalid AssertJ compilation and the earlier invalid JSONB-array seed.
This runner exposes an `apply_patch` executable (no dedicated tool); patches
were applied structurally without bulk file rewrites, staging or commits.

AGR retains `compile-focused.log` (24 tests: one failure/one error: duplicate
Mockito in-order verification and strict trailing-token behavior), `unit-2.log`
(three overly broad SQL substring assertions), `unit-3.log` (protected
ConnectionHolder setter compilation), and `unit-4.log` (SQLException/Iterable
AssertJ overload ambiguity). The corrected `unit-5` passes all30 selected tests.
The first full-unit/four-native `focused-native-1` passes1532 unit and39/40 IT;
its sole failure tried to recover P0001 through a cause chain masked by role
restoration. `native-repair` retains a further SQLException assertion overload
compilation failure. `native-repair-2` then passes24 unit and the targeted
rollback identity, printing all three actual native error messages. Its shell
archiver itself exits1 because its runner was edited during execution; the
authentic Maven BUILD SUCCESS, recovered selected XML and explicit wrapper
failure annotation are preserved, not represented as a clean wrapper pass.
The subsequent complete focused rerun is the authoritative focused evidence.
`external-units-run.log` separately records24/24 current-source JUnit tests
compiled/run outside the repository; it is supplemental, not final XML proof.

## Prior fix2 retry1 evidence (retained)

## Fix2 retry1 — F-PA52-S1-06 local repair complete

Task `pa52-s1-code-rereview-fix2-retry1-gpt-20261224-114512` continues
the same uncommitted fix2, not a new implementation gate. Starting/final HEAD
remains `ebeab11e2e75c35aa79b06d5e29b1b35dcc48eb6` on
`codex/pa52-ivr-activation-confirm-foundation`. This current addendum supersedes fix1's
current-code claims and the preserved prior fix2 validation blocker below.
Local author validation is complete; no independent review, hosted CI,
production proof, acceptance or readiness is claimed.

### Exact bounded changes

- `IvrInboundDecisionCodec.sameShape` compares stored values to each expected
  field's nullability/type, rather than treating four field names as always
  nullable. Expected strings require stored strings; expected null requires
  stored JSON null. Exact keys and canonical UUID validation remain intact.
  Confirmation-only invocation preserves PA51 resolve/purpose behavior.
- Existing `IvrActivationConfirmCodecTests` identities retain the prior repair:
  individually replace trusted `callerNumberHmac`, `subjectId`,
  `callerBindingId` and `confirmedSubjectId` strings with JSON null and
  require `SERVICE_UNAVAILABLE`/503; round-trip matching callerless identity
  with all four fields null; require exact-shaped non-null mismatches to return
  `SESSION_IDENTITY_MISMATCH`/409. All six codec method identities remain.
- This retry changes only the codec entry of the existing BoundaryTests inverse
  registry: append one uniquely anchored, base64-encoded `Change` from LF SHA256
  `24cf4b3d9d1fadd25e7ab6f00850e8094ece0e4a829e701806ce1b9ca612feed`
  to `f384d423eff07b109cce9d2cde1594d2f765d24936cfd6bb34b34c38deb58ad2`,
  updating only that entry's current hash. All older stages and predecessor
  `92336a91d8cf0c24817f1d7af977d11eeb100a2e90b91b670e838621ada36557`
  remain unchanged. The new hunk before/after LF hashes are respectively
  `3ebd8f32292aa912053d2f24b2552801f00f7ae9f428fb7669ba43c34640fc7c` and
  `2e9cdc8c60c02af12b9012c659eb6fd6b63c5d50fe562e3268ec29c47cd79404`.
  No assertion, allowlist, pin, other inverse, test name or production semantic
  is changed by this registry refresh. Exact 67-path/30-inverse/21-new-main
  assertions remain. Independent byte reconstruction checks all 30 predecessors;
  existing boundary tests pass uniqueness, deletion/duplication/tamper,
  LF/CRLF and path-projection checks. All 94 PA52 method identities remain.

### Fresh commands and authentic XML

Evidence root **F2R**: `/tmp/pa52-s1-fix2-retry1-20261224-eMTpIfyR`.
Command cwd: `/mnt/c/Users/Administrator/.codex/worktrees/pa52-ivr-activation-confirm-foundation/codex-call/backend`.
`JAVA_HOME=/opt/jdk21`;
`PATH=/opt/jdk21/bin:/opt/maven-3.9.9/bin:/opt/node-v22.23.4-linux-x64/bin:/usr/local/bin:/usr/bin:/bin`.
Times below are authentic host-local ISO timestamps, offset +08:00.

```sh
./mvnw -B -ntp -Dtest=IvrActivationConfirmCodecTests,IvrActivationConfirmServiceTests,IvrActivationConfirmSemanticsTests,JooqIvrActivationConfirmRepositoryTests,IvrActivationConfirmationTests,IvrActivationConfirmWebTests,IvrActivationConfirmConfigurationTests,IvrActivationConfirmBoundaryTests,IvrInboundDecisionCodecTests test
./mvnw -B -ntp -Pcontainer-smoke clean verify
```

| Run | Start → end | Exit | Log SHA256 |
| --- | --- | --- | --- |
| focused | 2026-12-24T11:47:30.054596+08:00 → 2026-12-24T11:48:49.646600+08:00 | 0 | `973a6d624e0620fda112e0541df8f7e27b95a10c92934865896c069d4443d774` |
| full-clean-final | 2026-12-24T11:49:09.548451+08:00 → 2026-12-24T13:53:26.995975+08:00 | 0 | `05d5134c2b5e0f2a84a9c3fb6cd5384915e1c8ca39c4f9c12d7654e6b428bed1` |

The nine focused classes (codec, service, semantics, repository, confirmation,
web, configuration, activation boundary and inbound codec) pass **54/54** with
zero failures/errors/skips. Command-specific fresh XML is retained under
`focused-surefire-reports/TEST-*.xml`. Preexisting target reports were archived
separately under `pre-focused-*` and removed before the focused run.

Exactly one final unfiltered `./mvnw -B -ntp -Pcontainer-smoke clean verify`
ran after all source/test edits. The clean target generated fresh authentic
Surefire/Failsafe XML: **177 classes/1532 unit tests + 69 classes/984 IT tests =
246 classes/2516 tests**, zero failures/errors/skips throughout. Copies live in
`full-clean-final-surefire-reports/TEST-*.xml` and
`full-clean-final-failsafe-reports/TEST-*.xml`. Every XML hash, original mtime
and freshness comparison against that command's start is in the corresponding
command JSON; final audit compares copies to the live target XML. No old XML
is substituted. Existing packaged-firewall/architecture tests are included.

Inventory remains **2517 source lines matching `@Test\b` and 69 exact unique
container includes**. The lexical 2517 count includes one existing comment in
`PostgresContainerIT`; executable unit+IT tests remain 2516. No test/class was
added, renamed, removed, disabled or excluded.

### Preserved failures and prior blocker

Prior task `pa52-s1-code-rereview-fix2-gpt-20261224-113602` ended honestly
blocked (task exit0, not accepted) because its prompt authorized only three
paths. Its first focused Maven run on 2026-12-24 11:38:51→11:40:37 +08:00
exited1: 9 classes/54 tests, **53 passing/one failure**, zero errors/skips.
The genuine failure was
`IvrActivationConfirmBoundaryTests.pinsExactAllowlistAndReconstructsPrePa52Bytes`:
the old current pin `24cf4b3d…` rejected the repaired codec `f384d423…`.
No prior fix2 full run occurred. That log, failed XML and blocked narrative
remain unchanged under `/tmp/pa52-s1-fix2-20261224-99qG18sS` and below;
the failed log SHA256 remains
`7711617989a5edb9ccddbdc120cebcf0869bc79a601c87969c8dee4d9569f8b1`.
This retry's explicit fourth-path authority resolves that scope blocker without
weakening the check. Fix1's earlier failures and evidence also remain intact.

Two disposable pre-report audit helper attempts failed before completion:
the first counted only anchored executable `@Test` lines (2516), the second
counted the broad substring `@Test` (2560, including configuration annotations).
Tracebacks remain in `pre-report-audit-attempt1.log` and
`pre-report-audit-attempt2.log`. Correcting only the external helper to the
existing lexical `@Test\b` convention yields 2517; no product/test edit or
Maven rerun was used to conceal either helper failure. A first report-helper
creation tool call was rejected for a NUL byte before execution; the corrected
helper remains external. No failed Maven attempt occurred in this retry.

### LF hashes and integrity ledger

All hashes are SHA256. These are final changed Java LF hashes; report raw
and LF hashes are in `report.final.sha256` and `report.final.hashes.json`
outside the repository to avoid self-reference. `final-audit.json` records all
four authored raw/LF hashes after this report update; `evidence.sha256` covers
external evidence files, including final audits and XML copies.

| Changed Java path | LF SHA256 |
| --- | --- |
| `backend/src/main/java/com/onecall/core/ivr/internal/inboundresolve/IvrInboundDecisionCodec.java` | `f384d423eff07b109cce9d2cde1594d2f765d24936cfd6bb34b34c38deb58ad2` |
| `backend/src/test/java/com/onecall/core/ivr/internal/activationconfirm/IvrActivationConfirmCodecTests.java` | `9e88a9d3902a11c26a1dabae509322cffecdb9180c19857939d83f42b5b9eaa7` |
| `backend/src/test/java/com/onecall/archtests/architecture/IvrActivationConfirmBoundaryTests.java` | `ac2c95973542a8546aec9b51569fcd1bb4f08b59c20fc4814bb1b8708159b8c2` |

| Evidence under F2R | SHA256 |
| --- | --- |
| `baseline.json` | `118508b6a31349995fef99abda10bac5a60cc399883372346037f7f89015b6c3` |
| `inverse.patch` | `db2a44d47ef8bb2836b7d6c41a37600d8452cb01591d1f15edec4b533a85a986` |
| `inverse-delta.json` | `e4debe77499ffeea7e791423df96ad2892db7a2c894f775b05e1885bb48e2f41` |
| `focused.json` | `321067658465eadbbdcb424a8b4ccf59c6f885cf10eecd1ffab1259d42e491af` |
| `full-clean-final.json` | `87b8fa707e35882d7113b4a33ac15d09212b03f182867da4b8b7aca7d9d1bf1c` |
| `pre-report-audit.json` | `0dc149a6dc08d729f19ad945ba7ab292bd48ca8724822ba5280e96b94d0f6436` |
| `pre-report-audit.log` | `12c91248e4b279e31354c5cf93465b21556453bb7d59afaba951cd43b5590841` |
| `pre-report-audit-attempt1.log` | `d4f27dce2861fe210f04e3da3128fa427bccf9ed65c3a790ccb82a1185f49fd7` |
| `pre-report-audit-attempt2.log` | `23d544aadc10ac69a32a2c70522599d1a3b00c4eac88d410cee2228280bcbd70` |

Pre-report `git diff --check` and scope/integrity checks pass; the final
post-report audit repeats them. Exactly the four authorized existing paths are
authored. All **3054 other tracked files** retain baseline raw hashes, including
Control, plan, reviews, migrations, CI, POM and OpenAPI. Binding plan raw/LF
SHA256 stays `885a1d8e2a93ff8b851ce1402028dc0847257db87c0904d1b268ecd95695f2bf`;
accepted review raw SHA256 stays
`a86775a291adcc2f0996f7a56e70df929c9417ff257638e0582b5081bd3955ac`.
There are no staged changes, no new repository paths and no generated untracked
files; ignored Maven outputs are not authored. The sole preexisting private
untracked `.codex` is untouched. All new helpers/evidence stay under F2R;
the fix1 inverse helper was read-only reference only.

HEAD and exact index entries (path/mode/blob/stage) remain unchanged. Raw index
bytes do drift during Git stat-cache refresh: retry baseline
`6cbe9984f936d39b34dabb49f2b2ba95119bc5083d3d1a5fffa2bc55fae00a99`, pre-report
`31f4d0e1bdd834e1de0e77feb9e78c207f9e7bb03972a563f88e251961d9a72f`. This is not staging; final raw index values
and exact entry comparison are disclosed in `final-audit.json`. No stage,
commit, push, branch creation, PR, merge, approval, ready transition, reviewer
request, external comment or delegated agent work is performed.

### Residual owners

No local bounded validation blocker remains. Backend/CI/Controller retain R3
independent review and future inverse/inventory maintenance ownership; passing
local evidence does not accept this repair. All preserved Q1–Q3/R1–R7 owners
and risks remain: IVR/Security/Platform ingress; Product/Finance approved
content; Security/Database/SRE deployment and key custody; IVR/Telephony real
lines; owning modules/Database/Backend cooperating writers; Protocol/Data and
Acceptance historical spec drift; Backend/Database/Security/SRE reconciliation;
Backend/IVR/Database/SRE callerless writer completeness; Database/SRE/Platform
with Backend coordinated rollout. No hosted CI or production assurance is made.

## Preserved fix1 evidence (historical)

## Fix1 accepted-review repair

Task `pa52-s1-code-review-fix1-gpt-20261223-140057`; local author repair of all
seven accepted A findings against frozen candidate
`a958a3c0c40ef84b86a29aa643b9af6d425830e4`. Binding review:
`docs/reviews/code-review-20261223-135831.md`. Reviewer B's earlier pass is not
represented as covering these findings. No acceptance/readiness or re-review
request is made. Work stops before re-review and all external actions.

This current addendum supersedes historical code/hash/count-closure claims below
where changed by fix1. The complete original implementation narrative, failed
attempts, evidence ledgers and residual owners remain below without deletion;
those runs are historical, not substituted for the fresh fix1 results.
Workspace and branch remain those recorded below. Current starting and final
HEAD is `1a8692413a96e25861a9962cd3c5d6a69bccce86`; no stage, commit, branch,
push, PR, approval, merge, ready transition or external comment occurred.
The preexisting private untracked `.codex` remains untouched and excluded.

### Finding-to-code/test closure

| Accepted finding | Repair and assertion evidence |
| --- | --- |
| F-PA52-S1-01 | `JooqIvrActivationConfirmRepository.freeze` uses domain `IVR_CONFIRM`, dedupe `ivr_decision:<stored.id>`, aggregate `IVR_DECISION` / decision UUID and unchanged `IVR_CONFIRMATION_DECIDED` / redacted payload. Repository unit pins exact SQL/key; native RollbackIT verifies domain, dedupe, aggregate type/UUID, event-selected payload's exact keys and values, canonical payload hash and redaction. |
| F-PA52-S1-02 | Actual CI class-file parser enrolls `TrustedConfirmationVerifier` under a separate predicate: only numeric anonymous `IvrActivationConfirmUnavailableProviders$` classes qualify; the PA51 predicate is unchanged. Default is now an anonymous unavailable implementation. CI exercises positive unavailable and five alternate/fixture/renamed negatives plus real JAR scan; BoundaryTests asserts the seam and finite inverses. Python's exact workflow-body hash pin is refreshed without removing any identity/assertion. |
| F-PA52-S1-03 | Confirmation semantics validates provider-owned line facts before legacy semantics and sanitizes malformed provider facts to SERVICE_UNAVAILABLE/503. Existing semantic/web identities cover node/entry/protocol/prompt and malformed attestation, sanitized Problems, body/header precedence and unchanged client 404/400/422 and provider denial 401/403/429. |
| F-PA52-S1-04 | ACTIVE anchor reads exact `id,activation_id,subject_id,to_status,to_revision` for the held activation ordered `to_revision DESC LIMIT 1`, nonlocking. The latest row must match held head UUID/revision, subject and ACTIVE status before consent INSERT. Existing owner unit pins query; native IT loops later, missing and inconsistent ledger/head negatives and unchanged snapshots. |
| F-PA52-S1-05 | Confirmation configuration mirrors PA51 manager/source identity, rollbackOnCommitFailure, timeout5, REQUIRES_NEW, READ_COMMITTED, writable/read-only and shared-manager checks. It calls validateStartup on the same inbound repository passed to confirmation service. Existing ConfigurationTests exercises each wrong setting plus startup rejection and preserves pool-free/unavailable defaults. |
| F-PA52-S1-06 | Confirmation codec validates stored identity exact keys, allowed textual/null types and canonical UUID fields before comparison. Malformed/missing/extra/wrong-typed data yields sanitized integrity503; valid-shaped changed identity remains409. Existing codec identity includes decryptable malformed wire cases; fixed PA51 canonical snapshot/plaintext identity bytes and purpose-isolation assertions retain resolve behavior. |
| F-PA52-S1-07 | Existing WebTests loops missing/extra segments, duplicate slash, empty/nonempty query, context/URI/servlet mismatch, backslash/malformed percent, independent customer path-gate, production filter order and resolve reachability. Native IT asserts payload-change+OPEN and identity-change+OPEN are409 with unchanged snapshot and no risk, decision UUID/purpose or subject disclosure. Concurrency writer acquires number then subject advisory keys. Codec fixed PA51 bytes and firewall seam assertions complete the requested matrix. No test class/method identity was added, renamed or removed. |

### Fresh commands and authentic XML

Evidence root **F**: `/tmp/pa52-fix1-WzrS4zmp`. All command JSON records include
literal argv, absolute cwd, local ISO start/end timestamps, exit and log SHA256;
logs are authentic subprocess output. Maven copies real Surefire/Failsafe XML
into command-specific directories, without manufacturing or editing XML.
Commands use JAVA_HOME `/opt/jdk21` and the requested Java/Maven/Node PATH.
The final full command is unfiltered `./mvnw -B -ntp -Pcontainer-smoke clean verify`
from `backend`; focused results are not used as full inventory evidence.

Final full start `2026-12-23T15:05:30.013804+08:00`, end `2026-12-23T17:12:53.450102+08:00`, exit0. Fresh XML:
unit **177 classes /1532 tests**, IT **69 /984**, aggregate **246 /2516**,
all zero failures/errors/skips. Actual final CI inventory body also proves
annotations2517 and exact69 native includes, source=CI=POM=XML identities.
All original **94 identities** (9×6 unit plus4×10 native) are unchanged; the
focused eight affected unit classes pass48 and the four native classes pass40.
The additional explicit no-frozen-decision-disclosure assertion was added while
the focused JVM was already running; it is freshly compiled/executed by the
subsequent final clean full run, not retroactively credited to focused XML.

| Command record under F | Exit | Start → end (Asia/Shanghai) | Log SHA256 |
| --- | --- | --- | --- |
| `audit-before-report-success.json` | 0 | `2026-12-23T17:14:07.611963+08:00` → `2026-12-23T17:14:16.865605+08:00` | `87a2d53311db34a7eace7aab0e663f75ffd74c0b11e8f0b262208ee26320d3e9` |
| `audit-before-report.json` | 1 | `2026-12-23T17:13:27.294193+08:00` → `2026-12-23T17:13:27.438337+08:00` | `927e83ae62368c1faf123e862e64e1b34837a283916c49f258c3eb271f089229` |
| `focused-final.json` | 0 | `2026-12-23T14:43:29.807097+08:00` → `2026-12-23T15:05:12.308045+08:00` | `aac643416dccc8a441b28806c4043932858e9a85d1db8f5e93cc0e382f95839c` |
| `focused-unit-1.json` | 1 | `2026-12-23T14:37:00.290442+08:00` → `2026-12-23T14:38:20.033152+08:00` | `64c2ac14d5be2773daa160b9b054a54121d7f530ab2d187f6b59d96e58f09707` |
| `focused-unit-2.json` | 0 | `2026-12-23T14:39:45.241700+08:00` → `2026-12-23T14:41:01.306595+08:00` | `2201ac0b93faf1a90c32e56829df0e7bb6b30e43d10bd40ae5e88c56be5c4b47` |
| `full-clean-final.json` | 0 | `2026-12-23T15:05:30.013804+08:00` → `2026-12-23T17:12:53.450102+08:00` | `b1d14800f5a5ab0c736b02dc874b62e53df2f6308ab1f37fcd8178a56aa3879a` |
| `openapi-check.json` | 0 | `2026-12-23T14:50:10.002880+08:00` → `2026-12-23T14:51:34.863581+08:00` | `64547d371dfe4a490133d87a653b6bdeaddd00b77390a9440c2229de94c013be` |
| `python91-fixed.json` | 0 | `2026-12-23T14:53:54.831750+08:00` → `2026-12-23T14:53:57.150529+08:00` | `c859bffd8c226430713b45e13705ae9c0f4199ebfd79d74b12dc14a46fccfec4` |
| `python91.json` | 1 | `2026-12-23T14:50:07.013990+08:00` → `2026-12-23T14:50:09.973790+08:00` | `6ebb0bc6b8d1f4c9ae375badb0b8d2397be39a992994bb3a1e362cd51ccc2249` |
| `runtime-bodies.json` | 0 | `2026-12-23T17:12:57.539222+08:00` → `2026-12-23T17:13:27.272645+08:00` | `dbcaf5f4169e9809f85a15eeae8e334662acbf446cf0d936b86c4c668aed0d5b` |

The focused Maven argv names WebTests, ConfigurationTests, CodecTests,
SemanticsTests, ServiceTests, JooqIvrActivationConfirmRepositoryTests,
IvrActivationConfirmationTests and BoundaryTests; `focused-final.json` adds
IvrActivationConfirmIT, ConcurrencyIT, RollbackIT and RoleLeastPrivilegeIT with
container-smoke verify. Exact fully expanded flags are retained in those JSONs.
`python91-fixed` is `python3 -B -m unittest discover -s .github/scripts -p test_ci_validation.py`
from repo root (91 pass). `openapi-check` is
`npm --prefix api/openapi run check:s3` from root (pass,49 operations); generated
outputs remain ignored and no tracked generated client or lockfile changed.

`runtime-bodies` invokes F/extract-runtime.py, extracts the actual final full-runtime
CI bodies3/4/5 and executes unchanged bytes via `bash -euo pipefail -s` in backend.
Body3 proves extracted inventory, body4 boots/probes actual packaged JAR in default
and web modes, body5 proves dependency/class/resource/migration/firewall inventory.
It retains the original PA11 116 dependency probes and adds distinct PA52 verifier
positive unavailable/negative alternate+fixture+renamed packaged-class probes.
These are local packaged proofs, not hosted CI or real production ingress.

| Actual final CI body | Exit | Body SHA256 | Log SHA256 |
| --- | --- | --- | --- |
| 3 | 0 | `ef5a519aaf478e653449de1738069071ec21e7d8cf1c73f8b730aa9c70aba56f` | `a7c4b282be2d9791f87bff76f8e4d227ae249e580a44cec52ec6f2db3629e128` |
| 4 | 0 | `c1295f0bfe96ae7a9fcbc4fc63b05d0e1e6a7a7bbaad32f4ba310e237cfe8d23` | `294763be735a30094db45666efd7340bb71ce273eb3162da6a4bafa1910146ec` |
| 5 | 0 | `1a483552fb85de5198dcb6dd1dc18ee64965752faad5dc85e3cc552686d919fa` | `bd6c6521844e60d83d2804b35f04f7ebc4b1546e61529d2e6ebbcf08cbeddc26` |

Final packaged JAR SHA256: `e2d6a8569647382cbb216e92144527394ead69217dce6433bdfa5b7a7f457c05`.
Fresh XML and all changed-source LF/raw hashes are inventoried in
`scope-before-report.json` and `scope-after-report.json`; the latter includes
the final report's own hash, avoiding a circular self-hash in this document.

### Scope, failures and residual owners

Fix1 authors **19 of the authorized67 paths** (including this
report), not67 new edits. No new path/artifact, protected input, migration,
OpenAPI, docs16, PA25 SQL, private `.codex`, lockfile or generated client is
authored. `git diff --check` passes; index entries/modes/object IDs equal HEAD and nothing is staged. The raw index SHA256 is
`a16193f2f7ff812edf9ef575da0c2fe4d2adb3b8aa90d0d92ae50a3cc5412681` (starting raw index SHA256 `9030db402bad5c88e43db72159e0a28a66c016109ce3ffebaca28ee5968a69a1`). The raw bytes changed through Git's stat-cache refresh (index mtime14:38), not staging; exact starting raw-byte equality is not claimed. No index rewrite/reset was attempted to manufacture a match. This narrow bookkeeping residual returns to Controller; HEAD and staged tree remain unchanged.
Plan LF SHA256 remains `885a1d8e2a93ff8b851ce1402028dc0847257db87c0904d1b268ecd95695f2bf`.
Fresh inventory remains production Java440 /all main467 /resources27 /migrations24
/test Java306. Current finite inverse manifest has30 paths and
68 ordered hunks; original historical63-hunk evidence remains below.

New failed attempts are retained, not relabeled: `focused-unit-1` exit1 exposed
web mock URI
expectations; corrected `focused-unit-2` and later final verification pass.
`python91` exit1 caught the stale final workflow-body SHA256 pin after adding
the firewall predicate; the exact pin and finite inverse were refreshed, then
`python91-fixed` passes91. `audit-before-report` exit1 caught raw index SHA256 drift after a Git stat-cache refresh; the successful audit separately proves zero staged delta and identical HEAD index entries, while recording both raw hashes rather than claiming byte equality. All prior implementation failures and historical
residuals below are preserved. Repeated CLI warnings that apply_patch should be
a standalone tool are tool-routing warnings, not successful validation; this
session exposes no standalone apply_patch tool, and repository edits used the
available apply_patch executable, not an ad-hoc editor. No validation failure
is waived, skipped, hidden or substituted by historical XML. A disposable audit
helper initially reused its JSON output name for the command metadata, so its
successful scope data was overwritten by metadata; the helper now uses distinct
`scope-before-report.json` / `scope-after-report.json` names. The corrected
`scope-audit-before` run is separately retained; this was not a source/test failure.

No accepted F-01..F-07 code defect remains intentionally deferred. Independent
re-review/acceptance belongs to Controller/reviewers; this author does not request
or assert it. Existing Q1/Q3 ingress, credential/TLS and key custody remain
Security/Platform/Database/SRE; Q2 immutable production inputs remain Product/
Finance/Entitlement/Backend. Production provider enrollment remains IVR/Security;
unavailable defaults are deliberate. R2 cooperating writer inventory and
noncooperating direct writers remain owning modules/Database/Backend; R7
coordinated PA25-before/exact-three→four rollout remains Database/SRE/Platform.
All other R1–R6 owners and constraints remain as preserved below. Real deployment,
telephony acceptance and hosted CI are not closed by these local tests.

### Current changed-source hashes (LF SHA256)

The old appendix hashes below describe the original frozen implementation only.
Current fix1 source pins are:

| Path | LF SHA256 |
| --- | --- |
| `.github/scripts/test_ci_validation.py` | `55ec865bd9682d370b905160a751e62c1a6d4d478b18c7ae3087e6206cd64944` |
| `.github/workflows/ci.yml` | `eed406b32e56ee5beb9cc658422b4f01f3143895532a637af381d8f1d27c8fa0` |
| `backend/src/main/java/com/onecall/core/activation_consent/internal/ivrconfirmation/JooqIvrActivationConfirmationRepository.java` | `52a38d43a06499b687ee276da40f117b45831682b7d3f3c9da7d3bafddf53ba9` |
| `backend/src/main/java/com/onecall/core/ivr/internal/activationconfirm/IvrActivationConfirmConfiguration.java` | `fa7e1e1f9bdc7461d8f5dbd8ac6f631fa485bc22aa78ca0352d67d5f06145786` |
| `backend/src/main/java/com/onecall/core/ivr/internal/activationconfirm/IvrActivationConfirmSemantics.java` | `7c837f3574d5937846c4e17e7040362d6d22d67e0cb0c9c2e85b924dd2ea9c65` |
| `backend/src/main/java/com/onecall/core/ivr/internal/activationconfirm/IvrActivationConfirmUnavailableProviders.java` | `ebf27b9ee20032aebeb5a4fa17359ad6e40a7d8595cc02353c10c679d344b504` |
| `backend/src/main/java/com/onecall/core/ivr/internal/activationconfirm/JooqIvrActivationConfirmRepository.java` | `335d2980c23bd738bab45b004127091158d31c73c50205f1f90c4b60ddbd072a` |
| `backend/src/main/java/com/onecall/core/ivr/internal/inboundresolve/IvrInboundDecisionCodec.java` | `24cf4b3d9d1fadd25e7ab6f00850e8094ece0e4a829e701806ce1b9ca612feed` |
| `backend/src/test/java/com/onecall/archtests/IvrActivationConfirmConfigurationTests.java` | `a552022052fd0e3cca32efda5ccf89fba4bee430fcc28b0215c87b243409c3b9` |
| `backend/src/test/java/com/onecall/archtests/IvrActivationConfirmWebTests.java` | `ff3b4704c3069fd78f72c8795059003e145b1e18e95eac01b91385c1fa85a680` |
| `backend/src/test/java/com/onecall/archtests/architecture/IvrActivationConfirmBoundaryTests.java` | `f3f18176cc8914d21500a643a4382275bd07669b9e691434bb0a356cd286b759` |
| `backend/src/test/java/com/onecall/archtests/container/IvrActivationConfirmConcurrencyIT.java` | `bdba6f0d73b51eb0d2ad2c7057f399c53cf8ae06335b35a4625c5b424c16c9a4` |
| `backend/src/test/java/com/onecall/archtests/container/IvrActivationConfirmIT.java` | `e3f932d81b8225ecb8bf4ed9db1271e32a96e1c21ec91c1bfab6d45bb4312860` |
| `backend/src/test/java/com/onecall/archtests/container/IvrActivationConfirmRollbackIT.java` | `0e061080133010c43ab11f8b9b1fc39a9dee7d7edd3431d7fee39093e9c52749` |
| `backend/src/test/java/com/onecall/core/activation_consent/internal/ivrconfirmation/IvrActivationConfirmationTests.java` | `739307c52b8a4fe4d33ff6ca4955bf15147631d10a3d7605f31e05e0a9c464ab` |
| `backend/src/test/java/com/onecall/core/ivr/internal/activationconfirm/IvrActivationConfirmCodecTests.java` | `0ac59de2edee355585857351df703c49cbcc5805cfa700043c4dbd595331fdbe` |
| `backend/src/test/java/com/onecall/core/ivr/internal/activationconfirm/IvrActivationConfirmSemanticsTests.java` | `842d966b84aaed3a980597fca5f2ebb5f44117b108941266bbf0fc4c87e76ca8` |
| `backend/src/test/java/com/onecall/core/ivr/internal/activationconfirm/JooqIvrActivationConfirmRepositoryTests.java` | `1147e74d8665f69128849f45bc43247197e6ef1fbfbcc1f7cfd2cd563fe56058` |

---

## Preserved original implementation evidence (historical)

# PA52 IVR activation-confirm foundation — S1 implementation evidence

## Scope and author status

This report records local author implementation and validation of ONECALL PA52
`PA52-ivr-activation-confirm-foundation` S1, continued from the authorized partial
work. It is not acceptance, a readiness determination, hosted CI evidence, a
production-ingress demonstration, a review request, or a gate transition.
Task label: `pa52-s1-implementation-retry8-gpt-20261222-185719`.
Execution crossed midnight: final commands dated December 23, 2026 are actual
Asia/Shanghai local timestamps, not December 22 results relabeled afterward.

Workspace: `/mnt/c/Users/Administrator/.codex/worktrees/pa52-ivr-activation-confirm-foundation/codex-call`.
Branch: `codex/pa52-ivr-activation-confirm-foundation`.
Unchanged HEAD: `54463faabb43522ef316736c5e8fd01b66ca2bc8`.
Accepted amendment: `5dbbfcb13eca7026e1f34245dd63fc4a57006193`.
Binding plan LF SHA256:
`885a1d8e2a93ff8b851ce1402028dc0847257db87c0904d1b268ecd95695f2bf`.
The final audit checks exactly 67 authored allowlisted paths: 30 existing paths,
21 new production Java paths, 15 new test/support Java paths, and this report.
The preexisting untracked `.codex` is excluded from task authorship and untouched.
Nothing is staged. The index SHA256 remains
`63db7cbccfe581104bf3521b4dbed6fe8381b7c7bd957826752c043e29a6c048`.

Evidence root throughout this report, abbreviated **E**, is
`/tmp/pa52-retry8-pBh4GqLK`. Logs are authentic command output and XML is emitted
by Maven/JUnit against the actual source and native PostgreSQL 16.16 containers;
no persistence mock, manufactured report XML, disabled container, skipped test,
or focused-XML substitution is used for final verification. Disposable Java
mutation drivers are additional negative diagnostics, not replacement tests.
Java is Temurin 21.0.13+9, Maven wrapper 3.9.9, Node 22.23.4 and Docker 29.1.3;
`continuation-environment.log` records versions and the initial index/HEAD pins.

## Delivered operation and B1–B5 closure

The exact confirmation endpoint uses the existing IVR authentication boundary,
closed JSON binding, explicit trusted key attestation, current policy/prompt
providers and the existing inbound datasource/transaction manager. Production
defaults remain unavailable rather than accepting test identities or invented
content. It appends IVR consent and inactive-to-active transition when eligible,
invokes the existing trial function, confirms the existing session, and selects
and freezes the next action under purpose `ACTIVATION_NEXT_ACTION`. It never
creates a replacement owner model, changes customer ownership, renews an
existing first trial, invents an allocation, or introduces new DDL/privileges.

| Finding | Delivered closure and local proof |
| --- | --- |
| B1 fixed Decision purpose | Authorized shared declaration represents both purposes while preserving the existing constructor and resolve envelope; codec/new unit tests and PA51 units/native tests prove purpose isolation. |
| B2 customer catch-all | Only the exact IVR activation-confirm path/method bypasses the customer boundary at the authorized seam; malformed/other routes, forged identity and both error-dispatch paths remain closed. Web/configuration and historical customer boundary tests run. |
| B3 seven live consumers | Finite `prePa52Source` composition precedes historical restoration, without dropping live consumers or changing their 53 identities. Explicit eight-class command includes item15's six methods: 59 total, no skips. |
| B4 item15/OQ-B | Exact prospective S7 and seven ordered hunks, the four direct live-workflow literal assertions and exact21 new-production-path composition remain enforced. Native positive and mutation negatives run; a disposable live diagnostic separately reverts each of four test literals and four workflow tokens. |
| B5 current risk | One bounded prepared, nonlocking `ivr_role` query on the already-held physical connection checks current binding OPEN risk before both replay forms and before effects; ordinary OPEN is generic409, uncertainty OPEN is503. No subject discovery or owner-seam expansion. |

The exact B5 SQL is:

```sql
SELECT EXISTS (SELECT 1 FROM subject_number.subject_risk_state WHERE caller_number_binding_id=? AND state='OPEN') AS risk_open
```

It is 126 UTF-8 bytes without newline, SHA256
`8ecacf085eee3bcdbf89567e013bb47dc2b99bb6fd1ccd0b3003658c938a8790`;
with LF, 127 bytes and
`6a54bee39c4e03bd610ce7b2808f208fc2e9449bc1c70d60446b0026a182cbb0`.
It binds the canonical current binding UUID, never subject/HMAC/event or a newest
risk surrogate. Identity → risk → replay → effects is enforced for fresh, same
event, alias replay and read-only reconciliation. The native role test verifies
no tuple lock from this query and the existing column-scoped SELECT authority;
foreign ungranted reads/writes fail with SQLSTATE42501. LF and disposable CRLF
sources pass the exact boundary. Independent missing binding, altered OPEN,
wrong identifier, newest-only/CLEARED logic, row-lock/ungranted-column, duplicate
foreign query, relocated query and missing witness/order variants fail the
boundary assertions. Query, connection, witness and cleanup failures are
technical unavailability, not a false no-risk answer.

## Owners, transactions and persisted integrity

The four exact safe SET memberships are `ivr_role`, `subject_number_role`,
`activation_consent_role`, `entitlement_metering_role`, with ADMIN=false,
INHERIT=false, SET=true and no extra/indirect authority. Startup and current
transactions both reject topology/credential drift. No second datasource,
foreign transaction manager or independent owner transaction is introduced.
Owner entry is MANDATORY, writable READ_COMMITTED with an actual Spring-bound
connection. Login, PID and transaction witnesses are checked across owner
switches; the actual confirmation execution listener observes all four roles,
one physical connection and one login/PID/txid identity, followed by restoration
to the login. Tests assert runtime PID/txid equality but do not print numeric
values; this report deliberately does not invent observed numbers.

Every owner returns to literal `ivr_role`; the IVR exit resets/restores the
connection. Wrong manager, read-only/autocommit/isolation/witness, SQL failure or
restoration failure poisons the transaction and fails503. Role-restoration faults
on successful and exceptional exits are injected in native rollback tests,
followed by pool-checkout/rollback assertions. Owners cannot write IVR tables;
IVR cannot directly write consent, activation, trial or balance owner tables.
Subject discovery and existing customer trial paths remain unchanged.

The V006 defect is corrected: `entitlement_grant.source_ref_id` must equal the
original `trial_grant.trial_policy_version_id`, not `trial_grant.id`. The owner
also checks original trial/grant/balance relationships, subject, source/type,
units, action/fingerprint when same-action, and immutable timestamps. Native
proof asserts source_ref_id=policy_version_id and source_ref_id!=trial.id;
attempted grant source-ref and original trial policy mutation fail with P0001,
and replay after disabling the original policy leaves complete original trial
and entitlement-grant row snapshots byte-identical. Unit corruption/relationship
variants cover invalid originals. Existing database FK/function/immutability
authority remains intact; no migration or constraint was changed to fit Java.

The ranked call/canonical-number/subject and parent/owner/idempotency protocol
is shared with resolve. Current clock, expiry and balance are sampled after
lock waits. Phase-B expected reservation denial rolls back only tentative
claim/link/debit/reservation; accepted activation, original trial and confirmed
session remain. POST_ACTIVATION denial refreshes the balance preview without
changing the selected original task or issuing a second reserve. Resolve's
existing single-preview behavior remains unchanged. SQL/owner/cipher/decision/
outbox/audit failures roll back the whole transaction. Named eligible unique
losers receive only the bounded whole-transaction retry; arbitrary23505,
23503/23514 and other technical failures are not expected business denials.

## HTTP, replay and uncertainty matrix

| Condition | Result and effect boundary |
| --- | --- |
| Missing/malformed trusted authentication or forged/audience-fallback identity | Existing frozen auth Problem; no confirmation SQL/effects or identity disclosure. |
| Structural JSON/UTF-8/schema/null/non-string/unknown/duplicate/size failure | Frozen422; closed binder runs after full-body authentication. |
| Blank/overlong string eventId | Frozen400; other closed-schema/decision/digest violations422. |
| Trusted explicit nonkey1 domain refusal |200 frozen domain decision; ACCEPT never implies an attested key. |
| Current content missing/stale/invalid but technically available |200 GUIDE_ACTIVATION / CONSENT_REQUIRED; no unauthorized consent/trial effects. |
| Missing/unavailable technical attestation/policy/crypto/provider or SQL/role/witness failure |503 sanitized Problem and no partial accepted effects. |
| Eligible fresh confirmation |200 committed ACTIVATION_NEXT_ACTION; every normal action shape and only actually backed reservation/callee fields. |
| Same event or new event with identical semantic fingerprint |200 original frozen decision, without renewal, second grant/transition/reservation/audit/outbox or extending cutoff. |
| Changed payload/trusted identity/current binding or ordinary writable/replay OPEN risk | Generic409, before replay disclosure and without accepted mutation. |
| Lost acknowledgement, proven eligible committed first-event with current identity/risk and intact decision | Read-only reconciliation200 for that original committed decision, no new mutation. |
| Lost acknowledgement with OPEN risk, absent/uncommitted/corrupt/inconclusive data or alias event |503; no inference from a writable retry and no automatic issuance. |

Absent, each RECYCLED/CONFLICT/MANUAL_REVIEW OPEN, each CLEARED, multiple OPEN
with partial clearance, both replay forms, clearance without renewal and live
lost-ack recheck are looped inside the fixed identities. Canonical-number then
subject serialization is tested in both writer orders for risk INSERT/OPEN/
CLEARED; suspension, binding revocation/rebind, task cancel/replace and current
organization/member/account authority also have both order observations.
Noncooperating direct writers remain R2, not a claimed database-trigger lock.

Native concurrency tests await actual PostgreSQL blocking and verify one task
claim/reciprocal call link/reservation and unique decision/consent/transition/
trial outcomes. Native named losers inspect PostgreSQL exception SQLSTATE23505
and constraint identity; noneligible23505/23503/23514 and lock/statement/connection
fault cases fail closed. Rollback tests compare real database snapshots, cover
phase-B savepoints, whole rollback, each restoration fault, committed first-event
lost-ack versus uncommitted/alias uncertainty, and redaction of persisted facts,
Problems, record strings and captured logs. Full callee exists only in the
authenticated encrypted dial payload, not ordinary snapshots/logs/facts.

## Inventory, inverse and runtime proof

Actual final source counts are production Java440, all main files467,
resources27, migrations24 and test Java306. Exactly94 new identities are the
unchanged plan9×6 unit plus4×10 native identities, listed in the generated
appendix and compared against real source. Final fresh XML is unit177 classes /
1532 methods plus IT69 /984, aggregate246 /2516 with zero failures/errors/skips.
Source annotation count2517 includes the historical nonexecuted annotation
accounted for by the exact inventory checker; it is not claimed as2517 executed
tests. POM has69 exact native class includes; Python helper has91 tests. The
actual workflow inventory body proves source=CI=POM=fresh XML exact sets and
unchanged historical subsets, not merely matching totals.

All30 existing-path inverse round trips, every ordered hunk/stage, and32
predecessor/control witnesses are authenticated in
`complete-source-manifest.json`; its SHA256 and full file/hunk tables follow.
There are63 implementation hunks. All historical PA51/past pins and identity
sets remain, including ALLOWLIST114/NEW_MAIN27/INVERSES6. New production registry
has exactly21 complete LF hashes. Boundary assertions reject missing/duplicate/
extra/wrong-path registries, drifted historical bytes, third state, mixed state,
wrong order/stage/hunk and altered new paths; positive LF/CRLF and native
downstream OQ-B composition run in the full suite.

Item15 retains exactly the accepted S0
`9bd0224087601de6f8c7d3fbda71060fe1475fa706e2cb35a7215b63dc3db330`
and S7
`e29dfe4c22ae809b26aa3f40c72af057dc4e0e9b893a3f075504c81a6d1b5663`.
Its seven stage/hunk pairs are explicitly in the appendices. The B4 live
diagnostic in `b4-live-probes.json` and
`b4-final3-corrected-driver.log` records baseline0, four independent test-literal
reversions1, four workflow-token reversions1, restored0, with exact failing
token diagnostic. Only disposable `/tmp` copies are mutated; no repository
workflow is briefly left in a tampered state.

After final clean verification, actual decoded full-runtime bodies3/4/5 execute
with `bash -euo pipefail -s`, using the exact decoded bytes on stdin. This is a
transport deviation from the plan's example `bash -c` only: argv exceeded the
OS ARG_MAX limit. Body bytes, working directory and error semantics are kept;
`final-runtime-bodies.json` records command/cwd/start/end/exit/body/log hashes.
Body3 proves inventories; body4 boots the actual repackaged JAR in default and
web modes and runs HTTP probes; body5 checks extracted dependency/class/resource/
packaged-migration/firewall inventories and positive/negative dependency probes.
PA11 firewall reports baseline37/34, SSM72/65, counterparts64, dependency-only8,
packager1, deltas35/0 and31/0 and116 adversarial probes. Test adapters/fake policy/
SDK/secret-file leaks fail, while legitimate unavailable production providers
pass. This is local JAR evidence, not production ingress enrollment.

The first body5 run exposed preexisting CRLF V024 checkout/resource bytes. Its
raw SHA256 is `c79d0281e9d99e4c32d2621276d7109aa22f68b10eb87dcf9af0e4895f90fcd5`;
the unchanged LF pin is
`5e2f224d9bbae17532e4722fc08fdd31e2269e57d345c680202f64e4eb8ae006`.
Only the authorized workflow hash input now CRLF→LF normalizes like V023;
packaged bytes still must equal source bytes exactly. Helper body-hash pin and
finite inverse were refreshed. No migration bytes, Flyway checksum/history,
function, grant, role, V025, OpenAPI, docs16 or PA25 SQL were edited. The failed
run is preserved in `first-runtime-body-5-failed.log` and
`first-runtime-bodies.json`, rather than relabeled as a pass.

## PA25 and documentation reconciliation

The pre-provisioning PA25 SQL remains frozen. Native
`ProductionDatabaseIdentityProvisioningIT` runs all20 cases in the full suite;
the new least-privilege class separately proves rejection of both post-cutover
three- and four-membership topologies by PA25 check/apply. Removing the sole
added activation role rejects startup, and restoring exactly ADMIN=false /
INHERIT=false / SET=true admits startup. This is test-database provisioning
evidence, not permission to run the old exact-three script after PA52 cutover.

The README adds the PA52 operation/owner/role/error/risk/uncertainty/current-count
overlay while preserving historical PA51 sections. The PA25 runbook adds
before-provisioning evidence, exact single-edge three→four enrollment,
startup/current-transaction validation, writer coordination and drained rollback
sequencing; it does not change provisioning SQL. docs14 §9.11 narrowly
reconciles the owner seam, risk authority and existing schema. Existing A2/A3/
A4/A5 exact commands pass after the authorized docs14 LF reconciliation; first
CRLF/mixed-EOL parser failures and HEAD-doc diagnostics remain captured, not
hidden by changing frozen models or fixtures.

## Preserved failed, blocked and partial attempts

The previous blocked report is preserved verbatim as
`E/previous-blocked-report.md`; it was not rewritten into retrospective success.
All failures below remain distinct from the final fresh results.

| Attempt/evidence root | Actual outcome and disposition |
| --- | --- |
| `/tmp/pa52-s1-20261221-purpose-blocker-lhoBiX` | Initial B1 purpose contradiction; initial probe compile omitted dependencies, subsequent real fixed-purpose probe failed intentionally; scope helper syntax/raw-vs-LF mistakes were corrected and retained. No S1 native success then. |
| `/tmp/pa52-s1-retry1-customer-boundary-3tJtv4B8` | B2 global customer filter contradiction; subsequently authorized scope amendment, not an infrastructure fault. |
| `/tmp/pa52-s1-retry2-preflight-9iWdMwzh` | B3 live-consumer authority gap; later exact seven consumers added by amendment. |
| `/tmp/pa52-s1-retry3-risk-preflight-G7EoF5pE` | B5 bounded-risk-query authority gap; standalone PG probe was not confirmation native coverage. |
| `/tmp/pa52-s1-retry4-selector-preflight-PMUwx4yg` | Incomplete preflight; no accepted B6 invented here. |
| `/tmp/pa52-s1-retry5-20261222-EynMC3e0` | Two partial edits then tool-routing stop; no completed implementation or verification. |
| `/tmp/pa52-s1-retry6-20261222-cYYxS9` | Incomplete tool-routing attempt, not completed verification. |
| `/tmp/pa52-s1-retry7-20261222-tAFKPeFz` |60 partial paths and native confirmation HTTP500/source-ref defect; repaired in this continuation and retested. |
| E early Python/focused/native attempts | Helper expectations/inverses, HTTP exception mapping, policy/source-ref validation, stale POST_ACTIVATION preview, role/savepoint cleanup and unique/technical distinctions were iterated; all original logs retained. |
| E `units-batch-*`, `units-final-clean`, `units-fixed-clean`, `diagnostic*` | Inverse/path/live-consumer failures and disposable diagnostic compile errors; explicit corrected live59, PA5154 and new-unit54 passes retained. |
| E `native-first`, `native-second`, `native-all`, `native-latest`, `native-four-retry`, `native-four-final`, `final-four-native` | Partial/reduced/failed exploratory commands are not claimed as required final native verification. Their exact flags and exits are listed in the command appendix. |
| E `role-final.log`, `role-final2.log`, `role-final3.log` | Stale compiled test-class diagnostics failed before fresh compilation; final targeted role test passed, followed by complete native runs. |
| E `full-clean-final.log` | Legacy resolve selector double-preview expectation failed; fixed the conditional POST_ACTIVATION refresh, preserving resolve's behavior; later clean full runs succeed. |
| E `full-clean-final2` and `full-clean-final3` | Genuine full native successes, retained separately; final2 preceded the workflow CRLF fix, final3 followed it. Final required explicit unit/focused commands and a later fresh full run are not substituted with these logs. |
| E runtime extraction | Initial ARG_MAX transport failure and first body5 CRLF-hash assertion failure preserved; exact stdin bodies rerun successfully. |
| E final evidence helpers | First B4 rerun had PATH missing `apply_patch`; first deferred-run wrapper had PATH missing `rg` and was terminated before Maven started, then corrected using grep. Disposable complete-manifest regex initially truncated nested Changes and failed its own stage assertion; corrected full-line parsing verifies all30/63/32/94. None mutated task source or authentic XML. |

An earlier progress message suspected the slow existing
EvidenceRoleIvrAssociationAclIT was hung and said it would be stopped. The
attempted stdin interrupt was rejected because stdin was closed: no interrupt
was sent. The update was corrected and the test/run completed successfully.
This is not an infrastructure blocker or an interrupted full run.
Initial read/status commands and a few wrong-cwd/nonexistent-path reads remain
in the CLI transcript without invented per-command timestamps. Aggregate
metadata labels are not claimed to contain instrumentation they never recorded.
The generated command appendix includes every retained `.meta` entry and
hashes the logs; structured JSON inventories record the additional command sets.

## Residual owners and external-action boundary

| Residual | Owner / return destination |
| --- | --- |
| Q1 real ingress/body/service/node/DTMF attribution and nonce/security windows | IVR/Security/Platform; later ingress enrollment/integration acceptance. Test adapters do not close it. |
| Q2 approved prompt/consent/trial/allocation bounds and cutoff content | Product/Finance/Entitlement with IVR/Backend; explicit approved deployment inputs. Missing content is consent-required; unavailable technical providers503. |
| Q3 credential/TLS/pg_hba and independent HMAC/D06/D08 custody/history | Security/Database/SRE; deployment/key-readiness runbook. Four roles are trusted backend authority, not an arbitrary-code sandbox. |
| R1 B-leg/durable redial/recording acceptance | IVR/Telephony; separate real-line work unit. |
| R2 complete cooperating lifecycle/task/call/risk writers | Owning modules and Database/Backend; writer inventory and both-order release concurrency acceptance, including canonical-number→subject risk protocol. Direct noncooperating writers remain a risk. |
| R3 exact inverse/inventory/native maintenance | Backend/CI/Controller; author evidence now present locally, independent review and future maintenance remain separate. Any unlisted write/native mismatch returns to plan. |
| R4 historical protocol/acceptance drift | Protocol/Data and Acceptance/spec owners; separate accepted-spec maintenance; frozen models/fixtures unchanged. |
| R5 uncertain alias/decryption-key limitation | Backend/Database/Security/SRE; operational reconciliation readiness. Inconclusive alias503 is intentional. |
| R6 callerless direct-writer completeness | Backend/IVR/Database/SRE; unchanged PA51 diagnostic/writer gate, no repair or weakening in this operation. |
| R7 coordinated exact-three→four rollout | Database/SRE/Platform with Backend; PA25-before evidence, single-edge cutover, startup/current-tx proof and drained rollback. |

No new path authority or unresolved implementation blocker is asserted. The
documented extraction transport and CRLF hash-input reconciliation are explicit
deviations, not historical repinning or schema expansion. No subagent, code
review, stage, commit, push, PR, merge, approval, readiness/reviewer request,
external comment or branch deletion was performed. Control/plan/fix/review
artifacts are unchanged. Stop is at local S1 author implementation/evidence;
all gate transitions and external actions remain outside this task.

## Final command and integrity appendices
Report assembled at 2026-12-23T04:42:54.976646+08:00. The scope audit before this report records66 authored paths; applying this final report makes67. `final-scope-after-report.json` and its log record the post-report audit/report hash externally to avoid a self-hash.

### Required command results

All Maven commands below run from workspace `backend`; Python/OpenAPI/extraction/audit commands run from workspace root unless their metadata specifies the decoded body working directory. Each `.meta` and structured JSON contains the original exact command/cwd/start/end/exit; log digests are in the evidence ledger.
| Evidence label | Start (local +08:00) | End | Exit | Interpretation |
| --- | --- | --- | --- | --- |
| `final-new-units` | 2026-12-22T20:06:40+08:00 | 2026-12-22T20:07:15+08:00 | 0 | new9/54 |
| `final-item15-b3` | 2026-12-22T20:07:16+08:00 | 2026-12-22T20:08:00+08:00 | 0 | explicit item15+B3 eight/59 |
| `units-fixed-pa51` | 2026-12-22T19:54:55+08:00 | 2026-12-22T19:55:31+08:00 | 0 | unchanged PA51 nine/54 |
| `final4-clean-unit` | 2026-12-23T02:06:17+08:00 | 2026-12-23T02:13:34+08:00 | 0 | clean unfiltered177/1532 |
| `final4-focused-native` | 2026-12-23T02:13:35+08:00 | 2026-12-23T02:37:42+08:00 | 0 | explicit four PG16 IT/40, plus unfiltered units1532 |
| `full-clean-final2` | 2026-12-22T21:54:08+08:00 | 2026-12-22T23:57:01+08:00 | 0 | earlier clean full1532+984; before workflow reconciliation |
| `full-clean-final3` | 2026-12-23T00:03:33+08:00 | 2026-12-23T02:06:05+08:00 | 0 | clean full1532+984 after reconciliation |
| `full-clean-final4` | 2026-12-23T02:37:42+08:00 | 2026-12-23T04:39:45+08:00 | 0 | FINAL fresh clean full177/1532+69/984 |
| `final-openapi-ci` | 2026-12-22T20:08:05+08:00 | 2026-12-22T20:09:45+08:00 | 0 | unchanged npm ci |
| `final-openapi-check` | 2026-12-22T20:09:45+08:00 | 2026-12-22T20:11:03+08:00 | 0 | unchanged check:s3 |

Exact final commands:

```bash
./mvnw -B -ntp clean test
./mvnw -B -ntp -Pcontainer-smoke -Dit.test=IvrActivationConfirmIT,IvrActivationConfirmConcurrencyIT,IvrActivationConfirmRollbackIT,IvrActivationConfirmRoleLeastPrivilegeIT verify
./mvnw -B -ntp -Pcontainer-smoke clean verify
```

Python91 final success is recorded in `final3-python.log` (2026-12-23T00:09:54+08:00 to00:09:56+08:00, exit0). OpenAPI installs/checks and the final Python test do not change frozen API inputs or lockfiles. The actual final-runtime body results are:

| Body | SHA256 | Exit | Start / end |
| --- | --- | --- | --- |
| 3 | `ef5a519aaf478e653449de1738069071ec21e7d8cf1c73f8b730aa9c70aba56f` | 0 | 2026-12-23T04:40:16.979654+08:00 / 2026-12-23T04:40:21.933232+08:00 |
| 4 | `c1295f0bfe96ae7a9fcbc4fc63b05d0e1e6a7a7bbaad32f4ba310e237cfe8d23` | 0 | 2026-12-23T04:40:21.933663+08:00 / 2026-12-23T04:40:36.822112+08:00 |
| 5 | `6bda4b97c06ace9c31d688323836989a375cd9273678e67e2e9f0c6d91183676` | 0 | 2026-12-23T04:40:36.822400+08:00 / 2026-12-23T04:40:46.084628+08:00 |

The final report itself changes no executable source after this fresh verification. `final-audit-before-report.log` records command/cwd/start/end/exit and final inventory; `final-audit-after-report.log` repeats scope/index/history/diff/XML checks after report authoring.

### All retained command metadata, including failures

The following metadata retains failed and exploratory flags (including earlier reduced diagnostics); presentation removes only trailing whitespace, while original files and hashes retain exact bytes. They are not treated as the required full verification. Where metadata only names an aggregate operation, individual commands are in its associated structured JSON/log, not inferred here.

`contracts.meta`:

```text
cwd=/mnt/c/Users/Administrator/.codex/worktrees/pa52-ivr-activation-confirm-foundation/codex-call
start=2026-12-22T19:17:17+08:00
command=node/npm OpenAPI and unchanged fast-contracts bodies
end=2026-12-22T19:19:34+08:00
exit=0
```

`diagnostic-fixed.meta`:

```text
cwd=/mnt/c/Users/Administrator/.codex/worktrees/pa52-ivr-activation-confirm-foundation/codex-call
start=2026-12-22T19:45:23+08:00
command=javac five latest test sources into /tmp; reflection boundary diagnostic (no XML)
end=2026-12-22T19:45:29+08:00
exit=0
```

`diagnostic.meta`:

```text
cwd=/mnt/c/Users/Administrator/.codex/worktrees/pa52-ivr-activation-confirm-foundation/codex-call
start=2026-12-22T19:43:03+08:00
command=javac latest five test sources into /tmp then reflection boundary diagnostic (no XML)
end=2026-12-22T19:43:07+08:00
exit=1
```

`final-four-native.meta`:

```text
cwd=/mnt/c/Users/Administrator/.codex/worktrees/pa52-ivr-activation-confirm-foundation/codex-call/backend
start=2026-12-22T20:08:00+08:00
command=./mvnw -B -ntp -Pcontainer-smoke -Dit.test=IvrActivationConfirmIT\,IvrActivationConfirmConcurrencyIT\,IvrActivationConfirmRollbackIT\,IvrActivationConfirmRoleLeastPrivilegeIT verify
end=2026-12-22T20:32:56+08:00
exit=1
```

`final-item15-b3.meta`:

```text
cwd=/mnt/c/Users/Administrator/.codex/worktrees/pa52-ivr-activation-confirm-foundation/codex-call/backend
start=2026-12-22T20:07:16+08:00
command=./mvnw -B -ntp -Dtest=IvrInboundResolveBoundaryTests\,OperationsCatalogVersionBoundaryTests\,OperationsCatalogDraftBoundaryTests\,CustomerOrderCreationBoundaryTests\,CustomerOrderReadBoundaryTests\,OperationsTrialPolicyWriteBoundaryTests\,CustomerOutboundCallTaskBoundaryTests\,EvidenceRoleIvrAssociationAclBoundaryTests test
end=2026-12-22T20:08:00+08:00
exit=0
```

`final-new-units.meta`:

```text
cwd=/mnt/c/Users/Administrator/.codex/worktrees/pa52-ivr-activation-confirm-foundation/codex-call/backend
start=2026-12-22T20:06:40+08:00
command=./mvnw -B -ntp -Dtest=IvrActivationConfirmWebTests\,IvrActivationConfirmConfigurationTests\,IvrActivationConfirmBoundaryTests\,IvrActivationConfirmSemanticsTests\,IvrActivationConfirmServiceTests\,JooqIvrActivationConfirmRepositoryTests\,IvrActivationConfirmCodecTests\,IvrActivationConfirmationTests\,IvrActivationTrialTests test
end=2026-12-22T20:07:15+08:00
exit=0
```

`final-openapi-check.meta`:

```text
cwd=/mnt/c/Users/Administrator/.codex/worktrees/pa52-ivr-activation-confirm-foundation/codex-call
start=2026-12-22T20:09:45+08:00
command=npm --prefix api/openapi run check:s3
end=2026-12-22T20:11:03+08:00
exit=0
```

`final-openapi-ci.meta`:

```text
cwd=/mnt/c/Users/Administrator/.codex/worktrees/pa52-ivr-activation-confirm-foundation/codex-call
start=2026-12-22T20:08:05+08:00
command=npm --prefix api/openapi ci
end=2026-12-22T20:09:45+08:00
exit=0
```

`final-python.meta`:

```text
cwd=/mnt/c/Users/Administrator/.codex/worktrees/pa52-ivr-activation-confirm-foundation/codex-call
start=2026-12-22T20:08:03+08:00
command=python3 -B -m unittest discover -s .github/scripts -p test_ci_validation.py
end=2026-12-22T20:08:05+08:00
exit=0
```

`final4-clean-unit.meta`:

```text
cwd=/mnt/c/Users/Administrator/.codex/worktrees/pa52-ivr-activation-confirm-foundation/codex-call/backend
start=2026-12-23T02:06:17+08:00
command=./mvnw -B -ntp clean test
end=2026-12-23T02:13:34+08:00
exit=0
```

`final4-focused-native.meta`:

```text
cwd=/mnt/c/Users/Administrator/.codex/worktrees/pa52-ivr-activation-confirm-foundation/codex-call/backend
start=2026-12-23T02:13:35+08:00
command=./mvnw -B -ntp -Pcontainer-smoke -Dit.test=IvrActivationConfirmIT\,IvrActivationConfirmConcurrencyIT\,IvrActivationConfirmRollbackIT\,IvrActivationConfirmRoleLeastPrivilegeIT verify
end=2026-12-23T02:37:42+08:00
exit=0
```

`focused.meta`:

```text
cwd=/mnt/c/Users/Administrator/.codex/worktrees/pa52-ivr-activation-confirm-foundation/codex-call/backend
start=2026-12-22T18:59:35+08:00
command=./mvnw -B -ntp -Dtest=IvrActivation*Tests,JooqIvrActivationConfirmRepositoryTests test
end=2026-12-22T19:00:07+08:00
exit=1
```

`full-clean-final.meta`:

```text
cwd=/mnt/c/Users/Administrator/.codex/worktrees/pa52-ivr-activation-confirm-foundation/codex-call/backend
start=2026-12-22T21:38:00+08:00
command=./mvnw -B -ntp -Pcontainer-smoke clean verify
end=2026-12-22T21:45:30+08:00
exit=1
```

`full-clean-final2.meta`:

```text
cwd=/mnt/c/Users/Administrator/.codex/worktrees/pa52-ivr-activation-confirm-foundation/codex-call/backend
start=2026-12-22T21:54:08+08:00
command=./mvnw -B -ntp -Pcontainer-smoke clean verify
end=2026-12-22T23:57:01+08:00
exit=0
```

`full-clean-final3.meta`:

```text
cwd=/mnt/c/Users/Administrator/.codex/worktrees/pa52-ivr-activation-confirm-foundation/codex-call/backend
start=2026-12-23T00:03:33+08:00
command=./mvnw -B -ntp -Pcontainer-smoke clean verify
end=2026-12-23T02:06:05+08:00
exit=0
```

`full-clean-final4.meta`:

```text
cwd=/mnt/c/Users/Administrator/.codex/worktrees/pa52-ivr-activation-confirm-foundation/codex-call/backend
start=2026-12-23T02:37:42+08:00
command=./mvnw -B -ntp -Pcontainer-smoke clean verify
end=2026-12-23T04:39:45+08:00
exit=0
```

`latest-compile.meta`:

```text
cwd=/mnt/c/Users/Administrator/.codex/worktrees/pa52-ivr-activation-confirm-foundation/codex-call/backend
start=2026-12-22T19:28:59+08:00
command=./mvnw -B -ntp -DskipTests test-compile
end=2026-12-22T19:30:21+08:00
exit=0
```

`native-all.meta`:

```text
cwd=/mnt/c/Users/Administrator/.codex/worktrees/pa52-ivr-activation-confirm-foundation/codex-call/backend
start=2026-12-22T19:13:24+08:00
command=./mvnw -B -ntp -Pcontainer-smoke -Dtest=IvrActivationTrialTests -Dit.test=IvrActivationConfirm*IT verify
end=2026-12-22T19:26:58+08:00
exit=1
```

`native-first.meta`:

```text
cwd=/mnt/c/Users/Administrator/.codex/worktrees/pa52-ivr-activation-confirm-foundation/codex-call/backend
start=2026-12-22T19:03:08+08:00
command=./mvnw -B -ntp -Pcontainer-smoke -DskipUnitTests -Dit.test=IvrActivationConfirmIT verify
end=2026-12-22T19:09:36+08:00
exit=1
```

`native-four-final.meta`:

```text
cwd=/mnt/c/Users/Administrator/.codex/worktrees/pa52-ivr-activation-confirm-foundation/codex-call/backend
start=2026-12-22T21:02:08+08:00
command=failsafe four native final
end=2026-12-22T21:19:49+08:00
exit=1
```

`native-four-retry.meta`:

```text
cwd=/mnt/c/Users/Administrator/.codex/worktrees/pa52-ivr-activation-confirm-foundation/codex-call/backend
start=2026-12-22T20:36:19+08:00
command=./mvnw -B -ntp -Pcontainer-smoke -Dit.test=IvrActivationConfirmIT\,IvrActivationConfirmConcurrencyIT\,IvrActivationConfirmRollbackIT\,IvrActivationConfirmRoleLeastPrivilegeIT failsafe:integration-test failsafe:verify
end=2026-12-22T20:53:39+08:00
exit=1
```

`native-latest.meta`:

```text
cwd=/mnt/c/Users/Administrator/.codex/worktrees/pa52-ivr-activation-confirm-foundation/codex-call/backend
start=2026-12-22T19:31:54+08:00
command=./mvnw -B -ntp -Pcontainer-smoke -Dtest=IvrActivationTrialTests -Dit.test=IvrActivationConfirm*IT verify
end=2026-12-22T19:47:04+08:00
exit=1
```

`native-second.meta`:

```text
cwd=/mnt/c/Users/Administrator/.codex/worktrees/pa52-ivr-activation-confirm-foundation/codex-call/backend
start=2026-12-22T19:08:33+08:00
command=./mvnw -B -ntp -Pcontainer-smoke -Dtest=IvrActivationTrialTests -Dit.test=IvrActivationConfirmIT verify
end=2026-12-22T19:12:49+08:00
exit=1
```

`path-fixed-focused.meta`:

```text
cwd=/mnt/c/Users/Administrator/.codex/worktrees/pa52-ivr-activation-confirm-foundation/codex-call/backend
start=2026-12-22T20:05:26+08:00
command=./mvnw -B -ntp -Dtest=IvrActivationConfirmBoundaryTests\,OperationsIvrSessionReadBoundaryTests\,OperationsOrderReadBoundaryTests test
end=2026-12-22T20:06:36+08:00
exit=0
```

`python-fixed.meta`:

```text
cwd=/mnt/c/Users/Administrator/.codex/worktrees/pa52-ivr-activation-confirm-foundation/codex-call
start=2026-12-22T19:25:34+08:00
command=python3 -B -m unittest discover -s .github/scripts -p test_ci_validation.py
end=2026-12-22T19:25:36+08:00
exit=0
```

`python.meta`:

```text
cwd=/mnt/c/Users/Administrator/.codex/worktrees/pa52-ivr-activation-confirm-foundation/codex-call
start=2026-12-22T19:14:23+08:00
command=python3 -m unittest discover -s .github/scripts -p test_ci_validation.py -v
end=2026-12-22T19:14:28+08:00
exit=1
```

`selector-units.meta`:

```text
cwd=/mnt/c/Users/Administrator/.codex/worktrees/pa52-ivr-activation-confirm-foundation/codex-call/backend
start=2026-12-22T20:55:18+08:00
command=./mvnw -B -ntp -Dtest=IvrActivationConfirmWebTests,IvrActivationConfirmConfigurationTests,IvrActivationConfirmBoundaryTests,IvrActivationConfirmSemanticsTests,IvrActivationConfirmServiceTests,JooqIvrActivationConfirmRepositoryTests,IvrActivationConfirmCodecTests,IvrActivationConfirmationTests,IvrActivationTrialTests test
end=2026-12-22T20:56:56+08:00
exit=1
```

`units-batch-focused.meta`:

```text
cwd=/mnt/c/Users/Administrator/.codex/worktrees/pa52-ivr-activation-confirm-foundation/codex-call/backend
start=2026-12-22T19:49:07+08:00
command=./mvnw -B -ntp -Dtest=IvrActivation\*Tests\,JooqIvrActivationConfirmRepositoryTests test
end=2026-12-22T19:50:15+08:00
exit=0
```

`units-batch-item15-b3.meta`:

```text
cwd=/mnt/c/Users/Administrator/.codex/worktrees/pa52-ivr-activation-confirm-foundation/codex-call/backend
start=2026-12-22T19:50:16+08:00
command=./mvnw -B -ntp -Dtest=IvrInboundResolveBoundaryTests\,OperationsCatalogVersionBoundaryTests\,OperationsCatalogDraftBoundaryTests\,CustomerOrderCreationBoundaryTests\,CustomerOrderReadBoundaryTests\,OperationsTrialPolicyWriteBoundaryTests\,CustomerOutboundCallTaskBoundaryTests\,EvidenceRoleIvrAssociationAclBoundaryTests test
end=2026-12-22T19:50:57+08:00
exit=1
```

`units-batch.meta`:

```text
cwd=/mnt/c/Users/Administrator/.codex/worktrees/pa52-ivr-activation-confirm-foundation/codex-call/backend
start=2026-12-22T19:49:07+08:00
command=PA52 focused; explicit eight-class item15/B3; unchanged PA51 focused; clean unfiltered unit
end=2026-12-22T19:50:58+08:00
exit=1
```

`units-final-clean.meta`:

```text
cwd=/mnt/c/Users/Administrator/.codex/worktrees/pa52-ivr-activation-confirm-foundation/codex-call/backend
start=2026-12-22T19:57:23+08:00
command=./mvnw -B -ntp clean test
end=2026-12-22T20:04:52+08:00
exit=1
```

`units-fixed-clean.meta`:

```text
cwd=/mnt/c/Users/Administrator/.codex/worktrees/pa52-ivr-activation-confirm-foundation/codex-call/backend
start=2026-12-22T19:55:31+08:00
command=./mvnw -B -ntp clean test
end=2026-12-22T19:56:14+08:00
exit=1
```

`units-fixed-item15-b3.meta`:

```text
cwd=/mnt/c/Users/Administrator/.codex/worktrees/pa52-ivr-activation-confirm-foundation/codex-call/backend
start=2026-12-22T19:53:38+08:00
command=./mvnw -B -ntp -Dtest=IvrInboundResolveBoundaryTests\,OperationsCatalogVersionBoundaryTests\,OperationsCatalogDraftBoundaryTests\,CustomerOrderCreationBoundaryTests\,CustomerOrderReadBoundaryTests\,OperationsTrialPolicyWriteBoundaryTests\,CustomerOutboundCallTaskBoundaryTests\,EvidenceRoleIvrAssociationAclBoundaryTests test
end=2026-12-22T19:54:54+08:00
exit=0
```

`units-fixed-pa51.meta`:

```text
cwd=/mnt/c/Users/Administrator/.codex/worktrees/pa52-ivr-activation-confirm-foundation/codex-call/backend
start=2026-12-22T19:54:55+08:00
command=./mvnw -B -ntp -Dtest=IvrInboundResolveWebTests\,IvrInboundResolveConfigurationTests\,IvrInboundResolveBoundaryTests\,IvrInboundResolveServiceTests\,IvrInboundResolveSemanticsTests\,IvrInboundDecisionCodecTests\,JooqIvrInboundResolveRepositoryTests\,IvrSubjectIdentityTests\,IvrCallUsageReservationTests test
end=2026-12-22T19:55:31+08:00
exit=0
```

`fast-contracts.json` exact commands and exits:

```text
{
  "index": 3,
  "command": "node protocol/ivr/validate.mjs --stage s3 \\\n  --model protocol/ivr/v1/ivr-protocol-v1.json \\\n  --fixtures protocol/ivr/v1/fixtures \\\n  --spec docs/16-production-ivr-protocol-spec.md \\\n  --a1-bundle tmp/openapi-client/onecall-v1.bundle.json \\\n  --a0 docs/14-production-data-model-and-flyway-schema-spec.md\n",
  "cwd": "/mnt/c/Users/Administrator/.codex/worktrees/pa52-ivr-activation-confirm-foundation/codex-call",
  "start": "2026-12-22T19:21:11.012324+08:00",
  "end": "2026-12-22T19:21:11.149795+08:00",
  "exit": 1,
  "log": "/tmp/pa52-retry8-pBh4GqLK/fast-contracts-3.log"
}
```

```text
{
  "index": 4,
  "command": "node security/validate.mjs --stage s3 \\\n  --model security/v1/security-design-v1.json \\\n  --fixtures security/v1/fixtures \\\n  --spec docs/17-production-security-design-spec.md \\\n  --a1-bundle tmp/openapi-client/onecall-v1.bundle.json \\\n  --a0 docs/14-production-data-model-and-flyway-schema-spec.md \\\n  --a2-model protocol/ivr/v1/ivr-protocol-v1.json \\\n  --a2-fixtures protocol/ivr/v1/fixtures\n",
  "cwd": "/mnt/c/Users/Administrator/.codex/worktrees/pa52-ivr-activation-confirm-foundation/codex-call",
  "start": "2026-12-22T19:21:11.149852+08:00",
  "end": "2026-12-22T19:21:11.294140+08:00",
  "exit": 0,
  "log": "/tmp/pa52-retry8-pBh4GqLK/fast-contracts-4.log"
}
```

```text
{
  "index": 5,
  "command": "node deployment/capacity/validate.mjs --stage s2 \\\n  --template deployment/capacity/inputs.template.json \\\n  --fixtures deployment/capacity/fixtures\n",
  "cwd": "/mnt/c/Users/Administrator/.codex/worktrees/pa52-ivr-activation-confirm-foundation/codex-call",
  "start": "2026-12-22T19:21:11.294188+08:00",
  "end": "2026-12-22T19:21:11.662871+08:00",
  "exit": 0,
  "log": "/tmp/pa52-retry8-pBh4GqLK/fast-contracts-5.log"
}
```

```text
{
  "index": 6,
  "command": "node acceptance/validate.mjs --stage s1 \\\n  --matrix acceptance/v1/acceptance-matrix-v1.json \\\n  --doc docs/19-production-acceptance-matrix.md \\\n  --fixtures acceptance/fixtures \\\n  --a0 docs/14-production-data-model-and-flyway-schema-spec.md \\\n  --a1-bundle tmp/openapi-client/onecall-v1.bundle.json \\\n  --a2-model protocol/ivr/v1/ivr-protocol-v1.json \\\n  --a2-fixtures protocol/ivr/v1/fixtures \\\n  --a3-model security/v1/security-design-v1.json \\\n  --a3-fixtures security/v1/fixtures \\\n  --a4-calc deployment/capacity/calc.mjs \\\n  --a4-fixtures deployment/capacity/fixtures\n",
  "cwd": "/mnt/c/Users/Administrator/.codex/worktrees/pa52-ivr-activation-confirm-foundation/codex-call",
  "start": "2026-12-22T19:21:11.662918+08:00",
  "end": "2026-12-22T19:21:11.842902+08:00",
  "exit": 2,
  "log": "/tmp/pa52-retry8-pBh4GqLK/fast-contracts-6.log"
}
```

```text
{
  "index": 7,
  "command": "node acceptance/validate.mjs --stage s2 \\\n  --matrix acceptance/v1/acceptance-matrix-v1.json \\\n  --doc docs/19-production-acceptance-matrix.md \\\n  --fixtures acceptance/fixtures \\\n  --a0 docs/14-production-data-model-and-flyway-schema-spec.md \\\n  --a1-bundle tmp/openapi-client/onecall-v1.bundle.json \\\n  --a2-model protocol/ivr/v1/ivr-protocol-v1.json \\\n  --a2-fixtures protocol/ivr/v1/fixtures \\\n  --a3-model security/v1/security-design-v1.json \\\n  --a3-fixtures security/v1/fixtures \\\n  --a4-calc deployment/capacity/calc.mjs \\\n  --a4-fixtures deployment/capacity/fixtures \\\n  --check-doc-links\n",
  "cwd": "/mnt/c/Users/Administrator/.codex/worktrees/pa52-ivr-activation-confirm-foundation/codex-call",
  "start": "2026-12-22T19:21:11.842949+08:00",
  "end": "2026-12-22T19:21:12.019617+08:00",
  "exit": 2,
  "log": "/tmp/pa52-retry8-pBh4GqLK/fast-contracts-7.log"
}
```

`fast-contracts-lf.json` exact commands and exits:

```text
{
  "command": "node protocol/ivr/validate.mjs --stage s3 \\\n  --model protocol/ivr/v1/ivr-protocol-v1.json \\\n  --fixtures protocol/ivr/v1/fixtures \\\n  --spec docs/16-production-ivr-protocol-spec.md \\\n  --a1-bundle tmp/openapi-client/onecall-v1.bundle.json \\\n  --a0 docs/14-production-data-model-and-flyway-schema-spec.md\n",
  "cwd": "/mnt/c/Users/Administrator/.codex/worktrees/pa52-ivr-activation-confirm-foundation/codex-call",
  "start": "2026-12-22T19:45:17.172030+08:00",
  "end": "2026-12-22T19:45:17.305959+08:00",
  "exit": 0,
  "log": "/tmp/pa52-retry8-pBh4GqLK/fast-contracts-lf-3.log"
}
```

```text
{
  "command": "node security/validate.mjs --stage s3 \\\n  --model security/v1/security-design-v1.json \\\n  --fixtures security/v1/fixtures \\\n  --spec docs/17-production-security-design-spec.md \\\n  --a1-bundle tmp/openapi-client/onecall-v1.bundle.json \\\n  --a0 docs/14-production-data-model-and-flyway-schema-spec.md \\\n  --a2-model protocol/ivr/v1/ivr-protocol-v1.json \\\n  --a2-fixtures protocol/ivr/v1/fixtures\n",
  "cwd": "/mnt/c/Users/Administrator/.codex/worktrees/pa52-ivr-activation-confirm-foundation/codex-call",
  "start": "2026-12-22T19:45:17.305987+08:00",
  "end": "2026-12-22T19:45:17.479366+08:00",
  "exit": 0,
  "log": "/tmp/pa52-retry8-pBh4GqLK/fast-contracts-lf-4.log"
}
```

```text
{
  "command": "node deployment/capacity/validate.mjs --stage s2 \\\n  --template deployment/capacity/inputs.template.json \\\n  --fixtures deployment/capacity/fixtures\n",
  "cwd": "/mnt/c/Users/Administrator/.codex/worktrees/pa52-ivr-activation-confirm-foundation/codex-call",
  "start": "2026-12-22T19:45:17.479390+08:00",
  "end": "2026-12-22T19:45:17.879879+08:00",
  "exit": 0,
  "log": "/tmp/pa52-retry8-pBh4GqLK/fast-contracts-lf-5.log"
}
```

```text
{
  "command": "node acceptance/validate.mjs --stage s1 \\\n  --matrix acceptance/v1/acceptance-matrix-v1.json \\\n  --doc docs/19-production-acceptance-matrix.md \\\n  --fixtures acceptance/fixtures \\\n  --a0 docs/14-production-data-model-and-flyway-schema-spec.md \\\n  --a1-bundle tmp/openapi-client/onecall-v1.bundle.json \\\n  --a2-model protocol/ivr/v1/ivr-protocol-v1.json \\\n  --a2-fixtures protocol/ivr/v1/fixtures \\\n  --a3-model security/v1/security-design-v1.json \\\n  --a3-fixtures security/v1/fixtures \\\n  --a4-calc deployment/capacity/calc.mjs \\\n  --a4-fixtures deployment/capacity/fixtures\n",
  "cwd": "/mnt/c/Users/Administrator/.codex/worktrees/pa52-ivr-activation-confirm-foundation/codex-call",
  "start": "2026-12-22T19:45:17.879903+08:00",
  "end": "2026-12-22T19:45:20.333903+08:00",
  "exit": 0,
  "log": "/tmp/pa52-retry8-pBh4GqLK/fast-contracts-lf-6.log"
}
```

```text
{
  "command": "node acceptance/validate.mjs --stage s2 \\\n  --matrix acceptance/v1/acceptance-matrix-v1.json \\\n  --doc docs/19-production-acceptance-matrix.md \\\n  --fixtures acceptance/fixtures \\\n  --a0 docs/14-production-data-model-and-flyway-schema-spec.md \\\n  --a1-bundle tmp/openapi-client/onecall-v1.bundle.json \\\n  --a2-model protocol/ivr/v1/ivr-protocol-v1.json \\\n  --a2-fixtures protocol/ivr/v1/fixtures \\\n  --a3-model security/v1/security-design-v1.json \\\n  --a3-fixtures security/v1/fixtures \\\n  --a4-calc deployment/capacity/calc.mjs \\\n  --a4-fixtures deployment/capacity/fixtures \\\n  --check-doc-links\n",
  "cwd": "/mnt/c/Users/Administrator/.codex/worktrees/pa52-ivr-activation-confirm-foundation/codex-call",
  "start": "2026-12-22T19:45:20.333941+08:00",
  "end": "2026-12-22T19:45:23.305376+08:00",
  "exit": 0,
  "log": "/tmp/pa52-retry8-pBh4GqLK/fast-contracts-lf-7.log"
}
```

`baseline-contracts.json` exact commands and exits:

```text
{
  "command": "node protocol/ivr/validate.mjs --stage s3 \\\n  --model protocol/ivr/v1/ivr-protocol-v1.json \\\n  --fixtures protocol/ivr/v1/fixtures \\\n  --spec docs/16-production-ivr-protocol-spec.md \\\n  --a1-bundle tmp/openapi-client/onecall-v1.bundle.json \\\n  --a0 /tmp/pa52-retry8-pBh4GqLK/head-docs14.md\n",
  "cwd": "/mnt/c/Users/Administrator/.codex/worktrees/pa52-ivr-activation-confirm-foundation/codex-call",
  "start": "2026-12-22T19:43:30.758138+08:00",
  "end": "2026-12-22T19:43:30.916257+08:00",
  "exit": 0,
  "log": "/tmp/pa52-retry8-pBh4GqLK/baseline-contract-3.log",
  "same_failure": false
}
```

```text
{
  "command": "node acceptance/validate.mjs --stage s1 \\\n  --matrix acceptance/v1/acceptance-matrix-v1.json \\\n  --doc docs/19-production-acceptance-matrix.md \\\n  --fixtures acceptance/fixtures \\\n  --a0 /tmp/pa52-retry8-pBh4GqLK/head-docs14.md \\\n  --a1-bundle tmp/openapi-client/onecall-v1.bundle.json \\\n  --a2-model protocol/ivr/v1/ivr-protocol-v1.json \\\n  --a2-fixtures protocol/ivr/v1/fixtures \\\n  --a3-model security/v1/security-design-v1.json \\\n  --a3-fixtures security/v1/fixtures \\\n  --a4-calc deployment/capacity/calc.mjs \\\n  --a4-fixtures deployment/capacity/fixtures\n",
  "cwd": "/mnt/c/Users/Administrator/.codex/worktrees/pa52-ivr-activation-confirm-foundation/codex-call",
  "start": "2026-12-22T19:43:30.916341+08:00",
  "end": "2026-12-22T19:43:33.504561+08:00",
  "exit": 0,
  "log": "/tmp/pa52-retry8-pBh4GqLK/baseline-contract-6.log",
  "same_failure": false
}
```

```text
{
  "command": "node acceptance/validate.mjs --stage s2 \\\n  --matrix acceptance/v1/acceptance-matrix-v1.json \\\n  --doc docs/19-production-acceptance-matrix.md \\\n  --fixtures acceptance/fixtures \\\n  --a0 /tmp/pa52-retry8-pBh4GqLK/head-docs14.md \\\n  --a1-bundle tmp/openapi-client/onecall-v1.bundle.json \\\n  --a2-model protocol/ivr/v1/ivr-protocol-v1.json \\\n  --a2-fixtures protocol/ivr/v1/fixtures \\\n  --a3-model security/v1/security-design-v1.json \\\n  --a3-fixtures security/v1/fixtures \\\n  --a4-calc deployment/capacity/calc.mjs \\\n  --a4-fixtures deployment/capacity/fixtures \\\n  --check-doc-links\n",
  "cwd": "/mnt/c/Users/Administrator/.codex/worktrees/pa52-ivr-activation-confirm-foundation/codex-call",
  "start": "2026-12-22T19:43:33.504649+08:00",
  "end": "2026-12-22T19:43:36.956859+08:00",
  "exit": 0,
  "log": "/tmp/pa52-retry8-pBh4GqLK/baseline-contract-7.log",
  "same_failure": false
}
```

### Actual final new method identities

| Class | Count | Exact identities |
| --- | --- | --- |
| `com.onecall.archtests.IvrActivationConfirmWebTests` | 6 | `admitsOnlyExactConfirmationRouteAndMethod`; `authenticatesCompleteBodyBeforeClosedBinding`; `rejectsNoncanonicalArgumentsAndHeaders`; `mapsEveryNormalDecisionAndFrozenProblem`; `rejectsForgedIdentityWithoutAudienceFallback`; `redactsErrorsResponsesAndBothErrorDispatchPaths` |
| `com.onecall.archtests.IvrActivationConfirmConfigurationTests` | 6 | `keepsDefaultBootstrapPoolFreeAndUnavailable`; `bindsOwnersToExistingInboundSourceAndManager`; `rejectsMissingAmbiguousAndUnavailableProviders`; `requiresMandatoryWritableWitnessedOwnerTransactions`; `requiresExactFourRoleCredentialWithoutSubsetFallback`; `preservesCustomerTrialAndResolveConfiguration` |
| `com.onecall.archtests.architecture.IvrActivationConfirmBoundaryTests` | 6 | `publishesOnlyNarrowOwnerInterfacesWithoutCycles`; `enforcesOwnerOnlySqlAndLiteralRoleRestoration`; `pinsExactAllowlistAndReconstructsPrePa52Bytes`; `retainsEveryHistoricalManifestAndTestIdentity`; `enrollsExactCiPomXmlAndPackagedInventory`; `rejectsSecretProvidersAndMigrationOrWireDrift` |
| `com.onecall.core.ivr.internal.activationconfirm.IvrActivationConfirmSemanticsTests` | 6 | `fingerprintsExactlyFifteenCanonicalConfirmationFields`; `excludesEventAndMutableResultsButBindsCurrentIdentity`; `fingerprintsConsentTransitionAndTrialExactScopes`; `validatesExplicitTrustedKeyAndClosedText`; `ordersOriginSuspensionConsentAndPostActivationPredicates`; `projectsEveryActionWithoutUnbackedReservation` |
| `com.onecall.core.ivr.internal.activationconfirm.IvrActivationConfirmServiceTests` | 6 | `replaysEventAndNewEventBeforeEveryMutableEffect`; `rejectsChangedEventPayloadAndCurrentIdentity`; `requiresOriginalGuidanceAndCurrentContent`; `commitsConfirmationActivationTrialAndDecisionAtomically`; `retainsActivationTrialAcrossExpectedAttemptDenial`; `boundsUniqueRestartAndUncertainCommitRecovery` |
| `com.onecall.core.ivr.internal.activationconfirm.JooqIvrActivationConfirmRepositoryTests` | 6 | `usesOnlyPreparedOwnedSqlAndPublicFunctions`; `ordersAdvisoryParentOwnerAccessAndIdempotencyLocks`; `freezesPurposeSourceAndRedactedCompletionExactly`; `confirmsSessionWithRevisionAndDatabaseTime`; `claimsLinksAndReservesOnlyOneOriginalTask`; `failsClosedOnWitnessSqlAndRestorationFaults` |
| `com.onecall.core.ivr.internal.activationconfirm.IvrActivationConfirmCodecTests` | 6 | `freezesExactConfirmationDecisionAndIdentityProjection`; `preservesResolveEnvelopeAndPurposeIsolation`; `confinesFullCalleeToEncryptedDialPayload`; `rejectsCorruptRowSnapshotHashAndCipherEnvelope`; `conflictsChangedTrustedIdentityBeforeDisclosure`; `replaysOriginalCutoffAndClearsSensitiveBuffers` |
| `com.onecall.core.activation_consent.internal.ivrconfirmation.IvrActivationConfirmationTests` | 6 | `locksExistingHeadWithoutCreatingOrWriting`; `validatesCurrentPolicyPromptKeyAndContentBeforeAppend`; `appendsExactIvrConsentAndInactiveToActiveTransition`; `preservesActiveAnchorAndForbidsSuspendedRestoration`; `bindsHeldTokenToPhysicalConnectionAndTransaction`; `restoresLiteralIvrRoleOrMarksWholeTransactionRollbackOnly` |
| `com.onecall.core.entitlement_metering.internal.ivractivationtrial.IvrActivationTrialTests` | 6 | `readsOnlyCurrentPublishedValidatedPolicyDescriptor`; `invokesExistingFunctionWithIvrConfirmAction`; `validatesGrantedReplayAndAlreadyGrantedOriginals`; `neverRechecksEnabledOrRenewsExistingTrial`; `rejectsPolicyActionAndPriorDataIntegrityFaults`; `restoresLiteralIvrRoleOnEveryExit` |
| `com.onecall.archtests.container.IvrActivationConfirmIT` | 10 | `activatesUnownedCallerAndIssuesFirstTrial`; `confirmsOwnedInactiveSubjectWithoutOwnershipChange`; `retainsActiveTransitionAndAlreadyGrantedTrial`; `claimsTaskLinksCallAndReservesAtomically`; `entersCalleeOnlyWithPositiveNoTaskProof`; `guidesPurchaseWithoutAvailableEntitlement`; `freezesMissingStaleAndInvalidContentAsConsentRequired`; `rejectsForbiddenOriginAndFreshSuspensionWithoutAcceptedEffects`; `replaysSameAndNewEventWithoutRenewalOrFacts`; `conflictsChangedPayloadTrustedIdentityAndCurrentBinding` |
| `com.onecall.archtests.container.IvrActivationConfirmConcurrencyIT` | 10 | `serializesSameCallAndEventToOneConfirmation`; `serializesNewEventReplayAndRejectsChangedSemantics`; `conflictsSameEventAcrossDifferentCalls`; `allowsOnlyOneCallToClaimOneTask`; `serializesConfirmationAgainstTaskCancelAndReplace`; `observesBothSuspensionSerialOrders`; `observesBothBindingRevocationAndRebindOrders`; `observesBothOrganizationMembershipAndAccountRevocationOrders`; `resamplesExpiryAndBalanceAfterLockWaits`; `recoversNamedConsentActivationDecisionAndTrialUniqueLosers` |
| `com.onecall.archtests.container.IvrActivationConfirmRollbackIT` | 10 | `retainsActivationTrialAndConfirmedSessionOnExpectedDenial`; `undoesTentativeClaimLinkDebitAndReservationWithoutSwitch`; `rollsWholeTransactionOnOwnerAndTrialSqlFault`; `rollsWholeTransactionOnDecisionOutboxAuditAndCipherFault`; `poisonsTransactionOnEveryRoleRestorationFault`; `preservesCurrentUnknownAndConfirmedSessionOnRefusal`; `returnsOnlyProvenCommittedFirstEventAfterLostCommitAck`; `failsClosedForUncommittedOrAliasCommitUncertainty`; `rollsBackOnLockStatementAndConnectionFailures`; `redactsAllPersistedFactsErrorsAndCapturedLogs` |
| `com.onecall.archtests.container.IvrActivationConfirmRoleLeastPrivilegeIT` | 10 | `provesOnePhysicalConnectionAndTransactionAcrossFourRoles`; `requiresMandatoryOwnerCallsAndRejectsForeignManager`; `acceptsOnlyFourExactSafeSetMemberships`; `rejectsMissingExtraAdminInheritAndIndirectRoleDrift`; `rejectsDirectPrivilegesOwnershipAndUnsafeRoleSettings`; `provesIvrCannotWriteForeignTablesAndOwnersCannotWriteIvr`; `provisionsOnlyOneAddedExistingRoleMembership`; `preservesMigrationsFunctionsAclAndCustomerTrialBehavior`; `preservesPa25BeforeProvisioningAndRejectsAfterBothTopologies`; `rejectsStartupAndCurrentTransactionCredentialDrift` |

### Exact allowlist and final LF hashes

The report hash is deliberately external; all other final path hashes are recorded here and in the scope JSON. CRLF checkout raw hashes are separately present in the machine-readable audit.

| Path | Final LF SHA256 |
| --- | --- |
| `.github/scripts/ci_validation.py` | `4b9afb76ef47823e3d792dd7352431d598503dd3647ce8e53a8e32b9c188699c` |
| `.github/scripts/test_ci_validation.py` | `95290ecd1fd6665d2ec7b0480d9cb289d331fc7dc244481403a55bdd303d4def` |
| `.github/workflows/ci.yml` | `95072be89062c42daced239acc874ccda037f50eba15dfef240ffa69110b335f` |
| `backend/README.md` | `ec1c3a00aa56a7c383377698f241aadfd31ac489ce384682e4da9f464e42401c` |
| `backend/pom.xml` | `0e96e91188f5867a6071451b931226de9edb9fd25d99c6ada780028a5ae0f33e` |
| `backend/src/main/java/com/onecall/core/activation_consent/internal/ivrconfirmation/DefaultIvrActivationConfirmation.java` | `e64eff9c3065ee30f684d56bcb57f262fabd2b5bbdb6d5b3c34fbf9774c8f3f8` |
| `backend/src/main/java/com/onecall/core/activation_consent/internal/ivrconfirmation/IvrActivationConfirmationConfiguration.java` | `9813d0a8b69ac3dc3527d0decb7713e21f481ce3775b166baec70a88849099ab` |
| `backend/src/main/java/com/onecall/core/activation_consent/internal/ivrconfirmation/IvrActivationConfirmationSemantics.java` | `1d4acba18f9313c62faa260bae60fc1425a6a4345393d46183630d00cce001aa` |
| `backend/src/main/java/com/onecall/core/activation_consent/internal/ivrconfirmation/JooqIvrActivationConfirmationRepository.java` | `315d2246d3479c7de4242290e5beb2d38ea5708855ebd737912d52ca1c12a8d2` |
| `backend/src/main/java/com/onecall/core/activation_consent/ivrconfirmation/IvrActivationConfirmation.java` | `5fa2969e34440432a53a637f69aec33fa355c3e21046b75e88b8bcfde0eec511` |
| `backend/src/main/java/com/onecall/core/activation_consent/ivrconfirmation/package-info.java` | `f96bd008b02dae8d5ee6dd3d33bbd5693db1db55bb59c96f2dcfb0d945c987cc` |
| `backend/src/main/java/com/onecall/core/activation_consent/package-info.java` | `2a01f55f2d7f51bbd8e1b68dc0bc62a4a94ba6c3b615986018a4cf4610860d59` |
| `backend/src/main/java/com/onecall/core/customer_iam/internal/web/CustomerBoundaryFilter.java` | `5f660b7bec81f1e10b14f8561d1bb4fe9ce4427afefcf812c8dec00120cd73f4` |
| `backend/src/main/java/com/onecall/core/entitlement_metering/internal/ivractivationtrial/DefaultIvrActivationTrial.java` | `77cf512fb65d2395dbb3e588fcddf04e1e14ebd6bdb76a603aaa0e488e8e09b7` |
| `backend/src/main/java/com/onecall/core/entitlement_metering/internal/ivractivationtrial/IvrActivationTrialConfiguration.java` | `7f241b30a4208d3171996c7d5ce9265af87bdb420e93b50f8310533698834167` |
| `backend/src/main/java/com/onecall/core/entitlement_metering/ivractivationtrial/IvrActivationTrial.java` | `80f6f944d1365846f5c7c0f61ba35708427035eefd3016488c2f330ada24c6ae` |
| `backend/src/main/java/com/onecall/core/entitlement_metering/ivractivationtrial/package-info.java` | `a115f0e1bb45b431229fc582575d824e997493872091fc82af055acf1c85a465` |
| `backend/src/main/java/com/onecall/core/ivr/internal/activationconfirm/DefaultIvrActivationConfirmService.java` | `9900b5f5ca846b5194b425e717551e31244323b2e9b33c8891776d79c3862538` |
| `backend/src/main/java/com/onecall/core/ivr/internal/activationconfirm/IvrActivationConfirmConfiguration.java` | `50b7a55a68eb4a1b73750c9badcc7d60b38f3c4656f2ca8748cf219bafcaa7f9` |
| `backend/src/main/java/com/onecall/core/ivr/internal/activationconfirm/IvrActivationConfirmProviders.java` | `19674a90838186d072d7db43b11c0fde9c50cda0b9b6cfefc13ded4d55a1b252` |
| `backend/src/main/java/com/onecall/core/ivr/internal/activationconfirm/IvrActivationConfirmRepository.java` | `4b09c17f1947beef2f8174592bc4425ff172024fc1667a6b1a5fcb99f7c904c1` |
| `backend/src/main/java/com/onecall/core/ivr/internal/activationconfirm/IvrActivationConfirmSemantics.java` | `0a1f66048a6dc666dd9715aa33d83737ed817487804ccd8cf616e978486fb963` |
| `backend/src/main/java/com/onecall/core/ivr/internal/activationconfirm/IvrActivationConfirmService.java` | `4d42bcd57fc315dabc694ee5018d18240f3accce3b1a45a79e9b7d52ea6170be` |
| `backend/src/main/java/com/onecall/core/ivr/internal/activationconfirm/IvrActivationConfirmUnavailableProviders.java` | `02e8931446384d7fe9dd746a9de3828d628b7cb02f5d38831da5c3a1aab6ec7f` |
| `backend/src/main/java/com/onecall/core/ivr/internal/activationconfirm/JooqIvrActivationConfirmRepository.java` | `131e10791e066171fde9a1188492a7d1c266d2a064402d2670c151c5e987ed4c` |
| `backend/src/main/java/com/onecall/core/ivr/internal/inboundresolve/DefaultIvrInboundResolveService.java` | `191daf603b60f76c77663b8d7d1ba8fa2384ba24d9ec601a529d534005e934f8` |
| `backend/src/main/java/com/onecall/core/ivr/internal/inboundresolve/IvrCallActionSelector.java` | `76e7824b78a66b3d20d0f13dbc7ae6b9e2854070b5c95965db94805f482fa9e4` |
| `backend/src/main/java/com/onecall/core/ivr/internal/inboundresolve/IvrInboundDecisionCodec.java` | `5cd4004871351545f9d894a10144d50dc2dd4cc57c94df5fcba71bbc64c1973b` |
| `backend/src/main/java/com/onecall/core/ivr/internal/inboundresolve/IvrInboundResolveService.java` | `610e1c790bb0789a35b65e0f88be5e9efa7efaf2807a3bbe623c7f633fd91be1` |
| `backend/src/main/java/com/onecall/core/ivr/internal/inboundresolve/JooqIvrInboundResolveRepository.java` | `3dd407981d5f80f0409daa4696b8511eea3df27e37fe85020bf7b259e07c4592` |
| `backend/src/main/java/com/onecall/core/ivr/internal/web/IvrActivationConfirmController.java` | `aa6f854880938036579e1546df42b36b77127af207382a5c594111f6066c9144` |
| `backend/src/main/java/com/onecall/core/ivr/internal/web/IvrActivationConfirmJsonBinder.java` | `b844f21e421a95ff3444f0052748ccad4eda154c80ce74c07c46d1fc1b60c974` |
| `backend/src/main/java/com/onecall/core/ivr/internal/web/IvrBoundaryFilter.java` | `e50c9187e8abd53018d7d1e0f77d30143d5a3b8cbe2f2e0b15455a111042ca8b` |
| `backend/src/main/java/com/onecall/core/ivr/internal/web/IvrWebConfiguration.java` | `ef90bb901121476fc01e7b02848a1ae91ff90cfa6783c6bd29a20a2fed5334f6` |
| `backend/src/main/java/com/onecall/core/ivr/package-info.java` | `e5dc215394f614bd8d389f55f7c86636276ea53156c4bd2dd440e0abdd980b84` |
| `backend/src/test/java/com/onecall/archtests/IvrActivationConfirmConfigurationTests.java` | `b0d2dc99079817c16179cb299050df80f96f46fa3ad9de961981680133358984` |
| `backend/src/test/java/com/onecall/archtests/IvrActivationConfirmWebTests.java` | `e24e55d2312e2c26493e54cb8dff2f62e25cc105d9e18ab7e91c38a92c3446f8` |
| `backend/src/test/java/com/onecall/archtests/IvrInboundResolveConfigurationTests.java` | `c6daa47d01a93bbda561d40948b607ab556ed3de5967466967b35e3935acc54d` |
| `backend/src/test/java/com/onecall/archtests/IvrInboundResolveWebTests.java` | `560ed87e394b4bf8fdc54f027980ece021ddc3b3c096434bf36848ea083a8992` |
| `backend/src/test/java/com/onecall/archtests/architecture/CustomerCatalogOfferReadAclBoundaryTests.java` | `155e4ff3db00e42c50de8f762a53263c408b4b913c7003166a4e8eba53e2b215` |
| `backend/src/test/java/com/onecall/archtests/architecture/CustomerOrderCreationBoundaryTests.java` | `bc5115713a7fe92d01d4b5f01c7728160817e7b8ab9e8ce241881cb113322b33` |
| `backend/src/test/java/com/onecall/archtests/architecture/CustomerOrderReadBoundaryTests.java` | `b75681fc225445530e1d8027819b2cb7f711603e9a50e6c831db6cc9acc2d69d` |
| `backend/src/test/java/com/onecall/archtests/architecture/CustomerOutboundCallTaskBoundaryTests.java` | `c274a249517f8eaa598d42c3a16073f9d7bd7c62b510d4d14831f432737815a7` |
| `backend/src/test/java/com/onecall/archtests/architecture/EvidenceRoleIvrAssociationAclBoundaryTests.java` | `1a994fa87aa75c7ea196947c6ade683db6320c786274c082c46860b619e01a64` |
| `backend/src/test/java/com/onecall/archtests/architecture/IvrActivationConfirmBoundaryTests.java` | `987925d27995952302570fab4df511426cce8211ce2544d12427144623c6ddeb` |
| `backend/src/test/java/com/onecall/archtests/architecture/IvrInboundResolveBoundaryTests.java` | `e29dfe4c22ae809b26aa3f40c72af057dc4e0e9b893a3f075504c81a6d1b5663` |
| `backend/src/test/java/com/onecall/archtests/architecture/ModuleBoundaryTests.java` | `f85c9d482400dd4e663da0d57a3b05a8f205724ead4264e2851c93cc890e97a3` |
| `backend/src/test/java/com/onecall/archtests/architecture/OperationsCatalogDraftBoundaryTests.java` | `f9ddf2e4d19c0dd9c5c321972c2fd3bb9b6a398cf0695c41839c577e6dbb4d13` |
| `backend/src/test/java/com/onecall/archtests/architecture/OperationsCatalogVersionBoundaryTests.java` | `9fd06bee3f3674bae39755204558d1acce53cc8bc00a6ae40a8763834bf3ea87` |
| `backend/src/test/java/com/onecall/archtests/architecture/OperationsTrialPolicyWriteBoundaryTests.java` | `64f7685300afa54d53b13c4a87b8f137542bd7f261e7e573049a3ff648674254` |
| `backend/src/test/java/com/onecall/archtests/container/IvrActivationConfirmConcurrencyIT.java` | `ff689b9cb391ee46a0f9657889a6b118ccdccbe8b8d97f43cdeb9780e125a670` |
| `backend/src/test/java/com/onecall/archtests/container/IvrActivationConfirmFixture.java` | `6ee64d12cfe684082791bd43e40c2562eae115c06341bcf3039614fe64d98839` |
| `backend/src/test/java/com/onecall/archtests/container/IvrActivationConfirmIT.java` | `9804c259e454178d80fbf700e12ebd9afbe9117c1e8a4f6aeb79d8a6267af849` |
| `backend/src/test/java/com/onecall/archtests/container/IvrActivationConfirmRoleLeastPrivilegeIT.java` | `2654013d6b4fe1b5dae494a2ba212def4796c8ec098ee3faac226333ddfcad9d` |
| `backend/src/test/java/com/onecall/archtests/container/IvrActivationConfirmRollbackIT.java` | `3c2266347a6531f61a07cf278797d14ae3fdc713611a6ae3f386077f0e6be20b` |
| `backend/src/test/java/com/onecall/archtests/container/IvrInboundResolveFixture.java` | `498e2af3335652d9f0e2541a948d6da1186f1d1280b5464ac735be5852f44723` |
| `backend/src/test/java/com/onecall/archtests/container/IvrInboundResolveRollbackIT.java` | `21f2820b1e9e668ef1e728072e3497b7ab42505f0bfa7e69b8ced9e9ddf1b32e` |
| `backend/src/test/java/com/onecall/archtests/support/TrustedIvrActivationConfirmTestProviders.java` | `728b6ae8285405786f91085c7b32241fa7b7cceed06b48e9d2cd3ba594545c26` |
| `backend/src/test/java/com/onecall/core/activation_consent/internal/ivrconfirmation/IvrActivationConfirmationTests.java` | `3996d09f1b32740c93a30f8d6d2bf731ed109bab7b63cea3fd54c4c5631b1c3a` |
| `backend/src/test/java/com/onecall/core/entitlement_metering/internal/ivractivationtrial/IvrActivationTrialTests.java` | `9579f284aa59d1b6896714018341deafcd99a9d2b3c51a18e9d280004a0f9068` |
| `backend/src/test/java/com/onecall/core/ivr/internal/activationconfirm/IvrActivationConfirmCodecTests.java` | `8f13dfcd2f175025f6a7338bb11482bd074565fc4fedfc674da3427c425073af` |
| `backend/src/test/java/com/onecall/core/ivr/internal/activationconfirm/IvrActivationConfirmSemanticsTests.java` | `0c1998b6d1024f2f62f94f0d792d15063a5f60f1880327c26801e0e6c0fa6767` |
| `backend/src/test/java/com/onecall/core/ivr/internal/activationconfirm/IvrActivationConfirmServiceTests.java` | `28334d6217bf80ac9a7f272dfef5378d466646755714141a420ca1bfb79cad87` |
| `backend/src/test/java/com/onecall/core/ivr/internal/activationconfirm/JooqIvrActivationConfirmRepositoryTests.java` | `dbc458c42ec391b1764f0b28c13e2da79ff09a7eaf130ab0147b52c5e799976e` |
| `docs/14-production-data-model-and-flyway-schema-spec.md` | `4fb5d02511886ca8adaa61794bc249277f6f13223bc68ce129178fbdb50bc865` |
| `docs/gateflow/pa52-ivr-activation-confirm-foundation-s1-implementation.md` | external post-report audit (self-hash excluded) |
| `docs/operations/pa25-production-database-identity-provisioning-runbook.md` | `399fc5691ab34bd57a871546238592382aa4fdbcac48af334e204690bf79c441` |

### Thirty-two historical/control witnesses

All committed starting witness bytes equal unchanged HEAD blobs; implementation-current hashes are separate, not historical repins.

| Path | Starting LF SHA256 | Current LF SHA256 |
| --- | --- | --- |
| `.github/workflows/ci.yml` | `b9ec19f6a66efb52add3c92de89de02bc503d6850a4f966efaae46ba0206af02` | `95072be89062c42daced239acc874ccda037f50eba15dfef240ffa69110b335f` |
| `.github/scripts/ci_validation.py` | `eb31d9d25962b798fa049116bb5644f79d1af62773c028702a0717c3eb609cad` | `4b9afb76ef47823e3d792dd7352431d598503dd3647ce8e53a8e32b9c188699c` |
| `.github/scripts/test_ci_validation.py` | `dc1957488fc7ac7efc40661c3607cdb81d302be7fb54986c31cb81fd033c817e` | `95290ecd1fd6665d2ec7b0480d9cb289d331fc7dc244481403a55bdd303d4def` |
| `backend/pom.xml` | `f39acf9c824f30a8d06f799b487ee7c8e417d0d7100c284668694117a3c8b383` | `0e96e91188f5867a6071451b931226de9edb9fd25d99c6ada780028a5ae0f33e` |
| `backend/README.md` | `b293fa8f6b0d1300d8333cb092fd81a18cebc91be92195364cb87c3195a54d5a` | `ec1c3a00aa56a7c383377698f241aadfd31ac489ce384682e4da9f464e42401c` |
| `docs/operations/pa25-production-database-identity-provisioning-runbook.md` | `ac28dbf9ca7c798bc1a1fea84cfc7f69e0a41338ad94003cdf2efc6bad96fb74` | `399fc5691ab34bd57a871546238592382aa4fdbcac48af334e204690bf79c441` |
| `docs/14-production-data-model-and-flyway-schema-spec.md` | `9df5412d8289cdffdeec9ffc3d62a63c782ab932ab423d3999bf8920c583f492` | `4fb5d02511886ca8adaa61794bc249277f6f13223bc68ce129178fbdb50bc865` |
| `backend/src/main/java/com/onecall/core/ivr/package-info.java` | `24520716c13ee87fe3333a8eae3c939818b48999a1a419487114e5d54597a87a` | `e5dc215394f614bd8d389f55f7c86636276ea53156c4bd2dd440e0abdd980b84` |
| `backend/src/main/java/com/onecall/core/activation_consent/package-info.java` | `23d42b13980b53e001a4b62a26e361a7e228d9add018bac9cb26e132f7d2e8ca` | `2a01f55f2d7f51bbd8e1b68dc0bc62a4a94ba6c3b615986018a4cf4610860d59` |
| `backend/src/main/java/com/onecall/core/ivr/internal/inboundresolve/DefaultIvrInboundResolveService.java` | `9a7cc906bc27df8e669b261b15a63882e7c6a61226baf135fa481d0a5b0be232` | `191daf603b60f76c77663b8d7d1ba8fa2384ba24d9ec601a529d534005e934f8` |
| `backend/src/main/java/com/onecall/core/ivr/internal/inboundresolve/IvrInboundDecisionCodec.java` | `92336a91d8cf0c24817f1d7af977d11eeb100a2e90b91b670e838621ada36557` | `5cd4004871351545f9d894a10144d50dc2dd4cc57c94df5fcba71bbc64c1973b` |
| `backend/src/main/java/com/onecall/core/ivr/internal/inboundresolve/IvrInboundResolveService.java` | `1f65372f99c1ca151addd5d92d604f57bd4b88b70eb96580fe8e2d8894536da3` | `610e1c790bb0789a35b65e0f88be5e9efa7efaf2807a3bbe623c7f633fd91be1` |
| `backend/src/main/java/com/onecall/core/ivr/internal/inboundresolve/JooqIvrInboundResolveRepository.java` | `57a291c51f11d2fa76cec41689e246af073014a421291d41266babd1f1bb9940` | `3dd407981d5f80f0409daa4696b8511eea3df27e37fe85020bf7b259e07c4592` |
| `backend/src/main/java/com/onecall/core/ivr/internal/web/IvrBoundaryFilter.java` | `7832c897737792701cebab2477d4cff40d70939b29b8998c46ec47a91d1884c2` | `e50c9187e8abd53018d7d1e0f77d30143d5a3b8cbe2f2e0b15455a111042ca8b` |
| `backend/src/main/java/com/onecall/core/ivr/internal/web/IvrWebConfiguration.java` | `2783efd563f9b5db5649200e7d9464795c140310bf9de66a7690abf7051a16a9` | `ef90bb901121476fc01e7b02848a1ae91ff90cfa6783c6bd29a20a2fed5334f6` |
| `backend/src/test/java/com/onecall/archtests/architecture/IvrInboundResolveBoundaryTests.java` | `9bd0224087601de6f8c7d3fbda71060fe1475fa706e2cb35a7215b63dc3db330` | `e29dfe4c22ae809b26aa3f40c72af057dc4e0e9b893a3f075504c81a6d1b5663` |
| `backend/src/test/java/com/onecall/archtests/architecture/CustomerCatalogOfferReadAclBoundaryTests.java` | `147d4898d31b7711fec5f352ad3e046ebb924a89190de25c473cb9597b752358` | `155e4ff3db00e42c50de8f762a53263c408b4b913c7003166a4e8eba53e2b215` |
| `backend/src/test/java/com/onecall/archtests/architecture/ModuleBoundaryTests.java` | `224f1605852762ee9b98f1bb9f86ecaba6c3bf6a11135bfcd53730eef7f55bdb` | `f85c9d482400dd4e663da0d57a3b05a8f205724ead4264e2851c93cc890e97a3` |
| `backend/src/test/java/com/onecall/archtests/IvrInboundResolveConfigurationTests.java` | `b884a1cafad021ecdee42b78c036e8cc0c1681f31ed7141de23dc14afb771345` | `c6daa47d01a93bbda561d40948b607ab556ed3de5967466967b35e3935acc54d` |
| `backend/src/test/java/com/onecall/archtests/IvrInboundResolveWebTests.java` | `0df8cd8705f20b2fc8dbcbc68f5c5e3623dc5c9d39c0416e618a2ba042b9d25b` | `560ed87e394b4bf8fdc54f027980ece021ddc3b3c096434bf36848ea083a8992` |
| `backend/src/test/java/com/onecall/archtests/container/IvrInboundResolveFixture.java` | `da8c2970375f2609d72e38c8c272970b2f3a53c999a4747670031448a2f3e71a` | `498e2af3335652d9f0e2541a948d6da1186f1d1280b5464ac735be5852f44723` |
| `backend/src/test/java/com/onecall/archtests/container/IvrInboundResolveRollbackIT.java` | `597251f47f5a7a949a4bb7abad57f79cddd0c653cf1973d6cbbd5db3435812a7` | `21f2820b1e9e668ef1e728072e3497b7ab42505f0bfa7e69b8ced9e9ddf1b32e` |
| `backend/src/main/java/com/onecall/core/customer_iam/internal/web/CustomerBoundaryFilter.java` | `665e76e3c6d33f02147e241dd2aed1c767aab3f7a8846cf8b2ec316030cd9ec7` | `5f660b7bec81f1e10b14f8561d1bb4fe9ce4427afefcf812c8dec00120cd73f4` |
| `backend/src/test/java/com/onecall/archtests/architecture/OperationsCatalogVersionBoundaryTests.java` | `f9de06a4eea2ad55476b32911b57d6f686234a6e23049e3397ab706b0e7d64a4` | `9fd06bee3f3674bae39755204558d1acce53cc8bc00a6ae40a8763834bf3ea87` |
| `backend/src/test/java/com/onecall/archtests/architecture/OperationsCatalogDraftBoundaryTests.java` | `2927940e8d39d591c3894a1b77ce1867a049a94c0f2bc8ad5b33e3c6cb36c120` | `f9ddf2e4d19c0dd9c5c321972c2fd3bb9b6a398cf0695c41839c577e6dbb4d13` |
| `backend/src/test/java/com/onecall/archtests/architecture/CustomerOrderCreationBoundaryTests.java` | `bd62fdb84705b1051ec0b386d3b09e87ec0ef38afaa492beb6a6df30a82908ee` | `bc5115713a7fe92d01d4b5f01c7728160817e7b8ab9e8ce241881cb113322b33` |
| `backend/src/test/java/com/onecall/archtests/architecture/CustomerOrderReadBoundaryTests.java` | `b6aff61e0a5e97feb60633f353d82fb5596364d34579aafbff6d20306117033e` | `b75681fc225445530e1d8027819b2cb7f711603e9a50e6c831db6cc9acc2d69d` |
| `backend/src/test/java/com/onecall/archtests/architecture/OperationsTrialPolicyWriteBoundaryTests.java` | `d8353003e531b8141a69fceb8169249ba138c64ee7a35e04fd8fe207a99dd287` | `64f7685300afa54d53b13c4a87b8f137542bd7f261e7e573049a3ff648674254` |
| `backend/src/test/java/com/onecall/archtests/architecture/CustomerOutboundCallTaskBoundaryTests.java` | `f338d24290d02114ddd4a6bf420991f3225b0e4f6082a4c5f17060d9834a6868` | `c274a249517f8eaa598d42c3a16073f9d7bd7c62b510d4d14831f432737815a7` |
| `backend/src/test/java/com/onecall/archtests/architecture/EvidenceRoleIvrAssociationAclBoundaryTests.java` | `ae4a1196ad2b4c9603dd0ea1a0c47a3f68b4320de1b6fbceb21a22cae4399a27` | `1a994fa87aa75c7ea196947c6ade683db6320c786274c082c46860b619e01a64` |
| `api/openapi/onecall-v1.openapi.yaml` | `3bf14789e725f4be18014d805c69d0cb808f47bda4c6b1db8c80068d63e04c0f` | `3bf14789e725f4be18014d805c69d0cb808f47bda4c6b1db8c80068d63e04c0f` |
| `backend/ops/postgresql/pa25-runtime-identities.sql` | `e4250b368b4e25b8bebe03f632c4ad96d5232a96623a7c93fd50060263f9b7d2` | `e4250b368b4e25b8bebe03f632c4ad96d5232a96623a7c93fd50060263f9b7d2` |

### Ordered inverse stages and all hunk hashes

Each forward stage is independently hashed; inverse execution checks outgoing hash, unique current block, restored incoming hash, and ultimate predecessor. Full bytes/Base64 reside in the live boundary registry. `complete-source-manifest.json` independently reconstructs all30 files from final source against committed predecessors.

`.github/workflows/ci.yml`

Predecessor `b9ec19f6a66efb52add3c92de89de02bc503d6850a4f966efaae46ba0206af02`; current `95072be89062c42daced239acc874ccda037f50eba15dfef240ffa69110b335f`.

| Hunk | Predecessor/current block SHA256 | Incoming/outgoing complete stage SHA256 |
| --- | --- | --- |
| H1 | `4662b5ed9a3e0ae9939203c6529da6ec20afcd4e407b885c3bf1028001ecfbd5` / `6d3218c10740dd022de9f96f1b97ae79707b1d36edf07c033e3a3d523b150834` | `b9ec19f6a66efb52add3c92de89de02bc503d6850a4f966efaae46ba0206af02` / `243482d75a66f89ce7ef32172f6e2dcab07d070efab445568ad6cecab49295bf` |
| H2 | `1da7c0fadb22692723cb26f02c552d9d62f34dfc1b5cfb139ebaf5b298d34457` / `0523bf5b9b6043db0fd5f4123a5e60324bb0ce93615e6bcbb8961eafc52c4ece` | `243482d75a66f89ce7ef32172f6e2dcab07d070efab445568ad6cecab49295bf` / `b4579ce1408c203d83ef3cd5532d923f89cc94db1a5f718265fadc5fe8b0db8a` |
| H3 | `b506408688a245da05563ceee9f789f7ee4d61c7136c1c16a67ab030210244b1` / `2a37d3c5cd80cc8a5dd05a71136ba712a320654d114b22746f6b0e36dc88b7d8` | `b4579ce1408c203d83ef3cd5532d923f89cc94db1a5f718265fadc5fe8b0db8a` / `11c439a13621bc196fd0bfa1a822c68d74bbd3956ca61aff6c577d23fc8aa4ee` |
| H4 | `ab6870c45841bf9a5b21bf5ad9ca4efc6f1ea7f9eb6f003c870783fedcb7e758` / `06454b7005730d6326b0148e6bc74763b2018d9c11c446e0e4e936903b927ed0` | `11c439a13621bc196fd0bfa1a822c68d74bbd3956ca61aff6c577d23fc8aa4ee` / `8c6e70c12e4a528240c82a01687bbddad84d5a98096fb48f8e3391c2c249325e` |
| H5 | `fff975375f31d83b221cd427954f5fbe5ae4a0cb00d98eccffacb9ec28ac2d2b` / `d2edfa384aad939e2c785f2d34dd041d70aa273e4f56b35a28f04175c9c11a4b` | `8c6e70c12e4a528240c82a01687bbddad84d5a98096fb48f8e3391c2c249325e` / `478985edc6d4ff01490298bf9514dafb4bc673a5d5b0b5540348cd03fb462536` |
| H6 | `a74a9e58e15b5f85710b21b6b675d3fc0550c87bb6daad5d189f2ca427db3bc3` / `bd1e06faa24b270b0fa346b5f65cfb4e87ac6482d6049e62bb99fd8d4ac853c1` | `478985edc6d4ff01490298bf9514dafb4bc673a5d5b0b5540348cd03fb462536` / `f2d2c53ebd396853e703b0dcafd1f679dbe7e4c2603f16a8e1420969093826db` |
| H7 | `f57b9a000708079136cada705b0f00aeb339f3575b7ce4df741ccb4149ed07b4` / `25e9a00e64130e078a265a6229ec48e458d67dbd2b891f40ace6ab1625fecb13` | `f2d2c53ebd396853e703b0dcafd1f679dbe7e4c2603f16a8e1420969093826db` / `65954b2799d9efe4fac7a2afda6be2bd31a5416b67fe93f5f39817e2ab289d8f` |
| H8 | `04054655f442a846a1451bcb4596c20e1150841a788c4f042778c29e8d41e48a` / `c0e0fd19ff3cfd0ca57d452ed66a4a7b69dc7b0625551d319910ed0026fda521` | `65954b2799d9efe4fac7a2afda6be2bd31a5416b67fe93f5f39817e2ab289d8f` / `95072be89062c42daced239acc874ccda037f50eba15dfef240ffa69110b335f` |

`.github/scripts/ci_validation.py`

Predecessor `eb31d9d25962b798fa049116bb5644f79d1af62773c028702a0717c3eb609cad`; current `4b9afb76ef47823e3d792dd7352431d598503dd3647ce8e53a8e32b9c188699c`.

| Hunk | Predecessor/current block SHA256 | Incoming/outgoing complete stage SHA256 |
| --- | --- | --- |
| H1 | `f209004f7948805468c04455fee60d3332ae0036055277df1b6ae97947331298` / `e0ac14d6069e7d65a62d55cc299919fd2334d5bb7e1d5d994d860c00a31707d2` | `eb31d9d25962b798fa049116bb5644f79d1af62773c028702a0717c3eb609cad` / `d59cfeec65e2ac4b8544b602fc963b619e7aa2459584672bb7abf8a356ef01c3` |
| H2 | `9a0897096f8afa818811b1ed4aa6a799f6c9ead9e70ce20c1b49d023ab8c7b95` / `2a5535ebf74b644d595606e39d1f3d749702072b291189940e77f7932ffe9891` | `d59cfeec65e2ac4b8544b602fc963b619e7aa2459584672bb7abf8a356ef01c3` / `4b9afb76ef47823e3d792dd7352431d598503dd3647ce8e53a8e32b9c188699c` |

`.github/scripts/test_ci_validation.py`

Predecessor `dc1957488fc7ac7efc40661c3607cdb81d302be7fb54986c31cb81fd033c817e`; current `95290ecd1fd6665d2ec7b0480d9cb289d331fc7dc244481403a55bdd303d4def`.

| Hunk | Predecessor/current block SHA256 | Incoming/outgoing complete stage SHA256 |
| --- | --- | --- |
| H1 | `801572577b3d78a78f96124e4bf16cadd5649577c1b6e321b1b8ad8c1306548b` / `0bdd55bd36e456ac1ffeba872538fef319de219ea01dcedc8879ad2bfb7739bd` | `dc1957488fc7ac7efc40661c3607cdb81d302be7fb54986c31cb81fd033c817e` / `0f9541fd2b9be0565ae6f3a0de8187d8da4938eb6a400fa9be5e8d82ad62a1a8` |
| H2 | `ed1235d8e6dfc50cb1c1bdb5c79dd101984e5c257600e6cfde3027fe6cb1b3c1` / `e92d76519b558eff0e1e07018831b5bc3969ac39db7c17bf8f6a19d3e2886e2f` | `0f9541fd2b9be0565ae6f3a0de8187d8da4938eb6a400fa9be5e8d82ad62a1a8` / `40aa3c01a964402cbd43e5eb4681fed67d6ebec687f8d07e87e5e490aaf079ea` |
| H3 | `2be6b36bdff9be66805418e0acb9803bbfe4f049c00459b71749cd06a6264b7c` / `44a8736531120aaf79c8e018a86d4a9513f979e3b02af8e5b510cbb1b5f0166e` | `40aa3c01a964402cbd43e5eb4681fed67d6ebec687f8d07e87e5e490aaf079ea` / `95290ecd1fd6665d2ec7b0480d9cb289d331fc7dc244481403a55bdd303d4def` |

`backend/pom.xml`

Predecessor `f39acf9c824f30a8d06f799b487ee7c8e417d0d7100c284668694117a3c8b383`; current `0e96e91188f5867a6071451b931226de9edb9fd25d99c6ada780028a5ae0f33e`.

| Hunk | Predecessor/current block SHA256 | Incoming/outgoing complete stage SHA256 |
| --- | --- | --- |
| H1 | `af13db6695b5a496e034449ad199f55ac1230be8f032b7df097cf06202ecd8b6` / `3f83a5237b64c5d502da90c6faace26f193863f47a45436b349d6563293f413f` | `f39acf9c824f30a8d06f799b487ee7c8e417d0d7100c284668694117a3c8b383` / `0e96e91188f5867a6071451b931226de9edb9fd25d99c6ada780028a5ae0f33e` |

`backend/README.md`

Predecessor `b293fa8f6b0d1300d8333cb092fd81a18cebc91be92195364cb87c3195a54d5a`; current `ec1c3a00aa56a7c383377698f241aadfd31ac489ce384682e4da9f464e42401c`.

| Hunk | Predecessor/current block SHA256 | Incoming/outgoing complete stage SHA256 |
| --- | --- | --- |
| H1 | `78750aa8c11ef8717ccf5c6205eb293d9404c5873ad46027b8394be661514606` / `a0d315bc9b32e4aa68a322351891f87774f54b8750eefab0c5dbc7ed4ef7d232` | `b293fa8f6b0d1300d8333cb092fd81a18cebc91be92195364cb87c3195a54d5a` / `ec1c3a00aa56a7c383377698f241aadfd31ac489ce384682e4da9f464e42401c` |

`docs/operations/pa25-production-database-identity-provisioning-runbook.md`

Predecessor `ac28dbf9ca7c798bc1a1fea84cfc7f69e0a41338ad94003cdf2efc6bad96fb74`; current `399fc5691ab34bd57a871546238592382aa4fdbcac48af334e204690bf79c441`.

| Hunk | Predecessor/current block SHA256 | Incoming/outgoing complete stage SHA256 |
| --- | --- | --- |
| H1 | `78750aa8c11ef8717ccf5c6205eb293d9404c5873ad46027b8394be661514606` / `ed4cad0a773f60e0467365aa7457d3b2d14c34986d5103c9c97c2462b4ceedee` | `ac28dbf9ca7c798bc1a1fea84cfc7f69e0a41338ad94003cdf2efc6bad96fb74` / `399fc5691ab34bd57a871546238592382aa4fdbcac48af334e204690bf79c441` |

`docs/14-production-data-model-and-flyway-schema-spec.md`

Predecessor `9df5412d8289cdffdeec9ffc3d62a63c782ab932ab423d3999bf8920c583f492`; current `4fb5d02511886ca8adaa61794bc249277f6f13223bc68ce129178fbdb50bc865`.

| Hunk | Predecessor/current block SHA256 | Incoming/outgoing complete stage SHA256 |
| --- | --- | --- |
| H1 | `3e032041324c1302007bdecab443159b0fb4ea8707f6c226b96c191e6de11d2b` / `071243aeed3ae267d0e43683d87d71ad72ec9b6a016a53480f6efd42f362fd20` | `9df5412d8289cdffdeec9ffc3d62a63c782ab932ab423d3999bf8920c583f492` / `f2a47258e719ed72f2acabaf4207582bcc0ddc9d08923b898f9f3d6d3f113878` |
| H2 | `29e79011e46d009850541ab371d597136a3294433878f411bf222bad75d4a8b6` / `491300d4d20d2180336825ff0df99ef4b63f5d7ccd71484453d42ad0e1adc93b` | `f2a47258e719ed72f2acabaf4207582bcc0ddc9d08923b898f9f3d6d3f113878` / `4fb5d02511886ca8adaa61794bc249277f6f13223bc68ce129178fbdb50bc865` |

`backend/src/main/java/com/onecall/core/ivr/package-info.java`

Predecessor `24520716c13ee87fe3333a8eae3c939818b48999a1a419487114e5d54597a87a`; current `e5dc215394f614bd8d389f55f7c86636276ea53156c4bd2dd440e0abdd980b84`.

| Hunk | Predecessor/current block SHA256 | Incoming/outgoing complete stage SHA256 |
| --- | --- | --- |
| H1 | `24520716c13ee87fe3333a8eae3c939818b48999a1a419487114e5d54597a87a` / `e5dc215394f614bd8d389f55f7c86636276ea53156c4bd2dd440e0abdd980b84` | `24520716c13ee87fe3333a8eae3c939818b48999a1a419487114e5d54597a87a` / `e5dc215394f614bd8d389f55f7c86636276ea53156c4bd2dd440e0abdd980b84` |

`backend/src/main/java/com/onecall/core/activation_consent/package-info.java`

Predecessor `23d42b13980b53e001a4b62a26e361a7e228d9add018bac9cb26e132f7d2e8ca`; current `2a01f55f2d7f51bbd8e1b68dc0bc62a4a94ba6c3b615986018a4cf4610860d59`.

| Hunk | Predecessor/current block SHA256 | Incoming/outgoing complete stage SHA256 |
| --- | --- | --- |
| H1 | `23d42b13980b53e001a4b62a26e361a7e228d9add018bac9cb26e132f7d2e8ca` / `2a01f55f2d7f51bbd8e1b68dc0bc62a4a94ba6c3b615986018a4cf4610860d59` | `23d42b13980b53e001a4b62a26e361a7e228d9add018bac9cb26e132f7d2e8ca` / `2a01f55f2d7f51bbd8e1b68dc0bc62a4a94ba6c3b615986018a4cf4610860d59` |

`backend/src/main/java/com/onecall/core/ivr/internal/inboundresolve/DefaultIvrInboundResolveService.java`

Predecessor `9a7cc906bc27df8e669b261b15a63882e7c6a61226baf135fa481d0a5b0be232`; current `191daf603b60f76c77663b8d7d1ba8fa2384ba24d9ec601a529d534005e934f8`.

| Hunk | Predecessor/current block SHA256 | Incoming/outgoing complete stage SHA256 |
| --- | --- | --- |
| H1 | `71cc0e638cbc059b6a935c39d0ab52b253c6a17f0468eb20b875e33c974a7723` / `23f90203c8a78671a5dd59dad973b30eeac9d0e4fc80ddbeb85c05b792d53cea` | `9a7cc906bc27df8e669b261b15a63882e7c6a61226baf135fa481d0a5b0be232` / `9b71cd12be2c6fda287aa0c7f39860cf06e948c138061323deca1afe22cb977a` |
| H2 | `4e4d0e233fed738ccff69ba61ced8912bd5cfecf2da9203cd2588b49e57d723b` / `3f60ca833b4b77edca5694020e05832311b0546b923f6c2d455b0b86c9f02ff6` | `9b71cd12be2c6fda287aa0c7f39860cf06e948c138061323deca1afe22cb977a` / `191daf603b60f76c77663b8d7d1ba8fa2384ba24d9ec601a529d534005e934f8` |

`backend/src/main/java/com/onecall/core/ivr/internal/inboundresolve/IvrInboundDecisionCodec.java`

Predecessor `92336a91d8cf0c24817f1d7af977d11eeb100a2e90b91b670e838621ada36557`; current `5cd4004871351545f9d894a10144d50dc2dd4cc57c94df5fcba71bbc64c1973b`.

| Hunk | Predecessor/current block SHA256 | Incoming/outgoing complete stage SHA256 |
| --- | --- | --- |
| H1 | `2de981252f5dbdecc98e7f9f9b88349e7ab2a2b9a710085e89e8b662d77a6796` / `6736a002d60cc36fb9003d0cabc9e57174d124fe61f4c41b5bc4071b0fdd15f9` | `92336a91d8cf0c24817f1d7af977d11eeb100a2e90b91b670e838621ada36557` / `309b7af871fc210de629f4e59c05a0093f2bb057e13d501ebbf405ef2552e865` |
| H2 | `21c5b2141af4bf362f5d3d1c27a0dcd72ed85a965f4e70860928b09d2054fbe5` / `f30df22343f7261363ee0d731ea9f85105aa0b3ea3186407d83aec453c667fcb` | `309b7af871fc210de629f4e59c05a0093f2bb057e13d501ebbf405ef2552e865` / `e867d4e864d8284b63ba2f34ef0b24003c4dc1365f5ba45011c9c5f540b29b59` |
| H3 | `fe4924ea35ddacd9e8dbdafb631f09d11d11bedce586cb80c7a720ae87223040` / `b7303887deae2b9268d783f7d1fffba30a8d728d9a89dc790b41ba0d82b0ac1b` | `e867d4e864d8284b63ba2f34ef0b24003c4dc1365f5ba45011c9c5f540b29b59` / `44e89fcd33aec0e0a0d394705cfbc14b23c575e6a8e6e3c5a95c2eddaf458be0` |
| H4 | `80026371d4d981fbdf9c6427996744dbc6f46560164a0c06cb7e8145a30372e3` / `dc8c8f5eaa5c95b3253b956b598364d5545885e0695b1f333bad5458264be80d` | `44e89fcd33aec0e0a0d394705cfbc14b23c575e6a8e6e3c5a95c2eddaf458be0` / `e7bf4803f3a2f31777b7dd5accdfec4bfa0f8837e5d903e048dbf5353c8f269d` |
| H5 | `3ad25d74f7c3026520aaa35fe40fc3bba2e46294a13325efd385e3aea26df102` / `4dc11ad56eb6d9844e78cc1d9af5991e0e4f7f63d17c226eabb6b42b54516786` | `e7bf4803f3a2f31777b7dd5accdfec4bfa0f8837e5d903e048dbf5353c8f269d` / `40423bc9087b0db9122d2df2380a105167b9525e51b0d6011c11344a16adeddb` |
| H6 | `7ab2ef32935df364cfa5d99dab0996563ee8c8a6ad9e757cb968e9df45989acb` / `6dde1c2fde348bca14ad6cefcda35b0148edf7b019fd52d1328106437d0725e7` | `40423bc9087b0db9122d2df2380a105167b9525e51b0d6011c11344a16adeddb` / `5cd4004871351545f9d894a10144d50dc2dd4cc57c94df5fcba71bbc64c1973b` |

`backend/src/main/java/com/onecall/core/ivr/internal/inboundresolve/JooqIvrInboundResolveRepository.java`

Predecessor `57a291c51f11d2fa76cec41689e246af073014a421291d41266babd1f1bb9940`; current `3dd407981d5f80f0409daa4696b8511eea3df27e37fe85020bf7b259e07c4592`.

| Hunk | Predecessor/current block SHA256 | Incoming/outgoing complete stage SHA256 |
| --- | --- | --- |
| H1 | `b185870324460a3cc38416a6adaa2b2e8a55a626bc5dc8fc0a897093e0916328` / `3b65e719ef3227de22c7a1e3f6a4458aa6158e2e6d16841b6d00616f124a6662` | `57a291c51f11d2fa76cec41689e246af073014a421291d41266babd1f1bb9940` / `b37f7cf0f1ad7f14966da48adfb725f403e0c0689001172067ea67397cf1cf43` |
| H2 | `322958753d5c4859848188d527b2bf4b40c294dbd9c17f6c53f4a359f137df11` / `0100ce2ac9cab94885f082fefce491e5ba0f57814ca85a1e0990f4be343635c5` | `b37f7cf0f1ad7f14966da48adfb725f403e0c0689001172067ea67397cf1cf43` / `3dd407981d5f80f0409daa4696b8511eea3df27e37fe85020bf7b259e07c4592` |

`backend/src/main/java/com/onecall/core/ivr/internal/web/IvrBoundaryFilter.java`

Predecessor `7832c897737792701cebab2477d4cff40d70939b29b8998c46ec47a91d1884c2`; current `e50c9187e8abd53018d7d1e0f77d30143d5a3b8cbe2f2e0b15455a111042ca8b`.

| Hunk | Predecessor/current block SHA256 | Incoming/outgoing complete stage SHA256 |
| --- | --- | --- |
| H1 | `1d92543468a734cef34f7539bb0727098ca2a00f0d134d919091cf3d71046085` / `6218b09f490fd7d32123f09c1bd3837b7b97a2a2a9b9c52314d10630748e75dd` | `7832c897737792701cebab2477d4cff40d70939b29b8998c46ec47a91d1884c2` / `3ef8572d3a1488541f2af5a4e9ab258261690759ec412afdb8e20c56a300ca4e` |
| H2 | `58ba3a25846d4e8fba7efc2e6b18306d8eb6bf75dffd84288114b352e6ee130f` / `3488b355c7243dd94b486cbf470ae847f878bc710e85a49a26aabe1a327ab419` | `3ef8572d3a1488541f2af5a4e9ab258261690759ec412afdb8e20c56a300ca4e` / `20b60897604a591f417748b419ea159b4f7eb7e73e6cdfb33736c730efbdc8c8` |
| H3 | `e3a5ef593a8d312668aba076cd445c2d48e91c92bf7e5507abd7e23607b12a50` / `6e212588ff785f892d3935c53f3fd61b0cba0f3940db13033dcde490a271e754` | `20b60897604a591f417748b419ea159b4f7eb7e73e6cdfb33736c730efbdc8c8` / `817802a09f949e1bbce07f83786c56058aa22641a0db84a439eb1fc551d5ef47` |
| H4 | `e069da2aa72200e68a22665b60df7339b0c3a2d4b9933c31f4753971ba589d3a` / `7a8d37fbb511c527a3ab90def52bfe93e67b198a9f18edd0492aea5fa77ce37c` | `817802a09f949e1bbce07f83786c56058aa22641a0db84a439eb1fc551d5ef47` / `b0865f068d28dd19fc85389aa7d4e55b5ad3afff6f219c8efcafb43d2fb485f2` |
| H5 | `93270d99bfec0f1de4f97801211d8837df10cbcb328c6bf72a378acbf863b5a5` / `a8e8b067a598d22b83615b4b511dfbde76b359669d4aa7ba4d9b3f33866b9593` | `b0865f068d28dd19fc85389aa7d4e55b5ad3afff6f219c8efcafb43d2fb485f2` / `384ef88d411ba849b945b0d35d1e8126fa403dd6bbeb1175aa5a5cc92f7cde7a` |
| H6 | `fb07c11c929c8f573b8b337adea4930a46e46931e02e8589653eb35f2d39618e` / `6353c94985dcc17f38d0a67f02621b018608a36ea72c4959786eeec82fab0c3a` | `384ef88d411ba849b945b0d35d1e8126fa403dd6bbeb1175aa5a5cc92f7cde7a` / `e50c9187e8abd53018d7d1e0f77d30143d5a3b8cbe2f2e0b15455a111042ca8b` |

`backend/src/main/java/com/onecall/core/ivr/internal/web/IvrWebConfiguration.java`

Predecessor `2783efd563f9b5db5649200e7d9464795c140310bf9de66a7690abf7051a16a9`; current `ef90bb901121476fc01e7b02848a1ae91ff90cfa6783c6bd29a20a2fed5334f6`.

| Hunk | Predecessor/current block SHA256 | Incoming/outgoing complete stage SHA256 |
| --- | --- | --- |
| H1 | `3d5664b5bedf3ad20884b1e7fca48292060038d1828e3eeecf583e43a2718ff8` / `dbad5b93754ec737c81fec3e93b75eab3bbc9e8a5d061fdad7b4a294c481bb85` | `2783efd563f9b5db5649200e7d9464795c140310bf9de66a7690abf7051a16a9` / `3203cd5446a64169d759bc5fa678d47ef8edec33a3a93648330a0a50627c6f0c` |
| H2 | `7478fcdddc63e5712eee07620e4dfdc023fe1d94ddfe9da845b873a03cfb5e2e` / `1835f88e22c070f0d2969a9ef813321196018ad06718b5e8db189796b5377e89` | `3203cd5446a64169d759bc5fa678d47ef8edec33a3a93648330a0a50627c6f0c` / `ef90bb901121476fc01e7b02848a1ae91ff90cfa6783c6bd29a20a2fed5334f6` |

`backend/src/test/java/com/onecall/archtests/architecture/IvrInboundResolveBoundaryTests.java`

Predecessor `9bd0224087601de6f8c7d3fbda71060fe1475fa706e2cb35a7215b63dc3db330`; current `e29dfe4c22ae809b26aa3f40c72af057dc4e0e9b893a3f075504c81a6d1b5663`.

| Hunk | Predecessor/current block SHA256 | Incoming/outgoing complete stage SHA256 |
| --- | --- | --- |
| H1 | `c242084f7c162fae8f62c83bf1979d0288071b21be642153996e25d5f1800e1c` / `34bb149d4acdc98f78f23a2e5e82decee1ec4b445d8b0387710c54cd4c68207c` | `9bd0224087601de6f8c7d3fbda71060fe1475fa706e2cb35a7215b63dc3db330` / `5c54d8fdfcf2b399f171d6cf735df35ce3944b2a2a2e87beb029b0db55034eb1` |
| H2 | `9e9c176f68af0b046656845309300bc714a51db3e261c11bf97f45276a5d12f0` / `c371ee81062a626a1de8ecef726078990b45f2d95972290364eb2143d6c2ded9` | `5c54d8fdfcf2b399f171d6cf735df35ce3944b2a2a2e87beb029b0db55034eb1` / `d1c4d7aee99c4ce7c719702bfc621e3d29e6acb9420f637e19a68ee62cafe97f` |
| H3 | `b09a99d37bc5fa53afa27d4ff831c9b6f7a176f9e5bb2cd9888679e841af2682` / `469d0b7eeaa558625306270bb884cfe5fabb69acb084374c0430d7d8b7378f95` | `d1c4d7aee99c4ce7c719702bfc621e3d29e6acb9420f637e19a68ee62cafe97f` / `6178182ab7fc2f3b42988da347e399bb2ef216281274fd724b9f07fd7f625622` |
| H4 | `e3e99ec45618efa8e38066513b647c97140bf914d956b7b122cdccba058e0f12` / `a3c56540e6d557c56a022f3fba5950ea665ae834d749629c369391b34ec2c3db` | `6178182ab7fc2f3b42988da347e399bb2ef216281274fd724b9f07fd7f625622` / `3f384f63d3cc26a26cc7a64d1823eefd266b1e196b1f431ed0bf5ebbe213276d` |
| H5 | `dd8c82767d92533c019477ba87a7740bbe57a80abe1ee113cb337edeed90837a` / `eed6eba9d1a911fe829b01ab7684ed7a1e584885ed595084414cd8d4392d8f47` | `3f384f63d3cc26a26cc7a64d1823eefd266b1e196b1f431ed0bf5ebbe213276d` / `c17a774a87c8ad466b7847bdbe1cc1c7e325880d50bcdece8b1eccbb62cc0d93` |
| H6 | `4be8fb5ec6488f1a76c1427af9842301044ace451d1682a9fe3ad895c1cff378` / `382fb7c3d557b69e2921edc494545cf72f43e03a2f3d9b97840c4a410a8da720` | `c17a774a87c8ad466b7847bdbe1cc1c7e325880d50bcdece8b1eccbb62cc0d93` / `693a5431d7e6162d7a9d59197cdf1bc11e27f6685306a6095e5e66d6bdc86400` |
| H7 | `69d0fbb5f8d7db1024f317905ea46d7137f710308939d64115b41eacb3ec51ee` / `fe6601dc4fb8c7713e3df6902c5fc7e74a60ddffc786a1e29622a2008d2cdc82` | `693a5431d7e6162d7a9d59197cdf1bc11e27f6685306a6095e5e66d6bdc86400` / `e29dfe4c22ae809b26aa3f40c72af057dc4e0e9b893a3f075504c81a6d1b5663` |

`backend/src/test/java/com/onecall/archtests/architecture/CustomerCatalogOfferReadAclBoundaryTests.java`

Predecessor `147d4898d31b7711fec5f352ad3e046ebb924a89190de25c473cb9597b752358`; current `155e4ff3db00e42c50de8f762a53263c408b4b913c7003166a4e8eba53e2b215`.

| Hunk | Predecessor/current block SHA256 | Incoming/outgoing complete stage SHA256 |
| --- | --- | --- |
| H1 | `0bfb08bb7b8f433a951b21b60485e4bf5c336177c9756e511ca273830c2f32af` / `0a26d01935783286d3c629983c3b0ad3f92ce6679addb914ce908164524736bf` | `147d4898d31b7711fec5f352ad3e046ebb924a89190de25c473cb9597b752358` / `5dc8a8c84ff57633cc66f58e958ac950c0fdfcd1d94f15abcdd99b03767eec69` |
| H2 | `13368bf22d2d5e25183a27a538c677f94807df2e0d81ffb620fd9445324c39fc` / `021e0a14b8bd6f1ab9e0cb6e8ec15e4a0ddc7ac5995ba79d8a355999618978b1` | `5dc8a8c84ff57633cc66f58e958ac950c0fdfcd1d94f15abcdd99b03767eec69` / `155e4ff3db00e42c50de8f762a53263c408b4b913c7003166a4e8eba53e2b215` |

`backend/src/test/java/com/onecall/archtests/architecture/ModuleBoundaryTests.java`

Predecessor `224f1605852762ee9b98f1bb9f86ecaba6c3bf6a11135bfcd53730eef7f55bdb`; current `f85c9d482400dd4e663da0d57a3b05a8f205724ead4264e2851c93cc890e97a3`.

| Hunk | Predecessor/current block SHA256 | Incoming/outgoing complete stage SHA256 |
| --- | --- | --- |
| H1 | `3409c118c5a6d87ae1bed679f65bf20c2dec559f0aa4852e8b2f7a8940f6dcc9` / `dfce1cd9e6be0247418cbfa1f9ad41c2172478e4b2073db63f97c3e09dbf179b` | `224f1605852762ee9b98f1bb9f86ecaba6c3bf6a11135bfcd53730eef7f55bdb` / `f85c9d482400dd4e663da0d57a3b05a8f205724ead4264e2851c93cc890e97a3` |

`backend/src/test/java/com/onecall/archtests/IvrInboundResolveConfigurationTests.java`

Predecessor `b884a1cafad021ecdee42b78c036e8cc0c1681f31ed7141de23dc14afb771345`; current `c6daa47d01a93bbda561d40948b607ab556ed3de5967466967b35e3935acc54d`.

| Hunk | Predecessor/current block SHA256 | Incoming/outgoing complete stage SHA256 |
| --- | --- | --- |
| H1 | `de362ca7b300920b4bad3778299f99305df8b2358c655a13b38344d89027c7a9` / `348db324fb3b0cba5f9e2424dd67be54842a144f0b41a408f9d4da89065eca1c` | `b884a1cafad021ecdee42b78c036e8cc0c1681f31ed7141de23dc14afb771345` / `c6daa47d01a93bbda561d40948b607ab556ed3de5967466967b35e3935acc54d` |

`backend/src/test/java/com/onecall/archtests/IvrInboundResolveWebTests.java`

Predecessor `0df8cd8705f20b2fc8dbcbc68f5c5e3623dc5c9d39c0416e618a2ba042b9d25b`; current `560ed87e394b4bf8fdc54f027980ece021ddc3b3c096434bf36848ea083a8992`.

| Hunk | Predecessor/current block SHA256 | Incoming/outgoing complete stage SHA256 |
| --- | --- | --- |
| H1 | `0208072c705e6df18e2b68e281b3bf6d1f18f05b57648871ee8c35ec89613d8c` / `5afe3765419a72d24b511817fc2c24de4d71f5213f142cc2d55c7c02967c0b5b` | `0df8cd8705f20b2fc8dbcbc68f5c5e3623dc5c9d39c0416e618a2ba042b9d25b` / `6f54b78092257b6413184431916cfd3cba9bf4cc0a782dc4b4fb0e56aa6ce2ef` |
| H2 | `332dea8b0c8359024a852ba12f9fdd34f980446ae1c5de05c8d9c0d9df112604` / `458b16ba836f2745378caa7e6dc5a13b9fbfb8217743efda91fd25fc8cc7e293` | `6f54b78092257b6413184431916cfd3cba9bf4cc0a782dc4b4fb0e56aa6ce2ef` / `560ed87e394b4bf8fdc54f027980ece021ddc3b3c096434bf36848ea083a8992` |

`backend/src/test/java/com/onecall/archtests/container/IvrInboundResolveFixture.java`

Predecessor `da8c2970375f2609d72e38c8c272970b2f3a53c999a4747670031448a2f3e71a`; current `498e2af3335652d9f0e2541a948d6da1186f1d1280b5464ac735be5852f44723`.

| Hunk | Predecessor/current block SHA256 | Incoming/outgoing complete stage SHA256 |
| --- | --- | --- |
| H1 | `fc31ea0ef5dad9bb5767f56dc3f39a718ff6aa80243539b17de8025e60b46184` / `14d315e2527f2c4280f39c5c492055b8adf8d938c87a8004c8f7aa1f0a3766df` | `da8c2970375f2609d72e38c8c272970b2f3a53c999a4747670031448a2f3e71a` / `498e2af3335652d9f0e2541a948d6da1186f1d1280b5464ac735be5852f44723` |

`backend/src/test/java/com/onecall/archtests/container/IvrInboundResolveRollbackIT.java`

Predecessor `597251f47f5a7a949a4bb7abad57f79cddd0c653cf1973d6cbbd5db3435812a7`; current `21f2820b1e9e668ef1e728072e3497b7ab42505f0bfa7e69b8ced9e9ddf1b32e`.

| Hunk | Predecessor/current block SHA256 | Incoming/outgoing complete stage SHA256 |
| --- | --- | --- |
| H1 | `91d4e8f29b97c3ab81b6dfba3992745f89bbe5bc169aaf4b01196af0bb7f6293` / `ac6130b221bbc9e163189483c09acace5682d6a75202848be688ea33189a817b` | `597251f47f5a7a949a4bb7abad57f79cddd0c653cf1973d6cbbd5db3435812a7` / `21f2820b1e9e668ef1e728072e3497b7ab42505f0bfa7e69b8ced9e9ddf1b32e` |

`backend/src/main/java/com/onecall/core/ivr/internal/inboundresolve/IvrInboundResolveService.java`

Predecessor `1f65372f99c1ca151addd5d92d604f57bd4b88b70eb96580fe8e2d8894536da3`; current `610e1c790bb0789a35b65e0f88be5e9efa7efaf2807a3bbe623c7f633fd91be1`.

| Hunk | Predecessor/current block SHA256 | Incoming/outgoing complete stage SHA256 |
| --- | --- | --- |
| H1 | `412f78f8ea21ef2fa0d58636fc6c96431cb88808dfb86de6ed9b4bb5db2d194f` / `0109d8742bf2769ee4ff136191a2be8d4662278bbb1847d0565572b6a588b478` | `1f65372f99c1ca151addd5d92d604f57bd4b88b70eb96580fe8e2d8894536da3` / `610e1c790bb0789a35b65e0f88be5e9efa7efaf2807a3bbe623c7f633fd91be1` |

`backend/src/main/java/com/onecall/core/customer_iam/internal/web/CustomerBoundaryFilter.java`

Predecessor `665e76e3c6d33f02147e241dd2aed1c767aab3f7a8846cf8b2ec316030cd9ec7`; current `5f660b7bec81f1e10b14f8561d1bb4fe9ce4427afefcf812c8dec00120cd73f4`.

| Hunk | Predecessor/current block SHA256 | Incoming/outgoing complete stage SHA256 |
| --- | --- | --- |
| H1 | `8373bc080da71dc87e9f58766e14ccb0c7ce6994802a3ca3b278d031a7e64a7b` / `629dbd504f2a862124f39b2a7685979db875d99a53b9d51185c722807f712ab4` | `665e76e3c6d33f02147e241dd2aed1c767aab3f7a8846cf8b2ec316030cd9ec7` / `5f660b7bec81f1e10b14f8561d1bb4fe9ce4427afefcf812c8dec00120cd73f4` |

`backend/src/test/java/com/onecall/archtests/architecture/OperationsCatalogVersionBoundaryTests.java`

Predecessor `f9de06a4eea2ad55476b32911b57d6f686234a6e23049e3397ab706b0e7d64a4`; current `9fd06bee3f3674bae39755204558d1acce53cc8bc00a6ae40a8763834bf3ea87`.

| Hunk | Predecessor/current block SHA256 | Incoming/outgoing complete stage SHA256 |
| --- | --- | --- |
| H1 | `1c4903ec9fba5aa16c5879700893d0586290fa80a2bae6f363fea75b33730c5a` / `ac56e390b8fa6e7a4ae628050abc96610a8d20fffcad1b5a13109f6cb438efac` | `f9de06a4eea2ad55476b32911b57d6f686234a6e23049e3397ab706b0e7d64a4` / `9fd06bee3f3674bae39755204558d1acce53cc8bc00a6ae40a8763834bf3ea87` |

`backend/src/test/java/com/onecall/archtests/architecture/OperationsCatalogDraftBoundaryTests.java`

Predecessor `2927940e8d39d591c3894a1b77ce1867a049a94c0f2bc8ad5b33e3c6cb36c120`; current `f9ddf2e4d19c0dd9c5c321972c2fd3bb9b6a398cf0695c41839c577e6dbb4d13`.

| Hunk | Predecessor/current block SHA256 | Incoming/outgoing complete stage SHA256 |
| --- | --- | --- |
| H1 | `5216bd24f8fd79429082854ee7a37fcecc2b6f31d5075157e832b659d841eed5` / `3c29229747c6c30dcbba904423958d1e124c4d4c5aa9c636ee3893b43470d58e` | `2927940e8d39d591c3894a1b77ce1867a049a94c0f2bc8ad5b33e3c6cb36c120` / `f9ddf2e4d19c0dd9c5c321972c2fd3bb9b6a398cf0695c41839c577e6dbb4d13` |

`backend/src/test/java/com/onecall/archtests/architecture/CustomerOrderCreationBoundaryTests.java`

Predecessor `bd62fdb84705b1051ec0b386d3b09e87ec0ef38afaa492beb6a6df30a82908ee`; current `bc5115713a7fe92d01d4b5f01c7728160817e7b8ab9e8ce241881cb113322b33`.

| Hunk | Predecessor/current block SHA256 | Incoming/outgoing complete stage SHA256 |
| --- | --- | --- |
| H1 | `ca922fa893554f2441603f08733742a5315f0ac1ff9a2b6f9727e7c649030cbf` / `d0fb3fcd0d00bb07f396c6e0010bc535162b80932bf2feb611836615e05261f7` | `bd62fdb84705b1051ec0b386d3b09e87ec0ef38afaa492beb6a6df30a82908ee` / `c9d6693252f66a20bd5d11572081b5db290010a2e7f170cae31d299a51dfa907` |
| H2 | `36b7861634e2c7fa98bb78d50f379464ac321c3beff6caef4474e68e778415bd` / `cc3ab33c0094e329184a26b7ee5190f46ec4c433d38e9909c8f7c7f50bfaf4e9` | `c9d6693252f66a20bd5d11572081b5db290010a2e7f170cae31d299a51dfa907` / `bc5115713a7fe92d01d4b5f01c7728160817e7b8ab9e8ce241881cb113322b33` |

`backend/src/test/java/com/onecall/archtests/architecture/CustomerOrderReadBoundaryTests.java`

Predecessor `b6aff61e0a5e97feb60633f353d82fb5596364d34579aafbff6d20306117033e`; current `b75681fc225445530e1d8027819b2cb7f711603e9a50e6c831db6cc9acc2d69d`.

| Hunk | Predecessor/current block SHA256 | Incoming/outgoing complete stage SHA256 |
| --- | --- | --- |
| H1 | `6352a5f32a1b6af642fc457dc997f1129e6ed23974f48fa1841423347f405093` / `3f28f3cc79cade4d34d56474c00f7e862fc661cd9f680e371b2db2018bc4280c` | `b6aff61e0a5e97feb60633f353d82fb5596364d34579aafbff6d20306117033e` / `b75681fc225445530e1d8027819b2cb7f711603e9a50e6c831db6cc9acc2d69d` |

`backend/src/test/java/com/onecall/archtests/architecture/OperationsTrialPolicyWriteBoundaryTests.java`

Predecessor `d8353003e531b8141a69fceb8169249ba138c64ee7a35e04fd8fe207a99dd287`; current `64f7685300afa54d53b13c4a87b8f137542bd7f261e7e573049a3ff648674254`.

| Hunk | Predecessor/current block SHA256 | Incoming/outgoing complete stage SHA256 |
| --- | --- | --- |
| H1 | `53365d43e387f059a54e2a1976cfe35b1b3a7c400e5bd0917c0fc4db917ca05b` / `0eb1835b11856a5bf139066c4481c01e4129e358c383ef1b68a7e0258e8f5a41` | `d8353003e531b8141a69fceb8169249ba138c64ee7a35e04fd8fe207a99dd287` / `64f7685300afa54d53b13c4a87b8f137542bd7f261e7e573049a3ff648674254` |

`backend/src/test/java/com/onecall/archtests/architecture/CustomerOutboundCallTaskBoundaryTests.java`

Predecessor `f338d24290d02114ddd4a6bf420991f3225b0e4f6082a4c5f17060d9834a6868`; current `c274a249517f8eaa598d42c3a16073f9d7bd7c62b510d4d14831f432737815a7`.

| Hunk | Predecessor/current block SHA256 | Incoming/outgoing complete stage SHA256 |
| --- | --- | --- |
| H1 | `72c976d4ee57c4f821b2327e07e6255152a22a4fa50944d19adfac32d5aaadd7` / `cd4bf42052f35d7c71ac0030bde73a036fa84a602bcae107ccd04dab37fc0d5a` | `f338d24290d02114ddd4a6bf420991f3225b0e4f6082a4c5f17060d9834a6868` / `c274a249517f8eaa598d42c3a16073f9d7bd7c62b510d4d14831f432737815a7` |

`backend/src/test/java/com/onecall/archtests/architecture/EvidenceRoleIvrAssociationAclBoundaryTests.java`

Predecessor `ae4a1196ad2b4c9603dd0ea1a0c47a3f68b4320de1b6fbceb21a22cae4399a27`; current `1a994fa87aa75c7ea196947c6ade683db6320c786274c082c46860b619e01a64`.

| Hunk | Predecessor/current block SHA256 | Incoming/outgoing complete stage SHA256 |
| --- | --- | --- |
| H1 | `92698c11e66b987c36684f294ae32d6b4db3462795104f83c8f78005707d9cbd` / `8646eda0ba20d1638cf3690ebfb5d329fba8276bd270ad7d057c2d2386a0d012` | `ae4a1196ad2b4c9603dd0ea1a0c47a3f68b4320de1b6fbceb21a22cae4399a27` / `1a994fa87aa75c7ea196947c6ade683db6320c786274c082c46860b619e01a64` |

### Evidence hash ledger

E is local disposable evidence, not a promise of permanent external hosting. This ledger authenticates all retained top-level logs/metadata/JSON and relevant helpers at report assembly. The final report and post-report scope/log are hashed afterward externally. Prior failed logs and copied authentic XML remain under E, including distinct complete-run directories; none is renamed into a success.

| Evidence file | Bytes | SHA256 |
| --- | --- | --- |
| `b4-baseline.log` | 36 | `68a33b860738f3145fc776e811cee1824508b1ee18a53d66333d66a698436fd7` |
| `b4-final3-corrected-driver.log` | 586 | `e199067eb4777b3e72b87e5011789ca2fe49936becbe538b8fd755fdf5880fd5` |
| `b4-final3-driver.log` | 912 | `a4ea6f7a77d926212e355449da725223cbaee917b92253871e991632e4fe6d76` |
| `b4-live-driver.log` | 3616 | `4e96b8c5da4cc90e5dbda4767c397ea304403191bf265ac14191785fecc05c68` |
| `b4-live-final-driver.log` | 356 | `38015bb5156408b6bbe648f69a8fd79a3361b7176030cffc19b1d2b3ebea9b6e` |
| `b4-live-probes.json` | 106793 | `462fe76ffc97577682969a3af0091243266da6f87a8ba92fcfa4de042c1fd06f` |
| `b4-live-probes.py` | 4163 | `2428dd334f4072768b18a85ee2b768006121caf865c9322a4baa0c02ba4267a2` |
| `b4-restored.log` | 36 | `68a33b860738f3145fc776e811cee1824508b1ee18a53d66333d66a698436fd7` |
| `b4-test-literal-0.log` | 318604 | `ca39ed5e8e727e0f4164c40c00e08465cebfbbd646f73125c4d20bbbd62c6532` |
| `b4-test-literal-1.log` | 318644 | `b433d0460e024b2f859f2dfc984eccc841ba9ee051856917147298f341a95d3f` |
| `b4-test-literal-2.log` | 318632 | `079721592f36cfaec7d546105495109fd695464fd96a6a15562245fc7f8fb8f6` |
| `b4-test-literal-3.log` | 318627 | `12e1de26c9a1e2d419672b5e9a9b3dfc08b72350c65ff55b79fe764d7e361171` |
| `b4-workflow-token-0.log` | 318604 | `01c84bdafbdbf11ea7e80d88ae010be2abd64bf9fac79241e4b570071d0faa5c` |
| `b4-workflow-token-1.log` | 318644 | `6f5f2e720fbf5b1782e2f20622f4d0c0eebec381cf5b7d21969e1ceff8b9232c` |
| `b4-workflow-token-2.log` | 318632 | `08f2b725d5866992da68e70f50e79989029af71a5bda558105f8b7aac086f00b` |
| `b4-workflow-token-3.log` | 318627 | `18997ff862a5d0ef9f8168a46a8f1eeeb4d318754d25588cfe1f43bfc3566052` |
| `baseline-contract-3.log` | 569 | `61f86973e92c6d60c4f596c168d441c6b12b8e0600199a16a8a9e3413c695c65` |
| `baseline-contract-6.log` | 775 | `085752aebfe43c33837fac5f13cf840f7e75d5466b5270c33e4cca8063751280` |
| `baseline-contract-7.log` | 847 | `810029be650c4b6e06694ecf26389eff7e6d90e237dd50bd3285c6e26536dba9` |
| `baseline-contracts.json` | 2506 | `d4fe8b98f53b5b81359b9681fbdb24e055b6c91a009ceab1f15d1c111b0309d0` |
| `complete-manifests.log` | 412 | `3bf9271d0cd9e83413c8bb6cf281610000ac3f4cbc22c446b8e35cd83cf95b46` |
| `complete-manifests.py` | 3779 | `605035ab6639f072953c4ae5de0929cee1e21ace515a252842f21cc121849120` |
| `complete-source-manifest.json` | 58924 | `efa2d5fb0d5cd23808d6b0f326710919de0dbc5edf55592520e101cba4e07937` |
| `continuation-environment.log` | 2371 | `2651a148ad811efad88464ab89f0e3272f76f98f3b0d808b3b750a3db32f85f9` |
| `contracts.meta` | 228 | `8b065bf79d41e7b568588cb915b8dac170c0ae84b5d2b3d180a9b6f5e63f7190` |
| `diagnostic-fixed.log` | 263 | `58683bfe8221c0f9545089e531449b1403eb5a8d02c031d21ce377a7cf1fbc5f` |
| `diagnostic-fixed.meta` | 257 | `4a4361c7d0272674aa75974d25ca538f030265c305780cddce3bfe751ac96b34` |
| `diagnostic.log` | 548 | `bb144ba6c5e50581e13592cf08371fb669e5c7950a3c9a913d472ae64d598874` |
| `diagnostic.meta` | 261 | `512ee80dff8bef2d804048e19016f5699e3853226fbe0f15e7aa361f1206c9bb` |
| `diff-check-intermediate.log` | 5715 | `efd5623fb38e154c456c09b2d55823b505988415d2f6c55a915a3e9a6f3f3e06` |
| `extract-runtime.py` | 1676 | `21f530a3b169e1f6b84aed889bea04ff272a4b2086886eb93abf80b9cec9b586` |
| `fast-contracts-3.log` | 3987 | `ecfd019e5baf747214d658ec82183660c85749e2594920d9381f825f3f888bd8` |
| `fast-contracts-4.log` | 834 | `b6f4679700e40b4abd7cb9e8f6169a3088220684591e4389e5405662232a9863` |
| `fast-contracts-5.log` | 19438 | `25c36ad96c2cd00b4841d7eb969d02f1f0b6e8841c7fb80e7aa7f112f48cac65` |
| `fast-contracts-6.log` | 89 | `93cf6058b7fc5e35b0843f4f8fe93cbd65b03953b80a7552aa3b9f178329653c` |
| `fast-contracts-7.log` | 89 | `93cf6058b7fc5e35b0843f4f8fe93cbd65b03953b80a7552aa3b9f178329653c` |
| `fast-contracts-lf-3.log` | 569 | `61f86973e92c6d60c4f596c168d441c6b12b8e0600199a16a8a9e3413c695c65` |
| `fast-contracts-lf-4.log` | 834 | `b6f4679700e40b4abd7cb9e8f6169a3088220684591e4389e5405662232a9863` |
| `fast-contracts-lf-5.log` | 19438 | `25c36ad96c2cd00b4841d7eb969d02f1f0b6e8841c7fb80e7aa7f112f48cac65` |
| `fast-contracts-lf-6.log` | 775 | `085752aebfe43c33837fac5f13cf840f7e75d5466b5270c33e4cca8063751280` |
| `fast-contracts-lf-7.log` | 847 | `810029be650c4b6e06694ecf26389eff7e6d90e237dd50bd3285c6e26536dba9` |
| `fast-contracts-lf.json` | 3653 | `f11911ff62344044899e7a831162e0f038eddf6480781609003db098b152beac` |
| `fast-contracts.json` | 3719 | `5e2506f9f3865210e0d640add5e4fce9c28da284988560b4c7496a9ba047a59d` |
| `final-audit-before-report.log` | 899 | `3f746af8364e934df012fe5e1827a08679a3e44999796af9b6521a5ab37bf9df` |
| `final-audit.py` | 4504 | `f6a94f425ca3c1a34b2b8a4f5bd0ac32c7d82deaa7ef9ec31a7758af0d9ac6c7` |
| `final-four-native.log` | 1138873 | `0a3bc4dab2b590fee90cb9698fa4a251e8b3bb2908fc4512d2e804fbc6c14094` |
| `final-four-native.meta` | 366 | `28d1df716fdb509665c32884c3cafb1cd964879dd7502edb7a495bd502903b60` |
| `final-item15-b3.log` | 4261 | `79a4e7e9abca2574dcb1b23e085895b08d2b399100694d688916553deecdbd2f` |
| `final-item15-b3.meta` | 510 | `73a45115c652e01b0d4ddad646e9bb12f70472c7a7f6da096046d3cc185e8fcd` |
| `final-new-units.log` | 4605 | `32504c10ea1aa2de3ec81d52defe5adec5b51d7abccd77c7d501a6b80a8a117d` |
| `final-new-units.meta` | 515 | `bb3e7a093a3fc5f11334875964e947bd5d9e9a68b18fcfc9ff5efa0a754de54b` |
| `final-openapi-check.log` | 2824 | `e6703544396011cc4cb1de3f05aff5941f6ddbedfba3c99b4df79c0f4d8f8d84` |
| `final-openapi-check.meta` | 214 | `d9b4dfa986968f624e045821b979bd71cf5a7db6afa70741f14aedf80d4b9219` |
| `final-openapi-ci.log` | 1190 | `77bb140d6669f3ee6a937b8c0567267c1d66231f381c495145703161bc185c61` |
| `final-openapi-ci.meta` | 204 | `4b41ab98cd88529b3c082c4e2a314c88349ffdaea8348afaf51e3c93bf4c4659` |
| `final-python.log` | 190 | `f3198831e6a846eea0675a2da7bf9f4b14b2381c2222ec2126eb2afb5d70423d` |
| `final-python.meta` | 252 | `55258494d177249d73a20204028558d28e8262b8c242ed7073521c64966cbf9a` |
| `final-runtime-bodies.json` | 1728 | `c372fe78eefe83c0852314f5fcd2e7ec4279e000e531128d2f6636c28f625acd` |
| `final-runtime-body-3.log` | 1460 | `a7c4b282be2d9791f87bff76f8e4d227ae249e580a44cec52ec6f2db3629e128` |
| `final-runtime-body-4.log` | 39431 | `294763be735a30094db45666efd7340bb71ce273eb3162da6a4bafa1910146ec` |
| `final-runtime-body-5.log` | 1216 | `7a3efe5610bbc8cb265e1e4090ec5d7cb8a3334fc0f0f08d07e35b5d5b0486b7` |
| `final-scope-before-report.json` | 210401 | `a99dbb9b29879087c237892693bc98ed59243a8bde5e9ae1131632be1ba02085` |
| `final3-python.log` | 441 | `a563d29a6dee0813f0307fb4d7dd855cf66db60c3d6e1a13810a9480796ddaf5` |
| `final4-clean-unit.log` | 478021 | `8a05f548d2b635309a01a778709fb724069b915958d1c96fdc25290b46964283` |
| `final4-clean-unit.meta` | 210 | `7a412e90323da18c13798b98339ec78276249d8dcc6a35917a03c3d5965b3fb5` |
| `final4-extracted-driver.log` | 438 | `ab793e44ddf633cdf7adfb0b169bea63ceede7943178daa703840f750389bf53` |
| `final4-focused-native.log` | 1141664 | `03199bfe078ca0406e8a61929f929c6ab7c0725e5941bb6baa23bc37712955bb` |
| `final4-focused-native.meta` | 366 | `e95e52b135a54d01b06377e96c913ee02f5292b4c0a3ff4ef2da54bc9ebc8bed` |
| `first-final-audit-after-report-failed.log` | 995 | `05c03fc1c4d4b8e2c491c5df7c3a6299caf9c4118d862e3a331abd3e870f1be3` |
| `first-runtime-bodies.json` | 1728 | `d67e6bc0e49f038a2e09df870dae510bccadde24e356ded05c8a66f9b39e7f3c` |
| `first-runtime-body-5-failed.log` | 772 | `2e1f5d6a8a53b53b6a7dcda67f5c92aaf393bde612b5c99896a9377398b327b5` |
| `focused.log` | 8317 | `7773ba5169e5dbf1cf8f3b4f23fd6549fafc6e406744925f9c0df625d1289b49` |
| `focused.meta` | 270 | `d23ef37401ea487c13fe830d56d2da7abfc3663ab3130858805bce5a2373e523` |
| `full-clean-final.log` | 480359 | `9da767911cf5ade41642099a5940f5a6900c3e0daecc68f8b4afc255e423817f` |
| `full-clean-final.meta` | 229 | `b2d08b4ff421cf6edb0f032a21eb6956c6b83a73cf27ad45ab5a493fb9bab6b5` |
| `full-clean-final2.log` | 4009190 | `dc2ec776b8bcc8d07c344cd7843357889ad7b0ca21d3d464562acbbdfae0197a` |
| `full-clean-final2.meta` | 229 | `d990317941b166b39fa19820fd858baf434c638125f479a6a19e2cf61d3608a8` |
| `full-clean-final3.log` | 4009166 | `8f3bfbf968387decd86dec750ac851999900e8f75f123b0e7bec93c805741861` |
| `full-clean-final3.meta` | 229 | `62ba9821bb04be45b953f8e7b677c369c228ae1355fee27bb55e2e98b568aa12` |
| `full-clean-final4.log` | 4009172 | `2d58ac486972a19e68c0c9368c83790e43c407f36df6a263f108ef576146fb8f` |
| `full-clean-final4.meta` | 230 | `c0b178f4379abc760c4164bf88254c1937e54d1aeda91f863963fac5c0b8d5ce` |
| `inverse-manifest-latest.json` | 16589 | `615d7d1e961bc52207a257b0f18bae822a1c741a88600b1ed366d5ab1b748360` |
| `inverse-manifest.json` | 9048 | `7523a2b8265357bf16c8b15d8177a3691257e573031626733ef8aa6a80270877` |
| `latest-compile.log` | 5033 | `1e527e4cdf6ead0f2a28ab8e153fa260490d1713bea7a3ccfddc3196e3a3e710` |
| `latest-compile.meta` | 223 | `a5fc2d5c095a116a7a6443052346e1239f2e8522b88d21a1b53ebd93cd8c8d43` |
| `native-all.log` | 455650 | `300efd8a5e1857d125a955158e6b3d37fcef2c0fb3920723ca8b3df5d0307431` |
| `native-all.meta` | 288 | `4e33003a5b487fd95b00fbcc58271d06cde85f8cf144d098772b05f7deb03ce5` |
| `native-first.log` | 711122 | `046a53ed1f70885b95d8cdf9c5e94c73198e0b4e586ccde042063bd9082ab565` |
| `native-first.meta` | 272 | `918a3d9851c384d7817c17c3d465040b72b72edb114f1fa57440bd4ee9bfe01d` |
| `native-four-final.log` | 669193 | `02b8d39c95f9c2c53b558db50011011c5acabdf9d496b1e3a8af3a70249f3675` |
| `native-four-final.meta` | 210 | `be5b511ec80a7534ea61b1b260ed0fc61f954c6ac459757694f4a9aef5bd9948` |
| `native-four-retry.log` | 664211 | `41424bcd93e382791e47b900384be155f164d330c318215bd2200d18dfcc09dc` |
| `native-four-retry.meta` | 401 | `b88b53fa772aa769d10306168e24e93995234a15dbfdbc461e4d566be22a8a4f` |
| `native-latest.log` | 527475 | `e336dd4446aeb028f598548f1bac5919bb41d337e5c6084d403e65653104937c` |
| `native-latest.meta` | 288 | `848c4af5a1ef0ab9a47f5271bfd1afc9ff3d31588d9b5336be48f41cddc90cc1` |
| `native-second.log` | 107517 | `81dd6bddef3785e512dacf477cb7555ced74db0cdb98382b0372ef9b8eeb885a` |
| `native-second.meta` | 287 | `21b5f4251cd81deac58e2a59dfae190db3da0b7ca71beae142498cd8f54b62b9` |
| `openapi.log` | 4025 | `7cf4e6aa83a73f602db389c8f356043d5e714bb4cd1ce7fa46002360ff639e70` |
| `path-fixed-compile.log` | 254 | `92fa059a402b8a15218617cb44b9eb316cca9f9df08f51a2354c02c4f3942f0e` |
| `path-fixed-focused.log` | 4531 | `8dbb866b9172f661f37832fe838a269b698817032f103c9417f66f180ff8d213` |
| `path-fixed-focused.meta` | 318 | `f9ebf830196cbf1fb9e2fe789bc720618f7d7fa790e28a69bfeaffa6150e099a` |
| `post-selector-boundary.log` | 5189 | `f06a431a6f17e8ba10b482917e1da956a42828d096c7f41aa6e83978f18c9230` |
| `post-selector-unit.log` | 10609 | `3c698c42e78e7c955a2e8dc5f9c490991cc05e37ed77ca98049876cee900c112` |
| `python-fixed.log` | 190 | `065c41f49bb96e3fdb9499d90893e2b32c8bb3a86edb2757e533dba5d0b65a9a` |
| `python-fixed.meta` | 251 | `14f48d14530539f913a62cd45f94d755d8d45f17ba80e59b0289fb78cbf97fc2` |
| `python.log` | 9174 | `cd7d97d91f7a16d80020795b513573c4307d72b47ab0380a2ad01f2ffa7d7268` |
| `python.meta` | 251 | `97c2349aad7f9714d37b70588ed573025a256951016ac151b5a357e492d19d79` |
| `refresh-final-patch.log` | 136 | `59373de7a78bd3cc48befaaed0d82aac7d63110ffcf13ea4aedcfa9329d4c33c` |
| `refresh-final.log` | 18 | `b77ce970c464fc252d2716d51bd8ca13ebf8dd1de9a375a5b031c09121d5ff2e` |
| `refresh-final2-patch.log` | 136 | `59373de7a78bd3cc48befaaed0d82aac7d63110ffcf13ea4aedcfa9329d4c33c` |
| `refresh-final2.log` | 18 | `b77ce970c464fc252d2716d51bd8ca13ebf8dd1de9a375a5b031c09121d5ff2e` |
| `refresh_inverses.py` | 4501 | `0ea7aec6dd15aee1bedd5633477be04930472e5f79e44b47c869a106a0963914` |
| `role-compile.log` | 3290 | `92c737d44101f62726280e7156ff5faa10bd6d8d1334524f46fc39d7b30fc6cb` |
| `role-final.log` | 12959 | `5822fa20c2150d5efde56385133910bf6470e4dbd0cba1b3c46b40ae9c5e5f0b` |
| `role-final2.log` | 12991 | `4b0e65b0f0261595777646fa0ba5e690541ff0d6dd94cb68cbcbdacdf58068a1` |
| `role-final3.log` | 10582 | `95e1432a5ef5e9fde0d6ebec300bbc338cff047085a101c325d56f1599d996f9` |
| `selector-final.log` | 6099 | `6945149959f4cb62e98d226ee80300eabe9cfd6219e3fc5774508a64a92fa1cb` |
| `selector-units.log` | 9469 | `73b9b5265efd794e720019bad8c5a455056422d9518d31d522c023082234295b` |
| `selector-units.meta` | 506 | `b3734f31875761ce0277a9810d09cc1f49d26d40115eebad8d22d1c78067c26b` |
| `source-witnesses.json` | 16485 | `488bdaee94d97dcd3ba6447033ca129d7d50665c66f93983bcf79695b6036bf0` |
| `units-batch-focused.log` | 6099 | `849dbe2e9c583878dc1fb9b80ffa708b73ab7615f9745692b0096b77f791f896` |
| `units-batch-focused.meta` | 273 | `b19eed9f21a1cf611e15cccb42e7e2abb3c48efd8963078b611d2b377c980853` |
| `units-batch-item15-b3.log` | 7232 | `b48437a8bc45221632f9d34e2709ab9132d35ef23577992b6c859897785e9ce1` |
| `units-batch-item15-b3.meta` | 510 | `fadfb299d7a64c4bae892bf9073ba3567eee5e07a82c37eef683ad0627b949a1` |
| `units-batch.meta` | 275 | `05c12fb49b69d53999a0c9f0f219954816c3646de6f136bdcff03c290fe5591b` |
| `units-final-clean.log` | 484469 | `1a69ddc49808d23a5d6d08b8e7e2dd2db5b206277590f0a143659b5241d5a92a` |
| `units-final-clean.meta` | 210 | `7d2878d25d841524d703aef94df8f24d6c839afe90e03c1e7de0cbc62d7c34d5` |
| `units-fixed-clean.log` | 5570 | `0ae06a62c0a23e8dbf44a45c6568f3873af4d6a18dee174b15de2fcf570ffd78` |
| `units-fixed-clean.meta` | 210 | `8899e8020607612f85fc7fbd05f8f9111ea65ff68389faabab84941e717a1761` |
| `units-fixed-item15-b3.log` | 5755 | `635865c958243a50eb9cc2c85a69d67f878b7b76fa9e12a82d03c5d024ea9a0e` |
| `units-fixed-item15-b3.meta` | 510 | `76fa414d2c6c49d6c442b148956cbde7d5a6d17b425b69b61ea57b4cd8fd59a7` |
| `units-fixed-pa51.log` | 5401 | `9e75b5024dfdac2b24b64fffffe5847d2d5abe4e488ef65a3f49dc71245c5a44` |
| `units-fixed-pa51.meta` | 493 | `90d3075a95e31ea98034829478c40463415b0a02e5d02a70f636ddd72085786e` |

The first post-report audit failed `git diff --check` because copied shell metadata contained trailing spaces. `first-final-audit-after-report-failed.log` preserves that failure. Only the report presentation was stripped of line-end whitespace; original command evidence was not edited, and executable source/XML remained unchanged. The corrected post-report audit is separate.

## Preserved prior fix2 — F-PA52-S1-06 repair; validation blocked (historical)

Task `pa52-s1-code-rereview-fix2-gpt-20261224-113602`, starting HEAD
`ebeab11e2e75c35aa79b06d5e29b1b35dcc48eb6`, repairs the finding against frozen
fix1 `f6b76322723dabf0d8ef94f66fe200c3ee4e454b`. This section supersedes no earlier
evidence: the earlier successful full inventories remain historical, not fix2
validation. **Fix2 is blocked, not a clean validation pass or review acceptance.**

### Repair and unchanged identities

- `backend/src/main/java/com/onecall/core/ivr/internal/inboundresolve/IvrInboundDecisionCodec.java:134`: `sameShape` now compares each stored value with the expected field's nullability/type. Expected strings require stored strings; expected JSON null requires stored JSON null. Exact key sets and canonical UUID checks remain. The check remains confirmation-only; PA51 resolve behavior and purpose isolation are unchanged.
- `backend/src/test/java/com/onecall/core/ivr/internal/activationconfirm/IvrActivationConfirmCodecTests.java:50`: existing `rejectsCorruptRowSnapshotHashAndCipherEnvelope` additionally changes each of `callerNumberHmac`, `subjectId`, `callerBindingId`, and `confirmedSubjectId` to JSON null, requiring `SERVICE_UNAVAILABLE` and status 503.
- Existing `freezesExactConfirmationDecisionAndIdentityProjection` also round-trips a matching callerless identity with all four expected-null values. Existing `conflictsChangedTrustedIdentityBeforeDisclosure` retains valid non-null mismatches and now asserts both `SESSION_IDENTITY_MISMATCH` and status 409. No method/class was added, renamed, removed, or weakened; the six codec method identities are preserved.

### Fresh focused command and genuine scope blocker

Evidence root: `/tmp/pa52-s1-fix2-20261224-99qG18sS`.
Working directory: `/mnt/c/Users/Administrator/.codex/worktrees/pa52-ivr-activation-confirm-foundation/codex-call/backend`.
Environment: `JAVA_HOME=/opt/jdk21`; requested Java/Maven/Node PATH used.
Authentic host-local start `2026-12-24T11:38:51+08:00`, end
`2026-12-24T11:40:37+08:00`, exit **1**; host offset is retained verbatim.

```sh
./mvnw -B -ntp -Dtest=IvrActivationConfirmCodecTests,IvrActivationConfirmServiceTests,IvrActivationConfirmSemanticsTests,JooqIvrActivationConfirmRepositoryTests,IvrActivationConfirmationTests,IvrActivationConfirmWebTests,IvrActivationConfirmConfigurationTests,IvrActivationConfirmBoundaryTests,IvrInboundDecisionCodecTests test
```

Fresh Surefire XML: `focused-xml/TEST-*.xml`, nine classes / 54 tests,
**one failure, zero errors/skips** (53 passing tests). Codec six/six passed,
including the four null probes, callerless round-trip, non-null conflict,
resolve/purpose isolation, and sensitive-buffer assertions. All other selected
classes passed except one assertion in the architecture boundary class.

`IvrActivationConfirmBoundaryTests.pinsExactAllowlistAndReconstructsPrePa52Bytes`
fails at `restoreInverse:189`, called through `prePa52Source:184` and test line
240. Its frozen codec inverse requires LF SHA256
`24cf4b3d9d1fadd25e7ab6f00850e8094ece0e4a829e701806ce1b9ca612feed`, while the
required codec repair produces LF SHA256
`f384d423eff07b109cce9d2cde1594d2f765d24936cfd6bb34b34c38deb58ad2`.
The boundary source/inverse registry is outside the three authorized paths.
Changing the registry, bypassing the assertion, excluding the test, or reverting
the required repair is not authorized. Execution therefore stops under the
explicit genuine-blocker instruction without widening scope.

The final unfiltered `./mvnw -B -ntp -Pcontainer-smoke clean verify` was **not
started** after this blocker; no fix2 Failsafe XML or full-suite success is
claimed. Required 177/1532 unit + 69/984 IT = 246/2516 clean results remain
unverified for fix2. Independent source scans still find 2517 annotation lines,
69 container includes, and identical before/after codec method identities.
No earlier XML is reused. The failed focused log/XML are preserved as failures.

### Integrity and evidence ledger

All hashes below are SHA256. File hashes are raw bytes unless labeled LF.

| Evidence / authored file | SHA256 |
| --- | --- |
| `focused.log` | `7711617989a5edb9ccddbdc120cebcf0869bc79a601c87969c8dee4d9569f8b1` |
| `focused.meta` (command/cwd/start/end/exit/log) | `046e4d63018444751c2dc74bce46e9f000f05d3727ff61b2ca75b1c5ba5a8e5c` |
| `focused-summary.json` | `183065084f0b735fbfbf2f27856769bdb88245be437663f76e17acf9d1819dbe` |
| `focused-xml.sha256` (nine fresh XML hashes) | `79fad5a9e0a5f8360ea8e4c6606abc196fe76bf006cbadc725e14f2d173936a0` |
| `blocker-and-inventory.json` | `fed4b6eab4466d3a9bbdec32545a1ed247a40ef129910b55de63eb78f1e17a84` |
| `backend/src/main/java/com/onecall/core/ivr/internal/inboundresolve/IvrInboundDecisionCodec.java` | `4c32db23a5dcd55a062f79c4c7af99d4b8ae9ceb88626bc674b643c5a18aa13e` |
| `backend/src/test/java/com/onecall/core/ivr/internal/activationconfirm/IvrActivationConfirmCodecTests.java` | `9e88a9d3902a11c26a1dabae509322cffecdb9180c19857939d83f42b5b9eaa7` |

Binding plan raw/LF SHA256 remains
`885a1d8e2a93ff8b851ce1402028dc0847257db87c0904d1b268ecd95695f2bf`;
accepted review raw SHA256 remains
`a86775a291adcc2f0996f7a56e70df929c9417ff257638e0582b5081bd3955ac`.
Pre-report audit passed `git diff --check`, both protected hashes, unchanged
HEAD, and exact index-entry comparison. Raw index hash changed from
`212cc9790747539817331c3472405dd16bc883698ebef3df42bb1c2efc347243` to
`9571736f726f1f092039fc14dff372ea5b33047c3f92c17d1c64ab44e17c0645` during Git
inspection; staged paths/modes/blob IDs/stages are unchanged (stat-cache refresh,
not staging). Final post-report scope/whitespace/protected-input/index audit and
this report's updated hash are retained in `final-audit.log`,
`report.final.sha256`, and `evidence.sha256` outside the repository to avoid a
self-referential report hash. Only the authorized codec, existing codec test,
and this report are authored; the preexisting private untracked `.codex` is
untouched. Maven outputs remain ignored; no new tracked/untracked generated
paths, staging, commit, push, PR, external action, or re-review is performed.

Residual risk: full clean verification is blocked by the immutable inverse
registry, not demonstrated passing. Controller authorization is needed before
any corresponding frozen boundary/inverse evidence can be refreshed; this
report does not grant that authority or claim hosted CI/production assurance.


## PR #65 accepted-finding repair — PA52 S1 (December 25, 2026)

Task `pa52-pr65-fix1-gpt-20261225-143148` starts and finishes on HEAD
`e574ab72e42c4eecafe37e0447cb302fea1c4aaf`, branch
`codex/pa52-ivr-activation-confirm-foundation`. This appended section is the
current PR-fix evidence; every preceding implementation, review, failed attempt,
and historical blocker remains retained, not rewritten as a new result.
Starting report LF SHA256 is
`995a96ea61307386e1a3589ff9012c79e09173b035cff95471489ffa0ba423ea`.
Binding plan LF SHA256 remains
`885a1d8e2a93ff8b851ce1402028dc0847257db87c0904d1b268ecd95695f2bf`;
accepted review `docs/reviews/pr-65-review-20261225-140853.md` LF SHA256 remains
`7ad3fa1a239d2fb1f4bf194d7e4c43291f3aacef0f1d8096b802362934bd1ae0`.
Reviewer B's rejected scope finding is not implemented: review/gateflow evidence
is retained. No other review open question is treated as an accepted change.

### Finding-to-execution mapping

| Finding | Scoped repair and executable evidence |
| --- | --- |
| F-PR65-1 (Medium) | `IvrActivationConfirmSemantics.validate` now validates the synthetic generic command with the request prompt, rather than comparing the provider prompt with itself. Confirmation provider prompt is mandatory and syntax checked. `DefaultIvrActivationConfirmService.verifyPrompt` binds that authenticated/request prompt to the captured session on fresh execution and immediately before every confirmation replay/open (including read-only reconciliation). Writable frozen fingerprint conflict checking precedes the session comparison so a coherently attested changed request still conflicts instead of replacing the frozen result; read-only uncertainty retains its existing503 rules. Existing semantics/web identities test matching, nonblank mismatched, absent, blank and overlong provider prompts. The existing native `conflictsChangedPayloadTrustedIdentityAndCurrentBinding` tests fresh and committed same/new-event attempts: provider/body mismatch and null attestation are sanitized503 with full snapshot equality, coherent provider/body change against a fresh captured session is503, and that change after freezing is409. Matching prompts still activate/replay. `freezesMissingStaleAndInvalidContentAsConsentRequired` additionally executes a valid current-policy prompt change with unchanged matching session/provider/body prompt:200 GUIDE_ACTIVATION/CONSENT_REQUIRED with the existing zero-effect and frozen-result assertions. |
| F-PR65-2 (Low) | Existing `IvrActivationConfirmRoleLeastPrivilegeIT.preservesPa25BeforeProvisioningAndRejectsAfterBothTopologies` keeps the real fixture's successful pre-provisioning PA25 apply/check, then checks actual stdout+stderr for PA25_TOPOLOGY_REJECTED and nonzero exit for check/apply at both three-role and four-role topologies. Before either failed mode and after each mode, the same serialized state is compared: role attributes, membership edges/options/grantors, schema/relation/column/routine/default/database ACLs and ownership, routine security/configuration, role/database settings, relevant session settings, and the entire ordered flyway_schema_history. No production role/SQL/schema change is made. |
| F-PR65-3 (Low) | Existing `IvrActivationConfirmIT.retainsActiveTransitionAndAlreadyGrantedTrial` retains its original first-activation/replay assertions and all missing/later/inconsistent-ledger corruption cases. Its added positive scenario captures distinct previous/current eligible calls, then uses the real transaction-bound production activation owner and first-trial owner for a previous IVR event to create ACTIVE:2, its valid latest transition and the first trial before submitting the fresh current confirmation. No owner or path is mocked. The actual native issue_first_trial result is observed as ALREADY_GRANTED with the original trial/grant/balance IDs and first-granted timestamp. Complete JSON rows for the ACTIVE head/ledger, prior consent, trial, grant, balance, all pre-existing non-current Outbox and audit facts remain byte equal, including revisions, snapshots, balances, timestamps and expiry. Exactly one current IVR consent is added with its event/session/prompt/channel/action fields; exactly one transition and trial remain; no reservation appears; precisely one new current-decision Outbox and audit fact reference the returned decision ID. The native result is ENTER_CALLEE with100 seconds and no reservation, followed by unchanged replay snapshots. |

**Explicit null/trust rule.** PA51 resolve may omit its request/provider prompt
as a matching null/null pair and captures the approved server prompt. That
resolve behavior and its production sources are unchanged; the web admission
test deliberately retains a separate null-prompt resolve attestation and omitted
resolve prompt. PA52 confirmation has a required nonblank body prompt and a
trusted attestation of the same signed body/call/prompt. Null cannot attest that
required prompt and is503, not a wildcard, inference from ACCEPT, or automatic
substitution of the captured/current prompt. Positive confirmation fixtures now
explicitly attest their known captured `prompt`; they no longer reuse the
optional resolve null. Internally inconsistent provider/body or fresh captured
session facts fail503 without effects/disclosure. A stale prompt relative to
current policy, with internally matching captured/provider/body facts, remains
the normal CONSENT_REQUIRED decision. A coherent prompt change after freezing
remains409; an incoherent provider/body envelope remains503 even on replay.

The native changed-prompt case also exposes the unchanged SQL function's valid
CONFLICT result shape: its receipt ID/revision/result fields are null. The
repository previously unboxed that null revision before the service could map
the conflict, producing503. The authorized
`JooqIvrActivationConfirmRepository.begin` now maps the explicit CONFLICT outcome
to the existing generic409 before receipt construction; successful NEW/REPLAY
validation and incomplete-event/savepoint handling are preserved. The existing
`usesOnlyPreparedOwnedSqlAndPublicFunctions` identity executes that native-shaped
null-field conflict and verifies savepoint release without rollback. This third
production-file repair is necessary for F-PR65-1's required frozen changed-prompt
409, not a schema/SQL-function change or an additional review workstream.

Only the three genuinely affected authorized new-production source pins in
`IvrActivationConfirmBoundaryTests.NEW_MAIN` change. No predecessor/inverse
stage, registry identity, migration/ACL checksum, historical assertion or prior
fix is removed. The exact67-path/30-inverse/21-new-production/94-identity boundary
tests and the unchanged live inventory checks execute successfully.

### Authentic commands, times and logs

Evidence root: `/tmp/pa52-pr65-fix1-20261225-xYiz1X48`.
Each command's `result.json` records exact argv, absolute CWD, host-local ISO
start/end, exit, log hash and XML totals; `running.json` records launch/PID.
`environment/command.log` records the exact requested Java/Maven/Node PATH and
JAVA_HOME, plus observed versions. No historical XML supplies a current result.

| Evidence directory | Actual start → end (host +08:00) | Exit | command.log SHA256 |
| --- | --- | --- | --- |
| `focused1` | `2026-12-25T14:39:30.794973+08:00` → `2026-12-25T14:41:16.246387+08:00` | 1 | `79acb817fdafb51da59023dcbea34a93cb81bc2d68fbe9430f76528bd2ebb78f` |
| `ci-helper` | `2026-12-25T14:40:14.227013+08:00` → `2026-12-25T14:40:16.398873+08:00` | 0 | `ad68e35500f316d84837e49172d6cce8eabf32bb736de01ad2f54b0f23b06c3b` |
| `focused2` | `2026-12-25T14:42:13.618444+08:00` → `2026-12-25T14:43:53.327351+08:00` | 0 | `2bd361baa406ee022395b3df0026ea77ae048f2773cf3c847228c3889397f45f` |
| `native1` | `2026-12-25T14:44:33.226172+08:00` → `2026-12-25T15:07:00.178942+08:00` | 1 | `77e5ed2b1723fc09819b36a91a5f1df85dc51646865b6ba541f712e18ef5cdfc` |
| `audit-before` | `2026-12-25T14:45:18.566331+08:00` → `2026-12-25T14:45:31.427488+08:00` | 0 | `93b90f3c1a32de000432c6a341d2e32908f99d80458a4f27c195f3ebea2ccca1` |
| `environment` | `2026-12-25T14:53:57.194502+08:00` → `2026-12-25T14:53:57.417663+08:00` | 0 | `f549077426c78815445bbfff940d915d53313cdcbe00cda4436effb4dae46670` |
| `focused3` | `2026-12-25T15:07:10.870771+08:00` → `2026-12-25T15:09:11.441287+08:00` | 0 | `e2c8ad97f9090796b596385520bbb584270f6133c59158e4b052b920c410141b` |
| `native2` | `2026-12-25T15:09:11.572534+08:00` → `2026-12-25T15:30:25.923976+08:00` | 0 | `6f6f4d110358efcb330a3bf70da082f278b439ca14be97097860dce981a46c2f` |
| `final-clean` | `2026-12-25T15:30:26.030246+08:00` → `2026-12-25T17:44:09.124156+08:00` | 0 | `33c6ce14d456ba545dd1690112ddfa6eca023919e5e8b067dc96ebcab612f5f8` |
| `workflow-inventory` | `2026-12-25T17:44:58.880847+08:00` → `2026-12-25T17:45:03.558795+08:00` | 0 | `a7c4b282be2d9791f87bff76f8e4d227ae249e580a44cec52ec6f2db3629e128` |
| `workflow-jar` | `2026-12-25T17:45:05.559056+08:00` → `2026-12-25T17:45:20.044597+08:00` | 0 | `294763be735a30094db45666efd7340bb71ce273eb3162da6a4bafa1910146ec` |
| `workflow-firewall` | `2026-12-25T17:45:22.005947+08:00` → `2026-12-25T17:45:28.757382+08:00` | 0 | `b9a88405ec11385748833cb3bf5cd891745c71182e54c51b83902dc74dc98bfe` |
| `audit-before-report` | `2026-12-25T17:45:30.727971+08:00` → `2026-12-25T17:45:39.002216+08:00` | 0 | `744166e67b4bba041c994416212ae35026e8463a40f7246456c215f7c6564b6e` |

### `focused1`

CWD: `/mnt/c/Users/Administrator/.codex/worktrees/pa52-ivr-activation-confirm-foundation/codex-call/backend`.

```sh
./mvnw -B -ntp -Dtest=IvrActivationConfirmCodecTests,IvrActivationConfirmServiceTests,IvrActivationConfirmSemanticsTests,JooqIvrActivationConfirmRepositoryTests,IvrActivationConfirmationTests,IvrActivationConfirmWebTests,IvrActivationConfirmConfigurationTests,IvrActivationConfirmBoundaryTests,IvrInboundDecisionCodecTests test
```

### `ci-helper`

CWD: `/mnt/c/Users/Administrator/.codex/worktrees/pa52-ivr-activation-confirm-foundation/codex-call`.

```sh
python3 -B -m unittest discover -s .github/scripts -p test_ci_validation.py
```

### `focused2`

CWD: `/mnt/c/Users/Administrator/.codex/worktrees/pa52-ivr-activation-confirm-foundation/codex-call/backend`.

```sh
./mvnw -B -ntp -Dtest=IvrActivationConfirmCodecTests,IvrActivationConfirmServiceTests,IvrActivationConfirmSemanticsTests,JooqIvrActivationConfirmRepositoryTests,IvrActivationConfirmationTests,IvrActivationConfirmWebTests,IvrActivationConfirmConfigurationTests,IvrActivationConfirmBoundaryTests,IvrInboundDecisionCodecTests,IvrInboundResolveBoundaryTests,ModuleBoundaryTests test
```

### `native1`

CWD: `/mnt/c/Users/Administrator/.codex/worktrees/pa52-ivr-activation-confirm-foundation/codex-call/backend`.

```sh
./mvnw -B -ntp -Pcontainer-smoke -Dit.test=IvrActivationConfirmIT,IvrActivationConfirmConcurrencyIT,IvrActivationConfirmRollbackIT,IvrActivationConfirmRoleLeastPrivilegeIT test-compile failsafe:integration-test failsafe:verify
```

### `audit-before`

CWD: `/mnt/c/Users/Administrator/.codex/worktrees/pa52-ivr-activation-confirm-foundation/codex-call`.

```sh
python3 /tmp/pa52-pr65-audit.py audit-before-state
```

### `environment`

CWD: `/mnt/c/Users/Administrator/.codex/worktrees/pa52-ivr-activation-confirm-foundation/codex-call`.

```sh
bash -c 'printf "JAVA_HOME=%s\nPATH=%s\n" "$JAVA_HOME" "$PATH"; date -Is; java -version; mvn -version; node --version; docker version --format "{{.Server.Version}}"'
```

### `focused3`

CWD: `/mnt/c/Users/Administrator/.codex/worktrees/pa52-ivr-activation-confirm-foundation/codex-call/backend`.

```sh
./mvnw -B -ntp -Dtest=IvrActivationConfirmCodecTests,IvrActivationConfirmServiceTests,IvrActivationConfirmSemanticsTests,JooqIvrActivationConfirmRepositoryTests,IvrActivationConfirmationTests,IvrActivationConfirmWebTests,IvrActivationConfirmConfigurationTests,IvrActivationConfirmBoundaryTests,IvrInboundDecisionCodecTests,IvrInboundResolveBoundaryTests,ModuleBoundaryTests test
```

### `native2`

CWD: `/mnt/c/Users/Administrator/.codex/worktrees/pa52-ivr-activation-confirm-foundation/codex-call/backend`.

```sh
./mvnw -B -ntp -Pcontainer-smoke -Dit.test=IvrActivationConfirmIT,IvrActivationConfirmConcurrencyIT,IvrActivationConfirmRollbackIT,IvrActivationConfirmRoleLeastPrivilegeIT test-compile failsafe:integration-test failsafe:verify
```

### `final-clean`

CWD: `/mnt/c/Users/Administrator/.codex/worktrees/pa52-ivr-activation-confirm-foundation/codex-call/backend`.

```sh
./mvnw -B -ntp -Pcontainer-smoke clean verify
```

### `workflow-inventory`

CWD: `/mnt/c/Users/Administrator/.codex/worktrees/pa52-ivr-activation-confirm-foundation/codex-call/backend`.

```sh
bash -euo pipefail /tmp/pa52-pr65-fix1-20261225-xYiz1X48/workflow-body3.sh
```

### `workflow-jar`

CWD: `/mnt/c/Users/Administrator/.codex/worktrees/pa52-ivr-activation-confirm-foundation/codex-call/backend`.

```sh
bash -euo pipefail /tmp/pa52-pr65-fix1-20261225-xYiz1X48/workflow-body4.sh
```

### `workflow-firewall`

CWD: `/mnt/c/Users/Administrator/.codex/worktrees/pa52-ivr-activation-confirm-foundation/codex-call/backend`.

```sh
bash -euo pipefail /tmp/pa52-pr65-fix1-20261225-xYiz1X48/workflow-body5.sh
```

### `audit-before-report`

CWD: `/mnt/c/Users/Administrator/.codex/worktrees/pa52-ivr-activation-confirm-foundation/codex-call`.

```sh
python3 /tmp/pa52-pr65-audit.py audit-before-report-state
```


### Fresh verification and inventories

The single final unfiltered clean invocation is exactly
`./mvnw -B -ntp -Pcontainer-smoke clean verify` from `backend`; it has no test
filter, skip or exclusion. It passes177 Surefire classes/1532 tests plus69
Failsafe classes/984 tests =246 classes/2516 tests, zero failures/errors/skips.
The separately archived four-class PA52 native run passes40/40 and the final
clean run executes those same40 identities again. Fresh XML and per-file hashes
are retained in the directories below, with each manifest itself pinned here.

| Fresh XML directory | Classes / tests | Failures / errors / skips | XML manifest SHA256 |
| --- | --- | --- | --- |
| `focused1/surefire-xml` | 9 / 54 | 1 / 0 / 0 | `604e90f6eb3ccd7d8c4d56b28916a1d215ce55cbb5a00b2bc86c8136f7714912` |
| `focused2/surefire-xml` | 11 / 69 | 0 / 0 / 0 | `7f72189c52087c24e2980e2cba82f5068e1c0a3059ac8333f386fe653a0df12f` |
| `native1/failsafe-xml` | 4 / 40 | 1 / 0 / 0 | `66b0e11b5ef9d1a882d9af3339de5a1680e3418933f354f74aa8f2283ac495a8` |
| `focused3/surefire-xml` | 11 / 69 | 0 / 0 / 0 | `6000f201791c1b16bfb0e115718429deb4c29776b01e34f5e6f2deba596847a1` |
| `native2/failsafe-xml` | 4 / 40 | 0 / 0 / 0 | `894bf003d6d88883f9c462c09abdb84fe6f84ce344dc8ea2ccb48aa7178772ad` |
| `final-clean/surefire-xml` | 177 / 1532 | 0 / 0 / 0 | `79089b05a02b3f86be19178effb98a5aea9034de876ae9cdeb99caaf9213c33e` |
| `final-clean/failsafe-xml` | 69 / 984 | 0 / 0 / 0 | `9c3d5f97b2aaad0af68e0be45e9e2e223eaddbac9e854348e25b26d0d3b8a2cf` |

The unchanged full-runtime workflow bodies3/4/5 are extracted verbatim into
external shell files and executed locally with `bash -euo pipefail`: source=
CI=POM=fresh XML inventory, actual default/opt-in-web packaged JAR HTTP/error
probes, then runtime dependency/JAR/verifier/migration firewall and adversarial
probes. Exact script hashes are in `workflow-bodies.json`. The offline CI helper
also passes91/91. These are local executions, not hosted CI or an attestation.
No later Maven test/build command replaces the final XML; body's dependency:list
does not rerun tests.

Independent audits preserve production Java440 /main files467 /resources27 /
migrations24 /test Java306,2517 annotation lines,69 unique POM includes, all2516
pre-existing test method identities (including the94 PA52 identities), and zero
new/renamed/deleted classes or @Test methods. `audit-before-report-state.json`
contains the exact authorized delta, protected-input hashes and all source pins;
the after-report audit repeats it for the final eleven-path delta. All earlier
report bytes are retained as the LF-normalized prefix. Git HEAD and index
path/mode/blob/stage entries equal the recorded starting state; staged delta is
empty. Git stat-cache refresh/line-ending warnings are not claimed as raw-index
byte equality or validation failures.

| Changed Java path | Final LF SHA256 |
| --- | --- |
| `backend/src/main/java/com/onecall/core/ivr/internal/activationconfirm/DefaultIvrActivationConfirmService.java` | `1f1397e353289d232770506b1d31e9f6b5c6e0d9d50c96c24e56b6001b167d8e` |
| `backend/src/main/java/com/onecall/core/ivr/internal/activationconfirm/IvrActivationConfirmSemantics.java` | `1ad688935d723489e0f6e3b0d564b11cdc7cf440b5479ad3cf3bceaede544240` |
| `backend/src/main/java/com/onecall/core/ivr/internal/activationconfirm/JooqIvrActivationConfirmRepository.java` | `93f5e94dd32af55ebcaa2d3f7bffa6ee17db274bd6b793a9f57f64c2ec083ea9` |
| `backend/src/test/java/com/onecall/archtests/IvrActivationConfirmWebTests.java` | `47908f862d7da36b22a085883f7c14dd5d8ec553955a1e7e4f0c37b5f687d0cf` |
| `backend/src/test/java/com/onecall/archtests/architecture/IvrActivationConfirmBoundaryTests.java` | `254ace0ee9a87dde5167bb9252d17a3a4b5693b97684d64c8c85dc7a0446b491` |
| `backend/src/test/java/com/onecall/archtests/container/IvrActivationConfirmFixture.java` | `7840e98f980b10da641edc2f313762d32ed65d9d58a72f0ba4dec98f503913d7` |
| `backend/src/test/java/com/onecall/archtests/container/IvrActivationConfirmIT.java` | `ded8455bbc8ef51b00b2a5bf7491c126d0758f7675ca9766d8f7865d4db3c12d` |
| `backend/src/test/java/com/onecall/archtests/container/IvrActivationConfirmRoleLeastPrivilegeIT.java` | `e691863b9084f1b6e5fca1d7caf7eb5bfaa9720a9d8d1e561ca2c2eec6b3b7d0` |
| `backend/src/test/java/com/onecall/core/ivr/internal/activationconfirm/IvrActivationConfirmSemanticsTests.java` | `8b56fe54b407a42176107b492505449fd57476db415796a1f50c432c0e986aab` |
| `backend/src/test/java/com/onecall/core/ivr/internal/activationconfirm/JooqIvrActivationConfirmRepositoryTests.java` | `fe66f8714bf6ce5d8e6b9b08e0be0d46e0a675fd65067c4e91eb7f8ab4ea5b16` |

Final report raw/LF hashes and the after-report audit live outside the repository
in `report.final.hashes.json` and `audit-after-report/`; `evidence.sha256` covers
command records, logs, XML/manifests, helpers and audits without a self-hash.
`git diff --check` and exact authorized-delta checks pass before and after the
report. No untracked/generated repository path exists except the pre-existing
private `.codex`, which is untouched; Maven outputs remain ignored.

### Retained failures, residuals and authority

`focused1` is an authentic failed run:54 tests, one failure, zero errors/skips.
Changing the confirmation fixture to an explicit authenticated prompt exposed
the admission test's reuse of that fixture for a PA51 omitted-prompt resolve;
the generic resolve validator correctly refused null-body/non-null-provider
facts with503. The correction separates that null/null PA51 resolve fixture and
sets the valid Unicode confirmation fixture's matching prompt. `focused2`
passes69/69 across11 affected unit/web/architecture/boundary classes. `native1`
then executes all40 PA52 native methods with one failure (39 pass): the new
coherently changed same-event prompt receives503 rather than the required409.
The native F-PR65-2 and F-PR65-3 cases already pass in that run. The exact cause
is the SQL CONFLICT row's null revision being unboxed by receipt construction;
the repository mapping/unit case described above repairs it. `focused3` passes
69/69 after that repair and `native2` independently passes all40/40. Neither
failed native XML nor focused output is relabeled as full verification; the final
clean run independently executes the full unfiltered inventory. The failed log,
its fresh XML and all historical failures in this report remain preserved.
Available `apply_patch` executable invocations use structured patches; the CLI
tool-routing warnings do not indicate repository edit/validation success and do
not waive any result.

All three Controller-accepted findings have local executable evidence. Existing
Q1/Q2/Q3 and R1–R7 deployment, policy/key/credential custody, cooperating-writer,
real-ingress/real-line, uncertainty and independent-review residuals retain their
previous owners/destinations; this repair closes none of those production gates.
No migration, schema, role/grant, SQL function, OpenAPI, POM/dependency, plan,
Control or review artifact is authored. There is no staging, commit, branch
change, push, PR action, merge, approval, ready/reviewer request, external comment
or hosted-CI/production-readiness claim.
