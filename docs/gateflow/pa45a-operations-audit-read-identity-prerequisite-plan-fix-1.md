# PA45A operations audit read identity prerequisite — plan fix 1

> Work unit: `PA45A-operations-audit-read-identity-prerequisite`
> Task label: `pa45a-plan-fix1-qwen4max-20261129-01`
> Runtime/provider: Codex runner / Qwen4 Max `qwen4max`
> Gate: `plan review -> fix` (docs-only plan fix; no implementation authorized)
> Branch: `codex/pa45a-audit-read-identity-prerequisite`
> Baseline HEAD (frozen): `f1c0cb47a4557d885db5f39a5e8564118773fb04`
> Amended plan: `docs/gateflow/pa45a-operations-audit-read-identity-prerequisite-plan.md`
> Plan baseline SHA256 (matched before editing):
> `469f715239ba93c141b60556362e1e66733406abb86457ad82ab1080860c0b24` (832 lines, 53,209 bytes)
> Amended plan SHA256:
> `c5eca40a70688b64fe9c1416579d810d8ee47d9a9b3d7d4ff8e2ba4fab95aadc` (993 lines, 64,928 bytes)
> Inputs read: active PA45A Control checkpoint (`docs/gateflow/project-execution-control.md`,
> adjudication + accepted findings F01–F07), both plan reviews
> (`docs/reviews/plan-review-20261129-090437.md`, `docs/reviews/plan-review-20261129-090438.md`),
> PA25 SQL, V001, the cited boundary/container tests, docs17, ci.yml and the IVR frozen-table guards.

## 1. Goal preservation

The confirmed one-edge goal is unchanged:

```text
pa36_operations -> audit_reader_role   WITH ADMIN FALSE, INHERIT FALSE, SET TRUE
```

No second edge, no direct login table grant, no V001–V020 edit or new migration,
no new role/object, no audit API, no application enum/pool/access-event work, no
production claim. The fifth shared-context-target classification (§4.1), the
unchanged 449 ACL tuple oracle, `effective_roles=9`, frozen migrations and
historical reconstruction are preserved verbatim. All count transitions are
preserved and re-verified: operations SET **7→8**, total memberships **11→12**,
shared targets **4→5**, capability boundary **13→14**, boundary names **17→18**,
probe matrix **91→98**, allowed/rejected **14/77→15/83**.

## 2. Accepted findings and how each was fixed

| ID | Status | Fix in amended plan |
| --- | --- | --- |
| PA45A-PLAN-F01 | fixed | `container/OperationsActivationReadsIT.java` added as allowlist path **23** (§6.3, container group 10→11); header, §2 alignment table, §6.3 title and §14 completion contract all say **23 paths**; §6.4 enumerates all six docs17 LF consumers including `OperationsActivationReadsIT:278`; §3.6 splits the six consumers into four re-pins + two frozen-table rows. The §10 focused `-Dit.test` command already included `OperationsActivationReadsIT` and still does. |
| PA45A-PLAN-F02 | fixed | Chosen rule: **keep the five renames and re-pin the digest** (removing renames would leave stale Seven/Eleven method names in current guards). §3.6 adds the `5007aaf9…` pin (`CustomerCatalogOfferReadAclBoundaryTests:143`, method `sourceCiPomAndXmlIdentitiesMatchExactly` at `:132`) as a necessarily-changing hash; §8.2 and §6.2 state that renames preserve counts but change the identity-set digest; §8.5 adds the exact re-pin rule: walk `backend/src/test/java`, collect every `@Test (public )?void <name>(` match into a sorted `TreeSet` of `fqcn + "#" + name`, join with `\n` plus one trailing `\n`, SHA-256 lowercase hex; only the five name strings change; `1241`/`785`/`2027` and all CI counts stay identical. §11 separates unchanged inventory **counts** from the re-measured **digest**; §14 requires the digest in the completion report. Verification: focused `CustomerCatalogOfferReadAclBoundaryTests` (already in the §10 unit command) + full-regression identity equality. |
| PA45A-PLAN-F03 | fixed | §3.3 now cites `:31`–`:33` for both `OperationsOrderReadRoleLeastPrivilegeIT` and `OperationsTrialPolicyReadRoleLeastPrivilegeIT` (count at `:31`, `string_agg(... ORDER BY target.rolname)` at `:32`, exact expected string at `:33`) and records that both fixtures provision the current script (`base.start(null)`). §8.3 adds the exact replacement: the 8-name ordered string `activation_consent_role,audit_reader_role,catalog_order_role,entitlement_metering_role,evidence_role,ivr_role,operations_iam_role,subject_number_role` (`audit_reader_role` sorts second), keeping the exact ordered-string assertion style. §6.4 lists the strings in the exhaustive-enumeration claim. |
| PA45A-PLAN-F04 | fixed | `CustomerCatalogOfferReadPrivilegesIT:502` **stays `"7"`**. Removed from the §8.3 7→8 list (now "current-provision tests only") with an explicit keep-7 instruction; §3.3 marks the row "stays 7 — intentional historical provision" and documents the distinct proof: `catalogRoleAndOperationsIdentityRetainExactCapabilitiesAndPool` (`:490`–`:507`) runs `provisionHistorical()` (`:162`–`:166`, historical V018 11-edge script) + `upgrade()` (`:161`, Flyway target `019`) with **no current PA25 apply**, proving historical identity capabilities/pool survive the V019 upgrade. The current-graph delta is proven separately by the renamed `allSevenLoginsTwelveMembershipEdgesAndCredentialsRemainUnchanged` (`:463`). §1.3 signal 4 notes the pin is not a stale current guard. |
| PA45A-PLAN-F05 | fixed | `25006` (read-only transaction denial) and `42501` (ACL denial) are separated everywhere. §5.1(5), §5.3, §6.2, §8.7 and §9(5) now state: the reader role's missing INSERT/UPDATE/DELETE/TRUNCATE ACL is proven **only** on a writable direct connection (`ProductionDatabaseIdentityProvisioningIT.login(...)`, autocommit, `transaction_read_only = off`) with `42501` via the existing `denied(...)` helper plus `has_table_privilege(... write ...) = false`; inside the operations read pool's read-only REPEATABLE_READ transaction (`EvidenceRoleIvrAssociationAclIT:793` asserts `transaction_read_only = on`) a write attempt fails first with `25006`, which is asserted only there and is read-only-wrapper evidence, never ACL evidence. The pool method keeps SELECT success, identity/pid invariance and restoration; the pre-SET direct SELECT denial stays `42501` (reads reach the ACL check inside read-only transactions). The two SQLSTATEs must never be substituted for each other. |
| PA45A-PLAN-F06 | fixed | §8.5 no longer re-pins the docs17 row of the frozen 26-row tables (`OperationsIvrSessionReadBoundaryTests:28` / `OperationsIvrSessionReadsIT:54`); those rows stay at `4e7df589…` because they are compared against the frozen PA35 plan table and feed the frozen composite `ed03b90f…` (digest sites `OperationsIvrSessionReadsIT:135` / `OperationsIvrSessionReadBoundaryTests:159`). The frozen PA35 plan artifact is never edited. Exact strip rule added: in `historicalBytes` (`OperationsIvrSessionReadsIT:84` / `OperationsIvrSessionReadBoundaryTests:108`), locate the single line `## PA36 Current Runtime Boundary (V018)` in LF-normalized text, assert exactly one occurrence (`indexOf == lastIndexOf`, offset > 0), return `text.substring(headingIndex)` bytes — byte-identical to the prior full-file LF bytes because docs17 previously began with that heading (verified). §7.1 adds the uniqueness constraint: the PA45A section must not contain that heading line nor a second `<!-- PA36 HISTORICAL BODY -->` (guards assert uniqueness, e.g. `OperationsActivationReadsIT:280`–`:281`). Only the 28-entry current composite `e4a5b5ed…` is re-pinned (`OperationsIvrSessionReadsIT:275`, `OperationsIvrSessionReadBoundaryTests:296`) via a docs17 `currentPins` override (new measured LF, both slots, existing override pattern); `afda2837…`, `ed03b90f…` and the 27-entry `738652e4…` (`OperationsIvrSessionReadsIT:248`) stay unchanged. |
| PA45A-PLAN-F07 | fixed | `OperationsCatalogDraftLifecycleIT` and `OperationsCatalogDraftRoleLeastPrivilegeIT` added to the §10 focused `-Dit.test` list (11→13 ITs) with the evidence-based reason: both execute the edited `OperationsCatalogDraftFixture:191` echo pin (`provisioningOracle()`), so a stale `memberships=11` fails in the focused run rather than only in the full run. Stale citations corrected: `EvidenceRoleIvrAssociationAclBoundaryTests` `UNIT` list `:19`→`:20` (§8.2); `allOtherLoginAndDirectRoleBoundariesRemainExact` declaration `:818`→`:817` (§3.4). docs17 current-section authority clarified (§7.1): the PA36 "This section is authoritative" sentence stays verbatim as superseded historical-era text; the prepended PA45A section is authoritative for the current graph and says so explicitly — the accepted PA42-over-PA36 reader convention (runbook `:68`). |

Additional review-residual hardening (within the accepted fix scope): §8.4 now
requires anchor-exact reverse deltas (review A RR1) — the literal
`'audit_reader_role'` occurs in three distinct places and naive global
replacement is forbidden; the three historical hashes gate any mis-strip.
§12 R2 typo "seven/even" corrected to "seven/eleven".

## 3. Path count and changed plan sections

- Implementation allowlist: **22 → 23** paths, all modified, 0 new. Added path:
  `backend/src/test/java/com/onecall/archtests/container/OperationsActivationReadsIT.java`
  (single docs17 whole-file LF re-pin at `:278`).
- Group counts: ops 1 + docs/README/runbook 3 + CI 1 + architecture boundary
  tests 7 + container ITs/fixtures **11** = **23**.
- Changed plan sections: header (fix-1 note), §1.3 (signals 3–4), §2 (alignment
  table), §3.3 (disposition column + historical-proof + string-pin evidence),
  §3.4 (citation), §3.6 (docs17 consumer split + digest pin), §5.1, §5.3, §6.2,
  §6.3, §6.4, §7.1 (uniqueness + heading authority), §8.2, §8.3, §8.4, §8.5,
  §8.7, §9, §10 (focused command + expected results), §11, §12 (R2 wording), §14.
- Unchanged sections: §1.1–§1.2, §1.4, §3.1–§3.2, §3.5, §3.7, §4 (all), §5.2,
  §6.1, §7.2–§7.4, §8.1, §8.6, §13, and the one-slice/anti-overdesign contract.

## 4. Validation of count/equation/citation corrections

All checked against repository bytes in this worktree (not against prose):

- **Allowlist**: exactly 23 numbered entries in §6.3; extracted path list has 23
  unique entries; every path exists on disk; no duplicates; no new file.
- **Equations** (unchanged, re-verified): 7+1=8 operations SET; 11+1=12 graph;
  4+1=5 shared targets; capability 9+5=14 (was 9+4=13); boundary names 13+5=18
  (was 13+4=17); probes 7×14=98 (was 7×13=91); allowed 14+1=15; rejected 77+6=83
  (six other logins × `audit_reader_role`); 15+83=98; ACL oracle 449 and
  `effective_roles=9` unchanged; inventory counts `1241`/`785`/`2027` unchanged.
- **F02 rule**: `CustomerCatalogOfferReadAclBoundaryTests:132`–`:143` builds
  `TreeSet` identities `fqcn#method`, hashes `String.join("\n",identities)+"\n"`
  with SHA-256 to `5007aaf9f2fb977de92e3c10408b67dde6b1254267a8866b88febe44622a2a58`
  at `:143`; repo-wide scan shows this is the digest's only consumer.
- **F03 citations**: both least-privilege ITs verified — count `= "7"` at `:31`,
  `string_agg` at `:32`, exact 7-name string at `:33`; the 8-name replacement
  string is the 7-name list with `audit_reader_role` inserted second
  (lexicographic: `activation…` < `audit…` < `catalog…`).
- **F04 citations**: `:502` is inside `:490`–`:507`; `provisionHistorical()` at
  `:162`–`:166` copies `historicalV018Pa25Script()`; `upgrade()` at `:161` targets
  `019`; no current-script apply in that method.
- **F05 citations**: `EvidenceRoleIvrAssociationAclIT:793` asserts
  `transaction_read_only = on` (repeatable read at `:794`);
  `ProductionDatabaseIdentityProvisioningIT:314`–`:335` already demonstrates the
  `42501`-on-writable / `25006`-in-`BEGIN READ ONLY` pattern with the
  `login`/`denied`/`identity` helpers.
- **F06 citations**: frozen docs17 rows at `OperationsIvrSessionReadsIT:54` and
  `OperationsIvrSessionReadBoundaryTests:28` (raw `b5310460…`, LF `4e7df589…`);
  `verifyFrozen` asserts 26 rows and table equality against the PA35 plan
  (`afda2837…` digest at IT `:79` / boundary `:103`); `ed03b90f…` at IT `:135` /
  boundary `:159`; `historicalBytes` at IT `:84` / boundary `:108`; 27-entry
  `738652e4…` at IT `:248` only; 28-entry `e4a5b5ed…` at IT `:275` / boundary
  `:296`; docs17 currently begins with `## PA36 Current Runtime Boundary (V018)`
  (line 1), so exact prefix stripping returns the prior full-file LF bytes;
  `OperationsActivationReadsIT:278` pins the whole-file LF and `:280`–`:281`
  assert marker uniqueness.
- **F07 citations**: `UNIT` list is at `EvidenceRoleIvrAssociationAclBoundaryTests:20`
  (`CONTAINER` `:21`); `allOtherLoginAndDirectRoleBoundariesRemainExact` declares
  at `EvidenceRoleIvrAssociationAclIT:817` (`:824` witness `= "6"` confirmed);
  `OperationsCatalogDraftFixture:191` holds the `PA25_CHECK_OK … memberships=11`
  pin and both draft ITs instantiate that fixture.
- **Hash/reference scan of the amended plan**: every remaining `7`/`11` literal
  is either current-state evidence (§3), a historical-reconstruction target
  (§8.4), an explicit `X → 12`/`7 → 8` replacement instruction, or the
  intentional keep-7 at `:502`; no stale current-guard instruction remains. All
  `8`/`12` targets reconcile with §4.3. The only "22" occurrences are the
  intentional "22 → 23" fix note and allowlist item number 22.
- **Focused commands**: unit command unchanged (already includes
  `CustomerCatalogOfferReadAclBoundaryTests` for the digest re-pin); IT command
  now lists 13 ITs (11 + the two draft ITs); full `container-smoke clean verify`
  and the CI-block execution instructions unchanged; partial-XML false-green
  warning retained.

## 5. Write-boundary and hash evidence

- Changed paths (exactly two, both docs-only):
  1. `docs/gateflow/pa45a-operations-audit-read-identity-prerequisite-plan.md`
     — baseline `469f715239ba93c141b60556362e1e66733406abb86457ad82ab1080860c0b24`
     → amended `c5eca40a70688b64fe9c1416579d810d8ee47d9a9b3d7d4ff8e2ba4fab95aadc`
     (993 lines, 64,928 bytes).
  2. `docs/gateflow/pa45a-operations-audit-read-identity-prerequisite-plan-fix-1.md`
     — new (this artifact; hash recorded by the Controller at intake).
- `git diff --check` exit 0 (no whitespace/conflict errors). The worktree's
  Windows-style `.git` pointer (`D:/codex-call/.git/worktrees/codex-call26`) was
  translated to `/mnt/d/...` for read-only `git status`/`diff --check` only; no
  repository state was repaired or modified.
- Frozen inputs untouched by this task: both review artifacts re-hash exactly to
  the Control-recorded values (`plan-review-20261129-090437.md`
  `cdd9e2ce9b842e66f74adea49324c348f4104123194186a1f96655bca62a16dc`;
  `plan-review-20261129-090438.md`
  `429a9288c5a8fa759f1bc25b97f4c6fea931902f31b00018780f67e39ddb63f9`).
  `project-execution-control.md` was already modified vs HEAD by Controller
  adjudication bookkeeping before this task started (observed in the initial
  `git status`; current bytes `8b6b3852248cb987082ac0f2cd1aa459df8f997efd32ce619f40d687c9272825`);
  this task performed no write to it. No PA25 SQL, test, docs17, README, runbook,
  CI, POM, source or migration file was modified.
- No commit, stage, push, PR, merge, approval, ready action, reviewer request or
  external comment. No credential printed or persisted. No other gate entered.

## 6. Residual risks and ownership

| Risk | Disposition | Owner |
| --- | --- | --- |
| R1: frozen V018/V019/V020 `ELSE 11` verifiers reject raw replay against a live 12-edge DB; historical-provision-first replay is the only supported path (§4.4). | Accepted limitation, unchanged | Controller / Database; later migration work unit |
| R2: docs17/README/runbook keep seven/eleven wording as superseded historical text under the PA45A note (§7). | Accepted docs pattern, unchanged | Controller; future docs consolidation unit |
| R3: all re-pins (PA25 LF, docs17 LF, README/runbook LF, 28-entry composite, method-identity digest) must be measured from final implementation bytes. | Implementation acceptance gate | Implementation agent; full `container-smoke verify` + CI blocks |
| RR1 (review A): historical reverse-deltas must be anchor-exact (`'audit_reader_role'` appears in three places); now explicit in §8.4; gated by `ae0261bf…`/`8f02d4d4…`/`b5e4bbde…`. | Mitigated in plan text | Implementation agent |
| RR2 (review A) / strip-regime growth (review B): three coexisting strip regimes (PA36 marker body, PA42 window, new PA45A prefix) are digest-gated (`8f96a69c…`, `ed03b90f…`, `738652e4…`); uniqueness constraints now in §7.1/§8.5. | Mitigated in plan text; mis-strips fail loudly | Implementation agent |
| R4: TLS/pg_hba, credential custody, pool-drain/rollback, production deployment NOT EXECUTED. | Pre-existing prerequisite | Platform / Security / Operations |
| R5: later PA45 audit endpoint, `Role.AUDIT`, access events, Outbox writes out of scope. | Binding non-goal | Later PA45 work unit |
| Environment: Docker `postgres:16` availability and the WSL Windows-pointer git preflight (§10) are external acceptance dependencies. | Unchanged; preflight already codified in §10 | Implementation agent |

## 7. Completion status

**COMPLETE — author validation passed.** All seven Controller-accepted findings
(PA45A-PLAN-F01 … F07) are closed in the amended plan; the allowlist is exactly
23 implementation paths with no false-green omission; the one-edge goal, 449
oracle, frozen inputs and historical hashes are preserved; only the two allowed
docs paths were written. **Blockers: none.** Next gate action (Controller-owned,
not performed here): freeze the amended plan + this artifact and dispatch fresh
A/B plan re-review.
