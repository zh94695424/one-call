# PA48 — CI validation layering plan

- Task: `pa48-ci-validation-layering-plan-gpt-20261202-01`.
- Work unit/gate: `PA48-ci-validation-layering` / `plan`; authored 2026-12-02.
- Status: planning artifact only, ready for independent plan review, not an accepted plan or implementation authorization. Stop after this artifact's validation. The Controller owns subsequent gate transitions; do not update Control in this dispatch.
- Binding scope: `docs/gateflow/project-execution-control.md:37`–105, particularly the accepted goal at line 52. The explicitly limited one-shot instruction overrides Gateflow's normal automatic continuation.

## 1. Goal, motivation, success and boundary

Split validation feedback into a fast layer (static/contract/unit checks) and a full layer (the complete current PostgreSQL/Testcontainers, packaged-JAR and firewall validation). A short hosted check must be visible without waiting for the hour-long runtime job. Runtime-sensitive changes must still obtain full evidence; a later evidence-documentation-only head may reuse an already successful, identical runtime-relevant candidate tree, never a generic skipped-check success.

Success identifiers used throughout this plan:

| ID | Confirmed success signal |
| --- | --- |
| G1 | Fast affected static, contract and unit feedback is independently available during ordinary iteration. |
| G2 | Runtime, test, migration, dependency, packaging and CI-behavior changes cannot bypass full validation, including the final runtime-sensitive Gateflow candidate. |
| G3 | Evidence-only documentation after green full validation does not automatically rerun an unchanged runtime tree. |
| G4 | Full evidence has an exact immutable source/runtime identity; no broad skip fabricates a pass. |
| G5 | Fast and full results are separately observable and actionable. |
| G6 | Existing inventories, Testcontainers coverage, JAR smokes, security assertions and dependency firewall stay intact. |

Non-goals: no product Java, migrations, OpenAPI, security-behavior changes or test-expectation weakening; no suite redesign, parallel IT sharding, CI-platform migration, self-hosted runner, merge queue, external cache, deployment gate expansion or branch-protection administration. No merge, approval, ready action, reviewer request or external comment. No promise of production readiness or a new absolute fast-job latency SLO. This gate creates only this file and performs no commit/push/remote mutation.

## 2. First-principles judgment and direct evidence

Separating feedback is justified; reducing verification coverage is not. A Surefire `test` lifecycle already exists independently of the opt-in Failsafe profile. Keep the expensive verified build, its reports and its executable JAR in one job: distributing those steps would introduce unnecessary artifact provenance and restoration contracts. Reuse only the *evidence* of that completed job, not compiled output, Maven test results or a cache entry that stands in for tests.

Repository evidence, all paths relative to the worktree:

| Evidence | Current fact and implication |
| --- | --- |
| `.github/workflows/ci.yml:3`, `:17` | `workflow_dispatch`, main pushes, PRs; push/PR filters include `.gitattributes`, `backend/**`, this workflow, OpenAPI/protocol/security/capacity/acceptance and `docs/*.md`. No PR activity types are specified. Gateflow/review docs are absent, but PR filters are cumulative, not a per-synchronize classifier. |
| `.github/workflows/ci.yml:29`, `:32` | `contents: read`; workflow concurrency is per workflow/ref and cancels an in-progress PR run. That cancellation must not discard an expensive candidate merely because evidence docs advance the head. |
| `.github/workflows/ci.yml:37`–63 | Current `java-runtime`: Ubuntu, 90 minutes, backend working directory, checkout v4/setup-java v4, Temurin `21.0.13+9.0.LTS`, Maven cache keyed by POM; toolchain assertions, `docker info`, `./mvnw -B -ntp -Pcontainer-smoke verify`. |
| `.github/workflows/ci.yml:63`–3212 | Complete inline inventory/security assertion body, including all historical guards. Lines 3191–3210 require 145/1,304 Surefire and 54/826 Failsafe, exactly 54 POM includes, 2,130 methods and 2,131 annotation-bearing lines (one frozen comment). Missing reports, wrong names, errors, skips and failures are rejected. |
| `backend/src/test/java`, `backend/pom.xml:173`–245 | Direct scan: 253 Java files including helpers; exactly 145 unit classes/1,304 methods and 54 `*IT` classes/826 methods. Reconstructed literal CI inventories equal every source class/method set; POM's 54 Failsafe includes equal the same IT class set. These are source/config facts, **not a newly executed XML or hosted-suite result**. |
| `backend/pom.xml:7`, `:20`, `:100`, `:173` | Boot 4.1.2, Java release 21, Modulith 2.1.2, Testcontainers 2.0.5, Enforcer 3.6.3. Boot packaging plugin; Surefire excludes both Flyway test dependencies; Enforcer checks toolchains, convergence and banned dependencies; only `container-smoke` binds Failsafe integration-test/verify. No POM change is needed for `./mvnw -B -ntp test`. |
| `backend/.mvn/wrapper/maven-wrapper.properties:18`, `backend/.java-version:1`, `backend/mvnw:23`, `backend/mvnw.cmd:24` | Script-only wrapper 3.3.2; Maven 3.9.9 distribution with existing SHA256 `4ec3f26fb1a692473aea0235c300bd20f0f9fe741947c82c1234cefd76ac3a3c`; Java `21.0.13+9`. Preserve every pin. |
| `.github/workflows/ci.yml:3214`, `:3394` | Full build produces `backend/target/onecall-runtime-0.0.1-SNAPSHOT.jar`; default non-web smoke then web smoke with both `/error` and `/internal/pa34-error`, fresh JVM cleanup and all current HTTP/security probes. Firewall runs `jar tf … > target/jar-index.txt` and `./mvnw -B -ntp dependency:list -DincludeScope=runtime -DoutputFile=target/pa11-runtime-dependencies.txt`; checks current exact 72 resolved/65 packaged dependency inventory, negative probes, compiled/package equality and migrations. Both steps depend on that same job's `verify` output. |
| `.github/workflows/ci.yml:3850`–3919 | Independent `contract-regressions`, 25 minutes, Node 22.23.4, locked OpenAPI `npm ci`; A1 `check:s3`, A2/A3 s3, A4 s2, A5 s1 and s2 with `--check-doc-links`. A1 generates `tmp/openapi-client/onecall-v1.bundle.json`, consumed later **inside this same job**. No existing upload/download-artifact steps or inter-job artifacts. |
| `backend/src/test/java/com/onecall/archtests/architecture/OperationsIvrSessionReadBoundaryTests.java:102`, `backend/src/test/java/com/onecall/archtests/container/OperationsIvrSessionReadsIT.java:78` | Tests consume the PA35 plan manifest. PA34 readers likewise consume their plan (`OperationsActivationReadBoundaryTests.java:68`, `OperationsActivationReadsIT.java:27`). A blanket `docs/gateflow/**` exclusion would be unsafe. |
| `acceptance/validate.mjs:3695` | Contract validation reads `docs/gateflow/a4-production-capacity-deployment-spec-final-closeout.md`. Even `*-final-closeout.md` is not universally non-runtime. |
| Control `:367`–371, `:386`–411, `:76`–83 | PA47 run `46801019949`, reviewed head `d8faa53b953c2e0a717f248dd76b19786ae5f28b`: contract 26 s/full 1h01m19s. PA48 intake records the repeated docs-closeout runtime cost of 58m37s. The dispatch supplies closeout run `46808734932` at `af5edbab928de926ae0d1112a3c408ebde69cf95`; **that run ID is not literally present anywhere in this Control snapshot**, and PA47's historical closeout only claims the reviewed-head green. Do not relabel that historical text as independently observed closeout-run evidence. No live run lookup was performed for this gate. |

Plan-gate inspection parsed the complete workflow/YAML and all three embedded Python bodies (3,147/176/449 lines) without executing their runtime probes. Complete Control (10,533 lines), architecture document (529 lines), POM (253 lines), workflow (3,919 lines) and wrapper pins were read as inputs; historical units do not enlarge PA48's accepted scope. No generated targets or private agent files were read. Git's Windows worktree pointer required explicit read-only WSL `GIT_DIR`/`GIT_COMMON_DIR` mapping; branch is `codex/pa48-ci-validation-layering`, not trunk. Pre-existing private untracked state is outside ownership and is not inspected or changed.

### Preservation fingerprints

For each original `java-runtime` step, compare SHA256 of the YAML-decoded `run` string (UTF-8, including its trailing newline) before/after implementation. These six bodies stay byte-identical; new steps may be appended, not inserted inside them:

| Step | SHA256 |
| --- | --- |
| assert toolchains and jdk pin | `8143727d8befaa8dcb401919b35d07ea41eeeab1f20b2b07b734e8b4b05f2444` |
| require docker daemon | `4c32d9892772d9b9ea466ddf678b974fceb79404511fad4fdfe177a3dec663e3` |
| build, module checks, container smoke | `73c31634e01787727e3abbb00c3d7568e4052da5c68ceb5aec3e9b4d6221d54b` |
| assert container smoke actually ran | `e7b3da5a9a42fb2d4823a757db6d59aacec4db11438d698895f4c78ab058943d` |
| default and opt-in web jar smokes | `ee2581d6e72fd7fd2f49bb438b05ecf2b796a26e0f58f163dc502da046d5a9d0` |
| production jar dependency firewall | `dc398411eae4b6c6eb279b86020fa36bdf54b10e19f404c6627b5bfd71c6f945` |

## 3. Design alignment and minimal affected surface

`docs/12-technology-stack-and-system-architecture.md:434`–456 (§14.1/14.2) distinguishes unit/module and integration/migration tests, then orders delivery gates. This plan makes existing checks observable as two feedback layers; it does not implement the design document's future SAST/SBOM/frontend/deployment/IVR capabilities. The complete current suite, SQL, contracts, test method inventories and dependency policy remain unchanged. No public interface, product schema or product state machine changes.

Later implementation may change only:

- `.github/workflows/ci.yml`: triggers, job graph, fast job, classification/evidence wiring; preserved original commands stay in one renamed `full-runtime` job.
- `.github/scripts/ci_validation.py`: small Python-standard-library policy/identity/report/evidence helper; no remote mutation, cache service or product dependency.
- `.github/scripts/test_ci_validation.py`: bounded policy and mocked API/Git fixture tests; no Java test changes.
- `docs/operations/ci-validation-layering.md`: a short operational contract with commands, identities, result interpretation and Gateflow final-candidate procedure. This is not a new architecture design or an expansion of production readiness.

Gate artifacts required by later Gateflow dispatches remain Controller-scoped, not an invitation to modify Control or reviews in either implementation slice. Current write scope is solely this plan.

## 4. Exact events, classification and immutable identity

### 4.1 Events and checkout

Remove both top-level `paths` filters. Keep `push.branches: [main]`; preserve PRs for all base branches. Set PR `types` explicitly to `[opened, reopened, synchronize, ready_for_review, converted_to_draft]`. Keep `workflow_dispatch` with **no skip/fast-only input**. Do not add `pull_request_target`, `workflow_run`, schedules, tags or write-token workflows.

Every job checks out exactly `${{ github.sha }}` with `actions/checkout@v4`, `persist-credentials: false`; classifier/resolver use `fetch-depth: 0` to resolve immutable Git objects/ancestry. For PRs this tests the event's synthetic merge commit, not a moving branch head; store event base SHA and head SHA as well as tested merge SHA. Validate that merge commit's two parents are the event base/head; mismatch/missing object cannot permit reuse. Push/manual jobs test their event SHA. All helpers read event data from `GITHUB_EVENT_PATH` or step environment, never interpolate PR-controlled text into shell source. Never resolve a floating `refs/pull/.../merge` later and call it the original event candidate.

| Event | Fast layer | Full decision |
| --- | --- | --- |
| PR opened/reopened, ready_for_review, converted_to_draft | Both fast jobs | Always full. Draft state never bypasses runtime validation. |
| PR synchronize, draft **or** non-draft, any runtime-sensitive/unknown change | Both fast jobs | Always full, even if a historical matching runtime tree exists. No label, actor or draft exemption. |
| PR synchronize, only eligible evidence-doc edits | Both fast jobs | Reuse only verified successful full evidence for an equal runtime tree and unchanged exact base; otherwise full. An in-progress/failed/cancelled predecessor is not green evidence. |
| Push to main | Both fast jobs | Always full, including a docs-only merge. No branch-protection assumptions or inherited PR success substitute for this run. |
| Manual dispatch on any selected ref | Both fast jobs | Always full, an explicit recovery/revalidation path. |
| Fork PR / missing event-before / malformed or unavailable comparison | Both fast jobs when GitHub permits execution | Full. Fork reuse is deliberately disabled; normal read-only `pull_request` behavior and GitHub approval restrictions apply. |

Ordinary backend edits therefore get a fast result **in parallel with** a mandatory full run, not an exemption from that run. A verified evidence-only follow-up is the fast-only hosted execution scenario. There is no new draft-only deferral state.

### 4.2 Documentation allowlist (deliberately not “all docs”)

Only regular-file additions/modifications with mode `100644`, UTF-8 paths and exactly these names may be ignored in the runtime projection:

1. `docs/gateflow/project-execution-control.md`;
2. flat `docs/reviews/[A-Za-z0-9_.-]+.md` filenames;
3. flat `docs/gateflow/pa[0-9]+-[a-z0-9-]+-final-closeout.md` filenames.

Use anchored `re.fullmatch`, not substring matching or a YAML glob engine. The A4 closeout, all plans (including PA34/PA35 and this plan), implementation artifacts, other Gateflow documents, `docs/*.md`, operational docs, backend README, all workflows/scripts/actions, tests/fixtures, migrations/resources, dependency/lock/wrapper files, contracts/security/capacity/acceptance and **every unrecognized tracked path** are full-sensitive. No additional fast-only path categories.

Inspect event `before` → current PR head (`pull_request.head.sha`) rather than base → head for synchronize decisions. Fetch missing immutable objects without persisting checkout credentials (use the read-only token only for the specific fetch/API request); an inaccessible or all-zero before SHA means full. Require `before` to be an ancestor of current head; force push/rebase ambiguity means full. Parse `git diff --raw -z --no-renames before head --` as NUL-delimited records, not newline-delimited shell output. Reject deletions, type/mode changes, renames (seen as deletion+addition), malformed paths, empty diffs and unsupported statuses for reuse. Any non-allowlisted old/new path forces full. Never use the PR-files API's truncated range as authoritative detection.

Detection errors are handled as `full_required=true`, with an explicit reason and no reuse IDs. Unexpected classifier crashes/missing outputs still schedule full (see job condition); the resolver cannot return green from a missing classification. Paths do not pass as shell expressions. Unknown future files cannot silently acquire a fast exemption.

Before implementation acceptance, source-scan first-party test/validator inputs again for these exact allowlisted names/patterns. A newly discovered consumer is a stop condition for the exclusion, not grounds to remove its test. Current searches find PA34/35 plans and the A4 closeout, which are intentionally included in runtime identity. A future validator that consumes previously evidence-only documentation must change its code (already full-sensitive) and update this policy in the same change.

### 4.3 Runtime identity

`runtime_identity(commit)` obtains `git ls-tree -r -z --full-tree <validated-sha>` and hashes `b"pa48-runtime-v1\0"` followed by its raw NUL-terminated records in Git order, omitting **only** entries whose path matches §4.2 and whose mode/type is `100644 blob`. Retain each other record's mode, object type, Git object ID and raw path bytes exactly; reject malformed records. Return lowercase SHA256. Non-regular “doc” entries remain in the projection and are never eligible for docs-only classification. Do not hash the worktree, generated targets, timestamps or Maven cache. The complete CI policy/workflow/scripts, docs consumed by tests, test sources and all packaging inputs are included automatically. Base SHA equality is an additional conservative reuse constraint, even if unrelated base content would project identically.

For reuse, independently recompute this projection for both the current tested merge commit and the historical attested tested merge commit, require equality with each other and the attested digest, require identical event base SHA, and require historical head to be an ancestor of current head. Revalidate historical merge parents against its recorded base/head. Exact tested SHA remains recorded even though evidence-only descendants have a different whole Git tree. The promise is equal runtime-relevant tree, **not** “full ran again on this documentation head.”

## 5. Job graph, commands, artifacts and GitHub Actions contracts

Five jobs, with no matrix or reusable-workflow indirection:

```text
classify ----------------------> full-runtime (if required) ----+
    |                                                          |
    +----------------------------------------------------------+
fast-java -----------------------------------------------------+--> full-evidence (always resolve)
fast-contracts ------------------------------------------------+
```

`fast-java`, `fast-contracts`, `classify` start independently. `full-runtime` needs **only** `classify`, not fast jobs; a fast failure cannot hide full coverage. `full-evidence` waits for all four and verifies fast success plus either actual completed full success or authenticated evidence reuse. A skipped full job by itself is never proof.

The following is the exact valid structural YAML contract (step bodies are placeholders, not an implementation to copy without the commands specified below). BaseLoader or another YAML-1.2-safe parser must preserve the key `on`:

```yaml
name: ci
on:
  workflow_dispatch:
  push:
    branches: [main]
  pull_request:
    types: [opened, reopened, synchronize, ready_for_review, converted_to_draft]
permissions:
  contents: read
concurrency:
  group: ci-${{ github.workflow }}-${{ github.event_name }}-${{ github.event.pull_request.number || github.ref }}-${{ github.sha }}
  cancel-in-progress: false
jobs:
  classify:
    runs-on: ubuntu-latest
    timeout-minutes: 5
    permissions:
      contents: read
      actions: read
    outputs:
      full_required: ${{ steps.assess.outputs.full_required }}
      runtime_tree: ${{ steps.assess.outputs.runtime_tree }}
      tested_sha: ${{ steps.assess.outputs.tested_sha }}
      reason: ${{ steps.assess.outputs.reason }}
      origin_run: ${{ steps.assess.outputs.origin_run }}
      origin_attempt: ${{ steps.assess.outputs.origin_attempt }}
      origin_artifact: ${{ steps.assess.outputs.origin_artifact }}
    steps:
      - id: assess
        run: 'true'
  fast-java:
    runs-on: ubuntu-latest
    timeout-minutes: 25
    steps:
      - run: 'true'
  fast-contracts:
    runs-on: ubuntu-latest
    timeout-minutes: 25
    steps:
      - run: 'true'
  full-runtime:
    needs: [classify]
    if: ${{ !cancelled() && (needs.classify.result != 'success' || needs.classify.outputs.full_required != 'false') }}
    runs-on: ubuntu-latest
    timeout-minutes: 90
    steps:
      - run: 'true'
  full-evidence:
    needs: [classify, fast-java, fast-contracts, full-runtime]
    if: ${{ always() }}
    runs-on: ubuntu-latest
    timeout-minutes: 5
    permissions:
      contents: read
      actions: read
    steps:
      - run: 'true'
```

Job conditions use only allowed `github`/`needs` contexts; `steps.assess` appears only in classify's job outputs, not a job-level `if`. Boolean strings are compared literally: missing `full_required` is **not** `'false'`. `!cancelled()` is an explicit status function, overriding the default `success()` so classification failure does not skip full. `always()` allows resolution after a failed/skipped need; the resolver itself checks each result and fails, never unconditionally echoes success. Hyphenated job IDs are legal in `needs` property dereferences. There is no dependency cycle or reference to a nonexistent job/output/step. `full-runtime` output publication occurs only after every existing check succeeds, not under `always()`.

### 5.1 Fast/full executable contracts

- `fast-contracts` is the existing `contract-regressions` job renamed, with all steps, pins, working directories and commands unchanged. Always run the complete inexpensive contract suite; this is a safe superset of affected checks and avoids a second dependency-classifier. A1's bundle never crosses jobs.
- `fast-java`: checkout event SHA; same setup-java version/cache settings and exact toolchain assertions; run `python3 -B -m unittest discover -s .github/scripts -p 'test_ci_validation.py'` from repository root, then `./mvnw -B -ntp test` from backend, **without** `container-smoke`, skip flags, packaging or Docker requirements. This runs Enforcer, compilation, unit/module/architecture tests. Run helper `unit-reports` from root afterward. Derive expected unit class/method names from current source using the existing supported `@Test` method pattern and `*IT.java` exclusion; require exactly 145/1,304 and exactly corresponding `backend/target/surefire-reports/TEST-*.xml` filenames, classes and unique testcase pairs with zero errors/failures/skips, including no conditional-test annotations. Check duplicate source methods/duplicate XML cases. Do not silently accept a changed count; inventories remain frozen for PA48. Do not read stale reports from another job/cache.
- `full-runtime`: original `java-runtime` renamed; 90 minutes; same runner, backend working directory, JDK/Maven pins/cache and **all six original run bodies unchanged** (§2 fingerprints). It performs `docker info`, full `verify`, complete 3,147-line inventory/security checks, both error-path JAR smokes and complete firewall. Append evidence creation/upload only after those steps. It alone produces and consumes the executable JAR, `target/classes`, Surefire/Failsafe XML, boot logs, JAR index and dependency list. Fast Java output is never used as its build input. No generated-target cache or artifact restore.

### 5.2 Evidence record and API-only reuse

Helper interface: `classify`, `unit-reports`, `attest`, `resolve`; internal pure functions `is_evidence_doc`, `parse_changes`, `runtime_identity`, `eligible_origin`, `verify_record`, with injected Git/API adapters for tests. No background process, server, external dependency or remote write. Use argv subprocesses, validated SHA/integer IDs, explicit timeouts and strict JSON types; API response/zip data is data only, never imported/executed.

`attest` writes `${RUNNER_TEMP}/pa48-full-evidence/evidence.json` after the firewall, using the event and actual `git rev-parse HEAD`. It recomputes runtime identity itself and requires HEAD == `GITHUB_SHA`; it does not trust classifier outputs as proof. Record fields are: schema `pa48-full-v1`, numeric repository ID, numeric run ID/attempt, job key `full-runtime`, event name, nullable PR number, exact tested SHA, PR head/base SHAs (null for non-PR), runtime-tree SHA256, workflow blob ID at `.github/workflows/ci.yml`, and observed inventory values `145/1304/54/826`. This attests to the checks already completed; these fields cannot replace executing them.

Upload **only this JSON** using `actions/upload-artifact@v4`, artifact name `pa48-full-evidence-${{ github.run_id }}-${{ github.run_attempt }}`, `if-no-files-found: error`, `retention-days: 30`, no overwrite. Artifact publication failure fails full. No JAR/report transfer is introduced: the sole cross-run handoff is this immutable record. Do not publish a fresh full attestation on a reused run.

`classify` defaults to full; only same-repository PR `synchronize` events passing §4.2 may look for reuse. Use read-only Actions REST calls: current run metadata to fix workflow ID, then this workflow's latest 20 completed-success `pull_request` runs (single `per_page=20` page); filter by exact repository ID, workflow ID, PR number, same head repository, successful overall conclusion and older run ID. No cross-PR/fork/main/manual reuse. Bound the entire lookup to 45 seconds; timeout, pagination limits, 403/404/rate limit or no suitable result means full, not a classifier success that skips tests.

For each candidate inside the bound, inspect its successful attempt's jobs via `actions/runs/{id}/attempts/{attempt}/jobs` (`per_page=100`; reject truncated/ambiguous results). Require exactly one successful job named `full-runtime`, not just a green workflow or `full-evidence`. Inspect run artifacts, require exactly the named, unexpired artifact belonging to that run/attempt, then download through the Actions artifact endpoint. Reject ambiguous/missing artifacts, unexpected JSON schema/fields/types, wrong IDs/job/event/PR/SHAs/workflow blob, any non-successful full job and any projection/base/ancestry mismatch (§4.3). Limit download to 64 KiB; allow only `evidence.json` in the zip, at most 16 KiB uncompressed; parse in memory without extracting paths. If a candidate is invalid, continue only within the same fixed bound, otherwise fall back to full. Artifacts are never a trust source independently of their run/job provenance and revalidated Git tree.

Successful classification emits exactly `full_required=false`, current `tested_sha`/`runtime_tree`, a fixed reason code, origin run/attempt/artifact numeric IDs. All other paths emit `true`, fixed reason, empty reuse IDs, and the current identity where available. Write only validated single-line values to `GITHUB_OUTPUT`. Summaries show event, classification and exact tested/head/base/tree identities, not tokens or raw PR text.

`resolve` checks `NEEDS_JSON` supplied with `${{ toJSON(needs) }}` and exact current checkout. Fast jobs and classifier must succeed. If full was required, require `full-runtime.result == 'success'`, download **this attempt's** artifact and verify its record against current event/SHA/tree and job provenance. If reuse was authorized, require full result == `skipped`, reverify the saved origin run/attempt/artifact through the same verifier and compare against current event/tree again; cancellation, deletion/expiry or invalidation fails resolution (rerun/dispatch full, not a late fake pass). Any other result combination fails. Use current job API state, not overall current-run success (the current resolver has not completed yet). Summary states either `FULL EXECUTED — run/attempt/job, tested SHA, tree` or `FULL REUSED — origin run/attempt/job/artifact, original tested SHA, current tested SHA, equal tree`; no “full executed” claim on reuse. A workflow cancellation is never accepted evidence.

Token scope: workflow `contents: read`; only classify/full-evidence add `actions: read`, with `GH_TOKEN: ${{ github.token }}` only on the relevant API step. Attestation upload uses normal Actions artifact runtime authorization, not repository write permission. No `checks: write`, PR writes, PATs, secrets or approvals. Fork jobs run unprivileged and require GitHub's ordinary first-time-contributor authorization where applicable; metadata limitations force full instead of privileged event substitution.

### 5.3 Concurrency and final-candidate obligation

Use the exact candidate-scoped concurrency group in §5 with `cancel-in-progress: false`. Different candidate SHAs can run concurrently; a docs follow-up does not cancel its predecessor, nor queue its fast jobs behind an hour-long different candidate. Duplicate delivery/reruns of one candidate may queue. GitHub may replace a pending same-group run; pending/cancelled work never supplies proof. Do not add a moving per-PR full-job concurrency group that would cancel or serialize away fast feedback. Obsolete running candidates can consume extra hosted minutes; accepting this bounded policy tradeoff is safer than inventing cross-run orchestration.

Main has no branch protection/ruleset according to binding intake; job names are not an enforcement mechanism. Gateflow Controller must inspect the final candidate's two fast results and `full-evidence` plus the actual full origin job/artifact/tree/base before accepting runtime-sensitive review/closeout. Runtime changes demand a new full run, including workflow changes made in PA48. A docs-only descendant may cite verified equal-runtime-tree evidence with both SHAs disclosed; it may not claim exact-head execution. Missing proof blocks closeout. No policy code can prevent an authorized person from bypassing an unprotected branch; configuring protection is out of scope.

## 6. Behavior-based implementation slices

### PA48-S1 — Independent fast feedback while full coverage remains mandatory

- Objective/outcome: see unit/static and contract hosted checks complete independently while the unchanged full build still runs for every delivered event; no reuse or skip yet.
- Prerequisite: accepted plan and explicit implementation dispatch. Allowed files: workflow, helper/test files and operational document listed in §3; no other product/config/test files.
- Exact delta: remove path filters, add explicit PR activity types/candidate concurrency; rename existing jobs to `full-runtime`/`fast-contracts`; add `fast-java`, `unit-reports` helper and focused tests. At this slice boundary full is unconditional; no classifier/evidence condition can disable it. Document this safe interim behavior without claiming G3 is delivered.
- Data/dependencies/artifacts: fast jobs and full have independent event-SHA checkouts; no cross-job build handoff. Existing contract bundle and full JAR remain job-local. Implement only unit report validation/policy tests needed here, not a dormant reuse feature.
- Validation: V1/V2/V3 below, including exact body fingerprints and unit XML rejection fixtures. Later hosted run must show fast jobs independently finished before full and the unchanged full 145/1304 + 54/826 checks/smokes/firewall green. No test-report substitution for real full execution.
- Stop/completion: accept only when fast results are independently visible and coverage preservation is evidenced; stop for any inventory/pin/body drift, need for product/POM/test changes, or unavailable required validation. No skip mode. Proceed to S2 only under its approved Gateflow entry.

### PA48-S2 — Evidence-only documentation reuse without runtime bypass

- Objective/outcome: complete §4/5 graph; only verified evidence-only follow-ups avoid a redundant full run. Every runtime-sensitive event remains full-required.
- Prerequisite: accepted S1 slice/review evidence. Same four implementation paths, extending rather than rewriting S1's behavior; operational doc becomes the final contract.
- Exact delta: implement classifier, NUL-safe Git projection/diff handling, bounded REST lookup/verifier, full-success-only JSON attestation, resolver, job permissions/conditions/outputs and all associated tests. Add the `classify`/`full-evidence` jobs and wire §5 exactly; preserve full step fingerprints and S1 fast commands. States: `full-required → full-executed` or `eligible-docs → verified-origin → full-reused`; every uncertain reuse transition becomes `full-required`, while invalid resolution is failure, not success.
- Dependencies/artifacts: classifier supplies only decision/identity/provenance IDs; full job supplies the sole packaged JAR and its own reports, then evidence JSON. Resolver waits for all jobs and consumes current or origin JSON plus API/Git verification. No other artifact, workflow, service or cache design.
- Validation: V1–V5, including the three exact hosted scenarios below and base/fork/failure matrices. S2's workflow/policy changes themselves must run full; old PA47 or S1 green is not valid evidence for S2's changed runtime projection/policy.
- Stop/completion: stop rather than broaden exclusions if an allowlisted document is a validator input; stop on ambiguous identity/provenance, changed assertions, missing hosted event evidence or pressure to make runtime full optional. Completion requires all G1–G6 demonstrated, operational contract complete and residuals classified. No slice acceptance, push or external actions are authorized by this plan gate.

Two slices are behavioral, not file/technology splits: first independent feedback without reduced coverage, then precise elimination of redundant evidence-only runs. No third slice or follow-on hardening is needed to deliver the confirmed goal.

## 7. Goal alignment (every decision/slice/validation)

| Decision, slice or validation | Binding mapping and reason |
| --- | --- |
| S1, independent fast jobs, unchanged full-JAR ownership, full commands/fingerprints | G1/G2/G5/G6: short feedback without reduced testing or unsafe build-output reuse. |
| S2, narrow regular-file evidence-doc allowlist, event-local Git diff and unknown-path default-full | G2/G3/G4: avoid cumulative-filter repetition without exempting consumed docs, runtime or CI inputs. |
| Immutable projection, exact base/head/merge identities, bounded successful-origin lookup and resolver | G3/G4: evidence reuse is precise, observable and fail-closed; this is not an execution cache. |
| Explicit draft/ready/synchronize/main/manual/fork semantics; no privileged events | G2/G4: no draft/label/event/permission loophole or optional final runtime validation. |
| Candidate concurrency, independent fast jobs, no full cancellation on docs push | G1/G3/G4/G5: feedback and completed origin evidence survive head advancement. |
| Job conditions, status functions, read-only permissions, artifact-only attestation | Necessary correctness for G2/G4/G6; no repository administration or new platform. |
| Frozen source/POM/XML inventories, complete contract checks, complete smokes/firewall | G1/G6; unit superset is simpler and safer than selectively guessing affected tests. |
| V1 workflow syntax/graph/body preservation | G2/G4/G6: wiring cannot accidentally skip or relocate the full assertions. |
| V2 bounded offline policy/identity/API/report matrix | G2/G3/G4: prove event paths before spending hosted time or pushing. |
| V3 actual unit/contract validation | G1/G5/G6: real fast checks, not a classifier-only green. |
| V4 hosted scenarios A/B/C and V5 final-candidate reconciliation | G1–G6: demonstrate timing, required runtime validation, truthful reuse and preserved coverage. |
| One operational doc; Controller closeout proof and residual ownership | G4/G5: users can act on distinct checks despite unavailable branch protection; no broader design work. |

## 8. Validation commands and expected assertions

### V1 — Static workflow and preservation, before any push

At implementation time run `actionlint .github/workflows/ci.yml` with a locally available trusted actionlint release and record its version/output; no blanket ignores. It must pass parsing, expression contexts, triggers, permissions and shell/YAML structure. `actionlint` is **not installed in this planning environment**: do not claim it ran here or quietly waive it later. No linter/framework is added to the product. If obtaining/running the tool is unavailable, stop before push and report that limitation to the Controller.

Parse YAML with a YAML-1.2-safe loader (or PyYAML `BaseLoader`, not its YAML-1.1 implicit-boolean loader), check graph IDs/output producer IDs against §5, ensure no dependency cycles, assert missing/failed classifier cannot select skip, and assert `always()` resolver explicitly rejects missing/failed/cancelled needs. Verify candidate concurrency and read-only job scopes. Recompute all six `run` hashes in §2 and compare the complete decoded `fast-contracts` steps with the original `contract-regressions`. No altered/unexplained original command is accepted. `git diff --check` must pass.

Plan-gate static validation uses the embedded YAML contract itself: parse it, verify exact triggers/types/jobs/needs/output references/context locations/status guards, walk the dependency DAG and enumerate Boolean/result combinations. This is structural validation of a proposed graph, not actionlint or runtime validation of implemented CI. Reparse the complete current workflow and compile all its embedded Python without running JAR/database probes. Validate the actual implementation again; a valid skeleton cannot certify later edited step bodies.

### V2 — Bounded offline event/path proof (no pushes or runtime suite)

`python3 -B -m unittest discover -s .github/scripts -p 'test_ci_validation.py'` must complete in at most 60 seconds, with network disabled/mocked. Tests use temporary Git repositories under the OS temporary directory and `git -c user.name=… -c user.email=… commit` only inside those disposable fixture repositories, never the actual worktree. Fixture commits are not authorized in this current plan gate. Tests inject REST data and a clock/deadline; they must make no real API calls.

Required cases: each PR activity and both draft states; main/manual always-full; docs-sync with verified origin; a backend/test/migration/POM/wrapper/workflow/script/API/security change full; all unknown paths full; root docs, A4 closeout, PA34/35 plan full; mixed docs/runtime, before=zero/missing, force push, rename/delete/mode/symlink, newline/path-encoding malformed records full. Verify identical projection for allowed-doc addition/modification and differing projection for content/mode/path/dependency/policy changes. Verify exact-base change invalidates reuse even if the projection happens to match. Verify source merge parents and ancestral heads.

Evidence negatives: wrong repo/PR/workflow/job/attempt/SHAs/base/digest; full skipped but resolver green; failed/cancelled/in-progress run; absent/expired/duplicate/oversize/path-traversal artifact; JSON schema/type error; API forbidden/rate-limited/truncated/deadline; unavailable Git object; fork origins; copied attestation from a reused run. Every case must require full or fail resolution, never mint evidence. Run-attempt reexecution and current-run resolver-in-progress must be handled without circular overall-run-success requirements. Missing classifier outputs must schedule full. Full upload failure must not resolve green. Test unit-report missing/extra/duplicate/renamed cases, aggregate count discrepancies, conditional annotations and failures/errors/skips.

### V3 — Real fast layer, then unchanged full validation

At later implementation validation, in a clean disposable checkout of the candidate:

```sh
python3 -B -m unittest discover -s .github/scripts -p 'test_ci_validation.py'
(cd backend && ./mvnw -B -ntp test)
python3 -B .github/scripts/ci_validation.py unit-reports
```

Expect exactly 145/1,304 unit tests, zero failures/errors/skips, Enforcer/module/architecture success, no Failsafe/Testcontainers execution and no packaged JAR dependency. Run the `fast-contracts` job's **exact** current commands from §2/`.github/workflows/ci.yml:3860`–3919 in their existing order and working directories; A1 generates the bundle before A2/A3/A5. Do not abbreviate contract stages or substitute a source scan for execution.

Hosted `full-runtime` remains the complete six-step original runtime contract, with actual fresh Surefire/Failsafe XML showing 145/1,304 and 54/826, all assertions, JAR smoke and firewall successful. Plan gate does not execute Maven/npm, read targets, or claim a new runtime pass.

### V4 — Exact later hosted scenarios and expected results

These are later Controller-authorized hosted validations, not permission to push or manufacture product edits now. Record event/action/draft, run/attempt IDs, tested merge/head/base SHAs, runtime tree, each job's conclusion/start/end times, origin artifact ID, summary and full report totals. Do not make dummy changes to product expectations to produce a scenario; reuse intended implementation changes and Controller-created evidence records.

| Scenario | Candidate/action and expected hosted result |
| --- | --- |
| A — fast-only ordinary evidence iteration | After B has completed green, append a factual validation/review record under eligible flat `docs/reviews/*.md` on the same draft PR and synchronize without changing base. `fast-java` and `fast-contracts` run and succeed; classifier names B's verified origin; `full-runtime` is skipped; `full-evidence` explicitly says reused, with both tested SHAs and the equal runtime-tree digest. The run completes without waiting for/starting a new hour-long suite. Not a draft-only exemption. |
| B — runtime-sensitive requires full | Use S2's actual workflow/helper change on a draft PR synchronize (or initial PR opened). Both fast jobs finish independently before full, with their own results. Classifier says full, `full-runtime` executes every preserved command and succeeds with 1,304/826 zero-error/skip tests, JAR smokes and firewall; current-attempt JSON is uploaded; resolver says executed, exact candidate identities recorded. This proves CI-behavior changes cannot reuse S1/PA47 evidence. |
| C — final closeout documentation follow-up | After A/B green, add the actual PA48 `pa48-…-final-closeout.md` and update Control only; same base, no runtime edit. Classifier can find B directly (A is reused, not a fresh full origin); both fast jobs green, full skipped, resolver names B and identical runtime tree. The newer whole Git head is not reported as having rerun the suite. |

Execution order is B → A → C. Also exercise `workflow_dispatch` for the final runtime candidate when proof is missing or a validation rerun is needed: it always executes full. Ready-for-review is specified/tested offline but **must not be triggered as an external mark-ready action** without user authorization. Base-update/metadata failure/fork/force-push behavior is bounded offline first; real fork creation or deliberate hosted failure injection is not required or authorized. If an intended hosted event/path differs from its offline proof, stop and fix/re-review in scope rather than treating skipped checks as success.

### V5 — Final evidence and write-scope reconciliation

Controller must reconcile final runtime projection, exact base, source/head/tested identity and success origin against the final reviewed candidate. Runtime changes after B invalidate B; execute full again. Evidence-only changes may retain B only under §4/5, with current fast results and resolver green. Keep durable run/job/artifact references in the already-required Gateflow validation/closeout record; expired/deleted proof requires revalidation, not inferred success.

For this gate only: `git diff --check`, read-only tracked diff and non-private untracked enumeration must show no tracked-file modifications and exactly the new plan artifact, apart from pre-existing excluded private state. Recheck the input/workflow hashes and the new plan's single-file existence. No implementation helper/operational doc is created in this gate. Stop immediately afterward.

## 9. Docs decision, risks and open questions

Docs decision: add only the operational CI contract during implementation. Do not edit the architecture design (already aligned), README (some bytes are frozen by tests), existing plans/manifests, product/security specs, Control or reviews without a separately scoped Controller gate. This plan is the only documentation change now. Operational documentation must distinguish fast success, full executed, full reused and full unavailable, and explain the final-candidate obligation and manual full recovery.

| Risk / uncovered area | Classification, owner and destination |
| --- | --- |
| Full origin provenance, diff failure, fork metadata limits, skipped-needs semantics | Covered by later approved S2; CI implementer owns verifier/tests, hosted scenarios and stop-on-mismatch. |
| Artifact expiration/deletion, 20-run/45-second lookup bound, docs push before full completes | Covered by later S2 fallback: run full; CI Controller owns current run evidence. May spend another hour; never weaken proof or invent an unbounded cache. |
| No branch protection/ruleset; writable CI can be changed by an authorized contributor | Requires explicit user decision for repository administration outside PA48; repository owner owns that destination. Controller's Gateflow proof check remains mandatory now; do not claim enforcement against bypassing it. |
| Different candidates may continue running after superseded; hosted unit duration unmeasured here | Covered by S1/S2 observation; CI Controller records actual fast/full timings and hosted minutes in validation artifacts. Do not expand to scheduling/sharding/caching services. Failure to obtain meaningful independent fast feedback blocks acceptance, not coverage reduction. |
| Future validators may consume evidence docs or new CI policy inputs | CI/Backend owner must update classification alongside that future full-sensitive consumer; destination is its owning work unit. Existing consumed plans/A4 closeout are full-sensitive now. |
| Closeout run ID is supplied by dispatch, not literally in Control; no live run requery here | Evidence-custody limit assigned to Controller's later hosted-evidence intake. Do not manufacture an exact observed run claim. It does not block designing policy from current code. |
| Local actionlint unavailable; Git worktree pointer uses Windows paths | CI implementer/Controller owns V1 tooling before push; read-only WSL mapping suffices for this artifact's scope audit. No repo pointer or private-config edit. |
| PA47/PA46 inherited product hardening, capacity, retention and production-readiness limitations | Assigned to their existing Backend/Security/Operations owners and Control destinations, not PA48 slices or added acceptance criteria. |

Blocking product/scope questions: none. The plan chooses exact event, draft, diff, identity, reuse, concurrency and artifact semantics rather than delegating them to implementation. Actionlint and hosted runs are explicitly later execution prerequisites, not fabricated plan-gate results. A contradictory current consumer/provenance assumption is a stop condition for correction/re-review within this goal, not authority to grow the goal.

Why no drift/over-design: use the existing Maven lifecycle and all current commands, two feedback jobs, one conservative classifier, one evidence resolver and one small JSON artifact. No selective Java suite, report/JAR distribution, external store, custom check publisher, branch-rule change or future production gate. Two behavioral slices earn their review cost by keeping an unconditional-full safe intermediate state and then proving only the confirmed redundant-runtime optimization.

## 10. Completion report contract

Plan author reports task label; exactly one changed path and artifact location; verified current jobs/triggers/commands, source/config inventories and local structural checks; S1/S2 behavior summary; tool/evidence limits and residual owners; explicit no other file, commit, push or external mutation; next entry is Controller-owned plan review, **not begun**.

Later slice reports additionally state allowed vs actual files, candidate SHA/base/runtime digest, command exits and actual test counts, workflow/job/artifact identities and executed/reused distinction, fingerprint preservation, docs decision, findings/stop conditions and classified risks/owners. Never label unrun validation as passed. This document makes no gate-acceptance, hosted-green or product-readiness assertion.
