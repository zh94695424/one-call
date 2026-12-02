# PA47 — JAR-smoke contract alignment plan

## 1. Authority and boundary

- Task: `pa47-jar-smoke-contract-alignment-plan-gpt-20261202-01`; GPT/high planning author; December 2, 2026 (Asia/Shanghai). Gate: plan authoring only; no implementation or review entry.
- Authority: active PA47 checkpoint in `docs/gateflow/project-execution-control.md`. PA46 merged as PR #59 at `2026-12-02T01:08:11Z`, merge `aa293d68d84cc45a78fb8fd4abe7db7e31a89c49`. Actual local HEAD is `e2f0e7f7f6819455f67277cd84e717bba83597a8` (`gateflow: record PA47 goal confirmation`), whose parent is that merge; this is not an unexplained product-code divergence. Initial status contains pre-existing untracked `.codex`, to preserve untouched.
- Confirmed goal: correct only the no-persistence, web-only executable-JAR smoke contract for exact `GET /api/v1/operations/audit`. Missing denial-event persistence must continue to fail closed with sanitized `503 SERVICE_UNAVAILABLE`.
- Authoring writes exactly `docs/gateflow/pa47-jar-smoke-contract-alignment-plan.md`. After separate authorization, the single implementation slice changes exactly `.github/workflows/ci.yml`, in step `default and opt-in web jar smokes`, audit rows currently at lines 3317–3321. No other implementation path is needed.
- Non-goals: no Java, filter/service behavior, Java test or test expectation, migration, audit-event contract, OpenAPI, docs/12/14/17 or other product documentation, POM, README, security-contract behavior, dependency, test inventory, profile or broad CI cleanup change. This gateflow plan is the sole documentation exception. No persistence/verifier adapter or fake bean is added to smoke startup.

## 2. Product-correctness proof and evidence

Read inputs: merged PA46 plan (especially decisions 1A/2A and §6.1), plan-fix-4 closure, cumulative implementation and fix-5 reconciliation, aggregate-fix-1 JAR evidence, docs/17 §17 audit-access rules, `OperationsBoundaryFilter`, `EmployeeBearerAuthenticator`, scoped `OperationsAuditReadServiceTests` and `OperationsAuditReadWebTests`, and the complete CI JAR-smoke step (default boot, both web launches, all probes/assertions and cleanup).

1. `docs/17-production-security-design-spec.md:643` requires employee ADMIN/OPS-only audit reads and distinct `AUDIT_READ`/`AUDIT_READ_DENIED` access events, never recursive `audit.append_fact`. PA46 decision 1A explicitly includes credential denials on the exact audit GET and requires fail-closed behavior when their evidence cannot commit. PA46 §6.1 explicitly preserves 401 only when denial append succeeds; missing-port/flag-off failure returns 503.
2. `OperationsBoundaryFilter.java:54` onward identifies exact GET/read routes, then rejects noncanonical raw URIs and wrong methods with `NOT_FOUND` **before authentication**. Only the exact audit read sets `auditRead` true. These 404s do not need an appender and must not change.
3. `EmployeeBearerAuthenticator` rejects missing or malformed Authorization as `UNAUTHENTICATED`. In `OperationsBoundaryFilter.java:84–94`, that audit-only rejection must first append `AccessEvent(trace, time, "AUDIT_READ_DENIED", "SERVICE", null, "UNAUTHENTICATED")`. `accessEvents.getObject()` with no bean throws a runtime exception; a throwing append or null event ID also enters the runtime-exception catch. That catch writes `Code.SERVICE_UNAVAILABLE` with the same server-generated trace and returns, suppressing the original 401 and never entering the controller/service. This is the decisive product branch, not a blanket policy that all authentication failures are 503.
4. CI launches only `--spring.profiles.active=web`, scrubs DB/Spring environment prefixes and supplies no persistence or verifier adapter. Therefore the three missing/malformed-credential rows cannot commit denial events and must be 503. The syntactically valid `Bearer smoke-opaque` row is different: no verifier yields authenticator `SERVICE_UNAVAILABLE` directly, with no denial append attempt. Its existing 503 remains correct.
5. Existing `OperationsAuditReadWebTests.credentialDenialsUseOneServiceEventWithProblemTrace` retains 401 when append succeeds; `missingOrFailingAppenderSuppressesCredential401` proves throwing and missing appender produce 503; `wrongRouteAndMethodNeverAppendCredentialEvents` proves 404 before append. Scoped service tests `successCommitsReadBeforeAppendingOneTraceBoundEvent`, `frozenDenialsAppendOnlyAfterReadRollback`, `failedAppendOverridesBothPageAndMappedDenial`, and `nullAppendResultAndMissingOrAmbiguousPortFailClosed` independently pin successful-event ordering and fail-closed precedence. None needs modification.

Evidence limits: PA46 implementation §10.1 records the accepted Windows-native clean full verify (1:34 h, finished December 1, 2026 at 19:35:36 +08:00): 145/1304 Surefire plus 54/826 Failsafe, zero failures/errors/skips. Aggregate-fix-1 corrected packaged migration cardinality 20→21 and checked the actual ZIP assertion against an existing JAR (SHA256 `a3461e290496faa8996357720c5ac1f964410ce5f612ef1a8e4de38a125b8af2`); it explicitly did **not** run JVM/HTTP smoke or prove fresh compilation. PA47 Control records the later hosted `java-runtime` failure on stale audit 401 rows after the full suite. Neither historical result is a green corrected-smoke claim.

## 3. One implementation slice: exact probe delta

Keep route, ordering and header dictionaries unchanged. Within only the `path = "/api/v1/operations/audit"` four-row block:

| GET request headers | Current expected status / code / title | Planned expected status / code / title | Reason |
| --- | --- | --- | --- |
| `{}` | `401 / UNAUTHENTICATED / Authentication required` | `503 / SERVICE_UNAVAILABLE / Service unavailable` | Missing credentials require denial append; absent appender overrides 401. |
| `{"Authorization": "bad"}` | `401 / UNAUTHENTICATED / Authentication required` | `503 / SERVICE_UNAVAILABLE / Service unavailable` | Malformed bearer takes the same denial-event failure branch. |
| `{"Authorization": "Bearer smoke-opaque"}` | `503 / SERVICE_UNAVAILABLE / Service unavailable` | Unchanged | Valid bearer syntax, unavailable verifier; direct infrastructure 503, not a persisted denial. |
| `{"Accept": "text/html", "X-Trace-Id": "untrusted"}` | `401 / UNAUTHENTICATED / Authentication required` | `503 / SERVICE_UNAVAILABLE / Service unavailable` | Still missing credentials; HTML preference/untrusted trace must not evade sanitized fail-closed output. |

**All three covered authentication-rejection rows expect 503, not just one. All four canonical audit GET rows consequently expect 503**, but the opaque-bearer row already does and has a different cause. Exactly three tuple substitutions, no rows added/removed, no generalized 401→503 replacement. Both error-path iterations reuse these rows: six changed runtime outcomes, eight canonical audit GET checks overall.

Retain, without edits:

- Audit wrong methods `POST`, `PUT`, `PATCH`, `DELETE`, `HEAD`, `OPTIONS`: `404 / NOT_FOUND / Not found`. Do not add or reinterpret audit TRACE behavior.
- Audit GET aliases: `path + "/"`, `path + ";x"`, `path + "%25"`, `path + "/extra/extra"`, `/api/v1/operations/audit%2F`, `/api/v1/operations//audit`, `/api/v1/operations/audit/00000000-0000-0000-0000-000000000001`, `/api/v1/operations/audi%74`: the same 404 tuple. Four canonical GETs + six methods + eight aliases = 18 audit probes per error path, 36 overall.
- Shared exact status check; `application/problem+json`; `Cache-Control: no-store`, `Pragma: no-cache`, `X-Content-Type-Options: nosniff`; no `Set-Cookie`; exact five-key problem object `{type,title,status,code,traceId}` and `about:blank`/title/status/code equality; canonical UUID traces unique within each launch; existing no-secret/no-leak regex `smoke-opaque|untrusted|jdbc:|password|exception|timestamp|<html` (case-insensitive).
- Existing conditional `WWW-Authenticate` assertion unchanged: `Bearer` only for 401, absent otherwise. Thus changed audit rows must now have **no** challenge, while unrelated 401 challenges remain required. Preserve HEAD's empty-body/header-specific branch exactly.
- Default non-web successful boot and no web-server/`HikariPool` log check; both web error paths `/error` and `/internal/pa34-error`; all other customer/public/media/operations probes (including trial-policy 401s, error dispatch and TRACE checks); web `HikariPool` absence; startup timeouts, ephemeral ports and JVM terminate/wait/kill cleanup. Preserve the migration/firewall, full-suite and exact inventory steps outside this block.

This is behaviorally meaningful: the real packaged application must exercise mandatory-denial-evidence failure and return the full sanitized 503 contract, while canonical-route isolation and all neighboring wire contracts remain enforced. Do not weaken the harness to accept either 401 or 503, skip rows, ignore failures, change the generic checker or change production code to satisfy stale expectations.

## 4. Exact bounded validation for the implementation gate

These are future implementation commands, **not commands executed or results claimed by this planning task**. Store transient extraction/logs outside tracked paths. Capture pre-edit status, baseline commit and workflow bytes; preserve pre-existing changes. On this WSL checkout ordinary Git fails because `.git` contains a Windows drive path; use read-only overrides rather than editing metadata:

```bash
export GIT_DIR=/mnt/d/codex-call/.git/worktrees/codex-call16
export GIT_WORK_TREE="$PWD"
export GIT_OPTIONAL_LOCKS=0
git status --short
git rev-parse HEAD
git diff --check
```

### A. Prove exact assertion-only scope

Run from repository root after the three edits. Use the fixed current baseline below; if the authorized implementation base changes, first verify its workflow is identical and explicitly record the new base rather than silently substituting it.

```bash
python3 - <<'PY'
from pathlib import Path
import subprocess

base = "e2f0e7f7f6819455f67277cd84e717bba83597a8"
before = subprocess.check_output(["git", "show", f"{base}:.github/workflows/ci.yml"], text=True)
after = Path(".github/workflows/ci.yml").read_text()
anchor = '                      path = "/api/v1/operations/audit"\n'
assert before.count(anchor) == 1
start = before.index(anchor)
end = before.index('                      for method in ("POST", "PUT", "PATCH", "DELETE", "HEAD", "OPTIONS"):', start)
old = '401, "UNAUTHENTICATED", "Authentication required"'
new = '503, "SERVICE_UNAVAILABLE", "Service unavailable"'
audit = before[start:end]
assert audit.count(old) == 3
assert after == before[:start] + audit.replace(old, new) + before[end:]
print("PASS: exactly three audit-only tuple substitutions; all other workflow text unchanged")
PY
git diff -- .github/workflows/ci.yml
git diff --check
```

Also inspect raw diff/newlines to reject whole-file CRLF/LF churn; the text assertion normalizes line endings and is not byte-preservation proof. Confirm all protected Java/test/migration/OpenAPI/docs/POM/README/security-contract paths unchanged and the test inventory still untouched. No source/test inventory recalculation or XML pass is inferred from stale reports.

### B. Build a current executable JAR, not a historical artifact

Use the repository-pinned JDK `21.0.13+9` and Maven wrapper `3.9.9`; in this environment `/opt/jdk21` is available, unlike the default Windows Java launcher. From repository root:

```bash
export JAVA_HOME=/opt/jdk21
export PATH="$JAVA_HOME/bin:$PATH"
java -version
(cd backend && ./mvnw -B -ntp -v)
(cd backend && ./mvnw -B -ntp -Dmaven.test.skip=true clean package)
sha256sum backend/target/onecall-runtime-0.0.1-SNAPSHOT.jar
```

Require exit 0, `BUILD SUCCESS`, and a newly built/repackaged `backend/target/onecall-runtime-0.0.1-SNAPSHOT.jar`; record tool versions, build command/exit, timestamp, size and SHA256. `clean package` compiles current production sources/resources and produces the Boot JAR without `container-smoke` or `verify`; `maven.test.skip=true` intentionally skips test compilation/execution **locally only**, not in CI. Preserve any useful prior local reports before clean, outside the repository; do not represent removed/stale reports as new results. No need to repeat the accepted approximately 1.5-hour PostgreSQL suite for three CI tuple changes. Do not change CI's existing full verify command or skip policy.

### C. Execute the actual corrected workflow smoke, including both error paths

Extract the entire checked-in run block, not a hand-written subset or in-memory replacement. From repository root:

```bash
python3 - <<'PY'
from pathlib import Path
import textwrap

workflow = Path(".github/workflows/ci.yml").read_text()
begin = "      - name: default and opt-in web jar smokes\n"
end = "      - name: production jar dependency firewall\n"
assert workflow.count(begin) == workflow.count(end) == 1
block = workflow.split(begin, 1)[1].split(end, 1)[0]
prefix = "        run: |\n"
assert block.startswith(prefix)
script = textwrap.dedent(block[len(prefix):])
assert script.startswith("python3 - <<'PYCODE'\n")
assert script.rstrip().endswith("\nPYCODE")
compile(script.split("\n", 1)[1].rsplit("\nPYCODE", 1)[0], "ci.yml:JAR-smoke", "exec")
Path("/tmp/pa47-current-jar-smoke.sh").write_text(script)
print("Extracted complete corrected default/web smoke")
PY
bash -n /tmp/pa47-current-jar-smoke.sh
sha256sum /tmp/pa47-current-jar-smoke.sh
set -o pipefail
(cd backend && bash /tmp/pa47-current-jar-smoke.sh) 2>&1 | tee /tmp/pa47-current-jar-smoke.log
```

Require exit 0 and the block's final `PA11 bounded default/web JAR smokes passed; no DB/verifier adapter; JVM cleaned up` message. Inspect output for four exact audit GET 503s, six method 404s and eight alias 404s **under each** `/error` and `/internal/pa34-error`, with all shared checks and all unrelated probes reached. Record actual total probes, exits and JAR identity; retain default/web logs and confirm both child JVMs exit. Do not stop after merely observing the first corrected audit response. A failure anywhere means the complete smoke did not pass.

If dependencies, Java launch or socket binding prevent runtime execution, record the exact command/error and classify validation as blocked, not green; have the authorized Controller run the same extracted block/current-JAR build in a socket-capable environment. This sandbox has historical socket limitations, so feasibility is not assumed. Do not modify assertions, activate persistence, add a fake adapter or rerun the long suite to mask an environment failure. Existing scoped Java tests need no new expectations or mandatory rerun; if regression evidence is requested, the bounded command is `(cd backend && ./mvnw -B -ntp -Dtest=OperationsAuditReadWebTests,OperationsAuditReadServiceTests test)`, separate from (and never a replacement for) the actual JAR smoke. Hosted CI's unchanged full workflow remains the later integration gate, not a result claimed by this plan or by bounded local smoke.

## 5. Residual risks and stop conditions

| Classification | Residual / disposition |
| --- | --- |
| Fixed in this slice | Stale three-row audit authentication contract caused deterministic smoke failure. All three become strict sanitized 503 checks; opaque-bearer 503 stays distinct. |
| Validation environment limitation | Restricted network/socket access or Windows launcher failure may block fresh packaging/HTTP smoke. Owner: implementation author/Controller. Report exact blockers; require the same checks elsewhere before claiming runtime success. No full-suite rerun or semantic workaround. |
| Coverage limitation, accepted | Web-only smoke proves no-adapter failures, not successful persistence, append failure injection, complete credential matrices or production readiness. Existing PA46 web/service/PostgreSQL evidence covers its own scope; do not claim fresh DB proof. |
| Regression risk, bounded | Global replacement, newline churn or altered generic assertions could weaken unrelated contracts. Owner: implementation author/reviewers. Exact-delta comparison and execution of the complete block guard this; reject any broadened patch. |
| Inherited production residuals, out of scope | PA46's documented anonymous-denial write amplification/fairness/capacity, retention/Q13, observability and later security hardening remain with their existing Security/Operations/Backend owners. This CI-only correction neither changes nor resolves them. |

No production semantic change is needed: the accepted filter already implements the required mandatory-event fail-closed behavior, and existing scoped tests explicitly distinguish successful append (401) from missing/failing append (503). The defect is the smoke's stale expectation, not the application or security specification. Documentation decision: no product documentation change; this plan supplies the rationale and validation recipe.

Stop implementation if the baseline audit block differs, appender/verifier availability differs from the documented web-only environment, passing requires changing any non-audit assertion or product/test/schema contract, or diff scope exceeds `.github/workflows/ci.yml`. Record the contradiction/blocker and return to the Controller; do not expand scope. Successful implementation handoff requires exactly the three substitutions, protected-path identity, a current-JAR build and complete dual-error-path smoke evidence (or explicit unresolved environment blocker, never acceptance).

Planning stops after writing and checking this sole authorized document. No implementation, commit, push, PR creation/update, merge, approval, mark-ready action, reviewer request, external comment or entry into plan review is authorized or performed.
