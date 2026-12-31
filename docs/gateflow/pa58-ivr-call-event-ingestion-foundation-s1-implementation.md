# PA58 S1 implementation and evidence

## Identity and gate

- Provider: OpenAI GPT through Codex; final-validation continuation task `pa58-call-event-s1-impl4-gpt-20261231-01`; date 2026-12-31, Asia/Shanghai. This continuation preserves the preceding `pa58-call-event-s1-impl3-gpt-20261231-01` implementation and completes its bounded validation; no independent reviewer was dispatched here.
- Worktree: `/mnt/c/Users/Administrator/.codex/worktrees/pa58-next-work-unit/codex-call`.
- Branch: `codex/pa58-ivr-call-event-ingestion-foundation`; final-validation entry and unchanged HEAD `2abc3549ae1289d3c36d51cd3ba2f81f5b2eec7c`. The preceding author's entry was `6deb1a1da9f506bbf152f0e100b7a2d54be99f9b`; the intervening checkpoint is Control-only, not an implementation change.
- Binding accepted plan: `docs/gateflow/pa58-ivr-call-event-ingestion-foundation-plan.md`, LF SHA-256 `23d4e44ba5576a7e9f460d626cd51ed05e7d998d877ebb4c9f601a9655cd5029`; fix-1 SHA-256 `2537303de919dd9d62fec3e099eb77c9852c4c3439eaf23121fe891ddf6bf84e`.
- Final status: **implementation-complete, unaccepted, awaiting Controller validation and independent A/B code review**. All 55 implementation paths remain byte-identical to the inherited candidate. Bounded validation passes: 358 focused tests, 40 PA58 native tests, 176 adjacent native tests, the one-case native-only sentinel, 92 helper tests, and current-JAR route/firewall checks. No source repair was necessary in this continuation. This is not acceptance, a full-suite pass, hosted attestation, or production readiness; the single final clean full remains deferred until reviews/fixes settle.

The prior first-author Docker-socket blocker and second-author patch-tool blocker are historical, not current blockers. Control preserves both checkpoints. Docker Engine is accessible in this continuation. No dedicated patch function is exposed; the expressly authorized installed `apply_patch` executable is used for source/document patches, not direct file writes. The inherited `Record.set(int,Object)` compilation defect is repaired using `Record.fromArray`; focused test compilation and native execution exercise the repair. The earlier report's blocked-before-implementation status is superseded, not represented as successful historical execution.

## Exact scope and implementation

One S1 only: `POST /api/v1/ivr/calls/{callId}/events` for an existing committed parent. All **26 new + 29 edited = 55** accepted implementation paths are present; no seventeenth-path remainder remains. Of these, 13 are new production files, 6 edited production files, 13 new test files, 17 edited test files, and 6 edited CI/documentation files. This report is the separately authorized artifact, not a 56th implementation path.

- Trusted boundary: canonical method/path/query admission through both existing filters; authenticated bounded original body before binding; closed payload vocabulary; typed no-line-request proof bound to the verified request; private wrapper admission; exact frozen problems and redacted values. Default and web-only providers remain unavailable.
- Identity and transaction: original sequence and payload digest in immutable source, exact A0 fingerprint plus separately compared normalized occurrence time; global conflict before missing-parent response; caller lock, session/call locks and authenticated locked recheck before fresh-only D10 seal; structured named uniqueness/savepoint handling and proven commit-acknowledgement recovery only.
- Lifecycle: all eleven event types; forward-only owned legs; UNKNOWN freezes call fields/revision but allows valid leg progress; authoritative first terminal and task mapping; referenced reconciliation; backend-observed not-started expiry; fresh UNKNOWN expiry observation without heartbeat/replay maintenance or scheduler.
- Owner boundary: existing named interface and physical datasource, MANDATORY witnessed settlement, balance-before-reservation locks, positive settlement/remainder release, known-zero release, excess-duration reconciliation without losing accepted communication facts, restoration poisoning on failure. All event/owner Outbox writes precede audits; effects commit or roll back together.
- Guards: all 104 exact named tests match plan tables (eight unit classes × eight, four native classes × ten). Source inventories are 463 main Java + 27 resources = 490 production files; 331 test Java files; 192 unit classes/1652 methods; 77 native classes/1064 methods; 269 classes/2716 methods and 2717 annotation lines. Strict inverse reconstruction retains predecessor assertions. CI updates the complete provenance tuple, POM includes, packaged routes and both event-provider class-file firewalls.
- Documentation: `backend/README.md` and `docs/operations/ci-validation-layering.md` describe the unavailable production-provider boundary, current inventories, native sentinel and deferred final clean full.

No migration, OpenAPI, protocol/evaluator, dependency/version, new role/grant/pool/module edge, plan/fix, Control, review history or `.codex` change is made. No stage, commit, push, PR action, merge, approval, mark-ready, reviewer request, external comment or branch deletion occurs. The pre-existing untracked `.codex` remains excluded. Read-only Git uses the managed gitdir override; `.git` is not repaired.

## Candidate and environment identity

All hashes are SHA-256. The exact 55-path manifest format is UTF-8 sorted `path + " " + sha256(raw file bytes) + LF`; its hash is `79ca9b8f2983a1691af06787ee451c07ebd415419cdeaf578e9b3255106c741d`. Full disposition/hash rows appear below. The inherited `guarded-scope.log` records the preceding author's HEAD. The final verification below independently confirms current HEAD `2abc3549...`, empty staged diff, exactly 29 edited and 26 new implementation paths plus this report and pre-existing `.codex`, and no outside-scope change. Mixed inherited line endings are not normalized as unrelated edits; guards normalize only for their specified inverse comparisons.

- JDK: `/opt/jdk21`, Eclipse Temurin `21.0.13+9-LTS`; Maven wrapper `3.9.9`, revision `8e8579a9e76f7d015ee5ec7bfcdc97d260186937`.
- Docker Engine `29.1.3`, API `1.52`; actual image `postgres:16`, image ID and repository digest `sha256:3950ad7c3148ca2175ef1b6c36c9efbf78957ae8fbe8b3a5d7c35af50500382f`.
- Native log records PostgreSQL `16.16`, `SHOW server_version_num=160016`, full container IDs, TCP connections, and all 24 Flyway migrations/validation. For example the native run creates container `0ba7a40a91178e4320d48858d63616fd76459c3e12bf4b6cf7a73bc0321661a5`. Tests use the existing restricted four-role login and real PostgreSQL; no Docker assumptions/skips, H2, SQLite or mock database substitutes.
- Final production raw-content manifest (all 490 paths, same format): `cfcca480123bbce626a9425ef3c11628ef0b7948a4aec136edadde4ce3654377`. The 332-file test-tree manifest (331 Java files plus one resource) is `f823300ad3a0dcd1ee20a3bcedb0054208ecc00fbff49c27ebf6888af8677f52`.
- Final packaged JAR SHA-256 `0372fb5faa33f443b1fd25c4b27467e1e24b68f9b1dd8a063e83e6d8441d9af9`; all 1132 packaged class/resource entries match `target/classes` byte-for-byte. The sorted manifest using entry paths relative to `BOOT-INF/classes/` is `1d6b00fb0a74b57cf78fdd6b74031da8fc9793893673a8754a767642e2b59384`. The earlier JAR/source manifest values belong to the historical pre-guard candidate and are not final evidence.
- Frozen 26-file raw-byte manifest remains `67e102d5dd76e144a423891e66926a73bc2f1218e6017919680099b89a455450`. The exploratory LF-normalized manifest in `final-scope.log` is a different representation, **not** a changed contract or replacement for this raw-byte identity. All 26 raw hashes are retained below.

## Exact validation commands

Working directory is the repository root unless a subshell is shown. Maven commands use `export JAVA_HOME=/opt/jdk21 PATH=/opt/jdk21/bin:$PATH`. Logs reside in ignored `tmp/pa58-call-event-s1-impl3-gpt-20261231-01/`; timestamped final commands record `COMMAND_EXIT`. No command in this continuation runs `clean verify` or the final full unit/native acceptance suite.

```sh
python3 -B -m unittest discover -s .github/scripts -p 'test_ci_validation.py'
(cd backend && ./mvnw -B -ntp '-Dtest=IvrCallEvent*Tests,JooqIvrCallEventRepositoryTests,IvrCallUsageSettlementTests,IvrInboundResolveWebTests,IvrActivationConfirm*Tests,IvrDirectAuthorization*Tests,IvrCallUsageReservationTests,CustomerApiBoundaryTests,*BoundaryTests' test)
(cd backend && ./mvnw -B -ntp -Pcontainer-smoke '-Dtest=__PA58_NATIVE_ONLY__' -Dsurefire.failIfNoSpecifiedTests=false '-Dit.test=IvrCallEventRoleLeastPrivilegeIT#exactExistingFourRoleLoginPasses' verify)
(cd backend && ./mvnw -B -ntp -Pcontainer-smoke '-Dtest=__PA58_NATIVE_ONLY__' -Dsurefire.failIfNoSpecifiedTests=false '-Dit.test=IvrCallEventIT,IvrCallEventConcurrencyIT,IvrCallEventRollbackIT,IvrCallEventRoleLeastPrivilegeIT' verify)
(cd backend && ./mvnw -B -ntp -Pcontainer-smoke '-Dtest=__PA58_NATIVE_ONLY__' -Dsurefire.failIfNoSpecifiedTests=false '-Dit.test=IvrInboundResolveIT,IvrInboundResolveConcurrencyIT,IvrInboundResolveRollbackIT,IvrActivationConfirmIT,IvrActivationConfirmConcurrencyIT,IvrActivationConfirmRollbackIT,IvrActivationConfirmRoleLeastPrivilegeIT,IvrDirectAuthorizationIT,IvrDirectAuthorizationConcurrencyIT,IvrDirectAuthorizationRollbackIT,IvrDirectAuthorizationRoleLeastPrivilegeIT,CustomerOutboundCallTasksIT,CustomerOutboundCallTaskConcurrencyIT,CustomerOutboundCallTaskCancellationIT,IvrCallerlessRejectedCallSchemaIT,ProductionDatabaseIdentityProvisioningIT' verify)
git --git-dir=/mnt/d/codex-call/.git/worktrees/codex-call --work-tree="$PWD" diff --check
```

Final packaged-route and firewall validation executes the **exact complete decoded shell bodies** from the existing `full-runtime` workflow (zero-based indices 4 and 5), using the final JAR; these are not rewritten approximations. The decoder is `WorkflowContractTests.decoded_runs("full-runtime")` from `.github/scripts/test_ci_validation.py`; each selected body is passed to `subprocess.run(["bash", "-e", "-o", "pipefail", "-c", body], cwd="backend")` with the required JDK environment. This includes the firewall's `jar tf` and `./mvnw -B -ntp dependency:list -DincludeScope=runtime -DoutputFile=target/pa11-runtime-dependencies.txt`, not just its Python assertions. Route body SHA-256 `e6b19c8b614582211774de2d663cfea42f4af72f9d4be426ef9e87ef799c4a88`; firewall body SHA-256 `a028c3ce14ca3be8310a8418c9bb54245c37db4adc5564defe70e8127cd4c78d`. Both exit 0. Packaged default/web routes exercise ordinary and alternate error paths, canonical event-route denial/unavailability, all old routes and redaction. Firewall execution retains 116 legacy adversarial probes and adds unavailable-positive, alternate/fixture negatives and actual renamed-class/interface scans for both event ports. Source/CI/POM inventory checking deliberately stops before full XML assertions; focused reports are not passed off as the full 1652/1064 evidence.

The guarded sentinel proof reports **zero fresh Surefire XML/testcase executions** and exactly one fresh Failsafe testcase, `IvrCallEventRoleLeastPrivilegeIT#exactExistingFourRoleLoginPasses`, with no failures/errors/skips. Its final guarded XML is preserved in `guarded-xml/sentinel/`; only after this proof was the native-only route reused. Direct native validation finishes 40/40, no failures/errors/skips, exit 0. Final focused/adjacent XML identities, freshness and hashes are recorded below.

## Failed feedback retained, not counted as passes

- The inherited compile defect at settlement-test line 51 is corrected by `Record.fromArray`, not an unsupported indexed setter. The earlier blocker report/Control own that historical failed compile; no new successful historical exit is invented.
- `focused-initial.log`: 350 tests, 27 failures and 6 errors; subsequent correction covers inventory/guard enrollment and the settlement mock's connection-state witness. `focused-second.log`: 358 tests, 6 failures (stale inverse hashes and CI inventory assertion); regenerated strict inverses/current assertions require the fresh focused pass, not a weakened guard.
- `helpers.log` and `helpers-fixed.log`: each 92 tests with one failed exact decoded-body SHA assertion during intermediate CI edits. Updated exact hashes are checked by the final 92-test run; no hash check is removed.
- `native-route.log` and `native-route-diagnostic.log`: one native error. The real PostgreSQL reproduction reports `occurred_at` receiving a character-varying expression in the event INSERT; the authorized repository repair gives both timestamp parameters explicit `timestamptz` casts. This is a SQL binding defect, not a missing schema/ACL permission. The corrected sentinel and subsequent full PA58 native run pass without V025 or grant changes.
- Historical failed Maven logs show `BUILD FAILURE`; they lack a separately persisted original shell-exit marker and are not promoted into precise shell-status evidence. Successful fresh commands capture their exits explicitly. No failed output is deleted.
- A read-only package-identity verification first had a Python unmatched-parenthesis typo (no source/file mutation); the corrected verification exits 0 and validates the historical pre-guard JAR/class/resource match. The final candidate identity below supersedes that historical JAR.
- Final contract inspection added explicit revision predicates to reservation settlement/reconciliation and the already-locked claimed-task update; reservation observations now carry revision through the locked equality check. Applicable test fixtures/assertions and the strict inverse were refreshed without changing the method budget. Earlier `focused-final.log`, `native-all.log`, `packaged-routes.log`, `packaged-firewall.log` and `package-identity.log` successes describe pre-fix bytes only and are not reused as final guarded evidence. The pre-fix adjacent run `native-adjacent.log` was deliberately terminated (exit 143), not counted as passing; the complete guarded selection is rerun.
- The first guarded sentinel evidence-reader invocation failed to parse a nanosecond ISO timestamp; Maven itself had passed. The corrected reader trims fractional seconds to six digits, verifies unchanged Surefire name/mtime manifests and the single fresh Failsafe case, and exits 0 in `guarded-sentinel-proof.log`. This was bookkeeping failure, not a runtime test pass or test failure.
- A report-only `apply_patch` invocation rejected numeric unified-diff hunk headers before changing any file (exit 1). The sanctioned helper was rerun with its required plain hunk markers; no direct file-writing fallback was used.

## Final evidence

### Completion and evidence selection

Final verification completed on 2026-12-31 at 11:33:49 +08:00. Initial inspection found `focused-guarded.log` already complete and passing, while the original adjacent Maven process (PID 1180723, native JVM 1181694) was still executing. Therefore neither the focused run, the passing PA58 native run, the helper suite nor the sentinel was rerun. The original adjacent invocation was allowed to finish: **16 classes / 176 tests, failures/errors/skips 0/0/0, Maven exit 0**, from 10:29:25.156449781 to 11:32:52 +08:00. The guarded final-JAR check had no completed artifact; it was executed here from 11:02:14 to 11:02:55 +08:00 and both exact workflow bodies exited 0. No clean full was run.

The prior runner's console reader was absent although the native JVM remained active. Output capture was reattached without restarting or modifying the JVM, using `dd if=/proc/1180723/fd/1 bs=65536 status=none | tee /tmp/pa58-call-event-s1-impl4-gpt-20261231-01-adjacent-resumed.log`. The original prefix and resumed suffix are both retained. **Middle console output has a gap and is not represented as a complete contiguous transcript.** The resumed suffix contains the final 176-test summary, `BUILD SUCCESS`, the actual `COMMAND_EXIT=0`, and the unchanged before/after Surefire manifest. The complete fresh per-class XML, not an invented console reconstruction, supplies the exact 176 method identities. Controller owns assessment of this disclosed console-continuity limitation; no missing test execution or failing result is hidden by it.

Log names without an absolute prefix in the next table are under `tmp/pa58-call-event-s1-impl3-gpt-20261231-01/`. All test rows have zero failures, errors and skips. XML manifests are sorted `XML filename + space + sha256(raw XML bytes) + LF`.

| Validation / exact command reference | Final result | Log SHA-256 | XML identity / manifest SHA-256 |
| --- | --- | --- | --- |
| Focused Maven `test` selection in Exact validation commands; `focused-guarded.log` | 52 classes / 358 tests; exit 0; 10:13:19–10:16:37 +08:00 | `ea12b818c6aeb02503a537b8d20375eb22045bc35173cf4411a46256c62340d9` | `d62981466cb85732d706f5f93d52c8334f4aeeaa42ebc446aeaaf3c810ac628f` |
| Four-class PA58 native `verify` selection; `guarded-native.log` | 4 classes / 40 tests; exit 0; 10:18:29–10:29:25 +08:00 | `dd0c636c77e2b7d1da1378423850da4d58bb7d6af0cabd572ae0f389508385ab` | `c4d5a8102543879a0f9c02963e2f31169e72259e880ba3c70c84da6f51fd7d29` |
| Sixteen-class adjacent native `verify` selection; `guarded-adjacent.log` prefix | 16 classes / 176 tests; exit 0 recorded in resumed suffix | `67ade9e1925f2bfeb1eec7a9b7ca8664915cace6993ceb89d7de928d13de7016` | `3ec28f327e934b04219a1fedb8f46757f433a06fff9da9d3651be7c98309e563` |
| Same adjacent invocation; `/tmp/pa58-call-event-s1-impl4-gpt-20261231-01-adjacent-resumed.log` | Final summary and actual Maven exit 0; not a second run | `6464cabda21a8912fd4f73ec60993f189a1c66266d3aec813bfb9f8ef9a45ce2` | Same 16-class manifest above |
| Native-only sentinel `verify` command; `guarded-sentinel.log` | Exactly 1 native case; 0 fresh unit cases; exit 0 | `f15611ae6035241ea5cd3d25fc9273c4df1a5c4f8836027debcac4ed487a9dbb` | Single guarded sentinel XML: `1636d5109d0f2580e678e09de235ca55a566eb70ae27aa313674589f764b790c` |
| Sentinel freshness/identity reader; `guarded-sentinel-proof.log` | `SENTINEL_PROOF_EXIT=0` | `569a8c35df0b9e01019acb069ec073f1edc330c38f0a15d91bded80d02e2de10` | Confirms exactly the sentinel identity above |
| `python3 -B -m unittest discover -s .github/scripts -p 'test_ci_validation.py'`; `helpers-verified.log` | 92 tests; exit 0; relevant helper/CI/POM bytes unchanged | `491ffd2304ef085584b1b91cbc1b72b806cc4a8dca746ef264a8bdf019204f98` | Not a JUnit run |
| Exact final-JAR workflow bodies 4 and 5; `/tmp/pa58-call-event-s1-impl4-gpt-20261231-01-packaged.log` | Both shell bodies exit 0; `PACKAGED_EXIT=0`; 1132 packaged entries match compiled bytes | `8fcb8cbc962e4e7c9108fa00d42c93d2664d0302a2c4b862c83b5dd4c25638c9` | JAR SHA-256 `0372fb5faa33f443b1fd25c4b27467e1e24b68f9b1dd8a063e83e6d8441d9af9` |

All **104 exact planned new class/method identities** are present in the passing runs. Sorted newline-terminated `fully.qualified.Class#method` set hashes are: focused `5b90af11c4f93feb91ad92005e785eb2bff4c3adfb83c2b1c706bb2bab325fa8`; PA58 native `b523935805f0bd9b4fc90a4d69c1df6322731cc7c60f706ac2a8474e34bc84a9`; adjacent native `01468f63dfa5bfd8f9993259ec8e5715f1312dc5debcc8012d723e97fb554273`. The exact focused filter independently resolves to the same 52 executed classes. Native before/after Surefire filename/mtime manifest remains `fdde590c00dd25bc759ff45d4c146440b1e1140d8d74a133b380da8cb9a4ec33`; neither native invocation produced fresh unit XML.

### Exact verification and preserved XML

The read-only verification command was `python3 -u -B /tmp/pa58-call-event-s1-impl4-gpt-20261231-01-verify.py`, run from the repository root. Script SHA-256: `1f1d5a2d1e4e7d30e1a1d33ce7debbc57706fd749abde9ae7bc6d59cc7e4213d`. Its complete output, including all **72 individual XML filenames, original nanosecond mtimes and raw SHA-256s**, is `/tmp/pa58-call-event-s1-impl4-gpt-20261231-01-evidence.log`, SHA-256 `3221a253fe50a4de780824b79bf5de1d92cb34bb5a24e408a0cd6bd9074b967f`, ending `EVIDENCE_EXIT=0`. It checks each XML's class and exact source method set, zero failures/errors/skips, JDK 21.0.13, original mtime within its invocation interval, all planned identities, source/CI/POM/plan hashes, final JAR contents, exact Git scope and empty staging. This log predates this report-only final edit and correctly records the inherited report hash `40fcce8b112263fd57893b0081c7a5f2984e6f3b87ecc70d4994de9ffb74ea83`, not the final report hash.

The 52 Surefire and 20 Failsafe XML files are preserved byte-identically under the existing `guarded-xml/surefire/` and `guarded-xml/failsafe/` directories; the separate guarded sentinel remains under `guarded-xml/sentinel/`. On this mounted filesystem, `cp -p` copies round mtimes down to whole seconds. The copy verifier establishes that exact relationship for all 72 files, rather than pretending nanosecond metadata is identical. Its log `/tmp/pa58-call-event-s1-impl4-gpt-20261231-01-xml-copy.log` has SHA-256 `1d4e517709a769af60f425782f7ea9998a5df62e57a00cca5657f1988fe60f1e` and `COPY_CHECK_EXIT=0`; the maximum rounding difference is 964,468,400 ns. Freshness evidence uses the original XML mtimes recorded by the main verifier, and all raw XML hashes remain identical.

Bookkeeping failures in this continuation are not runtime failures or passes: the first read-only whole-tree audit encountered Git-quoted non-ASCII filenames and exited 1; NUL-delimited `git ls-files -z` corrected the reader. Three exploratory XML-copy checks rejected exact/sub-millisecond mtime equality; inspection established the actual whole-second copy behavior and the explicit byte-equality/floor-to-second check passed. No test, implementation file, clock or XML content was changed to address these reader assumptions.

### Final candidate binding and gate

- Exact 55-path candidate SHA-256 remains `79ca9b8f2983a1691af06787ee451c07ebd415419cdeaf578e9b3255106c741d`, matching every disposition/hash row below and the accepted plan's exact allowlist. No implementation path was changed by this continuation.
- The broader sorted raw-content manifest of all tracked files plus the 26 new implementation files, excluding only this report, covers 3195 paths and is `3bec660302a5bb15fafc148cd0351a07b5c79e94f3776bbefffc1d71072c65a9`. The 3140 protected tracked paths outside the implementation/report have unchanged manifest `793500121d780eb2c8ff720fa0bcd8bb2b69f6c63cf1f6f4481f3ff6a7a2cee1`. Control remains SHA-256 `b964ef8c4ec1f735052f9db1dee14b044a84660d5afba41ec09f87086e69d227`.
- HEAD is unchanged `2abc3549ae1289d3c36d51cd3ba2f81f5b2eec7c`; its base Git tree is `5101d917162de67882f8cf712c680756273556c7`. These are base-commit identities, not a claim that uncommitted new files are in that Git tree. Staging is empty; the exact uncommitted scope remains 29 edits + 26 new implementation paths + this report, with pre-existing `.codex` excluded. `git diff --check` passes.
- All 26 frozen per-file raw hashes below remain exact. The existing registry-order frozen manifest remains `67e102d5dd76e144a423891e66926a73bc2f1218e6017919680099b89a455450`; the verifier's alphabetically sorted representation of those same rows is `f66c0d6a3aea3f108f023a1c81828d8959461adef259483c39c152295d57add3`, not a changed contract. Final runtime dependency-list SHA-256 is `6d70932bc90e62d8fbd7163d4e94c0c6e89db0ed1123f6ab9711c2fd803628fd`.
- Only this authorized report is edited here. Its final raw SHA-256 is computed after the report-only edit and returned externally in the completion message, avoiding a self-referential hash. Post-edit checks revalidate the same source/protected manifests, HEAD, exact scope and empty staging; report-only bookkeeping does not invalidate the runtime results.
- **No implementation-validation blocker remains.** The disclosed console gap and backup timestamp rounding have direct, bounded evidence as described above. Controller validation and fresh independent A/B code review are the next gate. The single final `(cd backend && ./mvnw -B -ntp -Pcontainer-smoke clean verify)` and its complete 192/1652 + 77/1064 XML/contract/JAR/hosted evidence remain deferred until reviews and fixes settle. No full-suite, hosted-green, independent-review, production-readiness or acceptance claim is made.

## Residual owners and next entry

- Controller: validate the exact 55-path candidate and this separate report, then dispatch independent A/B code review. Do not treat author checks as independent review.
- Controller/Platform: after review/fixes settle, run the single final clean full on final candidate bytes: `export CI_UNIT_STARTED_NS="$(date +%s%N)"` then `(cd backend && ./mvnw -B -ntp -Pcontainer-smoke clean verify)`, plus the accepted final evidence commands and later exact-head hosted CI. No final-full or hosted-green claim is made here. Any production/test/CI/POM/helper change invalidates its affected evidence.
- IVR/Security/Provider (Q15/Q26): production trusted verifier, ingress/no-line attestation custody, D10 key custody and provider latency/readiness remain absent by design; unavailable-only packaged providers are not production acceptance.
- Metering/Operations (Q28): scheduler/polling/retry/deadline policy remains a later unit; this code only seeds allowed event-driven observations.
- Telephony/Media/Platform: live calls, B-leg local recovery, recording/media/evidence, LINE/CLOUD acceptance and load/capacity remain unproved and outside S1.
- IVR/Metering/Database: cooperative locks do not constrain noncooperating SQL writers; retain established operational ownership. No genuine frozen-schema/ACL blocker has been found in passing PA58 native cases.

## Exact 55-path disposition and raw hashes

```text
EDIT .github/scripts/ci_validation.py 827ae8ad882fa791c5f6b0356df4b527bb2e7422fb801919039dcad008f00ebe
EDIT .github/scripts/test_ci_validation.py 18dc2edf052f57ae844512d1802cb5ff327ab02c1110ff688441aec8ee2cc72a
EDIT .github/workflows/ci.yml 82e3eb883dac1fd283c2ccb065d66beb1650035074cc9c89a0a53a92981ccc3a
EDIT backend/README.md ad376514314110fbd392319350ecd41854ef18808efa67e5182c2d2ed7ac3c24
EDIT backend/pom.xml 09bef5a357d5bfe2dfb3282cc93ce2b16c3c715e7cfc842041cfafbe6e1bca21
EDIT backend/src/main/java/com/onecall/core/customer_iam/internal/web/CustomerBoundaryFilter.java 62bdc8a3d1ae4caeca401436fdecc5827bc43f7ad2fefadc8ef85fe5d62f6da6
NEW backend/src/main/java/com/onecall/core/entitlement_metering/internal/ivrreservation/DefaultIvrCallUsageSettlement.java 664077205ab6a8df2ed89f76f982bae181013137088bbb261977edd8bc56701c
EDIT backend/src/main/java/com/onecall/core/entitlement_metering/internal/ivrreservation/IvrCallUsageReservationConfiguration.java 327e5233b9200da5414d5ad0b0df1b4060344d002c3b27fc2725a5c2d1f46d04
NEW backend/src/main/java/com/onecall/core/entitlement_metering/ivrreservation/IvrCallUsageSettlement.java de46158037d234fd38833977e0772a50f9ff6413f466fd83c300ae6dde9a9cdf
NEW backend/src/main/java/com/onecall/core/ivr/internal/callevent/DefaultIvrCallEventService.java 732a96123702174f5dfbf9b1f505e7f6bbae043c72eb721e7367a4f883078d92
NEW backend/src/main/java/com/onecall/core/ivr/internal/callevent/IvrCallEventCodec.java f93ddcbab3fba5df45ec8f5370aeada47f0143eeb1de2eb13681b0b181dc1a97
NEW backend/src/main/java/com/onecall/core/ivr/internal/callevent/IvrCallEventConfiguration.java 53a99e2695c52154d1cca543fde4fc02a4da207274d43c4ab9f09fd2fc1134da
NEW backend/src/main/java/com/onecall/core/ivr/internal/callevent/IvrCallEventProviders.java 4619d6bff1b61f8f3330b32085b6ed62dd79a0b5a5707209e8f4ecdd9909dce8
NEW backend/src/main/java/com/onecall/core/ivr/internal/callevent/IvrCallEventRepository.java 866d44f4e411915816ecae30afd46828065b09ce85a0cdea70a9693907b81297
NEW backend/src/main/java/com/onecall/core/ivr/internal/callevent/IvrCallEventSemantics.java fd44ce3c1543ccca2af2f36b7905b5b38f388e5938142d20e4601e664ab46d08
NEW backend/src/main/java/com/onecall/core/ivr/internal/callevent/IvrCallEventService.java 5f3e2c3c42c861c1a4b99652ee7a6dff10014a0c6f014d4281f091daefb804f1
NEW backend/src/main/java/com/onecall/core/ivr/internal/callevent/IvrCallEventUnavailableProviders.java e3d57663abebaf055cf691b0e8009b33b4f0250f1d830b9010d230b678a1ae14
NEW backend/src/main/java/com/onecall/core/ivr/internal/callevent/JooqIvrCallEventRepository.java 58f8903e527b84896267f34ab1f48f45b6da9a10541efb2bce41fb473c602027
EDIT backend/src/main/java/com/onecall/core/ivr/internal/inboundresolve/IvrInboundResolveException.java 03356a667272858fbf743caee7aedafe57b53ce8b67ff282a65e217064db88cb
EDIT backend/src/main/java/com/onecall/core/ivr/internal/web/IvrBoundaryFilter.java c85fd1cfb73895c4f3f5a24eef018a23b1611a3ad911e30b1904760b7f97f3a3
NEW backend/src/main/java/com/onecall/core/ivr/internal/web/IvrCallEventController.java 88f06ecb6cfb2515827a3a1491209d2d87ce41e9e3f16b635678d6cb9f40664d
NEW backend/src/main/java/com/onecall/core/ivr/internal/web/IvrCallEventJsonBinder.java 50ea26fa60032018add89420806606af2faa62378a8e6e8903df648995664265
EDIT backend/src/main/java/com/onecall/core/ivr/internal/web/IvrProblemWriter.java 09e6ea9fa4cd478ad7a84c1bd90528cd84a6d8398d17f15778f0f5431eb7c840
EDIT backend/src/main/java/com/onecall/core/ivr/internal/web/IvrWebConfiguration.java 826c88b9673443612e5537bb92d65b1f478374d1a7b3cd5206a1bec04c33b1f1
EDIT backend/src/test/java/com/onecall/archtests/IvrActivationConfirmConfigurationTests.java d6d60548f46477e2650c57041aa7ccfacbb394a967f6cd29e754c4b99815c8a1
EDIT backend/src/test/java/com/onecall/archtests/IvrActivationConfirmWebTests.java b339f7c990b62705fb1018790c0355afad768cede63e6ee2058f130b55e90b6b
NEW backend/src/test/java/com/onecall/archtests/IvrCallEventConfigurationTests.java 959f65b152b8d1c1e795e52eb8c7e27de695f14e1b120d5842142904d19c6b1e
NEW backend/src/test/java/com/onecall/archtests/IvrCallEventWebTests.java 05307e86049a1e7bff32dffe66c1928c767e7c7e3992840ca15f207f5482486a
EDIT backend/src/test/java/com/onecall/archtests/IvrDirectAuthorizationConfigurationTests.java 333b7ef7a37baf439e437245565b771b051e55bd3b45187c3b724e17c5d65ef5
EDIT backend/src/test/java/com/onecall/archtests/IvrDirectAuthorizationWebTests.java 1a252c943617f645161b8ee95d7e7d9b7450a62515599a7accda441444165bce
EDIT backend/src/test/java/com/onecall/archtests/IvrInboundResolveWebTests.java b618dcd42f01384e4633b97cdcdbc9706a1bc8187b347a0ac5fd6a75cb35c0b6
EDIT backend/src/test/java/com/onecall/archtests/architecture/CustomerCatalogOfferReadAclBoundaryTests.java e8b1186ce827e84d585fd90a4e8f9ed377a142b86e7e3e02b5522e7c7e2abc44
EDIT backend/src/test/java/com/onecall/archtests/architecture/CustomerOrderCreationBoundaryTests.java 52975de741d87be8df02732ce74c6d272b6a250f8cbb41b39d119d7058a132b5
EDIT backend/src/test/java/com/onecall/archtests/architecture/CustomerOrderReadBoundaryTests.java b7e80de09e8e939bd7f56027c656203a7bbaf7f9749c3b2ef77f55bd3ccf7274
EDIT backend/src/test/java/com/onecall/archtests/architecture/CustomerOutboundCallTaskBoundaryTests.java d4c2af989fcb9365faf3997b8c3cb715218fdab6164023efdb1878df80d31545
EDIT backend/src/test/java/com/onecall/archtests/architecture/EvidenceRoleIvrAssociationAclBoundaryTests.java a5e7eb3725dbed590cd3f1ad7c045a9240db530550af1ccf4e062863f8f5be98
EDIT backend/src/test/java/com/onecall/archtests/architecture/IvrActivationConfirmBoundaryTests.java fe6e0ef9f95c5db4c27d7e87b30be0429b40d400b1e542abf3fbab9c93eb40e6
NEW backend/src/test/java/com/onecall/archtests/architecture/IvrCallEventBoundaryTests.java 43e76c4878aefcdc037e6ad73f403a4d8cf72569318959d036ece1429ff2ce0f
EDIT backend/src/test/java/com/onecall/archtests/architecture/IvrDirectAuthorizationBoundaryTests.java 37c2dd455f23708c0aeceb27a61723985649f8f0779db1a7defcd30eb10cc804
EDIT backend/src/test/java/com/onecall/archtests/architecture/IvrInboundResolveBoundaryTests.java 8d413f0512e09dd65e03604dbaec6b6c060721377053c9d24d93bd8e56ff5768
EDIT backend/src/test/java/com/onecall/archtests/architecture/OperationsCatalogDraftBoundaryTests.java 8452bad3d89411e7817f304ca5924545cebf024aa70b3bec43b925625a530303
EDIT backend/src/test/java/com/onecall/archtests/architecture/OperationsCatalogVersionBoundaryTests.java 9b9583ad52f976579e122866c60f2b9b27c01c0db60a6a5da09f98110d18bc28
EDIT backend/src/test/java/com/onecall/archtests/architecture/OperationsTrialPolicyWriteBoundaryTests.java 9b47afd1f31da5a2c0955ae2820a9f2b5646cfbc89bbd4d4d8a8cb9377c4794d
NEW backend/src/test/java/com/onecall/archtests/container/IvrCallEventConcurrencyIT.java 6d847c679bdcaa049e58f134e8dbe12bc04a51b237fe5c7c5e4ef330c8f762b1
NEW backend/src/test/java/com/onecall/archtests/container/IvrCallEventFixture.java 2f066441e79426d483d77c2aa8f9e801d3b13f99aafe55c181b55f9fb117720f
NEW backend/src/test/java/com/onecall/archtests/container/IvrCallEventIT.java 662e7d8f0ad0d86850a4bf8ea20157ddca4c50f4815df73f416b753f07a73255
NEW backend/src/test/java/com/onecall/archtests/container/IvrCallEventRoleLeastPrivilegeIT.java fe1f056bab340a902b8a1f0edde6eb99d88598fe8c42250b969969cf761b66c1
NEW backend/src/test/java/com/onecall/archtests/container/IvrCallEventRollbackIT.java c06467bad5d897728909daea5689a6a9f524734a1a3de4b69e9ada1a898a713c
NEW backend/src/test/java/com/onecall/core/entitlement_metering/internal/ivrreservation/IvrCallUsageSettlementTests.java 3a5877610f34fad38c827cf0b5798d9a132f7afbc0371eee7ebb79b4d011dc5f
NEW backend/src/test/java/com/onecall/core/ivr/internal/callevent/IvrCallEventCodecTests.java a4e8d266e7e3e39690c67f52568bfc26a22c74d795bea05e0fd05dd0c05032cf
NEW backend/src/test/java/com/onecall/core/ivr/internal/callevent/IvrCallEventSemanticsTests.java 51a72656fced85cb5bb31624437c2384d746240e3d222546c10beb6adc40551d
NEW backend/src/test/java/com/onecall/core/ivr/internal/callevent/IvrCallEventServiceTests.java e535ea621770104a37fc77c63fe6d4d0ef77da323c5c66481fd14d55befcffc0
NEW backend/src/test/java/com/onecall/core/ivr/internal/callevent/JooqIvrCallEventRepositoryTests.java 36c4599e6b6127653d5478e54c3487992cf45f2d14bda8525173f4c8aca9f5be
EDIT backend/src/test/java/com/onecall/core/ivr/internal/directauthorization/IvrDirectAuthorizationSemanticsTests.java b877cf81d0e8871072891e7654fa89500a0dfd450b4d59fefbbe766ce5ecd0b2
EDIT docs/operations/ci-validation-layering.md 94a27511d3ce0c70a4cf863de0f4e68b76c3b793704beda92c18900e08818364
```

## Frozen contract hashes

These entry hashes also remain final because none of these paths was changed. They are byte hashes, not evidence of executing migrations.

```text
api/openapi/onecall-v1.openapi.yaml d89f14bad0f98b73835d47562c38a19a175a2c7aeb61bfaf9b2bd73a3b1194a1
protocol/ivr/v1/ivr-protocol-v1.json 6373337d6b60035bfa5b0feafa9173cc6232e169f3431ca5227833494ab8b8ab
backend/src/main/resources/db/migration/V001__platform_schemas_roles_idempotency_outbox_audit.sql 96e72bdacb32610dd03975e3e4fd6b828579b574a375e4241482f19c96b4e1c6
backend/src/main/resources/db/migration/V002__identity_organization_and_employee.sql 4cf2b66d5ad7870272102c90868a0d9ecbcf9e620ec1bd7ea26dec9541f66505
backend/src/main/resources/db/migration/V003__subject_number_and_claim.sql 4148f4acdeb9e56b57fe2d5d0a4fde616087f87bf16a836569edddbb0c8ae1d7
backend/src/main/resources/db/migration/V004__catalog_order_and_payment.sql 8d03b32814baf9a9a812e89d3f56f666a5fb025fc518ab92d454fdcf6f5ea030
backend/src/main/resources/db/migration/V005__ivr_task_session_call.sql 6feb3cbc87014fc83362e6faa33cc8d4107348c31540bf382df320657dc8d065
backend/src/main/resources/db/migration/V006__trial_entitlement_issuance_reservation_usage.sql 7a30ab8a97ad4062918a58dbcfcab97580fdca5752b939dd56c484c425a0a09d
backend/src/main/resources/db/migration/V007__activation_and_consent.sql bf3fc710b76eb7b95b317458089f1f796f9aa42fde50444762db54152a350d81
backend/src/main/resources/db/migration/V008__evidence_media.sql 32aab5baf90ca09774241f5b9a4dd819e03352c5fbeb7e62d53cde8c3292ddde
backend/src/main/resources/db/migration/V009__sharing.sql 3226255afdf44a2dcc06b55d8059511b6cec5795a38083471f310c1c89bcd1b1
backend/src/main/resources/db/migration/V010__sharing_role_least_privilege.sql d48c624d5f5c6d9ec47f0152a61fc48355f1025ac7b8b84cf9343170bfa94559
backend/src/main/resources/db/migration/V011__sharing_public_read_least_privilege.sql ba7d485dce97d6cfd81a9f1c5a2e384b68a82fe865d73af7ee9edc92defde48e
backend/src/main/resources/db/migration/V012__sharing_admission_least_privilege.sql ff5e65fe808c8c98b1a71a5abadaab513516206e173fc6a7dada5f599fde39c6
backend/src/main/resources/db/migration/V013__evidence_media_reader_role.sql 1143f4a5a87b6727edc1878cb86b3eadb034d485add81e3a33558150f0a5db8e
backend/src/main/resources/db/migration/V014__database_runtime_acl_rbac_hardening.sql bc9f9240f25820a78510aa6512009053bd066689abd13fdcd9fe101de941aea8
backend/src/main/resources/db/migration/V015__customer_business_number_read_privileges.sql c069ea5393138d208c885b3fff852882412d3e9fd418ad0626ffff90717544fc
backend/src/main/resources/db/migration/V016__customer_subject_detail_read_privileges.sql a9913a9fad57fdba5a07b8be20cee5e4c81c4d113120d1c19851c276145eea5c
backend/src/main/resources/db/migration/V017__customer_evidence_read_privileges.sql 74f0b860c6da0d2ebc4d03b9baa94010f2ece5c1e4a1a4512a34ffe64044dcc3
backend/src/main/resources/db/migration/V018__evidence_role_ivr_association_read_privileges.sql ea2911ea92fa4b3d043f7fe63777d8cf35fb0733202784952886ac7978a4b37c
backend/src/main/resources/db/migration/V019__customer_catalog_offer_read_privileges.sql 0f0638de0c29609c4c6f0c5df969d971ea6e40cb09d46b94c174654bdf22c695
backend/src/main/resources/db/migration/V020__customer_order_read_privileges.sql 29db840942112da312c888130c7bc385c562404c96fe236aa44cbfd14194d7cb
backend/src/main/resources/db/migration/V021__audit_access_event.sql 83461bb7355f0df2949a09111aa46cda48ef7664abe20a39a90b1d52b55ad87e
backend/src/main/resources/db/migration/V022__operations_trial_policy_drafts.sql 4527bc224f567de0df6383d84962a8a74736613195cb78a48229586fe2996c63
backend/src/main/resources/db/migration/V023__outbound_task_cancel_identity.sql c45d734d665870ebf436f37cffb43c85bee602323f4bd0a23e23eed6c1292092
backend/src/main/resources/db/migration/V024__ivr_callerless_rejected_call.sql c79d0281e9d99e4c32d2621276d7109aa22f68b10eb87dcf9af0e4895f90fcd5
```
