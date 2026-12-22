# PA52 renewed Option A plan v2 — fix 6 evidence

Task: `pa52-plan-v2-fix6-gpt-20261221-220700` · Date: 2026-12-21 · Gate: `plan fix 6`.

## 1. Authority and plan-only outcome

**Plan-only amendment. No implementation, native validation or acceptance.**
Control accepts PA52-S1-B5 at
`docs/gateflow/project-execution-control.md:851` and authorizes only amendment
of plan v2 plus this new artifact. The active checkpoint through B5, current
plan, fix-1..5 evidence, twelve PA52 plan reviews and current-risk source
evidence inform this amendment. Prior accepted fixes/reviews are not overwritten.

- Starting and unchanged HEAD: `ea97c5645a21134d90f65798ce918ba343ff37ef`.
- Binding pre-fix plan: 173010 LF bytes, SHA256
  `4d394c300612efe96fd2ea8ec173855e65dd0f89958dcbe413e7dff3bb464045`.
- Amended plan: 189200 LF bytes, SHA256
  `885a1d8e2a93ff8b851ce1402028dc0847257db87c0904d1b268ecd95695f2bf`.
- Authorized outputs: `docs/gateflow/pa52-ivr-activation-confirm-foundation-plan-v2.md`
  and `docs/gateflow/pa52-ivr-activation-confirm-foundation-plan-v2-fix-6.md`.
- Hash convention: SHA256 over bytes with CRLF→LF replacement only. No source
  normalization in place, Git-object-hash substitution or historical repinning.
- The preexisting untracked `.codex` is unrelated and untouched. No index write.

The chosen smallest existing-grant option is **one exact nonlocking scalar
SELECT in the already-authorized new IVR confirmation repository**. No subject
public seam change, extra source path, new role/grant/function/migration or
foreign write is necessary. This is an explicit exception to the former §4.3
SQL prohibition, not an inference that existing privileges authorize any SQL.

## 2. B5 evidence and seven source witnesses

Read native blocker:
`/tmp/pa52-s1-retry3-risk-preflight-G7EoF5pE/blocker.md`.
Its corrected fresh PG16.16 reproduction migrated all24 V001–V024 files and
called the actual unchanged discovery implementation through a MANDATORY proxy.
Absent, OPEN and CLEARED risk all produced identical ACTIVE identity projections.
Its diagnostic IVR SELECT succeeded. Corrected log SHA256:
`9db56ab7b2d534a3a9eb8af9a3dafbb1b6f65b390e40d63f81bb3a2d490de42e`.
The earlier failed missing-privilege assumption is not reused. That probe is
prior feasibility evidence, not a confirmation/replay/concurrency/94-method pass;
this task does not rerun it or claim ownership of its native results.

Seven current-risk source witnesses, recomputed from starting HEAD committed
blobs (read-only evidence, **not seven extra allowlist or §9.3 entries**):

| Source | LF SHA256 | Consequence |
| --- | --- | --- |
| `backend/src/main/java/com/onecall/core/subject_number/ivrinbound/IvrSubjectIdentity.java` | `df67bf9b57e2918e98f3a8029ecd3f27bcc3b161ed28a9d88dcb314d4942d714` | Identity has binding/ownership, no risk field; unchanged/outside writes. |
| `backend/src/main/java/com/onecall/core/subject_number/internal/ivrinbound/DefaultIvrSubjectIdentity.java` | `5375a553cbaa58ad61c479be7156392aa7f340dcfafc86482482237c70af4a30` | ACTIVE depends on binding; discover does not take the canonical-number lock or query risk. |
| `backend/src/main/resources/db/migration/V003__subject_number_and_claim.sql` | `1d3ffb5ffd60d1be5f85b93b87f52c727e7b43dad5929280123cc567ab873fb1` | Three risk types, OPEN/CLEARED, unique binding/type, guarded immutable identity; no binding-disable or advisory-lock side effect. |
| `backend/src/main/resources/db/migration/V005__ivr_task_session_call.sql` | `2f4cdef48fd5b1cec9b5f4479e99df3359073c94bf2c45cbc5b2cf8e87ba9310` | Lines620–626 already permit ivr_role USAGE and risk predicate columns; no new grant. |
| `backend/src/main/java/com/onecall/core/ivr/internal/inboundresolve/JooqIvrInboundResolveRepository.java` | `57a291c51f11d2fa76cec41689e246af073014a421291d41266babd1f1bb9940` | Bound connection/witness and neutral-role cleanup pattern; item12 stays validator-only. |
| `backend/src/main/java/com/onecall/core/ivr/internal/inboundresolve/DefaultIvrInboundResolveService.java` | `9a7cc906bc27df8e669b261b15a63882e7c6a61226baf135fa481d0a5b0be232` | Existing resolve behavior is not retroactively a risk observation; selector extraction remains bounded. |
| `docs/14-production-data-model-and-flyway-schema-spec.md` | `9df5412d8289cdffdeec9ffc3d62a63c782ab932ab423d3999bf8920c583f492` | §9.0.1 rank2/3 advisories, rank6 nonlocking binding/risk reads and §9.11 replay semantics govern. |

The last three entries overlap existing §9.3 witnesses; V003/V005 overlap §9.4.
These current source hashes are not future implementation hashes. Subject seam
files and migrations remain unchanged; the existing planned modifications to
the other paths keep their previously authorized scope.

## 3. Exact amendment and precedence

The new internal item33/34 method is
`boolean hasOpenCurrentBindingRisk(UUID bindingId, Witness witness)`, using
existing `IvrInboundResolveRepository.Witness`. The exact prepared SQL is:

```sql
SELECT EXISTS (SELECT 1 FROM subject_number.subject_risk_state WHERE caller_number_binding_id=? AND state='OPEN') AS risk_open
```

SQL literal:126 UTF-8 bytes with no terminator, SHA256
`8ecacf085eee3bcdbf89567e013bb47dc2b99bb6fd1ccd0b3003658c938a8790`.
Displayed line:127 bytes including LF, SHA256
`6a54bee39c4e03bd610ce7b2808f208fc2e9449bc1c70d60446b0026a182cbb0`.
These are query-only witnesses, not prospective Java-file hashes.

Bind only the validated current captured binding UUID. Exactly one nonnull
Boolean scalar returns; no risk row/details. Unique binding/type and the three
V003 types bound that binding to at most three rows. Every OPEN type blocks;
absence/all-CLEARED passes; a different binding's risk is not this predicate.
No latest-row shortcut or ACTIVE-as-risk-free assumption is allowed.

Invocation is proxy-admitted MANDATORY on the inbound manager, under ivr_role,
on the same physical connection/witness, at READ_COMMITTED/non-autocommit, with
readOnly matching the outer write or reconciliation transaction. Entry/exit
witnesses must match. No role switch, new pool or read transaction is introduced.
Any SQL/witness/role failure poisons the outer transaction and yields503, never
false. Normal owner restoration to ivr_role and final neutral-role cleanup
remain mandatory; failure on a would-be409/replay is still503 and pool discard.

Lock order is explicit: rank1 caller → rank2 canonical-number
`subject_number.number:<callerHmac>` → rank3 subject → rank4 own parents/owner
head → rank6 nonlocking risk → rank7–9 access → rank10 idempotency → rank11 task.
Discovery does not acquire rank2 for the caller; the orchestration must do so
before rank3 and restart rather than acquire an earlier key late. Cooperating
risk insert/update writers take the same rank2/rank3 advisories before owner
rows; V003 triggers alone do not provide this serialization. No foreign row lock
is added. Existing R2 retains writer inventory and release proof ownership.

Outcome precedence is now explicit:

1. Parent/trusted/current binding conflicts: existing generic409 before risk.
2. Validated binding with OPEN: same generic409 `SESSION_IDENTITY_MISMATCH`,
   before idempotency, confirmation envelope open, frozen-result disclosure or
   any domain effect. No receipt, alias, new frozen refusal, audit or Outbox.
3. Only after the risk gate passes: existing event/fingerprint conflicts and
   immutable same/new-event replay; then fresh domain predicates/effects.
4. Missing/corrupt identity or failed risk observation: sanitized503, never
   stale replay. A proven callerless forbidden origin has no binding/query.

The generic current-eligibility refusal is deliberately not a new wire code or
persisted `REJECT/CONFIRMATION_NOT_ALLOWED`. That normal domain decision remains
for the existing eligible fresh forbidden-origin/key cases. The amendment does
not change a historical decision or add risk to the15-key fingerprint. Clearing
all OPEN rows allows identical retries to replay the original bytes/cutoff;
later suspension still does not suppress an otherwise risk-eligible replay.
Read-only lost-ack reconciliation takes the same advisories without row locks,
rechecks current risk before disclosure and returns503 on OPEN/inconclusive
identity. It still returns200 only for the proven committed first event, never
an uncertain alias, and never performs a second write/issuance.

## 4. Closure, hashes, inverses and preserved fixes

Sections3/4/5/7/8/9/10/11 are reconciled; §7's stale fix-4 gate label is corrected
and the earlier §8.1 size60 assertion now names current size67. No scope growth:

- Authoring: **67 =30 existing +21 new production +15 test/support +1 report**.
- Existing inverse entries:30; prior starting witnesses: **32 =30+2**, unchanged.
- Final production Java419+21=440; main files446+21=467; resources27/migrations24.
- Test Java291+15=306; unit168+9=177 /1478+54=1532; IT65+4=69 /944+40=984.
- Aggregate233+13=246 /2422+94=2516; annotation2423+94=2517; includes65+4=69.
- New method identities remain94 (unit9×6 +IT4×10);91 Python identities unchanged.

Items33/34/35 implement the read/gate inside already-new paths. Existing proposed
tests/fixture contain case loops; no new test identity/class is hidden in counts.
No public seam/named interface/module edge changes. Item12 gets no risk SQL.
Item7's already-authorized additive seam note records this bounded exception;
its existing inverse must cover that note without changing historical pins.

Recomputed all32 §9.3 witnesses against HEAD and original inspection commit:
all match. All seven B3 prospective full-file hashes and10 forward/reverse hunks
match. §9.2.1 is byte-identical. §9.2.2 is byte-identical: all8 S0–S7 full hashes,
all14 H1–H7 block hashes and ordered forward/reverse reconstruction match.
Item15 S0 stays119684 bytes /
`9bd0224087601de6f8c7d3fbda71060fe1475fa706e2cb35a7215b63dc3db330`;
S7 stays120183 bytes /
`e29dfe4c22ae809b26aa3f40c72af057dc4e0e9b893a3f075504c81a6d1b5663`.
All prior intermediate/live-only rejection and PA52-before-PA51 obligations stay.

There is **no new inverse hunk**: the new repository/interface did not exist at
starting HEAD. Their actual S1 full LF hashes must be computed at implementation,
not invented from a SQL fragment. All30 existing current/hunk hashes remain
implementation obligations, with the prior exact model/filter/B3/item15
prospective hashes unchanged. Historical PA51 ALLOWLIST114/NEW_MAIN27/INVERSES6,
older hashes, V001–V024/no-V025 and the32 predecessor pins are not repinned.

Preserved B1–B4: purpose-aware shared Decision/legacy constructor/single DTO,
codec isolation, exact customer bypass/filter order, seven live consumers and
item15 composition. Also preserved: nine-key Outbox/no decidedAt,
ACTIVATION_CONFIRMATION result type, structural422/eventId400, shared selector,
exact-four-role topology, savepoint/whole rollback, uncertainty and redaction.

## 5. Required native positives and negatives — not executed

Plan §8.1 assigns B5 loops to existing service/repository/boundary identities and
the four existing proposed PG16 IT classes; §10 commands/counts do not change.
Native evidence must prove absent/each OPEN/all CLEARED/mixed risk, OPEN before
first confirmation, OPEN after a committed dial result for both replay forms,
no stale payload open/disclosure, and clearance replay without expiry renewal.
Both risk-writer serial orders include absent-row INSERT and OPEN↔CLEARED under
actual rank2/rank3 locks, observed with barriers and server lock evidence.

Prove one physical connection/LOGIN/PID/txid at ivr_role, MANDATORY negatives,
wrong-manager/source/witness/role refusal, no foreign row lock, existing SELECT
success, and ungranted risk columns/DML denied42501. Query timeout/connection
failure, owner restoration and outer cleanup failures must give503/full rollback
without pool role leaks. Reconciliation risk tests must preserve the first-event
proof requirement and uncertain-alias503 behavior. Exact SQL/UUID parameter,
risk fields and sensitive sentinels must be absent from logs/Problems/facts.

Additional mutation obligations: omit/change binding or OPEN predicate, substitute
subject/HMAC/event input, use newest-only or CLEARED-blocking logic, add row locks
or broad columns, relocate SQL to an unauthorized owner/path, weaken MANDATORY/
witness checks, cache risk or omit the gate on either replay/reconciliation.
Each must fail independently, with clean restoration controls, alongside every
prior full-file/hunk/registry/stage/live-inventory mutation. No substring-only
test substitutes for native behavior or full-source guards.

## 6. Performed validation and stop

Performed only repository/evidence reads and documentation/byte audits: verified
pre-fix plan hash, exact67 registry, all32 original/HEAD witnesses, unchanged94
identity section, unchanged B3/B4 sections, B3 prospective/full-hunk round trips,
item15 full-stage/block/order reconstruction and query byte hashes. These are
plan-only checks, not product tests, compiler runs or native execution.

The documentation audits and `git -c core.autocrlf=false diff --check` exit0.
Scope enumeration finds only the modified plan, this new artifact and preexisting
`.codex`; the staged diff is empty. Index SHA256 remains
`09a6b483e83ab1a75fcf8f6b3e328a20179eb23531b95540f46b05411526de2d`.
Git's LF→CRLF checkout warning is not a product result or a source rewrite.

No source/test/POM/CI/migration/current-doc/Control/history changes, no build,
Maven/JUnit/Python test suite, PG/container/HTTP/JAR/PA25/OpenAPI execution. No
subagent, staging, commit, push, PR, merge, approval, ready/reviewer/external
action or gate transition. Stop after these two documents; S1 remains incomplete
and any independent re-review/acceptance is outside this task.
