# PA51 bounded fixture allowlist amendment — plan fix 4

Status: **BOUNDED PLAN AMENDMENT RECORDED; FIXTURE IMPLEMENTATION AND RERUNS PENDING**.

- Date: 2026-12-19; runtime/provider: Codex CLI / GPT.
- Task: `pa51-fixture-amendment-plan-gpt-20261218-01`.
- Workspace: `/mnt/c/Users/Administrator/.codex/worktrees/pa51-ivr-inbound-resolve/codex-call`.
- Starting Controller checkpoint: `70cba9f8d78cbce3f038c9a4a9e54ac8b7695b8e`.
- Authority: the user's explicit confirmation on 2026-12-18, recorded in `docs/gateflow/project-execution-control.md`, “PA51 bounded allowlist amendment confirmed”, following “PA51 S1 implementation return - bounded allowlist amendment blocked”. Current gate remains implementation. This task neither accepts implementation nor enters code review.
- Inputs: the complete Control, accepted plan, S1 implementation artifact and both real fixtures. Existing implementation changes are intentional and preserved. Prior fixes/reviews remain historical evidence, not current count assertions to rewrite.

## Findings and exact before/after changes

| Finding / plan location | Before | After / bounded obligation |
| --- | --- | --- |
| Current status and authoring boundary | Plan still displayed the earlier READY FOR PLAN REVIEW status and fix3-only write/stop instructions. | Current header and stop condition identify the user-confirmed amendment at the implementation gate, this task/checkpoint and the two documentation outputs. Earlier plan-fix-3 provenance is explicitly historical; prior artifacts are unchanged. No validation or review transition is claimed. |
| §7.5 current implementation closure | 112 exact paths: original42 new +70 existing. Neither fixture was allowed. | 114 exact unique paths: the same42 new +72 existing; exactly the two rows below are added. No wildcard or other implicit authoring permission. Plan/fix artifacts are gate evidence outside the implementation allowlist. Historical original52-path behavioral-list statement and historical fix/review counts remain historical. |
| `PA51-S1-B1` / §7.5 | `CustomerOutboundCallTaskFixture.start()` explicitly calls `base.start("22")`, then wrongly expects one migration from current unbounded `migrate()`; the plan's dynamic-propagation assertion was incorrect. | Add exactly `backend/src/test/java/com/onecall/archtests/container/CustomerOutboundCallTaskFixture.java`. Retain explicit22 and its22 historical migrations. Subsequent unbounded migration expects exactly2: V023 then V024. Assert exact applied versions/scripts and successful current history001–024/current024, using migrate/history API or SQL as appropriate, including unchanged names/checksums and `flyway.validate()`. Preserve all explicit historical target cases, historical evidence, provisioning and production behavior. |
| `PA51-S1-B2` / §7.5 | `OperationsOrderReadFixture.assertErrorWitnessOrderPin()` expects only the witness and Operations ERROR registrations; IVR's required ERROR registration makes setup fail. Its fixture postprocessor shifts only Operations to witness+1. | Add exactly `backend/src/test/java/com/onecall/archtests/container/OperationsOrderReadFixture.java`. Pin exactly `errorWitnessRegistration`, `operationsErrorBoundaryFilterRegistration`, `ivrBoundaryFilterRegistration`. Extend only the local exact-name postprocessor to shift both boundaries uniformly: witness=`HIGHEST_PRECEDENCE`, Operations=IVR=`HIGHEST_PRECEDENCE + 1`; assert all three exact values, witness strictly before both, boundaries equal. Preserve production boundaries' equal precedence and all error/auth/route/least-privilege assertions. No hidden/missing IVR registration, removed ERROR handling, assertion weakening or production-order edit. |
| §7.5 current propagation explanation | Incorrectly grouped the PA50 fixture with default-discovery/dynamic consumers. | Remove it from that group and refer to the explicit B1 exception; also identify B2's exact ERROR-order exception. Other dynamic consumers and historical target pins remain unchanged. |
| §9.4 and §10 closure | Existing full acceptance obligations lacked this two-fixture repair/rerun entry point. | Add exact affected-suite commands, all40 PA51 regression methods, unfiltered verify, actual extracted CI inventory/probes and exact XML equality; keep residual ownership and no-review-until-green boundary explicit. |

The exact two implementation-path additions above are existing fixture files, not new test files. No new test class, test method, POM include, annotation or other implementation path is authorized by this amendment. Frozen current inventory remains **168 classes/1478 unit methods +65 classes/944 integration methods =233 classes/2422 total methods;2423 annotation lines;65 explicit POM includes**. Original42 new implementation paths are unchanged (26 production Java, V024,15 test/support); only existing-file permission grows70→72.

## Implementation boundaries

A fresh GPT implementation-fix task, not this planning task, must implement the two fixture expectations. B1 is not permission to start at latest, rewrite historical22/23 evidence, alter migrations or weaken a count to a range. The exact newly applied migration suffix from target22 is `V023__outbound_task_cancel_identity.sql`, then `V024__ivr_callerless_rejected_call.sql`; plan §7.6 supplies the unchanged V023 checksum and §2.1 supplies V024's. B2's uniform fixture-only offset preserves the production boundaries' equal `HIGHEST_PRECEDENCE` pin while making the witness strictly earlier than both; it must not introduce an artificial production IVR-versus-Operations order or depend on a witness/boundary tie. Existing production filter configuration and dispatcher coverage remain unchanged.

No source/test fixture edits are made here. No product behavior, OpenAPI, schema, role, ACL, goal/non-goal, telephony, provisioning or general scope expansion is authorized. No repair of unrelated failures or new allowlist exception is implicit. Preserve the original application-only callerless invariant and R6/R7 classification; this fixture amendment does not resolve their deployment responsibilities.

## Required reruns and evidence ownership

Backend/QA must rerun, after the actual fixture edits:

- Affected PA50: `CustomerOutboundCallTasksIT`, `CustomerOutboundCallTaskConcurrencyIT`, `CustomerOutboundCallTaskCancellationIT`; retain `OutboundTaskCancelIdentitySchemaIT` in the focused PA50 command.
- Affected Operations: `OperationsOrdersReadIT`, `OperationsOrderReadRoleLeastPrivilegeIT`.
- All40 PA51 IT methods as regression: `IvrInboundResolveIT`, `IvrInboundResolveConcurrencyIT`, `IvrInboundResolveRollbackIT`, `IvrCallerlessRejectedCallSchemaIT`.
- Full unfiltered `./mvnw -B -ntp -Pcontainer-smoke verify` from `backend`; do not substitute focused success or reuse prior partial XML.
- Actual extracted current CI inventory positive path and required negative probes, plus actual helper positive/negative and freshness/completeness checks per plan §§9.2/9.4; not a handwritten lookalike. Require exact source/CI/POM/fresh XML `(class, method)` equality and unchanged168/1478,65/944,233/2422,2423/65 inventories. Zero errors/failures/skips and no setup pseudocases, missing/extra/duplicate/stale XML or filtered-inventory waiver.

The implementation-fix owner must preserve diagnostic failures and record actual commands, exits, reports/probes and resulting evidence. No rerun above was executed in this planning task, and no prior blocked result is reclassified as green. Backend/QA/CI own fixture correctness, execution and exact inventory/XML closure; the implementation-artifact owner records the follow-up evidence under Controller authority. Controller alone owns gate adjudication and any Control update; no code review until every mandatory validation is green.

Residual owners are unchanged: IVR/Security/Platform own verified ingress (Q1); Product/Finance/Entitlement own approved policy inputs (Q2); Security/Database/SRE own credentials/keys (Q3); IVR/Telephony own real switch behavior (R1); cooperating writer owners own integration (R2); Backend/CI + Controller own inventory/allowlist closure (R3); Protocol/Data and Acceptance/spec owners retain inherited validator drift (R4); Backend/Database/Security/SRE own uncertain-commit/key retention (R5); Backend/IVR and Database/IVR/Backend with Database/SRE retain application-only callerless enforcement, writer inventory and read-only scan/triage (R6); Database/SRE/Platform + Backend retain PA25/separate-LOGIN sequencing (R7). These responsibilities are not waived or transferred by fixture repair.

## Unchanged witnesses and authored paths

V024 is unchanged and still exactly equals the plan SQL fence: **529 bytes,13 LF-terminated lines; SHA256 `5e2f224d9bbae17532e4722fc08fdd31e2269e57d345c680202f64e4eb8ae006`; Flyway unsigned line CRC32 `4008451382`, signed `-286515914`**. V001–V023 bytes and all452 ACL tuples remain unchanged by this task. No product/OpenAPI/schema/ACL/scope change.

The unchanged fixture raw intake witnesses (not new expected pins) are:

- `CustomerOutboundCallTaskFixture.java`:16072 bytes, SHA256 `f6e5a1b58903346bf1dcc3a26a9eeeff14b374e94f18eb1d0730e962e092985c`.
- `OperationsOrderReadFixture.java`:23718 bytes, SHA256 `3fbf6e8611d0586e7cfffcd3c1e98561bcd814447084fa875860663411e44b3a`.

Only authored paths in this task: revise `docs/gateflow/pa51-ivr-inbound-resolve-foundation-plan.md`; add `docs/gateflow/pa51-ivr-inbound-resolve-foundation-plan-fix-4.md`. Control, S1 implementation artifact, prior fixes/reviews, all source/tests and existing implementation changes are untouched. No subagents, staging, commit, push, PR, merge, review transition, external comment or issue operation. Stop at the implementation gate for the fresh bounded fixture-fix task and mandatory reruns.
