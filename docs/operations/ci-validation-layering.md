# CI validation layering — S2

## Current contract

The `ci` workflow separates feedback, not coverage. It has five jobs:
`classify`, `fast-java`, and `fast-contracts` are independently schedulable;
`full-runtime` needs only `classify`; `full-evidence` waits for all four and
resolves under `always()`. Only verified same-repository PR `synchronize`
evidence-document descendants can reuse full evidence. Every other delivered
event or uncertain classification requires full, including main/manual,
opened/reopened/ready/draft transitions, forks, changed bases and runtime edits.

| Job | Timeout | Responsibility |
| --- | --- | --- |
| `classify` | 5 minutes | Conservative classification, current synthetic-merge identity, read-only bounded provenance lookup. |
| `fast-java` | 25 minutes | Exact toolchains, offline Python helper tests, Maven unit/module checks, exact same-job Surefire inventory. |
| `fast-contracts` | 25 minutes | Existing Node pin and locked A1 toolchain, A1 s3, A2 s3, A3 s3, A4 s2, A5 s1 then A5 s2. |
| `full-runtime` | 180 minutes | Docker, full Maven verify, complete report/security inventories, executable JAR, both JAR smokes and dependency firewall. |
| `full-evidence` | 5 minutes | Require successful classification/fast checks and independently verify current-attempt full execution or the saved full origin. |

Events are manual `workflow_dispatch` (no fast-only input), pushes to `main`,
and `pull_request` activities `opened`, `reopened`, `synchronize`,
`ready_for_review`, `converted_to_draft` on any base branch. Neither push nor PR
has a path filter. GitHub's normal fork/contributor event authorization still
applies; there are no privileged events or repository writes. `edited`/retarget
is deliberately not a trigger in the accepted list: recover a retargeted final
candidate with an authorized manual full dispatch, never infer evidence.

Every checkout uses `actions/checkout@v4`, `${{ github.sha }}` and
`persist-credentials: false`. For PRs this tests the event's synthetic merge,
not a later floating head. Classify/resolution additionally fetch complete
history (`fetch-depth: 0`) for origin-head ancestry, without fetching a historical
synthetic merge. Workflow permission is `contents: read`; only classify and
resolution add `actions: read`, with `GH_TOKEN` only on their API steps.
Upload uses Actions' normal artifact runtime authorization, not a PAT or write token.

## Independence and cancellation

Fast failure cannot suppress a required full run, and full success cannot mask
a fast failure. Failed/missing classifier outputs still schedule full unless
cancelled, but resolution cannot become green from a failed classifier. There
is no fast-before-full finish-order or absolute latency guarantee. A fast green
is not full evidence and full green does not override a red fast check.

There is no workflow concurrency. Only `full-runtime` has:

```yaml
concurrency:
  group: ci-full-${{ github.workflow }}-${{ github.event.pull_request.number || github.ref }}
  cancel-in-progress: true
```

Full candidates for the same PR/ref share a bounded running/pending group;
push and manual events on the same ref also share it. Fast jobs hold no lock.
Cancellation is not instantaneous and scheduling is not FIFO: an older run
arriving late may displace a newer candidate. Cancelled, pending, skipped or
incomplete full work is never accepted evidence. The Controller must reconcile
the final candidate and request an authorized rerun/manual full dispatch if
necessary. Shared hosted capacity remains an observation prerequisite, not
something this dependency graph can guarantee.

## Fast Java commands and report identity

Use the existing Temurin `21.0.13+9.0.LTS` pin, release file
`SEMANTIC_VERSION="21.0.13+9"` / `IMPLEMENTOR="Eclipse Adoptium"`, repository
`.java-version` and Maven wrapper `3.9.9`. The existing Maven cache is a
dependency cache only, keyed by `backend/pom.xml`; it contains no restored
`target`, test reports or executable JAR.

From a workspace without `backend/target`, with that JDK on `PATH` and
`JAVA_HOME` set, run in this order:

```sh
python3 -B -m unittest discover -s .github/scripts -p 'test_ci_validation.py'
test ! -e backend/target
export CI_UNIT_STARTED_NS="$(date +%s%N)"
(cd backend && ./mvnw -B -ntp test)
python3 -B .github/scripts/ci_validation.py unit-reports
```

The workflow performs the same freshness check from `backend` and records
`CI_UNIT_STARTED_NS` through `GITHUB_ENV` immediately before Maven. Do not reuse
an old target tree or invent a start time for old reports. If a local target
already exists, use an appropriately prepared fresh workspace; the helper
does not delete build output. Missing/invalid/future start times, old/future XML
timestamps, symlinks and unexpected XML paths fail closed. The timestamp is a
same-job freshness guard, not a cross-run proof or an attestation.

The helper derives fully qualified class names and unique method names from
`backend/src/test/java`, excluding `*IT.java`, using the accepted
`@Test` followed by optional `public`, `void`, method-name convention. Exactly
177 classes / 1,532 methods are the current contract. A changed inventory requires an
explicitly reviewed contract change, not an automatic count update. Conditional,
disabled, parameterized, repeated, dynamic and nested test annotations and
unsupported `@Test` conventions fail. Reports must have exactly the expected
`TEST-<fully-qualified-class>.xml` paths, suite names, counts and unique
class/testcase pairs, with zero failures/errors/skips, including testcase
children. Missing, additional, renamed, duplicate, malformed or nested reports
and cases fail. Helper fixtures use only the Python standard library and mock
socket connection/DNS entry points to reject network access.

`test` runs Enforcer, compilation, unit/module/architecture checks and Surefire;
it does not package, run Failsafe, invoke Docker/Testcontainers or need a full
JAR. Fast reports never become inputs to `full-runtime`.

## Full and contract ownership

Full retains its original backend working directory, runner, JDK/Maven/cache
pins and six unchanged command bodies:

1. Exact toolchain assertions.
2. `docker info`.
3. `./mvnw -B -ntp -Pcontainer-smoke verify`.
4. Complete container/report/source/POM/security assertions: 177/1,532 Surefire,
   69/984 Failsafe, exactly 69 POM includes, zero failures/errors/skips, all
   existing migration, no-leak, HikariPool and other guards.
5. Default and opt-in web executable-JAR smokes.
6. Production-JAR dependency firewall, packaged-resource and migration checks.

Only full produces/consumes its executable JAR, compiled classes, complete
reports and smoke/firewall outputs. There is no fast/full JAR or report
upload/download or generated-target cache. The contract job likewise keeps
A1's generated bundle job-local; all existing A1–A5 commands, working
directories and pins are preserved, including both A5 stages in their original
order. See `.github/workflows/ci.yml` for their complete arguments.

## Evidence-only reuse

The only excludable paths are regular `100644 blob` files matching these exact
Python `re.fullmatch` expressions:

```text
docs/gateflow/project-execution-control\.md
docs/reviews/[A-Za-z0-9_.-]+\.md
docs/gateflow/pa[0-9]+-[a-z0-9-]+-final-closeout\.md
```

No broad docs exemption exists. Plans, implementation artifacts, operations,
architecture, A4 closeout, consumed PA34/PA35 plans, workflow/helper/test files
and all unknown files remain runtime-sensitive. Malformed UTF-8, control bytes,
traversal, backslashes, nested allowlist names, deletions, renames and mode/type
changes require full. Future consumers of an excluded document must update the
policy in the same owning change; do not weaken that consumer's tests.

Discovery first binds the current workflow ID from current run metadata, then
examines at most the latest 20 successful completed PR runs in one bounded page.
This is an intentional search window (older runs are not followed); incomplete
pages within that window, jobs/artifact pagination or ambiguity require full.
The entire lookup is bounded to 45 seconds, including a CLI wall-clock alarm.
All requests are GETs through Python's standard library. Artifact redirects
must be HTTPS; repository authorization is never forwarded to artifact storage.

An origin must belong to the same repository/workflow/path/PR and exact base,
be an older completed-success run with the exact successful attempt and exactly
one successful `full-runtime` job, and have one live attempt-qualified artifact.
Discovery, latest run, attempt, job, artifact association, strict JSON record,
workflow blob and inventory must agree. API head is the PR head, not the tested
synthetic merge. A reused/skipped full job cannot create a new full origin.

The recorded origin PR head must exist as an ancestor of the current event head.
Only a nonempty `git diff --raw -z --no-renames origin_head..current_head --`
of allowlisted additions/modifications qualifies; Git uses full-length object
IDs through `core.abbrev=40`. There is no PR `before` dependency and no base-to-head
substitute. Current synthetic merge parents must exactly match event base/head.

Runtime identity is SHA256 of `pa48-runtime-v1\0` followed by the raw NUL-ended
`git ls-tree -r -z --full-tree` records in Git order, omitting only the exact
allowlisted regular docs. Compare the current event merge's identity to the
authenticated origin's digest only after all provenance/base/head/diff checks.
The historical merge is an audit SHA: it is not fetched, projected or required
to remain available. Equal projection does not freeze the hosted environment.

## Publication, resolution and recovery

After the unchanged firewall, `attest` independently checks actual HEAD against
`GITHUB_SHA`, reads PR merge parents from the commit object (also safe for a
depth-one full checkout), recomputes identity, and writes only
`${RUNNER_TEMP}/pa48-full-evidence/evidence.json`. `pa48-full-v1` records numeric
repository/run/attempt, `full-runtime`, workflow path/blob, event/action/PR,
tested/head/base identities, runtime-tree digest and 177/1532/69/984 inventory.
There is no self-invented artifact ID. Upload v4 publishes exactly that JSON as
`pa48-full-evidence-${{ github.run_id }}-${{ github.run_attempt }}` with 30-day
retention, missing-file error and no overwrite. Upload failure fails full.
No JAR, classes, report, generated bundle or cache crosses jobs.

Downloads are limited to 64 KiB. ZIP parsing is in memory, accepts only one
regular `evidence.json` up to 16 KiB, and rejects extra/duplicate/path/symlink
entries, corrupt data, duplicate JSON keys, unexpected fields and wrong types.

| State | Meaning / recovery |
| --- | --- |
| Fast success | Independently useful feedback, not full proof. |
| `FULL EXECUTED` | Classifier and both fast jobs succeeded; this attempt's successful full job and uploaded record were verified while the resolver's run may still be in progress. |
| `FULL REUSED` | Both fast jobs/classifier succeeded, full was skipped, and saved origin run/attempt/job/artifact, base/ancestry/docs diff and current digest were independently reverified. Summary discloses original and current tested SHAs. |
| Full unavailable at classification | No usable origin, API/ZIP/Git mismatch, timeout, missing/expired evidence or uncertainty: run full, with no reuse IDs. |
| Proof lost after classification / failed needs | Resolution fails, never manufactures late green. Obtain authorized full recovery and reconcile the final candidate. |

Use an authorized manual dispatch on the intended ref for deterministic full
recovery, expired/deleted evidence, retargeting or environment revalidation.
Rerunning a synchronize event may legitimately reuse again, so is not a force-full
switch. Reused runs never publish a replacement origin. Do not infer green from
overall current-run success: the resolver itself is still running. Inspect the
reported current tested SHA as well as the chosen ref if it can move.

## Gateflow intake

PA57 enrolls direct-authorization coverage in the existing jobs without changing the DAG, timeouts, evidence schema or reuse rules. Its required current inventories are 184/1588 unit and 73/1024 native classes/methods (257/2612 combined), 2613 annotation lines and 73 POM includes. Historical PA52/PA51 inventories remain reconstructed predecessor evidence rather than current counts. The two packaged web error-path boots each add eleven direct-route probes; an unavailable-verifier 503 does not substitute for Available-verifier full-filter-chain tests. Local completion requires exact fresh source/CI/POM/XML equality, owner transaction/role/concurrency/rollback evidence and the existing firewall, not only these declared targets.

Local S2 validation is not hosted-green evidence or slice acceptance. Next comes
Controller intake and independent S2 code review. Later authorized hosted B→A→C
must observe runtime-sensitive full execution, eligible docs reuse, and runtime
change returning to full, plus independently visible fast checks, actual timings,
inventories, smokes, firewall, publication and proof-loss recovery. Scheduling,
API envelopes, artifact delivery and cancellations remain unrun locally. Do not
run the hour-long full suite merely to document this policy. Controller owns
final-candidate reconciliation; repository administration and inherited product
limits retain their existing owners. Architecture/README/product contracts are
unchanged. No commit/push/PR/merge/approval/ready/reviewer/comment is authorized.

## PA58 Validation Boundary — 2026-12-31

PA58 enrolls exactly 192 unit classes/1652 methods and 77 native classes/1064 methods: 269 classes/2716 methods, 2717 annotation lines, 77 Failsafe includes and 331 test Java files. Source, workflow method sets, POM, fresh XML and provenance must agree. Historical PA57 and older inventories remain reconstructed through hash-checked inverse hunks, not replaced with current totals.

Fast feedback uses the accepted plan's affected event/owner/web/architecture selection and `.github/scripts/test_ci_validation.py`. Native feedback requires actual `postgres:16`, all 24 migrations and the existing restricted four-role login; capture image identity, container identity, `server_version_num`, commands, exits, timestamps and fresh report hashes. The sentinel `-Dtest=__PA58_NATIVE_ONLY__ -Dsurefire.failIfNoSpecifiedTests=false` is usable only after proving zero fresh Surefire executions and exactly the selected Failsafe method. It does not permit skipped native tests or mocked database evidence. Shared owner/transaction/filter changes additionally require the plan's adjacent native and packaged-route proofs.

Run the accepted command `export CI_UNIT_STARTED_NS="$(date +%s%N)"` followed by `(cd backend && ./mvnw -B -ntp -Pcontainer-smoke clean verify)` only on final candidate bytes after fixes and independent review. This implementation continuation defers that run; focused results are not full-suite acceptance. Changed production/test/CI/helper bytes invalidate affected evidence. Controller owns scope validation, independent A/B review, final-byte clean full and exact-head hosted evidence. Production verifier trust, D10 keys and Q28 scheduling remain Security/IVR/Metering/Operations responsibilities.
