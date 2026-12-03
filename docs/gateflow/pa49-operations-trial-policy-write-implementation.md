# PA49 Trial-Policy Write Implementation — Blocked Before Source Changes

## Custody And Status

- Task: `pa49-trial-policy-write-implementation-gpt-20261203-01`; date: 2026-12-03.
- Worktree: `/mnt/c/Users/Administrator/.codex/worktrees/pa49-next-work-unit/codex-call`.
- Observed input HEAD: `37996a2af5a37e305d3b62929787a2d59fab41b3`.
- Accepted-plan checkpoint: `b53b674dcb72d673174e33b945125bb40620246e`. The only committed path difference from that checkpoint to input HEAD is `docs/gateflow/project-execution-control.md`, recording implementation custody. The accepted plan and final A/B artifacts match the recorded hashes below.
- Runtime: OpenAI assistant in Codex CLI; requested model/tier routing is not independently attested by this report.
- Status: **STOPPED for Controller adjudication of PA49-IMPL-BLOCK-01. Implementation is incomplete.** No migration, production source, test, provisioning, POM, CI, OpenAPI or capability-document change was made. Only this report and the assigned M1 report are authored.
- M1: not implemented, not runtime-tested, no disposition requested or claimed. M2: not implemented, not runtime-tested, not accepted. This is not production/live evidence or a schema-only delivery.

## PA49-IMPL-BLOCK-01 — Authorization/Body Precedence Conflict

The accepted text and required existing flow do not agree about when the server can produce `403`. This is a wire-observable decision, not a formatting or implementation-style preference.

### Binding Plan Statements

1. Cumulative plan §4.1, lines 85–89, puts the closed binder before the typed four-method command interface and puts current employee authority inside the shared command transaction. The interface has only `create`, `replace`, `publish`, `disable`; the caller contains employee ID and trace ID.
2. §4.2, line 106, requires: “Preserve existing 401/403/404-before-body precedence”.
3. §6.1, line 187, requires the controller to check “current-session role as sibling writes”; lines 188–191 put the authoritative ACTIVE/ADMIN reads in the owner transaction, before and after the campaign lock.
4. The dispatch forbids an alternate design and requires stopping if a different wire contract is needed. The plan also states that the audit reader/session verifier/issuance code remains unchanged (§7.5.1, line 465).

### Direct Source Evidence

| Source | Observed fact |
| --- | --- |
| `backend/src/main/java/com/onecall/core/operations_iam/internal/security/VerifiedEmployeeSession.java:5` | The complete trusted session record is `(UUID employeeId, String audience)`. It has no role/status/revision. |
| `backend/src/main/java/com/onecall/core/operations_iam/internal/security/EmployeeBearerAuthenticator.java:31` | Authentication validates identity/audience and returns `Caller(employeeId, audience)`; it performs no ADMIN/OPS authority lookup. |
| `backend/src/main/java/com/onecall/core/operations_iam/subjectlifecycle/OperationsSubjectLifecycleService.java:13` | The caller record also contains only employee ID and audience. |
| `backend/src/main/java/com/onecall/core/operations_iam/internal/web/OperationsRequestPrincipal.java:6` | The principal wraps that caller; it supplies no additional role. |
| `backend/src/main/java/com/onecall/core/operations_iam/internal/web/OperationsBoundaryFilter.java:79` | The filter authenticates, then checks transport metadata and dispatches; there is no employee-authority read before the body. |
| `backend/src/main/java/com/onecall/core/operations_iam/internal/web/OperationsCatalogDraftController.java:35` | The existing sibling binds/consumes the body before resolving/invoking the typed command. Its `caller` method only extracts trusted identity/trace. |
| `backend/src/main/java/com/onecall/core/catalog_order/internal/operationsdraft/DefaultOperationsCatalogDraftCommand.java:51` | The existing sibling calls the employee-authority port inside its transaction. `requireAdmin`, line 70, maps a valid non-ACTIVE/non-ADMIN authority to FORBIDDEN. |
| `backend/src/main/java/com/onecall/core/operations_iam/internal/employeeauthority/DefaultEmployeeAuthorityReadPort.java:23` | Authority reading requires an active enlisted write transaction, a transaction witness and login entry, and enters `operations_iam_role`. It is not a session-role accessor callable without that context. |
| `backend/src/test/java/com/onecall/archtests/OperationsCatalogDraftWebTests.java:74` | The frozen test is explicitly named `structuralValidationPrecedesProviderAndAuthority`. With the command provider removed, `{}` returns 422 while a structurally valid body returns 503. This source is evidence of the preserved sibling contract, not a request to change the historical test. |

### Discriminating Request And Required Decision

Consider an exact PA49 create route, valid employee bearer for an ACTIVE OPS employee, valid JSON content type, and body `{}`. The same issue applies to disabled employees and to malformed bodies on the other exact routes.

- A literal `403-before-body` requirement needs authorization before binding/consuming that body.
- Following the specified binder → typed command → transactional authority flow rejects `{}` as 422 before the owner ever obtains current authority. That matches the existing sibling's explicitly frozen structural-validation precedence, but not the literal PA49 403-before-body sentence.
- The trusted session/principal cannot supply the claimed pre-body role check. Assuming ADMIN, trusting a request role, or treating missing role as OPS would be an invalid security workaround.

This conclusion is from source and the frozen test's assertions; **no HTTP reproduction or Java-test pass is claimed**. Route-level 404 and authentication-level 401 can already precede body consumption. This report does not assert that resource-level 404 must be moved before parsing; Controller should distinguish it explicitly if clarifying the sentence.

Controller must decide whether PA49 retains the accepted binder-before-authority flow and structural 422-before-current-authority-403 ordering, or instead requires a specified pre-body authorization mechanism. The latter needs an explicit flow/interface/transaction and any scope/test-allocation reconciliation; an extra authorization transaction, expanded session contract, or deferred binder execution is not silently selected here. No alternative has been implemented, and no historical sibling behavior is proposed for change. This is an author-reported blocker, not an accepted finding or unilateral plan amendment.

## Preserved Authority And M1/M2 Obligations

The stop does not reopen the accepted V022 exception, the OpenAPI three-field create request or any prior A/B closure. In particular:

- V001–V021 remain byte-identical to the captured input. V022 does not exist; there is no new checksum or ACL delta to attest.
- M1 must still separately establish fresh22, upgrade021→022, the legacy census, NOT VALID draft-shape check, invoker guard preservation, sole four-column non-grantable UPDATE delta and unchanged monitored450/customer92/7-logins/12-memberships/8-SET oracles. None has been executed here.
- M2 must still implement all four writes with the exact state/replay/recovery semantics, same-connection authority/witness sequence, and both audit and Outbox under `operations_iam_role`. No substitute implementation exists.
- No docs14/docs15 overlay was appended; their historical raw/LF hashes remain intact. Eight Java prefix/suffix-oracle reconciliations, README/runbook historical-body preservation and independent suffix pins remain unimplemented.
- `PA49-IMPL-NOTE-01` is retained: both IVR historical migration filters must exclude V022 with V019–V021 while preserving V001–V018. Neither filter was changed during this stopped attempt.
- No methods/classes were added, removed or renamed. Measured baseline remains production359/test253 Java; resources24/migrations21; unit145/1304; IT54/826. The accepted targets 368/263, 25/22, 151/1360 and 57/856 remain future obligations, not observed implementation results.

## Commands And Results

Commands are from repository root unless a working directory is stated. Read-only source inspection used `rg`, `sed`, `cat`, `nl` and `find`; its conclusions are cited to exact paths above. Initial plain Git commands cannot resolve the Windows gitdir, so subsequent Git reads use the explicit override. No Git metadata/configuration was repaired.

| Exact validation/environment command | Observed result |
| --- | --- |
| `git status --short` | Fatal: Windows gitdir `D:/codex-call/.git/worktrees/codex-call30` is not resolvable relative to this Linux worktree. |
| `git --git-dir=/mnt/d/codex-call/.git/worktrees/codex-call30 --work-tree="$PWD" status --short` | Exit0; initial untracked `.codex` only. That pre-existing file is untouched. |
| `git --git-dir=/mnt/d/codex-call/.git/worktrees/codex-call30 --work-tree="$PWD" rev-parse HEAD` | Exit0; `37996a2af5a37e305d3b62929787a2d59fab41b3`. |
| `git --git-dir=/mnt/d/codex-call/.git/worktrees/codex-call30 --work-tree="$PWD" log -3 --oneline` | Exit0; input HEAD, accepted checkpoint `b53b674d`, prior `1347af4e`. |
| `git --git-dir=/mnt/d/codex-call/.git/worktrees/codex-call30 --work-tree="$PWD" diff --name-only b53b674dcb72d673174e33b945125bb40620246e HEAD` | Exit0; only `docs/gateflow/project-execution-control.md`. |
| `python3 -B -m unittest discover -s .github/scripts -p 'test_ci_validation.py'` | Exit0; **91 tests**, 1.679s, OK. Unchanged offline helper only, not PA49 behavior or Java/XML evidence. |
| `docker info --format '{{.ServerVersion}}'` | Exit1; permission denied connecting to `/var/run/docker.sock`; no PostgreSQL container started. |
| `./backend/mvnw -v` | Exit1 from repository root; WSL `UtilBindVsockAnyPort:309: socket failed 1`. No Maven version or Java execution attested. |
| `./mvnw -v` (cwd `backend`) | Exit1; same WSL socket failure. No build/test ran. |

Two `python3 -B - <<'PY'` read-only checks also ran successfully: (1) enumerate tracked files using explicit-Git `ls-files -z`, hash each raw file with `hashlib.sha256`, save the 2,794-entry baseline to `/tmp/pa49-blocked-baseline.json`, check the source premises and report all 21 migration/doc hashes; (2) load `.github/scripts/ci_validation.py` with `importlib.util`, run its `source_inventory` against `backend/src/test/java`, use its `TEST_METHOD` pattern for IT counts, count Java/resources/migrations and assert the frozen sibling method/name/422 assertion. Results: 145/1304 unit, 54/826 IT, Java359/253, resources24, migrations21; source-premise assertions passed. These checks do not execute the frozen Java test or prove HTTP behavior. The final raw-hash/scope check is recorded below after report creation.

### Unrun Gates

All of the following remain **NOT RUN**, not passed or skipped-green: the six new-class focused unit tests; PA44/audit/module focused regression tests; both focused `-Pcontainer-smoke ... verify` commands; full `./mvnw -B -ntp -Pcontainer-smoke clean verify`; clean fast-unit run and fresh `CI_UNIT_STARTED_NS`/`unit-reports` XML gate; M1 schema/ACL/upgrade/failed-upgrade probes; M2 race/authority/atomicity/commit-ack/recovery/pool-cleanliness tests; `jar tf target/onecall-runtime-0.0.1-SNAPSHOT.jar`; runtime `dependency:list`; the three extracted workflow blocks `assert container smoke actually ran`, `default and opt-in web jar smokes`, `production jar dependency firewall`; `npm ci` and `npm run check:s3` in `api/openapi`; IVR/security/acceptance semantic gates; all hosted gates and tested-SHA/runtime-tree attestations. Stop/adjudication prevents presenting an unchanged baseline as PA49 implementation evidence; Docker and Maven also have the explicit environment failures above. No hosted workflow or external action was dispatched.

## Input Integrity

| Input | Raw SHA256 |
| --- | --- |
| Accepted cumulative plan | `ef71ebc2105b9ec94c2d7adec448af2266fc740843b55eaf2f96bf164df1ec26` |
| Fix 1 | `1bfbee8c24b130a7140f0b8eb1a9252ad3f5b9ea7278ccf0f484d86a04cf9d54` |
| Fix 2 | `00fdfff3b6293acd8878d969207f13deee7e2449e1416f3fd4627fd63c7b491c` |
| Fix 3 | `25551c205001645da1345ed1eeb2e1630f44f01be470065f1bad299db019cb18` |
| Final A review | `76fc9e5749f4033791a7c14c96695ef92f0ec58b9f700340475950ac03fe0973` |
| Final B review | `d9c374f9393b9078b30d3b88586cbe70dc8bfb3d3f389b9f47d96005630b5fa0` |

Raw V001–V021 hashes and unchanged docs14/docs15 raw/LF pins are recorded in `docs/gateflow/pa49-m1-schema-acl-evidence.md`. These are source-custody evidence only, not an upgrade/ACL oracle.

## Stop Boundary

Controller disposition is needed for PA49-IMPL-BLOCK-01 before implementation resumes. No commit, stage, push, branch creation, PR, merge, approval, ready action, reviewer request, external comment, issue mutation, code-review dispatch or subagent dispatch occurred. Control/review/plan/fix artifacts remain unchanged. No M1/M2 acceptance is claimed.
