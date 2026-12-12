# PA50 S3 Code Review Fix 1

- Task label: `pa50-s3-code-review-fix-artifact-gpt61sol-20261211-53`.
- Date: 2026-12-11 (Asia/Shanghai).
- Scope: evidence-only record of the bounded fix task `pa50-s3-code-review-fix-gpt61sol-20261211-52`; this task creates only this artifact. The seven implementation-fix paths below are pre-existing changes, not edits performed by this artifact task.
- Next gate: `re-review`. This record is not a merge, approval, readiness, acceptance, or hosted-CI decision and does not initiate any reviewer or external action.

## 1. Evidence basis and review reconciliation

Primary fix evidence: `/tmp/pa50-fix-52/REPORT.md`, `/tmp/pa50-fix-52/file-hashes.json`, `/tmp/pa50-fix-52/hashes.json`, `/tmp/pa50-fix-52/audit.py`, `/tmp/pa50-fix-52/audit.log`, and preserved original bytes under `/tmp/pa50-fix-52/before/`.

The two initial review artifacts were read from their isolated worktrees (not copied or modified):

- A: `/mnt/c/Users/Administrator/.codex/worktrees/pa50-s3-review-a-ds-20261211-01/codex-call/docs/reviews/code-review-20261211-004353.md`.
- B: `/mnt/c/Users/Administrator/.codex/worktrees/pa50-s3-review-b-gpt56terra-20261211-01/codex-call/docs/reviews/code-review-20261211-004354.md`.

Both reviewed base `5a19304b4f07bd5d5a87a46173947ecd0861f16f` through head `b93af3e830e97db5bfe82ca2f126e50ad28d4bad`. The accepted finding set is exactly A's F-01 High, F-02 Medium, F-03 Low, F-04 Low. B's `F-PA50-S3-B-01` is mapped to the same V023 line-ending/pin root cause covered by F-03, not added as a fifth accepted finding or used to change its accepted severity. B described CRLF as committed bytes; A distinguished the 4,487-byte LF committed blob from the 4,580-byte CRLF checkout. The fix audit independently verifies the committed LF authority. Both observations motivated reproducible normalized pins while preserving exact packaged/source byte equality.

## 2. Accepted findings and fix evidence

### F-01 — High — S3 boundary test pins a PA25 hash that matches neither the committed nor the worktree file; the frozen unit suite cannot be green

Status: **已修复**.

`backend/src/test/java/com/onecall/archtests/architecture/CustomerOutboundCallTaskBoundaryTests.java:603` now hashes CRLF→LF normalized UTF-8 PA25 bytes and pins `8e6b7df6b00e7a5eec9e0e19ecde6157c19a7f30b5c4a2456e88004b57f51c6c`, replacing stale `95de017f5720c9b8a1924e020d5d61b9687053688627605ba46d549c05ac2639`. The tamper comparisons at line 610 use the same normalization and authoritative pin. Audit evidence verifies LF, CRLF and mixed inputs agree and meaningful token tampering remains rejected. Controller architecture 8/8 and fresh full Surefire 1424/1424 pass.

### F-02 — Medium — Frozen-docs test pins the CRLF worktree hash, so it fails on the LF checkout used by CI

Status: **已修复**.

`backend/src/test/java/com/onecall/archtests/architecture/CustomerOutboundCallTaskBoundaryTests.java:593` now normalizes docs14 CRLF→LF before hashing and pins committed LF SHA256 `4c1a823d5a989d274fbd4eff0bbf3250bbb3ca80ccf85d25d6226d01a86f895f`, replacing checkout-specific `68fa26681394b11f5a0eaf07b26f48e913c0673ba1499866ee19f8cdc2425aa6`. docs14 itself and OpenAPI handling are unchanged. The audit verifies newline-independent hashing; architecture and full Surefire results corroborate the correction.

### F-03 — Low — Raw V023 byte pins are checkout-line-ending dependent

Status: **已修复**.

`backend/src/test/java/com/onecall/archtests/architecture/CustomerOutboundCallTaskBoundaryTests.java:574` and `backend/src/test/java/com/onecall/archtests/container/OutboundTaskCancelIdentitySchemaIT.java:182` normalize V023 CRLF→LF before asserting 4,487 bytes and SHA256 `f797f04e10e7d764f63f98227b9b2b69d540f56482921e94d6815c9db032ed28`. Flyway CRC remains `-572904005`; exact SQL semantic and tamper assertions remain. `.github/workflows/ci.yml:4030` normalizes only the packaged V023 SHA input; exact raw packaged/source-resource equality, exactly one V023 entry, and the exact 23-migration inventory remain enforced. No migration bytes were edited. `.github/scripts/test_ci_validation.py` updates the decoded firewall-body expectation in lockstep, not the inventory or JAR-smoke bodies. Controller schema 12/12, firewall including 116 adversarial probes, full Failsafe 904/904, and helper 91/91 pass.

### F-04 — Low — Evidence and current-boundary docs claim an expiry Outbox event that the frozen plan forbids and the implementation does not emit

Status: **已修复**.

`backend/README.md:339`, `docs/operations/pa25-production-database-identity-provisioning-runbook.md:196`, and `docs/gateflow/pa50-customer-outbound-call-task-foundation-s3-implementation.md:17` now state that expired PENDING converges to EXPIRED without storing a cancel association and without emitting an expiry Outbox event, then returns NOT_CANCELLABLE. This corrects documentation to the existing contract/implementation; it does not introduce TASK_EXPIRED or change production behavior. Current README/runbook and common PA50 overlay pins were updated together in `CustomerOutboundCallTaskBoundaryTests.java:437`; predecessor pins and PA49 historical bytes remain unchanged. Architecture inverse/tamper and raw-byte audit checks pass.

## 3. Exact seven implementation-fix paths and SHA256 values

The following values reproduce `/tmp/pa50-fix-52/file-hashes.json` exactly. `raw` means file bytes; `lf` means CRLF→LF normalized bytes. Old/new refer to the bounded implementation fix, not this new artifact. All four fields are retained even where raw and LF coincide.

### 1. `.github/scripts/test_ci_validation.py`

- `old_raw_sha256`: `67a7792ec51d13e3e1ccd25f490a6131dbc301ecb619a439212d47a454ed5853`
- `new_raw_sha256`: `37e260f56e9bcda659b1644471b0dcc915ef0f3adc60bb59c3a2687879c84883`
- `old_lf_sha256`: `67a7792ec51d13e3e1ccd25f490a6131dbc301ecb619a439212d47a454ed5853`
- `new_lf_sha256`: `37e260f56e9bcda659b1644471b0dcc915ef0f3adc60bb59c3a2687879c84883`

### 2. `.github/workflows/ci.yml`

- `old_raw_sha256`: `2a22a9a55596bb76dc417c47a43251c8646f866d79afceb60a0055f6976cd4a4`
- `new_raw_sha256`: `cdac83243f33b4afea5889205245ab6ffdcc5451e476d10482814e097317192b`
- `old_lf_sha256`: `2a22a9a55596bb76dc417c47a43251c8646f866d79afceb60a0055f6976cd4a4`
- `new_lf_sha256`: `cdac83243f33b4afea5889205245ab6ffdcc5451e476d10482814e097317192b`

### 3. `backend/README.md`

- `old_raw_sha256`: `07b85f2359a99436b3da9f3cc0de55eac24f73c02c09e4997093f2d3135809d5`
- `new_raw_sha256`: `8715ae3ce2ee73cbe66f012f8e2a6c3c334c38b9a90e4069ed15d03996382804`
- `old_lf_sha256`: `8943cdff1e15eaca2357b183ea8ad90ba205a030d5a9542e9a08624f66ee7357`
- `new_lf_sha256`: `54e0239ba1caa9c928648bfb54b36483f3829665f4d4707d15490b2cbefb7344`

### 4. `backend/src/test/java/com/onecall/archtests/architecture/CustomerOutboundCallTaskBoundaryTests.java`

- `old_raw_sha256`: `ee32b2530cdce1382f6a23719058cc9f64cc6654636814503128183e96ffcc99`
- `new_raw_sha256`: `205531042e2f9c974ba352b48d03d6d0ebd670a4da02be17473506086ab466d1`
- `old_lf_sha256`: `ee32b2530cdce1382f6a23719058cc9f64cc6654636814503128183e96ffcc99`
- `new_lf_sha256`: `205531042e2f9c974ba352b48d03d6d0ebd670a4da02be17473506086ab466d1`

### 5. `backend/src/test/java/com/onecall/archtests/container/OutboundTaskCancelIdentitySchemaIT.java`

- `old_raw_sha256`: `05564ce78ca2d1651bb4c5d7e535df6113d72c0c51e7746c620e3bde41640faa`
- `new_raw_sha256`: `bef9fec880808311aec4cce3a9810f6818ccf302b0b28907cba332fcd5c5c22a`
- `old_lf_sha256`: `05564ce78ca2d1651bb4c5d7e535df6113d72c0c51e7746c620e3bde41640faa`
- `new_lf_sha256`: `bef9fec880808311aec4cce3a9810f6818ccf302b0b28907cba332fcd5c5c22a`

### 6. `docs/gateflow/pa50-customer-outbound-call-task-foundation-s3-implementation.md`

- `old_raw_sha256`: `d3481af5257d9546ed8ce1ff8046f23e5307e721c7d37c673b06647cfd6f7f97`
- `new_raw_sha256`: `58636ed01ea297cc96e1ebe2f5e391cc188237760bf70dcbacf05e7634c34a4d`
- `old_lf_sha256`: `d3481af5257d9546ed8ce1ff8046f23e5307e721c7d37c673b06647cfd6f7f97`
- `new_lf_sha256`: `58636ed01ea297cc96e1ebe2f5e391cc188237760bf70dcbacf05e7634c34a4d`

### 7. `docs/operations/pa25-production-database-identity-provisioning-runbook.md`

- `old_raw_sha256`: `3b46e3cfed717cc33462b5176f38e566221e5be83667d379c66ca578305b6fcb`
- `new_raw_sha256`: `1b727a0ff680b3f249219ccc52e640e6f74ae5af7c08914d7949a049156bf481`
- `old_lf_sha256`: `7670a709d623ede2a62b853999869ef27b2c6f1bbad519e76a2ee723a512e146`
- `new_lf_sha256`: `e79688d720e2abe92a7ffc3e44aabe4eaa86dabbd736221bf0109da454f764c4`

## 4. Overlay inverse and frozen-input integrity

`/tmp/pa50-fix-52/audit.log` records that removing only each PA50 overlay from both the before and after raw bytes yields exactly the same predecessor bytes; each raw PA49 historical tail also matches byte-for-byte. This is a raw-byte equality check, not merely equality after normalization. Architecture inverse and tamper tests also pass.

Unchanged predecessor LF SHA256 values:

- `backend/README.md`: `913709e8ed49c39f897412cdfac7ea55a114644c08116732beda66f555a5d4db`.
- `docs/operations/pa25-production-database-identity-provisioning-runbook.md`: `c2428d180a55be7a971df73905ba46c121f8307b1f19753fcc69f023e46dc7cc`.

The common PA50 overlay LF SHA256 changes from `64d782a6ed4fdb9bf09417b9e6ec052cfed7817c5490bb740596f7f100d8c073` to `e5b364fcf47fb21ea7bbdf6415d468a9ae91a93b839f2141beeceb3183fa215d`. The firewall decoded-body SHA256 changes from `d6bacbbd1c5b56c9ef31c8eb091b128e1c5819e7e9b9105552eaed19aa8184c6` to `dbd60522910326eff1a18ad0d93bac1490f9304003444aebb6f154180ce58e92`; inventory and JAR-smoke decoded-body hashes are unchanged.

V001–V022, OpenAPI (`api/openapi/onecall-v1.openapi.yaml`), and docs12/13/14/15/17 remain unchanged. The fix audit compared these against HEAD with checkout line endings normalized; the initial review also found no frozen-contract changes in its reviewed range. The accepted plan and Control are outside the seven-path fix diff. The artifact task does not edit any of these inputs or any source, tests, CI, existing docs, evidence, or reviews.

## 5. Validation commands and results

Results below are supplied implementation/Controller evidence, not new executions by this artifact task. Maven commands run from `backend`; the implementation environment used `JAVA_HOME=/opt/jdk21`, Temurin 21.0.13+9 and `/opt/maven-3.9.9/bin/mvn` on PATH.

| Command / validation | Result | Evidence |
| --- | --- | --- |
| `mvn -B -ntp -DskipTests test-compile` | Exit 0; 276 test source files compiled | `/tmp/pa50-fix-52/test-compile.log` |
| `mvn -B -ntp -Dtest=CustomerOutboundCallTaskBoundaryTests test` | Controller 8/8; zero failures/errors/skips; BUILD SUCCESS | `/tmp/pa50-s3-review-fix-architecture.log` |
| `mvn -B -ntp -Pcontainer-smoke -Dit.test=OutboundTaskCancelIdentitySchemaIT failsafe:integration-test failsafe:verify` (targeted schema gate) | Controller 12/12; zero failures/errors/skips; BUILD SUCCESS; PostgreSQL 16.16; completed 2026-12-11 01:13:53 +08:00 | `/tmp/pa50-s3-review-fix-schema-it.log` |
| Fresh full unfiltered `mvn -B -ntp -Pcontainer-smoke verify` | BUILD SUCCESS; Surefire 1424/1424 plus Failsafe 904/904; zero failures/errors/skips; 1h33; completed 2026-12-11 02:48:00 +08:00 | `/tmp/pa50-s3-code-review-fix-full-verify.log` |
| Actual extracted CI `assert container smoke actually ran` body (`bash /tmp/pa50-fix-52/inventory.sh`) | Controller exit 0; source=CI=POM=XML: 159/1424 + 61/904 = 220/2328; 2329 annotation lines; 61 POM IT includes; historical identities retained | `/tmp/pa50-s3-review-fix-ci-inventory.log` |
| Actual extracted default/opt-in JAR smoke body (`bash /tmp/pa50-fix-52/jar-smokes.sh`) | Controller exit 0; default/web route probes pass, including PA50; no DB/verifier adapter; JVM cleaned up | `/tmp/pa50-s3-review-fix-ci-jar.log` |
| Actual extracted production-JAR firewall body (`bash /tmp/pa50-fix-52/firewall.sh`) | Controller exit 0; resource/inventory/hash and dependency policy pass; 116 adversarial probes | `/tmp/pa50-s3-review-fix-ci-firewall.log` |
| `python3 -B .github/scripts/test_ci_validation.py` | Exit 0; 91/91; OK | `/tmp/pa50-fix-52/ci-helper.log` and Controller supplied result |
| `mvn -B -ntp -DskipTests package` | Exit 0; fresh packaged JAR | `/tmp/pa50-fix-52/package.log` |
| `python3 -B /tmp/pa50-fix-52/audit.py` | Normalization/tamper, V023 bytes/SHA/CRC, raw overlay inverse, PA49 tails, protected paths and seven-path scope pass | `/tmp/pa50-fix-52/audit.log` |
| Scoped `git diff --check` | Exit 0; checkout LF→CRLF warnings only | `/tmp/pa50-fix-52/diff-check.log` |

The schema command records the equivalent targeted gate invocation; Maven log output establishes the Failsafe goals/result rather than preserving a shell command transcript. Likewise, extracted-body commands identify the preserved scripts corresponding to the Controller's actual workflow-block results, not a claim that their exact shell spelling was logged.

Architecture-log provenance: the task supplied `/tmp/pa50-s3-code-review-fix-architecture.log` with 8/8, but that exact filename is absent in this workspace. The available Controller log is `/tmp/pa50-s3-review-fix-architecture.log`, which independently records 8/8 and BUILD SUCCESS; `/tmp/pa50-fix-52/architecture.log` agrees. The supplied name is not silently treated as a file that was read.

### Environment limitations and subsequent closure

The implementation session initially could not access Docker: `docker info` exited 1 with permission denied on `/var/run/docker.sock`. Its opt-in JAR attempt exited 1 because the web JVM could not create a socket (`java.net.SocketException: Operation not permitted`, `/tmp/pa50-fix-52/web-boot.log:59`); only default startup/no-web/no-pool checks had passed then. Approval policy was `never`, with no escalation. Initial reviews also lacked independent Maven/container execution (including B's WSL Java initialization failure). These are historical limitations, not passing validations.

The later Controller schema run, fresh full unfiltered container-smoke verify, and complete JAR-smoke/firewall executions above supply the previously missing database/socket-enabled evidence. The initial inventory check alone used existing XML and was not a fresh database run; the later full verify is the fresh execution authority. This artifact task only reads evidence and writes this file; it neither reruns builds nor claims independent runtime reproduction. The workspace `.git` contains a Windows-only `D:/` gitdir path; the fix report used explicit read-only Git metadata at `/mnt/d/codex-call/.git/worktrees/codex-call17` without editing it.

## 6. Residual risks and next gate

- Protocol/Data and Acceptance/spec residuals remain outside this fix: protocol s3 is a pre-existing final FAIL despite fixtures 25/25 and A1 drift 0 (A0 status/registry/column drift 8/6/40); acceptance s1/s2 retain their pre-existing invalid-arguments failures involving the docs19 section 7.1 table header. They are not converted to PA50 passes by Maven success.
- Production deployment still depends on separately provisioned exact-three-role outbound-task LOGIN, D06/PHONE_NUMBER provider and key custody, trusted masked display configuration, TLS/pg_hba, rotation, pool-drain/session policy, and telemetry. Local tests do not establish production provisioning or hosted CI status.
- Real telephony, call/claim, provider, evidence, reservation and scheduler behavior remains in later work units, not implemented or authorized by this fix record.
- Normalized content pins intentionally tolerate checkout newline conversion; raw package/source equality, semantic/tamper assertions, immutable predecessor bytes and exact inventories remain required. Fresh isolated reassessment remains pending; the fixed statuses record implementation/evidence closure, not a subsequent review verdict.

Next gate: **`re-review`** only. No merge, approval, readiness declaration, reviewer dispatch, hosted-CI/external action, commit, push, PR, or review is performed or authorized by this artifact task. No Git state or existing artifacts are modified.
