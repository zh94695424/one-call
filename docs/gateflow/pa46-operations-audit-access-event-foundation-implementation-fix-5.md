# PA46-S1 implementation fix 5 — code-review evidence reconciliation

## Identity And Boundary

- Task: `pa46-code-review-fix1-gpt-20261201-01`; date: December 1, 2026 (Asia/Shanghai).
- Role/runtime: GPT/high implementation-fix author / Codex CLI.
- Binding inputs: PA46 Control's code-review adjudication, the accepted cumulative plan, cumulative implementation artifact, unchanged fix-1 through fix-4, and both submitted reviews `docs/reviews/code-review-20261201-195000.md` and `docs/reviews/code-review-20261201-195001.md`.
- Resolve only Controller-accepted `F-PA46-CR-01` and record the verified A-O1 note (`F-PA46-CR-02`, already resolved by Controller evidence). No source, test, migration or acceptance-criterion change is authorized or made.
- Exactly two task-written paths: `docs/gateflow/pa46-operations-audit-access-event-foundation-implementation.md` and this new `docs/gateflow/pa46-operations-audit-access-event-foundation-implementation-fix-5.md`.

## F-PA46-CR-01 — Exact Frozen Inventory

Base/accepted plan `d556e61c9d323b82a4e9544bbc06e88eff5ecabb` to reviewed candidate `f918dffaeb32223526ba72a0d55c65d7b7b6fa84` contains **exactly 107 paths**. Implementation §9's original 96-path list plus §9.1's three additional distinct fixture paths and four fix artifacts gave the prior **103-path** inventory. Four paths were omitted from that evidence inventory:

| Path | Existing reviewed delta; unchanged by this task |
| --- | --- |
| `backend/src/test/java/com/onecall/archtests/container/CustomerSubjectActivationFixture.java` | Fixture move uses `greatest(clock_timestamp(), updated_at + interval '1 microsecond')` for monotonically advancing database timestamps. Status/revision changes and transition insertion are retained. |
| `backend/src/test/java/com/onecall/archtests/container/CustomerSubjectActivationsIT.java` | Historical INACTIVE revision-7 head receives older database `created_at` / `updated_at` values using `clock_timestamp() - interval '1 minute'`. Exact revision-8 and write-count assertions are retained. |
| `backend/src/test/java/com/onecall/archtests/container/MediaPlaybackIT.java` | Real-service tests use `scenario.claim().issuedAt()` as the fixed clock, retaining opening/denial/unavailability, transaction, snapshot and no-open assertions. |
| `docs/gateflow/project-execution-control.md` | Controller-owned evidence/gate record, not a task-authored change. |

Thus **103 + 3 test-only clock/setup paths + Control = 107**, equivalently **101 product/test/docs paths + five implementation/fix artifacts (implementation and fix-1 through fix-4) + Control**. Implementation §9.2 now records that exact union. Fix-5 is a new evidence-delta artifact, not a 108th member of the historical 107-path candidate.

The cumulative `CustomerSubjectActivationFixture.java` file received a later test-only clock/setup reconciliation initially omitted from the evidence inventory. Fix-1's sentence saying that its task did not edit `CustomerSubjectActivationFixture` is preserved verbatim in the unchanged historical artifact; it describes that task, not all subsequent cumulative changes. No assertions, product code or acceptance criteria were weakened. The defect was incomplete evidence inventory, not unreviewed production behavior.

## A-O1 — Verified V021 Blob Evidence

Control already resolved `F-PA46-CR-02` / A-O1; this task records and independently rechecks that evidence without rewriting the migration:

- Candidate V021 blob: `4839e9a41e951a6acf0fc0bd31b37cb5e75742ca`.
- Committed content: **LF/ASCII, 4,615 bytes**.
- SHA256: `03085c9eb7e1c667fd96237088cdcd4f2c7946024b321425efdb87fa30eadd75`.
- Windows working-copy CRLF is checkout serialization rather than the committed blob. The implementation's earlier equal raw/LF labels refer to LF content bytes, not the Windows raw working-copy hash.

## Validation Commands And Results

Read-only Git commands use the existing worktree metadata through argument/environment overrides, because the unchanged `.git` pointer contains a Windows drive path:

```bash
export GIT_OPTIONAL_LOCKS=0
export GIT_DIR=/mnt/d/codex-call/.git/worktrees/codex-call28
export GIT_WORK_TREE="$PWD"
git diff --name-only d556e61c9d323b82a4e9544bbc06e88eff5ecabb f918dffaeb32223526ba72a0d55c65d7b7b6fa84
git rev-parse f918dffaeb32223526ba72a0d55c65d7b7b6fa84:backend/src/main/resources/db/migration/V021__audit_access_event.sql
git cat-file blob 4839e9a41e951a6acf0fc0bd31b37cb5e75742ca > /tmp/pa46-fix5-v021-blob.sql
wc -c /tmp/pa46-fix5-v021-blob.sql
sha256sum /tmp/pa46-fix5-v021-blob.sql
file /tmp/pa46-fix5-v021-blob.sql
git diff --check
git diff --no-index --check /dev/null docs/gateflow/pa46-operations-audit-access-event-foundation-implementation-fix-5.md
```

- Frozen diff enumeration: exit 0, 107 paths; set equality against implementation §9 + §9.1 + the four §9.2 additions confirms exact membership with no missing or extra path.
- V021 commands: exit 0, exact blob/byte count/SHA256 above; `file` reports ASCII text, and byte inspection confirms LF with no CR.
- `git diff --check`: exit 0, no whitespace errors (existing Git line-ending conversion notices only). Whole-file `git diff --no-index --check /dev/null <path>` checks for both allowed artifacts exit 1 for file differences, with only LF-to-CRLF checkout notices and no whitespace errors; those exit-1 results are not represented as exit-0 checks.
- `/tmp/pa46-fix5-verify.py` checks task-entry SHA256 values for 2,732 existing tracked/untracked nonignored repository files, using `/tmp/pa46-fix5-entry-manifest.json`; only the implementation artifact changes and only fix-5 is added. No other existing path changes or disappears. All 21 V001–V021 files, source/tests, Control, reviews, fix-1 through fix-4, OpenAPI and docs/17 retain task-entry bytes.
- The same verifier compares V001–V020, all tracked OpenAPI paths and docs/17 with the accepted-plan Git objects (canonical LF where checkout CRLF applies) and confirms no frozen candidate diff for those paths. It also confirms unchanged code/test/migration content against the reviewed candidate, plus internal inventory/hash/next-gate consistency of implementation and fix-5.
- This documentation-only task runs no compilation, Maven/npm/container tests, mutation experiment or 1.5-hour full-suite rerun. Temporary validation evidence lives under `/tmp`, not in the repository; nothing is staged.

## Retained Acceptance, Residuals And Proof Limits

Implementation remains accepted **for the tested code candidate**, not production readiness. The supplied Controller full run remains the runtime proof: Windows Temurin JDK 21 / Docker Desktop 29.9.2 / PostgreSQL 16.15, clean verify exit 0 / BUILD SUCCESS at `2026-12-01T19:35:36+08:00`, Surefire 145 classes / 1304 tests and Failsafe 54 classes / 826 tests, all zero failures/errors/skips. Neither independent reviewer nor this fix author reran that suite or independently established its raw XML totals. Reviewer B's targeted Maven attempt stopped before tests on WSL `UtilBindVsockAnyPort: socket failed 1`.

Implementation §15 and plan §14.2 retain every residual classification, owner and destination: R-PA46-02 timestamp range/precision → PA45/Security; -04 defensive branch → PA46/Backend later Operations hardening; -05 post-commit over-recording → PA46/Backend; -06 owner/superuser/not-WORM → PA46/Security later database/ACL hardening; -07 wider PA45 ACL surface → PA45/Security later ACL unit; -08 read model/index → PA46/Operations later read-surface unit; -09 JSON width/stringification → PA45/Backend later work; -10 retention/purge → Operations/Backend, docs17 Q13; -11 actor/reason extension → PA46/Security audit-conformance; -12 shared-pool capacity/latency → later capacity unit, docs18; -13 metrics/alerts → PA46/Operations observability/security-operations; -14 amplification/growth/starvation → PA46/Security + Operations, docs17 Q13/docs18. Denial+NULL is not deferred. Supplemental fixture risks remain bounded: clock convergence deadline/private-field injection, deterministic clocks not measuring wall-clock passage, bounded connection retries not solving host port exhaustion, and genuine expiry/database-clock/JDBC failures.

Control's `F-PA46-CR-03` / A-O3 remains deferred-with-owner to **PA46 Backend test hardening**: a real SQL-aborted PostgreSQL transaction before appender cleanup-after-`P0001` is not exercised at that layer by mocks. A-O6's trusted caller fingerprint remains later PA46/Security ACL/database hardening; A-O7/A-O8 retain timestamp/capacity/amplification destinations. A-O4 remains rejected as cosmetic; A-O5 is intended fail-closed behavior. No such item is silently fixed or promoted to proven here.

All previous proof limitations remain: no separately reported transient database mutation red/green/restoration, per-scenario measured latency/count output, independent raw XML audit, literal raw-CRLF/PowerShell docs pass, production provisioning, production capacity, attack resistance or broad availability guarantee. Historical docs scope-guard incompatibility and LF-projection distinctions remain disclosed; controller acceptance does not manufacture those results.

## Stop And Next Gate

Evidence correction delivered; independent acceptance of the correction remains pending. **Next gate: independent code review re-review of the corrected evidence delta against the same 107-path candidate**, not accepted slice commit and not aggregate deepreview. This task stops before entering re-review. No staging, commit, push, PR creation/update, merge, approval, mark-ready action, reviewer request or external comment occurs. No code/test/migration bytes or other repository paths are modified.
