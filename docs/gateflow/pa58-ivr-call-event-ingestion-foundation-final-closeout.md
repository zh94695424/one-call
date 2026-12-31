# PA58 IVR call-event ingestion foundation — final closeout

## Disposition

- Work unit: `PA58-ivr-call-event-ingestion-foundation`.
- Status: **final closeout pass — work unit complete**.
- Draft PR: https://github.com/zh94695424/one-call/pull/71
- Branch: `codex/pa58-ivr-call-event-ingestion-foundation`.
- Base: `main` at PA57 merge/origin-main
  `eaf74490ba0ffe043b6b71c1abe2d19d81f4b434`.
- Accepted PR-review / hosted-evidence head:
  `27678d64daba3a59fc2afa673e881bf990bb0a43`.
- PR state at closeout intake: OPEN, Draft, MERGEABLE, `mergeStateStatus=CLEAN`.
- Exact-head GitHub Actions run
  [`52952355021`](https://github.com/zh94695424/one-call/actions/runs/52952355021)
  completed successfully on `27678d64...`: `classify`, `fast-contracts`,
  `fast-java`, `full-runtime` and `full-evidence` are all `SUCCESS`.

## What changed

- Added the frozen `POST /api/v1/ivr/calls/{callId}/events` implementation for
  a known committed parent: trusted boundary/filter/controller/binder
  composition, all 11 frozen event types and closed payloads, unavailable-only
  production verifier/cipher providers, and guarded customer-boundary routing.
- Added global `(IVR_EVENT, eventId)` replay/conflict handling, server-side
  semantic fingerprints, ordered call/leg/bridge/recording/terminal
  convergence, quarantine for contradictions, late/post-terminal absorption,
  UNKNOWN occupancy until valid reconciliation, heartbeat no-op receipts and
  server-receive-time authorization-expiry proof.
- Added atomic IVR/task/entitlement settling and release through the existing
  mandatory-witness owner seam: caller then parent/task locks, owner balance
  then reservation locks, savepoint/named-unique recovery, role and checkout
  restoration, redacted audit, and exact transaction-coupled Outbox facts.
- The accepted implementation scope is 55 paths: 13 new and 6 edited
  production Java files, 13 new and 17 edited test files, and 6 edited
  CI/build/documentation files. It adds 104 frozen test identities (64
  unit/web/architecture and 40 real PostgreSQL 16 native cases), bringing the
  current inventory to 269 classes / 2,716 tests (192/1,652 unit plus
  77/1,064 native).
- Documentation/build updates: bounded route, transaction, redaction and
  inventory guidance in `backend/README.md` and
  `docs/operations/ci-validation-layering.md`, plus enrolled source/CI/POM/XML
  guards in `.github/scripts/ci_validation.py`,
  `.github/scripts/test_ci_validation.py`, `.github/workflows/ci.yml` and
  `backend/pom.xml`.
- No V001-V024 migration, public OpenAPI change, new dependency/role/pool,
  production provider, live telephony or media/evidence lifecycle was added.

## What was verified

- Independent plan A/B review, bounded plan fix and plan re-review closed
  PA58-PR-A1..A4. Independent code A/B review, bounded code fix and code
  re-review closed PA58-CR-F1..F3 and the accepted corrections. Aggregate A/B
  deepreview and mandatory PR A/B review both returned no material finding.
- The single final-candidate clean full at
  `6b186343e35471b7ac3bdb7e169f8194f0e8e0dd` logged `BUILD SUCCESS`:
  Surefire 192 classes / 1,652 tests and Failsafe 77 classes / 1,064 tests,
  all with failures/errors/skips 0/0/0, real PostgreSQL 16.16
  (`server_version_num=160016`) and all 24 Flyway migrations. The retained
  PowerShell wrapper returned 1 only after Maven completed because of a
  trailing-CR exit argument; raw exit evidence and the Maven result are both
  recorded in Control. Clean full was not rerun.
- Final-byte evidence also passed: 92 CI helper tests, exact decoded
  source/CI/POM/XML inventories and 104 method identities, A1-A5 contracts
  (with canonical Git-LF copies for the unchanged frozen docs), exact decoded
  packaged route/firewall bodies, JAR SHA256
  `38e159427430a1886cccce2f10f65179af5bb89f2999cb2dc972f9571650fff2`,
  scope/hash audits and `git diff --check`.
- Hosted exact-head CI on `27678d64...` passed all five required jobs. This
  hosted result belongs to the accepted PR-review head named above, not to a
  later final-document bookkeeping commit.

## Finding status

- PA58-PR-A1..A4: fixed by the bounded plan fix, independently re-reviewed and
  closed.
- PA58-CR-F1 (High, impossible bridged terminal without answered callee):
  fixed with unit and real-PostgreSQL positive/negative coverage and
  independently re-reviewed.
- PA58-CR-F2 (Medium, behavioral assertion matrix): fixed by strengthening the
  existing 104 identities without adding/removing methods, and independently
  re-reviewed.
- PA58-CR-F3 (Medium, impossible replay status/reason shapes): fixed with
  closed pair validation and corruption tests, and independently re-reviewed.
- Accepted bounded corrections (`-00:00` rejection, null/blank verified callId
  mapping to malformed-provider 503, seam-specific firewall names): fixed and
  closed.
- No material PR-review finding, blocking open question or unclassified
  residual remains.

## Residual risks and owners

| Residual | Owner / destination |
| --- | --- |
| A narrow set of edge-test assertions (exact payload-time Problem level, stored bridge/recording exact-time IGNORE under UNKNOWN, exact-equality expiry and native invalid-input no-write) remains maintenance coverage rather than a production defect | IVR test maintenance |
| Production trusted verifier, no-line/ingress attestation, D10 cipher/key custody, provider latency/readiness and Q15/Q26 policy inputs remain unavailable-only in this foundation | IVR/Security/Provider and a separately confirmed production-provider work unit |
| Q28 scheduler/polling/retry/deadline policy is not implemented; this work unit only seeds allowed event-driven reconciliation observations | Metering/Operations, later scheduling work unit |
| Live telephony, B-leg local recovery, LINE/CLOUD acceptance, load/capacity and recording/media/evidence lifecycle remain unproved and outside S1 | Telephony/Media/Platform later work units |
| Cooperative locks do not constrain noncooperating SQL writers; database uniques/checks remain the operational backstop | IVR/Metering/Database operational ownership |
| Product policy values, retention windows and locked dependency/OpenAPI audit findings were not invented or remediated in this bounded scope | Product/Legal/Security policy work unit; Security/Platform dependency maintenance |

All residuals have an owner and destination. None blocks this bounded
implementation foundation.

## Issue and external actions

- `closingIssuesReferences` is empty and this work unit is not associated with
  a GitHub issue; no issue link, closing keyword or issue closeout comment is
  applicable.
- No merge, approval, mark-ready action, GitHub reviewer request, external
  comment, issue mutation or branch deletion was performed.
- This final closeout artifact and the Control update are the single permitted
  final-document commit. They do not change the accepted code or review bytes
  and are not used to chase another CI pass.

## Post-merge next entry

After the user merges Draft PR #71, fetch the updated `main`, create a fresh
managed worktree and `codex/parallel-development-v1` branch from the merge
commit, and land the user-approved parallel development governance v1 before
starting PA59 product implementation. V1 must make Controller the sole owner
of lane board/Control; allow at most one write implementation lane, one
next-unit planning/review lane and one read-only audit lane; run Reviewer A/B
on the same frozen diff with submission-before-peer-read isolation; serialize
the native PostgreSQL suite on one WSL host; protect POM/CI/migration/OpenAPI/
global-count/Control changes with shared locks and a merge train; and use a
ten-minute coordination heartbeat. PA59 product work starts only after v1
passes its own gateflow.

Merge remains user-authorized only. Do not merge, approve, mark ready,
request GitHub reviewers, post external comments or delete the branch from
this closeout.
