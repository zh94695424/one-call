# PA51 IVR inbound resolve foundation — cumulative plan fix 1

Status: **READY FOR PLAN REVIEW** — planning disposition only; not accepted, approved, implemented or production-ready.

- Date: 2026-12-14.
- Runtime/provider: Codex CLI / GPT.
- Task/runtime label: `pa51-inbound-resolve-plan-fix1-gpt-20261214-01`.
- Work unit: `PA51-ivr-inbound-resolve-foundation`.
- Starting commit: `bcdc7c18fb7d293eaedccbd36d6c689d4afafeae`.
- Joint authority: complete “PA51 IVR inbound resolve foundation - goal confirmed” and “PA51 renewed scope confirmation - minimal callerless rejection schema” in `docs/gateflow/project-execution-control.md`. Historical PA50 material does not authorize a broader feature.
- Current gate remains `plan`. No production source, test, migration, docs14, provisioning script, build/CI or Controller file is authored here.

## 1. Cumulative B1 disposition

| Item | Initial state | Disposition in revised plan |
| --- | --- | --- |
| `PA51-PLAN-B1` | BLOCKED: normal authenticated callerless `REJECT / CALLER_UNTRUSTED` required a frozen decision; V005 allowed a callerless session but required three non-null caller fields on the call parent; decision call/session FKs are immediate. | Resolved in plan through exactly user-authorized V024, not a sentinel, invented HMAC, missing parent, unfrozen response or conversion of a domain rejection into an authentication/dependency error. Implementation proof remains pending S1. |
| Scope | V001–V023 immutable; no schema change had been authorized. Original plan correctly stopped. | V001–V023 remain byte-for-byte immutable. Only exact V024, directly necessary call-record docs14 errata and strict current migration inventory lockstep enter the proposed implementation allowlist. No ACL or runtime identity expansion. |
| Plan readiness | Original artifact 74,664 bytes, SHA256 `318555dba9df0db0aced459563dd87955ac304674557252ef1278307ce55ca29`; conditional trusted-caller design but no callerless acceptance implementation. | Revised artifact specifies complete SQL, callerless transaction/replay, exact file/method inventories and validation commands. No confirmed behavioral decision remains unresolved. Status is READY FOR PLAN REVIEW, not implementation authorization. |

The revised plan preserves the original trusted-caller operation, strict body/authentication boundary, seven-action ordering, replay-before-effects, current binding/access identity, no fake account, total owner/advisory/row order, database-time task deadline, conditional same-task claim, reciprocal link, one balance reservation, pre-savepoint call, category-2 savepoint rollback versus category-3 whole rollback, encrypted frozen payload, redaction, audit/Outbox registry and bounded uncertain-commit recovery. There is no second slice, new policy, security algorithm or telephony capability.

## 2. Exact V024 checksum witness

The **only authoritative complete SQL fence** is revised plan §2.1. This artifact deliberately references that one fence rather than creating a second potentially divergent SQL source.

| Property | Exact value |
| --- | --- |
| Filename | `V024__ivr_callerless_rejected_call.sql` |
| Future implementation path | `backend/src/main/resources/db/migration/V024__ivr_callerless_rejected_call.sql` |
| Encoding | UTF-8, no BOM, LF only, exactly one terminal LF after `RESET ROLE;` |
| Fence/file size | **529 bytes** |
| Signed Flyway line CRC32 | **-286515914** |
| Unsigned CRC32 | **4008451382** |
| LF SHA256 | `5e2f224d9bbae17532e4722fc08fdd31e2269e57d345c680202f64e4eb8ae006` |
| History tuple | `024 / V024__ivr_callerless_rejected_call.sql / -286515914 / ivr callerless rejected call` |
| Installation | rank24, SQL, success true; fresh24, upgrade023→024 executes1, repeat executes0 |

CRC is incremental UTF-8 line content without newline bytes, matching the existing repository Flyway checksum tests; SHA includes the exact LF bytes. The witness was recomputed from the actual plan fence, not from a separately formatted approximation. All23 predecessor signed checksums in the new read-only plan inventory were independently compared to current PA25 `expected_history` and match.

### Schema accounting

- Clear only `caller_ciphertext`, `caller_number_hmac`, `caller_masked` NOT NULL attributes on `ivr.call_record`.
- PostgreSQL16 represents these as `attnotnull`, not named CHECK constraints: **zero named constraints dropped or recreated**.
- Add exactly `ck_call_record_caller_shape` (nonnull count0 or3) and `ck_call_record_caller_presence` (nonnull count3 unless REJECTED), both validated.
- Preserve original three non-null format CHECK definitions; SQL NULL semantics already allow absent operands. Preserve status, terminal/time, authoritative-seconds, party/terminal guards, indexes, FKs, owner/search_path/function identities and all452 monitored ACL tuples.
- No table, column, index, role, grant, security-definer function, caller sentinel or broad nullable-call lifecycle is added. Existing non-null rejected callers remain valid and unchanged.

### Callerless application accounting

A verified callerless observation still has authenticated service/call/access/node/protocol/entry facts and a real session UUID. Insert a rejected untrusted-caller session and its already-terminal REJECTED call with all caller parties NULL, actual access mask/node/protocol, no task/subject/callee, null start/recording/usage facts and database ended_at. Freeze `200 REJECT / CALLER_UNTRUSTED` with that same call/session, zero balance snapshot, UNREGISTERED/NONE, explicit null reservation fields and encrypted/redacted decision evidence; append only the registered sanitized decision audit. No subject/task/usage write or synthetic canonical-caller lock.

Fingerprint preserves existing keys with explicit null caller/subject/binding identity and the transient authenticated access HMAC; raw invalid caller material and access HMAC are not persisted. Same identity returns the stored first decision; callerless↔trusted or other changed immutable identity conflicts before disclosure. Missing verifier capability, invalid credentials and absent required authenticated/crypto inputs remain non-domain 4xx/5xx with no business effects. Concurrent unique losers roll back wholly before one bounded read-only reconciliation; no new callerless mutation retry is invented.

## 3. Exact change and evidence map

Only these two repository paths are authored by this task:

1. `docs/gateflow/pa51-ivr-inbound-resolve-foundation-plan.md` — revise blocked plan, preserve correct original behavior, add exact V024/errata/current-inventory/schema evidence and resolve B1 in plan.
2. `docs/gateflow/pa51-ivr-inbound-resolve-foundation-plan-fix-1.md` — this cumulative record.

Revised plan artifact: **121,475 bytes**, SHA256 **`b3f14d5594da6e0def64083a61c555f532963f380d2b4eaad9aa1a85c1143f57`**. This record's own byte/hash witness is reported externally in the completion report to avoid self-referential hashing.

The proposed S1 allowlist is now the exact **112-path** union in plan §7, not the original conditional52. Of these,42 are new files:26 production Java, one V024 resource,15 test/support files (13 test classes and2 helpers). Remaining70 paths are exact existing behavior/current-inventory/support/documentation edits, not general authoring permission. The enlargement is predominantly existing strict inventory consumers; no additional product behavior is authorized.

- Current full-chain consumers advance23→24; targeted historical migration evidence stays at its original target/count/hash. Latest-from-prefix arithmetic is explicit, including014→latest10,015→latest9,016→latest8,017→latest7 and019→latest5 where those exact current helpers apply.
- PA25 changes only its expected-history tuple and count. Its452 ACL oracle, identity graph, slots, grantors and privileges do not change. Current backend README/runbook boundaries describe V024 while preserving their historical overlays.
- Current physical name/history/JAR checks require original23 plus V024 and exact source/JAR resource equality. Frozen prefix/currentPins/manifest evidence is reconstructed first through a strict finite PA51 inverse before unchanged PA50→PA49→older checks. No old expected checksum/hash is replaced with a convenient current value; no directory exemption is allowed.
- Docs14 changes only call-record caller presence/immutability/lifecycle and related resolve/lock/validation errata. Its original exact LF bytes are recovered before historical hash checks. The payment T-S2-03 validation row remains untouched; callerless assertions attach to IVR call/replay/parent assertions instead.
- Current totals: Surefire168 classes/1478 methods; Failsafe65/944; total233/2422; annotation lines2423;65 POM includes;419 production Java/27 resources/446 main files;291 test Java. All existing method names remain; delta is9 unit classes/54 methods and4 IT classes/40 methods.

## 4. Validation and evidence status

Plan-gate checks performed successfully:

- Recomputed the single SQL fence's529 bytes, signed/unsigned lineCRC and LF SHA256.
- Verified112 unique S1 allowlisted paths,42 future new files and28 production Java paths (26 new plus2 modified).
- Verified exact54 unit/web/architecture,30 behavioral IT and10 schema IT method identities; arithmetic and Markdown fences are consistent.
- Independently scanned existing tests for literal23 migration/history/name/version-sequence pins, current393/276 Java inventories and resource26 counts; every directly affected literal consumer has an exact mapped path. Read default-discovery, targeted-prefix and historical helper consumers separately; do not mechanically update all old literals.
- Recomputed all23 migration checksum/hash witnesses and compared their signed checksums to current PA25 history tuples.
- Used only the required managed-worktree Git environment for read-only status/diff checks. Pre-existing untracked `.codex` is not authored or altered by this task. Final diff/path/hash checks are returned with the completion report.

Implementation validation is **NOT RUN**, intentionally: production source/tests/V024/docs14 are not implemented at the plan gate. Plan §§8–9 contain the exact future methods and commands, including dedicated `IvrCallerlessRejectedCallSchemaIT`, full unfiltered Maven container verification, OpenAPI, actual CI inventory/JAR/firewall blocks, helper tests and raw-byte predecessor migration comparison. Tests must cover callerless service acceptance and restart replay, both race directions, all6 partial-null combinations, non-REJECTED non-null enforcement, original non-null caller formats/existing rejected rows, terminal times/immutable guard, exact ACL/index/FK equality, real decision parents and transactional migration/application faults. No skipped Docker test, fabricated green aggregate or weaker inventory gate is allowed.

## 5. Decision trace and residual owners

| Decision/risk | Authority or remaining owner/destination |
| --- | --- |
| Exact nullable terminal call parent, atomic presence, unchanged formats/ACL and narrow docs14 errata | Renewed minimal V024 authorization; plan §§2.1–2.2/7.5/8.4. No schema alternative remains open. |
| Real callerless session/call/decision, no synthetic identity, auth errors separate from normal rejection | Renewed authorization plus original trusted-input/frozen-decision success signals; plan §2.3. |
| Null caller fingerprint and skipped nonexistent caller lock, unique-race read-only recovery | Necessary application of original immutable replay/global-order rules to the authorized absence case, not new security/policy/lock infrastructure. |
| Exact migration/current inventory, inverse registry and dedicated schema tests | Explicit renewed lockstep/immutability requirement plus original unit/PostgreSQL16/JAR/firewall success signals. |
| External verifier, credentials, node/line attribution, algorithms/nonces/windows | IVR/Security/Platform → Q7/Q15/Q25 deployment contract; absent capability fails closed. Not a plan blocker or production readiness claim. |
| Compatible keys/ciphers, approved consent/prompt/allocation/bounds/cutoff and exact-three-role external LOGIN | Security/Database/SRE and Product/Finance/Entitlement → deployment/approved owner configuration. No production provisioning or arbitrary defaults in PA51. |
| Migration lock duration/data scale, transaction fault and inverse-maintenance complexity | Database/Backend/CI → S1 PostgreSQL16 and strict predecessor/tamper evidence, then deployment migration review. No automatic down migration; retain V024 on application rollback. |
| Real switch single B-leg persistence/redial safety and cooperating external writers | IVR/Telephony → Q28 real-line acceptance; module owners → release integration gate. Backend frozen decisions alone do not prove these. |
| Inherited protocol/acceptance frozen-input failures and crypto retention/uncertain commit | Existing Protocol/Data/Acceptance work units; Backend/Database/Security/SRE → bounded reconciliation/key-retention evidence. Preserve actual failures and owners, never weaken gates. |

**Blockers/open questions:** none for the confirmed implementation behavior after this plan fix. External deployment prerequisites and implementation/test evidence remain pending with the owners above. No approval, review dispatch or later gate transition is performed here. Stop after these two plan-gate artifacts; no subagents, staging, commit, push, PR, issue or other external mutation.
