# PA49 Operations Trial-Policy Write — Plan Fix 1

## Custody And Exit

- Provider/runtime: OpenAI / GPT via Codex CLI. Control's requested route is `gpt-6.1-sol` / high; this session does not independently attest the serving model/tier.
- Task: `pa49-trial-policy-write-plan-fix1-gpt-20261203-01`; date: 2026-12-03.
- Worktree: `/mnt/c/Users/Administrator/.codex/worktrees/pa49-next-work-unit/codex-call`.
- Fix input HEAD: `95cb2d619673321e441c6b860618d400dafa4e25`; original planning baseline remains `aac027804abe890d775af0da8c06b07ac1f4b607`.
- Gate: plan fix only. Exit `0` means the bounded documentation task and static checks completed, **not** that the plan passed review or implementation is authorized.
- Read the full PA49 Control checkpoint, cumulative plan, both accepted fail reviews, the 2026-12-03 bounded V022 confirmation, relevant docs12/14/15/17, canonical OpenAPI, schema/guard/ACL history, authority/audit/catalog sibling code, PA44/activation fixtures and repository inventory guards.
- Exactly two authored paths: `docs/gateflow/pa49-operations-trial-policy-write-plan.md` and this artifact. No implementation, source/test/migration/config/OpenAPI/README/Control/review edits.

## Input And Output Integrity

| Artifact | SHA256 |
| --- | --- |
| Original cumulative plan | `7321d438e62787cd7fce2e99335ad873f2bb3c09c6e8ae36b3c60ed2f7609a4d` |
| Accepted Reviewer A artifact `docs/reviews/plan-review-20261203-152534.md` | `ce78b08c4217e1a6588476f0b7dc4175ed3144771dbaab3c86ddc946ebf3d348` |
| Accepted Reviewer B artifact `docs/reviews/plan-review-20261203-155400.md` | `5d12ccfae948743bdb033bb491244fdfeffefca78ba6092aa475217afe943ea5` |
| Revised cumulative plan, 94,055 bytes / 536 lines | `eafb8fe4c4c893c2b54f059ee55a367bccbe9cea2a72415e9614b37fe4e86b07` |

The fix artifact's own exact SHA256 is calculated after its final write and reported in the task's final response; it is deliberately not embedded in itself. Hashes are over actual worktree bytes. Git's existing Windows gitdir is accessed read-only through `/mnt/d/codex-call/.git/worktrees/codex-call30`; no `.git` or Git configuration repair. The pre-existing empty untracked `.codex` file is not an authored change and remains untouched.

## Finding Dispositions

These are author-level plan-fix dispositions for fresh independent re-review, not reviewer acceptance or Controller approval.

| Finding | Disposition and cumulative-plan location |
| --- | --- |
| `PA49-PR-A-01` | Addressed, §§7.3–7.5/8. Expanded exact future path sets to include OperationsTrialPolicyReadBoundaryTests, EvidenceRoleIvrAssociationAclBoundaryTests and CustomerEvidenceBoundaryTests. Repository audit also found OperationsAuditReadBoundaryTests resource24 guard, multiple exact migration-name/history/hash guards, missing CustomerBoundaryFilter path, shared CustomerBusinessNumbersFixture latest21 counter, and EvidenceRoleIvrAssociationAclIT target021-before-current-provisioning helper. All are explicitly enumerated/classified. Preserve original history/ACL/hash/negative-test oracles; advance only latest-chain pins with separate baseline/latest projections, unique docs overlay prefixes, unchanged PA36 body bytes and exactly four runbook consumers. No silent global21 replacement. |
| `PA49-PR-A-02` | Closed/superseded by the user's explicit 2026-12-03 bounded V022 confirmation, recorded in §1. Preserve V001–V021; published-only publisher, named draft-shape check, same invoker guard, four non-grantable content UPDATEs to existing entitlement role. No owner escalation, new role, table-wide mutation, grant option or SECURITY DEFINER. Application rollback retains V022; no automatic down migration. Technical adequacy remains reviewable. |
| `PA49-PR-A-03` | Addressed, §6.1. Exact post-lock sequence: entitlement lock → SET LOCAL ROLE NONE/login witness → existing IAM authority port (leaves IAM role) → entitlement role/witness → owner reread. Assert same enlisted physical connection/PID/transaction/login/settings at every handoff. Real PostgreSQL waiter with observed pg_locks and demotion/disable during wait must deny; unchanged ADMIN waiter must succeed, proving this is not systematic503. |
| `PA49-PR-A-04` | Addressed, §§5.2/5.4. Source evidence disproves clean legacy data: PA44 explicitly seeds enabled=true/publishedAt=null; activation's unpublished-policy matrix also uses that shape. Specify ck_trial_policy_draft_shape CHECK (NOT enabled OR published_at IS NOT NULL) NOT VALID: all new INSERT/UPDATE pseudo-drafts rejected, legacy rows preserved/read-only and explicitly classified. Keep convalidated=false and enabled DEFAULT true deliberately; omitted enabled on unpublished insert fails23514, while canonical create explicitly writes false. Require V021 census, exact preseed→022 upgrade/read-back and raw INSERT/default/UPDATE tests. No cleanup/VALIDATE/backfill. |
| `PA49-PR-A-05` | Addressed, §7 M1. Independent schema/ACL evidence and Controller disposition before behavioral acceptance, within the same implementation owner/slice. Separate tested-SHA package proves upgrade/fresh chain, legacy/check states, exact +4/unchanged450 ACL graph, immutable predecessor hashes, invoker/ownership/search_path and rollback limits. M1 is not a schema-only production capability, release, or approval recorded by this author. |
| `PA49-PR-B-01` | Addressed, §6.3. One fresh no-write-in-effects reauthorized transaction, 5s budget after original5s, identical campaign serialization/role sequence, quarantine unknown connection, no DML/append resend. Exact per-operation observation table: committed create→200, immediate applied replace→200, original publish/disable expectations→409 stale; uncommitted would-write state→503. State conflicts/not-found retain frozen codes; matching no-op publish/disable→200. Fault injection must actually commit before swallowing acknowledgement and prove original audit/Outbox counts once, zero recovery append, authority revocation/timeout/competing-state outcomes and pooled cleanup. |
| `PA49-PR-B-02` | Addressed, §4.2/9. Canonical OpenAPI is frozen wire authority: create requires exactly versionNo/grantedSeconds/validDays, enabled omitted; adding enabled=false/true/null yields422. Server state/output remains false/null. Later docs15 append-only overlay explicitly supersedes contradictory required-enabled input prose; YAML untouched. Binder/web/independent property-set vectors must agree. Contradictory direct evidence triggers Controller re-confirmation, not opportunistic wire change. |
| `PA49-PR-B-03` | Addressed, §6.2. Closed eleven-key persisted A(row), exact types/nulls/status/time/key ordering/canonicalization and before/after transition table for create, replace, publish, retirement-disable and standalone disable. SQL NULL before-create distinguished from JSON null; H hashes policy S, not audit A; audit evidence digest is not a new persisted hash field. Public snapshot is exactly status/revision (create-before null), with no identifiers/hash/publisher/content. Append/DB canonical read-back/public HTTP projection and forbidden-key tests mandatory for all transitions. V001 append_fact has no request-id dedupe; lock/CAS/atomicity/no-resend provide the dedupe proof. |

## Exact Future Scope And Arithmetic

- §7.1: nine new production Java paths. §7.2: ten new test/support Java paths plus the single named V022 SQL migration. No other new helper/resource/config path is authorized.
- §7.3: thirteen exact existing production/config/docs paths, including both boundary filters. §7.4: sixty-one exact existing test/support paths, maintenance only. Every named existing path was checked to exist and each set has no duplicates.
- Six unit classes allocate 12+12+8+10+6+8=56 ordinary methods; three IT classes allocate 8+14+8=30. New golden/fault/legacy assertions are grouped within those meaningful methods; no padded/dummy methods and no removal/rename of historical identities.
- Measured baseline: production359/test253 Java; resources24/migrations21; unit145/1304, IT54/826, total199/2130; annotation lines2131 (one historical non-method occurrence); POM54 includes.
- Planned latest: production368/test263 Java; resources25/migrations22; unit151/1360, IT57/856, total208/2216; annotation lines2217; POM57 includes; exactly19 new Java paths; latest main source/resource manifest393.
- Monitored ACL450 stays450; customer92; independent entitlement column UPDATE delta+4; seven logins/twelve memberships/eight Operations SET edges unchanged. Earlier V006/V018/V019/V020/V021 prefix oracles retain their own exact values/bytes.

## Static Validation

Only structural/static checks ran; no implementation suite was run.

| Check | Result |
| --- | --- |
| Original plan/review SHA256 versus Control | PASS; exact three input digests above |
| Existing-path existence, per-set duplicates, new Java/migration path counts | PASS; 9 production / 10 test-support / 1 migration / 13 existing config-docs-source / 61 existing tests |
| Repository-wide history/resource/name/hash guard audit and current-count hit classification | PASS; explicit ledger and no unclassified direct current21/resource24 hits in the bounded scan; unrelated literals and historical targets remain distinct |
| Ordinary @Test method/class and annotation-line scan, POM XML IT include parse | PASS; measured baseline145/1304 +54/826, annotations2131, POM54 |
| Proposed allocation, source/resource/manifest/history/ACL arithmetic | PASS; 56+30=86, total208/2216, annotations2217, Java368/263, resource25, manifest393, migration22, monitored450+0 |
| Revised plan SHA256/size/line count against this report | PASS; exact output digest above |
| Whitespace/trailing spaces/Markdown fence balance; git diff --check | PASS; both authored Markdown paths only |
| Exact authored scope, no staged delta, review/migration byte preservation | PASS; only the two permitted documentation paths; pre-existing .codex excluded, not changed |

Validation uses read-only Git commands with explicit gitdir/worktree override, Python standard-library text/AST-free regex inventory and POM XML parsing, SHA256, and filesystem reads. Git's pre-existing autocrlf warnings do not imply a rewrite; raw hashes are checked independently. No Maven/npm/Docker/PostgreSQL/firewall/JAR/hosted/contract-generation/implementation tests ran, and none are labeled PASS here.

## Residual Risks And Stop

- Data Integrity/Database: known legacy pseudo-drafts remain readable but cannot be adopted by PA49. NOT VALID is deliberate and must not be misrepresented as globally validated data. Real deployment census and separately approved cleanup/validation remain open operational obligations.
- IAM/Security: authority can still be revoked after the post-lock read; there is no unapproved cross-domain authorization lease. Entitlement-role grants are role-wide, not per-endpoint authorization.
- Backend/transaction: bounded recovery may end503 or the frozen stale/conflict outcome even after a successful original mutation; no resend or durable exactly-once request claim. Real commit-ack/lock-wait/fact/redaction evidence remains implementation work.
- Controller/Database: M1 schema/ACL evidence, technical V022 minimality, fixture isolation and all later behavioral/hosted gates are unexecuted. Additional unavoidable paths or a different contract require explicit stop/adjudication, not silent scope expansion.
- SRE/Platform/Security: application rollback retains V022, no automatic down migration; scale/retention/runtime/session-provider/production rollout and live acceptance remain deferred to their owners.
- No unresolved product-default question is introduced; the OpenAPI enabled conflict has an explicit plan disposition. The revised plan's technical choices still await fresh independent A/B re-review and Controller disposition.

Stop before fresh A/B plan re-review. No subagent/reviewer dispatch, commit, stage, push, PR, merge, approval, ready action, reviewer request, external comment, Control edit or implementation occurred. **Plan acceptance is not claimed.**
