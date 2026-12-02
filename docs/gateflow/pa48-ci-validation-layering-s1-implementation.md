# PA48-S1 implementation — fresh retry 2

- Task: `pa48-ci-validation-layering-s1-implementation-gpt-20261202-02`.
- Runtime/provider: Codex Runner / `gpt` / `gpt-6.1-sol` / high, as dispatched.
- Date: 2026-12-02; work unit/gate: `PA48-ci-validation-layering` / implementation / `PA48-S1`.
- Starting HEAD: `5456017489397b31caae737a8fc858a8be4997ca`.
- Result: **S1 implemented; required local fast validation passed; full hosted validation pending**.
  Controller evidence supersedes the restricted-runner failures retained below
  as historical environment diagnostics, not current local blockers. This is
  not slice acceptance, hosted-green evidence, PR readiness or closeout.
- Evidence sync: `pa48-ci-validation-layering-s1-evidence-sync-gpt-20261202-01`,
  2026-12-02; implemented checkpoint
  `49a5982c922e612e8da331877912282501a0e08c`.
- Next gate: Controller intake of the synchronized evidence, followed by
  independently dispatched code review when appropriate; this sync stops
  before code review.
  No S2, PR creation or final closeout is performed.

## 1. Binding inputs and exact changes

Read the PA48 goal, accepted plan/re-review adjudication, S1 implementation and
blocker/retry records in Control; the accepted cumulative plan and fix-1; both
final plan re-reviews (`20261202-145316`, `20261202-145724`); the historical S1
blocker; current workflow, POM and architecture §§14.1/14.2. Inspected the
complete workflow, parsed all three embedded Python bodies (3,147/176/449
lines), and scanned current Java test sources using the accepted convention.

The original S1 implementation changed/created exactly these five repository
paths at the implemented checkpoint (not the write scope of this evidence sync):

1. `.github/workflows/ci.yml` — three-job S1 graph, triggers, exact event-SHA
   checkouts without persisted credentials, independent fast Java and full-only
   concurrency. Existing full and contract commands remain intact.
2. `.github/scripts/ci_validation.py` — standard-library-only `unit-reports`;
   source-derived frozen inventory and same-job XML freshness/identity checks.
3. `.github/scripts/test_ci_validation.py` — offline positive/negative fixtures
   and S1 graph/order/lock contracts.
4. `docs/operations/ci-validation-layering.md` — S1 operational contract only.
5. `docs/gateflow/pa48-ci-validation-layering-s1-implementation.md` — this record.

This evidence sync changes only this implementation artifact. No product,
workflow, helper, helper-test, operational docs, Control or review files changed
in this sync; all code, scope, fingerprints and design contracts are preserved.

No classifier, evidence job, attest/resolve/reuse logic, GitHub API lookup,
artifact upload/download, report/JAR handoff or dormant skip mode is present.
No Java, tests under backend, POM, contract, migration, README, architecture,
plan, Control, existing review or blocker file changed. No private `.codex`,
`.pa8-*` or private configuration was opened/copied. No pre-existing generated
target was opened/copied: `backend/target` was absent before Maven. Only the
newly executed run's Surefire XML was subsequently consumed by the required
report helper; no full-generated outputs were inspected or reused.

## 2. Events, graph and cancellation

| Event | Fast Java | Fast contracts | Full runtime |
| --- | --- | --- | --- |
| Manual `workflow_dispatch`, no inputs | Independent | Independent | Unconditional |
| `push`, branches `[main]`, no paths | Independent | Independent | Unconditional |
| PR `opened`, `reopened`, `synchronize`, `ready_for_review`, `converted_to_draft`, any base, no paths | Independent | Independent | Unconditional |

Exactly three job IDs: `fast-java` (25 min), `fast-contracts` (25 min),
`full-runtime` (90 min), all `ubuntu-latest`. No job `needs`, `if`, matrix or
`continue-on-error`; no workflow concurrency. Thus fast failure does not
suppress full, and full success does not override either fast result. There is
no completion-order promise or shared fast/full lock. Permissions remain
`contents: read`. Every checkout explicitly uses `${{ github.sha }}` and
`persist-credentials: false`; existing action versions remain v4.

Only full has job concurrency:

```yaml
concurrency:
  group: ci-full-${{ github.workflow }}-${{ github.event.pull_request.number || github.ref }}
  cancel-in-progress: true
```

The PR/ref group does not vary with SHA or event, bounding competing full
candidates without locking fast work. Hosted cancellation is not instantaneous
or FIFO; cancelled/pending/incomplete full work is never acceptance evidence.
Controller must reconcile final-candidate full completion and authorize a
rerun/dispatch if necessary. No reuse behavior exists in S1.

## 3. Preservation fingerprints

SHA256 is computed on each exact YAML-decoded UTF-8 `run` string. Plain scalar
commands are hashed without adding a trailing newline. Both before and after
were computed independently; every equality assertion exited 0 and matches the
accepted plan's absolute value.

| Full step | Before SHA256 | After SHA256 |
| --- | --- | --- |
| assert toolchains and jdk pin | `8143727d8befaa8dcb401919b35d07ea41eeeab1f20b2b07b734e8b4b05f2444` | `8143727d8befaa8dcb401919b35d07ea41eeeab1f20b2b07b734e8b4b05f2444` |
| require docker daemon | `4c32d9892772d9b9ea466ddf678b974fceb79404511fad4fdfe177a3dec663e3` | `4c32d9892772d9b9ea466ddf678b974fceb79404511fad4fdfe177a3dec663e3` |
| build, module checks, container smoke | `73c31634e01787727e3abbb00c3d7568e4052da5c68ceb5aec3e9b4d6221d54b` | `73c31634e01787727e3abbb00c3d7568e4052da5c68ceb5aec3e9b4d6221d54b` |
| assert container smoke actually ran | `e7b3da5a9a42fb2d4823a757db6d59aacec4db11438d698895f4c78ab058943d` | `e7b3da5a9a42fb2d4823a757db6d59aacec4db11438d698895f4c78ab058943d` |
| default and opt-in web jar smokes | `ee2581d6e72fd7fd2f49bb438b05ecf2b796a26e0f58f163dc502da046d5a9d0` | `ee2581d6e72fd7fd2f49bb438b05ecf2b796a26e0f58f163dc502da046d5a9d0` |
| production jar dependency firewall | `dc398411eae4b6c6eb279b86020fa36bdf54b10e19f404c6627b5bfd71c6f945` | `dc398411eae4b6c6eb279b86020fa36bdf54b10e19f404c6627b5bfd71c6f945` |

The raw CRLF region from full's first named toolchain step through the end of
its firewall is also byte-identical. Parsed full/contract step structures equal
their original counterparts, except the explicitly required checkout `with`
fields. All existing contract bodies, pins and working directories are equal.
Full still solely owns `docker info`, `./mvnw -B -ntp -Pcontainer-smoke verify`,
the complete inline inventories/security checks, executable JAR, both JAR
smokes and firewall. No inventory, no-leak, HikariPool, migration or dependency
assertion was edited. Full was **not run locally**; later hosted full remains
mandatory for the actual candidate.

Raw workflow before: 282,307 bytes, 3,919 CRLF lines, SHA256
`b818216aa1659c25f67646a186d86584429b4531e38a775c0a0a7ac588446d8e`.
Raw workflow after: 283,513 bytes, 3,943 CRLF lines, SHA256
`4085de66f51a4407a196ca623d22aa687f043966e2de420f74fbb4880ae76f1a`.

## 4. Static and helper validations actually executed

Temporary baseline/validation drivers and complete command logs are under
`/tmp/pa48-s1`, not repository inputs. Read-only Git used explicit
`GIT_DIR=/mnt/d/codex-call/.git/worktrees/codex-call29` and current
`GIT_WORK_TREE`, avoiding the existing Windows-path gitdir pointer; no pointer,
config, index or branch repair was made.

| Validation | Command/method | Exit/result |
| --- | --- | --- |
| YAML/graph/fingerprints | `python3 /tmp/pa48-s1/validate-workflow.py`, PyYAML `BaseLoader` preserving literal `on` | 0; exact events, three jobs, timeouts, read-only permissions, event checkouts, no fast dependencies/locks, sole full concurrency, unconditional full, original bodies/pins/cwd, raw full-region equality, embedded Python syntax and fast command order |
| Helper fixtures | `python3 -B -m unittest discover -s .github/scripts -p 'test_ci_validation.py'` | 0; final 40 tests, `Ran 40 tests in 0.110s`, `OK`; earlier 37-test version also ran before Maven |
| Source inventory | Standard-library source scan and helper `source_inventory` | 0; exactly 145 unit classes / 1,304 methods; 54 IT classes / 826 methods; POM includes exactly those 54 IT filenames |
| Protected bytes/scope | `python3 /tmp/pa48-s1/scope-check.py`; `git diff --check` | 0; 2,761 protected tracked files byte-identical; only workflow changed among 2,762 baselined tracked files; four allowed new paths |

All helper fixtures block socket connection and DNS entry points with mocks;
no network is needed. Positive coverage includes accepted public/package-private
`@Test` methods, exact green XML, helpers with `@TestConfiguration` and IT
exclusion. Negative coverage includes frozen count drift, duplicate source
methods, package/class/path mismatch, unsupported signatures/annotations,
conditional/dynamic/disabled/nested tests, missing/extra/renamed/duplicate XML,
wrong suite/root/class, nested suites/cases, missing/duplicate/renamed/wrong-class
testcases, non-green testcase children, absent/invalid/nonzero aggregate fields,
malformed XML, stale/future reports, symlinks (report and report directory),
nested extra XML, missing/invalid/future start marker and CLI failures.

Graph tests assert independent native job outcomes, no failure-suppressing
dependencies/conditions, and the single SHA-independent full PR/ref lock for
burst candidates without fast locks. These establish configuration contracts,
not a simulation or proof of hosted runner capacity/cancellation timing.

### Actual actionlint execution

Verified prerequisite binary was used in place, not copied into the repo:

```text
$ /mnt/c/Temp/actionlint-1.7.12/actionlint -version
1.7.12
installed by downloading from release page
built with go1.26.1 compiler for linux/amd64
exit: 0

$ /mnt/c/Temp/actionlint-1.7.12/actionlint .github/workflows/ci.yml
stdout: empty
stderr: empty
exit: 0
```

The above lint ran on the actual amended workflow, not a skeleton. The supplied
source-asset checksum is
`8aca8db96f1b94770f1b0d72b6dddcb1ebb8123cb3712530b08cc387b349a3d8`;
Controller's verified provenance is recorded in Control, not re-fetched here.

## 5. Authoritative fast Java execution — passed

Controller ran the public commands in direct WSL using `/opt/jdk21`, Java
`21.0.13`, Maven wrapper `3.9.9` and Node `v22.23.4`. From `backend`,
`./mvnw -B -ntp clean` exited **0**, followed by the exact
`./mvnw -B -ntp test`, exit **0** in **06:16**: **1,304 tests, zero
failures/errors/skips**. This clean-equivalent run, not a stale target, supplies
the required local fast Java evidence. From the repository root:

```sh
CI_UNIT_STARTED_NS=$(cat /tmp/pa48-controller-unit-started-ns) python3 -B .github/scripts/ci_validation.py unit-reports
```

The report helper exited **0** with
`145 classes / 1304 methods; failures=0 errors=0 skipped=0`.
The recorded current-run marker was used; report assertions were not relaxed.
Durable logs and hashes are recorded in §6's Controller evidence section.
The required local fast Java validation passed; this does not execute or
replace hosted full runtime, Testcontainers, JAR smokes or firewall checks.

### Historical restricted-runner environment diagnostic — superseded

The following original execution record is retained as history. Its failures
were real in the restricted agent runner, but are superseded by the Controller
run above and are not current local validation blockers.

Local Linux environment: `JAVA_HOME=/opt/jdk21`, Java on `PATH` before the
unusable Windows launcher; Temurin `21.0.13+9-LTS`, Maven wrapper `3.9.9`, Node
`v22.23.4`. Exact existing toolchain assertion body ran from backend and exited
0: repository Java pin, release semantic version/vendor, Maven version, Maven
Java version and `java -version` all matched. No pin or build flags changed.

After focused helper tests, `test ! -e backend/target` passed. Recorded
`CI_UNIT_STARTED_NS=$(date +%s%N)` immediately before this exact command:

```sh
(cd backend && ./mvnw -B -ntp test)
python3 -B .github/scripts/ci_validation.py unit-reports
```

- Maven exit **1**, 5m22s, finished `2026-12-02T15:20:58+08:00`.
- Maven ran 145 test classes; aggregate output:
  `Tests run: 1304, Failures: 6, Errors: 704, Skipped: 0`, `BUILD FAILURE`.
- Environment diagnostics include Mockito/Byte Buddy failing to self-attach
  (`Could not self-attach to current VM using external process`) and embedded
  Tomcat receiving `java.net.SocketException: Operation not permitted`.
  All six assertion-failure excerpts involve the unavailable Mockito mock
  maker rather than a successfully initialized mock. This does not establish
  that no other underlying test issue exists behind the environment failures.
- Independent loopback diagnostic raised
  `PermissionError(1, 'Operation not permitted')` on `socket.bind`.
- The helper was explicitly executed after the failed Maven invocation for
  diagnostic proof; exit **1**, exact output:
  `unit-reports: non-green/incorrect errors: com.onecall.archtests.CustomerBusinessNumbersWebTests`.
  In the hosted workflow normal fail-fast step behavior prevents a failed
  Maven run from appearing as successful report validation.
- Thus that restricted run **did not demonstrate 145/1,304 with zero
  failures/errors/skips**; the Controller run above subsequently did.
  No skip flag, mock-maker substitution, agent/security workaround, POM/source
  modification or relaxed report acceptance was used. No packaging, Docker,
  Failsafe or hour-long full verify was invoked by the fast command.

## 6. Authoritative fast-contract execution — passed

Controller executed every fast-contract step from the actual workflow, with
its complete unchanged arguments and working directory, in original order in
the clean LF-only checkpoint worktree `/tmp/pa48-s1-lf-parent.LqJaBp/repo`,
commit `49a5982c922e612e8da331877912282501a0e08c`. The A0 input has **0 CR
bytes / 5,123 LF**. All eight steps exited **0**:

| Order / workflow command | Working directory | Controller exit/result |
| --- | --- | --- |
| `node --version \| grep -Fx v22.23.4` | root | 0; exact Node version |
| `npm ci` | `api/openapi` | 0 |
| `npm run check:s3` (A1 s3) | `api/openapi` | 0 |
| `node protocol/ivr/validate.mjs --stage s3` with all workflow arguments (A2) | root | 0; `a0_status_drift=0/registry_drift=0/column_drift=0`, PASS |
| `node security/validate.mjs --stage s3` with all workflow arguments (A3) | root | 0 |
| `node deployment/capacity/validate.mjs --stage s2` with all workflow arguments (A4) | root | 0 |
| `node acceptance/validate.mjs --stage s1` with all workflow arguments (A5) | root | 0; `deterministic=true/failed=0`, negative counts as expected, `runtime_evidence=NOT_RUN` |
| `node acceptance/validate.mjs --stage s2` with all workflow arguments including `--check-doc-links` (A5) | root | 0; `deterministic=true/failed=0`, negative counts as expected, `runtime_evidence=NOT_RUN` |

Required local fast-contract validation passed without parser/input changes or
determinism bypass. Neither A5 result claims production acceptance. These are
local Controller results, not hosted-green evidence.

### Controller evidence — authoritative validation and durable records

The supplied Controller evidence is incorporated here; this artifact-only sync
does not rerun Maven/contracts or launch hosted validation.

| Check / exact command | Controller exit/result |
| --- | --- |
| `/mnt/c/Temp/actionlint-1.7.12/actionlint -version` | 0; `1.7.12`, linux/amd64, Go `1.26.1` |
| `/mnt/c/Temp/actionlint-1.7.12/actionlint .github/workflows/ci.yml` | 0; actual amended workflow, empty output |
| `python3 -B -m unittest discover -s .github/scripts -p test_ci_validation.py` | 0; 40 tests, 0.107s, `OK` |
| `./mvnw -B -ntp clean`, then `./mvnw -B -ntp test` in `backend` | 0 / 0; 06:16 test run, 1,304 tests, zero failures/errors/skips |
| `CI_UNIT_STARTED_NS=$(cat /tmp/pa48-controller-unit-started-ns) python3 -B .github/scripts/ci_validation.py unit-reports` | 0; 145 classes / 1,304 methods, zero failures/errors/skips |
| All eight actual workflow fast-contract steps above, in order | Each 0; clean LF-only checkpoint worktree |

| Durable Controller record | Bytes | SHA256 |
| --- | --- | --- |
| `/tmp/pa48-controller-maven-clean.log` | 793 | `2681cad15568a1899c065cd7a17ebe45fced0abd04e5b3b173adc1ba082107ff` |
| `/tmp/pa48-controller-maven-test.log` | 462,159 | `a9b2523f01650ec39507720b03a4473a6c3ceb0dfea8a814f135a8feb8d69f5a` |
| `/tmp/pa48-s1/contracts-results.json` | 3,197 | `7b4b9fd9f2258fa2c8c031c5746e06bbe54c6eea0728c60e5d729607f871da79` |

### Historical restricted-runner environment diagnostic — superseded

The following original contract failures are historical, not current blockers.
The Controller results above supersede them. The durable result JSON path now
identifies the Controller's successful LF-worktree run and hash, not the
original failing diagnostic run described below.

`python3 /tmp/pa48-s1/run-contracts.py` read the actual amended workflow with
`BaseLoader` and executed each decoded command using
`bash -e -o pipefail -c`, with its original working directory. It stopped on
A2 exit 1 as CI would. A second diagnostic driver executed the remaining
unchanged commands in order, without replacing their execution by a scan or
claiming the normal fail-fast job would continue.

| Execution order / exact workflow command | Working directory | Exit/result |
| --- | --- | --- |
| `node --version \| grep -Fx v22.23.4` | root | 0 |
| `npm ci` | `api/openapi` | 0; 265 packages installed; existing dependency deprecation warnings |
| `npm run check:s3` (A1) | `api/openapi` | 0; lint/bundle/generate/typecheck/doc-map/media-gateway; 49 operations, counts 18/21/6/3/1, zero doc/source drift |
| A2 `node protocol/ivr/validate.mjs --stage s3` with every original model/fixtures/spec/A1/A0 argument | root | **1**; 25/25 fixtures but A0 status drift 8, registry drift 6, column drift 40 |
| A3 `node security/validate.mjs --stage s3` with every original argument | root | 0; `PASS security-validation (s3)` |
| A4 `node deployment/capacity/validate.mjs --stage s2` with original template/fixtures | root | 0; 113/113 fixtures, 471 nonfinite probes, production/procurement/cloud readiness remain false |
| A5 `node acceptance/validate.mjs --stage s1` with every original argument | root | **1**; `FAIL acceptance-validation (determinism)`, `ISSUE A5_DETERMINISM_FAILURE determinism.probe two-probe` |
| A5 `node acceptance/validate.mjs --stage s2` including original `--check-doc-links` | root | **1**; same determinism failure |

Every multiline argument/body is unchanged and is available verbatim in
`fast-contracts` and `/tmp/pa48-s1/contracts-results.json`; no alternative
validation arguments or bypass flags were used. A1's generated bundle stayed
local. `contracts.log`, `contracts-remaining.log` and per-step logs retain output.

A2 diagnosis: unchanged A0 has 5,123 CRLF lines in this checkout; its HEAD Git
blob has 5,123 LF-only lines and equals the checkout after CRLF normalization.
Unchanged `parseA0Columns`/`parseA0Checks` split at `\n` then use end-anchored
regexes on untrimmed lines, so the remaining `\r` prevents matching headings
and CHECK entries. No protected file was normalized or parser changed. Hosted
Linux checkout behavior must be verified, not assumed green from this diagnosis.

A5 diagnosis: a separate minimal Node `spawnSync` probe returned error
`EPERM`, `spawnSync /opt/node-v22.23.4-linux-x64/bin/node EPERM`; A5's two-probe
gate rejects any child error. No determinism bypass or process-policy workaround
was used. Controller must obtain real execution evidence in a suitable authorized
environment; static scans are not a substitute. The Controller has now obtained
that actual passing unchanged-command evidence as recorded above; hosted
validation remains pending.

## 7. Serialization, scope and documentation decision

The implementation scope and serialization evidence below describe the original
S1 checkpoint. This sync changes only this artifact, not those five paths again.

Before/after workflow is strict UTF-8 and CRLF-only; unchanged full raw bytes
were directly compared. Local patch tooling initially serialized newly edited
lines with LF while leaving existing CRLF untouched; only those LF separators
were restored to CRLF, with no protected-body byte changes or whole-file diff.
Final tracked workflow diff is **50 insertions / 26 deletions**, not 3,919-line
newline churn. New helper/test/docs/artifact use UTF-8 with final newline and
no trailing whitespace. `git diff --check` exited 0. Git emits existing
LF-to-CRLF advisory warnings for protected plan/review files; raw-byte hashes
prove those files unchanged.

Baseline captured 2,762 tracked file SHA256 values, excluding prohibited private
or generated paths. All 2,761 non-workflow tracked files match. Current Control
before/after SHA256 is
`810b3244ab71cc1f62e98ed3c3c8ab679a2ed0a0c7f61ac71f04f15039e7010f`.
Tracked diff and scoped non-private untracked enumeration contain only the
five allowed paths. Generated Maven/npm/contract outputs are ignored build
products, not repository source changes, and are not uploaded/transferred.

Documentation decision: create only the bounded operational document describing
S1's unconditional-full intermediate, commands, freshness, result interpretation,
cancellation recovery and later Gateflow proof. Do not edit architecture,
README, plans, Control, reviews or the historical blocker. G3 evidence-only
reuse remains explicitly undelivered until independently authorized S2.

## 8. Residuals, owners and stop boundary

| Residual / blocker | Owner / required destination |
| --- | --- |
| Historical Maven restricted JVM attachment/loopback failures — superseded, not a current local blocker | Controller / CI implementer: clean + exact test + helper passed with 145/1,304 and zero failures/errors/skips; retain diagnostic, never weaken source/report assertions |
| Historical A2 CRLF-sensitive parsing of unchanged protected A0 input — superseded for required local validation | Controller / contract owner: actual unchanged command passed in clean LF-only checkpoint worktree with all three drift counts zero; retain checkout diagnostic; any protected-input/parser fix still needs separately authorized scope |
| Historical A5 Node child-spawn EPERM failures — superseded, not a current local blocker | Controller / CI implementer: both unchanged stages passed with determinism and expected negative counts; no bypass; runtime evidence remains NOT_RUN |
| Hosted fast visibility, shared capacity and full cancellation/order unproven locally | Controller: later PR gate, independently observable fast results without finish-order guarantee and final-candidate reconciliation |
| Hosted fast/full and complete 145/1,304 + 54/826 full-runtime inventories, Testcontainers, JAR smokes and firewall not executed in this implementation gate | Controller: mandatory later exact-candidate hosted fast results and complete `full-runtime` success, including 54/826 runtime, both JAR smokes and firewall; local fast green and historical PA47 green are not this workflow's hosted evidence |
| Timestamp guard depends on same-runner clock/filesystem; not artifact provenance | CI owner: fresh target plus current-run marker, reject ambiguity; no reuse or cross-job report transfer |
| No existing branch protection/ruleset, shared hosted environment freshness | Repository owner / Controller: existing administration boundary and final-candidate Gateflow proof, not changed by this slice |
| S2 classifier/provenance/evidence reuse not implemented; G3 documentation-only reuse undelivered | Controller / CI implementer: separate independently authorized S2 gate; no automatic S2, PR or final closeout |

No commit, push, branch creation, PR creation/update, merge, approval, ready
action, reviewer request, external comment, GitHub API mutation or other remote
mutation occurred. No full suite was run locally. Stop at this implementation
artifact and validations, before code review; Controller intake owns residual
disposition and the next independent code-review dispatch, not automatic
S2/PR/final closeout. No hosted run occurred and no hosted-green claim is made.
