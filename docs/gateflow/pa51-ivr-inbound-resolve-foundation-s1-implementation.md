# PA51 S1 implementation and validation

Runtime/task: `pa51-inbound-resolve-s1-impl-retry3-gpt-20261218-01`.
Work unit: `PA51-ivr-inbound-resolve-foundation`; accepted S1 only.
Starting and final HEAD: `d2d163e6f66ed64e9fd3aaa63e2a960e488a896c`.
Date: 2026-12-18, Asia/Shanghai. Gate remains implementation; this artifact does not enter code review or approve deployment.

## Outcome and implementation

**Implementation authored; mandatory full acceptance BLOCKED.** All 112 accepted implementation paths are present, with this report as the sole additional path. This is not a green implementation acceptance, review entry, readiness or deployment claim. PostgreSQL16/Docker/JVM capabilities work; the blockers are two unchanged fixtures excluded by the closed accepted allowlist, not external runner failures. No bypass, synthetic passing XML, provider/database substitution, weakened assertion or scope expansion is used.

### Scope blockers requiring Controller action

- **PA51-S1-B1 — PA50 fixture:** `backend/src/test/java/com/onecall/archtests/container/CustomerOutboundCallTaskFixture.java:33` starts explicitly at22 then expects one unbounded migration. V023 and required V024 correctly execute two migrations. `CustomerOutboundCallTasksIT`, `CustomerOutboundCallTaskConcurrencyIT` and `CustomerOutboundCallTaskCancellationIT` fail setup. The accepted plan explicitly excluded direct changes to this fixture and only permits changing the shared fixture's null-target default; explicit22 must remain22. Its raw SHA256 remains `f6e5a1b58903346bf1dcc3a26a9eeeff14b374e94f18eb1d0730e962e092985c`.
- **PA51-S1-B2 — Operations ERROR filter fixture:** `backend/src/test/java/com/onecall/archtests/container/OperationsOrderReadFixture.java:147` pins exactly `errorWitnessRegistration` and `operationsErrorBoundaryFilterRegistration`. The required PA51 `ivrBoundaryFilterRegistration` is an additional ERROR registration, so `OperationsOrdersReadIT` and `OperationsOrderReadRoleLeastPrivilegeIT` fail setup. Removing required IVR ERROR handling or concealing the bean would be a behavioral regression, not a fixture fix.

Both paths are outside the112-path allowlist and their normalized bytes equal HEAD. Controller owns a bounded accepted-plan amendment authorizing those two fixture updates, followed by Backend/QA rerunning PA50, Operations orders, unfiltered container verify and the complete actual CI inventory/probes. Stop here at implementation; do not request reviewers or mark ready.

The exact POST resolve route uses dedicated IVR verification before closed JSON/header binding. Missing, ambiguous or unavailable verification fails closed. Trusted line facts provide caller/access/node/entry/service identity; no customer/employee bearer or spoofed body/header fallback exists. The request preserves opaque code points, rejects malformed UTF-8, duplicate keys, unknown/null/coerced fields, trailing tokens and oversized bodies. Internal authenticated dial projection alone can include the decrypted task callee; ordinary snapshots, audit and Outbox exclude it. Problems and error dispatch are sanitized with no-store headers.

The IVR owner holds the bounded READ COMMITTED transaction, verifies catalog credentials at startup and every transaction, and passes connection/login/PID/txid witnesses to MANDATORY subject and entitlement owners. Each owner switches to its literal role and restores ivr_role. Fresh trusted resolution reuses or creates only an unowned/unverified IVR subject/binding. Exact identity/fingerprint replay precedes mutable policy and effects; replay uses stored encrypted results without renewal, resealing, housekeeping or another reservation. Callerless resolution atomically writes real terminal parents and REJECT/CALLER_UNTRUSTED, with no synthetic caller/account/subject.

The ordered selector implements all seven actions. Caller/number/subject/session/call/organization/membership/account/task/balance locking follows the accepted order, with a single bounded full identity restart when discovery changes. Database time after waits controls expiry and conditional claim. A dial requires task claim, reciprocal call link, the same selected balance reservation, immutable decision, registered claim Outbox fact and SERVICE audit in one transaction. Expected claim/link/reservation failures roll back only tentative savepoint effects and reread the same task/current call once; technical faults roll back the whole transaction. Uncertain commit performs one read-only reconciliation with no mutation retry. The codec verifies purpose, exact canonical projection, identity, row metadata/hash, enums/reasons/no-dial reservation shape and encrypted-only dial callee; temporary buffers and sensitive toString values are redacted/cleared.

## V024 and immutable predecessors

`V024__ivr_callerless_rejected_call.sql` equals the accepted plan SQL fence exactly: 529 bytes, 13 LF lines, SHA256 `5e2f224d9bbae17532e4722fc08fdd31e2269e57d345c680202f64e4eb8ae006`, Flyway signed line CRC32 `-286515914` (unsigned `4008451382`). Only the three call caller nullabilities and two validated checks change. There is no ACL, role, table, function, index, trigger or ownership delta. All 23 predecessor migrations match their intake raw SHA256 bytes; their LF Git/plan hashes and Flyway checksums also match. The checkout contains CRLF predecessors, so raw intake equality and LF Git equality are recorded separately, without rewriting any predecessor.

PostgreSQL16 evidence covers fresh24, V023→V024 with five historical call statuses, exact history tuple/checksum, repeated migration, every partial-null combination, non-null format/terminal/party protections, complete old catalog equality, role privileges, foreign parents and injected migration rollback.

## Tests, documentation and historical/current lockstep

The13 new classes retain the exact94 accepted method names: nine unit/web/architecture classes×6 and four PostgreSQL classes×10. Multiple behavioral cases execute inside those methods; no extra/disabled/conditional/parameterized methods or skip-if-no-Docker path is added. Production-context tests include all seven actions, no fake account, encrypted dial privacy, same-mask changed identity, all immutable replay fields, restart, both cooperating writer serial orders, observed PostgreSQL waits and expiry crossing, savepoint versus whole rollback, statement timeout, credential drift, reservation reuse/integrity and uncertain-commit reconciliation. Real servlet HTTP tests compose the resolve controller/filter with the catch-all customer filter and production database service for trusted dial and callerless replay.

Current source inventory is 419 production Java +27 resources=446 main files;291 test Java;168 Surefire classes/1478 methods +65 Failsafe classes/944 methods=233 classes/2422 methods;2423 annotation lines;65 explicit POM IT includes. The2328 historical method identities are unchanged (SHA256 `581917cd59cf0196c468a9562bcbc339253bf65f71efbd2d9cbe947e34de0bf6`). Removing the27 new main files and applying only the six finite strict inverses reconstructs the independently pinned419-file predecessor manifest SHA256 `4efa8c18303939f9828c4bc9575ad64fc17ba77a10882cf2032a874e9e37cd71`. Current literals advance while all historical hashes/inventory chains remain pinned; missing/duplicated/altered inverse hunks and outside-hunk predecessor tampering are rejected.

Docs14 contains only directly necessary call-record/callerless-origin errata. PA25 changes only the V024 history tuple/count; its four slots, twelve-edge graph and452 ACL oracle remain unchanged. README and runbook have bounded current PA51 sections covering feature flags/credentials/provider prerequisites, migration/application rollback, replay/privacy, residual owners, exact R6 scan and R7 sequencing. Old overlays are preserved. OpenAPI and other canonical design assets are unchanged.

## Validation commands, exits and report totals

All Maven commands below run from `backend` with `JAVA_HOME=/opt/jdk21` and native Linux Java21/Maven3.9.9/Node22 on PATH. Full suites have no240-second cap. Evidence directory is `/tmp/pa51-retry3-evidence`; raw logs and disposable probe outputs are local supplemental evidence, not a hosted-CI claim. Diagnostic failed/interrupted runs remain visible; only successful final runs satisfy acceptance.

- `actual-firewall`: `bash -euo pipefail /tmp/pa51-retry3-evidence/firewall.sh` (cwd `backend`), exit **0**, 9.492s; log `actual-firewall.log`.
- `actual-jar-smokes`: `bash -euo pipefail /tmp/pa51-retry3-evidence/jar-smokes.sh` (cwd `backend`), exit **0**, 13.593s; log `actual-jar-smokes.log`.
- `frozen-inverse-method`: `./mvnw -B -ntp -Dtest=IvrInboundResolveBoundaryTests -Pcontainer-smoke -Dit.test=OperationsIvrSessionReadsIT#postgres16UsesExactlyFrozenEighteenMigrations verify` (cwd `backend`), exit **0**, 105.371s; log `frozen-inverse-method.log`.
  Aggregate summaries in this invocation: 6/0/0/0 tests/failures/errors/skips; 1/0/0/0 tests/failures/errors/skips.
- `final-clean-unit`: `./mvnw -B -ntp clean test` (cwd `backend`), exit **0**, 412.737s; log `final-clean-unit.log`.
  Aggregate summaries in this invocation: 1478/0/0/0 tests/failures/errors/skips.
- `final-fresh-unit`: `python3 -B .github/scripts/ci_validation.py unit-reports` (cwd `.`), exit **0**, 1.828s; log `final-fresh-unit.log`.
- `final-helper`: `python3 -B -m unittest discover -s .github/scripts -p test_ci_validation.py` (cwd `.`), exit **0**, 1.931s; log `final-helper.log`.
- `focused-unit`: `./mvnw -B -ntp -Dtest=IvrInboundResolveWebTests,IvrInboundResolveConfigurationTests,IvrInboundResolveBoundaryTests,IvrInboundResolveServiceTests,IvrInboundResolveSemanticsTests,IvrInboundDecisionCodecTests,JooqIvrInboundResolveRepositoryTests,IvrSubjectIdentityTests,IvrCallUsageReservationTests test` (cwd `backend`), exit **0**, 95.07s; log `focused-unit.log`.
  Aggregate summaries in this invocation: 54/0/0/0 tests/failures/errors/skips.
- `pa50-unit`: `./mvnw -B -ntp -Dtest=ModuleBoundaryTests,CustomerOutboundCallTaskBoundaryTests,CustomerOutboundCallTasksWebTests,CustomerOutboundCallTaskConfigurationTests,CustomerOutboundCallTaskServiceTests,JooqOutboundCallTaskRepositoryTests,OutboundCallTaskSemanticsTests test` (cwd `backend`), exit **0**, 59.903s; log `pa50-unit.log`.
  Aggregate summaries in this invocation: 57/0/0/0 tests/failures/errors/skips.
- `pa51-container`: `./mvnw -B -ntp -Pcontainer-smoke -Dit.test=IvrInboundResolveIT,IvrInboundResolveConcurrencyIT,IvrInboundResolveRollbackIT,IvrCallerlessRejectedCallSchemaIT verify` (cwd `backend`), exit **0**, 1072.618s; log `pa51-container.log`.
  Aggregate summaries in this invocation: 1478/0/0/0 tests/failures/errors/skips; 40/0/0/0 tests/failures/errors/skips.
- `pa50-container`: `./mvnw -B -ntp -Pcontainer-smoke -Dit.test=CustomerOutboundCallTasksIT,CustomerOutboundCallTaskConcurrencyIT,CustomerOutboundCallTaskCancellationIT,OutboundTaskCancelIdentitySchemaIT verify` (cwd `backend`), exit **1**, 510.856s; log `pa50-container.log`.
  Aggregate summaries in this invocation: 1478/0/0/0 tests/failures/errors/skips; 15/0/3/0 tests/failures/errors/skips.
- `frozen-inverse-method-diagnostic`: `./mvnw -B -ntp -Dtest=IvrInboundResolveBoundaryTests -Pcontainer-smoke -Dit.test=OperationsIvrSessionReadsIT#postgres16UsesExactlyFrozenEighteenMigrations verify` (cwd `backend`), exit **1**, 108.322s; log `frozen-inverse-method-diagnostic.log`.
  Aggregate summaries in this invocation: 6/0/0/0 tests/failures/errors/skips; 1/1/0/0 tests/failures/errors/skips.
- `actual-inventory`: `bash -euo pipefail /tmp/pa51-retry3-evidence/inventory.sh` (cwd `backend`), exit **1**, 0.366s; log `actual-inventory.log`.
- `inventory-probes`: `python3 -B /tmp/pa51-retry3-evidence/run_inventory_probes.py` (cwd `.`), exit **0**, 13.525s; log `inventory-probes.log`.
- `corrected-lockstep-container`: `./mvnw -B -ntp -Dtest=IvrInboundResolveBoundaryTests,OperationsIvrSessionReadBoundaryTests -Pcontainer-smoke -Dit.test=CustomerEvidenceReadPrivilegeIT,EvidenceRoleIvrAssociationAclIT,OperationsActivationReadsIT,OperationsIvrSessionReadsIT,OperationsCatalogVersionRoleLeastPrivilegeIT,OperationsTrialPolicyDraftSchemaIT verify` (cwd `backend`), exit **1**, 1328.763s; log `corrected-lockstep-container.log`.
  Aggregate summaries in this invocation: 14/0/0/0 tests/failures/errors/skips; 90/1/0/0 tests/failures/errors/skips.
- `actual-current-jar-smokes`: `bash -euo pipefail /tmp/pa51-retry3-evidence/jar-smokes.sh` (cwd `backend`), exit **0**, 12.288s; log `actual-current-jar-smokes.log`.
- `actual-current-firewall`: `bash -euo pipefail /tmp/pa51-retry3-evidence/firewall.sh` (cwd `backend`), exit **0**, 8.983s; log `actual-current-firewall.log`.
- `scope-final-preartifact`: `python3 -B /tmp/pa51-retry3-evidence/scope-proof.py` (cwd `.`), exit **0**, 4.546s; log `scope-final-preartifact.log`.
- `schema-independent`: `./mvnw -B -ntp -Pcontainer-smoke -Dit.test=IvrCallerlessRejectedCallSchemaIT verify` (cwd `backend`), exit **0**, 462.546s; log `schema-independent.log`.
  Aggregate summaries in this invocation: 1478/0/0/0 tests/failures/errors/skips; 10/0/0/0 tests/failures/errors/skips.
- `lockstep-boundaries`: `./mvnw -B -ntp -Dtest=IvrInboundResolveBoundaryTests,CustomerOutboundCallTaskBoundaryTests,CustomerCatalogOfferReadAclBoundaryTests,CustomerBusinessNumberBoundaryTests,CustomerSubjectDetailBoundaryTests,CustomerEvidenceBoundaryTests,EvidenceRoleIvrAssociationAclBoundaryTests,OperationsIvrSessionReadBoundaryTests,OperationsTrialPolicyWriteBoundaryTests,OperationsAuditReadBoundaryTests,OperationsTrialPolicyReadBoundaryTests,OperationsCatalogDraftBoundaryTests,OperationsCatalogVersionBoundaryTests,OperationsLifecycleBoundaryTests,OperationsActivationReadBoundaryTests,CustomerSubjectActivationBoundaryTests,CustomerSubjectClaimBoundaryTests,CustomerOrderReadBoundaryTests,CustomerOrderCreationBoundaryTests test` (cwd `backend`), exit **0**, 50.005s; log `lockstep-boundaries.log`.
  Aggregate summaries in this invocation: 127/0/0/0 tests/failures/errors/skips.
- `clean-unfiltered-unit`: `./mvnw -B -ntp clean test` (cwd `backend`), exit **0**, 410.665s; log `clean-unfiltered-unit.log`.
  Aggregate summaries in this invocation: 1478/0/0/0 tests/failures/errors/skips.
- `fresh-unit-reports`: `python3 -B .github/scripts/ci_validation.py unit-reports` (cwd `.`), exit **0**, 1.679s; log `fresh-unit-reports.log`.
- `unfiltered-container-verify`: `./mvnw -B -ntp -Pcontainer-smoke verify` (cwd `backend`), exit **1**, 5473.759s; log `unfiltered-container-verify.log`.
  Aggregate summaries in this invocation: 1478/0/0/0 tests/failures/errors/skips; 902/15/5/0 tests/failures/errors/skips.

### Outcome reconciliation

- The accepted PA51 container command passes all40 PostgreSQL methods (schema10, behavior10, concurrency10, rollback10), with1478 unfiltered unit methods also passing in that invocation. All40 PA51 ITs pass again in the full unfiltered verify. The focused PA51 unit/web/architecture suite passes54 methods. PA50 unit/module focus passes57 methods; V023 schema passes12.
- The unfiltered `./mvnw -B -ntp -Pcontainer-smoke verify` ran without an artificial cap for5473.759s and exited1. Maven reports902 tests/15 failures/5 setup errors/0 skips. The65 saved Failsafe XML files encode the five setup errors as class-level failure pseudocases, hence902 declared tests/20 XML failures/0 XML errors/0 skips. There are897 named method identities plus five unnamed setup pseudocases;47 registered methods never execute (944-47=897, then+5=902). Do not confuse the aggregate902 with the required944.
- Fifteen ordinary full-run failures in six allowlisted migration/history/inverse tests were corrected within their exact plan rows. The corrected90-method six-class focused rerun passed89 and failed one remaining historical inverse ordering assertion. Its five other classes pass66/66; `OperationsIvrSessionReadsIT` passed23/24. The subsequent exact frozen-inverse rerun and final clean unit outcomes are listed separately below; no historical hash was repinned. Current bytes cross the strict PA51 inverse before the older PA50/S3 projection; disposable already-frozen copies do not cross a current inverse again.
- The first post-full actual inventory execution exposed a missing `hashlib` import. The workflow import and its **current decoded body** pin were corrected; none of the historical predecessor pins changed. Current actual extracted inventory instead rejects authentic reports with `wrong aggregate test inventory`, as expected from the five setup failures. This is still exit1, not a passed gate.
- The complete actual extracted inventory body executes in a disposable checkout with authentic saved XML, then exposes its already-computed registries for an independent static comparison. **source=CI method identities and CI=POM audience pass:**168/1478 units,65/944 ITs,65 explicit includes. The source=CI=POM=XML equality is **not established**, because authentic full XML lacks47 methods. This static witness does not bypass or replace the full failing CI gate.
- Actual inventory mutation harness executes28 probes. Both unmodified positive controls are red on the real report gap. All negative mutations reject, including both report families' count/missing/extra/duplicate/renamed/misclassified/skipped/failure/error/count-correct substitution, source/POM identity mutations and live1478 literal/message probes. **Report-negative sensitivity remains inconclusive without a green control.** The live literal/message helper mutations independently fail their current helper suite; no passing XML was fabricated.
- Actual packaged JAR HTTP smokes pass420 probes,210 each for default and custom ERROR paths. Resolve defaults fail closed503; spoof/bearer inputs do not bypass verification; aliases/method/path variants remain404. The actual firewall passes its116 preserved adversarial probes; eight disposable packaged-migration/provider tamper cases show control0, six negative1 and restored-control0. The new verifier attack is a real compiled permissive provider inserted into the JAR, not a filename-only fake.

### Other required commands and evidence

All commands use the native PATH documented above. OpenAPI commands run from `api/openapi`: `npm ci` exit0 and `npm run check:s3` exit0. The canonical49 operations/surface matrix has no drift. Commands below are exact current CI fast-contract invocations; all exit0 (not a rewrite of historical failed acceptance records):

- A2 s3:

```bash
node protocol/ivr/validate.mjs --stage s3 \
  --model protocol/ivr/v1/ivr-protocol-v1.json \
  --fixtures protocol/ivr/v1/fixtures \
  --spec docs/16-production-ivr-protocol-spec.md \
  --a1-bundle tmp/openapi-client/onecall-v1.bundle.json \
  --a0 docs/14-production-data-model-and-flyway-schema-spec.md
```
Exit 0.

- A3 s3:

```bash
node security/validate.mjs --stage s3 \
  --model security/v1/security-design-v1.json \
  --fixtures security/v1/fixtures \
  --spec docs/17-production-security-design-spec.md \
  --a1-bundle tmp/openapi-client/onecall-v1.bundle.json \
  --a0 docs/14-production-data-model-and-flyway-schema-spec.md \
  --a2-model protocol/ivr/v1/ivr-protocol-v1.json \
  --a2-fixtures protocol/ivr/v1/fixtures
```
Exit 0.

- A4 s2:

```bash
node deployment/capacity/validate.mjs --stage s2 \
  --template deployment/capacity/inputs.template.json \
  --fixtures deployment/capacity/fixtures
```
Exit 0.

- A5 s1:

```bash
node acceptance/validate.mjs --stage s1 \
  --matrix acceptance/v1/acceptance-matrix-v1.json \
  --doc docs/19-production-acceptance-matrix.md \
  --fixtures acceptance/fixtures \
  --a0 docs/14-production-data-model-and-flyway-schema-spec.md \
  --a1-bundle tmp/openapi-client/onecall-v1.bundle.json \
  --a2-model protocol/ivr/v1/ivr-protocol-v1.json \
  --a2-fixtures protocol/ivr/v1/fixtures \
  --a3-model security/v1/security-design-v1.json \
  --a3-fixtures security/v1/fixtures \
  --a4-calc deployment/capacity/calc.mjs \
  --a4-fixtures deployment/capacity/fixtures
```
Exit 0.

- A5 s2:

```bash
node acceptance/validate.mjs --stage s2 \
  --matrix acceptance/v1/acceptance-matrix-v1.json \
  --doc docs/19-production-acceptance-matrix.md \
  --fixtures acceptance/fixtures \
  --a0 docs/14-production-data-model-and-flyway-schema-spec.md \
  --a1-bundle tmp/openapi-client/onecall-v1.bundle.json \
  --a2-model protocol/ivr/v1/ivr-protocol-v1.json \
  --a2-fixtures protocol/ivr/v1/fixtures \
  --a3-model security/v1/security-design-v1.json \
  --a3-fixtures security/v1/fixtures \
  --a4-calc deployment/capacity/calc.mjs \
  --a4-fixtures deployment/capacity/fixtures \
  --check-doc-links
```
Exit 0.

The91-test offline helper suite runs with `python3 -B -m unittest discover -s .github/scripts -p test_ci_validation.py`; the final result is recorded in the final validation rows. Native `java -version`, `./mvnw -version`, `node --version`, `docker version` each exit0: Temurin21.0.13+9, Maven wrapper3.9.9, Node22.23.4, Docker29.1.3. Testcontainers runs actual PostgreSQL16.16, not an alternate provider.

Git preflight: `bash /tmp/pa51-retry3-evidence/git-preflight.sh` exit0 with the supplied exact GIT_DIR/GIT_WORK_TREE; each missing-environment and mismatched-worktree negative exits1. `git diff --cached --quiet` exits0; HEAD remains the starting commit. Scope checker command `python3 -B /tmp/pa51-retry3-evidence/scope-proof.py` verifies all112 paths, exact SQL and all23 predecessor raw hashes, with the artifact as the only additional allowed path. `git diff --check` must exit0 (line-ending warnings are not whitespace errors). No metadata repair occurs.

Diagnostic attempts remain in raw logs and command records rather than being relabeled green. Initial supplemental firewall ZIP mutation encountered `BadZipFile` from mutating a reused Python ZipInfo; the disposable evidence harness was corrected to copy ZipInfo before mutation, with no production/source gate change. The complete real workflow block exceeds Linux's single-argument limit, so it is extracted byte-for-byte to a script file and invoked via `bash -euo pipefail <file>`, not truncated into a reduced acceptance script.

### Durable identities and final report families

- Final frozen-inverse-method: exit0, 105.371s; summaries 6/0/0/0; 1/0/0/0.
- Final final-clean-unit: exit0, 412.737s; summaries 1478/0/0/0.
- Final final-fresh-unit: exit0, 1.828s; summaries unit-reports: 168 classes / 1478 methods; failures=0 errors=0 skipped=0.
- Final final-helper: exit0, 1.931s; summaries OK.

| Immutable/current witness | SHA256 or outcome |
| --- | --- |
| `docs/gateflow/pa51-ivr-inbound-resolve-foundation-plan.md` (145618 bytes; unchanged) | `aae10f57f918f2c7dae5d36b04b28c130f9dd90db3ea7b58f22bdeacd36daa2c` |
| `docs/gateflow/pa51-ivr-inbound-resolve-foundation-s1-implementation-attempt-1-blocked.md` (26398 bytes; unchanged) | `9a2cfa98d8652f07fa7d8198396f586e2c828af68c4e5ed5412c75a89256e4a0` |
| `/tmp/pa51-retry3-evidence/source-ci-pom-proof.json` | `262e991806739d66ece3bd69180059a9907739153050674604819c2b712981e5` |
| `/tmp/pa51-retry3-evidence/full-inventory-gap-proof.json` | `49d46284970b580b60c4bf1e6302c99ac784aea78e912aea27eb5bbb3e434bfe` |
| `/tmp/pa51-retry3-evidence/historical-method-proof.json` | `9669f2dd92d43d9bf3a6bac2dbe4251a3225f55a5785aed6775a68c763d0ee7a` |
| `/tmp/pa51-retry3-evidence/implementation-file-manifest.json` | `5f22b731beb80cfc1c7c238f7b0e3f443a5d37cb24501d80ce2e6030de8d35fc` |
| `/tmp/pa51-retry3-evidence/scope-blockers.json` | `0220f5c3aa5f84fd10b8bcc7c4b2a9fba822fbf7143eccf1da2d3dbb34245558` |

### Actual CI inventory mutation probes

| Probe | Exit | Diagnostic / evidence log |
| --- | ---: | --- |
| `control` | 1 | inventory-probe-control.log; `inventory-probe-control.log` |
| `surefire-count` | 1 | expected exactly 1478 Surefire unit/module tests; `inventory-probe-surefire-count.log` |
| `surefire-missing` | 1 | inventory-probe-surefire-missing.log; `inventory-probe-surefire-missing.log` |
| `surefire-extra` | 1 | inventory-probe-surefire-extra.log; `inventory-probe-surefire-extra.log` |
| `surefire-duplicate` | 1 | inventory-probe-surefire-duplicate.log; `inventory-probe-surefire-duplicate.log` |
| `surefire-renamed` | 1 | inventory-probe-surefire-renamed.log; `inventory-probe-surefire-renamed.log` |
| `surefire-misclassified` | 1 | inventory-probe-surefire-misclassified.log; `inventory-probe-surefire-misclassified.log` |
| `surefire-skipped` | 1 | inventory-probe-surefire-skipped.log; `inventory-probe-surefire-skipped.log` |
| `surefire-failures` | 1 | inventory-probe-surefire-failures.log; `inventory-probe-surefire-failures.log` |
| `surefire-errors` | 1 | inventory-probe-surefire-errors.log; `inventory-probe-surefire-errors.log` |
| `surefire-count-correct-substitution` | 1 | inventory-probe-surefire-count-correct-substitution.log; `inventory-probe-surefire-count-correct-substitution.log` |
| `failsafe-count` | 1 | inventory-probe-failsafe-count.log; `inventory-probe-failsafe-count.log` |
| `failsafe-missing` | 1 | inventory-probe-failsafe-missing.log; `inventory-probe-failsafe-missing.log` |
| `failsafe-extra` | 1 | inventory-probe-failsafe-extra.log; `inventory-probe-failsafe-extra.log` |
| `failsafe-duplicate` | 1 | inventory-probe-failsafe-duplicate.log; `inventory-probe-failsafe-duplicate.log` |
| `failsafe-renamed` | 1 | inventory-probe-failsafe-renamed.log; `inventory-probe-failsafe-renamed.log` |
| `failsafe-misclassified` | 1 | inventory-probe-failsafe-misclassified.log; `inventory-probe-failsafe-misclassified.log` |
| `failsafe-skipped` | 1 | inventory-probe-failsafe-skipped.log; `inventory-probe-failsafe-skipped.log` |
| `failsafe-failures` | 1 | inventory-probe-failsafe-failures.log; `inventory-probe-failsafe-failures.log` |
| `failsafe-errors` | 1 | inventory-probe-failsafe-errors.log; `inventory-probe-failsafe-errors.log` |
| `failsafe-count-correct-substitution` | 1 | inventory-probe-failsafe-count-correct-substitution.log; `inventory-probe-failsafe-count-correct-substitution.log` |
| `source-rename` | 1 | AssertionError: missing PA51 additions: com.onecall.core.ivr.internal.inboundresolve.IvrInboundResolveSemanticsTests; `inventory-probe-source-rename.log` |
| `source-missing` | 1 | AssertionError: missing PA51 additions: com.onecall.core.ivr.internal.inboundresolve.IvrInboundResolveSemanticsTests; `inventory-probe-source-missing.log` |
| `source-duplicate` | 1 | AssertionError; `inventory-probe-source-duplicate.log` |
| `pom-misclassification` | 1 | AssertionError; `inventory-probe-pom-misclassification.log` |
| `live-literal` | 1 | FAILED (failures=1); `inventory-probe-live-literal.log` |
| `live-message` | 1 | FAILED (failures=1); `inventory-probe-live-message.log` |
| `restored-control` | 1 | inventory-probe-restored-control.log; `inventory-probe-restored-control.log` |

### Actual firewall mutation probes

| Probe | Exit | Diagnostic / evidence log |
| --- | ---: | --- |
| `control` | 0 | PA11 firewall passed: baseline37/34, ssm72/65, counterparts64, dependency-only8, packager1; deltas35/0 and31/0; 116 adversarial probes; `firewall-probe-control.log` |
| `missing-v024` | 1 | AssertionError; `firewall-probe-missing-v024.log` |
| `duplicate-v024` | 1 | AssertionError; `firewall-probe-duplicate-v024.log` |
| `renamed-v024` | 1 | AssertionError; `firewall-probe-renamed-v024.log` |
| `checksum-v024` | 1 | AssertionError; `firewall-probe-checksum-v024.log` |
| `predecessor-byte-corruption` | 1 | AssertionError; `firewall-probe-predecessor-byte-corruption.log` |
| `permissive-ingress-provider` | 1 | AssertionError: BOOT-INF/classes/com/onecall/probe/PermissiveIngress.class; `firewall-probe-permissive-ingress-provider.log` |
| `restored-control` | 0 | PA11 firewall passed: baseline37/34, ssm72/65, counterparts64, dependency-only8, packager1; deltas35/0 and31/0; 116 adversarial probes; `firewall-probe-restored-control.log` |

### Raw predecessor migration witnesses

Every current raw SHA256 below equals the intake SHA256. LF hashes and Flyway line checksums also match the immutable accepted-plan registry.

| Migration | Raw bytes | Intake = current raw SHA256 | Flyway CRC32 |
| --- | ---: | --- | ---: |
| `V001__platform_schemas_roles_idempotency_outbox_audit.sql` | 25597 | `96e72bdacb32610dd03975e3e4fd6b828579b574a375e4241482f19c96b4e1c6` | -709123726 |
| `V002__identity_organization_and_employee.sql` | 16799 | `4cf2b66d5ad7870272102c90868a0d9ecbcf9e620ec1bd7ea26dec9541f66505` | -1229975166 |
| `V003__subject_number_and_claim.sql` | 12873 | `4148f4acdeb9e56b57fe2d5d0a4fde616087f87bf16a836569edddbb0c8ae1d7` | -1355776370 |
| `V004__catalog_order_and_payment.sql` | 26195 | `8d03b32814baf9a9a812e89d3f56f666a5fb025fc518ab92d454fdcf6f5ea030` | -665258487 |
| `V005__ivr_task_session_call.sql` | 33724 | `6feb3cbc87014fc83362e6faa33cc8d4107348c31540bf382df320657dc8d065` | -1005314773 |
| `V006__trial_entitlement_issuance_reservation_usage.sql` | 35016 | `7a30ab8a97ad4062918a58dbcfcab97580fdca5752b939dd56c484c425a0a09d` | 366834714 |
| `V007__activation_and_consent.sql` | 14486 | `bf3fc710b76eb7b95b317458089f1f796f9aa42fde50444762db54152a350d81` | -1281725572 |
| `V008__evidence_media.sql` | 22488 | `32aab5baf90ca09774241f5b9a4dd819e03352c5fbeb7e62d53cde8c3292ddde` | -245169007 |
| `V009__sharing.sql` | 19320 | `3226255afdf44a2dcc06b55d8059511b6cec5795a38083471f310c1c89bcd1b1` | -59961153 |
| `V010__sharing_role_least_privilege.sql` | 24954 | `d48c624d5f5c6d9ec47f0152a61fc48355f1025ac7b8b84cf9343170bfa94559` | 247431460 |
| `V011__sharing_public_read_least_privilege.sql` | 14132 | `ba7d485dce97d6cfd81a9f1c5a2e384b68a82fe865d73af7ee9edc92defde48e` | 492686454 |
| `V012__sharing_admission_least_privilege.sql` | 10615 | `ff5e65fe808c8c98b1a71a5abadaab513516206e173fc6a7dada5f599fde39c6` | -291628548 |
| `V013__evidence_media_reader_role.sql` | 9861 | `1143f4a5a87b6727edc1878cb86b3eadb034d485add81e3a33558150f0a5db8e` | -611381791 |
| `V014__database_runtime_acl_rbac_hardening.sql` | 48188 | `bc9f9240f25820a78510aa6512009053bd066689abd13fdcd9fe101de941aea8` | -340359494 |
| `V015__customer_business_number_read_privileges.sql` | 46072 | `c069ea5393138d208c885b3fff852882412d3e9fd418ad0626ffff90717544fc` | -1316980027 |
| `V016__customer_subject_detail_read_privileges.sql` | 49529 | `a9913a9fad57fdba5a07b8be20cee5e4c81c4d113120d1c19851c276145eea5c` | 1669606497 |
| `V017__customer_evidence_read_privileges.sql` | 53773 | `74f0b860c6da0d2ebc4d03b9baa94010f2ece5c1e4a1a4512a34ffe64044dcc3` | -41822162 |
| `V018__evidence_role_ivr_association_read_privileges.sql` | 42642 | `ea2911ea92fa4b3d043f7fe63777d8cf35fb0733202784952886ac7978a4b37c` | 1606293398 |
| `V019__customer_catalog_offer_read_privileges.sql` | 62324 | `0f0638de0c29609c4c6f0c5df969d971ea6e40cb09d46b94c174654bdf22c695` | -1794072022 |
| `V020__customer_order_read_privileges.sql` | 68476 | `29db840942112da312c888130c7bc385c562404c96fe236aa44cbfd14194d7cb` | 207560051 |
| `V021__audit_access_event.sql` | 4715 | `83461bb7355f0df2949a09111aa46cda48ef7664abe20a39a90b1d52b55ad87e` | 134234351 |
| `V022__operations_trial_policy_drafts.sql` | 3560 | `4527bc224f567de0df6383d84962a8a74736613195cb78a48229586fe2996c63` | -1778894221 |
| `V023__outbound_task_cancel_identity.sql` | 4580 | `c45d734d665870ebf436f37cffb43c85bee602323f4bd0a23e23eed6c1292092` | -572904005 |

### Exact S1 registered methods

The current source, CI registry, POM audience classification and final XML must agree on these 13 classes and 94 methods. The complete historical 2,328-method identity set is preserved separately.

- `com.onecall.archtests.IvrInboundResolveWebTests`: `admitsOnlyExactResolveRouteAndMethod`, `authenticatesBeforeBindingWithoutAudienceFallback`, `bindsOnlyClosedCanonicalRequestAndHeaders`, `mapsNormalActionsAndOnlyFrozenProblems`, `handlesAuthenticatedCallerlessObservationWithoutFabrication`, `redactsResponsesErrorsAndConfiguredErrorDispatch`.
- `com.onecall.archtests.IvrInboundResolveConfigurationTests`: `keepsDefaultBootstrapNonWebAndPoolFree`, `requiresExplicitPersistenceAndExternalCredentials`, `rejectsMissingAmbiguousAndUnavailableProviders`, `admitsOnlyExactRuntimeRoleClosure`, `rejectsWrongManagerConnectionAndTransactionSettings`, `bindsBothOwnersToOneInboundTransaction`.
- `com.onecall.archtests.architecture.IvrInboundResolveBoundaryTests`: `publishesOnlyTwoNarrowOwnerInterfacesWithoutCycle`, `keepsWebFreeOfSqlCryptoAndForeignInternals`, `pinsExactProductionAllowlistAndPredecessorInverse`, `enrollsExactSourceCiPomAndXmlMethods`, `forbidsUnapprovedWritesProvidersAndSensitiveProjections`, `pinsImmutableMigrationsOpenApiAndExistingFirewall`.
- `com.onecall.core.ivr.internal.inboundresolve.IvrInboundResolveServiceTests`: `replaysFrozenDecisionBeforeEveryMutableEffect`, `rejectsChangedIdentityBeforePayloadDisclosure`, `selectsAllSevenActionsInSharedPredicateOrder`, `commitsClaimLinkReservationAndDecisionTogether`, `rollsExpectedDenialToSavepointWithoutTaskSwitch`, `rollsTechnicalFailureAndBoundsCommitReconciliation`.
- `com.onecall.core.ivr.internal.inboundresolve.IvrInboundResolveSemanticsTests`: `fingerprintsExactlyInitialResolveSemanticFields`, `distinguishesSameMaskAccessAndCurrentBindingIdentity`, `validatesProtocolTextWithoutCoercionOrDefaults`, `ordersCallerCallSuspensionConsentAccessAndEntitlement`, `requiresPositiveNoLiveTaskProofForEnterCallee`, `keepsAllNoDialReservationFieldsNull`.
- `com.onecall.core.ivr.internal.inboundresolve.IvrInboundDecisionCodecTests`: `sealsAndVerifiesExactCanonicalFrozenProjection`, `limitsFullCalleeToEncryptedDialTaskPayload`, `rejectsWrongPurposeEnvelopeKeyVersionAndCipherFailure`, `rejectsSnapshotHashRowAndPayloadMismatch`, `replaysStoredPayloadWithoutRenewalOrResealing`, `clearsTemporaryBytesAndRedactsSensitiveStrings`.
- `com.onecall.core.ivr.internal.inboundresolve.JooqIvrInboundResolveRepositoryTests`: `usesPreparedExactGrantedColumnQueries`, `takesFrozenAdvisoryAndOwnerRowLockOrder`, `samplesClockAfterWaitAndConditionsClaimAtDeadline`, `linksTaskThenCurrentCallUnderExistingGuards`, `verifiesWitnessAndLiteralRoleRestoration`, `appendsOnlyRegisteredClaimFactAndSafeDecisionAudit`.
- `com.onecall.core.subject_number.internal.ivrinbound.IvrSubjectIdentityTests`: `reusesExactlyOneActiveBindingWithoutWrites`, `createsOnlyUnownedUnverifiedIvrSubjectAndBinding`, `refusesDisabledAndAllowsRetiredHistory`, `classifiesUniqueLoserOnlyAfterWholeRollback`, `requiresMandatorySameConnectionAndNumberLockOrder`, `restoresOwnerRoleAndPropagatesTechnicalFailure`.
- `com.onecall.core.entitlement_metering.internal.ivrreservation.IvrCallUsageReservationTests`: `sharesSingleEligibleSelectorBetweenPreviewAndReserve`, `rejectsAbsentAmbiguousAndUnapprovedPolicyInputs`, `checksGrantSubjectTypeValidityAndPositiveUnits`, `conditionsDebitAndCreatesOneCallReservation`, `returnsTypedDenialWithoutRollbackOnlyOrSecondBalance`, `requiresMandatoryWitnessAndRestoresIvrRole`.
- `com.onecall.archtests.container.IvrInboundResolveIT`: `createsUnownedSubjectAndActivationGuidance`, `reusesExistingSubjectSessionAndCurrentCall`, `freezesEveryNormalActionWithCanonicalShape`, `claimsTaskWithReciprocalCallAndOneReservation`, `checksCurrentTaskCreatorAndWorkspaceAuthority`, `rejectsChangedCallerNodeProtocolAccessAndBinding`, `replaysAfterRestartWithoutEffectsOrExtension`, `expiresOnlyPendingAtDatabaseDeadline`, `storesOnlyEncryptedInternalDialCallee`, `freezesAndReplaysVerifiedCallerlessRejectionWithRealParents`.
- `com.onecall.archtests.container.IvrInboundResolveConcurrencyIT`: `serializesSameCallSameIdentityToOneDecision`, `rejectsConcurrentSameCallDifferentIdentity`, `allowsOnlyOneCallToClaimOneTask`, `serializesResolveAgainstTaskCancellation`, `serializesResolveAgainstTaskReplacement`, `observesBothActivationSuspensionSerialOrders`, `observesBothMembershipAndAccountRevocationOrders`, `excludesOtherActiveAndUnknownCallAcrossSubjects`, `resamplesExpiryAfterCallerAndTaskLockWaits`, `reusesUniqueBindingWinnerWithoutOrphanSubject`.
- `com.onecall.archtests.container.IvrInboundResolveRollbackIT`: `preservesPreSavepointCallOnExpectedReserveDenial`, `undoesClaimAndReciprocalLinkOnZeroRowLink`, `undoesDebitAndReservationOnExpectedOwnerDenial`, `neverSwitchesTaskOrBalanceAfterTentativeFailure`, `rollsBackNewSubjectBindingSessionAndCallOnSqlFault`, `rollsBackClaimReservationAndDecisionOnCipherFault`, `rollsBackEverythingOnDecisionOutboxOrAuditFault`, `rollsBackTimeoutAndRestorationFailureWithoutPoolLeak`, `preservesCurrentUnknownAndConfirmedSessionOnRefusal`, `reconcilesLostCommittedResponseWithoutSecondMutation`.
- `com.onecall.archtests.container.IvrCallerlessRejectedCallSchemaIT`: `upgradesTwentyThreeToTwentyFourWithPinnedChecksumAndLfHash`, `createsFreshTwentyFourAndRepeatsWithoutEffects`, `changesOnlyThreeNullabilitiesAndAddsTwoValidatedChecks`, `allowsOnlyTerminalRejectedCallerlessTriplet`, `rejectsEveryPartialNullCallerCombination`, `preservesNonnullCallerFormatChecks`, `preservesTerminalTimesAndAbsorbingPartyGuard`, `preservesIndexesForeignKeysAndAllRuntimePrivileges`, `requiresRealCallAndSessionParentsForFrozenRejection`, `rollsBackEntireV024OnInjectedMigrationFault`.


### Missing full-run method identities (not skipped or synthesized)

- `com.onecall.archtests.container.CustomerOutboundCallTaskCancellationIT`: `cancelsPendingWithOneDurablePairAndExactCancelledFact`, `concealsMissingForeignAndOtherWorkspaceTasksBeforeKeyLookup`, `doesNotCancelAtExactDeadlineOrAfterLockWaitCrossesDeadline`, `expiresOverduePendingWithoutStoringCancelAssociation`, `keepsCreateAndCancelNamespacesSeparateAndPreservesFrozenProjection`, `rejectsCancelKeyAssociatedWithAnotherOwnedTask`, `rejectsClaimedReplacedCompletedFailedAndLegacyNullCancelledTasks`, `rejectsDifferentKeyOnAlreadyAssociatedCancellation`, `rejectsSameKeyChangedReferenceBeforeTerminalStateClassification`, `replaysMatchingCancelAfterRestartWithoutWriteOrDuplicateFact`, `rollsBackCancellationPairStatusAndFactOnOutboxOrPostUpdateFault`, `serializesSameAndDifferentIdentityConcurrentCancellations`.
- `com.onecall.archtests.container.CustomerOutboundCallTaskConcurrencyIT`: `arbitratesSameCancelKeyAcrossDifferentCallerTasksWithUniqueIndex`, `excludesLiveCallerAcrossAccountsAndWorkspaces`, `excludesLiveSubjectAcrossDistinctCallerBindings`, `recoversCommittedResponseLossWithoutMutationResend`, `rejectsSameKeyChangedFingerprintConcurrentCreate`, `resamplesDeadlineAfterCallerAndTaskLockWaits`, `restoresRoleWitnessAndPoolConnectionAfterFaultTimeoutOrPermissionDenial`, `serializesCancelAgainstReplacementAndCooperatingClaim`, `serializesCreateAgainstActivationAndWorkspaceRevocation`, `serializesCreateAgainstActiveAndUnknownCallWriters`, `serializesSameKeySameFingerprintCreatesToOneTaskAndFact`, `serializesTwoReplacementsWithoutTwoLiveSlotsOrLostFacts`.
- `com.onecall.archtests.container.CustomerOutboundCallTasksIT`: `createsOrganizationTaskOnlyWithCurrentMemberAndOwnedBinding`, `createsPersonalTaskWithExactFrozenTtlAndCreatedOutbox`, `expiresStalePendingInsideFreshCreateWithoutExpiryEvent`, `projectsOverduePendingAtEqualityWithoutWriteOrClaimedExpiry`, `readsOnlyExplicitCreatorWorkspaceTaskIncludingLegacyOpaqueId`, `rejectsActiveAndUnknownCallForCallerOrSubjectBeforeReplay`, `rejectsChangedFingerprintAndConcealsOtherWorkspaceCreateIdentity`, `rejectsEquivalentFreshKeyAndForeignOrClaimedReplacement`, `rejectsRevokedBindingAndInactiveActivationButAllowsOpenRiskBeforeReplay`, `replacesChangedCalleeWithExactOldAndNewOutboxPayloads`, `replaysSameKeyAfterRestartWithNoTaskOrOutboxMutation`, `rollsBackOldTerminationNewInsertAndEitherReplacementFactOnFault`.
- `com.onecall.archtests.container.OperationsOrderReadRoleLeastPrivilegeIT`: `bothOwnerScopesWitnessOneReadOnlyRepeatableReadBackendAndRestoreAfterFailure`, `constraintsRejectImpossibleAuthorityAndStatusWithoutDisablingAnything`, `provisionedLoginHasExactlyExistingSafeSetEdgesAndNoDirectObjectAccess`, `readOnlyTransactionDeniesWritesAndRowLocksWithoutPretendingOwnersAreReadOnly`.
- `com.onecall.archtests.container.OperationsOrdersReadIT`: `authorityValidationAndDependencyFailuresAreSanitizedAndWriteNothing`, `bothEmployeeRolesReadExactHistoricalProjectionAndCurrentIndependentStatuses`, `corruptDetailIs404ButUnrepresentableListIs500`, `explainsActualPreparedQueriesWithDensePostgres16Fixtures`, `snapshotIsolationHidesConcurrentCommitUntilNextRequest`, `structuredFiltersAndCursorPagingRemainStableAcrossLimitAndEmployeeChanges`, `traceProbeSelectsExactErrorDispatchVariant`.

### Exact implementation-file hashes

The112 implementation hashes below exclude this self-referential report. All files remain unstaged.

| Path | Raw SHA256 |
| --- | --- |
| `.github/scripts/ci_validation.py` | `eb31d9d25962b798fa049116bb5644f79d1af62773c028702a0717c3eb609cad` |
| `.github/scripts/test_ci_validation.py` | `dc1957488fc7ac7efc40661c3607cdb81d302be7fb54986c31cb81fd033c817e` |
| `.github/workflows/ci.yml` | `b9ec19f6a66efb52add3c92de89de02bc503d6850a4f966efaae46ba0206af02` |
| `backend/README.md` | `b293fa8f6b0d1300d8333cb092fd81a18cebc91be92195364cb87c3195a54d5a` |
| `backend/ops/postgresql/pa25-runtime-identities.sql` | `e4250b368b4e25b8bebe03f632c4ad96d5232a96623a7c93fd50060263f9b7d2` |
| `backend/pom.xml` | `f39acf9c824f30a8d06f799b487ee7c8e417d0d7100c284668694117a3c8b383` |
| `backend/src/main/java/com/onecall/core/customer_iam/internal/web/CustomerBoundaryFilter.java` | `665e76e3c6d33f02147e241dd2aed1c767aab3f7a8846cf8b2ec316030cd9ec7` |
| `backend/src/main/java/com/onecall/core/entitlement_metering/internal/ivrreservation/DefaultIvrCallUsageReservation.java` | `a70348c469099f1ab881a4ac063cb970464fbcd5d7f63c07b1afefa8c97b4426` |
| `backend/src/main/java/com/onecall/core/entitlement_metering/internal/ivrreservation/IvrBalanceSelection.java` | `9aa84394ea3dde1072290b1a1e59c07bf7fd411e911dc645a17ea4cea1a767a1` |
| `backend/src/main/java/com/onecall/core/entitlement_metering/internal/ivrreservation/IvrCallUsageReservationConfiguration.java` | `d7be61e91e1e4c61f3c8831f2d2e0839de3be24a38964445d9f647c6eb9dfe63` |
| `backend/src/main/java/com/onecall/core/entitlement_metering/ivrreservation/IvrCallUsageReservation.java` | `9175a335db8c50f5d7c8c2da423119d3ac32e2e3657b25cc511a4751bdf584e0` |
| `backend/src/main/java/com/onecall/core/entitlement_metering/ivrreservation/package-info.java` | `eef433955521430d622a0d75de778929d6f915c5cac8905b61c752abd75b6c54` |
| `backend/src/main/java/com/onecall/core/ivr/internal/inboundresolve/DefaultIvrInboundResolveService.java` | `9a7cc906bc27df8e669b261b15a63882e7c6a61226baf135fa481d0a5b0be232` |
| `backend/src/main/java/com/onecall/core/ivr/internal/inboundresolve/IvrInboundDecisionCodec.java` | `92336a91d8cf0c24817f1d7af977d11eeb100a2e90b91b670e838621ada36557` |
| `backend/src/main/java/com/onecall/core/ivr/internal/inboundresolve/IvrInboundPersistenceConfiguration.java` | `b8d9a1fba339066c75f69623afa40216229253950d2d8765f6369044f91bdfe1` |
| `backend/src/main/java/com/onecall/core/ivr/internal/inboundresolve/IvrInboundPersistenceProperties.java` | `96ba41165ef59ea7b66e8bcd6bef091b1d5de1d8279ec5930dda9a13afe91293` |
| `backend/src/main/java/com/onecall/core/ivr/internal/inboundresolve/IvrInboundProviders.java` | `bf1747d7b561142201fc71858d4c586611f3229290f3fbc9c55b086946ba5810` |
| `backend/src/main/java/com/onecall/core/ivr/internal/inboundresolve/IvrInboundResolveException.java` | `e77e68beb762d266bb63d050d339f8dafcacb7cb015b5cff9bc1d79a40f4adb9` |
| `backend/src/main/java/com/onecall/core/ivr/internal/inboundresolve/IvrInboundResolveRepository.java` | `1100f7f82ace1b3ed47502d4f45815d57b5b2dd8ba4f0ac78c2df9616b02b513` |
| `backend/src/main/java/com/onecall/core/ivr/internal/inboundresolve/IvrInboundResolveSemantics.java` | `e733f514cdca6101c0d2339481319d3283d6a8040bdcb6e938573d3b115e704d` |
| `backend/src/main/java/com/onecall/core/ivr/internal/inboundresolve/IvrInboundResolveService.java` | `1f65372f99c1ca151addd5d92d604f57bd4b88b70eb96580fe8e2d8894536da3` |
| `backend/src/main/java/com/onecall/core/ivr/internal/inboundresolve/IvrInboundUnavailableProviders.java` | `9ef3a27372e6f50ab5e6ec520ddf24edd6a5003f38cf1a4221fbe5c9f3a14810` |
| `backend/src/main/java/com/onecall/core/ivr/internal/inboundresolve/JooqIvrInboundResolveRepository.java` | `57a291c51f11d2fa76cec41689e246af073014a421291d41266babd1f1bb9940` |
| `backend/src/main/java/com/onecall/core/ivr/internal/web/IvrBoundaryFilter.java` | `7832c897737792701cebab2477d4cff40d70939b29b8998c46ec47a91d1884c2` |
| `backend/src/main/java/com/onecall/core/ivr/internal/web/IvrDecisionDtos.java` | `fa4b04d07561fac1484c194aa389f3b2fb1c1c1358668b0f94f785370cb88f4a` |
| `backend/src/main/java/com/onecall/core/ivr/internal/web/IvrInboundResolveController.java` | `14362aaef262982e84626ec9e9d6f75e458b241b1e7d6c421dce4a9dd7e9f0ce` |
| `backend/src/main/java/com/onecall/core/ivr/internal/web/IvrInboundResolveJsonBinder.java` | `da45b7f343fdc5cad2a37f6db65f4dd08455721ec2cf611f6e5cccfc7260f8b9` |
| `backend/src/main/java/com/onecall/core/ivr/internal/web/IvrProblemWriter.java` | `12988302622b9ef05fcf0fea0fb572fb9b40847b314208fe40ad98e6986ef654` |
| `backend/src/main/java/com/onecall/core/ivr/internal/web/IvrWebConfiguration.java` | `2783efd563f9b5db5649200e7d9464795c140310bf9de66a7690abf7051a16a9` |
| `backend/src/main/java/com/onecall/core/ivr/package-info.java` | `24520716c13ee87fe3333a8eae3c939818b48999a1a419487114e5d54597a87a` |
| `backend/src/main/java/com/onecall/core/subject_number/internal/ivrinbound/DefaultIvrSubjectIdentity.java` | `5375a553cbaa58ad61c479be7156392aa7f340dcfafc86482482237c70af4a30` |
| `backend/src/main/java/com/onecall/core/subject_number/internal/ivrinbound/IvrSubjectIdentityConfiguration.java` | `709a0e307012e1112e15373584c5a71095ba530b6bcb04eb47d9ebaa338e2d84` |
| `backend/src/main/java/com/onecall/core/subject_number/ivrinbound/IvrSubjectIdentity.java` | `df67bf9b57e2918e98f3a8029ecd3f27bcc3b161ed28a9d88dcb314d4942d714` |
| `backend/src/main/java/com/onecall/core/subject_number/ivrinbound/package-info.java` | `8f847ae9255fdb1624c853e3105e326c4e280751cd02e39cc4aaa263b8a470bd` |
| `backend/src/main/resources/db/migration/V024__ivr_callerless_rejected_call.sql` | `5e2f224d9bbae17532e4722fc08fdd31e2269e57d345c680202f64e4eb8ae006` |
| `backend/src/test/java/com/onecall/archtests/IvrInboundResolveConfigurationTests.java` | `b884a1cafad021ecdee42b78c036e8cc0c1681f31ed7141de23dc14afb771345` |
| `backend/src/test/java/com/onecall/archtests/IvrInboundResolveWebTests.java` | `0df8cd8705f20b2fc8dbcbc68f5c5e3623dc5c9d39c0416e618a2ba042b9d25b` |
| `backend/src/test/java/com/onecall/archtests/architecture/CustomerBusinessNumberBoundaryTests.java` | `5b16a7ffd5a5865afc99f13b5aa0e8c0747f56c75ff833b217a5870c561b7954` |
| `backend/src/test/java/com/onecall/archtests/architecture/CustomerCatalogOfferReadAclBoundaryTests.java` | `147d4898d31b7711fec5f352ad3e046ebb924a89190de25c473cb9597b752358` |
| `backend/src/test/java/com/onecall/archtests/architecture/CustomerEvidenceBoundaryTests.java` | `a36704d9dab3b7d0feaec4f31453e63ffd3c276ff3235b39335898ec94db3bde` |
| `backend/src/test/java/com/onecall/archtests/architecture/CustomerOrderCreationBoundaryTests.java` | `bd62fdb84705b1051ec0b386d3b09e87ec0ef38afaa492beb6a6df30a82908ee` |
| `backend/src/test/java/com/onecall/archtests/architecture/CustomerOrderReadBoundaryTests.java` | `b6aff61e0a5e97feb60633f353d82fb5596364d34579aafbff6d20306117033e` |
| `backend/src/test/java/com/onecall/archtests/architecture/CustomerOutboundCallTaskBoundaryTests.java` | `f338d24290d02114ddd4a6bf420991f3225b0e4f6082a4c5f17060d9834a6868` |
| `backend/src/test/java/com/onecall/archtests/architecture/CustomerSubjectActivationBoundaryTests.java` | `f3c2d3284871ae4512db7952eb2dc86dfefe4506d683e2ca97302bff374a5073` |
| `backend/src/test/java/com/onecall/archtests/architecture/CustomerSubjectClaimBoundaryTests.java` | `b5e632770c603b33cbbcff8474b0451c3875363aa6128818bef327f19e93ac91` |
| `backend/src/test/java/com/onecall/archtests/architecture/CustomerSubjectDetailBoundaryTests.java` | `94a5a851e23acee05b8204b14e11f8507888889ca08eecb6c2a8b8dee9c7b736` |
| `backend/src/test/java/com/onecall/archtests/architecture/EvidenceRoleIvrAssociationAclBoundaryTests.java` | `ae4a1196ad2b4c9603dd0ea1a0c47a3f68b4320de1b6fbceb21a22cae4399a27` |
| `backend/src/test/java/com/onecall/archtests/architecture/IvrInboundResolveBoundaryTests.java` | `1faf0f079a73b7735ea431ef38f2fc9ad9813429267ac75c3e260c73eadffe76` |
| `backend/src/test/java/com/onecall/archtests/architecture/ModuleBoundaryTests.java` | `224f1605852762ee9b98f1bb9f86ecaba6c3bf6a11135bfcd53730eef7f55bdb` |
| `backend/src/test/java/com/onecall/archtests/architecture/OperationsActivationReadBoundaryTests.java` | `90235519010edd1a43839cd742a25cf4d07f7f003092b72fb1a11aff199f4476` |
| `backend/src/test/java/com/onecall/archtests/architecture/OperationsAuditReadBoundaryTests.java` | `73b8490ba9ef4739fd9ae6845fd4fc8e12c7992e5773b430c190ce49277c2b0b` |
| `backend/src/test/java/com/onecall/archtests/architecture/OperationsCatalogDraftBoundaryTests.java` | `2927940e8d39d591c3894a1b77ce1867a049a94c0f2bc8ad5b33e3c6cb36c120` |
| `backend/src/test/java/com/onecall/archtests/architecture/OperationsCatalogVersionBoundaryTests.java` | `f9de06a4eea2ad55476b32911b57d6f686234a6e23049e3397ab706b0e7d64a4` |
| `backend/src/test/java/com/onecall/archtests/architecture/OperationsIvrSessionReadBoundaryTests.java` | `8350796883cb571bb3ada24e08c7244a7a3bc2f5e61a52d4d93e211bb4cec3bb` |
| `backend/src/test/java/com/onecall/archtests/architecture/OperationsLifecycleBoundaryTests.java` | `e76b0c8fe74fd6ed6101099e47ec620081fa1d300b30c00ff8fd0f611eb83dc2` |
| `backend/src/test/java/com/onecall/archtests/architecture/OperationsTrialPolicyReadBoundaryTests.java` | `cf3edda8e37a5616b665149be957c80591dcc0da5d55181aac2e0e1536de69ad` |
| `backend/src/test/java/com/onecall/archtests/architecture/OperationsTrialPolicyWriteBoundaryTests.java` | `d8353003e531b8141a69fceb8169249ba138c64ee7a35e04fd8fe207a99dd287` |
| `backend/src/test/java/com/onecall/archtests/container/ActivationCommandRoleLeastPrivilegeIT.java` | `b1fed8b1df133ce4eb93d744b3cdeb81729eb7b58196b8ac04eedf58eabe8f2b` |
| `backend/src/test/java/com/onecall/archtests/container/CustomerBusinessNumberReadPrivilegeIT.java` | `e4fbf5e4cd080c3b5b0ba1a3231b003cd41952e13b1dbb802d98c8a1dda94a84` |
| `backend/src/test/java/com/onecall/archtests/container/CustomerBusinessNumbersFixture.java` | `b1036ed28b268ac668fea2a578d9ee8aa49733facf753477b5f7b301a9491874` |
| `backend/src/test/java/com/onecall/archtests/container/CustomerBusinessNumbersIT.java` | `58223e3d30e1b7bac876637aeebc6b405895113e98087c49ba792c609c574f81` |
| `backend/src/test/java/com/onecall/archtests/container/CustomerCatalogOfferReadPrivilegesIT.java` | `b4c1feecf26d2a6f1685462fd2281f8f6b8cd3a41af656cdd9738c16696c14dd` |
| `backend/src/test/java/com/onecall/archtests/container/CustomerCatalogOffersFixture.java` | `55278a50034e4a66f7353562638fa0b438b80eddfbc91be1b4fbbdb5c52a8e9c` |
| `backend/src/test/java/com/onecall/archtests/container/CustomerCatalogOffersIT.java` | `a5891721190c81a9c3974b0a65d20a52cbbb0b4c5be8d43b2393ac97f9b2fb17` |
| `backend/src/test/java/com/onecall/archtests/container/CustomerEvidenceIT.java` | `240eab66e29b6e4b62d6e495668e17cd9f0d577f3650e6845917dc37a2beb2cb` |
| `backend/src/test/java/com/onecall/archtests/container/CustomerEvidenceReadPrivilegeIT.java` | `5be9498392282a9b7da8df7bcc2dd435c97e6437aefb50b2f4e90f74c1866c64` |
| `backend/src/test/java/com/onecall/archtests/container/CustomerMeFixture.java` | `0f70d0bff6ce7244f38f5bb3c05fcfbbf25fd74359f16801b65a252ba0834fbb` |
| `backend/src/test/java/com/onecall/archtests/container/CustomerOrderReadPrivilegesIT.java` | `767a07191484e1b228e3c11cba51f6353e48a0f89baaa2b2a1eaaf84925eec6a` |
| `backend/src/test/java/com/onecall/archtests/container/CustomerOrderRoleLeastPrivilegeIT.java` | `cff2ea6059932a44ae66a03b7f0f7bad6f1b5638f9f0cadb960c3c97ca201d60` |
| `backend/src/test/java/com/onecall/archtests/container/CustomerOrdersReadIT.java` | `3be558d4f99836b7496df20b79e6e9ed3cbc798f4ad9b028920844e0caf00b1e` |
| `backend/src/test/java/com/onecall/archtests/container/CustomerSubjectActivationFixture.java` | `508889c8a59bf4e3fab62f02083249d1041861045e2d61dfd7f7a472078185a7` |
| `backend/src/test/java/com/onecall/archtests/container/CustomerSubjectClaimsIT.java` | `014b26d3f71c2999f817b292a2a7238c234750e36570e3a28c9a6d5c82efc8a5` |
| `backend/src/test/java/com/onecall/archtests/container/CustomerSubjectDetailReadPrivilegeIT.java` | `b1a3b97d3e0f7cb66de5cca404fe98a2563b44d819f544e6efcabb6fa98d826d` |
| `backend/src/test/java/com/onecall/archtests/container/CustomerSubjectsIT.java` | `63c62cce10a3ad10ffb19488ffa22c3196b34b96a38a2a15fb4232d274076b3a` |
| `backend/src/test/java/com/onecall/archtests/container/DatabaseRuntimeAclRbacHardeningIT.java` | `3e7e3ec462eec78acc739152308e8465a2e76de02d964f75c7e8de5f2b84b834` |
| `backend/src/test/java/com/onecall/archtests/container/EvidenceMediaReadIT.java` | `5f59477215af81b9d368c457d2e970026b1888062ee495b874da8296964b2d9a` |
| `backend/src/test/java/com/onecall/archtests/container/EvidenceMediaReadRoleLeastPrivilegeIT.java` | `42865ed0df77e36ef4465ab9315b00165f8187b8334e120a0f73214e386d7c3e` |
| `backend/src/test/java/com/onecall/archtests/container/EvidenceRoleIvrAssociationAclIT.java` | `e3b26d1e77f9c086c5a228694b1d1fac7ce7fe22cc52c510086c90799594e75c` |
| `backend/src/test/java/com/onecall/archtests/container/IvrCallerlessRejectedCallSchemaIT.java` | `f0ae8b338d8107ecffa11c30cd8b6d591786fdf9bb6a35cf46b0ec765b14c35b` |
| `backend/src/test/java/com/onecall/archtests/container/IvrInboundResolveConcurrencyIT.java` | `9fd4b18d915b7b57bd201843f7b4d81d592c7bd68420c16ccaa454abc3fb8116` |
| `backend/src/test/java/com/onecall/archtests/container/IvrInboundResolveFixture.java` | `da8c2970375f2609d72e38c8c272970b2f3a53c999a4747670031448a2f3e71a` |
| `backend/src/test/java/com/onecall/archtests/container/IvrInboundResolveIT.java` | `c4ea4887bf2b5e03bf3741ebb15550b5d36f67fe29be74156f425af340b0318c` |
| `backend/src/test/java/com/onecall/archtests/container/IvrInboundResolveRollbackIT.java` | `597251f47f5a7a949a4bb7abad57f79cddd0c653cf1973d6cbbd5db3435812a7` |
| `backend/src/test/java/com/onecall/archtests/container/OperationsActivationReadRoleLeastPrivilegeIT.java` | `1204326d3b9631ae7494349901913ef419548bd7d5cdd4a051169601d07af473` |
| `backend/src/test/java/com/onecall/archtests/container/OperationsActivationReadsIT.java` | `315601bb9007fef0fdaba11c1471898ed50a030db342dc450c07feaef5097a3f` |
| `backend/src/test/java/com/onecall/archtests/container/OperationsAuditAccessEventRoleLeastPrivilegeIT.java` | `89c8625bdcb18898c618ce362cbeb078eda7b1c6eb35fec276a1c3a27ffd6e67` |
| `backend/src/test/java/com/onecall/archtests/container/OperationsCatalogDraftLifecycleIT.java` | `950014e2cc284b4d9797ea92a5564336dd8780f0c2df52cf4fc949e6e78b713f` |
| `backend/src/test/java/com/onecall/archtests/container/OperationsCatalogDraftRoleLeastPrivilegeIT.java` | `09b200e128a2ae670c5460c15a9b9243297742762fb93bed30068710e98c520f` |
| `backend/src/test/java/com/onecall/archtests/container/OperationsCatalogVersionRoleLeastPrivilegeIT.java` | `493de09a95f790781fcdc1846d229b70f09d16c7d5f82afbc37af21e9e51de79` |
| `backend/src/test/java/com/onecall/archtests/container/OperationsIvrSessionReadsIT.java` | `79a07cdd79ed8e795a076d9994832b32f29fbbbc97166f87a681751f52a0ed10` |
| `backend/src/test/java/com/onecall/archtests/container/OperationsSubjectReadRoleLeastPrivilegeIT.java` | `e7588504fa0e97359673940e873f7dbaa4c56334ce90c50a4220044706481f29` |
| `backend/src/test/java/com/onecall/archtests/container/OperationsSubjectReadsIT.java` | `2e2b0483dae2883cef2ef6ab113ab3c02850934439052fb22f21af83a7ae0256` |
| `backend/src/test/java/com/onecall/archtests/container/OperationsTrialPolicyDraftSchemaIT.java` | `8fd3ea7a9ee35bcc80b332074d5dbc24315056cd9774ffbb0e09f69ded8002b2` |
| `backend/src/test/java/com/onecall/archtests/container/OperationsTrialPolicyReadFixture.java` | `45b36d51c339e77beb290d35520f71bb84024e3c5e69b6ae0a1e073b618f46ac` |
| `backend/src/test/java/com/onecall/archtests/container/OutboundTaskCancelIdentitySchemaIT.java` | `ed22cb9e77c5aa4f01504e863845566806a50e1b9c48db24d13d3b70f69a0f9d` |
| `backend/src/test/java/com/onecall/archtests/container/PostgresContainerIT.java` | `aba760861a1d68995ada563a1f986c8acb647229def0807085ce817f607a3c15` |
| `backend/src/test/java/com/onecall/archtests/container/ProductionDatabaseIdentityProvisioningIT.java` | `5e81c4de9668a762013f875d4b2542afce89f800cd8942b2c865b95e6a4db8d8` |
| `backend/src/test/java/com/onecall/archtests/container/PublicShareAdmissionIT.java` | `6973e684c6e2fb6e7f3c1589337f181c85b559da28a3e89326354123b588bfb2` |
| `backend/src/test/java/com/onecall/archtests/container/SharingAdmissionRoleLeastPrivilegeIT.java` | `0294a95979933928474650af8afeb5838a2dcb8c29bce748ba9181c46d1842e5` |
| `backend/src/test/java/com/onecall/archtests/container/SharingQueryFixture.java` | `4a839c3166b6df0e0315802c1f8c6aac5959f459dafdf8ff90b796c3d7d3b67f` |
| `backend/src/test/java/com/onecall/archtests/container/SharingQueryServiceIT.java` | `98a4c0ea4ddfe065a727d764297a22eacb0f79e4f8c53b30a243fb112cb432a5` |
| `backend/src/test/java/com/onecall/archtests/container/SharingRoleLeastPrivilegeIT.java` | `8ff73528cbac50c6bf356af94f726a3448d45b1c8a30254baf59f824e6457e8a` |
| `backend/src/test/java/com/onecall/archtests/container/SubjectClaimRoleLeastPrivilegeIT.java` | `e00b6e1b22997180a18767492e43d7011e1b244801c5206eaade38828d16e3fd` |
| `backend/src/test/java/com/onecall/archtests/support/TrustedIvrTestProviders.java` | `92698547f4b8636eee06daac7510bb50a82dd61bc67e023af783df8b1309a178` |
| `backend/src/test/java/com/onecall/core/entitlement_metering/internal/ivrreservation/IvrCallUsageReservationTests.java` | `1e5dec45e864f40cfb8ca64fcbb6b34b7fcbf866f1a97a36172ef30078373392` |
| `backend/src/test/java/com/onecall/core/ivr/internal/inboundresolve/IvrInboundDecisionCodecTests.java` | `10185306953894cbdf2944229512289baaff8281835c650d43512e60970ddf71` |
| `backend/src/test/java/com/onecall/core/ivr/internal/inboundresolve/IvrInboundResolveSemanticsTests.java` | `4312e12dead0f53c3dcb21939b799efae000edaecb3b362af522d48b2a85ba22` |
| `backend/src/test/java/com/onecall/core/ivr/internal/inboundresolve/IvrInboundResolveServiceTests.java` | `bc07911f5809a69c6ab709d74fce275a13f4b263995fdf122830ee53603a2677` |
| `backend/src/test/java/com/onecall/core/ivr/internal/inboundresolve/JooqIvrInboundResolveRepositoryTests.java` | `385776ea074d9b09359f9370e4597121bbd56ff377b1565f9a74ebae02bdaf16` |
| `backend/src/test/java/com/onecall/core/subject_number/internal/ivrinbound/IvrSubjectIdentityTests.java` | `9571c227c414daef5f48b10a2834377bda34ff39c12389a2f4e73a1f10e3c06f` |
| `docs/14-production-data-model-and-flyway-schema-spec.md` | `9df5412d8289cdffdeec9ffc3d62a63c782ab932ab423d3999bf8920c583f492` |
| `docs/operations/pa25-production-database-identity-provisioning-runbook.md` | `ac28dbf9ca7c798bc1a1fea84cfc7f69e0a41338ad94003cdf2efc6bad96fb74` |


## R6/R7 evidence and residual destinations

R6 is application-only. The real direct ivr_role probe commits three structurally allowed incompatible callerless cases (missing decision/alternate reason, trusted parent, incompatible decision session), alongside one clean application triplet. The exact bounded read-only2000ms/1000-row runbook query reports checked4/incompatible3. This documents the existing direct-writer capability; it does not close it. A clean scan cannot authenticate a forged compatible triplet. Backend/IVR own sole-authorized-writer verifier/codec/transaction enforcement; Database/IVR/Backend own writer inventory and nonzero/unknown triage at the release integration gate; Database/SRE own privileged scan execution, paging and completeness evidence. No new scanner, trigger, grant or repair was added.

R7 evidence first runs unchanged PA25 apply/check successfully on its four-slot/twelve-edge graph, then adds only the separate three-role LOGIN. Unchanged PA25 check and apply reject PA25_TOPOLOGY_REJECTED without catalog/history/ACL repair or partial mutation. PA51 startup/current-transaction validation independently admits the exact credential and rejects credential drift. Database/SRE/Platform and Backend own deployment sequencing and credential readiness.

Q1 remains IVR/Security/Platform→Q7/Q15/Q25 deployment trust/body/line attribution. Q2 remains Product/Finance/Entitlement+IVR/Backend→Q5/Q25 approved consent/prompt/allocation/bounds/cutoff inputs. Q3 remains Security/Database/SRE→D06/D08 compatible keys, independent HMAC, separate credential, TLS/pg_hba and key custody. Missing inputs keep the feature unavailable. No production verifier/cipher, secret, security algorithm, allocation default, grant/provisioner or production-readiness claim is shipped.

R1 real durable B-leg/redial behavior remains IVR/Telephony→Q28 acceptance. R2 unknown noncooperating lifecycle writers remain the release integration gate. R3 strict inventory/inverse maintenance remains Backend/CI+Controller. R4 prior historical protocol/acceptance failures remain their original records; current static results do not rewrite them. R5 uncertain commit and decryptable historical key retention remain Backend/Database/Security/SRE. No activation confirmation, accepted consent/trial issuance, DTMF authorization, events/legs/recordings, settlement, scheduler or telephony work is included.

## Exact authored scope

**113 unique authored paths: 112 accepted implementation paths plus this artifact; 70 tracked modifications and43 new files.** The implementation-only split is70 modified+42 new. No path is deleted or renamed. The complete list follows; `A` denotes untracked authored files, not staged additions.

- `M .github/scripts/ci_validation.py`
- `M .github/scripts/test_ci_validation.py`
- `M .github/workflows/ci.yml`
- `M backend/README.md`
- `M backend/ops/postgresql/pa25-runtime-identities.sql`
- `M backend/pom.xml`
- `M backend/src/main/java/com/onecall/core/customer_iam/internal/web/CustomerBoundaryFilter.java`
- `M backend/src/main/java/com/onecall/core/ivr/package-info.java`
- `M backend/src/test/java/com/onecall/archtests/architecture/CustomerBusinessNumberBoundaryTests.java`
- `M backend/src/test/java/com/onecall/archtests/architecture/CustomerCatalogOfferReadAclBoundaryTests.java`
- `M backend/src/test/java/com/onecall/archtests/architecture/CustomerEvidenceBoundaryTests.java`
- `M backend/src/test/java/com/onecall/archtests/architecture/CustomerOrderCreationBoundaryTests.java`
- `M backend/src/test/java/com/onecall/archtests/architecture/CustomerOrderReadBoundaryTests.java`
- `M backend/src/test/java/com/onecall/archtests/architecture/CustomerOutboundCallTaskBoundaryTests.java`
- `M backend/src/test/java/com/onecall/archtests/architecture/CustomerSubjectActivationBoundaryTests.java`
- `M backend/src/test/java/com/onecall/archtests/architecture/CustomerSubjectClaimBoundaryTests.java`
- `M backend/src/test/java/com/onecall/archtests/architecture/CustomerSubjectDetailBoundaryTests.java`
- `M backend/src/test/java/com/onecall/archtests/architecture/EvidenceRoleIvrAssociationAclBoundaryTests.java`
- `M backend/src/test/java/com/onecall/archtests/architecture/ModuleBoundaryTests.java`
- `M backend/src/test/java/com/onecall/archtests/architecture/OperationsActivationReadBoundaryTests.java`
- `M backend/src/test/java/com/onecall/archtests/architecture/OperationsAuditReadBoundaryTests.java`
- `M backend/src/test/java/com/onecall/archtests/architecture/OperationsCatalogDraftBoundaryTests.java`
- `M backend/src/test/java/com/onecall/archtests/architecture/OperationsCatalogVersionBoundaryTests.java`
- `M backend/src/test/java/com/onecall/archtests/architecture/OperationsIvrSessionReadBoundaryTests.java`
- `M backend/src/test/java/com/onecall/archtests/architecture/OperationsLifecycleBoundaryTests.java`
- `M backend/src/test/java/com/onecall/archtests/architecture/OperationsTrialPolicyReadBoundaryTests.java`
- `M backend/src/test/java/com/onecall/archtests/architecture/OperationsTrialPolicyWriteBoundaryTests.java`
- `M backend/src/test/java/com/onecall/archtests/container/ActivationCommandRoleLeastPrivilegeIT.java`
- `M backend/src/test/java/com/onecall/archtests/container/CustomerBusinessNumberReadPrivilegeIT.java`
- `M backend/src/test/java/com/onecall/archtests/container/CustomerBusinessNumbersFixture.java`
- `M backend/src/test/java/com/onecall/archtests/container/CustomerBusinessNumbersIT.java`
- `M backend/src/test/java/com/onecall/archtests/container/CustomerCatalogOfferReadPrivilegesIT.java`
- `M backend/src/test/java/com/onecall/archtests/container/CustomerCatalogOffersFixture.java`
- `M backend/src/test/java/com/onecall/archtests/container/CustomerCatalogOffersIT.java`
- `M backend/src/test/java/com/onecall/archtests/container/CustomerEvidenceIT.java`
- `M backend/src/test/java/com/onecall/archtests/container/CustomerEvidenceReadPrivilegeIT.java`
- `M backend/src/test/java/com/onecall/archtests/container/CustomerMeFixture.java`
- `M backend/src/test/java/com/onecall/archtests/container/CustomerOrderReadPrivilegesIT.java`
- `M backend/src/test/java/com/onecall/archtests/container/CustomerOrderRoleLeastPrivilegeIT.java`
- `M backend/src/test/java/com/onecall/archtests/container/CustomerOrdersReadIT.java`
- `M backend/src/test/java/com/onecall/archtests/container/CustomerSubjectActivationFixture.java`
- `M backend/src/test/java/com/onecall/archtests/container/CustomerSubjectClaimsIT.java`
- `M backend/src/test/java/com/onecall/archtests/container/CustomerSubjectDetailReadPrivilegeIT.java`
- `M backend/src/test/java/com/onecall/archtests/container/CustomerSubjectsIT.java`
- `M backend/src/test/java/com/onecall/archtests/container/DatabaseRuntimeAclRbacHardeningIT.java`
- `M backend/src/test/java/com/onecall/archtests/container/EvidenceMediaReadIT.java`
- `M backend/src/test/java/com/onecall/archtests/container/EvidenceMediaReadRoleLeastPrivilegeIT.java`
- `M backend/src/test/java/com/onecall/archtests/container/EvidenceRoleIvrAssociationAclIT.java`
- `M backend/src/test/java/com/onecall/archtests/container/OperationsActivationReadRoleLeastPrivilegeIT.java`
- `M backend/src/test/java/com/onecall/archtests/container/OperationsActivationReadsIT.java`
- `M backend/src/test/java/com/onecall/archtests/container/OperationsAuditAccessEventRoleLeastPrivilegeIT.java`
- `M backend/src/test/java/com/onecall/archtests/container/OperationsCatalogDraftLifecycleIT.java`
- `M backend/src/test/java/com/onecall/archtests/container/OperationsCatalogDraftRoleLeastPrivilegeIT.java`
- `M backend/src/test/java/com/onecall/archtests/container/OperationsCatalogVersionRoleLeastPrivilegeIT.java`
- `M backend/src/test/java/com/onecall/archtests/container/OperationsIvrSessionReadsIT.java`
- `M backend/src/test/java/com/onecall/archtests/container/OperationsSubjectReadRoleLeastPrivilegeIT.java`
- `M backend/src/test/java/com/onecall/archtests/container/OperationsSubjectReadsIT.java`
- `M backend/src/test/java/com/onecall/archtests/container/OperationsTrialPolicyDraftSchemaIT.java`
- `M backend/src/test/java/com/onecall/archtests/container/OperationsTrialPolicyReadFixture.java`
- `M backend/src/test/java/com/onecall/archtests/container/OutboundTaskCancelIdentitySchemaIT.java`
- `M backend/src/test/java/com/onecall/archtests/container/PostgresContainerIT.java`
- `M backend/src/test/java/com/onecall/archtests/container/ProductionDatabaseIdentityProvisioningIT.java`
- `M backend/src/test/java/com/onecall/archtests/container/PublicShareAdmissionIT.java`
- `M backend/src/test/java/com/onecall/archtests/container/SharingAdmissionRoleLeastPrivilegeIT.java`
- `M backend/src/test/java/com/onecall/archtests/container/SharingQueryFixture.java`
- `M backend/src/test/java/com/onecall/archtests/container/SharingQueryServiceIT.java`
- `M backend/src/test/java/com/onecall/archtests/container/SharingRoleLeastPrivilegeIT.java`
- `M backend/src/test/java/com/onecall/archtests/container/SubjectClaimRoleLeastPrivilegeIT.java`
- `M docs/14-production-data-model-and-flyway-schema-spec.md`
- `M docs/operations/pa25-production-database-identity-provisioning-runbook.md`
- `A backend/src/main/java/com/onecall/core/entitlement_metering/internal/ivrreservation/DefaultIvrCallUsageReservation.java`
- `A backend/src/main/java/com/onecall/core/entitlement_metering/internal/ivrreservation/IvrBalanceSelection.java`
- `A backend/src/main/java/com/onecall/core/entitlement_metering/internal/ivrreservation/IvrCallUsageReservationConfiguration.java`
- `A backend/src/main/java/com/onecall/core/entitlement_metering/ivrreservation/IvrCallUsageReservation.java`
- `A backend/src/main/java/com/onecall/core/entitlement_metering/ivrreservation/package-info.java`
- `A backend/src/main/java/com/onecall/core/ivr/internal/inboundresolve/DefaultIvrInboundResolveService.java`
- `A backend/src/main/java/com/onecall/core/ivr/internal/inboundresolve/IvrInboundDecisionCodec.java`
- `A backend/src/main/java/com/onecall/core/ivr/internal/inboundresolve/IvrInboundPersistenceConfiguration.java`
- `A backend/src/main/java/com/onecall/core/ivr/internal/inboundresolve/IvrInboundPersistenceProperties.java`
- `A backend/src/main/java/com/onecall/core/ivr/internal/inboundresolve/IvrInboundProviders.java`
- `A backend/src/main/java/com/onecall/core/ivr/internal/inboundresolve/IvrInboundResolveException.java`
- `A backend/src/main/java/com/onecall/core/ivr/internal/inboundresolve/IvrInboundResolveRepository.java`
- `A backend/src/main/java/com/onecall/core/ivr/internal/inboundresolve/IvrInboundResolveSemantics.java`
- `A backend/src/main/java/com/onecall/core/ivr/internal/inboundresolve/IvrInboundResolveService.java`
- `A backend/src/main/java/com/onecall/core/ivr/internal/inboundresolve/IvrInboundUnavailableProviders.java`
- `A backend/src/main/java/com/onecall/core/ivr/internal/inboundresolve/JooqIvrInboundResolveRepository.java`
- `A backend/src/main/java/com/onecall/core/ivr/internal/web/IvrBoundaryFilter.java`
- `A backend/src/main/java/com/onecall/core/ivr/internal/web/IvrDecisionDtos.java`
- `A backend/src/main/java/com/onecall/core/ivr/internal/web/IvrInboundResolveController.java`
- `A backend/src/main/java/com/onecall/core/ivr/internal/web/IvrInboundResolveJsonBinder.java`
- `A backend/src/main/java/com/onecall/core/ivr/internal/web/IvrProblemWriter.java`
- `A backend/src/main/java/com/onecall/core/ivr/internal/web/IvrWebConfiguration.java`
- `A backend/src/main/java/com/onecall/core/subject_number/internal/ivrinbound/DefaultIvrSubjectIdentity.java`
- `A backend/src/main/java/com/onecall/core/subject_number/internal/ivrinbound/IvrSubjectIdentityConfiguration.java`
- `A backend/src/main/java/com/onecall/core/subject_number/ivrinbound/IvrSubjectIdentity.java`
- `A backend/src/main/java/com/onecall/core/subject_number/ivrinbound/package-info.java`
- `A backend/src/main/resources/db/migration/V024__ivr_callerless_rejected_call.sql`
- `A backend/src/test/java/com/onecall/archtests/IvrInboundResolveConfigurationTests.java`
- `A backend/src/test/java/com/onecall/archtests/IvrInboundResolveWebTests.java`
- `A backend/src/test/java/com/onecall/archtests/architecture/IvrInboundResolveBoundaryTests.java`
- `A backend/src/test/java/com/onecall/archtests/container/IvrCallerlessRejectedCallSchemaIT.java`
- `A backend/src/test/java/com/onecall/archtests/container/IvrInboundResolveConcurrencyIT.java`
- `A backend/src/test/java/com/onecall/archtests/container/IvrInboundResolveFixture.java`
- `A backend/src/test/java/com/onecall/archtests/container/IvrInboundResolveIT.java`
- `A backend/src/test/java/com/onecall/archtests/container/IvrInboundResolveRollbackIT.java`
- `A backend/src/test/java/com/onecall/archtests/support/TrustedIvrTestProviders.java`
- `A backend/src/test/java/com/onecall/core/entitlement_metering/internal/ivrreservation/IvrCallUsageReservationTests.java`
- `A backend/src/test/java/com/onecall/core/ivr/internal/inboundresolve/IvrInboundDecisionCodecTests.java`
- `A backend/src/test/java/com/onecall/core/ivr/internal/inboundresolve/IvrInboundResolveSemanticsTests.java`
- `A backend/src/test/java/com/onecall/core/ivr/internal/inboundresolve/IvrInboundResolveServiceTests.java`
- `A backend/src/test/java/com/onecall/core/ivr/internal/inboundresolve/JooqIvrInboundResolveRepositoryTests.java`
- `A backend/src/test/java/com/onecall/core/subject_number/internal/ivrinbound/IvrSubjectIdentityTests.java`
- `A docs/gateflow/pa51-ivr-inbound-resolve-foundation-s1-implementation.md`

The pre-existing `.codex` path is untouched and excluded from authored scope. No accepted plan, Control, review or historical artifact was edited. No subagent, metadata repair, staging, commit, push, PR, merge, approval, reviewer request, external comment or issue operation occurred. Stop at the implementation gate after this artifact and local validation/scope evidence.
