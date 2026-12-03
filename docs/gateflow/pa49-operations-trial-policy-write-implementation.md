# PA49 Trial-Policy Write Implementation — Continuation 3 Compatibility Stop

## Current Attempt — 2026-12-04

- Task: `pa49-trial-policy-write-implementation4-gpt-20261204-01`; worktree: `/mnt/c/Users/Administrator/.codex/worktrees/pa49-next-work-unit/codex-call`; branch: `codex/pa49-next-work-unit`.
- Read-only input HEAD: `08fb4f10a64306a1a94d190576a1151fd2a17667`; accepted plan: `b53b674dcb72d673174e33b945125bb40620246e`. Output is an uncommitted partial implementation plus these two assigned cumulative reports, not a tested implementation SHA. Runtime: OpenAI / Codex CLI; serving model/tier not independently attested.
- **STOPPED on new `PA49-IMPL-BLOCK-04`: accepted PA49 policy snapshot content is incompatible with the existing, unlisted activation snapshot parser. M1 and M2 are incomplete, unaccepted, and not runtime-verified. Do not deploy or apply this partial change.** Source changes stopped when the incompatibility was established; subsequent work is read-only evidence, validation attempts and the two assigned reports.
- `PA49-IMPL-DECISION-01` and the ModuleBoundary/PA44 web-test authorizations remain resolved. They are not reasons for this stop. No additional path or business-default authorization is inferred.

## PA49-IMPL-BLOCK-04 — New Published Policy Cannot Supply Existing Consent Metadata

This is a compatibility/design conflict, not a Java/Docker availability stop and not a request to change the frozen issuance function.

| Source evidence | Consequence |
| --- | --- |
| Accepted plan §4.3 fixes S to exactly `campaign_key,granted_seconds,valid_days,version_no`, and H to SHA256(S); §4.2 closes write requests to their stated fields. | Neither input nor S supplies consent `policyCode`, `promptVersion` or `contentSha256`. Adding these to S, copying arbitrary old JSON or accepting them in a request would change the accepted contract. |
| `backend/src/main/java/com/onecall/core/entitlement_metering/internal/activation/ActivationTrialPolicySnapshot.java:13` and lines21–30 | `parse` requires those three root string fields and returns `PolicyResult(null)` on their absence. It has no canonical-PA49 adapter or approved external metadata source. |
| `backend/src/main/java/com/onecall/core/entitlement_metering/internal/activation/DefaultActivationTrialService.java:59` | `readCurrentPolicy` selects the enabled/published FIRST-TRIAL row and passes its stored snapshot directly to that parser at lines67–68. |
| `backend/src/main/java/com/onecall/core/activation_consent/internal/command/DefaultCustomerSubjectActivationService.java:90` | A new activation action reads that policy; invalid policy returns `CONSENT_REQUIRED` at line92 before comparing the full consent tuple at lines94–95. `issueFirstTrial` at line134 is not reached. Existing-action replay returns earlier at line88 and is a different branch. |
| `backend/src/test/java/com/onecall/archtests/entitlement/ActivationTrialServiceTests.java:71`, `snapshotRequiresExactRootConsentMetadataWithoutFallback` | Existing independent tests deliberately require root consent metadata with no fallback. `policyVersionUsesSamePositiveDecimalVersionIdentity` at line77 and `missingDisabledUnpublishedAndMalformedPoliciesFailClosed` at line82 also protect that boundary. |
| Accepted plan §§2,6,8,9 | Existing activation/issuance behavior must remain unchanged; do not alter issuance to make tests pass, invent consent/business defaults, change the canonical snapshot, or extend exact path ownership without Controller disposition. |

All four cited existing Java paths are absent from the 94 unique exact plan paths and the two additional Controller-authorized test paths. At minimum, adapting the existing snapshot parser and its independent contract tests would be outside ownership. The two caller/service paths establish the consequence; this report does not presume that both need edits. No source or test in this evidence chain was modified.

### Executed Narrow Java Reproduction

Compiled the **unchanged existing** public activation-trial interface and snapshot parser, then a temporary assertion harness, using `/opt/jdk21/bin/javac` and cached Jackson3 jars. Ran it using `/opt/jdk21/bin/java`; exit0. This is a standalone parser reproduction, **not** a repository test-suite pass, HTTP execution, database migration, or issuance/compatibility acceptance.

```text
PA49 S={"campaign_key":"FIRST-TRIAL","granted_seconds":60,"valid_days":1,"version_no":1}
PA49 H=165e50fe823acdad00edc2e3273ea9ad7613c69fd44a76de6e8ab063f0b56760
PA49 canonical parse: valid=false, policy=null
Legacy fixture positive control: valid=true
```

The control supplies the existing synthetic `policyCode=FIRST-TRIAL`, `promptVersion=1`, and a 64-hex content hash. It confirms the parser can load and accept the familiar metadata shape; it is not a production default or a proof of legacy semantic hashing. The supplied snapshot-hash argument is format-valid; that existing parser checks its format, not SHA256 agreement. The decisive negative vector uses the correct independent SHA256 of the accepted PA49 S.

Reproduction command form, from repository root (all output classes/harness are temporary, not extra repository evidence artifacts):

```bash
CP=/root/.m2/repository/tools/jackson/core/jackson-databind/3.1.7/jackson-databind-3.1.7.jar:/root/.m2/repository/tools/jackson/core/jackson-core/3.1.7/jackson-core-3.1.7.jar:/root/.m2/repository/com/fasterxml/jackson/core/jackson-annotations/2.21/jackson-annotations-2.21.jar
/opt/jdk21/bin/javac -cp "$CP" -d /tmp/pa49-implementation4-parser-proof/classes backend/src/main/java/com/onecall/core/entitlement_metering/activationtrial/ActivationTrialService.java backend/src/main/java/com/onecall/core/entitlement_metering/internal/activation/ActivationTrialPolicySnapshot.java
/opt/jdk21/bin/javac -cp "/tmp/pa49-implementation4-parser-proof/classes:$CP" -d /tmp/pa49-implementation4-parser-proof/classes /tmp/pa49-implementation4-parser-proof/ParserProof.java
/opt/jdk21/bin/java -cp "/tmp/pa49-implementation4-parser-proof/classes:$CP" ParserProof
```

The harness calls `ActivationTrialPolicySnapshot.parse` with the exact id `00000000-0000-0000-0000-000000000001`, version1, the S above and independently computed H, asserts `!result.valid() && result.policy()==null`, and asserts the legacy-shaped positive control is valid. An earlier default JShell attempt failed because sandbox sockets are denied; a local-execution JShell attempt failed class loading. Neither was counted as successful proof; the subsequent compiled main above is the successful execution.

### Required Controller Disposition

Reconcile the accepted closed PA49 snapshot with the existing authoritative consent tuple, identify its approved source, and authorize any minimal adapter/test paths and corresponding validation obligations. A path addition alone does not supply missing consent semantics. Do not silently derive `promptVersion` or `contentSha256` from a version number, PA49 H, a previous policy or a synthetic test value. Do not bypass consent checks, change V001–V021, alter `issue_first_trial`, expand V022, or claim SQL-only issuance proves customer-activation compatibility. No such workaround was made. This is an evidence handoff, not self-authorization or acceptance.

## Partial Authorized Changes Before Discovery

- Added the nine production Java paths exactly allocated in plan §7.1: named command interface/package, controller/binder, configuration/command/repository/SQL repository/semantics. They are drafts, not a completed or behaviorally validated slice.
- Added draft `V022__operations_trial_policy_drafts.sql` at the exact accepted migration path. It expresses nullable draft publisher, validated published-publisher check, NOT VALID draft-shape check, replacement invoker guard, four column UPDATE grants and retained enabled default. No PostgreSQL application or effective-ACL result exists.
- Updated only the four already-authorized existing production paths: entitlement dependencies, the two route filters and Problem writer. Updated the Controller-authorized ModuleBoundary exact dependency map and PA44 existing web method (canonical POST401/Bearer; six unsupported verbs and aliases retained). No test method was added or removed.
- **Known local draft compile error:** `TrialPolicyWriteRequestBinder.java:4` imports `com.fasterxml.jackson.core.StreamReadFeature`; this repository uses `tools.jackson.core.StreamReadFeature`. This is an implementation error, not an environmental blocker or a request for another path. Source editing remains stopped after discovery of BLOCK-04, so this pending repair is disclosed rather than hidden. Compilation does not establish absence of other defects.
- None of the ten new test/support files, three POM includes, CI identity/count changes, provisioning history/checksum changes, documentation overlays or historical digest-consumer updates has been implemented. Existing provisioning still requires21. All full schema, authority, witness, state, audit/Outbox, race, fault, ambiguous-commit, read-only recovery and pool-cleanup obligations remain open. Do not apply this migration or use these partial routes as a capability claim.

## Current Validation And Custody

Plain Git cannot resolve the Windows gitdir pointer. Read-only Git uses `git --git-dir=/mnt/d/codex-call/.git/worktrees/codex-call30 --work-tree="$PWD" ...`; no metadata/configuration repair occurred. Initial status contained only pre-existing untracked `.codex`.

| Current command/check | Observed result |
| --- | --- |
| Plain `./mvnw -v` before Linux-toolchain discovery | Exit1, WSL `UtilBindVsockAnyPort:309: socket failed 1`. This does not prove Java unavailable. |
| `/opt/jdk21/bin/java -version` | Working Linux Temurin21.0.13+9. Linux Maven3.9.9 is at `/opt/maven-3.9.9`; the wrapper also runs with corrected JAVA_HOME/PATH. |
| Linux `mvn -o -B -ntp -DskipTests compile`, cwd `backend` | Exit1 at the disclosed binder import; enforcer passes, 368 production source files and22 migrations discovered. No tests executed. |
| Linux `./mvnw -o -B -ntp -Dtest=TrialPolicyWriteSemanticsTests,OperationsTrialPolicyCommandTests,TrialPolicyWriteRequestBinderTests,OperationsTrialPolicyWriteWebTests,OperationsTrialPolicyWriteConfigurationTests,OperationsTrialPolicyWriteBoundaryTests test` | Exit1 at the same production compile error, before test compilation/discovery/execution. The six new test classes do not yet exist. Log `/tmp/pa49-implementation4-focused.log`. |
| Linux `./mvnw -o -B -ntp -Pcontainer-smoke clean verify` | Exit1 at the same compile error, before Surefire/Failsafe/package/container execution. Log `/tmp/pa49-implementation4-full.log`. Full validation was attempted, not passed. |
| `python3 -B -m unittest discover -s .github/scripts -p 'test_ci_validation.py'` | Exit0,91 tests,1.830s, OK; unchanged helper only, not PA49 behavioral evidence. Log `/tmp/pa49-implementation4-helper.log`. |
| `docker info --format '{{.ServerVersion}}'` | Exit1, permission denied at `/var/run/docker.sock`. No daemon/server established; no privileged bypass or daemon change attempted. |
| Independent parser reproduction | Exit0; actual existing parser rejects accepted S/H and accepts synthetic legacy-shaped metadata. Not an HTTP or PostgreSQL test. |
| Read-only allowlist/hash/inventory assertions | Exit0; blocker paths absent from plan+Controller set; all21 predecessor raw migration hashes match prior assigned evidence; docs14/docs15 remain exact raw historical bytes with zero PA49 markers. |

Maven commands use `JAVA_HOME=/opt/jdk21` and `PATH=/opt/jdk21/bin:/opt/maven-3.9.9/bin:$PATH`; `-o` uses cached dependencies without network. Do not carry forward prior attempts' claim that no working Java/Maven exists. Docker access remains blocked here; Windows-native server availability is unknown, not proven absent.

Observed inventories: production368, tests253, resources25, migrations22. No new test class/method has been created; the retained baseline unit145/1304, IT54/826, POM54 identities have not advanced and no fresh XML was produced. Planned test263, unit151/1360, IT57/856 and POM57 are **not** implementation results. docs14/docs15 overlays, suffix pins, IVR V022 historical exclusion and provisioning450/customer92/7-logins/12-memberships/8-SET validation are pending, not waived. README/runbook and historical consumers remain untouched. See the independent M1 report for V022 draft hash and unrun evidence.

No commit, stage, push, branch creation, PR, merge, approval, ready action, reviewer request/dispatch, external comment, issue mutation or code review occurred. No unlisted production/test path, Control, accepted plan/fix or historical review artifact was edited. Stop after these implementation/evidence artifacts; Controller owns the compatibility disposition and later tested-SHA M1 disposition. Database/Security own real-data census and effective ACL verification; Windows-native runtime/container verification remains Controller-owned after an authorized resume and completed implementation.

Final read-only custody assertions exit0: exactly8 modified tracked paths (six authorized existing Java files plus the two reports) and10 new paths (nine authorized production Java files plus V022), all within the accepted plan/Controller/report union; pre-existing `.codex` excluded. The four existing blocker-chain source/test files remain identical to HEAD modulo checkout line endings. Tracked `git diff --check` passes. HEAD remains `08fb4f10a64306a1a94d190576a1151fd2a17667`; no staged/commit/review action was performed.

## Preserved Prior Attempt Evidence

The following continuation-2 record and its earlier cumulative history are retained as historical evidence. Their old current-status statements do not override the current attempt above.

# PA49 Trial-Policy Write Implementation — Continuation 2 Exact-Path Stop

## Current Attempt — 2026-12-03

- Task: `pa49-trial-policy-write-implementation3-gpt-20261203-01`; worktree: `/mnt/c/Users/Administrator/.codex/worktrees/pa49-next-work-unit/codex-call`; branch: `codex/pa49-next-work-unit`.
- Observed input/output HEAD: `02920fc8c3ad38251377e5d5425e79490c0d02ef`. Output is an uncommitted change to only the two assigned reports, not a tested implementation SHA. Runtime: OpenAI / Codex CLI; serving model/tier not independently attested. No agent or reviewer dispatched.
- **STOPPED before source changes on new `PA49-IMPL-BLOCK-03`: a mandatory PA44 web-route guard requires another unlisted existing test path. M1/M2 are NOT IMPLEMENTED, NOT RUNTIME-TESTED and NOT ACCEPTED.** This is the user's explicit additional-path stop condition, not a stop solely because Maven/Docker cannot run.
- `PA49-IMPL-BLOCK-01` remains resolved by `PA49-IMPL-DECISION-01`. `PA49-IMPL-BLOCK-02` is now resolved by Controller's additional authorization for `ModuleBoundaryTests.java`; neither earlier blocker is reopened. The count/set guard remains unchanged because this new stop was reached before source editing.

## PA49-IMPL-BLOCK-03 — PA44 Web Test Rejects The Authorized Create Route

The unavoidable additional path is **`backend/src/test/java/com/onecall/archtests/OperationsTrialPolicyReadWebTests.java`**. It is not the separately allowlisted `architecture/OperationsTrialPolicyReadBoundaryTests.java`.

| Exact evidence | Conflict |
| --- | --- |
| `OperationsTrialPolicyReadWebTests.java:36`, method `rejectedRoutesAndMethodsNeverAuthenticateOrResolvePolicyPorts` | Existing method must retain its identity and unrelated rejection assertions. |
| Same file, lines42–44 | Iterates `POST, HEAD, OPTIONS, TRACE, PUT, DELETE, PATCH` against canonical `BASE`, without Authorization, and asserts404 for every case, including POST. |
| `backend/src/test/java/com/onecall/archtests/operations/OperationsTrialPolicyReadTestProviders.java:32` | `BASE` is exactly `/api/v1/operations/trial-policies`, the accepted create route. |
| Same provider, lines71–73 | Uses a real `OperationsBoundaryFilter` in the MockMvc chain before the customer filter; this is not a mock route oracle that the new controller can bypass. |
| `backend/src/main/java/com/onecall/core/operations_iam/internal/web/OperationsBoundaryFilter.java:75` and line82 | After exact-route admission, authentication is called before controller dispatch/content-type/body validation. |
| `backend/src/main/java/com/onecall/core/operations_iam/internal/security/EmployeeBearerAuthenticator.java:17` | Missing Authorization immediately produces UNAUTHENTICATED, before verifier lookup. The existing Problem writer maps it to401. |
| Accepted plan §§2/4.2/7.5, plus Control `PA49-IMPL-DECISION-01` at line272 | POST at this exact route must be admitted and authentication401 must precede body parsing. Keeping this vector404 would violate accepted behavior. |
| Accepted plan §7.4 path blocks and §7.5 stop rule at line467 | The web-test path is absent from every exact implementation path block; another unavoidable contract guard requires Controller adjudication. |
| Accepted plan line512 | The required focused PA44 regression command explicitly enrolls `OperationsTrialPolicyReadWebTests`; normal full unit discovery also includes it. A validation command reference is not edit authorization. |

Read-only parsing found four exact `text` path blocks and94 unique paths; Controller's ModuleBoundary authorization yields95. This additional test is in neither set. The source check independently confirmed the POST/no-Authorization/404 vector, canonical BASE, real filter enrollment and required regression enrollment. **This proves a source-level incompatibility, not an executed Java failure.** No runtime result is invented.

Admitting the accepted create route necessarily changes that one existing unauthenticated POST vector to401. Keeping the old404 by changing admission/authentication precedence, detecting the read-only test graph, checking for a command provider before authentication, weakening/skipping the suite or editing the test without authorization is not an acceptable workaround. No such change was made.

### Minimal Required Controller Disposition

Authorize only `backend/src/test/java/com/onecall/archtests/OperationsTrialPolicyReadWebTests.java` for this narrowly scoped maintenance: preserve `rejectedRoutesAndMethodsNeverAuthenticateOrResolvePolicyPorts`, remove POST only from its canonical-BASE unsupported-method404 loop, and add an explicit unauthenticated canonical POST401 assertion (including Bearer challenge). Preserve every alias-path404 assertion (including POST aliases), the six still-unsupported canonical methods, `verifyNoInteractions(graph.policies, graph.dsl)`, all read/error-dispatch behavior and every other test method. No new test method or class is required. This would increase existing-test maintenance from62 to63 and the combined path union from95 to96, without changing the accepted production/test/method allocations, schema/interface/ACL scope or HTTP decision.

This is an exact-path evidence handoff, not self-authorization, approval or a reviewer request. Only Controller can authorize that additional path. Source implementation stops here as instructed.

## Current Validation And Custody

Read-only Git uses `git --git-dir=/mnt/d/codex-call/.git/worktrees/codex-call30 --work-tree="$PWD" ...` from repository root. Plain `git status --short` fails on the Windows `D:/...` pointer; no metadata/configuration was repaired. Explicit status initially showed only the pre-existing untracked `.codex`. HEAD differences from accepted checkpoint `b53b674dcb72d673174e33b945125bb40620246e` are Control and the two previous cumulative reports.

| Command/check actually executed in this attempt | Result |
| --- | --- |
| Explicit-Git `status --short`, `rev-parse HEAD`, `diff --name-only b53b674dcb72d673174e33b945125bb40620246e HEAD` | Exit0; input HEAD above, no source delta at intake. |
| Python raw-hash inventory using explicit-Git `ls-files -z` | Exit0;2,796 tracked regular files captured before report editing at `/tmp/pa49-continuation3-baseline.json`. |
| Read-only exact-path/source-vector/docs/source-inventory checks | Exit0; four blocks/94 paths; unlisted guard proven;359 production Java,253 test Java,24 resources,21 migrations. docs14/docs15 retain historical raw/LF pins and zero PA49 markers. |
| `python3 -B -m unittest discover -s .github/scripts -p 'test_ci_validation.py'` | Exit0;91 tests in1.591s, OK. Unchanged offline helper tests, not PA49 behavior or M1 evidence. |
| `./mvnw -v` in `backend`, `mvn -v` | Each exit1: WSL `UtilBindVsockAnyPort:309: socket failed 1`; Maven/Java did not start. |
| `./mvnw -B -ntp -Dtest=OperationsTrialPolicyReadWebTests test` in `backend` | Exit1 at the same WSL launch boundary; no Java test executed, no failing assertion/runtime reproduction claimed. |
| `docker info --format '{{.ServerVersion}}'` (two attempts) | Each exit1: permission denied connecting to `/var/run/docker.sock`; no PostgreSQL server established. |
| `cmd.exe /d /c 'D:\tools\maven\bin\mvn.cmd -v'` | Exit1 at the same WSL interop boundary; Windows-native Maven availability remains unknown, not proven absent. |

Current input raw SHA256 custody:

| Input | Raw SHA256 |
| --- | --- |
| Control | `ef76a4cf93a13b835f963647ce5efa04b8948eea8d1758f54ea5477b13c0505b` |
| Previous cumulative implementation report | `9ab61f991d80d13bbbb339858c6adc9012e66588b833a08e8507349bc94136ef` |
| Previous cumulative M1 report | `6220e12abae1eed73a624e2942548e4f6dd212dee32651c32246f173dd92f990` |
| Unmodified PA44 web guard | `fd40fd01473a2d951c0a7b043193c0e1f13be2131504018bcdc2453865458b5e` |

The accepted plan/fixes/final-review hashes and all21 migration hashes in the historical sections below remain unchanged. No V022, docs overlay or suffix pin was authored. Current unit145/1304 and IT54/826 remain baseline source allocations, not fresh XML results; planned151/1360 and57/856 are not achieved results. Current Java/resource inventories were recounted above. Exact final report-only preservation and whitespace checks are recorded in the current M1 addendum.

**NOT RUN / NOT DELIVERED:** all M1 fresh22/021→022, census, check/FK/default/guard/owner/grantor/+4/unchanged450/customer92/role-edge/failed-upgrade/rollback-retention database evidence; M2 implementation, focused/full Java/PostgreSQL suites, authority-wait/race/witness/fact-atomicity/revocation/commit-ack/no-resend-recovery/pool probes; fast-unit XML, JAR/web smoke, dependency/firewall, npm/OpenAPI/IVR/security/acceptance and hosted/provenance gates. No skipped/unexecuted/old result is labeled PASS. Controller's Windows-native validation commitment remains applicable after implementation; it does not authorize changing an unlisted test.

## Current Stop And Ownership

Stop before code review and source changes on `PA49-IMPL-BLOCK-03`. Only the two assigned reports change. Controller owns the exact-path disposition and later independent M1 disposition; Database/Security own effective ACL and real-data census; Backend/IAM own authority/recovery/fact/pool evidence; SRE/Platform own deployment readiness. All V022 limits, M1-before-M2-acceptance sequencing, same-connection role/witness handoffs, IAM audit+Outbox, state/replay/recovery, docs prefix/suffix and IVR historical exclusion obligations remain binding and unimplemented. No commit/stage/push/PR/merge/approval/ready/reviewer/external/issue action, Control/review edit or dispatch occurred. This is not completed S1/M1/M2, production readiness or live acceptance.

---

# Historical Attempt — implementation2 (Preserved, Superseded Status)

The remaining sections preserve the preceding attempt verbatim. Their task/HEAD/current-blocker/command results belong only to `pa49-trial-policy-write-implementation2-gpt-20261203-01`; they are not current executions. In particular, BLOCK-02 is now resolved as stated above.

## Custody And Current Status

- Task: `pa49-trial-policy-write-implementation2-gpt-20261203-01`; date: 2026-12-03.
- Worktree: `/mnt/c/Users/Administrator/.codex/worktrees/pa49-next-work-unit/codex-call`; branch: `codex/pa49-next-work-unit`.
- Observed input/output HEAD: `120886293edcad51a51b083af6409036ff4b6828`. No commit was made; output is an uncommitted two-report delta, not a new tested SHA.
- Accepted-plan checkpoint: `b53b674dcb72d673174e33b945125bb40620246e`. Committed differences through input HEAD are Control and the two first-attempt blocker reports. Those reports' input raw hashes are recorded below; their earlier contents remain in Git.
- Runtime: OpenAI assistant in Codex CLI; serving model/tier not independently attested. No subagent or reviewer was dispatched.
- **STOPPED before source changes on PA49-IMPL-BLOCK-02, the plan's explicit additional-guard stop rule. M1/M2 remain NOT IMPLEMENTED, NOT RUNTIME-TESTED and NOT ACCEPTED.** Only the two assigned cumulative reports change. No schema-only capability, completed S1, production readiness or live acceptance is claimed.

## Previous Blocker Closed — Binding Precedence Retained

`PA49-IMPL-BLOCK-01` is resolved by Controller's `PA49-IMPL-DECISION-01` at `docs/gateflow/project-execution-control.md:272`. It is not reopened here. Exact-route404 and authentication401 precede body; structural/unknown-body422 precedes current employee authority; a structurally valid non-ACTIVE/non-ADMIN request is403; target404 follows authority; state/replay/conflict409 follows that. ACTIVE OPS plus `{}` is422; ACTIVE OPS plus a valid body is403. No sibling flow, session, verifier, transaction, OpenAPI or history change is proposed to alter this order.

## PA49-IMPL-BLOCK-02 — Required Module Guard Outside Exact Allowlists

### Direct Source Evidence

| Source | Observed fact |
| --- | --- |
| `docs/gateflow/pa49-operations-trial-policy-write-plan.md:87` | Requires adding exactly `operations_iam::operations-trial-policy-command` and `operations_iam::employee-authority-read` to entitlement's existing allowed-dependency list. |
| `backend/src/main/java/com/onecall/core/entitlement_metering/package-info.java:1` | Current annotation declares exactly `catalog_order`, `subject_number`, `operations_iam::operations-subject-read`. The accepted change produces five declarations. |
| `backend/src/test/java/com/onecall/archtests/architecture/ModuleBoundaryTests.java:50` | `EXPECTED_ALLOWED` pins entitlement to those same three declarations, without the two accepted additions. |
| `backend/src/test/java/com/onecall/archtests/architecture/ModuleBoundaryTests.java:78` | `assertsExactAllowedDependencyMapFromPlan62` reads every production package annotation and at line95 uses `containsExactlyInAnyOrderElementsOf(expected.getValue())`. This is exact equality, not a permissive subset. |
| `docs/gateflow/pa49-operations-trial-policy-write-plan.md:325` | Existing-test maintenance allowlist begins here; `ModuleBoundaryTests.java` is absent from it and all other path blocks. |
| `docs/gateflow/pa49-operations-trial-policy-write-plan.md:467` | If another unavoidable exact-history/contract guard is discovered, stop and report the path for Controller adjudication; no other existing file is allowed. |
| `docs/gateflow/pa49-operations-trial-policy-write-plan.md:512` | The required focused regression command explicitly includes `ModuleBoundaryTests`; full unit verification would also execute it. |

A read-only Python check independently parsed all four exact `text` path blocks (94 unique paths), confirmed this test path is absent, extracted the exact entitlement expected set, and compared it with the current annotation. Both equal the same three-item set. Union with the two mandatory additions produces five items, unequal to the unchanged three-item oracle. The existing exact-equality assertion therefore conflicts directly with the required annotation change. This is static source proof; no Java execution or observed runtime failure is claimed.

Keeping the guard unchanged would leave a mandatory test structurally red. Omitting either accepted dependency or avoiding the owner seam would violate the accepted design. Editing the guard without authorization would violate the exact-path stop rule. No such workaround was applied; no production/test/migration/config change was started.

### Minimal Controller Disposition Needed

Authorize the single existing path `backend/src/test/java/com/onecall/archtests/architecture/ModuleBoundaryTests.java` for narrowly bounded maintenance: add exactly the two accepted named dependencies to only the entitlement `EXPECTED_ALLOWED` entry, retaining exact equality, every existing method identity, unrelated map entries, module set, graph and negative boundary tests. The existing 15 discovered module edges remain 15: entitlement already depends on the Operations module, so these are named-seam declarations, not a new module-level target. The proposal does not authorize widening a graph oracle or any other path.

This would grow the existing-test maintenance set from61 to62 and the four path-block union from94 to95; new Java/test/migration/method allocation remains unchanged. It needs no business, schema, interface or privilege beyond the already accepted plan. This report requests no reviewer, approval or external action and does not self-authorize the missing path. Controller owns adjudication.

## Validation Actually Performed

Commands are from repository root unless noted. Initial plain Git cannot resolve the Windows `D:/...` gitdir; read-only commands use `git --git-dir=/mnt/d/codex-call/.git/worktrees/codex-call30 --work-tree="$PWD" ...` from repository root. No metadata/config repair occurred.

| Command/check | Actual result |
| --- | --- |
| Explicit-Git `status --short`, `rev-parse HEAD`, `log -4 --oneline` | Exit0; initially only pre-existing untracked `.codex`; input HEAD above. |
| Explicit-Git `diff --name-only b53b674dcb72d673174e33b945125bb40620246e HEAD` | Exit0; Control plus the two committed first-attempt reports. |
| Read-only raw-hash inventory using explicit-Git `ls-files -z` and Python SHA256 | Exit0; 2,796 tracked regular files, baseline `/tmp/pa49-continuation2-baseline.json`. |
| Read-only exact-allowlist/map/source-inventory check | Exit0; absent guard proven as above; current359/253 Java, resources24/migrations21, unit145/1304, IT54/826. This is not fresh XML evidence. |
| `python3 -B -m unittest discover -s .github/scripts -p 'test_ci_validation.py'` | Exit0; **91 tests**, 1.778s, OK. Unchanged offline helper only, not PA49 behavior/M1 evidence. |
| `docker info --format '{{.ServerVersion}}'` | Exit1; permission denied connecting to `/var/run/docker.sock`; no PostgreSQL16 server established. |
| `./mvnw -v` (cwd `backend`) | Exit1; WSL `UtilBindVsockAnyPort:309: socket failed 1`; Maven/Java did not start. |
| `mvn -v` | Exit1; same WSL error; installed command path `/mnt/d/tools/maven/bin/mvn` is not a usable independent Linux route here. |
| `cmd.exe /d /c 'docker info --format "{{.ServerVersion}}"'` | Exit1 at WSL interop; Windows process did not start, so Windows Docker availability remains unestablished, not proven absent. |
| `cmd.exe /d /c 'D:\tools\maven\bin\mvn.cmd -v'` | Exit1 at WSL interop; Windows Maven did not start. |
| `powershell.exe -NoProfile -Command '$PSVersionTable.PSVersion.ToString()'` | Exit1 at WSL interop; native fallback unavailable from this session. An earlier grouped PowerShell Docker/Maven probe failed at the same launch boundary. |

An early explicit-Git status was accidentally issued from `backend` with `--work-tree="$PWD"` pointing at that subdirectory, producing false deletion/untracked listings. It was read-only; the command was corrected to repository root, where status showed only pre-existing `.codex`. No file/index repair, checkout, reset or staging occurred. All inventory/preservation evidence uses the correct repository root.

**NOT RUN:** new-class or PA44/audit/module Java tests; both focused container verify commands; full clean PostgreSQL16 verify; fresh fast-unit/XML gate; all M1 fresh/upgrade/census/check/ACL/grantor/failed-upgrade probes; all M2 race, authority, witness, audit/Outbox, fault, commit-ack, no-resend recovery and pool-cleanliness probes; JAR index, dependency list, extracted JAR/web/default/custom-error smoke and firewall blocks; `npm ci`/`npm run check:s3`; IVR/security/acceptance semantic gates; hosted/provenance/tested-SHA/runtime-tree gates. No missing, skipped or old result is labeled PASS. The exact-path stop prevents implementation; Docker/Maven failures are additional environment limitations, not a replacement business blocker.

## Input Integrity And Preservation

| Input | Raw SHA256 |
| --- | --- |
| Control at input HEAD | `81644c5464c4d8b430fce309d37a6e2bc76f85a0967d71be01a7dc77330f3024` |
| Accepted cumulative plan | `ef71ebc2105b9ec94c2d7adec448af2266fc740843b55eaf2f96bf164df1ec26` |
| Fix1 | `1bfbee8c24b130a7140f0b8eb1a9252ad3f5b9ea7278ccf0f484d86a04cf9d54` |
| Fix2 | `00fdfff3b6293acd8878d969207f13deee7e2449e1416f3fd4627fd63c7b491c` |
| Fix3 | `25551c205001645da1345ed1eeb2e1630f44f01be470065f1bad299db019cb18` |
| Final A review | `76fc9e5749f4033791a7c14c96695ef92f0ec58b9f700340475950ac03fe0973` |
| Final B review | `d9c374f9393b9078b30d3b88586cbe70dc8bfb3d3f389b9f47d96005630b5fa0` |
| Committed first-attempt implementation report | `dc44b86aa1276433c260149866aa78c7e9cdcad9c4af077d2bb14b901910e92a` |
| Committed first-attempt M1 report | `9455a5342fe856d3d682c0c9b82be0af031b5292977ad56b5f8e7ce41d9802b9` |
| Unmodified ModuleBoundaryTests guard | `dea1101ef32a318fcc214e1702d2a6bd7a3eb2be1e6cb9a4110e9e744985aafe` |

V001–V021 raw hashes were rechecked and retained in the assigned M1 report. No V022 exists. No overlay was appended: docs14/docs15 raw/LF pins remain unchanged, with zero PA49 markers. README/runbook historical bodies and all eight Java digest consumers are untouched. The accepted IVR V022 historical exclusion, schema/+4 ACL scope, same-connection role/witness sequence, audit+Outbox under `operations_iam_role`, state/replay/recovery tables, exact counts and test allocations remain binding but unimplemented.

Final raw-file scope verification passed: exactly the two assigned reports changed; all other2,794 tracked raw hashes match input; all21 migration pins match; no V022 or staged delta exists; the only untracked path is the pre-existing `.codex`. Git diff whitespace validation is recorded separately from raw-hash custody; neither is runtime acceptance.

## Stop And Ownership

Controller must adjudicate `PA49-IMPL-BLOCK-02` before source implementation resumes. Database/Security still own M1 effective-ACL and later real-data census evidence; Backend/IAM own authority/fault/recovery/pool evidence; SRE/Platform own deployment/runtime readiness. No commit, stage, push, branch, PR, merge, approval, ready action, reviewer request, external comment, issue mutation, review dispatch or subagent dispatch occurred. Control/plan/fixes/reviews/history remain unchanged. M1 and M2 are incomplete; this is not a completed implementation.
