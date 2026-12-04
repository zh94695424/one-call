# PA49 Implementation Fix 3 — Latest-Chain Guard Reconciliation

- Task: `pa49-trial-policy-write-implementation-fix3-gpt-20261204-01`; date: 2026-12-04.
- Scope: only the four frozen-hash Surefire failures identified by current Control, plus this report and the cumulative implementation report. No production source, migration, provisioning script, API contract, build configuration or Control edit.
- Entry state already contains the PA49 implementation and earlier fixes. This report describes this task's delta, not the entire dirty worktree.

## Exact Current Expectations

| Guard | Bounded reconciliation | Historical protection retained |
| --- | --- | --- |
| `CustomerCatalogOfferReadAclBoundaryTests.migrationOnlyAddsOnePackagedResource` | Latest 393-entry production/resource manifest changes from `2783cac698c54dfbcb78f25af97f170400dbc67b4f4910e7c5a1f24f401ff39e` to independently recomputed `0cc7f1e3ca89f9328bc6686bf27945d9c442bd45c1466d96dd3a91843b8d616e`. | Exact 383-entry pre-PA49 inverse manifest remains `ba3799eb0437066e97e766f09ab213e097fae6e9b3df33b969b03bf220be651a`; V022/new-source exclusion and strict inverse source pins are unchanged. Exact current inventory remains V001–V022, 368 Java files and 25 resources. |
| `OperationsCatalogDraftBoundaryTests.preservesFrozenContractsEighteenMigrationsAndProvisioning` | Only the latest LF-normalized PA25 pin changes from `1cf0b8a492171930293aa39f25dd6e10911a03478fcba4ea485696dbfe36dd16` to history22 `e0588c5cf43457330bd5e6d891687e4c9378eeb2311c59f8013d5652df2abeee`. | Historical V018 PA25 hash `b5e4bbdea2830effbbd244f15f00d2f69a950e625cae1a4cf51559bb29eddcc9`, exact inverse OpenAPI pin and current migration proof are unchanged. |
| `OperationsCatalogVersionBoundaryTests.preservesFrozenInputsAndNoV019` | Same exact latest PA25 pin update. | Same historical PA25/OpenAPI pins and migration proof remain unchanged. Historical method identity is retained. |
| `OperationsIvrSessionReadBoundaryTests.frozenInputsEighteenMigrationsAndIndependentVerifierRemainExact` | Preserve the entire predecessor 30-path pin map and its aggregate `b3250258efe538835eda544a92fd77c3162c2ad94535506fead8c8b8d0a81e00` as an asserted chain layer before overriding only PA25 and V022 for current verification. Current V022 pin is `f010637041abf605e86a3c7ce992fec38f80959b6e53226cccb6a18197791904`; current aggregate is `ee17e71e458d1773354ff5d5c4af1052302ae17fd5d7609589ecb7e88d8589b9`. | All original historical maps, hashes and aggregates remain; specifically the 29-path `e15e332343d9126a5230f482a9116516bae34035eee2a4b0fb38b61d631d7498` layer and V001–V018 historical migration filter. LF/CRLF checkout proofs, per-file corruption, missing/extra/renamed migration, malformed/duplicate/omitted representation and independent-verifier tamper checks remain unchanged. |

The resource manifest and binary aggregate were independently recomputed before editing. This is an explicit latest-chain extension, not a blanket refresh of frozen hashes or a change to the bytes being protected. No test identity/count, historical filter or tamper assertion is removed or relaxed.

## Validation

Evidence directory: `/tmp/pa49-implementation-fix3/`.

- Windows-native full Surefire, focused56, and container-smoke selection were each attempted through `C:\Windows\System32\cmd.exe`; all launch attempts exit 1 before Maven starts with `WSL ... UtilBindVsockAnyPort:309: socket failed 1`. Logs: `windows-probes/full-surefire.log`, `windows-probes/focused56.log`, `windows-probes/container-smoke.log`. These are environment launch failures, not Windows test results.
- The container-smoke attempt selects `OperationsTrialPolicyDraftSchemaIT,OperationsTrialPolicyWriteLifecycleIT,OperationsTrialPolicyWriteRoleLeastPrivilegeIT` with `-Pcontainer-smoke ... verify`, so full Surefire would precede the selected PostgreSQL ITs. Windows Docker launch is blocked by the same error. Linux `docker info` exits 1 with permission denied at `/var/run/docker.sock`; no PostgreSQL IT is claimed as run or passed.
- Linux fallback uses `/opt/jdk21`, `/opt/maven-3.9.9`, offline cached dependencies and the existing Mockito 5.23.0 JAR as startup agent. No repository configuration or test suppression is added.
- Four affected guard classes: **PASS32/32, failures0/errors0/skips0**, `BUILD SUCCESS`, finished `2026-12-04T12:39:09+08:00`. `four-guards.log`, copied XML in `guard-reports/`, and `guard-summary.json`. All four formerly failing methods pass, including the IVR historical/tamper suite.
- Six-class focused56: **PASS56/56, failures0/errors0/skips0**, `BUILD SUCCESS`, finished `2026-12-04T12:40:46+08:00`. `focused56.log`, copied XML in `focused-reports/`, and `focused-summary.json`; exactly six suites/56 methods are reconciled from XML.
- Linux full Surefire: **151 suites / 1,360 tests / failures0 / errors82 / skips0**, Maven exit1 / `BUILD FAILURE`, finished `2026-12-04T12:44:42+08:00`, elapsed3:55. All four repaired classes pass again in this full run. The82 errors are in11 existing web/configuration suites: `CustomerBusinessNumbersWebTests`12, `CustomerCatalogOfferConfigurationTests`4, `CustomerCatalogOffersWebTests`14, `CustomerEvidenceConfigurationTests`4, `CustomerEvidenceWebTests`12, `CustomerMeWebTests`8, `CustomerSharesWebTests`10, `CustomerSubjectDetailConfigurationTests`2, `CustomerSubjectsWebTests`12, `CustomerWebConfigurationTests`3 and `MediaGatewayConfigurationTests`1. The log records embedded-server/loopback socket creation denied by `java.net.SocketException: Operation not permitted`, plus dependent application-context failures. No unrelated test or application code is changed to bypass that restriction. `full-surefire.log`, copied XML in `full-reports/`, and `full-summary.json` reconcile the exact151 executed suite names with all1,360 XML results. This is not a green full-suite result, nor a Windows result.
- Entry-to-exit custody: exactly five existing paths changed (the four test classes and cumulative report), one new fix-3 report, no removed non-generated paths, and 2,827 entry paths unchanged. All 407 protected production/API/provisioning/build/plan/Control paths match entry SHA-256 values; this includes every migration. `entry-hashes.json`, `final-scope.json`, `protected-custody.json`. All 32 test identities across the four classes are unchanged (`test-identity-custody.json`); task-only test diff is `task-only-tests.diff`. Generated Maven outputs are excluded from source custody.
- Scoped tracked `git diff --check` exits 0; the new report also passes a direct trailing-whitespace check. Git is accessed read-only with an explicit Linux `GIT_DIR` because the worktree's existing `.git` pointer is Windows-formatted; it is not repaired or modified.

Reproducible Linux Maven prefix from repository root:

```sh
export JAVA_HOME=/opt/jdk21
export PATH=/opt/jdk21/bin:/opt/maven-3.9.9/bin:$PATH
mvn -o -B -ntp -f backend/pom.xml \
  -DargLine=-javaagent:/root/.m2/repository/org/mockito/mockito-core/5.23.0/mockito-core-5.23.0.jar \
  -Dtest=CustomerCatalogOfferReadAclBoundaryTests,OperationsCatalogDraftBoundaryTests,OperationsCatalogVersionBoundaryTests,OperationsIvrSessionReadBoundaryTests test
```

For focused56, replace only `-Dtest` with `TrialPolicyWriteSemanticsTests,OperationsTrialPolicyCommandTests,TrialPolicyWriteRequestBinderTests,OperationsTrialPolicyWriteWebTests,OperationsTrialPolicyWriteConfigurationTests,OperationsTrialPolicyWriteBoundaryTests`. For full Surefire, omit `-Dtest` entirely. These flags do not alter tracked Maven or Mockito configuration.

## Stop Boundary

Stop before code review. No reviewer/subagent dispatch, stage, commit, branch creation, push, PR, merge, approval, ready or external action is performed. Windows-native reruns and PostgreSQL30 remain environment-blocked; Linux evidence must not be relabeled as Windows or effective database evidence. No M1/M2, acceptance, readiness or tested implementation SHA is claimed.
