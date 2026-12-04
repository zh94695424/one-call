# PA49 Operations Trial-Policy Write — Plan Fix 5

## Custody And Gate

- Task: `pa49-trial-policy-write-plan-fix5-gpt-20261204-01`; date: December 4, 2026. Provider/runtime: OpenAI / Codex CLI / GPT; serving model/tier not independently attested.
- Worktree: `/mnt/c/Users/Administrator/.codex/worktrees/pa49-next-work-unit/codex-call`; branch: `codex/pa49-next-work-unit`.
- Read-only resolved input HEAD: `9b0084f7194d4a08a0d7d9aaa29d96c2cf1e639a`. Existing dirty implementation is not represented by HEAD, a clean tree, or a tested SHA. Original planning baseline remains historical.
- Gate: documentation-only plan correction. Exactly two authored repository paths: the cumulative plan and this new record. Fixes1–4, Control, reviews, implementation/M1 reports and all dirty implementation/source/test/fixture/migration/contract/config/docs bytes remain unchanged from entry.
- Inputs: PA49 Control checkpoint through the fix-5 instruction; cumulative accepted plan/fixes1–4; initial, repeat and targeted A/B review records through `plan-review-20261204-084015.md` / `plan-review-20261204-084100.md`; cumulative implementation and M1 records including `PA49-IMPL-FIX1-BLOCK-01`; direct V004/V006/V022, new schema/lifecycle/role tests, write/activation/shared provisioning fixtures and repository append implementation.
- Git's Windows gitdir is accessed read-only via `/mnt/d/codex-call/.git/worktrees/codex-call30` with an explicit worktree; no `.git` or Git configuration repair. No subagent/reviewer or external action occurs.

## Raw-Byte Integrity

| Artifact | SHA256 |
| --- | --- |
| Input cumulative plan, 137,189 bytes | `fab88a8d408ac38147f48e2cd73b9b047ec3fc9b3ab6c962ac96dd5955981815` |
| Revised cumulative plan, 147,273 bytes / 701 lines | `d3a4ba6c324a2d0e0168848376c979def5465b0925d1fb0ab61d476e1e839999` |
| V004 historical source | `8d03b32814baf9a9a812e89d3f56f666a5fb025fc518ab92d454fdcf6f5ea030` |
| V006 historical source | `7a30ab8a97ad4062918a58dbcfcab97580fdca5752b939dd56c484c425a0a09d` |
| Dirty draft V022, preserved unchanged, not accepted | `423595eff84aaa09c81fe4dc5f446e51931d4b80edddc90a688e6f3db2f86302` |
| Entry inventory of 2,820 tracked/untracked nonignored regular files, local `/tmp/pa49-fix5-entry.json` | `b5d1b7f4b5b5feefdfc8a925b2181461b4db621a239a31272024385a4959c8ac` |

This record's own final raw SHA256 is reported after writing, not embedded recursively. Input plan bytes were independently recovered read-only from HEAD and matched the entry hash. No historical digest or current dirty source pin was refreshed to represent a repaired implementation.

## Corrections For Re-Review

| Closure target | Source-backed correction in cumulative plan |
| --- | --- |
| False entitlement-Outbox absence / IAM-only append premise | §§1/2/5.2/6.1/6.2/7 M1/8.2/10 now acknowledge V004's explicit entitlement runtime platform USAGE, Outbox EXECUTE, audit USAGE and audit append EXECUTE. V006's additional owner grant does not revoke runtime rights. Both PA49 appends stay under `entitlement_metering_role` with owner DML on the same enlisted physical connection/transaction/witness. No IAM switch for appends, fallback, new privilege, privilege removal or predecessor edit. IAM's independent historical rights stay intact. |
| IAM authority closure retained | §6.1 step5 remains byte-identical: entitlement campaign lock → login reset → IAM current ACTIVE ADMIN reread → entitlement owner reread, with connection/PID/transaction/login/settings witnesses. Initial authority read, waiting demotion/disable403, clean restoration and no authority-lease claim remain. |
| UPDATE plus DELETE guard coverage | §§5.2/5.3/8.2 explicitly reenroll the existing named trigger as row-level BEFORE UPDATE OR DELETE on the same invoker guard. V006 enrolls only UPDATE; V022's DELETE function branch alone cannot enforce DELETE. Require catalog event/binding checks, privileged-owner DELETE rejection for draft/published/legacy shapes, runtime ACL denial separately, positive draft/publication/disable controls, and failed-upgrade restoration of the predecessor trigger definition/event mask. No new trigger identity or ACL expansion. |
| Lifecycle wrong column | §8.2.1 specifies `entitlement_grant.granted_units`, retaining policy `granted_seconds` and unchanged V006 mapping to grant/balance units, exact amount/policy/H/consent/expiry/replay and zero duplicate facts. No issuance/parser modification or SQL policy seed replaces real HTTP producer-to-activation proof. |
| ACL restore ordering | §§8.2/8.2.1 require canonical complete exploded ACL maps including routine, grantee/PUBLIC, actual grantor, privilege and grantability, with correct null/default handling. Exact before/after equality remains; incidental `proacl::text` order is not an oracle. Effective denial/restoration checks and finally restoration remain mandatory. |
| psql status versus grant-option aggregate | §8.2.1 distinguishes initial process exit3 from a SQL count. Capture stdout/stderr/status; later queries were not reached in the reported failure. The activation fixture creates a temporary login/two SET memberships after base provisioning, which violates PA25's exact graph during a later check. Probe the pristine graph before temporary memberships or on a pristine isolated existing fixture; separately retain activation proof and full membership semantics. Keep450/customer92/7–12–8, exact four non-grantable owner-issued UPDATE tuples and zero unexpected/grantable tuples; do not weaken topology or reinterpret exit3 as three grant options. |
| Actual grantors and atomicity | Revoke/restore entitlement audit EXECUTE as `audit_owner`, Outbox EXECUTE as `platform_reliability_owner`, never nonexistent `platform_owner`; column UPDATE grantor remains `entitlement_metering_owner`. IAM EXECUTE stays true but is not a fallback. Require actual entitlement append witnesses, audit denial for all four writes, Outbox denial for publish/disable/retirement, exact canonical restoration and zero partial policy/audit/Outbox/grant/balance/issuance effects. |

These are author-level plan corrections proposed for targeted A/B re-review, not reviewer closure or acceptance. `PA49-IMPL-FIX1-BLOCK-01` has a specified plan disposition; dirty implementation and all six runtime failures remain unrepaired by this task. Historical fix-2/Control/review IAM-only statements remain immutable evidence and are explicitly superseded only on this premise; no prior closure is silently dropped.

## Preserved Closures And Static Checks

Only static scope/hash/arithmetic validation ran; no application, contract or database suite ran.

| Check actually performed | Result |
| --- | --- |
| Entry-to-exit raw SHA256 inventory and exact authored scope | PASS: cumulative plan modified, this sole new repository record; all 2,819 other entry files unchanged, no removal. Includes fixes1–4, Control/reviews/reports, dirty implementation, V001–V021 and draft V022. |
| Exact preserved cumulative sections | PASS: §§7.1–7.5.3 entire path/compatibility/history ledger, §6.3 recovery, §§4.2–4.4 metadata/OpenAPI/activation contract and §8.1 test allocation remain byte-identical to the input. §6.1 authority step5 also unchanged. |
| Future path union | PASS: nine new production + ten new test/support + one migration + sixteen existing production/config/docs/API + sixty-six existing tests/support =102 distinct paths, no duplicates or growth. These are future implementation paths, not this task's edit authority. |
| Test/count arithmetic | PASS: six unit classes/56 methods; schema8+lifecycle14+role8=30 IT methods. Unit145/1304→151/1360, IT54/826→57/856, total208/2216, annotations2131+86=2217, POM57. Current three IT source token counts are8/14/8; no execution or success inference. |
| Source/resource/ACL arithmetic | PASS: production359+9=368, test253+10=263, resource24+1=25, migration21+1=22, latest manifest368+25=393; monitored450+0=450/customer92, independent entitlement +4, graph7/12/8 unchanged. These preserved allocations are not a fresh full-source/XML acceptance claim. |
| Markdown and scoped whitespace | PASS: final newlines, balanced fences, no trailing whitespace and scoped Git whitespace check. Raw hashes independently protect line-ending custody. |

Preserved original closures: exact allowlist (`PA49-PR-A-01`); explicit bounded V022 confirmation (`PA49-PR-A-02`); IAM post-lock authority (`PA49-PR-A-03`); NOT VALID legacy census/default/INSERT invariant (`PA49-PR-A-04`); independent M1 disposition (`PA49-PR-A-05`); bounded operation-specific no-write recovery (`PA49-PR-B-01`); server-forced draft shape with confirmed metadata extension (`PA49-PR-B-02`); exact stored/redacted audit facts (`PA49-PR-B-03`); resolved22/applied13 inventory and historical overlay closures (`PA49-RR-A-01`, `PA49-RR-A-02`, `PA49-RR2-A-01`). `PA49-RR-B-01` retains same-transaction/no-new-append-privilege closure with its factual append-role premise corrected by V004. Historical digest raw/LF constants, prefix/suffix/current+strict-inverse protocols, all sixteen YAML owners and both IVR historical exclusions remain byte-identical in the ledger.

## Residuals And Stop

- Controller: targeted independent A/B plan re-review and disposition are next, not dispatched or claimed here. Prior acceptance does not accept this revision or authorize implementation resumption by this author.
- Backend/Database/Security/Test: apply the reviewed role/trigger/fixture corrections later; rerun fresh focused56/56 and PostgreSQL30/30 with zero failures/errors/skips, then full151/1360 +57/856, M1/M2, packaging/firewall/contract and hosted gates. Previous24/30 and56/56 are historical observations only. No failing test is marked repaired or skipped.
- Data Integrity: real-data legacy census/NOT VALID validation ownership, role-wide +4 amplification, fresh/upgrade/failed-upgrade guard and ACL proof, unchanged issuer and application rollback retaining V022 remain required; no automatic down migration.
- IAM/transactions: post-read authority can still change; physical witness/restoration, real committed-ack loss, bounded no-write reconciliation, zero duplicates and connection quarantine require runtime proof. Conflict/stale/503 remains possible; no resend or durable exactly-once request guarantee.
- API/Entitlement/Product: preserve metadata-bound S/H/P and unchanged activation fail-closed behavior. Accepted `PA49-CUSTOMER-DISCOVERY-01` remains nonblocking producer-side scope, destined for later customer consent-requirements projection/API work; this task does not add discovery.
- SRE/Platform: production credentials/providers, operational monitoring/retention/scale, deployment and live acceptance remain deferred. Source reading/static arithmetic is not effective database evidence or readiness.

Stop after these two documentation paths and static checks. No source/test/fixture/migration/config/OpenAPI/report/Control edit, build/suite/generation/database/container execution, agent/reviewer dispatch, stage/commit/push/PR/merge/approval/reviewer request or external action occurred. **No plan acceptance, runtime repair, M1/M2 acceptance, production readiness or live acceptance is claimed.**
