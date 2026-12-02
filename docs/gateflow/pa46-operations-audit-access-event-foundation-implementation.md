# PA46-S1 — Cumulative Implementation And Validation Record

- Task: `pa46-impl-production-gpt-20261130-01`.
- Role/runtime/provider: PA46-S1 first sequential production/docs file-owner / Codex CLI / GPT high reasoning.
- Date: 2026-11-30 (Asia/Shanghai).
- Evidence update: `pa46-implementation-evidence-gpt-20261201-01`, 2026-12-01 (Asia/Shanghai); this update changes only this implementation artifact.
- Code-review evidence correction: `pa46-code-review-fix1-gpt-20261201-01`, 2026-12-01 (Asia/Shanghai); changes only this artifact and creates `docs/gateflow/pa46-operations-audit-access-event-foundation-implementation-fix-5.md`. Earlier task-local scope statements remain historical; the corrected frozen-candidate inventory is §9.2.
- Workspace: `/mnt/c/Users/Administrator/.codex/worktrees/pa46-operations-audit-access-event-foundation/codex-call`.
- Branch: `codex/pa46-operations-audit-access-event-foundation`; HEAD/accepted-plan commit: `d556e61c9d323b82a4e9544bbc06e88eff5ecabb`.
- Binding plan: `docs/gateflow/pa46-operations-audit-access-event-foundation-plan.md`, 1,073 lines, SHA256 `f5aacc45b030dc1a1816203b9baf22b87abdb10bad7f53e70306fca371d39cb0`; read in full, unchanged. Fix-4 closure was also read; its total lifecycle correction is implemented.
- **Cumulative status: implementation accepted by controller validation of the tested code candidate.** Windows-native clean full verify passed: Surefire 145 classes / 1304 tests and Failsafe 54 classes / 826 tests, all with zero failures, errors or skips. Sections 1–7 preserve first-owner phase evidence; historical second-owner and supplemental fixture-fix evidence is retained below, superseded for current validation status by §10.1. Both independent code reviews have now run; Control accepts the code in substance but requires correction and independent re-review of `F-PA46-CR-01` before the code-review gate can pass. The next required gate is independent code review re-review of the corrected evidence delta against the same 107-path candidate. Acceptance is limited to this tested branch candidate, not production readiness.

## 1. Prior Attempt And Invocation Boundary

This replaces the prior incomplete implementation report with current production-phase evidence. The prior attempt explicitly implemented nothing; its baseline tests/OpenAPI results are historical evidence, not validation of this candidate. No prior green result is carried forward as PA46 behavior proof.

The Windows-style `.git` pointer is unchanged. Read-only Git uses `GIT_OPTIONAL_LOCKS=0 git --git-dir=/mnt/d/codex-call/.git/worktrees/codex-call28 --work-tree="$PWD" ...`. Invocation already had modified `docs/gateflow/project-execution-control.md`, untracked `.codex`, and this prior untracked implementation report. Control was saved/hashed and remains byte-identical to invocation; it is not a task-authored change. Private `.codex` state remains untouched.

First-owner edits were limited to the 15 paths below. That phase made no test, POM, CI, OpenAPI, V001–V020, docs/17 or Control edits; the cumulative implementation inventory and separately authorized supplemental fixture evidence are recorded in §9. Changes use `apply_patch`; because no standalone patch tool is exposed in this runtime, the available `apply_patch` executable is invoked through the terminal. Original CRLF serialization is restored mechanically after patches to existing CRLF files; new Java/SQL/artifact files use LF. README/runbook old bytes, not merely normalized text, are preserved. The 2026-12-01 evidence update edits none of those other paths, including the supplemental fixes/artifacts, source, tests, migrations, docs/12, docs/14, docs/17, OpenAPI, CI, POM, README, Control, reviews, `.codex` or private files.

## 2. Exact Changed Paths

- `backend/src/main/resources/db/migration/V021__audit_access_event.sql` (new)
- `backend/src/main/java/com/onecall/core/operations_iam/subjectread/OperationsAuditAccessEventPort.java` (new)
- `backend/src/main/java/com/onecall/core/operations_audit/internal/operationsread/JooqOperationsAuditAccessEventAppender.java` (new)
- `backend/src/main/java/com/onecall/core/operations_iam/subjectread/OperationsAuditReadService.java`
- `backend/src/main/java/com/onecall/core/operations_iam/internal/auditread/DefaultOperationsAuditReadService.java`
- `backend/src/main/java/com/onecall/core/operations_iam/internal/auditread/OperationsAuditReadConfiguration.java`
- `backend/src/main/java/com/onecall/core/operations_iam/internal/web/OperationsAuditReadController.java`
- `backend/src/main/java/com/onecall/core/operations_iam/internal/web/OperationsBoundaryFilter.java`
- `backend/src/main/java/com/onecall/core/operations_iam/internal/web/OperationsWebConfiguration.java`
- `backend/src/main/java/com/onecall/core/operations_iam/internal/subjectread/OperationsSubjectReadPersistenceConfiguration.java`
- `backend/ops/postgresql/pa25-runtime-identities.sql`
- `docs/14-production-data-model-and-flyway-schema-spec.md`
- `backend/README.md`
- `docs/operations/pa25-production-database-identity-provisioning-runbook.md`
- `docs/gateflow/pa46-operations-audit-access-event-foundation-implementation.md`

## 3. Implemented Decisions And Invariants

### 3.1 Schema and intrinsic ACL

V021 follows the accepted SQL exactly, excluding the plan's non-product inline defensive-branch comment. It creates only the audit-owned, nine-column `audit.audit_access_event`, its PK/trace UNIQUE, all named domains, and the exact three-branch lifecycle CHECK with outer `IS TRUE`. Nullable success is preserved; both denial+NULL shapes are excluded by the table predicate and the function guard. The six admitted lifecycle classes are one employee success, one SERVICE/null-actor UNAUTHENTICATED denial, and four employee classified denials.

UPDATE/DELETE row and TRUNCATE statement triggers reuse `audit.reject_row_mutation`. There is no FK, secondary retrieval index, default-ACL change, new role or graph edge. The SECURITY DEFINER function has fixed `search_path=audit, pg_temp`, a constant AUDIT object, trace replay/conflict, and no recursive fact append. PUBLIC privileges are revoked; the sole runtime addition is operations_iam_role EXECUTE, with no table grant. Runtime 42501 versus owner P0001 behavior still needs PostgreSQL proof.

The PA25 frozen array is exactly the old 449-row prefix plus one seven-field EXECUTE tuple; history is the unchanged 20-row prefix plus V021, Flyway checksum **134234351**, description `audit access event`. The new routine manifest follows `audit.append_fact`; three ACL guards are 450 and the sole history guard is 21. Reversing only this delta reconstructs the entire invocation PA25 text exactly, including the role graph. The actual historical test generator is intentionally not edited here.

### 3.2 Appender and transactions

The redacted `AccessEvent` port stays in the existing named interface. The audit-owner appender is lazy, persistence-profile/read-feature gated and named `operationsAuditAccessEventAppender`. It computes the accepted newline-joined UTF-8 SHA-256 fingerprint (UTC ISO_INSTANT, microsecond truncation, lowercase UUIDs, null `-` sentinels, no trailing newline), and calls only `SELECT audit.append_access_event`.

Dedicated `operationsSubjectReadAuditAccessEventTransactionManager` and `operationsSubjectReadAuditAccessEventTransactionTemplate` reuse the guarded four-connection read pool with REQUIRES_NEW / READ_COMMITTED / read-write / timeout 5; rollback-on-commit-failure and guarded cleanup are enabled. Their qualifiers satisfy the existing operationsSubjectRead prefix guards. The existing read-only REPEATABLE_READ transaction and pure reader are untouched.

The appender asserts template configuration, a bound active read-write JDBC transaction, the same physical connection, JDBC isolation/autocommit/read-only flags, pa36_operations session identity, backend PID, transaction ID and transaction_read_only. It sets and witnesses 2000ms/250ms/5000ms local timeouts; switches to operations_iam_role, witnesses before and after append, then restores NONE and witnesses the login. A SQL-aborted transaction can prevent explicit cleanup; the original failure is preserved, cleanup is suppressed, rollback/guarded pool cleanup remains mandatory and the call fails closed. No result is released before transaction completion. Any append failure maps to sanitized SERVICE_UNAVAILABLE with best-effort fixed WARN marker `OPERATIONS_AUDIT_ACCESS_APPEND_FAILED` plus only a fixed class (CONFLICT, ARGUMENT_INVALID, SQL_FAILURE or POOL_TIMEOUT), never exception/SQL/token/actor/trace content.

### 3.3 Service and exact-route authentication denial

`list(caller, raw, traceId)` passes the unchanged boundary trace through the controller. The service takes an event provider and a system-UTC Supplier clock; its package-private deterministic constructor also takes LongSupplier then Supplier<Instant>. Time is captured once per call. The read transaction completes first; success including an empty page then appends AUDIT_READ before page release. The exact frozen denial set appends AUDIT_READ_DENIED after read rollback, then rethrows the original denial. UNAUTHENTICATED maps to SERVICE/null; other mapped reasons use the employee id. Infrastructure/internal/unmapped codes append nothing. Missing/null/failing ports fail closed; denial persistence failure replaces the original denial with 503.

The service has exactly eight budget checkpoints and one occurrence of the five-second nanosecond literal. Authority/projection/validation/cursor ordering is preserved; all source from `validate` through the existing projection/comparison/helpers is byte-equivalent after LF normalization. The pure reader is untouched. Runtime A2/HTTP equivalence still requires the second owner's regression tests.

The filter's auditRead flag follows the complete draft statement, leaving the GET expression and ERROR branch unchanged. Only exact admitted GET audit-route authenticator UNAUTHENTICATED failures append SERVICE/null UNAUTHENTICATED before the original 401. It uses the same trace and never enters the service on this branch. Append failure, missing provider or null id gives 503, including flag-off credential probes; authenticator infrastructure failures and rejected routes/methods append nothing. Both filter registrations pass the same provider. No endpoint or OpenAPI change is made.

### 3.4 Documentation

Docs/14 contains the accepted EOF §4A.1 nine-column appendix, exact expanded lifecycle constraint, §10.6A function contract, narrowly amended ownership/write/grant/retention/migration/closure entries and new fail-fast §13.12/§13.13 checks. Current counts are **45 tables / 532 columns / 28+17**, while the frozen **44 / 523 / 28+16** baseline remains intact. The new checks explicitly normalize temporary copies for CRLF-safe shell matching; they do not normalize or alter frozen repository blocks. §13.13 pins all pre-amendment structural marker blocks and the frozen wave body.

README/runbook each receive exactly one PA46 Current Provisioning Boundary section, after PA45A and before the actual historical-body marker. Removing only that insertion reproduces every invocation byte. Inline mentions of the historical marker, PA42/PA45A bodies and the full historical body remain unchanged. Current counts are 21/450/customer92; consumer-path counts are unchanged. Capacity, retention, probe amplification and observability owners remain disclosed, not claimed fixed.

## 4. Commands And Results

### 4.1 Main compile (only Maven phase run)

From `backend`:

```bash
JAVA_HOME=/opt/jdk21 PATH=/opt/jdk21/bin:$PATH ./mvnw -B -ntp -DskipTests compile
```

- Initial invocation: exit **0**, BUILD SUCCESS, 359 main sources, 33.146 s; `/tmp/pa46-production-compile.log`.
- Final invocation: exit **0**, BUILD SUCCESS, 32.718 s, finished `2026-11-30T22:11:18+08:00`; `/tmp/pa46-production-compile-final.log`.
- Non-fatal warnings: unavailable JAXB XmlAccessType annotation class and existing deprecated API usage in CustomerOrderSemantics. No unrelated dependency/source fix is attempted.
- No test-compile, unit/container test, full verify, npm command or test report inventory is run in this phase. Old test constructor/list call sites intentionally still need second-owner updates; no test compilation success is claimed and no unexecuted failure is invented.

### 4.2 Deterministic production/schema checks

From repository root:

```bash
python3 /tmp/pa46-production-checks.py
GIT_OPTIONAL_LOCKS=0 git --git-dir=/mnt/d/codex-call/.git/worktrees/codex-call28 --work-tree="$PWD" -c core.whitespace=cr-at-eol diff --check -- backend/src/main backend/ops backend/README.md docs/14-production-data-model-and-flyway-schema-spec.md docs/operations/pa25-production-database-identity-provisioning-runbook.md
```

Both exit **0**. Check output: `/tmp/pa46-production-checks.log`. Checks assert V001–V020/docs17/inherited Control raw identity; exact accepted SQL; 450/21 manifests with unchanged prefixes, exact reverse delta and role graph; actual V021 Flyway line-wise CRC32; unchanged validation/projection helper suffix; unchanged GET and ERROR expressions; eight budgets/one deadline literal; prior README/runbook byte identity and consumer census; docs/14 whitespace/EOF; main inventory **359 Java + 24 resources = 383**. Test Java remains 250 and POM includes remain 52; those are pre-second-owner facts, not final totals.

A separate read-only `git diff --exit-code --quiet -- backend/src/test backend/pom.xml .github api/openapi docs/17-production-security-design-spec.md` exits **0**. No excluded surface was edited. No production mutation/admin hook is present.

### 4.3 Docs/14 executable checks and limitations

The existing file and frozen inputs are CRLF. Initial direct bash execution of historical §13.1/§13.2/§13.2.1/§13.2.2/§13.8 failed anchored expressions (zero dictionary rows, missing section, or S3 function-wave mismatch). Raw §13.3 initially exited 0 without extracting any script; that vacuous result is explicitly NOT credited. Initial §13.4 also encountered the unchanged Windows Git pointer. These are recorded failures, not green product evidence. The first new-check attempt exposed heading literals inside its own code block; anchored heading matching corrected that before final validation. A transient docs-patch context-format failure changed no repository file.

Existing historical scripts were subsequently extracted unchanged into `/tmp/pa46-docs-<section>-<index>.sh` and run against a **temporary canonical-LF mirror** of the relevant docs, accepted inputs and V021 at `/tmp/pa46-docs-lf-check`; repository bytes remained unchanged. Harness: `python3 /tmp/pa46-run-doc-checks.py`; result listing: `/tmp/pa46-docs-check-results.log`; each command's stdout/stderr: `/tmp/pa46-docs-<section>-<index>.sh.lf.log`.

| Section | Execution / result |
| --- | --- |
| 13.1 | unchanged bash block, LF mirror: exit 0; headings, dictionary/function counts and terms pass |
| 13.2 | both unchanged blocks: exit 0; 13 exact dictionaries, 121 columns, ALL_EXACT |
| 13.2.1 | both unchanged blocks: exit 0; 23 exact dictionaries, 308 columns, ALL_EXACT |
| 13.2.2 | both unchanged blocks: exit 0; 8 exact dictionaries, 94 columns, ALL_EXACT |
| 13.3 | actual nonempty hash-pinned structural script, LF mirror: exit 0; catalog=44 matrix=44 waves=9 slices=13/23/8 invariants=40 lifecycle=28/16 fk_rows=81 key_sets=24 |
| 13.4 | NOT credited as a full pass: shell returned 0 in mirror despite `fatal: not a git repository`; its historical no-SQL scope guard is not applicable to this authorized migration phase. Canonical-LF accepted-plan/fix-6 hashes match, whitespace content checks pass separately; current task scope uses explicit Git override and baseline identity checks above. |
| 13.5 / 13.6 | each unchanged control block, LF mirror: exit 0 |
| 13.7 / 13.9 | non-executable behavior matrices inspected; unchanged historical text verified |
| 13.8 | unchanged control block, LF mirror: exit 0; S3 lifecycle/sensitive/immutability controls remain 8/8/8 |
| 13.10 | closure matrix inspected; only authorized current count/increment changes; no runtime acceptance inferred |
| 13.11 | non-executable historical limitations inspected and unchanged |
| 13.12 | final fail-fast command, actual repository root and LF mirror: exit 0; current 45/532/28+17, exact documented lifecycle matches V021, two triggers/one function; real frozen structural script emits full expected census |
| 13.13 | final fail-fast command, actual repository root and LF mirror: exit 0; EOF isolation, 8/8/8 and frozen marker/wave hashes pass |

Exact final new-check invocations: `bash /tmp/pa46-docs-13.12-0.sh` and `bash /tmp/pa46-docs-13.13-0.sh`, extracted from the new documented bash fences. PowerShell is unavailable (`command -v pwsh` found no executable); no PowerShell execution is claimed. LF dictionary counts are not substituted for an unrun PowerShell process. Historical docs/14 §13.4 and repository-wide raw CRLF shell behavior are not silently rewritten outside the accepted amendment.

### 4.4 Docker / PostgreSQL blocker

```bash
DOCKER_HOST=unix:///mnt/wsl/docker-desktop/shared-sockets/guest-services/docker.proxy.sock docker version --format '{{.Server.Version}}'
```

Exit **1**: `permission denied while trying to connect to the docker API at unix:///mnt/wsl/docker-desktop/shared-sockets/guest-services/docker.proxy.sock`; log `/tmp/pa46-production-docker-probe.log`. The supplied daemon may be healthy, but this sandbox cannot access it and approval policy is never. No PostgreSQL container started and no database behavior, effective ACL, trigger/constraint, replay/concurrency or pool-restoration runtime proof is claimed. Native main compilation is not blocked.

## 5. Docs/14 Handoff Identities

| Identity | SHA256 |
| --- | --- |
| Invocation raw CRLF | `0a65833d202e566e56f8c11bcd27734812a62a27e8c9c5342b42301720a17b31` |
| Invocation canonical LF | `bd898f2978c186cf1ccc41c83807f226c6b5aeb7121bc07486748e16453c8c58` |
| Current raw CRLF | `9e302169c837df1fa3c5f28182b786fe452a8fb75ea8bd21d0638a275a046670` |
| Current canonical LF | `b38304559c964ef157ebf0e3133759df8fb5c0364af8cd2f2739708b48e0a18f` |

Current docs/14 is 934,743 bytes / 5,123 LF delimiters. These are the exact two current hashes for the eight accepted-plan hash-pin sites; no test pin is changed in this phase. Re-measure if the second owner is authorized to change docs/14; do not copy historical hashes or repin unrelated frozen lines.

## 6. Exact Remaining Second-Owner Obligations

1. Update every constructor/list caller in plan §10.3: 15 filter test/helper constructions (including the fully-qualified architecture site), two non-main service constructions, 39 non-main audit-list calls; provide non-null-returning event mock for service/filter tests, independent traces, deterministic Supplier clock and the missing-port fail-closed configuration case. Main wiring is already implemented; do not add backward-compatible constructors that bypass persistence.
2. Add the appender unit class and both accepted PG16 event IT classes. Prove six-class table/function parity, both fresh-DB direct-owner denial+NULL `23514`/named-constraint cases with savepoint recovery, function P0001 controls, owner mutation triggers/runtime 42501, non-recursion, exact replay/stable conflict, exact ACL/default-ACL/ownership and successful/failed role/pool cleanup. Source-level checks above do not replace these.
3. Update PA45 integration proofs without narrowing catalog-wide coverage: tableDigests/changedTables union, singleton access-event deltas for every success/denial, no events for infrastructure/500 paths, trace-scoped counts, two direct page-call traces, A2/canary/HTTP/cursor/authority regression. Prove filter 1A cases, flag-off fail-closed, append failure precedence, bounded four-reader capacity and the eight-probe/two-valid healthy+saturated phases.
4. Implement the accepted historical PA25 generator changes with unique cuts/routine removal and immutable V019/V018 hashes. Preserve current449Oracle as historical; add current450Oracle. Keep the three frozen V020 replay/reject/preservation methods at explicit target020 (20/449), positive replay controls around each mutation, correct ACL/HISTORY failure category, and a separate 020→021 exact-one-tuple method. Never replay frozen V020 SQL against 21 history rows.
5. Reconcile all §10.5 discovery sweeps and current-state guards/oracles/counts/manifests in §10.3; preserve every historical migration, oracle, reconstruction digest and frozen proof. Re-pin only the docs/14 line at the eight named hash sites. Regenerate the independent whole-filter source pins/hashes/census while preserving GET and ERROR bytes, qualifier guards and timeout literal semantics.
6. Update POM closed Failsafe allowlist **52→54** for the two new ITs, CI exact method/report inventories and measured aggregate hashes/totals. Keep existing CustomerOrdersReadIT registration and all 16 methods; preserve ten existing customer-order privilege methods with the renamed latest-state method and add the disjoint V021 method for 11 total. Main files/resources are currently 359/24/383, but test/CI totals must be measured after test implementation, never guessed.
7. Perform accepted mutation red/green/restoration proof (§8.3) against a saved implemented candidate, with a transient admin-only unexpected employee write and no shipped hook; record exact assertion red, restored green, hashes and empty candidate-relative restoration diff. Perform include-removal non-vacuity and prove both new Failsafe reports' exact methods/no skips. Temporary production-file mutation requires coordinated sequential ownership and complete restoration, not a lasting production edit.
8. After accessible Docker/PG16 is provided, run the focused tests, complete `-Pcontainer-smoke verify`, OpenAPI locked `check:s3`, and required full report/source/docs reconciliation at the authorized later validation phase. This first-owner task deliberately does not run full verify or transition to review. Resolve/accurately document the historical §13.4 scope-check non-applicability and PowerShell availability without unauthorized frozen-doc rewrites.
9. Extend this progress artifact with actual test/CI/runtime results, re-measured manifests, mutation evidence, remaining failures and Controller-authorized next gate. Do not claim acceptance from this production-phase record.

## 7. Residuals And Stop Boundary

Accepted residuals remain assigned exactly as plan §14: bounded request/pool capacity and latency (capacity / docs18), unauthenticated probe write amplification/starvation (Security + Operations / docs17 Q13 and docs18), permanent-row retention/purge (Operations/Backend / Q13), observability beyond the fixed marker (Operations), future reason/actor-domain extension (Security), serialization-after-commit over-recording, owner-trigger/WORM limitations, broader ACL/read-model and existing PA45 risks. No new mitigation/readiness claim is made.

No source implementation blocker remains for this owned phase. **Runtime proof is blocked by Docker socket permission; tests/manifests and full slice evidence are intentionally incomplete.** No runtime PostgreSQL green result, test-compile result, aggregate test total, acceptance, production readiness or code-review transition is claimed.

Stopped after production/docs implementation, deterministic checks and main compile. No staging, commit, branch creation, push, PR, merge, approval, mark-ready action, reviewer request, external comment or code review occurred. Next owner continues the same PA46-S1 implementation gate with tests/CI/manifests; this is not a transition to review.


## 8. Second Sequential Phase — Cumulative Implementation Result

- Task: `pa46-impl-tests-gpt-20261130-01`; role: PA46-S1 tests/manifests/validation implementation owner (second sequential file-owner); provider/runtime: GPT high reasoning / Codex CLI; date: 2026-11-30 Asia/Shanghai.
- Binding inputs remain the accepted plan/commit/hash at the top of this record, accepted fix-4, and the exact inherited production diff. No production fix or redesign was needed in this second phase. Sections 1–7 above are preserved first-owner evidence, not current cumulative validation claims; their phase-specific changed-path/next-owner statements are superseded by sections 8–16.
- **Historical second-owner result: implementation source/tests/manifests were present, but local gate validation was blocked by socket restrictions.** This is not the current disposition: final controller validation in §10.1 accepts the tested candidate. Both independent code reviews have since run; §16 makes independent code review re-review of the corrected evidence delta against the same 107-path candidate the next required gate. Historical unexecuted standalone proofs and literal docs limitations remain explicitly distinguished from full-run results; no production-readiness claim is made.

### 8.1 Schema, Function, Role, Grant And ACL Summary

V021 adds only `audit.audit_access_event` (9 columns, PK, unique trace, six named CHECKs), two append-only UPDATE/DELETE and TRUNCATE triggers using existing protection, and `audit.append_access_event(uuid,timestamptz,text,text,uuid,text,text)`. Total lifecycle uses `CHECK ((...) IS TRUE)` so both denial+NULL direct-owner cases are forbidden, not SQL-NULL-admitted. The definer function fixes its search path, provides fingerprint-equal replay and conflict rejection, and never calls `append_fact`. PUBLIC table/function privileges are revoked; the only new runtime privilege is EXECUTE for existing `operations_iam_role`. No new role/membership edge or runtime table SELECT/DML privilege is introduced. Current PA25 oracle is 450 tuples and 21 migrations; target-020 remains 449/20. These are implemented source/static assertions, not a claim of successful PG16 execution.

Docs/14 has the isolated PA46 EOF dictionary/closure increment (45 tables / 532 columns; lifecycle 28/17), preserving frozen S3 44/523 and 28/16 material and 8/8/8 controls. README/runbook guards and all eight delegated docs14 pins are reconciled without editing their frozen historical content. No OpenAPI or docs/17 modification.

### 8.2 Implemented Assertions And Findings Fixed

- New appender unit class: 11 tests, exact canonical UTF-8 bytes/no trailing newline and six fixed digests, microsecond truncation/binds, replay/conflict/error mapping, role/backend/transaction witnesses, strict TransactionTemplate settings, timeout/null/commit failures and PII-free log marker.
- New role IT: exact 11-method manifest; fresh PG16 per test, direct/runtime/owner 42501/P0001 boundaries, exact catalog constraints, both denial+NULL 23514 named-check negatives with savepoint recovery and no row/content delta, all six admitted lifecycle classes and table/function parity, replay/conflict, append-only/non-recursion and 450/21 PA25.
- New access-event IT: exact 16-method manifest; success/empty/paging/denials, authenticated cursor filter mismatch, filter-level 1A credential/route/flag cases, fail-closed ordering/distinct traces/A2, catalog-wide exact singleton write delta, infrastructure/scalar/append failure injection, four concurrent reads and bounded healthy/saturated 1A phases. Healthy scenario encodes eight probes plus ADMIN/OPS reads; forced saturation separately encodes sanitized failure. These assertions were unexecuted in the socket-blocked phase and now pass in the final controller run; no separate per-scenario measurements are supplied here.
- Seven service unit additions preserve the original 15 tests; deterministic unique traces, mapped denial rollback/append ordering, unmapped-code preservation, no event on internal/infrastructure failure, and fail-closed appender/port/cleanup cases. Configuration tests require the port; three web tests encode 1A/route reachability. All 15 direct filter test constructor sites/providers are wired without a production compatibility overload.
- Fixture compares catalog-wide table digests using sorted union and key-presence-aware deltas, scopes assertions to traces, supports flag on/off, and never truncates the append-only access table. PA45 integration expectations distinguish admitted append delta from zero-write infrastructure/scalar/EXPLAIN outcomes.
- CustomerOrderReadPrivilegesIT retains three explicit target-020 historical methods and all six mutations, each bracketed by clean positive controls; adds a separate V021 method. Latest callers advance to V021. PA25 reconstruction removes V021 history/tuple/routine before older layers and checks unique anchors; historical 449 and V019/V018 digests remain distinct from current 450.
- Current migration/history/range/hash/ACL/module/boundary/manifests are reconciled, not weakened; 001..021 is current and target020 is explicit historical. Frozen V001–V020 and historical filtered grants remain unchanged. POM has 54 includes (52+2); CI freezes the exact 11/16 new method sets and recalculates current/historical subtraction totals.
- Forced clean compilation found stale-target-hidden constructor call sites; fixed all compile errors. Expanded static tests exposed stale current guards and historical/raw-vs-LF pin confusion; fixed current guards while preserving explicit historical provenance. Final source-only checks have no unexplained inventory matches.

## 9. Exact Cumulative Changed Paths And Boundary

The original two-phase inventory is preserved below: 95 of the accepted 96 paths were changed, plus this separately authorized artifact (96 original cumulative task paths). The accepted `OperationsLifecycleRoleLeastPrivilegeIT.java` needed no change because its historical filtered oracle remained correct. Subsequent bounded fixture-only authorizations are itemized separately after this inventory, not retroactively folded into or used to expand the accepted plan boundary. Inherited Control was excluded from that task-authored inventory, but belongs to the frozen candidate and is included in §9.2; it remains untouched by this correction. Private `.codex` status remains excluded and untouched. No second-phase production changes, V001–V020 edits, OpenAPI/docs17 edits, commit, branch, push, PR, review, approval, mark-ready or external comment occurred.

- `.github/workflows/ci.yml`
- `backend/README.md`
- `backend/ops/postgresql/pa25-runtime-identities.sql`
- `backend/pom.xml`
- `backend/src/main/java/com/onecall/core/operations_audit/internal/operationsread/JooqOperationsAuditAccessEventAppender.java`
- `backend/src/main/java/com/onecall/core/operations_iam/internal/auditread/DefaultOperationsAuditReadService.java`
- `backend/src/main/java/com/onecall/core/operations_iam/internal/auditread/OperationsAuditReadConfiguration.java`
- `backend/src/main/java/com/onecall/core/operations_iam/internal/subjectread/OperationsSubjectReadPersistenceConfiguration.java`
- `backend/src/main/java/com/onecall/core/operations_iam/internal/web/OperationsAuditReadController.java`
- `backend/src/main/java/com/onecall/core/operations_iam/internal/web/OperationsBoundaryFilter.java`
- `backend/src/main/java/com/onecall/core/operations_iam/internal/web/OperationsWebConfiguration.java`
- `backend/src/main/java/com/onecall/core/operations_iam/subjectread/OperationsAuditAccessEventPort.java`
- `backend/src/main/java/com/onecall/core/operations_iam/subjectread/OperationsAuditReadService.java`
- `backend/src/main/resources/db/migration/V021__audit_access_event.sql`
- `backend/src/test/java/com/onecall/archtests/OperationsActivationReadWebTests.java`
- `backend/src/test/java/com/onecall/archtests/OperationsAuditReadConfigurationTests.java`
- `backend/src/test/java/com/onecall/archtests/OperationsAuditReadWebTests.java`
- `backend/src/test/java/com/onecall/archtests/OperationsCatalogDraftWebTests.java`
- `backend/src/test/java/com/onecall/archtests/OperationsCatalogVersionWebTests.java`
- `backend/src/test/java/com/onecall/archtests/OperationsOrderReadWebTests.java`
- `backend/src/test/java/com/onecall/archtests/OperationsSubjectsWebTests.java`
- `backend/src/test/java/com/onecall/archtests/OperationsTrialPolicyReadWebTests.java`
- `backend/src/test/java/com/onecall/archtests/architecture/CustomerBusinessNumberBoundaryTests.java`
- `backend/src/test/java/com/onecall/archtests/architecture/CustomerCatalogOfferReadAclBoundaryTests.java`
- `backend/src/test/java/com/onecall/archtests/architecture/CustomerEvidenceBoundaryTests.java`
- `backend/src/test/java/com/onecall/archtests/architecture/CustomerOrderCreationBoundaryTests.java`
- `backend/src/test/java/com/onecall/archtests/architecture/CustomerOrderReadBoundaryTests.java`
- `backend/src/test/java/com/onecall/archtests/architecture/CustomerSubjectActivationBoundaryTests.java`
- `backend/src/test/java/com/onecall/archtests/architecture/CustomerSubjectClaimBoundaryTests.java`
- `backend/src/test/java/com/onecall/archtests/architecture/CustomerSubjectDetailBoundaryTests.java`
- `backend/src/test/java/com/onecall/archtests/architecture/EvidenceRoleIvrAssociationAclBoundaryTests.java`
- `backend/src/test/java/com/onecall/archtests/architecture/OperationsActivationReadBoundaryTests.java`
- `backend/src/test/java/com/onecall/archtests/architecture/OperationsAuditReadBoundaryTests.java`
- `backend/src/test/java/com/onecall/archtests/architecture/OperationsCatalogDraftBoundaryTests.java`
- `backend/src/test/java/com/onecall/archtests/architecture/OperationsCatalogVersionBoundaryTests.java`
- `backend/src/test/java/com/onecall/archtests/architecture/OperationsIvrSessionReadBoundaryTests.java`
- `backend/src/test/java/com/onecall/archtests/architecture/OperationsLifecycleBoundaryTests.java`
- `backend/src/test/java/com/onecall/archtests/architecture/OperationsOrderReadBoundaryTests.java`
- `backend/src/test/java/com/onecall/archtests/architecture/OperationsSubjectReadBoundaryTests.java`
- `backend/src/test/java/com/onecall/archtests/architecture/OperationsTrialPolicyReadBoundaryTests.java`
- `backend/src/test/java/com/onecall/archtests/container/ActivationCommandRoleLeastPrivilegeIT.java`
- `backend/src/test/java/com/onecall/archtests/container/CustomerBusinessNumberReadPrivilegeIT.java`
- `backend/src/test/java/com/onecall/archtests/container/CustomerBusinessNumbersFixture.java`
- `backend/src/test/java/com/onecall/archtests/container/CustomerBusinessNumbersIT.java`
- `backend/src/test/java/com/onecall/archtests/container/CustomerCatalogOfferReadPrivilegesIT.java`
- `backend/src/test/java/com/onecall/archtests/container/CustomerCatalogOffersFixture.java`
- `backend/src/test/java/com/onecall/archtests/container/CustomerCatalogOffersIT.java`
- `backend/src/test/java/com/onecall/archtests/container/CustomerEvidenceIT.java`
- `backend/src/test/java/com/onecall/archtests/container/CustomerEvidenceReadPrivilegeIT.java`
- `backend/src/test/java/com/onecall/archtests/container/CustomerMeFixture.java`
- `backend/src/test/java/com/onecall/archtests/container/CustomerOrderReadPrivilegesIT.java`
- `backend/src/test/java/com/onecall/archtests/container/CustomerOrderRoleLeastPrivilegeIT.java`
- `backend/src/test/java/com/onecall/archtests/container/CustomerOrdersReadIT.java`
- `backend/src/test/java/com/onecall/archtests/container/CustomerSubjectClaimsIT.java`
- `backend/src/test/java/com/onecall/archtests/container/CustomerSubjectDetailReadPrivilegeIT.java`
- `backend/src/test/java/com/onecall/archtests/container/CustomerSubjectsIT.java`
- `backend/src/test/java/com/onecall/archtests/container/DatabaseRuntimeAclRbacHardeningIT.java`
- `backend/src/test/java/com/onecall/archtests/container/EvidenceMediaReadIT.java`
- `backend/src/test/java/com/onecall/archtests/container/EvidenceMediaReadRoleLeastPrivilegeIT.java`
- `backend/src/test/java/com/onecall/archtests/container/EvidenceRoleIvrAssociationAclIT.java`
- `backend/src/test/java/com/onecall/archtests/container/OperationsActivationReadRoleLeastPrivilegeIT.java`
- `backend/src/test/java/com/onecall/archtests/container/OperationsActivationReadsIT.java`
- `backend/src/test/java/com/onecall/archtests/container/OperationsAuditAccessEventRoleLeastPrivilegeIT.java`
- `backend/src/test/java/com/onecall/archtests/container/OperationsAuditAccessEventsIT.java`
- `backend/src/test/java/com/onecall/archtests/container/OperationsAuditFactsReadIT.java`
- `backend/src/test/java/com/onecall/archtests/container/OperationsAuditReadFixture.java`
- `backend/src/test/java/com/onecall/archtests/container/OperationsAuditReadRoleLeastPrivilegeIT.java`
- `backend/src/test/java/com/onecall/archtests/container/OperationsCatalogDraftLifecycleIT.java`
- `backend/src/test/java/com/onecall/archtests/container/OperationsCatalogDraftRoleLeastPrivilegeIT.java`
- `backend/src/test/java/com/onecall/archtests/container/OperationsCatalogProductReadRoleLeastPrivilegeIT.java`
- `backend/src/test/java/com/onecall/archtests/container/OperationsCatalogVersionRoleLeastPrivilegeIT.java`
- `backend/src/test/java/com/onecall/archtests/container/OperationsIvrSessionReadsIT.java`
- `backend/src/test/java/com/onecall/archtests/container/OperationsOrderReadRoleLeastPrivilegeIT.java`
- `backend/src/test/java/com/onecall/archtests/container/OperationsSubjectReadRoleLeastPrivilegeIT.java`
- `backend/src/test/java/com/onecall/archtests/container/OperationsSubjectReadsIT.java`
- `backend/src/test/java/com/onecall/archtests/container/OperationsTrialPolicyReadRoleLeastPrivilegeIT.java`
- `backend/src/test/java/com/onecall/archtests/container/PostgresContainerIT.java`
- `backend/src/test/java/com/onecall/archtests/container/ProductionDatabaseIdentityProvisioningIT.java`
- `backend/src/test/java/com/onecall/archtests/container/PublicShareAdmissionIT.java`
- `backend/src/test/java/com/onecall/archtests/container/SharingAdmissionRoleLeastPrivilegeIT.java`
- `backend/src/test/java/com/onecall/archtests/container/SharingQueryFixture.java`
- `backend/src/test/java/com/onecall/archtests/container/SharingQueryServiceIT.java`
- `backend/src/test/java/com/onecall/archtests/container/SharingRoleLeastPrivilegeIT.java`
- `backend/src/test/java/com/onecall/archtests/container/SubjectClaimRoleLeastPrivilegeIT.java`
- `backend/src/test/java/com/onecall/archtests/operations/OperationsActivationReadTestProviders.java`
- `backend/src/test/java/com/onecall/archtests/operations/OperationsAuditReadTestProviders.java`
- `backend/src/test/java/com/onecall/archtests/operations/OperationsCatalogProductReadTestProviders.java`
- `backend/src/test/java/com/onecall/archtests/operations/OperationsIvrSessionReadTestProviders.java`
- `backend/src/test/java/com/onecall/archtests/operations/OperationsOrderReadTestProviders.java`
- `backend/src/test/java/com/onecall/archtests/operations/OperationsSubjectReadTestProviders.java`
- `backend/src/test/java/com/onecall/archtests/operations/OperationsTrialPolicyReadTestProviders.java`
- `backend/src/test/java/com/onecall/core/operations_audit/internal/operationsread/JooqOperationsAuditAccessEventAppenderTests.java`
- `backend/src/test/java/com/onecall/core/operations_iam/internal/auditread/OperationsAuditReadServiceTests.java`
- `docs/14-production-data-model-and-flyway-schema-spec.md`
- `docs/operations/pa25-production-database-identity-provisioning-runbook.md`
- `docs/gateflow/pa46-operations-audit-access-event-foundation-implementation.md` (separately authorized artifact)

### 9.1 Separately Authorized Supplemental Fixture Evidence

The following four fix artifacts authorize only the listed fixture changes and their own evidence records. They do not authorize product redesign, weaker assertions, changes to V001–V021, or changes to the original plan boundary. All four artifacts remain unchanged by this evidence update.

| Authorization / evidence artifact | Fixture-only paths and bounded purpose |
| --- | --- |
| `docs/gateflow/pa46-operations-audit-access-event-foundation-implementation-fix-1.md` | `backend/src/test/java/com/onecall/archtests/container/MediaGatewayTransportIT.java`: align REAL-mode authority/playback clocks to the scenario; `backend/src/test/java/com/onecall/archtests/container/OperationsSubjectLifecycleFixture.java`: SELECT-only, 15-second bounded database-clock convergence with exact head/transition equality; `backend/src/test/java/com/onecall/archtests/container/OperationsSubjectLifecycleIT.java`: apply the same guard after two additional accepted subjects. |
| `docs/gateflow/pa46-operations-audit-access-event-foundation-implementation-fix-2.md` | `backend/src/test/java/com/onecall/archtests/container/MediaGatewayTransportIT.java`: align the STUB clock to the original scenario claim's issued time; retain all status, denial, transfer and latch assertions. |
| `docs/gateflow/pa46-operations-audit-access-event-foundation-implementation-fix-3.md` | `backend/src/test/java/com/onecall/archtests/container/CustomerBusinessNumbersFixture.java`: at most three connection attempts, only for a nested `BindException` containing `Address already in use`, with 25/50 ms backoff; no SQL statement retry or assertion change. This path already appears in the original inventory. |
| `docs/gateflow/pa46-operations-audit-access-event-foundation-implementation-fix-4.md` | `backend/src/test/java/com/onecall/archtests/container/PublicShareAdmissionIT.java`: compare replay expiry with PostgreSQL `clock_timestamp()` instead of host time; retain exact 1..2000 ms / 45-second policy bounds, without tolerance, sleep, retry or skip. |

These are five distinct fixture paths, two overlapping the original inventory (`CustomerBusinessNumbersFixture.java` and `PublicShareAdmissionIT.java`), plus four separately authorized fix artifacts. The supplemental union adds three fixture paths and four evidence artifacts to the original 96-path inventory, yielding the prior 103-path implementation/evidence inventory. That subtotal was incomplete for the frozen candidate; §9.2 adds the four omitted paths without rewriting these historical fix records. V001–V020 remain byte-identical; V021 remains the authorized additive migration. OpenAPI and docs17 remain unchanged.

### 9.2 Corrected Frozen Candidate Inventory — F-PA46-CR-01

The shared independent-review freeze is base/accepted plan `d556e61c9d323b82a4e9544bbc06e88eff5ecabb` to candidate `f918dffaeb32223526ba72a0d55c65d7b7b6fa84`. Its exact inventory is **107 paths = the prior 103-path inventory + three omitted test-only clock/setup paths + Control**. Equivalently, it is **101 product/test/docs paths + five implementation/fix artifacts (this artifact and fix-1 through fix-4) + Control**. The §9 list and §9.1 supplemental union remain the 103-path subtotal; the following four distinct additions complete its membership:

| Omitted frozen-candidate path | Reviewed change / evidence correction |
| --- | --- |
| `backend/src/test/java/com/onecall/archtests/container/CustomerSubjectActivationFixture.java` | A fixture move sets `updated_at=greatest(clock_timestamp(), updated_at + interval '1 microsecond')`, so database timestamps advance monotonically while retaining the same status/revision move and transition insert. |
| `backend/src/test/java/com/onecall/archtests/container/CustomerSubjectActivationsIT.java` | The inserted historical INACTIVE revision-7 head explicitly receives `created_at` and `updated_at` from `clock_timestamp() - interval '1 minute'`; the exact revision-8 and write-count assertions remain unchanged. |
| `backend/src/test/java/com/onecall/archtests/container/MediaPlaybackIT.java` | Real-service test calls pass `scenario.claim().issuedAt()` into the test helper and use `Clock.fixed(now, ZoneOffset.UTC)` instead of the host clock; opening, denial, unavailability, snapshot, transaction and no-open assertions remain intact. |
| `docs/gateflow/project-execution-control.md` | Controller-owned evidence/gate record, included in the reviewed candidate but not authored or changed by this fix. |

The cumulative `CustomerSubjectActivationFixture.java` file received a later test-only clock/setup reconciliation that was initially omitted from the evidence inventory. Fix-1's statement that its task did not edit `CustomerSubjectActivationFixture` remains unchanged as task-local historical provenance; it is not a claim that the cumulative candidate never changed that file. These three small test-only diffs weaken no assertions, product code or acceptance criteria and change no product behavior. This correction documents already-reviewed candidate bytes; it does not modify them or expand implementation authorization.

Fix-5 is the new evidence-delta artifact for this correction, **not a 108th member of the historical 107-path frozen candidate**. Only this implementation artifact and the new fix-5 are task-written paths. Code/test/migration bytes, fix-1 through fix-4, Control and both submitted reviews remain unchanged.

## 10. Validation Commands And Exact Results

### 10.1 Authoritative Final Controller Validation — 2026-12-01

The controller verified the final current bytes on Windows Temurin JDK 21, using the Maven wrapper, Docker Desktop server **29.9.2**, and PostgreSQL **16.15**. These are supplied authoritative controller results, not a full-suite rerun in this sandbox.

| Final command / evidence | Verified result |
| --- | --- |
| `backend/mvnw.cmd -B -ntp -Pcontainer-smoke clean verify` | Exit **0**, **BUILD SUCCESS**, total time **1:34 h**, finished **2026-12-01T19:35:36+08:00**. |
| Surefire | **145 classes, 1304 tests, 0 failures, 0 errors, 0 skipped**. |
| Failsafe | **54 classes, 826 tests, 0 failures, 0 errors, 0 skipped**. |
| Combined | **199 classes, 2130 tests, 0 failures, 0 errors, 0 skipped**. |
| PA46 new integration classes within the full Failsafe aggregate | `OperationsAuditAccessEventRoleLeastPrivilegeIT` **11/11**; `OperationsAuditAccessEventsIT` **16/16** internally. These 27 tests are included in, not additional to, 826/826. |
| Durable controller full log | `C:\Temp\pa46-full-verify-final2-20261201.log`; external controller evidence, **not a repository path**. |

The successful clean full run supersedes the earlier socket/setup/timing failures as the candidate's implementation-validation result. It exercises the registered PostgreSQL behavior, ACL/lifecycle/replay, concurrency, exact write-delta, failure-injection and bounded healthy/saturated scenarios without weakening their assertions. It does not establish unreported per-scenario timings, a separately performed transient database mutation experiment, literal PowerShell/docs execution, attack resistance, production capacity, or general production readiness. Implementation remains accepted for the tested code candidate. Both independent code reviews have since run; the next required gate is independent code review re-review of the corrected evidence delta against the same 107-path candidate (§16). This documentation-only correction does not rerun or replace the controller's full-suite evidence.

### 10.2 Resolved Validation History And Four Bounded Fixture Fixes

- Earlier Linux sandbox runs could not bind embedded HTTP sockets or connect to Docker. The 82 Surefire context errors and 27 PA46 Docker setup errors below were environment failures, not failed product assertions. Local fix-phase compilation successes were not runtime proof; final Windows-native verification supplies that runtime evidence.
- Before fix 1, controller observations were media 8 tests / 2 failures, lifecycle least privilege 12 / 3 failures and subject lifecycle 24 / 8 failures; `CustomerSubjectClaimsIT` passed 24/24 and was untouched by that fix. Source inspection identified host/database/scenario clock-domain mismatches, not a demonstrated PA46 production defect. Fix 1 aligned REAL media clocks and bounded lifecycle fixture convergence; its controller rerun passed lifecycle 12/12 and 24/24, while media remained 5/8. Fix 2 aligned the remaining STUB clock without relaxing HTTP or latch assertions.
- Earlier PostgreSQL 16.15 full verification passed Surefire 1304/1304 but reported Failsafe 824/826, with two pre-assertion connection errors in `CustomerEvidenceIT`; an independent rerun passed 24/24. A subsequent full run encountered the same Windows ephemeral-port `Address already in use` / `getsockopt` conflict in `CustomerBusinessNumbersIT.inactiveMissingAndForeignOrganizationsOrMembershipsAreForbidden`. Fix 3 bounded retries solely for that exact connection-opening cause; production connections and SQL assertions were unchanged.
- The pre-fix-4 clean verify again passed Surefire 1304/1304 and reported Failsafe 824/826, with the reported sole failing method `PublicShareAdmissionIT.lostResponseRetryReconstructsWithoutSecondAdmission`: 2041 ms measured against 1..2000 ms by subtracting host time from database-derived expiry. Fix 4 used the same PostgreSQL clock domain and preserved the strict bounds. Do not infer two failing methods from that aggregate; the artifact identifies one.
- All four bounded fixture fixes are included in the final clean successful run in §10.1. Their earlier local Docker blockers and pending-controller-rerun statements remain valid historical evidence, not current gate blockers or production-defect classifications.

### 10.3 Historical Second-Owner Local Commands And Results

The following historical Maven commands ran from `backend` with `JAVA_HOME=/opt/jdk21`, Java 21 first on PATH, Mockito startup agent `JAVA_TOOL_OPTIONS=-javaagent:/root/.m2/repository/org/mockito/mockito-core/5.23.0/mockito-core-5.23.0.jar`, and the supplied Docker Desktop socket in DOCKER_HOST. No external browsing or dependency upgrade was needed. Pending/not-passing statements in this historical subsection describe that phase only; §10.1 supplies the final successful totals.

| Command / check | Exit and measured result |
| --- | --- |
| `./mvnw -B -ntp clean test-compile` during correction, then latest `./mvnw -B -ntp test-compile` | Final exit 0; latest invocation recompiles all 253 test source files after final container edits. |
| `./mvnw -B -ntp -Dtest='OperationsAuditReadServiceTests,JooqOperationsAuditAccessEventAppenderTests,OperationsAuditReadConfigurationTests,OperationsSubjectReadConfigurationTests,OperationsCatalogVersionConfigurationTests,OperationsAuditReadBoundaryTests,OperationsOrderReadBoundaryTests,CustomerCatalogOfferReadAclBoundaryTests' test` | Exit 0; exact §13.1 loop: 72 tests, 0 failures/errors/skips. Latest run 38.542 s, finished 22:58:01+08:00. |
| Expanded focused/static/fixture loop | Exit 0; 229 tests, 0 failures/errors/skips; 1:47 min, finished 22:47:41+08:00. Subsequent edits are container-only and were recompiled. |
| `./mvnw -B -ntp -Pcontainer-smoke verify` | Exit 1; 145 Surefire report classes, 1304 tests, 0 failures, 82 errors, 0 skips; 3:53 min. 1222 tests complete without error. Fails before container phase, not a successful full verify. |
| `./mvnw -B -ntp -Pcontainer-smoke -Dit.test='OperationsAuditAccessEventRoleLeastPrivilegeIT,OperationsAuditAccessEventsIT' failsafe:integration-test failsafe:verify` | Exit 1; 2 report classes / 27 tests, 0 failures, 27 Docker-environment errors, 0 skips. Repeated after latest compilation with same result. Reports exist but are NOT passing method proofs. |
| Extracted exact CI source/POM/historical method inventory assertions | Exit 0; exact new 11/16 sets, all 54 includes, current/historical inventories pass. XML full-report validation is deliberately not claimed. |
| `cd ../api/openapi && npm run check:s3` | Exit 0; 49 operations; 18/21/6/3/1 distribution; security catalog/map clean. Existing exact locked install reused: 265 installed version/resolved/integrity tuples match lock; only optional Darwin-only fsevents omitted on Linux. Node 22.23.4 / npm 10.9.9; no lock/package changes. |

Full-run error classification: 20 first context failures contain `SocketException: Operation not permitted` from embedded Tomcat localhost bind; 62 repeated context-load failures are Spring's failure-threshold fallout. All 82 are socket-blocked context errors, not failed assertions. The 62 threshold messages do not count as test skips (Surefire skipped=0). No unrelated test fix or exemption was added.

Source inventory: 359 main Java + 24 main resources = 383 main files; 253 test Java. Historical manifests are 380 (exclude V019/V020/V021) and 379 (exclude V018/V019/V020/V021). Executable inventory is 145 unit classes / 1304 methods plus 54 container classes / 826 methods = 199 classes / 2130 methods; 2131 annotation lines. At the historical local stop these were source/registration totals, not successful execution totals. The final controller run now confirms 199 classes / 2130 successful tests (§10.1); this update does not claim an additional independent raw XML/CI audit.

Expanded loop exact passing class set (32 classes): `./mvnw -B -ntp -Dtest='com.onecall.archtests.architecture.BootstrapDependencyBoundaryTests,com.onecall.archtests.architecture.CustomerApiBoundaryTests,com.onecall.archtests.architecture.CustomerBusinessNumberBoundaryTests,com.onecall.archtests.architecture.CustomerCatalogOfferBoundaryTests,com.onecall.archtests.architecture.CustomerCatalogOfferReadAclBoundaryTests,com.onecall.archtests.architecture.CustomerEvidenceBoundaryTests,com.onecall.archtests.architecture.CustomerOrderCreationBoundaryTests,com.onecall.archtests.architecture.CustomerOrderReadBoundaryTests,com.onecall.archtests.architecture.CustomerSubjectActivationBoundaryTests,com.onecall.archtests.architecture.CustomerSubjectClaimBoundaryTests,com.onecall.archtests.architecture.CustomerSubjectDetailBoundaryTests,com.onecall.archtests.architecture.EvidenceRoleIvrAssociationAclBoundaryTests,com.onecall.archtests.architecture.ModuleBoundaryTests,com.onecall.archtests.architecture.OperationsActivationReadBoundaryTests,com.onecall.archtests.architecture.OperationsAuditReadBoundaryTests,com.onecall.archtests.architecture.OperationsCatalogDraftBoundaryTests,com.onecall.archtests.architecture.OperationsCatalogProductReadBoundaryTests,com.onecall.archtests.architecture.OperationsCatalogVersionBoundaryTests,com.onecall.archtests.architecture.OperationsIvrSessionReadBoundaryTests,com.onecall.archtests.architecture.OperationsLifecycleBoundaryTests,com.onecall.archtests.architecture.OperationsOrderReadBoundaryTests,com.onecall.archtests.architecture.OperationsSubjectReadBoundaryTests,com.onecall.archtests.architecture.OperationsTrialPolicyReadBoundaryTests,com.onecall.archtests.architecture.SharingQueryBoundaryTests,com.onecall.archtests.OperationsAuditReadConfigurationTests,com.onecall.archtests.OperationsAuditReadWebTests,com.onecall.archtests.OperationsCatalogVersionConfigurationTests,com.onecall.archtests.OperationsSubjectReadConfigurationTests,com.onecall.core.customer_iam.internal.security.CustomerSessionBoundaryTests,com.onecall.core.operations_audit.internal.operationsread.JooqOperationsAuditAccessEventAppenderTests,com.onecall.core.operations_iam.internal.auditread.OperationsAuditReadServiceTests,com.onecall.core.operations_iam.internal.security.EmployeeSessionBoundaryTests' test`.

Final boundary check: 95/96 allowed paths plus artifact; task-path `git diff --check` with `cr-at-eol` exits 0 with zero diagnostic bytes. Accepted plan/fix4 and frozen OpenAPI/docs17 canonical HEAD identity verified.

Session-local logs: `/tmp/pa46-latest-compile.log`, `/tmp/pa46-latest-focused.log`, `/tmp/pa46-focused6.log`, `/tmp/pa46-final-verify.log`, `/tmp/pa46-latest-pg16.log`, `/tmp/pa46-latest-inventory.log`, `/tmp/pa46-openapi.log`. This artifact records durable results; temporary logs are supporting session evidence only.

## 11. Historical Socket Blocker And Standalone Proof Limitations

`DOCKER_HOST=unix:///mnt/wsl/docker-desktop/shared-sockets/guest-services/docker.proxy.sock docker info` exits 1: permission denied connecting to Docker API. Investigated supplied Desktop proxy, alternate Desktop container-proxy socket, default Unix socket/context; no working context. Direct AF_UNIX connect to the supplied socket and AF_INET bind to 127.0.0.1 both raise `PermissionError: [Errno 1] Operation not permitted`. This establishes sandbox socket denial rather than treating an untested socket guess as acceptance. Approval policy is never; no permitted escalation is available.

At the second-owner stop, the full 54-class PG16 suite and its behavior/ACL/replay/concurrency/write-delta/failure-injection/bounded availability assertions were unexecuted. They now pass in the final controller run (§10.1), with exact full-run class/test totals supplied. Compiled assertions alone were never substituted for runtime evidence. No separate raw XML audit or unreported latency/count measurements are invented by this update.

The standalone transient unexpected-write mutation (§8.3) was **NOT executed locally**: no red database run adding `operations_iam.employee_account`, no restored green mutation run, and no measured mutation runtime counts were recorded. The expected red set is `{audit.audit_access_event, operations_iam.employee_account}`; this remains an expectation, not an observed red result. No temporary production mutation hook was installed or left behind. The supplied final controller evidence establishes the clean suite's singleton-delta assertions, but does not separately report this mutation experiment. Preserve that proof limitation for independent review without claiming it ran or changing the controller's accepted implementation disposition.

## 12. Executed Include-Removal Non-Vacuity Proof

Saved the exact candidate POM, transiently removed only the `OperationsAuditAccessEventsIT` Failsafe include, and ran the extracted exact CI inventory logic from backend. Red exit 1 at `assert len(includes)==54` (`/tmp/pa46-include-removal-red.log`). Restored original bytes; `git diff --no-index` against saved candidate returns exit 0 with empty output; rerun inventory exit 0. Current 54 includes and exact 11/16 new method sets pass. No POM mutation remains. This successful registration proof is separate from the blocked database unexpected-write mutation proof.

## 13. Docs/14 Executable Checks And Inspections

Historical second-owner execution ran all 14 fenced bash blocks individually from repository root using their exact extracted contents (commands below). Historical CRLF-sensitive line anchors fail on the preserved Windows serialization; do not count those failures or a vacuous extraction as passes. Re-executed content checks on a temporary LF projection, without normalizing repository files. Exact structural script is explicitly extracted/executed there, not merely a successful empty shell extraction. Historical §13.4's literal no-SQL-change assertion is inapplicable/failed during authorized V021 implementation and is not weakened. PowerShell was unavailable: no PowerShell execution is claimed. The final controller full verify accepts implementation but does not separately establish literal all-executable-docs success; these documentation-execution limitations remain disclosed for review, not silently converted to passes.

| Section | Exact extracted bash command | Repository/raw exit | LF content/structural result |
| --- | --- | --- | --- |
| §13.1 | `bash /tmp/pa46-docs14-1.sh` | 1 | 0: content check passed |
| §13.2 | `bash /tmp/pa46-docs14-2.sh` | 1 | 0: content check passed |
| §13.2 | `bash /tmp/pa46-docs14-3.sh` | 1 | 0: content check passed |
| §13.2.1 | `bash /tmp/pa46-docs14-4.sh` | 1 | 0: content check passed |
| §13.2.1 | `bash /tmp/pa46-docs14-5.sh` | 1 | 0: content check passed |
| §13.2.2 | `bash /tmp/pa46-docs14-6.sh` | 1 | 0: content check passed |
| §13.2.2 | `bash /tmp/pa46-docs14-7.sh` | 1 | 0: content check passed |
| §13.3 | `bash /tmp/pa46-docs14-8.sh` | 0 | 0: exact extracted structural script executed (raw exit 0 alone is vacuous and not credited) |
| §13.4 | `bash /tmp/pa46-docs14-9.sh` | 1 | not green: historical no-SQL-change assertion conflicts with authorized V021; no replacement acceptance claim |
| §13.5 | `bash /tmp/pa46-docs14-10.sh` | 0 | 0: content check passed |
| §13.6 | `bash /tmp/pa46-docs14-11.sh` | 0 | 0: content check passed |
| §13.8 | `bash /tmp/pa46-docs14-12.sh` | 1 | 0: content check passed |
| §13.12 | `bash /tmp/pa46-docs14-13.sh` | 0 | 0: content check passed |
| §13.13 | `bash /tmp/pa46-docs14-14.sh` | 0 | 0: content check passed |

Raw failures report missing section/dictionary anchors or `S3 CHANGED FUNCTION WAVE`; LF counterparts pass with frozen blocks intact. LF projection structural output: `catalog=44 matrix=44 waves=9 wave_distribution=3/6/4/7/6/7/3/5/3 slices=S1:13,S2:23,S3:8 invariants=40 lifecycle=28/16 sensitive=28 fk_rows=81 key_sets=24`; `FK:74,ALTER_FK:3,DEFERRABLE_FK:2,NO_FK:2 total=81`. Exact dictionary controls all pass. New §13.12 raw and LF pass: `PA46 current tables=45 columns=532 lifecycle=28/17 increment=1/9; total lifecycle and two triggers/one function match V021`. §13.13 raw and LF pass: EOF isolation, S3 controls 8/8/8 and frozen catalog/matrix/function/FK/key/wave/slice blocks unchanged.

Non-executable inspections: §13.7/§13.9 behavioral matrices retain historical required behavior, §13.10 retains historical closure, §13.11 retains historical limitations. PA46 is the isolated incremental row/EOF block, not a rewrite of historical decisions. Nine historical document trailing-whitespace guards pass. Seven whole-file whitespace checks run from `/tmp` with absolute paths and `git -c core.whitespace=blank-at-eol,blank-at-eof,space-before-tab,cr-at-eol diff --no-index --check /dev/null <path>` each exit 1 with zero diagnostic bytes (exit 1 denotes file difference, not whitespace failure). Initial wrong-cwd Git-pointer failures were not credited. These checks do not turn raw anchored/Powershell failures into passes.

## 14. Frozen Hashes, Pins And Discovery

Hashes below distinguish raw CRLF bytes from canonical LF; no inference of historical raw bytes from LF Git objects is made. All 20 immutable migrations match their recorded raw invocation hashes and canonical HEAD objects. OpenAPI and docs17 remain unchanged. Current docs14 raw `9e302169c837df1fa3c5f28182b786fe452a8fb75ea8bd21d0638a275a046670`, LF `b38304559c964ef157ebf0e3133759df8fb5c0364af8cd2f2739708b48e0a18f`; delegated current pins use the appropriate exact bytes, with explicit historical pins preserved. Frozen canonical plan `149472d291dc19f81497a0599c85122bdda311dc92417c3e2086667130b231a5`; fix6 `8976f64a215a2b7b5cb116a14d5123aff91f754f512b6fd212e0d8c0c7045f59`.

| Frozen migration | Raw SHA256 | LF SHA256 |
| --- | --- | --- |
| `V001__platform_schemas_roles_idempotency_outbox_audit.sql` | `96e72bdacb32610dd03975e3e4fd6b828579b574a375e4241482f19c96b4e1c6` | `946a0a13e07a4bfe583587a8cf5b1a24c56e3dcfb8cfeca2e28e84427cf81045` |
| `V002__identity_organization_and_employee.sql` | `4cf2b66d5ad7870272102c90868a0d9ecbcf9e620ec1bd7ea26dec9541f66505` | `534a0a06c9520856ef555275100e8b8a194de80556b336f6ed4c984c3d9795d5` |
| `V003__subject_number_and_claim.sql` | `4148f4acdeb9e56b57fe2d5d0a4fde616087f87bf16a836569edddbb0c8ae1d7` | `1d3ffb5ffd60d1be5f85b93b87f52c727e7b43dad5929280123cc567ab873fb1` |
| `V004__catalog_order_and_payment.sql` | `8d03b32814baf9a9a812e89d3f56f666a5fb025fc518ab92d454fdcf6f5ea030` | `a7ba7a8cbaf5eecaf04f117b53c1b4bfd31c31b04e9432984d6c108b6e496edc` |
| `V005__ivr_task_session_call.sql` | `6feb3cbc87014fc83362e6faa33cc8d4107348c31540bf382df320657dc8d065` | `2f4cdef48fd5b1cec9b5f4479e99df3359073c94bf2c45cbc5b2cf8e87ba9310` |
| `V006__trial_entitlement_issuance_reservation_usage.sql` | `7a30ab8a97ad4062918a58dbcfcab97580fdca5752b939dd56c484c425a0a09d` | `830ed14c0acab61bb2ce74fd2f3a314239fc133ef59b76d53b08e1f95f36c475` |
| `V007__activation_and_consent.sql` | `bf3fc710b76eb7b95b317458089f1f796f9aa42fde50444762db54152a350d81` | `bd919cf367f6713d26c7e6f1f7148e81d275c838e5e307cde13ebd014e17d659` |
| `V008__evidence_media.sql` | `32aab5baf90ca09774241f5b9a4dd819e03352c5fbeb7e62d53cde8c3292ddde` | `2ea0c6fd2be335fddb566ce4c02fae29a0f76656538cef3592b75ca880468e7e` |
| `V009__sharing.sql` | `3226255afdf44a2dcc06b55d8059511b6cec5795a38083471f310c1c89bcd1b1` | `ac150576208a8ee3a44fdc111f00cc63ff03f6da8105fe01bade64e30c77b3ae` |
| `V010__sharing_role_least_privilege.sql` | `d48c624d5f5c6d9ec47f0152a61fc48355f1025ac7b8b84cf9343170bfa94559` | `fadd30a3c058c8847d734f83b22af3a93b2c79ab92cba1b0d1a8a547e5f4a343` |
| `V011__sharing_public_read_least_privilege.sql` | `ba7d485dce97d6cfd81a9f1c5a2e384b68a82fe865d73af7ee9edc92defde48e` | `f5fddaf46a4a24bec427e5978364aa585f695b4ee9d03d5deb759eef0930e17b` |
| `V012__sharing_admission_least_privilege.sql` | `ff5e65fe808c8c98b1a71a5abadaab513516206e173fc6a7dada5f599fde39c6` | `13e6ae056134cd48b2fa8d840119a3268efe8bfc178d4fee24e7e3feac46f828` |
| `V013__evidence_media_reader_role.sql` | `1143f4a5a87b6727edc1878cb86b3eadb034d485add81e3a33558150f0a5db8e` | `691f9a773e1a4c2d5f8c46b1be18515e1dccdbeadacfd15c5d113fcf1878e9f6` |
| `V014__database_runtime_acl_rbac_hardening.sql` | `bc9f9240f25820a78510aa6512009053bd066689abd13fdcd9fe101de941aea8` | `e0e97abcc86a9e9db354e44f33925f336b3266b267cf7107e821e2420668b85a` |
| `V015__customer_business_number_read_privileges.sql` | `c069ea5393138d208c885b3fff852882412d3e9fd418ad0626ffff90717544fc` | `1697a69fd39a61a9f8f7e0c1d2d699deda965840b58f7ff9937308f5670191c3` |
| `V016__customer_subject_detail_read_privileges.sql` | `a9913a9fad57fdba5a07b8be20cee5e4c81c4d113120d1c19851c276145eea5c` | `988a9876943ae07a32210bc0380128294fc823817f5b6c3d4a44a28dfdd4696f` |
| `V017__customer_evidence_read_privileges.sql` | `74f0b860c6da0d2ebc4d03b9baa94010f2ece5c1e4a1a4512a34ffe64044dcc3` | `57f1cac30dabdaee3e08fd43baaf6e696b453473ee8753f4c5da44cb0ecafbad` |
| `V018__evidence_role_ivr_association_read_privileges.sql` | `ea2911ea92fa4b3d043f7fe63777d8cf35fb0733202784952886ac7978a4b37c` | `892c607787c7bfeb0e8eed0a6235f14563fab515872ee6558263e2feada84817` |
| `V019__customer_catalog_offer_read_privileges.sql` | `0f0638de0c29609c4c6f0c5df969d971ea6e40cb09d46b94c174654bdf22c695` | `32fc494347cb88acca8b8f3d882cef5d357d76195e501df45cad056f9b50659e` |
| `V020__customer_order_read_privileges.sql` | `29db840942112da312c888130c7bc385c562404c96fe236aa44cbfd14194d7cb` | `804c46dda94cdfdf609b16057200fe5a9a526f288ef291ad82fc71edeeaf19dd` |

Additional frozen/current hashes (remeasured):

- `api/openapi/onecall-v1.openapi.yaml`: raw `0ef64251846ce6f23e136bdcaa39e45a6cc9d54d5f86470b8589d8d14fc94c68`; LF `ce8de66d9bbc3c3e2fbbc6469f146e6d7e9b58223d3fd7c2187e95c26a6e7e30`; canonical HEAD identity verified.
- `docs/17-production-security-design-spec.md`: raw `933e512c8afcbc9cefef820ec8d6b194f272cf288dbead79dc5da49a8d5602d5`; LF `9f5590b0c51a96651289e082a239db726160d7bc6111d92a0dbffdeddf7ce60f`; canonical HEAD identity verified.
- `docs/14-production-data-model-and-flyway-schema-spec.md`: raw `9e302169c837df1fa3c5f28182b786fe452a8fb75ea8bd21d0638a275a046670`; LF `b38304559c964ef157ebf0e3133759df8fb5c0364af8cd2f2739708b48e0a18f`.
- `backend/pom.xml`: raw `df150295fe5a9f24842fb16e95c97f8f05f1ead34784a6d067ce53dcc2b075c5`; LF `d27554f9bc4e327065da6c6d87972459761e383ef18907a715bbda0a63f804bb`.
- `backend/src/main/resources/db/migration/V021__audit_access_event.sql`: Control resolves `F-PA46-CR-02` / A-O1 with candidate blob `4839e9a41e951a6acf0fc0bd31b37cb5e75742ca`. Its committed content is LF/ASCII, **4,615 bytes**, SHA256 `03085c9eb7e1c667fd96237088cdcd4f2c7946024b321425efdb87fa30eadd75`. The earlier equal raw/LF hash labels describe those LF content bytes, not a Windows working-copy raw hash. Windows working-copy CRLF is checkout serialization rather than the committed blob; its differing raw hash is not a migration-content change. Fix-5 independently rechecked the candidate blob identity, size, encoding and SHA256 without editing V021.

All 15 §10.5 sweeps were executed from backend. Exit 1 means no matches, not execution failure. Exact commands/results:

| Sweep | Command | Exit | Match lines |
| --- | --- | --- | --- |
| 1 | `rg -n "applied\(\)\)\.hasSize\(20\)&#124;info\(\)\.all\(\)\)\.hasSize\(20\)" src/test` | 1 | 0 |
| 2 | `rg -n 'new ([[:alnum:]_]+\.)*OperationsBoundaryFilter[[:space:]]*\(' src` | 0 | 17 |
| 3 | `rg -n 'new ([[:alnum:]_]+\.)*DefaultOperationsAuditReadService[[:space:]]*\(' src` | 0 | 3 |
| 4 | `rg -n 'OperationsAuditReadService&#124;\.list[[:space:]]*\(' src/main src/test` | 0 | 365 |
| 5 | `rg -n 'flyway_schema_history&#124;isEqualTo\("20"\)&#124;rangeClosed\(1,[[:space:]]*20\)' src/test` | 0 | 140 |
| 6 | `rg -n 'migrationsExecuted&#124;target\("0(1[0-9]&#124;20)"\)' src/test` | 0 | 67 |
| 7 | `rg -n "hasSize\(44\)&#124;hasSize\(449\)&#124;isEqualTo\(449\)&#124;isEqualTo\(450\)" src/test` | 0 | 4 |
| 8 | `rg -n "current449Oracle&#124;current432Oracle&#124;current450Oracle" src/test` | 0 | 43 |
| 9 | `rg -n "historicalV019Pa25Script&#124;historicalV018Pa25Script" src/test` | 0 | 13 |
| 10 | `rg -n "hasSize\(377\)&#124;hasSize\(378\)&#124;hasSize\(380\)&#124;isEqualTo\(357\)&#124;isEqualTo\(250\)&#124;isEqualTo\(23\)" src/test` | 1 | 0 |
| 11 | `rg -n "expected_resolved\) <> 449&#124;history\) <> 20&#124;<> 449&#124;<> 20" src/test ops/postgresql/pa25-runtime-identities.sql` | 1 | 0 |
| 12 | `rg -n "0a65833d202e566e56f8c11bcd27734812a62a27e8c9c5342b42301720a17b31" src/test` | 0 | 3 |
| 13 | `rg -n "V020__unexpected&#124;V019__unexpected&#124;hasSize\(19\)&#124;hasSize\(18\)" src/test/java/com/onecall/archtests/architecture` | 0 | 17 |
| 14 | `rg -n "\*\*449\*\*&#124;\*\*20\*\*" ../backend/README.md ../docs/operations src/test` | 0 | 9 |
| 15 | `rg -n "len\(includes\)&#124;exact_inventory&#124;current_method_totals&#124;current_line_scan_total&#124;1282&#124;798&#124;2081" ../.github/workflows/ci.yml` | 0 | 10 |

Sweep counts: 0/17/3/365/140/67/4/43/13/0/0/3/17/9/10. No stale current 20-applied/20-history/449-oracle guards remain. Remaining 20/449 matches are explicit historical target020, historical filtered decomposition or unrelated page sizes; three old raw docs14 hashes are explicitly historical plan provenance. No unexplained source/test/manifest discovery match is accepted.

## 15. Residual Risks And Proof Limitations

Plan §14.2 classifications/owners/destinations remain binding; no residual is silently promoted to completed proof:

- R-PA46-02: timestamp storage-range/precision remains later remediation, PA45/Security.
- R-PA46-04: defensive unreachable controller unauthenticated branch has no event, accepted consequence, PA46/Backend; later Operations hardening if reached.
- R-PA46-05: post-commit serialization can over-record, accepted fail-safe consequence, PA46/Backend.
- R-PA46-06: owner/superuser can disable triggers; later independent database/ACL hardening, PA46/Security; not WORM.
- R-PA46-07: wider PA45 principal/append_fact surface unchanged; later independent ACL unit, PA45/Security.
- R-PA46-08: no access-event read model/index; later confirmed read-surface unit, PA46/Operations.
- R-PA46-09: existing JSON width/stringification read-path risks unchanged; later work, PA45/Backend; new record stringification is redacted.
- R-PA46-10: retention/purge not implemented; later Operations/Backend, docs17 Q13 operations/runbook destination.
- R-PA46-11: actor/reason extension needs a CHECK-relaxing migration and mapping changes; later security audit-conformance, PA46/Security. Denial+NULL is NOT deferred here.
- R-PA46-12: shared four-connection pool capacity/latency and doubled transactions; later capacity unit, docs18 growth/capacity destination. Bounded healthy/saturated test scenarios pass in the final controller run; no unreported latency measurements, production capacity or broad availability guarantee is inferred.
- R-PA46-13: no dedicated outage metric/alert beyond named WARN marker; later observability/security-operations, PA46/Operations.
- R-PA46-14: 1A amplification/permanent growth/shared-pool starvation; later PA46/Security + Operations, docs17 Q13 and docs18. No limiter/queue/second pool added; no attack-resistance or measured healthy availability claim.

The local sandbox socket denial and earlier full-suite/setup/timing errors are resolved validation history for the tested candidate through the final Windows controller run, not production defects. PG16 suite assertions and final totals now pass. Separate proof limitations are NOT reclassified as accepted product residuals: no independently reported transient database mutation red/green/restoration, per-scenario measured latency/count output, raw XML audit, or literal raw-CRLF/PowerShell docs pass is supplied. Historical scope-guard incompatibility and LF-projection distinctions remain as documented in §13. Controller acceptance does not manufacture these results or erase their review visibility.

Code-review dispositions remain Control-owned: `F-PA46-CR-03` / A-O3 is deferred-with-owner to **PA46 Backend test hardening** for an appender-layer test that first causes a genuine PostgreSQL SQL-aborted transaction before cleanup-after-`P0001`; current mock coverage does not execute that branch. A-O6's trusted caller-supplied fingerprint remains later independent ACL/database hardening, PA46/Security; A-O7 and A-O8 retain the timestamp and capacity/amplification owners/destinations above. A-O4 is rejected-with-reason as cosmetic duplicate setup; A-O5 is intended fail-closed behavior, not a new fix. Neither reviewer independently reran PostgreSQL or the full suite; Reviewer B's targeted Maven attempt stopped before test execution on WSL `UtilBindVsockAnyPort: socket failed 1`. Their source reviews do not independently establish production provisioning, Windows/JDK21 execution, measured latency or controller-reported runtime totals. No residual or proof limitation is closed by this evidence correction.

Supplemental fixture risks remain bounded to the separately authorized paths/artifacts in §9.1: fix 1's clock convergence intentionally fails after 15 seconds and REAL-bean clock injection depends on private field names; fixes 1–2's deterministic media scenario clock does not measure wall-clock passage during requests; fix 3 deliberately fails on retry exhaustion or unmatched causes and does not solve host-wide port exhaustion; fix 4 can still fail on genuine expiry, database clock adjustment or JDBC failure. The final clean run validates these fixtures on this candidate, not every environment. None changes the plan §14.2 product residual classifications, owners or destinations.

## 16. Acceptance / Readiness / Next Gate

**Implementation accepted by controller validation of the final current bytes.** The Windows Temurin JDK 21 / Docker Desktop 29.9.2 / PostgreSQL 16.15 clean verify exited 0 with BUILD SUCCESS: Surefire **145 classes / 1304 tests**, Failsafe **54 classes / 826 tests**, each with **0 failures, 0 errors, 0 skipped**. This is acceptance of the tested branch candidate only, not a production-readiness assertion; §11, §13 and §15 retain the exact proof limitations and residual risks.

Both submitted independent reviews (`docs/reviews/code-review-20261201-195000.md` and `docs/reviews/code-review-20261201-195001.md`) found no blocking product defect. Control accepts implementation code in substance, resolves A-O1 with blob evidence, and requires independent re-review of the corrected `F-PA46-CR-01` evidence before the code-review gate can pass; this author does not independently approve or pass that gate.

**Next required gate: independent code review re-review of the corrected evidence delta against the same 107-path candidate.** It is not accepted slice commit or aggregate deepreview. This documentation-only task stops before entering re-review and does not stage, commit, push, create/update a PR, merge, approve, mark ready, request reviewers or send external comments. Preserve the accepted plan boundary, fixture-only supplemental authorizations, immutable V001–V020 and authorized additive V021, and unchanged OpenAPI/docs17. Code/test/migration bytes are unchanged, so no 1.5-hour full-suite rerun is performed. Any subsequent code/test/migration candidate-byte change requires validation appropriate to that change rather than carrying this result forward unqualified.
