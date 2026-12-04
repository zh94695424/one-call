# PA49 Operations Trial-Policy Write — Plan Fix 6

## Custody And Gate

- Task: `pa49-trial-policy-write-plan-fix6-gpt-20261204-01`; date: December 4, 2026, Asia/Shanghai. Provider/runtime: OpenAI / Codex CLI / GPT; serving model/tier not independently attested.
- Worktree: `/mnt/c/Users/Administrator/.codex/worktrees/pa49-next-work-unit/codex-call`; branch: `codex/pa49-next-work-unit`. Read-only resolved input HEAD: `c08076519b9b28f86334f1b429d67b142d3ccd50`. HEAD is custody, not the dirty implementation tree or a tested SHA.
- Inputs: PA49 Control through the bounded fix-6 instruction; cumulative plan and fixes1–5; accepted plan/re-review history including targeted fix-4 and fix-5 A/B reviews; direct V004/V006 grant evidence. Earlier acceptance remains historical and does not accept this revision.
- Exactly two authored repository paths: the cumulative plan and this new record. Control, prior fixes/reviews, implementation/M1 reports and existing dirty source/test/fixture/migration/config/API/docs remain unchanged. No implementation or runtime validation is authorized by this task.
- Linux Git cannot resolve the Windows `.git` pointer directly. Read-only commands use `GIT_OPTIONAL_LOCKS=0 git --git-dir=/mnt/d/codex-call/.git/worktrees/codex-call30 --work-tree="$PWD" ...`; no Git/configuration repair, staging or remote action.

## Three Corrections For Re-Review

| Target | Author-level correction |
| --- | --- |
| A Finding 1 / B `PA49-FIX5-01`: §6.2 Outbox contradiction | Require `platform.outbox_append` under `entitlement_metering_role` on the same already-enlisted physical connection, transaction and `TransactionWitness` as entitlement DML and `audit.append_fact`. IAM remains only for authority reread, never either append or append fallback. V004 already grants entitlement runtime platform-schema USAGE and Outbox EXECUTE, grantor `platform_reliability_owner`; V022 adds no append privilege. Source domain/aggregate identity and all existing action/payload/replay contracts remain unchanged. |
| A Finding 2: ACL delta versus total | §8.2.1 requires exactly four new V022 UPDATE column tuples for `entitlement_metering_role`, grantor `entitlement_metering_owner`: `granted_seconds`, `valid_days`, `snapshot`, `snapshot_sha256`. The complete column-UPDATE set is eight total including V006's four existing `published_by_employee_id`, `enabled`, `published_at`, `revision` tuples. All are non-grantable; no removed ACLs; zero unexpected/grantable tuples. Preserve monitored450/customer92 and graph7/12/8; do not reinterpret psql exit3 or weaken topology. |
| A Finding 3: LF versus raw CRLF custody | Relabel fix-5's input plan hash in cumulative §1 as LF SHA256 / LF bytes, not raw CRLF custody. The tables below distinguish actual LF checkout bytes from the reviewed/reconstructed CRLF representation. Historical fix-5's misleading `Raw-Byte Integrity` heading and four-tuples wording are superseded on these two points by this record, not rewritten. |

These are author-level corrections only, pending targeted independent A/B re-review and Controller disposition. No finding is represented as independently accepted or runtime-repaired.

## Hash Custody

SHA256 is computed over the explicitly labeled byte representation. This checkout's input/output plan and historical fix-5 record contain LF only, so their actual raw filesystem hashes equal their LF hashes. A CRLF representation below is reconstructed by replacing each LF with CRLF; it is not a claim that this worktree contains CRLF or proof of historical filesystem custody. The reconstructed fix-5 plan CRLF value agrees with Reviewer A's reported CRLF value. Historical records remain byte-frozen.

| Artifact | LF bytes | LF SHA256 (also actual raw in this LF checkout) |
| --- | --- | --- |
| Fix-5 input plan, recovered read-only from its input HEAD's Git blob | 137,189 | `fab88a8d408ac38147f48e2cd73b9b047ec3fc9b3ab6c962ac96dd5955981815` |
| Fix-6 input cumulative plan / fix-5 output | 147,273 | `d3a4ba6c324a2d0e0168848376c979def5465b0925d1fb0ab61d476e1e839999` |
| Fix-6 output cumulative plan, 702 lines | 148,626 | `1e6b5ada52f3beb027ca3e4e493cddfbd594013a20334a707acc1908916d37c2` |
| Historical fix-5 record, unchanged | 11,257 | `6b892d3b034bbb4727e7644de6a43ef09f4b591a11f5e18065cd1da69e2114c3` |

| Artifact representation | Raw CRLF bytes | Raw CRLF SHA256 (reconstructed, not current filesystem bytes) |
| --- | --- | --- |
| Fix-5 input plan | 137,871 | `7b8838ef546fd1e38e6b0d79a604d509e34421b367ea26ac792d43b95cd48a7e` |
| Fix-6 input cumulative plan / fix-5 output | 147,974 | `d12188057c63a966f9c210a77c85e540320e86c605dd374a092e824f694bc652` |
| Fix-6 output cumulative plan | 149,328 | `2f18148d0fb2d01cb045ea6680a4b042c7503995dd00f39b2249080f45248dea` |
| Historical fix-5 record | 11,320 | `2218170261ba5bd6a13edafe1e1192f37421157f292fb0610384f2ed06c7060f` |

Accepted input review raw SHA256 pins, unchanged:

- A `docs/reviews/plan-review-20261204-113728.md`: `8161444ba2bad914b19d72ca63b55ceb3b73a7e628d42f0a33586f6e6801094d`.
- B `docs/reviews/plan-review-20261204-113915.md`: `e11e4342295cb63eff170be50871235082f24e092b260c7817eb464fc94dacdf`.

This record's own final actual-raw/LF SHA256 and byte count are reported after writing, not embedded recursively.

## Static Checks And Preserved Closure

Only local read-only/static checks ran; no application/contract/database suite or build ran.

| Check | Result |
| --- | --- |
| Targeted grep/static assertions | PASS: §6.2 uses entitlement runtime, same enlisted witness, V004 actual grantor and no V022 append privilege; the IAM-only Outbox prescription is absent. §8.2.1 names all four new and four retained columns, eight total, all non-grantable, zero unexpected/grantable tuples. Corrected LF labels match measured bytes. |
| Exact cumulative line scope | PASS: five changed line groups only: custody/hash labeling, current gate, Outbox paragraph, ACL-oracle row and stop paragraph. Every other input line remains byte-identical. The initial local checker mistakenly expected six groups; correcting that checker expectation to the five enumerated groups passed without further plan edits. |
| Preserved section comparison | PASS: §§2–5, §6.1 authority handoffs, §6.3 recovery, entire §7 ledger, §8.1 allocations and §§9–10 remain byte-identical. The 102-path future union, unit151/1360 + IT57/856, 208/2216 total, annotations2217/POM57, monitored450/customer92 and graph7/12/8 are unchanged, not freshly executed runtime evidence. |
| Hash/static custody | PASS: actual raw and LF SHA256/byte counts recompute; reconstructed CRLF hashes are separately labeled. UTF-8/no BOM, LF checkout preserved, final newline, balanced fences, no trailing whitespace; scoped Git whitespace check has no diagnostic other than the existing autocrlf warning. |
| Entry-to-exit scope | PASS: entry inventory contains 2,823 tracked/untracked nonignored regular files, saved locally at `/tmp/pa49-fix6/scoped-entry.json`. Only the cumulative plan is modified and this sole record is added; all 2,822 other entry files retain their raw hashes, no removal. This includes Control, fixes1–5, reviews/reports, all dirty implementation and V001–V021/draft V022. Ignored/generated files are not claimed as an inventoried acceptance set. |

Prior original/re-review closures remain intact: exact allowlist, confirmed bounded V022, publisher/draft checks and NOT VALID legacy disposition, UPDATE/DELETE guard enrollment, IAM post-lock authority, operation-specific no-write recovery, exact audit/Outbox contract, actual-grantor fault fixtures, metadata-bound S/H/P and unchanged activation consumer, historical inventory and raw/LF prefix/suffix/current/inverse digest protocols. No implementation allowlist, test allocation, schema/ACL delta or product scope grows.

## Residuals And Stop

- Controller: targeted independent A/B plan re-review and disposition are next; neither is dispatched or claimed here. Stop at this documentation gate.
- Backend/Database/Security/Test: dirty implementation and its historical six runtime failures remain unrepaired; fresh focused/full PostgreSQL, witness/rollback/ACL, M1/M2, packaging/contract/firewall and hosted evidence remain required after an authorized resume. No test is skipped, weakened or marked fixed by this task.
- Existing named residuals retain their destinations: real-data legacy census/validation to Entitlement/Data Integrity; role-wide +4 and effective privilege proof to Database/Security; authority races/ambiguous commit and pool restoration to IAM/transaction owners; accepted `PA49-CUSTOMER-DISCOVERY-01` to later customer consent-requirements projection/API work; deployment/providers/monitoring/retention/scale to Platform/SRE and existing owners.
- No source/test/config/Control edit, implementation, build/suite/database/container execution, reviewer/subagent dispatch, stage/commit/push/PR/merge/approval/reviewer request or external action occurred. No plan acceptance, runtime repair, M1/M2 acceptance, production readiness or live acceptance is claimed.
