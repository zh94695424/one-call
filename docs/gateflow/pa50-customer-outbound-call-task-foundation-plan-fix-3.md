# PA50 plan fix3 — fail-closed taskId transport boundary

## Authority, inputs and completion

- Task: `pa50-plan-fix3-gpt61sol-20261208-01`; date: 2026-12-08.
- Work unit: `PA50-customer-outbound-call-task-foundation`; gate: bounded
  `plan fix` only. Sole author; dispatch runtime Codex runner, provider `gpt`,
  configured model `gpt-6.1-sol`, reasoning `high`, as supplied by Controller.
  Complete `gateflow` and `sub-agents` skills under
  `/mnt/c/Users/Administrator/.codex/skills/` were read. No child author,
  reviewer, provider invocation, retry or provider switch was initiated.
- Branch: `codex/pa50-customer-outbound-call-task-foundation`; observed input
  HEAD: `a10d01d4d3179fe01f0fa749577106810289022e`.
- Input plan: `docs/gateflow/pa50-customer-outbound-call-task-foundation-plan.md`,
  137,446 bytes, SHA256
  `4ecfda88aa86a5139785382cd3db155844afaa8e2288365f5763d078e0bce2ae`.
- Input Control: `docs/gateflow/project-execution-control.md`, 3,456,049 bytes,
  SHA256 `72898020f5ef0677b2791928726358a01939aa61e0fa4897903d05b6b7e3e40c`.
  Both input hashes matched dispatch. Complete current plan, all PA50 Control
  sections through the transport decision, blocked S1 artifact, final plan
  reviews and the directly relevant code/OpenAPI/V005/test excerpts were read
  before editing. Control and historical artifacts are not edited.
- Revised plan: 147,787 LF bytes, SHA256
  `c71e13d40dee4e6892ec16a07090253c8b43ee0dcc06ced2cd6efa8849c34968`.
- Status: **COMPLETE at plan-fix level; `PA50-S1-B1` 已修复 in the plan**.
  No new unresolved contract choice was found. This is not independent
  re-review, S1 implementation, runtime verification or release acceptance.
  Next entry remains fresh peer-isolated A/B plan re-review by Controller;
  this author stops before it and does not modify Control or advance a gate.

## Accepted problem and binding user decision

`PA50-S1-B1` identified a real contradiction, not an implemented route failure:
old §2.1 promised GET/cancel support for legacy opaque IDs of 1–64 Unicode
code points, nonblank/no NUL/invalid Unicode, while §5 retained percent,
semicolon, encoded-slash and raw-URI defenses. `legacy task` and `legacy;task`
fit the broader scalar/storage domain but cannot be addressed under those
defenses. The blocked S1 artifact is historical evidence; its PostgreSQL
results were not rerun or adopted as this fix's runtime evidence.

On 2026-12-08 the user explicitly chose the fail-closed URL-safe boundary:

- GET/cancel accepts exactly one **raw** segment of 1–64 ASCII characters in
  `[A-Za-z0-9._~-]`, excluding exactly `.` and `..`; no UUID-only restriction.
  New lowercase UUIDs and safe opaque `legacy-task-id` are valid.
- No percent decoding or path normalization. Preserve the exact
  `contextPath + servletPath == requestURI` admission check. Raw percent and
  every escape, encoded slash, raw/encoded semicolon, spaces, other
  non-unreserved ASCII, non-ASCII, plus, backslash, double slash, parameters,
  aliases and extra segments are safe404 before authentication. Missing or
  invalid bearer cannot turn an invalid-ID404 into401 or422.
- Stored IDs outside that subset remain immutable but GET/cancel cannot
  address them. No backfill, rewrite, alias, lookup fallback or DB CHECK.
  V005 and frozen OpenAPI remain byte-identical. This is an intentional,
  explicit **fail-closed compatibility boundary**, not a claim that V005 or
  OpenAPI already specified the narrower transport domain.
- Admitted-route query/body/error behavior, accepted findings, V023,
  allowlists, three slices and least-privilege authority remain unchanged.

## Exact revised sections and semantic delta

| Plan location | Old meaning | Revised meaning |
| --- | --- | --- |
| §1 authority/read basis | Fix2 inventory-only handoff predating final acceptance and the S1 blocker. | Names fix3/input HEAD, final reviews and user transport decision; only plan plus fix3 evidence may change, no implementation acceptance. |
| §2.1 generated/legacy task-ID bullet | All well-formed nonblank 1–64-code-point opaque IDs described as GET/cancel accepted. | Exact raw ASCII unreserved subset excluding `.`/`..`; UUID generation unchanged, safe legacy opaque supported; outside-subset stored IDs immutable/unaddressable with no DB/schema/lookup workaround. |
| §5 precedence steps 1/2/4 | Generic raw-route defense, but credential401 said to precede path validation and opaque taskId validation appeared after authentication. | All taskId shape/length/ASCII/dot restrictions are boundary admission404 before authentication;401/503 precede only subsequent admitted-route validation; no broader post-auth taskId422 rule. |
| §5 exact admission and finite edge table | No executable taskId character predicate or exact dot exclusion. | Two full-string route regexes `[A-Za-z0-9._~-]{1,64}` plus separate exact `.`/`..` rejection and mandatory raw-URI equality; no copy of broader `[^/;%]+`, decoding or normalization. Explicit positive/negative and bearer-precedence matrix. |
| §5 source-baseline explanation | Existing filter equality and TRACE/query behavior described. | Retains all facts; names the narrower task-only predicate. Direct-filter raw/mismatch probes are separate from embedded HTTP evidence; client normalization is never counted as server rejection. |
| §3 pin provenance; §10.3 measurement provenance | Earlier plan-turn measurements phrased as this turn's calculations. | V023 fence/pins rechecked unchanged; pre-implementation source counts retained as historical source facts, not runtime/addressability evidence. Numeric table and matrix unchanged. |
| §10.1 existing S1 web methods | Generic aliases and authentication-before-binding assertions. | Full §5 domain/edge table; safe non-UUID/UUID admission, raw/decoded mismatch, invalid-ID404 even with invalid bearer, admitted-ID401/503/query422 preserved. Same method identities/counts. |
| §10.1 existing S3 cancellation-route method | Generic cancellation route/body assertion. | Same transport/pre-auth404 matrix as GET, safe opaque non-UUID, invalid-ID before body/key/query; no cancellation lifecycle/identity change. |
| §10.2 fixture guidance and S1 explicit-read method | Broad opaque legacy support not transport-qualified. | Safe `legacy-task-id` GET200 with distinct internal UUID; outside-subset V005-valid rows remain unchanged and cannot be retrieved by aliases. Wire percent/semicolon/encoded-slash/non-ASCII/dot variants reject before invalid bearer/auth/lookup; raw untransportable cases covered directly in web tests. |
| §10.2 existing S3 concealment/projection methods | Missing/foreign/key lookup and namespace/projection checks. | Adds only shared invalid-ID pre-auth404/immutability subcases and safe legacy cancellation/replay200 using internal UUID; no new method or later lifecycle behavior. |
| §11 packaged route probes | Generic percent/semicolon/extra404 and valid route401/503. | Valid route probes explicitly use safe IDs; transportable domain negatives include invalid bearer, no normalized alias; raw client limitations cannot be fabricated as JAR evidence. Existing HEAD/TRACE/error paths remain. |
| §12 documentation/legacy census/residual/stop wording | All opaque legacy IDs called readable/cancellable; stale fix1 artifact name. | Qualifies addressability to the exact transport subset, records compatibility boundary and B1 plan closure, preserves census owner and no rewrite/fallback; names fix3 evidence and stops before re-review. |

Plan anchors: §2.1 at
`docs/gateflow/pa50-customer-outbound-call-task-foundation-plan.md:135`,
precedence at `docs/gateflow/pa50-customer-outbound-call-task-foundation-plan.md:516`,
exact predicate/table at
`docs/gateflow/pa50-customer-outbound-call-task-foundation-plan.md:567`,
S1 web at `docs/gateflow/pa50-customer-outbound-call-task-foundation-plan.md:1376`,
fixture at `docs/gateflow/pa50-customer-outbound-call-task-foundation-plan.md:1473`,
S1 IT at `docs/gateflow/pa50-customer-outbound-call-task-foundation-plan.md:1496`,
JAR probes at `docs/gateflow/pa50-customer-outbound-call-task-foundation-plan.md:1950`,
compatibility/stop record at
`docs/gateflow/pa50-customer-outbound-call-task-foundation-plan.md:1991`.

## Direct repository evidence

- `backend/src/main/java/com/onecall/core/customer_iam/internal/web/CustomerBoundaryFilter.java:93`
  obtains servletPath. At line118 it denies an unlisted method/path or failed
  `(request.getContextPath() + servletPath).equals(request.getRequestURI())`
  with notFound and returns; authentication is later at line126. Outbound
  task routes are currently absent. Adding bounded task predicates before
  that authentication reuses the existing admission seam, not a new framework.
- `backend/src/main/java/com/onecall/core/customer_iam/internal/web/CustomerWebConfiguration.java:60`
  registers only REQUEST dispatch. `CustomerApiErrorController.java:30` in
  that same directory preserves ERROR404 mapping; other container errors
  retain the existing sanitized behavior. No dispatcher/error policy changes.
- `backend/src/test/java/com/onecall/archtests/CustomerCatalogOffersWebTests.java:156`
  tests method/alias/trailing/encoded variants, including TRACE500 at the
  embedded container. Its request helper at line91 builds Java HTTP URIs;
  it cannot prove a raw space/percent/dot variant rejected by the server if
  the client rejects/normalizes it first. Plan §5 therefore distinguishes
  direct-filter request doubles from embedded HTTP, preserving TRACE split.
- `api/openapi/onecall-v1.openapi.yaml:2657` and
  `api/openapi/onecall-v1.openapi.yaml:2718` freeze exact GET/cancel operations.
  Their required taskId path schemas are strings, minLength1/maxLength64,
  **without a pattern**. `api/openapi/onecall-v1.openapi.yaml:6320` freezes
  the closed task projection; create/cancel DTOs remain unchanged. The user
  decision is supplemental admission policy, not an invented schema pattern.
- `backend/src/main/resources/db/migration/V005__ivr_task_session_call.sql:41`
  freezes `CHECK (length(task_id) BETWEEN 1 AND 64 AND btrim(task_id) <> '')`.
  Its guard at line399 includes `NEW.task_id IS DISTINCT FROM OLD.task_id`
  among immutable fields. Narrowing the transport is not authority to alter
  either predicate or existing IDs.
- `backend/src/test/java/com/onecall/archtests/container/PostgresContainerIT.java:429`
  independently pins that exact V005 CHECK's catalog form. No historical
  V005 schema/ACL expectation is changed to impose the transport subset.
- `docs/15-production-openapi-surface-spec.md:72` lists the exact three task
  operations; `docs/13-ivr-call-task-and-inbound-design.md:153` describes
  explicitly scoped task read/cancel. Frozen documents are not rewritten.

## Cumulative invariant and static-check results

Checks use local stdlib parsing/comparison and read-only Git; **none are
runtime implementation evidence**. Ordinary Git failed on the Windows
pointer; all subsequent Git used:

```text
git --git-dir=/mnt/d/codex-call/.git/worktrees/codex-call17 --work-tree="$PWD" ...
```

No pointer/configuration repair was attempted. Initial status had only the
explicitly authorized private `.codex`; its contents/size were not inspected,
copied or changed. It is excluded from deliverables and all manifests here.

| Check | Observed result |
| --- | --- |
| Plan baseline hash and branch/HEAD | Exact supplied plan/Control hashes and branch/HEAD matched. |
| V023 SQL fence comparison | Byte-equal to input plan; **4,487 LF bytes**, signed Flyway CRC32 **-572904005**, LF SHA256 **f797f04e10e7d764f63f98227b9b2b69d540f56482921e94d6815c9db032ed28**. CRC uses concatenated UTF-8 lines without line separators. V023 resource remains absent. |
| Unrelated plan sections | §§4/6/7/8/9 byte-identical to input; §3 identical except explicit historical/recheck provenance sentence. Thus exact credential, SQL, state machines, Outbox, three slice definitions and all file allowlists remain unchanged. |
| §10.3 inventory and §10.4 lockstep matrix | From the stage table through end of §10.4 byte-identical to input. Stage counts, historical pins, exact transforms and CI/POM enrollment obligations are untouched. |
| Existing-test registry | §9 and §10.4 each **65 unique existing paths**, set-equal; no duplicates/missing/extra paths; both ordered extractions equal input. |
| New method identity extraction | **64 unit + 48 PostgreSQL IT** named methods; ordered identities equal input. Added cases stay inside allocated methods, stage table unchanged; no new class/test/inventory or fourth slice. |
| Route extraction | Exactly the two full-string task regexes extracted; exact `.`/`..` exclusion independently required. Literal create and slice allocation unchanged. |
| Static route-domain model | **344 assertions pass**: each of GET/cancel has12 valid examples,32 explicit invalid variants and128 ASCII-character probes. This models plan predicates only, not Java/filter/container execution. |
| Contradiction text scan | Old post-auth opaque taskId validation, credential-before-path claim and unconditional readable-legacy claim absent; exact raw equality, pre-auth rejection, safe legacy ID, compatibility/no-DB-CHECK wording present. |
| Frozen inputs | **22/22 V001–V022 + OpenAPI + docs12/13/14/15/17 = 28/28** LF-equal to HEAD; their measured raw-byte SHA256 manifest rechecked unchanged. Worktree frozen files use CRLF versus Git LF, so LF comparison is not falsely called raw blob equality. No frozen file was written. |
| Control | Still exact raw SHA256 `72898020f5ef0677b2791928726358a01939aa61e0fa4897903d05b6b7e3e40c`. |
| Historical evidence | Fix1/fix2, blocked S1 and both final review hashes match the accepted Control records; no review verdict, accepted finding, prior artifact or Control was edited. |
| Whitespace and scope | `git diff --check` passes; new artifact also checked separately because it is untracked. Exactly the two authorized documentation deliverables, no staged changes; `.codex` remains out of scope. |

Raw V005 SHA256 is
`6feb3cbc87014fc83362e6faa33cc8d4107348c31540bf382df320657dc8d065`;
its LF SHA256 is
`2f4cdef48fd5b1cec9b5f4479e99df3359073c94bf2c45cbc5b2cf8e87ba9310`.
Raw OpenAPI SHA256 is
`d89f14bad0f98b73835d47562c38a19a175a2c7aeb61bfaf9b2bd73a3b1194a1`;
its unchanged frozen LF pin is
`3bf14789e725f4be18014d805c69d0cb808f47bda4c6b1db8c80068d63e04c0f`.
Local detailed static result manifest is outside the repository at
`/tmp/pa50-plan-fix3-static-results.json`; no additional repository artifact
is required to apply the plan.

Prior findings stay closed at plan level: A-01 no create-time OPEN-risk gate;
A-02/F1 exact existing-test inventory; A-03 exact externally provisioned
three-role credential with no Operations fallback; A-04 same-key replay vs
different-key409 reconciliation. OQ-1 replacement old aggregate, OQ-2 no
stored-envelope decryption, OQ-3 metadata policy and OQ-4 query/TRACE dispatch
remain accepted. Fix3 changes only OQ-4/task transport specificity and the
contradictory addressability statements, not the other decisions.

## Planned tests, residuals and stop

- S1 web's two existing route/auth methods cover every §5 candidate and
  ASCII/length/dot boundary, missing/invalid/valid bearer and unavailable
  verifier, zero verifier/service/dependency interaction on rejection,
  safe404 headers, raw/decoded mismatch, and admitted-route401/503/query422.
- S1's existing PostgreSQL explicit-read method proves safe legacy GET200
  with a distinct internal UUID, actual scope404, no lookup alias, and
  immutable out-of-transport rows. No runtime suite ran in this fix.
- S3's already approved route/concealment/projection methods reuse the same
  contract, including invalid-ID404 before key/body/auth and safe legacy
  cancel/replay200. This does not implement or redesign S3 identity/lifecycle.
- Existing §11 full focused/regression/unfiltered tests, inventory/XML,
  packaged JAR/firewall and frozen OpenAPI/non-backend gates remain required.
  No Docker, Maven, Java, PostgreSQL, npm, JAR, hosted CI or implementation
  tests were run by this plan-only task; static checks cannot replace them.

| Residual / uncovered area | Classification and owner |
| --- | --- |
| B1 contradiction | Fixed in current plan fix3; Controller owns fresh A/B re-review and gate decision, no author self-acceptance. |
| Actual raw-route/container behavior, especially dot/non-ASCII/untransportable raw inputs | Covered by approved S1 and S3 tests, implementation authors/IVR; use direct-filter and truthful embedded evidence; stop on inability to satisfy the accepted contract rather than decode/normalize. |
| Existing outside-subset IDs | Explicit accepted fail-closed compatibility boundary; Database/Security owns census and deployment communication. No rewrite/backfill/alias/fallback; no new migration or user choice pending. |
| SQL/ACL/concurrency/rollback/recovery and full suite | Covered by existing approved S1/S2/S3 validation, IVR/Database; still unproven, no implementation claim. |
| External three-role LOGIN, D06 keys/provider, masked access line | Existing deployment prerequisites, Database/Security/Telephony; fail closed, no credential provisioning or production-readiness claim here. |
| Pool/timeouts/capacity and future cooperating call/claim writers | Existing operational/integration release conditions, SRE/Platform/IVR/Telephony; not new fix3 work. |
| Prior low CI/POM/XML literal-lockstep note | Existing implementation/full-validation owner; exact registry and §10.3/§10.4 obligations unchanged. |

Exactly these repository paths are changed/created:

```text
docs/gateflow/pa50-customer-outbound-call-task-foundation-plan.md
docs/gateflow/pa50-customer-outbound-call-task-foundation-plan-fix-3.md
```

**STOP before plan re-review.** No stage, commit, push, new branch, PR,
merge, approval, ready action, reviewer request, comment, issue mutation,
remote CI or other external action occurred. Private metadata was not
opened, copied, modified, deleted, staged or committed. No third repository
path is needed; no remaining blocker or new contract decision is known.
