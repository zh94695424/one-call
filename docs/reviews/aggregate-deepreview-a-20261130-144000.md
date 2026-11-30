# Code Review — PA45 aggregate deepreview (Reviewer A)

- Reviewer: Reviewer A / Runtime provider `ds` (DeepSeek, Claude Code harness)
- Task label: `pa45-aggregate-deepreview-a-ds-20261130-01`
- Gate: `aggregate deepreview`
- Work unit: `PA45-operations-audit-read-foundation`
- Method: `deepreview` in **base-diff mode** against the frozen merged base `723ed5549446bb450244a45c7f98dc20db7692fd`, applied adversarially to the real nine-commit branch, not to artifact claims.
- Independence: Reviewer B's snapshot, prompt, process output, artifact and conclusion were never read. This file is the only repository path written; no source/test/docs/Control byte was mutated, nothing staged/committed/pushed/PR'd/merged/approved/marked-ready/reviewer-requested/externally commented.

## Scope

- Mode: base-diff deepreview (whole branch vs frozen base).
- Branch/HEAD (frozen): base `723ed5549446bb450244a45c7f98dc20db7692fd` → HEAD `14bcd175da8c079a005cb153f4ccf3d57c76129a` (verified `git rev-parse HEAD` = `14bcd175…` at review time 2026-11-30 14:41 CST).
- Accepted slice commit inside the range: `364236c55ed729512ffeb086795e781e55a59dcf` (`gateflow: accept PA45 operations audit read S1`), whose sole parent is `e4d9e473b36e94246ae719aecb263242dd3d16d9`.
- Nine commits: `fa49755a`, `fa6ce58d`, `31c7c4ce`, `0df26262`, `96e00640`, `f62defa9`, `e4d9e473`, `364236c5`, `14bcd175`.
- Output file: `docs/reviews/aggregate-deepreview-a-20261130-144000.md`.
- Workspace (peer-isolated): `/mnt/d/codex-temp/pa45-aggregate-deepreview-a-20261130-01/snapshot`.
- Included scope: the complete nine-commit diff plus the endpoint's real production entry path (`OperationsBoundaryFilter` → `CustomerBoundaryFilter` pass-through → `OperationsAuditReadController` → `DefaultOperationsAuditReadService` → `JooqOperationsAuditReader` → `OperationsReadContext` + `OperationsReadScope` role/transaction), the DTO/port/records, the cursor codec, the request parser, configuration, all new/modified tests + fixtures + CI/POM/README, and the accepted artifacts (plan, plan-fix-1, four plan review/re-review artifacts, implementation artifact, four formal code-review artifacts, active PA45 Control checkpoint).
- Behaviour-relevant unchanged context read: frozen `api/openapi/onecall-v1.openapi.yaml` audit operation/schemas; V001 `audit.audit_fact` DDL/`append_fact`/trigger/grants; `OperationsSubjectReadPersistenceConfiguration`/`Properties`; `OperationsProblemWriter`; `EmployeeBearerAuthenticator`; `OperationsRequestPrincipal`/`Caller`; PA44 trial-policy precedent.
- Excluded scope: `.git`, generated `target/`, `node_modules`, binary prototypes. A repo-wide CRLF working-tree artifact makes raw `git status` show ~2.3k "modified" tracked files; all claims here are measured on committed LF blobs, which are the authoritative repository bytes.
- Parallel review coverage: none — single reviewer. Reviewer B never read.

## Integrity / inventory (measured on the real bytes)

Nine-commit topology (from `git log --name-status`):

| Commit | Paths changed | Product/test bytes? |
| --- | --- | --- |
| fa49755a, fa6ce58d, 0df26262, e4d9e473, 14bcd175 | Control only | No |
| 31c7c4ce | plan (new) + 2 initial plan reviews + Control | No |
| 96e00640 | plan-fix-1 + amended plan + Control | No |
| f62defa9 | 2 final plan re-reviews + Control | No |
| **364236c5** (accepted slice) | **exactly 46 paths** | 40 implementation + artifact + 4 code-review artifacts + Control |

- **Accepted slice = exactly 46 paths.** `git show --stat 364236c5` reports `46 files changed, 3517 insertions(+), 75 deletions(-)`. Breakdown re-counted at aggregate: 3 CI/POM/README + 12 production (8 new `A`, 4 modified `M`) + 25 test (11 new `A`, 14 modified `M`) = 40 implementation paths, plus the implementation artifact, the four formal code-review artifacts `131101`/`142000`/`142500`/`142501`, and Control (`M`). This is the intended 46; no extraneous, frozen, generated or unrelated path appears.
- **Docs-only fix preserved every implementation byte.** HEAD diff vs the accepted slice is `git diff --stat 364236c5 14bcd175` = **only** `docs/gateflow/project-execution-control.md` (29+/10−). No product/test/CI/POM/README byte changed after the slice. Within the slice, the post-fix implementation artifact blob is raw SHA256 `d3c1ec80deb61ecb0d4c723c7969539285d272a09279e20c21309599ea6c57b4`, 33,950 bytes — exactly the Controller-recorded post-fix value (`R12`–`R14` + §12 appendix only; pre-fix `9e19a60f…` not in-tree).
- **Implementation bytes match the accepted-slice hashes (independently re-measured from committed LF blobs).** 14/14 key files reproduced the implementation artifact §2 canonical-LF column exactly: `OperationsAuditReadService` `f448c22f…`, `OperationsAuditReadPorts` `a24419ba…`, `DefaultOperationsAuditReadService` `2e928680…`, `OperationsAuditCursorCodec` `659d9729…`, `OperationsAuditReadRequest` `6afac492…`, `OperationsAuditReadController` `9649fd79…`, `JooqOperationsAuditReader` `acdf62be…`, `OperationsReadContext` `30d63b98…`, `OperationsBoundaryFilter` `f7dd06c9…`, `CustomerBoundaryFilter` `4caa0f9d…`, `operations_audit/package-info` `efc8fe34…`, `ci.yml` `2de641ac…`, `pom.xml` `01e3e5b5…`, `README.md` `7fe99d5f…`. Because HEAD changed only Control and the guards pin the remaining 26 via the same canonical-LF scheme, the full 40 are byte-exact.
- **Frozen inputs unchanged across the whole range** (`git diff --name-only 723ed554..14bcd175 -- backend/src/main/resources/db/migration api/openapi docs/17-production-security-design-spec.md backend/ops/postgresql` → **empty**). No V021; V001–V020, OpenAPI, PA25 script, docs/17 and the runbook are untouched.
- **Inventory independently measured:** production Java `357`, test Java `250`, main resources `23`; POM failsafe `<include>**/*…IT.java` = `52` (the file's 2 extra `<include>` are the enforcer `jooq`/`HikariCP` entries at `:161`–`:162`, not failsafe includes); `OperationsReadContext.Role` = 7 values (`OperationsReadContext.java:13`–`:15`). CI literals re-pinned to `1282/798/2081/144/52`, `current_method_totals == [1282, 798]`, `sum == 2080`, name-set sizes `[4,6,15,2,6,2,6]`/`[9,4]` (`ci.yml:165`–`:166`, `:3112`–`:3132`). Module-edge total `15` and the single `operations_audit -> operations_iam` edge are asserted by `OperationsAuditReadBoundaryTests.auditOwnerEdgeAndReusedResourcesAreExact` and `OperationsIvrSessionReadBoundaryTests.namedInterfaceAndExactThirteenModuleEdgesArePreserved` (name still says "Thirteen"; assertion is `15`, a nonfunctional naming leftover already disclosed by Reviewer B).

No integrity defect: the slice is self-contained, the docs-only fix is docs-only, and every frozen input is byte-stable.

## Validation examined vs rerun

Examined (authoritative shared logs), not merely trusted:

- `.review-inputs/pa45-verify.log`: Surefire `Tests run: 1282, Failures: 0, Errors: 0, Skipped: 0` (`:2554`); Failsafe `Tests run: 798, …0/0/0` (`:12868`); `BUILD SUCCESS` (`:12873`); `EXIT=0` (`:12878`). Per-class Failsafe confirm the claim: `CustomerCatalogOfferReadPrivilegesIT` 16/0/0/0 (`:3713`, proving the item-36 six-role edit), `OperationsAuditFactsReadIT` 9/0/0/0 (`:8526`), `OperationsAuditReadRoleLeastPrivilegeIT` 4/0/0/0 (`:8569`), `OperationsIvrSessionReadsIT` 24/0/0/0 (`:9001`).
- `.review-inputs/pa45-focused3.log`: `Tests run: 139, Failures: 0, Errors: 0, Skipped: 0` (`:308`), `BUILD SUCCESS`/`EXIT=0`; per-class sums to 139 = 41 new unit methods + 12 breaking guards/98 methods over 19 classes.
- `.review-inputs/pa45-openapi.log`: `PASS check-doc-map (s3)`, `operations=49` split `18/21/6/3/1`, `doc_missing=0 doc_extra=0 doc_duplicate=0`, `duplicate_operation_ids=0`, `EXIT=0` — OpenAPI bytes unchanged.

Bounded independent checks rerun by this reviewer (no semantic need to rerun the 78-minute container suite, and the reviewer sandbox does not carry the toolchain):

- Re-hashed the committed implementation/CI/POM/README blobs (14 files above) against the accepted-slice canonical values — 14/14 match.
- Counted production/test/resource files (`357/250/23`) and POM failsafe includes (`52`) from the tree.
- Confirmed the frozen-input path diff is empty across the range.
- Read the item-36 six-role edit, the scan-list/single-loop guard, the route-smoke probe family (`ci.yml:3238`–`:3249`), and the README A2/no-production-readiness section, rather than trusting artifact prose.

## Cross-cutting behaviour verification (no finding)

| Required aggregate check | Verdict | Direct evidence |
| --- | --- | --- |
| Endpoint authority/error precedence | Pass | `DefaultOperationsAuditReadService.execute` enters the read-only tx (`:85`–`:92`) → `authority()` (`:111`–`:125`) **before** parse/decode/fetch: caller-shape 503 → audience `onecall:employee-session:v1` 401 → current DB row `SELECT id,status,role,revision … WHERE id=CAST(? AS uuid)` (401 missing) → facts 503 (unknown status/role/revision or `revision<1`) → DISABLED 403. Pinned by `authorityPrecedesParsingPropertiesAndOwners` (DISABLED+malformed query ⇒ 403) and the web/IT precedence tests (`limit=0&cursor=!` ⇒ 422; `cursor=!` ⇒ 400; DISABLED+unknown key ⇒ 403). |
| Cursor AAD / fail-closed | Pass | `OperationsAuditCursorCodec` 61-byte payload, AES-GCM, AAD = `lp(PURPOSE)+lp(ENDPOINT)+lp(SORT)+header` (`:91`–`:101`); strict canonical frame/1–512/length/`[A-Za-z0-9_-]` (`:38`–`:51`); unknown key id ⇒ `CURSOR_INVALID` (`:75`); AEAD failure ⇒ `CURSOR_INVALID`, digest-only mismatch ⇒ `CURSOR_FILTER_MISMATCH` after authentication (`:86`). Cross-endpoint trial-policy cursor ⇒ 400 (IT `cursorPagingRemainsStable…`), tamper ⇒ 400. Active key guaranteed present by `OperationsSubjectReadProperties.validatedKeys()`, so `encode` cannot NPE. |
| Keyset semantics / unsigned UUID ordering | Pass | Reader `(occurred_at, id) < (CAST(? AS timestamptz), CAST(? AS uuid)) ORDER BY occurred_at DESC, id DESC LIMIT ?` (`JooqOperationsAuditReader.java:48`–`:51`), all values bound, `fetchLimit` 2..101; service enforces strict order incl. anchor with `Instant.compareTo` then `Long.compareUnsigned` MSB→LSB (`:176`–`:181`), matching PostgreSQL uuid byte order; IT `equalOccurredAtGroupCrossesPageBoundaryWithUnsignedUuidTieBreak` proves a `limit+2` equal-timestamp group straddles the page boundary with no dups/skips; `sameOccurredAtUuidTieBreak…` proves `(-1,-1) > (0,1)` and equal/ascending rejection. |
| Sentinel-only hasMore / tail matrix | Pass | `more = roots.size() > limit`; `emitted = subList(0, min(size,limit))`; `nextCursor` only when `more`, from last **emitted** anchor (`:68`–`:79`); sentinel contributes order/`hasMore` only and is never validated for projection (`emitted.forEach(validate)`). Tail matrix `([],null,false) / below / equal / above+tail` proven by `tailMatrixPinsNextCursorAndHasMoreForEmptyBelowEqualAndAboveLimit` and the PG16 `tailMatrixAndProjectionClassesAreExactOnPostgres16`. |
| A2 projection + A-01 revision bound | Pass | `project()`: SQL NULL → null; non-object (array) → null; only `status`/`revision`/`reasonCode`; `revision` requires `isIntegralNumber() && canConvertToInt()` then `intValue()<0` → null (no `705032704` truncation); wrong-typed/JSON-null admitted value disqualifies the whole snapshot; zero admitted → null (`:147`–`:175`). Unit `nonProjectableSnapshots…`, `snapshotRevisionIsBounded…` (`5000000000`/`2147483648`/`18446744073709551616`/`-1`/`1.5`→null; `0`/`2147483647` exact). IT seeds the three real zero-admitted order/claim/consent shapes, array, enc-only, wrong-typed, out-of-range, and the revoke `reasonCode:null` shape with 200 + null + traversal + no leak. |
| request_id / raw leakage | Pass | `request_id` is never in the 11-column SELECT (`JooqOperationsAuditReader.java:29`–`:30`); no port/response component carries it; `requestIdCanaryNeverAppearsAndRawSnapshotsAreNeverReturned` seeds `PA45-REQ-CANARY-…`, asserts the DB row exists and the body excludes the canary plus every production key/`enc`/identifier; problem bodies are `{type,title,status,code,traceId}` only. |
| Zero writes; role/session/backend/pool restoration | Pass | Only two SELECTs on the read path; `context.enter()`/`scoped(Role.AUDIT,…)`/`exit()` (`OperationsReadContext.java:28`–`:68`) `SET LOCAL` (auto-reverting) with assert-after-set and `finally` restore + `setRollbackOnly` on cleanup failure; reader `ContractRejectionException` thrown before owner scope. IT: 8 SET-only edges incl. `audit_reader_role`, 449-tuple oracle, direct SELECT 42501, in-tx writes/locks 25006, reader-role write ACL 42501, one READ-ONLY REPEATABLE-READ backend restored after success and failure, and full `securityInventory()` byte-identical before/after each method. |
| Module / filters / OpenAPI / route / method / customer-auth boundary | Pass | One new directed edge `operations_audit -> operations_iam` (`package-info.java:1`), `modules.verify()` green, 15 total; each filter gains exactly one exact-equality GET literal (`OperationsBoundaryFilter.java:57`, `CustomerBoundaryFilter.java:77`), canonical `contextPath+path==requestURI` guard, ERROR branch byte-frozen; `@GetMapping("/api/v1/operations/audit")` only; customer pass-through forwards the same request/response/principal and never verifies customer (`verifyNoInteractions(verifier)`); non-GET/aliases ⇒ generic 404 with zero business SQL (`rejectedRoutesAndMethods…`, IT counter). DTO key/required sets checked against parsed OpenAPI in `frozenOpenApiPropertiesRequiredSets…`. |
| Tests non-vacuous | Pass | Fixtures seed only via `audit.append_fact`, asserting a non-null returned UUID and exact post-seed `count(*)`; per-method `TRUNCATE … CASCADE`; real filter chain / real HTTP; EXPLAIN replays captured prepared SQL under `AuditScope`; precedence, tail, tie-break, A2, canary, 404, 503-sanitization, role least-privilege, and the historical six-role edit all have direct assertions. |
| Regression to prior contracts | Pass | Item-36 edit replaces only the live `Role.values()` sweep with the explicit six historical roles at `CustomerCatalogOfferReadPrivilegesIT.java:552`, leaving `set_option "7"` (`:522`), `operationsPoolProof()` (`:526`), derived-script pins and `target("019")` frozen; compensation `OperationsAuditReadRoleLeastPrivilegeIT` exercises `Role.AUDIT` on the current 8-SET graph and the scan guard's union still equals all 7 `Role.values()`. Customer baseline `4c254b85…`, historical 27-pin `738652e4…`, README historical body all frozen (full verify green). |

## Findings

未发现新的实质性问题（no new blocker / high / medium / low defect).

The endpoint faithfully implements the accepted plan against the frozen contract: ADMIN/OPS current-DB authority before parsing, `cursor+limit` only, exact frozen `AuditFactPage`/`AuditFact`/`RedactedAuditSnapshot`, stable `occurredAt desc, auditId desc` keyset with unsigned-UUID tie-break across page boundaries, endpoint/sort/purpose-bound authenticated cursor, A2 null projection with no raw content emission, `request_id` never selected, and zero writes with role/session/backend/pool restoration on every path. The docs-only fix changed only the implementation artifact (verified post-fix hash + Control-only HEAD delta) and no implementation/test/CI/POM/README byte after the 46-path accepted slice. No cross-slice interaction, evidence/report mismatch, auth bypass, leakage, transaction-cleanup, or contract regression was found along a real execution path.

The previously adjudicated low/test-strength items (R9 grantee undercount, R14 `Anchor` overstatement, the far-future head-of-list IT gap, and the `CR-A2-L01` method-name debt) are not re-raised as new defects; each keeps a defensible owner/destination (see Residual Risk), and none changes behaviour, scope, pins or the frozen inputs.

## Open Questions

- None blocking. Non-blocking, pre-adjudicated: (1) `execute` runs one `budget(deadline)` *after* `transaction.execute` returns (`DefaultOperationsAuditReadService.java:95`), so a pathological slow completion can surface a `SERVICE_UNAVAILABLE` 503 for a page whose read-only work already finished; it has no side effect (read-only) and mirrors the accepted PA44 completion checkpoint, so it stays an observation, not a defect. (2) The far-future out-of-API-range `occurred_at` head-of-list variant is unit-proven only; the PostgreSQL IT seeds the oldest/BC variant (already `B2-CRR-02`, deferred). (3) R12's destination is the later audit access-event/remediation database unit, which must re-derive the full `append_fact` grantee set rather than copy R9's seven.

## Residual Risk (ownership)

R1–R14 all carry a defensible owner and destination in the accepted implementation artifact §6; none is an unowned gap and no production readiness is claimed.

- **R1** ERROR-dispatch parity — new route retains pre-existing ERROR chaining; later Operations hardening.
- **R2** index/tie-break cost — `ix_audit_occurred_at` + 2000 ms statement timeout + bounded `limit+1`; production enablement.
- **R3** inventory/hashes — closed in this slice by measurement (guards green); no unlisted holder.
- **R4** audit access-event conformance — `AUDIT_READ`/`AUDIT_READ_DENIED`/`SECURITY_SENSITIVE_READ`/`SECURITY_REDACTION_BLOCKED` not implemented; docs/17 unamended; PA45/Security + later access-event persistence/database work unit; no production readiness.
- **R5** timestamp single-truth — local `occurredAt` micros/API-range validation deliberately does not reuse PA43 `validInstant`; later contract-hardening.
- **R6** A2 redacted information loss — user-accepted; null = absent storage **or** no safely projectable redacted view; undetectable while R4 is open; PA45/Security.
- **R7** shared REPEATABLE-READ snapshot — documentation-only; pool witness cited.
- **R8** producer-side zero-admitted snapshots / no in-slice repair — PA45/Operations + later work unit.
- **R9** write-capable principal set — PA45/Security; **carried low** (`B2-CRR-01`): R9 lists seven `append_fact` grantees while the current V001/V004/V008/V010 surface reaches twelve; R12 states it is broader; the later unit must re-derive the full set.
- **R10** historical six-role proof narrowing — accepted/disclosed; compensating current-graph `OperationsAuditReadRoleLeastPrivilegeIT` + single-loop union covers all 7 roles.
- **R11** cursor key-ring sharing — isolation solely by the AAD triple (purpose/endpoint/sort); accepted/documented, codec-tested.
- **R12** storage-legal out-of-API-range scalar (`occurred_at`) → unrecoverable sanitized 500 class — the only accepted medium risk; no behavior change in this slice; PA45/Security + later audit remediation/access-event database unit (range CHECK or skip-and-flag). Its PostgreSQL proof is the oldest/tail variant; the far-future head variant is unit-proven only (`B2-CRR-02`, deferred to the later IT-hardening unit).
- **R13** unbounded jsonb width / parse cost — bounded rows, unbounded row width parsed while holding 1 of 4 pool connections; PA45/Backend/Operations + read-path performance hardening.
- **R14** port-record stringification — no current emission path; PA45/Backend logging/secret-hygiene hardening; **carried low** (`A3-01`): R14 still names `Anchor`, which carries only `occurredAt`/`auditId`; the later unit must scope the redacted `toString()` to `AuditFacts` only.
- **CR-A2-L01** method-name debt (`emptyPageNeverResolvesOwnerAndMissingPropertiesUnavailable`) — rejected as a formal change (binding plan/CI name, no runtime defect); remains visible nonfunctional naming debt owned by PA45/Implementation.
- **Evidence-precision / process**: `B2-CRR-03` (stale active-section heading) and `B2-CRR-04` (manifest recipe) are closed in this Control update (heading now "accepted slice committed, aggregate deepreview pending"; canonical recipe recorded). The stale `OperationsIvrSessionReadBoundaryTests` method name asserting 15 edges ("Thirteen") is nonfunctional naming debt at the guard-test layer.
- **Not covered by executed evidence here**: the hosted-CI Python inventory/HTTP-probe steps (statically reproduced from `ci.yml`), and production enablement (provisioning, key custody/rotation, TLS, live validation) which is NOT EXECUTED and out of this slice.

## Conclusion

**pass-with-risks.**

0 blockers, 0 new medium/high findings. The nine-commit branch is exactly the accepted 46-path slice plus docs-only bookkeeping; every implementation/test/CI/POM/README byte is preserved after the docs-only fix, all frozen inputs are byte-stable, and the endpoint satisfies the binding goal — ADMIN/OPS current-DB authority, `cursor+limit`-only frozen projection, stable unsigned-tie-break keyset paging, authenticated endpoint-isolated cursor, A2 null projection with no raw/`request_id` leak, and zero writes with full role/session/backend/pool restoration — on green focused, full `-Pcontainer-smoke verify` and OpenAPI regression evidence. The `with-risks` qualifier reflects only the accepted/deferred R1–R14 set (notably R4 access-event non-conformance, R6 A2 information loss without a detection signal, and R12's storage-legal out-of-API-range scalar 500 class), each with an owner and destination. No production readiness is claimed.
