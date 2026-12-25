# PA52 IVR activation-confirm foundation — final closeout

Status: **FINAL CLOSEOUT PASS**

- Work unit: `PA52-ivr-activation-confirm-foundation`.
- Branch: `codex/pa52-ivr-activation-confirm-foundation`.
- Draft PR: https://github.com/zh94695424/one-call/pull/65 (`OPEN`, draft, base `main`).
- Accepted S1 slice commit: `5a3f5e1ac230443f3e5f11ae8d3407c2b591a1a2`.
- Accepted aggregate-deepreview commit: `bacc647dbb2c9a43a9faa8c1a9dade6640a6bfd5`.
- Accepted PR-review checkpoint pushed and matched by local, remote and PR #65 head: `b20c209a190f47a1caafe597879306af9e13338a`.
- Date: 2026-12-25, Asia/Shanghai.

## What changed

- Added the S1 IVR activation-confirm foundation at
  `POST /api/v1/ivr/calls/{callId}/activation-confirmations`:
  exact route/filter/customer-bypass ordering, closed binder/controller,
  trusted confirmation verifier seam, bounded envelope and sanitized Problems.
- Added purpose-aware shared Decision codec/replay isolation, immutable
  `(eventId, callId)` identity, B5 current-binding risk 409/503 behavior and
  fail-closed replay/lost-ack reconciliation.
- Added same-transaction owner seams for activation/consent and first-trial/
  reservation, exact four-role IVR credential/witness checks, advisory lock
  ordering, savepoint/whole rollback/role restoration, audit/Outbox and
  redaction.
- Added executable unit/web/architecture and PostgreSQL 16 native coverage,
  CI packaged-verifier firewall/inventory guards, and additive README,
  docs/14 overlay and PA25 runbook guidance within the accepted plan scope.
- No new migration/schema/role/function/OpenAPI change: V001-V024 and existing
  public wire contracts retain their frozen bytes.

## What was verified

- Final PR-fix clean unfiltered
  `./mvnw -B -ntp -Pcontainer-smoke clean verify` exited 0 after 2h13m43s:
  177 unit classes / 1,532 tests + 69 integration classes / 984 tests =
  246 / 2,516, with zero failures/errors/skips. Fresh archived XML independently
  summed by Controller and bound to final log SHA256
  `33c6ce14d456ba545dd1690112ddfa6eca023919e5e8b067dc96ebcab612f5f8`.
- Focused affected run passed 69/69 and the complete four-class PA52 native
  profile passed 40/40. CI helper 91/91, packaged inventory, actual JAR probes
  and dependency/verifier firewall checks passed locally.
- Independent plan reviews, implementation code reviews/fixes A/B re-reviews,
  aggregate deepreview/fix A/B re-reviews and PR review/fix A/B re-reviews all
  completed. Every accepted finding is closed; no blocking open question
  remains. All 94 planned test method identities and the authorized implementation
  closure stayed unchanged.
- Hosted CI is not claimed green. At final closeout observation, hosted CI run
  `51767782317` for accepted PR-review checkpoint `b20c209a...` was queued:
  `classify` QUEUED, `fast-java` and `fast-contracts` IN_PROGRESS; the PR was
  OPEN/Draft/MERGEABLE with `mergeStateStatus=UNSTABLE`. Earlier interim-head
  runs `51737073905`, `51737122600`, `51740145398` completed failure. The
  controller-only closeout commit advances the PR head after this observation;
  the user must verify exact-final-head hosted checks before merge.

## Documentation

- Accepted PA52 plan v2 and its amendments record goal, owner seams, exact
  allowlist, risk/transaction contracts and test closure.
- The S1 implementation/PR-fix report records all commands, failures, final
  evidence and raw/LF hashes.
- Code-review, re-review, aggregate-review and PR-review artifacts retain both
  independent reviewer conclusions and Controller adjudications.
- `backend/README.md`, `docs/14-production-data-model-and-flyway-schema-spec.md`
  and `docs/operations/pa25-production-database-identity-provisioning-runbook.md`
  contain the additive PA52 guidance; historical PA51 evidence remains intact.

## Finding status

- `F-PA52-S1-01` through `F-PA52-S1-07`: final `已修复`; F-06 required the
  fix2 expected-null-aware identity shape/codec correction and final A/B pass.
- `F-PA52-AGG-01` and `F-PA52-AGG-02`: final `已修复` through executable
  native cases and executable unit behavior; fresh aggregate A/B re-review2
  passed.
- `F-PR65-1` (Medium trusted prompt binding), `F-PR65-2` (Low PA25 category/
  atomicity evidence) and `F-PR65-3` (Low ACTIVE/existing-trial native
  retention): final `已修复`; fresh PR A/B re-review passed.
- Reviewer B's PR review claim that Controller-committed review artifacts
  violated the implementation-author allowlist: `rejected-with-reason`.
  Review/gate evidence is committed under Gateflow's independent durable-
  artifact authority; implementation closure remains the accepted finite set.
- Review open questions and optional malformed/partial-state hardening were
  classified as nonblocking Backend/Test future hardening, not accepted
  current-scope defects. No blocking open question or unclassified current
  finding remains.

## Residual risks, owners and destinations

- Q1 real ingress/body/node/line attribution and provider enrollment:
  IVR/Security/Platform own production adapter proof in a later integration
  work unit; production verifier defaults and provider remain unavailable.
- Q2 approved policy/prompt/content/allocation inputs: Product/Finance/
  Entitlement with IVR/Backend own explicit approved deployment inputs.
- Q3 credentials, TLS/pg_hba, independent number HMAC and D04/D06/D08 key
  custody/history: Security/Database/SRE own production readiness.
- R1 real telephony/B-leg/recording acceptance: IVR/Telephony own a later real-
  line integration work unit; this S1 does not dial or claim production proof.
- R2 cooperating lifecycle/task/call/risk writers: owning modules plus
  Database/Backend own serialization inventory/integration and release
  acceptance; noncooperating direct writers remain a deployment risk.
- R3 inverse/inventory/allowlist maintenance: Backend/CI and Controller own
  future exact maintenance.
- R4 historical protocol/acceptance/spec drift: Protocol/Data/Acceptance and
  docs owners retain prior outcomes; PA52 does not rewrite history.
- R5 uncertain-commit/alias/key history reconciliation: Backend/Database/
  Security/SRE own later reconciliation and key-readiness proof.
- R6 callerless writer completeness/read-only writer scan triage: Backend/IVR
  and Database/SRE retain release decisions.
- R7 coordinated PA25-before/exact-three-to-four credential rollout: Database/
  SRE/Platform with Backend own deployment sequencing and rollback.
- Optional future tests (dedicated prompt/policy-version stale variants,
  read-only uncertainty plus prompt mismatch, partial confirmed-session replay
  hardening) belong to Backend/Test hardening; existing executable evidence and
  fail-closed guards satisfy the accepted scope.
- Hosted CI and production readiness remain explicit pre-merge/deployment
  limitations, not waived requirements. No hosted-green or production-readiness
  claim is made.

## Issue and external-action status

- PA52 is an architecture-sensitive work unit without a GitHub issue link;
  no closing keyword, issue comment or issue mutation is required.
- No merge, approval, mark-ready transition, GitHub reviewer request, external
  comment, branch deletion, deployment or production action occurred. PR #65
  remains OPEN and Draft.

## Next entry point

- After the user merges PR #65, fetch updated `origin/main`, create a fresh
  managed worktree and `codex/` branch from the merge commit, preserve old
  worktrees/private helpers, reread this Control and the design sources, and
  perform a fresh Phaseflow goal confirmation for the next bounded work unit.
- No next work-unit name or scope is authorized by PA52. Broader production
  ingress/provider/key/PA25 integration depends on the Q1-Q3/R1-R7 external
  owners above and must not reuse this draft branch or inherit PA52's goal.

PA52-ivr-activation-confirm-foundation is complete at `final closeout pass`.
