# PA49 Trial-Policy Write Implementation — Continuation Stopped On Exact-Path Guard

## Custody And Current Status

- Task: `pa49-trial-policy-write-implementation2-gpt-20261203-01`; date: 2026-12-03.
- Worktree: `/mnt/c/Users/Administrator/.codex/worktrees/pa49-next-work-unit/codex-call`; branch: `codex/pa49-next-work-unit`.
- Observed input/output HEAD: `120886293edcad51a51b083af6409036ff4b6828`. No commit was made; output is an uncommitted two-report delta, not a new tested SHA.
- Accepted-plan checkpoint: `b53b674dcb72d673174e33b945125bb40620246e`. Committed differences through input HEAD are Control and the two first-attempt blocker reports. Those reports' input raw hashes are recorded below; their earlier contents remain in Git.
- Runtime: OpenAI assistant in Codex CLI; serving model/tier not independently attested. No subagent or reviewer was dispatched.
- **STOPPED before source changes on PA49-IMPL-BLOCK-02, the plan's explicit additional-guard stop rule. M1/M2 remain NOT IMPLEMENTED, NOT RUNTIME-TESTED and NOT ACCEPTED.** Only the two assigned cumulative reports change. No schema-only capability, completed S1, production readiness or live acceptance is claimed.

## Previous Blocker Closed — Binding Precedence Retained

`PA49-IMPL-BLOCK-01` is resolved by Controller's `PA49-IMPL-DECISION-01` at `docs/gateflow/project-execution-control.md:272`. It is not reopened here. Exact-route404 and authentication401 precede body; structural/unknown-body422 precedes current employee authority; a structurally valid non-ACTIVE/non-ADMIN request is403; target404 follows authority; state/replay/conflict409 follows that. ACTIVE OPS plus `{}` is422; ACTIVE OPS plus a valid body is403. No sibling flow, session, verifier, transaction, OpenAPI or history change is proposed to alter this order.

## PA49-IMPL-BLOCK-02 — Required Module Guard Outside Exact Allowlists

### Direct Source Evidence

| Source | Observed fact |
| --- | --- |
| `docs/gateflow/pa49-operations-trial-policy-write-plan.md:87` | Requires adding exactly `operations_iam::operations-trial-policy-command` and `operations_iam::employee-authority-read` to entitlement's existing allowed-dependency list. |
| `backend/src/main/java/com/onecall/core/entitlement_metering/package-info.java:1` | Current annotation declares exactly `catalog_order`, `subject_number`, `operations_iam::operations-subject-read`. The accepted change produces five declarations. |
| `backend/src/test/java/com/onecall/archtests/architecture/ModuleBoundaryTests.java:50` | `EXPECTED_ALLOWED` pins entitlement to those same three declarations, without the two accepted additions. |
| `backend/src/test/java/com/onecall/archtests/architecture/ModuleBoundaryTests.java:78` | `assertsExactAllowedDependencyMapFromPlan62` reads every production package annotation and at line95 uses `containsExactlyInAnyOrderElementsOf(expected.getValue())`. This is exact equality, not a permissive subset. |
| `docs/gateflow/pa49-operations-trial-policy-write-plan.md:325` | Existing-test maintenance allowlist begins here; `ModuleBoundaryTests.java` is absent from it and all other path blocks. |
| `docs/gateflow/pa49-operations-trial-policy-write-plan.md:467` | If another unavoidable exact-history/contract guard is discovered, stop and report the path for Controller adjudication; no other existing file is allowed. |
| `docs/gateflow/pa49-operations-trial-policy-write-plan.md:512` | The required focused regression command explicitly includes `ModuleBoundaryTests`; full unit verification would also execute it. |

A read-only Python check independently parsed all four exact `text` path blocks (94 unique paths), confirmed this test path is absent, extracted the exact entitlement expected set, and compared it with the current annotation. Both equal the same three-item set. Union with the two mandatory additions produces five items, unequal to the unchanged three-item oracle. The existing exact-equality assertion therefore conflicts directly with the required annotation change. This is static source proof; no Java execution or observed runtime failure is claimed.

Keeping the guard unchanged would leave a mandatory test structurally red. Omitting either accepted dependency or avoiding the owner seam would violate the accepted design. Editing the guard without authorization would violate the exact-path stop rule. No such workaround was applied; no production/test/migration/config change was started.

### Minimal Controller Disposition Needed

Authorize the single existing path `backend/src/test/java/com/onecall/archtests/architecture/ModuleBoundaryTests.java` for narrowly bounded maintenance: add exactly the two accepted named dependencies to only the entitlement `EXPECTED_ALLOWED` entry, retaining exact equality, every existing method identity, unrelated map entries, module set, graph and negative boundary tests. The existing 15 discovered module edges remain 15: entitlement already depends on the Operations module, so these are named-seam declarations, not a new module-level target. The proposal does not authorize widening a graph oracle or any other path.

This would grow the existing-test maintenance set from61 to62 and the four path-block union from94 to95; new Java/test/migration/method allocation remains unchanged. It needs no business, schema, interface or privilege beyond the already accepted plan. This report requests no reviewer, approval or external action and does not self-authorize the missing path. Controller owns adjudication.

## Validation Actually Performed

Commands are from repository root unless noted. Initial plain Git cannot resolve the Windows `D:/...` gitdir; read-only commands use `git --git-dir=/mnt/d/codex-call/.git/worktrees/codex-call30 --work-tree="$PWD" ...` from repository root. No metadata/config repair occurred.

| Command/check | Actual result |
| --- | --- |
| Explicit-Git `status --short`, `rev-parse HEAD`, `log -4 --oneline` | Exit0; initially only pre-existing untracked `.codex`; input HEAD above. |
| Explicit-Git `diff --name-only b53b674dcb72d673174e33b945125bb40620246e HEAD` | Exit0; Control plus the two committed first-attempt reports. |
| Read-only raw-hash inventory using explicit-Git `ls-files -z` and Python SHA256 | Exit0; 2,796 tracked regular files, baseline `/tmp/pa49-continuation2-baseline.json`. |
| Read-only exact-allowlist/map/source-inventory check | Exit0; absent guard proven as above; current359/253 Java, resources24/migrations21, unit145/1304, IT54/826. This is not fresh XML evidence. |
| `python3 -B -m unittest discover -s .github/scripts -p 'test_ci_validation.py'` | Exit0; **91 tests**, 1.778s, OK. Unchanged offline helper only, not PA49 behavior/M1 evidence. |
| `docker info --format '{{.ServerVersion}}'` | Exit1; permission denied connecting to `/var/run/docker.sock`; no PostgreSQL16 server established. |
| `./mvnw -v` (cwd `backend`) | Exit1; WSL `UtilBindVsockAnyPort:309: socket failed 1`; Maven/Java did not start. |
| `mvn -v` | Exit1; same WSL error; installed command path `/mnt/d/tools/maven/bin/mvn` is not a usable independent Linux route here. |
| `cmd.exe /d /c 'docker info --format "{{.ServerVersion}}"'` | Exit1 at WSL interop; Windows process did not start, so Windows Docker availability remains unestablished, not proven absent. |
| `cmd.exe /d /c 'D:\tools\maven\bin\mvn.cmd -v'` | Exit1 at WSL interop; Windows Maven did not start. |
| `powershell.exe -NoProfile -Command '$PSVersionTable.PSVersion.ToString()'` | Exit1 at WSL interop; native fallback unavailable from this session. An earlier grouped PowerShell Docker/Maven probe failed at the same launch boundary. |

An early explicit-Git status was accidentally issued from `backend` with `--work-tree="$PWD"` pointing at that subdirectory, producing false deletion/untracked listings. It was read-only; the command was corrected to repository root, where status showed only pre-existing `.codex`. No file/index repair, checkout, reset or staging occurred. All inventory/preservation evidence uses the correct repository root.

**NOT RUN:** new-class or PA44/audit/module Java tests; both focused container verify commands; full clean PostgreSQL16 verify; fresh fast-unit/XML gate; all M1 fresh/upgrade/census/check/ACL/grantor/failed-upgrade probes; all M2 race, authority, witness, audit/Outbox, fault, commit-ack, no-resend recovery and pool-cleanliness probes; JAR index, dependency list, extracted JAR/web/default/custom-error smoke and firewall blocks; `npm ci`/`npm run check:s3`; IVR/security/acceptance semantic gates; hosted/provenance/tested-SHA/runtime-tree gates. No missing, skipped or old result is labeled PASS. The exact-path stop prevents implementation; Docker/Maven failures are additional environment limitations, not a replacement business blocker.

## Input Integrity And Preservation

| Input | Raw SHA256 |
| --- | --- |
| Control at input HEAD | `81644c5464c4d8b430fce309d37a6e2bc76f85a0967d71be01a7dc77330f3024` |
| Accepted cumulative plan | `ef71ebc2105b9ec94c2d7adec448af2266fc740843b55eaf2f96bf164df1ec26` |
| Fix1 | `1bfbee8c24b130a7140f0b8eb1a9252ad3f5b9ea7278ccf0f484d86a04cf9d54` |
| Fix2 | `00fdfff3b6293acd8878d969207f13deee7e2449e1416f3fd4627fd63c7b491c` |
| Fix3 | `25551c205001645da1345ed1eeb2e1630f44f01be470065f1bad299db019cb18` |
| Final A review | `76fc9e5749f4033791a7c14c96695ef92f0ec58b9f700340475950ac03fe0973` |
| Final B review | `d9c374f9393b9078b30d3b88586cbe70dc8bfb3d3f389b9f47d96005630b5fa0` |
| Committed first-attempt implementation report | `dc44b86aa1276433c260149866aa78c7e9cdcad9c4af077d2bb14b901910e92a` |
| Committed first-attempt M1 report | `9455a5342fe856d3d682c0c9b82be0af031b5292977ad56b5f8e7ce41d9802b9` |
| Unmodified ModuleBoundaryTests guard | `dea1101ef32a318fcc214e1702d2a6bd7a3eb2be1e6cb9a4110e9e744985aafe` |

V001–V021 raw hashes were rechecked and retained in the assigned M1 report. No V022 exists. No overlay was appended: docs14/docs15 raw/LF pins remain unchanged, with zero PA49 markers. README/runbook historical bodies and all eight Java digest consumers are untouched. The accepted IVR V022 historical exclusion, schema/+4 ACL scope, same-connection role/witness sequence, audit+Outbox under `operations_iam_role`, state/replay/recovery tables, exact counts and test allocations remain binding but unimplemented.

Final raw-file scope verification passed: exactly the two assigned reports changed; all other2,794 tracked raw hashes match input; all21 migration pins match; no V022 or staged delta exists; the only untracked path is the pre-existing `.codex`. Git diff whitespace validation is recorded separately from raw-hash custody; neither is runtime acceptance.

## Stop And Ownership

Controller must adjudicate `PA49-IMPL-BLOCK-02` before source implementation resumes. Database/Security still own M1 effective-ACL and later real-data census evidence; Backend/IAM own authority/fault/recovery/pool evidence; SRE/Platform own deployment/runtime readiness. No commit, stage, push, branch, PR, merge, approval, ready action, reviewer request, external comment, issue mutation, review dispatch or subagent dispatch occurred. Control/plan/fixes/reviews/history remain unchanged. M1 and M2 are incomplete; this is not a completed implementation.
