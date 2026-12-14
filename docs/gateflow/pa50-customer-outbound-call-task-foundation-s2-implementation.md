# PA50 customer outbound call task foundation — S2 implementation record

Task label: `pa50-s2-implementation-gpt61sol-20261210-13`
Work unit: `PA50-customer-outbound-call-task-foundation`
Gate: implementation S2 only
Accepted base at start: `e69abf714ca37849d06e98d3010a2cd6b7a707a3`

This records an implementation against the accepted S2 slice. It is not an acceptance, review, or readiness claim. No S3 behavior is implemented.

## Changed paths

Production:

- `backend/src/main/java/com/onecall/core/ivr/internal/customeroutboundtask/DefaultCustomerOutboundCallTaskService.java`
- `backend/src/main/java/com/onecall/core/ivr/internal/customeroutboundtask/JooqOutboundCallTaskRepository.java`
- `backend/src/main/java/com/onecall/core/ivr/internal/customeroutboundtask/OutboundCallTaskRepository.java`
- `backend/src/main/java/com/onecall/core/ivr/internal/customeroutboundtask/OutboundCallTaskSemantics.java`

Tests and exact CI inventory:

- `.github/workflows/ci.yml`
- `.github/scripts/ci_validation.py`
- `.github/scripts/test_ci_validation.py`
- `backend/src/test/java/com/onecall/archtests/CustomerOutboundCallTasksWebTests.java`
- `backend/src/test/java/com/onecall/archtests/architecture/CustomerOutboundCallTaskBoundaryTests.java`
- `backend/src/test/java/com/onecall/archtests/container/CustomerOutboundCallTaskConcurrencyIT.java`
- `backend/src/test/java/com/onecall/archtests/container/CustomerOutboundCallTaskFixture.java`
- `backend/src/test/java/com/onecall/archtests/container/CustomerOutboundCallTasksIT.java`
- `backend/src/test/java/com/onecall/core/activation_consent/internal/outboundtasklock/OutboundTaskActivationLockTests.java`
- `backend/src/test/java/com/onecall/core/ivr/internal/customeroutboundtask/CustomerOutboundCallTaskServiceTests.java`
- `backend/src/test/java/com/onecall/core/ivr/internal/customeroutboundtask/JooqOutboundCallTaskRepositoryTests.java`
- `backend/src/test/java/com/onecall/core/ivr/internal/customeroutboundtask/OutboundCallTaskSemanticsTests.java`
- `backend/src/test/java/com/onecall/core/subject_number/internal/outboundtaskdisplay/OutboundTaskBindingDisplayTests.java`

This file is the only new evidence artifact in the S1-to-S2 implementation baseline. Current cumulative S1-to-S2 changed-path accounting (including fix2) is **3 CI + 4 production Java + 14 existing test/support + 1 S2 evidence + 1 Control = 23 paths**, not 12 existing test/support paths. The 14 test/support paths comprise the 10 listed above and these four fix2 paths:

- `backend/src/test/java/com/onecall/archtests/architecture/CustomerCatalogOfferReadAclBoundaryTests.java`
- `backend/src/test/java/com/onecall/archtests/architecture/CustomerOrderReadBoundaryTests.java`
- `backend/src/test/java/com/onecall/archtests/architecture/EvidenceRoleIvrAssociationAclBoundaryTests.java`
- `backend/src/test/java/com/onecall/archtests/architecture/OperationsTrialPolicyWriteBoundaryTests.java`

The separate S2 code-review fix1 artifact is outside that 23-path implementation-baseline accounting. This annotation corrects classification only; it makes no new full-gate claim and does not change Control.

## Behavior and SQL/state trace

The POST path keeps same-key replay ahead of any task-row DML. After the established caller → number → subject → activation → binding/subject/workspace access → competing-call checks, the service resolves the create identity. A matching same-key request projects its original task read-only. A fresh key discovers live candidates, verifies that each candidate's caller-number and subject keys are already held, then locks task rows in ascending internal UUID string order. It samples PostgreSQL `clock_timestamp()` only after these waits.

A live candidate can be a replacement only when it is PENDING, unexpired at that sampled decision, has a well-formed persisted fingerprint different from the fresh fingerprint, and the seven non-callee fingerprint attributes match: business type, binding, caller HMAC, creator, owner account, owner organization, and subject. Metadata is not fingerprint identity. An equivalent fresh key, multiple unexpired candidates, CLAIMED candidate, foreign creator/workspace, or incompatible binding/subject/business/number remains a conflict. The old ciphertext is neither opened nor used as an identity comparison.

For a compatible candidate the final mutation is one revision- and deadline-conditional update under a materialized database-time CTE. Its effective predicate is:

```sql
WHERE task.id = :oldId AND task.task_id = :oldTaskId
  AND task.created_by_account_id = :creator AND <exact personal or organization scope>
  AND task.caller_binding_id = :binding AND task.subject_id = :subject
  AND task.caller_number_hmac = :hmac AND task.business_type = 'EVIDENCE_CALL'
  AND task.status = 'PENDING' AND task.expires_at > decision.at
  AND task.revision = :revision
```

The update sets `REPLACED`/`TASK_REPLACED`, terminal and updated timestamps to that same decision time, and increments revision. Exactly one returned row is required. On a zero-row result, the already-held task row is reread without taking another lock; only the same still-PENDING revision whose deadline has crossed may take the expiry branch. Other outcomes conflict. The replacement insert binds the returned old `terminal_at` as its single decision time, sets `created_at = updated_at` to that value and `expires_at = decision.at + interval '30 seconds'`, and starts at revision 1.

The transaction then appends the old fact followed by the new fact. The old `TASK_REPLACED` event uses the old internal UUID aggregate, dedupe key `outbound_task:<old-task-id>:replaced:<new-task-id>`, and exact payload keys `taskId`, `newTaskId`, `subjectId`, `ownerAccountId`, `ownerOrganizationId`, `reasonCode`, and `terminalAt`. `TASK_CREATED` retains its existing exact nine-field contract. A structured PostgreSQL `P0001` whose message is exactly `OUTBOX_DEDUPE_CONFLICT` maps to 409 after the transaction has failed; the transaction rolls back both facts, the new insert, and old termination. Success is 201 for a fresh create/replacement and 200 for same-key replay.

For fresh explicit creates only, exact discovered stale PENDING rows are conditionally updated under held caller/number/subject and task-row locks. Each update materializes its own `clock_timestamp()` after lock waits and requires exact internal id, task id, HMAC, subject, revision, PENDING state, and `expires_at <= decision.at`; equality is expired. It sets `EXPIRED`/`TASK_EXPIRED`, terminal and updated timestamps to that decision, and increments revision. Rows are processed in ascending internal UUID. A stale row produces no outbox event, projection, mask, or callee decrypt. Same-key replay, GET, and failed/conflicting requests do not commit expiry. If a conditional update returns zero, the held row is reread and only an already-EXPIRED row is accepted; otherwise the transaction conflicts. Housekeeping, replacement/create, and event writes share one transaction.

No scheduler, cancellation state, new schema/role/ACL, call/evidence/entitlement/reservation write, or provider network operation was added.

## Added test identities

Nine Surefire identities:

- `OutboundCallTaskSemanticsTests.changedCalleeButNotChangedMetadataExpressesReplacement`
- `CustomerOutboundCallTaskServiceTests.replacesOnlyCompatiblePendingSlotWithTwoAtomicFacts`
- `CustomerOutboundCallTaskServiceTests.expiresStalePendingOnlyForFreshExplicitRequest`
- `JooqOutboundCallTaskRepositoryTests.requiresExactlyOneUnexpiredRevisionMatchedReplacementRow`
- `JooqOutboundCallTaskRepositoryTests.rollsBackBeforeClassifyingUniqueConstraintFailure`
- `CustomerOutboundCallTasksWebTests.returnsReplacement201AndEquivalentFreshKey409`
- `CustomerOutboundCallTaskBoundaryTests.forbidsCallEvidenceReservationSchedulerAndProviderNetworkWrites`
- `OutboundTaskBindingDisplayTests.holdsNoAdditionalLockAfterTaskMutationStarts`
- `OutboundTaskActivationLockTests.takesActivationBeforeAccessAndTaskRowLocks`

Nine PostgreSQL IT identities:

- `CustomerOutboundCallTasksIT.replacesChangedCalleeWithExactOldAndNewOutboxPayloads`
- `CustomerOutboundCallTasksIT.rejectsEquivalentFreshKeyAndForeignOrClaimedReplacement`
- `CustomerOutboundCallTasksIT.expiresStalePendingInsideFreshCreateWithoutExpiryEvent`
- `CustomerOutboundCallTasksIT.rollsBackOldTerminationNewInsertAndEitherReplacementFactOnFault`
- `CustomerOutboundCallTaskConcurrencyIT.excludesLiveSubjectAcrossDistinctCallerBindings`
- `CustomerOutboundCallTaskConcurrencyIT.serializesTwoReplacementsWithoutTwoLiveSlotsOrLostFacts`
- `CustomerOutboundCallTaskConcurrencyIT.serializesCreateAgainstActiveAndUnknownCallWriters`
- `CustomerOutboundCallTaskConcurrencyIT.resamplesDeadlineAfterCallerAndTaskLockWaits`
- `CustomerOutboundCallTaskConcurrencyIT.restoresRoleWitnessAndPoolConnectionAfterFaultTimeoutOrPermissionDenial`

The existing S1 method identities remain present. CI inventories advance by exactly +9 Surefire and +9 Failsafe methods to 159/1409 and 59/877 (218 classes, 2286 methods total; 2287 annotation lines); POM inventory remains 59.

## Commands and results

All Maven commands used `/opt/jdk21` and the repository wrapper.

- `JAVA_HOME=/opt/jdk21 PATH=/opt/jdk21/bin:$PATH backend/mvnw -f backend/pom.xml -DskipTests test-compile` — **BUILD SUCCESS**, main and test sources compiled.
- `JAVA_HOME=/opt/jdk21 PATH=/opt/jdk21/bin:$PATH backend/mvnw -f backend/pom.xml -DforkCount=0 -Dtest=OutboundCallTaskSemanticsTests test` — **BUILD SUCCESS**, 7 tests, 0 failures/errors/skips.
- `JAVA_HOME=/opt/jdk21 PATH=/opt/jdk21/bin:$PATH ./mvnw -DforkCount=0 -Dtest=OutboundCallTaskBoundaryTests test` from `backend/` — **BUILD SUCCESS**, 5 tests, 0 failures/errors/skips, including the current source manifest and boundary checks.
- Focused semantics plus S2 boundary invocation — **BUILD SUCCESS**, 8 tests, 0 failures/errors/skips.
- `python3 -B -m unittest discover -s .github/scripts -p 'test_ci_validation.py'` — **OK**, 91 tests.
- `git --git-dir=/mnt/d/codex-call/.git/worktrees/codex-call17 --work-tree="$PWD" diff --check` — **PASS**, no whitespace errors.
- `docker info` — Docker client 29.1.3 was present, but server access failed exactly with `permission denied while trying to connect to the docker API at unix:///var/run/docker.sock`.
- `JAVA_HOME=/opt/jdk21 PATH=/opt/jdk21/bin:$PATH backend/mvnw -f backend/pom.xml -Dit.test=CustomerOutboundCallTasksIT,CustomerOutboundCallTaskConcurrencyIT failsafe:integration-test` — Testcontainers could not find a valid Docker environment; both IT class setup methods errored before any PostgreSQL test body ran. No PostgreSQL runtime proof is claimed.
- `CustomerOutboundCallTasksWebTests` could not start embedded Tomcat: `java.net.SocketException: Operation not permitted` while binding its local listening socket. Its S2 test compiled but did not execute.
- Mockito-backed service/repository focused tests could not initialize Mockito's inline mock maker. Dynamic self-attach was denied (`Could not self-attach to current VM using external process`); setting `-Djdk.attach.allowAttachSelf=true` did not resolve it. Their source compiled, but those test bodies did not execute successfully in this sandbox.

An initial focused test attempt also exposed an S2 boundary assertion that still prohibited the required `TASK_EXPIRED` reason string; it was narrowed to prohibit an expiry outbox append/event instead. The final boundary suite passed with that correction.

## Frozen and scope checks

The accepted plan, execution control, S1 implementation record, POM, README, existing migrations, and OpenAPI resource compared unchanged to HEAD. The frozen plan SHA-256 remains `35a020ce37085c6d3b06ac605798b626bc15d0e22884a21e7c78070302cfa1ae`; frozen OpenAPI LF SHA-256 remains `3bf14789e725f4be18014d805c69d0cb808f47bda4c6b1db8c80068d63e04c0f`. The architecture test verified the pre-PA50 production manifest inverse and the current 418-entry manifest. Existing S1 test names were compared against HEAD and retained; the exact nine S2 Surefire names and nine S2 IT names are the only additions. No migration, OpenAPI, POM, README, plan, Control, S1 evidence, or prior review artifact is changed. Repository `.codex` was left untouched.

No staging, commit, push, PR, merge, approval, readiness change, reviewer request, or external comment was made.

## Residual risks

PostgreSQL 16 SQL behavior, transaction rollback at each injected database fault, and the concurrency/deadline/role-witness races remain unexecuted because Docker access is denied. The web response test remains unexecuted because local socket binding is denied. Mockito-backed unit methods remain unexecuted because JVM attach is denied. The implementation and those test sources compile, but these environment limits mean S2 runtime behavior has not been independently demonstrated in this workspace.

## S2 fix1 — bounded missing-key rediscovery (2026-12-10)

Task label: `pa50-s2-fix1-gpt61sol-20261210-14`. Gate remains PA50 implementation S2 fix. This entry records implementation and validation only; it makes no acceptance, approval, readiness, or review-request claim. Earlier evidence above remains historical; this entry supplies the fix1 results.

### Root cause and correction

Controller-supplied PostgreSQL 16 evidence before fix1: all 49 focused Surefire tests passed; S2 IT passed except `CustomerOutboundCallTaskConcurrencyIT.excludesLiveSubjectAcrossDistinctCallerBindings`, which expected `{created, OUTBOUND_TASK_CONFLICT}` and observed `{created, SERVICE_UNAVAILABLE}` at line 66. This is supplied evidence, not a run performed by this fix author.

Two different bindings of the same subject initially discover only their own caller HMAC. Each locks its caller/number keys and waits for the shared subject. Once the winner commits, the loser discovers its new live task but has not locked the winner's caller/number keys. The existing `requireHeld` check rejects that discovery as unavailable before the live incompatible slot can reach conflict classification. Simply accepting the row under the subject lock would leave stale cross-caller housekeeping without the complete ordered caller/number locks.

`DefaultCustomerOutboundCallTaskService` now throws a private `MissingCandidateKeys` signal from both `requireHeld` and the final candidate-set check, all before business DML. An explicit catch around the first create transaction permits exactly one fresh create decision. The signal leaves the transaction callback, witness restoration runs, and `TransactionTemplate` rolls back before the retry starts. The retry rediscovers the binding and complete current live-candidate caller/subject sets and reacquires sorted caller, number, subject, activation/access, and task locks through the existing decision path. It never adds a caller/task lock while retaining the failed transaction's locks. The existing `databaseTime()` decision sample remains after the retry's waits and task locks; no timestamp or discovery set is carried across transactions.

A second missing-key signal escapes to the existing runtime-failure mapping and returns `SERVICE_UNAVAILABLE`. There is no loop, sleep, scheduler, or generic retry mechanism. The separate identical-key 23505 classification transaction, same-key replay, task/outbox mutation code, and transaction configuration remain unchanged. On a stable fresh decision, the unexpired other-binding task reaches the existing incompatible-slot `OUTBOUND_TASK_CONFLICT` classification without business DML. The unchanged target IT still asserts one task and one outbox fact. PostgreSQL execution of that outcome after fix1 remains outstanding because of the Docker limitation below.

### Fix1 changed paths and direct scope evidence

- `backend/src/main/java/com/onecall/core/ivr/internal/customeroutboundtask/DefaultCustomerOutboundCallTaskService.java`: private signal, exactly-one-retry branch, and missing-key guard changes only.
- `backend/src/test/java/com/onecall/archtests/architecture/CustomerOutboundCallTaskBoundaryTests.java`: only `CURRENT_MANIFEST_HASH` changed, from `7ac4f0f6b97a7acacf8df1c6ab60ab60c230e6fe079391b2d51fb980ab424e2c` to `43c3aed00e8fcb3f0ab21a93f979f96358e747f9f54f6866114ab92e3a9f3988`. The first focused run directly demonstrated that the service edit invalidated the current-production manifest pin. This current S2 candidate test path is explicitly authorized by accepted plan §9. The manifest still contains 418 entries, and the historical inverse, assertions, and test identities are unchanged.
- `docs/gateflow/pa50-customer-outbound-call-task-foundation-s2-implementation.md`: this appended fix1 evidence.

The first local focused run had 42 passes and two failures: the current manifest pin and `JooqOutboundCallTaskRepositoryTests.rollsBackBeforeClassifyingUniqueConstraintFailure`, whose source-position assertion was invalidated by initially placing the first transaction in a helper below the outer runtime catch. The final implementation puts the bounded branch directly in `create`, preserving that assertion without editing the repository test. Both checks pass in the final run.

No concurrency fixture adjustment was needed. `CustomerOutboundCallTasksIT` remains 12 methods and `CustomerOutboundCallTaskConcurrencyIT` remains nine, including the exact failing identity. The focused Surefire inventory remains eight classes / 49 methods (the boundary class remains five methods); seven classes / 44 methods ran successfully, and the five web methods encountered context-startup errors. Current S2 task IT inventory is two classes / 21 methods. Full source inventories remain 159 Surefire classes / 1,409 methods and 59 Failsafe classes / 877 methods. Fix1 adds or removes no repository test identity.

### Fix1 commands and results

Commands ran from the worktree root with JDK 21. Maven startup instrumentation was supplied on the command line only; no POM or test configuration was changed.

- `JAVA_HOME=/opt/jdk21 PATH=/opt/jdk21/bin:$PATH backend/mvnw -f backend/pom.xml -DskipTests test-compile` — **BUILD SUCCESS**. The later final focused invocation also recompiled all 393 main and 274 test source files after the final edits.
- `JAVA_HOME=/opt/jdk21 PATH=/opt/jdk21/bin:$PATH backend/mvnw -f backend/pom.xml -DargLine=-javaagent:/root/.m2/repository/org/mockito/mockito-core/5.23.0/mockito-core-5.23.0.jar -Dtest=CustomerOutboundCallTaskConfigurationTests,OutboundCallTaskSemanticsTests,CustomerOutboundCallTaskServiceTests,JooqOutboundCallTaskRepositoryTests,CustomerOutboundCallTaskBoundaryTests,OutboundTaskBindingDisplayTests,OutboundTaskActivationLockTests test` — final run **BUILD SUCCESS**, 44 tests, zero failures/errors/skips. Loading Mockito at JVM startup avoided the earlier self-attach limitation.
- A temporary `/tmp/Pa50Fix1RetryProbe.java`, compiled against the existing Surefire XML classpath using `/opt/jdk21/bin/javac -cp "$probe_classpath" -d /tmp /tmp/Pa50Fix1RetryProbe.java`, and run against the final compiled service using `/opt/jdk21/bin/java -javaagent:/root/.m2/repository/org/mockito/mockito-core/5.23.0/mockito-core-5.23.0.jar -cp "/tmp:$probe_classpath" Pa50Fix1RetryProbe` — **PASS**, eight deterministic mock-backed probes. They check conflict and second-discovery exhaustion at all three missing-key check positions, stale cross-caller convergence, and same-key replay after rediscovery. They also assert witness restore then rollback before a second transaction starts, sorted caller/number acquisition before subject/task access, a fresh database-time call after the retry task lock, and no abandoned-decision business mutations. These probes use a real `TransactionTemplate` with a mocked transaction manager/repository; they do not demonstrate PostgreSQL rollback or concurrency. No repository test was added or renamed.
- `python3 -B -m unittest discover -s .github/scripts -p 'test_ci_validation.py'` — **OK**, 91 tests. Source inventory inspection also confirmed the exact counts above.
- `docker info` — exit 1; exact server error: `permission denied while trying to connect to the docker API at unix:///var/run/docker.sock`.
- `JAVA_HOME=/opt/jdk21 PATH=/opt/jdk21/bin:$PATH backend/mvnw -f backend/pom.xml '-Dit.test=CustomerOutboundCallTaskConcurrencyIT#excludesLiveSubjectAcrossDistinctCallerBindings' failsafe:integration-test failsafe:verify` — **BUILD FAILURE** in class setup, reported as one test / one error: `CustomerOutboundCallTaskConcurrencyIT.start:13 » IllegalState Could not find a valid Docker environment. Please see logs and check configuration`. The target method body did not run. No post-fix PostgreSQL runtime success is claimed.
- `JAVA_HOME=/opt/jdk21 PATH=/opt/jdk21/bin:$PATH backend/mvnw -f backend/pom.xml -DargLine=-javaagent:/root/.m2/repository/org/mockito/mockito-core/5.23.0/mockito-core-5.23.0.jar -Dtest=CustomerOutboundCallTasksWebTests surefire:test` — **BUILD FAILURE**, five context-startup errors; embedded Tomcat could not bind its listening socket, with root cause `java.net.SocketException: Operation not permitted`. No web runtime success is claimed.
- `git --git-dir=/mnt/d/codex-call/.git/worktrees/codex-call17 --work-tree="$PWD" diff --check` — **PASS**; only existing LF/CRLF conversion warnings were emitted, with no whitespace error.

Local command logs are `/tmp/pa50-s2-fix1-compile.log`, `/tmp/pa50-s2-fix1-focused-final.log`, `/tmp/pa50-s2-fix1-probe-final.log`, `/tmp/pa50-s2-fix1-ci-tests.log`, `/tmp/pa50-s2-fix1-docker.log`, `/tmp/pa50-s2-fix1-targeted-it.log`, and `/tmp/pa50-s2-fix1-web.log`. They are local execution aids; this document is the repository evidence artifact.

### Fix1 residual and integrity

Post-fix PostgreSQL 16 shared-subject exclusion, real lock release/rollback, and deadline/concurrency behavior still require the controller's database-backed gate. Web execution still requires socket binding. The passing mock-backed probes and 44 focused tests do not replace those runtime checks.

An entry-time SHA-256 snapshot of 2,906 tracked/untracked worktree files, excluding `.codex`, was used to verify that fix1 changes only the three paths listed above and preserves all other current S2 candidate bytes. The boundary-file delta is exactly the manifest literal. No migration, V023, OpenAPI, POM, README, plan, Control, S1 evidence, prior review artifact, cancellation behavior, or other production logic was changed. `.codex` was left untouched. No stage, commit, push, PR, merge, approval, ready marking, review request, or external comment was made. No acceptance is recorded.


## S2 fix2 - exact current inventory and manifest reconciliation

Task: `pa50-s2-fix2-gpt61sol-20261210-15`; date: 2026-12-10. This is bounded oracle maintenance against the entry-time S2 candidate. The root cause was stale current inventory and resource expectations in older boundary tests after PA50 S2 added methods and fix1 changed production bytes. Product behavior is unchanged by fix2.

The controller **supplied** the fresh Java 21/Maven full-clean result: 159 Surefire classes / 1,409 methods, 1,403 passed and exactly six stale-oracle assertion failures. That full-suite run is not this author's execution. Local source recomputation confirms 159/1,409 Surefire, 59/877 Failsafe, 218/2,286 total classes/methods, 2,287 annotation lines, and 59 POM IT includes.

Changed paths and exact expectations (test paths are under `backend/src/test/java/com/onecall/archtests/architecture/`):

- `CustomerCatalogOfferReadAclBoundaryTests.java`: current 418-entry resource manifest SHA-256 `1d09efaccc6badc984a04922d7418fc5842585601db29ed088c3ec666581c329` -> `c4f53a3c80ae5c6a94619be607fe17ee14204f9b6e55c3364a271ab19314e447`; direct current unit/integration/annotation expectations `1400/868/2269` -> `1409/877/2287`; current test identity SHA-256 `a97b4edff2bd2797c20f948921f14dfdd8319fd06887cfbde3da22236c3202ad` -> `531292ad2f9e346b9547019c7a248cf94cf6c2f55c88ed4e83c24fa4b3854e5b`; current CI strings `[1400, 868]` -> `[1409, 877]` and `2269` -> `2287`.
- `CustomerOrderReadBoundaryTests.java`: current CI strings `[1400, 868]` -> `[1409, 877]`, annotation count `2269` -> `2287`, and exact Surefire/Failsafe XML method arguments `1400/868` -> `1409/877`.
- `EvidenceRoleIvrAssociationAclBoundaryTests.java`: current CI strings `[1400, 868]` -> `[1409, 877]` and `2269` -> `2287`.
- `OperationsTrialPolicyWriteBoundaryTests.java`: current helper expectation `UNIT_METHODS = 1400` -> `UNIT_METHODS = 1409`.
- This S2 evidence file: append this section only, as the final file-writing operation.

Each changed count describes the current source/CI/XML inventory. Python independently recomputed the resource digest using sorted `src/main/java` and `src/main/resources` relative paths, LF-normalized file SHA-256 values, and a terminal newline. It recomputed the identity digest from sorted unique `fqcn#method` entries using the existing ordinary-test regex and a terminal newline. The 418-entry PA50 manifest with `backend/` prefixes separately recomputes to the existing `43c3aed00e8fcb3f0ab21a93f979f96358e747f9f54f6866114ab92e3a9f3988`; that boundary file required no edit. `CustomerOrderCreationBoundaryTests` delegates to the catalog helper and required no edit. No additional consumer was changed.

Local commands and results:

- Entry snapshot: Python SHA-256 over `git --git-dir=/mnt/d/codex-call/.git/worktrees/codex-call17 --work-tree="$PWD" ls-files --cached --others --exclude-standard -z`, filtering private path components before file access: **2,906** tracked/untracked files recorded in `/tmp/pa50-s2-fix2-entry-hashes.json`. Recomputed counts/digests and entry identities are in `/tmp/pa50-s2-fix2-current-inventory.json` and `/tmp/pa50-s2-fix2-entry-identities.json`.
- `JAVA_HOME=/opt/jdk21 PATH=/opt/jdk21/bin:$PATH /opt/maven-3.9.9/bin/mvn -o -f backend/pom.xml -Dtest=CustomerCatalogOfferReadAclBoundaryTests,CustomerOrderCreationBoundaryTests,CustomerOrderReadBoundaryTests,EvidenceRoleIvrAssociationAclBoundaryTests,OperationsTrialPolicyWriteBoundaryTests,CustomerOutboundCallTaskBoundaryTests test`: **BUILD SUCCESS**, Java 21.0.13, six classes / **42 tests**, zero failures/errors/skips. Class counts respectively: 8, 8, 5, 8, 8, 5. Local log: `/tmp/pa50-s2-fix2-focused.log`.
- `python3 -B -m unittest discover -s .github/scripts -p 'test_ci_validation.py'`: **OK, 91 tests**. Local log: `/tmp/pa50-s2-fix2-ci-tests.log`.
- `git --git-dir=/mnt/d/codex-call/.git/worktrees/codex-call17 --work-tree="$PWD" diff --check`: **PASS**, existing line-ending conversion warnings only. Local log: `/tmp/pa50-s2-fix2-diff-check.log`; the check is repeated read-only after this append.

Integrity: entry-time hash comparison permits exactly the four test files and this appended evidence, with no file additions/removals. Reversing only the enumerated test replacements exactly reproduces each entry-time file hash, preserving every other byte, historical oracle (including historical 1400/868/2269 references), historical identity/resource digest, inverse/tamper assertion, and line ending. All 2,286 entry-time test identities are unchanged. The 159 unit classes, 59 IT classes/includes, CI workflow/helper/tests, accepted plan, production/resources, migrations V001-V022, OpenAPI, docs12/13/14/15/17, POM, README, and role/ACL SQL retain their entry-time bytes. Existing S2/fix1 changes remain as supplied. HEAD remains `e69abf714ca37849d06e98d3010a2cd6b7a707a3`.

Residual risks: this bounded execution does not establish a post-fix full-suite result or PostgreSQL/web runtime behavior. Web/container execution was not attempted or claimed in fix2; existing runtime gate requirements remain. No private `.codex` or `.pa8-*` file was read, copied, modified, staged, deleted, or committed. No stage, commit, push, PR action, merge, approval, ready marking, reviewer request, external comment, code review, S3 work, or self-acceptance occurred. Work stops after fix2 validation.

## S2 controller full-gate verification

Task: `pa50-s2-evidence-finalize-gpt61sol-20261210-16`; date: 2026-12-10. The following post-fix results are Controller-supplied evidence, not executions by this documentation author. They supplement the historical environment limitations above. No PostgreSQL, JAR, OpenAPI, or CI result is inferred solely from source.

- Fresh Java 21/Maven `clean test`: **BUILD SUCCESS**, 159 Surefire classes / 1409 methods, zero failures/errors/skips. The fresh XML validator reported `unit-reports: 159 classes / 1409 methods; failures=0 errors=0 skipped=0`.
- Unfiltered Java 21/Maven `-Pcontainer-smoke verify`: **BUILD SUCCESS** after 1 hour 28 minutes; Surefire 159/1409 and Failsafe 59/877 classes/methods, total 218/2286, zero failures/errors/skips. PA50 S2 ITs passed: `CustomerOutboundCallTaskConcurrencyIT` 9/9 and `CustomerOutboundCallTasksIT` 12/12. PostgreSQL 16.16 migration chain V001-V022 passed.
- Controller rerun of `.github/scripts/test_ci_validation.py`: **91/91 passed**. Actual shell blocks extracted unchanged from `.github/workflows/ci.yml` passed under `bash -e -o pipefail`: inventory `159/1409 + 59/877 = 218/2286`, 2287 annotation lines, 59 POM includes, historical identities retained; default and opt-in packaged JAR smokes with no DB/verifier adapter and JVM cleanup; dependency firewall baseline 37/34, ssm 72/65, counterparts 64, dependency-only 8, packager 1, deltas 35/0 and 31/0, and 116 adversarial probes. Large exact block bodies were transported over stdin after the inventory body as argv hit Linux E2BIG; workflow shell text was not changed or weakened.
- OpenAPI `npm run check:s3`: **passed** lint, bundle, generated types, typecheck, doc-map, media gateway lint, and 49 exact operations: 18 customer / 21 operations / 6 IVR / 3 public-share / 1 provider callback, with no missing/extra/duplicate/unversioned/multi-surface IDs. Separate `check:s2` passed static checks but intentionally failed its historical stage filter (32 expected versus current frozen 49 operations): a wrong-stage diagnostic, **not a passing check**. `check:s3` is the current contract verification.
- Frozen-path equality against accepted S1 HEAD `e69abf714ca37849d06e98d3010a2cd6b7a707a3` passed for V001-V022, OpenAPI, docs12/13/14/15/17, accepted PA50 plan, and S1 implementation evidence. Exactly 22 V0 migrations remain. Plan LF SHA256: `35a020ce37085c6d3b06ac605798b626bc15d0e22884a21e7c78070302cfa1ae`; OpenAPI LF SHA256: `3bf14789e725f4be18014d805c69d0cb808f47bda4c6b1db8c80068d63e04c0f`. Controller `git diff --check` passed with line-ending warnings only.
- Security validation s3 passed. Capacity validation s2 passed 113 fixture cases and 471 nonfinite probes, zero failed, explicitly without a production/procurement/cloud readiness claim.

Known cumulative failures remain explicit: `protocol/ivr/validate.mjs --stage s3` failed on unchanged A0 input because docs14 lacks the validator's expected named CHECK/column-dictionary text for many existing tables. Both acceptance validator invocations failed with `FAIL acceptance-validation (invalid-arguments)` and `state table header changed in section 7.1`. Every input path for these validators is byte-identical to accepted S1 HEAD. These are pre-existing residual validator/spec reconciliation candidates owned by later protocol/acceptance specification/tooling work, not current S2 code findings. No frozen file or validator was changed to make them pass.

Documentation integrity: immediately before this append, SHA256 and byte counts were captured for all 2,906 tracked/untracked non-private files. The append-only comparison must preserve the original evidence prefix, all other 2,905 file bytes, and the complete file set; its measured result is reported in the completion report. Private `.codex` and `.pa8-*` paths are excluded before file access. This update makes no hosted-CI-green, mergeability, approval, readiness, production-readiness, or external-provider-acceptance claim. No staging, commit, push, PR action, merge, approval, ready marking, reviewer request, external comment, code review, or S3 work is performed; work stops after append integrity verification.
