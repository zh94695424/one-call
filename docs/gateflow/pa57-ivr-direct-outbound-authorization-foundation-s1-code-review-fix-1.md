# PA57 S1 code-review fix 1 — continuation evidence

## Authority and status

- Task: `pa57-code-review-fix1b-gpt-20261230-124547`; continuation of `pa57-code-review-fix1-gpt-20261230-121616`; GPT/high; 2026-12-30, Asia/Shanghai.
- Authority: latest PA57 entry in `project-execution-control.md`, accepted plan §§8.1–8.2, both accepted plan fixes, implementation report, and imported reviews `code-review-20261230-034502.md` and `code-review-20261230-120355.md`.
- Prior handoff: `/mnt/c/Users/Administrator/AppData/Local/Temp/sub-agents-pa57-review-fix1-20261230-121616/last.md`. Its partial changes were preserved and inspected, not restarted.
- **Status: BLOCKED / stopped at the required production-path retry test. Neither finding is claimed closed; there is no final-byte green gate.**
- Output boundary: the twelve already-modified PA57 test sources and this one new artifact. No production, migration, contract, CI, POM, helper, historical plan/report/review, Control, or private `.codex` edit is authorized or intended.
- No staging, commit, push, branch operation, PR/review mutation, approval, hosted dispatch, or re-review dispatch occurs. Controller owns candidate freeze and fresh A=`ds` / B=`mimo26flash` re-review.

## Findings and preserved fixes

### PA57-CR-C1 — provider closure

The existing `rejectsMissingAmbiguousThrowingAndUnavailableProviders` identity now exercises missing, ambiguous, bean-construction failure, operation failure, explicitly unavailable, and available positive-control cases for ApprovedInputs, NumberIndex, and both DecisionCipher operations. Its private helper invokes the real direct configuration factory with the qualified transaction graph and checks the selected collaborator; it does not replace the production uniqueness selector with a test implementation.

Verifier/service missing, ambiguity, throwing and unavailable cases run through the IVR boundary and controller. Positive fallback collaborators are instrumented to fail if called; the counter stays zero. Safe responses omit provider and callee canaries. The existing eight web identities separately exercise the available-verifier real IVR/customer/controller chain.

The continuation fixes the Boot-version compile error by using the class actually present in the resolved Boot 4.1.2 artifact: `org.springframework.boot.web.server.servlet.context.ServletWebServerApplicationContext`. The non-web/no-pool assertion remains; no production dependency or assertion was removed.

### PA57-CR-C2 — frozen assertion matrices

All 96 frozen identities were mapped to their exact plan requirement and source location. This is an assertion audit, not merely a test-count increase. Existing named methods/private helpers contain the additional rows; no test identity is added, deleted, renamed, parameterized, disabled, or moved.

The preserved partial fixes cover the closed request/header/route matrices, per-field semantic conflicts, success/refusal replay, obsolete/task-backed chains, current eligibility and absorbing state, provider failure/rollback/lost-ack cases, typed codec/column corruption, redaction, owner witnesses and concurrency orders. In particular:

- Native task/obsolete-chain tests include pending/expired pending, claimed, linked, obsolete ENTER_CALLEE, later refusal/task dial and missing/contradictory confirmation metadata, with parent/protected-fact snapshots and no new reservation.
- Native redaction tests include direct, post-activation, task refusal and eligibility refusal; exact seven-member Outbox, one audit, recursive canaries, task/activation/consent/trial/grant/idempotency immutability, error and replay invariance.
- Native risk tests cross fresh/same-event/new-event/lost-ack with absent/OPEN/CLEARED; PostgreSQL waiter observation and explicit commit/proof barriers replace timing assumptions.
- This continuation replaces the temporary lookalike source-constraint probe with the actual `ivr.ivr_decision` source index. Dropping the competing call/purpose constraint is confined to a fixture transaction and rolled back after the probe.
- Additional real-table recursive-trigger probes require decision-call/purpose and source-index violations during freeze to produce whole-transaction rollback and exactly two owner attempts with one committed reservation/balance change/decision/audit/Outbox. **The first positive retry case fails; these properties are not established.** A real primary-key violation is the intended unrelated-23505 one-attempt negative. Source-index isolation and constraint restoration are present, but execution does not reach those later rows in the failing method.
- Native role coverage now includes both foreign row-lock modes across subject/account/organization/activation/entitlement tables, privileged login attributes, column/schema/default ACL drift, session role drift, physical checkout witness, and catalog/ACL/constraint/index/history invariance across direct success/replay.
- Codec plaintext buffers are checked after an opened-payload validation exception as well as successful seal/open and seal failure.

## Exact assertion audit

`/tmp/pa57-fix1-evidence/blocked-identity-audit.txt` contains the refreshed complete 96-row `class#method → final source line → exact plan requirement` mapping. `identities-entry.json` is the prior fix's frozen identity inventory. The original `identity-contract-audit.txt` is retained; its direct assertion counts are navigation aids only, not coverage evidence. The table below describes assertions present in source, not a claim that all matrix rows passed.

| Frozen owner | Identities | Audited assertion groups |
| --- | ---: | --- |
| `IvrDirectAuthorizationSemanticsTests` | 8 | Canonical routes; closed five-field binder and bounds; event-before-effects; normalization/server HMAC; independent ten-member golden digest; excluded versus semantic changes; display-mask collisions/provider failures; authenticated confirmation evidence. |
| `IvrDirectAuthorizationServiceTests` | 14 | Both chains; all chain/refusal/current-state variants; immutable success/refusal replay; per-field conflict; current identity/risk; owner/consent/entitlement; savepoint ordering; technical rollback/restoration; named-race limits; proven lost-ack recovery; no task/receipt/provider writes. |
| `IvrDirectAuthorizationCodecTests` | 8 | D08/IVR_DECISION success envelope; redacted projection; every refusal pair; invalid direct/cross-purpose shapes; ciphertext/column/typed-JSON/identity corruption; frozen replay; legacy projections; canaries and plaintext clearing. |
| `JooqIvrDirectAuthorizationRepositoryTests` | 6 | Direct-purpose/source mapping; bounded no-task SQL; foreign owner reads; exact decision/Outbox/audit calls; mandatory transaction/connection/role witness negatives; propagation and partial-completion boundaries. |
| `IvrDirectAuthorizationWebTests` | 8 | Real two-filter reachability and independent customer predicate; complete-body authentication; raw malformed JSON/Unicode and field bounds; single headers/private wrapper; success/refusal wire projection; closed problems; error dispatch; audience/provider isolation. |
| `IvrDirectAuthorizationConfigurationTests` | 6 | Non-web/no-pool default; exact qualified owner graph; transaction/four-role contract; full provider closure; old constructors; filter order/dispatchers/private wrapper. |
| `IvrDirectAuthorizationBoundaryTests` | 6 | Exact 49/26/10 inventories and inverse negatives; all historical identities/forward reconstruction; owner SQL/lock/task restrictions; source/CI/POM inventories; packaged-verifier firewall; migration/OpenAPI/provisioning hashes. |
| `IvrDirectAuthorizationIT` | 10 | Both chains and DB/wire cutoff; unowned positive; success/refusal replay; semantic conflicts; expired immutable payload; task/obsolete matrices; current eligibility; unresolved/competing-call preservation; full redaction/protected-fact matrix. |
| `IvrDirectAuthorizationConcurrencyIT` | 10 | Same/new-event winner and changed-callee loser; task and competing-call serial orders; binding, activation/consent and owner locks; 4×3 risk matrix; balance lock, genuine named uniqueness/retry and unrelated uniqueness negative. |
| `IvrDirectAuthorizationRollbackIT` | 10 | Both expected typed denials; real technical owner/Outbox/audit faults; seal/open/mismatch faults; aborted-transaction role recovery; committed versus absent/source/hash/read/risk lost-ack proofs; read-only new-event replay. |
| `IvrDirectAuthorizationRoleLeastPrivilegeIT` | 10 | Real four-role configured graph; topology/privilege drift; subject/owner same-connection witnesses; manager/connection/read-only/isolation negatives; foreign writes/locks; granted reads; category2/category3 physical restoration; V001–V024/catalog invariance. |
| **Total** | **96** | **56 unit/web/architecture + 40 native; unchanged ownership and identities.** |

## Blocking evidence and stop decision

The accepted plan §§6.2–6.3 and §8.2 require the existing `balanceContentionAndNamedUniqueRacesNeverDoubleReserve` method to exercise actual structured decision/source `23505` recovery with whole-attempt rollback and at most two attempts. The strengthened method first passes balance contention and real-table classifier probes, then installs a fixture-only recursive BEFORE INSERT trigger. Its first insertion duplicates the new decision with a different primary key; the real call/purpose uniqueness backstop must reject the outer insertion. A nontransactional sequence permits the following attempt to succeed. The normal reservation owner remains real; its wrapper only counts calls.

Observed on 2026-12-30, Asia/Shanghai:

- `IvrDirectAuthorizationConcurrencyIT`: 10 tests, 0 assertion failures, **1 error**, 0 skipped, 436.934 seconds.
- Failing identity: `com.onecall.archtests.container.IvrDirectAuthorizationConcurrencyIT#balanceContentionAndNamedUniqueRacesNeverDoubleReserve`; error after 22.810 seconds.
- Expected: successful direct authorization, two owner attempts, one committed reservation/decision/audit/Outbox. Actual: `IvrInboundResolveException: SERVICE_UNAVAILABLE` escapes the first positive trigger-driven call.
- Stack: `JooqIvrInboundResolveRepository.connection:95 → verify:98 → restore:104 → DefaultIvrDirectAuthorizationService.execute:169 → authorizeIvrDirectOutbound:59 → IvrDirectAuthorizationConcurrencyIT:301` in the compiled snapshot. The retained source call is now line 308; preceding additions shifted line numbers. `blocked-concurrency-javap.txt` preserves the executed bytecode and line table, including the trigger and positive retry branch.
- The observable failure emerges during production role restoration. The reported exception does not retain the original SQL cause; **a more specific root cause is not proven**. This is a blocking production-path contract failure, not permission to weaken the test or silently patch production.
- The subsequent source-index and unrelated-primary-key trigger rows in that method are **not executed**. No claim is made about their runtime result, attempt counts, rollback state, or all matrix rows passing.

The in-flight Maven invocation was allowed to finish collecting reports. It ended at **13:19:25 +08:00**, exit **1**. The conditional queued validation shell also exited **1**, before starting any final focused/native/adjacent/clean gate. No further test execution or production edits follow this stop decision.

Immutable failure evidence under `/tmp/pa57-fix1-evidence`:

| Evidence | SHA256 |
| --- | --- |
| `native-final.log` | `f12e1c17d2c260b7da4a79b1f037c5848614b6eb2ab6806c22aa7de9a9c98309` |
| `blocked-concurrency.xml` | `2dc5361dd4dbfd9e7c89743a5e5436daf7b9111c674064c57fdb73c526ef090b` |
| `blocked-concurrency-javap.txt` | `3fdca10936a98563ddd357169fb0e04eede0c6c7af27fb96ca1580c7d8f6554f` |
| Executed `backend/target/test-classes/com/onecall/archtests/container/IvrDirectAuthorizationConcurrencyIT.class` | `82147da54c728802209781143e2e125af79bee671a435c4a2a4d4e7baa823928` |

## Executed validation and unexecuted gates

Evidence root: `/tmp/pa57-fix1-evidence`. The existing `run.sh` records the exact Maven arguments, timestamps and exit in each log, and archives only XML newer than that invocation's start into `<name>-xml/` plus `<name>-xml.json`. All commands use `JAVA_HOME=/opt/jdk21` and that JDK on `PATH`; Maven runs from `backend`.

| Invocation | Exit/result | Evidence |
| --- | --- | --- |
| `focused-final`: seven PA57 unit/web/architecture classes, `test` | 1; 56 tests, one web-fixture failure, no compilation error | `focused-final.log`, `focused-final-xml.json` |
| `focused-corrected`: same seven classes, `test` | 0; 7 classes/56 tests, zero failures/errors/skips | `focused-corrected.log`, `focused-corrected-xml.json` |
| `python3 -B -m unittest discover -s .github/scripts -p test_ci_validation.py` | 0; 91 tests | `helper-final.log` |
| `native-final`: unfiltered unit phase plus selected four PA57 native classes, `verify` | **1**; unit 184 classes/1,588 tests all pass; native 4 classes/40 tests, 1 error, no skips; superseded source snapshot | `native-final.log`, `native-final-xml.json`, `native-final-xml/` |
| `focused-complete`: 40 planned new/adjacent unit/web/architecture classes | **Not executed**, conditional queue stopped | No log claimed |
| `native-complete` and `native-adjacent` | **Not executed**, conditional queue stopped | No log claimed |
| Final `clean test` and unit-report helper | **Not executed**, blocked | No log claimed |
| Final `-Pcontainer-smoke clean verify` and unit-report helper | **Not executed**, blocked | No log claimed |
| Actual decoded full-runtime blocks 3/4/5 | **Not executed**, blocked | No log claimed |

Exact continuation Maven commands, from `backend` with `JAVA_HOME=/opt/jdk21`:

```sh
./mvnw -B -ntp -Dtest=IvrDirectAuthorizationSemanticsTests,IvrDirectAuthorizationServiceTests,IvrDirectAuthorizationCodecTests,JooqIvrDirectAuthorizationRepositoryTests,IvrDirectAuthorizationWebTests,IvrDirectAuthorizationConfigurationTests,IvrDirectAuthorizationBoundaryTests test
./mvnw -B -ntp -Pcontainer-smoke -Dit.test=IvrDirectAuthorizationIT,IvrDirectAuthorizationConcurrencyIT,IvrDirectAuthorizationRollbackIT,IvrDirectAuthorizationRoleLeastPrivilegeIT verify
```

The first command was executed as `focused-final` (exit 1) and `focused-corrected` (exit 0). The second is `native-final` (exit 1); despite its name it is **not** final-byte acceptance evidence. Fresh reports total 188 classes/1,628 tests, 0 assertion failures, 1 error, 0 skipped. All 96 frozen identities occur in these fresh reports. Later codec, source-retention and role/catalog additions have not received a final-byte compilation/run; the Boot import correction itself compiled successfully.

Predecessor runner evidence remains intact: `focused-initial.log` and `focused-2.log` use `./mvnw -B -ntp -Dtest=IvrDirectAuthorizationSemanticsTests,IvrDirectAuthorizationServiceTests,IvrDirectAuthorizationConfigurationTests test` (exits 1 and 0 respectively; latter 3 classes/28 tests). `native-initial.log` records the seven-class selection above plus `-Pcontainer-smoke` and the four-class `-Dit.test` selection; it has no terminal exit marker and is **not** counted as a completed gate. Stale/partial predecessor XML is not accepted as fresh continuation validation.

The first continuation web failure was a fixture transport error: parsing a lone surrogate into a tree and reserializing a Java string allowed UTF-8 encoding to replace it with `?`, so the test sent a valid event and observed 200. The corrected test substitutes the raw escaped JSON token directly into the body and now exercises the actual boundary with the required 400/422 outcomes. No production change or weakened expectation was used. Read-only audit drafts had an f-string syntax error and an annotation-free-fixture `KeyError`; corrected audits exited 0. Failed drafts are not validation evidence.

The final Maven sequence was conditional and did not start. No queued command, final source-hash snapshot, clean gate, full-runtime workflow block, or unexecuted report check is claimed as completed.

## Scope and integrity evidence

- Final stopped-candidate scope check compared all 3,153 recorded entry files: exactly twelve allowed test sources differ, zero missing files, no protected-file difference, and all 96 identities/owners unchanged. Scanning `backend/src`, `docs`, and `.github` finds only the one authorized new artifact. `blocked-final-scope.txt` records per-source SHA256, including the annotation-free fixture; its SHA256 is `6463a3aad8c8c927a0262f4ea9637002c77c5c048a966967a6cfff3d403df52e`.
- `blocked-identity-audit.txt` maps the final source's exact 96 identities and distinguishes mixed-time observed XML from acceptance; SHA256 `d9e0bc95c6a4bf5c3b2bd1b898368d4e8b2ebc4fca0235e6ffa01a5c3cceca51`. `blocked-final-validation.txt` independently checks the completed failed run's fresh XML and exact 96-identity inclusion.
- Read-only source inventory passes: 477 main files, 450 main Java, 27 resources, 24 migrations, 318 test Java; 184 unit classes/1,588 methods plus 73 native classes/1,024 methods = 257/2,612; 2,613 annotation lines and 73 exact POM includes. `source-inventory.txt` SHA256 `c4c3c1b76885cd3779674a398049d46ae9673ac7a2d45bcd51d681b40bffa727`. This is a source inventory, **not** a successful full XML gate: only the four selected native classes ran in the completed continuation invocation.
- `git --git-dir=/mnt/d/codex-call/.git/worktrees/codex-call71 --work-tree="$PWD" diff --check` exits 0; output is retained in `blocked-diff-check.log`. The source/identity/scope audits use read-only Python from the repository root, logging exact results to the named evidence files. `docs/14-production-data-model-and-flyway-schema-spec.md` remains LF-only and byte-identical to entry.
- The worktree's ordinary Git pointer is a Windows path and fails in this environment. Any usable Git inspection uses the existing explicit Linux `--git-dir` / `--work-tree` mapping without modifying `.git`; entry-hash comparison remains the fix-specific baseline.
- `inputs.sha256` preserves all authority hashes and both entry baselines. `blocker-evidence.sha256` and `blocked-evidence-manifest.sha256` provide evidence hashes. This artifact's final SHA256 is external in `blocked-artifact.sha256`, avoiding recursive self-hashing. Final clean/full XML/CI runtime acceptance remains unexecuted and blocked.

## Boundaries

The production verifier remains unavailable-only. Local PostgreSQL/JAR evidence is not hosted CI or production acceptance, and cooperating lock tests do not establish safety against arbitrary noncooperating SQL. Key/policy custody, telephony/B-leg execution, settlement/media and all pre-existing residual owners remain unchanged. If a valid strengthened test reveals a production defect, this task stops and reports it; it never repairs production within this test-only authorization.
