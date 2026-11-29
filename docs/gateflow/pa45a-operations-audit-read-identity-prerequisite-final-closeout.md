# PA45A Operations Audit Read Identity Prerequisite — Final Closeout

- Work unit: `PA45A-operations-audit-read-identity-prerequisite`
- Type: database identity/security prerequisite for the later operations audit
  read API
- Branch: `codex/pa45a-audit-read-identity-prerequisite`
- Draft PR: `https://github.com/zh94695424/one-call/pull/57`
- Base: merged `main` `f6284d4b19c68f8b3e8335dc0bbc6782a4565371`
- Accepted PR-review head:
  `96cdd215a51d8b2fe10562d3e9cf16d124c9d83b`
- Status: **final closeout pass**
- Date: 2026-11-29

## What changed

The work unit adds exactly one production provisioning membership edge:

```text
pa36_operations -> audit_reader_role
  WITH ADMIN FALSE, INHERIT FALSE, SET TRUE
```

The current PA25 graph moves from seven Operations SET targets / eleven total
memberships to eight / twelve. Shared-context targets move from four to five;
the derived capability boundary moves from 13 to 14 and the full boundary from
17 to 18. The original eleven memberships, the 449-tuple ACL oracle,
`effective_roles=9`, all twenty migrations and all production application
sources remain unchanged.

The change surface is exactly 23 authorized implementation paths:

- the PA25 provisioning script;
- security design, operations runbook and backend README updates;
- CI inventory/token updates;
- seven architecture boundary guards;
- eleven container ITs or fixtures.

Five test-method names were synchronized from the stale seven/eleven wording to
eight/twelve. No test method was added or removed. The cumulative implementation
artifact records every raw/LF hash and validation command.

## Delivered behavior

- The provisioned edge has `ADMIN FALSE, INHERIT FALSE, SET TRUE`, an actual
  unmanaged superuser grantor and idempotent apply/check behavior.
- Without role switching, `pa36_operations` cannot read
  `audit.audit_fact` (`42501`).
- After `SET LOCAL ROLE audit_reader_role`, the minimum read succeeds.
- INSERT, UPDATE, DELETE and TRUNCATE remain denied at the ACL layer (`42501`)
  on writable connections.
- A write inside a read-only wrapper remains a distinct `25006` condition and is
  never presented as ACL evidence.
- Role, session, backend identity, transaction settings and pool state are
  restored after success, failure, rollback and backend termination.
- Historical PA25 reconstruction remains anchor-exact, and frozen
  V018/V019/V020 replay behavior is preserved.

No migration, new role/login/schema/table/column/function/index, direct login
table grant, audit API/controller/service, `OperationsReadContext.Role.AUDIT`,
access event, Outbox write, production deployment or production-readiness claim
is included.

## Verification

Implementation and controller intake:

- exact 23-path allowlist plus the implementation artifact, with no `.codex`,
  generated, target, private-helper or unrelated path;
- focused boundary tests: 69 tests, zero failures/errors/skips;
- final-byte PostgreSQL 16 focused set: 180 tests across 13 IT classes, all
  green;
- full clean `container-smoke verify`: Surefire 1,241 + Failsafe 785 = 2,026
  methods and 2,027 annotation lines, zero skips/errors/failures;
- CI inventory/equality, bounded web-JAR smoke, packaged class/resource parity,
  dependency firewall, OpenAPI/node checks and frozen manifests passed;
- SET matrix: 98 probes, 15 allowed / 83 rejected; the 449 ACL tuples and
  `effective_roles=9` remain unchanged.

Independent reviews:

- code review A/B: both `pass-with-risks`, no material defect;
- aggregate deepreview A/B: both `pass-with-risks`, no material defect;
- PR review A/B against the exact PR head: both `pass-with-risks`, no material
  defect or blocker.

Hosted CI:

- run `46272194123`
  (`https://github.com/zh94695424/one-call/actions/runs/46272194123`) completed
  `SUCCESS` on exact accepted-review head `96cdd215a51d8b2fe10562d3e9cf16d124c9d83b`;
- `java-runtime` passed toolchain/Docker preflight, full
  build/module/container-smoke, smoke-presence validation, web-JAR smokes and
  production dependency firewall;
- `contract-regressions` passed all A1-A5 checks.

The later controller closeout is documentation-only and does not change product,
test, CI, migration, schema or application bytes from the accepted review head.

## Documentation

- `docs/17-production-security-design-spec.md` gains an append-only PA45A
  current-boundary section and preserves the frozen PA36-onward bytes.
- The PA25 operations runbook and backend README gain dated PA45A addenda while
  preserving their historical bodies and marker anchors.
- Historical seven/eleven wording remains explicitly superseded for the current
  graph. A later documentation cleanup may make the README/runbook PA36-era
  supersession wording more explicit.

## Findings and residual risks

No accepted material defect remains. All prior and PR-review low-risk findings
have a final disposition:

- corrected within the implementation: historical/current marker split, default
  PostgreSQL membership filtering, and privilege checks on the admin connection;
- rejected-with-reason: readability-only observations, incorrect raw/LF labeling
  assertions, and the required method renames in slice-origin inventories;
- deferred-with-owner: README/runbook wording consolidation, SQL-vs-Java
  collation hardening, docs17 pin fan-out, apply/check upgrade notes, audit-read
  RLS/minimization and access-event sequencing, shared-context ACL monitoring,
  and long-term review-evidence custody.

Remaining risks:

| ID | Risk | Owner / destination |
| --- | --- | --- |
| R1 | Frozen V018/V019/V020 verifiers pin the eleven-edge era; replay against an already twelve-edge provisioned database is unsupported and fails closed. | Controller/Database; later migration-verifier unit |
| R2 | README/runbook retain PA36-era seven/eleven wording under a partially explicit supersession note. | Documentation/Test Maintenance |
| R4 | TLS/pg_hba, credential custody, pool drain/rollback, deployment and production acceptance were not executed. | Platform/Security/Operations |
| R5 | The later audit endpoint, `Role.AUDIT`, `AUDIT_READ`/`AUDIT_READ_DENIED` access events and Outbox integration are not implemented. | PA45 operations audit-read work unit |
| RR-ACL | Five shared-context targets, including `audit_reader_role`, remain outside the exact 449-tuple monitored ACL set. | Database/Test Maintenance; later ACL-monitoring hardening |
| RR-AUDIT | The shared operations credential can read the full audit table after explicit role switching; endpoint row scoping, minimization and access events are deferred. | PA45 / Security |
| RR-DOC | Upgrade sequencing (`apply` before `check` for an existing eleven-edge DB) and apply-before-PA45-access-events guidance require a docs-only follow-up. | Database/Operations documentation |
| RR-EVIDENCE | Focused/full logs remain runner-local; future gates should retain reproducible evidence manifests. | Controller/Gateflow |

No residual risk is unclassified or ownerless.

## PR and issue state

- PR #57 is OPEN and DRAFT, base `main`.
- The accepted review head passed both hosted jobs and the PR is mergeable/clean
  at that head.
- No merge, approval, mark-ready action, GitHub reviewer request, external
  comment or issue mutation was performed.
- This work unit is not tied to a GitHub issue, so issue linking, closing
  keywords and closeout comments are not applicable.

## Next entry point

After the user merges PR #57, fetch the new `origin/main`, create a fresh managed
worktree and `codex/` branch from the merge commit, reread project execution
control and applicable design sources, and perform a fresh Phaseflow goal
confirmation for the later PA45 operations audit read foundation. That work unit
must not reuse this prerequisite branch, goal confirmation or authorization.

Final status: **PA45A complete at final closeout pass.**
