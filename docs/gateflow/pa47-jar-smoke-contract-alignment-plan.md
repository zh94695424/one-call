# PA47 — JAR-smoke contract alignment plan

## 1. Authority and boundary

- Task: `pa47-jar-smoke-contract-alignment-plan-gpt-20261202-01`; GPT/high planning author; December 2, 2026 (Asia/Shanghai). Gate: plan authoring only; no implementation or review entry.
- Authority: active PA47 checkpoint in `docs/gateflow/project-execution-control.md`. PA46 merged as PR #59 at `2026-12-02T01:08:11Z`, merged product base `aa293d68d84cc45a78fb8fd4abe7db7e31a89c49`. The plan-review checkpoint and this plan-fix task's observed HEAD are `66bec38a6fbc03c6e01095f15d684e1394b9af0d`, not the merged product base. Discover and record the actual authorized implementation HEAD separately under §4.A; later gate-document checkpoints must not be silently substituted. Pre-existing Control/review changes and untracked `.codex` are outside this task's writes and must remain untouched.
- Confirmed goal: correct only the no-persistence, web-only executable-JAR smoke contract for exact `GET /api/v1/operations/audit`. Missing denial-event persistence must continue to fail closed with sanitized `503 SERVICE_UNAVAILABLE`.
- Original authoring wrote exactly `docs/gateflow/pa47-jar-smoke-contract-alignment-plan.md`. Plan-fix task `pa47-jar-smoke-contract-alignment-plan-fix1-gpt-20261202-01` resolves only accepted `PA47-PLAN-A-01` by updating this cumulative plan and creating exactly `docs/gateflow/pa47-jar-smoke-contract-alignment-plan-fix-1.md`; implementation and re-review entry remain unauthorized. After separate authorization, the single implementation slice changes exactly `.github/workflows/ci.yml`, in step `default and opt-in web jar smokes`, audit rows currently at lines 3317–3321. No other implementation path is needed.
- Non-goals: no Java, filter/service behavior, Java test or test expectation, migration, audit-event contract, OpenAPI, docs/12/14/17 or other product documentation, POM, README, security-contract behavior, dependency, test inventory, profile or broad CI cleanup change. This gateflow plan and its authorized fix record are the only documentation exceptions. No persistence/verifier adapter or fake bean is added to smoke startup.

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

These are future implementation commands, **not implementation or runtime results claimed by this planning task**. The plan-fix task may syntax-check and exercise the guards without editing CI or launching the application. Store transient extraction/logs outside tracked paths. From the actual implementation repository root, discover its own gitdir, not another worktree's path. Try ordinary `git rev-parse --git-dir` first; if unavailable, read the current `.git` directory or `gitdir:` file. Resolve relative paths against this root. Translate a Windows drive path only when using a non-Windows host that needs it; use `wslpath` when available, otherwise require the corresponding `/mnt/<drive>/...` directory to exist. Stop on unresolved paths. No `.git`, gitdir, common-dir, index or other metadata edit is permitted; environment overrides are process-local:

```bash
set -euo pipefail
unset GIT_DIR GIT_WORK_TREE GIT_COMMON_DIR GIT_INDEX_FILE
export GIT_OPTIONAL_LOCKS=0
GIT_DIR=$(python3 - <<'PY'
from pathlib import Path
import os
import re
import shutil
import subprocess

root = Path.cwd()
probe = subprocess.run(["git", "rev-parse", "--git-dir"], capture_output=True, text=True)
if probe.returncode == 0:
    raw = probe.stdout.strip()
else:
    marker = root / ".git"
    if marker.is_dir():
        raw = str(marker)
    else:
        entry = marker.read_text().strip()
        assert entry.startswith("gitdir: "), "Unrecognized current .git file; stop"
        raw = entry[len("gitdir: "):]
if os.name != "nt" and re.match(r"^[A-Za-z]:[/\\]", raw):
    if shutil.which("wslpath"):
        raw = subprocess.check_output(["wslpath", "-u", raw], text=True).strip()
    else:
        raw = "/mnt/" + raw[0].lower() + "/" + raw[3:].replace("\\", "/")
gitdir = Path(raw)
if not gitdir.is_absolute():
    gitdir = root / gitdir
assert gitdir.is_dir(), "Current worktree gitdir unavailable; stop without metadata edits"
print(gitdir.resolve())
PY
)
export GIT_DIR
export GIT_WORK_TREE="$PWD"
git rev-parse --absolute-git-dir
git status --short
git rev-parse HEAD
git diff --check
```

### A. Prove exact assertion-only scope

**Pre-edit precondition, before applying any of the three changes:** capture the actual HEAD, status and working workflow bytes outside the repository. The default authorized base is plan-review checkpoint `66bec38a6fbc03c6e01095f15d684e1394b9af0d`, distinct from merged product base `aa293d68d84cc45a78fb8fd4abe7db7e31a89c49`. If the Controller separately freezes a later implementation base, explicitly record that authorization and export its full SHA as `PA47_APPROVED_IMPLEMENTATION_BASE` before continuing. Require that actual HEAD equals the authorized base, descends from the checkpoint, and has the identical workflow blob. Do not silently adopt HEAD or use the merged base instead.

Git blobs may be LF while checkout bytes are CRLF. Record both identities and compare the working file byte-for-byte to `git cat-file --filters <actual-base>:<path>`, the base as materialized by the current checkout rules. This is explicit checkout conversion, not permission to normalize or rewrite the working file. Any other difference, including an unexplained checkout conversion mismatch, is a blocker. Capture the unmodified working bytes first; after this assertion passes, they are the byte-preservation reference for the edit.

```bash
PA47_VALIDATION_DIR=$(mktemp -d "${TMPDIR:-/tmp}/pa47-implementation.XXXXXX")
export PA47_VALIDATION_DIR
python3 - <<'PY'
from pathlib import Path
import hashlib
import os
import subprocess

checkpoint = "66bec38a6fbc03c6e01095f15d684e1394b9af0d"
workflow = ".github/workflows/ci.yml"
evidence = Path(os.environ["PA47_VALIDATION_DIR"])
base = subprocess.check_output(["git", "rev-parse", "--verify", "HEAD^{commit}"], text=True).strip()
before = Path(workflow).read_bytes()
(evidence / "workflow-before.bin").write_bytes(before)
(evidence / "implementation-base.txt").write_text(base + "\n")
(evidence / "status-before.txt").write_bytes(subprocess.check_output(["git", "status", "--short"]))
approved = os.environ.get("PA47_APPROVED_IMPLEMENTATION_BASE", checkpoint)
assert base == approved, "HEAD is not the explicitly authorized implementation base; stop"
subprocess.run(["git", "merge-base", "--is-ancestor", checkpoint, base], check=True)
blob = subprocess.check_output(["git", "show", f"{base}:{workflow}"])
assert blob == subprocess.check_output(["git", "show", f"{checkpoint}:{workflow}"]), "Workflow base drift; stop"
checkout = subprocess.check_output(["git", "cat-file", "--filters", f"{base}:{workflow}"])
(evidence / "workflow-base-blob.bin").write_bytes(blob)
(evidence / "workflow-base-checkout.bin").write_bytes(checkout)
assert before == checkout, "Working workflow differs from actual implementation base; stop before editing"
for label, data in (("base blob", blob), ("base checkout", checkout), ("pre-edit working", before)):
    print(label, len(data), hashlib.sha256(data).hexdigest())
print("PASS: pre-edit workflow equals actual implementation base", base, "evidence:", evidence)
PY
```

Only after the precondition succeeds, apply the three authorized audit tuple changes. Then run the following from the same root and environment, using the captured actual base and raw pre-edit bytes, not a newly selected reference:

```bash
python3 - <<'PY'
from pathlib import Path
import os
import subprocess

evidence = Path(os.environ["PA47_VALIDATION_DIR"])
base = (evidence / "implementation-base.txt").read_text().strip()
assert subprocess.check_output(["git", "rev-parse", "HEAD"], text=True).strip() == base, "HEAD changed; stop"
before = (evidence / "workflow-before.bin").read_bytes()
assert before == (evidence / "workflow-base-checkout.bin").read_bytes()
after = Path(".github/workflows/ci.yml").read_bytes()
anchor = b'                      path = "/api/v1/operations/audit"'
assert before.count(anchor) == 1
start = before.index(anchor)
end = before.index(b'                      for method in ("POST", "PUT", "PATCH", "DELETE", "HEAD", "OPTIONS"):', start)
old = b'401, "UNAUTHENTICATED", "Authentication required"'
new = b'503, "SERVICE_UNAVAILABLE", "Service unavailable"'
audit = before[start:end]
assert audit.count(old) == 3 and audit.count(new) == 1
assert after == before[:start] + audit.replace(old, new) + before[end:]
print("PASS: exactly three audit-only tuple substitutions; all other workflow bytes unchanged")
PY
git diff "$(cat "$PA47_VALIDATION_DIR/implementation-base.txt")" -- .github/workflows/ci.yml
git diff --check
```

Also inspect the complete workflow diff and raw newline counts; the whole-file byte assertion rejects CRLF/LF churn as well as any change outside the three tuples. Compare pre-edit and post-edit status/diffs, preserving any pre-existing Control/review/private changes. Confirm all protected Java/test/migration/OpenAPI/docs/POM/README/security-contract paths unchanged and the test inventory still untouched. No source/test inventory recalculation or XML pass is inferred from stale reports.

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

Plan fixing stops after writing and checking only this cumulative plan and `docs/gateflow/pa47-jar-smoke-contract-alignment-plan-fix-1.md`, for fresh independent plan re-review under separate Controller dispatch. No implementation, commit, push, PR creation/update, merge, approval, mark-ready action, reviewer request, external comment or entry into re-review is authorized or performed.
