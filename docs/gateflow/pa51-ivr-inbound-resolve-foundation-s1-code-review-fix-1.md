# PA51 S1 code-review fix 1 — bounded test corrections

Status: **Accepted findings corrected; required local validation passed. Stop at the code-review fix artifact.** This is not acceptance, re-review, production readiness or authorization for a gate transition.

- Task: `pa51-s1-review-fix1-gpt-20261221-093500`; date: 2026-12-21; implementation agent: GPT / Codex CLI.
- Primary worktree: `/mnt/c/Users/Administrator/.codex/worktrees/pa51-ivr-inbound-resolve/codex-call`.
- Starting and final HEAD: `9c0763d164e317e26007af0c3610670ef325b208`; branch remains `codex/pa51-ivr-inbound-resolve-foundation`.
- Raw evidence root: `/tmp/pa51-s1-code-review-fix1-20261221-JZqIW3`. Logs, exact argument vectors, authentic XML snapshots, disposable checkout, scripts and failed probe diagnostics remain there.
- Authority: Control's PA51 S1 implementation completion, independent A/B review intake and fix-1 entry; accepted plan and plan-fix-4; imported reviews `code-review-20261221-091634.md` and `code-review-20261221-092641.md`; original final implementation-fix-1 evidence. These binding inputs were read and preserved, not rewritten.

## Accepted findings and exact edits

1. **PA51-CR-F1 (Reviewer A, low):** the boundary registry declared 112 paths instead of the user-confirmed 114-path closure. Added exactly `backend/src/test/java/com/onecall/archtests/container/CustomerOutboundCallTaskFixture.java` and `backend/src/test/java/com/onecall/archtests/container/OperationsOrderReadFixture.java` to `ALLOWLIST`, retaining every original entry; changed only its size pin from 112 to 114. No production inventory count changed.
2. **Reviewer B F1 (medium):** the two V024 worktree-byte tests rejected a legitimate uniform CRLF checkout. Each class now has a private `canonicalV024` helper. If CR occurs, the raw input must be 542 bytes and removing CRLF pairs must leave neither CR nor LF. Only CRLF is then replaced with LF. Existing downstream assertions still require 529 normalized bytes, no CR and exact SHA256 `5e2f224d9bbae17532e4722fc08fdd31e2269e57d345c680202f64e4eb8ae006`. The schema test still checks terminal `RESET ROLE;\n`, line-based Flyway CRC32 `-286515914`, actual history checksum and every database behavior. The boundary's existing predecessor, OpenAPI and firewall assertions remain intact.

Consequently canonical 529-byte LF and its sole uniform 542-byte / 13-pair CRLF conversion pass; lone CR, mixed endings, wrong sizes and changed content fail. The SHA256 pins the exact canonical text and its 13 LF lines. No generic predecessor normalization behavior changed. No test method was added, removed or renamed: exact before/after method identity sets remain six boundary methods and ten schema methods.

## Native environment and command ledger

All Maven validation uses the native wrapper, not Windows Java/Maven, with:

```sh
export JAVA_HOME=/opt/jdk21
export PATH=/opt/jdk21/bin:/opt/maven-3.9.9/bin:/opt/node-v22.23.4-linux-x64/bin:/usr/local/bin:/usr/bin:/bin
export GIT_DIR=/mnt/d/codex-call/.git/worktrees/codex-call50
export GIT_WORK_TREE=/mnt/c/Users/Administrator/.codex/worktrees/pa51-ivr-inbound-resolve/codex-call
```

The orchestration command, from the primary repository root, was `python3 -B /tmp/pa51-s1-code-review-fix1-20261221-JZqIW3/validate.py` (exit 0). That preserved script records the exact copy/materialization and report-archive operations. `results.json` records each subprocess's exact argv, absolute cwd, exit and measured wall-clock elapsed seconds; `<label>.log` contains combined raw stdout/stderr. The full Maven run has no test selection, skip flag, timeout or artificial cap.

| Label | Cwd | Exact command | Exit | Elapsed seconds | Authentic outcome |
| --- | --- | --- | ---: | ---: | --- |
| `focused-lf` | `/mnt/c/Users/Administrator/.codex/worktrees/pa51-ivr-inbound-resolve/codex-call/backend` | `./mvnw -B -ntp -Pcontainer-smoke -Dtest=IvrInboundResolveBoundaryTests -Dit.test=IvrCallerlessRejectedCallSchemaIT verify` | 0 | 175.587 | Fresh selected XML: 1 unit class / 6 methods; 1 IT class / 10 methods; zero failures/errors/skips. |
| `focused-crlf` | `/tmp/pa51-s1-code-review-fix1-20261221-JZqIW3/disposable-crlf/backend` | `./mvnw -B -ntp -Pcontainer-smoke -Dtest=IvrInboundResolveBoundaryTests -Dit.test=IvrCallerlessRejectedCallSchemaIT verify` | 0 | 95.497 | 1 unit class / 6 methods; 1 PostgreSQL16 IT class / 10 methods; zero failures/errors/skips. |
| `ci-helper` | `/mnt/c/Users/Administrator/.codex/worktrees/pa51-ivr-inbound-resolve/codex-call` | `python3 -B -m unittest discover -s .github/scripts -p test_ci_validation.py` | 0 | 1.705 | 91 tests, OK. |
| `full-verify` | `/mnt/c/Users/Administrator/.codex/worktrees/pa51-ivr-inbound-resolve/codex-call/backend` | `./mvnw -B -ntp -Pcontainer-smoke verify` | 0 | 6407.437 | 168 unit classes / 1478 methods; 65 IT classes / 944 methods; zero failures/errors/skips/setup pseudocases. |
| `diff-check` | `/mnt/c/Users/Administrator/.codex/worktrees/pa51-ivr-inbound-resolve/codex-call` | `git diff --check` | 0 | 3.014 | No whitespace errors. |

The focused LF invocation reused the existing target directories. Its selected class XML and Maven log independently show **6/6 and 10/10**; `focused-lf-selected.json` enumerates those exact methods. The aggregate archive also includes old unrelated XML, so the aggregate numbers in that first `results.json` row are **not fresh full-suite evidence**. Nothing was falsified or silently removed. The disposable CRLF copy had no target directory and reports only 1/6 and 1/10. Before the unfiltered final run, only ignored Surefire/Failsafe report directories were removed; its archived 168/1478 and 65/944 reports are all from that run. Final full evidence is exclusively `full-verify.log` and `full-verify/{surefire,failsafe}-reports/`.

The schema logs identify real **PostgreSQL 16.16**, started through Testcontainers' `postgres:16` fixture, not a mocked database. Both focused runs exercise all ten schema methods, including actual V023-to-V024 migration/history CRC32 and role/catalog behavior.

## CRLF materialization and negative evidence

The primary V024 was never edited, converted or restored from a guessed source. `validate.py` copies the 2988 intake-listed repository files into `/tmp/pa51-s1-code-review-fix1-20261221-JZqIW3/disposable-crlf` using `shutil.copy2`, omitting ignored build outputs and private files. Only the disposable migration is materialized with:

```python
canonical = (root / sql).read_bytes()
assert len(canonical) == 529 and b"\r" not in canonical
(copy / sql).write_bytes(canonical.replace(b"\n", b"\r\n"))
```

The identical focused native Maven command in the ledger then runs **both affected classes** in that disposable copy. The production worktree is not used as a scratch conversion target. `migration-witnesses.json` records:

| Observation | Bytes | LF | CR | CRLF pairs | SHA256 |
| --- | ---: | ---: | ---: | ---: | --- |
| `primary_before` | 529 | 13 | 0 | 0 | `5e2f224d9bbae17532e4722fc08fdd31e2269e57d345c680202f64e4eb8ae006` |
| `disposable_crlf` | 542 | 13 | 13 | 13 | `c79d0281e9d99e4c32d2621276d7109aa22f68b10eb87dcf9af0e4895f90fcd5` |
| `primary_after_crlf` | 529 | 13 | 0 | 0 | `5e2f224d9bbae17532e4722fc08fdd31e2269e57d345c680202f64e4eb8ae006` |
| `primary_final` | 529 | 13 | 0 | 0 | `5e2f224d9bbae17532e4722fc08fdd31e2269e57d345c680202f64e4eb8ae006` |

Primary pre/post bytes are identical to intake. The CRLF SHA256 is `c79d0281e9d99e4c32d2621276d7109aa22f68b10eb87dcf9af0e4895f90fcd5`; normalization yields the unchanged canonical SHA256. The final primary file remains exactly 529 bytes / 13 LF / zero CR.

Additional disposable-only negative probes use `/tmp/pa51-s1-code-review-fix1-20261221-JZqIW3/EndingMutationProbe.java` to invoke the actual existing methods reflectively, without changing the test inventory. Ten invalid variants are rejected in **each** affected method: lone CR, mixed LF/CRLF, mixed endings padded to 542 bytes, lone CR at 542 bytes, changed same-length LF content, changed same-length CRLF content, extra LF, missing terminal LF, all-CR endings and invalid UTF-8. Total: **20/20 rejected with AssertionError**. A `finally` block restores the disposable file's original CRLF bytes.

- Initial command: `python3 -B /tmp/pa51-s1-code-review-fix1-20261221-JZqIW3/run_mutations.py`, cwd primary root; Java subprocess exit **1**, elapsed **0.744s**. All ten boundary variants rejected, then reflection on the schema class failed with `NoClassDefFoundError: org/flywaydb/core/Flyway` because the unit-only classpath excludes Flyway. This is a probe-runner classpath failure, not a passing schema result. Full diagnostics remain in `ending-mutations.log`, `ending-mutations.json` and `mutations-driver.log`.
- Corrected command: `python3 -B /tmp/pa51-s1-code-review-fix1-20261221-JZqIW3/run_mutations_retry.py`, cwd primary root; Java subprocess exit **0**, elapsed **0.941s**, **20/20** rejection probes pass. Only the external probe harness selects the recorded Failsafe classpath instead of Surefire's. Exact Java argv (including complete classpath) and absolute disposable cwd remain in `ending-mutations-retry.json`; raw output is `ending-mutations-retry.log`. No repository code or assertions were changed for this retry.
- Read-only intake tool discovery found `rg` unavailable under the required PATH; subsequent inspection used `grep`/`find`/`sed`. No tooling installation or environment mutation was needed.

## Authored scope and unchanged-state proof

Exactly three task-authored repository files:

1. `backend/src/test/java/com/onecall/archtests/architecture/IvrInboundResolveBoundaryTests.java`
2. `backend/src/test/java/com/onecall/archtests/container/IvrCallerlessRejectedCallSchemaIT.java`
3. `docs/gateflow/pa51-ivr-inbound-resolve-foundation-s1-code-review-fix-1.md` (this sole new artifact)

All repository edits use `apply_patch`. Temporary drivers, logs, copies and mutation probes are outside the primary repository under the unique evidence directory. Native builds only regenerate ignored outputs.

| Existing task file | Intake SHA256 | Final SHA256 |
| --- | --- | --- |
| `backend/src/test/java/com/onecall/archtests/architecture/IvrInboundResolveBoundaryTests.java` | `1faf0f079a73b7735ea431ef38f2fc9ad9813429267ac75c3e260c73eadffe76` | `9bd0224087601de6f8c7d3fbda71060fe1475fa706e2cb35a7215b63dc3db330` |
| `backend/src/test/java/com/onecall/archtests/container/IvrCallerlessRejectedCallSchemaIT.java` | `f0ae8b338d8107ecffa11c30cd8b6d591786fdf9bb6a35cf46b0ec765b14c35b` | `03da18de0237ceb5587ddb1896937721f24d47fa3158103e4169d55d021ab9f6` |

`intake.json` captures all **2988** tracked/nonignored untracked regular files, HEAD and index hash before edits; `intake-status.txt` records the intentionally dirty intake. `2986` other intake files remain byte-for-byte unchanged; there are no deletions. This includes the frozen implementation, fixtures, Control, plan/plan-fix-4, original and final implementation evidence, both imported reviews, V001–V024, production sources, schema/ACL/PA25 SQL, CI/POM and `.gitattributes`. Private `.codex` paths were neither written nor copied into the disposable validation tree.

Finalization is executed by `python3 -B /tmp/pa51-s1-code-review-fix1-20261221-JZqIW3/finalize.py` from the primary root; `finalization-results.json` records each scope/artifact subprocess with its exact command, cwd, exit and measured elapsed seconds, with raw logs beside it. Scope verification command from the primary root is `python3 -B /tmp/pa51-s1-code-review-fix1-20261221-JZqIW3/check_scope.py` (before artifact) and `python3 -B /tmp/pa51-s1-code-review-fix1-20261221-JZqIW3/check_scope.py --final` (after artifact). Their JSON/log files record elapsed time, exact changed-path sets, per-test hashes, unchanged test identities, exact allowlist set difference, V024 hash, HEAD and index hash. The final check requires exactly these three authored paths. It runs supplied-environment `git diff --check` and `git diff --cached --quiet`, both exit 0; bytewise index SHA256 remains `e328d776e69d0c03a5e35e88ab49d6b14dac5ce9c9ec98adc43248b99e652993`. The final check reads the artifact but never stages it. No index, HEAD, branch or remote-state mutation occurred. Historical dirty changes were not reset, reverted, staged or represented as clean.

## Residual owners and stop boundary

These test fixes do not discharge or reclassify the established external dependencies:

- Q1: IVR/Security/Platform retain ingress/body/node/line verification and Q7/Q15/Q25 deployment inputs. Q2: Product/Finance/Entitlement plus IVR/Backend retain approved consent/prompt/allocation/bounds/cutoff configuration. Q3: Security/Database/SRE retain D06/D08 keys, independent HMAC, credentials and TLS/pg_hba readiness. Missing inputs still fail closed.
- R1: IVR/Telephony own durable B-leg/redial real-line acceptance; R2: cooperating lifecycle/task/call writer owners retain integration and serialization responsibility.
- R3: Backend/CI and Controller own exact inventory/inverse/allowlist maintenance and subsequent gate adjudication. R4: Protocol/Data and Acceptance/spec owners retain inherited validator reconciliation; no old outcome was rewritten.
- R5: Backend/Database/Security/SRE retain uncertain-commit reconciliation and historical-key retention.
- R6 remains an application-only callerless invariant: Backend/IVR own sole-authorized-writer verification/codec/transaction enforcement; Database/IVR/Backend own external-writer inventory and scan triage; Database/SRE own bounded read-only scan completeness. Existing direct-role capability evidence is not erased; no new scanner/trigger/grant/repair is introduced.
- R7: Database/SRE/Platform plus Backend retain PA25-before/separate-LOGIN sequencing and credential readiness. Passing tests do not authorize production provisioning or expanded PA25 topology.

Both accepted code-review findings are technically remediated and the required local reruns pass. **No production, migration, schema, ACL, CI, POM, plan or prior-evidence change occurred.** Stop after this fix artifact. No acceptance/re-review, subagent, staging, commit, push, PR mutation, merge, approval, mark-ready, reviewer request, external comment or branch deletion was performed.
