# CI validation layering — S1

## Current contract

S1 separates feedback, not coverage. The `ci` workflow has exactly three
independently schedulable jobs. Full validation is unconditional for every
delivered event, including documentation-only and draft PR updates. S2 evidence
reuse is **not implemented**: there is no classifier, attestation, resolver,
cross-run lookup or artifact transfer.

| Job | Timeout | Responsibility |
| --- | --- | --- |
| `fast-java` | 25 minutes | Exact toolchains, offline Python helper tests, Maven unit/module checks, exact same-job Surefire inventory. |
| `fast-contracts` | 25 minutes | Existing Node pin and locked A1 toolchain, A1 s3, A2 s3, A3 s3, A4 s2, A5 s1 then A5 s2. |
| `full-runtime` | 90 minutes | Docker, full Maven verify, complete report/security inventories, executable JAR, both JAR smokes and dependency firewall. |

Events are manual `workflow_dispatch` (no fast-only input), pushes to `main`,
and `pull_request` activities `opened`, `reopened`, `synchronize`,
`ready_for_review`, `converted_to_draft` on any base branch. Neither push nor PR
has a path filter. GitHub's normal fork/contributor event authorization still
applies; S1 does not add privileged events or repository writes.

Every checkout uses `actions/checkout@v4`, `${{ github.sha }}` and
`persist-credentials: false`. For PRs this tests the event's synthetic merge,
not a later floating head. Permissions remain `contents: read`.

## Independence and cancellation

No job has `needs`; fast failure cannot suppress full, and full success cannot
mask a fast failure. There is no fast-before-full finish-order or absolute
latency guarantee. Interpret all three conclusions separately; a fast green is
not full evidence and full green does not override a red fast check.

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
145 classes / 1,304 methods are frozen for PA48. A changed inventory requires an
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
4. Complete container/report/source/POM/security assertions: 145/1,304 Surefire,
   54/826 Failsafe, exactly 54 POM includes, zero failures/errors/skips, all
   existing migration, no-leak, HikariPool and other guards.
5. Default and opt-in web executable-JAR smokes.
6. Production-JAR dependency firewall, packaged-resource and migration checks.

Only full produces/consumes its executable JAR, compiled classes, complete
reports and smoke/firewall outputs. There is no fast/full JAR or report
upload/download or generated-target cache. The contract job likewise keeps
A1's generated bundle job-local; all existing A1–A5 commands, working
directories and pins are preserved, including both A5 stages in their original
order. See `.github/workflows/ci.yml` for their complete arguments.

## Gateflow intake

S1 implementation validation is not hosted-green evidence or slice acceptance.
Next comes Controller intake and independent code review. Under a later
authorized PR gate, record separately observable fast results, the exact
candidate SHA and actual complete hosted full success, inventories, both smokes
and firewall. Do not run the hour-long full suite locally merely to document
this layering change. S2 requires a separate approved gate; documentation-only
reuse and final closeout are not delivered by S1. Architecture/README/product
contracts remain unchanged; this operational document describes only the
current implemented intermediate behavior.
