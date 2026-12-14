# PA50 S2 code-review fix1 evidence

Task label: `pa50-s2-code-review-fix1-gpt61sol-20261210-19`
Gate: PA50 S2 code-review fix1 only
Entry branch: `codex/pa50-customer-outbound-call-task-foundation`
Entry HEAD: `be3644c222917504f0a666ccf04feff16a3ebdb8`
Implementation checkpoint: `25c8a11b4b8a0e362c840de2909f1ac8e66d430b`

## Controller-accepted findings addressed

- PA50-S2-A-F1: Corrected the S1-to-S2 accounting annotation to 3 CI + 4 production Java + 14 existing test/support + 1 S2 evidence + 1 Control = 23, identifying the four fix2 test paths. This correction does not assert a new full-gate result.
- PA50-S2-A-F2: Added subcases inside existing service test methods, retaining all test identities. For both a newly observed caller key and a newly observed subject key, each of two transactions first sees an empty candidate set, acquires the initial caller lock, then discovers a key outside the held set. The test asserts SERVICE_UNAVAILABLE, exactly two begins and caller locks, two rollbacks, no third transaction, and no subsequent locks, mutation, outbox, display, activation, or cipher interaction.
- A synthetic SQLException with SQLState 23505 and a public server-error/getConstraint shape exercises the real catch and reflective classification path. It asserts the first transaction restores and rolls back before classification and before the second transaction starts. The idempotency constraint case returns the original same-key task as a read-only replay; both known constraints also exercise a missing-identity decision yielding OUTBOUND_TASK_CONFLICT, proving the second decision does not insert. Each case checks exactly one initial insert and seal, no event or replacement/expiry, and no second seal or insert. The single open is the existing fresh sealed-phone roundtrip; the test does not open old ciphertext. All numbers are synthetic fixtures.

## Validation

- `JAVA_HOME=/opt/jdk21 PATH=/opt/jdk21/bin:$PATH backend/mvnw -f backend/pom.xml -DargLine=-javaagent:/root/.m2/repository/org/mockito/mockito-core/5.23.0/mockito-core-5.23.0.jar -Dtest=CustomerOutboundCallTaskServiceTests,CustomerOutboundCallTaskBoundaryTests test`: BUILD SUCCESS on Java 21.0.13; service 6/6 and boundary 5/5, zero failures/errors/skips. An initial run exposed an incorrect test expectation that no cipher open occurs; the existing seal implementation opens its freshly sealed fixture for a roundtrip. The final test asserts precisely that one fresh-envelope open and no second open.
- `PYTHONDONTWRITEBYTECODE=1 python3 .github/scripts/test_ci_validation.py`: 91 tests passed.
- `git --git-dir=/mnt/d/codex-call/.git/worktrees/codex-call17 --work-tree="$PWD" diff --check`: passed, with Git LF-to-CRLF conversion warnings only. The new evidence artifact was separately checked for trailing whitespace when written.
- Source inventory: Surefire 159 classes/1409 methods, Failsafe 59/877, total 218/2286, 2287 annotation lines. All 2286 test identities remain unchanged: all other test source files match entry hashes, and the edited class's method names and order match entry HEAD. Sorted identity set SHA-256 `531292ad2f9e346b9547019c7a248cf94cf6c2f55c88ed4e83c24fa4b3854e5b`.

## Scope and integrity

The entry snapshot covered 2,906 tracked/untracked non-private files, excluding every `.codex` or `.pa8-*` path component. Its SHA-256 (sorted JSON manifest) is `2d26429f2ebb8328e524b6f065a53e98cd01d412269ed622c9373769feda2ede`. Before writing this artifact, a comparison confirmed exactly two changed entry files, no additions/removals, and 2,904 other files byte-identical. Their final SHA-256 values were:

- `backend/src/test/java/com/onecall/core/ivr/internal/customeroutboundtask/CustomerOutboundCallTaskServiceTests.java`: `db730633868524540e0cb79c8e9d354035420e0e3ce83f1e2b102f7354e3ecd0`
- `docs/gateflow/pa50-customer-outbound-call-task-foundation-s2-implementation.md`: `6cd1beae897d5eaa5035b7e5c97d48c606762641efd10ade4f071ac2fb466ef5`

This artifact is the sole new non-private file and the final file-writing operation. No production, frozen, private, migration, role, plan, POM, README, or product behavior was changed. No staging, commit, push, PR action, review, acceptance, or S3 action was performed.

These are mock-backed tests of transaction ordering and classification; they do not establish actual PostgreSQL rollback or concurrency behavior. Existing S2 evidence records the controller-supplied full-gate results and the pre-existing protocol/acceptance validator residuals; this fix does not rerun or alter those results.
