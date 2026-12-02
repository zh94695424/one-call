# PA46 — Final Bounded Plan-fix 4

- Task: `pa46-plan-fix4-gpt-20261130-01`.
- Role/runtime/provider: final bounded Plan-fix 4 author / Codex / `gpt`.
- Work unit/date: `PA46-operations-audit-access-event-foundation` / 2026-11-30.
- Gate: `plan fix 4`; author closure only, not implementation, independent acceptance or production readiness.
- Workspace: `/mnt/c/Users/Administrator/.codex/worktrees/pa46-operations-audit-access-event-foundation/codex-call`.
- Authority: Control's PA46 accepted goal, user decisions **1A/2A**, final-round re-review adjudication and `plan fix 4` dispatch; Gateflow/planreview instructions. The explicit bounded dispatch overrides automatic gate advancement and review-artifact creation.
- Exactly two authorized writes: `docs/gateflow/pa46-operations-audit-access-event-foundation-plan.md` and this new fix-4 artifact. All source/test/schema/docs changes described below remain **planned implementation obligations**.
- Completion: **no blockers or new user policy decisions**; stop before another independent plan re-review, owned by the Controller.

## 1. Inputs, Provenance And Metrics

Inputs are the cumulative fix-3 plan, immutable fix-1/fix-2/fix-3 records, both submitted final-round reviews below, Control PA46 and the Gateflow/planreview instructions. Direct evidence covers the exact proposed V021 table/function/CHECK, lifecycle mapping, docs/14 amendment, fresh-DB tests and prior fix-3 source/CI/POM/OpenAPI facts. V021 is still a proposed new migration, not an implemented file. Review A's `pass-with-risks` and Review B's `fail` are preserved as submitted; Control accepted B3-F1's concrete counterexample despite A's no-material-finding conclusion. This author disposition is not a fresh independent review.

Invocation preflight: ordinary Linux Git cannot resolve the existing Windows-style `.git` pointer. Read-only commands use `GIT_OPTIONAL_LOCKS=0 git --git-dir=/mnt/d/codex-call/.git/worktrees/codex-call28 --work-tree="$PWD" ...`, without editing metadata. Branch is `codex/pa46-operations-audit-access-event-foundation`; invocation HEAD is `9652358f6ee3fa84644dd233930b528e558d0de7`. Initial status contained only the pre-existing untracked `.codex`, outside task ownership; there was no inherited dirty plan patch.

These artifacts are already UTF-8/LF in this workspace, so raw and canonical-LF identities coincide. No frozen CRLF file was normalized.

| Input/output | Bytes / physical lines | SHA256 |
| --- | --- | --- |
| Cumulative fix-3 input | 176,104 / 1,045 | `294092ab7cc3b722af783601ede34a9c1b4dc3fb13c62251d360bc6f851cf9fc` |
| Unchanged fix-1 record | 31,494 / 215 | `01c02ca28236d1c97c2c791b27b64dffde977211b25f1a826526b673ba8e31a8` |
| Unchanged fix-2 record | 41,786 / 341 | `7c4f0fb58583b92082759295d9c503b931e983c2040bdf4b8b31b940d425889d` |
| Unchanged fix-3 record | 21,765 / 169 | `006c42712f9ba7fe5fd67f460db2d209319d31adc7e82117361e89c72eedbbd6` |
| Final-round A `docs/reviews/plan-review-20261130-210037.md` | 13,835 / 102 | `e00f8bedc4a3437bf3250dc4525ef20d675ebcfa27b9e96a59ed2b0e967fde7c` |
| Final-round B `docs/reviews/plan-review-20261130-210444.md` | 22,096 / 161 | `186cb9c4937fb06851fa36395c9c0cf8f8549da510f8d1d803d6b4c5849e349c` |
| Corrected cumulative fix-4 plan | **185,451 / 1,073** | **`f5aacc45b030dc1a1816203b9baf22b87abdb10bad7f53e70306fca371d39cb0`** |

The corrected plan has **926 nonblank lines**, no BOM/replacement characters, and a delta of **+28 physical lines / +9,347 bytes** from fix-3. This report's independently recomputed bytes, physical/nonblank lines and SHA256 are emitted in task completion after writing; its own full-file hash is intentionally not embedded in itself. None of these document metrics is an implementation/test aggregate.

## 2. Accepted Finding Closure

| Finding / disposition | Root cause | Exact plan correction / proof obligation | Plan anchors |
| --- | --- | --- | --- |
| Final-round B **B3-F1**, medium; **accepted / 已修复 (plan-level)** | Nullable success reason plus an OR-based CHECK admitted SQL UNKNOWN for denial+NULL, permitting an invalid direct owner INSERT that would then be append-only. Function validation alone did not establish table integrity. | Wrap the entire unchanged three-branch allowed-shape expression with `IS TRUE`; preserve nullable success, every domain check and the function's explicit denial+NULL rejection. Add two dedicated fresh-DB PG16 direct-owner negative cases with exact SQLSTATE/constraint, savepoint recovery, no row/content delta, valid direct/function controls and unchanged immutability. Synchronize the planned docs/14 dictionary and closure check. | §3.2, §3.2.1, §3.3, §11.2, §12.3, §12.8, §14.1.1, §15 |
| Final-round A implementation notes; unchanged | Exact Flyway datasource/locations wiring and aggregate report totals require implementation follow-through, not another policy choice. | Retain fixture/upgrade precedents and target-020/current-021 choreography; implementation remeasures CI/method totals from actual reports. A's conclusion does not override accepted B3-F1 or independently accept fix-4. | §5.3.2/§5.3.3, §12.7, §14.1.1 |

Chosen exact lifecycle constraint, expanded (the same text is in the planned V021 DDL):

```sql
CONSTRAINT ck_audit_access_event_lifecycle CHECK ((
    (action_code = 'AUDIT_READ' AND actor_type = 'EMPLOYEE' AND actor_id IS NOT NULL AND reason_code IS NULL)
    OR (action_code = 'AUDIT_READ_DENIED' AND reason_code = 'UNAUTHENTICATED' AND actor_type = 'SERVICE' AND actor_id IS NULL)
    OR (action_code = 'AUDIT_READ_DENIED' AND reason_code IN ('FORBIDDEN','VALIDATION_FAILED','CURSOR_INVALID','CURSOR_FILTER_MISMATCH') AND actor_type = 'EMPLOYEE' AND actor_id IS NOT NULL)
) IS TRUE)
```

This is the `CHECK ((<existing allowed-shape expression>) IS TRUE)` option, not an alternative explicit-non-null rewrite. For both accepted counterexamples the old inner expression is UNKNOWN; `UNKNOWN IS TRUE` is FALSE, so the total CHECK rejects them. Success still satisfies its first branch with NULL reason. No arbitrary action/reason/actor/object, new lifecycle, grant, role or trigger relaxation is introduced.

On the shared valid trace/time/fingerprint and function-supplied object `AUDIT` domain, table and function admit exactly **six** lifecycle classes: one success (EMPLOYEE/non-null actor/NULL reason), one SERVICE/null-actor/UNAUTHENTICATED denial, and four EMPLOYEE/non-null-actor denials (FORBIDDEN, VALIDATION_FAILED, CURSOR_INVALID, CURSOR_FILTER_MISMATCH). Crossed actor/reason shapes, missing actor for an employee, SERVICE with actor, success with a reason, denial without a reason, and arbitrary/null action/actor codes remain rejected. Direct arbitrary-object INSERT is separately rejected by its unchanged object CHECK; the function has no object parameter. Historical unqualified parity claims are superseded by this explicit common-domain reasoning and the paired implementation proof.

## 3. Direct-owner Negative And Positive Proofs

All cases belong to the already planned `OperationsAuditAccessEventRoleLeastPrivilegeIT`; no new implementation path/class or slice is added. Each dedicated negative starts a fresh PostgreSQL 16 database, migrates through V021, provisions the existing fixture, and uses an owner-capable connection with autocommit off and `SET LOCAL ROLE audit_owner` verified by `current_user`.

| Direct INSERT negative | Valid surrounding fields | Exact result and recovery |
| --- | --- | --- |
| `AUDIT_READ_DENIED`, `SERVICE`, NULL actor, NULL reason | Fresh PK/trace UUIDs, valid timestamp, literal object AUDIT, valid 64-lowercase-hex fingerprint | `23514`, server constraint `ck_audit_access_event_lifecycle`; rollback to/release savepoint; recovered query proves zero row delta and identical full seeded-row contents. |
| `AUDIT_READ_DENIED`, `EMPLOYEE`, non-null actor UUID, NULL reason | Same independently valid surrounding fields and fresh identity | Same exact `23514`/constraint and savepoint/no-delta proof, in its own fresh database. |

The plan includes the exact prepared INSERT and parameter matrix. It must hit the table directly, never substitute an append-function call, uniqueness error, generic message assertion, trigger disabling, or newly granted runtime write privilege. Assert both the driver's SQLSTATE and server constraint name before rollback; only query row/content deltas after recovery, so an aborted transaction is not accepted as proof.

Retained positive controls seed valid direct success with NULL reason, valid SERVICE denial and all four valid EMPLOYEE denial reasons. Pair all six admitted lifecycle classes through the function with distinct identities. Retain both function denial+NULL negatives as **`P0001 AUDIT_ACCESS_ARGUMENT_INVALID`**, with savepoint recovery/no delta, rather than expecting the direct-table error from the function. Keep every prior invalid action/actor/object/reason/fingerprint and null trace/time control.

After each dedicated owner-INSERT negative, owner UPDATE/DELETE/TRUNCATE of the valid seeded rows still must fail **`P0001 AUDIT_APPEND_ONLY`**, with separate savepoints, recovered unchanged count/full contents and both triggers enabled. Runtime direct writes remain **42501**, not trigger errors. Finally roll back the outer transaction, restore role/autocommit and close the fresh fixture. Invalid immutable rows must never be admitted, while valid immutable rows remain protected.

At implementation, docs/14 §4A.1 must contain the full identical expanded total predicate, nullable-success/non-null-denial explanation and all six lifecycle classes; §10.6A records the unchanged function error. New docs/14 §13.12 checks predicate synchronization as well as current counts. The appendix remains after existing §16/EOF, outside the frozen S3 scan. This task does not edit docs/14.

## 4. Preserved Fix-3 Closures And Residuals

- **One PA46-S1**, **96 unique implementation paths = 90 existing + 6 new**, unchanged. Sections §4–§10 (including the complete path inventory) remain byte-identical to fix-3, as do §14.2/§14.3 residuals and implementation risks.
- Historical target020 remains **20 history / 449 ACL**: three original upgrade callers stay historical; four stay latest. Raw V020 replays at the two specified sites and completed-history ACL/HISTORY mutants execute only at target020; rank20→21 remains collision-free; each of six mutants retains clean committed controls before/after, exact one ACL + five HISTORY categories and rollback proof. Separate current-V021 method proves **21 / 450**, without replaying V020 after 021; historical PA25 reconstruction/hash pins remain unchanged.
- `CustomerOrdersReadIT` still requires exact ordered **001..021**, existing Failsafe registration and **16** unchanged CI methods. `CustomerOrderReadPrivilegesIT` remains **11** planned methods (one rename + one disjoint V021 addition). POM remains **52→54**, exactly the two already planned event IT includes, not a third customer IT. Aggregate totals remain implementation-time measurements.
- OpenAPI recipe remains repository root → `backend` for Maven → `cd ../api/openapi` → `npm ci` → `npm run check:s3`, matching CI working-directory/lock/Node22.23.4. No package/toolchain source changes are authorized. Distinct evidence/catalog-offer **379/380** manifests remain unchanged.
- docs/14 retains frozen **44 tables / 523 columns / 28+16** versus current **45 / 532 / 28+17**, EOF appendix isolation, frozen S3 **8/8/8**, eight remeasured hash pins and full executable-check/inspection obligations. Qualifier-safe beans, distinct traces, append-only historical README/runbook bodies, catalog-wide digest/mutation red-green-restoration, 1A fail-closed semantics, A2/wire/cursor behavior and R-PA46-14 bounded healthy/saturated proof all remain binding.

Residual classifications/owners/destinations are unchanged: R-PA46-01/03 fixed in the planned slice by 2A/1A; R-PA46-02 separately confirmed later R12 (PA45/Security); R-PA46-04/05 accepted defensive-principal/over-record consequences (PA46/Backend); R-PA46-06/07 independent ACL/database/pool-role-graph work (PA46/Security and PA45/Security); R-PA46-08/09 later access-event read model and logging hygiene (PA46/Operations and PA45/Backend); R-PA46-10/11 retention/Q13 and later actor/reason/security-conformance migration (Operations/Backend and PA46/Security); R-PA46-12/13 capacity/docs18 and observability (PA46/Operations); R-PA46-14 sustained anonymous amplification/fairness/starvation (PA46/Security + Operations, docs17 Q13/docs18). B3-F1 is a current invariant correction, **not** a newly deferred R-PA46-11 extension or residual. No new independent ACL, R12, rate-limiter, pool or behavior slice is introduced.

## 5. Read-only Validation And Write Boundary

Read-only checks parse the exact revised SQL CHECK and unchanged function IF guard using SQL three-valued AND/OR/NULL/IN/IS TRUE semantics. Exhaustive **224** lifecycle combinations (four action categories × four actor categories × two actor-id shapes × seven reason categories) have identical table/function admitted sets on the common valid trace/time/fingerprint/object domain, exactly **six** admitted classes. Both original denial+NULL counterexamples produce old UNKNOWN/new FALSE. The only lifecycle-expression change is the outer `IS TRUE`; the full function contract/body and all other table constraints/triggers remain unchanged. This is static reasoning, **not PostgreSQL execution**, and cannot replace the required PG16 tests.

Other checks cover exact source/CI method-set and POM XML counts, 96-path uniqueness/existence, preserved fix-3 sections/residual bytes, frozen migration/OpenAPI/document identities, UTF-8/LF/whitespace, Git diff/status and final document metrics. A read-only source lookup initially used a nonexistent V001 filename; path discovery recovered the actual `V001__platform_schemas_roles_idempotency_outbox_audit.sql`. That failed lookup is not represented as a passing check or product-test result.

Protected-set baseline: **2,714** existing regular workspace files, excluding only the two authorized artifact paths and Git administrative storage; private `.codex` is included. Digest serialization sorts repository-relative paths and concatenates UTF-8 `path + NUL + lowercase raw SHA256 + LF`, then SHA256 hashes the result. Baseline digest is **`c15be76c2c6bebe496ce04820fbf90ac64cee9af188c00a06e32653571afa32b`**. Finalization must compare the exact path/hash map, reject additions/removals/changes outside the two allowed paths, and emit the comparison and independently measured artifact metrics. Temporary inventories/backups live only under `/tmp`, outside the repository. Self-hash recursion is avoided by emitting this report's final metrics separately.

No Maven/npm/Docker/PG16 suite, dependency installation, executable docs check or transient product mutation was run; these remain implementation obligations. No source, tests, migrations, OpenAPI, CI, POM, README/runbook, docs/14, docs/17, Control or existing review/fix artifact is changed. No stage, commit, branch creation, push, PR, merge, approval, mark-ready, reviewer request, external comment, implementation or independent re-review is performed.

**Plan-fix 4 complete; no blockers. Stop before another independent plan re-review.** No gate acceptance or implementation authority is inferred from this author closure.
