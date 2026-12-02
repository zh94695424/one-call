# PA47 — JAR-smoke contract alignment implementation

## 1. Authority, outcome and exact writes

- Task: `pa47-jar-smoke-contract-alignment-implementation-gpt-20261202-01`; GPT/high implementation author; December 2, 2026 (Asia/Shanghai).
- Evidence sync: `pa47-implementation-evidence-sync-gpt-20261202-01`, December 2, 2026 (Asia/Shanghai); only this artifact is updated with the authoritative Controller native-runtime result. The existing CI text change and all other paths remain unchanged by this sync.
- Binding inputs read: accepted cumulative PA47 plan and plan-fix-1, active PA47 Control, original plan reviews `plan-review-20261202-092100.md` / `plan-review-20261202-092101.md`, final plan re-reviews `plan-review-20261202-094100.md` / `plan-review-20261202-094101.md`, and the complete checked-in default/web JAR-smoke block.
- Explicitly exported `PA47_APPROVED_IMPLEMENTATION_BASE=d888af91924d0af69b1937d9df9890d4ae4acc34`, as authorized by this dispatch. Actual HEAD equals that base, descends from plan-review checkpoint `66bec38a6fbc03c6e01095f15d684e1394b9af0d`, and has the identical workflow blob. The merged product base `aa293d68d84cc45a78fb8fd4abe7db7e31a89c49` was not substituted.
- Outcome: exactly three audit expectation substitutions implemented; raw-byte scope/static checks and fresh executable-JAR packaging pass. Controller validation of the same complete extracted smoke and fresh JAR exits **0** on Windows native, with both error paths and all assertions passing. **Implementation code and CI delta are accepted by Controller validation; the next gate is independent code review of the same candidate.** No production-readiness or hosted-CI-green claim is made.

Exact original implementation-authored repository paths (unchanged scope):

1. `.github/workflows/ci.yml`: only the three audit authentication-rejection rows at lines 3318, 3319 and 3321 change from `401 / UNAUTHENTICATED / Authentication required` to `503 / SERVICE_UNAVAILABLE / Service unavailable`.
2. `docs/gateflow/pa47-jar-smoke-contract-alignment-implementation.md`: this new evidence/handoff artifact.

No Java, tests, migrations, OpenAPI, POM, README, product/security documentation, Control, reviews, plans or `.codex` changes. Maven-generated outputs/logs are confined to ignored `backend/target`; transient validation evidence is outside the repository. No long PostgreSQL suite, scoped Java test rerun, commit, push, branch creation, PR/issue operation, review/approval, mark-ready action, reviewer request or external comment was performed.

## 2. Portable discovery and pre-edit proof

Ordinary `git rev-parse --git-dir` failed because the current `.git` file points to `D:/codex-call/.git/worktrees/codex-call16`. The accepted plan's discovery recipe read that current pointer, translated the mounted drive and verified the directory. Process-local overrides were then set:

```bash
export GIT_DIR=/mnt/d/codex-call/.git/worktrees/codex-call16
export GIT_WORK_TREE=/mnt/c/Users/Administrator/.codex/worktrees/pa47-jar-smoke-contract-alignment/codex-call
export GIT_OPTIONAL_LOCKS=0
export PA47_APPROVED_IMPLEMENTATION_BASE=d888af91924d0af69b1937d9df9890d4ae4acc34
```

No Git metadata was edited. Initial status was only `?? .codex`; that pre-existing zero-byte file remains untouched. Before editing, captured raw workflow bytes, HEAD, status and a SHA256 manifest of all 2,745 existing repository files under `/tmp/pa47-implementation.PUIvVH`.

| Identity | Bytes | SHA256 |
| --- | ---: | --- |
| Approved-base workflow Git blob | 278,388 | `4bd9d7bc81b4710aab985f1e5386df48ebee1805c862539e63e849162e3e04c6` |
| Approved-base workflow materialized by `git cat-file --filters` | 282,307 | `cdcf0c98ab746997544b66cacc4e319bf6439652dec1c0bb078968efa83f6b34` |
| Captured raw pre-edit working workflow | 282,307 | `cdcf0c98ab746997544b66cacc4e319bf6439652dec1c0bb078968efa83f6b34` |
| Final raw working workflow | 282,307 | `b818216aa1659c25f67646a186d86584429b4531e38a775c0a0a7ac588446d8e` |

The accepted pre-edit guard passed: actual HEAD equals the explicitly approved base; checkpoint ancestry passes; checkpoint/base workflow blobs are identical; working bytes equal the base materialized under current checkout rules. The LF blob is not confused with the CRLF working file.

## 3. Exact delta and retained assertions

Applied the three substitutions with `apply_patch`. Its output normalized five hunk line endings; the immediate raw-byte guard rejected that intermediate serialization. Restored those existing CRLF endings only after checking that the normalized whole file equaled the exact authorized delta. The accepted raw-byte guard then passed, and passed again after build/smoke. This was tooling serialization correction, not an accepted newline change.

The final whole-file proof uses the captured, unmodified pre-edit bytes and unchanged HEAD: a unique exact-audit anchor; a slice ending before the method loop; exactly three old tuples and one pre-existing 503 tuple in that original slice; and byte equality of the final file to the original prefix plus only those three substitutions plus the original suffix. Before and after both contain **3,919 CRLF pairs, 3,919 LF bytes and 3,919 CR bytes**, with identical length. No newline churn remains. Complete workflow diff/numstat is exactly one hunk, **3 insertions / 3 deletions**; `git diff --check` passes.

Raw SHA256 comparison confirms all **2,744 other pre-existing files** unchanged, including `.git`, `.codex`, Control, both pairs of reviews, accepted plans and every protected product/test/contract path. The test inventory, full verify/skip policy and dependency-firewall/migration steps are untouched. The only new non-build repository file is this artifact.

The complete smoke block remains unchanged except those tuples. Static execution of the extracted audit probe-construction slice confirms exactly:

- Three changed canonical GET rows (`{}`, `Authorization: bad`, and HTML/untrusted trace headers) require strict sanitized 503.
- Existing `Bearer smoke-opaque` canonical GET remains strict 503, a distinct verifier-unavailability path.
- Six wrong methods (`POST`, `PUT`, `PATCH`, `DELETE`, `HEAD`, `OPTIONS`) and eight existing GET aliases remain strict `404 / NOT_FOUND / Not found`. No audit TRACE behavior is added.
- 18 audit probes per error path, 36 overall. These counts were established statically; Controller native runtime subsequently executed and passed all 36 (section 5).

Exact status, problem content type/five-key shape/type/title/status/code, cache/security headers, conditional Bearer challenge (absent for 503), no-cookie, canonical unique trace UUIDs, no-secret/no-leak regex and the HEAD branch remain byte-identical. Default boot, both error paths, all unrelated probes including trial-policy 401s and TRACE, HikariPool checks, timeouts and terminate/wait/kill cleanup remain intact. Missing denial-event persistence still fails closed; no adapter, fake bean, production behavior or test expectation was changed.

## 4. Fresh executable JAR

No prior `backend/target` existed, so there were no prior local reports to preserve. Used the repository-pinned JDK and Maven wrapper:

```bash
export JAVA_HOME=/opt/jdk21
export PATH="$JAVA_HOME/bin:$PATH"
java -version
(cd backend && ./mvnw -B -ntp -v)
(cd backend && ./mvnw -B -ntp -Dmaven.test.skip=true clean package)
```

- Versions: Temurin OpenJDK **21.0.13+9-LTS**, Maven wrapper **3.9.9** (`8e8579a9e76f7d015ee5ec7bfcdc97d260186937`), Linux amd64 / `6.18.33.2-microsoft-standard-wsl2`.
- Build invocation began `2026-12-02T10:00:15+08:00`; Maven finished `2026-12-02T10:01:00+08:00`, reported **43.043 s**, **BUILD SUCCESS**, exit **0**.
- Clean production compilation: **359 source files**, Java release 21; current resources copied, including 21 migration resources. Spring Boot `4.1.2:repackage` replaced the main artifact with the executable nested-dependency JAR.
- JAR: `backend/target/onecall-runtime-0.0.1-SNAPSHOT.jar`; **40,335,151 bytes**; filesystem mtime `2026-12-02 10:01:00.700228000 +0800`.
- JAR SHA256: `9bb9a1744b11f1b9d0878ac6c75fdded0d21456a21492878533e67c7b5f1df3a`.
- Existing compiler warnings: unknown JAXB `XmlAccessType.FIELD` and deprecated API use. They did not fail packaging and were not changed.
- `maven.test.skip=true` intentionally skipped local test resources/compilation/execution. No unit, integration, PostgreSQL, container-smoke or full verify pass is inferred; CI's existing full-suite command remains unchanged.

## 5. Complete extracted smoke: Controller native runtime passed

Used the accepted plan's exact extraction recipe: uniquely delimited the entire checked-in `default and opt-in web jar smokes` run block through the next `production jar dependency firewall` step; dedented it without changing assertions. Embedded Python compilation and `bash -n` pass. Extracted script: `/tmp/pa47-current-jar-smoke.sh`, **15,317 bytes**, SHA256 `ee2581d6e72fd7fd2f49bb438b05ecf2b796a26e0f58f163dc502da046d5a9d0`.

### Controller native-runtime evidence (current)

The authoritative Controller result confirms execution from `backend` using Windows native Git Bash, Python **3.12.3** and Temurin OpenJDK **21.0.12.1**. This runtime JDK is distinct from the **21.0.13+9** JDK used to build the JAR in section 4. The complete extracted smoke is the same script, SHA256 `ee2581d6e72fd7fd2f49bb438b05ecf2b796a26e0f58f163dc502da046d5a9d0`; the fresh JAR is the same **40,335,151-byte** artifact, SHA256 `9bb9a1744b11f1b9d0878ac6c75fdded0d21456a21492878533e67c7b5f1df3a`.

- Exit **0**; both `/error` and `/internal/pa34-error` completed.
- Each error path ran four canonical audit GETs, all **503 SERVICE_UNAVAILABLE**; six audit method probes and eight alias probes all returned **404**. All 18 audit probes per path, 36 overall, passed.
- Shared problem/header/trace/no-leak assertions and unrelated probes passed, without weakening the extracted smoke or introducing a DB/verifier adapter.
- Final message: `PA11 bounded default/web JAR smokes passed; no DB/verifier adapter; JVM cleaned up`.
- Durable Controller log: `C:\Temp\pa47-windows-native-jar-smoke-20261202.log`; **29,303 bytes**; SHA256 `b3b8318e2607bef24e16d6a2870ae73a35692012461a06e23913e27bbafb1976`.

This supplied Controller evidence supersedes the earlier WSL attempt as the current runtime outcome. It is not a new local rerun, a production-readiness assertion or evidence of hosted-CI success.

### Historical WSL diagnostic (not a current runtime blocker)

The earlier WSL attempt executed against the fresh JAR with the build JDK environment above:

```bash
set -o pipefail
(cd backend && bash /tmp/pa47-current-jar-smoke.sh) 2>&1 | tee /tmp/pa47-current-jar-smoke.log
```

Historical Bash/script exit **1** (captured from `PIPESTATUS[0]`, not the tee exit). Exact harness failure:

```text
Traceback (most recent call last):
  File "<stdin>", line 34, in <module>
AssertionError: web JVM exited before startup
```

Default non-web JAR boot **passed**: exit zero, `Started OneCallApplication`, no Tomcat/Netty/Jetty/Undertow/HikariPool in `boot.log`. The first `/error` web launch activated only `web`, scrubbed the existing DB/Spring environment prefixes, initialized Tomcat on port 0, then failed before startup and before any HTTP request. `web-boot.log` records:

```text
org.springframework.context.ApplicationContextException: Failed to start bean 'webServerStartStop'
Caused by: org.springframework.boot.web.server.WebServerException: Unable to start embedded Tomcat server
Caused by: java.lang.IllegalArgumentException: Connector [Connector["http-nio-auto-1"]] failed to start
Caused by: org.apache.catalina.LifecycleException: Protocol handler start failed
Caused by: java.net.SocketException: Operation not permitted
    at java.base/sun.nio.ch.Net.socket0(Native Method)
```

This was a WSL/sandbox socket-creation limitation, retained as historical diagnostic evidence, **not a current runtime blocker**. In that attempt only, **actual HTTP probes: zero**; neither the changed 503 outcomes nor any other HTTP/shared assertion ran. The unchanged fail-fast block did **not** reach `/internal/pa34-error`; no custom-error boot log was produced, and the required final success message was absent. The block's existing finally/wait cleanup completed; process inspection found no surviving smoke JAR JVM. No bypass, weakened assertion, alternate profile or fake adapter was attempted. The Controller native run above subsequently passed both paths and the final success assertion.

Evidence directory `/tmp/pa47-implementation.PUIvVH` retains raw workflow references, pre-edit file manifest/status/base, exact-delta and protected-path logs, tool versions, build log/exit/time, JAR identity, extraction/static-matrix logs, extracted script/hash, historical WSL smoke log/exit/times, default boot log and failing web boot log. Build outputs remain in ignored `backend/target`. This temporary local evidence preserves the original implementation/build/diagnostic record; the durable Controller log above records the successful native runtime result.

## 6. Retained residuals and next gate

| Classification | Disposition / owner |
| --- | --- |
| Fixed in this slice | Three stale audit credential-rejection expectations now strictly require sanitized 503; opaque-bearer 503 and all 404/shared checks remain unchanged. |
| Historical validation environment limitation | WSL socket creation was denied before the first web startup. **Not a current runtime blocker:** Controller's native run of the same complete extraction and fresh JAR passed with exit zero, all 18 audit probes under each error path, unrelated/shared assertions and the final success message. |
| Coverage limitation, accepted | Web-only smoke covers no-adapter failures, not successful persistence, append-failure injection, full credential matrices or production readiness. Existing PA46 web/service/PostgreSQL evidence retains its own scope; no fresh DB proof here. |
| Regression risk, bounded | Whole-file raw-byte equality, unchanged protected-file hashes and static matrix constrain replacement/newline/assertion drift. Controller's complete dual-path runtime confirmation passed; independent code review and later unchanged hosted CI are still required. No hosted-CI-green claim is made. |
| Inherited production residuals, out of scope | PA46 anonymous-denial write amplification/fairness/capacity, retention/Q13, observability and later hardening remain with existing Security/Operations/Backend owners. This CI text delta neither changes nor resolves them. |

Acceptance: **implementation code and CI delta are accepted by Controller validation** of the same candidate. Next gate: **independent code review of the same candidate**, under separate Controller dispatch. Stop here before code review; this evidence sync does not enter review, grant review approval, establish production readiness or claim hosted-CI success.
