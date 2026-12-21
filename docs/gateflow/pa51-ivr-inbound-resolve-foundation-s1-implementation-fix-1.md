# PA51 S1 implementation fix 1 — bounded fixture closure

Runtime/task: `pa51-inbound-resolve-s1-fix1-gpt-20261219-01` (fresh GPT implementation-fix agent).
Work unit: `PA51-ivr-inbound-resolve-foundation`; bounded S1 fix 1 only.
Starting and final HEAD: `9c0763d164e317e26007af0c3610670ef325b208`.
Date: December 19, 2026, Asia/Shanghai. Gate remains implementation; no code review or gate adjudication is performed.

## Completion status and authority

**Bounded fixture fix COMPLETE; mandatory local validation GREEN; no unresolved implementation-fix blocker.** Full native unfiltered verification passed 168 classes/1478 unit methods and 65 classes/944 integration methods, zero failures/errors/skips and no setup pseudocases. This supersedes neither the historical failed run nor Controller authority: the original S1 implementation artifact and failed diagnostics remain unchanged. Controller owns acceptance and any next gate. No hosted-CI, deployment, production-readiness or actual telephony claim is made.

Authority is the user's December 18, 2026 confirmation recorded in Control's `PA51 bounded allowlist amendment confirmed` and `PA51 fixture allowlist plan amendment recorded`, the amended accepted plan §§7/9/10 and plan-fix-4. It authorizes precisely the two existing fixture edits for PA51-S1-B1/B2 and this new evidence artifact. The entire uncommitted S1 draft was preserved. No product, migration, ACL, schema, OpenAPI, CI, POM, plan, Control, previous implementation artifact, other test or historical evidence file was edited by this task.

## Exact fixture changes

- `CustomerOutboundCallTaskFixture.java`: retain `base.start("22")` and its historical base. The following unbounded migration asserts exactly two executions; exact applied versions `023`, `024`; exact ordered scripts `V023__outbound_task_cancel_identity.sql`, `V024__ivr_callerless_rejected_call.sql`; successful Flyway validation; exact ordered applied history `001` through `024`; current version `024`; and no pending migrations. No historical explicit target or V023-only schema case is changed.
- `OperationsOrderReadFixture.java`: exact ERROR bean set is now `errorWitnessRegistration`, `operationsErrorBoundaryFilterRegistration`, `ivrBoundaryFilterRegistration`. Before applying the fixture-only offset, both production registrations independently assert `Ordered.HIGHEST_PRECEDENCE` (-2147483648). Both receive the same +1 offset (-2147483647), retain equal precedence, and are asserted exactly at that value. The witness remains -2147483648 and is asserted strictly earlier than each. There is no invented IVR-versus-Operations order, witness tie, missing/hidden registration, disabled filter or dispatcher change. All existing ERROR/auth/route/least-privilege assertions and test methods remain intact.

Production configurations were read directly: `IvrWebConfiguration` registers REQUEST+ERROR at HIGHEST_PRECEDENCE; `OperationsWebConfiguration` registers its ERROR boundary at the same precedence. Neither production file was modified.

| Fixture | Intake bytes / SHA256 | Fixed bytes / SHA256 |
| --- | --- | --- |
| `CustomerOutboundCallTaskFixture.java` | 16072 / `f6e5a1b58903346bf1dcc3a26a9eeeff14b374e94f18eb1d0730e962e092985c` | 16855 / `acaf61016a7c72d07a3d50820532514b38f8e16d4d1e926d0a3ccb8fa28a21c6` |
| `OperationsOrderReadFixture.java` | 23718 / `3fbf6e8611d0586e7cfffcd3c1e98561bcd814447084fa875860663411e44b3a` | 24652 / `2068872a1663e1473b160b724c5ed1062c03c59bfc0df02bf2a38396354747de` |

## Native runtime and raw evidence

Raw logs, authentic report copies, extraction bodies, proof JSON and probe drivers are retained under `/tmp/pa51-s1-fix1-evidence/`. No passing XML was fabricated. Full-run reports reside in `full-verify/surefire-reports` and `full-verify/failsafe-reports`, with original reports still in `backend/target`. Focused report copies are separately named by invocation. Report SHA256 manifests are in `exact-inventory-proof.json`.

Validation environment:

```bash
export JAVA_HOME=/opt/jdk21
export PATH=/opt/jdk21/bin:/opt/maven-3.9.9/bin:/opt/node-v22.23.4-linux-x64/bin:/usr/local/bin:/usr/bin:/bin
export GIT_DIR=/mnt/d/codex-call/.git/worktrees/codex-call50
export GIT_WORK_TREE=/mnt/c/Users/Administrator/.codex/worktrees/pa51-ivr-inbound-resolve/codex-call
```

Native Temurin 21.0.13+9, Maven wrapper 3.9.9, Node 22.23.4, Docker client/server 29.1.3; real PostgreSQL 16.16 containers. Version commands `java -version`, `(cd backend && ./mvnw -version)`, `node --version`, `docker version` each exit0 in this environment (`native-versions.log`). Initial read-only runtime discovery found inherited PATH selected a different Java21 and direct `/opt/maven-3.9.9/bin/mvn -version` exited1 before PATH correction; all actual validations use the explicit native environment above and the pinned wrapper. No Windows Java or Docker substitute is used.

## Every validation rerun

Commands are exact argument renderings; cwd `.` means workspace root. Log names are `<label>.log` under the evidence root. Totals are tests/failures/errors/skips. The full invocation had **no artificial short cap**, no test selection and no skip flags; it ran 6158.823 seconds, from 17:52:32 to 19:35:10 +08:00 on December 19, 2026.

| Label / cwd | Exact command | Exit | Seconds | Report totals |
| --- | --- | ---: | ---: | --- |
| focused-pa50 / `backend` | `./mvnw -B -ntp -Pcontainer-smoke -Dit.test=CustomerOutboundCallTasksIT,CustomerOutboundCallTaskConcurrencyIT,CustomerOutboundCallTaskCancellationIT,OutboundTaskCancelIdentitySchemaIT verify` | 0 | 572.442 | surefire: 168 XML, 1478/0/0/0; failsafe: 4 XML, 48/0/0/0 |
| focused-operations / `backend` | `./mvnw -B -ntp -Pcontainer-smoke -Dit.test=OperationsOrdersReadIT,OperationsOrderReadRoleLeastPrivilegeIT verify` | 0 | 421.677 | surefire: 168 XML, 1478/0/0/0; failsafe: 2 XML, 11/0/0/0 |
| focused-pa51 / `backend` | `./mvnw -B -ntp -Pcontainer-smoke -Dit.test=IvrInboundResolveIT,IvrInboundResolveConcurrencyIT,IvrInboundResolveRollbackIT,IvrCallerlessRejectedCallSchemaIT verify` | 0 | 1045.531 | surefire: 168 XML, 1478/0/0/0; failsafe: 4 XML, 40/0/0/0 |
| clean-unit / `backend` | `./mvnw -B -ntp clean test` | 0 | 411.235 | surefire: 168 XML, 1478/0/0/0 |
| unit-reports / `.` | `python3 -B .github/scripts/ci_validation.py unit-reports` | 1 | 1.137 | See outcome/probes below |
| full-verify / `backend` | `./mvnw -B -ntp -Pcontainer-smoke verify` | 0 | 6158.823 | surefire: 168 XML, 1478/0/0/0; failsafe: 65 XML, 944/0/0/0 |
| ci-helper / `.` | `python3 -B -m unittest discover -s .github/scripts -p test_ci_validation.py` | 0 | 1.618 | See outcome/probes below |
| openapi-install / `api/openapi` | `npm ci` | 0 | 74.671 | See outcome/probes below |
| openapi-check / `api/openapi` | `npm run check:s3` | 0 | 56.884 | See outcome/probes below |
| actual-inventory / `backend` | `bash -euo pipefail /tmp/pa51-s1-fix1-evidence/inventory.sh` | 0 | 4.367 | See outcome/probes below |
| inventory-probes / `.` | `python3 -B /tmp/pa51-s1-fix1-evidence/run_inventory_probes.py` | 0 | 41.31 | See outcome/probes below |
| actual-jar-smokes / `backend` | `bash -euo pipefail /tmp/pa51-s1-fix1-evidence/jar-smokes.sh` | 0 | 12.204 | See outcome/probes below |
| actual-firewall / `backend` | `bash -euo pipefail /tmp/pa51-s1-fix1-evidence/firewall.sh` | 0 | 7.5 | See outcome/probes below |
| firewall-probes / `.` | `python3 -B /tmp/pa51-s1-fix1-evidence/run_firewall_probes.py` | 0 | 24.654 | See outcome/probes below |
| exact-inventory / `.` | `python3 -B /tmp/pa51-s1-fix1-evidence/exact_inventory.py` | 0 | 6.098 | See outcome/probes below |
| fresh-unit-reports / `.` | `python3 -B .github/scripts/ci_validation.py unit-reports` | 0 | 1.586 | See outcome/probes below |
| stale-unit-reports / `.` | `python3 -B .github/scripts/ci_validation.py unit-reports` | 1 | 0.077 | See outcome/probes below |
| git-preflight / `.` | `bash /tmp/pa51-s1-fix1-evidence/git-preflight.sh` | 0 | 7.684 | See outcome/probes below |
| git-missing-git_dir / `.` | `bash /tmp/pa51-s1-fix1-evidence/git-preflight.sh` | 1 | 0.005 | See outcome/probes below |
| git-missing-git_work_tree / `.` | `bash /tmp/pa51-s1-fix1-evidence/git-preflight.sh` | 1 | 0.003 | See outcome/probes below |
| git-mismatched-work-tree / `.` | `bash /tmp/pa51-s1-fix1-evidence/git-preflight.sh` | 1 | 0.004 | See outcome/probes below |

### Preserved freshness diagnostic and correction

The first `unit-reports` invocation exited1 because the local driver incorrectly reset `CI_UNIT_STARTED_NS` to the validator's invocation time instead of the clean build's start. Its authentic stale-report rejection is retained in `unit-reports.log`; no source or report was changed to accommodate it. Re-executing the identical helper command with `CI_UNIT_STARTED_NS=1797673538611875842` (the actual clean build start) exited0, 168/1478 with zero failures/errors/skips (`unit-reports-correct-start.log`, exit recorded in `unit-reports-correct-start.exit`). After the full build the identical command with `CI_UNIT_STARTED_NS=1797673952205193676` also exited0 (`fresh-unit-reports.log`). The future-start negative (`stale-unit-reports.log`) exits1 with `missing/invalid current-run CI_UNIT_STARTED_NS`; actual stale-file sensitivity is separately demonstrated below. This was an evidence-driver timestamp error, not an intrinsic fixture/product failure or waived acceptance.

### Actual current CI extraction and equality

`prepare_post.py` extracts each complete unique named current workflow run body via `textwrap.dedent`, writes it as a shell file, and executes `bash -euo pipefail <file>` from `backend`. Using a file avoids Linux argv size limits; no body reduction or handwritten replacement occurs. The live unit assertion/message, complete historical sets and current exact method registry all execute.

| Actual workflow body | Extracted bytes | SHA256 |
| --- | ---: | --- |
| `assert container smoke actually ran` | 219164 | `bbf1e7ef1ccdc58af3ca10d2c1d8c308c2751a6f7bb81dfa787e40b53c85e91c` |
| `default and opt-in web jar smokes` | 16923 | `24069426a1879de06b5401936640d83d7a44efee6a5ffec17c1b4cac06e129ec` |
| `production jar dependency firewall` | 26033 | `06ae47a73a08364a604f425b614dbacb70deecedeb70ec80aa22b844a26a98d9` |

Actual extracted inventory positive exits0. Independently executing the same actual Python body and comparing its computed registries to source, POM and fresh reports exits0 (`exact_inventory.py`, `exact-inventory.log`, `exact-inventory-proof.json`). Equality is exact `(class, method)` set equality and audience equality, not arithmetic alone: **168/1478 +65/944 =233/2422; 2423 annotation lines; 65 distinct explicit POM includes**. Historical method identities and projected totals remain intact. Each XML suite has unique class/method identities, matching declared testcase counts and expected classname, and zero failure/error/skipped children. No setup pseudocases, duplicates, missing/extra identities, stale files or filtered-inventory waiver.

Full build start ns: `1797673952205193676`. Oldest Surefire XML mtime ns: `1797673975661434700`; oldest Failsafe: `1797674364317628200`. Every XML mtime is after the full invocation start; independent SHA256 manifests preserve every authentic report's identity.

### Actual inventory mutation probes

All mutations run exclusively in disposable copies of authentic fresh reports/source/POM/workflow. Both unmodified controls exit0; all26 negatives exit1. Report-family probes independently exercise count drift, missing/extra/duplicate/renamed/misclassified methods, skip/failure/error and count-correct substitution. Source identity deletion/rename/duplication, POM audience drift and independent live1478 literal/error-message changes reject. The latter execute the actual CI helper suite. No mutation is made in the working tree or accepted reports.

| Probe | Actual exit | Raw log |
| --- | ---: | --- |
| `control` | 0 | `inventory-probe-control.log` |
| `surefire-count` | 1 | `inventory-probe-surefire-count.log` |
| `surefire-missing` | 1 | `inventory-probe-surefire-missing.log` |
| `surefire-extra` | 1 | `inventory-probe-surefire-extra.log` |
| `surefire-duplicate` | 1 | `inventory-probe-surefire-duplicate.log` |
| `surefire-renamed` | 1 | `inventory-probe-surefire-renamed.log` |
| `surefire-misclassified` | 1 | `inventory-probe-surefire-misclassified.log` |
| `surefire-skipped` | 1 | `inventory-probe-surefire-skipped.log` |
| `surefire-failures` | 1 | `inventory-probe-surefire-failures.log` |
| `surefire-errors` | 1 | `inventory-probe-surefire-errors.log` |
| `surefire-count-correct-substitution` | 1 | `inventory-probe-surefire-count-correct-substitution.log` |
| `failsafe-count` | 1 | `inventory-probe-failsafe-count.log` |
| `failsafe-missing` | 1 | `inventory-probe-failsafe-missing.log` |
| `failsafe-extra` | 1 | `inventory-probe-failsafe-extra.log` |
| `failsafe-duplicate` | 1 | `inventory-probe-failsafe-duplicate.log` |
| `failsafe-renamed` | 1 | `inventory-probe-failsafe-renamed.log` |
| `failsafe-misclassified` | 1 | `inventory-probe-failsafe-misclassified.log` |
| `failsafe-skipped` | 1 | `inventory-probe-failsafe-skipped.log` |
| `failsafe-failures` | 1 | `inventory-probe-failsafe-failures.log` |
| `failsafe-errors` | 1 | `inventory-probe-failsafe-errors.log` |
| `failsafe-count-correct-substitution` | 1 | `inventory-probe-failsafe-count-correct-substitution.log` |
| `source-rename` | 1 | `inventory-probe-source-rename.log` |
| `source-missing` | 1 | `inventory-probe-source-missing.log` |
| `source-duplicate` | 1 | `inventory-probe-source-duplicate.log` |
| `pom-misclassification` | 1 | `inventory-probe-pom-misclassification.log` |
| `live-literal` | 1 | `inventory-probe-live-literal.log` |
| `live-message` | 1 | `inventory-probe-live-message.log` |
| `restored-control` | 0 | `inventory-probe-restored-control.log` |

### Helper, OpenAPI, JAR and firewall

- Actual CI helper suite: **91 tests, exit0**, retaining positive/negative/freshness/completeness and all prior adversarial tests (`ci-helper.log`).
- Additional actual helper execution against disposable copies of the real fresh168/1478 XML: positive control0; stale actual report1 with `stale/ambiguous test report`; missing actual report1; unexpected duplicate report1; restored control0. `helper-real-report-probes.log` and `.json`; inline `python3 -B` driver exits0. Future-start CLI negative is distinct from these actual stale-file probes.
- OpenAPI `npm ci` and `npm run check:s3` exit0: lint/generate/typecheck and exact49 operations, surfaces18/21/6/3/1, no doc-map/A0 drift. No OpenAPI source changed.
- Fresh full-build JAR `backend/target/onecall-runtime-0.0.1-SNAPSHOT.jar` passes the actual extracted default/opt-in web smokes: **420 HTTP probes**,210 default and210 custom error-path, fail-closed resolve/unavailable trust and route/error no-store/privacy coverage. No fake production verifier/cipher, servlet/pool in default batch mode or lingering smoke JVM.
- Actual current dependency firewall exits0: preserved **116 adversarial probes**, baseline37/34, ssm72/65, counterparts64, dependency-only8, packager1. Current JAR/source migration resources remain exact.
- Supplemental actual firewall probes: control0, missing V0241, duplicate V0241, renamed V0241, V024 checksum corruption1, predecessor byte corruption1, real compiled permissive ingress provider1, restored control0. Every probe executes the actual current firewall; disposable artifacts only.

| Firewall probe | Actual exit | Raw log |
| --- | ---: | --- |
| `control` | 0 | `firewall-probe-control.log` |
| `missing-v024` | 1 | `firewall-probe-missing-v024.log` |
| `duplicate-v024` | 1 | `firewall-probe-duplicate-v024.log` |
| `renamed-v024` | 1 | `firewall-probe-renamed-v024.log` |
| `checksum-v024` | 1 | `firewall-probe-checksum-v024.log` |
| `predecessor-byte-corruption` | 1 | `firewall-probe-predecessor-byte-corruption.log` |
| `permissive-ingress-provider` | 1 | `firewall-probe-permissive-ingress-provider.log` |
| `restored-control` | 0 | `firewall-probe-restored-control.log` |

## V024 and immutable predecessor raw witnesses

`python3 -B /tmp/pa51-s1-fix1-evidence/witnesses.py` exits0 (`migration-witnesses.log`, `.json`). V024 equals the accepted plan's sole SQL fence byte-for-byte: **529 bytes,13 LF-terminated lines**, SHA256 `5e2f224d9bbae17532e4722fc08fdd31e2269e57d345c680202f64e4eb8ae006`, Flyway unsigned line CRC32 **4008451382**, signed **-286515914**. Exactly24 migration resources. Each predecessor passes plan §7.6 LF SHA/line CRC and byte-for-byte raw SHA equality against both fresh intake and retained pre-S1 raw manifest. Raw (CRLF where present) hashes are intentionally distinct from LF hashes; no normalization is mistaken for raw immutability. All452 ACL tuples remain unchanged; no ACL source or provisioning edit is made, and full least-privilege/provisioning ITs pass.

| Immutable predecessor | Raw bytes | Raw SHA256 | Signed Flyway CRC32 |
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

## Exact authored scope and unchanged-product proof

Only task-authored repository paths:

1. `backend/src/test/java/com/onecall/archtests/container/CustomerOutboundCallTaskFixture.java`
2. `backend/src/test/java/com/onecall/archtests/container/OperationsOrderReadFixture.java`
3. `docs/gateflow/pa51-ivr-inbound-resolve-foundation-s1-implementation-fix-1.md`

Fresh intake `before.json` hashes all2985 tracked/nonignored untracked regular files, including the complete S1 draft. The task-specific scope checker compares every intake hash to final bytes, rejects any other authored path/deletion, checks unchanged HEAD and empty index, and runs `git diff --check`. Before artifact creation it proves exactly the two fixture deltas and preserves the other2983 intake paths. After artifact creation exactly the three paths above are permitted. This is a task delta, not a claim that the intentionally dirty S1 tree is clean. Raw fixture before/after diffs are preserved as `<Fixture>.java.diff` in the evidence root. No new test method/class/annotation/POM include is added.

`python3 -B /tmp/pa51-s1-fix1-evidence/scope_proof.py` exits0; `git diff --check` exits0 (existing LF-to-CRLF warnings are not whitespace errors); `git diff --cached --quiet` exits0. Git preflight with supplied environment exits0; removing either GIT_DIR or GIT_WORK_TREE and deliberately mismatching the worktree each exits1. No metadata repair, staging, commit, branch, push, PR, merge, approval, reviewer request, external comment, issue operation or subagent occurred. No product source/schema/ACL/OpenAPI/CI/POM or existing evidence was changed; no assertion was relaxed outside the precisely authorized fixture expectations.

## Residual owners and stop boundary

- Q1: IVR/Security/Platform own verified ingress/body/line attribution; Q2: Product/Finance/Entitlement with IVR/Backend own approved consent/prompt/allocation/bounds/cutoff inputs; Q3: Security/Database/SRE own separate credentials, TLS/pg_hba and compatible D06/D08 keys/independent HMAC. Missing inputs keep the feature unavailable.
- R1: IVR/Telephony own real durable B-leg/redial switch acceptance. R2: cooperating lifecycle writer owners retain integration responsibility. R3: Backend/CI and Controller retain strict inventory/inverse/allowlist closure and gate adjudication. R4: Protocol/Data and Acceptance/spec owners retain historical validator drift; those prior outcomes are not rewritten.
- R5: Backend/Database/Security/SRE own uncertain-commit reconciliation and decryptable historical-key retention.
- R6 remains application-only: Backend/IVR own sole-authorized-writer verification/codec/transaction enforcement; Database/IVR/Backend own writer inventory and nonzero/unknown scan triage; Database/SRE own bounded privileged read-only scan/paging/completeness. The real direct-role capability and previous checked4/incompatible3 evidence are not eliminated or reclassified by a fixture fix. No new scanner/trigger/grant/repair.
- R7: Database/SRE/Platform with Backend retain PA25-before/separate-LOGIN sequencing and credential readiness; passing fixture evidence does not authorize production provisioning or expand PA25 topology.

PA51-S1-B1 and PA51-S1-B2 are technically closed by the two bounded fixture changes and required green reruns. No intrinsic failure remains. **Stop after this artifact at the implementation gate.** No code review, automatic acceptance or later-gate transition is performed.
