# PA50 S3 implementation evidence

## Disposition

PA50-customer-outbound-call-task-foundation, gate `implementation S3`: **source, CI and runtime-test work is complete and ready for independent code review**. This evidence does not establish code-review acceptance, aggregate-deepreview acceptance, PR-review acceptance, whole-PA50 acceptance, production readiness or final closeout. Hosted CI green is not claimed: no new hosted run was authorized or performed.

The accepted PA50 plan, especially §11, and the existing PA36/PA42/PA45A/PA46/PA49 overlay and inverse mechanics provide the implementation context. This document records implementation evidence, not an acceptance decision.

## Implementation and source inventory

V023, `backend/src/main/resources/db/migration/V023__outbound_task_cancel_identity.sql`, is **4,487 LF bytes**, with signed Flyway line CRC32 **-572904005** and SHA256 `f797f04e10e7d764f63f98227b9b2b69d540f56482921e94d6815c9db032ed28`. There are **23 migrations**. V001–V022 and frozen OpenAPI and docs12/13/14/15/17 are unchanged relative to `origin/main`.

V023 adds two nullable cancel-identity columns, three validated checks and one account/key partial unique index. The guard allows pair establishment only on PENDING→CANCELLED with both old values NULL and both new values non-NULL; INSERT rejects supplied cancel identity. Trigger enrollment is BEFORE INSERT OR UPDATE, and the only added privileges are the two cancel-column UPDATE grants to `ivr_role`.

The production inventory is **393 Java files**, **26 resources** and **419 manifest entries**, with manifest LF SHA256 `4efa8c18303939f9828c4bc9575ad64fc17ba77a10882cf2032a874e9e37cd71`. Current monitored ACL inventory is 452, including IVR 108 and customer 92 unchanged. PA25 topology remains seven logins, twelve membership edges, eight Operations SET edges and four external-name inputs.

The three scoped routes are create, GET and `POST /api/v1/customer/outbound-call-tasks/{taskId}/cancellations`. Current creator/workspace access precedes replay and conflict decisions. Exact task/key/fingerprint cancellation replay returns the durable CANCELLED projection without writes, events or TTL renewal; incompatible associations return TASK_CONFLICT before expiry mutation. Without an association, terminal/CLAIMED and legacy CANCELLED/null are not cancellable. Only unexpired PENDING can atomically record cancellation identity, its terminal projection and TASK_CANCELLED Outbox. Expired PENDING converges to EXPIRED without storing a cancel association and without emitting an expiry Outbox event, then returns NOT_CANCELLABLE; GET expiry is projected without DML. Unique-index races roll back the whole transaction; uncertain-commit recovery does not resend mutation. There is no phone decrypt or call/claim/evidence/reservation/scheduler mutation. Raw 1–64 ASCII unreserved task IDs are addressable; legacy IDs outside that transport remain immutable and unaddressable without aliases or fallback.

The explicit persistence profile and enable flag, separately provisioned exact-three-role outbound-task LOGIN (`ivr_role`, `subject_number_role`, `activation_consent_role`), approved PHONE_NUMBER/D06 provider and key custody, trusted masked access-number configuration, TLS/pg_hba and deployment policy remain external boundaries. Missing dependencies fail closed. PA25's four supplied names do not provision that separate LOGIN.

## Test and runtime evidence

All counts below report zero failures, errors and skips unless a failure is explicitly identified.

- Fresh clean test: **BUILD SUCCESS**, Surefire **159 classes / 1,424 methods**. `ci_validation.py unit-reports` independently reconciled exactly **159/1,424**. Log: `/tmp/pa50-s3-clean-test-unit-reports-final.log`.
- Focused PA50 PostgreSQL16: **48/48** across `CustomerOutboundCallTasksIT`, `CustomerOutboundCallTaskConcurrencyIT`, `CustomerOutboundCallTaskCancellationIT` and `OutboundTaskCancelIdentitySchemaIT`. The targeted ACL recovery evidence is in `/tmp/pa50-evidence-acl-targeted-2.log`.
- Focused non-PA50 PostgreSQL16 gate: **13 classes, 152/152**, elapsed **44m50s**. Log: `/tmp/pa50-nonpa50-db-final2.log`.
- Fresh full unfiltered `mvn -Pcontainer-smoke verify`: **BUILD SUCCESS**, Surefire **159/1,424** and Failsafe **61/904**, totaling **220 classes / 2,328 methods**, elapsed **1h32m**. Log: `/tmp/pa50-s3-full-verify-final2.log`.
- The architecture suite is included in the full Surefire run and previously passed independently **169/169**. The CI helper passed **91/91** (`OK`).

The actual CI workflow block `assert container smoke actually ran` passed exact source=CI=POM=XML inventory reconciliation: **159/1,424 + 61/904**, **2,329 annotation lines**, and **61 POM IT includes**. Historical PA18/PA41 identities and baseline **112/178** remain exact.

Actual default and opt-in JAR smokes passed, including PA50 route probes and no DB/verifier adapter/JVM cleanup. The actual production JAR dependency firewall passed, including the V023 entry, **23 packaged migrations**, V023 SHA, source-resource equality, dependency and packager policy, and **116 adversarial probes**. Workflow-block log: `/tmp/pa50-s3-ci-blocks-final4.log`.

## Contracts and validators

- `npm ci && npm run check:s3` passed: **49 operations**, surface counts **18/21/6/3/1**, and doc-map, lint and type checks. Log: `/tmp/pa50-s3-openapi-final.log`.
- Security validator s3 passed **23/23 fixtures**, including **10 negative**, with drift **0**. Log: `/tmp/pa50-s3-security-validation-final.log`.
- Capacity validator s2 passed **113/113 fixtures** and **471 nonfinite probes**. Log: `/tmp/pa50-s3-capacity-validation-final.log`.
- Protocol s3 remains a known pre-existing frozen-input mismatch and **final FAIL**, not a PA50 pass: fixtures **25/25** and A1 drift **0**, but A0 status/registry/column drift **8/6/40**. Log: `/tmp/pa50-s3-protocol-validation-final.log`.
- Acceptance s1 and s2 remain known pre-existing **failures**, not PA50 passes: invalid-arguments, with the state table header changed in docs19 section 7.1. Logs: `/tmp/pa50-s3-acceptance-s1-final.log` and `/tmp/pa50-s3-acceptance-s2-final.log`.

## Lockstep corrections and historical integrity

Late corrections stayed within PA50 implementation scope:

- `EvidenceRoleIvrAssociationAclIT` recovery subtracts `cancelIdentityDeltaOracle()` before checking historical 410.
- The PA35 temporary frozen fixture reads the already-historical README and PA25 runbook directly, avoiding a second current-document inverse.
- `OperationsIvrSessionReadsIT` applies `preS3Pa25` before historical reconstruction, restores the pre-PA50 migration count **22** in historical pins, and filters current-only V023 from the historical source projection while retaining the separate real Flyway **23-row** assertion.
- CI current/historical PA25 token inversion, post-PA41 historical filters, all **15 S3 Surefire identities**, and V023 firewall checks were reconciled. `test_ci_validation.py` workflow-body pins were updated only for the two intentionally changed decoded bodies; the helper passed **91/91**.

`git diff --check` exited **0**, with line-ending warnings only. V001–V022, OpenAPI and docs12/13/14/15/17 remain unchanged relative to `origin/main`. PA25 current LF SHA256 is `8e6b7df6b00e7a5eec9e0e19ecde6157c19a7f30b5c4a2456e88004b57f51c6c`; removing only the S3 PA25 inverse restores predecessor `5e7eab16f9d86773204323d086d8fe5062456d23ad5e2e42ed99ea9e9ff9eadc`. README and runbook current and predecessor pins remain independently guarded. Their PA50 overlays precede the PA49 overlays; the inverse chain preserves historical bodies and frozen hashes.

## Classified residuals and destinations

- **Protocol/Data and Acceptance/spec work unit:** reconcile the protocol and acceptance validators with their frozen inputs and specifications. Their present failures are recorded above.
- **Platform/Database/Security/SRE/Product deployment follow-up:** provision the external exact-three-role LOGIN; address D06/key custody, trusted display, TLS/pg_hba, rotation, pool-drain and session policy, and production telemetry.
- **Later IVR/Telephony/Entitlement/Evidence work units:** implement real telephony, call, claim, provider, evidence, reservation and scheduler work, including cooperating writers where applicable.
- **Controller/user, when explicitly authorized:** hosted CI and PR metadata. No hosted CI green claim is made here.

These destinations classify all identified residuals; none is unclassified.
