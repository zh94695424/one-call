# PA49 Operations Trial-Policy Write — Plan Fix 7

## Custody And Boundary

- Task: `pa49-trial-policy-write-plan-fix7-gpt-20261204-01`; date: December 4, 2026, Asia/Shanghai. Provider/runtime: OpenAI / Codex CLI / GPT; serving model/tier not independently attested.
- Worktree: `/mnt/c/Users/Administrator/.codex/worktrees/pa49-next-work-unit/codex-call`.
- Inputs: PA49 Control through the label-only fix-7 dispatch; cumulative plan; fix-6 record; fix-6 A `docs/reviews/plan-review-20261204-115345.md` and B `docs/reviews/plan-review-20261204-115651.md`; prior A/B inputs named below. Control and all historical artifacts remain byte-frozen.
- Exactly two authored repository paths: cumulative plan and this new record. No design text, implementation, source, test, migration, configuration, report, review or Control edit. Only byte/hash/label/scope checks run.
- The reviews requested frozen checkpoint `6c16521afecf2d1f649820bd40ea61a2fc12389c` but did not independently resolve its Git bytes. This task does not read or attest that frozen Git blob or infer its line-ending form. The Windows `.git` pointer remains untouched; an explicit read-only gitdir override is used only to enumerate scope, not to establish frozen blob custody.

## Label-Only Correction

Reviewer A Finding 1 and Reviewer B `PA49-FIX6-01` concern representation labels, not design. The actual raw CRLF measurements in the reviewed checkouts must be labeled actual raw CRLF there, not reconstructed or LF. Their LF-normalized values must be labeled LF-normalized. This record supersedes fix-6's misleading labels, including its table headings, checkout-wide LF assertions, prior A/B “raw SHA256 pins” label, and own actual-raw/LF label; fix-6 itself is not edited.

Custody sources differ: this task directly measures LF-only files at entry, while the submitted reviews directly measured CRLF files in their review checkouts. Neither observation is silently transferred to the other checkout. The reviewed raw CRLF pairs below are review-reported measurements; generating CRLF copies from this task's LF input reproduces those pairs as a cross-check only, not a fresh measurement of another checkout or a Git blob. All hashes are SHA256.

| Pre-fix-7 artifact | Actual raw CRLF bytes in review checkout | Actual raw CRLF SHA256 in review checkout | LF-normalized bytes | LF-normalized SHA256 |
| --- | --- | --- | --- | --- |
| Cumulative plan, fix-6 output / fix-7 input (A and B) | 149,328 | `2f18148d0fb2d01cb045ea6680a4b042c7503995dd00f39b2249080f45248dea` | 148,626 | `1e6b5ada52f3beb027ca3e4e493cddfbd594013a20334a707acc1908916d37c2` |
| Fix-6 record (B) | 9,175 | `504c58ddc85f6c5207ddba491cf46cc8e92b456c9abce7b4aad8796cdd86c94f` | 9,110 | `23a06158fd09ad7e720d120db8980beb7b0e4640b12772d11c5eaeb9ec263a5c` |
| Historical fix-5 record (A) | 11,320 | `2218170261ba5bd6a13edafe1e1192f37421157f292fb0610384f2ed06c7060f` | 11,257 | `6b892d3b034bbb4727e7644de6a43ef09f4b591a11f5e18065cd1da69e2114c3` |
| Prior A input `docs/reviews/plan-review-20261204-113728.md` (A) | 15,771 | `bd34e006adf73dc9d3cdf89bed2fbebe159d7e00b4722f7655ceef645a5acb1a` | 15,669 | `8161444ba2bad914b19d72ca63b55ceb3b73a7e628d42f0a33586f6e6801094d` |
| Prior B input `docs/reviews/plan-review-20261204-113915.md` (A) | 5,778 | `fa52c2d31baf0a82f763e9a3e7a268d27c945202f46f758e04454526339859fc` | 5,743 | `e11e4342295cb63eff170be50871235082f24e092b260c7817eb464fc94dacdf` |

For every row above, this task's directly measured entry raw bytes/hash equal the LF-normalized columns: zero CR bytes, LF-only files. Thus `8161444b…` and `e11e4342…` are the prior reviews' LF-normalized pins, not their review-checkout raw CRLF pins. They happen also to equal raw hashes in this task's LF checkout; this does not make them raw pins for the reviewed CRLF checkout. Full prior A/B CRLF hashes reproduce locally; A reports the complete A hash and an abbreviated B hash, so the complete B value is the local representation cross-check of A's reported prefix and byte count.

Fix-6's earlier input-plan values `fab88a8d408ac38147f48e2cd73b9b047ec3fc9b3ab6c962ac96dd5955981815` / 137,189 and `d3a4ba6c324a2d0e0168848376c979def5465b0925d1fb0ab61d476e1e839999` / 147,273 remain historically recorded LF-normalized pins only. Their historical filesystem and frozen Git blob forms are not newly verified. Any CRLF values derived from those absent historical inputs remain derived representations, not measured current raw custody. Fix-6's historical “recovered ... Git blob” statement is not new attestation by this task.

Directly measured fix-6 review-input pins in this task's LF checkout (actual raw equals LF-normalized):

| Review | Actual raw/LF bytes | Actual raw/LF SHA256 |
| --- | --- | --- |
| A `docs/reviews/plan-review-20261204-115345.md` | 11,676 | `8c75a5278a8bc5471ea3af1c70f93380b5a5cff33b779db03b98bff57ec7730e` |
| B `docs/reviews/plan-review-20261204-115651.md` | 5,516 | `29099156c5e53526bee9e3da6c58dde81086ba815b08dfcdeea1936490c889ae` |

The cumulative plan's final output and this record's own final byte counts/hashes are reported after writing, not embedded recursively or confused with the pre-fix-7 input pins above. This task preserves LF output; it does not convert historical artifacts to match another checkout.

## Checks And Closure

- Byte/hash/label checks: measured raw and LF-normalized inputs independently; checked CR/LF counts; reproduced the five reviewed CRLF representation pairs in memory; checked every table value against its explicitly stated source/representation. No frozen Git blob claim follows from these checks.
- Cumulative scope: only §1 custody/revision/current-gate labels and §11's stop paragraph change. The entire design body, §§2–10, remains byte-identical to task entry; no append-role, ACL, guard, allowlist, allocation, schema, runtime or acceptance rule changes.
- Repository scope: entry snapshot covers 2,826 tracked/untracked nonignored regular files. Exit comparison must show only the cumulative plan modified and this record added, with the other 2,825 entry files unchanged and none removed. Local custody evidence is under `/tmp/pa49-fix7/`; ignored/generated files are not claimed as an inventoried acceptance set.
- Prior design closures remain historical: both reviews verified entitlement-runtime same-witness appends, IAM authority-read only, four-new/eight-total ACL tuples and UPDATE/DELETE guard semantics. No design or runtime proof is rerun by fix-7; all other prior closures and residual owners remain unchanged.
- Author-level custody-label correction is complete subject to final scope checks and targeted independent A/B re-review. Neither finding is self-accepted; Controller disposition and plan acceptance remain pending. Dirty implementation, historical runtime failures and M1/M2 remain unrepaired/unaccepted.

## Stop

Stop for targeted A/B re-review. No reviewer/subagent is dispatched. No implementation, test/build/lint/database/container/contract/packaging/hosted execution, staging, commit, push, PR, approval, reviewer request or external action occurs. No Control or report edit. No production readiness, live acceptance, plan acceptance or runtime closure is claimed.
