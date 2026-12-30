# PA57 Draft PR #70 — PR review fix 1

## Authority and scope

- Author/task: fresh GPT/high, `pa57-pr70-fix1-gpt-20261230-195700`, work unit `PA57-ivr-direct-outbound-authorization-foundation`, gate `PR fix 1`, 2026-12-30 (Asia/Shanghai).
- Entry HEAD: `26573d4b6104a4effdce18375645e8f8e5f67841`. Read the latest PA57 Control intake, accepted plan §5.3/§8/§10, both PR reviews (`pr-70-review-20261230-194416.md` and `pr-70-review-20261230-195045.md`), and direct service/shared-inbound/repository/test evidence. Implement only accepted PA57-PR-B1 and PA57-PR-CI1.
- Evidence directory: `/tmp/pa57-pr70-fix1-evidence`. Its `entry-hashes.json` records 3,161 entry files; `entry-identities.json` records all 2,612 ordinary Java test identities. Private `.codex`, Git metadata, build output, installed dependencies and caches are excluded from that raw-byte census.
- Author changes are exactly four original closed-allowlist Java files plus this new artifact. Preexisting Controller edits to Control, the two untracked PR reviews and private `.codex` are not author changes. No plan, fix/history/review, Control, migration, OpenAPI, provisioning, POM/CI/inventory, docs/14, owner implementation/interface or dependency changes are authorized or made.

## Accepted corrections

### PA57-PR-B1 — terminal reject effects

`DefaultIvrDirectAuthorizationService.execute` now invokes `inbound.reject` only for `REJECT`, `REJECT_CALL_IN_PROGRESS` or `REJECT_SUSPENDED`, exactly matching shared inbound's terminal action set; the explicit `CONFIRMATION_NOT_ALLOWED` no-reject exception remains. Null-action success and non-terminal `GUIDE_PURCHASE` do not reject. No decision shape, reservation, task, role, lock, savepoint, freeze, recovery or replay mechanism changes.

Evidence stays inside existing identities:

- `mapsEveryNormalDirectRefusalWithoutReservation`: GUIDE_PURCHASE and CONFIRMATION_NOT_ALLOWED never call reject; other refusal cases positively verify reject, including all three terminal actions. Existing action/reason/caller-state, no-reservation and no-task assertions remain.
- `rollsBackExpectedReservationDenialBeforeFreezingRefusal`: returned NO_AVAILABLE_ENTITLEMENT still rolls back the reservation savepoint before freezing GUIDE_PURCHASE and never rejects; returned DATA_INTEGRITY retains REJECT and positively verifies reject. Existing ordered rollback/freeze assertions remain.
- `currentEligibilityRefusalsHaveNoReservation`: capture the entire current `ivr.call_record` before direct authorization, assert its initial ACTIVE status, and prove GUIDE_PURCHASE leaves the complete row identical and ACTIVE, including replay. Other eligible terminal refusals positively assert REJECTED and the exact end_reason. Existing no-reservation/no-authorization/no-task and callerless/confirmed protections remain.
- The direct service's one exact `NEW_MAIN` LF pin is updated to its new final hash in the already-allowed direct boundary test. None of the other nine new-production pins or 26 predecessor inverses is changed; this is not a historical/frozen-contract repin.

### PA57-PR-CI1 — portable raw hash, exact canonical pin

Inside the unchanged `pinsFrozenMigrationsOpenApiAndCredentialProvisioning` identity, each of the 26 entries still has exactly two frozen values. The raw worktree SHA256 must belong to that exact pair (frozen CRLF materialization or canonical LF); the LF-normalized SHA256 must equal the exact frozen canonical value. The entire FROZEN registry is unchanged.

The same method explicitly simulates Linux checkout bytes using canonical LF, asserts no CR, checks those bytes against the raw acceptance pair, then normalizes again and requires the exact canonical SHA256. The 24 migrations, OpenAPI and provisioning file are neither rewritten nor normalized in place.

Concrete Linux/Git proof: `python3 -B /tmp/pa57-pr70-fix1-evidence/canonical-proof.py` reads all 26 actual `git show HEAD:<path>` blobs using the read-only explicit Git directory. Each actual blob is CR-free, byte-identical to normalized local bytes, matches the exact frozen canonical hash and satisfies both repaired predicates. See `canonical-proof.log` and `canonical-proof.json`, which enumerate each path and raw/canonical hash; V005 canonical is `2f4cdef48fd5b1cec9b5f4479e99df3359073c94bf2c45cbc5b2cf8e87ba9310`, V012 canonical is `13e6ae056134cd48b2fa8d840119a3268efe8bfc178d4fee24e7e3feac46f828`.

An additional actual-Java proof executes `python3 -B /tmp/pa57-pr70-fix1-evidence/canonical-java-proof.py` (exit 0): materialize only the 26 canonical HEAD blobs under the external `canonical-git-checkout` fixture, then invoke the actual compiled, unchanged test identity through `CanonicalFrozenProof.java` with its archived Surefire classpath and that Linux fixture as the working directory. `canonical-java-proof.log` records the complete JVM command and successful test-method invocation. This is not merely a Python reimplementation, does not mutate protected worktree files, and adds no source test identity or gate-count credit.

## Final-byte validation

GREEN — completed local fix handoff. All required final-byte execution gates passed by 2026-12-31T00:47:10.866564+08:00. The evidence verifier and corrected ownership-aware scope audit passed in continuation `pa57-pr70-fix1c-gpt-20261231-005602`; scope reconciliation was observed at 2026-12-31T00:58:42.504248+08:00. No local validation blocker remains. This is not hosted-CI acceptance, PR approval or re-review.

Execution root is the worktree in the task; Maven commands run in `backend`. `run.sh` records each exact command, start/end timestamp, exit, fresh XML identities/hashes and all 49 final-source hashes before each phase. Selected native verifies also run the 184-class/1,588-test unit suite; aggregate counts below include that suite, not additional native identities.

| Evidence stem | Suites/tests | Failures/errors/skips | Exit | Log SHA256 |
| --- | --- | --- | --- | --- |
| `affected-unit` | 2/20 | 0/0/0 | 0 | `aeb606143adb6f85ab669950c0b8c988cab11e4a13ec40653de1719324d3a5b7` |
| `focused-final` | 40/275 | 0/0/0 | 0 | `618176c1cac135a13b310050ed33504cb7797e1984bb82b1922e0069e30fa559` |
| `native-direct` | 188/1628 | 0/0/0 | 0 | `90d0415c7fefe18d3957ae7c1ae752103b7683d030c4399b41a242cd7cd7a54d` |
| `native-adjacent` | 196/1768 | 0/0/0 | 0 | `5e7c121ee0aadecad2512b6ec5014f21bfe8797b3bd25ae1df075dc46f14df86` |
| `clean-unit` | 184/1588 | 0/0/0 | 0 | `5b3802d237bc8ef6dbff274e635a9625017cb168d3fb3ae92c3af1d51b62a725` |
| `clean-full` | 257/2612 | 0/0/0 | 0 | `d1f18601de03572d3e16f5e95da0da00f39304e03204571339c8aad8556b6fca` |

Exact archived execution windows (Asia/Shanghai, +08:00; all exits 0):

| Evidence stem | Start | End | Native-only contribution where applicable |
| --- | --- | --- | --- |
| `affected-unit` | 2026-12-30 20:47:35 | 2026-12-30 20:48:12 | — |
| `focused-final` | 2026-12-30 20:50:53 | 2026-12-30 20:52:39 | — |
| `native-direct` | 2026-12-30 20:52:40 | 2026-12-30 21:19:05 | 4 suites / 40 tests |
| `native-adjacent` | 2026-12-30 21:19:07 | 2026-12-30 22:03:07 | 12 suites / 180 tests |
| `clean-unit` | 2026-12-30 22:03:11 | 2026-12-30 22:12:05 | — |
| `clean-full` | 2026-12-30 22:12:12 | 2026-12-31 00:46:39 | 73 suites / 1,024 tests |
| `full-runtime-3` | 2026-12-31 00:46:44.335529 | 2026-12-31 00:46:49.669749 | inventory |
| `full-runtime-4` | 2026-12-31 00:46:49.670223 | 2026-12-31 00:47:02.969739 | default/two-web JAR smokes |
| `full-runtime-5` | 2026-12-31 00:47:02.970253 | 2026-12-31 00:47:10.866564 | packaged firewall |

Exact Maven commands (each invoked by `bash /tmp/pa57-pr70-fix1-evidence/run.sh <stem>`):

```bash
./mvnw -B -ntp -Dtest=IvrDirectAuthorizationServiceTests\,IvrDirectAuthorizationBoundaryTests test
./mvnw -B -ntp -Dtest=IvrDirectAuthorizationSemanticsTests\,IvrDirectAuthorizationServiceTests\,IvrDirectAuthorizationCodecTests\,JooqIvrDirectAuthorizationRepositoryTests\,IvrDirectAuthorizationWebTests\,IvrDirectAuthorizationConfigurationTests\,IvrDirectAuthorizationBoundaryTests\,IvrInboundResolveSemanticsTests\,IvrInboundResolveServiceTests\,IvrInboundDecisionCodecTests\,JooqIvrInboundResolveRepositoryTests\,IvrInboundResolveWebTests\,IvrInboundResolveConfigurationTests\,IvrInboundResolveBoundaryTests\,IvrActivationConfirmSemanticsTests\,IvrActivationConfirmServiceTests\,IvrActivationConfirmCodecTests\,JooqIvrActivationConfirmRepositoryTests\,IvrActivationConfirmWebTests\,IvrActivationConfirmConfigurationTests\,IvrActivationConfirmBoundaryTests\,IvrSubjectIdentityTests\,IvrCallUsageReservationTests\,IvrActivationConfirmationTests\,IvrActivationTrialTests\,OutboundCallTaskSemanticsTests\,CustomerOutboundCallTaskServiceTests\,JooqOutboundCallTaskRepositoryTests\,CustomerOutboundCallTasksWebTests\,CustomerOutboundCallTaskConfigurationTests\,CustomerOutboundCallTaskBoundaryTests\,CustomerCatalogOfferReadAclBoundaryTests\,CustomerOrderCreationBoundaryTests\,CustomerOrderReadBoundaryTests\,OperationsCatalogDraftBoundaryTests\,OperationsCatalogVersionBoundaryTests\,OperationsTrialPolicyWriteBoundaryTests\,EvidenceRoleIvrAssociationAclBoundaryTests\,ModuleBoundaryTests\,BootstrapDependencyBoundaryTests test
./mvnw -B -ntp -Pcontainer-smoke -Dit.test=IvrDirectAuthorizationIT\,IvrDirectAuthorizationConcurrencyIT\,IvrDirectAuthorizationRollbackIT\,IvrDirectAuthorizationRoleLeastPrivilegeIT verify
./mvnw -B -ntp -Pcontainer-smoke -Dit.test=IvrInboundResolveIT\,IvrInboundResolveConcurrencyIT\,IvrInboundResolveRollbackIT\,IvrCallerlessRejectedCallSchemaIT\,IvrActivationConfirmIT\,IvrActivationConfirmConcurrencyIT\,IvrActivationConfirmRollbackIT\,IvrActivationConfirmRoleLeastPrivilegeIT\,CustomerOutboundCallTasksIT\,CustomerOutboundCallTaskConcurrencyIT\,CustomerOutboundCallTaskCancellationIT\,PostgresContainerIT verify
./mvnw -B -ntp clean test
./mvnw -B -ntp -Pcontainer-smoke clean verify
```

Other exact commands:

```bash
python3 -B /tmp/pa57-pr70-fix1-evidence/canonical-proof.py
python3 -B /tmp/pa57-pr70-fix1-evidence/canonical-java-proof.py
python3 -B /tmp/pa57-run-contracts.py
python3 -B -m unittest discover -s .github/scripts -p test_ci_validation.py
CI_UNIT_STARTED_NS=$(< /tmp/pa57-pr70-fix1-evidence/clean-unit.started-ns) python3 -B .github/scripts/ci_validation.py unit-reports
CI_UNIT_STARTED_NS=$(< /tmp/pa57-pr70-fix1-evidence/clean-full.started-ns) python3 -B .github/scripts/ci_validation.py unit-reports
python3 -B /tmp/pa57-pr70-fix1-evidence/runtime.py
python3 -B /tmp/pa57-pr70-fix1-evidence/audit.py
```

`runtime.py` executes actual decoded full-runtime blocks 3/4/5 from the unchanged seven-block workflow, with exact bodies archived as `full-runtime-3.sh`, `full-runtime-4.sh`, `full-runtime-5.sh`. `contracts.log` contains the unchanged decoded fast-contracts commands in full, including toolchain checks, npm ci/check:s3, A2s3, A3s3, A4s2 and A5s1/s2 with --check-doc-links. The invocation `bash /tmp/pa57-pr70-fix1-evidence/gates.sh` executes the ordered sequence; it reuses the externally archived fix-2 final-gates command list with only its external evidence-directory argument substituted, not repository code or historical documentation.

| Additional evidence | Observed result | SHA256 |
| --- | --- | --- |
| `canonical-proof.log` | 26/26 canonical Git LF and raw/normalized pins; exit 0 | `31d9618e725fa9e07d208a6ca100655ea152d591a1768d561e5572f339941b0e` |
| `canonical-java-proof.log` | actual Java identity against 26 LF Git blobs; exit 0 | `b73892fac8cd938b4c099714771737396762bf92e87ea457831668b8625eb91c` |
| `contracts.log` | all decoded fast-contracts stages; exit 0 | `9cc54e99294c2a714ff72d81397daa5c87a7c3afc8b3a31d92b752a009db4898` |
| `helper.log` | 91 helper identities; exit 0 | `0aa7257ac8c67e6cf4cde22cfb0b52e66ad6452269585868de03950d2eaa2ade` |
| `clean-unit-reports.log` | fresh clean-unit report guard; exit 0 | `b16fb898d7ccda0430a9421c0b1692fdcbdbe6ae1690db154505db55181c133c` |
| `clean-full-unit-reports.log` | fresh clean-full unit report guard; exit 0 | `b16fb898d7ccda0430a9421c0b1692fdcbdbe6ae1690db154505db55181c133c` |
| `full-runtime-3.log` | source=CI=POM=XML and historical inventory; exit 0 | `ab669659789d6f5324af03d595996ca87eb476406be856a786270b519362551d` |
| `full-runtime-4.log` | default and two-web JAR smokes; exit 0 | `2a70fc4d2545da8268842d6a75ca5df82038deefbfa892008626f7f8dedba458` |
| `full-runtime-5.log` | packaged dependency/verifier firewall; exit 0 | `8f1115215c48da757884502940a28f599c0f4219ca2520e8dadc9b493213b7cb` |

All six fresh Maven report sets, their archived XML hashes/identities/counters and timestamps, individual log hashes and exits, 91 helper identities, canonical LF Python/actual-Java proofs, both clean report guards, contracts, and actual decoded runtime bodies 3/4/5 were independently checked again by `python3 -B /tmp/pa57-pr70-fix1-evidence/verify-evidence.py` (exit 0; `fix1c-verified-evidence.log`, completed 2026-12-31 00:57:47 +08:00). No Maven, helper, contracts, Java proof or runtime gate was rerun in this continuation; only existing evidence/hash verification and corrected scope auditing were executed.

### Reconciled ownership and final scope

The earlier `scope-before-report.log` / `blocked-scope.json` correctly observed five changed entry paths, but attributed Controller bookkeeping to the author. Controller has now explicitly confirmed ownership of the user-approved Validation tiering policy addition and the two pending-intake PR review artifacts. The original `entry-hashes.json`, `audit.py`, blocked trace and `finalize.log` are retained unchanged as historical evidence; the earlier `FINALIZATION_COMPLETE=False` is superseded by this completed handoff, not relabeled as a successful run.

The corrected `reconcile-scope.py` preserves the original audit's HEAD/index/diff, closed-allowlist, identity, frozen-registry, final-source-hash, report and formatting checks. It requires exactly the four author Java changes **and** the one specifically hash-pinned Controller Control change, then separately classifies exactly the two hash-pinned Controller review artifacts and this one new author fix artifact. It does not exempt arbitrary documentation paths or reset the entry baseline. It also verifies that all non-artifact entry-snapshot hashes and nanosecond mtimes remain unchanged throughout this continuation.

Strong attribution proof: removing only the contiguous `Validation tiering policy - subsequent work units` section from Control **in memory** reproduces the original entry raw SHA256 exactly: `bb8781e9319678430b88ac43fb120a3d09f714f11ea58b4640f5b5a02f5e9d12`. No Control bytes are rewritten. Current raw SHA256 is `816fead57fb2368383e4dff02830ff29f4e688d1e1048cace9e34c10e4cb2f7a`; LF-normalized SHA256 is `f37dde7ab9901b3a28a45d368ff102e2c3b997e2e9648b82a0f4e9c5fcd35abd`.

| Controller-owned path, excluded from author scope | Raw SHA256 | Unchanged filesystem mtime (+08:00) |
| --- | --- | --- |
| `docs/gateflow/project-execution-control.md` | `816fead57fb2368383e4dff02830ff29f4e688d1e1048cace9e34c10e4cb2f7a` | 2026-12-30 22:40:29.949839500 |
| `docs/reviews/pr-70-review-20261230-194416.md` | `bbdb7775e665989af03de706850ab0ff03af674f574e4d90475dd145f409cce4` | 2026-12-30 19:44:29.509383800 |
| `docs/reviews/pr-70-review-20261230-195045.md` | `6570218c2e86f238f2c69267b008c5b35860ba3e2c82935a35d0c9a0535203f3` | 2026-12-30 19:51:46.024032300 |

Result: 3,161 entry files, 3,156 byte-identical to entry, four author-edited Java files and one separately attributed Controller edit. New author scope is only this artifact; the other two untracked non-private paths are Controller reviews. HEAD remains `26573d4b6104a4effdce18375645e8f8e5f67841`, with no staged change. No source or test byte or mtime changed during this continuation. All 49 closed-candidate source hashes still equal every final validation phase's archived source hashes.

Preservation checks pass: all 96 PA57 identities and all 2,612 ordinary Java identities are unchanged; 450 production Java files / 477 main files, 318 test Java files, 184 unit classes / 1,588 methods, 73 native classes / 1,024 methods, 2,613 annotation lines and 73 POM native includes remain exact. Source/POM/CI/XML inventories agree. The 26 frozen migration/OpenAPI/provisioning files and their exact FROZEN registry and predecessor inverse anchors are unchanged; both canonical-LF proofs remain green. Option A/docs/14 remains untouched and LF. No plan/history/contracts/POM/CI/private `.codex` edit is made.

Reconciliation evidence (all paths below are in the external evidence directory):

| Evidence | SHA256 |
| --- | --- |
| `entry-hashes.json` | `08fbf96b681fd45991dfb1956e2aa0615f6aa9ba89b98d9b5cd093eaba5473f3` |
| `entry-identities.json` | `22b371757f639a6a3e6793a02caf50216f900fa679e4f1c4d8fe778f75017881` |
| `verify-evidence.py` | `05f89dd7b635cc0f955f786186f729e4a0c80d6d5322aab0279389bc3efe9532` |
| `fix1c-verified-evidence.log` | `d7959de11ce59e128674956c429644e861367d70b8e8922ab423db2bc9f2cb45` |
| `reconcile-scope.py` | `f79d8713c9380ee71298eca3aeb577277d36909c26216a62a78f5b36ed61e7e4` |
| `gates.log` | `3f77aa1d2f9c431c0c49f2f466214b4f2c28d813c85656a028115a820d1c4390` |
| `full-runtime-results.json` | `abeaaa05e05dc28aaac04df2a80dac0ccf9851bb1433123138804496e8c56130` |
| `backend/target/onecall-runtime-0.0.1-SNAPSHOT.jar` (worktree output, rehashed) | `f65f78d3fce583f44be907bdc9a192238e8b3745b81804483aeef590ab78386c` |

`fix1c-scope.log` and `fix1c-final-audit.json` record the corrected audit's exit 0 / GREEN and final artifact hash; `fix1c-entry-snapshot.json` preserves continuation-entry hashes and exact mtimes. The final audit is repeated after the artifact edit, without executing any validation gate. Their hashes and this artifact's own hash are recorded externally in `fix1c-final-evidence.sha256` to avoid self-reference. The original `final-evidence.sha256` (SHA256 `5d146e93cc7f4b175016b5075c259fe2fe3b696871353178b78ca245c2dfaebf`) remains the pre-reconciliation archive, not a claim about the updated artifact.

Earlier non-final compile evidence is retained in `pre-final-pin/`: the initial 20-test run exited 1 solely because it compiled the pre-update exact direct-service NEW_MAIN pin while the production service had changed. The one planned service pin was updated in the same allowed boundary file; the repeated final-byte 20-test run and later required runs supersede it. No unrelated production defect or broadened change followed.

Entrypoint scripts, commands and hashes are in the external evidence directory. Local successful gates are evidence for Controller validation, not independent acceptance of the PR review checkpoint.

### Attached continuation

Fresh GPT/high task `pa57-pr70-fix1b-gpt-20261230-204605` resumed the existing author changes on 2026-12-30 at gate `PR fix 1`. The predecessor session ended during adjacent-native validation; no validation process remained live. Its incomplete adjacent log and original gates log are preserved under `interrupted-run/`. This continuation reran the complete `gates.sh` sequence and canonical Java proof in one attached tool session, polled that session to successful exit, and made no further Java edits. The final tables above supersede the predecessor in-progress observation and its older log hashes. Finalization and scope/hash validation also run attached; no unmanaged background validation is used.

Fresh continuation `pa57-pr70-fix1c-gpt-20261231-005602` read the latest Control, this artifact, both predecessor last messages and the scope/evidence logs. It reconciles only the Controller-owned scope attribution, verifies preserved final-byte evidence, and updates only this repository artifact. Expensive validation is reused by exact source hashes; no Maven or production/test modification occurs. The prior scope-blocked disposition is resolved, with no remaining local validation blocker.

## Final source hashes

All four author-edited Java files use LF without BOM; raw SHA256 equals LF SHA256:

| Path | Final SHA256 |
| --- | --- |
| `backend/src/main/java/com/onecall/core/ivr/internal/directauthorization/DefaultIvrDirectAuthorizationService.java` | `981f8be994ee847d8c584f32ce86d545fcd51a38b5bda2fd966044a2fc306b3a` |
| `backend/src/test/java/com/onecall/core/ivr/internal/directauthorization/IvrDirectAuthorizationServiceTests.java` | `9651662fb3ba3f49afe03557d5ff242fd009dd8ddd64170abf05b5584394d9f5` |
| `backend/src/test/java/com/onecall/archtests/container/IvrDirectAuthorizationIT.java` | `23c3d0702cfde97dfa15e02552fdf1819fb28025c7f88b3b13bcad4efa30298a` |
| `backend/src/test/java/com/onecall/archtests/architecture/IvrDirectAuthorizationBoundaryTests.java` | `526e7ae89afb8d082588860928e2906ba4a528e0a8554be2e44ccfcbc8601461` |

Option A/docs/14 is untouched, locally LF, SHA256 `6502835602589ad70ba8594380e0af87d090674f3cda561caa69d3788980432b`. The final audit externally records this artifact's own hash to avoid a self-reference.

## Limits and handoff

Evidence here is local execution, not hosted CI, production/provider acceptance or independent re-review. The supplied exact-head hosted failure is intake evidence only; this author does not query, rerun or claim recovery of GitHub run `52741852669`. Production verifier/key/policy custody, noncooperating SQL and telephony/B-leg/settlement/media remain with their existing owners. No stage, commit, branch creation, push, PR mutation, merge, approval, mark-ready, reviewer request, external comment, branch deletion or re-review is performed. Completed green fix handoff returns to Controller at `PR fix 1`, with no remaining local validation blocker, for Controller freeze and separately authorized fresh A/B PR re-review.
