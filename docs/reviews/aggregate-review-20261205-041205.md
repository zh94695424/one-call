# Aggregate Code Review — ONECALL PA49 Operations Trial-Policy Write Foundation

## Scope

- Mode: aggregate adversarial deepreview over the complete accepted work unit (accepted-plan base → accepted slice → acceptance record).
- Gate: `aggregate deepreview` (post `accepted slice commit`).
- Work unit: `PA49-operations-trial-policy-write-foundation` (Slice 1 — Trusted ADMIN trial-policy write lifecycle; four operations create/replace/publish/disable).
- Task label: `pa49-aggregate-review-a-ds-20261205`.
- Runtime/provider: Claude Code, provider `ds`. Reviewer A lane.
- Review worktree: `/mnt/c/Users/Administrator/.codex/worktrees/pa49-aggregate-review-a-20261205`.
- Accepted-plan base: `0e90ea93ceb7bb521f5240e239a96695c821dd8a` (verified `merge-base(base, head) == base`).
- Frozen candidate: `a1949dbf` (HEAD `a1949dbf36cc67e8ef1f498d47d0829f2c01b665`).
- Accepted slice: `544145c8`; reviewed pre-acceptance candidate: `52834d2d`.
- Exact range reviewed: `git diff 0e90ea93…...a1949dbf…` = **116 files, +3985 / −201**.
- Worktree state: clean (`git status --short` empty). Accepted-slice source/test/migration/OpenAPI/CI bytes are identical between `52834d2d`, `544145c8` and `a1949dbf`; `544145c8` adds only Control + the two final A3/B2 review artifacts and `a1949dbf` adds only the 30-line Control acceptance record. Verified with `git diff --name-only 544145c8 a1949dbf -- backend api .github` = empty.
- Git access: read-only override `git --git-dir=/mnt/d/codex-call/.git/worktrees/pa49-aggregate-review-a-20261205 --work-tree="$PWD"`. No Git metadata repair.
- Included scope (fully read): binding Goal Confirmation and accepted plan (`docs/gateflow/pa49-operations-trial-policy-write-plan.md`), PA49 Control sections (`docs/gateflow/project-execution-control.md`), M1 schema/ACL evidence artifact, implementation fix artifacts 1–7 and code-review fix artifacts 1–3, final A3/B2 review artifacts plus earlier A2/B artifacts; all nine new production files, the four modified production files, the schema/lifecycle/role container ITs and their fixture, the six new unit/web/boundary/config test classes, the ten new test/support paths and the bounded maintenance edits; `V022__operations_trial_policy_drafts.sql`; OpenAPI YAML, `contract-rules.mjs`, `client-compat.ts`; docs14/docs15 overlays; `backend/README.md`, PA25 runbook and `pa25-runtime-identities.sql`; `backend/pom.xml`, `.github/workflows/ci.yml`, `.github/scripts/{ci_validation,test_ci_validation}.py`; recorded final runtime evidence.
- Excluded scope: other review worktrees (peer isolation), the current Reviewer-B aggregate artifact, generated/build/cache/`target` output, and unrelated code not reached by the diff. No external state changed.
- Parallel review coverage: none. Performed directly by the main reviewer; no subagents.

## Findings

**未发现新的实质性问题 (0 new material findings).**

No new correctness, security, state-machine, snapshot-integrity, authorization-handoff, replay/conflict-precedence, locking/concurrency, audit/Outbox-atomicity, migration-minimality, contract, or meaningful-test-sufficiency defect was found in the frozen range beyond the already Controller-adjudicated items. Earlier accepted findings and their closures are re-verified below. Residual items are classified in `Residual Risk`, not counted as findings.

### Re-verification of prior findings / accepted decisions (all closed or frozen as adjudicated)

| Prior item | Status | Direct evidence (this review) |
| --- | --- | --- |
| `PA49-CR-A-01` affected-row locking (not campaign-wide `FOR UPDATE`) | CLOSED | `JooqTrialPolicyWriteRepository.policies(UUID...)` locks only supplied ids with `AND id IN (?,…) ORDER BY id FOR UPDATE` (`JooqTrialPolicyWriteRepository.java:107-113`); `create` locks only a colliding natural-key row (`:136`), `replace` only the target (`:151-152`), `publish` only target+discovered current (`:171-173`), `disable` only target (`:196-197`). Campaign advisory lock still precedes all (`:97-101`). Lifecycle IT asserts `FOR UPDATE` count/`id IN(...)` and advisory-before-row ordering (`OperationsTrialPolicyWriteLifecycleIT.java:59-67`). |
| `PA49-CR-B-03` terminal published state (no re-enable) | CLOSED | V022 published branch forces `NEW.enabled=false`, freezes publisher/`published_at`, requires exact `enabled TRUE→FALSE` at `revision+1` or unchanged disabled no-op (`V022__operations_trial_policy_drafts.sql:50-58`). Schema IT denies re-enable/odd revisions/revoke of disabled rows (`OperationsTrialPolicyDraftSchemaIT.java:136-141`); role IT repeats under runtime role (`OperationsTrialPolicyWriteRoleLeastPrivilegeIT.java:47-52`). |
| `PA49-CR2-A-01` README/runbook 22/450 overlay + write surface | CLOSED | `backend/README.md:291-303` and runbook `:148-160` append titled PA49 overlay (22/450, customer 92, 7/12/8, +4/eight total, V022 custody, four routes) before `<!-- PA36 HISTORICAL BODY -->`, historical bytes retained. |
| `PA49-CR2-A-02` docs14 role + trigger enrollment | CLOSED | docs14 overlay states entitlement runtime performs `audit.append_fact`/`platform.outbox_append` on the same witness and that V022 re-enrolls `BEFORE UPDATE OR DELETE` (`docs/14…:5124-5136`), matching code (`JooqTrialPolicyWriteRepository.java:215-235`) and `V022…sql:64-67`. |
| `PA49-CR2-A-03` superseding M1 custody | CLOSED | `docs/gateflow/pa49-m1-schema-acl-evidence.md:268-275` labels earlier sections historical and pins 3,487 B / CRC `-1778894221` / SHA `b54a022c…` with entitlement-runtime appends. |
| `PA49-CR2-A-OQ1` published-state precedence vs canonical integrity | CLOSED (fail-closed) | `stateIntegrity` admits legacy published rows for target/current (`TrialPolicyWriteSemantics.java:47-51`); publish/disable no-op returns precede `integrity` (`JooqTrialPolicyWriteRepository.java:178,201`); real mutations call `integrity` before `decision()`/DML (`:180,183,203`). Schema IT proves no-op/stale/conflict precedence and noncanonical mutation→503 with zero DML/facts (`OperationsTrialPolicyDraftSchemaIT.java:87-132`). |
| `PA49-CR-B-02` committed replay → 409 frozen | CONFIRMED FROZEN | `publish`/`disable` recovery yields `TRIAL_POLICY_STALE_VIEW` for a committed operation replayed with pre-operation expectations (`JooqTrialPolicyWriteRepository.java:176-178,200-201`); lifecycle IT commits then loses the acknowledgement and asserts 409 + no resend (`OperationsTrialPolicyWriteLifecycleIT.java:104`). |
| `PA49-CR3-A-01` noncanonical zero-attempted-DML regression | CLOSED | Schema IT `noMutation` requires a nonempty trace and rejects attempted DML/append (`OperationsTrialPolicyDraftSchemaIT.java:23-26`); noncanonical replace/publish clear the trace and assert 503 + full row equality + unchanged audit/Outbox counts (`:110-132`). |
| `PA49-CR3-A-02` quarantine-only-ambiguous + body-cap + publish/disable wiring | CLOSED | Command test asserts quarantine exactly once for `08006` and zero for `23505`/`40001` (`OperationsTrialPolicyCommandTests.java:49-64`); binder rejects >8192 and 8193-byte web body → sanitized 422 with no leak/no command call (`OperationsTrialPolicyWriteWebTests.java:72-79`); distinct publish/disable values + command-arg/never/times verification (`:50-70`). |
| `PA49-CR3-A-03` fix1 raw pins = candidate blobs | CLOSED | Independent check: V022 Git blob at accepted head is 3,487 LF bytes / SHA256 `b54a022c…` / Flyway CRC32 `-1778894221`, matching README/runbook and M1 final custody. |

## Goal / design alignment (goal → implementation → test → evidence)

| Accepted success signal | Implementation | Tests | Evidence |
| --- | --- | --- | --- |
| Create: 201 new never-published draft, 200 identical replay, 409 changed/non-draft | `JooqTrialPolicyWriteRepository.create` (`:132-149`), controller 201/200 (`OperationsTrialPolicyWriteController.java:33-39`) | `createReplaysOnlyExactSevenFieldContent`, `concurrentNaturalKeyCreates…`, web create/replay 9-key body | Lifecycle schema + HTTP ITs; Controller Windows-native 57/856 recorded |
| Replace: conditional content replacement, immutable identity/publication, 200 applied/current replay | `replace` (`:150-169`), canonical S/H (`TrialPolicyWriteSemantics.snapshot/hash`, `:29-46`) | `replaceMetadataUsesCasNoopAndImmediateSuccessorReplay`, binder five-key/identity | Lifecycle IT 14/14 (Controller) |
| Publish: serialized expected-state, retire-old-first, actual authenticated publisher | `publish` (`:170-194`) + partial-unique ordering + `command.caller().employeeId()` | `publicationRetiresPriorFirst…` (different ADMIN publisher), publish races | Lifecycle + role ITs; `otherAdmin` publisher asserted |
| Disable: conditional enabled→disabled, disabled replay, frozen grants | `disable` (`:195-207`) | `disableChecksPublicationAndRevisionBeforeDisabledReplay` | Lifecycle IT + schema guard |
| Current ACTIVE ADMIN only; OPS/disabled/stale/untrusted fail closed | two authority reads around lock (`DefaultOperationsTrialPolicyCommand.java:53-72`), `requireAdmin` (`:73-78`) | `allFourCommandsRequireTwoFreshAdminReads`, `opsAndDisabledAuthorityCannotReachOwnerDml`, `revokedAdminDuringRealCampaignWaitCannotMutate`, real-demotion race | Unit + lifecycle IT (real `pg_locks` wait) |
| Exact open-problem/bodies, state-conditional replay, revisions | binder/controller/problem writer (`OperationsProblemWriter.java` PA49 branch; `OperationsTrialPolicyWriteWebTests`) | precedence/exact nine-key/draft & state bodies; domain-code mapping | Web tests 10/10 (Controller) |
| Redacted audit + prescribed Outbox atomically under entitlement runtime | `fact` (`:215-235`), 11-key A / 8-key payload (`TrialPolicyWriteSemantics.audit/payload`) | `auditSnapshotsAreExact...`, `outboxPayloadIsExact...`, `failureAfterEachDmlAuditAndOutbox...`, role/outbox denial | Role + lifecycle ITs; trace shows entitlement-role appends |
| Existing PA44 GET / issuance / activation unchanged | activation production bytes unchanged; read fixture isolated preseed021→022 | `snapshotRequiresExactRootConsentMetadataWithoutFallback` extension; PA44 read ITs | Activation parser accepts canonical S, rejects missing metadata; read tests retained |
| V022 necessary/minimal; V001–V021 immutable | V022 = drop publisher NOT NULL + 2 checks + invoker guard replace + UPDATE/DELETE enrollment + exactly 4 column UPDATE grants (`V022…sql:1-73`) | `onlyFourNonGrantableOwnerIssuedUpdateTuplesAreAdded`, `transactionalDdlFailure...`, guard/draft/publication vectors | Schema IT 8/8 (Controller); diff adds only V022 to migrations |
| OpenAPI limited to two request schemas | `onecall-v1.openapi.yaml:6272,6299-6316` two inline metadata blocks + required entries only | `currentOpenApiAndExactInverseRejectEveryAmendmentTamper`; contract-rules mutations; client-compat exact-key assertions | Independently reproduced: current LF `3bf14789…`, inverse LF `ce8de66d…`, inverse raw `0ef64251…` (historical) |
| Docs/README/runbook/CI consistent, historical bytes preserved | docs14/docs15 marked overlays; README/runbook overlays; CI/helper/POM counts 151/1360+57/856, V022-once | Boundary/Docs tests; CI helper 91/91 | Independently reproduced docs14 prefix `b3830455…`/suffix `6905e3a8…`, docs15 prefix `0b3b996e…`/suffix `c0809a3a…`, one marker each |

Design is minimal and on-goal: four operations under one named seam, the strictly necessary V022 substep isolated, no customer endpoint, no business defaults, no new roles/privileges beyond +4, no SECURITY DEFINER command, no idempotency store. No over-design or goal drift found.

## Semantic ownership / coupling assessment

- **Ownership is correct.** HTTP wire mapping (route/status/problem envelope) is owned by `operations_iam` controller/binder; current-authority is owned by the `EmployeeAuthorityReadPort`; canonical S/H/P, relational state machine, audit `A(row)` and Outbox payload are owned by the entitlement owner (`TrialPolicyWriteSemantics` + jOOQ repository). Facts are produced by the owner, not reconstructed downstream.
- **Module boundary is a named seam.** `entitlement_metering/package-info.java` adds exactly `operations_iam::operations-trial-policy-command` and `operations_iam::employee-authority-read`; `ModuleBoundaryTests` exact map advances 3→5; no reverse import; no entitlement internals exposed to `operations_iam`.
- **No semantic ownership drift.** The DB guard is defense-in-depth behind the owner's canonical validation; the activation parser consumes the owner-produced snapshot directly (no adapter/fallback/derived metadata). Metadata is not normalized/copied/derived.
- **Minor, intentional constraint repetition.** The prompt/hash constraints appear in OpenAPI, the wire binder, and domain semantics. This is layered defense mandated by the plan (wire-structural vs domain-invariant), not drift; it is a low maintainability note only.
- **Audit/Outbox role is coherent with historical grants.** V004 already grants entitlement runtime both append EXECUTEs under `audit_owner`/`platform_reliability_owner`; V022 adds none; IAM is authority-read-only; direct table writes remain denied and are proven by role IT.

## Open Questions

- **Deployment-time legacy census (non-blocking, owner Database/Data Integrity).** If any production FIRST-TRIAL row is a *published enabled* row carrying a non-PA49 (non-7-key) snapshot, any new publication that must retire/audit it fails closed `503` before DML (see Residual R1). This matches the accepted `PA49-CR2-A-OQ1` disposition (mutation requires exact canonical integrity; noncanonical → 503, zero effects). Confirm the real-data census before deployment; no blocking product question remains for this slice.
- No other open question blocks confident judgment.

## Residual Risk (classified with owner/destination)

| # | Risk | Owner / destination | Class |
| --- | --- | --- | --- |
| R1 | A legacy **published enabled** FIRST-TRIAL row with a non-canonical snapshot cannot be retired/disabled/audited by PA49: publish/disable that must serialize it into audit A fail 503 with zero DML/facts (retirement needs `integrity(prior)`). Fail-closed and adjudicated by `PA49-CR2-A-OQ1` / plan §4.3, not a code defect. | Database / Data Integrity — real-data census + administrative remediation/backfill; separate owned work | Deferred-with-owner |
| R2 | Legacy **enabled/unpublished** and disabled-unpublished placeholder rows remain uncertified; `ck_trial_policy_draft_shape` stays `NOT VALID`; PA49 fails closed on them and never repairs/adopts. | Data Integrity + Database — later census/VALIDATE/cleanup under separate approval | Deferred-with-owner |
| R3 | Ambiguous-outcome recovery calls `HikariDataSource…softEvictConnections()` (whole-pool soft eviction), not single-connection targeting; can churn unrelated pooled reads during an ambiguous write. Bounded and fail-closed. | Backend / Operations — operational tuning | Accepted bounded risk |
| R4 | HTTP replace never changes `grantedSeconds`/`validDays` values end-to-end (fixture hardcodes 60/1). The `+4` column UPDATE grant is proven by schema/role ACL ITs and the runtime SET clause, but a changed-quota persistence/return assertion through the app path is absent. | Test-maintenance / Backend — add a changed-quota replace case | Test-sufficiency gap (low) |
| R5 | Full PostgreSQL 16 / Testcontainers / packaged-JAR / hosted gates were **not re-executed** in this read-only review worktree; verdict relies on independent source/test inspection plus the Controller-recorded green `544145c8` run (Surefire 151/1360 + Failsafe 57/856, JAR smokes, 116 firewall probes, check:s3 49 ops). | Controller / CI — accepted-commit runtime evidence | Evidence residual (low) |
| R6 | `PA49-CUSTOMER-DISCOVERY-01` (customer consent-requirements projection/API) intentionally absent. | API / Entitlement / Product — later customer work unit | Deferred-with-owner |
| R7 | Monitoring/scale/retention/real credentials/MFA/IdP/body-limit/deployment execution. | SRE / Platform / Security | Deferred-with-owner |

## Adversarial failure-pass summary (all passed with direct evidence)

- **Authorization/role handoff:** admin re-read twice (pre-lock and post-lock via login→IAM→entitlement), `SET LOCAL` role scoping auto-reverts at transaction end; demotion-while-waiting → 403 and zero effects (`revokedAdminDuringRealCampaignWaitCannotMutate`, unit `revocationWhileWaiting…`).
- **State machine / precedence:** create/replace/publish/disable ordering matches plan §4.3/§6.3; route404→auth401→structural422→authority403→target404→state409 preserved; no-op vs stale vs conflict precedence proven.
- **Replay/no-op/conflict + recovery:** one bounded, no-DML recovery; committed publish/disable → 409 stale; create/replace state-conditional replay; zero facts on no-op/failure/recovery (`actualCommitThenLostAcknowledgement…`).
- **Canonical snapshot integrity:** closed 7-key S, UTF-16 key order, independent SHA-256 H; tamper/missing/extra/wrong-type/relational mismatch → 503 before DML; no Unicode normalization; S/H/P golden vectors.
- **Locking/concurrency:** one campaign advisory key for all four paths; affected rows only, deterministic order; real two-connection races for create/replace/publish/disable and publish-vs-disable.
- **Audit/Outbox atomicity:** both appended under entitlement runtime on the same enlisted connection/PID/txid/login; failure injected after each DML/audit/Outbox and at both retirement/publication positions rolls back the whole transition; revocation of either append capability rolls back with no IAM fallback.
- **V022 minimality / immutability:** only `A V022` added to migrations (V001–V021 byte-unchanged); +4 non-grantable owner-issued column UPDATE tuples (8 total with V006's 4); DELETE enforced by trigger; failed transactional DDL restores predecessor trigger/function/ACL; monitored 450/customer 92/7-12-8 unchanged.
- **Contract/docs contradiction scan:** OpenAPI amendment is exactly the two request schemas (inverse projection reproduces frozen `0ef64251…`/`ce8de66d…`); docs14/docs15 overlays are marked, exactly one marker each, prefix/suffix hashes independently reproduced; README/runbook say 22/450 consistent with PA25 exact-count `<> 22`; CI/helper/POM counts consistent.

## Verdict

**pass-with-risks** — the accepted PA49 work unit maps every accepted goal to implementation, tests and recorded runtime evidence; no new material defect was found across correctness, semantic ownership, authorization handoff, replay/no-op/conflict precedence, canonical snapshot integrity, locking/concurrency, audit/Outbox atomicity, V022 minimality, or V001–V021/contract/document custody. All prior accepted findings (`PA49-CR-A-01`, `PA49-CR-B-03`, `PA49-CR2-A-01..03`, `PA49-CR2-A-OQ1`, `PA49-CR3-A-01..03`) are re-verified closed; `PA49-CR-B-02` and the OpenAPI-description rejection remain correctly frozen. The only remaining items are the classified, non-blocking residuals above (legacy-data census/remediation, pool-eviction churn, changed-quota HTTP test gap, reviewer-independent runtime re-execution, and explicitly deferred PA49-CUSTOMER-DISCOVERY-01 / SRE-Platform work).

Peer isolation: no other review worktree, current Reviewer-B artifact, or external state was inspected or modified; exactly this one new review artifact was written.
