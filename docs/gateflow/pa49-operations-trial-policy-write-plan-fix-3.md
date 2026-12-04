# PA49 Operations Trial-Policy Write — Plan Fix 3

## Custody And Exit

- Provider/runtime: OpenAI / GPT via Codex CLI; serving model/tier is not independently attested. Control's requested routing is not a runtime attestation.
- Task: `pa49-trial-policy-write-plan-fix3-gpt-20261203-01`; date: 2026-12-03; gate: bounded plan fix only; exit `0` means documentation/static validation completed, not acceptance.
- Worktree: `/mnt/c/Users/Administrator/.codex/worktrees/pa49-next-work-unit/codex-call`; read-only resolved input HEAD: `2b91afe5762e52c50ade4b7b337a3639828439c0`.
- Read the full PA49 Control checkpoint, cumulative plan, fixes 1/2, all six prior PA49 review artifacts and accepted high `PA49-RR2-A-01` in `plan-review-20261203-183054.md`; traced the actual document read/hash helpers repo-wide.
- Exactly two authored paths: `docs/gateflow/pa49-operations-trial-policy-write-plan.md` and this new artifact. Fixes 1/2, Control, reviews, source/tests/migrations/config/OpenAPI/README and all other tracked paths remain unchanged.
- Linux cannot resolve the checkout's Windows `.git` pointer directly. Read-only Git uses explicit `--git-dir=/mnt/d/codex-call/.git/worktrees/codex-call30 --work-tree="$PWD"`; no metadata/config repair or mutation was attempted. Pre-existing untracked `.codex` remains untouched.

## Input And Output Hashes

SHA256 values below describe actual local bytes. The review's older frozen-plan digest is historical custody, not a claim that this task's input bytes have that digest.

| Artifact | SHA256 |
| --- | --- |
| Input cumulative plan | `d2428d0dcc87c515455c32bfb8ac09662fe4f83560e6e88adeb73ae5ee743bc4` |
| Output cumulative plan, 111,985 bytes / 589 lines | `ef71ebc2105b9ec94c2d7adec448af2266fc740843b55eaf2f96bf164df1ec26` |
| Frozen fix-1 | `1bfbee8c24b130a7140f0b8eb1a9252ad3f5b9ea7278ccf0f484d86a04cf9d54` |
| Frozen fix-2 | `00fdfff3b6293acd8878d969207f13deee7e2449e1416f3fd4627fd63c7b491c` |
| Accepted A review, plan-review-20261203-183054.md | `d476a7fe06429aac73e7109fc458fd2895425060dcea488178d183608cd3f314` |
| Companion B review, plan-review-20261203-183158.md | `44e7c7666232b905360a790bee760a63f5ead50c2bec879c6a354242066fbc51` |
| Frozen Control | `a08b18e8c3b55941769fbe9fd4c7b3640059da90f3624cdb4098e87ace1dffa5` |

This artifact's own final hash is reported externally after writing it; no self-referential hash is embedded.

## Finding Closure For Re-review

`PA49-RR2-A-01` is addressed in the plan for independent re-review, not self-accepted. §§7.4/7.5 now enumerate all eight actual Java docs14/docs15 digest owners and their read paths:

| Owner | Plan correction |
| --- | --- |
| EvidenceRoleIvrAssociationAclBoundaryTests | Existing two FROZEN doc entries use exact historical prefix bytes plus independent complete suffix pins; historical README/runbook and consumer proofs remain. |
| CustomerSubjectActivationBoundaryTests | Its direct Files.readAllBytes/FROZEN loop splits both docs before normalization; original20-entry map and digest constants remain. |
| CustomerSubjectClaimBoundaryTests | Its separate Files.readAllBytes/FROZEN loop gets the same treatment; original20-entry map and constants remain. |
| OperationsActivationReadBoundaryTests | Both doc paths handled before historicalBytes' non-doc17 return; preserve historical plan/docs14 override and docs17 body projection. |
| OperationsLifecycleBoundaryTests | Same explicit doc split before its non-doc17 return; preserve historical plan/docs17 evidence. |
| OperationsActivationReadsIT | Amend its independent hashes/historicalBytes path, not just the boundary test; retain historical docs14 override and docs17 semantics. |
| OperationsIvrSessionReadsIT | Both FROZEN/historicalBytes/verifyFrozen and currentPins/verifyCurrentBytes use prefix plus suffix. docs15's inherited current pin is included, not just docs14's explicit override. |
| OperationsIvrSessionReadBoundaryTests | Independently reconcile both historical/current verifiers, complete LF/CRLF temp roots and root-aware raw splitting; retain all historical serialization and binary-map negatives. |

- Prefix means every raw byte before the sole `<!-- PA49 CURRENT OVERLAY -->`, including original trailing bytes. No trim, inserted pre-marker newline, reconstructed text or LF conversion before splitting. Suffix includes the marker through the final byte/newline.
- Every owner retains historical raw/LF digest constants and applies them to the exact prefix; mandatory LF equality supplements raw-or-LF acceptance. Separately pinned complete suffix raw/LF digests must come from reviewed implementation bytes, never the test input at verification time. Actual overlay hashes remain an implementation obligation because no overlay is authored here.
- Each owner's existing methods must reject absent/duplicate markers, prefix tamper, suffix tamper and unexpected suffix bytes; both IVR verifier paths and full temporary doc copies must exercise the same failures. Historical maps/table/bare/binary constants remain frozen; separate closed two-path suffix-pin maps do not grow historical maps.
- Both IVR latest maps advance29→30 only for V022 (migration21→22). docs14/docs15 current LF pins remain prefix pins; authorized latest PA25/README/runbook and latest binary-map pins advance explicitly, retaining the original29-entry/e15e3323… baseline. README/runbook historical projections are not refreshed.
- Corrected false docs ownership for CustomerEvidenceBoundaryTests, CustomerBusinessNumberBoundaryTests, CustomerCatalogOfferBoundaryTests and CustomerSubjectDetailBoundaryTests. Their actual migration/provisioning/OpenAPI maintenance remains; no invented docs assertion edit is assigned to them.
- Additional full-file semantic consumers are explicitly classified without new edit permission: `api/openapi/check-doc-map.mjs`, `api/openapi/contract-rules.mjs`, `protocol/ivr/validate.mjs`, `security/validate.mjs`, `acceptance/validate.mjs`. Preserve catalog/operation blocks, approved anchors, columns/checks/state/invariant grammars, sensitive rows and open-input facts; append prose without scanner-shaped duplicate rows/headings. Workflow/package/model references are not additional digest owners.
- README/runbook retain pre-PA36-marker **21**/**450**/**20**/**449**/**92**, append separately titled PA49 **22**/**450** before that marker, retain exactly one standalone PA36 marker, four documented Java consumers and byte-identical historical bodies. No historical claim is relabeled current V022 evidence.
- All prior V022 scope, role-handoff/audit/Outbox, no-write recovery, legacy shape and M1 obligations remain. No behavioral design, schema/ACL allowance, test allocation or implementation path set changes.

## Static Validation

Only read-only source inspection, Python standard-library static checks/in-memory demonstrations, SHA256 and Git diff/scope checks ran. No implementation suite ran.

| Check actually performed | Result |
| --- | --- |
| Full before/after raw SHA256 inventory of 2,791 tracked paths and untracked scope | PASS: only cumulative plan changed among tracked files; other2,790 tracked paths unchanged. Sole new authored path is this report; pre-existing .codex untouched; no staged delta. |
| Unchanged plan sections versus input snapshot | PASS: §§2–6 and slice/M1 text, §§7.1–7.3 and their path blocks, all four exact path lists including §7.4, and §§8–10 unchanged. |
| Exact ledger/existence/duplicate reconciliation | PASS:9 new production Java,10 new test/support Java plus1 V022,13 existing production/config/docs,61 existing test/support. All eight Java doc owners already enrolled; no helper file/class/method/path growth. |
| Repo-wide doc path/digest/file-read scan and owner-to-ledger reconciliation | PASS: eight Java digest owners individually mapped; both verifier families in both IVR classes covered; five additional semantic readers classified from actual read/parse helpers. |
| Historical docs14 raw/LF, 934,743 actual bytes | PASS: `9e302169c837df1fa3c5f28182b786fe452a8fb75ea8bd21d0638a275a046670` / `b38304559c964ef157ebf0e3133759df8fb5c0364af8cd2f2739708b48e0a18f`; constants match all eight owners. |
| Historical docs15 raw/LF, 54,892 actual bytes | PASS: `db2f9b5a548288b71be4566ce1b820b9a9ffd0118978c24f92bdcc69d6aab5a0` / `0b3b996e3e4a4acc3cb38211290be5ae874d66e7c63d670958b8bc23f67b9b02`; constants match all eight owners. |
| In-memory append/split verifier, each doc | PASS: original-raw, LF and CRLF positive cases; prefix corruption, suffix corruption, missing marker, duplicate marker, trailing data and inserted pre-marker newline all rejected. Existing docs contain no PA49 marker and are not modified. |
| README/runbook in-memory insertion | PASS: retained original pre-marker bytes/five historical literals; separate22/450 insertion before one standalone PA36 marker; four Java consumers; historical-body LF hashes unchanged (`fb6ab282…` / `8b2daec1…`). |
| Semantic block static extraction | PASS:44 unique catalog tables and49 unique operation-map rows; original blocks/delimiters unchanged. No contract/semantic validation suite is claimed as executed. |
| Independent Java/method/annotation/POM scan | PASS: baseline359/253 Java, resources24, migrations21, unit145/1304, IT54/826, annotation lines2131, POM54 includes. |
| Proposed arithmetic and unchanged allocation | PASS: Java368/263, resources25, migrations22, unit151/1360, IT57/856, total208/2216, annotation lines2217, POM57;56+30=86 new methods; latest manifest393, historical variants388/389; monitored450+0=450, independent column delta+4, customer92 and graph7/12/8 retained. |
| Whitespace/final newline/fence balance and exact two-path Git scope | PASS: Git diff --check plus explicit checks of both authored Markdown files; raw hash inventory rechecked after report creation. |

An initial synthetic hash harness paired an LF-only suffix with identical raw/LF pins, so its requested CRLF case correctly failed. The harness was corrected to pin the synthetic CRLF suffix and its LF normalization independently; all positive/negative cases then passed. This changed no protected file and is not Java test evidence. Git emitted existing autocrlf warnings; no line-ending conversion/config repair was performed, and custody uses raw filesystem hashes.

## Residual Risks And Stop

- Test/docs maintainers: actual overlay suffix pins, root-aware verifier patches, binary-manifest updates and every Java/semantic gate remain future implementation work; static simulation does not prove those tests pass. Any additional unavoidable path invokes stop/adjudication.
- Controller: independent targeted A/B plan re-review/disposition, enabled-wire formal governance record and M1 report custody remain later obligations, not author actions or approvals here.
- Database/Data Integrity/Security: NOT VALID legacy rows, real-data census, role-wide four-column amplification, application rollback retaining V022 and independent schema/ACL evidence remain unchanged responsibilities.
- Backend/IAM/transaction: post-read authority revocation, same-connection role restoration, fault atomicity, ambiguous-commit recovery and pool cleanliness still require real PostgreSQL evidence. Recovery may end in conflict/stale/503; no resend or durable exactly-once claim.
- SRE/Platform: production scale, monitoring/retention, real providers/credentials, deployment and live acceptance remain out of scope.

Stop after these two documentation paths and static checks. No source/test/migration/config/OpenAPI/README/Control/review edit, implementation suite, Maven/npm/Docker/PostgreSQL execution, subagent/reviewer dispatch, staging, commit, push, PR, merge, approval, ready action, reviewer request, external comment or issue mutation occurred. **Plan acceptance is not claimed.**
