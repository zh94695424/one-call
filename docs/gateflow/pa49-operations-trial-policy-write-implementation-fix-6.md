# PA49 Implementation Fix 6 — Cumulative Fix 6D Evidence

## Identity And Disposition

- Current task: `pa49-trial-policy-write-implementation-fix6d-gpt-20261204-1900`; prior implementation task: `pa49-trial-policy-write-implementation-fix6c-gpt-20261204-1845`. Execution date: December 4, 2026, Asia/Shanghai. Task suffixes are supplied identifiers, not asserted execution timestamps; actual command timestamps remain in the logs.
- Workspace: `/mnt/c/Users/Administrator/.codex/worktrees/pa49-next-work-unit/codex-call`; supplied branch identity: `codex/pa49-next-work-unit`. Fix6D attempted read-only `git status --short`, but the Windows-form worktree gitdir could not be resolved; no Git repair or independently verified branch/tree status is claimed.
- Both accepted implementation defects are fixed in the retained files: affected-row locking and the published-state transition guard. Recovery 409 semantics and OpenAPI prose are unchanged.
- Fix6C compilation and focused selection passed: **10 classes / 84 tests, zero failures/errors/skips**. Fix6D independently compiled and passed **2 classes / 16 tests, zero failures/errors/skips**, including the previously failing manifest class. Fix6C source inventories retain **Surefire 151/1360** and **Failsafe 57/856**; no method identities changed in fix6D. These inventories are not claims of full-suite execution.
- Overall validation remains **blocked**, not fully green: PostgreSQL container setup is unavailable in this sandbox. The additional aggregate production-manifest assertion is repaired in fix6D under its explicit two-path allowlist; no full gate is claimed.

## Cumulative Retry History

1. The entry fix-6 artifact recorded an earlier scope stop because two catalog architecture tests consumed the current PA25 digest. The current binding allowlist explicitly authorizes those files; that prior authorization blocker is resolved. Earlier artifact statements are historical, not fresh validation evidence.
2. The supplied fix6B runtime ended without `turn.completed`. This attempt inherits no successful completion or test result from it, and did not read either reviewer artifact.
3. Fix6C performed scoped `rg` preflight over `backend/src` and `backend/ops` for the old V022 CRC `533289699`, V022 SHA256 `f010637041abf605e86a3c7ce992fec38f80959b6e53226cccb6a18197791904`, and PA25 SHA256 `e0588c5cf43457330bd5e6d891687e4c9378eeb2311c59f8013d5652df2abeee`. All active literal consumers found were in the supplied allowlist. No literal-driven scope expansion was necessary. Scoped instruction discovery found no nested AGENTS files in backend/docs.
4. Native Maven initially inherited Windows Java configuration and emitted `UtilBindVsockAnyPort:309: socket failed 1`. Explicit native `JAVA_HOME=/opt/jdk21` and PATH resolved this tooling issue. Native Java is Temurin 21.0.13; Maven is 3.9.9. Validation ran offline (`-o`), without dependency downloads or permission escalation.
5. The first focused run selected 11 classes / 92 tests: **1 failure, 26 errors, 0 skipped**. The failure was the out-of-scope production-manifest pin described below; the errors were Mockito self-attachment initialization failures. Existing boundary checks, including the refreshed IVR current chain, ran successfully.
6. An explicit command-line Mockito Java agent removed the attachment blocker without editing the POM or tests. A transparent narrower selection omitted the entire out-of-scope manifest-owning class: **10 classes / 84 tests passed**. After extending the existing lifecycle method with additional lock assertions, the same selection recompiled the final test sources and again passed **84/84**.
7. PostgreSQL was attempted for the three PA49 IT classes plus the two affected container checksum consumers: **27 reported setup errors, 0 assertion failures, 0 skipped**. A fresh Maven retry limited to the three PA49 classes produced **10 setup errors**. A final retry against the final compiled sources and all five selected classes again produced **27 setup errors**. No database behavior is claimed as executed successfully.
8. Fix6D independently recomputed the current production/resource manifest before editing, confirmed exactly **393 entries** and aggregate `6524feda638bb7ebfc6036a01e3c5aa991b0e8381f7801712fd75ad420751670`, then replaced only the stale current aggregate literal in `migrationOnlyAddsOnePackagedResource`. Fresh compilation and both selected boundary classes passed; PostgreSQL was not retried in this bounded repair.

## Code Decisions

### Affected-Row Locks

- The campaign advisory lock and owner namespace are unchanged. The existing command path still takes that lock, rereads authority, and enters the entitlement role before invoking repository operations.
- `policies(UUID... affectedIds)` performs unlocked campaign discovery when no IDs are supplied. For affected IDs it deduplicates the IDs, binds only those IDs in an `IN` predicate, and issues one `SELECT ... ORDER BY id FOR UPDATE`; PostgreSQL UUID ordering is ascending by default. There is no campaign-wide `FOR UPDATE` query.
- Create discovers the natural-key row; an existing row is reread under its ID lock before replay/content decisions. Absent create takes no row lock and relies on the already-held campaign advisory lock.
- Replace locks/rereads only the target. Publish discovers the prior current ID, then locks/rereads target plus prior current together in one ordered query. Publishing the already-current target deduplicates to one ID. Publish decisions and prior retirement use those locked rows.
- Disable locks/rereads only the target and substitutes that locked row into the discovered current-state view before deciding. Target revision/state decisions use the locked row.
- Exactly-one DML assertions, revision CAS predicates, atomic prior retirement, audit/outbox behavior, rollback and recovery handling remain intact. No recovery status mapping was changed.

### Published Guard

- Existing identity, content, publisher and publication-time immutability checks remain.
- An enabled published row can only transition to disabled with revision exactly `OLD.revision + 1`; the arithmetic comparison is widened to bigint. Enabled-to-enabled updates, including nominal no-ops or revision-only updates, are rejected.
- A disabled published row cannot become enabled and cannot change revision. Exact same disabled state/revision is allowed as a no-op, subject to all identity/content/publisher/time immutability checks.
- Only V022 changed; no new migration or edits to V001–V021, historical ACL oracles, or OpenAPI were made.

### Assertions Within Existing Test Methods

- Schema IT now rejects enabled-state no-ops/revision drift, wrong disable increments, disabled re-enable with or without an increment, disabled revision changes, and disabled content/publisher/time mutation; it accepts exact disable and exact disabled no-op.
- Role IT exercises these guard restrictions using the actual runtime login switched to the entitlement role, including a permitted disable and disabled no-op.
- Lifecycle IT holds an unrelated policy row lock while absent create, natural-key replay, replace, publish, publish-with-prior, current-publish replay and disable must succeed. It checks zero row-lock statements for absent create, one ordered affected-ID statement otherwise, two IDs only for publication with a distinct prior, one deduplicated ID for current-publish replay, and advisory-before-row-lock ordering.
- The same existing lifecycle method holds an affected target or prior-current lock and asserts operation-specific 409 plus unchanged policy/fact state for natural-key replay, replace, publish target, publish prior and disable. These PostgreSQL assertions compile but remain runtime-unverified because setup is blocked.
- Boundary assertions cover the affected-ID SQL construction and irreversible guard. No test class or test method was added, removed or renamed; identities remain 151/1360 and 57/856.

## Exact Current Checksums

| Input | Bytes | Flyway Line CRC32 | Raw SHA256 | Canonical-LF SHA256 |
| --- | ---: | ---: | --- | --- |
| V022 | 3,487 | -1778894221 | `b54a022c6afd98192136c6dc47e8010614799cafc79139cde4eb118f77352f8b` | `b54a022c6afd98192136c6dc47e8010614799cafc79139cde4eb118f77352f8b` |
| PA25 | 98,783 | n/a | `5e7eab16f9d86773204323d086d8fe5062456d23ad5e2e42ed99ea9e9ff9eadc` | `5e7eab16f9d86773204323d086d8fe5062456d23ad5e2e42ed99ea9e9ff9eadc` |

- Flyway CRC was recomputed by updating CRC32 with each UTF-8 logical line, excluding line terminators, then representing the result as signed int32. Raw and LF SHA256 were recomputed independently with Python standard-library hashing.
- PA25's current V022 history row, schema history expectations, customer-evidence history assertion and customer-catalog V022 inverse row use the new CRC.
- Current PA25 digest literals changed only in the two IVR tests and two catalog architecture tests. Current V022 hash literals changed in the two IVR tests.
- Both IVR **current 30-entry** binary aggregates are now `070c66813b192cc69b9281e1c715cc71aef050857c872b14416c6206766050c3`. Encoding remains sorted UTF-8 path bytes + NUL + decoded raw SHA256 bytes + decoded LF SHA256 bytes, with no row terminator.
- Both historical **29-entry** maps retain aggregate `e15e332343d9126a5230f482a9116516bae34035eee2a4b0fb38b61d631d7498`. Historical predecessor maps/digests, including the boundary's intermediate 30-entry chain, remain unchanged. Tamper, delimiter, LF/CRLF and missing/extra-resource assertions were not weakened or removed.
- Independent in-memory verification confirmed both current aggregates and both historical 29-entry aggregates. Existing IVR boundary LF/CRLF and tamper assertions passed. A 21-file raw-hash snapshot stayed unchanged through final validation; V001–V021 were never task-edited. Existing predecessor boundary checks passed.
- A final active-source/provisioning literal scan found none of the replaced old CRC/V022/current-PA25 literals. Historical documentation was not rewritten to erase old identities.

## Validation Commands And Logs

All Maven commands use `/opt/maven-3.9.9/bin/mvn -o -f backend/pom.xml` with `JAVA_HOME=/opt/jdk21` and native Java/Maven first on PATH.

| Run | Selection / command suffix | Evidence | Result |
| --- | --- | --- | --- |
| Compile | `-DskipTests test-compile` | `/tmp/pa49-fix6c-compile.log` | BUILD SUCCESS; production and all test sources compiled |
| Initial focus | `-Dtest=... test`, 11 named classes | `/tmp/pa49-fix6c-focused.log` | 92 tests; 1 manifest failure and 26 Mockito errors |
| Agent retry | 10 named classes, agent option below | `/tmp/pa49-fix6c-focused-retry.log` | 84 passed |
| Final focus/recompile | same 10 classes and agent | `/tmp/pa49-fix6c-final-focused.log` | BUILD SUCCESS; 84 passed after final assertion edits |
| Initial PostgreSQL | `-Pcontainer-smoke -Dit.test=... failsafe:integration-test failsafe:verify`, five classes | `/tmp/pa49-fix6c-postgresql.log` | blocked; 27 setup errors |
| PA49 PostgreSQL retry | same goals, three PA49 classes | `/tmp/pa49-fix6c-postgresql-retry.log` | blocked; 10 setup errors |
| Final PostgreSQL retry | same goals, five classes, final compiled sources | `/tmp/pa49-fix6c-final-postgresql.log` | blocked; 27 setup errors |
| Docker diagnostic | `docker info` | `/tmp/pa49-fix6c-docker-info.log` | permission denied connecting to Docker socket |
| Fix6D compile | `-DskipTests test-compile` | `/tmp/pa49-fix6d-compile.log` | BUILD SUCCESS; all 263 test sources recompiled, production classes up to date |
| Fix6D boundary/manifest | `-Dtest=OperationsTrialPolicyWriteBoundaryTests,CustomerCatalogOfferReadAclBoundaryTests -DargLine=-javaagent:/root/.m2/repository/org/mockito/mockito-core/5.23.0/mockito-core-5.23.0.jar test` | `/tmp/pa49-fix6d-focused.log` | BUILD SUCCESS; 2 classes / 16 tests; 0 failures/errors/skips |

The command-line agent is `-DargLine=-javaagent:/root/.m2/repository/org/mockito/mockito-core/5.23.0/mockito-core-5.23.0.jar`.

The fix6C final focused classes are `TrialPolicyWriteSemanticsTests`, `OperationsTrialPolicyCommandTests`, `TrialPolicyWriteRequestBinderTests`, `OperationsTrialPolicyWriteConfigurationTests`, `OperationsTrialPolicyWriteWebTests`, `OperationsTrialPolicyWriteBoundaryTests`, `CustomerEvidenceBoundaryTests`, `OperationsIvrSessionReadBoundaryTests`, `OperationsCatalogVersionBoundaryTests`, and `OperationsCatalogDraftBoundaryTests`. The first selection also included `CustomerCatalogOfferReadAclBoundaryTests`; its exclusion on retry was not repair of that failure. Fix6D directly ran that entire previously failing class (8 tests) and the affected `OperationsTrialPolicyWriteBoundaryTests` (8 tests) with the Mockito agent.

The five PostgreSQL classes are `OperationsTrialPolicyDraftSchemaIT`, `OperationsTrialPolicyWriteLifecycleIT`, `OperationsTrialPolicyWriteRoleLeastPrivilegeIT`, `CustomerCatalogOfferReadPrivilegesIT`, and `OperationsIvrSessionReadsIT`. Counts above describe setup-error reports, not successful exercise of their test bodies.

Source identity was checked with the existing `ci_validation.source_inventory` for unit tests and matching integration method-name inventories. Hash and inventory auxiliaries are `/tmp/pa49-fix6c-hashes.json`, `/tmp/pa49-fix6c-file-hashes.json`, `/tmp/pa49-fix6c-inventory.json`, and `/tmp/pa49-fix6c-v001-v021.json`. These `/tmp` logs are local-run evidence, not a claim of durable external publication.

## Fix6D Final Manifest-Pin Repair

- Authorized authored paths for this repair are exactly `backend/src/test/java/com/onecall/archtests/architecture/CustomerCatalogOfferReadAclBoundaryTests.java` and this cumulative artifact. No production, migration, OpenAPI, provisioning, Control or other test file was authored in fix6D.
- Before editing, an independent Python `hashlib.sha256` traversal read every regular file under `backend/src/main/java` and `backend/src/main/resources`, decoded UTF-8, normalized CRLF to LF, and hashed the canonical bytes. Each entry is the backend-relative forward-slash path, a space, and its lowercase SHA256. Entries are sorted lexicographically and joined with LF plus a final LF before aggregate SHA256. This imports no test helpers and uses no historical inverse or exclusions for the current manifest. Evidence: `/tmp/pa49-fix6d-manifest-before.log`; full entries: `/tmp/pa49-fix6d-current-manifest.txt`.
- Confirmed before editing: **393 entries**, aggregate **`6524feda638bb7ebfc6036a01e3c5aa991b0e8381f7801712fd75ad420751670`**. Only the current aggregate assertion changed from `0cc7f1e3ca89f9328bc6686bf27945d9c442bd45c1466d96dd3a91843b8d616e` to that value. A byte-for-byte comparison against `/tmp/pa49-fix6d-boundary-before.java` verified exactly one digest substitution and no other test-file change.
- The historical **383-entry** inverse aggregate `ba3799eb0437066e97e766f09ab213e097fae6e9b3df33b969b03bf220be651a`, V022/new-source exclusions, source pins, tamper/missing/extra/rename assertions and all method identities are untouched. Both complete boundary classes passed, not merely the repaired method.
- Final test-file raw/LF SHA256: `492c7edfa4bfc45e70a61b3bd2e574c6cde75b3d9d90bb19366e1c88126de10f`. Compile completed at `2026-12-04T18:29:38+08:00`; targeted tests completed at `2026-12-04T18:30:12+08:00`. Commands used native Java/Maven, offline mode and the agent specified above, with no configuration edits. Logs under `/tmp` are local evidence only.

## Remaining Validation Blocker And Resolved Pin

1. **PostgreSQL runtime unavailable.** Testcontainers reports `java.net.SocketException: Operation not permitted` connecting to `unix:///var/run/docker.sock`, then no valid Docker environment. The socket resolves to `/var/run/dify.sock`; `docker info` independently reports permission denied. Fresh-process retries reproduce the setup blocker. No daemon, socket, runtime configuration, permissions or sandbox policy was changed. Database trigger behavior, lock contention, migration replay and least-privilege behavior require a functioning PostgreSQL test runtime before they can be claimed as passed.
2. **Resolved in fix6D: production-manifest digest.** The 393-entry manifest includes the changed repository and V022. It is an additional aggregate consumer, not a literal consumer of the old V022 CRC/SHA or current PA25 digest, so fix6C's required literal preflight did not identify it. Its path was outside fix6C's allowlist and was not edited then. Fix6D explicitly authorizes this path and repairs only its current aggregate pin after independent confirmation. The original failing result remains recorded as historical evidence; the fresh 16-test pass resolves this assertion, not the PostgreSQL blocker or any full gate.

## Final Authored Paths And Hashes

The following 13 code/test/provisioning files changed in fix6C, not in the bounded fix6D repair. Their retained raw and LF SHA256 values are identical; the table gives that shared value from fix6C evidence. Fix6C's fourteenth authored path was this cumulative artifact: `docs/gateflow/pa49-operations-trial-policy-write-implementation-fix-6.md`. Fix6D's additional test-file hash is recorded above.

| Authorized path | Final raw / LF SHA256 |
| --- | --- |
| `backend/src/main/java/com/onecall/core/entitlement_metering/internal/operationspolicy/JooqTrialPolicyWriteRepository.java` | `2502355b4783cb1224eb5b1f556e55f8281ef4a5ce60ec9702473a5c42e9493e` |
| `backend/src/main/resources/db/migration/V022__operations_trial_policy_drafts.sql` | `b54a022c6afd98192136c6dc47e8010614799cafc79139cde4eb118f77352f8b` |
| `backend/src/test/java/com/onecall/archtests/container/OperationsTrialPolicyDraftSchemaIT.java` | `4cd1163d0de0276b1946cb97b9b912088dc2f7bf48c65a36ff21bec7da0675d4` |
| `backend/src/test/java/com/onecall/archtests/container/OperationsTrialPolicyWriteLifecycleIT.java` | `20e3a99a10743126bceccc1519f0fe09705bdb95ccc8decee2682bb62adc0879` |
| `backend/src/test/java/com/onecall/archtests/container/OperationsTrialPolicyWriteRoleLeastPrivilegeIT.java` | `7e24f637b577cbf3fc7d6870dbeba16afca21fe29711979dd854679bfce27817` |
| `backend/src/test/java/com/onecall/archtests/architecture/OperationsTrialPolicyWriteBoundaryTests.java` | `4dd2960168b8569cd01069f71a7741411a36f4c19bfae951435ae6d76115eb71` |
| `backend/ops/postgresql/pa25-runtime-identities.sql` | `5e7eab16f9d86773204323d086d8fe5062456d23ad5e2e42ed99ea9e9ff9eadc` |
| `backend/src/test/java/com/onecall/archtests/architecture/CustomerEvidenceBoundaryTests.java` | `4f5969d110dbcb65a7563545f205e0bfc4ffec28dc9a8d3dcc8e81b99e0b272c` |
| `backend/src/test/java/com/onecall/archtests/container/CustomerCatalogOfferReadPrivilegesIT.java` | `9e71680f5e3ec830f2b87fbb84bbecc259cfbc2b9d2d0dff82882bd765e138e3` |
| `backend/src/test/java/com/onecall/archtests/container/OperationsIvrSessionReadsIT.java` | `ed08baad6f0b22b1f7de1290ee835034b9cbdb806445e650f5756eedd913a40b` |
| `backend/src/test/java/com/onecall/archtests/architecture/OperationsIvrSessionReadBoundaryTests.java` | `dcf493558dc4202220255f4a6f3d4a91b86a32f06e5331f56325b4b2dabf4800` |
| `backend/src/test/java/com/onecall/archtests/architecture/OperationsCatalogVersionBoundaryTests.java` | `6cef44c60a2588ebc19216390a5a45b79a9b69b6a99a59ba24db0e98a51b713b` |
| `backend/src/test/java/com/onecall/archtests/architecture/OperationsCatalogDraftBoundaryTests.java` | `de37f2a3b4381f5d0054634be54ec8cd8b1825f0583c0230aa1586f5d3cef72b` |

## Custody And Residuals

- Fix6C authored edits were restricted to its supplied 14 paths; fix6D authored edits are restricted to its exact two-path allowlist. The read-only Git status failure is disclosed above. No Git repair, staging, commit, branch creation, push, PR, merge, approval, mark-ready action, reviewer request, external comment, issue mutation, next gate or subagent dispatch occurred.
- Fix6D inspected ancestor AGENTS instructions and scoped backend/docs instruction discovery only; no unrelated worktree scan, `find /mnt`, reviewer-artifact read, Control read/edit, plan read/edit, OpenAPI edit, V001–V021 edit, historical-map edit or ACL-oracle edit occurred. Existing unrelated workspace content is not claimed to belong to this task.
- Maven generated normal `backend/target` output and annotation-processor output under `build/generated-spring-modulith`; these are validation-generated files, not authored patch expansion. No Git-based clean-tree or tracked-diff claim is made, and no cleanup of unrelated files was attempted.
- Final retained implementation is compiled, fix6C's focused 84-test selection passed, and fix6D's fresh targeted 16-test selection passes. Both source inventories and all method identities are preserved. The production-manifest assertion is repaired; PostgreSQL behavior remains unverified. Full Windows/package/contract gates were not run or inherited as fresh results; full gates are left to Controller.
- This artifact supersedes the prior fix-6 scope-stop report and records the final cumulative state. Execution stops at this artifact; no downstream workflow is initiated.
