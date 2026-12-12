# PA50 plan fix1 — cumulative author evidence

## Authority and disposition

- Task: `pa50-plan-fix1-gpt-20261208-01`; work unit:
  `PA50-customer-outbound-call-task-foundation`; gate: `plan fix`;
  date: 2026-12-08; sole GPT author, no delegation or implementation.
- Worktree: `C:\Users\Administrator\.codex\worktrees\post-pa49-next-work-unit\codex-call`;
  branch: `codex/pa50-customer-outbound-call-task-foundation`.
- Fix input/review-intake HEAD: `bd3ed3b21e90728d8b5a20ebeaa7ec9f70da8f15`;
  base merge: `ada65527ca89ba34cdd057c918bfa81212f22926`.
  Initial A/B reviewed plan candidate was `7f5b60c7`, not the fix input HEAD.
- Read the complete current PA50 plan, Control's complete PA50 authority,
  blocker, renewed V023 confirmation, executable checkpoint and accepted
  review intake, and both complete accepted review artifacts. Full Control
  was scanned/read as local input; historical unrelated work units are not
  new PA50 authority. Cross-checked relevant frozen docs/OpenAPI, SQL/roles,
  boundary/error dispatch, cumulative tests/fixtures, inventories and guards.
- Author disposition: all four accepted findings addressed and all four open
  questions closed in the revised plan. This is not independent acceptance,
  a test pass, a production-readiness claim or permission to implement.
- Writes are limited to the plan and this new cumulative evidence artifact.
  No earlier evidence or review artifact is rewritten.

## Accepted finding dispositions

| Accepted finding | Disposition and exact plan change | Required later proof |
| --- | --- | --- |
| `PA50-PR3-A-01` high | Addressed: §§4.1/5/6 remove readBindingAndRisks, the risk SELECT, OPEN predicate and risk403. Keep owned ACTIVE verified binding, ACTIVE activation and caller/subject ACTIVE/UNKNOWN call checks. §6.2 explicitly preserves docs14's no-OPEN-ban/Q24 boundary. | Renamed planned PA50 IT method tests revoked binding/inactive activation denial **and otherwise eligible OPEN-risk create/replay success**; repository/boundary assertions forbid risk-table SQL. Existing claim-risk tests remain untouched. |
| `PA50-PR3-A-02` high | Addressed: §9 names58 individual existing test/support paths (formerly21); §10.4 has an exact matching58-path lockstep matrix. Includes every accepted minimum, additional sharing/evidence/customer/Operations current-history consumer, both target021 fixtures and raw-current architecture guards. Exact L/A/I/H rules distinguish latest23/452/108 from frozen historical22/450/106 and unrelated22-column catalog deltas. | Full61-suite verify, exact112 new methods, unchanged old classname/method sets, current/historical mutation-negative probes, hash-pinned inverse chain, full source=CI=POM=XML checks. |
| `PA50-PR3-A-03` medium | Addressed: §§3.1/4.2/6.1/10.2 require one externally provisioned least-privilege LOGIN, SET reachability exactly ivr_role/subject_number_role/activation_consent_role, never the eight-role Operations login. Startup and each transaction reject missing/extra/transitive roles, owner/admin membership, elevated attributes, direct application ACL/ownership and credential ambiguity; no repair/fallback. PA25's four names no longer claim sufficiency for PA50. | Existing allocated configuration/repository/concurrency methods cover exact-three success, insufficient/additional/direct/transitive reachability, SET-FALSE owner membership, Operations credential, ambiguity and drift before business SQL; bounded disposable fixture-only LOGIN/three grants. No repository production role/ACL addition. |
| `PA50-PR3-A-04` medium | Addressed: §2.1 explicitly says current OpenAPI + docs15 supersede contradictory older docs14 §9.12 step4 “return it” wording. Same-key/same-fingerprint alone returns200; different-key equivalent create remains409 OUTBOUND_TASK_CONFLICT. | Existing allocated semantics/web/IT cases cover metadata-only replay versus fresh-key conflict; no alias store/public field/schema or frozen-contract edit. |

Correction within A-02: source inspection proves the106 assertion in
`EvidenceRoleIvrAssociationAclIT.v018AddsExactlyTwoOwnerIssuedTuplesAndMatches410Oracle`
is an explicit **V018** oracle, not latest. It must stay106/410/18. The106 in
the catalog V019 capability test is also historical and stays106. Current
V023 IVR108 is independently asserted by current452Oracle and the new schema
suite. Blind106→108 replacement would destroy historical evidence; this
bounded correction is explicit in the matrix, not a scope exception.

## Open questions closed

1. **Replacement aggregate:** §7.4 pins TASK_REPLACED aggregate UUID to
   oldTask.id, key to oldTask.task_id plus newTask.task_id, payload taskId to
   old protocol ID and newTaskId to new protocol ID, old owner/subject and
   winning returned terminal time/reason. TASK_CREATED uses newTask.id. This
   records termination of the old aggregate; exact eight append arguments,
   NULL ciphertext and payload-only hash are specified. Test distinct UUIDs
   and legacy opaque protocol IDs, never parse legacy IDs.
2. **Provider open:** §§4.2/7.1 prove all seven non-callee fingerprint fields
   equal before using stored create-fingerprint equality/inequality. Never
   decrypt a persisted task, even under locks. Open only the newly sealed
   transient input for required local D06 roundtrip, after deciding a new task
   is needed and before any create/expiry/replacement DML. No network fetch,
   open on replay/GET/cancel/history, or malformed-identity fallback.
3. **Metadata:** §2.1 pins businessType omission to EVIDENCE_CALL, explicit
   exact baseline only (OpenAPI1–64 envelope plus docs13/14 whitelist).
   Explicit unsupported/null/type/length values are422 VALIDATION_FAILED.
   clientReference on both commands is omitted or non-null string1–128 code
   points, valid Unicode, nonblank and no NUL; invalid values are422, with
   no trimming/casefolding. Create discards it; cancel fingerprints exact
   supplied text or omitted→null. Policy beyond the schema envelope is
   acknowledged explicitly, not falsely attributed to an OpenAPI pattern.
4. **Boundary:** §5 records actual source behavior: filter has no query check
   or TRACE branch; method/raw-route nonadmission is404; REQUEST-only filter
   is bypassed on ERROR dispatch, whose non404/401/503 container error maps
   to500 INTERNAL. Existing embedded catalog HTTP test asserts TRACE500,
   while a direct filter TRACE is404. New tests pin both with no invocation
   or echo. Nonempty task query422 is explicitly **new task-only behavior**
   after authentication/header/Accept checks, not an “existing” guarantee;
   empty/no query accepted, other endpoints unchanged.

Denial precedence is reconciled between §§5/6/7: acquire activation head at
lock rank4, but evaluate current account/workspace and binding authority
before activation denial, then call exclusion, create identity, slot/state.
Cancel retains scoped404 before key identity conflicts, exact durable replay
before non-PENDING classification, and conflict before expiry mutation.
Metadata/boundary/dependency and role failures remain explicit safe wire
outcomes; lock order is not error precedence.

## Preserved scope and allocation

- Exact three routes, V001–V022 immutability, exact V023 SQL fence and its
  two-column/three-check/partial-index/guard/two-grant authority are retained.
  No public field, repository production role/schema expansion or future
  IVR/provider/recording/billing slice is introduced.
- Three vertical slices remain S1 authorized create/read, S2 serialized
  replacement/expiry, S3 durable cancellation/V023/whole-goal evidence.
- Eight unit classes ×8 methods =64; four IT classes ×12 =48; total112.
  Unit allocations S1/S2/S3=40/9/15; IT=12/9/27. Expanded cases use these
  allocated methods; A's planned risk-gate method is renamed before creation,
  not an existing historical test rename. Oracle helpers have no @Test.
- Final inventory remains Surefire159/1424, Failsafe61/904, total220/2328,
  annotation lines2329, POM explicit IT includes61; existing identities stay.
- §11 retains focused unit/new IT, clean full unit, all61 IT, OpenAPI,
  offline helper, exact current CI inventory/JAR/firewall and cumulative
  protocol/security/capacity/acceptance commands. Adds explicit focused
  omitted-consumer/target021 regression IT command. No command is a pass claim.

## Checks performed

Only local read-only source/contract comparisons, hashing, plan consistency
checks and Git scope/whitespace checks were performed. No Java/Maven, Docker,
PostgreSQL, npm, JAR, firewall, hosted CI or independent re-review was run.

| Check | Observed result |
| --- | --- |
| Fix HEAD/branch baseline | Explicit git-dir HEAD is bd3ed3b21e90728d8b5a20ebeaa7ec9f70da8f15; pre-existing untracked .codex is not this task's output. |
| V023 SQL extraction |4487 LF bytes; signed Flyway CRC32 **-572904005**; LF SHA256 **f797f04e10e7d764f63f98227b9b2b69d540f56482921e94d6815c9db032ed28**. Exact fence byte equality to HEAD's original plan PASS. CRC is over UTF-8 lines without line separators, not ordinary whole-file CRC. |
| Frozen migration prefix | All22 V001–V022 LF-normalized blobs compared individually with base ada65527ca89ba34cdd057c918bfa81212f22926: identical. Individual byte/CRC/SHA measurements computed locally; no migration resource created. |
| Production/resource manifest |393 sorted main-Java/resource entries, LF SHA256 **1039e5fce9029303a4ed70efeebb2827b67f7e98e4bfb0f58bd62f0c010d99bc**, unchanged. Inventory368 main Java/263 test Java/25 resources remains baseline. |
| Frozen OpenAPI | LF SHA256 **3bf14789e725f4be18014d805c69d0cb808f47bda4c6b1db8c80068d63e04c0f**, unchanged. |
| Existing-test allowlist/matrix | Exact58-path set equality, no missing/extra matrix entries; all58 existing paths exist. Source scan's48 count/oracle consumers are included; historical/current distinctions manually checked. |
| Planned methods and selectors |64 named unit +48 named IT, per-class8/12 and staged40/9/15 +12/9/27 confirmed; all25 focused selector occurrences resolve to existing files or explicit new test paths. |
| Removed risk gate | No readBindingAndRisks, binding/risk read, subject_risk_state SELECT or no-OPEN-risk predicate remains in the plan. Positive OPEN non-ban tests are intentional. |
| Frozen inputs | Control, both accepted review artifacts, docs14/15, OpenAPI, production provisioning SQL, POM and CI compared with HEAD: LF-normalized equality. Whole Git diff confirms no source/test/build/contract/Control/review write. |
| Git whitespace/scope | `git diff --check` PASS; new evidence also checked with `git diff --no-index --check /dev/null <evidence-path>`; only authorized plan modification and new evidence deliverable. Existing LF→CRLF Git warnings are notices, not file rewrites or a repaired Git configuration. |

Revised plan: **126814 LF bytes**, LF SHA256
**8922b0805dc5ac0aa789999587a154f754a940703df703550621a837d8a053e6**.
This pins the document, not acceptance of its future implementation.

Accepted review artifacts remain unchanged:

- A LF SHA256 `ad278e7c73eab83c4944bd1645e42358126496d1c01bee073ecab8d9bf7326a2`.
- B LF SHA256 `dc6f16aa9a09693dc23e8dcc98d287a4ee76466c925168a9f105e4261abe5f4c`.

Git access uses read-only explicit options because .git points to a Windows
path: `--git-dir=/mnt/d/codex-call/.git/worktrees/codex-call17 --work-tree="$PWD"`.
No pointer/config repair, stage, commit, branch change or remote command.

## Residuals and stop point

- **Plan acceptance pending:** Controller owns fresh A/B re-review and
  adjudication; this author does not initiate or request it.
- **Implementation verification pending:** real PostgreSQL16 upgrade/ACL,
  connection/role restoration, concurrency, atomic events, deadline crossing,
  rollback and ambiguous commit require §11's future evidence.
- **External deployment prerequisites:** Database/Security supplies the
  exact-three-role LOGIN and D06 key/provider custody; Telephony supplies the
  trusted masked access line. No provider/credential fallback or production
  readiness claim. PA25 baseline topology is not PA50 deployment sufficiency.
- **Operational risk:** explicit pool maximum2 and timeouts require SRE
  capacity validation before deployment, not a new capacity feature.
- **Inherited DB risk:** V005 guard permits other writers' pairless
  PENDING→CANCELLED or CLAIMED→CANCELLED. PA50 SQL forbids them; do not expand
  confirmed V023. Database/IVR must separately review future writer contracts.
- **Future integration release blocker:** noncooperating call/claim writers
  invalidate application-level subject exclusion; require lock cooperation
  before compatible release, without implementing those writers in PA50.
- **Compatibility/census:** legacy CANCELLED/null never gains replay identity;
  legacy opaque IDs remain readable and eligible PENDING rows cancellable
  via internal UUID. No backfill or protocol-ID parsing.
- **Explicit deferred policy:** phone syntax is not country/trunk/deliverability
  certification; Q24 risk-based call blocking remains separately unapproved.
- **Stop-and-escalate only if newly discovered:** concrete representability,
  schema/contract or unlisted-file need requires Controller/user decision.
  No known unresolved plan-design blocker is carried into this revision.

No source, test, migration, OpenAPI, docs14/15, Control, build, CI or review
artifact edits; no stage/commit/push/PR/merge/approval/reviewer request or
external comment. Stop here before fresh A/B plan re-review.

STOP before plan re-review
