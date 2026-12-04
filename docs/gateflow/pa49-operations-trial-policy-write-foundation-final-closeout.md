# PA49 Operations Trial-Policy Write Foundation — Final Closeout

## Delivery

- Work unit: `PA49-operations-trial-policy-write-foundation`.
- Type: employee-facing state-changing API feature.
- Status: `final closeout pass`.
- Branch: `codex/pa49-next-work-unit`.
- Accepted-plan base: `0e90ea93ceb7bb521f5240e239a96695c821dd8a`.
- Accepted slice: `544145c8`.
- Accepted deepreview: `485bced6`.
- Accepted PR review: `96403582`.
- Draft PR: `https://github.com/zh94695424/one-call/pull/62`.
- PR base/head at closeout: `main` at
  `7b4caa5a61570f7dd959010ecf863c4c2fcf7b90`; head
  `96403582f783e278504472f383a348eae5527201`; OPEN/Draft/CLEAN.

## What Changed

- Added the four frozen Operations trial-policy mutations:
  - `POST /api/v1/operations/trial-policies`
  - `PUT /api/v1/operations/trial-policies/{policyVersionId}/draft`
  - `POST /api/v1/operations/trial-policies/{policyVersionId}/publications`
  - `POST /api/v1/operations/trial-policies/{policyVersionId}/disables`
- Added trusted current ACTIVE `ADMIN` authorization, including a fresh
  authority read after campaign-lock waiting.
- Added canonical seven-key policy snapshots and SHA-256 content identity,
  exact replay/no-op/stale/conflict semantics, affected-row locking under a
  campaign advisory lock, bounded no-write recovery and redacted audit/Outbox
  facts in the owner transaction.
- Added V022 as the sole migration delta. V001-V021 remain byte-identical.
  V022 conditionally permits a publisher only through the frozen row-shape
  contract, re-enrolls the invoker guard for `BEFORE UPDATE OR DELETE`, and
  grants only the four required entitlement-runtime column UPDATE privileges.
- Added the exact OpenAPI request metadata, client/contract checks and
  Operations surface behavior without reopening the rejected description
  change.
- Updated current README, PA25 operator runbook, docs14/docs15 overlays and M1
  schema/ACL evidence while preserving all historical prefixes and body bytes.

## Verification

- Windows-native PostgreSQL 16 `-Pcontainer-smoke clean verify`: BUILD SUCCESS.
- Surefire: 151 classes / 1,360 tests.
- Failsafe: 57 classes / 856 tests.
- Every suite: zero failures, zero errors, zero skips.
- Exact source=CI=POM=XML inventory:
  `151/1360 + 57/856 = 208/2216`; 2,217 annotation lines; 57 POM includes.
- Packaged JAR: 40,386,782 bytes / SHA256
  `aa371f9a631bad2599a30a7fbc826cc5e70b1198efa1416fc421a353eb34374a`;
  exactly one packaged V022.
- Default and custom-error-path JAR smoke matrices passed.
- Dependency firewall passed all 116 adversarial probes.
- CI validation helper passed `91/91`.
- OpenAPI `npm run check:s3` passed with 49 operations, 18/21/6/3/1 surface
  counts and zero document/A0/route/operation drift.
- `git diff --check` passed. Private `.codex` and generated caches remained
  untracked and uncommitted.

## Review And Finding Status

- Final independent code review A/B: both `pass-with-risks`, zero material
  findings.
- Aggregate A: `pass-with-risks`, zero material findings.
- Aggregate B: `fail` on `PA49-AR-B-01`. Finding is
  `rejected-with-reason`: the binding accepted plan explicitly retains
  representability of the legacy disabled/unpublished/publisher placeholder
  while PA49 never creates, adopts, normalizes or publishes it. Requiring a
  DB-wide publisher-free unpublished shape would change that confirmed
  compatibility contract.
- PR review A/B: both `pass-with-risks`, zero material findings. Both
  independently confirmed the aggregate-B rejection and verified that the
  exact PR range contains only PA49 work and accepted evidence.
- All earlier accepted findings, including affected-row locking, terminal
  published-state immutability, canonical-snapshot precedence, noncanonical
  zero-DML behavior, quarantine/body-cap/wiring and evidence custody, are
  closed.

## Residual Risks And Owners

| Risk | Owner / destination |
| --- | --- |
| Real-data census and administrative remediation for legacy published/noncanonical rows; future `VALIDATE`/cleanup under separate approval | Database / Data Integrity |
| Ambiguous-outcome recovery soft-evicts the whole Hikari pool | Backend / Operations |
| No changed-quota HTTP replace assertion for `grantedSeconds`/`validDays` | Backend / test maintenance |
| Customer consent-requirements discovery/API remains outside PA49 | API / Entitlement / Product |
| Monitoring, scale, retention, production credentials, MFA/IdP and live deployment/acceptance | SRE / Platform / Security |

Hosted CI is not claimed as closeout evidence. At intake, the public-repository
workflow showed fast checks passing on an earlier head and `full-runtime` still
in progress; the final documentation-only head has no successful hosted
runtime result represented here.

## Safety And Next Entry

- No merge, approval, mark-ready transition, reviewer request, external
  comment, issue mutation or branch deletion was performed.
- Issue handling is not applicable; PA49 was not tied to a GitHub issue.
- Next entry point: after the user merges PR #62, fetch the resulting `main`
  merge commit, create a fresh managed worktree and `codex/` branch from that
  merge commit, preserve older worktrees/private helpers, reread
  `docs/gateflow/project-execution-control.md`, and perform a fresh Phaseflow
  goal confirmation for the next bounded work unit.
- No next work-unit scope is authorized or defined by PA49. Do not continue
  from this unmerged branch or reuse PA49 goal authorization.
