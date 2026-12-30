# PA57 S1 code-review fix 2 — genuine named-unique recovery verification

## Authority and disposition

- Task: `pa57-code-review-fix2-gpt-20261230-132616`; GPT/high; 2026-12-30, Asia/Shanghai; work unit `PA57-ivr-direct-outbound-authorization-foundation`.
- Read the latest PA57 Control, accepted plan and both plan fixes, imported reviews `code-review-20261230-034502.md` and `code-review-20261230-120355.md`, stopped fix-1 artifact, failed native evidence, and the production/test transaction path.
- **Important causal correction:** the inherited failed test did not reach a genuine decision/source 23505. Its hidden primary exception was PostgreSQL permission denial for schema `public` in the test trigger. The existing MANDATORY production repository does successfully recover both genuine named constraints after correcting that probe. A production boundary change is therefore not justified by the direct evidence.
- Final design: preserve production bytes and correct only the native probe and its Spring-managed repository wiring. Controller must re-adjudicate PA57-CR-C3's stated cause against these results; this author does not edit Control or claim that an unproven production defect was repaired.
- Final local validation status: all required focused, native, clean unit/full, helper/contracts, decoded runtime/JAR/firewall and exact-scope gates passed on final source bytes. Controller adjudication and independent re-review remain pending; this is not gate or production acceptance.
- Exactly two existing allowlisted test paths plus this new artifact are intended outputs. No production, migration/schema, OpenAPI, provisioning, owner, POM/CI, historical plan/fix/report/review, Control or `.codex` change remains. No stage, commit, push, PR/review mutation, approval, ready action, external comment, branch deletion or re-review dispatch occurs.

## Independent diagnosis

The fix-1 `native-final.log:4200` shows `balanceContentionAndNamedUniqueRacesNeverDoubleReserve` failing through `JooqIvrInboundResolveRepository.connection:95`, `verify:98`, `restore:104` and `DefaultIvrDirectAuthorizationService.execute:169`. That is the finally-path exception, not proof of the original SQLState or constraint.

The existing trigger called `nextval('public.pa57_race')` under `ivr_role`. V001 revokes all schema-public privileges from PUBLIC. Granting USAGE/SELECT on the sequence does not grant USAGE on its schema. Consequently the trigger's IF expression failed before its duplicate INSERT. The service correctly did not classify that permission error as a retryable named 23505; the aborted PostgreSQL transaction then caused the role-restoration path to return safe 503.

This was established experimentally, not inferred only from source:

1. `diagnostic-proxied`: restore the original repository bytes and execute the native method through a Spring-managed repository. The old probe still produces the inherited masked 503.
2. `focused-recovery`: remove the repository's MANDATORY annotation and rerun the same method. All 56 selected unit methods pass, but the native method still fails identically. Annotation removal alone is not a repair.
3. `diagnostic-unmasked`: temporary catch/rethrow tracing before `inbound.restore` exposes `org.postgresql.util.PSQLException: ERROR: permission denied for schema public`, at the IF in `public.pa57_race()`. The trace is in `diagnostic-unmasked.log:236` and `:332`. Temporary diagnostics are subsequently removed, not shipped.
4. `diagnostic-proxied-corrected`: restore the original MANDATORY repository; place the test sequence in the already-authorized `ivr` schema; capture the actual JDBC exceptions. The native method passes both named constraints with two reservations attempted/one committed result and the real primary-key negative with one attempt/full rollback. Selected result: 6 unit methods plus 1 native method, zero failures/errors/skips, exit 0. Expected diagnostic stacks include `TransactionInterceptor`, `invokeWithinTransaction` and `JdkDynamicAopProxy`, confirming the actual advice was exercised rather than bypassed.

Resolved Spring 7.0.10 bytecode explains the result: the participating advice can mark the shared connection holder rollback-only, but `JdbcTransactionObjectSupport.rollbackToSavepoint` performs the JDBC rollback and calls `ConnectionHolder.resetRollbackOnly`. The existing service then releases the savepoint, restores its role and lets `DecisionRace` escape the outer write template, which rolls back the complete first attempt. This evidence is retained in `transaction-advice-javap.txt`, `transaction-manager-javap.txt` and `savepoint-javap.txt`; no transaction-manager setting is changed.

Thus the smallest evidence-supported production change is **none**. The service savepoint/retry ownership, strict structured constraint classifier, whole-attempt rollback, one-retry limit, read-only commit reconciliation and all explicit repository/witness guards remain byte-identical to entry. The original repository SHA256 is `ebd1d78e3f1b30782d6442ca11fef3a27690cbe60c956bf2071c4b3ae777764e`; service SHA256 is `4abbcf4c3be4d8f1170ec359e6a45f149edec6f04cc4d6c9443b0333a5e460ad`.

## Bounded changes

| Path | Change |
| --- | --- |
| `backend/src/test/java/com/onecall/archtests/container/IvrDirectAuthorizationFixture.java` | Lazily register/get the real direct repository in the existing transaction-enabled Spring context instead of manually bypassing its bean advice. Registration occurs in `customized`, covering both ordinary startup and existing organization-specific startup through `activation.start`. Reuse the unchanged real owner beans, DataSource, DSL and transaction templates. |
| `backend/src/test/java/com/onecall/archtests/container/IvrDirectAuthorizationConcurrencyIT.java` | Move only the transient race sequence to `ivr`; retain `public` schema denial explicitly. Keep the real-table recursive trigger and capture jOOQ's actual JDBC exceptions. Require exactly one genuine structured 23505 with the scenario's real constraint name, rather than inferring it from a safe-503 wrapper or classifier-only probe. Preserve two owner attempts/one committed reservation, balance mutation, decision, Outbox and audit for both named positives; primary-key failure remains one attempt/full rollback. |

The temporary annotation removal, no-annotation unit assertion, current-production hash repin and exception tracing are all reverted. No original assertion or one of the 96 frozen method identities is removed, renamed, moved, disabled or parameterized. The twelve strengthened fix-1 test sources remain preserved.

## Validation and provenance

Private evidence directory: `/tmp/pa57-fix2-evidence/`. Maven runs execute from `backend` with `JAVA_HOME=/opt/jdk21`. `run.sh` records the exact expanded command, start/end, exit, 49-path source hashes and only XML newer than the invocation start. Per-run XML archives retain exact `class#method` identities and report SHA256 values. Diagnostics are not final-byte acceptance evidence.

| Diagnostic | Exit | Actual result |
| --- | ---: | --- |
| `focused-direct` | 1 | Experimental annotation removal; 7 unit classes/56 methods, only the unupdated current-production hash pin failed. |
| `diagnostic-proxied` | 1 | Original MANDATORY repository, invalid old probe; 14 unit methods pass, one native error/masked 503. |
| `focused-recovery` | 1 | Annotation removed, old probe; 56 unit methods pass, one native error/masked 503. |
| `diagnostic-unmasked` | 1 | Annotation removed plus temporary trace; 6 unit methods pass, one native error; primary cause is schema-public permission denial. |
| `diagnostic-proxied-corrected` | 0 | Original MANDATORY repository plus corrected genuine probe and temporary trace; 6 unit + 1 native methods pass. |

The first diagnostic hash-pin failure is not concealed or treated as a behavioral defect. The pin is restored to its entry value because the final production bytes are restored. Likewise, no predecessor/inverse hash, expected count or historical assertion is repinned.

Final focused recovery command (temporary diagnostics removed):

```sh
./mvnw -B -ntp -Dtest=IvrDirectAuthorizationSemanticsTests,IvrDirectAuthorizationServiceTests,IvrDirectAuthorizationCodecTests,JooqIvrDirectAuthorizationRepositoryTests,IvrDirectAuthorizationWebTests,IvrDirectAuthorizationConfigurationTests,IvrDirectAuthorizationBoundaryTests -Pcontainer-smoke '-Dit.test=IvrDirectAuthorizationConcurrencyIT#balanceContentionAndNamedUniqueRacesNeverDoubleReserve+ownerAccountAndOrganizationRevocationSerializeWithAuthorization,IvrDirectAuthorizationIT#currentEligibilityRefusalsHaveNoReservation' verify
```

The first broad attempt exposed an incomplete fixture initialization change: registering the bean only in `start` missed two existing methods that directly call `activation.start` for organization-specific setup. Its 40-class focused selection passed (275 methods); its direct run passed all 1,588 unit methods but reported one native failure and one native error from the missing bean. Those logs/XML/source snapshots are preserved under `pre-lazy-registration/`, not counted as final acceptance. Moving registration to `customized` covers both startup paths without changing those methods or production. The final focused command includes both affected methods as well as the real named-race matrix.

The final 40-class focused selection, four direct native classes, twelve adjacent native classes, helper, clean unit/full, report checks and decoded runtime/JAR/firewall blocks are scripted in `final-gates.sh`; exact expanded Maven commands are retained in each log's `COMMAND=` line. The wrapper started only after the final three-method native recovery/startup selection succeeded. Source bytes were unchanged throughout these final runs. No earlier failed or diagnostic run is counted as final-byte acceptance evidence.

`contracts.py` executes the current workflow's actual fast-contracts bodies, not hand-reduced substitutes. `runtime.py` extracts and executes actual decoded full-runtime blocks 3/4/5. `audit.py` compares the entry manifest, protected-file hashes, original 96 identities, source/POM/full XML identities, current inventories, 26 inverse anchors and final source hashes. All passed; details follow.

### Final commands and results

Commands run from the repository root unless noted; Maven runs from `backend`, with JDK 21.0.13 and Maven 3.9.9. PostgreSQL is real Docker `postgres:16`, observed server version **16.16**, not H2 or mocks. Node 22.23.4, npm 10.9.9 and Docker 29.1.3 are recorded in `toolchain.log`. The final clean/full invocation completed at `2026-12-30T18:24:01+08:00`; decoded blocks completed at `18:24:39+08:00`.

| Evidence / exact command locator | Exit | Fresh result |
| --- | ---: | --- |
| `focused-recovery-final.log`; exact Maven command above | 0 | 7 unit classes/56 methods + 2 native classes/3 methods = 59; both genuine named positives, PK negative and both alternate startup paths pass. |
| `bash /tmp/pa57-fix2-evidence/final-gates.sh`, phase `focused-final` | 0 | Exact 40-class `-Dtest` selector in script/log; 275 methods. |
| Same script, `native-direct`: `./mvnw -B -ntp -Pcontainer-smoke -Dit.test=IvrDirectAuthorizationIT,IvrDirectAuthorizationConcurrencyIT,IvrDirectAuthorizationRollbackIT,IvrDirectAuthorizationRoleLeastPrivilegeIT verify` | 0 | 184/1,588 unit + 4/40 direct native = 188/1,628. |
| Same script, `native-adjacent`: `./mvnw -B -ntp -Pcontainer-smoke -Dit.test=IvrInboundResolveIT,IvrInboundResolveConcurrencyIT,IvrInboundResolveRollbackIT,IvrCallerlessRejectedCallSchemaIT,IvrActivationConfirmIT,IvrActivationConfirmConcurrencyIT,IvrActivationConfirmRollbackIT,IvrActivationConfirmRoleLeastPrivilegeIT,CustomerOutboundCallTasksIT,CustomerOutboundCallTaskConcurrencyIT,CustomerOutboundCallTaskCancellationIT,PostgresContainerIT verify` | 0 | 184/1,588 unit + 12/180 adjacent native = 196/1,768. |
| `python3 -B -m unittest discover -s .github/scripts -p test_ci_validation.py` | 0 | 91 helper tests. |
| `python3 -B /tmp/pa57-fix2-evidence/contracts.py` | 0 | Actual fast-contracts npm/client, A2/A3/A4/A5 validation commands pass; exact bodies/commands and each exit are in `contracts-final-bytes.log`. Specification validation does not claim runtime/production acceptance. |
| `./mvnw -B -ntp clean test` (from `backend`) | 0 | 184 classes/1,588 methods. |
| `CI_UNIT_STARTED_NS=$(< /tmp/pa57-fix2-evidence/clean-unit.started-ns) python3 -B .github/scripts/ci_validation.py unit-reports` | 0 | Fresh 184/1,588, zero failures/errors/skips. |
| `./mvnw -B -ntp -Pcontainer-smoke clean verify` (from `backend`) | 0 | 184/1,588 unit + 73/1,024 native = 257/2,612; 2h37m, no failures/errors/skips. |
| `CI_UNIT_STARTED_NS=$(< /tmp/pa57-fix2-evidence/clean-full.started-ns) python3 -B .github/scripts/ci_validation.py unit-reports` | 0 | Fresh clean/full unit reports pass. |
| `python3 -B /tmp/pa57-fix2-evidence/runtime.py` | 0 | Actual decoded full-runtime blocks 3, 4, 5 each exit 0: source=CI=POM=XML/current and historical identities, packaged default/web JAR smokes and verifier/dependency/class-file firewall. |
| `python3 -B /tmp/pa57-fix2-evidence/audit.py` | 0 | Exact scope, final-source hashes, all 96 frozen identities, complete current XML/source equality and counts pass; final rerun follows artifact completion. |

Every Maven row above has zero failures, errors and skips. The final direct matrix includes genuine decision/source retries (two owner attempts, one committed result), reservation-owner and structured reservation-unique negatives, unrelated/PK and technical failures, commit uncertainty and role-restoration fail-closed paths. Existing same-connection/four-role, savepoint-ordering, security and lock witnesses pass unchanged in intent. The production classifier remains strict: actual `PSQLException` server metadata plus exact constraint names, not a SQLState-only string or masked safe-503 exception.

### Hash provenance

SHA256 values below identify fresh XML manifests (which include each original report hash and exact method identities):

| Manifest under `/tmp/pa57-fix2-evidence/` | SHA256 |
| --- | --- |
| `focused-recovery-final-xml.json` | `1545d3da3629c005fa9087ca94d1a66842cb9ba900f0fcee75d53817b5322179` |
| `focused-final-xml.json` | `8ba913fab5945b4223b6d11ad9743239efe2357b001f744db1423da718a0c172` |
| `native-direct-xml.json` | `61deea628866aa9257c75cf086f6268af98da975936ac5e424f04dc2982f1542` |
| `native-adjacent-xml.json` | `63b501e86f0b4385e0cbb4da325085f0b0e501afbc860f64699f936ac80d68d4` |
| `clean-unit-xml.json` | `3dfb3b2fb4819f17c88d77fba82a21d1971eed5cfca46ba1e01a88c01fdbe82b` |
| `clean-full-xml.json` | `f54febf1909e2636042d29f135d9f9df7df5ee97d9e6cf67511f99b1d2046c8a` |

Execution/probe provenance:

| File | SHA256 |
| --- | --- |
| `final-gates.sh` | `3619b3f1daa9cb1ec3cfb34c9eabfde0340a5f8c8652fc53b068c4f10fdd6077` |
| `run.sh` | `f18c9fcf74103c3dd2d07f90af3e773a0d4ddcade66cf978863858a438a55abc` |
| `contracts.py` | `3ea4fea9795ca004eaa3a07585cd29e9a838d8fda2003ae8bf289a8ef5ff509b` |
| `runtime.py` | `e47724f9e7dcb824566989d98d5f45395215236d08756c4822d15c87119256bb` |
| `audit.py` | `c6562fddc2f90d7d0159b1a9972c7fd486ac709758f102a73660670ee8aace48` |
| `contracts-final-bytes.log` | `db60dd340d859f6ec2bdafcdd4c4f4b01b1a9bbf405a854bbdb22105d5fbdc2f` |
| `helper.log` | `57e00d1273a214eb655283bce7600a691697b5f68a02cbf86a1bb40494b5ad5f` |
| `diagnostic-unmasked.log` | `f68fd3de248278c9d87be28f678513ee7bb489ba1c21fe9d7c3b0059085f5e0a` |
| `diagnostic-proxied-corrected.log` | `6a6e63f58b34eb6e81bc6ad09e44d62d5c061a66fa5368db606d5116382cebab` |
| `savepoint-javap.txt` | `9b15d1745c0139fbff553a6c4bc2b13900ccf4f3422070082449bca23b541fdf` |

Decoded runtime block body hashes are `0f314e881c2cff5385712fbe0b3ccf99fca6f4484e66b21dd815a7511f60aa16` (3), `eb60ff63d29b2f2a045c8ce417ce0450389dc18a495493b2b96a954d34285e1c` (4), and `1830a0824d6d29dfd8b58bdb3e09749e7b08af1538bf66a752ad834f53add293` (5). Their log hashes are respectively `c54301df6a6746eb35d2b0952626c4a1596436cbd5a84af41391f5269b171a9b`, `049ac01dfe708a3ab7baf95e506919c83cbcaaa0cfe3c1ee621c74ad2e9c2719`, and `2910633aeafae06fbeaf53bc87ebf6003f2f8c1e2ac93e969ccf3ed3b1ea67b6`.

Final changed-source SHA256: fixture `9d42f0d4f306c4c214eed27791ed07ef79dd2cd3bfbea72531ea3a3d906b0c45`; concurrency test `f227ba3dd306f34ab59a52a3a9a4770d4eef9a0689194b4b038c4d1d4ca87d1d`. All six final Maven invocations have 49-path source snapshots; `final-audit.json` verifies every snapshot against final bytes and records all 49 candidate hashes plus this artifact. Its self-hash is intentionally external, in `final-evidence.sha256`, avoiding a recursive artifact hash.

### Exact scope and frozen inventory

- Compared 2,819 entry-manifest paths: exactly the two test files above changed, none missing; exactly this artifact added. Compared 3,104 protected historical paths: all unchanged. All 96 frozen PA57 identities match exactly; no test-count, assertion-removal, disable or rename workaround.
- Final inventory: 450 main Java / 477 main files; 318 test Java; 184 unit classes/1,588 methods; 73 native classes/1,024 methods; 257 executed classes/2,612 distinct source=XML identities; 2,613 annotation lines; 73 POM includes. Decoded CI block independently proves source=CI=POM=XML and historical censuses. Fresh `consumer-census.txt` records broad consumer searches; no inventory consumer was edited.
- Original candidate remains 49 paths with 26 predecessor/inverse anchors. The current tracked diff is those inherited 26 paths plus the inherited Controller edit; no new Control edit is authored here. `git --git-dir=/mnt/d/codex-call/.git/worktrees/codex-call71 --work-tree="$PWD" diff --check` exits 0. Git emits existing LF-to-CRLF configuration warnings; no checkout or line-ending conversion is performed.
- Option A preserved: `docs/14-production-data-model-and-flyway-schema-spec.md` remains LF-only, unchanged at SHA256 `6502835602589ad70ba8594380e0af87d090674f3cda561caa69d3788980432b`. Both changed tests and this artifact are LF/no-BOM with exactly one terminal LF. No protected migrations, owner code, provisioning, dependency/POM/CI bytes or historical documents changed.
- `final-evidence.sha256` externally records final report, evidence scripts/logs/manifests and candidate hashes after artifact completion. No stale unaffected runtime evidence is substituted for any fresh required gate.

## Limits and residual owners

The accepted C3 causal statement requires Controller reconciliation: the direct evidence establishes a bad probe, not an unreachable production retry. Control and imported review history remain untouched. This is not permission to weaken the production failure classifier or to grant `ivr_role` access to `public`.

Local PostgreSQL, Maven, contract and JAR checks are not hosted CI or production acceptance. The production verifier remains unavailable-only. Existing provider/key/policy custody, telephony/B-leg execution, settlement/media, noncooperating SQL and hosted final-head acceptance residuals retain their accepted owners. Controller owns candidate freeze and fresh A=`ds` / B=`mimo26flash` re-review; this author does not dispatch it.
