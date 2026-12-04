# PA49 Implementation Fix 1 — Contract-Conflict Stop

## Current Attempt — December 4, 2026

- Task: `pa49-trial-policy-write-implementation-fix1-gpt-20261204-01`; worktree `/mnt/c/Users/Administrator/.codex/worktrees/pa49-next-work-unit/codex-call`. Runtime: OpenAI / Codex CLI; model/tier not independently attested. No subagent or reviewer dispatched.
- **STOP: PA49-IMPL-FIX1-BLOCK-01.** Failure4 exposes a historical privilege contradicting the accepted contract. The user requires stopping if a fix requires scope expansion or an accepted-contract change. Only the two assigned cumulative reports change; no production/test/fixture/assertion/count, migration, provisioning or plan change is applied. All six failures remain open; M1/M2 remain UNACCEPTED.

## Blocking Evidence And Required Disposition

`V004__catalog_order_and_payment.sql:26` enters `platform_reliability_owner`; lines28–35 explicitly grant platform USAGE and `platform.outbox_append(text,text,text,uuid,text,jsonb,text,text)` EXECUTE to `entitlement_metering_role`, among other roles. Lines39–44 also grant audit USAGE/append EXECUTE to that role. V004 raw SHA256 is `8d03b32814baf9a9a812e89d3f56f666a5fb025fc518ab92d454fdcf6f5ea030`, matching the preserved predecessor inventory. Source inspection finds no subsequent revocation of that entitlement Outbox grant in V005–V022. V006's additional owner grant does not erase V004's runtime grant.

The retained Windows-native role IT report independently records `entitlementRoleCannotWriteOrAppendAuditAndOutbox` expecting `"f"` but receiving `"t"` at the initial `has_function_privilege` assertion. The historical explicit runtime grant explains this observation; it is not a newly introduced V022 grant or an unordered comparison. Direct-table denial is a separate property and does not negate function EXECUTE. PA49 must still issue audit/Outbox calls under IAM on the same enlisted witness.

Accepted plan lines587/589 explicitly require entitlement Outbox EXECUTE absent and say it already lacks EXECUTE; the plan also freezes predecessors and permits only four column-UPDATE additions. Changing the expectation to true contradicts that accepted assertion; revoking the actual grant adds a privilege removal outside the +4-only V022 boundary. Editing V004 violates predecessor custody. No such workaround is authorized or applied.

Controller/Database/Security must adjudicate either a bounded baseline-contract correction retaining historical grants while proving PA49's IAM-only append execution, or an explicitly authorized privilege-removal migration/security change with compatibility evidence. This report chooses neither. Resume implementation only after that disposition.

## Six-Failure Inspection — Repairs Not Applied

| Failure | Evidence and repair direction |
| --- | --- |
| 1 — schema immutability | V022's guard rejects DELETE, but V006 lines595–597 enroll the trigger for `BEFORE UPDATE` only. The failing method includes a DELETE after its guarded immutable UPDATE vectors. Its same-line stack does not identify the individual statement; source identifies the unguarded DELETE. Owner-side trigger enrollment must cover DELETE without weakening update assertions or editing predecessors. No runtime reproduction claimed here. |
| 2 — activation lifecycle | `entitlement_grant` defines `granted_units`, not `granted_seconds`; the final lifecycle query targets the wrong column. Correct it while retaining HTTP create/replace/publish, exact consent negatives, issuance identity/amount and replay fact counts. |
| 3 — ACL restoration | Retained audit ACL entries match but the restored IAM entry moves to the end. Compare canonical complete exploded ACL tuples/maps including grantee, grantor, privilege and grant option, not `proacl::text` ordering. Keep exact restoration equality. |
| 4 — entitlement append | Blocking historical-grant/accepted-contract conflict above. Do not remove the probe, skip the test, silently change its expectation or introduce an unapproved revoke. |
| 5 — provisioning | `expected: 0 / but was: 3` is the exit status of `base.psql("check")`, the method's first assertion, not a SQL grant-option count. Later four-tuple/permission queries have not run. The shared activation fixture adds random `pa31_activation_*` login/two SET memberships after initial provisioning; PA25 lines4084–4105 reject extra edges. This is a source-supported fixture-topology explanation, not an observed grant-option violation or cross-product overcount. Capture psql diagnostics and isolate the exact graph probe from temporary memberships on resume, preserving 450/12/8 oracles. |
| 6 — Outbox grantor | `platform_owner` does not exist; actual issuer is `platform_reliability_owner`. Use that owner for revoke/restore and compare canonical exact ACL/grant-option state, retaining rollback-after-audit/retirement proof. |

## Actual Validation And Residuals

- Read current Control, accepted plan, reports, migrations, fixtures and retained Windows-native Failsafe reports. Controller's prior result is **30 methods:24 passed,4 failures,2 errors,0 skips**; prior focused units are **56/56**. These are not fix1 executions. No failure is marked fixed.
- `cmd.exe /d /c ver` exits1 with WSL `UtilBindVsockAnyPort:309: socket failed 1`; no Windows process/test starts. `docker info --format '{{.ServerVersion}}'` exits1 with permission denied on `/var/run/docker.sock`. No daemon/permission/environment workaround is attempted.
- **NOT RUN in fix1:** fresh focused56, three PostgreSQL classes30 methods, full regression/container verification, packaging/smokes or hosted validation. Required fresh **56/56 and30/30 with zero failures/errors/skips are not satisfied**. Contract-conflict stop precedes implementation and further test work.
- Customer discovery, real-data census/NOT VALID cleanup, full-runtime/hosted evidence and deployment residuals retain their prior owners. No production capability, successful ACL migration, acceptance or readiness is established.
- No stage/commit/push/branch/PR/merge/approval/ready/reviewer/external/issue action or code review. Git metadata is read only via the explicit Linux git-dir path, not repaired. No Control/plan edit. Earlier entries below remain dated history; claims that entitlement historically lacks Outbox EXECUTE are superseded by this evidence, not silently accepted.

# PA49 Trial-Policy Write Implementation — Continuation 4

## Current Attempt — December 4, 2026

- Task: `pa49-trial-policy-write-implementation5-gpt-20261204-01`; worktree `/mnt/c/Users/Administrator/.codex/worktrees/pa49-next-work-unit/codex-call`.
- Input and unchanged output HEAD: `50b294f0d3cff7bbc0ab35680f8a2dd1d2f43409` (Controller acceptance of the consent-metadata amendment). Output is dirty authorized source plus these cumulative reports, **not a tested implementation commit**. Runtime: OpenAI / Codex CLI; serving model/tier not independently attested. No sub-agent or reviewer dispatched.
- Resumed the retained partial source after reading Control, cumulative plan, fixes1–4, blocker reports, decisions/defaults and dirty implementation. `PA49-IMPL-BLOCK-01` through `04` are resolved by the recorded decisions/authorizations and accepted metadata amendment. None is reopened. There is no newly discovered unavoidable source path.
- **M1 and M2 remain UNACCEPTED and PostgreSQL/runtime-UNVERIFIED.** Implementation and static/offline evidence are supplied for Controller Windows-native validation; they are not deployment, hosted-gate, production-readiness or live acceptance. Docker and local socket restrictions prevent the required end-to-end proof here. Earlier reports below describe historical stops, not current authority or current source status.

## Implemented Source And Contract

- Repaired the binder's Jackson3 `tools.jackson.core.StreamReadFeature` import. Create/replace accept only their five required fields, including exact nonblank/NUL-free/UTF-8-encodable `promptVersion` of1–64 Unicode code points and lowercase64-hex `contentSha256`. Missing/null/type/unknown/duplicate/trailing-token/invalid UTF-8/non-integral/out-of-int32/path/media/idempotency-header cases fail closed. No metadata defaults or caller-controlled campaign/policy code.
- Server fixes `policyCode=campaign_key=FIRST-TRIAL`. Canonical S has exactly seven sorted semantic keys; H hashes exact UTF-8 canonical S; explicit replay P has those seven fields plus `snapshot_sha256` (eight). No Unicode normalization. Stored integrity validates closed S, types, relational agreement and recomputed H before replay/publication/recovery. Recognized legacy pseudo-draft conflicts retain their accepted precedence. Content digest is not H.
- Four routes use existing employee authentication and current ACTIVE ADMIN authority. Precedence remains route404 → authentication401 → structural422 → authority403 → target404 → state409. Create201/exact replay200; replace revision CAS/no-op/immediate-successor replay; publish retires old enabled policy before publishing with the actual authenticated employee; disable is terminal/idempotent only with matching revision. Draft and State each remain nine keys and do not expose metadata/raw snapshots.
- Same enlisted physical connection/witness and shared qualified write template; IAM pre-read → entitlement campaign lock → login → fresh IAM read → entitlement owner read/DML → IAM audit/Outbox → login restoration. Owner lock budgets remain2s/250ms/5s, with one bounded no-write recovery and no mutation/append resend. Ambiguous connections are quarantined via existing pool eviction, not new pools/credentials/privileges. Initial lock conflict409 differs from unresolved recovery503.
- IAM appends exact redacted11-key audit and8-key Outbox facts atomically. Draft changes append audit only; true publish/disable append Outbox; replays append neither. Entitlement runtime gains no Outbox EXECUTE. Exact action-derived identity labels are not a new audit dedupe facility.
- Existing production `ActivationTrialPolicySnapshot`, `DefaultActivationTrialService`, activation command service and V001–V021 remain logically/byte-preserved as applicable. The new lifecycle IT composes the actual HTTP producer and existing customer activation fixture: create→metadata replace→publish→exact metadata activation; each changed tuple field→409 `CONSENT_REQUIRED` with unchanged issuance/fact inventories; exact replay preserves counts. This is authored test source, **not an executed PostgreSQL success**.
- OpenAPI changes are limited to the two draft request metadata extensions. Contract mutations and client compile-time positives/negatives preserve frozen responses. No customer endpoint: `PA49-CUSTOMER-DISCOVERY-01` remains accepted residual, owned by API/Entitlement/Product in the later customer consent-requirements projection/API work unit. Supplied digest identity does not establish document provenance.

## Tests, Maintenance And Custody

- Nine new production Java files, nine new test classes plus one support fixture. Six unit classes allocate12/12/8/10/6/8 methods; three IT classes allocate8/14/8. Final inventory: production368, tests263, resources25, migrations22; Surefire151/1360 and Failsafe57/856;208 test classes/2216 methods and2217 annotation-bearing lines. Historical method identities remain independently checked.
- M1 source tests cover021→022 and fresh022, named checks/null publisher/FK/default-enabled rejection, legacy census/row preservation, draft revision/identity freezes, published immutability, failed transactional DDL rollback and exact owner-issued non-grantable+4 column grants with unchanged issuer definition.
- M2 source tests cover HTTP semantics/auth precedence, real advisory-lock waiting/revocation/timeout, same/changed-key create races, identical/different replace races, competing publication, disable and replace/publication races, real DML/audit/Outbox rollback injection (including both retirement/publication positions), stored tamper/overflow, exact facts and role witnesses. JDBC commit fault delegates actual COMMIT before08006; rollback-before-COMMIT drops the connection. Recovery vectors include committed create/replace reconciliation, publish/disable stale results, no-op results, authority revocation, corruption and recovery lock timeout. Every PostgreSQL assertion remains unexecuted here.
- Latest-history maintenance advances to022 without changing historical target prefixes. PA44 legacy projections and the existing unpublished activation scenario preseed021 before upgrading; pseudo-drafts are not newly inserted after022. PostgresContainerIT resolves22 while its staged applied13 boundary stays historical. PA25 history22 includes V022 checksum; monitored450/customer92/7 logins/12 memberships/8 Operations SET edges remain separate from entitlement+4.
- POM includes all57 ITs; CI carries exact new class/method sets, historical subtraction arithmetic, source=CI=POM assertions, packaged V022-once and22 migrations, and four write-route smoke probes. CI helper tests retain fail-closed report/attestation behavior. No hosted run or tested-SHA/runtime-tree attestation was published.
- Historical source manifests are reconstructed by fixed current-byte pins and exact inverse additions, not silently rebaselined. Both IVR29-entry historical maps/digests are retained; current30-entry maps add V022 and explicit current support pins. Docs14/docs15 preserve their original raw prefixes, with one closed PA49 overlay each and independent suffix pins. README/runbook retain historical pre-PA36 suffixes. Current/inverse OpenAPI and document tamper negatives run in the focused suite.

## Executed Validation

Linux toolchain: `JAVA_HOME=/opt/jdk21`, PATH includes `/opt/jdk21/bin:/opt/maven-3.9.9/bin`; Java21.0.13/Maven3.9.9. Node is `/opt/node-v22.23.4-linux-x64/bin/node`22.23.4. Maven is offline (`-o -B -ntp`). Mockito needs the **command-only** agent argument `-DargLine=-javaagent:/root/.m2/repository/net/bytebuddy/byte-buddy-agent/1.18.15/byte-buddy-agent-1.18.15.jar`; no unrelated POM workaround.

| Command/check | Actual outcome and evidence |
| --- | --- |
| Production compile / all-test compilation | Working Linux Java compiles368 production and263 test files. Final later source recompilation is tracked in final validation logs; compilation is not PostgreSQL proof. |
| Focused unit/web/binder/configuration/architecture + existing activation parser tests | **Exit0,232 tests, failures0/errors0/skips0**, including all56 new unit methods. `/tmp/pa49-implementation5-final-focused.log`. Tests were run with the command-only Byte Buddy agent. |
| Full ordinary `mvn ... test` | Exit1,1360 tests,1 failure/82 errors/0 skips in `/tmp/pa49-implementation5-full-unit.log`. The sole stale POM54 assertion was fixed to57 and the focused rerun passed. The82 errors originate in embedded Tomcat `java.net.SocketException: Operation not permitted` / subsequent Spring context failures. Not a passed full suite. |
| Focused PostgreSQL `mvn -Pcontainer-smoke -Dit.test=OperationsTrialPolicyDraftSchemaIT,OperationsTrialPolicyWriteLifecycleIT,OperationsTrialPolicyWriteRoleLeastPrivilegeIT test-compile failsafe:integration-test failsafe:verify` | Exit1; startup failures, reported10 errors/0 skips. Testcontainers cannot find an accessible Docker environment; none of the30 intended behavior methods establishes a DB result. `/tmp/pa49-implementation5-final-it.log`. |
| Full `mvn -Pcontainer-smoke ... clean verify` | Exit1,1360 tests, failures0/errors82/skips0 (socket/context restrictions); not a full pass. `/tmp/pa49-implementation5-final-verify.log`. |
| `docker info --format '{{.ServerVersion}}'` | Exit1, permission denied at `/var/run/docker.sock`. No daemon/socket/privilege change attempted. |
| `/mnt/c/Windows/System32/cmd.exe /c ver` | Exit1, `WSL UtilBindVsockAnyPort:309: socket failed 1`; Windows interop unavailable from this attempt. |
| `python3 -B -m unittest discover -s .github/scripts -p test_ci_validation.py` | Exit0,91 tests. `/tmp/pa49-implementation5-python-final2.log`; final pin refresh also passes91/91 in closeout. Earlier pin failures are retained in intermediate logs and are not passes. |
| Checked-in workflow Python static assertions | Exit0: exact source/CI/POM and historical arithmetic; XML checks and success-print claims deliberately excluded because DB reports are unavailable/failed. `/tmp/pa49-implementation5-ci-static-final2.log`. |
| `npm run check:s3` | Exit0: lint, bundle, client generation/typecheck, doc-map and media schema lint. `/tmp/pa49-implementation5-openapi2.log`. Offline install used cached packages in writable `/tmp/pa49-npm-cache`; no package/lock change. |
| Exact hosted A2 s3 command | Exit1 against raw CRLF-preserved docs14: its line-anchored parser misses existing headings/checks. Source parser patterns at `protocol/ivr/validate.mjs:1038` and1081 do not strip CR. The same content in an explicitly LF-normalized temporary copy passes25 fixtures, drift0. `/tmp/pa49-implementation5-contract-3.log`, `/tmp/pa49-implementation5-ivr-lf.log`. This is not a raw-file gate pass and no frozen prefix/validator is edited to hide it. |
| Exact hosted A3 s3 / A4 s2 commands | Exit0: A3 fixtures23/23/drift0; A4 fixture cases113/113,471 nonfinite probes. `/tmp/pa49-implementation5-contract-4.log`, `-5.log`. A4 explicitly makes no production/procurement/cloud readiness claim. |
| Exact hosted A5 s1/s2 commands | Exit1, `A5_DETERMINISM_FAILURE determinism.probe two-probe`. Direct Node spawn reproduction reports `spawnSync ... EPERM` despite child stdout/version; validators reject any child error. `/tmp/pa49-implementation5-contract-6.log`, `-7.log`, `/tmp/pa49-implementation5-node-spawn.log`. No validator bypass. |
| Initial bare semantic commands | Invalid-argument A2/A3 and A5 determinism failures are retained in `-ivr.log`, `-security.log`, `-acceptance.log`; superseded only by the explicit correctly parameterized checks above. |
| Migration/consumer custody | Independent all21 raw migration pins match; V022 CRC32 verified alongside known V021 checksum. Activation parser/service/caller compare equal to HEAD modulo checkout EOLs. No DB-applied checksum/ACL observation claimed. |

Intermediate compile/test failures (missing imports/new fixture authoring errors/stale guard expectations/Mockito self-attach) were repaired within authorized paths, with logs retained under `/tmp/pa49-implementation5-*`. They are not disguised as successful execution. No external credentials/provider/provenance, deployment or independent real-data census was established.

## Handoff And Open Gates

1. Controller Windows-native owner: rerun final source compile, focused and full `-Pcontainer-smoke clean verify`, all151/1360 +57/856 XML identities with zero failures/errors/skips, packaged default/web smokes, exact dependency firewall and all A0–A5 gates from a clean runtime tree. WSL reports are not substitutes. Preserve raw historical-prefix custody; resolve checkout/CRLF validation environment without weakening closed oracles.
2. Database/Data Integrity/Security: execute M1 schema/legacy census/rollback/+4-only privilege amplification/450 graph/unchanged issuer and application-rollback-retaining-V022 proofs; later real-data census and NOT VALID cleanup remain explicitly owned and are not certified by synthetic source.
3. Entitlement/IAM/Test: execute M2 HTTP producer→activation, exact consent rejection/zero issuance, concurrency, per-stage atomicity, real commit acknowledgement loss/no-write recovery, capability revocation and physical-role witnesses. New source coverage is not actual transaction/ACL proof.
4. API/Entitlement/Product retain `PA49-CUSTOMER-DISCOVERY-01`; SRE/Platform retain monitoring/scale/retention/real credentials/deployment residuals. No added endpoint or business default.

No commit, stage, push, branch creation, PR, merge, approval, ready action, reviewer request/dispatch, external comment, issue mutation or code review occurred. No Control/accepted plan/fix/historical review artifact edit. Git's Windows gitdir is only read via explicit `--git-dir=/mnt/d/codex-call/.git/worktrees/codex-call30 --work-tree=...`; no Git metadata repair. The pre-existing `.codex` remains untouched.

## Closeout Validation — December 4, 2026

- Final `mvn -o -B -ntp -Pcontainer-smoke -DargLine=-javaagent:... clean verify` exits1 after **1360 tests, failures0/errors82/skips0**; all remaining errors are local Tomcat/socket/context-start failures. It does not reach full Failsafe/package acceptance. `/tmp/pa49-implementation5-final-verify.log`; duration4m57s. The earlier stale54-count failure is absent.
- After the final JDBC recovery/schema coverage edits, the closeout focused command recompiles all263 tests and passes **56/56, failures0/errors0/skips0** across the six new classes. `/tmp/pa49-implementation5-closeout-focused.log`. Earlier broader focused232/232 remains the separately executed architecture/parser result; no30-method PostgreSQL success is inferred.
- Offline `mvn -o -B -ntp -DskipTests package dependency:list -DincludeScope=runtime -DoutputFile=target/pa11-runtime-dependencies.txt` exits0, compiles all tests, creates the production executable JAR and resolves the runtime dependency inventory. **Tests were explicitly skipped for packaging**; this is not a replacement verify pass. `/tmp/pa49-implementation5-package.log`.
- Executed the exact checked-in production-JAR dependency-firewall Python: exit0, **116 adversarial probes**, exact dependency tuples/compiled-vs-packaged bytes,22 migrations including exactly one V022, no fixture/session verifier implementations or provisioning SQL in the product. `/tmp/pa49-implementation5-firewall.log`. Local generated JAR SHA256: `17191f10f9d29453ff0d2de65ce87532a492b6d08087b5af6bd8a335fb65bf7d`; this is a local artifact identifier, not a tested-SHA/runtime-tree or hosted attestation.
- Exact checked-in JAR smoke starts the default application successfully, then exits1 when opt-in web JVM cannot bind (`SocketException: Operation not permitted`). `/tmp/pa49-implementation5-smokes.log`; `backend/target/boot.log`, `backend/target/web-boot.log`. **Default smoke passes; web probes, including the added write probes, do not execute.** No claim that the complete smoke passed.
- Final CI-helper91 tests pass: `/tmp/pa49-implementation5-helper-closeout.log`. Final exact workflow source/CI/POM/historical arithmetic passes with PostgreSQL XML checks deliberately excluded: `/tmp/pa49-implementation5-inventory-closeout.log`. Final tracked `git diff --check` is clean.
- Scope check finds **101 authored dirty paths =81 tracked modifications +20 new source/test/migration paths**, all within102 authorized paths plus the two assigned reports; no staged files; pre-existing `.codex` excluded. `/tmp/pa49-implementation5-scope.log`. Three authorized existing paths need no edits: OperationsSubjectReadBoundaryTests, OperationsTrialPoliciesReadIT and OperationsTrialPolicyReadRoleLeastPrivilegeIT; their existing assertions are retained, with the latter two using the updated shared latest/legacy fixture. No unauthorized source path, Git repair or remote action.
- Final disposition remains **M1/M2 UNACCEPTED** for Controller Windows-native PostgreSQL/full-web/hosted validation. Missing real database evidence, raw-CRLF A2 gate and A5 child-process restrictions are not converted into passes. No production deployment/live acceptance.

## Preserved Earlier Cumulative Evidence

Earlier records are retained verbatim below as dated historical evidence; their previous stops and inventories do not override this continuation.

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

## Implementation Fix 2 — December 4, 2026

### Current Custody And Scope

Task `pa49-trial-policy-write-implementation-fix2-gpt-20261204-01` resumes the existing dirty implementation in `/mnt/c/Users/Administrator/.codex/worktrees/pa49-next-work-unit/codex-call` under the user's explicit implementation instruction and accepted plan fixes5–7. Input HEAD, resolved read-only with the Windows gitdir mapped through `/mnt/d`, is `0e90ea93ceb7bb521f5240e239a96695c821dd8a`; it is not a tested implementation SHA. No Git pointer/configuration/index repair occurs. Earlier report sections remain historical, including their absent-V022, path-stop and IAM-only-append conclusions; those are not the current implementation state.

The entry raw-byte inventory contains2,829 nonignored regular files at `/tmp/pa49-implementation-fix2/entry-hashes.json`. This task changes eleven implementation/test/provisioning paths and these two cumulative reports, with no new repository path. Accepted plan/fix/review/Control, OpenAPI, metadata, activation production contracts, V001–V021, and all other entry files remain unchanged. Existing dirty implementation is retained rather than reset or represented as clean.

The cumulative plan is directly measured here as149,612 raw LF-only bytes, zero CR, actual raw SHA256 `2981a2f689b224e1a005580da9436ba825c6ecbbc003e8fa8abce93082fcdf7e`; its LF-normalized hash is the same. Fixes5–7 also remain byte-identical to entry. These measurements describe this LF checkout only, not another checkout's raw CRLF custody, historical Git blobs, or an accepted/tested SHA. No historical fix6/7 label or digest is rewritten.

### Six Failure Corrections

| Observed failure / false premise | Implementation and regression assertion |
| --- | --- |
| Entitlement append capability incorrectly expected absent | `JooqTrialPolicyWriteRepository` removes the IAM append handoff. Owner DML, `audit.append_fact`, and `platform.outbox_append` retain `entitlement_metering_role` and the existing physical connection/PID/transaction/login witness, checked before and after appends. V004's existing platform/audit USAGE+EXECUTE is used; V022 adds no append privilege. IAM remains solely the initial/post-campaign-lock current-authority read; authority ordering, timeout, restoration and recovery code are preserved. |
| DELETE guard branch unreachable | V022 reenrolls the existing `trg_trial_policy_version_guard` as row-level `BEFORE UPDATE OR DELETE`, retaining the same invoker function and owner. Existing published-field immutability and draft/publication/revision rules remain. Schema tests assert event mask27, enabled binding and invoker/search-path/owner; privileged DELETE is rejected for canonical draft, published and four legacy shapes. Runtime DELETE42501 is checked separately. Failed transactional DDL must restore the predecessor trigger definition/event mask as well as function, constraints and ACLs. |
| Activation lifecycle queries nonexistent grant column | The existing lifecycle method reads `entitlement_grant.granted_units`; policy input/output remains `grantedSeconds`, and issuance/activation implementation and exact tuple checks are unchanged. |
| ACL restoration assumes incidental array order | Revoke/restore assertions compare canonical maps of grantor/grantee/privilege to grant-option Boolean, not `proacl::text`. Column ACL before/after assertions also use maps and require the complete predecessor map plus exactly four new entries. |
| Wrong grantor and provisioning process-status/topology interpretation | Revoke/restore targets entitlement EXECUTE as `audit_owner` / `platform_reliability_owner`, retaining IAM EXECUTE without fallback. Shared activation fixture captures and checks PA25 status/stdout/stderr before creating its existing random activation login and two legitimate temporary SET memberships. The role test consumes that pristine check rather than rerunning the exact graph against an intentionally augmented fixture. Exit3 is not a SQL count; expected7-logins/12-memberships/8-operations-SET semantics are not widened. |
| Incomplete exact ACL oracle | Schema upgrade requires no removed or unexpected column ACL entries and exactly four new non-grantable `entitlement_metering_owner`→`entitlement_metering_role` UPDATE entries. Both schema and role tests enumerate exactly eight total UPDATE tuples, including V006's four, across all grantors/grantees; table-wide UPDATE/DELETE/TRUNCATE stays absent. Schema probes also preserve canonical append ACLs across upgrade and forced rollback. |

Role IT positive controls assert both existing append capabilities and actual owner-issued grantors, but deny direct INSERT/UPDATE/DELETE/TRUNCATE on audit/Outbox tables. Audit-denial cases cover all four commands; Outbox-denial cases cover prior retirement/publication and standalone disable with audit observed under entitlement and unchanged policy/fact snapshots. The lifecycle witness method now observes a publication's DML/audit/Outbox on one witness with clean pool return and no IAM append. These are repaired test assertions, not executed PostgreSQL findings.

All six new unit identities and the schema8/lifecycle14/role8 IT identities are retained; historical method names mentioning IAM handoff or append denial are deliberately not renamed. The boundary unit's false requirement for an IAM append switch is replaced by entitlement-only append and IAM-authority-only source assertions.

V022 source now has Flyway-style CRC32 **533289699**, not the predecessor dirty draft's `-843914132`. The provisioner history row, schema IT, existing `CustomerEvidenceBoundaryTests` and existing `CustomerCatalogOfferReadPrivilegesIT` strict-inverse row are synchronized. All22 history source CRC32 pins independently match migration contents. V022 is3,248 actual raw LF-only bytes, SHA256 `f010637041abf605e86a3c7ce992fec38f80959b6e53226cccb6a18197791904`; LF-normalized SHA256 is identical. This is source custody/checksum, not a newly applied Flyway history observation. No deployed migration repair or historical checksum update is attempted.

### Validation Actually Performed

Local logs and copied XML are under `/tmp/pa49-implementation-fix2/`. Linux commands use `JAVA_HOME=/opt/jdk21` and `PATH=/opt/jdk21/bin:/opt/maven-3.9.9/bin:$PATH`, offline cached dependencies, and `-f backend/pom.xml` from repository root. No build/dependency/test configuration is changed for the environment.

| Check | Current result |
| --- | --- |
| Windows-native Maven, Docker and PowerShell launch probes | Each exit1 before starting a Windows process: WSL `UtilBindVsockAnyPort:309: socket failed 1`. `windows-maven.log`, `windows-docker.log`, `windows-powershell.log`. Requested Windows-native unit56 and PostgreSQL IT30 cannot run from this session; Windows host tool availability itself is unknown. |
| Linux Docker prerequisite | Exit1, permission denied at `/var/run/docker.sock`; `linux-docker.log`. No working PostgreSQL16 container is established. The three new ITs are **NOT RUN**, not skipped/pass or30/30. |
| First Linux focused unit attempt | All368 production and263 test sources compile.56 methods execute with1 stale-boundary failure and26 Mockito self-attach errors; `unit56.log`. This unsuccessful attempt is retained, not relabeled. |
| Second focused attempt, existing Mockito JAR as startup agent |56 execute, zero attachment errors; one overstrict new source assertion fails because the existing authority reader returns in IAM and repository code owns restoration. That assertion is corrected without changing authority code; `unit56-agent.log`. |
| Final six-class focused unit suite | **PASS56/56, failures0/errors0/skips0**, Linux-native, not Windows-native. `unit56-final.log`; copied six-suite XML and source-method reconciliation in `final-unit-reports/` / `final-unit-summary.json`. |
| Existing V022 checksum-consumer boundary suite | **PASS4/4, failures0/errors0/skips0**, `CustomerEvidenceBoundaryTests`; `checksum-consumer.log`. This subsequent build recompiles all263 test sources, including the final runtime-DELETE assertion. The PostgreSQL strict-inverse consumer is synchronized statically but unrun. |
| Existing offline CI helper | **PASS91**, `python3 -B -m unittest discover -s .github/scripts -p 'test_ci_validation.py'`; `ci-helper.log`. |
| Static inventory/ACL/source/hash checks | PASS: unit151/1360, IT57/856, new6/56 and8+14+8=30; production368/test263; unchanged450 distinct monitored ACL tuples/customer92; all22 source history pins; +4-only migration grant; no IAM append switch; predecessor/contract/plan preservation. `static-checks.log`, `hash-custody.log`. This is not effective database evidence. |

Final focused command: `mvn -o -B -ntp -f backend/pom.xml -DargLine=-javaagent:/root/.m2/repository/org/mockito/mockito-core/5.23.0/mockito-core-5.23.0.jar -Dtest=TrialPolicyWriteSemanticsTests,OperationsTrialPolicyCommandTests,TrialPolicyWriteRequestBinderTests,OperationsTrialPolicyWriteWebTests,OperationsTrialPolicyWriteConfigurationTests,OperationsTrialPolicyWriteBoundaryTests test`. The existing startup agent avoids unsupported dynamic self-attachment; no mock-maker substitution, test suppression or application instrumentation configuration is added.

The separate checksum-consumer command uses the same Maven/toolchain/agent options with `-Dtest=CustomerEvidenceBoundaryTests`. Scoped tracked `git diff --check` exits0; raw whitespace/hash checks also cover the untracked implementation files, which a tracked Git diff does not include. Final entry-to-exit custody covers exactly13 changed paths, no new/removed nonignored paths, and2,816 other entry files unchanged; evidence is `/tmp/pa49-implementation-fix2/final-scope.json`. Generated/ignored Maven outputs are not claimed as preserved acceptance artifacts.

**Pending runtime evidence:** Windows-native focused56; all three PostgreSQL IT classes/30 methods, fresh22/021→022/forced-failure migration probes and effective exact +4/eight-total/450/customer92/topology/grantor/rollback evidence; all authority/race/fault/commit-ack/recovery/pool probes; full151/1360 and57/856, packaging/OpenAPI/hosted and production gates. Historical observations, including the supplied six failures, are not fresh execution results or runtime closure.

### Stop Before Code Review

The six observed defects and dependent source assertions/checksum consumers are repaired at source level; unavailable PostgreSQL verification prevents M1/M2 success claims. Database/Security retain effective-ACL and real-data census ownership; runtime verification requires an environment with functioning Windows interop/Docker. No code review, reviewer/subagent dispatch, stage, commit, push, PR, merge, approval, ready, external or issue action occurs. Stop here without claiming acceptance, readiness, a clean tree or a tested implementation SHA.

## Implementation Fix 3 — 2026-12-04

Task `pa49-trial-policy-write-implementation-fix3-gpt-20261204-01` reconciles only the four latest-chain Surefire guards identified by current Control. Exact current resource/history22 pins are updated; historical PA25/resource prefixes, V001–V018 filtering, predecessor IVR pin-map aggregates and all tamper checks remain protected. Production source, contracts, migration/provisioner bytes, build configuration and Control are unchanged by this task.

Detailed delta, exact hashes, commands, environment limitations and final validation evidence are recorded in `docs/gateflow/pa49-operations-trial-policy-write-implementation-fix-3.md`. Fresh Linux results: affected guards32/32 and focused56/56 pass; full Surefire151/1360 executes with0 failures,82 socket/application-context environment errors and0 skips, so no full-suite pass is claimed. Windows full/focused/container-smoke commands cannot launch because WSL interop fails before Maven starts; PostgreSQL30 remains NOT RUN because Windows interop and Linux Docker access are unavailable. Earlier fix-2 results remain historical observations, not new Windows or PostgreSQL results. Stop before code review; no acceptance or runtime closure is claimed.
