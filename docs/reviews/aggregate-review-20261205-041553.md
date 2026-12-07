# PA49 Aggregate Deep Review

## Gate And Scope

- **Gate:** aggregate deepreview before merge/approval; read-only review.
- **Work unit:** `PA49-operations-trial-policy-write-foundation`.
- **Accepted-plan base:** `0e90ea93ceb7bb521f5240e239a96695c821dd8a`.
- **Frozen head:** `a1949dbf36cc67e8ef1f498d47d0829f2c01b665`.
- **Reviewed range:** the complete cumulative accepted work unit `0e90ea93ceb7bb521f5240e239a96695c821dd8a..a1949dbf36cc67e8ef1f498d47d0829f2c01b665`, including Control/goal confirmation, final accepted plan and fixes, implementation, migrations V001–V022, source, tests, OpenAPI/client checks, CI/POM, README/runbook, docs 14/15, prior review/fix artifacts, and recorded final runtime evidence.
- **Isolation:** inspected only this assigned worktree with the prescribed explicit Git directory/work-tree override. No other review worktree or current peer-A artifact was inspected. No test/build command was run from this review worktree.

## Finding

### PA49-AR-B-01 — unresolved — Medium — V022 does not enforce publisher-free shape for new unpublished drafts

- **Entry / invariant:** direct INSERT into `entitlement_metering.trial_policy_version` by the already-authorized `entitlement_metering_role`.
- **Evidence:** V006 retains `INSERT` for that role (`backend/src/main/resources/db/migration/V006__trial_entitlement_issuance_reservation_usage.sql:641`). V022 makes `published_by_employee_id` nullable, but its new `ck_trial_policy_draft_shape` is only `CHECK (NOT enabled OR published_at IS NOT NULL) NOT VALID` (`backend/src/main/resources/db/migration/V022__operations_trial_policy_drafts.sql:3-10`). Thus an INSERT with `enabled=false`, `published_at=NULL`, and a non-null `published_by_employee_id` satisfies both new checks. The replacement guard is only `BEFORE UPDATE OR DELETE` (`backend/src/main/resources/db/migration/V022__operations_trial_policy_drafts.sql:64-67`), so it cannot reject that INSERT.
- **Input scenario:** after V022 is applied, a runtime-role statement inserts an otherwise valid `FIRST-TRIAL` row with `enabled=false`, `published_at=NULL`, `published_by_employee_id=<employee>`, and a new version number.
- **Expected behavior:** the stated PA49 canonical draft has `enabled=false`, `publishedAt=null`, and no publisher; V022's NOT VALID check can preserve legacy rows while rejecting this new noncanonical unpublished shape.
- **Actual behavior:** PostgreSQL admits the row. It is neither a canonical draft nor a published policy. The application later treats it as a non-draft state and fails closed, but the owner table already contains a new invalid current-shape row.
- **Test gap:** `OperationsTrialPolicyDraftSchemaIT` proves enabled unpublished inserts are rejected (`:49`) and preserves legacy pseudo-drafts through upgrade (`:50-59`), but has no post-upgrade direct-insert assertion for the disabled/unpublished/non-null-publisher tuple. Its canonical-draft test creates only the null-publisher shape (`:46-48`).
- **Impact:** the V022 schema boundary does not uphold its new-data canonical-draft invariant independently of the application. This contradicts the purpose of the V022 draft-shape guard and weakens database-level integrity/operability under an authorized runtime bug or direct operational write. It does not expose an HTTP caller path; the API writer itself supplies the canonical null publisher.
- **Suggested correction and verification:** replace the partial draft check with a NOT VALID condition that, for unpublished rows, requires both `enabled=false` and `published_by_employee_id IS NULL` while continuing to permit historical violations; retain the published-publisher check. Add PostgreSQL assertions that the new tuple is rejected after V022, legacy noncanonical rows remain readable after upgrade, and no V001–V021 byte changes occur.
- **Fix risk:** Medium — migration/check semantics and the existing legacy-compatibility matrix must be revalidated.
- **Disposition:** `needs-more-evidence` / fix required in this work unit before aggregate acceptance.

## Goal And Design Alignment

- The four specified routes, binder/body cap, canonical snapshot fields, replay/no-op/stale precedence, role handoff, campaign serialization, audit/Outbox transaction path, OpenAPI response shapes, client compatibility checks, and operator overlays are implemented and traceable to tests/evidence.
- State-machine ordering is materially aligned: authentication precedes body parsing; structural body validation precedes authority; authority is reread after the campaign lock; published no-op/conflict decisions precede unnecessary canonical snapshot validation; actual writes integrity-check before CAS DML.
- Audit/Outbox ownership is appropriately in `entitlement_metering_role` on the same enlisted witness/transaction; IAM is used for authority read rather than mutation ownership. The reviewed rollback and ambiguity/quarantine tests are non-vacuous for the claimed paths.
- V022 is technically necessary to permit null publisher and mutable never-published content without modifying V001–V021. The range adds only V022; V001–V021 are not modified. Its current draft-shape constraint, however, is incomplete for new data, so V022 cannot yet be accepted as sufficient/minimal for the claimed integrity contract.
- No goal drift or over-design requiring a separate finding was found. The reused operations-subject-read persistence infrastructure is coupled but deliberately tested/configured and remains within the accepted owner-boundary design.

## Contract, Evidence, And Test Assessment

- OpenAPI, `docs/15`, controller/binder, and client fixtures agree on the four endpoints and required `promptVersion`/`contentSha256`; `docs/14`, README, and the provisioning runbook describe the same V022/role model. The draft-shape wording in `docs/14-production-data-model-and-flyway-schema-spec.md:5128-5136` should be corrected with the migration because it presently overstates what the partial check guarantees.
- Tests meaningfully cover final OQ1 ordering, 8,192/8,193-byte behavior, invalid-body no-command paths, endpoint wiring, exact recovery/quarantine branches, affected-row/campaign locking, published immutability, ACL handoff, and audit/Outbox rollback. They do not cover the admitted new pseudodraft tuple above.
- Recorded Control evidence reports the accepted-commit Windows PostgreSQL 16 `-Pcontainer-smoke clean verify` green at `151/1360` Surefire and `57/856` Failsafe, packaged-JAR V022 presence, CI helper `91/91`, OpenAPI and dependency-firewall gates. This is corroborative recorded evidence, not a substitute for the missing invariant assertion.

## Semantic Ownership And Coupling

- **Sound:** HTTP syntax ownership stays in operations IAM; current employee authority is reread by IAM; policy state, canonical snapshot, locking, persistence, audit, and Outbox stay with entitlement metering.
- **Concern in this slice:** the database check is the owner-level protection for row shape, but leaves a new publisher-bearing unpublished row to be rejected later by application interpretation. That is semantic ownership drift from the schema guard to a downstream fail-closed reader.
- **Maintainability:** the command/repository has substantial role/witness/recovery coupling, but the explicit repository interface and exact tests contain it. No separate later-owned coupling finding was identified.

## Residual Risks

- **Blocking / this work unit / Backend + Database:** PA49-AR-B-01 must be fixed and verified before acceptance.
- **Non-blocking / later Database + Data Integrity:** census and remediation of pre-existing legacy pseudo-drafts remain intentionally outside PA49; V022's NOT VALID compatibility is required to avoid rewriting historical rows.
- **Non-blocking / Backend + Operations:** pool-wide Hikari soft eviction after ambiguous failures can cause operational churn; the current behavior is fail-closed.
- **Non-blocking / Test maintenance:** changed-quota HTTP replace coverage remains a recorded follow-up; it does not invalidate the reviewed current semantics.
- **Non-blocking / later API + Entitlement + Product:** `PA49-CUSTOMER-DISCOVERY-01` consent-requirements discovery remains outside this employee-facing write slice.

## Open Questions

- None. The exact V022 gap is directly demonstrated by the migration/ACL/trigger predicates; it does not require a policy decision to classify.

## Verdict

**fail** — 1 material finding. The implementation is otherwise strongly aligned with the accepted work unit and recorded evidence, but V022 currently permits a new noncanonical unpublished publisher-bearing policy row despite the binding publisher-free draft invariant.
