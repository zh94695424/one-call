# PA49 Operations Trial-Policy Write — Plan Fix 2

## Custody And Exit

- Provider/runtime: OpenAI / GPT via Codex CLI; serving model/tier is not independently attested.
- Task: `pa49-trial-policy-write-plan-fix2-gpt-20261203-01`; date: 2026-12-03.
- Worktree: `/mnt/c/Users/Administrator/.codex/worktrees/pa49-next-work-unit/codex-call`; branch: `codex/pa49-next-work-unit`.
- Read-only resolved input HEAD: `d4d79bdfbe564257cfbd68d71785c7bfe73a4e93`. The original planning baseline and fix-1 custody remain historical, not rewritten.
- Inputs: Control and its accepted PA49 re-review adjudication, cumulative plan, fix-1, both original reviews and both re-review artifacts; direct V001/V006 grant, PostgresContainerIT and EvidenceRole boundary-test evidence.
- Gate: bounded plan fix 2 only. Exit `0` denotes completion of these documentation amendments and static checks, not plan acceptance, review approval, implementation authority or runtime evidence.
- Exactly two authored repository paths: `docs/gateflow/pa49-operations-trial-policy-write-plan.md` and this new artifact. Fix-1, Control, reviews, source, tests, migrations, configuration, OpenAPI and README remain unchanged.

## Input And Output Integrity

SHA256 values below cover actual worktree bytes; raw/LF distinctions for frozen historical documents remain separate in the cumulative plan.

| Input / output | SHA256 |
| --- | --- |
| Input Control, unchanged | `7ba32a0fdb226c95ff0adbce3945b66a4d54831e54f34a34cf2c92be9204d422` |
| Input cumulative plan, 94,055 bytes / 536 lines | `eafb8fe4c4c893c2b54f059ee55a367bccbe9cea2a72415e9614b37fe4e86b07` |
| Fix-1 artifact, unchanged | `1bfbee8c24b130a7140f0b8eb1a9252ad3f5b9ea7278ccf0f484d86a04cf9d54` |
| Original Reviewer A, `docs/reviews/plan-review-20261203-152534.md` | `ce78b08c4217e1a6588476f0b7dc4175ed3144771dbaab3c86ddc946ebf3d348` |
| Original Reviewer B, `docs/reviews/plan-review-20261203-155400.md` | `5d12ccfae948743bdb033bb491244fdfeffefca78ba6092aa475217afe943ea5` |
| Re-review A, `docs/reviews/plan-review-20261203-164916.md` | `76f7ccbda17467a33eb7e158ff974c0947f59cbd93667113b8ef2a2e19af5cab` |
| Re-review B, `docs/reviews/plan-review-20261203-165359.md` | `955e85dd959f12e9746651d6a54cba06b9186cc1f73b39711d4b745c4aaa9523` |
| Output cumulative plan, 100,992 bytes / 544 lines | `d2428d0dcc87c515455c32bfb8ac09662fe4f83560e6e88adeb73ae5ee743bc4` |

This artifact's own final SHA256 is reported in the task's final response, not embedded in itself. No circular/self-hash claim. A before/after byte-hash inventory covers all 2,788 tracked files; only the cumulative plan changes among them, and this report is the sole new authored file. The pre-existing empty untracked `.codex` remains untouched and excluded. Git's Windows indirection is accessed read-only using the explicit `/mnt/d/codex-call/.git/worktrees/codex-call30` gitdir and this worktree; no metadata/configuration repair, staging or commit.

## Accepted Re-review Finding Closure

These are author-level plan corrections submitted for later independent disposition, not reviewer acceptance or Controller approval.

| Finding | Correction and closure evidence |
| --- | --- |
| `PA49-RR-B-01` — high | §§3, 6.1–6.2, 7 M1, 8.2 and 10 now correctly assign both `audit.append_fact` and `platform.outbox_append` to existing `operations_iam_role`. V001 supplies platform USAGE/Outbox EXECUTE; V006's additional grant belongs only to entitlement owner. Required sequence: entitlement lock → login reset → IAM authority reread → entitlement owner-state read/DML → IAM audit/Outbox → entitlement re-entry only if owner work remains → login restore. Every handoff asserts the same physical connection, backend PID, transaction ID, login and transaction settings. Revoke each append capability from IAM in separate isolated fixtures, restore exact grantor/ACL state, and prove full rollback even when audit precedes failed Outbox. Trace both retirement and candidate fact pairs. Independent M1 confirms entitlement runtime still lacks Outbox EXECUTE and IAM capabilities are unchanged. V022 remains byte-identical in §5, with only the previously confirmed +4 column privilege delta; no new Outbox grant or owner assumption. §6.3 recovery remains byte-identical: SELECT/lock/SET only, no DML/append/resend. |
| `PA49-RR-A-01` — medium | §7.5 explicitly names PostgresContainerIT's two all-resolved assertions: `info().all()).hasSize(21)` becomes 22, and the ordered exact filename list becomes V001–V022 by appending only `V022__operations_trial_policy_drafts.sql`. Applied target remains 013 with 13 applied and five migrations executed in its staged initialMigration setup. Its V006 50-check/old guard assertions retain target006 schema semantics on the target013 database; latest V022 checks are independent. The misleading statement that this shared database remains target006 is removed. No target advance, global count replacement or weakening of historical schema assertions. |
| `PA49-RR-A-02` — medium | §§7.5/9 explicitly reconcile EvidenceRole's FROZEN docs14/docs15 whole-file assertions into pre-PA49-overlay-prefix assertions. Retain original historical full raw/LF digest pairs verbatim; apply them to the exact raw prefix before the unique `<!-- PA49 CURRENT OVERLAY -->`, including original trailing bytes, with existing raw-or-LF acceptance and mandatory LF match. Independently pin the complete separator/suffix digest and reject prefix/suffix tampering or missing/duplicate markers. Other FROZEN files still use full-file hashing. README/runbook retain pre-marker **21**/**450** plus **20**/**449**/**92** statements and append a separate current PA49 **22**/**450** overlay before the single PA36 marker. Historical body bytes and exactly four Java consumers remain unchanged. |

## Earlier Findings And Scope Preserved

- `PA49-PR-A-01`: all exact future implementation allowlists and closed-oracle protections remain; this fix only tightens the two identified ledger omissions. Nine new production Java, ten new test/support Java, one V022 migration, thirteen existing source/config/docs and sixty-one existing test/support paths remain exact.
- `PA49-PR-A-02`: the user's 2026-12-03 bounded V022 confirmation remains binding; §5 is unchanged, including the no-audit/Outbox-grant rule and application rollback retaining V022.
- `PA49-PR-A-03`: login reset before the post-lock IAM authority reread and entitlement re-entry/witness proof remain intact. The append-phase correction does not bypass authority or use another connection.
- `PA49-PR-A-04`: named NOT VALID draft-shape check, retained default, legacy census, read-only pseudo-draft handling and PA44/activation preseed021→022 strategy remain unchanged.
- `PA49-PR-A-05`: independent M1 evidence/disposition before M2 behavioral acceptance remains; exact unchanged append-capability evidence supplements, not replaces, the +4/450 oracle.
- `PA49-PR-B-01`: bounded operation-specific no-write recovery, fault outcomes, zero duplicate facts and uncertain-connection quarantine remain unchanged.
- `PA49-PR-B-02`: canonical OpenAPI three-field create request, rejection of every enabled token, server-forced false/null and docs15 append-only correction remain unchanged.
- `PA49-PR-B-03`: eleven-key persisted audit schema, canonicalization, transition pairs, public redaction/read-back and no request-ID dedupe claim remain intact; only its append-role sequencing is corrected.

## Static Validation

| Check actually performed | Result |
| --- | --- |
| Full tracked-file before/after SHA256 inventory and exact two-path authored scope | PASS: 2,787 other tracked files unchanged; one modified cumulative plan and this sole new authored report. Includes immutable V001–V021, Control, both review rounds and fix-1. Pre-existing `.codex` excluded and untouched. |
| Input hashes, revised plan hash/bytes/lines and frozen raw/LF digest values | PASS: exact values above; docs14/docs15 actual full-file raw/LF bytes agree with retained EvidenceRole constants. |
| Unchanged sections against input plan | PASS: §5 V022/legacy/rollback, §6.3 recovery, §§7.1–7.4 path sets and §8.1 allocation are byte-identical. |
| Path existence, duplicate and enrollment ledger | PASS: 9 production, 10 test/support plus 1 migration, 13 existing source/config/docs, 61 existing test/support; exactly 19 new Java files; no path-set growth. |
| Independent inventory scan, POM XML parse and arithmetic | PASS: baseline Java359/253, resources24, migrations21, unit145/1304, IT54/826, annotation lines2131, POM54. Proposed Java368/263, resources25, migrations22, unit151/1360, IT57/856, total208/2216, annotation lines2217, POM57; 56+30=86 new methods; latest manifest393, historical-projection variants388/389. |
| ACL/graph ledger | PASS static reconciliation: monitored450+0=450, customer92, entitlement column delta+4, seven logins/twelve memberships/eight Operations SET edges; IAM existing append rights retained, entitlement runtime Outbox EXECUTE remains absent. No runtime ACL test claimed. |
| Hash-boundary and marker/consumer proof | PASS: in-memory raw/LF append simulations preserve original prefix digests; prefix/suffix tampering changes independent digests and duplicate marker is detected. Existing README/runbook have one PA36 marker, four Java consumers and matching frozen historical-body digests; simulated PA49 insertion retains all of these and the old 21/450 statements. No protected file was edited. |
| RR ledger/source reconciliation and stale-claim scan | PASS: both existing PostgresContainerIT all-resolved assertion sites and exact V001–V021 source filename list inspected; explicit 22-resolved/13-applied ledger; invalid entitlement-Outbox statements removed; IAM revocation/atomicity/recovery/M1 obligations consistent. |
| Whitespace, final newline, balanced Markdown fences and `git diff --check` | PASS for both authored paths; final scope and hashes rechecked after report creation. |

The initial static annotation scan used substring matching and counted 2,169 lines by including `@TestInstance`/other longer tokens. Correcting the checker to the exact `@Test` token yields the preserved 2,131 baseline; no repository/test change was made to fit the scan. These are static checks and in-memory demonstrations, not execution of the planned Java hash tests, migration, ACL or transaction suites.

## Residual Risks And Stop

- Backend/Database/Security: actual role-handoff, privilege-revocation, atomicity, commit-ack and clean-pool evidence remains implementation work. No new grant is authorized if a handoff fails; stop for Controller/user scope adjudication instead.
- Data Integrity: NOT VALID legacy pseudo-drafts, real-data census and separately approved cleanup/validation remain open obligations; historical fixtures do not certify production data.
- IAM/transaction: post-read authority revocation is not leased away; bounded recovery may return stale/conflict/503 after an original commit, never resend or promise durable exactly-once success.
- Controller/test/docs maintainers: independent M1 custody/disposition, fixture isolation, actual V022 checksum/latest overlay hashes and all behavioral, packaged-JAR and hosted gates remain unexecuted. Windows gitdir access and CRLF/LF distinctions remain explicit environmental limitations.
- All earlier residual owners/destinations remain; no scope expansion or new acceptance claim. Fresh independent plan review and Controller disposition are still later gates, not actions performed here.

Stop after these two documentation paths and static validation. No implementation suites, Maven/npm/Docker/PostgreSQL execution, source/test/migration/config/OpenAPI/README/Control edit, subagent/reviewer dispatch, staging, commit, push, PR, merge, approval, ready action, reviewer request, external comment or issue mutation occurred. **Plan acceptance is not claimed.**
